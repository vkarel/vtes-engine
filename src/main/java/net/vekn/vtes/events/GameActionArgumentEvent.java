package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event fired when an argument value is provided for a pending game action.
 *
 * @param gameActionId the UUID of the game action, must not be null
 * @param argumentName the name of the argument, must not be null
 * @param value the serialized string value of the argument, must not be null
 */
public record GameActionArgumentEvent(UUID gameActionId, String argumentName, String value) implements GameEvent {

    /**
     * Constructs a new game action argument event, validating parameters.
     */
    public GameActionArgumentEvent {
        Objects.requireNonNull(gameActionId, "GameActionId is null");
        Objects.requireNonNull(argumentName, "ArgumentName is null");
        Objects.requireNonNull(value, "Value is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameActionArgument(game, this);
    }
}
