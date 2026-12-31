package net.vekn.vtes.registry;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.PlayerAuth;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Objects;
import java.util.Optional;

/**
 * Internal REST resource on {@code vtes-registry} backing player account registration, local
 * username/password authentication, OAuth2/OIDC account resolution, and server-side session
 * lookup/revocation for {@code vtes-frontend} instances.
 */
@Path("/api/v1/registry/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final long DEFAULT_SESSION_TTL_MS = 604_800_000L; // 7 days
    private static final long DEFAULT_GUEST_SESSION_TTL_MS = 86_400_000L; // 24 hours

    private final PlayerAccountStore accountStore;
    private final long sessionTtlMs;
    private final long guestSessionTtlMs;
    private final Counter registrationsCounter;
    private final Counter loginsOkCounter;
    private final Counter loginsFailedCounter;
    private final Counter oauthLoginsCounter;
    private final Counter guestLoginsCounter;

    /**
     * Constructs the registry authentication REST resource.
     *
     * @param accountStore      backing JDBC account store, must not be null
     * @param meterRegistry     Micrometer registry for auth counters, must not be null
     * @param sessionTtlMs      lifetime in milliseconds for newly minted registered sessions
     * @param guestSessionTtlMs lifetime in milliseconds for newly minted guest sessions
     */
    @Inject
    public AuthResource(
            PlayerAccountStore accountStore,
            MeterRegistry meterRegistry,
            @ConfigProperty(name = "vtes.registry.session-ttl-ms", defaultValue = "604800000")
            long sessionTtlMs,
            @ConfigProperty(name = "vtes.registry.guest-session-ttl-ms", defaultValue = "86400000")
            long guestSessionTtlMs) {
        this.accountStore = Objects.requireNonNull(accountStore, "accountStore is null");
        Objects.requireNonNull(meterRegistry, "meterRegistry is null");
        this.sessionTtlMs = sessionTtlMs > 0L ? sessionTtlMs : DEFAULT_SESSION_TTL_MS;
        this.guestSessionTtlMs = guestSessionTtlMs > 0L ? guestSessionTtlMs : DEFAULT_GUEST_SESSION_TTL_MS;
        this.registrationsCounter = meterRegistry.counter("vtes.registry.auth.registrations");
        this.loginsOkCounter = meterRegistry.counter("vtes.registry.auth.logins", "outcome", "ok");
        this.loginsFailedCounter = meterRegistry.counter("vtes.registry.auth.logins", "outcome", "failed");
        this.oauthLoginsCounter = meterRegistry.counter("vtes.registry.auth.oauth_logins");
        this.guestLoginsCounter = meterRegistry.counter("vtes.registry.auth.guest_logins");
    }

    /**
     * Registers a new local username + password account and mints an initial session.
     *
     * @param request registration payload
     * @return {@code 201 Created} with {@link PlayerAuth.AuthSessionResponse}, or {@code 400}/{@code 409}
     */
    @POST
    @Path("/register")
    public Response register(PlayerAuth.RegisterRequest request) {
        if (request == null) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        try {
            PlayerAuth.AuthSessionResponse session = accountStore.register(request, sessionTtlMs);
            registrationsCounter.increment();
            return Response.status(Response.Status.CREATED).entity(session).build();
        } catch (PlayerAccountStore.UsernameAlreadyExistsException e) {
            return error(Response.Status.CONFLICT, "USERNAME_TAKEN", e.getMessage());
        } catch (PlayerAccountStore.EmailAlreadyExistsException e) {
            return error(Response.Status.CONFLICT, "EMAIL_TAKEN", e.getMessage());
        } catch (IllegalArgumentException e) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", e.getMessage());
        }
    }

    /**
     * Authenticates a local username + password account and mints a new session.
     *
     * @param request login credentials
     * @return {@code 200 OK} with {@link PlayerAuth.AuthSessionResponse}, or {@code 401 INVALID_CREDENTIALS}
     */
    @POST
    @Path("/login")
    public Response login(PlayerAuth.LoginRequest request) {
        if (request == null) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        try {
            PlayerAuth.AuthSessionResponse session = accountStore.login(request, sessionTtlMs);
            loginsOkCounter.increment();
            return Response.ok(session).build();
        } catch (PlayerAccountStore.InvalidCredentialsException e) {
            loginsFailedCounter.increment();
            return error(Response.Status.UNAUTHORIZED, "INVALID_CREDENTIALS", e.getMessage());
        } catch (IllegalArgumentException e) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", e.getMessage());
        }
    }

    /**
     * Creates a server-backed guest player account and mints a temporary guest session.
     *
     * @param request guest login payload carrying the chosen display name
     * @return {@code 201 Created} with {@link PlayerAuth.AuthSessionResponse}
     */
    @POST
    @Path("/guest")
    public Response loginAsGuest(PlayerAuth.GuestLoginRequest request) {
        if (request == null) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        try {
            PlayerAuth.AuthSessionResponse session = accountStore.loginAsGuest(request, guestSessionTtlMs);
            guestLoginsCounter.increment();
            return Response.status(Response.Status.CREATED).entity(session).build();
        } catch (IllegalArgumentException e) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", e.getMessage());
        }
    }

    /**
     * Resolves or creates a player account for a verified OAuth2/OIDC identity and mints a session.
     *
     * @param request verified external identity payload from {@code vtes-frontend}
     * @return {@code 200 OK} with {@link PlayerAuth.AuthSessionResponse}
     */
    @POST
    @Path("/oauth")
    public Response loginWithOAuth(PlayerAuth.OAuthLoginRequest request) {
        if (request == null) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        try {
            PlayerAuth.AuthSessionResponse session = accountStore.loginWithOAuth(request, sessionTtlMs);
            oauthLoginsCounter.increment();
            return Response.ok(session).build();
        } catch (IllegalArgumentException e) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", e.getMessage());
        }
    }

    /**
     * Validates an opaque session token and returns the authenticated player's profile.
     *
     * @param request session token lookup request
     * @return {@code 200 OK} with {@link PlayerAuth.PlayerProfile}, or {@code 401 INVALID_SESSION}
     */
    @POST
    @Path("/session")
    public Response lookupSession(PlayerAuth.SessionTokenRequest request) {
        if (request == null) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        Optional<PlayerAuth.PlayerProfile> profile = accountStore.lookupSession(request.sessionToken());
        if (profile.isEmpty()) {
            return error(Response.Status.UNAUTHORIZED, "INVALID_SESSION", "Session is invalid or expired");
        }
        return Response.ok(profile.get()).build();
    }

    /**
     * Revokes an active session token (idempotent).
     *
     * @param request session token to revoke
     * @return {@code 204 No Content}
     */
    @POST
    @Path("/logout")
    public Response logout(PlayerAuth.SessionTokenRequest request) {
        if (request == null) {
            return error(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        accountStore.revokeSession(request.sessionToken());
        return Response.noContent().build();
    }

    private static Response error(Response.Status status, String code, String message) {
        return Response.status(status)
                .entity(new ErrorResponse(code, message, null))
                .build();
    }
}
