package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request sent from {@code vtes-frontend} to {@code vtes-backend} when a client subscribes
 * (or requests an {@code ALL} snapshot resync) for a game.
 *
 * @param playerExternalId authenticated external player or spectator UUID, must not be null
 * @param gameId           target game UUID, must not be null
 * @param leaseEpoch       fencing lease epoch learned from {@code vtes-registry} ({@code >= 1})
 * @param spectator        {@code true} to subscribe as a spectator even if seated, or {@code false} for player view
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SubscribeGameRequest(
        UUID playerExternalId,
        UUID gameId,
        long leaseEpoch,
        boolean spectator) {

    /**
     * Validates subscriber identity, game UUID, and lease epoch.
     */
    public SubscribeGameRequest {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        Objects.requireNonNull(gameId, "gameId is null");
        if (leaseEpoch < 1L) {
            throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
        }
    }
}
