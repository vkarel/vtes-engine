package net.vekn.vtes.protocol;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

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
        Objects.requireNonNull(code, "code is null");
        if (code.isBlank()) {
            throw new IllegalArgumentException("code is blank");
        }
        Objects.requireNonNull(message, "message is null");
        if (message.isBlank()) {
            throw new IllegalArgumentException("message is blank");
        }
    }
}
