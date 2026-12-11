package net.vekn.vtes.effects.definitions;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable in-memory repository for storing and looking up {@link GameActionDefinition}s.
 */
public class GameActionDefinitionsRepository implements GameActionDefinitions {
    private final Map<String, GameActionDefinition> definitions;

    /**
     * Constructs a repository with a map of action definitions.
     *
     * @param definitions the map of action ID to definition
     */
    public GameActionDefinitionsRepository(Map<String, GameActionDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    /**
     * Constructs a repository from a collection of action definitions.
     *
     * @param definitions the collection of definitions
     */
    public GameActionDefinitionsRepository(Collection<GameActionDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, GameActionDefinition> map = new HashMap<>();
        for (GameActionDefinition def : definitions) {
            Objects.requireNonNull(def, "GameActionDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    @Override
    public GameActionDefinition byId(String id) {
        if (definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("GameActionDefinition '" + id + "' not defined");
    }

    @Override
    public Optional<GameActionDefinition> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }

    /**
     * Returns an unmodifiable view of all registered {@link GameActionDefinition}s.
     *
     * @return all registered game action definitions
     */
    public Collection<GameActionDefinition> all() {
        return definitions.values();
    }
}

