package net.vekn.vtes.frontend;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Manages authenticated client WebSocket sessions, registry heartbeats, cross-frontend session
 * superseding, stale-route backend retry logic, outbound push delivery, and OpenTelemetry /
 * Micrometer observability for {@code vtes-frontend}.
 */
@ApplicationScoped
public class FrontendSessionManager {
    private static final Logger LOG = LoggerFactory.getLogger(FrontendSessionManager.class);
    private static final int WS_CLOSE_NORMAL = 1000;
    /**
     * Custom WebSocket close code signaling that a newer tab or device superseded this session,
     * instructing clients not to auto-reconnect in a loop.
     */
    public static final int WS_CLOSE_SUPERSEDED = 4001;
    private static final int DELIVERY_KEY_BYTES = 32;
    private volatile SecureRandom secureRandom;

    /**
     * Outcome of an authorized push delivery attempt to a local WebSocket session.
     */
    public enum DeliveryResult {
        /**
         * Outbound frame was written to an open local WebSocket session.
         */
        DELIVERED,
        /**
         * Target player has no open local WebSocket session.
         */
        OFFLINE,
        /**
         * Missing or mismatched per-session {@code X-Delivery-Key}.
         */
        UNAUTHORIZED
    }

    /**
     * Outcome of an authorized remote session-superseding call.
     */
    public enum SupersedeResult {
        /**
         * Older local WebSocket session was removed and closed.
         */
        SUPERSEDED,
        /**
         * No older local session matched (absent or already at or above {@code supersededByEpoch}).
         */
        NO_OP,
        /**
         * Missing or mismatched per-session {@code X-Delivery-Key}.
         */
        UNAUTHORIZED
    }

    /**
     * Minimal transport abstraction over a client WebSocket connection, isolating session and
     * routing logic from the underlying Vert.x / HTTP server WebSocket API.
     */
    public interface ClientSocket {

        /**
         * Sends a UTF-8 JSON text frame to the connected client.
         *
         * @param payload serialized JSON text frame, must not be null
         */
        void sendText(String payload);

        /**
         * Closes the underlying WebSocket with a standard WebSocket status code and reason.
         *
         * @param statusCode WebSocket close status code (e.g. {@code 1000})
         * @param reason     short human-readable close reason
         */
        void close(int statusCode, String reason);

        /**
         * Returns {@code true} while the underlying socket remains open for outbound writes.
         *
         * @return {@code true} if connected
         */
        boolean isOpen();
    }

    private record PlayerSession(
            UUID playerExternalId,
            long connectionEpoch,
            String deliveryKey,
            ClientSocket socket,
            Set<UUID> subscribedGames,
            Set<UUID> spectatedGames) {
    }

    @FunctionalInterface
    private interface RouteBackendCall {
        FrontendClusterClient.BackendCallResult call(GameRoute route);
    }

    private final FrontendClusterClient clusterClient;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;
    private final Tracer tracer;
    private final Vertx vertx;
    private final String instanceId;
    private final String publicUrl;
    private final long heartbeatIntervalMs;
    private final long playerTtlMs;
    private final boolean heartbeatEnabled;
    private final Clock clock;
    private final AtomicLong epochGenerator;
    private final ConcurrentHashMap<UUID, PlayerSession> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, GameRoute> gameRouteCache = new ConcurrentHashMap<>();
    private final Counter framesOutDeliveredCounter;
    private final Counter framesOutOfflineCounter;
    private final Counter routeRetriesCounter;
    private final Timer forwardTimer;
    private Long heartbeatTimerId;

