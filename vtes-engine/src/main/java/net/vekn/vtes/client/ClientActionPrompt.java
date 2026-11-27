package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.ActionState;

/**
 * Viewer-scoped prompt describing legal action-window control commands ({@code PassActionImpulse},
 * {@code DeclareBlock}, {@code DeclineBlocks}, {@code CeaseBlock}, and {@code DeclareBlocked}) for
 * an active minion action.
 *
 * @param actionId           ongoing action entity UUID, must not be null
 * @param state              current action state, must not be null
 * @param canPassImpulse     {@code true} if the viewer can legally submit {@code PassActionImpulse}
 * @param canDeclineBlocks   {@code true} if the viewer can legally submit {@code DeclineBlocks}
 * @param canCeaseBlock      {@code true} if the viewer can legally submit {@code CeaseBlock}
 * @param canDeclareBlocked  {@code true} if the viewer can legally submit {@code DeclareBlocked}
 * @param eligibleBlockerIds controlled minion UUIDs eligible to declare a block right now
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientActionPrompt(
        UUID actionId,
        ActionState state,
        boolean canPassImpulse,
        boolean canDeclineBlocks,
        boolean canCeaseBlock,
        boolean canDeclareBlocked,
        List<UUID> eligibleBlockerIds) {

    /**
     * Constructs a {@link ClientActionPrompt}, validating mandatory fields and defensively copying
     * eligible blocker UUIDs.
     */
    public ClientActionPrompt {
        Objects.requireNonNull(actionId, "actionId is null");
        Objects.requireNonNull(state, "state is null");
        eligibleBlockerIds = eligibleBlockerIds != null ? List.copyOf(eligibleBlockerIds) : List.of();
    }
}
