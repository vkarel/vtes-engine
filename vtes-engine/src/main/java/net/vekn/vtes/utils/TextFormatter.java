package net.vekn.vtes.utils;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;

/**
 * Text formatting utility specialized for game {@link Entity} state evaluation.
 *
 * <p>Supports placeholders in the format {@code ${variable}} or dot-notation paths such as
 * {@code ${player.name}} or {@code ${action.actingPlayer.name}}. Placeholders can be escaped
 * with a leading backslash, e.g. {@code \${variable}}, rendering as literal {@code ${variable}}.</p>
 *
 * <p>For each property path:</p>
 * <ul>
 *   <li>Intermediate path segments are treated as entity link attributes (holding a {@link UUID} string)
 *       and resolved to the target {@link Entity} using the configured link resolver.</li>
 *   <li>Leaf segments are evaluated in order:
 *     <ol>
 *       <li>Special formatting functions registered for the target entity's {@link EntityType}
 *           (falling back to global special formatting functions).</li>
 *       <li>Direct entity attribute lookup via {@link Entity#get(String)}.</li>
 *       <li>If both are absent or return empty strings, the configured fallback is used.</li>
 *     </ol>
 *   </li>
 * </ul>
 */
public class TextFormatter {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("(\\\\)?\\$\\{([^}]+)\\}");
    private static final Pattern DOT_PATTERN = Pattern.compile("\\.");
    private static final String DEFAULT_FALLBACK = "";

    private final Map<EntityType, Map<String, Function<Entity, String>>> typeSpecialFunctions;
    private final Map<String, Function<Entity, String>> globalSpecialFunctions;
    private final Function<UUID, Entity> linkResolver;
    private final Function<String, String> fallbackFunction;
    private final String fallbackValue;

    private TextFormatter(Builder builder) {
        EnumMap<EntityType, Map<String, Function<Entity, String>>> typeMap = new EnumMap<>(EntityType.class);
        builder.typeSpecialFunctions.forEach((type, map) -> typeMap.put(type, Map.copyOf(map)));
        this.typeSpecialFunctions = Collections.unmodifiableMap(typeMap);
        this.globalSpecialFunctions = Map.copyOf(builder.globalSpecialFunctions);
        this.linkResolver = builder.linkResolver;
        this.fallbackValue = builder.fallbackValue;
        this.fallbackFunction = builder.fallbackFunction != null
                ? builder.fallbackFunction
                : varName -> builder.fallbackValue;
    }

    /**
     * Creates a new fluent builder for constructing a {@link TextFormatter}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Resolves an entity link by its unique identifier.
     *
     * @param id the entity UUID
     * @return the resolved entity, or {@code null} if not found or resolver is not configured
     */
    public Entity resolveLink(UUID id) {
        if (id == null || linkResolver == null) {
            return null;
        }
        return linkResolver.apply(id);
    }

    /**
     * Resolves an entity link by its unique identifier. Alias for {@link #resolveLink(UUID)}.
     *
     * @param id the entity UUID
     * @return the resolved entity, or {@code null} if not found or resolver is not configured
     */
    public Entity resolve(UUID id) {
        return resolveLink(id);
    }

    /**
     * Formats the given template string with no root entity.
     * All unescaped placeholders will resolve to the fallback value.
     *
     * @param template the template string containing {@code ${variable}} placeholders
     * @return the formatted string, or an empty string if template is {@code null}
     */
    public String format(String template) {
        return format(template, (Entity) null);
    }

    /**
     * Formats the given template string starting from the entity identified by {@code entityId}.
     *
     * @param template the template string containing {@code ${variable}} placeholders
     * @param entityId the UUID of the root entity
     * @return the formatted string, or an empty string if template is {@code null}
     */
    public String format(String template, UUID entityId) {
        Entity entity = entityId != null ? resolveLink(entityId) : null;
        return format(template, entity);
    }

