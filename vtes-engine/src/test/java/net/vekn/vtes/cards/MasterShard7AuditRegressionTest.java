package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.master.MasterShard7StubHelpersWtoZ;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for Masters Shard 7 ({@code MasterCardsVtoZ.java},
 * 36 cards: {@code 102088 Vampiric Disease} through {@code 102212 Zoo Hunting Ground}),
 * covering all 10 newly implemented stubs and all 23 defect remediations across
 * {@code MasterShard7StubHelpersV}, {@code MasterShard7StubHelpersWtoZ},
 * {@code MasterLocationActions}, and Pass 7A engine hooks.
 */
class MasterShard7AuditRegressionTest {

    // Verified KRCG crypt card IDs
    private static final String VAMP_VENTRUE_6 = "200040";             // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_VENTRUE_3 = "201539";             // Brock Sterling (Camarilla Ventrue, cap 3)
    private static final String VAMP_VENTRUE_PRINCE_8 = "201529";      // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_VENTRUE_ANTI_4 = "201114";        // Peter Blaine (Sabbat Ventrue anti, cap 4, aus dom for)
    private static final String VAMP_VENTRUE_ANTI_8 = "201128";        // Polly Kay Fisher (Sabbat Ventrue anti Archbishop, cap 8)
    private static final String VAMP_NOSFERATU_5 = "200235";           // Calebros, The Martyr (Camarilla Nosferatu Prince, cap 5)
    private static final String VAMP_NOSFERATU_7 = "201705";           // Nikolaus Vermeulen (Camarilla Nosferatu Prince, cap 7)
    private static final String VAMP_TZIMISCE_6_VIC = "200236";        // Caliban (Sabbat Tzimisce, cap 6, ANI AUS VIC)
    private static final String VAMP_TZIMISCE_ANARCH_5 = "201669";     // Clara Hjortshoj (Anarch Tzimisce, cap 5, ani aus dom PRO)
    private static final String VAMP_DEFENDER_4 = "200656";            // Jack "Hannibal137" Harmon (Imbued Defender, cap 4)
    private static final String VAMP_SERAPH_7 = "201354";              // Teresita, The Godmother (Sabbat Nos anti, cap 7, Black Hand, Seraph)
    private static final String VAMP_BLACK_HAND_8 = "200124";          // Appius Claudius Corvus (Sabbat Lasombra, Black Hand)
    private static final String VAMP_RAVNOS_8 = "200050";              // Alexis Sorokin (Independent Ravnos, cap 8)
    private static final String VAMP_RAVNOS_5 = "201093";              // Papa Legba (Independent Ravnos, cap 5)
    private static final String VAMP_TREMERE_7 = "200248";             // Carna, The Princess Witch (Camarilla Tremere, cap 7)
    private static final String VAMP_TREMERE_4 = "201346";             // Tarrence Moore (Camarilla Tremere, cap 4)
    private static final String VAMP_BRUJAH_ANTI_4 = "201097";         // Patrick (Sabbat Brujah antitribu, cap 4)
    private static final String VAMP_BANU_HAQIM_4 = "201095";          // Parmenides (Independent Banu Haqim, cap 4)
    private static final String VAMP_MALKAVIAN_4 = "200012";           // Adelaide Davis (Camarilla Malkavian, cap 4)
    private static final String VAMP_TOREADOR_8 = "200107";            // Anson (Camarilla Toreador Prince, cap 8)

    // Verified KRCG library card IDs
    private static final String CARD_MAGNUM = "100001";                // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_GEHENNA_EVENT_1 = "100011";       // Absimiliard's Army (Event: Gehenna)
    private static final String CARD_GEHENNA_EVENT_2 = "100148";       // Becoming of Ennoia (Event: Gehenna)
    private static final String CARD_BLOOD_DOLL = "100199";            // Blood Doll (Master)
    private static final String CARD_BRINKSMANSHIP = "100255";         // Brinksmanship (Political Action, 1 pool)
    private static final String CARD_BUMS_RUSH = "100266";             // Bum's Rush (Action, directed)
    private static final String CARD_FLESHCRAFT = "100750";            // Fleshcraft (Combat, [vic])
    private static final String CARD_KINDRED_SEGREGATION = "101053";   // Kindred Segregation (Political Action)
    private static final String CARD_LAPTOP_COMPUTER = "101073";       // Laptop Computer (Equipment, 1 pool, 1 per minion)
    private static final String CARD_MINION_TAP = "101217";            // Minion Tap (Master)
    private static final String CARD_PLASMIC_FORM = "101402";          // Plasmic Form (Action Modifier / Combat, [vic], 1 blood)
    private static final String CARD_ROLLING_PUNCHES = "101649";       // Rolling with the Punches (Combat, [for])
    private static final String CARD_SPORT_BIKE = "101856";            // Sport Bike (Equipment, Vehicle, 1 pool)
    private static final String CARD_STEELY_TENACITY = "101869";       // Steely Tenacity (Action/Combat, Anarch, [dom])
    private static final String CARD_SUDDEN_REVERSAL = "101896";       // Sudden Reversal (Master: Out-of-turn)
    private static final String CARD_VAMPIRIC_DISEASE = "102088";      // Vampiric Disease (Master)
    private static final String CARD_VAST_WEALTH = "102092";           // Vast Wealth (Master)
    private static final String CARD_VENTRUE_DIRECTORATE = "102108";   // Ventrue Directorate Assembly (Master)
    private static final String CARD_VENTRUE_HQ = "102109";            // Ventrue Headquarters (Master: unique location)
    private static final String CARD_VENTRUE_INVESTMENT = "102110";    // Ventrue Investment (Master: Investment)
    private static final String CARD_VESSEL = "102113";                // Vessel (Master: trifle)
    private static final String CARD_VICISSITUDE_POISONING = "102117"; // Vicissitude Poisoning (Master)
    private static final String CARD_VIGIL_THIN_LINE = "102119";       // Vigil: The Thin Line (Master: Hunter-list)
    private static final String CARD_VILLEIN = "102121";               // Villein (Master: trifle)
    private static final String CARD_VIROLAX_FACILITY = "102123";      // Virolax Facility (Master: unique location)
    private static final String CARD_CAPUCHIN = "102126";              // Visit from the Capuchin (Master: unique)
    private static final String CARD_VOX_DOMINI = "102132";            // Vox Domini (Master: Out-of-turn)
    private static final String CARD_VOX_SENIS = "102133";             // Vox Senis (Master: unique)
    private static final String CARD_VULNERABILITY = "102134";         // Vulnerability (Master)
    private static final String CARD_WALL_STREET_NIGHT = "102142";     // Wall Street Night (Master: unique location)
    private static final String CARD_WARNING_SIRENS = "102147";        // Warning Sirens (Master: Out-of-turn)
    private static final String CARD_WARSAW_STATION = "102149";        // Warsaw Station (Master: unique location)
    private static final String CARD_WARZONE_HG = "102150";            // Warzone Hunting Ground (Master: unique location)
    private static final String CARD_WASH = "102151";                  // Wash (Master: Out-of-turn trifle)
    private static final String CARD_WASSERSCHLOSS = "102152";         // Wasserschloss Anif, Austria (Master: unique location)
    private static final String CARD_WASTE_MANAGEMENT = "102153";      // Waste Management Operation (Master: unique location)
    private static final String CARD_WT_CHOSEN = "102155";             // Watchtower: Chosen are Called
    private static final String CARD_WT_FOUR_RIDE = "102156";          // Watchtower: Four Ride Forth
    private static final String CARD_WT_WOLVES_FEED = "102158";        // Watchtower: The Wolves Feed
    private static final String CARD_WEEK_OF_NIGHTMARES = "102166";    // Week of Nightmares (Master)
    private static final String CARD_WEEPING_STONE = "102167";         // Weeping Stone (Master: unique location)
    private static final String CARD_WHISPERS_NICTUKU = "102176";      // Whispers of the Nictuku (Master: unique)
    private static final String CARD_WIDER_VIEW = "102180";            // Wider View (Master: trifle)
    private static final String CARD_WMRH_TALK_RADIO = "102189";       // WMRH Talk Radio (Master: unique location)
    private static final String CARD_XTC_LACED_BLOOD = "102198";       // XTC-Laced Blood (Master: Out-of-turn)
    private static final String CARD_YAWP_COURT = "102199";            // Yawp Court (Master: unique location)
    private static final String CARD_YORUBA_SHRINE = "102201";         // Yoruba Shrine (Master: unique location)
    private static final String CARD_ZILLAHS_VALLEY = "102207";        // Zillah's Valley (Master)
    private static final String CARD_ZONING_BOARD = "102211";          // Zoning Board (Master: unique)

    private static List<UUID> currentEntityCandidates(GameActionView ga) {
        ArgumentPromptSpec spec = ga.argumentPromptSpec().orElseThrow();
        assertThat(spec).isInstanceOf(ArgumentPromptSpec.EntityChoiceSpec.class);
        return ((ArgumentPromptSpec.EntityChoiceSpec) spec).candidateIds();
    }

    private static List<String> currentOptionValues(GameActionView ga) {
        ArgumentPromptSpec spec = ga.argumentPromptSpec().orElseThrow();
        assertThat(spec).isInstanceOf(ArgumentPromptSpec.OptionChoiceSpec.class);
        return ((ArgumentPromptSpec.OptionChoiceSpec) spec).options().stream()
                .map(ArgumentPromptSpec.OptionItem::value)
                .toList();
    }

