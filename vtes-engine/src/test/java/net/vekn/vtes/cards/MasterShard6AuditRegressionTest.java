package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive regression test suite for Masters Shard 6 ({@code MasterCardsStoU.java},
 * 95 cards: {@code 102257 Saulot's Avenging Fist} through {@code 102086 Using the Advantage}),
 * covering all 30 newly implemented stubs, all 13 Trophy cards and Red List Trophy lifecycle
 * hooks, and all key substantive defect remediations.
 */
class MasterShard6AuditRegressionTest {

    // Verified KRCG crypt card IDs
    private static final String VAMP_VENTRUE_6 = "200040";             // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_VENTRUE_3 = "201539";             // Brock Sterling (Camarilla Ventrue, cap 3)
    private static final String VAMP_VENTRUE_PRINCE_8 = "201529";      // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_JUSTICAR_10 = "200060";           // Alonso Petrodon (Camarilla Nosferatu Justicar, cap 10)
    private static final String VAMP_NOSFERATU_5 = "200235";           // Calebros, The Martyr (Camarilla Nosferatu Prince, cap 5)
    private static final String VAMP_NOSFERATU_7 = "201705";           // Nikolaus Vermeulen (Camarilla Nosferatu Prince, cap 7)
    private static final String VAMP_NOS_ANTI_ARCHBISHOP_9 = "200017"; // Aeron (Sabbat Nosferatu anti Archbishop, cap 9)
    private static final String VAMP_NOS_ANTI_4 = "200002";            // Aaron Bathurst (Sabbat Nosferatu anti, cap 4)
    private static final String VAMP_SABBAT_LASOMBRA_2 = "200003";     // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_SABBAT_LASOMBRA_9 = "201734";     // Abderrahim (Sabbat Lasombra, cap 9)
    private static final String VAMP_ANARCH_1 = "200076";              // Anarch Convert (Anarch Caitiff, cap 1)
    private static final String VAMP_ANARCH_7 = "200039";              // Alabástrom (Anarch Gargoyle, cap 7)
    private static final String VAMP_GURUHI_7 = "200130";              // Aren, Priest of Eshu (Laibon Guruhi, cap 7)
    private static final String VAMP_GURUHI_6 = "200177";              // Batsheva (Laibon Guruhi, cap 6)
    private static final String VAMP_TOREADOR_8 = "200107";            // Anson (Camarilla Toreador Prince, cap 8)
    private static final String VAMP_TOREADOR_10 = "200106";           // Anneke (Camarilla Toreador Justicar, cap 10)
    private static final String VAMP_RAVNOS_8 = "200050";              // Alexis Sorokin (Independent Ravnos, cap 8)
    private static final String VAMP_MINISTRY_6_SER = "200029";        // Aisha (Independent Ministry, cap 6, ser)
    private static final String VAMP_MINISTRY_10_SER_SUP = "201520";   // Nefertiti (Independent Ministry, cap 10, SER)
    private static final String VAMP_TREMERE_7_THA_SUP = "200248";     // Carna, The Princess Witch (Camarilla Tremere, cap 7, THA)
    private static final String VAMP_TREMERE_4_THA_INF = "201346";     // Tarrence Moore (Camarilla Tremere, cap 4, aus dom tha)
    private static final String VAMP_TREMERE_ANTI_6 = "201100";        // Paul Cordwood (Sabbat Tremere antitribu)
    private static final String VAMP_MALKAVIAN_4 = "200012";           // Adelaide Davis (Camarilla Malkavian, cap 4)
    private static final String VAMP_INFERNAL_BAALI_7 = "200154";      // Azaneal (Independent Baali, cap 7, Infernal)
    private static final String VAMP_RED_LIST_9 = "201112";            // Petaniqua (Camarilla Malkavian, cap 9, Red List, Infernal)
    private static final String VAMP_BLACK_HAND = "200124";            // Appius Claudius Corvus (Sabbat Lasombra, Black Hand)
    private static final String VAMP_STERILE_BB_4 = "201105";          // Pavlo (Sabbat Blood Brother, Kiev, cap 4, Sterile)
    private static final String VAMP_BB_CHICAGO_5 = "201359";          // Terry (Sabbat Blood Brother, Chicago, cap 5, G2)
    private static final String VAMP_BB_CHICAGO_3 = "201378";          // Tom (Sabbat Blood Brother, Chicago, cap 3, G2)
    private static final String VAMP_BB_TORRANCE_6 = "201389";         // Truman (Sabbat Blood Brother, Torrance, cap 6, G2)
    private static final String VAMP_BB_NEW_BLOOD = "201052";          // New Blood (non-unique Blood Brother, cap 2)
    private static final String VAMP_CATHARI_7 = "201811";             // O Grande Arquiteto (Sabbat Ministry, Path of Cathari, cap 7)
    private static final String VAMP_BANU_HAQIM_CURSED_4 = "201095";   // Parmenides (Independent Banu Haqim, cap 4, Blood Cursed)
    private static final String VAMP_BANU_HAQIM_CURSED_7 = "201096";   // Parnassus (Independent Banu Haqim, cap 7, Blood Cursed)
    private static final String VAMP_GANGREL_ANTI_6 = "201124";        // Pieter (Sabbat Gangrel antitribu, cap 6)
    private static final String VAMP_GANGREL_ANTI_7 = "201123";        // Phillipe Rigaud (Sabbat Gangrel antitribu, cap 7)
    private static final String VAMP_TRUE_BRUJAH_9 = "201044";         // Nehemiah (Independent True Brujah, cap 9)
    private static final String VAMP_GIOVANNI_6 = "200010";            // Accorri Giovanni (Independent Giovanni, cap 6, nec)
    private static final String VAMP_SALUBRI_6 = "200206";             // Blanche Hill (Independent Salubri, cap 6)
    private static final String VAMP_SALUBRI_7 = "200963";             // Matthias (Independent Salubri, cap 7)
    private static final String VAMP_VISIONARY_IMBUED_4 = "201103";    // Paul "Sixofswords29" Moreton (Imbued, Visionary, cap 4)
    private static final String VAMP_LASOMBRA_5 = "200003";            // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_CAITIFF_1 = "200018";             // Afifa, The Herald (Camarilla Caitiff, cap 1)

    // Verified KRCG library card IDs
    private static final String CARD_AGENT_OF_POWER = "100025";        // Agent of Power (Master: Discipline)
    private static final String CARD_GEHENNA_EVENT = "100011";         // Absimiliard's Army (Event: Gehenna)
    private static final String CARD_AYE = "100120";                   // Aye (Master: trifle)
    private static final String CARD_ORUN = "101331";                  // Orun (Master: trifle)
    private static final String CARD_MAGNUM = "100001";                // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_CARLTON = "100298";               // Carlton Van Wyk (Ally: Mortal, 4 pool)
    private static final String CARD_FAITHFUL_SERVANT = "100692";      // Faithful Servant (Retainer: Mortal, 2 blood)
    private static final String CARD_TASHA_MORGAN = "101943";          // Tasha Morgan (Retainer, any minion, 0 cost)
    private static final String CARD_GHOUL_RETAINER = "100819";        // Ghoul Retainer (Retainer, 1 blood)
    private static final String CARD_DEFLECTION = "100518";            // Deflection (Reaction, [dom] redirect)
    private static final String CARD_MIND_NUMB = "101211";             // Mind Numb (Action, [pre] directed)
    private static final String CARD_RUTORS_HAND = "101664";           // Rutor's Hand (Action, [tha])
    private static final String CARD_THEFT_OF_VITAE = "101966";        // Theft of Vitae (Combat, [tha]/[THA])
    private static final String CARD_EX_NIHILO = "100669";             // Ex Nihilo (Action, [nec], 1 blood)
    private static final String CARD_SECOND_SIGHT = "101705";          // Second Sight (Conviction)
    private static final String CARD_VIGILANCE = "102120";             // Vigilance (Power)
    private static final String CARD_VILLEIN = "102121";               // Villein (Master: trifle)
    private static final String CARD_OBFUSCATE = "101310";             // Obfuscate (Master: Discipline)
    private static final String CARD_KINDRED_SEGREGATION = "101053";   // Kindred Segregation (Political Action)

    private static List<UUID> currentEntityCandidates(GameActionView ga) {
        ArgumentPromptSpec spec = ga.argumentPromptSpec().orElseThrow();
        assertThat(spec).isInstanceOf(ArgumentPromptSpec.EntityChoiceSpec.class);
        return ((ArgumentPromptSpec.EntityChoiceSpec) spec).candidateIds();
    }

    private static boolean isActionUsable(CardTestHarness t, String actionId, View provider, View subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().findById(actionId).orElseThrow();
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    private static void fillHand(CardTestHarness t, PlayerView player) {
        while (player.hand().size() < player.effectiveHandSize()) {
            t.spawnHandCard(player, CARD_VILLEIN);
        }
    }

    private static void triggerRedListSearch(CardTestHarness t, View killer, View redListVictim) {
        boolean opened = StandardMinionLifecycleActions.openRedListTrophySearchIfApplicable(
                t.game(), killer, redListVictim);
        assertThat(opened).isTrue();
    }

    // =========================================================================
    // 1. Catalog & Traits (All 95 Shard 6 Master Cards)
    // =========================================================================

    @Test
    void all95MasterShard6CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard6Ids = List.of(
                // Slice 1 (32)
                "102257", "102258", "102259", "101704", "101707", "101708", "101710", "101711",
                "101719", "101726", "101728", "101729", "101748", "101749", "101753", "102244",
                "101768", "101769", "101780", "101800", "101802", "101808", "101810", "101811",
                "101820", "101821", "101822", "101823", "101839", "101841", "101842", "101849",
                // Slice 2 (32)
                "101855", "102390", "101862", "101868", "101877", "101878", "101879", "101881",
                "101884", "101890", "101893", "101896", "101904", "101912", "101917", "101924",
                "101927", "101933", "101953", "101955", "101956", "101958", "102343", "101965",
                "101968", "101969", "101980", "101987", "101989", "102001", "102002", "102005",
                // Slice 3 Trophies (13)
                "102027", "102028", "102029", "102030", "102031", "102032", "102033", "102034",
                "102035", "102036", "102037", "102038", "102039",
                // Slice 3 Non-Trophies (18)
                "102006", "102009", "102017", "102018", "102020", "102023", "102040", "102049",
                "102050", "102052", "102055", "102066", "102345", "102074", "102075", "102080",
                "102084", "102086");
        assertThat(shard6Ids).hasSize(95);

        for (String id : shard6Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }

        // Audited unique traits
        for (String uniqueId : List.of(
                "102257", "102258", "102259", "101704", "101708", "101711", "101749", "101753",
                "102244", "101780", "101802", "101808", "101810", "101811", "101821", "101822",
                "101839", "101842", "101849", "101855", "102390", "101868", "101878", "101893",
                "101904", "101917", "101924", "101933", "101953", "101958", "101968", "101980",
                "101987", "102001", "102009", "102018", "102020", "102040", "102050", "102066",
                "102074", "102075", "102084")) {
            assertThat(t.cards().byId(uniqueId).isUnique()).as("Unique %s", uniqueId).isTrue();
        }

        // Audited non-unique Trophies
        for (String trophyId : List.of(
                "102027", "102028", "102029", "102030", "102031", "102032", "102033",
                "102034", "102035", "102036", "102037", "102038", "102039")) {
            assertThat(t.cards().byId(trophyId).isTrophy()).as("Trophy %s", trophyId).isTrue();
            assertThat(t.cards().byId(trophyId).isUnique()).as("Non-unique Trophy %s", trophyId).isFalse();
        }

        // Audited special traits
        assertThat(t.cards().byId("102258").hasSubtype("Title")).isTrue();
        assertThat(t.cards().byId("101749").hasSubtype("Contract")).isTrue();
        assertThat(t.cards().byId("101841").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("101890").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("102052").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("102052").isTrifle()).isTrue();
        assertThat(t.cards().byId("101927").get(Attributes.ONCE_PER_GAME)).isEqualTo("true");
        assertThat(t.cards().byId("101955").get(Attributes.ONCE_PER_GAME)).isEqualTo("true");
        assertThat(t.cards().byId("101893").isBanned()).isTrue();
        assertThat(t.cards().byId("101955").isBanned()).isTrue();
        assertThat(t.cards().byId("102009").isBurnOption()).isTrue();
        assertThat(t.cards().byId("102074").hasSubtype("Hunter-list")).isTrue();
        assertThat(t.cards().byId("101855").isDisciplineMaster()).isFalse();
        assertThat(t.cards().byId("101884").isDisciplineMaster()).isFalse();
    }

    // =========================================================================
    // 2. Slice 1 Newly Implemented Stubs (7 Cards)
    // =========================================================================

    @Test
    void servitorOfIrad_optionalDraw2AfterAnyGehennaPlayed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView host = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView servitor = t.spawnHandCard(t.alice(), "101729");
        t.spawnLibraryCard(t.alice(), CARD_VILLEIN);
        t.spawnLibraryCard(t.alice(), CARD_VILLEIN);
        t.spawnLibraryCard(t.alice(), CARD_VILLEIN);
        CardView gehenna = t.spawnHandCard(t.bob(), CARD_GEHENNA_EVENT);

        t.enterMasterPhase(t.alice(), 1);
        fillHand(t, t.alice());
        t.spawnHandCard(t.alice(), CARD_VILLEIN); // keep hand >= 7 so playing servitor does not draw library cards
        t.playMaster(t.alice(), servitor, Arg.of(Attributes.TARGET_MINION, host));
        assertThat(servitor.attachedToId()).contains(host.id());

        // Opponent plays Gehenna event in Discard phase -> triggers Servitor of Irad draw prompt for Alice
        int handBefore = t.alice().hand().size();
        t.enterDiscardPhase(t.bob());
        t.playFirstUsableAction(t.bob(), t.bob(), gehenna);

        Optional<GameActionView> prompt = t.game().view().currentGameAction();
        assertThat(prompt).isPresent();
        assertThat(prompt.get().definition().id()).isEqualTo("101729:draw_choice");
        assertThat(prompt.get().controllerId()).isEqualTo(t.alice().id());

        t.provideArg(t.alice(), Attributes.OPTION, "DRAW");
        t.alice().reconcile();
        assertThat(t.alice().hand().size()).isEqualTo(handBefore + 2);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
    }

    @Test
    void shockTroops_animatesDisciplineCardsAndSuppressesAgentOfPower() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_NOS_ANTI_ARCHBISHOP_9, 9);
        CardView shockTroops = t.spawnHandCard(t.alice(), "101768");
        CardView thaCard = t.spawnHandCard(t.alice(), "101965"); // Thaumaturgy
        CardView aopCard = t.spawnHandCard(t.alice(), CARD_AGENT_OF_POWER); // Agent of Power

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), shockTroops,
                Arg.of(Attributes.TARGET_CARD, thaCard.id() + "," + aopCard.id()));

        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(thaCard.region()).isEqualTo(Region.READY);
        assertThat(aopCard.region()).isEqualTo(Region.READY);
        assertThat(thaCard.optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)).isTrue();
        assertThat(thaCard.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1);
        assertThat(thaCard.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(thaCard.optionalString(Card.CLAN).orElse("")).isEmpty();

        // Thaumaturgy has inferior [tha]; Agent of Power has NO discipline ([LSJ 20071001-1])
        assertThat(CardRequirements.hasDiscipline("tha").test(t.game(), thaCard)).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("tha").test(t.game(), thaCard)).isFalse();
        assertThat(CardRequirements.hasDiscipline("tha").test(t.game(), aopCard)).isFalse();
        assertThat(CardRequirements.hasDiscipline("dom").test(t.game(), aopCard)).isFalse();

        // In Minion phase: must hunt this turn, cannot bleed or take political actions, and -1 stealth
        t.enterMinionPhase(t.alice());
        assertThat(isActionUsable(t, StandardGameActions.HUNT, null, thaCard)).isTrue();
        assertThat(isActionUsable(t, StandardGameActions.BLEED, null, thaCard)).isFalse();
        CardView pol = t.spawnHandCard(t.alice(), CARD_KINDRED_SEGREGATION);
        assertThat(t.usableActions(pol, thaCard)).isEmpty();

        // Hunt action gets -1 stealth from Shock Troops (canceling +1 default hunt stealth -> 0)
        t.playAction(t.alice(), StandardGameActions.HUNT, thaCard, null);
        ActionView hunt = t.currentAction();
        assertThat(hunt).isNotNull();
        int stealth = hunt.stealth();
        assertThat(stealth).isEqualTo(0);
    }

    @Test
    void smearCampaign_burnsNonEquipNonRetainerAndTransfersControl() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_ANARCH_7, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);
        bobVamp.set(Attributes.LOCKED, true);
        CardView magnum = t.attachInPlayCard(t.bob(), bobVamp, CARD_MAGNUM);
        CardView aye = t.attachInPlayCard(t.bob(), bobVamp, CARD_AYE);

        CardView smear = t.spawnHandCard(t.alice(), "101810");
        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), smear);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(smear.region()).isEqualTo(Region.IN_PLAY);

        // Unlock phase: lock Smear Campaign, burn Aye (Equipment excluded), transfer control to Bob
        t.enterUnlockPhase(t.alice());
        t.chooseAction(t.alice(), "101810:burn_card", t.alice(), smear);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobVamp);
        GameActionView activeGa = t.game().view().currentGameAction().orElseThrow();
        List<UUID> burnCandidates = currentEntityCandidates(activeGa);
        assertThat(burnCandidates).contains(aye.id()).doesNotContain(magnum.id());

        t.provideArg(t.alice(), Attributes.TARGET_CARD, aye);
        assertThat(smear.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(aye.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(smear.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void socialLadder_removesHostAndMovesBloodToOlderUncontrolledOrLosesIt() {
        // Case 1: With older uncontrolled vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView young = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_3, 3);
        CardView olderUnc = t1.spawnUncontrolled(t1.alice(), VAMP_VENTRUE_6, 1);
        CardView ladder1 = t1.spawnHandCard(t1.alice(), "101820");

        t1.enterMasterPhase(t1.alice(), 1);
        t1.playMaster(t1.alice(), ladder1, Arg.of(Attributes.TARGET_MINION, young));
        assertThat(ladder1.attachedToId()).contains(young.id());

        t1.enterPhase(t1.alice(), Phase.INFLUENCE);
        assertThat(t1.game().view().hasMandatoryGameActions()).isTrue();
        t1.chooseAction(t1.alice(), "101820:remove_vampire", t1.alice(), ladder1);
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, olderUnc);

        assertThat(young.region()).isEqualTo(Region.REMOVED);
        assertThat(olderUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Case 2: Without older uncontrolled vampire ([LSJ 20041015]: blood is lost, host still removed)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView host2 = t2.spawnVampire(t2.alice(), VAMP_VENTRUE_6, 5);
        CardView youngerUnc = t2.spawnUncontrolled(t2.alice(), VAMP_VENTRUE_3, 1);
        CardView ladder2 = t2.spawnHandCard(t2.alice(), "101820");

        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), ladder2, Arg.of(Attributes.TARGET_MINION, host2));
        t2.enterPhase(t2.alice(), Phase.INFLUENCE);
        t2.chooseAction(t2.alice(), "101820:remove_vampire", t2.alice(), ladder2);
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, "");

        assertThat(host2.region()).isEqualTo(Region.REMOVED);
        assertThat(youngerUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    @Test
    void societyOfLeopold_unlockChoiceAndPlusOneStealthMove() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 2);
        CardView society = t.spawnHandCard(t.alice(), "101822");

        // Play on opponent's vampire -> transfers controller to Bob
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), society, Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(society.attachedToId()).contains(bobVamp.id());
        assertThat(society.controllerId()).isEqualTo(t.bob().id());

        // Bob's unlock phase: mandatory choice -> BURN_BLOOD
        t.enterUnlockPhase(t.bob());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.bob(), "101822:unlock_choice", t.bob(), society);
        t.provideArg(t.bob(), Attributes.OPTION, "BURN_BLOOD");
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Bob's minion phase: host moves Society of Leopold at +1 stealth (D) to Alice's vampire
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101822:move", bobVamp, society,
                Arg.of(Attributes.TARGET_MINION, aliceVamp));
        ActionView moveAction = t.currentAction();
        assertThat(moveAction).isNotNull();
        assertThat(moveAction.isDirected()).isTrue();
        assertThat(moveAction.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(society.attachedToId()).contains(aliceVamp.id());
        assertThat(society.controllerId()).isEqualTo(t.alice().id());

        // Alice's unlock phase: choose BURN_VAMPIRE -> burns Alice's vampire
        t.enterUnlockPhase(t.alice());
        t.chooseAction(t.alice(), "101822:unlock_choice", t.alice(), society);
        t.provideArg(t.alice(), Attributes.OPTION, "BURN_VAMPIRE");
        assertThat(aliceVamp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void theSpawningPool_unlockBloodAndRound2BlockedBleedDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nos = t.spawnVampire(t.bob(), VAMP_NOSFERATU_5, 5);
        CardView bleeder = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView pool = t.spawnHandCard(t.bob(), "101839");

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), pool);
        assertThat(pool.region()).isEqualTo(Region.IN_PLAY);

        // Bob's unlock phase: store 1 blood from ready Nosferatu (twice across two unlock phases -> 2 blood)
        t.enterUnlockPhase(t.bob());
        t.chooseAction(t.bob(), "101839:store_blood", t.bob(), pool);
        t.provideArg(t.bob(), Attributes.TARGET_MINION, nos);
        assertThat(nos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(pool.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        pool.set(Attributes.BLOOD, 2);

        // Alice bleeds Bob; Bob blocks -> Combat round 1: NOT usable
        t.enterMinionPhase(t.alice());
        CombatView combat = t.bleedAndBlock(t.alice(), bleeder, t.bob(), nos);
        assertThat(combat.round()).isEqualTo(1);
        assertThat(isActionUsable(t, "101839:inflict_damage", pool, t.bob())).isFalse();

        // Advance to round 2 -> usable, locks pool, deals 2 unpreventable damage to bleeder
        combat.set(Attributes.COMBAT_ROUND, 2);
        int bleederBloodBefore = bleeder.optionalInteger(Attributes.BLOOD, 0);
        assertThat(isActionUsable(t, "101839:inflict_damage", pool, t.bob())).isTrue();
        t.chooseAction(t.bob(), "101839:inflict_damage", t.bob(), pool);
        assertThat(pool.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleeder.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bleederBloodBefore - 2);
    }

    @Test
    void specialReport_unlockAndBlockPlusOncePerActionIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView lockedDef = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        lockedDef.set(Attributes.LOCKED, true);
        CardView specialReport = t.spawnHandCard(t.bob(), "101841");
        t.bob().set(Attributes.MASTER_ACTIONS, 1);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        // Bob plays Special Report OOT -> unlocks lockedDef and declares block
        t.playMaster(t.bob(), specialReport, Arg.of(Attributes.TARGET_MINION, lockedDef));
        ActionView action = t.currentAction();
        assertThat(lockedDef.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.blockingMinionId()).contains(lockedDef.id());

        // Intercept is NOT needed at 0 stealth vs 0 intercept -> 101841:intercept must be rejected
        t.passActionImpulseTo(t.bob());
        assertThat(isActionUsable(t, "101841:intercept", specialReport, t.bob())).isFalse();

        // Once stealth exceeds intercept, burn 1 pool for +1 intercept is usable (once this action)
        action.set(Attributes.STEALTH, 1);
        t.game().reconcile();
        int bobPoolBefore = t.bob().pool();
        int interceptBefore = action.intercept();
        assertThat(isActionUsable(t, "101841:intercept", specialReport, t.bob())).isTrue();
        t.chooseAction(t.bob(), "101841:intercept", t.bob(), specialReport);

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(action.intercept()).isEqualTo(interceptBefore + 1);
        // Cannot use a second time in the same action even if stealth increases again
        action.set(Attributes.STEALTH, 2);
        t.game().reconcile();
        assertThat(isActionUsable(t, "101841:intercept", specialReport, t.bob())).isFalse();
    }

    // =========================================================================
    // 3. Slice 2 Newly Implemented Stubs (8 Cards)
    // =========================================================================

    @Test
    void staticVirtue_equalAyeOrunPairsWhenMovedLastInfluenceVsSingleOtherwise() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        // Laibon cap 8 -> floor((8 - 4) / 2) = 2 pairs when moved to ready last influence
        CardView laibon = t.spawnVampire(t.alice(), VAMP_GURUHI_7, 7);
        laibon.set(Attributes.CAPACITY, 8);
        t.game().view().set(Attributes.LAST_INFLUENCE_READY_VAMP, laibon.id());

        CardView aye1 = t.spawnLibraryCard(t.alice(), CARD_AYE);
        CardView aye2 = t.spawnLibraryCard(t.alice(), CARD_AYE);
        CardView orun1 = t.spawnLibraryCard(t.alice(), CARD_ORUN);
        CardView sv1 = t.spawnHandCard(t.alice(), "101862");
        fillHand(t, t.alice());
        t.spawnHandCard(t.alice(), CARD_VILLEIN); // keep hand >= 7 after playing sv1 so library is not drawn

        t.enterMasterPhase(t.alice(), 2);
        // Supply 2 Ayes and 1 Orun -> equal pairs [LSJ 20051127] attaches exactly 1 Aye + 1 Orun
        t.playMaster(t.alice(), sv1,
                Arg.of(Attributes.TARGET_MINION, laibon),
                Arg.of(Attributes.TARGET_CARD, aye1.id() + "," + aye2.id()),
                Arg.of(Attributes.TARGET_CARD_2, orun1.id().toString()));
        assertThat(aye1.attachedToId()).contains(laibon.id());
        assertThat(orun1.attachedToId()).contains(laibon.id());
        assertThat(aye2.region()).isEqualTo(Region.LIBRARY);

        // Second Laibon NOT moved in last influence -> attaches at most 1 Aye or Orun (TARGET_CARD_2 has no candidates)
        CardView oldLaibon = t.spawnVampire(t.alice(), VAMP_GURUHI_6, 6);
        CardView orun2 = t.spawnLibraryCard(t.alice(), CARD_ORUN);
        CardView sv2 = t.spawnHandCard(t.alice(), "101862");
        t.playMaster(t.alice(), sv2,
                Arg.of(Attributes.TARGET_MINION, oldLaibon),
                Arg.of(Attributes.TARGET_CARD, aye2.id().toString()),
                Arg.of(Attributes.TARGET_CARD_2, ""));
        long attachedCount = oldLaibon.attachedViews().stream().filter(View::isInPlay).count();
        assertThat(attachedCount).isEqualTo(1);
        assertThat(orun2.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void stormSewers_locksOnAnnouncedActionAndSkipsDetermineRange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nos = t.spawnVampire(t.alice(), VAMP_NOSFERATU_5, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);
        CardView sewers = t.spawnHandCard(t.alice(), "101878");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), sewers);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), nos);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);

        assertThat(isActionUsable(t, "101878:close_range", sewers, t.alice())).isTrue();
        t.chooseAction(t.alice(), "101878:close_range", t.alice(), sewers);
        assertThat(sewers.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().optionalBoolean(Attributes.STORM_SEWERS_CLOSE, false)).isTrue();

        // Bob blocks -> combat skips DETERMINE_RANGE and enters CHOOSE_STRIKES at CLOSE range
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
    }

    @Test
    void strainedVitaeSupply_defaultHuntStealthPenaltyAnyPlayerAddBloodAndAutoBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 4);
        CardView svs = t.spawnHandCard(t.alice(), "101879");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), svs);
        assertThat(svs.region()).isEqualTo(Region.IN_PLAY);

        // Default rulebook hunt loses +1 stealth -> effective stealth 0
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, vamp, null);
        assertThat(t.currentAction().stealth()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Bob (non-controller!) uses master action 101879:add_blood -> 1 counter (still in play, 2 active players)
        t.enterMasterPhase(t.bob(), 2);
        int bobPoolBefore = t.bob().pool();
        assertThat(isActionUsable(t, "101879:add_blood", svs, t.bob())).isTrue();
        t.chooseAction(t.bob(), "101879:add_blood", t.bob(), svs);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(svs.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(svs.region()).isEqualTo(Region.IN_PLAY);

        // Second blood counter reaches activePlayers (2) -> burns automatically
        t.chooseAction(t.bob(), "101879:add_blood", t.bob(), svs);
        assertThat(svs.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void subduedByTheBlood_rescuesVictimRemovesDiableristAndCancelsBloodHunt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView diablerist = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 2); // cap 3
        CardView victim = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 4); // cap 8 (> 2*3 = 6)
        CardView subdued = t.spawnHandCard(t.bob(), "101890");
        t.bob().set(Attributes.MASTER_ACTIONS, 1);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, diablerist, null,
                Arg.of(Attributes.TARGET_MINION, victim));
        t.resolveCurrentActionUnblocked();

        // Blood Hunt referendum is open and SUBDUED_BY_BLOOD_PENDING is armed
        assertThat(t.game().view().optionalString(Attributes.SUBDUED_BY_BLOOD_PENDING)).isPresent();
        assertThat(t.currentReferendum()).isNotNull();
        assertThat(t.currentReferendum().optionalBoolean(Attributes.BLOOD_HUNT, false)).isTrue();
        assertThat(victim.region()).isEqualTo(Region.ASH_HEAP);

        // Bob plays Subdued by the Blood -> victim returns to Bob's READY with diablerist's blood,
        // diablerist is REMOVED, Blood Hunt is canceled
        t.passReferendumImpulse(t.alice());
        int diableristBlood = diablerist.optionalInteger(Attributes.BLOOD, 0);
        t.playMaster(t.bob(), subdued);

        assertThat(victim.region()).isEqualTo(Region.READY);
        assertThat(victim.controllerId()).isEqualTo(t.bob().id());
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(victim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(diableristBlood);
        assertThat(diablerist.region()).isEqualTo(Region.REMOVED);
        assertThat(t.game().view().currentReferendum()).isEmpty();
    }

    @Test
    void succubusClub_unlockTradeHonoringEffectiveHandSize() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView club = t.spawnHandCard(t.alice(), "101893");
        // Fill both hands to 7 (effective hand size)
        CardView aliceTradeCard = t.spawnHandCard(t.alice(), CARD_VILLEIN);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_AYE);
        }
        CardView bobTradeCard = t.spawnHandCard(t.bob(), CARD_OBFUSCATE);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.bob(), CARD_ORUN);
        }

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), club);
        assertThat(club.region()).isEqualTo(Region.IN_PLAY);

        // Unlock phase: Alice offers 2 pool + 1 hand card; Bob accepts with 1 pool + 1 hand card (1-for-1 honors hand size)
        t.enterUnlockPhase(t.alice());
        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        t.chooseAction(t.alice(), "101893:trade", t.alice(), club);
        t.provideArg(t.alice(), Attributes.TARGET_PLAYER, t.bob());
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, aliceTradeCard);

        assertThat(club.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id()).isEqualTo("101893:respond");

        t.provideArg(t.bob(), Attributes.OPTION, "ACCEPT");
        t.provideArg(t.bob(), Attributes.AMOUNT, "1");
        t.provideArg(t.bob(), Attributes.TARGET_CARD, bobTradeCard);

        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);
        assertThat(aliceTradeCard.controllerId()).isEqualTo(t.bob().id());
        assertThat(bobTradeCard.controllerId()).isEqualTo(t.alice().id());

        // Reject uneven hand trade that drops proposer below effective hand size (7)
        club.set(Attributes.LOCKED, false);
        int poolSnap = t.alice().pool();
        t.chooseAction(t.alice(), "101893:trade", t.alice(), club);
        t.provideArg(t.alice(), Attributes.TARGET_PLAYER, t.bob());
        t.provideArg(t.alice(), Attributes.AMOUNT, "1");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobTradeCard);
        t.provideArg(t.bob(), Attributes.OPTION, "ACCEPT");
        t.provideArg(t.bob(), Attributes.AMOUNT, "0");
        t.provideArg(t.bob(), Attributes.TARGET_CARD, "");
        assertThat(t.alice().pool()).isEqualTo(poolSnap);
        assertThat(bobTradeCard.controllerId()).isEqualTo(t.alice().id());
    }

    @Test
    void sunsetStripHollywood_huntStealthAndMortalCostReduction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 2);
        CardView strip = t.spawnHandCard(t.alice(), "101904");
        CardView faithful = t.spawnHandCard(t.alice(), CARD_FAITHFUL_SERVANT); // Mortal retainer, 2 blood

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), strip);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(strip.region()).isEqualTo(Region.IN_PLAY);

        // Lock Sunset Strip for +1 hunt stealth (default hunt +1 + Sunset Strip +1 = +2)
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), "101904:hunt_stealth", t.alice(), strip);
        assertThat(strip.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), StandardGameActions.HUNT, vamp, null);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Unlock Sunset Strip and employ Faithful Servant (2 blood): Sunset Strip reduces blood cost by 1
        strip.set(Attributes.LOCKED, false);
        vamp.set(Attributes.LOCKED, false);
        vamp.set(Attributes.BLOOD, 1); // Only 1 blood, affordable thanks to Sunset Strip alternate cost!
        t.playFirstUsableAction(t.alice(), vamp, faithful);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        while (t.game().view().currentWindow() != GameWindow.PAY_COST
                && t.game().view().currentAction().isPresent()) {
            UUID imp = t.currentAction().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passActionImpulse(t.player(imp));
        }

        // In PAY_COST window, lock Sunset Strip via 101904:pay_mortal to reduce 1 blood
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        assertThat(isActionUsable(t, "101904:pay_mortal", strip, t.alice())).isTrue();
        t.chooseAction(t.alice(), "101904:pay_mortal", t.alice(), strip);
        assertThat(strip.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.passCancelWindow();
        assertThat(faithful.attachedToId()).contains(vamp.id());
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
    }

    @Test
    void temptationOfGreaterPower_biddingWithCreditAndDiscardPhaseDebtRepayment() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_JUSTICAR_10, 10);
        CardView target = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);
        CardView tempt = t.spawnHandCard(t.alice(), "101955");
        t.alice().set(Attributes.POOL, 5); // 5 - 3 cost = 2 pool left; max bid with +5 credit = 7
        t.bob().set(Attributes.POOL, 2);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), tempt, Arg.of(Attributes.TARGET_MINION, target));
        assertThat(t.alice().pool()).isEqualTo(2);

        // Sequential bidding: Alice bids 4 (2 pool + 2 credit), Bob passes (0)
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id()).isEqualTo("101955:bid");
        t.provideArg(t.alice(), Attributes.AMOUNT, "4");
        t.provideArg(t.bob(), Attributes.AMOUNT, "0");

        // Alice wins: pays 1 pool (keeping 1 pool alive via 3 credit <= 5 max), takes control of target
        assertThat(t.alice().pool()).isEqualTo(1);
        assertThat(t.alice().optionalInteger(Attributes.TEMPTATION_DEBT, 0)).isEqualTo(3);
        assertThat(target.controllerId()).isEqualTo(t.alice().id());

        // Give Alice 3 pool and end Alice's Discard phase -> repays 1 pool, debt drops to 2
        t.alice().set(Attributes.POOL, 3);
        t.enterDiscardPhase(t.alice());
        t.game().view().nextTurn();
        assertThat(t.alice().pool()).isEqualTo(2);
        assertThat(t.alice().optionalInteger(Attributes.TEMPTATION_DEBT, 0)).isEqualTo(2);
    }

    @Test
    void tombOfRamesesIii_transferMirroringEndOfInfluenceReadyPromptAndBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView unc = t.spawnUncontrolled(t.alice(), VAMP_NOS_ANTI_4, 0); // cap 4
        CardView tomb = t.spawnHandCard(t.alice(), "101987");

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), tomb, Arg.of(Attributes.TARGET_CARD, unc));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
        assertThat(tomb.optionalId(Attributes.TOMB_RAMESES_TARGET)).contains(unc.id());
        assertThat(tomb.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);

        // Influence phase: transfer 2 pool -> unc gets 2 blood, Tomb mirrors +2 counters (2+2 >= 4)
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);
        t.chooseAction(t.alice(), StandardGameActions.INFLUENCE_TO, unc);
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");
        assertThat(unc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(tomb.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Leaving Influence phase opens 101987:ready_choice prompt
        t.game().view().nextPhase();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id()).isEqualTo("101987:ready_choice");
        t.provideArg(t.alice(), Attributes.OPTION, "MOVE_TO_READY");

        assertThat(unc.region()).isEqualTo(Region.READY);
        assertThat(unc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(tomb.region()).isEqualTo(Region.ASH_HEAP);

        // Also verify Tomb auto-burns on state check when tracked vampire leaves uncontrolled
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView unc2 = t2.spawnUncontrolled(t2.alice(), VAMP_NOS_ANTI_4, 0);
        CardView tomb2 = t2.spawnHandCard(t2.alice(), "101987");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), tomb2, Arg.of(Attributes.TARGET_CARD, unc2));
        unc2.moveTo(Region.ASH_HEAP);
        GameEventHandler.enqueueCheckGameState(t2.game());
        t2.game().handleAllEvents();
        assertThat(tomb2.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 4. Slice 3 Non-Trophy Newly Implemented Stubs (10 Cards)
    // =========================================================================

    @Test
    void tragicLoveAffair_locksPreventsUnlockTransfersAndBurnsWithEdge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tor1 = t.spawnVampire(t.bob(), VAMP_TOREADOR_8, 8);
        CardView tor2 = t.spawnVampire(t.alice(), VAMP_TOREADOR_10, 10);
        CardView affair = t.spawnHandCard(t.alice(), "102006");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), affair, Arg.of(Attributes.TARGET_MINION, tor1));
        assertThat(affair.attachedToId()).contains(tor1.id());
        assertThat(affair.controllerId()).isEqualTo(t.bob().id());
        assertThat(tor1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(tor1.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThanOrEqualTo(1);

        // Bob's unlock phase: tor1 stays locked
        t.enterUnlockPhase(t.bob());
        assertThat(tor1.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Bob's master phase: pay 1 pool to transfer to tor2 (locks tor2)
        int bobPoolBefore = t.bob().pool();
        t.enterMasterPhase(t.bob(), 1);
        t.chooseAction(t.bob(), "102006:transfer", t.bob(), affair);
        t.provideArg(t.bob(), Attributes.TARGET_MINION, tor2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(affair.attachedToId()).contains(tor2.id());
        assertThat(tor2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Edge holder burns Edge to burn Tragic Love Affair
        t.game().view().setEdgeHolder(t.alice().id());
        t.chooseAction(t.alice(), "102006:burn_edge", t.alice(), affair);
        assertThat(t.game().view().hasEdge(t.alice().id())).isFalse();
        assertThat(affair.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void transcendentLaibon_burnOptionAyeOrunAutoBurnAndBlockSurcharge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_GURUHI_7, 5); // cap 7
        CardView aye1 = t.attachInPlayCard(t.alice(), laibon, CARD_AYE);
        t.attachInPlayCard(t.alice(), laibon, CARD_AYE);
        t.attachInPlayCard(t.alice(), laibon, CARD_AYE);
        t.attachInPlayCard(t.alice(), laibon, CARD_ORUN);
        t.attachInPlayCard(t.alice(), laibon, CARD_ORUN);
        t.attachInPlayCard(t.alice(), laibon, CARD_ORUN);

        // [LSJ 20110611-2]: Table-wide Burn Option — NOT burnable by Bob while Alice has a ready 3-Aye/3-Orun Laibon
        CardView bobTrans = t.spawnHandCard(t.bob(), "102009");
        t.enterUnlockPhase(t.bob());
        assertThat(isActionUsable(t, StandardGameActions.BURN_OPTION_DISCARD, bobTrans, bobTrans)).isFalse();

        // Alice plays Transcendent Laibon on laibon
        CardView trans = t.spawnHandCard(t.alice(), "102009");
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), trans, Arg.of(Attributes.TARGET_MINION, laibon));
        assertThat(trans.attachedToId()).contains(laibon.id());

        // Unlock phase: mandatory player-ordered action gives host +1 blood
        int bloodBefore = laibon.optionalInteger(Attributes.BLOOD, 0);
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "102009:unlock_gain_blood", t.alice(), trans);
        assertThat(laibon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore + 1);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // Younger vampire (cap 3) attempting to block host must burn 1 blood
        CardView youngerBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), laibon);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), youngerBlocker);
        assertThat(youngerBlocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.resolveHandStrikeCombat();

        // Removing one Aye drops below 3 -> Transcendent Laibon auto-burns AND Bob's Burn Option becomes usable
        StandardGameActions.burnPermanentToAshHeap(t.game(), aye1);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(trans.region()).isEqualTo(Region.ASH_HEAP);
        t.enterUnlockPhase(t.bob());
        assertThat(isActionUsable(t, StandardGameActions.BURN_OPTION_DISCARD, bobTrans, bobTrans)).isTrue();
    }

    @Test
    void theTreatment_bleederTrackingUnlockDamageWhilePrinceAndBurnAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_RAVNOS_8, 8);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 8);
        CardView treatment = t.spawnHandCard(t.alice(), "102017");

        // Cannot play before Bob's Prince has bled Alice
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.usableActions(treatment, t.alice())).isEmpty();

        // Bob's Prince successfully bleeds Alice
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobPrince);
        t.resolveCurrentActionUnblocked();

        // Alice plays The Treatment on bobPrince (1 pool)
        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), treatment, Arg.of(Attributes.TARGET_MINION, bobPrince));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(treatment.attachedToId()).contains(bobPrince.id());

        // Bob's unlock phase: bobPrince unlocks and takes 1 unpreventable environmental damage
        bobPrince.set(Attributes.LOCKED, true);
        int princeBloodBefore = bobPrince.optionalInteger(Attributes.BLOOD, 0);
        t.enterUnlockPhase(t.bob());
        assertThat(bobPrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(princeBloodBefore - 1);

        // Host Prince burns The Treatment as a (D) action
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "102017:burn", bobPrince, treatment);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(treatment.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void treatyOfLaibach_ministryAndTremereDynamicDisciplineOverride() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ministryInf = t.spawnVampire(t.alice(), VAMP_MINISTRY_6_SER, 6);        // ser (inf), no tha
        CardView ministrySup = t.spawnVampire(t.alice(), VAMP_MINISTRY_10_SER_SUP, 10);  // SER (sup), no tha
        CardView tremereSup = t.spawnVampire(t.alice(), VAMP_TREMERE_7_THA_SUP, 7);      // THA (sup), no ser
        // Ministry vampire with THA (sup) and ser (inf) -> Treaty LOWERS [tha] to inferior ([LSJ 20080205])
        ministryInf.set(Disciplines.BLOOD_SORCERY, DisciplineLevel.SUPERIOR.name());
        CardView treaty = t.spawnHandCard(t.alice(), "102018");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), treaty);
        assertThat(treaty.region()).isEqualTo(Region.IN_PLAY);

        // Ministry [tha] = [ser] (raising AND lowering)
        assertThat(CardRequirements.effectiveDisciplineLevel(ministrySup, Disciplines.BLOOD_SORCERY))
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(CardRequirements.effectiveDisciplineLevel(ministryInf, Disciplines.BLOOD_SORCERY))
                .isEqualTo(DisciplineLevel.INFERIOR);
        // Tremere [ser] = [tha]
        assertThat(CardRequirements.effectiveDisciplineLevel(tremereSup, Disciplines.SERPENTIS))
                .isEqualTo(DisciplineLevel.SUPERIOR);
    }

    @Test
    void tremereConvocation_thaStealthBasicPlaysSupCombatAndMalkavianBurnPenalty() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tremInf = t.spawnVampire(t.alice(), VAMP_TREMERE_4_THA_INF, 4); // basic [tha]
        CardView malk = t.spawnVampire(t.bob(), VAMP_MALKAVIAN_4, 4);
        CardView convocation = t.spawnHandCard(t.alice(), "102020");
        CardView rutorsHand = t.spawnHandCard(t.alice(), CARD_RUTORS_HAND); // [tha] action (+1 base stealth)
        CardView theftOfVitae = t.spawnHandCard(t.alice(), CARD_THEFT_OF_VITAE); // [tha]/[THA] combat card

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), convocation);

        // Tremere gets +1 stealth on [tha] action (Rutor's Hand base 1 + Convocation 1 = 2)
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), tremInf, rutorsHand);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Inferior Rutor's Hand sends the actor to torpor; return tremInf to ready for combat test
        tremInf.moveTo(Region.READY);
        tremInf.set(Attributes.LOCKED, false);

        // Basic [tha] vampire can play [THA] superior combat card (Theft of Vitae [THA] steals 2 blood)
        int tremBloodBefore = tremInf.optionalInteger(Attributes.BLOOD, 0);
        int malkBloodBefore = malk.optionalInteger(Attributes.BLOOD, 0);
        CombatView combat = t.startCombatAtStep(tremInf, malk, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(combat).isNotNull();
        t.playCardAction(t.alice(), theftOfVitae, 1, tremInf);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(malk.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(malkBloodBefore - 2);
        assertThat(tremInf.optionalInteger(Attributes.BLOOD, 0)).isGreaterThanOrEqualTo(tremBloodBefore + 1);

        // Malkavian burning Tremere Convocation gets -1 stealth
        t.enterMinionPhase(t.bob());
        malk.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "102020:burn", malk, convocation);
        assertThat(t.currentAction().stealth()).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();
        assertThat(convocation.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void trueFaith_poolCostDomPreImmunityInfernalCombatAndAutoBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView mortalAlly = t.spawnAlly(t.alice(), CARD_CARLTON, 2);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView infernal = t.spawnVampire(t.bob(), VAMP_INFERNAL_BAALI_7, 7);
        CardView trueFaithAlly = t.spawnHandCard(t.alice(), "102040");
        CardView mindNumb = t.spawnHandCard(t.bob(), CARD_MIND_NUMB); // [pre] directed action

        // Playing True Faith on mortal ally costs 1 pool
        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), trueFaithAlly, Arg.of(Attributes.TARGET_MINION, mortalAlly));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(trueFaithAlly.attachedToId()).contains(mortalAlly.id());

        // Burn first copy and play second copy on a non-mortal vampire -> costs 3 pool
        StandardGameActions.burnPermanentToAshHeap(t.game(), trueFaithAlly);
        CardView trueFaithVamp = t.spawnHandCard(t.alice(), "102040");
        int poolBeforeVamp = t.alice().pool();
        t.playMaster(t.alice(), trueFaithVamp, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(t.alice().pool()).isEqualTo(poolBeforeVamp - 3);
        assertThat(trueFaithVamp.attachedToId()).contains(aliceVamp.id());

        // [pre] directed action (Mind Numb) cannot target host with True Faith (filtered by targeting immunity)
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), t.cards().byId(CARD_MIND_NUMB).gameActionIds().getFirst(), infernal, mindNumb);
        GameActionView mindNumbGa = t.game().view().currentGameAction().orElseThrow();
        assertThat(currentEntityCandidates(mindNumbGa)).doesNotContain(aliceVamp.id());
        t.game().removeGameAction(mindNumbGa.id());

        // Infernal minion cannot block host with True Faith
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), aliceVamp);
        assertThat(bleed.isBlockingForbidden(infernal)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Combat vs infernal: host's hand strike deals aggravated damage and infernal cannot strike host
        aliceVamp.set(Attributes.LOCKED, false);
        CombatView combat = t.startCombatAtStep(aliceVamp, infernal, CombatStep.CHOOSE_STRIKES, t.alice());
        t.passCombatImpulseTo(t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.passCombatImpulseTo(t.bob());
        assertThatThrownBy(() -> t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE))
                .hasMessageContaining("True Faith");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(infernal).damageType()).isEqualTo(DamageType.AGGRAVATED);
        t.finishCombat();

        // Auto-burns on state check if host becomes infernal
        aliceVamp.set(Card.INFERNAL, true);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(trueFaithVamp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void twilightCamp_entersWith4BloodInfluenceAnarchPromptAndMoveBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView unc = t.spawnUncontrolled(t.alice(), VAMP_VENTRUE_3, 2); // cap 3, non-titled, non-Anarch
        CardView camp = t.spawnHandCard(t.alice(), "102049");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), camp);
        assertThat(camp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(camp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Influence out unc -> triggers 102049:make_anarch prompt
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);
        t.chooseAction(t.alice(), StandardGameActions.INFLUENCE_TO, unc);
        t.provideArg(t.alice(), Attributes.AMOUNT, "1");
        t.chooseAction(t.alice(), StandardGameActions.INFLUENCE_OUT, unc);

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id()).isEqualTo("102049:make_anarch");
        t.provideArg(t.alice(), Attributes.OPTION, "MAKE_ANARCH");
        assertThat(unc.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(camp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Move remaining blood via 102049:move_blood -> burns when blood reaches 0
        unc.set(Attributes.BLOOD, 0);
        t.enterMasterPhase(t.alice(), 3);
        for (int i = 0; i < 3; i++) {
            t.chooseAction(t.alice(), "102049:move_blood", t.alice(), camp);
            t.provideArg(t.alice(), Attributes.TARGET_MINION, unc);
        }
        assertThat(unc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(camp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void twoWrongs_redirectsInBlocksDeclinedAndCancelsNextRedirectCard() {
        // 3-player table: Alice -> Bob -> Carol -> Alice.
        // Alice bleeds Carol (Carol's predator is Bob, NOT Alice; Alice's prey is Bob!).
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 8); // has [DOM] for Deflection
        CardView twoWrongs = t.spawnHandCard(t.carol(), "102052");
        t.carol().set(Attributes.MASTER_ACTIONS, 1);
        CardView deflection = t.spawnHandCard(t.bob(), CARD_DEFLECTION);

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), aliceVamp);
        // Aim bleed at Carol (non-prey cross-table bleed)
        bleed.changeTargetPlayer(t.carol().id());
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.carol());

        // Carol plays Two Wrongs in BLOCKS_DECLINED -> redirects bleed to Alice's prey (Bob)
        assertThat(t.usableActions(twoWrongs, t.carol())).isNotEmpty();
        t.playMaster(t.carol(), twoWrongs);

        assertThat(bleed.targetPlayerId()).contains(t.bob().id());
        assertThat(bleed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleed.optionalBoolean(Attributes.TWO_WRONGS_CANCEL_REDIRECT, false)).isTrue();

        // Bob declines blocks and tries to Deflect -> [ANK 20260216] Deflection is auto-canceled!
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());
        int bobPoolBefore = t.bob().pool();
        t.playFirstUsableAction(t.bob(), bobVamp, deflection, Arg.of(Attributes.TARGET_PLAYER, t.carol()));

        // Target remains Bob and marker consumed
        assertThat(bleed.targetPlayerId()).contains(t.bob().id());
        assertThat(bleed.optionalBoolean(Attributes.TWO_WRONGS_CANCEL_REDIRECT, false)).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isLessThan(bobPoolBefore);
    }

    @Test
    void unacceptableAppearance_panderClanShiftNosAntiRushAnd2BloodBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nosAntiVictim = t.spawnVampire(t.bob(), VAMP_NOS_ANTI_4, 4);
        CardView nosAntiRusher = t.spawnVampire(t.alice(), VAMP_NOS_ANTI_ARCHBISHOP_9, 9);
        CardView appearance = t.spawnHandCard(t.alice(), "102055");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), appearance, Arg.of(Attributes.TARGET_MINION, nosAntiVictim));
        assertThat(appearance.attachedToId()).contains(nosAntiVictim.id());
        assertThat(CardRequirements.hasClan(Clan.PANDER).test(t.game(), nosAntiVictim)).isTrue();
        assertThat(CardRequirements.hasClan(Clan.NOSFERATU_ANTITRIBU).test(t.game(), nosAntiVictim)).isFalse();

        // Any Nosferatu antitribu can enter combat with attached vampire via 102055:enter_combat
        t.enterMinionPhase(t.alice());
        assertThat(isActionUsable(t, "102055:enter_combat", appearance, nosAntiRusher)).isTrue();
        t.playAction(t.alice(), "102055:enter_combat", nosAntiRusher, appearance,
                Arg.of(Attributes.TARGET_MINION, nosAntiVictim));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.resolveHandStrikeCombat();

        // Host can burn Unacceptable Appearance paying 2 blood
        t.enterMinionPhase(t.bob());
        nosAntiVictim.set(Attributes.BLOOD, 4);
        nosAntiVictim.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "102055:burn", nosAntiVictim, appearance);
        t.resolveCurrentActionUnblocked();
        assertThat(appearance.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(nosAntiVictim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void unity_recyclesTwoImbuedCardsAndCutsLibrary() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_VISIONARY_IMBUED_4, 4);
        CardView unity = t.spawnHandCard(t.alice(), "102074");
        fillHand(t, t.alice());
        t.spawnHandCard(t.alice(), CARD_VILLEIN); // keep hand >= 7 so playing unity does not draw libA/libB
        CardView libA = t.spawnLibraryCard(t.alice(), CARD_VILLEIN);
        CardView libB = t.spawnLibraryCard(t.alice(), CARD_AYE);
        CardView ashConv = t.spawnAshHeapCard(t.alice(), CARD_SECOND_SIGHT);
        CardView ashPow = t.spawnAshHeapCard(t.alice(), CARD_VIGILANCE);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), unity);
        assertThat(unity.region()).isEqualTo(Region.IN_PLAY);

        // Recycle 2 Imbued cards to top ([ashConv, ashPow, libA, libB]) then cut by 1 -> [ashPow, libA, libB, ashConv]
        int poolBefore = t.alice().pool();
        t.chooseAction(t.alice(), "102074:recycle", t.alice(), unity);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashConv.id() + "," + ashPow.id());
        t.provideArg(t.alice(), Attributes.AMOUNT, "1");

        assertThat(unity.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        t.alice().reconcile();
        assertThat(t.alice().library().stream().map(View::id))
                .containsExactly(ashPow.id(), libA.id(), libB.id(), ashConv.id());
    }

    // =========================================================================
    // 5. All 13 Trophy Cards (102027–102039) & Red List Trophy Engine
    // =========================================================================

    @Test
    void trophyEngine_movesUnattachedInPlayTrophyIncludingOpponentsAndEnforcesReveredMax1() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView killer = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView redListVictim = t.spawnVampire(t.bob(), VAMP_RED_LIST_9, 9);

        // Bob plays Trophy: Revered unattached in play
        CardView bobTrophy = t.spawnHandCard(t.bob(), "102037");
        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), bobTrophy);
        assertThat(bobTrophy.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobTrophy.controllerId()).isEqualTo(t.bob().id());

        // Alice burns Red List vampire -> can steal Bob's unattached in-play Trophy!
        triggerRedListSearch(t, killer, redListVictim);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobTrophy);

        assertThat(bobTrophy.attachedToId()).contains(killer.id());
        assertThat(bobTrophy.controllerId()).isEqualTo(t.alice().id());
        assertThat(killer.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        // Max 1 Trophy: Revered per vampire -> second copy is NOT eligible for killer
        CardView secondRevered = t.spawnLibraryCard(t.alice(), "102037");
        boolean openedSecond = StandardMinionLifecycleActions.openRedListTrophySearchIfApplicable(
                t.game(), killer, redListVictim);
        assertThat(openedSecond).isFalse();
        assertThat(secondRevered.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void trophyDiablerie_retrievedBeforeBloodHuntPreventsBloodHuntPassiveStealthAndBurns() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView diablerist = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView redListTorpor = t.spawnTorporVampire(t.bob(), VAMP_RED_LIST_9, 2);
        CardView trophyDiab = t.spawnLibraryCard(t.alice(), "102029");

        // Pre-verify passive +2 stealth when attached during a diablerie action
        CardView preTrophy = t.attachInPlayCard(t.alice(), diablerist, "102029");
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, diablerist, null,
                Arg.of(Attributes.TARGET_MINION, redListTorpor));
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        // Remove preTrophy so we test [LSJ 20050222] retrieval BEFORE Blood Hunt
        StandardGameActions.burnPermanentToAshHeap(t.game(), preTrophy);

        t.resolveCurrentActionUnblocked();

        // [LSJ 20050222]: Red List Trophy search opens BEFORE Blood Hunt referendum!
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id())
                .isEqualTo(StandardGameActions.RED_LIST_SEARCH_TROPHY);

        // Retrieve Trophy: Diablerie -> Blood Hunt is prevented AND all copies burn at end of action
        t.provideArg(t.alice(), Attributes.TARGET_CARD, trophyDiab);
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(trophyDiab.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void trophyChosen_keepVsBurnAndSeraphForExistingBlackHand() {
        // Case 1: Non-Black Hand vampire keeps -> +4 blood capped, Sabbat, unlock, Black Hand (not Seraph)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView killer1 = t1.spawnVampire(t1.alice(), VAMP_VENTRUE_6, 1);
        killer1.set(Attributes.LOCKED, true);
        CardView redList1 = t1.spawnVampire(t1.bob(), VAMP_RED_LIST_9, 9);
        CardView chosen1 = t1.spawnLibraryCard(t1.alice(), "102027");

        triggerRedListSearch(t1, killer1, redList1);
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, chosen1);
        assertThat(t1.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102027:choose_effect");
        t1.provideArg(t1.alice(), Attributes.OPTION, "KEEP");

        assertThat(killer1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(killer1.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(killer1.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(CardRequirements.isBlackHand().test(t1.game(), killer1)).isTrue();
        assertThat(killer1.booleanValue(Card.SERAPH, false).value()).isFalse();

        // Case 2: Already Black Hand vampire keeps -> becomes Seraph
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bhKiller = t2.spawnVampire(t2.alice(), VAMP_BLACK_HAND, 4);
        CardView redList2 = t2.spawnVampire(t2.bob(), VAMP_RED_LIST_9, 9);
        CardView chosen2 = t2.spawnLibraryCard(t2.alice(), "102027");
        triggerRedListSearch(t2, bhKiller, redList2);
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, chosen2);
        t2.provideArg(t2.alice(), Attributes.OPTION, "KEEP");
        assertThat(bhKiller.booleanValue(Card.SERAPH, false).value()).isTrue();

        // Case 3: Burn choice -> burns Trophy: Chosen with NO blood/sect/unlock effect ([LSJ 20070309-1])
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView killer3 = t3.spawnVampire(t3.alice(), VAMP_VENTRUE_6, 1);
        killer3.set(Attributes.LOCKED, true);
        CardView redList3 = t3.spawnVampire(t3.bob(), VAMP_RED_LIST_9, 9);
        CardView chosen3 = t3.spawnLibraryCard(t3.alice(), "102027");
        triggerRedListSearch(t3, killer3, redList3);
        t3.provideArg(t3.alice(), Attributes.TARGET_CARD, chosen3);
        t3.provideArg(t3.alice(), Attributes.OPTION, "BURN");
        assertThat(chosen3.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(killer3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(killer3.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);
        assertThat(killer3.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void trophyClanRespectAndTrophyDiscipline_choiceAndPassiveEffects() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView killer = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 3);
        CardView ventrueBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);
        CardView redList = t.spawnVampire(t.bob(), VAMP_RED_LIST_9, 9);

        // Trophy: Clan Respect via Red List search -> opens 102028:choose_clan -> Ventrue cannot block
        CardView clanRespect = t.spawnLibraryCard(t.alice(), "102028");
        triggerRedListSearch(t, killer, redList);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, clanRespect);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102028:choose_clan");
        t.provideArg(t.alice(), Attributes.CLAN, "Ventrue");
        assertThat(clanRespect.optionalString(Attributes.TROPHY_CLAN_RESPECT)).contains("Ventrue");

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), killer);
        assertThat(bleed.isBlockingForbidden(ventrueBlocker)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Trophy: Discipline via Red List search -> opens 102030:choose_discipline -> grants superior [OBF]
        CardView trophyDisc = t.spawnLibraryCard(t.alice(), "102030");
        triggerRedListSearch(t, killer, redList);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, trophyDisc);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102030:choose_discipline");
        t.provideArg(t.alice(), Attributes.OPTION, Disciplines.OBFUSCATE);
        assertThat(CardRequirements.effectiveDisciplineLevel(killer, Disciplines.OBFUSCATE))
                .isEqualTo(DisciplineLevel.SUPERIOR);
    }

    @Test
    void trophyDomainHuntingGroundLibraryNoQuestionsAndSafePassage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView redList = t.spawnVampire(t.bob(), VAMP_RED_LIST_9, 9);

        // Trophy: Hunting Ground (102032): +2 blood during unlock phase (max 1 HG per vamp)
        CardView hg = t.attachInPlayCard(t.alice(), aliceVamp, "102032");
        t.enterUnlockPhase(t.alice());
        t.chooseAction(t.alice(), "102032:gain_blood", aliceVamp, hg);
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(t.usableActions(hg, aliceVamp)).isEmpty();

        // Trophy: Library (102033): +2 hand size while ready, 0 while in torpor, max 2 enforced
        int baseHandSize = t.alice().effectiveHandSize();
        CardView lib1 = t.attachInPlayCard(t.alice(), aliceVamp, "102033");
        CardView lib2 = t.attachInPlayCard(t.alice(), aliceVamp, "102033");
        assertThat(t.alice().effectiveHandSize()).isEqualTo(baseHandSize + 4);
        // Max 2 enforced in Red List search
        t.spawnLibraryCard(t.alice(), "102033");
        assertThat(StandardMinionLifecycleActions.openRedListTrophySearchIfApplicable(
                t.game(), aliceVamp, redList)).isFalse();
        // In torpor: +0 hand size
        aliceVamp.moveTo(Region.TORPOR);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(baseHandSize);
        aliceVamp.moveTo(Region.READY);
        StandardGameActions.burnPermanentToAshHeap(t.game(), lib1);
        StandardGameActions.burnPermanentToAshHeap(t.game(), lib2);

        // Trophy: Safe Passage (102038): host immune to other players' actions while ready
        CardView safePassage = t.attachInPlayCard(t.alice(), aliceVamp, "102038");
        assertThat(CardRequirements.isMinionImmuneToOtherPlayerAction(t.bob().id(), aliceVamp)).isTrue();
        StandardGameActions.burnPermanentToAshHeap(t.game(), safePassage);

        // Trophy: No Questions (102034): 2 counters on move, once-per-action unblockable, burns at 0
        CardView noQ = t.spawnLibraryCard(t.alice(), "102034");
        triggerRedListSearch(t, aliceVamp, redList);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, noQ);
        assertThat(noQ.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        t.enterMinionPhase(t.alice());
        ActionView bleed1 = t.declareBleed(t.alice(), aliceVamp);
        assertThat(isActionUsable(t, "102034:unblockable", noQ, aliceVamp)).isTrue();
        t.chooseAction(t.alice(), "102034:unblockable", aliceVamp, noQ);
        assertThat(noQ.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(bleed1.isBlockingForbidden(bobVamp)).isTrue();
        // Once per action
        assertThat(isActionUsable(t, "102034:unblockable", noQ, aliceVamp)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Second use burns Trophy: No Questions cleanly
        aliceVamp.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), aliceVamp);
        t.chooseAction(t.alice(), "102034:unblockable", aliceVamp, noQ);
        assertThat(noQ.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Trophy: Domain (102031): +1 intercept, unlock-block usable in SELECT_BLOCKERS, NOT in BLOCKS_DECLINED
        CardView domain = t.attachInPlayCard(t.bob(), bobVamp, "102031");
        assertThat(bobVamp.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        aliceVamp.set(Attributes.LOCKED, false);
        bobVamp.set(Attributes.LOCKED, true);
        t.declareBleed(t.alice(), aliceVamp);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        assertThat(isActionUsable(t, "102031:unlock_block", domain, bobVamp)).isTrue();
        t.declineBlocks(t.bob());
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        assertThat(isActionUsable(t, "102031:unlock_block", domain, bobVamp)).isFalse();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void trophyProgenyRetainersAndWealth() {
        // 1. Trophy: Progeny (102035) on non-sterile killer + Discipline search + crypt burn rule
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView killer = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView redList = t.spawnVampire(t.bob(), VAMP_RED_LIST_9, 9);
        CardView progeny = t.spawnLibraryCard(t.alice(), "102035");
        CardView obf = t.spawnAshHeapCard(t.alice(), CARD_OBFUSCATE);

        triggerRedListSearch(t, killer, redList);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, progeny);
        assertThat(progeny.region()).isEqualTo(Region.READY);
        assertThat(progeny.optionalBoolean(Attributes.PROGENY_VAMPIRE, false)).isTrue();
        assertThat(progeny.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(2);
        assertThat(progeny.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(CardRequirements.hasClan(Clan.VENTRUE).test(t.game(), progeny)).isTrue();

        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102035:choose_discipline_card");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, obf);
        assertThat(obf.attachedToId()).contains(progeny.id());
        assertThat(CardRequirements.hasDiscipline("obf").test(t.game(), progeny)).isTrue();

        // [LSJ 20041201-2]: Attempting to move Trophy: Progeny to CRYPT burns it to ASH_HEAP
        progeny.moveTo(Region.CRYPT);
        assertThat(progeny.region()).isEqualTo(Region.ASH_HEAP);

        // Sterile killer (Pavlo) does NOT turn Trophy: Progeny into a vampire
        CardView sterileKiller = t.spawnVampire(t.alice(), VAMP_STERILE_BB_4, 4);
        CardView progeny2 = t.spawnLibraryCard(t.alice(), "102035");
        triggerRedListSearch(t, sterileKiller, redList);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, progeny2);
        assertThat(progeny2.optionalBoolean(Attributes.PROGENY_VAMPIRE, false)).isFalse();

        // 2. Trophy: Retainers (102036): unlock-phase direct employ from library
        CardView trophyRet = t.attachInPlayCard(t.alice(), killer, "102036");
        CardView retCard = t.spawnLibraryCard(t.alice(), CARD_GHOUL_RETAINER); // 2 pool, any vampire
        int poolBefore = t.alice().pool();
        t.enterUnlockPhase(t.alice());
        t.chooseAction(t.alice(), "102036:employ_retainer", t.alice(), trophyRet);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, retCard);
        assertThat(retCard.attachedToId()).contains(killer.id());
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        // Once per unlock phase
        assertThat(isActionUsable(t, "102036:employ_retainer", trophyRet, t.alice())).isFalse();

        // 3. Trophy: Wealth (102039): 5 counters on move, PAY_COST equipment payment, burns at 0
        CardView wealth = t.spawnLibraryCard(t.alice(), "102039");
        triggerRedListSearch(t, killer, redList);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, wealth);
        assertThat(wealth.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);

        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM); // Equipment, 2 pool
        t.alice().set(Attributes.POOL, 1); // 1 pool (< 2 cost), payable via Trophy: Wealth!
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), killer, magnum);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        while (t.game().view().currentWindow() != GameWindow.PAY_COST
                && t.game().view().currentAction().isPresent()) {
            UUID imp = t.currentAction().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passActionImpulse(t.player(imp));
        }

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        t.chooseAction(t.alice(), "102039:pay_pool", t.alice(), wealth);
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");
        assertThat(magnum.attachedToId()).contains(killer.id());
        assertThat(t.alice().pool()).isEqualTo(1);
        assertThat(wealth.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Burn when last counter is spent
        wealth.set(Attributes.COUNTERS, 2);
        killer.set(Attributes.LOCKED, false);
        CardView magnum2 = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        t.playFirstUsableAction(t.alice(), killer, magnum2);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        while (t.game().view().currentWindow() != GameWindow.PAY_COST
                && t.game().view().currentAction().isPresent()) {
            UUID imp = t.currentAction().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passActionImpulse(t.player(imp));
        }
        t.chooseAction(t.alice(), "102039:pay_pool", t.alice(), wealth);
        t.provideArg(t.alice(), Attributes.AMOUNT, "2");
        assertThat(wealth.region()).isEqualTo(Region.ASH_HEAP);
    }

    // =========================================================================
    // 6. Key Substantive Defect Fixes (17 Focused Regression Tests)
    // =========================================================================

    @Test
    void suddenReversal_cancelsHandMasterWithoutCorruptingPlayerAndIgnoresInPlayMasterAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceMaster = t.spawnHandCard(t.alice(), "101769"); // Short-Term Investment (1 pool)
        CardView bobSudden = t.spawnHandCard(t.bob(), "101896");
        t.bob().set(Attributes.MASTER_ACTIONS, 1);

        t.enterMasterPhase(t.alice(), 2);
        int alicePoolBefore = t.alice().pool();
        t.chooseAction(t.alice(), t.cards().byId("101769").gameActionIds().getFirst(), t.alice(), aliceMaster);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        // Bob (prey) holds cancel priority first and plays Sudden Reversal -> cancels aliceMaster without corrupting Bob's PlayerView!
        assertThat(t.usableActions(bobSudden, t.bob())).isNotEmpty();
        t.playFirstUsableAction(t.bob(), t.bob(), bobSudden);

        assertThat(aliceMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobSudden.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
        assertThat(t.bob().optionalEnum(Attributes.REGION, Region.class, null)).isNotEqualTo(Region.ASH_HEAP);

        // [RTR 20001020]: In-play .master() action does NOT open CANCEL_WINDOW and cannot be canceled by Sudden Reversal
        CardView slaveAuction = t.spawnInPlayCard(t.alice(), "101802");
        slaveAuction.set(Attributes.BLOOD, 2);
        CardView bobSudden2 = t.spawnHandCard(t.bob(), "101896");
        t.chooseAction(t.alice(), "101802:take_blood", t.alice(), slaveAuction);
        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(slaveAuction.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t.usableActions(bobSudden2, t.bob())).isEmpty();
    }

    @Test
    void storageAnnex_attachesToAnnexUnlimitedExchangesAndStolenReturnToOwner() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView annex = t.spawnHandCard(t.alice(), "101877");
        CardView storedA = t.spawnHandCard(t.alice(), CARD_AYE);
        CardView handB = t.spawnHandCard(t.alice(), CARD_ORUN);
        CardView handC = t.spawnHandCard(t.alice(), CARD_VILLEIN);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), annex, Arg.of(Attributes.TARGET_CARD, storedA));
        // Stored card is attached to Annex (NOT PlayerView!)
        assertThat(storedA.region()).isEqualTo(Region.REMOVED);
        assertThat(storedA.attachedToId()).contains(annex.id());

        // Unlimited exchanges in the same master phase
        t.chooseAction(t.alice(), StandardGameActions.STORAGE_ANNEX_EXCHANGE, t.alice(), annex);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, handB);
        assertThat(storedA.region()).isEqualTo(Region.HAND);
        assertThat(handB.region()).isEqualTo(Region.REMOVED);
        assertThat(handB.attachedToId()).contains(annex.id());

        t.chooseAction(t.alice(), StandardGameActions.STORAGE_ANNEX_EXCHANGE, t.alice(), annex);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, handC);
        assertThat(handB.region()).isEqualTo(Region.HAND);
        assertThat(handC.region()).isEqualTo(Region.REMOVED);

        // Steal Storage Annex -> Bob exchanges handC into Bob's hand, then discarding returns CONTROLLER to OWNER ([PIB 20121220])
        StandardGameActions.transferPermanentControl(t.game(), annex, t.bob());
        assertThat(handC.controllerId()).isEqualTo(t.bob().id());
        CardView bobHand = t.spawnHandCard(t.bob(), CARD_OBFUSCATE);
        t.enterMasterPhase(t.bob(), 1);
        t.chooseAction(t.bob(), StandardGameActions.STORAGE_ANNEX_EXCHANGE, t.bob(), annex);
        t.provideArg(t.bob(), Attributes.TARGET_CARD, bobHand);
        assertThat(handC.region()).isEqualTo(Region.HAND);
        assertThat(handC.controllerId()).isEqualTo(t.bob().id());

        // Moving stolen card to ASH_HEAP restores CONTROLLER to OWNER (Alice)
        handC.moveTo(Region.ASH_HEAP);
        assertThat(handC.controllerId()).isEqualTo(t.alice().id());
        assertThat(handC.ownerId()).isEqualTo(t.alice().id());
    }

    @Test
    void terrifyingVisage_triggersOnFullPassBlockAttemptAndDeclareBlocked() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cathari = t.spawnVampire(t.alice(), VAMP_CATHARI_7, 7);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);
        CardView visage = t.spawnHandCard(t.alice(), "102343");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), visage, Arg.of(Attributes.TARGET_MINION, cathari));
        assertThat(visage.attachedToId()).contains(cathari.id());

        // [ANK 20220116]: Full-pass BLOCK_ATTEMPT -> BLOCKED triggers Terrifying Visage (-1 pool to blocker's controller)
        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), cathari);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passAllActionImpulse();

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        t.resolveHandStrikeCombat();
    }

    @Test
    void tajdid_oncePerGameAndFutureBanuHaqimCanDiablerize() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView existingBh = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM_CURSED_7, 7);
        CardView torporVictim = t.spawnTorporVampire(t.bob(), VAMP_VENTRUE_3, 1);
        CardView tajdid1 = t.spawnHandCard(t.alice(), "101927");
        CardView tajdid2 = t.spawnHandCard(t.alice(), "101927");

        // Before Tajdid: Blood-Cursed Banu Haqim cannot diablerize
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(existingBh, existingBh).stream().map(GameActionDefinition::id))
                .doesNotContain(StandardGameActions.DIABLERIE);

        // Play Tajdid -> sets TAJDID_ACTIVE; second copy unusable (once per game)
        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), tajdid1);
        assertThat(t.game().view().optionalBoolean(Attributes.TAJDID_ACTIVE, false)).isTrue();
        assertThat(t.usableActions(tajdid2, t.alice())).isEmpty();

        // Future Blood-Cursed Banu Haqim entering play AFTER Tajdid can diablerize!
        CardView futureBh = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM_CURSED_4, 4);
        t.enterMinionPhase(t.alice());
        assertThat(isActionUsable(t, StandardGameActions.DIABLERIE, null, futureBh)).isTrue();
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, futureBh, null,
                Arg.of(Attributes.TARGET_MINION, torporVictim));
        t.resolveCurrentActionUnblocked();
        assertThat(torporVictim.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void talonsOfTheDead_plusOneBloodOnCardlessDirectedActionAndWorksOnTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView readyGa = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI_7, 7);
        CardView torporGa = t.spawnTorporVampire(t.alice(), VAMP_GANGREL_ANTI_6, 3);
        CardView talons = t.spawnHandCard(t.alice(), "101933");

        // Can attach to a torpor Gangrel antitribu (while controlling a ready Gangrel antitribu)
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), talons, Arg.of(Attributes.TARGET_MINION, torporGa));
        assertThat(talons.attachedToId()).contains(torporGa.id());

        // Move torporGa to ready (unlocked) and declare cardless directed action (Bleed) -> costs +1 blood!
        torporGa.moveTo(Region.READY);
        torporGa.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        int bloodBefore = torporGa.optionalInteger(Attributes.BLOOD, 0);
        t.declareBleed(t.alice(), torporGa);
        t.resolveCurrentActionUnblocked();
        assertThat(torporGa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        assertThat(readyGa.isInPlay()).isTrue();
    }

    @Test
    void theSecretLibraryOfAlexandria_triggersOnceOnPreyBleedNotOnBlockedBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nos = t.spawnVampire(t.alice(), VAMP_NOSFERATU_5, 5);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);
        CardView lib = t.spawnHandCard(t.alice(), "101708");
        fillHand(t, t.alice());
        t.spawnHandCard(t.alice(), CARD_VILLEIN); // keep hand >= 7 so playing lib does not draw from library
        t.spawnLibraryCard(t.alice(), CARD_VILLEIN);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), lib);

        // Blocked bleed does NOT trigger prompt
        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), nos, t.bob(), bobBlocker);
        t.resolveHandStrikeCombat();
        assertThat(t.game().view().currentGameAction()).isEmpty();

        // Successful prey bleed > 0 triggers 101708:draw_choice once + FRAGMENT_DISCARD_PENDING on DRAW
        nos.set(Attributes.LOCKED, false);
        int handBefore = t.alice().hand().size();
        t.declareBleed(t.alice(), nos);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id()).isEqualTo("101708:draw_choice");

        t.provideArg(t.alice(), Attributes.OPTION, "DRAW");
        t.alice().reconcile();
        assertThat(t.alice().hand().size()).isEqualTo(handBefore + 1);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
    }

    @Test
    void secretPassage_worksWhileHostLockedAndForbiddenInBlockAttempt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_TOREADOR_8, 8); // has [PRE] for Mind Numb
        CardView host = t.spawnVampire(t.bob(), VAMP_VENTRUE_3, 3);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_PRINCE_8, 8);
        CardView passage = t.spawnHandCard(t.bob(), "101710");
        CardView mindNumb = t.spawnHandCard(t.alice(), CARD_MIND_NUMB);

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), passage, Arg.of(Attributes.TARGET_MINION, host));

        // Ready locked host is targeted by a directed action (+1 stealth superior Mind Numb so Bob can cease block)
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), mindNumb, 1, actor, Arg.of(Attributes.TARGET_MINION, host));
        host.set(Attributes.LOCKED, true);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());

        // Usable in SELECT_BLOCKERS while host is locked
        assertThat(isActionUsable(t, "101710:cancel_action", passage, t.bob())).isTrue();

        // NOT usable in BLOCK_ATTEMPT
        t.declareBlock(t.bob(), bobBlocker);
        assertThat(isActionUsable(t, "101710:cancel_action", passage, t.bob())).isFalse();
        t.ceaseBlock(t.bob());

        // Back in SELECT_BLOCKERS: burning Secret Passage makes directed action fail
        t.passActionImpulseTo(t.bob());
        t.chooseAction(t.bob(), "101710:cancel_action", t.bob(), passage);
        assertThat(passage.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void sermonOfCaine_splitsBloodAcrossMultipleRecipients() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView donor = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView rec1 = t.spawnVampire(t.alice(), VAMP_VENTRUE_3, 0);
        CardView rec2 = t.spawnVampire(t.alice(), VAMP_VENTRUE_PRINCE_8, 0);
        CardView sermon = t.spawnHandCard(t.alice(), "101726");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), sermon,
                Arg.of(Attributes.TARGET_MINION, donor),
                Arg.of(Attributes.TARGET_MINION_2, rec1),
                Arg.of(Attributes.AMOUNT, "2"));

        assertThat(donor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(rec1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101726:continue_move");

        t.provideArg(t.alice(), Attributes.OPTION, "MOVE");
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101726:move_more");
        t.provideArg(t.alice(), Attributes.TARGET_MINION_2, rec2);
        t.provideArg(t.alice(), Attributes.AMOUNT, "3");

        assertThat(donor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(rec2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void spiritSummoningChamber_failToFindAndFragmentDiscardPending() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tremAnti = t.spawnVampire(t.alice(), VAMP_TREMERE_ANTI_6, 5);
        CardView chamber = t.spawnHandCard(t.alice(), "101849");
        fillHand(t, t.alice());
        t.spawnHandCard(t.alice(), CARD_VILLEIN); // keep hand >= 7 so playing chamber does not draw thaAction
        CardView thaAction = t.spawnLibraryCard(t.alice(), CARD_RUTORS_HAND);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), chamber);

        // Fail-to-find (empty TARGET_CARD): still locks, pays 1 blood, does NOT set FRAGMENT_DISCARD_PENDING
        t.chooseAction(t.alice(), "101849:search", t.alice(), chamber);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, tremAnti);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, "");
        assertThat(chamber.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(tremAnti.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(thaAction.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isFalse();

        // Successful search: moves card to hand AND sets FRAGMENT_DISCARD_PENDING afterward
        chamber.set(Attributes.LOCKED, false);
        t.chooseAction(t.alice(), "101849:search", t.alice(), chamber);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, tremAnti);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, thaAction);
        assertThat(thaAction.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
    }

    @Test
    void spontaneousPower_disciplineCardOnlyInPlayAndWorksOnTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torporVamp = t.spawnTorporVampire(t.alice(), VAMP_VENTRUE_3, 2);
        CardView inLib = t.spawnLibraryCard(t.alice(), "101855");
        CardView inHand = t.spawnHandCard(t.alice(), "101855");

        // NOT a Discipline card in library or hand
        assertThat(StandardMinionLifecycleActions.isDisciplineCard(inLib)).isFalse();
        assertThat(StandardMinionLifecycleActions.isDisciplineCard(inHand)).isFalse();

        // Can be played on torpor vampire; once attached in play, IS a Discipline card
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), inHand,
                Arg.of(Attributes.TARGET_MINION, torporVamp),
                Arg.of(Attributes.OPTION, Disciplines.OBFUSCATE));
        assertThat(inHand.attachedToId()).contains(torporVamp.id());
        assertThat(StandardMinionLifecycleActions.isDisciplineCard(inHand)).isTrue();
        assertThat(CardRequirements.hasDiscipline("obf").test(t.game(), torporVamp)).isTrue();
    }

    @Test
    void stPatricksCathedral_reordersTop3FirstThenKeepOrBottomChoice() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_SABBAT_LASOMBRA_9, 9);
        CardView c1 = t.spawnLibraryCard(t.alice(), CARD_AYE);
        CardView c2 = t.spawnLibraryCard(t.alice(), CARD_ORUN);
        CardView c3 = t.spawnLibraryCard(t.alice(), CARD_VILLEIN);
        CardView c4 = t.spawnLibraryCard(t.alice(), CARD_OBFUSCATE);
        CardView cathedral = t.spawnHandCard(t.alice(), "102390");
        fillHand(t, t.alice());
        t.spawnHandCard(t.alice(), CARD_VILLEIN); // keep hand >= 7 so playing cathedral does not draw c1-c4

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), cathedral);

        // Verify prompt argument order: TARGET_CARD_2 (reorder) BEFORE OPTION (keep/bottom)
        GameActionDefinition scryDef = t.game().gameActionDefinitions().findById("102390:scry").orElseThrow();
        assertThat(scryDef.arguments().get(0).name()).isEqualTo(Attributes.TARGET_CARD_2);
        assertThat(scryDef.arguments().get(1).name()).isEqualTo(Attributes.OPTION);

        t.enterUnlockPhase(t.alice());
        t.chooseAction(t.alice(), "102390:scry", t.alice(), cathedral);
        t.provideArg(t.alice(), Attributes.TARGET_CARD_2, c3.id() + "," + c1.id() + "," + c2.id());
        t.provideArg(t.alice(), Attributes.OPTION, "MOVE_BOTTOM");

        t.alice().reconcile();
        assertThat(t.alice().library().stream().map(View::id))
                .containsExactly(c4.id(), c3.id(), c1.id(), c2.id());
    }

    @Test
    void striga_nonDisciplineInfernalOnlyAndAutoBurnsIfNotInfernal() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nonInfernal = t.spawnVampire(t.alice(), VAMP_VENTRUE_6, 6);
        CardView striga = t.spawnHandCard(t.alice(), "101884");

        // Non-discipline card
        assertThat(StandardMinionLifecycleActions.isDisciplineCard(striga)).isFalse();

        // Unusable with only non-infernal vampires
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.usableActions(striga, t.alice())).isEmpty();

        // Attaches to infernal vampire
        CardView infernal = t.spawnVampire(t.alice(), VAMP_INFERNAL_BAALI_7, 7);
        t.playMaster(t.alice(), striga, Arg.of(Attributes.TARGET_MINION, infernal));
        assertThat(striga.attachedToId()).contains(infernal.id());
        assertThat(StandardMinionLifecycleActions.isDisciplineCard(striga)).isFalse();
        assertThat(CardRequirements.hasDiscipline("str").test(t.game(), infernal)).isTrue();
        assertThat(nonInfernal.isInPlay()).isTrue();

        // Auto-burns on state check when host ceases to be infernal
        infernal.set(Card.INFERNAL, false);
        GameEventHandler.enqueueCheckGameState(t.game());
        t.game().handleAllEvents();
        assertThat(striga.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void tabrizAssembly_nonLockingOncePerUnlockAndWorksOnTorporTrueBrujah() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_TRUE_BRUJAH_9, 9);
        CardView torporTb = t.spawnTorporVampire(t.alice(), VAMP_TRUE_BRUJAH_9, 2);
        CardView tabriz = t.spawnHandCard(t.alice(), "101924");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), tabriz);

        t.enterUnlockPhase(t.alice());
        t.chooseAction(t.alice(), "101924:gain_blood", t.alice(), tabriz);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, torporTb);

        assertThat(torporTb.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        // Does NOT lock itself, but is once-per-unlock
        assertThat(tabriz.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(isActionUsable(t, "101924:gain_blood", tabriz, t.alice())).isFalse();
    }

    @Test
    void thickerThanBlood_sameCircleUniqueOnlyAndRejectsContest() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView terry = t.spawnVampire(t.alice(), VAMP_BB_CHICAGO_5, 5);      // Chicago, G2
        CardView tomUnc = t.spawnUncontrolled(t.alice(), VAMP_BB_CHICAGO_3, 2); // Chicago, G2 (same circle!)
        CardView trumanUnc = t.spawnUncontrolled(t.alice(), VAMP_BB_TORRANCE_6, 2); // Torrance, G2 (same group, DIFFERENT circle!)
        CardView newBloodUnc = t.spawnUncontrolled(t.alice(), VAMP_BB_NEW_BLOOD, 1); // non-unique!
        CardView thicker = t.spawnHandCard(t.alice(), "101969");

        // Contest check: if Bob already has Tom in play, Alice cannot choose Tom
        CardView bobTom = t.spawnVampire(t.bob(), VAMP_BB_CHICAGO_3, 3);
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.usableActions(thicker, t.alice())).isEmpty();

        // Remove Bob's Tom -> now only tomUnc is an eligible candidate (NOT trumanUnc, NOT newBloodUnc)
        bobTom.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        t.chooseAction(t.alice(), t.cards().byId("101969").gameActionIds().getFirst(), t.alice(), thicker);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, terry);
        GameActionView ga = t.game().view().currentGameAction().orElseThrow();
        List<UUID> candidates = currentEntityCandidates(ga);
        assertThat(candidates).containsExactly(tomUnc.id())
                .doesNotContain(trumanUnc.id(), newBloodUnc.id());

        t.provideArg(t.alice(), Attributes.TARGET_CARD, tomUnc);
        t.passCancelWindow();
        assertThat(tomUnc.region()).isEqualTo(Region.READY);
        assertThat(tomUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void towerOfLondon_triggersOnOpponentsSuccessfulNecAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.bob(), VAMP_GIOVANNI_6, 6);
        CardView aliceNecVamp = t.spawnVampire(t.alice(), VAMP_GIOVANNI_6, 6);
        CardView tower = t.spawnHandCard(t.bob(), "102001");
        CardView exNihilo = t.spawnHandCard(t.alice(), CARD_EX_NIHILO); // [nec] action

        t.enterMasterPhase(t.bob(), 1);
        t.playMaster(t.bob(), tower);

        // Alice (opponent!) resolves a [nec] action -> opens 102001:lock_pool prompt for Bob!
        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), aliceNecVamp, exNihilo);
        t.resolveCurrentActionUnblocked();

        assertThat(t.game().view().currentGameAction()).isPresent();
        GameActionView prompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(prompt.definition().id()).isEqualTo("102001:lock_pool");
        assertThat(prompt.controllerId()).isEqualTo(t.bob().id());

        t.provideArg(t.bob(), Attributes.OPTION, "LOCK");
        assertThat(tower.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);
    }

    @Test
    void toyChestTest_rejectsOlderTurnAndEverContestedBurnsNewSabbatUnder4() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_SABBAT_LASOMBRA_9, 9);
        // Turn 1: oldSabbat enters play
        CardView oldSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_LASOMBRA_2, 2);
        oldSabbat.set(Attributes.ENTERED_PLAY_TURN, 1);

        // Alice finishes turn 1 (LAST_TURN_NUMBER = 1), now turn 3
        t.alice().set(Attributes.LAST_TURN_NUMBER, 1);
        t.game().view().set(Attributes.ROUND, 3);

        // Contested Sabbat < 4 entered on turn 2 (rejected because EVER_CONTESTED = true)
        CardView contestedSabbat = t.spawnVampire(t.bob(), VAMP_BB_CHICAGO_3, 3);
        contestedSabbat.set(Attributes.ENTERED_PLAY_TURN, 2);
        contestedSabbat.set(Attributes.EVER_CONTESTED, true);

        // Eligible Sabbat < 4 entered on turn 2, never contested
        CardView freshSabbat = t.spawnVampire(t.bob(), VAMP_BB_NEW_BLOOD, 2);
        freshSabbat.set(Attributes.ENTERED_PLAY_TURN, 2);
        freshSabbat.set(Attributes.EVER_CONTESTED, false);

        CardView toyChest = t.spawnHandCard(t.alice(), "102002");
        t.enterMasterPhase(t.alice(), 1);
        t.chooseAction(t.alice(), t.cards().byId("102002").gameActionIds().getFirst(), t.alice(), toyChest);
        GameActionView ga = t.game().view().currentGameAction().orElseThrow();
        List<UUID> candidates = currentEntityCandidates(ga);
        assertThat(candidates).containsExactly(freshSabbat.id())
                .doesNotContain(oldSabbat.id(), contestedSabbat.id());

        t.provideArg(t.alice(), Attributes.TARGET_MINION, freshSabbat);
        t.passCancelWindow();
        assertThat(freshSabbat.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void saulotsArchetypes_restrictedToAttachedSalubriOnly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView salubri1 = t.spawnVampire(t.alice(), VAMP_SALUBRI_6, 6);
        CardView salubri2 = t.spawnVampire(t.alice(), VAMP_SALUBRI_7, 7);
        CardView enemy = t.spawnVampire(t.bob(), VAMP_VENTRUE_6, 6);

        // 1. Saulot's Avenging Fist (102257): rush usable ONLY by attached Salubri
        CardView fist = t.attachInPlayCard(t.alice(), salubri1, "102257");
        t.enterMinionPhase(t.alice());
        assertThat(isActionUsable(t, StandardGameActions.SAULOTS_AVENGING_FIST_RUSH, fist, salubri1)).isTrue();
        assertThat(isActionUsable(t, StandardGameActions.SAULOTS_AVENGING_FIST_RUSH, fist, salubri2)).isFalse();

        // 2. Saulot's Healing Touch (102259): heal usable ONLY by attached Salubri
        CardView touch = t.attachInPlayCard(t.alice(), salubri1, "102259");
        assertThat(isActionUsable(t, StandardGameActions.SAULOTS_HEALING_TOUCH_HEAL, touch, salubri1)).isTrue();
        assertThat(isActionUsable(t, StandardGameActions.SAULOTS_HEALING_TOUCH_HEAL, touch, salubri2)).isFalse();

        // 3. Saulot's Guiding Wisdom (102258): end combat usable ONLY by attached Salubri
        CardView wisdom = t.attachInPlayCard(t.alice(), salubri1, "102258");
        CombatView combat = t.startCombatAtStep(salubri2, enemy, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(combat).isNotNull();
        assertThat(isActionUsable(t, StandardGameActions.SAULOTS_GUIDING_WISDOM_END_COMBAT, wisdom, salubri1)).isTrue();
        assertThat(isActionUsable(t, StandardGameActions.SAULOTS_GUIDING_WISDOM_END_COMBAT, wisdom, salubri2)).isFalse();
        t.resolveHandStrikeCombat();
    }
}
