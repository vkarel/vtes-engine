package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.effects.VampireWave12AFactories;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 12A Group 2 Part 2 crypt vampires (25 special-text vampires:
 * {@code 200792}, {@code 200797}, {@code 200810}, {@code 200819}, {@code 200832}, {@code 200842},
 * {@code 200843}, {@code 200874}, {@code 200889}, {@code 200911}, {@code 200914}, {@code 200925},
 * {@code 200936}, {@code 200948}, {@code 200963}, {@code 200969}, {@code 200972}, {@code 200980},
 * {@code 200989}, {@code 200995}, {@code 201000}, {@code 201034}, {@code 201045}, {@code 201051},
 * {@code 201060}).
 */
class VampireWave12ATest {

    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment)
    private static final String CARD_BUMS_RUSH = "100266";      // Bum's Rush (Enter Combat)
    private static final String CARD_RAVEN_SPY = "101550";      // Raven Spy (Retainer)
    private static final String CARD_STONE_TRAVEL = "101875";   // Stone Travel ([myt], 1 blood)
    private static final String CARD_CHIROPTERAN = "100344";    // Chiropteran Marauder ([vic], 1 blood)
    private static final String CARD_BLUR = "100227";           // Blur ([cel], 1 blood)
    private static final String VAMP_SABBAT_SMALL = "200003";   // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_GANGREL_ANTI = "200205";   // Blaise (Sabbat Gangrel antitribu)
    private static final String VAMP_PANDER = "200911";         // March Halcyon (Sabbat Pander, cap 1)
    private static final String VAMP_GIOVANNI = "200425";       // Enzo Giovanni (Giovanni, cap 6)
    private static final String VAMP_BAALI = "200948";          // Mary the Black (Baali, cap 7)
    private static final String VAMP_NOS_UNCTRL = "200064";     // Amadeo (Nosferatu)

    @Test
    void kostantinKyleLazarMiriamAndNikolausWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kostantin = t.spawnVampire(t.alice(), "200792", 9);
        CardView kyle = t.spawnVampire(t.alice(), "200797", 9);
        CardView lazar = t.spawnVampire(t.alice(), "200819", 3);
        CardView miriam = t.spawnVampire(t.alice(), "200995", 5);
        CardView nikolaus = t.spawnVampire(t.alice(), "201060", 7);
        CardView sabbatAlly = t.spawnVampire(t.alice(), VAMP_SABBAT_SMALL, 1);
        CardView aliceUnctrl = t.spawnUncontrolled(t.alice(), VAMP_NOS_UNCTRL, 2);

        CardView bobHolder = t.spawnVampire(t.bob(), VAMP_GIOVANNI, 6);
        CardView bobGun = t.attachInPlayCard(t.bob(), bobHolder, CARD_MAGNUM);
        CardView bobUnctrl = t.spawnUncontrolled(t.bob(), VAMP_SABBAT_SMALL, 2);
        CardView mitchellTorpor = t.spawnTorporVampire(t.alice(), "201000", 1);
        t.game().reconcile();

        // Unlock phase abilities: Kyle, Miriam, Nikolaus
        t.enterUnlockPhase(t.alice());
        int kyleBefore = kyle.blood();
        int sabbatBefore = sabbatAlly.blood();
        t.playAction(t.alice(), "200797:unlock_move_blood", t.alice(), kyle,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sabbatAlly));
        assertThat(kyle.blood()).isEqualTo(kyleBefore - 1);
        assertThat(sabbatAlly.blood()).isEqualTo(sabbatBefore + 1);

        int miriamBefore = miriam.blood();
        int nikBefore = nikolaus.blood();
        t.playAction(t.alice(), "200995:unlock_move_blood", t.alice(), miriam,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobHolder));
        assertThat(miriam.blood()).isEqualTo(miriamBefore - 1);

        t.playAction(t.alice(), "201060:unlock_move_blood", t.alice(), nikolaus,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceUnctrl));
        assertThat(nikolaus.blood()).isEqualTo(nikBefore - 1);
        assertThat(aliceUnctrl.blood()).isEqualTo(3);

        // Rescue costs: Miriam (-1 -> 1), Mitchell (+1 -> 3), Miriam rescuing Mitchell (-1 + 1 -> 2)
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), miriam, sabbatAlly)).isEqualTo(1);
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), kyle, mitchellTorpor)).isEqualTo(3);
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), miriam, mitchellTorpor)).isEqualTo(2);

        // Minion phase: Kostantin steals equipment (+1 stealth D); Lázár moves uncontrolled blood (D)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200792:steal_equipment", kostantin, kostantin,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobGun));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobGun.controllerId()).isEqualTo(t.alice().id());
        assertThat(kostantin.attachedViews()).anyMatch(v -> v.id().equals(bobGun.id()));

        t.playAction(t.alice(), "200819:move_uncontrolled_blood", lazar, lazar,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()),
                CardTestHarness.Arg.of(VampireWave12AFactories.LAZAR_SOURCE_UNCONTROLLED, bobUnctrl),
                CardTestHarness.Arg.of(VampireWave12AFactories.LAZAR_DEST_UNCONTROLLED, aliceUnctrl));
        t.resolveCurrentActionUnblocked();
        assertThat(bobUnctrl.blood()).isEqualTo(1);
        assertThat(aliceUnctrl.blood()).isEqualTo(4);
    }

    @Test
    void lambachMariannaMaryMelekMelisandeNakovaAndNehsiWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lambach = t.spawnVampire(t.alice(), "200810", 10);
        CardView marianna = t.spawnVampire(t.alice(), "200925", 8);
        CardView mary = t.spawnVampire(t.alice(), "200948", 7);
        CardView melek = t.spawnVampire(t.alice(), "200969", 7);
        CardView melisande = t.spawnVampire(t.alice(), "200972", 9);
        CardView nakova = t.spawnVampire(t.alice(), "201034", 6);
        CardView nehsi = t.spawnVampire(t.alice(), "201045", 10);

        CardView bobGiovanni = t.spawnVampire(t.bob(), VAMP_GIOVANNI, 6);
        t.game().reconcile();

        // Marianna (200925): other Methuselah controlling a ready Giovanni burns 1 pool during unlock + +1 str vs Giovanni
        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.bob());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        CombatView mCombat = t.startStandaloneCombat(marianna, bobGiovanni);
        assertThat(VampireSpecialRules.handStrikeDamageBonus(t.game(), mCombat, marianna.id())).isEqualTo(1);
        mCombat.enterEndOfCombat();
        t.finishCombat();

        // Lambach (200810): once/combat burn 1 blood for aggravated hand strikes this round
        CombatView lCombat = t.startStandaloneCombat(lambach, bobGiovanni);
        lCombat.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        int lambachBlood = lambach.blood();
        assertThat(VampireSpecialRules.isHandStrikeAggravated(t.game(), lCombat, lambach.id())).isFalse();
        t.playAction(t.alice(), "200810:agg_hand_strike", t.alice(), lambach);
        assertThat(lambach.blood()).isEqualTo(lambachBlood - 1);
        assertThat(VampireSpecialRules.isHandStrikeAggravated(t.game(), lCombat, lambach.id())).isTrue();
        lCombat.enterEndOfCombat();
        t.finishCombat();

        // Mary the Black (200948): once/round burn 1 blood for aggravated hand strikes that round
        CombatView mbCombat = t.startStandaloneCombat(mary, bobGiovanni);
        mbCombat.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        int maryBlood = mary.blood();
        t.playAction(t.alice(), "200948:agg_hand_strike", t.alice(), mary);
        assertThat(mary.blood()).isEqualTo(maryBlood - 1);
        assertThat(VampireSpecialRules.isHandStrikeAggravated(t.game(), mbCombat, mary.id())).isTrue();
        mbCombat.enterEndOfCombat();
        t.finishCombat();

        // Melek (200969): once/combat Strike: dodge
        CombatView melekCombat = t.startStandaloneCombat(melek, bobGiovanni);
        assertThat(melekCombat.attachedEffects()).anyMatch(e -> e.definition().strikeDefinition()
                .map(s -> s.kind() == StrikeKind.DODGE).orElse(false));
        melekCombat.enterEndOfCombat();
        t.finishCombat();

        // Melisande (200972): round 1 optional limited additional strike
        CombatView melCombat = t.startStandaloneCombat(melisande, bobGiovanni);
        melCombat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.playAction(t.alice(), "200972:round1_additional_strike", melisande, melisande);
        assertThat(melCombat.additionalStrikes(melisande.id())).isEqualTo(1);
        assertThat(melCombat.limitedAdditionalStrikeUsed(melisande.id())).isTrue();
        melCombat.enterEndOfCombat();
        t.finishCombat();

        // Nehsi (201045): 1 optional maneuver each combat
        CombatView nehsiCombat = t.startStandaloneCombat(nehsi, bobGiovanni);
        nehsiCombat.set(Attributes.COMBAT_STEP, CombatStep.DETERMINE_RANGE);
        assertThat(nehsiCombat.availableManeuverGrants(nehsi.id())).isNotEmpty();
        nehsiCombat.enterEndOfCombat();
        t.finishCombat();

        // Nakova (201034): if burned in combat, opposing minion takes 4 unpreventable damage
        int bobBloodBefore = bobGiovanni.blood();
        CombatView nCombat = t.startStandaloneCombat(nakova, bobGiovanni);
        t.pushAndHandle(Events.burnPermanent(nakova.id(), Region.ASH_HEAP));
        assertThat(bobGiovanni.blood()).isEqualTo(bobBloodBefore - 4);
        nCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void actionPassiveRulesAndDiscountsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView leon = t.spawnVampire(t.alice(), "200832", 3);
        CardView lucita = t.spawnVampire(t.alice(), "200874", 8);
        CardView luther = t.spawnVampire(t.alice(), "200889", 6);
        CardView lithrac = t.spawnVampire(t.alice(), "200843", 5);
        CardView nettie = t.spawnVampire(t.alice(), "201051", 5);
        CardView marconius = t.spawnVampire(t.alice(), "200914", 9);
        CardView meshenka = t.spawnVampire(t.alice(), "200980", 8);
        CardView miller = t.spawnVampire(t.alice(), "200989", 8);
        CardView march = t.spawnVampire(t.alice(), VAMP_PANDER, 1);

        CardView lisette = t.spawnVampire(t.bob(), "200842", 6);
        CardView mark = t.spawnVampire(t.bob(), "200936", 6);
        CardView matthias = t.spawnVampire(t.bob(), "200963", 7);
        CardView bobGangrelAnti = t.spawnVampire(t.bob(), VAMP_GANGREL_ANTI, 3);
        CardView bobPander = t.spawnVampire(t.bob(), "200705", 4); // Jimmy Dunn (Sabbat Pander)
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_SABBAT_SMALL, 1);
        CardView baali = t.spawnVampire(t.alice(), VAMP_BAALI, 7);

        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        CardView ravenSpy = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        t.game().reconcile();

        // Discipline blood discounts: Marconius ([myt]), Meshenka ([vic]), Miller ([cel])
        Card stoneTravel = t.cards().byId(CARD_STONE_TRAVEL);
        Card chiropteran = t.cards().byId(CARD_CHIROPTERAN);
        Card blur = t.cards().byId(CARD_BLUR);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), stoneTravel, null, GameActionType.MODIFIER, marconius, t.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isZero();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), chiropteran, null, GameActionType.COMBAT, meshenka, t.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isZero();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), blur, null, GameActionType.COMBAT, miller, t.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isZero();

        // March Halcyon (200911): no Blood Hunt if diablerized
        assertThat(StandardGameActions.startBloodHuntReferendum(t.game(), lisette, t.bob().id(), march)).isNull();
        assertThat(t.game().view().currentReferendum()).isEmpty();

        // Luther (200889): +1 bleed vs controller of ready Pander
        t.enterMinionPhase(t.alice());
        ActionView lutherBleed = t.declareBleed(t.alice(), luther);
        assertThat(lutherBleed.bleedAmount()).isEqualTo(2);
        // Mark (200936): +1 intercept vs bleed actions
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), lutherBleed, luther, mark)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Matthias (200963): Baali gets -1 bleed against Matthias's controller
        ActionView baaliBleed = t.declareBleed(t.alice(), baali);
        assertThat(baaliBleed.bleedAmount()).isZero();
        t.resolveCurrentActionUnblocked();
        assertThat(matthias.isInPlay()).isTrue();

        // Leon (200832): Gangrel antitribu get -1 intercept against Leon
        ActionView leonBleed = t.declareBleed(t.alice(), leon);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), leonBleed, leon, bobGangrelAnti)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        // Lucita (200874): younger Sabbat get -1 intercept against Lucita
        ActionView lucitaBleed = t.declareBleed(t.alice(), lucita);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), lucitaBleed, lucita, bobPander)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        // Lithrac (200843): +1 stealth entering combat + +2 controller votes on Blood Hunt against Lithrac
        t.playCardAction(t.alice(), bumsRush, 0, lithrac,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPander));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Nettie Hale (201051): +1 stealth employing retainer
        t.playCardAction(t.alice(), ravenSpy, 0, nettie);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Lisette Vizquel (200842): +1 intercept during diablerie actions;
        // Lithrac (200843): +2 controller votes in Blood Hunt referendum called on Lithrac
        lithrac.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, lithrac, lithrac,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), t.currentAction(), lithrac, lisette)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        ReferendumView bloodHunt = t.currentReferendum();
        assertThat(bloodHunt.totalVotesForPlayer(t.alice())).isEqualTo(2);
    }
}
