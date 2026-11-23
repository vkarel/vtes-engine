package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;

import net.vekn.vtes.views.Value;

/**
 * Client-facing evaluated attribute carrying the current resolved value
 * and an ordered list of explanations describing every applied modifier.
 *
 * @param value        evaluated string value (nullable if attribute has no value)
 * @param explanations ordered audit-trail explanations (never null)
 */
public record ClientValue(String value, List<String> explanations) {

    /**
     * Constructs a new {@link ClientValue}, defensively copying explanations as an immutable list.
     */
    public ClientValue {
        explanations = explanations != null ? List.copyOf(explanations) : List.of();
    }

    /**
     * Converts a view {@link Value} into a {@link ClientValue}.
     *
     * @param source evaluated view value, must not be null
     * @return immutable client value DTO
     * @throws NullPointerException if {@code source} is null
     */
    public static ClientValue from(Value<String> source) {
        Objects.requireNonNull(source, "source is null");
        return new ClientValue(source.value(), source.descriptions());
    }
}
