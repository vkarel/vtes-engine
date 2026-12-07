package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.GameActionType;

/**
 * Projected snapshot of an applied action modifier or reaction effect attached to an ongoing
 * {@link ClientAction}.
 *
 * @param id                       action effect entity UUID, must not be null
 * @param actionEffectDefinitionId static {@code ActionEffectDefinition} identifier, must not be null
 * @param effectKind               classification ({@code MODIFIER} or {@code REACTION}), must not be null
 * @param cardId                   optional static card definition ID
 * @param sourceCardId             optional physical source card entity UUID
 * @param subjectId                optional acting or reacting minion entity UUID
 * @param effectPlayerId           optional Methuselah UUID who played this effect
 * @param effectLevel              optional play-mode level marker ({@code inferior} or {@code superior})
 * @param blockAttempt             action block-attempt scope index
 * @param index                    monotonic play-order index on the host action
 * @param limitedBleed             {@code true} if this effect counts toward the {@code (limited)} bleed restriction
 * @param arguments                optional serialized arguments captured on this effect, or {@code null} when empty
 * @param disciplines              optional chosen discipline codes for the played card mode (e.g. {@code ["DOM"]})
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientActionEffect(
        UUID id,
        String actionEffectDefinitionId,
        GameActionType effectKind,
        String cardId,
        UUID sourceCardId,
        UUID subjectId,
        UUID effectPlayerId,
        String effectLevel,
        int blockAttempt,
        int index,
        boolean limitedBleed,
        Map<String, String> arguments,
        List<String> disciplines) {

    /**
     * Constructs a {@link ClientActionEffect}, validating mandatory identity fields and defensively
     * copying argument maps and discipline lists.
     */
    public ClientActionEffect {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(actionEffectDefinitionId, "actionEffectDefinitionId is null");
        Objects.requireNonNull(effectKind, "effectKind is null");
        arguments = arguments != null && !arguments.isEmpty()
                ? Collections.unmodifiableMap(new LinkedHashMap<>(arguments))
                : null;
        disciplines = disciplines != null && !disciplines.isEmpty()
                ? List.copyOf(disciplines)
                : null;
    }

    /**
     * Convenience constructor omitting optional chosen discipline codes.
     *
     * @param id                       action effect entity UUID, must not be null
     * @param actionEffectDefinitionId static {@code ActionEffectDefinition} identifier, must not be null
     * @param effectKind               classification ({@code MODIFIER} or {@code REACTION}), must not be null
     * @param cardId                   optional static card definition ID
     * @param sourceCardId             optional physical source card entity UUID
     * @param subjectId                optional acting or reacting minion entity UUID
     * @param effectPlayerId           optional Methuselah UUID who played this effect
     * @param effectLevel              optional play-mode level marker ({@code inferior} or {@code superior})
     * @param blockAttempt             action block-attempt scope index
     * @param index                    monotonic play-order index on the host action
     * @param limitedBleed             {@code true} if this effect counts toward the {@code (limited)} bleed restriction
     * @param arguments                optional serialized arguments captured on this effect, or {@code null} when empty
     */
    public ClientActionEffect(
            UUID id,
            String actionEffectDefinitionId,
            GameActionType effectKind,
            String cardId,
            UUID sourceCardId,
            UUID subjectId,
            UUID effectPlayerId,
            String effectLevel,
            int blockAttempt,
            int index,
            boolean limitedBleed,
            Map<String, String> arguments) {
        this(id, actionEffectDefinitionId, effectKind, cardId, sourceCardId, subjectId,
                effectPlayerId, effectLevel, blockAttempt, index, limitedBleed, arguments, null);
    }
}
