package net.vekn.vtes.enums;

/**
 * Supported match rule-set variants for a VTES game.
 */
public enum GameMode {
    /**
     * Standard multiplayer VTES ruleset (opening transfers ramp {@code 1 -> 2 -> 3 -> 4}).
     */
    NORMAL,

    /**
     * Two-player VTES format (opening transfers ramp {@code 3 -> 4 -> 4 -> ...} and
     * two-player deck construction / banlist rules apply).
     */
    TWO_PLAYER
}
