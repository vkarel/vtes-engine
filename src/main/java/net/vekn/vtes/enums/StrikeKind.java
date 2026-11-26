package net.vekn.vtes.enums;

/**
 * Classification of strikes declared during the {@link CombatStep#CHOOSE_STRIKES} step.
 */
public enum StrikeKind {
    /**
     * Unarmed hand strike using the striker's evaluated combat strength at close range.
     */
    HAND_STRIKE,

    /**
     * Strike delivered with an equipped weapon card attached to the striker.
     */
    WEAPON_STRIKE,

    /**
     * Defensive dodge avoiding damage and harmful effects from the opposing minion's strike.
     */
    DODGE,

    /**
     * Strike that terminates combat immediately upon resolution before damage or First Strike effects occur.
     */
    COMBAT_ENDS,

    /**
     * Special strike defined by a combat card, retainer, or innate minion card effect.
     */
    SPECIAL,

    /**
     * Automatic no-op strike recorded when a combatant cannot strike or has zero remaining additional strikes.
     */
    NONE
}
