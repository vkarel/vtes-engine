package net.vekn.vtes.exceptions;

import java.util.UUID;

/**
 * Base runtime exception for errors occurring within a specific game context.
 */
public class GameException extends RuntimeException {
    /** The identifier of the game where the error occurred. */
    private final UUID gameId;

    /**
     * Constructs a new game exception with the specified game ID and detail message.
     *
     * @param gameId the identifier of the game where the error occurred
     * @param message the detail message
     */
    public GameException(UUID gameId, String message) {
        super(message);
        this.gameId = gameId;
    }

    /**
     * Constructs a new game exception with the specified game ID, detail message, and cause.
     *
     * @param gameId the identifier of the game where the error occurred
     * @param message the detail message
     * @param cause the underlying cause
     */
    public GameException(UUID gameId, String message, Throwable cause) {
        super(message, cause);
        this.gameId = gameId;
    }

    /**
     * Returns the identifier of the game associated with this exception.
     *
     * @return the game UUID
     */
    public UUID gameId() {
        return gameId;
    }

    /**
     * Returns the prefix used when formatting the exception message.
     *
     * @return the message prefix string
     */
    protected String messagePrefix() {
        return "Game ['" + gameId + "']";
    }

    @Override
    public String getMessage() {
        return String.format("%s %s", messagePrefix(), super.getMessage());
    }
}
