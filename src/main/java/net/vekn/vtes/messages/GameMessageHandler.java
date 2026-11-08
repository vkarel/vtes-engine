package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.events.GameActionArgumentEvent;
import net.vekn.vtes.exceptions.GameException;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;

public class GameMessageHandler implements GameInput {
    private final Game game;

    public GameMessageHandler(Game game) {
        this.game = Objects.requireNonNull(game, "Game is null");
    }

    public Game game() {
        return game;
    }

    @Override
    public void receive(UUID playerExternalId, GameMessage message) {
        Objects.requireNonNull(playerExternalId, "PlayerExternalId is null");
        Objects.requireNonNull(message, "Message is null");
        if (!game.id().equals(message.gameId())) {
            throw new GameException(game.id(), "Invalid game ID: " + message.gameId());
        }
        PlayerView player = game.views()
                .filter(view -> view.type().equals(EntityType.PLAYER))
                .map(view -> view.as(PlayerView.class))
                .filter(p -> playerExternalId.equals(p.playerExternalId()))
                .findFirst()
                .orElseThrow(() -> new GameException(game.id(), "Player not found for external ID: " + playerExternalId));
        if (!player.id().equals(message.playerId())) {
            throw new GameException(game.id(), "Player ID mismatch for external ID: " + playerExternalId);
        }
        message.handle(this);
    }

    public void handleChooseGameAction(ChooseGameAction message) {
    }

    public void handleGameActionArgument(ProvideGameActionArgument message) {
        Objects.requireNonNull(message, "Message is null");
        UUID actionId = message.gameActionId();
        if (actionId == null) {
            GameView gameView = game.getView(game.id(), GameView.class);
            actionId = gameView.currentGameAction()
                    .map(GameActionView::id)
                    .orElseThrow(() -> new GameException(game.id(), "No active game action found"));
        }
        game.queue().push(new GameActionArgumentEvent(actionId, message.argumentName(), message.value(), false));
    }
}

