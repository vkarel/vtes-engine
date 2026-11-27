package net.vekn.vtes.events;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Region;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BurnPermanentEventTest {

    @Test
    void shouldDefaultTargetRegionToAshHeapAndDelegateToHandler() {
        UUID permanentId = UUID.randomUUID();
        BurnPermanentEvent event = new BurnPermanentEvent(permanentId);

        assertThat(event.permanentId()).isEqualTo(permanentId);
        assertThat(event.targetRegion()).isEqualTo(Region.ASH_HEAP);
        assertThat(Events.burnPermanent(permanentId)).isEqualTo(event);

        var dispatched = new BurnPermanentEvent[1];
        GameEventHandler handler = new GameEventHandler(null) {
            @Override
            public void handleBurnPermanent(Game game, BurnPermanentEvent e) {
                dispatched[0] = e;
            }
        };

        event.handle(null, handler);

        assertThat(dispatched[0]).isSameAs(event);
    }

    @Test
    void shouldSupportExplicitTargetRegionAndRejectNullArguments() {
        UUID permanentId = UUID.randomUUID();
        BurnPermanentEvent event = Events.burnPermanent(permanentId, Region.REMOVED);

        assertThat(event.permanentId()).isEqualTo(permanentId);
        assertThat(event.targetRegion()).isEqualTo(Region.REMOVED);

        assertThatThrownBy(() -> new BurnPermanentEvent(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PermanentId is null");
        assertThatThrownBy(() -> new BurnPermanentEvent(permanentId, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("TargetRegion is null");
        assertThatThrownBy(() -> Events.burnPermanent(null, Region.ASH_HEAP))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PermanentId is null");
    }
}
