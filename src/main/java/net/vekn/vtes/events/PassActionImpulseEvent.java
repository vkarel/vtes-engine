package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when the player currently holding action impulse passes impulse
 * during blocker selection or block attempt resolution.
 *
 * @param playerId the Methuselah player UUID passing impulse, must not be null
 */
public record PassActionImpulseEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating non-null player identifier.
     */
    public PassActionImpulseEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handlePassActionImpulse(Game, PassActionImpulseEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePassActionImpulse(game, this);
    }
}
