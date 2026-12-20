package net.vekn.vtes.exceptions;

/**
 * Exception thrown when a serialized attribute string value cannot be parsed or converted
 * into its requested target type.
 */
public class ValueFormatException extends RuntimeException {
    /**
     * The raw string value that failed conversion.
     */
    private final String value;
    /**
     * The target class type that conversion was attempted for.
     */
    private final Class<?> targetType;

    /**
     * Constructs a default value format exception indicating a null value.
     */
    public ValueFormatException() {
        this("Value is null", null, null, null);
    }

    /**
     * Constructs a new value format exception for a value that cannot be converted to a target type.
     *
     * @param value      the raw string value that failed conversion
     * @param targetType the intended target type class
     */
    public ValueFormatException(String value, Class<?> targetType) {
        this(value, targetType, null);
    }

    /**
     * Constructs a new value format exception with an underlying cause.
     *
     * @param value      the raw string value that failed conversion
     * @param targetType the intended target type class
     * @param cause      the underlying cause
     */
    public ValueFormatException(String value, Class<?> targetType, Throwable cause) {
        this(String.format("Cannot convert '%s' to %s", value, targetType.getName()), value, targetType, cause);
    }

    /**
     * Constructs a new value format exception with a custom message, raw value, target type, and cause.
     *
     * @param message    the detail message
     * @param value      the raw string value that failed conversion
     * @param targetType the intended target type class
     * @param cause      the underlying cause
     */
    public ValueFormatException(String message, String value, Class<?> targetType, Throwable cause) {
        super(message, cause);
        this.value = value;
        this.targetType = targetType;
    }

    /**
     * Returns the raw string value that failed conversion.
     *
     * @return the raw string value
     */
    public String value() {
        return value;
    }

    /**
     * Returns the class of the target type that conversion was attempted for.
     *
     * @return the target type class
     */
    public Class<?> targetType() {
        return targetType;
    }
}
