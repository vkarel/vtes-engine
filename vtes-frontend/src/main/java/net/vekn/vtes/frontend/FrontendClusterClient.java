package net.vekn.vtes.frontend;

import net.vekn.vtes.protocol.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * HTTP cluster communication boundary used by {@code vtes-frontend} to coordinate player/game
 * routing with {@code vtes-registry}, supersede stale sockets on peer {@code vtes-frontend}
 * instances, proxy pre-game lobby operations, and forward subscriptions and gameplay commands to
 * {@code vtes-backend}.
 */
public interface FrontendClusterClient {

    /**
     * Outcome classification for calls targeting a {@code vtes-backend} instance.
     */
    enum BackendStatus {
        /**
         * Backend accepted and processed the call ({@code 2xx}).
         */
        OK,
        /**
         * Backend was fenced or unreachable ({@code 409} or I/O error); caller should invalidate route and retry.
         */
        STALE_ROUTE,
        /**
         * Backend has no snapshot/route for the requested game ({@code 404}).
         */
        NOT_FOUND,
        /**
         * Backend rejected the payload as invalid ({@code 400}); retrying elsewhere will not help.
         */
        CLIENT_ERROR,
        /**
         * Backend or cluster returned another transient failure (such as {@code 5xx}).
         */
        UNAVAILABLE
    }

    /**
     * Normalized result returned from backend calls so callers can retry stale routes cleanly or
     * emit structured WebSocket error frames.
     *
     * @param status       high-level call outcome, must not be null
     * @param errorCode    optional machine-readable error code when {@code status != OK}
     * @param errorMessage optional diagnostic error message when {@code status != OK}
     */
    record BackendCallResult(BackendStatus status, String errorCode, String errorMessage) {

        /**
         * Validates non-null outcome status.
         */
        public BackendCallResult {
            Objects.requireNonNull(status, "status is null");
        }

        /**
         * Creates a successful call result.
         *
         * @return {@code OK} result
         */
        public static BackendCallResult ok() {
            return new BackendCallResult(BackendStatus.OK, null, null);
        }

        /**
         * Creates a {@link BackendStatus#STALE_ROUTE} result indicating route invalidation and retry.
         *
         * @param errorCode    diagnostic error code
         * @param errorMessage diagnostic detail message
         * @return stale-route result
         */
        public static BackendCallResult staleRoute(String errorCode, String errorMessage) {
            return new BackendCallResult(BackendStatus.STALE_ROUTE, errorCode, errorMessage);
        }

        /**
         * Creates a {@link BackendStatus#NOT_FOUND} result indicating a missing game snapshot.
         *
         * @param errorCode    diagnostic error code
         * @param errorMessage diagnostic detail message
         * @return not-found result
         */
        public static BackendCallResult notFound(String errorCode, String errorMessage) {
            return new BackendCallResult(BackendStatus.NOT_FOUND, errorCode, errorMessage);
        }

        /**
         * Creates a {@link BackendStatus#CLIENT_ERROR} result indicating a rejected client payload.
         *
         * @param errorCode    diagnostic error code
         * @param errorMessage diagnostic detail message
         * @return client-error result
         */
        public static BackendCallResult clientError(String errorCode, String errorMessage) {
            return new BackendCallResult(BackendStatus.CLIENT_ERROR, errorCode, errorMessage);
        }

        /**
         * Creates a {@link BackendStatus#UNAVAILABLE} result indicating a downstream error.
         *
         * @param errorCode    diagnostic error code
         * @param errorMessage diagnostic detail message
         * @return unavailable result
         */
        public static BackendCallResult unavailable(String errorCode, String errorMessage) {
            return new BackendCallResult(BackendStatus.UNAVAILABLE, errorCode, errorMessage);
        }
    }

    /**
     * Raw HTTP status and JSON body returned by a proxied {@code vtes-backend} REST call.
     *
     * @param statusCode HTTP status code returned by the backend (or {@code 503} on transport error)
     * @param bodyJson   serialized JSON response body, must not be null
     */
    record ProxyHttpResponse(int statusCode, String bodyJson) {

        /**
         * Validates non-null response JSON payload.
         */
        public ProxyHttpResponse {
            Objects.requireNonNull(bodyJson, "bodyJson is null");
        }
    }

    /**
     * Registers or refreshes this frontend instance heartbeat with {@code vtes-registry}.
     *
     * @param registration frontend heartbeat payload, must not be null
     */
    void registerFrontend(FrontendInstanceRegistration registration);

    /**
     * Deregisters this frontend instance from {@code vtes-registry} during shutdown.
     *
     * @param instanceId frontend instance identifier, must not be null
     */
    void unregisterFrontend(String instanceId);

