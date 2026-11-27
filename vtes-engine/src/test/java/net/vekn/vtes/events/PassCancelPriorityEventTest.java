package net.vekn.vtes.events;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PassCancelPriorityEventTest {

    @Test
    void shouldCreateEventAndExposeProperties() {
        UUID playerId = UUID.randomUUID();
        PassCancelPriorityEvent event = Events.passCancelPriority(playerId);

        assertThat(event.playerId()).isEqualTo(playerId);
        assertThat(event).isEqualTo(new PassCancelPriorityEvent(playerId));
        assertThat(event.hashCode()).isEqualTo(new PassCancelPriorityEvent(playerId).hashCode());
        assertThat(event.toString()).contains(playerId.toString());
    }

    @Test
    void shouldDispatchToGameEventHandler() {
        UUID playerId = UUID.randomUUID();
        PassCancelPriorityEvent event = Events.passCancelPriority(playerId);

        var dispatched = new PassCancelPriorityEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handlePassCancelPriority(Game game, PassCancelPriorityEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(null, handler);
        assertThat(dispatched[0]).isSameAs(event);
    }

    @Test
    void shouldValidateMandatoryParameters() {
        assertThatThrownBy(() -> Events.passCancelPriority(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
    }
}

