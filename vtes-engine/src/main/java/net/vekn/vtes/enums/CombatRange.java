package net.vekn.vtes.enums;

/**
 * Engagement distance between combatants during a round of VTES combat.
 */
public enum CombatRange {
    /**
     * Close range (the default distance at the start of every combat round).
     */
    CLOSE,

    /**
     * Long range established via a maneuver effect.
     */
    LONG;

    /**
     * Returns the opposite range when applying a maneuver transition.
     *
     * @return {@link #LONG} if currently {@link #CLOSE}, or {@link #CLOSE} if currently {@link #LONG}
     */
    public CombatRange opposite() {
        return this == CLOSE ? LONG : CLOSE;
    }
}
