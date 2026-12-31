package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.arguments.*;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;

import java.util.*;

/**
 * View projection representing an active or nested game action being executed
 * or gathered on the stack.
 * Manages action definition binding, sequential argument collection, cancel
 * window opening, and lifecycle states.
 */
public class GameActionView extends View {
    private GameActionDefinition definition;

    /**
     * Constructs a new game action view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the game action entity
     */
    public GameActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new builder for constructing a {@link GameActionView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new builder for constructing a {@link GameActionView} bound to a
     * game.
     *
     * @param game the game instance
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Returns the bound {@link GameActionDefinition} defining this action's type,
     * arguments, and evaluator.
     *
     * @return the game action definition
     * @throws EngineInvalidArgumentException if the definition has not been set
     */
    public GameActionDefinition definition() {
        TraceContext.of(this, "definition")
                .requireNonNull(this.definition, "GameAction definition is missing");
        return definition;
    }

    /**
     * Returns the {@link GameActionType} of this action.
     *
     * @return the action type
     */
    public GameActionType actionType() {
        return definition().type();
    }

    /**
     * Resolves the {@link GameActionDefinition} for this view from the game's
     * repository
     * using {@link Attributes#GAME_ACTION_ID}.
     *
     * @return the resolved game action definition
     * @throws EngineNoSuchElementException if {@code gameActionId} is missing or
     *                                      its definition is not registered in the
     *                                      game
     */
    private GameActionDefinition resolveDefinition() {
        return resolveMandatoryDefinition(
                Attributes.GAME_ACTION_ID, "GameActionDefinition", game().gameActionDefinitions()::byId);
    }

    /**
     * Initializes this game action view from its registered definition, moves any
     * provider or subject card currently in {@link Region#HAND} to {@link Region#AS_IS_PLAYED}
     * (consuming 1 master phase action when playing a {@link GameActionType#MASTER} card),
     * sets initial state attributes, and advances the action state machine. Must be
     * invoked precisely once during construction.
     *
     * @throws EngineInvalidArgumentException if the action has already been
     *                                        initialized
     * @throws EngineNoSuchElementException   if {@code gameActionId} or its
     *                                        definition cannot be resolved
     */
    public void initGameAction() {
        TraceContext context = TraceContext.of(this, "initGameAction").enter();
        context.require(() -> this.definition == null && state() == GameActionState.INITIALIZING,
                "GameAction is already initialized");
        this.definition = resolveDefinition();
        String definedEffectLevel = this.definition.effectLevel();
        if (definedEffectLevel != null && optionalString(Attributes.EFFECT_LEVEL).isEmpty()) {
            set(Attributes.EFFECT_LEVEL, definedEffectLevel);
        }
        List<String> definedDisciplines = this.definition.requiredDisciplines();
        if (!definedDisciplines.isEmpty() && optionalString(Attributes.EFFECT_DISCIPLINES).isEmpty()) {
            setEffectDisciplines(definedDisciplines);
        }
        boolean isCardPlayType = actionType() == GameActionType.ACTION
                || actionType() == GameActionType.MODIFIER
                || actionType() == GameActionType.REACTION
                || actionType() == GameActionType.COMBAT
                || actionType() == GameActionType.MASTER
                || actionType() == GameActionType.EVENT;
        provider()
                .filter(p -> p.type() == EntityType.CARD
                        && isPlayableAsFromHandRegion(p, isCardPlayType))
                .or(() -> subject()
                        .filter(s -> s.type() == EntityType.CARD
                                && isPlayableAsFromHandRegion(s, isCardPlayType)))
                .ifPresent(card -> {
                    boolean fromHand = card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND;
                    boolean fromSatyr = card.optionalBoolean(Attributes.SATYR_STORED_COMBAT_CARD, false);
                    boolean fromErciyesOrFleshforge = card.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                            || card.optionalBoolean(Attributes.FLESHFORGE_STORED_CARD, false)
                            || card.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false);
                    if (fromErciyesOrFleshforge) {
                        card.attachedToId()
                                .filter(game()::hasView)
                                .map(game()::getView)
                                .ifPresent(host -> {
                                    host.detachView(card);
                                    host.reconcile();
                                });
                        card.set(Attributes.ERCIYES_STORED_CARD, (String) null);
                        card.set(Attributes.FLESHFORGE_STORED_CARD, (String) null);
                        card.set(Attributes.GIFT_OF_PROTEUS_STORED, (String) null);
                    }
                    if (fromSatyr) {
                        // [LSJ 20010716] [ANK 20221011]: Shadow Court Satyr's stored combat card stays on
                        // Satyr (not moved to AS_IS_PLAYED / ash heap) and cannot be canceled as a played card.
                        set("playedFromSatyr", true);
                        set("playedAsIfFromHand", true);
                    } else {
                        card.moveTo(Region.AS_IS_PLAYED);
                        set(Attributes.PLAYED_FROM_HAND_CARD, card.id());
                        if (!fromHand) {
                            set("playedAsIfFromHand", true);
                        }
                    }
                    // Will of the Council (102182): if a ready Primogen without actual Prince title
                    // plays a card that requires a Prince by burning attached Will of the Council,
                    // burn Will of the Council now.
                    subject().ifPresent(subj -> {
                        if (CardRequirements.hasTitle(Title.PRIMOGEN).test(game(), subj)
                                && !CardRequirements.hasActualTitle(Title.PRINCE).test(game(), subj)) {
                            CardRequirements.findAttachedWillOfTheCouncil(game(), subj).ifPresent(wotc -> {
                                if (!CardRequirements.evaluateWithoutWillOfTheCouncil(
                                        () -> definition().isAssignable(game(), subj))) {
                                    net.vekn.vtes.effects.standard.StandardGameActions
                                            .burnPermanentToAshHeap(game(), wotc);
                                    game().view().appendActionLogDetail(
                                            optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned Will of the Council to play card as a Prince");
                                }
                            });
                        }
                    });
                    if (actionType() == GameActionType.MASTER && controller() instanceof PlayerView player) {
                        boolean outOfMasterPhase = !player.id().equals(game().view().activePlayerId())
                                || game().view().phase() != net.vekn.vtes.enums.Phase.MASTER;
                        if (player.masterActions() > 0 || !outOfMasterPhase) {
                            player.set(Attributes.MASTER_ACTIONS, player.masterActions() - 1);
                            set(Attributes.MASTER_ACTION_SPENT, true);
                        }
                        if (game().view().phase() == net.vekn.vtes.enums.Phase.MASTER
                                && player.id().equals(game().view().activePlayerId())) {
                            game().view().set(Attributes.MASTER_PLAYED_FROM_HAND_THIS_TURN, true);
                        }
                        if (outOfMasterPhase) {
                            player.set(Attributes.OUT_OF_TURN_MASTER_USED, true);
                            set(Attributes.OUT_OF_TURN_MASTER_FLAGGED, true);
                            // Synesios (201331): "As you play an out-of-turn master card, you may burn 1 pool..."
                            game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v))
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> "201331".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .forEach(syn -> {
                                        syn.set(Attributes.SYNESIOS_OOT_READY, true);
                                        set(Attributes.SYNESIOS_OOT_ARMED, true);
                                    });
                        }
                    }
                    if (fromHand && controller() instanceof PlayerView player) {
                        String cardDefId = card.optionalString(Attributes.CARD_ID).orElse(null);
                        UUID playingMinionId = subject()
                                .filter(s -> s.type() == EntityType.MINION || s.type() == EntityType.CARD)
                                .filter(s -> !s.id().equals(card.id()))
                                .map(View::id)
                                .orElse(null);
                        String usedDiscs = this.definition.requiredDisciplines().isEmpty()
                                ? null
                                : String.join(",", this.definition.requiredDisciplines());
                        boolean playedByActingMinion = playingMinionId != null
                                && (actionType() == GameActionType.ACTION
                                || game().view().currentAction()
                                .map(ActionView::actingMinionId)
                                .map(playingMinionId::equals)
                                .orElse(false));
                        DrawContext drawCtx = DrawContext.cardPlayReplacement(
                                card.id(), cardDefId, playingMinionId, usedDiscs, playedByActingMinion);
                        boolean delayed = false;
                        if (this.definition.delayedReplacementUntil() != null) {
                            player.addDelayedReplacement(this.definition.delayedReplacementUntil(), drawCtx);
                            set(Attributes.DELAYED_REPLACEMENT_ADDED, true);
                            delayed = true;
                        }
                        String condDelay = this.definition.delayedReplacementCondition();
                        if (condDelay != null && !condDelay.isBlank() && !delayed) {
                            String resolvedKey = "WHILE_IN_PLAY".equals(condDelay)
                                    ? "WHILE_IN_PLAY:" + card.id()
                                    : condDelay;
                            player.addDelayedConditionReplacement(resolvedKey, drawCtx);
                            set(Attributes.DELAYED_CONDITION_REPLACEMENT_KEY, resolvedKey);
                            delayed = true;
                        }
                        if (this.definition.delayReplacementUntilEndOfTurn() && !delayed) {
                            player.addDelayedEndOfTurnReplacement(drawCtx);
                            set(Attributes.DELAYED_END_OF_TURN_REPLACEMENT_ADDED, true);
                            delayed = true;
                        }
                        boolean skidmarkActingNow = game().view().currentAction()
                                .map(ActionView::actingMinion)
                                .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null)
                                        == Region.READY
                                        && !actor.isAnyContested()
                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), actor)
                                        && "201295".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                                        && player.id().equals(actor.controllerId()))
                                .isPresent();
                        boolean skidmarkStartingAction = actionType() == GameActionType.ACTION
                                && subject()
                                .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null)
                                        == Region.READY
                                        && !actor.isAnyContested()
                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), actor)
                                        && "201295".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                                        && player.id().equals(actor.controllerId()))
                                .isPresent();
                        boolean skidmarkDelay = skidmarkActingNow || skidmarkStartingAction;
                        // Minor Curse (101220): cards played by attached minion are not replaced until
                        // end of action ([mal]) or discard phase of that turn ([MAL]).
                        boolean minorCurseInferior = false;
                        boolean minorCurseSuperior = false;
                        View playingSubject = subject().orElse(null);
                        if (playingSubject != null && playingSubject.isInPlay()) {
                            for (View att : playingSubject.attachedViews()) {
                                if (att.isInPlay() && !att.isAnyContested()
                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                                        && "101220".equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                                    if (Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            att.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                                        minorCurseSuperior = true;
                                    } else {
                                        minorCurseInferior = true;
                                    }
                                }
                            }
                        }
                        if (minorCurseSuperior && !delayed) {
                            player.addDelayedReplacement(Phase.DISCARD, drawCtx);
                            set(Attributes.DELAYED_REPLACEMENT_ADDED, true);
                            set(Attributes.MINOR_CURSE_DISCARD_DELAY, true);
                            delayed = true;
                        }
                        boolean handNowEmpty = player.hand().stream()
                                .noneMatch(c -> !c.id().equals(card.id()));
                        boolean bloodWeakensDelay = net.vekn.vtes.cards.library.event.EventCardHelpers
                                .isDelayedByBloodWeakens(game(), this, playingSubject);
                        if (handNowEmpty
                                && net.vekn.vtes.cards.library.event.EventCardHelpers.isBloodWeakensInPlay(game())
                                && player.optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0) > 0) {
                            player.releaseDelayedActionReplacements();
                        }
                        if (this.definition.delayReplacementAfterAction()
                                || skidmarkDelay
                                || minorCurseInferior
                                || (bloodWeakensDelay && !handNowEmpty)
                                || (actionType() == GameActionType.REACTION
                                && game().view().currentAction()
                                .map(a -> a.optionalBoolean(Attributes.DELAY_REACTION_REPLACEMENT, false))
                                .orElse(false))) {
                            if (!delayed) {
                                player.addDelayedActionReplacement(drawCtx);
                                set(Attributes.DELAYED_ACTION_REPLACEMENT_ADDED, true);
                                delayed = true;
                            }
                        }
                        boolean nedalCombatDelay = actionType() == GameActionType.COMBAT
                                && subject()
                                .filter(s -> s.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !s.isAnyContested()
                                        && "201040".equals(s.optionalString(Attributes.CARD_ID).orElse(null))
                                        && player.id().equals(s.controllerId()))
                                .isPresent();
                        if (this.definition.delayReplacementAfterCombat() || nedalCombatDelay) {
                            if (!delayed) {
                                player.addDelayedCombatReplacement(drawCtx);
                                set(Attributes.DELAYED_COMBAT_REPLACEMENT_ADDED, true);
                                delayed = true;
                            }
                            if (nedalCombatDelay) {
                                set(Attributes.EXTERNAL_COMBAT_DELAY_APPLIED, true);
                            }
                        }
                        if (!delayed
                                && game().view().optionalId(Attributes.ACTIVE_PLAYER)
                                .map(player.id()::equals)
                                .orElse(false)) {
                            List<View> unlockedHagars = game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> "200560".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .toList();
                            if (!unlockedHagars.isEmpty()) {
                                unlockedHagars.forEach(h -> h.set(
                                        net.vekn.vtes.cards.crypt.CryptCardsHtoI.HAGAR_DELAYED_DRAW, true));
                                player.addDelayedHagarReplacement(drawCtx);
                                set(Attributes.DELAYED_HAGAR_REPLACEMENT_ADDED, true);
                                delayed = true;
                            }
                        }
                        if (!delayed) {
                            player.enqueueDrawContext(drawCtx);
                        }
                    }
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
                });
        // Deduct 1 master phase action for in-play provided master actions (e.g. Protracted
        // Investment, Père Lachaise, Regarhagan's Hold) that were not played from hand.
        if (actionType() == GameActionType.MASTER
                && !optionalBoolean(Attributes.MASTER_ACTION_SPENT, false)
                && controller() instanceof PlayerView player) {
            boolean outOfMasterPhase = !player.id().equals(game().view().activePlayerId())
                    || game().view().phase() != net.vekn.vtes.enums.Phase.MASTER;
            if (player.masterActions() > 0 || !outOfMasterPhase) {
                player.set(Attributes.MASTER_ACTIONS, Math.max(0, player.masterActions() - 1));
                set(Attributes.MASTER_ACTION_SPENT, true);
            }
        }
        // Veil of Darkness (102095) [LSJ 20100728] [LSJ 20090323]: reveal top library card
        // before replacement draw and before cancel window opens.
        if (net.vekn.vtes.cards.library.event.EventCardHelpers
                .applyVeilOfDarknessIfApplicable(game(), this)) {
            optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                    .filter(game()::hasView)
                    .map(game()::getView)
                    .filter(c -> c.isInRegion(Region.AS_IS_PLAYED))
                    .ifPresent(c -> c.moveTo(Region.ASH_HEAP));
            UUID ctrlId = optionalControllerId().orElse(null);
            if (ctrlId != null && game().hasView(ctrlId) && game().getView(ctrlId) instanceof PlayerView pv) {
                pv.reconcile();
                if (pv.hand().size() < pv.effectiveHandSize() && !pv.library().isEmpty()) {
                    game().queue().push(net.vekn.vtes.events.Events.drawToHandsize(pv.id()));
                }
            }
            setState(GameActionState.CANCELLED);
            game().removeGameAction(this);
            context.leave();
            return;
        }
        set(Attributes.CURRENT_ARGUMENT_INDEX, 0);
        setState(GameActionState.GATHERING_ARGUMENTS);
        advanceStateMachine();
        context.leave();
    }

    private static boolean isPlayableAsFromHandRegion(View card, boolean isCardPlayType) {
        Region reg = card.optionalEnum(Attributes.REGION, Region.class, null);
        if (reg == Region.HAND) {
            return true;
        }
        if (!isCardPlayType) {
            return false;
        }
        if (reg == Region.ASH_HEAP) {
            return true;
        }
        return reg == Region.REMOVED
                && (card.optionalBoolean(Attributes.HUKROS_STASHED_CARD, false)
                || card.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                || card.optionalBoolean(Attributes.FLESHFORGE_STORED_CARD, false)
                || card.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                || card.optionalBoolean(Attributes.SATYR_STORED_COMBAT_CARD, false)
                || card.optionalBoolean(
                net.vekn.vtes.cards.library.master.MasterShard1StubHelpersB.BLESSING_OF_THE_BEAST_STORED_FLAG,
                false));
    }

    /**
     * Returns the current lifecycle state of this action.
     *
     * @return the action state
     */
    public GameActionState state() {
        return optionalEnum(Attributes.ACTION_STATE, GameActionState.class, GameActionState.INITIALIZING);
    }

    /**
     * Sets the lifecycle state of this action.
     *
     * @param state the new action state, must not be null
     * @throws EngineInvalidArgumentException if {@code state} is null
     */
    public void setState(GameActionState state) {
        TraceContext context = TraceContext.of(this, "setState")
                .argument("state", state)
                .requireNonNull(state, "GameActionState is null")
                .enter();
        set(Attributes.ACTION_STATE, state);
        context.leave();
    }

    /**
     * Returns the zero-based index of the argument currently being gathered.
     *
     * @return argument index
     */
    public int currentArgumentIndex() {
        return optionalInteger(Attributes.CURRENT_ARGUMENT_INDEX, 0);
    }

    /**
     * Returns the {@link GameActionArgument} currently expected by this action, if
     * gathering arguments.
     *
     * @return optional current argument definition
     */
    public Optional<GameActionArgument> currentArgument() {
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return Optional.empty();
        }
        GameActionDefinition def = definition();
        int idx = currentArgumentIndex();
        if (idx >= 0 && idx < def.arguments().size()) {
            return Optional.of(def.arguments().get(idx));
        }
        return Optional.empty();
    }

    /**
     * Returns the name of the argument currently expected by this action.
     *
     * @return optional current argument name
     */
    public Optional<String> currentArgumentName() {
        return currentArgument().map(GameActionArgument::name);
    }

    /**
     * Returns the unmodifiable list of argument definitions remaining to be
     * gathered.
     *
     * @return list of remaining argument definitions
     */
    public List<GameActionArgument> remainingArguments() {
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return List.of();
        }
        GameActionDefinition def = definition();
        int idx = currentArgumentIndex();
        if (idx >= def.arguments().size()) {
            return List.of();
        }
        return Collections.unmodifiableList(def.arguments().subList(idx, def.arguments().size()));
    }

    /**
     * Returns the list of argument names remaining to be gathered.
     *
     * @return list of remaining argument names
     */
    public List<String> remainingArgumentNames() {
        return remainingArguments().stream().map(GameActionArgument::name).toList();
    }

    /**
     * Returns {@code true} if this action is ready for evaluation or has already
     * resolved.
     *
     * @return {@code true} if ready or resolved; {@code false} otherwise
     */
    public boolean isReady() {
        return state() == GameActionState.READY || state() == GameActionState.RESOLVED;
    }

    /**
     * Alias for {@link #isReady()}.
     *
     * @return {@code true} if complete
     */
    public boolean isComplete() {
        return isReady();
    }

    /**
     * Validates and sets an argument value on this action, advancing the state
     * machine if valid.
     *
     * @param argumentName the expected argument name, must not be null
     * @param value        the serialized value, must not be null
     * @return {@code true} if the argument value was valid and used, {@code false}
     * otherwise
     * @throws EngineInvalidArgumentException if
     *                                        {@code argumentName}
     *                                        or {@code value} is
     *                                        null,
     *                                        if this action is not
     *                                        gathering arguments,
     *                                        if no further
     *                                        arguments are
     *                                        expected, or if
     *                                        {@code argumentName}
     *                                        does not match the
     *                                        expected argument
     */
    public boolean handleArgument(String argumentName, String value) {
        TraceContext context = TraceContext.of(this, "handleArgument")
                .argument("argumentName", argumentName)
                .argument("value", value)
                .requireNonNull(argumentName, "ArgumentName is null")
                .requireNonNull(value, "Value is null");
        return acceptValidatedArgument(context, argumentName, value, arg -> arg.validate(this, value));
    }

    /**
     * Validates and sets a structured {@link net.vekn.vtes.messages.ArgumentValue} on this action,
     * storing its canonical string representation and advancing the state machine if valid.
     *
     * @param argumentName  the expected argument name, must not be null
     * @param argumentValue the typed client answer, must not be null
     * @return {@code true} if the typed value was valid and accepted, {@code false} otherwise
     * @throws EngineInvalidArgumentException if inputs are null, the action is not gathering
     *                                        arguments, or {@code argumentName} mismatches
     */
    public boolean handleArgument(
            String argumentName,
            net.vekn.vtes.messages.ArgumentValue argumentValue) {
        TraceContext context = TraceContext.of(this, "handleArgumentTyped")
                .argument("argumentName", argumentName)
                .argument("argumentValue", argumentValue)
                .requireNonNull(argumentName, "ArgumentName is null")
                .requireNonNull(argumentValue, "ArgumentValue is null");
        return acceptValidatedArgument(
                context,
                argumentName,
                argumentValue.toCanonicalString(),
                arg -> arg.validate(this, argumentValue));
    }

    private boolean acceptValidatedArgument(
            TraceContext context,
            String argumentName,
            String canonicalValue,
            java.util.function.Predicate<GameActionArgument> validator) {
        context.enter();
        context.require(() -> state() == GameActionState.GATHERING_ARGUMENTS,
                "GameAction is not gathering arguments. Current state: ${this.actionState}");

        Optional<GameActionArgument> currentArgOpt = currentArgument();
        context.require(() -> currentArgOpt.isPresent(), "No further arguments expected for this action.");

        GameActionArgument currentArg = currentArgOpt.get();
        String expectedArg = currentArg.name();
        context.argument("expectedArg", expectedArg);
        context.require(() -> expectedArg.equals(argumentName),
                "Expected argument '${expectedArg}' but received '${argumentName}'");
        if (!validator.test(currentArg)) {
            return context.leave(false);
        }
        if ((Attributes.TARGET_MINION.equals(argumentName)
                || Attributes.TARGET_MINION_2.equals(argumentName)
                || Attributes.TARGET_CARD.equals(argumentName)
                || Attributes.TARGET_CARD_2.equals(argumentName))
                && canonicalValue != null && !canonicalValue.isBlank()) {
            for (String rawToken : canonicalValue.split(",")) {
                String token = rawToken.trim();
                if (token.isEmpty()) {
                    continue;
                }
                try {
                    UUID targetId = UUID.fromString(token);
                    boolean blocked = game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .findFirst()
                            .map(v -> net.vekn.vtes.cards.CardRequirements.isBlockedByTargetingImmunity(this, v))
                            .orElse(false);
                    if (blocked) {
                        return context.leave(false);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Non-UUID argument handled by validator
                }
            }
        }
        set(argumentName, canonicalValue);
        clearArgumentPrompt();
        set(Attributes.CURRENT_ARGUMENT_INDEX, currentArgumentIndex() + 1);
        advanceStateMachine();
        return context.leave(true);
    }

    /**
     * Evaluates the action state machine, transitioning to
     * {@link GameActionState#READY} (or opening a cancel window)
     * when all arguments have been gathered.
     */
    public void advanceStateMachine() {
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return;
        }
        List<GameActionArgument> args = definition().arguments();
        int idx = currentArgumentIndex();
        while (idx < args.size() && !args.get(idx).isApplicable(this)) {
            idx++;
            set(Attributes.CURRENT_ARGUMENT_INDEX, idx);
        }
        if (idx >= args.size()) {
            clearArgumentPrompt();
            optionalId(Attributes.ACTION_LOG_ID).ifPresent(game()::markDirty);
            optionalId(Attributes.PLAYED_FROM_HAND_CARD).ifPresent(game()::markDirty);
            String defId = definition().id();
            boolean nonCancellableCardlessAction = actionType() == GameActionType.ACTION
                    && (StandardGameActions.BLEED.equals(defId)
                    || StandardGameActions.HUNT.equals(defId)
                    || StandardGameActions.GO_ANARCH.equals(defId))
                    && (providerId().isEmpty() || providerId().equals(subjectId()));
            boolean inPlayEffectAbility = (actionType() == GameActionType.REACTION
                    || actionType() == GameActionType.MODIFIER
                    || actionType() == GameActionType.COMBAT
                    || actionType() == GameActionType.MASTER)
                    && optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()
                    && provider().map(View::isInPlay).orElse(false);
            boolean playedFromSatyr = optionalBoolean("playedFromSatyr", false);
            if (actionType() == GameActionType.USE
                    || actionType() == GameActionType.REFERENDUM
                    || actionType() == GameActionType.PAY_COST
                    || nonCancellableCardlessAction
                    || inPlayEffectAbility
                    || playedFromSatyr) {
                optionalId(Attributes.ACTION_LOG_ID).ifPresent(game()::markDirty);
                setState(GameActionState.READY);
                game().queue().pushFirst(Events.gameActionFinalize(id()));
            } else {
                optionalId(Attributes.ACTION_LOG_ID).ifPresent(game()::markDirty);
                game().view().enrichActionLogFromArguments(this);
                game().view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.gameActionAsPlayed(
                        id(), subjectId().orElse(null)));
                if (state() == GameActionState.CANCELLED) {
                    game().queue().pushFirst(Events.gameActionFinalize(id()));
                } else {
                    game().view().openCancelWindow(this);
                }
            }
        } else {
            evaluateCurrentArgument();
        }
    }

    /**
     * Marks this action as cancelled.
     */
    public void cancel() {
        clearArgumentPrompt();
        setState(GameActionState.CANCELLED);
    }

    /**
     * Returns {@code true} if this action is currently in {@link GameActionState#GATHERING_ARGUMENTS}
     * and may be cancelled by its controller before any arguments are revealed.
     *
     * @return {@code true} when cancellable during argument gathering
     */
    public boolean isCancellableDuringArguments() {
        return state() == GameActionState.GATHERING_ARGUMENTS
                && optionalBoolean(Attributes.CANCELLABLE_DURING_ARGUMENTS, false)
                && game().view().currentWindow() != GameWindow.CANCEL_WINDOW
                && currentArgumentIndex() < definition().arguments().size();
    }

    /**
     * Cancels this action while in {@link GameActionState#GATHERING_ARGUMENTS}, rolling back any
     * card moved from {@link Region#HAND} to {@link Region#AS_IS_PLAYED}, spent master phase
     * actions, delayed replacements, action log entries, and removing the action from the stack.
     *
     * @throws net.vekn.vtes.exceptions.EngineInvalidArgumentException if the action cannot be
     *                                                                 cancelled during arguments
     */
    public void cancelDuringArguments() {
        TraceContext context = TraceContext.of(this, "cancelDuringArguments").enter();
        context.require(this::isCancellableDuringArguments,
                "GameAction cannot be cancelled during arguments in state ${this.actionState}");
        clearArgumentPrompt();
        optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                .flatMap(cardId -> game().views().filter(v -> cardId.equals(v.id())).findFirst())
                .ifPresent(card -> {
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED) {
                        card.moveTo(Region.HAND);
                        if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                            card.controller().reconcile();
                        }
                    }
                });
        if (optionalBoolean(Attributes.MASTER_ACTION_SPENT, false)
                && controller() instanceof PlayerView player) {
            player.set(Attributes.MASTER_ACTIONS, player.masterActions() + 1);
        }
        if (optionalBoolean(Attributes.OUT_OF_TURN_MASTER_FLAGGED, false)
                && controller() instanceof PlayerView player) {
            player.set(Attributes.OUT_OF_TURN_MASTER_USED, (String) null);
        }
        if (optionalBoolean(Attributes.SYNESIOS_OOT_ARMED, false)
                && controller() instanceof PlayerView player) {
            game().views()
                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> "201331".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(syn -> syn.set(Attributes.SYNESIOS_OOT_READY, (String) null));
        }
        UUID playedCardId = optionalId(Attributes.PLAYED_FROM_HAND_CARD).orElse(null);
        if (controller() instanceof PlayerView player) {
            boolean hadDelayed = false;
            if (optionalBoolean(Attributes.DELAYED_REPLACEMENT_ADDED, false)) {
                Phase until = definition().delayedReplacementUntil();
                if (until == null && optionalBoolean(Attributes.MINOR_CURSE_DISCARD_DELAY, false)) {
                    until = Phase.DISCARD;
                }
                if (until != null) {
                    player.removeDelayedReplacement(until, playedCardId);
                    hadDelayed = true;
                }
            }
            String condKey = optionalString(Attributes.DELAYED_CONDITION_REPLACEMENT_KEY).orElse(null);
            if (condKey != null && !condKey.isBlank()) {
                player.removeDelayedConditionReplacement(condKey, playedCardId);
                hadDelayed = true;
            }
            if (optionalBoolean(Attributes.DELAYED_END_OF_TURN_REPLACEMENT_ADDED, false)) {
                player.removeDelayedEndOfTurnReplacement(playedCardId);
                hadDelayed = true;
            }
            if (optionalBoolean(Attributes.DELAYED_ACTION_REPLACEMENT_ADDED, false)) {
                player.removeDelayedActionReplacement(playedCardId);
                hadDelayed = true;
            }
            if (optionalBoolean(Attributes.DELAYED_COMBAT_REPLACEMENT_ADDED, false)) {
                if (!optionalBoolean(Attributes.EXTERNAL_COMBAT_DELAY_APPLIED, false)) {
                    player.removeDelayedCombatReplacement(playedCardId);
                }
                hadDelayed = true;
            }
            if (optionalBoolean(Attributes.DELAYED_HAGAR_REPLACEMENT_ADDED, false)) {
                player.removeDelayedHagarReplacement(playedCardId);
                hadDelayed = true;
            }
            if (!hadDelayed && playedCardId != null) {
                player.removePendingDrawContextForCard(playedCardId);
            }
        }
        optionalId(Attributes.ACTION_LOG_ID).ifPresent(logId -> {
            if (game().view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                    .map(logId::equals)
                    .orElse(false)) {
                game().view().set(Attributes.CURRENT_ACTION_LOG_ID, (UUID) null);
            }
            game().view().clearCurrentMasterLogIfMatches(logId);
            game().views()
                    .filter(v -> logId.equals(v.id()))
                    .findFirst()
                    .ifPresent(ignored -> game().removeEntity(logId));
        });
        boolean stackEmpty = game().removeGameAction(this);
        if (!stackEmpty) {
            game().view().currentGameAction().ifPresent(parent -> {
                if (game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                        && game().view().priorityPlayerId().isEmpty()) {
                    parent.optionalId(Attributes.PRIORITY_PLAYER)
                            .ifPresent(game().view()::setPriorityPlayer);
                }
            });
        }
        context.leave();
    }

    /**
     * Cancels the parent action of this action in the nested action stack, if
     * present.
     */
    public void cancelParent() {
        GameActionView p = parent();
        if (p != null) {
            p.set(Attributes.CANCELING_PLAYER, controllerId());
            p.cancel();
        }
    }

    /**
     * Evaluates the currently active argument against this action. When a legacy
     * validator-only target argument does not explicitly populate an
     * {@link ArgumentPromptSpec}, derives a single-selection
     * {@link ArgumentPromptSpec.EntityChoiceSpec} from all matching entities that pass
     * the argument validator so clients can highlight candidates and confirm targets
     * directly on the table.
     */
    public void evaluateCurrentArgument() {
        currentArgument().ifPresent(arg -> {
            arg.evaluate(this);
            if (argumentPromptSpec().isEmpty()) {
                deriveFallbackEntityChoiceSpec(arg).ifPresent(this::setArgumentPrompt);
            }
            String overrideLabel = arg.targetActionLabel();
            net.vekn.vtes.client.ClientLocalizedText overrideI18n = arg.targetActionLabelI18n();
            if (overrideLabel != null || overrideI18n != null) {
                argumentPromptSpec()
                        .filter(net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec.class::isInstance)
                        .map(net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec.class::cast)
                        .filter(spec -> spec.targetActionLabel() == null && spec.targetActionLabelI18n() == null)
                        .ifPresent(spec -> {
                            UUID promptedPlayer = optionalId(Attributes.ARGUMENT_PROMPT_PLAYER).orElse(null);
                            setArgumentPrompt(spec.withTargetActionLabel(overrideLabel, overrideI18n), promptedPlayer);
                        });
            }
        });
    }

    private Optional<ArgumentPromptSpec.EntityChoiceSpec> deriveFallbackEntityChoiceSpec(GameActionArgument arg) {
        GameActionArgument unwrapped = arg.unwrap();
        if (unwrapped instanceof EntityChoiceArgument
                || unwrapped instanceof NumberRangeArgument
                || unwrapped instanceof AllocationArgument
                || unwrapped instanceof OptionChoiceArgument) {
            return Optional.empty();
        }
        String argName = arg.name();
        List<EntityType> entityTypes = fallbackEntityTypesForArgument(argName);
        if (entityTypes.isEmpty()) {
            return Optional.empty();
        }
        boolean checkMinionImmunity = Attributes.TARGET_MINION.equals(argName)
                || Attributes.TARGET_MINION_2.equals(argName)
                || Attributes.TARGET_CARD.equals(argName)
                || Attributes.TARGET_CARD_2.equals(argName);
        List<UUID> candidateIds = List.copyOf(new LinkedHashSet<>(game().views()
                .filter(v -> entityTypes.contains(v.type()))
                .filter(v -> !checkMinionImmunity
                        || !net.vekn.vtes.cards.CardRequirements.isBlockedByTargetingImmunity(this, v))
                .filter(v -> arg.validate(this, v.id().toString()))
                .map(View::id)
                .toList()));
        return Optional.of(new ArgumentPromptSpec.EntityChoiceSpec(entityTypes, null, candidateIds, 1, 1));
    }

    private static List<EntityType> fallbackEntityTypesForArgument(String argName) {
        if (argName == null) {
            return List.of();
        }
        return switch (argName) {
            case Attributes.TARGET_PLAYER -> List.of(EntityType.PLAYER);
            case Attributes.TARGET_MINION, Attributes.TARGET_MINION_2 -> List.of(EntityType.CARD, EntityType.MINION);
            case Attributes.TARGET_CARD, Attributes.TARGET_CARD_2,
                 Attributes.EQUIPMENT_CARD, Attributes.DISCIPLINE_CARD -> List.of(EntityType.CARD);
            case Attributes.TARGET -> List.of(EntityType.PLAYER, EntityType.CARD, EntityType.MINION);
            default -> List.of();
        };
    }

    /**
     * Persists a structured argument prompt specification on this action for projection to the
     * action controller.
     *
     * @param spec evaluated prompt specification, or {@code null} to clear
     */
    public void setArgumentPrompt(net.vekn.vtes.client.ArgumentPromptSpec spec) {
        setArgumentPrompt(spec, null);
    }

    /**
     * Persists a structured argument prompt specification on this action targeting a specific player.
     *
     * @param spec             evaluated prompt specification, or {@code null} to clear
     * @param promptedPlayerId player entity UUID expected to answer, or {@code null} to default to controller
     */
    public void setArgumentPrompt(net.vekn.vtes.client.ArgumentPromptSpec spec, UUID promptedPlayerId) {
        if (spec == null) {
            clearArgumentPrompt();
            return;
        }
        try {
            String json = game().objectMapper().writeValueAsString(spec);
            set(Attributes.ARGUMENT_PROMPT_SPEC, json);
            set(Attributes.ARGUMENT_PROMPT_PLAYER, promptedPlayerId != null ? promptedPlayerId.toString() : null);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw TraceContext.of(this, "setArgumentPrompt")
                    .serialization("Failed to serialize ArgumentPromptSpec")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Clears any currently stored structured argument prompt metadata from this action entity.
     */
    public void clearArgumentPrompt() {
        set(Attributes.ARGUMENT_PROMPT_SPEC, (String) null);
        set(Attributes.ARGUMENT_PROMPT_PLAYER, (String) null);
    }

    /**
     * Returns the deserialized {@link net.vekn.vtes.client.ArgumentPromptSpec} evaluated for the
     * current argument, if present.
     *
     * @return optional evaluated prompt specification
     */
    public Optional<net.vekn.vtes.client.ArgumentPromptSpec> argumentPromptSpec() {
        return optionalString(Attributes.ARGUMENT_PROMPT_SPEC).map(json -> {
            try {
                return game().objectMapper().readValue(json, net.vekn.vtes.client.ArgumentPromptSpec.class);
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                throw TraceContext.of(this, "argumentPromptSpec")
                        .serialization("Failed to deserialize ArgumentPromptSpec")
                        .cause(e)
                        .build();
            }
        });
    }

    /**
     * Returns the entity UUID of the player expected to answer the current argument prompt
     * (defaults to {@link #controllerId()} when no override is stored).
     *
     * @return prompted player entity UUID
     */
    public UUID argumentPromptPlayerId() {
        return optionalId(Attributes.ARGUMENT_PROMPT_PLAYER).orElseGet(this::controllerId);
    }

    @Override
    public View owner() {
        return game().getView(ownerId());
    }

    @Override
    public View controller() {
        return game().getView(controllerId());
    }

    /**
     * Returns the UUID of the subject entity performing or affected by this action.
     *
     * @return optional subject UUID
     */
    public Optional<UUID> subjectId() {
        return optionalId(Attributes.SUBJECT);
    }

    /**
     * Resolves and returns the subject view.
     *
     * @return optional subject view
     */
    public Optional<View> subject() {
        return subjectId().map(game()::getView);
    }

    /**
     * Sets the subject entity identifier.
     *
     * @param subjectId the subject UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code subjectId} is null
     */
    public void setSubject(UUID subjectId) {
        TraceContext.of(this, "setSubject")
                .argument("subjectId", subjectId)
                .requireNonNull(subjectId, "SubjectId is null");
        set(Attributes.SUBJECT, subjectId);
    }

    /**
     * Returns the optional UUID of the provider entity (such as a hand card) supplying this action.
     *
     * @return optional provider UUID
     */
    public Optional<UUID> providerId() {
        return optionalId(Attributes.PROVIDER);
    }

    /**
     * Resolves and returns the provider entity view supplying this action.
     *
     * @return optional provider view
     */
    public Optional<View> provider() {
        return providerId().map(game()::getView);
    }

    /**
     * Sets the provider entity identifier supplying this action.
     *
     * @param providerId the provider UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code providerId} is null
     */
    public void setProvider(UUID providerId) {
        TraceContext.of(this, "setProvider")
                .argument("providerId", providerId)
                .requireNonNull(providerId, "ProviderId is null");
        set(Attributes.PROVIDER, providerId);
    }

    /**
     * Resolves and returns the parent {@link GameActionView} in the nested action
     * stack, or {@code null} if root.
     *
     * @return the parent action view, or null
     */
    public GameActionView parent() {
        return optionalId(Attributes.PARENT)
                .map(id -> game().getView(id, GameActionView.class))
                .orElse(null);
    }

    /**
     * Sets the parent action identifier in the nested action stack.
     *
     * @param parentActionId the parent action UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code parentActionId} is null
     */
    public void setParent(UUID parentActionId) {
        TraceContext.of(this, "setParent")
                .argument("parentActionId", parentActionId)
                .requireNonNull(parentActionId, "ParentActionId is null");
        set(Attributes.PARENT, parentActionId);
    }

    @Override
    public void reconcile() {
        super.reconcile();
        this.definition = resolveDefinition();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME_ACTION);
    }

    /**
     * Fluent builder for constructing and registering {@link GameActionView}
     * instances.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private UUID ownerId;
        private UUID controllerId;
        private UUID parentId;
        private UUID providerId;
        private String gameActionId;
        private final Map<String, String> attributes = new HashMap<>();

        /**
         * Constructs a new builder for {@link GameActionView}.
         */
        public Builder() {
        }

        /**
         * Sets the target game instance.
         *
         * @param game the game, must not be null
         * @return this builder
         * @throws NullPointerException if {@code game} is null
         */
        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        /**
         * Sets the action entity UUID.
         *
         * @param id the action entity UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(UUID id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Sets the owner player UUID.
         *
         * @param ownerId the owner player UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code ownerId} is null
         */
        public Builder ownerId(UUID ownerId) {
            this.ownerId = Objects.requireNonNull(ownerId, "OwnerId is null");
            return this;
        }

        /**
         * Sets the controller player UUID.
         *
         * @param controllerId the controller player UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code controllerId} is null
         */
        public Builder controllerId(UUID controllerId) {
            this.controllerId = Objects.requireNonNull(controllerId, "ControllerId is null");
            return this;
        }

        /**
         * Sets the parent action UUID for nested actions.
         *
         * @param parentId the parent action UUID
         * @return this builder
         */
        public Builder parentId(UUID parentId) {
            this.parentId = parentId;
            return this;
        }

        /**
         * Sets the provider entity identifier (such as a played card) for this action.
         *
         * @param providerId the provider entity UUID
         * @return this builder
         */
        public Builder providerId(UUID providerId) {
            this.providerId = providerId;
            return this;
        }

        /**
         * Sets the action definition identifier string.
         *
         * @param gameActionId the action definition ID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code gameActionId} is null
         */
        public Builder gameActionId(String gameActionId) {
            this.gameActionId = Objects.requireNonNull(gameActionId, "GameActionId is null");
            return this;
        }

        /**
         * Sets an attribute on the action entity.
         *
         * @param name  attribute name, must not be null
         * @param value attribute value, must not be null
         * @return this builder
         * @throws NullPointerException if {@code name} or {@code value} is null
         */
        public Builder attribute(String name, Object value) {
            Objects.requireNonNull(name, "Attribute name is null");
            Objects.requireNonNull(value, "Attribute value is null");
            this.attributes.put(name, value.toString());
            return this;
        }

        /**
         * Builds, registers, and initializes the {@link GameActionView}.
         *
         * @return the constructed game action view
         * @throws IllegalStateException        if {@code game} is null
         * @throws EngineNoSuchElementException if action definition cannot be found
         */
        public GameActionView build() {
            if (game == null) {
                throw new IllegalStateException("Game is null");
            }
            UUID entityId = id != null ? id : UUID.randomUUID();
            TraceContext context = TraceContext.of(game, "GameActionView.Builder.build")
                    .argument("gameActionId", gameActionId);
            if (gameActionId == null || gameActionId.isEmpty()) {
                throw context.noSuchElement("GameActionDefinition is missing").build();
            }
            try {
                game.gameActionDefinitions().byId(gameActionId);
            } catch (NoSuchElementException e) {
                throw context.noSuchElement("GameActionDefinition '${gameActionId}' not found")
                        .cause(e)
                        .build();
            }

            UUID resolvedOwner = ownerId != null ? ownerId : (controllerId != null ? controllerId : game.id());
            UUID resolvedController = controllerId != null ? controllerId : resolvedOwner;

            Entity.Builder entityBuilder = Entity.builder()
                    .id(entityId)
                    .type(EntityType.GAME_ACTION)
                    .attributes(attributes)
                    .attribute(Attributes.OWNER, resolvedOwner)
                    .attribute(Attributes.CONTROLLER, resolvedController)
                    .attribute(Attributes.GAME_ACTION_ID, gameActionId)
                    .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                    .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0");

            if (parentId != null) {
                entityBuilder.attribute(Attributes.PARENT, parentId.toString());
            }
            if (providerId != null) {
                entityBuilder.attribute(Attributes.PROVIDER, providerId.toString());
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);

            GameActionView view = game.getView(entityId, GameActionView.class);
            view.initGameAction();
            return view;
        }
    }
}
