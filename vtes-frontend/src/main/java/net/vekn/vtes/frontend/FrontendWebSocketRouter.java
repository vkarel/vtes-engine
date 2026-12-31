package net.vekn.vtes.frontend;

import io.vertx.core.Vertx;
import io.vertx.core.http.Cookie;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.PlayerAuth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Registers the {@code /ws} Vert.x HTTP WebSocket upgrade handler on Quarkus HTTP, delegating
 * registration, frame dispatch, and disconnect cleanup off the event loop onto Vert.x worker
 * threads via {@link FrontendSessionManager}.
 */
@ApplicationScoped
public class FrontendWebSocketRouter {
    private static final Logger LOG = LoggerFactory.getLogger(FrontendWebSocketRouter.class);
    private static final short WS_CLOSE_INTERNAL_ERROR = 1011;

    private final FrontendSessionManager sessionManager;
    private final FrontendClusterClient clusterClient;
    private final FrontendAuthConfig authConfig;
    private final Vertx vertx;
    private final ObjectMapper objectMapper;

    /**
     * Constructs the WebSocket router.
     *
     * @param sessionManager session and routing coordinator, must not be null
     * @param clusterClient  registry cluster client for session lookup, must not be null
     * @param authConfig     runtime authentication feature flags, must not be null
     * @param vertx          Vert.x runtime for worker-thread execution, must not be null
     * @param objectMapper   Jackson mapper for handshake error payloads, must not be null
     */
    @Inject
    public FrontendWebSocketRouter(
            FrontendSessionManager sessionManager,
            FrontendClusterClient clusterClient,
            FrontendAuthConfig authConfig,
            Vertx vertx,
            ObjectMapper objectMapper) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.authConfig = Objects.requireNonNull(authConfig, "authConfig is null");
        this.vertx = Objects.requireNonNull(vertx, "vertx is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
    }

    /**
     * Binds {@code GET /ws} on the Quarkus Vert.x web router.
     *
     * @param router Quarkus HTTP router
     */
    void registerRoutes(@Observes Router router) {
        router.get("/ws").handler(this::handleUpgrade);
    }

    private void handleUpgrade(RoutingContext rc) {
        String rawPlayerId = rc.queryParams().get("playerId");
        if (rawPlayerId == null || rawPlayerId.isBlank()) {
            rawPlayerId = rc.request().getHeader("X-Player-Id");
        }
        UUID explicitPlayerId = parseUuid(rawPlayerId);

        Cookie sessionCookie = rc.request().getCookie(FrontendAuthResource.SESSION_COOKIE);
        String sessionToken = sessionCookie != null ? sessionCookie.getValue() : null;

        if (sessionToken != null && !sessionToken.isBlank()) {
            rc.request().pause();
            vertx.executeBlocking(() -> clusterClient.lookupSession(sessionToken), false)
                    .onSuccess(profileOpt -> {
                        UUID resolved = resolvePlayerId(profileOpt, explicitPlayerId);
                        if (resolved == null) {
                            sendAuthOrBadRequest(rc);
                            return;
                        }
                        upgradeWebSocket(rc, resolved);
                    })
                    .onFailure(err -> {
                        LOG.warn("Failed to validate WebSocket session cookie", err);
                        sendError(rc, 503, "AUTH_UNAVAILABLE", "Unable to validate player session");
                    });
            return;
        }

        UUID resolved = resolvePlayerId(Optional.empty(), explicitPlayerId);
        if (resolved == null) {
            sendAuthOrBadRequest(rc);
            return;
        }
        upgradeWebSocket(rc, resolved);
    }

    private UUID resolvePlayerId(Optional<PlayerAuth.PlayerProfile> sessionProfile, UUID explicitPlayerId) {
        if (!authConfig.guestDevEnabled()) {
            return sessionProfile.map(PlayerAuth.PlayerProfile::playerId).orElse(null);
        }
        if (explicitPlayerId != null) {
            return explicitPlayerId;
        }
        return sessionProfile.map(PlayerAuth.PlayerProfile::playerId).orElse(null);
    }

    private void upgradeWebSocket(RoutingContext rc, UUID playerExternalId) {
        rc.request().toWebSocket()
                .onSuccess(ws -> onWebSocketOpened(playerExternalId, ws))
                .onFailure(err -> {
                    LOG.warn("WebSocket upgrade failed for player {}", playerExternalId, err);
                    if (!rc.response().ended()) {
                        rc.fail(400, err);
                    }
                });
    }

    private void onWebSocketOpened(UUID playerExternalId, ServerWebSocket ws) {
        ws.pause();
        VertxClientSocket clientSocket = new VertxClientSocket(ws);
        vertx.executeBlocking(() -> sessionManager.onConnect(playerExternalId, clientSocket), true)
                .onSuccess(connectionEpoch -> {
                    ws.textMessageHandler(text -> vertx.executeBlocking(() -> {
                        sessionManager.onClientText(playerExternalId, connectionEpoch, text);
                        return null;
                    }, true));
                    ws.closeHandler(ignored -> vertx.executeBlocking(() -> {
                        sessionManager.onDisconnect(playerExternalId, connectionEpoch);
                        return null;
                    }, false));
                    ws.resume();
                })
                .onFailure(err -> {
                    LOG.warn("Failed to register connected WebSocket for player {}", playerExternalId, err);
                    if (!ws.isClosed()) {
                        ws.close(WS_CLOSE_INTERNAL_ERROR, "Registration failed");
                    }
                });
    }

    private void sendAuthOrBadRequest(RoutingContext rc) {
        if (!authConfig.guestDevEnabled()) {
            sendError(rc, 401, "UNAUTHENTICATED", "Valid player session cookie is required");
        } else {
            sendError(rc, 400, "INVALID_PLAYER_ID",
                    "Query parameter 'playerId', header 'X-Player-Id', or session cookie is required");
        }
    }

    private void sendError(RoutingContext rc, int statusCode, String code, String message) {
        ErrorResponse error = new ErrorResponse(code, message, null);
        String json;
        try {
            json = objectMapper.writeValueAsString(error);
        } catch (JacksonException e) {
            json = "{\"code\":\"" + code + "\",\"message\":\"" + message + "\"}";
        }
        rc.response()
                .setStatusCode(statusCode)
                .putHeader("Content-Type", "application/json")
                .end(json);
    }

    private static UUID parseUuid(String raw) {
        return net.vekn.vtes.service.ErrorResponses.parseOptionalUuid(raw);
    }

    private static final class VertxClientSocket implements FrontendSessionManager.ClientSocket {
        private final ServerWebSocket delegate;

        private VertxClientSocket(ServerWebSocket delegate) {
            this.delegate = delegate;
        }

        @Override
        public void sendText(String payload) {
            if (!delegate.isClosed()) {
                delegate.writeTextMessage(payload);
            }
        }

        @Override
        public void close(int statusCode, String reason) {
            if (!delegate.isClosed()) {
                delegate.close((short) statusCode, reason);
            }
        }

        @Override
        public boolean isOpen() {
            return !delegate.isClosed();
        }
    }
}
