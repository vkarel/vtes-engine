package net.vekn.vtes.enums;

import java.util.Objects;

/**
 * Timing filter specifying which {@link ActionOutcome}s trigger a deferred action resolution effect.
 */
public enum ActionResolutionTiming {
    /**
     * Executes only when the action outcome is {@link ActionOutcome#SUCCESSFUL}.
     */
    ON_SUCCESS,

    /**
     * Executes when the action fails to succeed, covering both {@link ActionOutcome#BLOCKED}
     * and unblocked {@link ActionOutcome#FAILED}.
     */
    ON_FAILURE,

    /**
     * Executes only when the action outcome is {@link ActionOutcome#BLOCKED}.
     */
    ON_BLOCKED,

    /**
     * Executes only when the action fails without being blocked ({@link ActionOutcome#FAILED}).
     */
    ON_FAILED_UNBLOCKED,

    /**
     * Executes regardless of whether the action outcome is {@link ActionOutcome#SUCCESSFUL},
     * {@link ActionOutcome#BLOCKED}, or {@link ActionOutcome#FAILED}.
     */
    ALWAYS;

    /**
     * Tests whether this timing matches the given {@link ActionOutcome}.
     *
     * @param outcome the resolved action outcome, must not be null
     * @return {@code true} if effects registered with this timing should execute
     * @throws NullPointerException if {@code outcome} is null
     */
    public boolean matches(ActionOutcome outcome) {
        Objects.requireNonNull(outcome, "ActionOutcome is null");
        return switch (this) {
            case ON_SUCCESS -> outcome == ActionOutcome.SUCCESSFUL;
            case ON_FAILURE -> outcome == ActionOutcome.BLOCKED || outcome == ActionOutcome.FAILED;
            case ON_BLOCKED -> outcome == ActionOutcome.BLOCKED;
            case ON_FAILED_UNBLOCKED -> outcome == ActionOutcome.FAILED;
            case ALWAYS -> true;
        };
    }
}
