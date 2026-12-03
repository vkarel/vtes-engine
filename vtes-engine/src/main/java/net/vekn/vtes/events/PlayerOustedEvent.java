package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when a Methuselah's pool reaches {@code 0} or less and they are ousted from
 * the game, triggering controlled-card removal, predator VP/pool awards, {@code PLAYER_OUSTED}
 * triggers, and last-player-standing game resolution.
 *
 * @param playerId UUID of the Methuselah being ousted, must not be null
 */
public record PlayerOustedEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating {@code playerId}.
     */
    public PlayerOustedEvent {
        Objects.requireNonNull(playerId, "playerId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handlePlayerOusted(Game, PlayerOustedEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePlayerOusted(game, this);
    }
}
