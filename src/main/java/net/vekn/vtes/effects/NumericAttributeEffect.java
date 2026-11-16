package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

public record NumericAttributeEffect(
        String attribute,
        IntUnaryOperator modifier,
        String description,
        Predicate<View> condition
) implements AttributeEffect {

    public NumericAttributeEffect {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(modifier, "modifier is null");
    }

    public NumericAttributeEffect(String attribute, IntUnaryOperator modifier, String description) {
        this(attribute, modifier, description, null);
    }

    public static NumericAttributeEffect delta(String attribute, int delta, String description) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description, null);
    }

    public static NumericAttributeEffect delta(String attribute, int delta, String description, Predicate<View> condition) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description, condition);
    }

    @Override
    public boolean test(View host) {
        return condition == null || host == null || condition.test(host);
    }

    @Override
    public Value<String> alter(Value<String> current) {
        int currentNum = 0;
        if (current != null && current.value() != null && !current.value().isBlank()) {
            currentNum = Integer.parseInt(current.value());
        }
        int alteredNum = modifier.applyAsInt(currentNum);
        return current != null ? current.alter(String.valueOf(alteredNum), description)
                : Value.of(String.valueOf(alteredNum), description);
    }
}

