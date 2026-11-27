package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event requesting a player to draw cards from their library into hand up to their hand size.
 *
 * @param playerId the UUID of the player drawing cards, must not be null
 */
public record DrawToHandSizeEvent(UUID playerId) implements GameEvent {

    /**
     * Constructs a new draw to hand size event, validating parameters.
     */
    public DrawToHandSizeEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDrawToHandSize(game, this);
    }
}
