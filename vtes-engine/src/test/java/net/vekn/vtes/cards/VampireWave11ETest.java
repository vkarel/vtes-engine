package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsHtoI;
import net.vekn.vtes.cards.crypt.CryptCardsJ;
import net.vekn.vtes.cards.crypt.CryptCardsK;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 11E Group 2 crypt vampires (20 special-text Group 2 vampires:
 * {@code 200631}, {@code 200637}, {@code 200648}, {@code 200649}, {@code 200669}, {@code 200680},
 * {@code 200681}, {@code 200697}, {@code 200700}, {@code 200709}, {@code 200718}, {@code 200734},
 * {@code 200735}, {@code 200737}, {@code 200745}, {@code 200751}, {@code 200760}, {@code 200769},
 * {@code 200771}, {@code 200778}).
 */
class VampireWave11ETest {

    private static final String CARD_MAGNUM = "100001";        // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_ANCILLA_EMP = "100065";   // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";    // Blood Doll (Master)
    private static final String VAMP_BARRY = "200170";         // Barry (Blood Brother, Chicago Circle)
    private static final String VAMP_ANARCH_YOUNG = "201661";  // "Coach" Tyrone Soros (Anarch, cap 3)
    private static final String VAMP_VENTRUE = "200647";       // Itzahk Levine (Camarilla Ventrue, cap 3)
    private static final String VAMP_PANDER = "200705";        // Jimmy Dunn (Sabbat Pander, cap 4)
    private static final String VAMP_SABBAT = "200003";        // Aaron Duggan (Sabbat Lasombra, cap 2)

    @Test
    void imogenIntisarIvanBaseAndAdvJanJavierBaseAndAdvWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView imogen = t.spawnVampire(t.alice(), "200631", 9);
        CardView intisar = t.spawnVampire(t.alice(), "200637", 8);
        CardView ivan = t.spawnVampire(t.alice(), "200648", 10);
        CardView jan = t.spawnVampire(t.alice(), "200669", 7);
        CardView javier = t.spawnVampire(t.alice(), "200680", 9);
        CardView youngAnarch = t.spawnVampire(t.alice(), VAMP_ANARCH_YOUNG, 3);
        youngAnarch.set(Attributes.LOCKED, true);

