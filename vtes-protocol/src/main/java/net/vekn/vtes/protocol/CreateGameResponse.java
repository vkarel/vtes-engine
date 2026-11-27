package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Response returned after a new game is created, persisted, and claimed by a {@code vtes-backend}
 * instance in {@code vtes-registry}.
 *
 * @param gameId            created game UUID, must not be null
 * @param backendInstanceId owning backend instance ID, must not be null or blank
 * @param backendBaseUrl    reachable internal HTTP base URL of the owning backend, must not be null or blank
 * @param leaseEpoch        authoritative fencing lease epoch assigned by {@code vtes-registry} ({@code >= 1})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateGameResponse(
        UUID gameId,
        String backendInstanceId,
        String backendBaseUrl,
        long leaseEpoch) {

    /**
     * Validates game ID, backend identity, and lease epoch.
     */
    public CreateGameResponse {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(backendInstanceId, "backendInstanceId is null");
        if (backendInstanceId.isBlank()) {
            throw new IllegalArgumentException("backendInstanceId is blank");
        }
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        if (backendBaseUrl.isBlank()) {
            throw new IllegalArgumentException("backendBaseUrl is blank");
        }
        if (leaseEpoch < 1L) {
            throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
        }
    }
}
