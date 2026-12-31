package net.vekn.vtes.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

/**
 * Message indicating that the current blocking player withdraws their active
 * blocking minion from the current block attempt.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CeaseBlock extends AbstractInboundGameMessage {

    @JsonCreator
    private CeaseBlock(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId) {
        super(gameId, playerId);
    }

    /**
     * Creates a new builder for constructing a {@link CeaseBlock} message.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleCeaseBlock(this);
    }

    /**
     * Fluent builder for {@link CeaseBlock}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {

        /**
         * Constructs a new builder for {@link CeaseBlock}.
         */
        public Builder() {
        }

        @Override
        public CeaseBlock build() {
            return new CeaseBlock(gameId(), playerId());
        }
    }
}
