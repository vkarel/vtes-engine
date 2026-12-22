package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.*;

/**
 * Fluent builder for constructing immutable {@link GameActionDefinition}
 * instances.
 */
public class GameActionDefinitionBuilder {
    private String id;
    private String cardId;
    private String name;
    private String description;
    private java.util.function.BiFunction<Game, View, String> descriptionFn;
    private List<String> requiredDisciplines;
    private GameActionType type = GameActionType.ACTION;
    private DrawActionRole drawRole = DrawActionRole.NONE;
    private boolean drawReplacementMandatory = true;
    private boolean drawReplacementSelfDeclinable;
    private Set<DrawCause> drawCauses = DrawCause.DEFAULT_REPLACEMENT_CAUSES;
    private boolean outOfTurn;
    private boolean outOfTurnAllowOwnTurn;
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
    private int bloodCostDelta;
    private boolean nonCombatant;
    private boolean allowTorporNonCombatant;
    private boolean cancelWindow;
    private boolean anyCancelSubject;
    private boolean endOfCombatReaction;
    private boolean beforeRangeCombatReaction;
    private boolean usableByLockedMinion;
    private boolean reflexAction;
    private boolean inPlayProvidedAbility;
    private boolean postActionUse;
    private boolean preStrikeResolutionUse;
    private boolean usableInPayCost;
    private boolean allowOutOfPlayProvider;
    private Phase delayedReplacementUntil;
    private boolean delayReplacementAfterAction;
    private boolean delayReplacementAfterCombat;
    private boolean delayReplacementUntilEndOfTurn;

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
     * Marks a {@link GameActionType#COMBAT} definition as playable by a non-combatant
     * vampire in either the ready region or torpor (e.g. {@code Martyr's Resilience}
     * per {@code [LSJ 20020416]}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder allowTorporNonCombatant() {
        this.nonCombatant = true;
        this.allowTorporNonCombatant = true;
        return this;
    }

    /**
     * Marks a {@link GameActionType#COMBAT}, {@link GameActionType#MODIFIER}, or
     * {@link GameActionType#REACTION} definition as playable specifically during
     * {@link GameWindow#CANCEL_WINDOW} when the controller holds cancel priority.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder cancelWindow() {
        this.cancelWindow = true;
        return this;
    }

    /**
     * Marks a {@link GameActionType#COMBAT} cancel-window definition as usable by any vampire
     * (including locked, in torpor, non-combatant, acting, or defending) rather than requiring a
     * ready combatant (e.g., {@code Bliss [dom][pre]} per {@code [LSJ 20020416]}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder anyCancelSubject() {
        this.cancelWindow = true;
        this.anyCancelSubject = true;
        return this;
    }

    /**
     * Marks a {@link GameActionType#REACTION} definition as playable specifically during
     * {@link CombatStep#END_OF_COMBAT} when the controller holds combat impulse (e.g.,
     * {@code Cardinal Sin: Insubordination}, {@code Fast Reaction}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder endOfCombat() {
        this.endOfCombatReaction = true;
        return this;
    }

    /**
     * Marks a {@link GameActionType#REACTION} definition as playable specifically during
     * round 1 {@link CombatStep#BEFORE_RANGE} when the controller holds combat impulse
     * (e.g., {@code Legacy of Power}, {@code Winged Second}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder beforeRangeCombat() {
        this.beforeRangeCombatReaction = true;
        return this;
    }

    /**
     * Marks a {@link GameActionType#REACTION} definition as playable by a locked minion without
     * requiring a wake effect (so discipline-restricted wakes like {@code Helena}'s {@code [aus]}
     * wake do not block it).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder usableByLockedMinion() {
        this.usableByLockedMinion = true;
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
        this.outOfTurnAllowOwnTurn = false;
        return type(GameActionType.MASTER);
    }

    /**
     * Configures the action type as an out-of-turn {@link GameActionType#MASTER},
     * enforcing non-active player, cancel/reaction/referendum priority, and remaining
     * master phase action usability.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder masterOutOfTurn() {
        this.outOfTurn = true;
        this.outOfTurnAllowOwnTurn = false;
        return type(GameActionType.MASTER);
    }

    /**
     * Configures the action type as an out-of-turn {@link GameActionType#MASTER} that
     * card text also allows playing during the controller's own turn (for example,
     * blood-hunt cancel masters playable during your minion phase).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder masterOutOfTurnPlayableOnOwnTurn() {
        this.outOfTurn = true;
        this.outOfTurnAllowOwnTurn = true;
        return type(GameActionType.MASTER);
    }

    /**
     * Marks this action as usable even on another Methuselah's turn (e.g., {@code The Ankou}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder allowOutOfTurn() {
        this.outOfTurn = true;
        this.outOfTurnAllowOwnTurn = true;
        return this;
    }

    /**
     * Marks this combat, modifier, or reaction action as a {@code Reflex} card playable
     * during {@link GameWindow#CANCEL_WINDOW} to cancel a specified card as it is played.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder reflex() {
        this.reflexAction = true;
        return cancelWindow();
    }

    /**
     * Marks this game action as an in-play provided ability (e.g., burning an attached
     * {@code Shadow Cast}, {@code Under My Skin}, or {@code Marked Path}) rather than playing a
     * card from hand, so hand-play once-per-action modifier gates do not block it.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder inPlayProvidedAbility() {
        this.inPlayProvidedAbility = true;
        return this;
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
     * Configures this action as a mandatory Layer 2a {@link DrawActionRole#DRAW_SOURCE} action
     * substituting the source of a single drawn card while preserving composite draw stacking
     * (e.g., armed {@code Agaitas} drawing from prey's library).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder drawSource() {
        this.drawRole = DrawActionRole.DRAW_SOURCE;
        this.drawReplacementMandatory = true;
        this.drawReplacementSelfDeclinable = false;
        return this;
    }

    /**
     * Configures this action as an optional Layer 2a {@link DrawActionRole#DRAW_SOURCE} action
     * substituting any library draw (including {@link DrawCause#DIRECT_LIBRARY_DRAW}), such as
     * {@code Black Market Cache} and {@code Shilmulo Tarot}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder optionalLibraryDrawSource() {
        this.drawRole = DrawActionRole.DRAW_SOURCE;
        this.drawReplacementMandatory = false;
        this.drawCauses = DrawCause.ALL_CAUSES;
        return this;
    }

    /**
     * Configures this action as a mandatory {@link DrawActionRole#REPLACEMENT} draw action
     * that overrides standard drawing while usable.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder replacementDraw() {
        return drawRole(DrawActionRole.REPLACEMENT);
    }

    /**
     * Configures this action as an optional {@link DrawActionRole#REPLACEMENT} draw action
     * for card-replacement draws (the player may choose it or standard library draw).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder optionalReplacementDraw() {
        this.drawRole = DrawActionRole.REPLACEMENT;
        this.drawReplacementMandatory = false;
        this.drawReplacementSelfDeclinable = false;
        return this;
    }

    /**
     * Configures this action as an optional {@link DrawActionRole#REPLACEMENT} draw action
     * whose own argument prompt allows declining (so it may open directly when it is the sole
     * optional replacement).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder optionalReplacementDrawSelfDeclinable() {
        this.drawRole = DrawActionRole.REPLACEMENT;
        this.drawReplacementMandatory = false;
        this.drawReplacementSelfDeclinable = true;
        return this;
    }

    /**
     * Configures this action as an optional {@link DrawActionRole#REPLACEMENT} draw action
     * intercepting all library draws (including {@link DrawCause#DIRECT_LIBRARY_DRAW}), such as
     * {@code Black Market Cache} and {@code Shilmulo Tarot}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder optionalLibraryDrawReplacement() {
        this.drawRole = DrawActionRole.REPLACEMENT;
        this.drawReplacementMandatory = false;
        this.drawCauses = DrawCause.ALL_CAUSES;
        return this;
    }

    /**
     * Sets whether a {@link DrawActionRole#REPLACEMENT} action is mandatory or optional.
     *
     * @param mandatory {@code true} if mandatory, {@code false} if optional
     * @return this builder
     */
    public GameActionDefinitionBuilder drawReplacementMandatory(boolean mandatory) {
        this.drawReplacementMandatory = mandatory;
        return this;
    }

    /**
     * Sets whether a single optional {@link DrawActionRole#REPLACEMENT} action handles declining
     * natively inside its own argument prompt.
     *
     * @param selfDeclinable {@code true} if self-declinable
     * @return this builder
     */
    public GameActionDefinitionBuilder drawReplacementSelfDeclinable(boolean selfDeclinable) {
        this.drawReplacementSelfDeclinable = selfDeclinable;
        return this;
    }

    /**
     * Configures the exact {@link DrawCause} values intercepted by this draw action.
     *
     * @param causes one or more draw causes, must not be null or empty
     * @return this builder
     * @throws NullPointerException     if {@code causes} or any element is null
     * @throws IllegalArgumentException if {@code causes} is empty
     */
    public GameActionDefinitionBuilder drawCauses(DrawCause... causes) {
        Objects.requireNonNull(causes, "DrawCauses is null");
        if (causes.length == 0) {
            throw new IllegalArgumentException("At least one DrawCause is required");
        }
        Set<DrawCause> set = java.util.EnumSet.noneOf(DrawCause.class);
        for (DrawCause c : causes) {
            set.add(Objects.requireNonNull(c, "DrawCause element is null"));
        }
        this.drawCauses = Set.copyOf(set);
        return this;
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
     * Marks this action so hand replacement is delayed until after the current action finishes.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder delayReplacementAfterAction() {
        this.delayReplacementAfterAction = true;
        return this;
    }

    /**
     * Marks this action so hand replacement is delayed until after the current combat finishes.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder delayReplacementAfterCombat() {
        this.delayReplacementAfterCombat = true;
        return this;
    }

    /**
     * Marks this action so hand replacement is delayed until after the current turn ends
     * (e.g., {@code Sonar}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder delayReplacementUntilEndOfTurn() {
        this.delayReplacementUntilEndOfTurn = true;
        return this;
    }

    /**
     * Marks this {@link GameActionType#USE} action as a post-action ability so the engine
     * opens {@link net.vekn.vtes.enums.ActionState#POST_ACTION} whenever it is usable.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder postActionUse() {
        this.postActionUse = true;
        return this;
    }

    /**
     * Marks this {@link GameActionType#USE} action as a pre-strike-resolution ability so combat
     * opens an impulse window after both strikes are chosen before strike resolution ({@code [RTR 19960112]}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder preStrikeResolutionUse() {
        this.preStrikeResolutionUse = true;
        return this;
    }

    /**
     * Marks this {@link GameActionType#USE} action as an explicit alternate-payment sub-action
     * eligible to open and be invoked during {@link GameWindow#PAY_COST}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder usableInPayCost() {
        this.usableInPayCost = true;
        return this;
    }

    /**
     * Allows this provided action to be assigned to eligible {@link net.vekn.vtes.enums.EntityType#PLAYER}
     * targets even when its provider entity is out of play (e.g. {@code Region.ASH_HEAP}) or
     * contested (e.g. {@code Qufur am-Heru}, {@code Porphyrion} {@code [LSJ 20080526]}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder allowOutOfPlayProvider() {
        this.allowOutOfPlayProvider = true;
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
     * Configures a signed blood cost delta intrinsic to this specific action mode
     * (e.g., {@code -1} for {@code Hay Ride [SAN]}).
     *
     * @param delta signed blood cost adjustment
     * @return this builder
     */
    public GameActionDefinitionBuilder bloodCostDelta(int delta) {
        this.bloodCostDelta = delta;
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
        final List<GameActionArgument> rawActionArgs = List.copyOf(this.arguments);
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
        final BiPredicate<Game, View> actionAssignability = this.assignability != null
                ? this.assignability
                : (actionType == GameActionType.MASTER ? CardRequirements.isPlayer() : null);
        final BiPredicate<Game, View> actionMandatory = this.mandatoryPredicate;
        final List<GameActionArgument> actionArgs = (resolvedActionDef != null
                && resolvedActionDef.actionKind() == ActionKind.ENTER_COMBAT)
                ? rawActionArgs.stream()
                .map(arg -> Attributes.TARGET_MINION.equals(arg.name())
                        ? wrapEnterCombatTargetForOath(arg)
                        : arg)
                .toList()
                : rawActionArgs;
        final ProviderPredicate baseProviderUsability = this.providerUsability;
        final ProviderPredicate actionProviderUsability = (resolvedActionDef != null
                && resolvedActionDef.actionKind() == ActionKind.ENTER_COMBAT)
                ? (game, provider, subject) -> (baseProviderUsability == null
                || baseProviderUsability.test(game, provider, subject))
                && (provider == null || subject == null
                || !CardRequirements.isMinion().test(game, provider)
                || net.vekn.vtes.cards.library.LibraryCardSupport.oathCountersFrom(subject, provider.id()) < 2)
                : baseProviderUsability;
        final boolean isReflexFlag = this.reflexAction;
        final boolean isInPlayProvidedFlag = this.inPlayProvidedAbility;
        final boolean endOfCombatFlag = this.endOfCombatReaction;
        final boolean beforeRangeCombatFlag = this.beforeRangeCombatReaction;
        final boolean usableByLockedFlag = this.usableByLockedMinion;
        final boolean isOutOfTurnFlag = this.outOfTurn;
        final List<String> resolvedDisciplines = this.requiredDisciplines != null
                ? List.copyOf(this.requiredDisciplines)
                : CardRequirements.extractDisciplines(actionAssignability);
        final boolean hasTargetCardArg = this.arguments.stream()
                .anyMatch(a -> Attributes.TARGET_CARD.equals(a.name()));
        final BiPredicate<Game, View> baselineUsability = buildBaselineUsability(
                actionType, this.outOfTurn, this.outOfTurnAllowOwnTurn, this.nonCombatant,
                this.allowTorporNonCombatant, this.cancelWindow,
                this.anyCancelSubject, endOfCombatFlag, beforeRangeCombatFlag, usableByLockedFlag,
                isReflexFlag, isInPlayProvidedFlag, actionId, actionCardId.orElse(null),
                effectiveLimitedBleed, resolvedActionDef, resolvedEffectDef, resolvedCombatEffectDef,
                resolvedDisciplines, hasTargetCardArg);
        final BiPredicate<Game, View> combinedUsability;
        if (baselineUsability != null && this.usability != null) {
            combinedUsability = baselineUsability.and(this.usability);
        } else {
            combinedUsability = baselineUsability != null ? baselineUsability : this.usability;
        }
        final BiPredicate<Game, View> actionUsability;
        if (CardRequirements.requiresChimerstry(resolvedDisciplines)) {
            BiPredicate<Game, View> draevenCheck = (game, subject) ->
                    !CardRequirements.isBlockedByDraevenChimerstryBan(game, resolvedDisciplines);
            actionUsability = combinedUsability != null ? draevenCheck.and(combinedUsability) : draevenCheck;
        } else {
            actionUsability = combinedUsability;
        }

        final Phase delayedReplacement = this.delayedReplacementUntil;
        final boolean delayAfterAction = this.delayReplacementAfterAction;
        final boolean delayAfterCombat = this.delayReplacementAfterCombat;
        final boolean delayUntilEndOfTurn = this.delayReplacementUntilEndOfTurn;
        final boolean postActionUseFlag = this.postActionUse;
        final boolean preStrikeResolutionUseFlag = this.preStrikeResolutionUse;
        final boolean usableInPayCostFlag = this.usableInPayCost;
        final boolean allowOutOfPlayProviderFlag = this.allowOutOfPlayProvider;
        final boolean replacementMandatory = this.drawReplacementMandatory;
        final boolean replacementSelfDeclinable = this.drawReplacementSelfDeclinable;
        final int resolvedBloodCostDelta = this.bloodCostDelta;
        final Set<DrawCause> actionDrawCauses = this.drawCauses;
        final boolean hasExplicitDescription = this.description != null && !this.description.isBlank();
        final java.util.function.BiFunction<Game, View, String> dynamicDescriptionFn = this.descriptionFn;
        final ClientLocalizedText resolvedLocalizedDescription = hasExplicitDescription
                ? ClientLocalizedText.of("actionDesc.byAction." + actionId, this.description)
                : deriveDefaultLocalizedDescription(
                actionType, resolvedActionDef, resolvedEffectDef);
        final String resolvedDescription = resolvedLocalizedDescription != null
                ? resolvedLocalizedDescription.fallback()
                : null;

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
            public Optional<CombatEffectDefinition> combatEffectDefinition() {
                return Optional.ofNullable(resolvedCombatEffectDef);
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
            public String description(Game game, View subject) {
                ClientLocalizedText loc = localizedDescription(game, subject);
                return loc != null ? loc.fallback() : null;
            }

            @Override
            public ClientLocalizedText localizedDescription(Game game, View subject) {
                if (dynamicDescriptionFn != null && game != null && subject != null) {
                    String dynamic = dynamicDescriptionFn.apply(game, subject);
                    if (dynamic != null && !dynamic.isBlank()) {
                        return ClientLocalizedText.literal(dynamic);
                    }
                }
                return resolvedLocalizedDescription;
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
            public boolean drawReplacementMandatory() {
                return replacementMandatory;
            }

            @Override
            public boolean drawReplacementSelfDeclinable() {
                return replacementSelfDeclinable;
            }

            @Override
            public Set<DrawCause> drawCauses() {
                return actionDrawCauses;
            }

            @Override
            public Phase delayedReplacementUntil() {
                return delayedReplacement;
            }

            @Override
            public boolean delayReplacementAfterAction() {
                return delayAfterAction;
            }

            @Override
            public boolean delayReplacementAfterCombat() {
                return delayAfterCombat;
            }

            @Override
            public boolean delayReplacementUntilEndOfTurn() {
                return delayUntilEndOfTurn;
            }

            @Override
            public boolean isOutOfTurn() {
                return isOutOfTurnFlag;
            }

            @Override
            public boolean isPostActionUse() {
                return postActionUseFlag;
            }

            @Override
            public boolean isPreStrikeResolutionUse() {
                return preStrikeResolutionUseFlag;
            }

            @Override
            public boolean isUsableInPayCost() {
                return usableInPayCostFlag;
            }

            @Override
            public boolean allowOutOfPlayProvider() {
                return allowOutOfPlayProviderFlag;
            }

            @Override
            public List<GameActionArgument> arguments() {
                return actionArgs;
            }

            @Override
            public boolean isAssignable(Game game, View subject) {
                return CardRequirements.evaluateWithPlayAsVampire(
                        game, subject, actionCardId.orElse(null), actionType,
                        () -> actionAssignability == null || actionAssignability.test(game, subject));
            }

            @Override
            public boolean isUsable(Game game, View subject) {
                if (subject != null && subject.isInPlay()
                        && net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject)) {
                    return false;
                }
                if (((actionType == GameActionType.REACTION
                        && isReactionCardPlay(game, actionCardId.orElse(null), actionType, isReflexFlag))
                        || (actionType == GameActionType.USE
                        && isReactionCardPlay(game, actionCardId.orElse(null), actionType, isReflexFlag)))
                        && subject != null
                        && (subject.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()
                        || subject.optionalCard()
                        .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_PLAY_REACTION_CARDS)))
                        .orElse(false))) {
                    return false;
                }
                if (actionType == GameActionType.ACTION
                        && subject != null
                        && subject.isUsedThisTurn("100907:restricted")) {
                    return false;
                }
                if (actionType != GameActionType.USE && actionCardId.isPresent() && game.hasView(game.id())) {
                    String bannedCards = game.view().optionalString(Attributes.DARK_INFLUENCES_BANNED_CARDS).orElse("");
                    if (!bannedCards.isBlank()) {
                        String cid = actionCardId.get();
                        for (String token : bannedCards.split(",")) {
                            if (cid.equals(token.trim())) {
                                return false;
                            }
                        }
                    }
                }
                if ((actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION)
                        && game.hasView(game.id())
                        && game.view().currentAction()
                        .map(a -> a.optionalBoolean(Attributes.WOULD_BE_SUCCESSFUL_PHASE_ENTERED, false))
                        .orElse(false)) {
                    // [LSJ 20050422]: Once an "about to be / would be successful" effect (e.g., Dis Pater)
                    // has been played, earlier-window modifiers/reactions (e.g., Deflection, Conditioning)
                    // cannot be played afterwards.
                    boolean allowedLate = resolvedEffectDef != null
                            && (resolvedEffectDef.isUsablePostAction() || resolvedEffectDef.wakesSubject());
                    if (!allowedLate) {
                        return false;
                    }
                }
                if (actionType == GameActionType.ACTION
                        && resolvedActionDef != null
                        && resolvedActionDef.actionKind() == ActionKind.POLITICAL
                        && subject != null
                        && Boolean.parseBoolean(subject.get(Attributes.CANNOT_PERFORM_POLITICAL_ACTIONS))) {
                    return false;
                }
                if (subject != null && !resolvedDisciplines.isEmpty()
                        && (actionType == GameActionType.MODIFIER
                        || actionType == GameActionType.COMBAT
                        || actionType == GameActionType.REACTION
                        || actionType == GameActionType.ACTION)) {
                    // Perfect Clarity [tha]/[THA] (101386): [dom]/[pre] reaction cards cannot affect the
                    // acting vampire (including Deflection), and at [THA] opposing combatants cannot play
                    // combat cards requiring [dom] or [pre].
                    boolean usesDomOrPre = resolvedDisciplines.stream()
                            .anyMatch(d -> "dom".equalsIgnoreCase(d) || "pre".equalsIgnoreCase(d));
                    if (usesDomOrPre && actionType == GameActionType.REACTION
                            && game.view().currentAction()
                            .filter(a -> a.optionalBoolean(Attributes.PERFECT_CLARITY_IMMUNE, false))
                            .isPresent()) {
                        return false;
                    }
                    if (usesDomOrPre && actionType == GameActionType.COMBAT
                            && game.view().currentCombat()
                            .filter(c -> c.optionalBoolean(Attributes.PERFECT_CLARITY_NO_COMBAT_DOM_PRE, false)
                                    && c.isCombatant(subject.id())
                                    && c.parentAction()
                                    .map(a -> !subject.id().equals(a.actingMinionId()))
                                    .orElse(false))
                            .isPresent()) {
                        return false;
                    }
                    // Pseudo-Blindness [CHI] (101506): acting minion cannot play [chi] or [obf]
                    // cards in the resulting block combat.
                    boolean usesChiOrObf = resolvedDisciplines.stream()
                            .anyMatch(d -> "chi".equalsIgnoreCase(d) || "obf".equalsIgnoreCase(d));
                    if (usesChiOrObf && actionType == GameActionType.COMBAT
                            && game.view().currentCombat()
                            .filter(c -> c.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION).isPresent()
                                    && c.isCombatant(subject.id())
                                    && !subject.id().equals(c.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION).get()))
                            .isPresent()) {
                        return false;
                    }
                    // Fata Amria (100706): attached vampire cannot play cards requiring any superior Disciplines.
                    boolean requiresSuperior = resolvedDisciplines.stream()
                            .anyMatch(d -> d != null && !d.isBlank()
                                    && d.equals(d.toUpperCase(java.util.Locale.ROOT))
                                    && !d.equals(d.toLowerCase(java.util.Locale.ROOT)));
                    if (requiresSuperior
                            && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && "100706".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
                        return false;
                    }
                    // Withering [THN] (102188): attached minion cannot play cards requiring Disciplines.
                    if (subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && att.optionalBoolean(Attributes.WITHERING_NO_DISCIPLINES, false))) {
                        return false;
                    }
                    boolean discForbidden = CardRequirements.evaluateWithPlayAsVampire(
                            game, subject, actionCardId.orElse(null), actionType,
                            () -> resolvedDisciplines.stream()
                                    .map(d -> net.vekn.vtes.cards.DisciplineHelper.toDiscipline(
                                            d.toLowerCase(java.util.Locale.ROOT)))
                                    .filter(Objects::nonNull)
                                    .anyMatch(key -> CardRequirements.isDisciplineUsageForbidden(game, subject, key)));
                    if (discForbidden) {
                        return false;
                    }
                }
                if (actionUsability != null) {
                    return CardRequirements.evaluateWithPlayAsVampire(
                            game, subject, actionCardId.orElse(null), actionType,
                            () -> actionUsability.test(game, subject));
                }
                return true;
            }

