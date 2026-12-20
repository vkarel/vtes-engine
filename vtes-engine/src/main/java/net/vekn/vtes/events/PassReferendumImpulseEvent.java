package net.vekn.vtes.events;

import net.vekn.vtes.Game;

import java.util.Objects;
import java.util.UUID;

/**
 * Event emitted when the Methuselah currently holding referendum impulse passes impulse
 * during pre-polling, polling, or post-referendum.
 *
 * @param playerId the Methuselah passing referendum impulse, must not be null
 */
public record PassReferendumImpulseEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating non-null player identifier.
     */
    public PassReferendumImpulseEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handlePassReferendumImpulse(Game, PassReferendumImpulseEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePassReferendumImpulse(game, this);
    }
}
