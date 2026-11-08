package net.vekn.vtes.events;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class GameInitEventTest {

    @Test
    void shouldDispatchToHandler() {
        Game game = mock(Game.class);
        GameEventHandler handler = mock(GameEventHandler.class);
        GameInitEvent event = new GameInitEvent();

        event.handle(game, handler);

        verify(handler).handleGameInit(game, event);
    }
}

