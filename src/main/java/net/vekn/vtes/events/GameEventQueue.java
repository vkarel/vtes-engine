package net.vekn.vtes.events;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Event queue holding pending game events for processing.
 */
public class GameEventQueue implements Iterable<GameEvent> {
    private final Deque<GameEvent> queue;

    public GameEventQueue() {
        this.queue = new ArrayDeque<>();
    }

    public GameEventQueue(Collection<? extends GameEvent> events) {
        Objects.requireNonNull(events, "Events collection cannot be null");
        this.queue = new ArrayDeque<>(events);
    }

    public GameEventQueue push(GameEvent event) {
        Objects.requireNonNull(event, "Event cannot be null");
        queue.addLast(event);
        return this;
    }

    public GameEvent poll() {
        return queue.pollFirst();
    }

    public GameEvent peek() {
        return queue.peekFirst();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public boolean hasEvents() {
        return !queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    public void clear() {
        queue.clear();
    }

    public Stream<GameEvent> stream() {
        return queue.stream();
    }

    public List<GameEvent> toList() {
        return List.copyOf(queue);
    }

    @Override
    public Iterator<GameEvent> iterator() {
        return queue.iterator();
    }
}
