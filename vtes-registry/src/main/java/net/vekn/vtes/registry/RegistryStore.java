package net.vekn.vtes.registry;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.ClaimGameRequest;
import net.vekn.vtes.protocol.FrontendInstanceRegistration;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.PlayerRegistrationRequest;
import net.vekn.vtes.protocol.PlayerRegistrationResponse;
import net.vekn.vtes.protocol.PlayerRoute;

/**
 * Storage contract for {@code vtes-registry}, maintaining live backend and frontend instances,
 * player-to-frontend routes, and fenced game-to-backend leases.
 */
public interface RegistryStore {

    /**
     * Outcome returned by {@link #renewGameLease(UUID, LeaseRenewalRequest)}.
     *
     * @param status renewal outcome, must not be null
     * @param route  authoritative route when {@link Status#RENEWED} or {@link Status#CONFLICT}, or {@code null}
     */
    record LeaseRenewalResult(Status status, GameRoute route) {

        /**
         * Status classification for lease renewal attempts.
         */
        public enum Status {
            /**
             * Lease expiration was extended under the matching backend and epoch.
             */
            RENEWED,
            /**
             * No active, unexpired lease exists for the requested game.
             */
            NOT_FOUND,
            /**
             * The lease belongs to a different backend instance or higher fencing epoch.
             */
            CONFLICT
        }
    }

    /**
     * Outcome for compare-and-delete player route or game lease release operations.
     */
    enum DeletionResult {
        /**
         * The matching route or lease was removed.
         */
        DELETED,
        /**
         * No active, unexpired entry exists for the requested key.
         */
        NOT_FOUND,
        /**
         * An active entry exists under a different owner or epoch.
         */
        CONFLICT
    }

    /**
     * Registers or refreshes the heartbeat and load metrics for a {@code vtes-backend} instance.
     *
     * @param registration backend registration payload, must not be null
     */
    void registerBackend(BackendInstanceRegistration registration);

    /**
     * Deregisters a {@code vtes-backend} instance and clears any active game routes owned by it
     * while preserving monotonic lease epoch counters for failover safety.
     *
     * @param instanceId backend instance identifier, must not be null or blank
     */
    void unregisterBackend(String instanceId);

    /**
     * Lists all currently live, unexpired {@code vtes-backend} instances.
     *
     * @return immutable list of live backend registrations sorted by instance ID
     */
    List<BackendInstanceRegistration> listBackends();

    /**
     * Registers or refreshes the heartbeat for a {@code vtes-frontend} WebSocket gateway instance.
     *
     * @param registration frontend registration payload, must not be null
     */
    void registerFrontend(FrontendInstanceRegistration registration);

    /**
     * Deregisters a {@code vtes-frontend} instance and removes any player routes pointing to it.
     *
     * @param instanceId frontend instance identifier, must not be null or blank
     */
    void unregisterFrontend(String instanceId);

    /**
     * Registers or updates the active frontend route for {@code playerExternalId} using monotonic
     * {@code connectionEpoch} ordering.
     *
     * @param request player registration request, must not be null
     * @return registration response carrying the authoritative route and any superseded previous route
     */
    PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request);

    /**
     * Conditionally removes a player's route only if its current {@code connectionEpoch} matches.
     *
     * @param playerExternalId external player or subscriber UUID, must not be null
     * @param connectionEpoch  connection epoch that must match the stored route
     * @return deletion result indicating removal, missing entry, or epoch mismatch
     */
    DeletionResult unregisterPlayer(UUID playerExternalId, long connectionEpoch);

    /**
     * Looks up the active, unexpired frontend route for the given external player ID.
     *
     * @param playerExternalId external player or subscriber UUID, must not be null
     * @return optional active player route
     */
    Optional<PlayerRoute> findPlayer(UUID playerExternalId);

    /**
     * Looks up the active, unexpired backend route for the given game ID.
     *
     * @param gameId game UUID, must not be null
     * @return optional active game route
     */
    Optional<GameRoute> findGame(UUID gameId);

    /**
     * Returns the existing live backend route for {@code request.gameId()} or atomically claims a
     * new fenced lease on the preferred (if live) or least-loaded healthy backend instance.
     *
     * @param request           claim request, must not be null
     * @param defaultLeaseTtlMs fallback lease TTL in milliseconds when {@code request.leaseTtlMs() == 0}
     * @return optional assigned game route, or empty if no healthy backend instances are registered
     */
    Optional<GameRoute> claimGame(ClaimGameRequest request, long defaultLeaseTtlMs);

    /**
     * Extends an active game lease if {@code backendInstanceId} and {@code leaseEpoch} match.
     *
     * @param gameId  target game UUID, must not be null
     * @param request lease renewal request, must not be null
     * @return renewal outcome and current/updated route
     */
    LeaseRenewalResult renewGameLease(UUID gameId, LeaseRenewalRequest request);

    /**
     * Conditionally releases a game lease if owned by {@code backendInstanceId} at {@code leaseEpoch}.
     *
     * @param gameId            target game UUID, must not be null
     * @param backendInstanceId owning backend instance identifier, must not be null or blank
     * @param leaseEpoch        expected fencing epoch
     * @return deletion result indicating release, missing lease, or owner/epoch conflict
     */
    DeletionResult releaseGame(UUID gameId, String backendInstanceId, long leaseEpoch);

    /**
     * Evicts expired backend instances, frontend instances, player routes, and game leases.
     */
    void evictExpired();

    /**
     * Clears all stored instances, routes, leases, and epoch state (intended for tests).
     */
    void clear();
}
