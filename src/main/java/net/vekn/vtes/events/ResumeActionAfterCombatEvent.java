package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Internal event queued at {@link net.vekn.vtes.enums.CombatStep#END_OF_COMBAT} after pending
 * minion region transitions and game-state checks to tear down the active combat encounter and
 * either resume the suspended parent action unblocked or finalize it normally.
 *
 * @param combatId UUID of the closing combat entity, must not be null
 * @param actionId optional UUID of the suspended parent minion action entity, or {@code null} for standalone combat
 */
public record ResumeActionAfterCombatEvent(UUID combatId, UUID actionId) implements GameEvent {

    /**
     * Compact constructor validating non-null combat identifier.
     */
    public ResumeActionAfterCombatEvent {
        Objects.requireNonNull(combatId, "CombatId is null");
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handleResumeActionAfterCombat(Game, ResumeActionAfterCombatEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleResumeActionAfterCombat(game, this);
    }
}