            @Override
            public boolean isUsable(Game game, View provider, View subject) {
                if (provider != null && provider.isInPlay()
                        && net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)) {
                    return false;
                }
                if (actionType == GameActionType.ACTION
                        && resolvedActionDef != null
                        && resolvedActionDef.actionKind() == ActionKind.POLITICAL
                        && provider != null
                        && provider.isInPlay()
                        && subject != null
                        && isPoliticalActionProhibitedForController(game, subject, provider.id().toString())) {
                    return false;
                }
                if (!isUsable(game, subject)) {
                    return false;
                }
                if (actionType == GameActionType.COMBAT
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && !net.vekn.vtes.effects.CardCostCalculator.canAffordCombatCardAction(
                        game, provider, subject, this)) {
                    return false;
                }
                return actionProviderUsability == null || actionProviderUsability.test(game, provider, subject);
            }

            @Override
            public boolean isMandatory(Game game, View subject) {
                if (actionMandatory != null && actionMandatory.test(game, subject)) {
                    return true;
                }
                // Undying Thirst (102069) [LSJ 20081213-2]: an empty vampire with Undying Thirst
                // may satisfy its mandatory hunt by choosing a diablerie action instead.
                if (actionType == GameActionType.ACTION
                        && resolvedActionDef != null
                        && resolvedActionDef.actionKind() == ActionKind.DIABLERIE
                        && subject != null
                        && subject.optionalInteger(Attributes.BLOOD, 0) <= 0
                        && net.vekn.vtes.effects.ActionModifier.hasActiveUndyingThirstRestriction(game, subject)) {
                    return true;
                }
                return false;
            }

            @Override
            public int variableBloodCost(Game game, GameActionView actionView) {
                return variableBloodCostFn != null ? Math.max(0, variableBloodCostFn.applyAsInt(game, actionView)) : 0;
            }

            @Override
            public int bloodCostDelta() {
                return resolvedBloodCostDelta;
            }

            @Override
            public int variablePoolCost(Game game, GameActionView actionView) {
                return variablePoolCostFn != null ? Math.max(0, variablePoolCostFn.applyAsInt(game, actionView)) : 0;
            }

            @Override
            public void evaluate(Game game, GameActionView actionView) {
                Objects.requireNonNull(game, "game is null");
                Objects.requireNonNull(actionView, "actionView is null");
                View evalSubject = actionView.subject().orElse(null);
                CardRequirements.evaluateWithPlayAsVampire(
                        game, evalSubject, actionCardId.orElse(null), actionType,
                        () -> {
                            evaluateInternal(game, actionView);
                            return true;
                        });
            }

            private void evaluateInternal(Game game, GameActionView actionView) {
                if (actionType == GameActionType.ACTION
                        && actionView.parent() == null
                        && actionView.optionalId(Attributes.ACTING_MINION).or(actionView::subjectId).isPresent()) {
                    if (actionEvaluator != null) {
                        actionEvaluator.accept(game, actionView);
                    }
                    ActionView.createFrom(game, actionView, resolvedActionDef);
                    return;
                }
                if ((actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION)
                        && (actionView.parent() == null
                        || (resolvedEffectDef != null && resolvedEffectDef.wakesSubject()))) {
                    Optional<ActionView> ongoingOpt = game.view().currentAction();
                    if (ongoingOpt.isPresent()) {
                        ActionView ongoing = ongoingOpt.get();
                        int stealthBefore = ongoing.stealth();
                        int interceptBefore = ongoing.intercept();
                        int bleedBefore = ongoing.bleedAmount();
                        int huntBefore = ongoing.huntAmount();
                        int votesBefore = ongoing.integerValue(Attributes.VOTES, 0).value();
                        boolean hadBlockerBefore = ongoing.blockingMinionId().isPresent();
                        UUID targetPlayerBefore = ongoing.targetPlayerId().orElse(null);
                        int subjectVotesBefore = actionView.subject()
                                .map(s -> s.integerValue(Attributes.VOTES, 0).value())
                                .orElse(0);
                        if (actionEvaluator != null) {
                            actionEvaluator.accept(game, actionView);
                        }
                        ActionEffectView effectView = ActionEffectView.createFrom(
                                game, ongoing, actionView, resolvedEffectDef);
                        ongoing.onEffectAttached(effectView);
                        ongoing.recordEffectLogDeltas(
                                actionView,
                                effectView,
                                stealthBefore,
                                interceptBefore,
                                bleedBefore,
                                huntBefore,
                                votesBefore,
                                hadBlockerBefore,
                                targetPlayerBefore,
                                subjectVotesBefore);
                        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        return;
                    }
                    if (resolvedEffectDef != null
                            && resolvedEffectDef.wakesSubject()
                            && actionView.parent() != null
                            && game.view().currentReferendum().isEmpty()) {
                        if (actionEvaluator != null) {
                            actionEvaluator.accept(game, actionView);
                        }
                        UUID wakeTargetId = actionView.optionalId(Attributes.TARGET_MINION)
                                .or(actionView::subjectId)
                                .orElse(null);
                        if (wakeTargetId != null && game.hasView(wakeTargetId)) {
                            game.getView(wakeTargetId).set(Attributes.STANDALONE_AWAKE_MINION, true);
                        }
                        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        return;
                    }
                    if (resolvedEffectDef != null
                            && (resolvedEffectDef.isUsableInStandaloneReferendum() || resolvedEffectDef.wakesSubject())
                            && game.view().currentReferendum().isPresent()) {
                        ReferendumView ref = game.view().currentReferendum().get();
                        if (actionEvaluator != null) {
                            actionEvaluator.accept(game, actionView);
                        }
                        UUID beneficiaryId = actionView.optionalId(Attributes.TARGET_MINION)
                                .or(actionView::subjectId)
                                .orElse(null);
                        if (resolvedEffectDef.wakesSubject() && beneficiaryId != null) {
                            ref.wakeMinionForStandaloneReferendum(beneficiaryId);
                        }
                        if (beneficiaryId != null) {
                            int voteDelta = 0;
                            int againstOnlyDelta = 0;
                            for (net.vekn.vtes.effects.AttributeEffect ae : resolvedEffectDef.attributeEffects()) {
                                if (Attributes.VOTES.equals(ae.attribute())) {
                                    net.vekn.vtes.views.Value<String> altered = ae.alter(
                                            net.vekn.vtes.views.Value.of(String.valueOf(voteDelta), "Votes"));
                                    voteDelta = net.vekn.vtes.utils.Conversions.toInteger(altered.value());
                                } else if (Attributes.VOTES_AGAINST.equals(ae.attribute())) {
                                    net.vekn.vtes.views.Value<String> altered = ae.alter(
                                            net.vekn.vtes.views.Value.of(String.valueOf(againstOnlyDelta), "VotesAgainst"));
                                    againstOnlyDelta = net.vekn.vtes.utils.Conversions.toInteger(altered.value());
                                }
                            }
                            if (voteDelta != 0) {
                                ref.addStandaloneVoteBonus(beneficiaryId, voteDelta);
                            }
                            if (againstOnlyDelta != 0) {
                                ref.addStandaloneAgainstOnlyVoteBonus(beneficiaryId, againstOnlyDelta);
                            }
                        }
                        if (!resolvedEffectDef.referendumTallyEffects().isEmpty()
                                || !resolvedEffectDef.referendumResolvedEffects().isEmpty()) {
                            ref.recordStandaloneEffect(
                                    resolvedEffectDef.id(),
                                    actionView.subjectId().orElse(null),
                                    actionView.providerId().orElse(null),
                                    actionCardId.orElse(null));
                        }
                        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        return;
                    }
                }
                if ((actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION)
                        && actionView.parent() != null) {
                    game.view().currentAction().ifPresent(ongoing -> {
                        UUID subjId = actionView.subjectId().orElse(null);
                        actionCardId.ifPresent(cid -> ongoing.recordPlayedEffect(actionType, subjId, cid));
                    });
                }
                if (actionType == GameActionType.COMBAT && actionView.parent() != null) {
                    game.view().currentCombat().ifPresent(combat -> {
                        if (actionView.subjectId().isPresent() && actionCardId.isPresent()) {
                            combat.recordPlayedCombatCard(actionView.subjectId().get(), actionCardId.get());
                        }
                        if (actionView.subjectId().isPresent()) {
                            String modeId = resolvedCombatEffectDef != null ? resolvedCombatEffectDef.id() : actionId;
                            if (modeId != null && !modeId.isBlank()) {
                                combat.recordPlayedCombatMode(actionView.subjectId().get(), modeId);
                            }
                        }
                    });
                }
                if (actionType == GameActionType.COMBAT && actionView.parent() == null) {
                    Optional<CombatView> combatOpt = game.view().currentCombat();
                    if (combatOpt.isPresent()) {
                        CombatView combat = combatOpt.get();
                        String playedName = actionCardId
                                .map(cid -> {
                                    try {
                                        return game.cards().byId(cid).name();
                                    } catch (RuntimeException ignored) {
                                        return actionName;
                                    }
                                })
                                .orElse(actionName);
                        List<String> playedDiscs = actionView.effectDisciplines();
                        if (playedDiscs.isEmpty()) {
                            playedDiscs = resolvedDisciplines;
                        }
                        String modeSuffix = !playedDiscs.isEmpty()
                                ? " " + playedDiscs.stream()
                                .map(d -> "[" + d + "]")
                                .collect(java.util.stream.Collectors.joining())
                                : actionView.effectLevel().map(lvl -> " (" + lvl + ")").orElse("");
                        String descSuffix = resolvedDescription != null && !resolvedDescription.isBlank()
                                ? " — " + resolvedDescription
                                : "";
                        combat.recordCombatLog("CARD", actionView.subjectId().orElse(null),
                                playedName + modeSuffix + descSuffix);
                        if (actionView.subjectId().isPresent() && actionCardId.isPresent()) {
                            combat.recordPlayedCombatCard(actionView.subjectId().get(), actionCardId.get());
                        }
                        if ("101561".equals(actionCardId.orElse(null))) {
                            String existingOnce = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS)
                                    .orElse("");
                            if (!Arrays.asList(existingOnce.split(",")).contains("101561")) {
                                game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                                        existingOnce.isBlank() ? "101561" : existingOnce + ",101561");
                            }
                        }
                        if (actionView.subjectId().isPresent()) {
                            String modeId = resolvedCombatEffectDef != null ? resolvedCombatEffectDef.id() : actionId;
                            if (modeId != null && !modeId.isBlank()) {
                                combat.recordPlayedCombatMode(actionView.subjectId().get(), modeId);
                            }
                        }
                        int tasteBeforeBlood = "101945".equals(actionCardId.orElse(null))
                                ? actionView.subject().map(v -> v.optionalInteger(Attributes.BLOOD, 0)).orElse(0)
                                : -1;
                        if (actionEvaluator != null) {
                            actionEvaluator.accept(game, actionView);
                        }
                        CombatStep stepBeforeAttach = combat.step();
                        CombatEffectView effectView = null;
                        if (resolvedCombatEffectDef != null) {
                            effectView = CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(resolvedCombatEffectDef.id())
                                    .duration(resolvedCombatEffectDef.duration())
                                    .usesRemaining(resolvedCombatEffectDef.initialUses())
                                    .index(combat.nextEffectSequence())
                                    .subjectId(actionView.subjectId().orElse(null))
                                    .sourceCardId(actionView.providerId().orElse(null))
                                    .cardId(actionCardId.orElse(null))
                                    .effectLevel(actionView.effectLevel().orElse(null))
                                    .build();
                            String targetCardRaw = actionView.optionalString(Attributes.TARGET_CARD).orElse(null);
                            if (targetCardRaw != null && !targetCardRaw.isBlank()) {
                                effectView.set(Attributes.TARGET_CARD, targetCardRaw);
                            }
                            UUID targetMinionId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetMinionId != null) {
                                effectView.set(Attributes.TARGET_MINION, targetMinionId);
                            }
                            Integer amountVal = actionView.optionalInteger(Attributes.AMOUNT).orElse(null);
                            if (amountVal != null) {
                                effectView.set(Attributes.AMOUNT, amountVal);
                            }
                            String optionVal = actionView.optionalString(Attributes.OPTION).orElse(null);
                            if (optionVal != null && !optionVal.isBlank()) {
                                effectView.set(Attributes.OPTION, optionVal);
                            }
                            effectView.set(Attributes.PLAYED_ROUND, combat.round());
                            if (!playedDiscs.isEmpty()) {
                                String discCsv = playedDiscs.stream()
                                        .filter(d -> d != null && !d.isBlank())
                                        .map(d -> d.trim().toLowerCase(java.util.Locale.ROOT))
                                        .distinct()
                                        .collect(java.util.stream.Collectors.joining(","));
                                if (!discCsv.isEmpty()) {
                                    effectView.set(Attributes.EFFECT_USED_DISCIPLINES, discCsv);
                                }
                            }
                            combat.reconcile();
                            resolvedCombatEffectDef.onAttach(game, combat, effectView);
                        }
                        if (tasteBeforeBlood >= 0 && actionView.subjectId().isPresent()) {
                            UUID gainerId = actionView.subjectId().get();
                            int afterBlood = game.hasView(gainerId)
                                    ? game.getView(gainerId).optionalInteger(Attributes.BLOOD, 0)
                                    : tasteBeforeBlood;
                            if (afterBlood > tasteBeforeBlood && combat.isCombatant(gainerId)) {
                                combat.recordOathEligiblePair(gainerId, combat.opposingMinionId(gainerId));
                            }
                        }
                        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                        if (effectView != null
                                && combat.step() == CombatStep.CHOOSE_STRIKES
                                && resolvedCombatEffectDef.strikeDefinition().isPresent()
                                && Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())
                                && actionView.subjectId()
                                .map(id -> combat.isCombatant(id) && combat.declaredStrike(id).isEmpty())
                                .orElse(false)) {
                            StrikeDefinition strikeDef = resolvedCombatEffectDef.strikeDefinition().get();
                            UUID declaredWeaponId = null;
                            boolean declaredFirstStrike = strikeDef.firstStrike();
                            if (strikeDef.kind() == StrikeKind.HAND_STRIKE) {
                                UUID targetWeaponId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
                                if (targetWeaponId != null && game.hasView(targetWeaponId)) {
                                    View weaponView = game.getView(targetWeaponId);
                                    if (weaponView.isInPlay()
                                            && !weaponView.isContested()
                                            && actionView.subjectId().equals(weaponView.attachedToId())) {
                                        var weaponDefOpt = weaponView.optionalCard()
                                                .flatMap(net.vekn.vtes.cards.Card::weaponDefinition)
                                                .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE);
                                        if (weaponDefOpt.isPresent()) {
                                            declaredWeaponId = targetWeaponId;
                                            declaredFirstStrike = declaredFirstStrike
                                                    || weaponDefOpt.get().strike().firstStrike();
                                        }
                                    }
                                }
                            }
                            combat.chooseStrike(
                                    actionView.controllerId(),
                                    strikeDef.kind(),
                                    declaredWeaponId,
                                    effectView.id(),
                                    effectView.definitionId(),
                                    declaredFirstStrike,
                                    strikeDef.continueActionAfterCombat());
                            return;
                        }
                        if (effectView != null
                                && combat.step() == CombatStep.DETERMINE_RANGE
                                && !resolvedCombatEffectDef.maneuverGrants().isEmpty()
                                && Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())
                                && actionView.subjectId()
                                .map(id -> combat.isCombatant(id)
                                        && !id.equals(combat.lastManeuverMinionId().orElse(null)))
                                .orElse(false)) {
                            UUID subjectId = actionView.subjectId().orElseThrow();
                            CombatRange currentRange = combat.range();
                            Optional<ManeuverGrant> autoGrant = selectAutoManeuverGrant(
                                    game, combat, game.getView(subjectId), effectView,
                                    resolvedCombatEffectDef.maneuverGrants(), currentRange);
                            if (autoGrant.isPresent()) {
                                ManeuverGrant grant = autoGrant.get();
                                combat.declareManeuver(
                                        actionView.controllerId(),
                                        effectView.id(),
                                        grant.grantId(),
                                        grant.direction().targetRange(currentRange));
                                return;
                            }
                        }
                        if (effectView != null
                                && combat.step() == CombatStep.PRESS
                                && !resolvedCombatEffectDef.pressGrants().isEmpty()
                                && Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())
                                && actionView.subjectId()
                                .map(id -> combat.isCombatant(id)
                                        && !id.equals(combat.lastPressMinionId().orElse(null))
                                        && !combat.isCannotPressThisRound(id))
                                .orElse(false)) {
                            UUID subjectId = actionView.subjectId().orElseThrow();
                            boolean continuing = combat.pressContinues();
                            PressDirection concreteDir = continuing ? PressDirection.END : PressDirection.CONTINUE;
                            Optional<PressGrant> autoGrant = selectAutoPressGrant(
                                    game, combat, game.getView(subjectId), effectView,
                                    resolvedCombatEffectDef.pressGrants(), continuing, concreteDir);
                            if (autoGrant.isPresent()) {
                                combat.declarePress(
                                        actionView.controllerId(),
                                        effectView.id(),
                                        autoGrant.get().grantId(),
                                        concreteDir);
                                return;
                            }
                        }
                        if (combat.step() == stepBeforeAttach
                                && (combat.isInteractiveImpulseStep(combat.step())
                                || combat.step() == CombatStep.RESOLVE_STRIKES)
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

    private static Optional<ManeuverGrant> selectAutoManeuverGrant(
            Game game,
            CombatView combat,
            View subject,
            CombatEffectView effectView,
            List<ManeuverGrant> grants,
            CombatRange currentRange) {
        UUID subjectId = subject.id();
        ManeuverGrant paidFallback = null;
        for (ManeuverGrant grant : grants) {
            if (!grant.appliesTo(currentRange)) {
                continue;
            }
            CombatRange targetRange = grant.direction().targetRange(currentRange);
            if ((targetRange == CombatRange.CLOSE && combat.isManeuverToCloseForbidden(subjectId))
                    || (targetRange == CombatRange.LONG && combat.isManeuverToLongForbidden(subjectId))) {
                continue;
            }
            if (!grant.isUsable(game, combat, subject, effectView)) {
                continue;
            }
            if (grant.bloodCost() == 0) {
                return Optional.of(grant);
            }
            if (paidFallback == null) {
                paidFallback = grant;
            }
        }
        return Optional.ofNullable(paidFallback);
    }

    private static Optional<PressGrant> selectAutoPressGrant(
            Game game,
            CombatView combat,
            View subject,
            CombatEffectView effectView,
            List<PressGrant> grants,
            boolean continuing,
            PressDirection concreteDir) {
        UUID subjectId = subject.id();
        PressGrant paidFallback = null;
        for (PressGrant grant : grants) {
            if (!grant.appliesTo(continuing)) {
                continue;
            }
            if ((concreteDir == PressDirection.CONTINUE && combat.isPressToContinueForbidden(subjectId))
                    || (concreteDir == PressDirection.END && combat.isPressToEndForbidden(subjectId))) {
                continue;
            }
            if (!grant.isUsable(game, combat, subject, effectView)) {
                continue;
            }
            if (grant.bloodCost() == 0) {
                return Optional.of(grant);
            }
            if (paidFallback == null) {
                paidFallback = grant;
            }
        }
        return Optional.ofNullable(paidFallback);
    }

    private static GameActionArgument wrapEnterCombatTargetForOath(GameActionArgument delegate) {
        return new GameActionArgument() {
            @Override
            public String name() {
                return delegate.name();
            }

            @Override
            public String description() {
                return delegate.description();
            }

            @Override
            public String targetActionLabel() {
                return delegate.targetActionLabel();
            }

            @Override
            public ClientLocalizedText targetActionLabelI18n() {
                return delegate.targetActionLabelI18n();
            }

            @Override
            public GameActionArgument unwrap() {
                return delegate.unwrap();
            }

            @Override
            public boolean isApplicable(GameActionView actionView) {
                return delegate.isApplicable(actionView);
            }

            @Override
            public void evaluate(GameActionView actionView) {
                delegate.evaluate(actionView);
            }

            private boolean forbiddenByOath(GameActionView actionView, String rawValue) {
                if (actionView == null || rawValue == null || rawValue.isBlank()) {
                    return false;
                }
                View actor = actionView.subject().orElse(null);
                if (actor == null) {
                    return false;
                }
                try {
                    UUID targetId = UUID.fromString(rawValue.trim());
                    return net.vekn.vtes.cards.library.LibraryCardSupport.oathCountersFrom(actor, targetId) >= 2;
                } catch (IllegalArgumentException ignored) {
                    return false;
                }
            }

            @Override
            public boolean validate(GameActionView actionView, net.vekn.vtes.messages.ArgumentValue value) {
                if (value != null && forbiddenByOath(actionView, value.toCanonicalString())) {
                    return false;
                }
                return delegate.validate(actionView, value);
            }

            @Override
            public boolean validate(GameActionView actionView, String value) {
                if (forbiddenByOath(actionView, value)) {
                    return false;
                }
                return delegate.validate(actionView, value);
            }

            @Override
            public boolean isValid(GameActionView actionView, String value) {
                if (forbiddenByOath(actionView, value)) {
                    return false;
                }
                return delegate.isValid(actionView, value);
            }

            @Override
            public boolean validate(String value) {
                return delegate.validate(value);
            }

            @Override
            public boolean isValid(String value) {
                return delegate.isValid(value);
            }
        };
    }

    private static BiPredicate<Game, View> buildBaselineUsability(
            GameActionType actionType,
            boolean outOfTurn,
            boolean outOfTurnAllowOwnTurn,
            boolean nonCombatant,
            boolean allowTorporNonCombatant,
            boolean cancelWindow,
            boolean anyCancelSubject,
            boolean endOfCombatReaction,
            boolean beforeRangeCombatReaction,
            boolean usableByLockedMinion,
            boolean isReflex,
            boolean isInPlayProvided,
            String actionId,
            String cardId,
            boolean limitedBleed,
            ActionDefinition actionDef,
            ActionEffectDefinition effectDef,
            CombatEffectDefinition combatEffectDef,
            List<String> requiredDisciplines,
            boolean hasMeleeWeaponChoice) {
        if (cancelWindow && (actionType == GameActionType.COMBAT
                || actionType == GameActionType.MODIFIER
                || actionType == GameActionType.REACTION)) {
            if (anyCancelSubject && actionType == GameActionType.COMBAT) {
                return CardRequirements.allOf(
                        CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                        CardRequirements.hasPriority());
            }
            BiPredicate<Game, View> cancelBase = CardRequirements.allOf(
                    CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                    CardRequirements.hasPriority(),
                    CardRequirements.isReady());
            if (actionType == GameActionType.COMBAT) {
                cancelBase = cancelBase.and(CardRequirements.hasActiveCombat())
                        .and(nonCombatant
                                ? CardRequirements.not(CardRequirements.isCombatant())
                                : CardRequirements.isCombatant());
            } else if (actionType == GameActionType.MODIFIER && !isReflex) {
                boolean nonActing = effectDef != null && effectDef.isUsableByNonActingMinion();
                cancelBase = cancelBase.and(CardRequirements.hasActiveAction())
                        .and(CardRequirements.isActingPlayer())
                        .and((game, subject) -> game == null
                                || !game.view().currentAction()
                                .map(ActionView::areActionModifiersForbidden)
                                .orElse(false))
                        .and(nonActing
                                ? CardRequirements.not(CardRequirements.isActingMinion())
                                : CardRequirements.isActingMinion());
                if (cardId != null && !cardId.isBlank()) {
                    cancelBase = cancelBase.and((game, subject) -> !isModifierCardPlay(game, cardId)
                            || CardRequirements.notPlayedModifierInAction(cardId).test(game, subject));
                }
            } else if (actionType == GameActionType.REACTION && !isReflex) {
                cancelBase = cancelBase.and((game, subject) -> subject == null
                        || !isReactionCardPlay(game, cardId, actionType, false)
                        || (!TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)
                        && !ActionView.isBlindSpotForbiddenAgainstCurrentActor(game, subject)));
                if (cardId != null && !cardId.isBlank()) {
                    cancelBase = cancelBase.and((game, subject) -> !isReactionCardPlay(game, cardId, actionType, false)
                            || game.view().currentAction().isEmpty()
                            || CardRequirements.notPlayedReactionInAction(cardId).test(game, subject));
                }
            }
            return cancelBase;
        }
        return switch (actionType) {
            case MASTER -> outOfTurn
                    ? CardRequirements.allOf(
                    outOfTurnAllowOwnTurn
                            ? (game, subject) -> true
                            : CardRequirements.not(CardRequirements.isActivePlayer()),
                    (game, subject) -> CardRequirements.hasPriority().test(game, subject)
                            || (game != null && subject != null
                            && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            && game.view().currentWindow() != GameWindow.PAY_COST
                            && (((game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                            || game.view().currentWindow() == GameWindow.INFLUENCE_PHASE)
                            && game.view().currentGameAction().isEmpty())
                            || (game.view().currentWindow() == GameWindow.MINION_PHASE_ACTION
                            && game.view().currentGameAction().isEmpty()
                            && game.view().optionalId(Attributes.XTC_HUNT_WINDOW_VAMP).isPresent())
                            || game.view().currentCombat()
                            .flatMap(net.vekn.vtes.views.CombatView::impulsePlayerId)
                            .map(subject.id()::equals).orElse(false)
                            || game.view().currentAction()
                            .flatMap(ActionView::impulsePlayerId)
                            .map(subject.id()::equals).orElse(false)
                            || game.view().currentReferendum()
                            .flatMap(ReferendumView::impulsePlayerId)
                            .map(subject.id()::equals).orElse(false))),
                    (game, subject) -> CardRequirements.hasMasterAction().test(game, subject)
                            || (outOfTurnAllowOwnTurn
                            && game != null
                            && game.view().phase() != Phase.MASTER
                            && CardRequirements.isActivePlayer().test(game, subject)
                            && subject instanceof net.vekn.vtes.views.PlayerView p
                            && !p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)),
                    (game, subject) -> !(subject instanceof net.vekn.vtes.views.PlayerView p)
                            || (outOfTurnAllowOwnTurn
                            && CardRequirements.isActivePlayer().test(game, subject)
                            && game != null
                            && game.view().phase() == Phase.MASTER)
                            || !p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false))
                    : CardRequirements.allOf(
                    CardRequirements.inPhase(Phase.MASTER),
                    CardRequirements.isActivePlayer(),
                    CardRequirements.hasMasterAction(),
                    (game, subject) -> game != null
                            && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            && game.view().currentGameAction().isEmpty());
            case ACTION -> {
                String actionKey = cardId != null && !cardId.isBlank() ? cardId : actionId;
                BiPredicate<Game, View> base = CardRequirements.allOf(
                        CardRequirements.inPhase(Phase.MINION),
                        CardRequirements.inWindow(GameWindow.MINION_PHASE_ACTION),
                        outOfTurn
                                ? (game, subject) -> true
                                : (game, subject) -> CardRequirements.isActivePlayer().test(game, subject)
                                || (game != null && subject != null
                                && subject.id().equals(game.view()
                                .optionalId(Attributes.ENKIL_COG_ACTION_MINION)
                                .orElse(null))),
                        CardRequirements.not(CardRequirements.hasActiveAction()),
                        CardRequirements.not(CardRequirements.hasActiveCombat()),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty(),
                        (game, subject) -> subject == null
                                || (!subject.optionalCard().map(net.vekn.vtes.cards.Card::cannotAct).orElse(false)
                                && !subject.booleanValue(Attributes.CANNOT_ACT, false).value()),
                        (game, subject) -> !isActionProhibitedThisTurn(game, subject, actionKey, actionDef),
                        (game, subject) -> net.vekn.vtes.effects.ActionModifier
                                .actionDefinitionProhibitionReason(game, subject, actionId).isEmpty());
                if ((actionDef != null && actionDef.actionKind() == ActionKind.BLEED)
                        || net.vekn.vtes.effects.standard.StandardGameActions.BLEED.equals(actionId)) {
                    base = base.and((game, subject) -> subject == null
                            || (!subject.optionalCard().map(net.vekn.vtes.cards.Card::cannotBleed).orElse(false)
                            && !subject.booleanValue(Attributes.CANNOT_BLEED, false).value()));
                }
                if (net.vekn.vtes.effects.standard.StandardGameActions.RESCUE_SELF.equals(actionId)) {
                    base = base.and((game, subject) -> subject == null || subject.attachedViews().stream()
                            .noneMatch(att -> att.isInPlay()
                                    && !att.isAnyContested()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                                    && "101251".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                    && Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                    att.optionalString(Attributes.EFFECT_LEVEL).orElse(null))));
                }
                if (actionDef != null && actionDef.putsVampireInPlay()) {
                    base = base.and(CardRequirements.isNonSterile());
                }
                if (actionDef != null) {
                    base = base.and((game, subject) -> {
                        boolean directed = false;
                        try {
                            directed = actionDef.isDirected(game, null);
                        } catch (RuntimeException ignored) {
                            directed = false;
                        }
                        return !directed || CardRequirements.slaveMayTakeDirectedAction().test(game, subject);
                    });
                }
                yield base;
            }
            case MODIFIER -> {
                boolean nonActing = effectDef != null && effectDef.isUsableByNonActingMinion();
                boolean postAction = effectDef != null && effectDef.isUsablePostAction();
                boolean postBlock = effectDef != null && effectDef.isUsableAfterBlocking();
                boolean onlyWhenBlocked = effectDef != null && effectDef.isUsableOnlyWhenBlocked();
                boolean asAnnounced = effectDef != null && effectDef.isAsActionIsAnnounced();
                boolean asAnnouncedOrBlock = effectDef != null && effectDef.isAsActionIsAnnouncedOrBlockAttempt();
                boolean requiresStealthNeed = effectDef != null
                        && effectDef.grantsPositiveStealth()
                        && !effectDef.isUsableEvenIfNotNeeded();
                boolean forbiddenWhenBlocked = effectDef != null
                        && (effectDef.modifiesStealthOrIntercept() || !effectDef.blockRestrictions().isEmpty());
                BiPredicate<Game, View> stateReq;
                if (postAction) {
                    stateReq = CardRequirements.inActionState(ActionState.POST_ACTION);
                } else if (postBlock) {
                    stateReq = CardRequirements.inActionState(ActionState.POST_BLOCK);
                } else if (onlyWhenBlocked) {
                    stateReq = CardRequirements.inActionState(ActionState.ACTION_BLOCKED);
                } else if (asAnnouncedOrBlock) {
                    stateReq = CardRequirements.anyOf(
                            CardRequirements.inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                            CardRequirements.allOf(
                                    CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT),
                                    CardRequirements.hasBlockingMinion()));
                } else if (asAnnounced) {
                    stateReq = CardRequirements.inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
                } else if (requiresStealthNeed) {
                    stateReq = CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT);
                } else if (forbiddenWhenBlocked) {
                    stateReq = CardRequirements.inActionState(
                            ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                            ActionState.MODIFY_ACTION,
                            ActionState.SELECT_BLOCKERS,
                            ActionState.BLOCK_ATTEMPT,
                            ActionState.BLOCKS_DECLINED,
                            ActionState.REFERENDUM);
                } else {
                    stateReq = CardRequirements.inActionState(
                            ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                            ActionState.MODIFY_ACTION,
                            ActionState.SELECT_BLOCKERS,
                            ActionState.BLOCK_ATTEMPT,
                            ActionState.ACTION_BLOCKED,
                            ActionState.BLOCKS_DECLINED,
                            ActionState.REFERENDUM);
                }
                boolean standaloneRef = effectDef != null && effectDef.isUsableInStandaloneReferendum();
                BiPredicate<Game, View> actionBase = CardRequirements.allOf(
                        CardRequirements.hasActiveAction(),
                        stateReq,
                        CardRequirements.hasImpulse(),
                        CardRequirements.isActingPlayer(),
                        (game, subject) -> isInPlayProvided
                                || game == null
                                || !game.view().currentAction()
                                .map(ActionView::areActionModifiersForbidden)
                                .orElse(false),
                        nonActing
                                ? CardRequirements.not(CardRequirements.isActingMinion())
                                : CardRequirements.isActingMinion());
                BiPredicate<Game, View> base;
                if (standaloneRef) {
                    BiPredicate<Game, View> standaloneBase = CardRequirements.allOf(
                            CardRequirements.not(CardRequirements.hasActiveAction()),
                            CardRequirements.hasActiveReferendum(),
                            CardRequirements.hasImpulse(),
                            (game, subject) -> game != null && subject != null
                                    && game.view().currentReferendum()
                                    .filter(ref -> ref.callingPlayerId().equals(subject.controllerId()))
                                    .filter(ref -> nonActing
                                            ? ref.callingMinionId().map(id -> !id.equals(subject.id())).orElse(true)
                                            : ref.callingMinionId().map(subject.id()::equals).orElse(true))
                                    .isPresent());
                    base = CardRequirements.anyOf(actionBase, standaloneBase);
                } else {
                    base = actionBase;
                }
                if (requiresStealthNeed) {
                    base = base.and(CardRequirements.hasBlockingMinion())
                            .and((game, subject) -> game.view().currentAction()
                                    .map(action -> action.intercept() >= action.stealth())
                                    .orElse(false));
                }
                if (!isInPlayProvided && cardId != null && !cardId.isBlank()) {
                    base = base.and((game, subject) -> !isModifierCardPlay(game, cardId)
                            || game.view().currentAction().isEmpty()
                            || CardRequirements.notPlayedModifierInAction(cardId).test(game, subject));
                }
                if (limitedBleed) {
                    base = base.and(CardRequirements.notPlayedLimitedBleedModifier());
                }
                yield base;
            }
            case REACTION -> {
                boolean postAction = effectDef != null && effectDef.isUsablePostAction();
                boolean postBlock = effectDef != null && effectDef.isUsableAfterBlocking();
                boolean onlyWhenBlocked = effectDef != null && effectDef.isUsableOnlyWhenBlocked();
                boolean asAnnounced = effectDef != null && effectDef.isAsActionIsAnnounced();
                boolean requiresInterceptNeed = effectDef != null
                        && effectDef.grantsPositiveIntercept()
                        && !effectDef.isUsableEvenIfNotNeeded();
                boolean wakesSubject = effectDef != null && effectDef.wakesSubject();
                boolean forbiddenWhenBlocked = effectDef != null
                        && (effectDef.modifiesStealthOrIntercept()
                        || effectDef.requiresBlockDeclaration());
                boolean reducesBleed = effectDef != null && effectDef.attributeEffects().stream()
                        .filter(ae -> Attributes.BLEED_AMOUNT.equals(ae.attribute()))
                        .anyMatch(ae -> {
                            try {
                                return net.vekn.vtes.utils.Conversions.toInteger(
                                        ae.alter(net.vekn.vtes.views.Value.of("10", "Bleed")).value()) < 10;
                            } catch (RuntimeException ignored) {
                                return false;
                            }
                        });
                BiPredicate<Game, View> base;
                if (beforeRangeCombatReaction) {
                    base = CardRequirements.allOf(
                            CardRequirements.hasActiveCombat(),
                            CardRequirements.inCombatStep(CombatStep.BEFORE_RANGE),
                            (game, subject) -> game != null && game.view().currentCombat()
                                    .map(c -> c.round() == 1)
                                    .orElse(false),
                            CardRequirements.hasCombatImpulse(),
                            CardRequirements.notInInterruptWindow(),
                            CardRequirements.not(CardRequirements.isActivePlayer()),
                            (game, subject) -> game == null || subject == null
                                    || game.view().currentAction()
                                    .map(a -> !a.actingPlayerId().equals(subject.controllerId()))
                                    .orElse(true));
                } else if (endOfCombatReaction) {
                    base = CardRequirements.allOf(
                            CardRequirements.hasActiveCombat(),
                            CardRequirements.inCombatStep(CombatStep.END_OF_COMBAT),
                            CardRequirements.hasCombatImpulse(),
                            CardRequirements.notInInterruptWindow(),
                            CardRequirements.not(CardRequirements.isActivePlayer()),
                            (game, subject) -> game == null || subject == null
                                    || game.view().currentAction()
                                    .map(a -> !a.actingPlayerId().equals(subject.controllerId()))
                                    .orElse(true));
                } else if (postAction) {
                    base = CardRequirements.allOf(
                            CardRequirements.hasActiveAction(),
                            CardRequirements.inActionState(ActionState.POST_ACTION, ActionState.REFERENDUM),
                            CardRequirements.hasImpulse(),
                            CardRequirements.not(CardRequirements.isActingMinion()),
                            CardRequirements.not(CardRequirements.isActingPlayer()));
                } else if (onlyWhenBlocked) {
                    base = CardRequirements.allOf(
                            CardRequirements.hasActiveAction(),
                            CardRequirements.inActionState(ActionState.ACTION_BLOCKED),
                            CardRequirements.hasImpulse(),
                            CardRequirements.not(CardRequirements.isActingMinion()),
                            CardRequirements.not(CardRequirements.isActingPlayer()));
                } else if (postBlock) {
                    base = CardRequirements.allOf(
                            CardRequirements.hasActiveAction(),
                            CardRequirements.inActionState(ActionState.POST_BLOCK),
                            CardRequirements.hasImpulse(),
                            CardRequirements.isBlockingMinion(),
                            CardRequirements.not(CardRequirements.isActingPlayer()));
                } else {
                    BiPredicate<Game, View> stateReq;
                    if (asAnnounced) {
                        stateReq = CardRequirements.inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
                    } else if (requiresInterceptNeed) {
                        stateReq = CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT);
                    } else if (wakesSubject && !forbiddenWhenBlocked) {
                        stateReq = CardRequirements.anyOf(
                                CardRequirements.inActionState(
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.ACTION_BLOCKED,
                                        ActionState.BLOCKS_DECLINED,
                                        ActionState.REFERENDUM,
                                        ActionState.POST_BLOCK,
                                        ActionState.POST_ACTION),
                                CardRequirements.allOf(
                                        CardRequirements.inActionState(ActionState.IN_COMBAT),
                                        CardRequirements.inCombatStep(CombatStep.END_OF_COMBAT)));
                    } else {
                        stateReq = CardRequirements.inActionState(
                                ActionState.SELECT_BLOCKERS,
                                ActionState.BLOCK_ATTEMPT,
                                ActionState.BLOCKS_DECLINED,
                                ActionState.REFERENDUM);
                    }
                    boolean standaloneRef = (effectDef != null && effectDef.isUsableInStandaloneReferendum())
                            || (wakesSubject && !forbiddenWhenBlocked);
                    BiPredicate<Game, View> impulseOrWakeWindow = wakesSubject && !forbiddenWhenBlocked
                            ? CardRequirements.anyOf(
                            CardRequirements.hasImpulse(),
                            CardRequirements.allOf(
                                    CardRequirements.inCombatStep(CombatStep.END_OF_COMBAT),
                                    CardRequirements.hasCombatImpulse(),
                                    CardRequirements.notInInterruptWindow()),
                            CardRequirements.allOf(
                                    CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                                    CardRequirements.hasPriority(),
                                    CardRequirements.not(CardRequirements.hasActiveCombat())))
                            : CardRequirements.hasImpulse();
                    BiPredicate<Game, View> actionReactBase = CardRequirements.allOf(
                            CardRequirements.hasActiveAction(),
                            stateReq,
                            impulseOrWakeWindow,
                            CardRequirements.not(CardRequirements.isActingMinion()),
                            CardRequirements.not(CardRequirements.isActingPlayer()));
                    BiPredicate<Game, View> combined = actionReactBase;
                    if (wakesSubject && !forbiddenWhenBlocked) {
                        // [ANK 20210817] / [LSJ 20021011]: Wake during CANCEL_WINDOW of an action card
                        // being announced (before ActionView exists, not in combat).
                        BiPredicate<Game, View> cancelActionAnnouncementWake = CardRequirements.allOf(
                                CardRequirements.not(CardRequirements.hasActiveAction()),
                                CardRequirements.not(CardRequirements.hasActiveCombat()),
                                CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                                CardRequirements.hasPriority(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentGameAction()
                                        .filter(ga -> ga.definition().type() == GameActionType.ACTION)
                                        .filter(ga -> !ga.controllerId().equals(subject.controllerId()))
                                        .isPresent());
                        combined = CardRequirements.anyOf(combined, cancelActionAnnouncementWake);
                    }
                    if (standaloneRef) {
                        BiPredicate<Game, View> standaloneReactBase = CardRequirements.allOf(
                                CardRequirements.not(CardRequirements.hasActiveAction()),
                                CardRequirements.hasActiveReferendum(),
                                CardRequirements.hasImpulse(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentReferendum()
                                        .filter(ref -> !ref.callingPlayerId().equals(subject.controllerId()))
                                        .isPresent());
                        combined = CardRequirements.anyOf(combined, standaloneReactBase);
                    }
                    base = combined;
                    if (requiresInterceptNeed) {
                        base = base.and(CardRequirements.hasBlockingMinion())
                                .and((game, subject) -> game.view().currentAction()
                                        .map(action -> action.stealth() > action.intercept())
                                        .orElse(false));
                    }
                    if (reducesBleed) {
                        // [TOM 19960303] [LSJ 20061212]: Bleed-reduction reactions cannot be played
                        // after Spying Mission [OBF] diverts the bleed.
                        base = base.and((game, subject) -> game == null
                                || !game.view().currentAction()
                                .map(a -> a.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false))
                                .orElse(false));
                    }
                }
                base = base.and((game, subject) -> subject == null
                        || !isReactionCardPlay(game, cardId, actionType, isReflex)
                        || (!TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)
                        && !ActionView.isBlindSpotForbiddenAgainstCurrentActor(game, subject)
                        && !net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR
                        .forbidsPolarisCoachReaction(game, subject)));
                if (!wakesSubject && !postBlock && !usableByLockedMinion) {
                    List<String> declaredReqDiscs = requiredDisciplines != null
                            ? List.copyOf(requiredDisciplines)
                            : List.of();
                    base = base.and((game, subject) -> {
                        if (game == null || subject == null
                                || !isReactionCardPlay(game, cardId, actionType, isReflex)
                                || !subject.optionalBoolean(Attributes.LOCKED, false)) {
                            return true;
                        }
                        List<String> effectiveDiscs = declaredReqDiscs;
                        if (effectiveDiscs.isEmpty() && cardId != null && game.cards() != null) {
                            net.vekn.vtes.cards.Card card = game.cards().byId(cardId);
                            if (card != null) {
                                effectiveDiscs = net.vekn.vtes.cards.Disciplines.ALL.stream()
                                        .filter(d -> card.get(d) != null)
                                        .toList();
                            }
                        }
                        List<String> finalDiscs = effectiveDiscs;
                        return game.view().currentAction()
                                .map(action -> !action.isAwakeForAction(subject.id())
                                        || action.isAwakeForReaction(subject.id(), finalDiscs))
                                .orElse(true);
                    });
                }
                yield cardId != null && !cardId.isBlank()
                        ? base.and((game, subject) -> !isReactionCardPlay(game, cardId, actionType, isReflex)
                        || game.view().currentAction().isEmpty()
                        || CardRequirements.notPlayedReactionInAction(cardId).test(game, subject))
                        : base;
            }
            case COMBAT -> {
                BiPredicate<Game, View> base = CardRequirements.allOf(
                        CardRequirements.hasActiveCombat(),
                        (game, subject) -> game != null && game.view().currentWindow().isCombatWindow(),
                        nonCombatant
                                ? CardRequirements.not(CardRequirements.isCombatant())
                                : CardRequirements.isCombatant(),
                        allowTorporNonCombatant
                                ? CardRequirements.anyOf(
                                CardRequirements.isReady(),
                                CardRequirements.inRegion(Region.TORPOR))
                                : CardRequirements.isReady(),
                        nonCombatant
                                ? (game, subject) -> game != null && subject != null
                                && game.view().currentCombat().map(c -> {
                                    if (c.impulsePlayerId().isEmpty()) {
                                        return false;
                                    }
                                    UUID ctrl = subject.controllerId();
                                    boolean isCombatPlayer = ctrl != null
                                            && (ctrl.equals(c.actingPlayerId()) || ctrl.equals(c.defendingPlayerId()));
                                    return !isCombatPlayer || ctrl.equals(c.impulsePlayerId().get());
                                }).orElse(false)
                                : CardRequirements.hasCombatImpulse());
                if (!nonCombatant && !isInPlayProvided && cardId != null && !cardId.isBlank()) {
                    String finalCardId = cardId;
                    base = base.and((game, subject) -> {
                        if (game == null || subject == null) {
                            return false;
                        }
                        if (game.view().currentCombat()
                                .map(cb -> cb.isCombatCardProhibitedForAction(subject.id(), finalCardId))
                                .orElse(false)) {
                            return false;
                        }
                        try {
                            net.vekn.vtes.cards.Card c = game.cards().byId(finalCardId);
                            if (c != null && c.isGrapple()
                                    && game.view().currentCombat()
                                    .map(cb -> cb.isGrappleCardForbidden(subject.id()))
                                    .orElse(false)) {
                                return false;
                            }
                        } catch (RuntimeException ignored) {
                            // Non-card or unknown ID
                        }
                        return true;
                    });
                }
                if (combatEffectDef != null && !combatEffectDef.usableSteps().isEmpty()) {
                    base = base.and(CardRequirements.inCombatStep(
                            combatEffectDef.usableSteps().toArray(CombatStep[]::new)));
                }
                if (!nonCombatant && combatEffectDef != null) {
                    if (combatEffectDef.limitedAdditionalStrike()) {
                        base = base.and(CardRequirements.canGainLimitedAdditionalStrike());
                    } else if (combatEffectDef.additionalStrikes() > 0) {
                        base = base.and(CardRequirements.canGainAdditionalStrike());
                    }
                }
                if (!nonCombatant && combatEffectDef != null
                        && !combatEffectDef.preventionSpecs().isEmpty()
                        && combatEffectDef.usableSteps().contains(CombatStep.DAMAGE_RESOLUTION)
                        && !combatEffectDef.usableSteps().contains(CombatStep.BEFORE_RANGE)
                        && !combatEffectDef.usableSteps().contains(CombatStep.BEFORE_STRIKES)
                        && !combatEffectDef.usableSteps().contains(CombatStep.CHOOSE_STRIKES)) {
                    List<DamagePreventionSpec> prevSpecs = combatEffectDef.preventionSpecs();
                    boolean isFortCard = requiredDisciplines.stream()
                            .anyMatch(d -> "for".equalsIgnoreCase(d) || "fortitude".equalsIgnoreCase(d));
                    List<String> discCodes = List.copyOf(requiredDisciplines);
                    boolean damageResOnly = combatEffectDef.usableSteps().equals(Set.of(CombatStep.DAMAGE_RESOLUTION));
                    base = base.and((game, subject) -> {
                        if (game == null || subject == null) {
                            return false;
                        }
                        CombatView combat = game.view().currentCombat().orElse(null);
                        if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                            return true;
                        }
                        UUID subjectId = subject.id();
                        boolean isStrikeDef = combatEffectDef.strikeDefinition().isPresent();
                        List<DamagePacket> matchingPackets = combat.pendingDamagePackets().stream()
                                .filter(p -> p.remaining() > 0
                                        && !p.unpreventable()
                                        && (!p.onlyEquipmentOrStrikePreventable() || isStrikeDef)
                                        && subjectId.equals(p.targetMinionId())
                                        && prevSpecs.stream().anyMatch(s -> s.matches(p)))
                                .toList();
                        if (matchingPackets.isEmpty()) {
                            return false;
                        }
                        boolean hasAnyDiscRestriction = matchingPackets.stream()
                                .anyMatch(p -> p.onlyPreventableByDisciplines() != null);
                        if (!isFortCard && !hasAnyDiscRestriction) {
                            return damageResOnly || !matchingPackets.isEmpty();
                        }
                        return matchingPackets.stream()
                                .filter(p -> !isFortCard || !p.fortitudeUnpreventable())
                                .anyMatch(p -> p.allowsPreventionByDisciplines(discCodes));
                    });
                }
                if (!nonCombatant && combatEffectDef != null
                        && !combatEffectDef.maneuverGrants().isEmpty()
                        && !combatEffectDef.usableSteps().contains(CombatStep.BEFORE_RANGE)) {
                    List<ManeuverGrant> grants = combatEffectDef.maneuverGrants();
                    base = base.and((game, subject) -> {
                        if (game == null || subject == null) {
                            return false;
                        }
                        CombatView combat = game.view().currentCombat().orElse(null);
                        if (combat == null) {
                            return false;
                        }
                        if (combat.step() != CombatStep.DETERMINE_RANGE) {
                            return true;
                        }
                        UUID subjectId = subject.id();
                        if (!combat.isCombatant(subjectId)
                                || subjectId.equals(combat.lastManeuverMinionId().orElse(null))) {
                            return false;
                        }
                        if (combat.isTargetLegRestricted(subjectId)
                                && !CombatView.isTargetLegAllowedDisciplines(requiredDisciplines)) {
                            return false;
                        }
                        CombatRange currentRange = combat.range();
                        for (ManeuverGrant grant : grants) {
                            if (!grant.appliesTo(currentRange)) {
                                continue;
                            }
                            CombatRange targetRange = grant.direction().targetRange(currentRange);
                            if ((targetRange == CombatRange.CLOSE && combat.isManeuverToCloseForbidden(subjectId))
                                    || (targetRange == CombatRange.LONG && combat.isManeuverToLongForbidden(subjectId))) {
                                continue;
                            }
                            if (grant.bloodCost() > 0
                                    && subject.optionalInteger(Attributes.BLOOD, 0) < grant.bloodCost()) {
                                continue;
                            }
                            return true;
                        }
                        return false;
                    });
                }
                if (!nonCombatant && combatEffectDef != null
                        && !combatEffectDef.pressGrants().isEmpty()
                        && combatEffectDef.usableSteps().contains(CombatStep.PRESS)) {
                    List<PressGrant> grants = combatEffectDef.pressGrants();
                    base = base.and((game, subject) -> {
                        if (game == null || subject == null) {
                            return false;
                        }
                        CombatView combat = game.view().currentCombat().orElse(null);
                        if (combat == null) {
                            return false;
                        }
                        if (combat.step() != CombatStep.PRESS) {
                            return true;
                        }
                        UUID subjectId = subject.id();
                        if (!combat.isCombatant(subjectId)
                                || subjectId.equals(combat.lastPressMinionId().orElse(null))
                                || combat.isCannotPressThisRound(subjectId)) {
                            return false;
                        }
                        if (combat.isTargetLegRestricted(subjectId)
                                && !CombatView.isTargetLegAllowedDisciplines(requiredDisciplines)) {
                            return false;
                        }
                        boolean continuing = combat.pressContinues();
                        PressDirection concreteDir = continuing ? PressDirection.END : PressDirection.CONTINUE;
                        for (PressGrant grant : grants) {
                            if (!grant.appliesTo(continuing)) {
                                continue;
                            }
                            if ((concreteDir == PressDirection.CONTINUE && combat.isPressToContinueForbidden(subjectId))
                                    || (concreteDir == PressDirection.END && combat.isPressToEndForbidden(subjectId))) {
                                continue;
                            }
                            if (grant.bloodCost() > 0
                                    && subject.optionalInteger(Attributes.BLOOD, 0) < grant.bloodCost()) {
                                continue;
                            }
                            return true;
                        }
                        return false;
                    });
                }
                if (combatEffectDef != null && combatEffectDef.strikeDefinition().isPresent()) {
                    StrikeDefinition strikeDef = combatEffectDef.strikeDefinition().get();
                    String effectDefId = combatEffectDef.id();
                    base = base.and((game, subject) -> {
                        if (game == null || subject == null) {
                            return false;
                        }
                        CombatView combat = game.view().currentCombat().orElse(null);
                        if (combat == null) {
                            return false;
                        }
                        if (combat.isStrikeCardForbidden(subject.id())) {
                            return false;
                        }
                        CombatStep currentStep = combat.step();
                        if (currentStep == CombatStep.DETERMINE_RANGE) {
                            if (!combat.isCombatant(subject.id())
                                    || combat.committedStrikeSource(subject.id()).isPresent()) {
                                return false;
                            }
                            StrikeCandidate candidate = StrikeCandidate.builder(strikeDef.kind())
                                    .strikeDefinitionId(effectDefId)
                                    .firstStrike(strikeDef.firstStrike())
                                    .allowedRanges(strikeDef.allowedRanges())
                                    .build();
                            return combat.strikeRestrictionReason(subject.id(), candidate).isEmpty();
                        }
                        if (currentStep != CombatStep.CHOOSE_STRIKES) {
                            return true;
                        }
                        if (!combat.isCombatant(subject.id()) || combat.declaredStrike(subject.id()).isPresent()) {
                            return false;
                        }
                        if (combat.strikePass() == 0 && combat.committedStrikeSource(subject.id()).isPresent()) {
                            UUID committedId = combat.committedStrikeSource(subject.id()).get();
                            boolean allowsCommittedMelee = (strikeDef.kind() == StrikeKind.WEAPON_STRIKE
                                    || effectDefId.startsWith("100180:")
                                    || (strikeDef.kind() == StrikeKind.HAND_STRIKE && hasMeleeWeaponChoice))
                                    && subject.attachedViews().stream()
                                    .filter(v -> committedId.equals(v.id()) && v.isInPlay() && !v.isContested())
                                    .flatMap(v -> v.optionalCard().stream())
                                    .flatMap(c -> c.weaponDefinition().stream())
                                    .anyMatch(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE);
                            boolean allowsCommittedGun = "101493".equals(cardId)
                                    && subject.attachedViews().stream()
                                    .filter(v -> committedId.equals(v.id()) && v.isInPlay() && !v.isContested())
                                    .anyMatch(v -> v.optionalCard()
                                            .filter(c -> !Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                                            .flatMap(net.vekn.vtes.cards.Card::weaponDefinition)
                                            .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                            .orElse(false));
                            if (!allowsCommittedMelee && !allowsCommittedGun) {
                                return false;
                            }
                        }
                        if (!strikeDef.allowedRanges().contains(combat.range())) {
                            return false;
                        }
                        StrikeCandidate candidate = StrikeCandidate.builder(strikeDef.kind())
                                .strikeDefinitionId(effectDefId)
                                .firstStrike(strikeDef.firstStrike())
                                .allowedRanges(strikeDef.allowedRanges())
                                .build();
                        if (combat.strikeRestrictionReason(subject.id(), candidate).isEmpty()) {
                            return true;
                        }
                        if (strikeDef.kind() == StrikeKind.HAND_STRIKE
                                && hasMeleeWeaponChoice
                                && !combat.isWeaponForbidden(subject.id())) {
                            return subject.attachedViews().stream()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .anyMatch(v -> v.optionalCard()
                                            .flatMap(net.vekn.vtes.cards.Card::weaponDefinition)
                                            .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                            .map(w -> StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                                                    .weaponCardId(v.id())
                                                    .strikeDefinitionId(w.strike().id())
                                                    .firstStrike(w.strike().firstStrike())
                                                    .allowedRanges(w.strike().allowedRanges())
                                                    .build())
                                            .map(wc -> wc.usableAt(combat.range())
                                                    && combat.strikeRestrictionReason(subject.id(), wc).isEmpty())
                                            .orElse(false));
                        }
                        return false;
                    });
                }
                yield base;
            }
            case EVENT -> (cardId == null || cardId.isBlank())
                    ? null
                    : (game, subject) -> {
                if (game == null || subject == null) {
                    return false;
                }
                boolean isEventCard = false;
                try {
                    net.vekn.vtes.cards.Card c = game.cards().byId(cardId);
                    isEventCard = c != null && "Event".equals(c.get(net.vekn.vtes.cards.Card.TYPE));
                } catch (RuntimeException ignored) {
                    isEventCard = false;
                }
                if (!isEventCard) {
                    return true;
                }
                return CardRequirements.isPlayer().test(game, subject)
                        && CardRequirements.inPhase(Phase.DISCARD).test(game, subject)
                        && CardRequirements.inWindow(GameWindow.DISCARD_PHASE).test(game, subject)
                        && CardRequirements.isActivePlayer().test(game, subject)
                        && subject instanceof net.vekn.vtes.views.PlayerView p
                        && p.discardActions() >= 1
                        && game.view().currentGameAction().isEmpty()
                        && !game.view().optionalBoolean(Attributes.EVENT_PLAYED_THIS_TURN, false)
                        && !StandardGameActions.hasEventBeenPlayedThisGame(game, cardId);
            };
            case USE -> cancelWindow
                    ? CardRequirements.allOf(
                    CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                    CardRequirements.hasPriority())
                    : null;
            default -> null;
        };
    }

    private static boolean isActionProhibitedThisTurn(
            Game game, View subject, String actionKey, ActionDefinition actionDef) {
        if (subject == null || actionKey == null || actionKey.isBlank()) {
            return false;
        }
        boolean isPolitical = actionDef != null && actionDef.actionKind() == ActionKind.POLITICAL;
        String raw = subject.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (!raw.isBlank()) {
            for (String token : raw.split(",")) {
                String trimmed = token.trim();
                if ("*".equals(trimmed)
                        || actionKey.equals(trimmed)
                        || (isPolitical && "__POLITICAL_ACTION__".equals(trimmed))) {
                    return true;
                }
            }
        }
        return isPolitical && isPoliticalActionProhibitedForController(game, subject, actionKey);
    }

    private static boolean isPoliticalActionProhibitedForController(Game game, View subject, String key) {
        if (game == null || subject == null || key == null || key.isBlank()) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !game.hasView(ctrlId)) {
            return false;
        }
        net.vekn.vtes.views.PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return false;
        }
        String raw = ctrl.optionalString(Attributes.PROHIBITED_POLITICAL_ACTIONS_THIS_TURN).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            if (key.equals(token.trim())) {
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
     * Sets a dynamic context-aware summary supplier describing what this game action does
     * given the current game state and acting/controlling subject (for example, Carfax Abbey
     * displaying a Baron-enhanced summary when the controller controls a ready Baron).
     *
     * @param descriptionFn supplier returning a concise description string, may be {@code null}
     * @return this builder
     */
    public GameActionDefinitionBuilder description(
            java.util.function.BiFunction<Game, View, String> descriptionFn) {
        this.descriptionFn = descriptionFn;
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

    private static ClientLocalizedText deriveDefaultLocalizedDescription(
            GameActionType actionType,
            ActionDefinition actionDef,
            ActionEffectDefinition effectDef) {
        if (effectDef != null) {
            List<ClientLocalizedText> parts = new ArrayList<>();
            List<String> fallbackParts = new ArrayList<>();
            for (AttributeEffect ae : effectDef.attributeEffects()) {
                var altered = ae.alter(net.vekn.vtes.views.Value.of("0", "0"));
                List<String> descs = altered.description();
                if (descs.size() > 1) {
                    for (String part : descs.subList(1, descs.size())) {
                        parts.add(ClientLocalizedText.literal(part));
                        fallbackParts.add(part);
                    }
                } else if (ae.attribute() != null) {
                    parts.add(ClientLocalizedText.literal(ae.attribute()));
                    fallbackParts.add(ae.attribute());
                }
            }
            if (!parts.isEmpty()) {
                return ClientLocalizedText.join(parts, ", ", String.join(", ", fallbackParts));
            }
            return actionType == GameActionType.REACTION
                    ? ClientLocalizedText.of("actionDesc.modifier.reaction", "Reaction")
                    : ClientLocalizedText.of("actionDesc.modifier.actionModifier", "Action modifier");
        }
        if (actionDef != null) {
            ClientLocalizedText base = switch (actionDef.actionKind()) {
                case BLEED -> ClientLocalizedText.of("actionDesc.action.bleed", "Bleed");
                case HUNT -> ClientLocalizedText.of("actionDesc.action.hunt", "Hunt");
                case POLITICAL -> ClientLocalizedText.of("actionDesc.action.political", "Political action");
                case ENTER_COMBAT -> ClientLocalizedText.of("actionDesc.action.enterCombat", "Enter combat");
                case RESCUE -> ClientLocalizedText.of("actionDesc.action.rescue", "Rescue");
                case EQUIP -> ClientLocalizedText.of("actionDesc.action.equip", "Equip");
                case EMPLOY -> ClientLocalizedText.of("actionDesc.action.employ", "Employ retainer");
                case RECRUIT -> ClientLocalizedText.of("actionDesc.action.recruit", "Recruit ally");
                default -> actionDef.isDirected(null, null)
                        ? ClientLocalizedText.of("actionDesc.action.directed", "Directed action")
                        : ClientLocalizedText.of("actionDesc.action.undirected", "Undirected action");
            };
            int stealth = actionDef.baseStealth();
            if (stealth > 0) {
                return ClientLocalizedText.of(
                        "actionDesc.action.withStealth",
                        Map.of("action", base, "stealth", stealth),
                        base.fallback() + " (+" + stealth + " stealth)");
            }
            return base;
        }
        return null;
    }

    private static boolean isModifierCardPlay(Game game, String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        if (game == null || game.cards() == null) {
            return true;
        }
        try {
            net.vekn.vtes.cards.Card card = game.cards().byId(cardId);
            if (card == null) {
                return true;
            }
            if (card.isCrypt()) {
                return false;
            }
            String type = card.get(net.vekn.vtes.cards.Card.TYPE);
            return type == null || type.toLowerCase(java.util.Locale.ROOT).contains("modifier");
        } catch (java.util.NoSuchElementException e) {
            return true;
        }
    }

    private static boolean isReactionCardPlay(
            Game game, String cardId, GameActionType actionType, boolean isReflex) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        if (game == null || game.cards() == null) {
            return actionType == GameActionType.REACTION && !isReflex;
        }
        try {
            net.vekn.vtes.cards.Card card = game.cards().byId(cardId);
            if (card == null) {
                return actionType == GameActionType.REACTION && !isReflex;
            }
            if (card.isCrypt()) {
                return false;
            }
            String type = card.get(net.vekn.vtes.cards.Card.TYPE);
            if (type == null) {
                return actionType == GameActionType.REACTION && !isReflex;
            }
            if (type.contains("Reaction")) {
                return actionType != GameActionType.MODIFIER;
            }
            if (type.contains("Power") && actionType == GameActionType.REACTION) {
                return true;
            }
            return false;
        } catch (java.util.NoSuchElementException ignored) {
            return actionType == GameActionType.REACTION && !isReflex;
        }
    }
}
