package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inbound message requesting cancellation of an active game action while it is still in
 * {@link net.vekn.vtes.enums.GameActionState#GATHERING_ARGUMENTS} and nothing has been
 * revealed to other players yet.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CancelGameAction implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final UUID gameActionId;

    @JsonCreator
    private CancelGameAction(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("gameActionId") UUID gameActionId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.gameActionId = gameActionId;
    }

    /**
     * Creates a new builder for constructing a {@link CancelGameAction} message.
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
     * Returns the optional UUID of the game action to cancel, or {@code null} to target
     * the current top-of-stack game action.
     *
     * @return target game action UUID, or {@code null}
     */
    @JsonGetter("gameActionId")
    public UUID gameActionId() {
        return gameActionId;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleCancelGameAction(this);
    }

    /**
     * Fluent builder for {@link CancelGameAction}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private UUID gameActionId;

        /**
         * Constructs a new builder for {@link CancelGameAction}.
         */
        public Builder() {
        }

        /**
         * Sets the optional target game action UUID.
         *
         * @param gameActionId game action UUID, or {@code null}
         * @return this builder
         */
        public Builder gameActionId(UUID gameActionId) {
            this.gameActionId = gameActionId;
            return self();
        }

        /**
         * Builds the {@link CancelGameAction} message.
         *
         * @return constructed {@link CancelGameAction}
         */
        public CancelGameAction build() {
            return new CancelGameAction(gameId(), playerId(), gameActionId);
        }
    }
}
