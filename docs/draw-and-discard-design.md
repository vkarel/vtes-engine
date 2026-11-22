# VTES Rules Engine Design: Draw to Hand Size & Discard Card Actions

## 1. Overview & Confirmed Design Principles

This document specifies the design for **`drawToHandsize` (`DrawToHandSizeEvent`)** and **`StandardGameActions.DISCARD_CARD`** across the VTES rules engine, providing baseline hand-refill and card-discard behavior today while structuring draw resolution so card effects can override or augment drawing via composable `GameAction`s.

### Core Confirmed Principles

- **No `DRAW_WINDOW`**: `drawToHandsize` does **not** introduce a separate `GameWindow`. It operates purely through `GameEventQueue`, `GameEventHandler`, `GameView.newGameAction(...)`, and `GameActionDefinition`s assigned to the drawing `PlayerView`.
- **Direct `newGameAction` Execution**: [GameEventHandler.handleDrawToHandSize](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java#L47-L49) initiates draw `GameAction`s directly via [GameView.newGameAction](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L198-L257) without pausing or waiting for an external `ChooseGameAction` message.
- **Post-Action Refill When the Action Stack Drains**: Whenever the last active `GameActionView` on the stack finishes finalizing (`game.removeGameAction(actionView)` returns `true` in [GameEventHandler.handleGameActionFinalize](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java#L73-L93)), the handler pushes `Events.drawToHandsize(...)` into `game.queue()` (via `pushFirst`, deduplicated) for any player whose `hand().size() < handSize()`—prioritizing the finalized action's controller and also covering any other player in the stack below hand size (e.g., an out-of-turn player who played *Sudden Reversal* inside a nested cancel window).
- **Composable / Replaceable Draw Actions**: Baseline drawing executes one card at a time via `StandardGameActions.DRAW_CARD`, while card effects in play can introduce alternative or replacement draw actions via `DrawActionRole` (e.g., *Visit from the Capuchin* `102126` burning a counter instead of replacing a card, or *Infernal Pursuit* `100980` drawing an additional card and discarding down to hand size).
- **Requirement-Free `DISCARD_CARD`**: `StandardGameActions.DISCARD_CARD` imposes **no usability requirements** (no phase, active-player, or turn-state restriction). It validates only its `Attributes.TARGET_CARD` argument (a card controlled by the acting player in `Region.HAND`), moves the card to `Region.ASH_HEAP`, and immediately pushes `Events.drawToHandsize(player.id())` into `game.queue()`.

---

## 2. Core Contracts & API Changes

### 2.1 `DrawActionRole` (`net.vekn.vtes.enums`)

Introduces a role classification so `GameEventHandler.handleDrawToHandSize` can distinguish standard draw actions from card-provided replacement draw actions without hardcoding card IDs:

```java
package net.vekn.vtes.enums;

/**
 * Classifies how a {@link net.vekn.vtes.effects.GameActionDefinition} participates
 * in automatic draw-to-hand-size resolution.
 */
public enum DrawActionRole {
    /**
     * Not a draw-to-hand-size action (default for normal game actions).
     */
    NONE,

    /**
     * Baseline single-card library draw ({@code StandardGameActions.DRAW_CARD}).
     */
    STANDARD,

    /**
     * Replacement effect that overrides {@link #STANDARD} when usable
     * (e.g., Visit from the Capuchin counter burn or Infernal Pursuit replacement).
     */
    REPLACEMENT
}
```

### 2.2 `GameActionDefinition` & `GameActionDefinitionBuilder` Extensions

- On [GameActionDefinition.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionDefinition.java):
  - `default DrawActionRole drawRole() { return DrawActionRole.NONE; }`
- On [GameActionDefinitionBuilder.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java):
  - `.drawRole(DrawActionRole role)` — explicitly configures the draw role (non-null).
  - `.standardDraw()` — shorthand for `.drawRole(DrawActionRole.STANDARD)`.
  - `.replacementDraw()` — shorthand for `.drawRole(DrawActionRole.REPLACEMENT)`.

### 2.3 `GameEventQueue.pushFirst(GameEvent)`

Add `pushFirst(GameEvent event)` (`queue.addFirst(event)`) to [GameEventQueue.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventQueue.java), matching the priority insertion helper also planned in [triggers-design.md](triggers-design.md):

- **Used by [GameActionView.advanceStateMachine()](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameActionView.java#L304-L318) and [GameView.closeCancelWindow](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L381-L395)** when pushing `Events.gameActionFinalize(action.id())`. This guarantees that finalization of an active action resolves **before** any already-queued downstream events (such as Player 2's initial `DrawToHandSizeEvent` queued by [GameEventHandler.handleGameInit](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java#L122-L135), or `EndOfTurnEvent`).
- **Used by `handleGameActionFinalize` and `DISCARD_CARD`** when enqueuing `Events.drawToHandsize(...)`, ensuring each player's multi-card refill completes sequentially before subsequent queued events execute.

### 2.4 `Attributes` & `CardRequirements`

- On [Attributes.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/Attributes.java):
  - Add `String TARGET_CARD = "targetCard";` (consistent with `TARGET_PLAYER` and `TARGET_MINION`).
- On [CardRequirements.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/CardRequirements.java):
  - Add `hasCardsInLibrary()`: returns `true` when `subject != null && subject.type() == EntityType.PLAYER && !subject.as(PlayerView.class).library().isEmpty()`.

### 2.5 `View` & `PlayerView` Updates

1. **Intrinsic Actions Hook on [View.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L732-L740)**:
   - Add `protected List<String> intrinsicGameActionIds() { return List.of(); }`.
   - Update `assignSelfGameActions()` to resolve each ID from `intrinsicGameActionIds()` via `game.gameActionDefinitions().byId(...)` (skipping cleanly if not registered, e.g., minimal unit-test environments without standard actions) and register those assignable to `this` into `gameActions` under `providerId = entityId`.
   - Override `intrinsicGameActionIds()` in [PlayerView.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/PlayerView.java) to return `List.of(StandardGameActions.DRAW_CARD, StandardGameActions.DISCARD_CARD)`.
2. **Allow `PlayerView` to Receive `providedGameActions` ([View.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L742-L798))**:
   - Add `protected boolean canReceiveProvidedGameActions()` returning `(isInPlay() && !isContested()) || type() == EntityType.PLAYER`.
   - Replace `target.isInPlay() && !target.isContested()` checks in `assignProvidedGameActions()` and `receiveProvidedGameActions()` with `canReceiveProvidedGameActions()` (also addressing Gap #7 in [cleanup-and-refactoring-plan.md](cleanup-and-refactoring-plan.md#L75)) so in-play cards such as *Visit from the Capuchin* (`102126`) or combat effects such as *Infernal Pursuit* (`100980`) can attach replacement/alternative draw actions directly onto a `PlayerView`.
3. **Evaluated Hand Size (`PlayerView.handSize()`)**:
   - Update [PlayerView.handSize()](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/PlayerView.java#L171-L173) from `optionalInteger(Attributes.HAND_SIZE, 0)` to `integerValue(Attributes.HAND_SIZE, 0).value()`, matching [CardView.capacity()](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/CardView.java#L62-L64), so `+X hand size` `AttributeEffect`s (*Visit from the Capuchin* `102126`, *Elder Library* `100620`) take effect automatically when computing target hand size.
4. **Card Discard Helper (`PlayerView.discardCard`)**:
   - Add `public CardView discardCard(UUID cardId)` and `public CardView discardCard(CardView card)` on `PlayerView`:
     - Validate non-null input via `TraceContext`.
     - Require `card.controllerId().equals(id())` and `card.region() == Region.HAND` (throwing `EngineInvalidArgumentException` via `TraceContext` otherwise).
     - Compute `int nextAshHeapIndex = ashHeap().size()`, set `card.set(Attributes.INDEX, nextAshHeapIndex)`, and call `card.moveTo(Region.ASH_HEAP)`.
     - Re-index remaining cards in `Region.HAND` contiguously (`0..n-1`) so subsequent [PlayerView.drawCard()](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/PlayerView.java#L324-L335) calls (which use `hand().size()` as the new index) never collide on `Attributes.INDEX`.
     - Call `reconcile()` and return the discarded `CardView`.

---

## 3. `StandardGameActions`: `DRAW_CARD` & `DISCARD_CARD`

### 3.1 `DRAW_CARD` ([StandardGameActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L121-L132))

- **Constant**: `StandardGameActions.DRAW_CARD = "standard_draw_card"`
- **Configuration**:
  - `type`: `GameActionType.USE` (`.use()`)
  - `drawRole`: `DrawActionRole.STANDARD` (`.standardDraw()`)
  - `assignable`: `isPlayer()`
  - `usable`: `allOf(isPlayer(), hasCardsInLibrary())`
  - `evaluate`: `player.drawCard()`
- **Design rationale for checking `hasCardsInLibrary()` (rather than `belowHandSize()`)**:
  - Requiring `hasCardsInLibrary()` ensures `handleDrawToHandSize` stops cleanly when a player's library is empty without looping endlessly.
  - Omitting a `belowHandSize()` guard from `DRAW_CARD` itself allows future effects that explicitly say *"draw an additional card"* (such as *Infernal Pursuit* `100980`) or *"draw 4 more cards"* (such as *Visit from the Capuchin* `102126`) as well as direct card-draw tests to invoke `DRAW_CARD` even if hand size has already been met, while `handleDrawToHandSize` enforces the `hand().size() < handSize()` ceiling for automatic refills.

### 3.2 `DISCARD_CARD` (`StandardGameActions.DISCARD_CARD = "standard_discard_card"`)

- **Configuration**:
  - `type`: `GameActionType.USE` (`.use()`, skips `CANCEL_WINDOW`)
  - `drawRole`: `DrawActionRole.NONE` (default)
  - `assignable`: `isPlayer()`
  - `usable`: **no usability requirements** (defaults to `true`, per confirmed rule that discard card itself carries no phase/state restriction; Discard-phase turn orchestration or usage limits can be layered externally if desired)
  - `argument`: `argumentValidator(Attributes.TARGET_CARD, handCardArgumentValidator())`
  - `evaluate`:
    ```java
    PlayerView player = actionView.controller().as(PlayerView.class);
    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
    player.discardCard(cardId);
    GameEventHandler.enqueueDrawToHandSize(game, player.id());
    ```
- **Reusable `handCardArgumentValidator()`**:
  - Validates that `valueStr` is non-blank, parses as a valid `UUID`, resolves to an existing `EntityType.CARD` view whose `region() == Region.HAND` and `controllerId().equals(actionView.controllerId())`.
  - Also reusable by future card evaluators that discard a card from hand (e.g., *Infernal Pursuit* `100980` discarding down to hand size).
- **Registration**: Added to the standard definitions list in `StandardGameActions.create(Cards)`.

---

## 4. Event Flow (`handleDrawToHandSize` & `handleGameActionFinalize`)

### 4.1 `GameEventHandler.handleDrawToHandSize(Game, DrawToHandSizeEvent)`

1. Resolve `PlayerView player = game.view().player(event.playerId())`.
2. If `player.hand().size() >= player.handSize()`, return immediately (no-op).
3. Inspect usable draw actions assigned to `player` via `player.gameActions().stream().filter(def -> def.drawRole() != DrawActionRole.NONE && def.isUsable(game, player))`:
   - Collect matching actions with `drawRole == DrawActionRole.REPLACEMENT`.
   - If non-empty, use those `REPLACEMENT` definitions (suppressing `STANDARD`).
   - Otherwise, collect matching actions with `drawRole == DrawActionRole.STANDARD` (normally `[DRAW_CARD]`).
4. If no candidate draw action is usable (e.g., empty library and no usable replacement effect), return immediately without queueing anything (prevents infinite loops).
5. Select the next candidate `GameActionDefinition drawDef = candidates.getFirst()` and initiate it directly via `GameView.newGameAction`:
   ```java
   game.view().newGameAction(ChooseGameAction.builder()
           .gameId(game.id())
           .playerId(player.id())
           .actionId(drawDef.id())
           .build());
   ```
   - When `drawDef` is a 0-argument `USE` action (such as `DRAW_CARD`), [GameActionView.initGameAction()](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameActionView.java#L121-L142) immediately transitions it to `READY` and `pushFirst`es `GameActionFinalizeEvent`.
   - When `drawDef` requires arguments (future card-provided draw/discard flows), the action cleanly remains on the stack in `GameActionState.GATHERING_ARGUMENTS` (100% serializable) until arguments complete and finalize it.

### 4.2 `GameEventHandler.handleGameActionFinalize(Game, GameActionFinalizeEvent)`

```mermaid
flowchart TD
    Finalize["Poll GameActionFinalizeEvent"] --> Capture["Capture actionView.controllerId before removal"]
    Capture --> CheckState{"actionView.state()?"}
    CheckState -- READY --> Eval["definition.evaluate(game, actionView) -> RESOLVED"]
    CheckState -- CANCELLED --> ReturnPlay["If AS_IS_PLAYED card -> move to ASH_HEAP"]
    Eval --> Remove["stackEmpty = game.removeGameAction(actionView)"]
    ReturnPlay --> Remove
    Remove --> StackEmpty{"stackEmpty == true?"}
    StackEmpty -- No --> CancelledParent{"Restored parent is CANCELLED?"}
    CancelledParent -- Yes --> CloseCancel["game.view().closeCancelWindow(parent)"]
    CancelledParent -- No --> Done["Continue nested action stack"]
    StackEmpty -- Yes --> CheckHands["Find non-ousted players with hand.size() < handSize()"]
    CheckHands --> DedupePush["Push DrawToHandSizeEvent via pushFirst (action controller first, deduplicated)"]
    DedupePush --> NextDraw["Poll DrawToHandSizeEvent"]
    NextDraw --> BelowCap{"hand.size() < handSize()?"}
    BelowCap -- No --> Stop["No-op (refill complete)"]
    BelowCap -- Yes --> SelectRole["Gather usable REPLACEMENT actions; else STANDARD"]
    SelectRole --> HasCandidate{"Usable draw action exists?"}
    HasCandidate -- No --> Stop
    HasCandidate -- Yes --> NewGA["game.view().newGameAction(...) executes step -> GameActionFinalizeEvent"]
    NewGA --> Finalize
```

Key invariants of `handleGameActionFinalize`:
- **When `stackEmpty == false`** (e.g., *Sudden Reversal* just resolved atop an interrupted Master card): no `DrawToHandSizeEvent` is queued yet—the parent action still needs to finalize (or auto-close if `CANCELLED`). Once the root action is removed and `stackEmpty == true`, **both** players who played cards during that stack (such as Alice's cancelled Master and Bob's *Sudden Reversal*) are checked and refilled in order (`actionControllerId` first, followed by any other player below `handSize()`).
- **Queue deduplication**: Before calling `game.queue().pushFirst(Events.drawToHandsize(playerId))`, check whether `game.queue().stream()` already contains an identical `DrawToHandSizeEvent(playerId)` to avoid duplicate trailing events.
- **No self-recursion inside `DRAW_CARD` itself**: `DRAW_CARD` does not enqueue `DrawToHandSizeEvent` directly inside its own evaluator; instead, `handleGameActionFinalize` uniformly schedules `DrawToHandSizeEvent` whenever the last action resolves. Note that `DISCARD_CARD` *does* explicitly call `enqueueDrawToHandSize` in its evaluator—and because the queue deduplicates matching `DrawToHandSizeEvent(player.id())` entries when `handleGameActionFinalize` runs immediately after, `player` receives exactly one pending `DrawToHandSizeEvent` at the head of the queue.

---

## 5. Concrete Walkthroughs

1. **Opening Deal (`GameInitEvent`)**:
   - `handleGameInit` shuffles decks, sets `HAND_SIZE = 7`, draws 4 crypt cards, and pushes `[DrawToHandSizeEvent(P1), DrawToHandSizeEvent(P2)]`.
   - `P1`'s `DrawToHandSizeEvent` polls -> `0 < 7` -> `newGameAction(DRAW_CARD)` -> `initGameAction()` pushes `GameActionFinalizeEvent` via `pushFirst` (ahead of `DrawToHandSizeEvent(P2)`).
   - `Finalize` draws card #1 for `P1`, empties stack, pushes `DrawToHandSizeEvent(P1)` via `pushFirst`.
   - Repeats for cards #2–#7. On the 8th `DrawToHandSizeEvent(P1)`, `hand().size() == 7 == handSize()`, so `handleDrawToHandSize` returns cleanly and `DrawToHandSizeEvent(P2)` polls next.
   - If `P1` only had 3 library cards, the 4th `DrawToHandSizeEvent(P1)` sees `DRAW_CARD.isUsable(...) == false` (`hasCardsInLibrary()` fails) and terminates cleanly without an infinite loop.
2. **Manual Card Discard (`DISCARD_CARD`)**:
   - Player chooses `StandardGameActions.DISCARD_CARD` (no phase restriction) and provides `Attributes.TARGET_CARD = handCard.id()`.
   - Validator verifies `handCard` is in the player's `Region.HAND`.
   - `evaluate` moves `handCard` to `Region.ASH_HEAP` (re-indexing remaining hand cards `0..n-1`) and pushes `Events.drawToHandsize(player.id())` via `pushFirst`.
   - Finalization completes, `DrawToHandSizeEvent(player.id())` polls immediately, and `DRAW_CARD` restores the player's hand back up to `handSize()`.
3. **Replacement & Multi-Action Draw Effects (*Visit from the Capuchin* `102126` & *Infernal Pursuit* `100980`)**:
   - ***Visit from the Capuchin* (`102126`)**: Enters play with 4 counters, attaches a `+X HAND_SIZE` `AttributeEffect` (`handSize()` dynamically reflects `7 + X`), and provides a `DrawActionRole.REPLACEMENT` action on `PlayerView` ("burn 1 counter instead of drawing"). When the player plays a card and the stack drains, `handleGameActionFinalize` queues `DrawToHandSizeEvent`, which selects the `REPLACEMENT` action instead of `DRAW_CARD`: burning the counter drops `handSize()` by 1 so the following `DrawToHandSizeEvent` sees `hand().size() == handSize()` and finishes. Once the 4th counter burns (and Capuchin leaves play), normal `DRAW_CARD` replacement resumes automatically.
   - ***Infernal Pursuit* (`100980` `[CEL]`)**: Grants an active `REPLACEMENT` draw action to `PlayerView` for the remainder of combat that draws an additional card (using `player.drawCard()` twice or chaining draw + `DISCARD_CARD` argument) and discards down to hand size. While that replacement action is gathering its discard choice on the stack, no extra `DrawToHandSizeEvent` fires; once resolved, `handleGameActionFinalize` enqueues `DrawToHandSizeEvent`, sees `hand().size() == handSize()`, and exits cleanly.
4. **Nested Cancel Stack (*Auspex* + *Sudden Reversal*)**:
   - `P1` plays Master *Auspex* (`HAND -> AS_IS_PLAYED`); `P2` cancels it with nested *Sudden Reversal* (`HAND -> AS_IS_PLAYED`, `PARENT = action1`).
   - When *Sudden Reversal* finalizes, `stackEmpty` is `false` (cancelled `action1` remains), so *Sudden Reversal* auto-closes `action1`'s cancel window instead of drawing prematurely.
   - When cancelled `action1` finalizes (`AS_IS_PLAYED -> ASH_HEAP`), `stackEmpty` is `true`: `handleGameActionFinalize` queues `DrawToHandSizeEvent` for `P1` and `P2` (`P1` first, then `P2`—though note *Sudden Reversal*'s own card text *"do not replace until..."* will govern its specific timing when implemented later).

---

## 6. Known Test Impacts & Pitfalls

1. **[GameEventHandlerTest.shouldThrowOnUnimplementedHandleDrawToHandSize](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/events/GameEventHandlerTest.java#L50-L57)**:
   - Currently asserts `UnsupportedOperationException` on `handleDrawToHandSize`. Must be replaced with positive behavioral unit tests covering single-player refill, multi-player sequential `GameInitEvent` refill, empty/short library termination, and replacement-role precedence.
2. **[GameActionViewTest.shouldHandleGameActionFinalizeEventWhenReady](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/views/GameActionViewTest.java#L624-L669)**:
   - Uses `createTestGame` (which runs `gameInit()`, leaving `player1` with `handSize = 7` and `hand = 0`), manually polls the queue empty (`L653-655`), then asserts `customGame.queue().size() == 0` at `L663` after `GameActionFinalizeEvent` resolves the last action. Once `handleGameActionFinalize` pushes `DrawToHandSizeEvent` when `stackEmpty && hand.size() < handSize()`, `L663` must expect the queued `DrawToHandSizeEvent` (or set `HAND_SIZE = 0` for non-draw isolation).
3. **[StandardGameActionsTest.shouldHandleDrawCardWhenLibraryIsEmpty](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/effects/StandardGameActionsTest.java#L121-L147)**:
   - Currently initiates `DRAW_CARD` when `player.library()` is empty. Adding `hasCardsInLibrary()` to `DRAW_CARD.usable(...)` causes `GameView.newGameAction` to fail fast with `EngineInvalidArgumentException`; update this test to assert both `isUsable == false` and the fail-fast rejection, while testing empty-library termination on `DrawToHandSizeEvent` in `GameEventHandlerTest`.
4. **Priority of `GameActionFinalizeEvent` (`pushFirst`)**:
   - In multi-step flows (such as [StandardGameActionsTest.shouldEnforceMasterPhaseActionsAcrossNormalPlayRefillAndOutOfTurnCancel](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/effects/StandardGameActionsTest.java#L1755-L1870)), pushing `GameActionFinalizeEvent` with `pushFirst` guarantees finalization stays ahead of any queued `DrawToHandSizeEvent` or phase transition events.

---

## 7. Phased Implementation Plan

Following [AGENTS.md](file:///home/karel/vtes-projects/vtes-engine/AGENTS.md) (`<= 10` files per batch, Fluent Builder + Composition, no `get`/`set` accessor prefixes, full Javadoc, and unit tests for every new/modified method):

1. **Batch 1 — Core Enum, Queue Priority, Requirements & Player View Helpers (10 files)**
   - Create `DrawActionRole.java` (`net.vekn.vtes.enums`).
   - Update `Attributes.java` (`TARGET_CARD`), `GameEventQueue.java` (`pushFirst`), `GameActionDefinition.java` (`drawRole()`), `GameActionDefinitionBuilder.java` (`.drawRole`, `.standardDraw`, `.replacementDraw`), `CardRequirements.java` (`hasCardsInLibrary`), `View.java` (`intrinsicGameActionIds`, `canReceiveProvidedGameActions`), and `PlayerView.java` (`intrinsicGameActionIds`, `handSize()` via modifier pipeline, `discardCard`).
   - Update tests in [GameEventQueueTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/events/GameEventQueueTest.java) and [PlayerViewTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/views/PlayerViewTest.java).
2. **Batch 2 — `DRAW_CARD`, `DISCARD_CARD`, Draw Refill & Finalize Orchestration (8 files)**
   - Update `GameActionView.java` (`pushFirst` for finalize), `GameView.java` (`pushFirst` for finalize on `closeCancelWindow`), `StandardGameActions.java` (`DRAW_CARD` with `standardDraw()` + `hasCardsInLibrary()`, `DISCARD_CARD` requirement-free + `handCardArgumentValidator()`, register in `create(Cards)`), and `GameEventHandler.java` (`handleDrawToHandSize`, `enqueueDrawToHandSize`, and stack-drain refill in `handleGameActionFinalize`).
   - Update and expand tests in [GameEventHandlerTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/events/GameEventHandlerTest.java), [StandardGameActionsTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/effects/StandardGameActionsTest.java), [GameActionViewTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/views/GameActionViewTest.java), and [ViewTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/views/ViewTest.java).

---

## 8. Implementation Status

- **Completed (Batch 1, Batch 2 & Batch 3):**
  - Core draw-role and queue contracts (`DrawActionRole`, `Attributes.TARGET_CARD`, `GameEventQueue.pushFirst`, `GameActionDefinition.drawRole()`, `GameActionDefinitionBuilder` fluent draw-role helpers, `CardRequirements.hasCardsInLibrary`).
  - `View` intrinsic and provided action assignment for `PlayerView` (`intrinsicGameActionIds`, `canReceiveProvidedGameActions`), dynamic `PlayerView.handSize()`, and `PlayerView.discardCard(...)`.
  - Priority finalization (`pushFirst` in `GameActionView.advanceStateMachine()` and `GameView.closeCancelWindow`), `StandardGameActions.DRAW_CARD` (`STANDARD` role + non-empty library check), requirement-free `StandardGameActions.DISCARD_CARD` (`handCardArgumentValidator()`, moves card to `ASH_HEAP`, immediately queues `DrawToHandSizeEvent`), and `GameEventHandler` draw/finalize orchestration.
  - Card-specific effects (*Visit from the Capuchin* `102126`, *Infernal Pursuit* `100980`, etc.) remain incremental card-definition work building cleanly atop `DrawActionRole.REPLACEMENT`, dynamic `handSize()`, and `handCardArgumentValidator()`.
