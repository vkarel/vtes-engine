package net.vekn.vtes.events;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;

import static org.assertj.core.api.Assertions.assertThat;

class DrawToHandSizeEventTest {

    @Test
    void shouldDelegateHandlingToGameEventHandler() {
        UUID playerId = UUID.randomUUID();
        DrawToHandSizeEvent event = new DrawToHandSizeEvent(playerId);
        var dispatched = new DrawToHandSizeEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleDrawToHandSize(Game game, DrawToHandSizeEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(null, handler);

        assertThat(dispatched[0]).isSameAs(event);
        assertThat(dispatched[0].playerId()).isEqualTo(playerId);
    }
}
