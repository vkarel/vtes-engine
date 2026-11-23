package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

/**
 * Fluent builder for constructing immutable {@link GameActionDefinition}
 * instances.
 */
public class GameActionDefinitionBuilder {
    private String id;
    private String cardId;
    private String name;
    private GameActionType type = GameActionType.ACTION;
    private DrawActionRole drawRole = DrawActionRole.NONE;
    private ActionKind actionKind;
    private int baseStealth;
    private int baseBleed;
    private Boolean locksActingMinion;
    private boolean outOfTurn;
    private BiPredicate<Game, GameActionView> directedPredicate;
    private final List<GameActionArgument> arguments = new ArrayList<>();
    private BiConsumer<Game, GameActionView> evaluator = (game, actionView) -> {
    };
    private BiConsumer<Game, ActionView> actionResolver;
    private final List<AttributeEffect> actionAttributeEffects = new ArrayList<>();
    private final List<BlockRestrictionPredicate> blockRestrictions = new ArrayList<>();
    private final List<ActionResolutionEffect> resolutionEffects = new ArrayList<>();
    private boolean requiresBlockDeclaration;
    private boolean limitedBleed;
    private ActionEffectConsumer onAttachEffect;
    private BiPredicate<Game, View> assignability;
    private BiPredicate<Game, View> usability;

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
     * Sets the semantic {@link ActionKind} of this minion action.
     *
     * @param actionKind the action kind, must not be null
     * @return this builder
     * @throws NullPointerException if {@code actionKind} is null
     */
    public GameActionDefinitionBuilder actionKind(ActionKind actionKind) {
        this.actionKind = Objects.requireNonNull(actionKind, "ActionKind is null");
        return this;
    }

    /**
     * Configures this action as a {@link GameActionType#ACTION} of kind
     * {@link ActionKind#BLEED}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder bleed() {
        action();
        return actionKind(ActionKind.BLEED);
    }

    /**
     * Configures this action as a {@link GameActionType#ACTION} of kind
     * {@link ActionKind#BLEED}
     * with an innate {@code bleedBonus}.
     *
     * @param bleedBonus innate base bleed bonus granted by this action
     * @return this builder
     */
    public GameActionDefinitionBuilder bleed(int bleedBonus) {
        return bleed().baseBleed(bleedBonus);
    }

    /**
     * Configures this action as an undirected {@link GameActionType#ACTION} of kind
     * {@link ActionKind#HUNT} with innate {@code +1} stealth.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder hunt() {
        action();
        actionKind(ActionKind.HUNT);
        baseStealth(1);
        return directed(false);
    }

    /**
     * Configures this action as a {@link GameActionType#ACTION} of kind
     * {@link ActionKind#RESCUE}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder rescue() {
        action();
        return actionKind(ActionKind.RESCUE);
    }

    /**
     * Configures this action as a {@link GameActionType#ACTION} of kind
     * {@link ActionKind#DIABLERIE}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder diablerie() {
        action();
        return actionKind(ActionKind.DIABLERIE);
    }

    /**
     * Sets the innate base stealth granted by this action on declaration.
     *
     * @param baseStealth base stealth value
     * @return this builder
     */
    public GameActionDefinitionBuilder baseStealth(int baseStealth) {
        this.baseStealth = baseStealth;
        return this;
    }

    /**
     * Sets the innate base bleed bonus granted by this action on declaration.
     *
     * @param baseBleed base bleed bonus value
     * @return this builder
     */
    public GameActionDefinitionBuilder baseBleed(int baseBleed) {
        this.baseBleed = baseBleed;
        return this;
    }

    /**
     * Sets whether committing this action locks the acting minion.
     *
     * @param locksActingMinion {@code true} to lock the acting minion on
     *                          declaration
     * @return this builder
     */
    public GameActionDefinitionBuilder locksActingMinion(boolean locksActingMinion) {
        this.locksActingMinion = locksActingMinion;
        return this;
    }

    /**
     * Configures a fixed directedness flag for this action.
     *
     * @param directed {@code true} if the action is always directed; {@code false}
     *                 if undirected
     * @return this builder
     */
    public GameActionDefinitionBuilder directed(boolean directed) {
        this.directedPredicate = (game, actionView) -> directed;
        return this;
    }

    /**
     * Configures a dynamic predicate computing whether an invocation of this action
     * is directed.
     *
     * @param directedPredicate predicate evaluating directedness, must not be null
     * @return this builder
     * @throws NullPointerException if {@code directedPredicate} is null
     */
    public GameActionDefinitionBuilder directed(BiPredicate<Game, GameActionView> directedPredicate) {
        this.directedPredicate = Objects.requireNonNull(directedPredicate, "DirectedPredicate is null");
        return this;
    }

