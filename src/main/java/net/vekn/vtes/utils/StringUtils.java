package net.vekn.vtes.utils;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StringUtils {
    private StringUtils() { }

    public static String mapToString(Map<String, String> map) {
        return map.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(it -> String.format("%s=\"%s\"", it.getKey(), it.getValue()))
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
