package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;

/**
 * Functional callback invoked when an attached {@link ActionEffectView} attaches to an
 * {@link ActionView} or triggers at action resolution time.
 */
@FunctionalInterface
public interface ActionEffectConsumer {

    /**
     * Executes the effect against the game, ongoing action, and applied effect view.
     *
     * @param game       the current game instance
     * @param action     the active ongoing action view
     * @param effectView the applied modifier or reaction effect view
     */
    void accept(Game game, ActionView action, ActionEffectView effectView);
}
