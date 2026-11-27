package net.vekn.vtes.enums;

/**
 * Attribution of where a combat damage packet originated, governing dodge and prevention eligibility.
 */
public enum DamageSourceKind {
    /**
     * Damage inflicted directly by the opposing minion (e.g. hand strike, weapon strike, minion strike card).
     */
    MINION,

    /**
     * Damage inflicted by an opposing retainer (e.g. Murder of Crows); unaffected by Dodge.
     */
    RETAINER,

    /**
     * Environmental or non-minion damage inflicted by a card effect (e.g. Carrion Crows); unaffected by Dodge.
     */
    CARD;

    /**
     * Returns {@code true} if this damage source is environmental (non-minion), such as a retainer or card effect.
     *
     * @return {@code true} for {@link #RETAINER} or {@link #CARD}, {@code false} for {@link #MINION}
     */
    public boolean isEnvironmental() {
        return this != MINION;
    }
}
