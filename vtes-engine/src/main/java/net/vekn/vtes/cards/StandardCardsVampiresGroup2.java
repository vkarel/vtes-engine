package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry coordinator for standard Vampire crypt cards of Group 2, delegating to
 * {@link StandardCardsVampiresGroup2Part1} and {@link StandardCardsVampiresGroup2Part2}.
 */
final class StandardCardsVampiresGroup2 {

    private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
            StandardCardsVampiresGroup2Part1::register,
            StandardCardsVampiresGroup2Part2::register);

    private StandardCardsVampiresGroup2() {
    }

    /**
     * Registers all Group 2 vampire crypt cards into {@code cards}.
     *
     * @param cards destination map keyed by card ID
     */
    static void register(Map<String, Card> cards) {
        StandardCards.runRegistrars(cards, PARTS);
    }
}
