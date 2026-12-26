package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.master.MasterShard3StubHelpersH;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Masters Shard 3
 * ({@code MasterCardsEtoH.java}: {@code Ebony Fox Hunt} {@code 100606} through
 * {@code The Hunt Club} {@code 100946}), covering all 19 newly implemented stubs
 * and the highest-impact substantive remediations and official rulings.
 */
class MasterShard3AuditRegressionTest {

    // Verified KRCG crypt card IDs (.cache/vtes.json)
    private static final String VAMP_VENTRUE = "200040";             // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_VENTRUE_PRINCE_8 = "201529";    // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_VENTRUE_ANTI = "200198";        // Billy (Sabbat Ventrue antitribu, cap 5)
    private static final String VAMP_TREMERE_CAM = "201623";         // Abraham DuSable (Camarilla Tremere, cap 8)
    private static final String VAMP_TREMERE_CAP7 = "200025";        // Aidan Lyle (Camarilla Tremere, cap 7)
    private static final String VAMP_GANGREL = "200077";             // Anastasia Grey (Camarilla Gangrel, cap 3)
    private static final String VAMP_GANGREL_ANTI = "200197";        // Bill Butler (Sabbat Gangrel antitribu, cap 3)
    private static final String VAMP_MINISTRY_6 = "200029";          // Aisha (Independent Ministry, cap 6)
    private static final String VAMP_MINISTRY_10 = "200294";         // Count Jocalo (Independent Ministry, cap 10)
    private static final String VAMP_SABBAT_CAP4 = "200002";         // Aaron Bathurst (Sabbat Nosferatu antitribu, cap 4)
    private static final String VAMP_CAP4_DOM = "200045";            // Aleph (cap 4, dom/AUS)
    private static final String VAMP_ANARCH_1 = "200076";            // Anarch Convert (Anarch, cap 1)
    private static final String VAMP_ANARCH_7 = "200039";            // Alabástrom (Anarch Gargoyle, cap 7)
    private static final String VAMP_TOR_ANTI_UNTITLED = "200067";   // Amber (Sabbat Toreador antitribu, cap 5, untitled)
    private static final String VAMP_TOR_ANTI_BISHOP = "200617";     // Ian Wallingford (Sabbat Toreador antitribu Bishop, cap 6)
    private static final String VAMP_PRINCE_LONDON_1 = "200377";     // Dr. John Dee (Camarilla Tremere Prince of London, cap 9)
    private static final String VAMP_PRINCE_LONDON_2 = "201139";     // Queen Anne (Camarilla Ventrue Prince of London, cap 10)
    private static final String VAMP_LASOMBRA_PRINCE = "201575";     // Alicia Cortez (Camarilla Lasombra Prince, cap 8)
    private static final String VAMP_JUSTICAR = "200060";            // Alonso Petrodon (Camarilla Nosferatu Justicar, cap 10)
    private static final String VAMP_GIOVANNI = "200010";            // Accorri Giovanni (Independent Giovanni, cap 6)
    private static final String VAMP_LAIBON = "200023";              // Agru Kabera (Laibon Ishtarri, cap 6, no hunt stealth)
    private static final String VAMP_CARDINAL_10 = "201733";         // Aaradhya, The Callous Tyrant (Sabbat Cardinal, cap 10)
    private static final String VAMP_DAUGHTER = "200091";            // Angela Preston (Camarilla Daughter of Cacophony, cap 5)
    private static final String VAMP_TZIMISCE_INF_VIC = "201512";    // America Johnson (Sabbat Tzimisce, cap 4, vic/AUS)
    private static final String VAMP_SALUBRI = "201663";             // Abaddon (Salubri, cap 8)

    // Verified KRCG library card IDs (.cache/vtes.json)
    private static final String CARD_ASCENDANCE = "100104";          // Ascendance (Master)
    private static final String CARD_GOVERN = "100845";              // Govern the Unaligned (Action, [dom])
    private static final String CARD_KINDRED_SEGREGATION = "101053"; // Kindred Segregation (Political Action)
    private static final String CARD_BECOMING_ENNOIA = "100148";     // Becoming of Ennoia (Event: Gehenna)
    private static final String CARD_BLACK_SPIRAL_BUDDY = "100170";  // Black Spiral Buddy (Ally: Werewolf)
    private static final String CARD_SAULOTS_WISDOM = "102258";      // Saulot's Guiding Wisdom (Master: Archetype, 1 pool)
    private static final String CARD_AYE = "100120";                 // Aye (Master: Trifle, Laibon)
    private static final String CARD_MAGNUM = "100001";              // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_CHOIR = "100345";               // Choir (Action, burns in influence phase)
    private static final String CARD_HORRID_FORM = "100934";         // Horrid Form (Combat, [vic]/[VIC], 1 blood)
    private static final String CARD_SPORT_BIKE = "101856";          // Sport Bike (Equipment: Vehicle)
    private static final String CARD_HAWG = "100898";                // Hawg (Equipment: Vehicle)

    @Test
    void all78MasterShard3CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard3Ids = List.of(
                // Part 1 (35)
                "100606", "100609", "100616", "100620", "100629", "100630", "100631", "100632",
                "100636", "100646", "100654", "100656", "100662", "100667", "100676", "100691",
                "100698", "102289", "100710", "100721", "100722", "100723", "100724", "100728",
                "100740", "102354", "100766", "100774", "100775", "100777", "102323", "100779",
                "100785", "100787", "100791",
                // Part 2 (35)
                "100793", "100794", "100798", "100799", "100800", "100803", "100804", "100805",
                "100807", "100809", "100824", "100826", "100830", "100831", "100837", "100839",
                "100842", "100843", "100848", "100853", "100860", "100866", "100869", "100870",
                "100871", "100872", "100876", "100880", "100883", "100884", "102226", "100895",
                "100897", "100906", "100908",
                // Part 3 (8)
                "100926", "100938", "100939", "100940", "100942", "100943", "100945", "100946");
        assertThat(shard3Ids).hasSize(78);

        for (String id : shard3Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Key uniqueness, location, OOT, trifle, boon, archetype, and hunting-ground traits
        for (String uniqueId : List.of(
                "100630", "100631", "100646", "100654", "100656", "100779", "100830",
                "100837", "100848", "100871", "100895", "100908", "100926", "100938", "100943", "100946")) {
            assertThat(t.cards().byId(uniqueId).isUnique()).as("Card %s unique", uniqueId).isTrue();
        }
        assertThat(t.cards().byId("100876").isUnique()).as("Hackerspace is non-unique").isFalse();
        for (String locId : List.of(
                "100630", "100631", "100646", "100779", "100848", "100871", "100876", "100908", "100926", "100938")) {
            assertThat(t.cards().byId(locId).isLocation()).as("Card %s location", locId).isTrue();
        }
        for (String ootId : List.of("100606", "100636", "100676", "100791", "100805", "100883")) {
            assertThat(t.cards().byId(ootId).hasSubtype("Out-of-turn")).as("Card %s OOT", ootId).isTrue();
        }
        for (String trifleId : List.of("100662", "100691", "102289", "100728", "100798", "100880", "100884")) {
            assertThat(t.cards().byId(trifleId).isTrifle()).as("Card %s trifle", trifleId).isTrue();
        }
        assertThat(t.cards().byId("100676").isBoon()).isTrue();
        assertThat(t.cards().byId("100871").isHuntingGround()).isTrue();
        assertThat(t.cards().byId("100872").isArchetype()).isTrue();
    }

    // =========================================================================
    // 1. E–F Stubs & Key Remediations
    // =========================================================================

