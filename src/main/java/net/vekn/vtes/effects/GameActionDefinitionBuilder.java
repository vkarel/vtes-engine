package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.views.GameActionView;

public class GameActionDefinitionBuilder {
    private String id;
    private String name;
    private GameWindow window = GameWindow.MINION_PHASE_ACTION;
    private final List<GameActionArgument> arguments = new ArrayList<>();
    private BiPredicate<Game, GameActionView> applicability = (game, actionView) -> true;

    public static GameActionDefinitionBuilder create() {
        return new GameActionDefinitionBuilder();
    }

    public static GameActionDefinitionBuilder create(String id) {
        return new GameActionDefinitionBuilder().id(id);
    }

    public GameActionDefinitionBuilder id(String id) {
        this.id = Objects.requireNonNull(id, "ID is null");
        if (this.name == null) {
            this.name = id;
        }
        return this;
    }

    public GameActionDefinitionBuilder name(String name) {
        this.name = Objects.requireNonNull(name, "Name is null");
        return this;
    }

    public GameActionDefinitionBuilder window(GameWindow window) {
        this.window = Objects.requireNonNull(window, "GameWindow is null");
        return this;
    }

    public GameActionDefinitionBuilder argument(GameActionArgument argument) {
        if (argument != null) {
            this.arguments.add(argument);
        }
        return this;
    }

    public GameActionDefinitionBuilder argument(String argumentName, Consumer<GameActionView> evaluator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.of(argumentName, evaluator));
        }
        return this;
    }

    public GameActionDefinitionBuilder arguments(List<GameActionArgument> arguments) {
        if (arguments != null) {
            this.arguments.addAll(arguments);
        }
        return this;
    }

    public GameActionDefinitionBuilder arguments(GameActionArgument... arguments) {
        if (arguments != null) {
            this.arguments.addAll(Arrays.asList(arguments));
        }
        return this;
    }

    public GameActionDefinitionBuilder applicable(BiPredicate<Game, GameActionView> applicability) {
        this.applicability = Objects.requireNonNull(applicability, "Applicability is null");
        return this;
    }

    public GameActionDefinition build() {
        if (id == null) {
            throw new IllegalStateException("Action id is null");
        }
        final String actionId = this.id;
        final String actionName = this.name != null ? this.name : this.id;
        final GameWindow actionWindow = this.window;
        final List<GameActionArgument> actionArgs = List.copyOf(this.arguments);
        final BiPredicate<Game, GameActionView> actionApplicable = this.applicability;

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
            public GameWindow window() {
                return actionWindow;
            }

            @Override
            public List<GameActionArgument> arguments() {
                return actionArgs;
            }

            @Override
            public boolean isApplicable(Game game, GameActionView actionView) {
                return actionApplicable.test(game, actionView);
            }
        };
    }
}
