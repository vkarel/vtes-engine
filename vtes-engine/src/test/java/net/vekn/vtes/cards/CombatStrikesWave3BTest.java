package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parameterized and edge-case tests for Wave 3B (22 Aggravated, Ranged, Unpreventable, and
 * Direct/Hand Strike Combat cards).
 */
class CombatStrikesWave3BTest {

    private static final String VAMP_ANI = "201733";    // Aaradhya (ANI POT)
    private static final String VAMP_CEL = "200004";    // Abd al-Rashid (CEL QUI)
    private static final String VAMP_DAI = "200104";    // Annazir (DAI POT)
    private static final String VAMP_MYT = "200127";    // The Arcadian (MYT OBT)
    private static final String VAMP_NEC = "200019";    // Agaitas (NEC)
    private static final String VAMP_OBT = "201575";    // Alicia Cortez (CEL OBT)
    private static final String VAMP_THA = "201623";    // Abraham DuSable (THA)
    private static final String VAMP_THN = "200089";    // Angel Chavarria (THN)
    private static final String VAMP_VIC = "200013";    // Adhiambo (ANI VIC)
    private static final String VAMP_VIS = "200039";    // Alabastrom (POT VIS, Flight!)
    private static final String ALLY_ID = "102217";     // 47th Street Royals

    @Test
    void allWave3BCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of(
                "101825", "100403", "101992", "100389", "100273", "100602", "101202", "101742",
                "101861", "101745", "100211", "100677", "102171", "100368", "101874", "100328",
                "100309", "100503", "102091", "100651", "100604", "100862")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    static Stream<Arguments> damageStrikes() {
        return Stream.of(
                // cardId, actionId, vampId, range, round, strikeKind, expectedDmg, dmgType, unprev, fortUnprev
                Arguments.of("101825", "101825", VAMP_ANI, CombatRange.CLOSE, 1, StrikeKind.SPECIAL, 2, DamageType.NORMAL, false, false),
                Arguments.of("101825", "101825_2", VAMP_ANI, CombatRange.CLOSE, 1, StrikeKind.SPECIAL, 2, DamageType.AGGRAVATED, false, false),
                Arguments.of("100403", "100403", VAMP_DAI, CombatRange.LONG, 1, StrikeKind.SPECIAL, 2, DamageType.NORMAL, false, false),
                Arguments.of("100403", "100403_2", VAMP_DAI, CombatRange.LONG, 1, StrikeKind.SPECIAL, 1, DamageType.AGGRAVATED, false, false),
                Arguments.of("100403", "100403_3", VAMP_DAI, CombatRange.LONG, 1, StrikeKind.SPECIAL, 2, DamageType.AGGRAVATED, false, false),
                Arguments.of("101992", "101992", VAMP_NEC, CombatRange.LONG, 2, StrikeKind.SPECIAL, 1, DamageType.NORMAL, false, false),
                Arguments.of("101992", "101992_2", VAMP_NEC, CombatRange.LONG, 2, StrikeKind.SPECIAL, 1, DamageType.AGGRAVATED, false, false),
                Arguments.of("100389", "100389", VAMP_ANI, CombatRange.CLOSE, 1, StrikeKind.HAND_STRIKE, 3, DamageType.NORMAL, false, false),
                Arguments.of("100389", "100389_3", VAMP_THN, CombatRange.CLOSE, 1, StrikeKind.SPECIAL, 3, DamageType.AGGRAVATED, false, false),
                Arguments.of("100602", "100602_3", VAMP_MYT, CombatRange.LONG, 1, StrikeKind.SPECIAL, 3, DamageType.NORMAL, false, false),
                Arguments.of("101202", "101202_2", VAMP_CEL, CombatRange.LONG, 1, StrikeKind.SPECIAL, 3, DamageType.NORMAL, false, false),
                Arguments.of("101742", "101742_2", VAMP_OBT, CombatRange.LONG, 1, StrikeKind.SPECIAL, 4, DamageType.NORMAL, false, false),
                Arguments.of("101861", "101861_2", VAMP_VIC, CombatRange.LONG, 1, StrikeKind.SPECIAL, 3, DamageType.NORMAL, false, false),
                Arguments.of("101745", "101745_2", VAMP_OBT, CombatRange.LONG, 1, StrikeKind.SPECIAL, 1, DamageType.NORMAL, false, false),
                Arguments.of("100211", "100211_2", VAMP_CEL, CombatRange.LONG, 1, StrikeKind.SPECIAL, 3, DamageType.NORMAL, true, false),
                Arguments.of("100677", "100677_2", VAMP_CEL, CombatRange.LONG, 1, StrikeKind.SPECIAL, 2, DamageType.NORMAL, true, false),
                Arguments.of("102171", "102171_2", VAMP_ANI, CombatRange.LONG, 2, StrikeKind.SPECIAL, 4, DamageType.NORMAL, false, false),
                Arguments.of("100368", "100368_2", VAMP_CEL, CombatRange.LONG, 1, StrikeKind.SPECIAL, 2, DamageType.NORMAL, false, false),
                Arguments.of("101874", "101874_3", VAMP_VIS, CombatRange.LONG, 1, StrikeKind.SPECIAL, 3, DamageType.NORMAL, false, false),
                Arguments.of("100328", "100328", VAMP_ANI, CombatRange.CLOSE, 1, StrikeKind.HAND_STRIKE, 2, DamageType.NORMAL, false, false),
                Arguments.of("100309", "100309_2", VAMP_THA, CombatRange.CLOSE, 2, StrikeKind.HAND_STRIKE, 5, DamageType.NORMAL, false, false),
                Arguments.of("100503", "100503_2", VAMP_NEC, CombatRange.CLOSE, 1, StrikeKind.HAND_STRIKE, 2, DamageType.NORMAL, false, true),
                Arguments.of("102091", "102091_2", VAMP_CEL, CombatRange.CLOSE, 1, StrikeKind.SPECIAL, 3, DamageType.NORMAL, true, false),
                Arguments.of("100862", "100862_2", VAMP_ANI, CombatRange.CLOSE, 2, StrikeKind.SPECIAL, 4, DamageType.NORMAL, false, false));
    }

