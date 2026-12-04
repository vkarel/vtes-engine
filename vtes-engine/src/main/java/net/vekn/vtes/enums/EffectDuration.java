package net.vekn.vtes.enums;

/**
 * Persistence lifetime of a timed restriction or temporary effect applied to a minion.
 */
public enum EffectDuration {
    /**
     * Expires when the current minion action ends.
     */
    END_OF_ACTION,

    /**
     * Expires when the current combat ends.
     */
    END_OF_COMBAT,

    /**
     * Expires at the end of the current turn / start of the next turn's unlock phase.
     */
    END_OF_TURN,

    /**
     * Expires at the start of the applying (source) Methuselah's next unlock phase.
     */
    UNTIL_SOURCE_NEXT_UNLOCK,

    /**
     * Expires at the start of the affected minion's controller's next unlock phase.
     */
    UNTIL_TARGET_NEXT_UNLOCK,

    /**
     * Persists indefinitely until explicitly removed (e.g., when the source card leaves play).
     */
    PERMANENT
}
