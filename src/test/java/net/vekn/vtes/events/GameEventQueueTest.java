package net.vekn.vtes.events;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameEventQueueTest {
    private GameEventQueue queue;
    private GameEvent event1;
    private GameEvent event2;
    private GameEvent event3;

    private static final class TestEvent implements GameEvent {
        private final String name;

        private TestEvent(String name) {
            this.name = name;
        }

        @Override
        public void handle(Game game, GameEventHandler handler) {
            // No-op for test event
        }

        @Override
        public String toString() {
            return "TestEvent{" + name + "}";
        }
    }

    @BeforeEach
    void setUp() {
        queue = new GameEventQueue();
        event1 = new TestEvent("TurnStarted");
        event2 = new TestEvent("CardPlayed");
        event3 = new TestEvent("TurnEnded");
    }

    @Test
    void shouldBeInitiallyEmpty() {
        assertThat(queue.isEmpty()).isTrue();
        assertThat(queue.hasEvents()).isFalse();
        assertThat(queue.size()).isZero();
        assertThat(queue.peek()).isNull();
        assertThat(queue.poll()).isNull();
        assertThat(queue.toList()).isEmpty();
    }

    @Test
    void shouldPushEventsAndMaintainFifoOrder() {
        queue.push(event1).push(event2).push(event3);

        assertThat(queue.isEmpty()).isFalse();
        assertThat(queue.hasEvents()).isTrue();
        assertThat(queue.size()).isEqualTo(3);

        assertThat(queue.peek()).isSameAs(event1);
        assertThat(queue.size()).isEqualTo(3);

        assertThat(queue.poll()).isSameAs(event1);
        assertThat(queue.size()).isEqualTo(2);

        assertThat(queue.poll()).isSameAs(event2);
        assertThat(queue.size()).isEqualTo(1);

        assertThat(queue.poll()).isSameAs(event3);
        assertThat(queue.isEmpty()).isTrue();
        assertThat(queue.poll()).isNull();
    }

    @Test
    void shouldRejectNullEventOnPush() {
        assertThatThrownBy(() -> queue.push(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Event cannot be null");
    }

    @Test
    void shouldPrependEventsOnPushFirstAndPreserveLifoFrontOrder() {
        queue.push(event1).push(event2);
        assertThat(queue.pushFirst(event3)).isSameAs(queue);

        GameEvent event0 = new TestEvent("ImmediatePriority");
        queue.pushFirst(event0);

        assertThat(queue.toList()).containsExactly(event0, event3, event1, event2);
        assertThat(queue.poll()).isSameAs(event0);
        assertThat(queue.poll()).isSameAs(event3);
        assertThat(queue.poll()).isSameAs(event1);
        assertThat(queue.poll()).isSameAs(event2);
        assertThat(queue.isEmpty()).isTrue();
    }

    @Test
    void shouldPushFirstOntoEmptyQueueAndRejectNull() {
        queue.pushFirst(event1);
        assertThat(queue.peek()).isSameAs(event1);
        assertThat(queue.poll()).isSameAs(event1);

        assertThatThrownBy(() -> queue.pushFirst(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Event cannot be null");
    }

    @Test
    void shouldRejectNullCollectionInConstructor() {
        assertThatThrownBy(() -> new GameEventQueue(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Events collection cannot be null");
    }

    @Test
    void shouldInitializeFromCollection() {
        var initial = List.of(event1, event2);
        var initializedQueue = new GameEventQueue(initial);

        assertThat(initializedQueue.size()).isEqualTo(2);
        assertThat(initializedQueue.poll()).isSameAs(event1);
        assertThat(initializedQueue.poll()).isSameAs(event2);
        assertThat(initializedQueue.isEmpty()).isTrue();
    }

    @Test
    void shouldClearAllEvents() {
        queue.push(event1).push(event2);
        assertThat(queue.hasEvents()).isTrue();

        queue.clear();

        assertThat(queue.isEmpty()).isTrue();
        assertThat(queue.hasEvents()).isFalse();
        assertThat(queue.size()).isZero();
        assertThat(queue.poll()).isNull();
    }

    @Test
    void shouldSupportIteration() {
        queue.push(event1).push(event2).push(event3);

        List<GameEvent> consumed = new ArrayList<>();
        for (GameEvent event : queue) {
            consumed.add(event);
        }

        assertThat(consumed).containsExactly(event1, event2, event3);
    }

    @Test
    void shouldSupportStream() {
        queue.push(event1).push(event2);

        assertThat(queue.stream()).containsExactly(event1, event2);
    }

    @Test
    void shouldReturnSnapshotListFromToList() {
        queue.push(event1).push(event2);

        List<GameEvent> list = queue.toList();
        assertThat(list).containsExactly(event1, event2);

        queue.poll();
        // snapshot in list remains unaffected
        assertThat(list).containsExactly(event1, event2);
        assertThat(queue.toList()).containsExactly(event2);
    }

    @Test
    void shouldWorkWithConcreteGameEvent() {
        DrawToHandSizeEvent drawEvent = new DrawToHandSizeEvent(java.util.UUID.randomUUID());
        queue.push(drawEvent);

        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.poll()).isSameAs(drawEvent);
        assertThat(queue.isEmpty()).isTrue();
    }
}
