package net.vekn.vtes.backend;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.slf4j.MDC;

import net.vekn.vtes.exceptions.EngineException;
import net.vekn.vtes.protocol.CreateGameRequest;
import net.vekn.vtes.protocol.CreateGameResponse;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.InboundMessageEnvelope;
import net.vekn.vtes.protocol.SubscribeGameRequest;
import net.vekn.vtes.protocol.TraceHeaders;

/**
 * REST API resource for {@code vtes-backend}, exposing health checks, game creation, client
 * subscription syncing, and inbound gameplay command execution.
 */
@Path("/api/v1/backend")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BackendResource {

    private final GameManager gameManager;

    /**
     * Constructs the backend REST resource.
     *
     * @param gameManager coordinator managing live games, leases, and snapshots, must not be null
     */
    @Inject
    public BackendResource(GameManager gameManager) {
        this.gameManager = Objects.requireNonNull(gameManager, "gameManager is null");
    }

    /**
     * Lightweight liveness endpoint returning backend instance status and loaded game count.
     *
     * @return map containing {@code status}, {@code instanceId}, and {@code activeGames}
     */
    @GET
    @Path("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "instanceId", gameManager.instanceId(),
                "activeGames", gameManager.activeGameCount());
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
        String message = error.getMessage();
        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }
        return errorResponse(status, code, message, gameId);
    }

    private static Response errorResponse(Response.Status status, String code, String message, UUID gameId) {
        return Response.status(status)
                .entity(new ErrorResponse(code, message, gameId))
                .build();
    }
}
