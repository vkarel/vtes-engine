package net.vekn.vtes.events;

import net.vekn.vtes.Game;

import java.util.Objects;
import java.util.UUID;

/**
 * Event emitted when the Methuselah currently holding combat impulse passes impulse
 * during an interactive combat step.
 *
 * @param playerId the Methuselah passing combat impulse, must not be null
 */
public record PassCombatImpulseEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating non-null player identifier.
     */
    public PassCombatImpulseEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handlePassCombatImpulse(Game, PassCombatImpulseEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePassCombatImpulse(game, this);
    }
}
