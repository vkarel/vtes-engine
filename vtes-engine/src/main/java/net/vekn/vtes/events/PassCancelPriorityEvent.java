package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event representing a player passing priority in a cancel window.
 *
 * @param playerId the UUID of the player passing cancel priority, must not be null
 */
public record PassCancelPriorityEvent(UUID playerId) implements GameEvent {

    /**
     * Constructs a new pass cancel priority event, validating parameters.
     */
    public PassCancelPriorityEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePassCancelPriority(game, this);
    }
}
