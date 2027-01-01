package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Shared immutable wire contracts for persisting and retrieving serialized VTES game snapshots
 * and indexed active-game participant summaries through {@code vtes-registry}.
 */
public final class GameSnapshot {

    /**
     * Lifecycle status for an in-progress match.
     */
    public static final String STATUS_ACTIVE = "ACTIVE";
    /**
     * Lifecycle status for a completed match with a winner.
     */
    public static final String STATUS_FINISHED = "FINISHED";

    private GameSnapshot() {
    }

    /**
     * Seated player entry indexed alongside a game snapshot so players can discover and reconnect
     * to their active matches across browser restarts or backend crashes.
     *
     * @param playerId   canonical external player UUID, must not be null
     * @param playerName display name of the seated player, must not be blank
     * @param seatIndex  0-based seating position around the table
     * @param ousted     whether the player has been ousted from the match
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Participant(
            UUID playerId,
            String playerName,
            int seatIndex,
            boolean ousted) {

        /**
         * Validates non-null player ID, non-blank display name, and non-negative seat index.
         */
        public Participant {
            Objects.requireNonNull(playerId, "playerId is null");
            ProtocolPreconditions.requireNonBlank(playerName, "playerName");
            if (seatIndex < 0) {
                throw new IllegalArgumentException("seatIndex must be >= 0");
            }
        }
    }

    /**
     * Optional lightweight match metadata sent alongside snapshot writes to maintain the
     * relational {@code game_participants} reconnect index in {@code vtes-registry}.
     *
     * @param gameName       optional human-readable game name
     * @param status         match lifecycle status ({@value #STATUS_ACTIVE} or {@value #STATUS_FINISHED})
     * @param round          current 1-based match round
     * @param phase          current phase name (e.g. {@code MINION})
     * @param winnerPlayerId optional external player UUID of the winner when finished
     * @param participants   seated players in table order
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Metadata(
            String gameName,
            String status,
            int round,
            String phase,
            UUID winnerPlayerId,
            List<Participant> participants) {

        /**
         * Normalizes optional fields and defensively copies the participants list.
         */
        public Metadata {
            if (gameName != null) {
                gameName = gameName.trim();
                if (gameName.isEmpty()) {
                    gameName = null;
                }
            }
            status = (status == null || status.isBlank()) ? STATUS_ACTIVE : status.trim();
            round = Math.max(1, round);
            if (phase != null) {
                phase = phase.trim();
                if (phase.isEmpty()) {
                    phase = null;
                }
            }
            participants = participants != null ? List.copyOf(participants) : List.of();
        }
    }

    /**
     * Summary of an active persisted game returned for a player's "Your Active Games" reconnect
     * list.
     *
     * @param gameId           unique match UUID
     * @param gameName         optional human-readable game name
     * @param status           match status ({@value #STATUS_ACTIVE} or {@value #STATUS_FINISHED})
     * @param round            current match round
     * @param phase            current match phase
     * @param updatedAtEpochMs UTC millisecond timestamp of the last saved state
     * @param participants     ordered list of seated participants
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ActiveGameSummary(
            UUID gameId,
            String gameName,
            String status,
            int round,
            String phase,
            long updatedAtEpochMs,
            List<Participant> participants) {

        /**
         * Validates non-null ID, non-negative timestamp, and defensively copies participants.
         */
        public ActiveGameSummary {
            Objects.requireNonNull(gameId, "gameId is null");
            status = (status == null || status.isBlank()) ? STATUS_ACTIVE : status.trim();
            round = Math.max(1, round);
            ProtocolPreconditions.requireAtLeast(updatedAtEpochMs, 0L, "updatedAtEpochMs");
            participants = participants != null ? List.copyOf(participants) : List.of();
        }
    }

    /**
     * Full persisted snapshot of a single VTES match.
     *
     * @param gameId           unique game UUID, must not be null
     * @param leaseEpoch       highest fencing lease epoch that wrote this snapshot ({@code >= 1})
     * @param version          monotonic 1-based snapshot revision ({@code >= 1})
     * @param stateJson        full serialized JSON array from {@code Game.toJson()}, must not be null or blank
     * @param updatedAtEpochMs UTC millisecond timestamp when written ({@code >= 0})
     */
    public record Snapshot(
            UUID gameId,
            long leaseEpoch,
            long version,
            String stateJson,
            long updatedAtEpochMs) {

        /**
         * Validates snapshot identity, monotonic counters, and JSON payload.
         */
        public Snapshot {
            Objects.requireNonNull(gameId, "gameId is null");
            ProtocolPreconditions.requireAtLeast(leaseEpoch, 1L, "leaseEpoch");
            ProtocolPreconditions.requireAtLeast(version, 1L, "version");
            ProtocolPreconditions.requireNonBlank(stateJson, "stateJson");
            ProtocolPreconditions.requireAtLeast(updatedAtEpochMs, 0L, "updatedAtEpochMs");
        }
    }

    /**
     * Request payload creating the initial version {@code 1} snapshot for a newly created game.
     *
     * @param leaseEpoch owning backend's fencing lease epoch ({@code >= 1})
     * @param stateJson  serialized initial game JSON, must not be null or blank
     * @param metadata   optional indexed game metadata and seated participants
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CreateRequest(long leaseEpoch, String stateJson, Metadata metadata) {

        /**
         * Validates lease epoch and serialized state payload.
         */
        public CreateRequest {
            ProtocolPreconditions.requireAtLeast(leaseEpoch, 1L, "leaseEpoch");
            ProtocolPreconditions.requireNonBlank(stateJson, "stateJson");
        }

        /**
         * Convenience constructor without optional metadata.
         *
         * @param leaseEpoch owning backend's fencing lease epoch ({@code >= 1})
         * @param stateJson  serialized initial game JSON
         */
        public CreateRequest(long leaseEpoch, String stateJson) {
            this(leaseEpoch, stateJson, null);
        }
    }

    /**
     * Request payload atomically updating an existing snapshot using optimistic version and lease
     * epoch fencing.
     *
     * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
     * @param expectedVersion expected currently stored snapshot version ({@code >= 1})
     * @param stateJson       updated serialized game JSON, must not be null or blank
     * @param metadata        optional updated match metadata and participant states
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SaveRequest(long leaseEpoch, long expectedVersion, String stateJson, Metadata metadata) {

        /**
         * Validates fencing counters and serialized state payload.
         */
        public SaveRequest {
            ProtocolPreconditions.requireAtLeast(leaseEpoch, 1L, "leaseEpoch");
            ProtocolPreconditions.requireAtLeast(expectedVersion, 1L, "expectedVersion");
            ProtocolPreconditions.requireNonBlank(stateJson, "stateJson");
        }

        /**
         * Convenience constructor without optional metadata.
         *
         * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
         * @param expectedVersion expected currently stored snapshot version ({@code >= 1})
         * @param stateJson       updated serialized game JSON
         */
        public SaveRequest(long leaseEpoch, long expectedVersion, String stateJson) {
            this(leaseEpoch, expectedVersion, stateJson, null);
        }
    }

    /**
     * Lightweight metadata summary of a stored game snapshot (omitting the full JSON state blob).
     *
     * @param gameId           unique game UUID, must not be null
     * @param leaseEpoch       highest fencing lease epoch that wrote this snapshot ({@code >= 1})
     * @param version          monotonic 1-based snapshot revision ({@code >= 1})
     * @param updatedAtEpochMs UTC millisecond timestamp when written ({@code >= 0})
     */
    public record Summary(
            UUID gameId,
            long leaseEpoch,
            long version,
            long updatedAtEpochMs) {

        /**
         * Validates summary identity and monotonic metadata counters.
         */
        public Summary {
            Objects.requireNonNull(gameId, "gameId is null");
            ProtocolPreconditions.requireAtLeast(leaseEpoch, 1L, "leaseEpoch");
            ProtocolPreconditions.requireAtLeast(version, 1L, "version");
            ProtocolPreconditions.requireAtLeast(updatedAtEpochMs, 0L, "updatedAtEpochMs");
        }
    }
}
