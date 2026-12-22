package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for Allies Shard 1 ({@code AllyCardsAtoQ.java},
 * 85 cards: {@code 102217 47th Street Royals} through {@code 101527 Qetu the Evil Doer}),
 * covering all 10 systemic ally engine fixes, all 30 defect remediations, and all 48 newly
 * implemented stubs across {@code AllyShard1StubHelpersAtoC}, {@code AllyShard1StubHelpersCtoG},
 * {@code AllyShard1StubHelpersGtoM}, and {@code AllyShard1StubHelpersMtoQ}.
 */
class AllyShard1AuditRegressionTest {

    // Verified KRCG crypt card IDs
    private static final String VAMP_AHRIMANE = "201051";           // Nettie Hale (Ahrimane)
    private static final String VAMP_ANARCH = "201669";             // Clara Hjortshoj (Anarch Tzimisce, cap 5, PRO)
    private static final String VAMP_BAALI_DAI_SUP = "200104";      // Annazir (Baali, DAI, Infernal)
    private static final String VAMP_BANU_HAQIM = "201095";         // Parmenides (Banu Haqim, cap 4)
    private static final String VAMP_BLACK_HAND = "200124";         // Appius Claudius Corvus (Lasombra, Black Hand)
    private static final String VAMP_BRUJAH = "201099";             // Paul Calderone (Brujah)
    private static final String VAMP_BRUJAH_ANTI = "201097";        // Patrick (Brujah antitribu, cap 4)
    private static final String VAMP_CAM_CAP8 = "201112";           // Petaniqua (Camarilla, cap 8+)
    private static final String VAMP_CARDINAL = "201150";           // Radu Bistri (Cardinal)
    private static final String VAMP_DAUGHTER = "200491";           // Gael Pilet (Daughter of Cacophony)
    private static final String VAMP_DEATH_SOUL_OBL = "201741";     // Ashur-uballit (Path of Death and the Soul, OBL)
    private static final String VAMP_DEATH_SOUL_THA = "201740";     // Anxo Vilela (Path of Death and the Soul, THA)
    private static final String VAMP_GANGREL = "201090";            // Panagos Levidis (Gangrel)
    private static final String VAMP_GANGREL_ANTI = "201123";       // Phillipe Rigaud (Gangrel antitribu)
    private static final String VAMP_GIOVANNI_NEC = "201209";       // Rudolfo Giovanni (Giovanni, NEC)
    private static final String VAMP_GURUHI = "201035";             // Nana Buruku (Guruhi)
    private static final String VAMP_HARBINGER_1 = "200019";        // Agaitas (Harbinger of Skulls, unique)
    private static final String VAMP_HARBINGER_2 = "200042";        // Alcoan (Harbinger of Skulls, unique)
    private static final String VAMP_HECATA_OBL = "201717";         // Alek Konig (Hecata, OBL)
    private static final String VAMP_IMBUED = "200656";             // Jack "Hannibal137" Harmon (Imbued Defender, cap 4)
    private static final String VAMP_ISHTARRI = "201091";           // Panya, The Wicked (Ishtarri)
    private static final String VAMP_KIASYD = "201120";             // Pherydima (Kiasyd)
    private static final String VAMP_LASOMBRA_OBT = "201575";       // Alicia Cortez (Lasombra, OBT)
    private static final String VAMP_MALKAVIAN_AUS = "200217";      // Brazil (Malkavian, aus)
    private static final String VAMP_MALKAVIAN_ANTI = "201106";     // Pearl (Malkavian antitribu)
    private static final String VAMP_MINISTRY = "201109";           // Pentweret (Ministry)
    private static final String VAMP_NOSFERATU = "200235";          // Calebros (Nosferatu)
    private static final String VAMP_NOSFERATU_ANTI = "201032";     // Nails (Nosferatu antitribu)
    private static final String VAMP_PANDER = "201075";             // Olga Triminov (Pander)
    private static final String VAMP_RAVNOS_CHI = "200490";         // Gabrin (Ravnos, chi)
    private static final String VAMP_SABBAT_CAP8_TRE_ANTI = "201100"; // Paul Cordwood (Sabbat Tremere antitribu, cap 8)
    private static final String VAMP_TOREADOR = "200107";           // Anson (Toreador, cap 8)
    private static final String VAMP_TOREADOR_ANTI = "201055";      // Nicholas Chang (Toreador antitribu)
    private static final String VAMP_TREMERE_4 = "201125";          // Pieter van Dorn (Tremere, cap 4)
    private static final String VAMP_TREMERE_6 = "201146";          // Quira, The Bitch Queen (Tremere, cap 6)
    private static final String VAMP_TZIMISCE_VIC = "200236";       // Caliban (Tzimisce, ANI AUS VIC)
    private static final String VAMP_VENTRUE_3 = "201539";          // Brock Sterling (Ventrue, cap 3)
    private static final String VAMP_VENTRUE_6 = "200040";          // Alan Sovereign (Ventrue, cap 6)
    private static final String VAMP_VENTRUE_ANTI_4 = "201114";     // Peter Blaine (Ventrue antitribu, cap 4)
    private static final String VAMP_VENTRUE_ANTI_8 = "201128";     // Polly Kay Fisher (Ventrue antitribu, cap 8)

    // Verified KRCG support library card IDs
    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (ranged weapon, 2 pool)
    private static final String CARD_GEHENNA_1 = "100011";          // Absimiliard's Army (Event: Gehenna)
    private static final String CARD_AID_FROM_BATS = "100029";      // Aid from Bats (Combat, [ani], 0 blood)
    private static final String CARD_ASSAULT_RIFLE = "100107";      // Assault Rifle (ranged weapon, 5 pool)
    private static final String CARD_GEHENNA_2 = "100148";          // Becoming of Ennoia (Event: Gehenna)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_BLUR = "100227";               // Blur (Combat, [cel], 1 blood)
    private static final String CARD_BUMS_RUSH = "100266";          // Bum's Rush (Action, enter combat)
    private static final String CARD_CALL_HUNGRY_DEAD = "100279";   // Call of the Hungry Dead (Mod, [nec], 0 blood)
    private static final String CARD_CELERITY_MASTER = "100312";    // Celerity (Master: Discipline)
    private static final String CARD_CHIMERSTRY_MASTER = "100342";  // Chimerstry (Master: Discipline)
    private static final String CARD_CLOAK_GATHERING = "100362";    // Cloak the Gathering (Mod, [obf], 0 blood)
    private static final String CARD_CONDEMNATION_MUTE = "100400";  // Condemnation: Mute (Action, [dai]/[chi], 0 blood)
    private static final String CARD_DEEP_SONG = "100515";          // Deep Song (Action, [ani], 0 blood)
    private static final String CARD_DOMINATE_MASTER = "100572";    // Dominate (Master: Discipline)
    private static final String CARD_DUST_UP = "100597";            // Dust Up (Combat, Anarch, [ani]/[cel]/[pot], 0 blood)
    private static final String CARD_ENHANCED_SENSES = "100644";    // Enhanced Senses (Reaction, [aus], 0 blood)
    private static final String CARD_FATUUS_MASTERY = "100708";     // Fatuus Mastery (Action, [chi], 0 blood)
    private static final String CARD_FLAMETHROWER = "100742";       // Flamethrower (ranged agg weapon, 4 pool)
    private static final String CARD_HACKERSPACE = "100876";        // Hackerspace (Master: location, COUNTERS)
    private static final String CARD_IVORY_BOW = "101014";          // Ivory Bow (unique ranged agg weapon, 1 pool)
    private static final String CARD_JS_SIMMONS = "101015";         // J. S. Simmons, Esq. (Retainer, unique)
    private static final String CARD_KINE_RESOURCES = "101056";     // Kine Resources Contested (Political Action)
    private static final String CARD_LAPTOP = "101073";             // Laptop Computer (non-unique equip, 1 pool)
    private static final String CARD_SHROUD_NIGHT = "101775";       // Shroud of Night (Mod, [obt], 0 blood)
    private static final String CARD_SIDESLIP = "101779";           // Sideslip (Combat, [cel], 0 blood)
    private static final String CARD_SPIRIT_MARIONETTE = "101848";  // Spirit Marionette (Action, [obe], 0 blood)
    private static final String CARD_SPORT_BIKE = "101856";         // Sport Bike (non-unique Vehicle equip, 1 pool)
    private static final String CARD_TORN_SIGNPOST = "101993";      // Torn Signpost (Combat, [pot], 0 blood)
    private static final String CARD_VENTRUE_HQ = "102109";         // Ventrue Headquarters (Master: unique location)
    private static final String CARD_VENTRUE_INVESTMENT = "102110"; // Ventrue Investment (Master: Investment, BLOOD, burns@0)
    private static final String CARD_VESSEL = "102113";             // Vessel (Master: trifle)

    // Ally Shard 1 card IDs (85 cards)
    private static final String ALLY_47TH_STREET_ROYALS = "102217";
    private static final String ALLY_AARON_FLETCHER = "102367";
    private static final String ALLY_ABYSSAL_HUNTER = "100014";
    private static final String ALLY_AGGRESSIVE_CORPSE = "102286";
    private static final String ALLY_AKHENATEN = "100033";
    private static final String ALLY_ALIA = "100039";
    private static final String ALLY_AMAM = "100042";
    private static final String ALLY_AMBROSIUS = "100044";
    private static final String ALLY_ANANASI = "100051";
    private static final String ALLY_ARCANE_APPRAISER = "100080";
    private static final String ALLY_ARCANUM_INVESTIGATOR = "100083";
    private static final String ALLY_ARMS_DEALER = "100090";
    private static final String ALLY_ASANBONSAM_GHOUL = "100103";
    private static final String ALLY_BIMA = "100160";
    private static final String ALLY_BLACK_SPIRAL_BUDDY = "100170";
    private static final String ALLY_BONE_SHAMBLER = "102293";
    private static final String ALLY_BRIGITTE_GEBAUER = "100254";
    private static final String ALLY_THE_BRUISERS = "100259";
    private static final String ALLY_CAIAPHAS_SMITH = "100276";
    private static final String ALLY_CARLTON_VAN_WYK = "100298";
    private static final String ALLY_CITY_STAR_TAXI = "102234";
    private static final String ALLY_CORRUPT_CONSTRUCTION = "100429";
    private static final String ALLY_COURIER = "100434";
    private static final String ALLY_CRY_WOLF = "100475";
    private static final String ALLY_CAOERA = "102372";
    private static final String ALLY_DARK_WEB_PROCURER = "102235";
    private static final String ALLY_DAUNTAIN_BLACK_MAGICIAN = "100500";
    private static final String ALLY_DEVIKI_PRASANTA = "100536";
    private static final String ALLY_DOUBLE_DEUCE = "102220";
    private static final String ALLY_DRAEVEN_SOFTFOOT = "100579";
    private static final String ALLY_ECCENTRIC_BILLIONAIRE = "100607";
    private static final String ALLY_ECTU_OPERATIVE = "102237";
    private static final String ALLY_EMERALD_LEGIONNAIRE = "100634";
    private static final String ALLY_ESCAPED_MENTAL_PATIENT = "100661";
    private static final String ALLY_FATHER_ANTHONY = "102380";
    private static final String ALLY_FELIX_FIX_HESSIAN = "100719";
    private static final String ALLY_FIORELLA = "102322";
    private static final String ALLY_FREAKISH_CONGLOMERATION = "102324";
    private static final String ALLY_GARGOYLE_SLAVE = "100808";
    private static final String ALLY_GHOULED_STREET_THUG = "100821";
    private static final String ALLY_GHOULS_PLAZA_MORERIA = "100822";
    private static final String ALLY_GIANNA_DI_CANNETO = "100823";
    private static final String ALLY_GIULIA_GIOVANNI = "100832";
    private static final String ALLY_GOTH_BAND = "100844";
    private static final String ALLY_GRAVEBOUND_DRONE = "102326";
    private static final String ALLY_GREGORY_WINTER = "100855";
    private static final String ALLY_GREY_THORNE = "100858";
    private static final String ALLY_GUARDIAN_GHOUL = "100867";
    private static final String ALLY_GYPSIES = "100875";
    private static final String ALLY_HARZOMATUILI = "100890";
    private static final String ALLY_HEARTRENDER = "102327";
    private static final String ALLY_HELLHOUND = "100911";
    private static final String ALLY_HERALD_OF_TOPHETH = "100912";
    private static final String ALLY_HEXAPED = "100914";
    private static final String ALLY_HIGH_TOP = "100929";
    private static final String ALLY_IARA = "102382";
    private static final String ALLY_IMPUNDULU = "100966";
    private static final String ALLY_INFERNAL_SERVITOR = "100981";
    private static final String ALLY_INFORMANT = "100983";
    private static final String ALLY_KHEREBUTU = "101047";
    private static final String ALLY_THE_KNIGHTS = "101063";
    private static final String ALLY_LEONARDO = "101094";
    private static final String ALLY_LOYAL_STREET_GANG = "101129";
    private static final String ALLY_MARIJAVA_THUGGEE = "101165";
    private static final String ALLY_MEHEMET = "101194";
    private static final String ALLY_MEMBER_OF_ENTOURAGE = "101197";
    private static final String ALLY_MICHAEL_HARRIS = "102239";
    private static final String ALLY_MOISE_KASAVUBU = "101231";
    private static final String ALLY_MUDDLED_VAMPIRE_HUNTER = "101250";
    private static final String ALLY_MULHER_DE_BRANCO = "102386";
    private static final String ALLY_MYLAN_HORSEED = "101261";
    private static final String ALLY_NEIGHBORHOOD_WATCH = "101270";
    private static final String ALLY_NEPHANDUS = "101272";
    private static final String ALLY_NEPHREN_KA = "101273";
    private static final String ALLY_NOCTURN = "101293";
    private static final String ALLY_OHOYO_HOPOKSIA = "101317";
    private static final String ALLY_ORDER_OF_HERMES = "101329";
    private static final String ALLY_OSSIAN = "101333";
    private static final String ALLY_OUTCAST_MAGE = "101337";
    private static final String ALLY_POLITICAL_ALLY = "101411";
    private static final String ALLY_POLITICAL_ANTAGONIST = "101412";
    private static final String ALLY_PONTICULUS = "101419";
    private static final String ALLY_PROCURER = "101491";
    private static final String ALLY_PUPPETEER = "101519";
    private static final String ALLY_QETU = "101527";

