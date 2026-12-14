package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for all 19 Wave 8B Group 1 crypt vampires — completing Group 1 to 100%
 * special-text coverage ({@code 200148}, {@code 200979}–{@code 201499}).
 */
class VampireWave8BTest {

    private static final String VAMP_VENTRUE = "201292";        // Sir Walter Nash (Ventrue, cap 7)
    private static final String VAMP_BRUJAH = "201493";         // Yuri, The Talon (Brujah, cap 4)
    private static final String VAMP_NOSFERATU = "201230";      // Sammy (Nosferatu, cap 4)
    private static final String VAMP_TREMERE_PRINCE = "201404"; // Ulugh Beg (Tremere Justicar, 3 votes)
    private static final String VAMP_YOUNG_CAP3 = "200312";     // Dan Murdock (cap 3)
    private static final String VAMP_AGG_STRIKER = "201062";    // Nizzam al-Latif (aggravated hand damage)
    private static final String CARD_KRC = "101053";            // Kine Resources Contested
    private static final String CARD_OBF = "101125";            // Lost in Crowds (requires obf)
    private static final String CARD_NON_OBF = "100001";        // .44 Magnum (no discipline)

    @Test
    void astridThomasAlignsNonAbstainingTremereVotesAtTally() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView astrid = t.spawnVampire(t.alice(), "200148", 7);       // Tremere Primogen (1 vote)
        CardView bobTremere = t.spawnVampire(t.bob(), VAMP_TREMERE_PRINCE, 10); // Tremere Justicar (3 votes)
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KRC, astrid, krc);
        t.resolveCurrentActionUnblocked();

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), astrid, VoteSide.FOR, 1);
        t.passReferendumImpulse(t.alice());
        // Bob's Tremere Justicar casts 3 votes AGAINST, but at tally Astrid flips them to FOR!
        t.castVotes(t.bob(), bobTremere, VoteSide.AGAINST, 3);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());

        // With Bob's 3 Tremere votes aligned FOR, FOR = 1 (action) + 1 (Astrid) + 3 (Ulugh) = 5 > 0 -> PASSED
        assertThat(ref.effectiveVotesFor()).isGreaterThan(ref.effectiveVotesAgainst());
    }

    @Test
    void merrillMolitorTreatsFirstAggravatedDamageAsNormalOncePerCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aggStriker = t.spawnVampire(t.alice(), VAMP_AGG_STRIKER, 6);
        CardView merrill = t.spawnVampire(t.bob(), "200979", 5);
        t.game().reconcile();

        t.startCombatAtStep(aggStriker, merrill, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatImpulseTo(t.bob());
        t.playAction(t.bob(), "200979:treat_agg_as_normal", merrill, merrill);
        t.finishCombat();

        // Merrill took 1 agg converted to normal -> stays READY (4 blood) instead of going to torpor!
        assertThat(merrill.region()).isEqualTo(Region.READY);
        assertThat(merrill.blood()).isEqualTo(4);
    }

    @Test
    void mirandaNikSelmaTuraInterceptModifiersAndNavarCannotBlockOlder() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView miranda = t.spawnVampire(t.alice(), "200993", 8);
        CardView nik = t.spawnVampire(t.alice(), "201059", 1);
        CardView nosferatu = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        CardView brujahActor = t.spawnVampire(t.alice(), VAMP_BRUJAH, 4);

        CardView brujahBlocker = t.spawnVampire(t.bob(), VAMP_BRUJAH, 4);
        brujahBlocker.set(Attributes.INTERCEPT, 1); // base 1 so -1 shows 0 cleanly
        CardView selma = t.spawnVampire(t.bob(), "201262", 8);
        CardView tura = t.spawnVampire(t.bob(), "201394", 8);
        CardView navar = t.spawnVampire(t.bob(), "201039", 1);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Miranda: other Brujah get -1 intercept (1 - 1 = 0); Navar (cap 1) cannot block older Miranda (cap 8)
        ActionView a1 = t.declareBleed(t.alice(), miranda);
        a1.set(Attributes.STEALTH, 3);
        t.passActionImpulseTo(t.bob());
        assertThatThrownBy(() -> t.declareBlock(t.bob(), navar))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.declareBlock(t.bob(), brujahBlocker);
        assertThat(a1.intercept()).isEqualTo(0);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Nik: Brujah get +1 intercept (1 + 1 = 2); Navar (cap 1) CAN block Nik (cap 1, not older)
        ActionView a2 = t.declareBleed(t.alice(), nik);
        a2.set(Attributes.STEALTH, 3);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), brujahBlocker);
        assertThat(a2.intercept()).isEqualTo(2);
        t.ceaseBlock(t.bob());
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), navar);
        assertThat(a2.blockingMinionId()).contains(navar.id());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Selma: +1 intercept blocking Nosferatu vampire
        ActionView a3 = t.declareBleed(t.alice(), nosferatu);
        a3.set(Attributes.STEALTH, 3);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), selma);
        assertThat(a3.intercept()).isEqualTo(1);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Tura Vaughn: +1 intercept blocking other Brujah
        ActionView a4 = t.declareBleed(t.alice(), brujahActor);
        a4.set(Attributes.STEALTH, 3);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), tura);
        assertThat(a4.intercept()).isEqualTo(1);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void rakeStrengthVsVentrueAndRoxanneAndWynnRushes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView rake = t.spawnVampire(t.alice(), "201155", 6);
        CardView roxanne = t.spawnVampire(t.alice(), "201207", 9);
        CardView wynn = t.spawnVampire(t.alice(), "201476", 10);
        CardView ventrue = t.spawnVampire(t.bob(), VAMP_VENTRUE, 7);
        CardView young = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        t.game().reconcile();

        // Rake gets +1 strength (base 1 -> 2) in combat with Ventrue
        assertThat(rake.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        t.startStandaloneCombat(rake, ventrue);
        assertThat(rake.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        t.resolveHandStrikeCombat();

        // Roxanne: +1 stealth rush vs capacity < 4 vampire
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201207:enter_combat", roxanne, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, young));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // Wynn: +1 stealth rush vs predator/prey vampire
        t.playAction(t.alice(), "201476:enter_combat", wynn, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ventrue));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();
    }

    @Test
    void sabineMovesBloodToControlledTremereDuringUnlockEvenInTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sabine = t.spawnTorporVampire(t.alice(), "201217", 3);
        CardView tremere = t.spawnVampire(t.alice(), "200979", 3);
        t.game().reconcile();

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201217:unlock_blood", t.alice(), sabine,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, tremere));
        assertThat(sabine.blood()).isEqualTo(2);
        assertThat(tremere.blood()).isEqualTo(4);
    }

    @Test
    void smudgeGainsStrengthAfterDiablerizingOlderVampireAndSylvesterBurnsEveryonePoolOnTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView smudge = t.spawnVampire(t.alice(), "201301", 1);
        CardView olderTorpor = t.spawnTorporVampire(t.bob(), VAMP_BRUJAH, 0);
        CardView sylvester = t.spawnVampire(t.alice(), "201329", 8);
        t.game().reconcile();

        assertThat(smudge.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, smudge, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, olderTorpor));
        t.resolveCurrentActionUnblocked();
        // Close Blood Hunt referendum if opened
        if (t.game().view().currentReferendum().isPresent()) {
            t.resolveReferendum(null, null, VoteSide.AGAINST, 0);
        }
        assertThat(smudge.optionalBoolean(Attributes.SMUDGE_DIABLERIE_BONUS, false)).isTrue();
        assertThat(smudge.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        int aliceBefore = t.alice().pool();
        int bobBefore = t.bob().pool();
        t.pushAndHandle(Events.changeMinionRegion(sylvester.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.alice().pool()).isEqualTo(aliceBefore - 1);
        assertThat(t.bob().pool()).isEqualTo(bobBefore - 1);
    }

    @Test
    void tiberiusAndTuskBasePeekLibrariesAndTuskAdvBurnsTopForStealthOrBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tiberius = t.spawnVampire(t.alice(), "201371", 5);
        CardView tuskBase = t.spawnVampire(t.alice(), "201395", 6);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_NON_OBF);
        }
        CardView preyTop = t.spawnLibraryCard(t.bob(), CARD_NON_OBF);
        CardView ownObf = t.spawnLibraryCard(t.alice(), CARD_OBF);
        CardView ownNonObf = t.spawnLibraryCard(t.alice(), CARD_NON_OBF);
        t.game().reconcile();

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201371:peek_prey_library", t.alice(), tiberius);
        assertThat(t.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(preyTop.id());

        t.playAction(t.alice(), "201395:peek_library", t.alice(), tuskBase);
        assertThat(t.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(ownObf.id());

        // Replace Tusk Base with Tusk ADV (same unique name, would otherwise contest)
        tuskBase.burn(Region.ASH_HEAP);
        CardView tuskAdv = t.spawnVampire(t.alice(), "201396", 6);
        t.game().reconcile();

        // Tusk ADV burns top card (Lost in Crowds -> requires obf) => +1 stealth, no blood burned
        t.enterMinionPhase(t.alice());
        ActionView b1 = t.declareBleed(t.alice(), tuskAdv);
        t.playAction(t.alice(), "201396:burn_top_stealth", tuskAdv, null);
        assertThat(b1.stealth()).isEqualTo(1);
        assertThat(tuskAdv.blood()).isEqualTo(6);
        assertThat(ownObf.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Second action: top card is .44 Magnum (no obf) => 0 stealth, burns 1 blood
        tuskAdv.set(Attributes.LOCKED, false);
        ActionView b2 = t.declareBleed(t.alice(), tuskAdv);
        t.playAction(t.alice(), "201396:burn_top_stealth", tuskAdv, null);
        assertThat(b2.stealth()).isEqualTo(0);
        assertThat(tuskAdv.blood()).isEqualTo(5);
        assertThat(ownNonObf.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void ulughBegGrantsExtraDiscardActionAndUriahDefectsAndZackNorthAdvAggHand() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_TREMERE_PRINCE, 10);
        CardView uriah = t.spawnTorporVampire(t.alice(), "201415", 1);
        CardView zack = t.spawnVampire(t.alice(), "201499", 6);
        zack.set(Attributes.MERGED, true);
        CardView defender = t.spawnVampire(t.bob(), VAMP_BRUJAH, 4);
        t.alice().set(Attributes.POOL, 10);
        t.bob().set(Attributes.POOL, 20);
        t.game().reconcile();

        // Ulugh Beg grants +1 discard phase action (1 -> 2)
        t.enterDiscardPhase(t.alice());
        assertThat(t.alice().optionalInteger(Attributes.DISCARD_ACTIONS, 0)).isEqualTo(2);

        // Uriah Winter defects to prey (even in torpor) when prey has more pool at beginning of unlock phase
        t.enterUnlockPhase(t.alice());
        assertThat(uriah.controllerId()).isEqualTo(t.bob().id());
        assertThat(uriah.region()).isEqualTo(Region.TORPOR);

        // Zack North (ADV) [MERGED]: burn 1 blood for aggravated hand strikes this round
        CombatView combat = t.startCombatAtStep(zack, defender, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(combat.handStrikeDamageType(zack.id())).isEqualTo(DamageType.NORMAL);
        t.playAction(t.alice(), "201499:merged_agg_hand", t.alice(), zack);
        assertThat(zack.blood()).isEqualTo(5);
        assertThat(combat.handStrikeDamageType(zack.id())).isEqualTo(DamageType.AGGRAVATED);
    }
}
