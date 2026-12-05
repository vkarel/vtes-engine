package net.vekn.vtes.cards;

import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for 5th Edition Vampires Batch 1:
 * Abaddon ({@code 201663}), Ariane ({@code 200132}), Castellan ({@code 201668}),
 * Crossbreaker ({@code 201745}), Martina Srnankova ({@code 201601}),
 * Serhat Gunde ({@code 201772}), Verrix ({@code 201777}), and Roy ({@code 201684}).
 */
class V5VampiresBatch1Test {

    private static final String ABADDON = "201663";
    private static final String ARIANE = "200132";
    private static final String CASTELLAN = "201668";
    private static final String CROSSBREAKER = "201745"; // Sabbat Bishop
    private static final String MARTINA = "201601"; // Anarch Gangrel (untitled)
    private static final String SERHAT = "201772";
    private static final String VERRIX = "201777";
    private static final String ROY = "201684";

    @Test
    void abaddonGetsOneOptionalManeuverAndOneOptionalPressEachCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView abaddon = t.spawnVampire(t.alice(), ABADDON, 8);
        CardView bob = t.spawnVampire(t.bob(), MARTINA, 6);

        CombatView combat = t.startCombatAtStep(abaddon, bob, CombatStep.DETERMINE_RANGE, t.alice());
        t.maneuverFromCard(t.alice(), abaddon, ABADDON, "201663:maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);

        t.pressFromEffect(t.alice(), "201663:combat", "201663:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
        // Once per combat: maneuver already spent in Round 1
        assertThat(combat.availableManeuverGrants(abaddon.id())).isEmpty();
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void arianeGetsMinusOneStealthDuringUndirectedActionsOnly() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ariane = t.spawnVampire(t.alice(), ARIANE, 3);
        CardView hook = t.spawnHandCard(t.alice(), "101191"); // +1 stealth undirected equip

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101191", ariane, hook);
        ActionView equip = t.game().view().currentAction().orElseThrow();
        assertThat(equip.isDirected()).isFalse();
        assertThat(equip.stealth()).isZero(); // +1 equip - 1 Ariane = 0
        t.resolveCurrentActionUnblocked();

        // Directed action (bleed): unaffected (0 stealth, not -1)
        ariane.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), ariane);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.isDirected()).isTrue();
        assertThat(bleed.stealth()).isZero();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void castellanGetsPlusOneInterceptOnDirectedActionsAndMinusOneOnUndirectedActions() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), MARTINA, 6);
        CardView castellan = t.spawnVampire(t.bob(), CASTELLAN, 6);
        CardView hook = t.spawnHandCard(t.alice(), "101191"); // +1 stealth undirected
        CardView senses = t.spawnHandCard(t.bob(), "100644"); // Enhanced Senses (+1 intercept [aus])

        // 1. Directed bleed action -> Castellan gets +1 intercept
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), castellan);
        assertThat(t.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
        t.passAllActionImpulse();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 2. Undirected +1 stealth equip -> Castellan has -1 intercept; playing +1 intercept nets 0 (< 1 stealth)
        actor.set(Attributes.LOCKED, false);
        castellan.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101191", actor, hook);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), castellan);
        t.playAction(t.bob(), "100644", castellan, senses);
        assertThat(t.game().view().currentAction().orElseThrow().intercept()).isZero(); // -1 + 1 = 0
    }

    @Test
    void crossbreakerCanBurnOneBloodOncePerRoundForAggravatedHandStrikes() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView crossbreaker = t.spawnVampire(t.alice(), CROSSBREAKER, 8);
        CardView bob = t.spawnVampire(t.bob(), ABADDON, 8);

        CombatView combat = t.startCombatAtStep(crossbreaker, bob, CombatStep.BEFORE_STRIKES, t.alice());
        t.playAction(t.alice(), "201745:agg_hands", crossbreaker, crossbreaker);
        assertThat(crossbreaker.blood()).isEqualTo(7);
        assertThat(combat.handStrikeDamageType(crossbreaker.id())).isEqualTo(DamageType.AGGRAVATED);

        // Cannot activate a second time in the same round
        t.passCombatImpulseTo(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("201745:agg_hands")
                .isUsable(t.game(), crossbreaker, crossbreaker)).isFalse();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Abaddon presses to continue into Round 2 -> Crossbreaker's Round 1 effect expires and ability resets
        t.pressFromEffect(t.bob(), "201663:combat", "201663:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.handStrikeDamageType(crossbreaker.id())).isEqualTo(DamageType.NORMAL);
        assertThat(t.game().gameActionDefinitions().byId("201745:agg_hands")
                .isUsable(t.game(), crossbreaker, crossbreaker)).isTrue();
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void martinaGetsPlusOneInterceptOnBleedActionsAndVerrixGetsPlusOneStealthOnBleedActions() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView verrix = t.spawnVampire(t.alice(), VERRIX, 7);
        CardView martina = t.spawnVampire(t.bob(), MARTINA, 6);
        CardView hook = t.spawnHandCard(t.alice(), "101191");

        // 1. Bleed: Verrix gets +1 stealth, Martina gets +1 intercept
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), verrix);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), martina);
        assertThat(bleed.intercept()).isEqualTo(1);
        t.passAllActionImpulse();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 2. Non-bleed (equip): neither gets bleed bonus
        verrix.set(Attributes.LOCKED, false);
        martina.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101191", verrix, hook);
        ActionView equip = t.game().view().currentAction().orElseThrow();
        assertThat(equip.stealth()).isEqualTo(1); // Only equip's +1 stealth
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), martina);
        assertThat(equip.intercept()).isZero();
    }

    @Test
    void serhatGundeGetsOneOptionalPressEachCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView serhat = t.spawnVampire(t.alice(), SERHAT, 7);
        CardView bob = t.spawnVampire(t.bob(), MARTINA, 6);

        CombatView combat = t.startCombatAtStep(serhat, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);

        t.pressFromEffect(t.alice(), "201772:combat", "201772:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(combat.availablePressGrants(serhat.id())).isEmpty();
        t.finishCombat();
    }

    @Test
    void royLocksDuringControllerDiscardPhaseEvenInTorporAndGetsPlusOneStrengthVsTitledVampires() {
        // 1. +1 strength against titled vampires (Crossbreaker is Bishop), not against untitled (Martina)
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView roy = t.spawnVampire(t.alice(), ROY, 2);
        CardView bishop = t.spawnVampire(t.bob(), CROSSBREAKER, 8);
        CardView untitled = t.spawnVampire(t.bob(), MARTINA, 6);

        CombatView c1 = t.startCombatAtStep(roy, bishop, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(c1.effectiveStrength(roy.id())).isEqualTo(2);
        c1.enterEndOfCombat();
        t.finishCombat();

        CombatView c2 = t.startCombatAtStep(roy, untitled, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(c2.effectiveStrength(roy.id())).isEqualTo(1);
        c2.enterEndOfCombat();
        t.finishCombat();

        // 2. Unlocked ready Roy locks when Alice enters her Discard phase (not during Bob's Discard phase)
        t.enterDiscardPhase(t.bob());
        assertThat(t.game().view().phase()).isEqualTo(Phase.DISCARD);
        assertThat(roy.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t.enterDiscardPhase(t.alice());
        assertThat(t.game().view().phase()).isEqualTo(Phase.DISCARD);
        assertThat(roy.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 3. Even in TORPOR, unlocked Roy locks during Alice's Discard phase [LSJ 20011022]
        roy.moveTo(Region.TORPOR);
        roy.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        t.enterDiscardPhase(t.alice());
        assertThat(roy.region()).isEqualTo(Region.TORPOR);
        assertThat(roy.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }
}
