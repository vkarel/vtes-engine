# VTES Rules Engine Design: Triggers Subsystem

## 1. Overview & Design Goals

This document specifies the design of the **Triggers Subsystem** for the VTES rules engine, replacing temporary phase-transition workarounds (`// AGENT:` refills in `GameView.setPhase`) and enabling card-driven reactive triggers in play while maintaining 100% JSON serializability and deterministic execution.

### Core Requirements
- **Unique Identifier & Subject on Every Trigger**: Every active trigger instance has a unique `UUID id` (computed deterministically via `UUID.nameUUIDFromBytes` over `(sourceId, subjectId, definitionId)` so identifiers are unique and remain identical across save/load + `reconcile()`) and a `UUID subjectId` identifying the entity the trigger belongs to or monitors.
- **Transient State Rebuilt in `reconcile()`**: Active triggers are transient in-memory `Trigger` objects managed by `GameView` (composed via `TriggerMap`), never serialized directly on `Game` entities and never mutating serialized `Entity` attributes during `View.reconcile()` or `Game.reconcile()`.
- **Asynchronous Execution via `GameEventQueue`**: Both trigger firing points (`TriggerEvent`) and individual matched trigger executions (`ExecuteTriggerEvent`) execute asynchronously through `GameEventQueue`, using `pushFirst(...)` to preserve strict intra-phase ordering.
- **`PlayerView` Responsibility**: Each `PlayerView` registers its own built-in player phase triggers (such as resetting `MASTER_ACTIONS` at the end of `Phase.MASTER` and granting `TRANSFERS` at the start of `Phase.INFLUENCE`).
- **Begin & End of Phase Triggers**: Every turn `Phase` (`UNLOCK`, `MASTER`, `MINION`, `INFLUENCE`, `DISCARD`) emits `PHASE_BEGIN` and `PHASE_END` trigger points with `subject = activePlayerId`.
- **Card-in-Play Trigger Lifecycle**: Cards entering an uncontested in-play region (`READY`, `TORPOR`, `IN_PLAY`) register their declared triggers on `GameView`; burning (`ASH_HEAP`), removing (`REMOVED` / `Game.removeEntity`), contesting (`contest()` / `CONTESTED`), or detaching (for host-scoped triggers) immediately removes them.

---

## 2. Core Contracts & Packages

### 2.1 `net.vekn.vtes.triggers`

- **`TriggerType` (enum)**:
  - Phase hooks: `PHASE_BEGIN`, `PHASE_END`.
  - Extensible engine hooks (future phases): `TURN_BEGIN`, `TURN_END`, `CARD_ENTER_PLAY`, `CARD_LEAVE_PLAY`, `ACTION_DECLARED`, `ACTION_RESOLVED`, `COMBAT_BEGIN`, `COMBAT_END`, `PLAYER_OUSTED`.
- **`TriggerSubjectScope` (enum)**: Determines how `subjectId` is resolved when a card in play registers a trigger:
  - `SELF`: the source card entity itself (`cardView.id()`).
  - `CONTROLLER`: the controlling `PlayerView` (`cardView.controllerId()`).
  - `ATTACHED_HOST`: the permanent/minion the card is attached to (`cardView.attachedToId()`).
  - `ATTACHED_HOST_CONTROLLER`: the controller of `attachedTo()` (`attachedTo().map(View::controllerId)`).
- **`TriggerContext` (immutable record)**: Carries the firing point payload:

```java
package net.vekn.vtes.triggers;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.enums.Phase;

public record TriggerContext(
        TriggerType type,
        Phase phase,
        UUID subjectId,
        Map<String, String> metadata) {

    public TriggerContext {
        Objects.requireNonNull(type, "TriggerType is null");
        metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
    }

    public static TriggerContext phaseBegin(Phase phase, UUID activePlayerId) {
        Objects.requireNonNull(phase, "Phase is null");
        return new TriggerContext(TriggerType.PHASE_BEGIN, phase, activePlayerId, Map.of());
    }

    public static TriggerContext phaseEnd(Phase phase, UUID activePlayerId) {
        Objects.requireNonNull(phase, "Phase is null");
        return new TriggerContext(TriggerType.PHASE_END, phase, activePlayerId, Map.of());
    }

    public static TriggerContext of(TriggerType type, UUID subjectId) {
        return new TriggerContext(type, null, subjectId, Map.of());
    }
}
```

