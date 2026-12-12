package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;

/**
 * End-to-end integration tests for Combat Batch C2 cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerCombatBatchC2Test {

    private static CardTestHarness createFixture() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.alice(), "100567");
            t.spawnLibraryCard(t.bob(), "100567");
        }
        return t;
    }

    private static CardView addVampire(
            CardTestHarness t, PlayerView controller, int capacity, int blood,
            Sect sect, String path, Map<String, DisciplineLevel> disciplines) {
        CardView vamp = t.spawnVampire(controller, "200001", blood);
        vamp.set(Attributes.CAPACITY, capacity);
        if (sect != null) {
            vamp.set(Attributes.SECT, sect.name());
        }
        if (path != null) {
            vamp.set(Card.PATH, path);
        }
        disciplines.forEach(vamp::set);
        t.game().reconcile();
        return vamp;
    }

    private static CombatView startRushCombat(CardTestHarness t, CardView actor, CardView defender) {
        CardView bumsRush = t.spawnHandCard(t.alice(), "100266");
        t.playAction(t.alice(), "100266", actor, bumsRush, Arg.of(Attributes.TARGET_MINION, defender))
                .resolveCurrentActionUnblocked();
        return t.currentCombat();
    }

    @Test
    void diversionCoversLimitedAdditionalStrikePreventionAndRangedStealWithManeuver() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 4, Sect.ANARCH, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.INFERIOR,
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Sect.ANARCH, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR,
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));

        CardView aliceDivTha = t.spawnHandCard(t.alice(), "100563");
        CardView aliceDivCel = t.spawnHandCard(t.alice(), "100563");
        CardView bobDivFor = t.spawnHandCard(t.bob(), "100563");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        // Alice plays [tha] Diversion in DETERMINE_RANGE -> immediately maneuvers to LONG range
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE)
                .passCombatImpulseTo(t.alice())
                .playAction(t.alice(), "100563_3", aliceActor, aliceDivTha);
        CombatEffectView thaEffect = t.findCombatEffect("100563:tha");
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Pass 0: Alice steals 1 blood at LONG range (4 -> 5, Bob 5 -> 4)
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseCardStrike(t.alice(), StrikeKind.SPECIAL, thaEffect, "100563:tha")
                .chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(aliceActor.blood()).isEqualTo(5);
        assertThat(bobDefender.blood()).isEqualTo(4);

        // In GAIN_ADDITIONAL_STRIKE, Alice plays [cel] Diversion -> 1 limited additional strike
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "100563", aliceActor, aliceDivCel);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);

        // Test [for] Diversion prevention (2 damage) in pass 1 at CLOSE range
        combat.setRange(CombatRange.CLOSE);
        t.passCombatStep().chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "100563_2", bobDefender, bobDivFor);
        t.preventDamage(t.bob(), t.damagePacketFor(bobDefender).packetId(),
                t.findCombatEffect("100563_2").id(), "prevent", 1)
                .passCombatStep();
        assertThat(bobDefender.blood()).isEqualTo(4);
    }

    @Test
    void dustUpCoversUndodgeableHandStrikeDodgeWithAdditionalStrikeAndPotenceStrike() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Sect.ANARCH, null, Map.of(
                Disciplines.ANIMALISM, DisciplineLevel.INFERIOR,
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Sect.ANARCH, null, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));

        CardView aliceDustAni = t.spawnHandCard(t.alice(), "100597");
        CardView bobDodge = t.spawnHandCard(t.bob(), "100567");
        CardView bobDustPot = t.spawnHandCard(t.bob(), "100597");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Alice plays [ani] Dust Up -> undodgeable hand strike +1 (2N); Bob plays Dodge -> still takes 2
        t.playAction(t.alice(), "100597", aliceActor, aliceDustAni);
        assertThat(combat.actingDeclaredStrike()).isPresent();
        t.playAction(t.bob(), "100567", bobDefender, bobDodge);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep();
        assertThat(bobDefender.blood()).isEqualTo(3);

        // Verify [pot] Dust Up (+2 hand strike) and [cel] Dust Up (dodge + 1 limited additional strike) in Round 2
        combat.setPressContinues(true);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE)
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        CardView aliceDustCel = t.spawnHandCard(t.alice(), "100597");
        t.playAction(t.alice(), "100597_2", aliceActor, aliceDustCel);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        assertThat(combat.actingDeclaredStrike()).isPresent();

        t.playAction(t.bob(), "100597_3", bobDefender, bobDustPot);
        assertThat(aliceActor.blood()).isEqualTo(5); // Dodged Bob's [pot] strike
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }

    @Test
    void bloodFuryRequiresCloseRangeBlocksFortitudePreventionAndSuppressesOpposingWeaponDamage() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, null, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 6, null, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR));
        CardView magnum = t.attachInPlayCard(t.bob(), bobDefender, "100001"); // .44 Magnum (2R)

        CardView bloodFury = t.spawnHandCard(t.alice(), "100201");
        CardView skinOfSteel = t.spawnHandCard(t.bob(), "101792"); // [for] Prevent 1

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Not usable at LONG range
        assertThatThrownBy(() -> t.playAction(t.alice(), "100201_2", aliceActor, bloodFury))
                .isInstanceOf(EngineInvalidArgumentException.class);

        combat.setRange(CombatRange.CLOSE);
        t.playAction(t.alice(), "100201_2", aliceActor, bloodFury);
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(combat.actingDeclaredStrike()).isPresent();
        t.chooseWeaponStrike(t.bob(), magnum);

        // Bob's .44 Magnum inflicted 0 damage; Alice's 3N damage cannot be prevented by Skin of Steel ([for])
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.pendingDamagePackets()).hasSize(1);
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "101792", bobDefender, skinOfSteel);
        CombatEffectView skinEffect = t.findCombatEffect("101792");
        int packetId = combat.pendingDamagePackets().getFirst().packetId();

        assertThatThrownBy(() -> t.preventDamage(t.bob(), packetId, skinEffect.id(), "prevent", 1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.passCombatStep();
        assertThat(aliceActor.blood()).isEqualTo(4); // Weapon damage suppressed
        assertThat(bobDefender.blood()).isEqualTo(2); // 6 - 1 (Skin of Steel) - 3N unprevented
    }

    @Test
    void soulBurnDealsRangedUnpreventableByFortitudeAndSuppressesOpposingWeaponDamage() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, null, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR));
        CardView magnum = t.attachInPlayCard(t.bob(), bobDefender, "100001");

        CardView soulBurn = t.spawnHandCard(t.alice(), "101829");
        CardView skinOfSteel = t.spawnHandCard(t.bob(), "101792");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .playAction(t.alice(), "101829_2", aliceActor, soulBurn);
        assertThat(combat.actingDeclaredStrike()).isPresent();
        t.chooseWeaponStrike(t.bob(), magnum);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "101792", bobDefender, skinOfSteel);
        CombatEffectView skinEffect = t.findCombatEffect("101792");
        int packetId = combat.pendingDamagePackets().getFirst().packetId();

        assertThatThrownBy(() -> t.preventDamage(t.bob(), packetId, skinEffect.id(), "prevent", 1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.passCombatStep();
        assertThat(aliceActor.blood()).isEqualTo(4); // No weapon damage
        assertThat(bobDefender.blood()).isEqualTo(2); // 5 - 1 (Skin of Steel) - 2R
    }

    @Test
    void danceWithTheDevilGrantsCloseManeuverAndPaidExtraCloseManeuverAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, null, "Caine", Map.of(
                Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of(
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        CardView bobPursuit = t.spawnHandCard(t.bob(), "101523");
        CardView bobPursuit2 = t.spawnHandCard(t.bob(), "101523");
        CardView aliceDance = t.spawnHandCard(t.alice(), "102315");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE)
                .passCombatImpulse(t.alice())
                .playAction(t.bob(), "101523", bobDefender, bobPursuit);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Now that range is LONG, Alice plays [OBF] Dance with the Devil -> immediately uses free maneuver to return to CLOSE
        t.playAction(t.alice(), "102315_2", aliceActor, aliceDance);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(aliceActor.blood()).isEqualTo(5);

        // Bob maneuvers back to LONG with a second Pursuit; Alice then uses stored paid extra_maneuver (burns 1 blood -> 4 left)
        t.playAction(t.bob(), "101523", bobDefender, bobPursuit2);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        t.maneuver(t.alice(), t.findCombatEffect("102315_2").id(), "extra_maneuver", CombatRange.CLOSE);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(aliceActor.blood()).isEqualTo(4);
    }

    @Test
    void mythicFormAppliesCombatStrengthPreventionRoundOneManeuverAndOncePerRoundAggStrike() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 7, null, null, Map.of(
                Disciplines.PROTEAN, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 7, null, null, Map.of());

        CardView mythic1 = t.spawnHandCard(t.alice(), "101262");
        CardView mythic2 = t.spawnHandCard(t.alice(), "101262");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        // Play Mythic Form [PRO] in Round 1 BEFORE_RANGE (costs 3 blood -> 4 left, +1 strength -> 2)
        t.playAction(t.alice(), "101262_2", aliceActor, mythic1);
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(combat.effectiveStrength(aliceActor.id())).isEqualTo(2);

        // Second Mythic Form in the same combat is illegal
        t.passCombatImpulseTo(t.alice());
        assertThatThrownBy(() -> t.playAction(t.alice(), "101262", aliceActor, mythic2))
                .isInstanceOf(EngineInvalidArgumentException.class);

        CombatEffectView mythicEffect = t.findCombatEffect("101262_2");
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE)
                .maneuver(t.alice(), mythicEffect.id(), "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Use 2R aggravated strike from Mythic Form [PRO]
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseCardStrike(t.alice(), StrikeKind.SPECIAL, mythicEffect, "101262:strike")
                .chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.finishCombat();
        assertThat(bobDefender.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void voraciousVerminDodgesAndGrantsAdditionalRangedBurnWeaponStrike() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, null, null, Map.of(
                Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of());
        CardView magnum = t.attachInPlayCard(t.bob(), bobDefender, "100001");
        CardView vermin = t.spawnHandCard(t.alice(), "102266");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .playAction(t.alice(), "102266_2", aliceActor, vermin);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        CombatEffectView burnEffect = t.findCombatEffect("102266:burn_weapon");

        // Pass 0: Alice's Dodge was auto-declared; Bob shoots .44 Magnum
        assertThat(combat.actingDeclaredStrike()).isPresent();
        t.chooseWeaponStrike(t.bob(), magnum);
        assertThat(aliceActor.blood()).isEqualTo(5);

        // Pass 1: Alice's additional strike burns Bob's .44 Magnum
        t.passCombatStep()
                .chooseCardStrike(t.alice(), StrikeKind.SPECIAL, burnEffect, "102266:burn_weapon");
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void windDanceDodgesAndGrantsLimitedAdditionalDodgeStrikeAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, null, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, null, null, Map.of(
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        CardView blur = t.spawnHandCard(t.bob(), "100227");
        CardView windDance = t.spawnHandCard(t.alice(), "102185");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .playAction(t.alice(), "102185_2", aliceActor, windDance);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        CombatEffectView windEffect = t.findCombatEffect("102185_2");

        // Pass 0: Wind Dance auto-declared Alice's dodge; Bob declares first hand strike
        assertThat(combat.actingDeclaredStrike()).isPresent();
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // GAIN_ADDITIONAL_STRIKE: Bob plays Blur for 1 limited additional strike
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "100227", bobDefender, blur);

        // Pass 1: Alice's additional strike must be DODGE, dodging Bob's second hand strike too
        t.passCombatStep();
        assertThatThrownBy(() -> t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.chooseCardStrike(t.alice(), StrikeKind.DODGE, windEffect, "102185:dodge_sup")
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(aliceActor.blood()).isEqualTo(5); // Dodged both strikes
    }
}
