package net.vekn.vtes.enums;

/**
 * Persistence lifetime of an effect attached to an active VTES combat.
 */
public enum CombatEffectDuration {
    /**
     * Persists only through the current strike resolution pass.
     */
    STRIKE,

    /**
     * Persists until the end of the current combat round.
     */
    ROUND,

    /**
     * Persists across rounds for the duration of the combat encounter.
     */
    COMBAT,

    /**
     * Persists across combat rounds until its limited charges are consumed (e.g. action-to-combat carryover maneuvers).
     */
    UNTIL_USED
}
