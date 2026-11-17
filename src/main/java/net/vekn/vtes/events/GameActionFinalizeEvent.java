package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

public record GameActionFinalizeEvent(UUID gameActionId) implements GameEvent {

    public GameActionFinalizeEvent {
        Objects.requireNonNull(gameActionId, "GameActionId is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameActionFinalize(game, this);
    }
}