    /**
     * Sets the resolution handler executed only when this minion action resolves as
     * {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
     *
     * @param actionResolver the resolution consumer, must not be null
     * @return this builder
     * @throws NullPointerException if {@code actionResolver} is null
     */
    public GameActionDefinitionBuilder resolveAction(BiConsumer<Game, ActionView> actionResolver) {
        this.actionResolver = Objects.requireNonNull(actionResolver, "ActionResolver is null");
        return this;
    }

    /**
     * Sets the resolution handler operating directly on the ongoing
     * {@link ActionView} when
     * the action resolves as {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
     *
     * @param actionResolver the resolution consumer, must not be null
     * @return this builder
     * @throws NullPointerException if {@code actionResolver} is null
     */
    public GameActionDefinitionBuilder resolveAction(Consumer<ActionView> actionResolver) {
        Objects.requireNonNull(actionResolver, "ActionResolver is null");
        this.actionResolver = (game, action) -> actionResolver.accept(action);
        return this;
    }

    /**
     * Appends an action-level {@link AttributeEffect} contributed when this
     * modifier or reaction
     * attaches to an active {@link ActionView}.
     *
     * @param effect the attribute effect to add, must not be null
     * @return this builder
     * @throws NullPointerException if {@code effect} is null
     */
    public GameActionDefinitionBuilder actionAttributeEffect(AttributeEffect effect) {
        this.actionAttributeEffects.add(Objects.requireNonNull(effect, "AttributeEffect is null"));
        return this;
    }

    /**
     * Appends multiple action-level {@link AttributeEffect}s contributed when this
     * modifier or
     * reaction attaches to an active {@link ActionView}.
     *
     * @param effects list of attribute effects to add, must not be null
     * @return this builder
     * @throws NullPointerException if {@code effects} or any element is null
     */
    public GameActionDefinitionBuilder actionAttributeEffects(List<AttributeEffect> effects) {
        Objects.requireNonNull(effects, "Effects list is null");
        for (AttributeEffect effect : effects) {
            actionAttributeEffect(effect);
        }
        return this;
    }

    /**
     * Appends an unconditional integer delta attribute effect applied to the active
     * {@link ActionView}.
     *
     * @param attribute   the target action attribute name, must not be null
     * @param delta       the integer delta to add
     * @param description explanatory description
     * @return this builder
     */
    public GameActionDefinitionBuilder actionDelta(String attribute, int delta, String description) {
        return actionAttributeEffect(NumericAttributeEffect.delta(attribute, delta, description));
    }

    /**
     * Appends a context-conditional integer delta attribute effect applied
     * dynamically to the active
     * {@link ActionView}.
     *
     * @param attribute   the target action attribute name, must not be null
     * @param delta       the integer delta to add
     * @param description explanatory description
     * @param condition   live action-context condition predicate
     * @return this builder
     */
    public GameActionDefinitionBuilder conditionalActionDelta(
            String attribute,
            int delta,
            String description,
            ActionContextCondition condition) {
        return actionAttributeEffect(
                ConditionalActionAttributeEffect.delta(attribute, delta, description, condition));
    }

    /**
     * Appends a {@link BlockRestrictionPredicate} preventing matching minions from
     * blocking the
     * host action (or forcing them to cease blocking if already declared).
     *
     * @param predicate the block restriction predicate, must not be null
     * @return this builder
     * @throws NullPointerException if {@code predicate} is null
     */
    public GameActionDefinitionBuilder forbidsBlock(BlockRestrictionPredicate predicate) {
        this.blockRestrictions.add(Objects.requireNonNull(predicate, "BlockRestrictionPredicate is null"));
        return this;
    }

    /**
     * Appends a deferred {@link ActionResolutionEffect} executed during action
     * resolution.
     *
     * @param resolutionEffect the resolution effect to add, must not be null
     * @return this builder
     * @throws NullPointerException if {@code resolutionEffect} is null
     */
    public GameActionDefinitionBuilder resolutionEffect(ActionResolutionEffect resolutionEffect) {
        this.resolutionEffects.add(Objects.requireNonNull(resolutionEffect, "ActionResolutionEffect is null"));
        return this;
    }

