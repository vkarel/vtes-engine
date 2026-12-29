package net.vekn.vtes.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;

import java.util.*;

/**
 * Typed client projection of the currently ongoing minion action, including evaluated stealth,
 * intercept, bleed, hunt amount, blocker progression, and attached modifiers/reactions.
 *
 * @param id                      action entity UUID, must not be null
 * @param actionDefinitionId      static {@code ActionDefinition} identifier, must not be null
 * @param actionKind              semantic classification of this action, must not be null
 * @param state                   current action step state, must not be null
 * @param outcome                 resolved action outcome when known, or {@code null}
 * @param actingMinionId          acting minion entity UUID, must not be null
 * @param actingPlayerId          acting Methuselah player UUID, must not be null
 * @param cardId                  optional static card definition ID
 * @param sourceCardId            optional physical source card entity UUID
 * @param effectLevel             optional play-mode level marker ({@code inferior} or {@code superior})
 * @param directed                {@code true} if the action is directed at another Methuselah
 * @param targetPlayerId          optional target Methuselah player UUID
 * @param targetMinionId          optional target minion entity UUID
 * @param targetCardId            optional target card entity UUID
 * @param blockingMinionId        optional currently attempting blocking minion UUID
 * @param currentBlockingPlayerId optional Methuselah UUID currently invited to block
 * @param blockAttempt            monotonic block attempt counter
 * @param blockingOrder           ordered list of eligible normal blocking player UUIDs
 * @param declinedBlockPlayerIds  ordered list of player UUIDs that already declined to block
 * @param attemptedBlockerIds     ordered list of minion UUIDs whose block attempts failed or ceased
 * @param impulsePlayerId         optional Methuselah UUID currently holding action impulse
 * @param consecutivePasses       consecutive impulse pass count in the current step
 * @param stealth                 evaluated current stealth total
 * @param intercept               evaluated current intercept total
 * @param bleedAmount             evaluated current bleed amount
 * @param huntAmount              evaluated current hunt blood gain amount
 * @param arguments               serialized declared action arguments, or {@code null} when empty
 * @param effects                 attached modifier and reaction effects in play order
 * @param disciplines             optional chosen discipline codes for the played action card (e.g. {@code ["dom"]} or {@code ["DOM"]})
 * @param bleedAmountExplanations optional breakdown lines explaining how {@code bleedAmount} was calculated during a bleed action
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientAction(
        UUID id,
        String actionDefinitionId,
        ActionKind actionKind,
        ActionState state,
        ActionOutcome outcome,
        UUID actingMinionId,
        UUID actingPlayerId,
        String cardId,
        UUID sourceCardId,
        String effectLevel,
        boolean directed,
        UUID targetPlayerId,
        UUID targetMinionId,
        UUID targetCardId,
        UUID blockingMinionId,
        UUID currentBlockingPlayerId,
        int blockAttempt,
        List<UUID> blockingOrder,
        List<UUID> declinedBlockPlayerIds,
        List<UUID> attemptedBlockerIds,
        UUID impulsePlayerId,
        int consecutivePasses,
        int stealth,
        int intercept,
        int bleedAmount,
        int huntAmount,
        Map<String, String> arguments,
        List<ClientActionEffect> effects,
        List<String> disciplines,
        List<String> bleedAmountExplanations) {

    /**
     * Constructs a {@link ClientAction}, validating mandatory identity fields and defensively
     * copying lists and maps.
     */
    public ClientAction {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(actionDefinitionId, "actionDefinitionId is null");
        Objects.requireNonNull(actionKind, "actionKind is null");
        Objects.requireNonNull(state, "state is null");
        Objects.requireNonNull(actingMinionId, "actingMinionId is null");
        Objects.requireNonNull(actingPlayerId, "actingPlayerId is null");
        blockingOrder = blockingOrder != null ? List.copyOf(blockingOrder) : List.of();
        declinedBlockPlayerIds = declinedBlockPlayerIds != null ? List.copyOf(declinedBlockPlayerIds) : List.of();
        attemptedBlockerIds = attemptedBlockerIds != null ? List.copyOf(attemptedBlockerIds) : List.of();
        arguments = arguments != null && !arguments.isEmpty()
                ? Collections.unmodifiableMap(new LinkedHashMap<>(arguments))
                : null;
        effects = effects != null ? List.copyOf(effects) : List.of();
        disciplines = disciplines != null && !disciplines.isEmpty()
                ? List.copyOf(disciplines)
                : null;
        bleedAmountExplanations = bleedAmountExplanations != null && !bleedAmountExplanations.isEmpty()
                ? List.copyOf(bleedAmountExplanations)
                : null;
    }

    /**
     * Convenience constructor omitting optional chosen discipline codes.
     *
     * @param id                      action entity UUID, must not be null
     * @param actionDefinitionId      static {@code ActionDefinition} identifier, must not be null
     * @param actionKind              semantic classification of this action, must not be null
     * @param state                   current action step state, must not be null
     * @param outcome                 resolved action outcome when known, or {@code null}
     * @param actingMinionId          acting minion entity UUID, must not be null
     * @param actingPlayerId          acting Methuselah player UUID, must not be null
     * @param cardId                  optional static card definition ID
     * @param sourceCardId            optional physical source card entity UUID
     * @param effectLevel             optional play-mode level marker ({@code inferior} or {@code superior})
     * @param directed                {@code true} if the action is directed at another Methuselah
     * @param targetPlayerId          optional target Methuselah player UUID
     * @param targetMinionId          optional target minion entity UUID
     * @param targetCardId            optional target card entity UUID
     * @param blockingMinionId        optional currently attempting blocking minion UUID
     * @param currentBlockingPlayerId optional Methuselah UUID currently invited to block
     * @param blockAttempt            monotonic block attempt counter
     * @param blockingOrder           ordered list of eligible normal blocking player UUIDs
     * @param declinedBlockPlayerIds  ordered list of player UUIDs that already declined to block
     * @param attemptedBlockerIds     ordered list of minion UUIDs whose block attempts failed or ceased
     * @param impulsePlayerId         optional Methuselah UUID currently holding action impulse
     * @param consecutivePasses       consecutive impulse pass count in the current step
     * @param stealth                 evaluated current stealth total
     * @param intercept               evaluated current intercept total
     * @param bleedAmount             evaluated current bleed amount
     * @param huntAmount              evaluated current hunt blood gain amount
     * @param arguments               serialized declared action arguments, or {@code null} when empty
     * @param effects                 attached modifier and reaction effects in play order
     */
    public ClientAction(
            UUID id,
            String actionDefinitionId,
            ActionKind actionKind,
            ActionState state,
            ActionOutcome outcome,
            UUID actingMinionId,
            UUID actingPlayerId,
            String cardId,
            UUID sourceCardId,
            String effectLevel,
            boolean directed,
            UUID targetPlayerId,
            UUID targetMinionId,
            UUID targetCardId,
            UUID blockingMinionId,
            UUID currentBlockingPlayerId,
            int blockAttempt,
            List<UUID> blockingOrder,
            List<UUID> declinedBlockPlayerIds,
            List<UUID> attemptedBlockerIds,
            UUID impulsePlayerId,
            int consecutivePasses,
            int stealth,
            int intercept,
            int bleedAmount,
            int huntAmount,
            Map<String, String> arguments,
            List<ClientActionEffect> effects) {
        this(id, actionDefinitionId, actionKind, state, outcome, actingMinionId, actingPlayerId,
                cardId, sourceCardId, effectLevel, directed, targetPlayerId, targetMinionId,
                targetCardId, blockingMinionId, currentBlockingPlayerId, blockAttempt,
                blockingOrder, declinedBlockPlayerIds, attemptedBlockerIds, impulsePlayerId,
                consecutivePasses, stealth, intercept, bleedAmount, huntAmount, arguments, effects,
                null, null);
    }

    /**
     * Convenience constructor omitting optional bleed explanation lines.
     */
    public ClientAction(
            UUID id,
            String actionDefinitionId,
            ActionKind actionKind,
            ActionState state,
            ActionOutcome outcome,
            UUID actingMinionId,
            UUID actingPlayerId,
            String cardId,
            UUID sourceCardId,
            String effectLevel,
            boolean directed,
            UUID targetPlayerId,
            UUID targetMinionId,
            UUID targetCardId,
            UUID blockingMinionId,
            UUID currentBlockingPlayerId,
            int blockAttempt,
            List<UUID> blockingOrder,
            List<UUID> declinedBlockPlayerIds,
            List<UUID> attemptedBlockerIds,
            UUID impulsePlayerId,
            int consecutivePasses,
            int stealth,
            int intercept,
            int bleedAmount,
            int huntAmount,
            Map<String, String> arguments,
            List<ClientActionEffect> effects,
            List<String> disciplines) {
        this(id, actionDefinitionId, actionKind, state, outcome, actingMinionId, actingPlayerId,
                cardId, sourceCardId, effectLevel, directed, targetPlayerId, targetMinionId,
                targetCardId, blockingMinionId, currentBlockingPlayerId, blockAttempt,
                blockingOrder, declinedBlockPlayerIds, attemptedBlockerIds, impulsePlayerId,
                consecutivePasses, stealth, intercept, bleedAmount, huntAmount, arguments, effects,
                disciplines, null);
    }
}
