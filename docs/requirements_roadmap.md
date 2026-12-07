# VTES Card Requirements Roadmap & Progress Tracker

This document catalogs the requirements found across the VTES card pool (`vtes.json`) and tracks their modeling and validation status across the **4,212 cards** currently registered in `StandardCards`.

---

## High-Level Status Summary

| Area | Card / Usage Count | Data Extracted | Engine Validation | Status |
| :--- | :---: | :---: | :---: | :--- |
| **Costs (Blood, Pool, Conviction)** | 541 / 449 / 6 | ✅ Yes | ⏳ Partial | `canPayBlood` (978), `canPayPool` (449), `canPayConviction` (20) usability predicates plus `CardCostCalculator` / `PAY_COST` play-time blood & pool deduction (incl. `CostModifier`s, alternate cost sources, and ally blood-paid-with-life) wired; Imbued Conviction deduction pending |
| **Master Phase Actions** | 475 `.master()` / 39 `.masterOutOfTurn()` | ✅ Yes | ✅ Yes | Game init (`1`), `MASTER` phase-end reset to `1`, play-time deduction (`initGameAction`), baseline usability & `GameView.newGameAction` guard |
| **Burn Option** | 51 | ✅ Yes | ✅ Yes | All 51 cards registered with `.burnOption()` + `BURN_OPTION_DISCARD` (unlock-phase once-per-unlock discard & replace, including ready-minion clan/sect/title/trait eligibility) |
| **Disciplines (Single)** | 2,739 `.disciplines()` | ✅ Yes | ✅ Yes | Full `Disciplines` / `DisciplineHelper` incl. Flight/Maleficia/Striga & 7 Imbued Virtues; `hasDiscipline` (1,086), `hasSuperiorDiscipline` (756) effect-aware |
| **Disciplines (Multidisc choice)** | Multi-action entries / 24 `hasAny*` | ✅ Yes | ⏳ Partial | `hasAnyDiscipline` (24), `hasAnySuperiorDiscipline` (24), multi-action `.gameAction(...)`, and `Attributes.EFFECT_LEVEL` implemented; interactive mode choice & evaluators pending |
| **Disciplines (Combo)** | 111 / 75 | ✅ Yes | ✅ Yes | `hasAllDisciplines` (111) and `hasAllSuperiorDisciplines` (75) wired on cards |
| **Clan Requirements** | 2,307 `.clan()` | ✅ Yes | ✅ Yes | `hasClan` (518), `hasAnyClan` (9), `hasNotClan` (1) wired on cards |
| **Path Requirements** | 60 vampire `.path()` | ✅ Yes | ✅ Yes | `Card.PATH` / `CardBuilder.path(...)`; `hasPath` (68), `hasAnyPath` implemented (String-based) |
| **Sect Requirements** | 1,802 `.sect()` | ✅ Yes | ✅ Yes | `Sect` enum + `hasSect` (323), `hasAnySect` (4), `hasNotSect` (8) wired on cards |
| **Title Requirements** | 454 `.title()` | ✅ Yes | ✅ Yes | `Title` enum + `hasTitle` (24), `hasAnyTitle` (50), `isTitled` (19), `isNonTitled` (4) wired on cards |
| **Capacity Requirements** | 1,837 `.capacity()` | ✅ Yes | ✅ Yes | `hasMinCapacity` (38), `hasMaxCapacity` (2), and relative age/capacity comparisons (e.g., `Algirdas`, `Azucena`) implemented |
| **Trait Requirements (Black Hand, etc.)** | Library reqs + crypt traits wired | ✅ Yes | ✅ Yes | `hasTrait` (9), `isBlackHand` (17), `isSeraph` (11), `isInfernal` (23), `isRedList` (5), `isNonSterile` (14) predicates wired and populated across `StandardCardsVampiresGroup1..7` (`64` Black Hand, `10` Seraph, `24` Infernal, `22` Red List, `42` Sterile, `34` Scarce, `50` Blood Cursed) |
| **State Requirements (Ready, Torpor, etc.)** | 1,643 ready&unlocked / 1,549 ready | ✅ Yes | ✅ Yes | `inRegion`, `isReady`, `isLocked`, `isUnlocked`, `isInTorpor`, `isReadyAndUnlocked`, `controlsMinionMatching` (218), `controlsMinionsMatching` (1), action-role predicates, and `CombatView.isBeingBurned` / pending-region-change reactions implemented |
| **Attachment / Target Requirements** | 21 Discipline Masters + influence + 2-Player | ✅ Yes | ✅ Yes | `GameActionArgument.validator` wired across Discipline Masters, influence actions, and First Blood / 2-Player target clan, sect, capacity, controller, and card-type filters |
| **Timing & Combat Context Requirements** | 1,859 `inPhase`, 39 `.masterOutOfTurn()`, `CANCEL_WINDOW`, Combat & Referendums | ✅ Yes | ✅ Yes | `inPhase`, `inAnyPhase`, `inWindow`, `isActivePlayer`, `hasPriority`, `currentActionType`, `currentActionByOtherPlayer`, action-context/impulse/once-per-action/turn/combat predicates, delayed card replacements (`DELAYED_REPLACEMENTS`, `DELAYED_ACTION_REPLACEMENTS`), combat step/range/maneuver/strike/prevention/press state machine, and political referendum/polling implemented |

