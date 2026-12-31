package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 4 Event cards (final 7 rule-bending Events) plus global verification
 * that all 40 Event cards in {@link StandardCards} are implemented:
 * {@code 100011}, {@code 100217}, {@code 100612}, {@code 101614}, {@code 101639},
 * {@code 101640}, and {@code 102095}.
 */
class EventCardsWave4Test {

    private static final String VAMP_IND_10 = "200769";         // Kemintiri (Independent, cap 10)
    private static final String VAMP_IND_10_B = "201042";       // Nefertiti (Independent, cap 10)
    private static final String VAMP_DOM_PRE = "200848";        // Lodin (cap 8, DOM PRE)
    private static final String VAMP_OBT = "200070";            // Ambrosio Luis Moncada (cap 10, DOM OBT POT PRE)
    private static final String VAMP_CAP_2 = "200088";          // Angel (cap 2)
    private static final String IMBUED_MAMAN = "200907";        // Maman Boumba (Imbued, inn/mar/ven? no red)
    private static final String CARD_GOVERN = "100845";         // Govern the Unaligned ([dom]/[DOM])
    private static final String CARD_SHADOW_PLAY = "101743";    // Shadow Play ([obt] modifier, 1 blood)
    private static final String CARD_BLOOD_DOLL = "100199";     // Master filler
    private static final String CARD_REACT_CONV = "101557";     // React with Conviction (Conviction)
    private static final String CARD_ABJURE = "100007";         // Abjure (Power requiring [red])

    @Test
    void allFortyEventCardsAreImplemented() {
        Cards cards = CardTestHarness.sharedCards();
        List<Card> allEvents = cards.all().stream()
                .filter(c -> CardTypes.EVENT.equalsIgnoreCase(c.get(Card.TYPE)))
                .toList();
        assertThat(allEvents).hasSize(40);
        for (Card eventCard : allEvents) {
            assertThat(eventCard.isImplemented())
                    .as("Event %s (%s) should be implemented", eventCard.id(), eventCard.name())
                    .isTrue();
        }
    }

