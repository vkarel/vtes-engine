package net.vekn.vtes.protocol;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Heartbeat and instance registration payload sent by a {@code vtes-backend} service to
 * {@code vtes-registry}.
 *
 * @param instanceId  unique backend instance identifier, must not be null or blank
 * @param baseUrl     reachable internal HTTP base URL of the backend instance, must not be null or blank
 * @param activeGames number of active games currently loaded in memory ({@code >= 0})
 * @param leaseTtlMs  time-to-live for this instance registration in milliseconds ({@code > 0})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BackendInstanceRegistration(
        String instanceId,
        String baseUrl,
        int activeGames,
        long leaseTtlMs) {

    /**
     * Validates instance metadata, active game count, and lease TTL.
     */
    public BackendInstanceRegistration {
        Objects.requireNonNull(instanceId, "instanceId is null");
        if (instanceId.isBlank()) {
            throw new IllegalArgumentException("instanceId is blank");
        }
        Objects.requireNonNull(baseUrl, "baseUrl is null");
        if (baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl is blank");
        }
        if (activeGames < 0) {
            throw new IllegalArgumentException("activeGames must be >= 0, got: " + activeGames);
        }
        if (leaseTtlMs <= 0L) {
            throw new IllegalArgumentException("leaseTtlMs must be > 0, got: " + leaseTtlMs);
        }
    }
}
