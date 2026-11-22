package net.vekn.vtes.messages;

import java.util.UUID;
import java.util.logging.Logger;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.LoggerProvider;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;

/**
 * Message handler that authenticates, validates, and processes incoming {@link GameMessage}
 * instances against the target {@link Game}.
 */
public final class GameMessageHandler implements GameInput, GameProvider, LoggerProvider {
    private static final Logger LOG = Logger.getLogger(GameMessageHandler.class.getName());

    private final Game game;

    /**
     * Constructs a new message handler for the specified game.
     *
     * @param game the game instance, must not be null
     * @throws EngineInvalidArgumentException if {@code game} is null
     */
    public GameMessageHandler(Game game) {
        this.game = game;
        TraceContext.of(this, "constructor")
                .argument("game", game)
                .requireNonNull(game, "Game is null");
    }

    /**
     * Returns the game associated with this message handler.
     *
     * @return the game
     */
    @Override
    public Game game() {
        return game;
    }

    /**
     * Returns the logger associated with this message handler.
     *
     * @return the logger
     */
    @Override
    public Logger logger() {
        return LOG;
    }

    @Override
    public void receive(UUID playerExternalId, GameMessage message) {
        TraceContext context = TraceContext.of(this, "receive")
                .argument("playerExternalId", playerExternalId)
                .argument("message", message)
                .requireNonNull(playerExternalId, "PlayerExternalId is null")
                .requireNonNull(message, "Message is null")
                .enter();

        if (!game.id().equals(message.gameId())) {
            context.argument("messageGameId", message.gameId());
            throw context.invalidArgument("Invalid game ID: ${messageGameId}").build();
        }

        PlayerView player = game.views()
                .filter(view -> view.type().equals(EntityType.PLAYER))
                .map(view -> view.as(PlayerView.class))
                .filter(p -> playerExternalId.equals(p.playerExternalId()))
                .findFirst()
                .orElseThrow(() -> context.noSuchElement("Player not found for external ID: ${playerExternalId}").build());

        if (!player.id().equals(message.playerId())) {
            context.argument("playerId", player.id());
            context.argument("messagePlayerId", message.playerId());
            throw context.invalidArgument("Player ID mismatch for external ID: ${playerExternalId}").build();
        }

        message.handle(this);
        context.leave();
    }

    /**
     * Handles a {@link ChooseGameAction} message from a player by creating and initializing
     * the corresponding {@link GameActionView} in the game.
     *
     * @param message the action selection message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, the action is not assignable/usable,
     *                                        or a hand-card subject is not controlled by {@code message.playerId()}
     * @throws EngineNoSuchElementException   if {@code actionId} is missing or unknown, or if the player or
     *                                        subject entity does not exist
     */
    public void handleChooseGameAction(ChooseGameAction message) {
        TraceContext context = TraceContext.of(this, "handleChooseGameAction")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        GameActionView actionView = game.view().newGameAction(message);
        context.fine("Created game action " + actionView.id());
        context.leave();
    }

    /**
     * Handles a {@link ProvideGameActionArgument} message, resolving the target action
     * and queueing a corresponding argument event.
     *
     * @param message the argument message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null
     * @throws EngineNoSuchElementException if no explicit or active game action can be resolved
     */
    public void handleGameActionArgument(ProvideGameActionArgument message) {
        TraceContext context = TraceContext.of(this, "handleGameActionArgument")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();

        UUID actionId = message.gameActionId();
        if (actionId == null) {
            GameView gameView = game.getView(game.id(), GameView.class);
            actionId = gameView.currentGameAction()
                    .map(GameActionView::id)
                    .orElseThrow(() -> context.noSuchElement("No active game action found").build());
        }

        game.queue().push(Events.gameActionArgument(actionId, message.argumentName(), message.value()));
        context.fine("Queued argument for action " + actionId);
        context.leave();
    }
}
