package net.vekn.vtes.frontend;

import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import javax.net.ssl.SSLSession;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class FrontendAuthTest {
    private static final ObjectMapper MAPPER = JsonMapper.builder().build();

    @Test
    void shouldAdvertiseOnlyEnabledAndConfiguredProvidersAndVerifySignedOAuthState() {
        Clock fixed = Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC);

        // Local config: password + guest-dev on; cloud SSO off (even if creds present) or missing creds
        FrontendAuthConfig localCfg = new FrontendAuthConfig(
                true, true,
                false, "g-id", "g-sec",
                true, "d-id", "",
                "", false, 3600, "test-secret", fixed);
        PlayerAuth.AuthProvidersResponse localProviders = localCfg.toProvidersResponse();
        assertThat(localProviders.passwordEnabled()).isTrue();
        assertThat(localProviders.guestDevEnabled()).isTrue();
        assertThat(localProviders.oauthProviders()).isEmpty();

        // Prod config: guest-dev off, both Google & Discord enabled + configured
        FrontendAuthConfig prodCfg = new FrontendAuthConfig(
                true, false,
                true, "g-id", "g-sec",
                true, "d-id", "d-sec",
                "https://vtes.example.org/", true, 86400, "shared-prod-secret", fixed);
        assertThat(prodCfg.toProvidersResponse().oauthProviders()).containsExactly("google", "discord");
        assertThat(prodCfg.publicBaseUrl()).isEqualTo("https://vtes.example.org");

        String signed = prodCfg.signOAuthState(PlayerAuth.AuthProvider.GOOGLE, "state-123", "verifier-abc");
        assertThat(prodCfg.verifyOAuthState(signed))
                .contains(new FrontendAuthConfig.VerifiedOAuthState(
                        PlayerAuth.AuthProvider.GOOGLE, "state-123", "verifier-abc"));
        assertThat(prodCfg.verifyOAuthState(signed + "tampered")).isEmpty();

        // Expired state rejected
        Clock expiredClock = Clock.fixed(Instant.ofEpochMilli(1_700_000_700_000L), ZoneOffset.UTC);
        FrontendAuthConfig laterCfg = new FrontendAuthConfig(
                true, false, true, "g-id", "g-sec", false, "", "",
                "", true, 86400, "shared-prod-secret", expiredClock);
        assertThat(laterCfg.verifyOAuthState(signed)).isEmpty();
    }

    @Test
    void shouldBuildPkceAuthorizeUrlAndExchangeGoogleAndDiscordIdentities() {
        Queue<HttpResponse<String>> responses = new ArrayDeque<>(List.of(
                fakeResponse(200, "{\"access_token\":\"ext-access-1\"}"),
                fakeResponse(200, "{\"sub\":\"g-999\",\"email\":\"alice@gmail.com\",\"email_verified\":true,\"name\":\"Alice G\"}"),
                fakeResponse(200, "{\"access_token\":\"ext-access-2\"}"),
                fakeResponse(200, "{\"id\":\"d-777\",\"email\":\"bob@discord.test\",\"verified\":true,\"global_name\":\"Bob D\",\"username\":\"bobd\"}")));

        OAuthProviderClient client = new OAuthProviderClient(
                new QueueHttpClient(responses),
                MAPPER,
                Map.of(
                        PlayerAuth.AuthProvider.GOOGLE, new OAuthProviderClient.ProviderEndpoints(
                                "https://auth.google.test/authorize",
                                "https://auth.google.test/token",
                                "https://auth.google.test/userinfo",
                                "openid email profile"),
                        PlayerAuth.AuthProvider.DISCORD, new OAuthProviderClient.ProviderEndpoints(
                                "https://auth.discord.test/authorize",
                                "https://auth.discord.test/token",
                                "https://auth.discord.test/userinfo",
                                "identify email")));

        URI authUri = client.buildAuthorizationUri(
                PlayerAuth.AuthProvider.GOOGLE,
                "g-client",
                "https://vtes.example.org/api/v1/frontend/auth/oauth/google/callback",
                "csrf-state",
                "pkce-verifier");
        assertThat(authUri.toString())
                .contains("code_challenge_method=S256")
                .contains("state=csrf-state")
                .contains("client_id=g-client");

        PlayerAuth.OAuthLoginRequest googleIdentity = client.exchangeCodeForIdentity(
                PlayerAuth.AuthProvider.GOOGLE, "g-client", "g-secret", "https://cb", "code-1", "pkce-verifier");
        assertThat(googleIdentity.provider()).isEqualTo(PlayerAuth.AuthProvider.GOOGLE);
        assertThat(googleIdentity.providerSubject()).isEqualTo("g-999");
        assertThat(googleIdentity.providerEmail()).isEqualTo("alice@gmail.com");
        assertThat(googleIdentity.providerEmailVerified()).isTrue();
        assertThat(googleIdentity.providerName()).isEqualTo("Alice G");

        PlayerAuth.OAuthLoginRequest discordIdentity = client.exchangeCodeForIdentity(
                PlayerAuth.AuthProvider.DISCORD, "d-client", "d-secret", "https://cb", "code-2", "pkce-verifier");
        assertThat(discordIdentity.provider()).isEqualTo(PlayerAuth.AuthProvider.DISCORD);
        assertThat(discordIdentity.providerSubject()).isEqualTo("d-777");
        assertThat(discordIdentity.providerName()).isEqualTo("Bob D");
    }

    @Test
    void shouldHandleRegisterLoginMeLogoutAndOAuthFlowWithHttpOnlyCookies() throws Exception {
        UUID playerId = UUID.randomUUID();
        PlayerAuth.PlayerProfile profile = new PlayerAuth.PlayerProfile(
                playerId, "alice", "Alice", "alice@example.org", List.of());
        PlayerAuth.AuthSessionResponse session = new PlayerAuth.AuthSessionResponse(
                "opaque-token-1", 1_900_000_000_000L, profile);
        String sessionJson = MAPPER.writeValueAsString(session);

        AtomicReference<String> activeToken = new AtomicReference<>();
        FrontendClusterClient stubCluster = new StubAuthClusterClient(profile, sessionJson, activeToken);

        Queue<HttpResponse<String>> oauthResponses = new ArrayDeque<>(List.of(
                fakeResponse(200, "{\"access_token\":\"ext-access-1\"}"),
                fakeResponse(200, "{\"sub\":\"g-sub\",\"email\":\"alice@example.org\",\"email_verified\":true,\"name\":\"Alice\"}")));
        OAuthProviderClient stubOAuth = new OAuthProviderClient(
                new QueueHttpClient(oauthResponses),
                MAPPER,
                Map.of(
                        PlayerAuth.AuthProvider.GOOGLE, new OAuthProviderClient.ProviderEndpoints(
                                "https://accounts.google.com/o/oauth2/v2/auth",
                                "https://oauth2.googleapis.com/token",
                                "https://openidconnect.googleapis.com/v1/userinfo",
                                "openid email profile"),
                        PlayerAuth.AuthProvider.DISCORD, new OAuthProviderClient.ProviderEndpoints(
                                "https://discord.com/oauth2/authorize",
                                "https://discord.com/api/oauth2/token",
                                "https://discord.com/api/users/@me",
                                "identify email")));

        FrontendAuthConfig cfg = new FrontendAuthConfig(
                true, false,
                true, "g-id", "g-sec",
                false, "", "",
                "https://vtes.example.org", true, 3600, "test-secret",
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));
        FrontendAuthResource resource = new FrontendAuthResource(cfg, stubCluster, stubOAuth, MAPPER);

        // Register returns 201 with profile body (no raw token in body) + HttpOnly Secure cookie
        Response regResp = resource.register(new PlayerAuth.RegisterRequest("alice", "secret1234", "Alice", null));
        assertThat(regResp.getStatus()).isEqualTo(201);
        assertThat(regResp.getEntity()).isEqualTo(profile);
        NewCookie sessionCookie = regResp.getCookies().get(FrontendAuthResource.SESSION_COOKIE);
        assertThat(sessionCookie).isNotNull();
        assertThat(sessionCookie.getValue()).isEqualTo("opaque-token-1");
        assertThat(sessionCookie.isHttpOnly()).isTrue();
        assertThat(sessionCookie.isSecure()).isTrue();

        // /me returns profile with cookie and 401 without cookie
        assertThat(resource.me("opaque-token-1").getStatus()).isEqualTo(200);
        assertThat(resource.me(null).getStatus()).isEqualTo(401);

        // Disabled provider returns 403
        assertThat(resource.startOAuth("discord", null, null).getStatus()).isEqualTo(403);

        // Enabled Google OAuth start sets signed state cookie and redirects
        Response startResp = resource.startOAuth("google", null, null);
        assertThat(startResp.getStatus()).isEqualTo(303);
        NewCookie stateCookie = startResp.getCookies().get(FrontendAuthResource.OAUTH_STATE_COOKIE);
        assertThat(stateCookie).isNotNull();
        assertThat(stateCookie.isHttpOnly()).isTrue();
        String expectedState = cfg.verifyOAuthState(stateCookie.getValue()).orElseThrow().state();

        // Callback with valid state sets vtes_session cookie and redirects to /
        Response cbResp = resource.oauthCallback(
                "google", "auth-code", expectedState, null, stateCookie.getValue(), null, null);
        assertThat(cbResp.getStatus()).isEqualTo(303);
        assertThat(cbResp.getLocation()).isEqualTo(URI.create("/"));
        assertThat(cbResp.getCookies().get(FrontendAuthResource.SESSION_COOKIE).getValue())
                .isEqualTo("opaque-token-1");

        // Callback with tampered state redirects with authError
        Response badCbResp = resource.oauthCallback(
                "google", "auth-code", "wrong-state", null, stateCookie.getValue(), null, null);
        assertThat(badCbResp.getStatus()).isEqualTo(303);
        assertThat(badCbResp.getLocation().toString()).contains("authError=invalid_oauth_state");

        // Logout clears cookie and revokes session
        Response logoutResp = resource.logout("opaque-token-1");
        assertThat(logoutResp.getStatus()).isEqualTo(204);
        assertThat(logoutResp.getCookies().get(FrontendAuthResource.SESSION_COOKIE).getMaxAge()).isZero();
        assertThat(resource.me("opaque-token-1").getStatus()).isEqualTo(401);

        // Guest play returns 201 with HttpOnly cookie when guestPlayEnabled=true
        Response guestResp = resource.loginAsGuest(new PlayerAuth.GuestLoginRequest("Guest Bob"));
        assertThat(guestResp.getStatus()).isEqualTo(201);
        assertThat(guestResp.getCookies().get(FrontendAuthResource.SESSION_COOKIE)).isNotNull();

        // Guest play returns 403 when guestPlayEnabled=false
        FrontendAuthConfig noGuestCfg = new FrontendAuthConfig(
                true, false, false, false, "", "", false, "", "", "", true, 3600, 1800, "sec",
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));
        FrontendAuthResource noGuestResource = new FrontendAuthResource(noGuestCfg, stubCluster, stubOAuth, MAPPER);
        assertThat(noGuestResource.loginAsGuest(new PlayerAuth.GuestLoginRequest("Guest Bob")).getStatus())
                .isEqualTo(403);
    }

    private static HttpResponse<String> fakeResponse(int statusCode, String body) {
        return new HttpResponse<>() {
            @Override
            public int statusCode() {
                return statusCode;
            }

            @Override
            public HttpRequest request() {
                return null;
            }

            @Override
            public Optional<HttpResponse<String>> previousResponse() {
                return Optional.empty();
            }

            @Override
            public HttpHeaders headers() {
                return HttpHeaders.of(Map.of(), (a, b) -> true);
            }

            @Override
            public String body() {
                return body;
            }

            @Override
            public Optional<SSLSession> sslSession() {
                return Optional.empty();
            }

            @Override
            public URI uri() {
                return URI.create("https://stub.test");
            }

            @Override
            public HttpClient.Version version() {
                return HttpClient.Version.HTTP_1_1;
            }
        };
    }

    private static final class QueueHttpClient extends HttpClient {
        private final Queue<HttpResponse<String>> queue;

        private QueueHttpClient(Queue<HttpResponse<String>> queue) {
            this.queue = queue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> responseBodyHandler) {
            return (HttpResponse<T>) queue.remove();
        }

        @Override
        public Optional<java.net.CookieHandler> cookieHandler() {
            return Optional.empty();
        }

        @Override
        public Optional<java.time.Duration> connectTimeout() {
            return Optional.empty();
        }

        @Override
        public Redirect followRedirects() {
            return Redirect.NEVER;
        }

        @Override
        public Optional<java.net.ProxySelector> proxy() {
            return Optional.empty();
        }

        @Override
        public javax.net.ssl.SSLContext sslContext() {
            return null;
        }

        @Override
        public javax.net.ssl.SSLParameters sslParameters() {
            return null;
        }

        @Override
        public Optional<java.net.Authenticator> authenticator() {
            return Optional.empty();
        }

        @Override
        public Version version() {
            return Version.HTTP_1_1;
        }

        @Override
        public Optional<java.util.concurrent.Executor> executor() {
            return Optional.empty();
        }

        @Override
        public <T> java.util.concurrent.CompletableFuture<HttpResponse<T>> sendAsync(
                HttpRequest request, HttpResponse.BodyHandler<T> responseBodyHandler) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> java.util.concurrent.CompletableFuture<HttpResponse<T>> sendAsync(
                HttpRequest request,
                HttpResponse.BodyHandler<T> responseBodyHandler,
                HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class StubAuthClusterClient implements FrontendClusterClient {
        private final PlayerAuth.PlayerProfile profile;
        private final String sessionJson;
        private final AtomicReference<String> activeToken;

        private StubAuthClusterClient(
                PlayerAuth.PlayerProfile profile, String sessionJson, AtomicReference<String> activeToken) {
            this.profile = profile;
            this.sessionJson = sessionJson;
            this.activeToken = activeToken;
        }

        @Override
        public ProxyHttpResponse registerAccount(PlayerAuth.RegisterRequest request) {
            activeToken.set("opaque-token-1");
            return new ProxyHttpResponse(201, sessionJson);
        }

        @Override
        public ProxyHttpResponse loginAccount(PlayerAuth.LoginRequest request) {
            activeToken.set("opaque-token-1");
            return new ProxyHttpResponse(200, sessionJson);
        }

        @Override
        public ProxyHttpResponse loginAsGuest(PlayerAuth.GuestLoginRequest request) {
            activeToken.set("opaque-token-1");
            return new ProxyHttpResponse(201, sessionJson);
        }

        @Override
        public ProxyHttpResponse loginWithOAuth(PlayerAuth.OAuthLoginRequest request) {
            activeToken.set("opaque-token-1");
            return new ProxyHttpResponse(200, sessionJson);
        }

        @Override
        public Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionToken) {
            return "opaque-token-1".equals(sessionToken) && activeToken.get() != null
                    ? Optional.of(profile)
                    : Optional.empty();
        }

        @Override
        public void logoutSession(String sessionToken) {
            activeToken.set(null);
        }

        @Override
        public void registerFrontend(FrontendInstanceRegistration registration) {
        }

        @Override
        public void unregisterFrontend(String instanceId) {
        }

        @Override
        public PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void unregisterPlayer(UUID playerExternalId, long connectionEpoch) {
        }

        @Override
        public Optional<GameRoute> findGame(UUID gameId) {
            return Optional.empty();
        }

        @Override
        public Optional<GameRoute> claimGame(UUID gameId) {
            return Optional.empty();
        }

        @Override
        public void supersedeRemoteSession(String frontendBaseUrl, UUID playerExternalId, long supersededByEpoch, String deliveryKey) {
        }

        @Override
        public BackendCallResult subscribeGame(String backendBaseUrl, SubscribeGameRequest request) {
            return BackendCallResult.ok();
        }

        @Override
        public void unsubscribeGame(String backendBaseUrl, UUID gameId, UUID playerExternalId) {
        }

        @Override
        public BackendCallResult sendInboundMessage(String backendBaseUrl, InboundMessageEnvelope envelope) {
            return BackendCallResult.ok();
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
        public ProxyHttpResponse listPreconstructedDecks(String backendBaseUrl, GameLobby.DeckValidatorType validator) {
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
        public ProxyHttpResponse selectLobbyDeck(String backendBaseUrl, UUID gameId, GameLobby.SelectDeckRequest request) {
            return new ProxyHttpResponse(200, "{}");
        }

        @Override
        public ProxyHttpResponse startLobby(String backendBaseUrl, UUID gameId, GameLobby.StartLobbyRequest request) {
            return new ProxyHttpResponse(200, "{}");
        }
    }
}
