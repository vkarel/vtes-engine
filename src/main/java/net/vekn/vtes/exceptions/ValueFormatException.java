package net.vekn.vtes.exceptions;

public class ValueFormatException extends RuntimeException {
    private final String value;
    private final Class<?> targetType;

    public ValueFormatException() {
        this("Value is null", null, null, null);
    }

    public ValueFormatException(String value, Class<?> targetType) {
        this(value, targetType, null);
    }

    public ValueFormatException(String value, Class<?> targetType, Throwable cause) {
        this(String.format("Cannot convert '%s' to %s", value, targetType.getName()), value, targetType, cause);
    }

    public ValueFormatException(String message, String value, Class<?> targetType, Throwable cause) {
        super(message, cause);
        this.value = value;
        this.targetType = targetType;
    }

    public String value() {
        return value;
    }

    public Class<?> targetType() {
        return targetType;
    }
}
