# Combat Design

## 1. Overview & Architectural Invariants

This document specifies the design of Vampire: The Eternal Struggle (VTES) **Combat** in `vtes-engine`. It covers combat triggered by a successful block or an enter-combat action (such as *Bum's Rush*), action-to-combat carryover effects (such as *Spirit's Touch* `[AUS]`), multi-round combat execution, optional vs. mandatory maneuvers and presses, strikes and strike restrictions, dynamic weapon strikes, First Strike vs. normal strike vs. Strike: Combat Ends priority, damage attribution (`MINION`, `RETAINER`, `CARD` / environmental), normal vs. aggravated damage resolution and prevention, and phased implementation batches.

Key architectural invariants aligned with [AGENTS.md](../AGENTS.md):
- **Entity-Attribute Serialization**: All active combat state, round counters, declared strikes, pending damage packets, carryover effects, and per-round/per-combat usage trackers live strictly in `Entity` attributes ([Entity.java](../src/main/java/net/vekn/vtes/model/Entity.java)) so `Game.toJson()` / `Game.Builder.fromJson()` and `Game.reconcile()` are lossless at any combat step.
- **ID-Only Static References**: References to `CombatEffectDefinition`, `WeaponDefinition`, `Card`, `GameActionDefinition`, and entities are persisted strictly as UUIDs or string IDs and rebound in `View.reconcile()` without mutating entity state.
- **Strict View Attribute Contract**: `CombatView` and `CombatEffectView` enforce the mandatory (`mandatory*`), defaulted (`optional*(attr, default)`), and optional (`optional*(attr)`) attribute separation in their `Builder.build()` and accessors.
- **Composition & Fluent Builders**: No `get`/`set` prefixes on view accessors; weapon and combat effect behaviors are composed via small functional interfaces (`StrikeDefinition`, `ManeuverGrant`, `PressGrant`, `StrikeRestrictionPredicate`, `DamagePreventionSpec`, `CombatStepHook`).

---

## 2. Combat Entry Points & Action-to-Combat Handoff

Combat starts from three well-defined entry points:

