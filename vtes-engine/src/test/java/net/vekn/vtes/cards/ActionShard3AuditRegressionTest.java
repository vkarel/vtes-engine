package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 3
 * ({@code ActionCardsEtoG.java}: all 66 cards, {@code Earth-Feeder} through {@code Guard Duty}),
 * verifying zero remaining stubs and end-to-end rules behavior for all 23 newly implemented stubs
 * and key remediated defects.
 */
class ActionShard3AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_SER_SUP_6 = "200057";      // Allonzo Montoya (OBF SER ani aus, cap 6)
    private static final String VAMP_NAGARAJA_7 = "200119";     // Anu Diptinatpa (Nagaraja, DOM NEC aus vic, cap 7)
    private static final String VAMP_POT_PRE_10 = "201733";     // Aaradhya (Sabbat Cardinal, ANI DOM FOR POT PRE, cap 10)
    private static final String VAMP_QUI_SUP_7 = "200007";      // Abid bin Haji (AUS CEL OBF QUI, cap 7)
    private static final String VAMP_NEC_SUP_6 = "200019";      // Agaitas (Harbinger of Skulls, AUS NEC for, cap 6)
    private static final String VAMP_CHI_SUP_8 = "200050";      // Alexis Sorokin (CEL CHI OBF PRO for, cap 8)
    private static final String VAMP_ANARCH_BARON_8 = "201664"; // Adrino Manauara (Anarch Baron, ANI DOM PRO pot, cap 8)
    private static final String VAMP_ANARCH_9 = "200030";       // Aisha az-Zahra (Anarch, AUS CEL PRE obf qui, cap 9)
    private static final String VAMP_GURUHI_7 = "200130";       // Aren, Priest of Eshu (Guruhi Laibon, POT PRE ani obf, cap 7)
    private static final String VAMP_LAIBON_3 = "200141";       // Arriette Sylla (Laibon, POT, cap 3)
    private static final String VAMP_TEM_SUP_8 = "200037";      // Al-Muntaqim (True Brujah, FOR POT TEM obf pre, cap 8)
    private static final String VAMP_SABBAT_4 = "200002";       // Aaron Bathurst (Sabbat Nosferatu anti, cap 4)
    private static final String VAMP_GANGREL_8 = "200131";      // Ariadne (Gangrel, ANI FOR PRO chi, cap 8)
    private static final String VAMP_GANGREL_3 = "200077";      // Anastasia Grey (Gangrel, ani pro, cap 3)
    private static final String VAMP_MYT_POT_9 = "200914";      // Marconius (Kiasyd, DOM MYT OBT pot, cap 9)
    private static final String VAMP_BAALI_9 = "200104";        // Annazir (Baali Infernal, DAI OBF POT PRE, cap 9)
    private static final String VAMP_PRINCE_8 = "201529";       // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_SERAPH_10 = "200124";      // Appius Claudius Corvus (Sabbat Seraph, cap 10)
    private static final String VAMP_TZIMISCE_7 = "201587";     // Branimira (Anarch/Sabbat Tzimisce — check below)
    private static final String VAMP_FOR_SUP_8 = "200224";      // Brunhilde (FOR, cap 8)
    private static final String VAMP_THA_DOM_7 = "200025";      // Aidan Lyle (AUS CHI THA dom, cap 7)
    private static final String VAMP_SMALL_3 = "200089";        // Angel Chavarria (Independent, THN, cap 3)
    private static final String VAMP_MEDIUM_5 = "200286";       // Colin (cap 5)

    // Verified KRCG library IDs
    private static final String ALLY_MORTAL = "102217";         // 47th Street Royals (Mortal ally)
    private static final String EQUIP_BASEBALL_BAT = "100137";  // Baseball Bat (Melee weapon)
    private static final String EQUIP_BLOOD_SHIELD = "100209";  // Blood Shield (Unique equipment)
    private static final String EQUIP_MAGNUM = "100001";        // .44 Magnum (Non-unique equipment)
    private static final String MASTER_SECURE_HAVEN = "101711"; // Secure Haven (Haven Location)
    private static final String MASTER_HACKERSPACE = "100876";  // Hackerspace (Location)
    private static final String MASTER_MALEFICIA = "101153";    // Maleficia (Master skill card -> mal/MAL)
    private static final String MASTER_BLOOD_DOLL = "100198";   // Blood Doll
    private static final String EVENT_GEHENNA = "100074";       // Anthelios, The Red Star (Gehenna)
    private static final String COMBAT_CLAWS = "100356";        // Claws of the Dead ([pro] combat card)
    private static final String COMBAT_EARTH_MELD = "100602";   // Earth Meld ([pro] combat card)
    private static final String MOD_MIRROR_WALK = "101223";     // Mirror Walk ([THA] end before combat)
    private static final String MOD_KISS_OF_RA = "101062";      // The Kiss of Ra (cancel before resolution)

    private static final List<String> ALL_66_SHARD3_IDS = List.of(
            "100603", "100611", "100614", "100615", "100625", "100633", "100635", "100637",
            "100640", "100642", "100643", "100647", "100648", "102320", "100650", "100652",
            "100653", "100655", "100658", "100660", "100663", "100665", "100666", "100669",
            "100673", "100701", "100703", "100708", "102248", "100712", "100713", "100714",
            "100715", "100716", "100717", "100718", "100725", "100726", "100727", "100733",
            "100735", "100746", "100747", "100752", "100759", "100768", "100770", "100780",
            "100782", "100786", "100795", "100801", "102290", "100812", "100813", "100816",
            "100827", "100840", "100841", "100845", "100846", "100851", "100852", "100854",
            "100856", "100864");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all66Shard3ActionCardsAreRegisteredWithNonStubDefinitionsAndAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_66_SHARD3_IDS).hasSize(66);
        for (String id : ALL_66_SHARD3_IDS) {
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
        assertThat(t.env().cards().byId("100647").isFrenzy()).isTrue();
        assertThat(t.env().cards().byId("100663").isUnique()).isTrue();
        assertThat(t.env().cards().byId("100812").isUnique()).isTrue();
        assertThat(t.env().cards().byId("100635").isBurnOption()).isTrue();
        assertThat(t.env().cards().byId("100712").hasSubtype("Title")).isTrue();
        assertThat(t.env().cards().byId("100725").get(Card.SECT)).contains("ANARCH");
        assertThat(t.env().cards().byId("100786").get(Card.SECT)).contains("ANARCH");
    }

    @Test
    void edgeVitiationEmergencyRationsAndEnrageWorkEndToEnd() {
        // 1. Edge Vitiation (100614)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView serVamp = t1.spawnVampire(t1.alice(), VAMP_SER_SUP_6, 5);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_MEDIUM_5, 5);
        CardView carolVamp = t1.spawnVampire(t1.carol(), VAMP_SMALL_3, 3);
        CardView evInf = t1.spawnHandCard(t1.alice(), "100614");
        t1.enterMinionPhase(t1.alice());
        // Negative: [ser] unusable when prey does not have the Edge
        assertThat(t1.usableActions(evInf, serVamp)).hasSize(1); // only [SER]

        t1.game().view().setEdgeHolder(t1.bob().id());
        assertThat(t1.usableActions(evInf, serVamp)).hasSize(2);
        int bobPoolBefore = t1.bob().pool();
        t1.playCardAction(t1.alice(), evInf, 0, serVamp);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(t1.game().view().edgeHolderId()).isEmpty();

        // [SER]: put in play -> predator (Carol) bleeds Alice -> Alice gets the Edge instead!
        serVamp.set(Attributes.LOCKED, false);
        CardView evSup = t1.spawnHandCard(t1.alice(), "100614");
        t1.playCardAction(t1.alice(), evSup, 1, serVamp);
        t1.resolveCurrentActionUnblocked();
        assertThat(evSup.region()).isEqualTo(Region.IN_PLAY);

        t1.enterMinionPhase(t1.carol());
        t1.declareBleed(t1.carol(), carolVamp);
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.game().view().edgeHolderId()).contains(t1.alice().id());

        // Any minion can burn Edge Vitiation as a D action
        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "100614:burn", bobVamp, evSup);
        t1.resolveCurrentActionUnblocked();
        assertThat(evSup.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Emergency Rations (100637)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nagaraja = t2.spawnVampire(t2.alice(), VAMP_NAGARAJA_7, 2);
        CardView mortalAsh = t2.spawnAshHeapCard(t2.bob(), ALLY_MORTAL);
        CardView rations = t2.spawnHandCard(t2.alice(), "100637");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), rations, 0, nagaraja,
                Arg.of(Attributes.TARGET_CARD, mortalAsh.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(mortalAsh.region()).isEqualTo(Region.REMOVED);
        assertThat(rations.attachedToId()).contains(nagaraja.id());
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "100637:fill_blood", nagaraja, rations);
        assertThat(rations.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(nagaraja.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);

        // 3. Enrage (100647) [pre] and [PRE]
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView preVamp = t3.spawnVampire(t3.alice(), VAMP_POT_PRE_10, 8);
        CardView bobVamp3 = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 1);
        CardView enrInf = t3.spawnHandCard(t3.alice(), "100647");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), enrInf, 0, preVamp,
                Arg.of(Attributes.TARGET_MINION, preVamp.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(enrInf.attachedToId()).contains(preVamp.id());
        assertThat(preVamp.integerValue(Attributes.STRENGTH, 1).value()).isGreaterThanOrEqualTo(2);
        preVamp.set(Attributes.LOCKED, false);
        assertThat(usableActionIds(preVamp)).contains("100647:enter_combat");

        // [PRE] on bobVamp3 (1 blood -> cannot bleed, must burn 2 blood when >= 2, burns Enrage after action)
        CardView enrSup = t3.spawnHandCard(t3.alice(), "100647");
        t3.playCardAction(t3.alice(), enrSup, 1, preVamp,
                Arg.of(Attributes.TARGET_MINION, bobVamp3.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(enrSup.attachedToId()).contains(bobVamp3.id());

        t3.enterMinionPhase(t3.bob());
        assertThat(usableActionIds(bobVamp3)).doesNotContain(StandardGameActions.BLEED);
        assertThat(usableActionIds(bobVamp3)).contains(StandardGameActions.HUNT);
        bobVamp3.set(Attributes.BLOOD, 3);
        t3.declareBleed(t3.bob(), bobVamp3);
        // After cancel window closes, 2 blood are burned immediately ([ANK 20180327])
        assertThat(bobVamp3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        t3.resolveCurrentActionUnblocked();
        assertThat(enrSup.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void erosionEspritDeCorpsTheEternalMaskAndExNihiloWorkEndToEnd() {
        // 1. Erosion (100658): resets base strength to 0 while preserving modifiers ([LSJ 19971211-2]) & forbids melee weapons
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView quiVamp = t1.spawnVampire(t1.alice(), VAMP_QUI_SUP_7, 6);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_POT_PRE_10, 6);
        CardView bat = t1.attachInPlayCard(t1.bob(), bobVamp, EQUIP_BASEBALL_BAT);
        CardView erosion = t1.spawnHandCard(t1.alice(), "100658");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), erosion, 1, quiVamp,
                Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(erosion.attachedToId()).contains(bobVamp.id());

        // Enter combat to check base strength reset & melee weapon prohibition
        quiVamp.set(Attributes.LOCKED, false);
        CardView rush = t1.spawnHandCard(t1.alice(), "100266"); // Bum's Rush
        t1.playCardAction(t1.alice(), rush, 0, quiVamp,
                Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t1.resolveCurrentActionUnblocked();
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // bobVamp has base strength reset to 0 (normal 1 -> 0) and cannot use Baseball Bat melee weapon
        assertThat(t1.currentCombat().effectiveStrength(bobVamp.id())).isEqualTo(0);
        assertThatThrownBy(() -> t1.chooseWeaponStrike(t1.bob(), bat))
                .isInstanceOf(RuntimeException.class);
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.finishCombat();

        // Superior [QUI]: host can burn Erosion at 0 stealth
        t1.enterMinionPhase(t1.bob());
        bobVamp.set(Attributes.LOCKED, false);
        t1.playAction(t1.bob(), "100658:burn", bobVamp, erosion);
        assertThat(t1.currentAction().stealth()).isEqualTo(0);
        t1.resolveCurrentActionUnblocked();
        assertThat(erosion.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Esprit de Corps (100663) [POT][PRE]: unlocks actor, +1 strength, cancels [pre] action targeting you
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView potPre = t2.spawnVampire(t2.alice(), VAMP_POT_PRE_10, 6);
        CardView enemyPre = t2.spawnVampire(t2.bob(), VAMP_ANARCH_9, 6);
        CardView esprit = t2.spawnHandCard(t2.alice(), "100663");
        t2.enterMinionPhase(t2.alice());
        assertThat(potPre.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        t2.playCardAction(t2.alice(), esprit, 1, potPre);
        t2.resolveCurrentActionUnblocked();
        assertThat(esprit.region()).isEqualTo(Region.IN_PLAY);
        assertThat(potPre.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Outside combat: controlled minion gets +1 strength with explanation; opponent does not
        Value<Integer> potPreStr = potPre.integerValue(Attributes.STRENGTH, 1);
        assertThat(potPreStr.value()).isEqualTo(2);
        assertThat(potPreStr.descriptions()).contains("+1 strength from Esprit de Corps");
        assertThat(enemyPre.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // Enemy plays Enrage [PRE] targeting potPre -> Alice burns Esprit in CANCEL_WINDOW to cancel it
        t2.enterMinionPhase(t2.bob());
        CardView enemyEnrage = t2.spawnHandCard(t2.bob(), "100647");
        t2.chooseAction(t2.bob(), "100647_2", enemyPre, enemyEnrage);
        t2.provideArg(t2.bob(), Attributes.TARGET_MINION, potPre.id());
        t2.playAction(t2.alice(), "100663:cancel_action", t2.alice(), esprit);
        assertThat(esprit.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(enemyEnrage.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(potPre.attachedViews()).isEmpty();
        assertThat(potPre.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // 3. The Eternal Mask (100665) [SER]: brings unique vampire from ash heap, locks down host, burns both
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView serVamp = t3.spawnVampire(t3.alice(), VAMP_SER_SUP_6, 6);
        CardView deadUnique = t3.spawnAshHeapCard(t3.bob(), VAMP_MEDIUM_5);
        CardView mask = t3.spawnHandCard(t3.alice(), "100665");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), mask, 1, serVamp,
                Arg.of(Attributes.TARGET_CARD, deadUnique.id()));
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.AMOUNT, "2");
        assertThat(deadUnique.region()).isEqualTo(Region.READY);
        assertThat(deadUnique.controllerId()).isEqualTo(t3.alice().id());
        assertThat(deadUnique.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(mask.attachedToId()).contains(serVamp.id());
        assertThat(serVamp.booleanValue(Attributes.CANNOT_ACT, false).value()).isTrue();
        assertThat(serVamp.booleanValue(Attributes.CANNOT_BLOCK, false).value()).isTrue();
        assertThat(serVamp.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()).isTrue();

        t3.enterUnlockPhase(t3.bob());
        t3.playAction(t3.alice(), "100665:unlock_burn", t3.alice(), mask);
        assertThat(mask.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(deadUnique.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Ex Nihilo (100669) [NEC]: cannot gain blood ([ANK 20221019-2]), immune to non-agg ([LSJ 20040120]),
        //    mandatory master upkeep ([ANK 20220503]), burn during any unlock phase
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView necVamp = t4.spawnVampire(t4.alice(), VAMP_NEC_SUP_6, 4);
        CardView enemy = t4.spawnVampire(t4.bob(), VAMP_MEDIUM_5, 5);
        CardView exNihilo = t4.spawnHandCard(t4.alice(), "100669");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), exNihilo, 1, necVamp);
        t4.resolveCurrentActionUnblocked();
        assertThat(exNihilo.attachedToId()).contains(necVamp.id());
        int bloodAfterPlay = necVamp.optionalInteger(Attributes.BLOOD, 0);
        // Cannot gain blood
        StandardGameActions.gainBloodCapped(necVamp, 2);
        assertThat(necVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodAfterPlay);
        // Immune to non-aggravated damage & inflicts no combat damage
        necVamp.set(Attributes.LOCKED, false);
        CardView rush4 = t4.spawnHandCard(t4.alice(), "100266");
        t4.playCardAction(t4.alice(), rush4, 0, necVamp, Arg.of(Attributes.TARGET_MINION, enemy.id()));
        t4.resolveCurrentActionUnblocked();
        t4.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t4.chooseStrike(t4.alice(), StrikeKind.HAND_STRIKE);
        t4.chooseStrike(t4.bob(), StrikeKind.HAND_STRIKE);
        t4.finishCombat();
        assertThat(necVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodAfterPlay);
        assertThat(enemy.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // Master phase mandatory upkeep -> burn 1 blood
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "100669:master_upkeep", t4.alice(), exNihilo,
                Arg.of(Attributes.OPTION, "BURN_BLOOD"));
        assertThat(necVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodAfterPlay - 1);

        // [NEC]: optional burn during opponent's unlock phase
        t4.enterUnlockPhase(t4.bob());
        t4.playAction(t4.alice(), "100669:unlock_burn", t4.alice(), exNihilo);
        assertThat(exNihilo.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void fantasyWorldFatuusMasteryFieldTrainingAndFormOfCorruptionWorkEndToEnd() {
        // 1. Fantasy World (100701)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView chiVamp = t1.spawnVampire(t1.alice(), VAMP_CHI_SUP_8, 6);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_MEDIUM_5, 4);
        CardView fw = t1.spawnHandCard(t1.alice(), "100701");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), fw, 1, chiVamp, Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobVamp.booleanValue(Attributes.CANNOT_PLAY_CARDS, false).value()).isTrue();
        assertThat(bobVamp.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThan(0);
        // Does not unlock as normal during Bob's unlock phase, can burn 1 blood to burn Fantasy World
        t1.enterUnlockPhase(t1.bob());
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t1.playAction(t1.bob(), "100701:unlock_burn", bobVamp, fw);
        assertThat(fw.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 2. Fatuus Mastery (100708): [CHI] starts with 1 counter, mandatory unlock +1 counter, pays [chi] cost
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView chi2 = t2.spawnVampire(t2.alice(), VAMP_CHI_SUP_8, 1);
        CardView bob2 = t2.spawnVampire(t2.bob(), VAMP_MEDIUM_5, 4);
        CardView fm = t2.spawnHandCard(t2.alice(), "100708");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), fm, 1, chi2);
        t2.resolveCurrentActionUnblocked();
        assertThat(fm.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "100708:unlock_counter", t2.alice(), fm);
        assertThat(fm.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        // Play Fantasy World (2 blood, [chi]) with only 1 blood on chi2 by paying 2 Fatuus Mastery counters at resolution!
        t2.enterMinionPhase(t2.alice());
        CardView fw2 = t2.spawnHandCard(t2.alice(), "100701");
        t2.chooseAction(t2.alice(), "100701_2", chi2, fw2);
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, bob2.id());
        t2.passCancelWindow();
        t2.passActionImpulse(t2.alice());
        t2.passActionImpulse(t2.bob());
        t2.passActionImpulse(t2.alice());
        t2.passActionImpulse(t2.bob());
        t2.playAction(t2.alice(), "100708:pay_blood", t2.alice(), fm, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(fm.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);
        assertThat(chi2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(fw2.attachedToId()).contains(bob2.id());

        // 3. Field Training (100725): unlocks Anarch, makes non-titled controlled vamp Anarch + +1 disc, burns on sect change
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView anarch = t3.spawnVampire(t3.alice(), VAMP_ANARCH_BARON_8, 5); // PRO superior
        CardView pupil = t3.spawnVampire(t3.alice(), VAMP_MEDIUM_5, 4);       // non-titled, no PRO
        CardView ft = t3.spawnHandCard(t3.alice(), "100725");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), ft, 0, anarch,
                Arg.of(Attributes.TARGET_MINION, pupil.id()),
                Arg.of(Attributes.OPTION, Disciplines.PROTEAN));
        t3.resolveCurrentActionUnblocked();
        assertThat(anarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(pupil.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(pupil.enumValue(Disciplines.PROTEAN, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        // Sect change burns Field Training ([LSJ 20100811])
        pupil.set(Attributes.SECT, Sect.CAMARILLA.name());
        t3.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(ft.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Form of Corruption (100770) [SER]: optional counter on prey Edge gain, master-phase steal + 1 pool burn
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ser4 = t4.spawnVampire(t4.alice(), VAMP_SER_SUP_6, 5);
        CardView bobVamp4 = t4.spawnVampire(t4.bob(), VAMP_SMALL_3, 1);
        CardView foc = t4.spawnHandCard(t4.alice(), "100770");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), foc, 1, ser4);
        t4.resolveCurrentActionUnblocked();
        assertThat(foc.region()).isEqualTo(Region.IN_PLAY);
        // Prey (Bob) gains Edge anew -> triggers optional prompt
        t4.game().view().setEdgeHolder(t4.bob().id());
        t4.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        t4.provideArg(t4.alice(), Attributes.OPTION, "YES");
        assertThat(foc.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Alice's master phase: burn Form of Corruption to steal bobVamp4 (blood 1 <= 1) and burn 1 Bob pool
        int bobPool4 = t4.bob().pool();
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "100770:steal", t4.alice(), foc,
                Arg.of(Attributes.TARGET_MINION, bobVamp4.id()));
        assertThat(foc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp4.controllerId()).isEqualTo(t4.alice().id());
        assertThat(t4.bob().pool()).isEqualTo(bobPool4 - 1);
    }

    @Test
    void foundersFramingFrozenObjectAndGamesOfInstinctWorkEndToEnd() {
        // 1. Founders of the Ebony Kingdom (100780): attaches to younger uncontrolled Laibon + 4 blood, burns on leave uncontrolled
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView guruhi = t1.spawnVampire(t1.alice(), VAMP_GURUHI_7, 5);
        CardView uncLaibon = t1.spawnUncontrolled(t1.alice(), VAMP_LAIBON_3, 0);
        CardView founders = t1.spawnHandCard(t1.alice(), "100780");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), founders, 0, guruhi,
                Arg.of(Attributes.TARGET_CARD, uncLaibon.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(founders.attachedToId()).contains(uncLaibon.id());
        assertThat(founders.region()).isEqualTo(Region.IN_PLAY);
        assertThat(uncLaibon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        uncLaibon.moveTo(Region.READY);
        assertThat(founders.region()).isEqualTo(Region.ASH_HEAP);

        // 2. The Framing (100786): when framed Anarch is blocked, burns card and redirects blocker to chosen minion
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView anarch = t2.spawnVampire(t2.alice(), VAMP_ANARCH_9, 5);
        CardView scapegoat = t2.spawnVampire(t2.alice(), VAMP_MEDIUM_5, 4);
        CardView blocker = t2.spawnVampire(t2.bob(), VAMP_SMALL_3, 3);
        CardView framing = t2.spawnHandCard(t2.alice(), "100786");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), framing, 0, anarch,
                Arg.of(Attributes.TARGET_MINION, scapegoat.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(framing.attachedToId()).contains(anarch.id());

        anarch.set(Attributes.LOCKED, false);
        t2.declareBleed(t2.alice(), anarch);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.bob(), blocker);
        t2.passAllActionImpulse();
        assertThat(framing.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.game().view().currentCombat()).isPresent();
        CombatView combat = t2.currentCombat();
        assertThat(List.of(combat.actingMinionId(), combat.defendingMinionId()))
                .containsExactlyInAnyOrder(blocker.id(), scapegoat.id());
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.finishCombat();

        // 3. Frozen Object (100795): [ser] discard equipment, [tem] blocked burn 2 dmg, [TEM] post-bleed burn 2 dmg
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView ser3 = t3.spawnVampire(t3.alice(), VAMP_SER_SUP_6, 5);
        CardView tem3 = t3.spawnVampire(t3.alice(), VAMP_TEM_SUP_8, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 5);
        CardView bobEquipHand = t3.spawnHandCard(t3.bob(), EQUIP_MAGNUM);
        CardView bobKeepHand = t3.spawnHandCard(t3.bob(), MASTER_BLOOD_DOLL);
        t3.spawnLibraryCard(t3.bob(), MASTER_BLOOD_DOLL);
        CardView foSer = t3.spawnHandCard(t3.alice(), "100795");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), foSer, 0, ser3, Arg.of(Attributes.TARGET_PLAYER, t3.bob().id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(bobEquipHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobKeepHand.region()).isEqualTo(Region.HAND);

        // [TEM] put in play -> Bob successfully bleeds Alice -> Alice burns Frozen Object in POST_ACTION for 2 dmg
        CardView foTemSup = t3.spawnHandCard(t3.alice(), "100795");
        t3.playCardAction(t3.alice(), foTemSup, 2, tem3);
        t3.resolveCurrentActionUnblocked();
        assertThat(foTemSup.region()).isEqualTo(Region.IN_PLAY);
        t3.enterMinionPhase(t3.bob());
        int bobBloodBefore = bob3.optionalInteger(Attributes.BLOOD, 0);
        t3.declareBleed(t3.bob(), bob3);
        t3.advanceActionTo(ActionState.POST_ACTION);
        t3.playAction(t3.alice(), "100795:tem_sup_burn", t3.alice(), foTemSup);
        assertThat(foTemSup.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bob3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 2);

        // 4. Games of Instinct (100801): Sabbat rushes older vamp -> surviving ready combatant gains loser's capacity
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView sabbatSmall = t4.spawnVampire(t4.alice(), VAMP_SABBAT_4, 1); // cap 4, 1 blood
        CardView olderTarget = t4.spawnVampire(t4.bob(), VAMP_PRINCE_8, 1);   // cap 8, 1 blood (older)
        CardView goi = t4.spawnHandCard(t4.alice(), "100801");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), goi, 0, sabbatSmall,
                Arg.of(Attributes.TARGET_MINION, olderTarget.id()));
        t4.resolveCurrentActionUnblocked();
        t4.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Set sabbatSmall to 3 blood so only olderTarget enters torpor -> sabbatSmall gains 8 capped at 4
        sabbatSmall.set(Attributes.BLOOD, 3);
        olderTarget.set(Attributes.BLOOD, 0);
        t4.chooseStrike(t4.alice(), StrikeKind.HAND_STRIKE);
        t4.chooseStrike(t4.bob(), StrikeKind.HAND_STRIKE);
        t4.finishCombat();
        assertThat(olderTarget.region()).isEqualTo(Region.TORPOR);
        assertThat(sabbatSmall.region()).isEqualTo(Region.READY);
        assertThat(sabbatSmall.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void gatherGhostEaterGiftOfProteusAndGoblinismWorkEndToEnd() {
        // 1. Gather (100812): puts in play locked, locks during any influence phase ([ANK 20240118]) to bring out Gangrel
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView gangrelBig = t1.spawnVampire(t1.alice(), VAMP_GANGREL_8, 5);
        CardView gangrelSmallUnc = t1.spawnUncontrolled(t1.alice(), VAMP_GANGREL_3, 0);
        CardView gather = t1.spawnHandCard(t1.alice(), "100812");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), gather, 0, gangrelBig,
                Arg.of(Attributes.TARGET_CARD, gangrelSmallUnc.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(gather.region()).isEqualTo(Region.IN_PLAY);
        assertThat(gather.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Unlock Gather then bring out Gangrel during Bob's influence phase
        gather.set(Attributes.LOCKED, false);
        t1.enterPhase(t1.bob(), Phase.INFLUENCE);
        t1.playAction(t1.alice(), "100812:bring_out", t1.alice(), gather);
        assertThat(gather.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(gangrelSmallUnc.region()).isEqualTo(Region.READY);

        // 2. Ghost-Eater (100816): Harbinger removes recently burned-from-play minion & gains capacity in blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView harbinger = t2.spawnVampire(t2.alice(), VAMP_NEC_SUP_6, 1);
        CardView victim = t2.spawnVampire(t2.bob(), VAMP_MEDIUM_5, 1);
        StandardGameActions.burnPermanentToAshHeap(t2.game(), victim);
        t2.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        CardView ge = t2.spawnHandCard(t2.alice(), "100816");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), ge, 0, harbinger, Arg.of(Attributes.TARGET_CARD, victim.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(victim.region()).isEqualTo(Region.REMOVED);
        assertThat(harbinger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // 1 + 3 (Colin Flynn cap 3)

        // 3. Gift of Proteus (100827): stores [pro] card face-down, plays as if from hand without replace, burns when empty
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView gangrel3 = t3.spawnVampire(t3.alice(), VAMP_GANGREL_8, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 5);
        CardView claws = t3.spawnHandCard(t3.alice(), COMBAT_CLAWS);
        CardView gift = t3.spawnHandCard(t3.alice(), "100827");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), gift, 0, gangrel3, Arg.of(Attributes.AMOUNT, "1"));
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_MINIONS, claws.id().toString());
        assertThat(gift.attachedToId()).contains(gangrel3.id());
        assertThat(claws.region()).isEqualTo(Region.REMOVED);
        assertThat(claws.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)).isTrue();
        // Enter combat and play stored Claws of the Dead from Gift of Proteus
        gangrel3.set(Attributes.LOCKED, false);
        CardView rush3 = t3.spawnHandCard(t3.alice(), "100266");
        t3.playCardAction(t3.alice(), rush3, 0, gangrel3, Arg.of(Attributes.TARGET_MINION, bob3.id()));
        t3.resolveCurrentActionUnblocked();
        t3.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        t3.playCardAction(t3.alice(), claws, 0, gangrel3);
        assertThat(claws.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)).isFalse();
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.finishCombat();
        // Gift of Proteus burns automatically once empty
        assertThat(gift.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Goblinism (100841): [MYT] searches library for Secure Haven and attaches it to acting vampire
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView kiasyd = t4.spawnVampire(t4.alice(), VAMP_MYT_POT_9, 6);
        for (int i = 0; i < 6; i++) {
            t4.spawnHandCard(t4.alice(), EQUIP_MAGNUM);
        }
        // Spawn a top filler card before havenLib so replacing Goblinism draws filler and leaves havenLib in library
        t4.spawnLibraryCard(t4.alice(), EQUIP_MAGNUM);
        CardView havenLib = t4.spawnLibraryCard(t4.alice(), MASTER_SECURE_HAVEN);
        CardView gob = t4.spawnHandCard(t4.alice(), "100841");
        int poolBefore = t4.alice().pool();
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), gob, 2, kiasyd);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_CARD, havenLib.id());
        t4.provideArg(t4.alice(), Attributes.OPTION, "PUT_IN_PLAY");
        assertThat(havenLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(havenLib.attachedToId()).contains(kiasyd.id());
        assertThat(t4.alice().pool()).isEqualTo(poolBefore - 1);
    }

    @Test
    void gramleGraspTheGhostlyGreaterCurseAndGuardDutyWorkEndToEnd() {
        // 1. Gramle (100846): searches library for same name as card in ash heap & delays replacement until after action
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView vamp1 = t1.spawnVampire(t1.alice(), VAMP_MEDIUM_5, 5);
        CardView refCard = t1.spawnAshHeapCard(t1.bob(), MASTER_BLOOD_DOLL);
        CardView matchLib = t1.spawnLibraryCard(t1.alice(), MASTER_BLOOD_DOLL);
        t1.spawnLibraryCard(t1.alice(), EQUIP_MAGNUM);
        // Fill Alice's hand to 7 cards (6 fillers + Gramle) so delayed replacement keeps matchLib in library during search
        for (int i = 0; i < 6; i++) {
            t1.spawnHandCard(t1.alice(), EQUIP_MAGNUM);
        }
        CardView gramle = t1.spawnHandCard(t1.alice(), "100846");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), gramle, 0, vamp1, Arg.of(Attributes.TARGET_CARD, refCard.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(matchLib.region()).isEqualTo(Region.LIBRARY);
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, matchLib.id());
        assertThat(matchLib.region()).isEqualTo(Region.HAND);

        // 2. Grasp the Ghostly (100851): [nec] excludes unique equipment, [NEC] equips with 3 pathos decaying to REMOVED
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView necVamp = t2.spawnVampire(t2.alice(), VAMP_NEC_SUP_6, 5);
        CardView uniqueEq = t2.spawnAshHeapCard(t2.bob(), EQUIP_BLOOD_SHIELD);
        CardView grasp = t2.spawnHandCard(t2.alice(), "100851");
        t2.enterMinionPhase(t2.alice());
        // Only [NEC] is usable since only unique equipment exists in opponent ash heap
        assertThat(t2.usableActions(grasp, necVamp)).hasSize(1);
        t2.playCardAction(t2.alice(), grasp, 1, necVamp, Arg.of(Attributes.TARGET_CARD, uniqueEq.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(uniqueEq.attachedToId()).contains(necVamp.id());
        assertThat(uniqueEq.optionalInteger(Attributes.GRASP_THE_GHOSTLY_PATHOS, 0)).isEqualTo(3);
        for (int turn = 0; turn < 3; turn++) {
            t2.enterUnlockPhase(t2.alice());
            t2.playAction(t2.alice(), "100851:pathos_decay", t2.alice(), uniqueEq);
        }
        assertThat(uniqueEq.region()).isEqualTo(Region.REMOVED);

        // 3. Greater Curse (100854): [dai] bleeds + gains 1 pool; [MAL] attaches and adds +1 blood cost to bleeds
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView baali = t3.spawnVampire(t3.alice(), VAMP_BAALI_9, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_MEDIUM_5, 3);
        baali.set(Disciplines.MALEFICIA, DisciplineLevel.SUPERIOR.name());
        CardView gcDai = t3.spawnHandCard(t3.alice(), "100854");
        int alicePoolBefore = t3.alice().pool();
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), gcDai, 0, baali);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.alice().pool()).isEqualTo(alicePoolBefore + 1);

        baali.set(Attributes.LOCKED, false);
        CardView gcMal = t3.spawnHandCard(t3.alice(), "100854");
        t3.playCardAction(t3.alice(), gcMal, 2, baali, Arg.of(Attributes.TARGET_MINION, bob3.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(gcMal.attachedToId()).contains(bob3.id());

        // Bob's bleed now costs 1 blood due to Greater Curse!
        t3.enterMinionPhase(t3.bob());
        int bobBloodBefore = bob3.optionalInteger(Attributes.BLOOD, 0);
        t3.declareBleed(t3.bob(), bob3);
        t3.resolveCurrentActionUnblocked();
        assertThat(bob3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 1);

        // 4. Guard Duty (100864): +2 stealth, locked bearer unlocks + attempts block with +1 intercept on guarded location
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView guard = t4.spawnVampire(t4.alice(), VAMP_MEDIUM_5, 4);
        CardView attacker = t4.spawnVampire(t4.bob(), VAMP_MYT_POT_9, 6);
        CardView loc = t4.spawnInPlayCard(t4.alice(), MASTER_HACKERSPACE);
        CardView gd = t4.spawnHandCard(t4.alice(), "100864");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), gd, 0, guard, Arg.of(Attributes.TARGET_CARD, loc.id()));
        assertThat(t4.currentAction().stealth()).isEqualTo(2);
        t4.resolveCurrentActionUnblocked();
        assertThat(gd.attachedToId()).contains(guard.id());
        assertThat(guard.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Bob plays Goblinism [pot] targeting Alice's Hackerspace -> locked guard burns 1 blood to unlock & block at +1 int
        t4.enterMinionPhase(t4.bob());
        CardView gobPot = t4.spawnHandCard(t4.bob(), "100841");
        t4.playCardAction(t4.bob(), gobPot, 0, attacker, Arg.of(Attributes.TARGET_CARD, loc.id()));
        t4.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t4.playAction(t4.alice(), "100864:unlock_block", guard, gd, Arg.of(Attributes.OPTION, "BURN_BLOOD"));
        assertThat(guard.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(guard.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t4.currentAction().blockingMinionId()).contains(guard.id());
        assertThat(t4.currentAction().intercept()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void remediatedDefectsForceOfWillMirrorWalkEmbraceFeeStakeGearUpGoAnarchAndGraverobbingWork() {
        // 1. Force of Will (100759) + Mirror Walk [THA] ([ANK 20220331]): ends before combat -> STILL takes agg damage!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_FOR_SUP_8, 6);
        CardView thaAid = t1.spawnVampire(t1.alice(), VAMP_THA_DOM_7, 6);
        // Give thaAid [for] via direct attribute so it can play both Force of Will [for] and Mirror Walk [THA]
        thaAid.set(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR.name());
        thaAid.set(Attributes.LOCKED, true);
        CardView bobBlocker = t1.spawnVampire(t1.bob(), VAMP_MEDIUM_5, 5);
        bobBlocker.set(Attributes.INTERCEPT, 2);
        CardView fow = t1.spawnHandCard(t1.alice(), "100759");
        CardView mw = t1.spawnHandCard(t1.alice(), MOD_MIRROR_WALK);
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100759", thaAid, fow);
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.declareBlock(t1.bob(), bobBlocker);
        t1.passActionImpulseTo(t1.alice());
        t1.playCardAction(t1.alice(), mw, 1, thaAid); // Mirror Walk [THA]: +1 stealth & end before combat if blocked
        t1.passAllActionImpulse();
        // Ended before combat -> Force of Will [for] STILL deals 2 aggravated damage -> torpor!
        assertThat(thaAid.region()).isEqualTo(Region.TORPOR);
        assertThat(actor1.region()).isEqualTo(Region.READY);

        // 2. The Embrace (100633): prevents controller from bleeding for the rest of the turn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView sire = t2.spawnVampire(t2.alice(), VAMP_MEDIUM_5, 5);
        CardView buddy = t2.spawnVampire(t2.alice(), VAMP_SMALL_3, 3);
        CardView embrace = t2.spawnHandCard(t2.alice(), "100633");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), embrace, 0, sire);
        t2.resolveCurrentActionUnblocked();
        assertThat(embrace.region()).isEqualTo(Region.READY);
        assertThat(usableActionIds(buddy)).doesNotContain(StandardGameActions.BLEED);

        // 3. Fee Stake: Boston (100712): global burn political action on opponent minion has +1 stealth
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView anarch3 = t3.spawnVampire(t3.alice(), VAMP_ANARCH_9, 5);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_PRINCE_8, 5); // Prince (2 votes) to pass burn referendum
        CardView fs = t3.spawnHandCard(t3.alice(), "100712");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), fs, 0, anarch3);
        t3.resolveCurrentActionUnblocked();
        assertThat(fs.attachedToId()).contains(anarch3.id());
        t3.enterMinionPhase(t3.bob());
        assertThat(usableActionIds(bob3)).contains("fee_stake_burn:100712");
        t3.playAction(t3.bob(), "fee_stake_burn:100712", bob3, fs);
        assertThat(t3.currentAction().stealth()).isEqualTo(1);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.bob(), bob3);
        assertThat(fs.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Gear Up (100813): Anarch [pre] unlocks + +1 stealth for turn; [vic] unlocks + +1 strength until next unlock
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView anarch4 = t4.spawnVampire(t4.alice(), VAMP_ANARCH_9, 5);
        anarch4.set(Disciplines.VICISSITUDE, DisciplineLevel.INFERIOR.name());
        CardView gearUpPre = t4.spawnHandCard(t4.alice(), "100813");
        CardView gearUpVic = t4.spawnHandCard(t4.alice(), "100813");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), gearUpPre, 1, anarch4); // [pre] mode
        t4.resolveCurrentActionUnblocked();
        assertThat(anarch4.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(anarch4.integerValue(Attributes.STEALTH, 0).value()).isGreaterThanOrEqualTo(1);
        t4.playCardAction(t4.alice(), gearUpVic, 2, anarch4); // [vic] mode
        t4.resolveCurrentActionUnblocked();
        assertThat(anarch4.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(anarch4.integerValue(Attributes.STRENGTH, 1).value()).isGreaterThanOrEqualTo(2);

        // 5. Go Anarch (100840): rejects titled vampire, makes non-titled ready vampire Anarch + unlocks, burns on sect change
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView prince = t5.spawnVampire(t5.alice(), VAMP_PRINCE_8, 6);
        CardView nonTitled = t5.spawnVampire(t5.alice(), VAMP_MEDIUM_5, 3);
        CardView goAnarch = t5.spawnHandCard(t5.alice(), "100840");
        t5.enterMinionPhase(t5.alice());
        assertThat(t5.usableActions(goAnarch, prince)).isEmpty();
        t5.playCardAction(t5.alice(), goAnarch, 0, nonTitled);
        t5.resolveCurrentActionUnblocked();
        assertThat(nonTitled.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(nonTitled.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(goAnarch.attachedToId()).contains(nonTitled.id());
        nonTitled.set(Attributes.SECT, Sect.CAMARILLA.name());
        t5.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(goAnarch.region()).isEqualTo(Region.ASH_HEAP);

        // 6. Graverobbing (100852) [DOM]: preserves locked state when moving stolen torpor vampire to ready region
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView domVamp = t6.spawnVampire(t6.alice(), VAMP_POT_PRE_10, 6);
        CardView torporTarget = t6.spawnVampire(t6.bob(), VAMP_SMALL_3, 0);
        torporTarget.set(Attributes.LOCKED, true);
        torporTarget.moveTo(Region.TORPOR);
        CardView gr = t6.spawnHandCard(t6.alice(), "100852");
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), gr, 1, domVamp, Arg.of(Attributes.TARGET_MINION, torporTarget.id()));
        t6.resolveCurrentActionUnblocked();
        t6.provideArg(t6.alice(), Attributes.OPTION, "MOVE_TO_READY");
        assertThat(torporTarget.controllerId()).isEqualTo(t6.alice().id());
        assertThat(torporTarget.region()).isEqualTo(Region.READY);
        assertThat(torporTarget.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 7. Emergency Powers (100635): burns when 0 Gehenna cards remain in play
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView seraph = t7.spawnVampire(t7.alice(), VAMP_SERAPH_10, 6);
        CardView gehenna = t7.spawnInPlayCard(t7.alice(), EVENT_GEHENNA);
        CardView ep = t7.spawnHandCard(t7.alice(), "100635");
        t7.enterMinionPhase(t7.alice());
        t7.playCardAction(t7.alice(), ep, 0, seraph);
        t7.resolveCurrentActionUnblocked();
        assertThat(ep.attachedToId()).contains(seraph.id());
        StandardGameActions.burnPermanentToAshHeap(t7.game(), gehenna);
        t7.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(ep.region()).isEqualTo(Region.ASH_HEAP);
    }
}
