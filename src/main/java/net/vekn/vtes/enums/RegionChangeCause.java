package net.vekn.vtes.enums;

/**
 * Cause attribution carried by minion region-transition events so triggers can inspect
 * why a minion left its previous region (e.g. damage, zero life, rescue, or card effect).
 */
public enum RegionChangeCause {
    /**
     * Vampire ran out of blood while mending normal damage and was wounded.
     */
    UNMENDED_DAMAGE,

    /**
     * Vampire took unprevented aggravated damage causing torpor or destruction at zero blood.
     */
    AGGRAVATED_DAMAGE,

    /**
     * Ally or Imbued minion dropped to zero life counters.
     */
    ZERO_LIFE,

    /**
     * Direct region transition inflicted by a card ability or action effect.
     */
    CARD_EFFECT,

    /**
     * Vampire rescued from torpor to ready region.
     */
    RESCUE,

    /**
     * Any other region transition not covered by specialized causes.
     */
    OTHER
}
