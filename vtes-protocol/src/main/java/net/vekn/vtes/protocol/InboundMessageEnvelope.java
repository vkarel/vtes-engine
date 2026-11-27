package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Envelope forwarding an authenticated client's raw {@code InboundGameMessage} JSON payload from
 * {@code vtes-frontend} to the owning {@code vtes-backend} instance.
 *
 * @param playerExternalId authenticated external player UUID, must not be null
 * @param gameId           target game UUID, must not be null
 * @param leaseEpoch       fencing lease epoch learned from {@code vtes-registry} ({@code >= 1})
 * @param payloadJson      raw {@code InboundGameMessage} JSON payload, must not be null or blank
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record InboundMessageEnvelope(
        UUID playerExternalId,
        UUID gameId,
        long leaseEpoch,
        String payloadJson) {

    /**
     * Validates identity fields, lease epoch, and raw JSON payload.
     */
    public InboundMessageEnvelope {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        Objects.requireNonNull(gameId, "gameId is null");
        if (leaseEpoch < 1L) {
            throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
        }
        Objects.requireNonNull(payloadJson, "payloadJson is null");
        if (payloadJson.isBlank()) {
            throw new IllegalArgumentException("payloadJson is blank");
        }
    }
}
