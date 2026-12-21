package net.vekn.vtes.cards;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parameterized and edge-case tests for Wave 3A (19 S:CE, Dodge, and Steal Blood Combat cards).
 */
class CombatStrikesWave3ATest {

    private static final String VAMP_ANI = "201733"; // Aaradhya (ANI POT)
    private static final String VAMP_CEL = "200004"; // Abd al-Rashid (obf CEL QUI)
    private static final String VAMP_CHI = "200025"; // Aidan Lyle (CHI THA)
    private static final String VAMP_NEC = "200019"; // Agaitas (NEC)
    private static final String VAMP_OBF = "200007"; // Abid bin Haji (CEL OBF QUI)
    private static final String VAMP_OBT = "201575"; // Alicia Cortez (CEL OBT)
    private static final String VAMP_SER = "200057"; // Allonzo Montoya (OBF SER)
    private static final String VAMP_SPI = "200306"; // Cynthia Ingold (SPI)
    private static final String VAMP_THA = "201623"; // Abraham DuSable (THA)
    private static final String VAMP_THN = "200089"; // Angel Chavarria (THN)
    private static final String VAMP_VIC = "200013"; // Adhiambo (ANI VIC)
    private static final String VAMP_VIS = "200039"; // Alabastrom (POT VIS)
    private static final String ALLY_ID = "102217";  // 47th Street Royals

    @Test
    void allWave3ACardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of(
                "101852", "100748", "101079", "101196", "100235", "101204", "101995", "100751",
                "100688", "101528", "100123", "102089", "100091", "101482", "100047", "100596",
                "101988", "100582", "100281")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    static Stream<Arguments> sceOptions() {
        return Stream.of(
                Arguments.of("101852", "101852_2", VAMP_NEC, false, false, false), // Spiritual Intervention [NEC]
                Arguments.of("100748", "100748_2", VAMP_ANI, false, false, false), // Flesh Bond [ANI]
                Arguments.of("101079", "101079_3", VAMP_SPI, false, false, false), // Leapfrog [SPI]
                Arguments.of("101196", "101196", VAMP_VIC, false, false, true),    // Meld with the Land [vic]
                Arguments.of("101196", "101196_2", VAMP_VIC, false, false, false), // Meld with the Land [VIC]
                Arguments.of("100235", "100235_2", VAMP_VIS, false, true, true),   // Bond with the Mountain [vis]
                Arguments.of("100235", "100235_3", VAMP_VIS, false, true, false),  // Bond with the Mountain [VIS]
                Arguments.of("101995", "101995_2", VAMP_CEL, true, false, false),  // Torrent [CEL]
                Arguments.of("100751", "100751_2", VAMP_VIS, false, false, false), // Flow Within the Mountain [vis]
                Arguments.of("100751", "100751_3", VAMP_VIS, true, false, false),  // Flow Within the Mountain [VIS]
                Arguments.of("101482", "101482_2", VAMP_CEL, false, false, false)  // Preternatural Evasion [CEL]
        );
    }

