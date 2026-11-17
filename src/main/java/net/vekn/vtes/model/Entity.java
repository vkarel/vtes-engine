package net.vekn.vtes.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.utils.StringUtils;

/**
 * Fundamental state entity in the game. All mutable and persistent game state is stored
 * within entities as string attributes indexed by a unique {@link UUID} and typed by {@link EntityType}.
 */
public final class Entity implements AttributeProvider {
    private final UUID id;
    private final EntityType type;
    private final Map<String, String> attributes;

    /**
     * Constructs a new entity with the given identifier, type, and attributes map.
     *
     * @param id         the entity UUID, must not be null
     * @param type       the entity type, must not be null
     * @param attributes the attribute map, or null for an empty map
     */
    @JsonCreator
    protected Entity(
            @JsonProperty("id") UUID id,
            @JsonProperty("type") EntityType type,
            @JsonProperty("attributes") Map<String, String> attributes) {
        this.id = Objects.requireNonNull(id, "id is null");
        this.type = Objects.requireNonNull(type, "type is null");
        this.attributes = attributes != null ? new HashMap<>(attributes) : new HashMap<>();
    }

    /**
     * Returns the unique identifier of this entity.
     *
     * @return the entity UUID
     */
    @JsonGetter("id")
    public UUID id() {
        return id;
    }

    /**
     * Returns the high-level entity type of this entity.
     *
     * @return the entity type
     */
    @JsonGetter("type")
    public EntityType type() {
        return type;
    }

    /**
     * Returns an unmodifiable view of all key-value attributes stored on this entity.
     *
     * @return map of attributes
     */
    @JsonGetter("attributes")
    public Map<String, String> attributes() {
        return Collections.unmodifiableMap(attributes);
    }

    @Override
    public String get(String attribute) {
        return attributes.get(attribute);
    }

    /**
     * Retrieves the attribute value, or returns the result of {@code defaultValue} if not set.
     *
     * @param attribute the attribute name
     * @param defaultValue supplier producing the fallback value if the attribute is absent
     * @return the attribute value or fallback
     */
    public String getOrElse(String attribute, Supplier<String> defaultValue) {
        return attributes.getOrDefault(attribute, defaultValue.get());
    }

    /**
     * Sets or clears an attribute on this entity. If {@code value} is {@code null}, the attribute is removed.
     *
     * @param attribute the attribute name
     * @param value the string value to set, or {@code null} to remove
     */
    public void set(String attribute, String value) {
        if (value == null) {
            attributes.remove(attribute);
        } else {
            attributes.put(attribute, value);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Entity entity)) {
            return false;
        }
        return Objects.equals(id, entity.id)
                && type == entity.type
                && Objects.equals(attributes, entity.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, attributes);
    }

    @Override
    public String toString() {
        return String.format("Entity{id=%s, type=%s, attributes=%s}", id, type, StringUtils.mapToString(attributes));
    }

    /**
     * Creates a new builder for constructing an {@link Entity}.
     *
     * @return a new entity builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for creating {@link Entity} instances.
     */
    public static final class Builder {
        private UUID id;
        private EntityType type;
        private Map<String, String> attributes = new HashMap<>();

        /**
         * Constructs a new builder for {@link Entity}.
         */
        public Builder() {
        }

        /**
         * Sets the UUID of the entity. If omitted, a random UUID is generated on {@link #build()}.
         *
         * @param id the entity UUID
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the entity type.
         *
         * @param type the entity type
         * @return this builder
         */
        public Builder type(EntityType type) {
            this.type = type;
            return this;
        }

        /**
         * Copies all entries from the specified attributes map into this builder.
         *
         * @param attributes map of attributes to copy
         * @return this builder
         */
        public Builder attributes(Map<String, String> attributes) {
            this.attributes.putAll(attributes);
            return this;
        }

        /**
         * Sets a single attribute on the entity, converting the value via {@link Object#toString()}.
         *
         * @param attribute the attribute name
         * @param value the attribute value
         * @return this builder
         */
        public Builder attribute(String attribute, Object value) {
            attributes.put(attribute, value.toString());
            return this;
        }

        /**
         * Builds and returns a new {@link Entity}.
         *
         * @return a new entity
         * @throws IllegalStateException if {@code type} was not set
         */
        public Entity build() {
            if (id == null)
                id = UUID.randomUUID();
            if (type == null)
                throw new IllegalStateException("type is null");
            return new Entity(id, type, attributes);
        }
    }
}
