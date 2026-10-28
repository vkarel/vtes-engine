package net.vekn.vtes.model;

import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.utils.Conversions;

public interface AttributeProvider {
    String get(String key);

    default <U> U convertedGet(Function<String, U> conversion, String attribute) {
        return conversion.apply(get(attribute));
    }

    default Integer getInteger(String attribute) {
        return convertedGet(Conversions::toInteger, attribute);
    }

    default <U extends Enum<U>> U getEnum(String attribute, Class<U> enumClass) {
        return convertedGet(value -> Conversions.toEnum(value, enumClass), attribute);
    }

    default UUID getId(String attribute) {
        return convertedGet(Conversions::toId, attribute);
    }
}
