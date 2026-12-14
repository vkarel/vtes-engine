package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 22 Wave 8A crypt vampires — completing Group 7 to 100%
 * ({@code 200076}, {@code 201618}, {@code 201706}) and Group 1 Part 1 ({@code 200107}–{@code 200973}).
 */
class VampireWave8ATest {

    private static final String VAMP_UNTITLED_CAP4 = "200020";  // Agatha (cap 4, untitled)
    private static final String VAMP_YOUNG_CAP3 = "200312";     // Dan Murdock (cap 3)
    private static final String VAMP_ANSON = "200107";          // Anson (Prince of Seattle, cap 8)
    private static final String CARD_GIANTS_BLOOD = "100824";   // Giant's Blood
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_KRC = "101053";            // Kine Resources Contested (Political Action)

    @Test
    void group7AnarchConvertMakesNonTitledAnarchAndGainsPoolOrCrypt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView convert1 = t.spawnUncontrolled(t.alice(), "200076", 1);
        CardView convert2 = t.spawnUncontrolled(t.alice(), "200076", 1);
        CardView target1 = t.spawnVampire(t.alice(), VAMP_UNTITLED_CAP4, 4);
        CardView target2 = t.spawnVampire(t.alice(), VAMP_YOUNG_CAP3, 3);
        CardView cryptCard = t.spawnCryptCard(t.alice(), VAMP_UNTITLED_CAP4);
        t.game().reconcile();

