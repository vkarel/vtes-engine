package net.vekn.vtes.enums;

/**
 * Game regions/zones where cards and game objects reside during play.
 */
public enum Region {
    /**
     * Uncontrolled region containing crypt cards being influenced.
     */
    UNCONTROLLED,

    /**
     * Ready region containing controlled, active minions ready to act or block.
     */
    READY,

    /**
     * Torpor region for wounded vampires.
     */
    TORPOR,

    /**
     * Incapacitated region for Imbued minions reduced to zero life.
     */
    INCAPACITATED,

    /**
     * A player's private hand of library cards.
     */
    HAND,

    /**
     * The discard pile (Ash Heap) for spent cards.
     */
    ASH_HEAP,

    /**
     * The draw deck of library cards.
     */
    LIBRARY,

    /**
     * The crypt deck of vampire or mortal cards.
     */
    CRYPT,

    /**
     * Cards removed from the game entirely.
     */
    REMOVED,

    /**
     * General in-play area (master cards, locations, equipment, retainers).
     */
    IN_PLAY,

    /**
     * Global game scope or board state.
     */
    GAME,

    /**
     * Contested cards area where unique titles/cards in conflict reside.
     */
    CONTESTED,

    /**
     * Temporary region for cards with an open game action currently being played
     * (removed from hand, not yet in play or in the ash heap).
     */
    AS_IS_PLAYED,

    /**
     * Face-down research area containing cards set aside for research-area effects
     * (e.g., {@code Development} {@code 100535}).
     */
    RESEARCH
}
