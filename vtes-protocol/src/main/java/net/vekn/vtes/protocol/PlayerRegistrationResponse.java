package net.vekn.vtes.protocol;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Response returned by {@code vtes-registry} when registering or refreshing a player WebSocket
 * route, including any superseded previous route so older frontends can close stale sockets.
 *
 * @param currentRoute  authoritative active player route after registration, must not be null
 * @param previousRoute previously active player route replaced by this registration, or {@code null}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PlayerRegistrationResponse(
        PlayerRoute currentRoute,
        PlayerRoute previousRoute) {

    /**
     * Validates that {@code currentRoute} is non-null.
     */
    public PlayerRegistrationResponse {
        Objects.requireNonNull(currentRoute, "currentRoute is null");
    }
}
