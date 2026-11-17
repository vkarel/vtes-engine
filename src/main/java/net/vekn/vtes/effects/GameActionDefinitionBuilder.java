package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

/**
 * Fluent builder for constructing immutable {@link GameActionDefinition} instances.
 */
public class GameActionDefinitionBuilder {
    private String id;
    private String name;
    private GameActionType type = GameActionType.ACTION;
    private final List<GameActionArgument> arguments = new ArrayList<>();
    private BiConsumer<Game, GameActionView> evaluator = (game, actionView) -> {};
    private BiPredicate<Game, View> applicability;

    private GameActionDefinitionBuilder() {
    }

    /**
     * Creates an empty action definition builder.
     *
     * @return a new builder
     */
    public static GameActionDefinitionBuilder create() {
        return new GameActionDefinitionBuilder();
    }

    /**
     * Creates an action definition builder pre-initialized with an identifier.
     *
     * @param id the action identifier
     * @return a new builder
     */
    public static GameActionDefinitionBuilder create(String id) {
        return new GameActionDefinitionBuilder().id(id);
    }

    /**
     * Sets the identifier of the action.
     *
     * @param id the action identifier
     * @return this builder
     */
    public GameActionDefinitionBuilder id(String id) {
        this.id = Objects.requireNonNull(id, "ID is null");
        if (this.name == null) {
            this.name = id;
        }
        return this;
    }

    /**
     * Sets the human-readable display name of the action.
     *
     * @param name the action name
     * @return this builder
     */
    public GameActionDefinitionBuilder name(String name) {
        this.name = Objects.requireNonNull(name, "Name is null");
        return this;
    }

    /**
     * Sets the type of the action.
     *
     * @param type the action type
     * @return this builder
     */
    public GameActionDefinitionBuilder type(GameActionType type) {
        this.type = Objects.requireNonNull(type, "GameActionType is null");
        return this;
    }

    /**
     * Configures the action type as {@link GameActionType#ACTION}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder action() {
        return type(GameActionType.ACTION);
    }

    /**
     * Configures the action type as {@link GameActionType#MODIFIER}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder modifier() {
        return type(GameActionType.MODIFIER);
    }

    /**
     * Configures the action type as {@link GameActionType#REACTION}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder reaction() {
        return type(GameActionType.REACTION);
    }

    /**
     * Configures the action type as {@link GameActionType#COMBAT}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder combat() {
        return type(GameActionType.COMBAT);
    }

    /**
     * Configures the action type as {@link GameActionType#MASTER}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder master() {
        return type(GameActionType.MASTER);
    }

    /**
     * Configures the action type as {@link GameActionType#EVENT}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder event() {
        return type(GameActionType.EVENT);
    }

    /**
     * Configures the action type as {@link GameActionType#USE}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder use() {
        return type(GameActionType.USE);
    }

    /**
     * Configures the trigger window for this action.
     *
     * @param window the game window
     * @return this builder
     */
    public GameActionDefinitionBuilder window(GameWindow window) {
        // this.window = Objects.requireNonNull(window, "GameWindow is null");
        return this;
    }

    /**
     * Appends an argument definition to the action.
     *
     * @param argument the action argument
     * @return this builder
     */
    public GameActionDefinitionBuilder argument(GameActionArgument argument) {
        if (argument != null) {
            this.arguments.add(argument);
        }
        return this;
    }

