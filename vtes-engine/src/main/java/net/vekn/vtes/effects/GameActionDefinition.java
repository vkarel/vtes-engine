package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

/**
 * Static definition describing the play/invocation lifecycle of a game action,
 * modifier, reaction, card use, or phase action in VTES: eligibility
 * ({@link #isAssignable}, {@link #isUsable}), argument gathering
 * ({@link #arguments()}), and commitment/evaluation ({@link #evaluate}).
 * <p>
 * Ongoing minion-action mechanics and attached-effect lifecycles reside in
 * {@link ActionDefinition} and {@link ActionEffectDefinition}.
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
     * Optional turn phase until which hand replacement is delayed when a card using this
     * definition is played from hand ({@code null} means immediate standard replacement).
     *
     * @return the release {@link Phase}, or {@code null}
     */
    default Phase delayedReplacementUntil() {
        return null;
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
     * Tests whether this action can currently be initiated or used for the specified
     * provider/subject pair in the current game state. Defaults to delegating to
     * {@link #isUsable(Game, View)}.
     *
     * @param game     the current game instance
     * @param provider the provider view supplying or backing this action
     * @param subject  the subject view initiating or affected by the action
     * @return {@code true} if usable right now, {@code false} otherwise
     */
    default boolean isUsable(Game game, View provider, View subject) {
        return isUsable(game, subject);
    }

    /**
     * Tests whether this action is mandatory for the specified subject in the current game state.
     *
     * @param game    the current game instance
     * @param subject the subject view initiating or affected by the action
     * @return {@code true} if mandatory right now, {@code false} otherwise
     */
    default boolean isMandatory(Game game, View subject) {
        return false;
    }

    /**
     * Tests whether this action is mandatory for the specified provider/subject pair in the
     * current game state. Defaults to delegating to {@link #isMandatory(Game, View)}.
     *
     * @param game     the current game instance
     * @param provider the provider view supplying or backing this action
     * @param subject  the subject view initiating or affected by the action
     * @return {@code true} if mandatory right now, {@code false} otherwise
     */
    default boolean isMandatory(Game game, View provider, View subject) {
        return isMandatory(game, subject);
    }

    /**
     * Returns the optional static card identifier associated with this action definition.
     *
     * @return optional static card ID
     */
    default Optional<String> cardId() {
        return Optional.empty();
    }

    /**
     * Returns any variable (X) blood cost chosen or computed for this game action invocation.
     *
     * @param game       the current game instance
     * @param actionView the game action view
     * @return non-negative variable blood cost
     */
    default int variableBloodCost(Game game, GameActionView actionView) {
        return 0;
    }

    /**
     * Returns any variable (X) pool cost chosen or computed for this game action invocation.
     *
     * @param game       the current game instance
     * @param actionView the game action view
     * @return non-negative variable pool cost
     */
    default int variablePoolCost(Game game, GameActionView actionView) {
        return 0;
    }

    /**
     * Evaluates and resolves the consequences of this game action once ready.
     *
     * @param game       the current game instance
     * @param actionView the game action view representing the active invocation
     */
    default void evaluate(Game game, GameActionView actionView) {
    }
}
