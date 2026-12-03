package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.CombatStep;

/**
 * Projected chronological log entry recorded during an active combat encounter
 * (strikes, damage, environmental damage, range changes, preventions, presses,
 * and round/combat transitions).
 *
 * @param round         1-based combat round in which the entry occurred ({@code >= 1})
 * @param step          {@link CombatStep} during which the entry occurred, must not be null
 * @param kind          machine-readable entry kind (e.g. {@code RANGE_CHANGE}, {@code STRIKE},
 *                      {@code DAMAGE}, {@code ENVIRONMENTAL_DAMAGE}, {@code PREVENTION},
 *                      {@code PRESS}, {@code ROUND}, {@code COMBAT_END}), must not be null
 * @param actorMinionId optional minion entity UUID that performed or received the event
 * @param message       human-readable summary of what occurred, must not be null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientCombatLogEntry(
        int round,
        CombatStep step,
        String kind,
        UUID actorMinionId,
        String message) {

    /**
     * Constructs a {@link ClientCombatLogEntry}, validating mandatory fields and round bounds.
     */
    public ClientCombatLogEntry {
        if (round < 1) {
            throw new IllegalArgumentException("round must be >= 1, got: " + round);
        }
        Objects.requireNonNull(step, "step is null");
        Objects.requireNonNull(kind, "kind is null");
        Objects.requireNonNull(message, "message is null");
    }
}
