package net.vekn.vtes;

import java.util.Objects;

import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.views.Views;

public final class Environment {
    private final Cards cardsRepository;
    private final Views views;

    public Environment(Cards cardsRepository, Views views) {
        this.cardsRepository = Objects.requireNonNull(cardsRepository, "CardsRepository is null");
        this.views = Objects.requireNonNull(views, "Views is null");
    }

    public Cards cards() {
        return cardsRepository;
    }

    public Views views() {
        return views;
    }
}
