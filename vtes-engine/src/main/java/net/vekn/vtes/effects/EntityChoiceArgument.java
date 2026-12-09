package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Function;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;

/**
 * Unified {@link GameActionArgument} for selecting one or more game entities (players, minions,
 * or permanents/cards) from a server-evaluated set of legal entity UUIDs.
 */
public final class EntityChoiceArgument implements GameActionArgument {

    private final String name;
    private final List<EntityType> entityTypes;
    private final List<Region> regions;
    private final Function<GameActionView, List<UUID>> candidatesSupplier;
    private final int minSelections;
    private final int maxSelections;
    private final Function<GameActionView, Integer> minSelectionsSupplier;
    private final Function<GameActionView, Integer> maxSelectionsSupplier;
    private final Function<GameActionView, UUID> promptedPlayerSupplier;
    private final BiPredicate<GameActionView, List<UUID>> extraValidator;

    private EntityChoiceArgument(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "Argument name is null");
        Objects.requireNonNull(builder.entityTypes, "entityTypes is null");
        this.entityTypes = List.copyOf(builder.entityTypes);
        if (this.entityTypes.isEmpty()) {
            throw new IllegalArgumentException("entityTypes must not be empty");
        }
        this.regions = builder.regions != null ? List.copyOf(builder.regions) : null;
        this.candidatesSupplier = Objects.requireNonNull(builder.candidatesSupplier, "candidatesSupplier is null");
        if (builder.minSelections < 0 || builder.maxSelections < builder.minSelections) {
            throw new IllegalArgumentException("Invalid selection cardinality bounds");
        }
        this.minSelections = builder.minSelections;
        this.maxSelections = builder.maxSelections;
        this.minSelectionsSupplier = builder.minSelectionsSupplier;
        this.maxSelectionsSupplier = builder.maxSelectionsSupplier;
        this.promptedPlayerSupplier = builder.promptedPlayerSupplier;
        this.extraValidator = builder.extraValidator;
    }

    /**
     * Creates a new fluent builder for an {@link EntityChoiceArgument}.
     *
     * @param name target attribute/argument name, must not be null
     * @return a new builder
     */
    public static Builder builder(String name) {
        return new Builder(name);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public void evaluate(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        ArgumentPromptSpec.EntityChoiceSpec spec = computeSpec(actionView);
        UUID promptedPlayer = promptedPlayerSupplier != null ? promptedPlayerSupplier.apply(actionView) : null;
        actionView.setArgumentPrompt(spec, promptedPlayer);
    }

    @Override
    public boolean validate(GameActionView actionView, ArgumentValue value) {
        if (!(value instanceof ArgumentValue.EntitiesValue(List<UUID> entityIds))) {
            return false;
        }
        return validateEntityIds(actionView, entityIds);
    }

    @Override
    public boolean isValid(GameActionView actionView, String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return validateEntityIds(actionView, List.of());
        }
        String[] parts = trimmed.split(",");
        List<UUID> parsed = new ArrayList<>(parts.length);
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) {
                return false;
            }
            try {
                parsed.add(UUID.fromString(token));
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return validateEntityIds(actionView, parsed);
    }

    private boolean validateEntityIds(GameActionView actionView, List<UUID> chosenIds) {
        if (actionView == null || chosenIds == null) {
            return false;
        }
        Set<UUID> unique = new LinkedHashSet<>(chosenIds);
        if (unique.size() != chosenIds.size()) {
            return false;
        }
        ArgumentPromptSpec.EntityChoiceSpec spec = computeSpec(actionView);

        int count = chosenIds.size();
        if (count < spec.minSelections() || count > spec.maxSelections()) {
            return false;
        }
        Set<UUID> allowed = Set.copyOf(spec.candidateIds());
        for (UUID chosenId : chosenIds) {
            if (!allowed.contains(chosenId)) {
                return false;
            }
        }
        return extraValidator == null || extraValidator.test(actionView, chosenIds);
    }

    private ArgumentPromptSpec.EntityChoiceSpec computeSpec(GameActionView actionView) {
        List<UUID> raw = candidatesSupplier.apply(actionView);
        List<UUID> deduplicated = raw != null
                ? List.copyOf(new LinkedHashSet<>(raw))
                : List.of();
        if ((net.vekn.vtes.views.Attributes.TARGET_MINION.equals(name)
                || net.vekn.vtes.views.Attributes.TARGET_MINION_2.equals(name))
                && !deduplicated.isEmpty()) {
            deduplicated = deduplicated.stream()
                    .filter(id -> actionView.game().views()
                            .filter(v -> id.equals(v.id()))
                            .findFirst()
                            .map(v -> !net.vekn.vtes.cards.CardRequirements.isBlockedByTargetingImmunity(actionView, v))
                            .orElse(true))
                    .toList();
        }
        int effectiveMin = minSelections;
        if (minSelectionsSupplier != null) {
            Integer dynamicMin = minSelectionsSupplier.apply(actionView);
            if (dynamicMin != null) {
                effectiveMin = Math.max(0, dynamicMin);
            }
        }
        int effectiveMax = Math.max(effectiveMin, maxSelections);
        if (maxSelectionsSupplier != null) {
            Integer dynamicMax = maxSelectionsSupplier.apply(actionView);
            if (dynamicMax != null) {
                effectiveMax = Math.max(effectiveMin, dynamicMax);
            }
        }
        return new ArgumentPromptSpec.EntityChoiceSpec(
                entityTypes, regions, deduplicated, effectiveMin, effectiveMax);
    }

    /**
     * Fluent builder for {@link EntityChoiceArgument}.
     */
    public static final class Builder {
        private final String name;
        private List<EntityType> entityTypes = List.of();
        private List<Region> regions;
        private Function<GameActionView, List<UUID>> candidatesSupplier;
        private int minSelections = 1;
        private int maxSelections = 1;
        private Function<GameActionView, Integer> minSelectionsSupplier;
        private Function<GameActionView, Integer> maxSelectionsSupplier;
        private Function<GameActionView, UUID> promptedPlayerSupplier;
        private BiPredicate<GameActionView, List<UUID>> extraValidator;

        private Builder(String name) {
            this.name = Objects.requireNonNull(name, "Argument name is null");
        }

        /**
         * Configures the expected entity types represented by this choice (e.g., {@code PLAYER},
         * {@code MINION}, {@code CARD}).
         *
         * @param types non-empty entity types
         * @return this builder
         */
        public Builder entityTypes(EntityType... types) {
            Objects.requireNonNull(types, "types is null");
            this.entityTypes = Arrays.asList(types);
            return this;
        }

        /**
         * Configures the expected entity types as a list.
         *
         * @param types non-empty list of entity types
         * @return this builder
         */
        public Builder entityTypes(List<EntityType> types) {
            this.entityTypes = Objects.requireNonNull(types, "types is null");
            return this;
        }

        /**
         * Configures optional expected regions for candidate entities (e.g., {@code TORPOR}, {@code READY}).
         *
         * @param regions optional region filter hints
         * @return this builder
         */
        public Builder regions(Region... regions) {
            Objects.requireNonNull(regions, "regions is null");
            this.regions = Arrays.asList(regions);
            return this;
        }

        /**
         * Configures the supplier computing legal candidate entity UUIDs from {@link GameActionView}.
         *
         * @param candidatesSupplier candidate UUID supplier
         * @return this builder
         */
        public Builder candidates(Function<GameActionView, List<UUID>> candidatesSupplier) {
            this.candidatesSupplier = Objects.requireNonNull(candidatesSupplier, "candidatesSupplier is null");
            return this;
        }

        /**
         * Configures minimum and maximum distinct entity selections (defaults to {@code 1..1}).
         *
         * @param min minimum distinct selections
         * @param max maximum distinct selections
         * @return this builder
         */
        public Builder selections(int min, int max) {
            if (min < 0 || max < min) {
                throw new IllegalArgumentException("Invalid selection bounds: " + min + ".." + max);
            }
            this.minSelections = min;
            this.maxSelections = max;
            return this;
        }

        /**
         * Configures a dynamic supplier computing the minimum distinct entity selections from the
         * live {@link GameActionView} (clamped to at least {@code 0}).
         *
         * @param supplier dynamic minimum selection supplier, must not be null
         * @return this builder
         */
        public Builder minSelections(Function<GameActionView, Integer> supplier) {
            this.minSelectionsSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Configures a dynamic supplier computing the maximum distinct entity selections from the
         * live {@link GameActionView} (clamped to at least {@code minSelections}).
         *
         * @param supplier dynamic maximum selection supplier, must not be null
         * @return this builder
         */
        public Builder maxSelections(Function<GameActionView, Integer> supplier) {
            this.maxSelectionsSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Overrides which player should answer the prompt instead of the action controller.
         *
         * @param supplier supplier returning the prompted player's entity UUID
         * @return this builder
         */
        public Builder promptedPlayer(Function<GameActionView, UUID> supplier) {
            this.promptedPlayerSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Adds a secondary validator applied after candidate membership checks pass.
         *
         * @param validator secondary selection validator
         * @return this builder
         */
        public Builder validator(BiPredicate<GameActionView, List<UUID>> validator) {
            this.extraValidator = Objects.requireNonNull(validator, "validator is null");
            return this;
        }

        /**
         * Builds the immutable {@link EntityChoiceArgument}.
         *
         * @return configured argument instance
         */
        public EntityChoiceArgument build() {
            return new EntityChoiceArgument(this);
        }
    }
}
