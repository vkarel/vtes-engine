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

public final class Entity implements AttributeProvider {
    private final UUID id;
    private final EntityType type;
    private final Map<String, String> attributes;

    @JsonCreator
    protected Entity(
            @JsonProperty("id") UUID id,
            @JsonProperty("type") EntityType type,
            @JsonProperty("attributes") Map<String, String> attributes) {
        this.id = Objects.requireNonNull(id, "id is null");
        this.type = Objects.requireNonNull(type, "type is null");
        this.attributes = attributes != null ? new HashMap<>(attributes) : new HashMap<>();
    }

    @JsonGetter("id")
    public UUID id() {
        return id;
    }

    @JsonGetter("type")
    public EntityType type() {
        return type;
    }

    @JsonGetter("attributes")
    public Map<String, String> attributes() {
        return Collections.unmodifiableMap(attributes);
    }

    @Override
    public String get(String attribute) {
        return attributes.get(attribute);
    }

    public String getOrElse(String attribute, Supplier<String> defaultValue) {
        return attributes.getOrDefault(attribute, defaultValue.get());
    }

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

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID id;
        private EntityType type;
        private Map<String, String> attributes = new HashMap<>();

        public Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder type(EntityType type) {
            this.type = type;
            return this;
        }

        public Builder attributes(Map<String, String> attributes) {
            this.attributes.putAll(attributes);
            return this;
        }

        public Builder attribute(String attribute, Object value) {
            attributes.put(attribute, value.toString());
            return this;
        }

        public Entity build() {
            if (id == null)
                id = UUID.randomUUID();
            if (type == null)
                throw new IllegalStateException("type is null");
            return new Entity(id, type, attributes);
        }
    }
}
