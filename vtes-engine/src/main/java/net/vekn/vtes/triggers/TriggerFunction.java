package net.vekn.vtes.triggers;

import net.vekn.vtes.Game;

/**
 * Functional callback executed when a registered {@link Trigger} matches a {@link TriggerContext}.
 */
@FunctionalInterface
public interface TriggerFunction {

    /**
     * Executes the trigger effect within {@code game}.
     *
     * @param game    the active game instance
     * @param trigger the trigger instance being executed
     * @param context the firing point context that matched this trigger
     */
    void execute(Game game, Trigger trigger, TriggerContext context);
}
