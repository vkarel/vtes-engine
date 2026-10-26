package net.vekn.vtes.exceptions;

public class ValueFormatException extends RuntimeException {
    private final String value;
    private final Class<?> targetType;

    public ValueFormatException(String value, Class<?> targetType) {
        this(value, targetType, null);
    }

    public ValueFormatException(String value, Class<?> targetType, Throwable cause) {
        super(String.format("Cannot convert '%s' to %s", value, targetType.getName()), cause);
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