        CardView aliceHandEquip = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            t.alice().reconcile();
        }
        CardView aliceLibEquip = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);

        CardView bobMinion = t.spawnVampire(t.bob(), VAMP_VENTRUE, 3);
        CardView bobTorpor = t.spawnVampire(t.bob(), VAMP_SABBAT, 0);
        bobTorpor.moveTo(Region.TORPOR);
        CardView bobHandCard = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView bobAshCard = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        bobAshCard.moveTo(Region.ASH_HEAP);
        t.game().reconcile();

        // Jan Pieterzoon (200669): while ready, every Methuselah's hand size is reduced by 1
        assertThat(t.alice().effectiveHandSize()).isEqualTo(6);
        assertThat(t.bob().effectiveHandSize()).isEqualTo(6);
        jan.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        assertThat(t.bob().effectiveHandSize()).isEqualTo(7);

        // Intisar (200637): unlock phase while holding Edge -> give another Methuselah 1 pool to lock a minion
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "200637:unlock_pay_lock", t.alice(), intisar,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinion));
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);
        assertThat(bobMinion.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Ivan Krenyenko (200648): unlock phase -> search library for non-location equipment and move to hand
        t.playAction(t.alice(), "200648:unlock_search_equipment", t.alice(), ivan,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceLibEquip));
        assertThat(aliceLibEquip.region()).isEqualTo(Region.HAND);
        t.discardDownToHandSize(t.alice(), aliceLibEquip, aliceHandEquip);

        // Ivan Krenyenko (ADV) (200649): equipment costs 2 fewer blood or pool; [MERGED] +1 strength
        ivan.burn(Region.ASH_HEAP);
        CardView ivanAdv = t.spawnVampire(t.alice(), "200649", 10);
        t.game().reconcile();
        CardCostCalculator.EffectiveCost ivanEquipCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), aliceHandEquip.card(), aliceHandEquip, GameActionType.ACTION,
                ivanAdv, t.alice(), null, 0, 2, 0, 0));
        assertThat(ivanEquipCost.poolCost()).isZero();
        assertThat(ivanAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        ivanAdv.set(Attributes.MERGED, true);
        assertThat(ivanAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // Imogen (200631): +1 stealth D action exchanges prey's hand card with library card in prey's ash heap
        t.enterMinionPhase(t.alice());
        imogen.set(CryptCardsHtoI.IMOGEN_FORCED_HAND_CARD, bobHandCard.id());
        t.playAction(t.alice(), "200631:exchange_hand_ash", imogen, imogen,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()),
                CardTestHarness.Arg.of(CryptCardsHtoI.IMOGEN_ASH_CARD, bobAshCard));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobHandCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobAshCard.region()).isEqualTo(Region.HAND);

        // Javier Montoya (200680): burns 1 less blood when rescuing a vampire in torpor
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), javier, bobTorpor)).isEqualTo(1);
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), javier, javier)).isEqualTo(2);

        // Javier Montoya (ADV) (200681): burn 1 blood during minion phase to unlock younger ready Anarch; [MERGED] Baron of Barcelona
        javier.burn(Region.ASH_HEAP);
        CardView javierAdv = t.spawnVampire(t.alice(), "200681", 9);
        t.game().reconcile();
        int javierAdvBloodBefore = javierAdv.blood();
        t.playAction(t.alice(), "200681:unlock_younger_anarch", t.alice(), javierAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, youngAnarch));
        assertThat(javierAdv.blood()).isEqualTo(javierAdvBloodBefore - 1);
        assertThat(youngAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(javierAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        javierAdv.set(Attributes.MERGED, true);
        assertThat(javierAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(javierAdv.value(Attributes.CITY).value()).isEqualTo("Barcelona");
    }

    @Test
    void jerryJessicaAdvJoaquinaJorgeJuliaJulianAndJuliusWork() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView jerry = t.spawnVampire(t.alice(), "200697", 5);
        CardView barry = t.spawnVampire(t.alice(), VAMP_BARRY, 2);
        CardView jessicaAdv = t.spawnVampire(t.alice(), "200700", 8);
        CardView joaquina = t.spawnVampire(t.alice(), "200709", 6);
        CardView jorge = t.spawnVampire(t.alice(), "200718", 7);
        CardView julia = t.spawnVampire(t.alice(), "200734", 7);
        CardView julian = t.spawnVampire(t.alice(), "200735", 6);
        CardView julius = t.spawnVampire(t.alice(), "200737", 1);

        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 2);
        t.game().reconcile();

        // Jerry (200697): master phase -> move blood between Blood Brothers in the Chicago Circle
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        t.playAction(t.alice(), "200697:circle_move_blood", t.alice(), jerry,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, jerry),
                CardTestHarness.Arg.of(CryptCardsJ.JERRY_RECIPIENT_MINION, barry));
        t.playAction(t.alice(), "200697:circle_move_blood", t.alice(), jerry,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, jerry),
                CardTestHarness.Arg.of(CryptCardsJ.JERRY_RECIPIENT_MINION, barry));
        assertThat(jerry.blood()).isEqualTo(3);
        assertThat(barry.blood()).isEqualTo(4);

        // Jessica (ADV) (200700): +1 stealth on political actions; [MERGED] Archbishop of Brussels
        assertThat(jessicaAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BISHOP);
        jessicaAdv.set(Attributes.MERGED, true);
        assertThat(jessicaAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(jessicaAdv.value(Attributes.CITY).value()).isEqualTo("Brussels");
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), jessicaAdv, aliceAncilla);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // base 1 political + 1 Jessica ADV
        t.resolveCurrentActionUnblocked();
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(cur.impulsePlayerId().orElseThrow()));
        }

        // Joaquina Amaya (200709): +1 stealth during equip actions
        t.playFirstUsableAction(t.alice(), joaquina, aliceMagnum);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // base 1 equip + 1 Joaquina
        t.resolveCurrentActionUnblocked();

        // Jorge De La Muerte, The Agent (200718): +1 bleed vs Methuselah controlling a ready Sabbat vampire
        t.playAction(t.alice(), StandardGameActions.BLEED, jorge, jorge);
        assertThat(ActionModifier.bleedDelta(t.game(), t.currentAction(), jorge, t.bob())).isEqualTo(1);
        assertThat(ActionModifier.bleedDelta(t.game(), t.currentAction(), jorge, t.carol())).isZero();
        t.resolveCurrentActionUnblocked();

        // Julia Prima (200734): bleed any Methuselah (non-prey Carol); once/action burn 1 blood for +1 bleed
        int carolPoolBefore = t.carol().pool();
        int juliaBloodBefore = julia.blood();
        t.playAction(t.alice(), "200734:bleed_any", julia, julia,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        t.playAction(t.alice(), "200734:burn_bleed", julia, julia);
        t.resolveCurrentActionUnblocked();
        assertThat(julia.blood()).isEqualTo(juliaBloodBefore - 1);
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 2);

        // Julian Sanders (200735): 1 optional press each combat
        CombatView combat = t.startCombatAtStep(julian, bobSabbat, CombatStep.PRESS, t.alice());
        assertThat(combat.availablePressGrants(julian.id()))
                .anyMatch(g -> "200735:press".equals(g.grant().grantId()));
        combat.enterEndOfCombat();
        t.finishCombat();

        // Julius (200737): if Julius goes into torpor, burn him
        julius.moveTo(Region.TORPOR);
        t.pushAndHandle(Events.checkGameState());
        t.game().reconcile();
        assertThat(julius.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void kalindaKanimanaKassiymKemintiriKendrickAndKhalilWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kalinda = t.spawnVampire(t.alice(), "200745", 6);
        CardView kanimana = t.spawnVampire(t.alice(), "200751", 7);
        CardView kassiym = t.spawnVampire(t.alice(), "200760", 6);
        CardView pander = t.spawnVampire(t.alice(), VAMP_PANDER, 2);
        CardView kemintiri = t.spawnVampire(t.alice(), "200769", 10);
        CardView kendrick = t.spawnVampire(t.alice(), "200771", 7);
        CardView khalil = t.spawnVampire(t.alice(), "200778", 5);

        CardView bobVentrue = t.spawnVampire(t.bob(), VAMP_VENTRUE, 3);
        CardView bobTorpor = t.spawnVampire(t.bob(), VAMP_SABBAT, 0);
        bobTorpor.moveTo(Region.TORPOR);
        CardView bobPolCard = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        CardView bobNonPolCard = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Kassiym Malikhair (200760): unlock phase -> move 1 blood from Kassiym to any ready Pander
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.playAction(t.alice(), "200760:unlock_move_blood", t.alice(), kassiym,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, pander));
        assertThat(kassiym.blood()).isEqualTo(5);
        assertThat(pander.blood()).isEqualTo(3);

        // Kendrick (200771): master phase -> look at random card in prey's hand; discard if political action
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        kendrick.set(CryptCardsK.KENDRICK_FORCED_CARD, bobPolCard.id());
        t.playAction(t.alice(), "200771:master_peek_discard_pol", t.alice(), kendrick);
        assertThat(bobPolCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobNonPolCard.region()).isEqualTo(Region.HAND);

        // Kalinda (200745): +1 stealth, +1 bleed D bleed action costing 2 blood
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), CryptCardsK.KALINDA_BLEED_ACTION, kalinda, kalinda,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(kalinda.blood()).isEqualTo(4);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // Kanimana Belghazi (200751): +1 stealth action (1 blood) puts research counter; while ready, +X hand size
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        t.playAction(t.alice(), "200751:add_research", kanimana, kanimana);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(kanimana.blood()).isEqualTo(6);
        assertThat(kanimana.optionalInteger(CryptCardsK.KANIMANA_RESEARCH_COUNTERS, 0)).isEqualTo(1);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        kanimana.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);

        // Kemintiri (200769): +1 bleed & +1 stealth vs controller of Ventrue; +1 stealth rush Ventrue; Ventrue can rush her
        t.playAction(t.alice(), StandardGameActions.BLEED, kemintiri, kemintiri);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        kemintiri.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "200769:enter_combat", kemintiri, kemintiri,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVentrue));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Khalil Ravana (200778): +1 stealth during diablerie actions
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, khalil, khalil,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(cur.impulsePlayerId().orElseThrow()));
        }

        // Ventrue can enter combat with Kemintiri as a D action
        t.enterMinionPhase(t.bob());
        bobVentrue.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "200769:rushed_by_ventrue", bobVentrue, kemintiri);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }
}
