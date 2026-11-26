package net.vekn.vtes.messages;

import java.util.UUID;

/**
 * Functional interface for receiving incoming player messages into the game engine.
 */
@FunctionalInterface
public interface GameInput {
    /**
     * Receives a client inbound game message from an external player identifier.
     *
     * @param playerExternalId the external UUID of the sending player
     * @param message          the inbound message received
     */
    void receive(UUID playerExternalId, InboundGameMessage message);
}
