package net.vekn.vtes.events;

import java.util.Objects;

import net.vekn.vtes.Game;
import net.vekn.vtes.triggers.TriggerContext;

/**
 * Event representing a trigger firing point that matches active triggers in VTES simultaneous
 * turn order and schedules their execution at the front of the event queue.
 *
 * @param context the trigger firing point context, must not be null
 */
public record TriggerEvent(TriggerContext context) implements GameEvent {

    /**
     * Validates mandatory trigger event fields.
     */
    public TriggerEvent {
        Objects.requireNonNull(context, "TriggerContext is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleTrigger(game, this);
    }
}
