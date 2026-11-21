---
sessionId: session-261106-215718-1dbl
---

# Requirements Roadmap

### Overview & Roadmap Alignment
This roadmap captures the systematic progression of rules engine capabilities required to support all 4,149 cards in VTES (`vtes.json`) while maintaining deterministic execution and 100% serializable game state.

### Core Architectural Pillars
1. **Game Windows & Turn Progression (`GameView`)**:
   - `GameView` acts as the primary coordinator for the active player and active `GameWindow` (e.g., Unlock, Master, Minion Action, Reaction, Combat Steps, Influence, Discard).
   - Allows extensible window hierarchies (sub-windows for reaction opportunities, block attempts, and combat rounds).
2. **Contextual Action Invocations (`GameActionView`)**:
   - Active action state instantiated whenever an entity or player invokes an action, plays a card, or triggers an ability.
   - Gathers both explicit arguments (e.g. chosen target, disciple mode) and implied arguments (acting minion, active player, default target).
3. **Multi-Action Providers (`GameActionProvider`)**:
   - Individual cards and permanents can provide one or more action definitions (e.g., basic vs. superior discipline options, tap abilities, discard/burn options).
   - Action providers are assigned to their appropriate `View`s (`PlayerView` for Master cards, `MinionView` for Minion actions/disciplines, `PermanentView` for Location/Equipment triggers, `CardView` for in-hand modifiers).
4. **Ordered Card Effects & Incremental Interaction Evaluation (`CardEffect`)**:
   - Every active action maintains an ordered sequence of `CardEffect`s.
   - As new effects (e.g. action modifiers, reaction cards) are added to the action chain, the engine executes an evaluation pass across all accumulated effects to calculate cumulative totals (stealth vs. intercept, bleed modifiers, damage amounts, costs) before atomic resolution.
5. **Atomic State Mutations (`Effect`)**:
   - Fundamental operations (`ModifyPoolEffect`, `ModifyBloodEffect`, `ChangeLockStateEffect`, `MoveCardEffect`, `DrawCardEffect`, `DamageEffect`) apply directly to `Game` entities, triggering dirty tracking and ensuring continuous serializability.

### Requirement Milestone Phases
- **Phase 1: Action Definition, Action Providers & Effect Architecture** *(Current Focus)*
  - Establish `GameWindow`, `GameActionProvider`, `GameActionDefinition`, `GameActionView`, and ordered `CardEffect` evaluation pipeline.
  - Implement basic built-in game actions (Bleed, Hunt, Equip, Leave Torpor, Unlock).
- **Phase 2: Card Header & Resource Requirements**
  - Implement cost deductions (Blood, Pool, Conviction) and burn option triggers.
  - Implement single, multi-discipline choice (`multidisc`), and combo discipline (`combo`) checks.
  - Implement clan and path play validation against acting minions.
- **Phase 3: Actor Identity & Trait Validation**
  - Evaluate Sect requirements (Anarch, Sabbat, Camarilla, Laibon, Independent, and negative/inverted sects).
  - Evaluate Title requirements (Prince, Justicar, Archbishop, Cardinal, Baron, Titled vs. Non-titled).
  - Evaluate Capacity thresholds (e.g. capacity >= 8, capacity <= 4, relative capacity).
  - Evaluate traits & archetypes (Black Hand, Seraph, Infernal, Red List, Non-Sterile).
- **Phase 4: Minion State, Target & Timing Windows**
  - Validate minion state predicates (Ready, Locked, In Torpor, Being Burned).
  - Validate attachment and targeting constraints (controller match, card type target, clan/capacity filters).
  - Enforce phase timing, combat range (close/long), and situational trigger windows.

# Requirements

### Overview & Goals
Refactor action argument handling so that `GameActionDefinition` exposes arguments as a list of `GameActionArgument` instances rather than plain strings. Each `GameActionArgument` declares its name and an `evaluate(GameActionView)` method. When `GameActionView` steps through its arguments during action initialization and resolution, it invokes `evaluate(GameActionView)` on the current argument and awaits the corresponding value event or message.

