---
name: implement-vtes-cards
description: >-
  Workflow, CLI tooling, engine primitive cookbook, and test harness guide for
  analyzing, implementing, and testing VTES card actions in vtes-engine.
  Activate whenever implementing new cards, auditing precon deck readiness,
  or writing card integration tests.
---

# Implementing VTES Cards in `vtes-engine`

Follow this runbook whenever analyzing or implementing a batch of VTES cards so
card lookup, engine wiring, and integration testing stay fast, consistent, and
free of boilerplate.

## 1. Fast Batch Workflow

1. **Inspect remaining cards in a deck/set** (instant, offline via `.cache/vtes.json`):
   ```bash
   python3 scripts/card-brief.py deck V5C:PTz --brief
   python3 scripts/card-brief.py brief 102253 102260 "Anarch Revolt"
   python3 scripts/card-brief.py status --decks
   ```
   - Never guess or rely on paraphrased web summaries for card text — always read
     verbatim KRCG text & rulings via `scripts/card-brief.py`.
   - If `.cache/vtes.json` is missing or stale, refresh it once with:
     `python3 scripts/card-brief.py refresh`.
2. **Plan & scope check** (`AGENTS.md` workflow):
   - Keep each change to **≤ 10 files**. Split larger decks into focused batches.
   - Present the affected cards and files for confirmation before editing.
3. **Implement using existing engine primitives** (see Section 2 Cookbook):
   - Edit the target `StandardCards*.java` files (`vtes-engine/src/main/java/net/vekn/vtes/cards/`).
   - Put reusable multi-card helpers in the matching domain helper class under `vtes-engine/src/main/java/net/vekn/vtes/effects/` (`ArchetypeMasterActions`, `MasterLocationActions`, `PoliticalReferendumActions`, `CombatContinuationActions`, `MinionActionResolvers`, `ActionModifierReactionHelpers`, or `StandardGameActions` facade — with Javadoc on all public methods/constants).
   - Keep all mutable state 100% serializable in `Entity` attributes (IDs/primitives only — never store `View`/`Card` references). Use `View`'s built-in scoped usage trackers (`isUsedThisTurn`, `isUsedInRound`, `isUsedInAction`, `isUsedInCombat`, `isUsedInCombatRound`) instead of adding single-card `Attributes.*_USED_*` constants.
4. **Pick real vampires & write concise tests with `CardTestHarness`**:
   ```bash
   python3 scripts/card-brief.py find-vampires --clan Tzimisce --group 6 --disc ANI,PRO
   ```
   - Use `CardTestHarness` (`vtes-engine/src/test/java/net/vekn/vtes/cards/CardTestHarness.java`)
     instead of copying `Table` / `spawnMinion` / `passCancelWindow` boilerplate.
   - Assert `card.isImplemented()` for every card in the batch, plus both positive and negative cases.
5. **Verify**:
   - Run targeted tests first: `mvn -pl vtes-engine test -Dtest=MyBatchTest`
   - Run full module suite before finishing: `mvn -pl vtes-engine test`
   - Check updated counts: `python3 scripts/card-brief.py status --decks`

---

## 2. Engine Primitives Cookbook

### Hunting Ground (`Master`)
```java
CardBuilder.create("102252")
        .name("Meditative Grove")
        .type("Master")
        .unique()
        .location()
        .huntingGround()
        .clan("Salubri")
        .poolCost(2)
        .gameAction(StandardGameActions.clanHuntingGroundPlay("Salubri", 2))
        .providedGameAction(StandardGameActions.huntingGroundGainBlood(hasClan("Salubri")));
```

### Unique Location (Lock to Give +Intercept / Ability)
```java
CardBuilder.create("101171")
        .name("Market Square")
        .type("Master")
        .unique()
        .location()
        .clan("Banu Haqim")
        .poolCost(1)
        .gameAction(StandardGameActions.locationPlay(
                1, controlsMinionMatching(allOf(isReady(), hasClan("Banu Haqim")))))
        .providedGameAction(GameActionDefinitionBuilder.create("101171:intercept")
                .name("Market Square: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Market Square"))
                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
```
- Note: `StandardTriggers.unlockPhaseBeginUnlock()` automatically unlocks all controlled in-play locked permanents (including attached cards) at the start of their controller's `Phase.UNLOCK`.

### Trifle Master
- Simply call `.trifle()` on `CardBuilder`. `GameEventHandler` automatically refunds 1 master phase action (once per turn via `Attributes.TRIFLE_USED_THIS_TURN`).

### Cancel-As-Played (`GameWindow.CANCEL_WINDOW`)
```java
.providedGameAction(GameActionDefinitionBuilder.create("102252:cancel_frenzy")
        .name("Meditative Grove: Lock to Cancel Frenzy Card")
        .use()
        .assignable(isPlayer())
        .usable((game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject != null
                && subject.id().equals(provider.controllerId())
                && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && hasPriority().test(game, subject)
                && StandardGameActions.isFrenzyPlayedOnControlledSalubri(game, subject.id()))
        .evaluate((game, av) -> {
            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
            av.cancelParent();
        }))
```

