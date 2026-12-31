package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Heartbeat and instance registration payload sent by a {@code vtes-frontend} WebSocket gateway
 * instance to {@code vtes-registry}.
 *
 * @param instanceId     unique frontend instance identifier, must not be null or blank
 * @param baseUrl        reachable internal HTTP base URL of the frontend instance, must not be null or blank
 * @param heartbeatTtlMs time-to-live for this instance registration in milliseconds ({@code > 0})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FrontendInstanceRegistration(
        String instanceId,
        String baseUrl,
        long heartbeatTtlMs) {

    /**
     * Validates instance metadata and heartbeat TTL.
     */
    public FrontendInstanceRegistration {
        ProtocolPreconditions.requireNonBlank(instanceId, "instanceId");
        ProtocolPreconditions.requireNonBlank(baseUrl, "baseUrl");
        ProtocolPreconditions.requirePositive(heartbeatTtlMs, "heartbeatTtlMs");
    }
}
