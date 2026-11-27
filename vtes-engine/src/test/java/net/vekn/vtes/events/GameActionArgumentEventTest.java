package net.vekn.vtes.events;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionArgumentEventTest {

    @Test
    void shouldCreateEventAndExposeProperties() {
        UUID actionId = UUID.randomUUID();
        GameActionArgumentEvent event = Events.gameActionArgument(actionId, "actingMinion", "minion-1");

        assertThat(event.gameActionId()).isEqualTo(actionId);
        assertThat(event.argumentName()).isEqualTo("actingMinion");
        assertThat(event.value()).isEqualTo("minion-1");
    }

    @Test
    void shouldDispatchToGameEventHandler() {
        UUID actionId = UUID.randomUUID();
        GameActionArgumentEvent event = Events.gameActionArgument(actionId, "targetPlayer", "player-2");

        var dispatched = new GameActionArgumentEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleGameActionArgument(Game game, GameActionArgumentEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(null, handler);
        assertThat(dispatched[0]).isSameAs(event);
    }

    @Test
    void shouldValidateMandatoryParameters() {
        UUID actionId = UUID.randomUUID();
        assertThatThrownBy(() -> Events.gameActionArgument(null, "arg", "val"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GameActionId is null");

        assertThatThrownBy(() -> Events.gameActionArgument(actionId, null, "val"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ArgumentName is null");

        assertThatThrownBy(() -> Events.gameActionArgument(actionId, "arg", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Value is null");
    }
}