    @ParameterizedTest
    @MethodSource("damageStrikes")
    void damageStrikeDealsExpectedAmountTypeAndUnpreventability(
            String cardId, String actionId, String vampId, CombatRange range, int round,
            StrikeKind kind, int expectedDmg, DamageType expectedType, boolean unprev, boolean fortUnprev) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), vampId, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_THA, 6);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        combat.set(Attributes.COMBAT_RANGE, range);
        combat.set(Attributes.COMBAT_ROUND, round);

        if ("100328".equals(cardId) || "100862".equals(cardId)) {
            t.playAction(t.alice(), actionId, aliceVamp, card,
                    CardTestHarness.Arg.of(Attributes.TARGET_CARD, ""));
        } else {
            t.playAction(t.alice(), actionId, aliceVamp, card);
        }
        t.chooseStrike(t.bob(), range == CombatRange.LONG ? StrikeKind.NONE : StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(expectedDmg);
            assertThat(p.damageType()).isEqualTo(expectedType);
            assertThat(p.unpreventable()).isEqualTo(unprev);
            assertThat(p.fortitudeUnpreventable()).isEqualTo(fortUnprev);
        });
    }

    @Test
    void burstOfSunlightDamagesBothOpponentAndStrikerWithAggravated() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_THA, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_ANI, 6);
        CardView card = t.spawnHandCard(t.alice(), "100273");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "100273_2", aliceVamp, card);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(2);
            assertThat(p.damageType()).isEqualTo(DamageType.AGGRAVATED);
        });
        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(aliceVamp.id());
            assertThat(p.initialAmount()).isEqualTo(2);
            assertThat(p.damageType()).isEqualTo(DamageType.AGGRAVATED);
        });
    }

    @Test
    void coagulateBloodAndVascularExplosionDealPlusOneAgainstAllies() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_CEL, 5);
        CardView ally = t.spawnAlly(t.bob(), ALLY_ID, 5);
        CardView vasc = t.spawnHandCard(t.alice(), "102091");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, ally, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "102091_2", aliceVamp, vasc);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(ally.id());
            assertThat(p.initialAmount()).isEqualTo(4); // 3 + 1 vs ally
            assertThat(p.unpreventable()).isTrue();
        });
    }

    @Test
    void entombmentBurnsOpposingAllyAtInferiorAndSendsVampireToTorporAtSuperior() {
        // Inferior vs ally -> ASH_HEAP
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_OBT, 6);
        CardView ally = t1.spawnAlly(t1.bob(), ALLY_ID, 3);
        CardView ent1 = t1.spawnHandCard(t1.alice(), "100651");
        t1.game().reconcile();

        t1.startCombatAtStep(a1, ally, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playAction(t1.alice(), "100651", a1, ent1);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.finishCombat();
        assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);

        // Superior vs vampire -> TORPOR
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_OBT, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_THA, 6);
        CardView ent2 = t2.spawnHandCard(t2.alice(), "100651");
        t2.game().reconcile();

        t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "100651_2", a2, ent2);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.finishCombat();
        assertThat(b2.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void earthshockIsUnusableAgainstFlightAndUndodgeableAgainstGroundedTarget() {
        // Flight opponent -> unusable
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_ANI, 6);
        CardView flightOpp = t1.spawnVampire(t1.bob(), VAMP_VIS, 6);
        flightOpp.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
        CardView es1 = t1.spawnHandCard(t1.alice(), "100604");
        t1.game().reconcile();

        t1.startCombatAtStep(a1, flightOpp, CombatStep.CHOOSE_STRIKES, t1.alice());
        assertThat(t1.game().gameActionDefinitions().byId("100604_2").isUsable(t1.game(), es1, a1)).isFalse();

        // Grounded opponent dodging -> still takes strength+1 ranged damage!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_ANI, 6); // strength 1 -> +1 = 2
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_THA, 6);
        CardView es2 = t2.spawnHandCard(t2.alice(), "100604");
        t2.game().reconcile();

        CombatView c2 = t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
        c2.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t2.playAction(t2.alice(), "100604_2", a2, es2);
        t2.chooseStrike(t2.bob(), StrikeKind.DODGE);

        assertThat(c2.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(b2.id());
            assertThat(p.initialAmount()).isEqualTo(2);
        });
    }
}
