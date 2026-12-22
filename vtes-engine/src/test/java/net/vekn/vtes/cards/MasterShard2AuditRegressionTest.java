package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Masters Shard 2
 * ({@code MasterCardsCtoD.java}: {@code Cadet} {@code 100275} through
 * {@code Día de los Muertos} {@code 100541}), covering all 14 newly implemented
 * stubs and the highest-impact substantive remediations and rulings.
 */
class MasterShard2AuditRegressionTest {

    // Verified KRCG crypt card IDs (.cache/vtes.json)
    private static final String VAMP_VENTRUE = "200040";           // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_SMALL = "200076";             // Anarch Convert (Anarch, cap 1)
    private static final String VAMP_MINISTRY = "200029";          // Aisha (Independent Ministry, cap 6)
    private static final String VAMP_IMBUED_1 = "200102";          // Anna "Dictatrix11" Suljic (Imbued, cap 6)
    private static final String VAMP_IMBUED_2 = "200181";          // Béatrice "Oracle171" Tremblay (Imbued, cap 3)
    private static final String VAMP_SALUBRI_ANTI = "200134";      // Ariel (Sabbat Salubri antitribu, cap 6)
    private static final String VAMP_BLACK_HAND = "200129";        // Aredhel (Sabbat Salubri antitribu, Black Hand, cap 5)
    private static final String VAMP_BLACK_HAND_STEALTH = "200124"; // Appius Claudius Corvus (Lasombra, Black Hand, +1 stealth, cap 10)
    private static final String VAMP_SABBAT_NON_BH_4 = "200002";   // Aaron Bathurst (Sabbat Nosferatu antitribu, cap 4)
    private static final String VAMP_SABBAT_CAP2 = "200003";       // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_LASOMBRA_PRINCE = "201575";   // Alicia Cortez (Camarilla Lasombra Prince, DOM, cap 8)
    private static final String VAMP_LASOMBRA_BISHOP = "200085";   // Andrew Emory (Sabbat Lasombra Bishop, cap 5)
    private static final String VAMP_NOSFERATU = "200061";         // Alonzo Guillen (Camarilla Nosferatu, cap 6)
    private static final String VAMP_KIASYD = "200180";            // Béatrice L'Angou (Sabbat Kiasyd, cap 5)
    private static final String VAMP_GANGREL_ANTI = "200197";      // Bill Butler (Sabbat Gangrel antitribu, cap 3)
    private static final String VAMP_DAUGHTER = "200091";          // Angela Preston (Camarilla Daughter of Cacophony, cap 5)
    private static final String VAMP_MALK_ANTI = "200122";         // Apache Jones (Sabbat Malkavian antitribu, cap 5)
    private static final String VAMP_GIOVANNI = "200010";          // Accorri Giovanni (Independent Giovanni, DOM, cap 6)
    private static final String VAMP_JUSTICAR_DOM = "200060";      // Alonso Petrodon (Camarilla Nosferatu Justicar, DOM/OBF, cap 10)
    private static final String VAMP_DOM_OBF_PRE = "201530";       // Alexander Silverson (Camarilla Prince, DOM/OBF/pre, cap 8)
    private static final String VAMP_CAP4_DOM = "200045";          // Aleph (cap 4, dom/AUS)

    // Verified KRCG library card IDs (.cache/vtes.json)
    private static final String CARD_ASCENDANCE = "100104";        // Ascendance (Master)
    private static final String CARD_CARLTON = "100298";           // Carlton Van Wyk (Ally)
    private static final String CARD_BUMS_RUSH = "100266";         // Bum's Rush (Action, enter combat)
    private static final String CARD_GOVERN = "100845";            // Govern the Unaligned ([dom] +2 bleed)
    private static final String CARD_CONDITIONING = "100401";      // Conditioning ([dom] +2/+3 bleed)
    private static final String CARD_BONDING = "100236";           // Bonding ([dom] +1 bleed)
    private static final String CARD_LOST_IN_CROWDS = "101125";    // Lost in Crowds ([obf] +1 stealth)
    private static final String CARD_AIRE_OF_ELATION = "100031";   // Aire of Elation ([pre] +1 bleed)
    private static final String CARD_DEFLECTION = "100518";        // Deflection ([dom] redirect bleed)
    private static final String CARD_DIRECT_INTERVENTION = "100545"; // Direct Intervention (OOT cancel minion card)
    private static final String CARD_SUDDEN_REVERSAL = "101896";   // Sudden Reversal (OOT cancel master card)
    private static final String CARD_KINDRED_SEGREGATION = "101053"; // Kindred Segregation (Political Action, no terms)

    @Test
    void all73MasterShard2CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard2Ids = List.of(
                // Part 1 (35)
                "100275", "100277", "102269", "100288", "100292", "102298", "100297", "100299",
                "100302", "100303", "100310", "100311", "100312", "100314", "100315", "100326",
                "100327", "100329", "100332", "100339", "100342", "100347", "100348", "102374",
                "100351", "100366", "100367", "100372", "100383", "100385", "100386", "100402",
                "100407", "100419", "100420",
                // Part 2 (35)
                "102375", "100421", "100424", "100425", "100426", "100435", "100438", "100442",
                "100444", "100445", "100449", "100480", "100482", "100483", "102313", "100485",
                "100490", "100491", "100493", "102299", "100506", "100521", "100522", "100526",
                "102377", "100533", "100535", "100543", "100545", "100546", "100548", "100572",
                "100574", "102378", "100588",
                // Part 3 (3)
                "100590", "100594", "100541");
        assertThat(shard2Ids).hasSize(73);

        for (String id : shard2Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Key uniqueness, location, OOT, and trifle traits
        for (String uniqueId : List.of(
                "100348", "100372", "100483", "100490", "102377", "102269",
                "100311", "100347", "100351", "100383", "100449", "102299", "100548", "100588")) {
            assertThat(t.cards().byId(uniqueId).isUnique()).as("Card %s unique", uniqueId).isTrue();
        }
        for (String locId : List.of("100348", "102377", "100311", "100347", "100351", "100449", "102313")) {
            assertThat(t.cards().byId(locId).isLocation()).as("Card %s location", locId).isTrue();
        }
        for (String ootId : List.of("100419", "100493", "100543", "100545")) {
            assertThat(t.cards().byId(ootId).hasSubtype("Out-of-turn")).as("Card %s OOT", ootId).isTrue();
        }
        for (String trifleId : List.of("100275", "100425", "100482", "100485", "100535")) {
            assertThat(t.cards().byId(trifleId).isTrifle()).as("Card %s trifle", trifleId).isTrue();
        }
    }

    // =========================================================================
    // 1. Newly Implemented Stubs (C-Range: 7 cards)
    // =========================================================================

