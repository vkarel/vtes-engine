package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Resolved routing entry identifying which {@code vtes-backend} instance currently owns the
 * fenced lease for {@code gameId}.
 *
 * @param gameId            target game UUID, must not be null
 * @param backendInstanceId owning backend instance ID, must not be null or blank
 * @param backendBaseUrl    reachable internal HTTP base URL of the backend instance, must not be null or blank
 * @param leaseEpoch        monotonic fencing epoch incremented on every new backend claim ({@code >= 1})
 * @param expiresAtEpochMs  expiration epoch timestamp in UTC milliseconds ({@code >= 0})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GameRoute(
        UUID gameId,
        String backendInstanceId,
        String backendBaseUrl,
        long leaseEpoch,
        long expiresAtEpochMs) {

    /**
     * Validates game route identity, lease epoch, and expiration timestamp.
     */
    public GameRoute {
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
        if (expiresAtEpochMs < 0L) {
            throw new IllegalArgumentException("expiresAtEpochMs must be >= 0, got: " + expiresAtEpochMs);
        }
    }
}