### Scope
- **In Scope**:
  - `GameActionArgument` interface with `String name()` and `default void evaluate(GameActionView actionView)`.
  - Update `GameActionDefinition.arguments()` to return `List<GameActionArgument>`.
  - Update `GameActionDefinitionBuilder` to accept `GameActionArgument` instances (with convenience helpers for string names and functional evaluators).
  - Update `GameActionView` argument state machine: when entering or advancing through `GATHERING_ARGUMENTS`, invoke `evaluate(this)` on the current `GameActionArgument` and await the value input.
  - Refactor `BasicGameActions` (Bleed, Equip, Unlock) to use `GameActionArgument`.
  - Unit tests verifying `evaluate(GameActionView)` invocation, argument sequencing, and state transitions.
- **Out of Scope**:
  - Complex UI prompt generation outside of event queue emission.
  - Complex card play requirement validation (disciplines/clans).

### User Stories
- As an action author, I want to attach evaluation logic directly to a `GameActionArgument`, so that argument-specific constraints, candidate calculations, or implied lookups can be evaluated when the argument becomes active.
- As a game action state machine, I want to call `argument.evaluate(actionView)` and wait for the value event, ensuring a standardized, predictable flow across all action arguments.

### Functional Requirements
1. **GameActionArgument Interface**: Must declare `String name()` and `void evaluate(GameActionView actionView)`.
2. **Definition Arguments**: `GameActionDefinition.arguments()` returns `List<GameActionArgument>`.
3. **Sequential Evaluation**: When `GameActionView` sets a definition or completes an argument, it automatically calls `evaluate(this)` on the next active argument.
4. **Value Consumption**: Calling `handleArgument(argumentName, value)` or receiving `ProvideGameActionArgument` validates against the current active argument, applies the value, pushes `GameActionArgumentEvent`, and triggers evaluation of the next argument or transitions to `READY`.

# Technical Design

### Current Implementation
- `net.vekn.vtes.effects.GameActionDefinition`: Currently returns `List<String> arguments()`.
- `net.vekn.vtes.effects.GameActionDefinitionBuilder`: Collects argument names as `List<String>`.
- `net.vekn.vtes.views.GameActionView`: Iterates over string indices in `currentArgument()`, without invoking argument evaluation callbacks.
- `net.vekn.vtes.effects.BasicGameActions`: Declares argument names using string keys (e.g. `Attributes.TARGET_PLAYER`, `"equipCard"`).

### Key Decisions
- **Interface Contract**: Define `GameActionArgument` with `String name()` and `default void evaluate(GameActionView actionView) {}`.
- **Static Factory Helpers**: Provide `GameActionArgument.of(String name)` and `GameActionArgument.of(String name, Consumer<GameActionView> evaluator)` to keep basic actions concise while allowing custom evaluation behavior when needed.
- **State Machine Integration**: `GameActionView` triggers `evaluate(this)` on the active argument upon transitioning to `GATHERING_ARGUMENTS` (in `setDefinition`) and after each successful `handleArgument(...)` step until all arguments are resolved.

### Proposed Changes
- Create `net.vekn.vtes.effects.GameActionArgument` interface.
- Update `GameActionDefinition` to change `default List<GameActionArgument> arguments()`.
- Update `GameActionDefinitionBuilder` with methods for `GameActionArgument`, including overloaded string helpers that delegate to `GameActionArgument.of(...)`.
- Update `GameActionView`:
  - `currentArgument()` returns `Optional<GameActionArgument>`.
  - `currentArgumentName()` returns `Optional<String>`.
  - Add `evaluateCurrentArgument()` called upon initial definition assignment and after advancing argument index.
- Update `BasicGameActions` definitions to use `GameActionArgument`.
- Update all affected unit tests to verify `evaluate(GameActionView)` lifecycle.

