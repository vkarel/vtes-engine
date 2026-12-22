package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive regression test suite for all 54 Retainer cards ({@code 100286 Camarilla Vitae Slave}
 * through {@code 102210 Zombie}) and all 14 systemic retainer engine fixes from Pass 1A-1 / 1A-2 / 1B.
 */
class RetainerAuditRegressionTest {

    // Verified KRCG crypt card IDs
    private static final String VAMP_LASOMBRA_2INF = "200203";   // Black Wallace (Lasombra, cap 6, obt tha DOM POT)
    private static final String VAMP_GIOVANNI_NEC = "200643";    // Isabel Giovanni (Giovanni, cap 5, pot DOM NEC)
    private static final String VAMP_TREMERE_THA = "200285";     // Cohn Rose (Tremere, cap 5, aus dom pre THA)
    private static final String VAMP_MALKAVIAN = "200012";       // Adelaide Davis (Malkavian, Camarilla, cap 4)
    private static final String VAMP_TZIMISCE_VIC = "200236";    // Caliban (Tzimisce, cap 6, ANI AUS VIC)
    private static final String VAMP_ANARCH = "201657";          // Anita Wainwright (Brujah, Anarch, cap 3, cel pre)
    private static final String VAMP_BAALI = "201240";           // Sargon (Baali, cap 5, cel dai obf pre)
    private static final String VAMP_GANGREL_ANI_PRO = "200523"; // Gitane St. Claire (Gangrel, cap 7, ANI FOR PRO)
    private static final String VAMP_CAINE_ANI = "201742";       // Berenguela (Path of Caine, cap 6, ANI OBF POT)
    private static final String VAMP_AKUNANSE = "200353";        // Dolie (Akunanse, Laibon, cap 3, abo ani)
    private static final String VAMP_LAIBON = "200009";          // Abu Nuwasi (Ishtarri, Laibon, cap 3, cel for)
    private static final String VAMP_RAVNOS_ANI = "201683";      // Roberto Rivamonte (Ravnos, Anarch, cap 6, ANI OBF PRE)
    private static final String VAMP_PRO_SER_SUP = "200994";     // Mirembe Kabbada (cap 5, ani PRO SER)
    private static final String VAMP_PRO_SER_INF = "200267";     // Charlie Tyne (cap 4, obf pro ser)
    private static final String VAMP_BANU_HAQIM = "200004";      // Abd al-Rashid (Banu Haqim, cap 5, obf CEL QUI)
    private static final String VAMP_BANU_HAQIM_2 = "201756";    // Hekla (Banu Haqim, cap 5, cel POT THA)
    private static final String VAMP_MINISTRY = "201577";        // Aluc Romas de Leon (Ministry, Anarch, cap 5, aus obf pro PRE)
    private static final String VAMP_GARGOYLE = "200563";        // Handsome Dan (Gargoyle, Anarch, cap 5, aus cel for pot vis)
    private static final String VAMP_MYT_SUP = "200127";         // The Arcadian (cap 8, chi for DOM MYT OBT)
    private static final String VAMP_MYT_INF = "200311";         // Dame Hollerton (cap 5, myt DOM OBT)
    private static final String VAMP_TOREADOR = "201746";        // Cyan Sin (Toreador, cap 2, cel)
    private static final String VAMP_HARBINGER = "200019";       // Agaitas (Harbinger of Skulls, cap 6, for AUS NEC)
    private static final String VAMP_OBT_SUP = "201575";         // Alicia Cortez (cap 8, CEL DOM OBT)
    private static final String VAMP_CAM_SMALL = "200022";       // Agrippina (Nosferatu, Camarilla, cap 4, pot OBF)
    private static final String VAMP_CAM_LARGE = "200243";       // Cardano (Tremere, Camarilla, cap 9, ani aus cel DOM FOR THA)
    private static final String VAMP_MYT_NEC = "200172";         // Bartholomew (cap 8, dom obt AUS MYT NEC)
    private static final String VAMP_TEM_PRE = "200037";         // Al-Muntaquim (cap 8, obf pre FOR POT TEM)
    private static final String VAMP_THA_NO_DOM = "201738";      // Algirdas (cap 7, pot ANI CEL THA)
    private static final String VAMP_IMBUED = "200656";          // Jack "Hannibal137" Harmon (Imbued, cap 4)

    // Verified KRCG support library card IDs
    private static final String CARD_MAGNUM = "100001";           // .44 Magnum (ranged weapon, 2 dmg, maneuver)
    private static final String CARD_BASTARD_SWORD = "100139";    // Bastard Sword (melee weapon, 1 dmg)
    private static final String CARD_BLUR = "100227";             // Blur (Combat, [cel], additional strikes)
    private static final String CARD_BUMS_RUSH = "100266";        // Bum's Rush (Action, disciplineless enter combat)
    private static final String CARD_CHEAT_THE_FATES = "100336";  // Cheat the Fates (Action, [pre]/[tem])
    private static final String CARD_CLAWS = "100356";            // Claws of the Dead (Combat, [pro], agg)
    private static final String CARD_ENKIL_COG = "100645";        // Enkil Cog (Modifier, out-of-turn action)
    private static final String CARD_FAMILIAL_BOND = "100699";    // Familial Bond (Reaction, on block failed)
    private static final String CARD_FLAK_JACKET = "100739";      // Flak Jacket (Equipment, 1 prevent/combat)
    private static final String CARD_GOVERN = "100845";           // Govern the Unaligned (Action, [dom], 1 blood)
    private static final String CARD_LOST_IN_CROWDS = "101125";   // Lost in Crowds (Modifier, [obf], +1/+2 stealth)
    private static final String CARD_MAJESTY = "101144";          // Majesty (Combat, [pre], S:CE)
    private static final String CARD_PACK_ALPHA = "101342";       // Pack Alpha (Combat, [ani])
    private static final String CARD_PANDORAS_WHISPER = "101349"; // Pandora's Whisper (Action, [myt]/[nec])
    private static final String CARD_PSYCHE = "101507";           // Psyche! (Combat, [CEL] queue combat)
    private static final String CARD_UNDERBRIDGE_STRAY = "102065";// Underbridge Stray (Ally, 1 life)
    private static final String CARD_VESSEL = "102113";           // Vessel (Master filler)
    private static final String CARD_WAKE = "102137";             // Wake with Evening's Freshness (Reaction)
    private static final String CARD_WAR_GHOUL = "102144";        // War Ghoul (Tzimisce Ghoul Ally, 3 pool)

    // All 54 Retainer Card IDs
    private static final String RET_CAMARILLA_VITAE_SLAVE = "100286";
    private static final String RET_CHARIGGER = "100331";
    private static final String RET_CHARNAS = "100335";
    private static final String RET_CHILDLING_MUSE = "100338";
    private static final String RET_CORPSE_BALLOON = "100427";
    private static final String RET_CORPSE_MINION = "100428";
    private static final String RET_CRYPTS_SONS = "100476";
    private static final String RET_DHABI_REVENANT = "100484";
    private static final String RET_DOG_PACK = "100568";
    private static final String RET_DREAD_MASTIFF = "102317";
    private static final String RET_DUMA_RAFIKI = "100593";
    private static final String RET_ELEPHANT_GUARDIAN = "100626";
    private static final String RET_FAITHFUL_SERVANT = "100692";
    private static final String RET_FERAL_HOUND = "102249";
    private static final String RET_FORTUNE_TELLER = "100776";
    private static final String RET_GHOUL_ESCORT = "100817";
    private static final String RET_GHOUL_MESSENGER = "100818";
    private static final String RET_GHOUL_RETAINER = "100819";
    private static final String RET_GIUSEPPE = "100833";
    private static final String RET_HATCH_THE_VIPER = "100891";
    private static final String RET_HOMUNCULUS = "100932";
    private static final String RET_ILOMBA = "100956";
    private static final String RET_INFERNAL_FAMILIAR = "100978";
    private static final String RET_JS_SIMMONS = "101015";
    private static final String RET_JACKAL = "101017";
    private static final String RET_JACKIE_THERMAN = "101018";
    private static final String RET_MALAJIT = "101148";
    private static final String RET_MARIJAVA_GHOUL = "101164";
    private static final String RET_MASQUER = "101182";
    private static final String RET_MR_WINTHROP = "101249";
    private static final String RET_MURDER_OF_CROWS = "101254";
    private static final String RET_NAR_SHEPTHA = "101264";
    private static final String RET_OMAEL_KUMAN = "101320";
    private static final String RET_OWL_COMPANION = "101340";
    private static final String RET_PRIESTESS_OF_SEKHMET = "101484";
    private static final String RET_RAPTOR = "101545";
    private static final String RET_RAVEN_SPY = "101550";
    private static final String RET_RAZOR_BAT = "101556";
    private static final String RET_REDCAP_WILDER = "101576";
    private static final String RET_RESPLENDENT_PROTECTOR = "101612";
    private static final String RET_REVENANT = "101628";
    private static final String RET_ROBERT_CARTER = "101644";
    private static final String RET_SHADE = "101734";
    private static final String RET_SHAMAN = "101750";
    private static final String RET_SPIRITUAL_PROTECTOR = "101853";
    private static final String RET_STONE_DOG = "101873";
    private static final String RET_SWARM = "101914";
    private static final String RET_SZLACHTA_ASSISTANT = "102360";
    private static final String RET_SZLACHTA_BODYGUARD = "102361";
    private static final String RET_TASHA_MORGAN = "101943";
    private static final String RET_TWISTED_BLOODHOUND = "102344";
    private static final String RET_VENGEFUL_SPIRIT = "102107";
    private static final String RET_WOLF_COMPANION = "102191";
    private static final String RET_ZOMBIE = "102210";

    private static final List<String> ALL_54_RETAINER_IDS = List.of(
            RET_CAMARILLA_VITAE_SLAVE, RET_CHARIGGER, RET_CHARNAS, RET_CHILDLING_MUSE,
            RET_CORPSE_BALLOON, RET_CORPSE_MINION, RET_CRYPTS_SONS, RET_DHABI_REVENANT,
            RET_DOG_PACK, RET_DREAD_MASTIFF, RET_DUMA_RAFIKI, RET_ELEPHANT_GUARDIAN,
            RET_FAITHFUL_SERVANT, RET_FERAL_HOUND, RET_FORTUNE_TELLER, RET_GHOUL_ESCORT,
            RET_GHOUL_MESSENGER, RET_GHOUL_RETAINER, RET_GIUSEPPE, RET_HATCH_THE_VIPER,
            RET_HOMUNCULUS, RET_ILOMBA, RET_INFERNAL_FAMILIAR, RET_JS_SIMMONS,
            RET_JACKAL, RET_JACKIE_THERMAN, RET_MALAJIT,
            RET_MARIJAVA_GHOUL, RET_MASQUER, RET_MR_WINTHROP, RET_MURDER_OF_CROWS,
            RET_NAR_SHEPTHA, RET_OMAEL_KUMAN, RET_OWL_COMPANION, RET_PRIESTESS_OF_SEKHMET,
            RET_RAPTOR, RET_RAVEN_SPY, RET_RAZOR_BAT, RET_REDCAP_WILDER,
            RET_RESPLENDENT_PROTECTOR, RET_REVENANT, RET_ROBERT_CARTER, RET_SHADE,
            RET_SHAMAN, RET_SPIRITUAL_PROTECTOR, RET_STONE_DOG, RET_SWARM,
            RET_SZLACHTA_ASSISTANT, RET_SZLACHTA_BODYGUARD, RET_TASHA_MORGAN, RET_TWISTED_BLOODHOUND,
            RET_VENGEFUL_SPIRIT, RET_WOLF_COMPANION, RET_ZOMBIE);

    private static boolean isActionUsable(CardTestHarness t, String actionId, View provider, View subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().findById(actionId).orElseThrow();
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    private static CardView attachRetainer(CardTestHarness t, PlayerView owner, View host, String cardId, int life) {
        return attachRetainer(t, owner, host, cardId, life, null);
    }

    private static CardView attachRetainer(
            CardTestHarness t, PlayerView owner, View host, String cardId, int life, String effectLevel) {
        CardView ret = t.attachInPlayCard(owner, host, cardId);
        ret.set(Attributes.LIFE, life);
        ret.set(Attributes.STARTING_LIFE, life);
        if (effectLevel != null) {
            ret.set(Attributes.EFFECT_LEVEL, effectLevel);
        }
        t.game().reconcile();
        return ret;
    }

    private static void fillHandToHandSize(CardTestHarness t, PlayerView player) {
        int handSize = player.effectiveHandSize();
        while (player.hand().size() < handSize) {
            t.spawnHandCard(player, CARD_VESSEL);
        }
    }

    private static List<String> currentOptionValues(GameActionView ga) {
        ArgumentPromptSpec spec = ga.argumentPromptSpec().orElseThrow();
        assertThat(spec).isInstanceOf(ArgumentPromptSpec.OptionChoiceSpec.class);
        return ((ArgumentPromptSpec.OptionChoiceSpec) spec).options().stream()
                .map(ArgumentPromptSpec.OptionItem::value)
                .toList();
    }

    private static void spawnLibraryFillers(CardTestHarness t, PlayerView player, int count) {
        for (int i = 0; i < count; i++) {
            t.spawnLibraryCard(player, CARD_VESSEL);
        }
    }

    // =========================================================================
    // 0. Catalog & Systemic Retainer Engine Fixes (All 14)
    // =========================================================================

    @Test
    void all54RetainersRegisteredImplementedMetadataMonsterAndStartingLifeVerified() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_54_RETAINER_IDS).hasSize(54);
        assertThat(Set.copyOf(ALL_54_RETAINER_IDS)).hasSize(54);

