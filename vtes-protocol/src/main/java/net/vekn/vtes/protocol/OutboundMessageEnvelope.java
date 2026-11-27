package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Envelope delivering a serialized {@code OutboundGameMessage} JSON payload from
 * {@code vtes-backend} to the {@code vtes-frontend} instance holding the recipient's WebSocket.
 *
 * @param recipientExternalId target external player or spectator UUID, must not be null
 * @param gameId              originating game UUID, must not be null
 * @param sequence            monotonic game state sequence number ({@code >= 0})
 * @param payloadJson         serialized {@code OutboundGameMessage} JSON payload, must not be null or blank
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OutboundMessageEnvelope(
        UUID recipientExternalId,
        UUID gameId,
        long sequence,
        String payloadJson) {

    /**
     * Validates recipient, game identity, sequence, and JSON payload.
     */
    public OutboundMessageEnvelope {
        Objects.requireNonNull(recipientExternalId, "recipientExternalId is null");
        Objects.requireNonNull(gameId, "gameId is null");
        if (sequence < 0L) {
            throw new IllegalArgumentException("sequence must be >= 0, got: " + sequence);
        }
        Objects.requireNonNull(payloadJson, "payloadJson is null");
        if (payloadJson.isBlank()) {
            throw new IllegalArgumentException("payloadJson is blank");
        }
    }
}