    private static boolean isActionUsable(CardTestHarness t, String actionId, View provider, View subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().findById(actionId).orElseThrow();
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    private static void fillHand(CardTestHarness t, PlayerView player) {
        while (player.hand().size() < player.effectiveHandSize()) {
            t.spawnHandCard(player, CARD_VAMPIRIC_DISEASE);
        }
    }

    // =========================================================================
    // 0. Catalog & Traits (All 36 Shard 7 Master Cards)
    // =========================================================================

    @Test
    void all36MasterShard7CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard7Ids = List.of(
                // V (15)
                "102088", "102092", "102108", "102109", "102110", "102113", "102116", "102117",
                "102119", "102121", "102123", "102126", "102132", "102133", "102134",
                // W–Z (21)
                "102142", "102147", "102149", "102150", "102151", "102152", "102153", "102155",
                "102156", "102158", "102166", "102167", "102176", "102180", "102189", "102198",
                "102199", "102201", "102207", "102211", "102212");
        assertThat(shard7Ids).hasSize(36);

        for (String id : shard7Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Audited unique traits
        for (String uniqueId : List.of(
                "102109", "102119", "102123", "102126", "102133", "102142", "102149", "102150",
                "102152", "102153", "102167", "102176", "102189", "102199", "102201", "102211", "102212")) {
            assertThat(t.cards().byId(uniqueId).isUnique()).as("Unique %s", uniqueId).isTrue();
        }

        // Audited watchtowers & burn option
        for (String wtId : List.of("102155", "102156", "102158")) {
            assertThat(t.cards().byId(wtId).isWatchtower()).as("Watchtower %s", wtId).isTrue();
            assertThat(t.cards().byId(wtId).isBurnOption()).as("Burn option %s", wtId).isTrue();
        }

        // Audited special traits
        assertThat(t.cards().byId(CARD_VENTRUE_INVESTMENT).isInvestment()).isTrue();
        assertThat(t.cards().byId(CARD_VESSEL).isTrifle()).isTrue();
        assertThat(t.cards().byId(CARD_VILLEIN).isTrifle()).isTrue();
        assertThat(t.cards().byId(CARD_WASH).isTrifle()).isTrue();
        assertThat(t.cards().byId(CARD_WIDER_VIEW).isTrifle()).isTrue();
        assertThat(t.cards().byId(CARD_VIGIL_THIN_LINE).hasSubtype("Hunter-list")).isTrue();
        assertThat(t.cards().byId(CARD_VOX_DOMINI).hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("102116").isDisciplineMaster()).isTrue();
        assertThat(t.cards().byId(CARD_WARZONE_HG).isHuntingGround()).isTrue();
        assertThat(t.cards().byId("102212").isHuntingGround()).isTrue();
    }

    // =========================================================================
    // 1. 102088 Vampiric Disease (STUB)
    // =========================================================================

    @Test
    void vampiricDiseaseCapsAtOneSpreadsAtCloseRangeSuppressesHuntAndBurnsOnUnlockTransition() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 3);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView bobLongVamp = t.spawnVampire(t.bob(), VAMP_TOREADOR_8, 3);
        CardView vd1 = t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        CardView vd2 = t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);

        // Place disease counter on Alice's vampire (max 1 even if played twice)
        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), vd1, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(aliceVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isEqualTo(1);
        assertThat(vd1.region()).isEqualTo(Region.ASH_HEAP);

        t.playMaster(t.alice(), vd2, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(aliceVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isEqualTo(1);

        // Diseased vampire gains 0 blood from hunting
        t.enterMinionPhase(t.alice());
        int bloodBeforeHunt = aliceVamp.optionalInteger(Attributes.BLOOD, 0);
        t.playAction(t.alice(), StandardGameActions.HUNT, aliceVamp, null);
        t.resolveCurrentActionUnblocked();
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeHunt);

        // Unlocking locked diseased vampire burns 1 blood (3 -> 2)
        aliceVamp.set(Attributes.LOCKED, true);
        aliceVamp.set(Attributes.LOCKED, false);
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(aliceVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isEqualTo(1);

        // Unlocking an already-unlocked vampire does NOT burn blood ([ANK 20170227])
        aliceVamp.set(Attributes.LOCKED, false);
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(aliceVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isEqualTo(1);

        // Close-range pre-strike transition spreads disease to opposing vampire
        CombatView closeCombat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.DETERMINE_RANGE, t.alice());
        closeCombat.setRange(CombatRange.CLOSE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(bobVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isEqualTo(1);
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();

        // Long-range does NOT spread disease
        CombatView longCombat = t.startCombatAtStep(aliceVamp, bobLongVamp, CombatStep.DETERMINE_RANGE, t.alice());
        longCombat.setRange(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(bobLongVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isZero();
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();

        // Unlocking locked diseased vampire at 0 blood burns the disease counter instead
        aliceVamp.set(Attributes.BLOOD, 0);
        aliceVamp.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(aliceVamp.optionalInteger(Attributes.DISEASE_COUNTERS, 0)).isZero();
    }

    // =========================================================================
    // 2. 102092 Vast Wealth (DEFECT)
    // =========================================================================

    @Test
    void vastWealthAttachesToMinionRetainsControllerOnStealAndHandlesEquipLegalityAndCost() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView vw = t.spawnHandCard(t.alice(), CARD_VAST_WEALTH);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), vw, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(vw.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vw.attachedToId()).contains(aliceVamp.id());
        assertThat(vw.controllerId()).isEqualTo(t.alice().id());

        // Equips first equipment from library at +1 stealth without locking Vast Wealth
        fillHand(t, t.alice());
        CardView nonEquip = t.spawnLibraryCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        CardView laptop1 = t.spawnLibraryCard(t.alice(), CARD_LAPTOP_COMPUTER);
        CardView filler = t.spawnLibraryCard(t.alice(), CARD_VULNERABILITY);
        int poolBefore = t.alice().pool();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102092:equip", aliceVamp, vw);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(vw.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();

        assertThat(laptop1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(laptop1.attachedToId()).contains(aliceVamp.id());
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(vw.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(nonEquip.region()).isEqualTo(Region.LIBRARY);
        assertThat(filler.region()).isEqualTo(Region.LIBRARY);

        // Duplicate single-per-minion Laptop Computer (101073) is burned without paying cost ([TOM 19950407])
        nonEquip.moveTo(Region.ASH_HEAP);
        filler.moveTo(Region.ASH_HEAP);
        CardView laptop2 = t.spawnLibraryCard(t.alice(), CARD_LAPTOP_COMPUTER);
        t.game().reconcile();
        aliceVamp.set(Attributes.LOCKED, false);
        int poolBeforeDup = t.alice().pool();
        t.playAction(t.alice(), "102092:equip", aliceVamp, vw);
        t.resolveCurrentActionUnblocked();
        assertThat(laptop2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeDup);

        // Duplicate Vehicle (Sport Bike) is burned without paying cost
        t.attachInPlayCard(t.alice(), aliceVamp, CARD_SPORT_BIKE);
        CardView bike2 = t.spawnLibraryCard(t.alice(), CARD_SPORT_BIKE);
        t.game().reconcile();
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "102092:equip", aliceVamp, vw);
        t.resolveCurrentActionUnblocked();
        assertThat(bike2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeDup);

        // Unaffordable equipment (.44 Magnum costs 2 pool when Alice has 1 pool) is burned without paying cost ([RTR 19941109])
        t.alice().set(Attributes.POOL, 1);
        CardView magnum = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.game().reconcile();
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "102092:equip", aliceVamp, vw);
        t.resolveCurrentActionUnblocked();
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(1);

        // Control transfer of minion leaves Vast Wealth controller as Alice -> unusable ([RTR 19951017])
        aliceVamp.set(Attributes.LOCKED, false);
        CryptCardHelpers.transferMinionControl(t.game(), aliceVamp, t.bob());
        assertThat(aliceVamp.controllerId()).isEqualTo(t.bob().id());
        assertThat(vw.controllerId()).isEqualTo(t.alice().id());
        t.enterMinionPhase(t.bob());
        assertThat(isActionUsable(t, "102092:equip", vw, aliceVamp)).isFalse();
    }

    // =========================================================================
    // 3. 102108 Ventrue Directorate Assembly (DEFECT)
    // =========================================================================

    @Test
    void ventrueDirectorateAssemblyGrantsPlusOneVoteOnPoliticalActionOnlyNotBloodHunt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ventrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView nonVentrue = t.spawnVampire(t.alice(), VAMP_MALKAVIAN_4, 4);
        CardView assembly = t.spawnHandCard(t.alice(), CARD_VENTRUE_DIRECTORATE);
        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), assembly);
        assertThat(assembly.region()).isEqualTo(Region.IN_PLAY);

        // Political-action referendum: ready Ventrue gets +1 vote, non-Ventrue gets 0
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, ventrue, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView polRef = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(polRef.totalVotesForMinion(ventrue)).isEqualTo(1);
        assertThat(polRef.totalVotesForMinion(nonVentrue)).isZero();
        t.resolveReferendum(t.alice(), ventrue, VoteSide.AGAINST, 1);

        // Blood Hunt referendum: Ventrue Directorate Assembly does NOT grant +1 vote
        CardView torporVictim = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        nonVentrue.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, nonVentrue, null,
                Arg.of(Attributes.TARGET_MINION, torporVictim));
        t.resolveCurrentActionUnblocked();
        ReferendumView bhRef = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bhRef.isBloodHunt()).isTrue();
        assertThat(bhRef.totalVotesForMinion(ventrue)).isZero();
    }

    // =========================================================================
    // 4. 102109 Ventrue Headquarters (DEFECT)
    // =========================================================================

    @Test
    void ventrueHeadquartersLocksForThreeVotesOnImpulseAndRejectsWhenContestedOrAutoPassed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ventrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView hq = t.spawnHandCard(t.alice(), CARD_VENTRUE_HQ);
        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), hq);
        assertThat(hq.region()).isEqualTo(Region.IN_PLAY);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, ventrue, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Rejected when contested in play
        hq.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(isActionUsable(t, "102109:use", hq, t.alice())).isFalse();
        hq.set(Attributes.CONTESTED_IN_PLAY, false);

        // Rejected when referendum is AUTO_PASSED
        ref.set(Attributes.AUTO_PASSED, true);
        assertThat(isActionUsable(t, "102109:use", hq, t.alice())).isFalse();
        ref.set(Attributes.AUTO_PASSED, false);

        // Usable on controller's polling impulse -> locks for +3 direct votes
        assertThat(isActionUsable(t, "102109:use", hq, t.alice())).isTrue();
        t.playAction(t.alice(), "102109:use", t.alice(), hq,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        assertThat(hq.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.castVotesFor()).isEqualTo(3);
    }

    // =========================================================================
    // 5. 102110 Ventrue Investment (DEFECT)
    // =========================================================================

    @Test
    void ventrueInvestmentCountsOnlyUncontestedControlledVentrueAntitribu() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI_4, 4);
        CardView contestedVa = t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI_8, 6);
        contestedVa.set(Attributes.CONTESTED_IN_PLAY, true);
        t.spawnVampire(t.bob(), VAMP_VENTRUE_ANTI_4, 4); // opponent's does not count
        CardView inv = t.spawnHandCard(t.alice(), CARD_VENTRUE_INVESTMENT);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), inv);
        assertThat(inv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(inv.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    // =========================================================================
    // 6. 102113 Vessel (DEFECT)
    // =========================================================================

    @Test
    void vesselTransfersControlOnOpponentVampireBurnsBloodDollAndWorksInTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobTorporVamp = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_6, 3);
        CardView bobBloodDoll = t.attachInPlayCard(t.bob(), bobTorporVamp, CARD_BLOOD_DOLL);
        CardView vessel = t.spawnHandCard(t.alice(), CARD_VESSEL);

        // Alice plays Vessel on Bob's torpor vampire and optionally burns Bob's Blood Doll
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), vessel,
                Arg.of(Attributes.TARGET_MINION, bobTorporVamp),
                Arg.of(Attributes.TARGET_CARD, bobBloodDoll));

        assertThat(vessel.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vessel.attachedToId()).contains(bobTorporVamp.id());
        assertThat(vessel.controllerId()).isEqualTo(t.bob().id());
        assertThat(bobBloodDoll.region()).isEqualTo(Region.ASH_HEAP);

        // Bob's unlock phase: Vessel works on torpor vampire ([PIB 20150522])
        t.enterUnlockPhase(t.bob());
        int bobPoolBefore = t.bob().pool();
        assertThat(isActionUsable(t, StandardGameActions.VESSEL_BLOOD_TO_POOL, vessel, bobTorporVamp)).isTrue();
        t.playAction(t.bob(), StandardGameActions.VESSEL_BLOOD_TO_POOL, bobTorporVamp, vessel);
        assertThat(bobTorporVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);

        // Next Bob unlock phase: move 1 pool to blood on torpor vampire
        t.advanceToNextUnlock(t.bob());
        t.playAction(t.bob(), StandardGameActions.VESSEL_POOL_TO_BLOOD, bobTorporVamp, vessel);
        assertThat(bobTorporVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);
    }

    // =========================================================================
    // 7. 102117 Vicissitude Poisoning (STUB)
    // =========================================================================

    @Test
    void vicissitudePoisoningIncrementsOnVicCardPlayAndBurnsHostWhenCountersExceedCapacity() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzimisce = t.spawnVampire(t.alice(), VAMP_TZIMISCE_6_VIC, 6); // cap 6, VIC
        CardView poisoning = t.spawnHandCard(t.bob(), CARD_VICISSITUDE_POISONING);

        // Bob attaches Vicissitude Poisoning to Alice's Tzimisce (survives 0 counters)
        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), poisoning, Arg.of(Attributes.TARGET_MINION, tzimisce));
        assertThat(poisoning.region()).isEqualTo(Region.IN_PLAY);
        assertThat(poisoning.attachedToId()).contains(tzimisce.id());
        assertThat(poisoning.optionalInteger(Attributes.POISON_COUNTERS, -1)).isZero();

        // Playing a [vic] modifier (Plasmic Form) during block attempt increments POISON_COUNTERS; <= capacity survives
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 4);
        CardView plasmic1 = t.spawnHandCard(t.alice(), CARD_PLASMIC_FORM);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), tzimisce);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        t.playCardAction(t.alice(), plasmic1, 0, tzimisce);
        assertThat(poisoning.optionalInteger(Attributes.POISON_COUNTERS, 0)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(tzimisce.region()).isEqualTo(Region.READY);

        // Reaching POISON_COUNTERS > capacity (6 -> 7) burns host at end of action
        poisoning.set(Attributes.POISON_COUNTERS, 6);
        tzimisce.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        CardView plasmic2 = t.spawnHandCard(t.alice(), CARD_PLASMIC_FORM);
        t.declareBleed(t.alice(), tzimisce);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        t.playCardAction(t.alice(), plasmic2, 0, tzimisce);
        assertThat(poisoning.optionalInteger(Attributes.POISON_COUNTERS, 0)).isEqualTo(7);
        t.resolveCurrentActionUnblocked();
        assertThat(tzimisce.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void vicissitudePoisoningAlsoBurnsHostAtEndOfCombatWhenCountersExceedCapacity() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzimisce = t.spawnVampire(t.alice(), VAMP_TZIMISCE_6_VIC, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView poisoning = t.attachInPlayCard(t.bob(), tzimisce, CARD_VICISSITUDE_POISONING);
        poisoning.set(Attributes.POISON_COUNTERS, 6);
        CardView fleshcraft = t.spawnHandCard(t.alice(), CARD_FLESHCRAFT);

        t.startCombatAtStep(tzimisce, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), fleshcraft, 0, tzimisce);
        assertThat(poisoning.optionalInteger(Attributes.POISON_COUNTERS, 0)).isEqualTo(7);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(tzimisce.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 8. 102119 Vigil: The Thin Line (STUB)
    // =========================================================================

    @Test
    void vigilTheThinLineLocksToGrantBlockingDefenderPlusOneInterceptAgainstMonsterAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceMonster = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        aliceMonster.set(Attributes.STEALTH, 1);
        CardView bobDefender = t.spawnVampire(t.bob(), VAMP_DEFENDER_4, 4);
        CardView vigil = t.spawnHandCard(t.bob(), CARD_VIGIL_THIN_LINE);

        // Bob plays Vigil: The Thin Line requiring a ready Defender
        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), vigil);
        assertThat(vigil.region()).isEqualTo(Region.IN_PLAY);

        // Alice's vampire (monster) bleeds at 1 stealth -> Bob's Defender blocks -> Vigil gives +1 intercept
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), aliceMonster);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobDefender);
        assertThat(bleed.intercept()).isZero();
        assertThat(isActionUsable(t, "102119:intercept", vigil, bobDefender)).isTrue();

        t.playAction(t.bob(), "102119:intercept", bobDefender, vigil);
        assertThat(vigil.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.intercept()).isEqualTo(1);
    }

    // =========================================================================
    // 9. 102121 Villein (DEFECT)
    // =========================================================================

    @Test
    void villeinAppliesPlayerWideMinionTapSurchargeAndSelfSurchargeWithoutEagerOust() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vampA = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView vampB = t.spawnVampire(t.alice(), VAMP_TOREADOR_8, 6);
        CardView villein1 = t.spawnHandCard(t.alice(), CARD_VILLEIN);
        CardView minionTap = t.spawnHandCard(t.alice(), CARD_MINION_TAP);

        t.enterMasterPhase(t.alice(), 3);
        t.alice().set(Attributes.POOL, 5);
        t.playMaster(t.alice(), villein1,
                Arg.of(Attributes.TARGET_MINION, vampA),
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(villein1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(villein1.attachedToId()).contains(vampA.id());
        assertThat(t.alice().pool()).isEqualTo(7);

        // Player-wide Villein surcharge (+1 pool) applies to Minion Tap even on DIFFERENT vampire (vampB)
        int poolBeforeTap = t.alice().pool();
        t.playMaster(t.alice(), minionTap,
                Arg.of(Attributes.TARGET_MINION, vampB),
                Arg.of(Attributes.AMOUNT, "3"));
        // Pays 1 pool surcharge, gains 3 pool => net +2
        assertThat(t.alice().pool()).isEqualTo(poolBeforeTap - 1 + 3);

        // Cannot play second Villein on vampA when player has 0 pool ([ANK 20210714])
        CardView villein2 = t.spawnHandCard(t.alice(), CARD_VILLEIN);
        vampB.set(Attributes.BLOOD, 0);
        t.alice().set(Attributes.POOL, 0);
        assertThat(t.usableActions(villein2, t.alice())).isEmpty();

        // At 1 pool with 1 Villein on vampA: playing 2nd Villein pays 1 pool surcharge and gains 3 pool
        // WITHOUT eager oust in between ([LSJ 20020620])
        t.alice().set(Attributes.POOL, 1);
        assertThat(t.usableActions(villein2, t.alice())).isNotEmpty();
        t.playMaster(t.alice(), villein2,
                Arg.of(Attributes.TARGET_MINION, vampA),
                Arg.of(Attributes.AMOUNT, "3"));
        assertThat(t.alice().isOusted()).isFalse();
        assertThat(t.alice().pool()).isEqualTo(3);
    }

    // =========================================================================
    // 10. 102123 Virolax Facility (STUB)
    // =========================================================================

    @Test
    void virolaxFacilityBurnsAndRetrievesSmallCryptVampireWhenCapAboveSevenVampireBurns() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView smallVampInPlay = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5); // cap 6 (not > 7)
        CardView bigVampInPlay = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 7); // cap 8 (> 7)
        CardView cryptCap3 = t.spawnCryptCard(t.alice(), VAMP_VENTRUE_3); // cap 3 (< 5, eligible)
        CardView cryptCap6 = t.spawnCryptCard(t.alice(), VAMP_VENTRUE_6); // cap 6 (ineligible)
        CardView virolax = t.spawnHandCard(t.alice(), CARD_VIROLAX_FACILITY);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), virolax);
        assertThat(virolax.region()).isEqualTo(Region.IN_PLAY);

        // Burning capacity <= 7 vampire does NOT trigger Virolax
        t.enterMinionPhase(t.alice());
        t.pushAndHandle(Events.changeMinionRegion(smallVampInPlay.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        assertThat(virolax.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.game().view().currentGameAction()).isEmpty();

        // Burning capacity > 7 vampire burns Virolax and opens 102123:search_crypt
        t.pushAndHandle(Events.changeMinionRegion(bigVampInPlay.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        assertThat(virolax.region()).isEqualTo(Region.ASH_HEAP);
        GameActionView prompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(prompt.definition().id()).isEqualTo("102123:search_crypt");
        assertThat(currentEntityCandidates(prompt)).containsExactly(cryptCap3.id());
        assertThat(currentEntityCandidates(prompt)).doesNotContain(cryptCap6.id());

        t.provideArg(t.alice(), Attributes.TARGET_CARD, cryptCap3);
        assertThat(cryptCap3.region()).isEqualTo(Region.READY);
        assertThat(cryptCap3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(cryptCap3.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN)).contains("*");
    }

    // =========================================================================
    // 11. 102126 Visit from the Capuchin (DEFECT)
    // =========================================================================

    @Test
    void visitFromTheCapuchinSurvivesHandRefillForbidsSecondCopyReplacesCardPlaysAndOffersChoiceWithSteelyTenacity() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarchDom = t.spawnVampire(t.alice(), VAMP_TZIMISCE_ANARCH_5, 5);
        for (int i = 0; i < 14; i++) {
            t.spawnLibraryCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        }
        CardView cap1 = t.spawnHandCard(t.alice(), CARD_CAPUCHIN);
        CardView cap2 = t.spawnHandCard(t.alice(), CARD_CAPUCHIN);
        CardView vd = t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        CardView steely = t.spawnHandCard(t.alice(), CARD_STEELY_TENACITY);

        // Play Capuchin: enters with 4 counters and does NOT self-destruct on HAND_SIZE_REFILL
        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), cap1);
        assertThat(cap1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cap1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);

        // Explicit HAND_SIZE_REFILL does NOT burn Capuchin counters
        t.pushAndHandle(Events.drawToHandsize(t.alice().id()));
        assertThat(cap1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cap1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);

        // Forbids playing a second copy while already controlling one ([PIB 20121031])
        assertThat(t.usableActions(cap2, t.alice())).isEmpty();

        // Playing another card triggers CARD_PLAY_REPLACEMENT -> burns 1 counter (4 -> 3)
        int libBefore = t.alice().library().size();
        t.playMaster(t.alice(), vd, Arg.of(Attributes.TARGET_MINION, anarchDom));
        assertThat(cap1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        assertThat(t.alice().library().size()).isEqualTo(libBefore);

        // Playing Steely Tenacity offers CHOOSE_DRAW_REPLACEMENT between Capuchin and Steely Tenacity ([ANK 20200905])
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), steely, 1, anarchDom); // [dom] bleed action
        t.resolveCurrentActionUnblocked();

        GameActionView choice = t.game().view().currentGameAction().orElseThrow();
        assertThat(choice.definition().id()).isEqualTo(StandardGameActions.CHOOSE_DRAW_REPLACEMENT);
        String capKey = StandardMinionLifecycleActions.formatDrawReplacementKey("102126:replace_draw", cap1.id());
        String steelyKey = StandardMinionLifecycleActions.formatDrawReplacementKey("101869:replace_self", steely.id());
        assertThat(currentOptionValues(choice)).contains(capKey, steelyKey)
                .doesNotContain(StandardGameActions.STANDARD_DRAW_OPTION);

        // Choose Steely Tenacity -> returns to hand; Capuchin keeps 3 counters
        t.provideArg(t.alice(), Attributes.OPTION, steelyKey);
        assertThat(steely.region()).isEqualTo(Region.HAND);
        assertThat(cap1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // At 1 counter remaining (effective hand size 8), playing a card below hand size burns Capuchin to ash heap
        cap1.set(Attributes.COUNTERS, 1);
        while (t.alice().hand().size() > 7) {
            t.alice().hand().getLast().moveTo(Region.ASH_HEAP);
            t.alice().reconcile();
        }
        CardView vdFinal = t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), vdFinal, Arg.of(Attributes.TARGET_MINION, anarchDom));
        assertThat(cap1.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 12. 102132 Vox Domini (DEFECT)
    // =========================================================================

    @Test
    void voxDominiFailsPoliticalReferendumOnOwnAndOpponentTurnBlocksBloodHuntAndCountsOncePerGameOnCancel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 4);
        CardView pol1 = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);
        CardView aliceVox1 = t.spawnHandCard(t.alice(), CARD_VOX_DOMINI);
        CardView bobVox = t.spawnHandCard(t.bob(), CARD_VOX_DOMINI);

        // On Alice's own turn during political action referendum: not usable if AUTO_PASSED, usable otherwise
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, aliceVamp, pol1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref1 = t.advanceReferendumTo(ReferendumState.POLLING);

        ref1.set(Attributes.AUTO_PASSED, true);
        assertThat(t.usableActions(aliceVox1, t.alice())).isEmpty();
        ref1.set(Attributes.AUTO_PASSED, false);

        // Alice plays Vox Domini on her own turn -> Bob cancels it with Sudden Reversal!
        // [ANK 20190104]: Still counts as Alice's once-per-game Vox Domini!
        t.bob().set(Attributes.MASTER_ACTIONS, 2);
        CardView bobSudden = t.spawnHandCard(t.bob(), CARD_SUDDEN_REVERSAL);
        t.chooseAction(t.alice(), CARD_VOX_DOMINI, t.alice(), aliceVox1);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (!t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t.alice());
        }
        t.playFirstUsableAction(t.bob(), t.bob(), bobSudden);
        assertThat(aliceVox1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().optionalBoolean(Attributes.VOX_DOMINI_PLAYED, false)).isTrue();

        // Alice's second Vox Domini is unusable for the rest of the game
        CardView aliceVox2 = t.spawnHandCard(t.alice(), CARD_VOX_DOMINI);
        assertThat(t.usableActions(aliceVox2, t.alice())).isEmpty();

        // Bob (opponent's turn) plays Vox Domini to fail the referendum cleanly (reset Bob's OOT flag after Sudden Reversal)
        t.bob().set(Attributes.OUT_OF_TURN_MASTER_USED, false);
        t.passReferendumImpulse(t.alice());
        t.playMaster(t.bob(), bobVox);
        assertThat(bobVox.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().optionalBoolean(Attributes.VOX_DOMINI_PLAYED, false)).isTrue();
        assertThat(ref1.outcome()).contains(net.vekn.vtes.enums.ReferendumOutcome.FAILED);
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.game().view().currentReferendum().get().impulsePlayerId().orElseThrow();
            t.passReferendumImpulse(t.game().view().player(imp));
        }
        assertThat(t.game().view().currentReferendum()).isEmpty();

        // Not usable on a Blood Hunt referendum
        CardView torporVictim = t.spawnTorporVampire(t.alice(), VAMP_MALKAVIAN_4, 0);
        t.enterMinionPhase(t.bob());
        t.bob().set(Attributes.VOX_DOMINI_PLAYED, false); // reset to verify Blood Hunt guard specifically
        CardView bobVoxBh = t.spawnHandCard(t.bob(), CARD_VOX_DOMINI);
        t.playAction(t.bob(), StandardGameActions.DIABLERIE, bobVamp, null,
                Arg.of(Attributes.TARGET_MINION, torporVictim));
        t.resolveCurrentActionUnblocked();
        ReferendumView bh = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bh.isBloodHunt()).isTrue();
        assertThat(t.usableActions(bobVoxBh, t.bob())).isEmpty();
    }

    // =========================================================================
    // 13. 102133 Vox Senis (STUB)
    // =========================================================================

    @Test
    void voxSenisModeOneGrantsAllPlayersPlusOneVoteAndModeTwoCastsThreeOutOfTurnVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView voxInPlay = t.spawnHandCard(t.alice(), CARD_VOX_SENIS);
        CardView voxOot = t.spawnHandCard(t.bob(), CARD_VOX_SENIS);
        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);

        // Mode 1: enters play and grants every unousted Methuselah +1 vote in referendums
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), voxInPlay);
        assertThat(voxInPlay.region()).isEqualTo(Region.IN_PLAY);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, aliceVamp, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForPlayer(t.alice())).isEqualTo(1);
        assertThat(ref.totalVotesForPlayer(t.bob())).isEqualTo(1);

        // Mode 2: Bob plays 102133:oot_votes on Bob's impulse for +3 direct votes and discards to ash heap
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.passReferendumImpulse(t.alice());
        assertThat(ref.impulsePlayerId()).contains(t.bob().id());
        t.playAction(t.bob(), "102133:oot_votes", t.bob(), voxOot,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.AGAINST.name()));
        assertThat(voxOot.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.castVotesAgainst()).isEqualTo(3);
    }

    // =========================================================================
    // 14. 102134 Vulnerability (DEFECT)
    // =========================================================================

    @Test
    void vulnerabilityBurnsUncontestedTorporVampireAndRespectsPoolCost() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torporVamp = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 2);
        CardView contestedTorpor = t.spawnTorporVampire(t.bob(), VAMP_MALKAVIAN_4, 2);
        contestedTorpor.set(Attributes.CONTESTED_IN_PLAY, true);
        CardView vuln = t.spawnHandCard(t.alice(), CARD_VULNERABILITY);

        t.enterMasterPhase(t.alice(), 1);
        // Unusable at 0 pool
        t.alice().set(Attributes.POOL, 0);
        assertThat(t.usableActions(vuln, t.alice())).isEmpty();

        // At 1+ pool: burns uncontested torpor vampire and deducts 1 pool
        t.alice().set(Attributes.POOL, 5);
        t.chooseAction(t.alice(), CARD_VULNERABILITY, t.alice(), vuln);
        GameActionView ga = t.game().view().currentGameAction().orElseThrow();
        assertThat(currentEntityCandidates(ga)).containsExactly(torporVamp.id());
        assertThat(currentEntityCandidates(ga)).doesNotContain(contestedTorpor.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, torporVamp);
        t.passCancelWindow();

        assertThat(torporVamp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(vuln.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(4);
    }

    // =========================================================================
    // 15. 102142 Wall Street Night, Financial Newspaper (DEFECT)
    // =========================================================================

    @Test
    void wallStreetNightStealsBloodFromInvestmentAndOnlyInterceptsOwnUndirectedBlocker() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_ANTI_4, 4);
        bobVamp.set(Attributes.STEALTH, 1);
        CardView wsn = t.spawnHandCard(t.alice(), CARD_WALL_STREET_NIGHT);

        // Bob puts Ventrue Investment in play with 1 blood
        CardView bobInv = t.spawnHandCard(t.bob(), CARD_VENTRUE_INVESTMENT);
        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), bobInv);
        assertThat(bobInv.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Alice plays Wall Street Night
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), wsn);

        // :steal_investment moves 1 BLOOD counter to Alice's pool and burns investment at 0 blood
        t.enterMinionPhase(t.alice());
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "102142:steal_investment", aliceVamp, wsn,
                Arg.of(Attributes.TARGET_CARD, bobInv));
        assertThat(wsn.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();

        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);
        assertThat(bobInv.region()).isEqualTo(Region.ASH_HEAP);

        // :intercept rejects directed action, and buffs own blocking minion on undirected action only
        wsn.set(Attributes.LOCKED, false);
        aliceVamp.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());

        // Directed action (bleed): Wall Street Night :intercept is NOT usable
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), aliceVamp);
        assertThat(isActionUsable(t, "102142:intercept", wsn, aliceVamp)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Undirected action (hunt): Wall Street Night :intercept IS usable by Alice's blocker, NOT Bob's
        bobVamp.set(Attributes.LOCKED, false);
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), StandardGameActions.HUNT, bobVamp, null);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), aliceVamp);
        assertThat(isActionUsable(t, "102142:intercept", wsn, bobVamp)).isFalse();
        assertThat(isActionUsable(t, "102142:intercept", wsn, aliceVamp)).isTrue();
        t.playAction(t.alice(), "102142:intercept", aliceVamp, wsn);
        assertThat(wsn.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(1);
    }

    // =========================================================================
    // 16. 102147 Warning Sirens (STUB)
    // =========================================================================

    @Test
    void warningSirensGrantsTargetedMinionInterceptAndRoundScopedCombatDodge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 4);
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        CardView sirens1 = t.spawnHandCard(t.bob(), CARD_WARNING_SIRENS);
        CardView sirens2 = t.spawnHandCard(t.bob(), CARD_WARNING_SIRENS);

        // Mode 1: OOT on minion targeted by directed action grants +1 intercept
        t.bob().set(Attributes.MASTER_ACTIONS, 2);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_BUMS_RUSH, aliceVamp, bumsRush,
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        assertThat(t.currentAction().intercept()).isZero();
        if (!t.bob().id().equals(t.currentAction().impulsePlayerId().orElse(null))) {
            t.passActionImpulse(t.alice());
        }

        t.playMaster(t.bob(), sirens1, Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(sirens1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().intercept()).isEqualTo(1);

        // Concede block -> enters combat -> Mode 2 grants optional Strike: dodge for current round
        t.bob().set(Attributes.OUT_OF_TURN_MASTER_USED, false);
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        if (!t.bob().id().equals(combat.impulsePlayerId().orElse(null))) {
            t.passCombatImpulse(t.alice());
        }
        t.playAction(t.bob(), "102147:combat_dodge", t.bob(), sirens2,
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(sirens2.region()).isEqualTo(Region.ASH_HEAP);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        List<StrikeCandidate> bobStrikes = combat.legalStrikeCandidates(bobVamp.id());
        assertThat(bobStrikes).anyMatch(c -> c.kind() == StrikeKind.DODGE
                && "102147:dodge".equals(c.strikeDefinitionId()));

        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrikeDefinition(t.bob(), StrikeKind.DODGE, "102147:dodge");
        t.finishCombat();

        // Dodge attribute expires after combat
        assertThat(bobVamp.optionalInteger(Attributes.WARNING_SIRENS_DODGE_ROUND, -1)).isEqualTo(-1);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    // =========================================================================
    // 17. 102149 Warsaw Station (DEFECT)
    // =========================================================================

    @Test
    void warsawStationRechecksNosferatuOnUnlockAndRespectsHostagesAndActorLeftReadyOnRescue() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nos1 = t.spawnVampire(t.alice(), VAMP_NOSFERATU_5, 4);
        CardView nosTorporHostage = t.spawnTorporVampire(t.alice(), VAMP_NOSFERATU_7, 3);
        nosTorporHostage.set(Attributes.HOSTAGE_COUNTERS, 1);
        CardView warsaw = t.spawnHandCard(t.alice(), CARD_WARSAW_STATION);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), warsaw);

        // :unlock_nosferatu unlocks acting Nosferatu after successful undirected action
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, nos1, null);
        t.playAction(t.alice(), "102149:unlock_nosferatu", t.alice(), warsaw);
        assertThat(warsaw.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(nos1.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // [LSJ 20090216]: If acting Nosferatu loses clan Nosferatu before resolution, stays locked
        warsaw.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, nos1, null);
        t.playAction(t.alice(), "102149:unlock_nosferatu", t.alice(), warsaw);
        nos1.set(Attributes.CLAN, "Ventrue");
        t.resolveCurrentActionUnblocked();
        assertThat(nos1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        nos1.set(Attributes.CLAN, "Nosferatu");

        // :rescue_torpor uses Events.changeMinionRegion -> respects HOSTAGE_COUNTERS (vampire stays in torpor)
        t.playAction(t.alice(), "102149:rescue_torpor", t.alice(), warsaw,
                Arg.of(Attributes.TARGET_MINION, nosTorporHostage));
        assertThat(warsaw.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(nosTorporHostage.region()).isEqualTo(Region.TORPOR);

        // Without hostage counters, :rescue_torpor moves Nosferatu to READY and sets ACTOR_LEFT_READY_DURING_ACTION
        CardView warsaw2 = t.attachInPlayCard(t.alice(), t.alice(), CARD_WARSAW_STATION);
        nosTorporHostage.set(Attributes.HOSTAGE_COUNTERS, (String) null);
        nos1.set(Attributes.LOCKED, false);
        ActionView bleed = t.declareBleed(t.alice(), nos1);
        // Send acting vampire to torpor mid-action, then rescue with Warsaw Station
        t.pushAndHandle(Events.changeMinionRegion(nos1.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        assertThat(bleed.optionalBoolean(Attributes.ACTOR_LEFT_READY_DURING_ACTION, false)).isTrue();
        t.playAction(t.alice(), "102149:rescue_torpor", t.alice(), warsaw2,
                Arg.of(Attributes.TARGET_MINION, nos1));
        assertThat(nos1.region()).isEqualTo(Region.READY);
        if (t.game().hasView(bleed.id())) {
            assertThat(bleed.optionalBoolean(Attributes.ACTOR_LEFT_READY_DURING_ACTION, false)).isTrue();
        } else {
            assertThat(t.game().view().currentAction()).isEmpty();
        }
    }

    // =========================================================================
    // 18. 102151 Wash (DEFECT)
    // =========================================================================

    @Test
    void washCancelsMasterWithoutCorruptingPlayerWorksOnOwnTurnAndRefundsAtNextMasterPhase() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView aliceVd = t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        CardView bobWash = t.spawnHandCard(t.bob(), CARD_WASH);

        // 1. Bob cancels Alice's Master during Alice's Master phase -> immediate +1 master action refund
        t.bob().set(Attributes.MASTER_ACTIONS, 2);
        t.enterMasterPhase(t.alice(), 1);
        t.chooseAction(t.alice(), CARD_VAMPIRIC_DISEASE, t.alice(), aliceVd);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceVamp);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (!t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t.alice());
        }

        t.playMaster(t.bob(), bobWash);
        assertThat(aliceVd.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobWash.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().optionalEnum(Attributes.REGION, Region.class, null)).isNotEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().masterActions()).isEqualTo(1); // refunded immediately!

        // 2. Active player (Alice) plays Wash on her OWN turn against Bob's OOT Sudden Reversal
        // -> credits BONUS_MASTER_ACTIONS_NEXT_TURN at Bob's NEXT Phase.MASTER (NOT Phase.UNLOCK [LSJ 20070309-2])
        t.bob().set(Attributes.OUT_OF_TURN_MASTER_USED, false);
        t.bob().set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0);
        CardView aliceVd2 = t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        CardView bobSudden = t.spawnHandCard(t.bob(), CARD_SUDDEN_REVERSAL);
        CardView aliceWash = t.spawnHandCard(t.alice(), CARD_WASH);

        t.chooseAction(t.alice(), CARD_VAMPIRIC_DISEASE, t.alice(), aliceVd2);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceVamp);
        if (!t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t.alice());
        }
        t.chooseAction(t.bob(), CARD_SUDDEN_REVERSAL, t.bob(), bobSudden);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (!t.alice().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.bob(), StandardGameActions.PASS_CANCEL_PRIORITY, t.bob());
        }
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.usableActions(aliceWash, t.alice())).isNotEmpty();

        t.playMaster(t.alice(), aliceWash);
        t.passCancelWindow();
        assertThat(bobSudden.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceWash.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0)).isEqualTo(1);

        // Entering Bob's UNLOCK phase resets base MASTER_ACTIONS to 1 but must NOT consume or apply BONUS_MASTER_ACTIONS_NEXT_TURN
        t.bob().set(Attributes.MASTER_ACTIONS, 0);
        t.enterPhase(t.bob(), Phase.UNLOCK);
        assertThat(t.bob().optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0)).isEqualTo(1);
        assertThat(t.bob().masterActions()).isEqualTo(1);

        // Entering Bob's MASTER phase applies +1 bonus master action (1 -> 2) and clears the pending marker
        t.enterPhase(t.bob(), Phase.MASTER);
        assertThat(t.bob().masterActions()).isEqualTo(2);
        assertThat(t.bob().optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0)).isZero();
    }

    // =========================================================================
    // 19. 102152 Wasserschloss Anif, Austria (DEFECT)
    // =========================================================================

    @Test
    void wasserschlossAnifSurvivesZeroCountersMovesBloodToUncontrolledAndBurnsAsLocationAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView readyTremere = t.spawnVampire(t.alice(), VAMP_TREMERE_7, 5);
        CardView uncTremere = t.spawnUncontrolled(t.alice(), VAMP_TREMERE_4, 1);
        CardView bobMalk = t.spawnVampire(t.bob(), VAMP_MALKAVIAN_4, 4);
        CardView schloss = t.spawnHandCard(t.alice(), CARD_WASSERSCHLOSS);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), schloss);
        assertThat(schloss.region()).isEqualTo(Region.IN_PLAY);

        // Move 1 blood from ready Tremere to Wasserschloss
        t.playAction(t.alice(), StandardGameActions.WASSERSCHLOSS_ADD_BLOOD, t.alice(), schloss,
                Arg.of(Attributes.TARGET_MINION, readyTremere));
        assertThat(readyTremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(schloss.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Influence phase: move counters to uncontrolled Tremere -> Wasserschloss survives 0 counters!
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.playAction(t.alice(), StandardGameActions.WASSERSCHLOSS_TO_UNCONTROLLED, t.alice(), schloss,
                Arg.of(Attributes.TARGET_CARD, uncTremere));
        assertThat(uncTremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(schloss.region()).isEqualTo(Region.IN_PLAY);
        assertThat(schloss.optionalInteger(Attributes.COUNTERS, 0)).isZero();

        // Burn action sets burnsLocation(true), gives Malkavian +1 stealth, and burns via burnPermanentToAshHeap
        ActionDefinition burnDef = t.game().actionDefinitions().findById(StandardGameActions.WASSERSCHLOSS_BURN)
                .orElseThrow();
        assertThat(burnDef.burnsLocation()).isTrue();

        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.WASSERSCHLOSS_BURN, bobMalk, schloss);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(schloss.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 20. 102153 Waste Management Operation (DEFECT)
    // =========================================================================

    @Test
    void wasteManagementExcludesCryptCardsReturnsToBottomAndDrawsImmediatelyOnEmptyLibrary() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_BRUJAH_ANTI_4, 4);
        CardView wmo = t.spawnHandCard(t.alice(), CARD_WASTE_MANAGEMENT);
        CardView cryptInAsh = t.spawnAshHeapCard(t.alice(), VAMP_VENTRUE_3);
        CardView libInAsh = t.spawnAshHeapCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        fillHand(t, t.alice());

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), wmo);
        CardView topLib = t.spawnLibraryCard(t.alice(), CARD_VULNERABILITY);
        fillHand(t, t.alice());

        // Discard phase: crypt cards excluded; library card returned to bottom of library (higher index)
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.WASTE_MANAGEMENT_RETURN, t.alice(), wmo);
        GameActionView ga = t.game().view().currentGameAction().orElseThrow();
        assertThat(currentEntityCandidates(ga)).containsExactly(libInAsh.id());
        assertThat(currentEntityCandidates(ga)).doesNotContain(cryptInAsh.id());

        t.provideArg(t.alice(), Attributes.TARGET_CARD, libInAsh);
        t.passCancelWindow();
        assertThat(wmo.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(libInAsh.region()).isEqualTo(Region.LIBRARY);
        assertThat(libInAsh.optionalInteger(Attributes.INDEX, 0))
                .isGreaterThan(topLib.optionalInteger(Attributes.INDEX, 0));

        // [ANK 20211201]: Empty library + hand below hand size -> immediate draw when card returned!
        wmo.set(Attributes.LOCKED, false);
        topLib.moveTo(Region.ASH_HEAP);
        libInAsh.moveTo(Region.ASH_HEAP);
        t.alice().hand().getFirst().moveTo(Region.ASH_HEAP); // hand is now 6 < 7
        t.alice().reconcile();
        assertThat(t.alice().library()).isEmpty();
        int handBefore = t.alice().hand().size();

        t.playAction(t.alice(), StandardGameActions.WASTE_MANAGEMENT_RETURN, t.alice(), wmo,
                Arg.of(Attributes.TARGET_CARD, libInAsh));
        assertThat(libInAsh.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().hand().size()).isEqualTo(handBefore + 1);
    }

    // =========================================================================
    // 21. 102155 Watchtower: Chosen are Called & 102156 Four Ride Forth (DEFECT)
    // =========================================================================

    @Test
    void watchtowersDrawOnEmptyLibraryDiscardDownAndBurnPreviousWatchtowerOnEnterPlay() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_SERAPH_7, 6);
        CardView bhLocked = t.spawnVampire(t.alice(), VAMP_BLACK_HAND_8, 6);
        bhLocked.set(Attributes.LOCKED, true);
        CardView wtChosen = t.spawnHandCard(t.alice(), CARD_WT_CHOSEN);
        CardView wtFour = t.spawnHandCard(t.alice(), CARD_WT_FOUR_RIDE);

        // Play Chosen are Called
        t.enterMasterPhase(t.alice(), 3);
        t.playMaster(t.alice(), wtChosen);
        assertThat(wtChosen.region()).isEqualTo(Region.IN_PLAY);

        // :draw3 usable even on empty library ([LSJ 20060620]) and forces discard down if over hand size
        assertThat(t.alice().library()).isEmpty();
        for (int i = 0; i < 8; i++) {
            t.spawnHandCard(t.alice(), CARD_VAMPIRIC_DISEASE);
        }
        assertThat(isActionUsable(t, "102155:draw3", wtChosen, t.alice())).isTrue();
        t.playAction(t.alice(), "102155:draw3", t.alice(), wtChosen);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.discardDownToHandSize(t.alice(), wtFour);
        assertThat(t.alice().hand().size()).isEqualTo(t.alice().effectiveHandSize());

        // Playing a second Watchtower burns the first Watchtower to ash heap
        t.playMaster(t.alice(), wtFour);
        assertThat(wtFour.region()).isEqualTo(Region.IN_PLAY);
        assertThat(wtChosen.region()).isEqualTo(Region.ASH_HEAP);

        // Watchtower: Four Ride Forth unlocks a locked ready Black Hand vampire during Discard phase
        t.enterDiscardPhase(t.alice());
        t.playAction(t.alice(), "102156:unlock_bh", t.alice(), wtFour,
                Arg.of(Attributes.TARGET_MINION, bhLocked));
        assertThat(wtFour.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bhLocked.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    // =========================================================================
    // 22. 102158 Watchtower: The Wolves Feed (STUB)
    // =========================================================================

    @Test
    void watchtowerTheWolvesFeedGrantsStealthAnd2RStrikeCancelsGehennaAndPromptsUpkeep() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView seraph = t.spawnVampire(t.alice(), VAMP_SERAPH_7, 6); // Black Hand + Seraph
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView wtWolves = t.spawnHandCard(t.alice(), CARD_WT_WOLVES_FEED);

        // Unplayable without a Gehenna card in play
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.usableActions(wtWolves, t.alice())).isEmpty();

        // With 1 Gehenna in play + ready Seraph -> playable
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA_EVENT_1);
        assertThat(t.usableActions(wtWolves, t.alice())).isNotEmpty();
        t.playMaster(t.alice(), wtWolves);
        assertThat(wtWolves.region()).isEqualTo(Region.IN_PLAY);

        // Grants Black Hand vampire +1 stealth and optional 2R strike
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), seraph);
        assertThat(bleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.startCombatAtStep(seraph, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        combat.setRange(CombatRange.LONG);
        List<StrikeCandidate> seraphStrikes = combat.legalStrikeCandidates(seraph.id());
        assertThat(seraphStrikes).anyMatch(c -> c.kind() == StrikeKind.SPECIAL
                && MasterShard7StubHelpersWtoZ.WATCHTOWER_WOLVES_STRIKE_2R.equals(c.strikeDefinitionId()));
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, wtWolves,
                MasterShard7StubHelpersWtoZ.WATCHTOWER_WOLVES_STRIKE_2R);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 102158:cancel_gehenna locks a ready Black Hand vampire in CANCEL_WINDOW to cancel a Gehenna card (cost still paid)
        seraph.set(Attributes.LOCKED, false);
        CardView incomingGehenna = t.spawnHandCard(t.bob(), CARD_GEHENNA_EVENT_2);
        UUID parentGaId = t.openSyntheticCancelWindow(t.bob(), t.bob(), incomingGehenna,
                t.cards().byId(CARD_GEHENNA_EVENT_2).gameActionIds().getFirst(), t.alice());
        assertThat(isActionUsable(t, "102158:cancel_gehenna", wtWolves, t.alice())).isTrue();
        t.playAction(t.alice(), "102158:cancel_gehenna", t.alice(), wtWolves,
                Arg.of(Attributes.TARGET_MINION, seraph));
        assertThat(seraph.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(incomingGehenna.region()).isNotEqualTo(Region.IN_PLAY);
        if (t.game().hasView(parentGaId)) {
            assertThat(t.game().getView(parentGaId).optionalBoolean(Attributes.COST_STILL_PAID, false)).isTrue();
        }

        // Unlock-phase upkeep: with 2 Gehennas in play, PAY burns 2 pool; next unlock, BURN burns Watchtower
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA_EVENT_2);
        int poolBeforeUpkeep = t.alice().pool();
        t.advanceToNextUnlock(t.alice());
        GameActionView upkeep1 = t.game().view().currentGameAction().orElseThrow();
        assertThat(upkeep1.definition().id()).isEqualTo("102158:upkeep");
        t.provideArg(t.alice(), Attributes.OPTION, "PAY");
        assertThat(t.alice().pool()).isEqualTo(poolBeforeUpkeep - 2);
        assertThat(wtWolves.region()).isEqualTo(Region.IN_PLAY);

        t.advanceToNextUnlock(t.alice());
        GameActionView upkeep2 = t.game().view().currentGameAction().orElseThrow();
        assertThat(upkeep2.definition().id()).isEqualTo("102158:upkeep");
        t.provideArg(t.alice(), Attributes.OPTION, "BURN");
        assertThat(wtWolves.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 23. 102166 Week of Nightmares (DEFECT)
    // =========================================================================

    @Test
    void weekOfNightmaresTracksCancelOncePerGameHuntsZeroBloodAndHuntAmountAndResolvesDepletion() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ravnosA = t.spawnVampire(t.alice(), VAMP_RAVNOS_8, 3);
        CardView ravnosB = t.spawnVampire(t.bob(), VAMP_RAVNOS_5, 0);
        CardView won1 = t.spawnHandCard(t.alice(), CARD_WEEK_OF_NIGHTMARES);
        CardView won2 = t.spawnHandCard(t.alice(), CARD_WEEK_OF_NIGHTMARES);
        CardView bobSudden = t.spawnHandCard(t.bob(), CARD_SUDDEN_REVERSAL);

        // Canceled Week of Nightmares still marks WEEK_OF_NIGHTMARES_PLAYED ([RBK cancel-a-card])
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.enterMasterPhase(t.alice(), 2);
        t.chooseAction(t.alice(), CARD_WEEK_OF_NIGHTMARES, t.alice(), won1);
        if (!t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t.alice());
        }
        t.playFirstUsableAction(t.bob(), t.bob(), bobSudden);
        assertThat(won1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().optionalBoolean(Attributes.WEEK_OF_NIGHTMARES_PLAYED, false)).isTrue();
        assertThat(t.usableActions(won2, t.alice())).isEmpty();

        // Reset flag and play Week of Nightmares into play
        t.game().view().set(Attributes.WEEK_OF_NIGHTMARES_PLAYED, false);
        t.playMaster(t.alice(), won2);
        assertThat(won2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(won2.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0)).isEqualTo(10);

        // :hunt allows targeting 0-blood Ravnos ([LSJ 20050720-2]) and is once per turn per Ravnos
        t.enterMinionPhase(t.alice());
        assertThat(isActionUsable(t, "102166:hunt", won2, ravnosA)).isTrue();
        t.playAction(t.alice(), "102166:hunt", ravnosA, won2,
                Arg.of(Attributes.TARGET_MINION, ravnosB));
        t.resolveCurrentActionUnblocked();
        assertThat(ravnosA.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 0 stolen from 0-blood target
        ravnosA.set(Attributes.LOCKED, false);
        assertThat(isActionUsable(t, "102166:hunt", won2, ravnosA)).isFalse(); // once per turn

        // Respects huntAmount() ([RTR 20180511]): +1 hunt steals 2 blood on next turn
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        ravnosB.set(Attributes.BLOOD, 4);
        ravnosA.set(Attributes.HUNT_AMOUNT, 2);
        t.playAction(t.alice(), "102166:hunt", ravnosA, won2,
                Arg.of(Attributes.TARGET_MINION, ravnosB));
        t.resolveCurrentActionUnblocked();
        assertThat(ravnosA.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(ravnosB.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Depletion on :move_counter burns blood or burns Ravnos, clears all counters, and burns Week of Nightmares
        won2.set(Attributes.NIGHTMARE_COUNTERS, 1);
        ravnosA.set(Attributes.NIGHTMARE_COUNTERS, 2); // has 5 blood -> burns 2 blood (leaves 3)
        ravnosB.set(Attributes.NIGHTMARE_COUNTERS, 2); // gets +1 -> 3 counters > 2 blood -> burns ravnosB!
        t.advanceToNextUnlock(t.alice());
        t.playAction(t.alice(), "102166:move_counter", t.alice(), won2,
                Arg.of(Attributes.TARGET_MINION, ravnosB));

        assertThat(won2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ravnosA.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(ravnosA.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0)).isZero();
        assertThat(ravnosB.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 24. 102167 Weeping Stone (DEFECT)
    // =========================================================================

    @Test
    void weepingStoneBurnRequiresBanuHaqimAndCostsOnePoolViaCostCalculator() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceBh = t.spawnVampire(t.alice(), VAMP_BLACK_HAND_8, 3);
        CardView bobBanu = t.spawnVampire(t.bob(), VAMP_BANU_HAQIM_4, 4);
        CardView bobVentrue = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView stone = t.spawnHandCard(t.alice(), CARD_WEEPING_STONE);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), stone);
        assertThat(stone.region()).isEqualTo(Region.IN_PLAY);

        // Unlock phase :use gives 1 blood to controlled ready Black Hand vampire
        t.advanceToNextUnlock(t.alice());
        t.playAction(t.alice(), StandardGameActions.WEEPING_STONE_GAIN_BLOOD, t.alice(), stone,
                Arg.of(Attributes.TARGET_MINION, aliceBh));
        assertThat(aliceBh.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // :burn requires Banu Haqim, sets burnsLocation(true), costs 1 pool (unusable at 0 pool)
        ActionDefinition burnDef = t.game().actionDefinitions().findById(StandardGameActions.WEEPING_STONE_BURN)
                .orElseThrow();
        assertThat(burnDef.burnsLocation()).isTrue();

        t.enterMinionPhase(t.bob());
        assertThat(isActionUsable(t, StandardGameActions.WEEPING_STONE_BURN, stone, bobVentrue)).isFalse();
        t.bob().set(Attributes.POOL, 0);
        assertThat(isActionUsable(t, StandardGameActions.WEEPING_STONE_BURN, stone, bobBanu)).isFalse();

        t.bob().set(Attributes.POOL, 5);
        assertThat(isActionUsable(t, StandardGameActions.WEEPING_STONE_BURN, stone, bobBanu)).isTrue();
        t.playAction(t.bob(), StandardGameActions.WEEPING_STONE_BURN, bobBanu, stone);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(4);
        assertThat(stone.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 25. 102176 Whispers of the Nictuku (STUB)
    // =========================================================================

    @Test
    void whispersOfTheNictukuTaxesNosferatuUnlockAndIsBurnableInInfluencePhase() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nosRich = t.spawnVampire(t.alice(), VAMP_NOSFERATU_5, 2);
        CardView nosEmpty = t.spawnVampire(t.alice(), VAMP_NOSFERATU_7, 0);
        CardView ventrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 2);
        nosRich.set(Attributes.LOCKED, true);
        nosEmpty.set(Attributes.LOCKED, true);
        ventrue.set(Attributes.LOCKED, true);
        CardView whispers = t.spawnHandCard(t.bob(), CARD_WHISPERS_NICTUKU);

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), whispers);
        assertThat(whispers.region()).isEqualTo(Region.IN_PLAY);

        // Unlock phase: Nosferatu with blood pays +1 blood to unlock; 0-blood Nosferatu stays locked; non-Nosferatu free
        t.advanceToNextUnlock(t.alice());
        assertThat(nosRich.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(nosRich.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(nosEmpty.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ventrue.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ventrue.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Influence phase: any Methuselah can burn Whispers for 1 pool + 4 transfers
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 3);
        assertThat(isActionUsable(t, "102176:burn", whispers, t.alice())).isFalse();

        t.alice().set(Attributes.TRANSFERS, 4);
        int poolBefore = t.alice().pool();
        assertThat(isActionUsable(t, "102176:burn", whispers, t.alice())).isTrue();
        t.playAction(t.alice(), "102176:burn", t.alice(), whispers);
        assertThat(whispers.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(t.alice().transfers()).isZero();
    }

    // =========================================================================
    // 26. 102180 Wider View (DEFECT)
    // =========================================================================

    @Test
    void widerViewDrawsCryptFirstThenMandatesRemovingUncontrolledAndBurnsForPool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView existingUnc = t.spawnUncontrolled(t.alice(), VAMP_VENTRUE_6, 0);
        CardView drawnCrypt = t.spawnCryptCard(t.alice(), VAMP_VENTRUE_3);
        CardView wv = t.spawnHandCard(t.alice(), CARD_WIDER_VIEW);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), wv);
        assertThat(wv.region()).isEqualTo(Region.IN_PLAY);

        // Influence phase :cycle_crypt draws crypt card FIRST, then opens mandatory 102180:remove_uncontrolled
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 5);
        t.playAction(t.alice(), StandardGameActions.WIDER_VIEW_CYCLE_CRYPT, t.alice(), wv);
        assertThat(drawnCrypt.region()).isEqualTo(Region.UNCONTROLLED);

        GameActionView removePrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(removePrompt.definition().id()).isEqualTo(MasterLocationActions.WIDER_VIEW_REMOVE_UNCONTROLLED);
        assertThat(currentEntityCandidates(removePrompt)).contains(existingUnc.id(), drawnCrypt.id());

        // Remove the newly drawn crypt card from the game
        t.provideArg(t.alice(), Attributes.TARGET_CARD, drawnCrypt);
        assertThat(drawnCrypt.region()).isEqualTo(Region.REMOVED);
        assertThat(existingUnc.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(t.alice().transfers()).isEqualTo(4);

        // :burn_for_pool spends 4 transfers, gains 2 pool, and burns Wider View to ash heap
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), StandardGameActions.WIDER_VIEW_BURN_FOR_POOL, t.alice(), wv);
        assertThat(t.alice().transfers()).isZero();
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 2);
        assertThat(wv.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 27. 102189 WMRH Talk Radio (DEFECT)
    // =========================================================================

    @Test
    void wmrhTalkRadioGrantsCrossPlayerInterceptOnControllerImpulseAndBurnsPoolOnlyIfBlockerFails() {
        // Case A: blocker does NOT block after cross-player WMRH -> Carol burns 1 pool ([ANK 20200607] [ANK 20230319])
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_6, 5);
        aliceVamp.set(Attributes.STEALTH, 2); // stealth 2 > intercept 1 -> Bob will fail to block
        CardView bobBlocker = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_3, 4);
        CardView carolWmrh = t1.attachInPlayCard(t1.carol(), t1.carol(), CARD_WMRH_TALK_RADIO);

        t1.enterMinionPhase(t1.alice());
        ActionView bleed1 = t1.declareBleed(t1.alice(), aliceVamp);
        t1.passActionImpulse(t1.alice());
        t1.declareBlock(t1.bob(), bobBlocker);
        // Impulse is not on Carol yet -> Carol cannot hijack Bob's impulse ([ANK 20200607])
        assertThat(isActionUsable(t1, MasterLocationActions.WMRH_INTERCEPT_OTHER, carolWmrh, t1.carol())).isFalse();
        bleed1.set(Attributes.IMPULSE_PLAYER, t1.carol().id());
        t1.game().reconcile();

        int carolPoolBefore1 = t1.carol().pool();
        assertThat(isActionUsable(t1, MasterLocationActions.WMRH_INTERCEPT_OTHER, carolWmrh, t1.carol())).isTrue();
        t1.playAction(t1.carol(), MasterLocationActions.WMRH_INTERCEPT_OTHER, t1.carol(), carolWmrh);
        assertThat(carolWmrh.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed1.intercept()).isEqualTo(1);

        // Bob ceases block, action resolves unblocked -> Carol loses 1 pool
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.carol().pool()).isEqualTo(carolPoolBefore1 - 1);

        // Case B: blocker DOES block after cross-player WMRH -> Carol does NOT burn pool
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView aliceVamp2 = t2.spawnVampire(t2.alice(), VAMP_VENTRUE_6, 5);
        aliceVamp2.set(Attributes.STEALTH, 1); // stealth 1 == intercept 1 -> Bob blocks!
        CardView bobBlocker2 = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_3, 4);
        CardView carolWmrh2 = t2.attachInPlayCard(t2.carol(), t2.carol(), CARD_WMRH_TALK_RADIO);

        t2.enterMinionPhase(t2.alice());
        ActionView bleed2 = t2.declareBleed(t2.alice(), aliceVamp2);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), bobBlocker2);
        bleed2.set(Attributes.IMPULSE_PLAYER, t2.carol().id());
        t2.game().reconcile();

        int carolPoolBefore2 = t2.carol().pool();
        t2.playAction(t2.carol(), MasterLocationActions.WMRH_INTERCEPT_OTHER, t2.carol(), carolWmrh2);
        t2.passAllActionImpulse(); // combat opens!
        t2.resolveHandStrikeCombat();
        assertThat(t2.carol().pool()).isEqualTo(carolPoolBefore2);
    }

    // =========================================================================
    // 28. 102198 XTC-Laced Blood (STUB)
    // =========================================================================

    @Test
    void xtcLacedBloodRequiresPositiveHuntGainForcesMandatoryHuntAtFullCapacityAndIsBurnable() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 2); // cap 3
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView xtc = t.spawnHandCard(t.bob(), CARD_XTC_LACED_BLOOD);

        // 0-blood hunt (diseased vampire) does NOT open XTC-Laced Blood window ([LSJ 20050720-2])
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        aliceVamp.set(Attributes.DISEASE_COUNTERS, 1);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, aliceVamp, null);
        t.resolveCurrentActionUnblocked();
        assertThat(t.usableActions(xtc, t.bob())).isEmpty();

        // Successful hunt (>= 1 blood gained) opens XTC-Laced Blood window
        aliceVamp.set(Attributes.DISEASE_COUNTERS, (String) null);
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, aliceVamp, null);
        t.resolveCurrentActionUnblocked();
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // now at full capacity (3)
        assertThat(t.usableActions(xtc, t.bob())).isNotEmpty();

        // Bob plays XTC-Laced Blood out of turn -> attaches to Alice's vampire
        t.playMaster(t.bob(), xtc);
        assertThat(xtc.region()).isEqualTo(Region.IN_PLAY);
        assertThat(xtc.attachedToId()).contains(aliceVamp.id());

        // Next turn at full capacity: mandatory hunt forbids bleed, allows HUNT
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        assertThat(ActionModifier.actionDefinitionProhibitionReason(
                t.game(), aliceVamp, StandardGameActions.BLEED)).isPresent();
        assertThat(ActionModifier.actionDefinitionProhibitionReason(
                t.game(), aliceVamp, StandardGameActions.HUNT)).isEmpty();

        // Any ready unlocked vampire can burn XTC-Laced Blood as a +1 stealth (D) action
        // (directed when targeting Bob's XTC-Laced Blood by Alice's vampire)
        CardView aliceBurner = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102198:burn", aliceBurner, xtc);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(xtc.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 29. 102199 Yawp Court (DEFECT)
    // =========================================================================

    @Test
    void yawpCourtPaysPoliticalCostFirstDealsPreventableDamageAndBlocksReferendumAfterMidCombatTorpor() {
        // Part 1: Political cost paid BEFORE Yawp Court locks ([LSJ 20080201]) & preventable environmental damage ([RTR 19970630])
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceCaller = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_VENTRUE_ANTI_4, 4); // Sabbat with [for]
        t.attachInPlayCard(t.bob(), t.bob(), CARD_YAWP_COURT);
        CardView brink = t.spawnHandCard(t.alice(), CARD_BRINKSMANSHIP); // 1 pool cost
        CardView rolling = t.spawnHandCard(t.bob(), CARD_ROLLING_PUNCHES); // prevents 1 environmental damage

        t.enterMinionPhase(t.alice());
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), CARD_BRINKSMANSHIP, aliceCaller, brink);
        t.resolveCurrentActionUnblocked();

        // Political action's 1 pool cost is ALREADY paid before Yawp Court responds!
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        GameActionView yawpPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(yawpPrompt.definition().id()).isEqualTo(StandardGameActions.YAWP_COURT_INTERCEPT);

        // Bob locks Yawp Court + bobSabbat to enter combat
        t.provideArg(t.bob(), Attributes.TARGET_MINION, bobSabbat);
        assertThat(t.currentCombat()).isNotNull();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        // Advance through END_OF_ROUND / PRESS to Yawp Court's end-of-combat DAMAGE_RESOLUTION
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);

        DamagePacket pkt = t.damagePacketFor(bobSabbat);
        assertThat(pkt.sourceKind()).isEqualTo(DamageSourceKind.CARD);
        assertThat(pkt.sourceCardId()).isEqualTo(CARD_YAWP_COURT);
        assertThat(pkt.initialAmount()).isEqualTo(2);
        assertThat(pkt.unpreventable()).isFalse();
        assertThat(pkt.isEnvironmental()).isTrue();

        // Bob plays Rolling with the Punches ([for]) to prevent 1 of the 2 environmental damage
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), rolling, 0, bobSabbat);
        t.preventDamage(t.bob(), pkt.packetId(),
                t.findCombatEffectByCard(bobSabbat, CARD_ROLLING_PUNCHES).id(), "prevent", 1);
        t.finishCombat();
        assertThat(bobSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 4 - 1 = 3!
        assertThat(t.game().view().currentReferendum()).isPresent();

        // Part 2: Rescuing acting vampire from torpor mid-combat still prevents referendum ([LSJ 20090325-1])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceNos = t2.spawnVampire(t2.alice(), VAMP_NOSFERATU_5, 5);
        CardView bobSabbat2 = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_ANTI_4, 4);
        t2.attachInPlayCard(t2.bob(), t2.bob(), CARD_YAWP_COURT);
        CardView aliceWarsaw = t2.attachInPlayCard(t2.alice(), t2.alice(), CARD_WARSAW_STATION);
        CardView brink2 = t2.spawnHandCard(t2.alice(), CARD_BRINKSMANSHIP);

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_BRINKSMANSHIP, aliceNos, brink2);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.bob(), Attributes.TARGET_MINION, bobSabbat2);

        // Send acting vampire to torpor during combat, then rescue back to READY via Warsaw Station
        t2.pushAndHandle(Events.changeMinionRegion(aliceNos.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t2.playAction(t2.alice(), "102149:rescue_torpor", t2.alice(), aliceWarsaw,
                Arg.of(Attributes.TARGET_MINION, aliceNos));
        assertThat(aliceNos.region()).isEqualTo(Region.READY);
        t2.resolveHandStrikeCombat();

        // Referendum does NOT occur because ACTOR_LEFT_READY_DURING_ACTION was recorded
        assertThat(t2.game().view().currentReferendum()).isEmpty();
    }

    // =========================================================================
    // 30. 102201 Yoruba Shrine (DEFECT)
    // =========================================================================

    @Test
    void yorubaShrineGivesNonActingControllerImpulseAtAnnouncementAndFailsActionUnlockingActor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobBanu = t.spawnVampire(t.bob(), VAMP_BANU_HAQIM_4, 4);
        CardView shrine = t.spawnHandCard(t.bob(), CARD_YORUBA_SHRINE);
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), shrine);
        assertThat(shrine.region()).isEqualTo(Region.IN_PLAY);

        // Alice announces directed Bum's Rush targeting Bob's ready Banu Haqim
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_BUMS_RUSH, aliceVamp, bumsRush,
                Arg.of(Attributes.TARGET_MINION, bobBanu));
        ActionView action = t.currentAction();
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);

        // Passing Alice's impulse hands impulse to Bob in AS_THE_ACTION_IS_ANNOUNCED ([ANK 20190425])
        t.passActionImpulse(t.alice());
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(action.impulsePlayerId()).contains(t.bob().id());
        assertThat(isActionUsable(t, "102201:fail_action", shrine, t.bob())).isTrue();

        t.playAction(t.bob(), "102201:fail_action", t.bob(), shrine);
        assertThat(shrine.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    // =========================================================================
    // 31. 102207 Zillah's Valley (DEFECT)
    // =========================================================================

    @Test
    void zillahsValleyAddsFourBloodToUncontrolledCapEightOrMoreVampireAndCostsFivePool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView uncCap8 = t.spawnUncontrolled(t.alice(), VAMP_VENTRUE_PRINCE_8, 1);
        CardView uncCap3 = t.spawnUncontrolled(t.alice(), VAMP_VENTRUE_3, 1);
        CardView zillah = t.spawnHandCard(t.alice(), CARD_ZILLAHS_VALLEY);

        t.enterMasterPhase(t.alice(), 1);
        t.alice().set(Attributes.POOL, 4);
        assertThat(t.usableActions(zillah, t.alice())).isEmpty();

        t.alice().set(Attributes.POOL, 10);
        t.chooseAction(t.alice(), CARD_ZILLAHS_VALLEY, t.alice(), zillah);
        GameActionView ga = t.game().view().currentGameAction().orElseThrow();
        assertThat(currentEntityCandidates(ga)).containsExactly(uncCap8.id());
        assertThat(currentEntityCandidates(ga)).doesNotContain(uncCap3.id());

        t.provideArg(t.alice(), Attributes.TARGET_CARD, uncCap8);
        t.passCancelWindow();
        assertThat(uncCap8.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(t.alice().pool()).isEqualTo(5);
        assertThat(zillah.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 32. 102211 Zoning Board (STUB)
    // =========================================================================

    @Test
    void zoningBoardBouncesChosenOpponentLocationForPoolAndSupportsBurnReferendumWithLockVote() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 6); // Prince (2 votes)
        CardView bobLoc = t.attachInPlayCard(t.bob(), t.bob(), CARD_WARZONE_HG); // printed pool cost 2
        CardView zb = t.spawnHandCard(t.alice(), CARD_ZONING_BOARD);

        // Alice plays Zoning Board and chooses Bob's location in Master phase
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), zb);
        assertThat(zb.region()).isEqualTo(Region.IN_PLAY);

        t.playAction(t.alice(), "102211:choose_location", t.alice(), zb,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        assertThat(zb.optionalId(Attributes.ZONING_BOARD_TARGET)).contains(bobLoc.id());

        // Minion phase: directed bounce action shuffles location into owner's library and grants printed pool cost
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "102211:bounce_location", aliceVamp, zb);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();

        assertThat(bobLoc.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 2);

        // Separate +1 stealth political action burns Zoning Board; Alice can lock Zoning Board for 1 vote ([LSJ 20100909])
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "102211:burn_referendum", bobPrince, zb);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        // Bob passes impulse to Alice so Alice locks Zoning Board to cast 1 vote AGAINST
        t.passReferendumImpulse(t.bob());
        assertThat(ref.impulsePlayerId()).contains(t.alice().id());
        assertThat(isActionUsable(t, "102211:lock_vote", zb, t.alice())).isTrue();
        t.playAction(t.alice(), "102211:lock_vote", t.alice(), zb,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.AGAINST.name()));
        assertThat(zb.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.castVotesAgainst()).isEqualTo(1);

        // Bob casts 2 votes FOR with Prince -> referendum passes -> Zoning Board burns to ash heap
        t.resolveReferendum(t.bob(), bobPrince, VoteSide.FOR, 2);
        assertThat(zb.region()).isEqualTo(Region.ASH_HEAP);
    }
}
