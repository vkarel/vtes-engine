package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToIntBiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Fluent builder for constructing immutable {@link GameActionDefinition}
 * instances.
 */
public class GameActionDefinitionBuilder {
    private String id;
    private String cardId;
    private String name;
    private String description;
    private List<String> requiredDisciplines;
    private GameActionType type = GameActionType.ACTION;
    private DrawActionRole drawRole = DrawActionRole.NONE;
    private boolean outOfTurn;
    private ActionDefinition actionDefinition;
    private ActionDefinition.Builder actionDefinitionBuilder;
    private ReferendumDefinition referendumDefinition;
    private ReferendumDefinition.Builder referendumDefinitionBuilder;
    private ActionEffectDefinition actionEffectDefinition;
    private ActionEffectDefinition.Builder actionEffectDefinitionBuilder;
    private CombatEffectDefinition combatEffectDefinition;
    private CombatEffectDefinition.Builder combatEffectDefinitionBuilder;
    private ActionDefinition builtActionDefinition;
    private ReferendumDefinition builtReferendumDefinition;
    private GameActionDefinition builtReferendumTermsGameActionDefinition;
    private ActionEffectDefinition builtActionEffectDefinition;
    private CombatEffectDefinition builtCombatEffectDefinition;
    private final List<GameActionArgument> arguments = new ArrayList<>();
    private BiConsumer<Game, GameActionView> evaluator;
    private BiPredicate<Game, View> assignability;
    private BiPredicate<Game, View> usability;
    private ProviderPredicate providerUsability;
    private BiPredicate<Game, View> mandatoryPredicate;
    private ToIntBiFunction<Game, GameActionView> variableBloodCostFn;
    private ToIntBiFunction<Game, GameActionView> variablePoolCostFn;
    private boolean nonCombatant;
    private Phase delayedReplacementUntil;

    /**
     * Functional predicate evaluating usability against both the action provider and target subject.
     */
    @FunctionalInterface
    public interface ProviderPredicate {
        /**
         * Tests whether an action supplied by {@code provider} can be used by {@code subject} in {@code game}.
         *
         * @param game     current game instance
         * @param provider entity supplying or backing the action
         * @param subject  entity initiating or affected by the action
         * @return {@code true} if usable
         */
        boolean test(Game game, View provider, View subject);
    }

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
     * Returns the configured action identifier, or {@code null} if not yet set.
     *
     * @return the action identifier or {@code null}
     */
    public String id() {
        return id;
    }

    /**
     * Returns the configured human-readable action name, or {@code null} if not yet
     * set.
     *
     * @return the action name or {@code null}
     */
    public String name() {
        return name;
    }

    /**
     * Returns {@code true} if this game action definition configures an evaluator or a domain
     * effect/action/referendum/combat sub-definition rather than being a bare usability stub.
     *
     * @return {@code true} when meaningful runtime behavior is configured
     */
    public boolean hasMeaningfulBehavior() {
        if (evaluator != null) {
            return true;
        }
        if (referendumDefinition != null) {
            return referendumDefinition.hasMeaningfulBehavior();
        }
        if (referendumDefinitionBuilder != null) {
            return referendumDefinitionBuilder.hasMeaningfulBehavior();
        }
        if (actionDefinition != null) {
            return actionDefinition.hasMeaningfulBehavior();
        }
        if (actionDefinitionBuilder != null) {
            return actionDefinitionBuilder.hasMeaningfulBehavior();
        }
        return actionEffectDefinition != null
                || actionEffectDefinitionBuilder != null
                || combatEffectDefinition != null
                || combatEffectDefinitionBuilder != null;
    }

    /**
     * Returns the configured static card identifier, or {@code null} if unset.
     *
     * @return the static card identifier or {@code null}
     */
    public String cardId() {
        return cardId;
    }

