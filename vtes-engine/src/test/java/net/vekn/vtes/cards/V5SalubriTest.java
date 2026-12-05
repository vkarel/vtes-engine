package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * Integration tests for Batch V5Sal (completing V5 Salubri preconstructed deck):
 * 102248 Feast of the Soul's Secrets, 102263 Unleashing the Bestial Soul,
 * 102261 Sword of the Archangel, 102252 Meditative Grove.
 */
class V5SalubriTest {

    @Test
    void feastOfTheSoulsSecretsBleedsAndAddsBloodToYoungerVampire() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView salubri = t.spawnVampire(t.alice(), "201800", 7);
        salubri.set(Attributes.CLAN, "Salubri");
        salubri.set(Attributes.CAPACITY, 7);
        salubri.set(Disciplines.DOMINATE, "SUPERIOR");

        CardView younger = t.spawnUncontrolled(t.alice(), "201803", 1);
        younger.set(Attributes.CAPACITY, 5);
        CardView feast = t.spawnHandCard(t.alice(), "102248");
        int bobPoolBefore = t.bob().pool();

        t.playAction(t.alice(), "102248_2", salubri, feast, Arg.of(Attributes.TARGET_MINION, younger));
        t.passAllActionImpulse();

        assertThat(salubri.blood()).isEqualTo(6);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(younger.blood()).isEqualTo(3);
    }

    @Test
    void unleashingTheBestialSoulBlocksTargetReactionsAndIncreasesNextReactionCost() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView salubri = t.spawnVampire(t.alice(), "201800", 6);
        salubri.set(Attributes.CLAN, "Salubri");
        salubri.set(Attributes.STEALTH, "1");
        salubri.set(Disciplines.DOMINATE, "SUPERIOR");

        CardView forbidden = t.spawnVampire(t.bob(), "201803", 5);
        forbidden.set(Disciplines.AUSPEX, "INFERIOR");
        CardView reactor = t.spawnVampire(t.bob(), "201803", 5);
        reactor.set(Disciplines.AUSPEX, "INFERIOR");

        CardView unleash = t.spawnHandCard(t.alice(), "102263");
        CardView enhanced1 = t.spawnHandCard(t.bob(), "100644");
        CardView enhanced2 = t.spawnHandCard(t.bob(), "100644");

        t.declareBleed(t.alice(), salubri);
        t.playAction(t.alice(), "102263_2", salubri, unleash, Arg.of(Attributes.TARGET_MINION, forbidden));

        assertThat(TimedMinionRestrictions.hasRestriction(forbidden, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isTrue();

        // Next reaction card played costs +1 blood
        var costBefore = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.cards().byId("100644"), enhanced1, GameActionType.REACTION,
                reactor, t.bob(), "100644", 0, 0, 0, 0));
        assertThat(costBefore.bloodCost()).isEqualTo(1);

        t.passActionImpulse(t.alice()).declareBlock(t.bob(), reactor);

        // `forbidden` cannot play reaction cards
        assertThatThrownBy(() -> t.chooseAction(t.bob(), "100644", forbidden, enhanced1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.playAction(t.bob(), "100644", reactor, enhanced1);
        assertThat(reactor.blood()).isEqualTo(4);

        // Second reaction card in the same action does NOT get +1 blood cost
        var costAfter = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.cards().byId("100644"), enhanced2, GameActionType.REACTION,
                reactor, t.bob(), "100644", 0, 0, 0, 0));
        assertThat(costAfter.bloodCost()).isEqualTo(0);

        // When action ends, restriction expires
        t.game().view().clearCurrentAction();
        assertThat(TimedMinionRestrictions.hasRestriction(forbidden, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isFalse();
    }

    @Test
    void swordOfTheArchangelStrikesAggravatedCancelsGrappleAndUnlocksOnBurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView salubri = t.spawnVampire(t.alice(), "201800", 6);
        salubri.set(Attributes.CLAN, "Salubri");
        salubri.set(Attributes.STRENGTH, 1);
        CardView opp = t.spawnVampire(t.bob(), "201803", 0); // 0 blood -> 1st agg torpors, 2nd burns
        opp.set(Disciplines.POTENCE, "INFERIOR");

        CardView sword = t.spawnHandCard(t.alice(), "102261");
        CardView grapple = t.spawnHandCard(t.bob(), "100959");

        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "102261", salubri, sword).passAllActionImpulse();

        assertThat(sword.isInPlay()).isTrue();
        assertThat(salubri.attachedViews()).contains(sword);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 2);

        // Unlock salubri and enter combat via blocked bleed
        salubri.set(Attributes.LOCKED, false);
        CombatView combat = t.bleedAndBlock(t.alice(), salubri, t.bob(), opp);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // Simulate opposing Immortal Grapple (100959) opening CANCEL_WINDOW and cancel it via Sword
        t.openSyntheticCancelWindow(t.bob(), opp, grapple, "100959", t.alice());
        t.playAction(t.alice(), "102261:cancel_grapple_or_aim", salubri, sword);

        assertThat(salubri.blood()).isEqualTo(5);
        assertThat(combat.attachedEffects()).isEmpty();

        // Restore combat window, strike with Sword (strength 1 + 1 = 2 agg) -> opp burns -> salubri unlocks
        t.game().view().setWindow(combat.step().window());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseWeaponStrike(t.alice(), sword)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat()
                .passAllActionImpulse();

        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(opp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(salubri.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void meditativeGroveGrantsSalubriBloodInUnlockAndCancelsFrenzyCard() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView salubri = t.spawnVampire(t.alice(), "201663", 3); // Abaddon (Salubri, G7)
        CardView nonSalubri = t.spawnVampire(t.alice(), "201587", 3); // Farah Sarroub (Banu Haqim)
        CardView opp = t.spawnVampire(t.bob(), "201579", 5);
        CardView grove = t.spawnHandCard(t.alice(), "102252");

        assertThat(grove.card().isImplemented()).isTrue();
        assertThat(grove.card().isUnique()).isTrue();
        assertThat(grove.card().isLocation()).isTrue();
        assertThat(grove.card().isHuntingGround()).isTrue();

        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), grove);
        assertThat(grove.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(18);

        // Unlock phase: Salubri gains 1 blood; non-Salubri is rejected
        t.enterUnlockPhase(t.alice()).chooseAction(t.alice(), "102252_2", t.alice(), grove);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, nonSalubri))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, salubri).passCancelWindow();
        assertThat(salubri.blood()).isEqualTo(4);

        // Combat: Bob plays frenzy card Rage of Apedemak (102336) against Alice's Salubri
        t.enterMinionPhase(t.alice());
        CombatView combat = t.startStandaloneCombat(opp, salubri);
        CardView rage = t.spawnHandCard(t.bob(), "102336");
        assertThat(rage.card().isFrenzy()).isTrue();

        t.openSyntheticCancelWindow(t.bob(), opp, rage, "102336", t.alice());
        t.playAction(t.alice(), "102252:cancel_frenzy", t.alice(), grove);

        assertThat(grove.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.attachedEffects().stream()
                .filter(e -> "102336".equals(e.optionalCardId().orElse(null))))
                .isEmpty();
    }
}
