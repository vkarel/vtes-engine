package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

public record EnumAttributeEffect<E extends Enum<E>>(
        String attribute,
        Class<E> enumClass,
        UnaryOperator<E> modifier,
        String description,
        Predicate<View> condition
) implements AttributeEffect {

    public EnumAttributeEffect {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(enumClass, "enumClass is null");
        Objects.requireNonNull(modifier, "modifier is null");
    }

    public EnumAttributeEffect(
            String attribute,
            Class<E> enumClass,
            UnaryOperator<E> modifier,
            String description) {
        this(attribute, enumClass, modifier, description, null);
    }

    public static <E extends Enum<E>> EnumAttributeEffect<E> set(
            String attribute,
            E newValue,
            String description) {
        return set(attribute, newValue, description, null);
    }

    public static <E extends Enum<E>> EnumAttributeEffect<E> set(
            String attribute,
            E newValue,
            String description,
            Predicate<View> condition) {
        Objects.requireNonNull(newValue, "newValue is null");
        @SuppressWarnings("unchecked")
        Class<E> clazz = (Class<E>) newValue.getClass();
        return new EnumAttributeEffect<>(attribute, clazz, existing -> newValue, description, condition);
    }

    public static <E extends Enum<E>> EnumAttributeEffect<E> of(
            String attribute,
            Class<E> enumClass,
            UnaryOperator<E> modifier,
            String description) {
        return new EnumAttributeEffect<>(attribute, enumClass, modifier, description, null);
    }

    public static <E extends Enum<E>> EnumAttributeEffect<E> of(
            String attribute,
            Class<E> enumClass,
            UnaryOperator<E> modifier,
            String description,
            Predicate<View> condition) {
        return new EnumAttributeEffect<>(attribute, enumClass, modifier, description, condition);
    }

    @Override
    public boolean test(View host) {
        return condition == null || host == null || condition.test(host);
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

