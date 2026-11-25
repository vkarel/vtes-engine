package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.VoteSide;

/**
 * Event emitted when the Methuselah holding referendum impulse casts votes during
 * {@link net.vekn.vtes.enums.ReferendumState#POLLING} via a minion, player-level votes,
 * or burning The Edge.
 *
 * @param playerId the Methuselah casting votes, must not be null
 * @param sourceId the minion or player UUID supplying votes, or {@code null} when {@code burnEdge} is {@code true}
 * @param side     the side on which votes are cast, must not be null
 * @param amount   number of votes cast ({@code >= 1}; {@code 1} when burning The Edge)
 * @param burnEdge {@code true} when burning The Edge for 1 vote
 */
public record CastVotesEvent(
        UUID playerId,
        UUID sourceId,
        VoteSide side,
        int amount,
        boolean burnEdge) implements GameEvent {

    /**
     * Compact constructor validating vote arguments.
     */
    public CastVotesEvent {
        Objects.requireNonNull(playerId, "PlayerId is null");
        Objects.requireNonNull(side, "VoteSide is null");
        if (amount < 1) {
            throw new IllegalArgumentException("Vote amount must be at least 1");
        }
        if (burnEdge) {
            if (amount != 1) {
                throw new IllegalArgumentException("Burning The Edge grants exactly 1 vote");
            }
        } else {
            Objects.requireNonNull(sourceId, "SourceId is required when burnEdge is false");
        }
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleCastVotes(Game, CastVotesEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleCastVotes(game, this);
    }
}
