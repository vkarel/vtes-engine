package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;

/**
 * Viewer-scoped legal damage prevention option available for {@code PreventDamage} during
 * {@code DAMAGE_RESOLUTION}.
 *
 * @param sourceId        backing combat effect or source card entity UUID, must not be null
 * @param grantId         identifier of the {@code DamagePreventionSpec} on {@code sourceId}, must not be null
 * @param maxAmount       maximum preventable points per activation ({@code >= 1})
 * @param targetPacketIds pending damage packet IDs currently eligible for this prevention option
 * @param allowedTypes    permitted {@link DamageType} values covered by this prevention option
 * @param allowedSources  permitted {@link DamageSourceKind} values covered by this prevention option
 * @param usage           grant reuse budget governing this prevention option, must not be null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPreventionOption(
        UUID sourceId,
        String grantId,
        int maxAmount,
        List<Integer> targetPacketIds,
        List<DamageType> allowedTypes,
        List<DamageSourceKind> allowedSources,
        CombatGrantUsage usage) {

    /**
     * Constructs a {@link ClientPreventionOption}, validating mandatory fields, positive capacity,
     * and defensively copying lists.
     */
    public ClientPreventionOption {
        Objects.requireNonNull(sourceId, "sourceId is null");
        Objects.requireNonNull(grantId, "grantId is null");
        Objects.requireNonNull(usage, "usage is null");
        if (maxAmount < 1) {
            throw new IllegalArgumentException("maxAmount must be >= 1, got: " + maxAmount);
        }
        targetPacketIds = targetPacketIds != null ? List.copyOf(targetPacketIds) : List.of();
        allowedTypes = allowedTypes != null ? List.copyOf(allowedTypes) : List.of();
        allowedSources = allowedSources != null ? List.copyOf(allowedSources) : List.of();
    }
}
