package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

public record GameActionArgumentEvent(UUID gameActionId, String argumentName, String value) implements GameEvent {

    public GameActionArgumentEvent {
        Objects.requireNonNull(gameActionId, "GameActionId is null");
        Objects.requireNonNull(argumentName, "ArgumentName is null");
        Objects.requireNonNull(value, "Value is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameActionArgument(game, this);
    }
}
