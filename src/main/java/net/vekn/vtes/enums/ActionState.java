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
     * All eligible blockers have declined to block and players exchange final impulse for post-decline
     * modifiers and reactions (such as bleed redirection) prior to resolution.
     */
    BLOCKS_DECLINED,

    /**
     * Political action succeeded unblocked and is currently executing its referendum.
     */
    REFERENDUM,

    /**
     * Action is suspended while combat triggered by a block or an enter-combat action resolves.
     */
    IN_COMBAT,

    /**
     * Action outcome has been decided and awaits resolution event execution.
     */
    RESOLVING,

    /**
     * Action resolution effects have finished and the action has concluded.
     */
    RESOLVED
}
