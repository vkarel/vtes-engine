---
sessionId: session-261106-215718-1dbl
---

# VTES Rules Engine Design: Game Actions, Effects & Lifecycle

## 1. Overview & Architectural Principles

The VTES rules engine models *Vampire: The Eternal Struggle* rules over **4,212 registered cards** across 17 `StandardCards*` classes assembled by `StandardCards.create()` (sourced from `vtes.json`), built on deterministic event processing and 100% serializable state.

- **Entity-Backed Persistence (`Entity`)**: All durable game state lives in `Entity` objects (`id`, `type`, string attribute map). References to other entities or static definitions (`Card`, `GameActionDefinition`, `ActionDefinition`, `ActionEffectDefinition`) are stored strictly as `UUID` or `String` IDs inside `Entity` attributes.
- **Typed Domain Projections (`View`)**: Views (`GameView`, `PlayerView`, `CardView`, `MinionView`, `UncontrolledView`, `PermanentView`, `ActionView`, `ActionEffectView`, `GameActionView`) wrap entities to expose typed accessors, dirty tracking (`Game.markDirty`), attribute-modifier evaluation, and action management.
- **View Attribute Contract (Mandatory vs. Defaulted vs. Optional)**: Per [AGENTS.md](../AGENTS.md), every `View` property follows a 3-tier contract: (1) mandatory structural invariants without which the entity cannot legally exist (`OWNER`, `CONTROLLER`, `GAME_ACTION_ID` on `GameActionView`, `ACTION_DEFINITION_ID` on `ActionView`, `ACTION_EFFECT_DEFINITION_ID`/`ATTACHED_TO` (`action()`)/`EFFECT_KIND` on `ActionEffectView`, `CARD_ID`/`REGION` on cards/minions) are enforced in `Builder.build()`, accessed via `mandatory*`, and unconditionally bound in `reconcile()` without `optionalDefinition()` fallbacks; (2) counters, boolean flags, and state-machine steps use `optional*(attr, defaultValue)` returning primitive/non-null values; (3) genuinely contextual fields return `Optional<T>` via `optional*(attr)`.
- **Non-Mutating Reconciliation (`reconcile()`)**: Cached transient state on views—such as `GameView.players`, `PlayerView` region lists (`hand`, `library`, `crypt`, `uncontrolled`, `ashHeap`), `View.attachedViews`, `GameActionView.definition`, `ActionView.definition`, `ActionEffectView.definition`, and `View.gameActions` (`GameActionMap`)—is rebuilt by `View.reconcile()` and `Game.reconcile()` after deserialization or entity mutations without mutating serialized `Entity` attributes.

---

## 2. Turn Phases, Game Windows & Master Phase Management

- **Turn Phase Progression (`Phase`)**: Turns progress through `UNLOCK` -> `MASTER` -> `MINION` -> `INFLUENCE` -> `DISCARD`. Advancing past `DISCARD` in `GameView.nextPhase()` pushes `Events.endOfTurn(activePlayerId())`, and `GameView.nextTurn()` shifts `Attributes.ACTIVE_PLAYER` to `active.preyId()` and resets the phase to `Phase.UNLOCK`.
- **Opportunity & Priority Windows (`GameWindow`)**:
  - `UNLOCK_PHASE`, `MASTER_PHASE`, `MINION_PHASE_ACTION`, `ACTION_DECLARATION`, `REACTION_WINDOW`, `COMBAT_ROUND`, `INFLUENCE_PHASE`, `DISCARD_PHASE`, and `CANCEL_WINDOW`.
- **Game Initialization (`GameEventHandler.handleGameInit`)**:
  - Reconciles views, shuffles each player's library and crypt, sets `VICTORY_POINTS = 0`, `POOL = Constants.STARTING_POOL` (`30`), `HAND_SIZE = Constants.HAND_SIZE` (`7`), and `MASTER_ACTIONS = Constants.MASTER_PHASE_ACTIONS` (`1`), draws `Constants.STARTING_UNCONTROLLED_SIZE` (`4`) crypt cards to `Region.UNCONTROLLED`, and pushes `DrawToHandSizeEvent` per player.
  - Note: `GameEventHandler.handleDrawToHandSize` resolves `DrawToHandSizeEvent` step-by-step via usable `DrawActionRole` actions assigned to the player (defaulting to `StandardGameActions.DRAW_CARD`), as specified in [draw-and-discard-design.md](draw-and-discard-design.md).
