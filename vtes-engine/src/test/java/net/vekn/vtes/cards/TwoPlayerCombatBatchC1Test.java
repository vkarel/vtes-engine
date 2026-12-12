package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;

/**
 * End-to-end integration tests for Combat Batch C1 cards in
 * {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerCombatBatchC1Test {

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
            Map<String, DisciplineLevel> disciplines) {
        return addVampire(t, controller, capacity, blood, null, disciplines);
    }

    private static CardView addVampire(
            CardTestHarness t, PlayerView controller, int capacity, int blood,
            String clan, Map<String, DisciplineLevel> disciplines) {
        CardView vamp = t.spawnVampire(controller, "200001", blood);
        vamp.set(Attributes.CAPACITY, capacity);
        if (clan != null) {
            vamp.set(Attributes.CLAN, clan);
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
    void bodyFlareDealsTwoAggravatedCloseOrRangedAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 6, Map.of(Disciplines.PROTEAN, DisciplineLevel.INFERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 6, Map.of(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR));

        CardView aliceFlare = t.spawnHandCard(t.alice(), "100230");
        CardView bobFlare = t.spawnHandCard(t.bob(), "100230");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // At LONG range: [pro] Body Flare (CLOSE only) cannot be played
        assertThatThrownBy(() -> t.playAction(t.alice(), "100230", aliceActor, aliceFlare))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(aliceActor.blood()).isEqualTo(6);

        // Alice declares NONE, Bob plays [PRO] Body Flare (2R agg, costs 2 blood)
        t.chooseStrike(t.alice(), StrikeKind.NONE)
                .playAction(t.bob(), "100230_2", bobDefender, bobFlare);
        assertThat(bobDefender.blood()).isEqualTo(4);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        t.passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
        assertThat(aliceActor.blood()).isEqualTo(5);
        t.finishCombat();
        assertThat(aliceActor.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void glancingBlowPreventsOneOpposingMinionDamageAndDelaysReplacementUntilUnlock() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 6, 5, Map.of(Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 6, 5, Map.of());
        CardView glancingBlow = t.spawnHandCard(t.bob(), "100834");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "100834", bobDefender, glancingBlow);

        // Do not replace until next unlock phase (hand size 7 minus 1 delayed replacement = 6)
        assertThat(t.bob().hand()).hasSize(6);
        assertThat(t.bob().optionalString(Attributes.DELAYED_REPLACEMENTS)).isPresent()
                .get().asString().contains(Phase.UNLOCK.name());

        CombatEffectView effect = t.findCombatEffect("100834");
        int packetId = t.damagePacketFor(bobDefender).packetId();
        t.preventDamage(t.bob(), packetId, effect.id(), "prevent", 1)
                .passCombatStep();
        assertThat(bobDefender.blood()).isEqualTo(5);
    }

    @Test
    void pursuitGrantsManeuverAtInferiorAndLimitedAdditionalStrikeAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of(Disciplines.CELERITY, DisciplineLevel.INFERIOR));

        CardView alicePursuit1 = t.spawnHandCard(t.alice(), "101523");
        CardView alicePursuit2 = t.spawnHandCard(t.alice(), "101523");
        CardView bobPursuit = t.spawnHandCard(t.bob(), "101523");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        // [CEL] Pursuit is NOT usable before GAIN_ADDITIONAL_STRIKE
        assertThatThrownBy(() -> t.playAction(t.alice(), "101523_2", aliceActor, alicePursuit1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.advanceCombatTo(CombatStep.DETERMINE_RANGE)
                .passCombatImpulseTo(t.bob())
                .playAction(t.bob(), "101523", bobDefender, bobPursuit);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Advance to GAIN_ADDITIONAL_STRIKE -> Alice plays [CEL] Pursuit -> 1 limited additional strike
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.NONE)
                .chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "101523_2", aliceActor, alicePursuit1);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        assertThat(combat.canGainLimitedAdditionalStrike(aliceActor.id())).isFalse();

        // A second limited additional strike in the same round is rejected
        t.passCombatImpulseTo(t.alice());
        assertThatThrownBy(() -> t.playAction(t.alice(), "101523_2", aliceActor, alicePursuit2))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void regoMotumPreventsTwoOrFourAndIsLimitedToOncePerRound() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 6, Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));

        CardView tornSignpost = t.spawnHandCard(t.alice(), "101993");
        CardView rego1 = t.spawnHandCard(t.bob(), "101588");
        CardView rego2 = t.spawnHandCard(t.bob(), "101588");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES)
                .playAction(t.alice(), "101993_2", aliceActor, tornSignpost) // 3 strength
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "101588_2", bobDefender, rego1); // [THA] prevents up to 4
        assertThat(bobDefender.blood()).isEqualTo(5);

        // Second Rego Motum in the same round is illegal
        t.passCombatImpulseTo(t.bob());
        assertThatThrownBy(() -> t.playAction(t.bob(), "101588", bobDefender, rego2))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.preventDamage(t.bob(), t.damagePacketFor(bobDefender).packetId(),
                t.findCombatEffect("101588_2").id(), "prevent", 3)
                .passCombatStep();
        assertThat(bobDefender.blood()).isEqualTo(5);
    }

    @Test
    void sideStrikeDodgesAtInferiorAndGrantsLimitedAdditionalStrikeAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of(Disciplines.CELERITY, DisciplineLevel.INFERIOR));

        CardView aliceSideStrike = t.spawnHandCard(t.alice(), "101778");
        CardView bobSideStrike = t.spawnHandCard(t.bob(), "101778");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .playAction(t.bob(), "101778", bobDefender, bobSideStrike);

        assertThat(bobDefender.blood()).isEqualTo(5);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Alice plays [CEL] Side Strike in GAIN_ADDITIONAL_STRIKE -> 1 limited additional strike
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "101778_2", aliceActor, aliceSideStrike);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);

        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);
    }

    @Test
    void slamDealsHandStrikePlusTwoAndOptionalCloseManeuverAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of());
        CardView aliceSlam = t.spawnHandCard(t.alice(), "101798");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);

        // Alice plays [POT] Slam (1 blood) in DETERMINE_RANGE -> immediately maneuvers LONG -> CLOSE and commits strike
        t.playAction(t.alice(), "101798_2", aliceActor, aliceSlam);
        assertThat(aliceActor.blood()).isEqualTo(4);
        CombatEffectView slamEffect = t.findCombatEffect("101798_2");
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseCardStrike(t.alice(), StrikeKind.HAND_STRIKE, slamEffect, "101798:sup")
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep(); // 1 strength + 2 = 3 normal damage
        assertThat(bobDefender.blood()).isEqualTo(2);
    }

    @Test
    void slamAndManeuverCardsAreNotUsableInBeforeRangeOrInapplicableRange() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(
                Disciplines.POTENCE, DisciplineLevel.SUPERIOR,
                Disciplines.CELERITY, DisciplineLevel.INFERIOR,
                Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of());
        CardView aliceSlam = t.spawnHandCard(t.alice(), "101798");
        CardView alicePursuit = t.spawnHandCard(t.alice(), "101523");
        CardView aliceSwallowed = t.spawnHandCard(t.alice(), "101913");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // Neither Slam nor pure maneuver cards are usable in BEFORE_RANGE
        assertThat(usableIds(t, aliceSlam, aliceActor)).isEmpty();
        assertThat(usableIds(t, alicePursuit, aliceActor)).isEmpty();
        assertThat(usableIds(t, aliceSwallowed, aliceActor)).isEmpty();

        // In DETERMINE_RANGE at CLOSE range, close-only Slam [POT] is not usable, while EITHER maneuvers are
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(usableIds(t, aliceSlam, aliceActor)).isEmpty();
        assertThat(usableIds(t, alicePursuit, aliceActor)).contains("101523");
        assertThat(usableIds(t, aliceSwallowed, aliceActor)).contains("101913_2");

        // At LONG range in DETERMINE_RANGE, Slam [POT] becomes usable (but [pot] strike-only does not)
        combat.setRange(CombatRange.LONG);
        assertThat(usableIds(t, aliceSlam, aliceActor)).containsExactly("101798_2");

        // In BEFORE_STRIKES, neither Slam nor maneuver cards are usable
        combat.setRange(CombatRange.CLOSE);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        assertThat(usableIds(t, aliceSlam, aliceActor)).isEmpty();
        assertThat(usableIds(t, alicePursuit, aliceActor)).isEmpty();
        assertThat(usableIds(t, aliceSwallowed, aliceActor)).isEmpty();

        // In CHOOSE_STRIKES at CLOSE range, both Slam [pot] and [POT] are usable; pure maneuvers are not
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(usableIds(t, aliceSlam, aliceActor))
                .containsExactlyInAnyOrder("101798", "101798_2");
        assertThat(usableIds(t, alicePursuit, aliceActor)).isEmpty();
        assertThat(usableIds(t, aliceSwallowed, aliceActor)).isEmpty();
    }

    private static List<String> usableIds(CardTestHarness t, CardView provider, CardView subject) {
        return t.usableActions(provider, subject).stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void hungerOfMardukOnlyUsableBeforeRangeAndStealsBloodAtRanged() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 4, "Banu Haqim",
                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of());

        CardView hunger1 = t.spawnHandCard(t.alice(), "102227");
        CardView hunger2 = t.spawnHandCard(t.alice(), "102227");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        // Usable in BEFORE_RANGE
        t.playAction(t.alice(), "102227_2", aliceActor, hunger1);
        CombatEffectView hungerEffect = t.findCombatEffect("102227:sup");

        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES).passCombatImpulseTo(t.alice());

        // Not usable after BEFORE_RANGE
        assertThatThrownBy(() -> t.playAction(t.alice(), "102227", aliceActor, hunger2))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseCardStrike(t.alice(), StrikeKind.SPECIAL, hungerEffect, "102227:sup")
                .chooseStrike(t.bob(), StrikeKind.NONE);

        // Steals 2 blood at LONG range
        assertThat(bobDefender.blood()).isEqualTo(3);
        assertThat(aliceActor.blood()).isEqualTo(6);
    }

    @Test
    void armsOfAhrimanGrantsLimitedAdditionalStrikeOrDodgeWithLimitedAdditionalStrike() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(Disciplines.OBLIVION, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of(Disciplines.OBLIVION, DisciplineLevel.INFERIOR));

        CardView aliceArms = t.spawnHandCard(t.alice(), "102275");
        CardView bobArms = t.spawnHandCard(t.bob(), "102275");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        // Alice plays [OBL] Arms of Ahriman in CHOOSE_STRIKES -> Dodge + 1 limited additional strike
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .passCombatImpulseTo(t.alice())
                .playAction(t.alice(), "102275_2", aliceActor, aliceArms);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        assertThat(combat.actingDeclaredStrike()).isPresent();

        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(aliceActor.blood()).isEqualTo(5);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Bob plays [obl] Arms of Ahriman in GAIN_ADDITIONAL_STRIKE -> 1 limited additional strike
        t.passCombatImpulseTo(t.bob()).playAction(t.bob(), "102275", bobDefender, bobArms);
        assertThat(combat.additionalStrikes(bobDefender.id())).isEqualTo(1);

        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);
    }

    @Test
    void shadowShiftGrantsLimitedAdditionalStrikeAtInferiorAndManeuverAtSuperior() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(Disciplines.OBLIVION, DisciplineLevel.INFERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of(Disciplines.OBLIVION, DisciplineLevel.SUPERIOR));

        CardView aliceShift = t.spawnHandCard(t.alice(), "102305");
        CardView bobShift = t.spawnHandCard(t.bob(), "102305");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);

        t.advanceCombatTo(CombatStep.DETERMINE_RANGE)
                .passCombatImpulseTo(t.bob())
                .playAction(t.bob(), "102305_2", bobDefender, bobShift);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Advance to GAIN_ADDITIONAL_STRIKE -> Alice plays [obl] Shadow Shift -> 1 limited additional strike
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.NONE)
                .chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "102305", aliceActor, aliceShift);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        assertThat(combat.canGainLimitedAdditionalStrike(aliceActor.id())).isFalse();
    }

    @Test
    void maneuverAndPressCardsApplyImmediatelyWhileStoredGrantsWaitAndOpponentPassEndsStep() {
        CardTestHarness t = createFixture();
        CardView aliceActor = addVampire(t, t.alice(), 7, 6, Map.of(
                Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
        CardView bobDefender = addVampire(t, t.bob(), 7, 6, Map.of(
                Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
        CardView aliceFlashSup = t.spawnHandCard(t.alice(), "100744");
        CardView alicePursuit2 = t.spawnHandCard(t.alice(), "101523");
        CardView bobPursuit = t.spawnHandCard(t.bob(), "101523");
        CardView bobFlashPress = t.spawnHandCard(t.bob(), "100744");

        CombatView combat = startRushCombat(t, aliceActor, bobDefender);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);

        // 1. Playing Flash [CEL] in DETERMINE_RANGE immediately maneuvers CLOSE -> LONG and passes impulse to Bob,
        // while keeping its optional press stored for the PRESS step.
        t.playAction(t.alice(), "100744_3", aliceActor, aliceFlashSup);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(combat.impulsePlayerId()).contains(t.bob().id());
        assertThat(combat.lastManeuverMinionId()).contains(aliceActor.id());

        // 2. Bob counter-maneuvers LONG -> CLOSE immediately by playing Pursuit [cel]; impulse returns to Alice.
        t.playAction(t.bob(), "101523", bobDefender, bobPursuit);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(combat.impulsePlayerId()).contains(t.alice().id());
        assertThat(combat.lastManeuverMinionId()).contains(bobDefender.id());

        // 3. Alice can now maneuver again (since Bob maneuvered) with Pursuit [cel] -> immediately LONG;
        // Bob declines by passing once -> DETERMINE_RANGE ends immediately (no further maneuvers allowed).
        t.playAction(t.alice(), "101523", aliceActor, alicePursuit2);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        t.passCombatImpulse(t.bob());
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);

        // Advance to PRESS step
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.NONE)
                .chooseStrike(t.bob(), StrikeKind.NONE)
                .advanceCombatTo(CombatStep.PRESS);

        // 4. Flash [CEL]'s stored press (gained outside PRESS) waits for explicit DeclarePress
        assertThat(combat.pressContinues()).isFalse();
        assertThat(combat.availablePressGrants(aliceActor.id())).hasSize(1);
        t.pressFromCard(t.alice(), aliceActor, "100744", "press", PressDirection.CONTINUE);
        assertThat(combat.pressContinues()).isTrue();
        assertThat(combat.impulsePlayerId()).contains(t.bob().id());

        // 5. Bob plays Flash [cel] (Press) in PRESS -> immediately presses to END and passes impulse to Alice;
        // Alice passes once -> PRESS ends immediately into END_OF_ROUND with combat ending.
        t.playAction(t.bob(), "100744_2", bobDefender, bobFlashPress);
        assertThat(combat.pressContinues()).isFalse();
        assertThat(combat.impulsePlayerId()).contains(t.alice().id());
        t.passCombatImpulse(t.alice());
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
    }
}
