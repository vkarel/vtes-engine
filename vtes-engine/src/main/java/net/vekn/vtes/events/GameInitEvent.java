package net.vekn.vtes.events;

import net.vekn.vtes.Game;

/**
 * Event representing the initialization of a game.
 */
public class GameInitEvent implements GameEvent {

    /**
     * Constructs a new game initialization event.
     */
    public GameInitEvent() {
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleGameInit(game, this);
    }
}
