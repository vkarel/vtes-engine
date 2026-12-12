package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Imbued play-time Conviction cost deduction in {@link CardCostCalculator}
 * and the three standard Conviction cards:
 * <ul>
 *   <li>{@code 101557} — React with Conviction</li>
 *   <li>{@code 101705} — Second Sight</li>
 *   <li>{@code 101886} — Strike with Conviction</li>
 * </ul>
 */
class ImbuedConvictionAndCostTest {

    // Jennie "Cassie247" Orne (Imbued, inn jud viz — capacity/life 5)
    private static final String IMBUED_ID = "200689";
    // Jeremy MacNeil (Vampire, cel chi AUS POT PRE — capacity 8)
    private static final String VAMPIRE_ID = "200694";

    @Test
    void shouldMarkAllThreeConvictionCardsImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.cards().byId("101557").isImplemented()).isTrue();
        assertThat(t.cards().byId("101705").isImplemented()).isTrue();
        assertThat(t.cards().byId("101886").isImplemented()).isTrue();
    }

    @Test
    void shouldCountAndDeductConvictionFromCountersAndAttachedConvictionCards() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_ID, 5);
        imbued.set(Attributes.LIFE, 5);
        imbued.set(Attributes.CONVICTION, 1);

        CardView convCard = t.spawnHandCard(t.alice(), "101705");
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.playAction(t.alice(), "101705", imbued, convCard);

        assertThat(convCard.region()).isEqualTo(Region.IN_PLAY);
        assertThat(convCard.attachedToId()).contains(imbued.id());
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(2);
        assertThat(CardRequirements.canPayConviction(2).test(t.game(), imbued)).isTrue();
        assertThat(CardRequirements.canPayConviction(3).test(t.game(), imbued)).isFalse();

        // Paying 2 conviction spends the 1 explicit counter first, then burns the attached Conviction card
        StandardGameActions.payConviction(imbued, 2);
        assertThat(StandardGameActions.convictionCount(imbued)).isZero();
        assertThat(imbued.optionalInteger(Attributes.CONVICTION, 0)).isZero();
        assertThat(convCard.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldEvaluateConvictionCostInCardCostCalculator() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_ID, 5);
        imbued.set(Attributes.LIFE, 5);
        imbued.set(Attributes.CONVICTION, 1);

        Card costCard = t.cards().byId("100963"); // Imprison: 2 conviction
        CostModifier.CostContext insufficient = new CostModifier.CostContext(
                t.game(), costCard, null, GameActionType.COMBAT,
                imbued, t.alice(), null, 0, 0, 0, 0, 2, 0);
        assertThat(CardCostCalculator.effectiveCost(insufficient).convictionCost()).isEqualTo(2);
        assertThat(CardCostCalculator.canPayEffectiveCost(insufficient)).isFalse();

        StandardGameActions.addConviction(imbued, 1);
        assertThat(CardCostCalculator.canPayEffectiveCost(insufficient)).isTrue();
    }

    @Test
    void shouldBurnSecondSightForInterceptAndMonsterInterceptReduction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.bob(), IMBUED_ID, 5);
        imbued.set(Attributes.LIFE, 5);
        CardView vamp = t.spawnVampire(t.alice(), VAMPIRE_ID, 6);
        CardView carolVamp = t.spawnVampire(t.carol(), VAMPIRE_ID, 5);

        t.enterPhase(t.bob(), Phase.INFLUENCE);
        CardView ss1 = t.spawnHandCard(t.bob(), "101705");
        CardView ss2 = t.spawnHandCard(t.bob(), "101705");
        t.playAction(t.bob(), "101705", imbued, ss1);
        t.playAction(t.bob(), "101705", imbued, ss2);

        // 1. Burn Second Sight while Alice's vampire bleeds Bob at +1 stealth -> +1 intercept (max 1 per action)
        vamp.set(Attributes.STEALTH, 1);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), vamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), imbued);
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "101705:intercept", imbued, ss1);

        ActionView bleedAction = t.currentAction();
        assertThat(ss1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleedAction.intercept()).isGreaterThanOrEqualTo(1);
        assertThat(t.usableActions(ss2, imbued)).extracting(d -> d.id()).doesNotContain("101705:intercept");

        bleedAction.set(Attributes.STEALTH, 2);
        t.ceaseBlock(t.bob());
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.resolveCurrentActionUnblocked();

        // 2. Burn Second Sight when Bob's Imbued declares bleed -> monster blocker gets -1 intercept
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), imbued);
        t.playAction(t.bob(), "101705:stealth", imbued, ss2);
        assertThat(ss2.region()).isEqualTo(Region.ASH_HEAP);

        t.passActionImpulse(t.bob());
        carolVamp.set(Attributes.INTERCEPT, 1);
        t.declareBlock(t.carol(), carolVamp);
        ActionView imbBleed = t.currentAction();
        assertThat(imbBleed.intercept()).isZero();
    }

    @Test
    void shouldBurnStrikeWithConvictionForBleedAndCombatBonus() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_ID, 5);
        imbued.set(Attributes.LIFE, 5);
        CardView oppVamp = t.spawnVampire(t.bob(), VAMPIRE_ID, 6);

        t.enterPhase(t.alice(), Phase.INFLUENCE);
        CardView swc1 = t.spawnHandCard(t.alice(), "101886");
        CardView swc2 = t.spawnHandCard(t.alice(), "101886");
        t.playAction(t.alice(), "101886", imbued, swc1);
        t.playAction(t.alice(), "101886", imbued, swc2);

        // 1. Bleed at +1 (2 total bleed), burning Strike with Conviction upon unblocked resolution
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "101886:bleed", imbued, swc1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(swc1.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Combat: burn Strike with Conviction for hand strike at +1 damage
        imbued.set(Attributes.LOCKED, false);
        t.startStandaloneCombat(imbued, oppVamp);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        t.playAction(t.alice(), "101886:combat", imbued, swc2);
        assertThat(swc2.region()).isEqualTo(Region.ASH_HEAP);

        int oppBloodBefore = oppVamp.optionalInteger(Attributes.BLOOD, 0);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrikeDefinition(t.alice(), StrikeKind.HAND_STRIKE, "101886:combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(oppVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(oppBloodBefore - 2);
    }

    @Test
    void shouldBurnReactWithConvictionToCancelOpposingChimerstryCombatCard() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.bob(), IMBUED_ID, 5);
        imbued.set(Attributes.LIFE, 5);
        CardView vamp = t.spawnVampire(t.alice(), VAMPIRE_ID, 6);

        t.enterPhase(t.bob(), Phase.INFLUENCE);
        CardView rwc = t.spawnHandCard(t.bob(), "101557");
        t.playAction(t.bob(), "101557", imbued, rwc);

        // Combat: Alice's vampire plays Majesty [pre] strike; Bob burns React with Conviction in CANCEL_WINDOW
        t.enterMinionPhase(t.alice());
        t.startStandaloneCombat(vamp, imbued);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        CardView majesty = t.spawnHandCard(t.alice(), "101144");
        t.chooseAction(t.alice(), "101144", vamp, majesty);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t.playAction(t.bob(), "101557:cancel", imbued, rwc);
        assertThat(rwc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentCombat().attachedEffects()).isEmpty();
    }
}
