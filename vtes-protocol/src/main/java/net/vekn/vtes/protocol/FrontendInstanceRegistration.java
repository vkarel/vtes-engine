package net.vekn.vtes.protocol;

import java.util.Objects;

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
        Objects.requireNonNull(instanceId, "instanceId is null");
        if (instanceId.isBlank()) {
            throw new IllegalArgumentException("instanceId is blank");
        }
        Objects.requireNonNull(baseUrl, "baseUrl is null");
        if (baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl is blank");
        }
        if (heartbeatTtlMs <= 0L) {
            throw new IllegalArgumentException("heartbeatTtlMs must be > 0, got: " + heartbeatTtlMs);
        }
    }
}
