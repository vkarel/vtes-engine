package net.vekn.vtes.events;

import net.vekn.vtes.Game;

/**
 * General representation of game events in the VTES engine.
 */
public interface GameEvent {
    void handle(Game game, GameEventHandler handler);
}