- **`TriggerFunction` (expanded functional interface)**: Replaces the current empty marker interface in `net.vekn.vtes.triggers.TriggerFunction`:

```java
package net.vekn.vtes.triggers;

import net.vekn.vtes.Game;

@FunctionalInterface
public interface TriggerFunction {
    void execute(Game game, Trigger trigger, TriggerContext context);
}
```

- **`TriggerDefinition` & `TriggerDefinitionBuilder`**: Immutable static behavior registered in `Environment`:

```java
package net.vekn.vtes.triggers;

import java.util.Optional;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Phase;

public interface TriggerDefinition {
    String id();

    default String name() {
        return id();
    }

    TriggerType type();

    default Optional<Phase> phase() {
        return Optional.empty();
    }

    /**
     * When true, fires only if {@code context.subjectId()} equals {@code trigger.subjectId()}.
     * Set to false for table-wide cards (e.g., Smiling Jack) that watch every Methuselah's phase.
     */
    default boolean matchSubject() {
        return true;
    }

    default TriggerSubjectScope subjectScope() {
        return TriggerSubjectScope.CONTROLLER;
    }

    default boolean optional() {
        return false;
    }

    /**
     * Optional effect level gate (e.g. "inferior" or "superior") matched against the source view's
     * Attributes.EFFECT_LEVEL when the card enters play.
     */
    default Optional<String> effectLevel() {
        return Optional.empty();
    }

    default BiPredicate<Game, Trigger> condition() {
        return (game, trigger) -> true;
    }

    TriggerFunction effect();
}
```

- **`Trigger` (immutable record)**: Represents an active transient trigger instance managed by `GameView`:

```java
package net.vekn.vtes.triggers;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

public record Trigger(
        UUID id,
        UUID sourceId,
        UUID subjectId,
        UUID controllerId,
        TriggerDefinition definition) {

    public Trigger {
        Objects.requireNonNull(id, "Trigger ID is null");
        Objects.requireNonNull(sourceId, "Source ID is null");
        Objects.requireNonNull(subjectId, "Subject ID is null");
        Objects.requireNonNull(definition, "TriggerDefinition is null");
    }

    public static UUID deterministicId(UUID sourceId, UUID subjectId, String definitionId) {
        String key = sourceId + ":" + subjectId + ":" + definitionId;
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }

    public static Trigger create(UUID sourceId, UUID subjectId, UUID controllerId, TriggerDefinition definition) {
        UUID id = deterministicId(sourceId, subjectId, definition.id());
        return new Trigger(id, sourceId, subjectId, controllerId, definition);
    }

    public Optional<View> source(Game game) {
        return game.views().filter(v -> sourceId.equals(v.id())).findFirst();
    }

    public Optional<View> subject(Game game) {
        return game.views().filter(v -> subjectId.equals(v.id())).findFirst();
    }

    public Optional<View> controller(Game game) {
        return controllerId == null
                ? Optional.empty()
                : game.views().filter(v -> controllerId.equals(v.id())).findFirst();
    }
}
```

- **`TriggerDefinitions` / `TriggerDefinitionsRepository` & `StandardTriggers`**: Parallels `GameActionDefinitions` and `StandardGameActions.create(Cards)`, exposed on `Environment.triggerDefinitions()` and automatically aggregating inline `cards.triggerDefinitions()`.

### 2.2 `net.vekn.vtes.model`

- **`TriggerProvider`** (implemented by `Card`, paralleling `GameActionProvider`):
  - `List<String> triggerIds()`
  - `default List<TriggerDefinition> definedTriggers()`
  - `default Stream<TriggerDefinition> triggers(Game game)` (resolving from `game.triggerDefinitions()` with fallback to `definedTriggers()`)
