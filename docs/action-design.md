# VTES Rules Engine Design: Minion Action Subsystem

## 1. Overview & Design Goals

This document specifies the **Minion Action Subsystem** for *Vampire: The Eternal Struggle*, governing minion actions declared during `Phase.MINION`—both built-in actions (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE` in [StandardGameActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L312-L361)) and library Action cards or provided permanent actions (`GameActionType.ACTION`).

Per [AGENTS.md](file:///home/karel/vtes-projects/vtes-engine/AGENTS.md), the design enforces:
- **100% Serializability**: All durable action state lives inside `Entity` attributes using `UUID`, `String`, enum names, and integer/boolean strings. Static definitions and cached view lists are re-bound non-mutatingly inside `reconcile()`.
- **Clean Separation (`GameActionView` vs. `ActionView`)**:
  - [GameActionView](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameActionView.java) (`EntityType.GAME_ACTION`) handles **card/ability invocation**: moving a card in `HAND` to `Region.AS_IS_PLAYED`, gathering required arguments (`TARGET_PLAYER`, `TARGET_MINION`, `TARGET_CARD`, etc.), and running `GameWindow.CANCEL_WINDOW` (e.g., *Direct Intervention* or card-cancel checks).
  - [ActionView](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/ActionView.java) (`EntityType.ACTION`) is created **once the initiating `GameActionView` commits as `GameActionState.READY`** and holds the ongoing minion action context across `SELECT_BLOCKERS`, `BLOCK_ATTEMPT`, `RESOLVING`, and `RESOLVED`.
- **Nested Modifiers & Reactions Without Stack Deadlock**: Because the originating `GameActionView` creates `ActionView` and then pops off the `GAME_ACTION` stack, acting and defending minions play Action Modifiers (`GameActionType.MODIFIER`) and Reactions (`GameActionType.REACTION`) as independent `GameActionView` invocations (each gathering its own arguments and passing `CANCEL_WINDOW`), which attach durable `ActionEffectView` children (`EntityType.ACTION_EFFECT`) onto `ActionView`.
- **Strict VTES Impulse & Dedicated Control Messages**: Acting and defending Methuselahs alternate impulse explicitly via `PassActionImpulse` and dedicated action-control messages (`DeclareBlock`, `CeaseBlock`, `DeclineBlocks`, `DeclareBlocked`) cleanly separated from `GameActionDefinition` card/ability plays.

---

## 2. Two-Tier Action Model & Serialization (`ActionView` & `ActionEffectView`)

### 2.1 Lifecycle Hand-off from `GameActionView` to `ActionView`

When a player selects an action (`ChooseGameAction` -> [GameView.newGameAction](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L200-L257)):
1. `GameActionView` initializes (`EntityType.GAME_ACTION`, `type = GameActionType.ACTION`), moving any hand card (whether `subject` or `provider`) to `Region.AS_IS_PLAYED`.
2. `GameActionView` collects all declared arguments (`TARGET_PLAYER`, `TARGET_MINION`, `TARGET_CARD`, etc.).
3. `GameActionView` opens `GameWindow.CANCEL_WINDOW`.
   - If `CANCELLED`: `handleGameActionFinalize` moves the `AS_IS_PLAYED` card to `Region.ASH_HEAP` without locking the minion or creating an `Action` entity.
   - If `READY`: [GameEventHandler.handleGameActionFinalize](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java#L225-L251) delegates `GameActionType.ACTION` commit to `ActionView`:
     - Creates and registers a new `EntityType.ACTION` (`ActionView`), copies `GAME_ACTION_ID`, `CARD_ID` (if card-backed), `SOURCE_CARD` (physical card/permanent UUID if present), `SUBJECT` / `ACTING_MINION`, `ACTING_PLAYER`, `EFFECT_LEVEL`, and **all gathered arguments** onto the `Action` entity.
     - Sets `Attributes.CURRENT_ACTION` on `GameView` to the new `Action` entity UUID.
     - Locks the acting minion (`LOCKED = true`) when `def.locksActingMinion()` is `true` (default for minion actions).
     - Computes initial `DIRECTED` flag and `BLOCKING_ORDER`, enters `ActionState.SELECT_BLOCKERS` with `IMPULSE_PLAYER = actingPlayerId`, `CONSECUTIVE_PASSES = 0`, and updates `GameWindow` (`ACTION_DECLARATION` when acting player holds impulse, `REACTION_WINDOW` when blocking player holds impulse).
     - Removes the originating `GameActionView` from the stack so replacement draws (`DrawToHandSizeEvent`) and nested modifiers/reactions proceed normally.

### 2.2 `ActionView` (`EntityType.ACTION`) Serialized State

[ActionView](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/ActionView.java#L23-L31) keeps `owner()` and `controller()` resolving to `GameView` (`game.id()`) so oust cleanup (`GameView.oustPlayer`) and card ownership filters never treat an active action as a permanent controlled by a player.

| Attribute Constant (`Attributes`) | Type / Format | Meaning & Lifecycle Role |
| :--- | :--- | :--- |
| `GAME_ACTION_ID` | `String` | Definition ID of the declared action; used in `ActionView.reconcile()` to re-bind `definition` and access its `actionResolver` |
| `CARD_ID` | `String` *(opt.)* | Static `Card.id()` when initiated from a card; absent for built-in actions |
| `SOURCE_CARD` | `UUID` *(opt.)* | Physical card entity UUID (`AS_IS_PLAYED` hand card or providing permanent in play) |
| `SUBJECT` / `ACTING_MINION` | `UUID` | Acting minion entity UUID |
| `ACTING_PLAYER` | `UUID` | Controlling Methuselah UUID at declaration time |
| `EFFECT_LEVEL` | `String` *(opt.)* | Inferior/superior play mode marker when applicable |
| `ARGUMENTS` | `String` (CSV) | Ordered names of arguments copied from the originating `GameActionView` (`targetPlayer`, `targetMinion`, `targetCard`, etc.) |
| `TARGET` / `TARGET_PLAYER` / `TARGET_MINION` / `TARGET_CARD` / ... | `String` / `UUID` | All gathered argument values persisted directly on `Action` for inspection and reaction mutation (e.g., *Deflection*) |
| `ACTION_KIND` | `ActionKind` | Semantic kind (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`, `POLITICAL`, `EQUIP`, `RECRUIT`, `EMPLOY`, `ENTER_COMBAT`, `OTHER`) |
| `DIRECTED` | `boolean` | `true` when directed at another Methuselah or a permanent/minion controlled by another Methuselah; `false` when undirected |
| `ACTION_STEP` | `ActionState` | Current step (`DECLARED`, `SELECT_BLOCKERS`, `BLOCK_ATTEMPT`, `RESOLVING`, `RESOLVED`) |
| `ACTION_OUTCOME` | `ActionOutcome` *(opt.)* | Final resolution outcome (`SUCCESSFUL`, `BLOCKED`, `FAILED`) set upon entering `RESOLVING` |
| `BLOCKING_MINION` | `UUID` *(opt.)* | Currently blocking minion UUID (`null` when unblocked/selecting; at most one blocker at any time) |
| `BLOCK_ATTEMPT` | `int` | Starts at `0`; increments by `1` whenever a minion declares a block (scopes intercept effects to the active attempt) |
| `ATTEMPTED_BLOCKERS` | `String` (CSV `UUID`) | Minions whose block attempt ceased or failed in the current target cycle; cleared if target changes |
| `BLOCKING_ORDER` | `String` (CSV `UUID`) | Ordered eligible blocking Methuselahs: `[targetPlayer]` for directed actions; `[prey, predator]` (deduplicated, excluding active player and ousted players) for undirected actions |
| `CURRENT_BLOCKING_PLAYER` | `UUID` *(opt.)* | Methuselah currently invited to block or respond in `BLOCKING_ORDER` |
| `IMPULSE_PLAYER` | `UUID` *(opt.)* | Methuselah currently holding action impulse (kept separate from `GameView.PRIORITY_PLAYER` used by `CANCEL_WINDOW`) |
| `CONSECUTIVE_PASSES` | `int` | `0` or `1`; resets to `0` on any played modifier, reaction, or block state transition; advances state at `2` |
| `EFFECT_SEQUENCE` | `int` | Monotonic counter assigning deterministic `Attributes.INDEX` to attached `ActionEffectView`s |
| `STEALTH` | `int` | Base action stealth (e.g., `1` for `HUNT`, `0` for `BLEED`, or card-defined base stealth) |
| `BLEED_AMOUNT` / `HUNT_AMOUNT` | `int` | Base action amounts (`1` for bleed/hunt unless overridden by definition), modified via `View.integerValue` |

