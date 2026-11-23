package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when a defending player declares one of their ready unlocked minions
 * as blocking the currently active minion action.
 *
 * @param playerId the defending Methuselah player UUID, must not be null
 * @param minionId the blocking minion UUID, must not be null
 */
public record DeclareBlockEvent(UUID playerId, UUID minionId) implements GameEvent {

    /**
     * Compact constructor validating non-null player and minion identifiers.
     */
    public DeclareBlockEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(minionId, "MinionId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleDeclareBlock(Game, DeclareBlockEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDeclareBlock(game, this);
    }
}
