package net.vekn.vtes.events;

import net.vekn.vtes.Game;

/**
 * General representation of game events in the VTES engine.
 * Events are placed on the {@link GameEventQueue} and processed sequentially by a {@link GameEventHandler}.
 */
public interface GameEvent {
    /**
     * Dispatches this event to the appropriate handler method on the specified {@link GameEventHandler}.
     *
     * @param game    the game instance in which the event is being processed
     * @param handler the event handler receiving the event
     */
    void handle(Game game, GameEventHandler handler);
}
