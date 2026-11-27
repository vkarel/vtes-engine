package net.vekn.vtes.enums;

/**
 * Sequential phases that comprise a player's turn in Vampire: The Eternal Struggle.
 */
public enum Phase {
    /**
     * Unlock phase: all unlocked cards unlock and beginning-of-turn effects occur.
     */
    UNLOCK,

    /**
     * Master phase: the active player plays master cards or uses master phase actions.
     */
    MASTER,

    /**
     * Minion phase: the active player declares actions with their ready minions.
     */
    MINION,

    /**
     * Influence phase: the active player transfers pool to uncontrolled crypt cards.
     */
    INFLUENCE,

    /**
     * Discard phase: the active player may discard one card and end their turn.
     */
    DISCARD
}

