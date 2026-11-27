package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when the current blocking player withdraws the active blocking minion
 * from blocking and returns to blocker selection.
 *
 * @param playerId the defending Methuselah player UUID, must not be null
 */
public record CeaseBlockEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating non-null player identifier.
     */
    public CeaseBlockEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleCeaseBlock(Game, CeaseBlockEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleCeaseBlock(game, this);
    }
}