    /**
     * Appends a deferred effect executed only when the action succeeds
     * ({@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}).
     *
     * @param effect the effect consumer, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder onActionSuccess(ActionEffectConsumer effect) {
        return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_SUCCESS, effect));
    }

    /**
     * Appends a deferred effect executed whenever the action fails
     * ({@link net.vekn.vtes.enums.ActionOutcome#BLOCKED} or
     * {@link net.vekn.vtes.enums.ActionOutcome#FAILED}).
     *
     * @param effect the effect consumer, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder onActionFailure(ActionEffectConsumer effect) {
        return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_FAILURE, effect));
    }

    /**
     * Appends a deferred effect executed only when the action is blocked
     * ({@link net.vekn.vtes.enums.ActionOutcome#BLOCKED}).
     *
     * @param effect the effect consumer, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder onActionBlocked(ActionEffectConsumer effect) {
        return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_BLOCKED, effect));
    }

    /**
     * Appends a deferred effect executed only when the action fails without being
     * blocked
     * ({@link net.vekn.vtes.enums.ActionOutcome#FAILED}).
     *
     * @param effect the effect consumer, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder onActionFailedUnblocked(ActionEffectConsumer effect) {
        return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_FAILED_UNBLOCKED, effect));
    }

    /**
     * Appends a deferred effect executed regardless of action resolution outcome
     * ({@link ActionResolutionTiming#ALWAYS}).
     *
     * @param effect the effect consumer, must not be null
     * @return this builder
     */
    public GameActionDefinitionBuilder onActionResolution(ActionEffectConsumer effect) {
        return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS, effect));
    }

    /**
     * Marks this reaction as requiring its subject minion to declare a block upon
     * attaching.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder requiresBlock() {
        return requiresBlock(true);
    }

    /**
     * Configures whether attaching this reaction requires declaring its subject
     * minion as a blocker.
     *
     * @param requiresBlock {@code true} to require declaring a block on attach
     * @return this builder
     */
    public GameActionDefinitionBuilder requiresBlock(boolean requiresBlock) {
        this.requiresBlockDeclaration = requiresBlock;
        return this;
    }

    /**
     * Marks this modifier as a {@code (limited)} bleed-increasing card (at most one
     * such modifier
     * may be played during a single action).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder limitedBleed() {
        return limitedBleed(true);
    }

    /**
     * Configures whether this modifier is a {@code (limited)} bleed-increasing
     * card.
     *
     * @param limitedBleed {@code true} if limited to one bleed-increasing modifier
     *                     per action
     * @return this builder
     */
    public GameActionDefinitionBuilder limitedBleed(boolean limitedBleed) {
        this.limitedBleed = limitedBleed;
        return this;
    }

    /**
     * Configures an immediate callback invoked when an {@link ActionEffectView}
     * backed by this
     * definition attaches to an active {@link ActionView}.
     *
     * @param onAttachEffect the attach callback consumer, must not be null
     * @return this builder
     * @throws NullPointerException if {@code onAttachEffect} is null
     */
    public GameActionDefinitionBuilder onAttach(ActionEffectConsumer onAttachEffect) {
        this.onAttachEffect = Objects.requireNonNull(onAttachEffect, "OnAttachEffect is null");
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
        final Optional<String> actionCardId = Optional.ofNullable(this.cardId);
        final String actionName = this.name != null ? this.name : this.id;
        final GameActionType actionType = this.type;
        final DrawActionRole actionDrawRole = this.drawRole;
        final Optional<ActionKind> kind = Optional.ofNullable(this.actionKind);
        final int stealth = this.baseStealth;
        final int bleedBonus = this.baseBleed;
        final boolean locksActor = this.locksActingMinion != null
                ? this.locksActingMinion
                : actionType == GameActionType.ACTION;
        final BiPredicate<Game, GameActionView> actionDirected = this.directedPredicate;
        // final GameWindow actionWindow = this.window;
        final List<GameActionArgument> actionArgs = List.copyOf(this.arguments);
        final BiConsumer<Game, GameActionView> actionEvaluator = this.evaluator;
        final BiConsumer<Game, ActionView> resolver = this.actionResolver;
        final List<AttributeEffect> actionEffects = List.copyOf(this.actionAttributeEffects);
        final List<BlockRestrictionPredicate> blockRules = List.copyOf(this.blockRestrictions);
        final List<ActionResolutionEffect> resEffects = List.copyOf(this.resolutionEffects);
        final boolean forceBlock = this.requiresBlockDeclaration;
        final boolean isLimitedBleedMod = this.limitedBleed;
        final ActionEffectConsumer attachConsumer = this.onAttachEffect;
        final BiPredicate<Game, View> actionAssignability = this.assignability;
        final BiPredicate<Game, View> baselineUsability = buildBaselineUsability(
                actionType, this.outOfTurn, actionCardId.orElse(null), this.limitedBleed);
        final BiPredicate<Game, View> actionUsability;
        if (baselineUsability != null && this.usability != null) {
            actionUsability = baselineUsability.and(this.usability);
        } else {
            actionUsability = baselineUsability != null ? baselineUsability : this.usability;
        }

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
            public GameActionType type() {
                return actionType;
            }

            @Override
            public DrawActionRole drawRole() {
                return actionDrawRole;
            }

            @Override
            public Optional<ActionKind> actionKind() {
                return kind;
            }

            @Override
            public int baseStealth() {
                return stealth;
            }

            @Override
            public int baseBleed() {
                return bleedBonus;
            }

            @Override
            public boolean locksActingMinion() {
                return locksActor;
            }

            @Override
            public boolean isDirected(Game game, GameActionView actionView) {
                if (actionDirected != null) {
                    return actionDirected.test(game, actionView);
                }
                return GameActionDefinition.super.isDirected(game, actionView);
            }

            @Override
            public boolean hasActionResolver() {
                return resolver != null;
            }

            @Override
            public void resolveAction(Game game, ActionView action) {
                if (resolver != null) {
                    resolver.accept(game, action);
                }
            }

            @Override
            public List<AttributeEffect> actionAttributeEffects() {
                return actionEffects;
            }

            @Override
            public List<BlockRestrictionPredicate> blockRestrictions() {
                return blockRules;
            }

            @Override
            public List<ActionResolutionEffect> resolutionEffects() {
                return resEffects;
            }

            @Override
            public boolean requiresBlockDeclaration() {
                return forceBlock;
            }

            @Override
            public boolean isLimitedBleed() {
                return isLimitedBleedMod;
            }

            @Override
            public void onAttach(Game game, ActionView action, ActionEffectView effectView) {
                if (attachConsumer != null) {
                    attachConsumer.accept(game, action, effectView);
                }
            }

            @Override
            public List<GameActionArgument> arguments() {
                return actionArgs;
            }

            @Override
            public boolean isAssignable(Game game, View subject) {
                if (actionAssignability != null) {
                    return actionAssignability.test(game, subject);
                }
                return true;
            }

            @Override
            public boolean isUsable(Game game, View subject) {
                if (actionUsability != null) {
                    return actionUsability.test(game, subject);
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

    private static BiPredicate<Game, View> buildBaselineUsability(
            GameActionType actionType,
            boolean outOfTurn,
            String cardId,
            boolean limitedBleed) {
        return switch (actionType) {
            case MASTER -> outOfTurn
                    ? CardRequirements.allOf(
                            CardRequirements.not(CardRequirements.isActivePlayer()),
                            CardRequirements.hasPriority(),
                            CardRequirements.hasMasterAction())
                    : CardRequirements.allOf(
                            CardRequirements.inPhase(Phase.MASTER),
                            CardRequirements.isActivePlayer(),
                            CardRequirements.hasMasterAction());
            case MODIFIER -> {
                BiPredicate<Game, View> base = CardRequirements.allOf(
                        CardRequirements.hasActiveAction(),
                        CardRequirements.inActionState(
                                ActionState.SELECT_BLOCKERS,
                                ActionState.BLOCK_ATTEMPT,
                                ActionState.BLOCKS_DECLINED),
                        CardRequirements.hasImpulse(),
                        CardRequirements.isActingMinion());
                if (cardId != null && !cardId.isBlank()) {
                    base = base.and(CardRequirements.notPlayedModifierInAction(cardId));
                }
                if (limitedBleed) {
                    base = base.and(CardRequirements.notPlayedLimitedBleedModifier());
                }
                yield base;
            }
            case REACTION -> {
                BiPredicate<Game, View> base = CardRequirements.allOf(
                        CardRequirements.hasActiveAction(),
                        CardRequirements.inActionState(
                                ActionState.SELECT_BLOCKERS,
                                ActionState.BLOCK_ATTEMPT,
                                ActionState.BLOCKS_DECLINED),
                        CardRequirements.hasImpulse(),
                        CardRequirements.not(CardRequirements.isActingMinion()),
                        CardRequirements.isCurrentBlockingPlayer());
                yield cardId != null && !cardId.isBlank()
                        ? base.and(CardRequirements.notPlayedReactionInAction(cardId))
                        : base;
            }
            default -> null;
        };
    }
}
