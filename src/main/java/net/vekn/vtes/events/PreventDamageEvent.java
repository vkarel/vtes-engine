package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Event emitted when the Methuselah holding combat impulse activates a damage prevention
 * capability during {@link net.vekn.vtes.enums.CombatStep#DAMAGE_RESOLUTION}.
 *
 * @param playerId Methuselah applying prevention, must not be null
 * @param sourceId UUID of the combat effect or backing source providing prevention, must not be null
 * @param grantId  identifier of the damage prevention spec on {@code sourceId}, must not be blank
 * @param packetId non-negative target damage packet ID
 * @param amount   positive damage points to prevent
 */
public record PreventDamageEvent(
        UUID playerId,
        UUID sourceId,
        String grantId,
        int packetId,
        int amount) implements GameEvent {

    /**
     * Compact constructor validating non-null identifiers, non-blank {@code grantId},
     * non-negative {@code packetId}, and positive {@code amount}.
     */
    public PreventDamageEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(sourceId, "SourceId is null");
        Objects.requireNonNull(grantId, "GrantId is null");
        if (grantId.isBlank()) {
            throw new IllegalArgumentException("GrantId must not be blank");
        }
        grantId = grantId.trim();
        if (packetId < 0) {
            throw new IllegalArgumentException("PacketId must be non-negative");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Prevention amount must be positive");
        }
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handlePreventDamage(Game, PreventDamageEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handlePreventDamage(game, this);
    }
}
