package net.vekn.vtes.decks;

import net.vekn.vtes.cards.Cards;

@FunctionalInterface
public interface DeckValidator {
    boolean validate(Deck deck, Cards cards);
}

