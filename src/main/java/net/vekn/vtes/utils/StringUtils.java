package net.vekn.vtes.utils;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility methods for string manipulation and formatting.
 */
public class StringUtils {
    private StringUtils() {
    }

    /**
     * Formats a map into a sorted, deterministic key-value string representation.
     *
     * @param map the map to format
     * @return the formatted string in the format {@code {key1="val1", key2="val2"}}
     */
    public static String mapToString(Map<String, String> map) {
        return map.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(it -> String.format("%s=\"%s\"", it.getKey(), it.getValue()))
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
