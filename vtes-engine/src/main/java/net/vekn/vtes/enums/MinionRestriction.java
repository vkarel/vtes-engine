package net.vekn.vtes.enums;

/**
 * Behavioral restriction applied to a minion by a card or game effect.
 */
public enum MinionRestriction {
    /**
     * Minion cannot attempt to block actions.
     */
    CANNOT_BLOCK,

    /**
     * Minion cannot play reaction cards.
     */
    CANNOT_PLAY_REACTION_CARDS,

    /**
     * Minion cannot cast votes or ballots in referendums.
     */
    CANNOT_CAST_VOTES_OR_BALLOTS,

    /**
     * Minion cannot take actions for the duration of this restriction.
     */
    CANNOT_ACT,

    /**
     * Minion cannot play cards (from hand or as if from hand) for the duration of this restriction.
     */
    CANNOT_PLAY_CARDS
}
