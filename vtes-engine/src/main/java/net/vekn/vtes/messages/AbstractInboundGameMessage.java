package net.vekn.vtes.messages;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;
import java.util.UUID;

/**
 * Shared base class for client-originated {@link InboundGameMessage} implementations,
 * holding the mandatory {@code gameId} and {@code playerId} routing identifiers.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class AbstractInboundGameMessage implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;

    /**
     * Constructs an inbound game message bound to the given game and player.
     *
     * @param gameId   target game UUID, must not be null
     * @param playerId acting player UUID, must not be null
     */
    protected AbstractInboundGameMessage(UUID gameId, UUID playerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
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
}
