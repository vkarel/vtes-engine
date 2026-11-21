# VTES Card Requirements Roadmap & Progress Tracker

This document provides a systematic catalog of all requirements found across the 4,149 cards in the primary card pool (`vtes.json`). It serves as an ongoing checklist to guide the incremental implementation of requirement representations and rules engine validation.

---

## 📊 High-Level Status Summary

| Area | Card Count | Data Extracted | Engine Validation | Status |
| :--- | :---: | :---: | :---: | :--- |
| **Costs (Blood, Pool, Conviction)** | 984 | ✅ Yes | ⏳ Pending | Modelled in `Card` / `CardBuilder` |
| **Burn Option** | 51 | ✅ Yes | ⏳ Pending | Modelled in `Card` / `CardBuilder` |
| **Disciplines (Single)** | 652 | ✅ Yes | ⏳ Pending | String registered, `DisciplineLevel` parsed |
| **Disciplines (Multidisc choice)** | 194 | ❌ No | ❌ No | Needs explicit multi-discipline support |
| **Disciplines (Combo)** | 70 | ❌ No | ❌ No | Needs combo requirement representation |
| **Clan Requirements** | 475 | ✅ Registered | ⏳ Pending | Clan registered, needs requirement link |
| **Path Requirements** | 37 | ❌ No | ❌ No | Needs `Path` enum / attribute |
| **Sect Requirements** | ~200+ | ⏳ Partial (Crypt) | ❌ No | Sect on Crypt, not on Library card reqs |
| **Title Requirements** | ~130+ | ⏳ Partial (Crypt) | ❌ No | Title on Crypt, not on Library card reqs |
| **Capacity Requirements** | ~50+ | ⏳ Partial (Crypt) | ❌ No | Capacity on Crypt, not on Library card reqs |
| **Trait Requirements (Black Hand, etc.)** | ~50+ | ❌ No | ❌ No | Trait tags not yet modeled |
| **State Requirements (Ready, Torpor, etc.)** | ~160+ | ❌ No | ❌ No | Minion state predicates not yet modeled |
| **Attachment / Target Requirements** | 462 | ❌ No | ❌ No | Action targeting rules not yet modeled |
| **Timing & Combat Context Requirements** | 683 | ❌ No | ❌ No | Game/combat phase checks not yet modeled |

---

## 1. Card Header & Resource Requirements

### 1.1 Costs & Play Prerequisites
- [x] **Blood Cost** (540 cards): `1` (387), `2` (107), `3` (23), `4` (4), `X` (19)
  - *Implemented in:* `Card.BLOOD_COST`, `CardBuilder.bloodCost()`, `CardImpl.bloodCost()`
  - *Validation needed:* Deduct blood from acting vampire upon play.
- [x] **Pool Cost** (438 cards): `1` (209), `2` (144), `3` (54), `4` (17), `5` (7), `6` (2), `X` (5)
  - *Implemented in:* `Card.POOL_COST`, `CardBuilder.poolCost()`, `CardImpl.poolCost()`
  - *Validation needed:* Deduct pool from acting Methuselah upon play.
- [x] **Conviction Cost** (6 cards): `1` (3), `2` (1), `3` (1), `X` (1)
  - *Implemented in:* `Card.CONVICTION_COST`, `CardBuilder.convictionCost()`, `CardImpl.convictionCost()`
  - *Validation needed:* Deduct conviction counters from Imbued minion.
- [x] **Burn Option** (51 cards)
  - *Implemented in:* `Card.BURN_OPTION`, `CardBuilder.burnOption()`, `CardImpl.burnOption()`
  - *Validation needed:* Discard for 1 blood / recycle mechanics during discard phase.

---

### 1.2 Discipline Requirements
- [x] **Single Discipline Registration** (652 cards):
  - *Current state:* Extracted into `.disciplines("...")` string; basic/superior level parsed via `DisciplineHelper`.
  - [ ] *Engine validation:* Verify actor has discipline at required level (`basic` vs `superior`).
- [ ] **Multi-discipline Option (`multidisc: true`)** (194 cards):
  - *Description:* Card displays multiple discipline icons separated by `/` (e.g. `[ani/for]`, `[aus/cel/tha]`). The acting minion needs only *one* of the specified disciplines.
  - *Task:* Track discipline alternatives so player can select which mode to invoke.
- [ ] **Combo Disciplines (`combo: true`)** (70 cards):
  - *Description:* Card requires possessing *both* disciplines simultaneously (e.g. `[cel & pot]`, `[for & pre]`).
  - *Task:* Enforce simultaneous dual-discipline requirement.
