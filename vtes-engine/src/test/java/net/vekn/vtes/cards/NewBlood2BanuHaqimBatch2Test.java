package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for New Blood II (NB2) — Banu Haqim (NB2:PBH) Batch 3b cards:
 * Alamut (100037), The Black Throne (100172), The Khabar: Community (101042),
 * Yoruba Shrine (102201), and Archon (100084).
 */
class NewBlood2BanuHaqimBatch2Test {

    // Kassandra Tassaki (G6): Banu Haqim, Cap 6, Camarilla Prince
    private static final String KASSANDRA = "201604";
    // Alexa Draper (G6): Ventrue, Cap 8, Camarilla Prince
    private static final String ALEXA = "201529";
    // Atiena (G6): Brujah, Cap 6, Anarch Baron
    private static final String ATIENA = "201579";
    // Sarah Cobbler (G1): Tremere, Cap 4, Camarilla
    private static final String SARAH = "201238";
    // Kine Resources Contested (Political Action)
    private static final String KINE_RESOURCES = "101056";
    // Priority Contract (Master Contract)
    private static final String PRIORITY_CONTRACT = "101487";
    // Bum's Rush (Directed Enter Combat Action)
    private static final String BUMS_RUSH = "100266";

    @Test
    void allBanuHaqimBatch3bCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("100037", "100172", "101042", "102201", "100084")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void alamutCollectsBleedPoolLossAndBurnsCountersForMinionVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.alice(), ALEXA, 8);
        CardView alamut = t.spawnHandCard(t.alice(), "100037");
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        int alicePool = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), alamut);
        assertThat(alamut.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(alicePool - 1);

        // Banu Haqim Kassandra bleeds Bob for 3 -> Alamut gains 3 counters
        t.enterMinionPhase(t.alice());
        kassandra.set(Attributes.BLEED_AMOUNT, 3);
        t.declareBleed(t.alice(), kassandra);
        t.resolveCurrentActionUnblocked();
        assertThat(alamut.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Non-Banu Haqim Alexa bleeds Bob -> Alamut stays at 3 counters
        t.declareBleed(t.alice(), alexa);
        t.resolveCurrentActionUnblocked();
        assertThat(alamut.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Polling step: burn 2 counters from Alamut to give Kassandra +2 votes (2 -> 4)
        kassandra.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), krc, 0, kassandra);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + ":1," + t.bob().id() + ":3");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        assertThat(ref.totalVotesForMinion(kassandra)).isEqualTo(2);
        t.playAction(t.alice(), "100037:votes", t.alice(), alamut,
                Arg.of(Attributes.TARGET_MINION, kassandra.id()),
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(alamut.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(kassandra)).isEqualTo(4);
    }

    @Test
    void theBlackThroneLocksForTwoVotesAndLocksForPoolWhenContractTargetLeavesReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView atiena = t.spawnVampire(t.bob(), ATIENA, 6);
        CardView throne = t.spawnHandCard(t.alice(), "100172");
        CardView contract = t.spawnHandCard(t.alice(), PRIORITY_CONTRACT);
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), throne);
        assertThat(throne.region()).isEqualTo(Region.IN_PLAY);

        // Part A: lock during polling for +2 votes to controller
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), krc, 0, kassandra);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + ":1," + t.bob().id() + ":3");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        t.playAction(t.alice(), "100172:votes", t.alice(), throne);
        assertThat(throne.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForPlayer(t.alice())).isEqualTo(2);
        t.resolveReferendumFor(t.alice(), kassandra);

        // Part B: unlock Throne, attach Priority Contract (hunter = Kassandra) to Bob's Atiena,
        // send Atiena to torpor -> Priority Contract burns (+3 pool) & arms The Black Throne -> lock for +1 pool
        throne.set(Attributes.LOCKED, false);
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), contract,
                Arg.of(Attributes.TARGET_MINION_2, kassandra.id()),
                Arg.of(Attributes.TARGET_MINION, atiena.id()));
        assertThat(contract.region()).isEqualTo(Region.IN_PLAY);

        int alicePoolBeforeLeave = t.alice().pool();
        t.game().queue().push(Events.changeMinionRegion(
                atiena.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();
        // Priority Contract (101487): optional "You may burn this card to gain 3 pool" prompt
        t.provideArg(t.alice(), Attributes.OPTION, "BURN");

        // Priority Contract burned & gave +3 pool; The Black Throne is armed and still unlocked (optional)
        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeLeave + 3);
        assertThat(throne.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(throne.optionalBoolean(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED, false)).isTrue();

        // Alice optionally locks The Black Throne for +1 pool
        t.playAction(t.alice(), "100172:contract_pool", t.alice(), throne);
        assertThat(throne.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeLeave + 4);
    }

    @Test
    void theKhabarCommunityGrantsBanuHaqimBleedStealthAndTremereBurnStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.alice(), ALEXA, 8);
        CardView sarah = t.spawnVampire(t.bob(), SARAH, 4); // Tremere
        CardView community = t.spawnHandCard(t.alice(), "101042");

        int alicePool = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), community);
        assertThat(community.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(alicePool - 2);

        // Banu Haqim gets +1 stealth when bleeding; non-Banu Haqim gets 0
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), kassandra);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        t.declareBleed(t.alice(), alexa);
        assertThat(t.currentAction().stealth()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Tremere burns The Khabar: Community at +1 stealth
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101042:burn", sarah, community);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(community.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void yorubaShrineFailsDirectedActionAsAnnouncedAndFailsReferendumInPolling() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView shrine = t.spawnHandCard(t.alice(), "102201");
        CardView bumsRush = t.spawnHandCard(t.bob(), BUMS_RUSH);
        CardView archon = t.spawnHandCard(t.bob(), "100084");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), shrine);
        assertThat(shrine.region()).isEqualTo(Region.IN_PLAY);

        // Part A: Directed action (Bum's Rush) targeting Alice's ready Banu Haqim Kassandra
        t.enterMinionPhase(t.bob());
        t.playCardAction(t.bob(), bumsRush, 0, alexa, Arg.of(Attributes.TARGET_MINION, kassandra.id()));
        ActionView rush = t.currentAction();
        assertThat(rush.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        // Acting player Bob gets first impulse (ruling [LSJ 20081105]), then passes to Alice
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "102201:fail_action", t.alice(), shrine);

        assertThat(shrine.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(alexa.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Finish POST_ACTION window cleanly; NO combat started
        t.passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();

        // Part B: Referendum (Archon) choosing Alice's ready Banu Haqim Kassandra in terms
        shrine.set(Attributes.LOCKED, false);
        t.playCardAction(t.bob(), archon, 0, alexa);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.bob(), Attributes.TARGET_MINION, kassandra.id());
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Bob passes polling impulse to Alice before any votes are cast
        t.passReferendumImpulse(t.bob());
        t.playAction(t.alice(), "102201:fail_referendum", t.alice(), shrine);

        assertThat(shrine.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(alexa.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Finish post-referendum/post-action cleanup
        while (t.game().view().currentReferendum().isPresent()) {
            var imp = t.game().view().currentReferendum().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passReferendumImpulse(t.player(imp));
        }
        t.passAllActionImpulse();
        // Archon failed (burned to ash heap, NOT attached to Kassandra and NOT returned to hand)
        assertThat(archon.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(kassandra.attachedViews()).doesNotContain(archon);
    }

    @Test
    void archonAttachesGrantsEnterCombatBurnsBlockerBloodPreventsBloodHuntAndBurnsByReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView sarahZero = t.spawnVampire(t.bob(), SARAH, 0); // 0 blood blocker per ruling [LSJ 19970707]
        CardView archon = t.spawnHandCard(t.alice(), "100084");

        // Prince Kassandra calls Archon choosing Kassandra
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), archon, 0, kassandra);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, kassandra.id());
        t.resolveReferendumFor(t.alice(), kassandra);

        assertThat(archon.region()).isEqualTo(Region.IN_PLAY);
        assertThat(archon.attachedToId()).contains(kassandra.id());

        // Host uses Archon: Enter Combat (+1 stealth directed action) targeting Alexa
        kassandra.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100084:enter_combat", kassandra, archon,
                Arg.of(Attributes.TARGET_MINION, alexa.id()));
        ActionView enterCombat = t.currentAction();
        assertThat(enterCombat.stealth()).isEqualTo(1);

        // 0-blood vampire Sarah CAN still attempt to block (burns what she can = 0, stays at 0 blood)
        t.passActionImpulseTo(t.bob()); // pass AS_ANNOUNCED + MODIFY_ACTION to SELECT_BLOCKERS
        // Ensure we are in SELECT_BLOCKERS with Bob holding impulse
        while (enterCombat.state() != ActionState.SELECT_BLOCKERS
                || !enterCombat.impulsePlayerId().map(t.bob().id()::equals).orElse(false)) {
            t.passActionImpulse(t.player(enterCombat.impulsePlayerId().orElseThrow()));
        }
        enterCombat.declareBlock(t.bob().id(), sarahZero.id());
        assertThat(sarahZero.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        // Sarah fails to block (0 < 1 stealth)
        t.ceaseBlock(t.bob());

        // Alexa (8 blood) attempts to block -> burns 1 blood immediately (8 -> 7)
        t.passActionImpulseTo(t.bob());
        enterCombat.declareBlock(t.bob().id(), alexa.id());
        assertThat(alexa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        // Alexa fails to block (0 < 1) -> unblocked enter combat starts combat vs Alexa
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.resolveHandStrikeCombat();

        // Blood hunts cannot be called on the Archon host (diablerie resolves with no Blood Hunt referendum)
        CardView victim = t.spawnTorporVampire(t.bob(), ATIENA, 1);
        kassandra.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, kassandra, null,
                Arg.of(Attributes.TARGET_MINION, victim.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(victim.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentReferendum()).isEmpty();

        // Camarilla vampire Alexa calls Archon: Burn Referendum (+1 stealth political action)
        sarahZero.set(Attributes.BLOOD, 1); // avoid mandatory hunt in Bob's minion phase
        alexa.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "100084:burn_referendum", alexa, archon);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.bob(), alexa);

        assertThat(archon.region()).isEqualTo(Region.ASH_HEAP);
    }
}
