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

class EngineNoSuchElementExceptionTest {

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
        EngineNoSuchElementException empty = new EngineNoSuchElementException();
        assertThat(empty.getMessage()).isNull();
        assertThat(empty.getCause()).isNull();

        EngineNoSuchElementException withMsg = new EngineNoSuchElementException("Not found");
        assertThat(withMsg.getMessage()).isEqualTo("Not found");
        assertThat(withMsg.getCause()).isNull();

        Throwable cause = new RuntimeException("Root error");
        EngineNoSuchElementException withCause = new EngineNoSuchElementException("Not found", cause);
        assertThat(withCause.getMessage()).isEqualTo("Not found");
        assertThat(withCause.getCause()).isSameAs(cause);
    }

    @Test
    void shouldBuildViaBuilder() {
        TraceContext context = TraceContext.of(game, "testMethod");
        Throwable cause = new IllegalArgumentException("root");
        EngineNoSuchElementException ex = context.noSuchElement()
                .message("Element missing")
                .cause(cause)
                .build();

        assertThat(ex.getMessage()).isEqualTo("Element missing");
        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void shouldBuildViaConvenienceNoSuchElementWithMessage() {
        TraceContext context = TraceContext.of(game, "testMethod");
        EngineNoSuchElementException ex = context.noSuchElement("View missing").build();

        assertThat(ex.getMessage()).contains("net.vekn.vtes.Game::testMethod => View missing");
    }
}