- **Phase-Transition Refills (`GameView.setPhase(Phase)`)**:
  - Leaving `Phase.MASTER` (`previous == Phase.MASTER && phase != Phase.MASTER`) resets the active player's `Attributes.MASTER_ACTIONS` to `Constants.MASTER_PHASE_ACTIONS` (`1`, never accumulating past `1`).
  - Entering `Phase.INFLUENCE` sets the active player's `Attributes.TRANSFERS` to `Constants.INFLUENCE_TRANSFERS` (`4`).
  - *Future Trigger Migration (`// AGENT:`)*: `GameView.setPhase` carries an explicit `// AGENT: move phase-transition refills to player triggers in the future` note indicating these phase-transition refills will migrate into a general player trigger mechanism once `TriggerFunction` (currently a marker interface) is expanded (see [triggers-design.md](triggers-design.md)).

---

## 3. Game Action Definitions, Arguments & Standard Actions

### 3.1 `GameActionDefinition` & `GameActionType`

`GameActionDefinition` governs only the **play/invocation and argument-gathering lifecycle** prior to commitment: metadata (`id`, `name`, `cardId`), type classification (`GameActionType`: `ACTION`, `MODIFIER`, `REACTION`, `COMBAT`, `MASTER`, `EVENT`, `USE`), required arguments (`List<GameActionArgument>`), structural assignability (`isAssignable(Game, View)`), dynamic usability (`isUsable(Game, View)`), and commitment evaluation (`evaluate(Game, GameActionView)`). Ongoing minion-action mechanics and attached-effect lifecycles live separately in [`ActionDefinition`](../src/main/java/net/vekn/vtes/effects/ActionDefinition.java) and [`ActionEffectDefinition`](../src/main/java/net/vekn/vtes/effects/ActionEffectDefinition.java) (see [action-design.md](action-design.md)).

### 3.2 `GameActionArgument` Contract

Actions declare ordered argument specifications via [`GameActionArgument`](../vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionArgument.java), which owns both evaluating legal options (`evaluate(GameActionView)` persisting a serializable `ArgumentPromptSpec` onto `GameActionView`) and validating client answers (`validate(GameActionView, ArgumentValue)` / `isValid(GameActionView, String)`):

- **Concrete Typed Implementations**:
  - [`NumberRangeArgument`](../vtes-engine/src/main/java/net/vekn/vtes/effects/NumberRangeArgument.java): bounded integers (`[min, max]`, `step`, `unit`) for `INFLUENCE_TO`, `INFLUENCE_FROM`, `Awe`, and `Voter Captivation`.
  - [`EntityChoiceArgument`](../vtes-engine/src/main/java/net/vekn/vtes/effects/EntityChoiceArgument.java): unified player, minion, and in-play permanent/hand card selector (`entityTypes`, optional `regions`, `candidateIds`, selection bounds).
  - [`AllocationArgument`](../vtes-engine/src/main/java/net/vekn/vtes/effects/AllocationArgument.java): point-distribution prompts (`total`, `minTargets`, `minPerTarget`, optional `perTargetMax`) for *Kine Resources Contested*, *Parity Shift*, and *Amici Noctis*.
  - [`OptionChoiceArgument`](../vtes-engine/src/main/java/net/vekn/vtes/effects/OptionChoiceArgument.java): discrete domain options such as `OptionChoiceArgument.clan(...)` backed by `Clan`.

