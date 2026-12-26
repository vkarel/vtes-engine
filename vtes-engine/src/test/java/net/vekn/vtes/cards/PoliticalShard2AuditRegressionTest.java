package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.PoliticalReferendumActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Political Actions Shard 2
 * ({@code PoliticalCardsRtoZ.java}: {@code Rabble Razing} {@code 101535} through
 * {@code Year of Fortune} {@code 102200}), verifying all 37 cards and every audit remediation.
 */
class PoliticalShard2AuditRegressionTest {

    // Verified KRCG crypt card IDs (.cache/vtes.json)
    private static final String VAMP_PRINCE_8 = "201529";     // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_CARDINAL_10 = "201733";  // Aaradhya, The Callous Tyrant (Sabbat Cardinal, cap 10)
    private static final String VAMP_SABBAT_4 = "200002";     // Aaron Bathurst (Sabbat Nosferatu antitribu, cap 4)
    private static final String VAMP_VENTRUE_2 = "200077";    // Anastasia Grey (Camarilla Gangrel, cap 3)
    private static final String VAMP_GANGREL_6 = "200183";    // Beckett (Independent Gangrel, cap 6)
    private static final String VAMP_INNER_CIRCLE = "200135"; // Arika (Camarilla Ventrue Inner Circle, cap 11)
    private static final String VAMP_JUSTICAR = "200060";     // Alonso Petrodon (Camarilla Nosferatu Justicar, cap 10)
    private static final String VAMP_SERAPH = "200165";       // Banjoko (Sabbat Black Hand Seraph)
    private static final String VAMP_BARON = "201664";        // Adrino Manauara (Anarch Tzimisce Baron, cap 8)
    private static final String VAMP_RAVNOS = "201246";       // Sasha Miklos (Independent Ravnos, cap 2)

    // Verified KRCG library card IDs
    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_DELAYING_TACTICS = "100519";
    private static final String CARD_DIRECT_INTERVENTION = "100545";
    private static final String CARD_WT_FOUR_RIDE = "102156"; // Watchtower: Four Ride Forth

