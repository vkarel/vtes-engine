package net.vekn.vtes.utils;

import net.vekn.vtes.exceptions.ValueFormatException;

import java.util.Optional;
import java.util.UUID;

/**
 * Utility methods for parsing serialized attribute strings into strongly typed values.
 */
public final class Conversions {
    private Conversions() {
    }

    /**
     * Parses a string value into an {@link Integer}.
     *
     * @param value the string value to parse
     * @return the parsed integer
     * @throws ValueFormatException if {@code value} cannot be parsed as an integer
     */
    public static Integer toInteger(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            throw new ValueFormatException(value, Integer.class, e);
        }
    }

    /**
     * Attempts to parse a string value into an {@link Integer}, returning empty on null or parse failure.
     *
     * @param value the string value to parse
     * @return an optional containing the parsed integer, or empty if parsing fails
     */
    public static Optional<Integer> optionalInteger(String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(toInteger(value));
        } catch (ValueFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * Parses a string value into a {@link UUID}.
     *
     * @param value the string value to parse
     * @return the parsed UUID
     * @throws ValueFormatException if {@code value} cannot be parsed as a UUID
     */
    public static UUID toId(String value) {
        if (value == null) {
            throw new ValueFormatException(null, UUID.class);
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new ValueFormatException(value, UUID.class, e);
        }
    }

    /**
     * Attempts to parse a string value into a {@link UUID}, returning empty on null or parse failure.
     *
     * @param value the string value to parse
     * @return an optional containing the parsed UUID, or empty if parsing fails
     */
    public static Optional<UUID> optionalId(String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(toId(value));
        } catch (ValueFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * Parses a string value into an enum constant of the specified enum class.
     *
     * @param <T>       the enum type
     * @param value     the string name of the enum constant
     * @param enumClass the class of the enum
     * @return the matching enum constant
     * @throws ValueFormatException if {@code value} does not match any constant in the enum
     */
    public static <T extends Enum<T>> T toEnum(String value, Class<T> enumClass) {
        if (value == null || enumClass == null) {
            throw new ValueFormatException(value, enumClass);
        }
        if (enumClass == net.vekn.vtes.enums.Clan.class) {
            return net.vekn.vtes.enums.Clan.fromName(value)
                    .map(enumClass::cast)
                    .orElseThrow(() -> new ValueFormatException(value, enumClass));
        }
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException e) {
            throw new ValueFormatException(value, enumClass, e);
        }
    }

    /**
     * Attempts to parse a string value into an enum constant, returning empty on null or parse failure.
     *
     * @param <T>       the enum type
     * @param value     the string name of the enum constant
     * @param enumClass the class of the enum
     * @return an optional containing the matching enum constant, or empty if parsing fails
     */
    public static <T extends Enum<T>> Optional<T> optionalEnum(String value, Class<T> enumClass) {
        if (value == null || enumClass == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(toEnum(value, enumClass));
        } catch (ValueFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * Parses a string value into a {@link Boolean}.
     *
     * @param value the string value to parse
     * @return the parsed boolean
     */
    public static Boolean toBoolean(String value) {
        return Boolean.valueOf(value);
    }

    /**
     * Attempts to parse a string value into a {@link Boolean}, returning empty on null.
     *
     * @param value the string value to parse
     * @return an optional containing the parsed boolean, or empty if {@code value} is null
     */
    public static Optional<Boolean> optionalBoolean(String value) {
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(toBoolean(value));
    }
}