    @Test
    void childrenOfOsirisPreventsNormalUnlockAllowsBloodUnlockCoexistsWithInfernalAndPenalizesMinistryBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministry = t.spawnVampire(t.alice(), VAMP_MINISTRY, 5);
        CardView infernalMinistry = t.spawnVampire(t.alice(), VAMP_MINISTRY, 5);
        infernalMinistry.set(Card.INFERNAL, true);
        CardView ventrue = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5);
        CardView coo = t.spawnHandCard(t.bob(), "100339");

        t.enterMasterPhase(t.bob(), 1);
        int bobPoolBefore = t.bob().pool();
        t.playMaster(t.bob(), coo);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(coo.region()).isEqualTo(Region.IN_PLAY);

        // Lock all three of Alice's vampires and advance to Alice's next unlock phase
        ministry.set(Attributes.LOCKED, true);
        infernalMinistry.set(Attributes.LOCKED, true);
        ventrue.set(Attributes.LOCKED, true);
        assertThat(ministry.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThan(0);
        assertThat(ventrue.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isZero();

        t.advanceToNextUnlock(t.alice());
        // Non-Ministry unlocks normally; both Ministries stay locked
        assertThat(ventrue.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ministry.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(infernalMinistry.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Ministry burns 1 blood in unlock phase to unlock via Children of Osiris
        t.playAction(t.alice(), "100339:unlock_ministry", ministry, coo);
        assertThat(ministry.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ministry.blood()).isEqualTo(4);

        // [LSJ 20050114] Infernal coexistence: Infernal Ministry can unlock via Infernal (1 pool)
        // OR via Children of Osiris (1 blood) — both options are present and usable!
        assertThat(infernalMinistry.usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.INFERNAL_UNLOCK, "100339:unlock_ministry");
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), StandardGameActions.INFERNAL_UNLOCK, infernalMinistry, null);
        assertThat(infernalMinistry.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Directed burn action gives Ministry -1 stealth, non-Ministry 0 stealth, and burns CoO
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100339:burn", ministry, coo);
        ActionView ministryBurn = t.currentAction();
        assertThat(ministryBurn.isDirected()).isTrue();
        assertThat(ministryBurn.stealth()).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();
        assertThat(coo.region()).isEqualTo(Region.ASH_HEAP);

        // Verify non-Ministry vampire gets 0 stealth on the same directed burn action
        CardView coo2 = t.attachInPlayCard(t.bob(), t.bob(), "100339");
        t.playAction(t.alice(), "100339:burn", ventrue, coo2);
        assertThat(t.currentAction().stealth()).isZero();
        t.resolveCurrentActionUnblocked();
        assertThat(coo2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void churchOfVindicatedFaithAndCodeOfSamielWorkEndToEnd() {
        // 1. The Church of Vindicated Faith (100348): unique location, locks on Imbued action success
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView readyImbued = t1.spawnVampire(t1.alice(), VAMP_IMBUED_1, 4);
        CardView uncImbued = t1.spawnUncontrolled(t1.alice(), VAMP_IMBUED_2, 1);
        CardView church = t1.spawnHandCard(t1.alice(), "100348");
        t1.enterMasterPhase(t1.alice(), 1);
        int poolBefore = t1.alice().pool();
        t1.playMaster(t1.alice(), church);
        assertThat(t1.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(church.region()).isEqualTo(Region.IN_PLAY);

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), readyImbued);
        t1.resolveCurrentActionUnblocked();
        // Follow-up prompt opens to move 1 blood to an uncontrolled Imbued
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100348:add_blood");
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, uncImbued);
        t1.passCancelWindow();
        assertThat(church.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(uncImbued.blood()).isEqualTo(2);

        // 2. Code of Samiel (100372): unlock +1 blood, post-minion-phase unlock after combat & (D) torpor
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView salubri = t2.spawnVampire(t2.alice(), VAMP_SALUBRI_ANTI, 4); // cap 6, blood 4
        CardView fragileBlocker = t2.spawnVampire(t2.bob(), VAMP_SABBAT_CAP2, 0); // 0 blood -> 1 hand strike sends to torpor
        CardView code = t2.spawnHandCard(t2.alice(), "100372");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), code);
        assertThat(code.region()).isEqualTo(Region.IN_PLAY);

        // Unlock phase: +1 blood on ready Salubri antitribu
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "100372:gain_blood", t2.alice(), code, Arg.of(Attributes.TARGET_MINION, salubri));
        assertThat(salubri.blood()).isEqualTo(5);

        // Combat torpor: Ariel sends Bob's 1-blood blocker to torpor via hand strike -> marked eligible
        t2.enterMinionPhase(t2.alice());
        t2.bleedAndBlock(t2.alice(), salubri, t2.bob(), fragileBlocker);
        t2.resolveHandStrikeCombat();
        assertThat(fragileBlocker.region()).isEqualTo(Region.TORPOR);
        assertThat(salubri.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(salubri.optionalBoolean(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, false)).isTrue();

        // Enter Influence phase (after minion phase) -> unlock Ariel via Code of Samiel
        t2.enterPhase(t2.alice(), Phase.INFLUENCE);
        t2.playAction(t2.alice(), "100372:post_minion_unlock", t2.alice(), code,
                Arg.of(Attributes.TARGET_MINION, salubri));
        assertThat(salubri.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(salubri.optionalBoolean(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, false)).isFalse();

        // Also verify directed (D) action torpor marks Salubri antitribu eligible
        CardView salubri2 = t2.spawnVampire(t2.alice(), VAMP_SALUBRI_ANTI, 5);
        CardView victim = t2.spawnVampire(t2.bob(), VAMP_SABBAT_NON_BH_4, 3);
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), salubri2);
        t2.game().queue().push(Events.changeMinionRegion(victim.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t2.game().handleAllEvents();
        assertThat(salubri2.optionalBoolean(Attributes.CODE_OF_SAMIEL_UNLOCK_ELIGIBLE, false)).isTrue();
    }

    @Test
    void contingencyPlanningCancelsDeflectionUnpaidAndCapsBleedToOne() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceDom = t.spawnVampire(t.alice(), VAMP_JUSTICAR_DOM, 6);
        CardView bobDom = t.spawnVampire(t.bob(), VAMP_LASOMBRA_PRINCE, 5);
        CardView govern = t.spawnHandCard(t.alice(), CARD_GOVERN);
        CardView cp = t.spawnHandCard(t.alice(), "100419");
        CardView deflection = t.spawnHandCard(t.bob(), CARD_DEFLECTION);

        t.enterMinionPhase(t.alice());
        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        int carolPoolBefore = t.carol().pool();
        int bobVampBloodBefore = bobDom.blood();

        // Alice bleeds Bob with Govern the Unaligned ([dom] +2 bleed = 3 total)
        t.playCardAction(t.alice(), govern, 0, aliceDom);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        // Bob plays Deflection (index 0 = [dom]) targeting Carol -> CANCEL_WINDOW opens (Carol has priority first, then Alice)
        String deflectionActionId = deflection.card().gameActionIds().getFirst();
        t.chooseAction(t.bob(), deflectionActionId, bobDom, deflection);
        t.provideArg(t.bob(), Attributes.TARGET_PLAYER, t.carol());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.carol().id());
        t.game().queue().push(Events.passCancelPriority(t.carol().id()));
        t.game().handleAllEvents();
        assertThat(t.game().view().priorityPlayerId()).contains(t.alice().id());

        // Alice plays Contingency Planning (own-turn OOT master, 1 pool) in CANCEL_WINDOW
        t.playMaster(t.alice(), cp);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(cp.region()).isEqualTo(Region.ASH_HEAP);
        // Deflection was canceled with cost NOT paid (Bob's vampire did not lose 1 blood or lock)
        assertThat(deflection.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobDom.blood()).isEqualTo(bobVampBloodBefore);
        assertThat(bobDom.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Bleed cap is set and target remains Bob (not redirected to Carol)
        assertThat(t.currentAction().optionalBoolean(Attributes.CONTINGENCY_PLANNING_BLEED_CAP, false)).isTrue();
        assertThat(t.currentAction().effectiveTargetPlayerId()).contains(t.bob().id());

        // Resolving the 3-bleed Govern action only burns 1 pool from Bob (capped to 1!)
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore);
    }

    @Test
    void corporalReservoirStaysLockedPreventsCombatDamageGainsBloodAndUnlocksWithBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bhVamp = t.spawnVampire(t.alice(), VAMP_BLACK_HAND, 3); // cap 5, blood 3
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);  // strength 1
        CardView cr = t.spawnHandCard(t.alice(), "100425");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), cr, Arg.of(Attributes.TARGET_MINION, bhVamp));
        assertThat(cr.attachedToId()).contains(bhVamp.id());
        assertThat(cr.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThan(0);
        assertThat(bhVamp.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isZero();

        // Lock Corporal Reservoir to gain 1 blood (3 -> 4)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100425:gain_blood", bhVamp, cr);
        assertThat(cr.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bhVamp.blood()).isEqualTo(4);

        // Lock host too and advance to Alice's next unlock phase: host unlocks, Corporal Reservoir stays locked
        bhVamp.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(bhVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(cr.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Host burns 1 blood in unlock phase to unlock Corporal Reservoir (4 -> 3)
        t.playAction(t.alice(), "100425:unlock", bhVamp, cr);
        assertThat(cr.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bhVamp.blood()).isEqualTo(3);

        // Combat: prevent 1 normal damage in DAMAGE_RESOLUTION by locking Corporal Reservoir
        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), bhVamp, t.bob(), bobBlocker);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.alice());

        int bloodBeforeDamage = bhVamp.blood();
        t.playAction(t.alice(), "100425:prevent_damage", bhVamp, cr);
        assertThat(cr.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveHandStrikeCombat();
        // 1 normal hand-strike damage was completely prevented!
        assertThat(bhVamp.blood()).isEqualTo(bloodBeforeDamage);
    }

    @Test
    void crackingTheWallDelaysReplacementAndResolvesRpsWinLossAndTie() {
        // Case 1: Host wins RPS (ROCK vs SCISSORS) -> loser discards entire hand; replacement delayed until discard
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_MALK_ANTI, 5);
        CardView ctw = t1.spawnHandCard(t1.alice(), "100438");
        for (int i = 0; i < 6; i++) {
            t1.spawnHandCard(t1.alice(), CARD_ASCENDANCE);
        }
        CardView aliceLib = t1.spawnLibraryCard(t1.alice(), CARD_ASCENDANCE);
        t1.spawnHandCard(t1.bob(), CARD_ASCENDANCE);
        t1.spawnHandCard(t1.bob(), CARD_ASCENDANCE);
        t1.spawnHandCard(t1.bob(), CARD_ASCENDANCE);

        t1.enterMasterPhase(t1.alice(), 1);
        int aliceHandBefore = t1.alice().hand().size(); // 7 (ctw + 6)
        t1.playMaster(t1.alice(), ctw,
                Arg.of(Attributes.TARGET_PLAYER, t1.bob()),
                Arg.of(Attributes.OPTION, "ROCK"));
        // Delayed replacement: hand stays at 6 (7 - 1 delayed until DISCARD), library card NOT drawn immediately
        assertThat(aliceLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(t1.alice().hand()).hasSize(aliceHandBefore - 1);

        // RPS target prompt opens for Bob -> Bob picks SCISSORS and loses -> discards entire hand
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100438:rps_target");
        t1.provideArg(t1.bob(), Attributes.OPTION, "SCISSORS");
        t1.passCancelWindow();
        assertThat(t1.bob().hand()).isEmpty();
        assertThat(t1.bob().ashHeap()).hasSize(3);
        assertThat(t1.alice().hand()).hasSize(6);

        // Case 2: Tie (PAPER vs PAPER) -> both players discard 1 random card from hand
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_MALK_ANTI, 5);
        CardView ctw2 = t2.spawnHandCard(t2.alice(), "100438");
        t2.spawnHandCard(t2.alice(), CARD_ASCENDANCE);
        t2.spawnHandCard(t2.alice(), CARD_ASCENDANCE);
        t2.spawnHandCard(t2.alice(), CARD_ASCENDANCE);
        t2.spawnHandCard(t2.bob(), CARD_ASCENDANCE);
        t2.spawnHandCard(t2.bob(), CARD_ASCENDANCE);
        t2.spawnHandCard(t2.bob(), CARD_ASCENDANCE);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), ctw2,
                Arg.of(Attributes.TARGET_PLAYER, t2.bob()),
                Arg.of(Attributes.OPTION, "PAPER"));
        t2.provideArg(t2.bob(), Attributes.OPTION, "PAPER");
        t2.passCancelWindow();
        assertThat(t2.alice().hand()).hasSize(2);
        assertThat(t2.bob().hand()).hasSize(2);
        assertThat(t2.bob().ashHeap()).hasSize(1);
    }

    @Test
    void curseOfNitocrisBurnsPoolOnUnlockAndTransfersOnlyOnNewEdgeHolder() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView curse = t.spawnHandCard(t.alice(), "100483");
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), curse, Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(curse.region()).isEqualTo(Region.IN_PLAY);
        assertThat(curse.controllerId()).isEqualTo(t.bob().id());

        // Mandatory 1-pool burn during controller's (Bob's) unlock phase
        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.bob());
        assertThat(t.bob().usableGameActions()).extracting(d -> d.id()).contains("100483:unlock_burn");
        t.playAction(t.bob(), "100483:unlock_burn", t.bob(), curse);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // New Methuselah (Alice) gains the Edge -> opens 100483:edge_transfer for current controller (Bob)
        t.enterMinionPhase(t.alice());
        t.game().view().setEdgeHolder(t.alice().id());
        t.game().handleAllEvents();
        assertThat(curse.optionalBoolean(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, false)).isTrue();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100483:edge_transfer");
        t.provideArg(t.bob(), Attributes.TARGET_PLAYER, t.alice());
        t.passCancelWindow();
        assertThat(curse.controllerId()).isEqualTo(t.alice().id());
        assertThat(curse.optionalBoolean(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, false)).isFalse();

        // [LSJ 19971006]: Re-receiving the Edge when Alice ALREADY holds it must NOT trigger transfer!
        t.game().view().setEdgeHolder(t.alice().id());
        t.game().handleAllEvents();
        assertThat(curse.optionalBoolean(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, false)).isFalse();
        assertThat(t.game().view().currentGameAction()).isEmpty();

        // Bob (new holder) gains the Edge -> triggers transfer prompt for current controller (Alice)
        t.game().view().setEdgeHolder(t.bob().id());
        t.game().handleAllEvents();
        assertThat(curse.optionalBoolean(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, false)).isTrue();
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.TARGET_PLAYER, t.bob());
        t.passCancelWindow();
        assertThat(curse.controllerId()).isEqualTo(t.bob().id());
    }

    // =========================================================================
    // 2. Newly Implemented Stubs (D-Range: 7 cards)
    // =========================================================================

    @Test
    void theDamnedAttachesToSubFiveVampireAndBurnsBloodAfterSuccessfulBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bigVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5); // cap 6 (ineligible!)
        CardView damned = t.spawnHandCard(t.alice(), "100490");

        t.enterMasterPhase(t.alice(), 2);
        // Rejects when only capacity >= 5 vampires are in play
        assertThat(t.game().gameActionDefinitions().byId("100490")
                .isUsable(t.game(), damned, t.alice())).isFalse();
        assertThat(bigVamp.isInPlay()).isTrue();

        // Accepts torpor vampire with capacity < 5
        CardView torporSmall = t.spawnTorporVampire(t.bob(), VAMP_SABBAT_NON_BH_4, 2); // cap 4
        assertThat(t.game().gameActionDefinitions().byId("100490")
                .isUsable(t.game(), damned, t.alice())).isTrue();
        assertThat(torporSmall.region()).isEqualTo(Region.TORPOR);

        // Attach to ready vampire with capacity < 5 (Aleph, cap 4)
        CardView smallVamp = t.spawnVampire(t.alice(), VAMP_CAP4_DOM, 4);
        t.playMaster(t.alice(), damned, Arg.of(Attributes.TARGET_MINION, smallVamp));
        assertThat(damned.attachedToId()).contains(smallVamp.id());

        // Successful bleed burns 1 blood from attached host (4 -> 3)
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), smallVamp);
        t.resolveCurrentActionUnblocked();
        assertThat(smallVamp.blood()).isEqualTo(3);

        // Blocked (unsuccessful) bleed does NOT burn extra blood from The Damned
        // (only takes 1 combat damage from bobBlocker's hand strike: 3 -> 2, NOT 1)
        smallVamp.set(Attributes.LOCKED, false);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        t.bleedAndBlock(t.alice(), smallVamp, t.bob(), bobBlocker);
        t.resolveHandStrikeCombat();
        assertThat(smallVamp.blood()).isEqualTo(2);
    }

    @Test
    void darkInfluencesCancelsMinionCardBansItForTurnAndInterceptsNextCancelCardUnpaid() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_JUSTICAR_DOM, 6);
        CardView cond1 = t.spawnHandCard(t.alice(), CARD_CONDITIONING);
        CardView cond2 = t.spawnHandCard(t.alice(), CARD_CONDITIONING);
        CardView bonding = t.spawnHandCard(t.alice(), CARD_BONDING);
        CardView darkInf = t.spawnHandCard(t.bob(), "100493");
        CardView di = t.spawnHandCard(t.carol(), CARD_DIRECT_INTERVENTION);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.carol().set(Attributes.MASTER_ACTIONS, 1);

        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), aliceVamp);

        // Alice plays Conditioning ([dom], 1 blood) -> CANCEL_WINDOW opens on Bob
        String condActionId = cond1.card().gameActionIds().getFirst();
        int aliceBloodBefore = aliceVamp.blood();
        t.chooseAction(t.alice(), condActionId, aliceVamp, cond1);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());

        // Bob plays Dark Influences (2 pool): cancels Conditioning unpaid, bans 100401, enters play!
        t.playMaster(t.bob(), darkInf);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(cond1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceVamp.blood()).isEqualTo(aliceBloodBefore); // cost unpaid!
        assertThat(darkInf.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.game().view().optionalString(Attributes.DARK_INFLUENCES_BANNED_CARDS).orElse(""))
                .contains(CARD_CONDITIONING);

        // Second copy of Conditioning is BANNED for the rest of the turn
        assertThat(t.game().gameActionDefinitions().byId(condActionId)
                .isUsable(t.game(), cond2, aliceVamp)).isFalse();

        // Alice plays Bonding (different minion card) -> Bob passes priority -> Carol tries Direct Intervention (1 pool)
        int carolPoolBeforeDI = t.carol().pool();
        String bondingActionId = bonding.card().gameActionIds().getFirst();
        t.chooseAction(t.alice(), bondingActionId, aliceVamp, bonding);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());
        t.game().queue().push(Events.passCancelPriority(t.bob().id()));
        t.game().handleAllEvents();
        assertThat(t.game().view().priorityPlayerId()).contains(t.carol().id());

        // Dark Influences intercepts Carol's Direct Intervention: burns DI + Dark Influences, DI cost NOT paid, Bonding resolves!
        t.chooseAction(t.carol(), CARD_DIRECT_INTERVENTION, t.carol(), di);
        t.passCancelWindow();
        assertThat(darkInf.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(di.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.carol().pool()).isEqualTo(carolPoolBeforeDI); // DI 1-pool cost NOT paid!

        // Bonding (+1 bleed) was NOT canceled -> Alonso Petrodon (2 base bleed) + 1 Bonding = 3 pool!
        int bobPoolBeforeResolve = t.bob().pool();
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeResolve - 3);
    }

    @Test
    void destilariaEstrelaDaParaibaGrantsInterceptAndCombatHandSizeCarryover() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceStealthVamp = t.spawnVampire(t.alice(), VAMP_BLACK_HAND_STEALTH, 8); // innate +1 stealth
        CardView bobNosf = t.spawnVampire(t.bob(), VAMP_NOSFERATU, 5);
        CardView destilaria = t.spawnHandCard(t.bob(), "102377");
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), CARD_ASCENDANCE);
        }
        t.spawnLibraryCard(t.bob(), CARD_ASCENDANCE);

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), destilaria);
        assertThat(destilaria.region()).isEqualTo(Region.IN_PLAY);
        int baseHandSize = t.bob().effectiveHandSize();

        // Alice declares directed bleed at +1 stealth; Bob blocks with Nosferatu and locks Destilaria for +1 intercept
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aliceStealthVamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobNosf);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().intercept()).isZero();

        t.playAction(t.bob(), "102377:intercept", bobNosf, destilaria);
        assertThat(destilaria.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(1);

        // Block succeeds -> combat starts with +1 combat hand size carryover for Bob (7 -> 8)
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(t.bob().effectiveHandSize()).isEqualTo(baseHandSize + 1);
        assertThat(t.bob().hand()).hasSize(baseHandSize + 1);

        // After combat ends, Bob's effective hand size returns to base
        t.resolveHandStrikeCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.bob().effectiveHandSize()).isEqualTo(baseHandSize);
    }

    @Test
    void detectionPreventsUnlockForbidsVotesAllowsBloodUnlockAndDirectedBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lasombraPrince = t.spawnVampire(t.alice(), VAMP_LASOMBRA_PRINCE, 6); // Prince (2 votes)
        CardView detection = t.spawnHandCard(t.bob(), "100533");

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), detection, Arg.of(Attributes.TARGET_MINION, lasombraPrince));
        assertThat(detection.attachedToId()).contains(lasombraPrince.id());
        assertThat(lasombraPrince.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThan(0);
        assertThat(lasombraPrince.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()).isTrue();

        // Forbids casting votes during referendum polling
        CardView caller = t.spawnVampire(t.alice(), VAMP_JUSTICAR_DOM, 6);
        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, caller, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(lasombraPrince)).isZero();
        assertThatThrownBy(() -> t.castVotes(t.alice(), lasombraPrince, VoteSide.FOR, 1))
                .isInstanceOf(RuntimeException.class);
        t.resolveReferendumFor(t.alice(), caller);

        // Lock Lasombra and advance to Alice's next unlock phase -> stays locked
        lasombraPrince.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(lasombraPrince.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Burn 1 blood in unlock phase to unlock via Detection
        int bloodBefore = lasombraPrince.blood();
        t.playAction(t.alice(), "100533:unlock", lasombraPrince, detection);
        assertThat(lasombraPrince.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(lasombraPrince.blood()).isEqualTo(bloodBefore - 1);

        // Host performs directed (D) action to burn Detection
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100533:burn", lasombraPrince, detection);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(detection.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(lasombraPrince.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()).isFalse();
    }

    @Test
    void developmentResearchDrawDiamondThunderboltAndDominionWorkEndToEnd() {
        // 1. Development (100535): replacement draw takes card from Region.RESEARCH instead of library
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView dev = t1.spawnHandCard(t1.alice(), "100535");
        for (int i = 0; i < 6; i++) {
            t1.spawnHandCard(t1.alice(), CARD_ASCENDANCE);
        }
        CardView libCard = t1.spawnLibraryCard(t1.alice(), CARD_CONDITIONING);
        Entity researchEntity = EntityUtils.card(CARD_BONDING, Region.RESEARCH, t1.alice().id(), t1.alice().id());
        researchEntity.set(Attributes.INDEX, "0");
        t1.game().registerEntity(researchEntity);
        t1.game().reconcile();
        CardView researchCard = t1.game().getView(researchEntity.id(), CardView.class);

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), dev);
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100535:research_draw");
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, researchCard);
        t1.passCancelWindow();
        assertThat(researchCard.region()).isEqualTo(Region.HAND);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
        assertThat(t1.alice().masterActions()).isEqualTo(1); // Trifle refunded MPA!

        // 2. The Diamond Thunderbolt (100543): OOT playable on control-change AND combat-entry, +1 capped blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 4); // cap 6, blood 4
        CardView dt1 = t2.spawnHandCard(t2.alice(), "100543");
        t2.enterMinionPhase(t2.alice()); // own turn!
        t2.game().view().setPriorityPlayer(t2.alice().id());
        t2.game().view().set(Attributes.DIAMOND_THUNDERBOLT_PENDING_KIND, "CONTROL_CHANGE");
        t2.game().view().set(Attributes.DIAMOND_THUNDERBOLT_PENDING_MINION, aliceVamp.id());
        t2.playMaster(t2.alice(), dt1, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(aliceVamp.optionalBoolean(Attributes.DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE, false)).isTrue();
        assertThat(aliceVamp.blood()).isEqualTo(5);
        assertThat(dt1.region()).isEqualTo(Region.ASH_HEAP);

        // Combat-entry path (ACTION_BLOCKED): Bob (blocker) holds impulse before combat begins and plays OOT on bobBlocker
        CardTestHarness t2b = CardTestHarness.twoPlayer();
        CardView aliceVamp2 = t2b.spawnVampire(t2b.alice(), VAMP_VENTRUE, 5);
        CardView bobBlocker = t2b.spawnVampire(t2b.bob(), VAMP_VENTRUE, 5); // cap 6, blood 5
        CardView dt2 = t2b.spawnHandCard(t2b.bob(), "100543");
        t2b.bob().set(Attributes.MASTER_ACTIONS, 1);
        t2b.enterMinionPhase(t2b.alice());
        t2b.declareBleed(t2b.alice(), aliceVamp2);
        t2b.passActionImpulse(t2b.alice());
        t2b.declareBlock(t2b.bob(), bobBlocker);
        t2b.passActionImpulse(t2b.bob());
        t2b.declareBlocked(t2b.alice()); // enters ACTION_BLOCKED with impulse on Bob before combat begins
        assertThat(t2b.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        t2b.playMaster(t2b.bob(), dt2, Arg.of(Attributes.TARGET_MINION, bobBlocker));
        assertThat(bobBlocker.blood()).isEqualTo(6);

        // 3. Dominion (100574): attaches to ready/torpor Black Hand vampire; vampires burn 1 blood to attempt block
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView bhTorpor = t3.spawnTorporVampire(t3.alice(), VAMP_BLACK_HAND, 3);
        CardView bhReady = t3.spawnVampire(t3.alice(), VAMP_BLACK_HAND, 4);
        CardView bobVampWithBlood = t3.spawnVampire(t3.bob(), VAMP_VENTRUE, 3);
        CardView bobVampDry = t3.spawnVampire(t3.bob(), VAMP_SABBAT_NON_BH_4, 0);
        CardView bobAlly = t3.spawnAlly(t3.bob(), CARD_CARLTON, 3);
        CardView dom1 = t3.spawnHandCard(t3.alice(), "100574");
        CardView dom2 = t3.spawnHandCard(t3.alice(), "100574");

        t3.enterMasterPhase(t3.alice(), 2);
        t3.playMaster(t3.alice(), dom1, Arg.of(Attributes.TARGET_MINION, bhTorpor));
        assertThat(dom1.attachedToId()).contains(bhTorpor.id());
        t3.playMaster(t3.alice(), dom2, Arg.of(Attributes.TARGET_MINION, bhReady));
        assertThat(dom2.attachedToId()).contains(bhReady.id());

        t3.enterMinionPhase(t3.alice());
        ActionView bleed = t3.declareBleed(t3.alice(), bhReady);
        assertThat(ActionModifier.blockAttemptBloodCost(t3.game(), bleed, bhReady, bobVampWithBlood)).isEqualTo(1);
        assertThat(ActionModifier.blockAttemptBloodCost(t3.game(), bleed, bhReady, bobAlly)).isZero();

        t3.passActionImpulse(t3.alice());
        // 0-blood vampire cannot pay 1 blood to attempt block
        assertThatThrownBy(() -> t3.declareBlock(t3.bob(), bobVampDry))
                .isInstanceOf(EngineInvalidArgumentException.class);
        // Vampire with 3 blood pays 1 blood (3 -> 2) to attempt block
        t3.declareBlock(t3.bob(), bobVampWithBlood);
        assertThat(bobVampWithBlood.blood()).isEqualTo(2);
    }

    // =========================================================================
    // 3. Key Substantive Remediations & Rulings
    // =========================================================================

    @Test
    void cadetBlackHandScopeCamarillaConclaveLastCounterPenaltyAndCaveOfApplesTorporSteal() {
        // 1. Cadet (100275) [LSJ 20070322]: NOT Black Hand while uncontrolled or after leaving Sabbat
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView uncSabbat = t1.spawnUncontrolled(t1.alice(), VAMP_SABBAT_NON_BH_4, 2);
        CardView cadet = t1.spawnHandCard(t1.alice(), "100275");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), cadet, Arg.of(Attributes.TARGET_CARD, uncSabbat));
        assertThat(cadet.attachedToId()).contains(uncSabbat.id());
        assertThat(uncSabbat.booleanValue(Card.BLACK_HAND, false).value()).isFalse();

        // Becomes controlled Sabbat vampire -> gains Black Hand!
        uncSabbat.moveTo(Region.READY);
        t1.game().reconcile();
        assertThat(uncSabbat.booleanValue(Card.BLACK_HAND, false).value()).isTrue();

        // Leaves Sabbat (becomes Camarilla) -> loses Black Hand!
        uncSabbat.set(Attributes.SECT, Sect.CAMARILLA.name());
        t1.game().reconcile();
        assertThat(uncSabbat.booleanValue(Card.BLACK_HAND, false).value()).isFalse();

        // 2. Camarilla Conclave (102269): burning 4th (final) counter preserves -1 vote penalty via CAMARILLA_CONCLAVE_PENALTIES
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView justicar = t2.spawnVampire(t2.alice(), VAMP_JUSTICAR_DOM, 6);
        CardView nonCamBishop = t2.spawnVampire(t2.bob(), VAMP_LASOMBRA_BISHOP, 5); // Sabbat Bishop (1 vote)
        CardView conclave = t2.spawnHandCard(t2.alice(), "102269");
        CardView pol = t2.spawnHandCard(t2.alice(), CARD_KINDRED_SEGREGATION);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), conclave);
        assertThat(conclave.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);
        // Set to 1 counter remaining (simulating the 4th and final counter burn)
        conclave.set(Attributes.COUNTERS, 1);

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_KINDRED_SEGREGATION, justicar, pol);
        t2.resolveCurrentActionUnblocked();
        ReferendumView ref = t2.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(nonCamBishop)).isEqualTo(1);

        t2.playAction(t2.alice(), "102269:use", t2.alice(), conclave, Arg.of(Attributes.OPTION, "MINUS_VOTE"));
        // 4th counter burned -> Conclave is in Ash Heap, yet -1 vote penalty is preserved on referendum!
        assertThat(conclave.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.optionalString(Attributes.CAMARILLA_CONCLAVE_PENALTIES).orElse(""))
                .contains(nonCamBishop.id().toString());
        assertThat(ref.totalVotesForMinion(nonCamBishop)).isZero();

        // 3. Cave of Apples (100311): targets prey's younger vampire in torpor & completes cleanly after steal prompt
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView ministry = t3.spawnVampire(t3.alice(), VAMP_MINISTRY, 6); // cap 6
        CardView preyTorporYounger = t3.spawnTorporVampire(t3.bob(), VAMP_SABBAT_CAP2, 1); // cap 2 in torpor
        MinionActionResolvers.addCorruptionCounter(preyTorporYounger, t3.alice().id(), 1); // 1/2 already
        CardView cave = t3.attachInPlayCard(t3.alice(), t3.alice(), "100311");

        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "100311:corrupt", ministry, cave,
                Arg.of(Attributes.TARGET_MINION, preyTorporYounger));
        t3.resolveCurrentActionUnblocked();
        // Steal prompt opened at 2/2 corruption counters
        assertThat(t3.game().view().currentGameAction()).isPresent();
        assertThat(t3.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CAVE_OF_APPLES_STEAL);
        t3.provideArg(t3.alice(), Attributes.OPTION, "STEAL");
        t3.passCancelWindow();
        assertThat(preyTorporYounger.controllerId()).isEqualTo(t3.alice().id());
        // Action completes cleanly without stalling!
        assertThat(t3.game().view().currentAction()).isEmpty();
        assertThat(t3.game().view().currentGameAction()).isEmpty();
    }

    @Test
    void chanjelinWardCostAndBlockAttemptGuardStBlaiseZeroCounterAndCityGangrelBloodHunt() {
        // 1. Chanjelin Ward (100326): +1 blood cost for opponent targeting action; forbidden during BLOCK_ATTEMPT ([LSJ 20041022])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView kiasyd = t1.spawnVampire(t1.alice(), VAMP_KIASYD, 5);
        CardView aliceBlocker = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView bobRusher = t1.spawnVampire(t1.bob(), VAMP_SABBAT_NON_BH_4, 4);
        CardView ward = t1.spawnHandCard(t1.alice(), "100326");
        CardView rush = t1.spawnHandCard(t1.bob(), CARD_BUMS_RUSH);

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), ward, Arg.of(Attributes.TARGET_MINION, kiasyd));
        assertThat(ward.attachedToId()).contains(kiasyd.id());

        // Bob plays Bum's Rush targeting Alice's Chanjelin-Warded Kiasyd -> CostModifier adds +1 blood!
        t1.enterMinionPhase(t1.bob());
        int bobBloodBefore = bobRusher.blood();
        t1.playAction(t1.bob(), CARD_BUMS_RUSH, bobRusher, rush, Arg.of(Attributes.TARGET_MINION, kiasyd));
        var cost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t1.game(), rush.card(), rush, GameActionType.ACTION, bobRusher, t1.bob(), null, 0, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(1);
        // Let Bum's Rush #1 resolve unblocked to verify the +1 blood cost is actually paid at resolution
        CardView rush2 = t1.spawnHandCard(t1.bob(), CARD_BUMS_RUSH);
        t1.resolveCurrentActionUnblocked();
        assertThat(bobRusher.blood()).isEqualTo(bobBloodBefore - 1);
        t1.resolveHandStrikeCombat();
        bobRusher.set(Attributes.LOCKED, false);

        // Bum's Rush #2: during BLOCK_ATTEMPT, Chanjelin Ward reaction is FORBIDDEN ([LSJ 20041022])
        CardView rush3 = t1.spawnHandCard(t1.bob(), CARD_BUMS_RUSH);
        t1.playAction(t1.bob(), CARD_BUMS_RUSH, bobRusher, rush2, Arg.of(Attributes.TARGET_MINION, kiasyd));
        t1.passActionImpulse(t1.bob());
        t1.declareBlock(t1.alice(), aliceBlocker);
        assertThat(t1.currentAction().state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(t1.game().gameActionDefinitions().byId("100326:fail_action")
                .isUsable(t1.game(), ward, kiasyd)).isFalse();
        // Finish blocked Rush #2 so Rush #3 can enter BLOCKS_DECLINED cleanly
        t1.passActionImpulse(t1.alice());
        t1.declareBlocked(t1.bob());
        t1.passActionImpulse(t1.alice());
        t1.resolveHandStrikeCombat();
        bobRusher.set(Attributes.LOCKED, false);

        // Bum's Rush #3: after declining blocks (BLOCKS_DECLINED), Chanjelin Ward burns to fail the action!
        t1.playAction(t1.bob(), CARD_BUMS_RUSH, bobRusher, rush3, Arg.of(Attributes.TARGET_MINION, kiasyd));
        t1.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t1.passActionImpulseTo(t1.alice());
        assertThat(t1.currentAction().state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(t1.game().gameActionDefinitions().byId("100326:fail_action")
                .isUsable(t1.game(), ward, kiasyd)).isTrue();
        t1.playAction(t1.alice(), "100326:fail_action", kiasyd, ward);
        assertThat(ward.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.game().view().currentAction()).isEmpty();

        // 2. Church of the Order of St. Blaise (100347): targets counter-using location at 0 counters ([PIB 20110712-1])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_SABBAT_NON_BH_4, 4);
        CardView stBlaise = t2.attachInPlayCard(t2.alice(), t2.alice(), "100347");
        CardView abattoir = t2.attachInPlayCard(t2.alice(), t2.alice(), "102313"); // Cursed Abattoir (.usesCounters())
        assertThat(abattoir.optionalInteger(Attributes.COUNTERS, 0)).isZero();

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "100347:add_counter", t2.alice(), stBlaise,
                Arg.of(Attributes.TARGET_CARD, abattoir));
        assertThat(stBlaise.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(abattoir.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // 3. City Gangrel Connections (100351): +1 vote during political action, 0 during Blood Hunt
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        t3.spawnVampire(t3.alice(), VAMP_GANGREL_ANTI, 3);
        CardView caller = t3.spawnVampire(t3.alice(), VAMP_JUSTICAR_DOM, 6);
        CardView victim = t3.spawnTorporVampire(t3.bob(), VAMP_SABBAT_CAP2, 0);
        t3.attachInPlayCard(t3.alice(), t3.alice(), "100351");
        CardView pol3 = t3.spawnHandCard(t3.alice(), CARD_KINDRED_SEGREGATION);

        t3.enterMinionPhase(t3.alice());
        assertThat(t3.alice().integerValue(Attributes.VOTES, 0).value()).isZero();
        t3.playAction(t3.alice(), CARD_KINDRED_SEGREGATION, caller, pol3);
        assertThat(t3.alice().integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.alice(), caller);

        // Blood Hunt referendum (not a political action) -> 0 votes from City Gangrel Connections!
        StandardMinionLifecycleActions.startBloodHuntReferendum(t3.game(), caller, t3.alice().id(), victim);
        t3.game().handleAllEvents();
        assertThat(t3.game().view().currentReferendum()).isPresent();
        assertThat(t3.alice().integerValue(Attributes.VOTES, 0).value()).isZero();
    }

    @Test
    void commandPerformanceStealthAndTitledAndArchetypesDabblerCavalierRejectOutOfPlay() {
        // 1. Command Performance (100383) [LSJ 20080604]: exact +1 stealth (not +2) and requiresTitled
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_DAUGHTER, 5);
        CardView untitled = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView titled = t1.spawnVampire(t1.bob(), VAMP_JUSTICAR_DOM, 6);
        CardView cp = t1.attachInPlayCard(t1.alice(), t1.alice(), "100383");

        t1.enterMinionPhase(t1.bob());
        assertThat(t1.game().gameActionDefinitions().byId("100383:burn")
                .isAssignable(t1.game(), untitled)).isFalse();
        assertThat(t1.game().gameActionDefinitions().byId("100383:burn")
                .isUsable(t1.game(), cp, titled)).isTrue();
        t1.playAction(t1.bob(), "100383:burn", titled, cp);
        assertThat(t1.currentAction().stealth()).isEqualTo(1); // exact +1, NOT +2!
        assertThat(t1.currentAction().definition().requiresTitled()).isTrue();

        // 2. Archetypes (100407 Conniver, 100485 Dabbler, 100310 Cavalier, 100482 Curmudgeon) reject out-of-play vampires
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnUncontrolled(t2.alice(), VAMP_VENTRUE, 2);
        t2.enterMasterPhase(t2.alice(), 1);
        for (String archId : List.of("100407", "100485", "100310", "100482")) {
            CardView archCard = t2.spawnHandCard(t2.alice(), archId);
            assertThat(t2.game().gameActionDefinitions().byId(archId)
                    .isUsable(t2.game(), archCard, t2.alice()))
                    .as("Archetype %s rejects uncontrolled-only board", archId)
                    .isFalse();
        }

        // 3. Dabbler (100485) [ANK 20220411]: canceled card discipline still counts + optional decline leaves Dabbler unused
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView dabblerVamp = t3.spawnVampire(t3.alice(), VAMP_DOM_OBF_PRE, 6); // DOM, OBF, pre
        CardView bobBlocker3 = t3.spawnVampire(t3.bob(), VAMP_VENTRUE, 5);
        CardView dabbler = t3.attachInPlayCard(t3.alice(), dabblerVamp, "100485");
        CardView govern = t3.spawnHandCard(t3.alice(), CARD_GOVERN);          // [dom]
        CardView lic = t3.spawnHandCard(t3.alice(), CARD_LOST_IN_CROWDS);     // [obf]
        CardView aire = t3.spawnHandCard(t3.alice(), CARD_AIRE_OF_ELATION);   // [pre]
        CardView di = t3.spawnHandCard(t3.bob(), CARD_DIRECT_INTERVENTION);
        t3.bob().set(Attributes.MASTER_ACTIONS, 1);

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), govern, 0, dabblerVamp);
        // Play Aire of Elation ([pre]) in MODIFY_ACTION and have Bob cancel it with Direct Intervention!
        String aireActionId = aire.card().gameActionIds().getFirst();
        t3.chooseAction(t3.alice(), aireActionId, dabblerVamp, aire);
        t3.playMaster(t3.bob(), di);
        // Have Bob declare a block so Lost in Crowds ([obf] +1 stealth) is legal in BLOCK_ATTEMPT!
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bobBlocker3);
        t3.passActionImpulse(t3.bob());
        t3.playCardAction(t3.alice(), lic, 0, dabblerVamp);
        t3.passActionImpulse(t3.alice());
        t3.ceaseBlock(t3.bob());

        // All 3 disciplines (dom, obf, pre) were recorded despite Aire of Elation being canceled!
        String usedDisc = t3.currentAction().optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        assertThat(usedDisc.split(",")).hasSize(3);

        t3.resolveCurrentActionUnblocked();
        // Dabbler optional prompt opens -> Alice declines -> no blood gained (Govern's own 1-blood cost leaves 5), remains locked, Dabbler NOT marked used!
        int bloodAfterGovern = dabblerVamp.blood();
        assertThat(t3.game().view().currentGameAction()).isPresent();
        assertThat(t3.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.DABBLER_CHOICE_ACTION);
        t3.provideArg(t3.alice(), Attributes.DABBLER_CHOICE, "DECLINE");
        t3.passCancelWindow();
        assertThat(dabblerVamp.blood()).isEqualTo(bloodAfterGovern);
        assertThat(dabblerVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(dabbler.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)).isFalse();

        // 4. Cavalier (100310) [LSJ 20100315]: rescue blood cost triggers optional unlock prompt
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView rescuer = t4.spawnVampire(t4.alice(), VAMP_VENTRUE, 5);
        CardView torporVamp = t4.spawnTorporVampire(t4.alice(), VAMP_SMALL, 0); // rescuer pays all 2 blood
        CardView cavalier = t4.attachInPlayCard(t4.alice(), rescuer, "100310");

        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), StandardGameActions.RESCUE, rescuer, null,
                Arg.of(Attributes.TARGET_MINION, torporVamp));
        t4.resolveCurrentActionUnblocked();
        assertThat(torporVamp.region()).isEqualTo(Region.READY);
        assertThat(rescuer.blood()).isEqualTo(3); // paid 2 blood rescue cost

        // Optional Cavalier unlock prompt opens -> Alice chooses UNLOCK (burns 1 blood: 3 -> 2, unlocks!)
        assertThat(t4.game().view().currentGameAction()).isPresent();
        assertThat(t4.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100310:unlock_choice");
        t4.provideArg(t4.alice(), Attributes.OPTION, "UNLOCK");
        t4.passCancelWindow();
        assertThat(rescuer.blood()).isEqualTo(2);
        assertThat(rescuer.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(cavalier.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)).isTrue();
    }

    @Test
    void crocodileTempleDeadPoolDisPaterDreamsOfTheSphinxAndDiaDeLosMuertosRulings() {
        // 1. The Crocodile Temple (100449) [ANK 20180326]: reachable in POST_ACTION; blocked if ousted
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView bleeder = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        t1.spawnVampire(t1.bob(), VAMP_MINISTRY, 5);
        CardView temple = t1.attachInPlayCard(t1.bob(), t1.bob(), "100449");

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), bleeder);
        t1.advanceActionTo(ActionState.POST_ACTION);
        t1.passActionImpulseTo(t1.bob());
        assertThat(t1.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(t1.game().gameActionDefinitions().byId("100449:smite")
                .isUsable(t1.game(), temple, t1.bob())).isTrue();
        t1.playAction(t1.bob(), "100449:smite", t1.bob(), temple);
        assertThat(temple.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleeder.blood()).isEqualTo(4);
        t1.resolveCurrentActionUnblocked();

        // Oust guard: if Bob is ousted by the bleed, The Crocodile Temple cannot be used
        CardTestHarness t1b = CardTestHarness.threePlayer();
        CardView bleeder2 = t1b.spawnVampire(t1b.alice(), VAMP_VENTRUE, 5);
        t1b.spawnVampire(t1b.bob(), VAMP_MINISTRY, 5);
        CardView temple2 = t1b.attachInPlayCard(t1b.bob(), t1b.bob(), "100449");
        t1b.bob().set(Attributes.POOL, 1);
        t1b.enterMinionPhase(t1b.alice());
        t1b.declareBleed(t1b.alice(), bleeder2);
        t1b.resolveCurrentActionUnblocked();
        assertThat(t1b.bob().isOusted()).isTrue();
        assertThat(t1b.game().gameActionDefinitions().byId("100449:smite")
                .isUsable(t1b.game(), temple2, t1b.bob())).isFalse();

        // 2. Dead Pool (102299): +2 minion votes via addMinionBonusVotes, respecting abstain
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView lasombra = t2.spawnVampire(t2.alice(), VAMP_LASOMBRA_PRINCE, 6); // 2 votes
        CardView deadPool = t2.attachInPlayCard(t2.alice(), t2.alice(), "102299");
        deadPool.set(Attributes.COUNTERS, 2);
        CardView pol2 = t2.spawnHandCard(t2.alice(), CARD_KINDRED_SEGREGATION);

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_KINDRED_SEGREGATION, lasombra, pol2);
        t2.resolveCurrentActionUnblocked();
        ReferendumView ref = t2.advanceReferendumTo(ReferendumState.POLLING);
        int baseVotes = ref.totalVotesForMinion(lasombra);
        t2.playAction(t2.alice(), "102299:votes", lasombra, deadPool);
        assertThat(deadPool.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(lasombra)).isEqualTo(baseVotes + 2);
        // Once abstaining, Dead Pool +2 votes is no longer usable for that vampire
        ref.cancelMinionVotesAndAbstain(lasombra.id(), "test abstain");
        assertThat(t2.game().gameActionDefinitions().byId("102299:votes")
                .isUsable(t2.game(), deadPool, lasombra)).isFalse();

        // 3. Dis Pater (100548) [LSJ 20050422]: BLOCKS_DECLINED window, exact 7 ash-heap cards, lockout
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView giovanni = t3.spawnVampire(t3.alice(), VAMP_GIOVANNI, 6);
        CardView disPater = t3.attachInPlayCard(t3.alice(), t3.alice(), "100548");
        CardView cond = t3.spawnHandCard(t3.alice(), CARD_CONDITIONING);
        List<CardView> ashCards = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            ashCards.add(t3.spawnAshHeapCard(t3.alice(), CARD_ASCENDANCE));
        }

        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), giovanni);
        t3.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t3.passActionImpulseTo(t3.alice());
        // With only 6 ash heap cards, Dis Pater is NOT usable
        assertThat(t3.game().gameActionDefinitions().byId("100548:bleed_boost")
                .isUsable(t3.game(), disPater, t3.alice())).isFalse();
        // Add 7th ash heap card -> now usable
        ashCards.add(t3.spawnAshHeapCard(t3.alice(), CARD_ASCENDANCE));
        assertThat(t3.game().gameActionDefinitions().byId("100548:bleed_boost")
                .isUsable(t3.game(), disPater, t3.alice())).isTrue();

        String sevenIds = ashCards.stream().map(c -> c.id().toString()).collect(Collectors.joining(","));
        int bobPoolBefore = t3.bob().pool();
        t3.playAction(t3.alice(), "100548:bleed_boost", t3.alice(), disPater,
                Arg.of(Attributes.TARGET_CARD_2, sevenIds));
        assertThat(ashCards).allMatch(c -> c.region() == Region.REMOVED);
        assertThat(t3.currentAction().optionalBoolean(Attributes.WOULD_BE_SUCCESSFUL_PHASE_ENTERED, false)).isTrue();
        // [LSJ 20050422]: Earlier-window modifier Conditioning is now locked out!
        String condActionId = cond.card().gameActionIds().getFirst();
        assertThat(t3.game().gameActionDefinitions().byId(condActionId)
                .isUsable(t3.game(), cond, giovanni)).isFalse();
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore - 2); // 1 base + 1 Dis Pater

        // 4. Dreams of the Sphinx (100588) [LSJ 20100812]: TEMP_HAND_SIZE_EOT expires at discard END, not begin
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView dreams = t4.attachInPlayCard(t4.alice(), t4.alice(), "100588");
        int normalHandSize = t4.alice().effectiveHandSize();
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100588:hand_size", t4.alice(), dreams);
        assertThat(t4.alice().optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0)).isEqualTo(2);
        assertThat(t4.alice().effectiveHandSize()).isEqualTo(normalHandSize + 2);

        // Entering DISCARD phase does NOT expire TEMP_HAND_SIZE_EOT!
        t4.enterDiscardPhase(t4.alice());
        assertThat(t4.alice().optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0)).isEqualTo(2);
        assertThat(t4.alice().effectiveHandSize()).isEqualTo(normalHandSize + 2);

        // Ending DISCARD phase (switching to next player's UNLOCK) expires TEMP_HAND_SIZE_EOT!
        t4.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t4.game().handleAllEvents();
        assertThat(t4.alice().optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0)).isZero();
        assertThat(t4.alice().effectiveHandSize()).isEqualTo(normalHandSize);

        // 5. Día de los Muertos (100541) [ANK 20190104]: canceled play still sets DIA_DE_LOS_MUERTOS_PLAYED = true
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView ddm1 = t5.spawnHandCard(t5.alice(), "100541");
        CardView ddm2 = t5.spawnHandCard(t5.alice(), "100541");
        CardView sr = t5.spawnHandCard(t5.bob(), CARD_SUDDEN_REVERSAL);
        t5.bob().set(Attributes.MASTER_ACTIONS, 1);
        t5.enterMasterPhase(t5.alice(), 2);
        t5.chooseAction(t5.alice(), "100541", t5.alice(), ddm1);
        assertThat(t5.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t5.playMaster(t5.bob(), sr);
        assertThat(ddm1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t5.game().view().optionalBoolean(Attributes.DIA_DE_LOS_MUERTOS_PLAYED, false)).isTrue();
        // Second copy cannot be played for the rest of the game!
        assertThat(t5.game().gameActionDefinitions().byId("100541")
                .isUsable(t5.game(), ddm2, t5.alice())).isFalse();
    }
}
