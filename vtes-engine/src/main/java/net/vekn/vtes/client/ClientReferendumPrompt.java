package net.vekn.vtes.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import net.vekn.vtes.enums.ReferendumState;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Viewer-scoped prompt describing legal referendum control commands ({@code PassReferendumImpulse},
 * {@code CastVotes}, and {@code CastBallot}) during an active referendum.
 *
 * @param referendumId             active referendum entity UUID, must not be null
 * @param state                    current referendum state, must not be null
 * @param canPassImpulse           {@code true} if the viewer can legally submit {@code PassReferendumImpulse}
 * @param canBurnEdge              {@code true} if the viewer can burn The Edge to cast 1 vote now
 * @param availablePlayerVotes     remaining player-level uncast votes controlled by the viewer ({@code >= 0})
 * @param availableMinionVotes     controlled minions with remaining uncast votes
 * @param availableBallotMinionIds controlled Priscus minion UUIDs with an uncast ballot available
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientReferendumPrompt(
        UUID referendumId,
        ReferendumState state,
        boolean canPassImpulse,
        boolean canBurnEdge,
        int availablePlayerVotes,
        List<ClientVoteSource> availableMinionVotes,
        List<UUID> availableBallotMinionIds) {

    /**
     * Constructs a {@link ClientReferendumPrompt}, validating mandatory fields, non-negative player
     * votes, and defensively copying lists.
     */
    public ClientReferendumPrompt {
        Objects.requireNonNull(referendumId, "referendumId is null");
        Objects.requireNonNull(state, "state is null");
        if (availablePlayerVotes < 0) {
            throw new IllegalArgumentException("availablePlayerVotes must be >= 0, got: " + availablePlayerVotes);
        }
        availableMinionVotes = availableMinionVotes != null ? List.copyOf(availableMinionVotes) : List.of();
        availableBallotMinionIds = availableBallotMinionIds != null ? List.copyOf(availableBallotMinionIds) : List.of();
    }
}
