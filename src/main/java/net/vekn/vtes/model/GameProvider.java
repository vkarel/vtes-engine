package net.vekn.vtes.model;

import net.vekn.vtes.Game;

/**
 * Provider interface for retrieving the current {@link Game} instance.
 */
public interface GameProvider {
    /**
     * Returns the associated game instance.
     *
     * @return the game instance
     */
    Game game();
}
