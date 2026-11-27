package net.vekn.vtes.enums;

/**
 * Scoping rules defining the uniqueness and contestability of vampire political titles.
 */
public enum TitleUniqueness {
    /**
     * Unique across the entire game (e.g. Regent, Liaison).
     */
    UNIQUE,

    /**
     * Unique per city (e.g. Prince, Archbishop, Baron).
     */
    PER_CITY,

    /**
     * Unique per clan across the entire game (e.g. Justicar, Inner Circle).
     */
    PER_CLAN,

    /**
     * Not unique; multiple vampires can hold this title simultaneously without contesting (e.g. Primogen, Bishop).
     */
    NON_UNIQUE
}
