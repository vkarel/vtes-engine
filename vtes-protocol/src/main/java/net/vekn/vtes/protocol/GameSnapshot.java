package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

/**
 * Shared immutable wire contracts for persisting and retrieving serialized VTES game snapshots
 * through {@code vtes-registry}.
 */
public final class GameSnapshot {

    private GameSnapshot() {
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
     */
    public record CreateRequest(long leaseEpoch, String stateJson) {

        /**
         * Validates lease epoch and serialized state payload.
         */
        public CreateRequest {
            ProtocolPreconditions.requireAtLeast(leaseEpoch, 1L, "leaseEpoch");
            ProtocolPreconditions.requireNonBlank(stateJson, "stateJson");
        }
    }

    /**
     * Request payload atomically updating an existing snapshot using optimistic version and lease
     * epoch fencing.
     *
     * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
     * @param expectedVersion expected currently stored snapshot version ({@code >= 1})
     * @param stateJson       updated serialized game JSON, must not be null or blank
     */
    public record SaveRequest(long leaseEpoch, long expectedVersion, String stateJson) {

        /**
         * Validates fencing counters and serialized state payload.
         */
        public SaveRequest {
            ProtocolPreconditions.requireAtLeast(leaseEpoch, 1L, "leaseEpoch");
            ProtocolPreconditions.requireAtLeast(expectedVersion, 1L, "expectedVersion");
            ProtocolPreconditions.requireNonBlank(stateJson, "stateJson");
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
