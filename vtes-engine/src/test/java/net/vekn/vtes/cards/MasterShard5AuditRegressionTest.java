package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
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
 * Regression test suite for the 8-point VTES rules audit of Masters Shard 5
 * ({@code MasterCardsPtoR.java}: {@code 101344 Palace Hunting Ground} through
 * {@code 101654 Rötschreck}, 86 cards), covering all 28 newly implemented stubs,
 * Pass 5A/5B engine remediations, and official rulings.
 */
class MasterShard5AuditRegressionTest {

    // Verified KRCG crypt card IDs (.cache/vtes.json)
    private static final String VAMP_VENTRUE_6 = "200040";             // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_VENTRUE_3 = "201539";             // Brock Sterling (Camarilla Ventrue, cap 3)
    private static final String VAMP_VENTRUE_PRINCE_8 = "201529";      // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_GURUHI_7 = "200130";              // Aren, Priest of Eshu (Laibon Guruhi, cap 7)
    private static final String VAMP_GURUHI_6 = "200176";              // Batsheva (Laibon Guruhi, cap 6)
    private static final String VAMP_CAITIFF_1 = "200018";             // Afifa, The Herald (Camarilla Caitiff, cap 1)
    private static final String VAMP_CAITIFF_1B = "200048";            // Alex Wilkins (Camarilla Caitiff, cap 1)
    private static final String VAMP_DAUGHTER_5 = "200091";            // Angela Preston (Camarilla Daughter, cap 5)
    private static final String VAMP_TOREADOR_ANTI_5 = "200067";       // Amber (Sabbat Toreador antitribu, cap 5)
    private static final String VAMP_RAVNOS_2 = "200015";              // Adri, The Seeker (Independent Ravnos, cap 2)
    private static final String VAMP_RAVNOS_8 = "200050";              // Alexis Sorokin (Independent Ravnos, cap 8)
    private static final String VAMP_BANU_HAQIM_5 = "200004";          // Abd al-Rashid (Independent Banu Haqim, cap 5, QUI)
    private static final String VAMP_BANU_HAQIM_7 = "200007";          // Abid bin Haji (Camarilla Banu Haqim, cap 7, AUS/QUI)
    private static final String VAMP_INFERNAL_BAALI = "200154";        // Azaneal (Independent Baali, cap 7, Infernal)
    private static final String VAMP_BAALI_6 = "200136";               // Arishat (Independent Baali, cap 6)
    private static final String VAMP_SALUBRI_SCARCE_6 = "200206";      // Blanche Hill (Independent Salubri, cap 6, OBE, Scarce)
    private static final String VAMP_SABBAT_CAP4 = "200002";           // Aaron Bathurst (Sabbat Nosferatu anti, cap 4)
    private static final String VAMP_SABBAT_CAP9 = "201734";           // Abderrahim (Sabbat Lasombra, cap 9)
    private static final String VAMP_SABBAT_ARCHBISHOP = "200017";     // Aeron (Sabbat Nosferatu anti Archbishop, cap 9)
    private static final String VAMP_LASOMBRA_2 = "200003";            // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_ANARCH_1 = "200076";              // Anarch Convert (Anarch Caitiff, cap 1)
    private static final String VAMP_ANARCH_7 = "200039";              // Alabástrom (Anarch Gargoyle, cap 7)
    private static final String VAMP_ISHTARRI_6 = "200023";            // Agru Kabera (Laibon Ishtarri, cap 6)
    private static final String VAMP_GIOVANNI_6 = "200010";            // Accorri Giovanni (Independent Giovanni, cap 6)
    private static final String VAMP_HECATA_6 = "201737";              // Aitana, The Unholy (Sabbat Hecata, cap 6, OBL)
    private static final String VAMP_MINISTRY_6 = "200029";            // Aisha (Independent Ministry, cap 6)
    private static final String VAMP_KIASYD_8 = "200127";              // The Arcadian (Sabbat Kiasyd, cap 8)
    private static final String VAMP_SAMEDI_4 = "200006";              // Abebe (Independent Samedi, cap 4)
    private static final String VAMP_INNATE_REGENT = "201270";         // Sha-Ennu (Sabbat Tzimisce Regent, cap 11)
    private static final String VAMP_BLACK_HAND = "200124";            // Appius Claudius Corvus (Sabbat Lasombra, Black Hand)
    private static final String VAMP_AUSPEX_4 = "200012";              // Adelaide Davis (Camarilla Malkavian, cap 4, aus)
    private static final String VAMP_POWER_INNER_1 = "201733";         // Aaradhya (Sabbat Ventrue Cardinal, Path: Power & Inner Voice)
    private static final String VAMP_POWER_INNER_2 = "201744";         // Concordia (Sabbat Ventrue Bishop, Path: Power & Inner Voice)
    private static final String VAMP_IMBUED_6 = "200102";              // Anna "Dictatrix11" Suljic (Imbued, Martyr, cap 6)

    // Verified KRCG library card IDs (.cache/vtes.json)
    private static final String CARD_AYE = "100120";                   // Aye (Master: trifle)
    private static final String CARD_BALEFUL_DOLL = "100127";          // Baleful Doll (Equipment, 1 blood)
    private static final String CARD_ASCENDANCE = "100104";            // Ascendance (Master)
    private static final String CARD_VILLEIN = "102121";               // Villein (Master: trifle)
    private static final String CARD_WASH = "102151";                  // Wash (Master: OOT cancel)
    private static final String CARD_CHARISMA = "100332";              // Charisma (Master: unique, -1 pool on ally recruit actions)
    private static final String CARD_CARLTON = "100298";               // Carlton Van Wyk (Ally: Mortal, 3L, 4 pool)
    private static final String CARD_CHANGELING = "100500";            // Dauntain Black Magician (Ally: Changeling, 4L)
    private static final String CARD_ZOMBIE = "102286";                // Aggressive Corpse (Ally: Zombie, 3L)
    private static final String CARD_RETAINER_1P = "100338";           // Childling Muse (Retainer, 1 pool)
    private static final String CARD_MAGNUM = "100001";                // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_CATACOMBS = "100306";             // Catacombs (Equipment, 1 blood)
    private static final String CARD_VENTRUE_HQ = "102109";            // Ventrue Headquarters (Master: unique location)
    private static final String CARD_PARK_HG = "101354";               // Park Hunting Ground (non-derivative HG)
    private static final String CARD_OBFUSCATE = "101310";             // Obfuscate (Master: Discipline)
    private static final String CARD_NO_CONFIDENCE = "101290";         // No Confidence (Master)
    private static final String CARD_KINDRED_SEGREGATION = "101053";   // Kindred Segregation (Political Action)
    private static final String CARD_DEFLECTION = "100518";            // Deflection (Reaction, [dom])
    private static final String CARD_ENHANCED_SENSES = "100644";       // Enhanced Senses (Reaction, [aus])
    private static final String CARD_CLAWS_OF_THE_DEAD = "100356";     // Claws of the Dead (Combat, [pro] agg hand strike)
    private static final String CARD_BLOOD_CLOTS = "100197";           // Blood Clots (Action, 1 blood, [qui])
    private static final String CARD_CLEANSING_RITUAL = "100357";      // Cleansing Ritual (Action, 1 blood, [obe]/[dom])
    private static final String CARD_ANARCH_ACTION = "102247";         // Break the Bonds (Action, Anarch)
    private static final String CARD_DIRECT_INTERVENTION = "100545";   // Direct Intervention (Master: OOT cancel)

    private static void passCancelPriority(CardTestHarness t, PlayerView player) {
        t.game().queue().push(Events.passCancelPriority(player.id()));
        t.game().handleAllEvents();
    }

    // =========================================================================
    // 1. Catalog & Traits (All 86 Shard 5 Master Cards)
    // =========================================================================

    @Test
    void all86MasterShard5CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard5Ids = List.of(
                // Part 1 (35)
                "101344", "102387", "101346", "101347", "101350", "101351", "101352", "101354",
                "101355", "101358", "101359", "101360", "101361", "101362", "101363", "101364",
                "101365", "101366", "101367", "101368", "101369", "101370", "101372", "101373",
                "101383", "101384", "101388", "101394", "101401", "101403", "101404", "101410",
                "101415", "101416", "101421",
                // Part 2 (35)
                "102366", "101424", "101430", "101431", "101432", "101433", "101434", "101435",
                "101436", "101437", "101438", "101439", "102301", "101440", "101441", "101442",
                "101443", "101444", "101445", "101480", "101487", "102334", "101497", "101498",
                "101500", "101502", "101504", "101520", "101385", "101534", "101536", "101548",
                "101552", "101553", "101562",
                // Part 3 (16)
                "101564", "101569", "101577", "101580", "101584", "101586", "101587", "101601",
                "101607", "102388", "101619", "101647", "101653", "101659", "101662", "101654");
        assertThat(shard5Ids).hasSize(86);

        for (String id : shard5Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Audited unique traits (including newly implemented unique stubs)
        for (String uniqueId : List.of(
                "101344", "102387", "101346", "101350", "101351", "101352", "101354", "101355",
                "101358", "101359", "101360", "101361", "101362", "101363", "101364", "101365",
                "101366", "101367", "101368", "101370", "101372", "101373", "101383", "101384",
                "101403", "101410", "101415", "101421", "101430", "101431", "101432", "101433",
                "101434", "101435", "101436", "101437", "101438", "101439", "102301", "101440",
                "101441", "101442", "101443", "101444", "101445", "101487", "102334", "101497",
                "101520", "101385", "101536", "101552", "101553", "101562", "101586", "101587",
                "101653", "101659", "101662")) {
            assertThat(t.cards().byId(uniqueId).isUnique()).as("Card %s unique", uniqueId).isTrue();
        }

        // Non-unique Poacher's Hunting Ground (101404) & non-location Political Seizure (101416)
        assertThat(t.cards().byId("101404").isUnique()).isFalse();
        assertThat(t.cards().byId("101404").isLocation()).isTrue();
        assertThat(t.cards().byId("101404").isHuntingGround()).isTrue();
        assertThat(t.cards().byId("101416").isLocation()).isFalse();

        // Locations
        for (String locId : List.of(
                "101344", "102387", "101350", "101352", "101354", "101355", "101383", "101404",
                "101410", "101415", "101421", "101431", "101432", "101433", "101434", "101435",
                "101436", "101437", "101438", "101439", "102301", "101440", "101441", "101442",
                "101443", "101444", "101445", "101385", "101536", "101552", "101553", "101653",
                "101659", "101662")) {
            assertThat(t.cards().byId(locId).isLocation()).as("Card %s location", locId).isTrue();
        }

        // Trifles, Archetypes, Path subtype, Discipline masters, OOT, Banned, Frenzy
        for (String trifleId : List.of("101487", "101564", "101647")) {
            assertThat(t.cards().byId(trifleId).isTrifle()).as("Card %s trifle", trifleId).isTrue();
        }
        assertThat(t.cards().byId("101388").isArchetype()).isTrue();
        assertThat(t.cards().byId("101564").isArchetype()).isTrue();
        assertThat(t.cards().byId("101369").hasSubtype("Path")).isTrue();
        assertThat(t.cards().byId("101372").hasSubtype("Path")).isTrue();
        for (String discId : List.of("101424", "101480", "101498", "101534")) {
            assertThat(t.cards().byId(discId).isDisciplineMaster()).as("Card %s discipline", discId).isTrue();
        }
        assertThat(t.cards().byId("101403").isBanned()).isTrue();
        assertThat(t.cards().byId("101654").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("101654").isFrenzy()).isTrue();
        assertThat(t.cards().byId("101504").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("101580").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("101584").hasSubtype("Out-of-turn")).isTrue();

        // Counter attributes, survivesZeroCounters, and burnsAtZeroBlood
        for (String counterId : List.of("101346", "101437", "101441", "101552", "101553", "101659")) {
            assertThat(t.cards().byId(counterId).get(Attributes.CARD_COUNTER_ATTRIBUTE))
                    .as("Card %s COUNTERS", counterId).isEqualTo(Attributes.COUNTERS);
        }
        for (String bloodCounterId : List.of("101431", "101432", "101434", "101438", "101440", "101444", "101502")) {
            assertThat(t.cards().byId(bloodCounterId).get(Attributes.CARD_COUNTER_ATTRIBUTE))
                    .as("Card %s BLOOD counters", bloodCounterId).isEqualTo(Attributes.BLOOD);
        }
        assertThat(t.cards().byId("101584").get(Attributes.CARD_COUNTER_ATTRIBUTE)).isEqualTo(Attributes.POOL);

        for (String survivesId : List.of("101437", "101441", "101552", "101659")) {
            assertThat(t.cards().byId(survivesId).get(Attributes.SURVIVES_ZERO_COUNTERS))
                    .as("Card %s survivesZeroCounters", survivesId).isEqualTo("true");
        }
        for (String burnsBloodId : List.of("101431", "101438", "101440", "101502")) {
            assertThat(t.cards().byId(burnsBloodId).get(Attributes.BURNS_AT_ZERO_BLOOD))
                    .as("Card %s burnsAtZeroBlood", burnsBloodId).isEqualTo("true");
        }
    }

    // =========================================================================
    // 2. P1 Stubs & Key Remediations (101344 – 101424)
    // =========================================================================