    private static boolean isActionUsable(CardTestHarness t, String actionId, View provider, View subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().findById(actionId).orElseThrow();
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    private static List<UUID> currentEntityCandidates(GameActionView ga) {
        ArgumentPromptSpec spec = ga.argumentPromptSpec().orElseThrow();
        assertThat(spec).isInstanceOf(ArgumentPromptSpec.EntityChoiceSpec.class);
        return ((ArgumentPromptSpec.EntityChoiceSpec) spec).candidateIds();
    }

    private static String firstEnterCombatActionId(CardView ally) {
        return ally.card().gameActionIds().stream()
                .filter(id -> ally.game().gameActionDefinitions().findById(id)
                        .flatMap(def -> ally.game().actionDefinitions().findById(def.id()))
                        .map(ad -> ad.actionKind() == ActionKind.ENTER_COMBAT)
                        .orElse(false))
                .findFirst()
                .orElseThrow();
    }

    private static void fillHandToHandSize(CardTestHarness t, PlayerView player) {
        int handSize = player.effectiveHandSize();
        while (player.hand().size() < handSize) {
            t.spawnHandCard(player, CARD_VESSEL);
        }
    }

    // =========================================================================
    // 0. Catalog & Systemic Ally Engine Fixes (All 10)
    // =========================================================================

    @Test
    void all85AllyShard1CardsRegisteredAndImplementedWithAuditedTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard1Ids = List.of(
                // A–C (24)
                ALLY_47TH_STREET_ROYALS, ALLY_AARON_FLETCHER, ALLY_ABYSSAL_HUNTER, ALLY_AGGRESSIVE_CORPSE,
                ALLY_AKHENATEN, ALLY_ALIA, ALLY_AMAM, ALLY_AMBROSIUS, ALLY_ANANASI, ALLY_ARCANE_APPRAISER,
                ALLY_ARCANUM_INVESTIGATOR, ALLY_ARMS_DEALER, ALLY_ASANBONSAM_GHOUL, ALLY_BIMA,
                ALLY_BLACK_SPIRAL_BUDDY, ALLY_BONE_SHAMBLER, ALLY_BRIGITTE_GEBAUER, ALLY_THE_BRUISERS,
                ALLY_CAIAPHAS_SMITH, ALLY_CARLTON_VAN_WYK, ALLY_CITY_STAR_TAXI, ALLY_CORRUPT_CONSTRUCTION,
                ALLY_COURIER, ALLY_CRY_WOLF,
                // C–G (24)
                ALLY_CAOERA, ALLY_DARK_WEB_PROCURER, ALLY_DAUNTAIN_BLACK_MAGICIAN, ALLY_DEVIKI_PRASANTA,
                ALLY_DOUBLE_DEUCE, ALLY_DRAEVEN_SOFTFOOT, ALLY_ECCENTRIC_BILLIONAIRE, ALLY_ECTU_OPERATIVE,
                ALLY_EMERALD_LEGIONNAIRE, ALLY_ESCAPED_MENTAL_PATIENT, ALLY_FATHER_ANTHONY, ALLY_FELIX_FIX_HESSIAN,
                ALLY_FIORELLA, ALLY_FREAKISH_CONGLOMERATION, ALLY_GARGOYLE_SLAVE, ALLY_GHOULED_STREET_THUG,
                ALLY_GHOULS_PLAZA_MORERIA, ALLY_GIANNA_DI_CANNETO, ALLY_GIULIA_GIOVANNI, ALLY_GOTH_BAND,
                ALLY_GRAVEBOUND_DRONE, ALLY_GREGORY_WINTER, ALLY_GREY_THORNE, ALLY_GUARDIAN_GHOUL,
                // G–M (22)
                ALLY_GYPSIES, ALLY_HARZOMATUILI, ALLY_HEARTRENDER, ALLY_HELLHOUND, ALLY_HERALD_OF_TOPHETH,
                ALLY_HEXAPED, ALLY_HIGH_TOP, ALLY_IARA, ALLY_IMPUNDULU, ALLY_INFERNAL_SERVITOR, ALLY_INFORMANT,
                ALLY_KHEREBUTU, ALLY_THE_KNIGHTS, ALLY_LEONARDO, ALLY_LOYAL_STREET_GANG, ALLY_MARIJAVA_THUGGEE,
                ALLY_MEHEMET, ALLY_MEMBER_OF_ENTOURAGE, ALLY_MICHAEL_HARRIS, ALLY_MOISE_KASAVUBU,
                ALLY_MUDDLED_VAMPIRE_HUNTER, ALLY_MULHER_DE_BRANCO,
                // M–Q (15)
                ALLY_MYLAN_HORSEED, ALLY_NEIGHBORHOOD_WATCH, ALLY_NEPHANDUS, ALLY_NEPHREN_KA, ALLY_NOCTURN,
                ALLY_OHOYO_HOPOKSIA, ALLY_ORDER_OF_HERMES, ALLY_OSSIAN, ALLY_OUTCAST_MAGE, ALLY_POLITICAL_ALLY,
                ALLY_POLITICAL_ANTAGONIST, ALLY_PONTICULUS, ALLY_PROCURER, ALLY_PUPPETEER, ALLY_QETU);
        assertThat(shard1Ids).hasSize(85);

        for (String id : shard1Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isAlly()).as("Card %s isAlly", id).isTrue();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Systemic fix #5: multi-subtype appending (both Mortal AND Operation Antigen preserved)
        Card ectu = t.cards().byId(ALLY_ECTU_OPERATIVE);
        assertThat(ectu.hasSubtype("Mortal")).isTrue();
        assertThat(ectu.hasSubtype("Operation Antigen")).isTrue();
        Card michael = t.cards().byId(ALLY_MICHAEL_HARRIS);
        assertThat(michael.hasSubtype("Mortal")).isTrue();
        assertThat(michael.hasSubtype("Operation Antigen")).isTrue();

        // Systemic fix #10: fixed non-unique metadata, removed bogus Gargoyle creature subtype, traits
        assertThat(t.cards().byId(ALLY_DARK_WEB_PROCURER).isUnique()).isFalse();
        assertThat(t.cards().byId(ALLY_EMERALD_LEGIONNAIRE).isUnique()).isFalse();
        assertThat(t.cards().byId(ALLY_GARGOYLE_SLAVE).hasSubtype("Gargoyle creature")).isFalse();
        assertThat(t.cards().byId(ALLY_GARGOYLE_SLAVE).get(Card.SUBTYPE)).isNull();
        assertThat(t.cards().byId(ALLY_ALIA).hasSubtype("Dhampir")).isTrue();
        assertThat(t.cards().byId(ALLY_HERALD_OF_TOPHETH).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(ALLY_HERALD_OF_TOPHETH).isInfernal()).isTrue();
        assertThat(t.cards().byId(ALLY_NOCTURN).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(ALLY_INFERNAL_SERVITOR).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(ALLY_OSSIAN).isRedList()).isTrue();
        assertThat(t.cards().byId(ALLY_DRAEVEN_SOFTFOOT).isBurnOption()).isTrue();
        assertThat(t.cards().byId(ALLY_HELLHOUND).cannotAct()).isTrue();
        assertThat(t.cards().byId(ALLY_MEMBER_OF_ENTOURAGE).cannotAct()).isTrue();
        assertThat(t.cards().byId(ALLY_PONTICULUS).cannotAct()).isTrue();
        assertThat(t.cards().byId(ALLY_INFORMANT).cannotAct()).isTrue();
        assertThat(t.cards().byId(ALLY_INFORMANT).cannotBlock()).isTrue();
        assertThat(t.cards().byId(ALLY_CAIAPHAS_SMITH).cannotBleed()).isTrue();

        // Flight granted via AttributeEffect on Impundulu and Herald of Topheth
        CardView impundulu = t.spawnAlly(t.alice(), ALLY_IMPUNDULU, 1);
        CardView herald = t.spawnAlly(t.alice(), ALLY_HERALD_OF_TOPHETH, 5);
        assertThat(impundulu.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(herald.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
    }

    @Test
    void systemicRecruitActionKindReadyPlacementAndSameTurnNonActionAbilities() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView brujah = t.spawnVampire(t.alice(), VAMP_BRUJAH, 5);
        CardView gangrel = t.spawnVampire(t.alice(), VAMP_GANGREL, 5);
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_RAVNOS_CHI, 5);
        CardView ravnos2 = t.spawnVampire(t.alice(), VAMP_RAVNOS_CHI, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        CardView royalsHand = t.spawnHandCard(t.alice(), ALLY_47TH_STREET_ROYALS);
        CardView deuceHand = t.spawnHandCard(t.alice(), ALLY_DOUBLE_DEUCE);
        CardView taxiHand = t.spawnHandCard(t.alice(), ALLY_CITY_STAR_TAXI);

        t.enterMinionPhase(t.alice());

        // 1. Recruit actions carry ActionKind.RECRUIT (47th Street Royals & Double Deuce)
        t.playFirstUsableAction(t.alice(), brujah, royalsHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();

        // 2. Recruited ally enters Region.READY immediately with PROHIBITED_ACTIONS_THIS_TURN="*" & STARTING_LIFE
        assertThat(royalsHand.region()).isEqualTo(Region.READY);
        assertThat(royalsHand.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN)).contains("*");
        assertThat(royalsHand.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(2);
        assertThat(isActionUsable(t, StandardGameActions.BLEED, null, royalsHand)).isFalse();

        // Double Deuce recruit also uses ActionKind.RECRUIT & enters READY with STARTING_LIFE=3
        t.playFirstUsableAction(t.alice(), gangrel, deuceHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        assertThat(deuceHand.region()).isEqualTo(Region.READY);
        assertThat(deuceHand.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(3);

        // 3. Newly recruited ally CAN immediately lock for non-action abilities ([ANK 20180517])
        t.playFirstUsableAction(t.alice(), ravnos, taxiHand);
        t.resolveCurrentActionUnblocked();
        assertThat(taxiHand.region()).isEqualTo(Region.READY);
        assertThat(taxiHand.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN)).contains("*");

        t.declareBleed(t.alice(), ravnos2);
        t.passActionImpulse(t.alice());
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 4);
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_CITY_STAR_TAXI + ":stealth", taxiHand, ravnos2)).isTrue();
        t.playAction(t.alice(), ALLY_CITY_STAR_TAXI + ":stealth", ravnos2, taxiHand);
        assertThat(taxiHand.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // 4. In-play ally actions (Leonardo, Procurer) are NOT classified as ActionKind.RECRUIT
        CardView leonardo = t.spawnAlly(t.alice(), ALLY_LEONARDO, 2);
        CardView procurer = t.spawnAlly(t.alice(), ALLY_PROCURER, 1);
        t.playAction(t.alice(), ALLY_LEONARDO + ":add_blood", leonardo, leonardo,
                Arg.of(Attributes.TARGET_MINION, brujah));
        assertThat(t.currentAction().actionKind()).isNotEqualTo(ActionKind.RECRUIT);
        // Self-targeted (D) action has isDirected() == false ([ANK 20180917])
        assertThat(t.currentAction().isDirected()).isFalse();
        t.resolveCurrentActionUnblocked();

        t.playAction(t.alice(), ALLY_PROCURER + ":add_blood", procurer, procurer,
                Arg.of(Attributes.TARGET_MINION, brujah));
        assertThat(t.currentAction().actionKind()).isNotEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();

        // Leonardo targeting opponent's vampire IS directed
        leonardo.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_LEONARDO + ":add_blood", leonardo, leonardo,
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void systemicCannotActCannotBlockCannotBleedAndBurnPermanentHooks() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hellhound = t.spawnAlly(t.alice(), ALLY_HELLHOUND, 2);
        CardView entourage = t.spawnAlly(t.alice(), ALLY_MEMBER_OF_ENTOURAGE, 2);
        CardView ponticulus = t.spawnAlly(t.alice(), ALLY_PONTICULUS, 1);
        CardView caiaphas = t.spawnAlly(t.alice(), ALLY_CAIAPHAS_SMITH, 2);
        CardView informant = t.spawnAlly(t.bob(), ALLY_INFORMANT, 1);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView laptop = t.spawnHandCard(t.alice(), CARD_LAPTOP);
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);

        t.enterMinionPhase(t.alice());

        // Card.cannotAct() blocks ALL ACTION definitions (innate BLEED, equip from hand, Bum's Rush)
        for (CardView cannotActAlly : List.of(hellhound, entourage, ponticulus)) {
            assertThat(isActionUsable(t, StandardGameActions.BLEED, null, cannotActAlly)).isFalse();
            assertThat(t.usableActions(laptop, cannotActAlly)).isEmpty();
            assertThat(t.usableActions(bumsRush, cannotActAlly)).isEmpty();
        }

        // Card.cannotBleed() blocks BLEED on Caiaphas Smith while allowing non-bleed actions (Bum's Rush)
        assertThat(isActionUsable(t, StandardGameActions.BLEED, null, caiaphas)).isFalse();
        assertThat(t.usableActions(bumsRush, caiaphas)).isNotEmpty();

        // Card.cannotBlock() blocks Informant from blocking
        t.playFirstUsableAction(t.alice(), caiaphas, bumsRush, Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(t.currentAction().isBlockingForbidden(informant)).isTrue();
        t.resolveCurrentActionUnblocked();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // burnPermanentToAshHeap dispatches CARD_BURNED (Qetu shuffles) & clears transient attrs
        CardView qetu = t.spawnAlly(t.alice(), ALLY_QETU, 3);
        qetu.set(Attributes.LOCKED, true);
        qetu.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
        StandardGameActions.burnPermanentToAshHeap(t.game(), qetu);
        t.game().handleAllEvents();
        assertThat(qetu.region()).isEqualTo(Region.LIBRARY);
        assertThat(qetu.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(qetu.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN)).isEmpty();
    }

    // =========================================================================
    // 1. A–C Cards (24 Cards)
    // =========================================================================

    @Test
    void fortySeventhStreetRoyalsAndAaronFletcher() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BRUJAH, 5);
        bobVamp.set(Attributes.BLEED_AMOUNT, 4);
        CardView royals = t.spawnAlly(t.alice(), ALLY_47TH_STREET_ROYALS, 2);

