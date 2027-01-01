package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;
import java.util.UUID;

/**
 * Request sent to {@code vtes-registry} to obtain or atomically claim a live {@code vtes-backend}
 * lease for a game, optionally reporting an unreachable backend instance for immediate failover.
 *
 * @param gameId             target game UUID, must not be null
 * @param preferredBackendId optional hint naming a preferred backend instance; blank strings normalize to {@code null}
 * @param leaseTtlMs         requested lease duration in milliseconds ({@code 0} selects the registry default; {@code >= 0})
 * @param failedBackendId    optional backend instance ID reported as unreachable/fenced so the registry can
 *                           immediately reassign the game to a healthy peer without waiting for lease TTL expiry
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClaimGameRequest(
        UUID gameId,
        String preferredBackendId,
        long leaseTtlMs,
        String failedBackendId) {

    /**
     * Validates {@code gameId} and {@code leaseTtlMs}, normalizing blank backend hints to {@code null}.
     */
    public ClaimGameRequest {
        Objects.requireNonNull(gameId, "gameId is null");
        preferredBackendId = ProtocolPreconditions.blankToNull(preferredBackendId);
        ProtocolPreconditions.requireAtLeast(leaseTtlMs, 0L, "leaseTtlMs");
        failedBackendId = ProtocolPreconditions.blankToNull(failedBackendId);
    }

    /**
     * Convenience constructor without a failed-backend failover hint.
     *
     * @param gameId             target game UUID
     * @param preferredBackendId optional preferred backend instance ID
     * @param leaseTtlMs         requested lease TTL in milliseconds ({@code 0} for default)
     */
    public ClaimGameRequest(UUID gameId, String preferredBackendId, long leaseTtlMs) {
        this(gameId, preferredBackendId, leaseTtlMs, null);
    }
}
