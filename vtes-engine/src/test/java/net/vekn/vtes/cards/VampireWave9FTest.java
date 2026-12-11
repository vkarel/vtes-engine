package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsHtoI;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 9F Group 5 crypt vampires (final 16 special-text Group 5 vampires,
 * bringing Group 5 to 100% coverage: {@code 200133}, {@code 200140}, {@code 200244},
 * {@code 200365}, {@code 200559}, {@code 200560}, {@code 200599}, {@code 200641}, {@code 200672},
 * {@code 200854}, {@code 200858}, {@code 201008}, {@code 201072}, {@code 201177}, {@code 201298},
 * {@code 201321}).
 */
class VampireWave9FTest {

    private static final String CARD_ARSON = "100094";          // Arson (burn location action)
    private static final String CARD_AUSPEX = "100114";         // Auspex (Master Discipline)
    private static final String CARD_POTENCE = "101424";        // Potence (Master Discipline)
    private static final String CARD_BARRENS = "100135";        // The Barrens (Master Location)
    private static final String CARD_BEWITCHING = "100157";     // Bewitching Oration (Action Modifier, pre)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_CARLTON = "100298";        // Carlton Van Wyk (Ally)
    private static final String CARD_CONDITIONING = "100401";   // Conditioning (Action Modifier, dom)
    private static final String CARD_GOVERN = "100845";         // Govern the Unaligned (Action, dom)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action, 0 terms)
    private static final String VAMP_CAMARILLA = "200080";      // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_BANU_HAQIM = "200650";     // Izhim abd Azrael (Sabbat Banu Haqim, cap 9)
    private static final String VAMP_DOM_PRE = "200946";        // Mary Anne Blaire (Camarilla, DOM PRE, cap 10)
    private static final String VAMP_PRINCE = "200753";         // Karen Suadela (Camarilla Prince, 2 votes, cap 7)
    private static final String VAMP_INNER_CIRCLE = "200049";   // Alexandra (Camarilla Inner Circle, 4 votes, cap 11)

    @Test
    void arianneLorenzoAndMontyCombatAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView arianne = t.spawnVampire(t.alice(), "200133", 7);
        CardView lorenzo = t.spawnVampire(t.alice(), "200858", 9);
        CardView monty = t.spawnVampire(t.alice(), "201008", 8);
        CardView victimA = t.spawnVampire(t.bob(), "201513", 6); // Charles Delmare (has optional press)
        CardView oppTorpor = t.spawnVampire(t.bob(), VAMP_CAMARILLA, 1);
        CardView prince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView innerCircle = t.spawnVampire(t.bob(), VAMP_INNER_CIRCLE, 11);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Arianne (200133): S:CE + 1 post-combat damage unavailable on round 1, usable on round 2
        CombatView c1 = t.startStandaloneCombat(arianne, victimA);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(t.usableActions(arianne, arianne))
                .noneMatch(d -> "200133:strike_ce".equals(d.id()));
        // Resolve round 1 and press to continue into round 2
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.passCombatImpulse(t.alice());
        t.pressFromEffect(t.bob(), "201513:combat", "201513:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(c1.round()).isEqualTo(2);
        assertThat(t.usableActions(arianne, arianne))
                .anyMatch(d -> "200133:strike_ce".equals(d.id()));
        int victimBloodBefore = victimA.blood();
        t.playAction(t.alice(), "200133:strike_ce", arianne, arianne);
        // Opponent declares hand strike (cancelled by S:CE)
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(victimA.blood()).isEqualTo(victimBloodBefore - 1);

        // Lorenzo Detuono (200858): ready at end of combat while opposing minion is in torpor -> burn 5 blood to steal
        oppTorpor.set(Attributes.BLOOD, 0);
        t.startStandaloneCombat(lorenzo, oppTorpor);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.resolveHandStrikeCombat();
        assertThat(oppTorpor.region()).isEqualTo(Region.TORPOR);
        assertThat(isProvidedUsable(t, lorenzo, "200858:steal_minion", t.alice())).isTrue();
        int lorenzoBloodBefore = lorenzo.blood();
        t.playAction(t.alice(), "200858:steal_minion", t.alice(), lorenzo);
        assertThat(lorenzo.blood()).isEqualTo(lorenzoBloodBefore - 5);
        assertThat(oppTorpor.region()).isEqualTo(Region.READY);
        assertThat(oppTorpor.controllerId()).isEqualTo(t.alice().id());
        oppTorpor.set(Attributes.BLOOD, 1); // satisfy mandatory hunt before next non-mandatory action

        // Monty Coven (201008): burn a Prince (2 votes) -> Bishop eligible, Priscus NOT eligible
        t.startStandaloneCombat(monty, prince);
        prince.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(isProvidedUsable(t, monty, "201008:become_bishop", t.alice())).isTrue();
        assertThat(isProvidedUsable(t, monty, "201008:become_priscus", t.alice())).isFalse();
        t.playAction(t.alice(), "201008:become_bishop", t.alice(), monty);
        assertThat(monty.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BISHOP);

        // Monty Coven (201008): burn an Inner Circle (4 votes >= 3) -> Priscus eligible!
        t.startStandaloneCombat(monty, innerCircle);
        innerCircle.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(isProvidedUsable(t, monty, "201008:become_priscus", t.alice())).isTrue();
        t.playAction(t.alice(), "201008:become_priscus", t.alice(), monty);
        assertThat(monty.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRISCUS);
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, net.vekn.vtes.views.PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }

    @Test
    void arnulfHafsaIrisJanetAndOgwonBlockingHooksWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actorDomPre = t.spawnVampire(t.alice(), VAMP_DOM_PRE, 10);
        CardView hafsa = t.spawnVampire(t.alice(), "200559", 6);
        CardView iris = t.spawnVampire(t.alice(), "200641", 1);
        CardView ogwon = t.spawnVampire(t.alice(), "201072", 7);
        CardView arnulf = t.spawnVampire(t.bob(), "200140", 8);
        CardView camBlocker = t.spawnVampire(t.bob(), VAMP_CAMARILLA, 3);
        CardView sabbatBanu = t.spawnVampire(t.bob(), VAMP_BANU_HAQIM, 9);
        CardView janet = t.spawnVampire(t.bob(), "200672", 3);
        CardView carlton = t.spawnAlly(t.bob(), CARD_CARLTON, 4);
        CardView conditioning = t.spawnHandCard(t.alice(), CARD_CONDITIONING);
        t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Arnulf (200140): attempting to block forbids acting minion from playing [dom] modifier Conditioning
        ActionView act1 = t.declareBleed(t.alice(), actorDomPre);
        assertThat(t.usableActions(conditioning, actorDomPre)).isNotEmpty();
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), arnulf);
        // Pass Bob's impulse back to Alice; Conditioning ([dom]) is now forbidden!
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(conditioning, actorDomPre)).isEmpty();
        act1.failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Hafsa (200559): Camarilla blocker must burn 1 blood to attempt to block; Sabbat blocker pays 0
        t.declareBleed(t.alice(), hafsa);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        int camBloodBefore = camBlocker.blood();
        t.declareBlock(t.bob(), camBlocker);
        assertThat(camBlocker.blood()).isEqualTo(camBloodBefore - 1);
        t.currentAction().failCurrentBlock();
        t.passActionImpulseTo(t.bob());
        // Sabbat blocker pays 0 blood
        int sabbatBloodBefore = sabbatBanu.blood();
        t.declareBlock(t.bob(), sabbatBanu);
        assertThat(sabbatBanu.blood()).isEqualTo(sabbatBloodBefore);
        t.currentAction().failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Janet Langer (200672): must burn 1 blood to attempt to block; cannot block at 0 blood
        hafsa.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), hafsa);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        int janetBloodBefore = janet.blood();
        t.declareBlock(t.bob(), janet);
        assertThat(janet.blood()).isEqualTo(janetBloodBefore - 1);
        t.currentAction().failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Janet with 0 blood cannot attempt to block
        janet.set(Attributes.BLOOD, 0);
        actorDomPre.set(Attributes.LOCKED, false);
        ActionView zeroBloodAct = t.declareBleed(t.alice(), actorDomPre);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        assertThatThrownBy(() -> zeroBloodAct.declareBlock(t.bob().id(), janet.id()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.resolveCurrentActionUnblocked();

        // Iris Bennett (200641): blocked by older vampire -> Bob looks at Alice's hand
        ActionView irisAct = t.declareBleed(t.alice(), iris);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        camBlocker.set(Attributes.LOCKED, false);
        t.declareBlock(t.bob(), camBlocker);
        t.passAllActionImpulse();
        assertThat(irisAct.optionalId(CryptCardsHtoI.IRIS_HAND_REVEALED_TO))
                .contains(t.bob().id());
        t.resolveHandStrikeCombat();

        // Ogwon (201072): failing younger vampire or ally blocker burns 1 blood or life
        ActionView ogwonAct = t.declareBleed(t.alice(), ogwon);
        ogwonAct.set(Attributes.STEALTH, 2);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        camBlocker.set(Attributes.LOCKED, false);
        int youngerBloodBefore = camBlocker.blood();
        t.declareBlock(t.bob(), camBlocker);
        t.passActionImpulse(t.bob());
        t.passActionImpulse(t.alice()); // block fails (0 < 2), returns to SELECT_BLOCKERS
        assertThat(camBlocker.blood()).isEqualTo(youngerBloodBefore - 1);
        t.passActionImpulseTo(t.bob());
        int allyLifeBefore = carlton.optionalInteger(Attributes.LIFE, 0);
        t.declareBlock(t.bob(), carlton);
        t.passActionImpulse(t.bob());
        t.passActionImpulse(t.alice()); // block fails (0 < 2), returns to SELECT_BLOCKERS
        assertThat(carlton.optionalInteger(Attributes.LIFE, 0)).isEqualTo(allyLifeBefore - 1);
        t.resolveCurrentActionUnblocked();

        // Hafsa (200559) second clause: Banu Haqim get +1 bleed against Hafsa's controller (Alice)
        janet.set(Attributes.BLOOD, 1); // satisfy mandatory hunts before Bob's bleed
        camBlocker.set(Attributes.BLOOD, 1);
        t.enterMinionPhase(t.bob());
        sabbatBanu.set(Attributes.LOCKED, false);
        ActionView banuBleed = t.declareBleed(t.bob(), sabbatBanu);
        assertThat(banuBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void carlakDonaldSlagAndStylesReferendumHooksWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView carlak = t.spawnVampire(t.alice(), "200244", 5); // cap 8, starts at 5 blood
        CardView slag = t.spawnVampire(t.alice(), "201298", 4);
        CardView styles = t.spawnVampire(t.alice(), "201321", 5);
        CardView donald = t.spawnVampire(t.bob(), "200365", 1);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        CardView bewitching = t.spawnHandCard(t.alice(), CARD_BEWITCHING);
        // Ensure Alice has 7 cards in hand before playing; 1st library card replaces Ancilla, 2nd replaces Bewitching Oration in referendum
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_AUSPEX);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Carlak optional press each combat
        CombatView pressCombat = t.startCombatAtStep(carlak, bobPrince, CombatStep.PRESS, t.alice());
        t.pressFromEffect(t.alice(), "200244:combat", "200244:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(pressCombat.round()).isEqualTo(2);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.resolveHandStrikeCombat();
        t.finishCombat();

        // Political action by Alice (Bob's predator):
        // - Alice plays Bewitching Oration during referendum -> replacement revealed to Slag
        // - Bob casts 0 FOR and 2 AGAINST -> Carlak gains 1 blood (5 -> 6)
        // - Referendum passes -> Bob's Donald Cargill burns 1 blood (1 -> 0)
        carlak.set(Attributes.LOCKED, false);
        carlak.set(Attributes.BLOOD, 5);
        t.playFirstUsableAction(t.alice(), carlak, ancilla);
        t.resolveCurrentActionUnblocked();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);

        // Alice plays Bewitching Oration in referendum and replaces it -> Slag reveals libCard!
        t.playFirstUsableAction(t.alice(), carlak, bewitching);
        assertThat(slag.optionalId(CryptCardHelpers.SLAG_LAST_REVEALED_CARD)).contains(libCard.id());

        // Carlak casts 4 votes FOR (Prince 2 + Bewitching Oration 2); Bob's Prince casts 2 votes AGAINST
        t.castVotes(t.alice(), carlak, VoteSide.FOR, 4);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobPrince, VoteSide.AGAINST, 2);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());

        assertThat(carlak.blood()).isEqualTo(6);
        assertThat(donald.blood()).isEqualTo(0);

        // Styles Margs (201321): Blood Hunt called on Styles gets +2 votes FOR
        ReferendumView bh = StandardGameActions.startBloodHuntReferendum(t.game(), styles, t.alice().id());
        assertThat(bh.effectiveVotesFor()).isEqualTo(2);
    }

    @Test
    void hagarHiramEphraimAndReinerAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hagar = t.spawnVampire(t.alice(), "200560", 6);
        CardView reiner = t.spawnVampire(t.alice(), "201177", 7);
        CardView ephraim = t.spawnVampire(t.alice(), "200854", 6);
        CardView hiram = t.spawnVampire(t.bob(), "200599", 3);
        CardView bobLocation = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView potence = t.spawnHandCard(t.alice(), CARD_POTENCE);
        CardView arson = t.spawnHandCard(t.alice(), CARD_ARSON);
        CardView arsonHand2 = t.spawnHandCard(t.alice(), CARD_ARSON);
        while (t.alice().hand().size() < 8) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        // Put filler cards on top of library so arsonLib stays in library when Hagar refills hand
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView arsonLib = t.spawnLibraryCard(t.alice(), CARD_ARSON);
        t.game().reconcile();

        // Hagar Stone (200560): +1 hand size while ready (7 -> 8)
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);

        // Reiner Stoschka (201177) + Hagar Stone (200560) delayed replacement:
        // Master phase: playing Potence (Master Discipline) acts as a Trifle (+1 master action),
        // AND while Hagar is unlocked on Alice's turn, Alice does NOT replace Potence yet!
        t.enterMasterPhase(t.alice(), 1);
        int handBefore = t.alice().hand().size();
        t.playMaster(t.alice(), potence, CardTestHarness.Arg.of(Attributes.TARGET_MINION, ephraim));
        assertThat(t.alice().masterActions()).isEqualTo(1); // Trifle refunded master action!
        assertThat(t.alice().hand().size()).isEqualTo(handBefore - 1); // Hagar delayed replacement!

        // Locking Hagar immediately triggers delayed replacement back up to 8!
        hagar.set(Attributes.LOCKED, true);
        t.pushAndHandle(Events.checkGameState());
        assertThat(t.alice().hand().size()).isEqualTo(8);

        // Hiram "Hide" DeVries (200599): Arson (0 printed blood) targeting Bob's location costs +1 blood
        t.enterMinionPhase(t.alice());
        int reinerBloodBefore = reiner.blood();
        t.playFirstUsableAction(t.alice(), reiner, arson,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLocation));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLocation.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(reiner.blood()).isEqualTo(reinerBloodBefore - 1);
        assertThat(hiram.region()).isEqualTo(Region.READY);

        // Lord Ephraim Wainwright (200854): search library for duplicate Arson to ash heap, then move to hand on success
        CardView bobLocation2 = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        t.game().reconcile();
        t.playFirstUsableAction(t.alice(), ephraim, arsonHand2,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLocation2));
        assertThat(isProvidedUsable(t, ephraim, "200854:search_action_copy", t.alice())).isTrue();
        t.playAction(t.alice(), "200854:search_action_copy", t.alice(), ephraim,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, arsonLib));
        assertThat(arsonLib.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();
        assertThat(arsonLib.region()).isEqualTo(Region.HAND);
    }
}