    /**
     * Constructs the CDI-managed session manager wired to Quarkus configuration, observability
     * registries, and Vert.x timers.
     *
     * @param clusterClient       HTTP cluster client, must not be null
     * @param objectMapper        Jackson mapper for frame parsing/error generation, must not be null
     * @param meterRegistry       Micrometer meter registry, must not be null
     * @param tracer              OpenTelemetry tracer for WebSocket frame spans, must not be null
     * @param vertx               Vert.x instance for periodic heartbeats
     * @param instanceId          unique frontend instance ID
     * @param publicUrl           reachable internal HTTP base URL for this frontend
     * @param heartbeatIntervalMs interval in milliseconds between heartbeats
     * @param playerTtlMs         player route TTL in milliseconds
     * @param heartbeatEnabled    whether startup registration and periodic heartbeats are active
     */
    @Inject
    public FrontendSessionManager(
            FrontendClusterClient clusterClient,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry,
            Tracer tracer,
            Vertx vertx,
            @ConfigProperty(name = "vtes.frontend.instance-id", defaultValue = "frontend-1") String instanceId,
            @ConfigProperty(name = "vtes.frontend.public-url", defaultValue = "http://localhost:8080") String publicUrl,
            @ConfigProperty(name = "vtes.frontend.heartbeat-interval-ms", defaultValue = "10000")
            long heartbeatIntervalMs,
            @ConfigProperty(name = "vtes.frontend.player-ttl-ms", defaultValue = "60000") long playerTtlMs,
            @ConfigProperty(name = "vtes.frontend.heartbeat-enabled", defaultValue = "true")
            boolean heartbeatEnabled) {
        this(
                clusterClient,
                objectMapper,
                meterRegistry,
                tracer,
                vertx,
                instanceId,
                publicUrl,
                heartbeatIntervalMs,
                playerTtlMs,
                heartbeatEnabled,
                Clock.systemUTC());
    }

    FrontendSessionManager(
            FrontendClusterClient clusterClient,
            ObjectMapper objectMapper,
            String instanceId,
            String publicUrl,
            long playerTtlMs,
            Clock clock) {
        this(
                clusterClient,
                objectMapper,
                new SimpleMeterRegistry(),
                OpenTelemetry.noop().getTracer("vtes-frontend"),
                null,
                instanceId,
                publicUrl,
                10_000L,
                playerTtlMs,
                false,
                clock);
    }

    private FrontendSessionManager(
            FrontendClusterClient clusterClient,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry,
            Tracer tracer,
            Vertx vertx,
            String instanceId,
            String publicUrl,
            long heartbeatIntervalMs,
            long playerTtlMs,
            boolean heartbeatEnabled,
            Clock clock) {
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.meterRegistry = Objects.requireNonNull(meterRegistry, "meterRegistry is null");
        this.tracer = Objects.requireNonNull(tracer, "tracer is null");
        this.vertx = vertx;
        this.instanceId = Objects.requireNonNull(instanceId, "instanceId is null");
        this.publicUrl = Objects.requireNonNull(publicUrl, "publicUrl is null");
        this.heartbeatIntervalMs = heartbeatIntervalMs;
        this.playerTtlMs = playerTtlMs;
        this.heartbeatEnabled = heartbeatEnabled;
        this.clock = Objects.requireNonNull(clock, "clock is null");
        this.epochGenerator = new AtomicLong(Math.max(0L, clock.millis() - 1L));

        Gauge.builder("vtes.frontend.sessions.active", sessions, ConcurrentHashMap::size)
                .description("Number of active WebSocket sessions held on this frontend instance")
                .register(this.meterRegistry);
        this.framesOutDeliveredCounter = this.meterRegistry.counter("vtes.frontend.ws.frames.out", "outcome", "delivered");
        this.framesOutOfflineCounter = this.meterRegistry.counter("vtes.frontend.ws.frames.out", "outcome", "offline");
        this.routeRetriesCounter = this.meterRegistry.counter("vtes.frontend.route.retries");
        this.forwardTimer = this.meterRegistry.timer("vtes.frontend.forward.duration");
    }

    /**
     * Registers this frontend with {@code vtes-registry} on startup and starts periodic
     * frontend/player route heartbeats when enabled.
     *
     * @param event Quarkus startup event
     */
    void onStart(@Observes StartupEvent event) {
        if (!heartbeatEnabled) {
            return;
        }
        sendHeartbeatSafe();
        if (vertx != null && heartbeatIntervalMs > 0L) {
            heartbeatTimerId = vertx.setPeriodic(heartbeatIntervalMs, id -> sendHeartbeatSafe());
        }
    }

    /**
     * Stops periodic heartbeats, deregisters active local players safely by epoch, and
     * deregisters this frontend instance on shutdown.
     *
     * @param event Quarkus shutdown event
     */
    void onStop(@Observes ShutdownEvent event) {
        if (vertx != null && heartbeatTimerId != null) {
            vertx.cancelTimer(heartbeatTimerId);
            heartbeatTimerId = null;
        }
        if (!heartbeatEnabled) {
            return;
        }
        for (PlayerSession session : java.util.List.copyOf(sessions.values())) {
            onDisconnect(session.playerExternalId(), session.connectionEpoch());
        }
        try {
            clusterClient.unregisterFrontend(instanceId);
        } catch (RuntimeException e) {
            LOG.debug("Ignoring frontend unregister failure on shutdown for {}", instanceId, e);
        }
    }

