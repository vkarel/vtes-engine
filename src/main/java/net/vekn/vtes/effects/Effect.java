package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.GameOperation;

/**
 * Represents a game operation that can check applicability before being applied to a {@link Game}.
 */
public interface Effect extends GameOperation {

    /**
     * Checks whether this effect can currently be applied to the game.
     *
     * @param game the game instance
     * @return {@code true} if applicable, {@code false} otherwise
     */
    default boolean applicable(Game game) {
        return true;
    }

    @Override
    void apply(Game game);
}
