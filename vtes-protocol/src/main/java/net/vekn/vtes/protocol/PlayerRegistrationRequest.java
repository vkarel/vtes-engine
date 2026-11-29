package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Registration request associating an external player/subscriber UUID with the handling
 * {@code vtes-frontend} instance and monotonic connection epoch.
 *
 * @param playerExternalId   external player or spectator UUID, must not be null
 * @param frontendInstanceId handling frontend instance ID, must not be null or blank
 * @param frontendBaseUrl    reachable internal HTTP base URL of the frontend instance, must not be null or blank
 * @param connectionEpoch    monotonic connection generation counter ({@code >= 1})
 * @param ttlMs              time-to-live for this route in milliseconds ({@code > 0})
 * @param deliveryKey        per-session secret key authorizing internal delivery/session calls, must not be null or blank
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PlayerRegistrationRequest(
        UUID playerExternalId,
        String frontendInstanceId,
        String frontendBaseUrl,
        long connectionEpoch,
        long ttlMs,
        String deliveryKey) {

    /**
     * Validates player registration fields, connection epoch, TTL, and delivery key.
     */
    public PlayerRegistrationRequest {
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
        if (ttlMs <= 0L) {
            throw new IllegalArgumentException("ttlMs must be > 0, got: " + ttlMs);
        }
        Objects.requireNonNull(deliveryKey, "deliveryKey is null");
        if (deliveryKey.isBlank()) {
            throw new IllegalArgumentException("deliveryKey is blank");
        }
    }
}
