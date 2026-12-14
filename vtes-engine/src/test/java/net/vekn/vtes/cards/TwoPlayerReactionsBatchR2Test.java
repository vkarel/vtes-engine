package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;

/**
 * End-to-end tests for Batch R2 (8 cards) of the 2-Player Reaction cards.
 */
class TwoPlayerReactionsBatchR2Test {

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
    void malkavianRiderClauseMakesNextCalledReferendumAutoPass() {
        Setup s = createSetup("201733", "201634"); // Bob is Abraham (Malkavian)
        CardTestHarness t = s.t();
        CardView krc1 = t.spawnHandCard(t.alice(), "101056");
        CardView krc2 = t.spawnHandCard(t.bob(), "101056");
        CardView mrc = t.spawnHandCard(t.bob(), "101156");

        // Alice calls Kine Resources Contested
        t.playFirstUsableAction(t.alice(), s.aliceVamp(), krc1)
                .advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");

        ReferendumView ref1 = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref1.state()).isEqualTo(ReferendumState.POLLING);

        // Alice passes impulse to Bob before any votes are cast -> Bob plays Malkavian Rider Clause
        t.passReferendumImpulse(t.alice());
        List<GameActionDefinition> mrcDefs = t.usableActions(mrc, s.bobVamp());
        assertThat(mrcDefs).hasSize(1);
        t.playAction(t.bob(), mrcDefs.getFirst().id(), s.bobVamp(), mrc);

