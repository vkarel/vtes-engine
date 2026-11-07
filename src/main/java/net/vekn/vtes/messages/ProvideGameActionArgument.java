package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

public class ProvideGameActionArgument implements GameMessage {
    private final UUID gameActionId;
    private final String argumentName;
    private final Object value;

    public ProvideGameActionArgument(String argumentName, Object value) {
        this(null, argumentName, value);
    }

    public ProvideGameActionArgument(UUID gameActionId, String argumentName, Object value) {
        this.gameActionId = gameActionId;
        this.argumentName = Objects.requireNonNull(argumentName, "ArgumentName is null");
        this.value = value;
    }

    public UUID gameActionId() {
        return gameActionId;
    }

    public String argumentName() {
        return argumentName;
    }

    public Object value() {
        return value;
    }
}