- **`TriggerMap`** (final container paralleling `GameActionMap`): Stores active `Trigger` instances indexed deterministically (insertion-ordered `LinkedHashMap<UUID, Trigger>`) with helper operations:
  - `add(Trigger)`, `remove(UUID id)`, `removeBySource(UUID sourceId)`, `removeBySubject(UUID subjectId)`
  - `byId(UUID id)` -> `Optional<Trigger>`, `bySource(UUID sourceId)`, `bySubject(UUID subjectId)`
  - `values()`, `clear()`, `size()`, `isEmpty()`

---

## 3. `GameView` as Trigger Manager

`GameView` composes `private final TriggerMap triggers = TriggerMap.create();` and exposes the trigger management API (adhering to project naming conventions without `get` prefixes):

- **Queries**:
  - `List<Trigger> triggers()`
  - `Optional<Trigger> trigger(UUID triggerId)`
  - `List<Trigger> triggersBySource(UUID sourceId)`
  - `List<Trigger> triggersBySubject(UUID subjectId)`
  - `List<Trigger> matchingTriggers(TriggerContext context)`:
    1. Filters `triggers.values()` by:
       - `def.type() == context.type()`
       - `def.phase().map(p -> p == context.phase()).orElse(true)`
       - `!def.matchSubject() || trigger.subjectId().equals(context.subjectId())`
       - `def.condition().test(game(), trigger)`
    2. Sorts deterministically in VTES simultaneous-trigger order: `ACTIVE_PLAYER` first, then following `prey -> grandprey -> ...` turn order (preserving `TriggerMap` registration order among triggers with the same controller, and placing triggers without a player controller last).
- **Mutations**:
  - `Trigger registerTrigger(Trigger trigger)`
  - `Trigger registerTrigger(String definitionId, UUID sourceId, UUID subjectId, UUID controllerId)`
  - `boolean removeTrigger(UUID triggerId)`
  - `void removeTriggersBySource(UUID sourceId)`
  - `void removeTriggersBySubject(UUID subjectId)`
- **Dispatch**:
  - `void fireTriggers(TriggerContext context)` — enqueues `Events.trigger(context)` onto `game().queue()`.

---

## 4. Responsibility Split & Reconciliation (`reconcile()`)

### 4.1 `PlayerView` Registers Player Phase Triggers

`PlayerView` overrides `registerTriggers()`:
1. Clears any stale entries with `sourceId = id()` via `game().view().removeTriggersBySource(id())`.
2. If the player is active in the game (not ousted—tracked so ousted players do not re-register on `reconcile()`), registers built-in player phase triggers with `sourceId = id()`, `subjectId = id()`, `controllerId = id()`:
   - `StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK` (Step 1 of `Phase.UNLOCK`: automatically unlocks all controlled cards in play that can unlock normally; see [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md))
   - `StandardTriggers.MASTER_PHASE_END_REFILL`
   - `StandardTriggers.INFLUENCE_PHASE_BEGIN_TRANSFERS`
   - Phase/turn/combat usage tracker cleanup (`PHASE_USED_ACTIONS` on `PHASE_END`, `TURN_USED_ACTIONS` on turn change, and future `COMBAT_ROUND_USED_ACTIONS` / `COMBAT_USED_ACTIONS` on combat boundaries; `ACTION_USED_ACTIONS` clears when a root action exits the stack and `GAME_USED_ACTIONS` never clears)
   - *(Future built-in hooks)* `DISCARD_PHASE_END_CLEANUP`, etc.
3. Because `registerTriggers()` runs cleanly during both construction/initialization and `reconcile()`, any newly added or deserialized `PlayerView` automatically owns its phase triggers without needing `GameInitEvent` to create them.

### 4.2 `View.registerTriggers()` (Cards & Permanents)

