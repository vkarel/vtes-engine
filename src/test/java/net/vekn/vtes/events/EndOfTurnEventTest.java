package net.vekn.vtes.events;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EndOfTurnEventTest {

    @Test
    void shouldCreateEventWithExplicitPlayerId() {
        UUID playerId = UUID.randomUUID();
        EndOfTurnEvent event = Events.endOfTurn(playerId);

        assertThat(event.playerId()).isEqualTo(playerId);
        assertThat(event).isEqualTo(new EndOfTurnEvent(playerId));
        assertThat(event.hashCode()).isEqualTo(new EndOfTurnEvent(playerId).hashCode());
        assertThat(event.toString()).contains(playerId.toString());
    }

    @Test
    void shouldValidateMandatoryPlayerId() {
        assertThatThrownBy(() -> Events.endOfTurn(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> new EndOfTurnEvent(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
    }

    @Test
    void shouldDispatchToGameEventHandler() {
        UUID playerId = UUID.randomUUID();
        EndOfTurnEvent event = Events.endOfTurn(playerId);

        var dispatched = new EndOfTurnEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleEndOfTurn(Game game, EndOfTurnEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(null, handler);
        assertThat(dispatched[0]).isSameAs(event);
    }
}