- [ ] **Special Disciplines & Virtues**:
  - Flight (`fli`)
  - Maleficia (`mal`), Striga (`str`)
  - Imbued Virtues: *Defense, Innocence, Judgment, Martyrdom, Redress, Vengeance, Vision*.

---

### 1.3 Clan Requirements
- [x] **Clan Attribute on Library Cards** (475 cards):
  - *Current state:* `.clan("...")` populated on generated card classes.
  - Top clans: Ravnos (33), Banu Haqim (31), Giovanni (28), Ministry (27), Tremere (22), Gangrel (19), Tzimisce (19), Salubri (17).
  - Multi-clan cards (10): e.g. `Brujah / Brujah antitribu`, `Tremere / Tremere antitribu`.
- [ ] *Engine validation:* Verify acting minion matches the required clan (or any clan in multi-clan set).

---

### 1.4 Path of Enlightenment (`path`)
- [ ] **Path Representation** (37 cards):
  - Path of Caine (12 cards)
  - Path of Death and the Soul (10 cards)
  - Path of Cathari (9 cards)
  - Path of Power and the Inner Voice (6 cards)
  - *Task:* Add `Path` enum and `path` attribute to `Card` / `CardBuilder`.

---

## 2. Minion Identity Requirements (Actor / Initiator)

Requirements stated in card text that constrain who can play or execute the card:

### 2.1 Sect Requirements (~200+ cards)
- [ ] **Anarch** (79 cards): *"Requires an Anarch"*, *"Requires a ready Anarch"*
- [ ] **Sabbat** (58 cards): *"Requires a Sabbat vampire"*, *"Requires a ready Sabbat vampire"*
- [ ] **Laibon** (36 cards): *"Requires a Laibon"*, *"Requires a ready Laibon"*
- [ ] **Camarilla** (31 cards): *"Requires a Camarilla vampire"*, *"Requires a ready Camarilla vampire"*
- [ ] **Independent** (4 cards): *"Requires an Independent vampire"*
- [ ] **Inverted / Negative Sect**: *"Requires a non-Camarilla"*, *"Requires a non-Sabbat"*, *"Requires a non-Anarch"*

### 2.2 Title & Political Rank Requirements (~130+ cards)
- [ ] **Specific Titles**:
  - Prince (22 cards)
  - Justicar (26 cards)
  - Archbishop (17 cards)
  - Cardinal (22 cards)
  - Regent (22 cards)
  - Priscus (14 cards)
  - Inner Circle (11 cards)
  - Baron (9 cards)
  - Magaji (4 cards)
  - Primogen (4 cards)
- [ ] **Composite Title Clauses**:
  - *"Requires a Prince or Justicar"* (common Camarilla clause)
  - *"Requires an Archbishop, Priscus, Cardinal or Regent"* (common Sabbat clause)
  - *"Requires a Justicar or Inner Circle member"*
- [ ] **General Title Status**:
  - *"Requires a titled vampire"* (24 cards)
  - *"Requires a titled Sabbat vampire"* (5 cards)
  - *"Requires a non-titled vampire"* (4 cards)

### 2.3 Capacity & Age Requirements (~50+ cards)
- [ ] **Capacity Thresholds**:
  - High capacity: *"capacity 8 or more"* (10), *"capacity 7 or more"*, *"capacity 6 or more"*, *"capacity 5 or more"*
  - Low capacity: *"capacity 4 or less"* (6), *"capacity 6 or less"* (5), *"capacity 3 or less"* (3), *"capacity 2 or less"* (3)
  - Compound: *"Requires an Anarch with capacity 5 or more"* (6)
- [ ] **Relative Capacity / Age**:
  - *"Younger vampire"* / *"Older vampire"*
  - *"Younger than the acting vampire"*

### 2.4 Faction Markers & Biological Traits
- [ ] **Black Hand** (17 cards): *"Requires a Black Hand vampire"*
- [ ] **Infernal** (14 cards): *"Requires an infernal vampire"*
- [ ] **Seraph** (11 cards): *"Requires a Seraph"*
- [ ] **Red List** (5 cards) / **Non-Red List**: *"Requires a Red List vampire"*, *"Requires a non-Red List vampire"*
- [ ] **Non-Sterile** (14 cards): Required for *The Embrace*, *Creation Rites*, *Third Tradition: Progeny*, etc.
- [ ] **Archetypes**: Caitiff, Abomination, Slave Gargoyle, Blood Brother circle.

---

## 3. Minion State & Position Requirements

