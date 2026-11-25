# Political Action, Referendum & Edge Design

## 1. Overview & Key Decisions

This document specifies the design and implementation of Vampire: The Eternal Struggle (VTES) political actions, referendums, Priscus sub-referendums, post-referendum cards, and **The Edge** in `vtes-engine`.

Key architectural invariants:
- **Always Undirected**: Every political action (`ActionKind.POLITICAL`, configured via `GameActionDefinitionBuilder.political(...)`) returns `false` from `ActionDefinition.isDirected(Game, ActionView)`, placing `prey` and `predator` in Tier-1 normal blocking order and leaving remaining opponents eligible for Tier-2 cross-table block effects.
- **Entity-Attribute Serialization**: All referendum state, terms, cast vote/Priscus ballot entries, abstentions, vote/ballot tallies, pass margin, and Edge holder/unlock-used state are serialized inside `Entity` attributes so save/reload via `Game.toJson()` / `Game.Builder.fromJson()` and `Game.reconcile()` are lossless at any step.
- **Official VEKN Unlock Phase Edge Rule**: Controlling **The Edge** allows the active Methuselah to gain `+1` pool once per `Phase.UNLOCK` (`StandardGameActions.EDGE_UNLOCK_POOL`) **without burning The Edge**. The Edge is only burned during `ReferendumState.POLLING` when explicitly burned for `+1` vote (`CastVotes` with `burnEdge = true`).
- **Parent Action Outcome vs. Referendum Outcome**: Once a political action goes unblocked through `BLOCKS_DECLINED`, the action itself has succeeded. Whether the referendum `PASSED` or `FAILED`, closing `POST_REFERENDUM` resolves the parent `ActionView` with `ActionOutcome.SUCCESSFUL` so `ON_SUCCESS` effects (such as *Freak Drive* effects) still run. Only `ReferendumOutcome.CANCELLED` (e.g. *Delaying Tactics*) returns the political card in `Region.AS_IS_PLAYED` to hand, unlocks the acting minion, and fails the parent action (`ActionOutcome.FAILED`).

---

## 2. Lifecycle & State Machine

```
MINION_PHASE_ACTION (Choose political card, pay cost in GameActionView)
        │ (CANCEL_WINDOW passes / finalizes)
        ▼
ActionView (ACTION_KIND = POLITICAL, DIRECTED = false, IMPULSE_PLAYER = actingPlayer)
  ├── SELECT_BLOCKERS -> blocking or BLOCK_ATTEMPT -> BLOCKED (skips referendum)
  └── Unblocked -> BLOCKS_DECLINED -> full passes -> ActionState.REFERENDUM
                                                          │
                                                          ▼
                                      GameWindow.REFERENDUM_TERMS
                              (internal GameActionType.REFERENDUM "<refId>:terms",
                               skips CANCEL_WINDOW; termless auto-finalizes)
                                                          │
                                                          ▼
                                 ReferendumView (PRE_POLLING -> POLLING -> RESOLVING)
                                   ├── CANCELLED -> finishCancelledAndCleanup() -> parent FAILED
                                   └── PASSED/FAILED -> resolvePassed/Failed + referendumResolvedEffects
                                                          │
                                                          ▼
                                         ReferendumState.POST_REFERENDUM
                                   (Voter Captivation / Amici Noctis via onAttach)
                                                          │ (full table passes)
                                                          ▼
                                      Parent ActionView RESOLVING(SUCCESSFUL)
                                       -> Move AS_IS_PLAYED cards to ASH_HEAP
                                       -> Run ON_SUCCESS/ALWAYS effects -> CheckGameStateEvent
```

---

## 3. Core Architecture Components

### 3.1 Referendum Definitions & Cards
- [ReferendumDefinition.java](../src/main/java/net/vekn/vtes/effects/ReferendumDefinition.java): Holds `id`, internal `termsGameActionId` (default `<id>:terms`), ordered `terms` (`GameActionArgument` list), and `resolvePassed` / `resolveFailed` callbacks.
- [ReferendumDefinitions.java](../src/main/java/net/vekn/vtes/effects/ReferendumDefinitions.java) and [ReferendumDefinitionsRepository.java](../src/main/java/net/vekn/vtes/effects/ReferendumDefinitionsRepository.java): Registry loaded into `Environment.referendumDefinitions()` (defaulting to `StandardGameActions.referendumDefinitions(cards)`).
- [GameActionDefinitionBuilder.java](../src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java): Provides `.political()`, `.political(ReferendumDefinition)`, and `.political(ReferendumDefinition.Builder)`, automatically wiring `ActionKind.POLITICAL`, linking `referendumDefinitionId`, generating the internal `GameActionType.REFERENDUM` `<id>:terms` definition (which invokes `ReferendumView.createFrom(...)`), and allowing `MODIFIER`/`REACTION` cards during `ActionState.REFERENDUM`.
- [CardImpl.java](../src/main/java/net/vekn/vtes/cards/CardImpl.java) & [CardsRepository.java](../src/main/java/net/vekn/vtes/cards/CardsRepository.java): Register both `<id>` political action and `<id>:terms` `GameActionDefinition`s without colliding on multi-mode numbering (`_2`, `_3`, e.g., *Fanfare for Elysium* and *Lily Prelude*).

