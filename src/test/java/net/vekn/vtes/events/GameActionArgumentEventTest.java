package net.vekn.vtes.events;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionArgumentEventTest {

    @Test
    void shouldCreateEventAndExposeProperties() {
        UUID actionId = UUID.randomUUID();
        GameActionArgumentEvent event = new GameActionArgumentEvent(actionId, "actingMinion", "minion-1", true);

        assertThat(event.gameActionId()).isEqualTo(actionId);
        assertThat(event.argumentName()).isEqualTo("actingMinion");
        assertThat(event.value()).isEqualTo("minion-1");
        assertThat(event.isImplied()).isTrue();
    }

    @Test
    void shouldDispatchToGameEventHandler() {
        UUID actionId = UUID.randomUUID();
        GameActionArgumentEvent event = new GameActionArgumentEvent(actionId, "targetPlayer", "player-2", false);

        var dispatched = new GameActionArgumentEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleGameActionArgument(GameActionArgumentEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(handler);
        assertThat(dispatched[0]).isSameAs(event);
    }

    @Test
    void shouldValidateMandatoryParameters() {
        UUID actionId = UUID.randomUUID();
        assertThatThrownBy(() -> new GameActionArgumentEvent(null, "arg", "val", false))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GameActionId is null");

        assertThatThrownBy(() -> new GameActionArgumentEvent(actionId, null, "val", false))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ArgumentName is null");

        assertThatThrownBy(() -> new GameActionArgumentEvent(actionId, "arg", null, false))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Value is null");
    }
}
