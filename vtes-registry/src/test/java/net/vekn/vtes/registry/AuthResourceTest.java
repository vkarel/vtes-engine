package net.vekn.vtes.registry;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.PlayerAuth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class AuthResourceTest {

    @Inject
    PlayerAccountStore accountStore;

    @BeforeEach
    void setUp() {
        accountStore.clear();
    }

    @Test
    void shouldExposeRegisterLoginOAuthSessionLookupAndLogoutEndpoints() {
        String token = given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.RegisterRequest("alice_reg", "secret1234", "Alice", "alice@example.org"))
                .when().post("/api/v1/registry/auth/register")
                .then()
                .statusCode(201)
                .body("sessionToken", notNullValue())
                .body("profile.username", is("alice_reg"))
                .body("profile.displayName", is("Alice"))
                .extract().path("sessionToken");

        // Duplicate username -> 409 USERNAME_TAKEN
        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.RegisterRequest("ALICE_REG", "secret1234", "Alice2", null))
                .when().post("/api/v1/registry/auth/register")
                .then()
                .statusCode(409)
                .body("code", is("USERNAME_TAKEN"));

        // Duplicate email -> 409 EMAIL_TAKEN
        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.RegisterRequest("bob_reg", "secret1234", "Bob", "ALICE@EXAMPLE.ORG"))
                .when().post("/api/v1/registry/auth/register")
                .then()
                .statusCode(409)
                .body("code", is("EMAIL_TAKEN"));

        // Lookup session succeeds
        String playerId = given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.SessionTokenRequest(token))
                .when().post("/api/v1/registry/auth/session")
                .then()
                .statusCode(200)
                .body("username", is("alice_reg"))
                .extract().path("playerId");

        // Wrong password -> 401 INVALID_CREDENTIALS
        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.LoginRequest("alice_reg", "wrong-pass"))
                .when().post("/api/v1/registry/auth/login")
                .then()
                .statusCode(401)
                .body("code", is("INVALID_CREDENTIALS"));

        // Valid login -> 200 OK
        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.LoginRequest("alice_reg", "secret1234"))
                .when().post("/api/v1/registry/auth/login")
                .then()
                .statusCode(200)
                .body("profile.playerId", is(playerId));

        // OAuth login with verified matching email auto-links to Alice
        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.OAuthLoginRequest(
                        PlayerAuth.AuthProvider.GOOGLE, "sub-123", "alice@example.org", true, "Alice G"))
                .when().post("/api/v1/registry/auth/oauth")
                .then()
                .statusCode(200)
                .body("profile.playerId", is(playerId))
                .body("profile.linkedProviders", contains("google"));

        // Logout revokes token
        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.SessionTokenRequest(token))
                .when().post("/api/v1/registry/auth/logout")
                .then()
                .statusCode(204);

        given()
                .contentType(ContentType.JSON)
                .body(new PlayerAuth.SessionTokenRequest(token))
                .when().post("/api/v1/registry/auth/session")
                .then()
                .statusCode(401)
                .body("code", is("INVALID_SESSION"));
    }
}
