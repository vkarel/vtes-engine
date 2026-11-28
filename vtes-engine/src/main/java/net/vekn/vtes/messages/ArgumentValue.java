package net.vekn.vtes.messages;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Polymorphic typed argument answer submitted inside {@link ProvideGameActionArgument}, converting
 * cleanly into canonical {@code Entity} attribute strings via {@link #toCanonicalString()}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ArgumentValue.NumberValue.class, name = "NUMBER"),
        @JsonSubTypes.Type(value = ArgumentValue.EntitiesValue.class, name = "ENTITIES"),
        @JsonSubTypes.Type(value = ArgumentValue.AllocationValue.class, name = "ALLOCATION"),
        @JsonSubTypes.Type(value = ArgumentValue.OptionsValue.class, name = "OPTIONS")
})
public sealed interface ArgumentValue
        permits ArgumentValue.NumberValue,
                ArgumentValue.EntitiesValue,
                ArgumentValue.AllocationValue,
                ArgumentValue.OptionsValue {

    /**
     * Converts this structured client response into the canonical string stored on {@code GameActionView}.
     *
     * @return canonical serialized string value
     */
    String toCanonicalString();

    /**
     * Integer scalar answer responding to a {@code NUMBER_RANGE} prompt.
     *
     * @param value chosen integer value
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record NumberValue(int value) implements ArgumentValue {

        @Override
        public String toCanonicalString() {
            return Integer.toString(value);
        }
    }

    /**
     * Entity UUID list answer responding to an {@code ENTITY_CHOICE} prompt (player, minion, or permanent).
     *
     * @param entityIds ordered list of selected entity UUIDs, must not be null
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record EntitiesValue(List<UUID> entityIds) implements ArgumentValue {

        /**
         * Validates non-null entity ID list and defensively copies elements.
         */
        public EntitiesValue {
            Objects.requireNonNull(entityIds, "entityIds is null");
            entityIds = List.copyOf(entityIds);
        }

        @Override
        public String toCanonicalString() {
            return entityIds.stream().map(UUID::toString).collect(Collectors.joining(","));
        }
    }

    /**
     * Allocation map answer responding to an {@code ALLOCATION} prompt.
     *
     * @param allocations ordered map of target entity UUIDs to positive integer allocations, must not be null
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record AllocationValue(Map<UUID, Integer> allocations) implements ArgumentValue {

        /**
         * Validates non-null allocation map entries and defensively copies in insertion order.
         */
        public AllocationValue {
            Objects.requireNonNull(allocations, "allocations is null");
            Map<UUID, Integer> copy = new LinkedHashMap<>();
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                UUID key = Objects.requireNonNull(entry.getKey(), "allocation target UUID is null");
                Integer amount = Objects.requireNonNull(entry.getValue(), "allocation amount is null");
                copy.put(key, amount);
            }
            allocations = Collections.unmodifiableMap(copy);
        }

        @Override
        public String toCanonicalString() {
            return allocations.entrySet().stream()
                    .map(entry -> entry.getKey() + "=" + entry.getValue())
                    .collect(Collectors.joining(","));
        }
    }

    /**
     * Discrete option selection answer responding to an {@code OPTION_CHOICE} prompt (such as a clan).
     *
     * @param values ordered list of selected option values, must not be null
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record OptionsValue(List<String> values) implements ArgumentValue {

        /**
         * Validates non-null, non-blank option strings and defensively copies them.
         */
        public OptionsValue {
            Objects.requireNonNull(values, "values is null");
            for (String v : values) {
                Objects.requireNonNull(v, "option value is null");
                if (v.isBlank()) {
                    throw new IllegalArgumentException("option value must not be blank");
                }
            }
            values = values.stream().map(String::trim).toList();
        }

        @Override
        public String toCanonicalString() {
            return String.join(",", values);
        }
    }
}
