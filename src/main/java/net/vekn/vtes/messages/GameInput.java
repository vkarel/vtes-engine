package net.vekn.vtes.messages;

import java.util.UUID;

@FunctionalInterface
public interface GameInput {
    void receive(UUID playerExternalId, GameMessage message);
}

