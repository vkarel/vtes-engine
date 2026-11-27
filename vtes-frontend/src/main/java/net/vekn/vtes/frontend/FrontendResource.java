package net.vekn.vtes.frontend;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.slf4j.MDC;

import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.TraceHeaders;

/**
 * REST API resource for {@code vtes-frontend}, exposing health checks, backend-to-client push
 * delivery, and cross-frontend superseded session termination.
 */
@Path("/api/v1/frontend")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FrontendResource {

    private final FrontendSessionManager sessionManager;

    /**
     * Constructs the frontend REST resource.
     *
     * @param sessionManager active WebSocket session manager, must not be null
     */
    @Inject
    public FrontendResource(FrontendSessionManager sessionManager) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager is null");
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
     * Pushes a serialized {@code OutboundGameMessage} payload onto the active local WebSocket for
     * the recipient player or spectator.
     *
     * @param envelope outbound delivery envelope from {@code vtes-backend}
     * @return {@code 204 No Content} if delivered, {@code 404 Not Found} if offline, or {@code 400 Bad Request}
     */
    @POST
    @Path("/deliver")
    public Response deliver(OutboundMessageEnvelope envelope) {
        if (envelope == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("INVALID_ENVELOPE", "Envelope must not be null", null))
                    .build();
        }
        MDC.put(TraceHeaders.MDC_GAME_ID, envelope.gameId().toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, envelope.recipientExternalId().toString());
        boolean delivered = sessionManager.deliver(envelope);
        if (!delivered) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse(
                            "PLAYER_OFFLINE",
                            "No open WebSocket session for player " + envelope.recipientExternalId(),
                            envelope.gameId()))
                    .build();
        }
        return Response.noContent().build();
    }

    /**
     * Closes an older local WebSocket session when {@code playerExternalId} has reconnected on
     * another frontend instance with a newer {@code supersededByEpoch}.
     *
     * @param playerExternalId  external player UUID
     * @param supersededByEpoch newer connection epoch superseding any older local socket
     * @return {@code 204 No Content} or {@code 400 Bad Request} when parameters are invalid
     */
    @DELETE
    @Path("/sessions/{playerExternalId}")
    public Response supersedeSession(
            @PathParam("playerExternalId") UUID playerExternalId,
            @QueryParam("supersededByEpoch") Long supersededByEpoch) {
        if (playerExternalId == null || supersededByEpoch == null || supersededByEpoch <= 0L) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(
                            "INVALID_EPOCH",
                            "playerExternalId path param and positive supersededByEpoch query param are required",
                            null))
                    .build();
        }
        sessionManager.supersedeLocalSession(playerExternalId, supersededByEpoch);
        return Response.noContent().build();
    }
}
