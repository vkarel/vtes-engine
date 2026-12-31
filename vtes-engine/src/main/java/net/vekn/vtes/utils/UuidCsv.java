package net.vekn.vtes.utils;

import java.util.*;

/**
 * Shared serialization helpers for comma-separated UUID lists, string lists, and {@code key=int}
 * maps stored in serialized {@link net.vekn.vtes.model.Entity} attributes.
 */
public final class UuidCsv {
    private UuidCsv() {
    }

    /**
     * Parses a comma-separated string of UUIDs into an immutable list, skipping blank or
     * malformed tokens.
     *
     * @param raw comma-separated UUID string, may be {@code null} or blank
     * @return immutable list of parsed UUIDs in encounter order
     */
    public static List<UUID> parseList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                parseOptional(trimmed).ifPresent(result::add);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Encodes a collection of UUIDs into a comma-separated string, returning {@code ""} when
     * {@code ids} is {@code null} or empty.
     *
     * @param ids collection of UUIDs (null entries are skipped)
     * @return comma-separated string, never {@code null}
     */
    public static String encode(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (UUID id : ids) {
            if (id == null) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(',');
            }
            sb.append(id);
        }
        return sb.toString();
    }

    /**
     * Encodes a collection of UUIDs into a comma-separated string, or {@code null} when empty.
     *
     * @param ids collection of UUIDs
     * @return comma-separated string, or {@code null} if empty
     */
    public static String encodeOrNull(Collection<UUID> ids) {
        String encoded = encode(ids);
        return encoded.isEmpty() ? null : encoded;
    }

    /**
     * Returns {@code true} if {@code raw} contains {@code id}.
     *
     * @param raw comma-separated UUID string, may be {@code null}
     * @param id  UUID to test, may be {@code null}
     * @return {@code true} if {@code id} is present in {@code raw}
     */
    public static boolean contains(String raw, UUID id) {
        if (raw == null || raw.isBlank() || id == null) {
            return false;
        }
        return parseList(raw).contains(id);
    }

    /**
     * Appends {@code id} to {@code raw} if not already present.
     *
     * @param raw existing comma-separated UUID string, may be {@code null}
     * @param id  UUID to append, may be {@code null}
     * @return updated comma-separated string (or {@code raw} unchanged when {@code id} is null)
     */
    public static String appendUnique(String raw, UUID id) {
        if (id == null) {
            return raw;
        }
        List<UUID> current = new ArrayList<>(parseList(raw));
        if (!current.contains(id)) {
            current.add(id);
        }
        return encode(current);
    }

    /**
     * Removes all occurrences of {@code id} from {@code raw}, returning {@code null} if empty.
     *
     * @param raw existing comma-separated UUID string, may be {@code null}
     * @param id  UUID to remove, may be {@code null}
     * @return updated comma-separated string, or {@code null} when no UUIDs remain
     */
    public static String remove(String raw, UUID id) {
        if (raw == null || raw.isBlank() || id == null) {
            return raw != null && !raw.isBlank() ? raw : null;
        }
        List<UUID> current = new ArrayList<>(parseList(raw));
        current.removeIf(id::equals);
        return encodeOrNull(current);
    }

    /**
     * Parses a single UUID string safely without throwing.
     *
     * @param raw string value, may be {@code null} or blank
     * @return optional parsed UUID, or empty if blank/malformed
     */
    public static Optional<UUID> parseOptional(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(raw.trim()));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    /**
     * Parses a comma-separated string into trimmed non-empty tokens.
     *
     * @param raw comma-separated string, may be {@code null} or blank
     * @return immutable list of trimmed non-empty strings
     */
    public static List<String> parseStringList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return List.copyOf(values);
    }

    /**
     * Parses a comma-separated {@code key=int} map preserving insertion order, skipping blank or
     * malformed entries.
     *
     * @param raw serialized {@code key=int} CSV string, may be {@code null} or blank
     * @return mutable {@link LinkedHashMap} of parsed entries
     */
    public static Map<String, Integer> parseIntMap(String raw) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            int sep = entry.indexOf('=');
            if (sep <= 0 || sep >= entry.length() - 1) {
                continue;
            }
            String key = entry.substring(0, sep).trim();
            String val = entry.substring(sep + 1).trim();
            if (key.isEmpty()) {
                continue;
            }
            try {
                result.put(key, Integer.parseInt(val));
            } catch (NumberFormatException ignored) {
                // Skip malformed entry
            }
        }
        return result;
    }

    /**
     * Encodes a {@code key -> int} map into a comma-separated {@code key=int} string, or
     * {@code null} when empty.
     *
     * @param map map to encode, may be {@code null}
     * @return encoded string, or {@code null} if empty
     */
    public static String encodeIntMap(Map<String, Integer> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank() || entry.getValue() == null) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(',');
            }
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.isEmpty() ? null : sb.toString();
    }
}
