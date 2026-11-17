package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.GameException;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;

/**
 * Message handler that authenticates, validates, and processes incoming {@link GameMessage}
 * instances against the target {@link Game}.
 */
public class GameMessageHandler implements GameInput {
    private final Game game;

    /**
     * Constructs a new message handler for the specified game.
     *
     * @param game the game instance, must not be null
     * @throws NullPointerException if {@code game} is null
     */
    public GameMessageHandler(Game game) {
        this.game = Objects.requireNonNull(game, "Game is null");
    }

    /**
     * Returns the game associated with this message handler.
     *
     * @return the game
     */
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
                .orElseThrow(
                        () -> new GameException(game.id(), "Player not found for external ID: " + playerExternalId));
        if (!player.id().equals(message.playerId())) {
            throw new GameException(game.id(), "Player ID mismatch for external ID: " + playerExternalId);
        }
        message.handle(this);
    }

    /**
     * Handles a {@link ChooseGameAction} message from a player.
     *
     * @param message the action selection message
     */
    public void handleChooseGameAction(ChooseGameAction message) {
    }

    /**
     * Handles a {@link ProvideGameActionArgument} message, resolving the target action
     * and queueing a corresponding argument event.
     *
     * @param message the argument message, must not be null
     * @throws NullPointerException if {@code message} is null
     * @throws GameException if no explicit or active game action can be resolved
     */
    public void handleGameActionArgument(ProvideGameActionArgument message) {
        Objects.requireNonNull(message, "Message is null");
        UUID actionId = message.gameActionId();
        if (actionId == null) {
            GameView gameView = game.getView(game.id(), GameView.class);
            actionId = gameView.currentGameAction()
                    .map(GameActionView::id)
                    .orElseThrow(() -> new GameException(game.id(), "No active game action found"));
        }
        game.queue().push(Events.gameActionArgument(actionId, message.argumentName(), message.value()));
    }
}