    @Test
    void palaceHuntingGroundRequiresActualBloodAndClanHuntingGroundsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView emptyGuruhi = t.spawnVampire(t.alice(), VAMP_GURUHI_7, 0);
        CardView bloodGuruhi = t.spawnVampire(t.alice(), VAMP_GURUHI_6, 1);
        CardView palace = t.spawnHandCard(t.alice(), "101344");
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_RAVNOS_2, 1);
        CardView lasombra = t.spawnVampire(t.alice(), VAMP_LASOMBRA_2, 1);
        CardView ishtarri = t.spawnVampire(t.alice(), VAMP_ISHTARRI_6, 1);
        CardView park = t.spawnHandCard(t.alice(), "101354");
        CardView political = t.spawnHandCard(t.alice(), "101415");
        CardView port = t.spawnHandCard(t.alice(), "101421");

        t.enterMasterPhase(t.alice(), 4);
        t.playMaster(t.alice(), palace);
        t.playMaster(t.alice(), park);
        t.playMaster(t.alice(), political);
        t.playMaster(t.alice(), port);

        // Unlock phase: Palace Hunting Ground uses hasBlood(1) so 0-blood Guruhi is excluded
        t.enterUnlockPhase(t.alice());
        String palaceActionId = palace.card().providedGameActionIds().getFirst();
        t.playAction(t.alice(), palaceActionId, t.alice(), palace, Arg.of(Attributes.TARGET_MINION, bloodGuruhi));
        assertThat(bloodGuruhi.blood()).isEqualTo(2);
        assertThat(emptyGuruhi.blood()).isZero();

        // Park, Political, and Port Hunting Grounds each grant 1 blood to a ready vampire
        t.playAction(t.alice(), park.card().providedGameActionIds().getFirst(),
                t.alice(), park, Arg.of(Attributes.TARGET_MINION, ravnos));
        t.playAction(t.alice(), political.card().providedGameActionIds().getFirst(),
                t.alice(), political, Arg.of(Attributes.TARGET_MINION, lasombra));
        t.playAction(t.alice(), port.card().providedGameActionIds().getFirst(),
                t.alice(), port, Arg.of(Attributes.TARGET_MINION, ishtarri));
        assertThat(ravnos.blood()).isEqualTo(2);
        assertThat(lasombra.blood()).isEqualTo(2);
        assertThat(ishtarri.blood()).isEqualTo(2);
    }

    @Test
    void palavraSagradaRequiresAnotherControlledCaitiffChecksImpulseAndResetsPasses() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caitiff1 = t.spawnVampire(t.alice(), VAMP_CAITIFF_1, 1);
        CardView caitiff2 = t.spawnVampire(t.alice(), VAMP_CAITIFF_1B, 1);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView palavra = t.spawnHandCard(t.alice(), "102387");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), palavra);
        assertThat(palavra.region()).isEqualTo(Region.IN_PLAY);

        // Caitiff 1 bleeds -> Caitiff 2 can lock for +1 stealth (Caitiff 1 cannot lock itself!)
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), caitiff1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        // Bob holds impulse first -> Alice cannot use Palavra Sagrada without impulse
        assertThat(t.game().gameActionDefinitions().byId("102387:support")
                .isUsable(t.game(), palavra, t.alice())).isFalse();

        // Bob passes impulse to Alice (consecutivePasses = 1) -> 102387:support locks another Caitiff for +1 stealth & resets passes!
        t.passActionImpulse(t.bob());
        assertThat(bleed.consecutivePasses()).isEqualTo(1);
        assertThat(t.game().gameActionDefinitions().byId("102387:support")
                .isUsable(t.game(), palavra, t.alice())).isTrue();
        t.playAction(t.alice(), "102387:support", t.alice(), palavra,
                Arg.of(Attributes.TARGET_MINION, caitiff2),
                Arg.of(Attributes.OPTION, "STEALTH"));
        assertThat(caitiff2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(bleed.consecutivePasses()).isZero();
        // Verify acting Caitiff alone cannot lock itself:
        assertThat(t.game().gameActionDefinitions().byId("102387:support")
                .isUsable(t.game(), palavra, t.alice())).isFalse();
    }

    @Test
    void pallaGrandeStoresCountersInCountersGrantsBleedAndBurnsAtZero() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torAnti = t.spawnVampire(t.alice(), VAMP_TOREADOR_ANTI_5, 4);
        CardView pg = t.spawnHandCard(t.alice(), "101346");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), pg);
        assertThat(pg.region()).isEqualTo(Region.IN_PLAY);
        assertThat(pg.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Global +1 bleed for Toreador antitribu
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), torAnti);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Discard phase ticks counters 3 -> 2 -> 1 -> 0 (burns at 0)
        t.enterDiscardPhase(t.alice());
        assertThat(pg.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        t.enterPhase(t.alice(), Phase.UNLOCK);
        t.enterDiscardPhase(t.alice());
        assertThat(pg.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        t.enterPhase(t.alice(), Phase.UNLOCK);
        t.enterDiscardPhase(t.alice());
        assertThat(pg.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void pallidDualModeLaibonAttachAndOutOfTurnInterceptWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView guruhi = t.spawnVampire(t.alice(), VAMP_GURUHI_7, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView pallid1 = t.spawnHandCard(t.alice(), "101347");
        CardView pallid2 = t.spawnHandCard(t.bob(), "101347");

        // Mode 1: Normal master attach to Laibon vampire (-1 stealth)
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), pallid1, Arg.of(Attributes.TARGET_MINION, guruhi));
        assertThat(pallid1.attachedToId()).contains(guruhi.id());
        assertThat(guruhi.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        // Attaching Aye ("100120") burns Pallid; Baleful Doll ("100127") does not!
        t.attachInPlayCard(t.alice(), guruhi, CARD_BALEFUL_DOLL);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(pallid1.region()).isEqualTo(Region.IN_PLAY);
        t.attachInPlayCard(t.alice(), guruhi, "100120");
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(pallid1.region()).isEqualTo(Region.ASH_HEAP);

        // Mode 2: Out-of-turn +1 intercept against vampire without Aye
        CardView guruhi2 = t.spawnVampire(t.alice(), VAMP_GURUHI_6, 5);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), guruhi2);
        bleed.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(t.game().gameActionDefinitions().byId("101347:intercept")
                .isUsable(t.game(), pallid2, t.bob())).isTrue();
        t.playAction(t.bob(), "101347:intercept", t.bob(), pallid2);
        assertThat(bleed.intercept()).isEqualTo(1);
        assertThat(pallid2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void papillonRejectsTwoNoConfidenceAndGrantsTwoBloodToTitledVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 3);
        CardView untitled = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 3);
        CardView papillon = t.spawnHandCard(t.alice(), "101350");

        // [LSJ 20080602]: 2 copies of No Confidence strip usable title -> cannot play Papillon
        CardView nc1 = t.attachInPlayCard(t.bob(), prince, CARD_NO_CONFIDENCE);
        CardView nc2 = t.attachInPlayCard(t.bob(), prince, CARD_NO_CONFIDENCE);
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.game().gameActionDefinitions().byId("101350")
                .isUsable(t.game(), papillon, t.alice())).isFalse();

        // Burn one No Confidence -> Prince can now play Papillon
        StandardGameActions.burnPermanentToAshHeap(t.game(), nc1);
        StandardGameActions.burnPermanentToAshHeap(t.game(), nc2);
        t.game().handleAllEvents();
        t.playMaster(t.alice(), papillon);
        assertThat(papillon.region()).isEqualTo(Region.IN_PLAY);

        // Unlock: Papillon grants 2 blood to titled vampire (untitled excluded)
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), papillon.card().providedGameActionIds().getFirst(),
                t.alice(), papillon, Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(prince.blood()).isEqualTo(5);
        assertThat(untitled.blood()).isEqualTo(3);
    }

    @Test
    void paragonAttachesToLastInfluenceReadyVentrueGrantsVoteAndBurnsYoungerBlockerBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView oldVentrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 6); // cap 8
        CardView youngVentrue = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);      // cap 3
        CardView paragon = t.spawnHandCard(t.alice(), "101351");

        // Simulate oldVentrue moved from uncontrolled to ready during Alice's last influence phase
        oldVentrue.set(Attributes.INFLUENCE_READY_PLAYER, t.alice().id());
        oldVentrue.set(Attributes.INFLUENCE_READY_TURN, 1);
        t.game().view().set(Attributes.ROUND, 2);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), paragon, Arg.of(Attributes.TARGET_MINION, oldVentrue));
        assertThat(paragon.attachedToId()).contains(oldVentrue.id());

        // +1 vote in referendum called by younger vampire (cap 3 < cap 8)
        CardView pol = t.spawnHandCard(t.bob(), CARD_KINDRED_SEGREGATION);
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), CARD_KINDRED_SEGREGATION, youngVentrue, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        // Prince (2) + Paragon (+1 vs younger caller) = 3 votes
        assertThat(ref.totalVotesForMinion(oldVentrue)).isEqualTo(3);
        t.resolveReferendum(t.alice(), oldVentrue, VoteSide.AGAINST, 3);

        // Younger blocker (cap 3 < cap 8) successfully blocks oldVentrue -> burns 1 blood before combat
        youngVentrue.set(Attributes.LOCKED, false);
        oldVentrue.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        int blockerBloodBefore = youngVentrue.blood();
        t.bleedAndBlock(t.alice(), oldVentrue, t.bob(), youngVentrue);
        assertThat(youngVentrue.blood()).isEqualTo(blockerBloodBefore - 1);
        t.resolveHandStrikeCombat();
    }

    @Test
    void parisOperaHouseAndTheParthenonWorkWithGuardsAndPassReset() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView daughter = t.spawnVampire(t.alice(), VAMP_DAUGHTER_5, 4);
        CardView otherVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 4);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 4);
        CardView opera = t.spawnHandCard(t.alice(), "101352");
        CardView parthenon = t.spawnHandCard(t.alice(), "101355");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), parthenon);
        assertThat(t.alice().masterActions()).isZero();
        // Parthenon locks for +1 master phase action
        t.playAction(t.alice(), StandardGameActions.PARTHENON_EXTRA_MASTER, t.alice(), parthenon);
        assertThat(parthenon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().masterActions()).isEqualTo(1);
        t.playMaster(t.alice(), opera);

        // Mode 1: Lock Paris Opera House for +1 stealth to acting Daughter of Cacophony during BLOCK_ATTEMPT
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), daughter);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("101352:stealth_daughter")
                .isUsable(t.game(), opera, t.alice())).isTrue();
        t.playAction(t.alice(), "101352:stealth_daughter", t.alice(), opera);
        assertThat(opera.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Mode 2 usability check: ready Daughter available during BLOCK_ATTEMPT for another minion
        opera.set(Attributes.LOCKED, false);
        daughter.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), otherVamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("101352:stealth_any")
                .isUsable(t.game(), opera, t.alice())).isTrue();
    }

    @Test
    void pathCostReductionMastersDiscountRequiredDisciplineAndDealOneDamageOnBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView banu = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM_5, 4); // Banu Haqim, [QUI]
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView pathOfBlood = t.spawnHandCard(t.alice(), "101358");
        CardView bloodClots = t.spawnHandCard(t.alice(), CARD_BLOOD_CLOTS); // 1 blood, [qui]

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), pathOfBlood);
        assertThat(pathOfBlood.region()).isEqualTo(Region.IN_PLAY);

        // CostModifier discounts [qui] action card from 1 blood -> 0 blood for Banu Haqim
        GameActionDefinition clotsDef = bloodClots.card().gameActions(t.game()).findFirst().orElseThrow();
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                t.game(), bloodClots.card(), bloodClots, GameActionType.ACTION,
                banu, t.alice(), null, 1, 0, 0, 0, 0, 0, clotsDef);
        assertThat(CardCostCalculator.effectiveCost(ctx).bloodCost()).isZero();

        // Directed burn action burns Path of Blood and deals 1 unpreventable damage to acting vampire
        t.enterMinionPhase(t.bob());
        int bobBloodBefore = bobVamp.blood();
        t.playAction(t.bob(), "101358:burn", bobVamp, pathOfBlood);
        t.resolveCurrentActionUnblocked();
        assertThat(pathOfBlood.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp.blood()).isEqualTo(bobBloodBefore - 1);
    }

    @Test
    void pathOfDeathAndTheSoulTriggersOnOpponentMinionBurnWithFailToFindBloodGain() {
        // Case 1: Opponent minion burned -> search Discipline master card + gain 1 blood
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_6, 3); // no Obfuscate
        CardView bobAlly = t1.spawnAlly(t1.bob(), CARD_CARLTON, 1);
        CardView obfLib = t1.spawnLibraryCard(t1.alice(), CARD_OBFUSCATE);
        CardView pathDeath = t1.spawnHandCard(t1.alice(), "101360");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), pathDeath);

        // Burn opponent's ally via burn() (dispatches CARD_BURNED) -> opens 101360:search prompt for Alice
        bobAlly.burn(Region.ASH_HEAP);
        t1.game().handleAllEvents();
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101360:search");

        t1.provideArg(t1.alice(), Attributes.OPTION, "USE");
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, obfLib);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, aliceVamp);
        t1.passCancelWindow();
        assertThat(pathDeath.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(obfLib.attachedToId()).contains(aliceVamp.id());
        assertThat(aliceVamp.blood()).isEqualTo(4);

        // Case 2 [LSJ 20031209]: Fail-to-find (empty TARGET_CARD) STILL grants 1 blood!
        pathDeath.set(Attributes.LOCKED, false);
        CardView bobAlly2 = t1.spawnAlly(t1.bob(), CARD_CARLTON, 1);
        bobAlly2.burn(Region.ASH_HEAP);
        t1.game().handleAllEvents();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101360:search");
        t1.provideArg(t1.alice(), Attributes.OPTION, "USE");
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, "");
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, aliceVamp);
        t1.passCancelWindow();
        assertThat(aliceVamp.blood()).isEqualTo(5);
    }

    @Test
    void pathOfEvilRevelationsUnlocksInfernalMinionsAndDamagesBurner() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView infernal = t.spawnVampire(t.alice(), VAMP_INFERNAL_BAALI, 5);
        infernal.set(Attributes.LOCKED, true);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView poer = t.spawnHandCard(t.alice(), "101361");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), poer);
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "101361:unlock_infernal", t.alice(), poer);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(infernal.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Directed burn inflicts 1 damage on acting vampire
        t.enterMinionPhase(t.bob());
        int bobBloodBefore = bobVamp.blood();
        t.playAction(t.bob(), "101361:burn", bobVamp, poer);
        t.resolveCurrentActionUnblocked();
        assertThat(poer.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp.blood()).isEqualTo(bobBloodBefore - 1);
    }

    @Test
    void thePathOfLilithPlacesTortureCounterOnCombatTorporBurnsPoolInUnlockAndCleansUp() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sabbat = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP9, 6); // non-Camarilla
        CardView bobVictim = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 0);   // 0 blood -> sent to torpor by 1 hand strike
        CardView lilith = t.spawnHandCard(t.alice(), "101363");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), lilith);

        // Combat torpor triggers 101363:torture prompt
        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), sabbat, t.bob(), bobVictim);
        t.resolveHandStrikeCombat();
        assertThat(bobVictim.region()).isEqualTo(Region.TORPOR);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101363:torture");
        t.provideArg(t.alice(), Attributes.OPTION, "YES");
        t.passCancelWindow();
        assertThat(lilith.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobVictim.optionalInteger(Attributes.TORTURE_COUNTERS, 0)).isEqualTo(1);

        // Alice's unlock phase: Bob controls a vampire with torture counters -> burns 1 pool
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.alice());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Burning The Path of Lilith via burnPermanentToAshHeap dispatches CARD_LEAVE_PLAY before leaving play -> removes torture counters!
        StandardGameActions.burnPermanentToAshHeap(t.game(), lilith);
        t.game().handleAllEvents();
        assertThat(bobVictim.optionalInteger(Attributes.TORTURE_COUNTERS, 0)).isZero();
    }

    @Test
    void thePathOfTearsRefundsScarcePoolDiscountsObeahAndExposesGlobalBurnAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView salubri = t.spawnUncontrolled(t.alice(), VAMP_SALUBRI_SCARCE_6, 6); // Scarce cap 6
        CardView bobMinion = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView tears = t.spawnHandCard(t.alice(), "101369");
        CardView cleansing = t.spawnHandCard(t.alice(), CARD_CLEANSING_RITUAL); // 1 blood, [obe]/[dom]

        // Already control another Salubri so Scarce penalty = 3 pool when moving salubri to ready
        t.spawnVampire(t.alice(), VAMP_SALUBRI_SCARCE_6, 6);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        // Simulate influence-out with 3 pool Scarce paid (no manual PRIORITY_PLAYER needed in INFLUENCE_PHASE!)
        salubri.moveTo(Region.READY);
        salubri.set(Attributes.LOCKED, false);
        t.game().view().set(Attributes.LAST_INFLUENCE_READY_VAMP, salubri.id());
        t.game().view().set(Attributes.INFLUENCE_SCARCE_PAID, 3);
        t.game().reconcile();

        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), tears);
        assertThat(tears.attachedToId()).contains(salubri.id());
        // Paid 1 pool cost, gained 3 pool Scarce refund -> net +2 pool
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 2);

        // [obe] blood discount: 1 -> 0
        GameActionDefinition obeahDef = cleansing.card().gameActions(t.game())
                .filter(d -> d.requiredDisciplines().stream().anyMatch(x -> x.equalsIgnoreCase("obe") || x.equalsIgnoreCase("Obeah")))
                .findFirst().orElseThrow();
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                t.game(), cleansing.card(), cleansing, GameActionType.ACTION,
                salubri, t.alice(), null, 1, 0, 0, 0, 0, 0, obeahDef);
        assertThat(CardCostCalculator.effectiveCost(ctx).bloodCost()).isZero();

        // Global attached burn action (101369:burn) is reachable by Bob's vampire!
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("101369:burn")
                .isUsable(t.game(), tears, bobMinion)).isTrue();
        t.playAction(t.bob(), "101369:burn", bobMinion, tears);
        t.resolveCurrentActionUnblocked();
        assertThat(tears.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void pathOfTheVoidGrantsStealthBleedDamagePromptAndBurnsOnDiablerie() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView host = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVictim = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        CardView bobReady = t.spawnVampire(t.bob(), VAMP_CAITIFF_1, 2);
        CardView voidPath = t.spawnHandCard(t.alice(), "101372");
        CardView handMaster = t.spawnHandCard(t.alice(), CARD_ASCENDANCE);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), voidPath, Arg.of(Attributes.TARGET_MINION, host));
        assertThat(voidPath.attachedToId()).contains(host.id());
        assertThat(host.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        assertThat(host.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();

        // Directed 1-damage action
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101372:damage", host, voidPath, Arg.of(Attributes.TARGET_MINION, bobReady));
        t.resolveCurrentActionUnblocked();
        assertThat(bobReady.blood()).isEqualTo(1);

        // Unlock phase prompt: discard master card to stay unlocked
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101372:unlock_upkeep");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, handMaster);
        t.passCancelWindow();
        assertThat(handMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(host.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Next unlock with no master in hand -> automatically locks host
        t.advanceToNextUnlock(t.alice());
        assertThat(host.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Diablerie burns Path of the Void
        host.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, host, null,
                Arg.of(Attributes.TARGET_MINION, bobVictim));
        t.resolveCurrentActionUnblocked();
        assertThat(voidPath.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void pentexLovesYouGrantsSabbatBleedAndPentexSubversionBlocksHostAndIsBurnable() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sabbat = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP4, 4);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobBurner = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView loves = t.spawnHandCard(t.alice(), "101383");
        CardView sub = t.spawnHandCard(t.alice(), "101384");

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), loves);
        t.playMaster(t.alice(), sub, Arg.of(Attributes.TARGET_MINION, bobBlocker));
        assertThat(sub.attachedToId()).contains(bobBlocker.id());

        // Pentex Subversion prevents bobBlocker from blocking
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), sabbat);
        // Controller locks Pentex Loves You! to grant sabbat once-per-action +1 bleed for 1 blood
        t.playAction(t.alice(), "101383:grant", t.alice(), loves, Arg.of(Attributes.TARGET_MINION, sabbat));
        assertThat(loves.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), "101383:bleed", sabbat, loves);
        assertThat(sabbat.blood()).isEqualTo(3);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        // Once-per-action enforced
        assertThat(t.game().gameActionDefinitions().byId("101383:bleed")
                .isUsable(t.game(), loves, sabbat)).isFalse();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), bleed, sabbat, bobBlocker)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Another minion (bobBurner) burns Pentex Subversion as a directed action
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("101384:burn")
                .isUsable(t.game(), sub, bobBlocker)).isFalse();
        t.playAction(t.bob(), "101384:burn", bobBurner, sub);
        t.resolveCurrentActionUnblocked();
        assertThat(sub.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void perfectionistPromptsOptionallyAndSuppressesOnCanceledReaction() {
        // Case 1 [ANK 20210309-3]: Successful action with no reaction opens optional 101388:gain_blood prompt
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView vamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_6, 3);
        CardView perf = t1.spawnHandCard(t1.alice(), "101388");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), perf, Arg.of(Attributes.TARGET_MINION, vamp));

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), vamp);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101388:gain_blood");
        t1.provideArg(t1.alice(), Attributes.OPTION, "GAIN");
        t1.passCancelWindow();
        assertThat(vamp.blood()).isEqualTo(4);

        // Case 2 [LSJ 20070330]: A canceled reaction card STILL counts as played -> Perfectionist does NOT trigger!
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView vamp2 = t2.spawnVampire(t2.alice(), VAMP_AUSPEX_4, 2);
        CardView bobBlocker = t2.spawnVampire(t2.bob(), VAMP_AUSPEX_4, 4);
        CardView perf2 = t2.spawnHandCard(t2.alice(), "101388");
        CardView enhSenses = t2.spawnHandCard(t2.bob(), CARD_ENHANCED_SENSES);
        CardView di = t2.spawnHandCard(t2.carol(), CARD_DIRECT_INTERVENTION);
        t2.carol().set(Attributes.MASTER_ACTIONS, 1);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), perf2, Arg.of(Attributes.TARGET_MINION, vamp2));

        t2.enterMinionPhase(t2.alice());
        ActionView bleed2 = t2.declareBleed(t2.alice(), vamp2);
        bleed2.set(Attributes.STEALTH, 1);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), bobBlocker);
        // Bob plays Enhanced Senses (Reaction), Carol cancels with Direct Intervention (OOT master on Alice's turn)
        t2.chooseAction(t2.bob(), enhSenses.card().gameActionIds().getFirst(), bobBlocker, enhSenses);
        t2.chooseAction(t2.carol(), CARD_DIRECT_INTERVENTION, t2.carol(), di);
        t2.passCancelWindow();
        t2.passAllActionImpulse();
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.game().view().currentGameAction()).isEmpty();
        assertThat(vamp2.blood()).isEqualTo(2);
    }

    @Test
    void personalInvolvementBurnsPreyPoolOrIsCanceledForTwoPoolWithCostNotPaid() {
        // Case 1: Uncanceled Personal Involvement (prey pool > controller pool after paying 3)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.alice().set(Attributes.POOL, 10);
        t1.bob().set(Attributes.POOL, 15);
        CardView pi1 = t1.spawnHandCard(t1.alice(), "101394");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), pi1);
        assertThat(t1.alice().pool()).isEqualTo(7);
        assertThat(t1.bob().pool()).isEqualTo(12);

        // Case 2: Bob cancels Personal Involvement during CANCEL_WINDOW by burning 2 pool (cost NOT paid!)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.alice().set(Attributes.POOL, 10);
        t2.bob().set(Attributes.POOL, 15);
        CardView pi2 = t2.spawnHandCard(t2.alice(), "101394");

        t2.enterMasterPhase(t2.alice(), 1);
        t2.chooseAction(t2.alice(), "101394", t2.alice(), pi2);
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t2.chooseAction(t2.bob(), "101394:cancel", t2.bob(), pi2);
        t2.passCancelWindow();
        assertThat(pi2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.alice().pool()).isEqualTo(10); // Cost NOT paid!
        assertThat(t2.bob().pool()).isEqualTo(13);   // Burned 2 pool to cancel
    }

    @Test
    void piperRecruitsAllyWithoutCharismaDiscount() {
        // [LSJ 20090115-1]: Charisma only discounts recruit ally ACTIONS, NOT Piper!
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH_7, 5);
        t.attachInPlayCard(t.alice(), anarch, CARD_CHARISMA);
        CardView carlton = t.spawnHandCard(t.alice(), CARD_CARLTON); // 4 pool ally
        CardView piper = t.spawnHandCard(t.alice(), "101401");

        t.alice().set(Attributes.POOL, 10);
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), piper,
                Arg.of(Attributes.TARGET_MINION, anarch),
                Arg.of(Attributes.TARGET_CARD, carlton));
        assertThat(anarch.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // VTES 5E [RTR 03/03/2018]: recruited allies enter READY with PROHIBITED_ACTIONS_THIS_TURN="*"
        assertThat(carlton.region()).isEqualTo(Region.READY);
        assertThat(carlton.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN)).contains("*");
        // Carlton Van Wyk costs 2 pool; full 2 pool paid (Charisma did NOT reduce to 1 pool!)
        assertThat(t.alice().pool()).isEqualTo(8);
    }

    @Test
    void playingForKeepsPoachersHuntingGroundAndPoliceDepartmentWork() {
        // 1. Playing for Keeps (101403): X pool = active Methuselah count (3 on 3-player table)
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView pfk = t.spawnHandCard(t.alice(), "101403");
        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), pfk);
        assertThat(pfk.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
        assertThat(pfk.optionalInteger(Attributes.AMOUNT, 0)).isEqualTo(3);

        // 2. Poacher's Hunting Ground (101404): non-unique, scales with opponent non-derivative HGs
        CardView anarch1 = t.spawnVampire(t.alice(), VAMP_ANARCH_7, 2);
        CardView anarch2 = t.spawnVampire(t.alice(), VAMP_ANARCH_1, 0);
        CardView phg1 = t.spawnHandCard(t.alice(), "101404");
        CardView phg2 = t.spawnHandCard(t.alice(), "101404");
        t.attachInPlayCard(t.bob(), t.bob(), CARD_PARK_HG); // 1 opponent non-derivative HG
        t.attachInPlayCard(t.carol(), t.carol(), "101404"); // derivative HG does NOT count!

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), phg1);
        t.playMaster(t.alice(), phg2);
        assertThat(phg1.isAnyContested()).isFalse();
        assertThat(phg2.isAnyContested()).isFalse();

        t.enterUnlockPhase(t.alice());
        String phgActionId = phg1.card().providedGameActionIds().getFirst();
        t.playAction(t.alice(), phgActionId, t.alice(), phg1, Arg.of(Attributes.TARGET_MINION, anarch1));
        assertThat(anarch1.blood()).isEqualTo(3);
        // Only 1 opponent non-derivative HG -> phg1 used 1/1 times
        assertThat(t.game().gameActionDefinitions().byId(phgActionId)
                .isUsable(t.game(), phg1, t.alice())).isFalse();
        assertThat(anarch2.blood()).isZero();

        // 3. Police Department (101410): inPlayProvidedAbility press works even when combat cards prohibited
        CardView pd = t.attachInPlayCard(t.alice(), t.alice(), "101410");
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        t.enterMinionPhase(t.alice());
        CombatView combat = t.startCombatAtStep(anarch1, bobVamp, CombatStep.PRESS, t.alice());
        combat.set(Attributes.PRESS_CONTINUES, true);
        combat.set(Attributes.ACTION_PROHIBITED_COMBAT_CARDS, anarch1.id() + ":101410");
        assertThat(t.game().gameActionDefinitions().byId("101410:press_end")
                .isUsable(t.game(), pd, anarch1)).isTrue();
        t.playAction(t.alice(), "101410:press_end", anarch1, pd);
        assertThat(pd.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.findCombatEffect("101410:press_end")).isNotNull();
        t.resolveHandStrikeCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void politicalSeizureProxyContestsStealsOnOpponentYieldAndBurnsOnSelfYield() {
        // Case 1 [LSJ 19980223]: Target location's controller yields -> Political Seizure burns & stealer takes location!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_LASOMBRA_2, 2);
        CardView bobLoc = t1.attachInPlayCard(t1.bob(), t1.bob(), CARD_VENTRUE_HQ);
        CardView seizure1 = t1.spawnHandCard(t1.alice(), "101416");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), seizure1, Arg.of(Attributes.TARGET_CARD, bobLoc));
        assertThat(seizure1.isAnyContested()).isTrue();
        assertThat(bobLoc.isAnyContested()).isTrue();

        t1.enterUnlockPhase(t1.bob());
        t1.playAction(t1.bob(), StandardGameActions.YIELD_PERMANENT_CONTEST, bobLoc, null);
        assertThat(seizure1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLoc.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobLoc.controllerId()).isEqualTo(t1.alice().id());
        assertThat(bobLoc.isAnyContested()).isFalse();

        // Case 2 [LSJ 19980223]: Political Seizure controller yields -> Political Seizure burns, location stays with Bob!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_LASOMBRA_2, 2);
        CardView bobLoc2 = t2.attachInPlayCard(t2.bob(), t2.bob(), CARD_VENTRUE_HQ);
        CardView seizure2 = t2.spawnHandCard(t2.alice(), "101416");

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), seizure2, Arg.of(Attributes.TARGET_CARD, bobLoc2));
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.YIELD_PERMANENT_CONTEST, seizure2, null);
        assertThat(seizure2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLoc2.controllerId()).isEqualTo(t2.bob().id());
    }

    @Test
    void portoDeSantosPromptsAllPlayersClockwisePostCancelAndEnforcesOncePerGame() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView a1 = t.spawnCryptCard(t.alice(), VAMP_VENTRUE_6);
        CardView a2 = t.spawnCryptCard(t.alice(), VAMP_VENTRUE_3);
        CardView a3 = t.spawnCryptCard(t.alice(), VAMP_CAITIFF_1);
        CardView b1 = t.spawnCryptCard(t.bob(), VAMP_GURUHI_7);
        CardView b2 = t.spawnCryptCard(t.bob(), VAMP_GURUHI_6);
        CardView c1 = t.spawnCryptCard(t.carol(), VAMP_RAVNOS_2);
        CardView porto1 = t.spawnHandCard(t.alice(), "102366");
        CardView porto2 = t.spawnHandCard(t.alice(), "102366");

        t.enterMasterPhase(t.alice(), 2);
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), porto1);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 1);

        // Sequential clockwise prompts: Alice -> Bob -> Carol
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102366:choose_crypt");
        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.alice().id());
        t.provideArg(t.alice(), Attributes.TARGET_CARD, a2);
        t.passCancelWindow();
        assertThat(a2.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(a1.region()).isEqualTo(Region.CRYPT);
        assertThat(a3.region()).isEqualTo(Region.CRYPT);

        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.bob().id());
        t.provideArg(t.bob(), Attributes.TARGET_CARD, b2);
        t.passCancelWindow();
        assertThat(b2.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(b1.region()).isEqualTo(Region.CRYPT);

        assertThat(t.game().view().currentGameAction().orElseThrow().controllerId()).isEqualTo(t.carol().id());
        t.provideArg(t.carol(), Attributes.TARGET_CARD, c1);
        t.passCancelWindow();
        assertThat(c1.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(t.game().view().currentGameAction()).isEmpty();

        // Once per game per Methuselah
        assertThat(t.game().gameActionDefinitions().byId("102366")
                .isUsable(t.game(), porto2, t.alice())).isFalse();
    }

    @Test
    void shard5DisciplineMastersGrantDisciplineAndCapacity() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView target = t.spawnVampire(t.bob(), VAMP_CAITIFF_1, 1); // no pot/pre/pro/qui, cap 1
        CardView pot = t.spawnHandCard(t.alice(), "101424");
        CardView pre = t.spawnHandCard(t.alice(), "101480");
        CardView pro = t.spawnHandCard(t.alice(), "101498");
        CardView qui = t.spawnHandCard(t.alice(), "101534");

        t.enterMasterPhase(t.alice(), 4);
        t.playMaster(t.alice(), pot, Arg.of(Attributes.TARGET_MINION, target));
        t.playMaster(t.alice(), pre, Arg.of(Attributes.TARGET_MINION, target));
        t.playMaster(t.alice(), pro, Arg.of(Attributes.TARGET_MINION, target));
        t.playMaster(t.alice(), qui, Arg.of(Attributes.TARGET_MINION, target));

        assertThat(pot.controllerId()).isEqualTo(t.bob().id());
        assertThat(target.enumValue(Disciplines.POTENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(target.enumValue(Disciplines.PRESENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(target.enumValue(Disciplines.PROTEAN, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(target.enumValue(Disciplines.QUIETUS, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(target.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(5);
    }

    // =========================================================================
    // 3. Powerbase & Mid-Range Stubs & Remediations (101430 – 101385)
    // =========================================================================

    @Test
    void powerStructureGrantsLasombraVotesInPoliticalActionButBlockedInBloodHunt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView las1 = t.spawnVampire(t.alice(), VAMP_LASOMBRA_2, 2);
        CardView las2 = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP9, 5);
        CardView ps = t.spawnHandCard(t.alice(), "101430");
        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), ps);

        // Political action polling: +1 vote to each ready Lasombra
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CARD_KINDRED_SEGREGATION, las2, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.playAction(t.alice(), "101430:use", t.alice(), ps);
        assertThat(ps.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(las1)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(las2)).isEqualTo(1);
        t.resolveReferendum(t.alice(), las1, VoteSide.AGAINST, 1);

        // [ANK 20190606-2]: Blocked in Blood Hunt referendum!
        ps.set(Attributes.LOCKED, false);
        CardView victim = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        las2.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, las2, null,
                Arg.of(Attributes.TARGET_MINION, victim));
        t.resolveCurrentActionUnblocked();
        ReferendumView bh = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bh.isBloodHunt()).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("101430:use")
                .isUsable(t.game(), ps, t.alice())).isFalse();
    }

    @Test
    void powerbaseBarranquillaDoesNotLockOnUnlockAndBurnsAtZeroBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sabbat = t.spawnVampire(t.alice(), VAMP_LASOMBRA_2, 2); // cap 2
        CardView barranquilla = t.spawnHandCard(t.alice(), "101431");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), barranquilla, Arg.of(Attributes.TARGET_MINION, sabbat));
        assertThat(barranquilla.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Unlock phase: moves 1 blood to pool WITHOUT locking, once per turn
        t.enterUnlockPhase(t.alice());
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "101431:unlock_gain", t.alice(), barranquilla);
        assertThat(barranquilla.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(barranquilla.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(t.game().gameActionDefinitions().byId("101431:unlock_gain")
                .isUsable(t.game(), barranquilla, t.alice())).isFalse();

        // Next unlock: moves last blood -> burns at 0 blood ([LSJ 20050105-1])
        t.advanceToNextUnlock(t.alice());
        t.playAction(t.alice(), "101431:unlock_gain", t.alice(), barranquilla);
        assertThat(barranquilla.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 2);
    }

    @Test
    void powerbaseBerlinAddsBloodMovesBloodGrantsInterceptAndStealsPolitically() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ventrue = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 6);
        CardView berlin = t.spawnHandCard(t.alice(), "101432");
        CardView pol = t.spawnHandCard(t.bob(), CARD_KINDRED_SEGREGATION);

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), berlin);
        // Master action adds 1 blood
        t.playAction(t.alice(), "101432:add_blood", t.alice(), berlin);
        assertThat(berlin.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t.alice().masterActions()).isZero();

        // Ventrue moves 1 blood to Powerbase: Berlin at +1 stealth
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101432:move_blood", ventrue, berlin);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(berlin.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(ventrue.blood()).isEqualTo(4);

        // Lock & burn X blood to give Ventrue +X intercept on political action
        ventrue.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), CARD_KINDRED_SEGREGATION, bobVamp, pol);
        ActionView polAct = t.currentAction();
        polAct.set(Attributes.STEALTH, 1); // +1 inherent political stealth + 1 = 2 total stealth
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), ventrue);
        assertThat(t.game().gameActionDefinitions().byId("101432:intercept")
                .isUsable(t.game(), berlin, t.alice())).isTrue();
        t.playAction(t.alice(), "101432:intercept", t.alice(), berlin, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(berlin.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(polAct.intercept()).isEqualTo(2);
        t.passActionImpulse(t.alice());
        t.declareBlocked(t.bob());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // Political steal referendum has +1 stealth and transfers control to Bob
        bobVamp.set(Attributes.LOCKED, false);
        ventrue.set(Attributes.LOCKED, true);
        t.playAction(t.bob(), "101432:steal", bobVamp, berlin);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.bob(), bobVamp);
        assertThat(berlin.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void powerbaseCapeVerdeChicagoAndLosAngelesEnforceRulings() {
        // 1. Powerbase: Cape Verde (101433) [LSJ 20080604]: steal ActionDefinition requires Giovanni/Laibon
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView gio = t1.spawnVampire(t1.alice(), VAMP_GIOVANNI_6, 5);
        CardView cv = t1.spawnHandCard(t1.alice(), "101433");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), cv);
        int poolBefore = t1.alice().pool();
        t1.playAction(t1.alice(), "101433:blood_to_pool", t1.alice(), cv, Arg.of(Attributes.TARGET_MINION, gio));
        assertThat(t1.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(gio.blood()).isEqualTo(4);
        ActionDefinition cvStealDef = t1.game().actionDefinitions().byId("101433:steal");
        assertThat(cvStealDef.requiredClans()).contains("Giovanni");
        assertThat(cvStealDef.requiredSects()).contains(Sect.LAIBON);

        // 2. Powerbase: Chicago (101434): does NOT lock, shares 1 once-per-turn slot, opponent raid
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_6, 5);
        CardView chicago = t2.spawnHandCard(t2.alice(), "101434");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), chicago);
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "101434:add_blood", t2.alice(), chicago);
        assertThat(chicago.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(chicago.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        // Shared slot prevents collect_pool on same turn
        assertThat(t2.game().gameActionDefinitions().byId("101434:collect_pool")
                .isUsable(t2.game(), chicago, t2.alice())).isFalse();
        // Bob raids stored blood
        t2.enterMinionPhase(t2.bob());
        int bobPool = t2.bob().pool();
        t2.playAction(t2.bob(), "101434:raid", bobVamp, chicago);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.bob().pool()).isEqualTo(bobPool + 1);
        assertThat(chicago.optionalInteger(Attributes.BLOOD, 0)).isZero();

        // 3. Powerbase: Los Angeles (101435): unlock ANY ready Anarch + Anarch discard attribution
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView bobLockedAnarch = t3.spawnVampire(t3.bob(), VAMP_ANARCH_7, 5);
        bobLockedAnarch.set(Attributes.LOCKED, true);
        CardView pbla = t3.spawnHandCard(t3.alice(), "101435");
        CardView nonAnarchCard = t3.spawnHandCard(t3.alice(), CARD_ASCENDANCE);
        CardView anarchCard = t3.spawnHandCard(t3.alice(), CARD_ANARCH_ACTION);

        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), pbla);
        t3.enterDiscardPhase(t3.alice());
        t3.alice().set(Attributes.DISCARD_ACTIONS, 1);
        t3.playAction(t3.alice(), "101435:discard_action", t3.alice(), pbla);
        assertThat(t3.alice().discardActions()).isEqualTo(2);
        // First discard non-Anarch card -> uses base discard action, then Anarch card triggers unlock pending
        t3.playAction(t3.alice(), StandardGameActions.DISCARD_CARD, t3.alice(), null,
                Arg.of(Attributes.TARGET_CARD, nonAnarchCard));
        t3.playAction(t3.alice(), StandardGameActions.DISCARD_CARD, t3.alice(), null,
                Arg.of(Attributes.TARGET_CARD, anarchCard));
        assertThat(t3.alice().optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING, 0)).isEqualTo(1);
        t3.playAction(t3.alice(), "101435:unlock_anarch", t3.alice(), pbla,
                Arg.of(Attributes.TARGET_MINION, bobLockedAnarch));
        assertThat(bobLockedAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t3.game().actionDefinitions().byId("101435:steal").requiredSects()).contains(Sect.ANARCH);
    }

    @Test
    void powerbaseLuandaMadridAndMexicoCityWorkEndToEnd() {
        // 1. Powerbase: Luanda (101436): master rush grant + steal
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView laibon = t1.spawnVampire(t1.alice(), VAMP_GURUHI_7, 5);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_6, 5);
        CardView luanda = t1.spawnHandCard(t1.alice(), "101436");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), luanda);
        t1.playAction(t1.alice(), "101436:grant_rush", t1.alice(), luanda, Arg.of(Attributes.TARGET_MINION, laibon));
        assertThat(luanda.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101436:enter_combat", laibon, luanda, Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(t1.currentAction().stealth()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveHandStrikeCombat();
        // Steal by Bob's vampire
        bobVamp.set(Attributes.LOCKED, false);
        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "101436:steal", bobVamp, luanda);
        t1.resolveCurrentActionUnblocked();
        assertThat(luanda.controllerId()).isEqualTo(t1.bob().id());

        // 2. Powerbase: Madrid (101437): SURVIVES at 0 counters after burn_counters!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView archbishop = t2.spawnVampire(t2.alice(), VAMP_SABBAT_ARCHBISHOP, 6);
        CardView bobVamp2 = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_6, 5);
        CardView madrid = t2.spawnHandCard(t2.alice(), "101437");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), madrid);
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "101437:add_counter", t2.alice(), madrid);
        assertThat(madrid.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Burn all counters -> location MUST survive at 0 counters!
        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.bob(), "101437:burn_counters", bobVamp2, madrid);
        t2.resolveCurrentActionUnblocked();
        GameEventHandler.enqueueCheckGameState(t2.game());
        t2.game().handleAllEvents();
        assertThat(madrid.region()).isEqualTo(Region.IN_PLAY);
        assertThat(madrid.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(archbishop.region()).isEqualTo(Region.READY);

        // 3. Powerbase: Mexico City (101438): 5 blood, mandatory unlock tick, Sabbat raid burns it
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView bobSabbat = t3.spawnVampire(t3.bob(), VAMP_SABBAT_CAP4, 4);
        CardView mexico = t3.spawnHandCard(t3.alice(), "101438");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), mexico);
        assertThat(mexico.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        int alicePool = t3.alice().pool();
        t3.advanceToNextUnlock(t3.alice());
        assertThat(t3.alice().pool()).isEqualTo(alicePool + 1);
        assertThat(mexico.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        t3.enterMinionPhase(t3.bob());
        int bobPool = t3.bob().pool();
        t3.playAction(t3.bob(), "101438:raid", bobSabbat, mexico);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPool + 4);
        assertThat(mexico.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void powerbaseMontrealMunichNewYorkAndRomeWorkEndToEnd() {
        // 1. Powerbase: Montreal (101439): does NOT lock, adds UNCAPPED blood to uncontrolled vampire, vampire-only steal
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView unc = t1.spawnUncontrolled(t1.alice(), VAMP_VENTRUE_3, 3); // already at capacity 3
        CardView bobAlly = t1.spawnAlly(t1.bob(), CARD_CARLTON, 3);
        CardView montreal = t1.spawnHandCard(t1.alice(), "101439");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), montreal);
        t1.enterPhase(t1.alice(), Phase.INFLUENCE);
        t1.playAction(t1.alice(), "101439:use", t1.alice(), montreal, Arg.of(Attributes.TARGET_MINION, unc));
        assertThat(montreal.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(unc.blood()).isEqualTo(4); // Uncapped!
        t1.enterMinionPhase(t1.bob());
        assertThat(t1.game().gameActionDefinitions().byId("101439:steal")
                .isAssignable(t1.game(), bobAlly)).isFalse();

        // 2. Powerbase: Munich (102301): Oblivion transfer + Independent (D) burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView hecata = t2.spawnVampire(t2.alice(), VAMP_HECATA_6, 4);
        CardView bobIndep = t2.spawnVampire(t2.bob(), VAMP_GIOVANNI_6, 4);
        CardView munich = t2.spawnHandCard(t2.alice(), "102301");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), munich);
        int poolBefore = t2.alice().pool();
        t2.playAction(t2.alice(), StandardGameActions.POWERBASE_MUNICH_TO_POOL, t2.alice(), munich,
                Arg.of(Attributes.TARGET_MINION, hecata));
        assertThat(t2.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(hecata.blood()).isEqualTo(3);
        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.bob(), StandardGameActions.POWERBASE_MUNICH_BURN, bobIndep, munich);
        t2.resolveCurrentActionUnblocked();
        assertThat(munich.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().actionDefinitions().byId(StandardGameActions.POWERBASE_MUNICH_BURN)
                .requiredSects()).contains(Sect.INDEPENDENT);

        // 3. Powerbase: New York (101440): deposit 1 pool -> +3 blood, withdraw 1 blood, Sabbat raid burns it
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView bobSabbat = t3.spawnVampire(t3.bob(), VAMP_SABBAT_CAP4, 4);
        CardView ny = t3.spawnHandCard(t3.alice(), "101440");
        t3.enterMasterPhase(t3.alice(), 3);
        t3.playMaster(t3.alice(), ny);
        int nyPool = t3.alice().pool();
        t3.playAction(t3.alice(), "101440:deposit", t3.alice(), ny);
        assertThat(t3.alice().pool()).isEqualTo(nyPool - 1);
        assertThat(ny.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t3.playAction(t3.alice(), "101440:withdraw", t3.alice(), ny);
        assertThat(t3.alice().pool()).isEqualTo(nyPool);
        assertThat(ny.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        t3.enterMinionPhase(t3.bob());
        int bobPool = t3.bob().pool();
        t3.playAction(t3.bob(), "101440:raid", bobSabbat, ny);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPool + 2);
        assertThat(ny.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Powerbase: Rome (101441): Giovanni move blood, polling votes, survives at 0 counters
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView gio = t4.spawnVampire(t4.alice(), VAMP_GIOVANNI_6, 5);
        CardView bobVamp = t4.spawnVampire(t4.bob(), VAMP_VENTRUE_6, 5);
        CardView rome = t4.spawnHandCard(t4.alice(), "101441");
        CardView pol = t4.spawnHandCard(t4.alice(), CARD_KINDRED_SEGREGATION);

        t4.enterMasterPhase(t4.alice(), 2);
        t4.playMaster(t4.alice(), rome);
        t4.playAction(t4.alice(), "101441:add_counter", t4.alice(), rome);
        assertThat(rome.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "101441:move_blood", gio, rome, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t4.currentAction().stealth()).isEqualTo(1);
        t4.resolveCurrentActionUnblocked();
        assertThat(rome.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        assertThat(gio.blood()).isEqualTo(3);

        // Burn 2 counters in referendum polling for +2 player votes -> 1 counter left
        gio.set(Attributes.LOCKED, false);
        t4.playAction(t4.alice(), CARD_KINDRED_SEGREGATION, gio, pol);
        t4.resolveCurrentActionUnblocked();
        ReferendumView ref = t4.advanceReferendumTo(ReferendumState.POLLING);
        t4.playAction(t4.alice(), "101441:votes", t4.alice(), rome, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(rome.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(ref.totalVotesForPlayer(t4.alice())).isEqualTo(2);
        t4.resolveReferendum(null, null, VoteSide.FOR, 0);

        // Opponent burns remaining counters -> Rome SURVIVES at 0 counters!
        t4.enterMinionPhase(t4.bob());
        t4.playAction(t4.bob(), "101441:burn_counters", bobVamp, rome);
        t4.resolveCurrentActionUnblocked();
        GameEventHandler.enqueueCheckGameState(t4.game());
        t4.game().handleAllEvents();
        assertThat(rome.region()).isEqualTo(Region.IN_PLAY);
        assertThat(rome.optionalInteger(Attributes.COUNTERS, 0)).isZero();
    }

    @Test
    void powerbaseSavannahTshwaneWashingtonAndZurichWorkEndToEnd() {
        // 1. Powerbase: Savannah (101442): ends combat via END_OF_ROUND ([RTR 20001020]) + steal
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_6, 5);
        CardView savannah = t1.attachInPlayCard(t1.alice(), t1.alice(), "101442");
        CardView otherUniqueLoc = t1.attachInPlayCard(t1.alice(), t1.alice(), CARD_VENTRUE_HQ);

        t1.enterMinionPhase(t1.alice());
        CombatView combat = t1.bleedAndBlock(t1.alice(), aliceVamp, t1.bob(), bobVamp);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t1.passCombatImpulseTo(t1.alice());
        t1.playAction(t1.alice(), "101442:end_combat", t1.alice(), savannah,
                Arg.of(Attributes.TARGET_CARD, otherUniqueLoc));
        assertThat(otherUniqueLoc.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
        t1.finishCombat();
        assertThat(t1.game().view().currentCombat()).isEmpty();

        // 2. Powerbase: Tshwane (101443): PAY_COST pool reduction + cancel unlocks ([LSJ 20090705])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_GURUHI_7, 5);
        CardView tshwane = t2.attachInPlayCard(t2.alice(), t2.alice(), "101443");
        CardView locCost2 = t2.spawnHandCard(t2.alice(), "101355"); // The Parthenon (2 pool, no clan req)
        CardView wash = t2.spawnHandCard(t2.bob(), CARD_WASH);
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);

        t2.enterMasterPhase(t2.alice(), 2);
        int poolBefore = t2.alice().pool();
        t2.chooseAction(t2.alice(), "101355", t2.alice(), locCost2);
        passCancelPriority(t2, t2.bob());
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        t2.chooseAction(t2.alice(), "101443:pay_pool", t2.alice(), tshwane);
        assertThat(tshwane.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t2.passCancelWindow();
        assertThat(locCost2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 1); // 2 - 1 from Tshwane = 1

        // Cancel-safe unlock check ([LSJ 20090705])
        tshwane.set(Attributes.LOCKED, false);
        CardView locCost2b = t2.spawnHandCard(t2.alice(), "101500"); // Protected Resources (2 pool, no clan req)
        t2.chooseAction(t2.alice(), "101500", t2.alice(), locCost2b);
        GameActionView pendingGa = t2.game().view().currentGameAction().orElseThrow();
        tshwane.set(Attributes.LOCKED, true);
        pendingGa.set(Attributes.TSHWANE_LOCKED_ID, tshwane.id());
        t2.chooseAction(t2.bob(), CARD_WASH, t2.bob(), wash);
        t2.passCancelWindow();
        assertThat(tshwane.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Powerbase: Washington, D.C. (101444): unlock deposit/withdraw + raid
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView bobVamp3 = t3.spawnVampire(t3.bob(), VAMP_VENTRUE_6, 5);
        CardView dc = t3.spawnHandCard(t3.alice(), "101444");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), dc);
        t3.enterUnlockPhase(t3.alice());
        int dcPool = t3.alice().pool();
        t3.playAction(t3.alice(), "101444:deposit", t3.alice(), dc, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t3.alice().pool()).isEqualTo(dcPool - 2);
        assertThat(dc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        t3.advanceToNextUnlock(t3.alice());
        t3.playAction(t3.alice(), "101444:withdraw", t3.alice(), dc);
        assertThat(t3.alice().pool()).isEqualTo(dcPool);
        assertThat(dc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        t3.enterMinionPhase(t3.bob());
        int bobPool3 = t3.bob().pool();
        t3.playAction(t3.bob(), "101444:raid", bobVamp3, dc);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPool3 + 2);
        assertThat(dc.optionalInteger(Attributes.BLOOD, 0)).isZero();

        // 4. Powerbase: Zürich (101445): Edge-gated +1 stealth action, pre-ACTION_BLOCKED Edge burn, Edge-burn steal
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView elder = t4.spawnVampire(t4.alice(), VAMP_VENTRUE_6, 5);   // cap 6
        CardView youngUnc = t4.spawnUncontrolled(t4.alice(), VAMP_VENTRUE_3, 0); // cap 3
        CardView bobBlocker = t4.spawnVampire(t4.bob(), VAMP_VENTRUE_6, 5);
        CardView zurich = t4.attachInPlayCard(t4.alice(), t4.alice(), "101445");

        t4.enterMinionPhase(t4.alice());
        // Requires Edge
        assertThat(t4.game().gameActionDefinitions().byId("101445:add_blood")
                .isUsable(t4.game(), zurich, elder)).isFalse();
        t4.game().view().setEdgeHolder(t4.alice().id());
        t4.playAction(t4.alice(), "101445:add_blood", elder, zurich, Arg.of(Attributes.TARGET_MINION, youngUnc));
        assertThat(t4.currentAction().stealth()).isEqualTo(1);
        // Block succeeds -> Edge burns IMMEDIATELY before combat/ACTION_BLOCKED!
        t4.currentAction().set(Attributes.INTERCEPT, 1);
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), bobBlocker);
        t4.passActionImpulse(t4.bob());
        t4.declareBlocked(t4.alice());
        assertThat(t4.game().view().edgeHolderId()).isEmpty();
        t4.resolveHandStrikeCombat();

        // Bob burns Edge in Bob's master phase to steal Powerbase: Zürich
        t4.game().view().setEdgeHolder(t4.bob().id());
        t4.enterMasterPhase(t4.bob(), 1);
        t4.playAction(t4.bob(), "101445:steal", t4.bob(), zurich);
        assertThat(t4.game().view().edgeHolderId()).isEmpty();
        assertThat(zurich.controllerId()).isEqualTo(t4.bob().id());
    }

    @Test
    void priorityContractPrivilegedPositionAndPropheciesOfGehennaWorkEndToEnd() {
        // 1. Priority Contract (101487): global enter_combat + ally burn triggers optional 3-pool prompt!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView banu = t1.spawnVampire(t1.alice(), VAMP_BANU_HAQIM_5, 4);
        CardView bobAlly = t1.spawnAlly(t1.bob(), CARD_CARLTON, 2);
        CardView contract = t1.spawnHandCard(t1.alice(), "101487");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), contract,
                Arg.of(Attributes.TARGET_MINION_2, banu),
                Arg.of(Attributes.TARGET_MINION, bobAlly));
        assertThat(contract.attachedToId()).contains(bobAlly.id());
        assertThat(t1.alice().masterActions()).isEqualTo(1); // Trifle!

        // Globally reachable enter_combat requiring Banu Haqim
        t1.enterMinionPhase(t1.alice());
        assertThat(t1.game().gameActionDefinitions().byId("101487:enter_combat")
                .isUsable(t1.game(), contract, banu)).isTrue();
        t1.playAction(t1.alice(), "101487:enter_combat", banu, contract);
        assertThat(t1.currentAction().stealth()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveHandStrikeCombat();

        // Burn ally via burnPermanentToAshHeap -> keeps Priority Contract alive for 101487:gain_pool and awards +3 pool!
        int alicePool = t1.alice().pool();
        StandardGameActions.burnPermanentToAshHeap(t1.game(), bobAlly);
        t1.game().handleAllEvents();
        assertThat(t1.game().view().currentGameAction()).isPresent();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101487:gain_pool");
        t1.provideArg(t1.alice(), Attributes.OPTION, "BURN");
        t1.passCancelWindow();
        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.alice().pool()).isEqualTo(alicePool + 3);
        // Verify 101487:gain_pool awards +3 pool when contract is still in play (e.g. vampire sent to torpor)
        CardView bobVampT = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_3, 2);
        CardView contract2 = t1.attachInPlayCard(t1.alice(), bobVampT, "101487");
        t1.game().queue().push(Events.changeMinionRegion(bobVampT.id(), Region.TORPOR,
                net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        t1.game().handleAllEvents();
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101487:gain_pool");
        t1.provideArg(t1.alice(), Attributes.OPTION, "BURN");
        t1.passCancelWindow();
        assertThat(t1.alice().pool()).isEqualTo(alicePool + 6);
        assertThat(contract2.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Privileged Position (102334): requires 2 Path of Power and the Inner Voice vampires -> burns 1 prey pool
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView p1 = t2.spawnVampire(t2.alice(), VAMP_POWER_INNER_1, 6);
        t2.spawnVampire(t2.alice(), VAMP_POWER_INNER_2, 5);
        CardView pp = t2.spawnHandCard(t2.alice(), "102334");
        CardView pol = t2.spawnHandCard(t2.alice(), CARD_KINDRED_SEGREGATION);

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), pp);
        t2.enterMinionPhase(t2.alice());
        int bobPoolBefore = t2.bob().pool();
        t2.playAction(t2.alice(), CARD_KINDRED_SEGREGATION, p1, pol);
        t2.resolveCurrentActionUnblocked();
        ReferendumView ppRef = t2.advanceReferendumTo(ReferendumState.POLLING);
        t2.castVotes(t2.alice(), p1, VoteSide.FOR, ppRef.totalVotesForMinion(p1));
        t2.advanceReferendumTo(ReferendumState.POST_REFERENDUM);
        assertThat(t2.game().view().currentGameAction()).isPresent();
        assertThat(t2.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.PRIVILEGED_POSITION_BURN);
        t2.provideArg(t2.alice(), Attributes.OPTION, "BURN");
        t2.passCancelWindow();
        assertThat(pp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t2.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // 3. Prophecies of Gehenna (101497): master lock peeks prey hand & transfers control; unlock reveal burns it
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        t3.spawnHandCard(t3.bob(), CARD_ASCENDANCE);
        CardView prop = t3.spawnHandCard(t3.alice(), "101497");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), prop);
        t3.playAction(t3.alice(), "101497:peek_and_give", t3.alice(), prop);
        assertThat(prop.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(prop.controllerId()).isEqualTo(t3.bob().id());
        t3.enterUnlockPhase(t3.bob());
        t3.playAction(t3.bob(), "101497:reveal_and_burn", t3.bob(), prop);
        assertThat(prop.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void protectedResourcesProtractedInvestmentProxyKissedPurchasePactAndPereLachaiseWork() {
        // 1. Protected Resources (101500): passive max-2 pool burn without mutating bleedAmount ([LSJ 20030211]) + burn on own bleed >= 1 ([LSJ 20030701-1])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_6, 5);
        CardView bobBigBleed = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_6, 5);
        CardView pr = t1.spawnHandCard(t1.alice(), "101500");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), pr);
        t1.enterMinionPhase(t1.bob());
        int alicePoolBefore = t1.alice().pool();
        ActionView bigBleed = t1.declareBleed(t1.bob(), bobBigBleed);
        bigBleed.set(Attributes.BLEED_AMOUNT, 3); // delta +3 -> total bleed = 1 base + 3 delta = 4
        assertThat(bigBleed.bleedAmount()).isEqualTo(4); // bleedAmount NOT mutated!
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore - 2); // Capped at 2 pool burned!
        assertThat(pr.region()).isEqualTo(Region.IN_PLAY);

        // Alice's minion resolves bleed >= 1 -> Protected Resources burns!
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), aliceVamp);
        t1.resolveCurrentActionUnblocked();
        assertThat(pr.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Protracted Investment (101502): withdrawal deducts 1 master action, burns at 0 blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView pi = t2.spawnHandCard(t2.alice(), "101502");
        t2.enterMasterPhase(t2.alice(), 2);
        t2.playMaster(t2.alice(), pi);
        assertThat(pi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(t2.alice().masterActions()).isEqualTo(1);
        int piPool = t2.alice().pool();
        t2.playAction(t2.alice(), "101502:withdraw", t2.alice(), pi);
        assertThat(t2.alice().masterActions()).isZero(); // Spent 1 master phase action!
        assertThat(t2.alice().pool()).isEqualTo(piPool + 1);
        assertThat(pi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        pi.set(Attributes.BLOOD, 1);
        t2.alice().set(Attributes.MASTER_ACTIONS, 1);
        t2.playAction(t2.alice(), "101502:withdraw", t2.alice(), pi);
        assertThat(pi.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Proxy Kissed (101504): own-turn influence phase, +1 blood/+1 pot/+1 for/+1 cap, next-turn -1 MPA ([PIB 20150524]) & stacking
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView gio = t3.spawnVampire(t3.alice(), VAMP_GIOVANNI_6, 5); // cap 6, pot none, for none
        CardView pk1 = t3.spawnHandCard(t3.alice(), "101504");
        CardView pk2 = t3.spawnHandCard(t3.alice(), "101504");
        t3.enterPhase(t3.alice(), Phase.INFLUENCE);
        t3.alice().set(Attributes.MASTER_ACTIONS, 1);
        t3.game().view().set(Attributes.LAST_INFLUENCE_READY_VAMP, gio.id());
        t3.playMaster(t3.alice(), pk1);
        assertThat(pk1.attachedToId()).contains(gio.id());
        assertThat(gio.blood()).isEqualTo(6);
        assertThat(gio.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(7);
        assertThat(gio.enumValue(Disciplines.POTENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR); // Accorri Giovanni already has [POT]
        assertThat(gio.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(t3.alice().optionalInteger(Attributes.NEXT_TURN_MASTER_ACTION_PENALTY, 0)).isEqualTo(1);
        // Stacking second Proxy Kissed ([LSJ 20050720-1]) upgrades Fortitude INFERIOR -> SUPERIOR
        t3.alice().set(Attributes.MASTER_ACTIONS, 1);
        t3.alice().set(Attributes.OUT_OF_TURN_MASTER_USED, false);
        t3.game().view().set(Attributes.LAST_INFLUENCE_READY_VAMP, gio.id());
        t3.game().view().set(Attributes.PRIORITY_PLAYER, t3.alice().id());
        t3.playMaster(t3.alice(), pk2);
        assertThat(gio.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(gio.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(8);

        // 4. Purchase Pact (101520): Sabbat combat end via END_OF_ROUND + titled Sabbat political burn
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView arch = t4.spawnVampire(t4.alice(), VAMP_SABBAT_ARCHBISHOP, 6);
        CardView bobSabbat = t4.spawnVampire(t4.bob(), VAMP_SABBAT_CAP4, 4);
        CardView pact = t4.spawnHandCard(t4.alice(), "101520");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playMaster(t4.alice(), pact);
        t4.enterMinionPhase(t4.alice());
        CombatView c4 = t4.bleedAndBlock(t4.alice(), arch, t4.bob(), bobSabbat);
        t4.passCombatImpulseTo(t4.alice());
        t4.playAction(t4.alice(), "101520:end_combat", t4.alice(), pact);
        assertThat(pact.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(c4.step()).isEqualTo(CombatStep.END_OF_ROUND);
        t4.finishCombat();

        arch.set(Attributes.LOCKED, false);
        t4.playAction(t4.alice(), "101520:burn", arch, pact);
        t4.resolveCurrentActionUnblocked();
        t4.resolveReferendumFor(t4.alice(), arch);
        assertThat(pact.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Père Lachaise, France (101385): ash heap face-down storage, .master() add blood, ready & burn, (D) burn
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView ashVamp = t5.spawnAshHeapCard(t5.alice(), VAMP_CAITIFF_1); // cap 1
        CardView pere = t5.spawnHandCard(t5.alice(), "101385");
        t5.enterMasterPhase(t5.alice(), 2);
        t5.playMaster(t5.alice(), pere, Arg.of(Attributes.TARGET_CARD, ashVamp));
        assertThat(ashVamp.region()).isEqualTo(Region.REMOVED);
        assertThat(pere.optionalId(Attributes.PERE_LACHAISE_STORED)).contains(ashVamp.id());
        t5.playAction(t5.alice(), "101385:add_blood", t5.alice(), pere);
        assertThat(t5.alice().masterActions()).isZero(); // Spent MPA
        assertThat(ashVamp.blood()).isEqualTo(1);
        // End of master phase -> stored vampire enters ready & Père Lachaise burns!
        t5.enterMinionPhase(t5.alice());
        assertThat(ashVamp.region()).isEqualTo(Region.READY);
        assertThat(pere.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 4. Q–R Stubs & Key Remediations (101534 – 101654)
    // =========================================================================

    @Test
    void theRackSupportsTorporStolenControllerAndRetargetsOnSteal() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 3);
        CardView rack = t.spawnHandCard(t.alice(), "101536");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), rack, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(rack.optionalId(Attributes.TARGET_MINION)).contains(aliceVamp.id());

        // [PIB 20150522]: Torpor target still gains 2 blood during Rack controller's unlock phase
        aliceVamp.moveTo(Region.TORPOR);
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.RACK_GAIN_BLOOD, t.alice(), rack);
        assertThat(aliceVamp.blood()).isEqualTo(4);

        // [ANK 20200130-2]: Stolen vampire is controlled by Bob -> Bob chooses to gain 2 blood during Alice's unlock!
        aliceVamp.moveTo(Region.READY);
        aliceVamp.set(Attributes.CONTROLLER, t.bob().id());
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.RACK_GAIN_BLOOD)
                .isUsable(t.game(), rack, t.alice())).isFalse();
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.RACK_GAIN_BLOOD)
                .isUsable(t.game(), rack, t.bob())).isTrue();
        t.playAction(t.bob(), StandardGameActions.RACK_GAIN_BLOOD, t.bob(), rack);
        assertThat(aliceVamp.blood()).isEqualTo(6);

        // Stealing The Rack opens 101536:choose_target prompt for the new controller (Bob)
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.RACK_STEAL, bobVamp, rack);
        t.resolveCurrentActionUnblocked();
        assertThat(rack.controllerId()).isEqualTo(t.bob().id());
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101536:choose_target");
        t.provideArg(t.bob(), Attributes.TARGET_MINION, bobVamp);
        t.passCancelWindow();
        assertThat(rack.optionalId(Attributes.TARGET_MINION)).contains(bobVamp.id());
    }

    @Test
    void ravagerBlocksNonChangelingsFromUndirectedHuntButAllowsChangelings() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kiasyd = t.spawnVampire(t.alice(), VAMP_KIASYD_8, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobChangeling = t.spawnAlly(t.bob(), CARD_CHANGELING, 4);
        CardView ravager = t.spawnHandCard(t.alice(), "101548");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), ravager, Arg.of(Attributes.TARGET_MINION, kiasyd));
        assertThat(ravager.attachedToId()).contains(kiasyd.id());

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, kiasyd, null);
        ActionView hunt = t.currentAction();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), hunt, kiasyd, bobVamp)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), hunt, kiasyd, bobChangeling)).isFalse();
    }

    @Test
    void ravnosCacheSplitsDualCostEquipmentAndRavnosCarnivalTracksCountersOnCard() {
        // 1. Ravnos Cache (101552) [RTR 19960112]: shared blood+pool dual-cost split + survives at 0
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ravnos = t1.spawnVampire(t1.alice(), VAMP_RAVNOS_8, 4);
        CardView cache = t1.spawnHandCard(t1.alice(), "101552");
        CardView magnum = t1.spawnHandCard(t1.alice(), CARD_MAGNUM); // Equipment, 2 pool

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), cache);
        t1.playAction(t1.alice(), StandardGameActions.RAVNOS_CACHE_ADD_COUNTERS, t1.alice(), cache);
        assertThat(cache.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Verify sharedBloodAndPoolContribution does NOT double-count 2 counters as 2 blood + 2 pool
        // With 0 blood on minion & 0 pool on player, a 2-blood + 2-pool equipment cannot be paid with only 2 counters,
        // whereas a 1-blood + 1-pool equipment CAN be paid with 2 shared counters ([RTR 19960112])!
        ravnos.set(Attributes.BLOOD, 0);
        t1.alice().set(Attributes.POOL, 0);
        GameActionDefinition equipDef = magnum.card().gameActions(t1.game()).findFirst().orElseThrow();
        CostModifier.CostContext dualUnpayable = new CostModifier.CostContext(
                t1.game(), magnum.card(), magnum, GameActionType.ACTION,
                ravnos, t1.alice(), null, 2, 2, 0, 0, 0, 0, equipDef);
        assertThat(CardCostCalculator.canPayEffectiveCost(dualUnpayable)).isFalse();
        CostModifier.CostContext dualPayable = new CostModifier.CostContext(
                t1.game(), magnum.card(), magnum, GameActionType.ACTION,
                ravnos, t1.alice(), null, 1, 1, 0, 0, 0, 0, equipDef);
        assertThat(CardCostCalculator.canPayEffectiveCost(dualPayable)).isTrue();
        ravnos.set(Attributes.BLOOD, 4);
        t1.alice().set(Attributes.POOL, 20);

        // Equip .44 Magnum paying 2 pool from Ravnos Cache on resolution -> survives at 0 counters!
        t1.enterMinionPhase(t1.alice());
        int poolBefore = t1.alice().pool();
        t1.playAction(t1.alice(), equipDef.id(), ravnos, magnum);
        t1.passActionImpulse(t1.alice());
        t1.declineBlocks(t1.bob());
        // Pass blocks-declined impulse to enter PAY_COST on equipment resolution
        while (t1.game().view().currentWindow() != GameWindow.PAY_COST
                && t1.game().view().currentAction().isPresent()) {
            UUID imp = t1.currentAction().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t1.passActionImpulse(t1.player(imp));
        }
        assertThat(t1.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        t1.playAction(t1.alice(), StandardGameActions.RAVNOS_CACHE_PAY_POOL, t1.alice(), cache,
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t1.alice().pool()).isEqualTo(poolBefore);
        assertThat(cache.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cache.optionalInteger(Attributes.COUNTERS, 0)).isZero();

        // 2. Ravnos Carnival (101553): counters stored on card = controlled Ravnos count; burns at 0
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView r1 = t2.spawnVampire(t2.alice(), VAMP_RAVNOS_8, 4);
        t2.spawnVampire(t2.alice(), VAMP_RAVNOS_2, 2);
        CardView carnival = t2.spawnHandCard(t2.alice(), "101553");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), carnival);
        assertThat(carnival.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(t2.alice().optionalInteger(Attributes.COUNTERS, 0)).isZero();
        carnival.set(Attributes.COUNTERS, 0);
        GameEventHandler.enqueueCheckGameState(t2.game());
        t2.game().handleAllEvents();
        assertThat(carnival.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(r1.region()).isEqualTo(Region.READY);
    }

    @Test
    void realmOfTheBlackSunRebelRecruitmentAndRedeemTheLostSoulWork() {
        // 1. The Realm of the Black Sun (101562): prey master-phase pool gain -> controller gains 1 pool; titled -1 stealth burn
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_MINISTRY_6, 5);
        CardView bobPrince = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_PRINCE_8, 5);
        CardView realm = t1.spawnHandCard(t1.alice(), "101562");
        CardView bobVillein = t1.spawnHandCard(t1.bob(), CARD_VILLEIN);

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), realm);
        int alicePool = t1.alice().pool();

        // Bob (Alice's prey) enters Bob's unlock -> master phase and gains pool via Villein
        t1.enterUnlockPhase(t1.bob());
        t1.enterMasterPhase(t1.bob(), 1);
        t1.playMaster(t1.bob(), bobVillein,
                Arg.of(Attributes.TARGET_MINION, bobPrince),
                Arg.of(Attributes.AMOUNT, "2"));
        GameEventHandler.enqueueCheckGameState(t1.game());
        t1.game().handleAllEvents();
        // When prey's master phase ends, 101562:master_end automatically grants Alice +1 pool!
        t1.enterMinionPhase(t1.bob());
        assertThat(t1.alice().pool()).isEqualTo(alicePool + 1);

        // Titled vampire burning Realm gets -1 stealth
        t1.playAction(t1.bob(), "101562:burn", bobPrince, realm);
        assertThat(t1.currentAction().stealth()).isEqualTo(-1);
        t1.resolveCurrentActionUnblocked();
        assertThat(realm.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Rebel (101564): blood gained BEFORE ACTION_BLOCKED opens!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView rebelVamp = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_6, 0); // 0 blood!
        CardView alicePrince = t2.spawnVampire(t2.alice(), VAMP_VENTRUE_PRINCE_8, 5); // titled
        CardView rebel = t2.spawnHandCard(t2.bob(), "101564");

        t2.enterMasterPhase(t2.bob(), 1);
        t2.playMaster(t2.bob(), rebel, Arg.of(Attributes.TARGET_MINION, rebelVamp));
        assertThat(t2.bob().masterActions()).isEqualTo(1); // Trifle!

        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), alicePrince);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), rebelVamp);
        t2.passActionImpulse(t2.bob());
        t2.declareBlocked(t2.alice());
        // Blood was gained immediately on block resolution (before combat/ACTION_BLOCKED cards)!
        assertThat(rebelVamp.blood()).isEqualTo(1);
        t2.resolveHandStrikeCombat();

        // 3. Recruitment (101569): vampire-only crypt search + fail-to-find
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView cryptVamp = t3.spawnCryptCard(t3.alice(), VAMP_VENTRUE_6);
        t3.spawnCryptCard(t3.alice(), VAMP_IMBUED_6); // Imbued excluded
        CardView rec1 = t3.spawnHandCard(t3.alice(), "101569");
        CardView rec2 = t3.spawnHandCard(t3.alice(), "101569");
        t3.enterMasterPhase(t3.alice(), 2);
        t3.playMaster(t3.alice(), rec1, Arg.of(Attributes.TARGET_CARD, cryptVamp));
        assertThat(cryptVamp.region()).isEqualTo(Region.UNCONTROLLED);
        // Fail-to-find allowed
        t3.playMaster(t3.alice(), rec2, Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(rec2.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Redeem the Lost Soul (101577): stolen-then-burned vampire lands in owner's ash heap
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView stolenVamp = t4.spawnVampire(t4.alice(), VAMP_VENTRUE_6, 3); // owned by Alice, cap 6 -> floor(6/2) = 3 pool
        StandardGameActions.transferPermanentControl(t4.game(), stolenVamp, t4.bob()); // stolen by Bob
        stolenVamp.burn(Region.ASH_HEAP);
        t4.game().handleAllEvents();
        CardView redeem = t4.spawnHandCard(t4.alice(), "101577");
        t4.enterMasterPhase(t4.alice(), 1);
        int redeemPool = t4.alice().pool();
        t4.playMaster(t4.alice(), redeem, Arg.of(Attributes.TARGET_MINION, stolenVamp));
        assertThat(stolenVamp.region()).isEqualTo(Region.REMOVED);
        assertThat(t4.alice().pool()).isEqualTo(redeemPool + 3);
    }

    @Test
    void redlineStealsBloodHuntTargetSetsIndependentGrantsPressRushAndBurnsOnSectChange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView diablerist = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP9, 5);
        CardView victim = t.spawnTorporVampire(t.alice(), VAMP_VENTRUE_3, 0);
        CardView alicePrince = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 6);
        CardView bobCam = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView redline = t.spawnHandCard(t.alice(), "101580");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        // Bob diablerizes victim -> Blood Hunt passes -> deferred during POST_REFERENDUM for Alice's Redline!
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.DIABLERIE, diablerist, null,
                Arg.of(Attributes.TARGET_MINION, victim));
        t.resolveCurrentActionUnblocked();
        ReferendumView bh = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.bob()); // pass polling impulse to Alice
        t.castVotes(t.alice(), alicePrince, VoteSide.FOR, bh.totalVotesForMinion(alicePrince));
        t.advanceReferendumTo(ReferendumState.POST_REFERENDUM);
        t.passReferendumImpulse(t.bob()); // pass POST_REFERENDUM impulse to Alice

        assertThat(diablerist.region()).isEqualTo(Region.READY);
        assertThat(t.game().view().optionalId(Attributes.REDLINE_PENDING_VAMP)).contains(diablerist.id());

        // Alice plays Redline OOT -> steals diablerist, makes them Independent, attaches Redline
        t.playMaster(t.alice(), redline);
        // Close the Blood Hunt referendum cleanly before starting Alice's minion phase
        t.resolveReferendum(null, null, VoteSide.FOR, 0);
        assertThat(diablerist.controllerId()).isEqualTo(t.alice().id());
        assertThat(diablerist.enumValue(Attributes.SECT, Sect.class).value()).isEqualTo(Sect.INDEPENDENT);
        assertThat(redline.attachedToId()).contains(diablerist.id());

        // +1 stealth enter-combat action vs Camarilla vampire + optional press vs Camarilla
        diablerist.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101580:enter_combat", diablerist, redline, Arg.of(Attributes.TARGET_MINION, bobCam));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.passCombatImpulseTo(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("101580:press")
                .isUsable(t.game(), redline, diablerist)).isTrue();
        t.playAction(t.alice(), "101580:press", diablerist, redline);
        t.resolveHandStrikeCombat();

        // Changing host's sect burns Redline automatically
        diablerist.set(Attributes.SECT, Sect.CAMARILLA);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(redline.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void regarhagansHoldAttachesReactionIncreasesCostAndBurnsAtTwoPool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobDeflAsh = t.spawnAshHeapCard(t.bob(), CARD_DEFLECTION);
        CardView bobDeflHand = t.spawnHandCard(t.bob(), CARD_DEFLECTION);
        CardView hold = t.spawnHandCard(t.alice(), "101584");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);

        // Unlock phase of Bob's turn -> Alice plays Regarhagan's Hold OOT under Bob's control (no manual PRIORITY_PLAYER!)
        t.enterUnlockPhase(t.bob());
        int alicePool = t.alice().pool();
        t.playMaster(t.alice(), hold, Arg.of(Attributes.TARGET_CARD, bobDeflAsh));
        assertThat(t.alice().pool()).isEqualTo(alicePool - 2);
        assertThat(hold.controllerId()).isEqualTo(t.bob().id());
        assertThat(bobDeflAsh.attachedToId()).contains(hold.id());

        // Copies of Deflection cost Bob's vampires +1 blood
        GameActionDefinition deflDef = bobDeflHand.card().gameActions(t.game()).findFirst().orElseThrow();
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                t.game(), bobDeflHand.card(), bobDeflHand, GameActionType.REACTION,
                bobVamp, t.bob(), null, 1, 0, 0, 0, 0, 0, deflDef);
        assertThat(CardCostCalculator.effectiveCost(ctx).bloodCost()).isEqualTo(2);

        // Bob spends master actions to add pool; burns at 2 pool & burns attached reaction ([LSJ 20021128])
        t.enterMasterPhase(t.bob(), 2);
        t.playAction(t.bob(), "101584:add_pool", t.bob(), hold);
        assertThat(t.bob().masterActions()).isEqualTo(1);
        assertThat(hold.optionalInteger(Attributes.POOL, 0)).isEqualTo(1);
        t.playAction(t.bob(), "101584:add_pool", t.bob(), hold);
        assertThat(hold.region()).isEqualTo(Region.ASH_HEAP);
        // burnPermanentToAshHeap recursively burns attached views -> bobDeflAsh is also in ASH_HEAP!
        assertThat(bobDeflAsh.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void regenerativeBloodMendsTwoNonAggravatedDamagePerBloodInCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView samedi = t.spawnVampire(t.alice(), VAMP_SAMEDI_4, 4);
        CardView bobHeavy = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        bobHeavy.set(Attributes.STRENGTH, 2); // Deals 2 normal damage
        CardView regen = t.spawnHandCard(t.alice(), "101586");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), regen, Arg.of(Attributes.TARGET_MINION, samedi));
        assertThat(regen.attachedToId()).contains(samedi.id());

        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), samedi, t.bob(), bobHeavy);
        t.resolveHandStrikeCombat();
        // Bob dealt 2 non-aggravated damage; Samedi burned only 1 blood (4 -> 3) instead of 2!
        assertThat(samedi.blood()).isEqualTo(3);
    }

    @Test
    void regentIsGloballyReachableAndContestsInnateRegentDisablingEnterCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sabbat9 = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP9, 6);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP4, 4);
        CardView regentCard = t.spawnHandCard(t.alice(), "101587");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), regentCard, Arg.of(Attributes.TARGET_MINION, sabbat9));
        assertThat(regentCard.attachedToId()).contains(sabbat9.id());
        assertThat(sabbat9.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.REGENT);

        // Global 101587:enter_combat is reachable by opponent Sabbat vampire
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("101587:enter_combat")
                .isUsable(t.game(), regentCard, bobSabbat)).isTrue();
        assertThat(t.game().actionDefinitions().byId("101587:enter_combat")
                .requiredSects()).contains(Sect.SABBAT);

        // [LSJ 20070808-2]: Innate Regent (Sha-Ennu) contests title -> disables 101587:enter_combat!
        CardView shaEnnu = t.spawnVampire(t.bob(), VAMP_INNATE_REGENT, 8);
        t.game().checkTitleContest(shaEnnu);
        t.game().reconcile();
        assertThat(sabbat9.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("101587:enter_combat")
                .isUsable(t.game(), regentCard, bobSabbat)).isFalse();
    }

    @Test
    void removerResearchAndRespectedRepresentativeWorkEndToEnd() {
        // 1. Remover (101601): excludes own cards/self, includes opponent torpor vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView bh = t1.spawnVampire(t1.alice(), VAMP_BLACK_HAND, 6);
        CardView bobTorpor = t1.spawnTorporVampire(t1.bob(), VAMP_VENTRUE_6, 3);
        bobTorpor.set(Attributes.LOCKED, false); // unlocked in torpor -> legal target
        CardView remover = t1.spawnHandCard(t1.alice(), "101601");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), remover, Arg.of(Attributes.TARGET_MINION, bh));
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101601:lock_card", bh, remover, Arg.of(Attributes.TARGET_CARD, bobTorpor));
        // Appius Claudius Corvus (200124) has innate +1 stealth + 1 from Remover = 2
        assertThat(t1.currentAction().stealth()).isEqualTo(2);
        t1.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 2. Research (101607): once/game, library 0-3 cards to Region.RESEARCH + shuffle
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView lib1 = t2.spawnLibraryCard(t2.alice(), CARD_ASCENDANCE);
        CardView lib2 = t2.spawnLibraryCard(t2.alice(), CARD_VILLEIN);
        CardView lib3 = t2.spawnLibraryCard(t2.alice(), CARD_MAGNUM);
        t2.spawnLibraryCard(t2.alice(), CARD_CARLTON);
        CardView res1 = t2.spawnHandCard(t2.alice(), "101607");
        CardView res2 = t2.spawnHandCard(t2.alice(), "101607");

        t2.enterMasterPhase(t2.alice(), 2);
        String three = lib1.id() + "," + lib2.id() + "," + lib3.id();
        t2.playMaster(t2.alice(), res1, Arg.of(Attributes.TARGET_CARD, three));
        assertThat(lib1.region()).isEqualTo(Region.RESEARCH);
        assertThat(lib2.region()).isEqualTo(Region.RESEARCH);
        assertThat(lib3.region()).isEqualTo(Region.RESEARCH);
        assertThat(t2.game().gameActionDefinitions().byId("101607")
                .isUsable(t2.game(), res2, t2.alice())).isFalse();

        // 3. Respected Representative (102388): allows torpor cap 4+ non-titled non-Caitiff Camarilla
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView torporCam = t3.spawnTorporVampire(t3.alice(), VAMP_VENTRUE_6, 2);
        CardView rr = t3.spawnHandCard(t3.alice(), "102388");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), rr, Arg.of(Attributes.TARGET_MINION, torporCam));
        assertThat(rr.attachedToId()).contains(torporCam.id());
        assertThat(torporCam.blood()).isEqualTo(3);
        assertThat(torporCam.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRIMOGEN);
    }

    @Test
    void retributionAndRogueTrackSinceLastTurnAndRogueExposesGlobalAuspexStealthRush() {
        // 1. Retribution (101619): tracks >1 bleed since last turn, 3 unpreventable damage, once/game
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView bobBleeder = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_6, 5);
        CardView ret1 = t1.spawnHandCard(t1.alice(), "101619");
        CardView ret2 = t1.spawnHandCard(t1.alice(), "101619");

        t1.enterMinionPhase(t1.bob());
        ActionView bleed = t1.declareBleed(t1.bob(), bobBleeder);
        bleed.set(Attributes.BLEED_AMOUNT, 2);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.alice().optionalString(Attributes.RECENT_BLEED_GT1_MINIONS).orElse(""))
                .contains(bobBleeder.id().toString());

        t1.enterMasterPhase(t1.alice(), 2);
        t1.playMaster(t1.alice(), ret1, Arg.of(Attributes.TARGET_MINION, bobBleeder));
        assertThat(bobBleeder.blood()).isEqualTo(2); // 5 - 3 = 2
        assertThat(t1.game().gameActionDefinitions().byId("101619")
                .isUsable(t1.game(), ret2, t1.alice())).isFalse();

        // 2. Rogue (101647): tracks diablerie since last turn + global enter_combat with +1 stealth for [aus]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bobDiab = t2.spawnVampire(t2.bob(), VAMP_SABBAT_CAP9, 5);
        CardView torpVictim = t2.spawnTorporVampire(t2.alice(), VAMP_VENTRUE_3, 0);
        CardView aliceAus = t2.spawnVampire(t2.alice(), VAMP_AUSPEX_4, 4); // has [aus]
        CardView rogue = t2.spawnHandCard(t2.alice(), "101647");

        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.bob(), StandardGameActions.DIABLERIE, bobDiab, null,
                Arg.of(Attributes.TARGET_MINION, torpVictim));
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendum(null, null, VoteSide.AGAINST, 0);
        assertThat(t2.alice().optionalString(Attributes.RECENT_DIABLERIE_VAMPIRES).orElse(""))
                .contains(bobDiab.id().toString());

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), rogue, Arg.of(Attributes.TARGET_MINION, bobDiab));
        assertThat(rogue.attachedToId()).contains(bobDiab.id());
        assertThat(t2.alice().masterActions()).isEqualTo(1); // Trifle!

        // Global 101647:enter_combat grants +1 stealth to Auspex vampire
        t2.enterMinionPhase(t2.alice());
        assertThat(t2.game().gameActionDefinitions().byId("101647:enter_combat")
                .isUsable(t2.game(), rogue, aliceAus)).isTrue();
        t2.playAction(t2.alice(), "101647:enter_combat", aliceAus, rogue);
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        t2.resolveHandStrikeCombat();
    }

    @Test
    void roseFoundationRuinsOfCharizelAndRumorMillWorkEndToEnd() {
        // 1. The Rose Foundation (101653): lock + burn 1 conviction for -1 bleed OR +2 votes
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView imbued = t1.spawnVampire(t1.alice(), VAMP_IMBUED_6, 3);
        imbued.set(Attributes.CONVICTION, 2);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_6, 5);
        CardView rose = t1.spawnHandCard(t1.alice(), "101653");
        CardView pol = t1.spawnHandCard(t1.bob(), CARD_KINDRED_SEGREGATION);

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), rose);

        // Mode 1: -1 bleed against Alice (1 base + 1 delta = 2 -> reduced to 1)
        t1.enterMinionPhase(t1.bob());
        ActionView bleed = t1.declareBleed(t1.bob(), bobVamp);
        bleed.set(Attributes.BLEED_AMOUNT, 1);
        t1.passActionImpulse(t1.bob());
        t1.declineBlocks(t1.alice());
        t1.passActionImpulseTo(t1.alice());
        t1.playAction(t1.alice(), "101653:reduce_bleed", t1.alice(), rose, Arg.of(Attributes.TARGET_MINION, imbued));
        assertThat(rose.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);
        assertThat(bleed.bleedAmount()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();

        // Mode 2: +2 votes in referendum polling
        rose.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, false);
        t1.playAction(t1.bob(), CARD_KINDRED_SEGREGATION, bobVamp, pol);
        t1.resolveCurrentActionUnblocked();
        ReferendumView ref = t1.advanceReferendumTo(ReferendumState.POLLING);
        t1.passReferendumImpulse(t1.bob()); // pass impulse to Alice
        t1.playAction(t1.alice(), "101653:votes", t1.alice(), rose, Arg.of(Attributes.TARGET_MINION, imbued));
        assertThat(ref.totalVotesForPlayer(t1.alice())).isEqualTo(2);
        assertThat(StandardGameActions.convictionCount(imbued)).isZero();

        // 2. Ruins of Charizel (101659): infernal unlock pool burn adds counters, -X bleed, predator discard burns counters
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baali = t2.spawnVampire(t2.alice(), VAMP_INFERNAL_BAALI, 5);
        baali.set(Attributes.LOCKED, true);
        CardView bobBleeder = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_6, 5);
        CardView ruins = t2.spawnHandCard(t2.alice(), "101659");

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), ruins);
        t2.advanceToNextUnlock(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.INFERNAL_UNLOCK, baali, null);
        GameEventHandler.enqueueCheckGameState(t2.game());
        t2.game().handleAllEvents();
        assertThat(ruins.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Burn 1 counter to reduce bleed by 1 (1 base + 1 delta = 2 -> 1; survives at 0!)
        t2.enterMinionPhase(t2.bob());
        ActionView bleed2 = t2.declareBleed(t2.bob(), bobBleeder);
        bleed2.set(Attributes.BLEED_AMOUNT, 1);
        t2.passActionImpulse(t2.bob());
        t2.declineBlocks(t2.alice());
        t2.passActionImpulseTo(t2.alice());
        t2.playAction(t2.alice(), "101659:reduce_bleed", t2.alice(), ruins, Arg.of(Attributes.AMOUNT, "1"));
        assertThat(bleed2.bleedAmount()).isEqualTo(1);
        assertThat(ruins.region()).isEqualTo(Region.IN_PLAY);
        t2.resolveCurrentActionUnblocked();

        // Predator's discard phase burns all counters while location survives
        ruins.set(Attributes.COUNTERS, 3);
        t2.enterDiscardPhase(t2.bob()); // Bob is Alice's predator in 2-player table
        assertThat(ruins.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(ruins.region()).isEqualTo(Region.IN_PLAY);

        // 3. The Rumor Mill (101662): impulse guard ([ANK 20200607]) + chosen vampire burns 1 blood for +1 intercept
        CardTestHarness t3 = CardTestHarness.threePlayer();
        CardView aliceBleeder = t3.spawnVampire(t3.alice(), VAMP_VENTRUE_6, 5);
        CardView bobBlocker = t3.spawnVampire(t3.bob(), VAMP_VENTRUE_6, 5);
        CardView mill = t3.attachInPlayCard(t3.carol(), t3.carol(), "101662");

        t3.enterMinionPhase(t3.alice());
        ActionView bleed3 = t3.declareBleed(t3.alice(), aliceBleeder);
        bleed3.set(Attributes.STEALTH, 1);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bobBlocker);
        // Bob holds impulse -> Carol cannot use Rumor Mill without impulse!
        assertThat(t3.game().gameActionDefinitions().byId(StandardGameActions.RUMOR_MILL_CHOOSE)
                .isUsable(t3.game(), mill, t3.carol())).isFalse();
        bleed3.set(Attributes.IMPULSE_PLAYER, t3.carol().id());
        t3.game().reconcile();
        t3.playAction(t3.carol(), StandardGameActions.RUMOR_MILL_CHOOSE, t3.carol(), mill,
                Arg.of(Attributes.TARGET_MINION, bobBlocker));
        assertThat(mill.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bleed3.set(Attributes.IMPULSE_PLAYER, t3.bob().id());
        t3.game().reconcile();
        t3.playAction(t3.bob(), StandardGameActions.RUMOR_MILL_INTERCEPT, bobBlocker, mill);
        assertThat(bobBlocker.blood()).isEqualTo(4);
        assertThat(bleed3.intercept()).isEqualTo(1);
    }

    @Test
    void rotschreckPassesPreStrikeImpulseToSecondNonActiveHolderAndSkipsUsedOotMaster() {
        // 3-player table: Alice acts (attacks Bob with Claws of the Dead agg hand strike);
        // Bob AND Carol both hold Rötschreck. Bob passes -> impulse MUST pass to Carol!
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_RAVNOS_8, 6); // has [PRO]
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView claws = t.spawnHandCard(t.alice(), CARD_CLAWS_OF_THE_DEAD);
        t.spawnHandCard(t.bob(), "101654");
        CardView carolRot = t.spawnHandCard(t.carol(), "101654");
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.carol().set(Attributes.MASTER_ACTIONS, 1);

        t.enterMinionPhase(t.alice());
        CombatView combat = t.bleedAndBlock(t.alice(), aliceVamp, t.bob(), bobVamp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Alice plays Claws of the Dead ([pro] -> aggravated hand strike), both choose HAND_STRIKE
        t.playCardAction(t.alice(), claws, 0, aliceVamp);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Pre-strike Rötschreck window opens with Bob first (next clockwise after active player Alice)
        assertThat(combat.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(combat.impulsePlayerId()).contains(t.bob().id());

        // Bob passes without playing Rötschreck -> impulse advances to Carol (2nd non-active holder)!
        t.passCombatImpulse(t.bob());
        assertThat(combat.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(combat.impulsePlayerId()).contains(t.carol().id());

        // Carol plays Rötschreck targeting Bob's vampire -> ends combat & sends bobVamp to torpor locked!
        t.playMaster(t.carol(), carolRot, Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.finishCombat();
        assertThat(bobVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(carolRot.attachedToId()).contains(bobVamp.id());
        assertThat(bobVamp.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThanOrEqualTo(1);

        // OUT_OF_TURN_MASTER_USED check: if Bob already used OOT master, pre-strike window skips directly to Carol!
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_RAVNOS_8, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_6, 5);
        CardView claws2 = t2.spawnHandCard(t2.alice(), CARD_CLAWS_OF_THE_DEAD);
        t2.spawnHandCard(t2.bob(), "101654");
        t2.spawnHandCard(t2.carol(), "101654");
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);
        t2.bob().set(Attributes.OUT_OF_TURN_MASTER_USED, true); // Already used OOT master!
        t2.carol().set(Attributes.MASTER_ACTIONS, 1);

        t2.enterMinionPhase(t2.alice());
        CombatView c2 = t2.bleedAndBlock(t2.alice(), a2, t2.bob(), b2);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.playCardAction(t2.alice(), claws2, 0, a2);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(c2.impulsePlayerId()).contains(t2.carol().id());
    }
}
