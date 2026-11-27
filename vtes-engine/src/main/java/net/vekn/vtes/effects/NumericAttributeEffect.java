package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Attribute effect record that applies an integer unary operator or delta to a numeric attribute value.
 *
 * @param attribute   the target attribute name
 * @param modifier    the integer modifier operation
 * @param description explanatory text describing this effect
 * @param condition   optional predicate required on the host view
 * @param effectLevel optional effect level marker required on the provider view
 */
public record NumericAttributeEffect(
        String attribute,
        IntUnaryOperator modifier,
        String description,
        Predicate<View> condition,
        String effectLevel
) implements AttributeEffect {

    /**
     * Compact constructor validating non-null requirements.
     */
    public NumericAttributeEffect {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(modifier, "modifier is null");
    }

    /**
     * Convenience constructor without host condition or effect level filter.
     *
     * @param attribute   the target attribute name
     * @param modifier    the integer modifier operation
     * @param description explanatory text describing this effect
     */
    public NumericAttributeEffect(String attribute, IntUnaryOperator modifier, String description) {
        this(attribute, modifier, description, null, null);
    }

    /**
     * Convenience constructor without effect level filter.
     *
     * @param attribute   the target attribute name
     * @param modifier    the integer modifier operation
     * @param description explanatory text describing this effect
     * @param condition   optional predicate required on the host view
     */
    public NumericAttributeEffect(
            String attribute,
            IntUnaryOperator modifier,
            String description,
            Predicate<View> condition) {
        this(attribute, modifier, description, condition, null);
    }

    /**
     * Creates an effect that adds a delta to an integer attribute unconditionally.
     *
     * @param attribute   the target attribute name
     * @param delta       the amount to add (positive or negative)
     * @param description explanatory text
     * @return the numeric attribute effect
     */
    public static NumericAttributeEffect delta(String attribute, int delta, String description) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description, null, null);
    }

    /**
     * Creates an effect that adds a delta to an integer attribute when the provider matches {@code effectLevel}.
     *
     * @param attribute   the target attribute name
     * @param delta       the amount to add (positive or negative)
     * @param description explanatory text
     * @param effectLevel required effect level marker on the provider view, or {@code null}
     * @return the numeric attribute effect
     */
    public static NumericAttributeEffect delta(String attribute, int delta, String description, String effectLevel) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description, null, effectLevel);
    }

    /**
     * Creates an effect that adds a delta to an integer attribute conditionally.
     *
     * @param attribute   the target attribute name
     * @param delta       the amount to add (positive or negative)
     * @param description explanatory text
     * @param condition   predicate to test on host view
     * @return the numeric attribute effect
     */
    public static NumericAttributeEffect delta(String attribute, int delta, String description, Predicate<View> condition) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description, condition, null);
    }

    /**
     * Creates an effect that adds a delta to an integer attribute conditionally for a specific effect level.
     *
     * @param attribute   the target attribute name
     * @param delta       the amount to add (positive or negative)
     * @param description explanatory text
     * @param condition   predicate to test on host view
     * @param effectLevel required effect level marker on the provider view, or {@code null}
     * @return the numeric attribute effect
     */
    public static NumericAttributeEffect delta(
            String attribute,
            int delta,
            String description,
            Predicate<View> condition,
            String effectLevel) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description, condition, effectLevel);
    }

    @Override
    public boolean test(View host) {
        return condition == null || host == null || condition.test(host);
    }

    @Override
    public Value<String> alter(Value<String> current) {
        int currentNum = 0;
        if (current != null && current.value() != null && !current.value().isBlank()) {
            currentNum = Conversions.optionalInteger(current.value()).orElse(0);
        }
        int alteredNum = modifier.applyAsInt(currentNum);
        return current != null ? current.alter(String.valueOf(alteredNum), description)
                : Value.of(String.valueOf(alteredNum), description);
    }
}

