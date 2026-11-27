package net.vekn.vtes.enums;

/**
 * Target outcome direction of a press ability or card played during the {@link CombatStep#PRESS} step.
 */
public enum PressDirection {
    /**
     * Press strictly to continue combat into another round.
     */
    CONTINUE,

    /**
     * Press strictly to end combat (canceling a continuing press).
     */
    END,

    /**
     * Versatile press that may either continue or end combat depending on current press state.
     */
    EITHER;

    /**
     * Returns {@code true} if a press in this direction can legally change the current press state.
     *
     * @param currentlyContinuing {@code true} if combat is currently set to continue to another round
     * @return {@code true} if this press direction applies to the given state
     */
    public boolean appliesTo(boolean currentlyContinuing) {
        return switch (this) {
            case CONTINUE -> !currentlyContinuing;
            case END -> currentlyContinuing;
            case EITHER -> true;
        };
    }

    /**
     * Computes the resulting {@code pressContinues} state after applying a press in this direction.
     *
     * @param currentlyContinuing {@code true} if combat was previously set to continue to another round
     * @return the updated {@code pressContinues} flag after applying this press
     */
    public boolean resultingContinues(boolean currentlyContinuing) {
        return switch (this) {
            case CONTINUE -> true;
            case END -> false;
            case EITHER -> !currentlyContinuing;
        };
    }
}
