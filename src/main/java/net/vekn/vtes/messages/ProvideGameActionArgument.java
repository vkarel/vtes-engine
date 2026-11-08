package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

public class ProvideGameActionArgument implements GameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID gameActionId;
    private final String argumentName;
    private final String value;

    private ProvideGameActionArgument(UUID gameId, UUID playerId, UUID gameActionId, String argumentName, String value) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.gameActionId = gameActionId;
        this.argumentName = Objects.requireNonNull(argumentName, "ArgumentName is null");
        this.value = Objects.requireNonNull(value, "Value is null");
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

    public UUID gameActionId() {
        return gameActionId;
    }

    public String argumentName() {
        return argumentName;
    }

    public String value() {
        return value;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleGameActionArgument(this);
    }

    public static final class Builder extends GameMessage.Builder<Builder> {
        private UUID gameActionId;
        private String argumentName;
        private String value;

        public Builder() {
        }

        public Builder gameActionId(UUID gameActionId) {
            this.gameActionId = gameActionId;
            return this;
        }

        public Builder argumentName(String argumentName) {
            this.argumentName = Objects.requireNonNull(argumentName, "ArgumentName is null");
            return this;
        }

        public Builder value(String value) {
            this.value = Objects.requireNonNull(value, "Value is null");
            return this;
        }

        @Override
        public ProvideGameActionArgument build() {
            return new ProvideGameActionArgument(gameId(), playerId(), gameActionId, argumentName, value);
        }
    }
}
