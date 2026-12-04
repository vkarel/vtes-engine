package net.vekn.vtes.triggers;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;

/**
 * Immutable context payload passed when a trigger point fires and when matched triggers execute.
 *
 * @param type      trigger firing type, must not be null
 * @param phase     turn phase associated with the trigger point, if applicable
 * @param subjectId entity UUID associated with the firing event (e.g. active Methuselah), nullable
 * @param metadata  immutable contextual string metadata
 */
public record TriggerContext(
        TriggerType type,
        Phase phase,
        UUID subjectId,
        Map<String, String> metadata) {

    /** Metadata key storing the source {@link Region} name before a region transition. */
    public static final String META_FROM_REGION = "fromRegion";
    /** Metadata key storing the destination {@link Region} name of a region transition. */
    public static final String META_TO_REGION = "toRegion";
    /** Metadata key storing the previous controller player UUID before a minion or card moved. */
    public static final String META_PREVIOUS_CONTROLLER = "previousControllerId";

    /**
     * Validates mandatory trigger context fields and copies metadata immutably.
     */
    public TriggerContext {
        Objects.requireNonNull(type, "TriggerType is null");
        metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
    }

    /**
     * Creates a phase-begin trigger context for {@code phase} and {@code activePlayerId}.
     *
     * @param phase          turn phase beginning, must not be null
     * @param activePlayerId UUID of the active Methuselah, may be null if unassigned
     * @return immutable phase-begin {@link TriggerContext}
     */
    public static TriggerContext phaseBegin(Phase phase, UUID activePlayerId) {
        Objects.requireNonNull(phase, "Phase is null");
        return new TriggerContext(TriggerType.PHASE_BEGIN, phase, activePlayerId, Map.of());
    }

    /**
     * Creates a phase-end trigger context for {@code phase} and {@code activePlayerId}.
     *
     * @param phase          turn phase ending, must not be null
     * @param activePlayerId UUID of the active Methuselah whose phase is ending, may be null
     * @return immutable phase-end {@link TriggerContext}
     */
    public static TriggerContext phaseEnd(Phase phase, UUID activePlayerId) {
        Objects.requireNonNull(phase, "Phase is null");
        return new TriggerContext(TriggerType.PHASE_END, phase, activePlayerId, Map.of());
    }

    /**
     * Creates a general trigger context for {@code type} and {@code subjectId} with empty metadata.
     *
     * @param type      trigger firing type, must not be null
     * @param subjectId subject entity UUID, may be null
     * @return immutable {@link TriggerContext}
     */
    public static TriggerContext of(TriggerType type, UUID subjectId) {
        return new TriggerContext(type, null, subjectId, Map.of());
    }

    /**
     * Creates a {@link TriggerType#MINION_LEAVE_READY} context for {@code minionId} leaving
     * {@link Region#READY} toward {@code toRegion}.
     *
     * @param minionId             UUID of the ready minion leaving the ready region, must not be null
     * @param toRegion             destination region, may be null
     * @param previousControllerId UUID of the minion's controller before leaving ready, may be null
     * @return immutable leave-ready {@link TriggerContext}
     */
    public static TriggerContext minionLeaveReady(UUID minionId, Region toRegion, UUID previousControllerId) {
        Objects.requireNonNull(minionId, "Minion ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_FROM_REGION, Region.READY.name());
        if (toRegion != null) {
            meta.put(META_TO_REGION, toRegion.name());
        }
        if (previousControllerId != null) {
            meta.put(META_PREVIOUS_CONTROLLER, previousControllerId.toString());
        }
        return new TriggerContext(TriggerType.MINION_LEAVE_READY, null, minionId, meta);
    }

    /**
     * Creates a {@link TriggerType#CARD_BURNED} context for {@code cardId} burned to {@link Region#ASH_HEAP}.
     *
     * @param cardId               UUID of the burned card, permanent, or minion, must not be null
     * @param previousControllerId UUID of the controller at the time of burning, may be null
     * @return immutable card-burned {@link TriggerContext}
     */
    public static TriggerContext cardBurned(UUID cardId, UUID previousControllerId) {
        Objects.requireNonNull(cardId, "Card ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_TO_REGION, Region.ASH_HEAP.name());
        if (previousControllerId != null) {
            meta.put(META_PREVIOUS_CONTROLLER, previousControllerId.toString());
        }
        return new TriggerContext(TriggerType.CARD_BURNED, null, cardId, meta);
    }

    /**
     * Returns the optional source {@link Region} recorded in {@link #metadata()}.
     *
     * @return optional source region
     */
    public Optional<Region> fromRegion() {
        return parseRegion(metadata.get(META_FROM_REGION));
    }

    /**
     * Returns the optional destination {@link Region} recorded in {@link #metadata()}.
     *
     * @return optional destination region
     */
    public Optional<Region> toRegion() {
        return parseRegion(metadata.get(META_TO_REGION));
    }

    /**
     * Returns the optional previous controller UUID recorded in {@link #metadata()}.
     *
     * @return optional previous controller UUID
     */
    public Optional<UUID> previousControllerId() {
        String raw = metadata.get(META_PREVIOUS_CONTROLLER);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(UUID.fromString(raw));
    }

    private static Optional<Region> parseRegion(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(Region.valueOf(raw));
    }
}
