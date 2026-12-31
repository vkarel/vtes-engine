package net.vekn.vtes.service;

import jakarta.ws.rs.core.Response;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.GameLobby;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Shared JAX-RS {@link ErrorResponse} builders and query-parameter parsing helpers used across
 * VTES Quarkus microservices.
 */
public final class ErrorResponses {

    private ErrorResponses() {
    }

    /**
     * Builds a JAX-RS {@link Response} containing an {@link ErrorResponse} entity.
     *
     * @param status  HTTP status
     * @param code    machine-readable error code
     * @param message human-readable error message
     * @param gameId  associated game UUID, may be {@code null}
     * @return built JAX-RS response
     */
    public static Response of(Response.Status status, String code, String message, UUID gameId) {
        return Response.status(status)
                .entity(new ErrorResponse(code, message, gameId))
                .build();
    }

    /**
     * Builds a JAX-RS {@link Response} from a {@link Throwable}, falling back to the exception's
     * simple class name when {@link Throwable#getMessage()} is null or blank.
     *
     * @param status HTTP status
     * @param code   machine-readable error code
     * @param error  caught exception
     * @param gameId associated game UUID, may be {@code null}
     * @return built JAX-RS response
     */
    public static Response of(Response.Status status, String code, Throwable error, UUID gameId) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }
        return of(status, code, message, gameId);
    }

    /**
     * Builds a {@code 400 Bad Request} {@link ErrorResponse}.
     *
     * @param code    error code
     * @param message error message
     * @param gameId  optional game UUID
     * @return {@code 400} response
     */
    public static Response badRequest(String code, String message, UUID gameId) {
        return of(Response.Status.BAD_REQUEST, code, message, gameId);
    }

    /**
     * Builds a {@code 404 Not Found} {@link ErrorResponse}.
     *
     * @param code    error code
     * @param message error message
     * @param gameId  optional game UUID
     * @return {@code 404} response
     */
    public static Response notFound(String code, String message, UUID gameId) {
        return of(Response.Status.NOT_FOUND, code, message, gameId);
    }

    /**
     * Parses a UUID string safely, returning {@code null} when blank or malformed.
     *
     * @param raw raw string value, may be {@code null}
     * @return parsed {@link UUID}, or {@code null}
     */
    public static UUID parseOptionalUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    /**
     * Parses the {@code validator} query parameter shared by backend and frontend precon endpoints:
     * <ul>
     *   <li>{@code "ALL"} (case-insensitive) -&gt; {@link Optional#empty()}</li>
     *   <li>{@code null} or blank -&gt; {@link GameLobby.DeckValidatorType#STANDARD}</li>
     *   <li>valid enum name -&gt; corresponding {@link GameLobby.DeckValidatorType}</li>
     * </ul>
     *
     * @param validatorParam raw query parameter value, may be {@code null}
     * @return optional validator type (empty represents {@code ALL})
     * @throws IllegalArgumentException if {@code validatorParam} is not {@code ALL} or a valid
     *                                  {@link GameLobby.DeckValidatorType}
     */
    public static Optional<GameLobby.DeckValidatorType> parseValidatorParam(String validatorParam) {
        if (validatorParam != null && "ALL".equalsIgnoreCase(validatorParam.trim())) {
            return Optional.empty();
        }
        if (validatorParam == null || validatorParam.isBlank()) {
            return Optional.of(GameLobby.DeckValidatorType.STANDARD);
        }
        return Optional.of(GameLobby.DeckValidatorType.valueOf(validatorParam.trim().toUpperCase(Locale.ROOT)));
    }
}
