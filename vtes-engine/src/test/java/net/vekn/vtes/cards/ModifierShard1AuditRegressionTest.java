package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for Modifier Shard 1 ({@code ModifierCardsAtoG}, 101 cards),
 * verifying all 24 newly implemented stubs (Pass 1C) plus key Pass 1A/1B systemic and card audit fixes.
 */
class ModifierShard1AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_PRE_10 = "201733";         // Aaradhya (cap 10, Sabbat Cardinal, Ventrue, ANI DOM FOR POT PRE)
    private static final String VAMP_BH_8 = "200038";           // Al-Muntathir (cap 8, Black Hand, AUS FOR PRE TEM obf qui)
    private static final String VAMP_BRUJAH_ANTI_4 = "200046";  // Alessandro Garcia (cap 4, Brujah antitribu, pot pre pro)
    private static final String VAMP_BRUJAH_ANTI_7 = "200071";  // Amelia (cap 7, Sabbat Bishop, Brujah antitribu, CEL POT PRE)
    private static final String VAMP_VIS_7 = "200039";          // Alabastrom (cap 7, Anarch, Gargoyle, aus cel for POT VIS)
    private static final String VAMP_HARBINGER_6 = "200019";    // Agaitas (cap 6, Harbinger of Skulls, for AUS NEC)
    private static final String VAMP_LAIBON_6 = "200008";       // Abiku (cap 6, Laibon, Osebo, cel obt AUS POT)
    private static final String VAMP_MEL_PRE_5 = "200091";      // Angela Preston (cap 5, Camarilla, Daughter of Cacophony, for MEL PRE)
    private static final String VAMP_GURUHI_11 = "200448";      // Eze (cap 11, Laibon, Guruhi, ANI NEC POT PRE THA aus)
    private static final String VAMP_BARON_7 = "201576";        // Aline Gadeke (cap 7, Anarch Baron, Brujah, cel POT PRE)
    private static final String VAMP_ANARCH_6 = "201499";       // Zack North (cap 6, Anarch, ANI PRO for pot)
    private static final String VAMP_CAM_11 = "200011";         // Adana de Sforza (cap 11, Camarilla, Brujah, Inner Circle, aus CEL OBF POT PRE PRO)
    private static final String VAMP_CHI_7 = "200025";          // Aidan Lyle (cap 7, Camarilla, Tremere, dom AUS CHI THA)
    private static final String VAMP_GANGREL_ANTI_9 = "200034"; // Aksinya Daclau (cap 9, Sabbat, Gangrel antitribu)
    private static final String VAMP_GANGREL_ANTI_5 = "200047"; // Alex Camille (cap 5, Sabbat, Gangrel antitribu)
    private static final String VAMP_NOS_ANTI_4 = "200002";     // Aaron Bathurst (cap 4, Sabbat, Nosferatu antitribu, for obf pot)
    private static final String VAMP_VAL_AUS_6 = "200134";      // Ariel (cap 6, Sabbat, Salubri antitribu, AUS FOR VAL)
    private static final String VAMP_KIASYD_8 = "200127";       // The Arcadian (cap 8, Sabbat, Kiasyd)
    private static final String VAMP_YOUNG_2 = "200003";        // Aaron Duggan (cap 2, Sabbat, Lasombra, pot)
    private static final String VAMP_AUS_6 = "200314";          // Dancin' Dana (cap 6, Anarch, AUS CEL dom obf)
    private static final String VAMP_BB_TORRANCE = "200628";    // Ilse (cap 6, Blood Brother, Torrance Circle, POT SAN)
    private static final String VAMP_BB_CHICAGO = "200170";     // Barry (cap 5, Blood Brother, Chicago Circle, san)

    // Verified library helper cards
    private static final String CARD_AIRE_OF_ELATION = "100031"; // [pre] Action Modifier +1 bleed
    private static final String CARD_ENHANCED_SENSES = "100644"; // [aus] Reaction +1 intercept
    private static final String CARD_SPORT_BIKE = "101856";      // Equipment, +1 intercept
    private static final String CARD_BASTARD_SWORD = "100139";   // Non-unique melee weapon, 1 pool
    private static final String CARD_KRC = "101056";             // Kine Resources Contested (Political Action)
    private static final String CARD_MORTAL_ALLY = "100083";     // Arcanum Investigator (mortal ally, 2 life)
    private static final String CARD_AYE = "100120";             // Aye
    private static final String CARD_COND = "100401";            // Conditioning (dom)
    private static final String CARD_TORN_SIGNPOST = "101993";   // [pot] Combat

    private static String krcTerms(CardTestHarness t) {
        return t.alice().id() + ":1," + t.bob().id() + ":3";
    }

    private static CardView spawnAttached(CardTestHarness t, PlayerView owner, String cardId, CardView host) {
        CardView card = t.spawnInPlayCard(owner, cardId);
        host.attachView(card);
        t.game().reconcile();
        return card;
    }

    private static ReferendumView openKrcReferendum(CardTestHarness t, CardView caller, CardView krc) {
        t.playCardAction(t.alice(), krc, 0, caller);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, krcTerms(t));
        return t.currentReferendum();
    }

    private static void endCombatNow(CardTestHarness t, CombatView combat) {
        combat.enterEndOfCombat();
        t.game().handleAllEvents();
        if (t.game().view().currentCombat().isPresent()) {
            t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        }
    }

    // =========================================================================
    // Pass 1C: All 24 Newly Implemented Stubs
    // =========================================================================

    @Test
    void approximationOfLoyaltyInferiorForbidsBlockAndSuperiorCancelsReactionAndForbidsMoreModifiers() {
        // [pre] as action is announced: chosen cap <= 6 vampire cannot block
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor = t1.spawnVampire(t1.alice(), VAMP_PRE_10, 6);
        CardView youngBlocker = t1.spawnVampire(t1.bob(), VAMP_YOUNG_2, 2);
        CardView aol = t1.spawnHandCard(t1.alice(), "100078");
        t1.enterMinionPhase(t1.alice());

        ActionView act1 = t1.declareBleed(t1.alice(), actor);
        t1.playCardAction(t1.alice(), aol, 0, actor, Arg.of(Attributes.TARGET_MINION, youngBlocker.id()));
        assertThat(act1.isBlockingForbidden(youngBlocker)).isTrue();
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // [PRE] cancel window: cancels reaction by cap <= 6 vampire and forbids further action modifiers
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_PRE_10, 6);
        CardView defender2 = t2.spawnVampire(t2.bob(), VAMP_AUS_6, 5);
        CardView aol2 = t2.spawnHandCard(t2.alice(), "100078");
        CardView cond2 = t2.spawnHandCard(t2.alice(), CARD_COND);
        CardView es = t2.spawnHandCard(t2.bob(), CARD_ENHANCED_SENSES);
        t2.enterMinionPhase(t2.alice());

        ActionView act2 = t2.declareBleed(t2.alice(), actor2);
        // Give action +1 stealth so Bob can legally play Enhanced Senses (+1 intercept)
        act2.set(Attributes.STEALTH, 1);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), defender2);
        // Bob plays Enhanced Senses -> opens CANCEL_WINDOW with priority on Alice
        t2.chooseAction(t2.bob(), es.card().gameActionIds().get(0), defender2, es);
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t2.playCardAction(t2.alice(), aol2, 1, actor2);
        t2.passCancelWindow();

        assertThat(act2.intercept()).isEqualTo(0);
        assertThat(act2.areActionModifiersForbidden()).isTrue();
        var condDef = t2.game().gameActionDefinitions().byId(cond2.card().gameActionIds().get(0));
        assertThat(condDef.isUsable(t2.game(), actor2)).isFalse();
    }

    @Test
    void artOfMemoryRemovesSelfFromGameAndRetrievesPlayedCardOnSuccess() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bh = t.spawnVampire(t.alice(), VAMP_BH_8, 6);
        CardView aom = t.spawnHandCard(t.alice(), "100097");
        CardView aire = t.spawnHandCard(t.alice(), CARD_AIRE_OF_ELATION);
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), bh);
        t.playCardAction(t.alice(), aom, 0, bh);
        assertThat(aom.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        t.playCardAction(t.alice(), aire, 0, bh);
        t.resolveCurrentActionUnblocked();

        // Follow-up retrieval prompt should be open for alice with Aire of Elation in ash heap
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.ART_OF_MEMORY_RETRIEVE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, aire.id());
        assertThat(aire.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(aom.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
    }

    @Test
    void auraOfInvincibilityAttachesOnPassGrantsVotesIncrementsAndTorporsOnFail() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView aura = t.spawnHandCard(t.alice(), "100112");
        CardView auraDup = t.spawnHandCard(t.alice(), "100112");
        CardView krc1 = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView krc2 = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        // 1st referendum passes -> attaches Aura with 1 counter
        ReferendumView ref1 = openKrcReferendum(t, caller, krc1);
        t.playCardAction(t.alice(), aura, 0, caller);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), caller, VoteSide.FOR, ref1.totalVotesForMinion(caller));
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob()); // resolve -> POST_REFERENDUM
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob()); // finish referendum
        t.passAllActionImpulse();

        assertThat(aura.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aura.attachedToId()).contains(caller.id());
        assertThat(aura.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // 2nd referendum fails -> Aura grants +1 vote, cannot play duplicate, and on fail Aura burns & caller goes to torpor
        caller.set(Attributes.LOCKED, false);
        CardView bigOpp = t.spawnVampire(t.bob(), VAMP_CAM_11, 8);
        ReferendumView ref2 = openKrcReferendum(t, caller, krc2);
        // Duplicate Aura of Invincibility is NOT usable while one is already attached
        var auraDef = t.game().gameActionDefinitions().byId(auraDup.card().gameActionIds().get(0));
        assertThat(auraDef.isUsable(t.game(), auraDup, caller)).isFalse();
        // Caller's votes include +1 from Aura counter (Cardinal 3 + Aura 1 = 4)
        assertThat(ref2.totalVotesForMinion(caller)).isEqualTo(4);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bigOpp, VoteSide.AGAINST, ref2.totalVotesForMinion(bigOpp));
        t.passReferendumImpulse(t.bob()).passReferendumImpulse(t.alice());

        assertThat(aura.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(caller.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void bearBaitingWinsCryptCompareCancelsCombatAndGrantsBleedBonusOrDamagesOnLoss() {
        // Case 1: Anarch wins crypt compare -> cancels combat, attaches Bear-Baiting (+2 bleed vs blocker controller)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView anarch = t1.spawnVampire(t1.alice(), VAMP_ANARCH_6, 5);
        CardView older = t1.spawnVampire(t1.bob(), VAMP_PRE_10, 6);
        CardView bb = t1.spawnHandCard(t1.alice(), "100144");
        t1.spawnCryptCard(t1.alice(), VAMP_PRE_10);
        t1.spawnCryptCard(t1.bob(), VAMP_YOUNG_2);
        t1.enterMinionPhase(t1.alice());

        t1.declareBleed(t1.alice(), anarch);
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), older).passActionImpulse(t1.bob());
        t1.declareBlocked(t1.alice()).passActionImpulse(t1.bob());
        t1.playCardAction(t1.alice(), bb, 0, anarch);
        t1.passAllActionImpulse();

        assertThat(t1.game().view().currentCombat()).isEmpty();
        assertThat(bb.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bb.attachedToId()).contains(anarch.id());

        // Subsequent bleed against Bob gets +2 bleed from Bear-Baiting
        anarch.set(Attributes.LOCKED, false);
        ActionView nextBleed = t1.declareBleed(t1.alice(), anarch);
        assertThat(nextBleed.bleedAmount()).isEqualTo(3);

        // Case 2: Anarch loses crypt compare -> takes 1 unpreventable environmental damage, combat occurs
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView anarch2 = t2.spawnVampire(t2.alice(), VAMP_ANARCH_6, 5);
        CardView older2 = t2.spawnVampire(t2.bob(), VAMP_PRE_10, 6);
        CardView bb2 = t2.spawnHandCard(t2.alice(), "100144");
        t2.spawnCryptCard(t2.alice(), VAMP_YOUNG_2);
        t2.spawnCryptCard(t2.bob(), VAMP_PRE_10);
        t2.enterMinionPhase(t2.alice());

        t2.declareBleed(t2.alice(), anarch2);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), older2).passActionImpulse(t2.bob());
        t2.declareBlocked(t2.alice()).passActionImpulse(t2.bob());
        t2.playCardAction(t2.alice(), bb2, 0, anarch2);
        t2.passAllActionImpulse();

        // 1 blood paid for card + 1 blood lost from unpreventable environmental damage = 3 blood remaining
        assertThat(anarch2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t2.game().view().currentCombat()).isPresent();
    }

    @Test
    void bloodBrotherAmbushCreatesTemporaryCombatAllyAndBurnsAfterCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView brujah = t.spawnVampire(t.alice(), VAMP_BRUJAH_ANTI_4, 4);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView bba = t.spawnHandCard(t.alice(), "100195");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), brujah);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());
        t.declareBlocked(t.alice()).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), bba, 0, brujah);

        // Combat begins immediately between the temporary ally (bba) and blocker
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.actingMinionId()).isEqualTo(bba.id());
        assertThat(combat.defendingMinionId()).isEqualTo(blocker.id());
        assertThat(bba.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(bba.optionalInteger(Attributes.STRENGTH, 0)).isEqualTo(2);
        assertThat(bba.optionalString(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES)).contains("pot");
        assertThat(bba.optionalInteger(Attributes.PLAY_AS_VAMPIRE_CAPACITY, 0)).isEqualTo(3);

        // Temporary ally has its 2R strike available and burns when combat ends
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // BEFORE_RANGE -> DETERMINE_RANGE
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> BEFORE_STRIKES
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> CHOOSE_STRIKES
        assertThat(combat.legalStrikeCandidates(bba.id()))
                .anyMatch(c -> StandardGameActions.BLOOD_BROTHER_AMBUSH_STRIKE.equals(c.strikeDefinitionId()));
        endCombatNow(t, combat);
        assertThat(bba.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void businessPressureInteractiveBiddingGrantsVotesPerPoolBurned() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView bp = t.spawnHandCard(t.alice(), "100274");
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, caller, krc);
        t.advanceReferendumTo(ReferendumState.POLLING);

        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        t.playCardAction(t.alice(), bp, 1, caller); // [PRE] +3 for Alice, +2 for Bob
        // Alice burns 2 pool (+6 votes), Bob burns 1 pool (+2 votes), Alice passes (0), Bob passes (0)
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");
        t.provideArg(t.bob(), Attributes.AMOUNT, "1");
        t.provideArg(t.alice(), Attributes.AMOUNT, "0");
        t.provideArg(t.bob(), Attributes.AMOUNT, "0");

        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(ref.availableVotesForPlayer(t.alice())).isEqualTo(6);
        assertThat(ref.availableVotesForPlayer(t.bob())).isEqualTo(2);
    }

    @Test
    void chevalDeBatailleBurnsBloodFromVampiresVotingAgainstRetroactively() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView voterAgainst = t.spawnVampire(t.bob(), VAMP_CAM_11, 5);
        CardView cdb = t.spawnHandCard(t.alice(), "100337");
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, caller, krc);
        t.advanceReferendumTo(ReferendumState.POLLING);
        // Bob votes against BEFORE Cheval de Bataille is played ([RTR 19951110])
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), voterAgainst, VoteSide.AGAINST, ref.totalVotesForMinion(voterAgainst));
        t.passReferendumImpulse(t.bob());
        // Alice now plays Cheval de Bataille and passes to tally
        t.playCardAction(t.alice(), cdb, 0, caller);
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());

        assertThat(voterAgainst.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void clanLoyaltyCancelsSameClanBlockWithoutLockingBlockerAndForbidsClanRestOfTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_BRUJAH_ANTI_4, 4);
        CardView sameClan1 = t.spawnVampire(t.bob(), VAMP_BRUJAH_ANTI_7, 4);
        CardView sameClan2 = t.spawnVampire(t.bob(), VAMP_BRUJAH_ANTI_4, 4);
        CardView cl = t.spawnHandCard(t.alice(), "100354");
        t.enterMinionPhase(t.alice());

        ActionView act = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), sameClan1).passActionImpulse(t.bob());
        t.declareBlocked(t.alice()).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), cl, 0, actor);

        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(sameClan1.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(act.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(act.isBlockingForbidden(sameClan1)).isTrue();
        assertThat(act.isBlockingForbidden(sameClan2)).isTrue();
    }

    @Test
    void conscriptedStatueInferiorDealsCloseEnvironmentalDamageAndSuperiorSpawnsPressAlly() {
        // [vis] 1 environmental damage during strike resolution at close range
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView vis = t1.spawnVampire(t1.alice(), VAMP_VIS_7, 6);
        CardView blocker1 = t1.spawnVampire(t1.bob(), VAMP_YOUNG_2, 4);
        CardView cs1 = t1.spawnHandCard(t1.alice(), "100412");
        t1.enterMinionPhase(t1.alice());

        t1.declareBleed(t1.alice(), vis);
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), blocker1).passActionImpulse(t1.bob());
        t1.declareBlocked(t1.alice()).passActionImpulse(t1.bob());
        t1.playCardAction(t1.alice(), cs1, 0, vis);
        t1.passAllActionImpulse();

        t1.passCombatImpulse(t1.alice()).passCombatImpulse(t1.bob()); // -> DETERMINE_RANGE
        t1.passCombatImpulse(t1.alice()).passCombatImpulse(t1.bob()); // -> BEFORE_STRIKES
        t1.passCombatImpulse(t1.alice()).passCombatImpulse(t1.bob()); // -> CHOOSE_STRIKES
        // Both strike: hand (vis 1 str, blocker 1 str) + 1 environmental damage from Conscripted Statue [vis]
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE).chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatImpulse(t1.alice()).passCombatImpulse(t1.bob()); // resolve damage
        // Blocker took 1 hand + 1 environmental = 2 damage (4 -> 2 blood)
        assertThat(blocker1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // [VIS] cancels resulting combat, puts card in play as 2 life / 2 strength ally with optional press
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vis2 = t2.spawnVampire(t2.alice(), VAMP_VIS_7, 6);
        CardView blocker2 = t2.spawnVampire(t2.bob(), VAMP_YOUNG_2, 4);
        CardView cs2 = t2.spawnHandCard(t2.alice(), "100412");
        t2.enterMinionPhase(t2.alice());

        t2.declareBleed(t2.alice(), vis2);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), blocker2).passActionImpulse(t2.bob());
        t2.declareBlocked(t2.alice()).passActionImpulse(t2.bob());
        t2.playCardAction(t2.alice(), cs2, 1, vis2);
        t2.passAllActionImpulse();

        CombatView combat2 = t2.game().view().currentCombat().orElseThrow();
        assertThat(combat2.actingMinionId()).isEqualTo(cs2.id());
        assertThat(cs2.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(cs2.optionalInteger(Attributes.STRENGTH, 0)).isEqualTo(2);
        endCombatNow(t2, combat2);
        assertThat(cs2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void crypticRiderAutoPassesNextReferendumCalledThisTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView oppVoter = t.spawnVampire(t.bob(), VAMP_CAM_11, 8);
        CardView cr = t.spawnHandCard(t.alice(), "100478");
        CardView krc1 = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView krc2 = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        // 1st referendum passes (Bob chooses not to vote)
        ReferendumView ref1 = openKrcReferendum(t, caller, krc1);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), caller, VoteSide.FOR, ref1.totalVotesForMinion(caller));
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob()); // -> POST_REFERENDUM
        // Play Cryptic Rider during POST_REFERENDUM
        t.playCardAction(t.alice(), cr, 0, caller);
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        t.passAllActionImpulse();

        // 2nd referendum this turn auto-passes immediately (skipping PRE_POLLING & POLLING per [LSJ 19980107])!
        caller.set(Attributes.LOCKED, false);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), CARD_KRC, caller, krc2);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + "=1," + t.bob().id() + "=3");
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(oppVoter).isNotNull();
    }

    @Test
    void dinOfTheDamnedSuppressesEquipmentInterceptAndTaxesInterceptReactions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView harb = t.spawnVampire(t.alice(), VAMP_HARBINGER_6, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_AUS_6, 5);
        CardView bike = spawnAttached(t, t.bob(), CARD_SPORT_BIKE, blocker);
        CardView es = t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES);
        CardView din = t.spawnHandCard(t.alice(), "100544");
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC); // undirected action
        t.enterMinionPhase(t.alice());

        // Not usable on directed bleed
        t.declareBleed(t.alice(), harb);
        var dinDef = t.game().gameActionDefinitions().byId(din.card().gameActionIds().get(0));
        assertThat(dinDef.isUsable(t.game(), harb)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Usable on undirected political action as announced
        harb.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), krc, 0, harb);
        ActionView act = t.game().view().currentAction().orElseThrow();
        t.playCardAction(t.alice(), din, 0, harb);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), blocker);

        // Sport Bike's +1 intercept is suppressed -> total intercept is 0 (not 1)
        assertThat(bike.region()).isEqualTo(Region.IN_PLAY);
        assertThat(act.intercept()).isEqualTo(0);

        // Playing Enhanced Senses (normally 0 blood) now costs 1 blood!
        t.playCardAction(t.bob(), es, 0, blocker);
        assertThat(blocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void disarmingPresenceLocksVotingVampiresExceptControllerAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView allyVoter = t.spawnVampire(t.alice(), VAMP_BRUJAH_ANTI_7, 5);
        CardView oppVoter = t.spawnVampire(t.bob(), VAMP_CAM_11, 5);
        CardView dp = t.spawnHandCard(t.alice(), "100550");
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, caller, krc);
        t.playCardAction(t.alice(), dp, 1, caller); // [PRE] do not lock your own vampires
        t.advanceReferendumTo(ReferendumState.POLLING);

        t.castVotes(t.alice(), allyVoter, VoteSide.FOR, ref.totalVotesForMinion(allyVoter));
        assertThat(allyVoter.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), oppVoter, VoteSide.AGAINST, ref.totalVotesForMinion(oppVoter));
        assertThat(oppVoter.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void duskWorkLocksThreeAyeToUnlockLaibonPostAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON_6, 5);
        CardView aye1 = spawnAttached(t, t.alice(), CARD_AYE, laibon);
        CardView aye2 = spawnAttached(t, t.alice(), CARD_AYE, laibon);
        CardView aye3 = spawnAttached(t, t.alice(), CARD_AYE, laibon);
        CardView dw = t.spawnHandCard(t.alice(), "100595");
        t.enterMinionPhase(t.alice());

        ActionView act = t.declareBleed(t.alice(), laibon);
        act.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        act.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        laibon.set(Attributes.LOCKED, true);
        t.playCardAction(t.alice(), dw, 0, laibon);

        assertThat(laibon.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(aye1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aye2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aye3.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void echoOfHarmoniesGrantsVotesAndRetainsPoliticalActionCardAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView helper = t.spawnVampire(t.alice(), VAMP_MEL_PRE_5, 5);
        CardView helper2 = t.spawnVampire(t.alice(), "200331", 5); // Delilah Monroe (MEL pre)
        helper.set(Attributes.LOCKED, true); // [LSJ 19980210]: playable by locked vampire
        CardView echo1 = t.spawnHandCard(t.alice(), "100608");
        CardView echo2 = t.spawnHandCard(t.alice(), "100608");
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, caller, krc);
        t.advanceReferendumTo(ReferendumState.POLLING);

        // [mel] non-acting locked vampire gets +2 votes
        t.playCardAction(t.alice(), echo1, 2, helper);
        assertThat(ref.totalVotesForMinion(helper)).isEqualTo(2);

        // Finish referendum -> POST_ACTION -> [MEL] by a different non-acting vampire ([ANK 20200515]) retains KRC face-down out-of-play
        t.castVotes(t.alice(), caller, VoteSide.FOR, ref.totalVotesForMinion(caller));
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        t.playCardAction(t.alice(), echo2, 3, helper2);

        assertThat(krc.region()).isEqualTo(Region.REMOVED);
        assertThat(krc.optionalBoolean(Attributes.ECHO_OF_HARMONIES_HELD, false)).isTrue();
        assertThat(krc.attachedToId()).contains(helper2.id());
        // Helper2 can play the retained KRC as if from hand
        t.passAllActionImpulse();
        helper2.set(Attributes.LOCKED, false);
        var krcDef = t.game().gameActionDefinitions().byId(krc.card().gameActionIds().get(0));
        assertThat(krcDef.isUsable(t.game(), krc, helper2)).isTrue();
    }

    @Test
    void edgeOfTheWorldRewardsGuruhiAfterGainingVictoryPoint() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView guruhi = t.spawnVampire(t.alice(), VAMP_GURUHI_11, 5);
        CardView eotw = t.spawnHandCard(t.alice(), "100613");
        t.bob().set(Attributes.POOL, 1);
        t.enterMinionPhase(t.alice());

        // Start an undirected action (e.g., Hunt) so ousting Bob doesn't cancel a bleed directed at Bob
        t.playAction(t.alice(), StandardGameActions.HUNT, guruhi, guruhi);
        ActionView act = t.currentAction();
        t.game().view().oustPlayer(t.bob());
        assertThat(act.hasPlayerGainedVp(t.alice().id())).isTrue();

        guruhi.set(Attributes.LOCKED, true);
        int poolBefore = t.alice().pool();
        t.playCardAction(t.alice(), eotw, 0, guruhi);

        assertThat(t.alice().pool()).isEqualTo(poolBefore + 4);
        assertThat(guruhi.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(guruhi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(11);
    }

    @Test
    void emissaryLocksAnarchForVotesAndOlderCamarillaCanCancel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView baron = t.spawnVampire(t.alice(), VAMP_BARON_7, 5);
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH_6, 5);
        CardView olderCam = t.spawnVampire(t.bob(), VAMP_CAM_11, 6);
        CardView emissary = t.spawnHandCard(t.alice(), "100638");
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, baron, krc);
        t.playCardAction(t.alice(), emissary, 0, baron, Arg.of(Attributes.TARGET_MINION, anarch.id()));
        assertThat(anarch.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(anarch)).isEqualTo(3);

        // Older Camarilla vampire locks to cancel the Emissary Anarch's votes
        t.playAction(t.bob(), StandardGameActions.EMISSARY_CANCEL_VOTES, t.bob(), t.bob(),
                Arg.of(Attributes.TARGET_MINION, olderCam.id()));
        assertThat(olderCam.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(anarch)).isEqualTo(0);
    }

    @Test
    void enkilCogAttachesAfterSuccessfulPreyBleedGrantsBleedAndOutOfTurnAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView elder = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView cog = t.spawnHandCard(t.alice(), "100645");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), elder);
        t.advanceActionTo(ActionState.POST_ACTION);
        t.playCardAction(t.alice(), cog, 0, elder);
        t.passAllActionImpulse();

        assertThat(cog.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cog.attachedToId()).contains(elder.id());
        elder.set(Attributes.LOCKED, false);

        // Switch to Bob's minion phase -> Alice locks Enkil Cog so elder can take an out-of-turn action!
        t.enterMinionPhase(t.bob());
        t.playAction(t.alice(), "100645:act", elder, cog);
        assertThat(cog.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        var bleedDef = t.game().gameActionDefinitions().byId(StandardGameActions.BLEED);
        assertThat(bleedDef.isUsable(t.game(), elder)).isTrue();
        ActionView outOfTurnBleed = t.declareBleed(t.alice(), elder);
        assertThat(outOfTurnBleed.bleedAmount()).isEqualTo(3);
    }

    @Test
    void falseResonanceInferiorCancelsAusReactionAndSuperiorGrantsStealthAndBurnCancel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView chi = t.spawnVampire(t.alice(), VAMP_CHI_7, 6);
        CardView defender = t.spawnVampire(t.bob(), VAMP_AUS_6, 5);
        CardView fr = t.spawnHandCard(t.alice(), "100697");
        CardView es = t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES);
        t.enterMinionPhase(t.alice());

        ActionView act = t.declareBleed(t.alice(), chi);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), defender).passActionImpulse(t.bob());
        // Play [CHI] +1 stealth (costs 1 blood -> 5 blood left) and arms once-per-action cancel
        t.playCardAction(t.alice(), fr, 1, chi);
        assertThat(act.stealth()).isEqualTo(1);
        assertThat(act.optionalBoolean(Attributes.FALSE_RESONANCE_CANCEL_AVAILABLE, false)).isTrue();

        // Pass impulse back to Bob so Bob plays Enhanced Senses -> Alice burns 1 blood in CANCEL_WINDOW to cancel it
        t.passActionImpulse(t.alice());
        t.chooseAction(t.bob(), es.card().gameActionIds().get(0), defender, es);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t.playAction(t.alice(), StandardGameActions.FALSE_RESONANCE_ACTIVATE_CANCEL, t.alice(), t.alice());
        t.passCancelWindow();

        assertThat(act.intercept()).isEqualTo(0);
        assertThat(chi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(act.optionalBoolean(Attributes.FALSE_RESONANCE_CANCEL_AVAILABLE, false)).isFalse();
    }

    @Test
    void followTheAlphaStartsSecondCombatAndForbidsOpponentManeuversRoundOne() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView g1 = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI_9, 6);
        CardView g2 = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI_5, 5);
        CardView opp = t.spawnVampire(t.bob(), VAMP_PRE_10, 6);
        CardView fta = t.spawnHandCard(t.alice(), "100756");
        t.enterMinionPhase(t.alice());

        CombatView c1 = CombatView.createStandalone(t.game(), g1.id(), opp.id());
        endCombatNow(t, c1);

        // Follow the Alpha prompt opened for Alice
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FOLLOW_THE_ALPHA_PLAY);
        t.provideArg(t.alice(), Attributes.OPTION, "PLAY");
        t.provideArg(t.alice(), Attributes.TARGET_MINION, g2.id());

        assertThat(fta.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(g2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        CombatView c2 = t.game().view().currentCombat().orElseThrow();
        assertThat(c2.actingMinionId()).isEqualTo(g2.id());
        assertThat(c2.defendingMinionId()).isEqualTo(opp.id());
        assertThat(c2.optionalId(Attributes.FOLLOW_THE_ALPHA_NO_MANEUVERS)).contains(opp.id());
    }

    @Test
    void forgersHammerAttachesToMeleeWeaponForBonusDamageAndSuperiorReducesCost() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView sword = t.spawnHandCard(t.alice(), CARD_BASTARD_SWORD);
        CardView hammer = t.spawnHandCard(t.alice(), "100767");
        t.enterMinionPhase(t.alice());

        int poolBefore = t.alice().pool();
        t.playCardAction(t.alice(), sword, 0, actor);
        t.advanceActionTo(ActionState.POST_ACTION);
        // In POST_ACTION after equipping Bastard Sword (cost 1 pool)
        t.playCardAction(t.alice(), hammer, 1, actor); // [POT] attach + refund 1 pool
        t.passAllActionImpulse();

        assertThat(hammer.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hammer.attachedToId()).contains(sword.id());
        assertThat(t.alice().pool()).isEqualTo(poolBefore);

        // Verify +1 weapon strike damage in combat (Bastard Sword str 1 + 1 = 2, plus Forger's Hammer +1 = 3)
        CardView opp = t.spawnVampire(t.bob(), VAMP_PRE_10, 6);
        CombatView combat = CombatView.createStandalone(t.game(), actor.id(), opp.id());
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> DETERMINE_RANGE
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> BEFORE_STRIKES
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> CHOOSE_STRIKES
        t.chooseWeaponStrike(t.alice(), sword).chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 6 - 3 = 3
        assertThat(combat).isNotNull();
    }

    @Test
    void gangTacticsLocksCombatAtCloseRangeAndSkipsDetermineRange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nos = t.spawnVampire(t.alice(), VAMP_NOS_ANTI_4, 4);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView gt = t.spawnHandCard(t.alice(), "100802");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), nos);
        t.playCardAction(t.alice(), gt, 0, nos);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());
        t.declareBlocked(t.alice()).passActionImpulse(t.bob());

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.optionalBoolean(Attributes.GANG_TACTICS_CLOSE_RANGE, false)).isTrue();
        // Attempting to set range before determine is ignored
        combat.setRangeBeforeDetermine(blocker.id(), CombatRange.LONG, null);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        // Passing BEFORE_RANGE skips DETERMINE_RANGE directly to BEFORE_STRIKES
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);
    }

    @Test
    void ghouledAttachesToMortalAllyAddsLifeMakesGhoulAndAllowsBasicPotenceStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView mortal = t.spawnHandCard(t.alice(), CARD_MORTAL_ALLY);
        CardView ghouled = t.spawnHandCard(t.alice(), "100820");
        CardView signpost = t.spawnHandCard(t.alice(), CARD_TORN_SIGNPOST);
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), mortal, 0, actor);
        t.playCardAction(t.alice(), ghouled, 0, actor);
        t.resolveCurrentActionUnblocked();

        assertThat(mortal.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(ghouled.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ghouled.attachedToId()).contains(mortal.id());
        // Arcanum Investigator base 2 life + 1 from Ghouled = 3 life; subtype changed to Ghoul
        assertThat(mortal.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(mortal.get(Card.SUBTYPE)).isEqualTo("Ghoul");

        // Move ally to READY for combat -> ghouled ally can play a basic [pot] combat card once per combat
        mortal.moveTo(Region.READY);
        t.game().reconcile();
        CardView opp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CombatView.createStandalone(t.game(), mortal.id(), opp.id());
        var potDef = t.game().gameActionDefinitions().byId(signpost.card().gameActionIds().get(0));
        assertThat(potDef.isAssignable(t.game(), mortal)).isTrue();
    }

    @Test
    void giftOfBellonaGrantsCombatHandSizeBonusUnlocksOrEquipsBeforeCombat() {
        // 1. [aus] +1 hand size in resulting combat when blocked
        CardTestHarness tAus = CardTestHarness.twoPlayer();
        CardView valAus = tAus.spawnVampire(tAus.alice(), VAMP_VAL_AUS_6, 6);
        CardView blockerAus = tAus.spawnVampire(tAus.bob(), VAMP_YOUNG_2, 2);
        CardView gobAus = tAus.spawnHandCard(tAus.alice(), "100825");
        tAus.enterMinionPhase(tAus.alice());
        tAus.declareBleed(tAus.alice(), valAus);
        tAus.playCardAction(tAus.alice(), gobAus, 0, valAus);
        tAus.passActionImpulse(tAus.alice()).declareBlock(tAus.bob(), blockerAus).passActionImpulse(tAus.bob());
        tAus.declareBlocked(tAus.alice()).passActionImpulse(tAus.bob());
        assertThat(tAus.game().view().currentCombat()).isPresent();
        assertThat(tAus.alice().handSize()).isEqualTo(8); // 7 + 1 from Gift of Bellona [aus]

        // 2. [VAL] when blocked equipping a weapon from hand -> equips weapon before combat, disabled in round 1
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView val = t.spawnVampire(t.alice(), VAMP_VAL_AUS_6, 6);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        spawnAttached(t, t.bob(), CARD_SPORT_BIKE, blocker); // +1 intercept to match +1 stealth equip
        CardView sword = t.spawnHandCard(t.alice(), CARD_BASTARD_SWORD);
        CardView gob = t.spawnHandCard(t.alice(), "100825");
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), sword, 0, val);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());
        t.declareBlocked(t.alice()).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), gob, 2, val); // [VAL] equip before combat
        t.passAllActionImpulse();

        assertThat(sword.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sword.attachedToId()).contains(val.id());
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        // Weapon is NOT available in round 1 strike candidates
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> DETERMINE_RANGE
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> BEFORE_STRIKES
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // -> CHOOSE_STRIKES
        assertThat(combat.legalStrikeCandidates(val.id()))
                .noneMatch(c -> sword.id().equals(c.weaponCardId()));
    }

    @Test
    void grandestTrickTreatsVampireAsMortalAllyForbidsVampireBlocksAndClearsAfterAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kiasyd = t.spawnVampire(t.alice(), VAMP_KIASYD_8, 6);
        CardView oppVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView gt = t.spawnHandCard(t.alice(), "100849");
        t.enterMinionPhase(t.alice());

        ActionView act = t.declareBleed(t.alice(), kiasyd);
        t.playCardAction(t.alice(), gt, 0, kiasyd);

        assertThat(kiasyd.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)).isTrue();
        assertThat(CardRequirements.isAlly().test(t.game(), kiasyd)).isTrue();
        assertThat(CardRequirements.isVampire().test(t.game(), kiasyd)).isFalse();
        assertThat(act.isBlockingForbidden(oppVamp)).isTrue();
        assertThat(CardRequirements.hasBlood(1).test(t.game(), kiasyd)).isFalse();

        // After action ends, vampire reverts to normal vampire status
        t.resolveCurrentActionUnblocked();
        assertThat(kiasyd.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)).isFalse();
        assertThat(CardRequirements.isVampire().test(t.game(), kiasyd)).isTrue();
    }

    // =========================================================================
    // Pass 1A / 1B Key Audit Regression Checks
    // =========================================================================

    @Test
    void claimingTheBodyRejectsDifferentBloodBrotherCircles() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ilse = t.spawnVampire(t.alice(), VAMP_BB_TORRANCE, 5);
        CardView barry = t.spawnVampire(t.alice(), VAMP_BB_CHICAGO, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView ctb = t.spawnHandCard(t.alice(), "100352");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), barry);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());
        t.declareBlocked(t.alice()).passActionImpulse(t.bob());

        var supDef = t.game().gameActionDefinitions().byId(ctb.card().gameActionIds().get(1));
        assertThat(supDef.isUsable(t.game(), ilse)).isFalse();
    }

    @Test
    void crocodilesTongueCanBeCancelledByBlockingMinionBurningBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_BH_8, 6);
        CardView youngerBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 3);
        CardView ct = t.spawnHandCard(t.alice(), "100450");
        t.enterMinionPhase(t.alice());

        ActionView act = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), youngerBlocker).passActionImpulse(t.bob());
        // Alice plays Crocodile's Tongue [AUS] (cancel cost = 2 blood) -> CANCEL_WINDOW opens with priority on Bob
        t.chooseAction(t.alice(), ct.card().gameActionIds().get(1), actor, ct);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        t.playAction(t.bob(), StandardGameActions.CROCODILES_TONGUE_CANCEL, t.bob(), t.bob());
        t.passCancelWindow();

        // Blocker burned 2 blood (3 -> 1) and block attempt remains active!
        assertThat(youngerBlocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(act.blockingMinionId()).contains(youngerBlocker.id());
    }

    @Test
    void bladeClotResolvesViaMandatoryUnlockPhaseChoiceInsteadOfSilentAutoTrigger() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 3);
        vamp.set(Attributes.CLOT_COUNTERS, 1);
        t.enterUnlockPhase(t.bob());
        // Entering unlock phase does NOT silently burn or torpor the vampire
        assertThat(vamp.region()).isEqualTo(Region.READY);

        var resolveDef = t.game().gameActionDefinitions().byId(StandardGameActions.BLADE_CLOT_RESOLVE);
        assertThat(resolveDef.isUsable(t.game(), t.bob())).isTrue();
        assertThat(resolveDef.isMandatory(t.game(), t.bob())).isTrue();

        t.playAction(t.bob(), StandardGameActions.BLADE_CLOT_RESOLVE, t.bob(), t.bob(),
                Arg.of(Attributes.TARGET_MINION, vamp.id()),
                Arg.of(Attributes.OPTION, "TORPOR"));
        assertThat(vamp.region()).isEqualTo(Region.TORPOR);
        assertThat(resolveDef.isUsable(t.game(), t.bob())).isFalse();
    }

    @Test
    void foreshadowingDestructionSuperiorDoesNotConsumeLimitedBleedAboveNinePool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_PRE_10, 6);
        CardView fd = t.spawnHandCard(t.alice(), "100765");
        CardView cond = t.spawnHandCard(t.alice(), CARD_COND);
        t.bob().set(Attributes.POOL, 15);
        t.enterMinionPhase(t.alice());

        ActionView act = t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), fd, 1, actor); // [DOM] +2 bleed (limited only if target pool <= 9)
        assertThat(act.hasPlayedLimitedBleedModifier()).isFalse();
        // Conditioning (limited) is STILL playable because Bob has > 9 pool
        t.playCardAction(t.alice(), cond, 1, actor);
        assertThat(act.hasPlayedLimitedBleedModifier()).isTrue();
    }

    @Test
    void changeOfTargetIsUsableFromTorporWhenLeavingTorporIsBlocked() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torporVamp = t.spawnTorporVampire(t.alice(), VAMP_PRE_10, 4);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        spawnAttached(t, t.bob(), CARD_SPORT_BIKE, blocker); // +1 intercept to match +1 stealth leave torpor
        CardView cot = t.spawnHandCard(t.alice(), "100323");
        t.enterMinionPhase(t.alice());

        t.playAction(t.alice(), StandardGameActions.RESCUE_SELF, torporVamp, torporVamp);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), blocker).passActionImpulse(t.bob());
        t.declareBlocked(t.alice()).passActionImpulse(t.bob());

        // ACTION_BLOCKED window opened even though acting vampire is in TORPOR ([LSJ 20050105-2])
        t.playCardAction(t.alice(), cot, 0, torporVamp);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }
}