| Entry Point | Trigger Condition | Acting Minion | Defending Minion | Reference |
| --- | --- | --- | --- | --- |
| **Successful Block** | `ActionView` reaches `ActionState.RESOLVING` with `ActionOutcome.BLOCKED` | Action's `actingMinion()` | Action's `blockingMinion()` | `handleResolveAction` in [GameEventHandler.java](../src/main/java/net/vekn/vtes/events/GameEventHandler.java) |
| **Enter-Combat Action** | Enter-combat action (*Bum's Rush* `100266`, *Ambush*, etc.) resolves with `ActionOutcome.SUCCESSFUL` | Action's `actingMinion()` | Chosen `targetMinion()` | `ActionDefinition.resolve` |
| **Chained Combat** | End-of-combat replacement effect (*Psyche!*, *Telepathic Tracking*) starts a new combat at `END_OF_COMBAT` | Previous combat's acting minion (same roles) | Previous combat's defending minion | `CombatView.createChainedCombat` |

### 2.1 Action-to-Combat Carryover Promotion

Some action modifiers, reactions, and actions grant effects **in the resulting combat** whose lifetime extends for the whole combat or until used—even after the parent `ActionView` and its `ActionEffectView`s are cleaned up:

- **Example 1 — *Spirit's Touch* (`101850`, `[AUS]`)**: Played during `ActionState.BLOCK_ATTEMPT` or reaction window. Grants `+1 intercept` while attempting to block, plus *"an optional maneuver in the resulting combat"* usable **once in any round of combat** (not lost if unused in round 1). If the block fails (`BLOCKED` is not reached), no combat starts and the unused carryover is discarded with the action effect.
- **Example 2 — *Bum's Rush* (`100266`)**: Successful directed enter-combat action granting the acting minion an optional press usable once during the resulting combat.
- **Contrast with Combat Cards**: Most combat cards grant effects scoped to the **current round** (`CombatEffectDuration.ROUND`, e.g., *Torn Signpost*, *Dodge*, *Blur*), while specific combat cards persist for the whole combat (`CombatEffectDuration.COMBAT`, e.g., *Carrion Crows*, *Aid from Bats*, *Dragon's Breath Rounds*).

To preserve carryover effects cleanly across `ActionView` cleanup, [ActionDefinition.java](../src/main/java/net/vekn/vtes/effects/ActionDefinition.java) and [ActionEffectDefinition.java](../src/main/java/net/vekn/vtes/effects/ActionEffectDefinition.java) expose `List<CombatCarryoverSpec> combatCarryovers()`:

```text
CombatCarryoverSpec {
    CombatCarryoverTiming timing;     // ON_BLOCKED | ON_ENTER_COMBAT | ANY_COMBAT
    CarryoverTarget target;           // ACTING_MINION | DEFENDING_MINION | EFFECT_SUBJECT
    String combatEffectDefinitionId;  // Static CombatEffectDefinition ID
}
```

Inside `GameEventHandler.handleResolveAction`:
1. If `outcome == ActionOutcome.SUCCESSFUL`, invoke `action.definition().resolve(game, action)` (an enter-combat action like *Bum's Rush* calls `CombatView.createFromAction(game, action)` which opens combat and marks `Attributes.CURRENT_COMBAT`).
2. Execute matching `ActionResolutionEffect`s.
3. If `outcome == ActionOutcome.BLOCKED`, invoke `CombatView.createFromBlockedAction(game, action)` to instantiate `CombatView` between `actingMinion` and `blockingMinion`.
4. **Carryover Promotion**: If `game.view().currentCombat()` is present (either created by `BLOCKED` or by an enter-combat `ActionDefinition`), inspect `action.definition().combatCarryovers()` and each attached `ActionEffectView.definition().combatCarryovers()`. For every matching spec, resolve the bound target minion (`ACTING_MINION`, `DEFENDING_MINION`, or `effectView.subjectId()`) and materialize a `CombatEffectView` attached to the new `CombatView` (`USES_REMAINING`, `DURATION = UNTIL_USED` or `COMBAT`, preserving `SOURCE_CARD` reference).
5. **Suspend Parent Action (`ActionState.IN_COMBAT`)**: Because combat has started, transition `action` into `ActionState.IN_COMBAT` (`Attributes.ACTION` on `CombatView` points back to `action`), leaving `action` and its remaining `ActionEffectView`s suspended rather than cleaning them up prematurely. Transition `GameView.currentWindow()` to `GameWindow.COMBAT_BEFORE_RANGE`.

### 2.2 Suspended Parent `ActionView` (`ActionState.IN_COMBAT`) & Resumption

Keeping the parent `ActionView` suspended in `ActionState.IN_COMBAT` (in [ActionState.java](../src/main/java/net/vekn/vtes/enums/ActionState.java)) preserves full action context across combat—both for blocked actions whose cards allow continuing unblocked and for post-combat action resolution:

- **Resuming Unblocked via Combat Effects (e.g., *Form of the Mist*, `[PRO]`)**:
  - When a card like *Form of the Mist* resolves its `COMBAT_ENDS` strike and the acting vampire pays the required blood (e.g., 1 blood), it sets `CONTINUE_ACTION_AFTER_COMBAT = true` on `CombatView`.
  - When `END_OF_COMBAT` completes (after `ChangeMinionRegionEvent`s are scheduled and `CombatView` / `CombatEffectView`s are cleaned up):
    - If `CONTINUE_ACTION_AFTER_COMBAT == true` and the acting minion remains in `Region.READY` (neither going to torpor nor burned), the engine clears `BLOCKING_MINION` and `ACTION_OUTCOME` on the suspended `ActionView`, clears `CURRENT_COMBAT`, and resumes the `ActionView` in `ActionState.BLOCKS_DECLINED` (`IMPULSE_PLAYER = actingPlayer`, `CONSECUTIVE_PASSES = 0`). The action proceeds as unblocked (allowing post-decline modifiers such as *Conditioning*, or moving into `ActionState.REFERENDUM` for a political action).
- **Normal Post-Combat Finalization**:
  - Otherwise (including blocked combats without continuation and enter-combat actions like *Bum's Rush*), after clearing `CURRENT_COMBAT` and cleaning up `CombatView` / `CombatEffectView`s, `END_OF_COMBAT` transitions `ActionView` back to `ActionState.RESOLVING` (with its already-recorded `ActionOutcome` — `BLOCKED` or `SUCCESSFUL` — skipping re-creating combat), runs remaining outcome-scoped `ActionResolutionEffect`s, moves `AS_IS_PLAYED` cards to owner's `ASH_HEAP`, deletes `ActionEffectView`s and `ActionView`, clears `CURRENT_ACTION`, restores `GameWindow.MINION_PHASE_ACTION`, and enqueues `CheckGameStateEvent`.

---

## 3. Entity, View & Serialization Model

### 3.1 New Entity Types, Registries & `Attributes`

1. **`EntityType` & `Region` additions** ([EntityType.java](../src/main/java/net/vekn/vtes/enums/EntityType.java), [Region.java](../src/main/java/net/vekn/vtes/enums/Region.java)):
   - `EntityType.COMBAT` -> backed by `CombatView`
   - `EntityType.COMBAT_EFFECT` -> backed by `CombatEffectView`
   - `Region.INCAPACITATED` -> target region for Imbued minions reduced to `0` life (non-burn defeat, analogous to `Region.TORPOR` for vampires)
2. **Static Definitions & Environment** ([Environment.java](../src/main/java/net/vekn/vtes/Environment.java)):
   - `CombatEffectDefinition` + `CombatEffectDefinitions` + `CombatEffectDefinitionsRepository` registered alongside `ActionEffectDefinitions` and `ReferendumDefinitions`.
   - `WeaponDefinition` / `StrikeDefinition` attached directly to equipment/ally/minion `Card` definitions via `CardBuilder` ([CardBuilder.java](../src/main/java/net/vekn/vtes/cards/CardBuilder.java)) and queried dynamically at combat time from `card.weaponDefinition()` / `card.retainerCombatEffects()`.
3. **Minion Strength Evaluation** ([Attributes.java](../src/main/java/net/vekn/vtes/views/Attributes.java) & [MinionView.java](../src/main/java/net/vekn/vtes/views/MinionView.java)):
   - Add `Attributes.STRENGTH = "strength"`.
   - Note that [Card.java](../src/main/java/net/vekn/vtes/cards/Card.java) already stores base `Card.STRENGTH = "strength"` on vampire crypt cards (and defaults to `1` for cards without explicit `strength`).
   - Add `MinionView.strength()` delegating to `integerValue(Attributes.STRENGTH, Constants.DEFAULT_MINION_STRENGTH)` (`1`) so permanent equipment (*Assault Rifle* +0, *Sniper Rifle*, etc.) and round/combat effects (*Torn Signpost* `+2`, *Increased Strength* `+1/+2`) modify strength uniformly through `AttributeEffect`s.

### 3.2 View Attribute Contract Tables

Aligned with [AGENTS.md](../AGENTS.md), every attribute on `CombatView` and `CombatEffectView` falls cleanly into one of three categories:

#### `CombatView` (`EntityType.COMBAT`)

| Category | Attribute Key (`Attributes`) | Type | Semantics / Default |
| --- | --- | --- | --- |
| **Mandatory** | `OWNER`, `CONTROLLER` | `UUID` | Inherited invariants (`actingPlayerId`) |
| **Mandatory** | `ACTING_MINION` | `UUID` | Minion initiating the combat (first impulse) |
| **Mandatory** | `DEFENDING_MINION` | `UUID` | Opposing minion in combat |
| **Mandatory** | `ACTING_PLAYER` | `UUID` | Controller of `ACTING_MINION` |
| **Mandatory** | `DEFENDING_PLAYER` | `UUID` | Controller of `DEFENDING_MINION` |
| **Defaulted** | `COMBAT_ROUND` | `Integer` | Current round number (`1`) |
| **Defaulted** | `COMBAT_STEP` | `CombatStep` | Current combat step (`BEFORE_RANGE`) |
| **Defaulted** | `COMBAT_RANGE` | `CombatRange` | Current round range (`CLOSE`) |
| **Defaulted** | `CONSECUTIVE_PASSES` | `Integer` | Consecutive impulse passes in current step (`0`) |
| **Defaulted** | `STRIKE_PASS` | `Integer` | `0` = standard strike pass; `1+` = additional strike pass |
| **Defaulted** | `EFFECT_SEQUENCE` | `Integer` | Monotonic sequence for attached `CombatEffectView`s (`0`) |
| **Defaulted** | `PRESS_CONTINUES` | `Boolean` | Net press outcome for the current round (`false`) |
| **Defaulted** | `COMBAT_ENDED_BY_STRIKE` | `Boolean` | Whether Strike: Combat Ends terminated combat (`false`) |
| **Defaulted** | `ACTING_ADDITIONAL_STRIKES` | `Integer` | Remaining additional strikes for acting minion (`0`) |
| **Defaulted** | `DEFENDING_ADDITIONAL_STRIKES` | `Integer` | Remaining additional strikes for defending minion (`0`) |
| **Defaulted** | `DAMAGE_SEQUENCE` | `Integer` | Monotonic ID counter for pending `DamagePacket`s (`0`) |
| **Defaulted** | `ACTING_DODGED` / `DEFENDING_DODGED` | `Boolean` | Whether minion's current resolving strike is a dodge (`false`) |
| **Defaulted** | `ACTING_BLOOD_LOST_TO_DAMAGE_ROUND` / `DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND` | `Integer` | Blood burned specifically to mend normal damage or pay aggravated survival during this round (`0`; cleared at `END_OF_ROUND`, excluding card blood costs; used by *Taste of Vitae*) |
| **Defaulted** | `ACTING_DAMAGE_INFLICTED_ROUND` / `DEFENDING_DAMAGE_INFLICTED_ROUND` | `Integer` | Total unprevented damage points inflicted during this round (`0`; cleared at `END_OF_ROUND`) |
| **Defaulted** | `CONTINUE_ACTION_AFTER_COMBAT` | `Boolean` | Whether a suspended blocked action resumes in `BLOCKS_DECLINED` at `END_OF_COMBAT` (e.g., *Form of the Mist*, `false`) |
| **Defaulted** | `PENDING_REGION_CHANGES` | `String` (`"<minionId>=<Region>:<cause>,..."`) | Minions queued to leave `Region.READY` at `END_OF_COMBAT` (`Region.TORPOR`, `Region.INCAPACITATED`, or `Region.ASH_HEAP`, default `""`; exposed via `MinionView.goingToTorpor()`, `beingIncapacitated()`, `beingBurned()`, `leavingReadyRegion()` and processed by `ChangeMinionRegionEvent`) |
| **Defaulted** | `COMBAT_USED_ACTIONS` | `String` (CSV tokens) | Usage keys scoped once-per-combat (weapons/equipment/effects, `""`) |
| **Defaulted** | `COMBAT_ROUND_USED_ACTIONS` | `String` (CSV tokens) | Usage keys cleared at end of each round (`""`) |
| **Defaulted** | `USED_WEAPONS_ROUND` | `String` (CSV UUIDs) | Weapon entity IDs already struck with this round (`""`) |
| **Defaulted** | `PENDING_DAMAGE_PACKETS` | Serialized list/CSV | Active unresolved `DamagePacket`s (amount, type, sourceKind, sourceId, targetId, prevented) |
| **Optional** | `ACTION` | `Optional<UUID>` | Parent suspended `ActionView` in `ActionState.IN_COMBAT` |
| **Optional** | `IMPULSE_PLAYER` | `Optional<UUID>` | Methuselah holding combat impulse in interactive steps |
| **Optional** | `LAST_MANEUVER_MINION` | `Optional<UUID>` | Last minion to use a maneuver this round (enforces no 2 in a row) |
| **Optional** | `LAST_PRESS_MINION` | `Optional<UUID>` | Last minion to use a press this round (enforces no 2 in a row) |
| **Optional** | `RETURN_COMBAT_STEP` | `Optional<CombatStep>` | Step to resume after `DAMAGE_RESOLUTION` finishes |
| **Optional** | `ACTING_DECLARED_STRIKE` | `Optional<String>` | Serialized `DeclaredStrike` for acting minion in current strike pass |
| **Optional** | `DEFENDING_DECLARED_STRIKE` | `Optional<String>` | Serialized `DeclaredStrike` for defending minion in current strike pass |
| **Optional** | `CHAINED_COMBAT_CARD` | `Optional<UUID>` | Card triggering a chained combat at `END_OF_COMBAT` (e.g., *Psyche!*) |

#### `CombatEffectView` (`EntityType.COMBAT_EFFECT`)

| Category | Attribute Key (`Attributes`) | Type | Semantics / Default |
| --- | --- | --- | --- |
| **Mandatory** | `OWNER`, `CONTROLLER` | `UUID` | Player owning/controlling the effect entity |
| **Mandatory** | `ATTACHED_TO` | `UUID` | Host `CombatView` UUID (`combat()`) |
| **Mandatory** | `COMBAT_EFFECT_DEFINITION_ID` | `String` | Static `CombatEffectDefinition` ID (rebound in `reconcile()`) |
| **Mandatory** | `COMBAT_DURATION` | `CombatEffectDuration` | `COMBAT`, `ROUND`, `STRIKE`, or `UNTIL_USED` |
| **Defaulted** | `INDEX` | `Integer` | Deterministic attachment order (`0`) |
| **Defaulted** | `USES_REMAINING` | `Integer` | Remaining trigger/ability uses (`1` when limited, `-1` = unlimited during duration) |
| **Optional** | `SUBJECT` | `Optional<UUID>` | Minion benefited or targeted by this effect |
| **Optional** | `SOURCE_CARD` | `Optional<UUID>` | Physical card backing the effect (if any) |
| **Optional** | `EFFECT_LEVEL` | `Optional<String>` | `"inferior"` / `"superior"` play level |
| **Optional** | `TARGET_MINION` / `AMOUNT` | `Optional<...>` | Contextual choices gathered when played |

---

## 4. Combat State Machine, Steps & Windows

Combat is modeled as a strict deterministic state machine driven by `CombatStep` and mirrored on `GameView.currentWindow()` so existing `GameActionDefinitionBuilder` usability checks and `CANCEL_WINDOW` interruption work uniformly.

### 4.1 `CombatStep` and `GameWindow` Mapping

| `CombatStep` | `GameWindow` | Interaction Model |
| --- | --- | --- |
| `BEFORE_RANGE` | `COMBAT_BEFORE_RANGE` | Ping-pong impulse (`actingPlayer` first); cards usable before range is determined |
| `DETERMINE_RANGE` | `COMBAT_DETERMINE_RANGE` | Ping-pong impulse; play maneuver cards or declare maneuver grants (`DeclareManeuver`) |
| `BEFORE_STRIKES` | `COMBAT_BEFORE_STRIKES` | Ping-pong impulse; cards usable before strikes are chosen |
| `CHOOSE_STRIKES` | `COMBAT_CHOOSE_STRIKES` | Sequential strike declaration (`actingMinion` first via `ChooseStrike`, then `defendingMinion`) |
| `RESOLVE_STRIKES` | `COMBAT_CHOOSE_STRIKES` | Engine-driven automatic resolution: `COMBAT_ENDS` -> `FIRST_STRIKE` -> `NORMAL_STRIKE` |
| `DAMAGE_RESOLUTION` | `COMBAT_DAMAGE_RESOLUTION` | Ping-pong impulse for damage prevention while pending unprevented damage exists, then damage application |
| `GAIN_ADDITIONAL_STRIKE` | `COMBAT_ADDITIONAL_STRIKES` | Ping-pong impulse; cards/effects that grant additional strikes (*Blur*, *Pursuit*); if either has additional strikes, loop to `CHOOSE_STRIKES` |
| `PRESS` | `COMBAT_PRESS` | Ping-pong impulse; play press cards or declare carryover/equipment press grants (`DeclarePress`) |
| `END_OF_ROUND` | `COMBAT_END_OF_ROUND` | Engine triggers (`Taste of Vitae`, etc.) + ping-pong window; if `PRESS_CONTINUES`, reset round state and loop to `BEFORE_RANGE` (`round + 1`), else go to `END_OF_COMBAT` |
| `END_OF_COMBAT` | `COMBAT_END_OF_COMBAT` | Ping-pong window (*Psyche!*, *Telepathic Tracking*), cleanup all `CombatEffectView`s and `CombatView`, enqueue `CheckGameStateEvent`, start chained combat or return to `MINION_PHASE_ACTION` |

> [!NOTE]
> Granular `COMBAT_BEFORE_RANGE`, `COMBAT_DETERMINE_RANGE`, ..., `COMBAT_END_OF_COMBAT` windows together with `GameWindow.isCombatWindow()` replace the unused `GameWindow.COMBAT_ROUND` placeholder across [GameWindow.java](../src/main/java/net/vekn/vtes/enums/GameWindow.java) and [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md). Because `CANCEL_WINDOW` (e.g., *Direct Intervention*) restores `PREVIOUS_GAME_WINDOW`, granular `COMBAT_*` windows automatically preserve exact step restoration after cancel windows close.

### 4.2 Combat Round Flow

```mermaid
flowchart TD
    Entry(["Blocked Action or Enter-Combat Action -> ActionState.IN_COMBAT"]) --> Create["Create CombatView & Promote Carryovers"]
    Create --> BR["BEFORE_RANGE (round=1, range=CLOSE)"]
    BR --> DR["DETERMINE_RANGE (optional/mandatory maneuvers)"]
    DR --> BS["BEFORE_STRIKES"]
    BS --> CS["CHOOSE_STRIKES (acting first, then defending)"]
    CS --> RS_Check{"Strike: Combat Ends?"}
    RS_Check -- Yes --> EOC["END_OF_COMBAT"]
    RS_Check -- No --> FS["FIRST_STRIKE sub-phase + DAMAGE_RESOLUTION"]
    FS --> FS_Dead{"Either minion leaving READY (torpor/incapacitated/burned)?"}
    FS_Dead -- Yes --> EOR_Abort["END_OF_ROUND (PRESS_CONTINUES=false)"]
    FS_Dead -- No --> NS["NORMAL_STRIKE sub-phase + env damage + DAMAGE_RESOLUTION"]
    NS --> NS_Dead{"Either minion leaving READY (torpor/incapacitated/burned)?"}
    NS_Dead -- Yes --> EOR_Abort
    NS_Dead -- No --> GAS["GAIN_ADDITIONAL_STRIKE"]
    GAS --> HasAdd{"Additional strikes remaining?"}
    HasAdd -- Yes --> CS
    HasAdd -- No --> PR["PRESS (continue vs end)"]
    PR --> EOR["END_OF_ROUND (hooks + round cleanup)"]
    EOR_Abort --> EOC
    EOR --> Cont{"PRESS_CONTINUES?"}
    Cont -- Yes --> Next["round++, range=CLOSE, clear ROUND effects"] --> BR
    Cont -- No --> EOC
    EOC --> AsyncQueue["Enqueue FIFO: ChangeMinionRegionEvent (ASH_HEAP / TORPOR / INCAPACITATED) -> CheckGameStateEvent -> ResumeActionAfterCombatEvent"]
    AsyncQueue --> Chain{"Chained combat queued?"}
    Chain -- Yes --> Create
    Chain -- No --> ActionResume{"CONTINUE_ACTION_AFTER_COMBAT?"}
    ActionResume -- Yes --> Unblocked(["Resume ActionView in BLOCKS_DECLINED"])
    ActionResume -- No --> Finalize(["Finalize ActionView -> CheckGameState -> MINION_PHASE_ACTION"])
```

### 4.3 Impulse Discipline in Combat

- Every interactive combat step starts with `IMPULSE_PLAYER = actingPlayer` and `CONSECUTIVE_PASSES = 0`.
- Whenever a Methuselah plays a combat card (via `ChooseGameAction`), uses an optional/mandatory maneuver (`DeclareManeuver`), uses a press (`DeclarePress`), or applies a damage prevention (`PreventDamage`), `CONSECUTIVE_PASSES` resets to `0` and impulse passes to the opposing combatant's controller (unless the step mandates acting minion first and both declarations complete immediately, as in `CHOOSE_STRIKES`).
- Whenever a Methuselah passes (`PassCombatImpulse`), provided they do **not** have an unfulfilled mandatory maneuver/press for the current step, `CONSECUTIVE_PASSES` increments and impulse flips. When `CONSECUTIVE_PASSES == 2`, the engine automatically advances `CombatStep`.

---

## 5. Effect Lifetimes, Maneuvers & Presses (Optional vs. Mandatory)

### 5.1 Effect Lifetimes (`CombatEffectDuration`)

- **`STRIKE`**: Removed at the end of the current `RESOLVE_STRIKES` / damage cycle (e.g., *Torn Signpost* strike-damage modifier? Note *Torn Signpost* actually says *"for the remainder of combat"* or *"this round"* depending on card—each card explicitly declares `STRIKE`, `ROUND`, `COMBAT`, or `UNTIL_USED`).
- **`ROUND`**: Removed at `END_OF_ROUND` (and when combat ends). Used by typical combat cards (e.g., *Dodge*, *Skin of Steel* prevention, *Blur*).
- **`COMBAT`**: Persists across all rounds until `END_OF_COMBAT` (e.g., *Carrion Crows*, *Torn Signpost* / *Disarm*-style combat-duration buffs).
- **`UNTIL_USED`**: Persists across rounds like `COMBAT`, **but automatically removes itself once `USES_REMAINING` reaches `0`**. Used for carryover effects such as *Spirit's Touch* `[AUS]` (1 optional maneuver usable once in any round) and *Bum's Rush* (1 optional press usable once in combat).

### 5.2 Maneuver & Press Capability Model

Maneuvers and presses can originate from four sources:
1. **Combat Cards in Hand**: e.g., *Telepathic Misdirection* / *Dodge* (N/A), *Flash* (`maneuver`, `PRESS`), *Swallowed by the Night* (`maneuver`), *Sideslip*, *Stunt Cycle*. Playing the card opens the card's resolution and counts as that player's maneuver/press play for this impulse.
2. **Attached `CombatEffectView`s**: Carryover effects promoted from action/reaction/modifier (*Spirit's Touch* `[AUS]`, *Bum's Rush*) or lingering combat effects.
3. **Permanent Equipment / Retainers**: Cards in `Region.IN_PLAY` attached to the minion (e.g., *.44 Magnum* `100001` grants 1 optional maneuver per combat; tracked in `CombatView.COMBAT_USED_ACTIONS` so the permanent `CardView` entity itself does not carry transient per-combat flags).
4. **Innate Minion Card Abilities**: Special vampire/ally text (e.g., innate maneuver or press).

Each non-card grant is represented declaratively via `ManeuverGrant` and `PressGrant`:

```text
ManeuverGrant {
    String grantId;
    ManeuverObligation obligation;     // OPTIONAL | MANDATORY
    CombatRangeDirection direction;    // CLOSE | LONG | EITHER
    CombatGrantUsage usage;            // SINGLE_USE | ONCE_PER_ROUND | ONCE_PER_COMBAT | UNLIMITED
    CombatCondition usableWhen;        // Predicate(Game, CombatView, View minion, View source)
}

PressGrant {
    String grantId;
    PressObligation obligation;        // OPTIONAL | MANDATORY
    PressDirection direction;          // CONTINUE | END | EITHER
    CombatGrantUsage usage;            // SINGLE_USE | ONCE_PER_ROUND | ONCE_PER_COMBAT | UNLIMITED
    CombatCondition usableWhen;        // Predicate(Game, CombatView, View minion, View source)
}
```

### 5.3 Official Maneuver & Press Rules

- **Range Defaults & Transitions**: At the start of each round (`BEFORE_RANGE`), `COMBAT_RANGE` is `CLOSE`, `LAST_MANEUVER_MINION` is cleared, and `PRESS_CONTINUES` is `false`.
- **No Two Consecutive Maneuvers / Presses**: Per the VEKN rulebook, a minion cannot play/use two maneuvers in a row (nor two presses in a row). The engine checks `!minionId.equals(combat.lastManeuverMinionId().orElse(null))` before allowing `DeclareManeuver` or a maneuver combat card, and similarly checks `lastPressMinionId()` for presses.
- **State-Change Rule**:
  - At `COMBAT_RANGE == CLOSE`, a minion can only maneuver to `LONG`; at `COMBAT_RANGE == LONG`, a minion can only maneuver to `CLOSE`. A maneuver card with fixed direction `LONG` cannot be played if range is already `LONG`.
  - During `PRESS`, combat defaults to ending (`PRESS_CONTINUES == false`). A press to `CONTINUE` requires `!combat.pressContinues()`; a press to `END` requires `combat.pressContinues()`.
- **Optional vs. Mandatory Enforcement**:
  - **Optional** maneuvers/presses appear in the player's available combat actions (`DeclareManeuver` / `DeclarePress`), and the player may freely pass (`PassCombatImpulse`).
  - **Mandatory** maneuvers/presses (e.g., an effect or card granting a non-optional maneuver/press whose target direction differs from the current range/press state) **block `PassCombatImpulse`** for that Methuselah until declared, unless prevented by the "cannot use two in a row" rule or a direction mismatch (e.g., a mandatory maneuver to `LONG` when range is already `LONG` cannot be applied unless the opponent maneuvers back to `CLOSE` first).
- **Consumption**: Using a `CombatEffectView` grant decrements `USES_REMAINING` (and deletes the `CombatEffectView` immediately if `DURATION == UNTIL_USED` and `USES_REMAINING == 0`). Using an equipment/minion `ONCE_PER_COMBAT` or `ONCE_PER_ROUND` grant appends `<minionId>:<sourceId>:<grantId>` to `COMBAT_USED_ACTIONS` or `COMBAT_ROUND_USED_ACTIONS`.

---

## 6. Strikes, Weapon Strikes, Restrictions & First Strike

### 6.1 `StrikeKind` & Declaration Sequence

During `CHOOSE_STRIKES`:
1. `actingMinion` declares first via `ChooseStrike` (payload: `StrikeKind`, optional `weaponCardId`, optional combat card ID / level for hand-or-card strikes, e.g. playing a Strike combat card such as *Dodge* or *Majesty* or *Aid from Bats*).
2. Once `ACTING_DECLARED_STRIKE` is recorded, `IMPULSE_PLAYER` moves to `defendingPlayer`, who declares `DEFENDING_DECLARED_STRIKE` (able to see acting minion's declared strike, per VTES rules).
3. If `STRIKE_PASS > 0` (additional-strike cycle) and one combatant has `0` remaining additional strikes, the engine skips their choice and records `StrikeKind.NONE` automatically.
4. Once both strikes are recorded, `CombatStep` immediately transitions to `RESOLVE_STRIKES`.

Core `StrikeKind` values:
- **`HAND_STRIKE`**: Unarmed strike using `actingOrDefendingMinion.strength()` as base damage (modifiable by `AttributeEffect`s on `Attributes.STRENGTH` and strike-damage bonuses), `DamageSourceKind.MINION`, `CombatRange.CLOSE` only.
- **`WEAPON_STRIKE`**: Strike with an equipped weapon card in `Region.IN_PLAY` attached to the striker. Evaluates `WeaponDefinition.resolveStrike(Game, CombatView, View striker, View weapon)`, giving full runtime access to both the striking `MinionView` (strength, disciplines, blood) and the `CardView` weapon (remaining counters/ammo, range, damage type, `firstStrike`, `additionalStrikes`, special effects).
  - **One Weapon Per Round**: Engine checks `!combat.usedWeaponsThisRound().contains(weaponId)` (unless an effect explicitly waives the once-per-round weapon restriction) and records `weaponId` in `USED_WEAPONS_ROUND`.
- **`DODGE`**: Deals no damage and has no range restriction (usable at `CLOSE` or `LONG`). Prevents all damage and harmful non-damage effects targeted at the dodging minion or their equipment from the **opposing minion's strike** during this strike resolution. Does **not** stop `COMBAT_ENDS` and does **not** prevent `RETAINER` or `CARD` (environmental) damage.
- **`COMBAT_ENDS`**: Deals no damage and receives no damage from the opposing strike; usable at any range unless restricted. Immediately terminates combat after strike resolution (`COMBAT_ENDED_BY_STRIKE = true`).
- **`SPECIAL`**: Strike defined by a strike combat card or retainer/minion card effect (e.g., *Aid from Bats*: `1R` damage + optional maneuver; *Carrion Crows*-style strike cards; *Theft of Vitae* stealing blood). Evaluates via `StrikeDefinition` and obeys range/restriction checks.
- **`NONE`**: Used only on additional-strike passes when a combatant has no additional strikes remaining.

### 6.2 Strike Restrictions (`StrikeRestrictionPredicate`)

Effects like *Immortal Grapple* (`100959`) restrict what strikes combatants can declare. Each active `CombatEffectDefinition` can expose `List<StrikeRestrictionPredicate>`:

```text
@FunctionalInterface
public interface StrikeRestrictionPredicate {
    /** Returns empty Optional if allowed, or a localized/diagnostic reason if forbidden. */
    Optional<String> forbid(Game game, CombatView combat, View striker, StrikeCandidate candidate);
}
```

When validating `ChooseStrike` (and computing legal choices for `ClientChooseAction`):
- Every active `StrikeRestrictionPredicate` attached to `CombatView` is evaluated for `striker` and each `StrikeCandidate`.
- For example, *Immortal Grapple* registers a predicate active while `combat.range() == CombatRange.CLOSE` requiring `candidate.kind() == StrikeKind.HAND_STRIKE` (forbidding `WEAPON_STRIKE`, `DODGE`, `COMBAT_ENDS`, `SPECIAL`).
- Range validity is also enforced symmetrically: a `HAND_STRIKE` or melee weapon restricted to `CLOSE` cannot be chosen at `LONG` range (the minion must instead pick `DODGE`, `COMBAT_ENDS`, a long-range weapon/strike, or `NONE` if unable to strike—which we also expose cleanly when no legal strike exists at `LONG` range!).

> [!IMPORTANT]
> If a combatant at `LONG` range has **no** weapon/card strike usable at `LONG` range and no `DODGE`/`COMBAT_ENDS` card, in VTES they cannot legally declare a hand strike and effectively strike with nothing (`StrikeKind.NONE` / forfeited strike). `ChooseStrike` legal-candidate generation explicitly returns `NONE` only when either `STRIKE_PASS > 0` with `0` additional strikes OR no `HAND_STRIKE` / other legal strike is available at the current range.

### 6.3 Strike Resolution Priority: `COMBAT_ENDS` -> `FIRST_STRIKE` -> `NORMAL_STRIKE`

Per the official VEKN rulebook, declared strikes resolve in three strictly ordered sub-phases inside `RESOLVE_STRIKES`:

1. **`COMBAT_ENDS` Sub-Phase (Highest Priority — resolves BEFORE First Strike!)**:
   - If either `actingStrike.kind() == StrikeKind.COMBAT_ENDS` or `defendingStrike.kind() == StrikeKind.COMBAT_ENDS`:
     - Neither minion's strike deals damage or applies opposing strike effects (even if the opponent declared a `firstStrike` strike!).
     - Set `COMBAT_ENDED_BY_STRIKE = true`.
     - Jump immediately to `CombatStep.END_OF_COMBAT` (skipping normal damage resolution, additional strikes, press, and `END_OF_ROUND`).
2. **`FIRST_STRIKE` Sub-Phase**:
   - Filter to declared strikes with `firstStrike == true` (note a `DODGE` already flags `ACTING_DODGED` / `DEFENDING_DODGED` for this pass, protecting against opposing First Strike effects/damage).
   - If at least one combatant has `firstStrike == true`:
     - Resolve all `firstStrike` effects simultaneously (enqueueing `DamagePacket`s with `DamageSourceKind.MINION` unless target dodged, and applying non-damage strike effects unless target dodged).
     - If any `DamagePacket`s were produced, enter `DAMAGE_RESOLUTION` with `RETURN_COMBAT_STEP = RESOLVE_STRIKES` (continuing to `NORMAL_STRIKE` sub-phase afterwards).
     - After First Strike damage finishes: if either `actingMinion` or `defendingMinion` has a pending entry in `PENDING_REGION_CHANGES` (going to torpor, being incapacitated, or being burned), or is no longer in `Region.READY`, **cancel any remaining un-resolved `NORMAL_STRIKE`** (per VEKN rules), skip `GAIN_ADDITIONAL_STRIKE` and `PRESS`, force `PRESS_CONTINUES = false`, and transition to `CombatStep.END_OF_ROUND` (so end-of-round hooks/cards such as *Taste of Vitae* or *Amaranth* evaluate before `END_OF_COMBAT` enqueues asynchronous `ChangeMinionRegionEvent` events).
3. **`NORMAL_STRIKE` Sub-Phase**:
   - Resolve non-`firstStrike` strikes simultaneously (skipping if already resolved in `FIRST_STRIKE` or `NONE` or target dodged).
   - Also trigger any round/strike **non-minion** strike-resolution effects (e.g., retainer attacks like *Murder of Crows* queuing `DamagePacket` with `DamageSourceKind.RETAINER`, or environmental strike-window effects like *Carrion Crows* queuing `DamageSourceKind.CARD`). Crucially, because `sourceKind != DamageSourceKind.MINION`, a `DODGE` strike does **not** discard those packets!
   - Clear strike-scoped `CombatEffectDuration.STRIKE` effects and reset `ACTING_DODGED` / `DEFENDING_DODGED`.
   - If `DamagePacket`s exist, enter `DAMAGE_RESOLUTION` with `RETURN_COMBAT_STEP = GAIN_ADDITIONAL_STRIKE`; otherwise advance directly to `GAIN_ADDITIONAL_STRIKE` (or force `PRESS_CONTINUES = false` and advance to `END_OF_ROUND` if either minion has a pending entry in `PENDING_REGION_CHANGES` or left `Region.READY`).

### 6.4 Repeated Additional-Strike Cycle

In `GAIN_ADDITIONAL_STRIKE`:
- Players take alternating impulses to play or trigger cards/effects that grant additional strikes (*Blur*, *Pursuit*, weapon effects, etc.), which increment `ACTING_ADDITIONAL_STRIKES` or `DEFENDING_ADDITIONAL_STRIKES` (cards granting `N` additional strikes without forbidding further strikes add `N`; cards restricting additional strikes validate via a restriction hook).
- When `CONSECUTIVE_PASSES == 2`:
  - If `ACTING_ADDITIONAL_STRIKES > 0 || DEFENDING_ADDITIONAL_STRIKES > 0`:
    - Increment `STRIKE_PASS`.
    - Decrement each combatant's additional-strike counter that is `> 0` by `1` (recording for this pass whether that combatant actually gets to declare a strike or gets `NONE`).
    - Loop back to `CHOOSE_STRIKES`.
  - Otherwise, transition to `CombatStep.PRESS`.

---

## 7. Damage Pipeline, Source Attribution & Prevention

### 7.1 `DamageType`, `DamageSourceKind` & `DamagePacket`

Every point/packet of damage created anywhere in combat uses a unified, serializable `DamagePacket`:

- **`DamageType`**:
  - `NORMAL`
  - `AGGRAVATED`
- **`DamageSourceKind`**:
  - `MINION` — strike or direct ability damage from the opposing minion (blocked by `DODGE`, matched by `"damage from opposing minion"` prevention cards).
  - `RETAINER` — damage inflicted by an opposing retainer (e.g., *Murder of Crows*; **not** blocked by `DODGE`; counts as environmental / non-minion damage).
  - `CARD` — damage inflicted by a combat/action/environmental card effect (e.g., *Carrion Crows*, *Weather Control*, *Acidic Blood*; **not** blocked by `DODGE`).

Each `DamagePacket` stored in `Attributes.PENDING_DAMAGE_PACKETS` records:
- `packetId` (integer from `DAMAGE_SEQUENCE`)
- `targetMinionId` (`UUID`)
- `sourceKind` (`DamageSourceKind`)
- `sourceEntityId` (`UUID` — opposing minion, retainer permanent/card, or card entity)
- `sourceCardId` (`String` optional card definition ID)
- `damageType` (`DamageType`)
- `initialAmount` (`int > 0`)
- `preventedAmount` (`int >= 0`, clamped at `initialAmount`)

Remaining unprevented damage on a packet is `remaining = initialAmount - preventedAmount`.

### 7.2 Damage Prevention Window (`DAMAGE_RESOLUTION`)

Whenever `DamagePacket`s exist in `PENDING_DAMAGE_PACKETS` with `remaining > 0`:
1. `CombatStep` enters `DAMAGE_RESOLUTION` (`GameWindow.COMBAT_DAMAGE_RESOLUTION`).
2. Players receive alternating impulses (`actingPlayer` first) to play damage prevention combat cards (*Skin of Steel*, *Rolling with the Punches*, *Crimson Sentinel*) or activate equipment/armor/attached-effect prevention grants (`DamagePreventionSpec`).
3. **Packet-Level Targeting (Normal vs. Aggravated Choice)**: `PreventDamage` specifies the prevention source and target `packetId`(s). A `DamagePreventionSpec` filters packets by:
   - `Set<DamageType> allowedTypes` (e.g., *Skin of Steel* prevents `NORMAL` and `AGGRAVATED`, whereas *Body Armor*-style effects may prevent `NORMAL` only)
   - `Set<DamageSourceKind> allowedSources` (so cards saying *"from an opposing minion"* only match `MINION`, while *"prevent damage"* matches `MINION`, `RETAINER`, `CARD`, and *"environmental damage"* matches `RETAINER`/`CARD`).
   - Max prevention budget (`amount`, with `CombatEffectDuration`).
4. When `CONSECUTIVE_PASSES == 2` (or no remaining unprevented damage exists), **damage application** runs atomically.

### 7.3 Mending Damage & Asynchronous Burn / Torpor Resolution (Official VEKN Rules)

Per the official VEKN rulebook, after `CONSECUTIVE_PASSES == 2` closes the prevention window (or all packets have `remaining == 0`), unprevented damage is mended and resolved per `targetMinionId` without prematurely destroying or relocating combatants before `END_OF_ROUND` and event triggers can run:

1. **Vampire Target (`CardType` is Vampire)**:
   - Sum `normalTotal` across packets where `damageType == NORMAL`, and `aggTotal` across packets where `damageType == AGGRAVATED`.
   - Evaluate active `CombatEffectDefinition` mending modifiers (`treatAggravatedAsNormal`, `mendingBloodCostPerPoint` defaulting to `1`, `mendingForbidden` defaulting to `false`): if `treatAggravatedAsNormal` is enabled on the target minion, transfer `aggTotal` into `normalTotal` (`aggTotal = 0`).
   - **Step A — Mend Normal Damage First (Mandatory)**:
     - Unless `mendingForbidden`, each point of normal damage requires burning `mendingBloodCostPerPoint` (`1`) blood from `minion`: let `mendable = Math.min(minion.blood() / cost, normalTotal)` and burn `bloodBurnedForNormal = mendable * cost` blood.
     - If any normal damage remains unmended (`normalTotal > mendable`, e.g., assigned normal damage at `0` blood), record `minion -> Region.TORPOR:UNMENDED_DAMAGE` in `PENDING_REGION_CHANGES`. Excess normal damage never burns a vampire directly.
   - **Step B — Resolve Aggravated Damage Second**:
     - Aggravated damage cannot be mended normally. Process each point `i` from `1` to `aggTotal` sequentially:
       - If `minion` has **no** pending entry yet in `PENDING_REGION_CHANGES`:
         - Record `minion -> Region.TORPOR:AGGRAVATED_DAMAGE` in `PENDING_REGION_CHANGES` (**the first point of unprevented aggravated damage marks the vampire going to torpor with `0` blood burned**).
       - Else if `minion.blood() > 0`:
         - Burn `1` blood (`bloodBurnedForAggravated++`) to keep the vampire from burning out.
       - Else (`minion.blood() == 0` while already marked `Region.TORPOR`):
         - Overwrite `minion`'s pending entry in `PENDING_REGION_CHANGES` with `minion -> Region.ASH_HEAP:AGGRAVATED_DAMAGE` (**burning supersedes torpor**) and stop.
   - **Step C — Round Damage & Mending Accounting**:
     - Increment `ACTING_BLOOD_LOST_TO_DAMAGE_ROUND` / `DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND` by `bloodBurnedForNormal + bloodBurnedForAggravated` (strictly blood lost to damage, excluding card blood costs, so *Taste of Vitae* computes exact gain).
     - Increment `ACTING_DAMAGE_INFLICTED_ROUND` / `DEFENDING_DAMAGE_INFLICTED_ROUND` by `normalTotal + aggTotal`.
     - **Defer Region Transitions to Asynchronous `END_OF_COMBAT` Events**: Minions in `PENDING_REGION_CHANGES` remain in `Region.READY` through `END_OF_ROUND` so cards like *Taste of Vitae* (`notLeavingReadyRegion()`) and *Amaranth* (`opposingMinionGoingToTorpor()`) evaluate cleanly.

#### Ready Vampire Mending Truth Table

| Starting Blood | Unprevented Normal (`N`) | Unprevented Aggravated (`A`) | Blood Burned (Normal + Agg) | Ending Blood | `PENDING_REGION_CHANGES` Target | Blood Lost to Damage |
| :---: | :---: | :---: | :---: | :---: | --- | :---: |
| `3` | `2` | `0` | `2 + 0` | `1` | *(none — stays `READY`)* | `2` |
| `1` | `4` | `0` | `1 + 0` | `0` | `Region.TORPOR` (`UNMENDED_DAMAGE`) | `1` |
| `3` | `0` | `1` | `0 + 0` | `3` | `Region.TORPOR` (`AGGRAVATED_DAMAGE`) | `0` |
| `3` | `0` | `3` | `0 + 2` | `1` | `Region.TORPOR` (`AGGRAVATED_DAMAGE`) | `2` |
| `1` | `0` | `3` | `0 + 1` | `0` | `Region.ASH_HEAP` (`AGGRAVATED_DAMAGE`) | `1` |
| `2` | `2` | `1` | `2 + 0` | `0` | `Region.TORPOR` (`AGGRAVATED_DAMAGE`) | `2` |
| `1` | `2` | `1` | `1 + 0` | `0` | `Region.ASH_HEAP` (normal marks `TORPOR` at `0`; agg burns) | `1` |

2. **Ally, Imbued & Retainer Targets**:
   - Allies, Imbued, and retainers do not mend; both `NORMAL` and `AGGRAVATED` damage deduct `1` `Attributes.LIFE` per unprevented point (`Math.max(0, life - totalDamage)`).
   - When `life <= 0`:
     - **Imbued (`Card.type` is `"Imbued"`)**: Record `minion -> Region.INCAPACITATED:ZERO_LIFE` in `PENDING_REGION_CHANGES` (**not** burned — moved asynchronously to `Region.INCAPACITATED` and locked via `ChangeMinionRegionEvent`).
     - **Standard Ally (`Card.type` is `"Ally"`)**: Record `minion -> Region.ASH_HEAP:ZERO_LIFE` in `PENDING_REGION_CHANGES` (burned asynchronously via `ChangeMinionRegionEvent`).
     - **Retainer (`EntityType.PERMANENT` / `CARD`)**: Schedule `BurnPermanentEvent` cleanly.
3. **Post-Mending Transition**:
   - Clear `PENDING_DAMAGE_PACKETS` (keeping `PENDING_REGION_CHANGES` intact until `END_OF_COMBAT`).
   - Enqueue `CheckGameStateEvent`.
   - If either combatant has an entry in `PENDING_REGION_CHANGES` or has left `Region.READY`, force `PRESS_CONTINUES = false` and advance to `END_OF_ROUND`; otherwise resume `RETURN_COMBAT_STEP`.
4. **Asynchronous `END_OF_COMBAT` Event Queue Sequence**:
   - When `END_OF_COMBAT` closes, instead of mutating minion destruction, torpor, or incapacitation synchronously inside damage handling, the engine enqueues onto `GameEventQueue` in strict FIFO order:
     1. `ChangeMinionRegionEvent(minionId, targetRegion, cause)` for every entry in `PENDING_REGION_CHANGES` (`ASH_HEAP` for burned vampires/allies, `TORPOR` for vampires going to torpor, `INCAPACITATED` for Imbued reduced to `0` life) — routed through a single unified handler (`GameEventHandler.handleChangeMinionRegion`) so triggers see one transition point with origin (`READY`), `targetRegion`, and `cause` (`AGGRAVATED_DAMAGE`, `UNMENDED_DAMAGE`, `ZERO_LIFE`). Transitioning to `ASH_HEAP` burns the minion and attached cards/equipment/retainers; transitioning to `TORPOR` or `INCAPACITATED` moves the minion to that region and sets `LOCKED = true` (leaving attached cards in place).
     2. `CheckGameStateEvent` — re-evaluates ousting and game victory after all region-transition triggers have executed.
     3. `ResumeActionAfterCombatEvent(combatId, actionId)` — deletes `CombatEffectView`s and `CombatView`, clears `CURRENT_COMBAT`, and either resumes parent `ActionView` in `ActionState.BLOCKS_DECLINED` (when `CONTINUE_ACTION_AFTER_COMBAT` and acting minion remains in `Region.READY`) or returns parent `ActionView` to `ActionState.RESOLVING` for standard cleanup.

---

## 8. Messages, Events, Builder API & Client Serialization

### 8.1 New Messages & Events

Combat cards in hand continue to use the standard `ChooseGameAction` / `ProvideGameActionArgument` flow (including `CANCEL_WINDOW` support for *Direct Intervention* etc.). Dedicated combat sub-actions use typed messages matching existing action/referendum patterns:

| Message (`net.vekn.vtes.messages`) | Event (`net.vekn.vtes.events`) | Purpose |
| --- | --- | --- |
| `DeclareManeuver` | `DeclareManeuverEvent` | Activate an optional/mandatory maneuver grant (`effectId` or `sourceCardId` + `grantId`, target `CombatRange`) |
| `ChooseStrike` | `ChooseStrikeEvent` | Declare strike in `CHOOSE_STRIKES` (`StrikeKind`, optional `weaponId` / `gameActionId` / card arguments) |
| `PreventDamage` | `PreventDamageEvent` | Apply an existing prevention grant/equipment (`effectId` or `sourceCardId` + `packetId` + `amount`) |
| `DeclarePress` | `DeclarePressEvent` | Activate an optional/mandatory press grant (`effectId` or `sourceCardId` + `grantId`, `PressDirection`) |
| `PassCombatImpulse` | `PassCombatImpulseEvent` | Pass combat impulse in current interactive step (rejected if unfulfilled mandatory maneuver/press exists) |
| *(Engine-internal)* | `ChangeMinionRegionEvent` | Single unified minion-region transition event (`minionId`, `targetRegion` `TORPOR`/`INCAPACITATED`/`ASH_HEAP`, `cause` metadata) scheduled at `END_OF_COMBAT` so `handleChangeMinionRegion` updates `REGION` (and `LOCKED` or ash-heap cleanup) and fires all leaving-`READY` triggers from one trigger point |
| *(Engine-internal)* | `ResumeActionAfterCombatEvent` | Scheduled after region-transition and game-state checks at `END_OF_COMBAT` to clean up `CombatView` and either resume parent `ActionView` in `BLOCKS_DECLINED` or finalize it |

### 8.2 `GameActionDefinitionBuilder.combat(...)` & `CardRequirements`

Currently [StandardCardsCombat.java](../src/main/java/net/vekn/vtes/cards/StandardCardsCombat.java) calls `GameActionDefinitionBuilder.create().combat()`, which has `default -> null` in `buildBaselineUsability(...)` ([GameActionDefinitionBuilder.java](../src/main/java/net/vekn/vtes/effects/GameActionDefinitionBuilder.java)). We will add:
- `.combat(CombatEffectDefinition)` and `.combat(CombatEffectDefinition.Builder)` overloads.
- Baseline usability in `buildBaselineUsability(...)` for `GameActionType.COMBAT`:
  - `game.view().currentCombat()` is present (and current `GameWindow.isCombatWindow()`),
  - subject/acting minion is one of the two active combatants (`actingMinion` or `defendingMinion`) and in `Region.READY`,
  - `combat.impulsePlayerId()` equals subject's controller (or during `CHOOSE_STRIKES`, the expected striker),
  - respects `usableSteps` declared on the `CombatEffectDefinition`, maneuver/press ping-pong constraints (`LAST_MANEUVER_MINION` / `LAST_PRESS_MINION`), and `COMBAT_USED_ACTIONS` / `COMBAT_ROUND_USED_ACTIONS` per-card/per-round limits (e.g., *Immortal Grapple* `oncePerCombatRoundGlobal()`).
- New `CardRequirements` predicates for card definitions:
  - `inCombatStep(CombatStep...)`
  - `atCombatRange(CombatRange)`
  - `isActingCombatant()` / `isDefendingCombatant()`
  - `notGoingToTorpor()` / `notLeavingReadyRegion()` / `opposingMinionGoingToTorpor()`
  - `hasPendingDamage(DamageType...)` / `hasOpposingMinionDamage()`
  - `hasPlayableStrikeKind(StrikeKind)`

### 8.3 `ClientStateSerializer` Updates

Update [ClientStateSerializer.java](../src/main/java/net/vekn/vtes/client/ClientStateSerializer.java) to project `EntityType.COMBAT` and `EntityType.COMBAT_EFFECT` cleanly into `ClientGame` / `ClientEntity` (public combat state: combatants, round, step, range, press status, declared strikes once in `RESOLVE_STRIKES` or sequentially, pending damage packets, active `CombatEffectView`s) so `ClientGameUpdate` reflects live combat transitions identically to `ACTION` and `REFERENDUM`.

---

## 9. Concrete End-to-End Walkthroughs

1. ***Spirit's Touch* (`101850`, `[AUS]`) Block + Carryover Maneuver + *.44 Magnum* (`100001`) vs. *Dodge***:
   - Minion A bleeds; Minion B plays *Spirit's Touch* at `[AUS]`: `ActionEffectView` grants `+1 intercept` and declares `CombatCarryoverSpec(ON_BLOCKED, DEFENDING_MINION, "101850:combat_maneuver")`.
   - Block succeeds -> `ActionView` resolves `BLOCKED` -> `CombatView` created between A and B -> `CombatEffectView` attached to B (`UNTIL_USED`, `USES_REMAINING = 1`, `OPTIONAL`, `EITHER` range maneuver) -> action cards moved to ash heap.
   - Round 1 `DETERMINE_RANGE`: A (acting) has impulse and passes; B uses *.44 Magnum*'s `ONCE_PER_COMBAT` optional maneuver (`COMBAT_USED_ACTIONS` records `B:magnum:maneuver`) to set `LONG` (preserving *Spirit's Touch* carryover for Round 2!). A passes -> range stays `LONG`.
   - Round 1 `CHOOSE_STRIKES`: A has no long-range strike, declares *Dodge*; B strikes with *.44 Magnum* (`WeaponDefinition` returns `2` normal damage, `LONG` allowed). In `RESOLVE_STRIKES`, A's `DODGE` avoids the `2` damage -> `GAIN_ADDITIONAL_STRIKE` (0) -> `PRESS` (suppose B plays a press to continue -> Round 2 starts, `range = CLOSE`).
   - Round 2 `DETERMINE_RANGE`: *.44 Magnum*'s maneuver is already in `COMBAT_USED_ACTIONS`, so B now consumes the *Spirit's Touch* carryover `CombatEffectView` (`USES_REMAINING: 1 -> 0`, deleted immediately) to maneuver back to `LONG`.
2. ***Bum's Rush* (`100266`) + *Immortal Grapple* (`100959`) + *Torn Signpost* + *Skin of Steel* + *Taste of Vitae***:
   - A resolves *Bum's Rush* against B (`ActionOutcome.SUCCESSFUL`): opens combat and promotes carryover optional press (`UNTIL_USED`, `1` use) on A.
   - Range remains `CLOSE`. In `BEFORE_STRIKES`, A plays *Immortal Grapple* (`ROUND` duration, registers `StrikeRestrictionPredicate` forcing `HAND_STRIKE` only at `CLOSE` range) and *Torn Signpost* (`+2` strength).
   - B cannot select `DODGE`, `COMBAT_ENDS`, or a gun in `CHOOSE_STRIKES` — both declare `HAND_STRIKE` (A deals `strength + 2` normal, B deals `strength` normal).
   - `DAMAGE_RESOLUTION`: B plays *Skin of Steel* (`COMBAT_DAMAGE_RESOLUTION`) targeting A's `MINION` damage packet to prevent `2` damage; remainder burns B's blood.
   - A uses *Bum's Rush* carryover press in `PRESS`? Or both pass -> `END_OF_ROUND`: *Taste of Vitae* triggers off recorded damage inflicted on B -> `END_OF_COMBAT` -> cleanup.
3. **First Strike vs. *Majesty* (S:CE), *Blur* Additional Strikes & *Murder of Crows* (`RETAINER`)**:
   - **S:CE priority**: A declares a `firstStrike` strike; B declares *Majesty* (`COMBAT_ENDS`). `RESOLVE_STRIKES` checks `COMBAT_ENDS` first -> combat ends immediately before `FIRST_STRIKE` runs (`0` damage dealt).
   - **Retainer vs. Dodge**: A has *Murder of Crows* (`DamageSourceKind.RETAINER`) and declares `HAND_STRIKE`; B declares `DODGE`. In `NORMAL_STRIKE`, A's hand strike packet is discarded by `DODGE`, while *Murder of Crows*'s `1R` `RETAINER` packet still enters `DAMAGE_RESOLUTION` and hits B unless B prevents it.
   - ***Blur* loop**: Playing *Blur* in `GAIN_ADDITIONAL_STRIKE` grants `+2` additional strikes (`ACTING_ADDITIONAL_STRIKES = 2`), looping `CHOOSE_STRIKES -> RESOLVE_STRIKES` twice while B gets `StrikeKind.NONE` automatically on passes 1 and 2.
4. **Simultaneous Normal + Aggravated Damage, Going to Torpor, Imbued Incapacitation, Asynchronous Burn & Mid-Combat JSON Roundtrip**:
   - Vampire B (`blood = 2`, `READY`) takes `2 NORMAL` + `2 AGGRAVATED` unprevented damage.
   - Normal mended first: `2` blood burned (`blood -> 0`, `DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND = 2`). Aggravated resolved second: point #1 sets `B=TORPOR:AGGRAVATED_DAMAGE` in `PENDING_REGION_CHANGES` (`0` blood burned); point #2 sees `B` already marked `TORPOR` and `blood == 0`, so it overwrites `B=ASH_HEAP:AGGRAVATED_DAMAGE`. Neither B nor A enters ash heap or torpor synchronously—combat advances to `END_OF_ROUND` (allowing A to play *Taste of Vitae* gaining `2` blood since B lost `2` blood to damage, while B is blocked by `notLeavingReadyRegion()`), and at `END_OF_COMBAT` the engine enqueues `ChangeMinionRegionEvent(B, Region.ASH_HEAP, cause)` -> `CheckGameStateEvent` -> `ResumeActionAfterCombatEvent` so burn triggers and oust checks execute cleanly.
   - Now suppose B started with `3` blood: normal burns `2` (`blood = 1`), agg #1 sets `B=TORPOR:AGGRAVATED_DAMAGE`, agg #2 burns last `1` blood (`blood = 0`, `DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND = 3`). B stays in `Region.READY` in `PENDING_REGION_CHANGES` into `END_OF_ROUND`, so B fails `notLeavingReadyRegion()` while A passes `opposingMinionGoingToTorpor()`. At `END_OF_COMBAT`, `ChangeMinionRegionEvent(B, Region.TORPOR, cause)` -> `CheckGameStateEvent` -> `ResumeActionAfterCombatEvent` runs asynchronously. Similarly, an ally reduced to `0` life schedules `ChangeMinionRegionEvent(ally, Region.ASH_HEAP, ZERO_LIFE)`, whereas an Imbued reduced to `0` life schedules `ChangeMinionRegionEvent(imbued, Region.INCAPACITATED, ZERO_LIFE)`.
   - Calling `Game.toJson()` -> `Game.Builder.fromJson()` -> `Game.reconcile()` at `CHOOSE_STRIKES` or `DAMAGE_RESOLUTION` reconstructs `CombatView`, suspended parent `ActionView`, `CombatEffectView`s, static `CombatEffectDefinition` links, `PENDING_REGION_CHANGES`, `BLOOD_LOST_TO_DAMAGE_ROUND`, pending `DamagePacket`s, and `IMPULSE_PLAYER` cleanly.
5. ***Form of the Mist* (`[PRO]`) Suspended Action Resumption**:
   - Minion A bleeds; Minion B blocks (`ActionOutcome.BLOCKED` -> `ActionView` enters `ActionState.IN_COMBAT`).
   - During `CHOOSE_STRIKES`, A plays *Form of the Mist* (at superior `[PRO]`: `StrikeKind.COMBAT_ENDS` + optional `CONTINUE_ACTION_AFTER_COMBAT` for `1` blood).
   - `RESOLVE_STRIKES` processes `COMBAT_ENDS` first, pays `1` blood from A, sets `CONTINUE_ACTION_AFTER_COMBAT = true`, and jumps to `END_OF_COMBAT`.
   - At `END_OF_COMBAT`, `ResumeActionAfterCombatEvent` verifies A is still `READY` and not in `PENDING_REGION_CHANGES`, cleans up `CombatView`, and resumes parent `ActionView` in `ActionState.BLOCKS_DECLINED` (`BLOCKING_MINION` and `ACTION_OUTCOME` cleared) so the bleed continues as unblocked.

---

## 10. Phased Implementation Plan (`<= 10` Files per Batch)

Each implementation batch stays within the repository's `<= 10`-file limit and includes unit/integration tests verifying compilation, Javadoc (`-Xdoclint:all`), and behavior:

1. **Batch 1a — Core Combat Enums & Existing Enum/Attribute Updates (`<= 10` files)**:
   - Update existing (5): `ActionState` (`IN_COMBAT`), `EntityType` (`COMBAT`, `COMBAT_EFFECT`), `Region` (`INCAPACITATED`), `GameWindow` (`COMBAT_*` windows + `isCombatWindow()`), and `Attributes` (`CURRENT_COMBAT`, `STRENGTH`, combat keys).
   - Add core combat enums (5): `CombatStep`, `CombatRange`, `CombatEffectDuration`, `StrikeKind`, `DamageType`.
2. **Batch 1b — Combat Effect, Weapon & Value Definitions (`<= 10` files)**:
   - Remaining compact enums (`DamageSourceKind`, `PressDirection`, `ManeuverObligation`/`PressObligation` grouped cleanly or `CombatGrantObligation`), `DamagePacket`, `DeclaredStrike`, `CombatCarryoverSpec`, `CombatEffectDefinition` (including mending modifier hooks `treatAggravatedAsNormal`, `mendingBloodCostPerPoint`, `mendingForbidden`), `WeaponDefinition` / `StrikeDefinition`, `CombatEffectDefinitions`, `CombatEffectDefinitionsRepository`, `Environment` registration.
3. **Batch 2 — Views & Reconciliation (`<= 7` files)**:
   - `CombatView`, `CombatEffectView`, `Views` factory registration, `GameView.currentCombat()` / `setCurrentCombat()`, `MinionView.strength()`, `goingToTorpor()`, `beingIncapacitated()`, `beingBurned()`, & `leavingReadyRegion()`, `Card.weaponDefinition()`, View attribute contract tests & JSON roundtrip tests.
4. **Batch 3 — Action-to-Combat Handoff, `ActionState.IN_COMBAT` & Carryover (`<= 8` files)**:
   - `ActionDefinition.combatCarryovers()`, `ActionEffectDefinition.combatCarryovers()`, `ResumeActionAfterCombatEvent`, `GameEventHandler.handleResolveAction` hook (`ActionState.IN_COMBAT` for `BLOCKED` and enter-combat actions, plus `END_OF_COMBAT` resumption/finalization), *Spirit's Touch* (`101850`), *Bum's Rush* (`100266`), and *Form of the Mist* continuation tests.
5. **Batch 4 — Messages, Events & Core Round Loop (`<= 10` files)**:
   - `DeclareManeuver`/`Event`, `DeclarePress`/`Event`, `PassCombatImpulse`/`Event`, `GameMessageHandler` & `GameEventHandler` state machine transitions (`BEFORE_RANGE` -> `DETERMINE_RANGE` -> `BEFORE_STRIKES` -> `PRESS` -> `END_OF_ROUND` -> `END_OF_COMBAT`), mandatory maneuver/press enforcement & tests.
6. **Batch 5 — Strikes, Weapons, Restrictions, First Strike & Additional Strikes (`<= 8` files)**:
   - `ChooseStrike`/`Event`, `StrikeRestrictionPredicate`, `COMBAT_ENDS` -> `FIRST_STRIKE` -> `NORMAL_STRIKE` -> `GAIN_ADDITIONAL_STRIKE` loop, `DODGE` semantics, *.44 Magnum*, *Immortal Grapple*, *Blur*, *Majesty* tests.
7. **Batch 6 — Mending, Prevention & Async `ChangeMinionRegionEvent` (`<= 8` files)**:
   - `PreventDamage`/`Event`, `ChangeMinionRegionEvent` + `GameEventHandler.handleChangeMinionRegion`, `DAMAGE_RESOLUTION` sub-step, packet-level prevention (`Skin of Steel`), exact VEKN normal mending + aggravated + `PENDING_REGION_CHANGES` (`TORPOR` / `INCAPACITATED` / `ASH_HEAP`) + `BLOOD_LOST_TO_DAMAGE_ROUND` + ally/imbued/retainer damage resolution, async `END_OF_COMBAT` queue + `CheckGameStateEvent` oust tests, *Murder of Crows* retainer damage tests.
8. **Batch 7 — Builder API, Predicates, `ClientStateSerializer` & E2E Tests (`<= 8` files)**:
   - `GameActionDefinitionBuilder.combat(...)` + baseline usability, `CardRequirements` combat predicates (`notLeavingReadyRegion()`, `opposingMinionGoingToTorpor()`, etc.), `ClientStateSerializer` combat projection, representative combat cards (*Dodge*, *Torn Signpost*, *Taste of Vitae*, *Psyche!*), full end-to-end & mid-combat serialization roundtrip tests.

---

## 11. Finalized Design Decisions

All architectural questions have been reviewed and confirmed:

1. **Suspended Parent Action (`ActionState.IN_COMBAT`, Section 2.2)**: Keep parent `ActionView` suspended in `ActionState.IN_COMBAT` across combat so *Form of the Mist* and similar effects can resume the action in `ActionState.BLOCKS_DECLINED` when combat ends (`CONTINUE_ACTION_AFTER_COMBAT`), while normal outcomes resume `ActionState.RESOLVING` for final cleanup.
2. **Granular Combat `GameWindow`s (Section 4.1)**: Replace unused `GameWindow.COMBAT_ROUND` with granular `COMBAT_BEFORE_RANGE`, `COMBAT_DETERMINE_RANGE`, ..., `COMBAT_END_OF_COMBAT` windows plus `GameWindow.isCombatWindow()`, keeping `CANCEL_WINDOW` restore and `GameActionDefinitionBuilder` usability checks uniform with `REFERENDUM_*`.
3. **Strike Priority Order (Section 6.3)**: `Strike: Combat Ends` resolves before `First Strike`, canceling the First Strike before any damage or effects apply.
4. **Mending, Aggravated Damage, Imbued Incapacitation & Unified Async Region Transition (Section 7.3)**: Resolve normal damage first (mandatory mending: burn 1 blood per point; unprevented normal damage at `0` blood marks `Region.TORPOR`), then aggravated damage (1st unprevented point marks `Region.TORPOR` without burning blood; each additional point burns 1 blood or marks `Region.ASH_HEAP` at `0` blood); allies and Imbued deduct `Attributes.LIFE` at `0` life to `Region.ASH_HEAP` (standard allies) or `Region.INCAPACITATED` (Imbued). Pending transitions stay in `PENDING_REGION_CHANGES` (`Region.READY`) through `END_OF_ROUND`, and `END_OF_COMBAT` enqueues unified `ChangeMinionRegionEvent(minionId, targetRegion, cause)` (`ASH_HEAP` / `TORPOR` / `INCAPACITATED`) -> `CheckGameStateEvent` -> `ResumeActionAfterCombatEvent` onto `GameEventQueue` so all leaving-`READY` triggers execute through one unified trigger point.
