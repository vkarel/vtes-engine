package net.vekn.vtes.events;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Phase;

import static org.assertj.core.api.Assertions.assertThat;

class SwitchPhaseEventTest {

    @Test
    void shouldCreateEventWithExplicitPhase() {
        SwitchPhaseEvent event = Events.switchPhase(Phase.INFLUENCE);

        assertThat(event.phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(event).isEqualTo(new SwitchPhaseEvent(Phase.INFLUENCE));
        assertThat(event.hashCode()).isEqualTo(new SwitchPhaseEvent(Phase.INFLUENCE).hashCode());
        assertThat(event.toString()).contains("INFLUENCE");
    }

    @Test
    void shouldCreateEventWithNullPhaseForNextPhase() {
        SwitchPhaseEvent event = Events.switchPhase();

        assertThat(event.phase()).isNull();
        assertThat(event).isEqualTo(new SwitchPhaseEvent());
        assertThat(event.hashCode()).isEqualTo(new SwitchPhaseEvent().hashCode());
    }

    @Test
    void shouldDispatchToGameEventHandler() {
        SwitchPhaseEvent event = Events.switchPhase(Phase.MINION);

        var dispatched = new SwitchPhaseEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleSwitchPhase(Game game, SwitchPhaseEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(null, handler);
        assertThat(dispatched[0]).isSameAs(event);
    }
}

