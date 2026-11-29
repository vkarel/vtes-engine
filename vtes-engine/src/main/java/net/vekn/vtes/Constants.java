package net.vekn.vtes;

/**
 * Global game constants for Vampire: The Eternal Struggle rules engine.
 */
public interface Constants {
    /**
     * Default starting pool for players in a standard game.
     */
    int STARTING_POOL = 30;

    /**
     * Standard hand size for players.
     */
    int HAND_SIZE = 7;

    /**
     * Initial number of transfers granted by the opening turn's influence phase trigger before
     * ramping up to {@link #INFLUENCE_TRANSFERS}.
     */
    int INITIAL_INFLUENCE_TRANSFERS = 1;

    /**
     * Initial number of transfers granted by the opening turn's influence phase trigger in a
     * two-player game before ramping up to {@link #INFLUENCE_TRANSFERS}.
     */
    int TWO_PLAYER_INITIAL_INFLUENCE_TRANSFERS = 3;

    /**
     * Standard number of transfers gained by the active player at the beginning of the influence phase.
     */
    int INFLUENCE_TRANSFERS = 4;

    /**
     * Standard number of cards drawn from crypt into the uncontrolled region during player initialization.
     */
    int STARTING_UNCONTROLLED_SIZE = 4;

    /**
     * Standard number of master phase actions granted per player round.
     */
    int MASTER_PHASE_ACTIONS = 1;

    /**
     * Standard number of discard phase actions granted to the active player at the start of the
     * discard phase.
     */
    int DISCARD_PHASE_ACTIONS = 1;

    /**
     * Standard uncontrolled region size.
     */
    int UNCONTROLLED_SIZE = STARTING_UNCONTROLLED_SIZE;
}
