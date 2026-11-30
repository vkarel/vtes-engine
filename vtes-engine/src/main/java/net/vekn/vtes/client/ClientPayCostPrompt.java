package net.vekn.vtes.client;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Client-facing prompt describing an active interactive {@code PAY_COST} window
 * where the paying Methuselah may invoke alternate payment actions or pay the
 * remaining cost from default sources.
 *
 * @param gameActionId    entity UUID of the active {@code PAY_COST} game action
 * @param payingPlayerId  UUID of the player paying the cost
 * @param sourceCardId    optional card definition ID being paid for
 * @param sourceCardName  optional card name being paid for
 * @param remainingBlood  remaining blood cost to pay
 * @param remainingPool   remaining pool cost to pay
 * @param canPayRemaining whether default sources can cover the remaining cost
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPayCostPrompt(
        UUID gameActionId,
        UUID payingPlayerId,
        String sourceCardId,
        String sourceCardName,
        int remainingBlood,
        int remainingPool,
        boolean canPayRemaining) {
}
