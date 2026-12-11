package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.View;

/**
 * Predicate evaluated against an active {@link ActionView} and a candidate blocking minion
 * to determine whether the minion's innate card text permits attempting a cross-table block
 * outside normal prey, predator, or target restrictions.
 */
@FunctionalInterface
public interface CrossTableBlockPredicate {

    /**
     * Tests whether {@code candidateMinion} is permitted to attempt a cross-table block against
     * the ongoing {@code action}.
     *
     * @param game            the current game instance
     * @param action          the active minion action view
     * @param candidateMinion the candidate blocking minion view
     * @return {@code true} if cross-table blocking is permitted for {@code candidateMinion}
     */
    boolean allowsCrossTableBlock(Game game, ActionView action, View candidateMinion);
}
