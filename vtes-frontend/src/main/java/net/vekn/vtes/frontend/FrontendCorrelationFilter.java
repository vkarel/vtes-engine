package net.vekn.vtes.frontend;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import org.slf4j.MDC;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import net.vekn.vtes.protocol.TraceHeaders;

/**
 * JAX-RS request/response filter binding an end-to-end {@link TraceHeaders#X_CORRELATION_ID} and
 * viewer metadata into SLF4J {@link MDC} and the active OpenTelemetry span for every
 * {@code vtes-frontend} HTTP request.
 */
@Provider
public class FrontendCorrelationFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String CORRELATION_PROPERTY = FrontendCorrelationFilter.class.getName() + ".correlationId";

    /**
     * Constructs the JAX-RS correlation filter.
     */
    public FrontendCorrelationFilter() {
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

        String playerId = requestContext.getUriInfo().getPathParameters().getFirst("playerExternalId");
        if (playerId != null && !playerId.isBlank()) {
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
}
