package net.vekn.vtes.decks;

import net.vekn.vtes.cards.Cards;

import java.util.Optional;

/**
 * Functional interface for validating deck legality against game and tournament rules.
 */
@FunctionalInterface
public interface DeckValidator {
    /**
     * Validates that the specified deck is legal given the provided card definitions.
     *
     * @param deck  the deck to validate
     * @param cards the card definitions repository
     * @return {@code true} if the deck is legal; {@code false} otherwise
     */
    boolean validate(Deck deck, Cards cards);

    /**
     * Validates that the specified deck is legal and returns a human-readable diagnostic reason
     * if validation fails.
     *
     * @param deck  the deck to validate
     * @param cards the card definitions repository
     * @return empty {@link Optional} if legal, or a diagnostic failure message otherwise
     */
    default Optional<String> validateWithReason(Deck deck, Cards cards) {
        return validate(deck, cards)
                ? Optional.empty()
                : Optional.of("Deck failed VTES validation rules");
    }
}
