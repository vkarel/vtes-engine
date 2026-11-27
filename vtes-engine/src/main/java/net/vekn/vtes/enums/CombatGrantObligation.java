package net.vekn.vtes.enums;

/**
 * Enforcement mode of a combat maneuver or press grant.
 */
public enum CombatGrantObligation {
    /**
     * Optional grant that the controller may choose to use or skip before passing impulse.
     */
    OPTIONAL,

    /**
     * Mandatory grant that must be used if legally applicable before the controller may pass impulse.
     */
    MANDATORY
}