    /**
     * Appends an argument definition with name and evaluator to the action.
     *
     * @param argumentName the argument name
     * @param evaluator    the evaluation handler
     * @return this builder
     */
    public GameActionDefinitionBuilder argument(String argumentName, Consumer<GameActionView> evaluator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.of(argumentName, evaluator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name and validator to the action.
     *
     * @param argumentName the argument name
     * @param validator the validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argumentValidator(String argumentName, Predicate<String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.validator(argumentName, validator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name and action-aware validator to the action.
     *
     * @param argumentName the argument name
     * @param validator the action-aware validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argumentValidator(String argumentName, BiPredicate<GameActionView, String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.validator(argumentName, validator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name, evaluator, and validator to the action.
     *
     * @param argumentName the argument name
     * @param evaluator the evaluation handler
     * @param validator the validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argument(String argumentName, Consumer<GameActionView> evaluator, Predicate<String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.of(argumentName, evaluator, validator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name, evaluator, and action-aware validator to the action.
     *
     * @param argumentName the argument name
     * @param evaluator the evaluation handler
     * @param validator the action-aware validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argument(String argumentName, Consumer<GameActionView> evaluator, BiPredicate<GameActionView, String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.of(argumentName, evaluator, validator));
        }
        return this;
    }

    /**
     * Appends a list of arguments to the action.
     *
     * @param arguments the list of arguments
     * @return this builder
     */
    public GameActionDefinitionBuilder arguments(List<GameActionArgument> arguments) {
        if (arguments != null) {
            this.arguments.addAll(arguments);
        }
        return this;
    }

    /**
     * Appends an array of arguments to the action.
     *
     * @param arguments the array of arguments
     * @return this builder
     */
    public GameActionDefinitionBuilder arguments(GameActionArgument... arguments) {
        if (arguments != null) {
            this.arguments.addAll(Arrays.asList(arguments));
        }
        return this;
    }

    /**
     * Configures an applicability predicate for this action based on game state and subject.
     *
     * @param applicability the predicate checking applicability
     * @return this builder
     */
    public GameActionDefinitionBuilder applicable(BiPredicate<Game, View> applicability) {
        this.applicability = Objects.requireNonNull(applicability, "Applicability is null");
        return this;
    }

    /**
     * Sets the evaluation logic with access to both game and action view.
     *
     * @param evaluator the consumer resolving the action
     * @return this builder
     */
    public GameActionDefinitionBuilder evaluate(BiConsumer<Game, GameActionView> evaluator) {
        this.evaluator = Objects.requireNonNull(evaluator, "Evaluator is null");
        return this;
    }

    /**
     * Sets the evaluation logic operating on the action view.
     *
     * @param evaluator the consumer resolving the action
     * @return this builder
     */
    public GameActionDefinitionBuilder evaluate(Consumer<GameActionView> evaluator) {
        Objects.requireNonNull(evaluator, "Evaluator is null");
        this.evaluator = (game, actionView) -> evaluator.accept(actionView);
        return this;
    }

    /**
     * Builds and returns a new {@link GameActionDefinition} instance.
     *
     * @return the constructed game action definition
     * @throws IllegalStateException if the action identifier has not been specified
     */
    public GameActionDefinition build() {
        if (id == null) {
            throw new IllegalStateException("Action id is null");
        }
        final String actionId = this.id;
        final String actionName = this.name != null ? this.name : this.id;
        final GameActionType actionType = this.type;
        // final GameWindow actionWindow = this.window;
        final List<GameActionArgument> actionArgs = List.copyOf(this.arguments);
        final BiConsumer<Game, GameActionView> actionEvaluator = this.evaluator;
        final BiPredicate<Game, View> actionApplicability = this.applicability;

        return new GameActionDefinition() {
            @Override
            public String id() {
                return actionId;
            }

            @Override
            public String name() {
                return actionName;
            }

            @Override
            public GameActionType type() {
                return actionType;
            }

            @Override
            public List<GameActionArgument> arguments() {
                return actionArgs;
            }

            @Override
            public boolean isApplicable(Game game, View subject) {
                if (actionApplicability != null) {
                    return actionApplicability.test(game, subject);
                }
                return true;
            }

            @Override
            public void evaluate(Game game, GameActionView actionView) {
                if (actionEvaluator != null) {
                    actionEvaluator.accept(game, actionView);
                }
            }
        };
    }
}
