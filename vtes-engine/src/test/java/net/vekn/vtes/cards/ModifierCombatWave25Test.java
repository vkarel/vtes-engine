package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 25 — the final 9 {@code Action Modifier / Combat} cards:
 * <ul>
 *   <li>{@code 100174} — Blade Clot</li>
 *   <li>{@code 100584} — Draught of the Soul</li>
 *   <li>{@code 101075} — Lay Low</li>
 *   <li>{@code 101382} — Penitent Resilience</li>
 *   <li>{@code 101479} — Predator's Transformation</li>
 *   <li>{@code 101736} — Shadow Boxing</li>
 *   <li>{@code 101797} — Slake the Thirst</li>
 *   <li>{@code 101836} — Soul Stealing</li>
 *   <li>{@code 101928} — Taking the Skin: Minion</li>
 * </ul>
 */
class ModifierCombatWave25Test {

    private static final String VAMPIRE_ANARCH = "200024"; // Anarch vampire
    private static final String VAMPIRE_IND = "200001";    // Generic vampire

    @Test
    void shouldRegisterAllNineActionModifierCombatCardsAsImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : new String[]{
                "100174", "100584", "101075", "101382", "101479",
                "101736", "101797", "101836", "101928"}) {
            assertThat(t.cards().byId(id).isImplemented()).as("card %s", id).isTrue();
        }
    }

    @Test
    void shouldPlaceClotCountersTorporInUnlockAndClearOnOlderRescueWithBladeClot() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 5);
        anarch.set(Attributes.SECT, Sect.ANARCH);
        CardView victim = t.spawnVampire(t.bob(), VAMPIRE_IND, 0);
        victim.set(Attributes.CAPACITY, 8);
        victim.moveTo(Region.TORPOR);
        CardView opponent = t.spawnVampire(t.bob(), VAMPIRE_IND, 5);
        opponent.set(Attributes.CAPACITY, 5);
        CardView olderRescuer = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 6);
        olderRescuer.set(Attributes.CAPACITY, 8);

        // Give Alice Blade Clot in hand and diablerize victim (cap 8 >= 7)
        CardView bladeClot = t.spawnHandCard(t.alice(), "100174");
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, anarch, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, victim.id().toString()));
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse();

        // Action is now in POST_ACTION (before Blood Hunt polling) — play Blade Clot!
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        t.playAction(t.alice(), "100174:mod", anarch, bladeClot);
        assertThat(bladeClot.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bladeClot.optionalInteger(Attributes.CLOT_COUNTERS, 0)).isEqualTo(3);

        // Finish the Blood Hunt referendum first, then finish post-action so diablerie closes cleanly
        if (t.game().view().currentReferendum().isPresent()) {
            t.advanceReferendumTo(ReferendumState.POLLING);
            t.passReferendumImpulse(t.alice());
            t.passReferendumImpulse(t.bob());
            if (t.game().view().currentReferendum().isPresent()) {
                t.passReferendumImpulse(t.alice());
                t.passReferendumImpulse(t.bob());
            }
        }
        t.passAllActionImpulse();

        // Now start combat where anarch deals hand strike damage to opponent
        anarch.set(Attributes.LOCKED, false);
        CombatView combat = t.startStandaloneCombat(anarch, opponent);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(combat.optionalBoolean(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING, false)).isTrue();
        t.playAction(t.alice(), "100174:move_clot", t.alice(), bladeClot);
        assertThat(bladeClot.optionalInteger(Attributes.CLOT_COUNTERS, 0)).isEqualTo(2);
        assertThat(opponent.optionalInteger(Attributes.CLOT_COUNTERS, 0)).isEqualTo(1);
        t.finishCombat();

        // During Bob's unlock phase, opponent with clot counter goes to torpor
        t.enterUnlockPhase(t.bob());
        assertThat(opponent.region()).isEqualTo(Region.TORPOR);

        // Older vampire (cap 8 > cap 5) rescues opponent -> clot counter is burned!
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.RESCUE, olderRescuer, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, opponent.id().toString()));
        t.resolveCurrentActionUnblocked();
        if (t.game().view().currentGameAction().isPresent()) {
            t.provideArg(t.bob(), Attributes.RESCUE_ACTOR_BLOOD, "2");
        }
        assertThat(opponent.region()).isEqualTo(Region.READY);
        assertThat(opponent.optionalInteger(Attributes.CLOT_COUNTERS, 0)).isZero();
    }

    @Test
    void shouldGainBloodAttachInterceptAndConditionalBleedWithDraughtOfTheSoul() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView killer = t.spawnVampire(t.alice(), VAMPIRE_IND, 2);
        killer.set(Attributes.CAPACITY, 7);
        killer.set(Disciplines.AUSPEX, "SUPERIOR");
        killer.set(Disciplines.QUIETUS, "SUPERIOR");
        CardView preyVamp = t.spawnVampire(t.bob(), VAMPIRE_IND, 0);
        preyVamp.set(Attributes.CAPACITY, 5);
        CardView draught = t.spawnHandCard(t.alice(), "100584");

        // Combat where killer burns preyVamp (e.g. aggravated damage at 0 blood)
        CombatView combat = t.startStandaloneCombat(killer, preyVamp);
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                preyVamp.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.AGGRAVATED_DAMAGE));
        t.playAction(t.alice(), "100584:sup_combat", killer, draught);
        assertThat(killer.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.resolveHandStrikeCombat();

        assertThat(draught.region()).isEqualTo(Region.IN_PLAY);
        assertThat(killer.attachedViews()).contains(draught);
        assertThat(killer.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // Bleed Bob (burned vampire's controller) -> +1 bleed (2 total)
        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), killer);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void shouldMoveAnarchToUncontrolledInsteadOfBurningOnPassedBloodHuntWithLayLow() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 5);
        anarch.set(Attributes.SECT, Sect.ANARCH);
        CardView equipment = t.spawnInPlayCard(t.alice(), "100008"); // .44 Magnum attached
        anarch.attachView(equipment);
        CardView prince = t.spawnVampire(t.bob(), VAMPIRE_IND, 6);
        prince.set(Attributes.TITLE, Title.PRINCE); // 2 votes
        CardView layLow = t.spawnHandCard(t.alice(), "101075");

        // Start a Blood Hunt referendum targeting Alice's Anarch
        ReferendumView ref = StandardGameActions.startBloodHuntReferendum(t.game(), anarch, t.alice().id());
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), prince, VoteSide.FOR, 2);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());

        // Referendum passed, burn deferred for Lay Low in POST_REFERENDUM!
        assertThat(ref.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        assertThat(anarch.region()).isEqualTo(Region.READY);

        t.playAction(t.alice(), "101075", anarch, layLow);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        assertThat(anarch.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(anarch.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(anarch.attachedViews()).contains(equipment);
        assertThat(layLow.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldForbidChosenBlockerAndTreatAggravatedAsNormalWithPenitentResilience() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        actor.set(Disciplines.FORTITUDE, "SUPERIOR");
        actor.set(Disciplines.OBEAH, "SUPERIOR");
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE_IND, 5);
        CardView pr1 = t.spawnHandCard(t.alice(), "101382");

        // [FOR][OBE] as action announced: chosen blocker cannot block
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t.playAction(t.alice(), "101382:sup", actor, pr1,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, blocker.id().toString()));
        assertThat(t.currentAction().isBlockingForbidden(blocker)).isTrue();
        t.resolveCurrentActionUnblocked();

        // [for][obe] in combat: treats aggravated damage as normal
        CardView pr2 = t.spawnHandCard(t.alice(), "101382");
        blocker.set(Attributes.AGGRAVATED_HAND_DAMAGE, true);
        CombatView combat = t.startStandaloneCombat(actor, blocker);
        t.playAction(t.alice(), "101382:for_obe", actor, pr2);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        // Normal damage mends 1 blood instead of sending straight to torpor
        assertThat(combat.pendingRegionChange(actor.id())).isEmpty();
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void shouldGrantStealthCancelFrenzyAndBurnPreyPoolWithPredatorsTransformation() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        actor.set(Disciplines.ABOMBWE, "SUPERIOR");
        CardView preyVamp = t.spawnVampire(t.bob(), VAMPIRE_IND, 0);
        CardView ptStealth = t.spawnHandCard(t.alice(), "101479");
        CardView ptBurn = t.spawnHandCard(t.alice(), "101479");

        // [abo] as action announced: +1 stealth
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "101479:inf_mod", actor, ptStealth);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // [ABO] in combat after burning prey's minion -> prey burns 2 pool
        int bobPoolBefore = t.bob().pool();
        CombatView combat = t.startStandaloneCombat(actor, preyVamp);
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                preyVamp.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.AGGRAVATED_DAMAGE));
        t.playAction(t.alice(), "101479:sup_combat", actor, ptBurn);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void shouldManeuverAndContinueActionWhenBlockerNotReadyWithShadowBoxing() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        actor.set(Disciplines.OBFUSCATE, "SUPERIOR");
        actor.set(Disciplines.POTENCE, "SUPERIOR");
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE_IND, 0);
        CardView sbContinue = t.spawnHandCard(t.alice(), "101736");
        CardView sbManeuver = t.spawnHandCard(t.alice(), "101736");

        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        CombatView combat = t.bleedAndBlock(t.alice(), actor, t.bob(), blocker);

        // In DETERMINE_RANGE at LONG range, maneuver to close is usable and returns combat to CLOSE
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        t.playAction(t.alice(), "101736:maneuver", actor, sbManeuver);
        t.maneuver(t.alice(), t.findCombatEffect("101736:maneuver").id(), "maneuver", CombatRange.CLOSE);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Blocker is now in torpor (not ready) -> POST_BLOCK opens for Alice to play Shadow Boxing [OBF][POT]!
        assertThat(blocker.region()).isEqualTo(Region.TORPOR);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_BLOCK);
        t.playAction(t.alice(), "101736:sup", actor, sbContinue);
        // 5 initial - 1 hand strike taken in combat - 1 burned by Shadow Boxing = 3
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        // Action continues as if unblocked (BLOCKS_DECLINED) and resolves bleed against Bob!
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void shouldShareBloodGainWithCircleBrotherUsingSlakeTheThirst() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bb1 = t.spawnVampire(t.alice(), VAMPIRE_IND, 2);
        bb1.set(Card.CLAN, "Blood Brothers");
        bb1.set(Attributes.CAPACITY, 6);
        bb1.set(Disciplines.SANGUINUS, "SUPERIOR");
        CardView bb2 = t.spawnVampire(t.alice(), VAMPIRE_IND, 1);
        bb2.set(Card.CLAN, "Blood Brothers");
        bb2.set(Attributes.CAPACITY, 6);
        CardView slake = t.spawnHandCard(t.alice(), "101797");

        // bb1 hunts (gains 1 blood -> LAST_BLOOD_GAINED == 1) -> POST_ACTION opens for Slake the Thirst [SAN]
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, bb1, null);
        t.advanceActionTo(ActionState.POST_ACTION);

        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        t.playAction(t.alice(), "101797:mod_post", bb1, slake,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bb2.id().toString()));
        assertThat(bb1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(bb2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void shouldGainHalfBurnedPreyCapacityWithSoulStealingAndAttachSkinWithTakingTheSkinMinion() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMPIRE_IND, 1);
        vamp.set(Attributes.CAPACITY, 8);
        vamp.set(Disciplines.NECROMANCY, "SUPERIOR");
        vamp.set(Disciplines.ABOMBWE, "INFERIOR");
        vamp.set(Attributes.LOCKED, true);
        CardView preyVamp = t.spawnVampire(t.bob(), VAMPIRE_IND, 0);
        preyVamp.set(Attributes.CAPACITY, 7);
        CardView soulStealing = t.spawnHandCard(t.alice(), "101836");
        CardView skin = t.spawnHandCard(t.alice(), "101928");

        CombatView combat = t.startStandaloneCombat(vamp, preyVamp);
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                preyVamp.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.AGGRAVATED_DAMAGE));

        // Soul Stealing [NEC]: floor(7 / 2) = 3 blood gained
        t.playAction(t.alice(), "101836:combat", vamp, soulStealing);
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Pass Bob's combat impulse back to Alice, then play Taking the Skin: Minion [abo]
        t.passCombatImpulse(t.bob());
        t.playAction(t.alice(), "101928:combat", vamp, skin);
        t.resolveHandStrikeCombat();

        assertThat(skin.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vamp.attachedViews()).contains(skin);
        assertThat(vamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), vamp);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Burn Taking the Skin: Minion during controller's discard phase
        t.enterDiscardPhase(t.alice());
        assertThat(skin.region()).isEqualTo(Region.ASH_HEAP);
    }
}
