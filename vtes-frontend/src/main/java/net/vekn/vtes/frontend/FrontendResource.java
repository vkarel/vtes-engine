package net.vekn.vtes.frontend;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.*;
import net.vekn.vtes.service.ServiceVersion;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.MDC;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.*;

/**
 * REST API resource for {@code vtes-frontend}, exposing health checks, backend-to-client push
 * delivery, cross-frontend superseded session termination, and routed pre-game lobby endpoints.
 */
@Path("/api/v1/frontend")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FrontendResource {

    private final FrontendSessionManager sessionManager;
    private final FrontendClusterClient clusterClient;
    private final FrontendAuthConfig authConfig;
    private final ObjectMapper objectMapper;
    private final String version;

    /**
     * Constructs the frontend REST resource.
     *
     * @param sessionManager active WebSocket session manager, must not be null
     * @param clusterClient  registry and backend HTTP cluster client, must not be null
     * @param authConfig     runtime authentication feature flags, must not be null
     * @param objectMapper   Jackson mapper for redacting sensitive lobby fields, must not be null
     * @param serviceVersion base frontend service version string
     * @param buildNumber    optional CI build number
     */
    @Inject
    public FrontendResource(
            FrontendSessionManager sessionManager,
            FrontendClusterClient clusterClient,
            FrontendAuthConfig authConfig,
            ObjectMapper objectMapper,
            @ConfigProperty(name = "vtes.service.version", defaultValue = "dev") String serviceVersion,
            @ConfigProperty(name = "vtes.build.number") Optional<String> buildNumber) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.authConfig = Objects.requireNonNull(authConfig, "authConfig is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.version = ServiceVersion.format(serviceVersion, buildNumber);
    }

    /**
     * Constructs the frontend REST resource with default local auth settings and {@link ObjectMapper}
     * (intended for unit tests).
     *
     * @param sessionManager active WebSocket session manager, must not be null
     * @param clusterClient  registry and backend HTTP cluster client, must not be null
     */
    public FrontendResource(FrontendSessionManager sessionManager, FrontendClusterClient clusterClient) {
        this(
                sessionManager,
                clusterClient,
                new FrontendAuthConfig(
                        true, true, false, "", "", false, "", "", "", false, 604800, "",
                        java.time.Clock.systemUTC()),
                JsonMapper.builder().build(),
                "dev",
                Optional.empty());
    }

    /**
     * Lightweight liveness endpoint returning frontend instance status, version, and open session count.
     *
     * @return map containing {@code status}, {@code version}, {@code instanceId}, and {@code activeSessions}
     */
    @GET
    @Path("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "version", version,
                "instanceId", sessionManager.instanceId(),
                "activeSessions", sessionManager.activeSessionCount());
    }

    /**
     * Returns the running {@code vtes-frontend} gateway version together with the live
     * {@code vtes-backend} version discovered from a healthy backend instance (or {@code null}
     * if no backend is currently reachable).
     *
     * @return map containing {@code frontend} and optional {@code backend} version strings
     */
    @GET
    @Path("/version")
    public Map<String, Object> version() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("frontend", version);
        result.put("backend", resolveBackendVersion());
        return result;
    }

    private String resolveBackendVersion() {
        try {
            List<BackendInstanceRegistration> backends = clusterClient.listBackends();
            if (backends == null || backends.isEmpty()) {
                return null;
            }
            FrontendClusterClient.ProxyHttpResponse resp =
                    clusterClient.fetchBackendHealth(backends.getFirst().baseUrl());
            if (resp == null || resp.statusCode() < 200 || resp.statusCode() >= 300) {
                return null;
            }
            JsonNode root = objectMapper.readTree(resp.bodyJson());
            JsonNode versionNode = root != null ? root.get("version") : null;
            return versionNode != null && versionNode.isString() && !versionNode.asString().isBlank()
                    ? versionNode.asString()
                    : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /**
     * Lists bundled official preconstructed decks eligible for the requested
     * {@link GameLobby.DeckValidatorType} (defaults to {@link GameLobby.DeckValidatorType#STANDARD}),
     * or all bundled preconstructed decks when {@code validator=ALL}.
     *
     * @param validatorParam optional deck validator enum name or {@code ALL}
     * @return backend response containing {@link GameLobby.PreconstructedDeckSummary} list or error JSON
     */
    @GET
    @Path("/precons")
    public Response listPreconstructedDecks(@QueryParam("validator") String validatorParam) {
        Optional<GameLobby.DeckValidatorType> validatorOpt;
        try {
            validatorOpt = net.vekn.vtes.service.ErrorResponses.parseValidatorParam(validatorParam);
        } catch (IllegalArgumentException e) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_VALIDATOR",
                    "Unsupported deck validator: " + validatorParam,
                    null);
        }
        boolean all = validatorOpt.isEmpty();
        GameLobby.DeckValidatorType validatorType = validatorOpt.orElse(null);
        List<BackendInstanceRegistration> backends = clusterClient.listBackends();
        if (backends.isEmpty()) {
            return errorResponse(
                    Response.Status.SERVICE_UNAVAILABLE,
                    "NO_HEALTHY_BACKEND",
                    "No healthy backend available to list preconstructed decks",
                    null);
        }
        String backendUrl = backends.getFirst().baseUrl();
        return proxyResponse(all
                ? clusterClient.listAllPreconstructedDecks(backendUrl)
                : clusterClient.listPreconstructedDecks(backendUrl, validatorType));
    }

    /**
     * Lists lightweight card metadata for all cards registered in the engine catalog from a
     * healthy {@code vtes-backend} instance.
     *
     * @return backend response containing card summary array or error JSON
     */
    @GET
    @Path("/cards")
    public Response listCards() {
        List<BackendInstanceRegistration> backends = clusterClient.listBackends();
        if (backends.isEmpty()) {
            return errorResponse(
                    Response.Status.SERVICE_UNAVAILABLE,
                    "NO_HEALTHY_BACKEND",
                    "No healthy backend available to list cards",
                    null);
        }
        return proxyResponse(clusterClient.listCards(backends.getFirst().baseUrl()));
    }

    /**
     * Creates a custom playable scenario game on a healthy {@code vtes-backend} instance.
     *
     * @param request scenario creation payload
     * @return backend response containing {@code CreateGameResponse} or structured error JSON
     */
    @POST
    @Path("/scenarios")
    public Response createScenario(CreateScenarioRequest request) {
        if (request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_SCENARIO_REQUEST",
                    "Request body must not be null",
                    null);
        }
        List<BackendInstanceRegistration> backends = clusterClient.listBackends();
        if (backends.isEmpty()) {
            return errorResponse(
                    Response.Status.SERVICE_UNAVAILABLE,
                    "NO_HEALTHY_BACKEND",
                    "No healthy backend available to create scenario",
                    request.gameId());
        }
        return proxyResponse(clusterClient.createScenario(backends.getFirst().baseUrl(), request));
    }

    /**
     * Lists active (non-finished) persisted matches in which the authenticated player is seated so
     * they can reconnect with one click across browser restarts or backend failovers.
     *
     * @param sessionCookie optional {@code vtes_session} cookie
     * @param rawViewerId   optional {@code X-Player-Id} header (honored only when {@code guestDevEnabled} is true)
     * @return {@code 200 OK} with ordered list of {@link GameSnapshot.ActiveGameSummary}, or {@code 401}
     */
    @GET
    @Path("/games/mine")
    public Response listMyActiveGames(
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            @HeaderParam("X-Player-Id") String rawViewerId) {
        Optional<PlayerAuth.PlayerProfile> sessionProfile = resolveSessionProfile(sessionCookie);
        UUID playerId = sessionProfile.map(PlayerAuth.PlayerProfile::playerId).orElse(null);
        if (playerId == null && authConfig.guestDevEnabled()) {
            playerId = parseOptionalUuid(rawViewerId);
        }
        if (playerId == null) {
            return errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "Sign in to view your active games",
                    null);
        }
        MDC.put(TraceHeaders.MDC_PLAYER_ID, playerId.toString());
        return Response.ok(clusterClient.listPlayerActiveGames(playerId)).build();
    }

    /**
     * Lists all open pre-game lobbies currently waiting for players across live backends.
     *
     * @return {@code 200 OK} with aggregated list of open {@link GameLobby.LobbyState} instances
     */
    @GET
    @Path("/lobbies")
    public Response listOpenLobbies() {
        List<BackendInstanceRegistration> backends = clusterClient.listBackends();
        List<GameLobby.LobbyState> openLobbies = new ArrayList<>();
        for (BackendInstanceRegistration backend : backends) {
            openLobbies.addAll(clusterClient.listOpenLobbies(backend.baseUrl()));
        }
        openLobbies.sort(Comparator.comparing(lobby -> lobby.gameId().toString()));
        List<ObjectNode> redacted = new ArrayList<>(openLobbies.size());
        for (GameLobby.LobbyState lobby : openLobbies) {
            redacted.add(redactLobbyNode(objectMapper.valueToTree(lobby), null));
        }
        return Response.ok(redacted).build();
    }

    /**
     * Opens a new pre-game lobby by claiming a backend host via {@code vtes-registry} and
     * forwarding creation to that backend.
     *
     * @param request lobby creation payload
     * @return backend response containing {@link GameLobby.LobbyState} or structured error JSON
     */
    @POST
    @Path("/lobbies")
    public Response createLobby(
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            GameLobby.CreateLobbyRequest request) {
        if (request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "Request body must not be null",
                    null);
        }
        Optional<PlayerAuth.PlayerProfile> sessionProfile = resolveSessionProfile(sessionCookie);
        if (sessionProfile.isEmpty() && !authConfig.guestDevEnabled()) {
            return errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "Sign in to create a game",
                    request.gameId());
        }
        UUID effectiveHostId = sessionProfile.map(PlayerAuth.PlayerProfile::playerId)
                .orElse(request.hostExternalId());
        String effectiveHostName = sessionProfile.map(PlayerAuth.PlayerProfile::displayName)
                .orElse(request.hostName());

        UUID gameId = request.gameId() != null ? request.gameId() : UUID.randomUUID();
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, effectiveHostId.toString());
        Optional<GameRoute> route = clusterClient.claimGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.SERVICE_UNAVAILABLE,
                    "NO_HEALTHY_BACKEND",
                    "No healthy backend available for game " + gameId,
                    gameId);
        }
        GameLobby.CreateLobbyRequest normalized = new GameLobby.CreateLobbyRequest(
                gameId,
                request.gameName(),
                effectiveHostId,
                effectiveHostName,
                request.hostDeckUrl(),
                request.gameMode(),
                request.deckValidator());
        return proxyRedactedLobbyResponse(
                clusterClient.createLobby(route.get().backendBaseUrl(), normalized),
                effectiveHostId);
    }

    /**
     * Retrieves the current state snapshot of a pre-game lobby from its owning backend.
     *
     * @param gameId        target lobby UUID
     * @param rawViewerId   optional {@code X-Player-Id} header identifying the requesting player
     * @param sessionCookie optional {@code vtes_session} cookie
     * @return backend response containing {@link GameLobby.LobbyState} or {@code 404 LOBBY_NOT_FOUND}
     */
    @GET
    @Path("/lobbies/{gameId}")
    public Response getLobby(
            @PathParam("gameId") UUID gameId,
            @HeaderParam("X-Player-Id") String rawViewerId,
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie) {
        if (gameId == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param is required",
                    null);
        }
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Game " + gameId + " was not found",
                    gameId);
        }
        UUID viewerId = resolveSessionProfile(sessionCookie)
                .map(PlayerAuth.PlayerProfile::playerId)
                .orElseGet(() -> parseOptionalUuid(rawViewerId));
        return proxyRedactedLobbyResponse(
                clusterClient.getLobby(route.get().backendBaseUrl(), gameId),
                viewerId);
    }

    /**
     * Joins a player into an open pre-game lobby on its owning backend.
     *
     * @param gameId        target lobby UUID
     * @param sessionCookie optional {@code vtes_session} cookie
     * @param request       join request payload
     * @return backend response containing updated {@link GameLobby.LobbyState} or structured error JSON
     */
    @POST
    @Path("/lobbies/{gameId}/join")
    public Response joinLobby(
            @PathParam("gameId") UUID gameId,
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            GameLobby.JoinLobbyRequest request) {
        if (gameId == null || request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param and request body are required",
                    gameId);
        }
        Optional<PlayerAuth.PlayerProfile> sessionProfile = resolveSessionProfile(sessionCookie);
        if (sessionProfile.isEmpty() && !authConfig.guestDevEnabled()) {
            return errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "Sign in to join a game",
                    gameId);
        }
        UUID effectivePlayerId = sessionProfile.map(PlayerAuth.PlayerProfile::playerId)
                .orElse(request.playerExternalId());
        String effectiveName = sessionProfile.map(PlayerAuth.PlayerProfile::displayName)
                .orElse(request.name());
        GameLobby.JoinLobbyRequest normalized = new GameLobby.JoinLobbyRequest(
                effectivePlayerId, effectiveName, request.deckUrl());
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, effectivePlayerId.toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Game " + gameId + " was not found",
                    gameId);
        }
        return proxyRedactedLobbyResponse(
                clusterClient.joinLobby(route.get().backendBaseUrl(), gameId, normalized),
                effectivePlayerId);
    }

    /**
     * Submits and validates a {@code vdb.im} deck link for a seated player in an open lobby.
     *
     * @param gameId        target lobby UUID
     * @param sessionCookie optional {@code vtes_session} cookie
     * @param request       deck selection payload
     * @return backend response containing updated {@link GameLobby.LobbyState} or structured error JSON
     */
    @PUT
    @Path("/lobbies/{gameId}/deck")
    public Response selectDeck(
            @PathParam("gameId") UUID gameId,
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            GameLobby.SelectDeckRequest request) {
        if (gameId == null || request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param and request body are required",
                    gameId);
        }
        Optional<PlayerAuth.PlayerProfile> sessionProfile = resolveSessionProfile(sessionCookie);
        if (sessionProfile.isEmpty() && !authConfig.guestDevEnabled()) {
            return errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "Sign in to select a deck",
                    gameId);
        }
        UUID effectivePlayerId = sessionProfile.map(PlayerAuth.PlayerProfile::playerId)
                .orElse(request.playerExternalId());
        GameLobby.SelectDeckRequest normalized = new GameLobby.SelectDeckRequest(
                effectivePlayerId, request.deckUrl());
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, effectivePlayerId.toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Game " + gameId + " was not found",
                    gameId);
        }
        return proxyRedactedLobbyResponse(
                clusterClient.selectLobbyDeck(route.get().backendBaseUrl(), gameId, normalized),
                effectivePlayerId);
    }

    /**
     * Starts an open pre-game lobby on its owning backend once all seated players have valid decks.
     *
     * @param gameId        target lobby UUID
     * @param sessionCookie optional {@code vtes_session} cookie
     * @param request       host start request payload
     * @return backend response containing started {@link GameLobby.LobbyState} or structured error JSON
     */
    @POST
    @Path("/lobbies/{gameId}/start")
    public Response startLobby(
            @PathParam("gameId") UUID gameId,
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            GameLobby.StartLobbyRequest request) {
        if (gameId == null || request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param and request body are required",
                    gameId);
        }
        Optional<PlayerAuth.PlayerProfile> sessionProfile = resolveSessionProfile(sessionCookie);
        if (sessionProfile.isEmpty() && !authConfig.guestDevEnabled()) {
            return errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "Sign in to start a game",
                    gameId);
        }
        UUID effectiveHostId = sessionProfile.map(PlayerAuth.PlayerProfile::playerId)
                .orElse(request.hostExternalId());
        GameLobby.StartLobbyRequest normalized = new GameLobby.StartLobbyRequest(effectiveHostId);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, effectiveHostId.toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Game " + gameId + " was not found",
                    gameId);
        }
        return proxyRedactedLobbyResponse(
                clusterClient.startLobby(route.get().backendBaseUrl(), gameId, normalized),
                effectiveHostId);
    }

    private Optional<PlayerAuth.PlayerProfile> resolveSessionProfile(String sessionCookie) {
        if (sessionCookie == null || sessionCookie.isBlank()) {
            return Optional.empty();
        }
        return clusterClient.lookupSession(sessionCookie);
    }

    /**
     * Pushes a serialized {@code OutboundGameMessage} payload onto the active local WebSocket for
     * the recipient player or spectator, authorized by the per-session {@value TraceHeaders#X_DELIVERY_KEY}.
     *
     * @param deliveryKey per-session delivery key header
     * @param envelope    outbound delivery envelope from {@code vtes-backend}
     * @return {@code 204 No Content} if delivered, {@code 401 Unauthorized} if key is missing/invalid,
     * {@code 404 Not Found} if offline, or {@code 400 Bad Request}
     */
    @POST
    @Path("/deliver")
    public Response deliver(
            @HeaderParam(TraceHeaders.X_DELIVERY_KEY) String deliveryKey,
            OutboundMessageEnvelope envelope) {
        if (envelope == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_ENVELOPE",
                    "Envelope must not be null",
                    null);
        }
        MDC.put(TraceHeaders.MDC_GAME_ID, envelope.gameId().toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, envelope.recipientExternalId().toString());
        return switch (sessionManager.deliver(envelope, deliveryKey)) {
            case UNAUTHORIZED -> errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHORIZED",
                    "Invalid or missing delivery key",
                    envelope.gameId());
            case OFFLINE -> errorResponse(
                    Response.Status.NOT_FOUND,
                    "PLAYER_OFFLINE",
                    "No open WebSocket session for player " + envelope.recipientExternalId(),
                    envelope.gameId());
            case DELIVERED -> Response.noContent().build();
        };
    }

    /**
     * Closes an older local WebSocket session when {@code playerExternalId} has reconnected on
     * another frontend instance with a newer {@code supersededByEpoch}, authorized by the old
     * session's {@value TraceHeaders#X_DELIVERY_KEY}.
     *
     * @param playerExternalId  external player UUID
     * @param supersededByEpoch newer connection epoch superseding any older local socket
     * @param deliveryKey       per-session delivery key header of the superseded session
     * @return {@code 204 No Content}, {@code 401 Unauthorized} if key is missing/invalid,
     * or {@code 400 Bad Request} when parameters are invalid
     */
    @DELETE
    @Path("/sessions/{playerExternalId}")
    public Response supersedeSession(
            @PathParam("playerExternalId") UUID playerExternalId,
            @QueryParam("supersededByEpoch") Long supersededByEpoch,
            @HeaderParam(TraceHeaders.X_DELIVERY_KEY) String deliveryKey) {
        if (playerExternalId == null || supersededByEpoch == null || supersededByEpoch <= 0L) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_EPOCH",
                    "playerExternalId path param and positive supersededByEpoch query param are required",
                    null);
        }
        FrontendSessionManager.SupersedeResult result =
                sessionManager.supersedeLocalSession(playerExternalId, supersededByEpoch, deliveryKey);
        if (result == FrontendSessionManager.SupersedeResult.UNAUTHORIZED) {
            return errorResponse(
                    Response.Status.UNAUTHORIZED,
                    "UNAUTHORIZED",
                    "Invalid or missing delivery key",
                    null);
        }
        return Response.noContent().build();
    }

    private Response proxyRedactedLobbyResponse(
            FrontendClusterClient.ProxyHttpResponse response,
            UUID viewerExternalId) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return proxyResponse(response);
        }
        String redactedBody = redactLobbyJson(objectMapper, response.bodyJson(), viewerExternalId);
        return Response.status(response.statusCode())
                .type(MediaType.APPLICATION_JSON)
                .entity(redactedBody)
                .build();
    }

    static String redactLobbyJson(ObjectMapper mapper, String bodyJson, UUID viewerExternalId) {
        if (bodyJson == null || bodyJson.isBlank()) {
            return bodyJson;
        }
        try {
            JsonNode tree = mapper.readTree(bodyJson);
            if (tree instanceof ObjectNode obj) {
                redactLobbyNode(obj, viewerExternalId);
                return mapper.writeValueAsString(obj);
            }
            return bodyJson;
        } catch (Exception e) {
            return bodyJson;
        }
    }

    private static ObjectNode redactLobbyNode(ObjectNode lobbyNode, UUID viewerExternalId) {
        String viewerIdStr = viewerExternalId != null ? viewerExternalId.toString() : null;
        lobbyNode.remove("backendBaseUrl");
        JsonNode hostNode = lobbyNode.get("hostExternalId");
        if (hostNode != null && (viewerIdStr == null || !viewerIdStr.equals(hostNode.asString()))) {
            lobbyNode.remove("hostExternalId");
        }
        JsonNode seatsNode = lobbyNode.get("seats");
        if (seatsNode instanceof ArrayNode seats) {
            for (JsonNode seatElement : seats) {
                if (seatElement instanceof ObjectNode seatObj) {
                    JsonNode playerNode = seatObj.get("playerExternalId");
                    if (playerNode != null
                            && (viewerIdStr == null || !viewerIdStr.equals(playerNode.asString()))) {
                        seatObj.remove("playerExternalId");
                    }
                }
            }
        }
        return lobbyNode;
    }

    private static UUID parseOptionalUuid(String raw) {
        return net.vekn.vtes.service.ErrorResponses.parseOptionalUuid(raw);
    }

    private static Response proxyResponse(FrontendClusterClient.ProxyHttpResponse response) {
        return Response.status(response.statusCode())
                .type(MediaType.APPLICATION_JSON)
                .entity(response.bodyJson())
                .build();
    }

    private static Response errorResponse(Response.Status status, String code, String message, UUID gameId) {
        return net.vekn.vtes.service.ErrorResponses.of(status, code, message, gameId);
    }
}
