package net.vekn.vtes.events;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DrawToHandSizeEventTest {

    @Test
    void shouldDelegateHandlingToGameEventHandler() {
        DrawToHandSizeEvent event = new DrawToHandSizeEvent();
        var dispatched = new DrawToHandSizeEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleDrawToHandSize(DrawToHandSizeEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(handler);

        assertThat(dispatched[0]).isSameAs(event);
    }
}
