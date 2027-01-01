package net.vekn.vtes.frontend;

import net.vekn.vtes.protocol.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class FrontendSessionManagerTest {

    private static final ObjectMapper MAPPER = JsonMapper.builder().build();
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC);

    private static final class FakeClientSocket implements FrontendSessionManager.ClientSocket {
        private final List<String> sentFrames = new CopyOnWriteArrayList<>();
        private final AtomicBoolean open = new AtomicBoolean(true);
        private int closeCode = -1;
        private String closeReason;

        @Override
        public void sendText(String payload) {
            sentFrames.add(payload);
        }

        @Override
        public void close(int statusCode, String reason) {
            open.set(false);
            closeCode = statusCode;
            closeReason = reason;
        }

        @Override
        public boolean isOpen() {
            return open.get();
        }
    }

    private static final class StubClusterClient implements FrontendClusterClient {
        private final Map<UUID, PlayerRoute> playerRoutes = new ConcurrentHashMap<>();
        private final Map<UUID, GameRoute> gameRoutes = new ConcurrentHashMap<>();
        private final List<String> remoteSupersedes = new ArrayList<>();
        private final List<SubscribeGameRequest> subscribed = new ArrayList<>();
        private final List<String> unsubscribed = new ArrayList<>();
        private final List<InboundMessageEnvelope> forwarded = new ArrayList<>();
        private final Map<String, BackendCallResult> messageResultsByUrl = new ConcurrentHashMap<>();

        @Override
        public void registerFrontend(FrontendInstanceRegistration registration) {
        }

        @Override
        public void unregisterFrontend(String instanceId) {
        }

        @Override
        public PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request) {
            PlayerRoute previous = playerRoutes.get(request.playerExternalId());
            if (previous != null && previous.connectionEpoch() > request.connectionEpoch()) {
                return new PlayerRegistrationResponse(previous, null);
            }
            PlayerRoute current = new PlayerRoute(
                    request.playerExternalId(),
                    request.frontendInstanceId(),
                    request.frontendBaseUrl(),
                    request.connectionEpoch(),
                    2_000_000_000_000L,
                    request.deliveryKey());
            playerRoutes.put(request.playerExternalId(), current);
            return new PlayerRegistrationResponse(current, previous);
        }

        @Override
        public void unregisterPlayer(UUID playerExternalId, long connectionEpoch) {
            playerRoutes.compute(playerExternalId, (id, existing) ->
                    (existing != null && existing.connectionEpoch() == connectionEpoch) ? null : existing);
        }

        @Override
        public Optional<GameRoute> findGame(UUID gameId) {
            return Optional.ofNullable(gameRoutes.get(gameId));
        }

        @Override
        public Optional<GameRoute> claimGame(UUID gameId) {
            return Optional.ofNullable(gameRoutes.get(gameId));
        }

        @Override
        public void supersedeRemoteSession(
                String frontendBaseUrl,
                UUID playerExternalId,
                long supersededByEpoch,
                String deliveryKey) {
            remoteSupersedes.add(frontendBaseUrl + "|" + playerExternalId + "|" + supersededByEpoch + "|" + deliveryKey);
        }

        @Override
        public BackendCallResult subscribeGame(String backendBaseUrl, SubscribeGameRequest request) {
            subscribed.add(request);
            return BackendCallResult.ok();
        }

        @Override
        public void unsubscribeGame(String backendBaseUrl, UUID gameId, UUID playerExternalId) {
            unsubscribed.add(backendBaseUrl + "|" + gameId + "|" + playerExternalId);
        }

        @Override
        public BackendCallResult sendInboundMessage(String backendBaseUrl, InboundMessageEnvelope envelope) {
            forwarded.add(envelope);
            return messageResultsByUrl.getOrDefault(backendBaseUrl, BackendCallResult.ok());
        }

        @Override
        public List<BackendInstanceRegistration> listBackends() {
            return List.of();
        }

        @Override
        public List<GameLobby.LobbyState> listOpenLobbies(String backendBaseUrl) {
            return List.of();
        }

        @Override
        public ProxyHttpResponse listPreconstructedDecks(
                String backendBaseUrl,
                GameLobby.DeckValidatorType validator) {
            return new ProxyHttpResponse(200, "[]");
        }

        @Override
        public ProxyHttpResponse createScenario(String backendBaseUrl, CreateScenarioRequest request) {
            return new ProxyHttpResponse(201, "{}");
        }

        @Override
        public ProxyHttpResponse createLobby(String backendBaseUrl, GameLobby.CreateLobbyRequest request) {
            return new ProxyHttpResponse(201, "{}");
        }

        @Override
        public ProxyHttpResponse getLobby(String backendBaseUrl, UUID gameId) {
            return new ProxyHttpResponse(200, "{}");
        }

        @Override
        public ProxyHttpResponse joinLobby(String backendBaseUrl, UUID gameId, GameLobby.JoinLobbyRequest request) {
            return new ProxyHttpResponse(200, "{}");
        }

        @Override
        public ProxyHttpResponse selectLobbyDeck(
                String backendBaseUrl, UUID gameId, GameLobby.SelectDeckRequest request) {
            return new ProxyHttpResponse(200, "{}");
        }

        @Override
        public ProxyHttpResponse startLobby(String backendBaseUrl, UUID gameId, GameLobby.StartLobbyRequest request) {
            return new ProxyHttpResponse(200, "{}");
        }
    }

    @Test
    void shouldHandleLifecycleSupersedingPingDeliveryAndStaleBackendRetry() throws Exception {
        StubClusterClient cluster = new StubClusterClient();
        FrontendSessionManager manager = new FrontendSessionManager(
                cluster, MAPPER, "frontend-1", "http://fe-1:8080", 60_000L, FIXED_CLOCK);

        UUID aliceExt = UUID.randomUUID();
        UUID offlineExt = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        // Previous remote route on frontend-0 gets superseded on Alice's first local connect
        cluster.playerRoutes.put(aliceExt, new PlayerRoute(
                aliceExt, "frontend-0", "http://fe-0:8080", 10L, 2_000_000_000_000L, "remote-key-10"));

        FakeClientSocket socket1 = new FakeClientSocket();
        long epoch1 = manager.onConnect(aliceExt, socket1);
        assertThat(cluster.remoteSupersedes)
                .containsExactly("http://fe-0:8080|" + aliceExt + "|" + epoch1 + "|remote-key-10");
        assertThat(manager.activeSessionCount()).isEqualTo(1);
        String key1 = cluster.playerRoutes.get(aliceExt).deliveryKey();
        assertThat(key1).isNotBlank();

        // Local reconnect supersedes socket1, rotates deliveryKey, and ignores delayed socket1 disconnect cleanup
        FakeClientSocket socket2 = new FakeClientSocket();
        long epoch2 = manager.onConnect(aliceExt, socket2);
        assertThat(epoch2).isGreaterThan(epoch1);
        assertThat(socket1.isOpen()).isFalse();
        assertThat(socket1.closeCode).isEqualTo(FrontendSessionManager.WS_CLOSE_SUPERSEDED);
        String key2 = cluster.playerRoutes.get(aliceExt).deliveryKey();
        assertThat(key2).isNotBlank().isNotEqualTo(key1);

        manager.onDisconnect(aliceExt, epoch1);
        assertThat(manager.activeSessionCount()).isEqualTo(1);
        assertThat(cluster.playerRoutes.get(aliceExt).connectionEpoch()).isEqualTo(epoch2);

        // Ping -> Pong
        manager.onClientText(aliceExt, epoch2, "{\"type\":\"PING\",\"timestamp\":12345}");
        JsonNode pong = MAPPER.readTree(socket2.sentFrames.getLast());
        assertThat(pong.get("type").asString()).isEqualTo(WsFrameTypes.PONG);
        assertThat(pong.get("timestamp").asLong()).isEqualTo(12345L);

        // Stale frame on old epoch1 is ignored
        int frameCountBefore = socket2.sentFrames.size();
        manager.onClientText(aliceExt, epoch1, "{\"type\":\"PING\",\"timestamp\":999}");
        assertThat(socket2.sentFrames).hasSize(frameCountBefore);

        // Outbound deliver enforces deliveryKey, delivers for Alice, and returns OFFLINE for offline player
        assertThat(manager.deliver(new OutboundMessageEnvelope(
                aliceExt, gameId, 1L, "{\"type\":\"GAME_STATE\"}"), null))
                .isEqualTo(FrontendSessionManager.DeliveryResult.UNAUTHORIZED);
        assertThat(manager.deliver(new OutboundMessageEnvelope(
                aliceExt, gameId, 1L, "{\"type\":\"GAME_STATE\"}"), key1))
                .isEqualTo(FrontendSessionManager.DeliveryResult.UNAUTHORIZED);
        assertThat(manager.deliver(new OutboundMessageEnvelope(
                aliceExt, gameId, 1L, "{\"type\":\"GAME_STATE\"}"), key2))
                .isEqualTo(FrontendSessionManager.DeliveryResult.DELIVERED);
        assertThat(socket2.sentFrames.getLast()).isEqualTo("{\"type\":\"GAME_STATE\"}");
        assertThat(manager.deliver(new OutboundMessageEnvelope(
                offlineExt, gameId, 1L, "{\"type\":\"GAME_STATE\"}"), key2))
                .isEqualTo(FrontendSessionManager.DeliveryResult.OFFLINE);

        // Subscribe Alice as player and a local spectator to game routed to backend-1
        UUID spectatorExt = UUID.randomUUID();
        FakeClientSocket spectatorSocket = new FakeClientSocket();
        long spectatorEpoch = manager.onConnect(spectatorExt, spectatorSocket);
        cluster.gameRoutes.put(gameId, new GameRoute(
                gameId, "backend-1", "http://be-1:8082", 1L, 2_000_000_000_000L));
        manager.onClientText(aliceExt, epoch2,
                "{\"type\":\"SUBSCRIBE_GAME\",\"gameId\":\"" + gameId + "\",\"asSpectator\":false}");
        manager.onClientText(spectatorExt, spectatorEpoch,
                "{\"type\":\"SUBSCRIBE_GAME\",\"gameId\":\"" + gameId + "\",\"asSpectator\":true}");
        assertThat(cluster.subscribed).hasSize(2);
        assertThat(cluster.subscribed.getFirst().leaseEpoch()).isEqualTo(1L);

        // Cached backend-1 returns STALE_ROUTE -> invalidates cache, claims backend-2 (epoch=2),
        // retries & succeeds, and proactively re-subscribes local spectators on backend-2
        cluster.messageResultsByUrl.put("http://be-1:8082",
                FrontendClusterClient.BackendCallResult.staleRoute("STALE_LEASE", "Fenced"));
        cluster.gameRoutes.put(gameId, new GameRoute(
                gameId, "backend-2", "http://be-2:8083", 2L, 2_000_000_000_000L));
        String movePayload = "{\"type\":\"PASS_ACTION_IMPULSE\",\"gameId\":\"" + gameId + "\"}";
        manager.onClientText(aliceExt, epoch2, movePayload);

        assertThat(cluster.forwarded).hasSize(2);
        assertThat(cluster.forwarded.get(0).leaseEpoch()).isEqualTo(1L);
        assertThat(cluster.forwarded.get(1).leaseEpoch()).isEqualTo(2L);
        assertThat(cluster.subscribed).hasSize(3);
        assertThat(cluster.subscribed.getLast().playerExternalId()).isEqualTo(spectatorExt);
        assertThat(cluster.subscribed.getLast().leaseEpoch()).isEqualTo(2L);
        assertThat(cluster.subscribed.getLast().spectator()).isTrue();

        // Client validation error emits structured ERROR frame without retrying
        cluster.messageResultsByUrl.put("http://be-2:8083",
                FrontendClusterClient.BackendCallResult.clientError("INVALID_MESSAGE", "Not impulse holder"));
        int forwardedBefore = cluster.forwarded.size();
        manager.onClientText(aliceExt, epoch2, movePayload);
        assertThat(cluster.forwarded).hasSize(forwardedBefore + 1);
        JsonNode errFrame = MAPPER.readTree(socket2.sentFrames.getLast());
        assertThat(errFrame.get("type").asString()).isEqualTo(WsFrameTypes.ERROR);
        assertThat(errFrame.get("code").asString()).isEqualTo("INVALID_MESSAGE");
        assertThat(errFrame.get("gameId").asString()).isEqualTo(gameId.toString());

        // Malformed JSON emits INVALID_JSON ERROR frame
        manager.onClientText(aliceExt, epoch2, "{broken");
        JsonNode jsonErr = MAPPER.readTree(socket2.sentFrames.getLast());
        assertThat(jsonErr.get("type").asString()).isEqualTo(WsFrameTypes.ERROR);
        assertThat(jsonErr.get("code").asString()).isEqualTo("INVALID_JSON");

        // Remote supersede rejects wrong/missing key, ignores stale epoch, and closes on newer epoch with valid key
        assertThat(manager.supersedeLocalSession(aliceExt, epoch2 + 1L, null))
                .isEqualTo(FrontendSessionManager.SupersedeResult.UNAUTHORIZED);
        assertThat(manager.supersedeLocalSession(aliceExt, epoch2 + 1L, key1))
                .isEqualTo(FrontendSessionManager.SupersedeResult.UNAUTHORIZED);
        assertThat(socket2.isOpen()).isTrue();
        assertThat(manager.supersedeLocalSession(aliceExt, epoch2, key2))
                .isEqualTo(FrontendSessionManager.SupersedeResult.NO_OP);
        assertThat(manager.supersedeLocalSession(aliceExt, epoch2 + 1L, key2))
                .isEqualTo(FrontendSessionManager.SupersedeResult.SUPERSEDED);
        assertThat(socket2.isOpen()).isFalse();
        manager.onDisconnect(spectatorExt, spectatorEpoch);
        assertThat(manager.activeSessionCount()).isZero();
    }
}
