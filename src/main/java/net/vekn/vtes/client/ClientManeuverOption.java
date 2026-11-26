package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;

/**
 * Viewer-scoped legal maneuver option available for {@code DeclareManeuver} in
 * {@code DETERMINE_RANGE}.
 *
 * @param sourceId    backing combat effect or equipped source entity UUID, must not be null
 * @param grantId     identifier of the {@code ManeuverGrant} on {@code sourceId}, must not be null
 * @param targetRange resulting {@link CombatRange} produced by declaring this maneuver, must not be null
 * @param mandatory   {@code true} if this maneuver is mandatory and blocks passing until used
 * @param usage       grant reuse budget governing this maneuver, must not be null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientManeuverOption(
        UUID sourceId,
        String grantId,
        CombatRange targetRange,
        boolean mandatory,
        CombatGrantUsage usage) {

    /**
     * Constructs a {@link ClientManeuverOption}, validating mandatory fields.
     */
    public ClientManeuverOption {
        Objects.requireNonNull(sourceId, "sourceId is null");
        Objects.requireNonNull(grantId, "grantId is null");
        Objects.requireNonNull(targetRange, "targetRange is null");
        Objects.requireNonNull(usage, "usage is null");
    }
}