---

## 1. Card Header & Resource Requirements

### 1.1 Costs & Play Prerequisites
- [x] **Blood Cost** (541 `.bloodCost(...)` definitions in `StandardCards*`):
  - *Modelled in:* `Card.BLOOD_COST`, `CardBuilder.bloodCost()`, `CardRequirements.canPayBlood(int)` (978 usages).
  - [x] *Usability validation:* `CardRequirements.canPayBlood(int)` wired into card usability checks.
  - [x] *Play-time deduction:* Deduct blood from acting vampire upon play (`CardCostCalculator` / `PAY_COST`).
- [x] **Pool Cost** (449 `.poolCost(...)` definitions in `StandardCards*`):
  - *Modelled in:* `Card.POOL_COST`, `CardBuilder.poolCost()`, `CardRequirements.canPayPool(int)` (449 usages).
  - [x] *Usability validation:* `CardRequirements.canPayPool(int)` wired into card usability checks.
  - [x] *Play-time deduction:* Deduct pool from acting Methuselah upon play (`CardCostCalculator` / `PAY_COST`).
- [x] **Conviction Cost** (6 `.convictionCost(...)` definitions in `StandardCards*`):
  - *Modelled in:* `Card.CONVICTION_COST`, `CardBuilder.convictionCost()`, `CardRequirements.canPayConviction(int)` (20 usages).
  - [x] *Usability validation:* `CardRequirements.canPayConviction(int)` wired into Imbued usability checks.
  - [ ] *Play-time deduction:* Deduct conviction counters from Imbued minion upon play.
- [x] **Burn Option** (51 `.burnOption()` cards):
  - *Modelled in:* `Card.BURN_OPTION`, `CardBuilder.burnOption()`.
  - [x] *Engine mechanics:* Unlock-phase discard & replace (`StandardGameActions.BURN_OPTION_DISCARD`, `BURN_OPTION_USED_UNLOCK` reset in `StandardTriggers`, and `hasNoEligibleMinionForBurnOption` clan/sect/title/trait validation).

---

### 1.2 Discipline Requirements
- [x] **Single Discipline Registration & Validation** (2,739 `.disciplines(...)` definitions):
  - Parsed via `DisciplineHelper` / `Disciplines`; `CardRequirements.hasDiscipline` (1,086 usages) and `hasSuperiorDiscipline` (756 usages) evaluate through `View.enumValue(...)`, automatically incorporating ongoing `AttributeEffect` grants.
- [x] **Multi-discipline Option Modeling** (`hasAnyDiscipline` 24 / `hasAnySuperiorDiscipline` 24, multi-action `.gameAction(...)` definitions, `Attributes.EFFECT_LEVEL`):
  - [ ] *Interactive choice:* Player prompt/selection of which discipline or inferior/superior mode to invoke when playing cards that have not yet wired full evaluators.
- [x] **Combo Disciplines** (`hasAllDisciplines` 111 / `hasAllSuperiorDisciplines` 75):
  - Simultaneous multi-discipline checks enforced via `CardRequirements.hasAllDisciplines(...)` and `hasAllSuperiorDisciplines(...)`.
- [x] **Special Disciplines & Virtues**:
  - Flight (`fli`), Maleficia (`mal`), Striga (`str`), and all seven Imbued Virtues (*Defense, Innocence, Judgment, Martyrdom, Redemption, Vengeance, Vision*) registered in `Disciplines` and `DisciplineHelper`.

---

