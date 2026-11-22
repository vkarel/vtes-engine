package net.vekn.vtes.exceptions;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class EngineSerializationExceptionTest {

    private Game game;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = Environment.builder().cards(cards).views(views).build();
        var gameEntity = EntityUtils.createTestGame();
        game = new Game.Builder()
                .environment(environment)
                .id(UUID.randomUUID())
                .entity(gameEntity)
                .build();
    }

    @Test
    void shouldConstructWithVariousConstructors() {
        EngineSerializationException empty = new EngineSerializationException();
        assertThat(empty.getMessage()).isNull();
        assertThat(empty.getCause()).isNull();

        EngineSerializationException withMsg = new EngineSerializationException("Invalid JSON");
        assertThat(withMsg.getMessage()).isEqualTo("Invalid JSON");
        assertThat(withMsg.getCause()).isNull();

        Throwable cause = new RuntimeException("Root error");
        EngineSerializationException withCause = new EngineSerializationException("Invalid JSON", cause);
        assertThat(withCause.getMessage()).isEqualTo("Invalid JSON");
        assertThat(withCause.getCause()).isSameAs(cause);
    }

    @Test
    void shouldBuildViaBuilder() {
        TraceContext context = TraceContext.of(game, "testMethod");
        Throwable cause = new IllegalArgumentException("root");
        EngineSerializationException ex = context.serialization()
                .message("Serialization failed")
                .cause(cause)
                .build();

        assertThat(ex.getMessage()).isEqualTo("Serialization failed");
        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void shouldBuildViaConvenienceSerializationWithMessage() {
        TraceContext context = TraceContext.of(game, "testMethod");
        EngineSerializationException ex = context.serialization("JSON error").build();

        assertThat(ex.getMessage()).contains("net.vekn.vtes.Game::testMethod => JSON error");
    }
}
