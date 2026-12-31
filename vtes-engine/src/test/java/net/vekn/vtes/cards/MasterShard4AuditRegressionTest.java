package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.master.MasterShard4StubHelpersM;
import net.vekn.vtes.effects.arguments.OptionTokens;
import net.vekn.vtes.cards.library.master.MasterShard4StubHelpersNtoO;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Masters Shard 4
 * ({@code MasterCardsItoO.java}: {@code Illegal Search and Seizure} {@code 100951} through
 * {@code Oxford University, England} {@code 101341}, 99 cards), covering all 34 newly
 * implemented stubs and key substantive remediations and official rulings.
 */
class MasterShard4AuditRegressionTest {

    // Verified KRCG crypt card IDs (.cache/vtes.json)
    private static final String VAMP_VENTRUE = "200040";                 // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_VENTRUE_PRINCE_8 = "201529";        // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_CAP4_DOM = "200045";                // Aleph (cap 4, dom/AUS)
    private static final String VAMP_ANARCH_1 = "200076";                // Anarch Convert (Anarch Caitiff, cap 1, no disc)
    private static final String VAMP_ANARCH_7 = "200039";                // Alabástrom (Anarch Gargoyle, cap 7)
    private static final String VAMP_TREMERE_ANTI_CARDINAL = "200152";   // Ayelea (Sabbat Tremere anti Cardinal, cap 10)
    private static final String VAMP_TREMERE_ANTI_BISHOP = "200429";     // Eric Kressida (Sabbat Tremere anti Bishop, cap 8, no pre)
    private static final String VAMP_MINISTRY_6 = "200029";              // Aisha (Independent Ministry, cap 6)
    private static final String VAMP_PANDER_6 = "200051";                // Alfred Benezri (Sabbat Pander Bishop, cap 6)
    private static final String VAMP_HARBINGER_7 = "200042";             // Alcoan (Sabbat Harbinger of Skulls, cap 7)
    private static final String VAMP_SABBAT_CAP4 = "200002";             // Aaron Bathurst (Sabbat Nosferatu anti, cap 4)
    private static final String VAMP_TOREADOR_6 = "200016";              // Adrianne (Camarilla Toreador, cap 6)
    private static final String VAMP_PRINCE_PARIS = "200478";            // François Villon (Camarilla Toreador Prince of Paris, cap 10)
    private static final String VAMP_TOREADOR_ANTI_5 = "200067";         // Amber (Sabbat Toreador antitribu, cap 5)
    private static final String VAMP_MALKAVIAN_8 = "201634";             // Abraham Mellon (Camarilla Malkavian, cap 8)
    private static final String VAMP_MALKAVIAN_ANTI_5 = "200122";        // Apache Jones (Sabbat Malkavian antitribu, cap 5)
    private static final String VAMP_INFERNAL_BAALI = "200154";          // Azaneal (Independent Baali, cap 7, Infernal)
    private static final String VAMP_AKUNANSE_7 = "200028";              // Aisata Swanou (Laibon Akunanse, cap 7)
    private static final String VAMP_AKUNANSE_3 = "200353";              // Dolie (Laibon Akunanse, cap 3)
    private static final String VAMP_GIOVANNI = "200010";                // Accorri Giovanni (Independent Giovanni, cap 6)
    private static final String VAMP_SALUBRI = "201663";                 // Abaddon (Salubri, cap 8, Scarce)
    private static final String VAMP_SCARCE_TRUE_BRUJAH = "200037";      // Al-Muntaquim (Independent True Brujah, cap 8, Scarce)
    private static final String VAMP_MITHRAS = "201001";                 // Mithras (Camarilla Ventrue, cap 11)
    private static final String VAMP_NOSFERATU_4 = "200022";             // Agrippina (Camarilla Nosferatu, cap 4)
    private static final String VAMP_BANU_HAQIM_5 = "200004";            // Abd al-Rashid (Independent Banu Haqim, cap 5)
    private static final String VAMP_BANU_HAQIM_7 = "200007";            // Abid bin Haji (Camarilla Banu Haqim, cap 7)
    private static final String VAMP_BRUJAH_8 = "200033";                // Akram (Camarilla Brujah Primogen, cap 8)
    private static final String VAMP_BRUJAH_ANTI_4 = "200046";           // Alessandro Garcia (Sabbat Brujah anti, cap 4)
    private static final String VAMP_BRUJAH_ANTI_7 = "200071";           // Amelia (Sabbat Brujah anti Bishop, cap 7)

    // Verified KRCG library card IDs (.cache/vtes.json)
    private static final String CARD_ASCENDANCE = "100104";              // Ascendance (Master)
    private static final String CARD_GOVERN = "100845";                  // Govern the Unaligned (Action, [dom]/[DOM])
    private static final String CARD_ENTRANCEMENT = "100652";            // Entrancement (Action, [pre]/[PRE])
    private static final String CARD_KINDRED_SEGREGATION = "101053";     // Kindred Segregation (Political Action)
    private static final String CARD_BECOMING_ENNOIA = "100215";         // Blood Trade (unconditional Event: Gehenna)
    private static final String CARD_MAGNUM = "100001";                  // .44 Magnum (Equipment: Weapon, 2 pool, 2R)
    private static final String CARD_ASSAULT_RIFLE = "100107";           // Assault Rifle (Equipment: Weapon, 5 pool)
    private static final String CARD_BANG_NAKH = "100130";               // Bang Nakh (Equipment: Melee weapon, str+2)
    private static final String CARD_MUMMY_QETU = "101527";              // Qetu the Evil Doer (Ally: Mummy, 3L/1S/2B)
    private static final String CARD_CARLTON = "100298";                 // Carlton Van Wyk (Ally: Mortal, 3L)
    private static final String CARD_OP_ANTIGEN_ALLY = "102237";         // ECTU Operative (Ally: Operation Antigen, 3L)
    private static final String CARD_WASH = "102151";                    // Wash (Master: out-of-turn cancel master)
    private static final String CARD_DIRECT_INTERVENTION = "100545";     // Direct Intervention (Master: OOT cancel)
    private static final String CARD_SPORT_BIKE = "101856";              // Sport Bike (Equipment: Vehicle)
    private static final String CARD_HAWG = "100898";                    // Hawg (Equipment: Vehicle)
    private static final String CARD_VILLEIN = "102121";                 // Villein (Master: trifle)
    private static final String CARD_VENTRUE_HQ = "102109";              // Ventrue Headquarters (Master: unique location)
    private static final String CARD_TERROR_FRENZY = "101960";           // Terror Frenzy (Combat: Frenzy, [ani], 1 blood)
    private static final String CARD_BUMS_RUSH = "100266";               // Bum's Rush (Action: enter combat, no disc)
    private static final String CARD_OBFUSCATE = "101310";               // Obfuscate (Master: Discipline)
    private static final String CARD_ORUN = "101331";                    // Orun (Master: trifle)
    private static final String CARD_AYE = "100120";                     // Aye (Master: trifle)
    private static final String CARD_BLOOD_COST_ACTION = "100100";       // Art's Traumatic Essence (Action, 1 blood, [aus])

    private static void passCancelPriority(CardTestHarness t, PlayerView player) {
        t.game().queue().push(Events.passCancelPriority(player.id()));
        t.game().handleAllEvents();
    }

    // =========================================================================
    // 1. Catalog & Traits (All 99 Shard 4 Master Cards)
    // =========================================================================

    @Test
    void all99MasterShard4CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard4Ids = List.of(
                // Part 1 (35)
                "100951", "100967", "100968", "100969", "100975", "100976", "100979", "100984",
                "100985", "100993", "100996", "100997", "101000", "101012", "101013", "101019",
                "101024", "101030", "101036", "101042", "101048", "101054", "101059", "101060",
                "101067", "101068", "101070", "101074", "101076", "101078", "101084", "101086",
                "101091", "101095", "101097",
                // Part 2 (35)
                "101100", "101102", "101103", "101104", "101108", "101110", "101112", "101120",
                "101121", "101127", "101133", "101136", "101139", "101140", "101145", "101149",
                "101150", "101151", "101152", "101153", "101155", "101157", "101158", "101163",
                "101171", "101172", "101183", "101187", "101189", "102252", "101198", "101207",
                "101210", "101217", "101219",
                // Part 3 (29)
                "101225", "101228", "102240", "102241", "101229", "102242", "101237", "101238",
                "101242", "101243", "101253", "101267", "101277", "101278", "101294", "101295",
                "101298", "101300", "101303", "101308", "101310", "102277", "101311", "101312",
                "101326", "101331", "101335", "101336", "101341");
        assertThat(shard4Ids).hasSize(99);

        for (String id : shard4Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Audited unique traits (including all newly audited unique masters/locations)
        for (String uniqueId : List.of(
                "100967", "100968", "100969", "100975", "100979", "100984", "100985", "100996",
                "101013", "101019", "101024", "101030", "101042", "101048", "101060", "101067",
                "101068", "101070", "101074", "101076", "101078", "101091", "101102", "101110",
                "101120", "101127", "101136", "101139", "101140", "101163", "101171", "101172",
                "101187", "101189", "102252", "101207", "101210", "102240", "101229", "102242",
                "101237", "101238", "101243", "101277", "101278", "101294", "101300", "101326",
                "101341")) {
            assertThat(t.cards().byId(uniqueId).isUnique()).as("Card %s unique", uniqueId).isTrue();
        }

        // Maleficia (101149): trifle non-Discipline skill master (NOT a Discipline card!)
        Card maleficia = t.cards().byId("101149");
        assertThat(maleficia.isTrifle()).isTrue();
        assertThat(maleficia.isDisciplineMaster()).isFalse();

        // Standard Discipline masters in Shard 4
        for (String discId : List.of("101267", "101310", "102277", "101312")) {
            assertThat(t.cards().byId(discId).isDisciplineMaster()).as("Card %s discipline master", discId).isTrue();
        }

        // Boons, Archetypes, OOTs, Counter attributes
        for (String boonId : List.of("101095", "101103", "101145", "101219")) {
            assertThat(t.cards().byId(boonId).isBoon()).as("Card %s boon", boonId).isTrue();
            assertThat(t.cards().byId(boonId).hasSubtype("Out-of-turn")).as("Card %s OOT", boonId).isTrue();
        }
        assertThat(t.cards().byId("101121").isArchetype()).isTrue();
        assertThat(t.cards().byId("101242").isArchetype()).isTrue();
        assertThat(t.cards().byId("100967").get(Attributes.CARD_COUNTER_ATTRIBUTE)).isEqualTo(Attributes.COUNTERS);
        assertThat(t.cards().byId("101078").get(Attributes.CARD_COUNTER_ATTRIBUTE)).isEqualTo(Attributes.COUNTERS);
        assertThat(t.cards().byId("101030").get(Attributes.CARD_COUNTER_ATTRIBUTE)).isEqualTo(Attributes.BLOOD);
    }

    // =========================================================================
    // 2. I–K Stubs & Key Remediations
    // =========================================================================

    @Test
    void illegalSearchAndSeizureChecksMeleeDamageEffectivePoolCostAndDealsAllyLifeDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ally = t.spawnAlly(t.bob(), CARD_CARLTON, 2); // 2-life ally (must NOT burn on 1 damage!)
        CardView vamp = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView magnum = t.attachInPlayCard(t.bob(), vamp, CARD_MAGNUM); // 2 pool, 2R -> NOT eligible
        CardView search = t.spawnHandCard(t.alice(), "100951");

        t.enterMasterPhase(t.alice(), 2);
        assertThat(t.game().gameActionDefinitions().byId("100951")
                .isUsable(t.game(), search, t.alice())).isFalse();

