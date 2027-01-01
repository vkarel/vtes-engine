package net.vekn.vtes.registry;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * REST API resource for {@code vtes-registry}, exposing instance registration, player-to-frontend
 * routing, fenced game-to-backend lease placement endpoints, structured logging, and Micrometer
 * counters.
 */
@Path("/api/v1/registry")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RegistryResource {
    private static final Logger LOG = LoggerFactory.getLogger(RegistryResource.class);

    private final RegistryStore store;
    private final GameSnapshotStore snapshotStore;
    private final long defaultGameLeaseTtlMs;
    private final Counter claimsAssignedCounter;
    private final Counter claimsNoBackendCounter;
    private final Counter playerRegistrationsCounter;
    private final Counter leaseConflictsCounter;
    private final Counter snapshotsCreatedCounter;
    private final Counter snapshotsSavedCounter;
    private final Counter snapshotsConflictCounter;
    private final String version;

    /**
     * Constructs the registry REST resource.
     *
     * @param store                 backing registry store, must not be null
     * @param snapshotStore         backing game snapshot store, must not be null
     * @param meterRegistry         Micrometer meter registry, must not be null
     * @param defaultGameLeaseTtlMs default game lease duration in milliseconds
     * @param serviceVersion        base registry version string
     * @param buildNumber           optional CI build number
     */
    @Inject
    public RegistryResource(
            RegistryStore store,
            GameSnapshotStore snapshotStore,
            MeterRegistry meterRegistry,
            @ConfigProperty(name = "vtes.registry.default-game-lease-ttl-ms", defaultValue = "30000")
            long defaultGameLeaseTtlMs,
            @ConfigProperty(name = "vtes.service.version", defaultValue = "dev") String serviceVersion,
            @ConfigProperty(name = "vtes.build.number") Optional<String> buildNumber) {
        this.store = store;
        this.snapshotStore = snapshotStore;
        this.defaultGameLeaseTtlMs = defaultGameLeaseTtlMs;
        this.claimsAssignedCounter = meterRegistry.counter("vtes.registry.claims", "outcome", "assigned");
        this.claimsNoBackendCounter = meterRegistry.counter("vtes.registry.claims", "outcome", "no_backend");
        this.playerRegistrationsCounter = meterRegistry.counter("vtes.registry.player.registrations");
        this.leaseConflictsCounter = meterRegistry.counter("vtes.registry.lease.conflicts");
        this.snapshotsCreatedCounter = meterRegistry.counter("vtes.registry.snapshots", "outcome", "created");
        this.snapshotsSavedCounter = meterRegistry.counter("vtes.registry.snapshots", "outcome", "saved");
        this.snapshotsConflictCounter = meterRegistry.counter("vtes.registry.snapshots", "outcome", "conflict");
        this.version = net.vekn.vtes.service.ServiceVersion.format(serviceVersion, buildNumber);
    }

    /**
     * Lightweight liveness endpoint returning service status and version.
     *
     * @return {@code 200 OK} with {@code status} and {@code version}
     */
    @GET
    @Path("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "version", version);
    }

    /**
     * Lists all currently live, unexpired {@code vtes-backend} instances.
     *
     * @return {@code 200 OK} with list of {@link BackendInstanceRegistration}
     */
    @GET
    @Path("/instances/backends")
    public List<BackendInstanceRegistration> listBackends() {
        return store.listBackends();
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
        LOG.debug("Registered backend heartbeat instanceId={} activeGames={} baseUrl={}",
                instanceId, registration.activeGames(), registration.baseUrl());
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
        LOG.info("Unregistered backend instanceId={}", instanceId);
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
        LOG.debug("Registered frontend heartbeat instanceId={} baseUrl={}", instanceId, registration.baseUrl());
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
        LOG.info("Unregistered frontend instanceId={}", instanceId);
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
        playerRegistrationsCounter.increment();
        LOG.info("Registered player route player={} frontend={} epoch={} supersededPrevious={}",
                playerExternalId,
                response.currentRoute().frontendInstanceId(),
                response.currentRoute().connectionEpoch(),
                response.previousRoute() != null);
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
            case DELETED -> {
                LOG.debug("Unregistered player route player={} epoch={}", playerExternalId, connectionEpoch);
                yield Response.noContent().build();
            }
            case NOT_FOUND ->
                    notFound("PLAYER_ROUTE_NOT_FOUND", "No active route for player " + playerExternalId, null);
            case CONFLICT -> {
                LOG.warn("Rejected stale player unregister player={} epoch={}", playerExternalId, connectionEpoch);
                yield Response.status(Response.Status.CONFLICT)
                        .entity(new ErrorResponse("STALE_CONNECTION_EPOCH",
                                "Stored connectionEpoch differs from " + connectionEpoch, null))
                        .build();
            }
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
        Optional<GameRoute> claimed = store.claimGame(effective, defaultGameLeaseTtlMs);
        if (claimed.isPresent()) {
            GameRoute route = claimed.get();
            claimsAssignedCounter.increment();
            LOG.info("Assigned game lease game={} backend={} leaseEpoch={}",
                    gameId, route.backendInstanceId(), route.leaseEpoch());
            return Response.ok(route).build();
        }
        claimsNoBackendCounter.increment();
        LOG.warn("Failed to claim game lease: no healthy backends game={}", gameId);
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(new ErrorResponse("NO_HEALTHY_BACKEND",
                        "No healthy backend instances available to host game " + gameId, gameId))
                .build();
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
            case RENEWED -> {
                LOG.debug("Renewed game lease game={} backend={} leaseEpoch={}",
                        gameId, result.route().backendInstanceId(), result.route().leaseEpoch());
                yield Response.ok(result.route()).build();
            }
            case NOT_FOUND -> notFound("GAME_LEASE_NOT_FOUND", "No active lease for game " + gameId, gameId);
            case CONFLICT -> {
                leaseConflictsCounter.increment();
                LOG.warn("Rejected stale lease renewal game={} backend={} epoch={}",
                        gameId, request.backendInstanceId(), request.leaseEpoch());
                yield Response.status(Response.Status.CONFLICT)
                        .entity(new ErrorResponse("STALE_LEASE",
                                "Game lease is held by another backend or newer epoch", gameId))
                        .build();
            }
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
            case DELETED -> {
                LOG.info("Released game lease game={} backend={} leaseEpoch={}",
                        gameId, backendInstanceId, leaseEpoch);
                yield Response.noContent().build();
            }
            case NOT_FOUND -> notFound("GAME_LEASE_NOT_FOUND", "No active lease for game " + gameId, gameId);
            case CONFLICT -> {
                leaseConflictsCounter.increment();
                LOG.warn("Rejected stale lease release game={} backend={} leaseEpoch={}",
                        gameId, backendInstanceId, leaseEpoch);
                yield Response.status(Response.Status.CONFLICT)
                        .entity(new ErrorResponse("STALE_LEASE",
                                "Game lease is held by another backend or newer epoch", gameId))
                        .build();
            }
        };
    }

    /**
     * Lists active (non-finished) persisted matches in which {@code playerId} is seated.
     *
     * @param playerId canonical external player UUID
     * @return {@code 200 OK} with ordered list of {@link GameSnapshot.ActiveGameSummary}
     */
    @GET
    @Path("/players/{playerId}/games")
    public List<GameSnapshot.ActiveGameSummary> listPlayerActiveGames(@PathParam("playerId") UUID playerId) {
        return snapshotStore.listActiveGamesForPlayer(playerId);
    }

    /**
     * Lists metadata summaries for all saved game snapshots in the database.
     *
     * @return {@code 200 OK} with ordered list of {@link GameSnapshot.Summary}
     */
    @GET
    @Path("/snapshots")
    public List<GameSnapshot.Summary> listSnapshots() {
        return snapshotStore.listSummaries();
    }

    /**
     * Loads the latest persisted game snapshot for {@code gameId}.
     *
     * @param gameId target game UUID
     * @return {@code 200 OK} with {@link GameSnapshot.Snapshot}, or {@code 404 Not Found}
     */
    @GET
    @Path("/games/{gameId}/snapshot")
    public Response loadGameSnapshot(@PathParam("gameId") UUID gameId) {
        return snapshotStore.load(gameId)
                .<Response>map(snap -> Response.ok(snap).build())
                .orElseGet(() -> notFound("GAME_SNAPSHOT_NOT_FOUND",
                        "No saved snapshot for game " + gameId, gameId));
    }

    /**
     * Creates the initial version {@code 1} database snapshot for {@code gameId}.
     *
     * @param gameId  target game UUID
     * @param request create snapshot payload
     * @return {@code 201 Created} with {@link GameSnapshot.Snapshot}, {@code 400 Bad Request},
     * or {@code 409 Conflict} if a snapshot already exists
     */
    @POST
    @Path("/games/{gameId}/snapshot")
    public Response createGameSnapshot(
            @PathParam("gameId") UUID gameId,
            GameSnapshot.CreateRequest request) {
        if (request == null) {
            return badRequest("INVALID_SNAPSHOT_REQUEST", "Snapshot create payload must not be null", gameId);
        }
        try {
            GameSnapshot.Snapshot created = snapshotStore.create(
                    gameId, request.leaseEpoch(), request.stateJson(), request.metadata());
            snapshotsCreatedCounter.increment();
            LOG.info("Created game snapshot game={} leaseEpoch={} version={}",
                    gameId, created.leaseEpoch(), created.version());
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (GameSnapshotStore.SnapshotAlreadyExistsException e) {
            snapshotsConflictCounter.increment();
            LOG.warn("Duplicate game snapshot create rejected game={}", gameId);
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse("SNAPSHOT_ALREADY_EXISTS", e.getMessage(), gameId))
                    .build();
        }
    }

    /**
     * Atomically saves a new revision of an existing game snapshot with lease-epoch and version
     * fencing.
     *
     * @param gameId  target game UUID
     * @param request save snapshot payload
     * @return {@code 200 OK} with updated {@link GameSnapshot.Snapshot}, {@code 400 Bad Request},
     * {@code 404 Not Found}, or {@code 409 Conflict} on fencing/version conflict
     */
    @PUT
    @Path("/games/{gameId}/snapshot")
    public Response saveGameSnapshot(
            @PathParam("gameId") UUID gameId,
            GameSnapshot.SaveRequest request) {
        if (request == null) {
            return badRequest("INVALID_SNAPSHOT_REQUEST", "Snapshot save payload must not be null", gameId);
        }
        try {
            GameSnapshot.Snapshot updated = snapshotStore.save(
                    gameId, request.leaseEpoch(), request.expectedVersion(), request.stateJson(), request.metadata());
            snapshotsSavedCounter.increment();
            LOG.debug("Saved game snapshot game={} leaseEpoch={} version={}",
                    gameId, updated.leaseEpoch(), updated.version());
            return Response.ok(updated).build();
        } catch (GameSnapshotStore.SnapshotNotFoundException e) {
            return notFound("GAME_SNAPSHOT_NOT_FOUND", e.getMessage(), gameId);
        } catch (GameSnapshotStore.StaleLeaseException e) {
            snapshotsConflictCounter.increment();
            leaseConflictsCounter.increment();
            LOG.warn("Rejected stale game snapshot save game={} leaseEpoch={} expectedVersion={}: {}",
                    gameId, request.leaseEpoch(), request.expectedVersion(), e.getMessage());
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse("STALE_LEASE", e.getMessage(), gameId))
                    .build();
        }
    }

    /**
     * Deletes any stored database snapshot for {@code gameId}.
     *
     * @param gameId target game UUID
     * @return {@code 204 No Content}
     */
    @DELETE
    @Path("/games/{gameId}/snapshot")
    public Response deleteGameSnapshot(@PathParam("gameId") UUID gameId) {
        snapshotStore.delete(gameId);
        LOG.info("Deleted game snapshot game={}", gameId);
        return Response.noContent().build();
    }

    private static Response badRequest(String code, String message, UUID gameId) {
        return net.vekn.vtes.service.ErrorResponses.badRequest(code, message, gameId);
    }

    private static Response notFound(String code, String message, UUID gameId) {
        return net.vekn.vtes.service.ErrorResponses.notFound(code, message, gameId);
    }
}
