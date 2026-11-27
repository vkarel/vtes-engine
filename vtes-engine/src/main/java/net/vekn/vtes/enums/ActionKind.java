package net.vekn.vtes.enums;

/**
 * Semantic category of an ongoing minion action.
 */
public enum ActionKind {
    /**
     * Bleed action targeting a Methuselah's pool.
     */
    BLEED,

    /**
     * Undirected hunt action gaining blood for a vampire.
     */
    HUNT,

    /**
     * Action to rescue a vampire from torpor.
     */
    RESCUE,

    /**
     * Action to commit diablerie on a vampire in torpor.
     */
    DIABLERIE,

    /**
     * Political action calling a referendum.
     */
    POLITICAL,

    /**
     * Action to equip a minion with an equipment card.
     */
    EQUIP,

    /**
     * Action to recruit an ally card.
     */
    RECRUIT,

    /**
     * Action to employ a retainer card.
     */
    EMPLOY,

    /**
     * Action declared to enter combat with another minion.
     */
    ENTER_COMBAT,

    /**
     * Any other card-specific or miscellaneous minion action.
     */
    OTHER
}
