package net.vekn.vtes.frontend;

import java.util.Objects;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.vertx.core.Vertx;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import net.vekn.vtes.protocol.ErrorResponse;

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
    private final Vertx vertx;
    private final ObjectMapper objectMapper;

    /**
     * Constructs the WebSocket router.
     *
     * @param sessionManager session and routing coordinator, must not be null
     * @param vertx          Vert.x runtime for worker-thread execution, must not be null
     * @param objectMapper   Jackson mapper for handshake error payloads, must not be null
     */
    @Inject
    public FrontendWebSocketRouter(
            FrontendSessionManager sessionManager,
            Vertx vertx,
            ObjectMapper objectMapper) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager is null");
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
        UUID playerExternalId = parseUuid(rawPlayerId);
        if (playerExternalId == null) {
            sendBadRequest(rc);
            return;
        }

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

    private void sendBadRequest(RoutingContext rc) {
        ErrorResponse error = new ErrorResponse(
                "INVALID_PLAYER_ID",
                "Query parameter 'playerId' or header 'X-Player-Id' must be a valid UUID",
                null);
        String json;
        try {
            json = objectMapper.writeValueAsString(error);
        } catch (JsonProcessingException e) {
            json = "{\"code\":\"INVALID_PLAYER_ID\",\"message\":\"Invalid playerId\"}";
        }
        rc.response()
                .setStatusCode(400)
                .putHeader("Content-Type", "application/json")
                .end(json);
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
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
