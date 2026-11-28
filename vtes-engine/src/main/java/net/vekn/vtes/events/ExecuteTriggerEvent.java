package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.triggers.TriggerContext;

/**
 * Event representing the asynchronous execution of a specific matched trigger instance.
 * Prior to executing, the handler re-validates that the trigger is still registered and that
 * its live condition still holds.
 *
 * @param triggerId UUID of the registered trigger to execute, must not be null
 * @param context   the firing point context that matched this trigger, must not be null
 */
public record ExecuteTriggerEvent(UUID triggerId, TriggerContext context) implements GameEvent {

    /**
     * Validates mandatory execute-trigger event fields.
     */
    public ExecuteTriggerEvent {
        Objects.requireNonNull(triggerId, "Trigger ID is null");
        Objects.requireNonNull(context, "TriggerContext is null");
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleExecuteTrigger(game, this);
    }
}
