package net.vekn.vtes.frontend;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.PlayerAuth;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Runtime authentication configuration for {@code vtes-frontend}, controlling which registration
 * and login methods (local username/password, local guest-dev fallback, Google OIDC, Discord
 * OAuth2) are active and signing stateless short-lived OAuth PKCE state cookies across multiple
 * frontend replicas.
 */
@ApplicationScoped
public class FrontendAuthConfig {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long OAUTH_STATE_TTL_MS = 600_000L; // 10 minutes
    private static final int DEFAULT_SESSION_MAX_AGE_SECONDS = 604_800; // 7 days
    private static final int DEFAULT_GUEST_SESSION_MAX_AGE_SECONDS = 86_400; // 24 hours

    /**
     * Verified OAuth state and PKCE verifier decoded from the signed {@code vtes_oauth_state} cookie.
     *
     * @param provider     OAuth provider that initiated the flow
     * @param state        CSRF nonce echoed back by the provider
     * @param codeVerifier PKCE verifier matching the {@code S256} challenge
     */
    public record VerifiedOAuthState(
            PlayerAuth.AuthProvider provider,
            String state,
            String codeVerifier) {
    }

    private final boolean passwordEnabled;
    private final boolean guestPlayEnabled;
    private final boolean guestDevEnabled;
    private final boolean googleEnabled;
    private final String googleClientId;
    private final String googleClientSecret;
    private final boolean discordEnabled;
    private final String discordClientId;
    private final String discordClientSecret;
    private final String publicBaseUrl;
    private final boolean cookieSecure;
    private final int sessionMaxAgeSeconds;
    private final int guestSessionMaxAgeSeconds;
    private final byte[] signingKey;
    private final Clock clock;

    /**
     * Constructs the CDI-managed authentication configuration from MicroProfile Config properties.
     *
     * @param passwordEnabled           whether local username + password registration/login is enabled
     * @param guestPlayEnabled          whether server-backed "Continue as Guest" sessions are enabled
     * @param guestDevEnabled           whether unauthenticated local UUID / Scenario guest access is enabled
     * @param googleEnabled             whether Google OIDC login is enabled
     * @param googleClientId            optional Google OAuth client ID
     * @param googleClientSecret        optional Google OAuth client secret
     * @param discordEnabled            whether Discord OAuth2 login is enabled
     * @param discordClientId           optional Discord OAuth client ID
     * @param discordClientSecret       optional Discord OAuth client secret
     * @param publicBaseUrl             optional public base URL used for OAuth redirect URIs
     * @param cookieSecure              whether cookies carry the {@code Secure} attribute
     * @param sessionMaxAgeSeconds      registered session cookie max-age in seconds
     * @param guestSessionMaxAgeSeconds guest session cookie max-age in seconds
     * @param sessionSecret             optional shared HMAC secret for signing OAuth state cookies
     */
    @Inject
    public FrontendAuthConfig(
            @ConfigProperty(name = "vtes.auth.password.enabled", defaultValue = "true") boolean passwordEnabled,
            @ConfigProperty(name = "vtes.auth.guest-play.enabled", defaultValue = "true") boolean guestPlayEnabled,
            @ConfigProperty(name = "vtes.auth.guest-dev.enabled", defaultValue = "true") boolean guestDevEnabled,
            @ConfigProperty(name = "vtes.auth.google.enabled", defaultValue = "false") boolean googleEnabled,
            @ConfigProperty(name = "vtes.auth.google.client-id") Optional<String> googleClientId,
            @ConfigProperty(name = "vtes.auth.google.client-secret") Optional<String> googleClientSecret,
            @ConfigProperty(name = "vtes.auth.discord.enabled", defaultValue = "false") boolean discordEnabled,
            @ConfigProperty(name = "vtes.auth.discord.client-id") Optional<String> discordClientId,
            @ConfigProperty(name = "vtes.auth.discord.client-secret") Optional<String> discordClientSecret,
            @ConfigProperty(name = "vtes.auth.public-base-url") Optional<String> publicBaseUrl,
            @ConfigProperty(name = "vtes.auth.cookie-secure", defaultValue = "false") boolean cookieSecure,
            @ConfigProperty(name = "vtes.auth.session-max-age-seconds", defaultValue = "604800")
            int sessionMaxAgeSeconds,
            @ConfigProperty(name = "vtes.auth.guest-session-max-age-seconds", defaultValue = "86400")
            int guestSessionMaxAgeSeconds,
            @ConfigProperty(name = "vtes.auth.session-secret") Optional<String> sessionSecret) {
        this(
                passwordEnabled,
                guestPlayEnabled,
                guestDevEnabled,
                googleEnabled,
                googleClientId.orElse(""),
                googleClientSecret.orElse(""),
                discordEnabled,
                discordClientId.orElse(""),
                discordClientSecret.orElse(""),
                publicBaseUrl.orElse(""),
                cookieSecure,
                sessionMaxAgeSeconds,
                guestSessionMaxAgeSeconds,
                sessionSecret.orElse(""),
                Clock.systemUTC());
    }