    /**
     * Authenticates/registers a newly connected WebSocket for {@code playerExternalId} in
     * {@code vtes-registry} BEFORE activating it locally, superseding any older local or remote
     * WebSocket session.
     *
     * @param playerExternalId authenticated external player UUID, must not be null
     * @param socket           transport handle for the open WebSocket, must not be null
     * @return monotonic {@code connectionEpoch} bound to this WebSocket session
     */
    public long onConnect(UUID playerExternalId, ClientSocket socket) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        Objects.requireNonNull(socket, "socket is null");

        long epoch = nextEpoch();
        String deliveryKey = newDeliveryKey();
        MDC.put(TraceHeaders.MDC_PLAYER_ID, playerExternalId.toString());
        try {
            PlayerRegistrationResponse response = clusterClient.registerPlayer(new PlayerRegistrationRequest(
                    playerExternalId, instanceId, publicUrl, epoch, playerTtlMs, deliveryKey));

            if (response.currentRoute().connectionEpoch() > epoch) {
                LOG.info("Rejecting superseded connect attempt player={} epoch={} authoritativeEpoch={}",
                        playerExternalId, epoch, response.currentRoute().connectionEpoch());
                safeClose(socket, WS_CLOSE_SUPERSEDED, "Superseded by newer connection");
                return epoch;
            }

            PlayerSession newSession = new PlayerSession(
                    playerExternalId,
                    epoch,
                    deliveryKey,
                    socket,
                    ConcurrentHashMap.newKeySet(),
                    ConcurrentHashMap.newKeySet());
            AtomicReference<PlayerSession> replaced = new AtomicReference<>();
            sessions.compute(playerExternalId, (ignored, existing) -> {
                if (existing != null && existing.connectionEpoch() >= epoch) {
                    return existing;
                }
                replaced.set(existing);
                return newSession;
            });

            PlayerSession olderLocal = replaced.get();
            if (olderLocal != null) {
                LOG.info("Closing superseded local WebSocket player={} oldEpoch={} newEpoch={}",
                        playerExternalId, olderLocal.connectionEpoch(), epoch);
                safeClose(olderLocal.socket(), WS_CLOSE_SUPERSEDED, "Superseded by newer connection");
            }

            PlayerRoute previousRemote = response.previousRoute();
            if (previousRemote != null && !instanceId.equals(previousRemote.frontendInstanceId())) {
                LOG.info("Superseding remote WebSocket player={} previousFrontend={} oldEpoch={} newEpoch={}",
                        playerExternalId, previousRemote.frontendInstanceId(), previousRemote.connectionEpoch(), epoch);
                try {
                    clusterClient.supersedeRemoteSession(
                            previousRemote.frontendBaseUrl(),
                            playerExternalId,
                            epoch,
                            previousRemote.deliveryKey());
                } catch (RuntimeException e) {
                    LOG.debug("Ignoring stale-session close failure on {} for {}",
                            previousRemote.frontendBaseUrl(), playerExternalId, e);
                }
            }
            LOG.info("Connected WebSocket session player={} frontend={} epoch={}",
                    playerExternalId, instanceId, epoch);
            return epoch;
        } finally {
            MDC.remove(TraceHeaders.MDC_PLAYER_ID);
        }
    }

    /**
     * Closes a locally held WebSocket session if {@code deliveryKey} matches the session's key and
     * its {@code connectionEpoch} is strictly older than {@code supersededByEpoch}.
     *
     * @param playerExternalId  external player UUID, must not be null
     * @param supersededByEpoch newer connection epoch superseding the session
     * @param deliveryKey       per-session delivery key authorizing session termination
     * @return {@link SupersedeResult} indicating whether the session was closed, untouched, or unauthorized
     */
    public SupersedeResult supersedeLocalSession(
            UUID playerExternalId,
            long supersededByEpoch,
            String deliveryKey) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        if (deliveryKey == null || deliveryKey.isBlank()) {
            return SupersedeResult.UNAUTHORIZED;
        }
        AtomicReference<PlayerSession> removed = new AtomicReference<>();
        AtomicReference<SupersedeResult> resultRef = new AtomicReference<>(SupersedeResult.NO_OP);
        sessions.compute(playerExternalId, (ignored, existing) -> {
            if (existing == null) {
                resultRef.set(SupersedeResult.NO_OP);
                return null;
            }
            if (!keysEqual(existing.deliveryKey(), deliveryKey)) {
                resultRef.set(SupersedeResult.UNAUTHORIZED);
                return existing;
            }
            if (existing.connectionEpoch() < supersededByEpoch) {
                removed.set(existing);
                resultRef.set(SupersedeResult.SUPERSEDED);
                return null;
            }
            resultRef.set(SupersedeResult.NO_OP);
            return existing;
        });
        PlayerSession oldSession = removed.get();
        if (oldSession != null) {
            LOG.info("Superseded local WebSocket player={} oldEpoch={} supersededByEpoch={}",
                    playerExternalId, oldSession.connectionEpoch(), supersededByEpoch);
            safeClose(oldSession.socket(), WS_CLOSE_SUPERSEDED, "Superseded by newer connection");
        }
        return resultRef.get();
    }

    boolean supersedeLocalSessionInternal(UUID playerExternalId, long supersededByEpoch) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        AtomicReference<PlayerSession> removed = new AtomicReference<>();
        sessions.compute(playerExternalId, (ignored, existing) -> {
            if (existing != null && existing.connectionEpoch() < supersededByEpoch) {
                removed.set(existing);
                return null;
            }
            return existing;
        });
        PlayerSession oldSession = removed.get();
        if (oldSession != null) {
            LOG.info("Superseded local WebSocket player={} oldEpoch={} supersededByEpoch={}",
                    playerExternalId, oldSession.connectionEpoch(), supersededByEpoch);
            safeClose(oldSession.socket(), WS_CLOSE_SUPERSEDED, "Superseded by newer connection");
            return true;
        }
        return false;
    }

    /**
     * Cleans up session state and compares-and-deletes the registry route when a WebSocket closes.
     *
     * @param playerExternalId external player UUID, must not be null
     * @param connectionEpoch  connection epoch of the closing socket
     */
    public void onDisconnect(UUID playerExternalId, long connectionEpoch) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        MDC.put(TraceHeaders.MDC_PLAYER_ID, playerExternalId.toString());
        try {
            AtomicReference<PlayerSession> removed = new AtomicReference<>();
            sessions.compute(playerExternalId, (ignored, existing) -> {
                if (existing != null && existing.connectionEpoch() == connectionEpoch) {
                    removed.set(existing);
                    return null;
                }
                return existing;
            });

            try {
                clusterClient.unregisterPlayer(playerExternalId, connectionEpoch);
            } catch (RuntimeException e) {
                LOG.debug("Ignoring registry unregister failure for player {}", playerExternalId, e);
            }

            PlayerSession closed = removed.get();
            if (closed != null) {
                LOG.info("Disconnected WebSocket session player={} epoch={} subscribedGames={}",
                        playerExternalId, connectionEpoch, closed.subscribedGames().size());
                for (UUID gameId : closed.subscribedGames()) {
                    GameRoute cached = gameRouteCache.get(gameId);
                    if (cached != null) {
                        try {
                            clusterClient.unsubscribeGame(cached.backendBaseUrl(), gameId, playerExternalId);
                        } catch (RuntimeException e) {
                            LOG.debug("Ignoring unsubscribe failure on disconnect for game {}", gameId, e);
                        }
                    }
                }
            }
        } finally {
            MDC.remove(TraceHeaders.MDC_PLAYER_ID);
        }
    }

    /**
     * Pushes a serialized {@code OutboundGameMessage} payload directly to the local WebSocket held
     * for {@code envelope.recipientExternalId()}, authorizing the call against the session's
     * per-session {@code deliveryKey}.
     *
     * @param envelope    outbound envelope emitted by {@code vtes-backend}, must not be null
     * @param deliveryKey per-session delivery key provided by the caller
     * @return {@link DeliveryResult} indicating delivered, offline, or unauthorized
     */
    public DeliveryResult deliver(OutboundMessageEnvelope envelope, String deliveryKey) {
        Objects.requireNonNull(envelope, "envelope is null");
        if (deliveryKey == null || deliveryKey.isBlank()) {
            LOG.debug("Rejecting outbound delivery with missing key game={} recipient={}",
                    envelope.gameId(), envelope.recipientExternalId());
            return DeliveryResult.UNAUTHORIZED;
        }
        try (net.vekn.vtes.service.MdcScope ignored = net.vekn.vtes.service.MdcScope.withGameAndPlayer(
                envelope.gameId(), envelope.recipientExternalId())) {
            PlayerSession session = sessions.get(envelope.recipientExternalId());
            if (session == null || !session.socket().isOpen()) {
                framesOutOfflineCounter.increment();
                LOG.debug("Dropping outbound delivery: player offline game={} recipient={} seq={}",
                        envelope.gameId(), envelope.recipientExternalId(), envelope.sequence());
                return DeliveryResult.OFFLINE;
            }
            if (!keysEqual(session.deliveryKey(), deliveryKey)) {
                LOG.debug("Rejecting outbound delivery with invalid key game={} recipient={}",
                        envelope.gameId(), envelope.recipientExternalId());
                return DeliveryResult.UNAUTHORIZED;
            }
            session.socket().sendText(envelope.payloadJson());
            framesOutDeliveredCounter.increment();
            LOG.debug("Delivered outbound frame game={} recipient={} seq={}",
                    envelope.gameId(), envelope.recipientExternalId(), envelope.sequence());
            return DeliveryResult.DELIVERED;
        }
    }

    /**
     * Processes an inbound WebSocket text frame sent on a specific player connection epoch,
     * binding a unique {@code correlationId}, OpenTelemetry span, and SLF4J MDC context around the
     * frame lifecycle. Frames arriving on stale/superseded epochs are ignored.
     *
     * @param playerExternalId external player UUID, must not be null
     * @param connectionEpoch  connection epoch of the WebSocket that received the frame
     * @param text             raw JSON text frame from the client
     */
    public void onClientText(UUID playerExternalId, long connectionEpoch, String text) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        PlayerSession session = sessions.get(playerExternalId);
        if (session == null || session.connectionEpoch() != connectionEpoch) {
            return;
        }

        if (text == null || text.isBlank()) {
            String correlationId = TraceHeaders.newCorrelationId();
            Span span = startFrameSpan(playerExternalId, correlationId);
            String[] previousMdc = bindFrameMdc(correlationId, span, playerExternalId);
            Scope scope = span.makeCurrent();
            try {
                meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "INVALID").increment();
                sendError(session, "EMPTY_FRAME", "WebSocket frame must not be empty", null);
            } finally {
                scope.close();
                span.end();
                restoreFrameMdc(previousMdc);
            }
            return;
        }

        JsonNode parsed = tryReadTree(text);
        String candidateCorrelation = (parsed != null && parsed.isObject()
                && parsed.has("correlationId") && parsed.get("correlationId").isString())
                ? parsed.get("correlationId").asString()
                : null;
        String correlationId = TraceHeaders.normalizeOrGenerate(candidateCorrelation);

        Span span = startFrameSpan(playerExternalId, correlationId);
        String[] previousMdc = bindFrameMdc(correlationId, span, playerExternalId);
        Scope scope = span.makeCurrent();
        try {
            if (parsed == null) {
                meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "INVALID").increment();
                sendError(session, "INVALID_JSON", "Malformed JSON WebSocket frame", null);
                return;
            }
            if (!parsed.isObject()) {
                meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "INVALID").increment();
                sendError(session, "INVALID_FRAME", "WebSocket frame must be a JSON object", null);
                return;
            }
            JsonNode typeNode = parsed.get("type");
            if (typeNode == null || !typeNode.isString() || typeNode.asString().isBlank()) {
                meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "INVALID").increment();
                sendError(session, "MISSING_FRAME_TYPE", "Frame must include a non-blank 'type' field", null);
                return;
            }

            String frameType = typeNode.asString();
            span.setAttribute("vtes.frame_type", frameType);
            switch (frameType) {
                case WsFrameTypes.PING -> {
                    meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "PING").increment();
                    handlePing(session, parsed);
                }
                case WsFrameTypes.SUBSCRIBE_GAME -> {
                    meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "SUBSCRIBE_GAME").increment();
                    handleSubscribe(session, parsed, span);
                }
                case WsFrameTypes.UNSUBSCRIBE_GAME -> {
                    meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "UNSUBSCRIBE_GAME").increment();
                    handleUnsubscribe(session, parsed, span);
                }
                default -> {
                    meterRegistry.counter("vtes.frontend.ws.frames.in", "type", "GAMEPLAY").increment();
                    handleGameplayMessage(session, frameType, parsed, text, span);
                }
            }
        } finally {
            scope.close();
            span.end();
            restoreFrameMdc(previousMdc);
        }
    }

    /**
     * Returns this frontend's configured instance identifier.
     *
     * @return frontend instance ID
     */
    public String instanceId() {
        return instanceId;
    }

    /**
     * Returns the number of currently active local player WebSocket sessions.
     *
     * @return active session count
     */
    public int activeSessionCount() {
        return sessions.size();
    }

    /**
     * Clears in-memory sessions and cached game routes (intended for tests).
     */
    public void clear() {
        for (PlayerSession session : java.util.List.copyOf(sessions.values())) {
            safeClose(session.socket(), WS_CLOSE_NORMAL, "Session reset");
        }
        sessions.clear();
        gameRouteCache.clear();
    }

    private JsonNode tryReadTree(String text) {
        try {
            return objectMapper.readTree(text);
        } catch (JacksonException e) {
            return null;
        }
    }

    private Span startFrameSpan(UUID playerExternalId, String correlationId) {
        return tracer.spanBuilder("ws.frame")
                .setSpanKind(SpanKind.SERVER)
                .setAttribute("vtes.player_id", playerExternalId.toString())
                .setAttribute("vtes.correlation_id", correlationId)
                .startSpan();
    }

    private String[] bindFrameMdc(String correlationId, Span span, UUID playerExternalId) {
        String[] previous = new String[]{
                MDC.get(TraceHeaders.MDC_CORRELATION_ID),
                MDC.get(TraceHeaders.MDC_TRACE_ID),
                MDC.get(TraceHeaders.MDC_SPAN_ID),
                MDC.get(TraceHeaders.MDC_PLAYER_ID),
                MDC.get(TraceHeaders.MDC_GAME_ID)
        };
        MDC.put(TraceHeaders.MDC_CORRELATION_ID, correlationId);
        MDC.put(TraceHeaders.MDC_PLAYER_ID, playerExternalId.toString());
        SpanContext ctx = span.getSpanContext();
        if (ctx.isValid()) {
            MDC.put(TraceHeaders.MDC_TRACE_ID, ctx.getTraceId());
            MDC.put(TraceHeaders.MDC_SPAN_ID, ctx.getSpanId());
        }
        return previous;
    }

    private static void restoreFrameMdc(String[] previous) {
        restoreMdc(TraceHeaders.MDC_CORRELATION_ID, previous[0]);
        restoreMdc(TraceHeaders.MDC_TRACE_ID, previous[1]);
        restoreMdc(TraceHeaders.MDC_SPAN_ID, previous[2]);
        restoreMdc(TraceHeaders.MDC_PLAYER_ID, previous[3]);
        restoreMdc(TraceHeaders.MDC_GAME_ID, previous[4]);
    }

    private static void restoreMdc(String key, String previousValue) {
        if (previousValue == null) {
            MDC.remove(key);
        } else {
            MDC.put(key, previousValue);
        }
    }

    private void handlePing(PlayerSession session, JsonNode root) {
        ObjectNode pong = objectMapper.createObjectNode();
        pong.put("type", WsFrameTypes.PONG);
        JsonNode ts = root.get("timestamp");
        pong.put("timestamp", (ts != null && ts.isNumber()) ? ts.asLong() : clock.millis());
        sendJsonNode(session, pong);
    }

    private void handleSubscribe(PlayerSession session, JsonNode root, Span span) {
        UUID gameId = parseGameId(session, root);
        if (gameId == null) {
            return;
        }
        bindGameContext(gameId, span);
        boolean spectator = root.has("asSpectator")
                ? root.get("asSpectator").asBoolean(false)
                : root.path("spectator").asBoolean(false);

        FrontendClusterClient.BackendCallResult result = executeWithRouteRetry(
                gameId,
                route -> clusterClient.subscribeGame(
                        route.backendBaseUrl(),
                        new SubscribeGameRequest(
                                session.playerExternalId(),
                                gameId,
                                route.leaseEpoch(),
                                spectator)));
        if (result.status() == FrontendClusterClient.BackendStatus.OK) {
            session.subscribedGames().add(gameId);
            if (spectator) {
                session.spectatedGames().add(gameId);
            } else {
                session.spectatedGames().remove(gameId);
            }
            LOG.info("Subscribed player={} game={} spectator={}", session.playerExternalId(), gameId, spectator);
            return;
        }
        LOG.warn("Subscribe failed player={} game={} code={}", session.playerExternalId(), gameId, result.errorCode());
        sendError(session, result.errorCode(), result.errorMessage(), gameId);
    }

    private void handleUnsubscribe(PlayerSession session, JsonNode root, Span span) {
        UUID gameId = parseGameId(session, root);
        if (gameId == null) {
            return;
        }
        bindGameContext(gameId, span);
        session.subscribedGames().remove(gameId);
        session.spectatedGames().remove(gameId);
        GameRoute cached = gameRouteCache.get(gameId);
        if (cached != null) {
            clusterClient.unsubscribeGame(cached.backendBaseUrl(), gameId, session.playerExternalId());
        } else {
            clusterClient.findGame(gameId).ifPresent(route ->
                    clusterClient.unsubscribeGame(route.backendBaseUrl(), gameId, session.playerExternalId()));
        }
        LOG.info("Unsubscribed player={} game={}", session.playerExternalId(), gameId);
    }

    private void handleGameplayMessage(
            PlayerSession session,
            String frameType,
            JsonNode root,
            String rawJson,
            Span span) {
        UUID gameId = parseGameId(session, root);
        if (gameId == null) {
            return;
        }
        bindGameContext(gameId, span);
        FrontendClusterClient.BackendCallResult result = executeWithRouteRetry(
                gameId,
                route -> clusterClient.sendInboundMessage(
                        route.backendBaseUrl(),
                        new InboundMessageEnvelope(
                                session.playerExternalId(),
                                gameId,
                                route.leaseEpoch(),
                                rawJson)));
        if (result.status() != FrontendClusterClient.BackendStatus.OK) {
            LOG.warn("Inbound gameplay frame failed player={} game={} frameType={} code={}",
                    session.playerExternalId(), gameId, frameType, result.errorCode());
            sendError(session, result.errorCode(), result.errorMessage(), gameId);
            return;
        }
        LOG.debug("Forwarded gameplay frame player={} game={} frameType={}",
                session.playerExternalId(), gameId, frameType);
    }

    private static void bindGameContext(UUID gameId, Span span) {
        String id = gameId.toString();
        MDC.put(TraceHeaders.MDC_GAME_ID, id);
        span.setAttribute("vtes.game_id", id);
    }

    private FrontendClusterClient.BackendCallResult executeWithRouteRetry(UUID gameId, RouteBackendCall call) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Optional<GameRoute> initialRoute = resolveGameRoute(gameId);
            if (initialRoute.isEmpty()) {
                return FrontendClusterClient.BackendCallResult.unavailable(
                        "NO_BACKEND_AVAILABLE", "No backend available for game " + gameId);
            }
            GameRoute first = initialRoute.get();
            FrontendClusterClient.BackendCallResult firstResult = call.call(first);
            if (firstResult.status() == FrontendClusterClient.BackendStatus.OK
                    || firstResult.status() == FrontendClusterClient.BackendStatus.CLIENT_ERROR
                    || firstResult.status() == FrontendClusterClient.BackendStatus.UNAVAILABLE) {
                return firstResult;
            }

            routeRetriesCounter.increment();
            LOG.info("Retrying stale backend route game={} staleBackend={} reason={}",
                    gameId, first.backendInstanceId(), firstResult.errorCode());
            gameRouteCache.remove(gameId, first);
            Optional<GameRoute> freshRoute = claimAndCacheRoute(gameId, first.backendInstanceId());
            if (freshRoute.isEmpty()) {
                return firstResult;
            }
            GameRoute target = freshRoute.get();
            FrontendClusterClient.BackendCallResult retryResult = call.call(target);
            if (retryResult.status() == FrontendClusterClient.BackendStatus.OK
                    && !target.backendInstanceId().equals(first.backendInstanceId())) {
                resubscribeLocalSpectators(gameId, target);
            }
            return retryResult;
        } finally {
            sample.stop(forwardTimer);
        }
    }

    private void resubscribeLocalSpectators(UUID gameId, GameRoute route) {
        for (PlayerSession session : sessions.values()) {
            if (session.socket().isOpen() && session.spectatedGames().contains(gameId)) {
                try {
                    clusterClient.subscribeGame(
                            route.backendBaseUrl(),
                            new SubscribeGameRequest(
                                    session.playerExternalId(),
                                    gameId,
                                    route.leaseEpoch(),
                                    true));
                } catch (RuntimeException e) {
                    LOG.debug("Ignoring spectator resubscribe failure on failover game={} spectator={}: {}",
                            gameId, session.playerExternalId(), e.getMessage());
                }
            }
        }
    }

    private Optional<GameRoute> resolveGameRoute(UUID gameId) {
        GameRoute cached = gameRouteCache.get(gameId);
        if (cached != null && cached.expiresAtEpochMs() > clock.millis()) {
            return Optional.of(cached);
        }
        if (cached != null) {
            gameRouteCache.remove(gameId, cached);
        }
        return claimAndCacheRoute(gameId, null);
    }

    private Optional<GameRoute> claimAndCacheRoute(UUID gameId, String failedBackendId) {
        Optional<GameRoute> claimed = failedBackendId != null
                ? clusterClient.claimGame(gameId, failedBackendId)
                : clusterClient.claimGame(gameId);
        claimed.ifPresent(route -> gameRouteCache.put(gameId, route));
        return claimed;
    }

    private UUID parseGameId(PlayerSession session, JsonNode root) {
        JsonNode gameIdNode = root.get("gameId");
        if (gameIdNode == null || !gameIdNode.isString() || gameIdNode.asString().isBlank()) {
            sendError(session, "MISSING_GAME_ID", "Frame must include a non-blank UUID 'gameId'", null);
            return null;
        }
        try {
            return UUID.fromString(gameIdNode.asString().trim());
        } catch (IllegalArgumentException e) {
            sendError(session, "INVALID_GAME_ID", "Invalid UUID format for 'gameId'", null);
            return null;
        }
    }

    private void sendError(PlayerSession session, String code, String message, UUID gameId) {
        ObjectNode error = objectMapper.createObjectNode();
        error.put("type", WsFrameTypes.ERROR);
        error.put("code", (code == null || code.isBlank()) ? "FRONTEND_ERROR" : code);
        error.put("message", (message == null || message.isBlank()) ? "Request failed" : message);
        if (gameId != null) {
            error.put("gameId", gameId.toString());
        }
        sendJsonNode(session, error);
    }

    private void sendJsonNode(PlayerSession session, JsonNode node) {
        if (!session.socket().isOpen()) {
            return;
        }
        try {
            session.socket().sendText(objectMapper.writeValueAsString(node));
        } catch (JacksonException e) {
            LOG.warn("Failed to serialize outbound WebSocket frame for {}", session.playerExternalId(), e);
        }
    }

    private long nextEpoch() {
        long now = Math.max(1L, clock.millis());
        return epochGenerator.updateAndGet(prev -> Math.max(prev + 1L, now));
    }

    private void sendHeartbeatSafe() {
        try {
            clusterClient.registerFrontend(new FrontendInstanceRegistration(
                    instanceId, publicUrl, Math.max(5_000L, heartbeatIntervalMs * 3L)));
        } catch (RuntimeException e) {
            LOG.warn("Frontend heartbeat to registry failed for {}", instanceId, e);
            return;
        }
        for (PlayerSession session : sessions.values()) {
            if (!session.socket().isOpen()) {
                continue;
            }
            try {
                PlayerRegistrationResponse refreshed = clusterClient.registerPlayer(
                        new PlayerRegistrationRequest(
                                session.playerExternalId(),
                                instanceId,
                                publicUrl,
                                session.connectionEpoch(),
                                playerTtlMs,
                                session.deliveryKey()));
                if (refreshed.currentRoute().connectionEpoch() > session.connectionEpoch()) {
                    supersedeLocalSessionInternal(session.playerExternalId(), refreshed.currentRoute().connectionEpoch());
                }
            } catch (RuntimeException e) {
                LOG.debug("Player heartbeat refresh failed for {}", session.playerExternalId(), e);
            }
        }
    }

    private String newDeliveryKey() {
        byte[] bytes = new byte[DELIVERY_KEY_BYTES];
        secureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private SecureRandom secureRandom() {
        SecureRandom instance = secureRandom;
        if (instance == null) {
            synchronized (this) {
                instance = secureRandom;
                if (instance == null) {
                    instance = new SecureRandom();
                    secureRandom = instance;
                }
            }
        }
        return instance;
    }

    private static boolean keysEqual(String expected, String provided) {
        if (expected == null || provided == null || provided.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
    }

    private static void safeClose(ClientSocket socket, int code, String reason) {
        try {
            if (socket.isOpen()) {
                socket.close(code, reason);
            }
        } catch (RuntimeException ignored) {
            // ignore transport close failures
        }
    }
}
