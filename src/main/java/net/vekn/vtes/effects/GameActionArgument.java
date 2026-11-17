package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.Consumer;

import net.vekn.vtes.views.GameActionView;

/**
 * Represents an argument requirement or parameter for a {@link GameActionDefinition}.
 */
public interface GameActionArgument {

    /**
     * The unique name or identifier of this argument.
     *
     * @return the argument name
     */
    String name();

    /**
     * Evaluates this argument on the specified game action view.
     *
     * @param actionView the game action view being evaluated
     */
    default void evaluate(GameActionView actionView) {
    }

    /**
     * Creates a {@link GameActionArgument} with the specified name and evaluator callback.
     *
     * @param name      the argument name
     * @param evaluator the evaluation handler
     * @return a new game action argument instance
     */
    static GameActionArgument of(String name, Consumer<GameActionView> evaluator) {
        Objects.requireNonNull(name, "Argument name is null");
        return new GameActionArgument() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public void evaluate(GameActionView actionView) {
                if (evaluator != null) {
                    evaluator.accept(actionView);
                }
            }
        };
    }
}
