package net.vekn.vtes.events;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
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
        assertThat(player1.crypt()).hasSize(12);
        assertThat(player1.library()).hasSize(7);

        assertThat(player2.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(player2.handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(player2.masterActions()).isEqualTo(1);
        assertThat(player2.victoryPoints()).isEqualTo(0);
        assertThat(player2.crypt()).hasSize(12);
        assertThat(player2.library()).hasSize(7);

        assertThat(game.queue().size()).isEqualTo(2);
        assertThat(List.of(game.queue().poll(), game.queue().poll()))
                .containsExactlyInAnyOrder(
                        Events.drawToHandsize(p1.id()),
                        Events.drawToHandsize(p2.id()));
    }
}
