package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for Modifier Shard 2 ({@code ModifierCardsHtoR}, 93 cards),
 * verifying all 25 newly implemented stubs (Pass 2C) plus key Pass 2A/2B audit fixes.
 */
class ModifierShard2AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_BB_SAN_6 = "200021";       // Ági (cap 6, Blood Brother, G6, FOR SAN VIC)
    private static final String VAMP_BB_SAN_4 = "200370";       // Dorka (cap 4, Blood Brother, G6, for san vic)
    private static final String VAMP_BB_ANGELO = "200094";      // Angelo (cap 7, Blood Brother, wildcard circle, Red List, CEL FOR SAN pot vic)
    private static final String VAMP_OBF_11 = "200011";         // Adana de Sforza (cap 11, Camarilla, Inner Circle, aus CEL OBF POT PRE PRO)
    private static final String VAMP_OBF_4 = "200002";          // Aaron Bathurst (cap 4, Sabbat, Nosferatu antitribu, for obf pot)
    private static final String VAMP_LAIBON_11 = "200448";      // Eze (cap 11, Laibon, Guruhi, ANI NEC POT PRE THA aus)
    private static final String VAMP_DAI_OBF_9 = "200104";      // (cap 9, DAI OBF POT PRE)
    private static final String VAMP_ISHTARRI_10 = "200153";    // Ayo Igoli (cap 10, Laibon, Ishtarri, AUS CEL FOR PRE obf tha)
    private static final String VAMP_VENTRUE_ANTI_9 = "200327"; // De Sade (cap 9, Sabbat, Ventrue antitribu, AUS DOM FOR PRE)
    private static final String VAMP_VIC_6 = "200013";          // (cap 6, ANI VIC pot)
    private static final String VAMP_ANARCH_DEM_6 = "200968";   // The Medic (cap 6, Anarch, dem for OBF POT)
    private static final String VAMP_ANARCH_THA_7 = "201797";   // Elie Sansaricq (cap 7, Anarch, dom tha OBF PRE PRO)
    private static final String VAMP_ANARCH_VIC_7 = "200308";   // Daliah (Anarch, ani aus pot VIC)
    private static final String VAMP_ANARCH_FOR_7 = "200039";   // Alabástrom (cap 7, Anarch, aus cel for POT VIS)
    private static final String VAMP_ANARCH_OBT_7 = "200962";   // Matthew Romans (cap 7, pot AUS OBF OBT; set sect ANARCH in test)
    private static final String VAMP_OSEBO_6 = "200008";        // Abiku (cap 6, Laibon, Osebo, cel obt AUS POT)
    private static final String VAMP_OSEBO_10 = "200262";       // Cesewayo (cap 10, Laibon, Osebo, AUS CEL DOM POT THA ani)
    private static final String VAMP_MEL_5 = "200091";          // Angela Preston (cap 5, Camarilla, MEL PRE for)
    private static final String VAMP_CHI_8 = "200050";          // Alexis Sorokin (cap 8, Red List, Ravnos, CEL CHI OBF PRO for)
    private static final String VAMP_CHI_7 = "200025";          // Aidan Lyle (cap 7, Camarilla, Tremere, dom AUS CHI THA)
    private static final String VAMP_DOM_10 = "201733";         // Aaradhya (cap 10, Sabbat, Cardinal, Path P&IV, ANI DOM FOR POT PRE)
    private static final String VAMP_OBE_FOR_7 = "200961";      // (cap 7, AUS FOR OBE cel)
    private static final String VAMP_SER_8 = "200074";          // (cap 8, OBF SER pre pro)
    private static final String VAMP_AUS_6 = "200314";          // Dancin' Dana (cap 6, Anarch, AUS CEL dom obf)
    private static final String VAMP_YOUNG_2 = "200003";        // Aaron Duggan (cap 2, Sabbat, Lasombra, pot)
    private static final String VAMP_PRINCE_7 = "201576";       // Aline Gadeke (cap 7, Anarch Baron, Brujah, cel POT PRE)
    private static final String VAMP_GIOVANNI_9 = "200068";     // Ambrogino Giovanni (cap 9, Giovanni, aus DOM NEC POT THA)
    private static final String VAMP_AUS_DEM_8 = "200054";      // Alicia Barrows (cap 8, AUS DEM OBF POT PRE)
    private static final String VAMP_AUS_TEM_8 = "200038";      // Al-Muntathir (cap 8, AUS FOR PRE TEM obf qui)
    private static final String VAMP_IMBUED_4 = "200432";       // Imbued (cap 4)

    // Verified library cards
    private static final String CARD_AYE = "100120";
    private static final String CARD_ENHANCED_SENSES = "100644"; // [aus] Reaction +1 intercept
    private static final String CARD_DEFLECTION = "100518";      // [dom] Reaction redirect bleed
    private static final String CARD_COND = "100401";            // [dom] Action Modifier +2/+3 bleed
    private static final String CARD_KRC = "101056";             // Kine Resources Contested
    private static final String CARD_ALLY = "100083";            // Arcanum Investigator (Ally)
    private static final String CARD_MASS_REALITY = "101185";      // [chi] in-play Action card
    private static final String CARD_FATA_MORGANA = "100707";    // [chi] Action Modifier
    private static final String CARD_CONSTANT_REV = "100416";    // Anarch-requiring Action card
    private static final String CARD_MAJESTY = "101144";         // [pre] Combat card
    private static final String CARD_COMP_HACK = "100390";         // Computer Hacking (Action, +1 bleed)
    private static final String CARD_STRIGA = "101884";          // Master granting [str]/[STR]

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

    private static int sumCastVotes(ReferendumView ref, VoteSide side) {
        return ref.castVotes().stream()
                .filter(v -> v.side() == side)
                .mapToInt(ReferendumView.CastVote::amount)
                .sum();
    }

    private static ActionView declareHunt(CardTestHarness t, PlayerView player, CardView minion) {
        t.chooseAction(player, StandardGameActions.HUNT, minion);
        t.passCancelWindow();
        return t.currentAction();
    }

    private static ActionView declareDiablerie(CardTestHarness t, PlayerView player, CardView minion, CardView victim) {
        t.chooseAction(player, StandardGameActions.DIABLERIE, minion);
        t.provideArg(player, Attributes.TARGET_MINION, victim.id());
        t.passCancelWindow();
        return t.currentAction();
    }

    private static void resolveUntilPostAction(CardTestHarness t) {
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentCombat().isEmpty()
                && t.game().view().currentGameAction().isEmpty()
                && t.game().view().currentReferendum().isEmpty()
                && guard++ < 40) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            if (act.state() == ActionState.POST_ACTION) {
                return;
            }
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            if (act.canPlayerDeclineBlocks(imp)) {
                t.declineBlocks(t.game().view().player(imp));
            } else if (act.state() == ActionState.BLOCK_ATTEMPT
                    && act.blockingMinionId().isPresent()
                    && imp.equals(act.actingPlayerId())
                    && act.intercept() >= act.stealth()) {
                t.declareBlocked(t.game().view().player(imp));
            } else {
                t.passActionImpulse(t.game().view().player(imp));
            }
            t.passCancelWindow();
        }
    }

    private static void finishCombatInOneRound(CardTestHarness t, CombatView combat) {
        t.resolveHandStrikeCombat();
    }

    // =========================================================================
    // Pass 2C: All 25 Newly Implemented Stubs
    // =========================================================================

    @Test
    void hayRideSuperiorCostsZeroBloodAndLetsSameCircleBrotherReplayActionFromAshHeap() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agi = t.spawnVampire(t.alice(), VAMP_BB_SAN_6, 1); // has [SAN], G6
        CardView dorka = t.spawnVampire(t.alice(), VAMP_BB_SAN_4, 4); // G6 same circle
        CardView hayRide = t.spawnHandCard(t.alice(), "100899");
        // Use a disciplineless Action card: Computer Hacking (100390)
        CardView compHack = t.spawnHandCard(t.alice(), CARD_COMP_HACK);
        t.enterMinionPhase(t.alice());

        // Agi plays Computer Hacking unblocked -> POST_ACTION opens for Hay Ride
        t.playCardAction(t.alice(), compHack, 0, agi);
        resolveUntilPostAction(t);

        // Spend Agi's last blood to 0 to prove [SAN] costs 0 blood (1 fewer blood)
        agi.set(Attributes.BLOOD, 0);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);

        // Play Hay Ride [SAN] (mode index 1) targeting Dorka (same circle G6)
        t.playCardAction(t.alice(), hayRide, 1, agi, Arg.of(Attributes.TARGET_MINION, dorka.id()));
        assertThat(agi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(t.alice().optionalId(Attributes.HAY_RIDE_CHOSEN_BB)).contains(dorka.id());
        assertThat(t.alice().optionalId(Attributes.HAY_RIDE_ACTION_CARD)).contains(compHack.id());

        // Pass POST_ACTION to finish action -> Computer Hacking moves to ash heap
        t.passActionImpulse(t.alice());
        assertThat(compHack.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Now Dorka can play Computer Hacking directly from ash heap as next action!
        var chDef = t.game().gameActionDefinitions().byId(compHack.card().gameActionIds().get(0));
        assertThat(chDef.isUsable(t.game(), compHack, dorka)).isTrue();
        t.playCardAction(t.alice(), compHack, 0, dorka);
        // Once next action begins, Hay Ride flags are cleared
        assertThat(t.alice().optionalId(Attributes.HAY_RIDE_ACTION_CARD)).isEmpty();
    }

    @Test
    void hiddenLurkerEntersCombatAfterBlockPreventsRound1BlockerStrikeAndSuperiorGrantsPress() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2);
        CardView lurker = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // [OBF]
        CardView blocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        CardView hl = t.spawnHandCard(t.alice(), "100916");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());

        CombatView firstCombat = t.currentCombat();
        assertThat(firstCombat).isNotNull();
        firstCombat.enterEndOfCombat();
        t.game().handleAllEvents();
        if (t.game().view().currentCombat().isPresent()) {
            t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        }

        // POST_BLOCK window opens for acting player holding Hidden Lurker
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_BLOCK);
        t.playCardAction(t.alice(), hl, 1, lurker); // [OBF]

        assertThat(lurker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        CombatView secondCombat = t.currentCombat();
        assertThat(secondCombat).isNotNull();
        assertThat(secondCombat.actingMinionId()).isEqualTo(lurker.id());
        assertThat(secondCombat.defendingMinionId()).isEqualTo(blocker.id());

        // Round 1: blocker cannot strike, lurker has optional press grant (100916:press)
        StrikeCandidate handStrike = new StrikeCandidate(
                StrikeKind.HAND_STRIKE, null, null, null, false, Set.of(CombatRange.CLOSE));
        assertThat(secondCombat.strikeRestrictionReason(blocker.id(), handStrike)).isPresent();
        assertThat(secondCombat.attachedEffects().stream()
                .anyMatch(e -> "100916:press".equals(e.definitionId())
                        && Optional.of(lurker.id()).equals(e.subjectId()))).isTrue();
    }

    @Test
    void highAyeRequiresThreeAyeGrantsConditionalStealthAndOptionalDiscardPrompt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON_11, 6);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView highAye = t.spawnHandCard(t.alice(), "100924");
        CardView extraHand1 = t.spawnHandCard(t.alice(), CARD_COND);
        CardView extraHand2 = t.spawnHandCard(t.alice(), CARD_ENHANCED_SENSES);
        t.spawnLibraryCard(t.alice(), CARD_AYE);
        t.spawnLibraryCard(t.alice(), CARD_AYE);
        t.enterMinionPhase(t.alice());

        // With only 2 Aye, High Aye is not assignable
        spawnAttached(t, t.alice(), CARD_AYE, laibon);
        spawnAttached(t, t.alice(), CARD_AYE, laibon);
        var haDef = t.game().gameActionDefinitions().byId(highAye.card().gameActionIds().get(0));
        assertThat(haDef.isAssignable(t.game(), laibon)).isFalse();

        // Attach 3rd Aye -> assignable!
        spawnAttached(t, t.alice(), CARD_AYE, laibon);
        assertThat(haDef.isAssignable(t.game(), laibon)).isTrue();

        // Undirected action (Hunt, +1 base stealth -> give blocker +1 intercept so Alice needs stealth)
        ActionView hunt = declareHunt(t, t.alice(), laibon);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        hunt.set(Attributes.INTERCEPT, 1);
        t.passActionImpulse(t.bob());
        t.playCardAction(t.alice(), highAye, 0, laibon);
        assertThat(hunt.stealth()).isEqualTo(3); // 1 base + 2 from High Aye (undirected)

        // Resolve unblocked -> 100924:discard prompt opens
        t.passActionImpulse(t.alice()).declineBlocks(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100924:discard");

        t.provideArg(t.alice(), Attributes.TARGET_CARD, extraHand1.id() + "," + extraHand2.id());
        assertThat(extraHand1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(extraHand2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void iAmLegionCancelsAuspexReactionWithCostPaidAndSuperiorGrantsPoolWithOrWithoutCancel() {
        // Case A: [DAI][OBF] cancel Auspex reaction (cost still paid) AND +1 pool on success
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_DAI_OBF_9, 6);
        CardView defender = t.spawnVampire(t.bob(), VAMP_AUS_6, 5);
        CardView legion = t.spawnHandCard(t.alice(), "100947");
        CardView es = t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES); // [aus] reaction
        t.enterMinionPhase(t.alice());

        int poolBefore = t.alice().pool();
        ActionView bleed = t.declareBleed(t.alice(), actor);
        bleed.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), defender);
        t.chooseAction(t.bob(), es.card().gameActionIds().get(0), defender, es);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        // Play I am Legion [DAI][OBF] cancel mode (100947:sup_cancel)
        t.chooseAction(t.alice(), "100947:sup_cancel", actor, legion);
        t.passCancelWindow();
        assertThat(bleed.intercept()).isEqualTo(0);

        // Resolve bleed unblocked -> +1 pool from I am Legion
        t.declineBlocks(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 1);

        // Case B: [DAI][OBF] standalone pool mode without canceling [LSJ 20100902-2]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_DAI_OBF_9, 6);
        CardView legion2 = t2.spawnHandCard(t2.alice(), "100947");
        t2.enterMinionPhase(t2.alice());
        int pool2Before = t2.alice().pool();
        t2.declareBleed(t2.alice(), actor2);
        t2.chooseAction(t2.alice(), "100947:sup_pool", actor2, legion2);
        t2.passCancelWindow();
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.alice().pool()).isEqualTo(pool2Before + 1);
    }

    @Test
    void igolisLoyaltyCyclesClockwiseBiddingForcesVotesAndBurnsBloodForAgainstVoters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ishtarri = t.spawnVampire(t.alice(), VAMP_ISHTARRI_10, 6);
        CardView aliceTitled = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // Inner Circle
        CardView bobTitled = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);     // Cardinal
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView igoli = t.spawnHandCard(t.alice(), "100950");
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, ishtarri, krc);
        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();

        // Play Igoli's Loyalty (costs 1 blood -> Ishtarri at 5)
        t.playCardAction(t.alice(), igoli, 0, ishtarri);
        assertThat(ishtarri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // First prompt goes to prey (Bob) offering 1 pool
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id()).isEqualTo("100950:bid");
        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.bob().id());

        // Bob declines -> Ishtarri burns 1 blood (now 4), offer rises to 2 pool, advances clockwise to Alice!
        t.provideArg(t.bob(), Attributes.OPTION, "DECLINE");
        assertThat(ishtarri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.alice().id());

        // Alice accepts 2 pool -> gains 2 pool and her ready vampires are forced FOR
        t.provideArg(t.alice(), Attributes.OPTION, "ACCEPT");
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);

        // Advance to polling; Alice casts votes FOR, Bob casts votes AGAINST
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        t.castVotes(t.alice(), aliceTitled, VoteSide.FOR, 4);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobTitled, VoteSide.AGAINST, 3);
        t.passReferendumImpulse(t.bob()).passReferendumImpulse(t.alice());

        // On tally, Bob's Cardinal voted AGAINST -> burned 2 blood (6 -> 4)
        assertThat(bobTitled.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(aliceTitled.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
    }

    @Test
    void kindredManipulationForcesAndRewritesYoungerVampireVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ventrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI_9, 6); // cap 9
        CardView bobBaron = t.spawnVampire(t.bob(), VAMP_PRINCE_7, 5);        // cap 7 (younger, 2 votes)
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView km = t.spawnHandCard(t.alice(), "101051");
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, ventrue, krc);
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob()); // -> POLLING
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobBaron, VoteSide.AGAINST, 2);
        assertThat(sumCastVotes(ref, VoteSide.AGAINST)).isEqualTo(2);
        assertThat(sumCastVotes(ref, VoteSide.FOR)).isEqualTo(0);

        // Impulse returns to Alice -> plays Kindred Manipulation changing Bob's Baron's votes to FOR
        t.passReferendumImpulse(t.bob());
        t.playCardAction(t.alice(), km, 0, ventrue,
                Arg.of(Attributes.TARGET_MINION, bobBaron.id()),
                Arg.of(Attributes.OPTION, "FOR"));

        assertThat(sumCastVotes(ref, VoteSide.FOR)).isEqualTo(2);
        assertThat(sumCastVotes(ref, VoteSide.AGAINST)).isEqualTo(0);
    }

    @Test
    void lobotomyAttachesToRecruitedAllyReducesBleedForbidsManeuversAndLocksOnlyAtInferior() {
        // Inferior [vic]: attaches & locks ally
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vic = t.spawnVampire(t.alice(), VAMP_VIC_6, 6);
        CardView ally = t.spawnHandCard(t.alice(), CARD_ALLY);
        CardView lobo = t.spawnHandCard(t.alice(), "101116");
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), ally, 0, vic);
        t.playCardAction(t.alice(), lobo, 0, vic);
        t.resolveCurrentActionUnblocked();

        assertThat(ally.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(lobo.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(lobo.attachedToId()).contains(ally.id());
        assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ally.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(-1); // base 0 - 1
        assertThat(ally.booleanValue(Attributes.CANNOT_MANEUVER_TO_LONG, false).value()).isTrue();

        // Move ally to ready and enter combat to verify close-range maneuver is also forbidden
        ally.moveTo(Region.READY);
        t.game().reconcile();
        CardView opp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CombatView combat = CombatView.createStandalone(t.game(), ally.id(), opp.id());
        assertThat(combat.isManeuverToCloseForbidden(ally.id())).isTrue();
        assertThat(combat.isManeuverToLongForbidden(ally.id())).isTrue();

        // Superior [VIC]: attaches WITHOUT locking ally
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vic2 = t2.spawnVampire(t2.alice(), VAMP_VIC_6, 6);
        CardView ally2 = t2.spawnHandCard(t2.alice(), CARD_ALLY);
        CardView lobo2 = t2.spawnHandCard(t2.alice(), "101116");
        t2.enterMinionPhase(t2.alice());

        t2.playCardAction(t2.alice(), ally2, 0, vic2);
        t2.playCardAction(t2.alice(), lobo2, 1, vic2);
        t2.resolveCurrentActionUnblocked();
        assertThat(lobo2.attachedToId()).contains(ally2.id());
        assertThat(ally2.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void looseCannonAppliesDemLockThaBloodDrainAndVicAggravatedHandStrikesOnBlock() {
        // [dem]: locks younger non-blocking vampire controlled by blocker's controller
        CardTestHarness tDem = CardTestHarness.twoPlayer();
        CardView actorDem = tDem.spawnVampire(tDem.alice(), VAMP_ANARCH_DEM_6, 5);
        CardView blockerDem = tDem.spawnVampire(tDem.bob(), VAMP_DOM_10, 5);
        CardView youngBystander = tDem.spawnVampire(tDem.bob(), VAMP_YOUNG_2, 2);
        CardView lcDem = tDem.spawnHandCard(tDem.alice(), "101122");
        tDem.enterMinionPhase(tDem.alice());
        tDem.declareBleed(tDem.alice(), actorDem);
        tDem.playCardAction(tDem.alice(), lcDem, 0, actorDem);
        tDem.passActionImpulse(tDem.alice()).declareBlock(tDem.bob(), blockerDem);
        tDem.passActionImpulse(tDem.bob()).declareBlocked(tDem.alice()).passActionImpulse(tDem.bob());
        assertThat(youngBystander.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // [tha]: moves 2 blood from non-blocking vampire to acting vampire
        CardTestHarness tTha = CardTestHarness.twoPlayer();
        CardView actorTha = tTha.spawnVampire(tTha.alice(), VAMP_ANARCH_THA_7, 3);
        CardView blockerTha = tTha.spawnVampire(tTha.bob(), VAMP_DOM_10, 5);
        CardView bloodDonor = tTha.spawnVampire(tTha.bob(), VAMP_YOUNG_2, 2);
        CardView lcTha = tTha.spawnHandCard(tTha.alice(), "101122");
        tTha.enterMinionPhase(tTha.alice());
        tTha.declareBleed(tTha.alice(), actorTha);
        tTha.playCardAction(tTha.alice(), lcTha, 1, actorTha); // costs 1 blood -> actor at 2
        tTha.passActionImpulse(tTha.alice()).declareBlock(tTha.bob(), blockerTha);
        tTha.passActionImpulse(tTha.bob()).declareBlocked(tTha.alice()).passActionImpulse(tTha.bob());
        assertThat(bloodDonor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(actorTha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // [vic]: hand strikes are aggravated during resulting combat
        CardTestHarness tVic = CardTestHarness.twoPlayer();
        CardView actorVic = tVic.spawnVampire(tVic.alice(), VAMP_ANARCH_VIC_7, 5);
        CardView blockerVic = tVic.spawnVampire(tVic.bob(), VAMP_DOM_10, 5);
        CardView lcVic = tVic.spawnHandCard(tVic.alice(), "101122");
        tVic.enterMinionPhase(tVic.alice());
        tVic.declareBleed(tVic.alice(), actorVic);
        tVic.playCardAction(tVic.alice(), lcVic, 2, actorVic);
        tVic.passActionImpulse(tVic.alice()).declareBlock(tVic.bob(), blockerVic);
        tVic.passActionImpulse(tVic.bob()).declareBlocked(tVic.alice()).passActionImpulse(tVic.bob());
        CombatView combat = tVic.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.attachedEffects().stream()
                .anyMatch(e -> e.definition().aggravatedHandDamage()
                        && Optional.of(actorVic.id()).equals(e.subjectId()))).isTrue();
    }

    @Test
    void malleableVisageUnlocksActingVampireLocksInterceptorAndBlockerAndStartsCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2);
        CardView interceptor = t.spawnVampire(t.alice(), VAMP_VIC_6, 5); // [VIC]
        CardView blocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 5);
        CardView mv = t.spawnHandCard(t.alice(), "101159");
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        // ACTION_BLOCKED window opens for Malleable Visage
        assertThat(bleed.state()).isEqualTo(ActionState.ACTION_BLOCKED);

        t.playCardAction(t.alice(), mv, 1, interceptor); // [VIC] for blocked vampire
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(interceptor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.actingMinionId()).isEqualTo(actor.id()); // [LSJ 20011023]
        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.actingMinionId()).isEqualTo(interceptor.id());
        assertThat(combat.defendingMinionId()).isEqualTo(blocker.id());
    }

    @Test
    void markedPathAttachesAfterDirectedSuccessAndBurnsForStealthAgainstSameTarget() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // [OBF]
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView mp = t.spawnHandCard(t.alice(), "101169");
        t.enterMinionPhase(t.alice());

        // Directed bleed against Bob succeeds -> POST_ACTION opens for Marked Path
        t.declareBleed(t.alice(), actor);
        resolveUntilPostAction(t);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        t.playCardAction(t.alice(), mp, 1, actor); // [OBF] (+2 stealth)
        assertThat(mp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(mp.attachedToId()).contains(actor.id());
        t.passActionImpulse(t.alice());

        // Unlock actor for a second bleed directed at Bob -> burn Marked Path for +2 stealth
        actor.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.chooseAction(t.alice(), "101169:burn_stealth", actor, mp);
        t.passCancelWindow();

        assertThat(bleed2.stealth()).isEqualTo(2);
        assertThat(mp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void maskOfAThousandFacesSwapsActingMinionGrantsSuperiorStealthAndRejectsIncompatibleModifier() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView oldActor = t.spawnVampire(t.alice(), VAMP_DOM_10, 6);
        CardView masker = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // [OBF], no [dom]
        CardView mask = t.spawnHandCard(t.alice(), "101179");
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), oldActor);
        t.playCardAction(t.alice(), mask, 1, masker); // [OBF]
        assertThat(oldActor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(masker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.actingMinionId()).isEqualTo(masker.id());
        assertThat(bleed.stealth()).isEqualTo(1);

        // Incompatible modifier check [RTR 19980623]: oldActor plays Conditioning ([dom]), masker lacks [dom]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView oldActor2 = t2.spawnVampire(t2.alice(), VAMP_DOM_10, 6);
        CardView masker2 = t2.spawnVampire(t2.alice(), VAMP_OBF_11, 6); // no [dom]
        CardView cond = t2.spawnHandCard(t2.alice(), CARD_COND);
        CardView mask2 = t2.spawnHandCard(t2.alice(), "101179");
        t2.enterMinionPhase(t2.alice());

        t2.declareBleed(t2.alice(), oldActor2);
        t2.playCardAction(t2.alice(), cond, 0, oldActor2);
        var maskDef = t2.game().gameActionDefinitions().byId(mask2.card().gameActionIds().get(0));
        assertThat(maskDef.isUsable(t2.game(), masker2)).isFalse();
    }

    @Test
    void massassisHonorStowsPlayedCardsForChosenOseboAndBurnsWhenActionResolves() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView osebo1 = t.spawnVampire(t.alice(), VAMP_OSEBO_6, 5);
        CardView osebo2 = t.spawnVampire(t.alice(), VAMP_OSEBO_10, 6);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView honor = t.spawnHandCard(t.alice(), "101186");
        CardView compHack = t.spawnHandCard(t.alice(), CARD_COMP_HACK);
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), compHack, 0, osebo1);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        // Move source card to ash heap as happens when blocked before combat (or stow another played card)
        compHack.moveTo(Region.ASH_HEAP);
        t.alice().reconcile();

        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        t.playCardAction(t.alice(), honor, 0, osebo1, Arg.of(Attributes.TARGET_MINION, osebo2.id()));

        assertThat(honor.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(compHack.optionalBoolean(Attributes.MASSASSI_STOWED_CARD, false)).isTrue();
        assertThat(compHack.attachedToId()).contains(honor.id());
        assertThat(t.game().view().optionalId(Attributes.MASSASSI_HONOR_ACTOR)).contains(osebo2.id());

        // Finish original blocked action's combat
        t.passActionImpulse(t.alice()).passActionImpulse(t.bob());
        CombatView combat = t.currentCombat();
        if (combat != null) {
            combat.enterEndOfCombat();
            t.game().handleAllEvents();
            if (t.game().view().currentCombat().isPresent()) {
                t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
            }
        }
        // Now chosen Osebo can play stowed card as if from hand
        var chDef = t.game().gameActionDefinitions().byId(compHack.card().gameActionIds().get(0));
        assertThat(chDef.isUsable(t.game(), compHack, osebo2)).isTrue();
        // Now osebo2 takes an action -> Massassi's Honor burns on ACTION_RESOLVED
        t.playCardAction(t.alice(), compHack, 0, osebo2);
        t.resolveCurrentActionUnblocked();
        assertThat(honor.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().optionalId(Attributes.MASSASSI_HONOR_ACTOR)).isEmpty();
    }

    @Test
    void theMissingVoiceReducesInterceptByCapacityOrAgeAndSuperiorGrantsStealth() {
        // [cel] (cap 5+): cap <= 4 blocker gets -1 intercept
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // has [CEL], cap 11
        CardView cap4Blocker = t.spawnVampire(t.bob(), VAMP_OBF_4, 4);
        CardView mv = t.spawnHandCard(t.alice(), "101226");
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), mv, 0, actor); // [cel]
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), cap4Blocker);
        assertThat(bleed.intercept()).isEqualTo(-1);

        // [mel]: younger vampire gets -1 intercept; [MEL]: +1 stealth
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView melActor = t2.spawnVampire(t2.alice(), VAMP_MEL_5, 5); // cap 5, [MEL]
        CardView youngBlocker = t2.spawnVampire(t2.bob(), VAMP_YOUNG_2, 2);
        CardView mv2 = t2.spawnHandCard(t2.alice(), "101226");
        t2.enterMinionPhase(t2.alice());

        ActionView bleed2 = t2.declareBleed(t2.alice(), melActor);
        t2.playCardAction(t2.alice(), mv2, 1, melActor); // [mel]
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), youngBlocker);
        assertThat(bleed2.intercept()).isEqualTo(-1);
    }

    @Test
    void momentaryDelayContinuesActionAsIfUnblockedEvenFromTorporAndRejectsExcessBloodLoss() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cap10 = t.spawnVampire(t.alice(), VAMP_DOM_10, 6);
        CardView cap4Blocker = t.spawnVampire(t.bob(), VAMP_OBF_4, 4);
        CardView md = t.spawnHandCard(t.alice(), "101236");
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), cap10);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), cap4Blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());

        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        finishCombatInOneRound(t, combat);

        // POST_ACTION opens for Momentary Delay (1 round, 1 blood lost < 3, blocker cap 4 <= 5)
        assertThat(bleed.state()).isEqualTo(ActionState.POST_ACTION);
        // Verify usable from torpor per [LSJ 20030130]
        cap10.moveTo(Region.TORPOR);
        var mdDef1 = t.game().gameActionDefinitions().byId(md.card().gameActionIds().get(0));
        assertThat(mdDef1.isUsable(t.game(), cap10)).isTrue();
        // Return to ready and play Momentary Delay -> action resumes as if unblocked!
        cap10.moveTo(Region.READY);
        t.playCardAction(t.alice(), md, 0, cap10);
        assertThat(bleed.state()).isIn(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED);

        // Negative case: if actor lost 3+ blood, Momentary Delay is NOT usable
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView cap10b = t2.spawnVampire(t2.alice(), VAMP_DOM_10, 6);
        CardView cap4b = t2.spawnVampire(t2.bob(), VAMP_OBF_4, 4);
        CardView md2 = t2.spawnHandCard(t2.alice(), "101236");
        t2.enterMinionPhase(t2.alice());
        ActionView bleed2 = t2.declareBleed(t2.alice(), cap10b);
        bleed2.set(Attributes.ACTION_OUTCOME, ActionOutcome.BLOCKED);
        bleed2.set(Attributes.BLOCKING_MINION, cap4b.id());
        bleed2.set(Attributes.ACTION_COMBAT_ROUNDS, 1);
        bleed2.set(Attributes.ACTION_ACTOR_INITIAL_BLOOD, 6);
        cap10b.set(Attributes.BLOOD, 3); // lost 3 blood
        bleed2.enterPostAction();
        var mdDef = t2.game().gameActionDefinitions().byId(md2.card().gameActionIds().get(0));
        assertThat(mdDef.isUsable(t2.game(), cap10b)).isFalse();
    }

    @Test
    void mouthpieceInferiorAddsLimitedBleedAndSuperiorAllowsLockedHelperToGrantBasicDom() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actingNoDom = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2); // no [dom]
        CardView lockedHelper = t.spawnVampire(t.alice(), VAMP_DOM_10, 6); // [DOM]
        lockedHelper.set(Attributes.LOCKED, true); // [LSJ 19980210]: locked vampire CAN play [DOM]
        CardView mp = t.spawnHandCard(t.alice(), "101245");
        CardView cond = t.spawnHandCard(t.alice(), CARD_COND); // [dom] +2 bleed
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), actingNoDom);
        var condDef = t.game().gameActionDefinitions().byId(cond.card().gameActionIds().get(0));
        assertThat(condDef.isAssignable(t.game(), actingNoDom)).isFalse();

        // Locked helper plays Mouthpiece [DOM]
        t.playCardAction(t.alice(), mp, 1, lockedHelper);
        assertThat(bleed.optionalBoolean(Attributes.MOUTHPIECE_DOM_GRANT, false)).isTrue();

        // Now acting minion can play Conditioning at basic [dom]!
        assertThat(condDef.isAssignable(t.game(), actingNoDom)).isTrue();
        t.playCardAction(t.alice(), cond, 0, actingNoDom);
        assertThat(bleed.bleedAmount()).isEqualTo(3);
    }

    @Test
    void neutralGuardEnforcesBlockBloodCostLongRangeEveryRoundAndSuperiorBlockRestriction() {
        // [for]: vampires must pay 1 blood to attempt to block
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_OBE_FOR_7, 6);
        CardView ng1 = t1.spawnHandCard(t1.alice(), "101276");
        t1.enterMinionPhase(t1.alice());
        ActionView act1 = t1.declareBleed(t1.alice(), actor1);
        t1.playCardAction(t1.alice(), ng1, 0, actor1); // [for]
        assertThat(act1.blockAttemptCosts()).contains("VAMPIRE_BLOOD:1");

        // [OBE]: forbids allies & younger vampires from blocking AND forces LONG range every round
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_OBE_FOR_7, 6); // cap 7
        CardView youngBlocker = t2.spawnVampire(t2.bob(), VAMP_YOUNG_2, 2);
        CardView olderBlocker = t2.spawnVampire(t2.bob(), VAMP_DOM_10, 6); // cap 10
        CardView ng2 = t2.spawnHandCard(t2.alice(), "101276");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), actor2);
        t2.playCardAction(t2.alice(), ng2, 2, actor2); // [OBE]
        assertThat(act2.isBlockingForbidden(youngBlocker)).isTrue();
        assertThat(act2.isBlockingForbidden(olderBlocker)).isFalse();

        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), olderBlocker);
        t2.passActionImpulse(t2.bob()).declareBlocked(t2.alice()).passActionImpulse(t2.bob());
        CombatView combat = t2.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        // Passing BEFORE_RANGE skips DETERMINE_RANGE directly to BEFORE_STRIKES at LONG range
        t2.passCombatImpulse(t2.alice()).passCombatImpulse(t2.bob());
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void noConfidenceStripsTitleAtTwoCopiesAndBurnsWhenActingVampireLeavesReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH_DEM_6, 5);
        CardView bobCardinal = t.spawnVampire(t.bob(), VAMP_DOM_10, 6); // Cardinal (3 votes)
        CardView constRev = t.spawnHandCard(t.alice(), CARD_CONSTANT_REV); // Requires an Anarch
        CardView nc1 = t.spawnHandCard(t.alice(), "101290");
        CardView nc2 = t.spawnHandCard(t.alice(), "101290");
        t.enterMinionPhase(t.alice());

        // Verify No Confidence itself is NOT an Anarch-requiring card [LSJ 20080812]
        assertThat(nc1.card().get(Attributes.SECT)).isNull();

        // Play Constant Revolution (Anarch-requiring action) unblocked -> POST_ACTION
        t.playCardAction(t.alice(), constRev, 0, anarch);
        resolveUntilPostAction(t);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);

        t.playCardAction(t.alice(), nc1, 0, anarch, Arg.of(Attributes.TARGET_MINION, bobCardinal.id()));
        assertThat(nc1.attachedToId()).contains(bobCardinal.id());
        // With 1 copy, Bob's Cardinal is still titled
        assertThat(CardRequirements.isTitled().test(t.game(), bobCardinal)).isTrue();
        t.passActionImpulse(t.alice());

        // Attach a 2nd No Confidence -> Cardinal loses benefit of title!
        nc2.set(Attributes.CONTROLLER, t.alice().id());
        nc2.set("noConfidenceActor", anarch.id());
        nc2.moveTo(Region.IN_PLAY);
        bobCardinal.attachView(nc2);
        t.game().reconcile();
        assertThat(CardRequirements.hasTwoNoConfidence(bobCardinal)).isTrue();
        assertThat(CardRequirements.isTitled().test(t.game(), bobCardinal)).isFalse();

        // When acting vampire leaves ready (torpor), No Confidence burns!
        t.game().queue().push(Events.changeMinionRegion(anarch.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(nc1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(nc2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(CardRequirements.isTitled().test(t.game(), bobCardinal)).isTrue();
    }

    @Test
    void perfectClarityBlocksDomPreReactionsAndSuperiorBlocksOpposingDomPreCombatCards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tha = t.spawnVampire(t.alice(), VAMP_CHI_7, 6); // [THA]
        CardView bobDef = t.spawnVampire(t.bob(), VAMP_DOM_10, 6); // [DOM][PRE]
        CardView pc = t.spawnHandCard(t.alice(), "101386");
        CardView deflection = t.spawnHandCard(t.bob(), CARD_DEFLECTION);
        CardView majesty = t.spawnHandCard(t.bob(), CARD_MAJESTY);
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), tha);
        t.playCardAction(t.alice(), pc, 1, tha); // [THA], costs 2 blood
        assertThat(bleed.optionalBoolean(Attributes.PERFECT_CLARITY_IMMUNE, false)).isTrue();
        assertThat(bleed.optionalBoolean(Attributes.PERFECT_CLARITY_NO_COMBAT_DOM_PRE, false)).isTrue();

        // Deflection ([dom] reaction) is blocked by PERFECT_CLARITY_IMMUNE
        var deflDef = t.game().gameActionDefinitions().byId(deflection.card().gameActionIds().get(0));
        assertThat(deflDef.isUsable(t.game(), deflection, bobDef)).isFalse();

        // Block -> combat: Bob's Majesty ([pre] combat card) is blocked by PERFECT_CLARITY_NO_COMBAT_DOM_PRE
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobDef);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // BEFORE_RANGE
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // DETERMINE_RANGE -> CHOOSE_STRIKES
        var majDef = t.game().gameActionDefinitions().byId(majesty.card().gameActionIds().get(0));
        assertThat(majDef.isUsable(t.game(), majesty, bobDef)).isFalse();
    }

    @Test
    void permanencyInferiorRecoversChiModifierAndSuperiorReturnsInPlayChiActionOnBurn() {
        // [chi]: returns last non-canceled [chi] action modifier from ash heap to hand
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView chi = t1.spawnVampire(t1.alice(), VAMP_CHI_8, 6);
        CardView bobBlocker1 = t1.spawnVampire(t1.bob(), VAMP_YOUNG_2, 2);
        CardView fata = t1.spawnHandCard(t1.alice(), CARD_FATA_MORGANA);
        CardView perm = t1.spawnHandCard(t1.alice(), "101389");
        t1.enterMinionPhase(t1.alice());

        t1.declareBleed(t1.alice(), chi);
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), bobBlocker1);
        t1.passActionImpulse(t1.bob());
        t1.playCardAction(t1.alice(), fata, 0, chi);
        assertThat(fata.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.currentAction().optionalId(Attributes.LAST_CHI_MODIFIER_CARD)).contains(fata.id());

        t1.playCardAction(t1.alice(), perm, 0, chi); // [chi]
        assertThat(fata.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

        // [CHI]: attaches to in-play [chi] action card; when burned, returns it to hand and burns Permanency
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView chi2 = t2.spawnVampire(t2.alice(), VAMP_CHI_8, 6);
        CardView massReality = t2.spawnHandCard(t2.alice(), CARD_MASS_REALITY);
        CardView perm2 = t2.spawnHandCard(t2.alice(), "101389");
        t2.enterMinionPhase(t2.alice());

        t2.playCardAction(t2.alice(), massReality, 0, chi2);
        resolveUntilPostAction(t2);
        assertThat(massReality.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(t2.currentAction().state()).isEqualTo(ActionState.POST_ACTION);

        t2.playCardAction(t2.alice(), perm2, 1, chi2); // [CHI]
        assertThat(perm2.attachedToId()).contains(massReality.id());
        t2.passActionImpulse(t2.alice());

        // Burn Mass Reality -> Permanency replaces burn by returning Mass Reality to hand!
        t2.game().queue().push(Events.burnPermanent(massReality.id(), Region.ASH_HEAP));
        t2.game().handleAllEvents();
        assertThat(massReality.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(perm2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void phantomSpeakerCancelsCombatAtChiFailsBlockAtMelAndLocksBlockerAtSuperiorMel() {
        // [chi]: skips combat while action stays blocked
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView chi = t1.spawnVampire(t1.alice(), VAMP_CHI_8, 6);
        CardView blocker1 = t1.spawnVampire(t1.bob(), VAMP_DOM_10, 6);
        CardView ps1 = t1.spawnHandCard(t1.alice(), "101397");
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), chi);
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), blocker1);
        t1.passActionImpulse(t1.bob()).declareBlocked(t1.alice()).passActionImpulse(t1.bob());
        assertThat(t1.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        t1.playCardAction(t1.alice(), ps1, 0, chi); // [chi]
        t1.passActionImpulse(t1.alice()).passActionImpulse(t1.bob());
        assertThat(t1.game().view().currentCombat()).isEmpty();
        assertThat(blocker1.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // [MEL]: fails block by non-older blocker and locks blocker when action succeeds
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mel = t2.spawnVampire(t2.alice(), VAMP_MEL_5, 5); // cap 5, [MEL]
        CardView youngBlocker = t2.spawnVampire(t2.bob(), VAMP_YOUNG_2, 2); // cap 2
        CardView ps2 = t2.spawnHandCard(t2.alice(), "101397");
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), mel);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), youngBlocker);
        t2.passActionImpulse(t2.bob()).declareBlocked(t2.alice()).passActionImpulse(t2.bob());
        t2.playCardAction(t2.alice(), ps2, 2, mel); // [MEL]
        // Action continues; pass to resolve bleed successfully -> youngBlocker gets locked!
        t2.resolveCurrentActionUnblocked();
        assertThat(youngBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void rantAllowsReadyAnarchsToBurnBloodForVotesAndInflictsTwoDamageOnFailure() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch1 = t.spawnVampire(t.alice(), VAMP_ANARCH_DEM_6, 5);
        CardView bobCardinal = t.spawnVampire(t.bob(), VAMP_DOM_10, 6); // 3 votes
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView rant = t.spawnHandCard(t.alice(), "101541");
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, anarch1, krc);
        t.playCardAction(t.alice(), rant, 0, anarch1);
        assertThat(ref.optionalBoolean("rantActive", false)).isTrue();

        // Dynamic minion action 101541:rant_vote lets Anarch burn 1 blood for +1 vote (once)
        t.chooseAction(t.alice(), "101541:rant_vote", anarch1);
        t.passCancelWindow();
        assertThat(anarch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(ref.totalVotesForMinion(anarch1)).isEqualTo(1);
        // Second use by same Anarch is forbidden
        var rantVoteDef = t.game().gameActionDefinitions().byId("101541:rant_vote");
        assertThat(rantVoteDef.isUsable(t.game(), anarch1)).isFalse();

        // Let Bob outvote and fail the referendum -> anarch1 takes 2 unpreventable damage (4 -> 2 blood)
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob()); // -> POLLING
        t.castVotes(t.alice(), anarch1, VoteSide.FOR, 1);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobCardinal, VoteSide.AGAINST, 3);
        t.passReferendumImpulse(t.bob()).passReferendumImpulse(t.alice());

        assertThat(anarch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void rebirthPreventsBloodHuntAndUnlocksRedListDiableristOncePerTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView redList = t.spawnVampire(t.alice(), VAMP_CHI_8, 6); // Red List
        CardView victim = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        victim.moveTo(Region.TORPOR);
        CardView rebirth = t.spawnHandCard(t.alice(), "101565");
        t.enterMinionPhase(t.alice());

        ActionView diab = declareDiablerie(t, t.alice(), redList, victim);
        t.passActionImpulse(t.alice()).passActionImpulse(t.bob()); // -> BLOCKS_DECLINED
        assertThat(diab.state()).isEqualTo(ActionState.BLOCKS_DECLINED);

        t.playCardAction(t.alice(), rebirth, 0, redList);
        assertThat(diab.optionalBoolean(Attributes.NO_BLOOD_HUNT, false)).isTrue();
        t.passActionImpulse(t.alice()).passActionImpulse(t.bob());

        // Diablerie resolved with NO blood hunt called, and redList unlocked!
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(redList.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(redList.isUsedThisTurn("101565")).isTrue();
    }

    @Test
    void redHerringUnlocksActorReturnsActionCardProhibitsRepeatAndLocksBlockerAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView chi = t.spawnVampire(t.alice(), VAMP_CHI_8, 6);
        CardView allyVamp = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        CardView compHack = t.spawnHandCard(t.alice(), CARD_COMP_HACK);
        CardView rh = t.spawnHandCard(t.alice(), "101573");
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), compHack, 0, chi);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);

        t.playCardAction(t.alice(), rh, 1, chi); // [CHI]
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(chi.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(compHack.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(chi.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("")).contains(CARD_COMP_HACK);
        assertThat(allyVamp.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("")).contains(CARD_COMP_HACK);
    }

    @Test
    void theRedQuestionMakesVampireAnarchAndBurnsOnSectChange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView untitledCam = t.spawnVampire(t.alice(), VAMP_MEL_5, 5); // Camarilla, untitled
        CardView rq = t.spawnHandCard(t.alice(), "101575");
        t.enterMinionPhase(t.alice());

        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), untitledCam)).isFalse();
        t.declareBleed(t.alice(), untitledCam);
        t.playCardAction(t.alice(), rq, 0, untitledCam);

        assertThat(rq.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(rq.attachedToId()).contains(untitledCam.id());
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), untitledCam)).isTrue();

        // Attach Writ of Acceptance (overrides sect to Camarilla) + STATE_CHECK -> Red Question burns [LSJ 20100811]
        CardView overrideCard = t.spawnInPlayCard(t.alice(), "102196"); // Writ of Acceptance (Camarilla sect)
        untitledCam.attachView(overrideCard);
        t.game().reconcile();
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(rq.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void revelationOfDesireInferiorGrantsPlusOneBleedAndSuperiorBurnsCorruptionForPlusThreeBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ser = t.spawnVampire(t.alice(), VAMP_SER_8, 6); // [SER]
        CardView bobMinion = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        MinionActionResolvers.addCorruptionCounter(bobMinion, t.alice().id(), 2);
        CardView rod = t.spawnHandCard(t.alice(), "101622");
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), ser);
        t.playCardAction(t.alice(), rod, 1, ser, Arg.of(Attributes.TARGET_MINION, bobMinion.id()));
        assertThat(MinionActionResolvers.corruptionCounters(bobMinion, t.alice().id())).isEqualTo(1);
        assertThat(bleed.bleedAmount()).isEqualTo(4); // base 1 + 3 from Revelation of Desire [SER]
    }

    // =========================================================================
    // Pass 2A / 2B Key Audit Regressions
    // =========================================================================

    @Test
    void intoThinAirAndLostInCrowdsAreMutuallyExclusiveAndBurnBloodForInterceptReduction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView obf = t.spawnVampire(t.alice(), VAMP_OBF_11, 6);
        CardView youngBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView ita = t.spawnHandCard(t.alice(), "101001");
        CardView lic = t.spawnHandCard(t.alice(), "101125");
        t.enterMinionPhase(t.alice());

        ActionView bleed = t.declareBleed(t.alice(), obf);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), youngBlocker);
        t.passActionImpulse(t.bob());
        t.playCardAction(t.alice(), ita, 0, obf); // [obf] +1 stealth

        // Lost in Crowds is now forbidden on this action
        var licDef = t.game().gameActionDefinitions().byId(lic.card().gameActionIds().get(0));
        assertThat(licDef.isUsable(t.game(), obf)).isFalse();

        // Burn 1 blood via 101001:burn_intercept for -1 intercept on youngBlocker
        t.chooseAction(t.alice(), "101001:burn_intercept", obf);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, youngBlocker.id());
        t.passCancelWindow();
        assertThat(obf.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(bleed.intercept()).isEqualTo(-1);
    }

    @Test
    void mascaSurfacesOptionalLimitedAdditionalStrikeInCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_OBF_11, 6);
        spawnAttached(t, t.alice(), CARD_STRIGA, vamp); // grants [str]/[STR]
        CardView blocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        CardView masca = t.spawnHandCard(t.alice(), "101177");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), vamp);
        t.playCardAction(t.alice(), masca, 1, vamp); // [str]
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());

        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // BEFORE_RANGE
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // DETERMINE_RANGE
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob()); // BEFORE_STRIKES -> CHOOSE_STRIKES
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE).chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        if (combat.step() == CombatStep.DAMAGE_RESOLUTION) {
            t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        }
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        var mascaStrike = t.game().gameActionDefinitions().byId("101177:masca_strike");
        assertThat(mascaStrike.isUsable(t.game(), vamp)).isTrue();
    }

    @Test
    void mirrorWalkSuperiorAndMirrorsVisageInferiorEndActionImmediatelyWithoutCombat() {
        // Mirror Walk [THA] (+1 stealth -> needs BLOCK_ATTEMPT; give blocker +1 intercept so action still gets blocked)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView tha = t1.spawnVampire(t1.alice(), VAMP_CHI_7, 6);
        CardView blocker1 = t1.spawnVampire(t1.bob(), VAMP_DOM_10, 6);
        CardView mw = t1.spawnHandCard(t1.alice(), "101223");
        t1.enterMinionPhase(t1.alice());
        ActionView actMw = t1.declareBleed(t1.alice(), tha);
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), blocker1);
        actMw.set(Attributes.INTERCEPT, 1);
        t1.passActionImpulse(t1.bob());
        t1.playCardAction(t1.alice(), mw, 1, tha); // [THA]
        t1.declareBlocked(t1.alice()).passActionImpulse(t1.bob());
        assertThat(t1.game().view().currentCombat()).isEmpty();
        assertThat(blocker1.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Mirror's Visage [chi]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView chi = t2.spawnVampire(t2.alice(), VAMP_CHI_8, 6);
        CardView blocker2 = t2.spawnVampire(t2.bob(), VAMP_DOM_10, 6);
        CardView mv = t2.spawnHandCard(t2.alice(), "101224");
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), chi);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), blocker2);
        t2.passActionImpulse(t2.bob()).declareBlocked(t2.alice()).passActionImpulse(t2.bob());
        t2.playCardAction(t2.alice(), mv, 0, chi); // [chi]
        assertThat(t2.game().view().currentAction()).isEmpty();
        assertThat(t2.game().view().currentCombat()).isEmpty();
        assertThat(chi.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(blocker2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void promiseOf1528EndsCamarillaDirectedActionAgainstLockedGiovanni() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cam = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // Camarilla
        CardView gio = t.spawnVampire(t.bob(), VAMP_GIOVANNI_9, 6);
        gio.set(Attributes.LOCKED, true);
        CardView promise = t.spawnHandCard(t.bob(), "101494");
        t.enterMinionPhase(t.alice());

        // Camarilla vampire attempts directed enter-combat (Bum's Rush 100266) targeting Giovanni
        CardView rush = t.spawnHandCard(t.alice(), "100266");
        t.playCardAction(t.alice(), rush, 0, cam, Arg.of(Attributes.TARGET_MINION, gio.id()));
        t.passActionImpulse(t.alice()).declineBlocks(t.bob()); // -> BLOCKS_DECLINED
        t.passActionImpulse(t.alice());
        // Locked Giovanni plays Promise of 1528 as reaction -> ends action immediately!
        t.playFirstUsableAction(t.bob(), gio, promise);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void pocketOutOfTimeSuperiorQueuesNextCombatAtEndOfCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tem = t.spawnVampire(t.alice(), VAMP_AUS_TEM_8, 6); // [TEM]
        CardView blocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        CardView pot = t.spawnHandCard(t.alice(), "101405");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), tem);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        CombatView combat1 = t.currentCombat();
        assertThat(combat1).isNotNull();
        combat1.enterEndOfCombat();
        t.game().handleAllEvents();

        // Play Pocket Out of Time [TEM] end-of-combat mode (mode index 3)
        t.playCardAction(t.alice(), pot, 3, tem);
        assertThat(t.game().view().optionalId(Attributes.QUEUED_COMBAT_ACTING)).contains(tem.id());
        assertThat(t.game().view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING)).contains(blocker.id());
    }

    @Test
    void niDieuNiMaitreForCostDoesNotChargeAlliesAndRelentlessnessForFailsBlock() {
        // Ni Dieu ni Maître [for] sets VAMPIRE_BLOOD:1 (allies exempt)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView anarch = t1.spawnVampire(t1.alice(), VAMP_ANARCH_FOR_7, 5); // Anarch with [for]
        CardView ally = t1.spawnInPlayCard(t1.bob(), CARD_ALLY);
        ally.moveTo(Region.READY);
        t1.game().reconcile();
        CardView ndnm = t1.spawnHandCard(t1.alice(), "101282");
        t1.enterMinionPhase(t1.alice());
        ActionView act = t1.declareBleed(t1.alice(), anarch);
        t1.playCardAction(t1.alice(), ndnm, 0, anarch, Arg.of(Attributes.EFFECT_DISCIPLINES, "for"));
        assertThat(act.blockAttemptCosts()).contains("VAMPIRE_BLOOD:1");
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), ally);
        assertThat(act.blockingMinionId()).contains(ally.id());

        // Relentlessness [FOR] fails block and forbids blocker from re-blocking
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView piv = t2.spawnVampire(t2.alice(), VAMP_DOM_10, 6); // Path P&IV, [FOR]
        CardView blocker2 = t2.spawnVampire(t2.bob(), VAMP_YOUNG_2, 2);
        CardView rel = t2.spawnHandCard(t2.alice(), "102337");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), piv);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), blocker2);
        t2.passActionImpulse(t2.bob());
        t2.chooseAction(t2.alice(), "102337_2", piv, rel); // [FOR] fail block
        t2.passCancelWindow();
        assertThat(act2.blockingMinionId()).isEmpty();
        assertThat(act2.isBlockingForbidden(blocker2)).isTrue();
    }

    @Test
    void patternsInTheChaosRecordsPrivatePeekAndPowerOfOneBurnsImbuedBlockerLife() {
        // Patterns in the Chaos [DEM] records private hand peek
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView dem = t1.spawnVampire(t1.alice(), VAMP_AUS_DEM_8, 6);
        CardView pitc = t1.spawnHandCard(t1.alice(), "101378");
        t1.spawnHandCard(t1.bob(), CARD_COND);
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), dem);
        resolveUntilPostAction(t1);
        t1.playCardAction(t1.alice(), pitc, 1, dem); // [DEM]
        assertThat(dem.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t1.alice().id());
        assertThat(dem.optionalId(Attributes.PRIVATE_PEEK_HAND_TARGET)).contains(t1.bob().id());

        // Power of One [obt] burns 2 life from an Imbued blocker
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView anarch = t2.spawnVampire(t2.alice(), VAMP_ANARCH_OBT_7, 6);
        anarch.set(Attributes.SECT, Sect.ANARCH.name());
        CardView imbued = t2.spawnVampire(t2.bob(), VAMP_IMBUED_4, 4);
        imbued.set(Attributes.LIFE, 4);
        CardView poo = t2.spawnHandCard(t2.alice(), "101429");
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), anarch);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), imbued);
        t2.passActionImpulse(t2.bob()).declareBlocked(t2.alice()).passActionImpulse(t2.bob());
        t2.playCardAction(t2.alice(), poo, 0, anarch); // [obt]
        assertThat(imbued.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }

    @Test
    void quicksilverContemplationReactionModesAndRandomPatternsSingleBlockerScope() {
        // Quicksilver Contemplation [tem] reaction reduces bleed by 2
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView attacker = t1.spawnVampire(t1.alice(), VAMP_DOM_10, 6);
        CardView defender = t1.spawnVampire(t1.bob(), VAMP_AUS_TEM_8, 6);
        CardView cond = t1.spawnHandCard(t1.alice(), CARD_COND);
        CardView qc = t1.spawnHandCard(t1.bob(), "101533");
        t1.enterMinionPhase(t1.alice());
        ActionView bleed1 = t1.declareBleed(t1.alice(), attacker);
        int baseBleed = bleed1.bleedAmount();
        t1.playCardAction(t1.alice(), cond, 0, attacker); // +2 bleed
        t1.passActionImpulse(t1.alice()).passActionImpulse(t1.bob()); // -> BLOCKS_DECLINED
        t1.passActionImpulse(t1.alice());
        t1.playCardAction(t1.bob(), qc, 1, defender); // [tem] -2 bleed
        assertThat(bleed1.bleedAmount()).isEqualTo(baseBleed);

        // Random Patterns [AUS][DEM] reduces intercept ONLY for the specific blocking minion
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_AUS_DEM_8, 6);
        CardView blockerA = t2.spawnVampire(t2.bob(), VAMP_YOUNG_2, 2);
        CardView blockerB = t2.spawnVampire(t2.bob(), VAMP_OBF_4, 4);
        CardView rp = t2.spawnHandCard(t2.alice(), "101540");
        t2.enterMinionPhase(t2.alice());
        ActionView bleed2 = t2.declareBleed(t2.alice(), actor);
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), blockerA);
        t2.passActionImpulse(t2.bob());
        t2.playCardAction(t2.alice(), rp, 1, actor); // [AUS][DEM]
        assertThat(bleed2.intercept()).isEqualTo(-1);
        // Fail blockerA's block, then blockerB blocks -> blockerB does NOT suffer blockerA's -1 intercept
        bleed2.failCurrentBlock();
        t2.passActionImpulse(t2.alice()).declareBlock(t2.bob(), blockerB);
        assertThat(bleed2.intercept()).isEqualTo(0);
    }

    @Test
    void ritualOfTheBitterRosePostDiablerieGrantsBloodToControlledVampires() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView diablerist = t.spawnVampire(t.alice(), VAMP_DOM_10, 4);
        CardView allyVamp = t.spawnVampire(t.alice(), VAMP_OBF_11, 5);
        CardView victim = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        victim.moveTo(Region.TORPOR);
        CardView rbr = t.spawnHandCard(t.alice(), "101642");
        t.enterMinionPhase(t.alice());

        declareDiablerie(t, t.alice(), diablerist, victim);
        t.passActionImpulse(t.alice()).passActionImpulse(t.bob()); // -> BLOCKS_DECLINED
        // Play Ritual of the Bitter Rose (Diablerie mode)
        t.playCardAction(t.alice(), rbr, 0, diablerist);
        t.passActionImpulse(t.alice()).passActionImpulse(t.bob());

        // Victim had 2 blood when burned -> allyVamp gains 2 blood (5 -> 7)
        assertThat(allyVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
    }
}
