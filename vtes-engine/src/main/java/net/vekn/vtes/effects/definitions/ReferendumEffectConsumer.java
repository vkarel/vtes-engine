package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Functional callback executed when a referendum resolves during an active political action
 * ({@link ActionEffectDefinition#referendumResolvedEffects()}).
 */
@FunctionalInterface
public interface ReferendumEffectConsumer {

    /**
     * Applies this effect upon resolution of {@code referendum}.
     *
     * @param game       the current game instance
     * @param referendum the resolved referendum view
     * @param effectView the attached modifier or reaction effect view owning this callback
     */
    void accept(Game game, ReferendumView referendum, ActionEffectView effectView);
}
