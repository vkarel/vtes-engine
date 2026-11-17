package net.vekn.vtes.events;

import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;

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

    public void handleGameActionFinalize(Game game, GameActionFinalizeEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        if (actionView.state() == GameActionState.READY) {
            actionView.definition().evaluate(game, actionView);
            actionView.setState(GameActionState.RESOLVED);
        }
        game.removeGameAction(actionView);
    }

    public void handlePassCancelPriority(Game game, PassCancelPriorityEvent event) {
        GameView gameView = game.view();
        if (gameView.currentWindow() != GameWindow.CANCEL_WINDOW) {
            throw new IllegalStateException("Game is not in CANCEL_WINDOW");
        }
        Optional<UUID> currentPriority = gameView.priorityPlayerId();
        if (currentPriority.isPresent() && !currentPriority.get().equals(event.playerId())) {
            throw new IllegalStateException("Player " + event.playerId() + " does not have cancel priority");
        }
        gameView.passCancelPriority();
    }

    public void handleGameInit(Game game, GameInitEvent event) {
        game.reconcile();
        game.view().players().forEach(p -> {
            p.shuffle(p.library());
            p.shuffle(p.crypt());
            p.set(Attributes.VICTORY_POINTS, 0);
            p.set(Attributes.POOL, Constants.STARTING_POOL);
            p.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);
            p.set(Attributes.MASTER_ACTIONS, 1);
            game.queue().push(Events.drawToHandsize(p.id()));
        });
        game.reconcile();
    }
}
