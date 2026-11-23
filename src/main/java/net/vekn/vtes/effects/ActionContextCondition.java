package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;

/**
 * Conditional predicate evaluated dynamically against a live {@link ActionView} context
 * (for example, granting a bonus against a target Methuselah matching a condition).
 */
@FunctionalInterface
public interface ActionContextCondition {

    /**
     * Tests whether the condition holds for the given active action and attached effect.
     *
     * @param game       the current game instance
     * @param action     the active ongoing action view
     * @param effectView the applied modifier or reaction effect view
     * @return {@code true} if the condition is satisfied; {@code false} otherwise
     */
    boolean test(Game game, ActionView action, ActionEffectView effectView);
}
