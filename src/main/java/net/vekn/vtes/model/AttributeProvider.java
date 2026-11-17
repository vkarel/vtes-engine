package net.vekn.vtes.model;

import java.util.Optional;

/**
 * Provider interface for querying key-value string attributes.
 */
public interface AttributeProvider {
    /**
     * Retrieves the raw string value of the attribute for the given key.
     *
     * @param key the attribute name/key
     * @return the attribute value, or {@code null} if not set
     */
    String get(String key);

    /**
     * Retrieves the optional string value of the attribute for the given key.
     *
     * @param key the attribute name/key
     * @return an {@link Optional} containing the attribute value if present, or empty
     */
    default Optional<String> getOptional(String key) {
        return Optional.ofNullable(get(key));
    }
}
