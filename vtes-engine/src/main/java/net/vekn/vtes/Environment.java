package net.vekn.vtes;

import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;

import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.decks.StandardDeckValidator;
import net.vekn.vtes.effects.definitions.ActionDefinitions;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.combat.CombatEffectDefinitions;
import net.vekn.vtes.effects.combat.CombatEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.definitions.ReferendumDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.messages.GameOutput;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.triggers.TriggerDefinitions;
import net.vekn.vtes.utils.TextFormatter;
import net.vekn.vtes.views.Views;

/**
 * Immutable environment providing shared static definitions, repositories, and
 * configuration needed to initialize and run {@link Game} instances.
 */
public final class Environment {
    private final Cards cardsRepository;
    private final Views views;
    private final GameActionDefinitions gameActionDefinitions;
    private final ActionDefinitions actionDefinitions;
    private final ActionEffectDefinitions actionEffectDefinitions;
    private final ReferendumDefinitions referendumDefinitions;
    private final CombatEffectDefinitions combatEffectDefinitions;
    private final TriggerDefinitions triggerDefinitions;
    private final GameOutput output;
    private final ObjectMapper objectMapper;
    private final DeckValidator deckValidator;
    private final TextFormatter textFormatter;
    private final ClientStateSerializer clientStateSerializer;

    private Environment(
            Cards cardsRepository,
            Views views,
            GameActionDefinitions gameActionDefinitions,
            ActionDefinitions actionDefinitions,
            ActionEffectDefinitions actionEffectDefinitions,
            ReferendumDefinitions referendumDefinitions,
            CombatEffectDefinitions combatEffectDefinitions,
            TriggerDefinitions triggerDefinitions,
            GameOutput output,
            ObjectMapper objectMapper,
            DeckValidator deckValidator,
            TextFormatter textFormatter,
            ClientStateSerializer clientStateSerializer) {
        this.cardsRepository = Objects.requireNonNull(cardsRepository, "CardsRepository is null");
        this.views = Objects.requireNonNull(views, "Views is null");
        this.gameActionDefinitions = Objects.requireNonNull(gameActionDefinitions, "GameActionDefinitions is null");
        this.actionDefinitions = Objects.requireNonNull(actionDefinitions, "ActionDefinitions is null");
        this.actionEffectDefinitions = Objects.requireNonNull(actionEffectDefinitions, "ActionEffectDefinitions is null");
        this.referendumDefinitions = Objects.requireNonNull(referendumDefinitions, "ReferendumDefinitions is null");
        this.combatEffectDefinitions = Objects.requireNonNull(
                combatEffectDefinitions, "CombatEffectDefinitions is null");
        this.triggerDefinitions = Objects.requireNonNull(triggerDefinitions, "TriggerDefinitions is null");
        this.output = Objects.requireNonNull(output, "Output is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper is null");
        this.deckValidator = Objects.requireNonNull(deckValidator, "DeckValidator is null");
        this.textFormatter = Objects.requireNonNull(textFormatter, "TextFormatter is null");
        this.clientStateSerializer = Objects.requireNonNull(clientStateSerializer, "ClientStateSerializer is null");
    }

    /**
     * Creates a new builder for constructing an {@link Environment}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the static card definitions repository.
     *
     * @return the card repository
     */
    public Cards cards() {
        return cardsRepository;
    }

    /**
     * Returns the registry of view factories for entities.
     *
     * @return the views registry
     */
    public Views views() {
        return views;
    }

    /**
     * Returns the repository of game action definitions.
     *
     * @return the game action definitions repository
     */
    public GameActionDefinitions gameActionDefinitions() {
        return gameActionDefinitions;
    }

    /**
     * Returns the repository of ongoing minion action definitions.
     *
     * @return the action definitions repository
     */
    public ActionDefinitions actionDefinitions() {
        return actionDefinitions;
    }

    /**
     * Returns the repository of attached action effect definitions.
     *
     * @return the action effect definitions repository
     */
    public ActionEffectDefinitions actionEffectDefinitions() {
        return actionEffectDefinitions;
    }

    /**
     * Returns the repository of political referendum definitions.
     *
     * @return the referendum definitions repository
     */
    public ReferendumDefinitions referendumDefinitions() {
        return referendumDefinitions;
    }

