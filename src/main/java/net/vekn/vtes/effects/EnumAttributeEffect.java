package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.UnaryOperator;

import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.Value;

public record EnumAttributeEffect<E extends Enum<E>>(
        String attribute,
        Class<E> enumClass,
        UnaryOperator<E> modifier,
        String description
) implements AttributeEffect {

    public EnumAttributeEffect {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(enumClass, "enumClass is null");
        Objects.requireNonNull(modifier, "modifier is null");
    }

    public static <E extends Enum<E>> EnumAttributeEffect<E> set(
            String attribute,
            E newValue,
            String description) {
        Objects.requireNonNull(newValue, "newValue is null");
        @SuppressWarnings("unchecked")
        Class<E> clazz = (Class<E>) newValue.getClass();
        return new EnumAttributeEffect<>(attribute, clazz, existing -> newValue, description);
    }

    public static <E extends Enum<E>> EnumAttributeEffect<E> of(
            String attribute,
            Class<E> enumClass,
            UnaryOperator<E> modifier,
            String description) {
        return new EnumAttributeEffect<>(attribute, enumClass, modifier, description);
    }

    @Override
    public Value<String> alter(Value<String> current) {
        E currentEnum = null;
        if (current != null && current.value() != null && !current.value().isBlank()) {
            currentEnum = Conversions.toEnum(current.value(), enumClass);
        }
        E alteredEnum = modifier.apply(currentEnum);
        String alteredStr = alteredEnum != null ? alteredEnum.name() : null;
        return current != null ? current.alter(alteredStr, description)
                : Value.of(alteredStr, description);
    }
}

