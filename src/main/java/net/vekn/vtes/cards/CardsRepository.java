package net.vekn.vtes.cards;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * In-memory repository implementing {@link Cards} backed by a map.
 */
public class CardsRepository implements Cards {
    private final Map<String, Card> cards;

    /**
     * Constructs a repository with a map of card definitions.
     *
     * @param cards the cards map
     */
    public CardsRepository(Map<String, Card> cards) {
        this.cards = cards;
    }

    @Override
    public Card byId(String id) {
        if (cards.containsKey(id)) {
            return cards.get(id);
        }
        throw new NoSuchElementException(String.format("Card '" + id + "' not defined"));
    }
}
