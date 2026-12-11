package net.vekn.vtes.enums;

/**
 * Classifies how a {@link net.vekn.vtes.effects.definitions.GameActionDefinition} participates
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
     * Layer 2a draw-source substitution that draws a single card from an alternative source
     * instead of the player's own library while still composing with composite extra draws
     * and {@link net.vekn.vtes.triggers.TriggerType#CARD_PUT_IN_HAND} triggers
     * (e.g., {@code Agaitas}, {@code Shilmulo Tarot}, {@code Black Market Cache}).
     */
    DRAW_SOURCE,

    /**
     * Layer 1 full draw-step replacement that overrides the entire draw step when usable
     * (e.g., {@code Visit from the Capuchin} counter burn, {@code Development}, {@code Roll}).
     */
    REPLACEMENT
}
