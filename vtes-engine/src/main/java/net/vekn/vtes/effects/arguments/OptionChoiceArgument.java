package net.vekn.vtes.effects.arguments;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.function.Function;

/**
 * {@link GameActionArgument} implementation that evaluates discrete enum or domain choices
 * (such as selecting a {@link Clan}) and validates client responses against those evaluated options.
 */
public final class OptionChoiceArgument implements GameActionArgument {

    private final String name;
    private final String description;
    private final ArgumentPromptSpec.OptionDomain domain;
    private final Function<GameActionView, List<ArgumentPromptSpec.OptionItem>> optionsSupplier;
    private final int minSelections;
    private final int maxSelections;
    private final Function<GameActionView, UUID> promptedPlayerSupplier;
    private final Function<GameActionView, List<String>> preselectedSupplier;

    private OptionChoiceArgument(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "Argument name is null");
        this.description = builder.description;
        this.domain = Objects.requireNonNull(builder.domain, "domain is null");
        this.optionsSupplier = Objects.requireNonNull(builder.optionsSupplier, "optionsSupplier is null");
        if (builder.minSelections < 0 || builder.maxSelections < builder.minSelections) {
            throw new IllegalArgumentException("Invalid selection cardinality bounds");
        }
        this.minSelections = builder.minSelections;
        this.maxSelections = builder.maxSelections;
        this.promptedPlayerSupplier = builder.promptedPlayerSupplier;
        this.preselectedSupplier = builder.preselectedSupplier;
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
     * Creates a fluent builder pre-configured with canonical {@link OptionTokens#YES} / {@link OptionTokens#NO}
     * options in {@link ArgumentPromptSpec.OptionDomain#CUSTOM}.
     *
     * @param name     target attribute/argument name, must not be null
     * @param yesLabel human-readable label for {@link OptionTokens#YES}
     * @param noLabel  human-readable label for {@link OptionTokens#NO}
     * @return pre-configured builder allowing additional customization (e.g. description or prompted player)
     */
    public static Builder yesNoBuilder(String name, String yesLabel, String noLabel) {
        return builder(name, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem(OptionTokens.YES, yesLabel),
                        new ArgumentPromptSpec.OptionItem(OptionTokens.NO, noLabel)));
    }

    /**
     * Convenience factory creating a single-choice binary yes/no {@link OptionChoiceArgument}
     * backed by {@link OptionTokens#YES} and {@link OptionTokens#NO}.
     *
     * @param name        target attribute/argument name, must not be null
     * @param description human-readable prompt description
     * @param yesLabel    human-readable label for {@link OptionTokens#YES}
     * @param noLabel     human-readable label for {@link OptionTokens#NO}
     * @return configured yes/no choice argument
     */
    public static OptionChoiceArgument yesNo(String name, String description, String yesLabel, String noLabel) {
        return yesNoBuilder(name, yesLabel, noLabel)
                .description(description)
                .build();
    }

    /**
     * Returns {@code true} when {@code choice} equals {@link OptionTokens#YES} (ignoring surrounding
     * whitespace and case).
     *
     * @param choice raw option string, may be {@code null}
     * @return {@code true} if {@code choice} represents {@link OptionTokens#YES}
     */
    public static boolean isYes(String choice) {
        return choice != null && OptionTokens.YES.equalsIgnoreCase(choice.trim());
    }

    /**
     * Returns {@code true} when the option attribute {@code attributeName} on {@code view}
     * equals {@link OptionTokens#YES}, defaulting to {@code false} if absent.
     *
     * @param view          entity view storing the option attribute, may be {@code null}
     * @param attributeName option attribute name, must not be null
     * @return {@code true} if the stored choice represents {@link OptionTokens#YES}
     */
    public static boolean isYes(View view, String attributeName) {
        return isYes(view, attributeName, false);
    }

    /**
     * Returns {@code true} when the option attribute {@code attributeName} on {@code view}
     * equals {@link OptionTokens#YES}, falling back to {@code defaultIfAbsent} when absent.
     *
     * @param view            entity view storing the option attribute, may be {@code null}
     * @param attributeName   option attribute name, must not be null
     * @param defaultIfAbsent fallback result when the view or attribute is absent
     * @return {@code true} if the stored choice represents {@link OptionTokens#YES}
     */
    public static boolean isYes(View view, String attributeName, boolean defaultIfAbsent) {
        Objects.requireNonNull(attributeName, "attributeName is null");
        if (view == null) {
            return defaultIfAbsent;
        }
        return view.optionalString(attributeName)
                .map(OptionChoiceArgument::isYes)
                .orElse(defaultIfAbsent);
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
                .map(c -> new ArgumentPromptSpec.OptionItem(c.name(), c.displayName()))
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
                            .map(c -> new ArgumentPromptSpec.OptionItem(c.name(), c.displayName()))
                            .toList();
                })
                .build();
    }

    /**
     * Convenience factory creating a multi-discipline opt-out {@link OptionChoiceArgument} stored in
     * {@link net.vekn.vtes.views.Attributes#EFFECT_DISCIPLINES}. Lists every discipline from
     * {@code disciplineCodes} that the acting minion possesses (at least 1 must be selected) and
     * pre-selects all available disciplines by default so the player confirms or opts out.
     *
     * @param disciplineCodes 3-letter lowercase discipline codes offered by the card (e.g., {@code "ani"}, {@code "obf"}, {@code "pre"})
     * @return configured multi-discipline opt-out choice argument
     */
    public static OptionChoiceArgument multiDiscipline(String... disciplineCodes) {
        Objects.requireNonNull(disciplineCodes, "disciplineCodes is null");
        List<String> normalizedCodes = Arrays.stream(disciplineCodes)
                .filter(Objects::nonNull)
                .map(c -> c.trim().toLowerCase(Locale.ROOT))
                .filter(c -> !c.isEmpty())
                .distinct()
                .toList();
        if (normalizedCodes.isEmpty()) {
            throw new IllegalArgumentException("disciplineCodes must not be empty");
        }
        Function<GameActionView, List<String>> ownedCodes = av -> {
            var subject = av.subject().orElse(null);
            List<String> owned = new ArrayList<>();
            for (String code : normalizedCodes) {
                String discKey = net.vekn.vtes.cards.DisciplineHelper.toDiscipline(code);
                if (subject != null
                        && net.vekn.vtes.cards.CardRequirements.hasDiscipline(code).test(av.game(), subject)
                        && (discKey == null
                                || !net.vekn.vtes.cards.CardRequirements.isDisciplineUsageForbidden(
                                        av.game(), subject, discKey))) {
                    owned.add(code);
                }
            }
            return owned;
        };
        return builder(net.vekn.vtes.views.Attributes.EFFECT_DISCIPLINES, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                .selections(1, normalizedCodes.size())
                .options(av -> ownedCodes.apply(av).stream()
                        .map(code -> {
                            String fullName = net.vekn.vtes.cards.DisciplineHelper.toDiscipline(code);
                            String label = fullName != null && !fullName.isBlank() ? fullName : code;
                            return new ArgumentPromptSpec.OptionItem(code, label);
                        })
                        .toList())
                .preselected(ownedCodes)
                .build();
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
        return switch (domain) {
            case DISCIPLINE -> maxSelections > 1 ? "Choose Disciplines to use" : "Choose a Discipline";
            case CLAN -> maxSelections > 1 ? "Choose Clans" : "Choose a Clan";
            case SECT -> maxSelections > 1 ? "Choose Sects" : "Choose a Sect";
            case CARD_TYPE -> maxSelections > 1 ? "Choose card types" : "Choose a card type";
            case CUSTOM -> switch (name) {
                case "voteSide" -> "Choose vote side (For / Against)";
                case "combatRange" -> "Choose combat range";
                case "chosenPath" -> "Choose Sabbat Path";
                default -> maxSelections > 1 ? "Choose options" : "Choose an option";
            };
        };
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
        List<ArgumentPromptSpec.OptionItem> safeItems = items != null ? items : List.of();
        int effectiveMax = safeItems.isEmpty()
                ? maxSelections
                : Math.max(minSelections, Math.min(maxSelections, safeItems.size()));
        List<String> preselected = preselectedSupplier != null ? preselectedSupplier.apply(actionView) : null;
        return new ArgumentPromptSpec.OptionChoiceSpec(
                domain,
                safeItems,
                minSelections,
                effectiveMax,
                preselected);
    }

    /**
     * Fluent builder for {@link OptionChoiceArgument}.
     */
    public static final class Builder {
        private final String name;
        private String description;
        private final ArgumentPromptSpec.OptionDomain domain;
        private Function<GameActionView, List<ArgumentPromptSpec.OptionItem>> optionsSupplier = av -> List.of();
        private int minSelections = 1;
        private int maxSelections = 1;
        private Function<GameActionView, UUID> promptedPlayerSupplier;
        private Function<GameActionView, List<String>> preselectedSupplier;

        private Builder(String name, ArgumentPromptSpec.OptionDomain domain) {
            this.name = Objects.requireNonNull(name, "Argument name is null");
            this.domain = Objects.requireNonNull(domain, "domain is null");
        }

        /**
         * Sets an explicit human-readable prompt description shown to the player when choosing.
         *
         * @param description human-readable prompt description
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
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
         * Configures a supplier of option values pre-selected by default when the prompt opens
         * (supporting opt-out multi-select prompts).
         *
         * @param supplier supplier returning pre-selected option values for {@link GameActionView}
         * @return this builder
         */
        public Builder preselected(Function<GameActionView, List<String>> supplier) {
            this.preselectedSupplier = Objects.requireNonNull(supplier, "supplier is null");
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
