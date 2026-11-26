package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

/**
 * Message indicating that the player holding action impulse passes impulse
 * during blocker selection or block attempt resolution.
 */
public class PassActionImpulse implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;

    private PassActionImpulse(UUID gameId, UUID playerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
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
    public UUID gameId() {
        return gameId;
    }

    @Override
    public UUID playerId() {
        return playerId;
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
