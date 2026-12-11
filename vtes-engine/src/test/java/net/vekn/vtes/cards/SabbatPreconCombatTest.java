package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Group B (all 7 Sabbat Preconstructed combat cards):
 * Breath of the Dragon ({@code 100250}), Chiropteran Marauder ({@code 100344}),
 * Horrid Form ({@code 100934}), Inner Essence ({@code 100986}),
 * Molotov Cocktail ({@code 101235}), Oubliette ({@code 101334}),
 * and Shadow Body ({@code 101735}).
 */
class SabbatPreconCombatTest {

    private static final String ALVARO = "200063"; // dom pre OBT POT
    private static final String CALIBAN = "200236"; // ANI AUS VIC
    private static final String KARL = "200755"; // pre san FOR POT

    @Test
    void allSevenSabbatPreconCombatCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of("100250", "100344", "100934", "100986", "101235", "101334", "101735")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void breathOfTheDragonDealsRangedAggAndInflictsEnvironmentalAggAtCloseRangeOnly() {
        // 1. At CLOSE range: [VIC] deals 2 agg to Bob AND 2 environmental agg to Alice
        CardTestHarness tClose = CardTestHarness.threePlayer();
        CardView aliceC = tClose.spawnVampire(tClose.alice(), CALIBAN, 6);
        CardView bobC = tClose.spawnVampire(tClose.bob(), KARL, 6);
        CardView breathC = tClose.spawnHandCard(tClose.alice(), "100250");

        CombatView cClose = tClose.startCombatAtStep(aliceC, bobC, CombatStep.CHOOSE_STRIKES, tClose.alice());
        tClose.playAction(tClose.alice(), "100250_2", aliceC, breathC);
        tClose.chooseStrike(tClose.bob(), StrikeKind.HAND_STRIKE);
        tClose.advanceCombatTo(CombatStep.END_OF_ROUND);

        assertThat(cClose.isGoingToTorpor(bobC.id())).isTrue();
        assertThat(cClose.isGoingToTorpor(aliceC.id())).isTrue();
        tClose.finishCombat();

        // 2. At LONG range: [VIC] deals 2 agg to Bob and 0 environmental damage to Alice
        CardTestHarness tLong = CardTestHarness.threePlayer();
        CardView aliceL = tLong.spawnVampire(tLong.alice(), CALIBAN, 6);
        CardView bobL = tLong.spawnVampire(tLong.bob(), KARL, 6);
        CardView breathL = tLong.spawnHandCard(tLong.alice(), "100250");

        CombatView cLong = tLong.startCombatAtStep(aliceL, bobL, CombatStep.CHOOSE_STRIKES, tLong.alice());
        cLong.setRange(CombatRange.LONG);
        tLong.playAction(tLong.alice(), "100250_2", aliceL, breathL);
        tLong.chooseStrike(tLong.bob(), StrikeKind.NONE);
        tLong.advanceCombatTo(CombatStep.END_OF_ROUND);

        assertThat(cLong.isGoingToTorpor(bobL.id())).isTrue();
        assertThat(cLong.isGoingToTorpor(aliceL.id())).isFalse();
        assertThat(aliceL.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5); // 6 - 1 blood cost
        tLong.finishCombat();
    }

