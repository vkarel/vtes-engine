package net.vekn.vtes.triggers;

/**
 * Trigger firing points emitted by the VTES rules engine.
 */
public enum TriggerType {
    /**
     * Beginning of a turn phase for the active Methuselah.
     */
    PHASE_BEGIN,
    /**
     * End of a turn phase for the active Methuselah.
     */
    PHASE_END,
    /**
     * Beginning of a Methuselah's turn.
     */
    TURN_BEGIN,
    /**
     * End of a Methuselah's turn.
     */
    TURN_END,
    /**
     * Trigger fired when a card enters an uncontested in-play region.
     */
    CARD_ENTER_PLAY,
    /**
     * Trigger fired when a card leaves play.
     */
    CARD_LEAVE_PLAY,
    /**
     * Trigger fired when a card, permanent, or minion is burned to the ash heap.
     */
    CARD_BURNED,
    /**
     * Trigger fired whenever a drawn or replacement card enters a Methuselah's hand.
     */
    CARD_PUT_IN_HAND,
    /**
     * Trigger fired whenever a card-backed game action finishes evaluating.
     */
    CARD_PLAYED,
    /**
     * Trigger fired whenever a card is discarded via {@code DISCARD_CARD}.
     */
    CARD_DISCARDED,
    /**
     * Trigger fired when a minion action is declared.
     */
    ACTION_DECLARED,
    /**
     * Trigger fired when a minion action resolves.
     */
    ACTION_RESOLVED,
    /**
     * Trigger fired when combat begins.
     */
    COMBAT_BEGIN,
    /**
     * Trigger fired when combat ends.
     */
    COMBAT_END,
    /**
     * Trigger fired when a ready minion leaves the ready region (torpor, burn, removed, uncontrolled, or oust).
     */
    MINION_LEAVE_READY,
    /**
     * Trigger fired when a minion moves into the torpor region from another region.
     */
    MINION_ENTER_TORPOR,
    /**
     * Trigger fired when a Methuselah is ousted.
     */
    PLAYER_OUSTED,
    /**
     * Trigger fired during state-based game-state checks ({@code CheckGameStateEvent}).
     */
    STATE_CHECK,
    /**
     * Trigger fired when a Blood Hunt referendum is about to start (may cancel it or add initial votes).
     */
    BLOOD_HUNT_START,
    /**
     * Trigger fired when a vampire finishes diablerizing another vampire (before Blood Hunt starts).
     */
    DIABLERIE_COMPLETED,
    /**
     * Trigger fired whenever unprevented combat damage is recorded against a combatant.
     */
    COMBAT_DAMAGE_INFLICTED,
    /**
     * Trigger fired when any Methuselah burns The Edge for a vote during a referendum.
     */
    EDGE_BURNED_FOR_VOTE,
    /**
     * Trigger fired after referendum outcome is determined, immediately before effects resolve.
     */
    REFERENDUM_PRE_RESOLVE,
    /**
     * Trigger fired after a referendum resolves ({@code PASSED}, {@code FAILED}, or {@code CANCELLED}).
     */
    REFERENDUM_RESOLVED,
    /**
     * Trigger fired immediately when a minion declares a block attempt on an action.
     */
    BLOCK_ATTEMPTED,
    /**
     * Trigger fired when a minion's block attempt fails before action resolution.
     */
    BLOCK_FAILED,
    /**
     * Trigger fired when a minion successfully blocks an action, immediately before combat / block resolution.
     */
    BLOCK_SUCCEEDED,
    /**
     * Trigger fired after a minion gains blood from a hunt action.
     */
    HUNT_BLOOD_GAINED,
    /**
     * Trigger fired immediately before a game action enters the cancel window.
     */
    GAME_ACTION_AS_PLAYED,
    /**
     * Trigger fired synchronously when a combat begins.
     */
    COMBAT_START,
    /**
     * Trigger fired synchronously when a hunt action finishes resolving.
     */
    HUNT_RESOLVED,
    /**
     * Trigger fired synchronously after a bleed action deducts positive pool from the target Methuselah.
     */
    BLEED_RESOLVED
}
