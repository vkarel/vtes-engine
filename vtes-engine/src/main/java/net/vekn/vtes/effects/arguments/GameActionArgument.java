package net.vekn.vtes.effects.arguments;

import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;

import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Represents an argument requirement or parameter for a
 * {@link GameActionDefinition}.
 */
public interface GameActionArgument {

    /**
     * The unique name or identifier of this argument.
     *
     * @return the argument name
     */
    String name();

    /**
     * Human-readable description explaining what value or target is expected for this argument.
     *
     * @return argument description, never null
     */
    default String description() {
        return defaultDescriptionForName(name());
    }

    /**
     * Optional descriptive action verb/label shown in entity local target menus when selecting a
     * target for this argument (e.g., {@code "Discard"}, {@code "Enter combat"},
     * {@code "Gain 1 blood"}).
     *
     * @return optional target action label, or {@code null} to use client derivation
     */
    default String targetActionLabel() {
        ClientLocalizedText localized = targetActionLabelI18n();
        return localized != null ? localized.fallback() : null;
    }

    /**
     * Optional structured localization descriptor for {@link #targetActionLabel()}.
     *
     * @return optional localized target action label, or {@code null}
     */
    default ClientLocalizedText targetActionLabelI18n() {
        return null;
    }

    /**
     * Returns the underlying concrete {@link GameActionArgument} when this instance is a
     * delegating wrapper (such as {@link #withDescription(String)}), or {@code this} otherwise.
     *
     * @return the unwrapped argument
     */
    default GameActionArgument unwrap() {
        return this;
    }

    /**
     * Returns {@code true} if this argument applies to {@code actionView} and should be gathered.
     * Returning {@code false} causes {@link GameActionView#advanceStateMachine()} to skip this
     * argument automatically (for example, conditional targets gated on an earlier choice).
     *
     * @param actionView the game action currently gathering arguments
     * @return {@code true} if this argument should be prompted; {@code false} to skip it
     */
    default boolean isApplicable(GameActionView actionView) {
        return true;
    }

    /**
     * Returns a copy of this argument that is only gathered when {@code condition} returns
     * {@code true} for the current {@link GameActionView}.
     *
     * @param condition applicability predicate, must not be null
     * @return conditional delegating {@link GameActionArgument}
     */
    default GameActionArgument when(Predicate<GameActionView> condition) {
        Objects.requireNonNull(condition, "condition is null");
        GameActionArgument self = this;
        return new GameActionArgument() {
            @Override
            public String name() {
                return self.name();
            }

            @Override
            public String description() {
                return self.description();
            }

            @Override
            public String targetActionLabel() {
                return self.targetActionLabel();
            }

            @Override
            public ClientLocalizedText targetActionLabelI18n() {
                return self.targetActionLabelI18n();
            }

            @Override
            public GameActionArgument unwrap() {
                return self.unwrap();
            }

            @Override
            public boolean isApplicable(GameActionView actionView) {
                return self.isApplicable(actionView) && condition.test(actionView);
            }

            @Override
            public void evaluate(GameActionView actionView) {
                self.evaluate(actionView);
            }

            @Override
            public boolean validate(GameActionView actionView, ArgumentValue value) {
                return self.validate(actionView, value);
            }

            @Override
            public boolean validate(GameActionView actionView, String value) {
                return self.validate(actionView, value);
            }

            @Override
            public boolean isValid(GameActionView actionView, String value) {
                return self.isValid(actionView, value);
            }

            @Override
            public boolean validate(String value) {
                return self.validate(value);
            }

            @Override
            public boolean isValid(String value) {
                return self.isValid(value);
            }
        };
    }

    /**
     * Returns a copy of this argument with an explicit human-readable description.
     *
     * @param description custom argument description, must not be null
     * @return delegating {@link GameActionArgument} with {@code description}
     */
    default GameActionArgument withDescription(String description) {
        Objects.requireNonNull(description, "description is null");
        GameActionArgument self = this;
        return new GameActionArgument() {
            @Override
            public String name() {
                return self.name();
            }

            @Override
            public String description() {
                return description;
            }

            @Override
            public String targetActionLabel() {
                return self.targetActionLabel();
            }

            @Override
            public ClientLocalizedText targetActionLabelI18n() {
                return self.targetActionLabelI18n();
            }

            @Override
            public GameActionArgument unwrap() {
                return self.unwrap();
            }

            @Override
            public boolean isApplicable(GameActionView actionView) {
                return self.isApplicable(actionView);
            }

            @Override
            public void evaluate(GameActionView actionView) {
                self.evaluate(actionView);
            }

            @Override
            public boolean validate(GameActionView actionView, ArgumentValue value) {
                return self.validate(actionView, value);
            }

            @Override
            public boolean validate(GameActionView actionView, String value) {
                return self.validate(actionView, value);
            }

            @Override
            public boolean isValid(GameActionView actionView, String value) {
                return self.isValid(actionView, value);
            }

            @Override
            public boolean validate(String value) {
                return self.validate(value);
            }

            @Override
            public boolean isValid(String value) {
                return self.isValid(value);
            }
        };
    }

