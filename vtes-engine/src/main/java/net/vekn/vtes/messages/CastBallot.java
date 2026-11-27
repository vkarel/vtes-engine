package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.enums.VoteSide;

/**
 * Message indicating that the Methuselah holding referendum impulse casts a Priscus
 * sub-referendum ballot with a controlled ready Priscus vampire during
 * {@link net.vekn.vtes.enums.ReferendumState#POLLING}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CastBallot implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID minionId;
    private final VoteSide side;

    @JsonCreator
    private CastBallot(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("minionId") UUID minionId,
            @JsonProperty("side") VoteSide side) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.minionId = Objects.requireNonNull(minionId, "MinionId is null");
        this.side = Objects.requireNonNull(side, "VoteSide is null");
    }

    /**
     * Creates a new builder for constructing a {@link CastBallot} message.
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
     * Returns the identifier of the Priscus vampire casting the sub-referendum ballot.
     *
     * @return the Priscus minion UUID
     */
    @JsonGetter("minionId")
    public UUID minionId() {
        return minionId;
    }

    /**
     * Returns the side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}) on which the ballot is cast.
     *
     * @return the ballot side
     */
    @JsonGetter("side")
    public VoteSide side() {
        return side;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleCastBallot(this);
    }

    /**
     * Fluent builder for {@link CastBallot}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID minionId;
        private VoteSide side;

        /**
         * Constructs a new builder for {@link CastBallot}.
         */
        public Builder() {
        }

        /**
         * Sets the controlled Priscus vampire entity identifier.
         *
         * @param minionId the minion UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code minionId} is null
         */
        public Builder minionId(UUID minionId) {
            this.minionId = Objects.requireNonNull(minionId, "MinionId is null");
            return this;
        }

        /**
         * Sets the Priscus sub-referendum ballot side.
         *
         * @param side the ballot side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}), must not be null
         * @return this builder
         * @throws NullPointerException if {@code side} is null
         */
        public Builder side(VoteSide side) {
            this.side = Objects.requireNonNull(side, "VoteSide is null");
            return this;
        }

        @Override
        public CastBallot build() {
            return new CastBallot(gameId(), playerId(), minionId, side);
        }
    }
}
