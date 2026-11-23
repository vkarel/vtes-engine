package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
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
     * Returns the optional static card identifier associated with this action definition.
     *
     * @return optional static card ID
     */
    default Optional<String> cardId() {
        return Optional.empty();
    }

    /**
     * Returns the optional semantic {@link ActionKind} when this definition represents a minion action.
     *
     * @return optional action kind
     */
    default Optional<ActionKind> actionKind() {
        return Optional.empty();
    }

    /**
     * Returns the innate base stealth granted by this action when declared (e.g., {@code 1} for Hunt).
     *
     * @return base stealth amount, defaulting to {@code 0}
     */
    default int baseStealth() {
        return 0;
    }

    /**
     * Returns the innate base bleed bonus granted by this action when declared
     * (e.g., {@code 1} for Computer Hacking or {@code 2} for Govern the Unaligned).
     *
     * @return base bleed bonus, defaulting to {@code 0}
     */
    default int baseBleed() {
        return 0;
    }

    /**
     * Returns {@code true} if committing this action locks the acting minion.
     * Defaults to {@code true} for {@link GameActionType#ACTION} definitions.
     *
     * @return {@code true} if the acting minion is locked on action commit
     */
    default boolean locksActingMinion() {
        return type() == GameActionType.ACTION;
    }

    /**
     * Determines whether an invocation of this action is directed at another Methuselah.
     *
     * @param game       the current game instance
     * @param actionView the ready game action invocation view
     * @return {@code true} if directed; {@code false} if undirected
     */
    default boolean isDirected(Game game, GameActionView actionView) {
        if (actionKind().map(kind -> kind == ActionKind.BLEED || kind == ActionKind.ENTER_COMBAT).orElse(false)) {
            return true;
        }
        if (game == null || actionView == null) {
            return false;
        }
        Optional<UUID> actorController = actionView.optionalId(Attributes.CONTROLLER);
        Optional<UUID> targetPlayer = actionView.optionalId(Attributes.TARGET_PLAYER);
        if (targetPlayer.isPresent() && !targetPlayer.equals(actorController)) {
            return true;
        }
        for (String targetKey : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            Optional<UUID> targetId = actionView.optionalId(targetKey);
            if (targetId.isPresent()) {
                Optional<UUID> targetController = game.views()
                        .filter(v -> targetId.get().equals(v.id()))
                        .findFirst()
                        .flatMap(v -> v.optionalId(Attributes.CONTROLLER));
                if (targetController.isPresent() && !targetController.equals(actorController)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if this action definition registers an action resolution handler
     * executed upon a successful minion action outcome.
     *
     * @return {@code true} if an action resolver is present
     */
    default boolean hasActionResolver() {
        return false;
    }

    /**
     * Resolves the core effect of a successful minion action represented by {@code action}.
     * Only invoked when the resolved action outcome is {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
     *
     * @param game   the current game instance
     * @param action the ongoing action view being resolved
     */
    default void resolveAction(Game game, ActionView action) {
    }

    /**
     * Returns the action-level attribute effects contributed by this modifier or reaction while attached
     * to an active {@link ActionView}.
     *
     * @return unmodifiable list of action attribute effects
     */
    default List<AttributeEffect> actionAttributeEffects() {
        return List.of();
    }

    /**
     * Returns block-restriction predicates contributed by this modifier or reaction while attached to
     * an active {@link ActionView}.
     *
     * @return unmodifiable list of block-restriction predicates
     */
    default List<BlockRestrictionPredicate> blockRestrictions() {
        return List.of();
    }

    /**
     * Returns deferred outcome-scoped resolution effects contributed by this modifier or reaction.
     *
     * @return unmodifiable list of resolution effects
     */
    default List<ActionResolutionEffect> resolutionEffects() {
        return List.of();
    }

    /**
     * Returns {@code true} if attaching this reaction requires declaring its subject minion as the
     * blocking minion on the active action.
     *
     * @return {@code true} if block declaration is required on attach
     */
    default boolean requiresBlockDeclaration() {
        return false;
    }

    /**
     * Returns {@code true} if this modifier definition is a {@code (limited)} bleed-increasing
     * modifier (at most one such modifier may be played during a single action).
     *
     * @return {@code true} if subject to the limited bleed modifier restriction
     */
    default boolean isLimitedBleed() {
        return false;
    }

    /**
     * Executes immediate side effects when an {@link ActionEffectView} backed by this definition
     * attaches to an active {@link ActionView}.
     *
     * @param game       the current game instance
     * @param action     the host ongoing action view
     * @param effectView the newly attached effect view
     */
    default void onAttach(Game game, ActionView action, ActionEffectView effectView) {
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
