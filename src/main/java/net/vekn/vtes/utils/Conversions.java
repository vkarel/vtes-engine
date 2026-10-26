package net.vekn.vtes.utils;

import java.util.UUID;

import net.vekn.vtes.exceptions.ValueFormatException;

public final class Conversions {
    private Conversions() { }

    public static Integer toInteger(String value) {
        try {
            return Integer.valueOf(value);
        }
        catch(NumberFormatException e) {
            throw new ValueFormatException(value, Integer.class, e);
        }
    }

    public static UUID toId(String value) {
        try {
            return UUID.fromString(value);
        }
        catch(IllegalArgumentException e) {
            throw new ValueFormatException(value, UUID.class, e);
        }
    }

    public static <T extends Enum<T>> T toEnum(String value, Class<T> enumClass) {
        try {
            return Enum.valueOf(enumClass, value);
        }
        catch(IllegalArgumentException e) {
            throw new ValueFormatException(value, enumClass, e);
        }
    }
}
