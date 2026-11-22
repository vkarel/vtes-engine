package net.vekn.vtes.events;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Event queue holding pending {@link GameEvent} instances for sequential processing.
 */
public class GameEventQueue implements Iterable<GameEvent> {
    private final Deque<GameEvent> queue;

    /**
     * Constructs an empty game event queue.
     */
    public GameEventQueue() {
        this.queue = new ArrayDeque<>();
    }

    /**
     * Constructs a game event queue populated with the specified initial collection of events.
     *
     * @param events initial events to populate, must not be null
     * @throws NullPointerException if {@code events} is null
     */
    public GameEventQueue(Collection<? extends GameEvent> events) {
        Objects.requireNonNull(events, "Events collection cannot be null");
        this.queue = new ArrayDeque<>(events);
    }

    /**
     * Appends an event to the tail of this queue.
     *
     * @param event the event to push, must not be null
     * @return this event queue
     * @throws NullPointerException if {@code event} is null
     */
    public GameEventQueue push(GameEvent event) {
        Objects.requireNonNull(event, "Event cannot be null");
        queue.addLast(event);
        return this;
    }

    /**
     * Prepends an event to the head of this queue so it executes ahead of existing queued events.
     *
     * @param event the event to prepend, must not be null
     * @return this event queue
     * @throws NullPointerException if {@code event} is null
     */
    public GameEventQueue pushFirst(GameEvent event) {
        Objects.requireNonNull(event, "Event cannot be null");
        queue.addFirst(event);
        return this;
    }

    /**
     * Retrieves and removes the head of this queue, or returns {@code null} if empty.
     *
     * @return the head event, or {@code null} if empty
     */
    public GameEvent poll() {
        return queue.pollFirst();
    }

    /**
     * Retrieves, but does not remove, the head of this queue, or returns {@code null} if empty.
     *
     * @return the head event, or {@code null} if empty
     */
    public GameEvent peek() {
        return queue.peekFirst();
    }

    /**
     * Returns {@code true} if this queue contains no events.
     *
     * @return {@code true} if empty; {@code false} otherwise
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Returns {@code true} if this queue contains at least one event.
     *
     * @return {@code true} if events are present; {@code false} otherwise
     */
    public boolean hasEvents() {
        return !queue.isEmpty();
    }

    /**
     * Returns the number of events currently in this queue.
     *
     * @return queue size
     */
    public int size() {
        return queue.size();
    }

    /**
     * Removes all events from this queue.
     */
    public void clear() {
        queue.clear();
    }

    /**
     * Returns a sequential stream of the events in this queue.
     *
     * @return stream of events
     */
    public Stream<GameEvent> stream() {
        return queue.stream();
    }

    /**
     * Returns an unmodifiable snapshot list of the events currently in this queue.
     *
     * @return list of events
     */
    public List<GameEvent> toList() {
        return List.copyOf(queue);
    }

    @Override
    public Iterator<GameEvent> iterator() {
        return queue.iterator();
    }
}