    @Test
    void chiropteranMarauderGrantsManeuverOrBurnsOneBloodForAggravatedHandStrikes() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), CALIBAN, 6);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView cm = t.spawnHandCard(t.alice(), "100344");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_STRIKES, t.alice());
        t.playAction(t.alice(), "100344_2", alice, cm);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);
        assertThat(combat.isGoingToTorpor(bob.id())).isTrue();
        t.finishCombat();
    }

    @Test
    void horridFormGrantsCombatStrengthAndSuperiorPreventsOneDamageEachRound() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), CALIBAN, 6);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        bob.set(Attributes.STRENGTH, 2);
        CardView horrid = t.spawnHandCard(t.alice(), "100934");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "100934_2", alice, horrid);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(combat.effectiveStrength(alice.id())).isEqualTo(2);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);

        int pktId = t.damagePacketFor(alice).packetId();
        t.preventDamage(t.alice(), pktId, t.findCombatEffect("100934:sup").id(), "prevent", 1);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4); // 5 - (2 - 1)
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4); // 6 - 2
        t.finishCombat();
    }

    @Test
    void innerEssenceReducesNextCombatCardCostByOneOnceAndSuperiorGainsBlood() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), CALIBAN, 3);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView ie1 = t.spawnHandCard(t.alice(), "100986");
        CardView ie2 = t.spawnHandCard(t.alice(), "100986");
        CardView horrid1 = t.spawnHandCard(t.alice(), "100934"); // 1 blood cost
        CardView horrid2 = t.spawnHandCard(t.alice(), "100934"); // 1 blood cost

        t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "100986_2", alice, ie1);
        // Superior gained 1 blood (3 -> 4), cannot play a second Inner Essence this combat
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(t.usableActions(ie2, alice)).isEmpty();

        // First 1-blood combat card costs 0 blood (discount consumed)
        t.passCombatImpulse(t.bob());
        t.playAction(t.alice(), "100934", alice, horrid1);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);

        // Second 1-blood combat card pays full 1 blood (4 -> 3)
        t.passCombatImpulse(t.bob());
        t.playAction(t.alice(), "100934", alice, horrid2);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
        t.resolveHandStrikeCombat();
    }

    @Test
    void molotovCocktailEquipsAsWeaponUnusableSameRoundDealsTwoAggNextRoundAndBurnsAfterUse() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), CALIBAN, 6);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView molotov = t.spawnHandCard(t.alice(), "101235");
        CardView alley = t.spawnHandCard(t.alice(), "100504");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Round 1: play Molotov Cocktail strike -> attaches to Alice as weapon equipment
        t.playAction(t.alice(), "101235", alice, molotov);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(molotov.region()).isEqualTo(Region.IN_PLAY);
        assertThat(alice.attachedViews()).anyMatch(v -> molotov.id().equals(v.id()));
        // Cannot use Molotov in Round 1 (same round it was equipped)
        assertThat(combat.legalStrikeCandidates(alice.id()))
                .noneMatch(c -> molotov.id().equals(c.weaponCardId()));

        // Press to Round 2 -> Molotov IS usable and deals 2R aggravated damage, then burns to Ash Heap
        t.playAction(t.alice(), "100504", alice, alley);
        t.pressFromEffect(t.alice(), "100504:press", "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.legalStrikeCandidates(alice.id()))
                .anyMatch(c -> molotov.id().equals(c.weaponCardId()));

        t.chooseWeaponStrike(t.alice(), molotov);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);

        assertThat(molotov.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.isGoingToTorpor(bob.id())).isTrue();
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        t.finishCombat();
    }

    @Test
    void oublietteEndsCombatAndSuperiorBurnsOpposingBloodAfterCombatUnlessDodgedOrContinued() {
        // 1. Superior [OBT] un-dodged: ends combat and burns 1 blood from Bob after combat
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), ALVARO, 6); // OBT
        CardView bob1 = t1.spawnVampire(t1.bob(), KARL, 6);
        CardView oub1 = t1.spawnHandCard(t1.alice(), "101334");

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playAction(t1.alice(), "101334_2", alice1, oub1);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c1.combatEndedByStrike()).isTrue();
        // Blood burn happens AFTER combat, not during END_OF_COMBAT
        assertThat(bob1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
        t1.finishCombat();
        assertThat(bob1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 2. If Bob dodges [OBT] Oubliette, no blood is burned [LSJ 19980526]
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), ALVARO, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), KARL, 6);
        CardView oub2 = t2.spawnHandCard(t2.alice(), "101334");
        CardView dodge = t2.spawnHandCard(t2.bob(), "100567");

        t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "101334_2", alice2, oub2);
        t2.playAction(t2.bob(), "100567", bob2, dodge);
        t2.finishCombat();
        assertThat(bob2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
    }

    @Test
    void shadowBodyEndsCombatAndSuperiorContinuesBlockedNonBleedNonPoliticalAction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), ALVARO, 5); // OBT
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        bob.set(Attributes.INTERCEPT, 1); // Hunt has +1 stealth
        CardView shadowBody = t.spawnHandCard(t.alice(), "101735");

        // Hunt (non-bleed, non-political) gets blocked -> [OBT] Shadow Body ends combat and continues Hunt!
        t.playAction(t.alice(), StandardGameActions.HUNT, alice, null);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), bob);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passAllActionImpulse();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "101735_2", alice, shadowBody);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Action resumed unblocked (Bob already blocked, Carol declines) -> Hunt resolves (+1 blood: 5 - 1 cost + 1 hunt = 5)
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
    }
}
