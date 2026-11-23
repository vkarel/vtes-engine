package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when the acting player declares the active action blocked by the
 * currently declared blocking minion when intercept meets or exceeds stealth.
 *
 * @param playerId the acting Methuselah player UUID, must not be null
 */
public record DeclareBlockedEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating non-null player identifier.
     */
    public DeclareBlockedEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleDeclareBlocked(Game, DeclareBlockedEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDeclareBlocked(game, this);
    }
}
