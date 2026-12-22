# VTES Rules Engine Design: Minion Action Subsystem

## 1. Overview & Design Goals

This document specifies the **Minion Action Subsystem** for *Vampire: The Eternal Struggle*, governing minion actions declared during `Phase.MINION`—both built-in actions (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE` in [StandardGameActions.java](../src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L312-L361)) and library Action cards or provided permanent actions (`GameActionType.ACTION`).

Per [AGENTS.md](../AGENTS.md), the design enforces:
- **100% Serializability**: All durable action state lives inside `Entity` attributes using `UUID`, `String`, enum names, and integer/boolean strings. Static definitions and cached view lists are re-bound non-mutatingly inside `reconcile()`.
- **Clean Separation (`GameActionView` vs. `ActionView`)**:
  - [GameActionView](../src/main/java/net/vekn/vtes/views/GameActionView.java) (`EntityType.GAME_ACTION`) handles **card/ability invocation**: moving a card in `HAND` to `Region.AS_IS_PLAYED`, gathering required arguments (`TARGET_PLAYER`, `TARGET_MINION`, `TARGET_CARD`, etc.), and running `GameWindow.CANCEL_WINDOW` (e.g., *Direct Intervention* or card-cancel checks).
  - [ActionView](../src/main/java/net/vekn/vtes/views/ActionView.java) (`EntityType.ACTION`) is created **once the initiating `GameActionView` commits as `GameActionState.READY`** and holds the ongoing minion action context across `SELECT_BLOCKERS`, `BLOCK_ATTEMPT`, `BLOCKS_DECLINED`, `RESOLVING`, and `RESOLVED`.
- **Nested Modifiers & Reactions Without Stack Deadlock**: Because the originating `GameActionView` creates `ActionView` and then pops off the `GAME_ACTION` stack, acting and defending minions play Action Modifiers (`GameActionType.MODIFIER`) and Reactions (`GameActionType.REACTION`) as independent `GameActionView` invocations (each gathering its own arguments and passing `CANCEL_WINDOW`), which attach durable `ActionEffectView` children (`EntityType.ACTION_EFFECT`) onto `ActionView`.
- **Strict Multi-Player VTES Impulse & Dedicated Control Messages**: Impulse cycles across all active players (`ActionView.impulseOrder()`), allowing non-involved Methuselahs to play wake and reaction cards (e.g., *On the Qui Vive* + *Tourette's Voice* `[MEL]`, or cross-table block cards in Tier 2), while blocking order follows strict Tier-1 normal blockers -> Tier-2 cross-table blockers (*Eagle's Sight* `[AUS]`, *Falcon's Eye* `[SPI]`, vampire *Anneke*). Action control flows via `PassActionImpulse` and dedicated control messages (`DeclareBlock`, `CeaseBlock`, `DeclineBlocks`, `DeclareBlocked`) cleanly separated from `GameActionDefinition` card/ability plays. *(Following an `ActionOutcome.BLOCKED` result, the Combat subsystem will integrate next.)*

---

## 2. Two-Tier Action Model & Serialization (`ActionView` & `ActionEffectView`)

### 2.1 Lifecycle Hand-off from `GameActionView` to `ActionView`

When a player selects an action (`ChooseGameAction` -> [GameView.newGameAction](../src/main/java/net/vekn/vtes/views/GameView.java#L200-L257)):
1. `GameActionView` initializes (`EntityType.GAME_ACTION`, `type = GameActionType.ACTION`), moving any hand card (whether `subject` or `provider`) to `Region.AS_IS_PLAYED`.
2. `GameActionView` collects all declared arguments (`TARGET_PLAYER`, `TARGET_MINION`, `TARGET_CARD`, etc.).
3. `GameActionView` opens `GameWindow.CANCEL_WINDOW`.
   - If `CANCELLED`: `handleGameActionFinalize` moves the `AS_IS_PLAYED` card to `Region.ASH_HEAP` without locking the minion or creating an `Action` entity.
   - If `READY`: [GameEventHandler.handleGameActionFinalize](../src/main/java/net/vekn/vtes/events/GameEventHandler.java) evaluates `actionView.definition().evaluate(game, actionView)`, which for `GameActionType.ACTION` delegates to `ActionView.createFrom(game, actionView, actionDef)`:
     - Creates and registers a new `EntityType.ACTION` (`ActionView`), persisting `ACTION_DEFINITION_ID`, `CARD_ID` (if card-backed), `SOURCE_CARD` (physical card/permanent UUID if present), `SUBJECT` / `ACTING_MINION`, `ACTING_PLAYER`, `EFFECT_LEVEL`, and **all gathered arguments** onto the `Action` entity (`GameActionView` becomes obsolete and is removed from the stack).
     - Sets `Attributes.CURRENT_ACTION` on `GameView` to the new `Action` entity UUID.
     - Locks the acting minion (`LOCKED = true`) when `actionDef.locksActingMinion()` is `true` (default for minion actions).
     - Computes initial `DIRECTED` flag (`actionDef.isDirected(game, actionView)` using `effectiveTargetPlayerId()` across `TARGET_PLAYER` / `TARGET_MINION` / `TARGET_CARD` / `TARGET`) and Tier-1 `BLOCKING_ORDER`. If `BLOCKING_ORDER` is non-empty, enters `ActionState.SELECT_BLOCKERS` with `CURRENT_BLOCKING_PLAYER = order.getFirst()`, `IMPULSE_PLAYER = actingPlayerId`, and `CONSECUTIVE_PASSES = 0`. If `BLOCKING_ORDER` is empty and non-acting active opponents exist, enters Tier-2 cross-table `SELECT_BLOCKERS` (`CURRENT_BLOCKING_PLAYER = null`, `IMPULSE_PLAYER = actingPlayerId`); otherwise (solo table) transitions directly to `ActionState.RESOLVING` (`ActionOutcome.SUCCESSFUL`). In all active states, `syncGameWindow()` sets `ACTION_DECLARATION` when `IMPULSE_PLAYER == actingPlayerId` and `REACTION_WINDOW` when any other active player holds impulse.
     - Removes the originating `GameActionView` from the stack so replacement draws (`DrawToHandSizeEvent`) and nested modifiers/reactions proceed normally. State-based oust checks (`CheckGameStateEvent`) are intentionally **deferred** on `GameActionType.ACTION` commit until action resolution (`ResolveActionEvent`).

### 2.2 `ActionView` (`EntityType.ACTION`) Serialized State

[ActionView](../src/main/java/net/vekn/vtes/views/ActionView.java) keeps `owner()` and `controller()` resolving to `GameView` (`game.id()`) so oust cleanup (`GameView.oustPlayer`) and card ownership filters never treat an active action as a permanent controlled by a player.

Per [AGENTS.md](../AGENTS.md), every attribute follows the mandatory / defaulted / optional contract:

| Attribute Constant (`Attributes`) | Kind / Type | Meaning & Lifecycle Role |
| :--- | :--- | :--- |
| `ACTION_DEFINITION_ID` | **Mandatory** (`String`) | Ongoing `ActionDefinition` ID; validated in `Builder.build()` and unconditionally bound to `definition` in `ActionView.reconcile()` |
| `ACTING_MINION` | **Mandatory** (`UUID`) | Acting minion entity UUID; enforced in `Builder.build()` (`SUBJECT` also persisted alongside) |
| `ACTING_PLAYER` | **Mandatory** (`UUID`) | Controlling Methuselah UUID at declaration time; enforced in `Builder.build()` |
| `ACTION_KIND` | Defaulted (`ActionKind`, `OTHER`) | Semantic kind (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`, `POLITICAL`, `EQUIP`, `RECRUIT`, `EMPLOY`, `ENTER_COMBAT`, `OTHER`) |
| `DIRECTED` | Defaulted (`boolean`, `false`) | `true` when directed at another Methuselah or a permanent/minion controlled by another Methuselah; `false` when undirected |
| `ACTION_STEP` | Defaulted (`ActionState`, `DECLARED`) | Current step (`DECLARED`, `SELECT_BLOCKERS`, `BLOCK_ATTEMPT`, `BLOCKS_DECLINED`, `RESOLVING`, `RESOLVED`) |
| `BLOCK_ATTEMPT` | Defaulted (`int`, `0`) | Starts at `0`; increments by `1` whenever a minion declares a block (scopes intercept effects to the active attempt) |
| `CONSECUTIVE_PASSES` | Defaulted (`int`, `0`) | Counts consecutive passes across the active `impulseOrder()` ring (`0`..`order.size() - 1`); resets to `0` on any played modifier, reaction, or block state transition; advances state when reaching `order.size()` |
| `EFFECT_SEQUENCE` | Defaulted (`int`, `0`) | Monotonic counter assigning deterministic `Attributes.INDEX` to attached `ActionEffectView`s |
| `STEALTH` | Defaulted (`int`, `0`) | Base action stealth (e.g., `1` for `HUNT`, `0` for `BLEED`, or card-defined base stealth) |
| `BLEED_AMOUNT` / `HUNT_AMOUNT` | Defaulted (`int`, `1` base) | Base action amounts (`1` base stealth/bleed on `ActionDefinition.baseBleed()` stored as delta `BLEED_AMOUNT` on the action when non-zero; `actingMinion` defaults to `1`), modified via `View.integerValue` |
| `CARD_ID` | Optional (`String`) | Static `Card.id()` when initiated from a card; absent for built-in actions |
| `SOURCE_CARD` | Optional (`UUID`) | Physical card entity UUID (`AS_IS_PLAYED` hand card or providing permanent in play) |
| `EFFECT_LEVEL` | Optional (`String`) | Inferior/superior play mode marker when applicable |
| `ARGUMENTS` | Optional (`String` CSV) | Ordered names of arguments copied from the originating `GameActionView` (`targetPlayer`, `targetMinion`, `targetCard`, etc.) |
| `TARGET` / `TARGET_PLAYER` / `TARGET_MINION` / `TARGET_CARD` / ... | Optional (`String` / `UUID`) | Gathered argument values persisted directly on `Action` for inspection and reaction mutation (e.g., *Deflection*) |
| `ACTION_OUTCOME` | Optional (`ActionOutcome`) | Final resolution outcome (`SUCCESSFUL`, `BLOCKED`, `FAILED`) set upon entering `RESOLVING` |
| `BLOCKING_MINION` | Optional (`UUID`) | Currently blocking minion UUID (`null` when unblocked/selecting; at most one blocker at any time) |
| `ATTEMPTED_BLOCKERS` | Optional (`String` CSV `UUID`) | Minions whose block attempt failed or ended involuntarily during this action; **preserved for the full action lifetime** (including across target redirects and player advances). Minions that voluntarily cease blocking via `CeaseBlock` are not added and may declare another block. |
| `BLOCKING_ORDER` | Optional (`String` CSV `UUID`) | Ordered eligible Tier-1 normal blocking Methuselahs: `[effectiveTargetPlayer]` for directed actions (Methuselah or controller of targeted permanent/minion); `[prey, predator]` (deduplicated, excluding acting player and ousted players) for undirected actions |
| `DECLINED_BLOCK_PLAYERS` | Optional (`String` CSV `UUID`) | Methuselahs whose block decline is final for the current target assignment (`DeclineBlocks`, full-table pass in Tier-1 `SELECT_BLOCKERS`, or pass/decline in Tier-2); cleared whenever `changeTargetPlayer` redirects a bleed |
| `CURRENT_BLOCKING_PLAYER` | Optional (`UUID`) | Methuselah currently invited to block in Tier 1 (or controlling the active blocker in `BLOCK_ATTEMPT`); `null` in Tier-2 cross-table selection and `BLOCKS_DECLINED` |
| `IMPULSE_PLAYER` | Optional (`UUID`) | Methuselah currently holding action impulse (kept separate from `GameView.PRIORITY_PLAYER` used by `CANCEL_WINDOW`) |

