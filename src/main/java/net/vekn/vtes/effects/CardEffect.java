package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.GameActionView;

/**
 * Represents an effect associated with a card or action invocation.
 */
public interface CardEffect {

    /**
     * Unique identifier for this card effect.
     *
     * @return the effect identifier
     */
    String id();

    /**
     * Checks whether this effect is applicable to the current game action.
     *
     * @param game       the current game instance
     * @param actionView the game action view
     * @return {@code true} if applicable, {@code false} otherwise
     */
    default boolean isApplicable(Game game, GameActionView actionView) {
        return true;
    }

    /**
     * Evaluates the effect, computing modifiers or preparing parameters before application.
     *
     * @param game       the current game instance
     * @param actionView the game action view
     */
    default void evaluate(Game game, GameActionView actionView) {
    }

    /**
     * Applies the effect changes to the game and/or game action.
     *
     * @param game       the current game instance
     * @param actionView the game action view
     */
    default void apply(Game game, GameActionView actionView) {
    }
}
