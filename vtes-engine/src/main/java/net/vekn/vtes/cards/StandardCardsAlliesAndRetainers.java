package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.vekn.vtes.views.View;

/**
 * Registry coordinator and shared helpers for standard Ally and Retainer library cards.
 */
final class StandardCardsAlliesAndRetainers {

        private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
                        StandardCardsAlliesAndRetainersPart1::register,
                        StandardCardsAlliesAndRetainersPart2::register);

        private StandardCardsAlliesAndRetainers() {
        }

        /**
         * Registers all standard Ally and Retainer cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                StandardCards.runRegistrars(cards, PARTS);
        }

        static int printedLife(View ally) {
                if (ally == null) {
                        return 0;
                }
                return ally.optionalCard().map(c -> {
                        String raw = c.get(Card.LIFE);
                        if (raw == null || raw.isBlank()) {
                                return 0;
                        }
                        try {
                                return Integer.parseInt(raw.trim());
                        } catch (NumberFormatException e) {
                                return 0;
                        }
                }).orElse(0);
        }

        static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
