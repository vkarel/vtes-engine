package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.effects.VampireWave11DFactories;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 11D Group 2 crypt vampires (20 special-text Group 2 vampires:
 * {@code 200465}, {@code 200490}, {@code 200495}, {@code 200501}, {@code 200518}, {@code 200519},
 * {@code 200520}, {@code 200522}, {@code 200528}, {@code 200529}, {@code 200540}, {@code 200551},
 * {@code 200557}, {@code 200565}, {@code 200566}, {@code 200573}, {@code 200597}, {@code 200610},
 * {@code 200611}, {@code 200620}).
 */
class VampireWave11DTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment)
    private static final String CARD_ALIA = "100039";               // Alia, God's Messenger (Ally)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_FATA_MORGANA = "100707";       // Fata Morgana ([chi], 1 blood)
    private static final String VAMP_CAM_SMALL = "200080";          // Andre LeRoux (Camarilla Toreador, cap 3)
    private static final String VAMP_TREMERE_ANTI = "200246";       // Carmen (Sabbat Tremere antitribu, cap 5)
    private static final String VAMP_GANGREL = "200265";            // Chandler Hungerford (Gangrel, cap 3)
    private static final String VAMP_ARCHBISHOP = "200438";         // Ethan Locke (Sabbat Archbishop, cap 9)
    private static final String VAMP_LASOMBRA = "200534";           // Gratiano (Lasombra, cap 8)
    private static final String VAMP_TZIMISCE = "200386";           // Dragos (Tzimisce, cap 7)

    @Test
    void feroxAdvGabrinGaspareGenevieveGillespiGillianGiottoAndGiselaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView feroxAdv = t.spawnVampire(t.alice(), "200465", 7);
        CardView gabrin = t.spawnVampire(t.alice(), "200490", 8);
        CardView gaspare = t.spawnVampire(t.alice(), "200495", 6);
        CardView genevieve = t.spawnVampire(t.alice(), "200501", 10);
        CardView gillespi = t.spawnVampire(t.alice(), "200518", 7);
        CardView gillian = t.spawnVampire(t.alice(), "200519", 2);
        CardView giotto = t.spawnVampire(t.alice(), "200520", 7);
        CardView gisela = t.spawnVampire(t.alice(), "200522", 7);

        CardView fataMorgana = t.spawnHandCard(t.alice(), CARD_FATA_MORGANA);
        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceDiscard = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            t.alice().reconcile();
        }
        t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceAshVamp = t.spawnVampire(t.alice(), VAMP_GANGREL, 0);
        aliceAshVamp.moveTo(Region.ASH_HEAP);
        CardView existingCryptVamp = t.spawnVampire(t.alice(), VAMP_CAM_SMALL, 0);
        existingCryptVamp.set(Attributes.INDEX, 0);
        existingCryptVamp.moveTo(Region.CRYPT);

        CardView bobCam = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_ALIA, 3);
        CardView bobUncontrolled = t.spawnVampire(t.bob(), VAMP_TREMERE_ANTI, 3);
        bobUncontrolled.moveTo(Region.UNCONTROLLED);
        CardView bobTorpor = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 0);
        bobTorpor.moveTo(Region.TORPOR);
        t.game().reconcile();

        // Ferox (ADV) (200465): Flight; opposing combatant forbidden [nec]/[tha]; MERGED +1 intercept on directed actions
        assertThat(feroxAdv.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        CombatView feroxCombat = t.startStandaloneCombat(feroxAdv, bobCam);
        assertThat(VampireSpecialRules.isDisciplineUsageForbidden(t.game(), bobCam, Disciplines.NECROMANCY)).isTrue();
        assertThat(VampireSpecialRules.isDisciplineUsageForbidden(t.game(), bobCam, Disciplines.BLOOD_SORCERY)).isTrue();
        assertThat(VampireSpecialRules.isDisciplineUsageForbidden(t.game(), bobCam, Disciplines.POTENCE)).isFalse();
        feroxCombat.enterEndOfCombat();
        t.finishCombat();

        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.BLEED, bobCam, bobCam);
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), t.currentAction(), bobCam, feroxAdv)).isZero();
        feroxAdv.set(Attributes.MERGED, true);
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), t.currentAction(), bobCam, feroxAdv)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Gabrin (200490): [chi] cards cost 1 fewer blood; +1 stealth D action locks ally or younger vampire
        CardCostCalculator.EffectiveCost gabrinChi = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), fataMorgana.card(), fataMorgana, GameActionType.MODIFIER,
                gabrin, t.alice(), null, 1, 0, 0, 0));
        assertThat(gabrinChi.bloodCost()).isZero();
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200490:lock_ally_or_younger", gabrin, gabrin,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Gaspare Giovanni (200495): master phase burn 2 blood -> move vampire from ash heap to top of crypt
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        int gaspareBefore = gaspare.blood();
        t.playAction(t.alice(), "200495:crypt_return", t.alice(), gaspare,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceAshVamp));
        assertThat(gaspare.blood()).isEqualTo(gaspareBefore - 2);
        assertThat(aliceAshVamp.region()).isEqualTo(Region.CRYPT);
        assertThat(aliceAshVamp.optionalInteger(Attributes.INDEX, 0))
                .isLessThan(existingCryptVamp.optionalInteger(Attributes.INDEX, 0));

        // Gillespi Giovanni (200518): Independent; +1 bleed vs Methuselah controlling ready Camarilla vampire
        assertThat(gillespi.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.BLEED, gillespi, gillespi);
        assertThat(VampireSpecialRules.actionBleedDelta(t.game(), t.currentAction(), gillespi, t.bob())).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Genevieve (200501): +1 vote during each political action
        t.playFirstUsableAction(t.alice(), genevieve, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, genevieve)).isEqualTo(1);
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(cur.impulsePlayerId().orElseThrow()));
        }

        // Giotto Verducci (200520): vampires burn 1 blood to block; cycle 1 card during Bob's discard phase
        t.playAction(t.alice(), StandardGameActions.BLEED, giotto, giotto);
        assertThat(VampireSpecialRules.vampireBlockAttemptBloodCost(t.game(), t.currentAction(), giotto, bobCam))
                .isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().set(Attributes.PHASE, Phase.DISCARD);
        assertThat(isProvidedUsable(t, giotto, "200520:other_discard_cycle", t.alice())).isTrue();
        t.playAction(t.alice(), "200520:other_discard_cycle", t.alice(), giotto,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceDiscard));
        assertThat(aliceDiscard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hand().size()).isEqualTo(7);
        assertThat(isProvidedUsable(t, giotto, "200520:other_discard_cycle", t.alice())).isFalse();

        // Gisela Harden (200522): D action burns uncontrolled minion (3 blood) -> Gisela burns 3 blood, Bob gains 3 pool
        t.enterMinionPhase(t.alice());
        int giselaBefore = gisela.blood();
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "200522:burn_uncontrolled", gisela, gisela,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobUncontrolled));
        t.resolveCurrentActionUnblocked();
        assertThat(gisela.blood()).isEqualTo(giselaBefore - 3);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 3);
        assertThat(bobUncontrolled.region()).isEqualTo(Region.ASH_HEAP);

        // Negative checks isolated at end: Gillian (200519) cannot perform political actions; Ferox ADV cannot diablerize
        CardView aliceAncilla2 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();
        assertThatThrownBy(() -> t.playFirstUsableAction(t.alice(), gillian, aliceAncilla2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("political");

        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView feroxAdv2 = t2.spawnVampire(t2.alice(), "200465", 7);
        CardView bobTorp2 = t2.spawnVampire(t2.bob(), VAMP_LASOMBRA, 0);
        bobTorp2.moveTo(Region.TORPOR);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        assertThatThrownBy(() -> t2.playAction(t2.alice(), StandardGameActions.DIABLERIE, feroxAdv2, feroxAdv2,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorp2)))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("diablerie");
    }

    @Test
    void goratrixGoratrixAdvGretaGustavHaakonAndHannibalWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView goratrix = t.spawnVampire(t.alice(), "200528", 5);
        CardView goratrixAdv = t.spawnVampire(t.alice(), "200529", 10);
        CardView greta = t.spawnVampire(t.alice(), "200540", 7);
        CardView gustav = t.spawnVampire(t.alice(), "200551", 8);
        CardView haakon = t.spawnVampire(t.alice(), "200557", 8);
        CardView hannibal = t.spawnVampire(t.alice(), "200565", 5);
        CardView hannibalAdv = t.spawnVampire(t.alice(), "200566", 10);

        CardView aliceUncontrolledGangrel = t.spawnVampire(t.alice(), VAMP_GANGREL, 1);
        aliceUncontrolledGangrel.moveTo(Region.UNCONTROLLED);

        CardView bobTremAnti = t.spawnVampire(t.bob(), VAMP_TREMERE_ANTI, 5);
        CardView bobArchbishop = t.spawnVampire(t.bob(), VAMP_ARCHBISHOP, 6);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        t.game().reconcile();

        // Goratrix (200528): ranged strike steal 2 blood works even at LONG range
        CombatView gorCombat = t.startCombatAtStep(goratrix, bobArchbishop, CombatStep.CHOOSE_STRIKES, t.alice());
        gorCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        int gorBefore = goratrix.blood();
        int archBefore = bobArchbishop.blood();
        t.chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "200528:combat");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobArchbishop.blood()).isEqualTo(archBefore - 2);
        assertThat(goratrix.blood()).isEqualTo(gorBefore + 2);
        gorCombat.enterEndOfCombat();
        t.finishCombat();

        // Goratrix (ADV) (200529): D action burns Tremere antitribu; MERGED once/action burn 1 blood for +1 bleed
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200529:burn_tremere_antitribu", goratrixAdv, goratrixAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTremAnti));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTremAnti.region()).isEqualTo(Region.ASH_HEAP);

        goratrixAdv.set(Attributes.LOCKED, false);
        goratrixAdv.set(Attributes.MERGED, true);
        t.playAction(t.alice(), StandardGameActions.BLEED, goratrixAdv, goratrixAdv);
        int bleedBefore = t.currentAction().bleedAmount();
        int gorAdvBlood = goratrixAdv.blood();
        t.playAction(t.alice(), "200529:merged_burn_bleed", t.alice(), goratrixAdv);
        assertThat(goratrixAdv.blood()).isEqualTo(gorAdvBlood - 1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(bleedBefore + 1);
        assertThat(isProvidedUsable(t, goratrixAdv, "200529:merged_burn_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Greta Kircher (200540, cap 7): once/action burn 1 blood to reduce bleed by younger vampire (cap 3) by 1
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.BLEED, bobSmall, bobSmall);
        t.currentAction().set(Attributes.BLEED_AMOUNT, 1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        int gretaBlood = greta.blood();
        assertThat(isProvidedUsable(t, greta, "200540:reduce_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200540:reduce_bleed", t.alice(), greta);
        assertThat(greta.blood()).isEqualTo(gretaBlood - 1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(1);
        assertThat(isProvidedUsable(t, greta, "200540:reduce_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Hannibal (ADV) (200566): during Bob's minion phase, burn 2 blood to unlock
        hannibalAdv.set(Attributes.LOCKED, true);
        int hanAdvBefore = hannibalAdv.blood();
        assertThat(isProvidedUsable(t, hannibalAdv, "200566:burn_to_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200566:burn_to_unlock", t.alice(), hannibalAdv);
        assertThat(hannibalAdv.blood()).isEqualTo(hanAdvBefore - 2);
        assertThat(hannibalAdv.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Gustav Mallenhous (200551): D action removes Archbishop's title
        t.enterMinionPhase(t.alice());
        assertThat(bobArchbishop.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        t.playAction(t.alice(), "200551:remove_title", gustav, gustav,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobArchbishop));
        t.resolveCurrentActionUnblocked();
        assertThat(bobArchbishop.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // Hannibal (200565): D action steals up to 2 blood from a Sabbat vampire (bobArchbishop)
        int hanBefore = hannibal.blood();
        int archBeforeSteal = bobArchbishop.blood();
        t.playAction(t.alice(), "200565:steal_blood_sabbat", hannibal, hannibal,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobArchbishop));
        t.resolveCurrentActionUnblocked();
        assertThat(bobArchbishop.blood()).isEqualTo(archBeforeSteal - 2);
        assertThat(hannibal.blood()).isEqualTo(hanBefore + 2);

        // Haakon Mortensen (200557): unlock phase moves 1 blood to uncontrolled Gangrel; action grants 1 blood to unlocked vamp
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        int haakonBefore = haakon.blood();
        int unctrlBefore = aliceUncontrolledGangrel.blood();
        t.playAction(t.alice(), "200557:unlock_move_blood", t.alice(), haakon,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceUncontrolledGangrel));
        assertThat(haakon.blood()).isEqualTo(haakonBefore - 1);
        assertThat(aliceUncontrolledGangrel.blood()).isEqualTo(unctrlBefore + 1);

        t.enterMinionPhase(t.alice());
        int gorBeforeGrant = goratrix.blood();
        t.playAction(t.alice(), "200557:grant_blood_unlocked", haakon, haakon,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, goratrix));
        t.resolveCurrentActionUnblocked();
        assertThat(goratrix.blood()).isEqualTo(gorBeforeGrant + 1);
    }

    @Test
    void harrodAngraHugoHuitzilopochtliAndIdaliaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView harrod = t.spawnVampire(t.alice(), "200573", 11);
        CardView angra = t.spawnVampire(t.alice(), "200597", 8);
        CardView hugo = t.spawnVampire(t.alice(), "200610", 4);
        CardView huitz = t.spawnVampire(t.alice(), "200611", 10);
        CardView idalia = t.spawnVampire(t.alice(), "200620", 4);

        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView bobLasombra = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 8);
        CardView bobTzimisce = t.spawnVampire(t.bob(), VAMP_TZIMISCE, 7);
        CardView bobCam = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobUncontrolled = t.spawnVampire(t.bob(), VAMP_GANGREL, 0);
        bobUncontrolled.moveTo(Region.UNCONTROLLED);
        t.game().reconcile();

        // High Priest Angra Mainyu (200597): prey (Bob) gets -1 hand size while ready; burn Edge on non-bleed for +1 stealth
        assertThat(VampireSpecialRules.passiveHandSizeBonus(t.game(), t.bob().id())).isEqualTo(-1);
        assertThat(VampireSpecialRules.passiveHandSizeBonus(t.game(), t.alice().id())).isZero();

        t.enterMinionPhase(t.alice());
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), StandardGameActions.BLEED, angra, angra);
        assertThat(isProvidedUsable(t, angra, "200597:burn_edge_stealth", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        angra.set(Attributes.LOCKED, false);
        CardView bobBlocker = t.spawnVampire(t.bob(), "200001", 4);
        bobBlocker.set(Attributes.INTERCEPT, 1);
        t.game().reconcile();
        t.playAction(t.alice(), StandardGameActions.HUNT, angra, angra);
        assertThat(isProvidedUsable(t, angra, "200597:burn_edge_stealth", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, angra, "200597:burn_edge_stealth", t.alice())).isTrue();
        int stealthBefore = t.currentAction().stealth();
        t.playAction(t.alice(), "200597:burn_edge_stealth", t.alice(), angra);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        assertThat(t.currentAction().stealth()).isEqualTo(stealthBefore + 1);
        t.resolveCurrentActionUnblocked();

        // Harrod (200573): unlock phase peeks at prey's uncontrolled card (once/turn)
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        assertThat(isProvidedUsable(t, harrod, "200573:peek_prey_uncontrolled", t.alice())).isTrue();
        t.playAction(t.alice(), "200573:peek_prey_uncontrolled", t.alice(), harrod,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobUncontrolled));
        assertThat(harrod.optionalId(VampireWave11DFactories.HARROD_LAST_PEEKED)).contains(bobUncontrolled.id());
        assertThat(isProvidedUsable(t, harrod, "200573:peek_prey_uncontrolled", t.alice())).isFalse();

        // Huitzilopochtli (200611): master phase burn 1 pool for +1 master phase action
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        int poolBeforeHuitz = t.alice().pool();
        t.playAction(t.alice(), "200611:burn_pool_master_action", t.alice(), huitz);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeHuitz - 1);
        assertThat(t.alice().masterActions()).isEqualTo(2);

        // Idalia (200620): after successful equip action, unlocks during next discard phase
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), idalia, aliceMagnum);
        t.resolveCurrentActionUnblocked();
        assertThat(idalia.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(idalia.optionalBoolean(VampireWave11DFactories.IDALIA_DISCARD_UNLOCK_READY, false)).isTrue();
        t.game().view().set(Attributes.PHASE, Phase.DISCARD);
        assertThat(isProvidedUsable(t, idalia, "200620:discard_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200620:discard_unlock", t.alice(), idalia);
        assertThat(idalia.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Hugo (200610): -1 intercept against Lasombra and Tzimisce, 0 against Toreador
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.BLEED, bobLasombra, bobLasombra);
        ActionView lasAct = t.currentAction();
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), lasAct, bobLasombra, hugo)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        t.playAction(t.bob(), StandardGameActions.BLEED, bobTzimisce, bobTzimisce);
        ActionView tziAct = t.currentAction();
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), tziAct, bobTzimisce, hugo)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        t.playAction(t.bob(), StandardGameActions.BLEED, bobCam, bobCam);
        ActionView camAct = t.currentAction();
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), camAct, bobCam, hugo)).isZero();
        t.resolveCurrentActionUnblocked();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
