package net.vekn.vtes.events;

import java.util.UUID;

import net.vekn.vtes.Game;

public record DrawToHandSizeEvent(UUID playerId) implements GameEvent {

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDrawToHandSize(game, this);
    }
}
