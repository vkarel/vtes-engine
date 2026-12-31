package net.vekn.vtes.frontend;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.PlayerAuth;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

/**
 * Pure-JDK OAuth2 / OIDC Authorization Code + PKCE ({@code S256}) client supporting Google and
 * Discord external identity providers with zero native-image reflection surprises.
 */
@ApplicationScoped
public class OAuthProviderClient {

    /**
     * Exception raised when exchanging an OAuth authorization code or fetching user info fails.
     */
    public static final class OAuthExchangeException extends RuntimeException {

        /**
         * Constructs an OAuth exchange failure exception.
         *
         * @param message diagnostic description
         */
        public OAuthExchangeException(String message) {
            super(message);
        }

        /**
         * Constructs an OAuth exchange failure exception with a cause.
         *
         * @param message diagnostic description
         * @param cause   underlying exception
         */
        public OAuthExchangeException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * OAuth provider endpoint URLs and requested scopes.
     *
     * @param authorizeUrl authorization redirect endpoint
     * @param tokenUrl     authorization code token exchange endpoint
     * @param userInfoUrl  authenticated user profile endpoint
     * @param scope        space-separated OAuth scope string
     */
    record ProviderEndpoints(String authorizeUrl, String tokenUrl, String userInfoUrl, String scope) {
    }

    private static final Map<PlayerAuth.AuthProvider, ProviderEndpoints> DEFAULT_ENDPOINTS = Map.of(
            PlayerAuth.AuthProvider.GOOGLE, new ProviderEndpoints(
                    "https://accounts.google.com/o/oauth2/v2/auth",
                    "https://oauth2.googleapis.com/token",
                    "https://openidconnect.googleapis.com/v1/userinfo",
                    "openid email profile"),
            PlayerAuth.AuthProvider.DISCORD, new ProviderEndpoints(
                    "https://discord.com/oauth2/authorize",
                    "https://discord.com/api/oauth2/token",
                    "https://discord.com/api/users/@me",
                    "identify email"));

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Map<PlayerAuth.AuthProvider, ProviderEndpoints> endpoints;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Constructs the CDI-managed OAuth2 client using default Google and Discord endpoints.
     *
     * @param objectMapper Jackson mapper for parsing provider JSON responses, must not be null
     */
    @Inject
    public OAuthProviderClient(ObjectMapper objectMapper) {
        this(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(),
                objectMapper,
                DEFAULT_ENDPOINTS);
    }

    OAuthProviderClient(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            Map<PlayerAuth.AuthProvider, ProviderEndpoints> endpoints) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.endpoints = Map.copyOf(Objects.requireNonNull(endpoints, "endpoints is null"));
    }

    /**
     * Generates a cryptographically random URL-safe token for OAuth {@code state} or PKCE
     * {@code code_verifier}.
     *
     * @return random base64url string
     */
    public String generateRandomSecret() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Builds the external authorization redirect URI with PKCE ({@code S256}) parameters.
     *
     * @param provider     target OAuth provider
     * @param clientId     registered OAuth client ID
     * @param redirectUri  callback URI registered with the provider
     * @param state        CSRF state nonce
     * @param codeVerifier PKCE verifier
     * @return provider authorization {@link URI}
     */
    public URI buildAuthorizationUri(
            PlayerAuth.AuthProvider provider,
            String clientId,
            String redirectUri,
            String state,
            String codeVerifier) {
        ProviderEndpoints ep = endpoints.get(provider);
        String codeChallenge = pkceChallengeS256(codeVerifier);
        StringBuilder url = new StringBuilder(ep.authorizeUrl())
                .append("?response_type=code")
                .append("&client_id=").append(encode(clientId))
                .append("&redirect_uri=").append(encode(redirectUri))
                .append("&scope=").append(encode(ep.scope()))
                .append("&state=").append(encode(state))
                .append("&code_challenge=").append(encode(codeChallenge))
                .append("&code_challenge_method=S256");
        if (provider == PlayerAuth.AuthProvider.GOOGLE) {
            url.append("&prompt=select_account");
        }
        return URI.create(url.toString());
    }

