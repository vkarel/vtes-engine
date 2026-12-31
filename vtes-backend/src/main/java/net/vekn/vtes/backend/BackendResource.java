package net.vekn.vtes.backend;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.exceptions.EngineException;
import net.vekn.vtes.protocol.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.MDC;

import java.util.*;

/**
 * REST API resource for {@code vtes-backend}, exposing health checks, pre-game multi-player
 * lobby management, game creation, client subscription syncing, and inbound gameplay command
 * execution.
 */
@Path("/api/v1/backend")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BackendResource {

    private final GameManager gameManager;
    private final GameLobbyManager lobbyManager;
    private final boolean scenariosEnabled;
    private final String version;

    /**
     * Constructs the backend REST resource.
     *
     * @param gameManager      coordinator managing live games, leases, and snapshots, must not be null
     * @param lobbyManager     coordinator managing pre-game setup lobbies, must not be null
     * @param scenariosEnabled whether {@code POST /api/v1/backend/scenarios} is enabled
     * @param serviceVersion   base backend version string
     * @param buildNumber      optional CI build number
     */
    @Inject
    public BackendResource(
            GameManager gameManager,
            GameLobbyManager lobbyManager,
            @ConfigProperty(name = "vtes.backend.scenarios-enabled", defaultValue = "true") boolean scenariosEnabled,
            @ConfigProperty(name = "vtes.service.version", defaultValue = "dev") String serviceVersion,
            @ConfigProperty(name = "vtes.build.number") Optional<String> buildNumber) {
        this.gameManager = Objects.requireNonNull(gameManager, "gameManager is null");
        this.lobbyManager = Objects.requireNonNull(lobbyManager, "lobbyManager is null");
        this.scenariosEnabled = scenariosEnabled;
        this.version = net.vekn.vtes.service.ServiceVersion.format(serviceVersion, buildNumber);
    }

    /**
     * Constructs the backend REST resource with default version (intended for unit tests).
     *
     * @param gameManager      coordinator managing live games, leases, and snapshots, must not be null
     * @param lobbyManager     coordinator managing pre-game setup lobbies, must not be null
     * @param scenariosEnabled whether {@code POST /api/v1/backend/scenarios} is enabled
     */
    public BackendResource(GameManager gameManager, GameLobbyManager lobbyManager, boolean scenariosEnabled) {
        this(gameManager, lobbyManager, scenariosEnabled, "dev", Optional.empty());
    }

    /**
     * Constructs the backend REST resource with scenario creation enabled (intended for unit tests).
     *
     * @param gameManager  coordinator managing live games, leases, and snapshots, must not be null
     * @param lobbyManager coordinator managing pre-game setup lobbies, must not be null
     */
    public BackendResource(GameManager gameManager, GameLobbyManager lobbyManager) {
        this(gameManager, lobbyManager, true, "dev", Optional.empty());
    }

    /**
     * Lightweight liveness endpoint returning backend instance status, version, and loaded game count.
     *
     * @return map containing {@code status}, {@code version}, {@code instanceId}, and {@code activeGames}
     */
    @GET
    @Path("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "version", version,
                "instanceId", gameManager.instanceId(),
                "activeGames", gameManager.activeGameCount());
    }

    /**
     * Lists all bundled official preconstructed decks eligible for the requested
     * {@link GameLobby.DeckValidatorType} (defaults to {@link GameLobby.DeckValidatorType#STANDARD}),
     * or all bundled preconstructed decks when {@code validator=ALL}.
     *
     * @param validatorParam optional deck validator enum name or {@code ALL}
     * @return {@code 200 OK} with list of {@link GameLobby.PreconstructedDeckSummary}, or {@code 400 Bad Request}
     */
    @GET
    @Path("/precons")
    public Response listPreconstructedDecks(@QueryParam("validator") String validatorParam) {
        try {
            return net.vekn.vtes.service.ErrorResponses.parseValidatorParam(validatorParam)
                    .map(validatorType -> Response.ok(lobbyManager.listPreconstructedDecks(validatorType)).build())
                    .orElseGet(() -> Response.ok(lobbyManager.listAllPreconstructedDecks()).build());
        } catch (IllegalArgumentException e) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_VALIDATOR",
                    "Unsupported deck validator: " + validatorParam,
                    null);
        }
    }

    /**
     * Lists lightweight card metadata for all cards registered in the engine catalog as a local
     * fallback when external KRCG data is slow or unavailable.
     *
     * @return {@code 200 OK} with list of card summary objects
     */
    @GET
    @Path("/cards")
    public Response listCards() {
        return Response.ok(gameManager.listCards()).build();
    }

    /**
     * Creates a custom playable scenario game with explicit phase, active player, player
     * attributes, and card/minion placements.
     *
     * @param request scenario creation payload
     * @return {@code 201 Created} with {@link CreateGameResponse}, or structured error response
     */
    @POST
    @Path("/scenarios")
    public Response createScenario(CreateScenarioRequest request) {
        if (!scenariosEnabled) {
            return errorResponse(
                    Response.Status.FORBIDDEN,
                    "SCENARIOS_DISABLED",
                    "Scenario creation is disabled on this server",
                    request != null ? request.gameId() : null);
        }
        if (request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_SCENARIO_REQUEST",
                    "Request body must not be null",
                    null);
        }
        if (request.gameId() != null) {
            MDC.put(TraceHeaders.MDC_GAME_ID, request.gameId().toString());
        }
        try {
            CreateGameResponse created = gameManager.createScenario(request);
            MDC.put(TraceHeaders.MDC_GAME_ID, created.gameId().toString());
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException | NoSuchElementException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_SCENARIO_REQUEST", e, request.gameId());
        } catch (IllegalStateException e) {
            return errorResponse(Response.Status.SERVICE_UNAVAILABLE, "NO_HEALTHY_BACKEND", e, request.gameId());
        }
    }

    /**
     * Lists all open pre-game lobbies currently hosted on this backend.
     *
     * @return {@code 200 OK} with list of open {@link GameLobby.LobbyState}
     */
    @GET
    @Path("/lobbies")
    public Response listOpenLobbies() {
        return Response.ok(lobbyManager.listOpenLobbies()).build();
    }

    /**
     * Opens a new pre-game multi-player lobby, claims its initial registry lease, seats the host,
     * and validates any host {@code vdb.im} deck link.
     *
     * @param request lobby creation payload
     * @return {@code 201 Created} with {@link GameLobby.LobbyState}, or structured error response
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
        if (request.gameId() != null) {
            MDC.put(TraceHeaders.MDC_GAME_ID, request.gameId().toString());
        }
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.hostExternalId().toString());
        try {
            GameLobby.LobbyState state = lobbyManager.createLobby(request);
            MDC.put(TraceHeaders.MDC_GAME_ID, state.gameId().toString());
            return Response.status(Response.Status.CREATED).entity(state).build();
        } catch (GameLobbyManager.LobbyConflictException e) {
            return errorResponse(Response.Status.CONFLICT, "LOBBY_CONFLICT", e, request.gameId());
        } catch (VdbDeckResolver.VdbUnavailableException e) {
            return errorResponse(Response.Status.BAD_GATEWAY, "VDB_UNAVAILABLE", e, request.gameId());
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_LOBBY_REQUEST", e, request.gameId());
        } catch (IllegalStateException e) {
            return errorResponse(Response.Status.SERVICE_UNAVAILABLE, "NO_HEALTHY_BACKEND", e, request.gameId());
        }
    }

    /**
     * Returns the current state snapshot of an existing lobby.
     *
     * @param gameId target lobby UUID
     * @return {@code 200 OK} with {@link GameLobby.LobbyState}, or {@code 404 LOBBY_NOT_FOUND}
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
        try {
            return Response.ok(lobbyManager.getLobby(gameId)).build();
        } catch (GameLobbyManager.LobbyNotFoundException e) {
            return errorResponse(Response.Status.NOT_FOUND, "LOBBY_NOT_FOUND", e, gameId);
        }
    }

    /**
     * Joins a player into an open pre-game lobby and optionally validates their initial
     * {@code vdb.im} deck link.
     *
     * @param gameId  target lobby UUID
     * @param request join request payload
     * @return {@code 200 OK} with updated {@link GameLobby.LobbyState}, or structured error response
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
        try {
            return Response.ok(lobbyManager.joinLobby(gameId, request)).build();
        } catch (GameLobbyManager.LobbyNotFoundException e) {
            return errorResponse(Response.Status.NOT_FOUND, "LOBBY_NOT_FOUND", e, gameId);
        } catch (GameLobbyManager.LobbyConflictException e) {
            return errorResponse(Response.Status.CONFLICT, "LOBBY_CONFLICT", e, gameId);
        } catch (VdbDeckResolver.VdbUnavailableException e) {
            return errorResponse(Response.Status.BAD_GATEWAY, "VDB_UNAVAILABLE", e, gameId);
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_LOBBY_REQUEST", e, gameId);
        }
    }

    /**
     * Submits and validates a {@code vdb.im} deck link for a seated player in an open lobby.
     *
     * @param gameId  target lobby UUID
     * @param request deck selection payload
     * @return {@code 200 OK} with updated {@link GameLobby.LobbyState}, or structured error response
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
        try {
            return Response.ok(lobbyManager.selectDeck(gameId, request)).build();
        } catch (GameLobbyManager.LobbyNotFoundException e) {
            return errorResponse(Response.Status.NOT_FOUND, "LOBBY_NOT_FOUND", e, gameId);
        } catch (GameLobbyManager.LobbyConflictException e) {
            return errorResponse(Response.Status.CONFLICT, "LOBBY_CONFLICT", e, gameId);
        } catch (VdbDeckResolver.VdbUnavailableException e) {
            return errorResponse(Response.Status.BAD_GATEWAY, "VDB_UNAVAILABLE", e, gameId);
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_LOBBY_REQUEST", e, gameId);
        }
    }

    /**
     * Initializes the VTES match once all seated players in the lobby have chosen valid decks.
     *
     * @param gameId  target lobby UUID
     * @param request host start request payload
     * @return {@code 200 OK} with {@link GameLobby.LobbyState} ({@code status = STARTED}), or error response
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
        try {
            return Response.ok(lobbyManager.startLobby(gameId, request)).build();
        } catch (GameLobbyManager.LobbyNotFoundException e) {
            return errorResponse(Response.Status.NOT_FOUND, "LOBBY_NOT_FOUND", e, gameId);
        } catch (GameLobbyManager.LobbyForbiddenException e) {
            return errorResponse(Response.Status.FORBIDDEN, "LOBBY_FORBIDDEN", e, gameId);
        } catch (GameLobbyManager.LobbyConflictException e) {
            return errorResponse(Response.Status.CONFLICT, "LOBBY_CONFLICT", e, gameId);
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_LOBBY_REQUEST", e, gameId);
        }
    }

    /**
     * Creates a new VTES match, claims its initial lease in {@code vtes-registry}, and persists the
     * initial snapshot to {@link GameStore}.
     *
     * @param request game creation payload with seated players and decks
     * @return {@code 201 Created} with {@link CreateGameResponse}, or error response on invalid input / claim failure
     */
    @POST
    @Path("/games")
    public Response createGame(CreateGameRequest request) {
        if (request == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_REQUEST",
                    "Request body must not be null",
                    null);
        }
        if (request.gameId() != null) {
            MDC.put(TraceHeaders.MDC_GAME_ID, request.gameId().toString());
        }
        try {
            CreateGameResponse response = gameManager.createGame(request);
            MDC.put(TraceHeaders.MDC_GAME_ID, response.gameId().toString());
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (VdbDeckResolver.VdbUnavailableException e) {
            return errorResponse(Response.Status.BAD_GATEWAY, "VDB_UNAVAILABLE", e, request.gameId());
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_GAME_REQUEST", e, request.gameId());
        } catch (GameStore.StaleLeaseException e) {
            return errorResponse(Response.Status.CONFLICT, "STALE_LEASE", e, request.gameId());
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("claim registry lease")) {
                return errorResponse(Response.Status.SERVICE_UNAVAILABLE, "NO_HEALTHY_BACKEND", e, request.gameId());
            }
            return errorResponse(Response.Status.CONFLICT, "GAME_ALREADY_EXISTS", e, request.gameId());
        }
    }

    /**
     * Subscribes a player or spectator to {@code gameId}, triggering an immediate
     * {@code ClientSerializationMode.ALL} state snapshot push.
     *
     * @param gameId  target game UUID
     * @param request subscription parameters matching {@code gameId}
     * @return {@code 204 No Content}, or structured {@code 400}/{@code 404}/{@code 409} error response
     */
    @POST
    @Path("/games/{gameId}/subscribe")
    public Response subscribe(
            @PathParam("gameId") UUID gameId,
            SubscribeGameRequest request) {
        if (gameId == null || request == null || !gameId.equals(request.gameId())) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_SUBSCRIPTION",
                    "Path gameId must match subscription request gameId",
                    gameId);
        }
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.playerExternalId().toString());
        try {
            gameManager.subscribe(request);
            return Response.noContent().build();
        } catch (GameStore.GameNotFoundException e) {
            return errorResponse(Response.Status.NOT_FOUND, "GAME_NOT_FOUND", e, gameId);
        } catch (GameStore.StaleLeaseException e) {
            return errorResponse(Response.Status.CONFLICT, "STALE_LEASE", e, gameId);
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_SUBSCRIPTION", e, gameId);
        }
    }

    /**
     * Unsubscribes a spectator from incremental updates for {@code gameId}.
     *
     * @param gameId           target game UUID
     * @param playerExternalId external viewer UUID
     * @return {@code 204 No Content}, or {@code 400 Bad Request} when parameters are missing
     */
    @POST
    @Path("/games/{gameId}/unsubscribe")
    public Response unsubscribe(
            @PathParam("gameId") UUID gameId,
            @QueryParam("playerExternalId") UUID playerExternalId) {
        if (gameId == null || playerExternalId == null) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_UNSUBSCRIBE",
                    "gameId path param and playerExternalId query param are required",
                    gameId);
        }
        gameManager.unsubscribe(gameId, playerExternalId);
        return Response.noContent().build();
    }

    /**
     * Executes a client {@code InboundGameMessage} on {@code gameId}, drains the event queue,
     * persists the snapshot with lease fencing, and broadcasts {@code DIRTY} updates.
     *
     * @param gameId   target game UUID
     * @param envelope inbound command envelope from {@code vtes-frontend}
     * @return {@code 204 No Content}, or structured {@code 400}/{@code 404}/{@code 409} error response
     */
    @POST
    @Path("/games/{gameId}/messages")
    public Response receiveMessage(
            @PathParam("gameId") UUID gameId,
            InboundMessageEnvelope envelope) {
        if (gameId == null || envelope == null || !gameId.equals(envelope.gameId())) {
            return errorResponse(
                    Response.Status.BAD_REQUEST,
                    "INVALID_MESSAGE",
                    "Path gameId must match message envelope gameId",
                    gameId);
        }
        MDC.put(TraceHeaders.MDC_PLAYER_ID, envelope.playerExternalId().toString());
        try {
            gameManager.handleInboundMessage(envelope);
            return Response.noContent().build();
        } catch (GameStore.GameNotFoundException e) {
            return errorResponse(Response.Status.NOT_FOUND, "GAME_NOT_FOUND", e, gameId);
        } catch (GameStore.StaleLeaseException e) {
            return errorResponse(Response.Status.CONFLICT, "STALE_LEASE", e, gameId);
        } catch (IllegalArgumentException | EngineException e) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_MESSAGE", e, gameId);
        }
    }

    private static Response errorResponse(Response.Status status, String code, Throwable error, UUID gameId) {
        return net.vekn.vtes.service.ErrorResponses.of(status, code, error, gameId);
    }

    private static Response errorResponse(Response.Status status, String code, String message, UUID gameId) {
        return net.vekn.vtes.service.ErrorResponses.of(status, code, message, gameId);
    }
}
