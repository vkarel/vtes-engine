package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.VoteSide;

/**
 * Projected entry representing votes cast during an active referendum.
 *
 * @param kind     vote source category ({@code MINION}, {@code PLAYER}, or {@code EDGE}), must not be null
 * @param sourceId UUID of the voting minion or player entity, must not be null
 * @param playerId UUID of the Methuselah who cast the votes, must not be null
 * @param side     side on which votes were cast ({@code FOR} or {@code AGAINST}), must not be null
 * @param amount   number of votes cast ({@code >= 1})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientCastVote(
        String kind,
        UUID sourceId,
        UUID playerId,
        VoteSide side,
        int amount) {

    /**
     * Constructs a {@link ClientCastVote}, validating mandatory fields and positive vote count.
     */
    public ClientCastVote {
        Objects.requireNonNull(kind, "kind is null");
        Objects.requireNonNull(sourceId, "sourceId is null");
        Objects.requireNonNull(playerId, "playerId is null");
        Objects.requireNonNull(side, "side is null");
        if (amount < 1) {
            throw new IllegalArgumentException("Vote amount must be at least 1");
        }
    }
}