### 3.2 `ReferendumView` & Serialized Attributes
- [ReferendumView.java](../src/main/java/net/vekn/vtes/views/ReferendumView.java): Represents `EntityType.REFERENDUM`.
  - **Terms**: Copied from the completed `GameActionType.REFERENDUM` `GameActionView` (`TARGET_PLAYER`, `TARGET_MINION`, `TARGET_CARD`, `TARGET`, `ALLOCATIONS`, `AMOUNT`).
  - **Votes & Priscus Sub-referendum**:
    - `Title.PRINCE` grants `2` votes; other titles grant their official vote counts (`Title.PRISCUS` grants `0` direct votes and `1` Priscus ballot).
    - Ready, uncontested, non-abstaining minions contribute title votes, `Attributes.VOTES` effects on the minion, and action-effect bonuses (`Awe`, `Bewitching Oration`).
    - Winning the Priscus sub-referendum strictly (`ballotsFor > ballotsAgainst` or vice versa) adds a `3`-vote block to the winning side; ties contribute `0`.
  - **Abstention & Cancellation**:
    - `cancelMinionVotesAndAbstain(UUID)` removes already-cast votes/ballots for the minion, recomputes tallies (including Priscus 3-vote blocks), and adds the minion to `ABSTAINING_MINIONS`.
    - `cancel()` transitions the referendum to `RESOLVING` with `ReferendumOutcome.CANCELLED`.
  - **Oust Resilience**: Calling `GameView.oustPlayer` during a referendum tears down the referendum and fails the parent action if the calling player is ousted, or reassigns impulse back to the calling player if the ousted player held impulse.

### 3.3 Action Effects Hook Timing (`onAttach` vs `onReferendumResolved`)
- Effects played during `PRE_POLLING` or `POLLING` whose secondary payout runs when votes are tallied (*Bribes*) attach to the parent `ActionView` and register `.onReferendumResolved(...)` on [ActionEffectDefinition.java](../src/main/java/net/vekn/vtes/effects/ActionEffectDefinition.java). These callbacks execute in [GameEventHandler.java](../src/main/java/net/vekn/vtes/events/GameEventHandler.java) `handleResolveReferendum` right before opening `POST_REFERENDUM` (and are skipped when *Delaying Tactics* cancels the referendum).
- Effects played during `ReferendumState.POST_REFERENDUM` (*Voter Captivation*, *Amici Noctis*) attach after `handleResolveReferendum` has already run, so they execute immediately inside `.onAttach(...)` reading `game.view().currentReferendum()` (`outcome()`, `passedBy()`, `callingMinion()`).

### 3.4 Messages & Events
- Messages (`GameMessage` subtypes): [CastVotes.java](../src/main/java/net/vekn/vtes/messages/CastVotes.java), [CastBallot.java](../src/main/java/net/vekn/vtes/messages/CastBallot.java), [PassReferendumImpulse.java](../src/main/java/net/vekn/vtes/messages/PassReferendumImpulse.java).
- Events & Handlers: [CastVotesEvent.java](../src/main/java/net/vekn/vtes/events/CastVotesEvent.java), [CastBallotEvent.java](../src/main/java/net/vekn/vtes/events/CastBallotEvent.java), [PassReferendumImpulseEvent.java](../src/main/java/net/vekn/vtes/events/PassReferendumImpulseEvent.java), dispatched via [GameMessageHandler.java](../src/main/java/net/vekn/vtes/messages/GameMessageHandler.java) and [GameEventHandler.java](../src/main/java/net/vekn/vtes/events/GameEventHandler.java).

---

## 4. Card Coverage

- All 178 Political Action cards in [StandardCardsPoliticalActions.java](../src/main/java/net/vekn/vtes/cards/StandardCardsPoliticalActions.java) use `.political()`.
- Fully wired political actions:
  - *Ancilla Empowerment* (`100065`): Burns 1 pool per minion in `READY` or `TORPOR` controlled by each active Methuselah.
  - *Banishment* (`100131`): Chooses a strictly lower-capacity ready vampire and moves it to `UNCONTROLLED`, unlocked, keeping blood counters and attached cards.
  - *Conservative Agitation* (`100414`): Allocates `activePlayerCount` points across `>= 2` active Methuselahs and burns allocated pool.
  - *Kine Resources Contested* (`101056`): Allocates `4` points across `>= 2` active Methuselahs and burns allocated pool.
  - *Parity Shift* (`101353`): Requires Prince/Justicar and a richer opponent; burns `3` pool from target and distributes up to `3` pool across allocated recipients (or caller by default).
- Fully wired action modifiers and reactions in [StandardCardsActionModifiers.java](../src/main/java/net/vekn/vtes/cards/StandardCardsActionModifiers.java) and [StandardCardsReactions.java](../src/main/java/net/vekn/vtes/cards/StandardCardsReactions.java):
  - *Amici Noctis* (`102274`), *Awe* (`100119`), *Bewitching Oration* (`100157`), *Bribes* (`100251`), *Scalpel Tongue* (`101686`), *Voter Captivation* (`102131`), *Delaying Tactics* (`100519`), and `POST_REFERENDUM` wake guards on *Forced Awakening* (`100760`), *On the Qui Vive* (`101321`), and *Wake with Evening's Freshness* (`102137`).
