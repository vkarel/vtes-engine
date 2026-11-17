package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event representing the end of a player's turn.
 * Dispatched when advancing past the discard phase, triggering turn advancement to the next player.
 *
 * @param playerId the UUID of the active player whose turn is ending, must not be null
 */
public record EndOfTurnEvent(UUID playerId) implements GameEvent {

    /**
     * Constructs a new end of turn event, validating parameters.
     */
    public EndOfTurnEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleEndOfTurn(game, this);
    }
}
