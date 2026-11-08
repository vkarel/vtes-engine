package net.vekn.vtes.events;

import net.vekn.vtes.Game;

public class GameInitEvent implements GameEvent {

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameInit(game, this);
    }
}
