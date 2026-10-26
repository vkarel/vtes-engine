package net.vekn.vtes.cards;

import java.util.Map;
import java.util.NoSuchElementException;

public class CardsRepository implements Cards {
    private final Map<String, Card> cards;
    
    public CardsRepository(Map<String, Card> cards) {
        this.cards = cards;
    }

    @Override
    public Card byId(String id) {
        if(cards.containsKey(id))
            return cards.get(id);
        throw new NoSuchElementException(String.format("Card '" + id + "' not defined"));
    }
}
