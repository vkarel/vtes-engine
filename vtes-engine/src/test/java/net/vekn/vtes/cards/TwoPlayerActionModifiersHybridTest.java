package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * End-to-end tests for the 5 hybrid 2-Player Action Modifier cards:
 * Swallowed by the Night, Form of the Bat, Form of the Cobra, Obedient Flesh, and Swift Cover.
 */
class TwoPlayerActionModifiersHybridTest {

    private record Setup(CardTestHarness t, CardView aliceVamp, CardView bobVamp) {
    }

    private static Setup createSetup(String aliceVampId, String bobVampId) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.alice().set(Attributes.POOL, 30);
        t.bob().set(Attributes.POOL, 30);
        CardView aliceVamp = t.spawnVampire(t.alice(), aliceVampId, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), bobVampId, 4);
        return new Setup(t, aliceVamp, bobVamp);
    }

    @Test
    void swallowedByTheNightGrantsStealthOrCombatManeuver() {
        Setup s = createSetup("201736", "201711"); // Agnieszka (OBF)
        CardTestHarness t = s.t();
        CardView sbtn1 = t.spawnHandCard(t.alice(), "101913");
        CardView sbtn2 = t.spawnHandCard(t.alice(), "101913");

        t.declareBleed(t.alice(), s.aliceVamp());
        assertThat(t.usableActions(sbtn1, s.aliceVamp())).isEmpty();
        // Bob blocks with +1 intercept -> [obf] stealth modifier becomes usable during BLOCK_ATTEMPT
        s.bobVamp().set(Attributes.INTERCEPT, 1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), s.bobVamp()).passActionImpulse(t.bob());
        List<GameActionDefinition> defs = t.usableActions(sbtn1, s.aliceVamp());
        assertThat(defs).hasSize(1); // [obf] modifier only during BLOCK_ATTEMPT when stealth is needed
        t.playAction(t.alice(), defs.getFirst().id(), s.aliceVamp(), sbtn1);
        assertThat(t.currentAction().stealth()).isEqualTo(1);

        t.declareBlocked(t.alice())
                .passAllActionImpulse()
                .advanceCombatTo(CombatStep.DETERMINE_RANGE);

        CombatView combat = t.currentCombat();
        List<GameActionDefinition> combatDefs = t.usableActions(sbtn2, s.aliceVamp());
        assertThat(combatDefs).hasSize(1);
        t.playAction(t.alice(), combatDefs.getFirst().id(), s.aliceVamp(), sbtn2);

        // Use the maneuver granted by Swallowed by the Night to set range LONG
        t.maneuver(t.alice(), t.findCombatEffect("101913:maneuver").id(), "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void formOfTheBatModifierAndReactionCarryOverManeuverAndForbidEquipment() {
        Setup s = createSetup("201664", "201664"); // PRO on both
        CardTestHarness t = s.t();
        CardView bow = t.attachInPlayCard(t.alice(), s.aliceVamp(), "101014"); // Ivory Bow
        CardView batMod = t.spawnHandCard(t.alice(), "102223");
        CardView batReact = t.spawnHandCard(t.bob(), "102223");

        s.aliceVamp().set(Attributes.STEALTH, 1); // stealth > intercept so Bob can play +1 intercept
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), s.bobVamp());

        // Bob plays Form of the Bat [PRO] reaction (+1 intercept)
        List<GameActionDefinition> reactDefs = t.usableActions(batReact, s.bobVamp());
        assertThat(reactDefs).hasSize(1);
        t.playAction(t.bob(), reactDefs.getFirst().id(), s.bobVamp(), batReact);
        assertThat(t.currentAction().intercept()).isEqualTo(1);

        // Bob passes to Alice -> Alice plays Form of the Bat [pro] modifier (-1 intercept)
        t.passActionImpulse(t.bob());
        List<GameActionDefinition> modDefs = t.usableActions(batMod, s.aliceVamp());
        assertThat(modDefs).hasSize(1);
        t.playAction(t.alice(), modDefs.getFirst().id(), s.aliceVamp(), batMod);
        assertThat(t.currentAction().intercept()).isZero();

        // Give Bob +1 intercept so block succeeds against 1 stealth and combat starts with carryover on both
        s.bobVamp().set(Attributes.INTERCEPT, 1);
        t.declareBlocked(t.alice()).passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat.isEquipmentForbidden(s.aliceVamp().id())).isTrue();
        assertThat(combat.isEquipmentForbidden(s.bobVamp().id())).isTrue();

        // Both have 1 optional maneuver from Form of the Bat
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        UUID aliceBatEffect = combat.attachedEffects().stream()
                .filter(e -> s.aliceVamp().id().equals(e.subjectId().orElse(null))
                        && "102223:combat".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        t.maneuver(t.alice(), aliceBatEffect, "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Advance to CHOOSE_STRIKES -> Alice cannot use Ivory Bow (weapon strike forbidden)
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.legalStrikeCandidates(s.aliceVamp().id()))
                .noneMatch(c -> c.kind() == StrikeKind.WEAPON_STRIKE);
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.alice(), bow))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void formOfTheCobraStealsBloodInCombatOrGrantsStealthAsAnnounced() {
        Setup s = createSetup("201664", "201711"); // PRO on Alice
        CardTestHarness t = s.t();
        s.aliceVamp().set(Attributes.BLOOD, 2);
        s.bobVamp().set(Attributes.BLOOD, 4);
        CardView cobraMod = t.spawnHandCard(t.alice(), "102224");
        CardView cobraCombat = t.spawnHandCard(t.alice(), "102224");

        t.declareBleed(t.alice(), s.aliceVamp());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        List<GameActionDefinition> modDefs = t.usableActions(cobraMod, s.aliceVamp());
        assertThat(modDefs).hasSize(1);
        t.playAction(t.alice(), modDefs.getFirst().id(), s.aliceVamp(), cobraMod);
        assertThat(t.currentAction().stealth()).isEqualTo(1);

        // Bob blocks with +1 intercept; [PRO] modifier is NOT usable in BLOCK_ATTEMPT
        s.bobVamp().set(Attributes.INTERCEPT, 1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), s.bobVamp()).passActionImpulse(t.bob());
        assertThat(t.usableActions(cobraCombat, s.aliceVamp())).isEmpty();

        t.declareBlocked(t.alice()).passAllActionImpulse().advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Alice plays Form of the Cobra [pro], automatically declaring its special strike
        List<GameActionDefinition> combatDefs = t.usableActions(cobraCombat, s.aliceVamp());
        assertThat(combatDefs).hasSize(1);
        t.playAction(t.alice(), combatDefs.getFirst().id(), s.aliceVamp(), cobraCombat);
        assertThat(t.currentCombat().actingDeclaredStrike()).isPresent();
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Alice stole 1 blood (2 + 1 = 3) and Bob lost 1 blood (4 - 1 = 3)
        assertThat(s.aliceVamp().blood()).isEqualTo(3);
        assertThat(s.bobVamp().blood()).isEqualTo(3);
    }

    @Test
    void obedientFleshModifierReducesAllyInterceptAndCombatGrantsStrengthManeuverPreventOncePerRound() {
        Setup s = createSetup("201664", "201711"); // DOM + PRO on Alice
        CardTestHarness t = s.t();
        CardView bobAlly = t.spawnAlly(t.bob(), "102217", 2); // 47th Street Royals
        bobAlly.set(Attributes.INTERCEPT, 1);
        CardView ofMod = t.spawnHandCard(t.alice(), "102255");
        CardView ofCombat1 = t.spawnHandCard(t.alice(), "102255");
        CardView ofCombat2 = t.spawnHandCard(t.alice(), "102255");

        t.declareBleed(t.alice(), s.aliceVamp());
        assertThat(t.usableActions(ofMod, s.aliceVamp())).isEmpty();
        // Ally blocks -> Obedient Flesh becomes usable during BLOCK_ATTEMPT and reduces ally intercept (1 - 1 = 0)
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bobAlly).passActionImpulse(t.bob());
        List<GameActionDefinition> modDefs = t.usableActions(ofMod, s.aliceVamp());
        assertThat(modDefs).hasSize(1);
        t.playAction(t.alice(), modDefs.getFirst().id(), s.aliceVamp(), ofMod);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().intercept()).isZero();

        // Give ally +2 extra intercept (3 - 1 = 2 >= 1 stealth) so block proceeds to combat
        bobAlly.set(Attributes.INTERCEPT, 3);
        t.declareBlocked(t.alice()).passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // Play Obedient Flesh [DOM][PRO] in BEFORE_RANGE
        List<GameActionDefinition> combatDefs = t.usableActions(ofCombat1, s.aliceVamp());
        assertThat(combatDefs).hasSize(1);
        t.playAction(t.alice(), combatDefs.getFirst().id(), s.aliceVamp(), ofCombat1)
                .passCombatImpulseTo(t.alice());

        // Only one Obedient Flesh per round
        assertThat(t.usableActions(ofCombat2, s.aliceVamp())).isEmpty();
        assertThat(combat.effectiveStrength(s.aliceVamp().id())).isEqualTo(2);

        // Advance to CHOOSE_STRIKES, both hand strike -> ally deals 1 damage to Alice, Alice prevents 1
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int bloodBeforeDamage = s.aliceVamp().blood();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        t.preventDamage(t.alice(), t.damagePacketFor(s.aliceVamp()).packetId(),
                t.findCombatEffect("102255:combat").id(), "prevent", 1);
        assertThat(s.aliceVamp().blood()).isEqualTo(bloodBeforeDamage);
    }

    @Test
    void swiftCoverDodgesInCombatOrGrantsStealth() {
        Setup s = createSetup("201736", "201711"); // Agnieszka (OBF, Cathari)
        CardTestHarness t = s.t();
        CardView scStealth = t.spawnHandCard(t.alice(), "102342");
        CardView scDodge = t.spawnHandCard(t.alice(), "102342");

        t.declareBleed(t.alice(), s.aliceVamp());
        assertThat(t.usableActions(scStealth, s.aliceVamp())).isEmpty();
        // Bob blocks with +1 intercept -> Swift Cover stealth modifier becomes usable during BLOCK_ATTEMPT
        s.bobVamp().set(Attributes.INTERCEPT, 1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), s.bobVamp()).passActionImpulse(t.bob());
        List<GameActionDefinition> modDefs = t.usableActions(scStealth, s.aliceVamp());
        assertThat(modDefs).hasSize(1);
        t.playAction(t.alice(), modDefs.getFirst().id(), s.aliceVamp(), scStealth);
        assertThat(t.currentAction().stealth()).isEqualTo(1);

        t.declareBlocked(t.alice())
                .passAllActionImpulse()
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        int aliceBloodBefore = s.aliceVamp().blood();
        List<GameActionDefinition> dodgeDefs = t.usableActions(scDodge, s.aliceVamp());
        assertThat(dodgeDefs).hasSize(1);
        t.playAction(t.alice(), dodgeDefs.getFirst().id(), s.aliceVamp(), scDodge);
        assertThat(t.currentCombat().actingDeclaredStrike()).isPresent();
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(s.aliceVamp().blood()).isEqualTo(aliceBloodBefore);
    }
}
