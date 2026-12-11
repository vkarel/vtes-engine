package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.View;

/**
 * Predicate evaluated live against candidate blocking minions to determine whether an attached
 * modifier or reaction effect forbids them from blocking the active action.
 */
@FunctionalInterface
public interface BlockRestrictionPredicate {

    /**
     * Tests whether the attached effect forbids {@code candidateMinion} from blocking
     * {@code action}.
     *
     * @param game            the current game instance
     * @param action          the active ongoing action view
     * @param effectView      the applied modifier or reaction effect view
     * @param candidateMinion the minion attempting or currently declared to block
     * @return {@code true} if {@code candidateMinion} is forbidden from blocking; {@code false} otherwise
     */
    boolean forbidsBlock(Game game, ActionView action, ActionEffectView effectView, View candidateMinion);
}
