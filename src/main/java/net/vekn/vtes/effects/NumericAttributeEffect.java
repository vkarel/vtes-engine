package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.IntUnaryOperator;

import net.vekn.vtes.views.Value;

public record NumericAttributeEffect(
        String attribute,
        IntUnaryOperator modifier,
        String description
) implements AttributeEffect {

    public NumericAttributeEffect {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(modifier, "modifier is null");
    }

    public static NumericAttributeEffect delta(String attribute, int delta, String description) {
        return new NumericAttributeEffect(attribute, val -> val + delta, description);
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

