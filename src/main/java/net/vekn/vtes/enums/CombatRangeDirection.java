package net.vekn.vtes.enums;

import java.util.Objects;

/**
 * Target engagement distance direction of a combat maneuver ability or card.
 */
public enum CombatRangeDirection {
    /**
     * Maneuver usable strictly to move combat from {@link CombatRange#LONG} to {@link CombatRange#CLOSE}.
     */
    CLOSE,

    /**
     * Maneuver usable strictly to move combat from {@link CombatRange#CLOSE} to {@link CombatRange#LONG}.
     */
    LONG,

    /**
     * Versatile maneuver that can toggle combat between {@link CombatRange#CLOSE} and {@link CombatRange#LONG}.
     */
    EITHER;

    /**
     * Returns {@code true} if a maneuver in this direction can change combat range from {@code currentRange}.
     *
     * @param currentRange the current round engagement range, must not be null
     * @return {@code true} if this maneuver applies to {@code currentRange}
     * @throws NullPointerException if {@code currentRange} is null
     */
    public boolean appliesTo(CombatRange currentRange) {
        Objects.requireNonNull(currentRange, "CombatRange is null");
        return switch (this) {
            case CLOSE -> currentRange == CombatRange.LONG;
            case LONG -> currentRange == CombatRange.CLOSE;
            case EITHER -> true;
        };
    }

    /**
     * Computes the resulting {@link CombatRange} after applying a maneuver in this direction.
     *
     * @param currentRange the current round engagement range, must not be null
     * @return the updated {@link CombatRange} after applying this maneuver
     * @throws NullPointerException if {@code currentRange} is null
     */
    public CombatRange targetRange(CombatRange currentRange) {
        Objects.requireNonNull(currentRange, "CombatRange is null");
        return switch (this) {
            case CLOSE -> CombatRange.CLOSE;
            case LONG -> CombatRange.LONG;
            case EITHER -> currentRange.opposite();
        };
    }
}
