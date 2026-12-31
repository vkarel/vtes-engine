package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.UUID;

/**
 * Structured error payload returned across service HTTP endpoints and WebSocket error frames.
 *
 * @param code    machine-readable error code, must not be null or blank
 * @param message human-readable diagnostic message, must not be null or blank
 * @param gameId  optional associated game UUID, or {@code null}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String code,
        String message,
        UUID gameId) {

    /**
     * Validates non-blank {@code code} and {@code message}.
     */
    public ErrorResponse {
        ProtocolPreconditions.requireNonBlank(code, "code");
        ProtocolPreconditions.requireNonBlank(message, "message");
    }
}
