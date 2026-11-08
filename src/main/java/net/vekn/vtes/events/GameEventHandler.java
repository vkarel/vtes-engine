package net.vekn.vtes.events;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.views.Attributes;

public class GameEventHandler {
    private final Game game;

    public GameEventHandler(Game game) {
        this.game = game;
    }

    public Game game() {
        return game;
    }

    public void handleDrawToHandSize(Game game, DrawToHandSizeEvent event) {
        throw new UnsupportedOperationException("Unimplemented method 'handleDrawToHandSize'");
    }

    public void handleGameActionArgument(Game game, GameActionArgumentEvent event) {
    }

    public void handleGameInit(Game game, GameInitEvent event) {
        // init players
        game.view().getPlayers().forEach(p -> {
            // shuffle crypt and library
            p.shuffle(p.library());
            p.shuffle(p.crypt());
            // set initials
            p.set(Attributes.POOL, Constants.STARTING_POOL);
            p.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);
            p.set(Attributes.MASTER_ACTIONS, 1);
            // Draw to handsize
            game.queue().push(Events.drawToHandsize(p.id()));
        });
    }
}
