package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Optional;
import java.util.Set;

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
     * Optional human-readable summary of what this game action does.
     *
     * @return action description, or {@code null} if none
     */
    default String description() {
        return null;
    }

    /**
     * Optional human-readable summary of what this game action does in the context of
     * {@code game} and {@code subject} (for example, displaying a context-dependent effect
     * summary when a dynamic description supplier is configured). Defaults to {@link #description()}.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the subject view, may be {@code null}
     * @return contextual action description, or {@code null} if none
     */
    default String description(Game game, View subject) {
        return description();
    }

    /**
     * Optional structured localization descriptor for {@link #description(Game, View)}.
     * Defaults to wrapping a non-blank {@link #description(Game, View)} with key
     * {@code "actionDesc.byAction." + id()}.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the subject view, may be {@code null}
     * @return localized text descriptor, or {@code null} if none
     */
    default ClientLocalizedText localizedDescription(Game game, View subject) {
        String desc = description(game, subject);
        if (desc == null || desc.isBlank()) {
            return null;
        }
        return ClientLocalizedText.of("actionDesc.byAction." + id(), desc);
    }

    /**
     * Ordered list of 3-letter discipline codes required for this mode
     * (lowercase for inferior, uppercase for superior, e.g. {@code ["ani"]} or {@code ["DOM"]}).
     *
     * @return unmodifiable list of required discipline codes (empty when disciplineless)
     */
    default List<String> requiredDisciplines() {
        return List.of();
    }

    /**
     * Returns {@code "superior"} if any required discipline is superior (uppercase),
     * {@code "inferior"} if required disciplines are present and all inferior, or {@code null}
     * when no discipline is required.
     *
     * @return effect level indicator, or {@code null}
     */
    default String effectLevel() {
        List<String> discs = requiredDisciplines();
        if (discs == null || discs.isEmpty()) {
            return null;
        }
        for (String d : discs) {
            if (d != null && d.equals(d.toUpperCase(java.util.Locale.ROOT))
                    && !d.equals(d.toLowerCase(java.util.Locale.ROOT))) {
                return "superior";
            }
        }
        return "inferior";
    }

    /**
     * Returns a human-readable label combining {@link #name()} and {@link #requiredDisciplines()}
     * when discipline requirements exist and are not already embedded in {@link #name()}.
     *
     * @return human-readable display label
     */
    default String displayLabel() {
        String base = name();
        List<String> discs = requiredDisciplines();
        if (discs == null || discs.isEmpty() || (base != null && base.contains("["))) {
            return base;
        }
        String suffix = discs.stream()
                .map(d -> "[" + d + "]")
                .collect(java.util.stream.Collectors.joining());
        return base + " " + suffix;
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
     * Returns whether a {@link DrawActionRole#REPLACEMENT} action is mandatory ({@code true})
     * or optional ({@code false}). Mandatory replacements take precedence over optional ones
     * and execute without offering standard library draw as an alternative.
     *
     * @return {@code true} if mandatory (default), {@code false} if optional
     */
    default boolean drawReplacementMandatory() {
        return true;
    }

    /**
     * Returns whether a single optional {@link DrawActionRole#REPLACEMENT} action natively allows
     * declining inside its own argument prompt (for example, choosing 0 cards from a cache) so
     * the pipeline can open it directly without an extra choice step when it is the sole option.
     *
     * @return {@code true} if the action handles decline via its own argument prompt
     */
    default boolean drawReplacementSelfDeclinable() {
        return false;
    }

    /**
     * Returns the set of {@link DrawCause} values intercepted by this draw action.
     * Defaults to {@link DrawCause#DEFAULT_REPLACEMENT_CAUSES} for replacement draws.
     *
     * @return non-null immutable set of applicable {@link DrawCause} values
     */
    default Set<DrawCause> drawCauses() {
        return DrawCause.DEFAULT_REPLACEMENT_CAUSES;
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
     * Optional condition key until which hand replacement is delayed when a card using this
     * definition is played from hand (e.g., {@code "WHILE_IN_PLAY"}, {@code "DIABLERIE"},
     * {@code "TORPOR_TO_READY"}, {@code "OUST"}, {@code "PREY_OUST"}, {@code "TITLED_TO_TORPOR"},
     * {@code "HUNT"}, {@code "LIAISON"}), or {@code null} when not conditionally delayed.
     *
     * @return the release condition key, or {@code null}
     */
    default String delayedReplacementCondition() {
        return null;
    }

    /**
     * Returns {@code true} if hand replacement for a card played with this definition is delayed
     * until after the current minion action ends (e.g. {@code Baseball Bat}).
     *
     * @return {@code true} when replacement is delayed until after the action
     */
    default boolean delayReplacementAfterAction() {
        return false;
    }

    /**
     * Returns {@code true} if this {@link GameActionType#USE} ability is intended to be played
     * during {@link net.vekn.vtes.enums.ActionState#POST_ACTION}, causing the engine to open the
     * post-action window when usable.
     *
     * @return {@code true} when this use ability should open the post-action window
     */
    default boolean isPostActionUse() {
        return false;
    }

    /**
     * Returns {@code true} if this {@link GameActionType#USE} ability is usable in the
     * pre-strike-resolution window after both strikes are declared and before strikes resolve
     * (e.g., aggravated hand strike activations per {@code [RTR 19960112]}).
     *
     * @return {@code true} when this use ability should open the pre-strike-resolution window
     */
    default boolean isPreStrikeResolutionUse() {
        return false;
    }

    /**
     * Returns {@code true} if this {@link GameActionType#USE} ability is an alternate cost-payment
     * sub-action intended to be offered during {@link net.vekn.vtes.enums.GameWindow#PAY_COST}
     * (e.g., {@code The Line}, {@code Ravnos Cache}, {@code Kali}, {@code Zelios}, {@code Nergal},
     * {@code Alan Sovereign (ADV)}).
     *
     * @return {@code true} when this use ability is an explicit {@code PAY_COST} payment option
     */
    default boolean isUsableInPayCost() {
        return false;
    }

    /**
     * Returns {@code true} if this provided {@link GameActionType#USE} ability should still be
     * assigned to eligible {@link net.vekn.vtes.enums.EntityType#PLAYER} targets even when its
     * provider entity is out of play or contested (e.g., {@code Qufur am-Heru} in ash heap or
     * {@code Porphyrion} entering play into a contest per {@code [LSJ 20080526]}).
     *
     * @return {@code true} when out-of-play/contested providers still expose this action to players
     */
    default boolean allowOutOfPlayProvider() {
        return false;
    }

    /**
     * Returns {@code true} if hand replacement for a card played with this definition is delayed
     * until after the current combat ends (e.g. {@code Roll}, {@code Fake Out}).
     *
     * @return {@code true} when replacement is delayed until after combat
     */
    default boolean delayReplacementAfterCombat() {
        return false;
    }

    /**
     * Returns {@code true} if hand replacement for a card played with this definition is delayed
     * until after the current turn ends (e.g. {@code Sonar}).
     *
     * @return {@code true} when replacement is delayed until after the current turn
     */
    default boolean delayReplacementUntilEndOfTurn() {
        return false;
    }

    /**
     * Returns {@code true} if this definition is explicitly configured as an out-of-turn action
     * (e.g., an out-of-turn Master card such as {@code Sudden Reversal} or {@code Wash}).
     *
     * @return {@code true} when marked out-of-turn
     */
    default boolean isOutOfTurn() {
        return false;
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
     * Returns the optional {@link CombatEffectDefinition} attached when this combat
     * game action executes, if any.
     *
     * @return optional combat effect definition
     */
    default Optional<CombatEffectDefinition> combatEffectDefinition() {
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
     * Returns any signed blood cost adjustment intrinsic to this specific action mode
     * (e.g., {@code -1} when a superior discipline mode states "this card costs 1 fewer blood",
     * such as {@code Hay Ride [SAN]}).
     *
     * @return signed blood cost delta (defaults to {@code 0})
     */
    default int bloodCostDelta() {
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
