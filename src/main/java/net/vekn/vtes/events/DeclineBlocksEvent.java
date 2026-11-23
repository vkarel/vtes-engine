package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when the current blocking player declines to block the active action,
 * advancing blocker priority to the next eligible Methuselah or resolving as successful.
 *
 * @param playerId the defending Methuselah player UUID, must not be null
 */
public record DeclineBlocksEvent(UUID playerId) implements GameEvent {

    /**
     * Compact constructor validating non-null player identifier.
     */
    public DeclineBlocksEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleDeclineBlocks(Game, DeclineBlocksEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDeclineBlocks(game, this);
    }
}