        // Pass referendum impulse back to Alice, Alice casts 3 votes FOR, resolve referendum
        t.resolveReferendum(t.alice(), s.aliceVamp(), VoteSide.FOR, 3);
        if (t.game().view().currentWindow() == net.vekn.vtes.enums.GameWindow.POST_ACTION) {
            t.passActionImpulse(t.alice());
        }
        assertThat(t.bob().optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM, 0)).isEqualTo(1);

        // Next turn -> Bob calls KRC -> passes PRE_POLLING -> skips POLLING and passes automatically
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        t.game().view().setPhase(Phase.MINION);
        t.game().handleAllEvents();

        t.playFirstUsableAction(t.bob(), s.bobVamp(), krc2)
                .advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.bob(), Attributes.ALLOCATIONS, t.alice().id() + "=3," + t.bob().id() + "=1");

        ReferendumView ref2 = t.advanceReferendumTo(ReferendumState.POST_REFERENDUM);
        assertThat(ref2.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        assertThat(ref2.outcome()).contains(ReferendumOutcome.PASSED);
        assertThat(t.alice().pool()).isEqualTo(25); // 28 - 3
    }

    @Test
    void melangeGrantsInterceptAndAttachesOnBlockToBurnForPlusOneBleed() {
        Setup s = createSetup("201711", "201663"); // Abaddon (AUS)
        CardTestHarness t = s.t();
        CardView melange = t.spawnHandCard(t.bob(), "101195");
        s.aliceVamp().set(Attributes.STEALTH, 1);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> defs = t.usableActions(melange, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), melange); // [AUS]
        assertThat(t.currentAction().intercept()).isEqualTo(1);

        t.passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .resolveHandStrikeCombat();

        assertThat(melange.region()).isEqualTo(Region.IN_PLAY);
        assertThat(melange.attachedToId()).contains(s.aliceVamp().id());

        // Bob's turn: Bob's reacting vampire bleeds Alice and burns Melange for +1 bleed
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        t.game().view().setPhase(Phase.MINION);
        t.game().handleAllEvents();
        s.bobVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.bob(), s.bobVamp());

        List<GameActionDefinition> bleedMods = t.usableActions(melange, s.bobVamp());
        assertThat(bleedMods).hasSize(1);
        t.playAction(t.bob(), bleedMods.getFirst().id(), s.bobVamp(), melange);

        assertThat(melange.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
    }

    @Test
    void eyesOfTheWildUnlocksToBlockLocksIfNotBlockedAndBuysInterceptForOneBlood() {
        Setup s = createSetup("201711", "200077"); // Bob is Gangrel
        CardTestHarness t = s.t();
        CardView eow1 = t.spawnHandCard(t.bob(), "102222");
        s.aliceVamp().set(Attributes.STEALTH, 1);
        s.bobVamp().set(Attributes.LOCKED, true);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> defs = t.usableActions(eow1, s.bobVamp());
        assertThat(defs).hasSize(1);
        t.playAction(t.bob(), defs.getFirst().id(), s.bobVamp(), eow1);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Bob has EYES_OF_THE_WILD_INTERCEPT usable for 1 blood
        t.passActionImpulseTo(t.bob());
        GameActionDefinition intDef = t.game().gameActionDefinitions()
                .findById(StandardGameActions.EYES_OF_THE_WILD_INTERCEPT).orElseThrow();
        assertThat(intDef.isUsable(t.game(), s.bobVamp())).isTrue();
        t.playAction(t.bob(), intDef.id(), s.bobVamp(), null);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        assertThat(s.bobVamp().blood()).isEqualTo(3);

        // Stealth exceeds intercept -> Bob declines losing block -> action resolves unblocked -> Gangrel locks after resolution
        t.currentAction().set(Attributes.STEALTH, 2);
        t.passActionImpulseTo(t.bob()).declineBlocks(t.bob()).passAllActionImpulse();
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void oneWithTheLandUnlocksToBlockAndForbidsStrikesInRoundOne() {
        Setup s = createSetup("201711", "201664"); // Adrino (Tzimisce, PRO)
        CardTestHarness t = s.t();
        CardView owl = t.spawnHandCard(t.bob(), "102256");
        s.bobVamp().set(Attributes.LOCKED, true);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> defs = t.usableActions(owl, s.bobVamp());
        assertThat(defs).hasSize(1); // [PRO] unlock+block
        t.playAction(t.bob(), defs.getFirst().id(), s.bobVamp(), owl)
                .passActionImpulseTo(t.alice())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        CombatView combat = t.currentCombat();
        assertThat(combat.legalStrikeCandidates(s.aliceVamp().id()))
                .allMatch(c -> c.kind() == StrikeKind.NONE);
        assertThat(combat.legalStrikeCandidates(s.bobVamp().id()))
                .allMatch(c -> c.kind() == StrikeKind.NONE);
    }

    @Test
    void truthInDarknessGrantsInterceptAndUnlocksInPostBlockForOneBlood() {
        Setup s = createSetup("201711", "201734"); // Abderrahim (OBL)
        CardTestHarness t = s.t();
        CardView tid = t.spawnHandCard(t.bob(), "102284");
        s.aliceVamp().set(Attributes.STEALTH, 1);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> defs = t.usableActions(tid, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), tid); // [OBL]
        assertThat(t.currentAction().intercept()).isEqualTo(1);

        t.passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .resolveHandStrikeCombat();

        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_BLOCK);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.bob(), StandardGameActions.TRUTH_IN_DARKNESS_UNLOCK, s.bobVamp(), null);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(s.bobVamp().blood()).isEqualTo(2); // 4 - 1 combat - 1 unlock
    }

    @Test
    void shadowSentinelWakesVampireOrLockedZombieAllyOncePerUnlockPhase() {
        Setup s = createSetup("201711", "201734"); // Abderrahim (OBL)
        CardTestHarness t = s.t();
        CardView zombie = t.spawnAlly(t.bob(), "102286", 3);
        CardView ss1 = t.spawnHandCard(t.bob(), "102294");
        CardView ss2 = t.spawnHandCard(t.bob(), "102294");
        s.bobVamp().set(Attributes.LOCKED, true);
        zombie.set(Attributes.LOCKED, true);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        // Locked vampire with [OBL] has both [obl] (wake self) and [OBL] (wake locked zombie ally)
        List<GameActionDefinition> defs = t.usableActions(ss1, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), ss1, Arg.of(Attributes.TARGET_MINION, zombie));

        assertThat(t.currentAction().isAwakeForAction(zombie.id())).isTrue();
        // Vampire can play only one Shadow Sentinel between unlock phases
        t.passAllActionImpulse();
        s.aliceVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        assertThat(t.usableActions(ss2, s.bobVamp())).isEmpty();
    }

    @Test
    void ensnareABeastGrantsInterceptAndIncreasesActingMinionStrikeCardCostByOne() {
        Setup s = createSetup("201711", "201733"); // Aaradhya (ANI)
        CardTestHarness t = s.t();
        s.bobVamp().set(Card.PATH, "Caine");
        CardView eab = t.spawnHandCard(t.bob(), "102319");
        CardView dodge = t.spawnHandCard(t.alice(), "100567");
        s.aliceVamp().set(Attributes.STEALTH, 1);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> defs = t.usableActions(eab, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), eab); // [ANI]
        assertThat(t.currentAction().intercept()).isEqualTo(1);

        t.passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Alice plays Dodge (0 printed blood cost) -> costs 1 blood because of Ensnare a Beast
        t.playFirstUsableAction(t.alice(), s.aliceVamp(), dodge);
        assertThat(s.aliceVamp().blood()).isEqualTo(3);
    }

    @Test
    void doggedPursuitUnlocksToBlockAndAttachesWhenNotBlockedToBurnForIntercept() {
        Setup s = createSetup("201711", "200097"); // Ravnos (ANI)
        CardTestHarness t = s.t();
        CardView dp = t.spawnHandCard(t.bob(), "102353");
        s.bobVamp().set(Attributes.LOCKED, true);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> defs = t.usableActions(dp, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), dp); // [ANI]

        // Stealth exceeds intercept -> Bob declines losing block -> action resolves unblocked -> vampire locks and Dogged Pursuit attaches
        t.currentAction().set(Attributes.STEALTH, 1);
        t.passActionImpulseTo(t.bob()).declineBlocks(t.bob()).passAllActionImpulse();

        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(dp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(dp.attachedToId()).contains(s.bobVamp().id());

        // Next bleed -> Bob unlocks, declares block, and burns Dogged Pursuit for +1 intercept
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.aliceVamp().set(Attributes.STEALTH, 1);
        s.bobVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> attachedDefs = t.usableActions(dp, s.bobVamp());
        assertThat(attachedDefs).hasSize(1);
        t.playAction(t.bob(), attachedDefs.getFirst().id(), s.bobVamp(), dp);

        assertThat(dp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
    }
}