    /**
     * Registers or refreshes an active client WebSocket route in {@code vtes-registry}.
     *
     * @param request player registration payload including monotonic {@code connectionEpoch}, must not be null
     * @return registration response carrying current and any superseded previous route
     */
    PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request);

    /**
     * Removes a player WebSocket route from {@code vtes-registry} if stored epoch matches
     * {@code connectionEpoch}.
     *
     * @param playerExternalId authenticated external player UUID, must not be null
     * @param connectionEpoch  session epoch being closed
     */
    void unregisterPlayer(UUID playerExternalId, long connectionEpoch);

    /**
     * Looks up the currently assigned {@code vtes-backend} route for {@code gameId} without claiming.
     *
     * @param gameId target game UUID, must not be null
     * @return optional active game route
     */
    Optional<GameRoute> findGame(UUID gameId);

    /**
     * Atomically retrieves or claims a {@code vtes-backend} host route for {@code gameId}.
     *
     * @param gameId target game UUID, must not be null
     * @return optional assigned game route, or empty if no backend is available
     */
    Optional<GameRoute> claimGame(UUID gameId);

    /**
     * Atomically retrieves or fails over a {@code vtes-backend} host route for {@code gameId},
     * optionally reporting {@code failedBackendId} as unreachable so the registry immediately
     * reassigns the lease to a healthy peer.
     *
     * @param gameId          target game UUID, must not be null
     * @param failedBackendId optional unreachable backend instance ID, may be null
     * @return optional assigned game route, or empty if no backend is available
     */
    default Optional<GameRoute> claimGame(UUID gameId, String failedBackendId) {
        return claimGame(gameId);
    }

    /**
     * Notifies a peer {@code vtes-frontend} instance to close a superseded WebSocket session for
     * {@code playerExternalId}.
     *
     * @param frontendBaseUrl   reachable HTTP base URL of the peer frontend, must not be null
     * @param playerExternalId  external player UUID, must not be null
     * @param supersededByEpoch newer connection epoch superseding the remote socket
     * @param deliveryKey       per-session secret key authorizing termination of the old socket, must not be null
     */
    void supersedeRemoteSession(
            String frontendBaseUrl,
            UUID playerExternalId,
            long supersededByEpoch,
            String deliveryKey);

    /**
     * Sends a client game subscription request to the owning {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param request        subscription parameters, must not be null
     * @return normalized backend call outcome
     */
    BackendCallResult subscribeGame(String backendBaseUrl, SubscribeGameRequest request);

    /**
     * Detaches a client viewer from spectator updates on the specified {@code vtes-backend}.
     *
     * @param backendBaseUrl   reachable HTTP base URL of the target backend, must not be null
     * @param gameId           target game UUID, must not be null
     * @param playerExternalId external viewer UUID, must not be null
     */
    void unsubscribeGame(String backendBaseUrl, UUID gameId, UUID playerExternalId);

    /**
     * Forwards a client gameplay message envelope to the owning {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param envelope       inbound message envelope carrying raw payload JSON, must not be null
     * @return normalized backend call outcome
     */
    BackendCallResult sendInboundMessage(String backendBaseUrl, InboundMessageEnvelope envelope);

    /**
     * Lists all currently live, unexpired {@code vtes-backend} instances from {@code vtes-registry}.
     *
     * @return list of registered backend instances
     */
    List<BackendInstanceRegistration> listBackends();

    /**
     * Retrieves all open pre-game lobbies currently hosted on the specified {@code vtes-backend}.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @return list of open {@link GameLobby.LobbyState} instances (empty if backend is unreachable)
     */
    List<GameLobby.LobbyState> listOpenLobbies(String backendBaseUrl);

    /**
     * Retrieves all bundled preconstructed decks legal under the specified validator type from a
     * {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param validator      target deck validator type, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse listPreconstructedDecks(String backendBaseUrl, GameLobby.DeckValidatorType validator);

    /**
     * Retrieves all bundled preconstructed decks regardless of format validator from a
     * {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    default ProxyHttpResponse listAllPreconstructedDecks(String backendBaseUrl) {
        return listPreconstructedDecks(backendBaseUrl, GameLobby.DeckValidatorType.STANDARD);
    }

    /**
     * Retrieves lightweight card metadata for all cards registered in the engine catalog from a
     * {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    default ProxyHttpResponse listCards(String backendBaseUrl) {
        return new ProxyHttpResponse(503, "{\"code\":\"UNAVAILABLE\",\"message\":\"Card catalog not supported\"}");
    }

    /**
     * Proxies a custom scenario creation request to a healthy {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param request        scenario creation payload, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse createScenario(String backendBaseUrl, CreateScenarioRequest request);

    /**
     * Proxies a pre-game lobby creation request to the claimed {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param request        lobby creation payload, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse createLobby(String backendBaseUrl, GameLobby.CreateLobbyRequest request);

    /**
     * Proxies a pre-game lobby state lookup to the owning {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param gameId         target lobby UUID, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse getLobby(String backendBaseUrl, UUID gameId);

    /**
     * Proxies a player join request for an open lobby to the owning {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param gameId         target lobby UUID, must not be null
     * @param request        join request payload, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse joinLobby(String backendBaseUrl, UUID gameId, GameLobby.JoinLobbyRequest request);

    /**
     * Proxies a {@code vdb.im} deck selection request to the owning {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param gameId         target lobby UUID, must not be null
     * @param request        deck selection payload, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse selectLobbyDeck(String backendBaseUrl, UUID gameId, GameLobby.SelectDeckRequest request);

    /**
     * Proxies a host lobby start command to the owning {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @param gameId         target lobby UUID, must not be null
     * @param request        host start payload, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    ProxyHttpResponse startLobby(String backendBaseUrl, UUID gameId, GameLobby.StartLobbyRequest request);

    /**
     * Fetches the health/version payload from a {@code vtes-backend} instance.
     *
     * @param backendBaseUrl reachable HTTP base URL of the target backend, must not be null
     * @return raw HTTP status and JSON body returned by the backend
     */
    default ProxyHttpResponse fetchBackendHealth(String backendBaseUrl) {
        return new ProxyHttpResponse(503, "{}");
    }

    /**
     * Registers a new local username + password account in {@code vtes-registry}.
     *
     * @param request registration payload, must not be null
     * @return raw HTTP status and JSON body returned by {@code vtes-registry}
     */
    default ProxyHttpResponse registerAccount(PlayerAuth.RegisterRequest request) {
        return new ProxyHttpResponse(503, "{\"code\":\"AUTH_UNAVAILABLE\",\"message\":\"Auth service unavailable\"}");
    }

    /**
     * Authenticates a local username + password account in {@code vtes-registry}.
     *
     * @param request login credentials, must not be null
     * @return raw HTTP status and JSON body returned by {@code vtes-registry}
     */
    default ProxyHttpResponse loginAccount(PlayerAuth.LoginRequest request) {
        return new ProxyHttpResponse(503, "{\"code\":\"AUTH_UNAVAILABLE\",\"message\":\"Auth service unavailable\"}");
    }

    /**
     * Creates a server-backed guest account and session in {@code vtes-registry}.
     *
     * @param request guest display name request, must not be null
     * @return raw HTTP status and JSON body returned by {@code vtes-registry}
     */
    default ProxyHttpResponse loginAsGuest(PlayerAuth.GuestLoginRequest request) {
        return new ProxyHttpResponse(503, "{\"code\":\"AUTH_UNAVAILABLE\",\"message\":\"Auth service unavailable\"}");
    }

    /**
     * Resolves or creates a player account for a verified OAuth2/OIDC identity in
     * {@code vtes-registry}.
     *
     * @param request verified OAuth login payload, must not be null
     * @return raw HTTP status and JSON body returned by {@code vtes-registry}
     */
    default ProxyHttpResponse loginWithOAuth(PlayerAuth.OAuthLoginRequest request) {
        return new ProxyHttpResponse(503, "{\"code\":\"AUTH_UNAVAILABLE\",\"message\":\"Auth service unavailable\"}");
    }

    /**
     * Resolves an opaque session cookie token via {@code vtes-registry}.
     *
     * @param sessionToken opaque session token, must not be null
     * @return authenticated player profile, or empty if invalid/expired/unreachable
     */
    default Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionToken) {
        return Optional.empty();
    }

    /**
     * Revokes an opaque session token via {@code vtes-registry}.
     *
     * @param sessionToken opaque session token, must not be null
     */
    default void logoutSession(String sessionToken) {
        // Default no-op for test stubs
    }

    /**
     * Lists active (non-finished) persisted matches in which {@code playerId} is seated from
     * {@code vtes-registry}.
     *
     * @param playerId canonical external player UUID, must not be null
     * @return immutable list of active game summaries
     */
    default List<GameSnapshot.ActiveGameSummary> listPlayerActiveGames(UUID playerId) {
        return List.of();
    }

    /**
     * Fetches the current online player roster and recent lobby chat messages from
     * {@code vtes-registry}.
     *
     * @param sinceId optional lower bound message ID ({@code 0} for full retained history)
     * @return current community state
     */
    default LobbyChat.CommunityState getCommunityState(long sinceId) {
        return new LobbyChat.CommunityState(List.of(), List.of());
    }

    /**
     * Sends an authenticated player's online presence heartbeat to {@code vtes-registry}.
     *
     * @param request heartbeat payload, must not be null
     * @return updated community state
     */
    default LobbyChat.CommunityState sendCommunityHeartbeat(LobbyChat.PresenceHeartbeatRequest request) {
        return new LobbyChat.CommunityState(List.of(), List.of());
    }

    /**
     * Posts a lobby chat message to {@code vtes-registry}.
     *
     * @param request chat send payload, must not be null
     * @return raw HTTP status and JSON body returned by {@code vtes-registry}
     */
    default ProxyHttpResponse postCommunityChat(LobbyChat.SendChatRequest request) {
        return new ProxyHttpResponse(503, "{\"code\":\"COMMUNITY_UNAVAILABLE\",\"message\":\"Chat unavailable\"}");
    }

    /**
     * Immediately removes a player from the online roster in {@code vtes-registry}.
     *
     * @param playerId player UUID, must not be null
     */
    default void removeCommunityPresence(UUID playerId) {
        // Default no-op for test stubs
    }
}
