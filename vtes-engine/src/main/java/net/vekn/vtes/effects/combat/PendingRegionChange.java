package net.vekn.vtes.effects.combat;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;

/**
 * Immutable serializable record capturing a minion's queued transition out of {@link Region#READY}
 * to be processed asynchronously at end of combat (e.g. vampire to torpor/ash heap, standard ally to
 * ash heap, or Imbued to {@link Region#INCAPACITATED}).
 *
 * @param minionId     UUID of the affected minion entity, must not be null
 * @param targetRegion destination region ({@link Region#TORPOR}, {@link Region#INCAPACITATED}, or {@link Region#ASH_HEAP}), must not be null
 * @param cause        attributed cause explaining why the minion is leaving ready region, must not be null
 */
public record PendingRegionChange(
        UUID minionId,
        Region targetRegion,
        RegionChangeCause cause) {

    /**
     * Compact constructor validating non-null fields.
     */
    public PendingRegionChange {
        Objects.requireNonNull(minionId, "minionId is null");
        Objects.requireNonNull(targetRegion, "targetRegion is null");
        Objects.requireNonNull(cause, "cause is null");
    }

    /**
     * Encodes this entry as {@code "<minionId>=<targetRegion>:<cause>"}.
     *
     * @return encoded string representation
     */
    public String encode() {
        return minionId + "=" + targetRegion.name() + ":" + cause.name();
    }

    /**
     * Decodes a single {@link PendingRegionChange} entry produced by {@link #encode()}.
     *
     * @param encoded encoded entry string, must not be null
     * @return decoded {@link PendingRegionChange}
     * @throws NullPointerException     if {@code encoded} is null
     * @throws IllegalArgumentException if the format or enum/UUID values are invalid
     */
    public static PendingRegionChange decode(String encoded) {
        Objects.requireNonNull(encoded, "encoded pending region change is null");
        int eqIdx = encoded.indexOf('=');
        int colonIdx = encoded.indexOf(':', eqIdx + 1);
        if (eqIdx <= 0 || colonIdx <= eqIdx + 1 || colonIdx >= encoded.length() - 1) {
            throw new IllegalArgumentException("Malformed PendingRegionChange encoding: '" + encoded + "'");
        }
        UUID minionId = UUID.fromString(encoded.substring(0, eqIdx));
        Region region = Region.valueOf(encoded.substring(eqIdx + 1, colonIdx));
        RegionChangeCause cause = RegionChangeCause.valueOf(encoded.substring(colonIdx + 1));
        return new PendingRegionChange(minionId, region, cause);
    }

    /**
     * Encodes an insertion-ordered map of pending region changes as a comma-delimited string.
     *
     * @param changes map of minion UUID to pending change, may be null or empty
     * @return encoded attribute string (empty when empty)
     */
    public static String encodeMap(Map<UUID, PendingRegionChange> changes) {
        if (changes == null || changes.isEmpty()) {
            return "";
        }
        return String.join(",", changes.values().stream().map(PendingRegionChange::encode).toList());
    }

    /**
     * Decodes a comma-delimited string from {@link #encodeMap(Map)} into an insertion-ordered
     * unmodifiable map keyed by minion UUID.
     *
     * @param encoded serialized map string, may be null or blank
     * @return unmodifiable insertion-ordered map of pending region changes
     * @throws IllegalArgumentException if any entry is malformed
     */
    public static Map<UUID, PendingRegionChange> decodeMap(String encoded) {
        if (encoded == null || encoded.isBlank()) {
            return Map.of();
        }
        Map<UUID, PendingRegionChange> result = new LinkedHashMap<>();
        String[] entries = encoded.split(",", -1);
        for (String entry : entries) {
            if (!entry.isBlank()) {
                PendingRegionChange parsed = decode(entry.trim());
                result.put(parsed.minionId(), parsed);
            }
        }
        return Collections.unmodifiableMap(result);
    }
}
