package net.vekn.vtes.effects.definitions;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable in-memory repository for storing and looking up {@link ReferendumDefinition} instances.
 */
public class ReferendumDefinitionsRepository implements ReferendumDefinitions {
    private final Map<String, ReferendumDefinition> definitions;

    /**
     * Constructs a repository with a map of referendum definitions keyed by ID.
     *
     * @param definitions the map of referendum definition ID to definition, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public ReferendumDefinitionsRepository(Map<String, ReferendumDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    /**
     * Constructs a repository from a collection of referendum definitions.
     *
     * @param definitions the collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public ReferendumDefinitionsRepository(Collection<ReferendumDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, ReferendumDefinition> map = new HashMap<>();
        for (ReferendumDefinition def : definitions) {
            Objects.requireNonNull(def, "ReferendumDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    @Override
    public ReferendumDefinition byId(String id) {
        if (id != null && definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("ReferendumDefinition '" + id + "' not defined");
    }

    @Override
    public Optional<ReferendumDefinition> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }
}
