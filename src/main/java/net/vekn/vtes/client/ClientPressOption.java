package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.PressDirection;

/**
 * Viewer-scoped legal press option available for {@code DeclarePress} during {@code PRESS}.
 *
 * @param sourceId  backing combat effect or equipped source entity UUID, must not be null
 * @param grantId   identifier of the {@code PressGrant} on {@code sourceId}, must not be null
 * @param direction concrete press direction ({@link PressDirection#CONTINUE} or {@link PressDirection#END}), must not be null
 * @param mandatory {@code true} if this press is mandatory and blocks passing until used
 * @param usage     grant reuse budget governing this press, must not be null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPressOption(
        UUID sourceId,
        String grantId,
        PressDirection direction,
        boolean mandatory,
        CombatGrantUsage usage) {

    /**
     * Constructs a {@link ClientPressOption}, validating mandatory fields and requiring concrete
     * {@link PressDirection#CONTINUE} or {@link PressDirection#END}.
     */
    public ClientPressOption {
        Objects.requireNonNull(sourceId, "sourceId is null");
        Objects.requireNonNull(grantId, "grantId is null");
        Objects.requireNonNull(direction, "direction is null");
        Objects.requireNonNull(usage, "usage is null");
        if (direction == PressDirection.EITHER) {
            throw new IllegalArgumentException("PressDirection must be CONTINUE or END");
        }
    }
}
