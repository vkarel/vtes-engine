package net.vekn.vtes.enums;

/**
 * Proficiency level of a vampire in a given discipline.
 */
public enum DisciplineLevel {
    /**
     * No proficiency in the discipline.
     */
    NONE,

    /**
     * Inferior (basic) discipline proficiency level.
     */
    INFERIOR,

    /**
     * Superior (advanced) discipline proficiency level.
     */
    SUPERIOR;

    /**
     * Advances the discipline proficiency to the next level (up to {@link #SUPERIOR}).
     *
     * @return the upgraded discipline level
     */
    public DisciplineLevel addLevel() {
        return switch (this) {
            case NONE -> INFERIOR;
            case INFERIOR -> SUPERIOR;
            case SUPERIOR -> this;
        };
    }

    /**
     * Decreases the discipline proficiency by one level (down to {@link #NONE}).
     *
     * @return the downgraded discipline level
     */
    public DisciplineLevel removeLevel() {
        return switch (this) {
            case NONE -> this;
            case INFERIOR -> NONE;
            case SUPERIOR -> INFERIOR;
        };
    }
}
