package net.vekn.vtes.cards;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsMastersAndPermanentsTest {

    private record Table(
            Environment env,
            Game game,
            GameActionDefinitions defs,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable() {
        Cards cards = StandardCards.create();
        GameActionDefinitions defs = StandardGameActions.create(cards);
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(defs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        charlesE.set(Attributes.MASTER_ACTIONS, "1");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        charlesE.set(Attributes.HAND_SIZE, "7");

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MASTER);
        game.view().setWindow(GameWindow.MASTER_PHASE);

        return new Table(
                env,
                game,
                defs,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt);
    }

    private static View addVampireInRegion(Game game, PlayerView owner, String cardId, Region region, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private static View addUncontrolledVampire(Game game, PlayerView owner, String cardId, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.UNCONTROLLED)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private static Entity addCardToRegion(Game game, PlayerView owner, String cardId, Region region, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
        owner.reconcile();
        return card;
    }

    private static Entity addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        return addCardToRegion(game, owner, cardId, Region.HAND, index);
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayerId));
            game.handleEvent();
        }
    }

    private static void drainQueue(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void drainUntilCancelWindow(Game game) {
        while (game.handleEvent() && game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            // advance until cancel window opens
        }
    }

    private static void resolveUnblockedUndirected(Table t) {
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
    }

    private static void resolveMinionAction(Table t, View actor, String actionId, Entity cardEntity) {
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(actionId).providerId(cardEntity.id()).subjectId(actor.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        resolveUnblockedUndirected(t);
    }

    @Test
    void shouldResolveOneShotMasterCardsIncludingCryptAndBloodTransfers() {
        Table t = createTable();
        // 1. Ascendance (100104): +1 pool
        Entity ascendance = addCardToHand(t.game(), t.alice(), "100104", 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100104").subjectId(ascendance.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(21);
        assertThat(t.game().getView(ascendance.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().masterActions()).isZero();

        // 2. Tribute to the Master (102023): playable with 0 ready vampires
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        Entity tribute0 = addCardToHand(t.game(), t.alice(), "102023", 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102023").subjectId(tribute0.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(21);
        assertThat(t.game().getView(tribute0.id()).region()).isEqualTo(Region.ASH_HEAP);

        // 3. Effective Management (100616): unusable when crypt is empty; moves top crypt card to uncontrolled when non-empty
        assertThat(t.defs().byId("100616").isUsable(t.game(), t.alice())).isFalse();
        Entity crypt1 = addCardToRegion(t.game(), t.alice(), "200012", Region.CRYPT, 0);
        Entity crypt2 = addCardToRegion(t.game(), t.alice(), "200077", Region.CRYPT, 1);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.defs().byId("100616").isUsable(t.game(), t.alice())).isTrue();
        Entity effMgmt = addCardToHand(t.game(), t.alice(), "100616", 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100616").subjectId(effMgmt.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().getView(crypt1.id()).region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(t.game().getView(crypt2.id()).region()).isEqualTo(Region.CRYPT);
        assertThat(t.game().getView(effMgmt.id()).region()).isEqualTo(Region.ASH_HEAP);

        // 4. Misdirection (101225): unusable when no unlocked ready minion; locks Bob's ready minion for 1 pool
        assertThat(t.defs().byId("101225").isUsable(t.game(), t.alice())).isFalse();
        View bobReady = addVampireInRegion(t.game(), t.bob(), "201663", Region.READY, 4);
        View aliceTorpor = addVampireInRegion(t.game(), t.alice(), "200012", Region.TORPOR, 2);
        aliceTorpor.set(Attributes.LOCKED, false);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.defs().byId("101225").isUsable(t.game(), t.alice())).isTrue();
        Entity misdirection = addCardToHand(t.game(), t.alice(), "101225", 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101225").subjectId(misdirection.id()).build());
        // Reject torpor target, accept unlocked ready Bob minion
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(aliceTorpor.id().toString()).build());
        drainQueue(t.game());
        assertThat(aliceTorpor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobReady.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(20);
        assertThat(bobReady.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Second Misdirection cannot target already-locked bobReady
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.defs().byId("101225").isUsable(t.game(), t.alice())).isFalse();

        // 5. Tribute to the Master (102023) with multiple vampires: moves 1 from each ready controlled vampire with >= 1 blood only
        View aliceR1 = addVampireInRegion(t.game(), t.alice(), "200077", Region.READY, 3);
        View aliceR2 = addVampireInRegion(t.game(), t.alice(), "200136", Region.READY, 1);
        View aliceR0 = addVampireInRegion(t.game(), t.alice(), "200197", Region.READY, 0);
        Entity tribute1 = addCardToHand(t.game(), t.alice(), "102023", 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102023").subjectId(tribute1.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(22);
        assertThat(aliceR1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(aliceR2.optionalInteger(Attributes.BLOOD, 0)).isZero();
        assertThat(aliceR0.optionalInteger(Attributes.BLOOD, 0)).isZero();
        assertThat(aliceTorpor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(bobReady.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 6. Minion Tap (101217): rejects 0 and > blood amount; moves requested amount & clamps if blood drops mid-cancel
        View aliceRich = addVampireInRegion(t.game(), t.alice(), "201664", Region.READY, 6);
        Entity tapCard = addCardToHand(t.game(), t.alice(), "101217", 0);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101217").subjectId(tapCard.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(aliceRich.id().toString()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("0").build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("7").build());
        drainQueue(t.game());
        assertThat(aliceRich.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("4").build());
        drainUntilCancelWindow(t.game());
        // Simulate blood loss before resolution -> clamps from 4 to 2 per LSJ ruling
        aliceRich.set(Attributes.BLOOD, 2);
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(aliceRich.optionalInteger(Attributes.BLOOD, 0)).isZero();
        assertThat(t.alice().pool()).isEqualTo(24);
        assertThat(t.game().getView(tapCard.id()).region()).isEqualTo(Region.ASH_HEAP);

        // 7. Zillah's Valley (102207): unusable without cap >= 8 uncontrolled vampire; rejects cap < 8; adds 4 blood for 5 pool
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.defs().byId("102207").isUsable(t.game(), t.alice())).isFalse();
        View cap7Unc = addUncontrolledVampire(t.game(), t.alice(), "200042", 0);
        assertThat(t.defs().byId("102207").isUsable(t.game(), t.alice())).isFalse();
        View cap8Unc = addUncontrolledVampire(t.game(), t.alice(), "201663", 0);
        assertThat(t.defs().byId("102207").isUsable(t.game(), t.alice())).isTrue();

        Entity zillah = addCardToHand(t.game(), t.alice(), "102207", 0);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102207").subjectId(zillah.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(cap7Unc.id().toString()).build());
        drainQueue(t.game());
        assertThat(cap7Unc.optionalInteger(Attributes.BLOOD, 0)).isZero();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(cap8Unc.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(cap8Unc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.game().getView(zillah.id()).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldHandleDirectInterventionCancellationAndSuddenReversalInteraction() {
        Table t = createTable();
        View madison = addVampireInRegion(t.game(), t.alice(), "201557", Region.READY, 6);
        Entity ascendance = addCardToHand(t.game(), t.alice(), "100104", 0);
        Entity legalSup1 = addCardToHand(t.game(), t.alice(), "101089", 1);
        Entity legalSup2 = addCardToHand(t.game(), t.alice(), "101089", 2);
        Entity di1 = addCardToHand(t.game(), t.bob(), "100545", 0);
        Entity di2 = addCardToHand(t.game(), t.bob(), "100545", 1);
        Entity srCharles = addCardToHand(t.game(), t.charles(), "101896", 0);

        // 1. Direct Intervention CANNOT cancel Master card (Ascendance)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100104").subjectId(ascendance.id()).build());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());
        assertThat(t.defs().byId("100545").isUsable(t.game(), t.bob())).isFalse();
        assertThat(t.defs().byId("101896").isUsable(t.game(), t.bob())).isTrue();
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        // 2. Direct Intervention CANNOT cancel built-in standard_bleed
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(madison.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.bob().id().toString()).build());
        drainUntilCancelWindow(t.game());
        assertThat(t.defs().byId("100545").isUsable(t.game(), t.bob())).isFalse();
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());

        // Reset Bob & Madison for Legal Manipulations + Direct Intervention
        t.bob().set(Attributes.POOL, 20);
        madison.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101089_2").providerId(legalSup1.id()).subjectId(madison.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.bob().id().toString()).build());
        drainUntilCancelWindow(t.game());
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());
        assertThat(t.defs().byId("100545").isUsable(t.game(), t.bob())).isTrue();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100545").subjectId(di1.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        // Action cancelled as played: no ongoing ActionView, Madison unlocked & 6 blood, both cards in ASH_HEAP, Bob paid 1 pool
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(madison.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(t.game().getView(legalSup1.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().getView(di1.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(t.bob().masterActions()).isZero();

        // 3. Sudden Reversal (Charles) cancels Direct Intervention (Bob): Bob pays 0 pool, Legal Manipulations resolves
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101089_2").providerId(legalSup2.id()).subjectId(madison.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.bob().id().toString()).build());
        drainUntilCancelWindow(t.game());

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100545").subjectId(di2.id()).build());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.charles().id());
        t.game().input().receive(t.charlesExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("101896").subjectId(srCharles.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(t.bob().pool()).isEqualTo(19); // Cancelled Direct Intervention paid 0 pool
        assertThat(t.game().getView(di2.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().getView(srCharles.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.bob().id());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().view().currentAction()).isPresent();
    }

    @Test
    void shouldAttachInPlayMastersAndElderLibraryAcrossContestsAndSerialization() {
        Table t = createTable();
        View bobGangrelAnti = addVampireInRegion(t.game(), t.bob(), "200197", Region.READY, 3);
        View bobGangrel = addVampireInRegion(t.game(), t.bob(), "200077", Region.READY, 3);
        View aliceSalubri = addVampireInRegion(t.game(), t.alice(), "201663", Region.READY, 8);
        t.alice().set(Attributes.MASTER_ACTIONS, 10);

        Entity bestial = addCardToHand(t.game(), t.alice(), "100154", 0);
        Entity atavism = addCardToHand(t.game(), t.alice(), "100804", 1);
        Entity sight1 = addCardToHand(t.game(), t.alice(), "101780", 2);
        Entity elder1 = addCardToHand(t.game(), t.alice(), "100620", 3);

        // Bestial Visage (100154) on opponent's Gangrel antitribu -> -1 stealth
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100154").subjectId(bestial.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobGangrelAnti.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().getView(bestial.id()).region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobGangrelAnti.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        // Gangrel Atavism (100804) on opponent's Gangrel -> -1 bleed
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100804").subjectId(atavism.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobGangrel.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().getView(atavism.id()).region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobGangrel.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();

        // Sight Beyond Sight (101780) on controlled Salubri -> +1 intercept, unique
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101780").subjectId(sight1.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(aliceSalubri.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().getView(sight1.id()).region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceSalubri.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // Second Sight Beyond Sight played by Bob contests both -> intercept reverts 1 -> 0
        View bobSalubri = addVampireInRegion(t.game(), t.bob(), "201781", Region.READY, 7);
        Entity sight2 = addCardToHand(t.game(), t.bob(), "101780", 0);
        t.game().view().setActivePlayer(t.bob().id());
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101780").subjectId(sight2.id()).build());
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(bobSalubri.id().toString()).build());
        drainUntilCancelWindow(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().getView(sight1.id()).isContested()).isTrue();
        assertThat(t.game().getView(sight2.id()).isContested()).isTrue();
        assertThat(aliceSalubri.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        assertThat(bobSalubri.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        t.game().view().setActivePlayer(t.alice().id());
        t.bob().set(Attributes.MASTER_ACTIONS, 1);

        // Elder Library (100620): pays 1 pool, attaches to PlayerView in IN_PLAY, +1 hand size (7 -> 8)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100620").subjectId(elder1.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(t.game().getView(elder1.id()).region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().handSize()).isEqualTo(8);

        // JSON serialization round-trip preserves Elder Library in-play attachment and +1 hand size
        Game restored = new Game.Builder().environment(t.env()).fromJson(t.game().toJson()).build();
        restored.reconcile();
        assertThat(restored.getView(t.alice().id(), PlayerView.class).handSize()).isEqualTo(8);

        // Second Elder Library played by Bob contests both -> neither gets +1 hand size
        Entity elder2 = addCardToHand(t.game(), t.bob(), "100620", 0);
        t.game().view().setActivePlayer(t.bob().id());
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100620").subjectId(elder2.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().getView(elder1.id()).isContested()).isTrue();
        assertThat(t.game().getView(elder2.id()).isContested()).isTrue();
        assertThat(t.alice().handSize()).isEqualTo(7);
        assertThat(t.bob().handSize()).isEqualTo(7);
    }

    @Test
    void shouldResolveEquipmentCardsWithCostsDuplicatesStealthAndContests() {
        Table t = createTable();
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        View alcoan = addVampireInRegion(t.game(), t.alice(), "200042", Region.READY, 7); // Harbinger
        View adelaide = addVampireInRegion(t.game(), t.alice(), "200012", Region.READY, 4); // Malkavian
        View aliceBlockerCheck = addVampireInRegion(t.game(), t.alice(), "201664", Region.READY, 8);
        View bobMinion = addVampireInRegion(t.game(), t.bob(), "201663", Region.READY, 8);
        View charlesInterceptor = addVampireInRegion(t.game(), t.charles(), "200040", Region.READY, 6);
        Entity enhanced = addCardToHand(t.game(), t.charles(), "100644", 0); // Charles AUS +1 intercept vs +1 stealth

        Entity razor1 = addCardToHand(t.game(), t.alice(), "100003", 0);
        Entity razorBlocked = addCardToHand(t.game(), t.alice(), "100003", 1);
        Entity laptop1 = addCardToHand(t.game(), t.alice(), "101073", 2);
        Entity laptop2 = addCardToHand(t.game(), t.alice(), "101073", 3);
        Entity bikeAlice = addCardToHand(t.game(), t.alice(), "101856", 4);
        Entity bikeAliceDup = addCardToHand(t.game(), t.alice(), "101856", 5);
        Entity bikeBob = addCardToHand(t.game(), t.bob(), "101856", 0);
        Entity mask1 = addCardToHand(t.game(), t.alice(), "100657", 6);

        // 1. Aaron's Feeding Razor (100003): undirected +1 stealth, pays 1 pool, +1 hunt (1 -> 2)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100003").providerId(razor1.id()).subjectId(adelaide.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        ActionView equipAct = t.game().view().currentAction().orElseThrow();
        assertThat(equipAct.isDirected()).isFalse();
        assertThat(equipAct.stealth()).isEqualTo(1);
        resolveUnblockedUndirected(t);
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(t.game().getView(razor1.id()).region()).isEqualTo(Region.IN_PLAY);
        assertThat(adelaide.attachedViews()).contains(t.game().getView(razor1.id()));

        adelaide.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(adelaide.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        assertThat(t.game().view().currentAction().orElseThrow().huntAmount()).isEqualTo(2);
        resolveUnblockedUndirected(t);
        assertThat(adelaide.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);

        // 2. Blocked equip pays 0 pool and goes to ASH_HEAP (Charles passes bob -> blocks with +1 intercept)
        adelaide.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100003").providerId(razorBlocked.id()).subjectId(adelaide.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).minionId(charlesInterceptor.id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.charles().id())
                .actionId("100644").providerId(enhanced.id()).subjectId(charlesInterceptor.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(t.game().getView(razorBlocked.id()).region()).isEqualTo(Region.ASH_HEAP);

        // 3. Laptop Computer (101073): +1 bleed, forbids second Laptop Computer on same minion
        resolveMinionAction(t, alcoan, "101073", laptop1);
        assertThat(t.alice().pool()).isEqualTo(18);
        assertThat(alcoan.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        alcoan.set(Attributes.LOCKED, false);
        assertThat(t.defs().byId("101073").isUsable(t.game(), alcoan)).isFalse();
        assertThat(t.defs().byId("101073").isUsable(t.game(), aliceBlockerCheck)).isTrue();
        resolveMinionAction(t, aliceBlockerCheck, "101073", laptop2);
        assertThat(aliceBlockerCheck.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // 4. Sport Bike (101856): +1 intercept, non-unique (Bob also equips without contesting), forbids duplicate on same minion
        resolveMinionAction(t, alcoan, "101856", bikeAlice);
        assertThat(alcoan.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        alcoan.set(Attributes.LOCKED, false);
        aliceBlockerCheck.set(Attributes.LOCKED, false);
        assertThat(t.defs().byId("101856").isUsable(t.game(), alcoan)).isFalse();
        assertThat(t.defs().byId("101856").isUsable(t.game(), aliceBlockerCheck)).isTrue();
        resolveMinionAction(t, aliceBlockerCheck, "101856", bikeAliceDup);
        assertThat(aliceBlockerCheck.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        t.game().view().setActivePlayer(t.bob().id());
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101856").providerId(bikeBob.id()).subjectId(bobMinion.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());

        assertThat(t.game().getView(bikeAlice.id()).isContested()).isFalse();
        assertThat(t.game().getView(bikeBob.id()).isContested()).isFalse();
        assertThat(bobMinion.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(alcoan.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 5. Erebus Mask (100657): Harbinger of Skulls only, unique, +1 stealth on Harbinger, 0 if attached to non-Harbinger
        t.game().view().setActivePlayer(t.alice().id());
        assertThat(t.defs().byId("100657").isAssignable(t.game(), adelaide)).isFalse();
        resolveMinionAction(t, alcoan, "100657", mask1);
        assertThat(alcoan.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        View maskView = t.game().getView(mask1.id());
        alcoan.detachView(maskView);
        adelaide.attachView(maskView);
        assertThat(adelaide.integerValue(Attributes.STEALTH, 0).value()).isZero();
    }

    @Test
    void shouldResolveAllSevenRetainersWithLifeCostEffectLevelClanAndContest() {
        Table t = createTable();
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        View adrino = addVampireInRegion(t.game(), t.alice(), "201664", Region.READY, 8); // Tzimisce ANI
        View accorri = addVampireInRegion(t.game(), t.alice(), "200010", Region.READY, 6); // Giovanni ani
        View adelaide = addVampireInRegion(t.game(), t.alice(), "200012", Region.READY, 4); // Malkavian
        View arishat = addVampireInRegion(t.game(), t.alice(), "200136", Region.READY, 6); // Baali
        View bobActor = addVampireInRegion(t.game(), t.bob(), "201663", Region.READY, 8);

        Entity simmons = addCardToHand(t.game(), t.alice(), "101015", 0);
        Entity tasha = addCardToHand(t.game(), t.alice(), "101943", 1);
        Entity winthrop = addCardToHand(t.game(), t.alice(), "101249", 2);
        Entity ravenInf = addCardToHand(t.game(), t.alice(), "101550", 3);
        Entity ravenSup = addCardToHand(t.game(), t.alice(), "101550", 4);
        Entity revenant = addCardToHand(t.game(), t.alice(), "101628", 5);
        Entity muse = addCardToHand(t.game(), t.alice(), "100338", 6);
        Entity dhabi = addCardToHand(t.game(), t.alice(), "100484", 7);
        Entity simmonsBob = addCardToHand(t.game(), t.bob(), "101015", 0);

        // 1. J. S. Simmons, Esq. (101015), Tasha Morgan (101943), Mr. Winthrop (101249)
        resolveMinionAction(t, accorri, "101015", simmons);
        assertThat(t.game().getView(simmons.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        accorri.set(Attributes.LOCKED, false);
        resolveMinionAction(t, accorri, "101943", tasha);
        assertThat(t.game().getView(tasha.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        accorri.set(Attributes.LOCKED, false);
        resolveMinionAction(t, accorri, "101249", winthrop);
        assertThat(t.game().getView(winthrop.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(accorri.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 2. Raven Spy (101550): [ani] = 1 life, 1 blood; [ANI] = 2 life, 1 blood, +1 intercept
        accorri.set(Attributes.LOCKED, false);
        resolveMinionAction(t, accorri, "101550", ravenInf);
        assertThat(accorri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(t.game().getView(ravenInf.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(t.game().getView(ravenInf.id()).effectLevel()).contains(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(accorri.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);

        resolveMinionAction(t, adrino, "101550_2", ravenSup);
        assertThat(adrino.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(t.game().getView(ravenSup.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(t.game().getView(ravenSup.id()).effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(adrino.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 3. Revenant (101628): Tzimisce only, 1 blood, 2 life, +1 intercept
        assertThat(t.defs().byId("101628").isAssignable(t.game(), adelaide)).isFalse();
        adrino.set(Attributes.LOCKED, false);
        resolveMinionAction(t, adrino, "101628", revenant);
        assertThat(adrino.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(t.game().getView(revenant.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(adrino.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);

        // 4. Childling Muse (100338): Malkavian only, 1 pool, 1 life, +1 bleed only on Malkavian
        assertThat(t.defs().byId("100338").isAssignable(t.game(), arishat)).isFalse();
        resolveMinionAction(t, adelaide, "100338", muse);
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(t.game().getView(muse.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(adelaide.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        adelaide.detachView(t.game().getView(muse.id()));
        arishat.attachView(t.game().getView(muse.id()));
        assertThat(arishat.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 5. D'habi Revenant (100484): Baali only, 2 life, +1 bleed only on Baali
        resolveMinionAction(t, arishat, "100484", dhabi);
        assertThat(t.game().getView(dhabi.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(arishat.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // 6. Unique Retainer Contest (Bob employs J. S. Simmons, Esq.): contests both copies and zeroes bonus
        t.game().view().setActivePlayer(t.bob().id());
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101015").providerId(simmonsBob.id()).subjectId(bobActor.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.charlesExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        drainQueue(t.game());

        assertThat(t.game().getView(simmons.id()).isContested()).isTrue();
        assertThat(t.game().getView(simmonsBob.id()).isContested()).isTrue();
        // Accorri keeps Tasha Morgan (+1 bleed) only -> bleed reverts 3 -> 2
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(bobActor.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
    }
}