### Data Models / Contracts
```java
package net.vekn.vtes.effects;

import java.util.function.Consumer;
import net.vekn.vtes.views.GameActionView;

public interface GameActionArgument {
    String name();

    default void evaluate(GameActionView actionView) {
    }

    static GameActionArgument of(String name) {
        return of(name, actionView -> {});
    }

    static GameActionArgument of(String name, Consumer<GameActionView> evaluator) {
        return new GameActionArgument() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public void evaluate(GameActionView actionView) {
                if (evaluator != null) {
                    evaluator.accept(actionView);
                }
            }
        };
    }
}
```

### File Structure
- `src/main/java/net/vekn/vtes/effects/`
  - `GameActionArgument.java` (new interface)
  - `GameActionDefinition.java` (updated to `List<GameActionArgument>`)
  - `GameActionDefinitionBuilder.java` (updated argument builder methods)
  - `BasicGameActions.java` (updated to use `GameActionArgument`)
- `src/main/java/net/vekn/vtes/views/`
  - `GameActionView.java` (updated to evaluate arguments sequentially)
- `src/test/java/net/vekn/vtes/effects/`
  - `GameActionDefinitionTest.java` (updated test cases)
  - `GameActionStateMachineTest.java` (updated and expanded for `evaluate(...)`)
  - `BasicGameActionsTest.java` (updated for `GameActionArgument`)

### Architecture Diagram
```mermaid
graph LR
    Def[GameActionDefinition] -->|List of| Arg[GameActionArgument]
    GAV[GameActionView] -->|Calls on active arg| Eval[arg.evaluate actionView]
    Eval -->|Awaits| Event[ProvideGameActionArgument / Event]
    Event -->|handleArgument| GAV
    GAV -->|Next Arg / Ready| State[GameActionState.READY]
```

### Risks
- **Infinite Evaluation Loops**: If `evaluate(GameActionView)` recursively triggers state machine progression synchronously instead of waiting for external/event input.
  - *Mitigation*: Ensure `evaluate(...)` is purely preparatory or emits prompt events; state advancement only occurs when `handleArgument(...)` receives the value.

# Testing

### Validation Approach
Verify argument definition, builder construction, `evaluate(GameActionView)` invocation order, value assignment, event emission, and transition to `READY` state using JUnit 5 tests.

### Key Scenarios
- **Argument Evaluation Trigger**:
  - `setDefinition` with arguments triggers `evaluate(this)` on argument index 0.
  - Subsequent `handleArgument` calls trigger `evaluate(this)` on argument index 1, 2, etc.
- **Action State Transitions**:
  - Action with 0 arguments transitions immediately to `READY`.
  - Action with N arguments transitions to `GATHERING_ARGUMENTS`, invokes `evaluate(...)` on each, and reaches `READY` after N valid arguments.
- **Argument Name Matching & Rejection**:
  - Supplying an argument name that does not match `currentArgument().name()` throws `IllegalArgumentException`.
- **Basic Game Actions**:
  - Bleed, Hunt, Equip, Leave Torpor, and Unlock correctly define and resolve their arguments.

### Test Changes
- Update `GameActionDefinitionTest.java`.
- Update and add evaluation verification tests in `GameActionStateMachineTest.java`.
- Update `BasicGameActionsTest.java`.
- Ensure all 114+ tests pass cleanly (`mvn clean test`).

# Delivery Steps

### * Step 1: GameActionArgument Contract and GameActionDefinition Update
Introduce the `GameActionArgument` interface and update action definition and builder contracts.

- Create `net.vekn.vtes.effects.GameActionArgument` with `String name()` and `void evaluate(GameActionView actionView)`.
- Provide static factory methods `GameActionArgument.of(String)` and `GameActionArgument.of(String, Consumer<GameActionView>)`.
- Update `GameActionDefinition.arguments()` to return `List<GameActionArgument>`.
- Update `GameActionDefinitionBuilder` to support `GameActionArgument` instances and fluent argument builders.
- Update `BasicGameActions` to build definitions with `GameActionArgument`.

