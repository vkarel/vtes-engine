package net.vekn.vtes.model;

import java.util.Objects;
import java.util.UUID;

import java.util.function.Function;
import java.util.function.Supplier;

import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.utils.Conversions;

@FunctionalInterface
public interface AttributeSupplier<T> {
    T get();

    default AttributeSupplier<T> onEmpty(Supplier<T> getDefault) {
        return () -> {
            T value = get();
            return value == null ? getDefault.get() : value;
        };
    }

    default AttributeSupplier<T> throwIfEmpty() {
        return onEmpty(() -> {
            throw new ValueFormatException();
        });
    }

    default <E extends Throwable> AttributeSupplier<T> onCatch(Class<E> exceptionClass, Function<E, T> onThrow) {
        return () -> {
            try {
                return get();
            } catch (Throwable e) {
                if (exceptionClass.isInstance(e)) {
                    return onThrow.apply(exceptionClass.cast(e));
                }
                throw e;
            }
        };
    }

    default AttributeSupplier<T> onValueFormatError(Function<ValueFormatException, T> onThrow) {
        return () -> {
            try {
                return get();
            } catch (ValueFormatException e) {
                return onThrow.apply(e);
            }
        };
    }

    default AttributeSupplier<Integer> asInteger() {
        return map(value -> Conversions.toInteger(value.toString()));
    }

    default AttributeSupplier<UUID> asId() {
        return map(value -> Conversions.toId(value.toString()));
    }

    default <U extends Enum<U>> AttributeSupplier<U> asEnum(Class<U> enumClass) {
        return map(value -> Conversions.toEnum(value.toString(), enumClass));
    }

    default <U> AttributeSupplier<U> map(Function<T, U> mapper) {
        return () -> mapper.apply(get());
    }

    static <U> AttributeSupplier<U> from(Supplier<U> getter) {
        Objects.requireNonNull(getter, "Getter cannot be null");
        return () -> getter.get();
    }

}