- [ ] **Ready Minion** (130 cards): *"Requires a ready vampire / minion"* (default rule for actions, political actions, recruitment)
- [ ] **Locked / Tapped** (15 cards): *"Usable only by a locked vampire"*, *"Requires an untapped vampire"*
- [ ] **In Torpor** (15 cards): *"Usable by a vampire in torpor"*, *"Requires a vampire in torpor"*
- [ ] **Being Burned** (6 cards): *"Usable by a vampire being burned"*
- [ ] **Blood / Life Levels**: *"with at least 2 blood"*, *"with no blood"*
- [ ] **Minion Role in Interaction**:
  - Acting minion
  - Blocking minion
  - Defending minion / reacting minion
  - *"By a ready vampire other than the acting minion"*

---

## 4. Target & Attachment Requirements (462 cards)

Validating target selection for `"Put this card on ..."` / `"Play on ..."`:
- [ ] **Target Clan / Sect Match**: e.g., *"Put this card on a Toreador"*, *"Put this card on a Laibon"*
- [ ] **Target Capacity Filter**: e.g., *"Put this card on a vampire with capacity above 6"*
- [ ] **Controller Filter**: *"on a vampire you control"*, *"controlled by another Methuselah"*
- [ ] **Card Type Target**: Minion, unique location, equipment, retainer, ally.

---

## 5. Timing, Phase & Combat Step Requirements (683 cards)

Contextual prerequisites for `"Usable only ..."` / `"Only usable ..."`:

### 5.1 Combat Phase & Range
- [ ] **Before range is determined** (67 cards)
- [ ] **At long range** (21 cards)
- [ ] **At close range** (14 cards)
- [ ] **Combat resolution**: To end combat (17 cards), To continue combat (18 cards)
- [ ] **Strike declaration**: Before strikes are chosen, before resolution of a gun's strike
- [ ] **After combat** (9 cards)

### 5.2 Action Steps & Situational Triggers
- [ ] **Announcement**: *"As the action is announced"* (31 cards), *"When the action is announced"* (8 cards)
- [ ] **Action Context**:
  - *"During a bleed action"* (39 cards)
  - *"During a political action / polling step / referendum"* (45 cards)
  - *"During an action directed at you (or a card you control)"* (7 cards)
- [ ] **Block Interaction**: *"If a minion attempts to block"* (10 cards), *"When a block is declared"*
- [ ] **Action Resolution**: *"After resolution of a successful action"* (7 cards), *"After resolution of a political action whose referendum passed"*

### 5.3 Frequency & Replacement
- [ ] **Frequency limits**: *"Once each combat"*, *"Once per turn"*
- [ ] **Delayed replacement**: *"Do not replace until after combat"* (9 cards), *"Do not replace until after this action"* (5 cards)

---

## 6. Recommended Engine Architecture

### Proposed `Requirement` Pattern
```java
@FunctionalInterface
public interface Requirement {
    boolean isSatisfied(GameContext context);

    default Requirement and(Requirement other) {
        return ctx -> this.isSatisfied(ctx) && other.isSatisfied(ctx);
    }

    default Requirement or(Requirement other) {
        return ctx -> this.isSatisfied(ctx) || other.isSatisfied(ctx);
    }

    default Requirement negate() {
        return ctx -> !this.isSatisfied(ctx);
    }
}
```

### Proposed Domain Enums / Predicates & Two-Phase Action Checks
All card and action requirements map onto two distinct evaluation methods on `GameActionDefinition`:
- **`isAssignable(Game game, View subject)`**: Static/structural eligibility evaluated when assigning actions to a `View` (on initialization, entry to play, attachment, attribute/effect updates, and `reconcile()`). Covers:
  - Card/Entity identity (`isCrypt()`, `isVampire()`, `isImbued()`, `PLAYER`)
  - Clan, Sect, Title, Path, Capacity thresholds (§1.3–2.3)
  - Discipline presence/level (§1.2) and trait tags (§2.4)
- **`isUsable(Game game, View subject)`**: Dynamic state eligibility evaluated via `View.usableGameActions()` in the live game state. Covers:
  - Phase & timing windows (§5)
  - Region & minion state: `READY`, `UNCONTROLLED`, `TORPOR`, `!isLocked()`, `!isContested()` (§3)
  - Resource availability: transfers, pool, blood, conviction (§1.1)

1. `ActorRequirements`:
   - `DisciplineRequirement(discipline, level)`
   - `ClanRequirement(clans)`
   - `SectRequirement(sects)`
   - `TitleRequirement(titles)`
   - `CapacityRequirement(operator, value)`
   - `StateRequirement(READY | LOCKED | TORPOR | BURNING)`
2. `TargetRequirements`:
   - `TargetMatch(predicate)`
3. `TimingRequirements`:
   - `PhaseRequirement(phase, step)`
   - `RangeRequirement(CLOSE | LONG)`