###   Step 2: GameActionView Argument Evaluation Lifecycle and State Machine
Update `GameActionView` to evaluate active arguments sequentially and await argument value events.

- Update `GameActionView` to track active `GameActionArgument` and call `evaluate(this)` when gathering arguments begins or advances.
- Validate incoming argument names against `currentArgument().name()`.
- Emit `GameActionArgumentEvent` upon argument resolution and transition to `READY` once all arguments are satisfied.
- Update and expand test suites (`GameActionDefinitionTest`, `GameActionStateMachineTest`, `BasicGameActionsTest`, `ProvideGameActionArgumentTest`) to verify end-to-end argument evaluation and execution.

---

# Game Action Assignment, Usability, and View Lifecycle

### Two-Phase Applicability Model (`isAssignable` vs `isUsable`)
`GameActionDefinition` splits `isApplicable(Game, View)` into two orthogonal checks so that views can track potential abilities independently from transient turn-window/state availability:

1. **`isAssignable(Game game, View subject)`**:
   - Evaluates whether `subject` is structurally eligible to hold this action (now or eventually).
   - Evaluated during `View` construction, region entry, attachment/detachment, attribute/effect mutations, and `reconcile()`.
   - Checks static/semi-static characteristics: card/entity type (`isCrypt()`, `isVampire()`, `isImbued()`, `PLAYER`), clan, sect, title, capacity thresholds, discipline presence, and faction traits.
2. **`isUsable(Game game, View subject)`**:
   - Evaluates whether an already-assigned action on `subject` can legally be initiated in the current game state.
   - Evaluated dynamically when querying `View.usableGameActions()` or validating action execution.
   - Checks transient game state: current `Phase` / `GameWindow`, subject `Region` (`UNCONTROLLED`, `READY`, `TORPOR`), locked/contested flags, and resource costs (transfers, pool, blood, conviction).

### Self Actions vs. Provided Actions (`GameActionProvider` & `GameActionMap`)
- **Self Actions (`gameActionIds()` / `gameActions(Game)`)**:
  - Assigned to the card's own `View` (`providerId = view.id()`).
  - Crypt cards (`isCrypt()`) automatically register `INFLUENCE_TO`, `INFLUENCE_FROM`, `INFLUENCE_OUT`, and `BLEED`.
  - Vampire cards (`isVampire()`) additionally register `HUNT`, `RESCUE`, and `DIABLERIE`.
- **Provided Actions (`providedGameActionIds()` / `providedGameActions(Game)`)**:
  - Cards in play (`isInPlay() && !isContested()`) can assign actions to target permanents satisfying `isAssignable`:
    - **Attached cards** assign to their host permanent (`attachedTo()`), if the host is in play and not contested.
    - **Unattached in-play cards** assign to all other in-play, uncontested permanents satisfying `isAssignable`.
- **`GameActionMap`**:
  - Each `View` manages its assigned actions in a `GameActionMap` keyed by `(UUID providerId, String gameActionId)`.
  - Keying by `providerId` ensures deterministic cleanup (`removeByProvider(providerId)`): burning (`ASH_HEAP`), removing (`REMOVED` / `Game.removeEntity`), contesting (`contest()`), or detaching (`detachView`) a provider immediately revokes only the actions it provided without disturbing other providers or making `reconcile()` order-dependent.

### Control Flow & Lifecycle Synchronization
- **Initialization**: `View` constructor resolves self-actions from `optionalCard()` and assigns those passing `isAssignable`. `Game` constructor refreshes in-play provided actions once all views are registered (without invoking `GameActionView.reconcile()` prematurely).
- **Entering Play / Attachment / Reconcile**: Moving into an in-play region, calling `attachView`, modifying attributes/attribute effects, or calling `reconcile()` pushes provided actions to qualifying targets and pulls provided actions from attached and global in-play providers.
- **Leaving Play / Detachment / Removal**: Moving to a non-play region, calling `contest()`, calling `detachView`, or calling `Game.removeEntity(UUID)` revokes all actions keyed by the leaving provider's UUID across affected views.
