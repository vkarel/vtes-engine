package net.vekn.vtes.registry;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.ClaimGameRequest;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.FrontendInstanceRegistration;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.PlayerRegistrationRequest;
import net.vekn.vtes.protocol.PlayerRegistrationResponse;
import net.vekn.vtes.protocol.PlayerRoute;

/**
 * REST API resource for {@code vtes-registry}, exposing instance registration, player-to-frontend
 * routing, and fenced game-to-backend lease placement endpoints.
 */
@Path("/api/v1/registry")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RegistryResource {

    private final RegistryStore store;
    private final long defaultGameLeaseTtlMs;

    /**
     * Constructs the registry REST resource.
     *
     * @param store                 backing registry store, must not be null
     * @param defaultGameLeaseTtlMs default game lease duration in milliseconds
     */
    @Inject
    public RegistryResource(
            RegistryStore store,
            @ConfigProperty(name = "vtes.registry.default-game-lease-ttl-ms", defaultValue = "30000")
            long defaultGameLeaseTtlMs) {
        this.store = store;
        this.defaultGameLeaseTtlMs = defaultGameLeaseTtlMs;
    }

    /**
     * Lightweight liveness endpoint returning service status.
     *
     * @return {@code 200 OK} with {@code {"status":"UP"}}
     */
    @GET
    @Path("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    /**
     * Registers or updates the heartbeat of a {@code vtes-backend} instance.
     *
     * @param instanceId   path backend instance identifier
     * @param registration backend heartbeat payload
     * @return {@code 204 No Content} or {@code 400 Bad Request} on mismatched ID
     */
    @PUT
    @Path("/instances/backends/{instanceId}")
    public Response registerBackend(
            @PathParam("instanceId") String instanceId,
            BackendInstanceRegistration registration) {
        if (registration == null || !instanceId.equals(registration.instanceId())) {
            return badRequest("INVALID_REGISTRATION", "Path instanceId does not match registration payload", null);
        }
        store.registerBackend(registration);
        return Response.noContent().build();
    }

    /**
     * Deregisters a {@code vtes-backend} instance and clears its active routes.
     *
     * @param instanceId backend instance identifier
     * @return {@code 204 No Content}
     */
    @DELETE
    @Path("/instances/backends/{instanceId}")
    public Response unregisterBackend(@PathParam("instanceId") String instanceId) {
        if (instanceId == null || instanceId.isBlank()) {
            return badRequest("INVALID_INSTANCE_ID", "instanceId must not be blank", null);
        }
        store.unregisterBackend(instanceId);
        return Response.noContent().build();
    }

    /**
     * Registers or updates the heartbeat of a {@code vtes-frontend} instance.
     *
     * @param instanceId   path frontend instance identifier
     * @param registration frontend heartbeat payload
     * @return {@code 204 No Content} or {@code 400 Bad Request} on mismatched ID
     */
    @PUT
    @Path("/instances/frontends/{instanceId}")
    public Response registerFrontend(
            @PathParam("instanceId") String instanceId,
            FrontendInstanceRegistration registration) {
        if (registration == null || !instanceId.equals(registration.instanceId())) {
            return badRequest("INVALID_REGISTRATION", "Path instanceId does not match registration payload", null);
        }
        store.registerFrontend(registration);
        return Response.noContent().build();
    }

    /**
     * Deregisters a {@code vtes-frontend} instance and clears player routes owned by it.
     *
     * @param instanceId frontend instance identifier
     * @return {@code 204 No Content}
     */
    @DELETE
    @Path("/instances/frontends/{instanceId}")
    public Response unregisterFrontend(@PathParam("instanceId") String instanceId) {
        if (instanceId == null || instanceId.isBlank()) {
            return badRequest("INVALID_INSTANCE_ID", "instanceId must not be blank", null);
        }
        store.unregisterFrontend(instanceId);
        return Response.noContent().build();
    }

    /**
     * Registers or updates the handling {@code vtes-frontend} route for an external player UUID.
     *
     * @param playerExternalId path player external UUID
     * @param request          registration request payload
     * @return {@code 200 OK} with {@link PlayerRegistrationResponse}, or {@code 400 Bad Request}
     */
    @PUT
    @Path("/players/{playerExternalId}")
    public Response registerPlayer(
            @PathParam("playerExternalId") UUID playerExternalId,
            PlayerRegistrationRequest request) {
        if (request == null || !playerExternalId.equals(request.playerExternalId())) {
            return badRequest("INVALID_PLAYER_REGISTRATION", "Path playerExternalId does not match request", null);
        }
        PlayerRegistrationResponse response = store.registerPlayer(request);
        return Response.ok(response).build();
    }

    /**
     * Conditionally deletes a player route if {@code connectionEpoch} matches the active route.
     *
     * @param playerExternalId external player UUID
     * @param connectionEpoch  connection generation epoch expected to match
     * @return {@code 204 No Content}, {@code 404 Not Found}, {@code 409 Conflict}, or {@code 400 Bad Request}
     */
    @DELETE
    @Path("/players/{playerExternalId}")
    public Response unregisterPlayer(
            @PathParam("playerExternalId") UUID playerExternalId,
            @QueryParam("connectionEpoch") long connectionEpoch) {
        if (connectionEpoch < 1L) {
            return badRequest("INVALID_CONNECTION_EPOCH", "connectionEpoch query param must be >= 1", null);
        }
        return switch (store.unregisterPlayer(playerExternalId, connectionEpoch)) {
            case DELETED -> Response.noContent().build();
            case NOT_FOUND -> notFound("PLAYER_ROUTE_NOT_FOUND", "No active route for player " + playerExternalId, null);
            case CONFLICT -> Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse("STALE_CONNECTION_EPOCH",
                            "Stored connectionEpoch differs from " + connectionEpoch, null))
                    .build();
        };
    }

    /**
     * Looks up the active frontend route for {@code playerExternalId}.
     *
     * @param playerExternalId external player UUID
     * @return {@code 200 OK} with {@link PlayerRoute}, or {@code 404 Not Found}
     */
    @GET
    @Path("/players/{playerExternalId}")
    public Response findPlayer(@PathParam("playerExternalId") UUID playerExternalId) {
        Optional<PlayerRoute> route = store.findPlayer(playerExternalId);
        return route.<Response>map(r -> Response.ok(r).build())
                .orElseGet(() -> notFound("PLAYER_ROUTE_NOT_FOUND",
                        "No active route for player " + playerExternalId, null));
    }

    /**
     * Looks up the active backend route for {@code gameId}.
     *
     * @param gameId target game UUID
     * @return {@code 200 OK} with {@link GameRoute}, or {@code 404 Not Found}
     */
    @GET
    @Path("/games/{gameId}")
    public Response findGame(@PathParam("gameId") UUID gameId) {
        Optional<GameRoute> route = store.findGame(gameId);
        return route.<Response>map(r -> Response.ok(r).build())
                .orElseGet(() -> notFound("GAME_ROUTE_NOT_FOUND",
                        "No active backend route for game " + gameId, gameId));
    }

    /**
     * Returns an existing live route for {@code gameId} or atomically claims a lease on a
     * healthy backend instance.
     *
     * @param gameId  target game UUID
     * @param request optional claim request payload
     * @return {@code 200 OK} with {@link GameRoute}, {@code 400 Bad Request}, or {@code 503 Service Unavailable}
     */
    @POST
    @Path("/games/{gameId}/claim")
    public Response claimGame(
            @PathParam("gameId") UUID gameId,
            ClaimGameRequest request) {
        if (request != null && !gameId.equals(request.gameId())) {
            return badRequest("INVALID_CLAIM_REQUEST", "Path gameId does not match request payload", gameId);
        }
        ClaimGameRequest effective = request != null ? request : new ClaimGameRequest(gameId, null, 0L);
        return store.claimGame(effective, defaultGameLeaseTtlMs)
                .<Response>map(route -> Response.ok(route).build())
                .orElseGet(() -> Response.status(Response.Status.SERVICE_UNAVAILABLE)
                        .entity(new ErrorResponse("NO_HEALTHY_BACKEND",
                                "No healthy backend instances available to host game " + gameId, gameId))
                        .build());
    }

    /**
     * Renews an active backend lease for {@code gameId}.
     *
     * @param gameId  target game UUID
     * @param request lease renewal request
     * @return {@code 200 OK} with updated {@link GameRoute}, {@code 404 Not Found}, or {@code 409 Conflict}
     */
    @PUT
    @Path("/games/{gameId}/lease")
    public Response renewLease(
            @PathParam("gameId") UUID gameId,
            LeaseRenewalRequest request) {
        if (request == null) {
            return badRequest("INVALID_LEASE_RENEWAL", "Lease renewal payload must not be null", gameId);
        }
        RegistryStore.LeaseRenewalResult result = store.renewGameLease(gameId, request);
        return switch (result.status()) {
            case RENEWED -> Response.ok(result.route()).build();
            case NOT_FOUND -> notFound("GAME_LEASE_NOT_FOUND", "No active lease for game " + gameId, gameId);
            case CONFLICT -> Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse("STALE_LEASE",
                            "Game lease is held by another backend or newer epoch", gameId))
                    .build();
        };
    }

    /**
     * Conditionally releases a game lease owned by {@code backendInstanceId} at {@code leaseEpoch}.
     *
     * @param gameId            target game UUID
     * @param backendInstanceId owning backend instance identifier
     * @param leaseEpoch        expected fencing epoch
     * @return {@code 204 No Content}, {@code 400 Bad Request}, {@code 404 Not Found}, or {@code 409 Conflict}
     */
    @DELETE
    @Path("/games/{gameId}")
    public Response releaseGame(
            @PathParam("gameId") UUID gameId,
            @QueryParam("backendInstanceId") String backendInstanceId,
            @QueryParam("leaseEpoch") long leaseEpoch) {
        if (backendInstanceId == null || backendInstanceId.isBlank() || leaseEpoch < 1L) {
            return badRequest("INVALID_RELEASE_PARAMS",
                    "backendInstanceId must be non-blank and leaseEpoch must be >= 1", gameId);
        }
        return switch (store.releaseGame(gameId, backendInstanceId, leaseEpoch)) {
            case DELETED -> Response.noContent().build();
            case NOT_FOUND -> notFound("GAME_LEASE_NOT_FOUND", "No active lease for game " + gameId, gameId);
            case CONFLICT -> Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse("STALE_LEASE",
                            "Game lease is held by another backend or newer epoch", gameId))
                    .build();
        };
    }

    private static Response badRequest(String code, String message, UUID gameId) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse(code, message, gameId))
                .build();
    }

    private static Response notFound(String code, String message, UUID gameId) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(code, message, gameId))
                .build();
    }
}