### Rush / Enter-Combat Action + Combat Carryover & Strike Restriction
```java
.combatEffect(CombatEffectDefinition.builder("102228:press")
        .duration(CombatEffectDuration.UNTIL_USED)
        .initialUses(1)
        .pressGrant(PressGrant.builder("press")
                .direction(PressDirection.EITHER)
                .usage(CombatGrantUsage.SINGLE_USE)
                .build()))
.combatEffect(CombatEffectDefinition.builder("102228:no_sce_round1")
        .duration(CombatEffectDuration.ROUND)
        .initialUses(-1)
        .forbidsStrike((game, combat, effect, striker, candidate) -> {
            if (combat.round() == 1
                    && candidate.kind() == StrikeKind.COMBAT_ENDS
                    && effect.subjectId().map(striker.id()::equals).orElse(false)) {
                return Optional.of("Forbids Strike: Combat Ends during round 1");
            }
            return Optional.empty();
        }))
.gameAction(GameActionDefinitionBuilder.create()
        .action(ActionDefinition.builder()
                .directed(true)
                .enterCombat()
                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                        CombatCarryoverSpec.Target.ACTING_MINION, "102228:press"))
                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                        CombatCarryoverSpec.Target.DEFENDING_MINION, "102228:no_sce_round1")))
        .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) ->
                StandardGameActions.minionTargetValidator(isReady()).test(av, valueStr)
                        && !av.controllerId().equals(
                                av.game().getView(UUID.fromString(valueStr.trim())).controllerId()))
        .assignable(...)
        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
```

### Attached Permanent Granting Passive Stats + Per-Combat Maneuver/Press
- Any `.combatEffect(...)` on a card with **empty `usableSteps`** is automatically promoted into every combat involving the attached minion by `CombatView.attachPermanentCombatEffects(...)`!
- Combine with `.attributeEffect(Attributes.STRENGTH, 1)` and `StandardGameActions.handProviderUsable()` so the attached copy cannot be re-played from play.

### Combat Cards: Strikes, Maneuvers, Presses
- Close-range hand strike with Fortitude-unpreventable + opposing weapon suppression:
  `StrikeDefinition.handStrikeBonus(id, bonusDamage, DamageType.NORMAL, false, false, true)` + `.onAttach(StandardCardsCombat::suppressOpposingWeaponDamage)` (see `Blood Fury` `100201`, `Blood Rage` `100208`).
- Dual maneuver + optional press in the same round:
  Set `.duration(CombatEffectDuration.ROUND)` and `.initialUses(-1)` with both `maneuverGrant` (`SINGLE_USE`) and `pressGrant` (`SINGLE_USE`) (see `Flash` `100744`).
- Limited additional strike:
  `StandardCardsCombat.limitedAdditionalStrikeEffect()` + `canGainLimitedAdditionalStrike()`.

### Follow-Up Decision Prompts (Resolution-Time Choices)
1. Define a constant ID in `StandardGameActions` (e.g. `RUTORS_HAND_DECISION = "101664:decision"`).
2. Build a `GameActionDefinition` using `OptionChoiceArgument` (or `EntityChoiceArgument`), `.use()`, `.usable((g, s) -> false)`.
3. Register it in `StandardGameActions.create(Cards)`.
4. Trigger it at resolution time via `openFollowUpPrompt(game, ID, controllerId, subjectId, parentActionId, extraAttrs)`.

### Scoped Usage Tracking (`View` — No New `Attributes` Needed)
Prefer `View`'s generic serialized usage trackers over single-card `Attributes.*_USED_*` constants:
- **Once per turn** (auto-cleared at unlock begin in `StandardTriggers`):
  `provider.isUsedThisTurn()` / `provider.markUsedThisTurn()` / `provider.clearUsedThisTurn()`
- **Once per game round** (auto-expires when `Attributes.ROUND` advances):
  `provider.isUsedInRound()` / `provider.markUsedInRound()` (or keyed `isUsedInRound("unlock")`)
- **Once per action** (auto-expires on next action):
  `provider.isUsedInAction()` / `provider.markUsedInAction()` (or keyed on `ActionView`)
- **Once per combat** (auto-expires on next combat):
  `provider.isUsedInCombat("cancel")` / `provider.markUsedInCombat("cancel")`
- **Once per combat round** (auto-expires on next round of combat):
  `subject.isUsedInCombatRound("101538")` / `subject.markUsedInCombatRound("101538")`

