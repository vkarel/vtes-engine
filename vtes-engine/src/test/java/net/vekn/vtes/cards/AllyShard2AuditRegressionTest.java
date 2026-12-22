package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive regression test suite for Allies Shard 2 ({@code AllyCardsRtoZ.java},
 * 40 cards: {@code 101537 Rafastio Ghoul} through {@code 102202 Young Bloods}),
 * covering all 10 systemic ally engine fixes from Pass 2A and every implemented card
 * across {@code AllyShard2StubHelpersRtoT} and {@code AllyShard2StubHelpersVtoZ}.
 */
class AllyShard2AuditRegressionTest {

    // Verified KRCG crypt card IDs
    private static final String VAMP_BRUJAH = "201099";             // Paul Calderone (Brujah)
    private static final String VAMP_BRUJAH_ANTI = "201097";        // Patrick (Brujah antitribu, cap 4)
    private static final String VAMP_CAM_CAP8 = "201112";           // Petaniqua (Camarilla, cap 8+)
    private static final String VAMP_GANGREL_ANTI = "201123";       // Phillipe Rigaud (Gangrel antitribu)
    private static final String VAMP_GIOVANNI_NEC = "201209";       // Rudolfo Giovanni (Giovanni, NEC)
    private static final String VAMP_HECATA_OBL = "201717";         // Alek Konig (Hecata, OBL)
    private static final String VAMP_IMBUED = "200656";             // Jack "Hannibal137" Harmon (Imbued Defender, cap 4)
    private static final String VAMP_MINISTRY = "201109";           // Pentweret (Ministry)
    private static final String VAMP_RAVNOS_CHI = "200490";         // Gabrin (Ravnos, chi)
    private static final String VAMP_THN_SUP = "200167";            // The Baron (Samedi, THN)
    private static final String VAMP_TREMERE_6 = "201146";          // Quira, The Bitch Queen (Tremere, cap 6)
    private static final String VAMP_TZIMISCE = "200236";           // Caliban (Tzimisce, ANI AUS VIC)
    private static final String VAMP_VENTRUE_3 = "201539";          // Brock Sterling (Ventrue, cap 3)
    private static final String VAMP_VENTRUE_6 = "200040";          // Alan Sovereign (Ventrue, cap 6)

    // Verified KRCG support library card IDs
    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (ranged weapon, 2 pool)
    private static final String CARD_AID_FROM_BATS = "100029";      // Aid from Bats (Combat, [ani], 0 blood)
    private static final String CARD_AMARANTH = "100043";           // Amaranth (Combat, diablerie)
    private static final String CARD_ASSAULT_RIFLE = "100107";      // Assault Rifle (ranged weapon, 5 pool)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master, 0 pool)
    private static final String CARD_BOMB = "100233";               // Bomb (Equipment, 1 pool)
    private static final String CARD_BRASS_KNUCKLES = "100246";     // Brass Knuckles (Equipment, melee weapon, 0 pool)
    private static final String CARD_BUMS_RUSH = "100266";          // Bum's Rush (Action, enter combat)
    private static final String CARD_CHARNAS_IMP = "100335";        // Charnas the Imp (Retainer: Demon)
    private static final String CARD_CLAWS_OF_THE_DEAD = "100356";  // Claws of the Dead (Combat, [pro])
    private static final String CARD_CONSIGN_OBLIVION = "102288";   // Consign to Oblivion (Mod, [obl], 1 blood)
    private static final String CARD_DAWN_OPERATION = "100501";     // Dawn Operation (Mod, [for], 0 blood)
    private static final String CARD_DIVERSION = "100563";          // Diversion (Combat, Anarch, [cel]/[for]/[tha])
    private static final String CARD_FORCED_MARCH = "100761";       // Forced March (Mod, [cel][for], 0 blood)
    private static final String CARD_GUARDIAN_GHOUL = "100867";     // Guardian Ghoul (Ally, protects locations)
    private static final String CARD_HUNTERS_MARK = "102228";       // Hunter's Mark (Action, [cel][tha])
    private static final String CARD_JS_SIMMONS = "101015";         // J. S. Simmons, Esq. (Retainer, unique)
    private static final String CARD_KINE_RESOURCES = "101056";     // Kine Resources Contested (Political Action)
    private static final String CARD_LAPTOP = "101073";             // Laptop Computer (Equipment, 1 pool)
    private static final String CARD_MIRROR_WALK = "101223";        // Mirror Walk (Mod, [tha], 0 blood)
    private static final String CARD_RELENTLESS_REAPER = "101595";  // Relentless Reaper (Combat, [thn]/[for])
    private static final String CARD_SIDESLIP = "101779";           // Sideslip (Combat, [cel], 0 blood)
    private static final String CARD_SKIN_OF_ROCK = "101791";       // Skin of Rock (Combat, [for], 0 blood)
    private static final String CARD_SPORT_BIKE = "101856";         // Sport Bike (Equipment: Vehicle, 1 pool)
    private static final String CARD_TASTE_OF_DEATH = "101944";     // Taste of Death (Combat, [qui])
    private static final String CARD_TASTE_OF_VITAE = "101945";     // Taste of Vitae (Combat, disciplineless vampire)
    private static final String CARD_THEFT_OF_VITAE = "101966";     // Theft of Vitae (Combat, [tha], steal blood/life)
    private static final String CARD_TORN_SIGNPOST = "101993";      // Torn Signpost (Combat, [pot], 0 blood)
    private static final String CARD_VENTRUE_HQ = "102109";         // Ventrue Headquarters (Master: unique location)
    private static final String CARD_VESSEL = "102113";             // Vessel (Master: trifle)

    // Ally Shard 2 card IDs (all 40 cards: R–Z)
    private static final String ALLY_RAFASTIO_GHOUL = "101537";
    private static final String ALLY_REANIMATED_CORPSE = "101563";
    private static final String ALLY_REMNANT_ENDLESS_STORM = "101600";
    private static final String ALLY_RENEGADE_GAROU = "101602";
    private static final String ALLY_REPO_MAN = "101605";
    private static final String ALLY_ROCK_CAT = "101645";
    private static final String ALLY_ROM_GYPSY = "101650";
    private static final String ALLY_RON_ZERTNERT = "102389";
    private static final String ALLY_ROTTING_BEHEMOTH = "102304";
    private static final String ALLY_SAATET_TA = "101665";
    private static final String ALLY_SAMUEL_HAIGHT = "101675";
    private static final String ALLY_SCAPELLI = "101687";
    private static final String ALLY_SCREAMER = "102292";
    private static final String ALLY_SHADOW_COURT_SATYR = "101737";
    private static final String ALLY_SHAMBLING_HORDES = "101751";
    private static final String ALLY_THE_SLASHERS = "101799";
    private static final String ALLY_SPECTRAL_SERVITOR = "102296";
    private static final String ALLY_SUCCUBUS = "101892";
    private static final String ALLY_SURVIVALIST = "101910";
    private static final String ALLY_TALAQ = "101930";
    private static final String ALLY_TARA = "101937";
    private static final String ALLY_TERRORISTS = "101961";
    private static final String ALLY_THADIUS_ZHO = "101963";
    private static final String ALLY_TUNNEL_RUNNER = "102047";
    private static final String ALLY_TUTU = "102048";
    private static final String ALLY_TYE_COOPER = "102053";
    private static final String ALLY_UNDERBRIDGE_STRAY = "102065";
    private static final String ALLY_VAGABOND_MYSTIC = "102087";
    private static final String ALLY_VALERIE_DIAZ = "102245";
    private static final String ALLY_VENEFICTI = "102103";
    private static final String ALLY_VIVIENNE_GEROUX = "102128";
    private static final String ALLY_VOZHD_GRAVESEND = "102363";
    private static final String ALLY_VOZHD_JUIZ_DE_FORA = "102364";
    private static final String ALLY_VOZHD_SOFIA = "102267";
    private static final String ALLY_VOZHD_SZCZECIN = "102365";
    private static final String ALLY_WALKS_WITH_MIGHT = "102141";
    private static final String ALLY_WAR_GHOUL = "102144";
    private static final String ALLY_WENDELL_DELBURTON = "102173";
    private static final String ALLY_WEREWOLF_PACK = "102174";
    private static final String ALLY_YOUNG_BLOODS = "102202";

