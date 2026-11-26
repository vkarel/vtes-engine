package net.vekn.vtes.messages;

import java.util.UUID;

/**
 * Functional interface for dispatching outbound messages or notifications from the game engine to
 * players or spectators.
 */
@FunctionalInterface
public interface GameOutput {
    /**
     * Sends an outbound game message to the specified player or spectator recipient.
     *
     * @param recipientExternalId the external UUID of the target player or spectator subscriber
     * @param message             the outbound message to send
     */
    void send(UUID recipientExternalId, OutboundGameMessage message);
}
