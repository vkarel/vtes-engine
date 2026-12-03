package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;

/**
 * Typed client projection of an active combat encounter, including combatant attributes,
 * step/range state, declared strikes, pending damage packets, pending end-of-combat
 * region changes, and attached combat effects.
 *
 * @param id                          combat entity UUID, must not be null
 * @param parentActionId              optional suspended parent {@code ActionView} UUID
 * @param actingMinionId              acting minion entity UUID, must not be null
 * @param defendingMinionId           defending minion entity UUID, must not be null
 * @param actingPlayerId              acting Methuselah player UUID, must not be null
 * @param defendingPlayerId           defending Methuselah player UUID, must not be null
 * @param round                       1-based combat round counter ({@code >= 1})
 * @param step                        current {@link CombatStep}, must not be null
 * @param range                       current round {@link CombatRange}, must not be null
 * @param strikePass                  0-based strike pass counter within the round ({@code >= 0})
 * @param impulsePlayerId             optional Methuselah player UUID holding combat impulse
 * @param consecutivePasses           consecutive impulse pass count in the current step ({@code >= 0})
 * @param pressContinues              {@code true} if net press state indicates combat continues
 * @param combatEndedByStrike       {@code true} if Strike: Combat Ends terminated combat
 * @param continueActionAfterCombat {@code true} if suspended parent action resumes unblocked when combat ends
 * @param actingStrength              evaluated effective strength of the acting minion ({@code >= 0})
 * @param defendingStrength           evaluated effective strength of the defending minion ({@code >= 0})
 * @param actingAdditionalStrikes     remaining additional strikes for the acting minion this round ({@code >= 0})
 * @param defendingAdditionalStrikes  remaining additional strikes for the defending minion this round ({@code >= 0})
 * @param actingDodged                {@code true} if acting minion's resolving strike is a dodge
 * @param defendingDodged             {@code true} if defending minion's resolving strike is a dodge
 * @param lastManeuverMinionId        optional minion UUID that most recently used a maneuver this round
 * @param lastPressMinionId           optional minion UUID that most recently used a press this round
 * @param actingDeclaredStrike        acting minion's declared strike for the current strike pass, or {@code null}
 * @param defendingDeclaredStrike     defending minion's declared strike for the current strike pass, or {@code null}
 * @param pendingDamagePackets        pending damage packets awaiting prevention and mending
 * @param pendingRegionChanges        pending end-of-combat minion region transitions
 * @param effects                     attached combat effects ordered deterministically
 * @param combatLog                   chronological combat log entries
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientCombat(
        UUID id,
        UUID parentActionId,
        UUID actingMinionId,
        UUID defendingMinionId,
        UUID actingPlayerId,
        UUID defendingPlayerId,
        int round,
        CombatStep step,
        CombatRange range,
        int strikePass,
        UUID impulsePlayerId,
        int consecutivePasses,
        boolean pressContinues,
        boolean combatEndedByStrike,
        boolean continueActionAfterCombat,
        int actingStrength,
        int defendingStrength,
        int actingAdditionalStrikes,
        int defendingAdditionalStrikes,
        boolean actingDodged,
        boolean defendingDodged,
        UUID lastManeuverMinionId,
        UUID lastPressMinionId,
        ClientDeclaredStrike actingDeclaredStrike,
        ClientDeclaredStrike defendingDeclaredStrike,
        List<ClientDamagePacket> pendingDamagePackets,
        List<ClientPendingRegionChange> pendingRegionChanges,
        List<ClientCombatEffect> effects,
        List<ClientCombatLogEntry> combatLog) {

    /**
     * Constructs a {@link ClientCombat}, validating mandatory identity fields, non-negative counters,
     * and defensively copying collections.
     */
    public ClientCombat {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(actingMinionId, "actingMinionId is null");
        Objects.requireNonNull(defendingMinionId, "defendingMinionId is null");
        Objects.requireNonNull(actingPlayerId, "actingPlayerId is null");
        Objects.requireNonNull(defendingPlayerId, "defendingPlayerId is null");
        Objects.requireNonNull(step, "step is null");
        Objects.requireNonNull(range, "range is null");
        if (round < 1) {
            throw new IllegalArgumentException("round must be >= 1, got: " + round);
        }
        if (strikePass < 0) {
            throw new IllegalArgumentException("strikePass must be >= 0, got: " + strikePass);
        }
        if (consecutivePasses < 0) {
            throw new IllegalArgumentException("consecutivePasses must be >= 0, got: " + consecutivePasses);
        }
        if (actingStrength < 0) {
            throw new IllegalArgumentException("actingStrength must be >= 0, got: " + actingStrength);
        }
        if (defendingStrength < 0) {
            throw new IllegalArgumentException("defendingStrength must be >= 0, got: " + defendingStrength);
        }
        if (actingAdditionalStrikes < 0) {
            throw new IllegalArgumentException(
                    "actingAdditionalStrikes must be >= 0, got: " + actingAdditionalStrikes);
        }
        if (defendingAdditionalStrikes < 0) {
            throw new IllegalArgumentException(
                    "defendingAdditionalStrikes must be >= 0, got: " + defendingAdditionalStrikes);
        }
        pendingDamagePackets = pendingDamagePackets != null ? List.copyOf(pendingDamagePackets) : List.of();
        pendingRegionChanges = pendingRegionChanges != null ? List.copyOf(pendingRegionChanges) : List.of();
        effects = effects != null ? List.copyOf(effects) : List.of();
        combatLog = combatLog != null ? List.copyOf(combatLog) : List.of();
    }

    /**
     * Backward-compatible constructor without {@code combatLog}.
     */
    public ClientCombat(
            UUID id,
            UUID parentActionId,
            UUID actingMinionId,
            UUID defendingMinionId,
            UUID actingPlayerId,
            UUID defendingPlayerId,
            int round,
            CombatStep step,
            CombatRange range,
            int strikePass,
            UUID impulsePlayerId,
            int consecutivePasses,
            boolean pressContinues,
            boolean combatEndedByStrike,
            boolean continueActionAfterCombat,
            int actingStrength,
            int defendingStrength,
            int actingAdditionalStrikes,
            int defendingAdditionalStrikes,
            boolean actingDodged,
            boolean defendingDodged,
            UUID lastManeuverMinionId,
            UUID lastPressMinionId,
            ClientDeclaredStrike actingDeclaredStrike,
            ClientDeclaredStrike defendingDeclaredStrike,
            List<ClientDamagePacket> pendingDamagePackets,
            List<ClientPendingRegionChange> pendingRegionChanges,
            List<ClientCombatEffect> effects) {
        this(id, parentActionId, actingMinionId, defendingMinionId, actingPlayerId, defendingPlayerId,
                round, step, range, strikePass, impulsePlayerId, consecutivePasses, pressContinues,
                combatEndedByStrike, continueActionAfterCombat, actingStrength, defendingStrength,
                actingAdditionalStrikes, defendingAdditionalStrikes, actingDodged, defendingDodged,
                lastManeuverMinionId, lastPressMinionId, actingDeclaredStrike, defendingDeclaredStrike,
                pendingDamagePackets, pendingRegionChanges, effects, List.of());
    }
}
