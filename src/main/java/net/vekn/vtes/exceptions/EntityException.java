package net.vekn.vtes.exceptions;

import java.util.UUID;

/**
 * Exception thrown when an error occurs involving a specific entity within a game.
 */
public class EntityException extends GameException {
    /** The identifier of the entity involved in the exception. */
    private final UUID entityId;

    /**
     * Constructs a new entity exception with the specified game ID, entity ID, and detail message.
     *
     * @param gameId the identifier of the game where the error occurred
     * @param entityId the identifier of the entity involved
     * @param message the detail message
     */
    public EntityException(UUID gameId, UUID entityId, String message) {
        this(gameId, entityId, message, null);
    }

    /**
     * Constructs a new entity exception with the specified game ID, entity ID, detail message, and cause.
     *
     * @param gameId the identifier of the game where the error occurred
     * @param entityId the identifier of the entity involved
     * @param message the detail message
     * @param cause the underlying cause
     */
    public EntityException(UUID gameId, UUID entityId, String message, Throwable cause) {
        super(gameId, message, cause);
        this.entityId = entityId;
    }

    /**
     * Returns the identifier of the entity associated with this exception.
     *
     * @return the entity UUID
     */
    public UUID entityId() {
        return entityId;
    }

    @Override
    protected String messagePrefix() {
        return String.format("Entity [%s -> %s]", gameId(), entityId);
    }
}