`GameView` exposes `Optional<ActionView> currentAction()` backed by `Attributes.CURRENT_ACTION`.

> [!IMPORTANT]
> `GameView.oustPlayer(PlayerView)` ([GameView.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L456-L515)) must exclude `EntityType.ACTION` and `EntityType.ACTION_EFFECT` alongside `EntityType.GAME` and `EntityType.GAME_ACTION` when partitioning controlled entities. If an active action's `ACTING_PLAYER` or current directed `TARGET_PLAYER` is ousted before resolution, or its `actingMinion` leaves play, the engine transitions the active action cleanly to `RESOLVING(ActionOutcome.FAILED)`.

### 2.3 `ActionEffectView` (`EntityType.ACTION_EFFECT`) & Deterministic Reconciliation

When a `GameActionType.MODIFIER` or `GameActionType.REACTION` `GameActionView` reaches `READY`, finalizing it in `GameEventHandler.handleGameActionFinalize`:
1. Moves its source hand card (if still in `AS_IS_PLAYED`) to `Region.ASH_HEAP` and reconciles its controller. *(Exceptions such as permanent/lingering cards can move to `IN_PLAY` in `onAttach`.)*
2. Creates an `EntityType.ACTION_EFFECT` (`ActionEffectView`) owned and controlled by `game.id()`, attached to `ActionView` via `Attributes.ATTACHED_TO = action.id()` with **no `REGION` attribute** (so [View.providedAttributeEffects](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L510-L532) always treats it as active while attached to `ActionView`).
3. Serializes `GAME_ACTION_ID`, `CARD_ID` (if card-backed), `EFFECT_KIND` (`MODIFIER` or `REACTION`), `SUBJECT` (acting or reacting minion UUID), `CONTROLLER` (`game.id()`) / `EFFECT_PLAYER` (playing Methuselah UUID), `EFFECT_LEVEL`, `BLOCK_ATTEMPT` (current `action.blockAttempt()`, scoping reaction intercept to that attempt), monotonic `INDEX = action.nextEffectSequence()`, and **all gathered arguments** from the modifier/reaction `GameActionView`.
4. Invokes any immediate `onAttach` hook defined by the modifier/reaction (e.g., *Deflection* changing `TARGET_PLAYER`, *Second Tradition* unlocking and declaring block, *Obedience* failing the action).
5. Resets `action.consecutivePasses()` to `0`, runs `action.enforceBlockRestrictions()`, reconciles `ActionView`, and keeps `IMPULSE_PLAYER` with the player who played the card (unless an immediate state transition—such as target change or forced block cease—transfers impulse).

**Deterministic JSON Deserialization (`reconcile()`)**:
- `Game.reconcile()` rebuilds `View.attachedViews()` across `HashMap`-stored entities; `ActionView.attachedEffects()` sorts attached `ActionEffectView`s by `Attributes.INDEX` (`Comparator.comparingInt(View::index)`) so modifier evaluation and `ActionResolutionEffect` execution order are 100% invariant across JSON save/load.
- `ActionEffectView.reconcile()` re-binds its transient `GameActionDefinition` via `GAME_ACTION_ID` just like `GameActionView.reconcile()`.

