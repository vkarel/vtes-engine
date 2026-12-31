package net.vekn.vtes.utils;

import java.util.*;
import java.util.function.Function;

/**
 * Immutable in-memory base repository for storing and looking up static definitions by string ID.
 *
 * @param <T> definition type stored by this repository
 */
public abstract class DefinitionRepository<T> {
    private final Map<String, T> definitions;
    private final String typeName;

    /**
     * Constructs a repository backed by an immutable copy of {@code definitions}.
     *
     * @param definitions map of definition ID to definition, must not be null
     * @param typeName    human-readable definition type name used in error messages, must not be null
     * @throws NullPointerException if {@code definitions} or {@code typeName} is null
     */
    protected DefinitionRepository(Map<String, T> definitions, String typeName) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
        this.typeName = Objects.requireNonNull(typeName, "TypeName is null");
    }

    /**
     * Constructs a repository from a collection of definitions keyed via {@code idExtractor}.
     *
     * @param definitions collection of definitions, must not be null
     * @param idExtractor function extracting each definition's non-null ID, must not be null
     * @param typeName    human-readable definition type name used in error messages, must not be null
     * @throws NullPointerException if {@code definitions}, {@code idExtractor}, {@code typeName},
     *                              or any element is null
     */
    protected DefinitionRepository(
            Collection<T> definitions,
            Function<T, String> idExtractor,
            String typeName) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Objects.requireNonNull(idExtractor, "IdExtractor is null");
        this.typeName = Objects.requireNonNull(typeName, "TypeName is null");
        Map<String, T> map = new HashMap<>();
        for (T def : definitions) {
            Objects.requireNonNull(def, typeName + " is null");
            map.put(idExtractor.apply(def), def);
        }
        this.definitions = Map.copyOf(map);
    }

    /**
     * Looks up a definition by its identifier, throwing {@link NoSuchElementException} when absent
     * or {@code id} is {@code null}.
     *
     * @param id definition identifier
     * @return the matching definition
     * @throws NoSuchElementException if no definition with {@code id} exists
     */
    public T byId(String id) {
        if (id != null && definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException(typeName + " '" + id + "' not defined");
    }

    /**
     * Looks up a definition by its identifier.
     *
     * @param id definition identifier, may be {@code null}
     * @return optional containing the definition if present, or empty otherwise
     */
    public Optional<T> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }

    /**
     * Returns an unmodifiable view of all registered definitions.
     *
     * @return all registered definitions
     */
    public Collection<T> all() {
        return definitions.values();
    }
}
