package net.vekn.vtes.enums;

/**
 * Ordered steps of a VTES combat encounter managed by {@code CombatView}.
 */
public enum CombatStep {
    /**
     * Window before range is determined each round.
     */
    BEFORE_RANGE,

    /**
     * Window for alternating optional or mandatory maneuvers to determine close or long range.
     */
    DETERMINE_RANGE,

    /**
     * Window after range is determined and before strikes are chosen.
     */
    BEFORE_STRIKES,

    /**
     * Step in which acting and defending combatants sequentially declare their strikes.
     */
    CHOOSE_STRIKES,

    /**
     * Automatic strike resolution step processing Combat Ends, First Strike, and normal strikes.
     */
    RESOLVE_STRIKES,

    /**
     * Sub-step handling damage prevention impulses followed by mending and damage resolution.
     */
    DAMAGE_RESOLUTION,

    /**
     * Window for declaring or playing additional-strike grants and looping back to strike selection.
     */
    GAIN_ADDITIONAL_STRIKE,

    /**
     * Window for alternating optional or mandatory presses to continue or end combat.
     */
    PRESS,

    /**
     * End-of-round triggers and round-scoped cleanup before starting a new round or ending combat.
     */
    END_OF_ROUND,

    /**
     * End-of-combat triggers, async minion region transition scheduling, and cleanup.
     */
    END_OF_COMBAT;

    /**
     * Returns the {@link GameWindow} corresponding to this combat step.
     *
     * @return the mirrored combat game window
     */
    public GameWindow window() {
        return switch (this) {
            case BEFORE_RANGE -> GameWindow.COMBAT_BEFORE_RANGE;
            case DETERMINE_RANGE -> GameWindow.COMBAT_DETERMINE_RANGE;
            case BEFORE_STRIKES -> GameWindow.COMBAT_BEFORE_STRIKES;
            case CHOOSE_STRIKES, RESOLVE_STRIKES -> GameWindow.COMBAT_CHOOSE_STRIKES;
            case DAMAGE_RESOLUTION -> GameWindow.COMBAT_DAMAGE_RESOLUTION;
            case GAIN_ADDITIONAL_STRIKE -> GameWindow.COMBAT_ADDITIONAL_STRIKES;
            case PRESS -> GameWindow.COMBAT_PRESS;
            case END_OF_ROUND -> GameWindow.COMBAT_END_OF_ROUND;
            case END_OF_COMBAT -> GameWindow.COMBAT_END_OF_COMBAT;
        };
    }
}
