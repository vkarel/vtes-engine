package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Message supplying an argument value (canonical string and/or typed {@link ArgumentValue}) for
 * an active or pending game action.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProvideGameActionArgument implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID gameActionId;
    private final String argumentName;
    private final String value;
    private final ArgumentValue argumentValue;

    @JsonCreator
    private ProvideGameActionArgument(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("gameActionId") UUID gameActionId,
            @JsonProperty("argumentName") String argumentName,
            @JsonProperty("value") String value,
            @JsonProperty("argumentValue") ArgumentValue argumentValue) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.gameActionId = gameActionId;
        this.argumentName = Objects.requireNonNull(argumentName, "ArgumentName is null");
        this.argumentValue = argumentValue;
        String resolvedValue = value != null ? value : (argumentValue != null ? argumentValue.toCanonicalString() : null);
        this.value = Objects.requireNonNull(resolvedValue, "Value is null");
    }

    /**
     * Creates a new builder for constructing a {@link ProvideGameActionArgument} message.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    @JsonGetter("gameId")
    public UUID gameId() {
        return gameId;
    }

    @Override
    @JsonGetter("playerId")
    public UUID playerId() {
        return playerId;
    }

    /**
     * Returns the UUID of the target game action, or {@code null} if targeting the current action.
     *
     * @return the game action UUID, or null
     */
    @JsonGetter("gameActionId")
    public UUID gameActionId() {
        return gameActionId;
    }

    /**
     * Returns the argument parameter name being provided.
     *
     * @return the argument name
     */
    @JsonGetter("argumentName")
    public String argumentName() {
        return argumentName;
    }

    /**
     * Returns the canonical serialized value of the argument being provided.
     *
     * @return the argument value
     */
    @JsonGetter("value")
    public String value() {
        return value;
    }

    /**
     * Returns the optional structured {@link ArgumentValue} supplied by the client, or
     * {@code null} if submitted as a plain string {@link #value()}.
     *
     * @return typed argument value, or {@code null}
     */
    @JsonGetter("argumentValue")
    public ArgumentValue argumentValue() {
        return argumentValue;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleGameActionArgument(this);
    }

    /**
     * Fluent builder for {@link ProvideGameActionArgument}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID gameActionId;
        private String argumentName;
        private String value;
        private ArgumentValue argumentValue;

        /**
         * Constructs a new builder for {@link ProvideGameActionArgument}.
         */
        public Builder() {
        }

        /**
         * Sets the target game action UUID. If omitted, the current active action is targeted.
         *
         * @param gameActionId the game action UUID
         * @return this builder
         */
        public Builder gameActionId(UUID gameActionId) {
            this.gameActionId = gameActionId;
            return this;
        }

        /**
         * Sets the name of the argument being provided.
         *
         * @param argumentName the argument name, must not be null
         * @return this builder
         * @throws NullPointerException if {@code argumentName} is null
         */
        public Builder argumentName(String argumentName) {
            this.argumentName = Objects.requireNonNull(argumentName, "ArgumentName is null");
            return this;
        }

        /**
         * Sets the serialized string value of the argument.
         *
         * @param value the argument value, must not be null
         * @return this builder
         * @throws NullPointerException if {@code value} is null
         */
        public Builder value(String value) {
            this.value = Objects.requireNonNull(value, "Value is null");
            return this;
        }

        /**
         * Sets a structured typed {@link ArgumentValue} answer, automatically populating the canonical
         * {@link #value(String)} string if not already set.
         *
         * @param argumentValue structured client answer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code argumentValue} is null
         */
        public Builder argumentValue(ArgumentValue argumentValue) {
            this.argumentValue = Objects.requireNonNull(argumentValue, "ArgumentValue is null");
            this.value = argumentValue.toCanonicalString();
            return this;
        }

        @Override
        public ProvideGameActionArgument build() {
            return new ProvideGameActionArgument(gameId(), playerId(), gameActionId, argumentName, value, argumentValue);
        }
    }
}
