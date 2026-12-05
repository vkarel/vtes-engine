package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;

/**
 * {@link GameActionArgument} implementation that evaluates discrete enum or domain choices
 * (such as selecting a {@link Clan}) and validates client responses against those evaluated options.
 */
public final class OptionChoiceArgument implements GameActionArgument {

    private final String name;
    private final ArgumentPromptSpec.OptionDomain domain;
    private final Function<GameActionView, List<ArgumentPromptSpec.OptionItem>> optionsSupplier;
    private final int minSelections;
    private final int maxSelections;
    private final Function<GameActionView, UUID> promptedPlayerSupplier;

    private OptionChoiceArgument(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "Argument name is null");
        this.domain = Objects.requireNonNull(builder.domain, "domain is null");
        this.optionsSupplier = Objects.requireNonNull(builder.optionsSupplier, "optionsSupplier is null");
        if (builder.minSelections < 0 || builder.maxSelections < builder.minSelections) {
            throw new IllegalArgumentException("Invalid selection cardinality bounds");
        }
        this.minSelections = builder.minSelections;
        this.maxSelections = builder.maxSelections;
        this.promptedPlayerSupplier = builder.promptedPlayerSupplier;
    }

    /**
     * Creates a new fluent builder for an {@link OptionChoiceArgument}.
     *
     * @param name   target attribute/argument name, must not be null
     * @param domain option semantic domain, must not be null
     * @return a new builder
     */
    public static Builder builder(String name, ArgumentPromptSpec.OptionDomain domain) {
        return new Builder(name, domain);
    }

    /**
     * Convenience factory creating a single-choice {@link OptionChoiceArgument} covering all
     * standard VTES {@link Clan} values.
     *
     * @param name target attribute/argument name, must not be null
     * @return configured clan choice argument
     */
    public static OptionChoiceArgument clan(String name) {
        List<ArgumentPromptSpec.OptionItem> allClans = Arrays.stream(Clan.values())
                .map(c -> new ArgumentPromptSpec.OptionItem(c.name(), c.getDisplayName()))
                .toList();
        return builder(name, ArgumentPromptSpec.OptionDomain.CLAN)
                .options(allClans)
                .build();
    }

    /**
     * Convenience factory creating a dynamically filtered single-choice {@link OptionChoiceArgument}
     * over {@link Clan} entries evaluated from {@link GameActionView}.
     *
     * @param name          target attribute/argument name, must not be null
     * @param clansSupplier supplier returning allowed {@link Clan} values in the current game state
     * @return configured clan choice argument
     */
    public static OptionChoiceArgument clan(String name, Function<GameActionView, List<Clan>> clansSupplier) {
        Objects.requireNonNull(clansSupplier, "clansSupplier is null");
        return builder(name, ArgumentPromptSpec.OptionDomain.CLAN)
                .options(av -> {
                    List<Clan> clans = clansSupplier.apply(av);
                    if (clans == null) {
                        return List.of();
                    }
                    return clans.stream()
                            .distinct()
                            .map(c -> new ArgumentPromptSpec.OptionItem(c.name(), c.getDisplayName()))
                            .toList();
                })
                .build();
    }

    @Override
    public String name() {
        return name;
    }

    /**
     * Formats one or more comma-separated raw option values into human-readable display labels
     * resolved against the current option definitions, falling back to the raw tokens if no
     * matching label is found.
     *
     * @param actionView the game action view providing context for dynamic options
     * @param rawValue   the stored raw argument value
     * @return comma-separated human-readable option labels, or {@code ""} if {@code rawValue} is blank
     */
    public String formatValue(GameActionView actionView, String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return "";
        }
        Map<String, String> labelsByValue = new LinkedHashMap<>();
        try {
            List<ArgumentPromptSpec.OptionItem> items = optionsSupplier.apply(actionView);
            if (items != null) {
                for (ArgumentPromptSpec.OptionItem item : items) {
                    if (item != null && item.value() != null && item.label() != null) {
                        labelsByValue.put(item.value(), item.label());
                        labelsByValue.put(item.value().toLowerCase(Locale.ROOT), item.label());
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Fall back to raw tokens if dynamic supplier cannot be evaluated post-resolution
        }
        String[] parts = rawValue.split(",");
        List<String> formatted = new ArrayList<>(parts.length);
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }
            String label = labelsByValue.get(token);
            if (label == null) {
                label = labelsByValue.get(token.toLowerCase(Locale.ROOT));
            }
            formatted.add(label != null ? label : token);
        }
        return String.join(", ", formatted);
    }

    @Override
    public void evaluate(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        ArgumentPromptSpec.OptionChoiceSpec spec = computeSpec(actionView);
        UUID promptedPlayer = promptedPlayerSupplier != null ? promptedPlayerSupplier.apply(actionView) : null;
        actionView.setArgumentPrompt(spec, promptedPlayer);
    }

    @Override
    public boolean validate(GameActionView actionView, ArgumentValue value) {
        if (!(value instanceof ArgumentValue.OptionsValue(List<String> values))) {
            return false;
        }
        return validateValues(actionView, values);
    }

    @Override
    public boolean isValid(GameActionView actionView, String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return minSelections == 0 && validateValues(actionView, List.of());
        }
        String[] parts = trimmed.split(",");
        List<String> parsed = new ArrayList<>(parts.length);
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) {
                return false;
            }
            parsed.add(token);
        }
        return validateValues(actionView, parsed);
    }

    private boolean validateValues(GameActionView actionView, List<String> submitted) {
        if (submitted == null) {
            return false;
        }
        ArgumentPromptSpec.OptionChoiceSpec spec = computeSpec(actionView);

        int count = submitted.size();
        if (count < spec.minSelections() || count > spec.maxSelections()) {
            return false;
        }
        Map<String, String> normalizedLookup = new LinkedHashMap<>();
        for (ArgumentPromptSpec.OptionItem item : spec.options()) {
            normalizedLookup.put(item.value(), item.value());
            normalizedLookup.put(item.value().toLowerCase(Locale.ROOT), item.value());
            normalizedLookup.put(item.label().toLowerCase(Locale.ROOT), item.value());
        }

        Set<String> canonicalChosen = new LinkedHashSet<>();
        for (String raw : submitted) {
            String trimmed = raw.trim();
            String canonical = normalizedLookup.get(trimmed);
            if (canonical == null) {
                canonical = normalizedLookup.get(trimmed.toLowerCase(Locale.ROOT));
            }
            if (canonical == null || !canonicalChosen.add(canonical)) {
                return false;
            }
        }
        return true;
    }

    private ArgumentPromptSpec.OptionChoiceSpec computeSpec(GameActionView actionView) {
        List<ArgumentPromptSpec.OptionItem> items = optionsSupplier.apply(actionView);
        return new ArgumentPromptSpec.OptionChoiceSpec(
                domain,
                items != null ? items : List.of(),
                minSelections,
                maxSelections);
    }

    /**
     * Fluent builder for {@link OptionChoiceArgument}.
     */
    public static final class Builder {
        private final String name;
        private final ArgumentPromptSpec.OptionDomain domain;
        private Function<GameActionView, List<ArgumentPromptSpec.OptionItem>> optionsSupplier = av -> List.of();
        private int minSelections = 1;
        private int maxSelections = 1;
        private Function<GameActionView, UUID> promptedPlayerSupplier;

        private Builder(String name, ArgumentPromptSpec.OptionDomain domain) {
            this.name = Objects.requireNonNull(name, "Argument name is null");
            this.domain = Objects.requireNonNull(domain, "domain is null");
        }

        /**
         * Configures a static list of selectable options.
         *
         * @param options selectable options
         * @return this builder
         */
        public Builder options(List<ArgumentPromptSpec.OptionItem> options) {
            List<ArgumentPromptSpec.OptionItem> copy = List.copyOf(Objects.requireNonNull(options, "options is null"));
            this.optionsSupplier = av -> copy;
            return this;
        }

        /**
         * Configures a dynamic option list supplier evaluated from {@link GameActionView}.
         *
         * @param optionsSupplier option list supplier
         * @return this builder
         */
        public Builder options(Function<GameActionView, List<ArgumentPromptSpec.OptionItem>> optionsSupplier) {
            this.optionsSupplier = Objects.requireNonNull(optionsSupplier, "optionsSupplier is null");
            return this;
        }

        /**
         * Configures minimum and maximum distinct option selections (defaults to {@code 1..1}).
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
         * Builds the immutable {@link OptionChoiceArgument}.
         *
         * @return configured argument instance
         */
        public OptionChoiceArgument build() {
            return new OptionChoiceArgument(this);
        }
    }
}
