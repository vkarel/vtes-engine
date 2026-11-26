package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

/**
 * Message indicating that the current blocking player declines further block attempts
 * for the ongoing minion action.
 */
public class DeclineBlocks implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;

    private DeclineBlocks(UUID gameId, UUID playerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Creates a new builder for constructing a {@link DeclineBlocks} message.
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
        handler.handleDeclineBlocks(this);
    }

    /**
     * Fluent builder for {@link DeclineBlocks}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {

        /**
         * Constructs a new builder for {@link DeclineBlocks}.
         */
        public Builder() {
        }

        @Override
        public DeclineBlocks build() {
            return new DeclineBlocks(gameId(), playerId());
        }
    }
}
