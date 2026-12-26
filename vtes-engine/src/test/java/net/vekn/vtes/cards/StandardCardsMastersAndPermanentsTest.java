package net.vekn.vtes.cards;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.*;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for standard Master cards, Direct Intervention / Sudden Reversal,
 * Equipment, Retainers, and all 27 Location Hunting Grounds.
 */
class StandardCardsMastersAndPermanentsTest {

    private static CardTestHarness createMasterTable() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.enterMasterPhase(t.alice(), 1);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.carol().set(Attributes.MASTER_ACTIONS, 1);
        return t;
    }

    private static void advanceNextTurn(CardTestHarness t) {
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();
    }

    @Test
    void shouldResolveOneShotMasterCardsIncludingCryptAndBloodTransfers() {
        CardTestHarness t = createMasterTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();

        // 1. Ascendance (100104): +1 pool
        CardView ascendance = t.spawnHandCard(t.alice(), "100104");
        t.playMaster(t.alice(), ascendance);
        assertThat(t.alice().pool()).isEqualTo(21);
        assertThat(ascendance.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().masterActions()).isZero();

        // 2. Tribute to the Master (102023): playable with 0 ready vampires
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        CardView tribute0 = t.spawnHandCard(t.alice(), "102023");
        t.playMaster(t.alice(), tribute0);
        assertThat(t.alice().pool()).isEqualTo(21);
        assertThat(tribute0.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Effective Management (100616): requires non-empty crypt; moves top crypt card to uncontrolled
        assertThat(defs.byId("100616").isUsable(t.game(), t.alice())).isFalse();
        CardView crypt1 = t.spawnCryptCard(t.alice(), "200012");
        CardView crypt2 = t.spawnCryptCard(t.alice(), "200077");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(defs.byId("100616").isUsable(t.game(), t.alice())).isTrue();
        CardView effMgmt = t.spawnHandCard(t.alice(), "100616");
        t.playMaster(t.alice(), effMgmt);
        assertThat(crypt1.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(crypt2.region()).isEqualTo(Region.CRYPT);
        assertThat(effMgmt.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Misdirection (101225): requires unlocked ready minion; locks Bob's ready minion for 1 pool
        assertThat(defs.byId("101225").isUsable(t.game(), t.alice())).isFalse();
        CardView bobReady = t.spawnVampire(t.bob(), "201663", 4);
        CardView aliceTorpor = t.spawnTorporVampire(t.alice(), "200012", 2);
        aliceTorpor.set(Attributes.LOCKED, false);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(defs.byId("101225").isUsable(t.game(), t.alice())).isTrue();
        CardView misdirection = t.spawnHandCard(t.alice(), "101225");
        t.chooseAction(t.alice(), "101225", t.alice(), misdirection);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceTorpor))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(aliceTorpor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobReady).passCancelWindow();
        assertThat(t.alice().pool()).isEqualTo(20);
        assertThat(bobReady.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(defs.byId("101225").isUsable(t.game(), t.alice())).isFalse();

        // 5. Tribute to the Master (102023) with multiple vampires
        CardView aliceR1 = t.spawnVampire(t.alice(), "200077", 3);
        CardView aliceR2 = t.spawnVampire(t.alice(), "200136", 1);
        CardView aliceR0 = t.spawnVampire(t.alice(), "200197", 0);
        CardView tribute1 = t.spawnHandCard(t.alice(), "102023");
        t.playMaster(t.alice(), tribute1);
        assertThat(t.alice().pool()).isEqualTo(22);
        assertThat(aliceR1.blood()).isEqualTo(2);
        assertThat(aliceR2.blood()).isZero();
        assertThat(aliceR0.blood()).isZero();
        assertThat(aliceTorpor.blood()).isEqualTo(2);
        assertThat(bobReady.blood()).isEqualTo(4);

        // 6. Minion Tap (101217): rejects 0 and > blood; clamps if blood drops mid-cancel
        CardView aliceRich = t.spawnVampire(t.alice(), "201664", 6);
        CardView tapCard = t.spawnHandCard(t.alice(), "101217");
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.chooseAction(t.alice(), "101217", t.alice(), tapCard)
                .provideArg(t.alice(), Attributes.TARGET_MINION, aliceRich);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.AMOUNT, "0"))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.AMOUNT, "7"))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(aliceRich.blood()).isEqualTo(6);
        t.provideArg(t.alice(), Attributes.AMOUNT, "4");
        aliceRich.set(Attributes.BLOOD, 2); // blood drops during cancel window -> clamps from 4 to 2
        t.passCancelWindow();
        assertThat(aliceRich.blood()).isZero();
        assertThat(t.alice().pool()).isEqualTo(24);
        assertThat(tapCard.region()).isEqualTo(Region.ASH_HEAP);

        // 7. Zillah's Valley (102207): requires cap >= 8 uncontrolled vampire; adds 4 blood for 5 pool
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(defs.byId("102207").isUsable(t.game(), t.alice())).isFalse();
        CardView cap7Unc = t.spawnUncontrolled(t.alice(), "200042", 0);
        assertThat(defs.byId("102207").isUsable(t.game(), t.alice())).isFalse();
        CardView cap8Unc = t.spawnUncontrolled(t.alice(), "201663", 0);
        assertThat(defs.byId("102207").isUsable(t.game(), t.alice())).isTrue();

        CardView zillah = t.spawnHandCard(t.alice(), "102207");
        t.chooseAction(t.alice(), "102207", t.alice(), zillah);
        var zillahPrompt = (ArgumentPromptSpec.EntityChoiceSpec) t.game().view()
                .currentGameAction().orElseThrow()
                .argumentPromptSpec().orElseThrow();
        assertThat(zillahPrompt.candidateIds())
                .containsExactly(cap8Unc.id())
                .doesNotContain(cap7Unc.id());
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_CARD, cap7Unc))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(cap7Unc.blood()).isZero();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cap8Unc).passCancelWindow();
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(cap8Unc.blood()).isEqualTo(4);
        assertThat(zillah.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldHandleDirectInterventionCancellationAndSuddenReversalInteraction() {
        CardTestHarness t = createMasterTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView madison = t.spawnVampire(t.alice(), "201557", 6);
        CardView ascendance = t.spawnHandCard(t.alice(), "100104");
        CardView legalSup1 = t.spawnHandCard(t.alice(), "101089");
        CardView legalSup2 = t.spawnHandCard(t.alice(), "101089");
        CardView di1 = t.spawnHandCard(t.bob(), "100545");
        CardView di2 = t.spawnHandCard(t.bob(), "100545");
        CardView srCharles = t.spawnHandCard(t.carol(), "101896");

        // 1. Direct Intervention CANNOT cancel Master card (Ascendance)
        t.chooseAction(t.alice(), "100104", t.alice(), ascendance);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());
        assertThat(defs.byId("100545").isUsable(t.game(), t.bob())).isFalse();
        assertThat(defs.byId("101896").isUsable(t.game(), t.bob())).isTrue();
        t.passCancelWindow();

        // 2. Direct Intervention CANNOT cancel built-in standard_bleed
        t.enterMinionPhase(t.alice()).chooseAction(t.alice(), StandardGameActions.BLEED, madison);
        assertThat(defs.byId("100545").isUsable(t.game(), t.bob())).isFalse();
        t.passCancelWindow().resolveCurrentActionUnblocked();

        // Legal Manipulations + Direct Intervention cancels action as played
        t.bob().set(Attributes.POOL, 20);
        madison.set(Attributes.LOCKED, false);
        t.chooseAction(t.alice(), "101089_2", madison, legalSup1);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());
        assertThat(defs.byId("100545").isUsable(t.game(), t.bob())).isTrue();

        t.playMaster(t.bob(), di1);

        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(madison.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(madison.blood()).isEqualTo(6);
        assertThat(legalSup1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(di1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(t.bob().masterActions()).isZero();

        // 3. Sudden Reversal (Carol) cancels Direct Intervention (Bob) -> Bob pays 0 pool, Legal Manipulations resolves
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.bob().set(Attributes.OUT_OF_TURN_MASTER_USED, (String) null);
        t.chooseAction(t.alice(), "101089_2", madison, legalSup2)
                .chooseAction(t.bob(), "100545", t.bob(), di2);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.carol().id());

        t.chooseAction(t.carol(), "101896", t.carol(), srCharles);
        // Pass Sudden Reversal's cancel window only (returning to Legal Manipulations' cancel window)
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                && t.game().view().currentGameAction()
                .map(ga -> "101896".equals(ga.definition().id())).orElse(false)) {
            t.pushAndHandle(Events.passCancelPriority(
                    t.game().view().priorityPlayerId().orElseThrow()));
        }

        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(di2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(srCharles.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());

        t.passCancelWindow();
        assertThat(t.game().view().currentAction()).isPresent();
    }

    @Test
    void shouldAttachInPlayMastersAndElderLibraryAcrossContestsAndSerialization() {
        CardTestHarness t = createMasterTable();
        CardView bobGangrelAnti = t.spawnVampire(t.bob(), "200197", 3);
        CardView bobGangrel = t.spawnVampire(t.bob(), "200077", 3);
        CardView aliceSalubri = t.spawnVampire(t.alice(), "201663", 8);
        t.alice().set(Attributes.MASTER_ACTIONS, 10);

        CardView bestial = t.spawnHandCard(t.alice(), "100154");
        CardView atavism = t.spawnHandCard(t.alice(), "100804");
        CardView sight1 = t.spawnHandCard(t.alice(), "101780");
        CardView elder1 = t.spawnHandCard(t.alice(), "100620");

        // Bestial Visage (-1 stealth) & Gangrel Atavism (-1 bleed)
        t.playMaster(t.alice(), bestial, Arg.of(Attributes.TARGET_MINION, bobGangrelAnti));
        assertThat(bestial.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobGangrelAnti.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        t.playMaster(t.alice(), atavism, Arg.of(Attributes.TARGET_MINION, bobGangrel));
        assertThat(atavism.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobGangrel.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();

        // Sight Beyond Sight (+1 intercept, unique) -> contested when Bob plays a second copy
        t.playMaster(t.alice(), sight1, Arg.of(Attributes.TARGET_MINION, aliceSalubri));
        assertThat(sight1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceSalubri.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        CardView bobSalubri = t.spawnVampire(t.bob(), "201781", 7);
        CardView sight2 = t.spawnHandCard(t.bob(), "101780");
        t.game().view().setActivePlayer(t.bob().id());
        t.playMaster(t.bob(), sight2, Arg.of(Attributes.TARGET_MINION, bobSalubri));
        assertThat(sight1.isContested()).isTrue();
        assertThat(sight2.isContested()).isTrue();
        assertThat(aliceSalubri.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        assertThat(bobSalubri.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        t.game().view().setActivePlayer(t.alice().id());
        t.bob().set(Attributes.MASTER_ACTIONS, 1);

        // Elder Library (100620): pays 1 pool, +1 hand size (7 -> 8), survives JSON round-trip, contests on duplicate
        t.playMaster(t.alice(), elder1);
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(elder1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().handSize()).isEqualTo(8);

        Game restored = new Game.Builder().environment(t.env()).fromJson(t.game().toJson()).build();
        restored.reconcile();
        assertThat(restored.getView(t.alice().id(), PlayerView.class).handSize()).isEqualTo(8);

        CardView elder2 = t.spawnHandCard(t.bob(), "100620");
        t.game().view().setActivePlayer(t.bob().id());
        t.playMaster(t.bob(), elder2);
        assertThat(elder1.isContested()).isTrue();
        assertThat(elder2.isContested()).isTrue();
        assertThat(t.alice().handSize()).isEqualTo(7);
        assertThat(t.bob().handSize()).isEqualTo(7);
    }

    @Test
    void shouldResolveEquipmentCardsWithCostsDuplicatesStealthAndContests() {
        CardTestHarness t = CardTestHarness.threePlayer();
        GameActionDefinitions defs = t.env().gameActionDefinitions();

        CardView alcoan = t.spawnVampire(t.alice(), "200042", 7); // Harbinger
        CardView adelaide = t.spawnVampire(t.alice(), "200012", 4); // Malkavian
        CardView aliceBlockerCheck = t.spawnVampire(t.alice(), "201664", 8);
        CardView bobMinion = t.spawnVampire(t.bob(), "201663", 8);
        CardView charlesInterceptor = t.spawnVampire(t.carol(), "200040", 6);
        CardView enhanced = t.spawnHandCard(t.carol(), "100644");

        CardView razor1 = t.spawnHandCard(t.alice(), "100003");
        CardView razorBlocked = t.spawnHandCard(t.alice(), "100003");
        CardView laptop1 = t.spawnHandCard(t.alice(), "101073");
        CardView laptop2 = t.spawnHandCard(t.alice(), "101073");
        CardView bikeAlice = t.spawnHandCard(t.alice(), "101856");
        CardView bikeAliceDup = t.spawnHandCard(t.alice(), "101856");
        CardView bikeBob = t.spawnHandCard(t.bob(), "101856");
        CardView mask1 = t.spawnHandCard(t.alice(), "100657");

        // 1. Aaron's Feeding Razor (100003): undirected +1 stealth, pays 1 pool, +1 hunt (1 -> 2)
        t.playAction(t.alice(), "100003", adelaide, razor1);
        ActionView equipAct = t.currentAction();
        assertThat(equipAct.isDirected()).isFalse();
        assertThat(equipAct.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(razor1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(adelaide.attachedViews()).contains(razor1);

        adelaide.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, adelaide, null);
        assertThat(t.currentAction().huntAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(adelaide.blood()).isEqualTo(6);

        // 2. Second unique Aaron's Feeding Razor cannot be equipped while Alice controls the first;
        // once the first leaves play, a blocked equip pays 0 pool and goes to ASH_HEAP (Carol blocks with Enhanced Senses)
        adelaide.set(Attributes.LOCKED, false);
        assertThat(defs.byId("100003").isUsable(t.game(), razorBlocked, adelaide)).isFalse();
        StandardGameActions.burnPermanentToAshHeap(t.game(), razor1);
        t.game().reconcile();
        t.playAction(t.alice(), "100003", adelaide, razorBlocked)
                .passActionImpulse(t.alice())
                .declineBlocks(t.bob())
                .passActionImpulse(t.alice())
                .passActionImpulse(t.bob())
                .declareBlock(t.carol(), charlesInterceptor)
                .playAction(t.carol(), "100644", charlesInterceptor, enhanced)
                .passActionImpulse(t.carol())
                .declareBlocked(t.alice())
                .passActionImpulse(t.carol())
                .resolveHandStrikeCombat();
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(razorBlocked.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Laptop Computer (101073): +1 bleed, forbids second copy on same minion
        t.playAction(t.alice(), "101073", alcoan, laptop1).resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(18);
        assertThat(alcoan.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        alcoan.set(Attributes.LOCKED, false);
        assertThat(defs.byId("101073").isUsable(t.game(), alcoan)).isFalse();
        assertThat(defs.byId("101073").isUsable(t.game(), aliceBlockerCheck)).isTrue();
        t.playAction(t.alice(), "101073", aliceBlockerCheck, laptop2).resolveCurrentActionUnblocked();
        assertThat(aliceBlockerCheck.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // 4. Sport Bike (101856): +1 intercept, non-unique, forbids duplicate on same minion
        t.playAction(t.alice(), "101856", alcoan, bikeAlice).resolveCurrentActionUnblocked();
        assertThat(alcoan.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        alcoan.set(Attributes.LOCKED, false);
        aliceBlockerCheck.set(Attributes.LOCKED, false);
        assertThat(defs.byId("101856").isUsable(t.game(), alcoan)).isFalse();
        assertThat(defs.byId("101856").isUsable(t.game(), aliceBlockerCheck)).isTrue();
        t.playAction(t.alice(), "101856", aliceBlockerCheck, bikeAliceDup).resolveCurrentActionUnblocked();
        assertThat(aliceBlockerCheck.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        t.game().view().setActivePlayer(t.bob().id());
        t.playAction(t.bob(), "101856", bobMinion, bikeBob).resolveCurrentActionUnblocked();
        assertThat(bikeAlice.isContested()).isFalse();
        assertThat(bikeBob.isContested()).isFalse();
        assertThat(bobMinion.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(alcoan.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 5. Erebus Mask (100657): Harbinger of Skulls only, unique, +1 stealth only on Harbinger
        t.game().view().setActivePlayer(t.alice().id());
        assertThat(defs.byId("100657").isAssignable(t.game(), adelaide)).isFalse();
        t.playAction(t.alice(), "100657", alcoan, mask1).resolveCurrentActionUnblocked();
        assertThat(alcoan.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        alcoan.detachView(mask1);
        adelaide.attachView(mask1);
        assertThat(adelaide.integerValue(Attributes.STEALTH, 0).value()).isZero();
    }

    @Test
    void shouldResolveAllSevenRetainersWithLifeCostEffectLevelClanAndContest() {
        CardTestHarness t = CardTestHarness.threePlayer();
        GameActionDefinitions defs = t.env().gameActionDefinitions();

        CardView adrino = t.spawnVampire(t.alice(), "201664", 8); // Tzimisce ANI
        CardView accorri = t.spawnVampire(t.alice(), "200010", 6); // Giovanni ani
        CardView adelaide = t.spawnVampire(t.alice(), "200012", 4); // Malkavian
        CardView arishat = t.spawnVampire(t.alice(), "200136", 6); // Baali
        CardView bobActor = t.spawnVampire(t.bob(), "201663", 8);

        CardView simmons = t.spawnHandCard(t.alice(), "101015");
        CardView tasha = t.spawnHandCard(t.alice(), "101943");
        CardView winthrop = t.spawnHandCard(t.alice(), "101249");
        CardView ravenInf = t.spawnHandCard(t.alice(), "101550");
        CardView ravenSup = t.spawnHandCard(t.alice(), "101550");
        CardView revenant = t.spawnHandCard(t.alice(), "101628");
        CardView muse = t.spawnHandCard(t.alice(), "100338");
        CardView dhabi = t.spawnHandCard(t.alice(), "100484");
        CardView simmonsBob = t.spawnHandCard(t.bob(), "101015");

        // 1. J. S. Simmons, Esq., Tasha Morgan, Mr. Winthrop
        t.playAction(t.alice(), "101015", accorri, simmons).resolveCurrentActionUnblocked();
        assertThat(simmons.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        accorri.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101943", accorri, tasha).resolveCurrentActionUnblocked();
        assertThat(tasha.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        accorri.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101249", accorri, winthrop).resolveCurrentActionUnblocked();
        assertThat(winthrop.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(accorri.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 2. Raven Spy: [ani] = 1 life, 1 blood; [ANI] = 2 life, 1 blood, +1 intercept
        accorri.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101550", accorri, ravenInf).resolveCurrentActionUnblocked();
        assertThat(accorri.blood()).isEqualTo(5);
        assertThat(ravenInf.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(ravenInf.effectLevel()).contains(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(accorri.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);

        t.playAction(t.alice(), "101550_2", adrino, ravenSup).resolveCurrentActionUnblocked();
        assertThat(adrino.blood()).isEqualTo(7);
        assertThat(ravenSup.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(ravenSup.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(adrino.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 3. Revenant: Tzimisce only, 1 blood, 2 life, +1 intercept
        assertThat(defs.byId("101628").isAssignable(t.game(), adelaide)).isFalse();
        adrino.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101628", adrino, revenant).resolveCurrentActionUnblocked();
        assertThat(adrino.blood()).isEqualTo(6);
        assertThat(revenant.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(adrino.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);

        // 4. Childling Muse: Malkavian only, 1 pool, 1 life, +1 bleed only on Malkavian
        assertThat(defs.byId("100338").isAssignable(t.game(), arishat)).isFalse();
        t.playAction(t.alice(), "100338", adelaide, muse).resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(muse.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(adelaide.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        adelaide.detachView(muse);
        arishat.attachView(muse);
        assertThat(arishat.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 5. D'habi Revenant: Baali only, 2 life, +1 bleed only on Baali
        t.playAction(t.alice(), "100484", arishat, dhabi).resolveCurrentActionUnblocked();
        assertThat(dhabi.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(arishat.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // 6. Unique Retainer Contest (Bob employs J. S. Simmons, Esq.)
        t.game().view().setActivePlayer(t.bob().id());
        t.playAction(t.bob(), "101015", bobActor, simmonsBob).resolveCurrentActionUnblocked();
        assertThat(simmons.isContested()).isTrue();
        assertThat(simmonsBob.isContested()).isTrue();
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(bobActor.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
    }

    @Test
    void shouldResolveAll27LocationHuntingGroundsWithClanChecksUniquenessUnlockFeedingAndCleanup() {
        CardTestHarness t = createMasterTable();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        List<String> allLocationHuntingGroundIds = new ArrayList<>(List.of(
                "100015", "100049", "100108", "100136", "102287",
                "100288", "100426", "100724", "100996", "101102",
                "101243", "101354", "101415", "101421", "101753",
                "101808", "101821", "101953", "102066", "102075",
                "102084", "102150", "102212",
                "102311", "101344", "101030", "101404"));

        for (String id : allLocationHuntingGroundIds) {
            Card card = t.cards().byId(id);
            if ("101404".equals(id)) {
                // Poacher's Hunting Ground (101404) is non-unique per KRCG text
                assertThat(card.isUnique()).as("non-unique for %s", id).isFalse();
            } else {
                assertThat(card.isUnique()).as("unique for %s", id).isTrue();
            }
            assertThat(card.isLocation()).as("location for %s", id).isTrue();
            assertThat(card.isHuntingGround()).as("huntingGround for %s", id).isTrue();
        }
        assertThat(t.cards().byId("102032").isLocation()).isFalse();

        CardView tremere = t.spawnVampire(t.alice(), "200058", 1); // Almiro Suarez, cap 2
        CardView malkavian = t.spawnVampire(t.alice(), "200012", 3); // Adelaide Davis, cap 4
        CardView bobTremere = t.spawnVampire(t.bob(), "200058", 1);

        CardView academicAlice = t.spawnHandCard(t.alice(), "100015");
        CardView asylumAlice = t.spawnHandCard(t.alice(), "100108");
        CardView universityAlice = t.spawnHandCard(t.alice(), "102075"); // Tremere antitribu (not present)
        CardView academicBob = t.spawnHandCard(t.bob(), "100015");

        assertThat(defs.byId("102075").isUsable(t.game(), universityAlice, t.alice())).isFalse();

        t.alice().set(Attributes.MASTER_ACTIONS, 2);
        t.playMaster(t.alice(), academicAlice).playMaster(t.alice(), asylumAlice);
        assertThat(t.alice().pool()).isEqualTo(16);
        assertThat(academicAlice.region()).isEqualTo(Region.IN_PLAY);
        assertThat(academicAlice.attachedToId()).contains(t.alice().id());
        assertThat(asylumAlice.region()).isEqualTo(Region.IN_PLAY);

        // Not usable during MASTER phase
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100015_2", "100108_2");

        // Advance to Alice's UNLOCK phase; opponent cannot use Alice's hunting grounds
        t.enterUnlockPhase(t.alice());
        assertThat(t.bob().usableGameActions()).isEmpty();

        // Academic HG feeds Adelaide (any clan, reaches cap 4)
        t.playAction(t.alice(), "100015_2", t.alice(), academicAlice, Arg.of(Attributes.TARGET_MINION, malkavian));
        assertThat(malkavian.blood()).isEqualTo(4);
        assertThat(malkavian.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0)).isEqualTo(1);
        assertThat(academicAlice.optionalInteger(Attributes.HUNTING_GROUND_USED, 0)).isEqualTo(1);

        ClientStateSerializer serializer = ClientStateSerializer.create();
        List<ClientChooseAction> aliceChoices = serializer.project(t.game(), t.alice().id())
                .players().stream()
                .filter(p -> p.id().equals(t.alice().id()))
                .findFirst().orElseThrow()
                .possibleGameActions();
        assertThat(aliceChoices).noneMatch(c -> "100015_2".equals(c.actionId()));
        assertThat(aliceChoices).anyMatch(c -> "100108_2".equals(c.actionId()));

        // Asylum HG rejects Adelaide (already marked), succeeds on Almiro Suarez (capped at 2)
        t.chooseAction(t.alice(), "100108_2", t.alice(), asylumAlice);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, malkavian))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, tremere).passCancelWindow();
        assertThat(tremere.blood()).isEqualTo(2);
        assertThat(tremere.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0)).isEqualTo(1);

        // Leaving UNLOCK phase automatically clears temporary HG counters
        t.enterMasterPhase(t.alice(), 1);
        assertThat(malkavian.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED)).isEmpty();
        assertThat(tremere.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED)).isEmpty();
        assertThat(academicAlice.optionalInteger(Attributes.HUNTING_GROUND_USED)).isEmpty();
        assertThat(asylumAlice.optionalInteger(Attributes.HUNTING_GROUND_USED)).isEmpty();

        // Bob plays duplicate Academic HG -> both copies contested and revoked
        assertThat(bobTremere.blood()).isEqualTo(1);
        t.enterMasterPhase(t.bob(), 1).playMaster(t.bob(), academicBob);
        assertThat(academicAlice.isContested()).isTrue();
        assertThat(academicBob.isContested()).isTrue();

        t.enterUnlockPhase(t.alice());
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100015_2")
                .contains("100108_2");
    }

    @Test
    void shouldResolveSpecialLocationHuntingGroundsBurialSitePalaceJungleAndPoachers() {
        CardTestHarness t = createMasterTable();
        CardView guruhiEmpty = t.spawnVampire(t.alice(), "200130", 0); // Aren, Guruhi cap 7, 0 blood
        CardView guruhiBlooded = t.spawnVampire(t.alice(), "201053", 2); // Ngozi, Guruhi cap 9
        CardView akunanse = t.spawnVampire(t.alice(), "200028", 6); // Aisata Swanou, Akunanse & Laibon cap 7
        CardView anarch1 = t.spawnVampire(t.alice(), "200030", 2); // Aisha az-Zahra, Anarch cap 9
        CardView anarch2 = t.spawnVampire(t.alice(), "201664", 3); // Adrino Manauara, Anarch cap 8
        CardView pathVamp = t.spawnVampire(t.alice(), "201734", 1); // Abderrahim, Death and the Soul cap 9

        // Bob controls 2 non-derivative HGs (Alice's own HGs must not count toward Poacher's X = 2)
        t.attachInPlayCard(t.bob(), t.bob(), "101808");
        t.attachInPlayCard(t.bob(), t.bob(), "102150");

        CardView burial = t.spawnHandCard(t.alice(), "102311");
        CardView palace = t.spawnHandCard(t.alice(), "101344");
        CardView jungle = t.spawnHandCard(t.alice(), "101030");
        CardView poachers = t.spawnHandCard(t.alice(), "101404");

        t.alice().set(Attributes.MASTER_ACTIONS, 4);
        t.playMaster(t.alice(), burial)
                .playMaster(t.alice(), palace)
                .playMaster(t.alice(), jungle)
                .playMaster(t.alice(), poachers);
        assertThat(t.alice().pool()).isEqualTo(16); // 2 + 1 + 1 + 0 = 4 pool

        t.enterUnlockPhase(t.alice());

        // Jungle stores 1 blood & locks
        t.playAction(t.alice(), "101030_2", t.alice(), jungle);
        assertThat(jungle.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(jungle.blood()).isEqualTo(1);
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("101030_2", "101030_3");

        // Palace rejects 0-blood Guruhi, feeds blooded Guruhi
        t.chooseAction(t.alice(), "101344_2", t.alice(), palace);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, guruhiEmpty))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, guruhiBlooded).passCancelWindow();
        assertThat(guruhiBlooded.blood()).isEqualTo(3);

        // Burial Site feeds pathVamp
        t.playAction(t.alice(), "102311_2", t.alice(), burial, Arg.of(Attributes.TARGET_MINION, pathVamp));
        assertThat(pathVamp.blood()).isEqualTo(2);

        // Poacher's feeds anarch1 then anarch2 (X=2), then becomes unusable
        t.playAction(t.alice(), "101404_2", t.alice(), poachers, Arg.of(Attributes.TARGET_MINION, anarch1));
        assertThat(anarch1.blood()).isEqualTo(3);
        t.playAction(t.alice(), "101404_2", t.alice(), poachers, Arg.of(Attributes.TARGET_MINION, anarch2));
        assertThat(anarch2.blood()).isEqualTo(4);
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id())).doesNotContain("101404_2");

        // Advance full table round back to Alice's next UNLOCK phase
        advanceNextTurn(t);
        advanceNextTurn(t);
        advanceNextTurn(t);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(jungle.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Top up Jungle to 2 stored blood -> moves stored blood to akunanse (capped at cap 7: 6 -> 7)
        jungle.set(Attributes.BLOOD, "2");
        t.playAction(t.alice(), "101030_3", t.alice(), jungle, Arg.of(Attributes.TARGET_MINION, akunanse));
        assertThat(jungle.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(jungle.blood()).isZero();
        assertThat(akunanse.blood()).isEqualTo(7);
        assertThat(akunanse.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0)).isEqualTo(1);
    }

    @Test
    void shouldRestrictHuntingGroundsStrictlyToTheirControllerDuringOpponentUnlockPhase() {
        CardTestHarness t = createMasterTable();
        t.spawnVampire(t.alice(), "200028", 3);
        t.spawnVampire(t.alice(), "200030", 2);
        t.spawnVampire(t.bob(), "200028", 3); // Laibon
        t.spawnVampire(t.bob(), "200030", 2); // Anarch

        t.attachInPlayCard(t.alice(), t.alice(), "100015");
        CardView aliceJungle = t.attachInPlayCard(t.alice(), t.alice(), "101030");
        t.attachInPlayCard(t.alice(), t.alice(), "101404");
        aliceJungle.set(Attributes.BLOOD, "1");
        t.game().reconcile();

        // Advance to Bob's UNLOCK phase; Bob has ready vampires, but Alice controls the HGs
        advanceNextTurn(t);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.bob().id());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);

        assertThat(t.bob().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100015_2", "101030_2", "101030_3", "101404_2");

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientPlayer bobProjected = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.ALL)
                .players().stream()
                .filter(p -> p.id().equals(t.bob().id()))
                .findFirst().orElseThrow();
        assertThat(bobProjected.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain("100015_2", "101030_2", "101030_3", "101404_2");

        // Advance back to Alice's UNLOCK phase (bob -> carol -> alice)
        advanceNextTurn(t);
        advanceNextTurn(t);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .contains("100015_2", "101030_2", "101030_3");
    }
}
