package net.vekn.vtes.backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.opentelemetry.api.OpenTelemetry;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.GameSnapshot;
import net.vekn.vtes.protocol.TraceHeaders;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistryGameStoreTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private HttpServer server;
    private RegistryGameStore store;
    private final Map<UUID, GameSnapshot.Snapshot> backing = new ConcurrentHashMap<>();
    private final AtomicReference<String> lastCorrelationId = new AtomicReference<>();

    @BeforeEach
    void setUp() throws IOException {
        backing.clear();
        lastCorrelationId.set(null);
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/registry/games/", this::handleSnapshotRequest);
        server.start();
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        store = new RegistryGameStore(baseUrl, MAPPER, OpenTelemetry.noop());
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldCreateLoadSaveDeleteAndPropagateCorrelationIdAndFencingErrors() {
        UUID gameId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();

        assertThat(store.load(gameId)).isEmpty();

        MDC.put(TraceHeaders.MDC_CORRELATION_ID, "corr-snap-1");
        GameStore.StoredGameSnapshot created = store.create(gameId, 1L, "[{\"id\":\"e1\"}]");
        assertThat(created.gameId()).isEqualTo(gameId);
        assertThat(created.leaseEpoch()).isEqualTo(1L);
        assertThat(created.version()).isEqualTo(1L);
        assertThat(created.stateJson()).isEqualTo("[{\"id\":\"e1\"}]");
        assertThat(lastCorrelationId.get()).isEqualTo("corr-snap-1");

        assertThatThrownBy(() -> store.create(gameId, 1L, "[{\"dup\":true}]"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already exists");

        assertThat(store.load(gameId)).contains(created);

        GameStore.StoredGameSnapshot saved = store.save(gameId, 2L, 1L, "[{\"id\":\"e1\",\"v\":2}]");
        assertThat(saved.leaseEpoch()).isEqualTo(2L);
        assertThat(saved.version()).isEqualTo(2L);
        assertThat(store.load(gameId)).contains(saved);

        assertThatThrownBy(() -> store.save(gameId, 1L, 2L, "[{\"stale\":true}]"))
                .isInstanceOf(GameStore.StaleLeaseException.class)
                .hasMessageContaining("leaseEpoch");

        assertThatThrownBy(() -> store.save(gameId, 2L, 1L, "[{\"stale\":true}]"))
                .isInstanceOf(GameStore.StaleLeaseException.class)
                .hasMessageContaining("version");

        assertThatThrownBy(() -> store.save(missingId, 1L, 1L, "[{\"missing\":true}]"))
                .isInstanceOf(GameStore.GameNotFoundException.class);

        store.delete(gameId);
        assertThat(store.load(gameId)).isEmpty();
    }

    private void handleSnapshotRequest(HttpExchange exchange) throws IOException {
        lastCorrelationId.set(exchange.getRequestHeaders().getFirst(TraceHeaders.X_CORRELATION_ID));
        String path = exchange.getRequestURI().getPath();
        String suffix = path.substring("/api/v1/registry/games/".length());
        String[] parts = suffix.split("/");
        if (parts.length != 2 || !"snapshot".equals(parts[1])) {
            writeJson(exchange, 404, new ErrorResponse("NOT_FOUND", "Unknown path", null));
            return;
        }
        UUID gameId = UUID.fromString(parts[0]);
        String method = exchange.getRequestMethod();
        switch (method) {
            case "GET" -> {
                GameSnapshot.Snapshot snap = backing.get(gameId);
                if (snap == null) {
                    writeJson(exchange, 404, new ErrorResponse("GAME_SNAPSHOT_NOT_FOUND", "Not found", gameId));
                } else {
                    writeJson(exchange, 200, snap);
                }
            }
            case "POST" -> {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                GameSnapshot.CreateRequest req = MAPPER.readValue(body, GameSnapshot.CreateRequest.class);
                GameSnapshot.Snapshot created = new GameSnapshot.Snapshot(
                        gameId, req.leaseEpoch(), 1L, req.stateJson(), System.currentTimeMillis());
                if (backing.putIfAbsent(gameId, created) != null) {
                    writeJson(exchange, 409, new ErrorResponse("SNAPSHOT_ALREADY_EXISTS", "Already exists", gameId));
                } else {
                    writeJson(exchange, 201, created);
                }
            }
            case "PUT" -> {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                GameSnapshot.SaveRequest req = MAPPER.readValue(body, GameSnapshot.SaveRequest.class);
                GameSnapshot.Snapshot existing = backing.get(gameId);
                if (existing == null) {
                    writeJson(exchange, 404, new ErrorResponse("GAME_SNAPSHOT_NOT_FOUND", "Not found", gameId));
                    return;
                }
                if (req.leaseEpoch() < existing.leaseEpoch()) {
                    writeJson(exchange, 409, new ErrorResponse("STALE_LEASE",
                            "Fenced by newer leaseEpoch " + existing.leaseEpoch(), gameId));
                    return;
                }
                if (req.expectedVersion() != existing.version()) {
                    writeJson(exchange, 409, new ErrorResponse("STALE_LEASE",
                            "Snapshot version mismatch: expected " + req.expectedVersion(), gameId));
                    return;
                }
                GameSnapshot.Snapshot updated = new GameSnapshot.Snapshot(
                        gameId, req.leaseEpoch(), existing.version() + 1L, req.stateJson(), System.currentTimeMillis());
                backing.put(gameId, updated);
                writeJson(exchange, 200, updated);
            }
            case "DELETE" -> {
                backing.remove(gameId);
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
            }
            default -> writeJson(exchange, 405, new ErrorResponse("METHOD_NOT_ALLOWED", method, gameId));
        }
    }

    private static void writeJson(HttpExchange exchange, int status, Object payload) throws IOException {
        byte[] bytes = MAPPER.writeValueAsBytes(payload);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
