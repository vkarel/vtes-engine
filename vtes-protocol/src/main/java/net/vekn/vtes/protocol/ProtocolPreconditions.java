package net.vekn.vtes.protocol;

import java.util.Objects;

/**
 * Lightweight validation helpers shared by {@code vtes-protocol} record compact constructors.
 */
public final class ProtocolPreconditions {

    private ProtocolPreconditions() {
    }

    /**
     * Validates that {@code value} is neither {@code null} nor blank.
     *
     * @param value     string to validate
     * @param fieldName diagnostic field name used in exception messages
     * @return the validated string
     * @throws NullPointerException     if {@code value} is {@code null}
     * @throws IllegalArgumentException if {@code value} is blank
     */
    public static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is blank");
        }
        return value;
    }

    /**
     * Normalizes a nullable string by returning {@code null} when {@code null} or blank,
     * otherwise returning {@code value} unchanged.
     *
     * @param value optional string
     * @return {@code value} if non-blank, or {@code null}
     */
    public static String blankToNull(String value) {
        return value != null && !value.isBlank() ? value : null;
    }

    /**
     * Validates that {@code value} is strictly positive ({@code > 0}).
     *
     * @param value     numeric value to validate
     * @param fieldName diagnostic field name
     * @return the validated value
     * @throws IllegalArgumentException if {@code value <= 0}
     */
    public static long requirePositive(long value, String fieldName) {
        if (value <= 0L) {
            throw new IllegalArgumentException(fieldName + " must be > 0, got: " + value);
        }
        return value;
    }

    /**
     * Validates that {@code value} is at least {@code min}.
     *
     * @param value     numeric value to validate
     * @param min       inclusive lower bound
     * @param fieldName diagnostic field name
     * @return the validated value
     * @throws IllegalArgumentException if {@code value < min}
     */
    public static long requireAtLeast(long value, long min, String fieldName) {
        if (value < min) {
            throw new IllegalArgumentException(fieldName + " must be >= " + min + ", got: " + value);
        }
        return value;
    }

    /**
     * Validates that {@code value} is non-negative ({@code >= 0}).
     *
     * @param value     numeric value to validate
     * @param fieldName diagnostic field name
     * @return the validated value
     * @throws IllegalArgumentException if {@code value < 0}
     */
    public static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must be >= 0, got: " + value);
        }
        return value;
    }
}