```java
package net.vekn.vtes.effects;

import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;

public interface GameActionArgument {
    String name();

    default void evaluate(GameActionView actionView) {
    }

    default boolean validate(GameActionView actionView, ArgumentValue value) {
        return value != null && validate(actionView, value.toCanonicalString());
    }

    default boolean validate(GameActionView actionView, String value) {
        return isValid(actionView, value);
    }

    default boolean isValid(GameActionView actionView, String value) {
        return isValid(value);
    }

    default boolean validate(String value) {
        return isValid(value);
    }

    default boolean isValid(String value) {
        return true;
    }

    static GameActionArgument of(String name, Consumer<GameActionView> evaluator) { ... }
    static GameActionArgument validator(String name, Predicate<String> validator) { ... }
    static GameActionArgument validator(String name, BiPredicate<GameActionView, String> validator) { ... }
    static GameActionArgument of(String name, Consumer<GameActionView> evaluator, Predicate<String> validator) { ... }
    static GameActionArgument of(String name, Consumer<GameActionView> evaluator,
            BiPredicate<GameActionView, String> validator) { ... }
}
```

### 3.3 `GameActionDefinitionBuilder` & Composed Definitions

`GameActionDefinitionBuilder` provides a fluent API for `.id`, `.cardId`, `.name`, type selectors (`.type`, `.action(ActionDefinition...)`, `.modifier(ActionEffectDefinition...)`, `.reaction(ActionEffectDefinition...)`, `.combat`, `.master`, `.masterOutOfTurn`, `.event`, `.use`), argument builders (`.argument`, `.argumentValidator`, `.arguments`), `.assignable(...)` / `.usable(...)` (repeated calls combine with logical AND), and `.evaluate(...)`. Note that `.window(GameWindow)` is currently a no-op stub.

For `GameActionType.MASTER`, `MODIFIER`, and `REACTION`, `GameActionDefinitionBuilder.build()` automatically prepends baseline usability checks ahead of any custom `.usable(...)` predicate:
- **Normal Master (`.master()`, `outOfTurn = false`)**:
  `CardRequirements.allOf(CardRequirements.inPhase(Phase.MASTER), CardRequirements.isActivePlayer(), CardRequirements.hasMasterAction())`
- **Out-of-Turn Master (`.masterOutOfTurn()`, `outOfTurn = true`)**:
  `CardRequirements.allOf(CardRequirements.not(CardRequirements.isActivePlayer()), CardRequirements.hasPriority(), CardRequirements.hasMasterAction())`
- **Modifier / Reaction**: Baseline active-action, action-window, impulse, acting/blocking role, once-per-action card, and (for `limitedBleed` modifiers) single limited-bleed checks.

### 3.4 `StandardGameActions`

- **Built-in Action IDs**: `DRAW_CARD`, `DISCARD_CARD`, `INFLUENCE_TO`, `INFLUENCE_FROM`, `INFLUENCE_OUT`, `BLEED`, `HUNT`, `RESCUE`, and `DIABLERIE`.
- **Reusable Card Action & Validator Helpers**:
  - `handCardArgumentValidator()`: Reusable action-aware validator requiring a valid UUID of an `EntityType.CARD` controlled by the acting player in `Region.HAND` (used by requirement-free `DISCARD_CARD`).
  - `disciplineMaster(String discipline)`: Used by **21** Discipline Master cards. Configures `.master()`, `.assignable(isPlayer())`, `.usable(inPhase(Phase.MASTER))`, validates `Attributes.TARGET_MINION` is a vampire without the superior level of `discipline`, moves the card to `Region.IN_PLAY`, attaches ongoing discipline effects if not yet present, attaches the card to `targetMinion`, and reconciles the controller.
  - `suddenReversal()`: Configures `.masterOutOfTurn()`, `.assignable(isPlayer())`, `.usable(allOf(inWindow(GameWindow.CANCEL_WINDOW), currentActionType(GameActionType.MASTER), currentActionByOtherPlayer()))`, and on evaluation cancels the parent action (`actionView.cancelParent()`) and moves Sudden Reversal to `Region.ASH_HEAP`.
- **Ongoing Effect Helpers**: `disciplineLevelEffect(String, String)` and `disciplineMasterEffects(String, String)` (+1 discipline level and +1 capacity, excluding the capacity bonus for `Maleficia` and `Striga`).
- **Registry Merge**: `StandardGameActions.create(Cards)` registers all built-in definitions alongside inline `cards.gameActionDefinitions()` across `StandardCards*` (**3,567** card-level `.gameAction(...)` definitions, including **475** `.master()`, **39** `.masterOutOfTurn()`, **21** `disciplineMaster(...)`, and **1** `suddenReversal()`).

