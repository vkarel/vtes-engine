package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;

/**
 * Projected node in the hierarchical game action log sent to clients for tree-view rendering.
 *
 * @param id           unique log entry UUID, must not be null
 * @param parentId     optional parent log entry UUID (for cancel-window cards, modifiers, or reactions), or {@code null} for roots
 * @param sequence     1-based monotonic play-order sequence number
 * @param round        1-based round number when the action occurred
 * @param phase        turn phase when the action occurred, must not be null
 * @param actionType   classification of the game action, must not be null
 * @param gameActionId static {@code GameActionDefinition} identifier, must not be null
 * @param label        human-readable card or action label, must not be null
 * @param cardId       optional static card definition ID
 * @param playerId     Methuselah player UUID, must not be null
 * @param playerName   Methuselah display name, must not be null
 * @param minionId     optional acting/subject minion UUID
 * @param minionName   optional acting/subject minion display name
 * @param detail       optional secondary detail (such as {@code inferior} or {@code superior})
 * @param cancelled    {@code true} if the action was cancelled during a cancel window
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientActionLogEntry(
        UUID id,
        UUID parentId,
        int sequence,
        int round,
        Phase phase,
        GameActionType actionType,
        String gameActionId,
        String label,
        String cardId,
        UUID playerId,
        String playerName,
        UUID minionId,
        String minionName,
        String detail,
        boolean cancelled) {

    /**
     * Validates mandatory fields on a {@link ClientActionLogEntry}.
     */
    public ClientActionLogEntry {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(phase, "phase is null");
        Objects.requireNonNull(actionType, "actionType is null");
        Objects.requireNonNull(gameActionId, "gameActionId is null");
        Objects.requireNonNull(label, "label is null");
        Objects.requireNonNull(playerId, "playerId is null");
        Objects.requireNonNull(playerName, "playerName is null");
    }
}
