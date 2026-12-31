package net.vekn.vtes.service;

import io.opentelemetry.api.OpenTelemetry;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.GameLobby;
import net.vekn.vtes.protocol.TraceHeaders;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ServiceCommonTest {

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void mdcScopeRestoresPreviousValuesAndCleansUpAbsentKeys() {
        UUID outerGame = UUID.randomUUID();
        UUID innerGame = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        MDC.put(TraceHeaders.MDC_GAME_ID, outerGame.toString());
        try (MdcScope ignored = MdcScope.with("corr-123", innerGame, playerId)) {
            assertThat(MDC.get(TraceHeaders.MDC_CORRELATION_ID)).isEqualTo("corr-123");
            assertThat(MDC.get(TraceHeaders.MDC_GAME_ID)).isEqualTo(innerGame.toString());
            assertThat(MDC.get(TraceHeaders.MDC_PLAYER_ID)).isEqualTo(playerId.toString());
        }
        assertThat(MDC.get(TraceHeaders.MDC_GAME_ID)).isEqualTo(outerGame.toString());
        assertThat(MDC.get(TraceHeaders.MDC_CORRELATION_ID)).isNull();
        assertThat(MDC.get(TraceHeaders.MDC_PLAYER_ID)).isNull();
    }

    @Test
    void errorResponsesParsesValidatorParamsAndUuidsAndBuildsResponses() {
        UUID gameId = UUID.randomUUID();
        assertThat(ErrorResponses.parseValidatorParam(null)).contains(GameLobby.DeckValidatorType.STANDARD);
        assertThat(ErrorResponses.parseValidatorParam("  ")).contains(GameLobby.DeckValidatorType.STANDARD);
        assertThat(ErrorResponses.parseValidatorParam("all")).isEmpty();
        assertThat(ErrorResponses.parseValidatorParam("teaching")).contains(GameLobby.DeckValidatorType.TEACHING);
        assertThatThrownBy(() -> ErrorResponses.parseValidatorParam("nope"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(ErrorResponses.parseOptionalUuid(null)).isNull();
        assertThat(ErrorResponses.parseOptionalUuid("not-a-uuid")).isNull();
        assertThat(ErrorResponses.parseOptionalUuid(" " + gameId + " ")).isEqualTo(gameId);

        Response resp = ErrorResponses.of(Response.Status.BAD_REQUEST, "ERR", new IllegalStateException(), gameId);
        assertThat(resp.getStatus()).isEqualTo(400);
        ErrorResponse body = (ErrorResponse) resp.getEntity();
        assertThat(body.code()).isEqualTo("ERR");
        assertThat(body.message()).isEqualTo("IllegalStateException");
        assertThat(body.gameId()).isEqualTo(gameId);
    }

    @Test
    void clusterHttpSupportInjectsCorrelationHeaderAndParsesJson() {
        ClusterHttpSupport support = new ClusterHttpSupport(
                ClusterHttpSupport.defaultHttpClient(),
                new ObjectMapper(),
                OpenTelemetry.noop());

        MDC.put(TraceHeaders.MDC_CORRELATION_ID, "cid-42");
        HttpRequest req = support.buildRequest(HttpRequest.newBuilder(URI.create("http://localhost:8080/health")));
        assertThat(req.headers().firstValue(TraceHeaders.X_CORRELATION_ID)).contains("cid-42");

        assertThat(ClusterHttpSupport.trimTrailingSlash("http://host/")).isEqualTo("http://host");
        assertThat(ClusterHttpSupport.trimTrailingSlash("http://host")).isEqualTo("http://host");
        assertThat(ClusterHttpSupport.encode("a b")).isEqualTo("a+b");
        assertThat(ClusterHttpSupport.nonBlankOrFallback("  ", "fb")).isEqualTo("fb");

        ErrorResponse err = support.tryReadError("{\"code\":\"E\",\"message\":\"M\",\"gameId\":null}");
        assertThat(err).isNotNull();
        assertThat(err.code()).isEqualTo("E");
        assertThat(support.tryReadError("not json")).isNull();
    }

    @Test
    void correlationFilterBindsPathAndQueryParamsAndCleansUpMdc() {
        CorrelationFilter filter = new CorrelationFilter();
        ContainerRequestContext req = mock(ContainerRequestContext.class);
        ContainerResponseContext res = mock(ContainerResponseContext.class);
        UriInfo uriInfo = mock(UriInfo.class);
        MultivaluedMap<String, String> pathParams = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> responseHeaders = new MultivaluedHashMap<>();

        pathParams.putSingle("gameId", "g-1");
        queryParams.putSingle("playerExternalId", "p-2");
        when(req.getHeaderString(TraceHeaders.X_CORRELATION_ID)).thenReturn("cid-abc");
        when(req.getUriInfo()).thenReturn(uriInfo);
        when(uriInfo.getPathParameters()).thenReturn(pathParams);
        when(uriInfo.getQueryParameters()).thenReturn(queryParams);
        when(req.getProperty(anyString())).thenReturn("cid-abc");
        when(res.getHeaders()).thenReturn(responseHeaders);

        filter.filter(req);
        assertThat(MDC.get(TraceHeaders.MDC_CORRELATION_ID)).isEqualTo("cid-abc");
        assertThat(MDC.get(TraceHeaders.MDC_GAME_ID)).isEqualTo("g-1");
        assertThat(MDC.get(TraceHeaders.MDC_PLAYER_ID)).isEqualTo("p-2");

        filter.filter(req, res);
        assertThat(responseHeaders.getFirst(TraceHeaders.X_CORRELATION_ID)).isEqualTo("cid-abc");
        assertThat(MDC.get(TraceHeaders.MDC_CORRELATION_ID)).isNull();
        assertThat(MDC.get(TraceHeaders.MDC_GAME_ID)).isNull();
        assertThat(MDC.get(TraceHeaders.MDC_PLAYER_ID)).isNull();
    }

    @Test
    void serviceVersionFormatsBaseAndOptionalBuildNumber() {
        assertThat(ServiceVersion.format("1.2.0", "42")).isEqualTo("1.2.0+42");
        assertThat(ServiceVersion.format("1.2.0", java.util.Optional.of("108"))).isEqualTo("1.2.0+108");
        assertThat(ServiceVersion.format("1.2.0", "")).isEqualTo("1.2.0");
        assertThat(ServiceVersion.format("1.2.0", (String) null)).isEqualTo("1.2.0");
        assertThat(ServiceVersion.format("1.2.0", "@vtes.build.number@")).isEqualTo("1.2.0");
        assertThat(ServiceVersion.format("@vtes.backend.version@", "7")).isEqualTo("dev+7");
        assertThat(ServiceVersion.format("  ", "  ")).isEqualTo("dev");
    }
}