    /**
     * Returns the repository of attached combat effect definitions.
     *
     * @return the combat effect definitions repository
     */
    public CombatEffectDefinitions combatEffectDefinitions() {
        return combatEffectDefinitions;
    }

    /**
     * Returns the repository of trigger definitions.
     *
     * @return the trigger definitions repository
     */
    public TriggerDefinitions triggerDefinitions() {
        return triggerDefinitions;
    }

    /**
     * Returns the message output channel for outbound game communication.
     *
     * @return the game output channel
     */
    public GameOutput output() {
        return output;
    }

    /**
     * Returns the configured object mapper for JSON serialization and
     * deserialization.
     *
     * @return the object mapper
     */
    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    /**
     * Returns the validator used to verify player deck legality.
     *
     * @return the deck validator
     */
    public DeckValidator deckValidator() {
        return deckValidator;
    }

    /**
     * Returns the text formatting utility used for message and log template interpolation.
     *
     * @return the text formatter
     */
    public TextFormatter textFormatter() {
        return textFormatter;
    }

    /**
     * Returns the viewer-scoped client state serializer used when dispatching game state
     * updates to players.
     *
     * @return the client state serializer
     */
    public ClientStateSerializer clientStateSerializer() {
        return clientStateSerializer;
    }

    /**
     * Fluent builder for creating {@link Environment} instances.
     */
    public static final class Builder {
        private Cards cardsRepository;
        private Views views;
        private GameActionDefinitions gameActionDefinitions = StandardGameActions.create();
        private ActionDefinitions actionDefinitions;
        private ActionEffectDefinitions actionEffectDefinitions;
        private ReferendumDefinitions referendumDefinitions;
        private CombatEffectDefinitions combatEffectDefinitions;
        private TriggerDefinitions triggerDefinitions;
        private GameOutput output = (playerExternalId, message) -> {
        };
        private ObjectMapper objectMapper = new ObjectMapper();
        private DeckValidator deckValidator = new StandardDeckValidator();
        private TextFormatter textFormatter = TextFormatter.builder().build();
        private ClientStateSerializer clientStateSerializer = ClientStateSerializer.create();

        /**
         * Constructs a new builder for {@link Environment}.
         */
        public Builder() {
        }

        /**
         * Sets the static cards repository.
         *
         * @param cardsRepository the cards repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code cardsRepository} is null
         */
        public Builder cards(Cards cardsRepository) {
            this.cardsRepository = Objects.requireNonNull(cardsRepository, "CardsRepository is null");
            return this;
        }

        /**
         * Sets the view factory registry.
         *
         * @param views the view factory registry, must not be null
         * @return this builder
         * @throws NullPointerException if {@code views} is null
         */
        public Builder views(Views views) {
            this.views = Objects.requireNonNull(views, "Views is null");
            return this;
        }

        /**
         * Sets the game action definitions repository.
         *
         * @param gameActionDefinitions the definitions repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code gameActionDefinitions} is null
         */
        public Builder gameActionDefinitions(GameActionDefinitions gameActionDefinitions) {
            this.gameActionDefinitions = Objects.requireNonNull(gameActionDefinitions, "GameActionDefinitions is null");
            return this;
        }

        /**
         * Sets the ongoing minion action definitions repository.
         *
         * @param actionDefinitions the action definitions repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionDefinitions} is null
         */
        public Builder actionDefinitions(ActionDefinitions actionDefinitions) {
            this.actionDefinitions = Objects.requireNonNull(actionDefinitions, "ActionDefinitions is null");
            return this;
        }

        /**
         * Sets the attached action effect definitions repository.
         *
         * @param actionEffectDefinitions the action effect definitions repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionEffectDefinitions} is null
         */
        public Builder actionEffectDefinitions(ActionEffectDefinitions actionEffectDefinitions) {
            this.actionEffectDefinitions = Objects.requireNonNull(
                    actionEffectDefinitions, "ActionEffectDefinitions is null");
            return this;
        }

        /**
         * Sets the referendum definitions repository.
         *
         * @param referendumDefinitions the referendum definitions repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code referendumDefinitions} is null
         */
        public Builder referendumDefinitions(ReferendumDefinitions referendumDefinitions) {
            this.referendumDefinitions = Objects.requireNonNull(
                    referendumDefinitions, "ReferendumDefinitions is null");
            return this;
        }