        // 47th Street Royals: burn to reduce incoming bleed by 3
        t.enterMinionPhase(t.bob());
        int alicePoolBefore = t.alice().pool();
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_47TH_STREET_ROYALS + ":reduce_bleed", royals, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_47TH_STREET_ROYALS + ":reduce_bleed", t.alice(), royals);
        assertThat(royals.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Aaron Fletcher: store up to 3 equipment face down on enter play + +1 stealth equip from Aaron
        CardView aaronHand = t.spawnHandCard(t.alice(), ALLY_AARON_FLETCHER);
        CardView laptopHand = t.spawnHandCard(t.alice(), CARD_LAPTOP);
        CardView bikeAsh = t.spawnAshHeapCard(t.alice(), CARD_SPORT_BIKE);
        CardView magnumAsh = t.spawnAshHeapCard(t.alice(), CARD_MAGNUM);
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), aliceVamp, aaronHand);
        t.resolveCurrentActionUnblocked();

        // Follow-up prompt opens to store up to 3 equipment from hand/ash heap
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_AARON_FLETCHER + ":store_equipment");
        t.provideArg(t.alice(), Attributes.TARGET_CARD_2,
                laptopHand.id() + "," + bikeAsh.id() + "," + magnumAsh.id());
        t.passCancelWindow();

        assertThat(laptopHand.region()).isEqualTo(Region.REMOVED);
        assertThat(laptopHand.optionalBoolean(Attributes.AARON_STORED_EQUIPMENT, false)).isTrue();
        assertThat(bikeAsh.attachedToId()).contains(aaronHand.id());
        assertThat(magnumAsh.attachedToId()).contains(aaronHand.id());

        // Another minion controlled by Alice equips stored equipment from Aaron at +1 stealth
        CardView aliceVamp2 = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 4);
        int poolBeforeEquip = t.alice().pool();
        t.playAction(t.alice(), ALLY_AARON_FLETCHER + ":equip", aliceVamp2, aaronHand,
                Arg.of(Attributes.TARGET_CARD, laptopHand));
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.EQUIP);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(laptopHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(laptopHand.attachedToId()).contains(aliceVamp2.id());
        assertThat(t.alice().pool()).isEqualTo(poolBeforeEquip - 1);
    }

    @Test
    void abyssalHunterActionUnlockDamageAndRangedAggravatedBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceLasombra = t.spawnVampire(t.alice(), VAMP_LASOMBRA_OBT, 5);
        CardView hunter = t.spawnAlly(t.alice(), ALLY_ABYSSAL_HUNTER, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView ivoryBow = t.attachInPlayCard(t.bob(), bobVamp, CARD_IVORY_BOW);

        // (D) 1-damage action on any ready minion
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), ALLY_ABYSSAL_HUNTER + ":inflict_damage", hunter, hunter,
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Unlock phase: inflicts 1 damage on controlled ready vampire (auto-targets single vampire)
        int lasombraBlood = aliceLasombra.optionalInteger(Attributes.BLOOD, 0);
        t.advanceToNextUnlock(t.alice());
        assertThat(aliceLasombra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(lasombraBlood - 1);

        // Combat: ranged aggravated damage (Ivory Bow) burns Abyssal Hunter even at close range ([PIB 20110818])
        CombatView combat = t.startCombatAtStep(hunter, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        combat.setRange(CombatRange.CLOSE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseWeaponStrike(t.bob(), ivoryBow);
        t.finishCombat();
        assertThat(hunter.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void akhenatenAliaAndAmam() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView akhenaten = t.spawnAlly(t.alice(), ALLY_AKHENATEN, 3);
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        CardView callHungryDead = t.spawnHandCard(t.alice(), CARD_CALL_HUNGRY_DEAD);

        // Akhenaten: plays basic [nec] as 3-cap vampire (Call of the Hungry Dead when blocked/blocking)
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), akhenaten);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobMinistry);
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(callHungryDead, akhenaten)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), akhenaten, callHungryDead);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Akhenaten: aggravated hand damage against Ministry
        CombatView aggCombat = t.startCombatAtStep(akhenaten, bobMinistry, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(bobMinistry).damageType()).isEqualTo(DamageType.AGGRAVATED);
        t.finishCombat();

        // Akhenaten: (D) burn self + prey's Ministry; Akhenaten shuffles into owner's library on burn
        akhenaten.set(Attributes.LOCKED, false);
        CardView bobMinistry2 = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        t.playAction(t.alice(), ALLY_AKHENATEN + ":burn_ministry", akhenaten, akhenaten,
                Arg.of(Attributes.TARGET_MINION, bobMinistry2));
        t.resolveCurrentActionUnblocked();
        assertThat(bobMinistry2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(akhenaten.region()).isEqualTo(Region.LIBRARY);

        // Alia: requires 2+ Gehenna events in play to recruit
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView aliaHand = t.spawnHandCard(t.alice(), ALLY_ALIA);
        assertThat(t.usableActions(aliaHand, aliceVamp)).isEmpty();
        t.spawnInPlayCard(t.alice(), CARD_GEHENNA_1);
        assertThat(t.usableActions(aliaHand, aliceVamp)).isEmpty();
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA_2);
        assertThat(t.usableActions(aliaHand, aliceVamp)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), aliceVamp, aliaHand);
        t.resolveCurrentActionUnblocked();
        assertThat(aliaHand.region()).isEqualTo(Region.READY);

        // Alia: plays [aus]/[obe] as vampire, +1 stealth own torpor rescue, +1 pool directed surcharge
        aliaHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        CardView spiritMarionette = t.spawnHandCard(t.alice(), CARD_SPIRIT_MARIONETTE);
        assertThat(t.usableActions(spiritMarionette, aliaHand)).isNotEmpty();
        CardView torporVamp = t.spawnTorporVampire(t.alice(), VAMP_VENTRUE_3, 2);
        t.playAction(t.alice(), ALLY_ALIA + ":rescue", aliaHand, aliaHand,
                Arg.of(Attributes.TARGET_MINION, torporVamp));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(torporVamp.region()).isEqualTo(Region.READY);

        // Alia: +1 pool surcharge on directed action targeting her
        CardView bobBumsRush = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        CardView bobAttacker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        t.enterMinionPhase(t.bob());
        int bobPoolBefore = t.bob().pool();
        t.playFirstUsableAction(t.bob(), bobAttacker, bobBumsRush, Arg.of(Attributes.TARGET_MINION, aliaHand));
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Amam: burn torpor vamp for +1 life, combat opponent burn +1 life, shuffle on burn
        t.enterMinionPhase(t.alice());
        CardView amam = t.spawnAlly(t.alice(), ALLY_AMAM, 3);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        t.playAction(t.alice(), ALLY_AMAM + ":burn_torpor", amam, amam,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(amam.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Amam gains +1 life when combat opponent burns
        CardView bobWeakAlly = t.spawnAlly(t.bob(), ALLY_LOYAL_STREET_GANG, 1);
        bobWeakAlly.set(Attributes.STRENGTH, 0);
        t.startCombatAtStep(amam, bobWeakAlly, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobWeakAlly.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(amam.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);

        // Amam shuffles into library when burned
        StandardGameActions.burnPermanentToAshHeap(t.game(), amam);
        t.game().handleAllEvents();
        assertThat(amam.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void ambrosiusAnanasiArcaneAppraiserAndArmsDealer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceGiovanni = t.spawnVampire(t.alice(), VAMP_GIOVANNI_NEC, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Ambrosius: reanimate retainer from ash heap with 3 pathos counters + unlock decay/RFG + non-agg immunity
        CardView ambrosius = t.spawnAlly(t.alice(), ALLY_AMBROSIUS, 2);
        CardView retainerAsh = t.spawnAshHeapCard(t.alice(), CARD_JS_SIMMONS);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), ALLY_AMBROSIUS + ":reanimate_retainer", ambrosius, ambrosius,
                Arg.of(Attributes.TARGET_CARD, retainerAsh),
                Arg.of(Attributes.TARGET_MINION, aliceGiovanni));
        t.resolveCurrentActionUnblocked();
        assertThat(retainerAsh.region()).isEqualTo(Region.IN_PLAY);
        assertThat(retainerAsh.attachedToId()).contains(aliceGiovanni.id());
        assertThat(retainerAsh.optionalInteger(Attributes.AMBROSIUS_PATHOS_COUNTERS, 0)).isEqualTo(3);

        // 3 unlock phases decay pathos counters 3 -> 2 -> 1 -> REMOVED
        t.advanceToNextUnlock(t.alice());
        assertThat(retainerAsh.optionalInteger(Attributes.AMBROSIUS_PATHOS_COUNTERS, 0)).isEqualTo(2);
        t.advanceToNextUnlock(t.alice());
        assertThat(retainerAsh.optionalInteger(Attributes.AMBROSIUS_PATHOS_COUNTERS, 0)).isEqualTo(1);
        t.advanceToNextUnlock(t.alice());
        assertThat(retainerAsh.region()).isEqualTo(Region.REMOVED);

        // Ambrosius immune to non-aggravated combat damage
        t.startCombatAtStep(bobVamp, ambrosius, CombatStep.CHOOSE_STRIKES, t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(ambrosius.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Ananasi Vampirephile: once/turn [ani] play, maneuver, press-step burn 1 life + next-round range lock
        t.enterMinionPhase(t.alice());
        CardView guruhi = t.spawnVampire(t.alice(), VAMP_GURUHI, 5);
        CardView ananasiHand = t.spawnHandCard(t.alice(), ALLY_ANANASI);
        t.playFirstUsableAction(t.alice(), guruhi, ananasiHand);
        t.resolveCurrentActionUnblocked();
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());

        CardView deepSong1 = t.spawnHandCard(t.alice(), CARD_DEEP_SONG);
        CardView deepSong2 = t.spawnHandCard(t.alice(), CARD_DEEP_SONG);
        assertThat(t.usableActions(deepSong1, ananasiHand)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), ananasiHand, deepSong1);
        t.resolveCurrentActionUnblocked();
        ananasiHand.set(Attributes.LOCKED, false);
        // Second [ani] card in same turn is forbidden
        assertThat(t.usableActions(deepSong2, ananasiHand)).isEmpty();

        // Ananasi press-step burns 1 life and sets next-round range lock
        CombatView anaCombat = t.startCombatAtStep(ananasiHand, bobVamp, CombatStep.PRESS, t.alice());
        t.playAction(t.alice(), ALLY_ANANASI + ":press_set_range", ananasiHand, ananasiHand,
                Arg.of(Attributes.OPTION, CombatRange.LONG.name()));
        assertThat(ananasiHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(anaCombat.optionalString(Attributes.NEXT_ROUND_RANGE_LOCK)).isPresent();
        anaCombat.enterEndOfCombat();
        t.finishCombat();

        // Arcane Appraiser: move equip from torpor vamp + burn duplicate unique equipment
        t.enterMinionPhase(t.alice());
        CardView appraiser = t.spawnAlly(t.alice(), ALLY_ARCANE_APPRAISER, 1);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        CardView bow1 = t.attachInPlayCard(t.bob(), bobTorpor, CARD_IVORY_BOW);
        t.playAction(t.alice(), ALLY_ARCANE_APPRAISER + ":move_equip", appraiser, appraiser,
                Arg.of(Attributes.TARGET_CARD, bow1),
                Arg.of(Attributes.TARGET_MINION_2, aliceGiovanni));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bow1.attachedToId()).contains(aliceGiovanni.id());

        // Moving a duplicate unique equipment burns it
        appraiser.set(Attributes.LOCKED, false);
        CardView bow2 = t.attachInPlayCard(t.bob(), bobTorpor, CARD_IVORY_BOW);
        t.playAction(t.alice(), ALLY_ARCANE_APPRAISER + ":move_equip", appraiser, appraiser,
                Arg.of(Attributes.TARGET_CARD, bow2),
                Arg.of(Attributes.TARGET_MINION_2, guruhi));
        t.resolveCurrentActionUnblocked();
        assertThat(bow2.region()).isEqualTo(Region.ASH_HEAP);

        // Arms Dealer: resolve-time weapon search + mandatory discard
        CardView dealer = t.spawnAlly(t.alice(), ALLY_ARMS_DEALER, 1);
        CardView magnumLib = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        CardView fillerHand = t.spawnHandCard(t.alice(), CARD_VESSEL);
        fillHandToHandSize(t, t.alice());
        t.playAction(t.alice(), ALLY_ARMS_DEALER + ":find_weapon", dealer, dealer);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_ARMS_DEALER + ":choose_weapon");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, magnumLib);
        t.passCancelWindow();
        assertThat(magnumLib.region()).isEqualTo(Region.HAND);
        // Mandatory discard prompt opens immediately after
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_ARMS_DEALER + ":discard");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, fillerHand);
        t.passCancelWindow();
        assertThat(fillerHand.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void bimaBlackSpiralBuddyBoneShamblerAndBrigitteGebauer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministry = t.spawnVampire(t.alice(), VAMP_MINISTRY, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);

        // Bima: attach Master: Discipline from hand on enter play, or burn if none; plays attached disc as vamp
        t.enterMinionPhase(t.alice());
        CardView bima1 = t.spawnHandCard(t.alice(), ALLY_BIMA);
        t.playFirstUsableAction(t.alice(), ministry, bima1);
        t.resolveCurrentActionUnblocked();
        // No Master: Discipline in hand -> Bima burns immediately
        assertThat(bima1.region()).isEqualTo(Region.ASH_HEAP);

        ministry.set(Attributes.LOCKED, false);
        CardView bima2 = t.spawnHandCard(t.alice(), ALLY_BIMA);
        CardView celMaster = t.spawnHandCard(t.alice(), CARD_CELERITY_MASTER);
        t.playFirstUsableAction(t.alice(), ministry, bima2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_BIMA + ":attach_discipline");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, celMaster);
        t.passCancelWindow();
        assertThat(bima2.region()).isEqualTo(Region.READY);
        assertThat(celMaster.attachedToId()).contains(bima2.id());

        // Bima can play basic [cel] card (Sideslip) as vampire
        CardView sideslip = t.spawnHandCard(t.alice(), CARD_SIDESLIP);
        t.startCombatAtStep(bima2, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(t.usableActions(sideslip, bima2)).isNotEmpty();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Black Spiral Buddy: mandatory limited additional strike each round ([PIB 20121028])
        CardView bsb = t.spawnAlly(t.alice(), ALLY_BLACK_SPIRAL_BUDDY, 3);
        bobVamp.set(Attributes.BLOOD, 5);
        CombatView bsbCombat = t.startCombatAtStep(bsb, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> mandatory limited additional strike pass 1
        // Automatically enters strike pass 1 for mandatory limited additional strike
        assertThat(bsbCombat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(bsbCombat.strikePass()).isEqualTo(1);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Bone Shambler: self .gameAction abilities, pre-resolution guard, ready Hecata only
        t.enterMinionPhase(t.alice());
        CardView hecataReady = t.spawnVampire(t.alice(), VAMP_HECATA_OBL, 5);
        CardView hecataTorpor = t.spawnTorporVampire(t.alice(), VAMP_HECATA_OBL, 3);
        CardView shambler1 = t.spawnAlly(t.alice(), ALLY_BONE_SHAMBLER, 1);
        shambler1.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        CardView shambler2 = t.spawnAlly(t.alice(), ALLY_BONE_SHAMBLER, 1);

        t.declareBleed(t.alice(), shambler1);
        assertThat(isActionUsable(t, ALLY_BONE_SHAMBLER + ":lock_shambler", shambler1, shambler1)).isTrue();
        t.playAction(t.alice(), ALLY_BONE_SHAMBLER + ":lock_shambler", shambler1, shambler1,
                Arg.of(Attributes.TARGET_MINION, shambler2));
        assertThat(shambler2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);

        // [OBL] burn ready Hecata blood only (excludes torpor Hecata)
        t.chooseAction(t.alice(), ALLY_BONE_SHAMBLER + ":burn_hecata_blood", shambler1, shambler1);
        List<UUID> hecataCandidates = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(hecataCandidates).contains(hecataReady.id()).doesNotContain(hecataTorpor.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, hecataReady);
        t.passCancelWindow();
        assertThat(hecataReady.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Brigitte Gebauer: lock as bleed announced for +1 bleed; burn 1 life if blocked & combat occurs
        CardView brigitte = t.spawnAlly(t.alice(), ALLY_BRIGITTE_GEBAUER, 3);
        CardView bleeder = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        t.declareBleed(t.alice(), bleeder);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t.playAction(t.alice(), ALLY_BRIGITTE_GEBAUER + ":bleed_boost", bleeder, brigitte);
        assertThat(brigitte.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);

        t.passActionImpulse(t.alice());
        bobVamp.moveTo(Region.READY);
        bobVamp.set(Attributes.BLOOD, 5);
        bobVamp.set(Attributes.LOCKED, false);
        t.declareBlock(t.bob(), bobVamp);
        t.passAllActionImpulse();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        // Combat occurred after blocked bleed -> Brigitte loses 1 life (3 -> 2)
        assertThat(brigitte.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }

    @Test
    void caiaphasCarltonCorruptConstructionCourierAndCryWolf() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Caiaphas Smith: burn blocking vampire after combat; predator (Carol) takes control if unlocked at start of turn
        t.enterMinionPhase(t.alice());
        CardView caiaphas = t.spawnAlly(t.alice(), ALLY_CAIAPHAS_SMITH, 2);
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playFirstUsableAction(t.alice(), caiaphas, bumsRush, Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passAllActionImpulse();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobVamp.region()).isEqualTo(Region.ASH_HEAP);

        // If unlocked at Alice's unlock phase, predator (Carol) takes control
        caiaphas.set(Attributes.LOCKED, false);
        t.advanceToNextUnlock(t.alice());
        assertThat(caiaphas.controllerId()).isEqualTo(t.carol().id());

        // Carlton Van Wyk: +1 intercept vs vamp, once/combat dodge, discard-phase burn diablerist
        CardView carlton = t.spawnAlly(t.alice(), ALLY_CARLTON_VAN_WYK, 2);
        CardView carolVamp2 = t.spawnVampire(t.carol(), VAMP_VENTRUE_6, 5);
        t.enterMinionPhase(t.carol());
        t.declareBleed(t.carol(), carolVamp2); // Carol bleeds Alice (her prey)
        t.passActionImpulse(t.carol());
        t.declareBlock(t.alice(), carlton);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passAllActionImpulse();
        // Once/combat dodge available
        CombatView carltonCombat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(carltonCombat.legalStrikeCandidates(carlton.id()))
                .anyMatch(sc -> sc.kind() == StrikeKind.DODGE);
        t.chooseStrike(t.carol(), StrikeKind.HAND_STRIKE);
        t.chooseStrikeDefinition(t.alice(), StrikeKind.DODGE, ALLY_CARLTON_VAN_WYK + ":dodge");
        t.finishCombat();

        // Discard phase burn diablerist
        t.alice().set(Attributes.RECENT_DIABLERIE_VAMPIRES, carolVamp2.id().toString());
        t.enterDiscardPhase(t.alice());
        assertThat(isActionUsable(t, ALLY_CARLTON_VAN_WYK + ":burn_diablerist", carlton, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_CARLTON_VAN_WYK + ":burn_diablerist", t.alice(), carlton,
                Arg.of(Attributes.TARGET_MINION, carolVamp2));
        assertThat(carlton.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(carolVamp2.region()).isEqualTo(Region.ASH_HEAP);

        // Corrupt Construction: enter-play RFG ash-heap cards for life, +1 strength per life, unlock burn 1 life
        t.enterMinionPhase(t.alice());
        CardView tzimisce = t.spawnVampire(t.alice(), VAMP_TZIMISCE_VIC, 5);
        CardView ashAlly1 = t.spawnAshHeapCard(t.alice(), ALLY_THE_KNIGHTS);
        CardView ashAlly2 = t.spawnAshHeapCard(t.alice(), ALLY_LOYAL_STREET_GANG);
        CardView corruptHand = t.spawnHandCard(t.alice(), ALLY_CORRUPT_CONSTRUCTION);
        // Superior [VIC] recruit starts with 2 life + 2 RFG = 4 life & 4 strength
        t.playCardAction(t.alice(), corruptHand, 1, tzimisce);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_CORRUPT_CONSTRUCTION + ":rfg_for_life");
        t.provideArg(t.alice(), Attributes.TARGET_CARD_2, ashAlly1.id() + "," + ashAlly2.id());
        t.passCancelWindow();
        assertThat(ashAlly1.region()).isEqualTo(Region.REMOVED);
        assertThat(corruptHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(corruptHand.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(4);
        t.advanceToNextUnlock(t.alice());
        assertThat(corruptHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Courier: -1 intercept vs vampires + post-bleed peek and optional lock to discard
        t.enterMinionPhase(t.alice());
        CardView courier = t.spawnAlly(t.alice(), ALLY_COURIER, 1);
        fillHandToHandSize(t, t.bob());
        CardView bobTopCard = t.spawnLibraryCard(t.bob(), CARD_VESSEL);
        CardView aliceBleeder = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        t.declareBleed(t.alice(), aliceBleeder);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(isActionUsable(t, ALLY_COURIER + ":peek_discard", courier, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_COURIER + ":peek_discard", t.alice(), courier);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_COURIER + ":discard_choice");
        t.provideArg(t.alice(), Attributes.OPTION, "DISCARD");
        t.passCancelWindow();
        assertThat(courier.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobTopCard.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Courier -1 intercept when blocking a vampire (Carol's prey is Alice)
        CardView carolVamp3 = t.spawnVampire(t.carol(), VAMP_VENTRUE_6, 5);
        courier.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.carol());
        t.declareBleed(t.carol(), carolVamp3);
        t.passActionImpulse(t.carol());
        t.declareBlock(t.alice(), courier);
        assertThat(t.currentAction().intercept()).isEqualTo(-1);
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();

        // Cry Wolf: recruit-blocked torpor, mandatory enter combat, no normal unlock, unlock-phase burn if locked
        t.enterMinionPhase(t.alice());
        CardView bobVamp3 = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 5);
        CardView cryWolfHand = t.spawnHandCard(t.alice(), ALLY_CRY_WOLF);
        bobVamp3.set(Attributes.LOCKED, false);
        bobVamp3.set(Attributes.INTERCEPT, 2);
        t.playFirstUsableAction(t.alice(), anarch, cryWolfHand);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp3);
        t.passAllActionImpulse();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(anarch.region()).isEqualTo(Region.TORPOR);

        // In-play Cry Wolf must enter combat (bleed prohibited while ready enemy exists)
        CardView cryWolf = t.spawnAlly(t.alice(), ALLY_CRY_WOLF, 3);
        assertThat(isActionUsable(t, StandardGameActions.BLEED, null, cryWolf)).isFalse();
        assertThat(isActionUsable(t, ALLY_CRY_WOLF + ":enter_combat", cryWolf, cryWolf)).isTrue();
        // Locked Cry Wolf does NOT normally unlock and burns at end of unlock phase
        cryWolf.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(cryWolf.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.enterMasterPhase(t.alice(), 1);
        assertThat(cryWolf.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 2. C–G Cards (24 Cards)
    // =========================================================================

    @Test
    void caoeraDarkWebProcurerDauntainAndDevikiPrasanta() {
        CardTestHarness t = CardTestHarness.threePlayer();

        // Cãoera: steals life from Imbued and gains +1 bleed per life above 2
        t.enterMinionPhase(t.alice());
        CardView caoera = t.spawnAlly(t.alice(), ALLY_CAOERA, 2);
        CardView bobImbued = t.spawnAlly(t.bob(), VAMP_IMBUED, 4);
        t.playAction(t.alice(), ALLY_CAOERA + ":steal", caoera, caoera,
                Arg.of(Attributes.TARGET_MINION, bobImbued));
        t.resolveCurrentActionUnblocked();
        assertThat(bobImbued.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(caoera.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(caoera.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);

        // Dark Web Procurer: non-unique, +1 stealth equip search for non-unique equipment <= 1 pool
        fillHandToHandSize(t, t.alice());
        CardView dwp = t.spawnAlly(t.alice(), ALLY_DARK_WEB_PROCURER, 1);
        CardView laptopLib = t.spawnLibraryCard(t.alice(), CARD_LAPTOP);
        CardView magnumLib = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        CardView bowLib = t.spawnLibraryCard(t.alice(), CARD_IVORY_BOW);
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), ALLY_DARK_WEB_PROCURER + ":equip_from_library", dwp, dwp);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.EQUIP);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        List<UUID> eqCandidates = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(eqCandidates).contains(laptopLib.id())
                .doesNotContain(magnumLib.id())
                .doesNotContain(bowLib.id());
        t.provideArg(t.alice(), Attributes.TARGET_CARD, laptopLib);
        t.passCancelWindow();
        assertThat(laptopLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(laptopLib.attachedToId()).contains(dwp.id());
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        // Dauntain Black Magician: move Master: Discipline & burn self + predator's Tremere antitribu
        CardView dauntain = t.spawnAlly(t.alice(), ALLY_DAUNTAIN_BLACK_MAGICIAN, 4);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_BRUJAH, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 5);
        CardView domMaster = t.attachInPlayCard(t.bob(), bobVamp, CARD_DOMINATE_MASTER);
        t.playAction(t.alice(), ALLY_DAUNTAIN_BLACK_MAGICIAN + ":move_discipline", dauntain, dauntain,
                Arg.of(Attributes.TARGET_CARD, domMaster),
                Arg.of(Attributes.TARGET_CARD_2, aliceVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(domMaster.attachedToId()).contains(aliceVamp.id());
        assertThat(domMaster.controllerId()).isEqualTo(t.alice().id());

        dauntain.set(Attributes.LOCKED, false);
        CardView carolTreAnti = t.spawnVampire(t.carol(), VAMP_SABBAT_CAP8_TRE_ANTI, 5);
        t.playAction(t.alice(), ALLY_DAUNTAIN_BLACK_MAGICIAN + ":burn_tremere", dauntain, dauntain,
                Arg.of(Attributes.TARGET_MINION, carolTreAnti));
        t.resolveCurrentActionUnblocked();
        assertThat(dauntain.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(carolTreAnti.region()).isEqualTo(Region.ASH_HEAP);

        // Deviki Prasanta: master-phase lock search library/ash heap for Master: Discipline onto Banu Haqim
        CardView deviki = t.spawnAlly(t.alice(), ALLY_DEVIKI_PRASANTA, 2);
        CardView banu = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM, 4);
        CardView domAsh = t.spawnAshHeapCard(t.alice(), CARD_DOMINATE_MASTER);
        t.enterMasterPhase(t.alice(), 1);
        assertThat(isActionUsable(t, ALLY_DEVIKI_PRASANTA + ":put_discipline", deviki, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_DEVIKI_PRASANTA + ":put_discipline", t.alice(), deviki,
                Arg.of(Attributes.TARGET_MINION, banu),
                Arg.of(Attributes.TARGET_CARD, domAsh));
        assertThat(deviki.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(domAsh.region()).isEqualTo(Region.IN_PLAY);
        assertThat(domAsh.attachedToId()).contains(banu.id());
    }

    @Test
    void draevenSoftfootEccentricBillionaireEctuAndEmeraldLegionnaire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kiasyd = t.spawnVampire(t.alice(), VAMP_KIASYD, 5);
        CardView bobRavnos = t.spawnVampire(t.bob(), VAMP_RAVNOS_CHI, 5);

        // Draeven Softfoot: lock to prevent 1 combat damage on any Kiasyd + [chi] play/target ban
        CardView draeven = t.spawnAlly(t.alice(), ALLY_DRAEVEN_SOFTFOOT, 1);
        CardView fatuus = t.spawnHandCard(t.bob(), CARD_FATUUS_MASTERY);
        t.enterMinionPhase(t.bob());
        // With Draeven in combat (acting/blocking/in combat), [chi] cards cannot be played
        t.startCombatAtStep(draeven, bobRavnos, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(t.usableActions(fatuus, bobRavnos)).isEmpty();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Lock Draeven in DAMAGE_RESOLUTION to prevent 1 combat damage on Kiasyd
        CombatView kCombat = t.startCombatAtStep(bobRavnos, kiasyd, CombatStep.CHOOSE_STRIKES, t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        DamagePacket pkt = t.damagePacketFor(kiasyd);
        t.playAction(t.alice(), ALLY_DRAEVEN_SOFTFOOT + ":prevent_kiasyd_damage", t.alice(), draeven,
                Arg.of(Attributes.OPTION, String.valueOf(pkt.packetId())));
        assertThat(draeven.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.damagePacketFor(kiasyd).remaining()).isZero();
        t.finishCombat();
        assertThat(kiasyd.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // Eccentric Billionaire: PAY_COST 1 pool reduction for equipment/location, max 1 copy
        t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        t.enterMasterPhase(t.alice(), 1);
        CardView bill1 = t.spawnAlly(t.alice(), ALLY_ECCENTRIC_BILLIONAIRE, 1);
        CardView bill2 = t.spawnAlly(t.alice(), ALLY_ECCENTRIC_BILLIONAIRE, 1);
        CardView vhq = t.spawnHandCard(t.alice(), "102236"); // The British Museum, London (2 pool location)
        int poolBefore = t.alice().pool();
        t.chooseAction(t.alice(), vhq.card().id(), t.alice(), vhq);
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID prio = t.game().view().priorityPlayerId().orElseThrow();
            t.pushAndHandle(Events.passCancelPriority(prio));
        }
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        assertThat(isActionUsable(t, ALLY_ECCENTRIC_BILLIONAIRE + ":pay_pool", bill1, t.alice())).isTrue();
        t.chooseAction(t.alice(), ALLY_ECCENTRIC_BILLIONAIRE + ":pay_pool", t.alice(), bill1);
        assertThat(bill1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Max 1 Billionaire per card -> second copy cannot also reduce this payment
        assertThat(isActionUsable(t, ALLY_ECCENTRIC_BILLIONAIRE + ":pay_pool", bill2, t.alice())).isFalse();
        t.passCancelWindow();
        assertThat(vhq.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        // ECTU Operative: burn torpor vampire
        t.enterMinionPhase(t.alice());
        CardView ectu = t.spawnAlly(t.alice(), ALLY_ECTU_OPERATIVE, 3);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        t.playAction(t.alice(), ALLY_ECTU_OPERATIVE + ":burn_torpor", ectu, ectu,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.region()).isEqualTo(Region.ASH_HEAP);

        // Emerald Legionnaire: non-unique, unlock-phase recursion removing 7 ash-heap cards
        t.spawnVampire(t.alice(), VAMP_HARBINGER_1, 5);
        t.spawnVampire(t.alice(), VAMP_HARBINGER_2, 5);
        CardView leg1 = t.spawnAlly(t.alice(), ALLY_EMERALD_LEGIONNAIRE, 2);
        CardView legAsh = t.spawnAshHeapCard(t.alice(), ALLY_EMERALD_LEGIONNAIRE);
        List<CardView> fodder = List.of(
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL),
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL),
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL),
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL),
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL),
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL),
                t.spawnAshHeapCard(t.alice(), CARD_VESSEL));
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_EMERALD_LEGIONNAIRE + ":resurrect", leg1, t.alice())).isTrue();
        String sevenIds = String.join(",", fodder.stream().map(v -> v.id().toString()).toList());
        t.playAction(t.alice(), ALLY_EMERALD_LEGIONNAIRE + ":resurrect", t.alice(), leg1,
                Arg.of(Attributes.TARGET_CARD, legAsh),
                Arg.of(Attributes.TARGET_CARD_2, sevenIds));
        assertThat(legAsh.region()).isEqualTo(Region.READY);
        assertThat(legAsh.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(fodder).allSatisfy(c -> assertThat(c.region()).isEqualTo(Region.REMOVED));
    }

    @Test
    void escapedMentalPatientFatherAnthonyFelixFiorellaAndFreakishConglomeration() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Escaped Mental Patient: enters combat with own minion AND aggravated HAND_STRIKE with hand-damage bonus
        t.enterMinionPhase(t.alice());
        CardView emp = t.spawnAlly(t.alice(), ALLY_ESCAPED_MENTAL_PATIENT, 1);
        String empEnterId = firstEnterCombatActionId(emp);
        t.playAction(t.alice(), empEnterId, emp, emp, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        t.resolveCurrentActionUnblocked();
        CombatView ownCombat = t.currentCombat();
        assertThat(ownCombat.defendingMinionId()).isEqualTo(aliceVamp.id());
        ownCombat.enterEndOfCombat();
        t.finishCombat();

        CombatView empCombat = t.startCombatAtStep(emp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.HAND_STRIKE, emp, ALLY_ESCAPED_MENTAL_PATIENT + ":agg_strike");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        DamagePacket empPkt = t.damagePacketFor(bobVamp);
        assertThat(empPkt.damageType()).isEqualTo(DamageType.AGGRAVATED);
        assertThat(empPkt.initialAmount()).isEqualTo(2); // 1 strength + 1 bonus
        t.finishCombat();
        assertThat(emp.region()).isEqualTo(Region.ASH_HEAP);

        // Father Anthony: +1 blood discipline surcharge vs vamp + shared once/combat dodge/stun
        CardView fatherAnthony = t.spawnAlly(t.alice(), ALLY_FATHER_ANTHONY, 2);
        CardView bobPotVamp = t.spawnVampire(t.bob(), VAMP_PANDER, 4);
        bobPotVamp.set(Disciplines.POTENCE, DisciplineLevel.INFERIOR.name());
        CardView tornSignpost = t.spawnHandCard(t.bob(), CARD_TORN_SIGNPOST); // printed 0 blood
        CombatView faCombat = t.startCombatAtStep(fatherAnthony, bobPotVamp, CombatStep.BEFORE_RANGE, t.bob());
        int bobBloodBefore = bobPotVamp.optionalInteger(Attributes.BLOOD, 0);
        t.playFirstUsableAction(t.bob(), bobPotVamp, tornSignpost);
        // Surcharge adds +1 blood
        assertThat(bobPotVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 1);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.passCombatImpulseTo(t.alice());
        // Shared once/combat dodge & stun: using stun locks out dodge for rest of combat
        t.playAction(t.alice(), ALLY_FATHER_ANTHONY + ":stun", fatherAnthony, fatherAnthony);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobPotVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobPotVamp.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(1);

        // Felix "Fix" Hessian: ActionDefinition 1 pool cost + burns location
        t.enterMinionPhase(t.alice());
        CardView felix = t.spawnAlly(t.alice(), ALLY_FELIX_FIX_HESSIAN, 2);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_VENTRUE_HQ);
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), ALLY_FELIX_FIX_HESSIAN + ":burn_location", felix, felix,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Fiorella: :intercept requires isBlockingMinion, :stealth gives +1 stealth during block attempt
        CardView fiorella = t.spawnAlly(t.alice(), ALLY_FIORELLA, 1);
        CardView shambler = t.spawnAlly(t.alice(), ALLY_BONE_SHAMBLER, 1);
        assertThat(isActionUsable(t, ALLY_FIORELLA + ":intercept", fiorella, shambler)).isFalse();
        t.declareBleed(t.alice(), shambler);
        t.passActionImpulse(t.alice());
        bobVamp.moveTo(Region.READY);
        bobVamp.set(Attributes.BLOOD, 5);
        bobVamp.set(Attributes.LOCKED, false);
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_FIORELLA + ":stealth", fiorella, shambler)).isTrue();
        t.playAction(t.alice(), ALLY_FIORELLA + ":stealth", shambler, fiorella);
        assertThat(fiorella.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Fiorella :intercept usable when another controlled wraith/zombie ally is blocking
        fiorella.set(Attributes.LOCKED, false);
        shambler.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.STEALTH, 2);
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), shambler);
        assertThat(isActionUsable(t, ALLY_FIORELLA + ":intercept", fiorella, shambler)).isTrue();
        t.playAction(t.alice(), ALLY_FIORELLA + ":intercept", shambler, fiorella);
        assertThat(fiorella.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();
        t.enterMinionPhase(t.alice());

        // Freakish Conglomeration: separate [obl]/[tha] recruits, keyed unlock burn
        CardView oblVamp = t.spawnVampire(t.alice(), VAMP_DEATH_SOUL_OBL, 5);
        CardView thaVamp = t.spawnVampire(t.alice(), VAMP_DEATH_SOUL_THA, 5);
        CardView fc1 = t.spawnHandCard(t.alice(), ALLY_FREAKISH_CONGLOMERATION);
        CardView fc2 = t.spawnHandCard(t.alice(), ALLY_FREAKISH_CONGLOMERATION);
        assertThat(isActionUsable(t, ALLY_FREAKISH_CONGLOMERATION + ":recruit_OBL", fc1, oblVamp)).isTrue();
        assertThat(isActionUsable(t, ALLY_FREAKISH_CONGLOMERATION + ":recruit_THA", fc2, thaVamp)).isTrue();
        t.playAction(t.alice(), ALLY_FREAKISH_CONGLOMERATION + ":recruit_THA", thaVamp, fc2);
        t.resolveCurrentActionUnblocked();
        // Superior [THA] sets 4 base life + 1 from ready Ashur-uballit (201741) for Zombie allies = 5
        assertThat(fc2.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_FREAKISH_CONGLOMERATION + ":unlock_burn_life", fc2, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_FREAKISH_CONGLOMERATION + ":unlock_burn_life", t.alice(), fc2);
        assertThat(fc2.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        // Keyed once-per-turn guard prevents second burn on same turn
        assertThat(isActionUsable(t, ALLY_FREAKISH_CONGLOMERATION + ":unlock_burn_life", fc2, t.alice())).isFalse();
    }

    @Test
    void gargoyleSlaveGhouledStreetThugPlazaMoreriaGiannaAndGiulia() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Gargoyle Slave: blocks ranged weapon strikes/maneuvers/presses
        CardView gSlave = t.spawnAlly(t.alice(), ALLY_GARGOYLE_SLAVE, 3);
        CardView magnum = t.attachInPlayCard(t.alice(), gSlave, CARD_MAGNUM);
        CombatView gsCombat = t.startCombatAtStep(gSlave, bobVamp, CombatStep.DETERMINE_RANGE, t.alice());
        assertThat(gsCombat.availableManeuverGrants(gSlave.id())).isEmpty();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(gsCombat.legalStrikeCandidates(gSlave.id()))
                .noneMatch(sc -> magnum.id().equals(sc.weaponCardId()));
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Ghouled Street Thug: plays [pot] as 2-cap vampire
        CardView thug = t.spawnAlly(t.alice(), ALLY_GHOULED_STREET_THUG, 2);
        CardView signpost = t.spawnHandCard(t.alice(), CARD_TORN_SIGNPOST);
        t.startCombatAtStep(thug, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(t.usableActions(signpost, thug)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), thug, signpost);
        assertThat(t.currentCombat().effectiveStrength(thug.id())).isEqualTo(2);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Ghouls of Plaza Moreria: fill container from ready vamp + Banu Haqim drains counters for blood
        t.enterMinionPhase(t.alice());
        bobVamp.set(Attributes.BLOOD, 5);
        bobVamp.moveTo(Region.READY);
        CardView moreria = t.spawnAlly(t.alice(), ALLY_GHOULS_PLAZA_MORERIA, 2);
        CardView banu = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM, 2);
        t.playAction(t.alice(), ALLY_GHOULS_PLAZA_MORERIA + ":fill_container", moreria, moreria,
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(moreria.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        t.playAction(t.alice(), ALLY_GHOULS_PLAZA_MORERIA + ":drain_container", banu, moreria,
                Arg.of(Attributes.AMOUNT, "1"));
        t.resolveCurrentActionUnblocked();
        assertThat(moreria.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(banu.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Gianna di Canneto: lock for 1 unpreventable normal strike damage, or lock+burn self to burn opposing equip
        CardView gianna = t.spawnAlly(t.alice(), ALLY_GIANNA_DI_CANNETO, 2);
        CardView aliceGiovanni = t.spawnVampire(t.alice(), VAMP_GIOVANNI_NEC, 5);
        CardView bobEquip = t.attachInPlayCard(t.bob(), bobVamp, CARD_LAPTOP);
        t.startCombatAtStep(aliceGiovanni, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Now at RESOLVE_STRIKES pre-resolution window: Gianna locks for 1 unpreventable damage
        assertThat(isActionUsable(t, ALLY_GIANNA_DI_CANNETO + ":strike_damage", gianna, aliceGiovanni)).isTrue();
        t.playAction(t.alice(), ALLY_GIANNA_DI_CANNETO + ":strike_damage", aliceGiovanni, gianna);
        assertThat(gianna.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.currentCombat().pendingDamagePackets())
                .anyMatch(p -> bobVamp.id().equals(p.targetMinionId()) && p.unpreventable() && p.initialAmount() == 1);
        t.finishCombat();

        // Gianna lock+burn self to burn opposing equipment
        gianna.set(Attributes.LOCKED, false);
        t.startCombatAtStep(aliceGiovanni, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), ALLY_GIANNA_DI_CANNETO + ":burn_equipment", t.alice(), gianna,
                Arg.of(Attributes.TARGET_CARD, bobEquip));
        assertThat(gianna.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobEquip.region()).isEqualTo(Region.ASH_HEAP);

        // Giulia Giovanni Abruzzina: BEFORE_RANGE lock sets range to CLOSE
        CardView giulia = t.spawnAlly(t.alice(), ALLY_GIULIA_GIOVANNI, 1);
        assertThat(isActionUsable(t, ALLY_GIULIA_GIOVANNI + ":set_close_range", giulia, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_GIULIA_GIOVANNI + ":set_close_range", t.alice(), giulia);
        assertThat(giulia.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentCombat().isRangeSetThisRound()).isTrue();
        assertThat(t.currentCombat().range()).isEqualTo(CombatRange.CLOSE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
    }

    @Test
    void gothBandGraveboundDroneGregoryWinterGreyThorneAndGuardianGhoul() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.enterMinionPhase(t.alice());

        // Goth Band: move counter between master cards (transforms blood -> counter, burns 0-blood investment)
        CardView gothBand = t.spawnAlly(t.alice(), ALLY_GOTH_BAND, 2);
        CardView bobInv = t.spawnInPlayCard(t.bob(), CARD_VENTRUE_INVESTMENT);
        bobInv.set(Attributes.BLOOD, 1);
        CardView aliceHack = t.spawnInPlayCard(t.alice(), CARD_HACKERSPACE);
        aliceHack.set(Attributes.COUNTERS, 0);
        t.playAction(t.alice(), ALLY_GOTH_BAND + ":move_counter", gothBand, gothBand,
                Arg.of(Attributes.TARGET_CARD, bobInv),
                Arg.of(Attributes.TARGET_CARD_2, aliceHack));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceHack.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(bobInv.region()).isEqualTo(Region.ASH_HEAP);

        // Gravebound Drone: cannot equip, :prevent checks unprevented damage, :bleed at [OBL]
        CardView drone1 = t.spawnAlly(t.alice(), ALLY_GRAVEBOUND_DRONE, 2);
        drone1.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        CardView drone2 = t.spawnAlly(t.alice(), ALLY_GRAVEBOUND_DRONE, 2);
        CardView laptop = t.spawnHandCard(t.alice(), CARD_LAPTOP);
        assertThat(t.usableActions(laptop, drone1)).isEmpty();

        t.declareBleed(t.alice(), drone1);
        t.playAction(t.alice(), ALLY_GRAVEBOUND_DRONE + ":bleed", drone1, drone2);
        assertThat(drone2.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        t.startCombatAtStep(drone1, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(isActionUsable(t, ALLY_GRAVEBOUND_DRONE + ":prevent", drone2, drone1)).isTrue();
        t.playAction(t.alice(), ALLY_GRAVEBOUND_DRONE + ":prevent", drone1, drone2);
        assertThat(drone2.region()).isEqualTo(Region.ASH_HEAP);
        t.finishCombat();

        // Gregory Winter: steal blood allows 0-blood vamp, burn torpor +2 life
        t.enterMinionPhase(t.alice());
        CardView greg = t.spawnAlly(t.alice(), ALLY_GREGORY_WINTER, 4);
        CardView bobZeroVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 0);
        t.playAction(t.alice(), ALLY_GREGORY_WINTER + ":steal_blood", greg, greg,
                Arg.of(Attributes.TARGET_MINION, bobZeroVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(greg.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        greg.set(Attributes.LOCKED, false);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        t.playAction(t.alice(), ALLY_GREGORY_WINTER + ":burn_torpor", greg, greg,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(greg.optionalInteger(Attributes.LIFE, 0)).isEqualTo(6);

        // Grey Thorne: no in-play Anarch sect leak ([ANK 20230417]), plays [cel]/[pot] as Anarch vamp, unlock heal
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 5);
        CardView greyHand = t.spawnHandCard(t.alice(), ALLY_GREY_THORNE);
        t.playFirstUsableAction(t.alice(), anarch, greyHand);
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), greyHand)).isFalse();

        // Plays Anarch [cel]/[pot] card Dust Up as an Anarch vampire
        CardView dustUp = t.spawnHandCard(t.alice(), CARD_DUST_UP);
        t.startCombatAtStep(greyHand, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(t.usableActions(dustUp, greyHand)).isNotEmpty();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Unlock phase heal when at 1 life
        greyHand.set(Attributes.LIFE, 1);
        t.advanceToNextUnlock(t.alice());
        int anarchBlood = anarch.optionalInteger(Attributes.BLOOD, 0);
        assertThat(isActionUsable(t, ALLY_GREY_THORNE + ":unlock_heal", greyHand, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_GREY_THORNE + ":unlock_heal", t.alice(), greyHand,
                Arg.of(Attributes.TARGET_MINION, anarch));
        assertThat(anarch.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(anarchBlood - 1);
        assertThat(greyHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Guardian Ghoul: prevent location burn prompt (burn saves location; decline burns location)
        CardView guardian = t.spawnAlly(t.alice(), ALLY_GUARDIAN_GHOUL, 1);
        CardView loc = t.spawnInPlayCard(t.alice(), CARD_VENTRUE_HQ);
        StandardGameActions.burnPermanentToAshHeap(t.game(), loc);
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_GUARDIAN_GHOUL + ":prevent_location_burn");
        t.provideArg(t.alice(), Attributes.OPTION, "burn");
        t.passCancelWindow();
        assertThat(guardian.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc.region()).isEqualTo(Region.IN_PLAY);

        // Second Guardian Ghoul declines -> location burns
        CardView guardian2 = t.spawnAlly(t.alice(), ALLY_GUARDIAN_GHOUL, 1);
        StandardGameActions.burnPermanentToAshHeap(t.game(), loc);
        t.game().handleAllEvents();
        t.provideArg(t.alice(), Attributes.OPTION, "decline");
        t.passCancelWindow();
        assertThat(loc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(guardian2.region()).isEqualTo(Region.READY);
    }

    // =========================================================================
    // 3. G–Q Cards (37 Cards)
    // =========================================================================

    @Test
    void harzomatuiliHeartrenderHeraldOfTophethHexapedAndHighTop() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Harzomatuili: burning last life fails active block attempt via failBlockIfBlockerLeftPlay
        CardView harz = t.spawnAlly(t.alice(), ALLY_HARZOMATUILI, 1);
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.STEALTH, 1);
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), harz);
        assertThat(t.currentAction().blockingMinionId()).contains(harz.id());
        t.playAction(t.alice(), ALLY_HARZOMATUILI + ":intercept", harz, harz);
        assertThat(harz.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().blockingMinionId()).isEmpty();
        t.resolveCurrentActionUnblocked();

        // Heartrender: burns target via burnPermanentToAshHeap (triggers CARD_BURNED) and RFGs self
        t.enterMinionPhase(t.alice());
        CardView heartrender = t.spawnAlly(t.alice(), ALLY_HEARTRENDER, 1);
        CardView bobQetu = t.spawnAlly(t.bob(), ALLY_QETU, 3);
        t.playAction(t.alice(), ALLY_HEARTRENDER + ":burn_ally_or_retainer", heartrender, heartrender,
                Arg.of(Attributes.TARGET_CARD, bobQetu));
        t.resolveCurrentActionUnblocked();
        assertThat(bobQetu.region()).isEqualTo(Region.LIBRARY); // CARD_BURNED fired Qetu's shuffle!
        assertThat(heartrender.region()).isEqualTo(Region.REMOVED);

        // Herald of Topheth: Demon, Infernal, Flight, [dai]/[pot]/[pre] as 5-cap vampire
        CardView herald = t.spawnAlly(t.alice(), ALLY_HERALD_OF_TOPHETH, 5);
        CardView muteCard = t.spawnHandCard(t.alice(), CARD_CONDEMNATION_MUTE);
        assertThat(t.usableActions(muteCard, herald)).isNotEmpty();

        // Hexaped: link counter removes Hexaped & grants recruiting Tremere antitribu +1 stealth / +1 bleed
        CardView treAnti = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP8_TRE_ANTI, 6);
        CardView hexHand = t.spawnHandCard(t.alice(), ALLY_HEXAPED);
        t.playFirstUsableAction(t.alice(), treAnti, hexHand);
        t.resolveCurrentActionUnblocked();
        assertThat(hexHand.optionalId(Attributes.RECRUITED_BY_MINION)).contains(treAnti.id());
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), ALLY_HEXAPED + ":link_counter", hexHand, hexHand,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(hexHand.region()).isEqualTo(Region.REMOVED);

        // Recruiting Tremere antitribu gets +1 stealth and +1 bleed when bleeding linked Bob
        t.declareBleed(t.alice(), treAnti);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // High Top: mandatory limited additional strike, maneuver, [cel] as 4-cap vampire
        CardView highTop = t.spawnAlly(t.alice(), ALLY_HIGH_TOP, 3);
        CardView sideslip = t.spawnHandCard(t.alice(), CARD_SIDESLIP);
        CombatView htCombat = t.startCombatAtStep(highTop, bobVamp, CombatStep.DETERMINE_RANGE, t.alice());
        assertThat(htCombat.availableManeuverGrants(highTop.id())).isNotEmpty();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(t.usableActions(sideslip, highTop)).isNotEmpty();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatStep();
        assertThat(htCombat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(htCombat.strikePass()).isEqualTo(1);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
    }

    @Test
    void iaraImpunduluInfernalServitorInformantAndKherebutu() {
        CardTestHarness t = CardTestHarness.threePlayer();

        // Iara: locks for -1 intercept and redirects blocked combat to Iara + locks blocker
        t.enterMinionPhase(t.alice());
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView iara = t.spawnAlly(t.alice(), ALLY_IARA, 3);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        bobBlocker.set(Attributes.INTERCEPT, 2);
        t.declareBleed(t.alice(), aliceVamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_IARA + ":redirect", iara, iara);
        assertThat(iara.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(1); // 2 - 1
        t.passAllActionImpulse();
        // Combat occurs between Iara and bobBlocker (not aliceVamp), and bobBlocker is locked
        assertThat(t.currentCombat().actingMinionId()).isEqualTo(iara.id());
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(bobBlocker.id());
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Impundulu: self-steal is undirected ([ANK 20180917])
        CardView imp = t.spawnAlly(t.alice(), ALLY_IMPUNDULU, 1);
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_IMPUNDULU + ":steal", imp, imp,
                Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(t.currentAction().isDirected()).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(imp.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Infernal Servitor: [DAI] plays [dai]/[obf] as vamp, RFG after successful action, RFG without infernal vamp
        CardView baali = t.spawnVampire(t.alice(), VAMP_BAALI_DAI_SUP, 5);
        CardView servHand = t.spawnHandCard(t.alice(), ALLY_INFERNAL_SERVITOR);
        t.playCardAction(t.alice(), servHand, 1, baali); // superior [DAI]
        t.resolveCurrentActionUnblocked();
        assertThat(servHand.region()).isEqualTo(Region.READY);
        CardView cloak = t.spawnHandCard(t.alice(), CARD_CLOAK_GATHERING);
        t.declareBleed(t.alice(), servHand);
        t.passActionImpulse(t.alice());
        bobBlocker.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.INTERCEPT, 0);
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(cloak, servHand)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), servHand, cloak);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        // Removed from game after successful action
        assertThat(servHand.region()).isEqualTo(Region.REMOVED);

        // Second Infernal Servitor RFGs if controller loses all infernal vampires
        baali.set(Attributes.LOCKED, false);
        CardView serv2 = t.spawnHandCard(t.alice(), ALLY_INFERNAL_SERVITOR);
        t.playCardAction(t.alice(), serv2, 0, baali);
        t.resolveCurrentActionUnblocked();
        assertThat(serv2.region()).isEqualTo(Region.READY);
        StandardGameActions.burnPermanentToAshHeap(t.game(), baali);
        t.game().handleAllEvents();
        assertThat(serv2.region()).isEqualTo(Region.REMOVED);

        // Informant: unlock peek for Ishtarri controller + discard transfer to predator (Carol)
        CardView informant = t.spawnAlly(t.alice(), ALLY_INFORMANT, 1);
        t.spawnVampire(t.bob(), VAMP_ISHTARRI, 4);
        t.spawnHandCard(t.alice(), CARD_VESSEL);
        t.enterUnlockPhase(t.alice());
        assertThat(isActionUsable(t, ALLY_INFORMANT + ":peek_hand", informant, t.bob())).isTrue();
        t.playAction(t.bob(), ALLY_INFORMANT + ":peek_hand", t.bob(), informant);
        assertThat(informant.optionalString(Attributes.OPTION)).isPresent();
        t.enterDiscardPhase(t.alice());
        assertThat(informant.controllerId()).isEqualTo(t.carol().id());

        // Kherebutu: [nec] 3-cap vamp, burn self + prey's Tremere cap <= 4 (excludes cap 6), burn shuffle
        t.enterMinionPhase(t.alice());
        CardView kherebutu = t.spawnAlly(t.alice(), ALLY_KHEREBUTU, 3);
        CardView bobTre4 = t.spawnVampire(t.bob(), VAMP_TREMERE_4, 4);
        CardView bobTre6 = t.spawnVampire(t.bob(), VAMP_TREMERE_6, 6);
        t.chooseAction(t.alice(), ALLY_KHEREBUTU + ":burn_tremere", kherebutu, kherebutu);
        List<UUID> kheCandidates = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(kheCandidates).contains(bobTre4.id()).doesNotContain(bobTre6.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobTre4);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        assertThat(bobTre4.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(kherebutu.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void marijavaThuggeeMehemetEntourageMichaelHarrisMoiseAndMulherDeBranco() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Marijava Thuggee: any-minion recruit while controlling ready Black Hand vamp, [obf] play, (D) 1-damage, unlock excess-lock
        t.enterMinionPhase(t.alice());
        CardView nonBhVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 4);
        CardView thugHand = t.spawnHandCard(t.alice(), ALLY_MARIJAVA_THUGGEE);
        assertThat(t.usableActions(thugHand, nonBhVamp)).isEmpty();
        CardView bhVamp = t.spawnVampire(t.alice(), VAMP_BLACK_HAND, 5);
        assertThat(t.usableActions(thugHand, nonBhVamp)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), nonBhVamp, thugHand);
        t.resolveCurrentActionUnblocked();

        thugHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        CardView cloak = t.spawnHandCard(t.alice(), CARD_CLOAK_GATHERING);
        t.playAction(t.alice(), ALLY_MARIJAVA_THUGGEE + ":inflict_damage", thugHand, thugHand,
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(cloak, thugHand)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), thugHand, cloak);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Excess Thuggees (2 > 1 Black Hand vamp) lock all Thuggees at unlock
        CardView thug2 = t.spawnAlly(t.alice(), ALLY_MARIJAVA_THUGGEE, 3);
        t.advanceToNextUnlock(t.alice());
        assertThat(thugHand.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(thug2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bhVamp.region()).isEqualTo(Region.READY);

        // Mehemet: sets prey target, burns Master: Discipline + 1 blood
        t.enterMinionPhase(t.alice());
        CardView mehemet = t.spawnAlly(t.alice(), ALLY_MEHEMET, 2);
        CardView bobDisc = t.attachInPlayCard(t.bob(), bobVamp, CARD_DOMINATE_MASTER);
        int bobBlood = bobVamp.optionalInteger(Attributes.BLOOD, 0);
        t.playAction(t.alice(), ALLY_MEHEMET + ":strip_disc", mehemet, mehemet,
                Arg.of(Attributes.TARGET_CARD, bobDisc));
        assertThat(t.currentAction().effectiveTargetPlayerId()).contains(t.bob().id());
        t.resolveCurrentActionUnblocked();
        assertThat(bobDisc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBlood - 1);

        // Member of the Entourage: burn-1-life +1 intercept vs (D) at controller, burns before block resolution vs vamp
        CardView entourage = t.spawnAlly(t.alice(), ALLY_MEMBER_OF_ENTOURAGE, 2);
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.STEALTH, 1);
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), entourage);
        t.playAction(t.alice(), ALLY_MEMBER_OF_ENTOURAGE + ":intercept", entourage, entourage);
        assertThat(entourage.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passAllActionImpulse();
        // Burned before block resolution with no combat
        assertThat(entourage.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Michael Harris: +1 stealth equip search + BEFORE_RANGE 1-pool range-set vs vamp
        t.enterMinionPhase(t.alice());
        fillHandToHandSize(t, t.alice());
        CardView michael = t.spawnAlly(t.alice(), ALLY_MICHAEL_HARRIS, 3);
        CardView bikeLib = t.spawnLibraryCard(t.alice(), CARD_SPORT_BIKE);
        t.playAction(t.alice(), ALLY_MICHAEL_HARRIS + ":equip_library", michael, michael);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.EQUIP);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bikeLib);
        t.passCancelWindow();
        assertThat(bikeLib.attachedToId()).contains(michael.id());

        int poolBeforeRange = t.alice().pool();
        CombatView mhCombat = t.startCombatAtStep(michael, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), ALLY_MICHAEL_HARRIS + ":set_range", michael, michael,
                Arg.of(Attributes.COMBAT_RANGE, CombatRange.LONG.name()));
        assertThat(t.alice().pool()).isEqualTo(poolBeforeRange - 1);
        assertThat(mhCombat.range()).isEqualTo(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();

        // Moise Kasavubu: any-minion recruit while controlling ready Imbued + equip-to-imbued search
        t.alice().hand().forEach(c -> c.moveTo(Region.REMOVED));
        t.alice().reconcile();
        t.enterMinionPhase(t.alice());
        CardView moiseHand = t.spawnHandCard(t.alice(), ALLY_MOISE_KASAVUBU);
        nonBhVamp.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(moiseHand, nonBhVamp)).isEmpty();
        CardView imbued = t.spawnAlly(t.alice(), VAMP_IMBUED, 4);
        assertThat(t.usableActions(moiseHand, nonBhVamp)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), nonBhVamp, moiseHand);
        t.resolveCurrentActionUnblocked();
        moiseHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        CardView laptopHand = t.spawnHandCard(t.alice(), CARD_LAPTOP);
        t.playAction(t.alice(), ALLY_MOISE_KASAVUBU + ":equip_imbued", moiseHand, moiseHand,
                Arg.of(Attributes.TARGET_MINION, imbued));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_MOISE_KASAVUBU + ":choose_equip");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, laptopHand);
        t.passCancelWindow();
        assertThat(laptopHand.attachedToId())
                .as("laptop region=%s pool=%s curGA=%s",
                        laptopHand.region(), t.alice().pool(),
                        t.game().view().currentGameAction().map(ga -> ga.definition().id()).orElse("none"))
                .contains(imbued.id());

        // Mulher de Branco: enter-play RFG 3 ash-heap cards or burn + post-bleed-for-1+ shuffle for 2 damage
        CardView hecata = t.spawnVampire(t.alice(), VAMP_HECATA_OBL, 5);
        CardView mulher1 = t.spawnHandCard(t.alice(), ALLY_MULHER_DE_BRANCO);
        t.alice().ashHeap().forEach(c -> c.moveTo(Region.REMOVED));
        t.alice().reconcile();
        t.playFirstUsableAction(t.alice(), hecata, mulher1);
        t.resolveCurrentActionUnblocked();
        // Fewer than 3 ash heap cards -> burns immediately
        assertThat(mulher1.region()).isEqualTo(Region.ASH_HEAP);

        hecata.set(Attributes.LOCKED, false);
        CardView a1 = t.spawnAshHeapCard(t.alice(), CARD_VESSEL);
        CardView a2 = t.spawnAshHeapCard(t.alice(), CARD_VESSEL);
        CardView a3 = t.spawnAshHeapCard(t.alice(), CARD_VESSEL);
        CardView mulher2 = t.spawnHandCard(t.alice(), ALLY_MULHER_DE_BRANCO);
        t.playFirstUsableAction(t.alice(), hecata, mulher2);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, a1.id() + "," + a2.id() + "," + a3.id());
        t.passCancelWindow();
        assertThat(mulher2.region()).isEqualTo(Region.READY);
        assertThat(List.of(a1, a2, a3)).allSatisfy(c -> assertThat(c.region()).isEqualTo(Region.REMOVED));

        // Post-bleed for 1+ by Bob: Mulher shuffles into library and inflicts 2 damage on Bob's actor
        fillHandToHandSize(t, t.alice());
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.BLOOD, 5);
        t.declareBleed(t.bob(), bobVamp);
        t.advanceActionTo(ActionState.POST_ACTION);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_MULHER_DE_BRANCO + ":post_bleed_damage", mulher2, mulher2)).isTrue();
        t.playAction(t.alice(), ALLY_MULHER_DE_BRANCO + ":post_bleed_damage", mulher2, mulher2);
        assertThat(mulher2.region()).isEqualTo(Region.LIBRARY);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void mylanHorseedNeighborhoodWatchNephandusNephrenKaAndNocturn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // Mylan Horseed: cannotBlockVampires, once/combat dodge, +1 stealth unlock cap 8+ non-Camarilla dynamic directedness
        t.enterMinionPhase(t.bob());
        CardView mylan = t.spawnAlly(t.alice(), ALLY_MYLAN_HORSEED, 1);
        t.declareBleed(t.bob(), bobVamp);
        assertThat(t.currentAction().isBlockingForbidden(mylan)).isTrue();
        t.resolveCurrentActionUnblocked();

        t.enterMinionPhase(t.alice());
        CardView ownSabbat8 = t.spawnVampire(t.alice(), VAMP_SABBAT_CAP8_TRE_ANTI, 6);
        CardView ownCam8 = t.spawnVampire(t.alice(), VAMP_CAM_CAP8, 6);
        ownSabbat8.set(Attributes.LOCKED, true);
        ownCam8.set(Attributes.LOCKED, true);
        t.chooseAction(t.alice(), ALLY_MYLAN_HORSEED + ":unlock_vampire", mylan, mylan);
        List<UUID> mylanCands = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(mylanCands).contains(ownSabbat8.id()).doesNotContain(ownCam8.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, ownSabbat8);
        t.passCancelWindow();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse(); // self-controlled target
        t.resolveCurrentActionUnblocked();
        assertThat(ownSabbat8.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Neighborhood Watch Commander: post-unsuccessful-action lock for 1 damage to acting vamp, max 1/action
        CardView nwc1 = t.spawnAlly(t.alice(), ALLY_NEIGHBORHOOD_WATCH, 1);
        CardView nwc2 = t.spawnAlly(t.alice(), ALLY_NEIGHBORHOOD_WATCH, 1);
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.BLOOD, 5);
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), ownSabbat8);
        t.passAllActionImpulse();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        // Action is now in POST_ACTION (BLOCKED)
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_NEIGHBORHOOD_WATCH + ":inflict_damage", nwc1, nwc1)).isTrue();
        t.playAction(t.alice(), ALLY_NEIGHBORHOOD_WATCH + ":inflict_damage", nwc1, nwc1);
        assertThat(nwc1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // 5 blood -> 4 (1 hand damage in combat) -> 3 (1 damage from Neighborhood Watch Commander)
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        // Max 1 copy per action -> second copy cannot also lock
        assertThat(isActionUsable(t, ALLY_NEIGHBORHOOD_WATCH + ":inflict_damage", nwc2, nwc2)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Nephandus: -1 incoming combat damage from opposing minion + burn torpor vamp for +1 life uncapped
        t.enterMinionPhase(t.alice());
        CardView nephandus = t.spawnAlly(t.alice(), ALLY_NEPHANDUS, 2);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 0);
        t.playAction(t.alice(), ALLY_NEPHANDUS + ":burn_torpor", nephandus, nephandus,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(nephandus.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        bobVamp.set(Attributes.STRENGTH, 2);
        t.startCombatAtStep(nephandus, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        // 2 strength reduced by 1 = 1 damage (3 -> 2 life)
        assertThat(nephandus.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Nephren-Ka: prevent 1 non-agg damage/combat, [nec] play, burn shuffle
        CardView nephren = t.spawnAlly(t.alice(), ALLY_NEPHREN_KA, 5);
        CardView callHungry = t.spawnHandCard(t.alice(), CARD_CALL_HUNGRY_DEAD);
        bobVamp.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), nephren);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(callHungry, nephren)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), nephren, callHungry);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        StandardGameActions.burnPermanentToAshHeap(t.game(), nephren);
        t.game().handleAllEvents();
        assertThat(nephren.region()).isEqualTo(Region.LIBRARY);

        // Nocturn: first-recruit-ally-this-turn actor unlock, non-ally [obt] only, [OBT] cumulative +1 blood cost, unlock burn
        CardView lasombra = t.spawnVampire(t.alice(), VAMP_LASOMBRA_OBT, 6);
        CardView nocturn1 = t.spawnHandCard(t.alice(), ALLY_NOCTURN);
        CardView nocturn2 = t.spawnHandCard(t.alice(), ALLY_NOCTURN);
        t.playAction(t.alice(), ALLY_NOCTURN + "_2", lasombra, nocturn1);
        t.resolveCurrentActionUnblocked();
        assertThat(nocturn1.region()).isEqualTo(Region.READY);
        assertThat(lasombra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 1 blood
        assertThat(lasombra.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // unlocked on first ally recruit!

        // Nocturn can play non-ally [obt] card (Shroud of Night), CANNOT play ally [obt] card (Nocturn)
        CardView shroud = t.spawnHandCard(t.alice(), CARD_SHROUD_NIGHT);
        CardView nocturnEquip = t.spawnHandCard(t.alice(), CARD_LAPTOP);
        assertThat(t.usableActions(nocturn2, nocturn1)).isEmpty();
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.INTERCEPT, 1); // matches Equip's +1 stealth so Bob can pass impulse to Alice
        t.playFirstUsableAction(t.alice(), nocturn1, nocturnEquip);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(shroud, nocturn1)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), nocturn1, shroud);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Second [OBT] Nocturn recruit costs 2 blood (cumulative +1) and does NOT unlock lasombra
        t.playAction(t.alice(), ALLY_NOCTURN + "_2", lasombra, nocturn2);
        t.resolveCurrentActionUnblocked();
        assertThat(lasombra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 5 - 2
        assertThat(lasombra.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Both Nocturns burn during Alice's unlock phase
        t.advanceToNextUnlock(t.alice());
        assertThat(nocturn1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(nocturn2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void ohoyoOssianPoliticalAntagonistPonticulusProcurerPuppeteerAndQetu() {
        CardTestHarness t = CardTestHarness.threePlayer();

        // Ohoyo Hopoksia: lock to intercept combat on enter-combat AND on block while blocker stays locked
        t.enterMinionPhase(t.bob());
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView ohoyo = t.spawnAlly(t.alice(), ALLY_OHOYO_HOPOKSIA, 3);
        CardView bobBums = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        t.playFirstUsableAction(t.bob(), bobVamp, bobBums, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_OHOYO_HOPOKSIA + ":intercept_combat", ohoyo, ohoyo)).isTrue();
        t.playAction(t.alice(), ALLY_OHOYO_HOPOKSIA + ":intercept_combat", ohoyo, ohoyo);
        assertThat(ohoyo.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(ohoyo.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Ohoyo Hopoksia intercepts combat on block while original blocker stays locked ([ANK 20200714])
        ohoyo.set(Attributes.LOCKED, false);
        CardView carolVamp = t.spawnVampire(t.carol(), VAMP_VENTRUE_6, 5);
        t.enterMinionPhase(t.carol());
        t.declareBleed(t.carol(), carolVamp); // Carol bleeds Alice
        t.passActionImpulse(t.carol());
        t.declareBlock(t.alice(), aliceVamp);
        t.advanceActionTo(ActionState.ACTION_BLOCKED);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_OHOYO_HOPOKSIA + ":intercept_combat", ohoyo, ohoyo)).isTrue();
        t.playAction(t.alice(), ALLY_OHOYO_HOPOKSIA + ":intercept_combat", ohoyo, ohoyo);
        t.passAllActionImpulse();
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(ohoyo.id());
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.carol(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Ossian: round-1 [aus] strike/maneuver lockout when vamp played [aus] during action + end-of-round life gain
        t.enterMinionPhase(t.alice());
        CardView ossian = t.spawnAlly(t.alice(), ALLY_OSSIAN, 4);
        CardView bobMalk = t.spawnVampire(t.bob(), VAMP_MALKAVIAN_AUS, 5);
        CardView enhSenses = t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES);
        String ossEnterId = firstEnterCombatActionId(ossian);
        t.playAction(t.alice(), ossEnterId, ossian, ossian, Arg.of(Attributes.TARGET_MINION, bobMalk));
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobMalk);
        t.playFirstUsableAction(t.bob(), bobMalk, enhSenses);
        t.passAllActionImpulse();
        CombatView ossCombat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Round 1: bobMalk played [aus] during action -> only StrikeKind.NONE is legal!
        assertThat(ossCombat.legalStrikeCandidates(bobMalk.id()))
                .allSatisfy(sc -> assertThat(sc.kind()).isEqualTo(StrikeKind.NONE));
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE); // 2 damage -> bobMalk spends 2 blood to heal
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        // Ossian gained +2 life at end of round for 2 blood spent by bobMalk
        assertThat(ossian.optionalInteger(Attributes.LIFE, 0)).isEqualTo(6);

        // Political Antagonist: lock for +1 intercept to ANY player's Ventrue antitribu during political action
        CardView polAntag = t.spawnAlly(t.bob(), ALLY_POLITICAL_ANTAGONIST, 1);
        CardView carolVenAnti = t.spawnVampire(t.carol(), VAMP_VENTRUE_ANTI_4, 4);
        carolVenAnti.set(Attributes.INTERCEPT, 1);
        CardView krc = t.spawnHandCard(t.alice(), CARD_KINE_RESOURCES);
        aliceVamp.set(Attributes.LOCKED, false);
        aliceVamp.set(Attributes.STEALTH, 1); // total stealth 2 (1 + KRC 1) > Carol's intercept 1
        t.playFirstUsableAction(t.alice(), aliceVamp, krc);
        t.passActionImpulse(t.alice());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.carol());
        t.declareBlock(t.carol(), carolVenAnti);
        // Carol (intercept 1 < stealth 2) passes impulse so Bob (Political Antagonist controller) can grant +1 intercept
        t.passActionImpulseTo(t.bob());
        assertThat(isActionUsable(t, ALLY_POLITICAL_ANTAGONIST + ":intercept_other", polAntag, t.bob())).isTrue();
        t.playAction(t.bob(), ALLY_POLITICAL_ANTAGONIST + ":intercept_other", t.bob(), polAntag);
        assertThat(polAntag.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(2);
        // Intercept (2) now meets stealth (2) -> Alice declares action blocked and combat ends cleanly
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Ponticulus: +1 intercept on (D) at controller, lock for any Tremere +1 intercept, non-agg immunity
        CardView ponticulus = t.spawnAlly(t.alice(), ALLY_PONTICULUS, 1);
        CardView carolTremere = t.spawnVampire(t.carol(), VAMP_TREMERE_4, 4);
        t.enterMinionPhase(t.carol());
        carolVamp.set(Attributes.LOCKED, false);
        carolVamp.set(Attributes.STEALTH, 2);
        t.declareBleed(t.carol(), carolVamp); // Carol bleeds Alice (directed at Ponticulus's controller)
        t.passActionImpulse(t.carol());
        t.declareBlock(t.alice(), ponticulus);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();

        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.STEALTH, 2);
        t.declareBleed(t.bob(), bobVamp); // Bob bleeds Carol
        t.passActionImpulse(t.bob());
        t.declareBlock(t.carol(), carolTremere);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_PONTICULUS + ":intercept_other", ponticulus, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_PONTICULUS + ":intercept_other", t.alice(), ponticulus);
        assertThat(ponticulus.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passActionImpulseTo(t.carol());
        t.ceaseBlock(t.carol());
        t.resolveCurrentActionUnblocked();

        // Ponticulus non-aggravated combat damage immunity
        t.startCombatAtStep(bobVamp, ponticulus, CombatStep.CHOOSE_STRIKES, t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(ponticulus.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Puppeteer: [nec] 1L / [NEC] 2L, (D) steal ally or cap <= 4 vamp until EOT, EOT return / oust RFG
        t.enterMinionPhase(t.alice());
        CardView giovanni = t.spawnVampire(t.alice(), VAMP_GIOVANNI_NEC, 5);
        CardView pupHand = t.spawnHandCard(t.alice(), ALLY_PUPPETEER);
        t.playCardAction(t.alice(), pupHand, 1, giovanni); // superior [NEC] -> 2 life
        t.resolveCurrentActionUnblocked();
        assertThat(pupHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        pupHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        CardView bobCap4 = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView bobCap8 = t.spawnVampire(t.bob(), VAMP_VENTRUE_ANTI_8, 6);
        t.chooseAction(t.alice(), ALLY_PUPPETEER + ":steal_control", pupHand, pupHand);
        List<UUID> pupCands = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(pupCands).contains(bobCap4.id()).doesNotContain(bobCap8.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobCap4);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        assertThat(bobCap4.controllerId()).isEqualTo(t.alice().id());

        // Even if stolen vampire goes to torpor, EOT returns it to original controller (Bob)
        t.pushAndHandle(Events.changeMinionRegion(bobCap4.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.advanceToNextUnlock(t.bob());
        assertThat(bobCap4.controllerId()).isEqualTo(t.bob().id());

        // If original controller is ousted before EOT, stolen minion is removed from game
        t.enterMinionPhase(t.alice());
        pupHand.set(Attributes.LOCKED, false);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_THE_KNIGHTS, 2);
        t.playAction(t.alice(), ALLY_PUPPETEER + ":steal_control", pupHand, pupHand,
                Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(t.alice().id());
        t.bob().set(Attributes.OUSTED, true);
        t.advanceToNextUnlock(t.carol());
        assertThat(bobAlly.region()).isEqualTo(Region.REMOVED);
    }
}