---

## 4. Action Creation, Play Guard, Lifecycle & Cancellation

### 4.1 Generalized Play Guard (`GameView.newGameAction(ChooseGameAction)`)

Before any `GameActionView` entity is registered or state is mutated, `GameView.newGameAction(ChooseGameAction)` validates the request fail-fast:
1. Requires non-null `message` via `TraceContext`.
2. Requires a non-empty, registered `actionId` (`EngineNoSuchElementException` if missing or unknown).
3. Resolves `playerView` (`message.playerId()`) and optional `subjectView` (`message.subjectId()`).
4. If `subjectView` is an `EntityType.CARD` in `Region.HAND`, requires `controllerId.equals(subjectView.controllerId())`.
5. Determines `usabilityTarget = (subjectView != null && def.isAssignable(game(), subjectView)) ? subjectView : playerView` and requires `def.isAssignable(game(), usabilityTarget) && def.isUsable(game(), usabilityTarget)` via `TraceContext`, throwing `EngineInvalidArgumentException` otherwise.
6. Links `Attributes.PARENT` if an active `Attributes.GAME_ACTION` is already on the stack, registers the `EntityType.GAME_ACTION` entity in `GameActionState.INITIALIZING`, sets `Attributes.GAME_ACTION` to the new action ID, and calls `actionView.initGameAction()`.

### 4.2 Initialization vs. Deserialization (`initGameAction()` vs. `reconcile()`)

- **Construction (`GameActionView.initGameAction()`)**: Package-private initialization called once during construction (`GameView.newGameAction` or `GameActionView.Builder.build()`). Requires `this.definition == null && state() == GameActionState.INITIALIZING`.
  - Resolves `this.definition = resolveDefinition()` (throws `EngineNoSuchElementException` via `TraceContext` if `gameActionId` is missing or unknown).
  - If `subject()` is an `EntityType.CARD` in `Region.HAND`, moves it immediately to `Region.AS_IS_PLAYED`, deducts `1` from `player.masterActions()` when `actionType() == GameActionType.MASTER && controller() instanceof PlayerView player`, and reconciles the card's controller. Thus cancelled Master cards still consume the master phase action and cannot be replayed from hand.
  - Sets `CURRENT_ARGUMENT_INDEX = 0`, transitions to `GATHERING_ARGUMENTS`, and invokes `advanceStateMachine()`.
- **JSON Deserialization (`GameActionView.reconcile()`)**: Calls `super.reconcile()` and `this.definition = resolveDefinition()`, re-binding the transient definition reference without mutating attributes or double-deducting master actions.

### 4.3 Argument Gathering & State Machine (`GameActionView`)

- Client inputs arrive via `ProvideGameActionArgument` -> `GameMessageHandler.handleGameActionArgument` (resolving explicit `gameActionId` or falling back to `gameView.currentGameAction()`) -> `GameActionArgumentEvent` -> `GameEventHandler.handleGameActionArgument` -> `GameActionView.handleArgument(argumentName, value)`.
- `handleArgument` checks via `TraceContext` (`EngineInvalidArgumentException`) that arguments are non-null, `state() == GATHERING_ARGUMENTS`, an argument is active, and `expectedArg.equals(argumentName)`. It then runs `currentArg.validate(this, value)`: returning `false` leaves state unchanged; returning `true` stores the attribute, increments `CURRENT_ARGUMENT_INDEX`, and calls `advanceStateMachine()`.
- `advanceStateMachine()`: while arguments remain, invokes `evaluateCurrentArgument()`; once all arguments are satisfied:
  - `GameActionType.USE` transitions directly to `GameActionState.READY` and prepends `Events.gameActionFinalize(id())` via `GameEventQueue.pushFirst(...)`.
  - All other action types open a cancel window via `game().view().openCancelWindow(this)`.

### 4.4 Cancel Window, Nested Stack & Finalization

