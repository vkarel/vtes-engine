package net.vekn.vtes.service;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import net.vekn.vtes.protocol.TraceHeaders;
import org.slf4j.MDC;

/**
 * Shared JAX-RS request/response filter binding {@link TraceHeaders#X_CORRELATION_ID}, game/player
 * identifiers (path parameters with query-parameter fallback), and OpenTelemetry span attributes
 * into SLF4J {@link MDC} across all VTES Quarkus microservices.
 */
@Provider
public class CorrelationFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String CORRELATION_PROPERTY = CorrelationFilter.class.getName() + ".correlationId";

    /**
     * Constructs the JAX-RS correlation filter.
     */
    public CorrelationFilter() {
    }

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String header = requestContext.getHeaderString(TraceHeaders.X_CORRELATION_ID);
        Span span = Span.current();
        SpanContext spanContext = span.getSpanContext();
        String fallback = (header == null || header.isBlank()) && spanContext.isValid()
                ? spanContext.getTraceId()
                : header;
        String correlationId = TraceHeaders.normalizeOrGenerate(fallback);

        requestContext.setProperty(CORRELATION_PROPERTY, correlationId);
        MDC.put(TraceHeaders.MDC_CORRELATION_ID, correlationId);
        if (spanContext.isValid()) {
            span.setAttribute("vtes.correlation_id", correlationId);
        }

        String gameId = firstNonBlankParam(requestContext, "gameId");
        if (gameId != null) {
            MDC.put(TraceHeaders.MDC_GAME_ID, gameId);
        }
        String playerId = firstNonBlankParam(requestContext, "playerExternalId");
        if (playerId != null) {
            MDC.put(TraceHeaders.MDC_PLAYER_ID, playerId);
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        Object stored = requestContext.getProperty(CORRELATION_PROPERTY);
        if (stored instanceof String correlationId && !correlationId.isBlank()) {
            responseContext.getHeaders().putSingle(TraceHeaders.X_CORRELATION_ID, correlationId);
        }
        MDC.remove(TraceHeaders.MDC_CORRELATION_ID);
        MDC.remove(TraceHeaders.MDC_GAME_ID);
        MDC.remove(TraceHeaders.MDC_PLAYER_ID);
    }

    private static String firstNonBlankParam(ContainerRequestContext requestContext, String name) {
        var uriInfo = requestContext.getUriInfo();
        if (uriInfo == null) {
            return null;
        }
        var pathParams = uriInfo.getPathParameters();
        String fromPath = pathParams != null ? pathParams.getFirst(name) : null;
        if (fromPath != null && !fromPath.isBlank()) {
            return fromPath;
        }
        var queryParams = uriInfo.getQueryParameters();
        String fromQuery = queryParams != null ? queryParams.getFirst(name) : null;
        return (fromQuery != null && !fromQuery.isBlank()) ? fromQuery : null;
    }
}
