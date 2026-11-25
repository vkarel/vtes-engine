package net.vekn.vtes.enums;

/**
 * Final outcome classification of a referendum.
 */
public enum ReferendumOutcome {
    /**
     * Referendum received strictly more votes in favor than against.
     */
    PASSED,

    /**
     * Referendum tied or received more votes against than in favor.
     */
    FAILED,

    /**
     * Referendum was cancelled before tallying (e.g. via Delaying Tactics).
     */
    CANCELLED
}
