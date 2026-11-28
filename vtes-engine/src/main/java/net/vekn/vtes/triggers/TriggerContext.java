package net.vekn.vtes.triggers;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.enums.Phase;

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
}
