package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 25 — the final 15 {@code Action Modifier / Reaction} cards:
 * <ul>
 *   <li>{@code 100034} — Akunanse Kholo</li>
 *   <li>{@code 100828} — Gift of Sleep</li>
 *   <li>{@code 100874} — Guruhi Kholo</li>
 *   <li>{@code 100878} — Hall of Hades' Court</li>
 *   <li>{@code 100927} — High Orun</li>
 *   <li>{@code 101011} — Ishtarri Kholo</li>
 *   <li>{@code 101141} — Madrigal</li>
 *   <li>{@code 101230} — Mob Rule</li>
 *   <li>{@code 101332} — Osebo Kholo</li>
 *   <li>{@code 101494} — Promise of 1528</li>
 *   <li>{@code 101503} — Provision of the Silsila</li>
 *   <li>{@code 101998} — Touch of Clarity</li>
 *   <li>{@code 102070} — Unexpected Coalition</li>
 *   <li>{@code 102073} — Unholy Radiance</li>
 *   <li>{@code 102100} — Velvet Tongue</li>
 * </ul>
 */
class ModifierReactionWave25Test {

    private static final String VAMPIRE_IND = "200001";
    private static final String VAMPIRE_ANARCH = "200024";
    private static final String ALLY_CARLTON = "100298"; // Carlton Van Wyk (ally)

