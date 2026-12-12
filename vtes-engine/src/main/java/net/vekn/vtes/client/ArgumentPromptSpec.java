package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

/**
 * Polymorphic specification describing legal client inputs for an active
 * {@link ClientArgumentPrompt}, evaluated by the corresponding {@code GameActionArgument}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ArgumentPromptSpec.NumberRangeSpec.class, name = "NUMBER_RANGE"),
        @JsonSubTypes.Type(value = ArgumentPromptSpec.EntityChoiceSpec.class, name = "ENTITY_CHOICE"),
        @JsonSubTypes.Type(value = ArgumentPromptSpec.AllocationSpec.class, name = "ALLOCATION"),
        @JsonSubTypes.Type(value = ArgumentPromptSpec.OptionChoiceSpec.class, name = "OPTION_CHOICE")
})
public sealed interface ArgumentPromptSpec
        permits ArgumentPromptSpec.NumberRangeSpec,
                ArgumentPromptSpec.EntityChoiceSpec,
                ArgumentPromptSpec.AllocationSpec,
                ArgumentPromptSpec.OptionChoiceSpec {

    /**
     * Domain identifier categorizing discrete option lists in {@link OptionChoiceSpec}.
     */
    enum OptionDomain {
        /** Vampire clan or bloodline choice derived from {@link net.vekn.vtes.enums.Clan}. */
        CLAN,
        /** Discipline choice. */
        DISCIPLINE,
        /** Sect choice. */
        SECT,
        /** Card type choice. */
        CARD_TYPE,
        /** Card-specific custom mode or option list. */
        CUSTOM
    }

    /**
     * Single selectable choice within an {@link OptionChoiceSpec}.
     *
     * @param value canonical enum/identifier string submitted back by the client, must not be null or blank
     * @param label human-readable label displayed in the UI (defaults to {@code value} when blank)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record OptionItem(String value, String label) {

        /**
         * Validates non-blank canonical option value and falls back to {@code value} for blank labels.
         */
        public OptionItem {
            Objects.requireNonNull(value, "value is null");
            if (value.isBlank()) {
                throw new IllegalArgumentException("value must not be blank");
            }
            if (label == null || label.isBlank()) {
                label = value;
            }
        }
    }

    /**
     * Prompt specification requesting an integer within {@code [min, max]} aligned to {@code step}.
     * When {@code splitTotal} is present, the client renders a split slider distributing {@code splitTotal}
     * between {@code leftLabel} ({@code splitTotal - value}) on the {@code 0}-end and {@code rightLabel}
     * ({@code value}) on the {@code X}-end.
     *
     * @param min        inclusive minimum integer value
     * @param max        inclusive maximum integer value ({@code >= min})
     * @param step       positive increment step between valid values ({@code > 0})
     * @param unit       optional counter/resource label such as {@code "transfers"}, {@code "blood"}, or {@code "pool"}
     * @param splitTotal optional total split budget {@code X} ({@code >= max}) for two-way split sliders
     * @param leftLabel  optional label for the left ({@code 0}-end) side receiving {@code splitTotal - value}
     * @param rightLabel optional label for the right ({@code X}-end) side receiving {@code value}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record NumberRangeSpec(
            int min,
            int max,
            int step,
            String unit,
            Integer splitTotal,
            String leftLabel,
            String rightLabel) implements ArgumentPromptSpec {

        /**
         * Creates a standard scalar {@link NumberRangeSpec} without split-slider metadata.
         *
         * @param min  inclusive minimum integer value
         * @param max  inclusive maximum integer value ({@code >= min})
         * @param step positive increment step between valid values ({@code > 0})
         * @param unit optional counter/resource label
         */
        public NumberRangeSpec(int min, int max, int step, String unit) {
            this(min, max, step, unit, null, null, null);
        }

        /**
         * Validates range bounds, positive step size, and optional split budget.
         */
        public NumberRangeSpec {
            if (max < min) {
                throw new IllegalArgumentException("max (" + max + ") must be >= min (" + min + ")");
            }
            if (step <= 0) {
                throw new IllegalArgumentException("step must be > 0");
            }
            if (splitTotal != null && splitTotal < max) {
                throw new IllegalArgumentException(
                        "splitTotal (" + splitTotal + ") must be >= max (" + max + ")");
            }
        }
    }

    /**
     * Unified prompt specification requesting one or more entities (players, minions, or permanents/cards)
     * from a server-evaluated set of candidate entity UUIDs.
     *
     * @param entityTypes           expected entity classifications represented in {@code candidateIds}, non-empty
     * @param regions               optional regions restricting candidates (such as {@code TORPOR} or {@code HAND})
     * @param candidateIds          ordered list of legal target entity UUIDs
     * @param minSelections         minimum number of distinct entities required ({@code >= 0})
     * @param maxSelections         maximum number of distinct entities allowed ({@code >= minSelections})
     * @param targetActionLabel     optional descriptive verb/action label shown in local target menus
     *                              (e.g., {@code "Discard"}, {@code "Enter combat"}, {@code "Gain 1 blood"})
     * @param targetActionLabelI18n optional structured localization descriptor for {@code targetActionLabel}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record EntityChoiceSpec(
            List<EntityType> entityTypes,
            List<Region> regions,
            List<UUID> candidateIds,
            int minSelections,
            int maxSelections,
            String targetActionLabel,
            ClientLocalizedText targetActionLabelI18n) implements ArgumentPromptSpec {

        /**
         * Creates an {@link EntityChoiceSpec} without explicit target-action verb overrides.
         *
         * @param entityTypes   expected entity classifications represented in {@code candidateIds}, non-empty
         * @param regions       optional regions restricting candidates
         * @param candidateIds  ordered list of legal target entity UUIDs
         * @param minSelections minimum number of distinct entities required ({@code >= 0})
         * @param maxSelections maximum number of distinct entities allowed ({@code >= minSelections})
         */
        public EntityChoiceSpec(
                List<EntityType> entityTypes,
                List<Region> regions,
                List<UUID> candidateIds,
                int minSelections,
                int maxSelections) {
            this(entityTypes, regions, candidateIds, minSelections, maxSelections, null, null);
        }

        /**
         * Validates non-empty entity types, selection cardinality bounds, and defensively copies lists.
         */
        public EntityChoiceSpec {
            Objects.requireNonNull(entityTypes, "entityTypes is null");
            entityTypes = List.copyOf(entityTypes);
            if (entityTypes.isEmpty()) {
                throw new IllegalArgumentException("entityTypes must not be empty");
            }
            regions = regions != null ? List.copyOf(regions) : null;
            candidateIds = candidateIds != null ? List.copyOf(candidateIds) : List.of();
            if (minSelections < 0) {
                throw new IllegalArgumentException("minSelections must be >= 0");
            }
            if (maxSelections < minSelections) {
                throw new IllegalArgumentException("maxSelections must be >= minSelections");
            }
            if (targetActionLabel != null && targetActionLabel.isBlank()) {
                targetActionLabel = null;
            }
            if (targetActionLabel == null && targetActionLabelI18n != null
                    && targetActionLabelI18n.fallback() != null && !targetActionLabelI18n.fallback().isBlank()) {
                targetActionLabel = targetActionLabelI18n.fallback();
            }
        }

        /**
         * Returns a copy of this specification with an explicit target-action label override.
         *
         * @param label     plain-text fallback label, may be null
         * @param labelI18n structured localization descriptor, may be null
         * @return updated {@link EntityChoiceSpec}
         */
        public EntityChoiceSpec withTargetActionLabel(String label, ClientLocalizedText labelI18n) {
            return new EntityChoiceSpec(
                    entityTypes, regions, candidateIds, minSelections, maxSelections, label, labelI18n);
        }
    }

    /**
     * Prompt specification requesting positive integer point allocations distributed across
     * eligible player or minion/permanent entities (such as political referendums or blood splits).
     *
     * @param targetEntityTypes expected target entity classifications, non-empty
     * @param candidateIds      ordered list of eligible recipient/target entity UUIDs
     * @param minTotal          minimum sum of allocated points across chosen targets ({@code >= 0})
     * @param maxTotal          maximum sum of allocated points across chosen targets ({@code >= minTotal})
     * @param minTargets        minimum number of distinct targets receiving at least {@code minPerTarget} ({@code >= 0})
     * @param maxTargets        optional maximum number of distinct targets allowed
     * @param minPerTarget      minimum positive allocation assigned to any chosen target ({@code >= 1})
     * @param maxPerTarget      optional global maximum allocation per chosen target
     * @param perTargetMax      optional target-specific maximum allocation overrides keyed by target UUID
     * @param unit              optional resource label such as {@code "pool"} or {@code "blood"}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record AllocationSpec(
            List<EntityType> targetEntityTypes,
            List<UUID> candidateIds,
            int minTotal,
            int maxTotal,
            int minTargets,
            Integer maxTargets,
            int minPerTarget,
            Integer maxPerTarget,
            Map<UUID, Integer> perTargetMax,
            String unit) implements ArgumentPromptSpec {

        /**
         * Validates allocation constraints and defensively copies candidate lists and per-target caps.
         */
        public AllocationSpec {
            Objects.requireNonNull(targetEntityTypes, "targetEntityTypes is null");
            targetEntityTypes = List.copyOf(targetEntityTypes);
            if (targetEntityTypes.isEmpty()) {
                throw new IllegalArgumentException("targetEntityTypes must not be empty");
            }
            candidateIds = candidateIds != null ? List.copyOf(candidateIds) : List.of();
            if (minTotal < 0) {
                throw new IllegalArgumentException("minTotal must be >= 0");
            }
            if (maxTotal < minTotal) {
                throw new IllegalArgumentException("maxTotal must be >= minTotal");
            }
            if (minTargets < 0) {
                throw new IllegalArgumentException("minTargets must be >= 0");
            }
            if (maxTargets != null && maxTargets < minTargets) {
                throw new IllegalArgumentException("maxTargets must be >= minTargets");
            }
            if (minPerTarget < 1) {
                throw new IllegalArgumentException("minPerTarget must be >= 1");
            }
            if (maxPerTarget != null && maxPerTarget < minPerTarget) {
                throw new IllegalArgumentException("maxPerTarget must be >= minPerTarget");
            }
            if (perTargetMax != null && !perTargetMax.isEmpty()) {
                Map<UUID, Integer> copy = new LinkedHashMap<>();
                for (Map.Entry<UUID, Integer> entry : perTargetMax.entrySet()) {
                    UUID key = Objects.requireNonNull(entry.getKey(), "perTargetMax key is null");
                    Integer cap = Objects.requireNonNull(entry.getValue(), "perTargetMax value is null");
                    if (cap < 0) {
                        throw new IllegalArgumentException("perTargetMax value must be >= 0");
                    }
                    copy.put(key, cap);
                }
                perTargetMax = Collections.unmodifiableMap(copy);
            } else {
                perTargetMax = null;
            }
        }
    }

    /**
     * Prompt specification requesting one or more discrete domain choices (such as a {@link net.vekn.vtes.enums.Clan}
     * or a subset of disciplines for multi-discipline cards).
     *
     * @param domain        semantic option domain, must not be null
     * @param options       ordered list of selectable options
     * @param minSelections minimum number of distinct selections required ({@code >= 0})
     * @param maxSelections maximum number of distinct selections allowed ({@code >= minSelections})
     * @param preselected   optional list of option values pre-selected by default in the UI (opt-out semantics)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record OptionChoiceSpec(
            OptionDomain domain,
            List<OptionItem> options,
            int minSelections,
            int maxSelections,
            List<String> preselected) implements ArgumentPromptSpec {

        /**
         * Creates a standard {@link OptionChoiceSpec} with no pre-selected defaults.
         *
         * @param domain        semantic option domain, must not be null
         * @param options       ordered list of selectable options
         * @param minSelections minimum number of distinct selections required
         * @param maxSelections maximum number of distinct selections allowed
         */
        public OptionChoiceSpec(
                OptionDomain domain,
                List<OptionItem> options,
                int minSelections,
                int maxSelections) {
            this(domain, options, minSelections, maxSelections, null);
        }

        /**
         * Validates domain, selection bounds, and defensively copies option lists.
         */
        public OptionChoiceSpec {
            Objects.requireNonNull(domain, "domain is null");
            options = options != null ? List.copyOf(options) : List.of();
            preselected = preselected != null && !preselected.isEmpty() ? List.copyOf(preselected) : null;
            if (minSelections < 0) {
                throw new IllegalArgumentException("minSelections must be >= 0");
            }
            if (maxSelections < minSelections) {
                throw new IllegalArgumentException("maxSelections must be >= minSelections");
            }
        }
    }
}
