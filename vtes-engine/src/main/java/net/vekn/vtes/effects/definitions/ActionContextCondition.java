package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Conditional predicate evaluated dynamically against a live {@link ActionView} context
 * (for example, granting a bonus against a target Methuselah matching a condition).
 */
@FunctionalInterface
public interface ActionContextCondition {

    /**
     * Tests whether the condition holds for the given active action and attached effect.
     *
     * @param game       the current game instance
     * @param action     the active ongoing action view
     * @param effectView the applied modifier or reaction effect view
     * @return {@code true} if the condition is satisfied; {@code false} otherwise
     */
    boolean test(Game game, ActionView action, ActionEffectView effectView);

    /**
     * Returns a composed condition representing a short-circuit logical AND of this condition
     * and {@code other}.
     *
     * @param other the second condition to evaluate, must not be null
     * @return composed action context condition
     * @throws NullPointerException if {@code other} is null
     */
    default ActionContextCondition and(ActionContextCondition other) {
        Objects.requireNonNull(other, "other is null");
        return (game, action, effectView) -> this.test(game, action, effectView)
                && other.test(game, action, effectView);
    }

    /**
     * Returns a condition requiring the host {@link ActionView} to currently have a blocking minion.
     *
     * @return blocking-minion presence condition
     */
    static ActionContextCondition hasBlockingMinion() {
        return (game, action, effectView) -> action != null
                && action.optionalId(Attributes.BLOCKING_MINION).isPresent();
    }

    /**
     * Returns a condition scoping an effect to an active block attempt and matching
     * blocking minion on {@link ActionView}. Requires an active blocking minion, a positive
     * matching {@link Attributes#BLOCK_ATTEMPT} counter, and a recipient matching the
     * blocking minion (resolving {@link Attributes#TARGET_MINION} if present, otherwise
     * falling back to {@link ActionEffectView#subjectId()}).
     *
     * @return current block-attempt and blocker matching condition
     */
    static ActionContextCondition matchesCurrentBlockAttempt() {
        return (game, action, effectView) -> {
            if (action == null || effectView == null) {
                return false;
            }
            Optional<UUID> blockingMinionId = action.optionalId(Attributes.BLOCKING_MINION);
            if (blockingMinionId.isEmpty()) {
                return false;
            }
            if (!effectView.optionalBoolean(Attributes.PERSISTENT_ACTION_INTERCEPT, false)) {
                int currentAttempt = action.optionalInteger(Attributes.BLOCK_ATTEMPT, 0);
                if (currentAttempt <= 0 || effectView.blockAttempt() != currentAttempt) {
                    return false;
                }
            }
            Optional<UUID> recipient = effectView.optionalId(Attributes.TARGET_MINION)
                    .or(effectView::subjectId);
            return recipient.isEmpty() || recipient.equals(blockingMinionId);
        };
    }
}
