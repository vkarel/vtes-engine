package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.client.ClientGameUpdate;

/**
 * Outbound {@link GameMessage} delivering a viewer-specific {@link ClientGameUpdate}
 * (either a full snapshot or an incremental delta) from the game engine to a player via
 * {@link GameOutput#send(UUID, GameMessage)}.
 */
public class GameStateMessage implements GameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final ClientGameUpdate state;

    @JsonCreator
    private GameStateMessage(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("state") ClientGameUpdate state) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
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

    @Override
    @JsonGetter("playerId")
    public UUID playerId() {
        return playerId;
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

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleGameStateMessage(this);
    }

    /**
     * Fluent builder for {@link GameStateMessage}.
     */
    public static final class Builder extends GameMessage.Builder<Builder> {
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
            return new GameStateMessage(gameId(), playerId(), state);
        }
    }
}
