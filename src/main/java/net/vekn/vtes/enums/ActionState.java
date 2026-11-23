package net.vekn.vtes.enums;

/**
 * Lifecycle states of an ongoing minion action represented by {@link net.vekn.vtes.views.ActionView}.
 */
public enum ActionState {
    /**
     * Action has just been created and initialized prior to opening blocker selection.
     */
    DECLARED,

    /**
     * Acting player and current blocking player alternate impulse while blockers may be declared or declined.
     */
    SELECT_BLOCKERS,

    /**
     * A blocking minion has declared a block and players exchange impulse to play stealth, intercept, or advance.
     */
    BLOCK_ATTEMPT,

    /**
     * Action outcome has been decided and awaits resolution event execution.
     */
    RESOLVING,

    /**
     * Action resolution effects have finished and the action has concluded.
     */
    RESOLVED
}