    /**
     * Formats the given template string evaluated against the provided root entity.
     *
     * @param template the template string containing {@code ${variable}} placeholders
     * @param entity the root entity to evaluate placeholders against, may be null
     * @return the formatted string, or an empty string if template is {@code null}
     */
    public String format(String template, Entity entity) {
        if (template == null || template.isEmpty()) {
            return "";
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            boolean isEscaped = matcher.group(1) != null;
            String rawPlaceholder = matcher.group(2);
            String placeholder = rawPlaceholder.trim();

            if (isEscaped) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement("${" + rawPlaceholder + "}"));
            } else {
                String replacement = evaluatePath(entity, placeholder);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Returns the default static fallback value used when variables cannot be resolved.
     *
     * @return the fallback value string
     */
    public String fallback() {
        return fallbackValue;
    }

    /**
     * Checks whether a special formatting function is registered for the specified entity type and variable.
     *
     * @param type the entity type
     * @param variable the variable name
     * @return {@code true} if registered; {@code false} otherwise
     */
    public boolean hasSpecial(EntityType type, String variable) {
        Map<String, Function<Entity, String>> map = typeSpecialFunctions.get(type);
        return map != null && map.containsKey(variable);
    }

    /**
     * Checks whether a global special formatting function is registered for the specified variable.
     *
     * @param variable the variable name
     * @return {@code true} if registered globally; {@code false} otherwise
     */
    public boolean hasSpecial(String variable) {
        return globalSpecialFunctions.containsKey(variable);
    }

    private String evaluatePath(Entity root, String fullPath) {
        if (root == null || fullPath.isEmpty()) {
            return resolveFallback(fullPath);
        }

        String[] segments = DOT_PATTERN.split(fullPath);
        Entity current = root;

        for (int i = 0; i < segments.length - 1; i++) {
            String segment = segments[i].trim();
            current = resolveNextEntity(current, segment);
            if (current == null) {
                return resolveFallback(fullPath);
            }
        }

        String leaf = segments[segments.length - 1].trim();
        return evaluateLeaf(current, leaf, fullPath);
    }

    private Entity resolveNextEntity(Entity current, String segment) {
        // First check special function on intermediate segment
        Function<Entity, String> specialFn = findSpecialFunction(current.type(), segment);
        String linkStr = null;
        if (specialFn != null) {
            linkStr = specialFn.apply(current);
        }
        // Fall back to direct entity attribute lookup
        if (linkStr == null || linkStr.isEmpty()) {
            linkStr = current.get(segment);
        }
        if (linkStr == null || linkStr.isEmpty()) {
            return null;
        }
        return Conversions.optionalId(linkStr)
                .map(this::resolveLink)
                .orElse(null);
    }

    private String evaluateLeaf(Entity entity, String property, String fullPath) {
        // 1. Look through special formatting functions for variable -> (Entity -> String)
        Function<Entity, String> specialFn = findSpecialFunction(entity.type(), property);
        if (specialFn != null) {
            String result = specialFn.apply(entity);
            if (result != null && !result.isEmpty()) {
                return result;
            }
        }

        // 2. Take Entity.get(variable)
        String attrValue = entity.get(property);
        if (attrValue != null && !attrValue.isEmpty()) {
            return attrValue;
        }

        // 3. Fallback
        return resolveFallback(fullPath);
    }

    private Function<Entity, String> findSpecialFunction(EntityType type, String variable) {
        if (type != null) {
            Map<String, Function<Entity, String>> typeMap = typeSpecialFunctions.get(type);
            if (typeMap != null && typeMap.containsKey(variable)) {
                return typeMap.get(variable);
            }
        }
        return globalSpecialFunctions.get(variable);
    }

    private String resolveFallback(String variableName) {
        String fallback = fallbackFunction.apply(variableName);
        return fallback != null ? fallback : DEFAULT_FALLBACK;
    }

    /**
     * Fluent builder for {@link TextFormatter}.
     */
    public static class Builder {
        private final Map<EntityType, Map<String, Function<Entity, String>>> typeSpecialFunctions = new EnumMap<>(EntityType.class);
        private final Map<String, Function<Entity, String>> globalSpecialFunctions = new HashMap<>();
        private Function<UUID, Entity> linkResolver;
        private String fallbackValue = DEFAULT_FALLBACK;
        private Function<String, String> fallbackFunction;

        /**
         * Constructs a new builder with default settings.
         */
        public Builder() {
        }

        /**
         * Registers a special formatting function for a specific {@link EntityType} and variable name.
         *
         * @param type the entity type, must not be null
         * @param variable the variable name, must not be null
         * @param function the formatting function mapping entity to string, must not be null
         * @return this builder instance
         */
        public Builder special(EntityType type, String variable, Function<Entity, String> function) {
            Objects.requireNonNull(type, "EntityType is null");
            Objects.requireNonNull(variable, "Variable is null");
            Objects.requireNonNull(function, "Function is null");
            typeSpecialFunctions.computeIfAbsent(type, k -> new HashMap<>()).put(variable.trim(), function);
            return this;
        }

        /**
         * Registers a global special formatting function for a variable name across all entity types.
         *
         * @param variable the variable name, must not be null
         * @param function the formatting function mapping entity to string, must not be null
         * @return this builder instance
         */
        public Builder special(String variable, Function<Entity, String> function) {
            Objects.requireNonNull(variable, "Variable is null");
            Objects.requireNonNull(function, "Function is null");
            globalSpecialFunctions.put(variable.trim(), function);
            return this;
        }

        /**
         * Sets the link resolver function for converting a {@link UUID} to its corresponding {@link Entity}.
         *
         * @param linkResolver the resolver function, must not be null
         * @return this builder instance
         */
        public Builder linkResolver(Function<UUID, Entity> linkResolver) {
            this.linkResolver = Objects.requireNonNull(linkResolver, "Link resolver is null");
            return this;
        }

        /**
         * Sets the link resolver backed by a map of entities.
         *
         * @param entities the map of entities by UUID, must not be null
         * @return this builder instance
         */
        public Builder linkResolver(Map<UUID, Entity> entities) {
            Objects.requireNonNull(entities, "Entities map is null");
            return linkResolver(entities::get);
        }

        /**
         * Sets the link resolver backed by a {@link Game} instance.
         *
         * @param game the game instance, must not be null
         * @return this builder instance
         */
        public Builder linkResolver(Game game) {
            Objects.requireNonNull(game, "Game is null");
            return linkResolver(id -> {
                try {
                    return game.getEntity(id);
                } catch (Exception e) {
                    return null;
                }
            });
        }

        /**
         * Sets a constant fallback value to use when a variable is unregistered or evaluates to empty.
         *
         * @param fallback the fallback value, must not be null
         * @return this builder instance
         */
        public Builder fallback(String fallback) {
            this.fallbackValue = Objects.requireNonNull(fallback, "Fallback value is null");
            this.fallbackFunction = null;
            return this;
        }

        /**
         * Sets a dynamic fallback function to compute values for unresolved variables.
         *
         * @param fallbackFunction the fallback function receiving the variable name, must not be null
         * @return this builder instance
         */
        public Builder fallback(Function<String, String> fallbackFunction) {
            this.fallbackFunction = Objects.requireNonNull(fallbackFunction, "Fallback function is null");
            return this;
        }

        /**
         * Builds a new {@link TextFormatter} with the configured settings.
         *
         * @return a new {@link TextFormatter} instance
         */
        public TextFormatter build() {
            return new TextFormatter(this);
        }
    }
}
