package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Immutable container for an evaluated attribute value along with an audit trail
 * of descriptions detailing each modifier applied.
 *
 * @param <T>         the type of the contained value
 * @param value       the evaluated value
 * @param description list of audit trail descriptions
 */
public record Value<T>(T value, List<String> description) {

    /**
     * Constructs a new value container, defensively copying the descriptions list.
     */
    public Value {
        Objects.requireNonNull(description, "description is null");
        description = List.copyOf(description);
    }

    /**
     * Creates a new value container with a single initial description.
     *
     * @param <T>         the value type
     * @param value       the initial value
     * @param description initial description explaining the base value
     * @return a new value container
     */
    public static <T> Value<T> of(T value, String description) {
        return new Value<>(value, description != null && !description.isBlank() ? List.of(description) : List.of());
    }

    /**
     * Creates a new value container with no description.
     *
     * @param <T>   the value type
     * @param value the initial value
     * @return a new value container
     */
    public static <T> Value<T> of(T value) {
        return new Value<>(value, List.of());
    }

    /**
     * Returns a new value container with an altered value and an appended description.
     *
     * @param newValue    the updated value
     * @param description the description explaining the modification
     * @return a new value container
     */
    public Value<T> alter(T newValue, String description) {
        List<String> nextDescriptions = new ArrayList<>(this.description);
        if (description != null && !description.isBlank()) {
            nextDescriptions.add(description);
        }
        return new Value<>(newValue, nextDescriptions);
    }

    /**
     * Returns the unmodifiable list of audit trail descriptions.
     *
     * @return list of modifier descriptions
     */
    public List<String> descriptions() {
        return description;
    }

    /**
     * Maps the contained value to a new type using the provided mapping function,
     * preserving all modifier descriptions.
     *
     * @param <R>    the target type
     * @param mapper the function to transform the value
     * @return a new value container with the mapped value
     * @throws NullPointerException if {@code mapper} is null
     */
    public <R> Value<R> map(Function<T, R> mapper) {
        Objects.requireNonNull(mapper, "mapper is null");
        return new Value<>(this.value != null ? mapper.apply(this.value) : null, this.description);
    }
}