### 2.4 Once-per-Action Card Play Limits

Per VTES rules:
- **Acting minion modifier limit**: During an action, the acting minion can play each action modifier card (`CARD_ID`) at most once (`action.hasPlayedModifier(minionId, cardId)` checks attached `ActionEffectView`s with `EFFECT_KIND == MODIFIER` matching `SUBJECT == minionId` and `CARD_ID == cardId`). Playing a modifier at inferior or superior shares the same `CARD_ID`, blocking playing the other mode or another physical copy of the same card in that action.
- **Reacting minion reaction limit**: During an action, each reacting minion can play each reaction card (`CARD_ID`) at most once (`action.hasPlayedReaction(minionId, cardId)` checks attached `ActionEffectView`s with `EFFECT_KIND == REACTION` matching `SUBJECT == minionId` and `CARD_ID == cardId`). A *different* reacting minion may still play a copy of that same reaction card during the same action.
- **Cancelled plays do not count**: If a modifier or reaction is cancelled in `CANCEL_WINDOW` (`GameActionState.CANCELLED`), no `ActionEffectView` is created or attached, so that card is not marked as played for the action. *(Note: this `ActionEffectView`-backed check cleanly complements the `ACTION_USED_ACTIONS` design in [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md) for non-card or pre-commit checks, and directly survives mid-action JSON serialization without extra buckets.)*

---

## 3. Core Contracts, Enums & Definition Extensions

### 3.1 New Enums (`net.vekn.vtes.enums`)

- **`EntityType.ACTION_EFFECT`**: Added to [EntityType.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/enums/EntityType.java), mapped to `ActionEffectView::new` in `Views`.
- **`ActionState`**:
  - `DECLARED` — transient initialization step upon creating `ActionView` before transitioning to `SELECT_BLOCKERS`
  - `SELECT_BLOCKERS` — acting player and `CURRENT_BLOCKING_PLAYER` pass impulse; blockers may be declared or declined
  - `BLOCK_ATTEMPT` — a single `blockingMinion` has declared a block; stealth, intercept, block-ceasing, and block-forbidding effects play out via impulse ping-pong
  - `RESOLVING` — outcome decided (`SUCCESSFUL`, `BLOCKED`, or `FAILED`); awaiting `ResolveActionEvent` execution
  - `RESOLVED` — effects evaluated and cleanup complete
- **`ActionOutcome`**:
  - `SUCCESSFUL` — unblocked (or unblockable) action succeeds
  - `BLOCKED` — action is blocked by `blockingMinion` (fails to succeed and transitions toward combat)
  - `FAILED` — action fails without being blocked (e.g., *Obedience*, invalidated/missing target)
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
> `CardEffect` ([CardEffect.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/CardEffect.java)) can either be retired once `ActionResolutionEffect` + `actionAttributeEffects` + `onAttach` ship on `GameActionDefinition`, or implemented by action-chain helpers if externalized card-effect classes are later added. All action-chain behaviors below serialize strictly via `GAME_ACTION_ID` on `ActionView` / `ActionEffectView` so static lambdas never need Java serialization.

### 3.3 `GameActionDefinition` & `GameActionDefinitionBuilder` Extensions

Extend [GameActionDefinition](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionDefinition.java) and [GameActionDefinitionBuilder](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java) with backwards-compatible defaults:

- **Shared metadata**:
  - `Optional<String> cardId()` *(populated automatically by `CardBuilder` when building card definitions so `MODIFIER`/`REACTION` once-per-action baseline usability works with 2-arg `isUsable(Game, View)`)*
- **For `GameActionType.ACTION`**:
  - `Optional<ActionKind> actionKind()` (e.g., `.bleed()`, `.hunt()`, `.rescue()`, `.diablerie()`, `.actionKind(ActionKind)`)
  - `int baseStealth()` (default `0`; `1` for `HUNT`)
  - `boolean locksActingMinion()` (default `true`; overrideable via `.unlocksAfterAction()` / `.locksActingMinion(boolean)` for special cases)
  - `boolean isDirected(Game, GameActionView)` (defaults to `false` for `HUNT`, `true` for `BLEED`/`RESCUE`/`DIABLERIE`, or computed from target player/card controller)
  - `BiConsumer<Game, ActionView> actionResolver()` (`.resolveAction(...)`, executed **only** when `outcome == ActionOutcome.SUCCESSFUL`)