        // Assault Rifle (5 pool > 2) on 2-life ally -> eligible; burns rifle, ally takes 1 LIFE damage (2 -> 1)!
        CardView rifle = t.attachInPlayCard(t.bob(), ally, CARD_ASSAULT_RIFLE);
        assertThat(t.game().gameActionDefinitions().byId("100951")
                .isUsable(t.game(), search, t.alice())).isTrue();
        t.playMaster(t.alice(), search, Arg.of(Attributes.TARGET_CARD, rifle));
        assertThat(rifle.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ally.region()).isEqualTo(Region.READY);
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);

        // Melee damage check ([RTR 19980623]): Bang Nakh (str+2) on strength-2 bearer = 4 > 3 -> eligible!
        vamp.set(Attributes.STRENGTH, 2);
        CardView bangNakh = t.attachInPlayCard(t.bob(), vamp, CARD_BANG_NAKH);
        CardView search2 = t.spawnHandCard(t.alice(), "100951");
        int vampBloodBefore = vamp.blood();
        t.playMaster(t.alice(), search2, Arg.of(Attributes.TARGET_CARD, bangNakh));
        assertThat(bangNakh.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(vamp.blood()).isEqualTo(vampBloodBefore - 1);
    }

    @Test
    void inMemoryOfTheTwoLandsUsesCountersChecksPreResolutionBleedAndPreservesStrengthAfterBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_MINISTRY_6, 5); // 1 Ministry
        CardView mummy = t.spawnAlly(t.alice(), CARD_MUMMY_QETU, 3); // 1 Mummy -> total 2 counters
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView memory = t.spawnHandCard(t.alice(), "100967");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), memory);
        assertThat(memory.region()).isEqualTo(Region.IN_PLAY);
        assertThat(memory.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Pre-resolution bleed by acting mummy: burn 1 counter for +1 bleed (2 -> 1)
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), mummy);
        int bleedBefore = bleed.bleedAmount();
        t.playAction(t.alice(), "100967:buff", t.alice(), memory,
                Arg.of(Attributes.OPTION, "BLEED"),
                Arg.of(Attributes.TARGET_MINION, mummy));
        assertThat(bleed.bleedAmount()).isEqualTo(bleedBefore + 1);
        assertThat(memory.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Block enters combat; burn LAST counter for +1 strength -> card burns, strength bonus survives on ActionView!
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.passAllActionImpulse();
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        t.passCombatImpulseTo(t.alice());
        int strBefore = combat.effectiveStrength(mummy.id());
        t.playAction(t.alice(), "100967:buff", t.alice(), memory,
                Arg.of(Attributes.OPTION, "STRENGTH"),
                Arg.of(Attributes.TARGET_MINION, mummy));
        assertThat(memory.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleed.actionStrengthBonus(mummy.id())).isEqualTo(1);
        assertThat(combat.effectiveStrength(mummy.id())).isEqualTo(strBefore + 1);
    }

    @Test
    void inbaseDiscotekFrankfurtTriggersOptionalLockPromptOnHuntBloodGained() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hunter = t.spawnVampire(t.alice(), VAMP_VENTRUE, 2); // cap 6, blood 2
        CardView discotek = t.spawnHandCard(t.alice(), "100968");

        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), discotek);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(discotek.region()).isEqualTo(Region.IN_PLAY);

        // Hunt resolves -> HUNT_BLOOD_GAINED opens 100968:add_blood prompt
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, hunter, null);
        t.resolveCurrentActionUnblocked();
        assertThat(hunter.blood()).isEqualTo(3);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100968:add_blood");

        t.provideArg(t.alice(), Attributes.OPTION, "YES");
        t.passCancelWindow();
        assertThat(discotek.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hunter.blood()).isEqualTo(4);
    }

    @Test
    void inceptorImprintsThreeLibraryCardsPlaysCopyAsSuperiorAndBurnsImprintedOnLeavePlay() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cap1 = t.spawnVampire(t.alice(), VAMP_ANARCH_1, 2); // cap 1, no disciplines
        CardView inceptor = t.spawnHandCard(t.alice(), "100969");
        CardView imprintEntrancement = t.spawnHandCard(t.alice(), CARD_ENTRANCEMENT);
        CardView imprintAsc = t.spawnAshHeapCard(t.alice(), CARD_ASCENDANCE);
        CardView imprintLib = t.spawnLibraryCard(t.alice(), CARD_BUMS_RUSH);
        CardView handEntrancement = t.spawnHandCard(t.alice(), CARD_ENTRANCEMENT);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_CARLTON, 3);

        t.enterMasterPhase(t.alice(), 1);
        String threeIds = imprintEntrancement.id() + "," + imprintAsc.id() + "," + imprintLib.id();
        t.playMaster(t.alice(), inceptor,
                Arg.of(Attributes.TARGET_MINION, cap1),
                Arg.of(Attributes.TARGET_CARD, threeIds));
        assertThat(inceptor.attachedToId()).contains(cap1.id());
        assertThat(imprintEntrancement.region()).isEqualTo(Region.REMOVED);
        assertThat(imprintAsc.region()).isEqualTo(Region.REMOVED);
        assertThat(imprintLib.region()).isEqualTo(Region.REMOVED);
        assertThat(inceptor.optionalString(Attributes.INCEPTOR_CARDS).orElse("")).contains(CARD_ENTRANCEMENT);

        // Cap-1 discipline-less vampire plays Entrancement at superior [PRE] (index 1: steal ally) via Inceptor!
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(handEntrancement, cap1)).hasSizeGreaterThanOrEqualTo(2);
        t.playCardAction(t.alice(), handEntrancement, 1, cap1, Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(t.alice().id());

        // [LSJ 20021128]: Burning Inceptor burns all 3 imprinted cards to owner's ash heap
        StandardGameActions.burnPermanentToAshHeap(t.game(), inceptor);
        t.game().handleAllEvents();
        assertThat(imprintEntrancement.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(imprintAsc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(imprintLib.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void infamousInsurgentInfamousWarlockAndInfernalPactWorkEndToEnd() {
        // 1. Infamous Insurgent (100975): Red List Anarch -> Infernal, Bahari, +2 votes, unlock Anarch without locking
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView anarch = t1.spawnVampire(t1.alice(), VAMP_ANARCH_7, 5);
        anarch.set(Card.RED_LIST, true);
        CardView lockedAnarch = t1.spawnVampire(t1.alice(), VAMP_ANARCH_1, 1);
        lockedAnarch.set(Attributes.LOCKED, true);
        CardView insurgent = t1.spawnHandCard(t1.alice(), "100975");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), insurgent, Arg.of(Attributes.TARGET_MINION, anarch));
        assertThat(anarch.booleanValue(Card.INFERNAL, false).value()).isTrue();
        assertThat(anarch.booleanValue(Attributes.BAHARI, false).value()).isTrue();
        assertThat(anarch.integerValue(Attributes.VOTES, 0).value()).isEqualTo(2);

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100975:unlock_anarch", t1.alice(), insurgent,
                Arg.of(Attributes.TARGET_MINION, lockedAnarch));
        assertThat(lockedAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(insurgent.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 2. Infamous Warlock (100976): titled Tremere antitribu cannot cast votes or ballots
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView cardinal = t2.spawnVampire(t2.alice(), VAMP_TREMERE_ANTI_CARDINAL, 6);
        CardView warlock = t2.spawnHandCard(t2.alice(), "100976");
        CardView pol = t2.spawnHandCard(t2.alice(), CARD_KINDRED_SEGREGATION);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), warlock, Arg.of(Attributes.TARGET_MINION, cardinal));
        assertThat(cardinal.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()).isTrue();
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_KINDRED_SEGREGATION, cardinal, pol);
        t2.resolveCurrentActionUnblocked();
        ReferendumView ref = t2.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(cardinal)).isZero();

        // 3. Infernal Pact (100979) [LSJ 19980303]: plays chosen Discipline as superior WITHOUT actually having it
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView tremAnti = t3.spawnVampire(t3.alice(), VAMP_TREMERE_ANTI_BISHOP, 6); // no Presence
        CardView pact = t3.spawnHandCard(t3.alice(), "100979");
        CardView entrancement = t3.spawnHandCard(t3.alice(), CARD_ENTRANCEMENT); // [pre]/[PRE]
        CardView bobAlly = t3.spawnAlly(t3.bob(), CARD_CARLTON, 3);

        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), pact,
                Arg.of(Attributes.TARGET_MINION, tremAnti),
                Arg.of(Attributes.OPTION, Disciplines.PRESENCE));
        assertThat(pact.optionalString(Attributes.INFERNAL_PACT_DISCIPLINE)).contains(Disciplines.PRESENCE);
        assertThat(tremAnti.optionalString("pre")).isEmpty();
        assertThat(tremAnti.optionalString("PRE")).isEmpty();
        t3.enterMinionPhase(t3.alice());
        assertThat(t3.usableActions(entrancement, tremAnti)).hasSizeGreaterThanOrEqualTo(2);
        t3.playCardAction(t3.alice(), entrancement, 1, tremAnti, Arg.of(Attributes.TARGET_MINION, bobAlly));
        t3.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(t3.alice().id());
    }

    @Test
    void instabilityOffersOptionalPreyEdgeAndIsCancelSafeOncePerTurn() {
        // Case 1: Uncontrolled Edge -> Alice gains 2 pool and prey (Bob) prompted to take Edge
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView inst = t1.spawnHandCard(t1.alice(), "100993");
        t1.enterMasterPhase(t1.alice(), 1);
        int poolBefore = t1.alice().pool();
        t1.playMaster(t1.alice(), inst);
        assertThat(t1.alice().pool()).isEqualTo(poolBefore + 2);
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100993:prey_edge");
        t1.provideArg(t1.bob(), Attributes.OPTION, "YES");
        t1.passCancelWindow();
        assertThat(t1.game().view().edgeHolderId()).contains(t1.bob().id());

        // Case 2 [ANK 20190104]: Canceled Instability STILL consumes the once-per-turn limit!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView inst1 = t2.spawnHandCard(t2.alice(), "100993");
        CardView inst2 = t2.spawnHandCard(t2.alice(), "100993");
        CardView wash = t2.spawnHandCard(t2.bob(), CARD_WASH);
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);

        t2.enterMasterPhase(t2.alice(), 2);
        t2.chooseAction(t2.alice(), "100993", t2.alice(), inst1);
        t2.chooseAction(t2.bob(), CARD_WASH, t2.bob(), wash);
        t2.passCancelWindow();
        assertThat(inst1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.alice().pool()).isEqualTo(20);
        assertThat(t2.game().gameActionDefinitions().byId("100993")
                .isUsable(t2.game(), inst2, t2.alice())).isFalse();
    }

    @Test
    void intoTheFireAndOutOfTheFryingPanChangeSectWithNonDestructiveTitleSuspension() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 5); // Camarilla Prince
        CardView intoFire = t.spawnHandCard(t.alice(), "101000");
        CardView outOfPan = t.spawnHandCard(t.alice(), "101336");

        t.enterMasterPhase(t.alice(), 1);
        // Into the Fire (trifle): Camarilla Prince -> Sabbat; title non-destructively suspended ([LSJ 20060904])
        t.playMaster(t.alice(), intoFire, Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(t.alice().masterActions()).isEqualTo(1);
        assertThat(prince.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.SABBAT);
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(CardRequirements.isTitled().test(t.game(), prince)).isFalse();

        // Out of the Frying Pan (trifle): returns Sabbat vampire -> Camarilla; Prince title is restored!
        t.playMaster(t.alice(), outOfPan, Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(prince.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.CAMARILLA);
        assertThat(CardRequirements.isTitled().test(t.game(), prince)).isTrue();
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
    }

    @Test
    void islandOfYiarosUsesPreStrikeResolutionWithTitleVotesAndStrikeStrengthBonus() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 6); // Prince (2 votes)
        prince.set(Attributes.VOTES, 1); // +1 bonus vote = 3 votes total
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE, 6);
        CardView yiaros = t.spawnHandCard(t.alice(), "101013");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), yiaros);

        t.enterMinionPhase(t.alice());
        CombatView combat = t.bleedAndBlock(t.alice(), prince, t.bob(), bobVamp);
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            t.passCombatStep();
        }
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);

        // Pre-strike-resolution window: lock Island of Yiaros for +3 STRIKE_STRENGTH_BONUS!
        t.passCombatImpulseTo(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("101013:vote_strength")
                .isUsable(t.game(), yiaros, prince)).isTrue();
        t.playAction(t.alice(), "101013:vote_strength", prince, yiaros);
        assertThat(yiaros.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().views()
                .filter(v -> v.optionalInteger(Attributes.STRIKE_STRENGTH_BONUS, 0) == 3)
                .count()).isEqualTo(1);

        t.resolveHandStrikeCombat();
        assertThat(bobVamp.blood()).isEqualTo(2); // 6 - (1 base + 3 Island of Yiaros) = 2
    }

    @Test
    void jakeWashingtonEntersAsMortalAllyAndBurnsInUnlockForUpToFourBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView emptyVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE, 0);
        CardView fullVamp = t.spawnVampire(t.alice(), VAMP_CAP4_DOM, 2);
        CardView jake = t.spawnHandCard(t.alice(), "101019");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), jake);
        assertThat(jake.region()).isEqualTo(Region.READY);
        assertThat(jake.optionalString(Card.TYPE)).contains("Ally");
        assertThat(jake.optionalString(Card.SUBTYPE)).contains("Mortal");
        assertThat(jake.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(jake.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(1);
        assertThat(jake.optionalInteger(Attributes.STRENGTH, -1)).isZero();
        assertThat(jake.optionalInteger(Attributes.BLEED_AMOUNT, -1)).isZero();

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "101019:burn_for_blood", t.alice(), jake,
                Arg.of(Attributes.TARGET_MINION, emptyVamp),
                Arg.of(Attributes.AMOUNT, "4"));
        assertThat(jake.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(emptyVamp.blood()).isEqualTo(4);
        assertThat(fullVamp.blood()).isEqualTo(2);
    }

    @Test
    void josephPanderFailsDirectedActionGrantsOncePerTurnRushAndBurnsViaSabbat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pander = t.spawnVampire(t.alice(), VAMP_PANDER_6, 5);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP4, 4);
        CardView joseph = t.spawnHandCard(t.alice(), "101024");
        CardView bumsRush = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), joseph);

        // Choose Pander in Master phase -> may enter combat once this turn
        t.playAction(t.alice(), "101024:choose_pander", t.alice(), joseph,
                Arg.of(Attributes.TARGET_MINION, pander));
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101024:enter_combat", pander, joseph,
                Arg.of(Attributes.TARGET_MINION, bobSabbat));
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.ENTER_COMBAT);
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();
        // Once-per-turn rush tracker fired via onActionDeclared(.matchSubject(false)): cannot rush again this turn
        pander.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("101024:enter_combat")
                .isUsable(t.game(), joseph, pander)).isFalse();

        // Bob directs Bum's Rush at Alice's Pander -> Alice locks Joseph & burns 1 pool to fail it
        bobSabbat.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        int alicePoolBefore = t.alice().pool();
        t.playCardAction(t.bob(), bumsRush, 0, bobSabbat, Arg.of(Attributes.TARGET_MINION, pander));
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "101024:fail_action", t.alice(), joseph);
        assertThat(joseph.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(t.game().view().currentAction()).isEmpty();

        // Sabbat vampire burns Joseph Pander as directed action
        bobSabbat.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "101024:burn", bobSabbat, joseph);
        t.resolveCurrentActionUnblocked();
        assertThat(joseph.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void kaymakliNightmaresReturnsCryptOnlyAlwaysShufflesAndEnforcesOncePerGame() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView uncVamp = t.spawnUncontrolled(t.alice(), VAMP_VENTRUE, 3);
        CardView cryptSpare = t.spawnCryptCard(t.alice(), VAMP_CAP4_DOM);
        // Non-crypt card in uncontrolled ([LSJ 20041201]: untouched)
        Entity nonCryptEntity = EntityUtils.card(CARD_ASCENDANCE, Region.UNCONTROLLED, t.alice().id(), t.alice().id());
        nonCryptEntity.set(Attributes.INDEX, "1");
        t.game().registerEntity(nonCryptEntity);
        t.game().reconcile();
        CardView nonCryptUnc = t.game().getView(nonCryptEntity.id(), CardView.class);

        CardView km1 = t.spawnHandCard(t.alice(), "101036");
        CardView km2 = t.spawnHandCard(t.alice(), "101036");

        t.enterMasterPhase(t.alice(), 2);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), km1);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 3);
        assertThat(uncVamp.blood()).isZero();
        assertThat(nonCryptUnc.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(List.of(uncVamp.region(), cryptSpare.region()))
                .containsExactlyInAnyOrder(Region.UNCONTROLLED, Region.CRYPT);
        assertThat(t.game().gameActionDefinitions().byId("101036")
                .isUsable(t.game(), km2, t.alice())).isFalse();
    }

    @Test
    void khobarTowersRemovesMinionCleanlyForRecruitedOrCapacityPool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministry = t.spawnVampire(t.alice(), VAMP_MINISTRY_6, 5); // cap 6
        CardView ally = t.spawnAlly(t.alice(), CARD_CARLTON, 3);
        ally.set(Attributes.RECRUITED_POOL_COST, 4);
        CardView khobar = t.spawnHandCard(t.alice(), "101048");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), khobar);

        t.enterUnlockPhase(t.alice());
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "101048:remove_for_pool", t.alice(), khobar,
                Arg.of(Attributes.TARGET_MINION, ally));
        assertThat(khobar.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ally.region()).isEqualTo(Region.REMOVED);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 4);

        khobar.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101048:remove_for_pool", t.alice(), khobar,
                Arg.of(Attributes.TARGET_MINION, ministry));
        assertThat(ministry.region()).isEqualTo(Region.REMOVED);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 10);
    }

    @Test
    void kindredSocietyGamesSkipsNormalUnlockAndPromptsBurnBloodOrMoveToYounger() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_TOREADOR_6, 5);
        // Attached to controller's own vampire (NOTE: 101054:unlock_trigger lacks matchSubject(false) for opponent hosts)
        CardView oldVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE, 4); // cap 6
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_CAP4_DOM, 3); // cap 4 (stays locked during Alice's unlock)
        CardView ksg = t.spawnHandCard(t.alice(), "101054");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), ksg, Arg.of(Attributes.TARGET_MINION, oldVamp));
        assertThat(oldVamp.booleanValue(Attributes.SKIP_NORMAL_UNLOCK, false).value()).isTrue();

        oldVamp.set(Attributes.LOCKED, true);
        bobYoung.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(oldVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "101054:unlock_choice", t.alice(), ksg,
                Arg.of(Attributes.OPTION, "BURN_BLOOD"),
                Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(oldVamp.blood()).isEqualTo(3);
        assertThat(oldVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        oldVamp.set(Attributes.LOCKED, true);
        bobYoung.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "101054:unlock_choice", t.alice(), ksg,
                Arg.of(Attributes.OPTION, "MOVE"),
                Arg.of(Attributes.TARGET_CARD, bobYoung));
        // Now attached to opponent's vampire (bobYoung): Bob's unlock phase requires mandatory 101054:unlock_choice
        bobYoung.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.bob());
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.bob(), "101054:unlock_choice", t.bob(), ksg,
                Arg.of(Attributes.OPTION, "BURN_BLOOD"),
                Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(bobYoung.blood()).isEqualTo(2);
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void kingsRisingGrantsPoolBlocksTransfersAndBurnsWhenHoldingEdgeInUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView unc = t.spawnUncontrolled(t.alice(), VAMP_VENTRUE, 1);
        CardView kr = t.spawnHandCard(t.alice(), "101059");

        t.alice().set(Attributes.POOL, 5);
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), kr);
        assertThat(t.alice().pool()).isEqualTo(8);
        assertThat(kr.region()).isEqualTo(Region.IN_PLAY);

        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.INFLUENCE_TO)
                .isUsable(t.game(), null, unc)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.INFLUENCE_FROM)
                .isUsable(t.game(), null, unc)).isFalse();

        t.advanceToNextUnlock(t.alice());
        assertThat(kr.region()).isEqualTo(Region.IN_PLAY);

        t.game().view().setEdgeHolder(t.alice().id());
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "101059:unlock_edge_burn", t.alice(), kr);
        assertThat(kr.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void krcgNewsRadioAndLondonEveningStarRequireControllerImpulseForIntercept() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceBleeder = t.spawnVampire(t.alice(), VAMP_VENTRUE, 5);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        CardView krcg = t.attachInPlayCard(t.carol(), t.carol(), "101067");
        CardView les = t.attachInPlayCard(t.carol(), t.carol(), "101120");

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), aliceBleeder);
        bleed.set(Attributes.STEALTH, 2);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);

        // Impulse starts on Bob -> Carol cannot use KRCG or London Evening Star ([ANK 20200607])!
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.KRCG_INTERCEPT_OTHER)
                .isUsable(t.game(), krcg, t.carol())).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("101120:intercept")
                .isUsable(t.game(), les, t.carol())).isFalse();

        // Bob (blocking player) can naturally pass BLOCK_ATTEMPT impulse even though stealth > intercept,
        // because 3rd-party Carol has out-of-turn intercept USE abilities (KRCG / London Evening Star)
        assertThat(bleed.canPlayerPassImpulse(t.bob().id())).isTrue();
        t.passActionImpulse(t.bob());
        t.passActionImpulse(t.alice());
        assertThat(bleed.impulsePlayerId()).contains(t.carol().id());

        int carolPoolBefore = t.carol().pool();
        t.playAction(t.carol(), StandardGameActions.KRCG_INTERCEPT_OTHER, t.carol(), krcg);
        assertThat(krcg.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 1);
        assertThat(bleed.intercept()).isEqualTo(1);

        t.passActionImpulseTo(t.carol());
        t.playAction(t.carol(), "101120:intercept", t.carol(), les);
        assertThat(les.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.intercept()).isEqualTo(2);
    }

    // =========================================================================
    // 3. L Stubs & Key Remediations
    // =========================================================================

    @Test
    void lastStandEndsTurnAfterOustAndOverridesNextPlayerToOustedPredator() {
        CardTestHarness t = CardTestHarness.threePlayer(); // Alice -> Bob -> Carol -> Alice
        CardView lastStand = t.spawnHandCard(t.alice(), "101074");
        CardView bobBleeder = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        t.carol().set(Attributes.POOL, 1);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), lastStand);

        // Bob's turn: Bob ousts Carol (Bob is Carol's predator)
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobBleeder);
        t.resolveCurrentActionUnblocked();

        // [LSJ 20090731]: After action concludes, Last Stand burns, turn ends, Bob takes next turn!
        assertThat(t.carol().isOusted()).isTrue();
        assertThat(lastStand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.bob().id());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);
    }

    @Test
    void lazareneInquisitorAndLegendaryVampireGlobalBurnAndInfluenceTracking() {
        // 1. Lazarene Inquisitor (101076)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView harbinger = t1.spawnVampire(t1.alice(), VAMP_HARBINGER_7, 5);
        CardView bobSabbat = t1.spawnVampire(t1.bob(), VAMP_SABBAT_CAP4, 4);
        CardView bobCam = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView inquisitor = t1.spawnHandCard(t1.alice(), "101076");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), inquisitor, Arg.of(Attributes.TARGET_MINION, harbinger));
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101076:inquire", harbinger, inquisitor,
                Arg.of(Attributes.TARGET_MINION, bobCam),
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t1.currentAction().stealth()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();
        assertThat(bobCam.blood()).isEqualTo(3);

        // Global reachable 101076:burn by non-host Sabbat vampire only (Camarilla bobCam cannot use it)
        t1.enterMinionPhase(t1.bob());
        assertThat(bobCam.usableGameActions()).extracting(a -> a.id()).doesNotContain("101076:burn");
        assertThat(bobSabbat.usableGameActions()).extracting(a -> a.id()).contains("101076:burn");
        t1.playAction(t1.bob(), "101076:burn", bobSabbat, inquisitor);
        t1.resolveCurrentActionUnblocked();
        assertThat(inquisitor.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Legendary Vampire (101091): INFLUENCE_OUT tracking + global reachable 101091:burn political
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView uncBig = t2.spawnUncontrolled(t2.alice(), VAMP_HARBINGER_7, 7);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView legend = t2.spawnHandCard(t2.alice(), "101091");

        t2.game().view().set(Attributes.ROUND, 1);
        t2.enterPhase(t2.alice(), Phase.INFLUENCE);
        t2.playAction(t2.alice(), StandardGameActions.INFLUENCE_OUT, uncBig, null);
        assertThat(uncBig.region()).isEqualTo(Region.READY);
        assertThat(uncBig.optionalInteger(Attributes.INFLUENCE_READY_TURN)).contains(1);

        t2.game().view().set(Attributes.ROUND, 3);
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), legend, Arg.of(Attributes.TARGET_MINION, uncBig));
        assertThat(uncBig.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(2);
        assertThat(uncBig.integerValue(Attributes.VOTES, 0).value()).isEqualTo(2);

        t2.enterMinionPhase(t2.bob());
        assertThat(bobVamp.usableGameActions()).extracting(a -> a.id()).contains("101091:burn");
        t2.playAction(t2.bob(), "101091:burn", bobVamp, legend);
        assertThat(t2.currentAction().actionKind()).isEqualTo(ActionKind.POLITICAL);
        assertThat(t2.currentAction().stealth()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void leadershipVacuumDecouplesFixedXFromCountersAndBurnsWhenTitledOrCap8Ready() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 6);
        CardView lv = t.spawnHandCard(t.alice(), "101078");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        // Send Bob's ready Prince to torpor -> auto-populates LEADERSHIP_VACUUM_TARGET and LEADERSHIP_VACUUM_VOTES
        t.game().queue().push(Events.changeMinionRegion(
                bobPrince.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(t.game().view().optionalId(Attributes.LEADERSHIP_VACUUM_TARGET)).contains(bobPrince.id());
        assertThat(t.game().view().optionalInteger(Attributes.LEADERSHIP_VACUUM_VOTES)).contains(2);
        t.game().view().setPriorityPlayer(t.alice().id());
        t.game().reconcile();

        t.playMaster(t.alice(), lv);
        assertThat(lv.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(lv.optionalInteger(Attributes.LEADERSHIP_VACUUM_FIXED_X, 0)).isEqualTo(2);

        // [ANK 20221024]: Counter removal does NOT change fixed X=2 mandatory unlock pool drain!
        lv.set(Attributes.COUNTERS, 0);
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.bob());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.bob(), "101078:unlock_drain", t.bob(), lv);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(lv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // Controlling a ready cap 8+ or titled vampire requires mandatory burn on unlock
        t.spawnVampire(t.bob(), VAMP_MALKAVIAN_8, 5);
        t.advanceToNextUnlock(t.bob());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.bob(), "101078:burn_self", t.bob(), lv);
        assertThat(lv.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void leftForDeadSavesAllyFromCombatBurnSkipsNormalUnlockAndBurnsOnCombatOrNextUnlock() {
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView bobAlly = t1.spawnAlly(t1.bob(), CARD_CARLTON, 1);
        CardView lfd1 = t1.spawnHandCard(t1.bob(), "101084");
        t1.bob().set(Attributes.MASTER_ACTIONS, 1);

        t1.enterMinionPhase(t1.alice());
        t1.bleedAndBlock(t1.alice(), aliceVamp, t1.bob(), bobAlly);
        bobAlly.set(Attributes.LIFE, 0);
        t1.game().view().set(Attributes.LEFT_FOR_DEAD_COMBAT_BURN_PENDING, bobAlly.id());
        t1.passCombatImpulseTo(t1.bob());
        t1.game().reconcile();

        t1.playMaster(t1.bob(), lfd1);
        assertThat(bobAlly.region()).isEqualTo(Region.READY);
        assertThat(bobAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(bobAlly.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobAlly.booleanValue(Attributes.SKIP_NORMAL_UNLOCK, false).value()).isTrue();
        assertThat(t1.game().view().currentCombat().orElseThrow().step()).isEqualTo(CombatStep.END_OF_ROUND);

        t1.resolveHandStrikeCombat();
        t1.advanceToNextUnlock(t1.bob());
        assertThat(bobAlly.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t1.game().view().canEndCurrentPhase()).isFalse();
        t1.playAction(t1.bob(), "101084:burn_next_unlock", t1.bob(), lfd1);
        assertThat(lfd1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.game().view().canEndCurrentPhase()).isTrue();

        // Entering combat while Left for Dead is attached burns the ally
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aVamp = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        CardView bAlly = t2.spawnAlly(t2.bob(), CARD_CARLTON, 2);
        t2.attachInPlayCard(t2.bob(), bAlly, "101084");
        t2.enterMinionPhase(t2.alice());
        t2.bleedAndBlock(t2.alice(), aVamp, t2.bob(), bAlly);
        assertThat(bAlly.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void legacyOfCaineForbidsNormalHuntProvidesOncePerTurnHuntStealingHuntAmount() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobBig = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 3); // cap 8
        CardView bobOther = t.spawnVampire(t.bob(), VAMP_VENTRUE, 4);
        CardView legacy = t.spawnHandCard(t.alice(), "101086");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), legacy, Arg.of(Attributes.TARGET_MINION, bobBig));

        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.HUNT)
                .isUsable(t.game(), null, bobBig)).isFalse();

        // Non-self target, .hunt(), steals action.huntAmount() (1 base + 2 bonus = 3)
        t.playAction(t.bob(), "101086:steal_blood", bobBig, legacy,
                Arg.of(Attributes.TARGET_MINION, bobOther));
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.HUNT);
        t.currentAction().set(Attributes.HUNT_AMOUNT, 2);
        t.resolveCurrentActionUnblocked();
        assertThat(bobBig.blood()).isEqualTo(6);
        assertThat(bobOther.blood()).isEqualTo(1);

        bobBig.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("101086:steal_blood")
                .isUsable(t.game(), legacy, bobBig)).isFalse();
    }

    @Test
    void lesserBoonAndLifeBoonSaveActionsAndInterceptVictoryPoints() {
        // 1. Lesser Boon (101095)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView lesser = t1.spawnHandCard(t1.bob(), "101095");
        t1.bob().set(Attributes.MASTER_ACTIONS, 1);

        t1.enterMinionPhase(t1.alice());
        int bobPoolBefore = t1.bob().pool();
        t1.declareBleed(t1.alice(), aliceVamp);
        t1.passActionImpulse(t1.alice());
        t1.declareBlock(t1.bob(), bobVamp);
        t1.playMaster(t1.bob(), lesser);
        assertThat(lesser.attachedToId()).contains(aliceVamp.id());
        t1.passAllActionImpulse();
        assertThat(t1.bob().pool()).isEqualTo(bobPoolBefore - 1);

        aliceVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, false);
        t1.enterMinionPhase(t1.bob());
        ActionView bobBleed = t1.declareBleed(t1.bob(), bobVamp);
        assertThat(ActionModifier.isBlockingForbidden(t1.game(), bobBleed, bobVamp, aliceVamp)).isTrue();

        // 2. Life Boon (101103): saves 0-pool debtor, steals 1 pool on unlock, intercepts VP on oust!
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView lifeBoon = t2.spawnHandCard(t2.alice(), "101103");
        CardView bobBleeder = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        t2.enterMinionPhase(t2.bob());
        t2.alice().set(Attributes.MASTER_ACTIONS, 1);
        t2.game().view().setPriorityPlayer(t2.alice().id());
        t2.bob().set(Attributes.POOL, 0);
        t2.playMaster(t2.alice(), lifeBoon,
                Arg.of(Attributes.TARGET_PLAYER, t2.bob()),
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t2.bob().pool()).isEqualTo(2);

        t2.enterUnlockPhase(t2.bob());
        int alicePoolBefore = t2.alice().pool();
        t2.playAction(t2.alice(), "101103:steal_pool", t2.alice(), lifeBoon);
        assertThat(t2.bob().pool()).isEqualTo(1);
        assertThat(t2.alice().pool()).isEqualTo(alicePoolBefore + 1);

        t2.carol().set(Attributes.POOL, 1);
        t2.enterMinionPhase(t2.bob());
        t2.declareBleed(t2.bob(), bobBleeder);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.carol().isOusted()).isTrue();
        assertThat(t2.alice().victoryPoints()).isEqualTo(1);
        assertThat(t2.bob().victoryPoints()).isZero();
        assertThat(lifeBoon.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void lilithsBlessingTheLineCancelUnlockLonerTheLouvreParisAndLupineAssault() {
        // 1. Lilith's Blessing (101108)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView emptyVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 0);
        for (int i = 0; i < 7; i++) {
            t1.spawnHandCard(t1.alice(), CARD_ASCENDANCE);
        }
        CardView obfLib = t1.spawnLibraryCard(t1.alice(), CARD_OBFUSCATE);
        CardView lilith = t1.spawnHandCard(t1.alice(), "101108");
        t1.enterMasterPhase(t1.alice(), 2);
        t1.playMaster(t1.alice(), lilith);
        t1.playAction(t1.alice(), "101108:bless", t1.alice(), lilith,
                Arg.of(Attributes.TARGET_MINION, emptyVamp),
                Arg.of(Attributes.TARGET_CARD, obfLib));
        assertThat(emptyVamp.blood()).isEqualTo(3);
        assertThat(emptyVamp.booleanValue(Attributes.BAHARI, false).value()).isTrue();
        assertThat(obfLib.attachedToId()).contains(emptyVamp.id());

        // 2. The Line (101110) [ANK 20181007] + cancel unlock [ANK 20230620]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vamp2 = t2.spawnVampire(t2.alice(), VAMP_CAP4_DOM, 2);
        CardView line = t2.attachInPlayCard(t2.alice(), t2.alice(), "101110");
        CardView governLine = t2.spawnHandCard(t2.alice(), CARD_GOVERN); // 1 blood [dom] action (0 args on index 0)

        t2.enterMinionPhase(t2.alice());
        t2.chooseAction(t2.alice(), governLine.card().gameActionIds().getFirst(), vamp2, governLine);
        passCancelPriority(t2, t2.bob());
        // Action cards pay cost after blocks are declined (entering PAY_COST on resolution)
        t2.passActionImpulseTo(t2.bob());
        t2.declineBlocks(t2.bob());
        t2.passActionImpulse(t2.alice());
        t2.passActionImpulse(t2.bob());
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        t2.chooseAction(t2.alice(), StandardGameActions.THE_LINE_PAY_BLOOD, t2.alice(), line);
        t2.game().handleAllEvents();
        assertThat(line.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(vamp2.blood()).isEqualTo(2); // Saved 1 blood!

        // [ANK 20230620]: If an action card with THE_LINE_LOCKED_ID is canceled as played, The Line unlocks!
        CardView governLine2 = t2.spawnHandCard(t2.alice(), CARD_GOVERN);
        CardView di = t2.spawnHandCard(t2.bob(), CARD_DIRECT_INTERVENTION);
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);
        vamp2.set(Attributes.LOCKED, false);
        t2.chooseAction(t2.alice(), governLine2.card().gameActionIds().getFirst(), vamp2, governLine2);
        t2.game().view().currentGameAction().orElseThrow().set(Attributes.THE_LINE_LOCKED_ID, line.id());
        t2.chooseAction(t2.bob(), CARD_DIRECT_INTERVENTION, t2.bob(), di);
        t2.passCancelWindow();
        assertThat(line.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Loner (101121) [LSJ 20060616-1]: burned minion does NOT disqualify Loner
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView loneVamp = t3.spawnVampire(t3.alice(), VAMP_VENTRUE, 3);
        CardView doomedVamp = t3.spawnVampire(t3.alice(), VAMP_CAP4_DOM, 2);
        t3.attachInPlayCard(t3.alice(), loneVamp, "101121");
        loneVamp.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, true);
        loneVamp.set(Attributes.SUCCEEDED_ACTION_THIS_TURN, true);
        doomedVamp.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, true);
        StandardGameActions.burnPermanentToAshHeap(t3.game(), doomedVamp);
        t3.enterPhase(t3.alice(), Phase.INFLUENCE);
        assertThat(loneVamp.blood()).isEqualTo(4);

        // 4. The Louvre, Paris (101127) [LSJ 20010702]: mid-block lock fails block
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView princeParis = t4.spawnVampire(t4.alice(), VAMP_PRINCE_PARIS, 6);
        CardView bobBlocker = t4.spawnVampire(t4.bob(), VAMP_VENTRUE, 5);
        CardView louvre = t4.attachInPlayCard(t4.alice(), t4.alice(), "101127");
        t4.enterMinionPhase(t4.alice());
        ActionView bleed4 = t4.declareBleed(t4.alice(), princeParis);
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), bobBlocker);
        t4.playAction(t4.alice(), "101127:lock", t4.alice(), louvre,
                Arg.of(Attributes.TARGET_MINION, bobBlocker));
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed4.blockingMinion()).isEmpty();

        // 5. Lupine Assault (101133): once per game, discards 5 & draws back up to hand size
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView lupine1 = t5.spawnHandCard(t5.alice(), "101133");
        CardView lupine2 = t5.spawnHandCard(t5.alice(), "101133");
        List<CardView> aHand = List.of(
                t5.spawnHandCard(t5.alice(), CARD_ASCENDANCE),
                t5.spawnHandCard(t5.alice(), CARD_ASCENDANCE),
                t5.spawnHandCard(t5.alice(), CARD_ASCENDANCE),
                t5.spawnHandCard(t5.alice(), CARD_ASCENDANCE),
                t5.spawnHandCard(t5.alice(), CARD_ASCENDANCE));
        for (int i = 0; i < 6; i++) {
            t5.spawnLibraryCard(t5.alice(), CARD_BUMS_RUSH);
        }
        t5.enterMasterPhase(t5.alice(), 2);
        t5.playMaster(t5.alice(), lupine1);
        assertThat(t5.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101133:discard");
        String fiveIds = aHand.stream().map(c -> c.id().toString()).reduce((a, b) -> a + "," + b).orElseThrow();
        t5.provideArg(t5.alice(), Attributes.TARGET_CARD, fiveIds);
        t5.passCancelWindow();
        assertThat(aHand).allSatisfy(c -> assertThat(c.region()).isEqualTo(Region.ASH_HEAP));
        assertThat(t5.alice().hand().size()).isGreaterThanOrEqualTo(6);
        assertThat(t5.game().gameActionDefinitions().byId("101133")
                .isUsable(t5.game(), lupine2, t5.alice())).isFalse();
    }

    // =========================================================================
    // 4. M Stubs & Key Remediations
    // =========================================================================

    @Test
    void maabaraMadnessNetworkMadnessOfTheBardAndMaleficia() {
        // 1. Maabara (101136)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_HARBINGER_7, 5);
        for (int i = 0; i < 7; i++) {
            t1.spawnHandCard(t1.alice(), CARD_ASCENDANCE);
        }
        CardView maabara = t1.spawnHandCard(t1.alice(), "101136");
        CardView ash1 = t1.spawnAshHeapCard(t1.alice(), CARD_GOVERN);
        CardView ash2 = t1.spawnAshHeapCard(t1.alice(), CARD_BUMS_RUSH);
        t1.spawnLibraryCard(t1.alice(), CARD_ASCENDANCE);

        t1.enterMasterPhase(t1.alice(), 2);
        t1.playMaster(t1.alice(), maabara);
        t1.playAction(t1.alice(), "101136:store", t1.alice(), maabara, Arg.of(Attributes.TARGET_CARD, ash1));
        assertThat(ash1.region()).isEqualTo(Region.REMOVED);
        t1.playAction(t1.alice(), "101136:to_library", t1.alice(), maabara, Arg.of(Attributes.TARGET_CARD, ash1));
        assertThat(ash1.region()).isEqualTo(Region.LIBRARY);
        assertThat(t1.alice().library().getFirst().id()).isEqualTo(ash1.id());

        maabara.set(Attributes.LOCKED, false);
        t1.playAction(t1.alice(), "101136:store", t1.alice(), maabara, Arg.of(Attributes.TARGET_CARD, ash2));
        StandardGameActions.burnPermanentToAshHeap(t1.game(), maabara);
        t1.game().handleAllEvents();
        assertThat(ash2.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Madness Network (101139)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceMalk = t2.spawnVampire(t2.alice(), VAMP_MALKAVIAN_8, 0);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView network = t2.spawnHandCard(t2.alice(), "101139");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), network);
        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.alice(), "101139:act", t2.alice(), network, Arg.of(Attributes.TARGET_MINION, aliceMalk));
        assertThat(t2.game().view().optionalId(Attributes.MADNESS_NETWORK_ACTING_OUT_OF_TURN))
                .contains(aliceMalk.id());
        assertThatThrownBy(() -> t2.declareBleed(t2.alice(), aliceMalk))
                .isInstanceOf(RuntimeException.class);
        t2.playAction(t2.bob(), "101139:burn", bobVamp, network);
        t2.resolveCurrentActionUnblocked();
        assertThat(network.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Madness of the Bard (101140)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        t3.spawnVampire(t3.alice(), VAMP_MALKAVIAN_8, 5);
        CardView bard = t3.spawnHandCard(t3.alice(), "101140");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), bard);
        int bobPoolBefore = t3.bob().pool();
        t3.playAction(t3.bob(), "101140:rhyme_penalty", t3.bob(), bard);
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // 4. Maleficia (101149): infernal-only, NOT Discipline card, burns when non-infernal
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView infernal = t4.spawnVampire(t4.alice(), VAMP_INFERNAL_BAALI, 5);
        CardView normal = t4.spawnVampire(t4.alice(), VAMP_VENTRUE, 5);
        CardView maleficia = t4.spawnHandCard(t4.alice(), "101149");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.chooseAction(t4.alice(), "101149", t4.alice(), maleficia);
        assertThatThrownBy(() -> t4.provideArg(t4.alice(), Attributes.TARGET_MINION, normal))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t4.provideArg(t4.alice(), Attributes.TARGET_MINION, infernal);
        t4.passCancelWindow();
        assertThat(maleficia.attachedToId()).contains(infernal.id());
        infernal.set(Card.INFERNAL, false);
        GameEventHandler.enqueueCheckGameState(t4.game());
        t4.game().handleAllEvents();
        assertThat(maleficia.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void majorBoonAndMinorBoonWorkEndToEnd() {
        // 1. Major Boon (101145)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView aBleeder = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView bBleeder = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView major = t1.spawnHandCard(t1.carol(), "101145");
        t1.carol().set(Attributes.MASTER_ACTIONS, 1);

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), aBleeder);
        t1.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t1.passActionImpulseTo(t1.carol());
        int carolPool1 = t1.carol().pool();
        int bobPool1 = t1.bob().pool();
        t1.playMaster(t1.carol(), major);
        t1.passAllActionImpulse();
        assertThat(t1.carol().pool()).isEqualTo(carolPool1 - 1);
        assertThat(t1.bob().pool()).isEqualTo(bobPool1);
        assertThat(major.region()).isEqualTo(Region.IN_PLAY);

        t1.enterMinionPhase(t1.bob());
        t1.declareBleed(t1.bob(), bBleeder);
        t1.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t1.passActionImpulseTo(t1.carol());
        int carolPool2 = t1.carol().pool();
        int bobPool2 = t1.bob().pool();
        t1.playAction(t1.carol(), "101145:redirect_bleed", t1.carol(), major);
        t1.passAllActionImpulse();
        assertThat(major.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.carol().pool()).isEqualTo(carolPool2);
        assertThat(t1.bob().pool()).isEqualTo(bobPool2 - 1);

        // 2. Minor Boon (101219)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 4);
        CardView aliceTorpor = t2.spawnTorporVampire(t2.alice(), VAMP_CAP4_DOM, 0);
        CardView minor = t2.spawnHandCard(t2.alice(), "101219");
        t2.enterMinionPhase(t2.bob());
        t2.alice().set(Attributes.MASTER_ACTIONS, 1);
        t2.game().view().setPriorityPlayer(t2.alice().id());

        bobVamp.moveTo(Region.TORPOR);
        t2.game().view().set(Attributes.MINOR_BOON_TORPOR_PENDING, bobVamp.id());
        t2.game().reconcile();
        t2.playMaster(t2.alice(), minor);
        assertThat(bobVamp.region()).isEqualTo(Region.READY);
        assertThat(minor.attachedToId()).contains(bobVamp.id());

        t2.enterMinionPhase(t2.bob());
        assertThatThrownBy(() -> t2.declareBleed(t2.bob(), bobVamp))
                .isInstanceOf(RuntimeException.class);
        t2.playAction(t2.bob(), StandardGameActions.RESCUE, bobVamp, null,
                Arg.of(Attributes.TARGET_MINION, aliceTorpor));
        t2.resolveCurrentActionUnblocked();
        assertThat(aliceTorpor.region()).isEqualTo(Region.READY);
        assertThat(minor.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void malkavianDementiaAlternatePersonalityAndParanoia() {
        // 1. Malkavian Dementia (101150) [ANK 20200629-2]
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView bobMalk = t1.spawnVampire(t1.bob(), VAMP_MALKAVIAN_8, 5);
        CardView dementia = t1.spawnHandCard(t1.alice(), "101150");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), dementia, Arg.of(Attributes.TARGET_MINION, bobMalk));
        assertThat(dementia.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobMalk.controllerId()).isEqualTo(t1.alice().id());
        // Advance turns Alice -> Bob -> Alice so GameView.nextTurn() reaches Alice's next unlock phase
        t1.game().view().nextTurn();
        t1.game().handleAllEvents();
        t1.game().view().nextTurn();
        t1.game().handleAllEvents();
        assertThat(bobMalk.controllerId()).isEqualTo(t1.bob().id());

        // 2. Malkavian Derangement: Alternate Personality (101151)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bobMalk2 = t2.spawnVampire(t2.bob(), VAMP_MALKAVIAN_8, 5);
        CardView alt = t2.spawnHandCard(t2.alice(), "101151");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), alt, Arg.of(Attributes.TARGET_MINION, bobMalk2));
        alt.set(MasterShard4StubHelpersM.ALTERNATE_PERSONALITY_COIN_OVERRIDE, "TAILS");

        t2.enterMinionPhase(t2.bob());
        int bobPoolBefore = t2.bob().pool();
        t2.playAction(t2.bob(), StandardGameActions.BLEED, bobMalk2, null);
        assertThat(t2.game().view().currentAction()).isEmpty();
        assertThat(t2.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(bobMalk2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 3. Malkavian Derangement: Paranoia (101152): ongoing ActionModifier + global 101152:burn
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView malkAnti = t3.spawnVampire(t3.bob(), VAMP_MALKAVIAN_ANTI_5, 5);
        CardView helperVamp = t3.spawnVampire(t3.bob(), VAMP_VENTRUE, 5);
        CardView paranoia = t3.spawnHandCard(t3.alice(), "101152");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), paranoia, Arg.of(Attributes.TARGET_MINION, malkAnti));

        t3.enterMinionPhase(t3.bob());
        assertThat(t3.game().gameActionDefinitions().byId(StandardGameActions.BLEED)
                .isUsable(t3.game(), null, malkAnti)).isFalse();
        assertThat(helperVamp.usableGameActions()).extracting(a -> a.id()).contains("101152:burn");
        t3.playAction(t3.bob(), "101152:burn", helperVamp, paranoia);
        t3.resolveCurrentActionUnblocked();
        assertThat(paranoia.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t3.game().gameActionDefinitions().byId(StandardGameActions.BLEED)
                .isUsable(t3.game(), null, malkAnti)).isTrue();
    }

    @Test
    void malkavianGamePrankAndTimeAuctionSubgames() {
        // 1. Malkavian Game (101153): RPS tie + win
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_MALKAVIAN_ANTI_5, 5);
        CardView mGame = t1.spawnHandCard(t1.alice(), "101153");
        t1.enterMasterPhase(t1.alice(), 1);
        int aPool1 = t1.alice().pool();
        int bPool1 = t1.bob().pool();
        t1.playMaster(t1.alice(), mGame, Arg.of(Attributes.TARGET_PLAYER, t1.bob()));
        t1.provideArg(t1.alice(), Attributes.OPTION, "ROCK");
        t1.passCancelWindow();
        t1.provideArg(t1.bob(), Attributes.OPTION, "ROCK");
        t1.passCancelWindow();
        t1.provideArg(t1.alice(), Attributes.OPTION, "PAPER");
        t1.passCancelWindow();
        t1.provideArg(t1.bob(), Attributes.OPTION, "ROCK");
        t1.passCancelWindow();
        assertThat(t1.alice().pool()).isEqualTo(aPool1 + 3);
        assertThat(t1.bob().pool()).isEqualTo(bPool1 - 3);

        // 2. Malkavian Prank (101155): hold & guess (reads prompted player dynamically)
        CardTestHarness t2 = CardTestHarness.threePlayer();
        t2.spawnVampire(t2.alice(), VAMP_MALKAVIAN_8, 5);
        CardView prank = t2.spawnHandCard(t2.alice(), "101155");
        t2.enterMasterPhase(t2.alice(), 1);
        int aPool2 = t2.alice().pool();
        t2.playMaster(t2.alice(), prank);
        PlayerView firstOpp = t2.player(t2.game().view().currentGameAction().orElseThrow().controllerId());
        int firstBefore = firstOpp.pool();
        t2.provideArg(firstOpp, Attributes.AMOUNT, "3");
        t2.passCancelWindow();
        PlayerView secondOpp = t2.player(t2.game().view().currentGameAction().orElseThrow().controllerId());
        int secondBefore = secondOpp.pool();
        t2.provideArg(secondOpp, Attributes.AMOUNT, "4");
        t2.passCancelWindow();
        t2.provideArg(t2.alice(), Attributes.AMOUNT, "3"); // Hit firstOpp
        t2.passCancelWindow();
        t2.provideArg(t2.alice(), Attributes.AMOUNT, "1"); // Miss secondOpp
        t2.passCancelWindow();
        assertThat(t2.alice().pool()).isEqualTo(aPool2 + 3);
        assertThat(firstOpp.pool()).isEqualTo(firstBefore - 3);
        assertThat(secondOpp.pool()).isEqualTo(secondBefore + 4);

        // 3. Malkavian Time Auction (101158): bidding + control transfer + reattach
        CardTestHarness t3 = CardTestHarness.threePlayer();
        CardView aMalk = t3.spawnVampire(t3.alice(), VAMP_MALKAVIAN_8, 5);
        CardView bike = t3.attachInPlayCard(t3.alice(), aMalk, CARD_SPORT_BIKE);
        CardView bobMinion = t3.spawnVampire(t3.bob(), VAMP_VENTRUE, 5);
        CardView carolMinion = t3.spawnVampire(t3.carol(), VAMP_VENTRUE, 5);
        CardView auction = t3.spawnHandCard(t3.alice(), "101158");

        t3.enterMasterPhase(t3.alice(), 1);
        int aPool3 = t3.alice().pool();
        t3.playMaster(t3.alice(), auction, Arg.of(Attributes.TARGET_CARD, bike));
        PlayerView bidder1 = t3.player(t3.game().view().currentGameAction().orElseThrow().controllerId());
        int b1Before = bidder1.pool();
        t3.provideArg(bidder1, Attributes.AMOUNT, "2");
        t3.passCancelWindow();
        PlayerView bidder2 = t3.player(t3.game().view().currentGameAction().orElseThrow().controllerId());
        int b2Before = bidder2.pool();
        t3.provideArg(bidder2, Attributes.AMOUNT, "4");
        t3.passCancelWindow();
        t3.provideArg(bidder1, Attributes.AMOUNT, "0");
        t3.passCancelWindow();
        assertThat(t3.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(MasterShard4StubHelpersM.MALKAVIAN_AUCTION_REATTACH);
        CardView winnerMinion = bidder2.id().equals(t3.bob().id()) ? bobMinion : carolMinion;
        t3.provideArg(bidder2, Attributes.TARGET_MINION, winnerMinion);
        t3.passCancelWindow();
        assertThat(t3.alice().pool()).isEqualTo(aPool3 + 6);
        assertThat(bidder1.pool()).isEqualTo(b1Before - 2);
        assertThat(bidder2.pool()).isEqualTo(b2Before - 4);
        assertThat(bike.controllerId()).isEqualTo(bidder2.id());
        assertThat(bike.attachedToId()).contains(winnerMinion.id());
    }

    @Test
    void mapatanoUtandoMasqueradeEndangeredAndTheMausoleumVenice() {
        // 1. Mapatano Utando (101163)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_AKUNANSE_7, 5);
        CardView bobBleeder = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView mapatano = t1.spawnHandCard(t1.alice(), "101163");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), mapatano);

        t1.enterMinionPhase(t1.bob());
        int alicePoolBefore = t1.alice().pool();
        t1.declareBleed(t1.bob(), bobBleeder);
        t1.passActionImpulse(t1.bob());
        t1.playAction(t1.alice(), "101163:reduce_bleed", t1.alice(), mapatano);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore);

        mapatano.set(Attributes.LOCKED, false);
        t1.game().view().setEdgeHolder(t1.alice().id());
        t1.enterPhase(t1.alice(), Phase.INFLUENCE);
        t1.alice().set(Attributes.TRANSFERS, 1);
        t1.playAction(t1.alice(), "101163:transfers", t1.alice(), mapatano);
        assertThat(t1.alice().transfers()).isEqualTo(5);
        assertThat(t1.game().view().edgeHolderId()).isEmpty();

        // 2. Masquerade Endangered (101183)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView hunter = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 2);
        CardView masq = t2.spawnHandCard(t2.bob(), "101183");
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.HUNT, hunter, null);
        t2.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t2.passActionImpulseTo(t2.bob());
        t2.playMaster(t2.bob(), masq);
        t2.passAllActionImpulse();
        assertThat(hunter.blood()).isEqualTo(2);
        assertThat(masq.attachedToId()).contains(hunter.id());
        assertThat(hunter.booleanValue(Attributes.SKIP_NORMAL_UNLOCK, false).value()).isTrue();
        // During opponent host's next unlock phase: hunter stays locked, and Masquerade Endangered burns via mandatory unlock action
        t2.advanceToNextUnlock(t2.alice());
        assertThat(hunter.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t2.game().view().canEndCurrentPhase()).isFalse();
        t2.playAction(t2.alice(), "101183:burn_next_unlock", t2.alice(), masq);
        assertThat(masq.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().view().canEndCurrentPhase()).isTrue();

        // 3. The Mausoleum, Venice (101187)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView gio = t3.spawnVampire(t3.alice(), VAMP_GIOVANNI, 5);
        CardView mausoleum = t3.attachInPlayCard(t3.alice(), t3.alice(), "101187");
        CardView pol = t3.spawnHandCard(t3.alice(), CARD_KINDRED_SEGREGATION);
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), CARD_KINDRED_SEGREGATION, gio, pol);
        t3.resolveCurrentActionUnblocked();
        ReferendumView ref = t3.advanceReferendumTo(ReferendumState.POLLING);
        t3.playAction(t3.alice(), StandardGameActions.MAUSOLEUM_VENICE_VOTES, t3.alice(), mausoleum,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        assertThat(ref.castVotesFor()).isEqualTo(2);
        mausoleum.set(Attributes.LOCKED, false);
        t3.attachInPlayCard(t3.bob(), t3.bob(), CARD_VENTRUE_HQ);
        t3.playAction(t3.alice(), StandardGameActions.MAUSOLEUM_VENICE_VOTES, t3.alice(), mausoleum,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.AGAINST.name()));
        assertThat(ref.castVotesAgainst()).isEqualTo(1);
    }

    @Test
    void meditativeGroveCancelsFrenzyWithCostStillPaidAndMemoriesOfMortalityWorks() {
        // 1. Meditative Grove (102252) [ANK 20260216]: COST_STILL_PAID = true!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView salubri = t1.spawnVampire(t1.alice(), VAMP_SALUBRI, 5);
        CardView bobAni = t1.spawnVampire(t1.bob(), VAMP_AKUNANSE_7, 5);
        CardView grove = t1.attachInPlayCard(t1.alice(), t1.alice(), "102252");
        CardView terror = t1.spawnHandCard(t1.bob(), CARD_TERROR_FRENZY);
        t1.enterMinionPhase(t1.alice());
        t1.bleedAndBlock(t1.alice(), salubri, t1.bob(), bobAni);
        t1.passCombatImpulseTo(t1.bob());
        int bobBloodBefore = bobAni.blood();
        t1.chooseAction(t1.bob(), terror.card().gameActionIds().getFirst(), bobAni, terror);
        assertThat(t1.game().gameActionDefinitions().byId("102252:cancel_frenzy")
                .isUsable(t1.game(), grove, t1.alice())).isTrue();
        t1.chooseAction(t1.alice(), "102252:cancel_frenzy", t1.alice(), grove);
        t1.passCancelWindow();
        assertThat(grove.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(terror.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobAni.blood()).isEqualTo(bobBloodBefore - 1);

        // 2. Memories of Mortality (101198)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        CardView bobAlly = t2.spawnAlly(t2.bob(), CARD_CARLTON, 3);
        CardView mom = t2.spawnHandCard(t2.bob(), "101198");
        t2.enterMasterPhase(t2.bob(), 1);
        t2.playMaster(t2.bob(), mom, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        t2.enterMinionPhase(t2.bob());
        ActionView allyBleed = t2.declareBleed(t2.bob(), bobAlly);
        assertThat(ActionModifier.isBlockingForbidden(t2.game(), allyBleed, bobAlly, aliceVamp)).isTrue();
        assertThat(CombatModifier.isImmuneToSourceDamage(t2.game(), bobAlly, aliceVamp)).isTrue();
        t2.resolveCurrentActionUnblocked();
        t2.enterPhase(t2.alice(), Phase.INFLUENCE);
        t2.playAction(t2.alice(), "101198:burn_self", aliceVamp, mom);
        assertThat(mom.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(aliceVamp.blood()).isEqualTo(4);
    }

    @Test
    void millicentSmithMinionTapVilleinSurchargeAndMistrustOnMinionView() {
        // 1. Millicent Smith (101210): pre-reaction on-block burns Millicent & acting vampire; discard -> predator
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView bobBlocker = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView millicent = t1.spawnHandCard(t1.alice(), "101210");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), millicent);
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), aliceVamp);
        t1.passActionImpulse(t1.alice());
        t1.declareBlock(t1.bob(), bobBlocker);
        t1.passActionImpulse(t1.bob());
        t1.declareBlocked(t1.alice());
        // Millicent Smith burns both immediately inside declareBlocked before ACTION_BLOCKED opens (no combat)
        assertThat(millicent.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceVamp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.game().view().currentAction()).isEmpty();
        assertThat(t1.game().view().currentCombat()).isEmpty();

        CardView millicent2 = t1.attachInPlayCard(t1.alice(), t1.alice(), "101210");
        t1.enterDiscardPhase(t1.alice());
        assertThat(millicent2.controllerId()).isEqualTo(t1.carol().id());

        // 2. Minion Tap (101217) [LSJ 20020620]: target-attached Villein adds +1 pool surcharge via CardCostCalculator!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vamp2 = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        t2.attachInPlayCard(t2.alice(), vamp2, CARD_VILLEIN);
        CardView tap = t2.spawnHandCard(t2.alice(), "101217");
        t2.enterMasterPhase(t2.alice(), 1);
        int poolBefore = t2.alice().pool();
        t2.playMaster(t2.alice(), tap,
                Arg.of(Attributes.TARGET_MINION, vamp2),
                Arg.of(Attributes.AMOUNT, "3"));
        assertThat(vamp2.blood()).isEqualTo(2);
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 1 + 3);

        // 3. Mistrust (101228): works on MinionView and discards master!
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        Entity minionEntity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.CARD_ID, VAMP_SCARCE_TRUE_BRUJAH)
                .attribute(Attributes.OWNER, t3.bob().id())
                .attribute(Attributes.CONTROLLER, t3.bob().id())
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "5")
                .attribute(Attributes.LOCKED, "true")
                .build();
        t3.game().registerEntity(minionEntity);
        t3.game().reconcile();
        MinionView scarceMinion = t3.game().getView(minionEntity.id(), MinionView.class);
        CardView mistrust = t3.spawnHandCard(t3.alice(), "101228");

        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), mistrust, Arg.of(Attributes.TARGET_MINION, scarceMinion));
        assertThat(mistrust.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(scarceMinion.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(scarceMinion.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void theMithraeumLondonMithraicCultistAndMobileHqOperationAntigen() {
        // 1. The Mithraeum, London (102240) + Mithraic Cultist (102241)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView cultHost = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 3);
        CardView cryptMithras = t1.spawnCryptCard(t1.alice(), VAMP_MITHRAS);
        CardView mithraeum = t1.spawnHandCard(t1.alice(), "102240");
        CardView cultist = t1.spawnHandCard(t1.alice(), "102241");
        CardView bobAttacker = t1.spawnVampire(t1.bob(), VAMP_VENTRUE, 5);
        CardView bumsRush = t1.spawnHandCard(t1.bob(), CARD_BUMS_RUSH);

        t1.enterMasterPhase(t1.alice(), 2);
        t1.playMaster(t1.alice(), mithraeum);
        t1.playMaster(t1.alice(), cultist, Arg.of(Attributes.TARGET_MINION, cultHost));
        assertThat(cultHost.booleanValue(Attributes.MITHRAIC_MYSTERIES, false).value()).isTrue();

        // Influence phase: 102240:search_mithras matches real "Mithras (G3)" (201001) and moves him to uncontrolled
        t1.enterPhase(t1.alice(), Phase.INFLUENCE);
        assertThat(t1.game().gameActionDefinitions().byId("102240:search_mithras")
                .isUsable(t1.game(), mithraeum, t1.alice())).isTrue();
        t1.playAction(t1.alice(), "102240:search_mithras", t1.alice(), mithraeum,
                Arg.of(Attributes.TARGET_CARD, cryptMithras));
        assertThat(cryptMithras.region()).isEqualTo(Region.UNCONTROLLED);

        t1.enterUnlockPhase(t1.alice());
        t1.playAction(t1.alice(), "102240:unlock_blood", t1.alice(), mithraeum,
                Arg.of(Attributes.TARGET_MINION, cultHost));
        assertThat(cultHost.blood()).isEqualTo(4);

        t1.enterMinionPhase(t1.bob());
        t1.playCardAction(t1.bob(), bumsRush, 0, bobAttacker, Arg.of(Attributes.TARGET_MINION, cultHost));
        assertThat(ActionModifier.blockerInterceptDelta(t1.game(), t1.currentAction(), bobAttacker, cultHost))
                .isEqualTo(1);

        // 2. Mobile HQ, Operation Antigen (102242): heal, rush (+1 stealth), cancel action targeting Op Antigen
    }

    @Test
    void mobileHqOperationAntigenHealsRushesAtStealthAndCancelsTargetingAction() {
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView opAlly = t2.spawnAlly(t2.alice(), CARD_OP_ANTIGEN_ALLY, 1);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView hq = t2.spawnHandCard(t2.alice(), "102242");
        CardView bobRush = t2.spawnHandCard(t2.bob(), CARD_BUMS_RUSH);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), hq);
        t2.playAction(t2.alice(), "102242:heal", t2.alice(), hq, Arg.of(Attributes.TARGET_MINION, opAlly));
        assertThat(opAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        hq.set(Attributes.LOCKED, false);
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "102242:enter_combat", opAlly, hq, Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(hq.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        t2.resolveHandStrikeCombat();

        hq.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, false);
        int alicePoolBeforeCancel = t2.alice().pool();
        t2.enterMinionPhase(t2.bob());
        t2.chooseAction(t2.bob(), bobRush.card().gameActionIds().getFirst(), bobVamp, bobRush);
        t2.provideArg(t2.bob(), Attributes.TARGET_MINION, opAlly);
        assertThat(t2.game().gameActionDefinitions().byId("102242:cancel")
                .isUsable(t2.game(), hq, t2.alice())).isTrue();
        t2.chooseAction(t2.alice(), "102242:cancel", t2.alice(), hq);
        t2.passCancelWindow();
        assertThat(hq.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t2.alice().pool()).isEqualTo(alicePoolBeforeCancel - 2);
        assertThat(bobRush.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().view().currentAction()).isEmpty();
    }

    @Test
    void monasteryOfShadowsMonsterOptionalUnlockPromptAndMundaneDualModes() {
        // 1. Monastery of Shadows (101238): cross-player stealth on cap 8+ acting vampire
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView bobCap8 = t1.spawnVampire(t1.bob(), VAMP_MALKAVIAN_8, 5);
        CardView carolBlocker = t1.spawnVampire(t1.carol(), VAMP_VENTRUE, 5);
        CardView monastery = t1.attachInPlayCard(t1.alice(), t1.alice(), "101238");
        assertThat(t1.alice().effectiveHandSize()).isEqualTo(8);
        t1.enterMinionPhase(t1.bob());
        ActionView bobBleed = t1.declareBleed(t1.bob(), bobCap8);
        t1.passActionImpulse(t1.bob());
        t1.declareBlock(t1.carol(), carolBlocker);
        // Bob (acting player) can naturally pass BLOCK_ATTEMPT impulse to 3rd player Alice when Alice controls Monastery
        t1.passActionImpulse(t1.carol());
        assertThat(bobBleed.canPlayerPassImpulse(t1.bob().id())).isTrue();
        t1.passActionImpulse(t1.bob());
        assertThat(bobBleed.impulsePlayerId()).contains(t1.alice().id());
        t1.playAction(t1.alice(), "101238:stealth", t1.alice(), monastery);
        assertThat(monastery.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobBleed.stealth()).isEqualTo(1);
        // Negative check: when stealth already exceeds intercept (1 > 0), Monastery is NOT usable even if unlocked
        monastery.set(Attributes.LOCKED, false);
        bobBleed.set(Attributes.IMPULSE_PLAYER, t1.alice().id());
        assertThat(t1.game().gameActionDefinitions().byId("101238:stealth")
                .isUsable(t1.game(), monastery, t1.alice())).isFalse();

        // 2. Monster (101242) [ANK 20210309-3]: optional 101242:unlock prompt after combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        CardView bobWeak = t2.spawnVampire(t2.bob(), VAMP_CAP4_DOM, 0);
        t2.attachInPlayCard(t2.alice(), aliceVamp, "101242");
        t2.enterMinionPhase(t2.alice());
        t2.bleedAndBlock(t2.alice(), aliceVamp, t2.bob(), bobWeak);
        t2.resolveHandStrikeCombat();
        assertThat(bobWeak.region()).isEqualTo(Region.TORPOR);
        assertThat(t2.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(MasterShard4StubHelpersM.MONSTER_UNLOCK_PROMPT);
        int bloodAfterCombat = aliceVamp.blood();
        t2.provideArg(t2.alice(), Attributes.OPTION, "UNLOCK");
        t2.passCancelWindow();
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(aliceVamp.blood()).isEqualTo(bloodAfterCombat - 1);

        // 3. Mundane (101253): Mode 1 +1 blood cost & burn on Orun; Mode 2 cancel Discipline action card
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView laibon = t3.spawnVampire(t3.bob(), VAMP_AKUNANSE_7, 5);
        CardView mundane1 = t3.spawnHandCard(t3.alice(), "101253");
        CardView mundane2 = t3.spawnHandCard(t3.alice(), "101253");
        CardView govern = t3.spawnHandCard(t3.bob(), CARD_GOVERN);
        CardView bobDom = t3.spawnVampire(t3.bob(), VAMP_CAP4_DOM, 4);

        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), mundane1, Arg.of(Attributes.TARGET_MINION, laibon));
        CostModifier.CostContext discCtx = new CostModifier.CostContext(
                t3.game(), govern.card(), govern, GameActionType.ACTION, laibon, t3.bob(), null,
                0, 0, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(discCtx).bloodCost()).isEqualTo(1);
        t3.attachInPlayCard(t3.bob(), laibon, CARD_ORUN);
        GameEventHandler.enqueueCheckGameState(t3.game());
        t3.game().handleAllEvents();
        assertThat(mundane1.region()).isEqualTo(Region.ASH_HEAP);

        t3.alice().set(Attributes.MASTER_ACTIONS, 1);
        t3.enterMinionPhase(t3.bob());
        t3.chooseAction(t3.bob(), govern.card().gameActionIds().getFirst(), bobDom, govern);
        assertThat(t3.game().gameActionDefinitions().byId("101253:cancel")
                .isUsable(t3.game(), mundane2, t3.alice())).isTrue();
        t3.chooseAction(t3.alice(), "101253:cancel", t3.alice(), mundane2);
        t3.passCancelWindow();
        assertThat(mundane2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(govern.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t3.game().view().currentAction()).isEmpty();
    }

    // =========================================================================
    // 5. N–O Stubs & Key Remediations
    // =========================================================================

    @Test
    void newInTownAndNocturnTheaterTrackInfluenceOutAndTitledBurn() {
        // 1. New in Town (101278)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView uncSmall = t1.spawnUncontrolled(t1.bob(), VAMP_VENTRUE, 6);
        CardView uncBig = t1.spawnUncontrolled(t1.bob(), VAMP_MALKAVIAN_8, 8);
        CardView nit = t1.spawnHandCard(t1.alice(), "101278");

        t1.game().view().set(Attributes.ROUND, 2);
        t1.enterPhase(t1.bob(), Phase.INFLUENCE);
        t1.playAction(t1.bob(), StandardGameActions.INFLUENCE_OUT, uncSmall, null);
        t1.playAction(t1.bob(), StandardGameActions.INFLUENCE_OUT, uncBig, null);

        t1.game().view().set(Attributes.ROUND, 3);
        t1.enterMasterPhase(t1.alice(), 1);
        t1.chooseAction(t1.alice(), "101278", t1.alice(), nit);
        assertThatThrownBy(() -> t1.provideArg(t1.alice(), Attributes.TARGET_MINION, uncBig))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, uncSmall);
        t1.passCancelWindow();
        assertThat(nit.attachedToId()).contains(uncSmall.id());
        assertThat(uncSmall.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "101278:burn", uncSmall, nit);
        t1.resolveCurrentActionUnblocked();
        assertThat(nit.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Nocturn Theater (101294) [LSJ 20080604]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        CardView bobUntitled = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView bobPrince = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_PRINCE_8, 6);
        CardView theater = t2.spawnHandCard(t2.alice(), "101294");

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), theater);
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "101294:lock_prey_minion", t2.alice(), theater,
                Arg.of(Attributes.TARGET_MINION_2, aliceVamp),
                Arg.of(Attributes.TARGET_MINION, bobUntitled));
        assertThat(theater.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobUntitled.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        t2.enterMinionPhase(t2.bob());
        bobUntitled.set(Attributes.LOCKED, false);
        assertThat(t2.game().gameActionDefinitions().byId("101294:burn")
                .isUsable(t2.game(), theater, bobUntitled)).isFalse();
        t2.playAction(t2.bob(), "101294:burn", bobPrince, theater);
        t2.resolveCurrentActionUnblocked();
        assertThat(theater.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void nodPerformsSimultaneousEquipmentRearrangementAndNosferatuHostingPeeks() {
        // 1. Nod (101295) [ANK 20190617-1]: simultaneous Vehicle-for-Vehicle swap!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView v1 = t1.spawnVampire(t1.alice(), VAMP_VENTRUE, 5);
        CardView v2 = t1.spawnVampire(t1.alice(), VAMP_CAP4_DOM, 4);
        CardView bike = t1.attachInPlayCard(t1.alice(), v1, CARD_SPORT_BIKE);
        CardView hawg = t1.attachInPlayCard(t1.alice(), v2, CARD_HAWG);
        CardView nod = t1.spawnHandCard(t1.alice(), "101295");
        boolean v1First = v1.id().compareTo(v2.id()) < 0;

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), nod);
        assertThat(t1.alice().masterActions()).isEqualTo(1);
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(MasterShard4StubHelpersNtoO.NOD_REARRANGE);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, v1First ? v2 : v1);
        t1.passCancelWindow();
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, v1First ? v1 : v2);
        t1.passCancelWindow();
        assertThat(bike.attachedToId()).contains(v2.id());
        assertThat(hawg.attachedToId()).contains(v1.id());

        // 2. Nosferatu Hosting (101298)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_NOSFERATU_4, 4);
        CardView bobUnc = t2.spawnUncontrolled(t2.bob(), VAMP_VENTRUE, 2);
        CardView bobToreador = t2.spawnVampire(t2.bob(), VAMP_TOREADOR_6, 5);
        CardView bobVentrue = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView hosting = t2.spawnHandCard(t2.alice(), "101298");

        t2.enterMasterPhase(t2.alice(), 2);
        t2.playMaster(t2.alice(), hosting);
        t2.playAction(t2.alice(), "101298:peek", t2.alice(), hosting, Arg.of(Attributes.TARGET_CARD, bobUnc));
        assertThat(t2.alice().masterActions()).isZero();
        assertThat(bobUnc.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t2.alice().id());

        t2.enterMinionPhase(t2.bob());
        assertThat(t2.game().gameActionDefinitions().byId("101298:burn")
                .isUsable(t2.game(), hosting, bobToreador)).isFalse();
        t2.playAction(t2.bob(), "101298:burn", bobVentrue, hosting);
        t2.resolveCurrentActionUnblocked();
        assertThat(hosting.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void notToBeCancelsEventGrantsExtraMasterActionAndReducesDiscardOnBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView eventCard = t.spawnHandCard(t.bob(), CARD_BECOMING_ENNOIA);
        CardView notToBe = t.spawnHandCard(t.alice(), "101303");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        t.enterDiscardPhase(t.bob());
        t.bob().set(Attributes.DISCARD_ACTIONS, 1);
        t.chooseAction(t.bob(), eventCard.card().gameActionIds().getFirst(), t.bob(), eventCard);
        assertThat(t.game().gameActionDefinitions().byId("101303")
                .isUsable(t.game(), notToBe, t.alice())).isTrue();
        int alicePoolBefore = t.alice().pool();
        t.chooseAction(t.alice(), "101303", t.alice(), notToBe);
        t.passCancelWindow();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(eventCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(notToBe.region()).isEqualTo(Region.IN_PLAY);

        // Master phase: +1 MPA
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.enterPhase(t.alice(), Phase.MASTER);
        assertThat(t.alice().masterActions()).isEqualTo(2);

        // Discard phase: -1 discard phase action (1 -> 0) and burns Not to Be
        t.enterPhase(t.alice(), Phase.DISCARD);
        assertThat(t.alice().optionalInteger(Attributes.DISCARD_ACTIONS, 0)).isEqualTo(0);
        assertThat(notToBe.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void oathOfLoyaltyForbidsBleedWithGlobalBurnAndObsessionHandlesUnlockAndTorpor() {
        // 1. Oath of Loyalty (101308)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView bobBh1 = t1.spawnVampire(t1.bob(), VAMP_BANU_HAQIM_5, 4);
        CardView bobBh2 = t1.spawnVampire(t1.bob(), VAMP_BANU_HAQIM_7, 5);
        CardView oath = t1.spawnHandCard(t1.alice(), "101308");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), oath, Arg.of(Attributes.TARGET_MINION, bobBh1));
        t1.enterMinionPhase(t1.bob());
        assertThat(t1.game().gameActionDefinitions().byId(StandardGameActions.BLEED)
                .isUsable(t1.game(), null, bobBh1)).isFalse();
        assertThat(bobBh1.usableGameActions()).extracting(a -> a.id()).doesNotContain("101308:burn");
        assertThat(bobBh2.usableGameActions()).extracting(a -> a.id()).contains("101308:burn");
        t1.playAction(t1.bob(), "101308:burn", bobBh2, oath);
        t1.resolveCurrentActionUnblocked();
        assertThat(oath.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Obsession (101311)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView torAnti = t2.spawnVampire(t2.bob(), VAMP_TOREADOR_ANTI_5, 4);
        CardView obs = t2.spawnHandCard(t2.alice(), "101311");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), obs, Arg.of(Attributes.TARGET_MINION, torAnti));
        assertThat(torAnti.booleanValue(Attributes.SKIP_NORMAL_UNLOCK, false).value()).isTrue();

        torAnti.set(Attributes.LOCKED, true);
        t2.advanceToNextUnlock(t2.bob());
        assertThat(t2.game().view().canEndCurrentPhase()).isFalse();
        t2.playAction(t2.bob(), MasterShard4StubHelpersNtoO.OBSESSION_UNLOCK_CHOICE, t2.bob(), obs,
                Arg.of(Attributes.OPTION, OptionTokens.BURN_BLOOD));
        assertThat(torAnti.blood()).isEqualTo(3);
        assertThat(torAnti.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t2.game().view().canEndCurrentPhase()).isTrue();

        t2.game().queue().push(Events.changeMinionRegion(
                torAnti.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t2.game().handleAllEvents();
        assertThat(obs.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void orunGrantsOpponentCapacityVotesPerThreeAndBurnsOnTriggersAndExcess() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon3 = t.spawnVampire(t.alice(), VAMP_AKUNANSE_3, 3); // cap 3
        CardView orun1 = t.attachInPlayCard(t.alice(), laibon3, CARD_ORUN);
        CardView orun2 = t.attachInPlayCard(t.alice(), laibon3, CARD_ORUN);
        CardView orun3 = t.attachInPlayCard(t.alice(), laibon3, CARD_ORUN);

        assertThat(CardRequirements.effectiveCapacityForCardController(t.game(), laibon3, t.alice().id()))
                .isEqualTo(3);
        assertThat(CardRequirements.effectiveCapacityForCardController(t.game(), laibon3, t.bob().id()))
                .isEqualTo(9);

        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, laibon3, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(laibon3)).isEqualTo(1);
        t.resolveReferendumFor(t.alice(), laibon3);

        // Bleed > 2 burns exactly one Orun ([LSJ 20090603])
        laibon3.set(Attributes.LOCKED, false);
        ActionView bigBleed = t.declareBleed(t.alice(), laibon3);
        bigBleed.set(Attributes.BLEED_AMOUNT, 3);
        t.resolveCurrentActionUnblocked();
        long remaining = List.of(orun1, orun2, orun3).stream()
                .filter(c -> c.region() == Region.IN_PLAY).count();
        assertThat(remaining).isEqualTo(2);

        // Excess Orun > capacity 3 burns excess Orun
        CardView orun4 = t.attachInPlayCard(t.alice(), laibon3, CARD_ORUN);
        CardView orun5 = t.attachInPlayCard(t.alice(), laibon3, CARD_ORUN);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        long afterExcess = List.of(orun1, orun2, orun3, orun4, orun5).stream()
                .filter(c -> c.region() == Region.IN_PLAY).count();
        assertThat(afterExcess).isLessThanOrEqualTo(3);
    }

    @Test
    void outOfControlCancelSafeOncePerGameAndOxfordUniversityRejectsBloodHunt() {
        // 1. Out of Control (101335)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView smallBrujahAnti = t1.spawnVampire(t1.bob(), VAMP_BRUJAH_ANTI_4, 4);
        CardView bigBrujahAnti = t1.spawnVampire(t1.bob(), VAMP_BRUJAH_ANTI_7, 6);
        CardView ooc1 = t1.spawnHandCard(t1.alice(), "101335");
        CardView ooc2 = t1.spawnHandCard(t1.alice(), "101335");
        CardView wash = t1.spawnHandCard(t1.bob(), CARD_WASH);
        t1.bob().set(Attributes.MASTER_ACTIONS, 1);

        t1.enterMasterPhase(t1.alice(), 2);
        t1.chooseAction(t1.alice(), "101335", t1.alice(), ooc1);
        assertThatThrownBy(() -> t1.provideArg(t1.alice(), Attributes.TARGET_MINION, bigBrujahAnti))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, smallBrujahAnti);
        t1.chooseAction(t1.bob(), CARD_WASH, t1.bob(), wash);
        t1.passCancelWindow();
        assertThat(smallBrujahAnti.region()).isEqualTo(Region.READY);
        assertThat(t1.game().gameActionDefinitions().byId("101335")
                .isUsable(t1.game(), ooc2, t1.alice())).isFalse();

        // 2. Oxford University, England (101341)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView brujah = t2.spawnVampire(t2.alice(), VAMP_BRUJAH_8, 6);
        CardView bobVictim = t2.spawnTorporVampire(t2.bob(), VAMP_CAP4_DOM, 0);
        CardView oxford = t2.attachInPlayCard(t2.alice(), t2.alice(), "101341");
        CardView pol = t2.spawnHandCard(t2.alice(), CARD_KINDRED_SEGREGATION);

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_KINDRED_SEGREGATION, brujah, pol);
        t2.resolveCurrentActionUnblocked();
        ReferendumView polRef = t2.advanceReferendumTo(ReferendumState.POLLING);
        int votesBefore = polRef.totalVotesForPlayer(t2.alice());
        int poolBefore = t2.alice().pool();
        t2.playAction(t2.alice(), StandardGameActions.OXFORD_UNIVERSITY_VOTES, t2.alice(), oxford,
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(oxford.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(polRef.totalVotesForPlayer(t2.alice())).isEqualTo(votesBefore + 4);
        t2.resolveReferendumFor(t2.alice(), brujah);

        // Blood Hunt referendum: Oxford University rejected!
        oxford.set(Attributes.LOCKED, false);
        StandardMinionLifecycleActions.startBloodHuntReferendum(t2.game(), brujah, t2.alice().id(), bobVictim);
        t2.game().handleAllEvents();
        ReferendumView bhRef = t2.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bhRef.isBloodHunt()).isTrue();
        assertThat(t2.game().gameActionDefinitions().byId(StandardGameActions.OXFORD_UNIVERSITY_VOTES)
                .isUsable(t2.game(), oxford, t2.alice())).isFalse();
    }
}
