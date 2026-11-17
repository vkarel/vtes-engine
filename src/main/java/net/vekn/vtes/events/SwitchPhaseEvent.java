package net.vekn.vtes.events;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Phase;

/**
 * Event representing a transition of the game turn phase.
 * If {@code phase} is specified, transitions to that target phase;
 * otherwise advances the game to the next phase in the standard turn order.
 *
 * @param phase the target turn phase, or {@code null} to advance to the next phase
 */
public record SwitchPhaseEvent(Phase phase) implements GameEvent {

    /**
     * Constructs a switch phase event to advance to the next phase in the standard turn order.
     */
    public SwitchPhaseEvent() {
        this(null);
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleSwitchPhase(game, this);
    }
}

