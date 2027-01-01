package net.vekn.vtes.registry;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.LobbyChat;

import java.util.Objects;
import java.util.UUID;

/**
 * Internal REST resource on {@code vtes-registry} backing shared online player presence and lobby
 * chat across all {@code vtes-frontend} instances.
 */
@Path("/api/v1/registry/community")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CommunityResource {

    private final LobbyCommunityStore communityStore;

    /**
     * Constructs the community REST resource.
     *
     * @param communityStore backing online presence and chat store, must not be null
     */
    @Inject
    public CommunityResource(LobbyCommunityStore communityStore) {
        this.communityStore = Objects.requireNonNull(communityStore, "communityStore is null");
    }

    /**
     * Returns the current online players and recent lobby chat messages.
     *
     * @param sinceId optional lower bound message ID (defaults to {@code 0})
     * @return {@code 200 OK} with {@link LobbyChat.CommunityState}
     */
    @GET
    public LobbyChat.CommunityState getCommunityState(@QueryParam("sinceId") @DefaultValue("0") long sinceId) {
        return communityStore.snapshot(Math.max(0L, sinceId));
    }

    /**
     * Refreshes an online player's presence heartbeat and returns the latest community snapshot.
     *
     * @param request heartbeat payload
     * @return {@code 200 OK} with {@link LobbyChat.CommunityState}, or {@code 400 Bad Request}
     */
    @POST
    @Path("/heartbeat")
    public Response heartbeat(LobbyChat.PresenceHeartbeatRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("INVALID_HEARTBEAT", "Request body must not be null", null))
                    .build();
        }
        return Response.ok(communityStore.recordHeartbeat(request)).build();
    }

    /**
     * Posts a new lobby chat message and returns the persisted {@link LobbyChat.ChatMessage}.
     *
     * @param request chat message payload
     * @return {@code 201 Created} with {@link LobbyChat.ChatMessage}, or {@code 400 Bad Request}
     */
    @POST
    @Path("/chat")
    public Response postChat(LobbyChat.SendChatRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("INVALID_CHAT_MESSAGE", "Request body must not be null", null))
                    .build();
        }
        LobbyChat.ChatMessage created = communityStore.postMessage(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    /**
     * Immediately removes a player from the online roster (for example on sign-out).
     *
     * @param playerId player UUID
     * @return {@code 204 No Content}
     */
    @DELETE
    @Path("/presence/{playerId}")
    public Response removePresence(@PathParam("playerId") UUID playerId) {
        if (playerId != null) {
            communityStore.removePlayer(playerId);
        }
        return Response.noContent().build();
    }
}