- `GameView.openCancelWindow(action)` saves `PREVIOUS_GAME_WINDOW` on both `GameView` and `action`, switches to `GameWindow.CANCEL_WINDOW`, and assigns `PRIORITY_PLAYER` to the first player in the controller's `PlayerView.cancelOrder()` (`Prey -> Predator -> Grandprey -> Grandpredator`, deduplicated and excluding self). If `cancelOrder()` is empty (e.g., 1-player game or last surviving player) or the controller is non-player, it calls `closeCancelWindow(action)` immediately so the action transitions to `READY` and queues finalization without stalling.
- `PassCancelPriorityEvent` -> `GameEventHandler.handlePassCancelPriority` -> `GameView.passCancelPriority()` advances `PRIORITY_PLAYER` along the cancel order or calls `closeCancelWindow(action)`.
- `GameView.closeCancelWindow(action)` clears `PRIORITY_PLAYER`, restores the saved previous window, sets non-`CANCELLED` actions to `READY`, and prepends `GameActionFinalizeEvent` via `GameEventQueue.pushFirst(...)`.
- Nested actions (such as *Sudden Reversal*) open on top of the active stack with `PARENT` pointing to the interrupted action; calling `actionView.cancelParent()` marks the parent `GameActionState.CANCELLED`.
- `GameEventHandler.handleGameActionFinalize`:
  - `READY`: executes `actionView.definition().evaluate(game, actionView)` and transitions to `RESOLVED`.
  - `CANCELLED`: if `subject()` is an `EntityType.CARD` in `Region.AS_IS_PLAYED`, moves it to `Region.ASH_HEAP` and reconciles its controller.
  - Removes the action via `game.removeGameAction(actionView)` (restoring `PARENT` or clearing `GAME_ACTION` and deleting the action entity/view). When the last action exits the stack (`stackEmpty == true`), pushes deduplicated `DrawToHandSizeEvent`s for players below `handSize()` (prioritizing the action's controller); otherwise, if the restored parent action is `CANCELLED`, immediately calls `game.view().closeCancelWindow(parent)` so the cancelled parent also finalizes and discards its `AS_IS_PLAYED` card.

```mermaid
flowchart TD
    Msg["ChooseGameAction"] --> NewGA["GameView.newGameAction: Play Guard & Stack Registration"]
    NewGA --> Init["GameActionView.initGameAction"]
    Init --> HandCheck{"Subject Card in HAND?"}
    HandCheck -- Yes --> PlayZone["Move to AS_IS_PLAYED; Deduct 1 MASTER_ACTIONS if MASTER"]
    HandCheck -- No --> Gather["State = GATHERING_ARGUMENTS"]
    PlayZone --> Gather
    Gather --> ArgsDone{"All Arguments Gathered?"}
    ArgsDone -- No --> WaitArg["evaluateCurrentArgument -> Await GameActionArgumentEvent"]
    WaitArg --> Gather
    ArgsDone -- Yes --> TypeCheck{"actionType == USE?"}
    TypeCheck -- Yes --> Ready["State = READY -> Push GameActionFinalizeEvent"]
    TypeCheck -- No --> CancelWin["openCancelWindow -> CANCEL_WINDOW"]
    CancelWin --> NestedPlay["Child Action Cancels Parent? (e.g. Sudden Reversal)"]
    NestedPlay --> PassPrio["PassCancelPriority -> closeCancelWindow"]
    PassPrio --> Finalize["handleGameActionFinalize"]
    Ready --> Finalize
    Finalize --> FinalState{"State == READY?"}
    FinalState -- Yes --> Eval["Evaluate Definition -> RESOLVED -> Remove Action"]
    FinalState -- No --> Cancelled["CANCELLED: Move AS_IS_PLAYED Card to ASH_HEAP -> Remove Action"]
    Eval --> ParentCheck{"Restored Parent CANCELLED?"}
    Cancelled --> ParentCheck
    ParentCheck -- Yes --> PassPrio
```

---

## 5. Two-Phase Applicability, Assignment & View Lifecycle

### 5.1 `isAssignable` vs. `isUsable`

- **`isAssignable(Game game, View subject)`**: Evaluates structural eligibility (card/entity type, clan, sect, title, path, capacity thresholds, disciplines, traits). Evaluated during `View` construction, region entry, attachment/detachment, attribute/effect updates, and `reconcile()`.
- **`isUsable(Game game, View subject)`**: Evaluates transient game state (`Phase`, `GameWindow`, `Region`, lock/contest state, active player, priority, master actions, pool/blood/conviction/transfer resources, current stack action). Enforced by `View.usableGameActions()` and fail-fast in `GameView.newGameAction` (see [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md) for player-wide gathering, hand-card selection, and mandatory-action enforcement).

### 5.2 Self Actions vs. Provided Actions (`GameActionProvider` & `GameActionMap`)

- **Self Actions (`gameActionIds()` / `gameActions(Game)`)**: Assigned to the card's own `View` (`providerId = view.id()`). `CardBuilder` supports inline `GameActionDefinition` and `GameActionDefinitionBuilder` (defaulting ID to card ID or `cardId_N` and name to card name), and automatically attaches standard crypt actions (`INFLUENCE_TO`, `INFLUENCE_FROM`, `INFLUENCE_OUT`, `BLEED`) and vampire actions (`HUNT`, `RESCUE`, `DIABLERIE`).
- **Provided Actions (`providedGameActionIds()` / `providedGameActions(Game)`)**: In-play, uncontested cards (`isInPlay() && !isContested()`) grant actions to attached hosts (`attachedTo()`) or—when not `Equipment`/`Retainer` (`requiresAttachment()`)—to all other qualifying in-play uncontested views.
- **`GameActionMap`**: Keyed by `(UUID providerId, String gameActionId)`. `View.onAttributeChanged` refreshes affected action maps automatically on changes to `CARD_ID`, `REGION`, `CONTESTED`, `EFFECT_LEVEL`, `ATTACHED_TO`, and on direct `AttributeEffect` mutations. Calling `removeByProvider(providerId)` during region exit, `contest()`, `detachView()`, or `Game.removeEntity(UUID)` cleanly revokes only actions from that provider.

---

## 6. Ongoing Attribute Effects & Play-Mode Effect Level

- **Evaluated Pipeline (`View.value`, `integerValue`, `enumValue`, `booleanValue`)**: Resolves the base value (`Entity` attribute -> `Card` attribute -> default) into a `Value<T>` carrying its modification explanation trail, then applies direct `attributeEffects` and attached views' `providedAttributeEffects(this)` (skipped if contested or out of play).
- **Modifier Contracts**: `AttributeEffect` (extended by `NumericAttributeEffect` and `EnumAttributeEffect`) supports optional host predicates (`Predicate<View> condition`) and play-mode filtering (`effectLevel` matching the provider view's `Attributes.EFFECT_LEVEL`, e.g., `Attributes.EFFECT_LEVEL_INFERIOR` or `Attributes.EFFECT_LEVEL_SUPERIOR`, via `View.effectLevel()` / `setEffectLevel(String)`).
- **Implemented Examples**:
  - **21 Discipline Master Cards**: Use `disciplineMasterEffects(discipline)` / `CardBuilder.disciplineMasterEffects(...)` for +1 discipline level and +1 capacity (except `Maleficia` and `Striga`, which omit capacity).
  - **Heart of the City (`100904`)**: Registers inferior (`+1 bleedAmount`) and superior (`+2 bleedAmount`) effects gated by `Attributes.EFFECT_LEVEL`.

---

## 7. Diagnostics & Error Handling

`TraceContext` wraps diagnostic tracing (`PREFIX = "[${game}]::[${this}] - ${fullClass}::${method} => "`), template interpolation, `enter`/`leave` logging, validation helpers (`requireNonNull`, `require`), and structured exception construction (`EngineInvalidArgumentException`, `EngineNoSuchElementException`, `EngineSerializationException`).

---

## 8. Current Implementation Status & Pending Components

- **Verified Test Suite**: All JUnit 5 test suites passing (`mvn -o clean test`, `357` tests), including `GameActionArgumentTest`, `GameActionDefinitionTest`, `GameActionViewTest`, `GameWindowTest`, `StandardGameActionsTest`, `ViewAttributeEffectsTest`, `CardRequirementsTest`, `StandardCardsTest`, `GameViewTest`, `GameEventHandlerTest`, `GameEventQueueTest`, `PlayerViewTest`, `ViewTest`, `GameMessageHandlerTest`, `GameActionMapTest`, `EngineSerializationExceptionTest`, `ActionEffectViewTest`, `ActionEffectsTest`, `ActionViewTest`, `ActionEventsTest`, `ActionMessagesTest`, and `ActionEndToEndTest`.
- **Implemented Draw & Discard Orchestration**: `GameEventHandler.handleDrawToHandSize`, `StandardGameActions.DISCARD_CARD`, `DrawActionRole` (`STANDARD` / `REPLACEMENT`), dynamic `PlayerView.handSize()`, and post-action stack-drain refill are implemented per [draw-and-discard-design.md](draw-and-discard-design.md).
- **Implemented Core Wiring, Ousting & Burn Events**: `GameMessageHandler.handleChooseGameAction` dispatches to `GameView.newGameAction(message)`, `GameView.openCancelWindow` closes immediately on empty `cancelOrder()`, `GameTextFormatter` resolves entity links safely via `linkResolver(game)`, `View.burn()` / `View.burn(Region)` recursively queue burn events for attached cards before their host permanent into configurable target regions (`ASH_HEAP` or `REMOVED`) processed atomically by `GameEventHandler.handleBurnPermanent`, and `GameView.oustPlayer` marks the player `OUSTED`, excludes them from `players()`, moves non-permanent cards directly to `Region.REMOVED`, and invokes `burn(Region.REMOVED)` on controlled permanents (and `burn(Region.ASH_HEAP)` on surviving players' cards attached to the ousted player).
- **Implemented Minion Action Subsystem**: `ActionDefinition`, `ActionEffectDefinition`, `ActionView`, `ActionEffectView`, `ChooseGameAction.providerId` / `GameActionView.provider()` hand-card `AS_IS_PLAYED` wiring, `GameEventHandler.handleGameActionFinalize` delegating to `GameActionDefinition.evaluate(...)` (creating `ActionView` via `ActionView.createFrom(...)` or attaching `ActionEffectView` via `ActionEffectView.createFrom(...)` + `onEffectAttached`), dedicated action-control messages/events (`DeclareBlock`, `CeaseBlock`, `DeclineBlocks`, `DeclareBlocked`, `PassActionImpulse`) with strict impulse ping-pong, `CardRequirements` stealth/intercept/block/once-per-action predicates, dynamic `ConditionalActionAttributeEffect` re-evaluation and target redirection (*Deflection* returning to `SELECT_BLOCKERS`), `ActionResolutionTiming`-scoped resolution via `ResolveActionEvent`, and built-in `StandardGameActions` (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`) are implemented per [action-design.md](action-design.md).
- **Pending / Planned Components**:
  - **Concrete Atomic `Effect` Operations**: Only the `Effect` interface extending `GameOperation` exists.
  - **Trigger Framework**: `TriggerFunction` is currently a marker interface; once implemented per [triggers-design.md](triggers-design.md), it will subsume `GameView.setPhase` refills, Step 1 unlock triggers, usage-tracker clearing, and card triggers.
  - **Possible Actions & Mandatory Rules**: Gathering playable actions across `PlayerView`, controlled permanents, and `hand()`, NRA/per-action/combat/once-per-game usage tracking, and Minion/phase-end mandatory guards are designed in [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md).
  - **Cleanup & Remaining Core Gaps**: Refactoring/dead-stub cleanup (`CardBuilder.with*`, `View` composition, `Title`/`Clan`, `ActionView`) and remaining gaps (`StandardGameActions` `isActivePlayer()` + minion evaluators, cost deduction, `StandardDeckValidator` 60–90 library bounds, crypt traits) are tracked in [cleanup-and-refactoring-plan.md](cleanup-and-refactoring-plan.md).
  - **Individual Card Evaluators**: Most library cards already define `assignable`/`usable` requirements; card-specific `evaluate(...)` effects beyond built-in standard actions, the 21 Discipline Masters, and Sudden Reversal remain incremental work.
