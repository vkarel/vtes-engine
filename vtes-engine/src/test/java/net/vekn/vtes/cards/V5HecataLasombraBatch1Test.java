package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;

/**
 * Integration tests for Batch V5HL-1 (6 library cards from V5 Hecata and V5 Lasombra):
 * 102282 Stygian Shroud, 102288 Consign to Oblivion, 102279 Pass Through Shadow,
 * 102283 Touch of Oblivion, 102270 Camarilla's Iron Fist, 102276 Expulsion.
 */
class V5HecataLasombraBatch1Test {

    @Test
    void stygianShroudInferiorReducesInterceptAndSuperiorFailsAndLocksOutBlocker() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 6);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView blocker1 = t.spawnVampire(t.bob(), "201803", 5);
        blocker1.set(Attributes.INTERCEPT, "1");
        CardView blocker2 = t.spawnVampire(t.bob(), "201803", 5);
        blocker2.set(Attributes.INTERCEPT, "1");
        CardView shroudInf = t.spawnHandCard(t.alice(), "102282");

        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker1).passActionImpulse(t.bob());

        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.intercept()).isEqualTo(1);

        // [obl] gives blocking minion -1 intercept
        t.playAction(t.alice(), "102282", actor, shroudInf);
        assertThat(action.intercept()).isEqualTo(0);

        // Test [OBL] on a fresh table
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), "201800", 6);
        actor2.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView b1 = t2.spawnVampire(t2.bob(), "201803", 5);
        CardView b2 = t2.spawnVampire(t2.bob(), "201803", 5);
        CardView shroudSup = t2.spawnHandCard(t2.alice(), "102282");

        ActionView action2 = t2.declareBleed(t2.alice(), actor2);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), b1).passActionImpulse(t2.bob());

        // [OBL] burns 1 blood, fails block attempt, and forbids b1 from attempting again
        t2.playAction(t2.alice(), "102282_2", actor2, shroudSup);

        assertThat(actor2.blood()).isEqualTo(5);
        assertThat(action2.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action2.blockingMinionId()).isEmpty();
        assertThat(action2.isBlockingForbidden(b1)).isTrue();
        assertThat(action2.isBlockingForbidden(b2)).isFalse();
    }

    @Test
    void consignToOblivionIncreasesReactionCostAndDelaysReplacement() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 6);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        actor.set(Attributes.STEALTH, "1");
        CardView reactor = t.spawnVampire(t.bob(), "201803", 5);
        reactor.set(Disciplines.AUSPEX, "INFERIOR");

        CardView consign = t.spawnHandCard(t.alice(), "102288");
        CardView enhancedSenses = t.spawnHandCard(t.bob(), "100644");
        t.spawnLibraryCard(t.bob(), "100644");

        t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "102288_2", actor, consign);
        assertThat(actor.blood()).isEqualTo(5);

        t.passActionImpulse(t.alice());

        var cost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.cards().byId("100644"), enhancedSenses, GameActionType.REACTION,
                reactor, t.bob(), "100644", 0, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(1);

        t.declareBlock(t.bob(), reactor);
        int bobHandBefore = t.bob().hand().size();
        t.playAction(t.bob(), "100644", reactor, enhancedSenses);

        assertThat(reactor.blood()).isEqualTo(4);
        assertThat(t.bob().hand()).hasSize(bobHandBefore - 1);
        assertThat(t.bob().delayedReplacementCount()).isEqualTo(1);
    }

    @Test
    void passThroughShadowEndsCombatAndSuperiorAttachesForStealth() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 6);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView ptsSup = t.spawnHandCard(t.alice(), "102279");

        t.startCombatAtStep(actor, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "102279_2", actor, ptsSup)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat();

        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(actor.blood()).isEqualTo(5);
        assertThat(ptsSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(actor.attachedViews()).contains(ptsSup);

        // On a subsequent action, Bob blocks and Alice burns Pass Through Shadow for +1 stealth
        t.enterMinionPhase(t.alice());
        ActionView bleedAction = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), opp)
                .passActionImpulse(t.bob())
                .playAction(t.alice(), "102279:burn_stealth", actor, ptsSup);

        assertThat(bleedAction.stealth()).isEqualTo(1);
        assertThat(ptsSup.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor.attachedViews()).doesNotContain(ptsSup);
    }

    @Test
    void touchOfOblivionInferiorPreventsTwoUnlocksAndSuperiorSendsToTorpor() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 8);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView oppVamp = t.spawnVampire(t.bob(), "201803", 5);
        oppVamp.set(Attributes.LOCKED, "true");
        CardView touchInf = t.spawnHandCard(t.alice(), "102283");

        // [obl]: attaches with 2 counters, prevents 2 unlocks, then burns
        t.startCombatAtStep(actor, oppVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "102283", actor, touchInf)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat();

        assertThat(touchInf.region()).isEqualTo(Region.IN_PLAY);
        assertThat(touchInf.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(oppVamp.attachedViews()).contains(touchInf);

        // 1st unlock phase for Bob: burns 1 counter -> 1 remaining, oppVamp stays locked
        t.advanceToNextUnlock(t.bob());
        assertThat(oppVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(touchInf.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(touchInf.region()).isEqualTo(Region.IN_PLAY);

        // 2nd unlock phase for Bob: burns last counter -> Touch of Oblivion burns, oppVamp stays locked
        t.advanceToNextUnlock(t.bob());
        assertThat(oppVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(touchInf.region()).isEqualTo(Region.ASH_HEAP);

        // 3rd unlock phase for Bob: oppVamp unlocks normally
        t.advanceToNextUnlock(t.bob());
        assertThat(oppVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // [OBL]: sends opposing vampire to torpor
        CardView touchSup = t.spawnHandCard(t.alice(), "102283");
        t.startCombatAtStep(actor, oppVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "102283_2", actor, touchSup)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat();

        assertThat(oppVamp.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void camarillasIronFistAllocatesFivePoolBurnAndGrantsOnePool() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView prince = t.spawnVampire(t.alice(), "201799", 7); // Camarilla Prince
        CardView ironFist = t.spawnHandCard(t.alice(), "102270");

        t.playAction(t.alice(), "102270", prince, ironFist)
                .passAllActionImpulse()
                .provideArg(t.alice(), Attributes.TARGET_PLAYER, t.alice())
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.bob().id() + "=3," + t.carol().id() + "=2")
                .resolveReferendum(t.alice(), prince, VoteSide.FOR, 2);

        assertThat(t.alice().pool()).isEqualTo(21);
        assertThat(t.bob().pool()).isEqualTo(17);
        assertThat(t.carol().pool()).isEqualTo(18);
    }

    @Test
    void expulsionSilencesChosenMinionsFromBlockingReactingAndVotingThisTurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView prince = t.spawnVampire(t.alice(), "201799", 7);
        CardView silenced = t.spawnVampire(t.bob(), "201800", 6);
        silenced.set(Disciplines.AUSPEX, "INFERIOR");
        silenced.set(Attributes.TITLE, "PRINCE");
        CardView wakeReaction = t.spawnHandCard(t.bob(), "100645");
        CardView expulsion = t.spawnHandCard(t.alice(), "102276");

        t.playAction(t.alice(), "102276", prince, expulsion)
                .passAllActionImpulse()
                .provideArg(t.alice(), Attributes.TARGET_MINIONS, silenced)
                .resolveReferendum(t.alice(), prince, VoteSide.FOR, 2);

        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_BLOCK)).isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isTrue();
        t.passCancelWindow().passAllActionImpulse();

        // Now Alice bleeds Bob; silenced cannot block, play reaction cards, or cast votes
        CardView bleeder = t.spawnVampire(t.alice(), "201800", 4);
        ActionView bleed = t.declareBleed(t.alice(), bleeder);
        t.passActionImpulse(t.alice());

        assertThat(bleed.isBlockingForbidden(silenced)).isTrue();
        assertThatThrownBy(() -> t.chooseAction(t.bob(), "100645", silenced, wakeReaction))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(t.env().gameActionDefinitions().byId(StandardGameActions.CAST_VOTES)
                .isUsable(t.game(), silenced)).isFalse();

        // Next unlock phase clears the silence
        t.advanceToNextUnlock(t.alice());
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_BLOCK)).isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isFalse();
    }

    @Test
    void timedMinionRestrictionsSupportAllDurationsAndOverlappingEffects() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceMinion = t.spawnVampire(t.alice(), "201800", 6);
        CardView bobMinion = t.spawnVampire(t.bob(), "201803", 5);

        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.END_OF_ACTION, t.alice().id(), "card_action");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.END_OF_TURN, t.alice().id(), "card_turn");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_PLAY_REACTION_CARDS, EffectDuration.END_OF_COMBAT,
                t.alice().id(), "card_combat");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS, EffectDuration.UNTIL_SOURCE_NEXT_UNLOCK,
                t.alice().id(), "card_src_unlock");
        TimedMinionRestrictions.apply(
                aliceMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.UNTIL_TARGET_NEXT_UNLOCK,
                t.bob().id(), "card_tgt_unlock");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.PERMANENT, t.alice().id(), "card_perm");

        t.game().view().set(Attributes.CURRENT_ACTION, UUID.randomUUID());
        t.game().view().clearCurrentAction();
        assertThat(TimedMinionRestrictions.entries(bobMinion))
                .noneMatch(e -> e.duration() == EffectDuration.END_OF_ACTION);
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_BLOCK)).isTrue();

        t.game().view().set(Attributes.CURRENT_COMBAT, UUID.randomUUID());
        t.game().view().clearCurrentCombat();
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isFalse();

        t.game().view().nextTurn();
        assertThat(TimedMinionRestrictions.entries(bobMinion))
                .noneMatch(e -> e.duration() == EffectDuration.END_OF_TURN);
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(aliceMinion, MinionRestriction.CANNOT_BLOCK)).isTrue();

        t.game().view().nextTurn(); // Carol
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isTrue();
        t.game().view().nextTurn(); // Alice
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(aliceMinion, MinionRestriction.CANNOT_BLOCK)).isFalse();

        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_BLOCK)).isTrue();
        TimedMinionRestrictions.removeBySourceCard(bobMinion, "card_perm");
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_BLOCK)).isFalse();
        assertThat(bobMinion.optionalString(Attributes.TIMED_RESTRICTIONS)).isEmpty();
    }
}
