package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request sent to {@code vtes-registry} to obtain or atomically claim a live {@code vtes-backend}
 * lease for a game.
 *
 * @param gameId             target game UUID, must not be null
 * @param preferredBackendId optional hint naming a preferred backend instance; blank strings normalize to {@code null}
 * @param leaseTtlMs         requested lease duration in milliseconds ({@code 0} selects the registry default; {@code >= 0})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClaimGameRequest(
        UUID gameId,
        String preferredBackendId,
        long leaseTtlMs) {

    /**
     * Validates {@code gameId} and {@code leaseTtlMs}, normalizing blank {@code preferredBackendId} values to {@code null}.
     */
    public ClaimGameRequest {
        Objects.requireNonNull(gameId, "gameId is null");
        preferredBackendId = preferredBackendId != null && !preferredBackendId.isBlank()
                ? preferredBackendId
                : null;
        if (leaseTtlMs < 0L) {
            throw new IllegalArgumentException("leaseTtlMs must be >= 0, got: " + leaseTtlMs);
        }
    }
}