    /**
     * Exchanges an authorization {@code code} for an access token and fetches the verified user
     * identity from the external provider.
     *
     * @param provider     OAuth provider
     * @param clientId     registered OAuth client ID
     * @param clientSecret registered OAuth client secret
     * @param redirectUri  exact callback URI used during authorization
     * @param code         authorization code returned by the provider
     * @param codeVerifier PKCE verifier matching the original challenge
     * @return normalized {@link PlayerAuth.OAuthLoginRequest} ready for {@code vtes-registry}
     */
    public PlayerAuth.OAuthLoginRequest exchangeCodeForIdentity(
            PlayerAuth.AuthProvider provider,
            String clientId,
            String clientSecret,
            String redirectUri,
            String code,
            String codeVerifier) {
        ProviderEndpoints ep = endpoints.get(provider);
        String accessToken = exchangeAccessToken(ep, clientId, clientSecret, redirectUri, code, codeVerifier);
        JsonNode userInfo = fetchUserInfo(ep, accessToken);
        return parseUserInfo(provider, userInfo);
    }

    private String exchangeAccessToken(
            ProviderEndpoints ep,
            String clientId,
            String clientSecret,
            String redirectUri,
            String code,
            String codeVerifier) {
        String formBody = "grant_type=authorization_code"
                + "&code=" + encode(code)
                + "&redirect_uri=" + encode(redirectUri)
                + "&client_id=" + encode(clientId)
                + "&client_secret=" + encode(clientSecret)
                + "&code_verifier=" + encode(codeVerifier);
        HttpRequest req = HttpRequest.newBuilder(URI.create(ep.tokenUrl()))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new OAuthExchangeException(
                        "OAuth token exchange failed with HTTP " + response.statusCode());
            }
            JsonNode tree = objectMapper.readTree(response.body());
            String accessToken = textOrNull(tree, "access_token");
            if (accessToken == null || accessToken.isBlank()) {
                throw new OAuthExchangeException("OAuth token response did not include access_token");
            }
            return accessToken;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new OAuthExchangeException("Failed to reach OAuth token endpoint", e);
        }
    }

    private JsonNode fetchUserInfo(ProviderEndpoints ep, String accessToken) {
        HttpRequest req = HttpRequest.newBuilder(URI.create(ep.userInfoUrl()))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new OAuthExchangeException(
                        "OAuth userinfo request failed with HTTP " + response.statusCode());
            }
            return objectMapper.readTree(response.body());
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new OAuthExchangeException("Failed to fetch OAuth user profile", e);
        }
    }

    private static PlayerAuth.OAuthLoginRequest parseUserInfo(PlayerAuth.AuthProvider provider, JsonNode userInfo) {
        return switch (provider) {
            case GOOGLE -> {
                String subject = textOrNull(userInfo, "sub");
                if (subject == null || subject.isBlank()) {
                    throw new OAuthExchangeException("Google userinfo missing 'sub' claim");
                }
                String email = textOrNull(userInfo, "email");
                boolean emailVerified = userInfo.path("email_verified").asBoolean(false);
                String name = textOrNull(userInfo, "name");
                yield new PlayerAuth.OAuthLoginRequest(provider, subject, email, emailVerified, name);
            }
            case DISCORD -> {
                String subject = textOrNull(userInfo, "id");
                if (subject == null || subject.isBlank()) {
                    throw new OAuthExchangeException("Discord userinfo missing 'id' field");
                }
                String email = textOrNull(userInfo, "email");
                boolean emailVerified = userInfo.path("verified").asBoolean(false);
                String globalName = textOrNull(userInfo, "global_name");
                String username = textOrNull(userInfo, "username");
                String displayName = (globalName != null && !globalName.isBlank()) ? globalName : username;
                yield new PlayerAuth.OAuthLoginRequest(provider, subject, email, emailVerified, displayName);
            }
        };
    }

    static String pkceChallengeS256(String codeVerifier) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    private static String textOrNull(JsonNode node, String field) {
        JsonNode child = node.get(field);
        return child != null && !child.isNull() ? child.asString() : null;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