    @Test
    void elysiumSforzescoCastleKeepsUnlockedBlockerUnlockedAgainstCamarillaTremere() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tremere = t.spawnVampire(t.alice(), VAMP_TREMERE_CAM, 6); // Camarilla Tremere
        CardView sabbat = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP4, 4);  // Non-Camarilla
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView castle = t.spawnHandCard(t.bob(), "100630");

        t.enterMasterPhase(t.bob(), 1);
        int bobPoolBefore = t.bob().pool();
        t.playMaster(t.bob(), castle);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(castle.region()).isEqualTo(Region.IN_PLAY);

        // Alice bleeds Bob with Camarilla Tremere; Bob blocks with unlocked Alan Sovereign
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), tremere);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice()); // enters ACTION_BLOCKED with impulse on Bob
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);

        // Bob activates Elysium: Sforzesco Castle instead of locking blocker
        assertThat(t.game().gameActionDefinitions().byId("100630:keep_unlocked")
                .isUsable(t.game(), castle, blocker)).isTrue();
        t.playAction(t.bob(), "100630:keep_unlocked", blocker, castle);
        assertThat(castle.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Advance into combat: blocker stays UNLOCKED!
        t.passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveHandStrikeCombat();

        // Non-Camarilla attacker: Sforzesco Castle reaction is NOT usable
        castle.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), sabbat);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100630:keep_unlocked")
                .isUsable(t.game(), castle, blocker)).isFalse();
    }

    @Test
    void elysiumTheArboretumEndsCamarillaCombatBeforeRangeAndBurnsViaCamarillaReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceCam = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5);
        CardView bobCam = t.spawnVampire(t.bob(), VAMP_TREMERE_CAM, 6);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP4, 4);
        CardView arboretum = t.spawnHandCard(t.alice(), "100631");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), arboretum);
        assertThat(arboretum.region()).isEqualTo(Region.IN_PLAY);

        // Camarilla vs Camarilla combat -> lock Arboretum in BEFORE_RANGE to end combat cleanly
        t.enterMinionPhase(t.alice());
        CombatView combat = t.bleedAndBlock(t.alice(), aliceCam, t.bob(), bobCam);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t.passCombatImpulseTo(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100631:end_combat")
                .isUsable(t.game(), arboretum, t.alice())).isTrue();
        t.playAction(t.alice(), "100631:end_combat", t.alice(), arboretum);
        assertThat(arboretum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentCombat().orElseThrow().step()).isEqualTo(CombatStep.END_OF_ROUND);
        t.resolveHandStrikeCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Camarilla referendum to burn Arboretum (political action; non-Camarilla rejected)
        bobCam.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("100631:burn")
                .isAssignable(t.game(), bobSabbat)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("100631:burn")
                .isUsable(t.game(), arboretum, bobCam)).isTrue();
        t.playAction(t.bob(), "100631:burn", bobCam, arboretum);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.POLITICAL);
        assertThat(t.currentAction().stealth()).isGreaterThanOrEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        assertThat(t.game().referendumDefinitions().findById("100631:burn:ref")).isPresent();
    }

    @Test
    void ennoiasTheaterGrantsGangrelHandSizeAndInfluenceTransfer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gangrel = t.spawnVampire(t.alice(), VAMP_GANGREL, 3);
        CardView uncVamp = t.spawnUncontrolled(t.alice(), VAMP_GANGREL_ANTI, 0);
        CardView theater = t.spawnHandCard(t.alice(), "100646");
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_ASCENDANCE);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_ASCENDANCE);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), theater);
        assertThat(theater.region()).isEqualTo(Region.IN_PLAY);
        assertThat(gangrel.isInPlay()).isTrue();

        // Mode 1: Lock for +1 hand size this turn and draw up to new hand size
        int baseHandSize = t.alice().effectiveHandSize();
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100646:hand_size", t.alice(), theater);
        assertThat(theater.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(baseHandSize + 1);
        assertThat(libCard.region()).isEqualTo(Region.HAND);

        // Mode 2: Unlock and lock during own influence phase for +1 transfer
        theater.set(Attributes.LOCKED, false);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 1);
        t.playAction(t.alice(), "100646:transfer", t.alice(), theater);
        assertThat(theater.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().transfers()).isEqualTo(2);

        // Verify the extra transfer can actually move blood to an uncontrolled vampire
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), StandardGameActions.INFLUENCE_TO, uncVamp, null, Arg.of(Attributes.AMOUNT, "1"));
        assertThat(uncVamp.blood()).isEqualTo(1);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(t.alice().transfers()).isEqualTo(1);
    }

    @Test
    void ephorGrantsPassiveInterceptAndVoteAndForcesContestedTitleYield() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView smallVentrue = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5);           // cap 6 (ineligible host)
        CardView bigVentrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 6);    // cap 8 (eligible host)
        CardView prince1 = t.spawnVampire(t.alice(), VAMP_PRINCE_LONDON_1, 6);        // Prince of London
        CardView prince2 = t.spawnVampire(t.bob(), VAMP_PRINCE_LONDON_2, 6);          // Prince of London (contests!)
        t.game().checkTitleContest(prince1);
        t.game().checkTitleContest(prince2);
        t.game().reconcile();
        assertThat(prince1.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(prince2.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();

        CardView ephor = t.spawnHandCard(t.alice(), "100654");
        int baseIntercept = bigVentrue.integerValue(Attributes.INTERCEPT, 0).value();
        int baseVotes = bigVentrue.integerValue(Attributes.VOTES, 0).value();

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), ephor, Arg.of(Attributes.TARGET_MINION, bigVentrue));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(ephor.attachedToId()).contains(bigVentrue.id());
        // Passive +1 intercept and +1 vote on attached Ventrue; none on smallVentrue
        assertThat(bigVentrue.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(baseIntercept + 1);
        assertThat(bigVentrue.integerValue(Attributes.VOTES, 0).value()).isEqualTo(baseVotes + 1);
        assertThat(smallVentrue.integerValue(Attributes.INTERCEPT, 0).value()).isZero();

        // Attached Ventrue forces Bob's Prince of London to yield contested title as +1 stealth (D) action
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100654:yield_title", bigVentrue, ephor,
                Arg.of(Attributes.TARGET_MINION, prince2));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();

        // Bob's Queen Anne lost her title immediately; Dr. John Dee regains uncontested title on Alice's next unlock
        assertThat(prince2.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(prince2.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        t.advanceToNextUnlock(t.alice());
        assertThat(prince1.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
    }

    @Test
    void theErciyesFragmentsStoresPreyAshHeapCardPlaysAsFromHandRemovedOnBurnAndStealsWithCapOver4() {
        // Case 1: Store prey's ash heap library card and play it as if from hand (removed from game when burned)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_PRINCE_8, 6); // DOM
        CardView fragments1 = t1.spawnHandCard(t1.alice(), "100656");
        CardView preyGovern = t1.spawnAshHeapCard(t1.bob(), CARD_GOVERN);

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), fragments1);
        assertThat(fragments1.region()).isEqualTo(Region.IN_PLAY);

        t1.playAction(t1.alice(), "100656:store", t1.alice(), fragments1,
                Arg.of(Attributes.TARGET_CARD, preyGovern));
        assertThat(fragments1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(preyGovern.region()).isEqualTo(Region.REMOVED);
        assertThat(preyGovern.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)).isTrue();
        assertThat(preyGovern.optionalBoolean(Attributes.REMOVE_FROM_GAME_WHEN_BURNED, false)).isTrue();
        assertThat(preyGovern.attachedToId()).contains(fragments1.id());

        // Play the stored Govern ([dom] +2 bleed) as if from hand -> resolves and is REMOVED from game when burned!
        t1.enterMinionPhase(t1.alice());
        int bobPoolBefore = t1.bob().pool();
        t1.playCardAction(t1.alice(), preyGovern, 0, aliceVamp);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(preyGovern.region()).isEqualTo(Region.REMOVED);

        // Case 2: Steal The Erciyes Fragments and its stored card (requires capacity > 4)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bobCap4 = t2.spawnVampire(t2.bob(), VAMP_CAP4_DOM, 4); // cap 4 (ineligible for steal!)
        CardView bobCap6 = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);  // cap 6 (eligible for steal!)
        CardView fragments2 = t2.attachInPlayCard(t2.alice(), t2.alice(), "100656");
        CardView preyAscendance = t2.spawnAshHeapCard(t2.bob(), CARD_ASCENDANCE);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "100656:store", t2.alice(), fragments2,
                Arg.of(Attributes.TARGET_CARD, preyAscendance));
        assertThat(preyAscendance.attachedToId()).contains(fragments2.id());

        t2.enterMinionPhase(t2.bob());
        // Cap 4 vampire cannot steal The Erciyes Fragments
        assertThat(t2.game().gameActionDefinitions().byId("100656:steal")
                .isAssignable(t2.game(), bobCap4)).isFalse();
        // Cap 6 vampire steals The Erciyes Fragments and its stored card
        assertThat(t2.game().gameActionDefinitions().byId("100656:steal")
                .isUsable(t2.game(), fragments2, bobCap6)).isTrue();
        t2.playAction(t2.bob(), "100656:steal", bobCap6, fragments2);
        assertThat(t2.currentAction().isDirected()).isTrue();
        t2.resolveCurrentActionUnblocked();
        assertThat(fragments2.controllerId()).isEqualTo(t2.bob().id());
        assertThat(preyAscendance.controllerId()).isEqualTo(t2.bob().id());
    }

    @Test
    void theEternalsOfSiriusBothModesAndPayCostSurvivalAtFourPool() {
        // Mode 1 [LSJ 20020620]: Paying 4 pool from EXACTLY 4 pool survives because +5 pool resolves before state check
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_MINISTRY_6, 4);
        CardView eternals1 = t1.spawnHandCard(t1.alice(), "100667");
        t1.alice().set(Attributes.POOL, 4);
        t1.enterMasterPhase(t1.alice(), 1);

        t1.playCardAction(t1.alice(), eternals1, 0, t1.alice());
        assertThat(t1.alice().isOusted()).isFalse();
        assertThat(t1.alice().pool()).isEqualTo(5); // 4 - 4 + 5 = 5!
        assertThat(eternals1.region()).isEqualTo(Region.ASH_HEAP);

        // Mode 2: Add 5 blood to uncontrolled Ministry with capacity 9+ (rejects cap 6 Ministry)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView uncSmallMinistry = t2.spawnUncontrolled(t2.alice(), VAMP_MINISTRY_6, 0);
        CardView eternals2 = t2.spawnHandCard(t2.alice(), "100667");
        t2.enterMasterPhase(t2.alice(), 1);
        String mode2Id = eternals2.card().gameActionIds().get(1);
        assertThat(t2.game().gameActionDefinitions().byId(mode2Id)
                .isUsable(t2.game(), eternals2, t2.alice())).isFalse();
        assertThat(uncSmallMinistry.blood()).isZero();

        CardView uncBigMinistry = t2.spawnUncontrolled(t2.alice(), VAMP_MINISTRY_10, 1); // cap 10
        assertThat(t2.game().gameActionDefinitions().byId(mode2Id)
                .isUsable(t2.game(), eternals2, t2.alice())).isTrue();
        int poolBefore = t2.alice().pool();
        t2.playCardAction(t2.alice(), eternals2, 1, t2.alice(),
                Arg.of(Attributes.TARGET_MINION, uncBigMinistry));
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 4);
        assertThat(uncBigMinistry.blood()).isEqualTo(6); // 1 + 5
    }

    @Test
    void extremisBoonBiddingTransferStealPoolAndSixPoolBurn() {
        CardTestHarness t = CardTestHarness.threePlayer(); // Alice -> Bob -> Carol -> Alice
        CardView boon = t.spawnHandCard(t.alice(), "100676");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        // Out-of-turn usability requires being ousted (pool <= 0 or EXTREMIS_BOON_TARGET)
        t.enterMinionPhase(t.bob());
        t.game().view().setPriorityPlayer(t.alice().id());
        assertThat(t.game().gameActionDefinitions().byId("100676")
                .isUsable(t.game(), boon, t.alice())).isFalse(); // Not being ousted at 20 pool!

        t.alice().set(Attributes.POOL, 0);
        t.game().reconcile();
        assertThat(t.game().gameActionDefinitions().byId("100676")
                .isUsable(t.game(), boon, t.alice())).isTrue();

        // Exercise full multi-step clockwise bidding via EXTREMIS_BOON_TARGET intervention window
        t.alice().set(Attributes.POOL, 1);
        t.game().view().set(Attributes.EXTREMIS_BOON_TARGET, t.alice().id());
        t.game().reconcile();
        int carolPoolBefore = t.carol().pool();
        int alicePoolBeforeBid = t.alice().pool();
        t.playMaster(t.alice(), boon);
        // Bidding opens clockwise starting with Alice's prey (Bob)
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id()).isEqualTo("100676:bid");
        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.bob().id());

        // Bob bids 2, Carol outbids with 3, Bob passes (0) -> Carol wins!
        t.provideArg(t.bob(), Attributes.AMOUNT, "2");
        t.passCancelWindow();
        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.carol().id());
        t.provideArg(t.carol(), Attributes.AMOUNT, "3");
        t.passCancelWindow();
        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.bob().id());
        t.provideArg(t.bob(), Attributes.AMOUNT, "0");
        t.passCancelWindow();

        // [LSJ 20031121-1]: Winner's 3 pool transfers to Alice, Boon enters play on Alice
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 3);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeBid + 3);
        assertThat(t.alice().isOusted()).isFalse();
        assertThat(boon.region()).isEqualTo(Region.IN_PLAY);
        assertThat(boon.optionalId(Attributes.EXTREMIS_BOON_HIGH_BIDDER)).contains(t.carol().id());

        // High bidder (Carol) uses 1 MPA in her master phase to steal up to 2 pool via 100676:steal_pool
        t.alice().set(Attributes.POOL, 10);
        t.enterMasterPhase(t.carol(), 1);
        int carolBeforeSteal = t.carol().pool();
        t.playAction(t.carol(), "100676:steal_pool", t.carol(), boon, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t.carol().masterActions()).isZero();
        assertThat(t.alice().pool()).isEqualTo(8);
        assertThat(t.carol().pool()).isEqualTo(carolBeforeSteal + 2);

        // Target (Alice) gives Carol 6 pool during Alice's master phase to burn Extremis Boon via 100676:burn
        t.enterMasterPhase(t.alice(), 1);
        int carolBeforeBurn = t.carol().pool();
        t.playAction(t.alice(), "100676:burn", t.alice(), boon);
        assertThat(t.alice().pool()).isEqualTo(2);
        assertThat(t.carol().pool()).isEqualTo(carolBeforeBurn + 6);
        assertThat(boon.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void feralSpiritAndFestivoDelloEstintoWorkEndToEnd() {
        // 1. Feral Spirit (100721): Gangrel -> Ahrimane, Sabbat, +[spi], Sterile
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView gangrel = t1.spawnVampire(t1.alice(), VAMP_GANGREL, 3);
        CardView feral = t1.spawnHandCard(t1.alice(), "100721");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), feral, Arg.of(Attributes.TARGET_MINION, gangrel));
        assertThat(feral.attachedToId()).contains(gangrel.id());
        assertThat(gangrel.value(Attributes.CLAN).value()).isEqualTo("Ahrimane");
        assertThat(gangrel.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.SABBAT);
        assertThat(CardRequirements.hasDiscipline("spi").test(t1.game(), gangrel)).isTrue();
        assertThat(gangrel.booleanValue(Card.STERILE, false).value()).isTrue();

        // 2. Festivo dello Estinto (100723): 1 pool, once per game, Sabbat -1 hunt stealth, fill to cap, unlock burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView sabbat = t2.spawnVampire(t2.alice(), VAMP_SABBAT_CAP4, 1); // cap 4, blood 1
        CardView festivo1 = t2.spawnHandCard(t2.alice(), "100723");
        CardView festivo2 = t2.spawnHandCard(t2.alice(), "100723");
        t2.enterMasterPhase(t2.alice(), 2);
        int poolBefore = t2.alice().pool();
        t2.playMaster(t2.alice(), festivo1);
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(festivo1.region()).isEqualTo(Region.IN_PLAY);
        // Once per game: second copy is unusable
        assertThat(t2.game().gameActionDefinitions().byId("100723")
                .isUsable(t2.game(), festivo2, t2.alice())).isFalse();

        // Sabbat hunt gets -1 stealth (1 base hunt stealth - 1 Festivo = 0) and fills to full capacity (1 -> 4)
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.HUNT, sabbat, null);
        assertThat(t2.currentAction().stealth()).isZero();
        t2.resolveCurrentActionUnblocked();
        assertThat(sabbat.blood()).isEqualTo(4);

        // Burns via mandatory unlock-phase action during controller's next unlock phase
        t2.advanceToNextUnlock(t2.alice());
        assertThat(t2.game().view().canEndCurrentPhase()).isFalse();
        t2.playAction(t2.alice(), "100723:unlock_burn", t2.alice(), festivo1);
        assertThat(festivo1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void fortschrittLibraryFoundationExhibitFramingAnAncientGrudgeAndFromASinkingShip() {
        // 1. Fortschritt Library (100775): once-per-game Gehenna event fetch from library
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView fort1 = t1.spawnHandCard(t1.alice(), "100775");
        CardView fort2 = t1.spawnHandCard(t1.alice(), "100775");
        CardView gehenna = t1.spawnLibraryCard(t1.alice(), CARD_BECOMING_ENNOIA);
        t1.spawnLibraryCard(t1.alice(), CARD_ASCENDANCE);
        t1.enterMasterPhase(t1.alice(), 2);
        t1.playMaster(t1.alice(), fort1, Arg.of(Attributes.TARGET_CARD, gehenna));
        assertThat(gehenna.region()).isEqualTo(Region.HAND);
        assertThat(t1.game().gameActionDefinitions().byId("100775")
                .isUsable(t1.game(), fort2, t1.alice())).isFalse();

        // 2. Foundation Exhibit (100779): +1 vote to non-titled Toreador antitribu only + 1-blood (D) burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView untitledTor = t2.spawnVampire(t2.alice(), VAMP_TOR_ANTI_UNTITLED, 4);
        CardView bishopTor = t2.spawnVampire(t2.alice(), VAMP_TOR_ANTI_BISHOP, 5);
        CardView burner = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView exhibit = t2.spawnHandCard(t2.alice(), "100779");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), exhibit);
        assertThat(untitledTor.integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);
        assertThat(bishopTor.integerValue(Attributes.VOTES, 0).value()).isZero(); // Titled -> NO +1 bonus vote!
        t2.enterMinionPhase(t2.bob());
        int burnerBloodBefore = burner.blood();
        t2.playAction(t2.bob(), "100779:burn", burner, exhibit);
        assertThat(t2.currentAction().isDirected()).isTrue();
        t2.resolveCurrentActionUnblocked();
        assertThat(exhibit.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(burner.blood()).isEqualTo(burnerBloodBefore - 1);

        // 3. Framing an Ancient Grudge (100787): Ventrue antitribu; free for Prince, 3 pool for Justicar
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        t3.spawnVampire(t3.alice(), VAMP_VENTRUE_ANTI, 5);
        CardView prince = t3.spawnVampire(t3.bob(), VAMP_LASOMBRA_PRINCE, 6);
        CardView justicar = t3.spawnVampire(t3.bob(), VAMP_JUSTICAR, 6);
        CardView frame1 = t3.spawnHandCard(t3.alice(), "100787");
        CardView frame2 = t3.spawnHandCard(t3.alice(), "100787");
        t3.enterMasterPhase(t3.alice(), 2);
        int poolBeforePrince = t3.alice().pool();
        t3.playMaster(t3.alice(), frame1, Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(t3.alice().pool()).isEqualTo(poolBeforePrince);
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        t3.playMaster(t3.alice(), frame2, Arg.of(Attributes.TARGET_MINION, justicar));
        assertThat(t3.alice().pool()).isEqualTo(poolBeforePrince - 3);
        assertThat(justicar.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // 4. From a Sinking Ship (100793): steals cap <= 6 minion from player with <= 3 pool + once per game
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView bobBig = t4.spawnVampire(t4.bob(), VAMP_TREMERE_CAP7, 5); // cap 7 (ineligible!)
        CardView bobSmall = t4.spawnVampire(t4.bob(), VAMP_VENTRUE, 5);    // cap 6 (eligible!)
        CardView ship1 = t4.spawnHandCard(t4.alice(), "100793");
        CardView ship2 = t4.spawnHandCard(t4.alice(), "100793");
        t4.bob().set(Attributes.POOL, 4);
        t4.enterMasterPhase(t4.alice(), 2);
        assertThat(t4.game().gameActionDefinitions().byId("100793")
                .isUsable(t4.game(), ship1, t4.alice())).isFalse(); // Bob has 4 pool (> 3)

        t4.bob().set(Attributes.POOL, 3);
        int alicePoolBefore = t4.alice().pool();
        t4.playMaster(t4.alice(), ship1, Arg.of(Attributes.TARGET_MINION, bobSmall));
        assertThat(t4.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(bobSmall.controllerId()).isEqualTo(t4.alice().id());
        assertThat(bobBig.controllerId()).isEqualTo(t4.bob().id());
        // Once per game: second copy is unusable
        assertThat(t4.game().gameActionDefinitions().byId("100793")
                .isUsable(t4.game(), ship2, t4.alice())).isFalse();
    }

    // =========================================================================
    // 2. G Stubs & Key Remediations
    // =========================================================================

    @Test
    void galaricsLegacyMakesVampireAnarchAndBurnsOnSectChange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5); // Camarilla, untitled
        CardView legacy = t.spawnHandCard(t.alice(), "100798");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), legacy, Arg.of(Attributes.TARGET_MINION, vamp));
        assertThat(legacy.attachedToId()).contains(vamp.id());
        assertThat(vamp.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.ANARCH);
        assertThat(t.alice().masterActions()).isEqualTo(1); // Trifle refunded MPA!

        // [LSJ 20100811]: If this vampire changes sects, burn Galaric's Legacy
        vamp.set(Attributes.SECT, Sect.CAMARILLA);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(legacy.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(vamp.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.CAMARILLA);
    }

    @Test
    void gambitAcceptedRequiresVpStealsPoolOnUnlockAndAwardsPredatorExtraVpOnOust() {
        CardTestHarness t = CardTestHarness.threePlayer(); // Alice -> Bob -> Carol -> Alice (Carol is Alice's predator)
        CardView gambit = t.spawnHandCard(t.alice(), "100799");
        CardView carolBleeder = t.spawnVampire(t.carol(), VAMP_VENTRUE, 5);

        t.enterMasterPhase(t.alice(), 1);
        // Unusable at 0 VP
        assertThat(t.game().gameActionDefinitions().byId("100799")
                .isUsable(t.game(), gambit, t.alice())).isFalse();

        // Requires >= 1 VP; loses 1 VP on play and enters play
        t.alice().set(Attributes.VICTORY_POINTS, 1);
        t.playMaster(t.alice(), gambit);
        assertThat(t.alice().victoryPoints()).isZero();
        assertThat(gambit.region()).isEqualTo(Region.IN_PLAY);

        // Unlock phase: mandatory player-ordered action moves 1 pool from prey (Bob) to controller (Alice)
        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "100799:unlock_pool", t.alice(), gambit);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // [RTR 20040501]: When Alice is ousted, predator (Carol) gains +1 additional VP (1 normal + 1 Gambit = 2 VP)
        t.alice().set(Attributes.POOL, 1);
        int carolVpBefore = t.carol().victoryPoints();
        t.enterMinionPhase(t.carol());
        t.declareBleed(t.carol(), carolBleeder);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().isOusted()).isTrue();
        assertThat(t.carol().victoryPoints()).isEqualTo(carolVpBefore + 2);
    }

    @Test
    void giovanniDiscriminationForcesGiovanniToPayOneBloodOnBlockAttempt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5);
        CardView gioWithBlood = t.spawnVampire(t.bob(), VAMP_GIOVANNI, 3);
        CardView gioDry = t.spawnVampire(t.bob(), VAMP_GIOVANNI, 0);
        CardView nonGio = t.spawnVampire(t.bob(), VAMP_VENTRUE, 0);
        CardView disc = t.spawnHandCard(t.alice(), "100830");

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), disc);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(disc.region()).isEqualTo(Region.IN_PLAY);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), bleeder);
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), bleed, bleeder, gioWithBlood)).isEqualTo(1);
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), bleed, bleeder, nonGio)).isZero();

        t.passActionImpulse(t.alice());
        // 0-blood Giovanni cannot pay 1 blood to attempt block
        assertThatThrownBy(() -> t.declareBlock(t.bob(), gioDry))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Giovanni with 3 blood pays 1 blood (3 -> 2) to attempt block
        t.declareBlock(t.bob(), gioWithBlood);
        assertThat(gioWithBlood.blood()).isEqualTo(2);
    }

    @Test
    void glassWalkerPactMovesBloodBurnsOnMasterTopDeckAndBurnsOnOpponentWerewolf() {
        // Case 1: Unlock move 1 blood + burns when top library card is a Master
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView gio = t1.spawnVampire(t1.alice(), VAMP_GIOVANNI, 3);       // cap 6, blood 3
        CardView lockedVictim = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5); // locked ready vampire
        lockedVictim.set(Attributes.LOCKED, true);
        CardView pact = t1.spawnHandCard(t1.alice(), "100837");

        t1.enterMasterPhase(t1.alice(), 1);
        int poolBefore = t1.alice().pool();
        t1.playMaster(t1.alice(), pact);
        assertThat(t1.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(pact.region()).isEqualTo(Region.IN_PLAY);

        // Fill Alice's hand to hand size (7) so draw-to-handsize does not pull library cards
        for (int i = 0; i < 7; i++) {
            t1.spawnHandCard(t1.alice(), CARD_ASCENDANCE);
        }
        // Top of library is a non-Master (Govern, index 0), followed by a Master (Ascendance, index 1)
        CardView topNonMaster = t1.spawnLibraryCard(t1.alice(), CARD_GOVERN);
        CardView nextMaster = t1.spawnLibraryCard(t1.alice(), CARD_ASCENDANCE);
        topNonMaster.set(Attributes.INDEX, 0);
        nextMaster.set(Attributes.INDEX, 1);
        t1.alice().reconcile();

        t1.enterUnlockPhase(t1.alice());
        t1.playAction(t1.alice(), "100837:move_blood", t1.alice(), pact,
                Arg.of(Attributes.TARGET_MINION, lockedVictim),
                Arg.of(Attributes.TARGET_MINION_2, gio));
        assertThat(topNonMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(lockedVictim.blood()).isEqualTo(4);
        assertThat(gio.blood()).isEqualTo(4);
        assertThat(pact.region()).isEqualTo(Region.IN_PLAY); // Non-Master -> Pact stays!

        // Second activation burns Ascendance (Master) -> blood moves AND Pact burns to ash heap!
        t1.playAction(t1.alice(), "100837:move_blood", t1.alice(), pact,
                Arg.of(Attributes.TARGET_MINION, lockedVictim),
                Arg.of(Attributes.TARGET_MINION_2, gio));
        assertThat(nextMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(lockedVictim.blood()).isEqualTo(3);
        assertThat(gio.blood()).isEqualTo(5);
        assertThat(pact.region()).isEqualTo(Region.ASH_HEAP);

        // Case 2: State-check burn if another Methuselah controls a werewolf (own werewolf does NOT burn it)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_GIOVANNI, 4);
        CardView pact2 = t2.attachInPlayCard(t2.alice(), t2.alice(), "100837");
        t2.spawnAlly(t2.alice(), CARD_BLACK_SPIRAL_BUDDY, 3);
        GameEventHandler.enqueueCheckGameState(t2.game());
        t2.game().handleAllEvents();
        assertThat(pact2.region()).isEqualTo(Region.IN_PLAY); // Own werewolf is fine

        t2.spawnAlly(t2.bob(), CARD_BLACK_SPIRAL_BUDDY, 3);
        GameEventHandler.enqueueCheckGameState(t2.game());
        t2.game().handleAllEvents();
        assertThat(pact2.region()).isEqualTo(Region.ASH_HEAP); // Opponent werewolf burns Pact!
    }

    @Test
    void grandTempleOfSetAddsCounterStealsPreyVampireAndStaysInPlayAtZeroCounters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_MINISTRY_6, 5);
        CardView preyCap4 = t.spawnVampire(t.bob(), VAMP_CAP4_DOM, 4); // cap 4
        CardView preyCap6 = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);  // cap 6
        CardView temple = t.spawnHandCard(t.alice(), "100848");

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), temple);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(temple.region()).isEqualTo(Region.IN_PLAY);

        // Master phase: move 1 pool to 1 counter (once per turn)
        t.playAction(t.alice(), "100848:add_counter", t.alice(), temple);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
        assertThat(temple.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(t.game().gameActionDefinitions().byId("100848:add_counter")
                .isUsable(t.game(), temple, t.alice())).isFalse();

        // Top up to 5 counters (enough for X = 5 > cap 4, insufficient for cap 6)
        temple.set(Attributes.COUNTERS, 5);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.playAction(t.alice(), "100848:steal", t.alice(), temple,
                Arg.of(Attributes.TARGET_MINION, preyCap4),
                Arg.of(Attributes.AMOUNT, "5"));
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();

        assertThat(temple.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(preyCap4.controllerId()).isEqualTo(t.alice().id());
        assertThat(preyCap6.controllerId()).isEqualTo(t.bob().id());
        assertThat(temple.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        // Critical: Grand Temple of Set stays in play at 0 counters!
        assertThat(temple.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void guideAndMentorSearchesLibraryForArchetypeAndGainsBloodEvenIfAlreadyHasArchetype() {
        // Case 1: Search library for Master: Archetype, attach it (paying base + X pool), and gain 1 blood
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView salubri = t1.spawnVampire(t1.alice(), VAMP_SALUBRI, 4); // cap 8, blood 4
        CardView guide1 = t1.spawnHandCard(t1.alice(), "100869");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), guide1);
        assertThat(guide1.region()).isEqualTo(Region.IN_PLAY);

        // Fill Alice's hand to hand size (7) and spawn Archetype in library so nothing draws it
        for (int i = 0; i < 7; i++) {
            t1.spawnHandCard(t1.alice(), CARD_ASCENDANCE);
        }
        CardView wisdom = t1.spawnLibraryCard(t1.alice(), CARD_SAULOTS_WISDOM); // 1 pool cost archetype

        t1.enterMinionPhase(t1.alice());
        int poolBefore = t1.alice().pool();
        t1.playAction(t1.alice(), "100869:search_archetype", salubri, guide1);
        assertThat(t1.currentAction().stealth()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();
        assertThat(salubri.blood()).isEqualTo(5);
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100869:choose_archetype");
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, wisdom);
        t1.passCancelWindow();
        assertThat(wisdom.region()).isEqualTo(Region.IN_PLAY);
        assertThat(wisdom.attachedToId()).contains(salubri.id());
        assertThat(t1.alice().pool()).isEqualTo(poolBefore - 1);

        // Case 2 [PIB 20110914]: Vampire who ALREADY has an archetype can STILL perform action to gain 1 blood!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vampWithArch = t2.spawnVampire(t2.alice(), VAMP_SALUBRI, 4);
        t2.attachInPlayCard(t2.alice(), vampWithArch, CARD_SAULOTS_WISDOM);
        CardView guide2 = t2.attachInPlayCard(t2.alice(), t2.alice(), "100869");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100869:search_archetype", vampWithArch, guide2);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.game().view().currentGameAction()).isEmpty();
        assertThat(vampWithArch.blood()).isEqualTo(5);
    }

    @Test
    void guineaBissauCarnivalScalesLaibonHuntWithAttachedAyeAndBurnsNextUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON, 1); // cap 6, blood 1
        CardView nonLaibon = t.spawnVampire(t.alice(), VAMP_VENTRUE, 1);
        t.attachInPlayCard(t.alice(), laibon, CARD_AYE);
        t.attachInPlayCard(t.alice(), laibon, CARD_AYE); // X = 2 attached Aye
        CardView carnival1 = t.spawnHandCard(t.alice(), "100870");
        CardView carnival2 = t.spawnHandCard(t.alice(), "100870");

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), carnival1);
        assertThat(carnival1.region()).isEqualTo(Region.IN_PLAY);
        // Once per game
        assertThat(t.game().gameActionDefinitions().byId("100870")
                .isUsable(t.game(), carnival2, t.alice())).isFalse();

        // Laibon with 2 Aye gets +2 stealth (1 base hunt + 2 = 3) and gains 1 base + (2 + 1) = 4 blood (1 -> 5)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, laibon, null);
        assertThat(t.currentAction().stealth()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(laibon.blood()).isEqualTo(5);

        // Non-Laibon gets 0 bonus stealth (1 base hunt) and normal 1 hunt blood (1 -> 2)
        t.playAction(t.alice(), StandardGameActions.HUNT, nonLaibon, null);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(nonLaibon.blood()).isEqualTo(2);

        // Burns via mandatory unlock-phase action during controller's next unlock phase
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "100870:unlock_burn", t.alice(), carnival1);
        assertThat(carnival1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void gurchonHallRequiresTwoReadyVampiresAndFeedsTwoOldestIncludingTiePrompt() {
        // Case 1: Requires >= 2 ready vampires ([PIB 20130221]) and feeds two strictly oldest
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView cardinal10 = t1.spawnVampire(t1.alice(), VAMP_CARDINAL_10, 5); // cap 10
        CardView hall = t1.spawnHandCard(t1.alice(), "100871");
        t1.enterMasterPhase(t1.alice(), 1);
        int poolBefore = t1.alice().pool();
        t1.playMaster(t1.alice(), hall);
        assertThat(t1.alice().pool()).isEqualTo(poolBefore - 3);
        assertThat(hall.region()).isEqualTo(Region.IN_PLAY);

        // Only 1 ready vampire -> NOT usable in unlock phase!
        t1.enterUnlockPhase(t1.alice());
        assertThat(t1.game().gameActionDefinitions().byId("100871:gain_blood")
                .isUsable(t1.game(), hall, t1.alice())).isFalse();

        // Add cap 6 and cap 4 vampires -> feeds cap 10 and cap 6 (+1 each), NOT cap 4
        CardView vamp6 = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 3);
        CardView vamp4 = t1.spawnVampire(t1.alice(), VAMP_CAP4_DOM, 2);
        assertThat(t1.game().gameActionDefinitions().byId("100871:gain_blood")
                .isUsable(t1.game(), hall, t1.alice())).isTrue();
        t1.playAction(t1.alice(), "100871:gain_blood", t1.alice(), hall);
        assertThat(cardinal10.blood()).isEqualTo(6);
        assertThat(vamp6.blood()).isEqualTo(4);
        assertThat(vamp4.blood()).isEqualTo(2);

        // Case 2: Capacity tie for 2nd oldest (10, 6, 6) feeds cap 10 and opens tie-breaker prompt
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView c10 = t2.spawnVampire(t2.alice(), VAMP_CARDINAL_10, 5); // cap 10
        CardView tieA = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 3);    // cap 6
        CardView tieB = t2.spawnVampire(t2.alice(), VAMP_GIOVANNI, 3);   // cap 6
        CardView hall2 = t2.attachInPlayCard(t2.alice(), t2.alice(), "100871");

        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "100871:gain_blood", t2.alice(), hall2);
        assertThat(c10.blood()).isEqualTo(6);
        assertThat(t2.game().view().currentGameAction()).isPresent();
        assertThat(t2.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100871:choose_second_oldest");
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, tieB);
        t2.passCancelWindow();
        assertThat(tieA.blood()).isEqualTo(3);
        assertThat(tieB.blood()).isEqualTo(4);
    }

    // =========================================================================
    // 3. H Stubs & Key Remediations
    // =========================================================================

    @Test
    void hackerspaceEntersWithAnarchCountersGainsOnNewAnarchPaysEquipmentAndStaysAtZero() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch1 = t.spawnVampire(t.alice(), VAMP_ANARCH_7, 5);
        CardView hackerspace = t.spawnHandCard(t.alice(), "100876");
        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM); // 2 pool equipment

        // Enters play with 1 counter for the 1 controlled Anarch
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), hackerspace);
        assertThat(hackerspace.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hackerspace.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // [ANK 20210410]: When another Anarch enters play under Alice's control, Hackerspace gains 1 counter (1 -> 2)
        t.spawnVampire(t.alice(), VAMP_ANARCH_1, 1);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(hackerspace.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Anarch equips .44 Magnum (2 pool) and pays both pool costs from Hackerspace counters in PAY_COST
        t.alice().set(Attributes.POOL, 2);
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(magnum, anarch1)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), anarch1, magnum);
        t.passActionImpulseTo(t.bob());
        t.passActionImpulse(t.bob());
        t.passActionImpulse(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);

        t.chooseAction(t.alice(), "100876:pay_pool", t.alice(), hackerspace);
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");
        t.game().handleAllEvents();
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();

        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magnum.attachedToId()).contains(anarch1.id());
        assertThat(t.alice().pool()).isEqualTo(2); // All 2 pool preserved — paid entirely from Hackerspace!
        assertThat(hackerspace.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        // Stays in play at 0 counters!
        assertThat(hackerspace.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void hangingFermataProtectsChoirInInfluencePhaseAndEnforcesEveryOtherTurnLimit() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_DAUGHTER, 5);
        CardView choir = t.attachInPlayCard(t.alice(), t.alice(), CARD_CHOIR);
        CardView fermata1 = t.spawnHandCard(t.alice(), "100883");
        CardView fermata2 = t.spawnHandCard(t.alice(), "100883");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        // Not usable in Master phase
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.game().gameActionDefinitions().byId("100883")
                .isUsable(t.game(), fermata1, t.alice())).isFalse();

        // Playable in own Influence phase (Round 1) -> protects Choir from burning when Influence ends!
        t.game().view().set(Attributes.ROUND, 1);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.game().view().setPriorityPlayer(t.alice().id());
        assertThat(t.game().gameActionDefinitions().byId("100883")
                .isUsable(t.game(), fermata1, t.alice())).isTrue();
        t.playMaster(t.alice(), fermata1);
        assertThat(t.game().view().optionalBoolean(Attributes.HANGING_FERMATA_PROTECTED, false)).isTrue();

        t.game().queue().push(Events.switchPhase(Phase.DISCARD));
        t.game().handleAllEvents();
        assertThat(choir.region()).isEqualTo(Region.IN_PLAY); // Protected!

        // End discard phase (clears HANGING_FERMATA_PROTECTED); Alice's NEXT turn (Round 3, delta = 2 <= 2 active)
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t.game().handleAllEvents();
        t.game().view().set(Attributes.ROUND, 3);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.game().view().setPriorityPlayer(t.alice().id());
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        // Once every other turn: NOT usable on Alice's next turn (Round 3)!
        assertThat(t.game().gameActionDefinitions().byId("100883")
                .isUsable(t.game(), fermata2, t.alice())).isFalse();

        // Without Hanging Fermata, ending Influence phase burns Choir to ash heap
        t.game().queue().push(Events.switchPhase(Phase.DISCARD));
        t.game().handleAllEvents();
        assertThat(choir.region()).isEqualTo(Region.ASH_HEAP);

        // On Alice's turn AFTER that (Round 5, delta = 4 > 2 active, after passing through her Master phase), Hanging Fermata IS usable again!
        t.game().view().set(Attributes.ROUND, 5);
        t.enterMasterPhase(t.alice(), 1);
        t.game().queue().push(Events.switchPhase(Phase.MINION));
        t.game().handleAllEvents();
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.game().view().setPriorityPlayer(t.alice().id());
        assertThat(t.game().gameActionDefinitions().byId("100883")
                .isUsable(t.game(), fermata2, t.alice())).isTrue();
    }

    @Test
    void havenAffinityGrantsSuperiorDisciplinesToBlockingTzimisceInCombatOnly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzimisce = t.spawnVampire(t.alice(), VAMP_TZIMISCE_INF_VIC, 4); // inferior [vic], superior [AUS]
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView affinity = t.spawnHandCard(t.alice(), "100895");
        CardView horridForm = t.spawnHandCard(t.alice(), CARD_HORRID_FORM);      // index 1 = [VIC] superior

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), affinity, Arg.of(Attributes.TARGET_MINION, tzimisce));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(affinity.attachedToId()).contains(tzimisce.id());

        // Outside blocking combat (acting minion in combat): still only inferior [vic]
        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), tzimisce, t.bob(), bobVamp);
        assertThat(CardRequirements.hasSuperiorDiscipline("vic").test(t.game(), tzimisce)).isFalse();
        String supHorridId = horridForm.card().gameActionIds().get(1);
        assertThat(t.game().gameActionDefinitions().byId(supHorridId)
                .isAssignable(t.game(), tzimisce)).isFalse();
        t.resolveHandStrikeCombat();

        // When attached Tzimisce BLOCKS -> combat treats disciplines as superior!
        tzimisce.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        CombatView blockCombat = t.bleedAndBlock(t.bob(), bobVamp, t.alice(), tzimisce);
        assertThat(blockCombat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(CardRequirements.hasSuperiorDiscipline("vic").test(t.game(), tzimisce)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId(supHorridId)
                .isAssignable(t.game(), tzimisce)).isTrue();
        t.passCombatImpulseTo(t.alice());
        t.playCardAction(t.alice(), horridForm, 1, tzimisce);
        assertThat(horridForm.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(blockCombat.effectiveStrength(tzimisce.id())).isEqualTo(2); // 1 base + 1 Horrid Form
    }

    @Test
    void heidelbergCastlePerformsSimultaneousEquipmentSwapAndRefusesInvalidTransfer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView v1 = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5);
        CardView v2 = t.spawnVampire(t.alice(), VAMP_CAP4_DOM, 2);
        CardView bike = t.attachInPlayCard(t.alice(), v1, CARD_SPORT_BIKE); // Vehicle (1 per minion!)
        CardView hawg = t.attachInPlayCard(t.alice(), v2, CARD_HAWG);       // Vehicle (1 per minion!)
        CardView heidelberg = t.spawnHandCard(t.alice(), "100908");

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), heidelberg);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(heidelberg.region()).isEqualTo(Region.IN_PLAY);

        // Simultaneous bidirectional Vehicle-for-Vehicle swap + 1 blood transfer succeeds!
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100908:transfer", t.alice(), heidelberg,
                Arg.of(Attributes.TARGET_MINION, v1),
                Arg.of(Attributes.TARGET_MINION_2, v2),
                Arg.of(Attributes.AMOUNT, "1"),
                Arg.of(Attributes.TARGET_CARD, bike.id() + "," + hawg.id()));
        assertThat(heidelberg.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bike.attachedToId()).contains(v2.id());
        assertThat(hawg.attachedToId()).contains(v1.id());
        assertThat(v1.blood()).isEqualTo(4);
        assertThat(v2.blood()).isEqualTo(3);

        // [LSJ 19980831] Refusal: moving v1's Hawg onto v2 (who already has Sport Bike, without swapping it off) is refused!
        heidelberg.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100908:transfer", t.alice(), heidelberg,
                Arg.of(Attributes.TARGET_MINION, v1),
                Arg.of(Attributes.TARGET_MINION_2, v2),
                Arg.of(Attributes.AMOUNT, "0"),
                Arg.of(Attributes.TARGET_CARD, hawg.id().toString()));
        assertThat(hawg.attachedToId()).contains(v1.id());
        assertThat(bike.attachedToId()).contains(v2.id());
        assertThat(heidelberg.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void highMuseumOfArtAtlantaHandlesPlayContestWinAndSingleStealWithoutDoubleCharge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobStealer = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView aliceMuseum = t.spawnHandCard(t.alice(), "100926");
        CardView bobMuseum = t.spawnHandCard(t.bob(), "100926");

        // 1. Alice plays High Museum -> gains +4 pool (20 -> 24)
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), aliceMuseum);
        assertThat(aliceMuseum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(24);

        // 2. Bob plays second copy -> both contest! Alice burns 4 pool (24 -> 20)
        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), bobMuseum);
        assertThat(aliceMuseum.isContested()).isTrue();
        assertThat(bobMuseum.isContested()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(20);

        // 3. Bob's contested copy yields/burns -> Alice wins contest on her unlock phase and gains +4 pool (20 -> 24)!
        StandardGameActions.burnPermanentToAshHeap(t.game(), bobMuseum);
        t.advanceToNextUnlock(t.alice());
        assertThat(aliceMuseum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceMuseum.isContested()).isFalse();
        assertThat(t.alice().pool()).isEqualTo(24);

        // 4. Bob steals High Museum via 100926:steal -> SINGLE 4-pool burn/gain (NO double burn/gain!)
        t.enterMinionPhase(t.bob());
        int bobPoolBeforeSteal = t.bob().pool();
        t.playAction(t.bob(), "100926:steal", bobStealer, aliceMuseum);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(aliceMuseum.controllerId()).isEqualTo(t.bob().id());
        assertThat(t.alice().pool()).isEqualTo(20);                   // exact -4 (NOT -8!)
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeSteal + 4); // exact +4 (NOT +8!)
    }

    @Test
    void hospitalFoodOnlyUsableWhenAnarchHuntAnnouncedAndGrantsBonusBloodOnlyOnSuccess() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH_7, 2); // cap 7, blood 2
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        t.attachInPlayCard(t.bob(), bobBlocker, CARD_SPORT_BIKE); // +1 intercept to block +1 stealth Hunt
        CardView hospital = t.spawnHandCard(t.alice(), "100938");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), hospital);
        assertThat(hospital.region()).isEqualTo(Region.IN_PLAY);

        // Hunt #1 (unblocked): usable in AS_THE_ACTION_IS_ANNOUNCED -> +1 blood on success (1 base + 1 = 2 -> 4 blood)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, anarch, null);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(t.game().gameActionDefinitions().byId("100938:bonus_hunt")
                .isUsable(t.game(), hospital, t.alice())).isTrue();
        t.playAction(t.alice(), "100938:bonus_hunt", t.alice(), hospital);
        assertThat(hospital.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(anarch.blood()).isEqualTo(4);

        // Hunt #2: NOT usable after leaving AS_THE_ACTION_IS_ANNOUNCED
        hospital.set(Attributes.LOCKED, false);
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, anarch, null);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        assertThat(t.game().gameActionDefinitions().byId("100938:bonus_hunt")
                .isUsable(t.game(), hospital, t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(anarch.blood()).isEqualTo(5); // normal +1 hunt only

        // Hunt #3 [RTR 20030519]: locked when announced, then BLOCKED -> 0 hunt blood gained (only combat damage taken)
        hospital.set(Attributes.LOCKED, false);
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, anarch, null);
        t.playAction(t.alice(), "100938:bonus_hunt", t.alice(), hospital);
        assertThat(hospital.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();
        assertThat(anarch.blood()).isEqualTo(4); // 5 - 1 combat damage, NO +2 hunt blood!
    }

    @Test
    void hostileTakeoverAuctionRespectsCap6LimitControllerDoubleBidAndCeilHalfPayment() {
        // Case 1 [LSJ 19990825]: Cap <= 6 target + controller bids up to 2x pool and pays ceil(bid / 2)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_VENTRUE_PRINCE_8, 6); // Ventrue (cap 8 -> ineligible target!)
        CardView bobCap7 = t1.spawnVampire(t1.bob(), VAMP_TREMERE_CAP7, 5); // cap 7 (ineligible!)
        CardView bobCap6 = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);      // cap 6 (eligible!)
        CardView ht1 = t1.spawnHandCard(t1.alice(), "100939");
        t1.bob().set(Attributes.POOL, 5); // Controller max bid = 2 * 5 = 10!

        t1.enterMasterPhase(t1.alice(), 1);
        int alicePoolBefore = t1.alice().pool();
        // Verify cap 7 is rejected as target (only cap <= 6 allowed)
        t1.chooseAction(t1.alice(), "100939", t1.alice(), ht1);
        assertThatThrownBy(() -> t1.provideArg(t1.alice(), Attributes.TARGET_MINION, bobCap7))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, bobCap6);
        t1.passCancelWindow();

        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore - 1); // 1 pool master cost
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(MasterShard3StubHelpersH.HOSTILE_TAKEOVER_BID);

        // Alice bids 6, Bob bids 7 (valid since 7 <= 2 * 5!), Alice passes (0) -> Bob keeps Alan & pays ceil(7/2) = 4!
        t1.provideArg(t1.alice(), Attributes.AMOUNT, "6");
        t1.passCancelWindow();
        t1.provideArg(t1.bob(), Attributes.AMOUNT, "7");
        t1.passCancelWindow();
        t1.provideArg(t1.alice(), Attributes.AMOUNT, "0");
        t1.passCancelWindow();

        assertThat(bobCap6.controllerId()).isEqualTo(t1.bob().id());
        assertThat(t1.bob().pool()).isEqualTo(1); // 5 - ceil(7/2) = 1 (survives!)
        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore - 1); // Alice paid no auction bid

        // Case 2: Challenger (Alice) outbids controller (Bob) -> Alice pays winning bid to Bob and steals vampire!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_VENTRUE_PRINCE_8, 6);
        CardView bobTarget = t2.spawnVampire(t2.bob(), VAMP_CAP4_DOM, 4);
        CardView ht2 = t2.spawnHandCard(t2.alice(), "100939");
        t2.alice().set(Attributes.POOL, 10);
        t2.bob().set(Attributes.POOL, 10);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), ht2, Arg.of(Attributes.TARGET_MINION, bobTarget));
        t2.provideArg(t2.alice(), Attributes.AMOUNT, "4");
        t2.passCancelWindow();
        t2.provideArg(t2.bob(), Attributes.AMOUNT, "0");
        t2.passCancelWindow();

        assertThat(bobTarget.controllerId()).isEqualTo(t2.alice().id());
        assertThat(t2.alice().pool()).isEqualTo(5); // 10 - 1 (card cost) - 4 (winning bid)
        assertThat(t2.bob().pool()).isEqualTo(14);  // 10 + 4 received from winner
    }

    @Test
    void humanitasAndTheHuntClubEnforceRescueDiablerieAndBloodHuntRules() {
        // 1. Humanitas (100943): passive +1 rescue stealth, -1 rescue cost ([PIB 20110918]), diablerie prohibition
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView rescuer = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView torporFriend = t1.spawnTorporVampire(t1.alice(), VAMP_ANARCH_1, 0);
        CardView torporFoe = t1.spawnTorporVampire(t1.bob(), VAMP_CAP4_DOM, 0);
        CardView humanitas = t1.spawnHandCard(t1.alice(), "100943");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), humanitas, Arg.of(Attributes.TARGET_MINION, rescuer));
        assertThat(humanitas.attachedToId()).contains(rescuer.id());

        t1.enterMinionPhase(t1.alice());
        // Cannot commit diablerie
        assertThat(t1.game().gameActionDefinitions().byId(StandardGameActions.DIABLERIE)
                .isUsable(t1.game(), null, rescuer)).isFalse();
        assertThat(torporFoe.region()).isEqualTo(Region.TORPOR);

        // Rescuing torporFriend has +1 passive stealth (1 base rescue + 1 Humanitas = 2) and costs 1 blood instead of 2!
        t1.playAction(t1.alice(), StandardGameActions.RESCUE, rescuer, null,
                Arg.of(Attributes.TARGET_MINION, torporFriend));
        assertThat(t1.currentAction().stealth()).isEqualTo(2);
        t1.resolveCurrentActionUnblocked();
        assertThat(torporFriend.region()).isEqualTo(Region.READY);
        assertThat(rescuer.blood()).isEqualTo(4); // 5 - 1 (reduced from 2!)

        // 2. The Hunt Club (100946): passive +1 diablerie stealth + forbids voting in own Blood Hunt referendum
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView prince = t2.spawnVampire(t2.alice(), VAMP_LASOMBRA_PRINCE, 6); // Prince (2 votes)
        CardView victim = t2.spawnTorporVampire(t2.bob(), VAMP_CAP4_DOM, 0);
        CardView huntClub = t2.spawnHandCard(t2.alice(), "100946");
        CardView pol = t2.spawnHandCard(t2.alice(), CARD_KINDRED_SEGREGATION);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), huntClub, Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(huntClub.attachedToId()).contains(prince.id());

        // Normal political action: Prince STILL has her 2 votes!
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_KINDRED_SEGREGATION, prince, pol);
        t2.resolveCurrentActionUnblocked();
        ReferendumView normalRef = t2.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(normalRef.totalVotesForMinion(prince)).isEqualTo(2);
        t2.resolveReferendumFor(t2.alice(), prince);

        // Passive +1 stealth when attempting diablerie
        prince.set(Attributes.LOCKED, false);
        t2.playAction(t2.alice(), StandardGameActions.DIABLERIE, prince, null,
                Arg.of(Attributes.TARGET_MINION, victim));
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();

        // Blood Hunt referendum called ON prince: prince is forbidden from casting votes/ballots!
        if (t2.game().view().currentReferendum().isEmpty()) {
            StandardMinionLifecycleActions.startBloodHuntReferendum(t2.game(), prince, t2.alice().id(), victim);
            t2.game().handleAllEvents();
        }
        ReferendumView bhRef = t2.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bhRef.isBloodHunt()).isTrue();
        assertThat(bhRef.totalVotesForMinion(prince)).isZero();
        assertThatThrownBy(() -> t2.castVotes(t2.alice(), prince, VoteSide.AGAINST, 1))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void canceledGreatSymposiumAndGuineaBissauCarnivalConsumeOncePerGameAndForestOfShadowsPersistsAfterBurn() {
        // 1. Great Symposium (100853) [ANK 20190104]: canceled copy still consumes once-per-game limit
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), "200180", 5); // Béatrice L'Angou (Kiasyd, cap 5)
        CardView gs1 = t1.spawnHandCard(t1.alice(), "100853");
        CardView gs2 = t1.spawnHandCard(t1.alice(), "100853");
        CardView sudden1 = t1.spawnHandCard(t1.bob(), "101896");
        t1.bob().set(Attributes.MASTER_ACTIONS, 1);
        t1.enterMasterPhase(t1.alice(), 2);
        t1.chooseAction(t1.alice(), "100853", t1.alice(), gs1);
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, "");
        if (!t1.bob().id().equals(t1.game().view().priorityPlayerId().orElse(null))) {
            t1.chooseAction(t1.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t1.alice());
        }
        t1.playFirstUsableAction(t1.bob(), t1.bob(), sudden1);
        assertThat(gs1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.game().gameActionDefinitions().byId("100853")
                .isUsable(t1.game(), gs2, t1.alice())).isFalse();

        // 2. Guinea-Bissau Carnival (100870) [ANK 20190104]: canceled copy still consumes once-per-game limit
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView gbc1 = t2.spawnHandCard(t2.alice(), "100870");
        CardView gbc2 = t2.spawnHandCard(t2.alice(), "100870");
        CardView sudden2 = t2.spawnHandCard(t2.bob(), "101896");
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);
        t2.enterMasterPhase(t2.alice(), 2);
        t2.chooseAction(t2.alice(), "100870", t2.alice(), gbc1);
        if (!t2.bob().id().equals(t2.game().view().priorityPlayerId().orElse(null))) {
            t2.chooseAction(t2.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t2.alice());
        }
        t2.playFirstUsableAction(t2.bob(), t2.bob(), sudden2);
        assertThat(gbc1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().gameActionDefinitions().byId("100870")
                .isUsable(t2.game(), gbc2, t2.alice())).isFalse();

        // 3. Forest of Shadows (100766): requires impulse, resets passes, and turn stealth persists if location burns
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView malk = t3.spawnVampire(t3.alice(), "200217", 2); // Brazil (Malkavian, cap 2)
        CardView blocker = t3.spawnVampire(t3.bob(), VAMP_VENTRUE, 5);
        CardView forest = t3.attachInPlayCard(t3.alice(), t3.alice(), "100766");
        t3.enterMinionPhase(t3.alice());
        ActionView bleed1 = t3.declareBleed(t3.alice(), malk);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), blocker);
        // Impulse is on Bob -> Alice cannot activate Forest of Shadows without impulse
        assertThat(t3.game().gameActionDefinitions().byId("100766:stealth")
                .isUsable(t3.game(), forest, t3.alice())).isFalse();
        t3.passActionImpulse(t3.bob());
        // Impulse is on Alice -> Alice burns 1 blood for +1 stealth until end of turn
        assertThat(t3.game().gameActionDefinitions().byId("100766:stealth")
                .isUsable(t3.game(), forest, t3.alice())).isTrue();
        t3.playAction(t3.alice(), "100766:stealth", t3.alice(), forest, Arg.of(Attributes.AMOUNT, "1"));
        assertThat(bleed1.stealth()).isEqualTo(1);
        assertThat(bleed1.consecutivePasses()).isZero();
        // Burn Forest of Shadows while still in the same turn -> +1 turn stealth must still apply on subsequent actions!
        StandardGameActions.burnPermanentToAshHeap(t3.game(), forest);
        t3.game().handleAllEvents();
        assertThat(bleed1.stealth()).isEqualTo(1);
    }
}
