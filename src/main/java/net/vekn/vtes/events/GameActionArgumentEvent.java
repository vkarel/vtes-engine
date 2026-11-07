package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

public class GameActionArgumentEvent implements GameEvent {
    private final UUID gameActionId;
    private final String argumentName;
    private final Object value;
    private final boolean implied;

    public GameActionArgumentEvent(UUID gameActionId, String argumentName, Object value, boolean implied) {
        this.gameActionId = Objects.requireNonNull(gameActionId, "GameActionId is null");
        this.argumentName = Objects.requireNonNull(argumentName, "ArgumentName is null");
        this.value = Objects.requireNonNull(value, "Value is null");
        this.implied = implied;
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

    public boolean isImplied() {
        return implied;
    }

    @Override
    public void handle(GameEventHandler handler) {
        handler.handleGameActionArgument(this);
    }
}