    /**
     * Returns a copy of this argument with an explicit plain-text target action verb/label shown
     * in local entity targeting menus (e.g., {@code "Discard"}, {@code "Gain 1 blood"}).
     *
     * @param targetActionLabel concise target action label, must not be null
     * @return delegating {@link GameActionArgument} with {@code targetActionLabel}
     */
    default GameActionArgument withTargetActionLabel(String targetActionLabel) {
        Objects.requireNonNull(targetActionLabel, "targetActionLabel is null");
        return withTargetActionLabel(targetActionLabel, null);
    }

    /**
     * Returns a copy of this argument with a structured localized target action verb/label shown
     * in local entity targeting menus.
     *
     * @param targetActionLabelI18n structured localized target action label, must not be null
     * @return delegating {@link GameActionArgument} with {@code targetActionLabelI18n}
     */
    default GameActionArgument withTargetActionLabel(ClientLocalizedText targetActionLabelI18n) {
        Objects.requireNonNull(targetActionLabelI18n, "targetActionLabelI18n is null");
        return withTargetActionLabel(targetActionLabelI18n.fallback(), targetActionLabelI18n);
    }

    private GameActionArgument withTargetActionLabel(
            String targetActionLabel,
            ClientLocalizedText targetActionLabelI18n) {
        GameActionArgument self = this;
        return new GameActionArgument() {
            @Override
            public String name() {
                return self.name();
            }

            @Override
            public String description() {
                return self.description();
            }

            @Override
            public String targetActionLabel() {
                return targetActionLabel;
            }

            @Override
            public ClientLocalizedText targetActionLabelI18n() {
                return targetActionLabelI18n;
            }

            @Override
            public GameActionArgument unwrap() {
                return self.unwrap();
            }

            @Override
            public boolean isApplicable(GameActionView actionView) {
                return self.isApplicable(actionView);
            }

            @Override
            public void evaluate(GameActionView actionView) {
                self.evaluate(actionView);
            }

            @Override
            public boolean validate(GameActionView actionView, ArgumentValue value) {
                return self.validate(actionView, value);
            }

            @Override
            public boolean validate(GameActionView actionView, String value) {
                return self.validate(actionView, value);
            }

            @Override
            public boolean isValid(GameActionView actionView, String value) {
                return self.isValid(actionView, value);
            }

            @Override
            public boolean validate(String value) {
                return self.validate(value);
            }

            @Override
            public boolean isValid(String value) {
                return self.isValid(value);
            }
        };
    }

    /**
     * Derives a default human-readable prompt description from a standard argument key name.
     *
     * @param name argument key name, may be {@code null}
     * @return human-readable description
     */
    static String defaultDescriptionForName(String name) {
        if (name == null || name.isBlank()) {
            return "Provide argument";
        }
        return switch (name) {
            case "targetPlayer" -> "Choose target Methuselah";
            case "targetPlayers" -> "Choose target Methuselahs";
            case "targetMinion" -> "Choose target minion";
            case "targetMinion2" -> "Choose second target minion";
            case "targetMinions" -> "Choose target minions";
            case "targetCard" -> "Choose target card";
            case "targetCard2" -> "Choose second target card";
            case "target" -> "Choose target";
            case "amount" -> "Choose amount";
            case "allocations" -> "Allocate points";
            case "effectLevel" -> "Choose discipline level";
            case "effectDisciplines" -> "Choose Disciplines to use";
            case "choice", "option" -> "Choose an option";
            case "voteSide" -> "Choose vote side (For / Against)";
            case "bloodToBurn" -> "Choose amount of blood to burn";
            case "rescueActorBlood" -> "Choose blood paid by acting minion";
            case "chosenPath" -> "Choose Sabbat Path";
            case "combatRange" -> "Choose combat range";
            case "counters" -> "Choose number of counters";
            case "equipmentCard" -> "Choose equipment card";
            case "clan" -> "Choose a Clan";
            case "discipline" -> "Choose a Discipline";
            case "sect" -> "Choose a Sect";
            default -> "Choose " + name.replaceAll("([a-z])([A-Z])", "$1 $2")
                    .replace('_', ' ')
                    .toLowerCase(java.util.Locale.ROOT);
        };
    }

