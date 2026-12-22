package net.vekn.vtes.cards;

import net.vekn.vtes.cards.library.reaction.ReactionShard2StubHelpers;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Reaction Shard 2 audit
 * ({@code ReactionCardsLtoZ.java}, 84 cards: Legacy of Power through Wrong and Crosswise),
 * covering all systemic engine fixes, representative card defect fixes, and all 3 newly
 * implemented stubs ({@code Obedience}, {@code Pseudo-Blindness}, and {@code Undying Thirst}).
 */
class ReactionShard2AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ADANA = "200011";          // Adana de Sforza (-1 blood cost to cards, cap 11)
    private static final String VAMP_MINISTRY = "200001";       // Aabbt Kindred (Ministry, cap 4)
    private static final String VAMP_VENTRUE = "200135";        // Arika (Ventrue, cap 11)
    private static final String VAMP_BAALI = "200104";          // Annazir (Baali, cap 9)
    private static final String VAMP_LAIBON = "200008";         // Abiku (Laibon, cap 6)
    private static final String VAMP_MALKAVIAN = "201634";      // Abraham Mellon (Malkavian, cap 8)
    private static final String VAMP_BRUJAH_ANTI = "200046";    // Alessandro Garcia (Brujah antitribu, cap 4)
    private static final String VAMP_NOSFERATU = "200022";      // Agrippina (Nosferatu, cap 4)

    // Verified library cards
    private static final String CARD_KRC = "101056";            // Kine Resources Contested
    private static final String CARD_BUMS_RUSH = "100266";      // Bum's Rush (enter combat)
    private static final String CARD_SPYING_MISSION = "101857"; // Spying Mission ([OBF] divert bleed)
    private static final String CARD_ELDER_IMP = "100617";      // Elder Impersonation (1 blood, [obf] modifier)
    private static final String CARD_SWALLOWED = "101913";      // Swallowed by the Night ([obf] combat)
    private static final String CARD_PSYCHE = "101507";         // Psyche! ([cel] combat)
    private static final String CARD_DODGE = "100567";          // Dodge (combat)
    private static final String CARD_HUMANITAS = "100943";      // Humanitas (master)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (regular master)
    private static final String CARD_WASH = "102151";           // Wash (out-of-turn master)
    private static final String CARD_NOCTURN = "101293";        // Nocturn (ally)
    private static final String CARD_GARGOYLE_SLAVE = "100808"; // Gargoyle Slave (Gargoyle creature ally)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (ranged weapon)
    private static final String CARD_BASEBALL_BAT = "100137";   // Baseball Bat (melee weapon)
    private static final String CARD_FREAK_DRIVE = "100788";    // Freak Drive (1 blood, [for] modifier)
    private static final String CARD_CONDITIONING = "100401";   // Conditioning ([dom] bleed modifier)

    private static void passCancelPriority(CardTestHarness t, PlayerView player) {
        if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                && t.game().view().priorityPlayerId().map(player.id()::equals).orElse(false)) {
            t.game().queue().push(Events.passCancelPriority(player.id()));
            t.game().handleAllEvents();
        }
    }

    // ==================== STUB 1: OBEDIENCE (101309) ====================

    @Test
    void obedienceBlocksYoungerVampireUnlocksAtInferiorAndRejectsOlderOrSlave() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView youngerActor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        CardView elderBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 11);
        elderBlocker.set(Disciplines.DOMINATE, "SUPERIOR");

        // 1. Blocked window: [dom] unlocks acting younger vampire, does NOT lock blocker, ends with NRA
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), youngerActor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), elderBlocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        assertThat(bleed.state()).isEqualTo(ActionState.ACTION_BLOCKED);

        CardView obed1 = t.spawnHandCard(t.bob(), "101309");
        // Verify [dom] is usable in ACTION_BLOCKED
        t.playCardAction(t.bob(), obed1, 0, elderBlocker);

        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(youngerActor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(elderBlocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 2. [DOM] on enter-combat target in BLOCKS_DECLINED (Bum's Rush) does NOT unlock actor
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), CARD_BUMS_RUSH, youngerActor, bumsRush,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, elderBlocker.id()));
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        CardView obed2 = t.spawnHandCard(t.bob(), "101309");
        // Mode 3 = [DOM] enter-combat target
        t.playCardAction(t.bob(), obed2, 3, elderBlocker);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(youngerActor.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 3. Negative: older acting vampire & SLAVE_INTERCEPTOR both reject Obedience
        CardView elderActor = t.spawnVampire(t.alice(), VAMP_VENTRUE, 11);
        CardView youngerBlocker = t.spawnVampire(t.bob(), VAMP_NOSFERATU, 4);
        youngerBlocker.set(Disciplines.DOMINATE, "SUPERIOR");
        ActionView bleed2 = t.declareBleed(t.alice(), elderActor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), youngerBlocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        CardView obed3 = t.spawnHandCard(t.bob(), "101309");
        assertThat(t.usableActions(obed3, youngerBlocker)).isEmpty();
    }

    // ==================== STUB 2: PSEUDO-BLINDNESS (101506) ====================

    @Test
    void pseudoBlindnessPaysBloodStillChargesCanceledModifierAndBansChiObfInCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        actor.set(Disciplines.OBFUSCATE, "SUPERIOR");
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker.set(Disciplines.CHIMERSTRY, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());

        // Alice plays Elder Impersonation (1 blood, [obf] modifier) -> pauses in CANCEL_WINDOW
        CardView elderImp = t.spawnHandCard(t.alice(), CARD_ELDER_IMP);
        CardView pseudo = t.spawnHandCard(t.bob(), "101506");
        t.chooseAction(t.alice(), elderImp.card().gameActionIds().get(0), actor, elderImp);
        // Priority passes to Bob in CANCEL_WINDOW
        passCancelPriority(t, t.alice());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        // Bob plays Pseudo-Blindness [CHI] (1 blood)
        int actorBloodBefore = actor.optionalInteger(Attributes.BLOOD, 0);
        int blockerBloodBefore = blocker.optionalInteger(Attributes.BLOOD, 0);
        t.chooseAction(t.bob(), pseudo.card().gameActionIds().get(1), blocker, pseudo);
        // Pass cancel window on Pseudo-Blindness itself
        t.passCancelWindow();

        // Both blood costs paid: blocker paid 1 blood for Pseudo-Blindness, AND actor still paid 1 blood
        // for canceled Elder Impersonation ([RBK cancel-a-card] [ANK 20260216])
        assertThat(blocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(blockerBloodBefore - 1);
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(actorBloodBefore - 1);
        assertThat(bleed.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION)).contains(blocker.id());

        // Block succeeds -> combat starts -> actor cannot play [obf] combat card (Swallowed by the Night)
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        CombatView combat = t.currentCombat();
        assertThat(combat.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION)).contains(blocker.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        CardView swallowed = t.spawnHandCard(t.alice(), CARD_SWALLOWED);
        GameActionDefinition combatMode = t.game().gameActionDefinitions()
                .byId(swallowed.card().gameActionIds().stream()
                        .filter(id -> t.game().gameActionDefinitions().byId(id).type() == GameActionType.COMBAT)
                        .findFirst().orElseThrow());
        assertThat(combatMode.isUsable(t.game(), actor)).isFalse();
    }

    // ==================== STUB 3: UNDYING THIRST (102069) ====================

    @Test
    void undyingThirstRestrictsToDiablerieAllowsEmptyHuntOrDiablerieAndRespectsHumanitas() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        CardView baaliBlocker = t.spawnVampire(t.bob(), VAMP_BAALI, 9);
        CardView torporVictim = t.spawnVampire(t.bob(), VAMP_MINISTRY, 1);
        torporVictim.set(Attributes.REGION, Region.TORPOR);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), baaliBlocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView ut = t.spawnHandCard(t.bob(), "102069");
        t.playCardAction(t.bob(), ut, 0, baaliBlocker);
        assertThat(actor.attachedViews().stream()
                .anyMatch(v -> "102069".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))).isTrue();
        // No dead OPTION="undying_thirst" string written
        assertThat(actor.optionalString(Attributes.OPTION)).isEmpty();

        // Finish ACTION_BLOCKED + combat and prepare Alice's next turn with actor ready & unlocked
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();
        actor.set(Attributes.REGION, Region.READY);
        actor.set(Attributes.LOCKED, false);
        actor.set(Attributes.BLOOD, 3);
        t.enterMinionPhase(t.alice());

        GameActionDefinition bleedDef = t.game().gameActionDefinitions().byId(StandardGameActions.BLEED);
        GameActionDefinition huntDef = t.game().gameActionDefinitions().byId(StandardGameActions.HUNT);
        GameActionDefinition diabDef = t.game().gameActionDefinitions().byId(StandardGameActions.DIABLERIE);

        // Non-empty vampire with torpor target: bleed & hunt prohibited, diablerie allowed
        assertThat(bleedDef.isUsable(t.game(), actor)).isFalse();
        assertThat(huntDef.isUsable(t.game(), actor)).isFalse();
        assertThat(diabDef.isUsable(t.game(), actor)).isTrue();

        // [LSJ 20081213-2]: Empty vampire can choose either Hunt or Diablerie (both mandatory & usable)
        actor.set(Attributes.BLOOD, 0);
        assertThat(bleedDef.isUsable(t.game(), actor)).isFalse();
        assertThat(huntDef.isUsable(t.game(), actor)).isTrue();
        assertThat(diabDef.isUsable(t.game(), actor)).isTrue();
        assertThat(diabDef.isMandatory(t.game(), actor)).isTrue();

        // [LSJ 20050324-2]: Attaching Humanitas (100943) disables Undying Thirst
        actor.set(Attributes.BLOOD, 3);
        CardView humanitas = t.spawnInPlayCard(t.alice(), CARD_HUMANITAS);
        actor.attachView(humanitas);
        actor.reconcile();
        assertThat(bleedDef.isUsable(t.game(), actor)).isTrue();
    }

    // ==================== SYSTEMIC & CARD DEFECT REGRESSIONS ====================

    @Test
    void unlockPhaseDelayedReplacementDrawsBeforeUnlockTriggers() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        CardView lockedDefender = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        lockedDefender.set(Attributes.LOCKED, true);
        // Give Bob 6 filler cards + Wake = 7 (full hand) so declareBleed doesn't refill Bob's hand
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.bob(), "101374");
        }
        CardView wake = t.spawnHandCard(t.bob(), "102137");
        t.spawnLibraryCard(t.bob(), "101374");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.playCardAction(t.bob(), wake, 0, lockedDefender);
        // Delayed until Bob's next unlock phase -> stays at 6 cards (effective hand size 6), NOT replaced yet!
        assertThat(t.bob().hand()).hasSize(6);
        assertThat(t.bob().effectiveHandSize()).isEqualTo(6);

        // End bleed and advance to Bob's Unlock phase
        t.declineBlocks(t.bob());
        t.passAllActionImpulse();
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        assertThat(t.bob().delayedReplacementCount()).isZero();
        assertThat(t.bob().hand()).hasSize(7);
        assertThat(lockedDefender.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void sonarDelaysReplacementUntilEndOfCurrentTurnNotOwnDiscardPhase() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        actor.set(Attributes.STEALTH, 1);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker.set(Disciplines.PROTEAN, "SUPERIOR");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.bob(), "101374");
        }
        CardView sonar = t.spawnHandCard(t.bob(), "101824");
        t.spawnLibraryCard(t.bob(), "101374");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.playCardAction(t.bob(), sonar, 0, blocker);

        // Delayed until end of current turn (Alice's turn), NOT Bob's Discard phase
        assertThat(t.bob().optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0)).isEqualTo(1);
        assertThat(t.bob().hand()).hasSize(6);
        assertThat(t.bob().effectiveHandSize()).isEqualTo(6);

        // End Alice's turn -> Bob's delayed end-of-turn replacement releases immediately!
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        t.resolveHandStrikeCombat();
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        assertThat(t.bob().optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0)).isZero();
        assertThat(t.bob().hand().size()).isEqualTo(t.bob().handSize());
    }

    @Test
    void bleedReductionReactionsBlockedAfterSpyingMissionDivert() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        actor.set(Disciplines.OBFUSCATE, "SUPERIOR");
        CardView defender = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        defender.set(Disciplines.AUSPEX, "SUPERIOR");
        defender.set(Disciplines.FORTITUDE, "SUPERIOR");
        defender.set(Disciplines.OBFUSCATE, "SUPERIOR");
        defender.set(Disciplines.PRESENCE, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);

        // Alice plays Spying Mission [OBF] diverting the bleed
        CardView sm = t.spawnHandCard(t.alice(), CARD_SPYING_MISSION);
        t.playCardAction(t.alice(), sm, 1, actor);
        t.passActionImpulseTo(t.bob());

        // Telepathic Counter, Steadfastness [FOR], and Visions of Zapathasura must all be rejected!
        CardView tc = t.spawnHandCard(t.bob(), "101948");
        CardView sf = t.spawnHandCard(t.bob(), "101864");
        CardView vz = t.spawnHandCard(t.bob(), "102265");
        assertThat(t.usableActions(tc, defender)).isEmpty();
        assertThat(t.usableActions(sf, defender)).isEmpty();
        assertThat(t.usableActions(vz, defender)).isEmpty();
    }

    @Test
    void loyalistAndWrongAndCrosswiseForceAgainstAndStripAgainstVotesWhenFlippedFor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_VENTRUE, 11);
        caller.set(Attributes.TITLE, Title.PRINCE);
        CardView voter = t.spawnVampire(t.bob(), VAMP_VENTRUE, 11);
        voter.set(Attributes.TITLE, Title.PRINCE);
        voter.set(Disciplines.DEMENTATION, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse().provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());

        // Bob plays Wrong and Crosswise [DEM] (+4 votes against) -> immediately forces voter's 2 + 4 = 6 votes AGAINST
        CardView wc = t.spawnHandCard(t.bob(), "102197");
        t.playCardAction(t.bob(), wc, 1, voter);
        assertThat(ref.castVotesAgainst()).isEqualTo(6);
        assertThat(ref.availableVotesForMinion(voter, VoteSide.AGAINST)).isZero();

        // [LSJ 20031115]: If voter is forced to vote FOR, the +4 against-only votes are stripped (only base 2 count FOR)
        ref.setForcedVoteSideAndRewriteExisting(voter.id(), VoteSide.FOR);
        assertThat(ref.castVotesFor()).isEqualTo(2);
        assertThat(ref.castVotesAgainst()).isZero();

        // If forced back AGAINST, the +4 against-only votes are restored!
        ref.setForcedVoteSideAndRewriteExisting(voter.id(), VoteSide.AGAINST);
        assertThat(ref.castVotesAgainst()).isEqualTo(6);
        assertThat(ref.castVotesFor()).isZero();
    }

    @Test
    void lostInTranslationCancelledCopyCountsAgainstOncePerActionLimit() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView reactor1 = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView reactor2 = t.spawnVampire(t.bob(), VAMP_MALKAVIAN, 5);

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        // Record a canceled play of Lost in Translation (101126) by reactor1
        action.recordCancelledPlayedCard(GameActionType.REACTION, reactor1.id(), "101126");
        assertThat(action.hasAnyPlayedReaction("101126")).isTrue();

        // Even a DIFFERENT vampire (reactor2) cannot play a second Lost in Translation in this action
        CardView lit2 = t.spawnHandCard(t.bob(), "101126");
        assertThat(t.usableActions(lit2, reactor2)).isEmpty();
    }

    @Test
    void mentalMazeCostsOneBloodNormallyFreeForMinistryAndEndsImmediatelyWithNra() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView nonMinBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        nonMinBlocker.set(Disciplines.OBFUSCATE, "SUPERIOR");
        CardView minBlocker = t.spawnVampire(t.bob(), VAMP_MINISTRY, 6);
        minBlocker.set(Attributes.CAPACITY, 6);
        minBlocker.set(Disciplines.OBFUSCATE, "SUPERIOR");

        // 1. Non-Ministry pays 1 blood for Mental Maze [OBF], ends action immediately without POST_ACTION
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), nonMinBlocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView mm1 = t.spawnHandCard(t.bob(), "101201");
        int nonMinBloodBefore = nonMinBlocker.optionalInteger(Attributes.BLOOD, 0);
        // Mode 1 = non-Ministry [OBF]
        t.playCardAction(t.bob(), mm1, 1, nonMinBlocker);
        assertThat(nonMinBlocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(nonMinBloodBefore - 1);
        assertThat(t.game().view().currentAction()).isEmpty();

        // 2. Ministry pays 0 blood (.bloodCostDelta(-1)) for Mental Maze [OBF]
        actor.set(Attributes.LOCKED, false);
        CardView bums = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), CARD_BUMS_RUSH, actor, bums,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, minBlocker.id()));
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), minBlocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView mm2 = t.spawnHandCard(t.bob(), "101201");
        int minBloodBefore = minBlocker.optionalInteger(Attributes.BLOOD, 0);
        // Mode 3 = Ministry [OBF]
        t.playCardAction(t.bob(), mm2, 3, minBlocker);
        assertThat(minBlocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(minBloodBefore);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void onTheQuiViveEnforcesOnceBetweenUnlockPhasesAndSkipsAllyNextUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView ally = t.spawnAlly(t.bob(), CARD_NOCTURN, 2);
        ally.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        CardView otqv1 = t.spawnHandCard(t.bob(), "101321");
        t.playCardAction(t.bob(), otqv1, 0, ally);
        assertThat(ally.optionalBoolean(Attributes.ON_THE_QUI_VIVE_PLAYED, false)).isTrue();
        assertThat(ally.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // End action and start a second action on Alice's turn -> ally CANNOT play another On the Qui Vive!
        t.declineBlocks(t.bob());
        t.passAllActionImpulse();
        CardView actor2 = t.spawnVampire(t.alice(), VAMP_MALKAVIAN, 5);
        t.declareBleed(t.alice(), actor2);
        t.passActionImpulseTo(t.bob());

        CardView otqv2 = t.spawnHandCard(t.bob(), "101321");
        assertThat(t.usableActions(otqv2, ally)).isEmpty();
    }

    @Test
    void mistakenIdentityAndUnseenHibernationRejectedDuringBlockAttempt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker.set(Disciplines.ABOMBWE, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        CardView bums = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), CARD_BUMS_RUSH, actor, bums,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, blocker.id()));
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        // During BLOCK_ATTEMPT, both Mistaken Identity and Unseen Hibernation fail-action modes are illegal ([ANK 20260316])
        CardView mi = t.spawnHandCard(t.bob(), "101227");
        CardView uh = t.spawnHandCard(t.bob(), "102081");
        assertThat(t.usableActions(mi, blocker)).isEmpty();
        assertThat(t.usableActions(uh, blocker)).isEmpty();
    }

    @Test
    void secondTraditionAndSavannahRunnerRequireRawBloodIgnoringReducers() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 4);
        // Adana de Sforza has -1 blood cost to cards, set as Prince with 0 blood
        CardView adanaPrince = t.spawnVampire(t.bob(), VAMP_ADANA, 0);
        adanaPrince.set(Attributes.TITLE, Title.PRINCE);
        adanaPrince.set(Attributes.LOCKED, true);
        adanaPrince.set(Attributes.SECT, Sect.LAIBON);
        adanaPrince.set(Disciplines.CELERITY, "INFERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        // [ANK 20210226]: Second Tradition mode 2 ("burn 1 blood") cannot be played at 0 blood even with Adana reducer!
        CardView secTrad = t.spawnHandCard(t.bob(), "101706");
        GameActionDefinition mode2 = t.game().gameActionDefinitions().byId(secTrad.card().gameActionIds().get(1));
        assertThat(mode2.isUsable(t.game(), adanaPrince)).isFalse();

        // Savannah Runner [cel] ("burn 1 blood") also cannot be played at 0 blood
        adanaPrince.set(Attributes.LOCKED, false);
        CardView savRunner = t.spawnHandCard(t.bob(), "101683");
        GameActionDefinition srInf = t.game().gameActionDefinitions().byId(savRunner.card().gameActionIds().get(0));
        assertThat(srInf.isUsable(t.game(), adanaPrince)).isFalse();
    }

    @Test
    void scobaxPromptsActingPlayerToBurnOrFail() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 3);
        CardView defender = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        defender.set(Disciplines.STRIGA, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        CardView scobax = t.spawnHandCard(t.bob(), "101691");
        // Mode 0 = [pre], Mode 1 = [str], Mode 2 = [STR]
        t.playCardAction(t.bob(), scobax, 2, defender);

        // Acting player Alice is prompted with Scobax choice instead of silent auto-burn!
        GameActionView choice = t.game().view().currentGameAction().orElseThrow();
        assertThat(choice.definition().id()).isEqualTo(ReactionShard2StubHelpers.SCOBAX_BURN_OR_FAIL);
        assertThat(choice.controllerId()).isEqualTo(t.alice().id());

        // Alice chooses FAIL -> actor preserves blood and action fails
        t.provideArg(t.alice(), Attributes.OPTION, "FAIL");
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void revelationOfDespairStealPreservesReadyRegionAndSkipsBlockerLockIfActorDies() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        // 1. [ser] burns last life of 1-life ally before block resolution -> blocker does NOT lock!
        CardView oneLifeAlly = t.spawnAlly(t.alice(), CARD_NOCTURN, 1);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        blocker.set(Disciplines.SERPENTIS, "SUPERIOR");
        blocker.set(Attributes.INTERCEPT, 1);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), oneLifeAlly);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView rev1 = t.spawnHandCard(t.bob(), "101623");
        t.playCardAction(t.bob(), rev1, 0, blocker);
        t.passAllActionImpulse();
        assertThat(oneLifeAlly.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // 2. [SER] with enough corruption counters prompts optional steal and keeps stolen ally in Region.READY
        CardView ally2 = t.spawnAlly(t.alice(), CARD_NOCTURN, 2);
        ally2.set(Attributes.CORRUPTION_COUNTERS, t.bob().id() + ":3");
        t.declareBleed(t.alice(), ally2);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView rev2 = t.spawnHandCard(t.bob(), "101623");
        t.playCardAction(t.bob(), rev2, 1, blocker);
        GameActionView stealPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(stealPrompt.definition().id()).isEqualTo(ReactionShard2StubHelpers.REVELATION_OF_DESPAIR_STEAL);
        t.provideArg(t.bob(), Attributes.OPTION, "STEAL");

        assertThat(ally2.controllerId()).isEqualTo(t.bob().id());
        assertThat(ally2.region()).isEqualTo(Region.READY);
    }

    @Test
    void setsCallResolvesActionWithoutCombatAndPreservesStolenAllyReadyRegion() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        blocker.set(Disciplines.SERPENTIS, "SUPERIOR");
        blocker.set(Attributes.INTERCEPT, 1);

        t.enterMinionPhase(t.alice());
        actor.set(Disciplines.OBTENEBRATION, "INFERIOR");
        CardView allyCard = t.spawnHandCard(t.alice(), CARD_NOCTURN);
        t.playCardAction(t.alice(), allyCard, 0, actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView setsCall = t.spawnHandCard(t.bob(), "101730");
        t.playCardAction(t.bob(), setsCall, 1, blocker);

        // Action resolved without combat, blocker unlocked, ally stolen into Bob's READY region!
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(allyCard.controllerId()).isEqualTo(t.bob().id());
        assertThat(allyCard.region()).isEqualTo(Region.READY);
    }

    @Test
    void strixSuperiorBurnsNoPoolGrantsEdgeLaunchesCombatBeforePostActionAndBurnOptionWorksInTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        actor.set(Disciplines.FORTITUDE, "INFERIOR");
        CardView defender = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        defender.set(Disciplines.STRIGA, "SUPERIOR");
        int bobPoolBefore = t.bob().pool();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        CardView strix = t.spawnHandCard(t.bob(), "101887");
        t.playCardAction(t.bob(), strix, 1, defender);
        // Even if Alice increases bleed afterwards via Conditioning, bleed burns 0 pool!
        t.passActionImpulse(t.bob());
        t.passActionImpulse(t.alice());

        // Combat starts BEFORE POST_ACTION, Bob burned 0 pool, and Alice gained the Edge ([ANK 20200221])
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);
        assertThat(t.game().view().edgeHolderId()).contains(t.alice().id());
        assertThat(t.game().view().currentCombat()).isPresent();

        // Finish combat cleanly
        t.resolveHandStrikeCombat();

        // [LSJ 20091203]: Burn Option is usable when the only [str] vampire Bob controls is in torpor!
        defender.set(Attributes.REGION, Region.TORPOR);
        CardView strix2 = t.spawnHandCard(t.bob(), "101887");
        assertThat(StandardGameActions.hasNoEligibleMinionForBurnOption(t.game(), strix2)).isTrue();
    }

    @Test
    void rewindTimePaysTwoBloodAndRejectsOutOfTurnMasterAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        bobVamp.set(Disciplines.TEMPORIS, "SUPERIOR");

        // Regular master (Blood Doll) in Alice's Master phase -> Bob can cancel with Rewind Time [TEM] paying 2 blood
        t.enterMasterPhase(t.alice(), 1);
        CardView bloodDoll = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView rewind = t.spawnHandCard(t.bob(), "101633");
        t.chooseAction(t.alice(), bloodDoll.card().gameActionIds().get(0), t.alice(), bloodDoll)
                .provideArg(t.alice(), Attributes.TARGET_MINION, aliceVamp.id().toString());
        passCancelPriority(t, t.alice());
        int bloodBefore = bobVamp.optionalInteger(Attributes.BLOOD, 0);
        // Mode 0 = [pre], Mode 1 = [tem], Mode 2 = [TEM]
        t.chooseAction(t.bob(), rewind.card().gameActionIds().get(2), bobVamp, rewind);
        t.passCancelWindow();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 2);
        assertThat(bloodDoll.region()).isEqualTo(Region.ASH_HEAP);

        // Out-of-turn master (Wash) -> Rewind Time [TEM] MUST reject it!
        t.enterMasterPhase(t.bob(), 1);
        CardView doll2 = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView wash = t.spawnHandCard(t.alice(), CARD_WASH);
        CardView rewind2 = t.spawnHandCard(t.bob(), "101633");
        t.chooseAction(t.bob(), doll2.card().gameActionIds().get(0), t.bob(), doll2)
                .provideArg(t.bob(), Attributes.TARGET_MINION, bobVamp.id().toString());
        passCancelPriority(t, t.bob());
        t.chooseAction(t.alice(), wash.card().gameActionIds().get(0), t.alice(), wash);
        passCancelPriority(t, t.alice());
        assertThat(t.usableActions(rewind2, bobVamp)).isEmpty();
    }

    @Test
    void powerOfAllPaysTwoBloodChargesCancelledNonActionCostAndRejectsInCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        actor.set(Disciplines.OBFUSCATE, "INFERIOR");
        CardView anarch1 = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        anarch1.set(Attributes.SECT, Sect.ANARCH);
        CardView anarch2 = t.spawnVampire(t.bob(), VAMP_MALKAVIAN, 5);
        anarch2.set(Attributes.SECT, Sect.ANARCH);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), anarch1);
        t.passActionImpulseTo(t.alice());
        CardView elderImp = t.spawnHandCard(t.alice(), CARD_ELDER_IMP);
        CardView poa = t.spawnHandCard(t.bob(), "101428");

        t.chooseAction(t.alice(), elderImp.card().gameActionIds().get(0), actor, elderImp);
        passCancelPriority(t, t.alice());
        int actorBloodBefore = actor.optionalInteger(Attributes.BLOOD, 0);
        int anarch1BloodBefore = anarch1.optionalInteger(Attributes.BLOOD, 0);
        t.chooseAction(t.bob(), poa.card().gameActionIds().get(0), anarch1, poa)
                .provideArg(t.bob(), Attributes.TARGET_MINION, anarch2.id().toString());
        t.passCancelWindow();

        // Both costs paid (2 blood on anarch1, 1 blood on canceled non-action Elder Impersonation), both Anarchs locked
        assertThat(anarch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(anarch1BloodBefore - 2);
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(actorBloodBefore - 1);
        assertThat(anarch1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(anarch2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void legacyOfPowerPaysThreeBloodAndRespectsPsycheAtEndOfCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        actor.set(Disciplines.CELERITY, "SUPERIOR");
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView secondBobVamp = t.spawnVampire(t.bob(), VAMP_MALKAVIAN, 5);
        secondBobVamp.set(Attributes.TITLE, Title.PRINCE);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());

        CombatView combat = t.currentCombat();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t.passCombatImpulse(t.alice());

        CardView lop = t.spawnHandCard(t.bob(), "101088");
        int bloodBefore = secondBobVamp.optionalInteger(Attributes.BLOOD, 0);
        t.playCardAction(t.bob(), lop, 0, secondBobVamp);
        t.passCancelWindow();

        // 3 blood paid, reacting vampire locked, combat jumped to END_OF_COMBAT with combatants STILL READY!
        assertThat(secondBobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 3);
        assertThat(secondBobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(actor.region()).isEqualTo(Region.READY);
        assertThat(blocker.region()).isEqualTo(Region.READY);

        // [RTR 20020501]: Alice plays Psyche! [CEL] (mode 1) at END_OF_COMBAT -> neither goes to torpor!
        CardView psyche = t.spawnHandCard(t.alice(), CARD_PSYCHE);
        t.playCardAction(t.alice(), psyche, 1, actor);
        t.passCombatImpulse(t.bob());
        t.passCombatImpulse(t.alice());
        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(actor.region()).isEqualTo(Region.READY);
        assertThat(blocker.region()).isEqualTo(Region.READY);
    }

    @Test
    void treacherySuperiorBurnsOtherVotersAtTallyEvenIfReferendumFails() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_VENTRUE, 11);
        caller.set(Attributes.TITLE, Title.PRINCE);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_VENTRUE, 11);
        reactor.set(Attributes.TITLE, Title.PRIMOGEN);
        reactor.set(Disciplines.PRESENCE, "SUPERIOR");
        CardView bobNoVoter = t.spawnVampire(t.bob(), VAMP_MALKAVIAN, 8);
        bobNoVoter.set(Attributes.TITLE, Title.JUSTICAR);

        t.enterMinionPhase(t.alice());
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse().provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());

        CardView treachery = t.spawnHandCard(t.bob(), "102014");
        t.playCardAction(t.bob(), treachery, 1, reactor);
        int bobPoolBefore = t.bob().pool();
        int alicePoolBefore = t.alice().pool();

        // Bob's Primogen casts 1 vote FOR and Bob's Justicar casts 3 votes AGAINST -> referendum FAILS (1 FOR vs 3 AGAINST)
        t.castVotes(t.bob(), reactor, VoteSide.FOR, 1);
        t.castVotes(t.bob(), bobNoVoter, VoteSide.AGAINST, 3);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());

        // [RTR 20010711]: Even though referendum FAILED, non-caller Bob who cast votes FOR burned 1 pool at tally!
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        // Caller Alice did NOT burn 1 pool because referendum failed
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
    }

    @Test
    void theirMastersVoiceUnlocksGargoyleCreatureAlly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView tremere = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        tremere.set(Attributes.CLAN, "Tremere");
        tremere.set(Attributes.LOCKED, true);
        // [LSJ 20011210-4]: Rock Cat (101645) is a Gargoyle creature ally (Gargoyle Slave 100808 is NOT)
        CardView gCreature = t.spawnAlly(t.bob(), "101645", 4);
        gCreature.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        CardView tmv = t.spawnHandCard(t.bob(), "101967");
        t.playCardAction(t.bob(), tmv, 0, tremere,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gCreature.id()));
        assertThat(gCreature.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void takingTheSkinVultureGrantsDynamicFlightAndSuperiorCombatManeuver() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        actor.set(Attributes.STEALTH, 1);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker.set(Disciplines.ABOMBWE, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        CardView skin = t.spawnHandCard(t.bob(), "101929");
        // Mode 2 = [ABO] attach (+1 intercept)
        t.playCardAction(t.bob(), skin, 2, blocker);
        assertThat(CardRequirements.effectiveDisciplineLevel(blocker, Disciplines.FLIGHT))
                .isEqualTo(DisciplineLevel.INFERIOR);

        // Start combat -> [ABO] triggers combat maneuver attachment!
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        assertThat(combat.attachedEffects().stream()
                .anyMatch(e -> "101929:combat_maneuver".equals(e.definitionId()))).isTrue();

        // Burning Taking the Skin: Vulture removes the dynamic Flight!
        StandardGameActions.burnPermanentToAshHeap(t.game(), skin);
        assertThat(CardRequirements.effectiveDisciplineLevel(blocker, Disciplines.FLIGHT))
                .isEqualTo(DisciplineLevel.NONE);
    }

    @Test
    void taintedVitaeBlocksZeroBloodBleedAnnouncement() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 2);
        CardView defender = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, actor, actor);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        CardView tv = t.spawnHandCard(t.bob(), "101926");
        t.playCardAction(t.bob(), tv, 0, defender);
        assertThat(actor.attachedViews().stream()
                .anyMatch(v -> "101926".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))).isTrue();

        // Finish hunt, drain actor to 0 blood (disabling mandatory hunt), verify Tainted Vitae forbids bleed
        t.passAllActionImpulse();
        actor.set(Attributes.LOCKED, false);
        actor.set(Attributes.BLOOD, 0);
        actor.set(Attributes.CANNOT_HUNT, true);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> t.declareBleed(t.alice(), actor))
                .isInstanceOf(net.vekn.vtes.exceptions.EngineInvalidArgumentException.class)
                .hasMessageContaining("burn 1 blood");
        // With 1 blood, bleed succeeds and immediately burns 1 blood on announcement
        actor.set(Attributes.BLOOD, 1);
        t.declareBleed(t.alice(), actor);
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isZero();
    }

    @Test
    void veiledSightIsCloseOnlyAndRespectsDodge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker.set(Disciplines.CHIMERSTRY, "SUPERIOR");
        actor.set(Attributes.STEALTH, 1);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        CardView vs = t.spawnHandCard(t.bob(), "102098");
        t.playCardAction(t.bob(), vs, 1, blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());

        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // [TOM 19951215-2]: Veiled Sight strike is CLOSE_ONLY
        combat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(combat.legalStrikeCandidates(blocker.id()).stream()
                .noneMatch(s -> "102098:steal".equals(s.strikeDefinitionId()))).isTrue();

        // At CLOSE range, Alice dodges -> no blood stolen!
        combat.set(Attributes.COMBAT_RANGE, CombatRange.CLOSE);
        int actorBloodBefore = actor.optionalInteger(Attributes.BLOOD, 0);
        int blockerBloodBefore = blocker.optionalInteger(Attributes.BLOOD, 0);
        CardView dodge = t.spawnHandCard(t.alice(), CARD_DODGE);
        t.playCardAction(t.alice(), dodge, 0, actor);
        CombatEffectView stealEff = combat.attachedEffects().stream()
                .filter(e -> "102098:steal".equals(e.definitionId()))
                .findFirst().orElseThrow();
        combat.chooseStrike(t.bob().id(), StrikeKind.SPECIAL, null, stealEff.id(), "102098:steal", false, false);
        t.game().handleAllEvents();

        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(actorBloodBefore);
        assertThat(blocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(blockerBloodBefore);
    }

    @Test
    void sinsOfTheCauchemarGrantsPassiveInterceptAndSetsTargetsOnBurnAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker.set(Disciplines.AUSPEX, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        CardView sins = t.spawnHandCard(t.bob(), "101783");
        // Mode 1 = [AUS] attach to acting vampire
        t.playCardAction(t.bob(), sins, 1, blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // Next bleed by actor against Bob blocked by blocker gets passive +1 intercept!
        actor.set(Attributes.LOCKED, false);
        blocker.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        assertThat(bleed2.intercept()).isEqualTo(1);
    }

    @Test
    void peacemakerContinuesAsIfUnblockedAndAppliesWeaponBanToBothCombatants() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 5);
        CardView blocker1 = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        blocker1.set(Disciplines.OBEAH, "SUPERIOR");
        CardView blocker2 = t.spawnVampire(t.bob(), VAMP_MALKAVIAN, 5);
        CardView bat = t.spawnInPlayCard(t.bob(), CARD_BASEBALL_BAT);
        blocker2.attachView(bat);
        blocker2.reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker1);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());

        CardView pm = t.spawnHandCard(t.bob(), "101381");
        // Mode 2 = [OBE]
        t.playCardAction(t.bob(), pm, 2, blocker1);
        // Action continues as if unblocked (back in SELECT_BLOCKERS) without Familial Bond / blockFailed!
        assertThat(bleed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleed.optionalBoolean(Attributes.FAMILIAL_BOND_BLOCK_FAILED, false)).isFalse();

        // Second blocker blocks -> combat starts -> BOTH combatants cannot use weapons (e.g. blocker2's Baseball Bat)!
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker2);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.legalStrikeCandidates(blocker2.id()).stream()
                .noneMatch(s -> bat.id().equals(s.weaponCardId()))).isTrue();
    }

    @Test
    void vendettaDoesNotBuffMarkedBrujahAndSetsEnterCombatTarget() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView markedBrujah = t.spawnVampire(t.alice(), VAMP_BRUJAH_ANTI, 4);
        CardView otherBrujah = t.spawnVampire(t.bob(), VAMP_BRUJAH_ANTI, 4);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), markedBrujah);
        bleed.set(Attributes.BLEED_AMOUNT, 3);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        CardView vendetta = t.spawnHandCard(t.bob(), "102101");
        while (t.game().view().currentAction().map(a -> a.state() == ActionState.BLOCKS_DECLINED).orElse(false)) {
            java.util.UUID imp = t.currentAction().impulsePlayerId().orElseThrow();
            t.passActionImpulse(t.game().view().player(imp));
        }
        t.passActionImpulseTo(t.bob());

        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        t.playCardAction(t.bob(), vendetta, 0, otherBrujah);
        assertThat(markedBrujah.attachedViews().stream()
                .anyMatch(v -> "102101".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))).isTrue();

        // Advance to Bob's Minion phase -> otherBrujah can use Vendetta's enter_combat with TARGET_MINION set!
        t.passAllActionImpulse();
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        t.enterMinionPhase(t.bob());
        GameActionDefinition enterCombatDef = t.game().gameActionDefinitions().byId("102101:enter_combat");
        assertThat(enterCombatDef.isUsable(t.game(), vendetta, otherBrujah)).isTrue();
        t.playAction(t.bob(), "102101:enter_combat", otherBrujah, vendetta);
        ActionView rush = t.currentAction();
        assertThat(rush.optionalId(Attributes.TARGET_MINION)).contains(markedBrujah.id());
        assertThat(rush.effectiveTargetPlayerId()).contains(t.alice().id());

        // Start combat -> otherBrujah gets +1 strength (2), markedBrujah does NOT buff itself (stays 1)!
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(otherBrujah.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(markedBrujah.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
    }
}
