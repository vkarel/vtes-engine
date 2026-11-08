package net.vekn.vtes.messages;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.events.GameActionArgumentEvent;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.exceptions.GameException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameMessageHandlerTest {

    @Test
    void shouldExposeGameAndRejectNullGame() {
        assertThatThrownBy(() -> new GameMessageHandler(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Game is null");

        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();
        GameMessageHandler handler = new GameMessageHandler(game);

        assertThat(handler.game()).isSameAs(game);
    }

    @Test
    void shouldTranslateProvideGameActionArgumentWithExplicitActionIdIntoEventViaInput() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        UUID actionId = UUID.randomUUID();
        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .gameActionId(actionId)
                .argumentName(Attributes.TARGET_PLAYER)
                .value("player-2")
                .build();

        game.input().receive(playerExternalId, message);

        assertThat(game.queue().size()).isEqualTo(1);
        GameEvent event = game.queue().poll();
        assertThat(event).isInstanceOf(GameActionArgumentEvent.class);
        GameActionArgumentEvent argEvent = (GameActionArgumentEvent) event;
        assertThat(argEvent.gameActionId()).isEqualTo(actionId);
        assertThat(argEvent.argumentName()).isEqualTo(Attributes.TARGET_PLAYER);
        assertThat(argEvent.value()).isEqualTo("player-2");
        assertThat(argEvent.isImplied()).isFalse();
    }

    @Test
    void shouldResolveCurrentGameActionWhenGameActionIdIsNull() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        GameView gameView = game.getView(game.id(), GameView.class);
        gameView.setActivePlayer(playerEntity.id());
        GameActionView currentAction = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .actionId("bleed")
                .build());

        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value("player-2")
                .build();

        game.input().receive(playerExternalId, message);

        assertThat(game.queue().size()).isEqualTo(1);
        GameActionArgumentEvent argEvent = (GameActionArgumentEvent) game.queue().poll();
        assertThat(argEvent.gameActionId()).isEqualTo(currentAction.id());
        assertThat(argEvent.argumentName()).isEqualTo(Attributes.TARGET_PLAYER);
        assertThat(argEvent.value()).isEqualTo("player-2");
        assertThat(argEvent.isImplied()).isFalse();
    }

    @Test
    void shouldThrowWhenGameActionIdIsNullAndNoCurrentActionExists() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value("player-2")
                .build();

        assertThatThrownBy(() -> game.input().receive(playerExternalId, message))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("No active game action found");
    }
}

