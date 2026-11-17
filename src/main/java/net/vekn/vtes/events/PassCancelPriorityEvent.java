package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

public record PassCancelPriorityEvent(UUID playerId) implements GameEvent {

    public PassCancelPriorityEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePassCancelPriority(game, this);
    }
}

