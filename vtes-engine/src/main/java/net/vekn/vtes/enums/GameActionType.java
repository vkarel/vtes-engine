package net.vekn.vtes.enums;

/**
 * Classification of game actions and card execution types in VTES.
 */
public enum GameActionType {
    /**
     * Standard minion action.
     */
    ACTION,

    /**
     * Action modifier card or effect modifying an in-flight action.
     */
    MODIFIER,

    /**
     * Reaction card or effect played in response to an action or attempt.
     */
    REACTION,

    /**
     * Combat card or effect used during combat rounds.
     */
    COMBAT,

    /**
     * Master phase card or effect.
     */
    MASTER,

    /**
     * Event card or trigger.
     */
    EVENT,

    /**
     * Standard activated ability or usage of an existing card/permanent.
     */
    USE,

    /**
     * Internal terms-gathering game action for a political referendum (skips cancel window).
     */
    REFERENDUM,

    /**
     * Internal cost-payment game action (skips cancel window).
     */
    PAY_COST
}

