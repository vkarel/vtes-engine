package net.vekn.vtes.enums;

/**
 * Identifies the domain classification of an {@link net.vekn.vtes.model.Entity}
 * within the rules engine.
 */
public enum EntityType {
    /**
     * Root game entity representing global match state.
     */
    GAME,

    /**
     * Player (Methuselah) entity.
     */
    PLAYER,

    /**
     * Controlled minion entity (vampire or ally).
     */
    MINION,

    /**
     * Uncontrolled vampire entity in a player's crypt area.
     */
    UNCONTROLLED,

    /**
     * Declared action entity.
     */
    ACTION,

    /**
     * Applied action modifier or reaction effect attached to an active minion action.
     */
    ACTION_EFFECT,

    /**
     * Card entity in hand, library, crypt, or ash heap.
     */
    CARD,

    /**
     * Permanent card or equipment entity in play.
     */
    PERMANENT,

    /**
     * Instantiated game action invocation entity.
     */
    GAME_ACTION,

    /**
     * Ongoing political referendum or Blood Hunt vote entity.
     */
    REFERENDUM,

    /**
     * Ongoing combat encounter entity between two minions.
     */
    COMBAT,

    /**
     * Applied combat effect or action-to-combat carryover attached to an active combat.
     */
    COMBAT_EFFECT,

    /**
     * Execution trace context entity used for formatted diagnostics.
     */
    CONTEXT,

    /**
     * Persisted hierarchical game action log entry for client tree-view rendering.
     */
    ACTION_LOG
}
