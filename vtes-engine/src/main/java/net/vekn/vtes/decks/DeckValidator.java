package net.vekn.vtes.decks;

import net.vekn.vtes.cards.Cards;

/**
 * Functional interface for validating deck legality against game and tournament rules.
 */
@FunctionalInterface
public interface DeckValidator {
    /**
     * Validates that the specified deck is legal given the provided card definitions.
     *
     * @param deck the deck to validate
     * @param cards the card definitions repository
     * @return {@code true} if the deck is legal; {@code false} otherwise
     */
    boolean validate(Deck deck, Cards cards);
}
