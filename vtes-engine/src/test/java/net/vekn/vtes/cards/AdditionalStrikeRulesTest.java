package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression tests for additional-strike combat windows, default-limited semantics,
 * mutual exclusion between limited additional-strike sources (including strike + additional-strike
 * cards such as Dust Up [cel] and vampire abilities such as Torque), and stacking with
 * explicitly unrestricted sources (Quickness [CEL], Jacko, Hell-for-Leather [cel]).
 */
class AdditionalStrikeRulesTest {

    private static final String TORQUE = "201820";
    private static final String OPPONENT = "201800";
    private static final String DUST_UP = "100597";
    private static final String BLUR = "100227";
    private static final String QUICKNESS = "101532";
    private static final String HELL_FOR_LEATHER = "100910";
    private static final String VORACIOUS_VERMIN = "102266";
    private static final String JACKO = "200659";

    private static void assertActionNotUsable(CardTestHarness t, CardView card, String actionId, CardView subject) {
        List<String> usableIds = t.usableActions(card, subject).stream()
                .map(def -> def.id())
                .toList();
        assertThat(usableIds).doesNotContain(actionId);
    }

    private static void assertActionUsable(CardTestHarness t, CardView card, String actionId, CardView subject) {
        List<String> usableIds = t.usableActions(card, subject).stream()
                .map(def -> def.id())
                .toList();
        assertThat(usableIds).contains(actionId);
    }