### 1.3 Clan Requirements
- [x] **Clan Attribute & Engine Validation** (2,307 `.clan(...)` definitions across crypt & library):
  - [x] `CardRequirements.hasClan` (518 usages), `hasAnyClan` (9 usages), and `hasNotClan` (1 usage) wired across library card definitions and evaluated through `View.value(Attributes.CLAN)`.

---

### 1.4 Path of Enlightenment (`path`)
- [x] **Path Modeling & Validation** (60 vampire cards with `.path(...)`):
  - `Card.PATH` and `CardBuilder.path(String)` / `withPath(String)` populated on crypt cards; validated via `CardRequirements.hasPath` (68 usages) and `hasAnyPath`.
  - [ ] *Optional refinement:* Replace raw String path constants with a dedicated `Path` enum if stronger typing is needed.

---

### 1.5 Master Phase Actions & Play-Time Guard
- [x] **Starting & Phase-End Refill**: `Constants.MASTER_PHASE_ACTIONS = 1` assigned to every player in `GameEventHandler.handleGameInit`, and reset to `1` for `ACTIVE_PLAYER` whenever `Phase.MASTER` ends in `GameView.setPhase(Phase)` (with `// AGENT:` note for future trigger-mechanism migration).
- [x] **Play-Time Deduction & In-Flight Region**: Opening a `GameActionType.MASTER` action for a card in `Region.HAND` moves the card to `Region.AS_IS_PLAYED` and deducts `1` from `player.masterActions()` in `GameActionView.initGameAction()`.
- [x] **Normal & Out-of-Turn Master Baseline Usability**: `GameActionDefinitionBuilder.master()` enforces `inPhase(Phase.MASTER)`, `isActivePlayer()`, and `hasMasterAction()`; `.masterOutOfTurn()` (39 cards in `StandardCardsMasters` + `StandardGameActions.suddenReversal()`) keeps `GameActionType.MASTER` and enforces `not(isActivePlayer())`, `hasPriority()`, and `hasMasterAction()`.
- [x] **Generalized Play Guard (`GameView.newGameAction`)**: Rejects non-assignable, non-usable, or unowned hand-card actions across all action types with `EngineInvalidArgumentException` before entity registration.

---

## 2. Minion Identity Requirements (Actor / Initiator)

### 2.1 Sect Requirements
- [x] **Camarilla, Sabbat, Anarch, Laibon, Independent & Negations**:
  - `Sect` enum and `CardRequirements.hasSect` (323), `hasAnySect` (4), and `hasNotSect` (8) implemented and wired across library card definitions via `View.enumValue(Attributes.SECT, Sect.class)`.

### 2.2 Title & Political Rank Requirements
- [x] **Specific Titles, Composite Clauses & General Title Status**:
  - `Title` enum and `CardRequirements.hasTitle` (24), `hasAnyTitle` (50), `isTitled` (19), and `isNonTitled` (4) implemented and wired across library card definitions via `View.enumValue(Attributes.TITLE, Title.class)`.

### 2.3 Capacity & Age Requirements
- [x] **Capacity Thresholds**: `CardRequirements.hasMinCapacity` (38) and `CardRequirements.hasMaxCapacity` (2) implemented and wired via `View.integerValue(Attributes.CAPACITY, 0)`.
- [x] **Relative Capacity / Age**: *"Younger vampire"* / *"Older vampire"* / *"Younger than the acting vampire"* (implemented in card conditions and modifiers such as `Algirdas` and `Azucena`).

### 2.4 Faction Markers & Biological Traits
- [x] **Requirement Predicates on Library Cards**: `CardRequirements.hasTrait` (9), `isBlackHand` (17), `isSeraph` (11), `isInfernal` (23), `isRedList` (5), and `isNonSterile` (14) implemented and wired on library card actions.
- [x] **Crypt Card Trait Population**: Populated `blackHand`, `seraph`, `infernal`, `redList`, `sterile`, `scarce`, and `bloodCursed` across `StandardCardsVampiresGroup1..7`.
- [ ] **Archetypes**: Caitiff, Abomination, Slave Gargoyle, Blood Brother circle.

---

## 3. Minion State & Position Requirements

