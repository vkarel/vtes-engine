package net.vekn.vtes.messages;

import java.util.UUID;

/**
 * Functional interface for dispatching outbound messages or notifications from the game engine to players.
 */
@FunctionalInterface
public interface GameOutput {
    /**
     * Sends an outbound game message to the specified player.
     *
     * @param playerExternalId the external UUID of the target player
     * @param message the message to send
     */
    void send(UUID playerExternalId, GameMessage message);
}