        CardView ashVamp = t.spawnVampire(t.alice(), VAMP_CAM_LARGE, 8);

        for (String id : ALL_54_RETAINER_IDS) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Retainer %s registered", id).isNotNull();
            assertThat(c.get(Card.TYPE)).as("Retainer %s type", id).isEqualTo("Retainer");
            assertThat(c.isImplemented()).as("Retainer %s (%s) implemented", id, c.name()).isTrue();
            assertThat(c.get(Card.LIFE)).as("Retainer %s has printed life", id).isNotNull();

            // Every card's employ actions (GameActionType.ACTION) must have ActionKind.EMPLOY and handProviderUsable()
            List<GameActionDefinition> employActions = c.gameActionIds().stream()
                    .map(aid -> t.game().gameActionDefinitions().findById(aid).orElseThrow())
                    .filter(def -> def.type() == GameActionType.ACTION)
                    .toList();
            assertThat(employActions).as("Retainer %s has employ action(s)", id).isNotEmpty();
            CardView ashCopy = t.spawnAshHeapCard(t.alice(), id);
            for (GameActionDefinition def : employActions) {
                ActionDefinition ad = t.game().actionDefinitions().findById(def.id()).orElseThrow();
                assertThat(ad.actionKind())
                        .as("Retainer %s action %s has ActionKind.EMPLOY", id, def.id())
                        .isEqualTo(ActionKind.EMPLOY);
                assertThat(def.isUsable(t.game(), ashCopy, ashVamp))
                        .as("Retainer %s employ action %s rejects non-hand provider", id, def.id())
                        .isFalse();
            }
        }

        // Subtypes across all 9 retainer subtype categories
        assertThat(t.cards().byId(RET_JS_SIMMONS).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(RET_MR_WINTHROP).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(RET_TASHA_MORGAN).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(RET_CRYPTS_SONS).hasSubtype("Mortal")).isTrue();
        assertThat(t.cards().byId(RET_DHABI_REVENANT).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(RET_REVENANT).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(RET_GHOUL_RETAINER).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(RET_SZLACHTA_ASSISTANT).hasSubtype("Ghoul")).isTrue();
        assertThat(t.cards().byId(RET_OWL_COMPANION).hasSubtype("Animal")).isTrue();
        assertThat(t.cards().byId(RET_SWARM).hasSubtype("Animal")).isTrue();
        assertThat(t.cards().byId(RET_ILOMBA).hasSubtype("Animal")).isTrue();
        assertThat(t.cards().byId(RET_CHARNAS).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(RET_INFERNAL_FAMILIAR).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(RET_SHADE).hasSubtype("Demon")).isTrue();
        assertThat(t.cards().byId(RET_CHARIGGER).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(RET_MASQUER).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(RET_NAR_SHEPTHA).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(RET_SPIRITUAL_PROTECTOR).hasSubtype("Wraith")).isTrue();
        assertThat(t.cards().byId(RET_ZOMBIE).hasSubtype("Zombie")).isTrue();
        assertThat(t.cards().byId(RET_CHILDLING_MUSE).hasSubtype("Changeling")).isTrue();
        assertThat(t.cards().byId(RET_REDCAP_WILDER).hasSubtype("Changeling")).isTrue();
        assertThat(t.cards().byId(RET_SHAMAN).hasSubtype("Mage")).isTrue();
        assertThat(t.cards().byId(RET_RAZOR_BAT).hasSubtype("Gargoyle creature")).isTrue();
        assertThat(t.cards().byId(RET_STONE_DOG).hasSubtype("Gargoyle creature")).isTrue();
        // Camarilla Vitae Slave has no subtype per [ANK 20230308]
        assertThat(t.cards().byId(RET_CAMARILLA_VITAE_SLAVE).hasSubtype("Mortal")).isFalse();
        assertThat(t.cards().byId(RET_CAMARILLA_VITAE_SLAVE).hasSubtype("Ghoul")).isFalse();

        // Superior life metadata
        assertThat(t.cards().byId(RET_HOMUNCULUS).get(Attributes.SUPERIOR_LIFE)).isEqualTo("2");
        assertThat(t.cards().byId(RET_MASQUER).get(Attributes.SUPERIOR_LIFE)).isEqualTo("2");
        assertThat(t.cards().byId(RET_MURDER_OF_CROWS).get(Attributes.SUPERIOR_LIFE)).isEqualTo("2");
        assertThat(t.cards().byId(RET_OWL_COMPANION).get(Attributes.SUPERIOR_LIFE)).isEqualTo("2");
        assertThat(t.cards().byId(RET_RAVEN_SPY).get(Attributes.SUPERIOR_LIFE)).isEqualTo("2");
        assertThat(t.cards().byId(RET_SHADE).get(Attributes.SUPERIOR_LIFE)).isEqualTo("3");
        assertThat(t.cards().byId(RET_WOLF_COMPANION).get(Attributes.SUPERIOR_LIFE)).isEqualTo("3");

        // Sect, maxOnePerMinion, retainerTorporActive, Owl Companion FREE, Revenant, Tasha, Ghoul Retainer strength
        assertThat(t.cards().byId(RET_CRYPTS_SONS).get(Card.SECT)).isEqualTo(Sect.ANARCH.name());
        assertThat(t.cards().byId(RET_ELEPHANT_GUARDIAN).get(Card.SECT)).isEqualTo(Sect.LAIBON.name());
        assertThat(t.cards().byId(RET_GHOUL_MESSENGER).get(Card.SECT)).isEqualTo(Sect.LAIBON.name());
        assertThat(t.cards().byId(RET_ILOMBA).get(Card.SECT)).isEqualTo(Sect.LAIBON.name());
        assertThat(t.cards().byId(RET_SHAMAN).get(Card.SECT)).isEqualTo(Sect.LAIBON.name());
        assertThat(t.cards().byId(RET_SWARM).get(Card.SECT)).isEqualTo(Sect.LAIBON.name());

        for (String id : List.of(RET_ELEPHANT_GUARDIAN, RET_ILOMBA, RET_PRIESTESS_OF_SEKHMET, RET_SWARM)) {
            assertThat(t.cards().byId(id).get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        }
        for (String id : List.of(RET_CHARNAS, RET_FAITHFUL_SERVANT, RET_SWARM)) {
            assertThat(t.cards().byId(id).get(Card.RETAINER_TORPOR_ACTIVE)).isEqualTo("true");
        }

        // Owl Companion is FREE (0 pool, 0 blood)
        Card owl = t.cards().byId(RET_OWL_COMPANION);
        assertThat(owl.get(Card.POOL_COST)).isNull();
        assertThat(owl.get(Card.BLOOD_COST)).isNull();
        // Revenant costs 1 blood; Ghoul Retainer has strength 1
        assertThat(t.cards().byId(RET_REVENANT).get(Card.BLOOD_COST)).isEqualTo("1");
        assertThat(t.cards().byId(RET_GHOUL_RETAINER).get(Card.STRENGTH)).isEqualTo("1");

        // Systemic fix #14: CardRequirements.isMonster() on retainers ([ANK 20200203-2])
        CardView ghoul = attachRetainer(t, t.alice(), ashVamp, RET_GHOUL_RETAINER, 2);
        CardView demon = attachRetainer(t, t.alice(), ashVamp, RET_SHADE, 2);
        CardView wraith = attachRetainer(t, t.alice(), ashVamp, RET_MASQUER, 1);
        CardView zombie = attachRetainer(t, t.alice(), ashVamp, RET_ZOMBIE, 2);
        CardView garg = attachRetainer(t, t.alice(), ashVamp, RET_RAZOR_BAT, 2);
        CardView animal = attachRetainer(t, t.alice(), ashVamp, RET_RAVEN_SPY, 1);
        CardView mortal = attachRetainer(t, t.alice(), ashVamp, RET_JS_SIMMONS, 1);
        assertThat(CardRequirements.isMonster().test(t.game(), ghoul)).isTrue();
        assertThat(CardRequirements.isMonster().test(t.game(), demon)).isTrue();
        assertThat(CardRequirements.isMonster().test(t.game(), wraith)).isTrue();
        assertThat(CardRequirements.isMonster().test(t.game(), zombie)).isTrue();
        assertThat(CardRequirements.isMonster().test(t.game(), garg)).isTrue();
        assertThat(CardRequirements.isMonster().test(t.game(), animal)).isFalse();
        assertThat(CardRequirements.isMonster().test(t.game(), mortal)).isFalse();

        // Systemic fix #7: resolveEquipOrEmployAction persists STARTING_LIFE & dispatches CARD_ENTER_PLAY
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView v = t2.spawnVampire(t2.alice(), VAMP_GANGREL_ANI_PRO, 6);
        AtomicInteger enterPlayCount = new AtomicInteger();
        CardView watcher = t2.spawnInPlayCard(t2.alice(), CARD_VESSEL);
        CardView wolfHand = t2.spawnHandCard(t2.alice(), RET_WOLF_COMPANION);
        t2.enterMinionPhase(t2.alice());
        // Play superior [ANI] mode (index 1) -> 3 life and STARTING_LIFE = 3
        t2.playCardAction(t2.alice(), wolfHand, 1, v);
        // Register trigger right before resolution (so spawn/phase reconcile does not clear transient trigger)
        t2.game().view().registerTrigger(Trigger.create(
                watcher.id(), watcher.id(), t2.alice().id(),
                TriggerDefinitionBuilder.create()
                        .id("test:retainer_enter_play")
                        .type(TriggerType.CARD_ENTER_PLAY)
                        .matchSubject(false)
                        .effect((g, trig, ctx) -> enterPlayCount.incrementAndGet())
                        .build()));
        t2.resolveCurrentActionUnblocked();
        assertThat(wolfHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(wolfHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(wolfHand.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(3);
        assertThat(enterPlayCount.get()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void torporDeactivationSuppressionAndMaxOnePerMinion() {
        // 1. Regular retainers deactivate in TORPOR and under CANNOT_HAVE_EQUIPMENT_OR_RETAINERS
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lasombra = t.spawnVampire(t.alice(), VAMP_LASOMBRA_2INF, 5);
        CardView simmons = attachRetainer(t, t.alice(), lasombra, RET_JS_SIMMONS, 1);
        CardView winthrop = attachRetainer(t, t.alice(), lasombra, RET_MR_WINTHROP, 1);
        CardView slave = attachRetainer(t, t.alice(), lasombra, RET_CAMARILLA_VITAE_SLAVE, 1);
        CardView masquer = attachRetainer(t, t.alice(), lasombra, RET_MASQUER, 1);

        assertThat(lasombra.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);
        assertThat(lasombra.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2); // Winthrop + Masquer
        t.enterMasterPhase(t.alice(), 1);
        assertThat(isActionUsable(t, RET_CAMARILLA_VITAE_SLAVE + ":boost_discipline", slave, t.alice())).isTrue();

        lasombra.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(lasombra.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);
        assertThat(lasombra.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
        assertThat(isActionUsable(t, RET_CAMARILLA_VITAE_SLAVE + ":boost_discipline", slave, t.alice())).isFalse();

        lasombra.moveTo(Region.READY);
        lasombra.set(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, true);
        t.game().reconcile();
        assertThat(lasombra.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);
        assertThat(lasombra.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
        assertThat(isActionUsable(t, RET_CAMARILLA_VITAE_SLAVE + ":boost_discipline", slave, t.alice())).isFalse();
        assertThat(simmons.isInPlay()).isTrue();
        assertThat(winthrop.isInPlay()).isTrue();
        assertThat(masquer.isInPlay()).isTrue();

        // 2. Fortune Teller, Homunculus, and Szlachta Bodyguard deactivate in TORPOR
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ravnos = t2.spawnVampire(t2.alice(), VAMP_RAVNOS_ANI, 5);
        CardView gangrel = t2.spawnVampire(t2.alice(), VAMP_GANGREL_ANI_PRO, 5);
        CardView tzimisce = t2.spawnVampire(t2.alice(), VAMP_TZIMISCE_VIC, 5);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_CAM_SMALL, 4);
        t2.spawnHandCard(t2.bob(), CARD_VESSEL);
        CardView fortune = attachRetainer(t2, t2.alice(), ravnos, RET_FORTUNE_TELLER, 1);
        CardView homunculus = attachRetainer(t2, t2.alice(), gangrel, RET_HOMUNCULUS, 1);
        CardView bodyguard = attachRetainer(t2, t2.alice(), tzimisce, RET_SZLACHTA_BODYGUARD, 2);

        t2.enterMinionPhase(t2.alice());
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", fortune, t2.alice())).isTrue();

        ravnos.moveTo(Region.TORPOR);
        gangrel.moveTo(Region.TORPOR);
        gangrel.set(Attributes.LOCKED, true);
        tzimisce.moveTo(Region.TORPOR);
        t2.game().reconcile();
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", fortune, t2.alice())).isFalse();
        t2.enterUnlockPhase(t2.bob());
        assertThat(isActionUsable(t2, RET_HOMUNCULUS + ":unlock", homunculus, gangrel)).isFalse();
        t2.enterMinionPhase(t2.bob());
        CardView rush = t2.spawnHandCard(t2.bob(), CARD_BUMS_RUSH);
        CardView otherAlice = t2.spawnVampire(t2.alice(), VAMP_TOREADOR, 2);
        t2.playFirstUsableAction(t2.bob(), bobVamp, rush, Arg.of(Attributes.TARGET_MINION, otherAlice));
        assertThat(isActionUsable(t2, RET_SZLACHTA_BODYGUARD + ":fail_action", bodyguard, t2.alice())).isFalse();
        t2.resolveCurrentActionUnblocked();
        t2.resolveHandStrikeCombat();

        // 3. Torpor-active retainers (Charnas, Faithful Servant, Swarm) remain active in TORPOR
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView torporVamp = t3.spawnTorporVampire(t3.alice(), VAMP_TREMERE_THA, 3);
        CardView charnas = attachRetainer(t3, t3.alice(), torporVamp, RET_CHARNAS, 1);
        CardView servant = attachRetainer(t3, t3.alice(), torporVamp, RET_FAITHFUL_SERVANT, 1);
        CardView swarm = attachRetainer(t3, t3.alice(), torporVamp, RET_SWARM, 1);
        t3.advanceToNextUnlock(t3.alice());
        assertThat(isActionUsable(t3, RET_CHARNAS + ":unlock_damage", charnas, torporVamp)).isTrue();
        assertThat(isActionUsable(t3, RET_SWARM + ":unlock", swarm, t3.alice())).isTrue();
        t3.playAction(t3.alice(), RET_CHARNAS + ":unlock_damage", torporVamp, charnas);
        t3.playAction(t3.alice(), RET_SWARM + ":unlock", t3.alice(), swarm);
        int bloodBeforeMinion = torporVamp.optionalInteger(Attributes.BLOOD, 0);
        t3.enterMinionPhase(t3.alice());
        t3.game().handleAllEvents();
        assertThat(torporVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeMinion + 1);
        assertThat(servant.isInPlay()).isTrue();

        // 4. MAX_ONE_PER_MINION: LibraryCardSupport.canReceiveEquipmentOrRetainer rejects 2nd copy
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView host = t4.spawnVampire(t4.alice(), VAMP_LAIBON, 4);
        for (String maxOneId : List.of(RET_ELEPHANT_GUARDIAN, RET_ILOMBA, RET_PRIESTESS_OF_SEKHMET, RET_SWARM)) {
            CardView first = attachRetainer(t4, t4.alice(), host, maxOneId, 1);
            CardView second = t4.spawnHandCard(t4.alice(), maxOneId);
            assertThat(LibraryCardSupport.canReceiveEquipmentOrRetainer(t4.game(), second, host))
                    .as("2nd %s must be rejected by canReceiveEquipmentOrRetainer", maxOneId)
                    .isFalse();
            host.detachView(first);
            first.moveTo(Region.ASH_HEAP);
            t4.game().reconcile();
            assertThat(LibraryCardSupport.canReceiveEquipmentOrRetainer(t4.game(), second, host))
                    .as("1st %s allowed after previous removed", maxOneId)
                    .isTrue();
        }
    }

    // =========================================================================
    // 1. Slice 1 (A–L Retainers)
    // =========================================================================

    @Test
    void camarillaVitaeSlaveAndChariggerTheAxe() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        // Black Wallace (Lasombra): inferior obt, tha; superior DOM, POT
        CardView lasombra = t.spawnVampire(t.alice(), VAMP_LASOMBRA_2INF, 6);
        int baseCap = lasombra.integerValue(Attributes.CAPACITY, 0).value();
        CardView slave1 = attachRetainer(t, t.alice(), lasombra, RET_CAMARILLA_VITAE_SLAVE, 1);
        CardView slave2 = attachRetainer(t, t.alice(), lasombra, RET_CAMARILLA_VITAE_SLAVE, 1);
        assertThat(lasombra.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(baseCap + 2);

        // Multi-copy boosts 2 different inferior disciplines on same Lasombra
        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), RET_CAMARILLA_VITAE_SLAVE + ":boost_discipline", t.alice(), slave1,
                Arg.of(Attributes.OPTION, Disciplines.OBTENEBRATION));
        assertThat(CardRequirements.effectiveDisciplineLevel(lasombra, Disciplines.OBTENEBRATION))
                .isEqualTo(DisciplineLevel.SUPERIOR);
        // Copy 1 cannot be reused same turn, copy 2 boosts second inferior discipline (tha)
        assertThat(isActionUsable(t, RET_CAMARILLA_VITAE_SLAVE + ":boost_discipline", slave1, t.alice())).isFalse();
        t.playAction(t.alice(), RET_CAMARILLA_VITAE_SLAVE + ":boost_discipline", t.alice(), slave2,
                Arg.of(Attributes.OPTION, Disciplines.THAUMATURGY));
        assertThat(CardRequirements.effectiveDisciplineLevel(lasombra, Disciplines.OBTENEBRATION))
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(CardRequirements.effectiveDisciplineLevel(lasombra, Disciplines.THAUMATURGY))
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // --- Charigger, The Axe (100331) ---
        CardView gio = t.spawnVampire(t.alice(), VAMP_GIOVANNI_NEC, 5);
        CardView nonGio = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView charigger = attachRetainer(t, t.alice(), gio, RET_CHARIGGER, 1);

        // 1) Exiles prey's ally burned via 0-life region change (handleChangeMinionRegion)
        CardView preyAlly1 = t.spawnAlly(t.bob(), CARD_UNDERBRIDGE_STRAY, 1);
        t.pushAndHandle(Events.changeMinionRegion(preyAlly1.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
        assertThat(preyAlly1.region()).isEqualTo(Region.REMOVED);
        assertThat(charigger.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // 2) Exiles prey's ally burned via burnPermanentToAshHeap
        CardView preyAlly2 = t.spawnAlly(t.bob(), CARD_UNDERBRIDGE_STRAY, 1);
        StandardGameActions.burnPermanentToAshHeap(t.game(), preyAlly2);
        t.game().handleAllEvents();
        assertThat(preyAlly2.region()).isEqualTo(Region.REMOVED);
        assertThat(charigger.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Giovanni host gets +2 bleed (2 soul counters) and +1 hunt stealth (HUNT base 1 + 1 = 2)
        assertThat(gio.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(2);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, gio, null);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Non-Giovanni host gets 0 bleed and 0 bonus hunt stealth from Charigger (HUNT base 1)
        gio.detachView(charigger);
        nonGio.attachView(charigger);
        t.game().reconcile();
        assertThat(nonGio.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);
        t.playAction(t.alice(), StandardGameActions.HUNT, nonGio, null);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void charnasTheImpMandatoryUnlockImmunityAndOptionalReattach() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView emp1 = t.spawnVampire(t.alice(), VAMP_TREMERE_THA, 5);
        CardView emp2 = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView charnas = attachRetainer(t, t.alice(), emp1, RET_CHARNAS, 1);

        // Mandatory unlock-phase damage blocks END_PHASE until resolved
        t.advanceToNextUnlock(t.alice());
        assertThat(isActionUsable(t, StandardGameActions.END_PHASE, null, t.alice())).isFalse();
        assertThat(isActionUsable(t, RET_CHARNAS + ":unlock_damage", charnas, emp1)).isTrue();
        t.playAction(t.alice(), RET_CHARNAS + ":unlock_damage", emp1, charnas);
        assertThat(emp1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(isActionUsable(t, StandardGameActions.END_PHASE, null, t.alice())).isTrue();

        // Immune to non-combat damage from employer ([LSJ 20010627])
        MinionActionResolvers.inflictNonCombatDamage(t.game(), emp1, charnas, 1, false);
        t.game().handleAllEvents();
        assertThat(charnas.isInPlay()).isTrue();
        assertThat(charnas.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Optional reattach prompt on employer burn: ACCEPT new employer
        StandardGameActions.burnPermanentToAshHeap(t.game(), emp1);
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(RET_CHARNAS + ":reattach");
        t.provideArg(t.alice(), Attributes.TARGET_MINION, emp2);
        assertThat(charnas.isInPlay()).isTrue();
        assertThat(charnas.attachedToId()).contains(emp2.id());

        // Optional reattach prompt on employer burn: DECLINE -> burns Charnas
        CardView emp3 = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 4);
        assertThat(emp3.region()).isEqualTo(Region.READY);
        StandardGameActions.burnPermanentToAshHeap(t.game(), emp2);
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(RET_CHARNAS + ":reattach");
        t.provideArg(t.alice(), Attributes.TARGET_MINION, "");
        assertThat(charnas.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void cryptsSonsAndGhoulEscortActionBlockedOnNormalPass() {
        // --- Crypt's Sons (100476) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 4);
        CardView bobBlocker1 = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 4);
        CardView bobBlocker2 = t.spawnVampire(t.bob(), VAMP_TOREADOR, 3);
        CardView crypts = attachRetainer(t, t.alice(), anarch, RET_CRYPTS_SONS, 3);
        CardView famBond = t.spawnHandCard(t.bob(), CARD_FAMILIAL_BOND);
        AtomicInteger blockFailedEvents = new AtomicInteger();
        CardView watcher = t.spawnInPlayCard(t.bob(), CARD_VESSEL);
        t.game().view().registerTrigger(Trigger.create(
                watcher.id(), watcher.id(), t.bob().id(),
                TriggerDefinitionBuilder.create()
                        .id("test:watch_block_failed")
                        .type(TriggerType.BLOCK_FAILED)
                        .matchSubject(false)
                        .effect((g, trig, ctx) -> blockFailedEvents.incrementAndGet())
                        .build()));

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), anarch);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker1);
        t.passActionImpulse(t.bob());
        // Acting player declares blocked -> Bob gets impulse in ACTION_BLOCKED; Alice cannot use without impulse!
        t.declareBlocked(t.alice());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(t.currentAction().impulsePlayerId()).contains(t.bob().id());
        assertThat(isActionUsable(t, RET_CRYPTS_SONS + ":cancel_block", crypts, anarch)).isFalse();
        // Bob passes impulse -> handleResolveAction opens acting-player ACTION_BLOCKED for attached retainer USE!
        t.passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(t.currentAction().impulsePlayerId()).contains(t.alice().id());
        assertThat(isActionUsable(t, RET_CRYPTS_SONS + ":cancel_block", crypts, anarch)).isTrue();

        t.playAction(t.alice(), RET_CRYPTS_SONS + ":cancel_block", anarch, crypts);
        // Burns 1 life, locks blocker1, returns to SELECT_BLOCKERS without firing BLOCK_FAILED ([ANK 20190116])
        assertThat(crypts.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(bobBlocker1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(blockFailedEvents.get()).isEqualTo(0);
        assertThat(t.usableActions(famBond, bobBlocker1)).isEmpty();

        // A 2nd minion can now block cleanly and enter combat!
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bobBlocker2);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        t.passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.resolveHandStrikeCombat();

        // --- Ghoul Escort (100817) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t2.spawnVampire(t2.alice(), VAMP_TOREADOR, 4);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_CAM_SMALL, 4);
        CardView escort = attachRetainer(t2, t2.alice(), aliceVamp, RET_GHOUL_ESCORT, 4);

        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), aliceVamp);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), bobVamp);
        t2.passActionImpulse(t2.bob());
        t2.declareBlocked(t2.alice());
        t2.passActionImpulse(t2.bob());
        assertThat(t2.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(t2.currentAction().impulsePlayerId()).contains(t2.alice().id());
        assertThat(isActionUsable(t2, RET_GHOUL_ESCORT + ":escape", escort, aliceVamp)).isTrue();
        t2.playAction(t2.alice(), RET_GHOUL_ESCORT + ":escape", aliceVamp, escort);

        // Escort burned, actor unlocked, blocker LOCKED ("(This does not unlock the blocker.)"), combat skipped
        assertThat(escort.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t2.game().view().currentCombat()).isEmpty();
        assertThat(t2.game().view().currentAction()).isEmpty();
    }

    @Test
    void dreadMastiffDumaRafikiAndElephantGuardian() {
        // --- Dread Mastiff (102317) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caine = t.spawnVampire(t.alice(), VAMP_CAINE_ANI, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_LARGE, 8);
        attachRetainer(t, t.alice(), caine, RET_DREAD_MASTIFF, 2, Attributes.EFFECT_LEVEL_SUPERIOR);

        t.startStandaloneCombat(caine, bobVamp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        // Bob took 1 hand + 1 Dread Mastiff close damage = 2 blood
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        // Continuous PressGrant works once per combat to continue to round 2
        t.pressFromCard(t.alice(), caine, RET_DREAD_MASTIFF, "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(t.currentCombat().round()).isEqualTo(2);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        // Already used once per combat -> second press rejected
        CombatEffectView pressEff = t.findCombatEffectByCard(caine, RET_DREAD_MASTIFF);
        assertThatThrownBy(() -> t.press(t.alice(), pressEff.id(), "press", PressDirection.CONTINUE))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.finishCombat();

        // --- Duma Rafiki (100593) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aku = t2.spawnVampire(t2.alice(), VAMP_AKUNANSE, 5);
        CardView bobOpp = t2.spawnVampire(t2.bob(), VAMP_CAM_LARGE, 8);
        CardView duma = attachRetainer(t2, t2.alice(), aku, RET_DUMA_RAFIKI, 2);
        CardView w1 = t2.attachInPlayCard(t2.bob(), bobOpp, CARD_MAGNUM);
        CardView w2 = t2.attachInPlayCard(t2.bob(), bobOpp, CARD_BASTARD_SWORD);

        // Mode A: choose "DAMAGE" even though opponent has weapons
        t2.startCombatAtStep(aku, bobOpp, CombatStep.CHOOSE_STRIKES, t2.alice());
        assertThat(isActionUsable(t2, RET_DUMA_RAFIKI + ":choose_mode", duma, t2.alice())).isTrue();
        t2.playAction(t2.alice(), RET_DUMA_RAFIKI + ":choose_mode", t2.alice(), duma,
                Arg.of(Attributes.OPTION, "DAMAGE"));
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);
        assertThat(w1.isInPlay()).isTrue();
        assertThat(w2.isInPlay()).isTrue();
        assertThat(bobOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // 1 hand + 1 Duma
        t2.finishCombat();

        // Mode B: choose specific opposing weapon w2
        t2.startCombatAtStep(aku, bobOpp, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), RET_DUMA_RAFIKI + ":choose_mode", t2.alice(), duma,
                Arg.of(Attributes.OPTION, w2.id().toString()));
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);
        assertThat(w2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(w1.isInPlay()).isTrue();
        t2.finishCombat();

        // Mode C: verify pre-strike snapshot resolves Duma Rafiki burning w3
        CardView w3 = t2.attachInPlayCard(t2.bob(), bobOpp, CARD_BASTARD_SWORD);
        t2.startCombatAtStep(aku, bobOpp, CombatStep.BEFORE_STRIKES, t2.alice());
        t2.passCombatStep(); // -> CHOOSE_STRIKES
        t2.playAction(t2.alice(), RET_DUMA_RAFIKI + ":choose_mode", t2.alice(), duma,
                Arg.of(Attributes.OPTION, w3.id().toString()));
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.finishCombat();
        assertThat(w3.region()).isEqualTo(Region.ASH_HEAP);

        // --- Elephant Guardian (100626) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView laibon = t3.spawnVampire(t3.alice(), VAMP_LAIBON, 5);
        CardView bobActor = t3.spawnVampire(t3.bob(), VAMP_CAM_LARGE, 8);
        attachRetainer(t3, t3.alice(), laibon, RET_ELEPHANT_GUARDIAN, 3);

        // When Elephant Guardian's employer is ACTING -> opposing minion is DEFENDING -> 0 retainer damage (1 hand only)!
        t3.startCombatAtStep(laibon, bobActor, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobActor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        t3.finishCombat();

        // When Elephant Guardian's employer is DEFENDING -> opposing minion is ACTING -> 2 close damage (+1 hand = 3)!
        t3.startCombatAtStep(bobActor, laibon, CombatStep.CHOOSE_STRIKES, t3.bob());
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobActor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        t3.finishCombat();
    }

    @Test
    void feralHoundFortuneTellerAndGhoulMessenger() {
        // --- Feral Hound (102249) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ravnos1 = t.spawnVampire(t.alice(), VAMP_RAVNOS_ANI, 5);
        CardView ravnos2 = t.spawnVampire(t.alice(), VAMP_RAVNOS_ANI, 5);
        CardView bobStealth = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 5);
        CardView houndInf = t.spawnHandCard(t.alice(), RET_FERAL_HOUND);
        CardView houndSup = t.spawnHandCard(t.alice(), RET_FERAL_HOUND);

        t.enterMinionPhase(t.alice());
        // [ani] unlocks in discard phase
        t.playCardAction(t.alice(), houndInf, 0, ravnos1);
        t.resolveCurrentActionUnblocked();
        assertThat(ravnos1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ravnos1.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)).isTrue();

        // [ANI] unlocks immediately
        t.playCardAction(t.alice(), houndSup, 1, ravnos2);
        t.resolveCurrentActionUnblocked();
        assertThat(ravnos2.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 102249:intercept enforces hasImpulse(), stealth > intercept, resets CONSECUTIVE_PASSES = 0
        CardView lost = t.spawnHandCard(t.bob(), CARD_LOST_IN_CROWDS);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobStealth);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), ravnos2);
        // Currently stealth 0 == intercept 0 -> NOT usable (stealth not > intercept)
        assertThat(isActionUsable(t, RET_FERAL_HOUND + ":intercept", houndSup, t.alice())).isFalse();
        t.passActionImpulse(t.alice());
        // Bob plays Lost in Crowds (+1 stealth) -> stealth 1 > intercept 0
        t.playFirstUsableAction(t.bob(), bobStealth, lost);
        // Bob still has impulse -> Alice CANNOT use Feral Hound without impulse
        if (t.bob().id().equals(t.currentAction().impulsePlayerId().orElse(null))) {
            assertThat(isActionUsable(t, RET_FERAL_HOUND + ":intercept", houndSup, t.alice())).isFalse();
            t.passActionImpulse(t.bob());
        }
        assertThat(t.currentAction().impulsePlayerId()).contains(t.alice().id());
        assertThat(isActionUsable(t, RET_FERAL_HOUND + ":intercept", houndSup, t.alice())).isTrue();
        t.playAction(t.alice(), RET_FERAL_HOUND + ":intercept", t.alice(), houndSup);
        assertThat(houndSup.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        assertThat(t.currentAction().optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isEqualTo(0);
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // --- Fortune Teller (100776) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView rav = t2.spawnVampire(t2.alice(), VAMP_RAVNOS_ANI, 5);
        CardView ft1 = attachRetainer(t2, t2.alice(), rav, RET_FORTUNE_TELLER, 1);
        CardView ft2 = attachRetainer(t2, t2.alice(), rav, RET_FORTUNE_TELLER, 1);
        t2.enterMinionPhase(t2.alice());
        // Empty prey hand -> safe, unusable
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", ft1, t2.alice())).isFalse();
        CardView preyCard = t2.spawnHandCard(t2.bob(), CARD_VESSEL);
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", ft1, t2.alice())).isTrue();
        t2.playAction(t2.alice(), RET_FORTUNE_TELLER + ":peek", t2.alice(), ft1);
        assertThat(t2.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(preyCard.id());
        // Once per turn per copy: ft1 spent, ft2 still usable
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", ft1, t2.alice())).isFalse();
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", ft2, t2.alice())).isTrue();
        // Ousted prey -> safe, unusable
        t2.bob().set(Attributes.OUSTED, true);
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", ft2, t2.alice())).isFalse();
        t2.bob().set(Attributes.OUSTED, false);
        // Host in torpor -> unusable
        rav.moveTo(Region.TORPOR);
        t2.game().reconcile();
        assertThat(isActionUsable(t2, RET_FORTUNE_TELLER + ":peek", ft2, t2.alice())).isFalse();

        // --- Ghoul Messenger (100818) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView sender = t3.spawnVampire(t3.alice(), VAMP_LAIBON, 3);
        CardView recipient = t3.spawnVampire(t3.alice(), VAMP_TOREADOR, 1);
        CardView bobWoken = t3.spawnVampire(t3.bob(), VAMP_CAM_SMALL, 4);
        CardView messenger1 = attachRetainer(t3, t3.alice(), sender, RET_GHOUL_MESSENGER, 1);

        // Unblocked: moves to recipient, +1 blood, actor gets EOT unlock flag
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), RET_GHOUL_MESSENGER + ":deliver", sender, messenger1,
                Arg.of(Attributes.TARGET_MINION, recipient));
        t3.resolveCurrentActionUnblocked();
        assertThat(messenger1.attachedToId()).contains(recipient.id());
        assertThat(recipient.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(sender.optionalBoolean(Attributes.GHOUL_MESSENGER_UNLOCK_EOT, false)).isTrue();

        // Blocked by an already-locked woken blocker: onBlocked fires BEFORE ACTION_BLOCKED ([ANK 20220116])
        // and does NOT unlock the already-locked woken blocker!
        CardView messenger2 = attachRetainer(t3, t3.alice(), recipient, RET_GHOUL_MESSENGER, 1);
        CardView wake = t3.spawnHandCard(t3.bob(), CARD_WAKE);
        bobWoken.set(Attributes.LOCKED, true);
        t3.game().reconcile();
        // Deliver to bob's vampire so it's directed and bob can block
        CardView bobTarget = t3.spawnVampire(t3.bob(), VAMP_TOREADOR, 2);
        t3.playAction(t3.alice(), RET_GHOUL_MESSENGER + ":deliver", recipient, messenger2,
                Arg.of(Attributes.TARGET_MINION, bobTarget));
        t3.passActionImpulse(t3.alice());
        t3.playFirstUsableAction(t3.bob(), bobWoken, wake);
        t3.declareBlock(t3.bob(), bobWoken);
        // Give Bob +1 intercept so block succeeds against +1 stealth
        t3.currentAction().set(Attributes.INTERCEPT, 1);
        t3.passActionImpulse(t3.bob());
        t3.declareBlocked(t3.alice());
        t3.passActionImpulse(t3.bob());
        // Messenger2 burned pre-window and bobWoken stays LOCKED!
        assertThat(messenger2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobWoken.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t3.passAllActionImpulse();
        assertThat(t3.game().view().currentCombat()).isEmpty();
        assertThat(bobWoken.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void ghoulRetainerGiuseppeMarijavaAndHatchTheViper() {
        // --- Ghoul Retainer (100819) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM, 6); // has CEL for Blur
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_LARGE, 8);
        CardView gr1 = attachRetainer(t, t.alice(), aliceVamp, RET_GHOUL_RETAINER, 2);
        CardView gr2 = attachRetainer(t, t.alice(), aliceVamp, RET_GHOUL_RETAINER, 2);
        CardView magnum = t.attachInPlayCard(t.alice(), aliceVamp, CARD_MAGNUM);
        CardView blur = t.spawnHandCard(t.alice(), CARD_BLUR);

        // Choose Magnum for gr1, and also Magnum for gr2; verify Magnum is marked used for round
        // so neither gr2 nor employer's additional strike (Blur [CEL]) can reuse Magnum!
        t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(isActionUsable(t, RET_GHOUL_RETAINER + ":choose_strike", gr1, t.alice())).isTrue();
        t.playAction(t.alice(), RET_GHOUL_RETAINER + ":choose_strike", t.alice(), gr1,
                Arg.of(Attributes.OPTION, magnum.id().toString()));
        // gr2 also chooses Magnum, but gr1 consumes it first -> gr2 falls back to 1 close damage
        t.playAction(t.alice(), RET_GHOUL_RETAINER + ":choose_strike", t.alice(), gr2,
                Arg.of(Attributes.OPTION, magnum.id().toString()));
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Advance through damage resolution to GAIN_ADDITIONAL_STRIKE:
        // Bob took 1 (hand) + 2 (gr1 Magnum) + 1 (gr2 fallback) = 4 blood (8 -> 4)
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.currentCombat().hasUsedWeaponThisRound(magnum.id())).isTrue();
        t.playCardAction(t.alice(), blur, 1, aliceVamp); // [CEL] 2 additional strikes
        t.passCombatStep(); // -> CHOOSE_STRIKES (additional strike pass!)
        assertThat(t.currentCombat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        // Employer's additional strike CANNOT reuse Magnum this round!
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.alice(), magnum))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Explicit "DAMAGE" choice deals 1 close damage each and leaves weapon unused
        bobVamp.set(Attributes.BLOOD, 8);
        t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), RET_GHOUL_RETAINER + ":choose_strike", t.alice(), gr1,
                Arg.of(Attributes.OPTION, "DAMAGE"));
        t.playAction(t.alice(), RET_GHOUL_RETAINER + ":choose_strike", t.alice(), gr2,
                Arg.of(Attributes.OPTION, "DAMAGE"));
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(t.currentCombat().hasUsedWeaponThisRound(magnum.id())).isFalse();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 1 hand + 1 gr1 + 1 gr2
        t.finishCombat();

        // --- Giuseppe, Gravedigger (100833) & Marijava Ghoul (101164): OR-discipline stealth ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mytNec = t2.spawnVampire(t2.alice(), VAMP_MYT_NEC, 6);
        CardView temPre = t2.spawnVampire(t2.alice(), VAMP_TEM_PRE, 6);
        attachRetainer(t2, t2.alice(), mytNec, RET_GIUSEPPE, 1);
        attachRetainer(t2, t2.alice(), temPre, RET_MARIJAVA_GHOUL, 2);

        // Pandora's Whisper ([nec] index 0 vs [myt] index 1): Giuseppe grants +1 stealth ONLY on [nec]!
        t2.enterMinionPhase(t2.alice());
        CardView pandora1 = t2.spawnHandCard(t2.alice(), CARD_PANDORAS_WHISPER);
        t2.playCardAction(t2.alice(), pandora1, 1, mytNec); // [myt] mode
        assertThat(t2.currentAction().stealth()).isEqualTo(0); // NO false positive!
        t2.resolveCurrentActionUnblocked();

        mytNec.set(Attributes.LOCKED, false);
        CardView pandora2 = t2.spawnHandCard(t2.alice(), CARD_PANDORAS_WHISPER);
        t2.playCardAction(t2.alice(), pandora2, 0, mytNec); // [nec] mode
        assertThat(t2.currentAction().stealth()).isEqualTo(1); // +1 stealth from Giuseppe!
        t2.resolveCurrentActionUnblocked();

        // Cheat the Fates ([pre] index 0 vs [tem] index 1): Marijava Ghoul grants +1 stealth ONLY on [pre]!
        CardView cheat1 = t2.spawnHandCard(t2.alice(), CARD_CHEAT_THE_FATES);
        t2.playCardAction(t2.alice(), cheat1, 1, temPre); // [tem] mode
        assertThat(t2.currentAction().stealth()).isEqualTo(0); // NO false positive!
        t2.resolveCurrentActionUnblocked();

        temPre.set(Attributes.LOCKED, false);
        CardView cheat2 = t2.spawnHandCard(t2.alice(), CARD_CHEAT_THE_FATES);
        t2.playCardAction(t2.alice(), cheat2, 0, temPre); // [pre] mode
        assertThat(t2.currentAction().stealth()).isEqualTo(1); // +1 stealth from Marijava Ghoul!
        t2.resolveCurrentActionUnblocked();

        // --- Hatch the Viper (100891) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView infHost = t3.spawnVampire(t3.alice(), VAMP_PRO_SER_INF, 5);
        CardView supHost = t3.spawnVampire(t3.alice(), VAMP_PRO_SER_SUP, 5);
        CardView bobTarget = t3.spawnVampire(t3.bob(), VAMP_CAM_LARGE, 8);
        attachRetainer(t3, t3.alice(), infHost, RET_HATCH_THE_VIPER, 1, Attributes.EFFECT_LEVEL_INFERIOR);
        attachRetainer(t3, t3.alice(), supHost, RET_HATCH_THE_VIPER, 1, Attributes.EFFECT_LEVEL_SUPERIOR);

        // [pro][ser]: 1 close-range damage (+1 hand = 2) + 1 damage prevention
        t3.startCombatAtStep(infHost, bobTarget, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        DamagePacket pkt = t3.damagePacketFor(infHost);
        CombatEffectView viperPrev = t3.findCombatEffectByCard(infHost, RET_HATCH_THE_VIPER);
        t3.preventDamage(t3.alice(), pkt.packetId(), viperPrev.id(), "prevent", 1);
        t3.advanceCombatTo(CombatStep.PRESS);
        assertThat(infHost.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // prevented 1
        assertThat(bobTarget.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // 1 hand + 1 inferior damage
        t3.finishCombat();

        // [PRO][SER]: 2 close-range damage (+1 hand = 3)
        t3.startCombatAtStep(supHost, bobTarget, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobTarget.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 1 hand + 2 superior damage
        t3.finishCombat();
    }

    @Test
    void homunculusIlombaInfernalFamiliarAndMalajitChandramouli() {
        // --- Homunculus (100932) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gangrel = t.spawnVampire(t.alice(), VAMP_GANGREL_ANI_PRO, 6);
        CardView homHand = t.spawnHandCard(t.alice(), RET_HOMUNCULUS);
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), homHand, 1, gangrel); // [PRO] 2 life
        t.resolveCurrentActionUnblocked();
        assertThat(homHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(homHand.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(2);
        assertThat(gangrel.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Works in opponent's unlock phase
        t.enterUnlockPhase(t.bob());
        assertThat(isActionUsable(t, RET_HOMUNCULUS + ":unlock", homHand, gangrel)).isTrue();
        t.playAction(t.alice(), RET_HOMUNCULUS + ":unlock", gangrel, homHand);
        assertThat(gangrel.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(gangrel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // Blocked when suppressed
        gangrel.set(Attributes.LOCKED, true);
        gangrel.set(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, true);
        t.game().reconcile();
        assertThat(isActionUsable(t, RET_HOMUNCULUS + ":unlock", homHand, gangrel)).isFalse();

        // --- Ilomba (100956) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView hostVamp = t2.spawnVampire(t2.alice(), VAMP_LAIBON, 4);
        CardView ilomba = attachRetainer(t2, t2.alice(), hostVamp, RET_ILOMBA, 1);

        // Redirects burnPermanentToAshHeap to employer (employer burns 1 blood, Ilomba stays!)
        StandardGameActions.burnPermanentToAshHeap(t2.game(), ilomba);
        t2.game().handleAllEvents();
        assertThat(ilomba.isInPlay()).isTrue();
        assertThat(hostVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Redirects inflictNonCombatDamage ([ANK 20180525])
        MinionActionResolvers.inflictNonCombatDamage(t2.game(), hostVamp, ilomba, 1, false);
        t2.game().handleAllEvents();
        assertThat(ilomba.isInPlay()).isTrue();
        assertThat(hostVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Burns 0-life Ally host when redirected
        CardView allyHost = t2.spawnAlly(t2.alice(), CARD_UNDERBRIDGE_STRAY, 1);
        CardView ilombaAlly = attachRetainer(t2, t2.alice(), allyHost, RET_ILOMBA, 1);
        StandardGameActions.burnPermanentToAshHeap(t2.game(), ilombaAlly);
        t2.game().handleAllEvents();
        assertThat(allyHost.region()).isEqualTo(Region.ASH_HEAP);

        // Incapacitates 0-life Imbued host when redirected
        CardView imbuedHost = t2.spawnVampire(t2.alice(), VAMP_IMBUED, 0);
        imbuedHost.set(Attributes.LIFE, 1);
        CardView ilombaImb = attachRetainer(t2, t2.alice(), imbuedHost, RET_ILOMBA, 1);
        StandardGameActions.burnPermanentToAshHeap(t2.game(), ilombaImb);
        t2.game().handleAllEvents();
        assertThat(imbuedHost.region()).isEqualTo(Region.INCAPACITATED);

        // 100956:damage_order (HOST_FIRST vs ILOMBA_FIRST, [LSJ 20090617-2])
        // Case A: HOST_FIRST -> 2-blood host takes 2 dmg (drops to 0 blood, still READY), then Ilomba
        // redirects 1 loss to 0-blood host -> host BURNS to ASH_HEAP!
        CardView bobOpp = t2.spawnVampire(t2.bob(), VAMP_CAM_SMALL, 4);
        t2.startCombatAtStep(hostVamp, bobOpp, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        CombatView combat = t2.currentCombat();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(ilomba.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobOpp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(hostVamp.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobOpp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        assertThat(isActionUsable(t2, RET_ILOMBA + ":damage_order", ilomba, t2.alice())).isTrue();
        t2.playAction(t2.alice(), RET_ILOMBA + ":damage_order", t2.alice(), ilomba,
                Arg.of(Attributes.OPTION, "HOST_FIRST"));
        assertThat(combat.optionalString(Attributes.ILOMBA_DAMAGE_ORDER)).contains("HOST_FIRST");
        t2.passCombatStep();
        assertThat(hostVamp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ilomba.region()).isEqualTo(Region.ASH_HEAP);
        t2.finishCombat();

        // Case B: ILOMBA_FIRST -> Ilomba redirects 1 loss FIRST (host 2 -> 1 blood), then host takes
        // 2 normal damage (1 -> 0 + 1 excess) -> host goes to TORPOR (does NOT burn!)
        CardView hostVamp2 = t2.spawnVampire(t2.alice(), VAMP_LAIBON, 2);
        CardView ilomba2 = attachRetainer(t2, t2.alice(), hostVamp2, RET_ILOMBA, 1);
        t2.startCombatAtStep(hostVamp2, bobOpp, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        CombatView combat2 = t2.currentCombat();
        combat2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat2.nextDamageSequence())
                .targetMinionId(ilomba2.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobOpp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        combat2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat2.nextDamageSequence())
                .targetMinionId(hostVamp2.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobOpp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        t2.playAction(t2.alice(), RET_ILOMBA + ":damage_order", t2.alice(), ilomba2,
                Arg.of(Attributes.OPTION, "ILOMBA_FIRST"));
        t2.passCombatStep();
        t2.finishCombat();
        assertThat(hostVamp2.region()).isEqualTo(Region.TORPOR);
        assertThat(ilomba2.isInPlay()).isTrue();

        // --- Infernal Familiar (100978) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        // Algirdas: cap 7, pot ANI CEL THA (no dom, no obf, no pre)
        CardView vamp = t3.spawnVampire(t3.alice(), VAMP_THA_NO_DOM, 6);
        CardView bobV = t3.spawnVampire(t3.bob(), VAMP_CAM_SMALL, 4);
        CardView fam1 = attachRetainer(t3, t3.alice(), vamp, RET_INFERNAL_FAMILIAR, 2);

        // Does NOT grant discipline outside card play ([LSJ 19980303])
        assertThat(CardRequirements.hasDiscipline(Disciplines.DOMINATE).test(t3.game(), vamp)).isFalse();

        // Does NOT add counter on disciplineless card (Bum's Rush)
        t3.enterMinionPhase(t3.alice());
        CardView rush = t3.spawnHandCard(t3.alice(), CARD_BUMS_RUSH);
        t3.playFirstUsableAction(t3.alice(), vamp, rush, Arg.of(Attributes.TARGET_MINION, bobV));
        t3.resolveCurrentActionUnblocked();
        t3.resolveHandStrikeCombat();
        assertThat(fam1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);

        // Plays [dom] Govern (1 blood -> triggers PAY_COST): adds EXACTLY 1 counter (NO double-count across PAY_COST!)
        vamp.set(Attributes.LOCKED, false);
        CardView gov1 = t3.spawnHandCard(t3.alice(), CARD_GOVERN);
        t3.playCardAction(t3.alice(), gov1, 0, vamp);
        assertThat(fam1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        t3.resolveCurrentActionUnblocked();
        assertThat(fam1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Does NOT add counter on OR-discipline card played with own discipline (Cheat the Fates [pre] vs own [tha],
        // or Pandora's Whisper? Wait: Algirdas has THA; use Children of Stone "100340" [tha]/[vis]!)
        vamp.set(Attributes.LOCKED, false);
        CardView cos = t3.spawnHandCard(t3.alice(), "100340"); // Children of Stone ([tha] index 0, [vis] index 1)
        t3.playCardAction(t3.alice(), cos, 0, vamp); // played with own [tha] -> no counter!
        t3.resolveCurrentActionUnblocked();
        assertThat(fam1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // With 2 active Familiars: opens 100978:choose_familiar prompt ([RTR 20020501]/[LSJ 20100517])
        CardView fam2 = attachRetainer(t3, t3.alice(), vamp, RET_INFERNAL_FAMILIAR, 2);
        vamp.set(Attributes.LOCKED, false);
        CardView gov2 = t3.spawnHandCard(t3.alice(), CARD_GOVERN);
        t3.playCardAction(t3.alice(), gov2, 0, vamp);
        assertThat(t3.game().view().currentGameAction()).isPresent();
        assertThat(t3.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(RET_INFERNAL_FAMILIAR + ":choose_familiar");
        t3.provideArg(t3.alice(), Attributes.TARGET_CARD, fam2);
        assertThat(fam1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(fam2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        t3.resolveCurrentActionUnblocked();

        // --- Malajit Chandramouli (101148) ---
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView anarchActor = t4.spawnVampire(t4.alice(), VAMP_ANARCH, 4);
        CardView bobBlocker = t4.spawnVampire(t4.bob(), VAMP_CAM_SMALL, 4);
        CardView malajit = attachRetainer(t4, t4.alice(), anarchActor, RET_MALAJIT, 1);
        CardView crypts = attachRetainer(t4, t4.alice(), anarchActor, RET_CRYPTS_SONS, 3);

        t4.enterMinionPhase(t4.alice());
        t4.declareBleed(t4.alice(), anarchActor);
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), bobBlocker);
        t4.passActionImpulse(t4.bob());
        // Need stealth during BLOCK_ATTEMPT -> use Malajit for +1 stealth
        t4.playAction(t4.alice(), RET_MALAJIT + ":stealth", anarchActor, malajit);
        assertThat(t4.currentAction().stealth()).isEqualTo(1);
        t4.currentAction().set(Attributes.INTERCEPT, 1);
        t4.passActionImpulseTo(t4.alice());
        t4.declareBlocked(t4.alice());
        t4.passActionImpulse(t4.bob());
        // Pre-ACTION_BLOCKED ([ANK 20220116]): Malajit ALREADY burned BEFORE Crypt's Sons cancels block!
        assertThat(t4.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(malajit.region()).isEqualTo(Region.ASH_HEAP);
        t4.passActionImpulseTo(t4.alice());
        t4.playAction(t4.alice(), RET_CRYPTS_SONS + ":cancel_block", anarchActor, crypts);
        assertThat(malajit.region()).isEqualTo(Region.ASH_HEAP);
        t4.resolveCurrentActionUnblocked();
    }

    @Test
    void remainingAtoLRetainersChildlingCorpseDhabiDogPackFaithfulSimmonsJackalJackie() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        // Childling Muse (100338): +1 bleed Malkavian-only
        CardView malk = t.spawnVampire(t.alice(), VAMP_MALKAVIAN, 4);
        CardView tor = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView muse = attachRetainer(t, t.alice(), malk, RET_CHILDLING_MUSE, 1);
        assertThat(malk.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);
        malk.detachView(muse);
        tor.attachView(muse);
        t.game().reconcile();
        assertThat(tor.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);

        // Corpse Balloon (100427): [VIC] +1 intercept on directed action + round 1 maneuver on block
        CardView tzim = t.spawnVampire(t.alice(), VAMP_TZIMISCE_VIC, 5);
        CardView bobActor = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 4);
        attachRetainer(t, t.alice(), tzim, RET_CORPSE_BALLOON, 1, Attributes.EFFECT_LEVEL_SUPERIOR);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobActor);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), tzim);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passAllActionImpulse();
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        t.maneuverFromCard(t.alice(), tzim, RET_CORPSE_BALLOON, "maneuver", CombatRange.LONG);
        t.passCombatStep();
        assertThat(t.currentCombat().range()).isEqualTo(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.finishCombat();

        // Corpse Minion (100428): burn X blood for +X intercept
        CardView trem = t.spawnVampire(t.alice(), VAMP_TREMERE_THA, 5);
        CardView cm = attachRetainer(t, t.alice(), trem, RET_CORPSE_MINION, 1);
        bobActor.set(Attributes.LOCKED, false);
        CardView lost = t.spawnHandCard(t.bob(), CARD_LOST_IN_CROWDS);
        t.declareBleed(t.bob(), bobActor);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), trem);
        t.passActionImpulse(t.alice());
        t.playCardAction(t.bob(), lost, 1, bobActor); // +2 stealth
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), RET_CORPSE_MINION + ":intercept", trem, cm, Arg.of(Attributes.COUNTERS, "2"));
        assertThat(t.currentAction().intercept()).isEqualTo(2);
        assertThat(trem.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // D'habi Revenant (100484): Baali-only +1 bleed, burn option
        CardView baali = t.spawnVampire(t.alice(), VAMP_BAALI, 5);
        attachRetainer(t, t.alice(), baali, RET_DHABI_REVENANT, 2);
        assertThat(t.cards().byId(RET_DHABI_REVENANT).isBurnOption()).isTrue();
        assertThat(baali.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);

        // Dog Pack (100568): opposing minion cannot strike: combat ends
        CardView gangrel = t.spawnVampire(t.alice(), VAMP_GANGREL_ANI_PRO, 6);
        CardView bobPre = t.spawnVampire(t.bob(), VAMP_ANARCH, 4);
        attachRetainer(t, t.alice(), gangrel, RET_DOG_PACK, 1);
        CardView majesty = t.spawnHandCard(t.bob(), CARD_MAJESTY);
        t.startCombatAtStep(gangrel, bobPre, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(t.usableActions(majesty, bobPre)).isEmpty();
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Faithful Servant (100692): contested/suppressed guard on torpor +1 blood
        CardView torpV = t.spawnTorporVampire(t.alice(), VAMP_TOREADOR, 1);
        CardView fs = attachRetainer(t, t.alice(), torpV, RET_FAITHFUL_SERVANT, 1);
        fs.set(Attributes.CONTESTED, true);
        t.enterMinionPhase(t.alice());
        assertThat(torpV.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1); // contested -> no blood
        fs.set(Attributes.CONTESTED, false);
        t.enterUnlockPhase(t.alice());
        t.enterMinionPhase(t.alice());
        assertThat(torpV.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // J. S. Simmons, Esq. (101015): +1 bleed
        CardView simHost = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        attachRetainer(t, t.alice(), simHost, RET_JS_SIMMONS, 1);
        assertThat(simHost.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);

        // Jackal (101017): +1 [ani] / +2 [ANI] stealth when prey controls ready uncontested Ministry/Banu Haqim
        CardView jackalHost = t.spawnVampire(t.alice(), VAMP_GANGREL_ANI_PRO, 6);
        CardView jackal = attachRetainer(t, t.alice(), jackalHost, RET_JACKAL, 1, Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(jackalHost.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(0);
        CardView bobMin = t.spawnVampire(t.bob(), VAMP_MINISTRY, 4);
        assertThat(jackalHost.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(2);
        bobMin.set(Attributes.CONTESTED, true);
        assertThat(jackalHost.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(0);
        bobMin.set(Attributes.CONTESTED, false);
        jackal.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(jackalHost.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // Jackie Therman (101018): 1 maneuver per combat
        CardView jackieHost = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        attachRetainer(t, t.alice(), jackieHost, RET_JACKIE_THERMAN, 1);
        t.startStandaloneCombat(jackieHost, bobPre);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        t.maneuverFromCard(t.alice(), jackieHost, RET_JACKIE_THERMAN, "maneuver", CombatRange.LONG);
        t.passCombatStep();
        assertThat(t.currentCombat().range()).isEqualTo(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
    }

    // =========================================================================
    // 2. Slice 2 & 3 (M–Z Retainers)
    // =========================================================================

    @Test
    void masquerOmaelKumanAndOwlCompanion() {
        // --- Masquer (101182) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gio = t.spawnVampire(t.alice(), VAMP_GIOVANNI_NEC, 6);
        CardView bobOpp = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 5);
        CardView masquerHand = t.spawnHandCard(t.alice(), RET_MASQUER);

        // Employ at [NEC] -> 2 life + STARTING_LIFE = 2
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), masquerHand, 1, gio);
        t.resolveCurrentActionUnblocked();
        assertThat(masquerHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(masquerHand.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(2);

        // Non-aggravated damage filtered at packet creation -> NO spurious DAMAGE_RESOLUTION ([LSJ 20010627])
        CombatView c = t.startCombatAtStep(gio, bobOpp, CombatStep.CHOOSE_STRIKES, t.alice());
        c.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c.nextDamageSequence())
                .targetMinionId(masquerHand.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobOpp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        assertThat(c.pendingDamagePackets()).isEmpty(); // Filtered immediately!
        t.resolveHandStrikeCombat();

        // 101182:burn_intercept requires stealth > intercept + impulse + ready host
        CardView bobBlocker = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView lost = t.spawnHandCard(t.bob(), CARD_LOST_IN_CROWDS);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobOpp);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), bobBlocker);
        // stealth 0 == intercept 0 -> unusable
        assertThat(isActionUsable(t, RET_MASQUER + ":burn_intercept", masquerHand, t.alice())).isFalse();
        t.passActionImpulse(t.alice());
        t.playFirstUsableAction(t.bob(), bobOpp, lost); // +1 stealth
        // Without impulse -> unusable
        if (t.bob().id().equals(t.currentAction().impulsePlayerId().orElse(null))) {
            assertThat(isActionUsable(t, RET_MASQUER + ":burn_intercept", masquerHand, t.alice())).isFalse();
            t.passActionImpulse(t.bob());
        }
        assertThat(isActionUsable(t, RET_MASQUER + ":burn_intercept", masquerHand, t.alice())).isTrue();
        t.playAction(t.alice(), RET_MASQUER + ":burn_intercept", t.alice(), masquerHand);
        assertThat(masquerHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // --- Omael Kuman (101320) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView banu = t2.spawnVampire(t2.alice(), VAMP_BANU_HAQIM, 5);
        CardView bobO = t2.spawnVampire(t2.bob(), VAMP_CAM_SMALL, 4);
        CardView omael = attachRetainer(t2, t2.alice(), banu, RET_OMAEL_KUMAN, 1);

        t2.startCombatAtStep(banu, bobO, CombatStep.BEFORE_RANGE, t2.alice());
        assertThat(isActionUsable(t2, RET_OMAEL_KUMAN + ":set_long", omael, banu)).isTrue();
        t2.playAction(t2.alice(), RET_OMAEL_KUMAN + ":set_long", banu, omael);
        assertThat(t2.currentCombat().isRangeSetThisRound()).isTrue();
        assertThat(t2.currentCombat().range()).isEqualTo(CombatRange.LONG);
        assertThat(banu.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        // Blocked once isRangeSetThisRound() is true ([RTR 19970630])
        assertThat(isActionUsable(t2, RET_OMAEL_KUMAN + ":set_close", omael, banu)).isFalse();
        assertThat(isActionUsable(t2, RET_OMAEL_KUMAN + ":set_long", omael, banu)).isFalse();
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.NONE);
        t2.chooseStrike(t2.bob(), StrikeKind.NONE);
        t2.finishCombat();

        // --- Owl Companion (101340) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView aniSup = t3.spawnVampire(t3.alice(), VAMP_GANGREL_ANI_PRO, 6);
        CardView aniInf = t3.spawnVampire(t3.alice(), VAMP_AKUNANSE, 3);
        CardView bobV = t3.spawnVampire(t3.bob(), VAMP_CAM_SMALL, 4);
        CardView owl1 = t3.spawnHandCard(t3.alice(), RET_OWL_COMPANION);
        CardView owl2 = t3.spawnHandCard(t3.alice(), RET_OWL_COMPANION);

        int poolBefore = t3.alice().pool();
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), owl1, 0, aniInf); // [ani] 1 life, FREE!
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.alice().pool()).isEqualTo(poolBefore);
        assertThat(aniInf.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(owl1.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        t3.playCardAction(t3.alice(), owl2, 1, aniSup); // [ANI] 2 life, FREE!
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.alice().pool()).isEqualTo(poolBefore);
        assertThat(aniSup.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(owl2.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Opens opposing hand in combat
        assertThat(aniSup.booleanValue(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, false).value()).isTrue();
        t3.startStandaloneCombat(aniSup, bobV);
        assertThat(aniSup.booleanValue(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, false).value()).isTrue();
        t3.resolveHandStrikeCombat();
    }

    @Test
    void narShepthaRaptorAndPsycheQueuedCombatHandAdjustments() {
        // --- Raptor [ANI] (101545): combat-start discard-down & combat-end redraw ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceAni = t.spawnVampire(t.alice(), VAMP_GANGREL_ANI_PRO, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_LARGE, 8);
        attachRetainer(t, t.alice(), aliceAni, RET_RAPTOR, 1, Attributes.EFFECT_LEVEL_SUPERIOR);
        fillHandToHandSize(t, t.alice());
        fillHandToHandSize(t, t.bob());
        spawnLibraryFillers(t, t.alice(), 5);
        spawnLibraryFillers(t, t.bob(), 5);

        assertThat(t.bob().effectiveHandSize()).isEqualTo(7);
        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), aliceAni, t.bob(), bobVamp);
        // Combat started -> Bob's effective hand size drops to 6 -> discard-down prompt opens!
        assertThat(t.bob().effectiveHandSize()).isEqualTo(6);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.discardDownToHandSize(t.bob());
        assertThat(t.bob().hand()).hasSize(6);

        // End combat -> Bob's effective hand size returns to 7 -> automatically redraws to 7!
        t.resolveHandStrikeCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.bob().effectiveHandSize()).isEqualTo(7);
        assertThat(t.bob().hand()).hasSize(7);

        // --- Nar-Sheptha (101264): role swap, +2 hand size, mid-combat burn immediate revert ([ANK 20211022]) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView banu = t2.spawnVampire(t2.alice(), VAMP_BANU_HAQIM, 6);
        CardView bobOpp = t2.spawnVampire(t2.bob(), VAMP_CAM_LARGE, 8);
        CardView nar = attachRetainer(t2, t2.alice(), banu, RET_NAR_SHEPTHA, 1);
        fillHandToHandSize(t2, t2.alice());
        fillHandToHandSize(t2, t2.bob());
        spawnLibraryFillers(t2, t2.alice(), 6);
        spawnLibraryFillers(t2, t2.bob(), 6);

        t2.enterMinionPhase(t2.alice());
        t2.bleedAndBlock(t2.alice(), banu, t2.bob(), bobOpp);
        // Opposing minion (bobOpp) is considered acting minion, and Alice has +2 hand size (9) and drew to 9
        assertThat(t2.currentCombat().actingMinionId()).isEqualTo(bobOpp.id());
        assertThat(t2.alice().effectiveHandSize()).isEqualTo(9);
        assertThat(t2.alice().hand()).hasSize(9);

        // Burn Nar-Sheptha mid-combat -> IMMEDIATELY reverts acting minion to banu and hand size to 7 ([ANK 20211022])
        StandardGameActions.burnPermanentToAshHeap(t2.game(), nar);
        t2.game().handleAllEvents();
        assertThat(t2.currentCombat().actingMinionId()).isEqualTo(banu.id());
        assertThat(t2.alice().effectiveHandSize()).isEqualTo(7);
        // Discard-down prompt opens for Alice to discard from 9 back down to 7
        t2.discardDownToHandSize(t2.alice());
        assertThat(t2.alice().hand()).hasSize(7);
        t2.resolveHandStrikeCombat();

        // --- Deferred queued combat (Psyche! 101507) waits for hand adjustment ([LSJ 20030530]) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView banuCel = t3.spawnVampire(t3.alice(), VAMP_BANU_HAQIM, 6); // has CEL for Psyche!
        CardView bobV3 = t3.spawnVampire(t3.bob(), VAMP_CAM_LARGE, 8);
        attachRetainer(t3, t3.alice(), banuCel, RET_NAR_SHEPTHA, 1);
        CardView psyche = t3.spawnHandCard(t3.alice(), CARD_PSYCHE);
        fillHandToHandSize(t3, t3.alice());
        fillHandToHandSize(t3, t3.bob());
        spawnLibraryFillers(t3, t3.alice(), 6);
        spawnLibraryFillers(t3, t3.bob(), 6);

        t3.enterMinionPhase(t3.alice());
        t3.bleedAndBlock(t3.alice(), banuCel, t3.bob(), bobV3);
        assertThat(t3.alice().hand()).hasSize(9);
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.advanceCombatTo(CombatStep.END_OF_COMBAT);
        t3.passCombatImpulseTo(t3.alice());
        t3.playCardAction(t3.alice(), psyche, 1, banuCel); // [CEL] queue new combat!
        // Finish first combat -> combat ends, Alice must discard 9 -> 7 BEFORE queued combat starts!
        t3.passCombatStep();
        assertThat(t3.game().view().currentCombat()).isEmpty();
        assertThat(t3.game().view().currentGameAction()).isPresent();
        assertThat(t3.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        assertThat(t3.alice().effectiveHandSize()).isEqualTo(7);
        t3.discardDownToHandSize(t3.alice());
        // Once Alice discards down to 7, deferred queued combat launches automatically!
        assertThat(t3.game().view().currentCombat()).isPresent();
        assertThat(t3.alice().effectiveHandSize()).isEqualTo(9);
        t3.resolveHandStrikeCombat();
        t3.discardDownToHandSize(t3.alice());
    }

    @Test
    void priestessOfSekhmetRazorBatRedcapWilderAndRobertCarter() {
        // --- Priestess of Sekhmet (101484) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView min = t.spawnVampire(t.alice(), VAMP_MINISTRY, 5);
        CardView nonMin = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView bobCam = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 4);
        CardView priestess = attachRetainer(t, t.alice(), min, RET_PRIESTESS_OF_SEKHMET, 1);

        // Ministry host gets +1 bleed against prey with ready Camarilla vampire, and Cam blocker gets -1 intercept
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), min);
        assertThat(min.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobCam);
        assertThat(t.currentAction().intercept()).isEqualTo(-1);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Non-Ministry host gets 0 bleed bonus
        min.detachView(priestess);
        nonMin.attachView(priestess);
        t.game().reconcile();
        t.declareBleed(t.alice(), nonMin);
        assertThat(nonMin.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // --- Razor Bat (101556) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView garg = t2.spawnVampire(t2.alice(), VAMP_GARGOYLE, 5);
        CardView nonGarg = t2.spawnVampire(t2.alice(), VAMP_TOREADOR, 3);
        CardView bobV = t2.spawnVampire(t2.bob(), VAMP_CAM_LARGE, 8);
        CardView bat = attachRetainer(t2, t2.alice(), garg, RET_RAZOR_BAT, 2);

        assertThat(garg.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        t2.startCombatAtStep(garg, bobV, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobV.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // 1 hand + 1R Gargoyle damage
        t2.finishCombat();

        // Non-Gargoyle host gets 0 intercept and 0 combat damage (1 hand only)
        garg.detachView(bat);
        nonGarg.attachView(bat);
        t2.game().reconcile();
        assertThat(nonGarg.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
        t2.startCombatAtStep(nonGarg, bobV, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobV.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 1 hand + 0 retainer damage
        t2.finishCombat();

        // --- Redcap Wilder (101576) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView mytInf = t3.spawnVampire(t3.alice(), VAMP_MYT_INF, 5);
        CardView mytSup = t3.spawnVampire(t3.alice(), VAMP_MYT_SUP, 5);
        CardView bobSmall = t3.spawnVampire(t3.bob(), VAMP_CAM_SMALL, 4); // cap 4 < 7 -> taxed 1 blood!
        CardView bobLarge = t3.spawnVampire(t3.bob(), VAMP_CAM_LARGE, 6); // cap 9 >= 7 -> free!
        CardView rcInf = t3.spawnHandCard(t3.alice(), RET_REDCAP_WILDER);
        CardView rcSup = t3.spawnHandCard(t3.alice(), RET_REDCAP_WILDER);

        t3.enterMinionPhase(t3.alice());
        // [myt] pays 2 blood
        t3.playCardAction(t3.alice(), rcInf, 0, mytInf);
        t3.resolveCurrentActionUnblocked();
        assertThat(mytInf.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // [MYT] pays 1 blood (bloodCostDelta(-1) via CardCostCalculator.openOrAutoPayForAction)
        t3.playCardAction(t3.alice(), rcSup, 1, mytSup);
        t3.resolveCurrentActionUnblocked();
        assertThat(mytSup.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Cap < 7 blocker pays 1 blood to attempt block; cap >= 7 pays 0
        mytSup.set(Attributes.LOCKED, false);
        t3.declareBleed(t3.alice(), mytSup);
        t3.currentAction().set(Attributes.STEALTH, 1); // allow blockers to ceaseBlock cleanly
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bobSmall);
        assertThat(bobSmall.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // taxed 1 blood
        t3.ceaseBlock(t3.bob());
        t3.passActionImpulseTo(t3.bob());
        t3.declareBlock(t3.bob(), bobLarge);
        assertThat(bobLarge.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // cap 9 -> no tax
        t3.ceaseBlock(t3.bob());
        t3.resolveCurrentActionUnblocked();

        // --- Robert Carter (101644) ---
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView vampHost = t4.spawnVampire(t4.alice(), VAMP_TOREADOR, 3);
        CardView allyHost = t4.spawnAlly(t4.alice(), CARD_UNDERBRIDGE_STRAY, 2);
        CardView carter1 = attachRetainer(t4, t4.alice(), vampHost, RET_ROBERT_CARTER, 1);
        CardView carter2 = attachRetainer(t4, t4.alice(), allyHost, RET_ROBERT_CARTER, 1);
        // +2 bleed is vampire-only
        assertThat(vampHost.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(2);
        assertThat(allyHost.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(0);
        StandardGameActions.burnPermanentToAshHeap(t4.game(), carter2);

        // Mandatory 101644:unlock lets controller choose BURN_BLOOD or BURN_CARTER even when host has blood
        t4.advanceToNextUnlock(t4.alice());
        assertThat(isActionUsable(t4, StandardGameActions.END_PHASE, null, t4.alice())).isFalse();
        t4.chooseAction(t4.alice(), RET_ROBERT_CARTER + ":unlock", t4.alice(), carter1);
        assertThat(currentOptionValues(t4.game().view().currentGameAction().orElseThrow()))
                .containsExactly("BURN_BLOOD", "BURN_CARTER");
        t4.provideArg(t4.alice(), Attributes.OPTION, "BURN_BLOOD");
        assertThat(vampHost.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(carter1.isInPlay()).isTrue();
        assertThat(isActionUsable(t4, StandardGameActions.END_PHASE, null, t4.alice())).isTrue();

        // Next unlock: choose BURN_CARTER even though vampire still has 2 blood
        t4.advanceToNextUnlock(t4.alice());
        t4.playAction(t4.alice(), RET_ROBERT_CARTER + ":unlock", t4.alice(), carter1,
                Arg.of(Attributes.OPTION, "BURN_CARTER"));
        assertThat(vampHost.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(carter1.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shamanSpiritualProtectorStoneDogAndSwarm() {
        // --- Shaman (101750) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON, 4);
        CardView nonLaibon = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView shaman = attachRetainer(t, t.alice(), laibon, RET_SHAMAN, 2);
        assertThat(laibon.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        // Non-Laibon gets 0 intercept
        laibon.detachView(shaman);
        nonLaibon.attachView(shaman);
        t.game().reconcile();
        assertThat(nonLaibon.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
        nonLaibon.detachView(shaman);
        laibon.attachView(shaman);
        t.game().reconcile();
        // Shuffle into owner's library for +1 stealth (during BLOCK_ATTEMPT when stealth needed)
        fillHandToHandSize(t, t.alice());
        CardView bobShamanBlocker = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 4);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), laibon);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobShamanBlocker);
        t.passActionImpulse(t.bob());
        assertThat(isActionUsable(t, RET_SHAMAN + ":stealth", shaman, laibon)).isTrue();
        t.playAction(t.alice(), RET_SHAMAN + ":stealth", laibon, shaman);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(shaman.region()).isEqualTo(Region.LIBRARY);
        t.passActionImpulse(t.alice());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // --- Spiritual Protector (101853) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView gio = t2.spawnVampire(t2.alice(), VAMP_GIOVANNI_NEC, 6);
        CardView bobOpp = t2.spawnVampire(t2.bob(), VAMP_CAM_LARGE, 8);
        CardView sp = attachRetainer(t2, t2.alice(), gio, RET_SPIRITUAL_PROTECTOR, 1);
        CardView bobMagnum = t2.attachInPlayCard(t2.bob(), bobOpp, CARD_MAGNUM);
        CardView bobFlak = t2.attachInPlayCard(t2.bob(), bobOpp, CARD_FLAK_JACKET);
        CardView bobGr = attachRetainer(t2, t2.bob(), bobOpp, RET_GHOUL_RETAINER, 2);

        t2.enterMinionPhase(t2.alice());
        t2.bleedAndBlock(t2.alice(), gio, t2.bob(), bobOpp);
        // Combat from block -> Bob's equipment maneuvers, weapon strikes, and armor prevention are ALL forbidden!
        t2.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThatThrownBy(() -> t2.maneuver(t2.bob(), bobMagnum.id(), "100001:maneuver", CombatRange.LONG))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        assertThatThrownBy(() -> t2.chooseWeaponStrike(t2.bob(), bobMagnum))
                .isInstanceOf(EngineInvalidArgumentException.class);
        // Bob's Ghoul Retainer IS allowed to use Bob's Magnum ([RTR 19960112])!
        t2.playAction(t2.bob(), RET_GHOUL_RETAINER + ":choose_strike", t2.bob(), bobGr,
                Arg.of(Attributes.OPTION, bobMagnum.id().toString()));
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        // Bob's Flak Jacket armor prevention is ALSO forbidden while Spiritual Protector is active!
        DamagePacket bobPkt = t2.damagePacketFor(bobOpp);
        CombatEffectView flakEff = t2.findCombatEffectByCard(bobOpp, CARD_FLAK_JACKET);
        assertThatThrownBy(() -> t2.preventDamage(t2.bob(), bobPkt.packetId(), flakEff.id(), CARD_FLAK_JACKET + ":prevent", 1))
                .isInstanceOf(EngineInvalidArgumentException.class);
        // Burn Spiritual Protector mid-combat -> ban ceases immediately -> Bob CAN now prevent with Flak Jacket!
        StandardGameActions.burnPermanentToAshHeap(t2.game(), sp);
        t2.game().handleAllEvents();
        t2.preventDamage(t2.bob(), bobPkt.packetId(), flakEff.id(), CARD_FLAK_JACKET + ":prevent", 1);
        t2.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8); // prevented 1!
        assertThat(gio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);    // took 1 hand + 2 from Bob's Ghoul Retainer Magnum!
        t2.finishCombat();

        // --- Stone Dog (101873) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView garg = t3.spawnVampire(t3.alice(), VAMP_GARGOYLE, 6);
        CardView bobAlly = t3.spawnAlly(t3.bob(), CARD_UNDERBRIDGE_STRAY, 3);
        CardView sd = attachRetainer(t3, t3.alice(), garg, RET_STONE_DOG, 4);
        // Works out of turn under Enkil Cog (Bob is active player, ENKIL_COG_ACTION_MINION = garg)
        t3.enterMinionPhase(t3.bob());
        assertThat(isActionUsable(t3, RET_STONE_DOG + ":rush", sd, garg)).isFalse();
        t3.game().view().set(Attributes.ENKIL_COG_ACTION_MINION, garg.id());
        assertThat(isActionUsable(t3, RET_STONE_DOG + ":rush", sd, garg)).isTrue();
        t3.game().view().set(Attributes.ENKIL_COG_ACTION_MINION, (UUID) null);
        // Allows Ally targets and deals 1 close damage (+1 hand = 2) for Gargoyle host
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), RET_STONE_DOG + ":rush", garg, sd, Arg.of(Attributes.TARGET_MINION, bobAlly));
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.game().view().currentCombat()).isPresent();
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        t3.finishCombat();

        // --- Swarm (101914) ---
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView laibonActor = t4.spawnVampire(t4.alice(), VAMP_LAIBON, 5);
        CardView bobImbued = t4.spawnVampire(t4.bob(), VAMP_IMBUED, 0);
        bobImbued.set(Attributes.LIFE, 1);
        CardView swarmHand1 = t4.spawnHandCard(t4.alice(), RET_SWARM);

        t4.enterMinionPhase(t4.alice());
        t4.playFirstUsableAction(t4.alice(), laibonActor, swarmHand1, Arg.of(Attributes.TARGET_MINION, bobImbued));
        t4.resolveCurrentActionUnblocked();
        // Paid EXACTLY 1 blood (NOT 2!)
        assertThat(laibonActor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(swarmHand1.attachedToId()).contains(bobImbued.id());

        // Swarm unlock steals 1 life from 1-life Imbued -> sends Imbued to Region.INCAPACITATED!
        t4.advanceToNextUnlock(t4.bob());
        t4.playAction(t4.bob(), RET_SWARM + ":unlock", t4.bob(), swarmHand1);
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);

        // Swarm blocked -> onBlocked attaches to acting minion BEFORE ACTION_BLOCKED ([ANK 20220116])
        CardView laibon2 = t4.spawnVampire(t4.alice(), VAMP_LAIBON, 5);
        CardView bobBlockV = t4.spawnVampire(t4.bob(), VAMP_CAM_SMALL, 4);
        CardView swarmHand2 = t4.spawnHandCard(t4.alice(), RET_SWARM);
        CardView escort = attachRetainer(t4, t4.alice(), laibon2, RET_GHOUL_ESCORT, 4);
        t4.enterMinionPhase(t4.alice());
        t4.playFirstUsableAction(t4.alice(), laibon2, swarmHand2, Arg.of(Attributes.TARGET_MINION, bobBlockV));
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), bobBlockV);
        t4.currentAction().set(Attributes.INTERCEPT, 1);
        t4.passActionImpulse(t4.bob());
        t4.declareBlocked(t4.alice());
        t4.passActionImpulse(t4.bob());
        // Already in ACTION_BLOCKED (Ghoul Escort opened it) and Swarm ALREADY attached to laibon2!
        assertThat(t4.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(swarmHand2.attachedToId()).contains(laibon2.id());
        t4.passActionImpulseTo(t4.alice());
        t4.playAction(t4.alice(), RET_GHOUL_ESCORT + ":escape", laibon2, escort);
        assertThat(swarmHand2.attachedToId()).contains(laibon2.id());
    }

    @Test
    void szlachtaAssistantAlternateCostSourceAndPayCostReduction() {
        // --- Szlachta Assistant (102360) ---
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzim = t.spawnVampire(t.alice(), VAMP_TZIMISCE_VIC, 6);
        CardView assistant = attachRetainer(t, t.alice(), tzim, RET_SZLACHTA_ASSISTANT, 2);
        CardView fodder = t.spawnAlly(t.alice(), "102087", 2);
        t.alice().set(Attributes.POOL, 2); // Only 2 pool (< 3 pool cost of War Ghoul)!
        CardView warGhoulHand = t.spawnHandCard(t.alice(), CARD_WAR_GHOUL);

        t.enterMinionPhase(t.alice());
        // AlternateCostSource allows announcing 3-pool Tzimisce Ghoul ally recruit with only 2 pool!
        assertThat(t.usableActions(warGhoulHand, tzim)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), tzim, warGhoulHand);
        // Pass unblocked to resolution -> PAY_COST opens because Szlachta Assistant is required to pay 3 pool with 2 pool
        t.passActionImpulse(t.alice());
        t.declineBlocks(t.bob());
        t.passActionImpulse(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        assertThat(isActionUsable(t, RET_SZLACHTA_ASSISTANT + ":reduce_cost", assistant, t.alice())).isTrue();
        t.chooseAction(t.alice(), RET_SZLACHTA_ASSISTANT + ":reduce_cost", t.alice(), assistant);
        assertThat(assistant.region()).isEqualTo(Region.ASH_HEAP);
        // 3 pool - 2 reduction = 1 pool paid -> 1 pool remaining (not ousted!)
        assertThat(t.alice().pool()).isEqualTo(1);
        // Answer War Ghoul's enter-play sacrifice prompt with fodder ally
        t.provideArg(t.alice(), Attributes.TARGET_CARD, fodder);
        assertThat(fodder.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(warGhoulHand.region()).isEqualTo(Region.READY);
    }

    @Test
    void szlachtaBodyguardTwistedBloodhoundZombieAndPackAlpha() {
        // --- Szlachta Bodyguard (102361) ---
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceTzim = t2.spawnVampire(t2.alice(), VAMP_TZIMISCE_VIC, 6);
        CardView bobActor = t2.spawnVampire(t2.bob(), VAMP_CAM_SMALL, 4);
        CardView bodyguard = attachRetainer(t2, t2.alice(), aliceTzim, RET_SZLACHTA_BODYGUARD, 2);
        CardView rush1 = t2.spawnHandCard(t2.bob(), CARD_BUMS_RUSH);

        t2.enterMinionPhase(t2.bob());
        t2.playFirstUsableAction(t2.bob(), bobActor, rush1, Arg.of(Attributes.TARGET_MINION, aliceTzim));
        t2.currentAction().set(Attributes.STEALTH, 1); // allow blocker to ceaseBlock cleanly
        t2.passActionImpulse(t2.bob()); // enters SELECT_BLOCKERS
        // Usable in SELECT_BLOCKERS
        assertThat(t2.currentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(isActionUsable(t2, RET_SZLACHTA_BODYGUARD + ":fail_action", bodyguard, t2.alice())).isTrue();
        t2.declareBlock(t2.alice(), aliceTzim);
        // FORBIDDEN during BLOCK_ATTEMPT ([ANK 20260316])!
        assertThat(t2.currentAction().state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(isActionUsable(t2, RET_SZLACHTA_BODYGUARD + ":fail_action", bodyguard, t2.alice())).isFalse();
        t2.ceaseBlock(t2.alice());
        // Back in SELECT_BLOCKERS -> usable -> uses failFromEffect() enforcing NRA ([ANK 20211015])!
        assertThat(t2.currentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        t2.playAction(t2.alice(), RET_SZLACHTA_BODYGUARD + ":fail_action", t2.alice(), bodyguard);
        assertThat(bodyguard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().view().currentAction()).isEmpty();
        // NRA enforced: bobActor cannot attempt Bum's Rush again this turn
        bobActor.set(Attributes.LOCKED, false);
        CardView rush2 = t2.spawnHandCard(t2.bob(), CARD_BUMS_RUSH);
        assertThat(t2.usableActions(rush2, bobActor)).isEmpty();

        // 102361:prevent checks impulse & packet restrictions (unpreventable packet rejected)
        CardView bg2 = attachRetainer(t2, t2.alice(), aliceTzim, RET_SZLACHTA_BODYGUARD, 2);
        CombatView c2 = t2.startCombatAtStep(aliceTzim, bobActor, CombatStep.DAMAGE_RESOLUTION, t2.bob());
        c2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c2.nextDamageSequence())
                .targetMinionId(aliceTzim.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobActor.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .unpreventable(true)
                .build());
        t2.passCombatImpulseTo(t2.alice());
        // Unpreventable packet -> unusable
        assertThat(isActionUsable(t2, RET_SZLACHTA_BODYGUARD + ":prevent", bg2, t2.alice())).isFalse();
        int prevId = c2.nextDamageSequence();
        c2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(prevId)
                .targetMinionId(aliceTzim.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobActor.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        assertThat(isActionUsable(t2, RET_SZLACHTA_BODYGUARD + ":prevent", bg2, t2.alice())).isTrue();
        t2.playAction(t2.alice(), RET_SZLACHTA_BODYGUARD + ":prevent", t2.alice(), bg2);
        assertThat(bg2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(c2.pendingDamagePackets().stream()
                .filter(p -> p.packetId() == prevId).findFirst().orElseThrow().remaining()).isEqualTo(1);
        t2.finishCombat();

        // --- Twisted Bloodhound (102344) ---
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView caine = t3.spawnVampire(t3.alice(), VAMP_CAINE_ANI, 5);
        CardView bh = attachRetainer(t3, t3.alice(), caine, RET_TWISTED_BLOODHOUND, 3);
        t3.enterMinionPhase(t3.alice());
        // No opposing ready minion -> enter_combat unusable!
        assertThat(isActionUsable(t3, RET_TWISTED_BLOODHOUND + ":enter_combat", bh, caine)).isFalse();
        CardView bobTorp = t3.spawnTorporVampire(t3.bob(), VAMP_CAM_SMALL, 3);
        assertThat(isActionUsable(t3, RET_TWISTED_BLOODHOUND + ":enter_combat", bh, caine)).isFalse();
        bobTorp.moveTo(Region.READY);
        t3.game().reconcile();
        assertThat(isActionUsable(t3, RET_TWISTED_BLOODHOUND + ":enter_combat", bh, caine)).isTrue();

        // --- Zombie (102210) & Pack Alpha (101342) ---
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView gio = t4.spawnVampire(t4.alice(), VAMP_GIOVANNI_NEC, 2);
        CardView z2 = attachRetainer(t4, t4.alice(), gio, RET_ZOMBIE, 2);
        // Normal consume resolves when Zombie stays attached
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), RET_ZOMBIE + ":consume", gio, z2);
        t4.resolveCurrentActionUnblocked();
        assertThat(z2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(gio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Pack Alpha grants superior life (Wolf Companion [ANI] = 3 life!)
        CardView gang = t4.spawnVampire(t4.alice(), VAMP_GANGREL_ANI_PRO, 6);
        CardView bobOpp = t4.spawnVampire(t4.bob(), VAMP_CAM_LARGE, 8);
        CardView packAlpha = t4.spawnHandCard(t4.alice(), CARD_PACK_ALPHA);
        CardView wolfHand = t4.spawnHandCard(t4.alice(), RET_WOLF_COMPANION);
        t4.startCombatAtStep(gang, bobOpp, CombatStep.BEFORE_RANGE, t4.alice());
        t4.playCardAction(t4.alice(), packAlpha, 0, gang, Arg.of(Attributes.TARGET_CARD, wolfHand));
        assertThat(wolfHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(wolfHand.attachedToId()).contains(gang.id());
        assertThat(wolfHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(wolfHand.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(3);
        // Wolf Companion placed mid-combat via Pack Alpha inflicts 1 close damage (+1 hand = 2) in the same round!
        t4.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t4.chooseStrike(t4.alice(), StrikeKind.HAND_STRIKE);
        t4.chooseStrike(t4.bob(), StrikeKind.HAND_STRIKE);
        t4.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        t4.finishCombat();

        // 102210:consume fizzles cleanly without charging printed blood cost if Zombie is burned mid-action
        gio.set(Attributes.LOCKED, false);
        gio.set(Attributes.BLOOD, 2);
        CardView z1 = attachRetainer(t4, t4.alice(), gio, RET_ZOMBIE, 2);
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), RET_ZOMBIE + ":consume", gio, z1);
        StandardGameActions.burnPermanentToAshHeap(t4.game(), z1);
        t4.game().handleAllEvents();
        t4.resolveCurrentActionUnblocked();
        assertThat(gio.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // fizzled, no blood gained or lost!
    }

    @Test
    void remainingMtoZRetainersWinthropCrowsRavenResplendentRevenantShadeTashaVengefulWolf() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView v = t.spawnVampire(t.alice(), VAMP_GANGREL_ANI_PRO, 7);
        CardView tzim = t.spawnVampire(t.alice(), VAMP_TZIMISCE_VIC, 6);
        CardView tor = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView obt = t.spawnVampire(t.alice(), VAMP_OBT_SUP, 7);
        CardView harb = t.spawnVampire(t.alice(), VAMP_HARBINGER, 6);
        CardView bobOpp = t.spawnVampire(t.bob(), VAMP_CAM_LARGE, 8);

        // Mr. Winthrop (101249): +1 intercept
        attachRetainer(t, t.alice(), v, RET_MR_WINTHROP, 1);
        assertThat(v.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // Raven Spy (101550): [ANI] 2 life, +1 intercept
        CardView ravenHand = t.spawnHandCard(t.alice(), RET_RAVEN_SPY);
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), ravenHand, 1, v);
        t.resolveCurrentActionUnblocked();
        assertThat(ravenHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(v.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);

        // Murder of Crows (101254): [ANI] 2 life, 1R damage at LONG range
        v.set(Attributes.LOCKED, false);
        CardView crowsHand = t.spawnHandCard(t.alice(), RET_MURDER_OF_CROWS);
        t.playCardAction(t.alice(), crowsHand, 1, v);
        t.resolveCurrentActionUnblocked();
        assertThat(crowsHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        CombatView cLong = t.startCombatAtStep(v, bobOpp, CombatStep.CHOOSE_STRIKES, t.alice());
        cLong.setRange(CombatRange.LONG);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7); // 1R at LONG range
        t.finishCombat();

        // Resplendent Protector (101612): 1 damage prevention per combat
        attachRetainer(t, t.alice(), tor, RET_RESPLENDENT_PROTECTOR, 1);
        t.startCombatAtStep(tor, bobOpp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        DamagePacket torPkt = t.damagePacketFor(tor);
        CombatEffectView rpEff = t.findCombatEffectByCard(tor, RET_RESPLENDENT_PROTECTOR);
        t.preventDamage(t.alice(), torPkt.packetId(), rpEff.id(), "prevent", 1);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(tor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.finishCombat();

        // Revenant (101628): 1 blood, +1 intercept
        CardView revHand = t.spawnHandCard(t.alice(), RET_REVENANT);
        t.playFirstUsableAction(t.alice(), tzim, revHand);
        t.resolveCurrentActionUnblocked();
        assertThat(tzim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(tzim.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // Shade (101734): [OBT] 3 life, 1 close-range damage (+1 hand = 2)
        bobOpp.set(Attributes.BLOOD, 8);
        CardView shadeHand = t.spawnHandCard(t.alice(), RET_SHADE);
        t.playCardAction(t.alice(), shadeHand, 1, obt);
        t.resolveCurrentActionUnblocked();
        assertThat(shadeHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        t.startCombatAtStep(obt, bobOpp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        t.finishCombat();

        // Tasha Morgan (101943): +1 bleed
        attachRetainer(t, t.alice(), tor, RET_TASHA_MORGAN, 1);
        assertThat(tor.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);

        // Vengeful Spirit (102107): +1 bleed + 1 close-range damage (+1 hand = 2)
        bobOpp.set(Attributes.BLOOD, 8);
        attachRetainer(t, t.alice(), harb, RET_VENGEFUL_SPIRIT, 2);
        assertThat(harb.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(1);
        t.startCombatAtStep(harb, bobOpp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        t.finishCombat();

        // Wolf Companion (102191): [ANI] 3 life, 1 close-range damage (already verified with Pack Alpha too)
        v.set(Attributes.LOCKED, false);
        CardView wolfHand = t.spawnHandCard(t.alice(), RET_WOLF_COMPANION);
        t.playCardAction(t.alice(), wolfHand, 1, v);
        t.resolveCurrentActionUnblocked();
        assertThat(wolfHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }
}
