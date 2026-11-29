package net.vekn.vtes.protocol;

import java.util.UUID;

/**
 * Shared HTTP header names, SLF4J MDC keys, and correlation identifier helpers propagated across
 * {@code vtes-frontend}, {@code vtes-registry}, and {@code vtes-backend}.
 */
public final class TraceHeaders {

    /**
     * HTTP header carrying the unique end-to-end correlation identifier for a client message or call.
     */
    public static final String X_CORRELATION_ID = "X-Correlation-Id";

    /**
     * HTTP header carrying the per-session random key authorizing internal backend/frontend push
     * and session-superseding calls to {@code vtes-frontend}.
     */
    public static final String X_DELIVERY_KEY = "X-Delivery-Key";

    /**
     * W3C Trace Context primary propagation header.
     */
    public static final String TRACEPARENT = "traceparent";

    /**
     * W3C Trace Context vendor state propagation header.
     */
    public static final String TRACESTATE = "tracestate";

    /**
     * SLF4J MDC key holding the end-to-end correlation identifier.
     */
    public static final String MDC_CORRELATION_ID = "correlationId";

    /**
     * SLF4J MDC key populated by OpenTelemetry with the active W3C trace ID.
     */
    public static final String MDC_TRACE_ID = "traceId";

    /**
     * SLF4J MDC key populated by OpenTelemetry with the active W3C span ID.
     */
    public static final String MDC_SPAN_ID = "spanId";

    /**
     * SLF4J MDC key holding the active VTES match UUID when scoped to a game.
     */
    public static final String MDC_GAME_ID = "gameId";

    /**
     * SLF4J MDC key holding the external player or spectator UUID when scoped to a viewer.
     */
    public static final String MDC_PLAYER_ID = "playerId";

    /**
     * Maximum permitted character length for an externally supplied correlation identifier.
     */
    public static final int MAX_CORRELATION_ID_LENGTH = 128;

    private TraceHeaders() {
    }

    /**
     * Generates a fresh 32-character lowercase hexadecimal correlation identifier.
     *
     * @return new unique correlation ID
     */
    public static String newCorrelationId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Validates and trims an incoming correlation identifier, generating a fresh one if absent,
     * blank, over {@link #MAX_CORRELATION_ID_LENGTH}, or containing disallowed characters.
     *
     * @param candidate optional incoming correlation identifier
     * @return sanitized caller correlation ID or a newly generated identifier
     */
    public static String normalizeOrGenerate(String candidate) {
        if (candidate == null) {
            return newCorrelationId();
        }
        String trimmed = candidate.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_CORRELATION_ID_LENGTH) {
            return newCorrelationId();
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            boolean allowed = (ch >= 'a' && ch <= 'z')
                    || (ch >= 'A' && ch <= 'Z')
                    || (ch >= '0' && ch <= '9')
                    || ch == '.'
                    || ch == '_'
                    || ch == ':'
                    || ch == '-';
            if (!allowed) {
                return newCorrelationId();
            }
        }
        return trimmed;
    }
}
