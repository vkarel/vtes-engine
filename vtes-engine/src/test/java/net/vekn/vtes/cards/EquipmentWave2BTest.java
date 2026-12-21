package net.vekn.vtes.cards;

import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit and integration tests for Wave 2B (11 Armor, Vehicle, and Static/Utility Equipment cards).
 */
class EquipmentWave2BTest {

    private static final String VAMP_A = "200040";       // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_B = "201635";       // Adelino Da Silva (Camarilla Brujah, cap 5)
    private static final String MALK_A = "200137";       // Aristotle de Laurent (Malkavian antitribu, cap 9)
    private static final String CARDINAL = "201733";     // Aaradhya, The Callous Tyrant (Sabbat Cardinal, cap 10)
    private static final String SABBAT_OTHER = "200113"; // Anton (Sabbat Tzimisce, cap 8)

    @Test
    void allWave2BCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of(
                "100024", "100212", "100287", "100319", "100325",
                "100641", "100739", "100898", "100909", "101081", "102384")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void flakJacketPreventsOneDamageOncePerCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView flak = t.attachInPlayCard(t.bob(), bobVamp, "100739");
        CardView sword = t.attachInPlayCard(t.alice(), aliceVamp, "100139"); // Bastard Sword: 2 dmg
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), sword);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob());
        var flakGrant = combat.availablePreventionGrants(bobVamp.id()).stream()
                .filter(g -> g.spec().grantId().equals("100739:prevent"))
                .findFirst().orElseThrow();
        combat.preventDamage(t.bob().id(), flakGrant.sourceId(), flakGrant.spec().grantId(),
                flakGrant.targetPacketIds().getFirst(), 1);

        // Once per combat -> no longer usable this combat
        assertThat(combat.availablePreventionGrants(bobVamp.id()).stream()
                .filter(g -> g.spec().grantId().equals("100739:prevent"))
                .toList()).isEmpty();
        assertThat(combat.pendingDamagePackets().stream()
                .filter(p -> bobVamp.id().equals(p.targetMinionId()))
                .mapToInt(p -> p.remaining())
                .sum()).isEqualTo(1);
    }

    @Test
    void leatherJacketEnforcesMaxOneUnlocksAtEndOfTurnAndBurnsToPreventAllStrikeDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView jacket = t.spawnHandCard(t.alice(), "101081");
        CardView secondJacket = t.spawnHandCard(t.alice(), "101081");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101081", aliceVamp, jacket);
        t.resolveCurrentActionUnblocked();

        assertThat(jacket.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceVamp.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isTrue();

        // Max 1 Leather Jacket per minion
        aliceVamp.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("101081")
                .isUsable(t.game(), secondJacket, aliceVamp)).isFalse();

        // In combat, burning Leather Jacket prevents all 3 damage from Bang Nakh
        CardView bangNakh = t.attachInPlayCard(t.bob(), bobVamp, "100130");
        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseWeaponStrike(t.bob(), bangNakh);

        t.passCombatImpulseTo(t.alice());
        var jacketGrant = combat.availablePreventionGrants(aliceVamp.id()).stream()
                .filter(g -> g.spec().grantId().equals("strike"))
                .findFirst().orElseThrow();
        int pktId = jacketGrant.targetPacketIds().getFirst();
        int amt = combat.pendingDamagePackets().stream()
                .filter(p -> p.packetId() == pktId).findFirst().orElseThrow().remaining();
        combat.preventDamage(t.alice().id(), jacketGrant.sourceId(), jacketGrant.spec().grantId(), pktId, amt);
        assertThat(jacket.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.pendingDamagePackets().stream()
                .filter(p -> aliceVamp.id().equals(p.targetMinionId()))
                .mapToInt(p -> p.remaining())
                .sum()).isEqualTo(0);
    }

    @Test
    void bloodTearsOfKephranCanBurnToPreventTwoDamageOrGainTwoBlood() {
        // Mode 1: prevent 2 damage
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_A, 6);
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_B, 5);
        CardView tears1 = t1.attachInPlayCard(t1.bob(), b1, "100212");
        CardView bangNakh = t1.attachInPlayCard(t1.alice(), a1, "100130"); // 3 dmg
        t1.game().reconcile();

        CombatView combat = t1.startCombatAtStep(a1, b1, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.chooseWeaponStrike(t1.alice(), bangNakh);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatImpulseTo(t1.bob());
        var tearsGrant = combat.availablePreventionGrants(b1.id()).stream()
                .filter(g -> g.spec().grantId().equals("100212:prevent"))
                .findFirst().orElseThrow();
        combat.preventDamage(t1.bob().id(), tearsGrant.sourceId(), tearsGrant.spec().grantId(),
                tearsGrant.targetPacketIds().getFirst(), 2);

        assertThat(tears1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.pendingDamagePackets().stream()
                .filter(p -> b1.id().equals(p.targetMinionId()))
                .mapToInt(p -> p.remaining())
                .sum()).isEqualTo(1);

        // Mode 2: gain 2 blood capped at capacity
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_A, 5); // cap 6
        CardView tears2 = t2.attachInPlayCard(t2.alice(), a2, "100212");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100212:gain_blood", a2, tears2);
        assertThat(tears2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(a2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
    }

    @Test
    void hawgGrantsOptionalPressAndEnforcesOneVehicleLimit() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView hawg = t.attachInPlayCard(t.alice(), aliceVamp, "100898");
        CardView secondVehicle = t.spawnHandCard(t.alice(), "102384"); // Lambreta
        t.game().reconcile();

        assertThat(t.cards().byId("100898").isVehicle()).isTrue();
        assertThat(t.game().combatEffectDefinitions().findById("100898:press")).isPresent();
        assertThat(hawg.region()).isEqualTo(Region.IN_PLAY);
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("102384")
                .isUsable(t.game(), secondVehicle, aliceVamp)).isFalse();
    }

    @Test
    void helicopterLocksOnEquipAndLocksToUnlockAfterSuccessfulAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView heli = t.spawnHandCard(t.alice(), "100909");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100909", aliceVamp, heli);
        t.resolveCurrentActionUnblocked();
        assertThat(heli.region()).isEqualTo(Region.IN_PLAY);
        assertThat(heli.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Next turn: unlock both, bleed successfully, then lock Helicopter in POST_ACTION window to unlock bearer
        aliceVamp.set(Attributes.LOCKED, false);
        heli.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), aliceVamp);
        t.passActionImpulse(t.alice());
        t.passActionImpulse(t.bob()); // declines block
        t.passActionImpulse(t.alice());
        t.passActionImpulse(t.bob()); // resolves bleed -> enters POST_ACTION window
        assertThat(t.currentAction().state()).isEqualTo(net.vekn.vtes.enums.ActionState.POST_ACTION);
        t.playAction(t.alice(), "100909:unlock", aliceVamp, heli);
        assertThat(heli.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void lambretaLocksToGiveBlockingMinionMinusOneIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        bobVamp.set(Attributes.INTERCEPT, 1);
        CardView lambreta = t.attachInPlayCard(t.alice(), aliceVamp, "102384");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aliceVamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        int interceptBefore = t.currentAction().intercept();
        t.passActionImpulseTo(t.alice());

        t.playAction(t.alice(), "102384:minus_intercept", aliceVamp, lambreta);
        assertThat(lambreta.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(interceptBefore - 1);
    }

    @Test
    void agateTalismanLocksDuringPollingForPlusOneVote() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6); // cap 6 >= 4
        CardView talisman = t.attachInPlayCard(t.alice(), aliceVamp, "100024");
        CardView praxis = t.spawnHandCard(t.alice(), "101447"); // Praxis Seizure: Amsterdam
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101447", aliceVamp, praxis);
        t.resolveCurrentActionUnblocked();

        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        // Advance from PRE_POLLING into POLLING
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(ref.state()).isEqualTo(net.vekn.vtes.enums.ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(aliceVamp)).isEqualTo(0);

        t.playAction(t.alice(), "100024:vote", aliceVamp, talisman);
        assertThat(talisman.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(aliceVamp)).isEqualTo(1);
    }

    @Test
    void changelingSkinMaskGrantsSuperiorObfuscateAndBurnsForPlusTwoIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5); // no OBF naturally
        CardView mask = t.attachInPlayCard(t.bob(), bobVamp, "100325");
        t.game().reconcile();

        assertThat(bobVamp.enumValue(Disciplines.OBFUSCATE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        t.enterMinionPhase(t.alice());
        aliceVamp.set(Attributes.STEALTH, 1);
        t.declareBleed(t.alice(), aliceVamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.bob());
        int interceptBefore = t.currentAction().intercept();

        t.playAction(t.bob(), "100325:intercept", bobVamp, mask);
        assertThat(mask.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().intercept()).isEqualTo(interceptBefore + 2);
        // After burning mask, superior OBF is gone
        assertThat(bobVamp.enumValue(Disciplines.OBFUSCATE, DisciplineLevel.class).value()).isNull();
    }

    @Test
    void enchantedMarionetteGrantsPlusOneBleedAndBleedStealthToMalkavianAntitribu() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView malkA = t.spawnVampire(t.alice(), MALK_A, 9);
        t.attachInPlayCard(t.alice(), malkA, "100641");
        t.game().reconcile();

        assertThat(malkA.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), malkA);
        assertThat(t.currentAction().stealth()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void chaliceOfKinshipGivesEachOtherReadySabbatVampireOneBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cardinal = t.spawnVampire(t.alice(), CARDINAL, 5);
        CardView otherSabbat = t.spawnVampire(t.alice(), SABBAT_OTHER, 4); // cap 8
        CardView camVamp = t.spawnVampire(t.alice(), VAMP_A, 3); // Camarilla: should NOT gain blood
        CardView chalice = t.attachInPlayCard(t.alice(), cardinal, "100319");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100319:blood", cardinal, chalice);
        t.resolveCurrentActionUnblocked();

        assertThat(cardinal.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(otherSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(camVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void cameraPhoneBleedsAtPlusOneIgnoringOtherEquipmentBleedBonus() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView phone = t.attachInPlayCard(t.alice(), aliceVamp, "100287");
        t.attachInPlayCard(t.alice(), aliceVamp, "101073"); // Laptop Computer (+1 bleed)
        t.game().reconcile();

        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100287:bleed", aliceVamp, phone);
        t.resolveCurrentActionUnblocked();

        // Base bleed (1) + Camera Phone (+1) = 2 (Laptop Computer's +1 is suppressed)
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void electronicEquipmentAttributeIsMarkedOnAllElectronicCards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String electronicId : java.util.List.of("100287", "101007", "101073", "101106", "101398")) {
            assertThat(t.cards().byId(electronicId).isElectronic())
                    .as("Expected card %s to be marked electronic", electronicId)
                    .isTrue();
        }
        assertThat(t.cards().byId("100898").isElectronic()).isFalse();
        assertThat(t.cards().byId("100139").isElectronic()).isFalse();
    }
}
