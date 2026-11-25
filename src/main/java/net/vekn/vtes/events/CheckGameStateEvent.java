package net.vekn.vtes.events;

import net.vekn.vtes.Game;

/**
 * Internal event triggered asynchronously after card/action resolution or permanent removal
 * to enforce state-based rules: ousting players whose pool has reached {@code 0} or less in
 * turn order and invalidating or advancing active minion action participants that have left play.
 */
public record CheckGameStateEvent() implements GameEvent {

    /**
     * Dispatches this event to {@link GameEventHandler#handleCheckGameState(Game, CheckGameStateEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleCheckGameState(game, this);
    }
}
