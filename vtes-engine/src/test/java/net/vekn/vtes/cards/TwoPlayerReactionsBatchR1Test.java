package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;

/**
 * End-to-end tests for Batch R1 (9 cards) of the 2-Player Reaction cards.
 */
class TwoPlayerReactionsBatchR1Test {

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
    void elderInterventionGrantsInterceptDefersReplacementUntilActionEndsAndExcludesPackTactics() {
        Setup s = createSetup("201711", "201711");
        CardTestHarness t = s.t();
        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.bob(), "100618");
        }
        CardView ei = t.spawnHandCard(t.bob(), "100618");
        CardView pt = t.spawnHandCard(t.bob(), "101343");
        // Fill Bob's hand to 7 so playing Elder Intervention leaves 6 -> delayed replacement draws 1 after action
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.bob(), "100618");
        }

        // Not usable on undirected Hunt
        t.playAction(t.alice(), StandardGameActions.HUNT, s.aliceVamp(), null)
                .advanceActionTo(ActionState.SELECT_BLOCKERS);
        assertThat(t.usableActions(ei, s.bobVamp())).isEmpty();
        t.passAllActionImpulse();

        // Usable on bleed directed at Bob
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.aliceVamp().set(Attributes.STEALTH, 1);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> defs = t.usableActions(ei, s.bobVamp());
        assertThat(defs).hasSize(1);
        t.playAction(t.bob(), defs.getFirst().id(), s.bobVamp(), ei);

        assertThat(t.currentAction().intercept()).isEqualTo(2);
        // Delayed replacement: Bob's hand stays at 6 during the action
        assertThat(t.bob().hand()).hasSize(6);

        // Resolve action -> delayed replacement triggers after action ends
        t.passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .resolveHandStrikeCombat();

        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.bob().hand()).hasSize(7);
        assertThat(pt.region()).isEqualTo(Region.HAND);
    }

    @Test
    void eyesOfArgusGrantsInterceptOnDirectedActionOrWakesLockedVampire() {
        Setup s = createSetup("201711", "201663"); // Abaddon (AUS)
        CardTestHarness t = s.t();
        CardView eyesWake = t.spawnHandCard(t.bob(), "100680");
        CardView eyesInt = t.spawnHandCard(t.bob(), "100680");
        s.bobVamp().set(Attributes.LOCKED, true);
        s.aliceVamp().set(Attributes.STEALTH, 1);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        // [AUS] wakes locked vampire
        List<GameActionDefinition> wakeDefs = t.usableActions(eyesWake, s.bobVamp());
        assertThat(wakeDefs).hasSize(1);
        t.playAction(t.bob(), wakeDefs.getFirst().id(), s.bobVamp(), eyesWake)
                .passActionImpulseTo(t.bob())
                .declareBlock(t.bob(), s.bobVamp());

        assertThat(t.currentAction().blockingMinionId()).contains(s.bobVamp().id());
        t.passAllActionImpulse().resolveHandStrikeCombat();

        // Action 2: unlocked Bob declares block and plays [aus] +2 intercept on directed action
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.aliceVamp().set(Attributes.STEALTH, 1);
        s.bobVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> intDefs = t.usableActions(eyesInt, s.bobVamp());
        assertThat(intDefs).hasSize(1);
        t.playAction(t.bob(), intDefs.getFirst().id(), s.bobVamp(), eyesInt);
        assertThat(t.currentAction().intercept()).isEqualTo(2);
    }

    @Test
    void forcedVigilanceUnlocksAfterBlockingOrDuringDirectedAction() {
        Setup s = createSetup("201711", "201663"); // Abaddon (FOR)
        CardTestHarness t = s.t();
        CardView fvPost = t.spawnHandCard(t.bob(), "100762");
        CardView fvDir = t.spawnHandCard(t.bob(), "100762");

        // Test [FOR] unlock during directed bleed
        s.bobVamp().set(Attributes.LOCKED, true);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> dirDefs = t.usableActions(fvDir, s.bobVamp());
        assertThat(dirDefs).hasSize(1);
        t.playAction(t.bob(), dirDefs.getFirst().id(), s.bobVamp(), fvDir);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passAllActionImpulse();

        // Second bleed -> Bob blocks -> combat -> POST_BLOCK -> plays [for] to unlock after blocking
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.bobVamp().set(Attributes.INTERCEPT, 1);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob())
                .declareBlock(t.bob(), s.bobVamp())
                .passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passAllActionImpulse()
                .resolveHandStrikeCombat();

        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_BLOCK);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        List<GameActionDefinition> postDefs = t.usableActions(fvPost, s.bobVamp());
        assertThat(postDefs).hasSize(1);
        t.playAction(t.bob(), postDefs.getFirst().id(), s.bobVamp(), fvPost);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void senseTheSavageWayGrantsInterceptOrUnlocksToAttemptBlock() {
        Setup s = createSetup("201711", "201733"); // Aaradhya (ANI, cap 10)
        CardTestHarness t = s.t();
        CardView ssw = t.spawnHandCard(t.bob(), "101717");
        s.bobVamp().set(Attributes.LOCKED, true);
        s.aliceVamp().set(Attributes.STEALTH, 1);

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> defs = t.usableActions(ssw, s.bobVamp());
        assertThat(defs).hasSize(1); // [ANI] unlock + attempt block
        t.playAction(t.bob(), defs.getFirst().id(), s.bobVamp(), ssw);

        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.currentAction().blockingMinionId()).contains(s.bobVamp().id());
    }

    @Test
    void protectedDistrictReducesBleedByThreeOrGrantsThreeAgainstOnlyVotes() {
        Setup s = createSetup("201787", "201787"); // Addison (Primogen, 1 vote)
        CardTestHarness t = s.t();
        CardView pdBleed = t.spawnHandCard(t.bob(), "102214");
        CardView pdVote = t.spawnHandCard(t.bob(), "102214");
        CardView krc = t.spawnHandCard(t.alice(), "101056");

        // Mode 1: -3 bleed on bleed against Bob
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> bleedDefs = t.usableActions(pdBleed, s.bobVamp());
        assertThat(bleedDefs).hasSize(1);
        t.playAction(t.bob(), bleedDefs.getFirst().id(), s.bobVamp(), pdBleed)
                .passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(30); // 1 - 3 -> 0

        // Mode 2: +3 votes AGAINST only during polling
        s.aliceVamp().set(Attributes.LOCKED, false);
        t.playFirstUsableAction(t.alice(), s.aliceVamp(), krc)
                .advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=1," + t.bob().id() + "=3");

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        // Pass referendum impulse to Bob so Bob plays Protected District
        t.passReferendumImpulse(t.alice());

        List<GameActionDefinition> voteDefs = t.usableActions(pdVote, s.bobVamp());
        assertThat(voteDefs).hasSize(1);
        t.playAction(t.bob(), voteDefs.getFirst().id(), s.bobVamp(), pdVote);

        // Cannot cast 4 votes FOR (only 1 FOR), CAN cast 4 votes AGAINST (1 + 3)
        assertThat(ref.availableVotesForMinion(s.bobVamp(), VoteSide.FOR)).isEqualTo(1);
        assertThat(ref.availableVotesForMinion(s.bobVamp(), VoteSide.AGAINST)).isEqualTo(4);
        assertThatThrownBy(() -> t.castVotes(t.bob(), s.bobVamp(), VoteSide.FOR, 4))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.castVotes(t.bob(), s.bobVamp(), VoteSide.AGAINST, 4);
        assertThat(ref.castVotesAgainst()).isEqualTo(4);
    }

    @Test
    void deepEcologyGrantsInterceptReducesBleedOrUnlocksForOneBlood() {
        Setup s = createSetup("201711", "201733"); // Aaradhya (ANI, FOR)
        CardTestHarness t = s.t();
        s.bobVamp().set(Attributes.SECT, Sect.ANARCH.name());
        s.bobVamp().set(Disciplines.PROTEAN, DisciplineLevel.INFERIOR.name());
        CardView deUnlock = t.spawnHandCard(t.bob(), "102219");
        CardView deInt = t.spawnHandCard(t.bob(), "102219");
        CardView deBleed = t.spawnHandCard(t.bob(), "102219");

        s.bobVamp().set(Attributes.LOCKED, true);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        // [pro] unlock for 1 blood on action 1
        List<GameActionDefinition> unlockDefs = t.usableActions(deUnlock, s.bobVamp());
        assertThat(unlockDefs).hasSize(1);
        t.playAction(t.bob(), unlockDefs.getFirst().id(), s.bobVamp(), deUnlock);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(s.bobVamp().blood()).isEqualTo(3);
        t.passAllActionImpulse();

        // [ani] +2 intercept on action 2
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.aliceVamp().set(Attributes.STEALTH, 1);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        List<GameActionDefinition> intDefs = t.usableActions(deInt, s.bobVamp());
        assertThat(intDefs).hasSize(2);
        t.playAction(t.bob(), intDefs.getFirst().id(), s.bobVamp(), deInt);
        assertThat(t.currentAction().intercept()).isEqualTo(2);
        t.passAllActionImpulse().resolveHandStrikeCombat();

        // [for] -2 bleed on action 3
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.bobVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> bleedDefs = t.usableActions(deBleed, s.bobVamp());
        assertThat(bleedDefs).hasSize(1);
        t.playAction(t.bob(), bleedDefs.getFirst().id(), s.bobVamp(), deBleed);
        assertThat(t.currentAction().bleedAmount()).isZero();
    }

    @Test
    void partyOutOfBoundsReducesBleedGrantsVotesOrGrantsIntercept() {
        Setup s = createSetup("201711", "200011"); // Adana (OBF, PRE, PRO)
        CardTestHarness t = s.t();
        s.bobVamp().set(Attributes.SECT, Sect.ANARCH.name());
        s.aliceVamp().set(Attributes.STEALTH, 1);
        CardView pobBleed = t.spawnHandCard(t.bob(), "102231");
        CardView pobInt = t.spawnHandCard(t.bob(), "102231");

        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), s.bobVamp());

        // [pro] +1 intercept
        List<GameActionDefinition> defs = t.usableActions(pobInt, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), pobInt);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passAllActionImpulse().resolveHandStrikeCombat();

        // [obf] -2 bleed on action 2
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.bobVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> bleedDefs = t.usableActions(pobBleed, s.bobVamp());
        t.playAction(t.bob(), bleedDefs.getFirst().id(), s.bobVamp(), pobBleed);
        assertThat(t.currentAction().bleedAmount()).isZero();
    }

    @Test
    void visionsOfZapathasuraReducesBleedByThreeOrLocksToZeroPreservingIncreases() {
        Setup s = createSetup("200011", "200011"); // Alice +2 bleed (total 3), Bob OBF+PRE
        CardTestHarness t = s.t();
        CardView vz = t.spawnHandCard(t.bob(), "102265");

        t.declareBleed(t.alice(), s.aliceVamp());
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        // Bob plays [OBF][PRE]: locks Bob's vampire and reduces current bleed (3) to 0
        List<GameActionDefinition> defs = t.usableActions(vz, s.bobVamp());
        assertThat(defs).hasSize(2);
        t.playAction(t.bob(), defs.get(1).id(), s.bobVamp(), vz);

        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().bleedAmount()).isZero();
    }

    @Test
    void sentrySignalUnlocksToAttemptBlockOrReducesBleedByThree() {
        Setup s = createSetup("200011", "201733"); // Aaradhya (ANI)
        CardTestHarness t = s.t();
        s.bobVamp().set(Card.PATH, "Caine");
        CardView ssBlock = t.spawnHandCard(t.bob(), "102339");
        CardView ssBleed = t.spawnHandCard(t.bob(), "102339");

        s.bobVamp().set(Attributes.LOCKED, true);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        // [ani] unlocks to attempt block
        List<GameActionDefinition> blockDefs = t.usableActions(ssBlock, s.bobVamp());
        assertThat(blockDefs).hasSize(1);
        t.playAction(t.bob(), blockDefs.getFirst().id(), s.bobVamp(), ssBlock);
        assertThat(s.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.currentAction().blockingMinionId()).contains(s.bobVamp().id());
        t.passAllActionImpulse().resolveHandStrikeCombat();

        // [ANI] reduces bleed by 3 on action 2
        s.aliceVamp().set(Attributes.LOCKED, false);
        s.bobVamp().set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), s.aliceVamp());
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        List<GameActionDefinition> bleedDefs = t.usableActions(ssBleed, s.bobVamp());
        assertThat(bleedDefs).hasSize(1);
        t.playAction(t.bob(), bleedDefs.getFirst().id(), s.bobVamp(), ssBleed);
        assertThat(t.currentAction().bleedAmount()).isZero();
    }
}