`View` implements base `public void registerTriggers()`:
1. Removes existing triggers owned by this view via `game().view().removeTriggersBySource(id())` (when `game != null` and `EntityType.GAME` view exists).
2. If `optionalCard().isPresent() && isInPlay() && !isContested()`:
   - Resolves `Card` trigger definitions via `card.triggers(game())`.
   - Checks `def.effectLevel()` compatibility against `effectLevel()` (matching `AttributeEffect.matchesEffectLevel(this)` behavior).
   - Resolves `subjectId` using `def.subjectScope()`:
     - `SELF`: `id()`
     - `CONTROLLER`: `optionalId(Attributes.CONTROLLER).orElse(id())`
     - `ATTACHED_HOST`: `attachedToId()` only if the host view is present, in play, and uncontested (skips registration if detached/invalid)
     - `ATTACHED_HOST_CONTROLLER`: host's `controllerId()` under the same host validity check
   - Registers each `Trigger.create(id(), subjectId, controllerId, def)` with `GameView`.

### 4.3 Order-Independent Initialization & `reconcile()`

Because `Game.views` is backed by a `HashMap`, `Game.reconcile()` must not depend on `GameView` reconciling *after* or *before* `PlayerView` and `CardView`:
- **`Game` constructor**: Calls `populateViews(entities)` -> `initializeProvidedGameActions()` -> `initializeTriggers()` (`views.values().forEach(View::registerTriggers)`). `GameView` exists in `views` before any view runs `registerTriggers()`.
- **`Game.registerEntity(Entity)`**: Calls `view.registerTriggers()` after putting the new view into `views` (covers dynamically registered `PlayerView`s or cards added directly in play).
- **`GameView.reconcile()`**: Calls `super.reconcile()`, refreshes `this.players`, clears `triggers` (`triggers.clear()`), and calls `game().views().forEach(View::registerTriggers)` so the transient registry is cleanly rebuilt in full.
- **`PlayerView.reconcile()` / `View.reconcile()`**: Calls `registerTriggers()`, which safely replaces only entries keyed by `sourceId = id()`.
- Serialized `Entity` attributes are never mutated by `reconcile()`.

> [!NOTE]
> **Future Delayed / Out-of-Play Triggers:** Triggers that must survive after their originating card moves to `Region.ASH_HEAP` (e.g., *"at the end of this turn..."*) are out of scope for purely transient card-in-play triggers. When needed, those can be backed by a serialized `Entity` attribute or delayed-effect entity and rebuilt into `GameView.triggers` during `reconcile()`.

---

## 5. Asynchronous Firing & `GameEventQueue` Ordering

### 5.1 Event Types & Queue Precedence

Two new events in `net.vekn.vtes.events` (with factory helpers on `Events`) drive asynchronous execution:
- **`TriggerEvent(TriggerContext context)`**: Queued by `GameView.fireTriggers(context)`. Handled by `GameEventHandler.handleTrigger`.
- **`ExecuteTriggerEvent(UUID triggerId, TriggerContext context)`**: Queued per matching trigger when `TriggerEvent` is processed. Handled by `GameEventHandler.handleExecuteTrigger`.

**Queue Priority (`GameEventQueue.pushFirst(GameEvent)`)**:
Add `pushFirst(GameEvent event)` (`queue.addFirst(event)`) to `GameEventQueue`:
- Transitioning phases (`setPhase`) pushes `[TriggerEvent(PHASE_END), TriggerEvent(PHASE_BEGIN)]` to the queue.
- When `GameEventHandler.handleTrigger` polls `TriggerEvent(PHASE_END)`, it finds all matching triggers sorted in VTES turn order `[T1, T2, ..., Tn]` and calls `queue().pushFirst(...)` in **reverse** order (`Tn ... T1`).
- Queue state becomes: `[ExecuteTriggerEvent(T1), ExecuteTriggerEvent(T2), ..., TriggerEvent(PHASE_BEGIN), ...]`.
- This guarantees:
  1. Every `PHASE_END` trigger executes completely **before** `TriggerEvent(PHASE_BEGIN)` is polled.
  2. If `T1` moves a card into play with a `PHASE_BEGIN` trigger, `TriggerEvent(PHASE_BEGIN)` sees that newly registered trigger when it polls.
  3. If `T1` burns, removes, or contests the source of `T2`, `GameEventHandler.handleExecuteTrigger` re-fetches `game.view().trigger(T2.id)` and skips execution if `T2` was removed or its `condition` now evaluates to `false`.

