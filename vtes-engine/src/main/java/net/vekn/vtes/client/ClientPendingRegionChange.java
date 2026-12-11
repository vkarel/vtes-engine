package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;

/**
 * Projected entry capturing a queued end-of-combat minion region transition.
 *
 * @param minionId     UUID of the affected minion entity, must not be null
 * @param targetRegion destination region ({@code TORPOR}, {@code INCAPACITATED}, or {@code ASH_HEAP}), must not be null
 * @param cause        attributed cause for leaving the ready region, must not be null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPendingRegionChange(
        UUID minionId,
        Region targetRegion,
        RegionChangeCause cause) {

    /**
     * Constructs a {@link ClientPendingRegionChange}, validating non-null fields.
     */
    public ClientPendingRegionChange {
        Objects.requireNonNull(minionId, "minionId is null");
        Objects.requireNonNull(targetRegion, "targetRegion is null");
        Objects.requireNonNull(cause, "cause is null");
    }

    /**
     * Converts a domain {@link PendingRegionChange} into its {@link ClientPendingRegionChange} DTO.
     *
     * @param change domain pending region change, must not be null
     * @return projected pending region change DTO
     * @throws NullPointerException if {@code change} is null
     */
    public static ClientPendingRegionChange from(PendingRegionChange change) {
        Objects.requireNonNull(change, "change is null");
        return new ClientPendingRegionChange(change.minionId(), change.targetRegion(), change.cause());
    }
}