    /**
     * Evaluates this argument on the specified game action view.
     *
     * @param actionView the game action view being evaluated
     */
    default void evaluate(GameActionView actionView) {
    }

    /**
     * Validates a typed {@link ArgumentValue} submitted by a client against this argument's
     * evaluated prompt specification and rules.
     *
     * @param actionView the game action view gathering arguments
     * @param value      the structured argument value
     * @return {@code true} if the argument value is valid, {@code false} otherwise
     */
    default boolean validate(GameActionView actionView, ArgumentValue value) {
        return value != null && validate(actionView, value.toCanonicalString());
    }

    /**
     * Validates whether the given argument value is valid for this argument on the
     * specified action.
     *
     * @param actionView the game action view gathering arguments
     * @param value      the serialized argument value to validate
     * @return {@code true} if the argument value is valid, {@code false} otherwise
     */
    default boolean validate(GameActionView actionView, String value) {
        return isValid(actionView, value);
    }

    /**
     * Validates whether the given argument value is valid for this argument on the
     * specified action.
     *
     * @param actionView the game action view gathering arguments
     * @param value      the serialized argument value to validate
     * @return {@code true} if the argument value is valid, {@code false} otherwise
     */
    default boolean isValid(GameActionView actionView, String value) {
        return isValid(value);
    }

    /**
     * Validates whether the given argument value is valid for this argument.
     *
     * @param value the serialized argument value to validate
     * @return {@code true} if the argument value is valid, {@code false} otherwise
     */
    default boolean validate(String value) {
        return isValid(value);
    }

    /**
     * Validates whether the given argument value is valid for this argument.
     *
     * @param value the serialized argument value to validate
     * @return {@code true} if the argument value is valid, {@code false} otherwise
     */
    default boolean isValid(String value) {
        return true;
    }

    /**
     * Creates a {@link GameActionArgument} with the specified name and evaluator
     * callback.
     *
     * @param name      the argument name
     * @param evaluator the evaluation handler
     * @return a new game action argument instance
     */
    static GameActionArgument of(String name, Consumer<GameActionView> evaluator) {
        return of(name, evaluator, (BiPredicate<GameActionView, String>) null);
    }

    /**
     * Creates a {@link GameActionArgument} with the specified name and validator
     * predicate.
     *
     * @param name      the argument name
     * @param validator the validation predicate
     * @return a new game action argument instance
     */
    static GameActionArgument validator(String name, Predicate<String> validator) {
        return of(name, null, (actionView, val) -> validator == null || validator.test(val));
    }

    /**
     * Creates a {@link GameActionArgument} with the specified name and action-aware
     * validator predicate.
     *
     * @param name      the argument name
     * @param validator the action-aware validation predicate
     * @return a new game action argument instance
     */
    static GameActionArgument validator(String name, BiPredicate<GameActionView, String> validator) {
        return of(name, null, validator);
    }

    /**
     * Creates a {@link GameActionArgument} with the specified name, evaluator, and
     * validator predicate.
     *
     * @param name      the argument name
     * @param evaluator the evaluation handler
     * @param validator the validation predicate
     * @return a new game action argument instance
     */
    static GameActionArgument of(String name, Consumer<GameActionView> evaluator, Predicate<String> validator) {
        return of(name, evaluator, (actionView, val) -> validator == null || validator.test(val));
    }

    /**
     * Creates a {@link GameActionArgument} with the specified name, evaluator, and
     * action-aware validator predicate.
     *
     * @param name      the argument name
     * @param evaluator the evaluation handler
     * @param validator the action-aware validation predicate
     * @return a new game action argument instance
     */
    static GameActionArgument of(String name, Consumer<GameActionView> evaluator,
                                 BiPredicate<GameActionView, String> validator) {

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

            @Override
            public boolean isValid(GameActionView actionView, String value) {
                if (validator != null) {
                    return validator.test(actionView, value);
                }
                return true;
            }

            @Override
            public boolean isValid(String value) {
                if (validator != null) {
                    return validator.test(null, value);
                }
                return true;
            }
        };
    }
}
