package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public record Value<T>(T value, List<String> description) {

    public Value {
        Objects.requireNonNull(description, "description is null");
        description = List.copyOf(description);
    }

    public static <T> Value<T> of(T value, String description) {
        return new Value<>(value, description != null && !description.isBlank() ? List.of(description) : List.of());
    }

    public static <T> Value<T> of(T value) {
        return new Value<>(value, List.of());
    }

    public Value<T> alter(T newValue, String description) {
        List<String> nextDescriptions = new ArrayList<>(this.description);
        if (description != null && !description.isBlank()) {
            nextDescriptions.add(description);
        }
        return new Value<>(newValue, nextDescriptions);
    }

    public List<String> descriptions() {
        return description;
    }

    public <R> Value<R> map(Function<T, R> mapper) {
        Objects.requireNonNull(mapper, "mapper is null");
        return new Value<>(this.value != null ? mapper.apply(this.value) : null, this.description);
    }
}