`GameView` exposes `Optional<ActionView> currentAction()` backed by `Attributes.CURRENT_ACTION`.

> [!IMPORTANT]
> `GameView.oustPlayer(PlayerView)` ([GameView.java](../src/main/java/net/vekn/vtes/views/GameView.java)) excludes `EntityType.ACTION` and `EntityType.ACTION_EFFECT` alongside `EntityType.GAME` and `EntityType.GAME_ACTION` when partitioning controlled entities. Player oust checks (`pool <= 0` with at least two active players remaining) run asynchronously via [CheckGameStateEvent](../src/main/java/net/vekn/vtes/events/CheckGameStateEvent.java) in clockwise turn order from `ACTIVE_PLAYER`, followed by `ActionView.validateActiveParticipants()` (failing the action if `actingMinion` left `Region.READY`, directed `targetPlayer` was ousted, or `targetMinion` moved to `ASH_HEAP`/`REMOVED` — leaving `TORPOR` valid for Rescue/Diablerie — and calling `enforceBlockRestrictions()` if a declared blocker left `Region.READY`).

### 2.3 `ActionEffectView` (`EntityType.ACTION_EFFECT`) & Deterministic Reconciliation

When a `GameActionType.MODIFIER` or `GameActionType.REACTION` `GameActionView` reaches `READY`, its definition evaluator executes:
1. **Runs play-cost evaluation first**: invokes any configured `evaluate(...)` hook (e.g., `paySubjectBlood` / `payPool`) **before** creating or attaching the `ActionEffectView`.
2. Creates an `EntityType.ACTION_EFFECT` (`ActionEffectView`) owned and controlled by `game.id()`, mandatorily attached to `ActionView` via `Attributes.ATTACHED_TO = action.id()` with **no `REGION` attribute** (so [View.providedAttributeEffects](../src/main/java/net/vekn/vtes/views/View.java) always treats it as active while attached to `ActionView`).
3. Serializes mandatory `ACTION_EFFECT_DEFINITION_ID`, mandatory `ATTACHED_TO` (`action()` returns non-null `ActionView`), mandatory `EFFECT_KIND` (`MODIFIER` or `REACTION`), `LIMITED_BLEED` (default `false`), `BLOCK_ATTEMPT` (default `0`, scoped to current `action.blockAttempt()`), `INDEX` (default `0`, set monotonically via `action.nextEffectSequence()`), plus optional `CARD_ID`, `SOURCE_CARD`, `SUBJECT`, `EFFECT_PLAYER`, `EFFECT_LEVEL`, and **all gathered arguments** from the modifier/reaction `GameActionView`. No `GAME_ACTION_ID` attribute is stored on `ActionEffectView`.
4. Invokes `onEffectAttached(effectView)`:
   - Resets `CONSECUTIVE_PASSES = 0`.
   - Invokes `effectView.definition().onAttach(game, action, effectView)` **first** (so wake reactions like *On the Qui Vive* / *Wake with Evening's Freshness* / *Forced Awakening* mark the minion awake, unlock-and-block reactions like *Second Tradition: Domain* / *Organized Resistance* unlock the target minion before block declaration and intercept checks, and *Deflection* / *Obedience* mutate target/state).
   - If `effectView.definition().requiresBlockDeclaration() && action.blockingMinionId().isEmpty()`, resolves `TARGET_MINION` (falling back to `subject`) and declares that minion blocking via `declareBlockFromReaction`, enforcing normal vs. cross-table blocking restrictions (`ignoresBlockingRestrictions()` vs. `allowsPassiveCrossTableBlock`), and updating `effectView`'s `BLOCK_ATTEMPT` to the incremented `blockAttempt` before entering `BLOCK_ATTEMPT` with `IMPULSE_PLAYER = blockerController`.
   - Enforces block restrictions (`action.enforceBlockRestrictions()`) and syncs `GameWindow`.
5. **Immediate discard on commit**: moves any played `MODIFIER`/`REACTION` card still in `Region.AS_IS_PLAYED` to the owner's `Region.ASH_HEAP` immediately during commit/finalization (unless moved elsewhere, e.g., to `Region.IN_PLAY`, by card logic). *(Only the ongoing `ACTION` card itself stays in `AS_IS_PLAYED` until `handleResolveAction`; `handleResolveAction` keeps an idempotent cleanup pass for action cards and direct test fixtures.)* Upon finalizing a non-`ACTION`, non-draw `GameActionView` in `READY` state, `handleGameActionFinalize` pushes `CheckGameStateEvent` ahead of any `DrawToHandSizeEvent`.

**Deterministic JSON Deserialization (`reconcile()`)**:
- `Game.reconcile()` rebuilds `View.attachedViews()` across `HashMap`-stored entities; `ActionView.attachedEffects()` sorts attached `ActionEffectView`s by `Attributes.INDEX` (`Comparator.comparingInt(View::index)`) so modifier evaluation and `ActionResolutionEffect` execution order are 100% invariant across JSON save/load.
- `ActionEffectView.reconcile()` unconditionally resolves and caches its transient `ActionEffectDefinition` via mandatory `ACTION_EFFECT_DEFINITION_ID` (throwing `EngineNoSuchElementException` if missing or unknown).

### 2.4 Once-per-Action Card Play Limits

Per VTES rules:
- **Acting minion modifier limit**: During an action, the acting minion can play each action modifier card (`CARD_ID`) at most once (`action.hasPlayedModifier(minionId, cardId)` checks attached `ActionEffectView`s with `EFFECT_KIND == MODIFIER` matching `SUBJECT == minionId` and `CARD_ID == cardId`). Playing a modifier at inferior or superior shares the same `CARD_ID`, blocking playing the other mode or another physical copy of the same card in that action.
- **Reacting minion reaction limit**: During an action, each reacting minion can play each reaction card (`CARD_ID`) at most once (`action.hasPlayedReaction(minionId, cardId)` checks attached `ActionEffectView`s with `EFFECT_KIND == REACTION` matching `SUBJECT == minionId` and `CARD_ID == cardId`). A *different* reacting minion may still play a copy of that same reaction card during the same action.
- **Cancelled plays do not count**: If a modifier or reaction is cancelled in `CANCEL_WINDOW` (`GameActionState.CANCELLED`), no `ActionEffectView` is created or attached, so that card is not marked as played for the action. *(Note: this `ActionEffectView`-backed check cleanly complements the `ACTION_USED_ACTIONS` design in [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md) for non-card or pre-commit checks, and directly survives mid-action JSON serialization without extra buckets.)*

---

## 3. Core Contracts, Enums & Definition Extensions

### 3.1 New Enums (`net.vekn.vtes.enums`)

- **`EntityType.ACTION_EFFECT`**: Added to [EntityType.java](../src/main/java/net/vekn/vtes/enums/EntityType.java), mapped to `ActionEffectView::new` in `Views`.
- **`ActionState`**:
  - `DECLARED` — transient initialization step upon creating `ActionView` before transitioning to `SELECT_BLOCKERS`
  - `SELECT_BLOCKERS` — acting player and `CURRENT_BLOCKING_PLAYER` pass impulse; blockers may be declared or declined
  - `BLOCK_ATTEMPT` — a single `blockingMinion` has declared a block; stealth, intercept, block-ceasing, and block-forbidding effects play out via impulse ping-pong
  - `BLOCKS_DECLINED` — all eligible blocking Methuselahs declined or passed; acting player and final defending player hold one impulse exchange (allowing post-decline reactions such as *Deflection* or final modifiers) before entering `RESOLVING(SUCCESSFUL)`
  - `RESOLVING` — outcome decided (`SUCCESSFUL`, `BLOCKED`, or `FAILED`); awaiting `ResolveActionEvent` execution
  - `RESOLVED` — effects evaluated and cleanup complete
- **`ActionOutcome`**:
  - `SUCCESSFUL` — unblocked (or unblockable) action succeeds
  - `BLOCKED` — action is blocked by `blockingMinion` (fails to succeed and transitions toward Combat in the upcoming Combat milestone)
  - `FAILED` — action fails without being blocked (e.g., *Obedience*, invalidated/missing target, actor left ready region)
- **`ActionKind`**:
  - `BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`, `POLITICAL`, `EQUIP`, `RECRUIT`, `EMPLOY`, `ENTER_COMBAT`, `OTHER`
- **`ActionResolutionTiming`**:
  - `ON_SUCCESS` — matches `ActionOutcome.SUCCESSFUL`
  - `ON_FAILURE` — matches both `ActionOutcome.BLOCKED` and `ActionOutcome.FAILED` (default "if this action fails" semantics)
  - `ON_BLOCKED` — matches `ActionOutcome.BLOCKED` only
  - `ON_FAILED_UNBLOCKED` — matches `ActionOutcome.FAILED` only
  - `ALWAYS` — matches `SUCCESSFUL`, `BLOCKED`, and `FAILED`
  - Exposes `public boolean matches(ActionOutcome outcome)`.

### 3.2 Effect & Predicate Interfaces (`net.vekn.vtes.effects`)

```java
@FunctionalInterface
public interface CrossTableBlockPredicate {
    /**
     * Tests whether {@code candidateMinion} has an innate passive ability allowing it
     * to block {@code action} cross-table during Tier-2 selection (e.g., Anneke).
     */
    boolean allowsCrossTableBlock(Game game, ActionView action, View candidateMinion);
}

@FunctionalInterface
public interface BlockRestrictionPredicate {
    /**
     * Tests whether an attached modifier or reaction effect forbids {@code candidateMinion}
     * from blocking the active {@code action}.
     */
    boolean forbidsBlock(Game game, ActionView action, ActionEffectView effectView, View candidateMinion);
}

@FunctionalInterface
public interface ActionEffectConsumer {
    void accept(Game game, ActionView action, ActionEffectView effectView);
}

public record ActionResolutionEffect(
        ActionResolutionTiming timing,
        ActionEffectConsumer effect) {
    // Validates non-null timing and effect
}

@FunctionalInterface
public interface ActionContextCondition {
    /**
     * Conditional predicate evaluated against live {@link ActionView} context
     * (e.g., "+1 bleed when target Methuselah controls a ready Ventrue").
     */
    boolean test(Game game, ActionView action, ActionEffectView effectView);
}
```

> [!NOTE]
> `CardEffect` ([CardEffect.java](../src/main/java/net/vekn/vtes/effects/CardEffect.java)) can either be retired once `ActionResolutionEffect` + `attributeEffects` + `onAttach` cover card chains, or implemented by action-chain helpers if externalized card-effect classes are later added. All action-chain behaviors serialize strictly via `ACTION_DEFINITION_ID` on `ActionView` and `ACTION_EFFECT_DEFINITION_ID` (plus `LIMITED_BLEED`, `EFFECT_KIND`, and `ATTACHED_TO`) on `ActionEffectView`, so static lambdas never need Java serialization.

### 3.3 Decoupled Definition Composition (`GameActionDefinition`, `ActionDefinition`, `ActionEffectDefinition`)

[GameActionDefinition](../src/main/java/net/vekn/vtes/effects/GameActionDefinition.java) handles play/invocation eligibility, arguments, and commitment; [GameActionDefinitionBuilder](../src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java) composes:

- **Shared play metadata**:
  - `Optional<String> cardId()` *(populated automatically by `CardBuilder` when building card definitions so `MODIFIER`/`REACTION` once-per-action baseline usability works with 2-arg `isUsable(Game, View)`)*
- **Ongoing minion action ([ActionDefinition](../src/main/java/net/vekn/vtes/effects/ActionDefinition.java), composed via `.action(ActionDefinition...)`)**:
  - `ActionKind actionKind()` (default `ActionKind.OTHER`, configured via `.bleed()`, `.hunt()`, `.rescue()`, `.diablerie()`, `.actionKind(ActionKind)`)
  - `int baseStealth()` (default `0`; `1` for `HUNT`)
  - `int baseBleed()` (default `0`)
  - `boolean locksActingMinion()` (default `true`; overrideable via `.locksActingMinion(boolean)`)
  - `boolean isDirected(Game, ActionView)` (true for `BLEED`/`ENTER_COMBAT` or cross-player targets on `ActionView`, or fixed/custom predicate)
  - `resolve(Game, ActionView)` (`.resolveAction(...)`, executed **only** when `outcome == ActionOutcome.SUCCESSFUL`)
- **Card-level passive cross-table abilities ([Card](../src/main/java/net/vekn/vtes/cards/Card.java))**:
  - `List<CrossTableBlockPredicate> crossTableBlockPredicates()` / `boolean allowsCrossTableBlock(Game, ActionView, View)` (configured via `CardBuilder.allowsCrossTableBlock(...)`, e.g., vampire *Anneke*).
- **Attached effect ([ActionEffectDefinition](../src/main/java/net/vekn/vtes/effects/ActionEffectDefinition.java), composed via `.modifier(ActionEffectDefinition...)` or `.reaction(ActionEffectDefinition...)`)**:
  - `GameActionType effectKind()` (`MODIFIER` or `REACTION`)
  - `List<AttributeEffect> attributeEffects()` — ongoing action-level deltas while attached to `ActionView` (deltas targeting `INTERCEPT` are auto-scoped in `ActionEffectDefinition.Builder.build()`)
  - `List<BlockRestrictionPredicate> blockRestrictions()` (`.forbidsBlock(...)`)
  - `List<ActionResolutionEffect> resolutionEffects()` (`.onSuccess(...)`, `.onFailure(...)`, `.onBlocked(...)`, `.onFailedUnblocked(...)`, `.onResolution(...)`)
  - `boolean requiresBlockDeclaration()` (`.requiresBlock()`)
  - `boolean wakesSubject()` (`.wakesSubject()`) — marks `effectView.subject()` awake for the current action (`isAwakeForCurrentAction()` / `isReadyToReact()`) without physically unlocking it
  - `boolean ignoresBlockingRestrictions()` (`.ignoresBlockingRestrictions()`) — marks card-driven cross-table block reactions (*Eagle's Sight* `[AUS]`, *Falcon's Eye* `[SPI]`) permitted strictly in Tier 2 outside normal blocks
  - `boolean isLimitedBleed()` (`.limitedBleed()`, persisted on `ActionEffectView` as `Attributes.LIMITED_BLEED`)
  - `onAttach(Game, ActionView, ActionEffectView)` (`.onAttach(...)`)
- **Automatic Baseline Usability in `GameActionDefinitionBuilder.build()`**:
  Paralleling how `.master()` and `.masterOutOfTurn()` automatically prepend phase/priority checks:
  - **`GameActionType.MODIFIER`**: prepends `hasActiveAction()`, `inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT, ActionState.BLOCKS_DECLINED)`, `hasImpulse()`, `isActingMinion()`, and (when configured) `notPlayedModifierInAction(cardId)` / `notPlayedLimitedBleedModifier()`.
  - **`GameActionType.REACTION`**: prepends `hasActiveAction()`, `inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT, ActionState.BLOCKS_DECLINED)`, `hasImpulse()`, `not(isActingMinion())`, `not(isActingPlayer())` (allowing both defending and non-involved Methuselahs holding impulse to play reactions), and (if `cardId != null`) `notPlayedReactionInAction(cardId)`.

> [!NOTE]
> Playing minion-scoped `HAND` cards (`Action`, `Modifier`, `Reaction`) requires tracking the hand card UUID separately from the acting/reacting minion (`subject`), matching `ChooseGameAction.providerId` / `Attributes.PROVIDER` designed in [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md#L255-L260). `GameActionView.initGameAction()` moves whichever of `provider()` or `subject()` is a `CARD` in `Region.HAND` to `Region.AS_IS_PLAYED`.

---

## 4. Dynamic Modifiers, Stealth/Intercept Math & Argument Re-Evaluation

### 4.1 Live Action Attribute Evaluation (`ActionView`)

`ActionView` overrides `providedAttributeEffects` / delegates to [View.integerValue](../src/main/java/net/vekn/vtes/views/View.java#L603-L606) over attached `ActionEffectView`s ordered by `INDEX` so conditional effects re-evaluate automatically whenever state or arguments change:

1. **Conditional Action Effects (`ConditionalActionAttributeEffect`)**:
   - Extends `NumericAttributeEffect` / implements `AttributeEffect` with an `ActionContextCondition` evaluated dynamically inside `appliesTo(String attribute, View provider, View host)` using `(host.game(), host.as(ActionView.class), provider.as(ActionEffectView.class))`.
   - Example: *"+1 bleed when bleeding a Methuselah who controls a ready Ventrue"* checks live whether `action.targetPlayer()` controls at least one ready minion whose evaluated `CLAN` is `Clan.VENTRUE` (`CardRequirements.controlsMinionMatching(allOf(isReady(), hasClan(Clan.VENTRUE)))`). If the bleed is redirected via *Deflection* to a Methuselah with no ready Ventrue, the `+1 bleed` immediately ceases to apply; if redirected *to* one who controls a ready Ventrue, the `+1 bleed` immediately applies!
2. **Acting-Minion Stealth (`action.stealth()`)**:
   - Equal to `action.integerValue(Attributes.STEALTH, baseStealth).value() + actingMinion.integerValue(Attributes.STEALTH, 0).value()`.
   - Stealth modifiers from `ActionEffectView` (and innate acting-minion/equipment stealth) persist for the entire action across all block attempts.
3. **Blocking-Minion Intercept (`action.intercept()`)**:
   - Returns `0` if `blockingMinion().isEmpty()`.
   - Otherwise equals `blockingMinion.integerValue(Attributes.INTERCEPT, 0).value()` (minion/equipment/location intercept) **plus** action-level `INTERCEPT` deltas (`action.integerValue(Attributes.INTERCEPT, 0).value()`) contributed by attached `ActionEffectView`s, where `ActionEffectDefinition.Builder.build()` automatically wraps any `Attributes.INTERCEPT` effect with `ActionContextCondition.hasBlockingMinion()` (for modifiers) or `ActionContextCondition.matchesCurrentBlockAttempt()` (for reactions, verifying `effectView.blockAttempt() == action.blockAttempt()` and matching `effectView.optionalId(Attributes.TARGET_MINION).or(effectView::subject)` to `action.blockingMinionId()`, supporting targeted intercept like *Tourette's Voice* `[mel]`/`[MEL]` and *Organized Resistance*).
   - **Per-attempt & `requiresBlock()` scoping**: If Blocker A gains +2 intercept during attempt #1 and then ceases blocking (`CeaseBlock`), Blocker B in attempt #2 starts fresh with Blocker B's own intercept (`blockAttempt == 2` filters out attempt #1's reaction intercept). When a reaction card specifies `.requiresBlock()` together with `+intercept` (e.g., *Second Tradition: Domain*, *Organized Resistance*), `onAttach` unlocks the minion before `declareBlockFromReaction`, and `activateBlock` updates the triggering `ActionEffectView`'s `BLOCK_ATTEMPT` to the incremented `blockAttempt`.
4. **Bleed & Hunt Amounts (`action.bleedAmount()`, `action.huntAmount()`)**:
   - `bleedAmount()`: `Math.max(0, actingMinion.integerValue(Attributes.BLEED_AMOUNT, 1).value() + bleedModifierDelta)` where `bleedModifierDelta` comes from `action.integerValue(Attributes.BLEED_AMOUNT, 0)` combining the action's base bleed delta (`ActionDefinition.baseBleed()`) and all attached `ActionEffectView`s (e.g., *Conditioning* `+2`/`+3`, conditional `+1`, *Telepathic Counter* `-1`/`-2`).
   - `huntAmount()`: `Math.max(0, actingMinion.integerValue(Attributes.HUNT_AMOUNT, 1).value() + action.integerValue(Attributes.HUNT_AMOUNT, 0).value())`.

### 4.2 Block Restrictions & Enforcement

`ActionView.isBlockingForbidden(View candidateMinion)` returns `true` if **any** attached `ActionEffectView` (evaluated in `INDEX` order) has a `BlockRestrictionPredicate` whose `forbidsBlock(game(), this, effectView, candidateMinion)` evaluates to `true`.
- Examples:
  - *Seduction*: forbids blocks by the chosen `effectView.mandatoryId(Attributes.TARGET_MINION)` minion for the rest of the action.
  - *Elder Impersonation* `[obf]`: forbids blocks by vampires with lower capacity than the acting vampire (or a chosen minion at `[OBF]`).
  - *Daring the Dawn* / *Spying Mission*: forbids blocks under specified conditions.
- **Immediate enforcement (`ActionView.enforceBlockRestrictions()`)**:
  - Invoked automatically whenever an `ActionEffectView` attaches, an argument changes, or `blockingMinion` state mutates.
  - If `blockingMinion().isPresent()` and (`isBlockingForbidden(blocker)` or blocker is no longer ready/in play):
    - Moves blocker out of `BLOCKING_MINION` (back into unlocked ready state — note declaring a block does *not* lock the blocker in VTES unless entering combat fails or card cost locked it), records blocker in `ATTEMPTED_BLOCKERS` if forbidden, clears `BLOCKING_MINION`, resets `CONSECUTIVE_PASSES = 0`, sets `IMPULSE_PLAYER = actingPlayerId`, and transitions `ACTION_STEP` back to `ActionState.SELECT_BLOCKERS`.

### 4.3 Reaction Argument Redirection (e.g. *Deflection*)

`ActionView.setArgument(String name, String value)` and `ActionView.changeTargetPlayer(UUID newTargetPlayerId)`:
1. `setArgument(name, value)` updates `action.set(name, value)` (and adds `name` to `ARGUMENTS` if absent) and calls `enforceBlockRestrictions()`. Because `ActionView` re-evaluates all attached `AttributeEffect`s dynamically on read, conditional modifiers automatically reflect the new argument immediately.
2. When redirecting a bleed/directed action via `changeTargetPlayer(UUID newTargetPlayerId)`:
   - Validates `newTargetPlayerId` is an active (non-ousted) Methuselah different from current `TARGET_PLAYER` (and valid for the card/action, e.g., another Methuselah besides the acting player for a bleed).
   - Updates `Attributes.TARGET_PLAYER` (and `Attributes.TARGET` if pointing to player).
   - Clears `BLOCKING_MINION` and **clears all `DECLINED_BLOCK_PLAYERS`** (so every bleed bounce resets all block declines table-wide), while **preserving `ATTEMPTED_BLOCKERS`** (so any minion that already failed or ceased blocking this action cannot re-attempt to block if bounced back), and keeps `action.stealth()` and existing `ActionEffectView`s intact (while conditional modifiers dynamically re-evaluate against the new `TARGET_PLAYER`).
   - Recomputes `BLOCKING_ORDER = [newTargetPlayerId]`, sets `CURRENT_BLOCKING_PLAYER = newTargetPlayerId`.
   - Sets `ACTION_STEP = ActionState.SELECT_BLOCKERS`, `IMPULSE_PLAYER = actingPlayerId`, and `CONSECUTIVE_PASSES = 0`.
   - Note: `ActionView.redirectedAction()` also respects any existing bleed once-per-minion/NRA rules (no extra bleed attempt is consumed; the same bleed action is simply redirected).

---

## 5. Action State Machine, Multi-Player Impulse & Control Protocol

### 5.1 State & Blocking Order Flow

```mermaid
stateDiagram-v2
    [*] --> SELECT_BLOCKERS: "Action GameAction READY -> lock actor, init BLOCKING_ORDER"
    [*] --> RESOLVING: "Solo table -> SUCCESSFUL"
    SELECT_BLOCKERS --> BLOCK_ATTEMPT: "DeclareBlock or requiresBlock Reaction (impulse -> blockingPlayer)"
    SELECT_BLOCKERS --> SELECT_BLOCKERS: "Advance Tier-1 BLOCKING_ORDER or enter Tier-2 cross-table (declines recorded)"
    SELECT_BLOCKERS --> SELECT_BLOCKERS: "Redirect (changeTargetPlayer) -> clears DECLINED_BLOCK_PLAYERS"
    SELECT_BLOCKERS --> BLOCKS_DECLINED: "All active opponents declined or passed Tier-1 and Tier-2"
    SELECT_BLOCKERS --> RESOLVING: "Action-ending reaction (e.g. Obedience) -> FAILED"

    BLOCK_ATTEMPT --> SELECT_BLOCKERS: "CeaseBlock or forbidden blocker -> return to Tier-1 or Tier-2, impulse actingPlayer"
    BLOCK_ATTEMPT --> SELECT_BLOCKERS: "Full-table passes when stealth > intercept -> impulse actingPlayer"
    BLOCK_ATTEMPT --> SELECT_BLOCKERS: "DeclineBlocks when normal or cross-table blockers remain"
    BLOCK_ATTEMPT --> BLOCKS_DECLINED: "DeclineBlocks when all active opponents have declined"
    BLOCK_ATTEMPT --> RESOLVING: "DeclareBlocked (when intercept >= stealth) -> BLOCKED"
    BLOCK_ATTEMPT --> RESOLVING: "Full-table passes when intercept >= stealth -> BLOCKED"
    BLOCK_ATTEMPT --> RESOLVING: "Action-ending reaction -> FAILED"

    BLOCKS_DECLINED --> SELECT_BLOCKERS: "Deflection redirects TARGET_PLAYER (clears declines)"
    BLOCKS_DECLINED --> RESOLVING: "Full-table passes -> SUCCESSFUL"
    BLOCKS_DECLINED --> RESOLVING: "Action-ending reaction -> FAILED"

    RESOLVING --> RESOLVED: "Handle ResolveActionEvent"
    RESOLVED --> [*]
```

### 5.2 Multi-Player Impulse Ring, Fixed Blocking Tiers & Control Mechanics

During `ActionState.SELECT_BLOCKERS`, `ActionState.BLOCK_ATTEMPT`, and `ActionState.BLOCKS_DECLINED`, priority across all active (non-ousted) Methuselahs is governed strictly by `IMPULSE_PLAYER`, `ActionView.impulseOrder()`, and `CONSECUTIVE_PASSES`:

1. **Window & Priority Separation**:
   - Whenever `IMPULSE_PLAYER == actingPlayerId`, `GameView` sets `GAME_WINDOW = GameWindow.ACTION_DECLARATION`.
   - Whenever any non-acting Methuselah holds `IMPULSE_PLAYER`, `GameView` sets `GAME_WINDOW = GameWindow.REACTION_WINDOW` (allowing both defending and non-involved players to play wake cards and eligible reactions).
   - Whenever a player plays a `MODIFIER` or `REACTION` (`ChooseGameAction`), `openCancelWindow` temporarily saves `GameView.PREVIOUS_GAME_WINDOW`, switches to `GameWindow.CANCEL_WINDOW` using `GameView.PRIORITY_PLAYER`, and **does not alter `ActionView.IMPULSE_PLAYER`**. Once `CANCEL_WINDOW` closes, `GameView` restores `ACTION_DECLARATION` / `REACTION_WINDOW` from `ActionView` impulse.
2. **Playing Modifiers / Reactions Keeps Impulse**:
   - Only `actingPlayer` may play `GameActionType.MODIFIER` cards, and only while holding `IMPULSE_PLAYER`.
   - Any non-acting Methuselah may play eligible `GameActionType.REACTION` cards while holding `IMPULSE_PLAYER`.
   - Any committed modifier/reaction resets `CONSECUTIVE_PASSES = 0` and keeps `IMPULSE_PLAYER` on the player who played it (so a non-involved player can play *On the Qui Vive* and immediately chain *Tourette's Voice* `[MEL]` or *Eagle's Sight* `[AUS]`), unless an immediate redirection/cease explicitly resets impulse.
3. **Initial Impulse & `impulseOrder()`**:
   - **Tier 1 (`SELECT_BLOCKERS` with `CURRENT_BLOCKING_PLAYER != null`)**: normal blockers proceed in fixed `BLOCKING_ORDER` (`[effectiveTargetPlayer]` for directed actions; `[prey, predator]` for undirected actions), with `IMPULSE_PLAYER = actingPlayerId`. `impulseOrder()` cycles `[actingPlayer, effectiveTarget/prey, (predator), ...remainingActiveClockwise]`.
   - **Tier 2 (`SELECT_BLOCKERS` with `CURRENT_BLOCKING_PLAYER == null`)**: once every active Tier-1 blocker has declined, Tier-2 cross-table blocking opens (`isCrossTableBlockWindowOpen() == true`) with `IMPULSE_PLAYER = actingPlayerId`. Players who declined in Tier 1 remain barred by `DECLINED_BLOCK_PLAYERS`; remaining non-normal opponents may use passive cross-table abilities (*Anneke*) or card-driven cross-table reactions (*Eagle's Sight* `[AUS]`, *Falcon's Eye* `[SPI]`). Those reactions are strictly forbidden when Tier 1 is active or by any player in `BLOCKING_ORDER`.
   - **`BLOCK_ATTEMPT`**: entering `BLOCK_ATTEMPT` (`DeclareBlock` or `requiresBlock` reaction) **always sets initial `IMPULSE_PLAYER = blockerController`**, with `impulseOrder() = [blockingPlayer, actingPlayer, ...otherActiveClockwise]`. When a block ceases or fails, `returnFromFailedOrCeasedBlock` restores `CURRENT_BLOCKING_PLAYER` for Tier-1 blockers or clears it back to `null` to stay in Tier 2, resetting `IMPULSE_PLAYER = actingPlayerId`.
   - **`BLOCKS_DECLINED`**: starts with `CURRENT_BLOCKING_PLAYER = null`, `IMPULSE_PLAYER = actingPlayerId`, `CONSECUTIVE_PASSES = 0`.
4. **Passing Impulse (`PassActionImpulse`) & Decline Finality**:
   - Valid in `SELECT_BLOCKERS`, `BLOCK_ATTEMPT`, or `BLOCKS_DECLINED` when `playerId == IMPULSE_PLAYER`, `CANCEL_WINDOW` is closed, and no `GameActionView` is active on the stack.
   - **In Tier-2 `SELECT_BLOCKERS`**: whenever a non-acting, non-declined player passes impulse, that decline is finalized immediately (`DECLINED_BLOCK_PLAYERS`), and if no non-declined opponents remain, the action transitions directly to `BLOCKS_DECLINED`.
   - Otherwise increments `CONSECUTIVE_PASSES` by `1` and rotates `IMPULSE_PLAYER` to the next active player in `impulseOrder()` while `passes < order.size()`.
   - When `passes >= order.size()` (full-table consecutive pass):
     - In `SELECT_BLOCKERS`: marks `currentBlockingPlayerId` (if any) in `DECLINED_BLOCK_PLAYERS` and advances to the next normal blocker, Tier 2, or `BLOCKS_DECLINED`.
     - In `BLOCKS_DECLINED`: transitions to `RESOLVING(ActionOutcome.SUCCESSFUL)`!
     - In `BLOCK_ATTEMPT`: resolves `RESOLVING(ActionOutcome.BLOCKED)` if `intercept() >= stealth()`; otherwise fails the block attempt, adds `blockingMinion` to `ATTEMPTED_BLOCKERS`, and returns to `SELECT_BLOCKERS` with `IMPULSE_PLAYER = actingPlayerId`.

### 5.3 Dedicated Control Messages & Events

Player decisions advance the action via dedicated `GameMessage` implementations (`net.vekn.vtes.messages`) routed through [GameMessageHandler](../src/main/java/net/vekn/vtes/messages/GameMessageHandler.java) -> `GameEventQueue` -> [GameEventHandler](../src/main/java/net/vekn/vtes/events/GameEventHandler.java):

| Message -> Event | Sender Guard | Action State & Condition Guard | Effect on `ActionView` & Queue |
| :--- | :--- | :--- | :--- |
| `DeclareBlock(gameId, playerId, minionId)` -> `DeclareBlockEvent` | `canPlayerDeclareBlock(playerId)` and `playerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `SELECT_BLOCKERS`; `blockingMinion == null`; `canDeclareBlock(minion)` (`READY`, unlocked/awake, controlled by `playerId`, Tier-1 or Tier-2 passive cross-table, not declined, not in `ATTEMPTED_BLOCKERS`, `!isBlockingForbidden(minion)`) | Sets `CURRENT_BLOCKING_PLAYER = playerId`, `BLOCKING_MINION = minionId`, increments `BLOCK_ATTEMPT`, sets `ACTION_STEP = BLOCK_ATTEMPT`, `CONSECUTIVE_PASSES = 0`, `IMPULSE_PLAYER = playerId` |
| `CeaseBlock(gameId, playerId)` -> `CeaseBlockEvent` | `playerId == currentBlockingPlayerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `BLOCK_ATTEMPT`; `blockingMinion != null` | Adds `blockingMinion` to `ATTEMPTED_BLOCKERS`, clears `BLOCKING_MINION` (and clears `CURRENT_BLOCKING_PLAYER` if returning to Tier 2), sets `ACTION_STEP = SELECT_BLOCKERS`, `CONSECUTIVE_PASSES = 0`, `IMPULSE_PLAYER = actingPlayerId` |
| `DeclineBlocks(gameId, playerId)` -> `DeclineBlocksEvent` | `canPlayerDeclineBlocks(playerId)` and `playerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `SELECT_BLOCKERS` or `BLOCK_ATTEMPT` | Records any active blocker in `ATTEMPTED_BLOCKERS`, clears `BLOCKING_MINION`, adds `playerId` to `DECLINED_BLOCK_PLAYERS`; advances to next normal blocker, Tier 2, or `BLOCKS_DECLINED` (or `RESOLVING(SUCCESSFUL)` if no opponent remains) |
| `DeclareBlocked(gameId, playerId)` -> `DeclareBlockedEvent` | `playerId == actingPlayerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `BLOCK_ATTEMPT`; `blockingMinion != null && action.intercept() >= action.stealth()` | Sets `ACTION_OUTCOME = BLOCKED`, `ACTION_STEP = RESOLVING`, clears `IMPULSE_PLAYER`, queues `ResolveActionEvent` via `pushFirst` |
| `PassActionImpulse(gameId, playerId)` -> `PassActionImpulseEvent` | `playerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `SELECT_BLOCKERS`, `BLOCK_ATTEMPT`, or `BLOCKS_DECLINED` | Finalizes Tier-2 decline when applicable, increments `CONSECUTIVE_PASSES`, and rotates `IMPULSE_PLAYER` around `impulseOrder()` (`< order.size()`) or resolves the step (`>= order.size()`) per Section 5.2 |

**Defense-in-Depth Validation**: Both `GameMessageHandler` (synchronously on receive) and `ActionView` (when executing events) enforce the state/impulse/intercept preconditions via `TraceContext` (`EngineInvalidArgumentException`), preventing stale queued events after an intervening state change.

---

## 6. `CardRequirements` Extensions for `isUsable`

Add composable `BiPredicate<Game, View>` predicates to [CardRequirements.java](../src/main/java/net/vekn/vtes/cards/CardRequirements.java) so action, modifier, reaction, and block constraints live directly inside card `.usable(...)` definitions:

### 6.1 Action Context & Impulse Predicates
- `hasActiveAction()` — `game.view().currentAction().isPresent()`
- `inActionState(ActionState... states)` — active action's `state()` is in `states`
- `isActionKind(ActionKind kind)` / `isBleedAction()` / `isHuntAction()` / `isPoliticalAction()` / `isRescueAction()` / `isDiablerieAction()`
- `isDirectedAction()` / `isUndirectedAction()`
- `isDirectedAtController()` — active action is directed and `effectiveTargetPlayerId()` equals subject's player/controller ID
- `hasImpulse()` — active action's `impulsePlayerId()` equals subject's player/controller ID (and no `CANCEL_WINDOW` / open modifier/reaction is currently blocking impulse)
- `isAwakeForCurrentAction()` — subject minion has an attached wake effect (`wakesSubject()`) on the active action
- `isReadyToReact()` — `allOf(isReady(), anyOf(isUnlocked(), isAwakeForCurrentAction()))`

### 6.2 Role Predicates
- `isActingPlayer()` — subject's player/controller matches `action.actingPlayerId()`
- `isActingMinion()` — `subject` is `action.actingMinion()`
- `isBlockingMinion()` — `action.blockingMinion()` is present and matches `subject.id()`
- `blockingMinionControlledByController()` — `action.blockingMinion()` is controlled by subject's player/controller
- `hasBlockingMinion()` — `action.blockingMinion().isPresent()`
- `hasNoBlockingMinion()` — `action.blockingMinion().isEmpty()`
- `isCurrentBlockingPlayer()` — subject's player/controller matches `action.currentBlockingPlayerId()`

### 6.3 Block Declaration & Stealth/Intercept Predicates
- `canDeclareBlock()` — usable on a candidate blocking minion when:
  1. `hasActiveAction()` and `action.state() == ActionState.SELECT_BLOCKERS`
  2. `action.blockingMinionId().isEmpty()` and controller holds `hasImpulse()`
  3. Controller is not the acting player and `!action.hasDeclinedBlocks(controllerId)`
  4. Either controller equals `currentBlockingPlayerId()` (Tier 1), or `action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(subject)` (Tier 2 passive ability like *Anneke*)
  5. Subject is ready to react (`isReadyToReact()`) and a minion (`isMinion()`)
  6. `!action.hasAttemptedBlock(subject.id())` and `!action.isBlockingForbidden(subject)`
- `canDeclareCrossTableBlock()` — usable on a candidate minion for card-driven cross-table block reactions (*Eagle's Sight* `[AUS]`, *Falcon's Eye* `[SPI]`) strictly outside normal blocks:
  1. `action.isCrossTableBlockWindowOpen()` (Tier 2) and controller has impulse, is not acting, `!isNormalBlockingPlayer(controllerId)`, and `!hasDeclinedBlocks(controllerId)`
  2. `isMinion()`, `isReadyToReact()`, `!hasAttemptedBlock`, `!isBlockingForbidden`
- `canGainStealth()` — usable on the acting minion when `hasActiveAction()`, `isActingMinion()`, `hasImpulse()`, `hasBlockingMinion()`, and `action.intercept() >= action.stealth()`.
- `canGainIntercept()` — usable on the blocking minion when `hasActiveAction()`, `isBlockingMinion()`, `hasImpulse()`, and `action.stealth() > action.intercept()`.
- `canGrantIntercept()` — usable on any non-acting player's minion while a blocking minion exists, `hasImpulse()`, and `action.stealth() > action.intercept()` (supporting targeted intercept such as *Tourette's Voice* `[mel]`/`[MEL]` and *Organized Resistance*).
- **Additional `StandardGameActions` helpers**: `blockingMinionTargetValidator(ownControlOnly[, requirement])`, `canMinionAttemptUnlockBlock(game, candidate)`, and `unlockAndBlockTargetValidator(requirement)` (used by *Second Tradition: Domain* and *Organized Resistance*).

### 6.4 Once-per-Action Card Predicates
- `notPlayedModifierInAction(String cardId)` — requires `hasActiveAction()` and `!action.hasPlayedModifier(subject.id(), cardId)`
- `notPlayedReactionInAction(String cardId)` — requires `hasActiveAction()` and `!action.hasPlayedReaction(subject.id(), cardId)`

---

## 7. Built-in Standard Actions & Resolution Pipeline (`ResolveActionEvent`)

### 7.1 Built-in Standard Actions ([StandardGameActions.java](../src/main/java/net/vekn/vtes/effects/StandardGameActions.java))

Every built-in minion action converts from `.use()`/stub `.action()` into a full `GameActionType.ACTION` definition with arguments and `.resolveAction(...)`:

| Built-in Action | Kind & Directed | Stealth | Arguments | Resolution Effect (Only on `ActionOutcome.SUCCESSFUL`) |
| :--- | :--- | :---: | :--- | :--- |
| `BLEED` | `ActionKind.BLEED`, directed (`true`) | `0` | `TARGET_PLAYER`: active player's current `preyId()` (or valid bleed target validated at declaration) | Computes `amount = action.bleedAmount()`; burns `amount` pool from target player via `payPool`; resulting oust is processed asynchronously afterward via `CheckGameStateEvent` |
| `HUNT` | `ActionKind.HUNT`, undirected (`false`) | `1` | *(none)* | Computes `amount = action.huntAmount()`; acting vampire gains `amount` blood from blood bank (`actingMinion.set(BLOOD, blood + amount)`) |
| `RESCUE` | `ActionKind.RESCUE`, undirected/directed (`false` if rescuing own torpor vampire; `true` if targeting another Methuselah's vampire) | `0` | `TARGET_MINION`: ready/torpor check -> must be a vampire in `Region.TORPOR` | Moves target vampire from `Region.TORPOR` to `Region.READY` (`target.moveTo(Region.READY)`), reconciling its controller *(payment/blood transfer options if specified by rescue variant)* |
| `DIABLERIE` | `ActionKind.DIABLERIE`, directed if targeting another Methuselah's torpor vampire (`false` if own) | `0` | `TARGET_MINION`: vampire in `Region.TORPOR` | Executes diablerie resolution hook (burns target vampire to `ASH_HEAP`, transfers equipment/blood options, initiates Blood Hunt hook on older victim) |

*(Note: Built-in `BLEED` still respects `READY_MINION_ACTION` + `isActivePlayer()` + NRA per [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md); `HUNT` remains `.unlimited()` and conditional `.mandatory(...)` when `BLOOD == 0`.)*

### 7.2 `GameEventHandler.handleResolveAction(Game, ResolveActionEvent)` & `CheckGameStateEvent`

Executed deterministically from `GameEventQueue`:
1. Look up `ActionView action = game.getView(event.actionId(), ActionView.class)`. Return idempotently if missing or `action.state() != ActionState.RESOLVING`.
2. Read `ActionOutcome outcome = action.outcome()`.
3. **Action's own effect (`SUCCESSFUL` only)**:
   - If `outcome == ActionOutcome.SUCCESSFUL`, invoke `action.definition().resolve(game, action)`.
   - Never invoke `resolve` for `ActionOutcome.BLOCKED` or `ActionOutcome.FAILED`.
4. **Attached modifier & reaction resolution effects**:
   - Collect attached `ActionEffectView`s sorted strictly by `Attributes.INDEX`.
   - For each `ActionEffectView effectView`, iterate `effectView.definition().resolutionEffects()` and execute every `ActionResolutionEffect` where `resolutionEffect.timing().matches(outcome)`:
     - `SUCCESSFUL` runs `ON_SUCCESS` and `ALWAYS`
     - `BLOCKED` runs `ON_FAILURE`, `ON_BLOCKED`, and `ALWAYS`
     - `FAILED` runs `ON_FAILURE`, `ON_FAILED_UNBLOCKED`, and `ALWAYS`
5. **Blocked transition**:
   - If `outcome == ActionOutcome.BLOCKED`, logs/invokes the combat transition hook between `action.actingMinion()` and `action.blockingMinion()` (the full Combat session lifecycle will be implemented in the upcoming Combat milestone).
6. **Card & Entity cleanup**:
   - Move any action card (`SOURCE_CARD`) still in `Region.AS_IS_PLAYED` (plus defensive fallback for any effect `SOURCE_CARD` still in `AS_IS_PLAYED`) to `Region.ASH_HEAP` and reconcile affected players *(cards already moved to `Region.IN_PLAY` by equipment/ally/retainer/political resolvers stay in `IN_PLAY`, and committed modifiers/reactions already moved to `ASH_HEAP` in Step 2.3)*.
   - Set `action.set(ACTION_STEP, ActionState.RESOLVED)`.
   - Delete every attached `ActionEffectView` entity and the `Action` entity via `game.removeEntity(...)`.
   - Clear `Attributes.CURRENT_ACTION` on `GameView` and restore `GameWindow.MINION_PHASE_ACTION` when in `ACTION_DECLARATION` or `REACTION_WINDOW`.
7. **Asynchronous state check (`CheckGameStateEvent`)**:
   - Enqueue `CheckGameStateEvent` via `pushFirst` at the end of `handleResolveAction`, as well as after every `READY` non-`ACTION`, non-draw `GameActionFinalizeEvent` (`MASTER`, `MODIFIER`, `REACTION`, `USE`) and after mid-action `BurnPermanentEvent`.
   - Because oust checks are deferred until `CheckGameStateEvent` rather than running synchronously inside `payPool` / `resolveBleedAction`, all action resolution callbacks (`ON_SUCCESS`, `ALWAYS`) and card cleanup complete before a fatally bled or self-ousted Methuselah is removed from the table.

---

## 8. End-to-End Walkthroughs

### 8.1 Bleed + Conditional Modifier + JSON Save/Load + *Deflection* Redirect

Setup: Alice's vampire `A` bleeds Bob (`Bleed` action). Bob controls no ready Ventrue, whereas Charles (Bob's prey) controls a ready Ventrue.
1. Alice plays `BLEED` with `A` (`TARGET_PLAYER = Bob`). `CANCEL_WINDOW` closes (`READY`), creating `ActionView` (`ACTION_KIND = BLEED`, `DIRECTED = true`, `BLOCKING_ORDER = [Bob]`, `CURRENT_BLOCKING_PLAYER = Bob`, `IMPULSE_PLAYER = Alice`, `stealth = 0`, `bleedAmount = 1`), locking `A`, and popping the `GameActionView` (without triggering `CheckGameStateEvent`).
2. Alice plays a conditional modifier `M1` (*+2 bleed, plus +1 bleed against a Methuselah controlling a ready Ventrue*). `ActionEffectView` attaches to `ActionView`, and `M1` moves to Alice's `ASH_HEAP` immediately on commit. Live `action.bleedAmount()` evaluates to `1 + 2 = 3` (since Bob has no ready Ventrue). `M1`'s `CARD_ID` is now recorded on `ActionView` for `A`, so `A` cannot play a second copy of `M1`.
3. **JSON Serialize & Deserialize**: Game state saves and reloads cleanly. `Game.reconcile()` re-links `ActionView`, `ActionEffectView` (sorted by `INDEX`), and re-binds their static `ActionDefinition` and `ActionEffectDefinition` instances—`action.bleedAmount()` is still `3`, and `A` still cannot replay `M1`.
4. Alice passes impulse and Bob calls `DeclineBlocks`, entering Tier-2 cross-table selection (passed through by Charles) and then `ActionState.BLOCKS_DECLINED` (`IMPULSE_PLAYER = Alice`). Alice passes impulse (`IMPULSE_PLAYER = Bob`, `GAME_WINDOW = REACTION_WINDOW`).
5. Bob's unlocked vampire `B1` plays *Deflection* (`TARGET_PLAYER = Charles`) in `BLOCKS_DECLINED` (`Deflection` moves to Bob's `ASH_HEAP` immediately on commit). `Deflection`'s `onAttach` calls `action.changeTargetPlayer(Charles)`:
   - `TARGET_PLAYER` becomes `Charles` and all previous `DECLINED_BLOCK_PLAYERS` are cleared.
   - `M1` re-evaluates dynamically against `Charles`: Charles controls a ready Ventrue, so `action.bleedAmount()` is now **`1 + 2 + 1 = 4`**!
   - `BLOCKING_ORDER` recomputes to `[Charles]`, `CURRENT_BLOCKING_PLAYER = Charles`, `ACTION_STEP` resets to `SELECT_BLOCKERS`, `IMPULSE_PLAYER = Alice`, `CONSECUTIVE_PASSES = 0`.
6. Full-table passes advance through Tier 1, Tier 2, and `BLOCKS_DECLINED`. `ActionView` transitions to `RESOLVING(SUCCESSFUL)` -> `ResolveActionEvent` runs `BLEED`'s resolver (`payPool` reduces Charles's pool by `4`) and cleans up `Action` + `ActionEffectView`s -> `CheckGameStateEvent` ousts Charles and awards Bob Victory Points.

### 8.2 Stealth/Intercept War, `CeaseBlock`, 2nd Blocker & `DeclareBlocked`

Setup: Alice declares `BLEED` on Bob (`stealth = 0`).
1. Alice passes (`IMPULSE_PLAYER = Bob`). Bob calls `DeclareBlock(minion = B1)`.
2. `ActionView` enters `BLOCK_ATTEMPT` (`BLOCKING_MINION = B1`, `BLOCK_ATTEMPT = 1`, **`IMPULSE_PLAYER = Bob`**—always starting with the blocking player, with `impulseOrder = [Bob, Alice, ...others]`).
   - `B1` passes impulse to Alice: `canGainStealth()` is `true` for `A` (`intercept 0 >= stealth 0`), `canGainIntercept()` is `false` for `B1`.
3. Alice plays *Lost in Crowds* at `[obf]` (`+1 stealth` -> `stealth = 1`).
   - Now `stealth (1) > intercept (0)`: `canGainStealth()` becomes `false` for `A`, while `canGainIntercept()` becomes `true` for `B1` once impulse reaches Bob. Non-involved players holding impulse in `REACTION_WINDOW` can also play wake cards (*On the Qui Vive*) and eligible reactions (*Tourette's Voice* `[MEL]` targeting `B1`).
4. Bob plays *Enhanced Senses* at `[aus]` (`+1 intercept`, scoped to `BLOCK_ATTEMPT = 1`, `SUBJECT = B1` -> `intercept = 1`). `B1` cannot play a second *Enhanced Senses*, and because `intercept (1) >= stealth (1)`, `canGainIntercept()` is `false` for `B1`. Impulse rotates back to Alice.
5. Suppose Alice plays +2 stealth (`stealth = 3 > intercept = 1`) and impulse rotates back to Bob; Bob calls `CeaseBlock`:
   - `B1` voluntarily ceases blocking (`ACTION_STEP = SELECT_BLOCKERS`, `IMPULSE_PLAYER = Alice`; `B1` is not added to `ATTEMPTED_BLOCKERS` and may block again if desired). Alice passes impulse back to Bob.
   - Bob calls `DeclareBlock(minion = B2)`: `BLOCK_ATTEMPT` increments to `2`. Because `Enhanced Senses` was scoped to `blockAttempt == 1` (`SUBJECT = B1`), `action.intercept()` starts at `B2`'s base intercept (`0`), while `action.stealth()` remains `3`!

### 8.3 Block-Forbidding Effects (*Seduction* & *Elder Impersonation*)

1. **Before Block (`Seduction`)**: Alice targets Bob's minion `B1` with *Seduction* in `SELECT_BLOCKERS`. While attached, `B1` fails `CardRequirements.canDeclareBlock()` (`isBlockingForbidden(B1) == true`), so Bob cannot declare `B1` as a blocker (`DeclareBlock(..., B1)` throws `EngineInvalidArgumentException`).
2. **During `BLOCK_ATTEMPT` (`Elder Impersonation`)**: `B1` is currently `BLOCKING_MINION` in `BLOCK_ATTEMPT`. Alice plays an effect forbidding `B1` from blocking (`onAttach` / `enforceBlockRestrictions()`). Because `B1` is now forbidden, `B1` immediately ceases blocking (`blockingMinion` cleared, `B1` added to `ATTEMPTED_BLOCKERS`, `ACTION_STEP = SELECT_BLOCKERS`, `IMPULSE_PLAYER = Alice`).

### 8.4 Outcome-Scoped Resolution Effects (`ON_SUCCESS`, `ON_FAILURE`, `ON_BLOCKED`, `ON_FAILED_UNBLOCKED`)

Suppose Alice attaches `ModA` (`ON_SUCCESS`: unlock acting minion; `ON_FAILURE`: acting minion burns 1 blood) and `ModB` (`ON_BLOCKED`: inflict 1 damage to blocker; `ALWAYS`: owner gains 1 pool at end of action):
- **If `SUCCESSFUL`**: `Action`'s own resolver runs -> `ModA.ON_SUCCESS` unlocks actor -> `ModB.ALWAYS` grants +1 pool.
- **If `BLOCKED`**: `Action`'s own resolver is **skipped** -> `ModA.ON_FAILURE` burns 1 blood -> `ModB.ON_BLOCKED` runs -> `ModB.ALWAYS` grants +1 pool -> combat begins.
- **If `FAILED` (unblocked)**: `Action`'s own resolver is **skipped** -> `ModA.ON_FAILURE` burns 1 blood -> `ModB.ALWAYS` grants +1 pool -> `ModB.ON_BLOCKED` is skipped, no combat.

### 8.5 Cross-Table Blocking, Wake Reactions & Multi-Player Fixed Order

1. **Directed Permanent & Undirected Order**: Actions targeting a minion or permanent (e.g., *Diablerie* against Charles's torpor vampire) restrict Tier 1 to `[Charles]`; undirected actions (e.g., *Hunt*) restrict Tier 1 to `[prey, predator]`.
2. **Tier-2 Cross-Table Reactions & Passive Abilities**: Once Tier 1 declines, Tier 2 opens (`currentBlockingPlayer == null`) for remaining non-normal opponents: *Eagle's Sight* `[AUS]` and *Falcon's Eye* `[SPI]` grant 0 intercept and are strictly limited to Tier-2 non-normal players, while vampire *Anneke* blocks passively via `DeclareBlock` in Tier 2 when an opponent's vampire is acting (and in Tier 1 if controlled by the active normal blocker).
3. **Wake Without Unlocking**: *On the Qui Vive*, *Wake with Evening's Freshness*, and *Forced Awakening* keep the minion physically `LOCKED = true` while setting `wakesSubject()` for the current action; *Forced Awakening* burns 1 blood at resolution unless that vampire successfully blocks the action (`ActionOutcome.BLOCKED` with `blockingMinionId == subjectId`).

---

## 9. Phased Implementation Plan

Following [AGENTS.md](../AGENTS.md) (`<= 10` files per batch, Fluent Builder + Composition, no `get`/`set` accessor prefixes, full Javadoc, and comprehensive JUnit 5 tests):

1. **Batch 1 — Core Contracts, Views & Attribute Pipeline (`<= 10` files)**
   - Enums: `ActionState`, `ActionOutcome`, `ActionKind`, `ActionResolutionTiming`, `EntityType.ACTION_EFFECT`.
   - Effects/Predicates: `ActionResolutionEffect`, `ActionEffectConsumer`, `BlockRestrictionPredicate`, `ActionContextCondition`, `ConditionalActionAttributeEffect`.
   - Views & Attributes: `Attributes` constants, `Views` (`ACTION_EFFECT` mapping), `ActionEffectView`, expanded `ActionView` (state, arguments, `stealth`/`intercept`/`bleedAmount`/`huntAmount`, `enforceBlockRestrictions`, `changeTargetPlayer`, `reconcile()`), plus unit tests.
2. **Batch 2 — Definition Extensions & `CardRequirements` (`<= 10` files)**
   - `GameActionDefinition` & `GameActionDefinitionBuilder` (`cardId`, `actionKind`, `baseStealth`, `locksActingMinion`, `resolveAction`, `actionAttributeEffects`, `blockRestrictions`, `resolutionEffects`, `onAttach`, `requiresBlock`, automatic `MODIFIER`/`REACTION` baseline usability).
   - `CardBuilder` (`cardId` propagation onto inline action definitions).
   - `CardRequirements` (`hasActiveAction`, `inActionState`, `isActionKind`, `isDirectedAction`, `isDirectedAtController`, `hasImpulse`, `isActingMinion`, `isBlockingMinion`, `hasBlockingMinion`, `hasNoBlockingMinion`, `isCurrentBlockingPlayer`, `canDeclareBlock`, `canGainStealth`, `canGainIntercept`, `notPlayedModifierInAction`, `notPlayedReactionInAction`), plus unit tests.
3. **Batch 3 — Dedicated Messages, Events, Impulse Ping-Pong & Resolution (`<= 10` files)**
   - Messages: `DeclareBlock`, `CeaseBlock`, `DeclineBlocks`, `DeclareBlocked`, `PassActionImpulse`.
   - Events: `DeclareBlockEvent`, `CeaseBlockEvent`, `DeclineBlocksEvent`, `DeclareBlockedEvent`, `PassActionImpulseEvent`, `ResolveActionEvent`, `Events`.
   - Handlers & `GameView`: `GameMessageHandler` validation & dispatch, `GameEventHandler.handleResolveAction` + control event handlers, `GameView.currentAction()` + `oustPlayer` (`EntityType.ACTION`/`ACTION_EFFECT` exclusion & mid-action target/actor oust handling), plus unit tests.
4. **Batch 4 — Built-in Actions, Hand-Card Commit Wiring & End-to-End Verification (`<= 10` files)**
   - `ChooseGameAction` / `GameActionView` (`providerId` hand-card move to `AS_IS_PLAYED`) and `GameEventHandler.handleGameActionFinalize` wiring for `ACTION` (creating `ActionView`), `MODIFIER`/`REACTION` (attaching `ActionEffectView`), and `GameWindow` transitions.
   - `StandardGameActions` (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE` converted to full `ACTION`s with arguments and `resolveAction`).
   - End-to-end tests covering all walkthroughs (including mid-action JSON serialization + *Deflection* target change + stealth/intercept war + block restrictions + `ON_SUCCESS`/`ON_FAILURE`/`BLOCKED` outcomes), plus updates to [game-action-and-effect-design.md](game-action-and-effect-design.md) and [requirements_roadmap.md](requirements_roadmap.md).

---

## 10. Political Actions & Referendums

Political actions (`ActionKind.POLITICAL`) begin as standard undirected actions in `SELECT_BLOCKERS` / `BLOCKS_DECLINED`. When unblocked, `ActionView.enterResolving(ActionOutcome.SUCCESSFUL)` branches to `ActionState.REFERENDUM` instead of immediately resolving, gathering optional terms via `GameActionType.REFERENDUM` (`GameWindow.REFERENDUM_TERMS`) and running `ReferendumView` through `PRE_POLLING`, `POLLING` (including Priscus 3-vote blocks and optional Edge burn), `RESOLVING`, and `POST_REFERENDUM` before completing the parent `ActionView` as `ActionOutcome.SUCCESSFUL` (or `ActionOutcome.FAILED` if cancelled via `Delaying Tactics`). See [political-action-design.md](political-action-design.md) for full details.
