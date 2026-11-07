package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.function.Consumer;

import net.vekn.vtes.views.GameActionView;

public interface GameActionArgument {
    String name();

    default void evaluate(GameActionView actionView) {
    }

    static GameActionArgument of(String name) {
        Objects.requireNonNull(name, "Argument name is null");
        return of(name, actionView -> {});
    }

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
