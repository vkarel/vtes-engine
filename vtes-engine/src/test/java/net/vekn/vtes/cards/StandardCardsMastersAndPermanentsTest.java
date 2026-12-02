package net.vekn.vtes.cards;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientChooseAction;
import net.vekn.vtes.client.ClientPlayer;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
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
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
        game.handleAllEvents();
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

    private static void passImpulseForCurrentHolder(Game game, Table t) {
        UUID impulse = game.view().currentAction()
                .flatMap(ActionView::impulsePlayerId)
                .orElseThrow();
        UUID extId = impulse.equals(t.alice().id()) ? t.aliceExt()
                : impulse.equals(t.bob().id()) ? t.bobExt() : t.charlesExt();
        game.input().receive(extId, PassActionImpulse.builder()
                .gameId(game.id()).playerId(impulse).build());
        drainQueue(game);
    }

    private static void resolveUnblockedUndirected(Table t) {
        while (t.game().view().currentAction().isPresent()) {
            ActionView action = t.game().view().currentAction().orElseThrow();
            UUID impulse = action.impulsePlayerId().orElseThrow();
            if (action.state() == ActionState.SELECT_BLOCKERS
                    && Optional.of(impulse).equals(action.currentBlockingPlayerId())) {
                UUID extId = impulse.equals(t.alice().id()) ? t.aliceExt()
                        : impulse.equals(t.bob().id()) ? t.bobExt() : t.charlesExt();
                t.game().input().receive(extId, DeclineBlocks.builder()
                        .gameId(t.game().id()).playerId(impulse).build());
                drainQueue(t.game());
            } else {
                passImpulseForCurrentHolder(t.game(), t);
            }
        }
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
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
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
        drainQueue(t.game());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("0").build());
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("7").build());
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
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
        drainQueue(t.game());
        var zillahPrompt = (net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec) t.game().view()
                .currentGameAction().orElseThrow()
                .argumentPromptSpec().orElseThrow();
        assertThat(zillahPrompt.candidateIds())
                .containsExactly(cap8Unc.id())
                .doesNotContain(cap7Unc.id());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(cap7Unc.id().toString()).build());
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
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
        drainQueue(t.game());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(madison.id()).build());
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
        while (t.game().view().currentAction().isPresent()) {
            passImpulseForCurrentHolder(t.game(), t);
        }

        // Reset Bob & Madison for Legal Manipulations + Direct Intervention
        t.bob().set(Attributes.POOL, 20);
        madison.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101089_2").providerId(legalSup1.id()).subjectId(madison.id()).build());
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
        drainQueue(t.game());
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
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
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
        t.game().input().receive(t.charlesExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).build());
        drainQueue(t.game());
        finishCombatNoDamage(t.game());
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
        resolveUnblockedUndirected(t);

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
        drainQueue(t.game());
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
        resolveUnblockedUndirected(t);

        assertThat(t.game().getView(simmons.id()).isContested()).isTrue();
        assertThat(t.game().getView(simmonsBob.id()).isContested()).isTrue();
        // Accorri keeps Tasha Morgan (+1 bleed) only -> bleed reverts 3 -> 2
        assertThat(accorri.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(bobActor.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
    }

    private static void finishCombatNoDamage(Game game) {
        CombatView combat = game.view().currentCombat().orElseThrow();
        for (int s = 0; s < 3; s++) {
            for (int p = 0; p < 2; p++) {
                game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
                drainQueue(game);
            }
        }
        game.queue().push(Events.chooseStrike(
                combat.actingPlayerId(), StrikeKind.COMBAT_ENDS, null, null, null, false, false));
        game.queue().push(Events.chooseStrike(
                combat.defendingPlayerId(), StrikeKind.HAND_STRIKE, null, null, null, false, false));
        drainQueue(game);
        for (int p = 0; p < 2; p++) {
            game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
            drainQueue(game);
        }
    }

    @Test
    void shouldResolveAll27LocationHuntingGroundsWithClanChecksUniquenessUnlockFeedingAndCleanup() {
        Table t = createTable();
        List<String> standardClanHuntingGroundIds = List.of(
                "100015", "100049", "100108", "100136", "102287",
                "100288", "100426", "100724", "100996", "101102",
                "101243", "101354", "101415", "101421", "101753",
                "101808", "101821", "101953", "102066", "102075",
                "102084", "102150", "102212");
        List<String> allLocationHuntingGroundIds = new java.util.ArrayList<>(standardClanHuntingGroundIds);
        allLocationHuntingGroundIds.addAll(List.of("102311", "101344", "101030", "101404"));

        for (String id : allLocationHuntingGroundIds) {
            Card card = t.env().cards().byId(id);
            assertThat(card.isUnique()).as("unique for %s", id).isTrue();
            assertThat(card.isLocation()).as("location for %s", id).isTrue();
            assertThat(card.isHuntingGround()).as("huntingGround for %s", id).isTrue();
        }
        Card trophyHg = t.env().cards().byId("102032");
        assertThat(trophyHg.isLocation()).isFalse();

        // Alice controls a ready Tremere (cap 2, blood 1) and a ready Malkavian CardView (cap 4, blood 3)
        View tremere = addVampireInRegion(t.game(), t.alice(), "200058", Region.READY, 1); // Almiro Suarez, cap 2
        Entity malkCardEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "200012") // Adelaide Davis (Malkavian), cap 4
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.BLOOD, 3)
                .build();
        t.game().registerEntity(malkCardEntity);
        t.alice().reconcile();
        View malkavian = t.game().getView(malkCardEntity.id());

        View bobTremere = addVampireInRegion(t.game(), t.bob(), "200058", Region.READY, 1);

        Entity academicAlice = addCardToHand(t.game(), t.alice(), "100015", 0);
        Entity asylumAlice = addCardToHand(t.game(), t.alice(), "100108", 1);
        Entity universityAlice = addCardToHand(t.game(), t.alice(), "102075", 2); // Tremere antitribu (not present)
        Entity academicBob = addCardToHand(t.game(), t.bob(), "100015", 0);

        // Cannot play University Hunting Ground without a ready Tremere antitribu
        assertThat(t.defs().byId("102075").isUsable(t.game(), t.game().getView(universityAlice.id()), t.alice()))
                .isFalse();

        // Alice plays Academic Hunting Ground (100015) and Asylum Hunting Ground (100108)
        t.alice().set(Attributes.MASTER_ACTIONS, 2);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100015").providerId(academicAlice.id()).subjectId(academicAlice.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100108").providerId(asylumAlice.id()).subjectId(asylumAlice.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(t.alice().pool()).isEqualTo(16);
        assertThat(t.game().getView(academicAlice.id()).region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.game().getView(academicAlice.id()).attachedToId()).contains(t.alice().id());
        assertThat(t.game().getView(asylumAlice.id()).region()).isEqualTo(Region.IN_PLAY);

        // Not usable during MASTER phase
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100015_2", "100108_2");

        // Advance back to Alice's UNLOCK phase
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);

        // Opponent cannot use Alice's hunting grounds
        assertThat(t.bob().usableGameActions()).isEmpty();

        // Alice uses Academic Hunting Ground on Adelaide (Malkavian, any clan allowed; reaches capacity 4)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100015_2").providerId(academicAlice.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(malkavian.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(malkavian.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(malkavian.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0)).isEqualTo(1);
        assertThat(t.game().getView(academicAlice.id()).optionalInteger(Attributes.HUNTING_GROUND_USED, 0)).isEqualTo(1);

        // Same hunting ground is no longer offered by serializer
        ClientStateSerializer serializer = ClientStateSerializer.create();
        List<ClientChooseAction> aliceChoices = serializer.project(t.game(), t.alice().id())
                .players().stream()
                .filter(p -> p.id().equals(t.alice().id()))
                .findFirst().orElseThrow()
                .possibleGameActions();
        assertThat(aliceChoices).noneMatch(c -> "100015_2".equals(c.actionId()));
        assertThat(aliceChoices).anyMatch(c -> "100108_2".equals(c.actionId()));

        // Using Asylum Hunting Ground rejects Adelaide (already marked) and succeeds on Almiro Suarez (capped gain)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100108_2").providerId(asylumAlice.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(malkavian.id().toString()).build());
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(tremere.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(tremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // capped at cap 2
        assertThat(tremere.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0)).isEqualTo(1);

        // Leaving UNLOCK phase automatically clears temporary HG counters on both vampires and HGs
        t.game().view().setPhase(Phase.MASTER);
        t.game().handleAllEvents();
        assertThat(malkavian.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED)).isEmpty();
        assertThat(tremere.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED)).isEmpty();
        assertThat(t.game().getView(academicAlice.id()).optionalInteger(Attributes.HUNTING_GROUND_USED)).isEmpty();
        assertThat(t.game().getView(asylumAlice.id()).optionalInteger(Attributes.HUNTING_GROUND_USED)).isEmpty();

        // Bob plays duplicate Academic Hunting Ground -> both copies are contested and revoked
        t.game().view().setActivePlayer(t.bob().id());
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        assertThat(bobTremere.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("100015").providerId(academicBob.id()).subjectId(academicBob.id()).build());
        passAllCancelPriority(t.game());
        drainQueue(t.game());

        assertThat(t.game().getView(academicAlice.id()).isContested()).isTrue();
        assertThat(t.game().getView(academicBob.id()).isContested()).isTrue();

        t.game().view().setActivePlayer(t.alice().id());
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        // Contested Academic Hunting Ground is unusable; uncontested Asylum Hunting Ground IS usable again
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100015_2")
                .contains("100108_2");
    }

    @Test
    void shouldResolveSpecialLocationHuntingGroundsBurialSitePalaceJungleAndPoachers() {
        Table t = createTable();
        View guruhiEmpty = addVampireInRegion(t.game(), t.alice(), "200130", Region.READY, 0); // Aren, Guruhi cap 7, 0 blood
        View guruhiBlooded = addVampireInRegion(t.game(), t.alice(), "201053", Region.READY, 2); // Ngozi, Guruhi cap 9
        View akunanse = addVampireInRegion(t.game(), t.alice(), "200028", Region.READY, 6); // Aisata Swanou, Akunanse & Laibon cap 7
        View anarch1 = addVampireInRegion(t.game(), t.alice(), "200030", Region.READY, 2); // Aisha az-Zahra, Anarch cap 9
        View anarch2 = addVampireInRegion(t.game(), t.alice(), "201664", Region.READY, 3); // Adrino Manauara, Anarch cap 8
        View pathVamp = addVampireInRegion(t.game(), t.alice(), "201734", Region.READY, 1); // Abderrahim, Death and the Soul cap 9

        // Bob controls 2 non-derivative HGs (Alice's own 3 HGs must not count toward Poacher's X = 2)
        Entity bobHg1 = addCardToRegion(t.game(), t.bob(), "101808", Region.IN_PLAY, 0);
        Entity bobHg2 = addCardToRegion(t.game(), t.bob(), "102150", Region.IN_PLAY, 1);
        t.bob().attachView(t.game().getView(bobHg1.id()));
        t.bob().attachView(t.game().getView(bobHg2.id()));

        Entity burial = addCardToHand(t.game(), t.alice(), "102311", 0);
        Entity palace = addCardToHand(t.game(), t.alice(), "101344", 1);
        Entity jungle = addCardToHand(t.game(), t.alice(), "101030", 2);
        Entity poachers = addCardToHand(t.game(), t.alice(), "101404", 3);

        t.alice().set(Attributes.MASTER_ACTIONS, 4);
        for (var play : List.of(
                new String[] { "102311", burial.id().toString() },
                new String[] { "101344", palace.id().toString() },
                new String[] { "101030", jungle.id().toString() },
                new String[] { "101404", poachers.id().toString() })) {
            UUID cid = UUID.fromString(play[1]);
            t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                    .gameId(t.game().id()).playerId(t.alice().id())
                    .actionId(play[0]).providerId(cid).subjectId(cid).build());
            passAllCancelPriority(t.game());
            drainQueue(t.game());
        }
        // 2 (Burial Site) + 1 (Palace) + 1 (Jungle) + 0 (Poacher's) = 4 pool paid
        assertThat(t.alice().pool()).isEqualTo(16);

        // Unlock phase 1: Jungle stores 1 blood & locks; Palace only feeds Guruhi with >=1 blood (not guruhiEmpty);
        // Poacher's feeds 2 distinct Anarchs (X = 2 from Bob's 2 non-derivative HGs, ignoring Charles's Poacher's)
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();

        // Jungle add blood (101030_2)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101030_2").providerId(jungle.id()).build());
        t.game().handleAllEvents();
        assertThat(t.game().getView(jungle.id()).optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().getView(jungle.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("101030_2", "101030_3");

        // Palace (101344_2): rejects guruhiEmpty (0 blood), accepts guruhiBlooded
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101344_2").providerId(palace.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(guruhiEmpty.id().toString()).build());
        assertThatThrownBy(() -> drainQueue(t.game()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(guruhiBlooded.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(guruhiBlooded.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Burial Site (102311_2): feeds pathVamp
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102311_2").providerId(burial.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(pathVamp.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(pathVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Poacher's (101404_2): feeds anarch1 then anarch2 (X=2), then becomes unusable for a 3rd activation
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101404_2").providerId(poachers.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(anarch1.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(anarch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101404_2").providerId(poachers.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(anarch2.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(anarch2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("101404_2");

        // Next turn -> Alice's next UNLOCK phase unlocks Jungle and resets HG counters; move stored blood to Laibon (capped)
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();

        assertThat(t.game().view().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(t.game().getView(jungle.id()).optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Top up Jungle to 2 stored blood, then move all stored blood (capped at akunanse's cap 7: 6 -> 7)
        t.game().getView(jungle.id()).set(Attributes.BLOOD, "2");
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101030_3").providerId(jungle.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(akunanse.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(jungle.id()).optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().getView(jungle.id()).optionalInteger(Attributes.BLOOD, 0)).isZero();
        assertThat(akunanse.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(akunanse.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0)).isEqualTo(1);
    }

    @Test
    void shouldRestrictHuntingGroundsStrictlyToTheirControllerDuringOpponentUnlockPhase() {
        Table t = createTable();
        addVampireInRegion(t.game(), t.alice(), "200028", Region.READY, 3);
        addVampireInRegion(t.game(), t.alice(), "200030", Region.READY, 2);
        addVampireInRegion(t.game(), t.bob(), "200028", Region.READY, 3); // Laibon
        addVampireInRegion(t.game(), t.bob(), "200030", Region.READY, 2); // Anarch

        Entity aliceAcademic = addCardToRegion(t.game(), t.alice(), "100015", Region.IN_PLAY, 0);
        Entity aliceJungle = addCardToRegion(t.game(), t.alice(), "101030", Region.IN_PLAY, 1);
        Entity alicePoachers = addCardToRegion(t.game(), t.alice(), "101404", Region.IN_PLAY, 2);
        t.game().getView(aliceJungle.id()).set(Attributes.BLOOD, "1");
        t.alice().attachView(t.game().getView(aliceAcademic.id()));
        t.alice().attachView(t.game().getView(aliceJungle.id()));
        t.alice().attachView(t.game().getView(alicePoachers.id()));
        t.game().reconcile();

        // Advance to Bob's UNLOCK phase; Bob has ready vampires, but Alice controls the HGs
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.bob().id());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);

        assertThat(t.bob().usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100015_2", "101030_2", "101030_3", "101404_2");

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientPlayer bobProjected = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.ALL)
                .players().stream()
                .filter(p -> p.id().equals(t.bob().id()))
                .findFirst()
                .orElseThrow();
        assertThat(bobProjected.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain("100015_2", "101030_2", "101030_3", "101404_2");

        // Advance back to Alice's UNLOCK phase (3-player table: bob -> charlie -> alice)
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(t.alice().usableGameActions().stream().map(def -> def.id()))
                .contains("100015_2", "101030_2", "101030_3");
    }
}
