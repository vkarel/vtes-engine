package net.vekn.vtes.enums;

import net.vekn.vtes.client.ArgumentPromptSpec;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Canonical Blood Brothers circles in VTES.
 * <p>
 * Every printed circle Blood Brother belongs to one of these five circles (stored on {@code Card.SUBTYPE}).
 * Vampires without a circle designation (such as non-Blood Brothers or an unassigned {@code New Blood})
 * each belong to their own unique circle of one ({@code [LSJ 20020609]}, {@code [ANK 20211113]}).
 */
public enum BloodBrotherCircle {

    /**
     * Budapest circle (Group 6: Ági, Dorka, Gabi, Viri, Zizi).
     */
    BUDAPEST("Budapest", "Budapest Circle"),

    /**
     * Chicago circle (Group 2: Barry, Jerry, Larry, Terry, Tom).
     */
    CHICAGO("Chicago", "Chicago Circle"),

    /**
     * Kiev circle (Group 5: Danylo, Gavrylo, Kyrylo, Pavlo, Volo).
     */
    KIEV("Kiev", "Kiev Circle"),

    /**
     * Mexico City circle (Group 4: Hermana Hambrienta Mayor, Hermana Hambrienta Menor).
     */
    MEXICO_CITY("Mexico City", "Mexico City Circle"),

    /**
     * Torrance circle (Group 2: Ilse, Jack, Karl, Mark, Truman).
     */
    TORRANCE("Torrance", "Torrance Circle");

    /**
     * Prefix used on serialized option/attribute values representing a specific vampire's
     * unique circle of one ({@code [ANK 20211113]}).
     */
    public static final String UNIQUE_CIRCLE_PREFIX = "unique:";

    /**
     * Option token representing a vampire's own unique circle of one (used by {@code New Blood}).
     */
    public static final String UNIQUE_TOKEN = "Unique";

    private static final List<ArgumentPromptSpec.OptionItem> STANDARD_OPTION_ITEMS = Arrays.stream(values())
            .map(BloodBrotherCircle::toOptionItem)
            .toList();

    private final String displayName;
    private final String circleLabel;

    BloodBrotherCircle(String displayName, String circleLabel) {
        this.displayName = displayName;
        this.circleLabel = circleLabel;
    }

    /**
     * Returns the canonical short circle name stored in {@code Card.SUBTYPE} and circle choice attributes
     * (e.g., {@code "Chicago"}, {@code "Mexico City"}).
     *
     * @return canonical circle display name
     */
    public String displayName() {
        return displayName;
    }

    /**
     * Returns the full human-readable circle label for UI prompts (e.g., {@code "Chicago Circle"}).
     *
     * @return full circle label
     */
    public String circleLabel() {
        return circleLabel;
    }

    /**
     * Converts this circle into an {@link ArgumentPromptSpec.OptionItem}.
     *
     * @return option item using {@link #displayName()} as value and {@link #circleLabel()} as label
     */
    public ArgumentPromptSpec.OptionItem toOptionItem() {
        return new ArgumentPromptSpec.OptionItem(displayName, circleLabel);
    }

    /**
     * Returns the immutable list of {@link ArgumentPromptSpec.OptionItem} entries for all five
     * canonical Blood Brothers circles.
     *
     * @return immutable list of standard circle options
     */
    public static List<ArgumentPromptSpec.OptionItem> standardOptionItems() {
        return STANDARD_OPTION_ITEMS;
    }

    /**
     * Resolves a raw circle string (enum name, {@link #displayName()}, or {@link #circleLabel()},
     * case-insensitively) to its canonical {@link BloodBrotherCircle}.
     *
     * @param raw raw circle name, may be {@code null} or blank
     * @return matching {@link BloodBrotherCircle}, or empty if unrecognized
     */
    public static Optional<BloodBrotherCircle> fromName(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String trimmed = raw.trim();
        for (BloodBrotherCircle circle : values()) {
            if (circle.displayName.equalsIgnoreCase(trimmed)
                    || circle.circleLabel.equalsIgnoreCase(trimmed)
                    || circle.name().equalsIgnoreCase(trimmed)) {
                return Optional.of(circle);
            }
        }
        String normalizedEnum = trimmed.toUpperCase(Locale.ROOT).replace(' ', '_');
        for (BloodBrotherCircle circle : values()) {
            if (circle.name().equals(normalizedEnum)) {
                return Optional.of(circle);
            }
        }
        return Optional.empty();
    }

    /**
     * Normalizes a circle string to its canonical {@link #displayName()} when it matches one of the
     * standard circles, or returns the trimmed original string otherwise.
     *
     * @param raw raw circle token, may be {@code null}
     * @return normalized circle token, or {@code null} when {@code raw} is {@code null} or blank
     */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        return fromName(trimmed).map(BloodBrotherCircle::displayName).orElse(trimmed);
    }
}
