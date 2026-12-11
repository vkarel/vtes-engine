package net.vekn.vtes.effects.arguments;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.GameActionView;

/**
 * {@link GameActionArgument} implementation that evaluates a bounded integer range
 * ({@link ArgumentPromptSpec.NumberRangeSpec}) onto {@link GameActionView} and validates scalar
 * numeric submissions against those bounds, step size, and optional custom rules.
 */
public final class NumberRangeArgument implements GameActionArgument {

    private final String name;
    private final String description;
    private final ToIntFunction<GameActionView> minSupplier;
    private final ToIntFunction<GameActionView> maxSupplier;
    private final int step;
    private final String unit;
    private final ToIntFunction<GameActionView> splitTotalSupplier;
    private final String leftLabel;
    private final String rightLabel;
    private final Function<GameActionView, UUID> promptedPlayerSupplier;
    private final BiPredicate<GameActionView, Integer> extraValidator;

    private NumberRangeArgument(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "Argument name is null");
        this.description = builder.description;
        this.minSupplier = Objects.requireNonNull(builder.minSupplier, "minSupplier is null");
        this.maxSupplier = Objects.requireNonNull(builder.maxSupplier, "maxSupplier is null");
        if (builder.step <= 0) {
            throw new IllegalArgumentException("step must be > 0");
        }
        this.step = builder.step;
        this.unit = builder.unit;
        this.splitTotalSupplier = builder.splitTotalSupplier;
        this.leftLabel = builder.leftLabel;
        this.rightLabel = builder.rightLabel;
        this.promptedPlayerSupplier = builder.promptedPlayerSupplier;
        this.extraValidator = builder.extraValidator;
    }

    /**
     * Creates a new fluent builder for a {@link NumberRangeArgument}.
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
        if (unit != null && !unit.isBlank()) {
            return switch (unit.trim().toLowerCase(java.util.Locale.ROOT)) {
                case "blood" -> "Choose amount of blood";
                case "pool" -> "Choose amount of pool";
                case "cards" -> "Choose number of cards";
                case "retainers" -> "Choose number of retainers";
                case "vampires" -> "Choose number of vampires";
                case "counters" -> "Choose number of counters";
                case "life" -> "Choose amount of life";
                case "damage" -> "Choose amount of damage";
                case "votes" -> "Choose number of votes";
                default -> "Choose amount (" + unit.trim() + ")";
            };
        }
        return GameActionArgument.defaultDescriptionForName(name);
    }

    /**
     * Returns the optional display unit for this numeric range (for example {@code "blood"} or {@code "pool"}).
     *
     * @return optional display unit, or {@code null} when unspecified
     */
    public String unit() {
        return unit;
    }

    @Override
    public void evaluate(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        ArgumentPromptSpec.NumberRangeSpec spec = computeSpec(actionView);
        if (spec == null) {
            actionView.clearArgumentPrompt();
            return;
        }
        UUID promptedPlayer = promptedPlayerSupplier != null ? promptedPlayerSupplier.apply(actionView) : null;
        actionView.setArgumentPrompt(spec, promptedPlayer);
    }

    @Override
    public boolean validate(GameActionView actionView, ArgumentValue value) {
        if (!(value instanceof ArgumentValue.NumberValue(int chosen))) {
            return false;
        }
        return validateNumber(actionView, chosen);
    }

    @Override
    public boolean isValid(GameActionView actionView, String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        Optional<Integer> parsed = Conversions.optionalInteger(value.trim());
        return parsed.filter(chosen -> validateNumber(actionView, chosen)).isPresent();
    }

    private boolean validateNumber(GameActionView actionView, int chosen) {
        if (actionView == null) {
            return false;
        }
        ArgumentPromptSpec.NumberRangeSpec spec = computeSpec(actionView);
        if (spec == null || chosen < spec.min() || chosen > spec.max()) {
            return false;
        }
        if ((chosen - spec.min()) % spec.step() != 0) {
            return false;
        }
        return extraValidator == null || extraValidator.test(actionView, chosen);
    }

    private ArgumentPromptSpec.NumberRangeSpec computeSpec(GameActionView actionView) {
        int min = minSupplier.applyAsInt(actionView);
        int max = maxSupplier.applyAsInt(actionView);
        if (max < min) {
            return null;
        }
        Integer splitTotal = splitTotalSupplier != null
                ? Math.max(max, splitTotalSupplier.applyAsInt(actionView))
                : null;
        return new ArgumentPromptSpec.NumberRangeSpec(
                min, max, step, unit, splitTotal, leftLabel, rightLabel);
    }

    /**
     * Fluent builder for {@link NumberRangeArgument}.
     */
    public static final class Builder {
        private final String name;
        private String description;
        private ToIntFunction<GameActionView> minSupplier = av -> 0;
        private ToIntFunction<GameActionView> maxSupplier;
        private int step = 1;
        private String unit;
        private ToIntFunction<GameActionView> splitTotalSupplier;
        private String leftLabel;
        private String rightLabel;
        private Function<GameActionView, UUID> promptedPlayerSupplier;
        private BiPredicate<GameActionView, Integer> extraValidator;

        private Builder(String name) {
            this.name = Objects.requireNonNull(name, "Argument name is null");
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
         * Configures a constant inclusive minimum bound.
         *
         * @param min inclusive minimum integer
         * @return this builder
         */
        public Builder min(int min) {
            this.minSupplier = av -> min;
            return this;
        }

        /**
         * Configures a dynamic inclusive minimum bound supplier.
         *
         * @param minSupplier supplier evaluating the minimum from {@link GameActionView}
         * @return this builder
         */
        public Builder min(ToIntFunction<GameActionView> minSupplier) {
            this.minSupplier = Objects.requireNonNull(minSupplier, "minSupplier is null");
            return this;
        }

        /**
         * Configures a constant inclusive maximum bound.
         *
         * @param max inclusive maximum integer
         * @return this builder
         */
        public Builder max(int max) {
            this.maxSupplier = av -> max;
            return this;
        }

        /**
         * Configures a dynamic inclusive maximum bound supplier.
         *
         * @param maxSupplier supplier evaluating the maximum from {@link GameActionView}
         * @return this builder
         */
        public Builder max(ToIntFunction<GameActionView> maxSupplier) {
            this.maxSupplier = Objects.requireNonNull(maxSupplier, "maxSupplier is null");
            return this;
        }

        /**
         * Configures the increment step between valid numbers (default {@code 1}).
         *
         * @param step positive step size
         * @return this builder
         */
        public Builder step(int step) {
            if (step <= 0) {
                throw new IllegalArgumentException("step must be > 0");
            }
            this.step = step;
            return this;
        }

        /**
         * Configures an optional unit label shown in the client prompt (e.g., {@code "blood"}).
         *
         * @param unit unit label
         * @return this builder
         */
        public Builder unit(String unit) {
            this.unit = unit;
            return this;
        }

        /**
         * Configures split-slider presentation for a total budget distributed between
         * {@code leftLabel} ({@code splitTotal - value}) on the {@code 0}-end and
         * {@code rightLabel} ({@code value}) on the {@code X}-end.
         *
         * @param splitTotalSupplier supplier computing total split budget {@code X} from {@link GameActionView}
         * @param leftLabel          label for the left ({@code 0}-end) side receiving {@code splitTotal - value}
         * @param rightLabel         label for the right ({@code X}-end) side receiving {@code value}
         * @return this builder
         */
        public Builder split(
                ToIntFunction<GameActionView> splitTotalSupplier,
                String leftLabel,
                String rightLabel) {
            this.splitTotalSupplier = Objects.requireNonNull(splitTotalSupplier, "splitTotalSupplier is null");
            this.leftLabel = Objects.requireNonNull(leftLabel, "leftLabel is null");
            this.rightLabel = Objects.requireNonNull(rightLabel, "rightLabel is null");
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
         * Adds an optional secondary integer predicate evaluated alongside range checks.
         *
         * @param validator predicate validating the chosen integer
         * @return this builder
         */
        public Builder validator(BiPredicate<GameActionView, Integer> validator) {
            this.extraValidator = Objects.requireNonNull(validator, "validator is null");
            return this;
        }

        /**
         * Builds the immutable {@link NumberRangeArgument}.
         *
         * @return configured argument instance
         */
        public NumberRangeArgument build() {
            return new NumberRangeArgument(this);
        }
    }
}
