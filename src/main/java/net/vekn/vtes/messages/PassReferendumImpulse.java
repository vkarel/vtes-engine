package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

/**
 * Message indicating that the Methuselah currently holding referendum impulse passes
 * impulse during {@link net.vekn.vtes.enums.ReferendumState#PRE_POLLING},
 * {@link net.vekn.vtes.enums.ReferendumState#POLLING}, or
 * {@link net.vekn.vtes.enums.ReferendumState#POST_REFERENDUM}.
 */
public class PassReferendumImpulse implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;

    private PassReferendumImpulse(UUID gameId, UUID playerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
    }

    /**
     * Creates a new builder for constructing a {@link PassReferendumImpulse} message.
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
        handler.handlePassReferendumImpulse(this);
    }

    /**
     * Fluent builder for {@link PassReferendumImpulse}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {

        /**
         * Constructs a new builder for {@link PassReferendumImpulse}.
         */
        public Builder() {
        }

        @Override
        public PassReferendumImpulse build() {
            return new PassReferendumImpulse(gameId(), playerId());
        }
    }
}