        /**
         * Sets the attached combat effect definitions repository.
         *
         * @param combatEffectDefinitions the combat effect definitions repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code combatEffectDefinitions} is null
         */
        public Builder combatEffectDefinitions(CombatEffectDefinitions combatEffectDefinitions) {
            this.combatEffectDefinitions = Objects.requireNonNull(
                    combatEffectDefinitions, "CombatEffectDefinitions is null");
            return this;
        }

        /**
         * Sets the trigger definitions repository.
         *
         * @param triggerDefinitions the trigger definitions repository, must not be null
         * @return this builder
         * @throws NullPointerException if {@code triggerDefinitions} is null
         */
        public Builder triggerDefinitions(TriggerDefinitions triggerDefinitions) {
            this.triggerDefinitions = Objects.requireNonNull(
                    triggerDefinitions, "TriggerDefinitions is null");
            return this;
        }

        /**
         * Sets the outbound game message channel.
         *
         * @param output the outbound message handler, must not be null
         * @return this builder
         * @throws NullPointerException if {@code output} is null
         */
        public Builder output(GameOutput output) {
            this.output = Objects.requireNonNull(output, "Output is null");
            return this;
        }

        /**
         * Sets the JSON object mapper.
         *
         * @param objectMapper the object mapper, must not be null
         * @return this builder
         * @throws NullPointerException if {@code objectMapper} is null
         */
        public Builder objectMapper(ObjectMapper objectMapper) {
            this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper is null");
            return this;
        }

        /**
         * Sets the deck validator.
         *
         * @param deckValidator the deck validator, must not be null
         * @return this builder
         * @throws NullPointerException if {@code deckValidator} is null
         */
        public Builder deckValidator(DeckValidator deckValidator) {
            this.deckValidator = Objects.requireNonNull(deckValidator, "DeckValidator is null");
            return this;
        }

        /**
         * Sets the text formatter.
         *
         * @param textFormatter the text formatter, must not be null
         * @return this builder
         * @throws NullPointerException if {@code textFormatter} is null
         */
        public Builder textFormatter(TextFormatter textFormatter) {
            this.textFormatter = Objects.requireNonNull(textFormatter, "TextFormatter is null");
            return this;
        }

        /**
         * Sets the client state serializer used to build viewer-specific game state updates.
         *
         * @param clientStateSerializer the client state serializer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code clientStateSerializer} is null
         */
        public Builder clientStateSerializer(ClientStateSerializer clientStateSerializer) {
            this.clientStateSerializer = Objects.requireNonNull(clientStateSerializer, "ClientStateSerializer is null");
            return this;
        }

        /**
         * Builds and returns a new {@link Environment} configured with this builder's
         * properties.
         *
         * @return a new environment instance
         * @throws NullPointerException if any mandatory dependency was not set
         */
        public Environment build() {
            Objects.requireNonNull(cardsRepository, "CardsRepository is null");
            Objects.requireNonNull(views, "Views is null");
            ActionDefinitions resolvedActionDefs = actionDefinitions != null
                    ? actionDefinitions
                    : StandardGameActions.actionDefinitions(cardsRepository);
            ActionEffectDefinitions resolvedEffectDefs = actionEffectDefinitions != null
                    ? actionEffectDefinitions
                    : StandardGameActions.actionEffectDefinitions(cardsRepository);
            ReferendumDefinitions resolvedReferendumDefs = referendumDefinitions != null
                    ? referendumDefinitions
                    : StandardGameActions.referendumDefinitions(cardsRepository);
            CombatEffectDefinitions resolvedCombatEffectDefs = combatEffectDefinitions != null
                    ? combatEffectDefinitions
                    : StandardGameActions.combatEffectDefinitions(cardsRepository);
            TriggerDefinitions resolvedTriggerDefs = triggerDefinitions != null
                    ? triggerDefinitions
                    : StandardTriggers.create(cardsRepository);
            return new Environment(
                    cardsRepository,
                    views,
                    gameActionDefinitions,
                    resolvedActionDefs,
                    resolvedEffectDefs,
                    resolvedReferendumDefs,
                    resolvedCombatEffectDefs,
                    resolvedTriggerDefs,
                    output,
                    objectMapper,
                    deckValidator,
                    textFormatter,
                    clientStateSerializer);
        }
    }
}
