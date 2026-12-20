# VTES Card Effect Semantics & Audit Guide

This document defines **how to interpret VTES card text into `vtes-engine` mechanics** and provides a **repeatable audit protocol and tracker** for reviewing already-implemented cards across the codebase.

> Related subsystem specs: [game-action-and-effect-design.md](game-action-and-effect-design.md), [action-design.md](action-design.md), [combat-design.md](combat-design.md), [draw-and-discard-design.md](draw-and-discard-design.md), [political-action-design.md](political-action-design.md), [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md), [triggers-design.md](triggers-design.md), [tasks.md](tasks.md).

---

## Part I — Card Effect Semantics (VTES Text -> Engine Primitives)

Always read **verbatim KRCG card text and rulings** (`python3 scripts/card-brief.py brief <id>` or `.cache/vtes.json`) before implementing or auditing any card. Never rely on paraphrased summaries.

### 1. Passive vs. Automatic Trigger vs. Optional Player Action vs. Mandatory Action

Choosing the wrong execution model is the most common source of subtle rules bugs. Classify every clause in a card's text into one of four categories:

| Card Wording | Engine Model | Example(s) |
| --- | --- | --- |
| **Passive / Static** (`+1 bleed`, `+1 stealth`, `+1 intercept`, `+1 strength`, `+1 hand size`, `counts as ...`) | `AttributeEffect` on `CardBuilder` (or passive engine rule) — always active while ready/in-play and uncontested; never requires an activation click. | Built-in minion stealth/intercept, `Bowl of Convergence` `[aus]` passive `+1` intercept, `Tzimisce` / `Nosferatu` passive bleed/stealth. |
| **Automatic Unconditional Trigger** (`the first [ani] action he plays each turn`, `when burned, ...`, `when entering torpor, ...`) | Declarative `TriggerDefinitionBuilder` (`.onMinionLeaveReady()`, `.onMinionEnterTorpor()`, `.onCardBurned()`, `.onCardLeavePlay()`) or lifecycle hook — fires automatically with **no player decision**. | `Cock Robin` (auto-unlocks on his first `[ani]` action each turn), `Fame` torpor pool loss, `Tension in the Ranks`. |
| **Optional Trigger / Ability** (`once each turn, you may ...`, `can unlock after ...`, `after a successful hunt, she can ...`, `you may draw an additional card`) | **Explicit player-chosen `GameAction`** (`.providedGameAction(...)` with `.use()` or `.modifier(...)`), gated to the exact legal window and scoped usage tracker (`isUsedThisTurn()`, `isUsedInAction()`, etc.). **Never auto-fire silently.** | `Aline Gädeke` (optional once/turn unlock in `POST_ACTION` of an Anarch's action), `Xaviar`, `Blanche Hill` (optional unlock just after hunt), `Learjet`, `Count Vladimir Rustovitch`, `Duality`, `Yseult`. |
| **Mandatory Phase / Choice Action** (`during your unlock phase, burn 1 pool`, `burn this ally unless you burn 1 pool`, `each turn, ...`) | **Mandatory `GameAction`** (`.mandatory()`) so the active Methuselah chooses the **order** among all unlock-phase actions (VTES Rulebook §6.1) and cannot advance the phase while mandatory actions remain. | `Anarch Revolt`, `Army of Rats`, `Smiling Jack`, `Spectral Servitor`, `Freakish Conglomeration`. |

**Common Pitfalls to Audit:**
- Auto-unlocking a vampire when the text says *"can"* or *"may"* (especially when it is *"once each turn"*, because the player may want to save it for a later action).
- Using `onPhaseBegin` / `onPhaseEnd` for `"during your unlock phase"` effects instead of mandatory unlock-phase `GameAction`s.
- Putting an optional post-action ability in `MINION_PHASE_ACTION` instead of gating it strictly to `ActionState.POST_ACTION` / `GameWindow.POST_ACTION`.

---

### 2. Stealth & Intercept Play-Legality Rules

Stealth and intercept follow strict VTES play-legality rules (enforced centrally in [GameActionDefinitionBuilder.java](../vtes-engine/src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java) and [CardRequirements.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/CardRequirements.java)):

1. **Built-in / Passive Stealth & Intercept:**
   - Passive stats on minions, attachments, actions (e.g., `+1 stealth` innate on Political Actions, Hunt, Equip), and static locations are **always counted passively** in `ActionView.stealth()` / `ActionView.intercept()`.
2. **Active Stealth Gain (Modifiers & Activated `USE` Abilities):**
   - Only playable during `ActionState.BLOCK_ATTEMPT` with an active blocking minion **and** `action.intercept() >= action.stealth()`.
   - Automatically enforced for all `MODIFIER` `ActionEffectDefinition`s that grant positive `STEALTH` unless marked `.evenIfNotNeeded()`.
   - Activated `USE` abilities on vampires, locations, masters, allies, equipment, and retainers that grant stealth **must explicitly enforce** `CardRequirements.canGainStealth()` (or `canGrantStealth()` when granted to another minion's action).
3. **Active Intercept Gain (Reactions & Activated `USE` Abilities):**
   - Only playable during `ActionState.BLOCK_ATTEMPT` with an active blocking minion **and** `action.stealth() > action.intercept()`.
   - Automatically enforced for all `REACTION` `ActionEffectDefinition`s that grant positive `INTERCEPT` unless marked `.evenIfNotNeeded()`.
   - Activated `USE` abilities granting intercept **must explicitly enforce** `CardRequirements.canGainIntercept()` (or `ActionState.BLOCK_ATTEMPT && stealth > intercept`).
4. **Explicit `"even if [stealth/intercept] is not (yet) needed"` Exceptions:**
   - Only mark `.evenIfNotNeeded()` when the verbatim KRCG text explicitly states it (e.g., `Guardian Vigil [aus]`, `Creepshow Casino`, `Form of the Cobra [PRO]`, `Form of Mist [PRO]`, `Memory Rift [obf]`, `Open Dossier`, `Organized Resistance` unlock mode, `Paths in Two Worlds`, `Predator's Transformation [abo]`, `Read the Winds [ANI][AUS]`, `Second Tradition: Domain` unlock mode, `Stealth Ritus`, `Strix [str]`, `Under Siege`).
   - Do **not** confuse `"as the action is announced"` with `"even if not needed"` unless the card text actually allows gaining stealth before a block attempt (check rulings — e.g., `Spying Mission` in [tasks.md](tasks.md)).
5. **Dual-Mode & Mixed-Effect Cards:**
   - **Choice / dual-mode bleed + stealth cards** (`Bonding`, `Confusion`, `Fata Morgana`, `Revelation of the Serpent`, `Subversion`):
     - The `+1 bleed` mode is usable anytime during a bleed (`MODIFY_ACTION` or `BLOCK_ATTEMPT`).
     - The `+1 bleed and +1 stealth` mode **requires stealth to be needed** (`BLOCK_ATTEMPT && intercept >= stealth`).
   - **Conditional / secondary-effect stealth cards** (`Where the Veil Thins`, `Faceless Night`, `Forced March [CEL][FOR]`):
     - Require stealth to be needed (`BLOCK_ATTEMPT && intercept >= stealth`) — you cannot play them unblocked just for their secondary effect.
   - **Post-action modes** (`Forced March [cel][for]`):
     - Must use `.usablePostAction()` so they are **only** usable in `ActionState.POST_ACTION` after a successful action, never during `MODIFY_ACTION` or `BLOCK_ATTEMPT`.
   - **Multi-option `USE` abilities** (e.g., `Camarilla Conclave`, `Census Taker`, `Palavra Sagrada`, `Hope`):
     - Dynamically filter `OptionChoiceArgument` options so `"STEALTH"` / `"INTERCEPT"` options are only offered when actually needed, while non-stealth/intercept modes (`"BLEED"`, `"MINUS_VOTE"`, etc.) remain usable outside `BLOCK_ATTEMPT`.
6. **Negative Modifiers (`-1 stealth` / `-1 intercept`):**
   - Cards that *reduce* stealth or intercept (e.g., `Aranthebes`, `Council of Seraphim`, `Car Bomb`, `Lambreta`) are **not** stealth/intercept gains and are not gated by positive-gain need predicates.

---

### 3. Timing Windows & Action / Combat Lifecycle

Verify every card's exact window against the engine state machines:

- **Action States (`ActionState`):**
  - `AS_THE_ACTION_IS_ANNOUNCED` — strictly "as the action is announced" modifiers (before normal `MODIFY_ACTION`).
  - `MODIFY_ACTION` — general action modifiers (bleed, votes, non-stealth effects, `.evenIfNotNeeded()` stealth).
  - `SELECT_BLOCKERS` — block declarations and reactions that wake/unlock before blocking (`Second Tradition`, `Organized Resistance`, `Wake with Evening's Freshness`).
  - `BLOCK_ATTEMPT` — stealth/intercept duel (`intercept >= stealth` for stealth; `stealth > intercept` for intercept).
  - `ACTION_BLOCKED` — "only usable when blocked (before combat begins / before block resolution)" action modifiers, reactions, and abilities (`Horrific Countenance`, `Mental Maze`, `Obedience`, `Cardinal Sin: Failure of Mission`, `Extortion`, `Slave` combat interception). *(Note: combat cards such as `Form of Mist` and `Majesty` are strictly Combat cards played inside `CombatStep.CHOOSE_STRIKES`, never in `ACTION_BLOCKED`.)*
  - `POST_BLOCK` — "after a successful block" effects.
  - `REFERENDUM` — political referendum states (`PRE_POLLING`, `POLLING`, `POST_REFERENDUM`): vote/ballot modifiers (`Awe`, `Bewitching Oration`, `Bribes`) and referendum-cancellation reactions (`Delaying Tactics`, usable during `ReferendumState.POLLING`).
  - `POST_ACTION` — "after this action is resolved / successful" (`Forced March [cel][for]`, `Freak Drive`, `Helicopter`, `Aline`, `Blanche Hill`, `Xaviar`).
- **Cancel Window (`GameWindow.CANCEL_WINDOW`):**
  - Cards played "as a card is played" (`Direct Intervention`, `Sudden Reversal`, `Wash`, `Meditative Grove` cancel). Never reveal hidden choices before `CANCEL_WINDOW` closes.
- **Combat Steps (`CombatStep`):**
  - `BEFORE_RANGE`, `DETERMINE_RANGE`, `BEFORE_STRIKES`, `CHOOSE_STRIKES`, `DAMAGE_RESOLUTION`, `PRESS`, `END_OF_COMBAT`.
  - Verify whether a combat card is `ROUND` vs. `COMBAT` duration, `ONCE_PER_ROUND` vs. `ONCE_PER_COMBAT`, and whether a card played in combat passes combat impulse properly.
- **Out-of-Turn & Phase Gating:**
  - Out-of-turn Masters must use `.masterOutOfTurn()` (tracks `OUT_OF_TURN_MASTER_USED`).
  - Out-of-turn `USE` abilities (reactions, combat triggers, post-replace extra draws) must declare `.allowOutOfTurn()`.

---

### 4. Card Draw & Replacement Effects

All library draws and hand replacements flow through the unified pipeline in [GameEventHandler.java](../vtes-engine/src/main/java/net/vekn/vtes/events/GameEventHandler.java), [DrawCause.java](../vtes-engine/src/main/java/net/vekn/vtes/enums/DrawCause.java), and [DrawContext.java](../vtes-engine/src/main/java/net/vekn/vtes/effects/DrawContext.java):

1. **Draw Causes (`DrawCause`):**
   - `CARD_PLAY_REPLACEMENT` — replacing a card played from hand (carries `sourceCardId`, `sourceCardDefId`, `playingMinionId`).
   - `DISCARD_REPLACEMENT` — replacing a card discarded in the discard phase.
   - `HAND_SIZE_REFILL` — refilling to effective hand size.
   - `DIRECT_LIBRARY_DRAW` — explicit library draws queued via `GameEventHandler.enqueueLibraryDraw(game, playerId, count)` (bypasses hand-size cap, still triggers library-draw replacements & triggers).
2. **Replacement Registration Rules:**
   - **Mandatory replacement** (`Visit from the Capuchin`): `.replacementDraw()` (default mandatory, `DEFAULT_REPLACEMENT_CAUSES`). Inspect `player.activeDrawContext()` for exclusions (e.g., `"other than this card"` -> `!cap.id().equals(ctx.sourceCardId())`).
   - **Optional library-draw replacement** (`"if you would draw a card from your library"` — `Black Market Cache`, `Shilmulo Tarot`): `.optionalLibraryDrawReplacement().drawReplacementSelfDeclinable(true)` with `0..1` selection; on empty selection call `StandardGameActions.declineCurrentDrawReplacement(player, av)` so the pipeline chains to any other replacement or standard draw.
   - **Card-play-only replacement** (`Agaitas`): `.drawCauses(DrawCause.CARD_PLAY_REPLACEMENT)`.
   - **Delayed self-replacing cards** (`Roll`, `Steely Tenacity`): declare `.delayReplacementAfterCombat()` / `.delayReplacementAfterAction()` on play modes plus a `.providedGameAction(...).optionalReplacementDraw().drawCauses(DrawCause.CARD_PLAY_REPLACEMENT)` checking `ctx.sourceCardId()` and `Region.ASH_HEAP`.
3. **Unified Effective Hand Size — Delayed Replacements as Temporary `-1` Hand Size & Automatic Discard-Down:**
   - Per official VEKN rulings (`[ANK 20180318]`, `[ANK 20231229]` on `Hagar Stone`, `Dreams of the Sphinx`, `The Meddling of Semsith`), **unreplaced cards count against hand size**: every delayed replacement (phase, action, combat, `Hagar Stone`, `Nedal`, or `Raptor [ANI]`) acts as a temporary `-1` modifier to `PlayerView.effectiveHandSize()`, while its `DrawContext` is preserved in `DELAYED_DRAW_CONTEXTS` until release.
   - Both **drawing up** (`DrawToHandSizeEvent`) and **discarding down** (`maybeOpenPendingDiscardDown`) compare against the same `PlayerView.effectiveHandSize()`. Whenever a Methuselah ends any game action, minion action, combat, or cancelled referendum with `hand.size() > effectiveHandSize()`, the engine **immediately** opens a mandatory, non-cancellable discard-down prompt (`StandardGameActions.FRAGMENT_DISCARD`) letting the player choose one card to discard at a time, repeating until `hand.size() <= effectiveHandSize()`.
   - Extra draws triggered after replacing a card (`Infernal Pursuit [CEL]`, `Learjet`, `Count Vladimir Rustovitch`, `Duality`, `Fragment of the Book of Nod`) queue via `GameEventHandler.enqueueLibraryDraw(...)`; `maybeOpenPendingDiscardDown` waits until `pendingDirectDraws == 0 && activeDrawContext.isEmpty() && HEART_OF_NIZCHETUS_PENDING_BOTTOM == 0` (and no pending `Aisata Swanou` return) so extra draws never recurse and discard-down happens **after** all draws complete.
4. **Atomic Special Draw/Bottom Effects:**
   - Effects like `Heart of Nizchetus` (`100903`) explicitly forbid discarding down to hand size while resolving and must resolve atomically (see open verification task in [tasks.md](tasks.md)).
   - Never bypass the pipeline with raw `player.drawCard()` on general library-draw effects unless the card specifically has atomic non-replaceable semantics.

---

### 5. Card Traits, Subtypes & Attributes

**Always declare card properties directly as structured `CardBuilder` / `Card` attributes** — never parse card names or text strings at runtime:

- **Equipment / Permanent traits:** `.electronic()`, `.vehicle()`, `.weapon()` / melee/ranged markers, `.location()`, `.huntingGround()`, `.unique()`, `.trifle()`, `.archetype()`, `.boon()`, `.frenzy()`, `.investment()`, `.gehenna()`, `.burnOption()`.
- **Crypt / Vampire traits:** `.sect(...)`, `.clan(...)`, `.title(...)`, `.city(...)`, `.blackHand()`, `.seraph()`, `.infernal()`, `.redList()`, `.sterile()`, `.scarce()`, `.bloodCursed()`, `.slaveClan(...)`, `.advanced()`, Flight via `"fli"` in `.disciplines(...)`.
- **Action / Effect markers:** `.limitedBleed()` on bleed modifiers that say *"only one bleed modifier..."* or *"a minion may play only one..."*, `.directed(true/false)` on `ActionDefinition`.

---

### 6. Titles, Cities & Contesting

- **City Titles (`PRINCE`, `ARCHBISHOP`, `BARON`):**
  - Every vampire with a city title (innate or merged) and every title-granting card (`Praxis Seizure: <City>`, `Crusade: <City>`, `Fee Stake: <City>`) **must set both `Attributes.TITLE` and `Attributes.CITY`**.
  - `Game.titleHolders` contests city titles **across sects**: `BARON`, `PRINCE`, and `ARCHBISHOP` of the same city all contest each other.
  - Yielding a title contest (`StandardGameActions.yieldTitleContest()`) must burn any attached title card granting that contested title.
- **Unique & Contested Cards:**
  - Every `inPlay` card ability, passive `AttributeEffect`, and trigger must check `!provider.isContested()` (and `isInPlay()` / `Region.READY` for minions).

---

### 7. Costs, Usage Scopes & Serialization Invariants

- **Costs:** Declare `bloodCost`, `poolCost`, `convictionCost` on `CardBuilder` so `CardCostCalculator` (`PAY_COST`) handles discounts, cost increases, and alternate payment sources uniformly.
- **Usage Limits:** Use `View`'s built-in serialized trackers (`isUsedThisTurn`, `isUsedInRound`, `isUsedInAction`, `isUsedInCombat`, `isUsedInCombatRound`) instead of adding one-off `Attributes.*_USED_*` keys.
- **Non-Unique Multi-Copy Masters:** `GameActionDefinitionBuilder.modifier(...)` automatically appends `notPlayedModifierInAction(cardId)`. If multiple in-play copies of a non-unique Master can each trigger once per action, use `.use()` + `provider.isUsedInAction()`.
- **Play-From-Hand Guard:** Attached/in-play cards that also have a play-from-hand action must guard the play-from-hand action with `StandardGameActions.handProviderUsable()`.
- **100% Serializable State:** Persist all mutable state inside `Entity` attributes as IDs/primitives. `View.reconcile()` must never mutate `Entity` state.
- **Action Log (`ActionLogView`):** Every player-visible action, follow-up prompt, and trigger must log cleanly under its parent without leaking hidden regions (`LIBRARY`, `CRYPT`, `UNCONTROLLED`, unrevealed `HAND`).

---

## Part II — Card Implementation Audit Protocol

### 1. 8-Point Per-Card Audit Checklist

When auditing an implemented card (or wave), compare verbatim KRCG text against:

1. **Completeness:** Are *all* sentences, discipline levels (`[inf]`/`[SUP]`), clan/sect/title/capacity prerequisites, and costs faithfully implemented (no missing clauses or silent stubs)?
2. **Execution Model:** Is every optional *"may"/"can"* effect a player-chosen `GameAction` (not an auto-trigger), and is every *"during your unlock phase"* effect a mandatory unlock-phase `GameAction`?
3. **Window & State Gating:** Does usability enforce the exact `Phase`, `GameWindow`, `ActionState`, `CombatStep`, impulse/priority, and `allowOutOfTurn` rules?
4. **Stealth / Intercept Gating:** Are active stealth/intercept gains gated to `BLOCK_ATTEMPT` with the exact comparison (`intercept >= stealth` / `stealth > intercept`), with `.evenIfNotNeeded()` used *only* when card text explicitly states it?
5. **Draw / Replacement Integration:** Do replacement, delayed-replacement, self-replacement, and extra-draw effects use `DrawCause`/`DrawContext`/`enqueueLibraryDraw` and proper discard-down timing?
6. **Traits, Titles & Contesting:** Are traits (`electronic`, `vehicle`, `blackHand`, `CITY`, etc.) set as attributes, and do all active/passive effects check `!isContested()` and proper region (`READY` / `IN_PLAY`)?
7. **Costs, Limits & Multi-Copy Safety:** Are `limitedBleed`, once-per-turn/action/combat limits, `handProviderUsable()`, and `CardCostCalculator` costs properly wired?
8. **Serialization & Test Coverage:** Is all state persisted in `Entity` attributes, and do unit/integration tests verify both positive **and** negative (gating/rejection) cases?

---

### 2. Automated Audit Scans (Fast Red-Flag Checks)

Run these quick scans to find audit candidates across `vtes-engine/src/main/java/`:

```bash
# 1. Direct player.drawCard() calls that might bypass the draw replacement pipeline
grep -rn "\.drawCard(" vtes-engine/src/main/java/net/vekn/vtes/

# 2. Direct STEALTH / INTERCEPT mutations outside ActionEffectDefinition (check BLOCK_ATTEMPT gating)
grep -rn "Attributes\.STEALTH\|Attributes\.INTERCEPT" vtes-engine/src/main/java/net/vekn/vtes/effects/

# 3. Silent auto-unlocks (LOCKED -> false) that might actually be optional ("may"/"can")
grep -rn "set(Attributes\.LOCKED, false)" vtes-engine/src/main/java/net/vekn/vtes/effects/ vtes-engine/src/main/java/net/vekn/vtes/cards/

# 4. City titles (PRINCE/ARCHBISHOP/BARON) set without Attributes.CITY nearby
grep -rn -C 3 "Title\.PRINCE\|Title\.ARCHBISHOP\|Title\.BARON" vtes-engine/src/main/java/net/vekn/vtes/

# 5. Brittle card-text or card-name substring checks that should be card attributes
grep -rn "\.contains(\"electronic\|\.contains(\"vehicle\|\.contains(\"weapon\|\.contains(\"werewolf" vtes-engine/src/main/java/net/vekn/vtes/

# 6. Remaining raw addDelayed* calls not using GameActionDefinitionBuilder delay flags
grep -rn "addDelayed" vtes-engine/src/main/java/net/vekn/vtes/
```

---

### 3. Audit Status Tracker

Track completed cross-cutting audits and upcoming category/wave audits here. Log concrete card bugs in [tasks.md](tasks.md) under `## Cards`.

#### Cross-Cutting Mechanic Audits

| Audit Area | Status | Notes / Findings |
| --- | --- | --- |
| Stealth & intercept play-legality gating | **Audited & Fixed** | Engine-level gating in `GameActionDefinitionBuilder` + vampire/master/location/equipment/ally/retainer `USE` abilities + `.evenIfNotNeeded()` catalog + `StealthInterceptGatingTest`. Fixed `Mirror's Visage [chi]` to `.onlyWhenBlocked()`. Open item: `Spying Mission` in [tasks.md](tasks.md). |
| City titles & cross-sect contesting | **Audited & Fixed** | All Praxis Seizures, Crusades, Fee Stakes, and merged Baron/Prince/Archbishop vampires grant `TITLE` + `CITY`; Baron/Prince/Archbishop contest across sects; yielding burns attached title card. |
| Card draw replacement & delayed-replacement pipeline | **Audited & Fixed** | Unified `DrawCause`/`DrawContext`, `CHOOSE_DRAW_REPLACEMENT`, decline chaining, `enqueueLibraryDraw`, unified `effectiveHandSize()` (`[ANK 20180318]`), `[LSJ 20080630]` cancel-clears-delay rule, migrated all 7 raw `addDelayed*` sites, added missing delay flags on 7 staples (`Wake`, `Wash`, `Dodge`, `Bum's Rush` + maneuver fix, `Into Thin Air`, `Ministry`, `Read the Winds`), enforced `Heart of Nizchetus` atomicity + `DrawReplacementPipelineTest`. Open: 21 Event cards' delayed replacements. |
| Electronic equipment attribute | **Audited & Fixed** | Marked directly via `Card.ELECTRONIC` / `.electronic()` instead of ad-hoc tests. Remaining ~22 subtype substring checks (`werewolf`/`mummy`/`wraith`/`demon`) queued for structured trait cleanup. |
| Optional vs. automatic unlocks (Vampires) | **Audited & Fixed** | Converted `Aline Gädeke`, `Xaviar`, `Blanche Hill`, `Vulture`, and `Lambach (ADV)` to optional `POST_ACTION` / `POST_REFERENDUM` `GameAction`s; verified `Cock Robin`, `Eze`, `Jesse Menks`, `Joseph DiGiaccomo`, `Tyler` are automatic. |
| Direct `.drawCard()` callers | **Audited & Fixed** | Removed silent auto-discard on `Ira Rivers` & `Michael Luther` and migrated all 11 remaining direct `.drawCard()` callers to `GameEventHandler.enqueueLibraryDraw(...)` (leaving only atomic `Aisata Swanou` and `StandardMinionLifecycleActions.drawCard`). |
| Silent `onPhaseBegin`/`onPhaseEnd(UNLOCK)` triggers | **Audited & Fixed (Cards)** | Converted 11 unlock-phase triggers (`Arcanum Chapterhouse`, `Houngan`, `Antediluvian Awakening`, `Cultivated Blood Shortage`, `Deploy the Hand`, `National Guard Support`, `Sabbat Threat`, `The Haunting`, `Mercy for Seth`, `Scorpion's Touch`, `Swarm`) to mandatory unlock-phase `GameAction`s. Remaining: `allyUnlockPhaseHealTrigger` (12 allies). |
| `limitedBleed` & `handProviderUsable()` sweep | **Audited & Fixed** | 100% of implemented bleed modifiers declare `.limitedBleed()`; added `handProviderUsable()` to 20 equipment cards in `StandardCardsEquipment`. |
| Contested & region checks (`!isContested()`) | **Audited & Fixed** | `GameActionAssigner` and `CardRequirements.isReady()` enforce `!isContested()` centrally; fixed missing `!isContested()` guard on `Shakar: the Hunt` (`101749`). |

#### Card Category / Wave Audits

| Category / Scope | Status | Notes |
| --- | --- | --- |
| Action Modifiers — Shard 1 (`ModifierCardsAtoG`, 101 cards: *Absolute Tyranny*–*Guruhi Kholo*) | **Audited & Complete (101/101)** | 6 systemic engine fixes, 52 defective cards fixed, all 24 stubs implemented (0 stubs left), verified by `ModifierShard1AuditRegressionTest` (29 tests) and full `vtes-engine` suite. |
| Action Modifiers — Shard 2 (`ModifierCardsHtoR`, 93 cards: *Hag's Wrinkles*–*Ritual of the Bitter Rose*) | **Audited & Complete (93/93)** | 8 systemic engine/helper fixes, 55 defective cards fixed, all 25 stubs implemented in `ModifierShard2StubHelpers` (0 stubs left), verified by `ModifierShard2AuditRegressionTest` (34 tests) and full `vtes-engine` suite. |
| Action Modifiers — Shard 3 (`ModifierCardsStoZ`, 76 cards: *Safe Passage*–*Zephyr*) | **Audited & Complete (76/76)** | 7 systemic engine/helper fixes, 31 defective cards fixed, all 28 stubs implemented in `ModifierShard3StubHelpers` (0 stubs left across all 270/270 Action Modifiers), verified by `ModifierShard3AuditRegressionTest` (35 tests) and full `vtes-engine` suite. |
| Reactions — Shard 1 (`ReactionCardsAtoK`, 72 cards: *Army of Apparitions*–*King's Favor*) | **Audited & Complete (72/72)** | Core engine/helper fixes (standalone referendum wakes/votes/effects, `Delaying Tactics` banning & card return, `ACTION_BLOCKED` fallback removal, `AS_THE_ACTION_IS_ANNOUNCED` & `END_OF_COMBAT` reaction windows, coterie dual-blocker intercept & `POST_BLOCK`, `preResolutionEffects`, `carryoversRequireSubjectBlock`, `forbidsStrike` maneuver enforcement, `isValidBleedRedirectTarget`, `canMinionAttemptUnlockBlock`, `burnInPlayCard` attachments), 60 defective cards fixed, both stubs implemented (`Final Loosening`, `Immaculate Vitae`) in `ReactionShard1StubHelpers` (0 stubs left), verified by `ReactionShard1AuditRegressionTest` (28 tests) and full `vtes-engine` suite. |
| Reactions — Shard 2 (`ReactionCardsLtoZ`, 84 cards: *Legacy of Power*–*Wrong and Crosswise*) | **Audited & Complete (84/84)** | Core engine/helper fixes (`.onlyWhenBlocked()` window on full-table pass, unlock-phase delayed replacement before unlock triggers `[ANK 20200629-2]`, `.delayReplacementUntilEndOfTurn()`, `.beforeRangeCombat()`, `GameActionDefinition.isOutOfTurn()`, automatic `!SPYING_MISSION_DIVERTED` bleed-reduction gate, `AUTO_PASS_NEXT_REFERENDUM` `[LSJ 19980107]`, `VOTES_AGAINST`-only side-flip stripping `[LSJ 20031115]`, gross referendum pool-loss tracking `[ANK 20180813]`, `handleCheckGameState` before `referendumResolvedEffects` `[LSJ 20090115-2]`, `transferPermanentControl` minion region preservation, `actorStillReady` before blocker lock, `hasNoEligibleMinionForBurnOption` torpor/contested fix `[LSJ 20091203]`, `COST_STILL_PAID` on canceled frenzy reflexes `[ANK 20260216]`, Gargoyle creature ally subtypes), 67 defective cards fixed, all 3 stubs implemented (`Obedience`, `Pseudo-Blindness`, `Undying Thirst`) in `ReactionShard2StubHelpers` (**0 stubs left across all 156/156 Reactions**), verified by `ReactionShard2AuditRegressionTest` (27 tests) and full `vtes-engine` suite. |
| Combat (`StandardCardsCombat*`, Waves 3/4/9/15/19/25) | **Pending** | `Roll`, `Steely Tenacity`, `Infernal Pursuit` audited; full pass pending. |
| Masters & Locations (`StandardCardsMasters*`, Waves 12/17/21) | **Pending** | `Black Market Cache`, `Capuchin`, `Fragment`, Wave 17 stealth/intercept audited; full pass pending. |
| Equipment, Allies & Retainers | **Pending** | `Shilmulo Tarot`, `Learjet`, `Bowl of Convergence`, `Feral Hound`, `Corpse Minion`, `Fiorella` audited; `Heart of Nizchetus` queued. |
| Political Actions & Referendums | **Pending** | `Praxis Seizure` / `Crusade` / `Fee Stake` audited; remaining referendums pending. |
| Crypt / Vampires (Groups 1–7) | **Pending** | Groups 1, 5, 6, 7 implemented; stealth/intercept & sample unlocks audited; full wave-by-wave audit pending. |
| Events | **Pending** | Check `"Do not replace until ..."` and once-per-game/turn rules. |
