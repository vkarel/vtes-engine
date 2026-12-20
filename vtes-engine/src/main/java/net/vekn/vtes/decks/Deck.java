package net.vekn.vtes.decks;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable representation of a player's deck containing card IDs and their respective quantities.
 */
public final class Deck {
    private final Map<String, Integer> cards;

    private Deck(Map<String, Integer> cards) {
        this.cards = Collections.unmodifiableMap(new LinkedHashMap<>(cards));
    }

    /**
     * Creates a new builder for constructing a {@link Deck}.
     *
     * @return a new deck builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns an unmodifiable map of card IDs to their quantities in this deck.
     *
     * @return map of card ID to count
     */
    public Map<String, Integer> cards() {
        return cards;
    }

    /**
     * Fluent builder for creating {@link Deck} instances.
     */
    public static final class Builder {
        private final Map<String, Integer> cards = new LinkedHashMap<>();

        /**
         * Constructs a new builder for {@link Deck}.
         */
        public Builder() {
        }

        /**
         * Adds a card with the specified count to the deck.
         *
         * @param cardId the ID of the card, must not be null
         * @param count  the quantity of the card
         * @return this builder
         * @throws NullPointerException if {@code cardId} is null
         */
        public Builder card(String cardId, int count) {
            Objects.requireNonNull(cardId, "CardId is null");
            cards.put(cardId, count);
            return this;
        }

        /**
         * Adds all cards from the specified map into the deck.
         *
         * @param cards map of card IDs to quantities, must not be null
         * @return this builder
         * @throws NullPointerException if {@code cards} is null
         */
        public Builder cards(Map<String, Integer> cards) {
            Objects.requireNonNull(cards, "Cards is null");
            cards.forEach(this::card);
            return this;
        }

        /**
         * Builds and returns a new {@link Deck}.
         *
         * @return a new deck
         */
        public Deck build() {
            return new Deck(cards);
        }
    }
}
