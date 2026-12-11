package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;

/**
 * Projected view of a pending combat damage packet awaiting prevention and resolution.
 *
 * @param packetId        non-negative monotonic packet identifier within the combat
 * @param targetMinionId  UUID of the target entity receiving damage, must not be null
 * @param sourceKind      attribution classifying minion vs. environmental damage, must not be null
 * @param sourceEntityId  UUID of the damage-dealing entity, must not be null
 * @param sourceCardId    optional static card definition ID backing the source
 * @param damageType      {@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED}, must not be null
 * @param initialAmount   strictly positive initial damage amount
 * @param preventedAmount cumulative prevented points in {@code [0, initialAmount]}
 * @param remaining       remaining unprevented damage points ({@code initialAmount - preventedAmount})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientDamagePacket(
        int packetId,
        UUID targetMinionId,
        DamageSourceKind sourceKind,
        UUID sourceEntityId,
        String sourceCardId,
        DamageType damageType,
        int initialAmount,
        int preventedAmount,
        int remaining) {

    /**
     * Constructs a {@link ClientDamagePacket}, validating invariants and remaining damage consistency.
     */
    public ClientDamagePacket {
        if (packetId < 0) {
            throw new IllegalArgumentException("packetId must be >= 0, got: " + packetId);
        }
        Objects.requireNonNull(targetMinionId, "targetMinionId is null");
        Objects.requireNonNull(sourceKind, "sourceKind is null");
        Objects.requireNonNull(sourceEntityId, "sourceEntityId is null");
        Objects.requireNonNull(damageType, "damageType is null");
        if (initialAmount <= 0) {
            throw new IllegalArgumentException("initialAmount must be > 0, got: " + initialAmount);
        }
        if (preventedAmount < 0 || preventedAmount > initialAmount) {
            throw new IllegalArgumentException(
                    "preventedAmount must be in [0, " + initialAmount + "], got: " + preventedAmount);
        }
        if (remaining != initialAmount - preventedAmount) {
            throw new IllegalArgumentException("remaining must equal initialAmount - preventedAmount");
        }
    }

    /**
     * Converts a domain {@link DamagePacket} into its {@link ClientDamagePacket} DTO.
     *
     * @param packet domain damage packet, must not be null
     * @return projected damage packet DTO
     * @throws NullPointerException if {@code packet} is null
     */
    public static ClientDamagePacket from(DamagePacket packet) {
        Objects.requireNonNull(packet, "packet is null");
        return new ClientDamagePacket(
                packet.packetId(),
                packet.targetMinionId(),
                packet.sourceKind(),
                packet.sourceEntityId(),
                packet.sourceCardId(),
                packet.damageType(),
                packet.initialAmount(),
                packet.preventedAmount(),
                packet.remaining());
    }
}
