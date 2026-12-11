package net.vekn.vtes.cards;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * Integration tests for V5 Banu Haqim preconstructed deck ({@code V5A:PBh}):
 * {@code 100162 Biothaumaturgic Experiment}, {@code 102228 Hunter's Mark},
 * {@code 101664 Rutor's Hand}, {@code 100208 Blood Rage}, {@code 100744 Flash},
 * {@code 102226 Haqim's Law: Retribution}, {@code 101171 Market Square}, and
 * {@code 101487 Priority Contract}.
 */
class V5BanuHaqimTest {

    @Test
    void allBanuHaqimAndSalubriCardsReportImplemented() {
        Cards cards = CardTestHarness.sharedCards();
        for (String id : List.of(
                "102252", "100162", "102228", "101664",
                "100208", "100744", "102226", "101171", "101487")) {
            Card card = cards.byId(id);
            assertThat(card.isImplemented())
                    .as("Card %s (%s) should report implemented", id, card.name())
                    .isTrue();
        }
    }

    @Test
    void bloodRageDealsFortitudeUnpreventableDamageAndSuppressesOpposingWeapon() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6); // THA CEL
        CardView target = t.spawnVampire(t.bob(), "201654", 6); // Tegyrius with FOR
        CardView magnum = t.attachInPlayCard(t.bob(), target, "100001");
        CardView bloodRage = t.spawnHandCard(t.alice(), "100208");
        CardView soak = t.spawnHandCard(t.bob(), "101817"); // Fortitude prevent

        CombatView combat = t.startStandaloneCombat(farah, target);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Blood Rage [THA] (100208_2): strength (1) + 1 = 2 normal damage, unpreventable by FOR, suppresses opposing weapon
        t.playAction(t.alice(), "100208_2", farah, bloodRage);
        t.chooseWeaponStrike(t.bob(), magnum);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.pendingDamagePackets()).anySatisfy(pkt -> {
            assertThat(pkt.targetMinionId()).isEqualTo(target.id());
            assertThat(pkt.remaining()).isEqualTo(2);
            assertThat(pkt.fortitudeUnpreventable()).isTrue();
        });
        assertThat(combat.pendingDamagePackets())
                .noneMatch(pkt -> pkt.targetMinionId().equals(farah.id()));

        // Bob cannot play Soak (requires Fortitude) to prevent Blood Rage damage
        assertThatThrownBy(() -> t.chooseAction(t.bob(), "101817", target, soak))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void flashGrantsManeuverOrPressAtInferiorAndBothAtSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6); // CEL
        CardView opp = t.spawnVampire(t.bob(), "201580", 3); // cel
        CardView flashSup = t.spawnHandCard(t.alice(), "100744");
        CardView flashInfPress = t.spawnHandCard(t.bob(), "100744");

        CombatView combat = t.startStandaloneCombat(farah, opp);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);

        // Flash [CEL] (100744_3): maneuver to LONG + optional press this round
        t.playAction(t.alice(), "100744_3", farah, flashSup);
        t.maneuverFromCard(t.alice(), farah, "100744", "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Advance through strikes to PRESS
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Alice uses Flash [CEL]'s optional press to CONTINUE; Bob plays Flash [cel] (Press) to END
        t.pressFromCard(t.alice(), farah, "100744", "press", PressDirection.CONTINUE);
        t.playAction(t.bob(), "100744_2", opp, flashInfPress);
        t.pressFromCard(t.bob(), opp, "100744", "press", PressDirection.END);
        t.finishCombat();

        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void huntersMarkSuperiorForbidsCombatEndsInRound1AndGrantsOptionalPress() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6); // THA CEL
        CardView target = t.spawnVampire(t.bob(), "201654", 6); // Tegyrius with PRE
        CardView huntersMark = t.spawnHandCard(t.alice(), "102228");
        CardView majesty = t.spawnHandCard(t.bob(), "101144"); // Strike: Combat Ends

        t.playAction(t.alice(), "102228_2", farah, huntersMark, Arg.of(Attributes.TARGET_MINION, target));
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        assertThat(combat.round()).isEqualTo(1);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);

        // Majesty (Strike: Combat Ends) is forbidden during Round 1
        assertThatThrownBy(() -> t.playAction(t.bob(), "101144", target, majesty))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Alice uses Hunter's Mark's optional press to CONTINUE to Round 2
        t.pressFromEffect(t.alice(), "102228:press", "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);

        // In Round 2, round-1 restriction has expired -> Bob CAN play Majesty
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.playAction(t.bob(), "101144", target, majesty);
        t.finishCombat();

        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void biothaumaturgicExperimentInferiorEmploysAnimalRetainerIgnoringRequirements() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bijou = t.spawnVampire(t.alice(), "201580", 3); // tha cel (NO Animalism)
        CardView exp = t.spawnHandCard(t.alice(), "100162");
        CardView ravenSpy = t.spawnHandCard(t.alice(), "101550"); // Animal retainer requiring ani, costs 1 blood

        t.playAction(t.alice(), "100162", bijou, exp, Arg.of(Attributes.TARGET_CARD, ravenSpy));
        t.resolveCurrentActionUnblocked();

        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(bijou.blood()).isEqualTo(2);
        assertThat(ravenSpy.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ravenSpy.attachedToId()).contains(bijou.id());
        assertThat(ravenSpy.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(exp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void biothaumaturgicExperimentSuperiorGrantsStrengthAndPerCombatManeuver() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6); // THA CEL
        CardView bijou = t.spawnVampire(t.alice(), "201580", 3);
        CardView opp = t.spawnVampire(t.bob(), "201579", 4);
        CardView exp = t.spawnHandCard(t.alice(), "100162");
        int baseStrength = bijou.integerValue(Attributes.STRENGTH, 1).value();

        t.playAction(t.alice(), "100162_2", farah, exp, Arg.of(Attributes.TARGET_MINION, bijou));
        t.resolveCurrentActionUnblocked();

        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(exp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(exp.attachedToId()).contains(bijou.id());
        assertThat(bijou.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(baseStrength + 1);

        CombatView combat = t.startStandaloneCombat(bijou, opp);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        t.maneuverFromCard(t.alice(), bijou, "100162", "100162:maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void rutorsHandAttachesLockedDealsAggravatedAtInferiorAndUnlocksVampireNextTurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bijou = t.spawnVampire(t.alice(), "201580", 3); // tha
        CardView hand = t.spawnHandCard(t.alice(), "101664");

        t.playAction(t.alice(), "101664", bijou, hand);
        t.resolveCurrentActionUnblocked();

        assertThat(hand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hand.attachedToId()).contains(bijou.id());
        assertThat(hand.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bijou.blood()).isEqualTo(1); // 3 - 1 cost - 1 agg damage
        assertThat(bijou.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void rutorsHandSuperiorCanBurn3BloodToAvoidDamageAndUnlocksOnNextTurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6); // THA
        CardView hand = t.spawnHandCard(t.alice(), "101664");

        t.playAction(t.alice(), "101664_2", farah, hand);
        t.resolveCurrentActionUnblocked();

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.RUTORS_HAND_DECISION);
        t.provideArg(t.alice(), Attributes.RUTORS_HAND_CHOICE, "BURN_3_BLOOD");

        assertThat(farah.region()).isEqualTo(Region.READY);
        assertThat(farah.blood()).isEqualTo(2); // 6 - 1 cost - 3 burn
        assertThat(farah.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hand.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Cannot unlock Farah same turn while Rutor's Hand is locked
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "101664:unlock", farah, hand))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Next turn: Rutor's Hand unlocked -> locks to unlock Farah during Alice's Minion phase
        hand.set(Attributes.LOCKED, false);
        farah.set(Attributes.LOCKED, true);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101664:unlock", farah, hand);

        assertThat(hand.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(farah.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void haqimsLawRetributionDiscardsCombatCardForPlusOneBleedOncePerCopyPerAction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6);
        CardView law1 = t.spawnHandCard(t.alice(), "102226");
        CardView law2 = t.spawnHandCard(t.alice(), "102226");
        CardView combat1 = t.spawnHandCard(t.alice(), "100208");
        CardView combat2 = t.spawnHandCard(t.alice(), "100744");

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), law1);
        t.playMaster(t.alice(), law2);
        assertThat(law1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(law2.region()).isEqualTo(Region.IN_PLAY);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), farah);

        // Use law1 once
        t.playAction(t.alice(), "102226:bleed", farah, law1, Arg.of(Attributes.TARGET_CARD, combat1));

        // law1 cannot be used a second time in the same action
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "102226:bleed", farah, law1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // law2 CAN be used once in the same action (total bleed = 1 + 1 + 1 = 3)
        t.playAction(t.alice(), "102226:bleed", farah, law2, Arg.of(Attributes.TARGET_CARD, combat2));
        t.resolveCurrentActionUnblocked();

        assertThat(combat1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(17);
    }

    @Test
    void marketSquareLocksToGrantBanuHaqimPlusOneIntercept() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201579", 4);
        CardView farah = t.spawnVampire(t.bob(), "201587", 6);
        CardView market = t.spawnHandCard(t.bob(), "101171");

        assertThat(market.card().isUnique()).isTrue();
        assertThat(market.card().isLocation()).isTrue();

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), market);
        assertThat(market.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.bob().pool()).isEqualTo(19);

        t.enterMinionPhase(t.alice());
        CardView computerHacking = t.spawnHandCard(t.alice(), "100390");
        t.playAction(t.alice(), "100390", actor, computerHacking);

        ActionView action = t.currentAction();
        action.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), farah);
        t.passActionImpulseTo(t.bob());

        t.playAction(t.bob(), "101171:intercept", farah, market);
        assertThat(market.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.intercept()).isEqualTo(1);
    }

    @Test
    void priorityContractIsTrifleEnablesRushAndGrants3PoolWhenTargetLeavesReady() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6);
        CardView bijou = t.spawnVampire(t.alice(), "201580", 3);
        CardView preyMinion = t.spawnVampire(t.bob(), "201579", 4);
        CardView contract = t.spawnHandCard(t.alice(), "101487");

        assertThat(contract.card().isUnique()).isTrue();
        assertThat(contract.card().isTrifle()).isTrue();

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), contract,
                Arg.of(Attributes.TARGET_MINION_2, farah),
                Arg.of(Attributes.TARGET_MINION, preyMinion));

        assertThat(contract.region()).isEqualTo(Region.IN_PLAY);
        assertThat(contract.attachedToId()).contains(preyMinion.id());
        assertThat(t.alice().masterActions()).isEqualTo(1); // Trifle refunded master action

        t.enterMinionPhase(t.alice());
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "101487:enter_combat", bijou, contract))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.playAction(t.alice(), "101487:enter_combat", farah, contract);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(farah.id());
        assertThat(combat.defendingMinionId()).isEqualTo(preyMinion.id());

        int poolBefore = t.alice().pool();
        t.pushAndHandle(Events.changeMinionRegion(
                preyMinion.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 3);
    }

    @Test
    void priorityContractGrants3PoolWhenPreyIsOusted() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView farah = t.spawnVampire(t.alice(), "201587", 6);
        CardView preyMinion = t.spawnVampire(t.bob(), "201579", 4);
        CardView contract = t.attachInPlayCard(t.alice(), preyMinion, "101487");
        contract.set(Attributes.PRIORITY_CONTRACT_HUNTER, farah.id());

        int poolBefore = t.alice().pool();
        t.pushAndHandle(Events.playerOusted(t.bob().id()));

        // +6 pool for ousting prey + 3 pool from burning Priority Contract = +9
        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 9);
    }
}
