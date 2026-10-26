package net.vekn.vtes.exceptions;

import java.util.UUID;

public class GameException extends RuntimeException {
    private final UUID gameId;

    public GameException(UUID gameId, String message) {
        super(message);
        this.gameId = gameId;
    }

    public GameException(UUID gameId, String message, Throwable cause) {
        super(message, cause);
        this.gameId = gameId;
    }

    public UUID gameId() {
        return gameId;
    }

    protected String messagePrefix() {
        return "Game ['" + gameId + "']";
    }

    @Override
    public String getMessage() {
        return String.format("%s %s", messagePrefix(), super.getMessage());
    }
}