- [x] **Ready & Unlocked**: `CardRequirements.isReady` (1,549 usages), `CardRequirements.isReadyAndUnlocked` (1,643 usages), `CardRequirements.isUnlocked` (5 usages).
- [x] **Locked / Tapped**: `CardRequirements.isLocked` (33 usages).
- [x] **In Torpor**: `CardRequirements.isInTorpor` (8 usages).
- [x] **Controlled-Minion Queries (for Player-scoped / Master cards)**: `CardRequirements.controlsMinionMatching` (218 usages) and `controlsMinionsMatching` (1 usage).
- [x] **Being Burned**: *"Usable by a vampire being burned"* / *"when a minion is being burned"* (`CombatView.isBeingBurned` + `PendingRegionChange`, wired on `Ashes to Ashes`, `Orgy of Blood`, `Consume the Dead`, and `Ritual of the Bitter Rose`).
- [ ] **Minimum Life / Exact Conditional Blood Checks**: *"with at least X blood"* / *"with no blood"* beyond play cost predicates.
- [x] **Minion Role in Interaction**: Implemented `isActingMinion`, `isBlockingMinion`, `hasBlockingMinion`, `hasNoBlockingMinion`, `isCurrentBlockingPlayer`, `canDeclareBlock`, `canGainStealth`, and `canGainIntercept` in `CardRequirements` *(other-than-acting / specific card-level variants remain incremental)*.

---

## 4. Target & Attachment Requirements

- [x] **Target Validation Foundation**: `GameActionArgument.validator(...)` implemented and active on `StandardGameActions.disciplineMaster` (`TARGET_MINION` validates vampire without superior discipline) and `influenceTo` / `influenceFrom` amount validation.
- [x] **Target Clan / Sect Match**: e.g., *"Put this card on a Toreador"*, *"Put this card on a Sabbat vampire"*.
- [x] **Target Capacity Filter**: e.g., *"Put this card on a vampire with capacity above 6"*.
- [x] **Controller Filter**: *"on a vampire you control"*, *"controlled by another Methuselah"*.
- [x] **Card Type Target**: Minion, unique location, equipment, retainer, ally.

---

## 5. Timing, Phase & Combat Step Requirements

### 5.0 Turn Phase, Priority & Cancel Window
- [x] **Turn Phase Timing**: `CardRequirements.inPhase` (1,344 `Phase.MINION`, 515 `Phase.MASTER`) and `CardRequirements.inAnyPhase`.
- [x] **Active Player, Priority & Cancel Stack Checks**: `CardRequirements.isActivePlayer`, `hasPriority`, `hasMasterAction` / `hasMasterActions`, `inWindow`, `currentActionType`, `currentActionByOtherPlayer`, and `.masterOutOfTurn()` (39 cards + Sudden Reversal in `CANCEL_WINDOW`).

### 5.1 Combat Phase & Range
- [x] **Before range is determined** (`CombatStep.BEFORE_RANGE`)
- [x] **At long range** / **At close range** (`CombatStep.DETERMINE_RANGE`, `CombatRange`)
- [x] **Combat resolution**: To end combat / To continue combat (`CombatStep.PRESS`, `PressGrant`)
- [x] **Strike declaration**: Before strikes are chosen, strike resolution & damage prevention (`CombatStep.BEFORE_STRIKES`, `CHOOSE_STRIKES`, `RESOLVE_STRIKES`, `DAMAGE_RESOLUTION`)
- [x] **After combat** (`CombatStep.END` / post-combat cleanup)

### 5.2 Action Steps & Situational Triggers
- [ ] **Announcement**: *"As the action is announced"* (31 cards), *"When the action is announced"* (8 cards) *(general `ActionState.DECLARED`/`SELECT_BLOCKERS` window predicates exist; card-specific announcement wiring remains incremental)*
- [x] **Action Context**: `ActionKind` + `ActionView` with `hasActiveAction`, `inActionState`, `isActionKind`/`isBleedAction`/`isHuntAction`/`isPoliticalAction`/`isRescueAction`/`isDiablerieAction`, `isDirectedAction`/`isUndirectedAction`, `isDirectedAtController`, `hasImpulse`, `notPlayedModifierInAction`/`notPlayedReactionInAction`, and full political polling/referendum resolution
- [x] **Block Interaction**: `canDeclareBlock`, `canGainStealth`, `canGainIntercept`, `ActionView.isBlockingForbidden`, and `BlockRestrictionPredicate` + `DeclareBlock`/`CeaseBlock`/`DeclineBlocks`/`DeclareBlocked`/`PassActionImpulse`
- [x] **Action Resolution**: `ActionResolutionTiming` (`ON_SUCCESS`, `ON_FAILURE`, `ON_BLOCKED`, `ON_FAILED_UNBLOCKED`, `ALWAYS`) and `ActionResolutionEffect` executed via `ResolveActionEvent`

