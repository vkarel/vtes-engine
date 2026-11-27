package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Message indicating that a defending player declares one of their ready unlocked
 * minions as blocking the active minion action.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeclareBlock implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID minionId;

    @JsonCreator
    private DeclareBlock(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("minionId") UUID minionId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.minionId = Objects.requireNonNull(minionId, "MinionId is null");
    }

    /**
     * Creates a new builder for constructing a {@link DeclareBlock} message.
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
     * Returns the identifier of the minion declared as blocking.
     *
     * @return the blocking minion UUID
     */
    @JsonGetter("minionId")
    public UUID minionId() {
        return minionId;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleDeclareBlock(this);
    }

    /**
     * Fluent builder for {@link DeclareBlock}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID minionId;

        /**
         * Constructs a new builder for {@link DeclareBlock}.
         */
        public Builder() {
        }

        /**
         * Sets the blocking minion entity identifier.
         *
         * @param minionId the minion UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code minionId} is null
         */
        public Builder minionId(UUID minionId) {
            this.minionId = Objects.requireNonNull(minionId, "MinionId is null");
            return this;
        }

        @Override
        public DeclareBlock build() {
            return new DeclareBlock(gameId(), playerId(), minionId);
        }
    }
}
