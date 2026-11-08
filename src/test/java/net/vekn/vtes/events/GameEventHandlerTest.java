package net.vekn.vtes.events;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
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
}
