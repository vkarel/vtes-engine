package net.vekn.vtes.effects.definitions;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable in-memory repository for storing and looking up {@link ActionDefinition} instances.
 */
public class ActionDefinitionsRepository implements ActionDefinitions {
    private final Map<String, ActionDefinition> definitions;

    /**
     * Constructs a repository with a map of action definitions keyed by ID.
     *
     * @param definitions the map of action definition ID to definition, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public ActionDefinitionsRepository(Map<String, ActionDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    /**
     * Constructs a repository from a collection of action definitions.
     *
     * @param definitions the collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public ActionDefinitionsRepository(Collection<ActionDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, ActionDefinition> map = new HashMap<>();
        for (ActionDefinition def : definitions) {
            Objects.requireNonNull(def, "ActionDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    @Override
    public ActionDefinition byId(String id) {
        if (id != null && definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("ActionDefinition '" + id + "' not defined");
    }

    @Override
    public Optional<ActionDefinition> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }
}
