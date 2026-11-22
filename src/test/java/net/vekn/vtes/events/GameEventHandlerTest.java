package net.vekn.vtes.events;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameEventHandlerTest {

    @Test
    void shouldExposeGame() {
        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();
        GameEventHandler handler = new GameEventHandler(game);

        assertThat(handler.game()).isSameAs(game);
    }

    @Test
    void shouldThrowOnUnimplementedHandleDrawToHandSize() {
        GameEventHandler handler = new GameEventHandler(null);
        DrawToHandSizeEvent event = new DrawToHandSizeEvent(java.util.UUID.randomUUID());

        assertThatThrownBy(() -> handler.handleDrawToHandSize(null, event))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Unimplemented method 'handleDrawToHandSize'");
    }

    @Test
    void shouldAcceptGameInitEvent() {
        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();
        game.reconcile();
        GameEventHandler handler = new GameEventHandler(game);
        GameInitEvent event = new GameInitEvent();

        handler.handleGameInit(game, event);
    }

    @Test
    void shouldHandleGameActionArgumentEventDelegatingToActionView() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity playerEntity = EntityUtils.player("Alice", gameId);
        GameActionDefinition def = GameActionDefinitionBuilder.create("action")
                .use()
                .argument(Attributes.AMOUNT, a -> {})
                .build();

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(def)))
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        GameView gameView = game.view();
        GameActionView actionView = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(playerEntity.id())
                .actionId("action")
                .build());

        GameEventHandler handler = new GameEventHandler(game);
        GameActionArgumentEvent event = new GameActionArgumentEvent(actionView.id(), Attributes.AMOUNT, "3");
        handler.handleGameActionArgument(game, event);

        assertThat(actionView.get(Attributes.AMOUNT)).isEqualTo("3");
        assertThat(actionView.state()).isEqualTo(GameActionState.READY);
    }

    @Test
    void shouldInitializePlayersOnGameInit() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 3)
                .card("100002", 4)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .playerDeck(p1.id(), deck)
                .playerDeck(p2.id(), deck)
                .build();

        game.queue().push(Events.gameInit());
        game.handleEvent();

        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);

        assertThat(player1.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(player1.handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(player1.masterActions()).isEqualTo(1);
        assertThat(player1.victoryPoints()).isEqualTo(0);
        assertThat(player1.crypt()).hasSize(8);
        assertThat(player1.uncontrolled()).hasSize(4);
        assertThat(player1.library()).hasSize(7);

        assertThat(player2.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(player2.handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(player2.masterActions()).isEqualTo(1);
        assertThat(player2.victoryPoints()).isEqualTo(0);
        assertThat(player2.crypt()).hasSize(8);
        assertThat(player2.uncontrolled()).hasSize(4);
        assertThat(player2.library()).hasSize(7);

        assertThat(game.queue().size()).isEqualTo(2);
        assertThat(List.of(game.queue().poll(), game.queue().poll()))
                .containsExactlyInAnyOrder(
                        Events.drawToHandsize(p1.id()),
                        Events.drawToHandsize(p2.id()));
    }

    @Test
    void shouldHandlePassCancelPriorityAndAdvancePriority() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity p3 = EntityUtils.player("Charlie", gameId);

        Entity vampireEntity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(vampireEntity)
                .build();

        GameView gameView = game.view();
        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);
        PlayerView player3 = game.getView(p3.id(), PlayerView.class);

        player1.set(Attributes.PREY, player2.id());
        player1.set(Attributes.PREDATOR, player3.id());
        player2.set(Attributes.PREY, player3.id());
        player2.set(Attributes.PREDATOR, player1.id());
        player3.set(Attributes.PREY, player1.id());
        player3.set(Attributes.PREDATOR, player2.id());

        gameView.setActivePlayer(player1.id());
        gameView.setPhase(Phase.MINION);
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        GameEventHandler handler = new GameEventHandler(game);

        // Cannot pass cancel priority when not in CANCEL_WINDOW
        assertThatThrownBy(() -> handler.handlePassCancelPriority(game, Events.passCancelPriority(player2.id())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Game is not in CANCEL_WINDOW");

        // Start card action to open cancel window
        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player1.id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(vampireEntity.id())
                .build();
        GameActionView actionView = gameView.newGameAction(chooseMsg);

        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(gameView.priorityPlayerId()).contains(player2.id());

        // Player without priority cannot pass
        assertThatThrownBy(() -> handler.handlePassCancelPriority(game, Events.passCancelPriority(player3.id())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not have cancel priority");

        // Active priority player passes via event queue
        game.queue().push(Events.passCancelPriority(player2.id()));
        game.handleEvent();

        assertThat(gameView.priorityPlayerId()).contains(player3.id());

        // Next player passes via event queue
        game.queue().push(Events.passCancelPriority(player3.id()));
        game.handleEvent();

        // Cancel window closed, action is ready
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(gameView.priorityPlayerId()).isEmpty();
        assertThat(actionView.state()).isEqualTo(GameActionState.READY);
    }

    @Test
    void shouldSwitchToExplicitPhaseViaEvent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .build();

        GameView gameView = game.view();
        gameView.setActivePlayer(p1.id());
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);

        game.queue().push(Events.switchPhase(Phase.INFLUENCE));
        game.handleEvent();

        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        assertThat(player1.transfers()).isEqualTo(Constants.INFLUENCE_TRANSFERS);
    }

    @Test
    void shouldAdvanceToNextPhaseWhenPhaseIsNullViaEvent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .build();

        GameView gameView = game.view();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);

        game.queue().push(Events.switchPhase());
        game.handleEvent();

        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
    }

    @Test
    void shouldAdvanceTurnOnEndOfTurnEvent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .build();

        GameView gameView = game.view();
        gameView.reconcile();
        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);
        player1.set(Attributes.PREY, player2.id());
        player2.set(Attributes.PREY, player1.id());
        gameView.setActivePlayer(player1.id());
        gameView.setPhase(Phase.DISCARD);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);

        game.handleEvent();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayerId()).isEqualTo(player2.id());
    }
}