    @Test
    void absimiliardsArmySpawnsTextlessGhoulAllyRemovesOnLeaveOrBurnAndBurnsOnOust() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView army = t.spawnHandCard(t.alice(), "100011");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libTop1 = t.spawnLibraryCard(t.alice(), CARD_GOVERN);
        CardView libTop2 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Requires 1 other Gehenna event in play
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(army, t.alice())).isEmpty();
        t.spawnInPlayCard(t.carol(), "100215");
        t.chooseAction(t.alice(), "100011", t.alice(), army);
        t.passCancelWindow();

        assertThat(army.isInPlay()).isTrue();
        // Delayed replacement until a Methuselah is ousted
        assertThat(libTop1.region()).isEqualTo(Region.LIBRARY);

        // Unlock phase: Alice puts top library card in play as a 2-life, 2-strength, 1-bleed ghoul ally
        t.advanceToNextUnlock(t.alice());
        assertThat(t.isProvidedUsable(army, "100011:spawn_ghoul", t.alice())).isTrue();
        t.chooseAction(t.alice(), "100011:spawn_ghoul", t.alice(), army);

        assertThat(libTop1.region()).isEqualTo(Region.READY);
        assertThat(libTop1.optionalBoolean(Attributes.ABSIMILIARD_GHOUL, false)).isTrue();
        assertThat(libTop1.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(libTop1.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(2);
        assertThat(CardRequirements.isAlly().test(t.game(), libTop1)).isTrue();
        assertThat(CardRequirements.isMonster().test(t.game(), libTop1)).isTrue();

        // Ghoul can bleed for 1
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "100011:ghoul_bleed", libTop1, army);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Ousting Carol burns Absimiliard's Army, removes remaining ghouls from game, and releases replacement
        t.game().view().oustPlayer(t.carol());
        t.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(army.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libTop1.region()).isEqualTo(Region.REMOVED);
        assertThat(libTop2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void bloodWeakensDelaysDisciplineCardReplacementUntilActionEndOrEmptyHand() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_OBT, 6);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAP_2, 2);
        t.spawnInPlayCard(t.carol(), "100217");

        CardView shadowPlay = t.spawnHandCard(t.alice(), CARD_SHADOW_PLAY);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // During a bleed action's block attempt, playing [obt] modifier Shadow Play does NOT replace while hand is non-empty
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), vamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        String shadowPlayActionId = shadowPlay.card().gameActionIds().getFirst();
        t.playAction(t.alice(), shadowPlayActionId, vamp, shadowPlay);
        t.passCancelWindow();

        assertThat(t.alice().hand()).hasSize(6);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Once action ends, delayed replacement releases and Alice draws
        t.resolveCurrentActionUnblocked();
        assertThat(libCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void edgeExplosionGrantsUnmetPowerAccessAndOncePerTurnConvictionFromAshHeap() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_MAMAN, 0);
        imbued.set(Attributes.LIFE, 4);
        CardView convInAsh = t.spawnAshHeapCard(t.alice(), CARD_REACT_CONV);
        CardView edgeExp = t.spawnHandCard(t.alice(), "100612");

        // Without Edge Explosion, Maman Boumba lacks [red] for Abjure
        assertThat(CardRequirements.imbuedWith("red").test(t.game(), imbued)).isFalse();

        // Requires 1 other Gehenna event in play
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(edgeExp, t.alice())).isEmpty();
        t.spawnInPlayCard(t.carol(), "100215");
        t.chooseAction(t.alice(), "100612", t.alice(), edgeExp);
        t.passCancelWindow();

        // With Edge Explosion, Maman Boumba meets imbuedWith("red") for her 1 unmet Power card
        assertThat(CardRequirements.imbuedWith("red").test(t.game(), imbued)).isTrue();
        // Attaching 1 unmet Power card reaches the limit of 1
        CardView attachedPower = t.attachInPlayCard(t.alice(), imbued, CARD_ABJURE);
        assertThat(attachedPower.isInPlay()).isTrue();

        // After performing a successful action, Maman Boumba can gain 1 Conviction from ash heap once per turn
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), imbued);
        t.resolveCurrentActionUnblocked();

        assertThat(t.isProvidedUsable(edgeExp, "100612:gain_conviction", imbued)).isTrue();
        t.chooseAction(t.alice(), "100612:gain_conviction", imbued, edgeExp);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, convInAsh);

        assertThat(convInAsh.region()).isEqualTo(Region.IN_PLAY);
        assertThat(convInAsh.attachedToId()).contains(imbued.id());
        // Once per turn
        t.spawnAshHeapCard(t.alice(), CARD_REACT_CONV);
        assertThat(t.isProvidedUsable(edgeExp, "100612:gain_conviction", imbued)).isFalse();
    }

    @Test
    void restrictedVitaeBlocksVoluntaryHuntAllowsDirectedStealHuntAndReplacesOnSuccess() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView fullVamp = t.spawnVampire(t.alice(), VAMP_DOM_PRE, 5);
        CardView emptyVamp = t.spawnVampire(t.alice(), VAMP_OBT, 0);
        CardView youngTarget = t.spawnVampire(t.bob(), VAMP_CAP_2, 2);
        CardView restricted = t.spawnHandCard(t.alice(), "101614");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101614", t.alice(), restricted);
        t.passCancelWindow();
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Minion phase: vampire with blood CANNOT hunt; 0-blood vampire MUST hunt and can use directed steal hunt
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.HUNT)
                .isUsable(t.game(), fullVamp, fullVamp)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.HUNT)
                .isUsable(t.game(), emptyVamp, emptyVamp)).isTrue();
        assertThat(t.isProvidedUsable(restricted, "101614:steal_hunt", emptyVamp)).isTrue();

        // Directed steal hunt steals 1 blood from younger vampire and releases delayed replacement!
        t.chooseAction(t.alice(), "101614:steal_hunt", emptyVamp, restricted);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, youngTarget);
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();

        assertThat(emptyVamp.blood()).isEqualTo(1);
        assertThat(youngTarget.blood()).isEqualTo(1);
        assertThat(libCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void riseOfTheNephtaliGrantsFourVoteLiaisonYoungerYieldsAndReleasesReplacement() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView youngInd = t.spawnVampire(t.alice(), VAMP_CAP_2, 2);
        youngInd.set(Attributes.SECT, Sect.INDEPENDENT.name());
        CardView elderInd = t.spawnVampire(t.bob(), VAMP_IND_10, 6);
        CardView nephtali = t.spawnHandCard(t.alice(), "101639");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnInPlayCard(t.carol(), "100215");
        t.game().reconcile();

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101639", t.alice(), nephtali);
        t.passCancelWindow();
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Younger Independent vampire claims Liaison (worth 4 votes) -> releases delayed replacement
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101639:become_liaison", youngInd, nephtali);
        t.resolveCurrentActionUnblocked();

        assertThat(youngInd.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.LIAISON);
        assertThat(Title.LIAISON.votes()).isEqualTo(4);
        assertThat(libCard.region()).isEqualTo(Region.HAND);

        // Elder Independent vampire claims Liaison -> younger immediately yields instead of contesting
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101639:become_liaison", elderInd, nephtali);
        t.resolveCurrentActionUnblocked();

        assertThat(elderInd.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.LIAISON);
        assertThat(elderInd.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        assertThat(youngInd.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(youngInd.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
    }

    @Test
    void theRisingBlocksOwnTurnPoolGainWithoutEdgeOrVpAndReplacesOnPreyOust() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView rising = t.spawnHandCard(t.alice(), "101640");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnInPlayCard(t.carol(), "100215");
        t.spawnInPlayCard(t.carol(), "100248");
        t.game().reconcile();

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101640", t.alice(), rising);
        t.passCancelWindow();
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // On Alice's own turn with 0 VP and no Edge: cannot gain pool
        t.enterMinionPhase(t.alice());
        int alicePool = t.alice().pool();
        t.alice().set(Attributes.POOL, alicePool + 3);
        assertThat(t.alice().pool()).isEqualTo(alicePool);

        // On Bob's turn, Alice CAN gain pool
        t.enterMinionPhase(t.bob());
        t.alice().set(Attributes.POOL, alicePool + 3);
        assertThat(t.alice().pool()).isEqualTo(alicePool + 3);

        // On Alice's own turn WITH the Edge, Alice CAN gain pool
        t.enterMinionPhase(t.alice());
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.alice().set(Attributes.POOL, alicePool + 5);
        assertThat(t.alice().pool()).isEqualTo(alicePool + 5);

        // Clear Edge -> ousting prey (Bob) awards VP first then +6 pool [LSJ 20100208] and releases replacement!
        t.game().view().clearEdge();
        int poolBeforeOust = t.alice().pool();
        t.game().view().oustPlayer(t.bob());
        t.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(t.alice().victoryPoints()).isEqualTo(1);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeOust + 6);
        assertThat(libCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void veilOfDarknessRevealsTopCardFizzlesOnMasterBurnsObtBloodAndIgnoresSecondCard() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_OBT, 6);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAP_2, 2);
        t.spawnInPlayCard(t.carol(), "102095");

        CardView shadowPlay = t.spawnHandCard(t.alice(), CARD_SHADOW_PLAY); // requires [obt], costs 1 blood
        CardView govern = t.spawnHandCard(t.alice(), CARD_GOVERN);          // second discipline card same turn
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);                    // fill hand to 7 so library stays intact
        }
        CardView topMaster = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // First discipline card played by vamp: top of library is a Master -> fizzles with no cost paid,
        // no cancel window opens, and because Shadow Play requires [obt], vamp burns 2 blood!
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), vamp);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        String shadowPlayActionId = shadowPlay.card().gameActionIds().getFirst();
        t.chooseAction(t.alice(), shadowPlayActionId, vamp, shadowPlay);

        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(shadowPlay.region()).isEqualTo(Region.ASH_HEAP);
        // 6 blood - 2 blood ([obt] penalty), NOT -3 (original 1 blood cost was NOT paid!)
        assertThat(vamp.blood()).isEqualTo(4);
        // Top master card was drawn to replace Shadow Play and Shadow Play granted no stealth
        assertThat(topMaster.region()).isEqualTo(Region.HAND);
        assertThat(t.currentAction().stealth()).isZero();
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();
        t.passAllActionImpulse();

        // Second discipline card played by same vampire same turn: Veil of Darkness does NOT trigger again
        vamp.set(Attributes.LOCKED, false);
        CardView master2 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();
        String governActionId = govern.card().gameActionIds().getFirst();
        t.playAction(t.alice(), governActionId, vamp, govern);
        // Action started cleanly (did not fizzle even though top of library is a Master)
        assertThat(t.game().view().currentAction()).isPresent();
        assertThat(master2.region()).isEqualTo(Region.HAND);
    }
}
