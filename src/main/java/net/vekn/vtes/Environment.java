package net.vekn.vtes;

import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;

import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.decks.StandardDeckValidator;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.messages.GameOutput;
import net.vekn.vtes.views.Views;

public final class Environment {
    private final Cards cardsRepository;
    private final Views views;
    private final GameActionDefinitions gameActionDefinitions;
    private final GameOutput output;
    private final ObjectMapper objectMapper;
    private final DeckValidator deckValidator;

    private Environment(
            Cards cardsRepository,
            Views views,
            GameActionDefinitions gameActionDefinitions,
            GameOutput output,
            ObjectMapper objectMapper,
            DeckValidator deckValidator) {
        this.cardsRepository = Objects.requireNonNull(cardsRepository, "CardsRepository is null");
        this.views = Objects.requireNonNull(views, "Views is null");
        this.gameActionDefinitions = Objects.requireNonNull(gameActionDefinitions, "GameActionDefinitions is null");
        this.output = Objects.requireNonNull(output, "Output is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper is null");
        this.deckValidator = Objects.requireNonNull(deckValidator, "DeckValidator is null");
    }

    public static Builder builder() {
        return new Builder();
    }

    public Cards cards() {
        return cardsRepository;
    }

    public Views views() {
        return views;
    }

    public GameActionDefinitions gameActionDefinitions() {
        return gameActionDefinitions;
    }

    public GameOutput output() {
        return output;
    }

    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    public DeckValidator deckValidator() {
        return deckValidator;
    }

    public static final class Builder {
        private Cards cardsRepository;
        private Views views;
        private GameActionDefinitions gameActionDefinitions = StandardGameActions.create();
        private GameOutput output = (playerExternalId, message) -> {};
        private ObjectMapper objectMapper = new ObjectMapper();
        private DeckValidator deckValidator = new StandardDeckValidator();

        public Builder() {
        }

        public Builder cards(Cards cardsRepository) {
            this.cardsRepository = Objects.requireNonNull(cardsRepository, "CardsRepository is null");
            return this;
        }

        public Builder views(Views views) {
            this.views = Objects.requireNonNull(views, "Views is null");
            return this;
        }

        public Builder gameActionDefinitions(GameActionDefinitions gameActionDefinitions) {
            this.gameActionDefinitions = Objects.requireNonNull(gameActionDefinitions, "GameActionDefinitions is null");
            return this;
        }

        public Builder output(GameOutput output) {
            this.output = Objects.requireNonNull(output, "Output is null");
            return this;
        }

        public Builder objectMapper(ObjectMapper objectMapper) {
            this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper is null");
            return this;
        }

        public Builder deckValidator(DeckValidator deckValidator) {
            this.deckValidator = Objects.requireNonNull(deckValidator, "DeckValidator is null");
            return this;
        }

        public Environment build() {
            return new Environment(cardsRepository, views, gameActionDefinitions, output, objectMapper, deckValidator);
        }
    }
}