- **For `GameActionType.MODIFIER` / `GameActionType.REACTION`**:
  - `List<AttributeEffect> actionAttributeEffects()` — ongoing action-level deltas while attached to `ActionView` (`+1 stealth`, `+1 intercept`, `+2 bleedAmount`, `+1 huntAmount`, `-1 bleedAmount`, or context-conditional `+1 bleedAmount` using `ActionContextAttributeEffect`)
  - `List<BlockRestrictionPredicate> blockRestrictions()` (`.forbidsBlock(...)`)
  - `List<ActionResolutionEffect> resolutionEffects()` (`.onActionSuccess(...)`, `.onActionFailure(...)`, `.onActionBlocked(...)`, `.onActionFailedUnblocked(...)`, `.onActionResolution(...)`)
  - `boolean requiresBlockDeclaration()` (`.requiresBlock()` — reaction also declares the reacting minion as the blocker upon attaching, e.g., *Second Tradition*, *Eagle's Sight*, *Forced Awakening* + block)
  - `ActionEffectConsumer onAttachEffect()` (`.onAttach(...)` — immediate side effect when the `ActionEffectView` attaches, e.g., *Deflection* calling `action.changeTargetPlayer(...)`, *Obedience* calling `action.fail()`, *Wake with Evening's Freshness* marking usable while locked)
- **Automatic Baseline Usability in `GameActionDefinitionBuilder.build()`**:
  Paralleling how `.master()` and `.masterOutOfTurn()` automatically prepend phase/priority checks:
  - **`GameActionType.MODIFIER`**: prepends `hasActiveAction()`, `inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT)`, `hasImpulse()`, `isActingMinion()`, and (if `cardId != null`) `notPlayedModifierInAction(cardId)`.
  - **`GameActionType.REACTION`**: prepends `hasActiveAction()`, `inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT)`, `hasImpulse()`, `not(isActingMinion())`, `isBlockingOrEligibleReactionSubject()`, and (if `cardId != null`) `notPlayedReactionInAction(cardId)`.

> [!NOTE]
> Playing minion-scoped `HAND` cards (`Action`, `Modifier`, `Reaction`) requires tracking the hand card UUID separately from the acting/reacting minion (`subject`), matching `ChooseGameAction.providerId` / `Attributes.PROVIDER` designed in [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md#L255-L260). `GameActionView.initGameAction()` moves whichever of `provider()` or `subject()` is a `CARD` in `Region.HAND` to `Region.AS_IS_PLAYED`.

---

## 4. Dynamic Modifiers, Stealth/Intercept Math & Argument Re-Evaluation

### 4.1 Live Action Attribute Evaluation (`ActionView`)

`ActionView` overrides `providedAttributeEffects` / delegates to [View.integerValue](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L603-L606) over attached `ActionEffectView`s ordered by `INDEX` so conditional effects re-evaluate automatically whenever state or arguments change:

1. **Conditional Action Effects (`ConditionalActionAttributeEffect`)**:
   - Extends `NumericAttributeEffect` / implements `AttributeEffect` with an `ActionContextCondition` evaluated dynamically inside `appliesTo(String attribute, View provider, View host)` using `(host.game(), host.as(ActionView.class), provider.as(ActionEffectView.class))`.
   - Example: *"+1 bleed when bleeding a Methuselah who controls a ready Ventrue"* checks live whether `action.targetPlayer()` controls at least one ready minion whose evaluated `CLAN` is `"Ventrue"` (`CardRequirements.controlsMinionMatching(allOf(isReady(), hasClan("Ventrue")))`). If the bleed is redirected via *Deflection* to a Methuselah with no ready Ventrue, the `+1 bleed` immediately ceases to apply; if redirected *to* one who controls a ready Ventrue, the `+1 bleed` immediately applies!
2. **Acting-Minion Stealth (`action.stealth()`)**:
   - Equal to `action.integerValue(Attributes.STEALTH, baseStealth).value() + actingMinion.integerValue(Attributes.STEALTH, 0).value()`.
   - Stealth modifiers from `ActionEffectView` (and innate acting-minion/equipment stealth) persist for the entire action across all block attempts.
3. **Blocking-Minion Intercept (`action.intercept()`)**:
   - Returns `0` if `blockingMinion().isEmpty()`.
   - Otherwise equals `blockingMinion.integerValue(Attributes.INTERCEPT, 0).value()` (minion/equipment/location intercept) **plus** all intercept `AttributeEffect` deltas on attached `ActionEffectView`s where `effectView.effectKind() == REACTION` and `effectView.blockAttempt() == action.blockAttempt()` and `blockingMinionId.equals(effectView.subjectId())`.
   - **Per-attempt scoping**: If Blocker A gains +2 intercept during attempt #1 and then ceases blocking (`CeaseBlock`), Blocker B in attempt #2 starts fresh with Blocker B's own intercept (`blockAttempt == 2` filters out attempt #1's reaction intercept).
4. **Bleed & Hunt Amounts (`action.bleedAmount()`, `action.huntAmount()`)**:
   - `bleedAmount()`: `Math.max(0, actingMinion.integerValue(Attributes.BLEED_AMOUNT, 1).value() + bleedModifierDelta)` where `bleedModifierDelta` comes from `action.integerValue(Attributes.BLEED_AMOUNT, 0)` across all attached `ActionEffectView`s (e.g., *Conditioning* `+2`/`+3`, conditional `+1`, *Telepathic Counter* `-1`/`-2`).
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
   - Clears `BLOCKING_MINION`, clears `ATTEMPTED_BLOCKERS` (new defending Methuselah's minions have not yet attempted to block), and keeps `action.stealth()` and existing `ActionEffectView`s intact (while conditional modifiers dynamically re-evaluate against the new `TARGET_PLAYER`).
   - Recomputes `BLOCKING_ORDER = [newTargetPlayerId]`, sets `CURRENT_BLOCKING_PLAYER = newTargetPlayerId`.
   - Sets `ACTION_STEP = ActionState.SELECT_BLOCKERS`, `IMPULSE_PLAYER = actingPlayerId`, and `CONSECUTIVE_PASSES = 0`.
   - Note: `ActionView.redirectedAction()` also respects any existing bleed once-per-minion/NRA rules (no extra bleed attempt is consumed; the same bleed action is simply redirected).

---

## 5. Action State Machine, Impulse Ping-Pong & Control Protocol

### 5.1 State & Impulse Ping-Pong Flow

```mermaid
stateDiagram-v2
    [*] --> SELECT_BLOCKERS: "Action GameAction READY -> lock actor, init BLOCKING_ORDER"
    SELECT_BLOCKERS --> BLOCK_ATTEMPT: "DeclareBlock or requiresBlock Reaction"
    SELECT_BLOCKERS --> SELECT_BLOCKERS: "Next player in BLOCKING_ORDER after DeclineBlocks or 2 Passes"
    SELECT_BLOCKERS --> SELECT_BLOCKERS: "Deflection redirects TARGET_PLAYER"
    SELECT_BLOCKERS --> RESOLVING: "All blockers pass or DeclineBlocks -> SUCCESSFUL"
    SELECT_BLOCKERS --> RESOLVING: "Action-ending reaction (e.g. Obedience) -> FAILED"

    BLOCK_ATTEMPT --> SELECT_BLOCKERS: "CeaseBlock or forbidden blocker or Deflection redirect"
    BLOCK_ATTEMPT --> SELECT_BLOCKERS: "2 Consecutive Passes when stealth > intercept"
    BLOCK_ATTEMPT --> RESOLVING: "DeclineBlocks -> next player or SUCCESSFUL"
    BLOCK_ATTEMPT --> RESOLVING: "DeclareBlocked (when intercept >= stealth) -> BLOCKED"
    BLOCK_ATTEMPT --> RESOLVING: "2 Consecutive Passes when intercept >= stealth -> BLOCKED"
    BLOCK_ATTEMPT --> RESOLVING: "Action-ending reaction -> FAILED"

    RESOLVING --> RESOLVED: "Handle ResolveActionEvent"
    RESOLVED --> [*]
```

### 5.2 Strict Impulse Ping-Pong Mechanics

During `ActionState.SELECT_BLOCKERS` and `ActionState.BLOCK_ATTEMPT`, priority between the acting player and the current defending/blocking player is governed strictly by `IMPULSE_PLAYER` and `CONSECUTIVE_PASSES`:

1. **Window & Priority Separation**:
   - Whenever `IMPULSE_PLAYER == actingPlayerId`, `GameView` sets `GAME_WINDOW = GameWindow.ACTION_DECLARATION`.
   - Whenever `IMPULSE_PLAYER == currentBlockingPlayerId`, `GameView` sets `GAME_WINDOW = GameWindow.REACTION_WINDOW`.
   - Whenever a player plays a `MODIFIER` or `REACTION` (`ChooseGameAction`), `openCancelWindow` temporarily saves `GameView.PREVIOUS_GAME_WINDOW`, switches to `GameWindow.CANCEL_WINDOW` using `GameView.PRIORITY_PLAYER`, and **does not alter `ActionView.IMPULSE_PLAYER`**. Once `CANCEL_WINDOW` closes, `GameView` restores `ACTION_DECLARATION` / `REACTION_WINDOW` from `ActionView` impulse.
2. **Playing Modifiers / Reactions Keeps Impulse**:
   - Only `actingPlayer` may play `GameActionType.MODIFIER` cards, and only while holding `IMPULSE_PLAYER`.
   - Only `currentBlockingPlayer` (or eligible reacting player when in `REACTION_WINDOW`) may play `GameActionType.REACTION` cards, and only while holding `IMPULSE_PLAYER`.
   - Note: Reactions that play *"as the action is announced"* or during `BLOCK_ATTEMPT` check `CardRequirements.inActionState(...)` and `hasImpulse()`. Any committed modifier/reaction resets `CONSECUTIVE_PASSES = 0` and leaves `IMPULSE_PLAYER` with the player who played it (so the player can chain e.g. stealth + bleed modifier before passing impulse), unless an immediate redirection/cease explicitly resets impulse.
3. **Initial Impulse on State Entry**:
   - Entering `SELECT_BLOCKERS` starts with `IMPULSE_PLAYER = actingPlayerId`, `CONSECUTIVE_PASSES = 0`.
   - Entering `BLOCK_ATTEMPT` (`declareBlock`) starts with `IMPULSE_PLAYER = (intercept >= stealth) ? actingPlayerId : currentBlockingPlayerId` and `CONSECUTIVE_PASSES = 0` (the acting player has first chance to boost stealth if currently behind, whereas if stealth already leads intercept the blocking player has first chance to add intercept).
4. **Passing Impulse (`PassActionImpulse`)**:
   - Valid in `SELECT_BLOCKERS` or `BLOCK_ATTEMPT` when `playerId == IMPULSE_PLAYER`, `CANCEL_WINDOW` is closed, and no `GameActionView` is active on the stack.
   - Increments `CONSECUTIVE_PASSES` by `1`.
   - If `CONSECUTIVE_PASSES < 2`: swaps `IMPULSE_PLAYER` to the other participant (`actingPlayerId <-> currentBlockingPlayerId`) and updates `GameWindow`.
   - If `CONSECUTIVE_PASSES >= 2` (both players passed consecutively with no play):
     - In `SELECT_BLOCKERS`: advances past `currentBlockingPlayer` to the next player in `BLOCKING_ORDER` (resetting `IMPULSE_PLAYER = actingPlayerId`, `CONSECUTIVE_PASSES = 0`), or transitions to `RESOLVING(ActionOutcome.SUCCESSFUL)` if no players remain in `BLOCKING_ORDER`.
     - In `BLOCK_ATTEMPT`:
       - If `action.intercept() >= action.stealth()`: transitions to `RESOLVING(ActionOutcome.BLOCKED)`!
       - If `action.stealth() > action.intercept()`: block attempt fails! Moves `blockingMinion` out of `BLOCKING_MINION` into `ATTEMPTED_BLOCKERS`, transitions to `SELECT_BLOCKERS`, sets `CONSECUTIVE_PASSES = 0`, and returns `IMPULSE_PLAYER = currentBlockingPlayerId` so that defending player may immediately attempt to block with a *different* eligible minion or pass/decline.

### 5.3 Dedicated Control Messages & Events

Player decisions advance the action via dedicated `GameMessage` implementations (`net.vekn.vtes.messages`) routed through [GameMessageHandler](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/messages/GameMessageHandler.java) -> `GameEventQueue` -> [GameEventHandler](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java):

| Message -> Event | Sender Guard | Action State & Condition Guard | Effect on `ActionView` & Queue |
| :--- | :--- | :--- | :--- |
| `DeclareBlock(gameId, playerId, minionId)` -> `DeclareBlockEvent` | `playerId == currentBlockingPlayerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `SELECT_BLOCKERS`; `blockingMinion == null`; `canDeclareBlock(minion)` (`READY`, unlocked, controlled by `playerId`, not in `ATTEMPTED_BLOCKERS`, `!isBlockingForbidden(minion)`) | Sets `BLOCKING_MINION = minionId`, increments `BLOCK_ATTEMPT`, sets `ACTION_STEP = BLOCK_ATTEMPT`, `CONSECUTIVE_PASSES = 0`, `IMPULSE_PLAYER = (intercept >= stealth) ? actingPlayer : blockingPlayer` |
| `CeaseBlock(gameId, playerId)` -> `CeaseBlockEvent` | `playerId == currentBlockingPlayerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `BLOCK_ATTEMPT`; `blockingMinion != null` | Adds `blockingMinion` to `ATTEMPTED_BLOCKERS`, clears `BLOCKING_MINION`, sets `ACTION_STEP = SELECT_BLOCKERS`, `CONSECUTIVE_PASSES = 0`, `IMPULSE_PLAYER = currentBlockingPlayerId` |
| `DeclineBlocks(gameId, playerId)` -> `DeclineBlocksEvent` | `playerId == currentBlockingPlayerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `SELECT_BLOCKERS` or `BLOCK_ATTEMPT` | If `blockingMinion != null`, clears it; advances `CURRENT_BLOCKING_PLAYER` to next player in `BLOCKING_ORDER` (`SELECT_BLOCKERS`, `IMPULSE_PLAYER = actingPlayer`, `CONSECUTIVE_PASSES = 0`, clearing `ATTEMPTED_BLOCKERS`), or if none remain enters `RESOLVING(SUCCESSFUL)` and queues `ResolveActionEvent` via `pushFirst` |
| `DeclareBlocked(gameId, playerId)` -> `DeclareBlockedEvent` | `playerId == actingPlayerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `BLOCK_ATTEMPT`; `blockingMinion != null && action.intercept() >= action.stealth()` | Sets `ACTION_OUTCOME = BLOCKED`, `ACTION_STEP = RESOLVING`, clears `IMPULSE_PLAYER`, queues `ResolveActionEvent` via `pushFirst` |
| `PassActionImpulse(gameId, playerId)` -> `PassActionImpulseEvent` | `playerId == impulsePlayerId`; no open `GAME_ACTION` / `CANCEL_WINDOW` | `SELECT_BLOCKERS` or `BLOCK_ATTEMPT` | Increments `CONSECUTIVE_PASSES` and either toggles `IMPULSE_PLAYER` (`< 2`) or resolves the step (`>= 2`) per Section 5.2 |

**Defense-in-Depth Validation**: Both `GameMessageHandler` (synchronously on receive) and `ActionView` (when executing events) enforce the state/impulse/intercept preconditions via `TraceContext` (`EngineInvalidArgumentException`), preventing stale queued events after an intervening state change.

---

## 6. `CardRequirements` Extensions for `isUsable`

Add composable `BiPredicate<Game, View>` predicates to [CardRequirements.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/CardRequirements.java) so action, modifier, reaction, and block constraints live directly inside card `.usable(...)` definitions:

### 6.1 Action Context & Impulse Predicates
- `hasActiveAction()` — `game.view().currentAction().isPresent()`
- `inActionState(ActionState... states)` — active action's `state()` is in `states`
- `isActionKind(ActionKind kind)` / `isBleedAction()` / `isHuntAction()` / `isPoliticalAction()` / `isRescueAction()` / `isDiablerieAction()`
- `isDirectedAction()` / `isUndirectedAction()`
- `isDirectedAtController()` — active action is directed and `targetPlayerId` equals subject's player/controller ID
- `hasImpulse()` — active action's `impulsePlayerId()` equals subject's player/controller ID (and no `CANCEL_WINDOW` / open modifier/reaction is currently blocking impulse)

### 6.2 Role Predicates
- `isActingMinion()` — `subject` is `action.actingMinion()`
- `isBlockingMinion()` — `action.blockingMinion()` is present and matches `subject.id()`
- `hasBlockingMinion()` — `action.blockingMinion().isPresent()`
- `hasNoBlockingMinion()` — `action.blockingMinion().isEmpty()`
- `isCurrentBlockingPlayer()` — subject's player/controller matches `action.currentBlockingPlayerId()`

### 6.3 Block Declaration & Stealth/Intercept Predicates
- `canDeclareBlock()` — usable on a candidate blocking minion when:
  1. `hasActiveAction()` and `action.state() == ActionState.SELECT_BLOCKERS`
  2. `action.blockingMinionId().isEmpty()`
  3. `isCurrentBlockingPlayer()` and `hasImpulse()` hold for the minion's controller
  4. Subject is ready and unlocked (`isReadyAndUnlocked()`) and a minion (`isMinion()`)
  5. `!action.hasAttemptedBlock(subject.id())`
  6. `!action.isBlockingForbidden(subject)`
- `canGainStealth()` — usable on the acting minion when:
  1. `hasActiveAction()` and `isActingMinion()` and `hasImpulse()`
  2. `hasBlockingMinion()`
  3. `action.intercept() >= action.stealth()` *(acting minion cannot gain stealth if blocking minion has less intercept than acting minion's current stealth)*
- `canGainIntercept()` — usable on the blocking minion when:
  1. `hasActiveAction()` and `isBlockingMinion()` and `hasImpulse()`
  2. `action.stealth() > action.intercept()` *(blocking minion cannot gain intercept unless acting minion has strictly more stealth than current intercept)*

*(Note: Reaction cards that force a minion to become a blocker—such as *Second Tradition: Domain*, *Wake with Evening's Freshness*-style wake+block reactions, or *Eagle's Sight*—apply in `SELECT_BLOCKERS` with `canDeclareBlock()` or their own wake/cross-table block requirements plus `!action.isBlockingForbidden(subject)`.)*

### 6.4 Once-per-Action Card Predicates
- `notPlayedModifierInAction(String cardId)` — requires `hasActiveAction()` and `!action.hasPlayedModifier(subject.id(), cardId)`
- `notPlayedReactionInAction(String cardId)` — requires `hasActiveAction()` and `!action.hasPlayedReaction(subject.id(), cardId)`

---

## 7. Built-in Standard Actions & Resolution Pipeline (`ResolveActionEvent`)

### 7.1 Built-in Standard Actions ([StandardGameActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java))

Every built-in minion action converts from `.use()`/stub `.action()` into a full `GameActionType.ACTION` definition with arguments and `.resolveAction(...)`:

| Built-in Action | Kind & Directed | Stealth | Arguments | Resolution Effect (Only on `ActionOutcome.SUCCESSFUL`) |
| :--- | :--- | :---: | :--- | :--- |
| `BLEED` | `ActionKind.BLEED`, directed (`true`) | `0` | `TARGET_PLAYER`: active player's current `preyId()` (or valid bleed target validated at declaration) | Computes `amount = action.bleedAmount()`; burns `amount` pool from target player (`target.set(POOL, target.pool() - amount)`); triggers `game.view().oustPlayer(target)` if `target.pool() <= 0` |
| `HUNT` | `ActionKind.HUNT`, undirected (`false`) | `1` | *(none)* | Computes `amount = action.huntAmount()`; acting vampire gains `amount` blood from blood bank (`actingMinion.set(BLOOD, blood + amount)`) |
| `RESCUE` | `ActionKind.RESCUE`, undirected/directed (`false` if rescuing own torpor vampire; `true` if targeting another Methuselah's vampire) | `0` | `TARGET_MINION`: ready/torpor check -> must be a vampire in `Region.TORPOR` | Moves target vampire from `Region.TORPOR` to `Region.READY` (`target.moveTo(Region.READY)`), reconciling its controller *(payment/blood transfer options if specified by rescue variant)* |
| `DIABLERIE` | `ActionKind.DIABLERIE`, directed if targeting another Methuselah's torpor vampire (`false` if own) | `0` | `TARGET_MINION`: vampire in `Region.TORPOR` | Executes diablerie resolution hook (burns target vampire to `ASH_HEAP`, transfers equipment/blood options, initiates Blood Hunt hook on older victim) |

*(Note: Built-in `BLEED` still respects `READY_MINION_ACTION` + `isActivePlayer()` + NRA per [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md); `HUNT` remains `.unlimited()` and conditional `.mandatory(...)` when `BLOOD == 0`.)*

### 7.2 `GameEventHandler.handleResolveAction(Game, ResolveActionEvent)`

Executed deterministically from `GameEventQueue`:
1. Look up `ActionView action = game.getView(event.actionId(), ActionView.class)`. Return idempotently if missing or `action.state() != ActionState.RESOLVING`.
2. Read `ActionOutcome outcome = action.outcome()`.
3. **Action's own effect (`SUCCESSFUL` only)**:
   - If `outcome == ActionOutcome.SUCCESSFUL`, invoke `action.definition().resolveAction(game, action)`.
   - Never invoke `resolveAction` for `ActionOutcome.BLOCKED` or `ActionOutcome.FAILED`.
4. **Attached modifier & reaction resolution effects**:
   - Collect attached `ActionEffectView`s sorted strictly by `Attributes.INDEX`.
   - For each `ActionEffectView effectView`, iterate `effectView.definition().resolutionEffects()` and execute every `ActionResolutionEffect` where `resolutionEffect.timing().matches(outcome)`:
     - `SUCCESSFUL` runs `ON_SUCCESS` and `ALWAYS`
     - `BLOCKED` runs `ON_FAILURE`, `ON_BLOCKED`, and `ALWAYS`
     - `FAILED` runs `ON_FAILURE`, `ON_FAILED_UNBLOCKED`, and `ALWAYS`
5. **Blocked transition**:
   - If `outcome == ActionOutcome.BLOCKED`, invoke the combat transition hook between `action.actingMinion()` and `action.blockingMinion()` (creating a combat session once the Combat subsystem is implemented, and ensuring both combatants remain tracked cleanly).
6. **Card & Entity cleanup**:
   - Move any `SOURCE_CARD` still in `Region.AS_IS_PLAYED` to `Region.ASH_HEAP` and reconcile its controller *(cards already moved to `Region.IN_PLAY` by equipment/ally/retainer/political resolvers stay in `IN_PLAY`)*.
   - Set `action.setState(ActionState.RESOLVED)`.
   - Delete every attached `ActionEffectView` entity and the `Action` entity via `game.removeEntity(...)`.
   - Clear `Attributes.CURRENT_ACTION` on `GameView` and restore `GameWindow.MINION_PHASE_ACTION`.

---

## 8. End-to-End Walkthroughs

### 8.1 Bleed + Conditional Modifier + JSON Save/Load + *Deflection* Redirect

Setup: Alice's vampire `A` bleeds Bob (`Bleed` action). Bob controls no ready Ventrue, whereas Charles (Bob's prey) controls a ready Ventrue.
1. Alice plays `BLEED` with `A` (`TARGET_PLAYER = Bob`). `CANCEL_WINDOW` closes (`READY`), creating `ActionView` (`ACTION_KIND = BLEED`, `DIRECTED = true`, `BLOCKING_ORDER = [Bob]`, `CURRENT_BLOCKING_PLAYER = Bob`, `IMPULSE_PLAYER = Alice`, `stealth = 0`, `bleedAmount = 1`), locking `A`, and popping the `GameActionView`.
2. Alice plays a conditional modifier `M1` (*+2 bleed, plus +1 bleed against a Methuselah controlling a ready Ventrue*). `ActionEffectView` attaches to `ActionView`. Live `action.bleedAmount()` evaluates to `1 + 2 = 3` (since Bob has no ready Ventrue). `M1`'s `CARD_ID` is now recorded on `ActionView` for `A`, so `A` cannot play a second copy of `M1`.
3. **JSON Serialize & Deserialize**: Game state saves and reloads cleanly. `Game.reconcile()` re-links `ActionView`, `ActionEffectView` (sorted by `INDEX`), and re-binds their static `GameActionDefinition`s—`action.bleedAmount()` is still `3`, and `A` still cannot replay `M1`.
4. Alice calls `PassActionImpulse` (`CONSECUTIVE_PASSES = 1`, `IMPULSE_PLAYER = Bob`, `GAME_WINDOW = REACTION_WINDOW`).
5. Bob's unlocked vampire `B1` plays *Deflection* (`TARGET_PLAYER = Charles`). `Deflection`'s `onAttach` calls `action.changeTargetPlayer(Charles)`:
   - `TARGET_PLAYER` becomes `Charles`.
   - `M1` re-evaluates dynamically against `Charles`: Charles controls a ready Ventrue, so `action.bleedAmount()` is now **`1 + 2 + 1 = 4`**!
   - `BLOCKING_ORDER` recomputes to `[Charles]`, `CURRENT_BLOCKING_PLAYER = Charles`, `ACTION_STEP` resets to `SELECT_BLOCKERS`, `IMPULSE_PLAYER = Alice`, `CONSECUTIVE_PASSES = 0`.
6. Alice and Charles both pass impulse (`CONSECUTIVE_PASSES == 2`). `ActionView` transitions to `RESOLVING(SUCCESSFUL)` -> `ResolveActionEvent` runs `BLEED`'s resolver -> Charles burns `4` pool, and `Action` + `ActionEffectView`s clean up.

### 8.2 Stealth/Intercept War, `CeaseBlock`, 2nd Blocker & `DeclareBlocked`

Setup: Alice declares `BLEED` on Bob (`stealth = 0`).
1. Alice passes (`IMPULSE_PLAYER = Bob`). Bob calls `DeclareBlock(minion = B1)`.
2. `ActionView` enters `BLOCK_ATTEMPT` (`BLOCKING_MINION = B1`, `BLOCK_ATTEMPT = 1`, `intercept = 0`, `stealth = 0`, so `intercept >= stealth` -> `IMPULSE_PLAYER = Alice`).
   - `canGainStealth()` is `true` for `A` (`intercept 0 >= stealth 0`).
   - `canGainIntercept()` is `false` for `B1` (`stealth 0` is not `> intercept 0`).
3. Alice plays *Lost in Crowds* at `[obf]` (`+1 stealth` -> `stealth = 1`).
   - Now `stealth (1) > intercept (0)`: `canGainStealth()` becomes `false` for `A`, while `canGainIntercept()` becomes `true` for `B1`. Alice passes impulse to Bob.
4. Bob plays *Enhanced Senses* at `[aus]` (`+1 intercept`, scoped to `BLOCK_ATTEMPT = 1`, `SUBJECT = B1` -> `intercept = 1`). `B1` cannot play a second *Enhanced Senses*, and because `intercept (1) >= stealth (1)`, `canGainIntercept()` is `false` for `B1`. Bob passes impulse to Alice.
5. Suppose Alice has no more stealth: `canDeclareBlocked` is `true` because `blockingMinion != null && intercept (1) >= stealth (1)`. Or if Alice plays `[OBF]` *Mask of a Thousand Faces* / +2 stealth (`stealth = 3 > intercept = 1`) and passes, Bob can either play +intercept or call `CeaseBlock`:
   - `B1` ceases blocking (`ATTEMPTED_BLOCKERS = [B1]`, `ACTION_STEP = SELECT_BLOCKERS`, `IMPULSE_PLAYER = Bob`).
   - Bob calls `DeclareBlock(minion = B2)`: `BLOCK_ATTEMPT` increments to `2`. Because `Enhanced Senses` was scoped to `blockAttempt == 1` (`SUBJECT = B1`), `action.intercept()` starts at `B2`'s base intercept (`0`), while `action.stealth()` remains `3`!

### 8.3 Block-Forbidding Effects (*Seduction* & *Elder Impersonation*)

1. **Before Block (`Seduction`)**: Alice targets Bob's minion `B1` with *Seduction* in `SELECT_BLOCKERS`. While attached, `B1` fails `CardRequirements.canDeclareBlock()` (`isBlockingForbidden(B1) == true`), so Bob cannot declare `B1` as a blocker (`DeclareBlock(..., B1)` throws `EngineInvalidArgumentException`).
2. **During `BLOCK_ATTEMPT` (`Elder Impersonation`)**: `B1` is currently `BLOCKING_MINION` in `BLOCK_ATTEMPT`. Alice plays an effect forbidding `B1` from blocking (`onAttach` / `enforceBlockRestrictions()`). Because `B1` is now forbidden, `B1` immediately ceases blocking (`blockingMinion` cleared, `B1` added to `ATTEMPTED_BLOCKERS`, `ACTION_STEP = SELECT_BLOCKERS`, `IMPULSE_PLAYER = Alice`).

### 8.4 Outcome-Scoped Resolution Effects (`ON_SUCCESS`, `ON_FAILURE`, `ON_BLOCKED`, `ON_FAILED_UNBLOCKED`)

Suppose Alice attaches `ModA` (`ON_SUCCESS`: unlock acting minion; `ON_FAILURE`: acting minion burns 1 blood) and `ModB` (`ON_BLOCKED`: inflict 1 damage to blocker; `ALWAYS`: owner gains 1 pool at end of action):
- **If `SUCCESSFUL`**: `Action`'s own resolver runs -> `ModA.ON_SUCCESS` unlocks actor -> `ModB.ALWAYS` grants +1 pool.
- **If `BLOCKED`**: `Action`'s own resolver is **skipped** -> `ModA.ON_FAILURE` burns 1 blood -> `ModB.ON_BLOCKED` runs -> `ModB.ALWAYS` grants +1 pool -> combat begins.
- **If `FAILED` (unblocked)**: `Action`'s own resolver is **skipped** -> `ModA.ON_FAILURE` burns 1 blood -> `ModB.ALWAYS` grants +1 pool -> `ModB.ON_BLOCKED` is skipped, no combat.

---

## 9. Phased Implementation Plan

Following [AGENTS.md](file:///home/karel/vtes-projects/vtes-engine/AGENTS.md) (`<= 10` files per batch, Fluent Builder + Composition, no `get`/`set` accessor prefixes, full Javadoc, and comprehensive JUnit 5 tests):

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