```mermaid
flowchart TD
    PhaseCall["GameView.setPhase or nextTurn"] --> PushEnd["Queue TriggerEvent PHASE_END"]
    PushEnd --> UpdateState["Update PHASE and or ACTIVE_PLAYER"]
    UpdateState --> PushBegin["Queue TriggerEvent PHASE_BEGIN"]
    PushBegin --> Poll["Game.handleEvent polls TriggerEvent"]
    Poll --> Match["GameView.matchingTriggers sorts in VTES turn order"]
    Match --> PushExec["Push ExecuteTriggerEvent T1..Tn to front of queue"]
    PushExec --> ExecPoll["Poll ExecuteTriggerEvent"]
    ExecPoll --> Revalidate{"Trigger still active and condition holds?"}
    Revalidate -- Yes --> RunFn["trigger.definition.effect.execute"]
    Revalidate -- No --> Skip["Skip removed or invalidated trigger"]
    RunFn --> NextEvt["Proceed to next ExecuteTriggerEvent or TriggerEvent PHASE_BEGIN"]
    Skip --> NextEvt
```

---

## 6. Begin & End of Phase Transitions (Subject = Player)

### 6.1 `GameView.setPhase(Phase nextPhase)`

1. Capture `Phase previous = phase()`.
2. If `previous != nextPhase` and `ACTIVE_PLAYER` is set, call `fireTriggers(TriggerContext.phaseEnd(previous, activePlayerId))`.
3. Update `set(Attributes.PHASE, nextPhase)`.
4. If `ACTIVE_PLAYER` is set, call `fireTriggers(TriggerContext.phaseBegin(nextPhase, activePlayerId))`.
5. Remove the hardcoded `// AGENT:` `MASTER_ACTIONS` reset and `TRANSFERS` initialization from `setPhase`—those now execute asynchronously through `PlayerView`'s registered `StandardTriggers.MASTER_PHASE_END_REFILL` and `StandardTriggers.INFLUENCE_PHASE_BEGIN_TRANSFERS`.

### 6.2 Fixing `GameView.nextTurn()` Ordering

Previously `nextTurn()` updated `ACTIVE_PLAYER` to `active.preyId()` *before* calling `setPhase(Phase.UNLOCK)`. With end-of-phase triggers, that order would emit `PHASE_END` with the incoming player as subject instead of the outgoing player.

Updated `nextTurn()` flow:
1. Capture `PlayerView outgoing = activePlayer()` and `Phase outgoingPhase = phase()`.
2. Call `fireTriggers(TriggerContext.phaseEnd(outgoingPhase, outgoing.id()))` while `outgoing` is still the active player.
3. Update `set(Attributes.ACTIVE_PLAYER, outgoing.preyId())` and `set(Attributes.PHASE, Phase.UNLOCK)`.
4. Call `fireTriggers(TriggerContext.phaseBegin(Phase.UNLOCK, outgoing.preyId()))`.

### 6.3 End of `Phase.DISCARD`

`GameView.nextPhase()` on `Phase.DISCARD` pushes `Events.endOfTurn(activePlayerId())`, whose handler calls `game.view().nextTurn()`. That produces exactly `PHASE_END(DISCARD, outgoingPlayerId)` followed by `PHASE_BEGIN(UNLOCK, preyPlayerId)`.

> [!IMPORTANT]
> Because `TriggerEvent` evaluates asynchronously after `setPhase` / `nextTurn` returns, `TriggerContext` carries `phase` explicitly (definitions match `context.phase()`, not live `game.view().phase()`), and callers/tests verifying phase refills drain `game.queue()` after phase changes (a convenience `Game.handleAllEvents()` helper is recommended).

