package net.vekn.vtes.effects.arguments;

import net.vekn.vtes.effects.standard.StandardGameActions;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;

/**
 * {@link GameActionArgument} implementation that evaluates point allocation rules across candidate
 * player or minion entities (e.g., Kine Resources Contested, Parity Shift, Amici Noctis) and
 * validates client-submitted allocation maps against those rules.
 */
public final class AllocationArgument implements GameActionArgument {

    private final String name;
    private final String description;
    private final List<EntityType> targetEntityTypes;
    private final Function<GameActionView, List<UUID>> candidatesSupplier;
    private final ToIntFunction<GameActionView> minTotalSupplier;
    private final ToIntFunction<GameActionView> maxTotalSupplier;
    private final int minTargets;
    private final Integer maxTargets;
    private final int minPerTarget;
    private final Integer maxPerTarget;
    private final Function<GameActionView, Map<UUID, Integer>> perTargetMaxSupplier;
    private final String unit;
    private final Function<GameActionView, UUID> promptedPlayerSupplier;
    private final BiPredicate<GameActionView, Map<UUID, Integer>> extraValidator;

    private AllocationArgument(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "Argument name is null");
        this.description = builder.description;
        Objects.requireNonNull(builder.targetEntityTypes, "targetEntityTypes is null");
        this.targetEntityTypes = List.copyOf(builder.targetEntityTypes);
        if (this.targetEntityTypes.isEmpty()) {
            throw new IllegalArgumentException("targetEntityTypes must not be empty");
        }
        this.candidatesSupplier = Objects.requireNonNull(builder.candidatesSupplier, "candidatesSupplier is null");
        this.minTotalSupplier = Objects.requireNonNull(builder.minTotalSupplier, "minTotalSupplier is null");
        this.maxTotalSupplier = Objects.requireNonNull(builder.maxTotalSupplier, "maxTotalSupplier is null");
        if (builder.minTargets < 0) {
            throw new IllegalArgumentException("minTargets must be >= 0");
        }
        if (builder.maxTargets != null && builder.maxTargets < builder.minTargets) {
            throw new IllegalArgumentException("maxTargets must be >= minTargets");
        }
        if (builder.minPerTarget < 1) {
            throw new IllegalArgumentException("minPerTarget must be >= 1");
        }
        if (builder.maxPerTarget != null && builder.maxPerTarget < builder.minPerTarget) {
            throw new IllegalArgumentException("maxPerTarget must be >= minPerTarget");
        }
        this.minTargets = builder.minTargets;
        this.maxTargets = builder.maxTargets;
        this.minPerTarget = builder.minPerTarget;
        this.maxPerTarget = builder.maxPerTarget;
        this.perTargetMaxSupplier = builder.perTargetMaxSupplier;
        this.unit = builder.unit;
        this.promptedPlayerSupplier = builder.promptedPlayerSupplier;
        this.extraValidator = builder.extraValidator;
    }

    /**
     * Creates a new fluent builder for an {@link AllocationArgument}.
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
    public String description() {
        if (description != null && !description.isBlank()) {
            return description;
        }
        String resource = (unit != null && !unit.isBlank()) ? unit.trim() : "points";
        if (targetEntityTypes.equals(List.of(EntityType.PLAYER))) {
            return "Allocate " + resource + " among Methuselahs";
        }
        if (targetEntityTypes.contains(EntityType.MINION)) {
            return "Allocate " + resource + " among minions";
        }
        return "Allocate " + resource;
    }

    @Override
    public void evaluate(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        ArgumentPromptSpec.AllocationSpec spec = computeSpec(actionView);
        if (spec == null) {
            actionView.clearArgumentPrompt();
            return;
        }
        UUID promptedPlayer = promptedPlayerSupplier != null ? promptedPlayerSupplier.apply(actionView) : null;
        actionView.setArgumentPrompt(spec, promptedPlayer);
    }

    @Override
    public boolean validate(GameActionView actionView, ArgumentValue value) {
        if (!(value instanceof ArgumentValue.AllocationValue(Map<UUID, Integer> allocations))) {
            return false;
        }
        return validateAllocations(actionView, allocations);
    }

    @Override
    public boolean isValid(GameActionView actionView, String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        Map<UUID, Integer> parsed;
        try {
            parsed = StandardGameActions.parseAllocations(value);
        } catch (IllegalArgumentException e) {
            return false;
        }
        return validateAllocations(actionView, parsed);
    }

    private boolean validateAllocations(GameActionView actionView, Map<UUID, Integer> allocations) {
        if (actionView == null || allocations == null) {
            return false;
        }
        ArgumentPromptSpec.AllocationSpec spec = computeSpec(actionView);
        if (spec == null) {
            return false;
        }

        int targetCount = allocations.size();
        if (targetCount < spec.minTargets()) {
            return false;
        }
        if (spec.maxTargets() != null && targetCount > spec.maxTargets()) {
            return false;
        }

        Set<UUID> allowed = Set.copyOf(spec.candidateIds());
        int sum = 0;
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            UUID targetId = entry.getKey();
            Integer amountObj = entry.getValue();
            if (targetId == null || amountObj == null || !allowed.contains(targetId)) {
                return false;
            }
            int amount = amountObj;
            if (amount < spec.minPerTarget()) {
                return false;
            }
            if (spec.maxPerTarget() != null && amount > spec.maxPerTarget()) {
                return false;
            }
            if (spec.perTargetMax() != null) {
                Integer targetCap = spec.perTargetMax().get(targetId);
                if (targetCap != null && amount > targetCap) {
                    return false;
                }
            }
            sum += amount;
        }

        if (sum < spec.minTotal() || sum > spec.maxTotal()) {
            return false;
        }
        return extraValidator == null || extraValidator.test(actionView, allocations);
    }

    private ArgumentPromptSpec.AllocationSpec computeSpec(GameActionView actionView) {
        List<UUID> raw = candidatesSupplier.apply(actionView);
        List<UUID> deduplicated = raw != null
                ? List.copyOf(new LinkedHashSet<>(raw))
                : List.of();
        int minTotal = minTotalSupplier.applyAsInt(actionView);
        int maxTotal = maxTotalSupplier.applyAsInt(actionView);
        if (minTotal < 0 || maxTotal < minTotal) {
            return null;
        }
        Map<UUID, Integer> caps = perTargetMaxSupplier != null ? perTargetMaxSupplier.apply(actionView) : null;
        Map<UUID, Integer> cleanCaps = (caps != null && !caps.isEmpty()) ? new LinkedHashMap<>(caps) : null;
        return new ArgumentPromptSpec.AllocationSpec(
                targetEntityTypes,
                deduplicated,
                minTotal,
                maxTotal,
                minTargets,
                maxTargets,
                minPerTarget,
                maxPerTarget,
                cleanCaps,
                unit);
    }

    /**
     * Fluent builder for {@link AllocationArgument}.
     */
    public static final class Builder {
        private final String name;
        private String description;
        private List<EntityType> targetEntityTypes = List.of();
        private Function<GameActionView, List<UUID>> candidatesSupplier;
        private ToIntFunction<GameActionView> minTotalSupplier = av -> 0;
        private ToIntFunction<GameActionView> maxTotalSupplier = av -> 0;
        private int minTargets = 1;
        private Integer maxTargets;
        private int minPerTarget = 1;
        private Integer maxPerTarget;
        private Function<GameActionView, Map<UUID, Integer>> perTargetMaxSupplier;
        private String unit;
        private Function<GameActionView, UUID> promptedPlayerSupplier;
        private BiPredicate<GameActionView, Map<UUID, Integer>> extraValidator;

        private Builder(String name) {
            this.name = Objects.requireNonNull(name, "Argument name is null");
        }

        /**
         * Sets an explicit human-readable prompt description shown to the player when allocating.
         *
         * @param description human-readable prompt description
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Configures expected target entity types (e.g., {@code PLAYER} or {@code MINION}).
         *
         * @param types non-empty entity types
         * @return this builder
         */
        public Builder targetEntityTypes(EntityType... types) {
            Objects.requireNonNull(types, "types is null");
            this.targetEntityTypes = Arrays.asList(types);
            return this;
        }

        /**
         * Configures the supplier computing eligible candidate target entity UUIDs.
         *
         * @param candidatesSupplier candidate UUID supplier
         * @return this builder
         */
        public Builder candidates(Function<GameActionView, List<UUID>> candidatesSupplier) {
            this.candidatesSupplier = Objects.requireNonNull(candidatesSupplier, "candidatesSupplier is null");
            return this;
        }

        /**
         * Configures an exact total points requirement ({@code minTotal == maxTotal}).
         *
         * @param exactTotal exact point total
         * @return this builder
         */
        public Builder exactTotal(int exactTotal) {
            return totalRange(av -> exactTotal, av -> exactTotal);
        }

        /**
         * Configures a dynamically evaluated exact total points requirement.
         *
         * @param exactTotalSupplier supplier computing required exact total
         * @return this builder
         */
        public Builder exactTotal(ToIntFunction<GameActionView> exactTotalSupplier) {
            Objects.requireNonNull(exactTotalSupplier, "exactTotalSupplier is null");
            return totalRange(exactTotalSupplier, exactTotalSupplier);
        }

        /**
         * Configures inclusive minimum and maximum total point bounds.
         *
         * @param minTotalSupplier minimum total supplier
         * @param maxTotalSupplier maximum total supplier
         * @return this builder
         */
        public Builder totalRange(
                ToIntFunction<GameActionView> minTotalSupplier,
                ToIntFunction<GameActionView> maxTotalSupplier) {
            this.minTotalSupplier = Objects.requireNonNull(minTotalSupplier, "minTotalSupplier is null");
            this.maxTotalSupplier = Objects.requireNonNull(maxTotalSupplier, "maxTotalSupplier is null");
            return this;
        }

        /**
         * Configures the minimum number of distinct targets required (default {@code 1}).
         *
         * @param minTargets minimum distinct targets
         * @return this builder
         */
        public Builder minTargets(int minTargets) {
            this.minTargets = minTargets;
            return this;
        }

        /**
         * Configures an optional maximum number of distinct targets allowed.
         *
         * @param maxTargets optional maximum distinct targets
         * @return this builder
         */
        public Builder maxTargets(Integer maxTargets) {
            this.maxTargets = maxTargets;
            return this;
        }

        /**
         * Configures minimum allocation per chosen target (default {@code 1}).
         *
         * @param minPerTarget minimum allocation per target
         * @return this builder
         */
        public Builder minPerTarget(int minPerTarget) {
            this.minPerTarget = minPerTarget;
            return this;
        }

        /**
         * Configures an optional global maximum allocation per chosen target.
         *
         * @param maxPerTarget maximum allocation per target
         * @return this builder
         */
        public Builder maxPerTarget(Integer maxPerTarget) {
            this.maxPerTarget = maxPerTarget;
            return this;
        }

        /**
         * Configures target-specific maximum caps keyed by entity UUID.
         *
         * @param supplier supplier computing per-target cap map
         * @return this builder
         */
        public Builder perTargetMax(Function<GameActionView, Map<UUID, Integer>> supplier) {
            this.perTargetMaxSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Configures an optional resource label displayed in the client UI (e.g., {@code "pool"}).
         *
         * @param unit resource label
         * @return this builder
         */
        public Builder unit(String unit) {
            this.unit = unit;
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
         * Adds a secondary map predicate evaluated after structural bounds pass.
         *
         * @param validator secondary allocation validator
         * @return this builder
         */
        public Builder validator(BiPredicate<GameActionView, Map<UUID, Integer>> validator) {
            this.extraValidator = Objects.requireNonNull(validator, "validator is null");
            return this;
        }

        /**
         * Builds the immutable {@link AllocationArgument}.
         *
         * @return configured argument instance
         */
        public AllocationArgument build() {
            return new AllocationArgument(this);
        }
    }
}
