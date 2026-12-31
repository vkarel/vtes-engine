package net.vekn.vtes.effects.arguments;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.views.GameActionView;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

/**
 * Shared base class for prompt-driven {@link GameActionArgument} implementations,
 * holding the argument name, optional custom description, optional prompted-player
 * resolver, and the common {@link #evaluate(GameActionView)} template.
 *
 * @param <S> concrete {@link ArgumentPromptSpec} produced by this argument
 */
public abstract class AbstractPromptArgument<S extends ArgumentPromptSpec> implements GameActionArgument {
    private final String name;
    private final String description;
    private final Function<GameActionView, UUID> promptedPlayerSupplier;

    /**
     * Constructs a prompt argument with its mandatory name and optional description and
     * prompted-player supplier.
     *
     * @param name                   target attribute/argument name, must not be null
     * @param description            optional custom prompt description, may be {@code null}
     * @param promptedPlayerSupplier optional supplier resolving which player is prompted, may be {@code null}
     */
    protected AbstractPromptArgument(
            String name,
            String description,
            Function<GameActionView, UUID> promptedPlayerSupplier) {
        this.name = Objects.requireNonNull(name, "Argument name is null");
        this.description = description;
        this.promptedPlayerSupplier = promptedPlayerSupplier;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        if (description != null && !description.isBlank()) {
            return description;
        }
        return defaultDescription();
    }

    /**
     * Derives the fallback prompt description when no explicit description was configured.
     *
     * @return non-null default description
     */
    protected abstract String defaultDescription();

    /**
     * Evaluates the live prompt specification for {@code actionView}, or returns {@code null}
     * if no prompt should currently be presented.
     *
     * @param actionView active game action view
     * @return evaluated prompt spec, or {@code null} to clear any active prompt
     */
    protected abstract S computeSpec(GameActionView actionView);

    @Override
    public void evaluate(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        S spec = computeSpec(actionView);
        if (spec == null) {
            actionView.clearArgumentPrompt();
            return;
        }
        UUID promptedPlayer = promptedPlayerSupplier != null ? promptedPlayerSupplier.apply(actionView) : null;
        actionView.setArgumentPrompt(spec, promptedPlayer);
    }
}
