package net.vekn.vtes.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

/**
 * Message indicating that the player holding action impulse passes impulse
 * during blocker selection or block attempt resolution.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PassActionImpulse extends AbstractInboundGameMessage {

    @JsonCreator
    private PassActionImpulse(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId) {
        super(gameId, playerId);
    }

    /**
     * Creates a new builder for constructing a {@link PassActionImpulse} message.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handlePassActionImpulse(this);
    }

    /**
     * Fluent builder for {@link PassActionImpulse}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {

        /**
         * Constructs a new builder for {@link PassActionImpulse}.
         */
        public Builder() {
        }

        @Override
        public PassActionImpulse build() {
            return new PassActionImpulse(gameId(), playerId());
        }
    }
}
