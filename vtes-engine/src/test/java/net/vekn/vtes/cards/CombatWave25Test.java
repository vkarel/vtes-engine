package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 25 — final remaining {@code Combat} and {@code Action / Combat} cards:
 * <ul>
 *   <li>{@code 100358} — Cleave</li>
 *   <li>{@code 100674} — Expiate</li>
 *   <li>{@code 100963} — Imprison</li>
 *   <li>{@code 100982} — Inflict</li>
 *   <li>{@code 101518} — Punish</li>
 *   <li>{@code 101812} — Smite</li>
 * </ul>
 */
class CombatWave25Test {

    // John "Cop90" O'Malley (Imbued, jud ven)
    private static final String IMBUED_VEN = "200715";
    // Earl "Shaka74" Deams (Imbued, jud mar viz)
    private static final String IMBUED_MAR_JUD = "200397";
    // Jeremy MacNeil (Vampire, cel chi AUS POT PRE)
    private static final String VAMPIRE_ID = "200694";

    @Test
    void shouldMarkAllSixWave25CardsImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : new String[] { "100358", "100674", "100963", "100982", "101518", "101812" }) {
            assertThat(t.cards().byId(id).isImplemented()).as("card %s implemented", id).isTrue();
        }
    }

    @Test
    void shouldConjureCleaveMeleeWeaponSpendOneConvictionAndBurnAtCombatEnd() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_VEN, 4);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Attributes.CONVICTION, 2);
        CardView vamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 6);

        t.startStandaloneCombat(imbued, vamp);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        CardView cleave = t.spawnHandCard(t.alice(), "100358");
        t.playAction(t.alice(), "100358:conjure", imbued, cleave);

        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);
        assertThat(cleave.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cleave.attachedToId()).contains(imbued.id());

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), cleave);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Strength 1 + 1 = 2 damage dealt to vampire; Cleave burned at combat end
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(cleave.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldDeductConvictionAndApplyImprisonRestrictionsAndStrikeCost() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_MAR_JUD, 5);
        imbued.set(Attributes.LIFE, 5);
        imbued.set(Attributes.CONVICTION, 3);
        CardView vamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 6);

        CombatView combat = t.startStandaloneCombat(imbued, vamp);
        CardView imprison = t.spawnHandCard(t.alice(), "100963");
        t.playAction(t.alice(), "100963", imbued, imprison);

        // 2 conviction automatically deducted by CardCostCalculator
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);
        assertThat(combat.isManeuverToLongForbidden(vamp.id())).isTrue();
        assertThat(combat.isManeuverToCloseForbidden(vamp.id())).isTrue();
        assertThat(combat.isPressToContinueForbidden(vamp.id())).isTrue();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Vampire took 1 hand damage + paid 1 additional blood for non-SCE strike (6 -> 4)
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void shouldReflectHandStrikeDamageWithInflictAndDeductOneConviction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_MAR_JUD, 4);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Attributes.CONVICTION, 2);
        CardView vamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 6);

        t.startStandaloneCombat(imbued, vamp);
        CardView inflict = t.spawnHandCard(t.alice(), "100982");
        t.playAction(t.alice(), "100982", imbued, inflict);
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Vampire took 1 hand damage + 1 reflected damage from Inflict (6 -> 4)
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void shouldDealAggravatedRangedDamageAndBurnElectronicEquipmentWithSmite() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_VEN, 4);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Attributes.CONVICTION, 4);
        CardView vamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 6);
        CardView goggles = t.attachInPlayCard(t.bob(), vamp, "101007"); // IR Goggles

        t.startCombatAtStep(imbued, vamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView smite = t.spawnHandCard(t.alice(), "101812");
        t.playAction(t.alice(), "101812", imbued, smite);
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);

        // Playing Smite in CHOOSE_STRIKES automatically declares the Smite strike and passes impulse to Bob
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // IR Goggles burned and vampire took 2 aggravated damage -> torpor
        assertThat(goggles.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(vamp.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void shouldBurnOneConvictionWhenExpiateDoesNotReachTwoCloseRounds() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_MAR_JUD, 4);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Attributes.CONVICTION, 5);
        CardView vamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 6);

        t.startStandaloneCombat(imbued, vamp);
        CardView expiate = t.spawnHandCard(t.alice(), "100674");
        t.playAction(t.alice(), "100674", imbued, expiate);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Only 1 round occurred -> 1 conviction burned at combat end (5 -> 4)
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(4);
    }

    @Test
    void shouldAttachPunishBlockBloodGainAndBurnDuringNextUnlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_MAR_JUD, 4);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Disciplines.REDEMPTION, "INFERIOR");
        CardView targetVamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 4);

        t.enterMinionPhase(t.alice());
        CardView punish = t.spawnHandCard(t.alice(), "101518");
        t.playAction(t.alice(), "101518", imbued, punish,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, targetVamp));
        t.resolveCurrentActionUnblocked();

        assertThat(punish.region()).isEqualTo(Region.IN_PLAY);
        assertThat(punish.attachedToId()).contains(targetVamp.id());
        assertThat(punish.controllerId()).isEqualTo(t.alice().id());

        // Attempting to gain blood on the punished vampire has no effect
        targetVamp.set(Attributes.BLOOD, 6);
        assertThat(targetVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Next unlock phase of Alice: mandatory burn of Punish
        t.advanceToNextUnlock(t.alice());
        assertThat(t.alice().hasMandatoryGameActions()).isTrue();
        t.playAction(t.alice(), "101518:unlock_burn", t.alice(), punish);
        assertThat(punish.region()).isEqualTo(Region.ASH_HEAP);

        // Blood gain works again after Punish is burned
        targetVamp.set(Attributes.BLOOD, 6);
        assertThat(targetVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
    }
}
