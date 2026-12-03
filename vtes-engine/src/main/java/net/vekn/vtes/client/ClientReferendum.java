package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;

/**
 * Typed client projection of the currently active political referendum or Blood Hunt vote.
 *
 * @param id                    referendum entity UUID, must not be null
 * @param referendumDefinitionId static {@code ReferendumDefinition} identifier, must not be null
 * @param state                 current referendum lifecycle state, must not be null
 * @param outcome               resolved referendum outcome when known, or {@code null}
 * @param callingPlayerId       Methuselah player UUID who called the referendum, must not be null
 * @param callingMinionId       optional minion entity UUID that called the referendum
 * @param actionId              optional parent ongoing {@code ActionView} UUID
 * @param cardId                optional static card definition ID
 * @param sourceCardId          optional physical source card entity UUID
 * @param targetPlayerId        optional target Methuselah player UUID
 * @param targetMinionId        optional target minion entity UUID
 * @param impulsePlayerId       optional Methuselah UUID currently holding referendum impulse
 * @param consecutivePasses     consecutive impulse pass count in the current step
 * @param castVotesFor          total standard votes cast in favor (excluding Priscus block)
 * @param castVotesAgainst      total standard votes cast against (excluding Priscus block)
 * @param priscusVotesFor       votes awarded to {@code FOR} by Priscus sub-referendum ({@code 0} or {@code 3})
 * @param priscusVotesAgainst   votes awarded to {@code AGAINST} by Priscus sub-referendum ({@code 0} or {@code 3})
 * @param effectiveVotesFor     combined effective votes in favor
 * @param effectiveVotesAgainst combined effective votes against
 * @param ballotsFor            total Priscus ballots cast in favor
 * @param ballotsAgainst        total Priscus ballots cast against
 * @param passedBy              margin by which a passed referendum exceeded opposing votes
 * @param edgeBurned            {@code true} if The Edge has been burned for a vote in this referendum
 * @param abstainingMinionIds   list of minion UUIDs forced to abstain
 * @param arguments             serialized declared referendum term arguments, or {@code null} when empty
 * @param castVotes             chronological list of standard and Edge votes cast
 * @param castBallots           chronological list of Priscus ballots cast
 * @param forcedVoteReasons     optional map of minion UUID to human-readable forced-vote or abstention reason
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientReferendum(
        UUID id,
        String referendumDefinitionId,
        ReferendumState state,
        ReferendumOutcome outcome,
        UUID callingPlayerId,
        UUID callingMinionId,
        UUID actionId,
        String cardId,
        UUID sourceCardId,
        UUID targetPlayerId,
        UUID targetMinionId,
        UUID impulsePlayerId,
        int consecutivePasses,
        int castVotesFor,
        int castVotesAgainst,
        int priscusVotesFor,
        int priscusVotesAgainst,
        int effectiveVotesFor,
        int effectiveVotesAgainst,
        int ballotsFor,
        int ballotsAgainst,
        int passedBy,
        boolean edgeBurned,
        List<UUID> abstainingMinionIds,
        Map<String, String> arguments,
        List<ClientCastVote> castVotes,
        List<ClientCastBallot> castBallots,
        Map<UUID, String> forcedVoteReasons) {

    /**
     * Constructs a {@link ClientReferendum}, validating mandatory identity fields and defensively
     * copying lists and maps.
     */
    public ClientReferendum {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(referendumDefinitionId, "referendumDefinitionId is null");
        Objects.requireNonNull(state, "state is null");
        Objects.requireNonNull(callingPlayerId, "callingPlayerId is null");
        abstainingMinionIds = abstainingMinionIds != null ? List.copyOf(abstainingMinionIds) : List.of();
        arguments = arguments != null && !arguments.isEmpty()
                ? Collections.unmodifiableMap(new LinkedHashMap<>(arguments))
                : null;
        castVotes = castVotes != null ? List.copyOf(castVotes) : List.of();
        castBallots = castBallots != null ? List.copyOf(castBallots) : List.of();
        forcedVoteReasons = forcedVoteReasons != null && !forcedVoteReasons.isEmpty()
                ? Collections.unmodifiableMap(new LinkedHashMap<>(forcedVoteReasons))
                : null;
    }

    /**
     * Backward-compatible constructor without {@code forcedVoteReasons}.
     */
    public ClientReferendum(
            UUID id,
            String referendumDefinitionId,
            ReferendumState state,
            ReferendumOutcome outcome,
            UUID callingPlayerId,
            UUID callingMinionId,
            UUID actionId,
            String cardId,
            UUID sourceCardId,
            UUID targetPlayerId,
            UUID targetMinionId,
            UUID impulsePlayerId,
            int consecutivePasses,
            int castVotesFor,
            int castVotesAgainst,
            int priscusVotesFor,
            int priscusVotesAgainst,
            int effectiveVotesFor,
            int effectiveVotesAgainst,
            int ballotsFor,
            int ballotsAgainst,
            int passedBy,
            boolean edgeBurned,
            List<UUID> abstainingMinionIds,
            Map<String, String> arguments,
            List<ClientCastVote> castVotes,
            List<ClientCastBallot> castBallots) {
        this(id, referendumDefinitionId, state, outcome, callingPlayerId, callingMinionId,
                actionId, cardId, sourceCardId, targetPlayerId, targetMinionId, impulsePlayerId,
                consecutivePasses, castVotesFor, castVotesAgainst, priscusVotesFor, priscusVotesAgainst,
                effectiveVotesFor, effectiveVotesAgainst, ballotsFor, ballotsAgainst, passedBy,
                edgeBurned, abstainingMinionIds, arguments, castVotes, castBallots, null);
    }
}
