package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.cards.Card;

import java.util.Map;

/**
 * Standard Ally library card registrations (85 cards, alphabetical A–Q: {@code 102217}
 * <em>47th Street Royals</em> through {@code 101527} <em>Qetu the Evil Doer</em>).
 *
 * <p>Delegates to four sharded helper classes to stay well below the 300 KB per-file size limit:
 * <ul>
 *     <li>{@link AllyShard1StubHelpersAtoC} (24 cards: {@code 102217}–{@code 100475})</li>
 *     <li>{@link AllyShard1StubHelpersCtoG} (24 cards: {@code 102372}–{@code 100867})</li>
 *     <li>{@link AllyShard1StubHelpersGtoM} (22 cards: {@code 100875}–{@code 102386})</li>
 *     <li>{@link AllyShard1StubHelpersMtoQ} (15 cards: {@code 101261}–{@code 101527})</li>
 * </ul>
 */
public final class AllyCardsAtoQ {

    private AllyCardsAtoQ() {
    }

    /**
     * Registers part 1 of AllyCardsAtoQ (48 cards: A–G).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        AllyShard1StubHelpersAtoC.registerAll(cards);
        AllyShard1StubHelpersCtoG.registerAll(cards);
    }

    /**
     * Registers part 2 of AllyCardsAtoQ (22 cards: G–M).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        AllyShard1StubHelpersGtoM.registerAll(cards);
    }

    /**
     * Registers part 3 of AllyCardsAtoQ (15 cards: M–Q).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        AllyShard1StubHelpersMtoQ.registerAll(cards);
    }
}