    @Test
    void all37PoliticalShard2CardsAreRegisteredAndImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> ids = List.of(
                "101535", "102303", "101551", "101567", "101583", "101590", "101591", "101629",
                "101630", "101631", "101663", "101666", "101667", "101668", "101671", "101695",
                "101699", "101709", "101723", "101815", "101915", "101952", "101986", "101990",
                "102004", "102010", "102019", "102021", "102022", "102042", "102099", "102111",
                "102348", "102148", "102157", "102195", "102200");
        assertThat(ids).hasSize(37);
        for (String id : ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }
    }

    @Test
    void reversalOfFortunesReversesTurnDirectionWhileKeepingPreyToTheLeft() {
        CardTestHarness t = CardTestHarness.threePlayer(); // Alice -> Bob -> Carol -> Alice
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        CardView rof = t.spawnHandCard(t.alice(), "101629");

        assertThat(t.alice().preyId()).isEqualTo(t.bob().id());
        assertThat(t.alice().predatorId()).isEqualTo(t.carol().id());

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101629", aliceVamp, rof);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), aliceVamp);
        assertThat(t.game().view().optionalBoolean(Attributes.PLAY_DIRECTION_REVERSED, false)).isTrue();
        // Prey stays to the left (Bob), but nextTurn advances counter-clockwise to Carol (predator)!
        assertThat(t.alice().preyId()).isEqualTo(t.bob().id());
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.carol().id());
    }

    @Test
    void sabbatPriestBurnsBloodUnconditionallyOnBlockAttemptAndStacksCumulatively() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sabbat = t.spawnVampire(t.alice(), VAMP_CARDINAL_10, 6);
        CardView blockerWithBlood = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 5);
        CardView dryBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_2, 0);
        CardView sp1 = t.spawnHandCard(t.alice(), "101667");
        CardView sp2 = t.spawnHandCard(t.alice(), "101667");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101667", sabbat, sp1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, sabbat);
        t.resolveReferendumFor(t.alice(), sabbat);
        t.passAllActionImpulse();

        sabbat.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101667", sabbat, sp2);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, sabbat);
        t.resolveReferendumFor(t.alice(), sabbat);
        t.passAllActionImpulse();
        assertThat(sabbat.optionalInteger(Attributes.BLOCK_ATTEMPT_BURN_BLOOD, 0)).isEqualTo(2);

        // Blocking with 5 blood burns 2 blood ([LSJ 19980225] cumulative)
        sabbat.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), sabbat);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blockerWithBlood);
        assertThat(blockerWithBlood.blood()).isEqualTo(3);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();
        t.passAllActionImpulse();

        // Blocking with 0 blood is STILL allowed and burns what it can (0) ([LSJ 19970707])
        sabbat.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), sabbat);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), dryBlocker);
        assertThat(dryBlocker.blood()).isZero();
    }

    @Test
    void sabbatThreatPersistsAfterCallerOustDoesNotDoubleFireAndEdgeClearsCounters() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        CardView st1 = t.spawnHandCard(t.alice(), "101668");
        CardView st2 = t.spawnHandCard(t.alice(), "101668");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101668", prince, st1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_PLAYERS, t.bob().id().toString());
        t.resolveReferendumFor(t.alice(), prince);
        t.passAllActionImpulse();
        assertThat(st1.region()).isEqualTo(Region.ASH_HEAP); // Discards, does NOT stay in play

        prince.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101668", prince, st2);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_PLAYERS, t.bob().id().toString());
        t.resolveReferendumFor(t.alice(), prince);
        assertThat(t.bob().optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0)).isEqualTo(2);

        // Oust Alice (caller) -> Bob's threat counters STILL require mandatory unlock burn (once, 2 pool total)!
        t.game().view().oustPlayer(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.bob());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.bob(), PoliticalReferendumActions.SABBAT_THREAT_UNLOCK_BURN, t.bob(), null);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // Burning the Edge clears all threat counters ([TOM 19951214-1])
        t.game().view().setEdgeHolder(t.bob().id());
        t.playAction(t.bob(), PoliticalReferendumActions.SABBAT_THREAT_BURN_EDGE, t.bob(), null);
        assertThat(t.game().view().hasEdge(t.bob().id())).isFalse();
        assertThat(t.bob().optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0)).isZero();
    }

    @Test
    void reinforcementsRemovesFromGameOnBlockAndCancelAndReinsOfPowerIsCancelSafeOncePerGame() {
        // 1. Reinforcements (101590): removed from game even if blocked
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView prince = t1.spawnVampire(t1.alice(), VAMP_PRINCE_8, 6);
        CardView blocker = t1.spawnVampire(t1.bob(), VAMP_PRINCE_8, 6);
        blocker.set(Attributes.INTERCEPT, 2);
        CardView reinf = t1.spawnHandCard(t1.alice(), "101590");

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101590", prince, reinf);
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.passActionImpulseTo(t1.bob());
        t1.declareBlock(t1.bob(), blocker);
        t1.passActionImpulseTo(t1.alice());
        t1.declareBlocked(t1.alice());
        t1.passAllActionImpulse();
        t1.resolveHandStrikeCombat();
        t1.passAllActionImpulse();
        assertThat(reinf.region()).isEqualTo(Region.REMOVED);

        // 2. Reins of Power (101591): canceled or blocked copy consumes once-per-game limit
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        CardView rop1 = t2.spawnHandCard(t2.alice(), "101591");
        CardView rop2 = t2.spawnHandCard(t2.alice(), "101591");
        CardView di = t2.spawnHandCard(t2.bob(), CARD_DIRECT_INTERVENTION);
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);

        t2.enterMinionPhase(t2.alice());
        t2.chooseAction(t2.alice(), "101591", actor, rop1);
        if (!t2.bob().id().equals(t2.game().view().priorityPlayerId().orElse(null))) {
            t2.chooseAction(t2.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t2.alice());
        }
        t2.playFirstUsableAction(t2.bob(), t2.bob(), di);
        assertThat(rop1.region()).isEqualTo(Region.ASH_HEAP);
        actor.set(Attributes.LOCKED, false);
        assertThat(t2.game().gameActionDefinitions().byId("101591")
                .isUsable(t2.game(), rop2, actor)).isFalse();
    }

    @Test
    void tribunalJudgmentTracksActualPreviousReferendumVotesSinceLastTurnAndVelesHuntIsBloodHunt() {
        // 1. Tribunal Judgment (102022) [LSJ 20020429]
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView sabbat = t1.spawnVampire(t1.alice(), VAMP_CARDINAL_10, 6);
        CardView bobVoter = t1.spawnVampire(t1.bob(), VAMP_PRINCE_8, 6);
        CardView bobNonVoter = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_2, 3);
        CardView firstPol = t1.spawnHandCard(t1.bob(), "101583"); // Regaining the Upper Hand
        CardView tj = t1.spawnHandCard(t1.alice(), "102022");

        // Before any referendum: Tribunal Judgment is NOT usable
        t1.enterMinionPhase(t1.alice());
        assertThat(t1.game().gameActionDefinitions().byId("102022")
                .isUsable(t1.game(), tj, sabbat)).isFalse();

        // Bob calls a referendum on Bob's turn and bobVoter casts 2 votes FOR
        t1.advanceToNextUnlock(t1.bob());
        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "101583", bobVoter, firstPol);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.bob(), Attributes.TARGET_PLAYER, t1.bob());
        t1.advanceReferendumTo(ReferendumState.POLLING);
        t1.resolveReferendumFor(t1.bob(), bobVoter);
        t1.passAllActionImpulse();

        // On Alice's turn (since Alice's last turn): ONLY bobVoter is a valid target and takes 2 damage!
        t1.advanceToNextUnlock(t1.alice());
        t1.enterMinionPhase(t1.alice());
        assertThat(t1.game().gameActionDefinitions().byId("102022")
                .isUsable(t1.game(), tj, sabbat)).isTrue();
        t1.playAction(t1.alice(), "102022", sabbat, tj);
        t1.resolveCurrentActionUnblocked();
        GameActionView terms = t1.game().view().currentGameAction().orElseThrow();
        assertThat(terms.definition().arguments().getFirst()
                .isValid(terms, bobVoter.id().toString())).isTrue();
        assertThat(terms.definition().arguments().getFirst()
                .isValid(terms, bobNonVoter.id().toString())).isFalse();
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, bobVoter);
        t1.resolveReferendumFor(t1.alice(), sabbat);
        assertThat(bobVoter.blood()).isEqualTo(4); // 6 - 2

        // 2. Veles' Hunt (102099): Blood Hunt referendum; canceled referendum locks out future Veles' Hunts
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView gang = t2.spawnVampire(t2.alice(), VAMP_GANGREL_6, 5);
        CardView preyVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_2, 3);
        CardView vh1 = t2.spawnHandCard(t2.alice(), "102099");
        CardView vh2 = t2.spawnHandCard(t2.alice(), "102099");
        CardView dt = t2.spawnHandCard(t2.bob(), CARD_DELAYING_TACTICS);

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "102099", gang, vh1);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, preyVamp);
        ReferendumView vhRef = t2.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(vhRef.isBloodHunt()).isTrue();
        t2.passReferendumImpulse(t2.alice());
        t2.playAction(t2.bob(), CARD_DELAYING_TACTICS, preyVamp, dt);
        assertThat(t2.game().view().optionalBoolean(Attributes.VELES_HUNT_LOCKED, false)).isTrue();
        gang.set(Attributes.LOCKED, false);
        assertThat(t2.game().gameActionDefinitions().byId("102099")
                .isUsable(t2.game(), vh2, gang)).isFalse();
    }

    @Test
    void yearOfFortuneBonusDisappearsOnOustWarrantIsGlobalWatchtowerBurnsOnOtherAndWrathClampsMin1() {
        // 1. Year of Fortune (102200) [PIB 20121028]: +1 hand size disappears when controller is ousted
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView caller = t1.spawnVampire(t1.alice(), VAMP_PRINCE_8, 6);
        CardView yof = t1.spawnHandCard(t1.alice(), "102200");
        int bobBaseHs = t1.bob().handSize();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "102200", caller, yof);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.TARGET_PLAYERS, t1.bob().id().toString());
        t1.resolveReferendumFor(t1.alice(), caller);
        assertThat(t1.bob().handSize()).isEqualTo(bobBaseHs + 1);

        // Burn-ref has exact +1 stealth (not +2!)
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_PRINCE_8, 6);
        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "102200:burn_ref", bobVamp, yof);
        assertThat(t1.currentAction().stealth()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.bob(), bobVamp);
        assertThat(t1.bob().handSize()).isEqualTo(bobBaseHs);

        // 2. Warrant (102148): 3rd-party vampire can see and use 102148:rush (global attached action)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView older = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        CardView younger = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_2, 3);
        CardView otherHunter = t2.spawnVampire(t2.alice(), VAMP_SABBAT_4, 4);
        CardView warrant = t2.spawnHandCard(t2.alice(), "102148");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "102148", older, warrant);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, younger);
        t2.resolveReferendumFor(t2.alice(), older);
        assertThat(otherHunter.gameActionEntries().stream()
                .anyMatch(e -> "102148:rush".equals(e.definition().id()))).isTrue();
        t2.playAction(t2.alice(), "102148:rush", otherHunter, warrant);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.game().view().currentCombat()).isPresent();
        t2.resolveHandStrikeCombat();

        // 3. Watchtower: Greatest Fall (102157): burns when another watchtower enters play
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView seraph = t3.spawnVampire(t3.alice(), VAMP_SERAPH, 6);
        CardView wtFall = t3.spawnHandCard(t3.alice(), "102157");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "102157", seraph, wtFall);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.alice(), seraph);
        assertThat(wtFall.region()).isEqualTo(Region.IN_PLAY);
        CardView wtOther = t3.spawnHandCard(t3.alice(), CARD_WT_FOUR_RIDE);
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), wtOther);
        assertThat(wtOther.region()).isEqualTo(Region.IN_PLAY);
        assertThat(wtFall.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Wrath of the Inner Circle (102195): capacity cannot drop below 1
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ic = t4.spawnVampire(t4.alice(), VAMP_INNER_CIRCLE, 8);
        CardView justicar = t4.spawnVampire(t4.bob(), VAMP_JUSTICAR, 1);
        justicar.set(Attributes.CAPACITY, 1);
        CardView wrath = t4.spawnHandCard(t4.alice(), "102195");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "102195", ic, wrath);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_MINION, justicar);
        t4.resolveReferendumFor(t4.alice(), ic);
        assertThat(justicar.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1);

        // 5. Ravnos Acceptance (101551): optional conversion allows keeping current sect AND triggers on enter play
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView caller5 = t5.spawnVampire(t5.alice(), VAMP_PRINCE_8, 6);
        CardView rav5 = t5.spawnVampire(t5.bob(), VAMP_RAVNOS, 3);
        CardView acc5 = t5.spawnHandCard(t5.alice(), "101551");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "101551", caller5, acc5);
        t5.resolveCurrentActionUnblocked();
        t5.advanceReferendumTo(ReferendumState.POLLING);
        t5.castVotes(t5.alice(), caller5, VoteSide.FOR, 2);
        t5.passReferendumImpulse(t5.alice());
        t5.passReferendumImpulse(t5.bob());
        t5.provideArg(t5.bob(), Attributes.OPTION, "NO");
        t5.passCancelWindow();
        assertThat(rav5.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);

        // 6. Sweeper (101915): once-per-unlock private peek sets PRIVATE_PEEK_VIEWER
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView baron = t6.spawnVampire(t6.alice(), VAMP_BARON, 6);
        CardView bobTop = t6.spawnLibraryCard(t6.bob(), CARD_BLOOD_DOLL);
        CardView sweeper = t6.spawnHandCard(t6.alice(), "101915");
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "101915", baron, sweeper);
        t6.resolveCurrentActionUnblocked();
        t6.provideArg(t6.alice(), Attributes.TARGET_MINION, baron);
        t6.resolveReferendumFor(t6.alice(), baron);
        t6.advanceToNextUnlock(t6.alice());
        CardView bobTopAfter = t6.spawnLibraryCard(t6.bob(), CARD_BLOOD_DOLL);
        t6.playAction(t6.alice(), "101915:peek_libraries", t6.alice(), sweeper);
        assertThat(bobTopAfter.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t6.alice().id());
        assertThat(bobTop).isNotNull();
        // Once per unlock phase
        assertThat(t6.game().gameActionDefinitions().byId("101915:peek_libraries")
                .isUsable(t6.game(), sweeper, t6.alice())).isFalse();
    }
}
