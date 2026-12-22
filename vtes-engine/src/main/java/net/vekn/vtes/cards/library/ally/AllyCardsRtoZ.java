package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.cards.Card;

import java.util.Map;

/**
 * Ally library cards alphabetically from R to Z ({@code 101537 Rafastio Ghoul} through
 * {@code 102202 Young Bloods}, 40 cards total).
 * <p>
 * Card definitions are delegated to {@link AllyShard2StubHelpersRtoT} (27 cards: R–U) and
 * {@link AllyShard2StubHelpersVtoZ} (13 cards: V–Z) to keep every source file compact and
 * well below the 300 KB size limit.
 */
public final class AllyCardsRtoZ {

    private AllyCardsRtoZ() {
    }

    /**
     * Registers part 1 of {@code AllyCardsRtoZ} (27 cards: {@code 101537 Rafastio Ghoul}
     * through {@code 102065 Underbridge Stray}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        AllyShard2StubHelpersRtoT.registerRtoT(cards);
    }

    /**
     * Registers part 2 of {@code AllyCardsRtoZ} (13 cards: {@code 102087 Vagabond Mystic}
     * through {@code 102202 Young Bloods}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        AllyShard2StubHelpersVtoZ.registerVtoZ(cards);
    }
}