    private static boolean isActionUsable(CardTestHarness t, String actionId, View provider, View subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().findById(actionId).orElseThrow();
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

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

    private static void enterPlayDirectly(CardTestHarness t, CardView card) {
        card.moveTo(Region.READY);
        t.game().reconcile();
        t.game().view().fireTriggers(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
        t.game().handleAllEvents();
    }

    // =========================================================================
    // 0. Catalog & Systemic Ally Engine Fixes (All 10)
    // =========================================================================

    @Test
    void all40AllyShard2CardsRegisteredAndImplementedWithAuditedTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard2Ids = List.of(
                // Slice 1 (14)
                ALLY_RAFASTIO_GHOUL, ALLY_REANIMATED_CORPSE, ALLY_REMNANT_ENDLESS_STORM,
                ALLY_RENEGADE_GAROU, ALLY_REPO_MAN, ALLY_ROCK_CAT, ALLY_ROM_GYPSY,
                ALLY_RON_ZERTNERT, ALLY_ROTTING_BEHEMOTH, ALLY_SAATET_TA, ALLY_SAMUEL_HAIGHT,
                ALLY_SCAPELLI, ALLY_SCREAMER, ALLY_SHADOW_COURT_SATYR,
                // Slice 2 (13)
                ALLY_SHAMBLING_HORDES, ALLY_THE_SLASHERS, ALLY_SPECTRAL_SERVITOR, ALLY_SUCCUBUS,
                ALLY_SURVIVALIST, ALLY_TALAQ, ALLY_TARA, ALLY_TERRORISTS, ALLY_THADIUS_ZHO,
                ALLY_TUNNEL_RUNNER, ALLY_TUTU, ALLY_TYE_COOPER, ALLY_UNDERBRIDGE_STRAY,
                // Slice 3 (13)
                ALLY_VAGABOND_MYSTIC, ALLY_VALERIE_DIAZ, ALLY_VENEFICTI, ALLY_VIVIENNE_GEROUX,
                ALLY_VOZHD_GRAVESEND, ALLY_VOZHD_JUIZ_DE_FORA, ALLY_VOZHD_SOFIA,
                ALLY_VOZHD_SZCZECIN, ALLY_WALKS_WITH_MIGHT, ALLY_WAR_GHOUL,
                ALLY_WENDELL_DELBURTON, ALLY_WEREWOLF_PACK, ALLY_YOUNG_BLOODS);
        assertThat(shard2Ids).hasSize(40);

        for (String id : shard2Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isAlly()).as("Card %s isAlly", id).isTrue();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Fixed subtypes across all 13 subtype categories
        assertThat(t.cards().byId(ALLY_RAFASTIO_GHOUL).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(ALLY_REPO_MAN).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(ALLY_VIVIENNE_GEROUX).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(ALLY_WAR_GHOUL).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(ALLY_RON_ZERTNERT).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(ALLY_RON_ZERTNERT).hasSubtype("Government")).isTrue();
        assertThat(t.cards().byId(ALLY_TERRORISTS).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(ALLY_VAGABOND_MYSTIC).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(ALLY_VALERIE_DIAZ).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(ALLY_VALERIE_DIAZ).hasSubtype("Operation Antigen")).isTrue();
        assertThat(t.cards().byId(ALLY_WENDELL_DELBURTON).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(ALLY_YOUNG_BLOODS).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(ALLY_SAATET_TA).hasSubtype("Mummy")).isTrue();
        assertThat(t.cards().byId(ALLY_TUTU).hasSubtype("Mummy")).isTrue();
        assertThat(t.cards().byId(ALLY_ROCK_CAT).hasSubtype("Gargoyle creature")).isTrue();
        assertThat(t.cards().byId(ALLY_UNDERBRIDGE_STRAY).hasSubtype("Animal")).isTrue();
        assertThat(t.cards().byId(ALLY_REANIMATED_CORPSE).hasSubtype("Zombie")).isTrue();
        assertThat(t.cards().byId(ALLY_ROTTING_BEHEMOTH).hasSubtype("Zombie")).isTrue();
        assertThat(t.cards().byId(ALLY_SHAMBLING_HORDES).hasSubtype("Zombie")).isTrue();
        assertThat(t.cards().byId(ALLY_SCREAMER).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(ALLY_SPECTRAL_SERVITOR).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(ALLY_TYE_COOPER).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(ALLY_REMNANT_ENDLESS_STORM).hasSubtype("Werewolf")).isTrue();
        assertThat(t.cards().byId(ALLY_RENEGADE_GAROU).hasSubtype("Werewolf")).isTrue();
        assertThat(t.cards().byId(ALLY_SAMUEL_HAIGHT).hasSubtype("Werewolf")).isTrue();
        assertThat(t.cards().byId(ALLY_TUNNEL_RUNNER).hasSubtype("Werewolf")).isTrue();
        assertThat(t.cards().byId(ALLY_WALKS_WITH_MIGHT).hasSubtype("Werewolf")).isTrue();
        assertThat(t.cards().byId(ALLY_WEREWOLF_PACK).hasSubtype("Werewolf")).isTrue();
        assertThat(t.cards().byId(ALLY_SUCCUBUS).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(ALLY_TALAQ).hasSubtype("Mage")).isTrue();
        assertThat(t.cards().byId(ALLY_TARA).hasSubtype("Mage")).isTrue();
        assertThat(t.cards().byId(ALLY_THADIUS_ZHO).hasSubtype("Mage")).isTrue();
        assertThat(t.cards().byId(ALLY_VENEFICTI).hasSubtype("Mage")).isTrue();
        assertThat(t.cards().byId(ALLY_SHADOW_COURT_SATYR).hasSubtype("Changeling")).isTrue();

        // Unique vs non-unique metadata
        assertThat(t.cards().byId(ALLY_RAFASTIO_GHOUL).isUnique()).isFalse();
        assertThat(t.cards().byId(ALLY_REPO_MAN).isUnique()).isTrue();
        assertThat(t.cards().byId(ALLY_RON_ZERTNERT).isUnique()).isTrue();
        assertThat(t.cards().byId(ALLY_WAR_GHOUL).isUnique()).isFalse();
        assertThat(t.cards().byId(ALLY_VOZHD_GRAVESEND).isUnique()).isTrue();
        assertThat(t.cards().byId(ALLY_VOZHD_JUIZ_DE_FORA).isUnique()).isTrue();
        assertThat(t.cards().byId(ALLY_VOZHD_SOFIA).isUnique()).isTrue();
        assertThat(t.cards().byId(ALLY_VOZHD_SZCZECIN).isUnique()).isTrue();
        assertThat(t.cards().byId(ALLY_YOUNG_BLOODS).isUnique()).isTrue();

        // Banned, burnOption, cannotGainLife, cannotBlockVampires, immuneToNonAggravated
        assertThat(t.cards().byId(ALLY_ROM_GYPSY).isBanned()).isTrue();
        assertThat(t.cards().byId(ALLY_TERRORISTS).isBanned()).isTrue();
        assertThat(t.cards().byId(ALLY_VENEFICTI).isBurnOption()).isTrue();
        assertThat(t.cards().byId(ALLY_ROTTING_BEHEMOTH).get(Attributes.CANNOT_GAIN_LIFE)).isEqualTo("true");
        assertThat(t.cards().byId(ALLY_SHAMBLING_HORDES).get(Attributes.CANNOT_GAIN_LIFE)).isEqualTo("true");
        assertThat(t.cards().byId(ALLY_VAGABOND_MYSTIC).get(Attributes.CANNOT_BLOCK_VAMPIRES)).isEqualTo("true");
        assertThat(t.cards().byId(ALLY_TYE_COOPER).get(Attributes.IMMUNE_TO_NON_AGGRAVATED)).isEqualTo("true");
    }

    @Test
    void systemicPlayAsVampireSectTorporBurnLastLifeFailSingleDiscAndDiablerieBan() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView rafastio = t.spawnAlly(t.alice(), ALLY_RAFASTIO_GHOUL, 2);
        CardView vivienne = t.spawnAlly(t.alice(), ALLY_VIVIENNE_GEROUX, 2);
        CardView samuel = t.spawnAlly(t.alice(), ALLY_SAMUEL_HAIGHT, 4);
        CardView talaq = t.spawnAlly(t.alice(), ALLY_TALAQ, 3);
        CardView servitor = t.spawnAlly(t.alice(), ALLY_SPECTRAL_SERVITOR, 1);
        CardView satyr = t.spawnAlly(t.alice(), ALLY_SHADOW_COURT_SATYR, 3);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // 1. Default Sect.INDEPENDENT ([LSJ 20020503]): Rafastio Ghoul is Independent ONLY while playing [tha]
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(t.game(), rafastio)).isFalse();
        boolean rafastioIndepInCtx = CardRequirements.evaluateWithPlayAsVampire(
                t.game(), rafastio, CARD_MIRROR_WALK, GameActionType.MODIFIER,
                () -> CardRequirements.hasSect(Sect.INDEPENDENT).test(t.game(), rafastio));
        assertThat(rafastioIndepInCtx).isTrue();

