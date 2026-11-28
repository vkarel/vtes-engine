package net.vekn.vtes.triggers;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable in-memory repository for storing and looking up {@link TriggerDefinition} instances.
 */
public class TriggerDefinitionsRepository implements TriggerDefinitions {
    private static final TriggerDefinitionsRepository EMPTY = new TriggerDefinitionsRepository(Map.of());

    private final Map<String, TriggerDefinition> definitions;

    /**
     * Constructs a repository backed by the given map keyed by definition ID.
     *
     * @param definitions map of definition ID to {@link TriggerDefinition}, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public TriggerDefinitionsRepository(Map<String, TriggerDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    /**
     * Constructs a repository from a collection of trigger definitions.
     *
     * @param definitions collection of trigger definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public TriggerDefinitionsRepository(Collection<TriggerDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, TriggerDefinition> map = new HashMap<>();
        for (TriggerDefinition def : definitions) {
            Objects.requireNonNull(def, "TriggerDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    /**
     * Returns an empty trigger definitions repository.
     *
     * @return empty repository instance
     */
    public static TriggerDefinitionsRepository empty() {
        return EMPTY;
    }

    @Override
    public TriggerDefinition byId(String id) {
        if (id != null && definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("TriggerDefinition '" + id + "' not defined");
    }

    @Override
    public Optional<TriggerDefinition> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }
}
