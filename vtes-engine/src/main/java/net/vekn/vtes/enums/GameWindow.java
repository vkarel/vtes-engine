package net.vekn.vtes.enums;

/**
 * Enumeration of opportunity and priority windows where players may initiate actions,
 * play modifiers, or respond with reactions.
 */
public enum GameWindow {
    /**
     * Window during the unlock phase.
     */
    UNLOCK_PHASE,

    /**
     * Window during the master phase to play master cards or use master phase actions.
     */
    MASTER_PHASE,

    /**
     * Window during the minion phase when the active player can declare a minion action.
     */
    MINION_PHASE_ACTION,

    /**
     * Window immediately after an action is declared before resolution.
     */
    ACTION_DECLARATION,

    /**
     * Window for defending or other reacting players to play reactions or attempt blocks.
     */
    REACTION_WINDOW,

    /**
     * Window during a combat round before range is determined.
     */
    COMBAT_BEFORE_RANGE,

    /**
     * Window during a combat round when range is determined via maneuvers.
     */
    COMBAT_DETERMINE_RANGE,

    /**
     * Window during a combat round after range is set and before strikes are chosen.
     */
    COMBAT_BEFORE_STRIKES,

    /**
     * Window during a combat round when combatants choose and resolve strikes.
     */
    COMBAT_CHOOSE_STRIKES,

    /**
     * Window during combat damage resolution when players may play damage prevention effects.
     */
    COMBAT_DAMAGE_RESOLUTION,

    /**
     * Window during a combat round when combatants may gain additional strikes.
     */
    COMBAT_ADDITIONAL_STRIKES,

    /**
     * Window during a combat round when combatants may play or use presses.
     */
    COMBAT_PRESS,

    /**
     * Window at the end of a round of combat before continuing to a new round or ending combat.
     */
    COMBAT_END_OF_ROUND,

    /**
     * Window at the end of combat before resolving pending minion region transitions and parent action resumption.
     */
    COMBAT_END_OF_COMBAT,

    /**
     * Window during the influence phase to transfer blood or play cards.
     */
    INFLUENCE_PHASE,

    /**
     * Window during the discard phase to discard a card from hand.
     */
    DISCARD_PHASE,

    /**
     * Window allowing players to play cancellation effects (e.g. Direct Intervention).
     */
    CANCEL_WINDOW,

    /**
     * Window during which the calling Methuselah declares referendum terms.
     */
    REFERENDUM_TERMS,

    /**
     * Window during a referendum after terms are chosen and before votes or ballots may be cast.
     */
    REFERENDUM_PRE_POLLING,

    /**
     * Window during the polling step of a referendum when votes, ballots, and polling cards are played.
     */
    REFERENDUM_POLLING,

    /**
     * Window after referendum tallying and resolution for post-referendum effects (e.g. Voter Captivation).
     */
    REFERENDUM_POST,

    /**
     * Window during which a player pays the cost of a played card or successful action, optionally
     * invoking alternate payment effects.
     */
    PAY_COST,

    /**
     * Window immediately after a successful action resolves for post-action modifiers (e.g. Shadow Cast).
     */
    POST_ACTION,

    /**
     * Terminal window reached once only one Methuselah remains and the game has resolved.
     */
    GAME_OVER;

    /**
     * Returns {@code true} if this window belongs to an active combat sequence.
     *
     * @return {@code true} for combat step windows, {@code false} otherwise
     */
    public boolean isCombatWindow() {
        return switch (this) {
            case COMBAT_BEFORE_RANGE,
                    COMBAT_DETERMINE_RANGE,
                    COMBAT_BEFORE_STRIKES,
                    COMBAT_CHOOSE_STRIKES,
                    COMBAT_DAMAGE_RESOLUTION,
                    COMBAT_ADDITIONAL_STRIKES,
                    COMBAT_PRESS,
                    COMBAT_END_OF_ROUND,
                    COMBAT_END_OF_COMBAT -> true;
            default -> false;
        };
    }
}
