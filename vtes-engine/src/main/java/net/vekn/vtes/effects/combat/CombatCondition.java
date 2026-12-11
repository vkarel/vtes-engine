package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

/**
 * Contextual predicate evaluated against an ongoing combat, a combatant minion, and a source
 * entity (e.g. weapon, retainer, card, or combat effect view) to determine whether a combat
 * capability is currently usable.
 */
@FunctionalInterface
public interface CombatCondition {

    /**
     * Tests whether the condition holds for {@code minion} and {@code source} within {@code combat}.
     *
     * @param game   the current game instance
     * @param combat the ongoing combat view
     * @param minion the combatant minion being evaluated
     * @param source the backing source view (card, weapon, or combat effect), may be {@code null} for innate grants
     * @return {@code true} if the condition is satisfied; {@code false} otherwise
     */
    boolean test(Game game, View combat, View minion, View source);

    /**
     * Returns an unconditional predicate that always evaluates to {@code true}.
     *
     * @return an always-true {@link CombatCondition}
     */
    static CombatCondition always() {
        return (game, combat, minion, source) -> true;
    }
}
