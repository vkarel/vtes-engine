package net.vekn.vtes.frontend;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.PlayerAuth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * Public authentication REST resource on {@code vtes-frontend}, exposing enabled-provider
 * discovery, local username/password registration and login, Google/Discord OAuth2/OIDC callbacks,
 * and {@code HttpOnly} session cookie management.
 */
@Path("/api/v1/frontend/auth")
@Produces(MediaType.APPLICATION_JSON)
public class FrontendAuthResource {

    /**
     * Cookie name storing the opaque player session token.
     */
    public static final String SESSION_COOKIE = "vtes_session";
    /**
     * Short-lived signed cookie storing OAuth2 CSRF {@code state} and PKCE {@code code_verifier}.
     */
    public static final String OAUTH_STATE_COOKIE = "vtes_oauth_state";

    private static final Logger LOG = LoggerFactory.getLogger(FrontendAuthResource.class);
    private static final int OAUTH_STATE_COOKIE_MAX_AGE_SECONDS = 600;

    private final FrontendAuthConfig authConfig;
    private final FrontendClusterClient clusterClient;
    private final OAuthProviderClient oauthClient;
    private final ObjectMapper objectMapper;

    /**
     * Constructs the frontend authentication resource.
     *
     * @param authConfig    runtime auth feature flags and OAuth credentials, must not be null
     * @param clusterClient cluster client talking to {@code vtes-registry}, must not be null
     * @param oauthClient   OAuth2/OIDC code exchange client, must not be null
     * @param objectMapper  Jackson JSON mapper, must not be null
     */
    @Inject
    public FrontendAuthResource(
            FrontendAuthConfig authConfig,
            FrontendClusterClient clusterClient,
            OAuthProviderClient oauthClient,
            ObjectMapper objectMapper) {
        this.authConfig = Objects.requireNonNull(authConfig, "authConfig is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.oauthClient = Objects.requireNonNull(oauthClient, "oauthClient is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
    }

    /**
     * Returns which authentication methods are enabled in this deployment.
     *
     * @return {@code 200 OK} with {@link PlayerAuth.AuthProvidersResponse}
     */
    @GET
    @Path("/providers")
    public PlayerAuth.AuthProvidersResponse providers() {
        return authConfig.toProvidersResponse();
    }

    /**
     * Returns the currently authenticated player's profile from the {@code vtes_session} cookie.
     *
     * @param sessionToken opaque session cookie value, may be null
     * @return {@code 200 OK} with {@link PlayerAuth.PlayerProfile}, or {@code 401 UNAUTHENTICATED}
     */
    @GET
    @Path("/me")
    public Response me(@CookieParam(SESSION_COOKIE) String sessionToken) {
        if (sessionToken == null || sessionToken.isBlank()) {
            return errorResponse(Response.Status.UNAUTHORIZED, "UNAUTHENTICATED", "Not signed in");
        }
        Optional<PlayerAuth.PlayerProfile> profile = clusterClient.lookupSession(sessionToken);
        if (profile.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .cookie(clearCookie(SESSION_COOKIE))
                    .entity(new ErrorResponse("UNAUTHENTICATED", "Session expired or invalid", null))
                    .build();
        }
        return Response.ok(profile.get()).build();
    }

    /**
     * Registers a new local username + password account and sets the {@code HttpOnly} session cookie.
     *
     * @param request registration payload
     * @return {@code 201 Created} with {@link PlayerAuth.PlayerProfile}, or structured error
     */
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response register(PlayerAuth.RegisterRequest request) {
        if (!authConfig.passwordEnabled()) {
            return errorResponse(
                    Response.Status.FORBIDDEN,
                    "AUTH_METHOD_DISABLED",
                    "Local username/password registration is disabled");
        }
        if (request == null) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        FrontendClusterClient.ProxyHttpResponse upstream = clusterClient.registerAccount(request);
        return buildAuthCookieResponse(upstream, Response.Status.CREATED, authConfig.sessionMaxAgeSeconds());
    }

    /**
     * Authenticates an existing local username + password account and sets the {@code HttpOnly}
     * session cookie.
     *
     * @param request login credentials
     * @return {@code 200 OK} with {@link PlayerAuth.PlayerProfile}, or structured error
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(PlayerAuth.LoginRequest request) {
        if (!authConfig.passwordEnabled()) {
            return errorResponse(
                    Response.Status.FORBIDDEN,
                    "AUTH_METHOD_DISABLED",
                    "Local username/password login is disabled");
        }
        if (request == null) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        FrontendClusterClient.ProxyHttpResponse upstream = clusterClient.loginAccount(request);
        return buildAuthCookieResponse(upstream, Response.Status.OK, authConfig.sessionMaxAgeSeconds());
    }

    /**
     * Creates a server-backed guest player session with the chosen display name and sets the
     * {@code HttpOnly} session cookie.
     *
     * @param request guest display name request
     * @return {@code 201 Created} with {@link PlayerAuth.PlayerProfile}, or {@code 403 AUTH_METHOD_DISABLED}
     */
    @POST
    @Path("/guest")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response loginAsGuest(PlayerAuth.GuestLoginRequest request) {
        if (!authConfig.guestPlayEnabled()) {
            return errorResponse(
                    Response.Status.FORBIDDEN,
                    "AUTH_METHOD_DISABLED",
                    "Guest play is disabled");
        }
        if (request == null) {
            return errorResponse(Response.Status.BAD_REQUEST, "INVALID_AUTH_REQUEST", "Request body must not be null");
        }
        FrontendClusterClient.ProxyHttpResponse upstream = clusterClient.loginAsGuest(request);
        return buildAuthCookieResponse(upstream, Response.Status.CREATED, authConfig.guestSessionMaxAgeSeconds());
    }

    /**
     * Revokes the current session in {@code vtes-registry} and clears the session cookie.
     *
     * @param sessionToken opaque session cookie value, may be null
     * @return {@code 204 No Content}
     */
    @POST
    @Path("/logout")
    public Response logout(@CookieParam(SESSION_COOKIE) String sessionToken) {
        if (sessionToken != null && !sessionToken.isBlank()) {
            clusterClient.logoutSession(sessionToken);
        }
        return Response.noContent()
                .cookie(clearCookie(SESSION_COOKIE))
                .build();
    }

    /**
     * Initiates an OAuth2/OIDC Authorization Code + PKCE login redirect for an enabled provider.
     *
     * @param rawProvider provider ID ({@code google} or {@code discord})
     * @param headers     incoming HTTP headers used to derive callback base URL when unconfigured
     * @param uriInfo     incoming request URI info
     * @return {@code 303 See Other} redirect to provider authorize URL, or {@code 403}/{@code 404}
     */
    @GET
    @Path("/oauth/{provider}/start")
    public Response startOAuth(
            @PathParam("provider") String rawProvider,
            @Context HttpHeaders headers,
            @Context UriInfo uriInfo) {
        Optional<PlayerAuth.AuthProvider> providerOpt = PlayerAuth.AuthProvider.fromId(rawProvider);
        if (providerOpt.isEmpty()) {
            return errorResponse(Response.Status.NOT_FOUND, "UNKNOWN_AUTH_PROVIDER",
                    "Unknown OAuth provider: " + rawProvider);
        }
        PlayerAuth.AuthProvider provider = providerOpt.get();
        if (!authConfig.isProviderEnabled(provider)) {
            return errorResponse(Response.Status.FORBIDDEN, "AUTH_METHOD_DISABLED",
                    "OAuth provider '" + provider.id() + "' is disabled");
        }

        String state = oauthClient.generateRandomSecret();
        String codeVerifier = oauthClient.generateRandomSecret();
        String signedState = authConfig.signOAuthState(provider, state, codeVerifier);
        String redirectUri = buildCallbackUrl(provider, headers, uriInfo);
        URI authorizeUri = oauthClient.buildAuthorizationUri(
                provider, authConfig.clientId(provider), redirectUri, state, codeVerifier);

        return Response.seeOther(authorizeUri)
                .cookie(buildCookie(OAUTH_STATE_COOKIE, signedState, OAUTH_STATE_COOKIE_MAX_AGE_SECONDS))
                .build();
    }

    /**
     * Completes an OAuth2/OIDC callback, exchanges the authorization code for verified user
     * identity, creates a session in {@code vtes-registry}, sets {@code vtes_session}, and
     * redirects back to the web client root.
     *
     * @param rawProvider provider ID ({@code google} or {@code discord})
     * @param code        authorization code returned by the provider
     * @param state       CSRF state nonce echoed by the provider
     * @param oauthError  optional provider error code when user cancels or denies consent
     * @param stateCookie signed {@code vtes_oauth_state} cookie
     * @param headers     incoming HTTP headers
     * @param uriInfo     incoming request URI info
     * @return {@code 303 See Other} redirect back to {@code /} (or {@code /?authError=...})
     */
    @GET
    @Path("/oauth/{provider}/callback")
    public Response oauthCallback(
            @PathParam("provider") String rawProvider,
            @QueryParam("code") String code,
            @QueryParam("state") String state,
            @QueryParam("error") String oauthError,
            @CookieParam(OAUTH_STATE_COOKIE) String stateCookie,
            @Context HttpHeaders headers,
            @Context UriInfo uriInfo) {
        Optional<PlayerAuth.AuthProvider> providerOpt = PlayerAuth.AuthProvider.fromId(rawProvider);
        if (providerOpt.isEmpty()) {
            return redirectWithError("unknown_provider");
        }
        PlayerAuth.AuthProvider provider = providerOpt.get();
        if (!authConfig.isProviderEnabled(provider)) {
            return redirectWithError("provider_disabled");
        }
        if (oauthError != null && !oauthError.isBlank()) {
            return redirectWithError(oauthError);
        }
        Optional<FrontendAuthConfig.VerifiedOAuthState> verifiedOpt = authConfig.verifyOAuthState(stateCookie);
        if (verifiedOpt.isEmpty()
                || verifiedOpt.get().provider() != provider
                || state == null
                || !verifiedOpt.get().state().equals(state)
                || code == null
                || code.isBlank()) {
            return redirectWithError("invalid_oauth_state");
        }

        String redirectUri = buildCallbackUrl(provider, headers, uriInfo);
        try {
            PlayerAuth.OAuthLoginRequest identity = oauthClient.exchangeCodeForIdentity(
                    provider,
                    authConfig.clientId(provider),
                    authConfig.clientSecret(provider),
                    redirectUri,
                    code,
                    verifiedOpt.get().codeVerifier());
            FrontendClusterClient.ProxyHttpResponse upstream = clusterClient.loginWithOAuth(identity);
            if (upstream.statusCode() < 200 || upstream.statusCode() >= 300) {
                LOG.warn("Registry rejected OAuth login provider={} status={}", provider.id(), upstream.statusCode());
                return redirectWithError("oauth_login_failed");
            }
            PlayerAuth.AuthSessionResponse session = objectMapper.readValue(
                    upstream.bodyJson(), PlayerAuth.AuthSessionResponse.class);
            return Response.seeOther(URI.create("/"))
                    .cookie(
                            buildCookie(SESSION_COOKIE, session.sessionToken(), authConfig.sessionMaxAgeSeconds()),
                            clearCookie(OAUTH_STATE_COOKIE))
                    .build();
        } catch (OAuthProviderClient.OAuthExchangeException | JacksonException e) {
            LOG.warn("OAuth callback failed provider={}: {}", provider.id(), e.getMessage());
            return redirectWithError("oauth_exchange_failed");
        }
    }

    private Response buildAuthCookieResponse(
            FrontendClusterClient.ProxyHttpResponse upstream,
            Response.Status successStatus,
            int cookieMaxAgeSeconds) {
        if (upstream.statusCode() < 200 || upstream.statusCode() >= 300) {
            return Response.status(upstream.statusCode())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(upstream.bodyJson())
                    .build();
        }
        try {
            PlayerAuth.AuthSessionResponse session = objectMapper.readValue(
                    upstream.bodyJson(), PlayerAuth.AuthSessionResponse.class);
            return Response.status(successStatus)
                    .cookie(buildCookie(SESSION_COOKIE, session.sessionToken(), cookieMaxAgeSeconds))
                    .entity(session.profile())
                    .build();
        } catch (JacksonException e) {
            LOG.warn("Failed to parse registry auth session response: {}", e.getMessage());
            return errorResponse(Response.Status.BAD_GATEWAY, "AUTH_UPSTREAM_ERROR",
                    "Invalid authentication response from registry");
        }
    }

    private String buildCallbackUrl(PlayerAuth.AuthProvider provider, HttpHeaders headers, UriInfo uriInfo) {
        String base = authConfig.publicBaseUrl();
        if (base.isEmpty()) {
            String proto = headers != null ? headers.getHeaderString("X-Forwarded-Proto") : null;
            String host = headers != null ? headers.getHeaderString("X-Forwarded-Host") : null;
            if (host == null || host.isBlank()) {
                host = headers != null ? headers.getHeaderString("Host") : null;
            }
            if (host != null && !host.isBlank()) {
                String scheme = (proto != null && !proto.isBlank()) ? proto.trim()
                        : (uriInfo != null && uriInfo.getRequestUri() != null
                                ? uriInfo.getRequestUri().getScheme()
                                : "http");
                base = scheme + "://" + host.trim();
            } else if (uriInfo != null && uriInfo.getBaseUri() != null) {
                base = uriInfo.getBaseUri().toString();
                while (base.endsWith("/")) {
                    base = base.substring(0, base.length() - 1);
                }
            } else {
                base = "http://localhost:8080";
            }
        }
        return base + "/api/v1/frontend/auth/oauth/" + provider.id() + "/callback";
    }

    private Response redirectWithError(String errorCode) {
        String encoded = URLEncoder.encode(errorCode, StandardCharsets.UTF_8);
        return Response.seeOther(URI.create("/?authError=" + encoded))
                .cookie(clearCookie(OAUTH_STATE_COOKIE))
                .build();
    }

    private NewCookie buildCookie(String name, String value, int maxAgeSeconds) {
        return new NewCookie.Builder(name)
                .value(value)
                .path("/")
                .maxAge(maxAgeSeconds)
                .httpOnly(true)
                .secure(authConfig.cookieSecure())
                .sameSite(NewCookie.SameSite.LAX)
                .build();
    }

    private NewCookie clearCookie(String name) {
        return new NewCookie.Builder(name)
                .value("")
                .path("/")
                .maxAge(0)
                .httpOnly(true)
                .secure(authConfig.cookieSecure())
                .sameSite(NewCookie.SameSite.LAX)
                .build();
    }

    private static Response errorResponse(Response.Status status, String code, String message) {
        return Response.status(status)
                .entity(new ErrorResponse(code, message, null))
                .build();
    }
}
