package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.enums.VoteSide;

/**
 * Message indicating that the Methuselah holding referendum impulse casts votes
 * during {@link net.vekn.vtes.enums.ReferendumState#POLLING}, either from a controlled
 * voting minion, from player-level votes, or by burning The Edge for 1 vote.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CastVotes implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID sourceId;
    private final VoteSide side;
    private final int amount;
    private final boolean burnEdge;

    @JsonCreator
    private CastVotes(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("sourceId") UUID sourceId,
            @JsonProperty("side") VoteSide side,
            @JsonProperty("amount") int amount,
            @JsonProperty("burnEdge") boolean burnEdge) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.side = Objects.requireNonNull(side, "VoteSide is null");
        if (amount < 1) {
            throw new IllegalArgumentException("Vote amount must be at least 1");
        }
        if (burnEdge) {
            if (amount != 1) {
                throw new IllegalArgumentException("Burning The Edge grants exactly 1 vote");
            }
        } else {
            Objects.requireNonNull(sourceId, "SourceId is required when burnEdge is false");
        }
        this.sourceId = sourceId;
        this.amount = amount;
        this.burnEdge = burnEdge;
    }

    /**
     * Creates a new builder for constructing a {@link CastVotes} message.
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
     * Returns the identifier of the minion or player entity supplying votes, or {@code null} when
     * {@link #burnEdge()} is {@code true}.
     *
     * @return the vote source UUID, or {@code null} when burning The Edge
     */
    @JsonGetter("sourceId")
    public UUID sourceId() {
        return sourceId;
    }

    /**
     * Returns the side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}) on which votes are cast.
     *
     * @return the vote side
     */
    @JsonGetter("side")
    public VoteSide side() {
        return side;
    }

    /**
     * Returns the number of votes being cast ({@code >= 1}; always {@code 1} when burning The Edge).
     *
     * @return the vote amount
     */
    @JsonGetter("amount")
    public int amount() {
        return amount;
    }

    /**
     * Returns {@code true} if The Edge is being burned to cast 1 vote rather than spending
     * minion or player votes.
     *
     * @return {@code true} when burning The Edge
     */
    @JsonGetter("burnEdge")
    public boolean burnEdge() {
        return burnEdge;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleCastVotes(this);
    }

    /**
     * Fluent builder for {@link CastVotes}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID sourceId;
        private VoteSide side;
        private int amount = 1;
        private boolean burnEdge;

        /**
         * Constructs a new builder for {@link CastVotes}.
         */
        public Builder() {
        }

        /**
         * Sets the minion or player UUID supplying votes (optional when burning The Edge).
         *
         * @param sourceId the vote source entity UUID, may be {@code null} when {@code burnEdge} is {@code true}
         * @return this builder
         */
        public Builder sourceId(UUID sourceId) {
            this.sourceId = sourceId;
            return this;
        }

        /**
         * Sets the referendum vote side.
         *
         * @param side the vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}), must not be null
         * @return this builder
         * @throws NullPointerException if {@code side} is null
         */
        public Builder side(VoteSide side) {
            this.side = Objects.requireNonNull(side, "VoteSide is null");
            return this;
        }

        /**
         * Sets the number of votes to cast (defaults to {@code 1}).
         *
         * @param amount the positive number of votes
         * @return this builder
         */
        public Builder amount(int amount) {
            this.amount = amount;
            return this;
        }

        /**
         * Sets whether The Edge is burned to cast 1 vote (defaults to {@code false}).
         *
         * @param burnEdge {@code true} to burn The Edge for 1 vote
         * @return this builder
         */
        public Builder burnEdge(boolean burnEdge) {
            this.burnEdge = burnEdge;
            return this;
        }

        /**
         * Configures this message to burn The Edge for 1 vote.
         *
         * @return this builder
         */
        public Builder burnEdge() {
            this.burnEdge = true;
            this.amount = 1;
            return this;
        }

        @Override
        public CastVotes build() {
            return new CastVotes(gameId(), playerId(), sourceId, side, amount, burnEdge);
        }
    }
}
