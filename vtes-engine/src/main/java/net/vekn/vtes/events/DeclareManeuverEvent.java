package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatRange;

/**
 * Event emitted when the Methuselah holding combat impulse activates a maneuver grant
 * during {@link net.vekn.vtes.enums.CombatStep#DETERMINE_RANGE}.
 *
 * @param playerId    the Methuselah declaring the maneuver, must not be null
 * @param sourceId    the UUID of the combat effect or equipped source providing the grant, must not be null
 * @param grantId     the identifier of the maneuver grant on {@code sourceId}, must not be blank
 * @param targetRange the resulting engagement range, must not be null
 */
public record DeclareManeuverEvent(
        UUID playerId,
        UUID sourceId,
        String grantId,
        CombatRange targetRange) implements GameEvent {

    /**
     * Compact constructor validating non-null arguments and normalizing {@code grantId}.
     */
    public DeclareManeuverEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(sourceId, "SourceId is null");
        Objects.requireNonNull(grantId, "GrantId is null");
        if (grantId.isBlank()) {
            throw new IllegalArgumentException("GrantId must not be blank");
        }
        grantId = grantId.trim();
        Objects.requireNonNull(targetRange, "TargetRange is null");
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handleDeclareManeuver(Game, DeclareManeuverEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleDeclareManeuver(game, this);
    }
}
