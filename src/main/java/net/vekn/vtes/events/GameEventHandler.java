package net.vekn.vtes.events;

import net.vekn.vtes.Game;

public class GameEventHandler {
    private final Game game;

    public GameEventHandler(Game game) {
        this.game = game;
    }

    public Game game() {
        return game;
    }

    public void handleDrawToHandSize(DrawToHandSizeEvent event) {
        throw new UnsupportedOperationException("Unimplemented method 'handleDrawToHandSize'");
    }

    public void handleGameActionArgument(GameActionArgumentEvent event) {
    }
}
