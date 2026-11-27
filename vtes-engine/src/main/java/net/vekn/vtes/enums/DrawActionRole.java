package net.vekn.vtes.enums;

/**
 * Classifies how a {@link net.vekn.vtes.effects.GameActionDefinition} participates
 * in automatic draw-to-hand-size resolution.
 */
public enum DrawActionRole {
    /**
     * Not a draw-to-hand-size action (default for normal game actions).
     */
    NONE,

    /**
     * Baseline single-card library draw ({@code StandardGameActions.DRAW_CARD}).
     */
    STANDARD,

    /**
     * Replacement effect that overrides {@link #STANDARD} when usable
     * (e.g., Visit from the Capuchin counter burn or Infernal Pursuit replacement).
     */
    REPLACEMENT
}
