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

/**
 * Event handler responsible for dispatching and executing logic associated with
 * internal game events.
 */
public class GameEventHandler {
    private final Game game;

    /**
     * Constructs a new game event handler for the given game.
     *
     * @param game the game instance
     */
    public GameEventHandler(Game game) {
        this.game = game;
    }

    /**
     * Returns the game instance associated with this handler.
     *
     * @return the game
     */
    public Game game() {
        return game;
    }

    /**
     * Handles a request for a player to draw cards up to their hand size.
     *
     * @param game the game instance
     * @param event the draw to hand size event
     */
    public void handleDrawToHandSize(Game game, DrawToHandSizeEvent event) {
        throw new UnsupportedOperationException("Unimplemented method 'handleDrawToHandSize'");
    }

    /**
     * Handles setting an argument value on a game action.
     *
     * @param game the game instance
     * @param event the game action argument event
     */
    public void handleGameActionArgument(Game game, GameActionArgumentEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        actionView.handleArgument(event.argumentName(), event.value());
    }

    /**
     * Handles finalizing a game action. If the action is in the {@link GameActionState#READY} state,
     * evaluates its definition and transitions it to {@link GameActionState#RESOLVED}.
     * Cleans up the action from the game stack and entity repository in all cases.
     *
     * @param game the game instance
     * @param event the game action finalize event
     */
    public void handleGameActionFinalize(Game game, GameActionFinalizeEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        if (actionView.state() == GameActionState.READY) {
            actionView.definition().evaluate(game, actionView);
            actionView.setState(GameActionState.RESOLVED);
        }
        game.removeGameAction(actionView);
    }

    /**
     * Handles advancing cancel priority when a player passes their opportunity to play a cancel reaction.
     *
     * @param game the game instance
     * @param event the pass cancel priority event
     * @throws IllegalStateException if the game is not currently in a cancel window or if the player does not have priority
     */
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

    /**
     * Handles initializing a game by shuffling libraries and crypts, setting starting pool,
     * initial hand size, victory points, master actions, drawing initial uncontrolled crypt cards,
     * and queuing initial draws.
     *
     * @param game the game instance
     * @param event the game initialization event
     */
    public void handleGameInit(Game game, GameInitEvent event) {
        game.reconcile();
        game.view().players().forEach(p -> {
            p.shuffle(p.library());
            p.shuffle(p.crypt());
            p.set(Attributes.VICTORY_POINTS, 0);
            p.set(Attributes.POOL, Constants.STARTING_POOL);
            p.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);
            p.set(Attributes.MASTER_ACTIONS, 1);
            p.drawCryptCards(Constants.STARTING_UNCONTROLLED_SIZE);
            game.queue().push(Events.drawToHandsize(p.id()));
        });
        game.reconcile();
    }

    /**
     * Handles switching the game turn phase. If a target phase is specified, switches to that phase;
     * otherwise advances the game to the next phase in the standard turn order.
     *
     * @param game the game instance
     * @param event the switch phase event
     */
    public void handleSwitchPhase(Game game, SwitchPhaseEvent event) {
        GameView gameView = game.view();
        if (event.phase() != null) {
            gameView.setPhase(event.phase());
        } else {
            gameView.nextPhase();
        }
    }

    /**
     * Handles the end of a player's turn, advancing to the next player's turn.
     *
     * @param game the game instance
     * @param event the end of turn event
     */
    public void handleEndOfTurn(Game game, EndOfTurnEvent event) {
        game.view().nextTurn();
    }
}
