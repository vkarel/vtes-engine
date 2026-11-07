package net.vekn.vtes.messages;

import java.util.Map;
import java.util.UUID;

public class ChooseGameAction implements GameMessage {
    private final String actionId;
    private final UUID actingEntityId;
    private final Map<String, Object> arguments;

    public ChooseGameAction(String actionId, UUID actingEntityId) {
        this(actionId, actingEntityId, Map.of());
    }

    public ChooseGameAction(String actionId, UUID actingEntityId, Map<String, Object> arguments) {
        this.actionId = actionId;
        this.actingEntityId = actingEntityId;
        this.arguments = arguments != null ? Map.copyOf(arguments) : Map.of();
    }

    public String actionId() {
        return actionId;
    }

    public UUID actingEntityId() {
        return actingEntityId;
    }

    public Map<String, Object> arguments() {
        return arguments;
    }
}
