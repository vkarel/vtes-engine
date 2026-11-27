package net.vekn.vtes.enums;

/**
 * Type of damage inflicted during combat or card resolution, determining prevention and mending behavior.
 */
public enum DamageType {
    /**
     * Standard damage that a vampire must mend by burning 1 blood per point before suffering unmended wounds.
     */
    NORMAL,

    /**
     * Aggravated damage that cannot normally be mended, marking a vampire to enter torpor on the first point
     * and threatening destruction if blood is exhausted on subsequent points.
     */
    AGGRAVATED
}
