package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Shared wire contracts for player registration, username/password login, pluggable OAuth2/OIDC
 * single sign-on (Google, Discord), and opaque server-side session management.
 */
public final class PlayerAuth {

    /**
     * Minimum length for a local account username.
     */
    public static final int MIN_USERNAME_LENGTH = 3;
    /**
     * Maximum length for a local account username.
     */
    public static final int MAX_USERNAME_LENGTH = 32;
    /**
     * Minimum length for a local account password.
     */
    public static final int MIN_PASSWORD_LENGTH = 8;
    /**
     * Maximum length for a local account password.
     */
    public static final int MAX_PASSWORD_LENGTH = 128;
    /**
     * Maximum length for a player display name.
     */
    public static final int MAX_DISPLAY_NAME_LENGTH = 64;
    /**
     * Maximum length for an optional email address.
     */
    public static final int MAX_EMAIL_LENGTH = 255;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]+$");

    private PlayerAuth() {
    }

    /**
     * Supported external OAuth2 / OIDC identity providers.
     */
    public enum AuthProvider {
        /**
         * Google OpenID Connect provider.
         */
        GOOGLE("google"),
        /**
         * Discord OAuth2 provider.
         */
        DISCORD("discord");

        private final String id;

        AuthProvider(String id) {
            this.id = id;
        }

        /**
         * Returns the lowercase URL/wire identifier for this provider (for example {@code "google"}).
         *
         * @return lowercase provider identifier
         */
        public String id() {
            return id;
        }

        /**
         * Parses a case-insensitive provider identifier into an {@link AuthProvider}.
         *
         * @param raw provider identifier string, may be null
         * @return matching provider, or empty if unknown or blank
         */
        public static Optional<AuthProvider> fromId(String raw) {
            if (raw == null || raw.isBlank()) {
                return Optional.empty();
            }
            String normalized = raw.trim().toLowerCase(Locale.ROOT);
            for (AuthProvider provider : values()) {
                if (provider.id.equals(normalized)) {
                    return Optional.of(provider);
                }
            }
            return Optional.empty();
        }
    }

    /**
     * Public discovery payload advertising which authentication methods are enabled on this
     * deployment so the web client hides disabled cloud SSO methods locally.
     *
     * @param passwordEnabled whether local username + password registration and login are enabled
     * @param guestDevEnabled whether unauthenticated guest / local UUID mode is enabled
     * @param oauthProviders  ordered list of enabled and configured OAuth provider IDs (e.g. {@code ["google", "discord"]})
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AuthProvidersResponse(
            boolean passwordEnabled,
            boolean guestDevEnabled,
            List<String> oauthProviders) {

        /**
         * Defensively copies the enabled OAuth provider list.
         */
        public AuthProvidersResponse {
            Objects.requireNonNull(oauthProviders, "oauthProviders is null");
            oauthProviders = List.copyOf(oauthProviders);
        }
    }

    /**
     * Public profile of a registered Methuselah account. {@link #playerId()} is the canonical
     * {@code playerExternalId} UUID used across lobbies, games, and WebSocket sessions.
     *
     * @param playerId        canonical external player UUID
     * @param username        optional local login handle, or {@code null} for SSO-only accounts
     * @param displayName     table display name
     * @param email           optional account email address, or {@code null}
     * @param linkedProviders lowercase IDs of linked external SSO providers
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PlayerProfile(
            UUID playerId,
            String username,
            String displayName,
            String email,
            List<String> linkedProviders) {

        /**
         * Validates non-null identity fields and defensively copies linked providers.
         */
        public PlayerProfile {
            Objects.requireNonNull(playerId, "playerId is null");
            Objects.requireNonNull(displayName, "displayName is null");
            displayName = displayName.trim();
            if (displayName.isEmpty()) {
                throw new IllegalArgumentException("displayName must not be blank");
            }
            if (username != null) {
                username = username.trim();
                if (username.isEmpty()) {
                    username = null;
                }
            }
            if (email != null) {
                email = email.trim();
                if (email.isEmpty()) {
                    email = null;
                }
            }
            linkedProviders = linkedProviders != null ? List.copyOf(linkedProviders) : List.of();
        }
    }

    /**
     * Request to register a new local username + password account.
     *
     * @param username    unique login username (3–32 chars, letters/digits/{@code _ . -})
     * @param password    plaintext password (8–128 chars; hashed server-side and never logged)
     * @param displayName optional table display name, defaulting to {@code username} when blank
     * @param email       optional email address, normalized to {@code null} when blank
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record RegisterRequest(
            String username,
            String password,
            String displayName,
            String email) {

        /**
         * Validates username, password, optional display name, and optional email.
         */
        public RegisterRequest {
            Objects.requireNonNull(username, "username is null");
            username = username.trim();
            if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
                throw new IllegalArgumentException(
                        "username must be between " + MIN_USERNAME_LENGTH + " and "
                                + MAX_USERNAME_LENGTH + " characters");
            }
            if (!USERNAME_PATTERN.matcher(username).matches()) {
                throw new IllegalArgumentException(
                        "username may only contain letters, digits, underscores, dots, and hyphens");
            }
            Objects.requireNonNull(password, "password is null");
            if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
                throw new IllegalArgumentException(
                        "password must be between " + MIN_PASSWORD_LENGTH + " and "
                                + MAX_PASSWORD_LENGTH + " characters");
            }
            if (password.isBlank()) {
                throw new IllegalArgumentException("password must not be blank");
            }
            if (displayName == null || displayName.isBlank()) {
                displayName = username;
            } else {
                displayName = displayName.trim();
                if (displayName.length() > MAX_DISPLAY_NAME_LENGTH) {
                    throw new IllegalArgumentException(
                            "displayName must be at most " + MAX_DISPLAY_NAME_LENGTH + " characters");
                }
            }
            email = normalizeOptionalEmail(email);
        }
    }

    /**
     * Request to authenticate an existing local username + password account.
     *
     * @param username login username (case-insensitive)
     * @param password plaintext password
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record LoginRequest(String username, String password) {

        /**
         * Validates non-blank username and non-empty password.
         */
        public LoginRequest {
            Objects.requireNonNull(username, "username is null");
            username = username.trim();
            if (username.isEmpty()) {
                throw new IllegalArgumentException("username must not be blank");
            }
            Objects.requireNonNull(password, "password is null");
            if (password.isEmpty()) {
                throw new IllegalArgumentException("password must not be empty");
            }
        }
    }

    /**
     * Internal request sent by {@code vtes-frontend} to {@code vtes-registry} after completing an
     * OAuth2/OIDC callback with an external identity provider.
     *
     * @param provider              external identity provider (Google, Discord)
     * @param providerSubject       stable unique user subject ID assigned by the provider
     * @param providerEmail         optional email address reported by the provider
     * @param providerEmailVerified whether the provider explicitly verified {@code providerEmail}
     * @param providerName          optional display name reported by the provider
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record OAuthLoginRequest(
            AuthProvider provider,
            String providerSubject,
            String providerEmail,
            boolean providerEmailVerified,
            String providerName) {

        /**
         * Validates provider identity fields and normalizes optional email/name.
         */
        public OAuthLoginRequest {
            Objects.requireNonNull(provider, "provider is null");
            Objects.requireNonNull(providerSubject, "providerSubject is null");
            providerSubject = providerSubject.trim();
            if (providerSubject.isEmpty()) {
                throw new IllegalArgumentException("providerSubject must not be blank");
            }
            providerEmail = normalizeOptionalEmail(providerEmail);
            if (providerName != null) {
                providerName = providerName.trim();
                if (providerName.isEmpty()) {
                    providerName = null;
                } else if (providerName.length() > MAX_DISPLAY_NAME_LENGTH) {
                    providerName = providerName.substring(0, MAX_DISPLAY_NAME_LENGTH);
                }
            }
        }
    }

    /**
     * Internal request sent by {@code vtes-frontend} to {@code vtes-registry} carrying an opaque
     * session cookie token for lookup or revocation.
     *
     * @param sessionToken opaque random session token from the {@code vtes_session} cookie
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SessionTokenRequest(String sessionToken) {

        /**
         * Validates non-blank session token.
         */
        public SessionTokenRequest {
            Objects.requireNonNull(sessionToken, "sessionToken is null");
            sessionToken = sessionToken.trim();
            if (sessionToken.isEmpty()) {
                throw new IllegalArgumentException("sessionToken must not be blank");
            }
        }
    }

    /**
     * Internal response returned by {@code vtes-registry} after successful registration or login,
     * containing the newly minted opaque session token (placed into an {@code HttpOnly} cookie by
     * {@code vtes-frontend}) alongside the player's profile.
     *
     * @param sessionToken     newly minted opaque session token
     * @param expiresAtEpochMs epoch millisecond timestamp when the session expires
     * @param profile          authenticated player profile
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AuthSessionResponse(
            String sessionToken,
            long expiresAtEpochMs,
            PlayerProfile profile) {

        /**
         * Validates non-blank session token, positive expiry, and non-null profile.
         */
        public AuthSessionResponse {
            Objects.requireNonNull(sessionToken, "sessionToken is null");
            sessionToken = sessionToken.trim();
            if (sessionToken.isEmpty()) {
                throw new IllegalArgumentException("sessionToken must not be blank");
            }
            if (expiresAtEpochMs <= 0L) {
                throw new IllegalArgumentException("expiresAtEpochMs must be > 0");
            }
            Objects.requireNonNull(profile, "profile is null");
        }
    }

    private static String normalizeOptionalEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > MAX_EMAIL_LENGTH) {
            throw new IllegalArgumentException("email must be at most " + MAX_EMAIL_LENGTH + " characters");
        }
        int at = trimmed.indexOf('@');
        if (at <= 0 || at == trimmed.length() - 1 || trimmed.indexOf('@', at + 1) >= 0 || trimmed.contains(" ")) {
            throw new IllegalArgumentException("email must be a valid email address");
        }
        return trimmed;
    }
}
