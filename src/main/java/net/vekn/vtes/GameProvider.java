package net.vekn.vtes;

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
