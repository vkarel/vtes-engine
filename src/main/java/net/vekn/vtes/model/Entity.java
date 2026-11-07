package net.vekn.vtes.model;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.utils.StringUtils;

public final class Entity implements AttributeProvider {
    private final UUID id;
    private final EntityType type;
    private final Map<String, String> attributes;

    protected Entity(UUID id, EntityType type, Map<String, String> attributes) {
        this.id = id;
        this.type = type;
        this.attributes = attributes;
    }

    public UUID id() {
        return id;
    }

    public EntityType type() {
        return type;
    }

    @Override
    public String get(String attribute) {
        return attributes.get(attribute);
    }

    public String getOrElse(String attribute, Supplier<String> defaultValue) {
        return attributes.getOrDefault(attribute, defaultValue.get());
    }

    public void set(String attribute, String value) {
        attributes.put(attribute, value);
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
