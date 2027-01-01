package net.vekn.vtes.frontend;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.LobbyChat;
import net.vekn.vtes.protocol.PlayerAuth;

import java.util.Objects;
import java.util.Optional;

/**
 * Public REST resource on {@code vtes-frontend} serving online player presence and lobby chat for
 * the Games screen, deriving sender identity strictly from the verified {@code vtes_session}
 * cookie.
 */
@Path("/api/v1/frontend/community")
@Produces(MediaType.APPLICATION_JSON)
public class FrontendCommunityResource {

    private final FrontendClusterClient clusterClient;

    /**
     * Constructs the frontend community REST resource.
     *
     * @param clusterClient cluster client communicating with {@code vtes-registry}, must not be null
     */
    @Inject
    public FrontendCommunityResource(FrontendClusterClient clusterClient) {
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
    }

    /**
     * Returns the current online players and recent lobby chat messages (available read-only even
     * before sign-in).
     *
     * @param sinceId optional lower bound message ID (defaults to {@code 0})
     * @return {@code 200 OK} with {@link LobbyChat.CommunityState}
     */
    @GET
    public LobbyChat.CommunityState getCommunityState(@QueryParam("sinceId") @DefaultValue("0") long sinceId) {
        return clusterClient.getCommunityState(Math.max(0L, sinceId));
    }

    /**
     * Records a presence heartbeat for the signed-in player (if authenticated via
     * {@code vtes_session}) and returns the latest {@link LobbyChat.CommunityState}.
     *
     * @param sessionCookie optional {@code vtes_session} cookie
     * @param request       optional heartbeat status payload
     * @return {@code 200 OK} with {@link LobbyChat.CommunityState}
     */
    @POST
    @Path("/heartbeat")
    @Consumes(MediaType.APPLICATION_JSON)
    public LobbyChat.CommunityState heartbeat(
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            LobbyChat.PublicHeartbeatRequest request) {
        Optional<PlayerAuth.PlayerProfile> profile = lookupSession(sessionCookie);
        if (profile.isEmpty()) {
            return clusterClient.getCommunityState(0L);
        }
        PlayerAuth.PlayerProfile player = profile.get();
        String status = request != null ? request.status() : LobbyChat.STATUS_LOBBY;
        return clusterClient.sendCommunityHeartbeat(new LobbyChat.PresenceHeartbeatRequest(
                player.playerId(),
                player.displayName(),
                player.guest(),
                status));
    }

    /**
     * Posts a lobby chat message as the currently signed-in player (including server-backed guest
     * sessions).
     *
     * @param sessionCookie {@code vtes_session} cookie identifying the author
     * @param request       chat message payload
     * @return {@code 201 Created} with {@link LobbyChat.ChatMessage}, or {@code 401}/{@code 400}
     */
    @POST
    @Path("/chat")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postChat(
            @CookieParam(FrontendAuthResource.SESSION_COOKIE) String sessionCookie,
            LobbyChat.PublicSendChatRequest request) {
        Optional<PlayerAuth.PlayerProfile> profile = lookupSession(sessionCookie);
        if (profile.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ErrorResponse("UNAUTHENTICATED", "Sign in or continue as guest to chat", null))
                    .build();
        }
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("INVALID_CHAT_MESSAGE", "Message body is required", null))
                    .build();
        }
        PlayerAuth.PlayerProfile player = profile.get();
        FrontendClusterClient.ProxyHttpResponse upstream = clusterClient.postCommunityChat(
                new LobbyChat.SendChatRequest(player.playerId(), player.displayName(), request.text()));
        return Response.status(upstream.statusCode())
                .type(MediaType.APPLICATION_JSON)
                .entity(upstream.bodyJson())
                .build();
    }

    private Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionCookie) {
        if (sessionCookie == null || sessionCookie.isBlank()) {
            return Optional.empty();
        }
        return clusterClient.lookupSession(sessionCookie);
    }
}
