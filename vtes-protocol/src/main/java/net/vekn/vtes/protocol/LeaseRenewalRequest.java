package net.vekn.vtes.protocol;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request sent by a {@code vtes-backend} instance to {@code vtes-registry} to extend an active
 * game lease under its current fencing epoch.
 *
 * @param backendInstanceId owning backend instance ID, must not be null or blank
 * @param leaseEpoch        current fencing epoch held by the backend ({@code >= 1})
 * @param leaseTtlMs        requested lease extension duration in milliseconds ({@code > 0})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record LeaseRenewalRequest(
        String backendInstanceId,
        long leaseEpoch,
        long leaseTtlMs) {

    /**
     * Validates instance identity, fencing epoch, and lease TTL.
     */
    public LeaseRenewalRequest {
        Objects.requireNonNull(backendInstanceId, "backendInstanceId is null");
        if (backendInstanceId.isBlank()) {
            throw new IllegalArgumentException("backendInstanceId is blank");
        }
        if (leaseEpoch < 1L) {
            throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
        }
        if (leaseTtlMs <= 0L) {
            throw new IllegalArgumentException("leaseTtlMs must be > 0, got: " + leaseTtlMs);
        }
    }
}
