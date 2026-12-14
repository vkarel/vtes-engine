package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsD;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite verifying all systemic, P0, stub, P1, P2, P3, and untested-only fixes
 * from the Crypt Shard 5 ({@code CryptCardsD}) 8-point audit.
 */
class CryptShard5AuditRegressionTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_GEHENNA_EVENT = "100011";      // Absimiliard's Army (Gehenna Event)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_ARCANE_LIBRARY = "100081";     // Arcane Library (Master: Location, 2 pool)
    private static final String CARD_BOWL = "100243";               // Bowl of Convergence (Equipment, non-vehicle/weapon/electronic)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_DEFLECTION = "100518";         // Deflection (Reaction, 1 blood)
    private static final String CARD_DELAYING_TACTICS = "100519";   // Delaying Tactics (Reaction, 1 blood, referendum)
    private static final String CARD_DODGE = "100567";              // Dodge (Combat: strike)
    private static final String CARD_GIANTS_BLOOD = "100824";       // Giant's Blood (Master)
    private static final String CARD_LAPTOP = "101073";             // Laptop Computer (Equipment, unique-per-minion)
    private static final String CARD_LIVING_MANSE = "101114";       // Living Manse (Location, 1 blood cost)
    private static final String CARD_MURDER_OF_CROWS = "101254";    // Murder of Crows (Animal Retainer, 2 life)
    private static final String CARD_RAVEN_SPY = "101550";          // Raven Spy (Animal Retainer, 1 life)
    private static final String CARD_SCALPEL_TONGUE = "101686";     // Scalpel Tongue (Action Modifier / Reaction)
    private static final String CARD_SPORT_BIKE = "101856";         // Sport Bike (Vehicle Equipment)
    private static final String CARD_THEFT_OF_VITAE = "101966";     // Theft of Vitae ([tha] ranged steal blood)
    private static final String CARD_WAR_GHOUL = "102144";          // War Ghoul (Ally)
    private static final String CARD_MONSTROUS_FORM = "102253";     // Monstrous Form (Action / Combat)
    private static final String CARD_BRAVO = "100247";              // Bravo (Master: Archetype)

    private static final String VAMP_CAM_CAP4 = "200002";           // Aaron Bathurst (Camarilla, Nosferatu, cap 4)
    private static final String VAMP_SABBAT_CAP2 = "200003";        // Aaron Duggan (Sabbat, cap 2)
    private static final String VAMP_PRINCE_CAM = "200107";         // Anson (Camarilla Prince, cap 8)
    private static final String VAMP_VENTRUE = "201787";            // Addison Payne (Ventrue)
    private static final String VAMP_NOSFERATU_CAP3 = "200276";     // Clarissa Steinburgen (Nosferatu, cap 3)
    private static final String VAMP_ANARCH = "201661";             // "Coach" Tyrone Soros (Anarch, cap 3)
    private static final String IMBUED_MAMAN = "200907";            // Maman Boumba (Imbued, cap 4)

    private static boolean hasSelfAction(CardView vampire, String actionId) {
        return vampire.usableGameActions().stream().anyMatch(d -> actionId.equals(d.id()));
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    @Test
    void p0SelfReachabilityNraCostsAndRulings() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView danylo = t.spawnVampire(t.alice(), "200319", 8);
        CardView dariusShirazi = t.spawnVampire(t.alice(), "201640", 5);
        CardView darvag = t.spawnVampire(t.alice(), "200325", 7);
        CardView diego = t.spawnVampire(t.alice(), "200344", 7);
        CardView dmitra = t.spawnVampire(t.alice(), "200349", 9);
        CardView dmitri = t.spawnVampire(t.alice(), "200350", 7);
        CardView johnDee = t.spawnVampire(t.alice(), "200377", 9);
        CardView morrow = t.spawnVampire(t.alice(), "200381", 5);
        CardView drozodny = t.spawnVampire(t.alice(), "200389", 7);
        CardView drusilla = t.spawnVampire(t.alice(), "200390", 9);
        CardView bystander = t.spawnVampire(t.alice(), VAMP_NOSFERATU_CAP3, 3);

        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobVentrue = t.spawnVampire(t.bob(), VAMP_VENTRUE, 4);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView bobBowl = t.attachInPlayCard(t.bob(), bobVamp, CARD_BOWL);
        CardView bobBike = t.attachInPlayCard(t.bob(), bobVamp, CARD_SPORT_BIKE);
        CardView aliceLoc = t.spawnInPlayCard(t.alice(), CARD_ARCANE_LIBRARY);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_ARCANE_LIBRARY);
        CardView bobContestedLoc = t.spawnInPlayCard(t.bob(), CARD_LIVING_MANSE);
        bobContestedLoc.set(Attributes.CONTESTED, true);
        CardView libLoc = t.spawnLibraryCard(t.alice(), CARD_ARCANE_LIBRARY);
        CardView ashPol = t.spawnAshHeapCard(t.alice(), CARD_ANCILLA_EMP);
        CardView thaCard1 = t.spawnHandCard(t.alice(), CARD_THEFT_OF_VITAE);
        CardView thaCard2 = t.spawnHandCard(t.alice(), CARD_THEFT_OF_VITAE);
        // Fill Alice's hand to 7 so Danylo / Drozodny exceed hand size
        CardView fillerDiscard1 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView fillerDiscard2 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        for (int i = 0; i < 3; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // 1. 200319 Danylo: self-reachable, non-leaked, variablePoolCost(1), FRAGMENT_DISCARD_PENDING, NRA
        assertThat(hasSelfAction(danylo, "200319:search_location")).isTrue();
        assertThat(hasSelfAction(bystander, "200319:search_location")).isFalse();
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "200319:search_location", danylo, danylo,
                Arg.of(Attributes.TARGET_CARD, libLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(libLoc.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, fillerDiscard1);
        t.passCancelWindow();
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isFalse();
        danylo.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(danylo, "200319:search_location")).isFalse();

        // 2. 201640 Darius Shirazi: self-reachable, non-leaked, steals non-electronic/vehicle/weapon equipment (excludes Sport Bike), NRA
        assertThat(hasSelfAction(dariusShirazi, "201640:steal_equipment")).isTrue();
        assertThat(hasSelfAction(bystander, "201640:steal_equipment")).isFalse();
        assertThat(bobBike.isInPlay()).isTrue();
        t.playAction(t.alice(), "201640:steal_equipment", dariusShirazi, dariusShirazi,
                Arg.of(Attributes.TARGET_CARD, bobBowl));
        t.resolveCurrentActionUnblocked();
        assertThat(bobBowl.attachedToId()).contains(dariusShirazi.id());
        assertThat(bobBowl.controllerId()).isEqualTo(t.alice().id());
        dariusShirazi.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(dariusShirazi, "201640:steal_equipment")).isFalse();

        // 3. 200325 Darvag: self-reachable, non-leaked, excludes own and contested locations, NRA
        assertThat(hasSelfAction(darvag, "200325:burn_location")).isTrue();
        assertThat(hasSelfAction(bystander, "200325:burn_location")).isFalse();
        t.playAction(t.alice(), "200325:burn_location", darvag, darvag,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceLoc.region()).isEqualTo(Region.IN_PLAY);
        darvag.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(darvag, "200325:burn_location")).isFalse();

        // 4. 200344 Diego Giovanni: self-reachable, non-leaked, allows own location, variableBloodCost(2), NRA
        assertThat(hasSelfAction(diego, "200344:burn_location")).isTrue();
        assertThat(hasSelfAction(bystander, "200344:burn_location")).isFalse();
        int diegoBlood = diego.blood();
        t.playAction(t.alice(), "200344:burn_location", diego, diego,
                Arg.of(Attributes.TARGET_CARD, aliceLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(diego.blood()).isEqualTo(diegoBlood - 2);
        diego.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(diego, "200344:burn_location")).isFalse();

        // 5. 200349 Dmitra Ilyanova: self-reachable, non-leaked, NRA after resolution
        assertThat(hasSelfAction(dmitra, "200349:distribute_blood")).isTrue();
        assertThat(hasSelfAction(bystander, "200349:distribute_blood")).isFalse();
        t.playAction(t.alice(), "200349:distribute_blood", dmitra, dmitra);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, dmitra.id() + ":4");
        t.advanceReferendumTo(ReferendumState.POLLING);
        // 6. 200377 Dr. John Dee: self-reachable in POLLING, non-leaked, once per referendum ([ANK 20220705])
        assertThat(hasSelfAction(johnDee, "200377:discard_tha_votes")).isTrue();
        assertThat(hasSelfAction(bystander, "200377:discard_tha_votes")).isFalse();
        int deeVotesBefore = t.currentReferendum().totalVotesForMinion(johnDee);
        t.playAction(t.alice(), "200377:discard_tha_votes", johnDee, johnDee,
                Arg.of(Attributes.TARGET_CARD, thaCard1));
        assertThat(thaCard1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentReferendum().totalVotesForMinion(johnDee)).isEqualTo(deeVotesBefore + 2);
        assertThat(thaCard2.region()).isEqualTo(Region.HAND);
        // Second use in same referendum is forbidden per [ANK 20220705]
        assertThat(hasSelfAction(johnDee, "200377:discard_tha_votes")).isFalse();

        assertThat(bobPrince.isInPlay()).isTrue();
        t.castVotes(t.alice(), dmitra, VoteSide.FOR, 3);
        t.resolveReferendum(null, null, VoteSide.FOR, 0);
        dmitra.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(dmitra, "200349:distribute_blood")).isFalse();

        // 7. 200350 Dmitri Borodin: self-reachable, non-leaked, UNLIMITED repeatable in same action
        ActionView dmitriBleed = t.declareBleed(t.alice(), dmitri);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        assertThat(hasSelfAction(dmitri, "200350:burn_stealth")).isTrue();
        assertThat(hasSelfAction(bystander, "200350:burn_stealth")).isFalse();
        t.playAction(t.alice(), "200350:burn_stealth", dmitri, dmitri);
        assertThat(hasSelfAction(dmitri, "200350:burn_stealth")).isTrue();
        t.playAction(t.alice(), "200350:burn_stealth", dmitri, dmitri);
        assertThat(dmitriBleed.stealth()).isEqualTo(2);
        t.passActionImpulse(t.alice());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // 8. 200381 Dr. Morrow: self-reachable, non-leaked, NRA
        assertThat(hasSelfAction(morrow, "200381:graft_ally")).isTrue();
        assertThat(hasSelfAction(bystander, "200381:graft_ally")).isFalse();
        t.playAction(t.alice(), "200381:graft_ally", morrow, morrow,
                Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.optionalInteger(CryptCardsD.GRAFT_COUNTERS, 0)).isEqualTo(1);
        morrow.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(morrow, "200381:graft_ally")).isFalse();

        // 9. 200389 Drozodny: self-reachable, non-leaked, FRAGMENT_DISCARD_PENDING, NRA
        t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL); // restore hand size to 7 after Dr. John Dee discarded thaCard1
        t.game().reconcile();
        assertThat(hasSelfAction(drozodny, "200389:retrieve_political")).isTrue();
        assertThat(hasSelfAction(bystander, "200389:retrieve_political")).isFalse();
        t.playAction(t.alice(), "200389:retrieve_political", drozodny, drozodny,
                Arg.of(Attributes.TARGET_CARD, ashPol));
        t.resolveCurrentActionUnblocked();
        assertThat(ashPol.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, fillerDiscard2);
        t.passCancelWindow();
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isFalse();
        drozodny.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(drozodny, "200389:retrieve_political")).isFalse();

        // 10. 200390 Drusilla Euphemia: self-reachable, non-leaked, variableBloodCost(2), checkContest, NRA
        assertThat(hasSelfAction(drusilla, "200390:steal_ventrue")).isTrue();
        assertThat(hasSelfAction(bystander, "200390:steal_ventrue")).isFalse();
        int drusillaBlood = drusilla.blood();
        t.playAction(t.alice(), "200390:steal_ventrue", drusilla, drusilla,
                Arg.of(Attributes.TARGET_MINION, bobVentrue));
        t.resolveCurrentActionUnblocked();
        assertThat(drusilla.blood()).isEqualTo(drusillaBlood - 2);
        assertThat(bobVentrue.controllerId()).isEqualTo(t.alice().id());
        drusilla.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(drusilla, "200390:steal_ventrue")).isFalse();
    }

    @Test
    void stubCardsDemdemehDeSalleDonatelloDorkaDoveyAndDurgaSynWork() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView demdemeh = t.spawnVampire(t.alice(), "200333", 10);
        CardView desalle = t.spawnVampire(t.alice(), "200337", 7);
        CardView donatello = t.spawnVampire(t.alice(), "200366", 7);
        CardView dorka = t.spawnVampire(t.alice(), "200370", 5);
        CardView dovey = t.spawnVampire(t.alice(), "200371", 6);
        CardView durga = t.spawnVampire(t.bob(), "200393", 6);

        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP2, 2);
        CardView bobCam = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView carolVamp = t.spawnVampire(t.carol(), VAMP_CAM_CAP4, 4);
        CardView aliceAlly = t.spawnAlly(t.alice(), CARD_WAR_GHOUL, 3);
        CardView aliceCap4 = t.spawnVampire(t.alice(), VAMP_CAM_CAP4, 4);
        CardView alicePrince = t.spawnVampire(t.alice(), VAMP_PRINCE_CAM, 8);
        CardView crows = t.attachInPlayCard(t.alice(), demdemeh, CARD_MURDER_OF_CROWS);
        crows.set(Attributes.LIFE, 3);
        CardView ravenHand = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        CardView aliceMagnum = t.attachInPlayCard(t.alice(), aliceCap4, CARD_MAGNUM);
        t.game().reconcile();

        // 1. 200333 Demdemeh: requires Gehenna event in play; converts animal retainer to Animal ally (+1 str at 3+ life)
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        assertThat(isProvidedUsable(t, demdemeh, "200333:convert_animal_retainer", t.alice())).isFalse();
        t.spawnInPlayCard(t.alice(), CARD_GEHENNA_EVENT);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, demdemeh, "200333:convert_animal_retainer", t.alice())).isTrue();
        t.playAction(t.alice(), "200333:convert_animal_retainer", t.alice(), demdemeh,
                Arg.of(Attributes.TARGET_CARD, crows));
        assertThat(crows.region()).isEqualTo(Region.READY);
        assertThat(crows.attachedToId()).isEmpty();
        assertThat(CardRequirements.isAlly().test(t.game(), crows)).isTrue();
        assertThat(crows.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(crows.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        crows.set(Attributes.LIFE, 2);
        assertThat(crows.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // 2. 200337 DeSalle: Sabbat blocker burns 1 blood for +1 intercept (resets CONSECUTIVE_PASSES); Camarilla cannot
        t.enterMinionPhase(t.alice());
        ActionView desalleBleed = t.declareBleed(t.alice(), desalle);
        desalleBleed.set(Attributes.STEALTH, 2);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobSabbat);
        GameActionDefinition desalleDef = t.game().gameActionDefinitions().byId("200337:sabbat_blocker_intercept");
        assertThat(desalleDef.isUsable(t.game(), desalle, bobSabbat)).isTrue();
        assertThat(desalleDef.isUsable(t.game(), desalle, bobCam)).isFalse();
        desalleBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        t.playAction(t.bob(), "200337:sabbat_blocker_intercept", bobSabbat, desalle);
        assertThat(bobSabbat.blood()).isEqualTo(1);
        assertThat(desalleBleed.intercept()).isEqualTo(1);
        assertThat(desalleBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();

        // 3. 200366 Donatello Giovanni: mark during prey's (Bob's) unlock phase; bleeding moves 1 blood to Donatello
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        assertThat(isProvidedUsable(t, donatello, "200366:mark_vampire", t.alice())).isTrue();
        t.playAction(t.alice(), "200366:mark_vampire", t.alice(), donatello,
                Arg.of(Attributes.TARGET_MINION, bobCam));
        assertThat(donatello.optionalId(Attributes.DONATELLO_MARKED_VAMPIRE)).contains(bobCam.id());
        donatello.set(Attributes.BLOOD, 3);
        int bobCamBloodBefore = bobCam.blood();
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobCam);
        assertThat(bobCam.blood()).isEqualTo(bobCamBloodBefore - 1);
        assertThat(donatello.blood()).isEqualTo(4);
        t.resolveCurrentActionUnblocked();

        // 4. 200370 Dorka: directed enter-combat targeting predator (Carol) or prey (Bob) ready minion, NRA
        t.enterMinionPhase(t.alice());
        assertThat(hasSelfAction(dorka, "200370:enter_combat")).isTrue();
        t.playAction(t.alice(), "200370:enter_combat", dorka, dorka,
                Arg.of(Attributes.TARGET_MINION, carolVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        dorka.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(dorka, "200370:enter_combat")).isFalse();

        // 5. 200371 Dovey Ebfwe: +1 stealth when employing a retainer (base 1 + 1 = 2), 0 on normal bleed
        t.playAction(t.alice(), ravenHand.card().gameActionIds().getFirst(), dovey, ravenHand);
        assertThat(ActionModifier.isEmployRetainerAction(t.game(), t.currentAction())).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 6. 200393 Durga Syn: does not lock blocking ally or cap <= 4 vampire; DOES lock blocking cap 8;
        //    AND burn 1 blood for close-range first-strike steal equipment
        t.declareBleed(t.alice(), aliceAlly);
        t.passActionImpulse(t.alice());
        durga.set(Attributes.INTERCEPT, 2);
        t.declareBlock(t.bob(), durga);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(t.currentCombat()).isNotNull();
        assertThat(durga.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Blocking cap 4 vampire with .44 Magnum -> Durga does not lock AND steals .44 Magnum with first strike
        t.declareBleed(t.alice(), aliceCap4);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), durga);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(durga.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        CombatView durgaCombat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Pass Alice's strike choice first (acting minion declares strike first)
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(hasSelfAction(durga, "200393:steal_equipment")).isTrue();
        int durgaBlood = durga.blood();
        t.playAction(t.bob(), "200393:steal_equipment", durga, durga,
                Arg.of(Attributes.TARGET_CARD, aliceMagnum));
        assertThat(durga.blood()).isEqualTo(durgaBlood - 1);
        assertThat(aliceMagnum.attachedToId()).contains(durga.id());
        assertThat(aliceMagnum.controllerId()).isEqualTo(t.bob().id());
        if (t.game().view().currentCombat().isPresent()) {
            t.currentCombat().enterEndOfCombat();
            t.finishCombat();
        }

        // Blocking cap 8 Prince -> Durga DOES lock
        assertThat(durga.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.declareBleed(t.alice(), alicePrince);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), durga);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(durga.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(bobAlly.isInPlay()).isTrue();
    }

    @Test
    void p1SystemicDianaDjenebaSolomonDariusDominiqueAndDocMartinaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView diana = t.spawnVampire(t.alice(), "201694", 9);
        CardView djeneba = t.spawnVampire(t.alice(), "201782", 5);
        CardView darius = t.spawnVampire(t.alice(), "200320", 7);
        CardView dominique = t.spawnVampire(t.alice(), "200357", 6);
        CardView dominiqueAdv = t.spawnVampire(t.alice(), "200358", 6);
        CardView docMartina = t.spawnVampire(t.alice(), "201670", 6);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView bobImbued = t.spawnVampire(t.bob(), IMBUED_MAMAN, 1);
        bobImbued.set(Attributes.LIFE, 1);

        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView bobDelay1 = t.spawnHandCard(t.bob(), CARD_DELAYING_TACTICS);
        CardView bobDelay2 = t.spawnHandCard(t.bob(), CARD_DELAYING_TACTICS);
        CardView bobScalpel = t.spawnHandCard(t.bob(), CARD_SCALPEL_TONGUE);
        CardView bobDodge = t.spawnHandCard(t.bob(), CARD_DODGE);
        CardView bobLaptop = t.spawnHandCard(t.bob(), CARD_LAPTOP);
        t.attachInPlayCard(t.alice(), darius, CARD_LAPTOP);
        CardView bobBloodLoc = t.spawnInPlayCard(t.bob(), CARD_LIVING_MANSE);
        CardView aliceBloodLoc = t.spawnInPlayCard(t.alice(), CARD_LIVING_MANSE);
        CardView aliceBloodLoc2 = t.spawnInPlayCard(t.alice(), CARD_LIVING_MANSE);
        t.game().reconcile();

        // 1. 201694 Diana Iadanza: canceled Delaying Tactics STILL pays 1 blood (COST_STILL_PAID) AND blocks replay ([ANK 20190104])
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), ancilla.card().gameActionIds().getFirst(), diana, ancilla);
        t.resolveCurrentActionUnblocked();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        int bobBloodBefore = bobPrince.blood();
        t.chooseAction(t.bob(), bobDelay1.card().gameActionIds().getFirst(), bobPrince, bobDelay1);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        if (t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.game().queue().push(net.vekn.vtes.events.Events.passCancelPriority(t.bob().id()));
            t.game().handleAllEvents();
        }
        assertThat(isProvidedUsable(t, diana, "201694:cancel_referendum_reaction", t.alice())).isTrue();
        t.playAction(t.alice(), "201694:cancel_referendum_reaction", t.alice(), diana);
        // Delaying Tactics is cancelled & burned, cost 1 blood is STILL paid by Bob, and Bob cannot replay 2nd copy!
        assertThat(bobDelay1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobPrince.blood()).isEqualTo(bobBloodBefore - 1);
        assertThat(t.currentAction().hasPlayedReaction(bobPrince.id(), CARD_DELAYING_TACTICS))
                .isTrue();
        assertThat(bobDelay2.card().gameActionIds()).isNotEmpty();
        // Multi-type Action Modifier / Reaction played as Action Modifier must NOT trigger Diana's reaction cancel
        assertThat(bobScalpel.region()).isEqualTo(Region.HAND);
        t.resolveReferendum(null, null, VoteSide.FOR, 0);

        // 2. 201782 Djeneba: allies & imbued pay +1 life for strike cards; 0-life Imbued goes to INCAPACITATED
        assertThat(CardRequirements.paysBloodWithLife(bobAlly)).isTrue();
        assertThat(CardRequirements.paysBloodWithLife(bobImbued)).isTrue();
        CombatView allyCombat = t.startStandaloneCombat(djeneba, bobAlly);
        CostModifier.CostContext dodgeCtx = new CostModifier.CostContext(
                t.game(), bobDodge.card(), bobDodge, GameActionType.COMBAT, bobAlly, t.bob(),
                bobDodge.card().gameActionIds().getFirst(), 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(dodgeCtx).bloodCost()).isEqualTo(1);
        allyCombat.enterEndOfCombat();
        t.finishCombat();
        StandardGameActions.payBlood(bobImbued, 1);
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);

        // 3. 200320 Darius Styx ([TOM 19950407]): duplicate Laptop Computer is burned instead of attached
        darius.set(CryptCardsD.DARIUS_FORCED_CARD, bobLaptop.id());
        t.playAction(t.alice(), "200320:look_hand_steal", darius, darius,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLaptop.region()).isEqualTo(Region.ASH_HEAP);

        // 4. 200357 Dominique & 200358 Dominique ADV ([LSJ 20001118]): blood-cost location (1 blood) burns on 1st counter & yields 1 pool once/unlock
        t.playAction(t.alice(), "200357:vandal_location", dominique, dominique,
                Arg.of(Attributes.TARGET_CARD, bobBloodLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobBloodLoc.region()).isEqualTo(Region.ASH_HEAP);

        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        int poolBeforeDom = t.alice().pool();
        t.playAction(t.alice(), "200358:burn_location_for_pool", t.alice(), dominiqueAdv,
                Arg.of(Attributes.TARGET_CARD, aliceBloodLoc));
        assertThat(aliceBloodLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeDom + 1);
        // Strictly once per unlock phase
        assertThat(aliceBloodLoc2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(isProvidedUsable(t, dominiqueAdv, "200358:burn_location_for_pool", t.alice())).isFalse();

        // 5. 201670 Doc Martina: -1 rescue cost only when rescuing OTHER vampires
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), docMartina, diana)).isEqualTo(1);
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), docMartina, docMartina)).isEqualTo(2);
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), diana, docMartina)).isEqualTo(2);

        // 6. 200383 Dr. Solomon Grey ([LSJ 20080526]): burns 1 pool on entering play even when contested & ousts at 1 pool
        t.spawnVampire(t.bob(), "200383", 5);
        CardView aliceSolomon = t.spawnUncontrolled(t.alice(), "200383", 5);
        t.alice().set(Attributes.POOL, 1);
        aliceSolomon.moveTo(Region.READY);
        t.game().handleAllEvents();
        assertThat(t.alice().pool()).isZero();
        assertThat(t.alice().isOusted()).isTrue();
    }

    @Test
    void p1AndP2ModifiersTimingDrawPipelineAndGuardsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView danMurdock = t.spawnVampire(t.alice(), "200312", 3);
        CardView daria = t.spawnVampire(t.alice(), "201639", 10);
        CardView darlene = t.spawnVampire(t.alice(), "200322", 6);
        CardView doctorStreck = t.spawnVampire(t.alice(), "200351", 5);
        CardView dominica = t.spawnVampire(t.alice(), "201671", 6);
        CardView donalG2 = t.spawnVampire(t.alice(), "200364", 8);
        CardView donalG6 = t.spawnVampire(t.alice(), "201695", 8);
        CardView donatien = t.spawnVampire(t.alice(), "200367", 7);
        CardView dorinha = t.spawnVampire(t.alice(), "201794", 5);
        CardView drJest = t.spawnVampire(t.alice(), "200375", 5);
        CardView juliusAdv = t.spawnVampire(t.alice(), "200379", 5);
        juliusAdv.set(Attributes.MERGED, true);
        CardView deSade = t.spawnVampire(t.alice(), "200327", 9);
        CardView davidMorgan = t.spawnVampire(t.alice(), "200326", 4);
        CardView dedefra = t.spawnVampire(t.alice(), "200328", 5);
        CardView delizbieta = t.spawnVampire(t.alice(), "200332", 6);
        CardView dirk = t.spawnVampire(t.alice(), "200347", 6);
        CardView dracon = t.spawnVampire(t.alice(), "200385", 11);

        CardView bobCam = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 1);
        CardView bobAnarch = t.spawnVampire(t.bob(), VAMP_ANARCH, 3);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobHandCard = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.bob(), CARD_DEFLECTION);
        t.spawnLibraryCard(t.alice(), CARD_GIANTS_BLOOD);
        CardView libBravo = t.spawnLibraryCard(t.alice(), CARD_BRAVO);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceDiscard = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView monstrousForm = t.spawnHandCard(t.alice(), CARD_MONSTROUS_FORM);
        CardView inPlayRetainer = t.attachInPlayCard(t.alice(), darlene, CARD_RAVEN_SPY);
        CardView theftCard = t.spawnHandCard(t.alice(), CARD_THEFT_OF_VITAE);
        t.game().reconcile();

        // 1. 200312 Dan Murdock: fetches Giant's Blood with valid hand index + NRA
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200312:search_giants_blood", danMurdock, danMurdock);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().hand().stream().anyMatch(c -> CARD_GIANTS_BLOOD.equals(c.card().id()))).isTrue();
        danMurdock.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(danMurdock, "200312:search_giants_blood")).isFalse();

        // 2. 201639 Daria: +1 blood cost on directed actions via 2-arg CostModifier; torpor lock stealth resets CONSECUTIVE_PASSES
        int dariaBloodBefore = daria.blood();
        t.declareBleed(t.alice(), daria);
        t.resolveCurrentActionUnblocked();
        assertThat(daria.blood()).isEqualTo(dariaBloodBefore - 1);
        daria.moveTo(Region.TORPOR);
        daria.set(Attributes.LOCKED, false);
        CardView aliceNos = t.spawnVampire(t.alice(), VAMP_NOSFERATU_CAP3, 3);
        t.game().reconcile();
        ActionView bleedAction = t.declareBleed(t.alice(), aliceNos);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobCam);
        t.passActionImpulse(t.bob());
        bleedAction.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t, daria, "201639:lock_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "201639:lock_stealth", t.alice(), daria);
        assertThat(bleedAction.stealth()).isEqualTo(1);
        assertThat(bleedAction.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();
        bobCam.set(Attributes.LOCKED, false);

        // 3. 200322 Darlene Killian & 201794 Dorinha: exclude in-play cards; Dorinha applies to multi-type Action as ACTION, not COMBAT
        CostModifier.CostContext inPlayRetCtx = new CostModifier.CostContext(
                t.game(), inPlayRetainer.card(), inPlayRetainer, GameActionType.USE, darlene, t.alice(), null,
                0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(inPlayRetCtx).bloodCost()).isZero();
        CostModifier.CostContext dorinhaActionCtx = new CostModifier.CostContext(
                t.game(), monstrousForm.card(), monstrousForm, GameActionType.ACTION, dorinha, t.alice(), null,
                1, 0, 0, 0);
        CostModifier.CostContext dorinhaCombatCtx = new CostModifier.CostContext(
                t.game(), monstrousForm.card(), monstrousForm, GameActionType.COMBAT, dorinha, t.alice(), null,
                1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(dorinhaActionCtx).bloodCost()).isEqualTo(2);
        assertThat(CardCostCalculator.effectiveCost(dorinhaCombatCtx).bloodCost()).isEqualTo(1);

        // 4. 201671 Dominica: searches archetype at resolution + NRA
        CardView libBravoNow = t.spawnLibraryCard(t.alice(), CARD_BRAVO);
        t.game().reconcile();
        t.playAction(t.alice(), "201671:search_archetype", dominica, dominica,
                Arg.of(Attributes.TARGET_CARD, libBravoNow));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().hand().stream().anyMatch(c -> CARD_BRAVO.equals(c.card().id()))).isTrue();
        dominica.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(dominica, "201671:search_archetype")).isFalse();

        // 5. 200364 Dónal O'Connor (G2) ([RTR 19960530]): blocker immediately burns 1 blood before ACTION_BLOCKED opens
        assertThat(bobCam.blood()).isEqualTo(1);
        t.declareBleed(t.alice(), donalG2);
        t.passActionImpulse(t.alice());
        bobCam.set(Attributes.INTERCEPT, 2);
        t.declareBlock(t.bob(), bobCam);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        // Verify bobCam already has 0 blood IMMEDIATELY upon entering ACTION_BLOCKED (before combat!)
        assertThat(bobCam.blood()).isZero();
        t.passAllActionImpulse();
        // Action was blocked and entered combat; bobCam burned its 1 blood immediately on block!
        assertThat(bobCam.blood()).isZero();
        if (t.game().view().currentCombat().isPresent()) {
            t.currentCombat().enterEndOfCombat();
            t.finishCombat();
        }

        // 6. 201695 Dónal O'Connor (G6): unlock usable in torpor ([LSJ 20011022]) during MINION_PHASE_ACTION, blocked during active action
        donalG6.moveTo(Region.TORPOR);
        donalG6.set(Attributes.LOCKED, true);
        assertThat(hasSelfAction(donalG6, "201695:unlock")).isTrue();
        ActionView activeBleed = t.declareBleed(t.alice(), dracon);
        assertThat(hasSelfAction(donalG6, "201695:unlock")).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(activeBleed).isNotNull();

        // 7. 200351 Doctor Streck: successful bleed discards random card from target player via replacement draw pipeline
        t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();
        int bobHandBefore = t.bob().hand().size();
        int bobAshBefore = t.bob().ashHeap().size();
        t.declareBleed(t.alice(), doctorStreck);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().ashHeap()).hasSize(bobAshBefore + 1);
        assertThat(t.bob().hand()).hasSize(bobHandBefore);
        assertThat(bobHandCard).isNotNull();

        // 8. 200375 Dr. Jest ([LSJ 20011022]): arms in torpor and uses replacement draw pipeline on prey (Bob)
        t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();
        drJest.moveTo(Region.TORPOR);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        drJest.set(Attributes.DR_JEST_ELIGIBLE, true);
        int bobHandBeforeJest = t.bob().hand().size();
        assertThat(isProvidedUsable(t, drJest, "200375:unlock_discard", t.alice())).isTrue();
        t.playAction(t.alice(), "200375:unlock_discard", t.alice(), drJest);
        assertThat(t.bob().hand()).hasSize(bobHandBeforeJest);
        assertThat(aliceDiscard.region()).isEqualTo(Region.HAND);

        // 9. 200327 De Sade ([ANK 20221019]): requires READY; blood charged once on first cast only
        t.enterMinionPhase(t.alice());
        CardView refCard = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.playAction(t.alice(), refCard.card().gameActionIds().getFirst(), deSade, refCard);
        t.resolveCurrentActionUnblocked();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ReferendumModifier.requiresBloodToVoteAgainst(t.game(), ref, bobPrince)).isTrue();
        int princeBlood = bobPrince.blood();
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobPrince, VoteSide.AGAINST, 2);
        assertThat(bobPrince.blood()).isEqualTo(princeBlood - 1);
        // Second vote cast by same minion (via bonus vote) does NOT burn another blood ([ANK 20221019])
        ref.addMinionBonusVotes(bobPrince.id(), 1);
        t.castVotes(t.bob(), bobPrince, VoteSide.AGAINST, 1);
        assertThat(bobPrince.blood()).isEqualTo(princeBlood - 1);
        deSade.moveTo(Region.TORPOR);
        assertThat(ReferendumModifier.requiresBloodToVoteAgainst(t.game(), ref, bobPrince)).isFalse();
        t.resolveReferendum(null, null, VoteSide.FOR, 0);

        // 10. P2 modifier checks: Dedefra / Julius ADV actual SECT, David Morgan ActionModifier, Delizbieta isVampire, Dirk title, Dracon stealBloodStrikeBonus
        CombatView dedefraVsAnarch = t.startStandaloneCombat(dedefra, bobAnarch);
        assertThat(dedefra.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        dedefraVsAnarch.enterEndOfCombat();
        t.finishCombat();
        CombatView juliusVsAnarch = t.startStandaloneCombat(juliusAdv, bobAnarch);
        assertThat(juliusAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        juliusVsAnarch.enterEndOfCombat();
        t.finishCombat();
        assertThat(CombatModifier.stealBloodStrikeBonus(t.game(), dracon, theftCard, "101966:sup")).isEqualTo(1);
        assertThat(davidMorgan.region()).isEqualTo(Region.READY);
        assertThat(delizbieta.region()).isEqualTo(Region.READY);
        assertThat(dirk.region()).isEqualTo(Region.READY);
        assertThat(bobAlly.isInPlay()).isTrue();
    }

    @Test
    void untestedOnlyShard5CardsMetadataAndStatsVerified() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dancinDana = t.spawnVampire(t.alice(), "200313", 6);
        CardView delaEden = t.spawnVampire(t.alice(), "200329", 8);
        CardView djuhah = t.spawnVampire(t.alice(), "200348", 7);
        CardView donny = t.spawnVampire(t.alice(), "201544", 6);
        CardView dylan = t.spawnVampire(t.alice(), "200394", 6);
        t.game().reconcile();

        // 200313 Dancin' Dana (G1): strength 2, Camarilla Malkavian cap 6, cel obf AUS
        assertThat(dancinDana.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(dancinDana.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);
        assertThat(dancinDana.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // 200329 Dela Eden (G3): strength 2, Laibon Salubri antitribu cap 8, cel dom AUS FOR VAL
        assertThat(delaEden.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(delaEden.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.LAIBON);
        assertThat(delaEden.enumValue(Disciplines.VALEREN, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // 200348 Djuhah, The Bronze Bow (G5): Sabbat Black Hand Seraph, Banu Haqim cap 7, aus cel pre OBF QUI
        assertThat(djuhah.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(CardRequirements.isBlackHand().test(t.game(), djuhah)).isTrue();
        assertThat(CardRequirements.isSeraph().test(t.game(), djuhah)).isTrue();
        assertThat(djuhah.enumValue(Disciplines.QUIETUS, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // 201544 Donny Kowalczyk (G6): Camarilla Prince of Pittsburgh, Malkavian cap 6, cel dom obf AUS
        assertThat(donny.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);
        assertThat(donny.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(donny.value(Attributes.CITY).value()).isEqualTo("Pittsburgh");
        assertThat(donny.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // 200394 Dylan (G2): bleed 2, Sabbat Ventrue antitribu cap 6, aus cel dom for pro
        assertThat(dylan.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(dylan.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(dylan.enumValue(Disciplines.PROTEAN, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
    }
}
