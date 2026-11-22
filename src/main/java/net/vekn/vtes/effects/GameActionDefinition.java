package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.DrawActionRole;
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
     * Specifies how this action participates in automatic draw-to-hand-size resolution.
     * Defaults to {@link DrawActionRole#NONE}.
     *
     * @return the draw action role
     */
    default DrawActionRole drawRole() {
        return DrawActionRole.NONE;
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
     * Tests whether this action can be assigned to the specified subject view
     * (i.e., whether the subject is structurally eligible to possess or perform
     * this action now or eventually).
     *
     * @param game    the current game instance
     * @param subject the subject view to potentially assign this action to
     * @return {@code true} if assignable, {@code false} otherwise
     */
    default boolean isAssignable(Game game, View subject) {
        return true;
    }

    /**
     * Tests whether this action can currently be initiated or used by the
     * specified subject in the current game state.
     *
     * @param game    the current game instance
     * @param subject the subject view initiating or affected by the action
     * @return {@code true} if usable right now, {@code false} otherwise
     */
    default boolean isUsable(Game game, View subject) {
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