---

## 7. Card-in-Play Lifecycle Matrix

| Lifecycle Event | Where Hooked | Trigger Action |
| :--- | :--- | :--- |
| Card enters play uncontested (`READY`, `TORPOR`, `IN_PLAY`) | `View.onAttributeChanged` (`REGION` / `CARD_ID`), `Game.registerEntity` | `view.registerTriggers()` creates and registers triggers with `sourceId = view.id()` |
| Card moves within play (`READY <-> TORPOR`) | `View.onAttributeChanged` (`REGION`) | `registerTriggers()` idempotently preserves/refreshes source triggers; `condition` checks live region |
| Card leaves play (`ASH_HEAP`, `REMOVED`, `HAND`, `LIBRARY`, `CRYPT`, `UNCONTROLLED`, `AS_IS_PLAYED`) | `View.onAttributeChanged` (`REGION`) -> `view.registerTriggers()` | Removes all triggers with `sourceId = view.id()` |
| Card becomes contested (`View.contest()`, `Game.checkContest()`, `CONTESTED = true`) | `View.onAttributeChanged` (`CONTESTED` / `REGION`) | `isContested()` is true, so `registerTriggers()` removes all triggers with `sourceId = view.id()` |
| Card is uncontested (`moveTo(READY \| IN_PLAY)`) | `View.moveTo` clears `CONTESTED` -> `View.onAttributeChanged` | `registerTriggers()` re-registers triggers cleanly |
| Card attaches to or detaches from a host | `View.attachView`, `View.detachView`, `View.onAttributeChanged` (`ATTACHED_TO`) | Child view calls `registerTriggers()`, binding `ATTACHED_HOST` triggers on attach and revoking on detach |
| Card play mode changes (`Attributes.EFFECT_LEVEL`) | `View.onAttributeChanged` (`EFFECT_LEVEL`) | Child view calls `registerTriggers()` so level-gated triggers match the active mode |
| Entity deleted (`Game.removeEntity(UUID)`) | `Game.removeEntity` | Calls `gameView.removeTriggersBySource(entityId)` and `gameView.removeTriggersBySubject(entityId)` |
| Player ousted (`GameView.oustPlayer(PlayerView)`) | `GameView.oustPlayer` | Marks player `OUSTED` and removes all triggers by `source == player.id()` and `subject == player.id()` *(prerequisite: `oustPlayer` cleanup in [cleanup-and-refactoring-plan.md](cleanup-and-refactoring-plan.md))* |

---

## 8. Built-in & Card Trigger Examples

### 8.1 Built-in Player Phase Triggers (`StandardTriggers`)

```java
public static final String UNLOCK_PHASE_BEGIN_UNLOCK = "standard_unlock_phase_begin_unlock";
public static final String MASTER_PHASE_END_REFILL = "standard_master_phase_end_refill";
public static final String INFLUENCE_PHASE_BEGIN_TRANSFERS = "standard_influence_phase_begin_transfers";

public static TriggerDefinition unlockPhaseBeginUnlock() {
    return TriggerDefinitionBuilder.create(UNLOCK_PHASE_BEGIN_UNLOCK)
            .name("Unlock Controlled Cards")
            .onPhaseBegin(Phase.UNLOCK)
            .effect((game, trigger, context) -> trigger.subject(game)
                    .map(v -> v.as(PlayerView.class))
                    .ifPresent(player -> player.controlledPermanents().stream()
                            .filter(v -> v.isInPlay() && v.optionalBoolean(Attributes.LOCKED, false))
                            .forEach(v -> v.set(Attributes.LOCKED, false))))
            .build();
}

public static TriggerDefinition masterPhaseEndRefill() {
    return TriggerDefinitionBuilder.create(MASTER_PHASE_END_REFILL)
            .name("Refill Master Phase Action")
            .onPhaseEnd(Phase.MASTER)
            .effect((game, trigger, context) -> trigger.subject(game)
                    .map(v -> v.as(PlayerView.class))
                    .ifPresent(player -> player.set(Attributes.MASTER_ACTIONS, Constants.MASTER_PHASE_ACTIONS)))
            .build();
}

public static TriggerDefinition influencePhaseBeginTransfers() {
    return TriggerDefinitionBuilder.create(INFLUENCE_PHASE_BEGIN_TRANSFERS)
            .name("Gain Influence Phase Transfers")
            .onPhaseBegin(Phase.INFLUENCE)
            .effect((game, trigger, context) -> trigger.subject(game)
                    .map(v -> v.as(PlayerView.class))
                    .ifPresent(player -> player.set(Attributes.TRANSFERS, Constants.INFLUENCE_TRANSFERS)))
            .build();
}
```

