package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.BlockRestrictionPredicate;
import net.vekn.vtes.effects.GameActionArgument;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.ResolveActionEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;

/**
 * View projection representing an active minion action declared during the
 * minion phase.
 * <p>
 * Holds all serialized action context (originating definition, card ID, source
 * card, acting minion,
 * gathered arguments, current blocker state, blocking order, and impulse
 * tracking), evaluates dynamic
 * stealth/intercept/bleed/hunt modifiers from attached
 * {@link ActionEffectView}s, and drives the
 * strict VTES impulse ping-pong state machine across
 * {@link ActionState#SELECT_BLOCKERS}, {@link ActionState#BLOCK_ATTEMPT}, and
 * {@link ActionState#BLOCKS_DECLINED}.
 */
public class ActionView extends View {
    private static final List<String> STANDARD_TARGET_ARGUMENTS = List.of(
            Attributes.TARGET,
            Attributes.TARGET_PLAYER,
            Attributes.TARGET_MINION,
            Attributes.TARGET_CARD);

    private ActionDefinition definition;

    /**
     * Constructs a new action view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the action entity
     */
    public ActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new fluent builder for constructing an {@link ActionView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new fluent builder for constructing an {@link ActionView} bound to
     * {@code game}.
     *
     * @param game the game instance, must not be null
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Instantiates, registers, and initializes an {@link ActionView} from a
     * committed {@link GameActionType#ACTION} {@link GameActionView} and its
     * ongoing
     * {@link ActionDefinition}, locking the acting minion if required, copying
     * gathered
     * arguments, computing directedness and blocking order, setting
     * {@link Attributes#CURRENT_ACTION} on {@link GameView}, and entering
     * {@link ActionState#SELECT_BLOCKERS} (or {@link ActionState#RESOLVING}
     * immediately
     * if no eligible blocking players exist).
     *
     * @param game        the game instance, must not be null
     * @param readyAction the committed game action view, must not be null
     * @param actionDef   the ongoing minion action definition, must not be null
     * @return the initialized ongoing action view
     * @throws EngineInvalidArgumentException if {@code readyAction} is missing an
     *                                        acting minion or
     *                                        controller
     */
    public static ActionView createFrom(Game game, GameActionView readyAction, ActionDefinition actionDef) {
        Objects.requireNonNull(game, "Game is null");
        TraceContext context = TraceContext.of(game, "ActionView.createFrom")
                .argument("readyAction", readyAction)
                .argument("actionDef", actionDef)
                .requireNonNull(readyAction, "GameActionView is null")
                .requireNonNull(actionDef, "ActionDefinition is null")
                .enter();

        UUID actingMinionId = readyAction.optionalId(Attributes.ACTING_MINION)
                .or(readyAction::subjectId)
                .orElseThrow(() -> context.invalidArgument("Acting minion is missing for action").build());
        View actingMinion = game.getView(actingMinionId);
        UUID actingPlayerId = actingMinion.optionalId(Attributes.CONTROLLER)
                .or(() -> readyAction.optionalId(Attributes.CONTROLLER))
                .orElseThrow(() -> context.invalidArgument("Acting player controller is missing").build());

        View providerView = readyAction.optionalId(Attributes.PROVIDER)
                .filter(id -> !id.equals(actingMinionId))
                .flatMap(id -> findView(game, id))
                .orElse(null);
        View subjectView = readyAction.subjectId()
                .filter(id -> !id.equals(actingMinionId))
                .flatMap(id -> findView(game, id))
                .orElse(null);
        View sourceCard = providerView != null ? providerView : subjectView;
        String resolvedCardId = readyAction.definition().cardId()
                .or(() -> sourceCard != null ? sourceCard.optionalString(Attributes.CARD_ID) : Optional.empty())
                .orElse(null);

        Builder builder = builder(game)
                .actionDefinitionId(actionDef.id())
                .actingMinionId(actingMinionId)
                .actingPlayerId(actingPlayerId)
                .actionKind(actionDef.actionKind())
                .baseStealth(actionDef.baseStealth())
                .baseBleed(actionDef.baseBleed());
        if (resolvedCardId != null) {
            builder.cardId(resolvedCardId);
        }
        if (sourceCard != null) {
            builder.sourceCardId(sourceCard.id());
        }
        readyAction.effectLevel().ifPresent(builder::effectLevel);
        List<String> chosenDisciplines = readyAction.effectDisciplines();
        if (chosenDisciplines.isEmpty()) {
            chosenDisciplines = readyAction.definition().requiredDisciplines();
        }

        Set<String> copiedArgs = new LinkedHashSet<>();
        for (GameActionArgument arg : readyAction.definition().arguments()) {
            String argName = arg.name();
            readyAction.optionalString(argName).ifPresent(val -> {
                copiedArgs.add(argName);
                builder.argument(argName, val);
            });
        }
        for (String extraTargetArg : STANDARD_TARGET_ARGUMENTS) {
            if (!copiedArgs.contains(extraTargetArg)) {
                readyAction.optionalString(extraTargetArg).ifPresent(val -> {
                    copiedArgs.add(extraTargetArg);
                    builder.argument(extraTargetArg, val);
                });
            }
        }
        if (actionDef.actionKind() == ActionKind.BLEED && !copiedArgs.contains(Attributes.TARGET_PLAYER)) {
            findPlayerView(game, actingPlayerId)
                    .flatMap(actor -> actor.optionalId(Attributes.PREY))
                    .flatMap(preyId -> findPlayerView(game, preyId))
                    .filter(prey -> !prey.isOusted() && !prey.id().equals(actingPlayerId))
                    .ifPresent(prey -> {
                        copiedArgs.add(Attributes.TARGET_PLAYER);
                        builder.argument(Attributes.TARGET_PLAYER, prey.id().toString());
                    });
        }

        if (actionDef.locksActingMinion()) {
            actingMinion.set(Attributes.LOCKED, true);
        }

        ActionView actionView = builder.build();
        if (!chosenDisciplines.isEmpty()) {
            actionView.setEffectDisciplines(chosenDisciplines);
        }
        actingMinion.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, true);
        if (!readyAction.definition().isMandatory(game, sourceCard, actingMinion)) {
            game.view().set(Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN, true);
        }
        if (sourceCard != null) {
            net.vekn.vtes.effects.StandardGameActions.recordActionDisciplines(actionView, sourceCard);
        }
        if (actionDef.actionKind() == ActionKind.DIABLERIE) {
            actionView.targetMinionId()
                    .ifPresent(targetId -> net.vekn.vtes.effects.StandardGameActions
                            .recordDiablerieTargetThisTurn(actingMinion, targetId));
        }
        findPlayerView(game, actingPlayerId).ifPresent(player -> {
            int charges = player.optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0);
            if (charges > 0) {
                int remaining = charges - 1;
                player.set(Attributes.FUTURE_ACTION_STEALTH_CHARGES,
                        remaining > 0 ? String.valueOf(remaining) : null);
                actionView.set(Attributes.STEALTH, actionView.optionalInteger(Attributes.STEALTH, 0) + 1);
            }
        });
        boolean directed = actionDef.isDirected(game, actionView);
        actionView.set(Attributes.DIRECTED, directed);
        if (directed) {
            actionView.targetMinion().ifPresent(target -> {
                boolean hasShadowCloak = target.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "102281".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                if (hasShadowCloak && !CardRequirements.hasDiscipline("aus").test(game, actingMinion)) {
                    throw context.invalidArgument(
                            "Minions without Auspex cannot perform actions directed at this vampire").build();
                }
            });
        }
        int dynamicStealthDelta = actionDef.baseStealth(game, actionView) - actionDef.baseStealth();
        if (dynamicStealthDelta != 0) {
            actionView.set(Attributes.STEALTH, actionView.optionalInteger(Attributes.STEALTH, 0) + dynamicStealthDelta);
        }

        UUID targetPlayerId = actionView.effectiveTargetPlayerId().orElse(null);
        List<UUID> order = computeBlockingOrder(game, actingPlayerId, directed, targetPlayerId);
        actionView.setUuidCsv(Attributes.BLOCKING_ORDER, order);
        game.view().set(Attributes.CURRENT_ACTION, actionView.id());
        if (game.view().phase() == net.vekn.vtes.enums.Phase.MINION) {
            int count = game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) + 1;
            game.view().set(Attributes.ACTIONS_THIS_MINION_PHASE, count);
        }
        if (actionView.actionKind() == ActionKind.BLEED) {
            actingMinion.markUsedThisTurn("bleed_action");
        }
        for (View att : List.copyOf(actingMinion.attachedViews())) {
            if (att.isInPlay()
                    && !att.isContested()
                    && "101801".equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                att.optionalId(Attributes.ACTING_MINION)
                        .flatMap(casterId -> findView(game, casterId))
                        .filter(caster -> caster.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(caster -> {
                            int actorBlood = actingMinion.optionalInteger(Attributes.BLOOD, 0);
                            if (actorBlood >= 1) {
                                StandardGameActions.payBlood(actingMinion, 1);
                                int casterCap = caster.integerValue(Attributes.CAPACITY, 0).value();
                                int casterBlood = caster.optionalInteger(Attributes.BLOOD, 0);
                                if (casterCap <= 0 || casterBlood < casterCap) {
                                    caster.set(Attributes.BLOOD, casterBlood + 1);
                                }
                                String actorName = actingMinion.optionalCard().map(Card::name).orElse("Vampire");
                                String casterName = caster.optionalCard().map(Card::name).orElse("Vampire");
                                game.view().recordActionStatusLog(
                                        actingPlayerId,
                                        actingMinion.id(),
                                        "101801:blood_drain",
                                        "Slaughtering the Herd",
                                        actorName + " moved 1 blood to " + casterName);
                            }
                        });
            }
        }

        // The Guardian (201641): cannot perform directed actions unless controller controls a ready unique older Nosferatu
        if (!actingMinion.isContested()
                && "201641".equals(actingMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && actionView.isDirected()) {
            int guardCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
            boolean hasOlderUniqueNos = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && !v.id().equals(actingMinion.id())
                            && actingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && CardRequirements.hasClan("Nosferatu").test(game, v)
                            && v.optionalCard().map(Card::isUnique).orElse(false)
                            && v.integerValue(Attributes.CAPACITY, 0).value() > guardCap);
            if (!hasOlderUniqueNos) {
                game.removeEntity(actionView.id());
                game.view().clearCurrentAction();
                throw context.invalidArgument(
                        "The Guardian cannot perform directed actions without a ready unique older Nosferatu").build();
            }
        }
        // Evan Klein (201627): flip a coin when a directed action targets Evan; tails -> action fails
        if (actionView.isDirected()) {
            Optional<View> evanTarget = actionView.targetMinion()
                    .filter(t -> !t.isContested())
                    .filter(t -> "201627".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(t -> !actingPlayerId.equals(t.optionalId(Attributes.CONTROLLER).orElse(null)));
            if (evanTarget.isPresent()) {
                String forced = evanTarget.get().optionalString(Attributes.EVAN_KLEIN_FORCED_FLIP).orElse(null);
                boolean tails = forced != null
                        ? "TAILS".equalsIgnoreCase(forced)
                        : java.util.concurrent.ThreadLocalRandom.current().nextBoolean();
                if (tails) {
                    actionView.enterResolving(ActionOutcome.FAILED);
                    return context.leave(actionView);
                }
            }
        }
        if (!order.isEmpty()) {
            actionView.set(Attributes.CURRENT_BLOCKING_PLAYER, order.getFirst());
            actionView.set(Attributes.ACTION_STEP, ActionState.AS_THE_ACTION_IS_ANNOUNCED);
            actionView.set(Attributes.IMPULSE_PLAYER, actingPlayerId);
            actionView.set(Attributes.CONSECUTIVE_PASSES, 0);
            actionView.syncGameWindow();
        } else if (actionView.hasRemainingCrossTableBlockers()) {
            actionView.set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            actionView.set(Attributes.ACTION_STEP, ActionState.AS_THE_ACTION_IS_ANNOUNCED);
            actionView.set(Attributes.IMPULSE_PLAYER, actingPlayerId);
            actionView.set(Attributes.CONSECUTIVE_PASSES, 0);
            actionView.syncGameWindow();
        } else {
            actionView.enterResolving(ActionOutcome.SUCCESSFUL);
        }
        return context.leave(actionView);
    }

    private static Optional<View> findView(Game game, UUID id) {
        if (game == null || id == null) {
            return Optional.empty();
        }
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<PlayerView> findPlayerView(Game game, UUID id) {
        return findView(game, id)
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast);
    }

    private static Optional<UUID> resolveTargetEntityControllerId(Game game, ActionView action) {
        for (String key : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            Optional<UUID> controllerId = action.optionalId(key)
                    .flatMap(id -> findView(game, id))
                    .flatMap(v -> v.optionalId(Attributes.CONTROLLER));
            if (controllerId.isPresent()) {
                return controllerId;
            }
        }
        return action.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> findView(game, id))
                .filter(View::isInPlay)
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER));
    }

    private static List<UUID> computeBlockingOrder(
            Game game,
            UUID actingPlayerId,
            boolean directed,
            UUID targetPlayerId) {
        List<UUID> order = new ArrayList<>();
        if (directed) {
            if (targetPlayerId != null && !targetPlayerId.equals(actingPlayerId)) {
                findPlayerView(game, targetPlayerId)
                        .filter(p -> !p.isOusted())
                        .ifPresent(p -> order.add(p.id()));
            } else if (targetPlayerId == null) {
                PlayerView cursor = findPlayerView(game, actingPlayerId).orElse(null);
                while (cursor != null) {
                    UUID nextId = cursor.optionalId(Attributes.PREY).orElse(null);
                    if (nextId == null || nextId.equals(actingPlayerId) || order.contains(nextId)) {
                        break;
                    }
                    PlayerView next = findPlayerView(game, nextId).orElse(null);
                    if (next != null && !next.isOusted()) {
                        order.add(next.id());
                    }
                    cursor = next;
                }
            }
            return order;
        }
        findPlayerView(game, actingPlayerId).ifPresent(actor -> {
            actor.optionalId(Attributes.PREY)
                    .flatMap(id -> findPlayerView(game, id))
                    .filter(p -> !p.isOusted() && !p.id().equals(actingPlayerId))
                    .ifPresent(p -> order.add(p.id()));
            actor.optionalId(Attributes.PREDATOR)
                    .flatMap(id -> findPlayerView(game, id))
                    .filter(p -> !p.isOusted() && !p.id().equals(actingPlayerId) && !order.contains(p.id()))
                    .ifPresent(p -> order.add(p.id()));
        });
        return order;
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Returns the mandatory {@link ActionDefinition} backing this ongoing action,
     * resolving lazily if needed without mutating serialized attributes.
     *
     * @return the resolved action definition
     * @throws EngineNoSuchElementException if
     *                                      {@link Attributes#ACTION_DEFINITION_ID}
     *                                      is
     *                                      absent, blank, or not found in the
     *                                      repository
     */
    public ActionDefinition definition() {
        if (this.definition == null) {
            this.definition = resolveDefinition();
        }
        return this.definition;
    }

    /**
     * Returns the mandatory {@link ActionDefinition} identifier backing this
     * action.
     *
     * @return the action definition ID
     * @throws EngineNoSuchElementException if absent
     */
    public String actionDefinitionId() {
        return mandatoryString(Attributes.ACTION_DEFINITION_ID);
    }

    /**
     * Returns the optional static card identifier backing this action.
     *
     * @return optional static card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    /**
     * Returns the optional UUID of the physical source card backing this action.
     *
     * @return optional source card UUID
     */
    public Optional<UUID> sourceCardId() {
        return optionalId(Attributes.SOURCE_CARD);
    }

    /**
     * Resolves and returns the physical source card view backing this action, if
     * any.
     *
     * @return optional source card view
     */
    public Optional<View> sourceCard() {
        return sourceCardId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the mandatory UUID of the minion performing this action.
     *
     * @return the acting minion UUID
     * @throws EngineNoSuchElementException if {@link Attributes#ACTING_MINION} is
     *                                      absent
     */
    public UUID actingMinionId() {
        return mandatoryId(Attributes.ACTING_MINION);
    }

    /**
     * Resolves and returns the acting minion view, if currently present in the
     * game.
     *
     * @return optional acting minion view
     */
    public Optional<View> actingMinion() {
        return findView(game(), actingMinionId());
    }

    /**
     * Returns the mandatory UUID of the Methuselah controlling this action.
     *
     * @return the acting player UUID
     * @throws EngineNoSuchElementException if {@link Attributes#ACTING_PLAYER} is
     *                                      absent
     */
    public UUID actingPlayerId() {
        return mandatoryId(Attributes.ACTING_PLAYER);
    }

    /**
     * Resolves and returns the acting {@link PlayerView}, if currently present in
     * the game.
     *
     * @return optional acting player view
     */
    public Optional<PlayerView> actingPlayer() {
        return findPlayerView(game(), actingPlayerId());
    }

    /**
     * Returns the optional target Methuselah UUID stored in
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @return optional target player UUID
     */
    public Optional<UUID> targetPlayerId() {
        return optionalId(Attributes.TARGET_PLAYER);
    }

    /**
     * Resolves and returns the target {@link PlayerView}, if any.
     *
     * @return optional target player view
     */
    public Optional<PlayerView> targetPlayer() {
        return targetPlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the effective Methuselah target UUID for this action, falling back
     * to the controller of the targeted minion, card, or permanent when
     * {@link Attributes#TARGET_PLAYER} is absent.
     *
     * @return optional effective target player UUID
     */
    public Optional<UUID> effectiveTargetPlayerId() {
        return targetPlayerId().or(() -> resolveTargetEntityControllerId(game(), this));
    }

    /**
     * Returns the optional target minion UUID stored in
     * {@link Attributes#TARGET_MINION}.
     *
     * @return optional target minion UUID
     */
    public Optional<UUID> targetMinionId() {
        return optionalId(Attributes.TARGET_MINION);
    }

    /**
     * Resolves and returns the target minion view, if any.
     *
     * @return optional target minion view
     */
    public Optional<View> targetMinion() {
        return targetMinionId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the optional target card UUID stored in
     * {@link Attributes#TARGET_CARD}.
     *
     * @return optional target card UUID
     */
    public Optional<UUID> targetCardId() {
        return optionalId(Attributes.TARGET_CARD);
    }

    /**
     * Resolves and returns the target card view, if any.
     *
     * @return optional target card view
     */
    public Optional<View> targetCard() {
        return targetCardId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the ordered list of argument names captured on this action.
     *
     * @return unmodifiable list of argument names
     */
    public List<String> argumentNames() {
        return parseCsv(optionalString(Attributes.ARGUMENTS).orElse(null));
    }

    /**
     * Returns the optional serialized value of the named action argument.
     *
     * @param name the argument attribute name, must not be null
     * @return optional serialized argument value
     * @throws EngineInvalidArgumentException if {@code name} is null
     */
    public Optional<String> argument(String name) {
        TraceContext.of(this, "argument")
                .argument("name", name)
                .requireNonNull(name, "Argument name is null");
        return optionalString(name);
    }

    /**
     * Returns the semantic {@link ActionKind} of this action.
     *
     * @return the action kind, defaulting to {@link ActionKind#OTHER}
     */
    public ActionKind actionKind() {
        return optionalEnum(Attributes.ACTION_KIND, ActionKind.class, ActionKind.OTHER);
    }

    /**
     * Returns {@code true} if this action is directed at another Methuselah.
     *
     * @return {@code true} if directed; {@code false} if undirected
     */
    public boolean isDirected() {
        return optionalBoolean(Attributes.DIRECTED, false);
    }

    /**
     * Returns the current {@link ActionState} step of this action.
     *
     * @return current action state, defaulting to {@link ActionState#DECLARED}
     */
    public ActionState state() {
        return optionalEnum(Attributes.ACTION_STEP, ActionState.class, ActionState.DECLARED);
    }

    /**
     * Returns the resolved {@link ActionOutcome}, if the action has entered
     * resolution.
     *
     * @return optional action outcome
     */
    public Optional<ActionOutcome> outcome() {
        return optionalEnum(Attributes.ACTION_OUTCOME, ActionOutcome.class);
    }

    /**
     * Returns the optional UUID of the minion currently attempting to block this
     * action.
     *
     * @return optional blocking minion UUID
     */
    public Optional<UUID> blockingMinionId() {
        return optionalId(Attributes.BLOCKING_MINION);
    }

    /**
     * Resolves and returns the currently blocking minion view, if any.
     *
     * @return optional blocking minion view
     */
    public Optional<View> blockingMinion() {
        return blockingMinionId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the monotonic block attempt counter for this action ({@code 0} before
     * the first
     * block declaration).
     *
     * @return block attempt number
     */
    public int blockAttempt() {
        return optionalInteger(Attributes.BLOCK_ATTEMPT, 0);
    }

    /**
     * Returns the list of minion UUIDs whose block attempts failed (or were ended
     * involuntarily / completed combat) during this action. Minions that
     * voluntarily ceased blocking via {@link #ceaseBlock(UUID)} are not recorded
     * here and may declare another block attempt.
     *
     * @return unmodifiable list of attempted blocker UUIDs
     */
    public List<UUID> attemptedBlockerIds() {
        return parseUuidCsv(optionalString(Attributes.ATTEMPTED_BLOCKERS).orElse(null));
    }

    /**
     * Returns {@code true} if the specified minion has already failed a block
     * attempt (or had a block attempt ended involuntarily) during this action.
     *
     * @param minionId the candidate minion UUID
     * @return {@code true} if disqualified from further block attempts on this action
     */
    public boolean hasAttemptedBlock(UUID minionId) {
        return minionId != null && attemptedBlockerIds().contains(minionId);
    }

    /**
     * Returns the ordered list of eligible normal blocking Methuselah UUIDs.
     *
     * @return unmodifiable blocking player order
     */
    public List<UUID> blockingOrder() {
        return parseUuidCsv(optionalString(Attributes.BLOCKING_ORDER).orElse(null));
    }

    /**
     * Returns the ordered list of Methuselah UUIDs who have already declined to
     * block this action since declaration or the most recent bleed redirection.
     *
     * @return unmodifiable list of declined blocking player UUIDs
     */
    public List<UUID> declinedBlockPlayerIds() {
        return parseUuidCsv(optionalString(Attributes.DECLINED_BLOCK_PLAYERS).orElse(null));
    }

    /**
     * Tests whether {@code playerId} has already finalized declining to block this
     * action.
     *
     * @param playerId the Methuselah UUID to check
     * @return {@code true} if {@code playerId} has already declined blocks
     */
    public boolean hasDeclinedBlocks(UUID playerId) {
        return playerId != null && declinedBlockPlayerIds().contains(playerId);
    }

    /**
     * Tests whether {@code playerId} belongs to the normal (Tier-1) blocking order
     * for this action.
     *
     * @param playerId the Methuselah UUID to check
     * @return {@code true} if {@code playerId} is in {@link #blockingOrder()}
     */
    public boolean isNormalBlockingPlayer(UUID playerId) {
        return playerId != null && blockingOrder().contains(playerId);
    }

    /**
     * Tests whether all normal blockers have declined and the action is currently
     * in
     * Tier-2 cross-table block selection.
     *
     * @return {@code true} if in {@link ActionState#SELECT_BLOCKERS} with no active
     *         blocker and no Tier-1 current blocking player
     */
    public boolean isCrossTableBlockWindowOpen() {
        return state() == ActionState.SELECT_BLOCKERS
                && blockingMinionId().isEmpty()
                && currentBlockingPlayerId().isEmpty();
    }

    /**
     * Tests whether {@code minionId} has been woken for this action by an attached
     * wake effect.
     *
     * @param minionId the minion UUID to check
     * @return {@code true} if an attached effect with
     *         {@link ActionEffectDefinition#wakesSubject()} targets
     *         {@code minionId}
     */
    public boolean isAwakeForAction(UUID minionId) {
        return minionId != null && attachedEffects().stream()
                .anyMatch(effect -> effect.definition().wakesSubject()
                        && Optional.of(minionId).equals(
                                effect.optionalId(Attributes.TARGET_MINION).or(effect::subjectId)));
    }

    /**
     * Tests whether {@code candidateMinion} has an innate passive card ability
     * allowing it to declare a cross-table block against this action.
     *
     * @param candidateMinion the candidate blocking minion view
     * @return {@code true} if a passive card predicate permits cross-table blocking
     */
    public boolean allowsPassiveCrossTableBlock(View candidateMinion) {
        return candidateMinion != null && candidateMinion.optionalCard()
                .map(card -> card.allowsCrossTableBlock(game(), this, candidateMinion))
                .orElse(false);
    }

    /**
     * Tests whether {@code playerId} currently has the procedural opportunity to
     * declare a block during {@link ActionState#SELECT_BLOCKERS} (ignoring
     * minion-level eligibility checks).
     *
     * @param playerId the candidate blocking player UUID
     * @return {@code true} if {@code playerId} is eligible to declare a block
     */
    public boolean canPlayerDeclareBlock(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId()) || hasDeclinedBlocks(playerId)) {
            return false;
        }
        if (state() != ActionState.SELECT_BLOCKERS || blockingMinionId().isPresent()) {
            return false;
        }
        return currentBlockingPlayerId()
                .map(playerId::equals)
                .orElse(true);
    }

    /**
     * Tests whether {@code playerId} is eligible to issue a {@code DeclineBlocks}
     * command in the current state.
     *
     * @param playerId the player UUID declining blocks
     * @return {@code true} if {@code playerId} may decline blocks now
     */
    public boolean canPlayerDeclineBlocks(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId()) || hasDeclinedBlocks(playerId)) {
            return false;
        }
        ActionState current = state();
        if (current == ActionState.BLOCK_ATTEMPT) {
            return Optional.of(playerId).equals(currentBlockingPlayerId());
        }
        if (current == ActionState.SELECT_BLOCKERS) {
            return currentBlockingPlayerId().isEmpty()
                    || Optional.of(playerId).equals(currentBlockingPlayerId());
        }
        return false;
    }

    /**
     * Returns the ordered active-player impulse ring for the current action state.
     *
     * @return unmodifiable list of active Methuselah UUIDs in impulse pass order
     */
    public List<UUID> impulseOrder() {
        List<UUID> order = new ArrayList<>();
        UUID actorId = actingPlayerId();
        if (state() == ActionState.BLOCK_ATTEMPT || state() == ActionState.ACTION_BLOCKED) {
            currentBlockingPlayerId().ifPresent(id -> addIfActive(order, id));
            addIfActive(order, actorId);
        } else {
            addIfActive(order, actorId);
            if (isDirected()) {
                effectiveTargetPlayerId().ifPresent(id -> addIfActive(order, id));
            } else {
                findPlayerView(game(), actorId).ifPresent(actor -> {
                    actor.optionalId(Attributes.PREY).ifPresent(id -> addIfActive(order, id));
                    actor.optionalId(Attributes.PREDATOR).ifPresent(id -> addIfActive(order, id));
                });
            }
        }
        for (UUID activeId : activePlayersClockwiseFrom(actorId)) {
            if (!order.contains(activeId)) {
                order.add(activeId);
            }
        }
        return Collections.unmodifiableList(order);
    }

    /**
     * Returns the optional UUID of the Methuselah currently invited to block or
     * respond.
     *
     * @return optional current blocking player UUID
     */
    public Optional<UUID> currentBlockingPlayerId() {
        return optionalId(Attributes.CURRENT_BLOCKING_PLAYER);
    }

    /**
     * Resolves and returns the current blocking {@link PlayerView}, if any.
     *
     * @return optional current blocking player view
     */
    public Optional<PlayerView> currentBlockingPlayer() {
        return currentBlockingPlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the optional UUID of the Methuselah currently holding action impulse.
     *
     * @return optional impulse player UUID
     */
    public Optional<UUID> impulsePlayerId() {
        return optionalId(Attributes.IMPULSE_PLAYER);
    }

    /**
     * Resolves and returns the {@link PlayerView} currently holding action impulse,
     * if any.
     *
     * @return optional impulse player view
     */
    public Optional<PlayerView> impulsePlayer() {
        return impulsePlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the consecutive impulse pass count in the current step ({@code 0} or
     * {@code 1}).
     *
     * @return consecutive pass count
     */
    public int consecutivePasses() {
        return optionalInteger(Attributes.CONSECUTIVE_PASSES, 0);
    }

    /**
     * Returns all attached {@link ActionEffectView} children ordered
     * deterministically by
     * {@link ActionEffectView#index()}.
     *
     * @return unmodifiable list of attached action effects in play order
     */
    public List<ActionEffectView> attachedEffects() {
        return attachedViews().stream()
                .filter(ActionEffectView.class::isInstance)
                .map(ActionEffectView.class::cast)
                .sorted(Comparator.comparingInt(ActionEffectView::index))
                .toList();
    }

    /**
     * Allocates, persists, and returns the next deterministic sequence index for
     * attaching a new
     * {@link ActionEffectView}.
     *
     * @return the next effect index starting at {@code 0}
     */
    public int nextEffectSequence() {
        int next = optionalInteger(Attributes.EFFECT_SEQUENCE, 0);
        set(Attributes.EFFECT_SEQUENCE, next + 1);
        return next;
    }

    /**
     * Tests whether {@code subjectId} has already committed an action modifier card
     * with static
     * {@code cardId} during this action.
     *
     * @param subjectId the acting minion UUID
     * @param cardId    the static card identifier
     * @return {@code true} if already played by {@code subjectId} in this action
     */
    public boolean hasPlayedModifier(UUID subjectId, String cardId) {
        return hasPlayedEffect(GameActionType.MODIFIER, subjectId, cardId);
    }

    /**
     * Tests whether {@code subjectId} has already committed a reaction card with
     * static
     * {@code cardId} during this action.
     *
     * @param subjectId the reacting minion UUID
     * @param cardId    the static card identifier
     * @return {@code true} if already played by {@code subjectId} in this action
     */
    public boolean hasPlayedReaction(UUID subjectId, String cardId) {
        return hasPlayedEffect(GameActionType.REACTION, subjectId, cardId);
    }

    /**
     * Returns {@code true} if a {@code (limited)} bleed-increasing modifier has
     * already been
     * attached during this action.
     *
     * @return {@code true} if a limited bleed modifier was already played
     */
    public boolean hasPlayedLimitedBleedModifier() {
        return attachedEffects().stream().anyMatch(ActionEffectView::isLimitedBleed);
    }

    private boolean hasPlayedEffect(GameActionType kind, UUID subjectId, String cardId) {
        if (subjectId == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        return attachedEffects().stream()
                .anyMatch(effect -> effect.effectKind() == kind
                        && Optional.of(subjectId).equals(effect.subjectId())
                        && Optional.of(cardId).equals(effect.optionalCardId()));
    }

    /**
     * Computes the live total stealth of this action (combining inherent {@code +1}
     * stealth for
     * political action cards, action stealth modifiers, and ongoing stealth on the
     * acting minion).
     *
     * @return effective action stealth
     */
    public int stealth() {
        boolean isLibraryPoliticalCard = actionKind() == ActionKind.POLITICAL
                && optionalCardId().map(id -> {
                    Card card = game().cards().byId(id);
                    return card == null || !card.isCrypt();
                }).orElse(false);
        int inherentStealth = isLibraryPoliticalCard ? 1 : 0;
        int actionStealth = integerValue(Attributes.STEALTH, 0).value();
        int minionStealth = actingMinion()
                .map(minion -> minion.integerValue(Attributes.STEALTH, 0).value())
                .orElse(0);
        int depravityStealth = actionKind() == ActionKind.DIABLERIE
                ? actingMinion()
                        .filter(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "100526".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                        .map(ignored -> 1)
                        .orElse(0)
                : 0;
        int putVampStealth = definition().putsVampireInPlay()
                ? actingMinion()
                        .map(minion -> minion.optionalInteger(Attributes.STEALTH_ON_PUT_VAMPIRE_IN_PLAY, 0))
                        .orElse(0)
                : 0;
        putVampStealth += depravityStealth;
        int loupStealth = actingMinion()
                .filter(actor -> CardRequirements.hasClan("Toreador").test(game(), actor))
                .filter(ignored -> game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && "102273".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(ignored -> 1)
                .orElse(0);
        // Annabelle Triabell (201693): while locked (even in torpor), other Toreador you control get +1 stealth
        loupStealth += actingMinion()
                .filter(actor -> CardRequirements.hasClan("Toreador").test(game(), actor))
                .filter(actor -> game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.id().equals(actor.id())
                        && v.optionalBoolean(Attributes.LOCKED, false)
                        && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "201693".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(ignored -> 1)
                .orElse(0);
        boolean isRecruitOrEmploy = optionalCardId().map(id -> {
            Card card = game().cards().byId(id);
            return card != null && (card.isAlly() || "Retainer".equals(card.get(Card.TYPE)));
        }).orElse(false);
        boolean isHuntOrEmployOrRecruit = actionKind() == ActionKind.HUNT || isRecruitOrEmploy;
        int taxicabStealth = isHuntOrEmployOrRecruit
                ? actingMinion()
                        .filter(actor -> actor.attachedViews().stream()
                                .anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && "102078".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                        .map(ignored -> 1)
                        .orElse(0)
                : 0;
        int frauSchadelStealth = isRecruitOrEmploy
                ? actingMinion()
                        .filter(actor -> !actor.isContested()
                                && "201752".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                        .map(ignored -> 1)
                        .orElse(0)
                : 0;
        int codexStealthPenalty = actionKind() == ActionKind.BLEED
                ? actingMinion()
                        .filter(actor -> actor.attachedViews().stream()
                                .anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && "100374".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                        .map(ignored -> -2)
                        .orElse(0)
                : 0;
        int khabarCommunityBleedStealth = actionKind() == ActionKind.BLEED
                ? actingMinion()
                        .filter(actor -> CardRequirements.isVampire().test(game(), actor)
                                && CardRequirements.hasClan("Banu Haqim").test(game(), actor))
                        .filter(ignored -> game().views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && "101042".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                        .map(ignored -> 1)
                        .orElse(0)
                : 0;
        int khabarCommunityBurnStealth = "101042:burn".equals(definition().id())
                ? actingMinion()
                        .filter(actor -> CardRequirements.hasClan("Tremere").test(game(), actor))
                        .map(ignored -> 1)
                        .orElse(0)
                : 0;
        return inherentStealth + actionStealth + minionStealth + putVampStealth
                + loupStealth + taxicabStealth + frauSchadelStealth + codexStealthPenalty
                + khabarCommunityBleedStealth + khabarCommunityBurnStealth;
    }

    /**
     * Computes the live total intercept against this action ({@code 0} when
     * unblocked; otherwise
     * combining blocking minion intercept and attempt-scoped reaction intercept),
     * floored at {@code 0}.
     *
     * @return effective blocking intercept
     */
    public int intercept() {
        Optional<View> blocker = blockingMinion();
        if (blocker.isEmpty()) {
            return 0;
        }
        int blockerIntercept = blocker.get().integerValue(Attributes.INTERCEPT, 0).value();
        int actionIntercept = integerValue(Attributes.INTERCEPT, 0).value();
        int rutorPenalty = actingMinion()
                .filter(actor -> !actor.isContested())
                .map(actor -> {
                    String actorCardId = actor.optionalString(Attributes.CARD_ID).orElse(null);
                    if ("201213".equals(actorCardId) && "Tzimisce".equals(blocker.get().get(Card.CLAN))) {
                        return -1;
                    }
                    // Miranda Sanova (200993): other Brujah get -1 intercept attempting to block Miranda
                    if ("200993".equals(actorCardId)
                            && !actor.id().equals(blocker.get().id())
                            && CardRequirements.hasClan("Brujah").test(game(), blocker.get())) {
                        return -1;
                    }
                    // Nik (201059): Brujah get +1 intercept attempting to block Nik
                    if ("201059".equals(actorCardId)
                            && CardRequirements.hasClan("Brujah").test(game(), blocker.get())) {
                        return 1;
                    }
                    return 0;
                })
                .orElse(0);
        int templeBonus = 0;
        View blockerView = blocker.get();
        if (CardRequirements.isVampire().test(game(), blockerView)
                && CardRequirements.hasSect(net.vekn.vtes.enums.Sect.SABBAT).test(game(), blockerView)) {
            UUID blockerControllerId = blockerView.controllerId();
            boolean directedAtOwnSabbatVampire = targetMinion()
                    .filter(t -> blockerControllerId.equals(t.controllerId()))
                    .filter(t -> CardRequirements.isVampire().test(game(), t))
                    .filter(t -> CardRequirements.hasSect(net.vekn.vtes.enums.Sect.SABBAT).test(game(), t))
                    .isPresent();
            if (directedAtOwnSabbatVampire && game().views().anyMatch(v -> v.isInPlay()
                    && !v.isContested()
                    && blockerControllerId.equals(v.controllerId())
                    && StandardGameActions.CARD_COMMUNAL_HAVEN_TEMPLE
                            .equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
                templeBonus = 1;
            }
        }
        int fiendishTonguePenalty = (StandardGameActions.CARD_FIENDISH_TONGUE.equals(optionalCardId().orElse(null))
                && CardRequirements.hasSect(net.vekn.vtes.enums.Sect.ANARCH).test(game(), blockerView))
                        ? -1
                        : 0;
        int blockerCardIntercept = 0;
        if (!blockerView.isContested()) {
            String blockerCardId = blockerView.optionalString(Attributes.CARD_ID).orElse(null);
            if ("201545".equals(blockerCardId) && isDirected()) {
                blockerCardIntercept = 1;
            } else if ("201656".equals(blockerCardId) && definition().actionKind() == ActionKind.POLITICAL) {
                blockerCardIntercept = 1;
            } else if ("201538".equals(blockerCardId)) {
                View actor = actingMinion().orElse(null);
                if (actor != null && CardRequirements.isVampire().test(game(), actor)
                        && CardRequirements.isTitled().test(game(), actor)) {
                    blockerCardIntercept = -1;
                }
            } else if ("201710".equals(blockerCardId)) {
                View actor = actingMinion().orElse(null);
                if (actor != null && CardRequirements.isVampire().test(game(), actor)
                        && CardRequirements.hasClan("Lasombra").test(game(), actor)) {
                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                    int blockerCap = blockerView.integerValue(Attributes.CAPACITY, 0).value();
                    if (actorCap < blockerCap) {
                        blockerCardIntercept = 1;
                    } else if (actorCap > blockerCap) {
                        blockerCardIntercept = -1;
                    }
                }
            } else if ("201795".equals(blockerCardId) && isDirected()) {
                UUID blockerControllerId = blockerView.controllerId();
                boolean directedAtControlledCard = targetMinion()
                        .filter(t -> blockerControllerId.equals(t.controllerId()))
                        .isPresent()
                        || targetCard()
                                .filter(t -> blockerControllerId.equals(t.controllerId()))
                                .isPresent();
                if (directedAtControlledCard) {
                    blockerCardIntercept = 1;
                }
            } else if ("201262".equals(blockerCardId)) {
                // Selma the Repugnant (201262): +1 intercept attempting to block a Nosferatu vampire
                View actor = actingMinion().orElse(null);
                if (actor != null && CardRequirements.isVampire().test(game(), actor)
                        && CardRequirements.hasClan("Nosferatu").test(game(), actor)) {
                    blockerCardIntercept = 1;
                }
            } else if ("201394".equals(blockerCardId)) {
                // Tura Vaughn (201394): +1 intercept attempting to block other Brujah
                View actor = actingMinion().orElse(null);
                if (actor != null && !actor.id().equals(blockerView.id())
                        && CardRequirements.isVampire().test(game(), actor)
                        && CardRequirements.hasClan("Brujah").test(game(), actor)) {
                    blockerCardIntercept = 1;
                }
            } else if ("200015".equals(blockerCardId)) {
                // Adri, The Seeker (200015): +1 intercept against Ministries
                View actor = actingMinion().orElse(null);
                if (actor != null && CardRequirements.hasClan("Ministry").test(game(), actor)) {
                    blockerCardIntercept = 1;
                }
            } else if ("200570".equals(blockerCardId) && definition().actionKind() != ActionKind.BLEED) {
                // Harlan Graves (200570): -1 intercept during non-bleed actions
                blockerCardIntercept = -1;
            } else if ("200598".equals(blockerCardId)) {
                // Hillanvale (200598): -1 intercept against non-Independent, non-Anarch vampires
                View actor = actingMinion().orElse(null);
                if (actor != null && CardRequirements.isVampire().test(game(), actor)
                        && !CardRequirements.hasSect(net.vekn.vtes.enums.Sect.INDEPENDENT).test(game(), actor)
                        && !CardRequirements.hasSect(net.vekn.vtes.enums.Sect.ANARCH).test(game(), actor)) {
                    blockerCardIntercept = -1;
                }
            }
        }
        int abbotBonus = 0;
        if (!blockerView.isContested()
                && isDirected()
                && Optional.of(blockerView.controllerId()).equals(effectiveTargetPlayerId())) {
            boolean hasAbbot = blockerView.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && "100006".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
            if (hasAbbot) {
                abbotBonus = 1;
            }
        }
        int guardianAngelBonus = abbotBonus;
        if (!blockerView.isContested()
                && actionKind() == ActionKind.BLEED
                && Optional.of(blockerView.controllerId()).equals(targetPlayerId())) {
            boolean hasGuardianAngel = blockerView.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && "100866".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
            if (hasGuardianAngel) {
                guardianAngelBonus = 1;
            }
        }
        int stolenPoliceCruiserPenalty = actingMinion()
                .filter(actor -> CardRequirements.hasSect(net.vekn.vtes.enums.Sect.ANARCH).test(game(), actor))
                .filter(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "101872".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .filter(actor -> CardRequirements.isAlly().test(game(), blockerView)
                        || (CardRequirements.isVampire().test(game(), blockerView)
                                && blockerView.integerValue(Attributes.CAPACITY, 0).value() < actor
                                        .integerValue(Attributes.CAPACITY, 0).value()))
                .map(ignored -> -1)
                .orElse(0);
        int priestessPenalty = actionKind() == ActionKind.BLEED
                && CardRequirements.isVampire().test(game(), blockerView)
                && CardRequirements.hasSect(net.vekn.vtes.enums.Sect.CAMARILLA).test(game(), blockerView)
                && actingMinion()
                        .map(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "101484".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                        .orElse(false)
                        ? -1
                        : 0;
        return Math.max(0, blockerIntercept + actionIntercept + rutorPenalty + templeBonus
                + fiendishTonguePenalty + blockerCardIntercept + guardianAngelBonus
                + stolenPoliceCruiserPenalty + priestessPenalty);
    }

    /**
     * Computes the live bleed amount for this action by combining the acting
     * minion's evaluated
     * bleed amount (default {@code 1}), the action's innate bleed bonus, and all
     * active action-level bleed modifiers, floored at {@code 0}.
     *
     * @return effective bleed amount
     */
    public int bleedAmount() {
        int baseBleed = actingMinion()
                .map(minion -> minion.integerValue(Attributes.BLEED_AMOUNT, 1).value())
                .orElse(1);
        int deltaBleed = integerValue(Attributes.BLEED_AMOUNT, 0).value();
        int dynamicEffectBleed = attachedEffects().stream()
                .mapToInt(eff -> {
                    String raw = eff.getEntity().get(Attributes.BLEED_AMOUNT);
                    if (raw == null || raw.isBlank()) {
                        return 0;
                    }
                    try {
                        return Integer.parseInt(raw.trim());
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .sum();
        int tierOfSoulsBonus = actingMinion()
                .filter(actor -> actor.attachedViews().stream().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && StandardGameActions.CARD_TIER_OF_SOULS
                                .equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .filter(ignored -> targetPlayer()
                        .flatMap(tp -> actingPlayer().map(ap -> tp.id().equals(ap.prey().id())))
                        .orElse(false))
                .map(ignored -> 1)
                .orElse(0);
        int osvaldoBleedBonus = actingMinion()
                .filter(actor -> !actor.isContested()
                        && "201767".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                .flatMap(ignored -> targetPlayer())
                .filter(tp -> game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && tp.id().equals(v.controllerId())
                        && CardRequirements.isVampire().test(game(), v)
                        && (CardRequirements.hasClan("Toreador").test(game(), v)
                                || CardRequirements.hasClan("Ventrue").test(game(), v))))
                .map(ignored -> 1)
                .orElse(0);
        int codexBleedBonus = "100374:bleed".equals(definition().id())
                ? targetPlayer()
                        .filter(tp -> game().views().noneMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && tp.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                        && CardRequirements.isMinion().test(game(), v)))
                        .map(ignored -> 3)
                        .orElse(0)
                : 0;
        int raisingThePortcullisBonus = actingMinion()
                .filter(actor -> CardRequirements.isVampire().test(game(), actor))
                .flatMap(ignored -> actingPlayer())
                .filter(ap -> game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && ap.id().equals(v.controllerId())
                        && "102303".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .filter(ap -> {
                    PlayerView prey = ap.prey();
                    return prey != null && !prey.isOusted() && game().views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                    && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && CardRequirements.isVampire().test(game(), v));
                })
                .map(ignored -> 1)
                .orElse(0);
        int aranthebesPenalty = actingMinion()
                .filter(actor -> CardRequirements.isVampire().test(game(), actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value() <= 4)
                .flatMap(ignored -> effectiveTargetPlayerId())
                .filter(targetId -> game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && targetId.equals(v.controllerId())
                        && "100079".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(ignored -> -1)
                .orElse(0);
        int stolenPoliceCruiserBonus = actingMinion()
                .filter(actor -> CardRequirements.hasSect(net.vekn.vtes.enums.Sect.ANARCH).test(game(), actor))
                .filter(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "101872".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(ignored -> 1)
                .orElse(0);
        int newCarthageBonus = actingMinion()
                .filter(actor -> CardRequirements.isVampire().test(game(), actor)
                        && CardRequirements.hasClan("Brujah").test(game(), actor)
                        && CardRequirements.isTitled().test(game(), actor))
                .filter(ignored -> game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && "101277".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(ignored -> 1)
                .orElse(0);
        int khabarGloryBonus = actingMinion()
                .filter(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "101043".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(ignored -> 1)
                .orElse(0);
        return Math.max(0, baseBleed + deltaBleed + dynamicEffectBleed + tierOfSoulsBonus
                + osvaldoBleedBonus + codexBleedBonus + raisingThePortcullisBonus + aranthebesPenalty
                + stolenPoliceCruiserBonus + newCarthageBonus + khabarGloryBonus);
    }

    /**
     * Computes the live hunt blood gain amount by combining the acting minion's
     * evaluated hunt
     * amount (default {@code 1}) with active action-level hunt modifiers, floored
     * at {@code 0}.
     *
     * @return effective hunt blood gain
     */
    public int huntAmount() {
        int baseHunt = actingMinion()
                .map(minion -> minion.integerValue(Attributes.HUNT_AMOUNT, 1).value())
                .orElse(1);
        int coyoteBonus = actingMinion()
                .filter(minion -> CardRequirements.hasSect(net.vekn.vtes.enums.Sect.SABBAT).test(game(), minion))
                .map(minion -> {
                    UUID controllerId = minion.controllerId();
                    boolean hasCoyote = game().views().anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && controllerId.equals(v.controllerId())
                            && StandardGameActions.CARD_THE_HUNGRY_COYOTE
                                    .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    return hasCoyote ? 1 : 0;
                })
                .orElse(0);
        int deltaHunt = integerValue(Attributes.HUNT_AMOUNT, 0).value();
        return Math.max(0, baseHunt + coyoteBonus + deltaHunt);
    }

    /**
     * Tests whether any attached effect forbids {@code candidateMinion} from
     * blocking this action.
     *
     * @param candidateMinion the candidate blocking minion view
     * @return {@code true} if blocking is forbidden for {@code candidateMinion}
     */
    public boolean isBlockingForbidden(View candidateMinion) {
        if (candidateMinion == null) {
            return false;
        }
        if (TimedMinionRestrictions.hasRestriction(candidateMinion, MinionRestriction.CANNOT_BLOCK)) {
            return true;
        }
        if ("200502:take_control".equals(optionalString(Attributes.ACTION_DEFINITION_ID).orElse(null))
                && Optional.of(candidateMinion.id()).equals(optionalId(Attributes.SOURCE_CARD))) {
            return true;
        }
        // Rexton "Savage" Abernathy (201770): allies and vampires with capacity 3 or less cannot block Rexton
        Optional<View> actorForRexton = actingMinion();
        if (actorForRexton.isPresent()
                && !actorForRexton.get().isContested()
                && "201770".equals(actorForRexton.get().optionalString(Attributes.CARD_ID).orElse(null))) {
            if (CardRequirements.isAlly().test(game(), candidateMinion)
                    || (CardRequirements.isVampire().test(game(), candidateMinion)
                            && candidateMinion.integerValue(Attributes.CAPACITY, 0).value() <= 3)) {
                return true;
            }
        }
        // Navar McClaren (201039) & Marie-Pierre (200928): cannot block older vampires
        if (!candidateMinion.isContested()) {
            String candCardId = candidateMinion.optionalString(Attributes.CARD_ID).orElse(null);
            if ("201039".equals(candCardId) || "200928".equals(candCardId)) {
                View actor = actingMinion().orElse(null);
                if (actor != null && CardRequirements.isVampire().test(game(), actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > candidateMinion.integerValue(Attributes.CAPACITY, 0).value()) {
                    return true;
                }
            }
        }
        if (Boolean.parseBoolean(candidateMinion.get(Attributes.CANNOT_BLOCK_TITLED_WHILE_UNTITLED))) {
            Title blockerTitle = candidateMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                    ? null
                    : candidateMinion.enumValue(Attributes.TITLE, Title.class, null).value();
            boolean blockerUntitled = blockerTitle == null;
            boolean actorTitled = actingMinion()
                    .filter(actor -> !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                    .map(actor -> actor.enumValue(Attributes.TITLE, Title.class, null).value())
                    .map(title -> title != null)
                    .orElse(false);
            if (blockerUntitled && actorTitled) {
                return true;
            }
        }
        String excludedClans = candidateMinion.get(Attributes.CANNOT_BLOCK_CLAN);
        if (excludedClans != null && !excludedClans.isBlank()) {
            String actorClan = actingMinion().map(actor -> actor.get(Card.CLAN)).orElse(null);
            if (actorClan != null) {
                for (String token : excludedClans.split(",")) {
                    if (actorClan.equalsIgnoreCase(token.trim())) {
                        return true;
                    }
                }
            }
        }
        if (Boolean.parseBoolean(candidateMinion.get(Attributes.CANNOT_BLOCK_VAMPIRES))
                && actingMinion().map(actor -> CardRequirements.isVampire().test(game(), actor)).orElse(false)) {
            return true;
        }
        if (!candidateMinion.isContested()
                && "201809".equals(candidateMinion.optionalString(Attributes.CARD_ID).orElse(null))) {
            boolean actorHasCityTitle = actingMinion()
                    .filter(actor -> CardRequirements.isVampire().test(game(), actor))
                    .filter(actor -> !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                    .map(actor -> actor.enumValue(Attributes.TITLE, Title.class, null).value())
                    .map(title -> title == Title.PRINCE
                            || title == Title.ARCHBISHOP
                            || title == Title.BARON)
                    .orElse(false);
            if (actorHasCityTitle) {
                return true;
            }
        }
        boolean hasPentexSubversion = candidateMinion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "101384".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (hasPentexSubversion) {
            return true;
        }
        if (actionKind() != ActionKind.BLEED) {
            UUID actorId = actingMinionId();
            if (actorId != null) {
                boolean grandBallUnblockable = game().views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && "101989".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && actorId.equals(v.optionalId(Attributes.GRAND_BALL_UNBLOCKABLE_VAMPIRE).orElse(null)));
                if (grandBallUnblockable) {
                    return true;
                }
            }
        }
        if ("101801".equals(optionalCardId().orElse(null))
                && actionKind() == ActionKind.BLEED
                && CardRequirements.isAlly().test(game(), candidateMinion)) {
            return true;
        }
        if (CardRequirements.isAlly().test(game(), candidateMinion)
                && actingMinion()
                        .filter(actor -> CardRequirements.hasSect(net.vekn.vtes.enums.Sect.ANARCH).test(game(), actor))
                        .map(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "101100".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                        .orElse(false)) {
            return true;
        }
        if (actingMinion().map(actor -> net.vekn.vtes.effects.ReactionWave25Factories.oathCountersFrom(
                candidateMinion, actor.id()) >= 2).orElse(false)) {
            return true;
        }
        if (actingMinion().map(actor -> game().views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "101058".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .anyMatch(v -> Optional.of(candidateMinion.id()).equals(v.optionalId(Attributes.KINGS_FAVOR_ACTING_VAMPIRE))
                        && Optional.of(actor.id()).equals(v.optionalId(Attributes.KINGS_FAVOR_BENEFICIARY))))
                .orElse(false)) {
            return true;
        }
        for (ActionEffectView effectView : attachedEffects()) {
            for (BlockRestrictionPredicate predicate : effectView.definition().blockRestrictions()) {
                if (predicate.forbidsBlock(game(), this, effectView, candidateMinion)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Enforces active block restrictions during {@link ActionState#BLOCK_ATTEMPT}.
     * If the declared
     * blocking minion is forbidden from blocking or is no longer ready/uncontested,
     * immediately ceases
     * the block and returns the action to {@link ActionState#SELECT_BLOCKERS}.
     *
     * @return {@code true} if an active blocker was forced to cease blocking
     */
    public boolean enforceBlockRestrictions() {
        if (state() != ActionState.BLOCK_ATTEMPT) {
            return false;
        }
        Optional<View> blockerOpt = blockingMinion();
        if (blockerOpt.isEmpty()) {
            return false;
        }
        View blocker = blockerOpt.get();
        Region blockerRegion = blocker.optionalEnum(Attributes.REGION, Region.class, null);
        boolean validReady = blockerRegion == Region.READY && !blocker.isContested();
        if (!isBlockingForbidden(blocker) && validReady) {
            return false;
        }
        returnFromFailedBlock(blocker.id());
        return true;
    }

    /**
     * Mutates a named argument on this action, ensures it is tracked in
     * {@link Attributes#ARGUMENTS},
     * and re-evaluates block restrictions.
     *
     * @param name  the argument attribute name, must not be null
     * @param value the new serialized argument value, or {@code null} to clear
     * @throws EngineInvalidArgumentException if {@code name} is null or blank
     */
    public void setArgument(String name, String value) {
        TraceContext context = TraceContext.of(this, "setArgument")
                .argument("name", name)
                .argument("value", value)
                .requireNonNull(name, "Argument name is null");
        context.require(() -> !name.isBlank(), "Argument name must not be blank");
        set(name, value);
        List<String> names = new ArrayList<>(argumentNames());
        if (!names.contains(name)) {
            names.add(name);
            set(Attributes.ARGUMENTS, String.join(",", names));
        }
        enforceBlockRestrictions();
    }

    /**
     * Redirects this directed action to {@code newTargetPlayerId} (e.g. via
     * Deflection), clearing any active blocker and all previous block declines
     * while preserving attempted blocker history, resetting
     * {@link Attributes#BLOCKING_ORDER} to the new target player, returning to
     * {@link ActionState#SELECT_BLOCKERS}, and resetting impulse to the acting
     * player.
     *
     * @param newTargetPlayerId the new active Methuselah UUID, must not be null or
     *                          ousted
     * @throws EngineInvalidArgumentException if {@code newTargetPlayerId} is null,
     *                                        ousted, already the
     *                                        target player, or equals the acting
     *                                        player on a bleed
     * @throws EngineNoSuchElementException   if no player exists for
     *                                        {@code newTargetPlayerId}
     */
    public void changeTargetPlayer(UUID newTargetPlayerId) {
        TraceContext context = TraceContext.of(this, "changeTargetPlayer")
                .argument("newTargetPlayerId", newTargetPlayerId)
                .requireNonNull(newTargetPlayerId, "New target player ID is null")
                .enter();
        PlayerView newTarget = game().getView(newTargetPlayerId, PlayerView.class);
        context.require(() -> !newTarget.isOusted(), "Cannot redirect action to an ousted player");
        context.require(() -> !Optional.of(newTargetPlayerId).equals(targetPlayerId()),
                "Action already targets player ${newTargetPlayerId}");
        context.require(() -> actionKind() != ActionKind.BLEED
                || !newTargetPlayerId.equals(actingPlayerId()),
                "Cannot redirect bleed to acting player");

        Optional<UUID> oldTarget = targetPlayerId();
        set(Attributes.TARGET_PLAYER, newTargetPlayerId);
        List<String> names = new ArrayList<>(argumentNames());
        if (!names.contains(Attributes.TARGET_PLAYER)) {
            names.add(Attributes.TARGET_PLAYER);
            set(Attributes.ARGUMENTS, String.join(",", names));
        }
        if (oldTarget.isPresent() && optionalId(Attributes.TARGET).equals(oldTarget)) {
            set(Attributes.TARGET, newTargetPlayerId);
        }

        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.DIRECTED, true);
        setUuidCsv(Attributes.DECLINED_BLOCK_PLAYERS, List.of());
        setUuidCsv(Attributes.BLOCKING_ORDER, List.of(newTargetPlayerId));
        set(Attributes.CURRENT_BLOCKING_PLAYER, newTargetPlayerId);
        set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        enforceBlockRestrictions();
        syncGameWindow();
        context.leave();
    }

    /**
     * Declares {@code minionId} as the blocking minion on behalf of
     * {@code playerId} during
     * {@link ActionState#SELECT_BLOCKERS}, advancing the action to
     * {@link ActionState#BLOCK_ATTEMPT}.
     *
     * @param playerId the defending player declaring the block, must not be null
     * @param minionId the blocking minion UUID, must not be null
     * @throws EngineInvalidArgumentException if window, impulse, state, or minion
     *                                        block eligibility fails
     */
    public void declareBlock(UUID playerId, UUID minionId) {
        TraceContext context = TraceContext.of(this, "declareBlock")
                .argument("playerId", playerId)
                .argument("minionId", minionId)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(minionId, "MinionId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.SELECT_BLOCKERS,
                "Cannot declare block outside SELECT_BLOCKERS");
        context.require(() -> blockingMinionId().isEmpty(),
                "Another minion is already declared as blocking");
        context.require(() -> canPlayerDeclareBlock(playerId),
                "Player does not have the opportunity to block");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");
        View minion = game().getView(minionId);
        context.require(() -> CardRequirements.canDeclareBlock().test(game(), minion),
                "Minion cannot declare block");
        context.require(() -> !(StandardGameActions.CARD_PROPAGANDA.equals(optionalCardId().orElse(null))
                && CardRequirements.isTitled().test(game(), minion)),
                "Titled vampires cannot block Propaganda");
        context.require(() -> canMinionPayBlockAttemptCosts(minion),
                "Minion cannot pay block attempt cost");
        activateBlock(minion, null);
        context.leave();
    }

    /**
     * Declares {@code minion} as the blocking minion as required by an attached
     * reaction card during
     * {@link ActionState#SELECT_BLOCKERS}.
     *
     * @param minion the blocking minion view, must not be null
     * @throws EngineInvalidArgumentException if the action is not in
     *                                        {@link ActionState#SELECT_BLOCKERS},
     *                                        a blocker already exists, or the
     *                                        minion is ineligible/forbidden
     */
    public void declareBlockFromReaction(View minion) {
        declareBlockFromReaction(minion, null);
    }

    private void declareBlockFromReaction(View minion, ActionEffectView triggeringEffect) {
        TraceContext context = TraceContext.of(this, "declareBlockFromReaction")
                .argument("minion", minion)
                .requireNonNull(minion, "Minion is null")
                .enter();
        context.require(() -> state() == ActionState.SELECT_BLOCKERS,
                "Cannot declare block from reaction outside SELECT_BLOCKERS");
        context.require(() -> blockingMinionId().isEmpty(),
                "Another minion is already declared as blocking");
        context.require(() -> CardRequirements.isMinion().test(game(), minion)
                && CardRequirements.isReady().test(game(), minion),
                "Blocking minion must be ready");
        UUID controllerId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
        context.require(() -> controllerId != null && !controllerId.equals(actingPlayerId()),
                "Acting player cannot block own action");
        context.require(() -> !hasDeclinedBlocks(controllerId),
                "Player already declined to block this action");
        if (triggeringEffect != null && triggeringEffect.definition().ignoresBlockingRestrictions()) {
            context.require(() -> isCrossTableBlockWindowOpen() && !isNormalBlockingPlayer(controllerId),
                    "Cross-table block reaction is only allowed outside normal blocks");
        } else {
            context.require(() -> Optional.of(controllerId).equals(currentBlockingPlayerId())
                    || (isCrossTableBlockWindowOpen() && allowsPassiveCrossTableBlock(minion)),
                    "Player does not have the opportunity to block");
        }
        context.require(() -> !hasAttemptedBlock(minion.id()),
                "Minion already attempted to block this action");
        context.require(() -> !isBlockingForbidden(minion),
                "Minion is forbidden from blocking this action");
        context.require(() -> !(StandardGameActions.CARD_PROPAGANDA.equals(optionalCardId().orElse(null))
                && CardRequirements.isTitled().test(game(), minion)),
                "Titled vampires cannot block Propaganda");
        context.require(() -> canMinionPayBlockAttemptCosts(minion),
                "Minion cannot pay block attempt cost");
        activateBlock(minion, triggeringEffect);
        context.leave();
    }

    private void activateBlock(View minion, ActionEffectView triggeringEffect) {
        payBlockAttemptCosts(minion);
        if (CardRequirements.isVampire().test(game(), minion)) {
            int archonCount = actingMinion()
                    .map(actor -> (int) actor.attachedViews().stream()
                            .filter(att -> att.isInPlay()
                                    && !att.isContested()
                                    && "100084".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                            .count())
                    .orElse(0);
            if (archonCount > 0) {
                int toBurn = Math.min(archonCount, minion.optionalInteger(Attributes.BLOOD, 0));
                if (toBurn > 0) {
                    StandardGameActions.payBlood(minion, toBurn);
                }
            }
        }
        int nextAttempt = blockAttempt() + 1;
        UUID blockerController = minion.optionalId(Attributes.CONTROLLER)
                .orElseGet(this::actingPlayerId);
        set(Attributes.CURRENT_BLOCKING_PLAYER, blockerController);
        set(Attributes.BLOCKING_MINION, minion.id());
        set(Attributes.BLOCK_ATTEMPT, nextAttempt);
        if (triggeringEffect != null) {
            triggeringEffect.set(Attributes.BLOCK_ATTEMPT, nextAttempt);
        }
        set(Attributes.ACTION_STEP, ActionState.BLOCK_ATTEMPT);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, blockerController);
        actingMinion().ifPresent(actor -> {
            boolean hasAchingBeauty = actor.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && "100018".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
            if (hasAchingBeauty) {
                findPlayerView(game(), blockerController)
                        .ifPresent(p -> StandardGameActions.payPool(game(), p, 1));
            }
        });
        syncGameWindow();
    }

    /**
     * Fails the current block attempt without locking the blocking minion and locks
     * out the
     * blocking minion's controller from further block attempts on this action (used
     * by
     * Crocodile's Tongue).
     */
    public void failBlockAndLockOutController() {
        UUID blockerId = blockingMinionId().orElse(null);
        UUID blockerControllerId = currentBlockingPlayerId().orElse(null);
        returnFromFailedBlock(blockerId);
        if (blockerControllerId != null) {
            addDeclinedBlockPlayer(blockerControllerId);
            if (Optional.of(blockerControllerId).equals(currentBlockingPlayerId())) {
                advanceAfterBlockDecline();
            }
        }
    }

    /**
     * Fails the current block attempt, prevents the blocking minion from attempting
     * to block
     * this action again, and returns to {@link ActionState#SELECT_BLOCKERS}.
     */
    public void failCurrentBlock() {
        blockingMinionId().ifPresent(this::returnFromFailedBlock);
    }

    /**
     * Resumes a suspended action in {@link ActionState#SELECT_BLOCKERS} after
     * combat ended with {@code continueActionAfterCombat} (e.g., superior
     * {@code Form of Mist}), recording {@code previousBlockerId} in
     * {@code ATTEMPTED_BLOCKERS} so that minion cannot attempt to block this
     * action again.
     *
     * @param previousBlockerId UUID of the minion that blocked before combat, may be {@code null}
     */
    public void resumeSelectBlockersAfterCombat(UUID previousBlockerId) {
        set(Attributes.ACTION_OUTCOME, (String) null);
        returnFromFailedBlock(previousBlockerId);
    }

    /**
     * Voluntarily withdraws the currently declared blocking minion from blocking,
     * returning the action to {@link ActionState#SELECT_BLOCKERS} for the same
     * defending player so the same or another minion may declare a block (or blocks
     * may be declined), with impulse returning to the acting player. Does not add
     * the minion to {@code ATTEMPTED_BLOCKERS}.
     *
     * @param playerId the defending player controlling the block attempt, must not
     *                 be null
     * @throws EngineInvalidArgumentException if not in
     *                                        {@link ActionState#BLOCK_ATTEMPT}, no
     *                                        blocker
     *                                        exists, or caller does not hold
     *                                        blocking impulse
     */
    public void ceaseBlock(UUID playerId) {
        TraceContext context = TraceContext.of(this, "ceaseBlock")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.BLOCK_ATTEMPT,
                "Cannot cease block outside BLOCK_ATTEMPT");
        context.require(() -> blockingMinionId().isPresent(),
                "No blocking minion is currently declared");
        context.require(() -> Optional.of(playerId).equals(currentBlockingPlayerId()),
                "Player is not the current blocking player");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");

        returnToSelectBlockers();
        context.leave();
    }

    /**
     * Records a block-attempt cost specification (such as {@code BLOOD_NO_OBL:1} or
     * {@code BLOOD_OR_LIFE:1}) on this action so future block declarations must pay
     * it
     * and the UI can display it during {@link ActionState#SELECT_BLOCKERS}.
     *
     * @param costSpec the cost specification, must not be null or blank
     */
    public void addBlockAttemptCost(String costSpec) {
        if (costSpec == null || costSpec.isBlank()) {
            return;
        }
        List<String> existing = new ArrayList<>(blockAttemptCosts());
        existing.add(costSpec.trim());
        set(Attributes.BLOCK_ATTEMPT_COSTS, String.join(",", existing));
    }

    /**
     * Returns all block-attempt cost specifications active on this action.
     *
     * @return immutable list of cost specifications
     */
    public List<String> blockAttemptCosts() {
        String raw = optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns {@code true} if {@code costSpec} applies to {@code minion}.
     *
     * @param minion   the candidate blocking minion
     * @param costSpec the cost specification
     * @return {@code true} if {@code minion} is subject to this cost
     */
    public boolean doesCostSpecApplyTo(View minion, String costSpec) {
        if (minion == null || game() == null || costSpec == null || costSpec.isBlank()) {
            return false;
        }
        String kind = costSpec.split(":", 2)[0].trim();
        if ("BLOOD_NO_OBL".equals(kind)) {
            return !CardRequirements.hasDiscipline("obl").test(game(), minion);
        }
        if ("BLOOD_NO_OBT".equals(kind)) {
            return !CardRequirements.hasDiscipline("obt").test(game(), minion);
        }
        return "BLOOD_OR_LIFE".equals(kind) || "BLOOD".equals(kind);
    }

    /**
     * Returns {@code true} if {@code minion} can pay {@code costSpec} (or if it
     * does not apply).
     *
     * @param minion   the candidate blocking minion
     * @param costSpec the cost specification
     * @return {@code true} if payable or not applicable
     */
    public boolean canMinionPayBlockAttemptCost(View minion, String costSpec) {
        if (!doesCostSpecApplyTo(minion, costSpec)) {
            return true;
        }
        String[] parts = costSpec.split(":", 2);
        String kind = parts[0].trim();
        int amount = parts.length == 2 ? Integer.parseInt(parts[1].trim()) : 1;
        if ("BLOOD_NO_OBL".equals(kind) || "BLOOD_NO_OBT".equals(kind) || "BLOOD".equals(kind)) {
            return CardRequirements.isVampire().test(game(), minion)
                    && minion.optionalInteger(Attributes.BLOOD, 0) >= amount;
        }
        if ("BLOOD_OR_LIFE".equals(kind)) {
            if (CardRequirements.isVampire().test(game(), minion)) {
                return minion.optionalInteger(Attributes.BLOOD, 0) >= amount;
            }
            return minion.optionalInteger(Attributes.LIFE, 0) >= amount;
        }
        return true;
    }

    /**
     * Returns {@code true} if {@code minion} can pay all active block-attempt costs
     * on this action.
     *
     * @param minion the candidate blocking minion
     * @return {@code true} if all active costs can be paid
     */
    public boolean canMinionPayBlockAttemptCosts(View minion) {
        for (String spec : blockAttemptCosts()) {
            if (!canMinionPayBlockAttemptCost(minion, spec)) {
                return false;
            }
        }
        if (requiresPassiveBloodOrLifeBlockCost(minion)
                && !canMinionPayBlockAttemptCost(minion, "BLOOD_OR_LIFE:1")) {
            return false;
        }
        if (requiresRedcapWilderBlockCost(minion)
                && !canMinionPayBlockAttemptCost(minion, "BLOOD:1")) {
            return false;
        }
        if (isParijatBlockCostActive() && minion != null) {
            PlayerView ctrl = game().getView(minion.controllerId(), PlayerView.class);
            if (ctrl.library().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean requiresPassiveBloodOrLifeBlockCost(View minion) {
        if (minion == null || game() == null) {
            return false;
        }
        View actor = actingMinion().orElse(null);
        if (actor == null || actor.isContested()) {
            return false;
        }
        String actorCardId = actor.optionalString(Attributes.CARD_ID).orElse(null);
        if ("201758".equals(actorCardId)) {
            return true;
        }
        return "201662".equals(actorCardId)
                && StandardGameActions.corruptionCounters(minion, actingPlayerId()) >= 1;
    }

    private boolean requiresRedcapWilderBlockCost(View minion) {
        if (minion == null || game() == null
                || !CardRequirements.isVampire().test(game(), minion)
                || minion.integerValue(Attributes.CAPACITY, 0).value() >= 7) {
            return false;
        }
        return actingMinion()
                .map(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "101576".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .orElse(false);
    }

    private boolean isParijatBlockCostActive() {
        if (game() == null) {
            return false;
        }
        boolean actingWraithOrZombie = actingMinion()
                .flatMap(View::optionalCard)
                .filter(Card::isAlly)
                .map(card -> {
                    String subtype = card.get(Card.SUBTYPE);
                    return "Wraith".equalsIgnoreCase(subtype) || "Zombie".equalsIgnoreCase(subtype);
                })
                .orElse(false);
        if (!actingWraithOrZombie) {
            return false;
        }
        return game().views().anyMatch(v -> !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "201726".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Deducts {@code costSpec} from {@code minion} if it applies to {@code minion}.
     *
     * @param minion   the blocking minion
     * @param costSpec the cost specification
     */
    public void payBlockAttemptCost(View minion, String costSpec) {
        if (!doesCostSpecApplyTo(minion, costSpec)) {
            return;
        }
        String[] parts = costSpec.split(":", 2);
        String kind = parts[0].trim();
        int amount = parts.length == 2 ? Integer.parseInt(parts[1].trim()) : 1;
        if (("BLOOD_NO_OBL".equals(kind) || "BLOOD_NO_OBT".equals(kind) || "BLOOD".equals(kind))
                && CardRequirements.isVampire().test(game(), minion)) {
            StandardGameActions.payBlood(minion, amount);
        } else if ("BLOOD_OR_LIFE".equals(kind)) {
            if (CardRequirements.isVampire().test(game(), minion)) {
                StandardGameActions.payBlood(minion, amount);
            } else {
                minion.set(Attributes.LIFE, Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - amount));
            }
        }
    }

    /**
     * Deducts all active block-attempt costs from {@code minion}.
     *
     * @param minion the blocking minion
     */
    public void payBlockAttemptCosts(View minion) {
        for (String spec : blockAttemptCosts()) {
            payBlockAttemptCost(minion, spec);
        }
        if (requiresPassiveBloodOrLifeBlockCost(minion)) {
            payBlockAttemptCost(minion, "BLOOD_OR_LIFE:1");
        }
        if (requiresRedcapWilderBlockCost(minion)) {
            payBlockAttemptCost(minion, "BLOOD:1");
        }
        if (isParijatBlockCostActive() && minion != null) {
            PlayerView ctrl = game().getView(minion.controllerId(), PlayerView.class);
            List<CardView> lib = ctrl.library();
            if (!lib.isEmpty()) {
                lib.getFirst().moveTo(Region.ASH_HEAP);
                ctrl.reconcile();
            }
        }
    }

    /**
     * Withdraws the currently declared blocking minion when the defending player
     * declines
     * to pay a newly introduced block-attempt cost, returning to
     * {@link ActionState#SELECT_BLOCKERS} with impulse on the defending player so
     * another
     * blocker can be chosen.
     */
    public void withdrawBlockForUnpaidCost() {
        UUID blockerControllerId = currentBlockingPlayerId().orElseGet(this::actingPlayerId);
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, blockerControllerId);
        syncGameWindow();
    }

    /**
     * Declines blocking for the specified player, clearing any active block
     * attempt, finalizing that player's block decline, and advancing to the next
     * normal blocker, opening Tier-2 cross-table blocking, or entering
     * {@link ActionState#BLOCKS_DECLINED} (or {@link ActionState#RESOLVING}
     * if no active defending player remains).
     *
     * @param playerId the defending player declining blocks, must not be
     *                 null
     * @throws EngineInvalidArgumentException if not in an active step or caller
     *                                        cannot decline blocks or lacks impulse
     */
    public void declineBlocks(UUID playerId) {
        TraceContext context = TraceContext.of(this, "declineBlocks")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.SELECT_BLOCKERS || state() == ActionState.BLOCK_ATTEMPT,
                "Cannot decline blocks in state ${this.actionStep}");
        context.require(() -> canPlayerDeclineBlocks(playerId),
                "Player is not the current blocking player");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");

        blockingMinionId().ifPresent(this::addAttemptedBlocker);
        set(Attributes.BLOCKING_MINION, (UUID) null);
        addDeclinedBlockPlayer(playerId);
        advanceAfterBlockDecline();
        context.leave();
    }

    /**
     * Declares the action blocked by the currently declared blocking minion,
     * allowed only when a blocking minion is declared and
     * {@code intercept() >= stealth()}.
     * Hands impulse to the blocking player one last time (with
     * {@code consecutivePasses = order.size() - 1})
     * so they may play final reactions before resolving as
     * {@link ActionOutcome#BLOCKED}, or
     * resolves immediately when only one player is in the impulse ring or the
     * blocking player is
     * the acting player.
     *
     * @param playerId the acting player UUID, must not be null
     * @throws EngineInvalidArgumentException if not in
     *                                        {@link ActionState#BLOCK_ATTEMPT},
     *                                        unblocked,
     *                                        not holding impulse, or
     *                                        {@code intercept() < stealth()}
     */
    public void declareBlocked(UUID playerId) {
        TraceContext context = TraceContext.of(this, "declareBlocked")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.BLOCK_ATTEMPT,
                "Cannot declare blocked outside BLOCK_ATTEMPT");
        context.require(() -> blockingMinionId().isPresent(),
                "Cannot declare blocked without a blocking minion");
        context.require(() -> playerId.equals(actingPlayerId()),
                "Only the acting player can declare the action blocked");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Acting player does not hold action impulse");
        context.require(() -> intercept() >= stealth(),
                "Cannot declare blocked when stealth exceeds intercept");

        UUID blockingPlayerId = blockingMinion()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .orElse(actingPlayerId());
        actingMinion().ifPresent(actor -> {
            boolean hasTerrifyingVisage = actor.attachedViews().stream()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && "102343".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (hasTerrifyingVisage) {
                findPlayerView(game(), blockingPlayerId)
                        .filter(bp -> !bp.isOusted())
                        .ifPresent(bp -> {
                            net.vekn.vtes.effects.StandardGameActions.payPool(game(), bp, 1);
                            game().view().recordActionStatusLog(
                                    blockingPlayerId,
                                    actor.id(),
                                    "102343:blocked",
                                    "Terrifying Visage",
                                    "blocking Methuselah burned 1 pool");
                        });
            }
        });
        List<UUID> order = impulseOrder();
        if (order.size() <= 1 || blockingPlayerId.equals(actingPlayerId())) {
            enterResolving(ActionOutcome.BLOCKED);
        } else {
            set(Attributes.ACTION_STEP, ActionState.ACTION_BLOCKED);
            set(Attributes.CONSECUTIVE_PASSES, order.size() - 1);
            set(Attributes.IMPULSE_PLAYER, blockingPlayerId);
            syncGameWindow();
        }
        context.leave();
    }

    /**
     * Passes action impulse around all active players in {@link #impulseOrder()}.
     * Passing during Tier-2 cross-table block selection finalizes that player's
     * decline to block; once every active player in the impulse ring passes
     * consecutively, advances to the next blocker / Tier 2 /
     * {@link ActionState#BLOCKS_DECLINED}
     * from {@link ActionState#SELECT_BLOCKERS}, resolves as
     * {@link ActionOutcome#BLOCKED} vs. failed block attempt from
     * {@link ActionState#BLOCK_ATTEMPT}, or resolves as
     * {@link ActionOutcome#SUCCESSFUL} from {@link ActionState#BLOCKS_DECLINED}.
     *
     * @param playerId the player passing impulse, must not be null
     * @throws EngineInvalidArgumentException if not in an active step or caller
     *                                        does not hold impulse
     */
    public void passImpulse(UUID playerId) {
        TraceContext context = TraceContext.of(this, "passImpulse")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        ActionState current = state();
        context.require(() -> current == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || current == ActionState.MODIFY_ACTION
                || current == ActionState.SELECT_BLOCKERS
                || current == ActionState.BLOCK_ATTEMPT
                || current == ActionState.ACTION_BLOCKED
                || current == ActionState.BLOCKS_DECLINED
                || current == ActionState.POST_BLOCK
                || current == ActionState.POST_ACTION,
                "Cannot pass action impulse in state ${this.actionStep}");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");

        if (current == ActionState.POST_BLOCK) {
            set(Attributes.POST_BLOCK_DONE, true);
            enterResolving(ActionOutcome.BLOCKED);
            context.leave();
            return;
        }
        if (current == ActionState.POST_ACTION) {
            List<UUID> order = impulseOrder();
            int idx = order.indexOf(playerId);
            if (idx >= 0) {
                for (int i = idx + 1; i < order.size(); i++) {
                    UUID next = order.get(i);
                    if (hasPlayablePostActionReaction(next)) {
                        set(Attributes.IMPULSE_PLAYER, next);
                        syncGameWindow();
                        context.leave();
                        return;
                    }
                }
            }
            set(Attributes.POST_ACTION_DONE, true);
            enterResolving(ActionOutcome.SUCCESSFUL);
            context.leave();
            return;
        }

        List<UUID> order = impulseOrder();
        if (current == ActionState.AS_THE_ACTION_IS_ANNOUNCED || current == ActionState.MODIFY_ACTION) {
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            if (order.size() <= 1) {
                currentBlockingPlayerId().ifPresent(this::addDeclinedBlockPlayer);
                advanceAfterBlockDecline();
            } else {
                int idx = order.indexOf(playerId);
                UUID next = order.get(idx < 0 ? 0 : (idx + 1) % order.size());
                set(Attributes.CONSECUTIVE_PASSES, 1);
                set(Attributes.IMPULSE_PLAYER, next);
                syncGameWindow();
            }
            context.leave();
            return;
        }
        if (current == ActionState.SELECT_BLOCKERS
                && isCrossTableBlockWindowOpen()
                && !playerId.equals(actingPlayerId())
                && !hasDeclinedBlocks(playerId)) {
            addDeclinedBlockPlayer(playerId);
            if (!hasRemainingCrossTableBlockers()) {
                advanceAfterBlockDecline();
                context.leave();
                return;
            }
        }

        int passes = consecutivePasses() + 1;
        set(Attributes.CONSECUTIVE_PASSES, passes);
        if (passes < order.size()) {
            int idx = order.indexOf(playerId);
            UUID next = order.isEmpty() ? actingPlayerId() : order.get(idx < 0 ? 0 : (idx + 1) % order.size());
            set(Attributes.IMPULSE_PLAYER, next);
            syncGameWindow();
            context.leave();
            return;
        }

        if (current == ActionState.SELECT_BLOCKERS) {
            currentBlockingPlayerId().ifPresent(this::addDeclinedBlockPlayer);
            advanceAfterBlockDecline();
            context.leave();
            return;
        }

        if (current == ActionState.BLOCKS_DECLINED) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            enterResolving(ActionOutcome.SUCCESSFUL);
            context.leave();
            return;
        }

        if (current == ActionState.ACTION_BLOCKED) {
            UUID blockerId = blockingMinionId().orElse(null);
            UUID blockerPlayerId = currentBlockingPlayerId().orElse(actingPlayerId());
            game().view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_succeeded",
                    "Block succeeded",
                    "intercept " + intercept() + " vs stealth " + stealth());
            enterResolving(ActionOutcome.BLOCKED);
            context.leave();
            return;
        }

        // BLOCK_ATTEMPT with full-table passes
        if (intercept() >= stealth()) {
            UUID blockerId = blockingMinionId().orElse(null);
            UUID blockerPlayerId = currentBlockingPlayerId().orElse(actingPlayerId());
            game().view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_succeeded",
                    "Block succeeded",
                    "intercept " + intercept() + " vs stealth " + stealth());
            enterResolving(ActionOutcome.BLOCKED);
        } else {
            UUID blockerId = blockingMinionId().orElse(null);
            UUID blockerPlayerId = currentBlockingPlayerId().orElse(actingPlayerId());
            game().view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_failed",
                    "Block failed",
                    "intercept " + intercept() + " vs stealth " + stealth());
            returnFromFailedBlock(blockerId);
        }
        context.leave();
    }

    /**
     * Hook invoked immediately after an {@link ActionEffectView} attaches to this
     * action: resets consecutive passes, invokes
     * {@link ActionEffectDefinition#onAttach}, triggers
     * required block declarations if applicable (updating
     * {@link Attributes#BLOCK_ATTEMPT} before
     * entering {@link ActionState#BLOCK_ATTEMPT}), and enforces block restrictions.
     *
     * @param effectView the newly attached effect view, must not be null
     */
    public void onEffectAttached(ActionEffectView effectView) {
        TraceContext context = TraceContext.of(this, "onEffectAttached")
                .argument("effectView", effectView)
                .requireNonNull(effectView, "ActionEffectView is null")
                .enter();
        set(Attributes.CONSECUTIVE_PASSES, 0);
        ActionEffectDefinition def = effectView.definition();
        def.onAttach(game(), this, effectView);
        if (effectView.effectKind() == GameActionType.MODIFIER) {
            effectView.optionalId(Attributes.SOURCE_CARD)
                    .flatMap(id -> findView(game(), id))
                    .ifPresent(card -> net.vekn.vtes.effects.StandardGameActions
                            .recordActionDisciplines(this, card));
        } else if (effectView.effectKind() == GameActionType.REACTION
                && effectView.optionalId(Attributes.SOURCE_CARD).isPresent()) {
            attachedEffects().stream()
                    .filter(eff -> "102263_2".equals(eff.definition().id())
                            && !eff.optionalBoolean(Attributes.NEXT_REACTION_COST_CONSUMED, false))
                    .findFirst()
                    .ifPresent(eff -> eff.set(Attributes.NEXT_REACTION_COST_CONSUMED, true));
        }
        if (def.requiresBlockDeclaration() && blockingMinionId().isEmpty()) {
            effectView.optionalId(Attributes.TARGET_MINION)
                    .flatMap(id -> findView(game(), id))
                    .or(effectView::subject)
                    .ifPresent(minion -> declareBlockFromReaction(minion, effectView));
        }
        if (state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && effectView.effectKind() == GameActionType.MODIFIER
                && !def.isAsActionIsAnnounced()) {
            set(Attributes.ACTION_STEP, ActionState.MODIFY_ACTION);
        }
        if (state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state() == ActionState.MODIFY_ACTION
                || state() == ActionState.SELECT_BLOCKERS
                || state() == ActionState.BLOCK_ATTEMPT
                || state() == ActionState.BLOCKS_DECLINED) {
            enforceBlockRestrictions();
            syncGameWindow();
        } else if (state() == ActionState.ACTION_BLOCKED) {
            syncGameWindow();
        } else if (state() == ActionState.REFERENDUM) {
            game().view().currentReferendum().ifPresent(ref -> ref.onEffectAttached(effectView));
        }
        context.leave();
    }

    /**
     * Appends automatic gameplay delta summaries (stealth, intercept, bleed, hunt, votes,
     * block declarations, redirections, and action cancellations) to {@code actionView}'s
     * {@link ActionLogView} entry after attaching {@code effectView}.
     *
     * @param actionView         the committed modifier or reaction game action view
     * @param effectView         the newly attached action effect view
     * @param stealthBefore      effective action stealth prior to attachment
     * @param interceptBefore    effective action intercept prior to attachment
     * @param bleedBefore        effective bleed amount prior to attachment
     * @param huntBefore         effective hunt amount prior to attachment
     * @param votesBefore        action-level bonus votes prior to attachment
     * @param hadBlockerBefore   whether a blocking minion was already declared prior to attachment
     * @param targetPlayerBefore target player UUID prior to attachment, or {@code null}
     * @param subjectVotesBefore subject minion bonus votes prior to attachment
     */
    public void recordEffectLogDeltas(
            GameActionView actionView,
            ActionEffectView effectView,
            int stealthBefore,
            int interceptBefore,
            int bleedBefore,
            int huntBefore,
            int votesBefore,
            boolean hadBlockerBefore,
            UUID targetPlayerBefore,
            int subjectVotesBefore) {
        if (actionView == null || effectView == null) {
            return;
        }
        UUID logId = actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null);
        if (logId == null) {
            return;
        }
        List<String> deltas = new ArrayList<>();

        int stealthDelta = stealth() - stealthBefore;
        if (stealthDelta != 0) {
            deltas.add(formatSigned(stealthDelta) + " stealth");
        }

        int interceptDelta;
        boolean startedBlock = !hadBlockerBefore && blockingMinionId().isPresent();
        if (hadBlockerBefore) {
            interceptDelta = intercept() - interceptBefore;
        } else {
            interceptDelta = computeEffectAttributeDelta(effectView, Attributes.INTERCEPT);
        }
        if (interceptDelta != 0) {
            deltas.add(formatSigned(interceptDelta) + " intercept");
        }
        if (startedBlock) {
            deltas.add("declares block (intercept " + intercept() + " vs stealth " + stealth() + ")");
        }

        int bleedDelta = bleedAmount() - bleedBefore;
        if (bleedDelta != 0) {
            deltas.add(formatSigned(bleedDelta) + " bleed");
        }

        int huntDelta = huntAmount() - huntBefore;
        if (huntDelta != 0) {
            deltas.add(formatSigned(huntDelta) + " hunt");
        }

        int subjectVotesAfter = actionView.subject()
                .map(s -> s.integerValue(Attributes.VOTES, 0).value())
                .orElse(subjectVotesBefore);
        int votesDelta = (integerValue(Attributes.VOTES, 0).value() - votesBefore)
                + (subjectVotesAfter - subjectVotesBefore);
        if (votesDelta != 0) {
            deltas.add(formatSigned(votesDelta) + " votes");
        }

        UUID targetPlayerAfter = targetPlayerId().orElse(null);
        if (targetPlayerAfter != null && !targetPlayerAfter.equals(targetPlayerBefore)) {
            String targetName = findView(game(), targetPlayerAfter)
                    .flatMap(v -> v.optionalString(Attributes.PLAYER_NAME))
                    .orElse("Player");
            deltas.add("redirected to " + targetName);
        }

        if (outcome().filter(o -> o == ActionOutcome.FAILED).isPresent()) {
            deltas.add("action ended");
        }

        if (!deltas.isEmpty()) {
            game().view().appendActionLogDetail(logId, String.join(" · ", deltas));
        }
    }

    private int computeEffectAttributeDelta(ActionEffectView effectView, String attribute) {
        Value<String> val = Value.of("0");
        for (AttributeEffect ae : effectView.definition().attributeEffects()) {
            if (attribute.equals(ae.attribute()) && ae.test(effectView, this)) {
                val = ae.alter(this, val);
            }
        }
        return Conversions.optionalInteger(val.value()).orElse(0);
    }

    private static String formatSigned(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    /**
     * Marks an active action as failed without being blocked
     * ({@link ActionOutcome#FAILED}) if it
     * has not yet entered resolution.
     */
    public void fail() {
        ActionState current = state();
        if (current == ActionState.DECLARED
                || current == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || current == ActionState.MODIFY_ACTION
                || current == ActionState.SELECT_BLOCKERS
                || current == ActionState.BLOCK_ATTEMPT
                || current == ActionState.ACTION_BLOCKED
                || current == ActionState.BLOCKS_DECLINED) {
            enterResolving(ActionOutcome.FAILED);
        }
    }

    /**
     * Cancels this action due to Change of Target when a minion attempts to block:
     * clears the
     * blocking minion so it does not lock, unlocks the acting minion, prohibits the
     * acting minion
     * from repeating this action this turn, and ends the action unsuccessfully.
     */
    public void cancelByChangeOfTarget() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        actingMinion().ifPresent(actor -> {
            actor.set(Attributes.LOCKED, false);
            String actionKey = optionalString(Attributes.CARD_ID).orElseGet(() -> definition().id());
            String existing = actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
            String updated = existing.isBlank() ? actionKey : existing + "," + actionKey;
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, updated);
        });
        fail();
    }

    /**
     * Updates this action cleanly when {@code oustedPlayerId} is ousted mid-action:
     * fails the action if the acting player or directed target player was ousted;
     * otherwise advances past an ousted blocking/cross-table/impulse player or
     * resolves {@link ActionOutcome#SUCCESSFUL} when no active opponent remains.
     *
     * @param oustedPlayerId the UUID of the player who was just ousted, must not be
     *                       null
     */
    public void handlePlayerOusted(UUID oustedPlayerId) {
        Objects.requireNonNull(oustedPlayerId, "OustedPlayerId is null");
        ActionState current = state();
        if (current != ActionState.DECLARED
                && current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED) {
            return;
        }
        if (oustedPlayerId.equals(actingPlayerId())
                || (isDirected() && Optional.of(oustedPlayerId).equals(effectiveTargetPlayerId()))) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        if (Optional.of(oustedPlayerId).equals(currentBlockingPlayerId())) {
            set(Attributes.BLOCKING_MINION, (UUID) null);
            if (current == ActionState.BLOCKS_DECLINED) {
                set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
                if (!hasAnyActiveOpponent()) {
                    enterResolving(ActionOutcome.SUCCESSFUL);
                } else if (Optional.of(oustedPlayerId).equals(impulsePlayerId())) {
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    set(Attributes.IMPULSE_PLAYER, actingPlayerId());
                    syncGameWindow();
                }
            } else {
                advanceAfterBlockDecline();
            }
            return;
        }
        if (!hasAnyActiveOpponent()) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            set(Attributes.BLOCKING_MINION, (UUID) null);
            enterResolving(ActionOutcome.SUCCESSFUL);
            return;
        }
        if (isCrossTableBlockWindowOpen() && !hasRemainingCrossTableBlockers()) {
            advanceAfterBlockDecline();
            return;
        }
        if (Optional.of(oustedPlayerId).equals(impulsePlayerId())) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
        }
    }

    /**
     * Validates active participants of this ongoing action during asynchronous
     * state
     * checks: transitions to {@link ActionOutcome#FAILED} if the acting minion left
     * {@link Region#READY}, a directed target player was ousted, or a targeted
     * minion
     * or card moved to {@link Region#ASH_HEAP} or {@link Region#REMOVED} (leaving
     * {@link Region#TORPOR} and {@link Region#UNCONTROLLED} valid), and enforces
     * block
     * restrictions so any invalid or burned blocking minion ceases blocking back to
     * {@link ActionState#SELECT_BLOCKERS}.
     */
    public void validateActiveParticipants() {
        ActionState current = state();
        if (current != ActionState.DECLARED
                && current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED) {
            return;
        }
        Optional<View> actorOpt = actingMinion();
        Region requiredRegion = definition().requiredActorRegion();
        if (actorOpt.isEmpty()
                || actorOpt.get().optionalEnum(Attributes.REGION, Region.class, null) != requiredRegion) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        if (isDirected() && effectiveTargetPlayerId()
                .map(id -> findPlayerView(game(), id).map(PlayerView::isOusted).orElse(true))
                .orElse(false)) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        if (isInvalidTargetEntity(targetMinionId(), targetMinion())
                || isInvalidTargetEntity(targetCardId(), targetCard())) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        enforceBlockRestrictions();
    }

    private static boolean isInvalidTargetEntity(Optional<UUID> idOpt, Optional<View> viewOpt) {
        if (idOpt.isEmpty()) {
            return false;
        }
        Region targetRegion = viewOpt
                .map(v -> v.optionalEnum(Attributes.REGION, Region.class, null))
                .orElse(null);
        return viewOpt.isEmpty()
                || targetRegion == null
                || targetRegion == Region.ASH_HEAP
                || targetRegion == Region.REMOVED;
    }

    /**
     * Transitions this action into {@link ActionState#RESOLVING} with the specified
     * outcome, or starts the referendum pipeline first when an unblocked
     * {@link ActionKind#POLITICAL} action succeeds.
     *
     * @param outcome the final action outcome, must not be null
     */
    /**
     * Fails the ongoing action immediately (e.g., via an external retainer/card
     * effect),
     * transitioning to {@link ActionOutcome#FAILED}.
     */
    public void failAction() {
        enterResolving(ActionOutcome.FAILED);
    }

    /**
     * Resumes a political action suspended for a {@code Yawp Court} ({@code 102199}) combat:
     * conducts the referendum if the acting vampire is still ready, otherwise ends the action
     * without conducting a referendum.
     *
     * @param actingStillReady {@code true} if the acting vampire is still ready and uncontested
     */
    public void resumeAfterYawpCourt(boolean actingStillReady) {
        set(Attributes.YAWP_COURT_IN_COMBAT, (String) null);
        if (actingStillReady) {
            enterResolving(ActionOutcome.SUCCESSFUL);
        } else {
            finishReferendum(ActionOutcome.FAILED);
        }
    }

    /**
     * Fails this ongoing action immediately via a card effect (e.g., {@code Yoruba Shrine}),
     * entering resolution with {@link ActionOutcome#FAILED}.
     */
    public void failFromEffect() {
        enterResolving(ActionOutcome.FAILED);
    }

    void enterResolving(ActionOutcome outcome) {
        Objects.requireNonNull(outcome, "ActionOutcome is null");
        if (outcome == ActionOutcome.BLOCKED) {
            burnUnlicensedTaxicabIfBlockedByPrinceOrArchbishop();
        }
        if (outcome == ActionOutcome.SUCCESSFUL
                && actionKind() == ActionKind.POLITICAL
                && state() != ActionState.REFERENDUM) {
            if (!optionalBoolean(Attributes.YAWP_COURT_CHECKED, false)
                    && net.vekn.vtes.effects.StandardGameActions.openYawpCourtIfApplicable(game(), this)) {
                return;
            }
            startReferendum();
            return;
        }
        finishReferendum(outcome);
    }

    private void burnUnlicensedTaxicabIfBlockedByPrinceOrArchbishop() {
        View blocker = blockingMinionId().flatMap(id -> findView(game(), id)).orElse(null);
        if (blocker == null) {
            return;
        }
        String title = blocker.value(Attributes.TITLE, "").value();
        if (!"Prince".equalsIgnoreCase(title) && !"Archbishop".equalsIgnoreCase(title)) {
            return;
        }
        View acting = findView(game(), actingMinionId()).orElse(null);
        if (acting == null) {
            return;
        }
        for (View attached : List.copyOf(acting.attachedViews())) {
            if ("102078".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))
                    && attached instanceof CardView cv) {
                cv.set(Attributes.ATTACHED_TO, (UUID) null);
                cv.moveTo(Region.ASH_HEAP);
            }
        }
    }

    /**
     * Completes a referendum-backed political action by transitioning directly to
     * {@link ActionState#RESOLVING} with {@code finalOutcome} and enqueueing
     * {@link ResolveActionEvent}.
     *
     * @param finalOutcome the final action outcome, must not be null
     */
    void finishReferendum(ActionOutcome finalOutcome) {
        Objects.requireNonNull(finalOutcome, "ActionOutcome is null");
        set(Attributes.ACTION_OUTCOME, finalOutcome);
        set(Attributes.ACTION_STEP, ActionState.RESOLVING);
        set(Attributes.IMPULSE_PLAYER, (UUID) null);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        ResolveActionEvent resolveEvent = Events.resolveAction(id());
        if (game().queue().stream().noneMatch(resolveEvent::equals)) {
            game().queue().pushFirst(resolveEvent);
        }
    }

    private void startReferendum() {
        String refDefId = definition().referendumDefinitionId().orElse(actionDefinitionId());
        ReferendumDefinition refDef = game().referendumDefinitions().byId(refDefId);
        set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        set(Attributes.ACTION_STEP, ActionState.REFERENDUM);
        set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.IMPULSE_PLAYER, (UUID) null);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        game().view().startReferendumTerms(
                refDef.termsGameActionId(),
                actingPlayerId(),
                actingMinionId(),
                id(),
                sourceCardId().orElse(null));
    }

    private void returnFromFailedBlock(UUID blockerId) {
        addAttemptedBlocker(blockerId);
        returnToSelectBlockers();
    }

    private void returnToSelectBlockers() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        Optional<UUID> currentBlocker = currentBlockingPlayerId();
        if (currentBlocker.isPresent()) {
            UUID blockerOwnerId = currentBlocker.get();
            boolean keepNormalBlocker = isNormalBlockingPlayer(blockerOwnerId)
                    && !hasDeclinedBlocks(blockerOwnerId)
                    && isActivePlayerView(blockerOwnerId);
            if (!keepNormalBlocker) {
                set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            }
        }
        set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        syncGameWindow();
    }

    private void advanceAfterBlockDecline() {
        List<UUID> order = blockingOrder();
        UUID nextNormal = null;
        for (UUID candidateId : order) {
            if (isActivePlayerView(candidateId) && !hasDeclinedBlocks(candidateId)) {
                nextNormal = candidateId;
                break;
            }
        }
        if (nextNormal != null) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, nextNormal);
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
            return;
        }
        if (hasRemainingCrossTableBlockers()) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
            return;
        }
        set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        if (hasAnyActiveOpponent()) {
            set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
            return;
        }
        enterResolving(ActionOutcome.SUCCESSFUL);
    }

    /**
     * Returns whether the given non-acting Methuselah currently has at least one
     * playable {@link ActionEffectDefinition#isUsablePostAction()} reaction card in
     * hand for an in-play minion they control during {@link ActionState#POST_ACTION}.
     *
     * @param playerId Methuselah entity UUID to check
     * @return {@code true} if that player can play a post-action reaction right now
     */
    public boolean hasPlayablePostActionReaction(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId()) || state() != ActionState.POST_ACTION) {
            return false;
        }
        Optional<PlayerView> playerOpt = findPlayerView(game(), playerId);
        if (playerOpt.isEmpty() || playerOpt.get().isOusted()) {
            return false;
        }
        PlayerView player = playerOpt.get();
        UUID previousImpulse = impulsePlayerId().orElse(null);
        set(Attributes.IMPULSE_PLAYER, playerId);
        try {
            return player.hand().stream()
                    .map(CardView::card)
                    .flatMap(card -> card.gameActionIds().stream()
                            .map(id -> game().gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(def -> def.type() == GameActionType.REACTION)
                            .filter(def -> game().actionEffectDefinitions().findById(def.id())
                                    .map(ActionEffectDefinition::isUsablePostAction)
                                    .orElse(false))
                            .filter(def -> game().views()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .anyMatch(v -> def.isAssignable(game(), v) && def.isUsable(game(), v))))
                    .findFirst()
                    .isPresent();
        } finally {
            set(Attributes.IMPULSE_PLAYER, previousImpulse);
        }
    }

    /**
     * Transitions this action into {@link ActionState#POST_ACTION} with impulse on
     * the
     * acting player so post-action modifiers (e.g. {@code Shadow Cast [OBL]},
     * {@code Shadow Cloak [OBL]}) may be played.
     */
    public void enterPostAction() {
        set(Attributes.POST_ACTION_DONE, true);
        set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        syncGameWindow();
    }

    /**
     * Transitions a blocked action into {@link ActionState#POST_BLOCK} with impulse
     * on
     * the acting player so post-block modifiers (e.g. {@code Go-getter [OBF]}) may
     * be played.
     */
    public void enterPostBlockForActingPlayer() {
        set(Attributes.ACTION_STEP, ActionState.POST_BLOCK);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        game().view().setWindow(GameWindow.ACTION_DECLARATION);
    }

    /**
     * Continues a blocked action as if unblocked (used by {@code Go-getter [OBF]}),
     * clearing blocking state and entering {@link ActionState#BLOCKS_DECLINED}.
     */
    public void continueAfterBlock() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.ACTION_OUTCOME, (String) null);
        set(Attributes.POST_BLOCK_DONE, true);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        syncGameWindow();
    }

    private void syncGameWindow() {
        if (game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            return;
        }
        ActionState current = state();
        if (current == ActionState.POST_ACTION) {
            game().view().setWindow(GameWindow.POST_ACTION);
            return;
        }
        if (current == ActionState.POST_BLOCK) {
            game().view().setWindow(GameWindow.REACTION_WINDOW);
            return;
        }
        if (current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED) {
            return;
        }
        Optional<UUID> impulse = impulsePlayerId();
        if (impulse.isPresent() && impulse.get().equals(actingPlayerId())) {
            game().view().setWindow(GameWindow.ACTION_DECLARATION);
        } else if (impulse.isPresent()) {
            game().view().setWindow(GameWindow.REACTION_WINDOW);
        }
    }

    private boolean isActivePlayerView(UUID playerId) {
        return findPlayerView(game(), playerId)
                .map(p -> !p.isOusted())
                .orElse(false);
    }

    private void addIfActive(List<UUID> target, UUID playerId) {
        if (playerId != null && !target.contains(playerId) && isActivePlayerView(playerId)) {
            target.add(playerId);
        }
    }

    private List<UUID> activePlayersClockwiseFrom(UUID startPlayerId) {
        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new LinkedHashSet<>();
        UUID cursor = startPlayerId;
        while (cursor != null && visited.add(cursor)) {
            Optional<PlayerView> playerOpt = findPlayerView(game(), cursor);
            if (playerOpt.isEmpty()) {
                break;
            }
            PlayerView player = playerOpt.get();
            if (!player.isOusted()) {
                result.add(cursor);
            }
            cursor = player.optionalId(Attributes.PREY).orElse(null);
        }
        game().views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted() && !result.contains(p.id()))
                .map(View::id)
                .forEach(result::add);
        return result;
    }

    private void addDeclinedBlockPlayer(UUID playerId) {
        if (playerId == null) {
            return;
        }
        List<UUID> current = new ArrayList<>(declinedBlockPlayerIds());
        if (!current.contains(playerId)) {
            current.add(playerId);
            setUuidCsv(Attributes.DECLINED_BLOCK_PLAYERS, current);
        }
    }

    private boolean hasRemainingCrossTableBlockers() {
        UUID actorId = actingPlayerId();
        return activePlayersClockwiseFrom(actorId).stream()
                .anyMatch(id -> !id.equals(actorId) && !hasDeclinedBlocks(id));
    }

    private boolean hasAnyActiveOpponent() {
        UUID actorId = actingPlayerId();
        return activePlayersClockwiseFrom(actorId).stream()
                .anyMatch(id -> !id.equals(actorId));
    }

    private void requireNoOpenGameActionOrCancelWindow(TraceContext context) {
        context.require(() -> game().view().currentWindow() != GameWindow.CANCEL_WINDOW,
                "Cannot advance action while cancel window is open");
        context.require(() -> game().view().currentGameAction().isEmpty(),
                "Cannot advance action while a game action is on the stack");
    }

    private ActionDefinition resolveDefinition() {
        String actionDefId = mandatoryString(Attributes.ACTION_DEFINITION_ID);
        TraceContext context = TraceContext.of(this, "resolveDefinition")
                .argument("actionDefinitionId", actionDefId);
        if (actionDefId.isBlank()) {
            throw context.noSuchElement("ActionDefinitionId attribute is blank").build();
        }
        try {
            return game().actionDefinitions().byId(actionDefId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("ActionDefinition '${actionDefinitionId}' not found")
                    .cause(e)
                    .build();
        }
    }

    private static List<String> parseCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return Collections.unmodifiableList(values);
    }

    private static List<UUID> parseUuidCsv(String raw) {
        List<String> tokens = parseCsv(raw);
        if (tokens.isEmpty()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>(tokens.size());
        for (String token : tokens) {
            ids.add(Conversions.toId(token));
        }
        return Collections.unmodifiableList(ids);
    }

    private void setUuidCsv(String attribute, List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            set(attribute, (String) null);
        } else {
            set(attribute, String.join(",", ids.stream().map(UUID::toString).toList()));
        }
    }

    private void addAttemptedBlocker(UUID minionId) {
        if (minionId == null) {
            return;
        }
        List<UUID> current = new ArrayList<>(attemptedBlockerIds());
        if (!current.contains(minionId)) {
            current.add(minionId);
            setUuidCsv(Attributes.ATTEMPTED_BLOCKERS, current);
        }
    }

    @Override
    public void reconcile() {
        super.reconcile();
        this.definition = resolveDefinition();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.ACTION);
    }

    /**
     * Fluent builder for constructing and registering {@link ActionView} entities.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private String actionDefinitionId;
        private String cardId;
        private UUID sourceCardId;
        private UUID actingMinionId;
        private UUID actingPlayerId;
        private String effectLevel;
        private ActionKind actionKind = ActionKind.OTHER;
        private boolean directed;
        private int baseStealth;
        private int baseBleed;
        private List<UUID> blockingOrder = List.of();
        private final List<String> argumentOrder = new ArrayList<>();
        private final Map<String, String> attributes = new HashMap<>();

        /**
         * Constructs a new builder for {@link ActionView}.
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
         * Sets an explicit UUID for the action entity.
         *
         * @param id the entity UUID
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the mandatory ongoing {@link ActionDefinition} identifier.
         *
         * @param actionDefinitionId the action definition ID
         * @return this builder
         */
        public Builder actionDefinitionId(String actionDefinitionId) {
            this.actionDefinitionId = actionDefinitionId;
            return this;
        }

        /**
         * Sets the optional static card identifier backing this action.
         *
         * @param cardId the static card ID
         * @return this builder
         */
        public Builder cardId(String cardId) {
            this.cardId = cardId;
            return this;
        }

        /**
         * Sets the optional physical source card entity UUID.
         *
         * @param sourceCardId the source card UUID
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the acting minion UUID.
         *
         * @param actingMinionId the acting minion UUID
         * @return this builder
         */
        public Builder actingMinionId(UUID actingMinionId) {
            this.actingMinionId = actingMinionId;
            return this;
        }

        /**
         * Sets the acting Methuselah player UUID.
         *
         * @param actingPlayerId the acting player UUID
         * @return this builder
         */
        public Builder actingPlayerId(UUID actingPlayerId) {
            this.actingPlayerId = actingPlayerId;
            return this;
        }

        /**
         * Sets the optional play-mode effect level marker.
         *
         * @param effectLevel the effect level marker
         * @return this builder
         */
        public Builder effectLevel(String effectLevel) {
            this.effectLevel = effectLevel;
            return this;
        }

        /**
         * Sets the semantic {@link ActionKind}.
         *
         * @param actionKind the action kind, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionKind} is null
         */
        public Builder actionKind(ActionKind actionKind) {
            this.actionKind = Objects.requireNonNull(actionKind, "ActionKind is null");
            return this;
        }

        /**
         * Sets whether this action is directed at another Methuselah.
         *
         * @param directed {@code true} if directed; {@code false} if undirected
         * @return this builder
         */
        public Builder directed(boolean directed) {
            this.directed = directed;
            return this;
        }

        /**
         * Sets the initial base stealth value of this action.
         *
         * @param baseStealth base stealth value
         * @return this builder
         */
        public Builder baseStealth(int baseStealth) {
            this.baseStealth = baseStealth;
            return this;
        }

        /**
         * Sets the initial innate bleed bonus of this action.
         *
         * @param baseBleed base bleed bonus value
         * @return this builder
         */
        public Builder baseBleed(int baseBleed) {
            this.baseBleed = baseBleed;
            return this;
        }

        /**
         * Sets the ordered list of eligible blocking player UUIDs.
         *
         * @param blockingOrder list of blocking player UUIDs, must not be null
         * @return this builder
         * @throws NullPointerException if {@code blockingOrder} is null
         */
        public Builder blockingOrder(List<UUID> blockingOrder) {
            this.blockingOrder = List.copyOf(Objects.requireNonNull(blockingOrder, "BlockingOrder is null"));
            return this;
        }

        /**
         * Records a gathered argument name and serialized value on the constructed
         * action entity.
         *
         * @param name  the argument name, must not be null
         * @param value the argument value, must not be null
         * @return this builder
         * @throws NullPointerException if {@code name} or {@code value} is null
         */
        public Builder argument(String name, Object value) {
            Objects.requireNonNull(name, "Argument name is null");
            Objects.requireNonNull(value, "Argument value is null");
            if (!argumentOrder.contains(name)) {
                argumentOrder.add(name);
            }
            attributes.put(name, value.toString());
            return this;
        }

        /**
         * Builds and registers the {@link ActionView} entity in the game.
         *
         * @return the registered action view
         * @throws IllegalStateException        if {@code game} is null
         * @throws EngineNoSuchElementException if {@code actionDefinitionId} is
         *                                      missing, blank,
         *                                      or cannot be found, or if
         *                                      {@code actingMinionId}
         *                                      or {@code actingPlayerId} is missing
         */
        public ActionView build() {
            if (game == null) {
                throw new IllegalStateException("Game is null");
            }
            TraceContext context = TraceContext.of(game, "ActionView.Builder.build")
                    .argument("actionDefinitionId", actionDefinitionId)
                    .argument("actingMinionId", actingMinionId)
                    .argument("actingPlayerId", actingPlayerId);
            if (actionDefinitionId == null || actionDefinitionId.isBlank()) {
                throw context.noSuchElement("ActionDefinition is missing").build();
            }
            try {
                game.actionDefinitions().byId(actionDefinitionId);
            } catch (NoSuchElementException e) {
                throw context.noSuchElement("ActionDefinition '${actionDefinitionId}' not found")
                        .cause(e)
                        .build();
            }
            if (actingMinionId == null) {
                throw context.noSuchElement("Acting minion ID is missing for ActionView").build();
            }
            if (actingPlayerId == null) {
                throw context.noSuchElement("Acting player ID is missing for ActionView").build();
            }

            UUID entityId = id != null ? id : UUID.randomUUID();
            Entity.Builder entityBuilder = Entity.builder()
                    .id(entityId)
                    .type(EntityType.ACTION)
                    .attributes(attributes)
                    .attribute(Attributes.OWNER, game.id())
                    .attribute(Attributes.CONTROLLER, game.id())
                    .attribute(Attributes.ACTION_DEFINITION_ID, actionDefinitionId)
                    .attribute(Attributes.SUBJECT, actingMinionId)
                    .attribute(Attributes.ACTING_MINION, actingMinionId)
                    .attribute(Attributes.ACTING_PLAYER, actingPlayerId)
                    .attribute(Attributes.ACTION_KIND, actionKind)
                    .attribute(Attributes.DIRECTED, directed)
                    .attribute(Attributes.ACTION_STEP, ActionState.DECLARED)
                    .attribute(Attributes.BLOCK_ATTEMPT, 0)
                    .attribute(Attributes.CONSECUTIVE_PASSES, 0)
                    .attribute(Attributes.EFFECT_SEQUENCE, 0)
                    .attribute(Attributes.STEALTH, baseStealth);

            if (baseBleed != 0) {
                entityBuilder.attribute(Attributes.BLEED_AMOUNT, baseBleed);
            }

            if (cardId != null) {
                entityBuilder.attribute(Attributes.CARD_ID, cardId);
            }
            if (sourceCardId != null) {
                entityBuilder.attribute(Attributes.SOURCE_CARD, sourceCardId);
            }
            if (effectLevel != null) {
                entityBuilder.attribute(Attributes.EFFECT_LEVEL, effectLevel);
            }
            if (!argumentOrder.isEmpty()) {
                entityBuilder.attribute(Attributes.ARGUMENTS, String.join(",", argumentOrder));
            }
            if (!blockingOrder.isEmpty()) {
                entityBuilder.attribute(Attributes.BLOCKING_ORDER,
                        String.join(",", blockingOrder.stream().map(UUID::toString).toList()));
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);

            ActionView view = game.getView(entityId, ActionView.class);
            view.reconcile();
            return view;
        }
    }
}
