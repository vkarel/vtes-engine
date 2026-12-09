# VTES Rules Engine Design: Draw to Hand Size & Discard Card Actions

## 1. Overview & Confirmed Design Principles

This document specifies the design for **`drawToHandsize` (`DrawToHandSizeEvent`)** and **`StandardGameActions.DISCARD_CARD`** across the VTES rules engine, providing baseline hand-refill and card-discard behavior today while structuring draw resolution so card effects can override or augment drawing via composable `GameAction`s.

### Core Confirmed Principles

- **No `DRAW_WINDOW`**: `drawToHandsize` does **not** introduce a separate `GameWindow`. It operates purely through `GameEventQueue`, `GameEventHandler`, `GameView.newGameAction(...)`, and `GameActionDefinition`s assigned to the drawing `PlayerView`.
- **Direct `newGameAction` Execution**: [GameEventHandler.handleDrawToHandSize](../src/main/java/net/vekn/vtes/events/GameEventHandler.java#L47-L49) initiates draw `GameAction`s directly via [GameView.newGameAction](../src/main/java/net/vekn/vtes/views/GameView.java#L198-L257) without pausing or waiting for an external `ChooseGameAction` message.
- **Post-Action Refill When the Action Stack Drains**: Whenever the last active `GameActionView` on the stack finishes finalizing (`game.removeGameAction(actionView)` returns `true` in [GameEventHandler.handleGameActionFinalize](../src/main/java/net/vekn/vtes/events/GameEventHandler.java#L73-L93)), the handler pushes `Events.drawToHandsize(...)` into `game.queue()` (via `pushFirst`, deduplicated) for any player whose `hand().size() < handSize()`—prioritizing the finalized action's controller and also covering any other player in the stack below hand size (e.g., an out-of-turn player who played *Sudden Reversal* inside a nested cancel window).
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

- On [GameActionDefinition.java](../src/main/java/net/vekn/vtes/effects/GameActionDefinition.java):
  - `default DrawActionRole drawRole() { return DrawActionRole.NONE; }`
- On [GameActionDefinitionBuilder.java](../src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java):
  - `.drawRole(DrawActionRole role)` — explicitly configures the draw role (non-null).
  - `.standardDraw()` — shorthand for `.drawRole(DrawActionRole.STANDARD)`.
  - `.replacementDraw()` — shorthand for `.drawRole(DrawActionRole.REPLACEMENT)`.

### 2.3 `GameEventQueue.pushFirst(GameEvent)`

Add `pushFirst(GameEvent event)` (`queue.addFirst(event)`) to [GameEventQueue.java](../src/main/java/net/vekn/vtes/events/GameEventQueue.java), matching the priority insertion helper also planned in [triggers-design.md](triggers-design.md):

- **Used by [GameActionView.advanceStateMachine()](../src/main/java/net/vekn/vtes/views/GameActionView.java#L304-L318) and [GameView.closeCancelWindow](../src/main/java/net/vekn/vtes/views/GameView.java#L381-L395)** when pushing `Events.gameActionFinalize(action.id())`. This guarantees that finalization of an active action resolves **before** any already-queued downstream events (such as Player 2's initial `DrawToHandSizeEvent` queued by [GameEventHandler.handleGameInit](../src/main/java/net/vekn/vtes/events/GameEventHandler.java#L122-L135), or `EndOfTurnEvent`).
- **Used by `handleGameActionFinalize` and `DISCARD_CARD`** when enqueuing `Events.drawToHandsize(...)`, ensuring each player's multi-card refill completes sequentially before subsequent queued events execute.

### 2.4 `Attributes` & `CardRequirements`

- On [Attributes.java](../src/main/java/net/vekn/vtes/views/Attributes.java):
  - Add `String TARGET_CARD = "targetCard";` (consistent with `TARGET_PLAYER` and `TARGET_MINION`).
- On [CardRequirements.java](../src/main/java/net/vekn/vtes/cards/CardRequirements.java):
  - Add `hasCardsInLibrary()`: returns `true` when `subject != null && subject.type() == EntityType.PLAYER && !subject.as(PlayerView.class).library().isEmpty()`.

### 2.5 `View` & `PlayerView` Updates

1. **Intrinsic Actions Hook on [View.java](../src/main/java/net/vekn/vtes/views/View.java#L732-L740)**:
   - Add `protected List<String> intrinsicGameActionIds() { return List.of(); }`.
   - Update `assignSelfGameActions()` to resolve each ID from `intrinsicGameActionIds()` via `game.gameActionDefinitions().byId(...)` (skipping cleanly if not registered, e.g., minimal unit-test environments without standard actions) and register those assignable to `this` into `gameActions` under `providerId = entityId`.
   - Override `intrinsicGameActionIds()` in [PlayerView.java](../src/main/java/net/vekn/vtes/views/PlayerView.java) to return `List.of(StandardGameActions.DRAW_CARD, StandardGameActions.DISCARD_CARD)`.
2. **Allow `PlayerView` to Receive `providedGameActions` ([View.java](../src/main/java/net/vekn/vtes/views/View.java#L742-L798))**:
   - Add `protected boolean canReceiveProvidedGameActions()` returning `(isInPlay() && !isContested()) || type() == EntityType.PLAYER`.
   - Replace `target.isInPlay() && !target.isContested()` checks in `assignProvidedGameActions()` and `receiveProvidedGameActions()` with `canReceiveProvidedGameActions()` (also addressing Gap #7 in [cleanup-and-refactoring-plan.md](cleanup-and-refactoring-plan.md#L75)) so in-play cards such as *Visit from the Capuchin* (`102126`) or combat effects such as *Infernal Pursuit* (`100980`) can attach replacement/alternative draw actions directly onto a `PlayerView`.
3. **Evaluated Hand Size (`PlayerView.handSize()`)**:
   - Update [PlayerView.handSize()](../src/main/java/net/vekn/vtes/views/PlayerView.java#L171-L173) from `optionalInteger(Attributes.HAND_SIZE, 0)` to `integerValue(Attributes.HAND_SIZE, 0).value()`, matching [CardView.capacity()](../src/main/java/net/vekn/vtes/views/CardView.java#L62-L64), so `+X hand size` `AttributeEffect`s (*Visit from the Capuchin* `102126`, *Elder Library* `100620`) take effect automatically when computing target hand size.
4. **Card Discard Helper (`PlayerView.discardCard`)**:
   - Add `public CardView discardCard(UUID cardId)` and `public CardView discardCard(CardView card)` on `PlayerView`:
     - Validate non-null input via `TraceContext`.
     - Require `card.controllerId().equals(id())` and `card.region() == Region.HAND` (throwing `EngineInvalidArgumentException` via `TraceContext` otherwise).
     - Compute `int nextAshHeapIndex = ashHeap().size()`, set `card.set(Attributes.INDEX, nextAshHeapIndex)`, and call `card.moveTo(Region.ASH_HEAP)`.
     - Re-index remaining cards in `Region.HAND` contiguously (`0..n-1`) so subsequent [PlayerView.drawCard()](../src/main/java/net/vekn/vtes/views/PlayerView.java#L324-L335) calls (which use `hand().size()` as the new index) never collide on `Attributes.INDEX`.
     - Call `reconcile()` and return the discarded `CardView`.

---

## 3. `StandardGameActions`: `DRAW_CARD` & `DISCARD_CARD`

### 3.1 `DRAW_CARD` ([StandardGameActions.java](../src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L121-L132))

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

- **Engine-internal (hidden) action**: Draw-role actions (`DrawActionRole.STANDARD` / `REPLACEMENT`) stay assigned to the `PlayerView` so `handleDrawToHandSize` can find and start them, but they are never offered to clients: [ClientStateSerializer.java](../vtes-engine/src/main/java/net/vekn/vtes/client/ClientStateSerializer.java) filters them out of `possibleGameActions` / `usableGameActions`, and [GameMessageHandler.java](../vtes-engine/src/main/java/net/vekn/vtes/messages/GameMessageHandler.java) rejects a client `ChooseGameAction` for them with `EngineInvalidArgumentException`. They run only automatically when a player's hand is below hand size.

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
   - When `drawDef` is a 0-argument `USE` action (such as `DRAW_CARD`), [GameActionView.initGameAction()](../src/main/java/net/vekn/vtes/views/GameActionView.java#L121-L142) immediately transitions it to `READY` and `pushFirst`es `GameActionFinalizeEvent`.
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

1. **[GameEventHandlerTest.shouldThrowOnUnimplementedHandleDrawToHandSize](../src/test/java/net/vekn/vtes/events/GameEventHandlerTest.java#L50-L57)**:
   - Currently asserts `UnsupportedOperationException` on `handleDrawToHandSize`. Must be replaced with positive behavioral unit tests covering single-player refill, multi-player sequential `GameInitEvent` refill, empty/short library termination, and replacement-role precedence.
2. **[GameActionViewTest.shouldHandleGameActionFinalizeEventWhenReady](../src/test/java/net/vekn/vtes/views/GameActionViewTest.java#L624-L669)**:
   - Uses `createTestGame` (which runs `gameInit()`, leaving `player1` with `handSize = 7` and `hand = 0`), manually polls the queue empty (`L653-655`), then asserts `customGame.queue().size() == 0` at `L663` after `GameActionFinalizeEvent` resolves the last action. Once `handleGameActionFinalize` pushes `DrawToHandSizeEvent` when `stackEmpty && hand.size() < handSize()`, `L663` must expect the queued `DrawToHandSizeEvent` (or set `HAND_SIZE = 0` for non-draw isolation).
3. **[StandardGameActionsTest.shouldHandleDrawCardWhenLibraryIsEmpty](../src/test/java/net/vekn/vtes/effects/StandardGameActionsTest.java#L121-L147)**:
   - Currently initiates `DRAW_CARD` when `player.library()` is empty. Adding `hasCardsInLibrary()` to `DRAW_CARD.usable(...)` causes `GameView.newGameAction` to fail fast with `EngineInvalidArgumentException`; update this test to assert both `isUsable == false` and the fail-fast rejection, while testing empty-library termination on `DrawToHandSizeEvent` in `GameEventHandlerTest`.
4. **Priority of `GameActionFinalizeEvent` (`pushFirst`)**:
   - In multi-step flows (such as [StandardGameActionsTest.shouldEnforceMasterPhaseActionsAcrossNormalPlayRefillAndOutOfTurnCancel](../src/test/java/net/vekn/vtes/effects/StandardGameActionsTest.java#L1755-L1870)), pushing `GameActionFinalizeEvent` with `pushFirst` guarantees finalization stays ahead of any queued `DrawToHandSizeEvent` or phase transition events.

---

## 7. Phased Implementation Plan

Following [AGENTS.md](../AGENTS.md) (`<= 10` files per batch, Fluent Builder + Composition, no `get`/`set` accessor prefixes, full Javadoc, and unit tests for every new/modified method):

1. **Batch 1 — Core Enum, Queue Priority, Requirements & Player View Helpers (10 files)**
   - Create `DrawActionRole.java` (`net.vekn.vtes.enums`).
   - Update `Attributes.java` (`TARGET_CARD`), `GameEventQueue.java` (`pushFirst`), `GameActionDefinition.java` (`drawRole()`), `GameActionDefinitionBuilder.java` (`.drawRole`, `.standardDraw`, `.replacementDraw`), `CardRequirements.java` (`hasCardsInLibrary`), `View.java` (`intrinsicGameActionIds`, `canReceiveProvidedGameActions`), and `PlayerView.java` (`intrinsicGameActionIds`, `handSize()` via modifier pipeline, `discardCard`).
   - Update tests in [GameEventQueueTest.java](../src/test/java/net/vekn/vtes/events/GameEventQueueTest.java) and [PlayerViewTest.java](../src/test/java/net/vekn/vtes/views/PlayerViewTest.java).
2. **Batch 2 — `DRAW_CARD`, `DISCARD_CARD`, Draw Refill & Finalize Orchestration (8 files)**
   - Update `GameActionView.java` (`pushFirst` for finalize), `GameView.java` (`pushFirst` for finalize on `closeCancelWindow`), `StandardGameActions.java` (`DRAW_CARD` with `standardDraw()` + `hasCardsInLibrary()`, `DISCARD_CARD` requirement-free + `handCardArgumentValidator()`, register in `create(Cards)`), and `GameEventHandler.java` (`handleDrawToHandSize`, `enqueueDrawToHandSize`, and stack-drain refill in `handleGameActionFinalize`).
   - Update and expand tests in [GameEventHandlerTest.java](../src/test/java/net/vekn/vtes/events/GameEventHandlerTest.java), [StandardGameActionsTest.java](../src/test/java/net/vekn/vtes/effects/StandardGameActionsTest.java), [GameActionViewTest.java](../src/test/java/net/vekn/vtes/views/GameActionViewTest.java), and [ViewTest.java](../src/test/java/net/vekn/vtes/views/ViewTest.java).

---

## 8. Implementation Status

- **Completed (Batch 1, Batch 2 & Batch 3):**
  - Core draw-role and queue contracts (`DrawActionRole`, `Attributes.TARGET_CARD`, `GameEventQueue.pushFirst`, `GameActionDefinition.drawRole()`, `GameActionDefinitionBuilder` fluent draw-role helpers, `CardRequirements.hasCardsInLibrary`).
  - `View` intrinsic and provided action assignment for `PlayerView` (`intrinsicGameActionIds`, `canReceiveProvidedGameActions`), dynamic `PlayerView.handSize()`, and `PlayerView.discardCard(...)`.
  - Priority finalization (`pushFirst` in `GameActionView.advanceStateMachine()` and `GameView.closeCancelWindow`), `StandardGameActions.DRAW_CARD` (`STANDARD` role + non-empty library check), requirement-free `StandardGameActions.DISCARD_CARD` (`handCardArgumentValidator()`, moves card to `ASH_HEAP`, immediately queues `DrawToHandSizeEvent`), and `GameEventHandler` draw/finalize orchestration.
  - `DrawContext` / `DrawCause`, `CHOOSE_DRAW_REPLACEMENT` multi-option arbitration, delayed replacements via temporary `HAND_SIZE` reduction, and automatic end-of-game-action discard-down-to-hand-size enforcement.

---

## 9. Three-Layer Draw Architecture (Target Design)

To eliminate centralized post-draw hooks (`VampireLifecycleRules.onCardReplaced(...)`, `GameEventHandler.onReplacementDrawCompleted(...)`) and make every draw-modifying card live directly on its `CardBuilder`, draw resolution is structured into **three orthogonal layers** (with delayed replacements such as *"Do not replace until..."* remaining outside the draw step via temporary `HAND_SIZE` reduction):

```mermaid
flowchart TD
    Start["DrawToHandSizeEvent (active DrawContext)"] --> L1{"Layer 1: Full draw-step replacement usable?"}
    L1 -- "Yes (mutually exclusive)" --> L1Exec["Execute chosen DrawActionRole.REPLACEMENT GameAction"]
    L1Exec --> L1Card{"Card placed into HAND?"}
    L1Card -- "No (e.g. Visit from the Capuchin)" --> NextStep["Finalize & continue refill"]
    L1Card -- "Yes (e.g. Development, Roll)" --> L3
    L1 -- No --> L2["Layer 2: Composite DRAW_CARD"]
    L2 --> L2a["Layer 2a: Select draw source\n(own library OR Agaitas / Shilmulo Tarot / Black Market Cache)"]
    L2a --> L3["Layer 3: CARD_PUT_IN_HAND trigger\n(Blackhorse Tanner, Slag)"]
    L3 --> L2b{"Layer 2b: Pending composite extra draws?\n(Infernal Pursuit, Vladimir, Duality, Yseult, Learjet, Ira Rivers)"}
    L2b -- Yes --> L2a
    L2b -- No --> Drain{"Action stack drained & hand > effectiveHandSize?"}
    Drain -- Yes --> DiscardDown["Mandatory discard down to effectiveHandSize()"]
    Drain -- No --> NextStep
```

### 9.1 Layer 1 — Full Draw-Step Replacement (`DrawActionRole.REPLACEMENT`, Mutually Exclusive)

Replaces the **entire** draw step with a self-contained alternative `GameActionDefinition`. Only **one** Layer 1 replacement can resolve a given draw step (mandatory replacements supersede optional ones; multiple candidates prompt via `StandardGameActions.CHOOSE_DRAW_REPLACEMENT`).

- **Cards:**
  - *Visit from the Capuchin* (`102126`) — mandatory: burn 1 counter instead of replacing a card (places 0 cards in hand, so Layer 3 does not fire).
  - *Development* (`100535`) — optional (on replacing itself): take a card from your research area instead of drawing from library.
  - *Roll* (`101648`) — optional (on replacing itself): move *Roll* from ash heap to hand instead of drawing from library.
  - *Lady Constancia* (`200804`) — discard-phase action: discard 1 at random and draw its replacement from ash heap.
- **Note on atomic multi-card activated abilities** (*Heart of Nizchetus* `100903`, *Fragment of the Book of Nod* `100785`): these are standalone activated `GameAction`s (not `DrawToHandSizeEvent` replacements), and because hand-size discard runs only once the `GameAction` stack drains, they execute atomically without premature mid-action discards.

### 9.2 Layer 2 — Composite Draw (Composable `DRAW_CARD` Modifiers)

Instead of replacing the entire draw step with an opaque one-off `GameActionDefinition`, cards in Layer 2 **compose directly into the `DRAW_CARD` action** along two orthogonal axes:

#### 2a. Draw-Source Substitutions (Single-Card Source Picker)

Offers an alternative source for drawing a single card instead of the top of the player's own library, while keeping the draw inside the composite `DRAW_CARD` pipeline so it composes seamlessly with Layer 2b extra draws and Layer 3 `CARD_PUT_IN_HAND` triggers:

- *Agaitas, The Scholar of Antiquities* (`200019`) — optional (`DrawCause.CARD_PLAY_REPLACEMENT`): draw the replacement card from prey's library instead of own library (marked face-up via `CryptCardHelpers.AGAITAS_FACE_UP`, `fromOwnLibrary = false`).
- *Shilmulo Tarot* (`101767`) — optional (any library draw while ready bearer is Ravnos): take a card stored on *Shilmulo Tarot* instead of drawing from library (`fromOwnLibrary = false`).
- *Black Market Cache* (`102351`) — optional (any library draw): take an equipment stored on *Black Market Cache* instead of drawing from library (`fromOwnLibrary = false`).

When one or more Layer 2a source substitutions are usable for the active `DrawContext`, the draw step offers the player a unified source choice (each usable Layer 2a source + standard own library) and moves the chosen card into `Region.HAND`, tagging `fromOwnLibrary` accurately for Layer 3.

#### 2b. Additional-Draw Modifiers (Stackable `+N` Draws)

Attaches one or more additional draws onto a replacement draw step. Unlike Layer 1 (pick 1), **all matching Layer 2b modifiers stack** — mandatory modifiers add immediately, and optional modifiers can each be accepted or declined independently. Each additional draw resolves through Layer 2a (source selection) and Layer 3 (`CARD_PUT_IN_HAND`), and normal end-of-game-action hand-size enforcement discards down to `effectiveHandSize()` once the composite draw finishes:

- *Infernal Pursuit* (`100980` `[CEL]`) — mandatory `+1` card (discard down) on every replacement draw during that combat.
- *Count Vladimir Rustovitch* (`200296`) — optional `+1` card (discard down) after replacing a combat card Vladimir played.
- *Duality* (`200391`) — optional `+1` card (discard down) after replacing a `[vic]` card Duality played.
- *Yseult* (`201492`) — optional `+1` card after replacing a `[mel]` card Yseult played (configurable `discardDown` flag where card text differs from parenthetical discard-down).
- *Learjet* (`101080`) — optional `+1` card (discard down) after replacing a card the bearer played as an acting minion.
- *Ira Rivers* (`200639`) — optional `+1` card (discard down) when Ira plays a card requiring `[aus]`.

### 9.3 Layer 3 — Put Card Into Hand (`TriggerType.CARD_PUT_IN_HAND`)

Whenever **any** card lands in `Region.HAND` as the result of a draw (standard draw, Layer 1 replacement that places a card in hand, or Layer 2 source-substituted / additional draw), the engine dispatches `TriggerContext.cardPutInHand(...)`:

- **`TriggerContext` payload:**
  - `subjectId`: `drawnCardId` (the card entity that just entered `Region.HAND`)
  - `META_DRAWING_PLAYER`: `drawingPlayerId`
  - `META_DRAW_CAUSE`: `DrawCause` (`HAND_SIZE_REFILL`, `CARD_PLAY_REPLACEMENT`, `DISCARD_PHASE_REPLACEMENT`, `DIRECT_LIBRARY_DRAW`)
  - `META_FROM_OWN_LIBRARY`: `"true"` iff the card was drawn from `drawingPlayer`'s own `Region.LIBRARY`
  - `META_PLAYING_MINION_ID` / `META_SOURCE_CARD_DEF_ID`: copied from `DrawContext` when present
- **Cards (declared directly via `.trigger(...)` on each `CardBuilder`):**
  - *Blackhorse Tanner* (`200204`) — `matchSubject(false)`: fires when `fromOwnLibrary == true`, `drawingPlayerId == controllerId`, and `200204:bottom_redraw` is unused this turn; records `BLACKHORSE_LAST_DRAWN = drawnCardId` so controller may invoke the optional once/turn bottom-and-redraw action. (Marking the action used prevents self-recursion while still allowing the redrawn card to fire Layer 3 for other cards like *Slag*.)
  - *Slag* (`201298`) — `matchSubject(false)`: fires when `isReplacement == true` and `currentReferendum().isPresent()`; reveals `drawnCardId` to Slag's controller regardless of whether the replacement came from own library, *Agaitas*, *Shilmulo Tarot*, or a Layer 1 replacement.

### 9.4 Composition Walkthrough

**Scenario:** Alice controls *Count Vladimir Rustovitch* (`200296`) with *Learjet* (`101080`), *Agaitas* (`200019`), and *Blackhorse Tanner* (`200204`). During combat where Alice also played *Infernal Pursuit* `[CEL]`, Vladimir plays a combat card as the acting minion and replaces it:

1. **Layer 1:** No full draw-step replacement is active.
2. **Layer 2a (primary draw):** Alice may draw the replacement from her prey's library face-up (*Agaitas*, `fromOwnLibrary = false`) or from her own library (`fromOwnLibrary = true`).
3. **Layer 3 (primary card):** `CARD_PUT_IN_HAND` fires. If Alice drew from her own library, *Blackhorse Tanner* arms for that card; if she used *Agaitas*, `fromOwnLibrary == false` so *Blackhorse Tanner* does not trigger.
4. **Layer 2b (stacked extra draws):** *Infernal Pursuit* adds `+1` mandatory library draw, *Vladimir* offers optional `+1`, and *Learjet* offers optional `+1`. Each accepted extra draw executes through Layer 2a (e.g., own library or *Shilmulo Tarot*) and Layer 3 (*Blackhorse Tanner* can trigger on an own-library extra draw).
5. **Stack drain:** Once the composite draw completes, `hand().size() > effectiveHandSize()` triggers mandatory discard-down-to-hand-size once at the end.

### 9.5 Migration Plan (Eliminating External Draw Hooks)

1. **Batch A — Layer 3 (`TriggerType.CARD_PUT_IN_HAND`) & Trigger Migrations (<= 8 files):**
   - Add `TriggerType.CARD_PUT_IN_HAND`, `TriggerDefinitionBuilder.onCardPutInHand()`, and `TriggerContext.cardPutInHand(...)`.
   - Dispatch `CARD_PUT_IN_HAND` inside [GameEventHandler.java](../vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java) whenever a draw/replacement moves a card into `Region.HAND` (recording `fromOwnLibrary`).
   - Move *Blackhorse Tanner* (`200204`) and *Slag* (`201298`) onto card-specific `.trigger(...)` definitions in [CryptCardHelpers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/crypt/CryptCardHelpers.java), [CryptCardsAtoB.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/crypt/CryptCardsAtoB.java), and [CryptCardsStoZ.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/crypt/CryptCardsStoZ.java).
2. **Batch B — Layer 2 (Composite Draw Source & Additional-Draw Modifiers) & Cleanup (<= 10 files):**
   - Introduce card-declared Layer 2a draw-source substitution and Layer 2b additional-draw modifier hooks on `CardBuilder` / `GameEventHandler` (integrating *Agaitas* `200019`, *Shilmulo Tarot* `101767`, *Black Market Cache* `102351` as Layer 2a; and *Yseult* `201492`, *Count Vladimir Rustovitch* `200296`, *Duality* `200391`, *Learjet* `101080`, *Infernal Pursuit* `100980`, *Ira Rivers* `200639` as Layer 2b).
   - Delete `VampireLifecycleRules.onCardReplaced(...)`, `VampireSpecialRules.onCardReplaced(...)`, and `GameEventHandler.onReplacementDrawCompleted(...)`.
   - Verify with `DrawReplacementPipelineTest`, `VampireWave9FTest`, `VampireWave10ITest`, and the full `vtes-engine` test suite.