    @Test
    void dustUpCelIsNotUsableAfterTorqueAbilityWhileDustUpPotRemainsUsable() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), TORQUE, 7);
        CardView opp = t.spawnVampire(t.bob(), OPPONENT, 6);
        CardView dustUp = t.spawnHandCard(t.alice(), DUST_UP);

        CombatView combat = t.startCombatAtStep(torque, opp, CombatStep.CHOOSE_STRIKES, t.alice());

        // Pass 0: normal strikes resolve -> DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Torque uses his own limited additional-strike ability
        t.passCombatImpulseTo(t.alice());
        t.playAction(t.alice(), "201820:additional_strike", torque, torque);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(1);
        assertThat(combat.limitedAdditionalStrikeUsed(torque.id())).isTrue();

        // Advance to pass 1 CHOOSE_STRIKES (consumes the 1 strike from Torque's ability -> 0 remaining)
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);
        assertThat(combat.additionalStrikes(torque.id())).isZero();

        // Dust Up [cel] (100597_2) MUST NOT be usable once a limited additional strike was already gained
        // (ANK 20220204: the additional strike is not optional); only Dust Up [pot] (100597_3) is usable.
        assertActionNotUsable(t, dustUp, "100597_2", torque);
        assertActionUsable(t, dustUp, "100597_3", torque);
        assertThatThrownBy(() -> t.playAction(t.alice(), "100597_2", torque, dustUp))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void dustUpCelPreventsTorqueFromUsingHisOwnAdditionalStrikeAbilityAndBlocksSecondDustUpCel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), TORQUE, 7);
        CardView opp = t.spawnVampire(t.bob(), OPPONENT, 6);
        CardView dustUp1 = t.spawnHandCard(t.alice(), DUST_UP);
        CardView dustUp2 = t.spawnHandCard(t.alice(), DUST_UP);

        CombatView combat = t.startCombatAtStep(torque, opp, CombatStep.CHOOSE_STRIKES, t.alice());

        // Pass 0: Torque plays Dust Up [cel] (Strike: dodge + 1 limited additional strike)
        assertActionUsable(t, dustUp1, "100597_2", torque);
        t.playAction(t.alice(), "100597_2", torque, dustUp1);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(1);
        assertThat(combat.limitedAdditionalStrikeUsed(torque.id())).isTrue();

        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // In GAIN_ADDITIONAL_STRIKE, Torque's own ability MUST NOT be usable
        t.passCombatImpulseTo(t.alice());
        assertActionNotUsable(t, torque, "201820:additional_strike", torque);
        assertThatThrownBy(() -> t.playAction(t.alice(), "201820:additional_strike", torque, torque))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Advance to pass 1 CHOOSE_STRIKES (Torque choosing his additional strike):
        // On the second Dust Up, only [pot] (100597_3) is usable; [cel] (100597_2) is NOT usable.
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);
        assertActionNotUsable(t, dustUp2, "100597_2", torque);
        assertActionUsable(t, dustUp2, "100597_3", torque);
    }

    @Test
    void pureAdditionalStrikeCardsAreOnlyUsableInGainAdditionalStrikeWindow() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), TORQUE, 7);
        torque.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        torque.set(Attributes.SECT, Sect.ANARCH.name());
        CardView opp = t.spawnVampire(t.bob(), OPPONENT, 6);

        CardView blur = t.spawnHandCard(t.alice(), BLUR);
        CardView quickness = t.spawnHandCard(t.alice(), QUICKNESS);
        CardView hfl = t.spawnHandCard(t.alice(), HELL_FOR_LEATHER);

        CombatView combat = t.startCombatAtStep(torque, opp, CombatStep.BEFORE_RANGE, t.alice());

        List<CombatStep> forbiddenSteps = List.of(
                CombatStep.BEFORE_RANGE,
                CombatStep.DETERMINE_RANGE,
                CombatStep.BEFORE_STRIKES,
                CombatStep.CHOOSE_STRIKES);
        List<GameWindow> forbiddenWindows = List.of(
                GameWindow.COMBAT_BEFORE_RANGE,
                GameWindow.COMBAT_DETERMINE_RANGE,
                GameWindow.COMBAT_BEFORE_STRIKES,
                GameWindow.COMBAT_CHOOSE_STRIKES);

        for (int i = 0; i < forbiddenSteps.size(); i++) {
            combat.setStep(forbiddenSteps.get(i));
            combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
            t.game().view().setWindow(forbiddenWindows.get(i));

            assertActionNotUsable(t, blur, "100227", torque);
            assertActionNotUsable(t, blur, "100227_2", torque);
            assertActionNotUsable(t, quickness, "101532", torque);
            assertActionNotUsable(t, quickness, "101532_2", torque);
            assertActionNotUsable(t, hfl, "100910_2", torque);
            assertActionNotUsable(t, torque, "201820:additional_strike", torque);
        }

        // All of them become usable in GAIN_ADDITIONAL_STRIKE
        combat.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);

        assertActionUsable(t, blur, "100227", torque);
        assertActionUsable(t, blur, "100227_2", torque);
        assertActionUsable(t, quickness, "101532", torque);
        assertActionUsable(t, quickness, "101532_2", torque);
        assertActionUsable(t, hfl, "100910_2", torque);
        assertActionUsable(t, torque, "201820:additional_strike", torque);
    }

    @Test
    void blurIsLimitedAndBlocksOtherLimitedSourcesIncludingDustUpCel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), TORQUE, 7);
        CardView opp = t.spawnVampire(t.bob(), OPPONENT, 6);
        CardView blur1 = t.spawnHandCard(t.alice(), BLUR);
        CardView blur2 = t.spawnHandCard(t.alice(), BLUR);
        CardView quickness = t.spawnHandCard(t.alice(), QUICKNESS);
        CardView dustUp = t.spawnHandCard(t.alice(), DUST_UP);

        CombatView combat = t.startCombatAtStep(torque, opp, CombatStep.GAIN_ADDITIONAL_STRIKE, t.alice());

        // Play Blur [CEL] -> 2 limited additional strikes
        t.playAction(t.alice(), "100227_2", torque, blur1);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(2);
        assertThat(combat.limitedAdditionalStrikeUsed(torque.id())).isTrue();

        t.passCombatImpulseTo(t.alice());
        // Cannot play another Blur, Quickness [cel], or Torque's ability
        assertActionNotUsable(t, blur2, "100227", torque);
        assertActionNotUsable(t, blur2, "100227_2", torque);
        assertActionNotUsable(t, quickness, "101532", torque);
        assertActionNotUsable(t, torque, "201820:additional_strike", torque);

        // [LSJ 20001206]: Cannot gain further additional strikes while Blur's 2 strikes are still pending
        assertActionNotUsable(t, quickness, "101532_2", torque);

        // Advancing to pass 1 CHOOSE_STRIKES (1 of Blur's 2 strikes consumed -> 1 remaining):
        // Dust Up [cel] MUST NOT be usable after Blur already used the limited additional-strike slot,
        // while Dust Up [pot] remains usable.
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(1);
        assertActionNotUsable(t, dustUp, "100597_2", torque);
        assertActionUsable(t, dustUp, "100597_3", torque);

        // Resolve both Blur additional strikes -> back in GAIN_ADDITIONAL_STRIKE with 0 pending ->
        // unrestricted Quickness [CEL] IS NOW USABLE (while limited cards remain blocked)!
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .passCombatStep() // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE (1 remaining)
                .passCombatStep() // -> CHOOSE_STRIKES pass 2 (0 remaining)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE (0 remaining)
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(combat.additionalStrikes(torque.id())).isZero();
        assertActionNotUsable(t, blur2, "100227", torque);
        assertActionUsable(t, quickness, "101532_2", torque);
    }

    @Test
    void unrestrictedAdditionalStrikesStackWithLimitedInEitherOrder() {
        // Order A: Quickness [CEL] (unrestricted) FIRST -> resolve strike -> Blur [cel] (limited)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView v1 = t1.spawnVampire(t1.alice(), TORQUE, 7);
        CardView o1 = t1.spawnVampire(t1.bob(), OPPONENT, 6);
        CardView q1 = t1.spawnHandCard(t1.alice(), QUICKNESS);
        CardView b1 = t1.spawnHandCard(t1.alice(), BLUR);

        CombatView c1 = t1.startCombatAtStep(v1, o1, CombatStep.GAIN_ADDITIONAL_STRIKE, t1.alice());
        t1.playAction(t1.alice(), "101532_2", v1, q1);
        assertThat(c1.additionalStrikes(v1.id())).isEqualTo(1);
        assertThat(c1.limitedAdditionalStrikeUsed(v1.id())).isFalse();
        assertThat(c1.canGainLimitedAdditionalStrike(v1.id())).isTrue();

        // [LSJ 20001206]: Must resolve Quickness's additional strike before playing Blur
        t1.passCombatImpulseTo(t1.alice());
        assertActionNotUsable(t1, b1, "100227", v1);
        t1.passCombatStep() // -> CHOOSE_STRIKES pass 1
                .chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE)
                .passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE (0 remaining)
        assertThat(c1.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t1.playAction(t1.alice(), "100227", v1, b1);
        assertThat(c1.additionalStrikes(v1.id())).isEqualTo(1);
        assertThat(c1.limitedAdditionalStrikeUsed(v1.id())).isTrue();

        // Order B: Blur [cel] (limited) FIRST -> resolve -> Jacko (unrestricted) -> resolve -> Hell-for-Leather [cel]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView jacko = t2.spawnVampire(t2.alice(), JACKO, 8);
        jacko.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        jacko.set(Attributes.SECT, Sect.ANARCH.name());
        CardView o2 = t2.spawnVampire(t2.bob(), OPPONENT, 6);
        CardView b2 = t2.spawnHandCard(t2.alice(), BLUR);
        CardView hfl = t2.spawnHandCard(t2.alice(), HELL_FOR_LEATHER);

        CombatView c2 = t2.startCombatAtStep(jacko, o2, CombatStep.GAIN_ADDITIONAL_STRIKE, t2.alice());
        t2.playAction(t2.alice(), "100227", jacko, b2);
        assertThat(c2.additionalStrikes(jacko.id())).isEqualTo(1);
        assertThat(c2.limitedAdditionalStrikeUsed(jacko.id())).isTrue();

        // Resolve Blur's strike first, then gain Jacko's unrestricted strike
        t2.passCombatStep() // -> CHOOSE_STRIKES pass 1
                .chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE)
                .passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE (0 remaining)
        t2.playAction(t2.alice(), "200659:round1_additional_strike", jacko, jacko);
        assertThat(c2.additionalStrikes(jacko.id())).isEqualTo(1);

        // Resolve Jacko's strike first, then gain Hell-for-Leather [cel]'s unrestricted strike
        t2.passCombatStep() // -> CHOOSE_STRIKES pass 2
                .chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE)
                .passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE (0 remaining)
        t2.playAction(t2.alice(), "100910_2", jacko, hfl);
        assertThat(c2.additionalStrikes(jacko.id())).isEqualTo(1);
    }

    @Test
    void voraciousVerminSuperiorIsLimitedAndMutuallyExclusiveWithTorqueAbility() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), TORQUE, 7);
        torque.set(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR);
        CardView opp = t.spawnVampire(t.bob(), OPPONENT, 6);
        CardView vermin = t.spawnHandCard(t.alice(), VORACIOUS_VERMIN);

        CombatView combat = t.startCombatAtStep(torque, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "102266_2", torque, vermin);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(1);
        assertThat(combat.limitedAdditionalStrikeUsed(torque.id())).isTrue();

        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice());
        assertActionNotUsable(t, torque, "201820:additional_strike", torque);

        // Reverse order: after Torque uses his ability, Voracious Vermin [ANI] (limited additional strike)
        // is NOT usable, while plain [ani] Strike: dodge remains usable.
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView torque2 = t2.spawnVampire(t2.alice(), TORQUE, 7);
        torque2.set(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR);
        CardView opp2 = t2.spawnVampire(t2.bob(), OPPONENT, 6);
        CardView vermin2 = t2.spawnHandCard(t2.alice(), VORACIOUS_VERMIN);

        CombatView c2 = t2.startCombatAtStep(torque2, opp2, CombatStep.GAIN_ADDITIONAL_STRIKE, t2.alice());
        t2.playAction(t2.alice(), "201820:additional_strike", torque2, torque2);
        t2.passCombatStep();
        assertThat(c2.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(c2.additionalStrikes(torque2.id())).isZero();
        assertActionNotUsable(t2, vermin2, "102266_2", torque2);
        assertActionUsable(t2, vermin2, "102266", torque2);
    }
}
