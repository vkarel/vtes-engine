package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.CombatEffectDuration;

/**
 * Projected snapshot of an applied combat effect attached to an ongoing {@code ClientCombat}.
 *
 * @param id             combat effect entity UUID, must not be null
 * @param definitionId   static {@code CombatEffectDefinition} identifier, must not be null
 * @param duration       lifetime duration of the effect, must not be null
 * @param index          deterministic attachment sequence index
 * @param usesRemaining  remaining activations ({@code -1} indicates unlimited uses during {@code duration})
 * @param subjectId      optional combatant minion UUID associated with this effect
 * @param sourceCardId   optional physical source card entity UUID
 * @param cardId         optional static card definition ID
 * @param effectLevel    optional play-mode level marker ({@code inferior} or {@code superior})
 * @param targetMinionId optional target minion UUID captured when playing this effect
 * @param amount         optional numeric amount parameter captured when playing this effect
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientCombatEffect(
        UUID id,
        String definitionId,
        CombatEffectDuration duration,
        int index,
        int usesRemaining,
        UUID subjectId,
        UUID sourceCardId,
        String cardId,
        String effectLevel,
        UUID targetMinionId,
        Integer amount) {

    /**
     * Constructs a {@link ClientCombatEffect}, validating mandatory identity fields.
     */
    public ClientCombatEffect {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(definitionId, "definitionId is null");
        Objects.requireNonNull(duration, "duration is null");
    }
}
