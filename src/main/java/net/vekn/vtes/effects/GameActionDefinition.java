package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

/**
 * Definition describing the characteristics, arguments, applicability, and execution
 * logic of a game action or effect in VTES.
 */
public interface GameActionDefinition {

    /**
     * The unique identifier of this game action definition.
     *
     * @return the action identifier
     */
    String id();

    /**
     * The human-readable name of this game action. Defaults to {@link #id()}.
     *
     * @return the action name
     */
    default String name() {
        return id();
    }

    /**
     * The classification or category of this game action. Defaults to {@link GameActionType#ACTION}.
     *
     * @return the action type
     */
    default GameActionType type() {
        return GameActionType.ACTION;
    }

    /**
     * The arguments or parameters required by this game action.
     *
     * @return an unmodifiable list of action arguments
     */
    default List<GameActionArgument> arguments() {
        return List.of();
    }

    /**
     * Tests whether this action can be initiated or performed by/on the specified subject.
     *
     * @param game    the current game instance
     * @param subject the subject view initiating or affected by the action
     * @return {@code true} if applicable, {@code false} otherwise
     */
    default boolean isApplicable(Game game, View subject) {
        return true;
    }

    /**
     * Evaluates and resolves the consequences of this game action.
     *
     * @param game       the current game instance
     * @param actionView the game action view representing the active invocation
     */
    default void evaluate(Game game, GameActionView actionView) {
    }
}
