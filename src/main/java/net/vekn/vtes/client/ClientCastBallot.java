package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.VoteSide;

/**
 * Projected entry representing a Priscus sub-referendum ballot cast during an active referendum.
 *
 * @param minionId Priscus vampire entity UUID, must not be null
 * @param playerId Methuselah player UUID who cast the ballot, must not be null
 * @param side     side on which the ballot was cast ({@code FOR} or {@code AGAINST}), must not be null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientCastBallot(
        UUID minionId,
        UUID playerId,
        VoteSide side) {

    /**
     * Constructs a {@link ClientCastBallot}, validating mandatory fields.
     */
    public ClientCastBallot {
        Objects.requireNonNull(minionId, "minionId is null");
        Objects.requireNonNull(playerId, "playerId is null");
        Objects.requireNonNull(side, "side is null");
    }
}
