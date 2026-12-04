package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Structured, serializable localization descriptor sent to clients alongside a plain English
 * {@code fallback} string so UI layers can translate composed game descriptions (strikes,
 * combat effects, actions, and modifiers) into any supported locale.
 *
 * @param key       optional i18n translation key (nullable for literal or composite descriptors)
 * @param params    optional interpolation parameters (primitives or nested {@link ClientLocalizedText})
 * @param parts     optional ordered child descriptors to be joined using {@code separator}
 * @param separator optional separator used when joining {@code parts} (defaults to {@code ", "} on client)
 * @param fallback  English fallback text used when no translation key matches
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientLocalizedText(
        String key,
        Map<String, Object> params,
        List<ClientLocalizedText> parts,
        String separator,
        String fallback) {

    /**
     * Compact constructor defensively copying {@code params} and {@code parts} when non-empty.
     */
    public ClientLocalizedText {
        params = params != null && !params.isEmpty()
                ? Collections.unmodifiableMap(new LinkedHashMap<>(params))
                : null;
        parts = parts != null && !parts.isEmpty() ? List.copyOf(parts) : null;
    }

    /**
     * Creates a simple keyed localized text descriptor with an English fallback.
     *
     * @param key      translation key, must not be blank
     * @param fallback English fallback text
     * @return localized text descriptor
     */
    public static ClientLocalizedText of(String key, String fallback) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Localization key must not be blank");
        }
        return new ClientLocalizedText(key, null, null, null, fallback);
    }

    /**
     * Creates a parameterized keyed localized text descriptor with an English fallback.
     *
     * @param key      translation key, must not be blank
     * @param params   interpolation parameters, may be null or empty
     * @param fallback English fallback text
     * @return localized text descriptor
     */
    public static ClientLocalizedText of(String key, Map<String, Object> params, String fallback) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Localization key must not be blank");
        }
        return new ClientLocalizedText(key, params, null, null, fallback);
    }

    /**
     * Creates a composite localized text descriptor joining {@code parts} with {@code separator}.
     *
     * @param parts     ordered list of child descriptors, must not be null or empty
     * @param separator separator string between translated parts, must not be null
     * @param fallback  English fallback text
     * @return composite localized text descriptor
     */
    public static ClientLocalizedText join(List<ClientLocalizedText> parts, String separator, String fallback) {
        Objects.requireNonNull(parts, "parts is null");
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("parts must not be empty");
        }
        Objects.requireNonNull(separator, "separator is null");
        return new ClientLocalizedText(null, null, parts, separator, fallback);
    }

    /**
     * Creates an untranslated literal text descriptor carrying only {@code fallback}.
     *
     * @param fallback literal text
     * @return literal localized text descriptor
     */
    public static ClientLocalizedText literal(String fallback) {
        return new ClientLocalizedText(null, null, null, null, fallback);
    }
}
