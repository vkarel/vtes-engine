package net.vekn.vtes.triggers;

/**
 * Trigger firing points emitted by the VTES rules engine.
 */
public enum TriggerType {
    /** Beginning of a turn phase for the active Methuselah. */
    PHASE_BEGIN,
    /** End of a turn phase for the active Methuselah. */
    PHASE_END,
    /** Beginning of a Methuselah's turn. */
    TURN_BEGIN,
    /** End of a Methuselah's turn. */
    TURN_END,
    /** Trigger fired when a card enters an uncontested in-play region. */
    CARD_ENTER_PLAY,
    /** Trigger fired when a card leaves play. */
    CARD_LEAVE_PLAY,
    /** Trigger fired when a card, permanent, or minion is burned to the ash heap. */
    CARD_BURNED,
    /** Trigger fired whenever a drawn or replacement card enters a Methuselah's hand. */
    CARD_PUT_IN_HAND,
    /** Trigger fired when a minion action is declared. */
    ACTION_DECLARED,
    /** Trigger fired when a minion action resolves. */
    ACTION_RESOLVED,
    /** Trigger fired when combat begins. */
    COMBAT_BEGIN,
    /** Trigger fired when combat ends. */
    COMBAT_END,
    /** Trigger fired when a ready minion leaves the ready region (torpor, burn, removed, uncontrolled, or oust). */
    MINION_LEAVE_READY,
    /** Trigger fired when a minion moves into the torpor region from another region. */
    MINION_ENTER_TORPOR,
    /** Trigger fired when a Methuselah is ousted. */
    PLAYER_OUSTED
}
