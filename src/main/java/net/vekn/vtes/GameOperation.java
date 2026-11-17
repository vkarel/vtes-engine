package net.vekn.vtes;

/**
 * Functional interface representing an operation that mutates or interacts with
 * a {@link Game} instance.
 */
@FunctionalInterface
public interface GameOperation {
    /**
     * Applies this operation to the specified game.
     *
     * @param game the game instance to apply this operation to
     */
    void apply(Game game);
}
