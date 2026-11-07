package net.vekn.vtes.messages;

import java.util.UUID;

@FunctionalInterface
public interface GameOutput {
    void send(UUID playerExternalId, GameMessage message);
}

