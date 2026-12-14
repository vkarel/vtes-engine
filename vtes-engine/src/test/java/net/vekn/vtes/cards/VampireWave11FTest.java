package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;

import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 11F Group 2 crypt vampires (14 Group 2 Part 1 special-text vampires:
 * {@code 200149}, {@code 200152}, {@code 200268}, {@code 200310}, {@code 200367}, {@code 200425},
 * {@code 200459}, {@code 200491}, {@code 200534}, {@code 200607}, {@code 200652}, {@code 200659},
 * {@code 200666}, {@code 200780}).
 */
class VampireWave11FTest {

    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment, weapon, 2 pool)
    private static final String CARD_ALAMUT = "100037";         // Alamut (Master location)
    private static final String CARD_ANCILLA_EMP = "100065";    // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String VAMP_NEFERTITI = "201042";      // Nefertiti (Ministry, cap 10)
    private static final String VAMP_TREMERE_ANTI = "200246";   // Carmen (Sabbat Tremere antitribu, cap 5)
    private static final String VAMP_MINISTRY = "200777";       // Khalil Anvari (Ministry, cap 3)
    private static final String VAMP_PRINCE = "200680";         // Javier Montoya (Prince of Barcelona, cap 9)
    private static final String VAMP_SABBAT_SMALL = "200003";   // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_PRISCUS = "200771";        // Kendrick (Sabbat Priscus, cap 7)

    @Test
    void augustusAyeleaChasAndDamaskenosWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView augustus = t.spawnVampire(t.alice(), "200149", 11);
        CardView ayelea = t.spawnVampire(t.alice(), "200152", 10);
        CardView chas = t.spawnVampire(t.alice(), "200268", 4);
        CardView damaskenos = t.spawnVampire(t.alice(), "200310", 6);
        CardView aliceVictim = t.spawnVampire(t.alice(), VAMP_SABBAT_SMALL, 2);
        CardView nefertiti = t.spawnVampire(t.alice(), VAMP_NEFERTITI, 10);

        CardView bobTremAnti = t.spawnVampire(t.bob(), VAMP_TREMERE_ANTI, 5);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 9);
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 3);
        CardView bobMaster = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();
        t.enterMinionPhase(t.alice());

        // Augustus Giovanni (200149): revive controlled vampire burned since last turn from ash heap to ready (0 blood, 1 pool)
        t.pushAndHandle(Events.burnPermanent(aliceVictim.id(), Region.ASH_HEAP));
        t.game().reconcile();
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "200149:revive_vampire", augustus, augustus,
                CardTestHarness.Arg.of(CryptCardsAmToAz.AUGUSTUS_TARGET_VAMPIRE, aliceVictim));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(aliceVictim.region()).isEqualTo(Region.READY);
        assertThat(aliceVictim.blood()).isZero();
        aliceVictim.set(Attributes.BLOOD, 1); // satisfy empty-vampire mandatory hunt before next test action

        // Ayelea, The Manipulator (200152): D action steals Tremere antitribu until end of controller's next turn
        t.playAction(t.alice(), "200152:steal_tremere_anti", ayelea, ayelea,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTremAnti));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTremAnti.controllerId()).isEqualTo(t.alice().id());
        // End of current turn (turn 1): still controlled by Alice
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        StandardGameActions.returnEndOfTurnTemporaryControlMinions(t.game());
        assertThat(bobTremAnti.controllerId()).isEqualTo(t.alice().id());
        // End of Alice's next turn (turn 2): returns to Bob
        StandardGameActions.returnEndOfTurnTemporaryControlMinions(t.game());
        assertThat(bobTremAnti.controllerId()).isEqualTo(t.bob().id());

        // Chas Giovanni Tello (200268): +1 strength vs titled vampire; other Methuselah discards master card out-of-turn to fail action
        CombatView chasCombat = t.startStandaloneCombat(chas, bobPrince);
        assertThat(chasCombat.effectiveStrength(chas.id())).isEqualTo(2);
        chasCombat.enterEndOfCombat();
        t.finishCombat();

        t.enterMinionPhase(t.alice());
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        int bobPoolBeforeChas = t.bob().pool();
        t.playAction(t.alice(), StandardGameActions.BLEED, chas, chas);
        t.playAction(t.bob(), "200268:cancel_action", t.bob(), chas,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobMaster));
        assertThat(bobMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)).isTrue();
        assertThat(t.bob().masterActions()).isZero();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeChas);

        // Damaskenos (200310): Prince of Cairo -> ready Ministry burn 1 blood; Malkavian Justicar -> ready Ministry burn 2 blood
        int ministryBefore = bobMinistry.blood();
        damaskenos.set(Attributes.TITLE, Title.PRINCE);
        damaskenos.set(Attributes.CITY, "Cairo");
        t.pushAndHandle(Events.checkGameState());
        assertThat(bobMinistry.blood()).isEqualTo(ministryBefore - 1);
        assertThat(nefertiti.blood()).isEqualTo(9);

        damaskenos.set(Attributes.TITLE, Title.JUSTICAR);
        t.pushAndHandle(Events.checkGameState());
        assertThat(bobMinistry.blood()).isEqualTo(ministryBefore - 3);
        assertThat(nefertiti.blood()).isEqualTo(7);
    }

    @Test
    void donatienEnzoFatimaGaelAndGratianoWork() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView donatien = t.spawnVampire(t.alice(), "200367", 9);
        CardView fatima = t.spawnVampire(t.alice(), "200459", 8);
        CardView gael = t.spawnVampire(t.alice(), "200491", 6);
        CardView gratiano = t.spawnVampire(t.alice(), "200534", 8);

        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_SABBAT_SMALL, 2);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 9);
        CardView carolVamp = t.spawnVampire(t.carol(), VAMP_MINISTRY, 3);
        CardView carolEnzo = t.spawnVampire(t.carol(), "200425", 8);

        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView bobPol1 = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        CardView bobPol2 = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // Donatien (200367): bleed non-prey Carol after Carol attempted an unsuccessful bleed
        t.enterMinionPhase(t.carol());
        t.playAction(t.carol(), StandardGameActions.BLEED, carolVamp, carolVamp);
        t.currentAction().failAction();
        t.pushAndHandle(Events.checkGameState());
        t.enterMinionPhase(t.alice());
        int carolPoolBefore = t.carol().pool();
        t.playAction(t.alice(), "200367:bleed_failed_bleeder", donatien, donatien,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 2); // Donatien has innate +1 bleed

        // Enzo Giovanni (200425): cross-table block political actions; +1 intercept vs non-Prince/Justicar/Inner Circle political actions
        t.enterMinionPhase(t.bob());
        t.playFirstUsableAction(t.bob(), bobSmall, bobPol1);
        assertThat(t.currentAction().allowsPassiveCrossTableBlock(carolEnzo)).isTrue();
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), bobSmall, carolEnzo))
                .isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(cur.impulsePlayerId().orElseThrow()));
        }

        // Prince political action: Enzo gets 0 bonus intercept; Gratiano (200534) gets 2 Priscus ballots (+1 ballot)
        t.playFirstUsableAction(t.bob(), bobPrince, bobPol2);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), bobPrince, carolEnzo))
                .isZero();
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(t.currentReferendum().totalBallotsForMinion(gratiano)).isEqualTo(2);
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(cur.impulsePlayerId().orElseThrow()));
        }

        // Gaël Pilet (200491): intercept capped at 1 even with extra intercept
        t.enterMinionPhase(t.bob());
        bobSmall.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), StandardGameActions.BLEED, bobSmall, bobSmall);
        gael.set(Attributes.INTERCEPT, 3);
        assertThat(ActionModifier.clampBlockerIntercept(t.game(), t.currentAction(), gael, 3)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Fatima al-Faqadi (200459): once/combat before range, equip a weapon from hand paying normal cost
        CombatView fatimaCombat = t.startCombatAtStep(fatima, bobSmall, CombatStep.BEFORE_RANGE, t.alice());
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "200459:combat_equip_weapon", t.alice(), fatima,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceMagnum));
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 2);
        assertThat(fatima.attachedViews()).anyMatch(v -> v.id().equals(aliceMagnum.id()));
        fatimaCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void howlerJackJackoJalalAndKhaytallWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView howler = t.spawnVampire(t.alice(), "200607", 8);
        CardView jack = t.spawnVampire(t.alice(), "200652", 6);
        CardView jacko = t.spawnVampire(t.alice(), "200659", 8);
        CardView jalal = t.spawnVampire(t.alice(), "200666", 6);
        CardView khaytall = t.spawnVampire(t.alice(), "200780", 9);

        CardView howlerMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        howlerMagnum.moveTo(Region.READY);
        howler.attachView(howlerMagnum);
        CardView aliceAlamut = t.spawnHandCard(t.alice(), CARD_ALAMUT);
        CardView alicePol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 9);
        CardView bobPriscus = t.spawnVampire(t.bob(), VAMP_PRISCUS, 7);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_SABBAT_SMALL, 2);
        t.game().reconcile();

        // Howler (200607): 1 optional maneuver each combat; cannot use weapons
        CombatView howlerCombat = t.startCombatAtStep(howler, bobSmall, CombatStep.DETERMINE_RANGE, t.alice());
        assertThat(howlerCombat.availableManeuverGrants(howler.id()))
                .anyMatch(g -> "200607:maneuver".equals(g.grant().grantId()));
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.alice(), howlerMagnum))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Howler cannot use weapons");
        howlerCombat.enterEndOfCombat();
        t.finishCombat();

        // Jack (200652): lock during master phase to reduce next Master location cost by 1 pool
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        t.playAction(t.alice(), "200652:lock_location_discount", t.alice(), jack);
        assertThat(jack.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        CardCostCalculator.EffectiveCost locCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), aliceAlamut.card(), aliceAlamut, GameActionType.MASTER,
                null, t.alice(), null, 0, 2, 0, 0));
        assertThat(locCost.poolCost()).isEqualTo(1);

        // Jacko (200659): round 1 optional additional strike not counting against the limit
        CombatView jackoCombat = t.startCombatAtStep(jacko, bobSmall, CombatStep.GAIN_ADDITIONAL_STRIKE, t.alice());
        t.playAction(t.alice(), "200659:round1_additional_strike", jacko, jacko);
        assertThat(jackoCombat.additionalStrikes(jacko.id())).isEqualTo(1);
        assertThat(jackoCombat.limitedAdditionalStrikeUsed(jacko.id())).isFalse();
        assertThat(jackoCombat.canGainAdditionalStrike(jacko.id())).isTrue();
        jackoCombat.enterEndOfCombat();
        t.finishCombat();

        // Jalal Sayad (200666): once/turn after combat ends, burn 1 blood to start new combat with opposing minion
        CombatView jalalCombat = t.startStandaloneCombat(jalal, bobSmall);
        jalalCombat.enterEndOfCombat();
        t.finishCombat();
        int jalalBloodBefore = jalal.blood();
        t.playAction(t.alice(), "200666:rematch_combat", t.alice(), jalal);
        assertThat(jalal.blood()).isEqualTo(jalalBloodBefore - 1);
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Khay'tall, Snake of Eden (200780): +1 stealth on political actions; corrupted vampires cannot vote/ballot against his referendums
        t.enterMinionPhase(t.alice());
        bobPrince.set(Attributes.CORRUPTION_COUNTERS, t.alice().id() + ":1");
        bobPriscus.set(Attributes.CORRUPTION_COUNTERS, t.alice().id() + ":1");
        t.playFirstUsableAction(t.alice(), khaytall, alicePol);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // base 1 political + 1 Khay'tall
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ref.availableVotesForMinion(bobPrince, VoteSide.FOR)).isEqualTo(2);
        assertThat(ref.availableVotesForMinion(bobPrince, VoteSide.AGAINST)).isZero();
        assertThat(ReferendumModifier.isMinionForbiddenFromVotingAgainst(t.game(), ref, bobPriscus)).isTrue();
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(cur.impulsePlayerId().orElseThrow()));
        }
    }
}
