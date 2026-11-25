package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.VoteSide;

/**
 * Event emitted when the Methuselah holding referendum impulse casts 1 Priscus
 * sub-referendum ballot during {@link net.vekn.vtes.enums.ReferendumState#POLLING}.
 *
 * @param playerId the Methuselah casting the ballot, must not be null
 * @param minionId the controlled Priscus minion UUID, must not be null
 * @param side     the side on which the ballot is cast, must not be null
 */
public record CastBallotEvent(UUID playerId, UUID minionId, VoteSide side) implements GameEvent {

    /**
     * Compact constructor validating non-null player, minion, and side values.
     */
    public CastBallotEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(minionId, "MinionId is null");
        Objects.requireNonNull(side, "VoteSide is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleCastBallot(Game, CastBallotEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleCastBallot(game, this);
    }
}
