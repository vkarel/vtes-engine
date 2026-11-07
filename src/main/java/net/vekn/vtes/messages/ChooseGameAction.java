package net.vekn.vtes.messages;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ChooseGameAction implements GameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final String actionId;
    private final UUID actingEntityId;
    private final Map<String, Object> arguments;

    private ChooseGameAction(UUID gameId, UUID playerId, String actionId, UUID actingEntityId, Map<String, Object> arguments) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.actionId = Objects.requireNonNull(actionId, "ActionId is null");
        this.actingEntityId = actingEntityId;
        this.arguments = arguments != null ? Map.copyOf(arguments) : Map.of();
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public UUID gameId() {
        return gameId;
    }

    @Override
    public UUID playerId() {
        return playerId;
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

    public static final class Builder extends GameMessage.Builder<Builder> {
        private String actionId;
        private UUID actingEntityId;
        private final Map<String, Object> arguments = new HashMap<>();

        public Builder() {
        }

        public Builder actionId(String actionId) {
            this.actionId = Objects.requireNonNull(actionId, "ActionId is null");
            return this;
        }

        public Builder actingEntityId(UUID actingEntityId) {
            this.actingEntityId = actingEntityId;
            return this;
        }

        public Builder argument(String name, Object value) {
            Objects.requireNonNull(name, "Argument name is null");
            Objects.requireNonNull(value, "Argument value is null");
            this.arguments.put(name, value);
            return this;
        }

        public Builder arguments(Map<String, Object> arguments) {
            if (arguments != null) {
                this.arguments.putAll(arguments);
            }
            return this;
        }

        @Override
        public ChooseGameAction build() {
            return new ChooseGameAction(gameId(), playerId(), actionId, actingEntityId, arguments);
        }
    }
}
