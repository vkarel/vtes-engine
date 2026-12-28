package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 4
 * ({@code ActionCardsHtoL.java}: all 51 cards, {@code Haqim's Law: Leadership} through
 * {@code Lure of the Serpent}), verifying zero remaining stubs and end-to-end rules behavior for
 * all 15 newly implemented stubs and key remediated defects.
 */
class ActionShard4AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_GARGOYLE_7 = "200039";      // Alabastrom (Gargoyle, non-Sterile, VIS POT)
    private static final String VAMP_TEM_POT_8 = "200037";       // Al-Muntaqim (True Brujah, FOR POT TEM, cap 8)
    private static final String VAMP_CHI_SUP_8 = "200050";       // Alexis Sorokin (CEL CHI OBF PRO for, cap 8)
    private static final String VAMP_JUSTICAR_10 = "200060";     // Alonso Petrodon (Camarilla Nosferatu Justicar, cap 10)
    private static final String VAMP_SABBAT_10 = "201733";       // Aaradhya (Sabbat Cardinal, ANI DOM FOR POT PRE, cap 10)
    private static final String VAMP_BISHOP_1 = "200051";        // Sabbat Bishop (cap 6)
    private static final String VAMP_BISHOP_2 = "200052";        // Alfred Benezri (Sabbat Bishop, cap 7)
    private static final String VAMP_PRINCE_8 = "201529";        // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_BRUJAH_11 = "200011";       // Adana de Sforza (Brujah, cap 11)
    private static final String VAMP_GIOVANNI_NO_NEC = "200059"; // Almodo Giovanni (Giovanni, dom pot, no nec, cap 3)
    private static final String VAMP_SER_SUP_6 = "200057";       // Allonzo Montoya (OBF SER ani aus, cap 6)
    private static final String VAMP_NEC_SUP_6 = "200019";       // Agaitas (NEC, cap 6)
    private static final String VAMP_PRO_SUP_8 = "200131";       // Ariadne (Gangrel, ANI FOR PRO chi, cap 8)
    private static final String VAMP_OBE_FOR_6 = "200206";       // Vampire with aus FOR OBE (cap 6)
    private static final String VAMP_DEM_SUP_7 = "200043";       // Vampire with DEM (cap 7)
    private static final String VAMP_DOC_2 = "200026";           // Aimee Laroux (Daughter of Cacophony, cap 2)
    private static final String VAMP_NOS_ANTI_4 = "200002";      // Aaron Bathurst (Sabbat Nosferatu antitribu, cap 4)
    private static final String VAMP_MEDIUM_5 = "200286";        // Colin (cap 5)
    private static final String VAMP_SMALL_3 = "200089";         // Angel Chavarria (Independent, cap 3)
    private static final String IMBUED_DEF_3 = "200479";         // Imbued (def jud, cap/life 3)

    // Verified KRCG library IDs
    private static final String EQUIP_MAGNUM = "100001";         // .44 Magnum (Non-unique equipment, 2 pool)
    private static final String EQUIP_BASEBALL_BAT = "100137";   // Baseball Bat (Non-unique equipment, 0 cost)
    private static final String MASTER_DISC_POT = "101424";      // Potence (Master: Discipline)
    private static final String MASTER_AGENT_OF_POWER = "100025";// Agent of Power (Master: Discipline, unique)
    private static final String MASTER_HACKERSPACE = "100876";   // Hackerspace (Location)
    private static final String CONVICTION_CARD = "101557";      // Conviction card
    private static final String CHOIR_CARD = "100345";           // Choir
    private static final String ACTION_HORSESHOES = "100937";    // Horseshoes ([pot] action)

    private static final List<String> ALL_51_SHARD4_IDS = List.of(
            "100885", "100886", "100888", "100889", "100892", "100893", "100894", "100896",
            "100901", "100902", "100904", "100913", "100917", "100931", "100937", "100941",
            "102228", "102356", "100952", "100955", "100961", "100988", "100990", "100999",
            "101016", "101021", "101028", "101029", "101034", "101041", "101043", "101045",
            "101046", "101050", "101055", "101061", "101083", "101085", "101089", "101090",
            "101092", "101101", "101105", "102229", "101113", "101118", "101119", "101123",
            "101124", "101132", "101134");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all51Shard4ActionCardsAreRegisteredWithNonStubDefinitionsAndAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_51_SHARD4_IDS).hasSize(51);
        for (String id : ALL_51_SHARD4_IDS) {
            Card card = t.env().cards().byId(id);
            assertThat(card).as("Card %s must be registered", id).isNotNull();
            assertThat(card.isImplemented()).as("Card %s (%s) must be implemented", id, card.name()).isTrue();
            List<GameActionDefinition> actionPlays = card.definedGameActions().stream()
                    .filter(ga -> ga.type() == GameActionType.ACTION)
                    .toList();
            assertThat(actionPlays).as("Card %s (%s) must define at least 1 ACTION play", id, card.name())
                    .isNotEmpty();
            for (GameActionDefinition ga : actionPlays) {
                ActionDefinition ad = t.game().actionDefinitions().findById(ga.id()).orElse(null);
                assertThat(ad).as("ActionDefinition %s on %s must exist", ga.id(), card.name()).isNotNull();
                assertThat(ad.id()).as("ActionDefinition on %s must not be noop stub", card.name())
                        .isNotEqualTo("noop");
            }
        }
        assertThat(t.env().cards().byId("100955").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101034").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101043").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101085").isBurnOption()).isTrue();
        assertThat(Boolean.parseBoolean(t.env().cards().byId("101029").get(Attributes.ONCE_PER_GAME))).isTrue();
        assertThat(t.env().cards().byId("100889").get(Card.SECT)).contains("SABBAT");
        assertThat(t.env().cards().byId("100988").get(Card.SECT)).contains("SABBAT");
    }

    @Test
    void hatchlingHourglassOfTheMindAndIllusoryResourcesWorkEndToEnd() {
        // 1. Hatchling (100892): creates 1-cap non-unique Gargoyle with [vis], 1 blood, cannot act this turn,
        // once-per-game unlock burn 1 blood -> [FLIGHT].
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView garg = t1.spawnVampire(t1.alice(), VAMP_GARGOYLE_7, 6);
        CardView hatch1 = t1.spawnHandCard(t1.alice(), "100892");
        CardView hatch2 = t1.spawnHandCard(t1.alice(), "100892");
        t1.enterMinionPhase(t1.alice());

        t1.playCardAction(t1.alice(), hatch1, 0, garg);
        t1.resolveCurrentActionUnblocked();
        assertThat(hatch1.region()).isEqualTo(Region.READY);
        assertThat(hatch1.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(hatch1.optionalInteger(Attributes.CAPACITY, 0)).isEqualTo(1);
        assertThat(hatch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(hatch1.enumValue(Disciplines.VISCERATIKA, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        // Cannot act this turn
        assertThat(usableActionIds(hatch1)).doesNotContain(StandardGameActions.BLEED);

        // Non-unique [LSJ 20100221]: a second Hatchling enters without contesting
        garg.set(Attributes.LOCKED, false);
        t1.playCardAction(t1.alice(), hatch2, 0, garg);
        t1.resolveCurrentActionUnblocked();
        assertThat(hatch2.region()).isEqualTo(Region.READY);
        assertThat(hatch1.isContested()).isFalse();
        assertThat(hatch2.isContested()).isFalse();

        // Unlock phase: burn 1 blood to gain Flight once per game
        t1.enterUnlockPhase(t1.alice());
        assertThat(usableActionIds(hatch1)).contains("100892:gain_flight");
        t1.playAction(t1.alice(), "100892:gain_flight", hatch1, hatch1);
        assertThat(hatch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(hatch1.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        hatch1.set(Attributes.BLOOD, 1);
        assertThat(usableActionIds(hatch1)).doesNotContain("100892:gain_flight");

        // 2. Hourglass of the Mind (100941): [tem] draw 4 without premature discard-down + put 4 on top + unlock;
        // [TEM] attach + unlock burn 2 blood -> counter -> dynamic +1 hand size.
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView temVamp = t2.spawnVampire(t2.alice(), VAMP_TEM_POT_8, 6);
        for (int i = 0; i < 6; i++) {
            t2.spawnLibraryCard(t2.alice(), EQUIP_BASEBALL_BAT);
        }
        CardView h1 = t2.spawnHandCard(t2.alice(), "100941");
        CardView h2 = t2.spawnHandCard(t2.alice(), "100941");
        for (int i = 0; i < 5; i++) {
            t2.spawnHandCard(t2.alice(), EQUIP_BASEBALL_BAT);
        }
        t2.enterMinionPhase(t2.alice());

        // Mode index 1 = [tem]
        t2.playCardAction(t2.alice(), h1, 1, temVamp);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.game().view().currentGameAction()).isPresent();
        assertThat(t2.game().view().currentGameAction().get().definition().id()).isEqualTo("100941:put_back_top");
        assertThat(temVamp.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        List<CardView> handNow = t2.alice().hand().stream()
                .filter(c -> !c.id().equals(h2.id()))
                .toList();
        assertThat(handNow.size()).isGreaterThanOrEqualTo(4);
        String topFourCsv = handNow.stream().limit(4).map(v -> v.id().toString())
                .collect(Collectors.joining(","));
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, topFourCsv);
        assertThat(t2.alice().library().getFirst().id()).isEqualTo(handNow.getFirst().id());

        // Mode index 2 = [TEM] attach, then unlock burn 2 blood -> +1 counter -> +1 hand size
        int baseHandSize = t2.alice().handSize();
        temVamp.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t2.playCardAction(t2.alice(), h2, 2, temVamp);
        t2.resolveCurrentActionUnblocked();
        assertThat(h2.region()).isEqualTo(Region.IN_PLAY);
        t2.enterUnlockPhase(t2.alice());
        assertThat(usableActionIds(temVamp)).contains("100941:add_counter");
        t2.playAction(t2.alice(), "100941:add_counter", temVamp, h2);
        assertThat(h2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(t2.alice().handSize()).isEqualTo(baseHandSize + 1);

        // 3. Illusory Resources (100955): [CHI] 2 counters, unlock move blood -> 3 counters, reduce bleed by 1
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView chiVamp = t3.spawnVampire(t3.alice(), VAMP_CHI_SUP_8, 6);
        CardView bobBleeder = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 5);
        CardView illusory = t3.spawnHandCard(t3.alice(), "100955");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), illusory, 1, chiVamp);
        t3.resolveCurrentActionUnblocked();
        assertThat(illusory.region()).isEqualTo(Region.IN_PLAY);
        assertThat(illusory.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        t3.enterUnlockPhase(t3.alice());
        t3.playAction(t3.alice(), "100955:add_counter", t3.alice(), illusory,
                Arg.of(Attributes.TARGET_MINION, chiVamp.id()));
        assertThat(illusory.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Bob bleeds Alice for 1 -> Alice burns 1 counter to reduce bleed to 0
        int alicePoolBefore = t3.alice().pool();
        t3.enterMinionPhase(t3.bob());
        t3.declareBleed(t3.bob(), bobBleeder);
        t3.passActionImpulse(t3.bob());
        assertThat(usableActionIds(t3.alice())).contains("100955:reduce_bleed");
        t3.playAction(t3.alice(), "100955:reduce_bleed", t3.alice(), illusory,
                Arg.of(Attributes.AMOUNT, "1"));
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.alice().pool()).isEqualTo(alicePoolBefore);
        assertThat(illusory.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
    }

    @Test
    void imperialDecreeInquisitionAndJudgmentDeathToTheBrujahWorkEndToEnd() {
        // 4. Imperial Decree (100961)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView justicar = t1.spawnVampire(t1.alice(), VAMP_JUSTICAR_10, 6);
        CardView sabbatVamp = t1.spawnVampire(t1.bob(), VAMP_NOS_ANTI_4, 4);
        CardView decree = t1.spawnHandCard(t1.alice(), "100961");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), decree, 0, justicar);
        t1.resolveCurrentActionUnblocked();
        assertThat(decree.region()).isEqualTo(Region.IN_PLAY);
        justicar.set(Attributes.LOCKED, false);
        assertThat(usableActionIds(justicar)).contains("100961:enter_combat", "100961:burn");

        // Non-Camarilla burning Imperial Decree gets -1 stealth
        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "100961:burn", sabbatVamp, decree);
        assertThat(t1.currentAction().stealth()).isEqualTo(-1);
        t1.resolveCurrentActionUnblocked();
        assertThat(decree.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Inquisition (100988): multi-target Bishops (ready + torpor), removes titles & inflicts 2 unpreventable damage
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView sabbatActor = t2.spawnVampire(t2.alice(), VAMP_SABBAT_10, 6);
        CardView bobBishop = t2.spawnVampire(t2.bob(), VAMP_BISHOP_1, 4);
        CardView carolBishop = t2.spawnTorporVampire(t2.carol(), VAMP_BISHOP_2, 4);
        CardView inq = t2.spawnHandCard(t2.alice(), "100988");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), inq, 0, sabbatActor,
                Arg.of(Attributes.TARGET_MINIONS, bobBishop.id() + "," + carolBishop.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(bobBishop.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(bobBishop.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(carolBishop.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(carolBishop.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 6. Judgment: Death to the Brujah! (101029): oncePerGame, rush Brujah, burn Brujah to burn
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView prince = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        CardView brujah = t3.spawnVampire(t3.bob(), VAMP_BRUJAH_11, 6);
        CardView j1 = t3.spawnHandCard(t3.alice(), "101029");
        CardView j2 = t3.spawnHandCard(t3.alice(), "101029");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), j1, 0, prince);
        t3.resolveCurrentActionUnblocked();
        assertThat(j1.region()).isEqualTo(Region.IN_PLAY);
        prince.set(Attributes.LOCKED, false);
        assertThat(t3.usableActions(j2, prince)).isEmpty();
        assertThat(usableActionIds(prince)).contains("101029:enter_combat");

        // Bob burns controlled Brujah during Bob's minion phase to burn Judgment
        t3.enterMinionPhase(t3.bob());
        assertThat(usableActionIds(t3.bob())).contains("101029:burn");
        t3.playAction(t3.bob(), "101029:burn", t3.bob(), j1, Arg.of(Attributes.TARGET_MINION, brujah.id()));
        assertThat(brujah.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(j1.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void khazarsDiaryKissOfLachesisAndLeechWorkEndToEnd() {
        // 7. Khazar's Diary (Endless Night) (101046)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView giovanni = t1.spawnVampire(t1.alice(), VAMP_GIOVANNI_NO_NEC, 3);
        CardView victim = t1.spawnVampire(t1.bob(), VAMP_SMALL_3, 1);
        CardView diary1 = t1.spawnHandCard(t1.alice(), "101046");
        CardView diary2 = t1.spawnHandCard(t1.alice(), "101046");
        t1.enterMinionPhase(t1.alice());

        t1.playCardAction(t1.alice(), diary1, 0, giovanni);
        t1.resolveCurrentActionUnblocked();
        assertThat(diary1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(diary1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);

        // Play Diary 2 mode 1 ("Add 1 Counter to a Diary in Play")
        giovanni.set(Attributes.LOCKED, false);
        t1.playCardAction(t1.alice(), diary2, 1, giovanni, Arg.of(Attributes.TARGET_CARD, diary1.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(diary1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Burn a unique in-play vampire -> adds 1 counter
        StandardGameActions.burnPermanentToAshHeap(t1.game(), victim);
        assertThat(diary1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // At 7 counters: Almodo Giovanni gets [NEC] and can raise victim as wraith ally
        diary1.set(Attributes.COUNTERS, 7);
        assertThat(CardRequirements.vampireWithSuperior("nec").test(t1.game(), giovanni)).isTrue();
        giovanni.set(Attributes.LOCKED, false);
        assertThat(usableActionIds(giovanni)).contains("101046:recruit_wraith");
        t1.playAction(t1.alice(), "101046:recruit_wraith", giovanni, diary1,
                Arg.of(Attributes.TARGET_CARD, victim.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(victim.region()).isEqualTo(Region.READY);
        assertThat(victim.optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)).isTrue();
        assertThat(victim.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(CardRequirements.isAlly().test(t1.game(), victim)).isTrue();
        // [LSJ 20080426]: wraith can act immediately on the turn it enters play
        assertThat(usableActionIds(victim)).contains(StandardGameActions.BLEED);

        // 8. Kiss of Lachesis (101061): [TEM] undirected equip non-unique equipment from own ash heap at floor(cost/2)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView temVamp = t2.spawnVampire(t2.alice(), VAMP_TEM_POT_8, 6);
        CardView magnum = t2.spawnAshHeapCard(t2.alice(), EQUIP_MAGNUM); // cost 2 pool -> half = 1 pool
        CardView kiss = t2.spawnHandCard(t2.alice(), "101061");
        int poolBefore = t2.alice().pool();
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), kiss, 2, temVamp, Arg.of(Attributes.TARGET_CARD, magnum.id()));
        assertThat(t2.currentAction().isDirected()).isFalse();
        t2.resolveCurrentActionUnblocked();
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magnum.attachedToId()).contains(temVamp.id());
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 1);

        // 9. Leech (101083): usable by Imbued, steals 1 blood -> +1 uncapped life, unlocks, burns Conviction,
        // grants [pot] play-as-vampire until next unlock
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView imbued = t3.spawnVampire(t3.alice(), IMBUED_DEF_3, 3);
        imbued.set(Attributes.LIFE, 3);
        CardView conv = t3.attachInPlayCard(t3.alice(), imbued, CONVICTION_CARD);
        CardView bobVamp = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 4);
        CardView leech = t3.spawnHandCard(t3.alice(), "101083");
        CardView horseshoes = t3.spawnHandCard(t3.alice(), ACTION_HORSESHOES);
        t3.enterMinionPhase(t3.alice());
        assertThat(t3.usableActions(leech, imbued)).hasSize(1);
        t3.playCardAction(t3.alice(), leech, 0, imbued, Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(imbued.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(imbued.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(conv.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(imbued.optionalBoolean(Attributes.LEECH_POTENCE_UNTIL_UNLOCK, false)).isTrue();
        assertThat(t3.usableActions(horseshoes, imbued)).hasSize(1); // inferior [pot] only
    }

    @Test
    void legionLifelessTonguesAndLockWorkEndToEnd() {
        // 10. Legion (101092): attach to cap > 7, create non-unique 1-cap fledgling from Master: Discipline
        // and from Agent of Power (100025) [LSJ 20071001-1], discard rest of hand, lock out fledgling when creator in torpor
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView elder = t1.spawnVampire(t1.alice(), VAMP_TEM_POT_8, 6);
        CardView legion = t1.spawnHandCard(t1.alice(), "101092");
        CardView potMaster = t1.spawnHandCard(t1.alice(), MASTER_DISC_POT);
        CardView extraHand = t1.spawnHandCard(t1.alice(), EQUIP_BASEBALL_BAT);
        CardView aopAsh = t1.spawnAshHeapCard(t1.alice(), MASTER_AGENT_OF_POWER);
        t1.enterMinionPhase(t1.alice());

        t1.playCardAction(t1.alice(), legion, 0, elder);
        t1.resolveCurrentActionUnblocked();
        assertThat(legion.attachedToId()).contains(elder.id());
        elder.set(Attributes.LOCKED, false);

        // Create fledgling from Potence in hand -> discards rest of hand
        t1.playAction(t1.alice(), "101092:create_fledgling", elder, legion,
                Arg.of(Attributes.TARGET_CARD, potMaster.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(potMaster.region()).isEqualTo(Region.READY);
        assertThat(potMaster.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(potMaster.enumValue(Disciplines.POTENCE, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(extraHand.region()).isEqualTo(Region.ASH_HEAP);

        // Creator in torpor -> fledgling cannot act
        elder.moveTo(Region.TORPOR);
        assertThat(usableActionIds(potMaster)).doesNotContain(StandardGameActions.BLEED);
        elder.moveTo(Region.READY);
        elder.set(Attributes.LOCKED, false);
        assertThat(usableActionIds(potMaster)).contains(StandardGameActions.BLEED);

        // [LSJ 20071001-1]: Agent of Power from ash heap has no disciplines & does not contest
        potMaster.set(Attributes.BLOOD, 1); // satisfy mandatory hunt for 0-blood fledgling
        elder.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t1.playAction(t1.alice(), "101092:create_fledgling", elder, legion,
                Arg.of(Attributes.TARGET_CARD, aopAsh.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(aopAsh.region()).isEqualTo(Region.READY);
        assertThat(aopAsh.isContested()).isFalse();
        assertThat(aopAsh.enumValue(Disciplines.POTENCE, DisciplineLevel.class, null).value()).isNull();

        // 11. Lifeless Tongues (101105): removes vampire from opponent's ash heap, puts under opponent's control,
        // [NEC] lets acting controller peek during any unlock phase, any minion burns at +1 stealth
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView necVamp = t2.spawnVampire(t2.alice(), VAMP_NEC_SUP_6, 5);
        CardView bobAshVamp = t2.spawnAshHeapCard(t2.bob(), VAMP_SMALL_3);
        CardView bobHandCard = t2.spawnHandCard(t2.bob(), EQUIP_BASEBALL_BAT);
        CardView bobMinion = t2.spawnVampire(t2.bob(), VAMP_MEDIUM_5, 4);
        CardView tongues = t2.spawnHandCard(t2.alice(), "101105");
        t2.enterMinionPhase(t2.alice());

        t2.playCardAction(t2.alice(), tongues, 1, necVamp, Arg.of(Attributes.TARGET_CARD, bobAshVamp.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(bobAshVamp.region()).isEqualTo(Region.REMOVED);
        assertThat(tongues.region()).isEqualTo(Region.IN_PLAY);
        assertThat(tongues.controllerId()).isEqualTo(t2.bob().id());

        // Bob's unlock phase: Alice can peek at Bob's hand with [NEC]
        t2.enterUnlockPhase(t2.bob());
        assertThat(usableActionIds(t2.alice())).contains("101105:peek");
        t2.playAction(t2.alice(), "101105:peek", t2.alice(), tongues);
        assertThat(bobHandCard.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t2.alice().id());

        // Bob burns Lifeless Tongues as +1 stealth action
        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.bob(), "101105:burn", bobMinion, tongues);
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        assertThat(tongues.region()).isEqualTo(Region.ASH_HEAP);

        // 12. Lock (101118): directed 0-stealth on enemy vampire, monster burns 1 blood on action attempt,
        // host burns Lock as undirected action
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView imbued = t3.spawnVampire(t3.alice(), IMBUED_DEF_3, 3);
        imbued.set(Attributes.LIFE, 3);
        CardView bobVamp = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 5);
        CardView lock = t3.spawnHandCard(t3.alice(), "101118");
        t3.enterMinionPhase(t3.alice());

        t3.playCardAction(t3.alice(), lock, 0, imbued, Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        assertThat(t3.currentAction().isDirected()).isTrue();
        assertThat(t3.currentAction().stealth()).isEqualTo(0);
        t3.resolveCurrentActionUnblocked();
        assertThat(lock.attachedToId()).contains(bobVamp.id());

        // Bob's vampire (monster) attempts to burn Lock -> burns 1 blood on action attempt & burns Lock
        t3.enterMinionPhase(t3.bob());
        t3.playAction(t3.bob(), "101118:burn", bobVamp, lock);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        t3.resolveCurrentActionUnblocked();
        assertThat(lock.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void lokisGiftLordOfSerenityAndLunaticEruptionWorkEndToEnd() {
        // 13. Loki's Gift (101119): [PRO] special hunt burns 1 blood from target & attaches
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView proVamp = t1.spawnVampire(t1.alice(), VAMP_PRO_SUP_8, 4);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_MEDIUM_5, 5);
        CardView loki = t1.spawnHandCard(t1.alice(), "101119");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), loki, 1, proVamp, Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(loki.attachedToId()).contains(proVamp.id());
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(proVamp.optionalInteger(Attributes.BLOOD, 0)).isGreaterThan(4);

        // 14. Lord of Serenity (101123): [for] rescues 2 torpor vampires with 0 rescue blood cost
        // and vampires ignore blocking restrictions; [OBE] attaches & unlock gains 2 blood
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView obeForVamp = t2.spawnVampire(t2.alice(), VAMP_OBE_FOR_6, 6);
        CardView torp1 = t2.spawnTorporVampire(t2.alice(), VAMP_SMALL_3, 0);
        CardView torp2 = t2.spawnTorporVampire(t2.alice(), VAMP_MEDIUM_5, 0);
        CardView los1 = t2.spawnHandCard(t2.alice(), "101123");
        CardView los2 = t2.spawnHandCard(t2.alice(), "101123");
        t2.enterMinionPhase(t2.alice());

        t2.playCardAction(t2.alice(), los1, 0, obeForVamp,
                Arg.of(Attributes.TARGET_MINIONS, torp1.id() + "," + torp2.id()));
        assertThat(t2.currentAction().definition().vampiresIgnoreBlockingRestrictions()).isTrue();
        t2.resolveCurrentActionUnblocked();
        assertThat(torp1.region()).isEqualTo(Region.READY);
        assertThat(torp2.region()).isEqualTo(Region.READY);
        // [ANK 20181017]: only 3 blood card cost paid, 0 rescue blood cost
        assertThat(obeForVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // [OBE] attach & unlock phase gain 2 blood
        obeForVamp.set(Attributes.BLOOD, 4);
        obeForVamp.set(Attributes.LOCKED, false);
        t2.playCardAction(t2.alice(), los2, 2, obeForVamp);
        t2.resolveCurrentActionUnblocked();
        assertThat(los2.attachedToId()).contains(obeForVamp.id());
        assertThat(obeForVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        t2.enterUnlockPhase(t2.alice());
        assertThat(usableActionIds(obeForVamp)).contains("101123:unlock_gain_blood");
        t2.playAction(t2.alice(), "101123:unlock_gain_blood", obeForVamp, los2);
        assertThat(obeForVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 15. Lunatic Eruption (101132): mandatory prey enter-combat [LSJ 20001127],
        // 2 copies deadlocks non-hunt actions [LSJ 20041103], [DEM] burn inflicts 1 unpreventable damage
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView demVamp = t3.spawnVampire(t3.alice(), VAMP_DEM_SUP_7, 6);
        CardView bobVamp3 = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 5);
        CardView le1 = t3.spawnHandCard(t3.alice(), "101132");
        CardView le2 = t3.spawnHandCard(t3.alice(), "101132");
        t3.enterMinionPhase(t3.alice());

        t3.playCardAction(t3.alice(), le1, 1, demVamp, Arg.of(Attributes.TARGET_MINION, bobVamp3.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(le1.attachedToId()).contains(bobVamp3.id());

        // On Bob's turn, Bob's vampire must enter combat with prey (Alice's minion) before bleeding
        t3.enterMinionPhase(t3.bob());
        assertThat(usableActionIds(bobVamp3)).contains("101132:enter_combat");
        assertThat(usableActionIds(bobVamp3)).doesNotContain(StandardGameActions.BLEED);

        // With 2 copies attached, Bob's vampire is deadlocked from non-hunt actions [LSJ 20041103]
        le2.moveTo(Region.IN_PLAY);
        bobVamp3.attachView(le2);
        t3.game().reconcile();
        assertThat(usableActionIds(bobVamp3)).doesNotContain("101132:enter_combat", StandardGameActions.BLEED);
        assertThat(usableActionIds(bobVamp3)).contains(StandardGameActions.HUNT);

        // Alice burns [DEM] Lunatic Eruption -> takes 1 unpreventable environmental damage
        le2.moveTo(Region.ASH_HEAP);
        demVamp.set(Attributes.LOCKED, false);
        t3.enterMinionPhase(t3.alice());
        int demBloodBefore = demVamp.optionalInteger(Attributes.BLOOD, 0);
        t3.playAction(t3.alice(), "101132:burn", demVamp, le1);
        t3.resolveCurrentActionUnblocked();
        assertThat(le1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(demVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(demBloodBefore - 1);
    }

    @Test
    void remediatedDefectiveShard4CardsBehaveAccurately() {
        // Harmony (100888): directed specifically at prey (TARGET_PLAYER set to prey)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView doc = t1.spawnVampire(t1.alice(), VAMP_DOC_2, 2);
        CardView choir = t1.spawnInPlayCard(t1.alice(), CHOIR_CARD);
        CardView harm = t1.spawnHandCard(t1.alice(), "100888");
        int bobPoolBefore = t1.bob().pool();
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), harm, 0, doc);
        assertThat(t1.currentAction().targetPlayerId()).contains(t1.bob().id());
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(choir.region()).isEqualTo(Region.ASH_HEAP);

        // Harvest Rites (100889): +1 hunt blood once per turn via passive huntDelta + HUNT_RESOLVED
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView sabbat = t2.spawnVampire(t2.alice(), VAMP_SABBAT_10, 4);
        CardView hr = t2.spawnHandCard(t2.alice(), "100889");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), hr, 0, sabbat);
        t2.resolveCurrentActionUnblocked();
        assertThat(hr.attachedToId()).contains(sabbat.id());
        sabbat.set(Attributes.LOCKED, false);
        int bloodBeforeHunt = sabbat.optionalInteger(Attributes.BLOOD, 0);
        t2.playAction(t2.alice(), StandardGameActions.HUNT, sabbat, sabbat);
        t2.resolveCurrentActionUnblocked();
        assertThat(sabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeHunt + 2);
        // Second hunt same turn gets only +1 (base hunt), NOT +2
        sabbat.set(Attributes.LOCKED, false);
        sabbat.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t2.playAction(t2.alice(), StandardGameActions.HUNT, sabbat, sabbat);
        t2.resolveCurrentActionUnblocked();
        assertThat(sabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeHunt + 3);

        // Haunt (100893): [nec] attach to own location & burn to fail action directed at that location
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView necVamp = t3.spawnVampire(t3.alice(), VAMP_NEC_SUP_6, 5);
        CardView bobNec = t3.spawnVampire(t3.bob(), VAMP_NEC_SUP_6, 5);
        CardView loc = t3.spawnInPlayCard(t3.alice(), MASTER_HACKERSPACE);
        CardView haunt1 = t3.spawnHandCard(t3.alice(), "100893");
        CardView haunt2 = t3.spawnHandCard(t3.bob(), "100893");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), haunt1, 0, necVamp, Arg.of(Attributes.TARGET_CARD, loc.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(haunt1.attachedToId()).contains(loc.id());

        // Bob tries to burn Alice's location with Haunt [NEC] -> Alice burns Haunt [nec] in SELECT_BLOCKERS to fail it
        t3.enterMinionPhase(t3.bob());
        t3.playCardAction(t3.bob(), haunt2, 1, bobNec, Arg.of(Attributes.TARGET_CARD, loc.id()));
        t3.passActionImpulse(t3.bob());
        assertThat(usableActionIds(t3.alice())).contains("100893:fail_action");
        t3.playAction(t3.alice(), "100893:fail_action", t3.alice(), haunt1);
        assertThat(haunt1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc.region()).isEqualTo(Region.IN_PLAY);

        // Hidden Pathways (100917): max 1 per Methuselah, bleed gets 0 stealth
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView obfVamp = t4.spawnVampire(t4.alice(), VAMP_SER_SUP_6, 5);
        CardView hp = t4.spawnHandCard(t4.alice(), "100917");
        CardView hp2 = t4.spawnHandCard(t4.alice(), "100917");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), hp, 0, obfVamp);
        t4.resolveCurrentActionUnblocked();
        assertThat(hp.region()).isEqualTo(Region.IN_PLAY);
        obfVamp.set(Attributes.LOCKED, false);
        assertThat(t4.usableActions(hp2, obfVamp)).isEmpty();
        t4.declareBleed(t4.alice(), obfVamp);
        assertThat(t4.currentAction().stealth()).isEqualTo(0);
        t4.resolveCurrentActionUnblocked();

        // Kaymakli Barrier (101034): cannot block undirected actions + directed actions cost +1 blood
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView elder = t5.spawnVampire(t5.alice(), VAMP_SABBAT_10, 6);
        CardView younger = t5.spawnVampire(t5.bob(), VAMP_MEDIUM_5, 5);
        CardView kb = t5.spawnHandCard(t5.alice(), "101034");
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), kb, 0, elder, Arg.of(Attributes.TARGET_MINION, younger.id()));
        t5.resolveCurrentActionUnblocked();
        assertThat(kb.attachedToId()).contains(younger.id());
        // Alice hunts (undirected) -> younger cannot block
        elder.set(Attributes.LOCKED, false);
        t5.playAction(t5.alice(), StandardGameActions.HUNT, elder, elder);
        t5.passActionImpulse(t5.alice());
        assertThat(t5.currentAction().isBlockingForbidden(younger)).isTrue();
        t5.resolveCurrentActionUnblocked();

        // Bob's younger bleeds (directed) -> pays +1 blood surcharge
        t5.enterMinionPhase(t5.bob());
        int yBloodBefore = younger.optionalInteger(Attributes.BLOOD, 0);
        t5.declareBleed(t5.bob(), younger);
        t5.resolveCurrentActionUnblocked();
        assertThat(younger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(yBloodBefore - 1);

        // Jar the Soul (101021): can target an already-locked minion & sends Imbued to INCAPACITATED on 0 life
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView necActor = t6.spawnVampire(t6.alice(), VAMP_NEC_SUP_6, 5);
        CardView bobImbued = t6.spawnVampire(t6.bob(), IMBUED_DEF_3, 1);
        bobImbued.set(Attributes.LIFE, 1);
        bobImbued.set(Attributes.LOCKED, true);
        CardView jar2 = t6.spawnHandCard(t6.alice(), "101021");
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), jar2, 1, necActor, Arg.of(Attributes.TARGET_MINION, bobImbued.id()));
        t6.resolveCurrentActionUnblocked();
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);
    }
}
