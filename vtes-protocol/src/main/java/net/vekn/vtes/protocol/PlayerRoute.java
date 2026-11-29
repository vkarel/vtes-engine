package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Resolved routing entry identifying which {@code vtes-frontend} instance currently owns the
 * WebSocket connection for {@code playerExternalId}.
 *
 * @param playerExternalId   external player or spectator UUID, must not be null
 * @param frontendInstanceId handling frontend instance ID, must not be null or blank
 * @param frontendBaseUrl    reachable internal HTTP base URL of the frontend instance, must not be null or blank
 * @param connectionEpoch    monotonic connection generation counter ({@code >= 1})
 * @param expiresAtEpochMs   expiration epoch timestamp in UTC milliseconds ({@code >= 0})
 * @param deliveryKey        per-session secret key authorizing internal delivery/session calls, must not be null or blank
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PlayerRoute(
        UUID playerExternalId,
        String frontendInstanceId,
        String frontendBaseUrl,
        long connectionEpoch,
        long expiresAtEpochMs,
        String deliveryKey) {

    /**
     * Validates route identity, epoch, expiration timestamp, and delivery key.
     */
    public PlayerRoute {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        Objects.requireNonNull(frontendInstanceId, "frontendInstanceId is null");
        if (frontendInstanceId.isBlank()) {
            throw new IllegalArgumentException("frontendInstanceId is blank");
        }
        Objects.requireNonNull(frontendBaseUrl, "frontendBaseUrl is null");
        if (frontendBaseUrl.isBlank()) {
            throw new IllegalArgumentException("frontendBaseUrl is blank");
        }
        if (connectionEpoch < 1L) {
            throw new IllegalArgumentException("connectionEpoch must be >= 1, got: " + connectionEpoch);
        }
        if (expiresAtEpochMs < 0L) {
            throw new IllegalArgumentException("expiresAtEpochMs must be >= 0, got: " + expiresAtEpochMs);
        }
        Objects.requireNonNull(deliveryKey, "deliveryKey is null");
        if (deliveryKey.isBlank()) {
            throw new IllegalArgumentException("deliveryKey is blank");
        }
    }
}
