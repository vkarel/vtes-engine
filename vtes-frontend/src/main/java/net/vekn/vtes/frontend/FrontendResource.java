package net.vekn.vtes.frontend;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.slf4j.MDC;

import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.CreateScenarioRequest;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.GameLobby;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.TraceHeaders;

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

    /**
     * Constructs the frontend REST resource.
     *
     * @param sessionManager active WebSocket session manager, must not be null
     * @param clusterClient  registry and backend HTTP cluster client, must not be null
     */
    @Inject
    public FrontendResource(FrontendSessionManager sessionManager, FrontendClusterClient clusterClient) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
    }

    /**
     * Lightweight liveness endpoint returning frontend instance status and open session count.
     *
     * @return map containing {@code status}, {@code instanceId}, and {@code activeSessions}
     */
    @GET
    @Path("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "instanceId", sessionManager.instanceId(),
                "activeSessions", sessionManager.activeSessionCount());
    }

    /**
     * Lists bundled official preconstructed decks eligible for the requested
     * {@link GameLobby.DeckValidatorType} (defaults to {@link GameLobby.DeckValidatorType#STANDARD}).
     *
     * @param validatorParam optional deck validator enum name
     * @return backend response containing {@link GameLobby.PreconstructedDeckSummary} list or error JSON
     */
    @GET
    @Path("/precons")
    public Response listPreconstructedDecks(@QueryParam("validator") String validatorParam) {
        GameLobby.DeckValidatorType validatorType;
        if (validatorParam == null || validatorParam.isBlank()) {
            validatorType = GameLobby.DeckValidatorType.STANDARD;
        } else {
            try {
                validatorType = GameLobby.DeckValidatorType.valueOf(validatorParam.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                return errorResponse(
                        Response.Status.BAD_REQUEST,
                        "INVALID_VALIDATOR",
                        "Unsupported deck validator: " + validatorParam,
                        null);
            }
        }
        List<BackendInstanceRegistration> backends = clusterClient.listBackends();
        if (backends.isEmpty()) {
            return errorResponse(
                    Response.Status.SERVICE_UNAVAILABLE,
                    "NO_HEALTHY_BACKEND",
                    "No healthy backend available to list preconstructed decks",
                    null);
        }
        return proxyResponse(clusterClient.listPreconstructedDecks(backends.getFirst().baseUrl(), validatorType));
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
        return Response.ok(openLobbies).build();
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
    public Response createLobby(GameLobby.CreateLobbyRequest request) {
        if (request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "Request body must not be null",
                    null);
        }
        UUID gameId = request.gameId() != null ? request.gameId() : UUID.randomUUID();
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.hostExternalId().toString());
        Optional<GameRoute> route = clusterClient.claimGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.SERVICE_UNAVAILABLE,
                    "NO_HEALTHY_BACKEND",
                    "No healthy backend available for lobby " + gameId,
                    gameId);
        }
        GameLobby.CreateLobbyRequest normalized = request.gameId() != null
                ? request
                : new GameLobby.CreateLobbyRequest(
                        gameId,
                        request.hostExternalId(),
                        request.hostName(),
                        request.hostDeckUrl(),
                        request.gameMode(),
                        request.deckValidator());
        return proxyResponse(clusterClient.createLobby(route.get().backendBaseUrl(), normalized));
    }

    /**
     * Retrieves the current state snapshot of a pre-game lobby from its owning backend.
     *
     * @param gameId target lobby UUID
     * @return backend response containing {@link GameLobby.LobbyState} or {@code 404 LOBBY_NOT_FOUND}
     */
    @GET
    @Path("/lobbies/{gameId}")
    public Response getLobby(@PathParam("gameId") UUID gameId) {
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
                    "Lobby " + gameId + " was not found",
                    gameId);
        }
        return proxyResponse(clusterClient.getLobby(route.get().backendBaseUrl(), gameId));
    }

    /**
     * Joins a player into an open pre-game lobby on its owning backend.
     *
     * @param gameId  target lobby UUID
     * @param request join request payload
     * @return backend response containing updated {@link GameLobby.LobbyState} or structured error JSON
     */
    @POST
    @Path("/lobbies/{gameId}/join")
    public Response joinLobby(
            @PathParam("gameId") UUID gameId,
            GameLobby.JoinLobbyRequest request) {
        if (gameId == null || request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param and request body are required",
                    gameId);
        }
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.playerExternalId().toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Lobby " + gameId + " was not found",
                    gameId);
        }
        return proxyResponse(clusterClient.joinLobby(route.get().backendBaseUrl(), gameId, request));
    }

    /**
     * Submits and validates a {@code vdb.im} deck link for a seated player in an open lobby.
     *
     * @param gameId  target lobby UUID
     * @param request deck selection payload
     * @return backend response containing updated {@link GameLobby.LobbyState} or structured error JSON
     */
    @PUT
    @Path("/lobbies/{gameId}/deck")
    public Response selectDeck(
            @PathParam("gameId") UUID gameId,
            GameLobby.SelectDeckRequest request) {
        if (gameId == null || request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param and request body are required",
                    gameId);
        }
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.playerExternalId().toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Lobby " + gameId + " was not found",
                    gameId);
        }
        return proxyResponse(clusterClient.selectLobbyDeck(route.get().backendBaseUrl(), gameId, request));
    }

    /**
     * Starts an open pre-game lobby on its owning backend once all seated players have valid decks.
     *
     * @param gameId  target lobby UUID
     * @param request host start request payload
     * @return backend response containing started {@link GameLobby.LobbyState} or structured error JSON
     */
    @POST
    @Path("/lobbies/{gameId}/start")
    public Response startLobby(
            @PathParam("gameId") UUID gameId,
            GameLobby.StartLobbyRequest request) {
        if (gameId == null || request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_LOBBY_REQUEST",
                    "gameId path param and request body are required",
                    gameId);
        }
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.hostExternalId().toString());
        Optional<GameRoute> route = clusterClient.findGame(gameId);
        if (route.isEmpty()) {
            return errorResponse(
                    Response.Status.NOT_FOUND,
                    "LOBBY_NOT_FOUND",
                    "Lobby " + gameId + " was not found",
                    gameId);
        }
        return proxyResponse(clusterClient.startLobby(route.get().backendBaseUrl(), gameId, request));
    }

    /**
     * Pushes a serialized {@code OutboundGameMessage} payload onto the active local WebSocket for
     * the recipient player or spectator, authorized by the per-session {@value TraceHeaders#X_DELIVERY_KEY}.
     *
     * @param deliveryKey per-session delivery key header
     * @param envelope    outbound delivery envelope from {@code vtes-backend}
     * @return {@code 204 No Content} if delivered, {@code 401 Unauthorized} if key is missing/invalid,
     *         {@code 404 Not Found} if offline, or {@code 400 Bad Request}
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
     *         or {@code 400 Bad Request} when parameters are invalid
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

    private static Response proxyResponse(FrontendClusterClient.ProxyHttpResponse response) {
        return Response.status(response.statusCode())
                .type(MediaType.APPLICATION_JSON)
                .entity(response.bodyJson())
                .build();
    }

    private static Response errorResponse(Response.Status status, String code, String message, UUID gameId) {
        return Response.status(status)
                .entity(new ErrorResponse(code, message, gameId))
                .build();
    }
}
