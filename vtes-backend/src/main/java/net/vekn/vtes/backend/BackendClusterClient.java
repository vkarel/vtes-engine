package net.vekn.vtes.backend;

import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRoute;

/**
 * HTTP client boundary used by {@code vtes-backend} to coordinate with {@code vtes-registry}
 * and push outbound game messages directly to {@code vtes-frontend} instances.
 */
public interface BackendClusterClient {

    /**
     * Registers or heartbeats this backend instance with {@code vtes-registry}.
     *
     * @param registration backend heartbeat payload, must not be null
     */
    void registerBackend(BackendInstanceRegistration registration);

    /**
     * Deregisters this backend instance from {@code vtes-registry} during clean shutdown.
     *
     * @param instanceId backend instance identifier, must not be null
     */
    void unregisterBackend(String instanceId);

    /**
     * Atomically claims or retrieves a live game route from {@code vtes-registry}.
     *
     * @param gameId             target game UUID, must not be null
     * @param preferredBackendId optional preferred backend instance identifier
     * @param leaseTtlMs         requested lease TTL in milliseconds ({@code >= 0})
     * @return optional assigned game route, or empty if no backend could host the game
     */
    Optional<GameRoute> claimGame(UUID gameId, String preferredBackendId, long leaseTtlMs);

    /**
     * Renews an active lease in {@code vtes-registry}.
     *
     * @param gameId  target game UUID, must not be null
     * @param request renewal payload specifying instance ID and epoch, must not be null
     * @return optional updated route when renewed, or empty when missing/fenced ({@code 404}/{@code 409})
     */
    Optional<GameRoute> renewLease(UUID gameId, LeaseRenewalRequest request);

    /**
     * Releases a game lease held by this backend instance if still matching {@code leaseEpoch}.
     *
     * @param gameId            target game UUID, must not be null
     * @param backendInstanceId owning backend instance ID, must not be null
     * @param leaseEpoch        fencing epoch held by this backend
     */
    void releaseGame(UUID gameId, String backendInstanceId, long leaseEpoch);

    /**
     * Resolves the {@code vtes-frontend} route currently holding {@code playerExternalId}.
     *
     * @param playerExternalId external player or spectator UUID, must not be null
     * @return optional active player route, or empty if offline/not found
     */
    Optional<PlayerRoute> findPlayer(UUID playerExternalId);

    /**
     * Delivers an outbound game state envelope to the target {@code vtes-frontend} HTTP endpoint.
     *
     * @param frontendBaseUrl reachable internal base URL of the target frontend instance
     * @param deliveryKey     per-session secret key authorizing delivery, must not be null
     * @param envelope        serialized outbound message envelope, must not be null
     * @return {@code true} if delivered ({@code 2xx}); {@code false} if unauthorized, offline ({@code 404}), or unreachable
     */
    boolean deliverToFrontend(String frontendBaseUrl, String deliveryKey, OutboundMessageEnvelope envelope);
}