### 8.2 Card Trigger Patterns (`CardBuilder.trigger(...)`)

```java
// 1. Controller Unlock trigger (e.g., Hunting Ground): controller gains 1 blood on a controlled vampire
TriggerDefinitionBuilder.create()
        .onPhaseBegin(Phase.UNLOCK)
        .subjectScope(TriggerSubjectScope.CONTROLLER)
        .optional(true)
        .effect((game, trigger, context) -> { /* queue or apply +1 blood selection */ });

// 2. Attached Host Unlock trigger (e.g., Fame): burns 1 pool from controller when attached vampire is in torpor
TriggerDefinitionBuilder.create()
        .onPhaseBegin(Phase.UNLOCK)
        .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
        .condition((game, trigger) -> trigger.source(game)
                .flatMap(View::attachedTo)
                .map(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .orElse(false))
        .effect((game, trigger, context) -> trigger.subject(game)
                .map(v -> v.as(PlayerView.class))
                .ifPresent(p -> p.set(Attributes.POOL, p.pool() - 1)));

// 3. Table-wide Unlock trigger (e.g., Smiling Jack, The Anarch): watches every Methuselah's Unlock phase
TriggerDefinitionBuilder.create()
        .onPhaseBegin(Phase.UNLOCK)
        .matchSubject(false)
        .effect((game, trigger, context) -> { /* evaluate counters & pool burn for context.subjectId() */ });
```

---

## 9. Phased Implementation Plan

Following `AGENTS.md` (keeping each change batch at **≤ 10 files**, full Javadoc, and unit tests for all methods):

1. **Batch 1 — Core Contracts & Registry (≤ 10 files)**
   - `TriggerType`, `TriggerSubjectScope`, `TriggerContext`, `TriggerFunction`, `TriggerDefinition`, `TriggerDefinitionBuilder`, `Trigger`, `TriggerMap`, `TriggerDefinitions` / `TriggerDefinitionsRepository`, `StandardTriggers`, and core unit tests (split cleanly if tests push total count above 10 files).
2. **Batch 2 — Event Queue, `GameView` Manager & `PlayerView` Phase Triggers (≤ 10 files)**
   - `GameEventQueue.pushFirst`, `TriggerEvent`, `ExecuteTriggerEvent`, `Events`, `GameEventHandler`, `Environment`, `GameView` trigger manager + `setPhase` / `nextTurn()` updates (removing `// AGENT:` refills), `PlayerView.registerTriggers`, `Game` init / `reconcile` / `removeEntity` hooks, plus unit tests (including JSON serialization + `reconcile()` rebuild verification and queue draining updates in existing phase-refill tests).
3. **Batch 3 — Card-in-Play Lifecycle Integration & Docs (≤ 10 files)**
   - `TriggerProvider`, `Card`, `CardImpl`, `CardBuilder`, `Cards`, `CardsRepository`, `View.registerTriggers` & lifecycle hooks (`onAttributeChanged`, `attachView`, `detachView`), unit tests covering enter-play / move-in-play / burn / remove / contest / uncontest / attach / detach / oust, and updating [game-action-and-effect-design.md](game-action-and-effect-design.md) & [requirements_roadmap.md](requirements_roadmap.md).
