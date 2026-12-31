package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;
import java.util.UUID;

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
        ProtocolPreconditions.requireNonBlank(frontendInstanceId, "frontendInstanceId");
        ProtocolPreconditions.requireNonBlank(frontendBaseUrl, "frontendBaseUrl");
        ProtocolPreconditions.requireAtLeast(connectionEpoch, 1L, "connectionEpoch");
        ProtocolPreconditions.requirePositive(ttlMs, "ttlMs");
        ProtocolPreconditions.requireNonBlank(deliveryKey, "deliveryKey");
    }
}
