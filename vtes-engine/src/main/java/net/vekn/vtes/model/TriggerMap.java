package net.vekn.vtes.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.triggers.Trigger;

/**
 * Deterministic in-memory collection managing active transient {@link Trigger} instances
 * registered on {@link net.vekn.vtes.views.GameView}.
 */
public final class TriggerMap {
    private final Map<UUID, Trigger> triggers = new LinkedHashMap<>();

    private TriggerMap() {
    }

    /**
     * Creates a new empty {@link TriggerMap}.
     *
     * @return empty trigger map
     */
    public static TriggerMap create() {
        return new TriggerMap();
    }

    /**
     * Registers or replaces a {@link Trigger} keyed by its deterministic {@link Trigger#id()}.
     *
     * @param trigger the trigger instance to add, must not be null
     * @return the added trigger instance
     * @throws NullPointerException if {@code trigger} is null
     */
    public Trigger add(Trigger trigger) {
        Objects.requireNonNull(trigger, "Trigger is null");
        triggers.put(trigger.id(), trigger);
        return trigger;
    }

    /**
     * Removes a trigger by its unique identifier.
     *
     * @param triggerId the trigger UUID
     * @return {@code true} if a trigger was removed; {@code false} otherwise
     */
    public boolean remove(UUID triggerId) {
        return triggerId != null && triggers.remove(triggerId) != null;
    }

    /**
     * Removes all triggers originating from the given source entity.
     *
     * @param sourceId the source entity UUID
     */
    public void removeBySource(UUID sourceId) {
        if (sourceId != null) {
            triggers.values().removeIf(t -> sourceId.equals(t.sourceId()));
        }
    }

    /**
     * Removes all triggers targeting or monitoring the given subject entity.
     *
     * @param subjectId the subject entity UUID
     */
    public void removeBySubject(UUID subjectId) {
        if (subjectId != null) {
            triggers.values().removeIf(t -> subjectId.equals(t.subjectId()));
        }
    }

    /**
     * Looks up a registered trigger by its unique identifier.
     *
     * @param triggerId the trigger UUID
     * @return an {@link Optional} containing the trigger if present
     */
    public Optional<Trigger> byId(UUID triggerId) {
        return triggerId != null ? Optional.ofNullable(triggers.get(triggerId)) : Optional.empty();
    }

    /**
     * Returns all triggers registered for the given source entity in registration order.
     *
     * @param sourceId the source entity UUID
     * @return unmodifiable list of matching triggers
     */
    public List<Trigger> bySource(UUID sourceId) {
        if (sourceId == null) {
            return List.of();
        }
        return triggers.values().stream()
                .filter(t -> sourceId.equals(t.sourceId()))
                .toList();
    }

    /**
     * Returns all triggers registered for the given subject entity in registration order.
     *
     * @param subjectId the subject entity UUID
     * @return unmodifiable list of matching triggers
     */
    public List<Trigger> bySubject(UUID subjectId) {
        if (subjectId == null) {
            return List.of();
        }
        return triggers.values().stream()
                .filter(t -> subjectId.equals(t.subjectId()))
                .toList();
    }

    /**
     * Returns an unmodifiable snapshot of all registered triggers in insertion order.
     *
     * @return unmodifiable list of registered triggers
     */
    public List<Trigger> values() {
        return List.copyOf(triggers.values());
    }

    /**
     * Removes all registered triggers from this map.
     */
    public void clear() {
        triggers.clear();
    }

    /**
     * Returns the number of registered triggers.
     *
     * @return trigger count
     */
    public int size() {
        return triggers.size();
    }

    /**
     * Returns {@code true} if no triggers are registered.
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return triggers.isEmpty();
    }
}
