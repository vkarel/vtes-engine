package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.PressDirection;

/**
 * Event emitted when the Methuselah holding combat impulse activates a press grant
 * during {@link net.vekn.vtes.enums.CombatStep#PRESS}.
 *
 * @param playerId  the Methuselah declaring the press, must not be null
 * @param sourceId  the UUID of the combat effect or equipped source providing the grant, must not be null
 * @param grantId   the identifier of the press grant on {@code sourceId}, must not be blank
 * @param direction the concrete press direction ({@link PressDirection#CONTINUE} or {@link PressDirection#END}),
 *                  must not be null
 */
public record DeclarePressEvent(
        UUID playerId,
        UUID sourceId,
        String grantId,
        PressDirection direction) implements GameEvent {

    /**
     * Compact constructor validating non-null arguments, non-blank {@code grantId},
     * and concrete {@link PressDirection}.
     */
    public DeclarePressEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(sourceId, "SourceId is null");
        Objects.requireNonNull(grantId, "GrantId is null");
        if (grantId.isBlank()) {
            throw new IllegalArgumentException("GrantId must not be blank");
        }
        grantId = grantId.trim();
        Objects.requireNonNull(direction, "PressDirection is null");
        if (direction == PressDirection.EITHER) {
            throw new IllegalArgumentException("PressDirection must be CONTINUE or END");
        }
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handleDeclarePress(Game, DeclarePressEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDeclarePress(game, this);
    }
}
