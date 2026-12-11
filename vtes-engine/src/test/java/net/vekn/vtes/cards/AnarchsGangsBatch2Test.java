package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Anarchs Gangs ({@code Anarchs:PAG}) Batch 2 non-combat cards:
 * Border Skirmish ({@code 100240}), Ecstatic Agony ({@code 100611}),
 * Harass ({@code 100886}), Rapid Healing ({@code 101543}),
 * Smash and Grab ({@code 101809}), and Pack Tactics ({@code 101343}).
 */
class AnarchsGangsBatch2Test {

    private static final String ANATOLE = "200079"; // dom for AUS DEM OBF (cap 8)
    private static final String BRUNHILDE = "200224"; // ANI FOR PRO (cap 8)
    private static final String KARL = "200755"; // pre san FOR POT (cap 6)
    private static final String WAR_GHOUL = "102144"; // Ally
    private static final String RAVEN_SPY = "101550"; // Retainer
    private static final String PAPILLON = "101350"; // Master: Location

    @Test
    void allBatch2CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of("100240", "100611", "100886", "101543", "101809", "101343")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void borderSkirmishRequiresAnarchDirectsAllOtherMethuselahsDiscardsRandomAndUnlocksAtEndOfTurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), KARL, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), BRUNHILDE, 5);
        CardView carolVamp = t.spawnVampire(t.carol(), ANATOLE, 5);

        CardView skirmish = t.spawnHandCard(t.alice(), "100240");
        // Non-anarch cannot play Border Skirmish
        assertThat(t.usableActions(skirmish, aliceVamp)).isEmpty();

        // Make Alice's vampire an Anarch
        aliceVamp.set(Attributes.SECT, Sect.ANARCH.name());
        assertThat(t.usableActions(skirmish, aliceVamp)).hasSize(1);

        // Fill Bob and Carol's hands to 7 cards (+ 1 library card each) to verify discard does NOT draw/replace
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), "100886");
            t.spawnHandCard(t.carol(), "100886");
        }
        t.spawnLibraryCard(t.bob(), "100886");
        t.spawnLibraryCard(t.carol(), "100886");

        t.playAction(t.alice(), "100240", aliceVamp, skirmish);
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.isDirected()).isTrue();

        // Both Bob and Carol are in the blocking order for this multi-target directed action
        assertThat(action.blockingOrder()).containsExactly(t.bob().id(), t.carol().id());

        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();

        // Both Bob and Carol discarded 1 card each without replacement; Alice's vampire is locked
        assertThat(t.bob().hand()).hasSize(6);
        assertThat(t.bob().ashHeap()).hasSize(1);
        assertThat(t.bob().library()).hasSize(1);
        assertThat(t.carol().hand()).hasSize(6);
        assertThat(t.carol().ashHeap()).hasSize(1);
        assertThat(t.carol().library()).hasSize(1);
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aliceVamp.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isTrue();

        // Discard phase end unlocks the Anarch automatically
        t.enterDiscardPhase(t.alice());
        t.enterUnlockPhase(t.bob());
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(aliceVamp.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isFalse();
        assertThat(bobVamp.region()).isEqualTo(Region.READY);
        assertThat(carolVamp.region()).isEqualTo(Region.READY);
    }

    @Test
    void ecstaticAgonyBoostsStrengthByPrevRoundDamageAndSuperiorGrantsConditionalContinuePress() {
        // 1. Superior [AUS]: attaches to acting vampire, grants +X strength in next round and conditional press
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), ANATOLE, 8);
        CardView bobVamp = t.spawnVampire(t.bob(), KARL, 6);
        bobVamp.set(Attributes.STRENGTH, 2); // deals 2 hand damage in round 1

        CardView agony = t.spawnHandCard(t.alice(), "100611");
        t.playAction(t.alice(), "100611_2", aliceVamp, agony);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();

        assertThat(agony.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceVamp.attachedViews()).anyMatch(v -> agony.id().equals(v.id()));
        assertThat(agony.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        // Round 1: no previous-round damage -> base strength 1
        assertThat(combat.effectiveStrength(aliceVamp.id())).isEqualTo(1);

        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Alice took 2 unprevented damage in Round 1 -> superior press is available
        assertThat(combat.damageInflictedThisRound(aliceVamp.id())).isEqualTo(2);
        assertThat(combat.availablePressGrants(aliceVamp.id()))
                .anyMatch(p -> "100611:press".equals(p.grant().grantId()));

        t.pressFromEffect(t.alice(), "100611:press", "100611:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Round 2: Alice gets +2 strength from the 2 damage taken in Round 1 (1 + 2 = 3)
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.effectiveStrength(aliceVamp.id())).isEqualTo(3);

        // Round 2: press is already spent once-per-combat anyway
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(combat.availablePressGrants(aliceVamp.id()))
                .noneMatch(p -> "100611:press".equals(p.grant().grantId()));
        t.finishCombat();

        // 2. Negative check: [AUS] cannot press when 0 damage was inflicted this round
        CombatView combatNoDmg = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        combatNoDmg.setRange(CombatRange.LONG);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(combatNoDmg.damageInflictedThisRound(aliceVamp.id())).isZero();
        assertThat(combatNoDmg.availablePressGrants(aliceVamp.id()))
                .noneMatch(p -> "100611:press".equals(p.grant().grantId()));
        t.finishCombat();

        // 3. Inferior [aus]: boosts strength in round 2, does NOT grant press
        CardTestHarness tInf = CardTestHarness.threePlayer();
        CardView aliceInf = tInf.spawnVampire(tInf.alice(), ANATOLE, 8);
        CardView bobInf = tInf.spawnVampire(tInf.bob(), KARL, 6);
        CardView agonyInf = tInf.spawnHandCard(tInf.alice(), "100611");
        tInf.playAction(tInf.alice(), "100611", aliceInf, agonyInf);
        tInf.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tInf.passAllActionImpulse();
        assertThat(agonyInf.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_INFERIOR);

        CombatView combatInf = tInf.startCombatAtStep(aliceInf, bobInf, CombatStep.CHOOSE_STRIKES, tInf.alice());
        tInf.chooseStrike(tInf.alice(), StrikeKind.HAND_STRIKE);
        tInf.chooseStrike(tInf.bob(), StrikeKind.HAND_STRIKE);
        tInf.advanceCombatTo(CombatStep.PRESS);
        assertThat(combatInf.damageInflictedThisRound(aliceInf.id())).isEqualTo(1);
        assertThat(combatInf.availablePressGrants(aliceInf.id()))
                .noneMatch(p -> "100611:press".equals(p.grant().grantId()));
        tInf.finishCombat();
    }

    @Test
    void harassTargetsLowBloodVampireOrLockedMinionCarriesOverContinuePressAndFizzlesIfTargetBecomesInvalid() {
        // 1. Target validation & continue press carryover on vampire with <= 3 blood
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), KARL, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), BRUNHILDE, 4);
        CardView harass = t.spawnHandCard(t.alice(), "100886");

        // Unlocked vampire with 4 blood -> not usable
        assertThat(t.usableActions(harass, aliceVamp)).isEmpty();

        // Drop to 3 blood -> usable
        bobVamp.set(Attributes.BLOOD, 3);
        assertThat(t.usableActions(harass, aliceVamp)).hasSize(1);

        t.playAction(t.alice(), "100886", aliceVamp, harass,
                Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(combat.availablePressGrants(aliceVamp.id()))
                .anyMatch(p -> "100886:press".equals(p.grant().grantId())
                        && p.direction() == PressDirection.CONTINUE);
        t.pressFromEffect(t.alice(), "100886:press", "100886:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // 2. Locked ally is also a legal target
        CardTestHarness tAlly = CardTestHarness.threePlayer();
        CardView aliceAllyActor = tAlly.spawnVampire(tAlly.alice(), KARL, 5);
        CardView bobAlly = tAlly.spawnAlly(tAlly.bob(), WAR_GHOUL, 3);
        CardView harassAlly = tAlly.spawnHandCard(tAlly.alice(), "100886");
        assertThat(tAlly.usableActions(harassAlly, aliceAllyActor)).isEmpty();
        bobAlly.set(Attributes.LOCKED, true);
        assertThat(tAlly.usableActions(harassAlly, aliceAllyActor)).hasSize(1);

        // 3. Ruling [LSJ 20070411]: target gains blood above 3 and is unlocked before resolution -> fizzles
        CardTestHarness tFizzle = CardTestHarness.threePlayer();
        CardView aliceF = tFizzle.spawnVampire(tFizzle.alice(), KARL, 5);
        CardView bobF = tFizzle.spawnVampire(tFizzle.bob(), BRUNHILDE, 3);
        CardView harassF = tFizzle.spawnHandCard(tFizzle.alice(), "100886");
        tFizzle.playAction(tFizzle.alice(), "100886", aliceF, harassF,
                Arg.of(Attributes.TARGET_MINION, bobF.id()));
        tFizzle.advanceActionTo(ActionState.SELECT_BLOCKERS);
        bobF.set(Attributes.BLOOD, 4);
        tFizzle.passAllActionImpulse();

        assertThat(tFizzle.game().view().currentCombat()).isEmpty();
    }

    @Test
    void rapidHealingRescuesFromTorporAtZeroBloodCostGainsBloodAtSuperiorAndOffersDiablerieOnBlock() {
        // 1. Inferior [for]: leaves torpor at +1 stealth without paying blood
        CardTestHarness tInf = CardTestHarness.threePlayer();
        CardView readyVamp = tInf.spawnVampire(tInf.alice(), ANATOLE, 4);
        CardView torporVamp = tInf.spawnTorporVampire(tInf.alice(), ANATOLE, 0);
        CardView rhInf = tInf.spawnHandCard(tInf.alice(), "101543");

        assertThat(tInf.usableActions(rhInf, readyVamp)).isEmpty();
        // Locked torpor vampire cannot act
        assertThat(tInf.usableActions(rhInf, torporVamp)).isEmpty();
        torporVamp.set(Attributes.LOCKED, false);
        assertThat(tInf.usableActions(rhInf, torporVamp)).hasSize(1); // Anatole has inferior for

        tInf.playAction(tInf.alice(), "101543", torporVamp, rhInf);
        assertThat(tInf.currentAction().stealth()).isEqualTo(1);
        tInf.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tInf.passAllActionImpulse();

        assertThat(torporVamp.region()).isEqualTo(Region.READY);
        assertThat(torporVamp.integerValue(Attributes.BLOOD, 0).value()).isZero();

        // 2. Superior [FOR]: leaves torpor and gains 1 blood from the blood bank
        CardTestHarness tSup = CardTestHarness.threePlayer();
        CardView torporKarl = tSup.spawnTorporVampire(tSup.alice(), KARL, 0);
        torporKarl.set(Attributes.LOCKED, false);
        CardView rhSup = tSup.spawnHandCard(tSup.alice(), "101543");
        assertThat(tSup.usableActions(rhSup, torporKarl)).hasSize(2);

        tSup.playAction(tSup.alice(), "101543_2", torporKarl, rhSup);
        tSup.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tSup.passAllActionImpulse();

        assertThat(torporKarl.region()).isEqualTo(Region.READY);
        assertThat(torporKarl.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(1);

        // 3. Blocked Rapid Healing: no combat, blocking vampire is offered diablerie prompt
        CardTestHarness tBlock = CardTestHarness.threePlayer();
        CardView torporBlocked = tBlock.spawnTorporVampire(tBlock.alice(), KARL, 1);
        torporBlocked.set(Attributes.LOCKED, false);
        CardView bobBlocker = tBlock.spawnVampire(tBlock.bob(), ANATOLE, 4); // has +1 intercept
        CardView rhBlock = tBlock.spawnHandCard(tBlock.alice(), "101543");

        tBlock.playAction(tBlock.alice(), "101543_2", torporBlocked, rhBlock);
        tBlock.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tBlock.passActionImpulseTo(tBlock.bob()).declareBlock(tBlock.bob(), bobBlocker);
        tBlock.passActionImpulse(tBlock.bob()).declareBlocked(tBlock.alice());
        tBlock.passAllActionImpulse();

        assertThat(tBlock.game().view().currentCombat()).isEmpty();
        assertThat(tBlock.game().view().currentGameAction())
                .isPresent()
                .get()
                .satisfies(p -> {
                    assertThat(p.controllerId()).isEqualTo(tBlock.bob().id());
                    assertThat(p.definition().id())
                            .isEqualTo(StandardGameActions.SELF_RESCUE_BLOCKED_DIABLERIE);
                });
    }

    @Test
    void smashAndGrabBurnsAllyOrRetainerLifeBleedsAndBurnsPredatorOrPreyLocation() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aniAnarch = t.spawnVampire(t.alice(), BRUNHILDE, 5);
        CardView demAnarch = t.spawnVampire(t.alice(), ANATOLE, 5);
        CardView potAnarch = t.spawnVampire(t.alice(), KARL, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), KARL, 5);

        CardView sg = t.spawnHandCard(t.alice(), "101809");
        // Non-anarchs cannot play Smash and Grab
        assertThat(t.usableActions(sg, aniAnarch)).isEmpty();
        assertThat(t.usableActions(sg, demAnarch)).isEmpty();
        assertThat(t.usableActions(sg, potAnarch)).isEmpty();

        aniAnarch.set(Attributes.SECT, Sect.ANARCH.name());
        demAnarch.set(Attributes.SECT, Sect.ANARCH.name());
        potAnarch.set(Attributes.SECT, Sect.ANARCH.name());

        // [ani] Burns 2 life from ally (3 -> 1) and burns 1-life retainer to Ash Heap
        CardView bobAlly = t.spawnAlly(t.bob(), WAR_GHOUL, 3);
        CardView bobRetainer = t.attachInPlayCard(t.bob(), bobVamp, RAVEN_SPY);
        bobRetainer.set(Attributes.LIFE, 1);

        t.playAction(t.alice(), "101809", aniAnarch, sg,
                Arg.of(Attributes.TARGET_CARD, bobAlly.id()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(bobAlly.integerValue(Attributes.LIFE, 0).value()).isEqualTo(1);
        assertThat(bobAlly.region()).isEqualTo(Region.READY);

        aniAnarch.set(Attributes.LOCKED, false);
        CardView sgRet = t.spawnHandCard(t.alice(), "101809");
        t.playAction(t.alice(), "101809", aniAnarch, sgRet,
                Arg.of(Attributes.TARGET_CARD, bobRetainer.id()));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(bobRetainer.region()).isEqualTo(Region.ASH_HEAP);

        // [dem] Bleed with +1 bleed (base 1 + 1 = 2 pool)
        int bobPoolBefore = t.bob().pool();
        CardView sgDem = t.spawnHandCard(t.alice(), "101809");
        t.playAction(t.alice(), "101809_2", demAnarch, sgDem);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // [pot] Only predator/prey locations are valid; Alice's own location is NOT usable
        CardView sgPot = t.spawnHandCard(t.alice(), "101809");
        CardView aliceLoc = t.spawnInPlayCard(t.alice(), PAPILLON);
        assertThat(t.usableActions(sgPot, potAnarch)).isEmpty();
        assertThat(aliceLoc.region()).isEqualTo(Region.IN_PLAY);

        // Prey (Bob) location can be burned
        CardView bobLoc = t.spawnInPlayCard(t.bob(), PAPILLON);
        assertThat(t.usableActions(sgPot, potAnarch)).hasSize(1);
        t.playAction(t.alice(), "101809_3", potAnarch, sgPot,
                Arg.of(Attributes.TARGET_CARD, bobLoc.id()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Predator (Carol) location can also be burned
        potAnarch.set(Attributes.LOCKED, false);
        CardView carolLoc = t.spawnInPlayCard(t.carol(), PAPILLON);
        CardView sgPotPred = t.spawnHandCard(t.alice(), "101809");
        t.playAction(t.alice(), "101809_3", potAnarch, sgPotPred,
                Arg.of(Attributes.TARGET_CARD, carolLoc.id()));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(carolLoc.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void packTacticsGrantsInterceptDelaysReplacementAndExcludesElderIntervention() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), KARL, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), KARL, 4);

        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.bob(), "101343");
        }
        CardView packTactics = t.spawnHandCard(t.bob(), "101343");
        CardView elderIntervention = t.spawnHandCard(t.bob(), "100618");
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.bob(), "101343");
        }
        assertThat(t.bob().hand()).hasSize(7);

        // Not usable on undirected Hunt
        t.playAction(t.alice(), StandardGameActions.HUNT, aliceVamp, null)
                .advanceActionTo(ActionState.SELECT_BLOCKERS);
        assertThat(t.usableActions(packTactics, bobVamp)).isEmpty();
        t.passAllActionImpulse();

        // Usable on bleed directed at Bob
        aliceVamp.set(Attributes.LOCKED, false);
        aliceVamp.set(Attributes.STEALTH, 1);
        t.declareBleed(t.alice(), aliceVamp);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), bobVamp);

        List<GameActionDefinition> ptDefs = t.usableActions(packTactics, bobVamp);
        assertThat(ptDefs).hasSize(1);
        t.playAction(t.bob(), ptDefs.getFirst().id(), bobVamp, packTactics);

        assertThat(t.currentAction().intercept()).isEqualTo(2);
        assertThat(bobVamp.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
        // Delayed replacement: hand stays at 6 during the action
        assertThat(t.bob().hand()).hasSize(6);
        // Same vampire cannot also play Elder Intervention during this action
        assertThat(t.usableActions(elderIntervention, bobVamp)).isEmpty();

        // Resolve action -> delayed replacement triggers after action ends
        t.passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .resolveHandStrikeCombat();

        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.bob().hand()).hasSize(7);
        assertThat(elderIntervention.region()).isEqualTo(Region.HAND);
    }
}