    @ParameterizedTest
    @MethodSource("sceOptions")
    void sceStrikesEndCombatAndApplyUnlockOrContinueRiders(
            String cardId, String actionId, String vampId,
            boolean continuesAction, boolean unlocksSelf, boolean unlocksOpp) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), vampId, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_THA, 5);
        aliceVamp.set(Attributes.LOCKED, true);
        bobVamp.set(Attributes.LOCKED, true);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        CombatView combat;
        if (continuesAction) {
            aliceVamp.set(Attributes.LOCKED, false);
            bobVamp.set(Attributes.LOCKED, false);
            combat = t.bleedAndBlock(t.alice(), aliceVamp, t.bob(), bobVamp);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        } else {
            combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        }
        t.playAction(t.alice(), actionId, aliceVamp, card);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.optionalBoolean(Attributes.COMBAT_ENDED_BY_STRIKE, false)).isTrue();
        assertThat(combat.continueActionAfterCombat()).isEqualTo(continuesAction);
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isEqualTo(!unlocksSelf);
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isEqualTo(!unlocksOpp);
    }

    @Test
    void mercyForTheWeakRequiresMoreBloodAndGivesOpposingVampireOneBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_THA, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CEL, 3); // cap 5
        CardView card = t.spawnHandCard(t.alice(), "101204");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "101204", aliceVamp, card);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.optionalBoolean(Attributes.COMBAT_ENDED_BY_STRIKE, false)).isTrue();
        // [RTR 19970630] [RTR 20020501]: Blood gain occurs after combat ends
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.finishCombat();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    static Stream<Arguments> dodgeOptions() {
        return Stream.of(
                Arguments.of("101852", "101852", VAMP_NEC, false, false),   // Spiritual Intervention [nec]
                Arguments.of("100688", "100688_2", VAMP_OBF, false, false), // Fade from View [OBF]
                Arguments.of("101528", "101528_2", VAMP_OBF, false, false), // Quick Exit [OBF]
                Arguments.of("100123", "100123", VAMP_THA, true, true),     // Backflip (long only + press)
                Arguments.of("102089", "102089", VAMP_CEL, false, false),   // Vampiric Speed [cel]
                Arguments.of("102089", "102089_2", VAMP_CEL, false, true),  // Vampiric Speed [CEL] (+press)
                Arguments.of("100091", "100091", VAMP_OBT, false, false),   // Arms of the Abyss [obt]
                Arguments.of("101482", "101482", VAMP_CEL, false, false),   // Preternatural Evasion [cel]
                Arguments.of("100047", "100047_2", VAMP_CHI, false, true),  // Amria [CHI] (+press end)
                Arguments.of("100596", "100596_2", VAMP_THN, false, true),  // Dust to Dust [thn] (+press)
                Arguments.of("100596", "100596_3", VAMP_THN, false, true)   // Dust to Dust [THN] (+press+maneuver)
        );
    }

    @ParameterizedTest
    @MethodSource("dodgeOptions")
    void dodgeStrikesPreventOpposingDamageAndGrantOptionalPress(
            String cardId, String actionId, String vampId, boolean longRangeOnly, boolean hasPress) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), vampId, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_THA, 5);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        if (longRangeOnly) {
            assertThat(t.game().gameActionDefinitions().byId(actionId)
                    .isUsable(t.game(), card, aliceVamp)).isFalse();
            combat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        }
        t.playAction(t.alice(), actionId, aliceVamp, card);
        CombatEffectView eff = t.findCombatEffectByCard(aliceVamp, cardId);
        assertThat(eff).isNotNull();
        assertThat(eff.definition().pressGrants().isEmpty()).isEqualTo(!hasPress);

        t.chooseStrike(t.bob(), longRangeOnly ? StrikeKind.NONE : StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets().stream()
                .filter(p -> aliceVamp.id().equals(p.targetMinionId()))
                .count()).isZero();
    }

    @Test
    void armsOfTheAbyssSuperiorGrantsLimitedAdditionalStrikeWithDodge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_OBT, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_THA, 5);
        CardView card = t.spawnHandCard(t.alice(), "100091");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "100091_2", aliceVamp, card);
        assertThat(combat.additionalStrikes(aliceVamp.id())).isEqualTo(1);
    }

    @Test
    void stealBloodStrikesTransferBloodAndAllyLife() {
        // Tongue of the Serpent [SER]: steal 2 blood at close range
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ser = t1.spawnVampire(t1.alice(), VAMP_SER, 3); // cap 6
        CardView bob1 = t1.spawnVampire(t1.bob(), VAMP_THA, 5);
        CardView tongue = t1.spawnHandCard(t1.alice(), "101988");
        t1.game().reconcile();

        t1.startCombatAtStep(ser, bob1, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playAction(t1.alice(), "101988_2", ser, tongue);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        assertThat(ser.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(bob1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Drain Essence [THA]: not round 1, ranged steal 4 blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView tha = t2.spawnVampire(t2.alice(), VAMP_THA, 3); // cap 8 (cost 1 -> 2, +4 -> 6)
        CardView bob2 = t2.spawnVampire(t2.bob(), VAMP_ANI, 6);
        CardView drain = t2.spawnHandCard(t2.alice(), "100582");
        t2.game().reconcile();

        CombatView c2 = t2.startCombatAtStep(tha, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        assertThat(t2.game().gameActionDefinitions().byId("100582_2").isUsable(t2.game(), drain, tha)).isFalse();
        c2.set(Attributes.COMBAT_ROUND, 2);
        c2.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t2.playAction(t2.alice(), "100582_2", tha, drain);
        t2.chooseStrike(t2.bob(), StrikeKind.NONE);
        assertThat(tha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(bob2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Call the Lamprey [obt]: ally only, steal 1 life as blood
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView obt = t3.spawnVampire(t3.alice(), VAMP_OBT, 4); // cap 8
        CardView ally = t3.spawnAlly(t3.bob(), ALLY_ID, 3);
        CardView lamprey = t3.spawnHandCard(t3.alice(), "100281");
        t3.game().reconcile();

        t3.startCombatAtStep(obt, ally, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.playAction(t3.alice(), "100281", obt, lamprey);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        assertThat(obt.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }
}