        // Vivienne Geroux satisfies Sect.ANARCH while playing [cel]/[for], NOT outside ([ANK 20230417])
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), vivienne)).isFalse();
        boolean vivienneAnarchInCtx = CardRequirements.evaluateWithPlayAsVampire(
                t.game(), vivienne, CARD_DIVERSION, GameActionType.COMBAT,
                () -> CardRequirements.hasSect(Sect.ANARCH).test(t.game(), vivienne));
        assertThat(vivienneAnarchInCtx).isTrue();
        // Vivienne uses "cel and/or for", so she CAN satisfy dual-disc Forced March ([cel][for])
        boolean vivienneDual = CardRequirements.evaluateWithPlayAsVampire(
                t.game(), vivienne, CARD_FORCED_MARCH, GameActionType.MODIFIER,
                () -> CardRequirements.vampireWithAll("cel", "for").test(t.game(), vivienne));
        assertThat(vivienneDual).isTrue();

        // 2. Single-discipline "X or Y" limit ([LSJ 20011217]): Samuel Haight (cel,tha) & Talaq (qui,tha)
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), samuel, CARD_SIDESLIP, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("cel").test(t.game(), samuel))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), samuel, CARD_MIRROR_WALK, GameActionType.MODIFIER,
                () -> CardRequirements.vampireWith("tha").test(t.game(), samuel))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), samuel, CARD_HUNTERS_MARK, GameActionType.ACTION,
                () -> CardRequirements.vampireWithAll("cel", "tha").test(t.game(), samuel))).isFalse();

        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), talaq, CARD_TASTE_OF_DEATH, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("qui").test(t.game(), talaq))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), talaq, CARD_MIRROR_WALK, GameActionType.MODIFIER,
                () -> CardRequirements.vampireWith("tha").test(t.game(), talaq))).isTrue();
        // Talaq cannot satisfy BOTH qui and tha simultaneously in a single evaluation
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), talaq, CARD_TASTE_OF_DEATH, GameActionType.COMBAT,
                () -> CardRequirements.vampireWithAll("qui", "tha").test(t.game(), talaq))).isFalse();

        // 3. Torpor -> Burn ([LSJ 20060409]): sending an ally to TORPOR burns it to ASH_HEAP
        CardView allyToTorpor = t.spawnAlly(t.alice(), ALLY_THE_SLASHERS, 3);
        t.game().queue().push(Events.changeMinionRegion(
                allyToTorpor.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(allyToTorpor.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Last-life modifier fail ([ANK 20180928-1]): 1-life Spectral Servitor playing 1-blood [obl] modifier burns & fails action
        t.enterMinionPhase(t.alice());
        CardView consignHand = t.spawnHandCard(t.alice(), CARD_CONSIGN_OBLIVION);
        t.declareBleed(t.alice(), servitor);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t.playFirstUsableAction(t.alice(), servitor, consignHand);
        assertThat(servitor.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();

        // 5. Diablerie ban ([RTR 19970630]): Amaranth (100043) NOT assignable to Shadow Court Satyr even when stored
        CardView amaranth = t.spawnHandCard(t.alice(), CARD_AMARANTH);
        amaranth.moveTo(Region.REMOVED);
        amaranth.set(Attributes.SATYR_STORED_COMBAT_CARD, true);
        satyr.attachView(amaranth);
        t.game().reconcile();
        t.startCombatAtStep(satyr, bobVamp, CombatStep.END_OF_ROUND, t.alice());
        assertThat(t.usableActions(amaranth, satyr)).isEmpty();
        t.finishCombat();

        // 6. Contested guard on CANNOT_GAIN_LIFE & CANNOT_BLOCK_VAMPIRES
        CardView hordes = t.spawnAlly(t.alice(), ALLY_SHAMBLING_HORDES, 3);
        hordes.set(Attributes.LIFE, 5);
        assertThat(hordes.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        hordes.set(Attributes.CONTESTED, true);
        hordes.set(Attributes.LIFE, 5);
        assertThat(hordes.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);
        hordes.set(Attributes.CONTESTED, false);

        CardView mystic = t.spawnAlly(t.bob(), ALLY_VAGABOND_MYSTIC, 2);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aliceVamp);
        assertThat(t.currentAction().isBlockingForbidden(mystic)).isTrue();
        mystic.set(Attributes.CONTESTED, true);
        assertThat(t.currentAction().isBlockingForbidden(mystic)).isFalse();
        mystic.set(Attributes.CONTESTED, false);
        t.resolveCurrentActionUnblocked();
    }

    // =========================================================================
    // 1. Slice 1 (14 Cards: Rafastio Ghoul – Shadow Court Satyr)
    // =========================================================================

    @Test
    void rafastioGhoulReanimatedCorpseAndRemnantOfTheEndlessStorm() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView thnSupVamp = t.spawnVampire(t.alice(), VAMP_THN_SUP, 6);
        CardView thnInfVamp = t.spawnVampire(t.alice(), VAMP_THN_SUP, 6);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);

        // --- Rafastio Ghoul (101537): recruits for 3 pool, plays [tha] as cap-3 vampire ---
        CardView rafastioHand = t.spawnHandCard(t.alice(), ALLY_RAFASTIO_GHOUL);
        CardView mirrorWalkHand = t.spawnHandCard(t.alice(), CARD_MIRROR_WALK);
        t.enterMinionPhase(t.alice());
        int poolBefore = t.alice().pool();
        t.playFirstUsableAction(t.alice(), aliceVamp, rafastioHand);
        t.resolveCurrentActionUnblocked();
        assertThat(rafastioHand.region()).isEqualTo(Region.READY);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
        rafastioHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t.declareBleed(t.alice(), rafastioHand);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        // Rafastio Ghoul can play basic [tha] Mirror Walk (+1 stealth) when blocked
        List<GameActionDefinition> mwUsable = t.usableActions(mirrorWalkHand, rafastioHand);
        assertThat(mwUsable).hasSize(1);
        t.playFirstUsableAction(t.alice(), rafastioHand, mirrorWalkHand);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // --- Reanimated Corpse (101563): [thn] X / [THN] X+2 pathos, unlock burn -> 0 RFG, non-recruit RFG, combat-only [for] ---
        CardView corpseInfHand = t.spawnHandCard(t.alice(), ALLY_REANIMATED_CORPSE);
        CardView corpseSupHand = t.spawnHandCard(t.alice(), ALLY_REANIMATED_CORPSE);
        List<GameActionDefinition> corpseActions = t.usableActions(corpseInfHand, thnInfVamp);
        assertThat(corpseActions).hasSize(2);
        // Basic [thn] recruit with X=1 -> 1 pathos
        t.playAction(t.alice(), corpseActions.get(0).id(), thnInfVamp, corpseInfHand,
                Arg.of(Attributes.AMOUNT, "1"));
        t.resolveCurrentActionUnblocked();
        assertThat(corpseInfHand.region()).isEqualTo(Region.READY);
        assertThat(corpseInfHand.optionalInteger(Attributes.REANIMATED_CORPSE_PATHOS, 0)).isEqualTo(1);

        // Superior [THN] recruit with X=1 -> 3 pathos
        t.playAction(t.alice(), corpseActions.get(1).id(), thnSupVamp, corpseSupHand,
                Arg.of(Attributes.AMOUNT, "1"));
        t.resolveCurrentActionUnblocked();
        assertThat(corpseSupHand.region()).isEqualTo(Region.READY);
        assertThat(corpseSupHand.optionalInteger(Attributes.REANIMATED_CORPSE_PATHOS, 0)).isEqualTo(3);

        // Combat-only [for] check: Skin of Rock (Combat [for]) allowed, Dawn Operation (Mod [for]) forbidden
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), corpseSupHand, CARD_SKIN_OF_ROCK, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("for").test(t.game(), corpseSupHand))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), corpseSupHand, CARD_DAWN_OPERATION, GameActionType.MODIFIER,
                () -> CardRequirements.vampireWith("for").test(t.game(), corpseSupHand))).isFalse();

        // Unlock phase: mandatory burn 1 pathos -> corpseInf drops to 0 and RFGs; corpseSup drops to 2
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_REANIMATED_CORPSE + ":unlock_burn_pathos", corpseInfHand, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_REANIMATED_CORPSE + ":unlock_burn_pathos", t.alice(), corpseInfHand);
        assertThat(corpseInfHand.region()).isEqualTo(Region.REMOVED);
        t.playAction(t.alice(), ALLY_REANIMATED_CORPSE + ":unlock_burn_pathos", t.alice(), corpseSupHand);
        assertThat(corpseSupHand.region()).isEqualTo(Region.READY);
        assertThat(corpseSupHand.optionalInteger(Attributes.REANIMATED_CORPSE_PATHOS, 0)).isEqualTo(2);

        // Non-recruit enter-play (no pathos set) immediately removes from game ([LSJ 20071015] [ANK 20170309-2])
        CardView corpseDirect = t.spawnHandCard(t.alice(), ALLY_REANIMATED_CORPSE);
        enterPlayDirectly(t, corpseDirect);
        assertThat(corpseDirect.region()).isEqualTo(Region.REMOVED);

        // --- Remnant of the Endless Storm (101600): +1S/life, <=2 combat & non-combat cap, own-minion enter-combat, unlock heal ---
        CardView remnant = t.spawnAlly(t.alice(), ALLY_REMNANT_ENDLESS_STORM, 5);
        assertThat(remnant.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(6);
        remnant.set(Attributes.LIFE, 3);
        assertThat(remnant.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(4);

        // Non-combat damage cap <= 2: 4 damage reduces life by 2 (3 -> 1)
        MinionActionResolvers.inflictNonCombatDamage(t.game(), bobVamp, remnant, 4, false);
        t.game().handleAllEvents();
        assertThat(remnant.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Combat damage cap <= 2: 5-damage packet capped to 2 (5 -> 3)
        remnant.set(Attributes.LIFE, 5);
        t.enterMinionPhase(t.alice());
        // Own-minion enter-combat allowed
        String remnantEcId = firstEnterCombatActionId(remnant);
        t.chooseAction(t.alice(), remnantEcId, remnant, remnant);
        assertThat(currentEntityCandidates(t.game().view().currentGameAction().orElseThrow()))
                .contains(aliceVamp.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceVamp);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(aliceVamp.id());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Combat damage cap <= 2: 5-damage packet capped to 2 (5 -> 3)
        t.startCombatAtStep(remnant, bobVamp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        CombatView combat = t.currentCombat();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(remnant.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVamp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(5)
                .build());
        t.finishCombat();
        assertThat(remnant.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Mandatory unlock-phase heal: usable at life <= 4 (heals 3 -> 4), NOT usable at life == 5
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_REMNANT_ENDLESS_STORM + ":unlock_heal", remnant, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_REMNANT_ENDLESS_STORM + ":unlock_heal", t.alice(), remnant);
        assertThat(remnant.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        remnant.set(Attributes.LIFE, 5);
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_REMNANT_ENDLESS_STORM + ":unlock_heal", remnant, t.alice())).isFalse();
    }

    @Test
    void renegadeGarouRepoManAndRockCat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobCap3 = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView bobCap6 = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);

        // --- Renegade Garou (101602): mandatory limited additional strike, maneuver, +1S enter-combat, unlock heal ---
        CardView garou = t.spawnAlly(t.alice(), ALLY_RENEGADE_GAROU, 3);
        t.enterMinionPhase(t.alice());
        String garouEcId = firstEnterCombatActionId(garou);
        t.playAction(t.alice(), garouEcId, garou, garou, Arg.of(Attributes.TARGET_MINION, bobCap6));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Has once/combat maneuver effect
        CombatEffectView garouMan = t.findCombatEffect(ALLY_RENEGADE_GAROU + ":maneuver");
        assertThat(garouMan).isNotNull();

        // Round 1: choose strikes -> mandatory limited additional strike fires automatically ([PIB 20121028])
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // After round 1 normal strike resolution (Garou 2S -> bobCap6 loses 2; bobCap6 1S -> Garou loses 1),
        // combat automatically grants Renegade Garou its mandatory additional strike and re-enters CHOOSE_STRIKES in round 1!
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(t.currentCombat().round()).isEqualTo(1);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        // Bob took 2 + 2 = 4 damage (6 -> 2), Garou took 1 damage (3 -> 2)
        assertThat(bobCap6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(garou.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Mandatory unlock-phase heal at life <= 2 (2 -> 3)
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_RENEGADE_GAROU + ":unlock_heal", garou, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_RENEGADE_GAROU + ":unlock_heal", t.alice(), garou);
        assertThat(garou.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // --- Repo Man (101605): EOT recruiter unlock, +2 stealth top-down vehicle search & mandatory equip or burn ---
        t.enterMinionPhase(t.alice());
        CardView repoHand = t.spawnHandCard(t.alice(), ALLY_REPO_MAN);
        t.playFirstUsableAction(t.alice(), aliceVamp, repoHand);
        t.resolveCurrentActionUnblocked();
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aliceVamp.optionalBoolean(Attributes.REPO_MAN_EOT_UNLOCK, false)).isTrue();

        // End of turn unlocks recruiting vampire (ensure standard EOT triggers registered on harness player)
        t.alice().registerTriggers();
        t.enterDiscardPhase(t.alice());
        t.game().view().nextPhase();
        t.game().handleAllEvents();
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Advance to Alice's next turn so Repo Man's recruitment-turn action prohibition expires;
        // fill Alice's hand BEFORE spawning library cards so auto-draw never pulls them
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        fillHandToHandSize(t, t.alice());
        t.spawnLibraryCard(t.alice(), CARD_VESSEL);
        CardView bike = t.spawnLibraryCard(t.alice(), CARD_SPORT_BIKE);
        int poolBeforeBike = t.alice().pool();
        t.playAction(t.alice(), ALLY_REPO_MAN + ":find_vehicle", repoHand, repoHand);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        // Mandatory follow-up prompt chooses ready controlled recipient
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_REPO_MAN + ":choose_recipient");
        t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceVamp);
        t.passCancelWindow();
        assertThat(bike.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bike.attachedToId()).contains(aliceVamp.id());
        assertThat(t.alice().pool()).isEqualTo(poolBeforeBike - 1);

        // When no recipient can pay pool cost (1 pool < Helicopter's 3 pool cost), retrieved vehicle burns without cost
        repoHand.set(Attributes.LOCKED, false);
        t.alice().set(Attributes.POOL, 1);
        CardView heli = t.spawnLibraryCard(t.alice(), "100909");
        t.playAction(t.alice(), ALLY_REPO_MAN + ":find_vehicle", repoHand, repoHand);
        t.resolveCurrentActionUnblocked();
        assertThat(heli.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(1);
        t.alice().set(Attributes.POOL, 20);

        // --- Rock Cat (101645): [pot] cap 3, round-1 cap <= 3 vampire cannot strike, press, own-minion enter-combat ---
        CardView rockCat = t.spawnAlly(t.alice(), ALLY_ROCK_CAT, 4);
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), rockCat, CARD_TORN_SIGNPOST, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("pot").test(t.game(), rockCat))).isTrue();

        // Round 1 vs cap-3 vampire: cap-3 vampire CANNOT declare HAND_STRIKE ([LSJ 20001126])
        String rockEcId = firstEnterCombatActionId(rockCat);
        t.playAction(t.alice(), rockEcId, rockCat, rockCat, Arg.of(Attributes.TARGET_MINION, bobCap3));
        t.resolveCurrentActionUnblocked();
        assertThat(t.findCombatEffect(ALLY_ROCK_CAT + ":combat")).isNotNull();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThatThrownBy(() -> t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE))
                .isInstanceOf(net.vekn.vtes.exceptions.EngineInvalidArgumentException.class);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(rockCat.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Own-minion enter-combat allowed on Rock Cat
        rockCat.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), rockEcId, rockCat, rockCat, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(aliceVamp.id());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void romGypsyRonZertnertAndRottingBehemoth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_RAVNOS_CHI, 5);
        CardView hecata = t.spawnVampire(t.alice(), VAMP_HECATA_OBL, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobAlly1Life = t.spawnAlly(t.bob(), ALLY_THE_SLASHERS, 1);

        // --- Rom Gypsy (101650): .inPlayProvidedAbility() stealth (multiple in-play Rom Gypsies not blocked by card-play gate) ---
        CardView rom = t.spawnAlly(t.alice(), ALLY_ROM_GYPSY, 2);
        CardView rom2 = t.spawnAlly(t.alice(), ALLY_ROM_GYPSY, 2);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), ravnos);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_ROM_GYPSY + ":stealth", rom, ravnos)).isTrue();
        t.playAction(t.alice(), ALLY_ROM_GYPSY + ":stealth", ravnos, rom);
        assertThat(rom.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        // Bump blocker intercept so stealth is needed again; second Rom Gypsy still usable (.inPlayProvidedAbility)
        t.currentAction().set(Attributes.INTERCEPT, 1);
        assertThat(isActionUsable(t, ALLY_ROM_GYPSY + ":stealth", rom2, ravnos)).isTrue();
        t.playAction(t.alice(), ALLY_ROM_GYPSY + ":stealth", ravnos, rom2);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // --- Ron Zertnert (102389): 1R strike, 1/combat prevent, PRESS-step lock for 1 unpreventable damage ending combat ---
        CardView ron = t.spawnAlly(t.alice(), ALLY_RON_ZERTNERT, 2);
        // Test Ron's 1R strike & 1/combat prevent
        t.startCombatAtStep(ron, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, ron, ALLY_RON_ZERTNERT + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        CombatEffectView ronCombat = t.findCombatEffect(ALLY_RON_ZERTNERT + ":combat");
        t.preventDamage(t.alice(), t.damagePacketFor(ron).packetId(), ronCombat.id(), ALLY_RON_ZERTNERT + ":prevent", 1);
        t.finishCombat();
        assertThat(ron.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Test Ron's PRESS-step lock while another controlled minion is in combat: 1 unpreventable damage burns 1-life opponent & ends combat
        t.startCombatAtStep(ravnos, bobAlly1Life, CombatStep.PRESS, t.alice());
        t.passCombatImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_RON_ZERTNERT + ":press_damage", ron, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_RON_ZERTNERT + ":press_damage", t.alice(), ron);
        assertThat(ron.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentCombat().step()).isEqualTo(CombatStep.END_OF_COMBAT);
        t.finishCombat();
        assertThat(bobAlly1Life.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentCombat()).isEmpty();

        // --- Rotting Behemoth (102304): ActionKind.RECRUIT, onCardEnterPlay sacrifice, allowOwnMinions, fixed 102304:press ---
        CardView ashVamp = t.spawnAshHeapCard(t.alice(), VAMP_BRUJAH);
        CardView behemothHand = t.spawnHandCard(t.alice(), ALLY_ROTTING_BEHEMOTH);
        t.enterMinionPhase(t.alice());
        List<GameActionDefinition> behemothRecruits = t.usableActions(behemothHand, hecata);
        assertThat(behemothRecruits).hasSize(2);
        // Recruit at superior [OBL]
        t.playAction(t.alice(), behemothRecruits.get(1).id(), hecata, behemothHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();

        // Enter-play sacrifice prompt removes ash-heap minion from game
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.ROTTING_BEHEMOTH_REMOVE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashVamp);
        t.passCancelWindow();
        assertThat(ashVamp.region()).isEqualTo(Region.REMOVED);
        assertThat(behemothHand.region()).isEqualTo(Region.READY);

        // Without ash-heap minion, entering play burns Rotting Behemoth immediately
        CardView behemothNoAsh = t.spawnHandCard(t.alice(), ALLY_ROTTING_BEHEMOTH);
        enterPlayDirectly(t, behemothNoAsh);
        assertThat(behemothNoAsh.region()).isEqualTo(Region.ASH_HEAP);

        // allowOwnMinions=true on enter-combat
        behemothHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        String behemothEcId = firstEnterCombatActionId(behemothHand);
        t.playAction(t.alice(), behemothEcId, behemothHand, behemothHand,
                Arg.of(Attributes.TARGET_MINION, ravnos));
        t.resolveCurrentActionUnblocked();
        assertThat(behemothHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(ravnos.id());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Fixed 102304:press in round 1 PRESS step (2-player combat vs Bob's vampire)
        t.startCombatAtStep(behemothHand, bobVamp, CombatStep.PRESS, t.alice());
        assertThat(isActionUsable(t, ALLY_ROTTING_BEHEMOTH + ":press", behemothHand, behemothHand)).isTrue();
        t.playAction(t.alice(), ALLY_ROTTING_BEHEMOTH + ":press", behemothHand, behemothHand);
        assertThat(behemothHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(t.findCombatEffect(ALLY_ROTTING_BEHEMOTH + ":press_eff")).isNotNull();
        t.resolveHandStrikeCombat();
    }

    @Test
    void saatetTaSamuelHaightAndScapelli() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministry = t.spawnVampire(t.alice(), VAMP_MINISTRY, 5);
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView laptop = t.attachInPlayCard(t.bob(), bobVamp, CARD_LAPTOP);

        // --- Saatet-ta (101665): dynamic STEALTH/INTERCEPT/BLEED gating + shuffle-on-burn ---
        CardView saatet = t.spawnAlly(t.alice(), ALLY_SAATET_TA, 2);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), ministry);
        t.passActionImpulseTo(t.alice());
        // Before block attempt: only BLEED is eligible
        t.chooseAction(t.alice(), ALLY_SAATET_TA + ":grant_bonus", t.alice(), saatet);
        assertThat(currentOptionValues(t.game().view().currentGameAction().orElseThrow()))
                .containsExactly("BLEED");
        t.provideArg(t.alice(), Attributes.OPTION, "BLEED");
        t.passCancelWindow();
        assertThat(saatet.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);

        // Unlock Saatet-ta and test STEALTH when blocked at intercept >= stealth
        saatet.set(Attributes.LOCKED, false);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulseTo(t.alice());
        t.chooseAction(t.alice(), ALLY_SAATET_TA + ":grant_bonus", t.alice(), saatet);
        assertThat(currentOptionValues(t.game().view().currentGameAction().orElseThrow()))
                .containsExactlyInAnyOrder("STEALTH", "BLEED");
        t.provideArg(t.alice(), Attributes.OPTION, "STEALTH");
        t.passCancelWindow();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Test INTERCEPT when Bob's Ministry blocks Alice's +1 stealth bleed
        CardView bobSaatet = t.spawnAlly(t.bob(), ALLY_SAATET_TA, 2);
        ministry.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), ministry);
        t.currentAction().set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobMinistry);
        t.passActionImpulseTo(t.bob());
        t.chooseAction(t.bob(), ALLY_SAATET_TA + ":grant_bonus", t.bob(), bobSaatet);
        assertThat(currentOptionValues(t.game().view().currentGameAction().orElseThrow()))
                .containsExactly("INTERCEPT");
        t.provideArg(t.bob(), Attributes.OPTION, "INTERCEPT");
        t.passCancelWindow();
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        // Intercept == stealth (1 == 1), so block succeeds into combat -> resolve combat cleanly
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // Shuffle into owner's library on burn
        fillHandToHandSize(t, t.alice());
        StandardGameActions.burnPermanentToAshHeap(t.game(), saatet);
        t.game().handleAllEvents();
        assertThat(saatet.region()).isEqualTo(Region.LIBRARY);

        // --- Samuel Haight (101675): bleed boost (+ last-life fail), steal-equip strike, Red List ref, unlock heal ---
        CardView samuel = t.spawnAlly(t.alice(), ALLY_SAMUEL_HAIGHT, 4);
        t.declareBleed(t.alice(), samuel);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_SAMUEL_HAIGHT + ":bleed_boost", samuel, samuel);
        assertThat(samuel.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(1);
        // Once per action: cannot use a second time in the same action
        assertThat(isActionUsable(t, ALLY_SAMUEL_HAIGHT + ":bleed_boost", samuel, samuel)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Steal-equipment strike: dodged keeps Laptop; non-dodged steals Laptop
        // (101675:choose_steal_equip attaches the strike effect and declares Samuel's strike automatically)
        t.startCombatAtStep(samuel, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), ALLY_SAMUEL_HAIGHT + ":choose_steal_equip", samuel, samuel,
                Arg.of(Attributes.TARGET_CARD, laptop));
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();
        assertThat(laptop.attachedToId()).contains(bobVamp.id());

        t.startCombatAtStep(samuel, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, samuel, ALLY_SAMUEL_HAIGHT + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(laptop.attachedToId()).contains(samuel.id());

        // Now bobVamp has NO stealable equipment -> steal strike forbidden ([RTR 19980928])
        t.startCombatAtStep(samuel, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(isActionUsable(t, ALLY_SAMUEL_HAIGHT + ":choose_steal_equip", samuel, samuel)).isFalse();
        assertThatThrownBy(() -> t.chooseCardStrike(
                t.alice(), StrikeKind.SPECIAL, samuel, ALLY_SAMUEL_HAIGHT + ":combat"))
                .isInstanceOf(net.vekn.vtes.exceptions.EngineInvalidArgumentException.class);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // +1 stealth Red List referendum dynamically grants RED_LIST_MARK / RED_LIST_ENTER_COMBAT
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), ALLY_SAMUEL_HAIGHT + ":red_list_referendum", bobVamp, samuel);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.bob(), bobVamp);
        assertThat(CardRequirements.isRedList().test(t.game(), samuel)).isTrue();
        t.enterMasterPhase(t.bob(), 1);
        assertThat(isActionUsable(t, StandardGameActions.RED_LIST_MARK, samuel, t.bob())).isTrue();
        t.playAction(t.bob(), StandardGameActions.RED_LIST_MARK, t.bob(), samuel);
        t.enterMinionPhase(t.bob());
        bobVamp.set(Attributes.LOCKED, false);
        assertThat(isActionUsable(t, StandardGameActions.RED_LIST_ENTER_COMBAT, samuel, bobVamp)).isTrue();

        // Mandatory unlock-phase heal at life <= 3
        samuel.set(Attributes.LIFE, 2);
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_SAMUEL_HAIGHT + ":unlock_heal", samuel, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_SAMUEL_HAIGHT + ":unlock_heal", t.alice(), samuel);
        assertThat(samuel.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Last-life bleed boost burns Samuel Haight and fails ongoing action
        t.enterMinionPhase(t.alice());
        samuel.set(Attributes.LIFE, 1);
        samuel.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), samuel);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_SAMUEL_HAIGHT + ":bleed_boost", samuel, samuel);
        assertThat(samuel.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();

        // --- Scapelli (101687): 2R strike + once/combat press to continue ---
        CardView scapelli = t.spawnAlly(t.alice(), ALLY_SCAPELLI, 3);
        bobVamp.set(Attributes.BLOOD, 5);
        t.startCombatAtStep(scapelli, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, scapelli, ALLY_SCAPELLI + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        CombatEffectView scapelliEff = t.findCombatEffect(ALLY_SCAPELLI + ":combat");
        t.press(t.alice(), scapelliEff.id(), "press", PressDirection.CONTINUE);
        t.resolveHandStrikeCombat();
    }

    @Test
    void screamerAndShadowCourtSatyr() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobGangrelAnti = t.spawnVampire(t.bob(), VAMP_GANGREL_ANTI, 5);
        CardView bobOtherAlly = t.spawnAlly(t.bob(), ALLY_THE_SLASHERS, 3);
        CardView screamer1 = t.spawnAlly(t.bob(), ALLY_SCREAMER, 1);
        CardView screamer2 = t.spawnAlly(t.bob(), ALLY_SCREAMER, 1);

        // --- Screamer (102292): fail_action in AS_THE_ACTION_IS_ANNOUNCED + minus_stealth out-of-turn & pass reset ---
        t.enterMinionPhase(t.alice());
        CardView bumsRush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playFirstUsableAction(t.alice(), aliceVamp, bumsRush, Arg.of(Attributes.TARGET_MINION, bobOtherAlly));
        // Action pauses in AS_THE_ACTION_IS_ANNOUNCED because Screamer's fail_action is playable!
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t.passActionImpulseTo(t.bob());
        assertThat(isActionUsable(t, ALLY_SCREAMER + ":fail_action", screamer1, t.bob())).isTrue();
        // minus_stealth is blocked in AS_THE_ACTION_IS_ANNOUNCED
        assertThat(isActionUsable(t, ALLY_SCREAMER + ":minus_stealth", screamer1, t.bob())).isFalse();
        t.playAction(t.bob(), ALLY_SCREAMER + ":fail_action", t.bob(), screamer1);
        assertThat(screamer1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();

        // minus_stealth usable out-of-turn against predator/prey during BLOCK_ATTEMPT & resets passes
        aliceVamp.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), aliceVamp);
        t.currentAction().set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobGangrelAnti);
        t.passActionImpulseTo(t.bob());
        t.currentAction().set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isActionUsable(t, ALLY_SCREAMER + ":minus_stealth", screamer2, t.bob())).isTrue();
        t.playAction(t.bob(), ALLY_SCREAMER + ":minus_stealth", t.bob(), screamer2);
        assertThat(screamer2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().stealth()).isEqualTo(0);
        assertThat(t.currentAction().optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isEqualTo(0);
        // Stealth is now 0 == intercept 0, so block succeeds into combat -> resolve combat cleanly
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // --- Shadow Court Satyr (101737): enter-play combat card storage (Region.REMOVED), once/combat non-cancelable play ---
        t.enterMinionPhase(t.bob());
        bobGangrelAnti.set(Attributes.LOCKED, false);
        CardView satyrHand = t.spawnHandCard(t.bob(), ALLY_SHADOW_COURT_SATYR);
        CardView tasteHand = t.spawnHandCard(t.bob(), CARD_TASTE_OF_VITAE);
        t.playFirstUsableAction(t.bob(), bobGangrelAnti, satyrHand);
        t.resolveCurrentActionUnblocked();

        // Enter-play prompt stores Taste of Vitae (disciplineless vampire combat card, [LSJ 20080717])
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_SHADOW_COURT_SATYR + ":store_combat");
        t.provideArg(t.bob(), Attributes.TARGET_CARD, tasteHand);
        t.passCancelWindow();
        assertThat(tasteHand.region()).isEqualTo(Region.REMOVED);
        assertThat(tasteHand.optionalBoolean(Attributes.SATYR_STORED_COMBAT_CARD, false)).isTrue();
        assertThat(tasteHand.attachedToId()).contains(satyrHand.id());

        // Play stored disciplineless Taste of Vitae in combat -> non-cancelable, stays stored on Satyr!
        t.startCombatAtStep(satyrHand, aliceVamp, CombatStep.CHOOSE_STRIKES, t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);
        t.passCombatImpulseTo(t.bob());
        List<GameActionDefinition> satyrUsable = t.usableActions(tasteHand, satyrHand);
        assertThat(satyrUsable).isNotEmpty();
        t.chooseAction(t.bob(), satyrUsable.getFirst().id(), satyrHand, tasteHand);
        // Non-cancelable: resolves immediately without entering CANCEL_WINDOW!
        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(tasteHand.region()).isEqualTo(Region.REMOVED);
        assertThat(tasteHand.attachedToId()).contains(satyrHand.id());
        // Once per combat: cannot play stored card a second time this combat
        assertThat(t.usableActions(tasteHand, satyrHand)).isEmpty();
        t.finishCombat();

        // Split-discipline combat card (Relentless Reaper [thn]/[for], [LSJ 20021210-2]) stored on Satyr #2
        CardView satyr2 = t.spawnAlly(t.bob(), ALLY_SHADOW_COURT_SATYR, 3);
        CardView reaper = t.spawnHandCard(t.bob(), CARD_RELENTLESS_REAPER);
        reaper.moveTo(Region.REMOVED);
        reaper.set(Attributes.SATYR_STORED_COMBAT_CARD, true);
        satyr2.attachView(reaper);
        t.game().reconcile();
        t.startCombatAtStep(satyr2, aliceVamp, CombatStep.PRESS, t.bob());
        t.passCombatImpulseTo(t.bob());
        assertThat(t.usableActions(reaper, satyr2)).isNotEmpty();
        t.finishCombat();
    }

    // =========================================================================
    // 2. Slice 2 (13 Cards: Shambling Hordes – Underbridge Stray)
    // =========================================================================

    @Test
    void shamblingHordesSlashersSpectralServitorAndSuccubus() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView giovanni = t.spawnVampire(t.alice(), VAMP_GIOVANNI_NEC, 6);
        CardView hecata = t.spawnVampire(t.alice(), VAMP_HECATA_OBL, 6);
        CardView tremere = t.spawnVampire(t.bob(), VAMP_TREMERE_6, 6);
        CardView bobImbued = t.spawnVampire(t.bob(), VAMP_IMBUED, 0);
        bobImbued.set(Attributes.LIFE, 1);

        // --- Shambling Hordes (101751): [NEC] 4L, enter-play RFG/burn, +1S/life + simultaneous snapshot, cannotGainLife, own-minion EC ---
        CardView ashVamp = t.spawnAshHeapCard(t.alice(), VAMP_BRUJAH);
        CardView hordesHand = t.spawnHandCard(t.alice(), ALLY_SHAMBLING_HORDES);
        t.enterMinionPhase(t.alice());
        List<GameActionDefinition> hordesRecruits = t.usableActions(hordesHand, giovanni);
        assertThat(hordesRecruits).hasSize(2);
        t.playAction(t.alice(), hordesRecruits.get(1).id(), giovanni, hordesHand);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashVamp);
        t.passCancelWindow();
        assertThat(ashVamp.region()).isEqualTo(Region.REMOVED);
        assertThat(hordesHand.region()).isEqualTo(Region.READY);
        assertThat(hordesHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(hordesHand.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(4);
        // cannotGainLife blocks life increase
        hordesHand.set(Attributes.LIFE, 5);
        assertThat(hordesHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Simultaneous strike strength snapshot ([LSJ 20030307]): Tremere plays Theft of Vitae (steals 1 life at normal speed)
        // simultaneously with Shambling Hordes hand strike -> Hordes still inflicts full 4 damage (not 3)!
        CardView theftHand = t.spawnHandCard(t.bob(), CARD_THEFT_OF_VITAE);
        t.startCombatAtStep(hordesHand, tremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.playFirstUsableAction(t.bob(), tremere, theftHand);
        t.finishCombat();
        // Tremere started at 6, gained 1 from Theft of Vitae (capped at 6), and took 4 damage -> 2 blood!
        assertThat(hordesHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(tremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Own-minion enter-combat allowed on Shambling Hordes
        hordesHand.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        hordesHand.set(Attributes.LOCKED, false);
        String hordesEcId = firstEnterCombatActionId(hordesHand);
        t.playAction(t.alice(), hordesEcId, hordesHand, hordesHand, Arg.of(Attributes.TARGET_MINION, giovanni));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(giovanni.id());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // --- The Slashers (101799): 1R strike ---
        CardView slashers = t.spawnAlly(t.alice(), ALLY_THE_SLASHERS, 3);
        tremere.set(Attributes.BLOOD, 5);
        t.startCombatAtStep(slashers, tremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, slashers, ALLY_THE_SLASHERS + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(tremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // --- Spectral Servitor (102296): ActionKind.RECRUIT, first-recruit unlock, [OBL] keep vs mandatory unlock burn ---
        CardView servSupHand = t.spawnHandCard(t.alice(), ALLY_SPECTRAL_SERVITOR);
        CardView servInfHand = t.spawnHandCard(t.alice(), ALLY_SPECTRAL_SERVITOR);
        t.enterMinionPhase(t.alice());
        hecata.set(Attributes.LOCKED, false);
        List<GameActionDefinition> servRecruits = t.usableActions(servSupHand, hecata);
        assertThat(servRecruits).hasSize(2);
        // First recruit at [OBL] -> unlocks hecata!
        t.playAction(t.alice(), servRecruits.get(1).id(), hecata, servSupHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        assertThat(servSupHand.region()).isEqualTo(Region.READY);
        assertThat(hecata.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Second recruit at [obl] -> does NOT unlock hecata
        t.playAction(t.alice(), servRecruits.get(0).id(), hecata, servInfHand);
        t.resolveCurrentActionUnblocked();
        assertThat(hecata.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Unlock phase: [OBL] keep pays 1 pool; [obl] mandatory unlock_burn burns to ash heap
        t.advanceToNextUnlock(t.alice());
        int poolBeforeKeep = t.alice().pool();
        assertThat(isActionUsable(t, ALLY_SPECTRAL_SERVITOR + ":keep", servSupHand, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_SPECTRAL_SERVITOR + ":keep", t.alice(), servSupHand);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeKeep - 1);
        assertThat(servSupHand.region()).isEqualTo(Region.READY);

        assertThat(isActionUsable(t, ALLY_SPECTRAL_SERVITOR + ":keep", servInfHand, t.alice())).isFalse();
        assertThat(isActionUsable(t, ALLY_SPECTRAL_SERVITOR + ":unlock_burn", servInfHand, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_SPECTRAL_SERVITOR + ":unlock_burn", t.alice(), servInfHand);
        assertThat(servInfHand.region()).isEqualTo(Region.ASH_HEAP);

        // --- Succubus (101892): Imbued zero-life -> INCAPACITATED, last-life bleed_boost fails action ---
        CardView succubus = t.spawnAlly(t.alice(), ALLY_SUCCUBUS, 3);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), ALLY_SUCCUBUS + ":steal", succubus, succubus,
                Arg.of(Attributes.TARGET_MINION, bobImbued));
        t.resolveCurrentActionUnblocked();
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);

        succubus.set(Attributes.LIFE, 1);
        succubus.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), succubus);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_SUCCUBUS + ":bleed_boost", succubus, succubus);
        assertThat(succubus.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void survivalistTalaqTaraTerroristsAndThadiusZho() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView brujahAnti = t.spawnVampire(t.alice(), VAMP_BRUJAH_ANTI, 5);
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_RAVNOS_CHI, 1);
        CardView bobReady = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 2);

        // --- Survivalist (101910): 2R strike + lock to grant controlled Brujah antitribu 1 maneuver ---
        CardView survivalist = t.spawnAlly(t.alice(), ALLY_SURVIVALIST, 1);
        t.startCombatAtStep(survivalist, bobReady, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, survivalist, ALLY_SURVIVALIST + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();

        t.startCombatAtStep(brujahAnti, bobReady, CombatStep.DETERMINE_RANGE, t.alice());
        t.passCombatImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_SURVIVALIST + ":grant_maneuver", survivalist, brujahAnti)).isTrue();
        t.playAction(t.alice(), ALLY_SURVIVALIST + ":grant_maneuver", brujahAnti, survivalist);
        assertThat(survivalist.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.findCombatEffect(ALLY_SURVIVALIST + ":man_eff")).isNotNull();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();

        // --- Talaq (101930): 1R strike, maneuver, [qui]/[tha] cap-3 ---
        CardView talaq = t.spawnAlly(t.alice(), ALLY_TALAQ, 3);
        t.startCombatAtStep(talaq, bobReady, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(t.findCombatEffect(ALLY_TALAQ + ":combat")).isNotNull();
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, talaq, ALLY_TALAQ + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobReady.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // --- Tara (101937): 1R strike, (D) burn equipment on Ravnos -> blood = printed cost (min 1) ---
        CardView tara = t.spawnAlly(t.alice(), ALLY_TARA, 2);
        CardView knucklesOnRavnos = t.attachInPlayCard(t.alice(), ravnos, CARD_BRASS_KNUCKLES); // 0 cost -> min 1 blood
        CardView rifleOnRavnos = t.attachInPlayCard(t.alice(), ravnos, CARD_ASSAULT_RIFLE);    // 5 cost -> +5 capped
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), ALLY_TARA + ":burn_equip", tara, tara,
                Arg.of(Attributes.TARGET_CARD, knucklesOnRavnos));
        t.resolveCurrentActionUnblocked();
        assertThat(knucklesOnRavnos.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ravnos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        tara.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_TARA + ":burn_equip", tara, tara,
                Arg.of(Attributes.TARGET_CARD, rifleOnRavnos));
        t.resolveCurrentActionUnblocked();
        assertThat(rifleOnRavnos.region()).isEqualTo(Region.ASH_HEAP);
        // Gabrin started at 1 blood -> +1 (Brass Knuckles) = 2 -> +5 (Assault Rifle) = 7
        assertThat(ravnos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);

        // --- Terrorists (101961): +1 stealth ActionKind.EQUIP searching library for Bomb (100233) ---
        CardView terrorists = t.spawnAlly(t.alice(), ALLY_TERRORISTS, 1);
        fillHandToHandSize(t, t.alice());
        CardView bombInLib = t.spawnLibraryCard(t.alice(), CARD_BOMB);
        int poolBeforeBomb = t.alice().pool();
        t.playAction(t.alice(), ALLY_TERRORISTS + ":equip_bomb", terrorists, terrorists);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.EQUIP);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_TERRORISTS + ":choose_bomb");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bombInLib);
        t.passCancelWindow();
        assertThat(bombInLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bombInLib.attachedToId()).contains(terrorists.id());
        assertThat(t.alice().pool()).isEqualTo(poolBeforeBomb - 1);

        // --- Thadius Zho (101963): 2R + maneuver + +1 stealth ready-only burn blood (excludes torpor!) ---
        CardView thadius = t.spawnAlly(t.alice(), ALLY_THADIUS_ZHO, 2);
        int bobBloodBefore = bobReady.optionalInteger(Attributes.BLOOD, 0);
        t.chooseAction(t.alice(), ALLY_THADIUS_ZHO + ":burn_blood", thadius, thadius);
        List<UUID> thadiusTargets = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(thadiusTargets).contains(bobReady.id()).doesNotContain(bobTorpor.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobReady);
        t.passCancelWindow();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobReady.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 1);

        t.startCombatAtStep(thadius, bobReady, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(t.findCombatEffect(ALLY_THADIUS_ZHO + ":combat")).isNotNull();
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, thadius, ALLY_THADIUS_ZHO + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
    }

    @Test
    void tunnelRunnerTutuTyeCooperAndUnderbridgeStray() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobTremere = t.spawnVampire(t.bob(), VAMP_TREMERE_6, 5);
        CardView bobTorporVamp = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 2);
        CardView laptopOnTorpor = t.attachInPlayCard(t.bob(), bobTorporVamp, CARD_LAPTOP);
        CardView laptopOnReady = t.attachInPlayCard(t.bob(), bobTremere, CARD_LAPTOP);
        CardView bobHandCard = t.spawnHandCard(t.bob(), CARD_VESSEL);

        // --- Tunnel Runner (102047): [ani], repeatable burn-life stealth (+ last-life fail), POST_ACTION peek, steal-life retaliation, unlock heal ---
        CardView runner = t.spawnAlly(t.alice(), ALLY_TUNNEL_RUNNER, 3);
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), runner, CARD_AID_FROM_BATS, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("ani").test(t.game(), runner))).isTrue();

        // Environmental retaliation ([RTR 19970630]): opposing vampire stealing 1 life takes 1 environmental normal damage
        int tremereBloodBefore = bobTremere.optionalInteger(Attributes.BLOOD, 0);
        CardView theftHand = t.spawnHandCard(t.bob(), CARD_THEFT_OF_VITAE);
        t.startCombatAtStep(runner, bobTremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE); // 1 damage
        t.playFirstUsableAction(t.bob(), bobTremere, theftHand); // steals 1 life (+1 blood) -> takes 1 env damage!
        t.finishCombat();
        // Tremere: 5 + 1 (stolen) - 1 (hand strike) - 1 (environmental retaliation) = 4!
        assertThat(bobTremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(tremereBloodBefore - 1);
        assertThat(runner.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Mandatory unlock-phase heal (2 -> 3)
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, ALLY_TUNNEL_RUNNER + ":unlock_heal", runner, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_TUNNEL_RUNNER + ":unlock_heal", t.alice(), runner);
        assertThat(runner.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Repeatable burn-life stealth (3 -> 2 -> 1) + optional POST_ACTION hand peek
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), runner);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobTremere);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_TUNNEL_RUNNER + ":stealth", runner, runner);
        t.currentAction().set(Attributes.INTERCEPT, 1);
        t.playAction(t.alice(), ALLY_TUNNEL_RUNNER + ":stealth", runner, runner);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        assertThat(runner.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        // Advance through resolution into POST_ACTION window
        t.advanceActionTo(ActionState.POST_ACTION);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_TUNNEL_RUNNER + ":peek_hand", runner, runner)).isTrue();
        t.playAction(t.alice(), ALLY_TUNNEL_RUNNER + ":peek_hand", runner, runner);
        assertThat(bobHandCard.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t.alice().id());
        t.passAllActionImpulse();

        // Last-life burn on Tunnel Runner stealth fails ongoing action
        runner.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), runner);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobTremere);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_TUNNEL_RUNNER + ":stealth", runner, runner);
        assertThat(runner.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();

        // --- Tutu (102048): 1/combat dodge, minion-phase unlock, (D) steal torpor equipment, shuffle-on-burn ---
        CardView tutu = t.spawnAlly(t.alice(), ALLY_TUTU, 3);
        t.startCombatAtStep(tutu, bobTremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.DODGE, tutu, ALLY_TUTU + ":dodge");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(tutu.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // (D) steal torpor equipment (excludes ready vampire's equipment!)
        t.chooseAction(t.alice(), ALLY_TUTU + ":steal_torpor_equip", tutu, tutu);
        List<UUID> tutuTargets = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(tutuTargets).contains(laptopOnTorpor.id()).doesNotContain(laptopOnReady.id());
        t.provideArg(t.alice(), Attributes.TARGET_CARD, laptopOnTorpor);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        assertThat(laptopOnTorpor.attachedToId()).contains(tutu.id());
        assertThat(tutu.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Minion-phase unlock ability
        assertThat(isActionUsable(t, ALLY_TUTU + ":unlock", tutu, tutu)).isTrue();
        t.playAction(t.alice(), ALLY_TUTU + ":unlock", tutu, tutu);
        assertThat(tutu.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Shuffle into owner's library on burn
        fillHandToHandSize(t, t.alice());
        StandardGameActions.burnPermanentToAshHeap(t.game(), tutu);
        t.game().handleAllEvents();
        assertThat(tutu.region()).isEqualTo(Region.LIBRARY);

        // --- Tye Cooper (102053): non-agg immunity in & out of combat, (D) burn non-ready + optional ash-heap retrieval ---
        CardView tye = t.spawnAlly(t.alice(), ALLY_TYE_COOPER, 1);
        // Out of combat normal damage -> 0 lost
        MinionActionResolvers.inflictNonCombatDamage(t.game(), bobTremere, tye, 2, false);
        t.game().handleAllEvents();
        assertThat(tye.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        // In combat normal hand strike -> 0 lost
        t.startCombatAtStep(tye, bobTremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(tye.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // (D) burn non-ready minion + optional ash-heap library retrieval (excludes crypt cards!)
        // Clear Tutu from library and 1 hand card so retrieving ashLibCard does not exceed hand size 7
        tutu.moveTo(Region.REMOVED);
        t.alice().hand().getFirst().moveTo(Region.REMOVED);
        t.alice().reconcile();
        CardView ashLibCard = t.spawnAshHeapCard(t.alice(), CARD_VESSEL);
        CardView ashCryptCard = t.spawnAshHeapCard(t.alice(), VAMP_BRUJAH);
        t.playAction(t.alice(), ALLY_TYE_COOPER + ":burn_non_ready", tye, tye,
                Arg.of(Attributes.TARGET_MINION, bobTorporVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTorporVamp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_TYE_COOPER + ":retrieve_ash");
        List<UUID> retrieveCands = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(retrieveCands).contains(ashLibCard.id()).doesNotContain(ashCryptCard.id());
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashLibCard);
        t.passCancelWindow();
        assertThat(ashLibCard.region()).isEqualTo(Region.HAND);

        // Aggravated damage still burns Tye Cooper
        MinionActionResolvers.inflictNonCombatDamage(t.game(), bobTremere, tye, 1, true);
        t.game().handleAllEvents();
        assertThat(tye.region()).isEqualTo(Region.ASH_HEAP);

        // --- Underbridge Stray (102065): press gated to PRESS + impulse; unlock uses effectiveTargetPlayerId() & excludes self ---
        CardView stray1 = t.spawnAlly(t.alice(), ALLY_UNDERBRIDGE_STRAY, 1);
        CardView stray2 = t.spawnAlly(t.alice(), ALLY_UNDERBRIDGE_STRAY, 1);
        CardView lockedAliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        lockedAliceVamp.set(Attributes.LOCKED, true);
        stray2.set(Attributes.LOCKED, true);

        // Press NOT usable in CHOOSE_STRIKES, usable in CombatStep.PRESS with impulse
        t.startCombatAtStep(lockedAliceVamp, bobTremere, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(isActionUsable(t, ALLY_UNDERBRIDGE_STRAY + ":press", stray1, t.alice())).isFalse();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.passCombatImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_UNDERBRIDGE_STRAY + ":press", stray1, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_UNDERBRIDGE_STRAY + ":press", t.alice(), stray1);
        assertThat(stray1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.findCombatEffect(ALLY_UNDERBRIDGE_STRAY + ":press_effect")).isNotNull();
        t.finishCombat();

        // Unlock usable out-of-turn on directed action targeting controller; excludes self!
        t.enterMinionPhase(t.bob());
        bobTremere.set(Attributes.LOCKED, false);
        t.declareBleed(t.bob(), bobTremere);
        t.passActionImpulseTo(t.alice());
        assertThat(isActionUsable(t, ALLY_UNDERBRIDGE_STRAY + ":unlock", stray2, t.alice())).isTrue();
        t.chooseAction(t.alice(), ALLY_UNDERBRIDGE_STRAY + ":unlock", t.alice(), stray2);
        List<UUID> unlockCands = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(unlockCands).contains(lockedAliceVamp.id()).doesNotContain(stray2.id());
        t.provideArg(t.alice(), Attributes.TARGET_MINION, lockedAliceVamp);
        t.passCancelWindow();
        assertThat(stray2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(lockedAliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();
    }

    // =========================================================================
    // 3. Slice 3 (13 Cards: Vagabond Mystic – Young Bloods)
    // =========================================================================

    @Test
    void vagabondMysticValerieDiazVenefictiAndVivienneGeroux() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 5);
        CardView bobCap6 = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobCap8 = t.spawnVampire(t.bob(), VAMP_CAM_CAP8, 5);

        // --- Vagabond Mystic (102087): cannotBlockVampires, heal_ally blocked in DAMAGE_RESOLUTION & uses STARTING_LIFE ---
        CardView mystic = t.spawnAlly(t.alice(), ALLY_VAGABOND_MYSTIC, 2);
        CardView injuredAlly = t.spawnAlly(t.alice(), ALLY_UNDERBRIDGE_STRAY, 1);
        injuredAlly.set(Attributes.STARTING_LIFE, 2); // [ANI] starting life = 2

        // Blocked during CombatStep.DAMAGE_RESOLUTION ([LSJ 20001111])
        t.startCombatAtStep(injuredAlly, bobCap6, CombatStep.DAMAGE_RESOLUTION, t.alice());
        assertThat(isActionUsable(t, ALLY_VAGABOND_MYSTIC + ":heal_ally", mystic, t.alice())).isFalse();
        t.finishCombat();

        // Usable outside DAMAGE_RESOLUTION and heals up to STARTING_LIFE (1 -> 2)
        t.enterMinionPhase(t.alice());
        assertThat(isActionUsable(t, ALLY_VAGABOND_MYSTIC + ":heal_ally", mystic, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_VAGABOND_MYSTIC + ":heal_ally", t.alice(), mystic,
                Arg.of(Attributes.TARGET_MINION, injuredAlly));
        assertThat(mystic.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(injuredAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // --- Valerie Diaz (102245): 1 pool once/round non-agg packet immunity vs vampire + optional post-combat unlock ---
        CardView valerie = t.spawnAlly(t.alice(), ALLY_VALERIE_DIAZ, 3);
        valerie.set(Attributes.LOCKED, true);
        CardView bob0BloodVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 0);
        t.startCombatAtStep(valerie, bob0BloodVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE); // 1 dmg on 0-blood vamp -> sends bob0BloodVamp to TORPOR!
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);   // 1 normal dmg on Valerie
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.alice());
        int alicePoolBefore = t.alice().pool();
        DamagePacket valeriePkt = t.damagePacketFor(valerie);
        assertThat(isActionUsable(t, ALLY_VALERIE_DIAZ + ":prevent_non_agg", valerie, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_VALERIE_DIAZ + ":prevent_non_agg", t.alice(), valerie,
                Arg.of(Attributes.OPTION, String.valueOf(valeriePkt.packetId())));
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        // Once per round: cannot use again in the same round
        assertThat(isActionUsable(t, ALLY_VALERIE_DIAZ + ":prevent_non_agg", valerie, t.alice())).isFalse();
        t.finishCombat();
        assertThat(valerie.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(bob0BloodVamp.region()).isEqualTo(Region.TORPOR);
        // Post-combat unlock prompt opens because opposing vampire is not ready!
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(ALLY_VALERIE_DIAZ + ":post_combat_unlock");
        t.provideArg(t.alice(), Attributes.OPTION, "UNLOCK");
        t.passCancelWindow();
        assertThat(valerie.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // --- Veneficti (102103): (D) steal demon ally / burn demon retainer + targeting immunity vs allies & cap <= 6 vampires ---
        CardView veneficti = t.spawnAlly(t.alice(), ALLY_VENEFICTI, 2);
        CardView bobDemonAlly = t.spawnAlly(t.bob(), ALLY_SUCCUBUS, 3);
        CardView bobDemonRetainer = t.attachInPlayCard(t.bob(), bobCap6, CARD_CHARNAS_IMP);
        t.enterMinionPhase(t.alice());
        // Steal opposing demon ally
        t.playAction(t.alice(), ALLY_VENEFICTI + ":steal_or_burn_demon", veneficti, veneficti,
                Arg.of(Attributes.TARGET_CARD, bobDemonAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(bobDemonAlly.controllerId()).isEqualTo(t.alice().id());
        // Burn demon retainer
        veneficti.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_VENEFICTI + ":steal_or_burn_demon", veneficti, veneficti,
                Arg.of(Attributes.TARGET_CARD, bobDemonRetainer));
        t.resolveCurrentActionUnblocked();
        assertThat(bobDemonRetainer.region()).isEqualTo(Region.ASH_HEAP);

        // Targeting immunity: Bob's ally & cap-6 vampire CANNOT target Veneficti with Bum's Rush; cap-8 CAN!
        t.enterMinionPhase(t.bob());
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_THE_SLASHERS, 3);
        CardView bums1 = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        GameActionDefinition bumsDef = t.usableActions(bums1, bobCap6).getFirst();
        t.chooseAction(t.bob(), bumsDef.id(), bobCap6, bums1);
        assertThat(currentEntityCandidates(t.game().view().currentGameAction().orElseThrow()))
                .doesNotContain(veneficti.id());
        t.provideArg(t.bob(), Attributes.TARGET_MINION, aliceVamp);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        CardView bums2 = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        t.chooseAction(t.bob(), t.usableActions(bums2, bobAlly).getFirst().id(), bobAlly, bums2);
        assertThat(currentEntityCandidates(t.game().view().currentGameAction().orElseThrow()))
                .doesNotContain(veneficti.id());
        t.provideArg(t.bob(), Attributes.TARGET_MINION, aliceVamp);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        CardView bums3 = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        t.chooseAction(t.bob(), t.usableActions(bums3, bobCap8).getFirst().id(), bobCap8, bums3);
        assertThat(currentEntityCandidates(t.game().view().currentGameAction().orElseThrow()))
                .contains(veneficti.id());
        t.provideArg(t.bob(), Attributes.TARGET_MINION, veneficti);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // --- Vivienne Geroux (102128): own vampires -1 stealth on political actions, give control, other vampire steal ---
        CardView vivienne = t.spawnAlly(t.alice(), ALLY_VIVIENNE_GEROUX, 2);
        t.enterMinionPhase(t.alice());
        aliceVamp.set(Attributes.LOCKED, false);
        CardView polHand = t.spawnHandCard(t.alice(), "100059");
        t.playFirstUsableAction(t.alice(), aliceVamp, polHand);
        // Political action base stealth is 1, minus 1 from Vivienne = 0!
        assertThat(t.currentAction().stealth()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), aliceVamp);

        // Own vampire gives control of Vivienne to Bob
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_VIVIENNE_GEROUX + ":give_control", aliceVamp, vivienne,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(vivienne.controllerId()).isEqualTo(t.bob().id());

        // Now Alice's vampire steals Vivienne back from Bob!
        aliceVamp.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_VIVIENNE_GEROUX + ":steal", aliceVamp, vivienne);
        t.resolveCurrentActionUnblocked();
        assertThat(vivienne.controllerId()).isEqualTo(t.alice().id());
    }

    @Test
    void allFourVozhdsAndWarGhoul() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzimisce = t.spawnVampire(t.alice(), VAMP_TZIMISCE, 7);
        CardView bobTremere = t.spawnVampire(t.bob(), VAMP_TREMERE_6, 6);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_VENTRUE_HQ);

        // --- The Vozhd of Gravesend (102363): RECRUIT, enter-play sacrifice, passive prevent_1, cancel_strike ---
        CardView sacRetainer1 = t.attachInPlayCard(t.alice(), tzimisce, CARD_JS_SIMMONS);
        CardView gravesendHand = t.spawnHandCard(t.alice(), ALLY_VOZHD_GRAVESEND);
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), tzimisce, gravesendHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.WAR_GHOUL_SACRIFICE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, sacRetainer1);
        t.passCancelWindow();
        assertThat(sacRetainer1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(gravesendHand.region()).isEqualTo(Region.READY);

        // Cancel strike card played from hand (Theft of Vitae) in CANCEL_WINDOW + passive prevent_1
        CardView theftHand = t.spawnHandCard(t.bob(), CARD_THEFT_OF_VITAE);
        t.startCombatAtStep(gravesendHand, bobTremere, CombatStep.CHOOSE_STRIKES, t.bob());
        GameActionDefinition theftDef = t.usableActions(theftHand, bobTremere).getFirst();
        t.chooseAction(t.bob(), theftDef.id(), bobTremere, theftHand);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        // Priority passes to Alice -> Vozhd of Gravesend cancels strike by burning 1 life!
        while (!t.alice().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.game().queue().push(Events.passCancelPriority(
                    t.game().view().priorityPlayerId().orElseThrow()));
            t.game().handleAllEvents();
        }
        assertThat(isActionUsable(t, ALLY_VOZHD_GRAVESEND + ":cancel_strike", gravesendHand, gravesendHand)).isTrue();
        t.playAction(t.alice(), ALLY_VOZHD_GRAVESEND + ":cancel_strike", gravesendHand, gravesendHand);
        assertThat(gravesendHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        CombatEffectView gravesendPrevent = t.findCombatEffect(ALLY_VOZHD_GRAVESEND + ":prevent_1");
        assertThat(gravesendPrevent).isNotNull();
        // Cancel window closed; Bob still holds CHOOSE_STRIKES impulse (since Bob's Theft of Vitae was canceled)
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        t.preventDamage(t.alice(), t.damagePacketFor(gravesendHand).packetId(),
                gravesendPrevent.id(), ALLY_VOZHD_GRAVESEND + ":prevent_1_spec", 1);
        t.finishCombat();
        assertThat(gravesendHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // --- The Vozhd of Juiz de Fora (102364): RECRUIT, post-enter-play sacrifice, [ani] cap 5, steal_blood UNLOCK_PHASE ---
        CardView sacAlly2 = t.spawnAlly(t.alice(), ALLY_THE_SLASHERS, 3);
        CardView juizHand = t.spawnHandCard(t.alice(), ALLY_VOZHD_JUIZ_DE_FORA);
        tzimisce.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(t.alice(), tzimisce, juizHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, sacAlly2);
        t.passCancelWindow();
        assertThat(sacAlly2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(juizHand.region()).isEqualTo(Region.READY);

        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), juizHand, CARD_AID_FROM_BATS, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("ani").test(t.game(), juizHand))).isTrue();

        juizHand.set(Attributes.LIFE, 3);
        // Blocked outside UNLOCK_PHASE
        assertThat(isActionUsable(t, ALLY_VOZHD_JUIZ_DE_FORA + ":steal_blood", juizHand, t.alice())).isFalse();
        t.advanceToNextUnlock(t.alice());
        int tzimBloodBefore = tzimisce.optionalInteger(Attributes.BLOOD, 0);
        assertThat(isActionUsable(t, ALLY_VOZHD_JUIZ_DE_FORA + ":steal_blood", juizHand, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_VOZHD_JUIZ_DE_FORA + ":steal_blood", t.alice(), juizHand,
                Arg.of(Attributes.TARGET_MINION, tzimisce),
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(juizHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);
        assertThat(tzimisce.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(tzimBloodBefore - 2);
        // Once per turn
        juizHand.set(Attributes.LIFE, 4);
        assertThat(isActionUsable(t, ALLY_VOZHD_JUIZ_DE_FORA + ":steal_blood", juizHand, t.alice())).isFalse();

        // --- The Vozhd of Sofia (102267): RECRUIT, post-enter-play sacrifice, 3R, discard_for_life UNLOCK_PHASE ---
        t.enterMinionPhase(t.alice());
        CardView sacAlly3 = t.spawnAlly(t.alice(), ALLY_THE_SLASHERS, 3);
        CardView sofiaHand = t.spawnHandCard(t.alice(), ALLY_VOZHD_SOFIA);
        tzimisce.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(t.alice(), tzimisce, sofiaHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, sacAlly3);
        t.passCancelWindow();
        assertThat(sacAlly3.region()).isEqualTo(Region.ASH_HEAP);

        // 3R strike
        bobTremere.set(Attributes.BLOOD, 6);
        t.startCombatAtStep(sofiaHand, bobTremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, sofiaHand, ALLY_VOZHD_SOFIA + ":combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobTremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Unlock-phase discard ally/retainer for +2 life (uncapped, once/turn)
        CardView discardRetainer = t.spawnHandCard(t.alice(), CARD_JS_SIMMONS);
        assertThat(isActionUsable(t, ALLY_VOZHD_SOFIA + ":discard_for_life", sofiaHand, t.alice())).isFalse();
        t.advanceToNextUnlock(t.alice());
        int sofiaLifeBefore = sofiaHand.optionalInteger(Attributes.LIFE, 0);
        t.playAction(t.alice(), ALLY_VOZHD_SOFIA + ":discard_for_life", t.alice(), sofiaHand,
                Arg.of(Attributes.TARGET_CARD, discardRetainer));
        assertThat(discardRetainer.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sofiaHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(sofiaLifeBefore + 2);
        CardView discardRetainer2 = t.spawnHandCard(t.alice(), CARD_JS_SIMMONS);
        assertThat(isActionUsable(t, ALLY_VOZHD_SOFIA + ":discard_for_life", sofiaHand, t.alice())).isFalse();
        discardRetainer2.moveTo(Region.ASH_HEAP);

        // --- The Vozhd of Szczecin (102365): RECRUIT, post-enter-play sacrifice, prevent ([pro] discard), out-of-turn unlock ---
        t.enterMinionPhase(t.alice());
        CardView sacAlly4 = t.spawnAlly(t.alice(), ALLY_THE_SLASHERS, 3);
        CardView szczecinHand = t.spawnHandCard(t.alice(), ALLY_VOZHD_SZCZECIN);
        tzimisce.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(t.alice(), tzimisce, szczecinHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, sacAlly4);
        t.passCancelWindow();
        assertThat(sacAlly4.region()).isEqualTo(Region.ASH_HEAP);

        // Discard Protean card during DAMAGE_RESOLUTION to prevent 2 damage
        CardView clawsInHand = t.spawnHandCard(t.alice(), CARD_CLAWS_OF_THE_DEAD);
        t.startCombatAtStep(szczecinHand, bobTremere, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.alice());
        t.playAction(t.alice(), ALLY_VOZHD_SZCZECIN + ":prevent", szczecinHand, szczecinHand,
                Arg.of(Attributes.TARGET_CARD, clawsInHand));
        assertThat(clawsInHand.region()).isEqualTo(Region.ASH_HEAP);
        CombatEffectView szczecinPrev = t.findCombatEffect(ALLY_VOZHD_SZCZECIN + ":prevent_eff");
        t.preventDamage(t.alice(), t.damagePacketFor(szczecinHand).packetId(), szczecinPrev.id(), "prevent", 1);
        t.finishCombat();
        assertThat(szczecinHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);

        // Out-of-turn unlock: NOT usable in Alice's minion phase, usable in Bob's minion phase
        szczecinHand.set(Attributes.LOCKED, true);
        assertThat(isActionUsable(t, ALLY_VOZHD_SZCZECIN + ":unlock", szczecinHand, tzimisce)).isFalse();
        t.enterMinionPhase(t.bob());
        int tzimBlood = tzimisce.optionalInteger(Attributes.BLOOD, 0);
        assertThat(isActionUsable(t, ALLY_VOZHD_SZCZECIN + ":unlock", szczecinHand, tzimisce)).isTrue();
        t.playAction(t.alice(), ALLY_VOZHD_SZCZECIN + ":unlock", tzimisce, szczecinHand);
        assertThat(szczecinHand.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(tzimisce.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(tzimBlood - 1);

        // --- War Ghoul (102144): RECRUIT, enter-play sacrifice, prevent_1, burn_location honoring Guardian Ghoul ---
        t.enterMinionPhase(t.alice());
        CardView sacAlly5 = t.spawnAlly(t.alice(), ALLY_THE_SLASHERS, 3);
        CardView warGhoulHand = t.spawnHandCard(t.alice(), ALLY_WAR_GHOUL);
        tzimisce.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(t.alice(), tzimisce, warGhoulHand);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.RECRUIT);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, sacAlly5);
        t.passCancelWindow();
        assertThat(sacAlly5.region()).isEqualTo(Region.ASH_HEAP);

        // War Ghoul burn_location honors Guardian Ghoul (100867) saving Bob's location!
        CardView bobGuardian = t.spawnAlly(t.bob(), CARD_GUARDIAN_GHOUL, 1);
        t.playAction(t.alice(), ALLY_WAR_GHOUL + ":burn_location", warGhoulHand, warGhoulHand,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        assertThat(warGhoulHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(CARD_GUARDIAN_GHOUL + ":prevent_location_burn");
        t.provideArg(t.bob(), Attributes.OPTION, "burn");
        t.passCancelWindow();
        assertThat(bobGuardian.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLoc.region()).isEqualTo(Region.IN_PLAY);

        // Second War Ghoul without Guardian Ghoul burns Bob's location cleanly
        CardView warGhoul2 = t.spawnAlly(t.alice(), ALLY_WAR_GHOUL, 5);
        t.playAction(t.alice(), ALLY_WAR_GHOUL + ":burn_location", warGhoul2, warGhoul2,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        assertThat(warGhoul2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void walksWithMightWendellDelburtonWerewolfPackAndYoungBloods() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        CardView bobVampCap6 = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 5);
        CardView bobVampCap8 = t.spawnVampire(t.bob(), VAMP_CAM_CAP8, 5);

        // --- Walks-With-Might (102141): +1 intercept vs Ministry, Master +1 pool for controller, -1 incoming damage (1->0!) ---
        CardView walks = t.spawnAlly(t.alice(), ALLY_WALKS_WITH_MIGHT, 4);
        // Master card (Blood Doll, 0 printed pool) costs Alice +1 pool ([LSJ 20081124-1])
        t.enterMasterPhase(t.alice(), 2);
        CardView bloodDollAlice = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        int alicePoolBefore = t.alice().pool();
        t.playMaster(t.alice(), bloodDollAlice, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Does NOT increase Bob's Master cost
        t.enterMasterPhase(t.bob(), 2);
        CardView bloodDollBob = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        int bobPoolBefore = t.bob().pool();
        t.playMaster(t.bob(), bloodDollBob, Arg.of(Attributes.TARGET_MINION, bobVampCap6));
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);

        // +1 intercept blocking Ministry, +0 vs non-Ministry
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobMinistry);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), walks);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.currentAction().set(Attributes.STEALTH, 2);
        t.passActionImpulseTo(t.alice());
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();

        t.declareBleed(t.bob(), bobVampCap6);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), walks);
        assertThat(t.currentAction().intercept()).isEqualTo(0);
        t.currentAction().set(Attributes.STEALTH, 1);
        t.passActionImpulseTo(t.alice());
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();

        // -1 incoming damage: 1-damage hand strike becomes 0 damage!
        t.startCombatAtStep(walks, bobVampCap6, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE); // 1 damage -> reduced by 1 -> 0!
        t.finishCombat();
        assertThat(walks.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        // 3-damage packet becomes 2 damage (4 -> 2)
        t.startCombatAtStep(walks, bobVampCap6, CombatStep.DAMAGE_RESOLUTION, t.alice());
        t.currentCombat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(t.currentCombat().nextDamageSequence())
                .targetMinionId(walks.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVampCap6.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        t.finishCombat();
        assertThat(walks.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // --- Wendell Delburton (102173): 2R, +2 melee weapon damage, maneuver, unlock heal <= 2 & unlock 2 unpreventable damage ---
        CardView wendell = t.spawnAlly(t.alice(), ALLY_WENDELL_DELBURTON, 2);
        CardView knucklesOnWendell = t.attachInPlayCard(t.alice(), wendell, CARD_BRASS_KNUCKLES);
        bobVampCap6.set(Attributes.BLOOD, 5);
        t.startCombatAtStep(wendell, bobVampCap6, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(t.findCombatEffect(ALLY_WENDELL_DELBURTON + ":combat")).isNotNull();
        // Brass Knuckles is melee (+1S) + Wendell's +2 melee weapon bonus -> 0 + 1 + 2 = 3 damage!
        t.chooseWeaponStrike(t.alice(), knucklesOnWendell);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobVampCap6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(wendell.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Mandatory unlock-phase heal (1 -> 2) AND mandatory unlock-phase 2 unpreventable damage to controlled ready vampire
        t.advanceToNextUnlock(t.alice());
        int aliceVampBloodBefore = aliceVamp.optionalInteger(Attributes.BLOOD, 0);
        assertThat(isActionUsable(t, ALLY_WENDELL_DELBURTON + ":unlock_heal", wendell, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_WENDELL_DELBURTON + ":unlock_heal", t.alice(), wendell);
        assertThat(wendell.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        assertThat(isActionUsable(t, ALLY_WENDELL_DELBURTON + ":unlock_damage", wendell, t.alice())).isTrue();
        t.playAction(t.alice(), ALLY_WENDELL_DELBURTON + ":unlock_damage", t.alice(), wendell,
                Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(aliceVampBloodBefore - 2);

        // --- Werewolf Pack (102174): immune to melee weapon damage, takes normal hand/ranged damage ---
        CardView pack = t.spawnAlly(t.alice(), ALLY_WEREWOLF_PACK, 3);
        CardView bobKnuckles = t.attachInPlayCard(t.bob(), bobVampCap6, CARD_BRASS_KNUCKLES);
        CardView bobMagnum = t.attachInPlayCard(t.bob(), bobVampCap8, CARD_MAGNUM);
        // Melee weapon strike (Brass Knuckles) deals 0 damage to Werewolf Pack
        t.startCombatAtStep(pack, bobVampCap6, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseWeaponStrike(t.bob(), bobKnuckles);
        t.finishCombat();
        assertThat(pack.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Ranged weapon strike (.44 Magnum, 2R) deals normal 2 damage to Werewolf Pack (3 -> 1)
        t.startCombatAtStep(pack, bobVampCap8, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseWeaponStrike(t.bob(), bobMagnum);
        t.finishCombat();
        assertThat(pack.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // --- Young Bloods (102202): +1S (D) burn 2 blood from locked cap < 8 (fizzles if unlocked), opposing vamp gains 2 blood on burn ---
        CardView youngBloods = t.spawnAlly(t.alice(), ALLY_YOUNG_BLOODS, 3);
        CardView bobLockedCap6 = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 4);
        bobLockedCap6.set(Attributes.LOCKED, true);
        bobVampCap8.set(Attributes.LOCKED, true);
        bobMinistry.set(Attributes.LOCKED, false);

        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), ALLY_YOUNG_BLOODS + ":burn_blood", youngBloods, youngBloods);
        List<UUID> ybTargets = currentEntityCandidates(t.game().view().currentGameAction().orElseThrow());
        assertThat(ybTargets)
                .contains(bobLockedCap6.id())
                .doesNotContain(bobVampCap8.id())  // cap >= 8 excluded
                .doesNotContain(bobMinistry.id()); // unlocked excluded
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobLockedCap6);
        t.passCancelWindow();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobLockedCap6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Fizzles if target becomes unlocked before resolution ([ANK 20210124])
        youngBloods.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), ALLY_YOUNG_BLOODS + ":burn_blood", youngBloods, youngBloods,
                Arg.of(Attributes.TARGET_MINION, bobLockedCap6));
        bobLockedCap6.set(Attributes.LOCKED, false);
        t.resolveCurrentActionUnblocked();
        assertThat(bobLockedCap6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Opposing vampire gains 2 blood when burning Young Bloods in combat ([LSJ 20080212])
        youngBloods.set(Attributes.LIFE, 1);
        CardView bobKiller = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 4);
        t.startCombatAtStep(youngBloods, bobKiller, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE); // 2 dmg on bobKiller (4 -> 2)
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);   // 1 dmg burns youngBloods -> bobKiller gains +2 blood (2 -> 4)!
        t.finishCombat();
        assertThat(youngBloods.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobKiller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Opposing vampire burning Young Bloods as an action also gains 2 blood
        CardView youngBloods2 = t.spawnAlly(t.alice(), ALLY_YOUNG_BLOODS, 3);
        bobKiller.set(Attributes.BLOOD, 3);
        bobKiller.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobKiller);
        StandardGameActions.burnPermanentToAshHeap(t.game(), youngBloods2);
        t.game().handleAllEvents();
        assertThat(youngBloods2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobKiller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        t.resolveCurrentActionUnblocked();
    }
}
