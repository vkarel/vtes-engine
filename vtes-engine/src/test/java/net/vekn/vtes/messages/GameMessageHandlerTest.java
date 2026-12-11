package net.vekn.vtes.messages;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameActionArgumentEvent;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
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
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Game is null");

        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();
        GameMessageHandler handler = new GameMessageHandler(game);

        assertThat(handler.game()).isSameAs(game);
        assertThat(handler.logger()).isNotNull();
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
    }

    @Test
    void shouldResolveCurrentGameActionWhenGameActionIdIsNull() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Entity cardEntity = EntityUtils.card("100001", Region.HAND, playerEntity.id());
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(cardEntity)
                .build();

        GameView gameView = game.getView(game.id(), GameView.class);
        gameView.setActivePlayer(playerEntity.id());
        gameView.setPhase(Phase.DISCARD);
        game.handleAllEvents();
        GameActionView currentAction = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .actionId(StandardGameActions.DISCARD_CARD)
                .build());

        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .argumentName(Attributes.TARGET_CARD)
                .value(cardEntity.id().toString())
                .build();

        game.input().receive(playerExternalId, message);

        assertThat(game.queue().size()).isEqualTo(1);
        GameActionArgumentEvent argEvent = (GameActionArgumentEvent) game.queue().poll();
        assertThat(argEvent.gameActionId()).isEqualTo(currentAction.id());
        assertThat(argEvent.argumentName()).isEqualTo(Attributes.TARGET_CARD);
        assertThat(argEvent.value()).isEqualTo(cardEntity.id().toString());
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
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active game action found");
    }

    @Test
    void shouldRejectNullArgumentsInReceive() {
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

        assertThatThrownBy(() -> game.input().receive(null, message))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("PlayerExternalId is null");

        assertThatThrownBy(() -> game.input().receive(playerExternalId, null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
    }

    @Test
    void shouldRejectInvalidGameId() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        UUID otherGameId = UUID.randomUUID();
        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(otherGameId)
                .playerId(playerEntity.id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value("player-2")
                .build();

        assertThatThrownBy(() -> game.input().receive(playerExternalId, message))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Invalid game ID: " + otherGameId);
    }

    @Test
    void shouldThrowWhenPlayerNotFoundForExternalId() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        UUID unknownExternalId = UUID.randomUUID();
        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value("player-2")
                .build();

        assertThatThrownBy(() -> game.input().receive(unknownExternalId, message))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("Player not found for external ID: " + unknownExternalId);
    }

    @Test
    void shouldThrowWhenPlayerIdMismatch() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        UUID differentPlayerId = UUID.randomUUID();
        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(differentPlayerId)
                .argumentName(Attributes.TARGET_PLAYER)
                .value("player-2")
                .build();

        assertThatThrownBy(() -> game.input().receive(playerExternalId, message))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Player ID mismatch for external ID: " + playerExternalId);
    }

    @Test
    void shouldRejectNullMessageInHandlerMethods() {
        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();

        GameMessageHandler handler = new GameMessageHandler(game);

        assertThatThrownBy(() -> handler.handleChooseGameAction(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        assertThatThrownBy(() -> handler.handleGameActionArgument(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
    }

    @Test
    void shouldHandleChooseGameActionSuccessfully() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Entity vampireEntity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 1)
                .build();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(vampireEntity)
                .build();

        GameView gameView = game.view();
        gameView.setActivePlayer(playerEntity.id());
        gameView.setPhase(Phase.MINION);

        ChooseGameAction message = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(vampireEntity.id())
                .build();

        game.input().receive(playerExternalId, message);

        GameActionView created = gameView.currentGameAction().orElseThrow();
        assertThat(created.definition().id()).isEqualTo(StandardGameActions.BLEED);
        assertThat(created.controllerId()).isEqualTo(playerEntity.id());
        assertThat(created.subjectId()).contains(vampireEntity.id());
    }

    @Test
    void shouldRejectUnknownOrUnusableChooseGameActionViaInput() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Entity vampireEntity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 1)
                .build();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(vampireEntity)
                .build();

        game.view().setActivePlayer(playerEntity.id());
        game.view().setPhase(Phase.MASTER);

        ChooseGameAction unknownAction = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .actionId("non_existent_action")
                .build();
        assertThatThrownBy(() -> game.input().receive(playerExternalId, unknownAction))
                .isInstanceOf(EngineNoSuchElementException.class);

        ChooseGameAction unusableBleed = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(vampireEntity.id())
                .build();
        assertThatThrownBy(() -> game.input().receive(playerExternalId, unusableBleed))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("is not usable");
        assertThat(game.view().currentGameAction()).isEmpty();
    }

    @Test
    void shouldRejectClientChosenDrawAction() {
        Entity gameEntity = EntityUtils.createTestGame();
        UUID playerExternalId = UUID.randomUUID();
        Entity playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
        Entity libraryCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerEntity.id())
                .attribute(Attributes.CONTROLLER, playerEntity.id())
                .attribute(Attributes.CARD_ID, "100845")
                .attribute(Attributes.REGION, Region.LIBRARY)
                .attribute(Attributes.INDEX, 0)
                .build();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(libraryCard)
                .build();
        game.view().setActivePlayer(playerEntity.id());
        game.view().setPhase(Phase.MINION);

        ChooseGameAction drawAction = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerEntity.id())
                .actionId(StandardGameActions.DRAW_CARD)
                .build();
        assertThatThrownBy(() -> game.input().receive(playerExternalId, drawAction))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cannot be chosen");
        assertThat(game.view().currentGameAction()).isEmpty();
        assertThat(game.getView(playerEntity.id(), net.vekn.vtes.views.PlayerView.class).hand()).isEmpty();
    }
}
