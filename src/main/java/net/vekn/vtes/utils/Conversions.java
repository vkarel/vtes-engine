package net.vekn.vtes.utils;

import java.util.UUID;

import net.vekn.vtes.exceptions.ValueFormatException;

/**
 * Utility methods for parsing serialized attribute strings into strongly typed values.
 */
public final class Conversions {
    private Conversions() { }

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
        }
        catch(NumberFormatException e) {
            throw new ValueFormatException(value, Integer.class, e);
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
        try {
            return UUID.fromString(value);
        }
        catch(IllegalArgumentException e) {
            throw new ValueFormatException(value, UUID.class, e);
        }
    }

    /**
     * Parses a string value into an enum constant of the specified enum class.
     *
     * @param <T> the enum type
     * @param value the string name of the enum constant
     * @param enumClass the class of the enum
     * @return the matching enum constant
     * @throws ValueFormatException if {@code value} does not match any constant in the enum
     */
    public static <T extends Enum<T>> T toEnum(String value, Class<T> enumClass) {
        try {
            return Enum.valueOf(enumClass, value);
        }
        catch(IllegalArgumentException e) {
            throw new ValueFormatException(value, enumClass, e);
        }
    }
}
