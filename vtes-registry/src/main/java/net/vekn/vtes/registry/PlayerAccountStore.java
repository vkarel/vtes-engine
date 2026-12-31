package net.vekn.vtes.registry;

import net.vekn.vtes.protocol.PlayerAuth;

import java.util.Optional;

/**
 * Persistence contract for registered Methuselah accounts, external OAuth2/OIDC identities, and
 * revocable server-side sessions in {@code vtes-registry}.
 */
public interface PlayerAccountStore {

    /**
     * Thrown when attempting to register a username that is already taken (case-insensitively).
     */
    final class UsernameAlreadyExistsException extends RuntimeException {

        /**
         * Creates an exception for the colliding username.
         *
         * @param username requested username
         */
        public UsernameAlreadyExistsException(String username) {
            super("Username '" + username + "' is already taken");
        }
    }

    /**
     * Thrown when attempting to register an email address already associated with another account.
     */
    final class EmailAlreadyExistsException extends RuntimeException {

        /**
         * Creates an exception for the colliding email address.
         */
        public EmailAlreadyExistsException() {
            super("Email address is already registered");
        }
    }

    /**
     * Thrown when local username + password authentication fails.
     */
    final class InvalidCredentialsException extends RuntimeException {

        /**
         * Creates a generic invalid-credentials exception without leaking account existence.
         */
        public InvalidCredentialsException() {
            super("Invalid username or password");
        }
    }

    /**
     * Registers a new local username + password account and opens an initial session.
     *
     * @param request      registration payload, must not be null
     * @param sessionTtlMs session lifetime in milliseconds, must be positive
     * @return newly created session token and player profile
     */
    PlayerAuth.AuthSessionResponse register(PlayerAuth.RegisterRequest request, long sessionTtlMs);

    /**
     * Authenticates a local username + password account and opens a new session.
     *
     * @param request      login credentials, must not be null
     * @param sessionTtlMs session lifetime in milliseconds, must be positive
     * @return newly created session token and player profile
     */
    PlayerAuth.AuthSessionResponse login(PlayerAuth.LoginRequest request, long sessionTtlMs);

    /**
     * Creates a server-backed guest player account with a chosen display name and opens a new
     * session.
     *
     * @param request      guest login payload, must not be null
     * @param sessionTtlMs session lifetime in milliseconds, must be positive
     * @return newly created session token and guest player profile
     */
    PlayerAuth.AuthSessionResponse loginAsGuest(PlayerAuth.GuestLoginRequest request, long sessionTtlMs);

    /**
     * Resolves or creates a player account for an external OAuth2/OIDC login (Google, Discord) and
     * opens a new session. Automatically links to an existing account by email only when the
     * provider explicitly verified that email address.
     *
     * @param request      verified OAuth provider identity payload, must not be null
     * @param sessionTtlMs session lifetime in milliseconds, must be positive
     * @return newly created session token and player profile
     */
    PlayerAuth.AuthSessionResponse loginWithOAuth(PlayerAuth.OAuthLoginRequest request, long sessionTtlMs);

    /**
     * Resolves an opaque session token into the authenticated player's profile if the session
     * exists and has not expired.
     *
     * @param sessionToken opaque session token, must not be null
     * @return player profile, or empty if missing or expired
     */
    Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionToken);

    /**
     * Revokes a session token if present (idempotent).
     *
     * @param sessionToken opaque session token, must not be null
     */
    void revokeSession(String sessionToken);

    /**
     * Removes all expired sessions from persistent storage.
     *
     * @return number of expired session rows deleted
     */
    int purgeExpiredSessions();

    /**
     * Removes all stored player accounts, identities, and sessions (intended for tests).
     */
    void clear();
}
