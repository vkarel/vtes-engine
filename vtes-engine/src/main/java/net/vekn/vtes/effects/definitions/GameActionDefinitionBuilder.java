package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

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
    private String delayedReplacementCondition;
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
     * Restricts usability to {@link Phase#UNLOCK} and {@link GameWindow#UNLOCK_PHASE}.
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder inUnlockPhase() {
        return usable(net.vekn.vtes.cards.CardRequirements.allOf(
                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                net.vekn.vtes.cards.CardRequirements.inWindow(GameWindow.UNLOCK_PHASE)));
    }

    /**
     * Restricts usability to providers that have not yet been marked used this turn
     * ({@link net.vekn.vtes.views.View#isUsedThisTurn()}).
     *
     * @return this builder
     */
    public GameActionDefinitionBuilder usableOncePerTurnProvider() {
        return usable(net.vekn.vtes.cards.CardRequirements.providerMatches((g, v) -> !v.isUsedThisTurn()));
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
     * Configures a condition key until which replacing this card from hand is delayed
     * (e.g., {@code "WHILE_IN_PLAY"}, {@code "DIABLERIE"}, {@code "TORPOR_TO_READY"}).
     *
     * @param conditionKey non-blank release condition key, must not be null or blank
     * @return this builder
     */
    public GameActionDefinitionBuilder delayedReplacementUntilCondition(String conditionKey) {
        if (conditionKey == null || conditionKey.isBlank()) {
            throw new IllegalArgumentException("conditionKey must not be null or blank");
        }
        this.delayedReplacementCondition = conditionKey.trim();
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
        String actionId = this.id;
        String actionName = this.name != null ? this.name : this.id;
        GameActionType actionType = this.type;

        ReferendumDefinition resolvedRefDef = resolveReferendumDefinition(actionType, actionId);
        this.builtReferendumDefinition = resolvedRefDef;
        this.builtReferendumTermsGameActionDefinition = buildReferendumTermsDefinition(resolvedRefDef, actionName);

        ActionDefinition resolvedActionDef = resolveActionDefinition(actionType, actionId, resolvedRefDef);
        this.builtActionDefinition = resolvedActionDef;

        ActionEffectDefinition resolvedEffectDef = resolveActionEffectDefinition(actionType, actionId);
        this.builtActionEffectDefinition = resolvedEffectDef;

        CombatEffectDefinition resolvedCombatEffectDef = resolveCombatEffectDefinition(actionType, actionId);
        this.builtCombatEffectDefinition = resolvedCombatEffectDef;

        BiPredicate<Game, View> actionAssignability = this.assignability != null
                ? this.assignability
                : (actionType == GameActionType.MASTER ? CardRequirements.isPlayer() : null);
        List<GameActionArgument> actionArgs = resolveActionArguments(resolvedActionDef);
        ProviderPredicate actionProviderUsability = resolveProviderUsability(resolvedActionDef);
        List<String> resolvedDisciplines = this.requiredDisciplines != null
                ? List.copyOf(this.requiredDisciplines)
                : CardRequirements.extractDisciplines(actionAssignability);
        boolean hasTargetCardArg = this.arguments.stream()
                .anyMatch(a -> Attributes.TARGET_CARD.equals(a.name()));

        boolean hasExplicitDescription = this.description != null && !this.description.isBlank();
        ClientLocalizedText resolvedLocalizedDescription = hasExplicitDescription
                ? ClientLocalizedText.of("actionDesc.byAction." + actionId, this.description)
                : deriveDefaultLocalizedDescription(actionType, resolvedActionDef, resolvedEffectDef);
        String resolvedDescription = resolvedLocalizedDescription != null
                ? resolvedLocalizedDescription.fallback()
                : null;

        GameActionConfig baseConfig = new GameActionConfig(
                actionId,
                Optional.ofNullable(this.cardId),
                actionName,
                resolvedDescription,
                resolvedLocalizedDescription,
                this.descriptionFn,
                resolvedDisciplines,
                actionType,
                this.drawRole,
                this.drawReplacementMandatory,
                this.drawReplacementSelfDeclinable,
                this.drawCauses,
                this.delayedReplacementUntil,
                this.delayedReplacementCondition,
                this.delayReplacementAfterAction,
                this.delayReplacementAfterCombat,
                this.delayReplacementUntilEndOfTurn,
                this.outOfTurn,
                this.outOfTurnAllowOwnTurn,
                this.nonCombatant,
                this.allowTorporNonCombatant,
                this.cancelWindow,
                this.anyCancelSubject,
                this.endOfCombatReaction,
                this.beforeRangeCombatReaction,
                this.usableByLockedMinion,
                this.reflexAction,
                this.inPlayProvidedAbility,
                this.postActionUse,
                this.preStrikeResolutionUse,
                this.usableInPayCost,
                this.allowOutOfPlayProvider,
                hasTargetCardArg,
                resolvedActionDef,
                resolvedEffectDef,
                resolvedCombatEffectDef,
                actionArgs,
                this.evaluator,
                actionAssignability,
                null,
                actionProviderUsability,
                this.mandatoryPredicate,
                this.variableBloodCostFn,
                this.bloodCostDelta,
                this.variablePoolCostFn);

        BiPredicate<Game, View> baselineUsability = GameActionBaselineUsability.build(baseConfig);
        BiPredicate<Game, View> resolvedUsability = combineUsability(baselineUsability, this.usability, resolvedDisciplines);
        return new GameActionDefinitionImpl(baseConfig.withUsability(resolvedUsability));
    }

    private ReferendumDefinition resolveReferendumDefinition(GameActionType actionType, String actionId) {
        if (actionType != GameActionType.ACTION
                || (this.referendumDefinition == null && this.referendumDefinitionBuilder == null)) {
            return null;
        }
        if (this.referendumDefinition != null) {
            return this.referendumDefinition;
        }
        if (this.referendumDefinitionBuilder.id() == null) {
            this.referendumDefinitionBuilder.id(actionId);
        }
        return this.referendumDefinitionBuilder.build();
    }

    private static GameActionDefinition buildReferendumTermsDefinition(
            ReferendumDefinition resolvedRefDef, String actionName) {
        if (resolvedRefDef == null) {
            return null;
        }
        return GameActionDefinitionBuilder.create(resolvedRefDef.termsGameActionId())
                .name(actionName + " (Terms)")
                .type(GameActionType.REFERENDUM)
                .arguments(resolvedRefDef.terms())
                .evaluate((game, termsAction) -> ReferendumView.createFrom(game, termsAction, resolvedRefDef))
                .build();
    }

    private ActionDefinition resolveActionDefinition(
            GameActionType actionType, String actionId, ReferendumDefinition resolvedRefDef) {
        if (actionType != GameActionType.ACTION) {
            return null;
        }
        if (this.actionDefinition != null) {
            return this.actionDefinition;
        }
        if (this.actionDefinitionBuilder != null) {
            if (this.actionDefinitionBuilder.id() == null) {
                this.actionDefinitionBuilder.id(actionId);
            }
            if (resolvedRefDef != null) {
                this.actionDefinitionBuilder.referendumDefinitionId(resolvedRefDef.id());
            }
            return this.actionDefinitionBuilder.build();
        }
        return ActionDefinition.builder(actionId).build();
    }

    private ActionEffectDefinition resolveActionEffectDefinition(GameActionType actionType, String actionId) {
        if (actionType != GameActionType.MODIFIER && actionType != GameActionType.REACTION) {
            return null;
        }
        if (this.actionEffectDefinition != null) {
            if (this.actionEffectDefinition.effectKind() != actionType) {
                throw new IllegalStateException(
                        "Expected " + actionType + " ActionEffectDefinition, got: "
                                + this.actionEffectDefinition.effectKind());
            }
            return this.actionEffectDefinition;
        }
        if (this.actionEffectDefinitionBuilder != null) {
            if (this.actionEffectDefinitionBuilder.id() == null) {
                this.actionEffectDefinitionBuilder.id(actionId);
            }
            this.actionEffectDefinitionBuilder.effectKind(actionType);
            return this.actionEffectDefinitionBuilder.build();
        }
        return ActionEffectDefinition.builder(actionId).effectKind(actionType).build();
    }

    private CombatEffectDefinition resolveCombatEffectDefinition(GameActionType actionType, String actionId) {
        if (actionType != GameActionType.COMBAT
                || (this.combatEffectDefinition == null && this.combatEffectDefinitionBuilder == null)) {
            return null;
        }
        if (this.combatEffectDefinition != null) {
            return this.combatEffectDefinition;
        }
        if (this.combatEffectDefinitionBuilder.id() == null) {
            this.combatEffectDefinitionBuilder.id(actionId);
        }
        return this.combatEffectDefinitionBuilder.build();
    }

    private List<GameActionArgument> resolveActionArguments(ActionDefinition resolvedActionDef) {
        List<GameActionArgument> rawActionArgs = List.copyOf(this.arguments);
        if (resolvedActionDef == null || resolvedActionDef.actionKind() != ActionKind.ENTER_COMBAT) {
            return rawActionArgs;
        }
        return rawActionArgs.stream()
                .map(arg -> Attributes.TARGET_MINION.equals(arg.name())
                        ? wrapEnterCombatTargetForOath(arg)
                        : arg)
                .toList();
    }

    private ProviderPredicate resolveProviderUsability(ActionDefinition resolvedActionDef) {
        ProviderPredicate base = this.providerUsability;
        if (resolvedActionDef == null || resolvedActionDef.actionKind() != ActionKind.ENTER_COMBAT) {
            return base;
        }
        return (game, provider, subject) -> (base == null || base.test(game, provider, subject))
                && (provider == null || subject == null
                || !CardRequirements.isMinion().test(game, provider)
                || CardRequirements.oathCountersFrom(subject, provider.id()) < 2);
    }

    private static BiPredicate<Game, View> combineUsability(
            BiPredicate<Game, View> baselineUsability,
            BiPredicate<Game, View> customUsability,
            List<String> resolvedDisciplines) {
        BiPredicate<Game, View> combined;
        if (baselineUsability != null && customUsability != null) {
            combined = baselineUsability.and(customUsability);
        } else {
            combined = baselineUsability != null ? baselineUsability : customUsability;
        }
        if (CardRequirements.requiresChimerstry(resolvedDisciplines)) {
            BiPredicate<Game, View> draevenCheck = (game, subject) ->
                    !CardRequirements.isBlockedByDraevenChimerstryBan(game, resolvedDisciplines);
            return combined != null ? draevenCheck.and(combined) : draevenCheck;
        }
        return combined;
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
                    return CardRequirements.oathCountersFrom(actor, targetId) >= 2;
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
}