    /**
     * Sets the static card identifier associated with this action definition.
     *
     * @param cardId the static card ID, must not be null
     * @return this builder
     * @throws NullPointerException if {@code cardId} is null
     */
    public GameActionDefinitionBuilder cardId(String cardId) {
        this.cardId = Objects.requireNonNull(cardId, "Card ID is null");
        return this;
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
     * Configures the action type as {@link GameActionType#ACTION} backed by an ongoing
     * {@link ActionDefinition}.
     *
     * @param definition the ongoing minion action definition, must not be null
     * @return this builder
     * @throws NullPointerException if {@code definition} is null
     */
    public GameActionDefinitionBuilder action(ActionDefinition definition) {
        this.actionDefinition = Objects.requireNonNull(definition, "ActionDefinition is null");
        this.actionDefinitionBuilder = null;
        this.referendumDefinition = null;
        this.referendumDefinitionBuilder = null;
        this.actionEffectDefinition = null;
        this.actionEffectDefinitionBuilder = null;
        this.combatEffectDefinition = null;
        this.combatEffectDefinitionBuilder = null;
        return type(GameActionType.ACTION);
    }

    /**
     * Configures the action type as {@link GameActionType#ACTION} backed by a composed
     * {@link ActionDefinition.Builder}, defaulting any unset definition ID to this game action ID.
     *
     * @param builder the ongoing minion action definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public GameActionDefinitionBuilder action(ActionDefinition.Builder builder) {
        this.actionDefinitionBuilder = Objects.requireNonNull(builder, "ActionDefinition builder is null");
        this.actionDefinition = null;
        this.referendumDefinition = null;
        this.referendumDefinitionBuilder = null;
        this.actionEffectDefinition = null;
        this.actionEffectDefinitionBuilder = null;
        this.combatEffectDefinition = null;
        this.combatEffectDefinitionBuilder = null;
        return type(GameActionType.ACTION);
    }

    /**
     * Configures the action type as an undirected political {@link GameActionType#ACTION}
     * backed by a default empty {@link ReferendumDefinition} (using this game action ID).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder political() {
        return political(ReferendumDefinition.builder());
    }

    /**
     * Configures the action type as an undirected political {@link GameActionType#ACTION}
     * backed by a pre-built {@link ReferendumDefinition}.
     *
     * @param definition the static referendum definition, must not be null
     * @return this builder
     * @throws NullPointerException if {@code definition} is null
     */
    public GameActionDefinitionBuilder political(ReferendumDefinition definition) {
        this.referendumDefinition = Objects.requireNonNull(definition, "ReferendumDefinition is null");
        this.referendumDefinitionBuilder = null;
        return configurePoliticalActionDefinition();
    }

    /**
     * Configures the action type as an undirected political {@link GameActionType#ACTION}
     * backed by a composed {@link ReferendumDefinition.Builder}, defaulting any unset ID
     * to this game action ID.
     *
     * @param builder the referendum definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public GameActionDefinitionBuilder political(ReferendumDefinition.Builder builder) {
        this.referendumDefinitionBuilder = Objects.requireNonNull(builder, "ReferendumDefinition builder is null");
        this.referendumDefinition = null;
        return configurePoliticalActionDefinition();
    }

    private GameActionDefinitionBuilder configurePoliticalActionDefinition() {
        this.actionEffectDefinition = null;
        this.actionEffectDefinitionBuilder = null;
        if (this.actionDefinition == null) {
            if (this.actionDefinitionBuilder == null) {
                this.actionDefinitionBuilder = ActionDefinition.builder();
            }
            this.actionDefinitionBuilder.political();
        }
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
     * Configures the action type as {@link GameActionType#MODIFIER} backed by an
     * {@link ActionEffectDefinition}.
     *
     * @param definition the modifier action effect definition, must not be null
     * @return this builder
     * @throws NullPointerException     if {@code definition} is null
     * @throws IllegalArgumentException if {@code definition.effectKind()} is not {@link GameActionType#MODIFIER}
     */
    public GameActionDefinitionBuilder modifier(ActionEffectDefinition definition) {
        Objects.requireNonNull(definition, "ActionEffectDefinition is null");
        if (definition.effectKind() != GameActionType.MODIFIER) {
            throw new IllegalArgumentException(
                    "Expected MODIFIER ActionEffectDefinition, got: " + definition.effectKind());
        }
        this.actionEffectDefinition = definition;
        this.actionEffectDefinitionBuilder = null;
        this.actionDefinition = null;
        this.actionDefinitionBuilder = null;
        this.combatEffectDefinition = null;
        this.combatEffectDefinitionBuilder = null;
        return type(GameActionType.MODIFIER);
    }

    /**
     * Configures the action type as {@link GameActionType#MODIFIER} backed by a composed
     * {@link ActionEffectDefinition.Builder}, defaulting any unset definition ID to this game action ID.
     *
     * @param builder the modifier effect definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public GameActionDefinitionBuilder modifier(ActionEffectDefinition.Builder builder) {
        Objects.requireNonNull(builder, "ActionEffectDefinition builder is null");
        builder.modifier();
        this.actionEffectDefinitionBuilder = builder;
        this.actionEffectDefinition = null;
        this.actionDefinition = null;
        this.actionDefinitionBuilder = null;
        this.combatEffectDefinition = null;
        this.combatEffectDefinitionBuilder = null;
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
     * Configures the action type as {@link GameActionType#REACTION} backed by an
     * {@link ActionEffectDefinition}.
     *
     * @param definition the reaction action effect definition, must not be null
     * @return this builder
     * @throws NullPointerException     if {@code definition} is null
     * @throws IllegalArgumentException if {@code definition.effectKind()} is not {@link GameActionType#REACTION}
     */
    public GameActionDefinitionBuilder reaction(ActionEffectDefinition definition) {
        Objects.requireNonNull(definition, "ActionEffectDefinition is null");
        if (definition.effectKind() != GameActionType.REACTION) {
            throw new IllegalArgumentException(
                    "Expected REACTION ActionEffectDefinition, got: " + definition.effectKind());
        }
        this.actionEffectDefinition = definition;
        this.actionEffectDefinitionBuilder = null;
        this.actionDefinition = null;
        this.actionDefinitionBuilder = null;
        this.combatEffectDefinition = null;
        this.combatEffectDefinitionBuilder = null;
        return type(GameActionType.REACTION);
    }

    /**
     * Configures the action type as {@link GameActionType#REACTION} backed by a composed
     * {@link ActionEffectDefinition.Builder}, defaulting any unset definition ID to this game action ID.
     *
     * @param builder the reaction effect definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public GameActionDefinitionBuilder reaction(ActionEffectDefinition.Builder builder) {
        Objects.requireNonNull(builder, "ActionEffectDefinition builder is null");
        builder.reaction();
        this.actionEffectDefinitionBuilder = builder;
        this.actionEffectDefinition = null;
        this.actionDefinition = null;
        this.actionDefinitionBuilder = null;
        this.combatEffectDefinition = null;
        this.combatEffectDefinitionBuilder = null;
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
     * Marks a {@link GameActionType#COMBAT} definition as playable by a ready
     * vampire not currently involved in the active combat (e.g. {@code Touch of Valeren [FOR]}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder nonCombatant() {
        this.nonCombatant = true;
        return this;
    }

    /**
     * Configures the action type as {@link GameActionType#COMBAT} backed by a pre-built
     * {@link CombatEffectDefinition}.
     *
     * @param definition the combat effect definition, must not be null
     * @return this builder
     * @throws NullPointerException if {@code definition} is null
     */
    public GameActionDefinitionBuilder combat(CombatEffectDefinition definition) {
        this.combatEffectDefinition = Objects.requireNonNull(definition, "CombatEffectDefinition is null");
        this.combatEffectDefinitionBuilder = null;
        this.actionDefinition = null;
        this.actionDefinitionBuilder = null;
        this.referendumDefinition = null;
        this.referendumDefinitionBuilder = null;
        this.actionEffectDefinition = null;
        this.actionEffectDefinitionBuilder = null;
        return type(GameActionType.COMBAT);
    }

    /**
     * Configures the action type as {@link GameActionType#COMBAT} backed by a composed
     * {@link CombatEffectDefinition.Builder}, defaulting any unset definition ID to this game action ID.
     *
     * @param builder the combat effect definition builder, must not be null
     * @return this builder
     * @throws NullPointerException if {@code builder} is null
     */
    public GameActionDefinitionBuilder combat(CombatEffectDefinition.Builder builder) {
        this.combatEffectDefinitionBuilder = Objects.requireNonNull(builder, "CombatEffectDefinition builder is null");
        this.combatEffectDefinition = null;
        this.actionDefinition = null;
        this.actionDefinitionBuilder = null;
        this.referendumDefinition = null;
        this.referendumDefinitionBuilder = null;
        this.actionEffectDefinition = null;
        this.actionEffectDefinitionBuilder = null;
        return type(GameActionType.COMBAT);
    }

    /**
     * Configures the action type as a normal turn-phase
     * {@link GameActionType#MASTER},
     * enforcing master phase, active player, and remaining master phase action
     * usability.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder master() {
        this.outOfTurn = false;
        return type(GameActionType.MASTER);
    }

    /**
     * Configures the action type as an out-of-turn {@link GameActionType#MASTER},
     * enforcing non-active player, cancel/reaction priority, and remaining master
     * phase action usability.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder masterOutOfTurn() {
        this.outOfTurn = true;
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
     * Configures how this action participates in automatic draw-to-hand-size
     * resolution.
     *
     * @param drawRole the draw action role, must not be null
     * @return this builder
     * @throws NullPointerException if {@code drawRole} is null
     */
    public GameActionDefinitionBuilder drawRole(DrawActionRole drawRole) {
        this.drawRole = Objects.requireNonNull(drawRole, "DrawActionRole is null");
        return this;
    }

    /**
     * Configures this action as a {@link DrawActionRole#STANDARD} draw action.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder standardDraw() {
        return drawRole(DrawActionRole.STANDARD);
    }

    /**
     * Configures this action as a {@link DrawActionRole#REPLACEMENT} draw action
     * that overrides standard drawing while usable.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder replacementDraw() {
        return drawRole(DrawActionRole.REPLACEMENT);
    }

    /**
     * Configures a turn {@link Phase} until which replacing this card from hand is delayed.
     *
     * @param phase the phase at which replacement resumes (e.g. {@link Phase#UNLOCK}), must not be null
     * @return this builder
     * @throws NullPointerException if {@code phase} is null
     */
    public GameActionDefinitionBuilder delayedReplacementUntil(Phase phase) {
        this.delayedReplacementUntil = Objects.requireNonNull(phase, "Phase is null");
        return this;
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
     * @param validator    the validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argumentValidator(String argumentName, Predicate<String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.validator(argumentName, validator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name and action-aware validator to the
     * action.
     *
     * @param argumentName the argument name
     * @param validator    the action-aware validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argumentValidator(String argumentName,
            BiPredicate<GameActionView, String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.validator(argumentName, validator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name, evaluator, and validator to the
     * action.
     *
     * @param argumentName the argument name
     * @param evaluator    the evaluation handler
     * @param validator    the validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argument(String argumentName, Consumer<GameActionView> evaluator,
            Predicate<String> validator) {
        if (argumentName != null) {
            this.arguments.add(GameActionArgument.of(argumentName, evaluator, validator));
        }
        return this;
    }

    /**
     * Appends an argument definition with name, evaluator, and action-aware
     * validator to the action.
     *
     * @param argumentName the argument name
     * @param evaluator    the evaluation handler
     * @param validator    the action-aware validation predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder argument(String argumentName, Consumer<GameActionView> evaluator,
            BiPredicate<GameActionView, String> validator) {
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
     * Configures or combines the assignment eligibility predicate checking whether
     * this action can be assigned to a subject view.
     *
     * @param assignability the predicate checking assignment eligibility, must not
     *                      be null
     * @return this builder
     */
    public GameActionDefinitionBuilder assignable(BiPredicate<Game, View> assignability) {
        Objects.requireNonNull(assignability, "Assignability is null");
        this.assignability = this.assignability == null
                ? assignability
                : this.assignability.and(assignability);
        return this;
    }

    /**
     * Configures or combines the assignment eligibility predicate based solely on
     * the subject view.
     *
     * @param assignability the predicate checking subject eligibility, must not be
     *                      null
     * @return this builder
     */
    public GameActionDefinitionBuilder assignable(Predicate<View> assignability) {
        Objects.requireNonNull(assignability, "Assignability is null");
        return assignable((game, subject) -> assignability.test(subject));
    }

    /**
     * Configures or combines the usability predicate checking whether this action
     * can
     * be used in the current game state.
     *
     * @param usability the predicate checking current usability, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder usable(BiPredicate<Game, View> usability) {
        Objects.requireNonNull(usability, "Usability is null");
        this.usability = this.usability == null
                ? usability
                : this.usability.and(usability);
        return this;
    }

    /**
     * Configures or combines a provider-aware usability predicate checking whether this action
     * can be used for a specific {@code (game, provider, subject)} tuple in the current game state.
     *
     * @param usability the provider-aware usability predicate, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder usable(ProviderPredicate usability) {
        Objects.requireNonNull(usability, "Usability is null");
        ProviderPredicate existing = this.providerUsability;
        this.providerUsability = existing == null
                ? usability
                : (game, provider, subject) -> existing.test(game, provider, subject)
                        && usability.test(game, provider, subject);
        return this;
    }

    /**
     * Marks this game action as unconditionally mandatory whenever it is usable.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder mandatory() {
        return mandatory(true);
    }

    /**
     * Configures whether this game action is unconditionally mandatory whenever it is usable.
     *
     * @param mandatory {@code true} if mandatory whenever usable
     * @return this builder
     */
    public GameActionDefinitionBuilder mandatory(boolean mandatory) {
        this.mandatoryPredicate = mandatory ? (game, subject) -> true : (game, subject) -> false;
        return this;
    }

    /**
     * Configures or combines the condition under which this usable action is mandatory
     * in the current game state.
     *
     * @param predicate predicate receiving the game and subject view, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder mandatory(BiPredicate<Game, View> predicate) {
        Objects.requireNonNull(predicate, "Mandatory predicate is null");
        this.mandatoryPredicate = this.mandatoryPredicate == null
                ? predicate
                : this.mandatoryPredicate.and(predicate);
        return this;
    }

    /**
     * Configures or combines the subject-only condition under which this usable action is mandatory.
     *
     * @param predicate predicate testing the subject view, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder mandatory(Predicate<View> predicate) {
        Objects.requireNonNull(predicate, "Mandatory predicate is null");
        return mandatory((game, subject) -> predicate.test(subject));
    }

    /**
     * Configures or combines the usability predicate based solely on the subject
     * view.
     *
     * @param usability the predicate checking current subject usability, must not
     *                  be null
     * @return this builder
     */
    public GameActionDefinitionBuilder usable(Predicate<View> usability) {
        Objects.requireNonNull(usability, "Usability is null");
        return usable((game, subject) -> usability.test(subject));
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
     * Configures a dynamic variable (X) blood cost supplier for this game action.
     *
     * @param fn function returning the variable blood cost for an active {@link GameActionView}
     * @return this builder
     */
    public GameActionDefinitionBuilder variableBloodCost(ToIntBiFunction<Game, GameActionView> fn) {
        this.variableBloodCostFn = Objects.requireNonNull(fn, "variableBloodCost function is null");
        return this;
    }

    /**
     * Configures a dynamic variable (X) pool cost supplier for this game action.
     *
     * @param fn function returning the variable pool cost for an active {@link GameActionView}
     * @return this builder
     */
    public GameActionDefinitionBuilder variablePoolCost(ToIntBiFunction<Game, GameActionView> fn) {
        this.variablePoolCostFn = Objects.requireNonNull(fn, "variablePoolCost function is null");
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
     * Returns the {@link ActionDefinition} built during the most recent {@link #build()} call
     * when this builder configures a {@link GameActionType#ACTION}.
     *
     * @return optional built ongoing action definition
     */
    public Optional<ActionDefinition> definedActionDefinition() {
        return Optional.ofNullable(builtActionDefinition);
    }

    /**
     * Returns the {@link ReferendumDefinition} built during the most recent {@link #build()} call
     * when this builder configures a political {@link GameActionType#ACTION}.
     *
     * @return optional built referendum definition
     */
    public Optional<ReferendumDefinition> definedReferendumDefinition() {
        return Optional.ofNullable(builtReferendumDefinition);
    }

    /**
     * Returns the internal terms-gathering {@link GameActionDefinition} built during the most
     * recent {@link #build()} call when this builder configures a political {@link GameActionType#ACTION}.
     *
     * @return optional built terms-gathering game action definition
     */
    public Optional<GameActionDefinition> definedReferendumTermsGameActionDefinition() {
        return Optional.ofNullable(builtReferendumTermsGameActionDefinition);
    }

    /**
     * Returns the {@link ActionEffectDefinition} built during the most recent {@link #build()}
     * call when this builder configures a {@link GameActionType#MODIFIER} or
     * {@link GameActionType#REACTION}.
     *
     * @return optional built attached action effect definition
     */
    public Optional<ActionEffectDefinition> definedActionEffectDefinition() {
        return Optional.ofNullable(builtActionEffectDefinition);
    }

    /**
     * Returns the {@link CombatEffectDefinition} built during the most recent {@link #build()}
     * call when this builder configures a {@link GameActionType#COMBAT}.
     *
     * @return optional built combat effect definition
     */
    public Optional<CombatEffectDefinition> definedCombatEffectDefinition() {
        return Optional.ofNullable(builtCombatEffectDefinition);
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
        final Optional<String> actionCardId = Optional.ofNullable(this.cardId);
        final String actionName = this.name != null ? this.name : this.id;
        final GameActionType actionType = this.type;
        final DrawActionRole actionDrawRole = this.drawRole;
        final List<GameActionArgument> actionArgs = List.copyOf(this.arguments);
        final BiConsumer<Game, GameActionView> actionEvaluator = this.evaluator;

        final ReferendumDefinition resolvedRefDef;
        if (actionType == GameActionType.ACTION
                && (this.referendumDefinition != null || this.referendumDefinitionBuilder != null)) {
            if (this.referendumDefinition != null) {
                resolvedRefDef = this.referendumDefinition;
            } else {
                if (this.referendumDefinitionBuilder.id() == null) {
                    this.referendumDefinitionBuilder.id(actionId);
                }
                resolvedRefDef = this.referendumDefinitionBuilder.build();
            }
        } else {
            resolvedRefDef = null;
        }
        this.builtReferendumDefinition = resolvedRefDef;

        final GameActionDefinition resolvedTermsDef;
        if (resolvedRefDef != null) {
            resolvedTermsDef = GameActionDefinitionBuilder.create(resolvedRefDef.termsGameActionId())
                    .name(actionName + " (Terms)")
                    .type(GameActionType.REFERENDUM)
                    .arguments(resolvedRefDef.terms())
                    .evaluate((game, termsAction) -> ReferendumView.createFrom(game, termsAction, resolvedRefDef))
                    .build();
        } else {
            resolvedTermsDef = null;
        }
        this.builtReferendumTermsGameActionDefinition = resolvedTermsDef;

        final ActionDefinition resolvedActionDef;
        if (actionType == GameActionType.ACTION) {
            if (this.actionDefinition != null) {
                resolvedActionDef = this.actionDefinition;
            } else if (this.actionDefinitionBuilder != null) {
                if (this.actionDefinitionBuilder.id() == null) {
                    this.actionDefinitionBuilder.id(actionId);
                }
                if (resolvedRefDef != null) {
                    this.actionDefinitionBuilder.referendumDefinitionId(resolvedRefDef.id());
                }
                resolvedActionDef = this.actionDefinitionBuilder.build();
            } else {
                resolvedActionDef = ActionDefinition.builder(actionId).build();
            }
        } else {
            resolvedActionDef = null;
        }
        this.builtActionDefinition = resolvedActionDef;

        final ActionEffectDefinition resolvedEffectDef;
        if (actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION) {
            if (this.actionEffectDefinition != null) {
                if (this.actionEffectDefinition.effectKind() != actionType) {
                    throw new IllegalStateException(
                            "Expected " + actionType + " ActionEffectDefinition, got: "
                                    + this.actionEffectDefinition.effectKind());
                }
                resolvedEffectDef = this.actionEffectDefinition;
            } else if (this.actionEffectDefinitionBuilder != null) {
                if (this.actionEffectDefinitionBuilder.id() == null) {
                    this.actionEffectDefinitionBuilder.id(actionId);
                }
                this.actionEffectDefinitionBuilder.effectKind(actionType);
                resolvedEffectDef = this.actionEffectDefinitionBuilder.build();
            } else {
                resolvedEffectDef = ActionEffectDefinition.builder(actionId)
                        .effectKind(actionType)
                        .build();
            }
        } else {
            resolvedEffectDef = null;
        }
        this.builtActionEffectDefinition = resolvedEffectDef;

        final CombatEffectDefinition resolvedCombatEffectDef;
        if (actionType == GameActionType.COMBAT
                && (this.combatEffectDefinition != null || this.combatEffectDefinitionBuilder != null)) {
            if (this.combatEffectDefinition != null) {
                resolvedCombatEffectDef = this.combatEffectDefinition;
            } else {
                if (this.combatEffectDefinitionBuilder.id() == null) {
                    this.combatEffectDefinitionBuilder.id(actionId);
                }
                resolvedCombatEffectDef = this.combatEffectDefinitionBuilder.build();
            }
        } else {
            resolvedCombatEffectDef = null;
        }
        this.builtCombatEffectDefinition = resolvedCombatEffectDef;

        final boolean effectiveLimitedBleed = resolvedEffectDef != null && resolvedEffectDef.isLimitedBleed();
        final BiPredicate<Game, View> actionAssignability = this.assignability;
        final BiPredicate<Game, View> actionMandatory = this.mandatoryPredicate;
        final ProviderPredicate actionProviderUsability = this.providerUsability;
        final BiPredicate<Game, View> baselineUsability = buildBaselineUsability(
                actionType, this.outOfTurn, this.nonCombatant, actionId, actionCardId.orElse(null),
                effectiveLimitedBleed, resolvedEffectDef, resolvedCombatEffectDef);
        final BiPredicate<Game, View> actionUsability;
        if (baselineUsability != null && this.usability != null) {
            actionUsability = baselineUsability.and(this.usability);
        } else {
            actionUsability = baselineUsability != null ? baselineUsability : this.usability;
        }

        final Phase delayedReplacement = this.delayedReplacementUntil;
        final List<String> resolvedDisciplines = this.requiredDisciplines != null
                ? List.copyOf(this.requiredDisciplines)
                : CardRequirements.extractDisciplines(actionAssignability);
        final String resolvedDescription = (this.description != null && !this.description.isBlank())
                ? this.description
                : deriveDefaultDescription(actionType, resolvedActionDef, resolvedEffectDef, resolvedCombatEffectDef);

        return new GameActionDefinition() {
            @Override
            public String id() {
                return actionId;
            }

            @Override
            public Optional<String> cardId() {
                return actionCardId;
            }

            @Override
            public String name() {
                return actionName;
            }

            @Override
            public String description() {
                return resolvedDescription;
            }

            @Override
            public List<String> requiredDisciplines() {
                return resolvedDisciplines;
            }

            @Override
            public GameActionType type() {
                return actionType;
            }

            @Override
            public DrawActionRole drawRole() {
                return actionDrawRole;
            }

            @Override
            public Phase delayedReplacementUntil() {
                return delayedReplacement;
            }

            @Override
            public List<GameActionArgument> arguments() {
                return actionArgs;
            }

            @Override
            public boolean isAssignable(Game game, View subject) {
                return CardRequirements.evaluateWithPlayAsVampire(
                        game, subject, actionCardId.orElse(null),
                        () -> actionAssignability == null || actionAssignability.test(game, subject));
            }

            @Override
            public boolean isUsable(Game game, View subject) {
                if (actionType == GameActionType.ACTION
                        && resolvedActionDef != null
                        && resolvedActionDef.actionKind() == ActionKind.POLITICAL
                        && subject != null
                        && Boolean.parseBoolean(subject.get(Attributes.CANNOT_PERFORM_POLITICAL_ACTIONS))) {
                    return false;
                }
                if (actionUsability != null) {
                    return CardRequirements.evaluateWithPlayAsVampire(
                            game, subject, actionCardId.orElse(null),
                            () -> actionUsability.test(game, subject));
                }
                return true;
            }

            @Override
            public boolean isUsable(Game game, View provider, View subject) {
                if (!isUsable(game, subject)) {
                    return false;
                }
                return actionProviderUsability == null || actionProviderUsability.test(game, provider, subject);
            }

            @Override
            public boolean isMandatory(Game game, View subject) {
                return actionMandatory != null && actionMandatory.test(game, subject);
            }

            @Override
            public int variableBloodCost(Game game, GameActionView actionView) {
                return variableBloodCostFn != null ? Math.max(0, variableBloodCostFn.applyAsInt(game, actionView)) : 0;
            }

            @Override
            public int variablePoolCost(Game game, GameActionView actionView) {
                return variablePoolCostFn != null ? Math.max(0, variablePoolCostFn.applyAsInt(game, actionView)) : 0;
            }

            @Override
            public void evaluate(Game game, GameActionView actionView) {
                if (actionType == GameActionType.ACTION
                        && actionView.parent() == null
                        && actionView.optionalId(Attributes.ACTING_MINION).or(actionView::subjectId).isPresent()) {
                    ActionView.createFrom(game, actionView, resolvedActionDef);
                    return;
                }
                if ((actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION)
                        && actionView.parent() == null) {
                    Optional<ActionView> ongoingOpt = game.view().currentAction();
                    if (ongoingOpt.isPresent()) {
                        ActionView ongoing = ongoingOpt.get();
                        if (actionEvaluator != null) {
                            actionEvaluator.accept(game, actionView);
                        }
                        ActionEffectView effectView = ActionEffectView.createFrom(
                                game, ongoing, actionView, resolvedEffectDef);
                        ongoing.onEffectAttached(effectView);
                        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        return;
                    }
                }
                if (actionType == GameActionType.COMBAT && actionView.parent() == null) {
                    Optional<CombatView> combatOpt = game.view().currentCombat();
                    if (combatOpt.isPresent()) {
                        CombatView combat = combatOpt.get();
                        if (actionEvaluator != null) {
                            actionEvaluator.accept(game, actionView);
                        }
                        if (resolvedCombatEffectDef != null) {
                            CombatEffectView effectView = CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(resolvedCombatEffectDef.id())
                                    .duration(resolvedCombatEffectDef.duration())
                                    .usesRemaining(resolvedCombatEffectDef.initialUses())
                                    .index(combat.nextEffectSequence())
                                    .subjectId(actionView.subjectId().orElse(null))
                                    .sourceCardId(actionView.providerId().orElse(null))
                                    .cardId(actionCardId.orElse(null))
                                    .build();
                            combat.reconcile();
                            resolvedCombatEffectDef.onAttach(game, combat, effectView);
                        }
                        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        if (combat.isInteractiveImpulseStep(combat.step())
                                && Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())) {
                            combat.recordImpulsePlay(actionView.controllerId());
                        }
                        return;
                    }
                }
                if (actionEvaluator != null) {
                    actionEvaluator.accept(game, actionView);
                }
            }
        };
    }

    private static BiPredicate<Game, View> buildBaselineUsability(
            GameActionType actionType,
            boolean outOfTurn,
            boolean nonCombatant,
            String actionId,
            String cardId,
            boolean limitedBleed,
            ActionEffectDefinition effectDef,
            CombatEffectDefinition combatEffectDef) {
        return switch (actionType) {
            case MASTER -> outOfTurn
                    ? CardRequirements.allOf(
                            CardRequirements.not(CardRequirements.isActivePlayer()),
                            CardRequirements.hasPriority(),
                            CardRequirements.hasMasterAction())
                    : CardRequirements.allOf(
                            CardRequirements.inPhase(Phase.MASTER),
                            CardRequirements.isActivePlayer(),
                            CardRequirements.hasMasterAction(),
                            (game, subject) -> game != null
                                    && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                    && game.view().currentGameAction().isEmpty());
            case ACTION -> {
                String actionKey = cardId != null && !cardId.isBlank() ? cardId : actionId;
                yield CardRequirements.allOf(
                        CardRequirements.inPhase(Phase.MINION),
                        CardRequirements.inWindow(GameWindow.MINION_PHASE_ACTION),
                        CardRequirements.isActivePlayer(),
                        CardRequirements.not(CardRequirements.hasActiveAction()),
                        CardRequirements.not(CardRequirements.hasActiveCombat()),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty(),
                        (game, subject) -> !isActionProhibitedThisTurn(subject, actionKey));
            }
            case MODIFIER -> {
                boolean nonActing = effectDef != null && effectDef.isUsableByNonActingMinion();
                boolean postAction = effectDef != null && effectDef.isUsablePostAction();
                boolean postBlock = effectDef != null && effectDef.isUsableAfterBlocking();
                BiPredicate<Game, View> base = CardRequirements.allOf(
                        CardRequirements.hasActiveAction(),
                        postAction
                                ? CardRequirements.inActionState(ActionState.POST_ACTION)
                                : (postBlock
                                        ? CardRequirements.inActionState(ActionState.POST_BLOCK)
                                        : CardRequirements.inActionState(
                                                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.MODIFY_ACTION,
                                                ActionState.SELECT_BLOCKERS,
                                                ActionState.BLOCK_ATTEMPT,
                                                ActionState.BLOCKS_DECLINED,
                                                ActionState.REFERENDUM)),
                        CardRequirements.hasImpulse(),
                        CardRequirements.isActingPlayer(),
                        nonActing
                                ? CardRequirements.not(CardRequirements.isActingMinion())
                                : CardRequirements.isActingMinion());
                if (cardId != null && !cardId.isBlank()) {
                    base = base.and(CardRequirements.notPlayedModifierInAction(cardId));
                }
                if (limitedBleed) {
                    base = base.and(CardRequirements.notPlayedLimitedBleedModifier());
                }
                yield base;
            }
            case REACTION -> {
                boolean postBlock = effectDef != null && effectDef.isUsableAfterBlocking();
                BiPredicate<Game, View> base = postBlock
                        ? CardRequirements.allOf(
                                CardRequirements.hasActiveAction(),
                                CardRequirements.inActionState(ActionState.POST_BLOCK),
                                CardRequirements.hasImpulse(),
                                CardRequirements.isBlockingMinion(),
                                CardRequirements.not(CardRequirements.isActingPlayer()))
                        : CardRequirements.allOf(
                                CardRequirements.hasActiveAction(),
                                CardRequirements.inActionState(
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED,
                                        ActionState.REFERENDUM),
                                CardRequirements.hasImpulse(),
                                CardRequirements.not(CardRequirements.isActingMinion()),
                                CardRequirements.not(CardRequirements.isActingPlayer()));
                yield cardId != null && !cardId.isBlank()
                        ? base.and(CardRequirements.notPlayedReactionInAction(cardId))
                        : base;
            }
            case COMBAT -> {
                BiPredicate<Game, View> base = CardRequirements.allOf(
                        CardRequirements.hasActiveCombat(),
                        (game, subject) -> game != null && game.view().currentWindow().isCombatWindow(),
                        nonCombatant
                                ? CardRequirements.not(CardRequirements.isCombatant())
                                : CardRequirements.isCombatant(),
                        CardRequirements.isReady(),
                        CardRequirements.hasCombatImpulse());
                if (combatEffectDef != null && !combatEffectDef.usableSteps().isEmpty()) {
                    base = base.and(CardRequirements.inCombatStep(
                            combatEffectDef.usableSteps().toArray(CombatStep[]::new)));
                }
                yield base;
            }
            default -> null;
        };
    }

    private static boolean isActionProhibitedThisTurn(View subject, String actionKey) {
        if (subject == null || actionKey == null || actionKey.isBlank()) {
            return false;
        }
        String raw = subject.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            if (actionKey.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sets a human-readable summary describing what this game action does.
     *
     * @param description human-readable description, may be {@code null}
     * @return this builder
     */
    public GameActionDefinitionBuilder description(String description) {
        this.description = description;
        return this;
    }

    /**
     * Explicitly sets the required discipline codes for this mode (e.g. {@code ["ani"]} or {@code ["DOM"]}).
     *
     * @param disciplines discipline codes, may be {@code null}
     * @return this builder
     */
    public GameActionDefinitionBuilder disciplines(List<String> disciplines) {
        this.requiredDisciplines = disciplines != null ? List.copyOf(disciplines) : null;
        return this;
    }

    private static String deriveDefaultDescription(
            GameActionType actionType,
            ActionDefinition actionDef,
            ActionEffectDefinition effectDef,
            CombatEffectDefinition combatEffectDef) {
        if (combatEffectDef != null) {
            List<String> parts = new ArrayList<>();
            combatEffectDef.strikeDefinition().ifPresent(strike -> {
                String strikeDesc = switch (strike.kind()) {
                    case DODGE -> "Dodge";
                    case HAND_STRIKE -> "Hand strike";
                    case WEAPON_STRIKE -> "Weapon strike";
                    default -> "Strike";
                };
                if (strike.firstStrike()) {
                    strikeDesc += " (first strike)";
                }
                parts.add(strikeDesc);
            });
            if (!combatEffectDef.maneuverGrants().isEmpty()) {
                parts.add("Maneuver");
            }
            if (!combatEffectDef.pressGrants().isEmpty()) {
                parts.add("Press");
            }
            if (!combatEffectDef.preventionSpecs().isEmpty()) {
                parts.add("Prevent damage");
            }
            if (parts.isEmpty() && combatEffectDef.usableSteps().contains(CombatStep.GAIN_ADDITIONAL_STRIKE)) {
                parts.add("Additional strike");
            }
            return parts.isEmpty() ? "Combat effect" : String.join(", ", parts);
        }
        if (effectDef != null) {
            List<String> parts = new ArrayList<>();
            for (AttributeEffect ae : effectDef.attributeEffects()) {
                var altered = ae.alter(net.vekn.vtes.views.Value.of("0", "0"));
                List<String> descs = altered.description();
                if (descs.size() > 1) {
                    parts.addAll(descs.subList(1, descs.size()));
                } else if (ae.attribute() != null) {
                    parts.add(ae.attribute());
                }
            }
            if (!parts.isEmpty()) {
                return String.join(", ", parts);
            }
            return actionType == GameActionType.REACTION ? "Reaction" : "Action modifier";
        }
        if (actionDef != null) {
            String base = switch (actionDef.actionKind()) {
                case BLEED -> "Bleed";
                case HUNT -> "Hunt";
                case POLITICAL -> "Political action";
                case ENTER_COMBAT -> "Enter combat";
                case RESCUE -> "Rescue";
                case EQUIP -> "Equip";
                case EMPLOY -> "Employ retainer";
                case RECRUIT -> "Recruit ally";
                default -> actionDef.isDirected(null, null) ? "Directed action" : "Undirected action";
            };
            int stealth = actionDef.baseStealth();
            return stealth > 0 ? base + " (+" + stealth + " stealth)" : base;
        }
        return null;
    }
}