### Declarative Lifecycle Triggers (`TriggerDefinitionBuilder`)
Avoid adding hardcoded card hooks to `GameEventHandler`. Declare triggers directly on `CardBuilder`:
- `.onMinionLeaveReady()` — fires whenever a ready minion leaves `Region.READY` (`TORPOR`, `ASH_HEAP`, `REMOVED`, `UNCONTROLLED`, or controller oust). Inspect `context.toRegion()` and `context.previousControllerId()`. Use `TriggerSubjectScope.ATTACHED_HOST` + `.matchSubject(true)` for attached contracts (e.g. *Priority Contract* `101487`), or `TriggerSubjectScope.SELF` + `.matchSubject(false)` for table-wide watchers (*Tension in the Ranks* `101958`, *Frontal Assault* `100794`).
- `.onMinionEnterTorpor()` — fires when a minion enters `Region.TORPOR` (*Fame* `100698`, *Carver's Meat Packing* `100303`).
- `.onCardBurned()` — fires when any card/permanent/minion is burned to `Region.ASH_HEAP` (*Cursed Abattoir* `102313`).
- `.onCardLeavePlay()` — fires right before an in-play permanent leaves play (*Carver's Meat Packing* `100303`).

### Useful Existing Helpers (`StandardGameActions` & Domain Modules)
`StandardGameActions` is the public facade delegating to domain helper classes in `vtes-engine/src/main/java/net/vekn/vtes/effects/`:
- `MasterLocationActions`: hunting grounds, locations, resource-transfer masters (`locationPlay`, `huntingGroundPlay`, `clanHuntingGroundPlay`, `huntingGroundGainBlood`, `stealLocationAction`)
- `ArchetypeMasterActions`: archetype masters and post-event archetype hooks (`archetypeMaster`, `apply*Archetypes`)
- `PoliticalReferendumActions`: referendum target/allocation arguments, validators, and resolvers (`parseAllocations`, `playerPoolAllocationArgument`, `resolve*`)
- `CombatContinuationActions`: combat-card helpers, queued combat, animal retainers, discard-without-draw (`eligibleAnimalRetainersInHand`, `eligibleCombatCardsInHand`, `discardCardFromHandWithoutDraw`, `isFrenzyPlayedOnControlledSalubri`)
- `MinionActionResolvers`: minion action validators, transfer/steal/burn helpers, corruption counters, and action resolvers (`putPlayedActionCardInPlay`, `transferPermanentControl`, `burnInPlayCardAction`, `openFollowUpPrompt`, `addCorruptionCounter`, `applyNonCombatAggravatedDamage`)
- `ActionModifierReactionHelpers`: action-modifier/reaction helpers, follow-up decision prompts, and pre-resolution hooks (`burnPermanentToAshHeap`, `reduceBleedToZeroOnAttach`, `blockCostDecision`, `applyPreResolutionEffects`)
- Core helpers on `StandardGameActions`:
  - `putPlayedMasterInPlay(game, actionView, host)` / `discardPlayedMasterCard(game, actionView)`
  - `resolveEquipOrEmployAction(game, action, bloodCost, poolCost, life, effectLevel)`
  - `payPool(game, player, amount)` / `payBlood(vampire, amount)` / `gainBloodCapped(vampire, amount)`
  - `applyNonCombatAggravatedDamage(game, vampire, amount)`
  - `handProviderUsable()` (prevent in-play attached copies from showing play-from-hand actions)

---

## 3. Writing Fast Tests with `CardTestHarness`

`CardTestHarness` (`vtes-engine/src/test/java/net/vekn/vtes/cards/CardTestHarness.java`) caches one immutable `Environment` per JVM and provides fluent helpers:

```java
CardTestHarness t = CardTestHarness.threePlayer();
CardView vamp = t.spawnVampire(t.alice(), "201587", 6);
CardView target = t.spawnVampire(t.bob(), "201579", 4);
CardView card = t.spawnHandCard(t.alice(), "102228");

t.playAction(t.alice(), "102228_2", vamp, card, Arg.of(Attributes.TARGET_MINION, target));
t.resolveCurrentActionUnblocked();

CombatView combat = t.currentCombat();
t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
t.advanceCombatTo(CombatStep.PRESS);
t.pressFromEffect(t.alice(), "102228:press", "press", PressDirection.CONTINUE);
t.finishCombat();
```

---

## 4. Known Gotchas

- **`GameActionType.MODIFIER` on in-play Masters:** `GameActionDefinitionBuilder.modifier(...)` automatically appends `notPlayedModifierInAction(cardId)`. If a non-unique in-play Master allows *multiple copies* to each trigger once per action (e.g. *Haqim's Law: Retribution* `102226`), use `.use()` with `hasActiveAction()`, `hasImpulse()`, `isActingMinion()`, and track per-copy usage with `provider.isUsedInAction()` / `provider.markUsedInAction()`.
- **`StandardGameActions.BLEED` has no `TARGET_PLAYER` argument:** It targets prey automatically; call `t.declareBleed(player, minion)`.
- **Combat impulse after playing a combat card:** Playing a combat card passes combat impulse to the opponent. `CardTestHarness.maneuver*` / `press*` automatically call `passCombatImpulseTo(player)`.
- **`CombatStep.END_OF_COMBAT` window:** Combat pauses at `END_OF_COMBAT` (for cards like *Telepathic Tracking [AUS]*). Always drain via `t.finishCombat()` before asserting `currentCombat().isEmpty()`.
- **Verbose logs during test debugging:** Default test logging is `WARNING` for fast, clean runs. To temporarily inspect full `FINER` engine traces on a single test, pass `-Dtest.logging.config=src/test/resources/logging-verbose.properties`.
