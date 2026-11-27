package net.vekn.vtes.enums;

/**
 * Usage frequency limit governing non-card combat grants such as equipment abilities or action carryovers.
 */
public enum CombatGrantUsage {
    /**
     * Usable a single fixed number of times (typically once before removal).
     */
    SINGLE_USE,

    /**
     * Usable at most once per combat round.
     */
    ONCE_PER_ROUND,

    /**
     * Usable at most once per combat encounter.
     */
    ONCE_PER_COMBAT,

    /**
     * Usable any number of times while active (subject to ping-pong and state rules).
     */
    UNLIMITED
}
