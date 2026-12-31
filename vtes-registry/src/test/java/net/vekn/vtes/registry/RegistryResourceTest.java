package net.vekn.vtes.registry;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class RegistryResourceTest {

    @Inject
    RegistryStore store;

    @Inject
    GameSnapshotStore snapshotStore;

    @BeforeEach
    void resetStore() {
        store.clear();
        snapshotStore.clear();
    }

    @Test
    void shouldExposeHealthEndpointAndFullRoutingLifecycle() {
        given()
                .when().get("/api/v1/registry/health")
                .then()
                .statusCode(200)
                .body("status", is("UP"));

        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        // Claiming before any backend registers returns 503 NO_HEALTHY_BACKEND
        given()
                .contentType(ContentType.JSON)
                .post("/api/v1/registry/games/{gameId}/claim", gameId)
                .then()
                .statusCode(503)
                .body("code", is("NO_HEALTHY_BACKEND"));

        // Register two backends and two frontends
        given().contentType(ContentType.JSON)
                .body(new BackendInstanceRegistration("backend-heavy", "http://b-heavy:8080", 8, 30_000L))
                .put("/api/v1/registry/instances/backends/backend-heavy")
                .then().statusCode(204);
        given().contentType(ContentType.JSON)
                .body(new BackendInstanceRegistration("backend-light", "http://b-light:8080", 1, 30_000L))
                .put("/api/v1/registry/instances/backends/backend-light")
                .then().statusCode(204);
        given().contentType(ContentType.JSON)
                .body(new FrontendInstanceRegistration("frontend-1", "http://fe1:8080", 30_000L))
                .put("/api/v1/registry/instances/frontends/frontend-1")
                .then().statusCode(204);
        given().contentType(ContentType.JSON)
                .body(new FrontendInstanceRegistration("frontend-2", "http://fe2:8080", 30_000L))
                .put("/api/v1/registry/instances/frontends/frontend-2")
                .then().statusCode(204);

        // Register player on frontend-1 then supersede on frontend-2
        PlayerRegistrationResponse firstReg = given()
                .contentType(ContentType.JSON)
                .body(new PlayerRegistrationRequest(playerId, "frontend-1", "http://fe1:8080", 1L, 60_000L, "key-1"))
                .put("/api/v1/registry/players/{playerExternalId}", playerId)
                .then().statusCode(200)
                .extract().as(PlayerRegistrationResponse.class);
        assertThat(firstReg.currentRoute().frontendInstanceId()).isEqualTo("frontend-1");
        assertThat(firstReg.currentRoute().deliveryKey()).isEqualTo("key-1");
        assertThat(firstReg.previousRoute()).isNull();

        PlayerRegistrationResponse secondReg = given()
                .contentType(ContentType.JSON)
                .body(new PlayerRegistrationRequest(playerId, "frontend-2", "http://fe2:8080", 2L, 60_000L, "key-2"))
                .put("/api/v1/registry/players/{playerExternalId}", playerId)
                .then().statusCode(200)
                .extract().as(PlayerRegistrationResponse.class);
        assertThat(secondReg.currentRoute().frontendInstanceId()).isEqualTo("frontend-2");
        assertThat(secondReg.currentRoute().deliveryKey()).isEqualTo("key-2");
        assertThat(secondReg.previousRoute()).isNotNull();
        assertThat(secondReg.previousRoute().frontendInstanceId()).isEqualTo("frontend-1");
        assertThat(secondReg.previousRoute().deliveryKey()).isEqualTo("key-1");

        PlayerRoute lookedUpPlayer = given()
                .get("/api/v1/registry/players/{playerExternalId}", playerId)
                .then().statusCode(200)
                .extract().as(PlayerRoute.class);
        assertThat(lookedUpPlayer.frontendInstanceId()).isEqualTo("frontend-2");
        assertThat(lookedUpPlayer.deliveryKey()).isEqualTo("key-2");

        // Stale disconnect on epoch 1 returns 409; epoch 2 deletes cleanly
        given().queryParam("connectionEpoch", 1L)
                .delete("/api/v1/registry/players/{playerExternalId}", playerId)
                .then().statusCode(409);
        given().queryParam("connectionEpoch", 2L)
                .delete("/api/v1/registry/players/{playerExternalId}", playerId)
                .then().statusCode(204);
        given().get("/api/v1/registry/players/{playerExternalId}", playerId)
                .then().statusCode(404);

        // Claim selects least-loaded backend (backend-light, leaseEpoch 1) and echoes X-Correlation-Id
        GameRoute claimed = given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-reg-claim-1")
                .body(new ClaimGameRequest(gameId, null, 0L))
                .post("/api/v1/registry/games/{gameId}/claim", gameId)
                .then().statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-reg-claim-1")
                .extract().as(GameRoute.class);
        assertThat(claimed.backendInstanceId()).isEqualTo("backend-light");
        assertThat(claimed.leaseEpoch()).isEqualTo(1L);

        // List registered live backends
        List<BackendInstanceRegistration> backends = given()
                .when().get("/api/v1/registry/instances/backends")
                .then().statusCode(200)
                .extract().jsonPath().getList("", BackendInstanceRegistration.class);
        assertThat(backends)
                .extracting(BackendInstanceRegistration::instanceId)
                .containsExactly("backend-heavy", "backend-light");

        // Lease renewal & conflict handling
        given().contentType(ContentType.JSON)
                .body(new LeaseRenewalRequest("backend-heavy", 1L, 30_000L))
                .put("/api/v1/registry/games/{gameId}/lease", gameId)
                .then().statusCode(409);
        GameRoute renewed = given().contentType(ContentType.JSON)
                .body(new LeaseRenewalRequest("backend-light", 1L, 45_000L))
                .put("/api/v1/registry/games/{gameId}/lease", gameId)
                .then().statusCode(200)
                .extract().as(GameRoute.class);
        assertThat(renewed.expiresAtEpochMs()).isGreaterThanOrEqualTo(claimed.expiresAtEpochMs());

        // Deregistering backend-light causes subsequent claim to move to backend-heavy with epoch 2
        given().delete("/api/v1/registry/instances/backends/backend-light")
                .then().statusCode(204);
        given().get("/api/v1/registry/games/{gameId}", gameId)
                .then().statusCode(404);

        GameRoute failedOver = given()
                .contentType(ContentType.JSON)
                .post("/api/v1/registry/games/{gameId}/claim", gameId)
                .then().statusCode(200)
                .extract().as(GameRoute.class);
        assertThat(failedOver.backendInstanceId()).isEqualTo("backend-heavy");
        assertThat(failedOver.leaseEpoch()).isEqualTo(2L);

        // Compare-and-release game lease
        given().queryParam("backendInstanceId", "backend-heavy").queryParam("leaseEpoch", 1L)
                .delete("/api/v1/registry/games/{gameId}", gameId)
                .then().statusCode(409);
        given().queryParam("backendInstanceId", "backend-heavy").queryParam("leaseEpoch", 2L)
                .delete("/api/v1/registry/games/{gameId}", gameId)
                .then().statusCode(204);

        // Prometheus metrics exposed
        given()
                .when().get("/q/metrics")
                .then()
                .statusCode(200)
                .body(containsString("vtes_registry_backends_active"))
                .body(containsString("vtes_registry_claims_total"));
    }

    @Test
    void shouldPersistLoadUpdateListAndDeleteGameSnapshotsOverRest() {
        UUID gameId = UUID.randomUUID();

        // Missing snapshot -> 404
        given()
                .when().get("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(404)
                .body("code", is("GAME_SNAPSHOT_NOT_FOUND"));

        // Create snapshot -> 201
        GameSnapshot.Snapshot created = given()
                .contentType(ContentType.JSON)
                .body(new GameSnapshot.CreateRequest(1L, "[{\"id\":\"e1\"}]"))
                .post("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(201)
                .extract().as(GameSnapshot.Snapshot.class);
        assertThat(created.gameId()).isEqualTo(gameId);
        assertThat(created.leaseEpoch()).isEqualTo(1L);
        assertThat(created.version()).isEqualTo(1L);

        // Duplicate create -> 409
        given()
                .contentType(ContentType.JSON)
                .body(new GameSnapshot.CreateRequest(1L, "[{\"id\":\"dup\"}]"))
                .post("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(409)
                .body("code", is("SNAPSHOT_ALREADY_EXISTS"));

        // Load -> 200
        GameSnapshot.Snapshot loaded = given()
                .when().get("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(200)
                .extract().as(GameSnapshot.Snapshot.class);
        assertThat(loaded).isEqualTo(created);

        // Save -> 200 with incremented version
        GameSnapshot.Snapshot updated = given()
                .contentType(ContentType.JSON)
                .body(new GameSnapshot.SaveRequest(2L, 1L, "[{\"id\":\"e1\",\"v\":2}]"))
                .put("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(200)
                .extract().as(GameSnapshot.Snapshot.class);
        assertThat(updated.leaseEpoch()).isEqualTo(2L);
        assertThat(updated.version()).isEqualTo(2L);

        // Stale lease epoch -> 409
        given()
                .contentType(ContentType.JSON)
                .body(new GameSnapshot.SaveRequest(1L, 2L, "[{\"stale\":true}]"))
                .put("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(409)
                .body("code", is("STALE_LEASE"));

        // Stale version -> 409
        given()
                .contentType(ContentType.JSON)
                .body(new GameSnapshot.SaveRequest(2L, 1L, "[{\"stale\":true}]"))
                .put("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(409)
                .body("code", is("STALE_LEASE"));

        // List summaries -> 200
        List<GameSnapshot.Summary> summaries = given()
                .when().get("/api/v1/registry/snapshots")
                .then().statusCode(200)
                .extract().jsonPath().getList("", GameSnapshot.Summary.class);
        assertThat(summaries)
                .extracting(GameSnapshot.Summary::gameId)
                .containsExactly(gameId);

        // Delete -> 204, then GET -> 404
        given()
                .when().delete("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(204);
        given()
                .when().get("/api/v1/registry/games/{gameId}/snapshot", gameId)
                .then().statusCode(404);
    }
}
