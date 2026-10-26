package net.vekn.vtes;

import java.util.Objects;

import net.vekn.vtes.cards.Cards;

public final class Environment {
    private final Cards cardsRepository;

    public Environment(Cards cardsRepository) {
        this.cardsRepository = Objects.requireNonNull(cardsRepository, "CardsRepository is null");
    }

    public Cards cards() {
        return cardsRepository;
    }
}
