package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event representing the finalization and cleanup of a game action.
 *
 * @param gameActionId the UUID of the game action being finalized, must not be null
 */
public record GameActionFinalizeEvent(UUID gameActionId) implements GameEvent {

    /**
     * Constructs a new game action finalize event, validating parameters.
     */
    public GameActionFinalizeEvent {
        Objects.requireNonNull(gameActionId, "GameActionId is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameActionFinalize(game, this);
    }
}
