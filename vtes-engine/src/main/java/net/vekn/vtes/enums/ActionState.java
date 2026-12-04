package net.vekn.vtes.enums;

/**
 * Lifecycle states of an ongoing minion action represented by {@link net.vekn.vtes.views.ActionView}.
 */
public enum ActionState {
    /**
     * Action has just been created and initialized prior to opening announcement-window modifiers.
     */
    DECLARED,

    /**
     * Action has just been announced; acting player holds impulse and may play announcement-window
     * modifiers (such as Seduction) or normal modifiers before blocker selection begins.
     */
    AS_THE_ACTION_IS_ANNOUNCED,

    /**
     * Acting player has played a normal action modifier and continues holding impulse for further
     * normal modifiers (announcement-only modifiers are no longer playable) until passing impulse
     * into blocker selection.
     */
    MODIFY_ACTION,

    /**
     * Acting player and current blocking player alternate impulse while blockers may be declared or declined.
     */
    SELECT_BLOCKERS,

    /**
     * A blocking minion has declared a block and players exchange impulse to play stealth, intercept, or advance.
     */
    BLOCK_ATTEMPT,

    /**
     * Acting player has declared the action blocked; players may still play eligible modifiers or reactions
     * (including blocked-window reactions such as Obedience) before combat begins, but cannot withdraw from
     * blocking or gain additional stealth or intercept.
     */
    ACTION_BLOCKED,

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
     * Blocked action has finished combat and awaits optional post-block unlock reactions (such as
     * Cats' Guidance) from the blocking player before concluding.
     */
    POST_BLOCK,

    /**
     * Successful action has resolved its primary effect and awaits optional post-action
     * modifiers (such as Shadow Cast or Shadow Cloak) from the acting player before cleanup.
     */
    POST_ACTION,

    /**
     * Action outcome has been decided and awaits resolution event execution.
     */
    RESOLVING,

    /**
     * Action resolution effects have finished and the action has concluded.
     */
    RESOLVED
}
