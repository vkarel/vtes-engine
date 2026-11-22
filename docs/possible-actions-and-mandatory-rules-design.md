# VTES Rules Engine Design: Possible Game Actions & Mandatory Action Enforcement

## 1. Overview & Design Goals

At any moment during a game, each player has a dynamic set of **possible game actions** determined by:
- **Game-granted intrinsic actions**: Minion actions (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`), uncontrolled crypt actions (`INFLUENCE_TO`, `INFLUENCE_FROM`, `INFLUENCE_OUT`), and player-level built-in actions.
- **Actions granted by cards in play**: Provided abilities on controlled permanents/minions or directly on `PlayerView` (e.g., *Vessel*, *Powerbase: Montreal*, *Judgment: Camarilla Segregation*).
- **Playable cards in `Region.HAND`**: Library cards in `player.hand()` (Master and Event cards usable by `PlayerView`; Action, Political Action, Action Modifier, Reaction, Combat, Equipment, Ally, and Retainer cards usable by controlled minions).

### Separation Between Triggers and Mandatory Game Actions

- **Triggers** ([triggers-design.md](triggers-design.md)) execute automatic rules-engine and triggered effects asynchronously through `GameEventQueue`:
  - **Step 1 of `Phase.UNLOCK`**: Entering `Phase.UNLOCK` automatically fires `TriggerContext.phaseBegin(Phase.UNLOCK, activePlayerId)`, handled by `PlayerView`'s built-in `StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK` trigger to unlock all controlled in-play cards that can unlock normally.
  - Phase-transition refills (`MASTER_ACTIONS`, `TRANSFERS`) and clearing phase/turn/combat usage trackers.
- **Mandatory Game Actions** are player-initiated `GameActionDefinition`s whose `isMandatory(...)` evaluates to `true` in the current game state, such as:
  - **Empty-blood vampire Hunt**: A ready, unlocked vampire with `0` blood during its controller's `Phase.MINION` must attempt to hunt.
  - **In-play mandatory payments**: E.g., paying `1` pool for *each* copy of *Judgment: Camarilla Segregation* in play during `Phase.UNLOCK` if the active player controls a ready non-Camarilla vampire.

### Core Behavioral Rules

1. `PlayerView.possibleGameActions()` gathers usable actions across `PlayerView` itself, all controlled permanents/minions/uncontrolled cards, and playable cards in `player.hand()`.
2. Action legality respects VTES **Never Repeat Action (NRA)** rules (including cards that provide bleed actions such as *Govern the Unaligned* or *Legal Manipulations*, which share the per-minion bleed limit alongside card-level NRA), per-action Modifier/Reaction limits (reset at the end of the action), combat card rules (unlimited unless restricted per round/combat like *Immortal Grapple*), and once-per-game Master/Action limits (*Giant's Blood*, *Open War*).
3. During `Phase.MINION`, if the active player has one or more mandatory game actions and no action is currently open on the stack (`currentGameAction().isEmpty()`), **no other game action may be selected** (only mandatory actions are offered/accepted). Nested responses inside an already open action (Action Modifiers, Reactions, Combat cards, Cancel cards) remain allowed.
4. During all other phases (`UNLOCK`, `MASTER`, `INFLUENCE`, `DISCARD`), mandatory and optional game actions may be **freely mixed** in any order.
5. **No phase can end** (`GameView.setPhase` / `nextPhase` / `SwitchPhaseEvent`) while any active player still has a possible mandatory game action.

---

## 2. Core Contracts (`PossibleGameAction`, `UsageLimit`, `GameActionEntry`, `GameActionDefinition`)

### 2.1 Orthogonal Usage-Limit Model (`UsageScope`, `UsageSubjectScope`, `UsageIdentity`, `UsageLimit`)

A single flat frequency enum cannot simultaneously distinguish NRA per-card (`Heart of the City` with inferior/superior options), shared bleed NRA across distinct action definitions (`BLEED` vs. *Govern the Unaligned* `[dom]` vs. *Legal Manipulations*), NRA per-provided-action (`Powerbase: Montreal` per vampire), per-action Modifiers/Reactions, per-combat-round globals (`Immortal Grapple`), and once-per-game cards (`Giant's Blood`, `Open War`). Therefore usage limits decompose into three orthogonal axes plus an optional shared `targetKey`:

```java
package net.vekn.vtes.enums;

public enum UsageScope {
    UNLIMITED,
    ONCE_PER_COMBAT_ROUND,
    ONCE_PER_COMBAT,
    ONCE_PER_ACTION,
    ONCE_PER_PHASE,
    ONCE_PER_TURN,
    ONCE_PER_GAME
}

public enum UsageSubjectScope {
    GLOBAL,
    PER_PLAYER,
    PER_SUBJECT,
    PER_PROVIDER_AND_SUBJECT
}

public enum UsageIdentity {
    CARD,
    ACTION
}
```

```java
package net.vekn.vtes.effects;

import java.util.Objects;

import net.vekn.vtes.enums.UsageIdentity;
import net.vekn.vtes.enums.UsageScope;
import net.vekn.vtes.enums.UsageSubjectScope;

public record UsageLimit(
        UsageScope scope,
        UsageSubjectScope subjectScope,
        UsageIdentity identity,
        String targetKey) {

    public UsageLimit {
        Objects.requireNonNull(scope, "UsageScope is null");
        Objects.requireNonNull(subjectScope, "UsageSubjectScope is null");
        Objects.requireNonNull(identity, "UsageIdentity is null");
    }

    public UsageLimit(UsageScope scope, UsageSubjectScope subjectScope, UsageIdentity identity) {
        this(scope, subjectScope, identity, null);
    }

    public static UsageLimit unlimited() {
        return new UsageLimit(UsageScope.UNLIMITED, UsageSubjectScope.GLOBAL, UsageIdentity.ACTION, null);
    }

    public static UsageLimit nraCard() {
        return new UsageLimit(UsageScope.ONCE_PER_PHASE, UsageSubjectScope.PER_SUBJECT, UsageIdentity.CARD, null);
    }

    public static UsageLimit nraAction() {
        return new UsageLimit(UsageScope.ONCE_PER_PHASE, UsageSubjectScope.PER_SUBJECT, UsageIdentity.ACTION, null);
    }

    public static UsageLimit nraSharedAction(String sharedActionId) {
        Objects.requireNonNull(sharedActionId, "SharedActionId is null");
        return new UsageLimit(UsageScope.ONCE_PER_PHASE, UsageSubjectScope.PER_SUBJECT, UsageIdentity.ACTION,
                sharedActionId);
    }

    public static UsageLimit nraBleed() {
        return nraSharedAction(StandardGameActions.BLEED);
    }

    public static UsageLimit nraProvidedAction() {
        return new UsageLimit(UsageScope.ONCE_PER_PHASE, UsageSubjectScope.PER_PROVIDER_AND_SUBJECT,
                UsageIdentity.ACTION, null);
    }

    public static UsageLimit oncePerActionPerSubjectCard() {
        return new UsageLimit(UsageScope.ONCE_PER_ACTION, UsageSubjectScope.PER_SUBJECT, UsageIdentity.CARD, null);
    }

    public static UsageLimit oncePerPhasePerProvider() {
        return new UsageLimit(UsageScope.ONCE_PER_PHASE, UsageSubjectScope.PER_PROVIDER_AND_SUBJECT,
                UsageIdentity.ACTION, null);
    }

    public static UsageLimit oncePerTurnPerProvider() {
        return new UsageLimit(UsageScope.ONCE_PER_TURN, UsageSubjectScope.PER_PROVIDER_AND_SUBJECT,
                UsageIdentity.ACTION, null);
    }

    public static UsageLimit oncePerCombatRoundGlobal() {
        return new UsageLimit(UsageScope.ONCE_PER_COMBAT_ROUND, UsageSubjectScope.GLOBAL, UsageIdentity.CARD, null);
    }

    public static UsageLimit oncePerCombatPerSubject() {
        return new UsageLimit(UsageScope.ONCE_PER_COMBAT, UsageSubjectScope.PER_SUBJECT, UsageIdentity.CARD, null);
    }

    public static UsageLimit oncePerGameGlobal() {
        return new UsageLimit(UsageScope.ONCE_PER_GAME, UsageSubjectScope.GLOBAL, UsageIdentity.CARD, null);
    }
}
```

### 2.2 Automatic Defaults by Action Type & Compound Bleed Limits

`GameActionDefinitionBuilder.build()` and `CardBuilder.build()` apply VTES defaults automatically so all ~3,567 card definitions inherit correct tracking without manual annotations on every card, while compound limits (such as `.bleedAction()`) append additional rules onto the same action:

| Action Classification | Default `UsageLimit`(s) | Rationale |
| :--- | :--- | :--- |
| `GameActionType.ACTION` — card self action (`.gameAction(...)`) | `nraCard()` | NRA per minion per phase across all modes/copies of that card (`CARD` ID) |
| `GameActionType.ACTION` — card bleed action (`.bleedAction()`) | `nraCard()` **+** `nraBleed()` | Blocks repeating that card (any mode/copy) **and** blocks any other bleed action (`standard_bleed` or another bleed card) for that minion |
| `GameActionType.ACTION` — provided action (`.providedGameAction(...)`, e.g., *Powerbase: Montreal* `101439`) | `nraProvidedAction()` | Each vampire can attempt that location's steal/provided action once per Minion phase |
| `GameActionType.ACTION` — built-in without card (`BLEED`, `DIABLERIE`) | `nraAction()` | Each minion can bleed or attempt diablerie once per Minion phase |
| `GameActionType.ACTION` — NRA exceptions (`HUNT`, `RESCUE`) | `unlimited()` | Explicitly overrides default via `.unlimited()` |
| `GameActionType.MODIFIER` | `oncePerActionPerSubjectCard()` | Each minion uses a given modifier card at most once per action; resets when action ends |
| `GameActionType.REACTION` | `oncePerActionPerSubjectCard()` | Each reacting minion uses a given reaction card at most once per action; resets when action ends |
| `GameActionType.COMBAT` | `unlimited()` | Multiple same combat cards allowed unless card opts into `.oncePerCombatRoundGlobal()` (e.g., *Immortal Grapple* `100959`) or `.oncePerCombatPerSubject()` |
| `GameActionType.MASTER` | `unlimited()` | Already gated by `MASTER_ACTIONS`; cards like *Giant's Blood* (`100824`) opt into `.oncePerGameGlobal()` |
| `GameActionType.USE` | `unlimited()` | Permanents/abilities opt into `.oncePerPhasePerProvider()` (e.g., *Camarilla Segregation*) or `.oncePerTurnPerProvider()` as needed |
| `GameActionType.EVENT` | `unlimited()` | No repetition limit by default |

`GameView.canUseAction(...)` requires **every** limit in `def.usageLimits()` to be currently unused, and `GameView.recordActionUsed(...)` records **every** non-`UNLIMITED` limit in `def.usageLimits()` when the action commits.

### 2.3 `PossibleGameAction` Record

```java
package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.messages.ChooseGameAction;

public record PossibleGameAction(
        UUID providerId,
        UUID subjectId,
        GameActionDefinition definition,
        boolean mandatory) {

    public PossibleGameAction {
        Objects.requireNonNull(providerId, "ProviderId is null");
        Objects.requireNonNull(subjectId, "SubjectId is null");
        Objects.requireNonNull(definition, "GameActionDefinition is null");
    }

    public String actionId() {
        return definition.id();
    }

    public ChooseGameAction toChooseGameAction(UUID gameId, UUID playerId) {
        return ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(playerId)
                .providerId(providerId)
                .subjectId(subjectId)
                .actionId(actionId())
                .build();
    }
}
```

### 2.4 Uniform `(providerId, subjectId, usabilityTarget)` Mapping

Every action source maps uniformly onto `(providerId, subjectId, usabilityTarget)`:

| Action Source | `providerId` | `subjectId` | `usabilityTarget` | Hand Card Moved to `AS_IS_PLAYED` |
| :--- | :--- | :--- | :--- | :--- |
| Player intrinsic action | `player.id` | `player.id` | `player` | None |
| Minion / uncontrolled intrinsic action | `entity.id` | `entity.id` | `entity` | None |
| Card in play -> Player (e.g., *Camarilla Segregation* `#1` vs `#2`) | `cardInPlay.id` | `player.id` | `player` | None |
| Card in play -> Permanent / Minion (e.g., *Powerbase: Montreal* `101439`) | `cardInPlay.id` | `permanent.id` | `permanent` | None |
| Player-scoped card in `HAND` (Master / Out-of-Turn Master / Event) | `handCard.id` | `handCard.id` | `player` | `subject` (`handCard`) |
| Minion-scoped card in `HAND` (Action / Bleed Card / Modifier / Reaction / Combat / Equipment / Ally / Retainer) | `handCard.id` | `minion.id` | `minion` | `provider` (`handCard`) |

### 2.5 Preserving `providerId` in `GameActionMap`

`GameActionMap` already keys entries by `(UUID providerId, String gameActionId)`, so multiple copies of a card in play are stored independently. Expose `providerId` cleanly alongside `.values()`:

```java
// Record inside net.vekn.vtes.model.GameActionMap:
public record GameActionEntry(UUID providerId, GameActionDefinition definition) {
}

public List<GameActionEntry> entries() { ... }
```

Add `List<GameActionEntry> gameActionEntries()` on `View`.

### 2.6 `GameActionDefinition` & `GameActionDefinitionBuilder` Extensions

Extend `GameActionDefinition` with provider-aware usability, dynamic mandatory evaluation, and usage limits (with backwards-compatible default methods):

```java
default boolean isUsable(Game game, View provider, View subject) {
    return isUsable(game, subject);
}

default boolean isMandatory(Game game, View subject) {
    return false;
}

default boolean isMandatory(Game game, View provider, View subject) {
    return isMandatory(game, subject);
}

default List<UsageLimit> usageLimits() {
    return List.of();
}
```

Add fluent methods on `GameActionDefinitionBuilder`:
- `.mandatory()` / `.mandatory(boolean)`
- `.mandatory(BiPredicate<Game, View>)` / `.mandatory(Predicate<View>)`
- `.usageLimit(UsageLimit)` (overrides automatic type default) and `.addUsageLimit(UsageLimit)` (appends additional compound limits alongside defaults)
- `.bleedAction()` — appends `UsageLimit.nraBleed()` alongside the card/provided action's default NRA limit (`nraCard()` or `nraProvidedAction()`) rather than replacing it
- Shorthands: `.unlimited()`, `.oncePerPhasePerProvider()`, `.oncePerTurnPerProvider()`, `.oncePerCombatRoundGlobal()`, `.oncePerCombatPerSubject()`, `.oncePerGameGlobal()`

### 2.7 Optional `providerId` on `ChooseGameAction` & `GameActionView`

Extend `ChooseGameAction` with an optional `UUID providerId` field stored in `Attributes.PROVIDER` on `GameActionView`:
- When `ChooseGameAction.providerId()` is omitted (`null`), `GameView.newGameAction` defaults `providerId` to `subjectId != null ? subjectId : playerId` so all existing callers remain 100% backwards-compatible.
- `GameActionView` exposes `Optional<UUID> providerId()` and `Optional<View> provider()`.

---

## 3. Required Fixes to Existing `View`, `StandardGameActions` & `StandardCards*`

1. **Allow `PlayerView` to Receive `providedGameActions` ([View.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L765-L798))**:
   - Replace `target.isInPlay() && !target.isContested()` in `assignProvidedGameActions()` and `receiveProvidedGameActions()` with `canReceiveProvidedGameActions()` returning `(isInPlay() && !isContested()) || (type() == EntityType.PLAYER && !isOusted())` so cards in play can grant actions to players *(paired with `GameView.oustPlayer` `OUSTED` tracking & `PlayerView.myCardsInRegion` entity-type expansion in [cleanup-and-refactoring-plan.md](cleanup-and-refactoring-plan.md))*.
2. **Intrinsic Actions Hook on `View` (`intrinsicGameActionIds()`)**:
   - Allow `PlayerView` (which has no `Card`) to contribute game-granted player actions in `assignSelfGameActions()` under `providerId = id()`.
3. **Active-Player Guard, NRA Exceptions & Conditional Mandatory `HUNT` ([StandardGameActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L89-L91))**:
   - Add `isActivePlayer()` to `READY_MINION_ACTION` (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`) and `INFLUENCE_TO` / `INFLUENCE_FROM` / `INFLUENCE_OUT` so a non-active player's 0-blood vampire never reports usable or mandatory actions on another player's turn.
   - Mark `hunt()` and `rescue()` explicitly with `.unlimited()` (overriding default NRA for `GameActionType.ACTION`).
   - Update `hunt()` with `.mandatory((game, subject) -> subject.optionalInteger(Attributes.BLOOD, 0) <= 0)`.
4. **Card-Specific Usage Limit Overrides in `StandardCards*`**:
   - **Bleed Action Cards**:
     - *Govern the Unaligned* (`100845`, [StandardCardsActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActions.java#L2159)): inferior `[dom]` bleed mode calls `.bleedAction()` (holding both `nraCard()` and `nraBleed()`), while superior `[DOM]` non-bleed mode keeps only default `nraCard()`.
     - *Legal Manipulations* (`101089`, [StandardCardsActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActions.java#L2751)): both `[pre]` and `[PRE]` modes provide bleed actions and call `.bleedAction()`.
   - *Judgment: Camarilla Segregation* (`101028`, [StandardCardsActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActions.java#L2592)): `.providedGameAction(...)` with `.use()`, `.mandatory()`, `.oncePerPhasePerProvider()`.
   - *Powerbase: Montreal* (`101439`, [StandardCardsMasters.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsMasters.java#L3185)): steal ability declared with `.providedGameAction(...)` inheriting `UsageLimit.nraProvidedAction()`.
   - *Immortal Grapple* (`100959`, [StandardCardsCombat.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsCombat.java#L2344)): `.oncePerCombatRoundGlobal()`.
   - *Giant's Blood* (`100824`, [StandardCardsMasters.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsMasters.java#L1689)): `.oncePerGameGlobal()`.
   - *Open War* (`101324`, [StandardCardsActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActions.java#L3356)): `.oncePerGameGlobal()` (alongside NRA).
5. **Hand-Card Play Validation & `Region.AS_IS_PLAYED` Transition (`GameView.newGameAction` & `GameActionView.initGameAction`)**:
   - Enforce `controllerId.equals(cardView.controllerId())` for both `subjectView` and `providerView` when either is a `CARD` in `Region.HAND`.
   - Move whichever view (`subject()` for Master/Event, or `provider()` for Minion card with `subject = minion`) is a `CARD` in `Region.HAND` to `Region.AS_IS_PLAYED` during `initGameAction()`.

---

## 4. Gathering Possible Game Actions on `PlayerView`

Add the following API to `PlayerView` (following `AGENTS.md` naming conventions without `get` prefixes):

- **`List<View> controlledPermanents()`**: All non-contested controlled views in `Region.READY`, `Region.TORPOR`, `Region.IN_PLAY` (`CARD`, `MINION`, `PERMANENT`), plus controlled `Region.UNCONTROLLED` crypt cards.
- **`List<PossibleGameAction> allUsableGameActions()`**: Collects every currently legal action from all three sources, filtering by `def.isUsable(game(), provider, usabilityTarget)` and `gameView.canUseAction(provider, subject, id(), def)`:
  1. **Player-level actions (`this`)**: Iterates `this.gameActionEntries()`. Includes game-granted player actions and in-play cards granting actions to `PlayerView` (e.g., *Camarilla Segregation* `#1` and `#2`), while excluding automatic draw-orchestration actions (`def.drawRole() != DrawActionRole.NONE`, which `GameEventHandler.handleDrawToHandSize` initiates directly via `GameView.newGameAction(...)` per [draw-and-discard-design.md](draw-and-discard-design.md)). Note that `StandardGameActions.DISCARD_CARD` itself carries no intrinsic usability requirements; any Discard-phase-specific gating or per-phase discard limit, if needed later, can be layered externally when Discard-phase turn orchestration is wired.
  2. **Controlled permanents & uncontrolled cards**: For each `View permanent` in `controlledPermanents()`, iterates `permanent.gameActionEntries()`.
  3. **Playable cards in `hand()`**: For each `CardView handCard` in `hand()`, iterates `handCard.card().gameActions(game())`:
     - If `def.isAssignable(game(), this)` -> checks `def.isUsable(game(), handCard, this)` and `canUseAction(handCard, this, playerId, def)`; emits `PossibleGameAction(handCard.id(), handCard.id(), def, def.isMandatory(game(), handCard, this))`.
     - Else for each `View target` in controlled minions/permanents where `def.isAssignable(game(), target)` -> checks `def.isUsable(game(), handCard, target)` and `canUseAction(handCard, target, playerId, def)`; emits `PossibleGameAction(handCard.id(), target.id(), def, def.isMandatory(game(), handCard, target))`.
- **`List<PossibleGameAction> mandatoryGameActions()`**: Filters `allUsableGameActions()` to `PossibleGameAction::mandatory`.
- **`boolean hasMandatoryGameActions()`**: Returns `!mandatoryGameActions().isEmpty()`.
- **`List<PossibleGameAction> possibleGameActions()`**:
  - When `game().view().phase() == Phase.MINION && game().view().currentGameAction().isEmpty() && hasMandatoryGameActions()`, returns **only** `mandatoryGameActions()`.
  - Otherwise (all other phases, no mandatory actions in `MINION`, or nested response while `currentGameAction().isPresent()`), returns `allUsableGameActions()` with mandatory and optional actions freely mixed.

---

## 5. Mandatory Enforcement Rules & Phase-End Guard (`GameView`)

### 5.1 Step 1 of `Phase.UNLOCK`

Unlocking all controlled cards that can unlock is handled automatically as Step 1 of `Phase.UNLOCK` via `PlayerView`'s `StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK` trigger (see [triggers-design.md](triggers-design.md)). Afterward, Unlock-phase mandatory and optional game actions may be resolved in any order before ending `Phase.UNLOCK`.

### 5.2 Minion Phase Top-Level Exclusivity (`GameView.newGameAction`)

Inside `GameView.newGameAction(ChooseGameAction)`:
1. Resolve `providerView` (from `message.providerId()` if non-null, otherwise defaulting to `subjectView != null ? subjectView : playerView`).
2. Enforce hand-card ownership (`controllerId`) on both `subjectView` and `providerView` when either is in `Region.HAND`.
3. Evaluate `def.isAssignable(game(), usabilityTarget)`, `def.isUsable(game(), providerView, usabilityTarget)`, and `canUseAction(providerView, usabilityTarget, controllerId, def)`.
4. **Minion-phase mandatory check**: If `phase() == Phase.MINION && currentGameAction().isEmpty()` and `playerView.hasMandatoryGameActions()`, require `def.isMandatory(game(), providerView, usabilityTarget)`, throwing `EngineInvalidArgumentException` via `TraceContext` otherwise. Nested responses (`currentGameAction().isPresent()`) bypass top-level exclusivity so Modifiers, Reactions, Combat, and Cancel cards can be played normally during a mandatory action.

### 5.3 Phase-End Guard (`GameView.setPhase` / `nextPhase`)

Before transitioning out of the current phase in `GameView.setPhase(Phase nextPhase)` (when `previous != nextPhase`) and before ending `Phase.DISCARD` in `GameView.nextPhase()` (`Events.endOfTurn`):
- Check whether any non-ousted player in `players()` currently has `hasMandatoryGameActions()`.
- If any mandatory action remains unresolved, throw `EngineInvalidArgumentException` via `TraceContext` (`"Cannot end phase ${phase}: mandatory game actions remain"`).

```mermaid
flowchart TD
    Choose["ChooseGameAction -> GameView.newGameAction"] --> BaseGuard["Check Hand Ownership + isAssignable + isUsable + canUseAction"]
    BaseGuard --> StackCheck{"Phase == MINION and currentGameAction empty and hasMandatory?"}
    StackCheck -- "Yes and chosen is optional" --> RejectAction["Throw EngineInvalidArgumentException"]
    StackCheck -- "No or chosen is mandatory" --> OpenAction["Register GameActionView & initGameAction"]

    EndPhase["GameView.setPhase or nextPhase past DISCARD"] --> AnyMand{"Any player has mandatoryGameActions?"}
    AnyMand -- Yes --> RejectPhase["Throw EngineInvalidArgumentException (Cannot end phase)"]
    AnyMand -- No --> Transition["Transition Phase & Fire PHASE_END / PHASE_BEGIN Triggers"]
```

---

## 6. Serialized Usage Tracking, Commit Timing & Walkthroughs

### 6.1 Six Serialized Trackers on `Game` (`GameView`)

Store completed usage tokens on the `Game` entity (alongside `Attributes.PROVIDER` on `GameActionView`), ensuring 100% JSON serializability:

| Attribute Constant | Serialized Key | Cleared When |
| :--- | :--- | :--- |
| `Attributes.COMBAT_ROUND_USED_ACTIONS` | `"combatRoundUsedActions"` | Combat round ends (or combat ends) |
| `Attributes.COMBAT_USED_ACTIONS` | `"combatUsedActions"` | Combat ends |
| `Attributes.ACTION_USED_ACTIONS` | `"actionUsedActions"` | Root action exits stack (`game.removeGameAction(actionView)` returns `true`) |
| `Attributes.PHASE_USED_ACTIONS` | `"phaseUsedActions"` | `PHASE_END` (`GameView.setPhase` / `nextTurn`) |
| `Attributes.TURN_USED_ACTIONS` | `"turnUsedActions"` | Turn ends (`GameView.nextTurn` -> `EndOfTurnEvent`) |
| `Attributes.GAME_USED_ACTIONS` | `"gameUsedActions"` | **Never cleared** (persists for the entire match) |

### 6.2 Collision-Free Key Format

Each `UsageLimit(scope, subjectScope, identity, targetKey)` produces a deterministic string token checked against the attribute corresponding to `scope`:

1. **`targetToken`**:
   - If `limit.targetKey() != null`, use `limit.targetKey()` directly as the identifier (producing `"action:" + limit.targetKey()` when `identity == UsageIdentity.ACTION`, e.g., `"action:standard_bleed"` for `UsageLimit.nraBleed()`, or `"card:" + limit.targetKey()` when `identity == UsageIdentity.CARD`).
   - Otherwise resolve from `limit.identity()`:
     - `CARD` -> `"card:" + cardId` (resolving `cardId` from `provider` if it is a `CARD`, else `subject` if it is a `CARD`, falling back to `"action:" + def.id()` when neither has a card ID). Ensures multi-mode cards like *Heart of the City* (`100904`) and multiple physical copies share one limit.
     - `ACTION` -> `"action:" + def.id()`.
2. **Prefix** from `limit.subjectScope()`:
   - `GLOBAL`: `"global:" + targetToken`
   - `PER_PLAYER`: `"player:" + playerId + ":" + targetToken`
   - `PER_SUBJECT`: `"subject:" + subjectId + ":" + targetToken`
   - `PER_PROVIDER_AND_SUBJECT`: `"provider:" + providerId + ":subject:" + subjectId + ":" + targetToken`

### 6.3 Commit Timing (Committed vs. Cancelled)

Usage keys are recorded when an action **commits** (transitions out of `CANCEL_WINDOW` to `GameActionState.READY` in `closeCancelWindow`, or before evaluating in `handleGameActionFinalize` / immediately for `USE` actions which skip `CANCEL_WINDOW`):
- **Pre-evaluation snapshot**: Capture `cardId`, `providerId`, `subjectId`, and `controllerId` before `definition.evaluate(...)` runs in case evaluation moves or destroys the card/entity.
- **Blocked actions ARE recorded**: A blocked *Bleed* or blocked *Powerbase: Montreal* already passed its cancel window (`READY`) and was attempted on the table, so the acting minion **cannot repeat it** under NRA even though the action failed to resolve unblocked.
- **Cancelled actions are NOT recorded**: An action cancelled in `CANCEL_WINDOW` (`GameActionState.CANCELLED`, e.g., via *Sudden Reversal* or *Direct Intervention*) never reaches `READY` evaluation, so a cancelled *Giant's Blood* / *Open War* does not lock out the rest of the game, a cancelled bleed card (*Govern the Unaligned*) does not consume the minion's bleed, and a cancelled mandatory action is not falsely marked satisfied.

### 6.4 Rule Verification Matrix

| Scenario | Type & Override | `UsageLimit` (`Scope`, `Subject`, `Identity`, `TargetKey`) | Key(s) Written on Commit | Bucket |
| :--- | :--- | :--- | :--- | :--- |
| Multi-mode Action card (*Heart of the City*) | `ACTION` (self default) | `ONCE_PER_PHASE, PER_SUBJECT, CARD, null` | `subject:<minion>:card:100904` | `PHASE_USED_ACTIONS` |
| Standard `BLEED` | `ACTION` (built-in default) | `ONCE_PER_PHASE, PER_SUBJECT, ACTION, null` | `subject:<minion>:action:standard_bleed` | `PHASE_USED_ACTIONS` |
| *Govern the Unaligned* (`100845`, `[dom]` bleed mode) | `ACTION` + `.bleedAction()` | `nraCard()` **+** `nraBleed()` (`..., "standard_bleed"`) | `subject:<minion>:card:100845` **&** `subject:<minion>:action:standard_bleed` | `PHASE_USED_ACTIONS` |
| *Govern the Unaligned* (`100845`, `[DOM]` non-bleed mode) | `ACTION` (self default) | `ONCE_PER_PHASE, PER_SUBJECT, CARD, null` | `subject:<minion>:card:100845` | `PHASE_USED_ACTIONS` |
| `HUNT` & `RESCUE` | `ACTION` + `.unlimited()` | `UNLIMITED` | *(none)* | — |
| *Powerbase: Montreal* (`101439`) | `ACTION` (`.providedGameAction`) | `ONCE_PER_PHASE, PER_PROVIDER_AND_SUBJECT, ACTION, null` | `provider:<montreal>:subject:<minion>:action:101439` | `PHASE_USED_ACTIONS` |
| 2× *Camarilla Segregation* (`101028`) | `USE` + `.oncePerPhasePerProvider()` | `ONCE_PER_PHASE, PER_PROVIDER_AND_SUBJECT, ACTION, null` | `provider:<seg1>:subject:<p1>:action:101028_pay_pool` | `PHASE_USED_ACTIONS` |
| Action Modifier card | `MODIFIER` (default) | `ONCE_PER_ACTION, PER_SUBJECT, CARD, null` | `subject:<minion>:card:<id>` | `ACTION_USED_ACTIONS` |
| Reaction card | `REACTION` (default) | `ONCE_PER_ACTION, PER_SUBJECT, CARD, null` | `subject:<minion>:card:<id>` | `ACTION_USED_ACTIONS` |
| Normal Combat card | `COMBAT` (default) | `UNLIMITED` | *(none — playable repeatedly)* | — |
| *Immortal Grapple* (`100959`) | `COMBAT` + `.oncePerCombatRoundGlobal()` | `ONCE_PER_COMBAT_ROUND, GLOBAL, CARD, null` | `global:card:100959` | `COMBAT_ROUND_USED_ACTIONS` |
| *Giant's Blood* (`100824`) | `MASTER` + `.oncePerGameGlobal()` | `ONCE_PER_GAME, GLOBAL, CARD, null` | `global:card:100824` | `GAME_USED_ACTIONS` |
| *Open War* (`101324`) | `ACTION` + `.oncePerGameGlobal()` | `ONCE_PER_GAME, GLOBAL, CARD, null` (with NRA) | `global:card:101324` | `GAME_USED_ACTIONS` |

### 6.5 Walkthrough 1: Empty-Blood Vampire Hunt in `Phase.MINION`

Setup: Active player P1 has ready unlocked Vamp A (`blood = 0`) and Vamp B (`blood = 3`) during `Phase.MINION`.
1. `p1.possibleGameActions()` returns **only** `[Vamp A -> HUNT (mandatory)]`.
2. Selecting `BLEED` with Vamp B throws `EngineInvalidArgumentException`.
3. Selecting `HUNT` with Vamp A succeeds (`HUNT` opens on stack). While `HUNT` is open (`currentGameAction().isPresent()`), nested Action Modifiers in hand may still be played on Vamp A's hunt (each once via `ACTION_USED_ACTIONS`).
4. When the root `HUNT` finishes (`game.removeGameAction` returns `true`), `ACTION_USED_ACTIONS` clears automatically. Because `HUNT` is `.unlimited()`, Vamp A can hunt again if later needed (and once `blood > 0`, `HUNT` is no longer mandatory, allowing `Phase.MINION` to end).

### 6.6 Walkthrough 2: Two Copies of *Judgment: Camarilla Segregation* in `Phase.UNLOCK`

1. Entering `Phase.UNLOCK` runs `UNLOCK_PHASE_BEGIN_UNLOCK`, unlocking P1's Sabbat vampire and *Vessel*.
2. `p1.possibleGameActions()` includes `[seg1 pay (mandatory), seg2 pay (mandatory), vessel use (optional), ...]`.
3. P1 mixes optional *Vessel* and pays `seg1` (`providerId = seg1.id`): `USE` commits immediately, writing `"provider:<seg1>:subject:<p1>:action:101028_pay_pool"` to `PHASE_USED_ACTIONS`.
4. `nextPhase()` still throws `EngineInvalidArgumentException` because `seg2` remains usable & mandatory. Paying `seg2` clears `hasMandatoryGameActions()`, allowing `Phase.UNLOCK` to end and clearing `PHASE_USED_ACTIONS`.

### 6.7 Walkthrough 3: NRA, Shared Bleed NRA, Modifiers/Reactions, Combat & Once-Per-Game Limits

1. **NRA across modes & providers**: Vamp A unlocks after playing *Heart of the City* (`100904`, inferior). `"subject:<vampA>:card:100904"` is in `PHASE_USED_ACTIONS`, so Vamp A cannot play superior mode or a second copy of *Heart of the City* this Minion phase—yet Vamp B *can* play *Heart of the City*. Likewise, if Vamp A attempts *Powerbase: Montreal* (`101439`)—even if blocked—Vamp A cannot repeat it this phase, whereas Vamp B can still attempt *Powerbase: Montreal* (`"provider:<montreal>:subject:<vampB>:..."` is unused), and Vamp A can perform `HUNT` or `RESCUE` multiple times (`.unlimited()`).
2. **Shared Bleed NRA (*Govern the Unaligned* `100845`)**:
   - *Case A (`[dom]` bleed first)*: Vamp A commits *Govern the Unaligned* at `[dom]` (`.bleedAction()`), writing **both** `"subject:<vampA>:card:100845"` and `"subject:<vampA>:action:standard_bleed"` into `PHASE_USED_ACTIONS`. After unlocking, Vamp A is blocked from default `BLEED`, from any other bleed action card (*Legal Manipulations* `101089`), and from reusing *Govern the Unaligned* in either `[dom]` or `[DOM]` mode for that Minion phase.
   - *Case B (default `BLEED` first)*: Vamp A commits `standard_bleed`, writing `"subject:<vampA>:action:standard_bleed"`. After unlocking, Vamp A cannot play *Govern the Unaligned* at `[dom]` (shares `nraBleed()`), **but can still** play *Govern the Unaligned* at superior `[DOM]` (non-bleed superior mode has only `nraCard()`).
   - *Case C (`[DOM]` non-bleed first)*: Vamp A commits *Govern the Unaligned* at superior `[DOM]`, writing only `"subject:<vampA>:card:100845"`. After unlocking, Vamp A cannot reuse *Govern the Unaligned* in either `[dom]` or `[DOM]` mode, **but can still** perform a default `BLEED` or play another bleed action card (*Legal Manipulations* `101089`).
3. **Modifiers & Reactions**: During a Bleed, Vamp A uses *Conditioning* once and defending Vamp B uses *Deflection* once (recorded in `ACTION_USED_ACTIONS`). Neither can play a second copy during that action; once `game.removeGameAction` empties the action stack, `ACTION_USED_ACTIONS` clears for the next action.
4. **Combat**: Combat cards default to `UNLIMITED` so a minion can play multiple Strikes/Maneuvers of the same card in a round/combat, whereas *Immortal Grapple* (`100959`) writes `"global:card:100959"` into `COMBAT_ROUND_USED_ACTIONS`.
5. **Once per Game**: Resolving *Giant's Blood* (`100824`) or *Open War* (`101324`) writes `"global:card:100824"` / `"global:card:101324"` to `GAME_USED_ACTIONS`, preventing any player from playing another copy for the remainder of the match unless a previous attempt was `CANCELLED` before committing.

---

## 7. Phased Implementation Plan

Following [AGENTS.md](file:///home/karel/vtes-projects/vtes-engine/AGENTS.md) (`<= 10` files per batch, full Javadoc, unit tests for all methods):

1. **Batch 1 — Core Contracts & Usage-Limit Model (≤ 10 files)**
   - `UsageScope`, `UsageSubjectScope`, `UsageIdentity`, `UsageLimit` (`targetKey`, `nraSharedAction`, `nraBleed`), `PossibleGameAction`, `GameActionMap.GameActionEntry` + `entries()`, `GameActionDefinition` (`isUsable` with provider, `isMandatory`, `usageLimits`), `GameActionDefinitionBuilder` (automatic defaults by `GameActionType`, `.mandatory(...)`, `.usageLimit(...)`, `.bleedAction()`, shorthands), `Attributes` (`PROVIDER` + 6 `*_USED_ACTIONS` keys), plus unit tests.
2. **Batch 2 — `View`/`PlayerView` Gathering, Hand Actions & Card Overrides (≤ 10 files)**
   - `View` (`canReceiveProvidedGameActions`, `intrinsicGameActionIds`, `gameActionEntries`), `PlayerView` (`controlledPermanents`, `allUsableGameActions`, `mandatoryGameActions`, `hasMandatoryGameActions`, `possibleGameActions`), `CardBuilder` (default `nraProvidedAction()` for `providedGameAction` `ACTION`s), `StandardGameActions` (`isActivePlayer()` on `READY_MINION_ACTION` & `INFLUENCE_*`, `.unlimited()` on `hunt()`/`rescue()`, conditional `.mandatory(...)` on `hunt()`), `StandardCards*` annotations (*Govern the Unaligned* `100845`, *Legal Manipulations* `101089`, *Judgment: Camarilla Segregation* `101028`, *Powerbase: Montreal* `101439`, *Immortal Grapple* `100959`, *Giant's Blood* `100824`, *Open War* `101324`), plus unit tests.
3. **Batch 3 — `GameView` Serialized Tracking, Enforcement & Phase-End Guard (≤ 10 files)**
   - `ChooseGameAction` (`providerId`), `GameActionView` (`providerId()`, `provider()`, hand-card `AS_IS_PLAYED` support for both `subject()` and `provider()`), `GameView` (all 6 `*_USED_ACTIONS` helpers, `canUseAction`, `recordActionUsed`, `newGameAction` Minion-phase mandatory & usage-limit guard, `setPhase`/`nextPhase` phase-end mandatory guard), `Game.removeGameAction` clearing `ACTION_USED_ACTIONS` when stack empties, `GameEventHandler` recording committed actions (`READY` / `USE`), end-to-end unit tests & updating [game-action-and-effect-design.md](game-action-and-effect-design.md).
