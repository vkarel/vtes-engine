package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.client.ClientGameUpdate;

/**
 * Outbound {@link OutboundGameMessage} delivering a viewer-specific {@link ClientGameUpdate}
 * (either a full snapshot or an incremental delta) from the game engine to a seated player or
 * spectator via {@link GameOutput#send(UUID, OutboundGameMessage)}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameStateMessage implements OutboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final long sequence;
    private final ClientGameUpdate state;

    @JsonCreator
    private GameStateMessage(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("sequence") long sequence,
            @JsonProperty("state") ClientGameUpdate state) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = playerId;
        if (sequence < 0) {
            throw new IllegalArgumentException("Sequence must be non-negative");
        }
        this.sequence = sequence;
        this.state = Objects.requireNonNull(state, "State is null");
    }

    /**
     * Creates a new builder for constructing a {@link GameStateMessage}.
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

    /**
     * Returns the recipient player entity UUID, or {@code null} when addressed to a spectator.
     *
     * @return the player entity UUID, or {@code null} for spectator messages
     */
    @Override
    @JsonGetter("playerId")
    public UUID playerId() {
        return playerId;
    }

    @Override
    @JsonGetter("sequence")
    public long sequence() {
        return sequence;
    }

    @Override
    @JsonIgnore
    public boolean isSpectator() {
        return OutboundGameMessage.super.isSpectator();
    }

    /**
     * Returns the viewer-specific client game state payload carried by this message.
     *
     * @return the client game state update
     */
    @JsonGetter("state")
    public ClientGameUpdate state() {
        return state;
    }

    /**
     * Fluent builder for {@link GameStateMessage}.
     */
    public static final class Builder extends OutboundGameMessage.Builder<Builder> {
        private ClientGameUpdate state;

        /**
         * Constructs a new builder for {@link GameStateMessage}.
         */
        public Builder() {
        }

        /**
         * Sets the viewer-specific client state payload for this message.
         *
         * @param state the client game state update, must not be null
         * @return this builder
         * @throws NullPointerException if {@code state} is null
         */
        public Builder state(ClientGameUpdate state) {
            this.state = Objects.requireNonNull(state, "State is null");
            return this;
        }

        @Override
        public GameStateMessage build() {
            return new GameStateMessage(gameId(), playerId(), sequence(), state);
        }
    }
}
