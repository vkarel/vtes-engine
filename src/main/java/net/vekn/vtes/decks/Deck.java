package net.vekn.vtes.decks;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Deck {
    private final Map<String, Integer> cards;

    private Deck(Map<String, Integer> cards) {
        this.cards = Collections.unmodifiableMap(new LinkedHashMap<>(cards));
    }

    public static Builder builder() {
        return new Builder();
    }

    public Map<String, Integer> cards() {
        return cards;
    }

    public static final class Builder {
        private final Map<String, Integer> cards = new LinkedHashMap<>();

        public Builder() {
        }

        public Builder card(String cardId, int count) {
            Objects.requireNonNull(cardId, "CardId is null");
            cards.put(cardId, count);
            return this;
        }

        public Builder cards(Map<String, Integer> cards) {
            Objects.requireNonNull(cards, "Cards is null");
            cards.forEach(this::card);
            return this;
        }

        public Deck build() {
            return new Deck(cards);
        }
    }
}

