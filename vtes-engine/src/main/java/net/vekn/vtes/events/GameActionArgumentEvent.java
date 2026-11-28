package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.messages.ArgumentValue;

/**
 * Event fired when an argument value is provided for a pending game action.
 *
 * @param gameActionId  the UUID of the game action, must not be null
 * @param argumentName  the name of the argument, must not be null
 * @param value         the serialized canonical string value of the argument, must not be null
 * @param argumentValue optional structured {@link ArgumentValue} supplied by the client
 */
public record GameActionArgumentEvent(
        UUID gameActionId,
        String argumentName,
        String value,
        ArgumentValue argumentValue) implements GameEvent {

    /**
     * Backward-compatible constructor for string-only argument values.
     *
     * @param gameActionId the UUID of the game action, must not be null
     * @param argumentName the name of the argument, must not be null
     * @param value        the serialized string value of the argument, must not be null
     */
    public GameActionArgumentEvent(UUID gameActionId, String argumentName, String value) {
        this(gameActionId, argumentName, value, null);
    }

    /**
     * Constructs a new game action argument event, validating required parameters.
     */
    public GameActionArgumentEvent {
        Objects.requireNonNull(gameActionId, "GameActionId is null");
        Objects.requireNonNull(argumentName, "ArgumentName is null");
        if (value == null && argumentValue != null) {
            value = argumentValue.toCanonicalString();
        }
        Objects.requireNonNull(value, "Value is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameActionArgument(game, this);
    }
}