    @Test
    void shouldRegisterAllFifteenActionModifierReactionCardsAsImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : new String[]{
                "100034", "100828", "100874", "100878", "100927",
                "101011", "101141", "101230", "101332", "101494",
                "101503", "101998", "102070", "102073", "102100"}) {
            assertThat(t.cards().byId(id).isImplemented()).as("card %s", id).isTrue();
        }
    }

    @Test
    void shouldAttachKholoTitleForTwoVotesAndRelocateWhenHostLeavesReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView elder = t.spawnVampire(t.alice(), VAMPIRE_IND, 6);
        elder.set(Attributes.SECT, Sect.LAIBON);
        elder.set(Card.CLAN, "Akunanse");
        elder.set(Attributes.CAPACITY, 8);
        CardView younger = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        younger.set(Attributes.SECT, Sect.LAIBON);
        younger.set(Card.CLAN, "Akunanse");
        younger.set(Attributes.CAPACITY, 5);

        CardView krc = t.spawnHandCard(t.alice(), "101056");
        CardView kholo = t.spawnHandCard(t.alice(), "100034");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101056", elder, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        t.playAction(t.alice(), "100034:mod", elder, kholo);
        assertThat(kholo.region()).isEqualTo(Region.IN_PLAY);
        assertThat(elder.attachedViews()).contains(kholo);
        assertThat(elder.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.KHOLO);
        assertThat(ref.totalVotesForMinion(elder)).isEqualTo(2);

        // When elder moves to torpor via ChangeMinionRegionEvent, Akunanse Kholo relocates to younger
        t.game().queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                elder.id(), Region.TORPOR, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(younger.attachedViews()).contains(kholo);
        assertThat(younger.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.KHOLO);
    }

    @Test
    void shouldLockAllyAndEndActionWithoutCombatWithGiftOfSleep() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        actor.set(Disciplines.OBEAH, "INFERIOR");
        CardView ally = t.spawnAlly(t.bob(), ALLY_CARLTON, 4);
        CardView gift = t.spawnHandCard(t.alice(), "100828");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), ally);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);

        t.playAction(t.alice(), "100828:obe_mod", actor, gift);
        assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void shouldGrantVotesAndDoubleActingVotesWithHallOfHadesCourt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMPIRE_IND, 6);
        caller.set(Attributes.CAPACITY, 7);
        caller.set(Disciplines.DOMINATE, "INFERIOR");
        CardView helper = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 6);
        helper.set(Disciplines.TEMPORIS, "SUPERIOR");
        CardView krc = t.spawnHandCard(t.alice(), "101056");
        CardView hallDom = t.spawnHandCard(t.alice(), "100878");
        CardView hallTem = t.spawnHandCard(t.alice(), "100878");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101056", caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // [dom] +2 votes for caller (keeps primary ID "100878")
        t.playAction(t.alice(), "100878", caller, hallDom);
        assertThat(ref.totalVotesForMinion(caller)).isEqualTo(2);

        // [TEM] Multiplier by ready unlocked non-acting helper doubles caller's cast votes
        t.playAction(t.alice(), "100878:multiplier_mod", helper, hallTem);
        t.castVotes(t.alice(), caller, VoteSide.FOR, 2);
        // 1 inherent + 2 cast + 2 doubled = 5 effective FOR!
        assertThat(ref.effectiveVotesFor()).isEqualTo(5);
    }

    @Test
    void shouldReduceDisciplineCostAndExpandHandSizeWithHighOrunAndGrantVotesWithUnholyRadiance() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        laibon.set(Attributes.SECT, Sect.LAIBON);
        laibon.set(Disciplines.DOMINATE, "INFERIOR");
        for (int i = 0; i < 3; i++) {
            CardView orun = t.spawnInPlayCard(t.alice(), "101331");
            laibon.attachView(orun);
        }
        CardView highOrun = t.spawnHandCard(t.alice(), "100927");
        CardView conditioning = t.spawnHandCard(t.alice(), "100401"); // 1 blood [dom] modifier

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), laibon);
        int handSizeBefore = t.alice().optionalInteger(Attributes.HAND_SIZE, 7);
        t.playAction(t.alice(), "100927:mod", laibon, highOrun);
        assertThat(t.alice().optionalInteger(Attributes.HAND_SIZE, 7)).isEqualTo(handSizeBefore + 1);

        // Conditioning normally costs 1 blood, reduced to 0 blood by High Orun!
        t.playAction(t.alice(), "100401", laibon, conditioning);
        assertThat(laibon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().optionalInteger(Attributes.HAND_SIZE, 7)).isEqualTo(handSizeBefore);

        // Conditioning bled for 3 (> 2), so Orun burned 1 copy (3 -> 2). Re-attach a 3rd Orun for Unholy Radiance.
        CardView orunReplacement = t.spawnInPlayCard(t.alice(), "101331");
        laibon.attachView(orunReplacement);
        t.game().reconcile();

        // Unholy Radiance (102073): locked Laibon with 3+ Orun gains +4 votes during referendum (+1 from 3 Orun = 5)
        laibon.set(Attributes.LOCKED, false);
        CardView krc = t.spawnHandCard(t.alice(), "101056");
        CardView unholy = t.spawnHandCard(t.alice(), "102073");
        t.playAction(t.alice(), "101056", laibon, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.playAction(t.alice(), "102073:mod", laibon, unholy);
        assertThat(ref.totalVotesForMinion(laibon)).isEqualTo(5);
    }

    @Test
    void shouldGainAndBurnBloodOnAgreementAndOppositionWithMadrigalAndAllowBloodBurnWithMobRule() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMPIRE_IND, 3);
        caller.set(Attributes.CAPACITY, 8);
        caller.set(Disciplines.MELPOMINEE, "SUPERIOR");
        CardView opposer = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 4);
        opposer.set(Attributes.CAPACITY, 6);
        opposer.set(Attributes.TITLE, Title.PRINCE); // 2 votes

        CardView krc = t.spawnHandCard(t.alice(), "101056");
        CardView madrigal = t.spawnHandCard(t.alice(), "101141");
        CardView mobRule = t.spawnHandCard(t.alice(), "101230");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101056", caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Play Madrigal [MEL] before votes (+2 votes) and Mob Rule
        t.playAction(t.alice(), "101141:sup_mod", caller, madrigal);
        t.playAction(t.alice(), "101230:mod", caller, mobRule);
        // Caller (cap 8 > 7) burns 1 blood via Mob Rule for +2 votes => total 4 votes!
        t.playAction(t.alice(), StandardGameActions.MOB_RULE_BURN_BLOOD, caller, null,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "1"));
        assertThat(caller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(ref.totalVotesForMinion(caller)).isEqualTo(4);

        t.castVotes(t.alice(), caller, VoteSide.FOR, 4);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), opposer, VoteSide.AGAINST, 2);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());

        // Caller agreed with itself (+1 blood -> 3); opposer voted against (-1 blood -> 3)
        assertThat(caller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(opposer.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void shouldEndCamarillaCombatWithPromiseOf1528AndRefillBloodWithProvisionOfTheSilsila() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cam = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        cam.set(Attributes.SECT, Sect.CAMARILLA);
        CardView gio = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        gio.set(Card.CLAN, "Giovanni");
        CardView promise = t.spawnHandCard(t.bob(), "101494");

        // Promise of 1528: when Giovanni blocks Camarilla vampire and is about to enter combat
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), cam);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), gio);
        t.passActionImpulse(t.bob());
        t.currentAction().declareBlocked(t.alice().id());
        t.game().handleAllEvents();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);

        t.playAction(t.bob(), "101494:react_blocked", gio, promise);
        assertThat(gio.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();

        // Provision of the Silsila (101503): Banu Haqim chosen on Priority Contract beats contracted vampire
        CardView banu = t.spawnVampire(t.alice(), VAMPIRE_IND, 2);
        banu.set(Card.CLAN, "Banu Haqim");
        banu.set(Attributes.CAPACITY, 7);
        CardView contracted = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 0);
        CardView contract = t.spawnInPlayCard(t.alice(), "101487");
        contract.set(Attributes.PRIORITY_CONTRACT_HUNTER, banu.id());
        contracted.attachView(contract);
        CardView provision = t.spawnHandCard(t.alice(), "101503");

        CombatView combat = t.startStandaloneCombat(banu, contracted);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(contracted.region()).isEqualTo(Region.TORPOR);
        // Priority Contract (101487): optional burn-for-3-pool prompt opened when target left ready
        t.provideArg(t.alice(), Attributes.OPTION, "DECLINE");
        t.playAction(t.alice(), "101503", banu, provision);
        assertThat(banu.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(provision.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldCancelDomCardWithTouchOfClarityVoidCoalitionOnOppositionAndBlockCorruptedWithVelvetTongue() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        actor.set(Disciplines.DOMINATE, "INFERIOR");
        CardView demVamp = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        demVamp.set(Disciplines.DEMENTATION, "SUPERIOR");

        // Touch of Clarity [DEM]: cancels Conditioning without locking demVamp and Conditioning costs 0 blood
        CardView cond = t.spawnHandCard(t.alice(), "100401");
        CardView touch = t.spawnHandCard(t.bob(), "101998");
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.chooseAction(t.alice(), "100401", actor, cond);
        t.playAction(t.bob(), "101998:sup", demVamp, touch);
        t.passCancelWindow();

        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // canceled before cost paid
        assertThat(demVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(demVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Unexpected Coalition (102070) + Velvet Tongue (102100) during a political referendum
        CardView brujah1 = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        brujah1.set(Card.CLAN, "Brujah antitribu");
        brujah1.set(Disciplines.SERPENTIS, "SUPERIOR");
        CardView brujah2 = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        brujah2.set(Card.CLAN, "Brujah antitribu");
        brujah2.set(Disciplines.SERPENTIS, "INFERIOR");
        CardView corruptedVoter = t.spawnVampire(t.bob(), VAMPIRE_IND, 5);
        corruptedVoter.set(Attributes.TITLE, Title.PRINCE); // 2 votes
        StandardGameActions.addCorruptionCounter(corruptedVoter, t.alice().id(), 1);

        CardView krc = t.spawnHandCard(t.alice(), "101056");
        CardView velvetSup = t.spawnHandCard(t.alice(), "102100");
        CardView coalition = t.spawnHandCard(t.alice(), "102070");
        CardView velvetInf = t.spawnHandCard(t.bob(), "102100");

        t.playAction(t.alice(), "101056", brujah1, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Velvet Tongue [SER] before votes: corruptedVoter cannot vote!
        t.playAction(t.alice(), "102100:sup_mod", brujah1, velvetSup);
        assertThat(ref.isMinionEligibleToVote(corruptedVoter)).isFalse();

        // Unexpected Coalition: both Brujah antitribu gain +1 vote
        t.playAction(t.alice(), "102070:mod", brujah1, coalition);
        assertThat(ref.totalVotesForMinion(brujah1)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(brujah2)).isEqualTo(1);

        // brujah1 votes FOR (1), brujah2 votes AGAINST (1) -> opposition breaks coalition!
        t.castVotes(t.alice(), brujah1, VoteSide.FOR, 1);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), brujah2, VoteSide.AGAINST, 1);

        // Velvet Tongue [ser] (Reaction by brujah2): put 1 corruption counter on brujah1 (who cast votes)
        t.playAction(t.bob(), "102100:inf_react", brujah2, velvetInf,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, brujah1.id().toString()));
        assertThat(StandardGameActions.totalCorruptionCounters(brujah1)).isEqualTo(1);

        // Resolve referendum: coalition bonus voided -> only 1 inherent FOR vs 0 AGAINST (passedBy = 1)
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        assertThat(ref.optionalInteger(Attributes.PASSED_BY, -1)).isEqualTo(1);
    }
}
