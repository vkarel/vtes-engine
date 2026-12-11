package net.vekn.vtes.effects.definitions;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable in-memory repository for storing and looking up {@link ActionEffectDefinition}
 * instances.
 */
public class ActionEffectDefinitionsRepository implements ActionEffectDefinitions {
    private final Map<String, ActionEffectDefinition> definitions;

    /**
     * Constructs a repository with a map of action effect definitions keyed by ID.
     *
     * @param definitions the map of action effect definition ID to definition, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public ActionEffectDefinitionsRepository(Map<String, ActionEffectDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    /**
     * Constructs a repository from a collection of action effect definitions.
     *
     * @param definitions the collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public ActionEffectDefinitionsRepository(Collection<ActionEffectDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, ActionEffectDefinition> map = new HashMap<>();
        for (ActionEffectDefinition def : definitions) {
            Objects.requireNonNull(def, "ActionEffectDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    @Override
    public ActionEffectDefinition byId(String id) {
        if (id != null && definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("ActionEffectDefinition '" + id + "' not defined");
    }

    @Override
    public Optional<ActionEffectDefinition> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }
}
