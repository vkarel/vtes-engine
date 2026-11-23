# VTES Rules Engine Cleanup, Refactoring & Gap Remediation Plan

## 1. Overview & Purpose

This document records identified readability improvements, the complete removal plan for legacy `GameException` and `EntityException`, design-aligned cleanup of dead or superseded abstractions, and verified functional gaps relative to:
- [game-action-and-effect-design.md](game-action-and-effect-design.md)
- [action-design.md](action-design.md)
- [triggers-design.md](triggers-design.md)
- [draw-and-discard-design.md](draw-and-discard-design.md)
- [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md)
- [requirements_roadmap.md](requirements_roadmap.md)

All implementation batches must remain **≤ 10 files per change**, follow **Fluent Builder + Composition** and **no `get`/`set` accessor prefixes**, provide full **Javadoc**, and keep existing + added JUnit 5 tests green (`mvn -o clean test`), per [AGENTS.md](file:///home/karel/vtes-projects/vtes-engine/AGENTS.md).

---

## 2. Exception Unification: Removing `GameException` & `EntityException` *(Completed)*

Legacy `GameException` and `EntityException` have been removed cleanly in favor of `EngineException` (`EngineInvalidArgumentException`, `EngineNoSuchElementException`, `EngineSerializationException`) built via `TraceContext`. All throw sites in `Game`, `GameView`, `GameActionView`, and `StandardGameActions`, along with their tests and documentation, have been migrated.

*(Optional Follow-up)*: Migrate stray `IllegalStateException` throws in [GameEventHandler.handlePassCancelPriority](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java#L105-L109) to `TraceContext` (`EngineInvalidArgumentException` / `EngineStateException`).

---

## 3. Readability & Structural Improvements

1. **Remove unused `with*` alias duplication in [CardBuilder.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/CardBuilder.java) (1,143 lines)**
   - Nearly half the file consists of `withX(...)` + `x(...)` duplicate pairs (`withId`/`id`, `withClan`/`clan`, `withAttributeEffect`/`attributeEffect`, etc.).
   - No production code outside `CardBuilder` calls `with*`; only 7 lines in [CardImplTest.java](file:///home/karel/vtes-projects/vtes-engine/src/test/java/net/vekn/vtes/cards/CardImplTest.java#L23-L79) call `withDiscipline`/`withDisciplines`. Removing `with*` aliases cuts ~450 lines cleanly.
2. **Decompose [View.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java) (1,060 lines) via composition**
   - `View` mixes five responsibilities: typed attribute conversion, region/contest state, attachment graph, ongoing `AttributeEffect` evaluation (`value`/`integerValue`/`enumValue`/`booleanValue`), and `GameActionMap` push/pull assignment.
   - Extract package-private collaborators (e.g., `AttributeEffectPipeline` and `GameActionAssigner`) before adding trigger lifecycle hooks.
3. **Deduplicate influence evaluators & redundant Master checks in [StandardGameActions.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java)**
   - Extract `requireUncontrolledSubject(GameActionView)` shared by `influenceTo` (`L146-161`), `influenceFrom` (`L199-215`), and `influenceOut` (`L237-255`).
   - Remove redundant `.usable(inPhase(Phase.MASTER))` from `disciplineMaster` (`L383`) and the 475 `.master()` entries in [StandardCardsMasters.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsMasters.java) (`GameActionDefinitionBuilder.master()` already prepends `inPhase(Phase.MASTER)`).
4. **Clean up [PlayerView.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/PlayerView.java) (388 lines)**
   - Replace `com.google.common.base.Predicate` (`L11`) with `java.util.function.Predicate`.
   - Import `ArrayList`, `HashSet`, and `Set` instead of inline `java.util.*` FQNs in `cancelOrder()` (`L104-105`).
   - Collapse the 5 identical `fetchHand`/`fetchLibrary`/`fetchAshHeap`/`fetchCrypt`/`fetchUncontrolled` methods (`L230-283`) into one `fetchRegion(Region)` helper.
   - Change `victoryPoints()` (`L144`) from boxed `Integer` to primitive `int` for consistency with `pool()`, `transfers()`, `handSize()`, `masterActions()`.
   - Remove the duplicate `drawCrypt()` alias (`L361`).
5. **Naming, Formatting & Tracing Hygiene (per [AGENTS.md](file:///home/karel/vtes-projects/vtes-engine/AGENTS.md))**
   - Remove `get` prefixes on enum accessors in [Title.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/enums/Title.java#L55-L93) (`getName`, `getVotes`, `getBallots`, `getUniqueness`, `getSect`) and [Clan.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/enums/Clan.java#L95) (`getDisplayName`), and rename `Title.LIASON` -> `LIAISON` (`Title.java:26`).
   - Normalize `Attributes.ROUND = "ROUND"` ([Attributes.java:51](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/Attributes.java#L51)) to `"round"`.
   - Fix `String.format("Card '" + id + "' not defined")` in [CardsRepository.java:29](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/cards/CardsRepository.java#L29) (unsafe if `id` contains `%`; use `"Card '" + id + "' not defined"` or `String.format("Card '%s' not defined", id)`).
   - Add missing `context.leave()` in [GameActionView.setState](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameActionView.java#L160-L167) and [View.enumValue](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L567-L576).
   - Remove redundant duplicate aliases: `GameActionView.isComplete()`, `Value.descriptions()`, `TextFormatter.resolve(UUID)`, `TraceContext.debug(String)`, and unify `GameActionArgument.validate` vs. `isValid`.

---

## 4. Dead / Superseded Code & Latent Bug Cleanup

1. **Fixed latent crash in [GameTextFormatter.java:11](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/GameTextFormatter.java#L11)** *(Completed)*:
   - Updated from `.linkResolver(game::getEntity)` to `.linkResolver(game)` ([TextFormatter.java:327-336](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/utils/TextFormatter.java#L327-L336)) so missing/deleted entity UUIDs resolve safely to `null` during `TraceContext` and `TextFormatter` interpolation instead of throwing `EngineNoSuchElementException`.
2. **Remove silent no-op `.window(GameWindow)` stub**:
   - Delete [GameActionDefinitionBuilder.window](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java#L191-L194) and commented `actionWindow` (`L395`), since timing windows are modeled via `CardRequirements.inWindow(GameWindow)` in `.usable(...)`.
3. **Retire or Decide on Unused / Superseded Types** (zero production callers outside their own declarations):
   - **`ActionView` & `EntityType.ACTION`** ([ActionView.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/ActionView.java), [EntityType.java:31](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/enums/EntityType.java#L31)): **Retained.** Repurposed as the serialized ongoing minion action context created when a `GameActionType.ACTION` commits (`READY`), separate from the transient `GameActionView` play/cancel wrapper, as specified in [action-design.md](action-design.md).
   - **`Effect`, `GameOperation`, and `Game.applyOperation`** ([Effect.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/Effect.java), [GameOperation.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/GameOperation.java), [Game.java:320](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/Game.java#L320)): Unused across the engine. Recommended: remove unless intended for atomic reusable mutations.
   - **`CardEffect`** ([CardEffect.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/CardEffect.java)): Unused stub (retain only if reserved for action-chain modifier/reaction evaluation).
   - **`EntitiesProvider`** ([EntitiesProvider.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/EntitiesProvider.java)): Implemented only by `Game` and referenced nowhere else. Recommended: remove.
   - **`Clan` enum vs. V5 Card Data** ([Clan.java](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/enums/Clan.java)): Unused by all 17 `StandardCards*.java` files (which use strings) and lacks modern V5 names (`Banu Haqim`, `Hecata`, `Ministry`) while listing legacy names (`Assamite`, `Giovanni`, `Followers of Set`). Either modernize `Clan` and adopt it cleanly, or remove unused `CardBuilder.clan(Clan)`.
4. **Planned trigger cleanup (`// AGENT:`)**: Remove hardcoded `MASTER_ACTIONS` / `TRANSFERS` refills in [GameView.setPhase](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L122-L132) once [triggers-design.md](triggers-design.md) is implemented.

---

## 5. Verified Functional Gaps (Against Existing Designs)

| # | Area / Location | Verified Gap | Impact / Owning Design |
| :---: | :--- | :--- | :--- |
| **1** | [GameMessageHandler.handleChooseGameAction](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/messages/GameMessageHandler.java#L97-L108) | *(Completed)* Wired to `game.view().newGameAction(message)` | Inbound client action selection executes cleanly ([game-action-and-effect-design.md](game-action-and-effect-design.md)) |
| **2** | [GameEventHandler.handleDrawToHandSize](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java#L47-L49) | *(Completed)* `handleDrawToHandSize`, `DISCARD_CARD`, and post-action stack-drain refills implemented | Implemented per [draw-and-discard-design.md](draw-and-discard-design.md) |
| **3** | [StandardGameActions](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L89-L236) | `READY_MINION_ACTION` (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`) and `INFLUENCE_*` lack `isActivePlayer()` | Non-active players' minions/uncontrolled cards wrongly pass usability on other players' turns ([possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md)) |
| **4** | [GameView.nextTurn](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L176-L180) | Updates `ACTIVE_PLAYER` to prey *before* `setPhase(Phase.UNLOCK)` | Outgoing `PHASE_END` triggers would attribute to the incoming player instead of the outgoing player ([triggers-design.md](triggers-design.md)) |
| **5** | [GameView.oustPlayer](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L456-L516) | *(Completed)* Marks player `OUSTED`, excludes from `players()`, moves non-permanent cards directly to `REMOVED`, and calls `View.burn(REMOVED)` on controlled permanents (and `View.burn(ASH_HEAP)` on surviving players' cards attached directly to the ousted player) so attached cards precede hosts cleanly | Cleanly supports ousted-player trigger/action/draw exclusion and recursive permanent burn lifecycle ([triggers-design.md](triggers-design.md), [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md)) |
| **6** | [GameView.openCancelWindow](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/GameView.java#L316-L336) | *(Completed)* Immediately invokes `closeCancelWindow(action)` when `cancelOrder()` is empty or controller is non-player | Single-player/last-player actions transition to `READY` and queue finalization without stalling |
| **7** | [View.assignProvidedGameActions](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/View.java#L765-L798) / `receiveProvidedGameActions` | *(Completed)* `canReceiveProvidedGameActions()` now includes `EntityType.PLAYER` | In-play cards can provide actions to `PlayerView` ([draw-and-discard-design.md](draw-and-discard-design.md), [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md)) |
| **8** | [PlayerView.myCardsInRegion](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/views/PlayerView.java#L305-L308) | Filters strictly `EntityType.CARD` | Omits `MINION`, `PERMANENT`, and `UNCONTROLLED` views when gathering controlled permanents ([possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md)) |
| **9** | [StandardGameActions](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L264-L313) | *(Completed)* `bleed()`, `hunt()`, `rescue()`, and `diablerie()` now implement argument validators, directedness, actor locking via `ActionView.createFrom`, and `resolveAction` execution | Implemented per [action-design.md](action-design.md) |
| **10** | Cost Deduction (`Blood`/`Pool`/`Conviction`) | `canPayBlood` / `canPayPool` / `canPayConviction` guard playability, but costs are never deducted on play/commit | Only `MASTER_ACTIONS` is currently deducted in `GameActionView.initGameAction()` ([requirements_roadmap.md](requirements_roadmap.md)) |
| **11** | Crypt Trait Attributes (`StandardCardsVampires*.java`) | `blackHand`, `seraph`, `infernal`, `redList`, `sterile` have `0` entries on generated vampires despite 70+ library card requirement checks | Trait-gated library cards cannot match any standard vampire until crypt trait attributes are populated ([requirements_roadmap.md](requirements_roadmap.md)) |
| **12** | [StandardDeckValidator.validate](file:///home/karel/vtes-projects/vtes-engine/src/main/java/net/vekn/vtes/decks/StandardDeckValidator.java#L31-L81) | Enforces `MIN_CRYPT_SIZE = 12` and group span `<= 1`, but omits library size limits | Allows decks outside VTES's 60–90 library card rule |

### Unimplemented Designed Subsystems
- **Triggers Subsystem** ([triggers-design.md](triggers-design.md))
- **Possible Actions, Mandatory Enforcement & NRA/Usage Tracking** ([possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md))
- **Combat Rounds, Burn Option & Remaining Card Evaluators** ([game-action-and-effect-design.md](game-action-and-effect-design.md), [requirements_roadmap.md](requirements_roadmap.md))

---

## 6. Recommended Phased Execution Roadmap

1. **Phase A — Exception Unification & Critical Bug Fixes (≤ 10 files per batch)**:
   - *Completed*: Removed `GameException` & `EntityException` (switched to `EngineSerializationException` / `EngineInvalidArgumentException` / `EngineNoSuchElementException` via `TraceContext`) and fixed `GameTextFormatter` (`linkResolver(game)`).
   - *Remaining*: Optional `GameEventHandler.handlePassCancelPriority` `TraceContext` migration.
2. **Phase B — Core Gap Fixes & Readability Cleanup (≤ 10 files per batch)**:
   - *Completed*: Implemented `handleDrawToHandSize`, `StandardGameActions.DISCARD_CARD`, `View.canReceiveProvidedGameActions()` for active `PlayerView`, wired `GameMessageHandler.handleChooseGameAction`, fixed `GameView.openCancelWindow` (empty `cancelOrder()`), added recursive `View.burn()` / `View.burn(Region)` orchestration, and simplified `GameView.oustPlayer` and `GameEventHandler.handleBurnPermanent`.
   - *Remaining*: Clean `PlayerView` & naming (`Title`/`Clan`/`Attributes.ROUND`/`CardsRepository`/`TraceContext.leave()`), decompose `View.java`, and trim dead stubs (`.window(...)`, `CardBuilder.with*`, redundant `.usable(inPhase(Phase.MASTER))`).
3. **Phase C — Implement [triggers-design.md](triggers-design.md)** (Batches 1–3, fixing `GameView.nextTurn()` ordering and removing `// AGENT:` phase refills).
4. **Phase D — Implement [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md)** (Batches 1–3, including `PlayerView.possibleGameActions()`, NRA + `.bleedAction()`, per-action/combat/once-per-game tracking, and mandatory enforcement).
5. **Phase E — Implement [action-design.md](action-design.md)** *(Completed)*: Implemented `ActionView` / `ActionEffectView` lifecycle, `ChooseGameAction.providerId` / `GameActionView.provider()` hand-card `AS_IS_PLAYED` handling, dedicated control messages/events (`DeclareBlock`, `CeaseBlock`, `DeclineBlocks`, `DeclareBlocked`, `PassActionImpulse`), strict impulse ping-pong, stealth/intercept & block-restriction `CardRequirements`, `ConditionalActionAttributeEffect` & *Deflection* target redirection, `ResolveActionEvent` outcome-scoped resolution, built-in `StandardGameActions` (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`), and end-to-end verification (`357` passing tests).