        // Anarch Convert enters play -> "as enters play" removal ability opens before contesting
        convert1.moveTo(Region.READY);
        t.game().reconcile();
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "200076:convert", t.alice(), convert1,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target1),
                CardTestHarness.Arg.of(Attributes.OPTION, "POOL"));
        assertThat(target1.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(convert1.region()).isEqualTo(Region.REMOVED);

        convert2.moveTo(Region.READY);
        t.game().reconcile();
        t.playAction(t.alice(), "200076:convert", t.alice(), convert2,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target2),
                CardTestHarness.Arg.of(Attributes.OPTION, "CRYPT"));
        assertThat(target2.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(cryptCard.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(convert2.region()).isEqualTo(Region.REMOVED);
    }

    @Test
    void group7OkulosBurnsBloodOncePerTurnToDrawCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView okulos = t.spawnVampire(t.alice(), "201618", 4);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_MAGNUM);
        }
        t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.spawnLibraryCard(t.alice(), CARD_KRC);
        t.game().reconcile();

        int handBefore = t.alice().hand().size();
        t.playAction(t.alice(), "201618:draw", okulos, null);
        assertThat(okulos.blood()).isEqualTo(3);
        assertThat(t.alice().hand().size()).isEqualTo(handBefore + 1);
        assertThat(t.game().gameActionDefinitions().byId("201618:draw")
                .isUsable(t.game(), okulos)).isFalse();
    }

    @Test
    void group7SilvianPopescuMovesBloodFromControlledPrinceDuringUnlockEvenInTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView silvian = t.spawnTorporVampire(t.alice(), "201706", 2);
        CardView prince = t.spawnVampire(t.alice(), VAMP_ANSON, 6);
        t.game().reconcile();

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201706:unlock_blood", t.alice(), silvian,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(prince.blood()).isEqualTo(5);
        assertThat(silvian.blood()).isEqualTo(3);
    }

    @Test
    void ansonGrantsExtraMasterPhaseActionWhenReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_ANSON, 8);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();

        t.enterPhase(t.alice(), Phase.MASTER);
        assertThat(t.alice().masterActions()).isEqualTo(2);
    }

    @Test
    void appoloniusBleedsPerTitledVampireAndMergedGainsBaronAndRush() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView appolonius = t.spawnVampire(t.alice(), "200126", 7);
        t.spawnVampire(t.bob(), VAMP_ANSON, 8); // Prince (titled)
        CardView bobUntitled = t.spawnVampire(t.bob(), VAMP_UNTITLED_CAP4, 4);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), appolonius);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Merged gains Baron title and enter-combat action
        appolonius.set(Attributes.MERGED, true);
        appolonius.set(Attributes.LOCKED, false);
        assertThat(appolonius.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(t.game().gameActionDefinitions().byId("200126:enter_combat")
                .isUsable(t.game(), appolonius)).isTrue();
        t.playAction(t.alice(), "200126:enter_combat", appolonius, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobUntitled));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
    }

    @Test
    void blackCatReducesEquipmentPoolCostByOne() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView blackCat = t.spawnVampire(t.alice(), "200201", 5);
        Card magnum = t.game().cards().byId(CARD_MAGNUM);
        t.game().reconcile();

        int effectivePool = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), magnum, null, GameActionType.ACTION, blackCat, t.alice(), null, 0, 2, 0, 0)).poolCost();
        assertThat(effectivePool).isEqualTo(1);
    }

    @Test
    void danMurdockSearchesLibraryForGiantsBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dan = t.spawnVampire(t.alice(), "200312", 3);
        CardView gb = t.spawnLibraryCard(t.alice(), CARD_GIANTS_BLOOD);
        t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200312:search_giants_blood", dan, null);
        t.resolveCurrentActionUnblocked();
        assertThat(gb.region()).isEqualTo(Region.HAND);
    }

    @Test
    void dancinDanaAdvMergedGrantsCombatHandSizeBonus() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dana = t.spawnVampire(t.alice(), "200314", 6);
        dana.set(Attributes.MERGED, true);
        CardView defender = t.spawnVampire(t.bob(), VAMP_UNTITLED_CAP4, 4);
        t.game().reconcile();

        int baseHandSize = t.alice().effectiveHandSize();
        t.startStandaloneCombat(dana, defender);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(baseHandSize + 1);
        assertThat(t.alice().optionalInteger(Attributes.NAR_SHEPTHA_HAND_BONUS, 0)).isGreaterThanOrEqualTo(1);
    }

    @Test
    void drJestForcesPreyRandomDiscardAndRedrawDuringUnlockWhenUnlockedAtStartOfTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jest = t.spawnVampire(t.alice(), "200375", 5);
        jest.set(Attributes.LOCKED, false);
        t.spawnHandCard(t.bob(), CARD_MAGNUM);
        t.spawnLibraryCard(t.bob(), CARD_KRC);
        t.game().reconcile();

        t.enterUnlockPhase(t.alice());
        assertThat(jest.optionalBoolean(Attributes.DR_JEST_ELIGIBLE, false)).isTrue();
        t.playAction(t.alice(), "200375:unlock_discard", t.alice(), jest);
        assertThat(t.bob().ashHeap()).hasSize(1);
        assertThat(t.bob().hand()).hasSize(1);
        assertThat(jest.optionalBoolean(Attributes.DR_JEST_ELIGIBLE, false)).isFalse();
    }

    @Test
    void ebanezerRoushRushesYoungVampireWithTwoStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ebanezer = t.spawnVampire(t.alice(), "200398", 8);
        CardView young = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200398:enter_combat", ebanezer, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, young));
        assertThat(t.currentAction().stealth()).isEqualTo(2);
    }

    @Test
    void grendelPeeksTopCryptCardAndHasinaBurnsPoolEnteringTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView grendel = t.spawnVampire(t.alice(), "200539", 5);
        CardView topCrypt = t.spawnCryptCard(t.alice(), VAMP_YOUNG_CAP3);
        CardView hasina = t.spawnVampire(t.alice(), "200577", 5);
        t.game().reconcile();

        t.playAction(t.alice(), "200539:peek_crypt", t.alice(), grendel);
        assertThat(t.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(topCrypt.id());

        int poolBefore = t.alice().pool();
        t.pushAndHandle(Events.changeMinionRegion(hasina.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
    }

    @Test
    void heatherFlorentConvertsEdgeUnlockPoolToBloodEvenInTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView heather = t.spawnTorporVampire(t.alice(), "200579", 1);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.game().reconcile();

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "200579:edge_blood", t.alice(), heather);
        assertThat(heather.blood()).isEqualTo(2);
        assertThat(t.game().view().isEdgeUnlockUsed()).isTrue();
    }

    @Test
    void igoHasZeroHuntStealthAndJazzTakesUncontrolledEdgeWithStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView igo = t.spawnVampire(t.alice(), "200625", 3);
        CardView jazz = t.spawnVampire(t.alice(), "200684", 5);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, igo, null);
        assertThat(t.currentAction().stealth()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        t.playAction(t.alice(), "200684:take_edge", jazz, null);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).contains(t.alice().id());
    }

    @Test
    void justineDoesNotLockWhenBlockingYoungVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView young = t.spawnVampire(t.alice(), VAMP_YOUNG_CAP3, 3);
        CardView justine = t.spawnVampire(t.bob(), "200739", 7);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), young, t.bob(), justine);

        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(justine.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void lazarusBaseRangedStrikeAndAdvManeuverAndMergedPress() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lazBase = t.spawnVampire(t.alice(), "200820", 9);
        CardView defender = t.spawnVampire(t.bob(), VAMP_UNTITLED_CAP4, 4);
        t.game().reconcile();

        CombatView combat1 = t.startCombatAtStep(lazBase, defender, CombatStep.CHOOSE_STRIKES, t.alice());
        combat1.setRange(CombatRange.LONG);
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, lazBase, "200820:strike");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(defender.blood()).isEqualTo(3);

        CardView lazAdv = t.spawnVampire(t.alice(), "200821", 9);
        lazAdv.set(Attributes.MERGED, true);
        t.game().reconcile();
        CombatView combat2 = t.startStandaloneCombat(lazAdv, defender);
        assertThat(combat2.attachedEffects().stream()
                .flatMap(e -> e.definition().maneuverGrants().stream())
                .anyMatch(m -> "200821:maneuver".equals(m.grantId())))
                .isTrue();

        combat2.setStep(CombatStep.PRESS);
        assertThat(t.game().gameActionDefinitions().byId("200821:merged_press")
                .isUsable(t.game(), lazAdv)).isTrue();
        t.playAction(t.alice(), "200821:merged_press", lazAdv, null);
        assertThat(lazAdv.blood()).isEqualTo(8);
    }

    @Test
    void lucianStealsEquipmentAndMarielEndsOtherCombatWithPostCombatDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lucian = t.spawnVampire(t.alice(), "200870", 10);
        CardView opponent = t.spawnVampire(t.bob(), VAMP_UNTITLED_CAP4, 4);
        CardView magnum = t.attachInPlayCard(t.bob(), opponent, CARD_MAGNUM);
        CardView mariel = t.spawnTorporVampire(t.alice(), "200929", 7);
        mariel.set(Attributes.LOCKED, false);
        t.game().reconcile();

        // Lucian steals .44 Magnum with his special strike
        t.startCombatAtStep(lucian, opponent, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, lucian, "200870:steal_equipment");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(magnum.attachedToId()).contains(lucian.id());
        assertThat(magnum.controllerId()).isEqualTo(t.alice().id());

        // Mariel (in torpor, not in combat) locks before range to end combat & deal 1 unpreventable post-combat damage
        t.startStandaloneCombat(lucian, opponent);
        int lucianBefore = lucian.blood();
        int oppBefore = opponent.blood();
        t.playAction(t.alice(), "200929:end_combat", t.alice(), mariel);
        assertThat(mariel.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.finishCombat();
        assertThat(lucian.blood()).isEqualTo(lucianBefore - 1);
        assertThat(opponent.blood()).isEqualTo(oppBefore - 1);
    }

    @Test
    void masikaDiscardsPoliticalForInterceptAndMergedIsPrinceAndMelissaGainsBloodOnEdgeBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_UNTITLED_CAP4, 4);
        actor.set(Attributes.STEALTH, 2);
        CardView masika = t.spawnVampire(t.bob(), "200951", 10);
        masika.set(Attributes.MERGED, true);
        CardView krc = t.spawnHandCard(t.bob(), CARD_KRC);
        CardView melissa = t.spawnTorporVampire(t.alice(), "200973", 2);
        t.game().view().set(Attributes.EDGE_HOLDER, t.bob().id());
        t.game().reconcile();

        assertThat(masika.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), masika);
        t.playAction(t.bob(), "200951:discard_intercept", t.bob(), masika,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, krc));
        assertThat(bleed.intercept()).isEqualTo(1);
        assertThat(krc.region()).isEqualTo(Region.ASH_HEAP);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Melissa Barton gains 1 blood (even in torpor) when any Methuselah burns The Edge for a vote
        t.game().view().set(Attributes.EDGE_HOLDER, t.bob().id());
        CardView krcAlice = t.spawnHandCard(t.alice(), CARD_KRC);
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), CARD_KRC, actor, krcAlice);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        ref.castVotes(t.bob().id(), t.bob().id(), VoteSide.AGAINST, 1, true);
        assertThat(melissa.blood()).isEqualTo(3);
    }

    @Test
    void allMergedBaronPrinceAndArchbishopVampiresProvideTitleAndCity() {
        record MergedCityExpectation(String cardId, Title title, String city) {
        }
        java.util.List<MergedCityExpectation> expectations = java.util.List.of(
                new MergedCityExpectation("200052", Title.ARCHBISHOP, "Montreal"),
                new MergedCityExpectation("200126", Title.BARON, "London"),
                new MergedCityExpectation("200213", Title.BARON, "New York"),
                new MergedCityExpectation("200227", Title.PRINCE, "Budapest"),
                new MergedCityExpectation("200317", Title.BARON, "Berlin"),
                new MergedCityExpectation("200358", Title.BARON, "Paris"),
                new MergedCityExpectation("200379", Title.ARCHBISHOP, "Atlanta"),
                new MergedCityExpectation("200681", Title.BARON, "Barcelona"),
                new MergedCityExpectation("200694", Title.BARON, "Los Angeles"),
                new MergedCityExpectation("200700", Title.ARCHBISHOP, "Brussels"),
                new MergedCityExpectation("200875", Title.ARCHBISHOP, "Aragon"),
                new MergedCityExpectation("200904", Title.BARON, "Chicago"),
                new MergedCityExpectation("200951", Title.PRINCE, "Lisbon"));

        for (MergedCityExpectation exp : expectations) {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView vamp = t.spawnVampire(t.alice(), exp.cardId(), 8);
            t.game().reconcile();

            assertThat(vamp.value(Attributes.CITY, null).value())
                    .as("Unmerged %s should not have merged city %s", exp.cardId(), exp.city())
                    .isNullOrEmpty();

            vamp.set(Attributes.MERGED, true);
            assertThat(vamp.enumValue(Attributes.TITLE, Title.class, null).value())
                    .as("Merged %s should hold title %s", exp.cardId(), exp.title())
                    .isEqualTo(exp.title());
            assertThat(vamp.value(Attributes.CITY, null).value())
                    .as("Merged %s should provide city %s", exp.cardId(), exp.city())
                    .isEqualTo(exp.city());
        }

        // Verify PER_CITY title contesting recognizes merged city (Appolonius Baron of London vs another Baron of London)
        CardTestHarness contest = CardTestHarness.twoPlayer();
        CardView appolonius = contest.spawnVampire(contest.alice(), "200126", 10);
        CardView rivalBaron = contest.spawnVampire(contest.bob(), VAMP_UNTITLED_CAP4, 4);
        rivalBaron.set(Attributes.TITLE, Title.BARON);
        rivalBaron.set(Attributes.CITY, "London");
        contest.game().reconcile();

        assertThat(contest.game().hasOtherTitleContender(appolonius)).isFalse();
        appolonius.set(Attributes.MERGED, true);
        assertThat(contest.game().hasOtherTitleContender(appolonius)).isTrue();
        assertThat(contest.game().hasOtherTitleContender(rivalBaron)).isTrue();
    }
}
