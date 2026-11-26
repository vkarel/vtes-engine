package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

/**
 * Message indicating that the current blocking player withdraws their active
 * blocking minion from the current block attempt.
 */
public class CeaseBlock implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;

    private CeaseBlock(UUID gameId, UUID playerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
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
    public UUID gameId() {
        return gameId;
    }

    @Override
    public UUID playerId() {
        return playerId;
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
