package net.vekn.vtes.exceptions;

import java.util.UUID;

public class EntityException extends GameException {
    private final UUID entityId;

    public EntityException(UUID gameId, UUID entityId, String message) {
        this(gameId, entityId, message, null);
    }

    public EntityException(UUID gameId, UUID entityId, String message, Throwable cause) {
        super(gameId, message, cause);
        this.entityId = entityId;
    }

    public UUID entityId() {
        return entityId;
    }

    @Override
    protected String messagePrefix() {
        return String.format("Entity [%s -> %s]", gameId(), entityId);
    }
}
