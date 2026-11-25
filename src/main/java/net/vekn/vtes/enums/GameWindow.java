package net.vekn.vtes.enums;

/**
 * Enumeration of opportunity and priority windows where players may initiate actions,
 * play modifiers, or respond with reactions.
 */
public enum GameWindow {
    /**
     * Window during the unlock phase.
     */
    UNLOCK_PHASE,

    /**
     * Window during the master phase to play master cards or use master phase actions.
     */
    MASTER_PHASE,

    /**
     * Window during the minion phase when the active player can declare a minion action.
     */
    MINION_PHASE_ACTION,

    /**
     * Window immediately after an action is declared before resolution.
     */
    ACTION_DECLARATION,

    /**
     * Window for defending or other reacting players to play reactions or attempt blocks.
     */
    REACTION_WINDOW,

    /**
     * Window within a round of combat.
     */
    COMBAT_ROUND,

    /**
     * Window during the influence phase to transfer blood or play cards.
     */
    INFLUENCE_PHASE,

    /**
     * Window during the discard phase to discard a card from hand.
     */
    DISCARD_PHASE,

    /**
     * Window allowing players to play cancellation effects (e.g. Direct Intervention).
     */
    CANCEL_WINDOW,

    /**
     * Window during which the calling Methuselah declares referendum terms.
     */
    REFERENDUM_TERMS,

    /**
     * Window during a referendum after terms are chosen and before votes or ballots may be cast.
     */
    REFERENDUM_PRE_POLLING,

    /**
     * Window during the polling step of a referendum when votes, ballots, and polling cards are played.
     */
    REFERENDUM_POLLING,

    /**
     * Window after referendum tallying and resolution for post-referendum effects (e.g. Voter Captivation).
     */
    REFERENDUM_POST
}
