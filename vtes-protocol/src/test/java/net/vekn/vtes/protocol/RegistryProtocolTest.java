package net.vekn.vtes.protocol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistryProtocolTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldRoundTripAndValidateInstanceAndRouteContracts() throws Exception {
        BackendInstanceRegistration backend = new BackendInstanceRegistration(
                "backend-1", "http://vtes-backend:8080", 4, 30_000L);
        String backendJson = MAPPER.writeValueAsString(backend);
        assertThat(MAPPER.readValue(backendJson, BackendInstanceRegistration.class)).isEqualTo(backend);

        FrontendInstanceRegistration frontend = new FrontendInstanceRegistration(
                "frontend-1", "http://vtes-frontend:8080", 15_000L);
        String frontendJson = MAPPER.writeValueAsString(frontend);
        assertThat(MAPPER.readValue(frontendJson, FrontendInstanceRegistration.class)).isEqualTo(frontend);

        UUID playerId = UUID.randomUUID();
        PlayerRegistrationRequest playerReq = new PlayerRegistrationRequest(
                playerId, "frontend-1", "http://vtes-frontend:8080", 2L, 60_000L, "key-2");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(playerReq), PlayerRegistrationRequest.class))
                .isEqualTo(playerReq);

        PlayerRoute currentRoute = new PlayerRoute(
                playerId, "frontend-1", "http://vtes-frontend:8080", 2L, 1_700_000_060_000L, "key-2");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(currentRoute), PlayerRoute.class))
                .isEqualTo(currentRoute);

        PlayerRegistrationResponse withoutPrev = new PlayerRegistrationResponse(currentRoute, null);
        JsonNode withoutPrevNode = MAPPER.readTree(MAPPER.writeValueAsString(withoutPrev));
        assertThat(withoutPrevNode.has("previousRoute")).isFalse();
        assertThat(MAPPER.treeToValue(withoutPrevNode, PlayerRegistrationResponse.class)).isEqualTo(withoutPrev);

        PlayerRoute prevRoute = new PlayerRoute(
                playerId, "frontend-0", "http://vtes-frontend-0:8080", 1L, 1_700_000_030_000L, "key-1");
        PlayerRegistrationResponse withPrev = new PlayerRegistrationResponse(currentRoute, prevRoute);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(withPrev), PlayerRegistrationResponse.class))
                .isEqualTo(withPrev);

        UUID gameId = UUID.randomUUID();
        ClaimGameRequest blankHintClaim = new ClaimGameRequest(gameId, "   ", 0L);
        assertThat(blankHintClaim.preferredBackendId()).isNull();
        JsonNode claimNode = MAPPER.readTree(MAPPER.writeValueAsString(blankHintClaim));
        assertThat(claimNode.has("preferredBackendId")).isFalse();
        assertThat(MAPPER.treeToValue(claimNode, ClaimGameRequest.class)).isEqualTo(blankHintClaim);

        ClaimGameRequest preferredClaim = new ClaimGameRequest(gameId, "backend-2", 45_000L);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(preferredClaim), ClaimGameRequest.class))
                .isEqualTo(preferredClaim);

        GameRoute gameRoute = new GameRoute(
                gameId, "backend-2", "http://vtes-backend-2:8080", 3L, 1_700_000_045_000L);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(gameRoute), GameRoute.class)).isEqualTo(gameRoute);

        GameSnapshot.CreateRequest createSnap = new GameSnapshot.CreateRequest(1L, "[{\"id\":\"g1\"}]");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(createSnap), GameSnapshot.CreateRequest.class))
                .isEqualTo(createSnap);

        GameSnapshot.SaveRequest saveSnap = new GameSnapshot.SaveRequest(2L, 3L, "[{\"id\":\"g1\",\"v\":3}]");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(saveSnap), GameSnapshot.SaveRequest.class))
                .isEqualTo(saveSnap);

        GameSnapshot.Snapshot snapshot = new GameSnapshot.Snapshot(
                gameId, 2L, 4L, "[{\"id\":\"g1\"}]", 1_700_000_123_000L);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(snapshot), GameSnapshot.Snapshot.class))
                .isEqualTo(snapshot);

        GameSnapshot.Summary summary = new GameSnapshot.Summary(gameId, 2L, 4L, 1_700_000_123_000L);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(summary), GameSnapshot.Summary.class))
                .isEqualTo(summary);
    }

    @Test
    void shouldRejectNullAndInvalidArguments() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(() -> new BackendInstanceRegistration(null, "http://b", 0, 1000L))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new BackendInstanceRegistration(" ", "http://b", 0, 1000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BackendInstanceRegistration("b1", "", 0, 1000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BackendInstanceRegistration("b1", "http://b", -1, 1000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BackendInstanceRegistration("b1", "http://b", 0, 0L))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new FrontendInstanceRegistration(null, "http://f", 1000L))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new FrontendInstanceRegistration("f1", "  ", 1000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FrontendInstanceRegistration("f1", "http://f", -5L))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new PlayerRegistrationRequest(null, "f1", "http://f", 1L, 1000L, "k1"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new PlayerRegistrationRequest(id, " ", "http://f", 1L, 1000L, "k1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerRegistrationRequest(id, "f1", "http://f", 0L, 1000L, "k1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerRegistrationRequest(id, "f1", "http://f", 1L, 0L, "k1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerRegistrationRequest(id, "f1", "http://f", 1L, 1000L, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new PlayerRegistrationRequest(id, "f1", "http://f", 1L, 1000L, "  "))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new PlayerRoute(id, "f1", "http://f", 0L, 0L, "k1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerRoute(id, "f1", "http://f", 1L, -1L, "k1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerRoute(id, "f1", "http://f", 1L, 0L, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new PlayerRoute(id, "f1", "http://f", 1L, 0L, " "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerRegistrationResponse(null, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new ClaimGameRequest(null, null, 0L))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClaimGameRequest(id, null, -1L))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new GameRoute(null, "b1", "http://b", 1L, 0L))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new GameRoute(id, "b1", " ", 1L, 0L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameRoute(id, "b1", "http://b", 0L, 0L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameRoute(id, "b1", "http://b", 1L, -1L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