    FrontendAuthConfig(
            boolean passwordEnabled,
            boolean guestDevEnabled,
            boolean googleEnabled,
            String googleClientId,
            String googleClientSecret,
            boolean discordEnabled,
            String discordClientId,
            String discordClientSecret,
            String publicBaseUrl,
            boolean cookieSecure,
            int sessionMaxAgeSeconds,
            String sessionSecret,
            Clock clock) {
        this(
                passwordEnabled,
                true,
                guestDevEnabled,
                googleEnabled,
                googleClientId,
                googleClientSecret,
                discordEnabled,
                discordClientId,
                discordClientSecret,
                publicBaseUrl,
                cookieSecure,
                sessionMaxAgeSeconds,
                DEFAULT_GUEST_SESSION_MAX_AGE_SECONDS,
                sessionSecret,
                clock);
    }

    FrontendAuthConfig(
            boolean passwordEnabled,
            boolean guestPlayEnabled,
            boolean guestDevEnabled,
            boolean googleEnabled,
            String googleClientId,
            String googleClientSecret,
            boolean discordEnabled,
            String discordClientId,
            String discordClientSecret,
            String publicBaseUrl,
            boolean cookieSecure,
            int sessionMaxAgeSeconds,
            int guestSessionMaxAgeSeconds,
            String sessionSecret,
            Clock clock) {
        this.passwordEnabled = passwordEnabled;
        this.guestPlayEnabled = guestPlayEnabled;
        this.guestDevEnabled = guestDevEnabled;
        this.googleEnabled = googleEnabled;
        this.googleClientId = trimToEmpty(googleClientId);
        this.googleClientSecret = trimToEmpty(googleClientSecret);
        this.discordEnabled = discordEnabled;
        this.discordClientId = trimToEmpty(discordClientId);
        this.discordClientSecret = trimToEmpty(discordClientSecret);
        this.publicBaseUrl = trimTrailingSlash(trimToEmpty(publicBaseUrl));
        this.cookieSecure = cookieSecure;
        this.sessionMaxAgeSeconds = sessionMaxAgeSeconds > 0 ? sessionMaxAgeSeconds : DEFAULT_SESSION_MAX_AGE_SECONDS;
        this.guestSessionMaxAgeSeconds = guestSessionMaxAgeSeconds > 0
                ? guestSessionMaxAgeSeconds
                : DEFAULT_GUEST_SESSION_MAX_AGE_SECONDS;
        this.clock = Objects.requireNonNull(clock, "clock is null");

        String trimmedSecret = trimToEmpty(sessionSecret);
        if (!trimmedSecret.isEmpty()) {
            this.signingKey = trimmedSecret.getBytes(StandardCharsets.UTF_8);
        } else {
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            this.signingKey = random;
        }
    }

    /**
     * Returns whether local username + password registration and login are enabled.
     *
     * @return {@code true} if enabled
     */
    public boolean passwordEnabled() {
        return passwordEnabled;
    }

    /**
     * Returns whether server-backed "Continue as Guest" sessions are enabled.
     *
     * @return {@code true} if enabled
     */
    public boolean guestPlayEnabled() {
        return guestPlayEnabled;
    }

    /**
     * Returns whether unauthenticated local guest/dev UUID access is enabled.
     *
     * @return {@code true} if enabled
     */
    public boolean guestDevEnabled() {
        return guestDevEnabled;
    }

    /**
     * Returns whether the given external OAuth provider is both enabled and configured with client
     * credentials.
     *
     * @param provider target OAuth provider
     * @return {@code true} if ready for OAuth redirects
     */
    public boolean isProviderEnabled(PlayerAuth.AuthProvider provider) {
        Objects.requireNonNull(provider, "provider is null");
        return switch (provider) {
            case GOOGLE -> googleEnabled && !googleClientId.isEmpty() && !googleClientSecret.isEmpty();
            case DISCORD -> discordEnabled && !discordClientId.isEmpty() && !discordClientSecret.isEmpty();
        };
    }

    /**
     * Returns the configured OAuth client ID for {@code provider}.
     *
     * @param provider target OAuth provider
     * @return client ID (empty if unconfigured)
     */
    public String clientId(PlayerAuth.AuthProvider provider) {
        return switch (provider) {
            case GOOGLE -> googleClientId;
            case DISCORD -> discordClientId;
        };
    }

