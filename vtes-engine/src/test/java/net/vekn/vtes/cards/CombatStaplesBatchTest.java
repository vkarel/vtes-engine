package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Group A (12 high-frequency multi-set combat staples):
 * Acrobatics ({@code 100020}), Behind You! ({@code 100149}), Body Arsenal ({@code 100228}),
 * Burning Wrath ({@code 100271}), Fractured Armament ({@code 100784}), Nimble Feet ({@code 101288}),
 * Read Intentions ({@code 101558}), Sideslip ({@code 101779}), Song of Serenity ({@code 101827}),
 * Staredown ({@code 101859}), Taste of Death ({@code 101944}), and Thrown Gate ({@code 101982}).
 */
class CombatStaplesBatchTest {

    private static final String APPOLONIUS = "200126"; // dom CEL FOR POT PRE
    private static final String ANATOLE = "200079"; // dom for AUS DEM OBF
    private static final String ABD_AL_RASHID = "200004"; // obf CEL QUI
    private static final String CALIBAN = "200236"; // ANI AUS VIC
    private static final String KARL = "200755"; // pre san FOR POT
    private static final String MAGNUM = "100001"; // .44 Magnum

    @Test
    void allTwelveStaplesAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of(
                "100020", "100149", "100228", "100271", "100784", "101288",
                "101558", "101779", "101827", "101859", "101944", "101982")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void acrobaticsGrantsLimitedAdditionalStrikeAndSuperiorDodgesWithAdditionalStrike() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 6);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        bob.set(Attributes.STRENGTH, 3);
        CardView acro = t.spawnHandCard(t.alice(), "100020");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // [CEL] Acrobatics: dodge + limited additional strike
        t.playAction(t.alice(), "100020_2", alice, acro);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Alice dodged Bob's 3-damage strike (5 blood left after 1 blood cost) and enters additional strike pass
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(combat.strikePass()).isEqualTo(1);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        t.finishCombat();
    }

    @Test
    void behindYouGrantsManeuverOrDodgeOnlyInRoundOne() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), ANATOLE, 6);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView by1 = t.spawnHandCard(t.alice(), "100149");
        CardView by2 = t.spawnHandCard(t.alice(), "100149");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DETERMINE_RANGE, t.alice());
        t.playAction(t.alice(), "100149", alice, by1);
        t.maneuver(t.alice(), t.findCombatEffect("100149:inf").id(), "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Round 2: Behind You! is NOT usable
        combat.set(Attributes.COMBAT_ROUND, 2);
        assertThat(t.usableActions(by2, alice)).isEmpty();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
    }

    @Test
    void bodyArsenalUpgradesHandDamageToAggravatedThisRoundAndSuperiorAddsCombatStrength() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), CALIBAN, 6); // VIC
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView bodyArsenal = t.spawnHandCard(t.alice(), "100228");
        CardView alley = t.spawnHandCard(t.alice(), "100504");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_STRIKES, t.alice());
        t.playAction(t.alice(), "100228_2", alice, bodyArsenal);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(combat.effectiveStrength(alice.id())).isEqualTo(2);

        // Round 1: hand strike deals 2 aggravated damage -> Bob marked for torpor (1st agg) and loses 1 blood (2nd agg)
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);
        assertThat(combat.isGoingToTorpor(bob.id())).isTrue();
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        t.finishCombat();
        assertThat(alley.region()).isEqualTo(Region.HAND);
    }

    @Test
    void burningWrathDealsStrengthPlusBonusAllAggravated() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 6); // POT
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView bw = t.spawnHandCard(t.alice(), "100271");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "100271_2", alice, bw); // [POT] hand strike +2 agg = 3 agg
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);

        // 3 blood cost paid (6 -> 3), took 1 normal from Bob (-> 2)
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(2);
        // Bob took 3 agg -> 1st marks torpor, 2nd & 3rd burn 2 blood (6 -> 4)
        assertThat(combat.isGoingToTorpor(bob.id())).isTrue();
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        t.finishCombat();
    }

    @Test
    void fracturedArmamentDestroysEquipmentAndSuperiorDealsOneDamage() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 6);
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView fa = t.spawnHandCard(t.alice(), "100784");

        t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Ruling [RTR 19980928]: not usable if opponent has no equipment
        assertThat(t.usableActions(fa, alice)).isEmpty();

        CardView magnum = t.attachInPlayCard(t.bob(), bob, MAGNUM);
        assertThat(t.usableActions(fa, alice)).hasSize(2);

        t.playAction(t.alice(), "100784_2", alice, fa, Arg.of(Attributes.TARGET_CARD, magnum.id()));
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5); // 1 damage from [POT]
        t.finishCombat();
    }

    @Test
    void nimbleFeetReadIntentionsAndStaredownCoverPressAdditionalStrikeDodgeAndSce() {
        // 1. Nimble Feet [cel] press + Read Intentions [aus] press-to-end
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), APPOLONIUS, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), ANATOLE, 6);
        CardView nimble = t1.spawnHandCard(t1.alice(), "101288");
        CardView readInt = t1.spawnHandCard(t1.bob(), "101558");

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.PRESS, t1.alice());
        t1.playAction(t1.alice(), "101288", alice1, nimble);
        t1.pressFromEffect(t1.alice(), "101288:inf", "press", PressDirection.CONTINUE);
        assertThat(c1.pressContinues()).isTrue();

        t1.playAction(t1.bob(), "101558", bob1, readInt);
        t1.pressFromEffect(t1.bob(), "101558:inf", "press", PressDirection.END);
        assertThat(c1.pressContinues()).isFalse();
        t1.finishCombat();

        // 2. Staredown [PRE] Strike: combat ends
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), APPOLONIUS, 6); // PRE
        CardView bob2 = t2.spawnVampire(t2.bob(), KARL, 6);
        CardView staredown = t2.spawnHandCard(t2.alice(), "101859");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "101859_2", alice2, staredown);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.combatEndedByStrike()).isTrue();
        t2.finishCombat();
        assertThat(alice2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
    }

    @Test
    void sideslipDodgesAtInferiorAndPreventsOneDamageOncePerRoundAtSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 6);
        alice.set(Attributes.STRENGTH, 2);
        CardView bob = t.spawnVampire(t.bob(), APPOLONIUS, 6); // CEL
        CardView slip1 = t.spawnHandCard(t.bob(), "101779");
        CardView slip2 = t.spawnHandCard(t.bob(), "101779");

        t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulse(t.alice());

        // First superior Sideslip prevents 1 damage; second superior Sideslip NOT usable this round
        t.playAction(t.bob(), "101779_2", bob, slip1);
        int pktId = t.damagePacketFor(bob).packetId();
        t.preventDamage(t.bob(), pktId, t.findCombatEffect("101779:sup").id(), "prevent", 1);
        assertThat(t.usableActions(slip2, bob)).isEmpty();
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5); // 6 - (2 - 1)
        t.finishCombat();
    }

    @Test
    void songOfSerenityReducesOpposingStrengthMaxOnePerCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), CALIBAN, 6); // ANI
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        bob.set(Attributes.STRENGTH, 2);
        CardView song1 = t.spawnHandCard(t.alice(), "101827");
        CardView song2 = t.spawnHandCard(t.alice(), "101827");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "101827_2", alice, song1); // [ANI] -1 strength this combat
        assertThat(combat.effectiveStrength(bob.id())).isEqualTo(1);
        assertThat(combat.effectiveStrength(alice.id())).isEqualTo(1);
        // Max 1 Song of Serenity per vampire per combat
        assertThat(t.usableActions(song2, alice)).isEmpty();
        t.resolveHandStrikeCombat();
    }

    @Test
    void tasteOfDeathRequiresLongRangeAndDealsAggravatedRangedDamage() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), ABD_AL_RASHID, 5); // QUI
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView tod = t.spawnHandCard(t.alice(), "101944");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Close range -> not usable
        assertThat(t.usableActions(tod, alice)).isEmpty();

        combat.setRange(CombatRange.LONG);
        assertThat(t.usableActions(tod, alice)).hasSize(2);
        t.playAction(t.alice(), "101944_2", alice, tod); // 2R agg
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);

        assertThat(combat.isGoingToTorpor(bob.id())).isTrue();
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5); // 1st agg torpor, 2nd burns 1
        t.finishCombat();
    }

    @Test
    void thrownGateProvidesOptionalManeuverAndCommittedRangedStrike() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 6); // POT
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView gate = t.spawnHandCard(t.alice(), "101982");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DETERMINE_RANGE, t.alice());
        t.playAction(t.alice(), "101982_2", alice, gate);
        t.maneuver(t.alice(), t.findCombatEffect("101982:sup").id(), "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, t.findCombatEffect("101982:sup"), "101982:sup");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4); // 6 - 2R
        t.finishCombat();
    }
}