### 5.3 Frequency & Replacement
- [x] **Frequency limits**: *"Once each combat"*, *"Once per turn"*, *"Once per action"* (serialized via round/combat/action ID trackers on `View`)
- [x] **Delayed replacement**: *"Do not replace until after combat"* / *"Do not replace until after this action"* (`DELAYED_REPLACEMENTS`, `DELAYED_ACTION_REPLACEMENTS`)

---

## 6. Implemented Engine Architecture

### Composable Requirement Predicates (`CardRequirements`)
All card and action constraints are authored as composable `BiPredicate<Game, View>` combinators (`allOf`, `anyOf`, `not`) grouped by concern:
- **Identity**: `isPlayer`, `isMinion`, `isCrypt`, `isVampire`, `isImbued`, `isAlly`, `controlsMinionMatching`, `controlsMinionsMatching`.
- **Disciplines & Traits**: `hasDiscipline`, `hasSuperiorDiscipline`, `hasAnyDiscipline`, `hasAnySuperiorDiscipline`, `hasAllDisciplines`, `hasAllSuperiorDisciplines`, `hasClan`, `hasAnyClan`, `hasNotClan`, `hasPath`, `hasAnyPath`, `hasSect`, `hasAnySect`, `hasNotSect`, `hasTitle`, `hasAnyTitle`, `isTitled`, `isNonTitled`, `hasMinCapacity`, `hasMaxCapacity`, `hasTrait`, `isBlackHand`, `isSeraph`, `isInfernal`, `isRedList`, `isNonSterile`.
- **State, Resources & Timing**: `inRegion`, `isReady`, `isInTorpor`, `isLocked`, `isUnlocked`, `isReadyAndUnlocked`, `canPayBlood`, `canPayPool`, `canPayConviction`, `inPhase`, `inAnyPhase`, `inWindow`, `isActivePlayer`, `hasPriority`, `hasMasterAction`, `hasMasterActions`, `currentActionType`, `currentActionByOtherPlayer`.
- **Action Context, Roles & Stealth/Intercept**: `hasActiveAction`, `inActionState`, `isActionKind`, `isBleedAction`, `isHuntAction`, `isPoliticalAction`, `isRescueAction`, `isDiablerieAction`, `isDirectedAction`, `isUndirectedAction`, `isDirectedAtController`, `hasImpulse`, `isActingMinion`, `isBlockingMinion`, `hasBlockingMinion`, `hasNoBlockingMinion`, `isCurrentBlockingPlayer`, `canDeclareBlock`, `canGainStealth`, `canGainIntercept`, `notPlayedModifierInAction`, `notPlayedReactionInAction`.

### Two-Phase Checks & Guard Enforcement
Every `GameActionDefinition` built with `GameActionDefinitionBuilder` separates:
- **`isAssignable(Game game, View subject)`**: Evaluates structural eligibility when assigning self/provided actions to a `View`'s `GameActionMap` (during initialization, region entry, attachment, attribute/effect mutations, and `reconcile()`).
- **`isUsable(Game game, View subject)`**: Evaluates live game state (prepending baseline Master/Out-of-Turn Master usability and `MODIFIER`/`REACTION` impulse/role/once-per-action usability automatically in `GameActionDefinitionBuilder.build()`), filtered by `View.usableGameActions()` and enforced fail-fast in `GameView.newGameAction(ChooseGameAction)` before creating an action entity.

### Effect-Aware Resolution & Planned Extensions
- **Effect-Aware Attributes**: `CardRequirements` queries `View.value`, `View.integerValue`, and `View.enumValue` rather than raw `Entity` strings, so ongoing `AttributeEffect`s (`NumericAttributeEffect`, `EnumAttributeEffect`, `ConditionalActionAttributeEffect`, optionally scoped by host `condition` and `Attributes.EFFECT_LEVEL`) immediately influence assignability, usability, and live action math (`stealth`, `intercept`, `bleedAmount`, `huntAmount`).
- **Next Architectural Extensions**:
  1. Implement remaining non-First-Blood / non-2-Player library card effects (`1,939` stubbed library cards).
  2. Wire Imbued Conviction play-time deduction, Burn Option discard-phase mechanics, and *"usable by a vampire being burned"* reactions.
  3. Populate crypt card trait markers (`blackHand`, `seraph`, `infernal`, `redList`, `sterile`) across non-2-Player crypt cards.