    /**
     * Returns the configured OAuth client secret for {@code provider}.
     *
     * @param provider target OAuth provider
     * @return client secret (empty if unconfigured)
     */
    public String clientSecret(PlayerAuth.AuthProvider provider) {
        return switch (provider) {
            case GOOGLE -> googleClientSecret;
            case DISCORD -> discordClientSecret;
        };
    }

    /**
     * Returns the ordered list of lowercase IDs for all enabled and configured OAuth providers.
     *
     * @return immutable list of provider IDs (empty when all cloud SSO providers are disabled)
     */
    public List<String> enabledOAuthProviders() {
        List<String> result = new ArrayList<>();
        for (PlayerAuth.AuthProvider provider : PlayerAuth.AuthProvider.values()) {
            if (isProviderEnabled(provider)) {
                result.add(provider.id());
            }
        }
        return List.copyOf(result);
    }

    /**
     * Builds the public discovery response describing enabled authentication methods.
     *
     * @return {@link PlayerAuth.AuthProvidersResponse}
     */
    public PlayerAuth.AuthProvidersResponse toProvidersResponse() {
        return new PlayerAuth.AuthProvidersResponse(
                passwordEnabled, guestPlayEnabled, guestDevEnabled, enabledOAuthProviders());
    }

    /**
     * Returns the configured public base URL, or empty string if derived dynamically from request
     * headers.
     *
     * @return normalized public base URL without trailing slash
     */
    public String publicBaseUrl() {
        return publicBaseUrl;
    }

    /**
     * Returns whether auth cookies should include the {@code Secure} flag.
     *
     * @return {@code true} for HTTPS deployments
     */
    public boolean cookieSecure() {
        return cookieSecure;
    }

    /**
     * Returns the configured session cookie max-age in seconds for registered accounts.
     *
     * @return max-age in seconds
     */
    public int sessionMaxAgeSeconds() {
        return sessionMaxAgeSeconds;
    }

    /**
     * Returns the configured session cookie max-age in seconds for guest sessions.
     *
     * @return guest max-age in seconds
     */
    public int guestSessionMaxAgeSeconds() {
        return guestSessionMaxAgeSeconds;
    }

    /**
     * Signs an OAuth state + PKCE verifier payload into a tamper-evident cookie value valid for 10
     * minutes across any frontend replica sharing {@code vtes.auth.session-secret}.
     *
     * @param provider     OAuth provider
     * @param state        CSRF nonce
     * @param codeVerifier PKCE verifier
     * @return signed cookie value
     */
    public String signOAuthState(PlayerAuth.AuthProvider provider, String state, String codeVerifier) {
        Objects.requireNonNull(provider, "provider is null");
        Objects.requireNonNull(state, "state is null");
        Objects.requireNonNull(codeVerifier, "codeVerifier is null");
        long expiresAt = clock.millis() + OAUTH_STATE_TTL_MS;
        String rawPayload = provider.id() + "|" + state + "|" + codeVerifier + "|" + expiresAt;
        String payloadB64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(rawPayload.getBytes(StandardCharsets.UTF_8));
        String signatureB64 = hmacBase64Url(payloadB64);
        return payloadB64 + "." + signatureB64;
    }

    /**
     * Verifies and decodes a signed {@code vtes_oauth_state} cookie value.
     *
     * @param signedCookie raw cookie value, may be null
     * @return decoded state if signature is valid and unexpired, otherwise empty
     */
    public Optional<VerifiedOAuthState> verifyOAuthState(String signedCookie) {
        if (signedCookie == null || signedCookie.isBlank()) {
            return Optional.empty();
        }
        int dot = signedCookie.indexOf('.');
        if (dot <= 0 || dot == signedCookie.length() - 1) {
            return Optional.empty();
        }
        String payloadB64 = signedCookie.substring(0, dot);
        String providedSig = signedCookie.substring(dot + 1);
        String expectedSig = hmacBase64Url(payloadB64);
        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                providedSig.getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(payloadB64), StandardCharsets.UTF_8);
            String[] parts = decoded.split("\\|", 4);
            if (parts.length != 4) {
                return Optional.empty();
            }
            Optional<PlayerAuth.AuthProvider> provider = PlayerAuth.AuthProvider.fromId(parts[0]);
            long expiresAt = Long.parseLong(parts[3]);
            if (provider.isEmpty() || expiresAt <= clock.millis()) {
                return Optional.empty();
            }
            return Optional.of(new VerifiedOAuthState(provider.get(), parts[1], parts[2]));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String hmacBase64Url(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC signing failed", e);
        }
    }

    private static String trimToEmpty(String raw) {
        return raw == null ? "" : raw.trim();
    }

    private static String trimTrailingSlash(String url) {
        String result = url;
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
