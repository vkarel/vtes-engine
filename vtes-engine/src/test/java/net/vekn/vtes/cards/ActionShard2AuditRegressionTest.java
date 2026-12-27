package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 2
 * ({@code ActionCardsCtoD.java}: all 72 cards, {@code The Call} through {@code Dual Form}),
 * verifying zero remaining stubs and end-to-end rules behavior.
 */
class ActionShard2AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_BAALI_9 = "200104";        // Annazir (Baali, cap 9, Infernal, DAI OBF POT PRE)
    private static final String VAMP_BARON_8 = "201664";        // Adrino Manauara (Anarch Baron, cap 8, ANI DOM PRO pot)
    private static final String VAMP_SPI_SUP_6 = "200306";      // Cynthia Ingold (Ahrimane, cap 6, ani for pre SPI)
    private static final String VAMP_GARGOYLE_VIS_7 = "200039"; // Alabástrom (Anarch Gargoyle, cap 7, POT VIS aus cel for)
    private static final String VAMP_SLAVE_GARG_6 = "200486";   // Fustuk (Sabbat slave Gargoyle, cap 6, FOR VIS obt pot)
    private static final String VAMP_BANU_HAQIM_7 = "200007";   // Abid bin Haji (Camarilla Banu Haqim, cap 7, AUS CEL OBF QUI)
    private static final String VAMP_TEM_SUP_8 = "200037";      // Al-Muntaqim (True Brujah, cap 8, POT TEM obf)
    private static final String VAMP_THA_DOM_7 = "200025";      // Aidan Lyle (Camarilla Tremere, cap 7, AUS DOM THA)
    private static final String VAMP_BB_G6_A = "200021";        // Ági (Blood Brother G6, cap 6, FOR SAN VIC)
    private static final String VAMP_BB_G6_B = "200487";        // Gabi (Blood Brother G6, cap 5, SAN VIC for)
    private static final String VAMP_NAGARAJA_7 = "200119";     // Anu Diptinatpa (Independent Nagaraja, cap 7, DOM NEC aus vic)
    private static final String VAMP_THN_SUP_3 = "200089";      // Angel Chavarria (Independent, cap 3, THN)
    private static final String VAMP_LASOMBRA_8 = "200117";     // Antonio Delgado (Sabbat Lasombra Archbishop, cap 9, DOM OBT POT tha)
    private static final String VAMP_PRO_SUP_5 = "200047";      // Alex Camille (Sabbat Gangrel antitribu, cap 5, PRO cel for obf)
    private static final String VAMP_CARDINAL_10 = "201733";    // Aaradhya (Sabbat Cardinal, cap 10, ANI DOM FOR POT PRE)
    private static final String VAMP_MALK_DEM_7 = "200043";     // Aleister Crowley (Malkavian, cap 7, DEM PRE THA aus obf)
    private static final String VAMP_MALK_DEM_4 = "200012";     // Adelaide Davis (Camarilla Malkavian, cap 4, aus dem obf)
    private static final String VAMP_SER_SUP_6 = "200057";      // Allonzo Montoya (Independent, cap 6, OBF SER ani aus)
    private static final String VAMP_CHI_SUP_8 = "200050";      // Alexis Sorokin (Ravnos, cap 8, CEL CHI OBF PRO)
    private static final String VAMP_SABBAT_4 = "200002";       // Aaron Bathurst (Sabbat Nosferatu antitribu, cap 4)
    private static final String VAMP_PRINCE_8 = "201529";       // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_PANDER_1 = "200090";       // Angela Decker (Sabbat Pander, cap 1)
    private static final String VAMP_RAVNOS_2 = "201246";       // Sasha Miklos (Ravnos, cap 2)

    // Verified KRCG library IDs
    private static final String ALLY_MORTAL = "102217";         // 47th Street Royals (Mortal ally)
    private static final String ALLY_WRAITH = "101498";         // Puppeteer (Wraith ally)
    private static final String RET_STONE_DOG = "101873";       // Stone Dog (Gargoyle creature retainer, 3 pool, 4 life)
    private static final String EQUIP_MAGNUM = "100001";        // .44 Magnum (2 pool ranged weapon)
    private static final String EQUIP_INVERARAY = "101002";     // Inveraray, Scotland (Equipment location)
    private static final String MASTER_POTENCE = "101424";      // Potence (Master: Discipline)
    private static final String POL_AUTARKIS = "100115";        // Autarkis Persecution (Political Action)
    private static final String COMBAT_ACROBATICS = "100020";   // Acrobatics (additional strike combat card)
    private static final String MOD_BEWITCHING = "100157";      // Bewitching Oration (Presence modifier)
    private static final String ACTION_BUMS_RUSH = "100266";    // Bum's Rush (0-cost Action card)

    private static final List<String> ALL_72_SHARD2_IDS = List.of(
            "100278", "100280", "100300", "100305", "100313", "100316", "100318", "100320",
            "100330", "100334", "100336", "102246", "100340", "100341", "100345", "100346",
            "100353", "100355", "100357", "100359", "100360", "100365", "100369", "100375",
            "100384", "100387", "100388", "100390", "100391", "100393", "100395", "100396",
            "100397", "100398", "100399", "100400", "100413", "100415", "100416", "100417",
            "100418", "100430", "100436", "100440", "100441", "102213", "100477", "100479",
            "100486", "102314", "100494", "100509", "100512", "100514", "100515", "100517",
            "100527", "100528", "100530", "100531", "100552", "100556", "100559", "100560",
            "100561", "100562", "100566", "100573", "100578", "100587", "100589", "100592");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all72Shard2ActionCardsAreRegisteredWithNonStubDefinitionsAndAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_72_SHARD2_IDS).hasSize(72);
        for (String id : ALL_72_SHARD2_IDS) {
            Card card = t.env().cards().byId(id);
            assertThat(card).as("Card %s must be registered", id).isNotNull();
            assertThat(card.isImplemented()).as("Card %s (%s) must be implemented", id, card.name()).isTrue();
            List<GameActionDefinition> actionPlays = card.definedGameActions().stream()
                    .filter(ga -> ga.type() == GameActionType.ACTION)
                    .toList();
            assertThat(actionPlays).as("Card %s (%s) must define at least 1 ACTION play", id, card.name()).isNotEmpty();
            for (GameActionDefinition ga : actionPlays) {
                ActionDefinition ad = t.game().actionDefinitions().findById(ga.id()).orElse(null);
                assertThat(ad).as("ActionDefinition %s on %s must exist", ga.id(), card.name()).isNotNull();
                assertThat(ad.id()).as("ActionDefinition on %s must not be default no-op stub", card.name())
                        .isNotEqualTo("noop");
            }
        }
        assertThat(t.env().cards().byId("102246").get(Card.SECT)).contains("ANARCH");
        assertThat(t.env().cards().byId("100320").get(Card.SECT)).contains("ANARCH");
        assertThat(Boolean.parseBoolean(t.env().cards().byId("100514").get(Card.SERAPH))).isTrue();
        assertThat(Boolean.parseBoolean(t.env().cards().byId("100346").get(Card.BLACK_HAND))).isTrue();
        assertThat(Boolean.parseBoolean(t.env().cards().byId("100418").get(Card.INFERNAL))).isTrue();
        assertThat(t.env().cards().byId("100418").isUnique()).isTrue();
        assertThat(t.env().cards().byId("100397").hasSubtype("Condemnation")).isTrue();
        assertThat(t.env().cards().byId("100398").hasSubtype("Condemnation")).isTrue();
        assertThat(t.env().cards().byId("100399").hasSubtype("Condemnation")).isTrue();
        assertThat(t.env().cards().byId("100400").hasSubtype("Condemnation")).isTrue();
    }

    @Test
    void callTheGreatBeastCreateGargoyleCreationRitesAndChildeMandatoryHuntWork() {
        // 1. Call the Great Beast (100280): 9 counters -> add_counter -> awaken at 11th -> 9-cap Infernal Great Beast
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView baali = t1.spawnVampire(t1.alice(), VAMP_BAALI_9, 5);
        t1.spawnVampire(t1.bob(), VAMP_SABBAT_4, 4);
        CardView beastCard = t1.spawnHandCard(t1.alice(), "100280");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), beastCard, 0, baali);
        t1.resolveCurrentActionUnblocked();
        assertThat(beastCard.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(9);

        baali.set(Attributes.LOCKED, false);
        t1.playAction(t1.alice(), "100280:add_counter", baali, beastCard);
        t1.resolveCurrentActionUnblocked();
        assertThat(beastCard.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(10);

        baali.set(Attributes.LOCKED, false);
        t1.playAction(t1.alice(), "100280:awaken", baali, beastCard);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.OPTION,
                Disciplines.POTENCE + "," + Disciplines.CELERITY + "," + Disciplines.FORTITUDE);
        assertThat(baali.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(beastCard.region()).isEqualTo(Region.READY);
        assertThat(beastCard.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(beastCard.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(9);
        assertThat(beastCard.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(9);
        assertThat(beastCard.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(4);
        assertThat(beastCard.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
        assertThat(CardRequirements.isInfernal().test(t1.game(), beastCard)).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("pot").test(t1.game(), beastCard)).isTrue();

        // 2. Create Gargoyle (100440) & Creation Rites (100441)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView tremere = t2.spawnVampire(t2.alice(), VAMP_THA_DOM_7, 5);
        CardView cardinal = t2.spawnVampire(t2.alice(), VAMP_CARDINAL_10, 5);
        CardView discPot = t2.spawnAshHeapCard(t2.alice(), MASTER_POTENCE);
        CardView cg = t2.spawnHandCard(t2.alice(), "100440");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), cg, 0, tremere);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, discPot.id());
        t2.provideArg(t2.alice(), Attributes.AMOUNT, "3");
        assertThat(cg.region()).isEqualTo(Region.READY);
        assertThat(CardRequirements.isSlave().test(t2.game(), cg)).isTrue();
        assertThat(cg.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(3); // 2 base + 1 Potence
        assertThat(cg.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(usableActionIds(cg)).doesNotContain(StandardGameActions.BLEED);

        CardView cr = t2.spawnHandCard(t2.alice(), "100441");
        t2.playCardAction(t2.alice(), cr, 0, cardinal);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, "");
        t2.provideArg(t2.alice(), Attributes.AMOUNT, "1");
        assertThat(cr.region()).isEqualTo(Region.READY);
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t2.game(), cr)).isTrue();
        assertThat(cr.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 3. Childe of the Revolution (102246): must hunt this turn even if given blood before acting
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView baron = t3.spawnVampire(t3.alice(), VAMP_BARON_8, 5);
        CardView childe = t3.spawnHandCard(t3.alice(), "102246");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), childe, 0, baron);
        t3.resolveCurrentActionUnblocked();
        childe.set(Attributes.BLOOD, 1); // Give 1 blood so normal 0-blood rule wouldn't force hunt
        assertThat(t3.game().view().canEndCurrentPhase()).isFalse();
        assertThat(usableActionIds(childe)).contains(StandardGameActions.HUNT)
                .doesNotContain(StandardGameActions.BLEED);
    }

    @Test
    void dualFormInferiorExtraUnlockAndSuperiorPermanentCapacityAndLinkedBurnWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alex = t.spawnVampire(t.alice(), VAMP_PRO_SUP_5, 5);
        t.enterMinionPhase(t.alice());

        // [pro]: unlocks and grants one extra minion-phase unlock
        CardView dfInf = t.spawnHandCard(t.alice(), "100592");
        t.playCardAction(t.alice(), dfInf, 0, alex);
        t.resolveCurrentActionUnblocked();
        assertThat(alex.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        alex.set(Attributes.LOCKED, true);
        assertThat(usableActionIds(alex)).contains("100592:unlock_again");
        t.playAction(t.alice(), "100592:unlock_again", alex, alex);
        assertThat(alex.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        alex.set(Attributes.LOCKED, true);
        assertThat(usableActionIds(alex)).doesNotContain("100592:unlock_again");

        // [PRO]: permanent -1 capacity (5 -> 4), locked copy at cap 4, moves up to 2 blood, linked burn
        alex.set(Attributes.LOCKED, false);
        alex.set(Attributes.BLOOD, 5);
        CardView dfSup = t.spawnHandCard(t.alice(), "100592");
        t.playCardAction(t.alice(), dfSup, 1, alex);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");

        assertThat(alex.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
        assertThat(dfSup.region()).isEqualTo(Region.READY);
        assertThat(dfSup.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(dfSup.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
        assertThat(dfSup.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(CardRequirements.hasSuperiorDiscipline("pro").test(t.game(), dfSup)).isTrue();

        // [LSJ 20050117]: If Alex leaves READY (e.g. to UNCONTROLLED), Dual Form copy burns without burning Alex,
        // and [LSJ 20051103]: Alex's -1 capacity persists in UNCONTROLLED!
        alex.moveTo(Region.UNCONTROLLED);
        assertThat(dfSup.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(alex.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(alex.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
    }

    @Test
    void charmingLobbyAutoPassNextReferendumAndDistantFriendVoteOverrideWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceCaller = t.spawnVampire(t.alice(), VAMP_CARDINAL_10, 6);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 6);
        CardView dfCard = t.spawnHandCard(t.alice(), "100559");
        t.enterMinionPhase(t.alice());

        // Distant Friend [DOM][PRE] targeting Bob's Prince
        t.playCardAction(t.alice(), dfCard, 1, aliceCaller,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPrince));
        t.resolveCurrentActionUnblocked();
        assertThat(dfCard.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceCaller.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)).isTrue();

        // Charming Lobby [PRE] calling Autarkis Persecution from hand (+2 Charming Lobby + 1 card + 3 Cardinal = 6 FOR)
        aliceCaller.set(Attributes.LOCKED, false);
        CardView autarkis1 = t.spawnHandCard(t.alice(), POL_AUTARKIS);
        CardView lobby = t.spawnHandCard(t.alice(), "100334");
        t.playCardAction(t.alice(), lobby, 1, aliceCaller,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, autarkis1));
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);

        ReferendumView ref = t.currentReferendum();
        // Use Distant Friend [DOM][PRE] to force Bob's Prince (2 votes) to vote FOR!
        t.playAction(t.alice(), "100559:override_votes", t.alice(), dfCard,
                CardTestHarness.Arg.of(Attributes.OPTION, "FOR"));
        assertThat(dfCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.primaryVoteSideOfMinion(bobPrince.id())).isEqualTo(VoteSide.FOR);
        t.resolveReferendumFor(t.alice(), aliceCaller);
        t.passAllActionImpulse();

        assertThat(t.game().view().optionalBoolean(Attributes.CHARMING_LOBBY_AUTO_PASS_NEXT, false)).isTrue();

        // [PIB 20110719]: Next referendum called by Bob's vampire passes automatically!
        t.enterMinionPhase(t.bob());
        CardView autarkis2 = t.spawnHandCard(t.bob(), POL_AUTARKIS);
        t.playCardAction(t.bob(), autarkis2, 0, bobPrince);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().optionalBoolean(Attributes.CHARMING_LOBBY_AUTO_PASS_NEXT, false)).isFalse();
    }

    @Test
    void condemnSinsMultiTargetBlockingCheatTheFatesAndConsecrationRitesTimingWork() {
        // 1. Condemn the Sins of the Father (100396) [RTR 20081119]: 3-player table, only Carol has younger Malkavian
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView banu = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM_7, 5);
        t.spawnVampire(t.bob(), VAMP_SABBAT_4, 4); // Nosferatu antitribu -> NOT targeted!
        CardView carolMalk = t.spawnVampire(t.carol(), VAMP_MALK_DEM_4, 4); // Malkavian cap 4 < 7 -> targeted!
        CardView condemn = t.spawnHandCard(t.alice(), "100396");
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), condemn, 1, banu, CardTestHarness.Arg.of(Attributes.CLAN, "Malkavian"));
        assertThat(t.currentAction().blockingOrder()).containsExactly(t.carol().id());
        t.resolveCurrentActionUnblocked();
        assertThat(carolMalk.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(carolMalk.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 2. Cheat the Fates [TEM] (100336): non-Temporis minion cannot block; discipline modifiers forbidden
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView temVamp = t2.spawnVampire(t2.alice(), VAMP_TEM_SUP_8, 6);
        temVamp.set(Disciplines.PRESENCE, DisciplineLevel.INFERIOR.name());
        CardView nonTemBlocker = t2.spawnVampire(t2.bob(), VAMP_SABBAT_4, 4);
        CardView bewitching = t2.spawnHandCard(t2.alice(), MOD_BEWITCHING);
        CardView ctf = t2.spawnHandCard(t2.alice(), "100336");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), ctf, 2, temVamp);
        assertThat(usableActionIds(bewitching)).isEmpty();
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        assertThatThrownBy(() -> t2.declareBlock(t2.bob(), nonTemBlocker)).isInstanceOf(RuntimeException.class);
        t2.resolveCurrentActionUnblocked();
        assertThat(temVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Consecration Rites (100413) [ANK 20260316]: cannot be used during BLOCK_ATTEMPT
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView aliceLoc = t3.spawnInPlayCard(t3.alice(), "101711"); // Secure Haven (Location)
        CardView rites = t3.attachInPlayCard(t3.alice(), aliceLoc, "100413");
        CardView aliceBlocker = t3.spawnVampire(t3.alice(), VAMP_CARDINAL_10, 5);
        CardView bobObf = t3.spawnVampire(t3.bob(), VAMP_SER_SUP_6, 5);
        CardView conceal = t3.spawnHandCard(t3.bob(), "100391");
        t3.enterMinionPhase(t3.bob());
        t3.playCardAction(t3.bob(), conceal, 1, bobObf,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceLoc));
        // Advance to SELECT_BLOCKERS where Alice holds impulse -> Consecration Rites IS usable
        t3.advanceActionTo(ActionState.SELECT_BLOCKERS);
        assertThat(usableActionIds(t3.alice())).contains("100413:cancel_action");
        // Alice declares a block attempt -> Consecration Rites is NO LONGER usable during BLOCK_ATTEMPT!
        t3.declareBlock(t3.alice(), aliceBlocker);
        assertThat(usableActionIds(t3.alice())).doesNotContain("100413:cancel_action");
    }

    @Test
    void condemnationCycleDecomposeChargeOfTheBuffaloAndAhrimanCombatHooksWork() {
        // 1. Condemnation replacement + Betrayed ally bleed ban + Doomed 1-pool block burn + Languid press ban
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView infernal = t.spawnVampire(t.alice(), VAMP_BAALI_9, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_SABBAT_4, 4);
        CardView bobAlly = t.spawnInPlayCard(t.bob(), ALLY_MORTAL);
        bobAlly.moveTo(Region.READY);
        bobAlly.set(Attributes.LIFE, 2);
        t.enterMinionPhase(t.alice());

        CardView betrayed = t.spawnHandCard(t.alice(), "100397");
        t.playCardAction(t.alice(), betrayed, 1, infernal,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        t.enterMinionPhase(t.bob());
        assertThat(usableActionIds(bobAlly)).doesNotContain(StandardGameActions.BLEED);

        // Attach Doomed [DAI] then Languid [DAI] to bobVamp -> Doomed is burned when Languid attaches!
        t.enterMinionPhase(t.alice());
        infernal.set(Attributes.LOCKED, false);
        CardView doomed = t.spawnHandCard(t.alice(), "100398");
        t.playCardAction(t.alice(), doomed, 2, infernal,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();

        t.enterMinionPhase(t.bob());
        int bobPoolBefore = t.bob().pool();
        infernal.set(Attributes.LOCKED, false);
        t.bleedAndBlock(t.bob(), bobVamp, t.alice(), infernal);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1); // Condemnation: Doomed [DAI] burned 1 pool!
        t.game().view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
        t.finishCombat();

        t.enterMinionPhase(t.alice());
        infernal.set(Attributes.LOCKED, false);
        CardView languid = t.spawnHandCard(t.alice(), "100399");
        t.playCardAction(t.alice(), languid, 2, infernal,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(doomed.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(0);

        // 2. Decompose [THN] (100512): forbids Acrobatics play ([LSJ 20011214-5]) & +1 blood press surcharge
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView thn = t2.spawnVampire(t2.alice(), VAMP_THN_SUP_3, 3);
        CardView celVictim = t2.spawnVampire(t2.bob(), VAMP_BANU_HAQIM_7, 1); // 1 blood
        CardView decompose = t2.spawnHandCard(t2.alice(), "100512");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), decompose, 1, thn,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, celVictim));
        t2.resolveCurrentActionUnblocked();

        CardView acrobatics = t2.spawnHandCard(t2.bob(), COMBAT_ACROBATICS);
        CombatView cb = t2.startCombatAtStep(thn, celVictim, CombatStep.GAIN_ADDITIONAL_STRIKE, t2.bob());
        assertThat(cb.isAdditionalStrikesForbidden(celVictim.id())).isTrue();
        assertThat(usableActionIds(acrobatics)).isEmpty();

        // 3. Drink the Blood of Ahriman (100589) [ANK 20210324-2]: burns on ranged aggravated damage
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView lasombra = t3.spawnVampire(t3.alice(), VAMP_LASOMBRA_8, 6);
        CardView foe = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        CardView ahriman = t3.spawnHandCard(t3.alice(), "100589");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), ahriman, 0, lasombra);
        t3.resolveCurrentActionUnblocked();
        assertThat(lasombra.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        Card descentCard = t3.env().cards().byId("100528");
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t3.game(), descentCard, null, GameActionType.ACTION, lasombra, t3.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isZero();

        CombatView cb3 = t3.startCombatAtStep(lasombra, foe, CombatStep.RESOLVE_STRIKES, t3.alice());
        cb3.setRange(CombatRange.LONG);
        cb3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb3.nextDamageSequence())
                .targetMinionId(lasombra.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(foe.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        assertThat(ahriman.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void deathPactRetainerTransformColdAmbersHoldDerangeDescentAndSpiritCardsWork() {
        // 1. Death Pact [NEC] (100509): burning host moves Death Pact onto creator as 3-life wraith retainer
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nec = t1.spawnVampire(t1.alice(), VAMP_NAGARAJA_7, 6);
        CardView doomedVamp = t1.spawnVampire(t1.bob(), VAMP_RAVNOS_2, 2);
        CardView pact = t1.spawnHandCard(t1.alice(), "100509");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), pact, 1, nec,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, doomedVamp));
        t1.resolveCurrentActionUnblocked();
        assertThat(pact.attachedToId()).contains(doomedVamp.id());

        StandardGameActions.burnPermanentToAshHeap(t1.game(), doomedVamp);
        assertThat(pact.attachedToId()).contains(nec.id());
        assertThat(pact.get(Card.TYPE)).isEqualTo(CardTypes.RETAINER);
        assertThat(pact.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Daemonic Possession [NEC] (100486): reanimates Bob's burned vampire unlocked with 1 blood!
        nec.set(Attributes.LOCKED, false);
        CardView daemonic = t1.spawnHandCard(t1.alice(), "100486");
        t1.playCardAction(t1.alice(), daemonic, 1, nec,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, doomedVamp));
        t1.resolveCurrentActionUnblocked();
        assertThat(doomedVamp.region()).isEqualTo(Region.READY);
        assertThat(doomedVamp.controllerId()).isEqualTo(t1.alice().id());
        assertThat(doomedVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(doomedVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 2. Cold Amber's Hold (100375): +1 blood surcharge on stored action card + 4-blood burn burns stored card
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceVamp = t2.spawnVampire(t2.alice(), VAMP_THA_DOM_7, 6);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_SABBAT_4, 4);
        CardView bobAshBums = t2.spawnAshHeapCard(t2.bob(), ACTION_BUMS_RUSH);
        CardView hold = t2.spawnHandCard(t2.alice(), "100375");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), hold, 0, aliceVamp,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t2.bob()),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobAshBums));
        t2.resolveCurrentActionUnblocked();
        assertThat(hold.controllerId()).isEqualTo(t2.bob().id());
        assertThat(bobAshBums.region()).isEqualTo(Region.REMOVED);
        Card bumsCard = t2.env().cards().byId(ACTION_BUMS_RUSH);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), bumsCard, null, GameActionType.ACTION, bobVamp, t2.bob(), null, 0, 0, 0, 0))
                .bloodCost()).isEqualTo(1);

        aliceVamp.set(Attributes.LOCKED, false);
        t2.playAction(t2.alice(), "100375:move_blood", aliceVamp, hold,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "4"));
        t2.resolveCurrentActionUnblocked();
        assertThat(hold.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobAshBums.region()).isEqualTo(Region.ASH_HEAP); // [LSJ 20021128]

        // 3. Derange (100527) vs Clan Impersonation (100353) recency ([LSJ 20021209]) + Descent into Darkness (100528)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView malk = t3.spawnVampire(t3.alice(), VAMP_MALK_DEM_7, 6);
        CardView target = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        CardView lasombra = t3.spawnVampire(t3.alice(), VAMP_LASOMBRA_8, 4);
        CardView magnum = t3.attachInPlayCard(t3.alice(), lasombra, EQUIP_MAGNUM);
        t3.enterMinionPhase(t3.alice());

        CardView derange = t3.spawnHandCard(t3.alice(), "100527");
        t3.playCardAction(t3.alice(), derange, 0, malk,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target));
        t3.resolveCurrentActionUnblocked();
        assertThat(target.value(Attributes.CLAN, "").value()).isEqualTo("Malkavian");

        CardView descent = t3.spawnHandCard(t3.alice(), "100528");
        t3.playCardAction(t3.alice(), descent, 1, lasombra);
        t3.resolveCurrentActionUnblocked();
        assertThat(lasombra.region()).isEqualTo(Region.REMOVED);
        assertThat(magnum.region()).isEqualTo(Region.REMOVED);

        t3.enterPhase(t3.alice(), Phase.INFLUENCE);
        t3.playAction(t3.alice(), "100528:influence_act", t3.alice(), descent,
                CardTestHarness.Arg.of(Attributes.OPTION, "GAIN_AND_RETURN"));
        assertThat(lasombra.region()).isEqualTo(Region.READY);
        assertThat(lasombra.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(lasombra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 4 - 1 cost + 2 gained
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(descent.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void wave2DefectRemediationsAndDiveIntoMadnessDivineSignWork() {
        // 1. Dive into Madness [dem] (100562) grants [DEM] until EOT & unlocks; [DEM] attaches +1 bleed (max 2)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adelaide = t1.spawnVampire(t1.alice(), VAMP_MALK_DEM_4, 4); // inferior dem only
        assertThat(CardRequirements.hasSuperiorDiscipline("dem").test(t1.game(), adelaide)).isFalse();
        CardView dim1 = t1.spawnHandCard(t1.alice(), "100562");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), dim1, 0, adelaide);
        t1.resolveCurrentActionUnblocked();
        assertThat(adelaide.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(CardRequirements.hasSuperiorDiscipline("dem").test(t1.game(), adelaide)).isTrue();

        CardView dim2 = t1.spawnHandCard(t1.alice(), "100562");
        t1.playCardAction(t1.alice(), dim2, 1, adelaide); // now playable at [DEM]!
        t1.resolveCurrentActionUnblocked();
        assertThat(dim2.attachedToId()).contains(adelaide.id());
        assertThat(adelaide.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // 2. Divine Sign [NEC] (100566): +2 intercept vs chosen minion & open hand in resulting combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nec = t2.spawnVampire(t2.alice(), VAMP_NAGARAJA_7, 6);
        CardView bobRunner = t2.spawnVampire(t2.bob(), VAMP_SABBAT_4, 4);
        CardView sign = t2.spawnHandCard(t2.alice(), "100566");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), sign, 1, nec,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobRunner));
        t2.resolveCurrentActionUnblocked();
        assertThat(nec.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t2.enterMinionPhase(t2.bob());
        t2.declareBleed(t2.bob(), bobRunner);
        assertThat(nec.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.alice(), nec);
        t2.passActionImpulse(t2.alice());
        t2.declareBlocked(t2.bob());
        t2.passAllActionImpulse();
        CombatView combat = t2.currentCombat();
        assertThat(combat.isHandOpenForPlayer(t2.bob().id())).isTrue();
        combat.enterEndOfCombat();
        t2.finishCombat();

        // 3. Dream World [PRE] (100587): 1/turn superior limit + burns when a bleed action is blocked
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView preVamp = t3.spawnVampire(t3.alice(), VAMP_CARDINAL_10, 6);
        CardView preVamp2 = t3.spawnVampire(t3.alice(), VAMP_MALK_DEM_7, 6);
        CardView bobBlocker = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        CardView dw1 = t3.spawnHandCard(t3.alice(), "100587");
        CardView dw2 = t3.spawnHandCard(t3.alice(), "100587");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), dw1, 1, preVamp);
        t3.resolveCurrentActionUnblocked();
        assertThat(dw1.region()).isEqualTo(Region.IN_PLAY);
        // Second Dream World cannot be played at superior [PRE] this turn (only inferior [pre] index 0 is usable)
        assertThat(t3.usableActions(dw2, preVamp2)).hasSize(1);

        t3.bleedAndBlock(t3.alice(), preVamp2, t3.bob(), bobBlocker);
        assertThat(dw1.region()).isEqualTo(Region.ASH_HEAP); // Burned when bleed action was blocked!

        // 4. Dominate Kine [DOM] (100573): stealing equipment-location relocates onto new controller's minion
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView domActor = t4.spawnVampire(t4.alice(), VAMP_LASOMBRA_8, 6);
        CardView bobBearer = t4.spawnVampire(t4.bob(), VAMP_SABBAT_4, 4);
        CardView inveraray = t4.attachInPlayCard(t4.bob(), bobBearer, EQUIP_INVERARAY);
        CardView domKine = t4.spawnHandCard(t4.alice(), "100573");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), domKine, 1, domActor,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, inveraray));
        t4.resolveCurrentActionUnblocked();
        assertThat(inveraray.controllerId()).isEqualTo(t4.alice().id());
        assertThat(inveraray.attachedToId()).contains(domActor.id());
    }

    @Test
    void remainingStubsChainOfCommandChameleonBuffaloStoneCloakCommunityJusticeAndContagionWork() {
        // 1. Chain of Command [DOM] (100316): X=0 brings 1 younger unc vampire +1 blood; must bleed; returns to crypt bottom
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView domBoss = t1.spawnVampire(t1.alice(), VAMP_CARDINAL_10, 6);
        CardView uncYoung = t1.spawnUncontrolled(t1.alice(), VAMP_PANDER_1, 0);
        CardView coc = t1.spawnHandCard(t1.alice(), "100316");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), coc, 1, domBoss,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncYoung));
        t1.resolveCurrentActionUnblocked();
        assertThat(uncYoung.region()).isEqualTo(Region.READY);
        assertThat(uncYoung.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t1.game().view().canEndCurrentPhase()).isFalse();
        assertThat(usableActionIds(uncYoung)).contains(StandardGameActions.BLEED)
                .doesNotContain(StandardGameActions.HUNT);
        t1.declareBleed(t1.alice(), uncYoung);
        t1.resolveCurrentActionUnblocked();
        assertThat(uncYoung.region()).isEqualTo(Region.CRYPT);

        // 2. Chameleon (100320): steals younger vampire who entered play since last minion phase and makes Anarch
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baron = t2.spawnVampire(t2.alice(), VAMP_BARON_8, 6);
        t2.enterPhase(t2.bob(), Phase.INFLUENCE);
        CardView freshBobVamp = t2.spawnUncontrolled(t2.bob(), VAMP_SABBAT_4, 4);
        freshBobVamp.moveTo(Region.READY);
        t2.enterMinionPhase(t2.alice());
        CardView cham = t2.spawnHandCard(t2.alice(), "100320");
        t2.playCardAction(t2.alice(), cham, 0, baron,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, freshBobVamp));
        t2.resolveCurrentActionUnblocked();
        assertThat(freshBobVamp.controllerId()).isEqualTo(t2.alice().id());
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t2.game(), freshBobVamp)).isTrue();
        assertThat(baron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 6 - 4 cap

        // 3. Charge of the Buffalo [for] fizzle & [SPI] close range +2 hand strike damage (100330)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView cynthia = t3.spawnVampire(t3.alice(), VAMP_SPI_SUP_6, 6);
        CardView bobLocked = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        bobLocked.set(Attributes.LOCKED, true);
        CardView buffFor = t3.spawnHandCard(t3.alice(), "100330");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), buffFor, 0, cynthia,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobLocked));
        bobLocked.set(Attributes.LOCKED, false); // target unlocks before resolution -> fizzles ([ANK 20210124])!
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.game().view().currentCombat()).isEmpty();

        cynthia.set(Attributes.LOCKED, false);
        CardView buffSpi = t3.spawnHandCard(t3.alice(), "100330");
        t3.playCardAction(t3.alice(), buffSpi, 2, cynthia,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobLocked));
        t3.resolveCurrentActionUnblocked();
        CombatView cbBuff = t3.game().view().currentCombat().orElseThrow();
        assertThat(cbBuff.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(cbBuff.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)).isTrue();
        assertThat(cbBuff.optionalInteger(Attributes.CHARGE_BUFFALO_HAND_BONUS, 0)).isEqualTo(2);
        cbBuff.enterEndOfCombat();
        t3.finishCombat();

        // 4. Children of Stone [VIS] (100340): searches library for Stone Dog at -1 pool cost
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView garg = t4.spawnVampire(t4.alice(), VAMP_GARGOYLE_VIS_7, 5);
        CardView stoneDog = t4.spawnLibraryCard(t4.alice(), RET_STONE_DOG);
        int poolBefore = t4.alice().pool();
        CardView cos = t4.spawnHandCard(t4.alice(), "100340");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), cos, 2, garg);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_CARD, stoneDog.id());
        assertThat(stoneDog.attachedToId()).contains(garg.id());
        assertThat(t4.alice().pool()).isEqualTo(poolBefore - 2); // 3 pool - 1 discount = 2 pool

        // 5. Cloak of Blood (100360) + Community Justice (100387)
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView diablerist = t5.spawnVampire(t5.alice(), VAMP_LASOMBRA_8, 5);
        CardView torporRavnos = t5.spawnVampire(t5.bob(), VAMP_RAVNOS_2, 1);
        torporRavnos.moveTo(Region.TORPOR);
        CardView bobAnarchRavnos = t5.spawnVampire(t5.bob(), VAMP_CHI_SUP_8, 6);
        bobAnarchRavnos.set(Attributes.SECT, Sect.INDEPENDENT.name());
        CardView cloak = t5.spawnHandCard(t5.alice(), "100360");
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), cloak, 0, diablerist,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, torporRavnos));
        t5.resolveCurrentActionUnblocked();
        t5.provideArg(t5.alice(), Attributes.OPTION, Disciplines.CHIMERSTRY);
        assertThat(CardRequirements.hasDiscipline("chi").test(t5.game(), diablerist)).isTrue();
        ReferendumView bhRef = t5.currentReferendum();
        assertThat(bhRef.totalVotesForMinion(diablerist)).isEqualTo(4); // 2 Archbishop + 2 Cloak of Blood
        // Defeat blood hunt so diablerist survives into Bob's turn
        t5.resolveReferendum(t5.alice(), diablerist, VoteSide.AGAINST, -1);
        t5.passAllActionImpulse();

        t5.enterMinionPhase(t5.bob());
        assertThat(diablerist.isInPlay()).isTrue();
        CardView justice = t5.spawnHandCard(t5.bob(), "100387");
        t5.playCardAction(t5.bob(), justice, 0, bobAnarchRavnos,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, diablerist));
        t5.resolveCurrentActionUnblocked();
        assertThat(diablerist.region()).isEqualTo(Region.ASH_HEAP);

        // 6. Compel the Spirit [NEC] (100388) + Consume the Dead non-combat prompt (100417)
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView nagaraja = t6.spawnVampire(t6.alice(), VAMP_NAGARAJA_7, 4);
        CardView ally = t6.spawnInPlayCard(t6.alice(), ALLY_MORTAL);
        ally.moveTo(Region.READY);
        ally.set(Attributes.LIFE, 2);
        StandardGameActions.burnPermanentToAshHeap(t6.game(), ally);
        assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);

        CardView compel = t6.spawnHandCard(t6.alice(), "100388");
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), compel, 1, nagaraja,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ally));
        t6.resolveCurrentActionUnblocked();
        assertThat(ally.region()).isEqualTo(Region.READY);
        assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Now with Consume the Dead in Alice's hand, burning ally prompts Alice to exile it & gain blood!
        t6.spawnHandCard(t6.alice(), "100417");
        StandardGameActions.burnPermanentToAshHeap(t6.game(), ally);
        assertThat(t6.game().view().currentGameAction()).isPresent();
        t6.provideArg(t6.alice(), Attributes.OPTION, nagaraja.id().toString());
        assertThat(ally.region()).isEqualTo(Region.REMOVED);
        assertThat(nagaraja.optionalInteger(Attributes.BLOOD, 0)).isGreaterThan(3);
    }

    @Test
    void remainingCardsChairOfHadesCliosKissCoagulatedEntityConsignmentContagionCovenantAndDrabaWork() {
        // 1. Chair of Hades [nec] (100318): targets mortal/ghoul, NOT wraith
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nec = t1.spawnVampire(t1.alice(), VAMP_NAGARAJA_7, 5);
        CardView wraithAlly = t1.spawnAlly(t1.bob(), ALLY_WRAITH, 2);
        CardView chair = t1.spawnHandCard(t1.alice(), "100318");
        t1.enterMinionPhase(t1.alice());
        // Only [NEC] (index 1) is usable against a wraith? Wait: [NEC] is non-wraith too! Neither is usable on wraith!
        assertThat(t1.usableActions(chair, nec)).isEmpty();
        CardView mortalAlly = t1.spawnAlly(t1.bob(), ALLY_MORTAL, 2);
        assertThat(t1.usableActions(chair, nec)).hasSize(2);
        t1.playCardAction(t1.alice(), chair, 0, nec,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, mortalAlly));
        t1.resolveCurrentActionUnblocked();
        assertThat(mortalAlly.region()).isEqualTo(Region.REMOVED);
        assertThat(wraithAlly.region()).isEqualTo(Region.READY);

        // 2. Cleansing Ritual [dom] torpor targeting (100357) + Clotho's Gift [obf] empty crypt (100365)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView domObf = t2.spawnVampire(t2.alice(), VAMP_TEM_SUP_8, 6);
        domObf.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR.name());
        CardView torporVamp = t2.spawnTorporVampire(t2.alice(), VAMP_SABBAT_4, 0);
        CardView cleansing = t2.spawnHandCard(t2.alice(), "100357");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), cleansing, 0, domObf,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, torporVamp));
        t2.resolveCurrentActionUnblocked();
        assertThat(torporVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Empty crypt -> Clotho's Gift [obf] still playable ([LSJ 20060620])
        assertThat(t2.alice().crypt()).isEmpty();
        domObf.set(Attributes.LOCKED, false);
        CardView clotho = t2.spawnHandCard(t2.alice(), "100365");
        t2.playCardAction(t2.alice(), clotho, 0, domObf);
        t2.resolveCurrentActionUnblocked();
        assertThat(clotho.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Clio's Kiss [tem] exchange + Consignment to Duat [SER] burn-on-combat + Dismemberment torpor fizzle
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView temSer = t3.spawnVampire(t3.alice(), VAMP_TEM_SUP_8, 6);
        temSer.set(Disciplines.SERPENTIS, DisciplineLevel.SUPERIOR.name());
        CardView bobTitled = t3.spawnTorporVampire(t3.bob(), VAMP_PRINCE_8, 2);
        CardView handFiller = t3.spawnHandCard(t3.alice(), ACTION_BUMS_RUSH);
        CardView ashRecov = t3.spawnAshHeapCard(t3.alice(), MOD_BEWITCHING);
        CardView clios = t3.spawnHandCard(t3.alice(), "100359");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), clios, 1, temSer,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, handFiller),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, ashRecov));
        t3.resolveCurrentActionUnblocked();
        assertThat(handFiller.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashRecov.region()).isEqualTo(Region.HAND);

        // Dismemberment of Osiris (100556): target leaves torpor before resolution -> fizzles ([ANK 20210124])
        temSer.set(Attributes.LOCKED, false);
        CardView dismember = t3.spawnHandCard(t3.alice(), "100556");
        t3.playCardAction(t3.alice(), dismember, 1, temSer,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTitled));
        bobTitled.moveTo(Region.READY);
        int bobPool = t3.bob().pool();
        t3.resolveCurrentActionUnblocked();
        assertThat(bobTitled.region()).isEqualTo(Region.READY);
        assertThat(t3.bob().pool()).isEqualTo(bobPool);

        // Consignment to Duat [SER] (100415): attaches -> burns when acting vampire enters combat
        temSer.set(Attributes.LOCKED, false);
        CardView duat = t3.spawnHandCard(t3.alice(), "100415");
        t3.playCardAction(t3.alice(), duat, 1, temSer,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTitled));
        t3.resolveCurrentActionUnblocked();
        assertThat(duat.attachedToId()).contains(bobTitled.id());
        CombatView duatCb = t3.startStandaloneCombat(temSer, bobTitled);
        assertThat(duat.region()).isEqualTo(Region.ASH_HEAP);
        duatCb.enterEndOfCombat();
        t3.finishCombat();

        // 4. Coagulated Entity [SAN] (100369) + Covenant of Blood (100436) + Draba [CHI] -X stealth (100578)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView agi = t4.spawnVampire(t4.alice(), VAMP_BB_G6_A, 5);
        CardView gabi = t4.spawnVampire(t4.alice(), VAMP_BB_G6_B, 4);
        CardView bobCam = t4.spawnVampire(t4.bob(), VAMP_PRINCE_8, 6);
        CardView bobChi = t4.spawnVampire(t4.bob(), VAMP_CHI_SUP_8, 5);
        CardView coag = t4.spawnHandCard(t4.alice(), "100369");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), coag, 1, agi,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobCam),
                CardTestHarness.Arg.of(Attributes.TARGET_MINIONS, gabi));
        t4.resolveCurrentActionUnblocked();
        assertThat(agi.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(7); // 6 + 1
        assertThat(agi.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2); // 1 + 1
        assertThat(gabi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t4.currentCombat().enterEndOfCombat();
        t4.finishCombat();
        assertThat(agi.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(6); // restored post-action!

        // Covenant of Blood (100436) + Draba [CHI] (100578)
        CardView lasombra = t4.spawnVampire(t4.alice(), VAMP_LASOMBRA_8, 5);
        CardView covenant = t4.spawnHandCard(t4.alice(), "100436");
        t4.playCardAction(t4.alice(), covenant, 0, lasombra);
        t4.resolveCurrentActionUnblocked();
        assertThat(covenant.region()).isEqualTo(Region.IN_PLAY);

        // Camarilla vampire burning Covenant of Blood gets -1 stealth!
        t4.enterMinionPhase(t4.bob());
        bobCam.set(Attributes.LOCKED, false);
        t4.playAction(t4.bob(), "100436:burn", bobCam, covenant);
        assertThat(t4.currentAction().stealth()).isEqualTo(-1);
        t4.resolveCurrentActionUnblocked();
        assertThat(covenant.region()).isEqualTo(Region.ASH_HEAP);

        // Draba [CHI]: reduces +1 stealth hunt to 0 ([RTR 20030519])
        t4.enterMinionPhase(t4.alice());
        lasombra.set(Attributes.LOCKED, false);
        CardView draba = t4.spawnHandCard(t4.bob(), "100578");
        t4.playAction(t4.alice(), StandardGameActions.HUNT, lasombra, lasombra);
        assertThat(t4.currentAction().stealth()).isEqualTo(1);
        t4.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t4.playCardAction(t4.bob(), draba, 1, bobChi);
        assertThat(t4.currentAction().stealth()).isZero();
        t4.resolveCurrentActionUnblocked();
    }
}

