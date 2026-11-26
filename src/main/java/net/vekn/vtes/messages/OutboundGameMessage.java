package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

/**
 * Contract interface for engine-originated outbound {@link GameMessage} instances
 * delivered to players or spectators via {@link GameOutput}.
 */
public interface OutboundGameMessage extends GameMessage {
    /**
     * Returns the non-negative monotonic state or message sequence number within the game
     * ({@code 0} when unassigned).
     *
     * @return the non-negative sequence number
     */
    long sequence();

    /**
     * Returns {@code true} when this outbound message targets a spectator rather than a
     * specific seated player ({@code playerId() == null}).
     *
     * @return {@code true} for spectator messages; {@code false} for player-targeted messages
     */
    default boolean isSpectator() {
        return playerId() == null;
    }

    /**
     * Base builder for constructing {@link OutboundGameMessage} instances, permitting a
     * nullable {@code playerId} for spectator recipients.
     *
     * @param <B> the self builder type
     */
    abstract class Builder<B extends Builder<B>> {
        private UUID gameId;
        private UUID playerId;
        private long sequence;

        /**
         * Protected default constructor for outbound message builder.
         */
        protected Builder() {
        }

        /**
         * Returns this builder instance with proper generic typing.
         *
         * @return this builder
         */
        @SuppressWarnings("unchecked")
        protected B self() {
            return (B) this;
        }

        /**
         * Sets the target game identifier.
         *
         * @param gameId the game UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code gameId} is null
         */
        public B gameId(UUID gameId) {
            this.gameId = Objects.requireNonNull(gameId, "GameId is null");
            return self();
        }

        /**
         * Sets the optional recipient player identifier, or {@code null} for spectator messages.
         *
         * @param playerId the player UUID, or {@code null} for spectator view
         * @return this builder
         */
        public B playerId(UUID playerId) {
            this.playerId = playerId;
            return self();
        }

        /**
         * Sets the non-negative monotonic sequence number within the game.
         *
         * @param sequence non-negative sequence number
         * @return this builder
         * @throws IllegalArgumentException if {@code sequence} is negative
         */
        public B sequence(long sequence) {
            if (sequence < 0) {
                throw new IllegalArgumentException("Sequence must be non-negative");
            }
            this.sequence = sequence;
            return self();
        }

        /**
         * Returns the configured game ID.
         *
         * @return the game UUID
         */
        protected UUID gameId() {
            return gameId;
        }

        /**
         * Returns the configured player ID, or {@code null} for spectator messages.
         *
         * @return the player UUID, or {@code null}
         */
        protected UUID playerId() {
            return playerId;
        }

        /**
         * Returns the configured sequence number.
         *
         * @return the non-negative sequence number
         */
        protected long sequence() {
            return sequence;
        }

        /**
         * Builds and returns the concrete {@link OutboundGameMessage}.
         *
         * @return a new outbound game message
         */
        public abstract OutboundGameMessage build();
    }
}
