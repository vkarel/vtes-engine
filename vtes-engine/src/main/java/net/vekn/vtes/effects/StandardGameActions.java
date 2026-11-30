package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.currentActionByOtherPlayer;
import static net.vekn.vtes.cards.CardRequirements.currentActionType;
import static net.vekn.vtes.cards.CardRequirements.hasCardsInLibrary;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCrypt;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;

/**
 * Factory and registry of standard game actions defined by the VTES rules
 * engine.
 */
public final class StandardGameActions {
    /**
     * Standard game action identifier for drawing a card from the library.
     */
    public static final String DRAW_CARD = "standard_draw_card";

    /**
     * Standard game action identifier for discarding a card from hand to the ash
     * heap.
     */
    public static final String DISCARD_CARD = "standard_discard_card";

    /**
     * Game action identifier for concurrent secret number selection on
     * {@code Game of Malkav}.
     */
    public static final String GAME_OF_MALKAV_CHOOSE = "100800:choose";

    /**
     * Standard game action identifier for the internal {@code PAY_COST} window
     * holder.
     */
    public static final String PAY_COST = CardCostCalculator.PAY_COST_ACTION_ID;

    /**
     * Standard game action identifier for paying remaining card/action cost from
     * default sources.
     */
    public static final String PAY_REMAINING_COST = CardCostCalculator.PAY_REMAINING_COST_ACTION_ID;

    /**
     * Standard game action identifier for transferring pool to a vampire in the
     * uncontrolled region.
     */
    public static final String INFLUENCE_TO = "standard_influence_to";

    /**
     * Standard game action identifier for transferring blood from a vampire in the
     * uncontrolled region to pool.
     */
    public static final String INFLUENCE_FROM = "standard_influence_from";

    /**
     * Standard game action identifier for moving an uncontrolled vampire to the
     * ready region
     * once its blood counters meet or exceed its capacity.
     */
    public static final String INFLUENCE_OUT = "standard_influence_out";

    /**
     * Standard game action identifier for drawing one card from the crypt into the
     * uncontrolled region during the influence phase at a cost of 4 transfers and 1
     * pool.
     */
    public static final String INFLUENCE_DRAW_CRYPT = "standard_influence_draw_crypt";

    /**
     * Standard game action identifier for bleeding a Methuselah with a ready crypt
     * minion.
     */
    public static final String BLEED = "standard_bleed";

    /**
     * Standard game action identifier for hunting to gain 1 blood with a ready
     * vampire.
     */
    public static final String HUNT = "standard_hunt";

    /**
     * Standard game action identifier for rescuing a vampire from torpor.
     */
    public static final String RESCUE = "standard_rescue";

    /**
     * Standard game action identifier for committing diablerie on a vampire in
     * torpor.
     */
    public static final String DIABLERIE = "standard_diablerie";

    /**
     * Standard game action identifier for paying blood during the unlock phase to
     * continue contesting a title.
     */
    public static final String PAY_TITLE_CONTEST = "standard_pay_title_contest";

    /**
     * Standard game action identifier for yielding a contested title during the
     * unlock phase.
     */
    public static final String YIELD_TITLE_CONTEST = "standard_yield_title_contest";

    /**
     * Standard game action identifier for paying 1 pool during the unlock phase to
     * continue contesting a unique permanent.
     */
    public static final String PAY_PERMANENT_CONTEST = "standard_pay_permanent_contest";

    /**
     * Standard game action identifier for yielding a contested unique permanent
     * during the unlock phase (moving it to its owner's ash heap).
     */
    public static final String YIELD_PERMANENT_CONTEST = "standard_yield_permanent_contest";

    /**
     * Standard game action identifier for gaining 1 pool during the unlock phase
     * while controlling
     * The Edge (once per unlock phase, without burning The Edge).
     */
    public static final String EDGE_UNLOCK_POOL = "standard_edge_unlock_pool";

    /**
     * Standard game action identifier for ending the active player's current turn
     * phase
     * once no mandatory game actions remain unresolved.
     */
    public static final String END_PHASE = "standard_end_phase";

    /**
     * Standard game action identifier for passing cancel-window priority to the
     * next
     * Methuselah in cancel order (or closing the cancel window if all eligible
     * players
     * have passed).
     */
    public static final String PASS_CANCEL_PRIORITY = "standard_pass_cancel_priority";

    /**
     * Standard game action identifier for casting votes during an active
     * referendum's
     * {@link ReferendumState#POLLING} step (from a player, a controlled minion, or
     * burning The Edge).
     */
    public static final String CAST_VOTES = "standard_cast_votes";

    /**
     * Standard game action identifier for casting a Priscus sub-referendum ballot
     * during an
     * active referendum's {@link ReferendumState#POLLING} step.
     */
    public static final String CAST_BALLOT = "standard_cast_ballot";

    private static final BiPredicate<Game, View> READY_MINION_ACTION = allOf(
            inPhase(Phase.MINION),
            isActivePlayer(),
            isReadyAndUnlocked());

    private StandardGameActions() {
    }

    private static BiPredicate<Game, View> hasTransfers(int minTransfers) {
        return (game, subject) -> {
            if (subject instanceof PlayerView player) {
                return player.transfers() >= minTransfers;
            }
            return subject != null
                    && subject.optionalId(Attributes.CONTROLLER).isPresent()
                    && subject.controller().as(PlayerView.class).transfers() >= minTransfers;
        };
    }

    private static BiPredicate<Game, View> hasDiscardActions(int minActions) {
        return (game, subject) -> subject instanceof PlayerView player
                && player.discardActions() >= minActions;
    }

    private static View requireUncontrolledSubject(GameActionView actionView, String actionName) {
        TraceContext actionContext = TraceContext.of(actionView, actionName);
        View card = actionView.subject()
                .orElseThrow(
                        () -> actionContext.noSuchElement("Subject is missing for " + actionName + " action").build());
        TraceContext cardContext = TraceContext.of(card, actionName);
        cardContext.require(() -> card.region() == Region.UNCONTROLLED,
                "Subject card must be in the uncontrolled region: ${this}");
        PlayerView player = actionView.controller().as(PlayerView.class);
        cardContext.require(() -> card.controllerId().equals(player.id()),
                "Subject card must be controlled by acting player: ${this}");
        return card;
    }

    /**
     * Creates the definition for the standard draw card game action.
     *
     * @return the {@link GameActionDefinition} for drawing a card
     */
    public static GameActionDefinition drawCard() {
        return GameActionDefinitionBuilder.create(DRAW_CARD)
                .name("Draw Card")
                .use()
                .standardDraw()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), hasCardsInLibrary()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.drawCard();
                })
                .build();
    }

    /**
     * Returns a reusable argument validator requiring a non-blank UUID referencing
     * a {@link EntityType#CARD} controlled by the acting player in
     * {@link Region#HAND}.
     *
     * @return action-aware hand-card argument validation predicate
     */
    public static BiPredicate<GameActionView, String> handCardArgumentValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID cardId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(cardId);
                return target.type() == EntityType.CARD
                        && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                        && actionView.controllerId().equals(target.controllerId());
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Creates the definition for the standard discard card game action, usable by
     * the active
     * Methuselah during {@link Phase#DISCARD} while holding at least one discard
     * phase action and
     * at least one card in hand. Spends one discard phase action, moves the chosen
     * card from hand
     * to the ash heap, and immediately enqueues
     * {@link net.vekn.vtes.events.DrawToHandSizeEvent}.
     *
     * @return the {@link GameActionDefinition} for discarding a card from hand
     */
    public static GameActionDefinition discardCard() {
        return GameActionDefinitionBuilder.create(DISCARD_CARD)
                .name("Discard Card")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.DISCARD),
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        hasDiscardActions(1),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && !player.hand().isEmpty()))
                .argument(handCardArgument(Attributes.TARGET_CARD))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (player.discardActions() > 0) {
                        player.set(Attributes.DISCARD_ACTIONS, player.discardActions() - 1);
                    }
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    player.discardCard(cardId);
                    GameEventHandler.enqueueDrawToHandSize(game, player.id());
                })
                .build();
    }

    /**
     * Creates a reusable {@link EntityChoiceArgument} selecting a hand card
     * controlled by the
     * acting player.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument handCardArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(actionView -> {
                    UUID controllerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> v.type() == EntityType.CARD
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && controllerId.equals(v.controllerId()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence to action, moving pool from
     * the player to an uncontrolled vampire at the cost of 1 transfer per pool.
     *
     * @return the {@link GameActionDefinition} for influence to
     */
    public static GameActionDefinition influenceTo() {
        return GameActionDefinitionBuilder.create(INFLUENCE_TO)
                .name("Influence To")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            return Math.min(player.transfers(), player.pool());
                        })
                        .unit("transfers")
                        .build())
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        canPayPool(1),
                        hasTransfers(1)))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceTo");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount;
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    payPool(game, player, amount);
                    card.set(Attributes.BLOOD, card.optionalInteger(Attributes.BLOOD, 0) + amount);
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence from action, moving blood
     * from
     * an uncontrolled vampire to player pool at the cost of 2 transfers per blood.
     *
     * @return the {@link GameActionDefinition} for influence from
     */
    public static GameActionDefinition influenceFrom() {
        return GameActionDefinitionBuilder.create(INFLUENCE_FROM)
                .name("Influence From")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            int currentBlood = actionView.subject()
                                    .map(card -> card.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(player.transfers() / 2, currentBlood);
                        })
                        .unit("blood")
                        .build())
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        canPayBlood(1),
                        hasTransfers(2)))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceFrom");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount * 2;
                    int currentBlood = card.optionalInteger(Attributes.BLOOD, 0);
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    player.set(Attributes.POOL, player.pool() + amount);
                    card.set(Attributes.BLOOD, currentBlood - amount);
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence out game action, moving an
     * uncontrolled vampire
     * whose blood counters meet or exceed its capacity into the ready region.
     *
     * @return the {@link GameActionDefinition} for influence out
     */
    public static GameActionDefinition influenceOut() {
        return GameActionDefinitionBuilder.create(INFLUENCE_OUT)
                .name("Influence Out")
                .use()
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        (game, subject) -> {
                            int capacity = subject.optionalInteger(Attributes.CAPACITY, 0);
                            return capacity > 0 && canPayBlood(capacity).test(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceOut");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int blood = card.optionalInteger(Attributes.BLOOD, 0);
                    int capacity = card.optionalInteger(Attributes.CAPACITY, 0);
                    TraceContext.of(card, "influenceOut")
                            .argument("blood", blood)
                            .argument("capacity", capacity)
                            .require(() -> capacity > 0 && blood >= capacity,
                                    "Insufficient blood for influenceOut: blood=${blood}, capacity=${capacity}");
                    card.moveTo(Region.READY);
                    player.reconcile();
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence-phase crypt draw action,
     * allowing the
     * active player to spend 4 transfers and 1 pool to draw one card from their
     * crypt into their
     * uncontrolled region.
     *
     * @return the {@link GameActionDefinition} for drawing a crypt card during
     *         influence phase
     */
    public static GameActionDefinition influenceDrawCrypt() {
        return GameActionDefinitionBuilder.create(INFLUENCE_DRAW_CRYPT)
                .name("Draw Crypt Card")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        canPayPool(1),
                        hasTransfers(4),
                        (game, subject) -> subject instanceof PlayerView player && !player.crypt().isEmpty()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, player.transfers() - 4);
                    payPool(game, player, 1);
                    player.drawCryptCard();
                })
                .build();
    }

    private static BiPredicate<GameActionView, String> torporVampireArgumentValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isVampire().test(actionView.game(), target)
                        && inRegion(Region.TORPOR).test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    private static boolean isTargetControlledByOtherPlayer(Game game, ActionView action, String attributeName) {
        if (game == null || action == null || attributeName == null) {
            return false;
        }
        UUID actorController = action.actingPlayerId();
        Optional<UUID> targetId = action.optionalId(attributeName);
        if (targetId.isEmpty()) {
            return false;
        }
        return game.views()
                .filter(v -> targetId.get().equals(v.id()))
                .findFirst()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .map(targetController -> !targetController.equals(actorController))
                .orElse(false);
    }

    private static void resolveHuntAction(ActionView action) {
        action.actingMinion().ifPresent(actor -> {
            int amount = action.huntAmount();
            if (amount > 0) {
                actor.set(Attributes.BLOOD, actor.optionalInteger(Attributes.BLOOD, 0) + amount);
            }
        });
    }

    private static void resolveRescueAction(Game game, ActionView action) {
        action.targetMinion().ifPresent(target -> {
            if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                target.moveTo(Region.READY);
                target.optionalId(Attributes.CONTROLLER).ifPresent(ctrlId -> game.views()
                        .filter(v -> ctrlId.equals(v.id()))
                        .filter(PlayerView.class::isInstance)
                        .findFirst()
                        .ifPresent(View::reconcile));
            }
        });
    }

    private static void resolveDiablerieAction(ActionView action) {
        action.targetMinion().ifPresent(target -> {
            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
                return;
            }
            Optional<View> actorOpt = action.actingMinion();
            if (actorOpt.isPresent()) {
                View actor = actorOpt.get();
                int victimCapacity = target.integerValue(Attributes.CAPACITY, 0).value();
                int actorCapacity = actor.integerValue(Attributes.CAPACITY, 0).value();
                if (victimCapacity > actorCapacity) {
                    TraceContext.of(action, "diablerie")
                            .info("Blood Hunt triggered: victim capacity " + victimCapacity
                                    + " exceeds diablerist capacity " + actorCapacity);
                }
                int victimBlood = target.optionalInteger(Attributes.BLOOD, 0);
                if (victimBlood > 0) {
                    actor.set(Attributes.BLOOD, actor.optionalInteger(Attributes.BLOOD, 0) + victimBlood);
                    target.set(Attributes.BLOOD, 0);
                }
            }
            target.burn(Region.ASH_HEAP);
        });
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard bleed action.
     *
     * @return the {@link ActionDefinition} for bleeding
     */
    public static ActionDefinition bleedActionDefinition() {
        return ActionDefinition.builder(BLEED)
                .bleed()
                .directed(true)
                .resolveAction(StandardGameActions::resolveBleedAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard hunt action (+1
     * stealth, undirected).
     *
     * @return the {@link ActionDefinition} for hunting
     */
    public static ActionDefinition huntActionDefinition() {
        return ActionDefinition.builder(HUNT)
                .hunt()
                .resolveAction((game, action) -> resolveHuntAction(action))
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard rescue action
     * from torpor.
     *
     * @return the {@link ActionDefinition} for rescuing a vampire from torpor
     */
    public static ActionDefinition rescueActionDefinition() {
        return ActionDefinition.builder(RESCUE)
                .rescue()
                .directed((game, action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                .resolveAction(StandardGameActions::resolveRescueAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard diablerie
     * action in torpor.
     *
     * @return the {@link ActionDefinition} for committing diablerie
     */
    public static ActionDefinition diablerieActionDefinition() {
        return ActionDefinition.builder(DIABLERIE)
                .diablerie()
                .directed((game, action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                .resolveAction((game, action) -> resolveDiablerieAction(action))
                .build();
    }

    /**
     * Resolves a bleed action against the target Methuselah, deducting
     * {@link ActionView#bleedAmount()}
     * pool (floored at {@code 0} bleed); any resulting oust is processed
     * asynchronously by
     * {@link net.vekn.vtes.events.CheckGameStateEvent}.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing bleed action view, may be {@code null}
     * @return the positive bleed amount resolved against the target, or {@code 0}
     *         if none
     */
    public static int resolveBleedAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return 0;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer();
        if (targetOpt.isEmpty() || targetOpt.get().isOusted()) {
            return 0;
        }
        PlayerView target = targetOpt.get();
        int amount = action.bleedAmount();
        if (amount <= 0) {
            return 0;
        }
        payPool(game, target, amount);
        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .flatMap(logId -> game.views()
                        .filter(v -> logId.equals(v.id()) && v instanceof ActionLogView)
                        .map(ActionLogView.class::cast)
                        .findFirst())
                .ifPresent(logView -> {
                    String bleedDetail = target.optionalString(Attributes.PLAYER_NAME).orElse("Target")
                            + " lost " + amount + " pool";
                    String existing = logView.detail().orElse(null);
                    logView.set(Attributes.LOG_DETAIL,
                            existing != null && !existing.isBlank()
                                    ? existing + " · " + bleedDetail
                                    : bleedDetail);
                });
        action.actingPlayer()
                .filter(actor -> !actor.isOusted())
                .ifPresent(actor -> game.view().setEdgeHolder(actor.id()));
        return amount;
    }

    /**
     * Creates the definition for the standard Edge unlock-phase action granting
     * {@code +1} pool
     * to the active Methuselah once during their unlock phase without burning The
     * Edge.
     *
     * @return the {@link GameActionDefinition} for claiming The Edge unlock-phase
     *         pool
     */
    public static GameActionDefinition edgeUnlockPool() {
        return GameActionDefinitionBuilder.create(EDGE_UNLOCK_POOL)
                .name("Edge Unlock Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        isActivePlayer(),
                        controlsEdge(),
                        (game, subject) -> game != null && !game.view().isEdgeUnlockUsed()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!game.view().hasEdge(player.id()) || game.view().isEdgeUnlockUsed()) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_UNLOCK_USED, true);
                    player.set(Attributes.POOL, player.pool() + 1);
                })
                .build();
    }

    /**
     * Creates the definition for the standard end-phase action enabling the active
     * Methuselah to advance out of the current phase when no blocking windows or
     * mandatory game actions remain unresolved.
     *
     * @return the {@link GameActionDefinition} for ending the current phase
     */
    public static GameActionDefinition endPhase() {
        return GameActionDefinitionBuilder.create(END_PHASE)
                .name("End Phase")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().canEndCurrentPhase()))
                .evaluate((game, actionView) -> game.queue().push(Events.switchPhase()))
                .build();
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a vampire to pay the required
     * blood cost to continue contesting its title against another contender.
     *
     * @return the {@link GameActionDefinition} for paying a title contest
     */
    public static GameActionDefinition payTitleContest() {
        return GameActionDefinitionBuilder.create(PAY_TITLE_CONTEST)
                .name("Pay Title Contest")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> isUnresolvedTitleContestDuringUnlock(game, subject)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= game.titleContestBloodCost(subject))
                .mandatory(StandardGameActions::isUnresolvedTitleContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(vampire -> {
                    int cost = game.titleContestBloodCost(vampire);
                    int currentBlood = vampire.optionalInteger(Attributes.BLOOD, 0);
                    vampire.set(Attributes.BLOOD, Math.max(0, currentBlood - cost));
                    vampire.set(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, true);
                }))
                .build();
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a vampire to yield a contested
     * title, permanently losing the title and its benefits.
     *
     * @return the {@link GameActionDefinition} for yielding a contested title
     */
    public static GameActionDefinition yieldTitleContest() {
        return GameActionDefinitionBuilder.create(YIELD_TITLE_CONTEST)
                .name("Yield Contested Title")
                .use()
                .assignable(isVampire())
                .usable(StandardGameActions::isUnresolvedTitleContestDuringUnlock)
                .mandatory(StandardGameActions::isUnresolvedTitleContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(vampire -> {
                    vampire.set(Attributes.TITLE, "");
                    vampire.set(Attributes.CITY, "");
                    vampire.set(Attributes.CONTESTED_TITLE, false);
                    vampire.set(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, true);
                }))
                .build();
    }

    private static boolean isUnresolvedTitleContestDuringUnlock(Game game, View subject) {
        return game != null
                && subject != null
                && game.view().phase() == Phase.UNLOCK
                && isActivePlayer().test(game, subject)
                && subject.isInPlay()
                && !subject.isAnyContested()
                && subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !subject.optionalBoolean(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, false)
                && game.hasOtherTitleContender(subject);
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a controller to pay 1 pool
     * to continue contesting a unique permanent against another contender.
     *
     * @return the {@link GameActionDefinition} for paying a permanent contest
     */
    public static GameActionDefinition payPermanentContest() {
        return GameActionDefinitionBuilder.create(PAY_PERMANENT_CONTEST)
                .name("Pay Contest")
                .use()
                .assignable((game, subject) -> subject != null && subject.isAnyContested())
                .usable((game, subject) -> isUnresolvedPermanentContestDuringUnlock(game, subject)
                        && canPayPool(1).test(game, subject))
                .mandatory(StandardGameActions::isUnresolvedPermanentContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(perm -> {
                    PlayerView controller = game.getView(perm.controllerId(), PlayerView.class);
                    controller.set(Attributes.POOL, Math.max(0, controller.pool() - 1));
                    perm.set(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, true);
                }))
                .build();
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a controller to yield a
     * contested unique permanent, moving it directly to its owner's ash heap.
     *
     * @return the {@link GameActionDefinition} for yielding a permanent contest
     */
    public static GameActionDefinition yieldPermanentContest() {
        return GameActionDefinitionBuilder.create(YIELD_PERMANENT_CONTEST)
                .name("Yield Contest")
                .use()
                .assignable((game, subject) -> subject != null && subject.isAnyContested())
                .usable(StandardGameActions::isUnresolvedPermanentContestDuringUnlock)
                .mandatory(StandardGameActions::isUnresolvedPermanentContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(perm -> {
                    UUID ownerId = perm.ownerId();
                    UUID controllerId = perm.controllerId();
                    perm.attachedToId()
                            .map(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst().orElse(null))
                            .ifPresent(host -> host.detachView(perm));
                    for (View attached : new ArrayList<>(perm.attachedViews())) {
                        perm.detachView(attached);
                        attached.set(Attributes.CONTESTED_IN_PLAY, false);
                        attached.set(Attributes.LOCKED, false);
                        attached.moveTo(Region.ASH_HEAP);
                        PlayerView attachedOwner = resolvePlayerView(game, attached.ownerId());
                        if (attachedOwner != null) {
                            attachedOwner.reconcile();
                        }
                    }
                    perm.set(Attributes.CONTESTED_IN_PLAY, false);
                    perm.set(Attributes.PRE_CONTEST_REGION, (String) null);
                    perm.set(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, (String) null);
                    perm.set(Attributes.LOCKED, false);
                    perm.set(Attributes.CONTESTED_TITLE, false);
                    perm.moveTo(Region.ASH_HEAP);
                    PlayerView owner = resolvePlayerView(game, ownerId);
                    if (owner != null) {
                        owner.reconcile();
                    }
                    PlayerView controller = resolvePlayerView(game, controllerId);
                    if (controller != null && !controller.id().equals(ownerId)) {
                        controller.reconcile();
                    }
                }))
                .build();
    }

    private static boolean isUnresolvedPermanentContestDuringUnlock(Game game, View subject) {
        return game != null
                && subject != null
                && game.view().phase() == Phase.UNLOCK
                && isActivePlayer().test(game, subject)
                && subject.isAnyContested()
                && !subject.optionalBoolean(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, false)
                && game.hasOtherPermanentContender(subject);
    }

    /**
     * Creates the definition for the standard pass-cancel-priority action enabling
     * the
     * Methuselah who holds priority during {@link GameWindow#CANCEL_WINDOW} to pass
     * priority to the next Methuselah in cancel order (or close the cancel window
     * when all
     * eligible players have passed).
     *
     * @return the {@link GameActionDefinition} for passing cancel priority
     */
    public static GameActionDefinition passCancelPriority() {
        return GameActionDefinitionBuilder.create(PASS_CANCEL_PRIORITY)
                .name("Pass Cancel Priority")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> game != null && game.view().currentGameAction()
                                .filter(ga -> ga.currentArgumentName().isEmpty())
                                .isPresent()))
                .evaluate((game, actionView) -> game.queue()
                        .pushFirst(Events.passCancelPriority(actionView.controllerId())))
                .build();
    }

    private static OptionChoiceArgument voteSideArgument() {
        return OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                        new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                .build();
    }

    private static int maxAvailableVotesForSubject(Game game, ReferendumView referendum, View subject) {
        if (game == null || referendum == null || subject == null) {
            return 0;
        }
        if (subject instanceof PlayerView player) {
            int playerVotes = referendum.availableVotesForPlayer(player);
            if (playerVotes > 0) {
                return playerVotes;
            }
            return referendum.canBurnEdgeForVote(player.id()) ? 1 : 0;
        }
        return referendum.availableVotesForMinion(subject);
    }

    /**
     * Creates the definition for the standard cast-votes action allowing the
     * Methuselah holding
     * referendum impulse during {@link ReferendumState#POLLING} to cast available
     * votes from a
     * player, a controlled minion, or by burning The Edge.
     *
     * @return the {@link GameActionDefinition} for casting votes
     */
    public static GameActionDefinition castVotes() {
        return GameActionDefinitionBuilder.create(CAST_VOTES)
                .name("Cast Votes")
                .type(GameActionType.REFERENDUM)
                .drawRole(DrawActionRole.NONE)
                .assignable((game, subject) -> subject instanceof PlayerView
                        || (subject != null && isMinion().test(game, subject)))
                .usable((game, subject) -> {
                    if (game == null || subject == null) {
                        return false;
                    }
                    if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView referendum = refOpt.get();
                    if (referendum.state() != ReferendumState.POLLING) {
                        return false;
                    }
                    UUID controllerId = subject instanceof PlayerView
                            ? subject.id()
                            : subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || !Optional.of(controllerId).equals(referendum.impulsePlayerId())) {
                        return false;
                    }
                    if (!(subject instanceof PlayerView) && referendum.isForcedToAbstain(subject.id())) {
                        return false;
                    }
                    return maxAvailableVotesForSubject(game, referendum, subject) > 0;
                })
                .argument(voteSideArgument())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(actionView -> {
                            ReferendumView ref = actionView.game().view().currentReferendum().orElse(null);
                            View subject = actionView.subject().orElse(null);
                            return Math.max(1, maxAvailableVotesForSubject(actionView.game(), ref, subject));
                        })
                        .unit("votes")
                        .build())
                .evaluate((game, actionView) -> {
                    ReferendumView referendum = game.view().currentReferendum().orElseThrow(
                            () -> new EngineNoSuchElementException("No active referendum for Cast Votes"));
                    View subject = actionView.subject().orElseThrow(
                            () -> new EngineNoSuchElementException("Missing subject for Cast Votes"));
                    VoteSide side = VoteSide.valueOf(actionView.mandatoryString(Attributes.VOTE_SIDE)
                            .trim().toUpperCase(java.util.Locale.ROOT));
                    if (side == VoteSide.AGAINST
                            && referendum.isBloodHunt()
                            && Boolean.parseBoolean(subject.get(Attributes.CANNOT_VOTE_AGAINST_BLOOD_HUNT))) {
                        throw new net.vekn.vtes.exceptions.EngineInvalidArgumentException(
                                "Minion cannot cast votes against a blood hunt referendum", null);
                    }
                    int amount = Integer.parseInt(actionView.mandatoryString(Attributes.AMOUNT).trim());
                    boolean burnEdge = subject instanceof PlayerView player
                            && referendum.availableVotesForPlayer(player) == 0
                            && referendum.canBurnEdgeForVote(player.id());
                    game.queue().push(Events.castVotes(
                            actionView.controllerId(),
                            subject.id(),
                            side,
                            amount,
                            burnEdge));
                })
                .build();
    }

    /**
     * Creates the definition for the standard cast-ballot action allowing the
     * Methuselah holding
     * referendum impulse during {@link ReferendumState#POLLING} to cast a Priscus
     * sub-referendum
     * ballot with an eligible controlled Priscus vampire.
     *
     * @return the {@link GameActionDefinition} for casting a Priscus ballot
     */
    public static GameActionDefinition castBallot() {
        return GameActionDefinitionBuilder.create(CAST_BALLOT)
                .name("Cast Ballot")
                .type(GameActionType.REFERENDUM)
                .drawRole(DrawActionRole.NONE)
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (game == null || subject == null) {
                        return false;
                    }
                    if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView referendum = refOpt.get();
                    if (referendum.state() != ReferendumState.POLLING) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || !Optional.of(controllerId).equals(referendum.impulsePlayerId())) {
                        return false;
                    }
                    if (referendum.isForcedToAbstain(subject.id())) {
                        return false;
                    }
                    return referendum.availableBallotsForMinion(subject) > 0;
                })
                .argument(voteSideArgument())
                .evaluate((game, actionView) -> {
                    View subject = actionView.subject().orElseThrow(
                            () -> new EngineNoSuchElementException("Missing subject for Cast Ballot"));
                    VoteSide side = VoteSide.valueOf(actionView.mandatoryString(Attributes.VOTE_SIDE)
                            .trim().toUpperCase(java.util.Locale.ROOT));
                    ReferendumView referendum = game.view().currentReferendum().orElseThrow(
                            () -> new EngineNoSuchElementException("No active referendum for Cast Ballot"));
                    if (side == VoteSide.AGAINST
                            && referendum.isBloodHunt()
                            && Boolean.parseBoolean(subject.get(Attributes.CANNOT_VOTE_AGAINST_BLOOD_HUNT))) {
                        throw new net.vekn.vtes.exceptions.EngineInvalidArgumentException(
                                "Minion cannot cast ballots against a blood hunt referendum", null);
                    }
                    game.queue().push(Events.castBallot(
                            actionView.controllerId(),
                            subject.id(),
                            side));
                })
                .build();
    }

    /**
     * Creates the definition for the standard bleed action performed by any ready
     * minion (vampire, imbued, or ally), automatically targeting the acting
     * Methuselah's prey.
     *
     * @return the {@link GameActionDefinition} for bleeding
     */
    public static GameActionDefinition bleed() {
        return GameActionDefinitionBuilder.create(BLEED)
                .name("Bleed")
                .action(bleedActionDefinition())
                .assignable(isMinion())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard hunt action performed by a vampire
     * (+1 stealth, undirected, gains {@link ActionView#huntAmount()} blood).
     *
     * @return the {@link GameActionDefinition} for hunting
     */
    public static GameActionDefinition hunt() {
        return GameActionDefinitionBuilder.create(HUNT)
                .name("Hunt")
                .action(huntActionDefinition())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .mandatory((game, subject) -> subject != null && subject.optionalInteger(Attributes.BLOOD, 0) <= 0)
                .build();
    }

    /**
     * Creates the definition for the standard rescue action performed by a vampire,
     * moving a chosen vampire from {@link Region#TORPOR} to {@link Region#READY}.
     *
     * @return the {@link GameActionDefinition} for rescuing a vampire from torpor
     */
    public static GameActionDefinition rescue() {
        return GameActionDefinitionBuilder.create(RESCUE)
                .name("Rescue")
                .action(rescueActionDefinition())
                .argument(torporVampireArgument(Attributes.TARGET_MINION))
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard diablerie action performed by a
     * vampire
     * against a vampire in {@link Region#TORPOR}.
     *
     * @return the {@link GameActionDefinition} for committing diablerie
     */
    public static GameActionDefinition diablerie() {
        return GameActionDefinitionBuilder.create(DIABLERIE)
                .name("Diablerie")
                .action(diablerieActionDefinition())
                .argument(torporVampireArgument(Attributes.TARGET_MINION))
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates an {@link AttributeEffect} that increases a vampire's proficiency in
     * {@code discipline} by one level.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @param sourceName optional card or effect source name included in
     *                   descriptions
     * @return the discipline level {@link AttributeEffect}
     */
    public static AttributeEffect disciplineLevelEffect(String discipline, String sourceName) {
        Objects.requireNonNull(discipline, "Discipline is null");
        String disciplineName = discipline.length() == 3 ? DisciplineHelper.toDiscipline(discipline) : discipline;
        String suffix = (sourceName != null && !sourceName.isBlank()) ? " from " + sourceName : "";
        return EnumAttributeEffect.of(
                disciplineName,
                DisciplineLevel.class,
                level -> level != null ? level.addLevel() : DisciplineLevel.INFERIOR,
                "+1 " + disciplineName + " level" + suffix);
    }

    /**
     * Creates the ongoing in-play {@link AttributeEffect}s for a Discipline Master
     * card:
     * one effect adding 1 level of {@code discipline}, and (for all disciplines
     * other than
     * Maleficia and Striga) a second effect adding 1 capacity.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return unmodifiable list of attribute effects provided by the card in play
     */
    public static List<AttributeEffect> disciplineMasterEffects(String discipline) {
        return disciplineMasterEffects(discipline, null);
    }

    /**
     * Creates the ongoing in-play {@link AttributeEffect}s for a Discipline Master
     * card:
     * one effect adding 1 level of {@code discipline}, and (for all disciplines
     * other than
     * Maleficia and Striga) a second effect adding 1 capacity.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @param sourceName optional card name included in effect descriptions
     * @return unmodifiable list of attribute effects provided by the card in play
     */
    public static List<AttributeEffect> disciplineMasterEffects(String discipline, String sourceName) {
        Objects.requireNonNull(discipline, "Discipline is null");
        String disciplineName = discipline.length() == 3 ? DisciplineHelper.toDiscipline(discipline) : discipline;
        String suffix = (sourceName != null && !sourceName.isBlank()) ? " from " + sourceName : "";
        List<AttributeEffect> effects = new ArrayList<>();
        effects.add(disciplineLevelEffect(disciplineName, sourceName));
        if (!Disciplines.MALEFICIA.equals(disciplineName) && !Disciplines.STRIGA.equals(disciplineName)) {
            effects.add(NumericAttributeEffect.delta(
                    Attributes.CAPACITY,
                    1,
                    "+1 " + Attributes.CAPACITY + suffix));
        }
        return Collections.unmodifiableList(effects);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a standard Discipline
     * Master card
     * targeting a single vampire that does not yet have the superior level of
     * {@code discipline}.
     * On evaluation, the card is moved into play and attached to
     * {@code targetMinion}.
     *
     * @param discipline the discipline name or 3-letter code granted by this card,
     *                   must not be null
     * @return a configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder disciplineMaster(String discipline) {
        Objects.requireNonNull(discipline, "Discipline is null");
        BiPredicate<Game, View> validTarget = allOf(isVampire(), not(hasSuperiorDiscipline(discipline)));
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(inPhase(Phase.MASTER))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> validTarget.test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "disciplineMaster")
                                    .noSuchElement("Subject is missing for discipline master action")
                                    .build());
                    View targetMinion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    card.moveTo(Region.IN_PLAY);
                    if (card.providedAttributeEffects(targetMinion).isEmpty()) {
                        String sourceName = card.optionalCard().map(Card::name).orElse(null);
                        disciplineMasterEffects(discipline, sourceName).forEach(card::addAttributeEffect);
                    }
                    targetMinion.attachView(card);
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for the Sudden Reversal Master
     * card
     * (out-of-turn cancellation of another player's Master card).
     * Usable only during a {@link GameWindow#CANCEL_WINDOW} for a non-cancelled
     * {@link GameActionType#MASTER} action played by another player while the
     * reacting
     * player holds priority and has a remaining master phase action.
     * On evaluation, cancels the parent game action and moves the Sudden Reversal
     * card to
     * the ash heap.
     *
     * @return a configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder suddenReversal() {
        return GameActionDefinitionBuilder.create()
                .masterOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        inWindow(GameWindow.CANCEL_WINDOW),
                        currentActionType(GameActionType.MASTER),
                        currentActionByOtherPlayer()))
                .evaluate((game, actionView) -> {
                    actionView.cancelParent();
                    actionView.subject().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                            card.controller().reconcile();
                        }
                    });
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing a Location Hunting
     * Ground Master card
     * from hand into play attached to the controlling player, deducting
     * {@code poolCost} and checking
     * an optional {@code extraPlayRequirement}.
     *
     * @param poolCost             pool cost paid when playing the card ({@code 0}
     *                             if free)
     * @param extraPlayRequirement additional requirement on play (e.g. controlling
     *                             a ready vampire of a
     *                             specific clan or path), or {@code null} if none
     * @return configured Master play action builder
     */
    public static GameActionDefinitionBuilder huntingGroundPlay(
            int poolCost,
            BiPredicate<Game, View> extraPlayRequirement) {
        BiPredicate<Game, View> usability = inPhase(Phase.MASTER);
        if (poolCost > 0) {
            usability = usability.and(canPayPool(poolCost));
        }
        if (extraPlayRequirement != null) {
            usability = usability.and(extraPlayRequirement);
        }
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(usability)
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    putPlayedMasterInPlay(game, actionView, player);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing a Clan Hunting
     * Ground Master card
     * from hand into play, requiring the Methuselah to pay {@code poolCost} and
     * control a ready
     * vampire of {@code clan}.
     *
     * @param clan     required clan name, must not be null
     * @param poolCost pool cost paid when playing the card
     * @return configured Master play action builder
     */
    public static GameActionDefinitionBuilder clanHuntingGroundPlay(String clan, int poolCost) {
        Objects.requireNonNull(clan, "Clan is null");
        return huntingGroundPlay(
                poolCost,
                CardRequirements.controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(clan))));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for the standard in-play
     * Hunting Ground unlock-phase
     * action granting 1 blood (capped at capacity) to any ready controlled vampire
     * that has not yet
     * gained blood from a hunting ground during this unlock phase.
     *
     * @return configured in-play Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder huntingGroundGainBlood() {
        return huntingGroundGainBlood(null);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Hunting Ground
     * unlock-phase
     * action granting 1 blood (capped at capacity) to an eligible ready controlled
     * vampire satisfying
     * {@code targetVampireRequirement} that has not yet gained blood from a hunting
     * ground this turn.
     *
     * @param targetVampireRequirement additional requirement tested against the
     *                                 recipient vampire, or
     *                                 {@code null} to allow any ready controlled
     *                                 vampire
     * @return configured in-play Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder huntingGroundGainBlood(BiPredicate<Game, View> targetVampireRequirement) {
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && subject instanceof PlayerView player
                        && !eligibleHuntingGroundTargets(game, player, targetVampireRequirement).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                targetVampireRequirement))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.HUNTING_GROUND_USED, 1);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                });
    }

    /**
     * Creates the unlock-phase action for Jungle Hunting Ground ({@code 101030})
     * that locks the
     * location to store 1 blood counter when it currently has fewer than 3 blood.
     *
     * @return configured add-blood action builder
     */
    public static GameActionDefinitionBuilder jungleHuntingGroundAddBlood() {
        return GameActionDefinitionBuilder.create()
                .name("Jungle Hunting Ground: Add Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) < 3)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int current = provider.optionalInteger(Attributes.BLOOD, 0);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || current >= 3) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, current + 1);
                }));
    }

    /**
     * Creates the unlock-phase action for Jungle Hunting Ground ({@code 101030})
     * that locks the
     * location to move all stored blood (capped at capacity) to an eligible ready
     * Laibon vampire.
     *
     * @return configured move-blood action builder
     */
    public static GameActionDefinitionBuilder jungleHuntingGroundMoveBlood() {
        BiPredicate<Game, View> laibonFilter = hasSect(Sect.LAIBON);
        return GameActionDefinitionBuilder.create()
                .name("Jungle Hunting Ground: Move Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && !eligibleHuntingGroundTargets(game, player, laibonFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                laibonFilter))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    int stored = provider.optionalInteger(Attributes.BLOOD, 0);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || stored <= 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, 0);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, stored);
                });
    }

    /**
     * Creates the unlock-phase action for Poacher's Hunting Ground
     * ({@code 101404}), allowing the
     * controlling Methuselah to give 1 blood (capped at capacity) to up to
     * {@code X} ready Anarch
     * vampires per unlock phase, where {@code X} is the number of non-derivative
     * hunting grounds
     * currently controlled by other Methuselahs.
     *
     * @return configured Poacher's Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder poachersHuntingGroundGainBlood() {
        BiPredicate<Game, View> anarchFilter = hasSect(Sect.ANARCH);
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED,
                                0) < countOtherPlayersNonDerivativeHuntingGrounds(game, player.id())
                        && !eligibleHuntingGroundTargets(game, player, anarchFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                anarchFilter))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    int used = provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0);
                    int limit = countOtherPlayersNonDerivativeHuntingGrounds(game, actionView.controllerId());
                    if (!provider.isInPlay() || provider.isContested() || used >= limit) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.HUNTING_GROUND_USED, used + 1);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                });
    }

    private static List<UUID> eligibleHuntingGroundTargets(
            Game game,
            PlayerView player,
            BiPredicate<Game, View> extraFilter) {
        if (game == null || player == null) {
            return List.of();
        }
        UUID playerId = player.id();
        return game.views()
                .filter(v -> v.optionalId(Attributes.CONTROLLER).map(playerId::equals).orElse(false))
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v) && isReady().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                .filter(v -> extraFilter == null || extraFilter.test(game, v))
                .map(View::id)
                .toList();
    }

    private static int countOtherPlayersNonDerivativeHuntingGrounds(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalId(Attributes.CONTROLLER).map(id -> !playerId.equals(id)).orElse(false))
                .filter(v -> v.optionalCard()
                        .map(card -> card.isHuntingGround() && !"101404".equals(card.id()))
                        .orElse(false))
                .count();
    }

    /**
     * Deducts {@code amount} blood counters from {@code minion} (floored at
     * {@code 0}).
     *
     * @param minion the minion paying blood, may be {@code null}
     * @param amount the positive amount of blood to pay
     */
    public static void payBlood(View minion, int amount) {
        if (minion == null || amount <= 0) {
            return;
        }
        int current = minion.optionalInteger(Attributes.BLOOD, 0);
        minion.set(Attributes.BLOOD, Math.max(0, current - amount));
    }

    /**
     * Deducts {@code amount} blood counters from the {@code actionView}'s subject
     * minion.
     *
     * @param actionView the committed game action view, may be {@code null}
     * @param amount     the positive amount of blood to pay
     */
    public static void paySubjectBlood(GameActionView actionView, int amount) {
        if (actionView == null || amount <= 0) {
            return;
        }
        actionView.subject().ifPresent(subject -> payBlood(subject, amount));
    }

    /**
     * Deducts {@code amount} pool counters from {@code player}. Any resulting oust
     * when pool drops to
     * {@code 0} or less is handled asynchronously by
     * {@link net.vekn.vtes.events.CheckGameStateEvent}.
     *
     * @param game   the game instance, may be {@code null}
     * @param player the player paying pool, may be {@code null}
     * @param amount the positive amount of pool to pay
     */
    public static void payPool(Game game, PlayerView player, int amount) {
        if (player == null || player.isOusted() || amount <= 0) {
            return;
        }
        player.set(Attributes.POOL, player.pool() - amount);
    }

    /**
     * Grants {@code amount} blood counters to {@code view} (no-op if non-positive).
     *
     * @param view   the minion or uncontrolled vampire gaining blood, may be
     *               {@code null}
     * @param amount the positive amount of blood to add
     */
    public static void gainBlood(View view, int amount) {
        if (view == null || amount <= 0) {
            return;
        }
        view.set(Attributes.BLOOD, view.optionalInteger(Attributes.BLOOD, 0) + amount);
    }

    /**
     * Deducts {@code amount} blood counters from the {@code action}'s acting
     * minion.
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of blood to pay
     */
    public static void payActingMinionBlood(ActionView action, int amount) {
        if (action == null || amount <= 0) {
            return;
        }
        action.actingMinion().ifPresent(minion -> payBlood(minion, amount));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID matching the
     * currently
     * declared blocking minion on the active {@link ActionView}, optionally
     * restricted
     * to minions controlled by the reacting player.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be
     *                       controlled by
     *                       the reacting player
     * @return action-aware blocking minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> blockingMinionTargetValidator(boolean ownControlOnly) {
        return blockingMinionTargetValidator(ownControlOnly, (game, target) -> true);
    }

    /**
     * Returns an argument validator requiring a non-blank UUID matching the
     * currently
     * declared blocking minion on the active {@link ActionView}, optionally
     * restricted
     * to minions controlled by the reacting player and satisfying
     * {@code requirement}.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be
     *                       controlled by
     *                       the reacting player
     * @param requirement    additional requirement predicate tested against the
     *                       blocking
     *                       minion, must not be null
     * @return action-aware blocking minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> blockingMinionTargetValidator(
            boolean ownControlOnly,
            BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, "requirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                Optional<UUID> activeBlockerId = game.view().currentAction()
                        .flatMap(ActionView::blockingMinionId);
                if (!Optional.of(targetId).equals(activeBlockerId)) {
                    return false;
                }
                View target = game.getView(targetId);
                if (ownControlOnly && !target.optionalId(Attributes.CONTROLLER)
                        .map(actionView.controllerId()::equals)
                        .orElse(false)) {
                    return false;
                }
                return requirement.test(game, target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Tests whether {@code candidate} is a locked, ready minion eligible to unlock
     * and
     * attempt a normal (or passive cross-table) block against the active
     * {@link ActionView} right now.
     *
     * @param game      the game instance
     * @param candidate the locked candidate blocking minion view
     * @return {@code true} if {@code candidate} may unlock and attempt to block
     */
    public static boolean canMinionAttemptUnlockBlock(Game game, View candidate) {
        if (game == null || candidate == null
                || !isMinion().test(game, candidate)
                || !isReady().test(game, candidate)
                || !CardRequirements.isLocked().test(game, candidate)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.SELECT_BLOCKERS
                || action.blockingMinionId().isPresent()) {
            return false;
        }
        UUID controllerId = candidate.optionalId(Attributes.CONTROLLER).orElse(null);
        if (controllerId == null
                || !Optional.of(controllerId).equals(action.impulsePlayerId())
                || controllerId.equals(action.actingPlayerId())
                || action.hasDeclinedBlocks(controllerId)
                || action.hasAttemptedBlock(candidate.id())
                || action.isBlockingForbidden(candidate)) {
            return false;
        }
        return Optional.of(controllerId).equals(action.currentBlockingPlayerId())
                || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(candidate));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a locked
     * minion
     * controlled by the reacting player that can unlock and attempt to block right
     * now and
     * satisfies {@code minionRequirement}.
     *
     * @param minionRequirement additional requirement tested against the target
     *                          minion,
     *                          must not be null
     * @return action-aware unlock-and-block target validation predicate
     */
    public static BiPredicate<GameActionView, String> unlockAndBlockTargetValidator(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, "minionRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                View target = game.getView(targetId);
                return target.optionalId(Attributes.CONTROLLER)
                        .map(actionView.controllerId()::equals)
                        .orElse(false)
                        && canMinionAttemptUnlockBlock(game, target)
                        && minionRequirement.test(game, target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a minion
     * ({@link net.vekn.vtes.cards.CardRequirements#isMinion()}) satisfying
     * {@code minionRequirement}.
     *
     * @param minionRequirement additional requirement tested against the minion
     *                          target, must not be null
     * @return action-aware minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> minionTargetValidator(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, "minionRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isMinion().test(actionView.game(), target)
                        && minionRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire controlled by
     * the acting player that also satisfies {@code vampireRequirement}.
     *
     * @param vampireRequirement additional requirement tested against the vampire
     *                           target, must not be null
     * @return action-aware controlled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> controlledVampireTargetValidator(
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                UUID controllerId = actionView.controllerId();
                return target.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                        && isVampire().test(actionView.game(), target)
                        && vampireRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a strictly positive integer amount no
     * greater than
     * the current blood counters on the {@link Attributes#TARGET_MINION} gathered
     * earlier in
     * {@code actionView} (for cards like Minion Tap).
     *
     * @return action-aware Minion Tap amount validation predicate
     */
    public static BiPredicate<GameActionView, String> minionTapAmountValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            Optional<Integer> amount = Conversions.optionalInteger(valueStr);
            if (amount.isEmpty() || amount.get() <= 0) {
                return false;
            }
            Optional<UUID> targetId = actionView.optionalId(Attributes.TARGET_MINION);
            if (targetId.isEmpty()) {
                return false;
            }
            try {
                View target = actionView.game().getView(targetId.get());
                return amount.get() <= target.optionalInteger(Attributes.BLOOD, 0);
            } catch (EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Moves the played library card backing a non-permanent Master
     * {@link GameActionView} from
     * {@link Region#AS_IS_PLAYED} to the owner's {@link Region#ASH_HEAP} and
     * reconciles owner/controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, may be {@code null}
     */
    public static void discardPlayedMasterCard(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        resolvePlayedCard(actionView).ifPresent(card -> {
            UUID ownerId = card.optionalId(Attributes.OWNER).orElse(null);
            UUID controllerId = card.optionalId(Attributes.CONTROLLER).orElse(null);
            PlayerView ownerPlayer = resolvePlayerView(game, ownerId);
            PlayerView controllerPlayer = resolvePlayerView(game, controllerId);
            if (ownerPlayer != null) {
                card.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
            }
            card.moveTo(Region.ASH_HEAP);
            if (ownerPlayer != null) {
                ownerPlayer.reconcile();
            }
            if (controllerPlayer != null && !controllerPlayer.id().equals(ownerId)) {
                controllerPlayer.reconcile();
            }
        });
    }

    /**
     * Moves the played library card backing a permanent Master
     * {@link GameActionView} into
     * {@link Region#IN_PLAY}, attaches it to {@code host}, checks unique card
     * contest status, and
     * reconciles the controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, may be {@code null}
     * @param host       the host minion or player view receiving this permanent,
     *                   may be {@code null}
     */
    public static void putPlayedMasterInPlay(Game game, GameActionView actionView, View host) {
        if (game == null || actionView == null || host == null) {
            return;
        }
        resolvePlayedCard(actionView).ifPresent(card -> {
            card.moveTo(Region.IN_PLAY);
            host.attachView(card);
            game.checkContest(card);
            card.optionalId(Attributes.CONTROLLER)
                    .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                    .ifPresent(PlayerView::reconcile);
        });
    }

    /**
     * Resolves a successful Equip Equipment or Employ Retainer minion action by
     * deducting the
     * blood/pool cost on success, setting optional {@code effectLevel} and
     * {@link Attributes#LIFE},
     * moving the card to {@link Region#IN_PLAY}, attaching it to the acting minion,
     * checking
     * unique card contest status, and reconciling affected players.
     *
     * @param game        the game instance, may be {@code null}
     * @param action      the ongoing minion action view, may be {@code null}
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param life        retainer starting life counters ({@code 0} if
     *                    none/equipment)
     * @param effectLevel play-mode effect level marker to persist on the card, or
     *                    {@code null}
     */
    public static void resolveEquipOrEmployAction(
            Game game,
            ActionView action,
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> sourceOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (sourceOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actingMinion = actorOpt.get();
        if (effectLevel != null) {
            card.setEffectLevel(effectLevel);
        }
        if (life > 0) {
            card.set(Attributes.LIFE, life);
        }
        card.moveTo(Region.IN_PLAY);
        actingMinion.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        card.optionalId(Attributes.CONTROLLER)
                .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                .filter(p -> !action.actingPlayerId().equals(p.id()))
                .ifPresent(PlayerView::reconcile);
    }

    /**
     * Returns a provider usability predicate restricting an in-hand card's action
     * to the
     * {@link Region#HAND} region so recruitment or play-from-hand actions never
     * appear on
     * copies already in play or uncontrolled.
     *
     * @return hand-region provider usability predicate
     */
    public static GameActionDefinitionBuilder.ProviderPredicate handProviderUsable() {
        return (game, provider, subject) -> provider != null
                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND;
    }

    /**
     * Returns a provider usability predicate restricting an in-play permanent's own
     * ability
     * strictly to that uncontested in-play entity acting for itself.
     *
     * @return uncontested in-play self provider usability predicate
     */
    public static GameActionDefinitionBuilder.ProviderPredicate inPlaySelfProviderUsable() {
        return (game, provider, subject) -> provider != null
                && subject != null
                && provider.id().equals(subject.id())
                && provider.isInPlay()
                && !provider.isContested();
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing
     * {@code min..actingMinion.blood}
     * for variable-X blood-cost recruit actions such as {@code Reanimated Corpse}.
     *
     * @param argumentName target attribute name, must not be null
     * @param min          minimum allowed blood expenditure (inclusive)
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument variableBloodCostArgument(String argumentName, int min) {
        return NumberRangeArgument.builder(argumentName)
                .min(min)
                .max(actionView -> {
                    Game game = actionView.game();
                    return actionView.optionalId(Attributes.ACTING_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .or(actionView::subject)
                            .map(actor -> actor.optionalInteger(Attributes.BLOOD, 0))
                            .orElse(-1);
                })
                .unit("blood")
                .build();
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting an Ally card from hand
     * (undirected,
     * {@code +1} stealth) paying fixed blood and/or pool costs on success.
     *
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param entersReady {@code true} if the ally enters {@link Region#READY}
     *                    immediately,
     *                    {@code false} for the normal {@link Region#UNCONTROLLED}
     *                    region
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitAllyActionDefinition(
            int bloodCost,
            int poolCost,
            boolean entersReady) {
        return recruitAllyActionDefinition(bloodCost, poolCost, entersReady, null, null, null, null);
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting an Ally card from hand
     * (undirected,
     * {@code +1} stealth) paying fixed blood and/or pool costs on success and
     * optionally overriding
     * base life/strength/bleed (for superior discipline play modes).
     *
     * @param bloodCost        blood cost deducted from the acting minion on success
     * @param poolCost         pool cost deducted from the acting player on success
     * @param entersReady      {@code true} if the ally enters {@link Region#READY}
     *                         immediately,
     *                         {@code false} for {@link Region#UNCONTROLLED}
     * @param lifeOverride     optional override for starting life, or {@code null}
     *                         to use card life
     * @param strengthOverride optional override for base strength, or {@code null}
     *                         to use card strength
     * @param bleedOverride    optional override for base bleed, or {@code null} to
     *                         use card bleed
     * @param effectLevel      optional play-mode effect level marker to persist, or
     *                         {@code null}
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitAllyActionDefinition(
            int bloodCost,
            int poolCost,
            boolean entersReady,
            Integer lifeOverride,
            Integer strengthOverride,
            Integer bleedOverride,
            String effectLevel) {
        return ActionDefinition.builder()
                .baseStealth(1)
                .directed(false)
                .resolveAction((game, action) -> resolveRecruitAllyAction(
                        game, action, bloodCost, poolCost, entersReady,
                        lifeOverride, strengthOverride, bleedOverride, effectLevel));
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting a variable-{@code X} blood
     * cost Ally card
     * from hand (undirected, {@code +1} stealth).
     *
     * @param entersReady {@code true} if the ally enters {@link Region#READY}
     *                    immediately
     * @param effectLevel optional play-mode effect level marker to persist, or
     *                    {@code null}
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitVariableBloodAllyActionDefinition(
            boolean entersReady,
            String effectLevel) {
        return ActionDefinition.builder()
                .baseStealth(1)
                .directed(false)
                .variableBloodCost((game, action) -> Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0)))
                .resolveAction((game, action) -> {
                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                    resolveRecruitAllyAction(game, action, x, 0, entersReady, null, null, null, effectLevel);
                });
    }

    /**
     * Resolves a successful Recruit Ally minion action by deducting costs,
     * initializing basic ally
     * attributes ({@link Attributes#LIFE}, {@link Attributes#STRENGTH},
     * {@link Attributes#BLEED_AMOUNT},
     * plus optional passive {@link Attributes#STEALTH}/{@link Attributes#INTERCEPT}
     * and
     * {@code effectLevel}), moving the card to {@link Region#READY} or
     * {@link Region#UNCONTROLLED},
     * checking uniqueness contesting, and reconciling affected players.
     *
     * @param game             the game instance, may be {@code null}
     * @param action           the ongoing minion action view, may be {@code null}
     * @param bloodCost        blood cost deducted from the acting minion on success
     * @param poolCost         pool cost deducted from the acting player on success
     * @param entersReady      {@code true} to enter {@link Region#READY},
     *                         {@code false} for {@link Region#UNCONTROLLED}
     * @param lifeOverride     optional starting life override, or {@code null}
     * @param strengthOverride optional base strength override, or {@code null}
     * @param bleedOverride    optional base bleed override, or {@code null}
     * @param effectLevel      optional play-mode effect level marker, or
     *                         {@code null}
     */
    public static void resolveRecruitAllyAction(
            Game game,
            ActionView action,
            int bloodCost,
            int poolCost,
            boolean entersReady,
            Integer lifeOverride,
            Integer strengthOverride,
            Integer bleedOverride,
            String effectLevel) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> sourceOpt = action.sourceCard();
        if (sourceOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        if (effectLevel != null) {
            card.setEffectLevel(effectLevel);
        }
        Card staticCard = card.optionalCard().orElse(null);
        int life = lifeOverride != null ? lifeOverride : parseCardStat(staticCard, Card.LIFE, 1);
        int strength = strengthOverride != null ? strengthOverride : parseCardStat(staticCard, Card.STRENGTH, 0);
        int bleed = bleedOverride != null ? bleedOverride : parseCardStat(staticCard, Card.BLEED, 0);
        int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
        int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);

        card.set(Attributes.LIFE, life);
        card.set(Attributes.STRENGTH, strength);
        card.set(Attributes.BLEED_AMOUNT, bleed);
        if (stealth != 0) {
            card.set(Attributes.STEALTH, stealth);
        }
        if (intercept != 0) {
            card.set(Attributes.INTERCEPT, intercept);
        }

        if (entersReady) {
            card.moveTo(Region.READY);
        } else {
            card.optionalId(Attributes.CONTROLLER)
                    .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                    .ifPresent(ctrl -> card.set(Attributes.INDEX, ctrl.uncontrolled().size()));
            card.moveTo(Region.UNCONTROLLED);
        }
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        card.optionalId(Attributes.CONTROLLER)
                .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                .filter(p -> !action.actingPlayerId().equals(p.id()))
                .ifPresent(PlayerView::reconcile);
    }

    private static int parseCardStat(Card card, String attr, int fallback) {
        if (card == null) {
            return fallback;
        }
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return Integer.parseInt(raw.trim());
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's
     * enter-combat
     * {@code Ⓓ} action, strictly usable only by that uncontested ready Ally in
     * play.
     *
     * @param vampiresOnly      {@code true} if the ally can only enter combat with
     *                          a ready vampire
     * @param extraTargetFilter optional extra requirement on the target minion, or
     *                          {@code null}
     * @param lifeCost          optional life burned by the acting ally when the
     *                          action succeeds
     * @param baseStealth       innate stealth bonus on this enter-combat action
     * @return configured enter-combat game action builder
     */
    public static GameActionDefinitionBuilder allyEnterCombatAction(
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter,
            int lifeCost,
            int baseStealth) {
        BiPredicate<Game, View> usability = allOf(
                inPhase(Phase.MINION),
                isActivePlayer(),
                isReadyAndUnlocked(),
                (game, subject) -> subject != null
                        && (lifeCost <= 0 || subject.optionalInteger(Attributes.LIFE, 0) >= lifeCost)
                        && !eligibleAllyCombatTargets(game, subject, vampiresOnly, extraTargetFilter).isEmpty());
        return GameActionDefinitionBuilder.create()
                .name("Enter Combat")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(baseStealth)
                        .enterCombat()
                        .resolveAction((game, action) -> resolveAllyEnterCombatAction(game, action, lifeCost)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> actionView.subject()
                                .map(subj -> eligibleAllyCombatTargets(
                                        actionView.game(), subj, vampiresOnly, extraTargetFilter))
                                .orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(usability)
                .usable(inPlaySelfProviderUsable());
    }

    private static List<UUID> eligibleAllyCombatTargets(
            Game game,
            View actingAlly,
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter) {
        if (game == null || actingAlly == null) {
            return List.of();
        }
        UUID controllerId = actingAlly.optionalId(Attributes.CONTROLLER).orElse(null);
        return game.views()
                .filter(v -> !v.id().equals(actingAlly.id()))
                .filter(v -> isMinion().test(game, v))
                .filter(v -> isReady().test(game, v) && !v.isContested())
                .filter(v -> controllerId == null
                        || !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> !vampiresOnly || isVampire().test(game, v))
                .filter(v -> extraTargetFilter == null || extraTargetFilter.test(game, v))
                .map(View::id)
                .toList();
    }

    private static void resolveAllyEnterCombatAction(Game game, ActionView action, int lifeCost) {
        if (lifeCost > 0) {
            Optional<View> actorOpt = action.actingMinion();
            if (actorOpt.isEmpty()) {
                return;
            }
            View ally = actorOpt.get();
            int nextLife = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - lifeCost);
            ally.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                ally.burn(Region.ASH_HEAP);
                return;
            }
        }
        resolveEnterCombatAction(game, action);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's action to
     * gain
     * {@code amount} life (undirected), strictly usable only by that uncontested
     * ready Ally.
     *
     * @param amount      positive life gained on resolution
     * @param baseStealth innate stealth bonus on the action
     * @return configured gain-life game action builder
     */
    public static GameActionDefinitionBuilder allyGainLifeAction(int amount, int baseStealth) {
        return GameActionDefinitionBuilder.create()
                .name("Gain Life")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(baseStealth)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(ally -> {
                            if (amount > 0) {
                                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + amount);
                            }
                        })))
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                .usable(inPlaySelfProviderUsable());
    }

    /**
     * Creates a {@link TriggerDefinitionBuilder} for an Ally's unlock-phase
     * self-heal trigger,
     * gaining {@code amount} life capped at its printed starting {@link Card#LIFE}
     * when currently
     * below starting life at the start of its controller's {@link Phase#UNLOCK}.
     *
     * @param amount positive maximum life healed per unlock phase
     * @return configured trigger definition builder
     */
    public static TriggerDefinitionBuilder allyUnlockPhaseHealTrigger(int amount) {
        return TriggerDefinitionBuilder.create()
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(ally -> ally.isInPlay() && !ally.isContested())
                        .ifPresent(ally -> {
                            int maxLife = ally.optionalCard()
                                    .map(card -> parseCardStat(card, Card.LIFE, 0))
                                    .orElse(0);
                            int currentLife = ally.optionalInteger(Attributes.LIFE, 0);
                            if (maxLife > 0 && currentLife < maxLife && amount > 0) {
                                ally.set(Attributes.LIFE, Math.min(maxLife, currentLife + amount));
                            }
                        }));
    }

    private static Optional<View> resolvePlayedCard(GameActionView actionView) {
        return actionView.provider()
                .filter(v -> v.type() == EntityType.CARD
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED)
                .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED))
                .or(() -> actionView.provider().filter(v -> v.type() == EntityType.CARD))
                .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD));
    }

    private static PlayerView resolvePlayerView(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return null;
        }
        return game.views()
                .filter(v -> playerId.equals(v.id()))
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .findFirst()
                .orElse(null);
    }

    /**
     * Grants {@code amount} pool counters from the blood bank to the
     * {@code action}'s acting player
     * if still active (non-ousted).
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of pool to gain
     */
    public static void gainActingPlayerPool(ActionView action, int amount) {
        if (action == null || amount <= 0) {
            return;
        }
        action.actingPlayer()
                .filter(player -> !player.isOusted())
                .ifPresent(player -> player.set(Attributes.POOL, player.pool() + amount));
    }

    /**
     * Adds {@code amount} blood counters from the blood bank to {@code action}'s
     * {@link Attributes#TARGET_CARD} if it remains in {@link Region#UNCONTROLLED}
     * controlled
     * by the acting player.
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of blood to add
     */
    public static void addBloodToUncontrolledTarget(ActionView action, int amount) {
        if (action == null || amount <= 0) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        action.targetCard()
                .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(target -> target.optionalId(Attributes.CONTROLLER).map(actingPlayerId::equals).orElse(false))
                .ifPresent(target -> gainBlood(target, amount));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player that also
     * satisfies
     * {@code vampireRequirement}.
     *
     * @param vampireRequirement additional predicate tested against the
     *                           uncontrolled vampire target,
     *                           must not be null
     * @return action-aware uncontrolled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> uncontrolledVampireTargetValidator(
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                UUID controllerId = actionView.controllerId();
                return target.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                        && isVampire().test(actionView.game(), target)
                        && inRegion(Region.UNCONTROLLED).test(actionView.game(), target)
                        && vampireRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player whose evaluated
     * capacity is
     * strictly less than the acting minion's evaluated capacity.
     *
     * @return action-aware younger uncontrolled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> youngerUncontrolledVampireTargetValidator() {
        BiPredicate<GameActionView, String> uncontrolledVampire = uncontrolledVampireTargetValidator(isVampire());
        return (actionView, valueStr) -> {
            if (!uncontrolledVampire.test(actionView, valueStr)) {
                return false;
            }
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            if (actorOpt.isEmpty()) {
                return false;
            }
            View target = actionView.game().getView(UUID.fromString(valueStr.trim()));
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
            return targetCap < actorCap;
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a ready
     * vampire.
     *
     * @return action-aware ready vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> readyVampireTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isVampire().test(actionView.game(), target)
                        && isReady().test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a ready
     * vampire whose
     * evaluated capacity is strictly less than the acting minion's evaluated
     * capacity.
     *
     * @return action-aware younger ready vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> youngerReadyVampireTargetValidator() {
        BiPredicate<GameActionView, String> readyVampire = readyVampireTargetValidator();
        return (actionView, valueStr) -> {
            if (!readyVampire.test(actionView, valueStr)) {
                return false;
            }
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            if (actorOpt.isEmpty()) {
                return false;
            }
            View target = actionView.game().getView(UUID.fromString(valueStr.trim()));
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
            return targetCap < actorCap;
        };
    }

    /**
     * Returns a block restriction predicate forbidding the minion identified by
     * {@link Attributes#TARGET_MINION} on the attached effect from blocking the
     * host action.
     *
     * @return block restriction predicate matching {@link Attributes#TARGET_MINION}
     */
    public static BlockRestrictionPredicate forbidTargetMinionBlock() {
        return (game, action, effectView, candidateMinion) -> effectView.optionalId(Attributes.TARGET_MINION)
                .map(candidateMinion.id()::equals)
                .orElse(false);
    }

    /**
     * Returns an attach callback recording the currently declared blocking minion
     * onto
     * {@link Attributes#TARGET_MINION} of the attached effect so block restriction
     * enforcement
     * immediately fails the current block attempt and prevents re-blocking.
     *
     * @return attach callback causing the active block attempt to fail
     */
    public static ActionEffectConsumer failCurrentBlockOnAttach() {
        return (game, action, effectView) -> action.blockingMinionId()
                .ifPresent(blockerId -> effectView.set(Attributes.TARGET_MINION, blockerId));
    }

    /**
     * Returns an action-context condition matching only while the current block
     * attempt equals the
     * attached effect's {@link net.vekn.vtes.views.ActionEffectView#blockAttempt()}
     * and a blocker is active.
     *
     * @return active block-attempt condition predicate
     */
    public static ActionContextCondition currentBlockAttemptActive() {
        return (game, action, effectView) -> action.blockAttempt() == effectView.blockAttempt()
                && action.blockingMinionId().isPresent();
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing an
     * active, non-ousted
     * {@link PlayerView} distinct from the reacting controller, the current acting
     * player, and the
     * current target player.
     *
     * @return action-aware bleed redirection target player validator
     */
    public static BiPredicate<GameActionView, String> bleedRedirectTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID candidateId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                PlayerView candidate = game.getView(candidateId, PlayerView.class);
                if (candidate.isOusted() || candidateId.equals(actionView.controllerId())) {
                    return false;
                }
                Optional<ActionView> currentAction = game.view().currentAction();
                if (currentAction.isPresent()) {
                    ActionView act = currentAction.get();
                    if (candidateId.equals(act.actingPlayerId())
                            || Optional.of(candidateId).equals(act.targetPlayerId())) {
                        return false;
                    }
                }
                return true;
            } catch (IllegalArgumentException | EngineNoSuchElementException | EngineInvalidArgumentException e) {
                return false;
            }
        };
    }

    /**
     * Returns an attach callback for bleed-redirection reactions that optionally
     * locks the reacting
     * minion and changes the bleed action's target player to
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @param lockReactingMinion {@code true} to lock the reacting minion on attach
     * @return attach callback redirecting the bleed target
     */
    public static ActionEffectConsumer redirectBleedOnAttach(boolean lockReactingMinion) {
        return (game, action, effectView) -> {
            if (lockReactingMinion) {
                effectView.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
            }
            action.changeTargetPlayer(effectView.mandatoryId(Attributes.TARGET_PLAYER));
        };
    }

    /**
     * Returns an attach callback that locks the reacting minion and redirects the
     * active bleed
     * action to the reacting Methuselah's predator's predator.
     *
     * @return attach callback redirecting the bleed to predator's predator
     */
    public static ActionEffectConsumer redirectBleedToPredatorsPredatorOnAttach() {
        return (game, action, effectView) -> {
            effectView.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
            UUID reactingPlayerId = effectView.subject()
                    .flatMap(subject -> subject.optionalId(Attributes.CONTROLLER))
                    .or(() -> effectView.optionalId(Attributes.EFFECT_PLAYER))
                    .orElseThrow(() -> TraceContext.of(effectView, "redirectBleedToPredatorsPredatorOnAttach")
                            .noSuchElement("Reacting player is missing")
                            .build());
            PlayerView reactingPlayer = game.getView(reactingPlayerId, PlayerView.class);
            PlayerView predator = game.getView(reactingPlayer.predatorId(), PlayerView.class);
            action.changeTargetPlayer(predator.predatorId());
        };
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game
     * actions
     * and all game actions defined on standard cards.
     *
     * @return the initialized standard game actions repository
     */
    public static GameActionDefinitions create() {
        return create(StandardCards.create());
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game
     * actions
     * and all game actions defined by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are
     *              included, must not be null
     * @return the initialized game actions repository
     */
    public static GameActionDefinitions create(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<GameActionDefinition> definitions = new ArrayList<>(List.of(
                drawCard(),
                discardCard(),
                influenceTo(),
                influenceFrom(),
                influenceOut(),
                influenceDrawCrypt(),
                bleed(),
                hunt(),
                rescue(),
                diablerie(),
                payTitleContest(),
                yieldTitleContest(),
                payPermanentContest(),
                yieldPermanentContest(),
                edgeUnlockPool(),
                endPhase(),
                passCancelPriority(),
                castVotes(),
                castBallot(),
                gameOfMalkavChoose(),
                payCostDefinition(),
                payRemainingCostDefinition()));
        definitions.addAll(cards.gameActionDefinitions());
        return new GameActionDefinitionsRepository(definitions);
    }

    private static GameActionDefinition payCostDefinition() {
        return GameActionDefinitionBuilder.create()
                .id(PAY_COST)
                .name("Pay Cost")
                .type(GameActionType.PAY_COST)
                .assignable((game, subject) -> false)
                .usable((game, subject) -> false)
                .build();
    }

    private static GameActionDefinition payRemainingCostDefinition() {
        return GameActionDefinitionBuilder.create()
                .id(PAY_REMAINING_COST)
                .name("Pay Remaining Cost")
                .type(GameActionType.USE)
                .assignable(isPlayer())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || game.view().currentWindow() != GameWindow.PAY_COST) {
                        return false;
                    }
                    Optional<GameActionView> payCostOpt = CardCostCalculator.findActivePayCostView(game);
                    if (payCostOpt.isEmpty()) {
                        return false;
                    }
                    GameActionView payCost = payCostOpt.get();
                    UUID payingPlayerId = payCost.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null);
                    return subject.id().equals(payingPlayerId)
                            && CardCostCalculator.canPayRemainingFromDefault(game, payCost);
                })
                .evaluate((game, actionView) -> CardCostCalculator.findActivePayCostView(game)
                        .ifPresent(payCost -> CardCostCalculator.payRemainingOnly(game, payCost)))
                .build();
    }

    /**
     * Creates a {@link ReferendumDefinitions} registry populated with all
     * referendum definitions
     * declared on {@link StandardCards}.
     *
     * @return the initialized standard referendum definitions repository
     */
    public static ReferendumDefinitions referendumDefinitions() {
        return referendumDefinitions(StandardCards.create());
    }

    /**
     * Creates a {@link ReferendumDefinitions} registry populated with all
     * referendum definitions
     * declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level referendum definitions are
     *              included, must not be null
     * @return the initialized referendum definitions repository
     */
    public static ReferendumDefinitions referendumDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        return new ReferendumDefinitionsRepository(cards.referendumDefinitions());
    }

    /**
     * Creates a {@link CombatEffectDefinitions} registry populated with all combat
     * effect
     * definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard combat effect definitions repository
     */
    public static CombatEffectDefinitions combatEffectDefinitions() {
        return combatEffectDefinitions(StandardCards.create());
    }

    /**
     * Creates a {@link CombatEffectDefinitions} registry populated with all combat
     * effect
     * definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level combat effect definitions are
     *              included, must not be null
     * @return the initialized combat effect definitions repository
     */
    public static CombatEffectDefinitions combatEffectDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        return new CombatEffectDefinitionsRepository(cards.combatEffectDefinitions());
    }

    /**
     * Resolves a successful enter-combat minion action (such as Bum's Rush) by
     * validating its
     * target minion in {@link Region#READY} and opening a {@link CombatView} with
     * the parent action
     * suspended in {@link ActionState#IN_COMBAT}.
     *
     * @param game   the current game instance, must not be null
     * @param action the resolved enter-combat action view, must not be null
     */
    public static void resolveEnterCombatAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(action, "ActionView is null");
        TraceContext context = TraceContext.of(game, "StandardGameActions.resolveEnterCombatAction")
                .argument("action", action)
                .enter();
        UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION)
                .or(() -> action.optionalId(Attributes.TARGET))
                .orElseThrow(() -> context.invalidArgument("Enter-combat action requires target minion").build());
        View targetMinion = game.getView(targetMinionId);
        context.require(() -> isMinion().test(game, targetMinion)
                && targetMinion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !targetMinion.isContested(),
                "Target minion for enter-combat action must be an uncontested minion in READY region");
        CombatView.createFromAction(game, action, targetMinionId, false);
        context.leave();
    }

    /**
     * Returns the count of active (non-ousted) players currently in {@code game}.
     *
     * @param game the game instance, may be {@code null}
     * @return active player count ({@code 0} if {@code game} is null)
     */
    public static int activePlayerCount(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .count();
    }

    /**
     * Adds blood counters to {@code minion} capped at its current evaluated
     * capacity, delegating to {@link MinionView#gainBlood(int)} or
     * {@link CardView#gainBlood(int)} when applicable.
     *
     * @param minion the minion receiving blood, must not be null
     * @param amount the requested amount of blood to gain
     * @return the actual amount of blood gained
     */
    public static int gainBloodCapped(View minion, int amount) {
        Objects.requireNonNull(minion, "Minion is null");
        if (amount <= 0) {
            return 0;
        }
        if (minion instanceof MinionView minionView) {
            return minionView.gainBlood(amount);
        }
        if (minion instanceof CardView cardView && cardView.isInPlay() && cardView.capacity() > 0) {
            return cardView.gainBlood(amount);
        }
        int currentBlood = minion.optionalInteger(Attributes.BLOOD, 0);
        int capacity = minion.integerValue(Attributes.CAPACITY, 0).value();
        int availableRoom = Math.max(0, capacity - currentBlood);
        int gained = Math.min(amount, availableRoom);
        if (gained > 0) {
            minion.set(Attributes.BLOOD, currentBlood + gained);
        }
        return gained;
    }

    /**
     * Parses an allocation string formatted as {@code "<uuid>=<amount>,..."} or
     * {@code "<uuid>:<amount>,..."} into an ordered map of target IDs to positive
     * amounts.
     *
     * @param raw the serialized allocation string
     * @return an unmodifiable ordered map of target UUIDs to positive integer
     *         allocations
     * @throws IllegalArgumentException if the string is blank, malformed, contains
     *                                  duplicate targets,
     *                                  or specifies non-positive integer amounts
     */
    public static Map<UUID, Integer> parseAllocations(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Allocations must not be blank");
        }
        Map<UUID, Integer> result = new LinkedHashMap<>();
        String[] entries = raw.split("[,;]");
        for (String entry : entries) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Empty allocation entry in: " + raw);
            }
            int sep = trimmed.indexOf('=');
            if (sep < 0) {
                sep = trimmed.indexOf(':');
            }
            if (sep <= 0 || sep == trimmed.length() - 1) {
                throw new IllegalArgumentException("Malformed allocation entry: " + trimmed);
            }
            UUID targetId = UUID.fromString(trimmed.substring(0, sep).trim());
            int amount = Integer.parseInt(trimmed.substring(sep + 1).trim());
            if (amount <= 0) {
                throw new IllegalArgumentException("Allocation amount must be positive for " + targetId);
            }
            if (result.put(targetId, amount) != null) {
                throw new IllegalArgumentException("Duplicate allocation target: " + targetId);
            }
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Allocations must specify at least one target");
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Returns an argument validator checking pool-burn allocations across active
     * players.
     *
     * @param minTargets    minimum number of distinct active players required
     * @param expectedTotal exact sum of points required across those players
     * @return an argument validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> playerPoolAllocationValidator(
            int minTargets, int expectedTotal) {
        return playerPoolAllocationValidator(minTargets, game -> expectedTotal);
    }

    /**
     * Returns an argument validator checking pool-burn allocations across active
     * players where the
     * total points to allocate depend on current game state.
     *
     * @param minTargets    minimum number of distinct active players required
     * @param totalSupplier function computing the required total points from the
     *                      active game
     * @return an argument validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> playerPoolAllocationValidator(
            int minTargets, ToIntFunction<Game> totalSupplier) {
        Objects.requireNonNull(totalSupplier, "Total supplier is null");
        return (actionView, raw) -> {
            if (actionView == null || raw == null || raw.isBlank()) {
                return false;
            }
            Game game = actionView.game();
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(raw);
            } catch (IllegalArgumentException e) {
                return false;
            }
            if (allocations.size() < minTargets) {
                return false;
            }
            int expectedTotal = totalSupplier.applyAsInt(game);
            int sum = 0;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                PlayerView player = resolvePlayerView(game, entry.getKey());
                if (player == null || player.isOusted()) {
                    return false;
                }
                sum += entry.getValue();
            }
            return sum == expectedTotal;
        };
    }

    /**
     * Returns an argument validator requiring the selected target player to be
     * another active
     * Methuselah who strictly has more pool than the acting player.
     *
     * @return a target-player validator for {@link Attributes#TARGET_PLAYER}
     */
    public static BiPredicate<GameActionView, String> playerWithMorePoolTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetPlayerId;
            try {
                targetPlayerId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            Game game = actionView.game();
            PlayerView actorPlayer = resolvePlayerView(game, actionView.controllerId());
            PlayerView target = resolvePlayerView(game, targetPlayerId);
            return actorPlayer != null
                    && !actorPlayer.isOusted()
                    && target != null
                    && !target.isOusted()
                    && !target.id().equals(actorPlayer.id())
                    && target.pool() > actorPlayer.pool();
        };
    }

    /**
     * Returns an argument validator for {@code Parity Shift} pool allocations
     * requiring at least one
     * active recipient distinct from the chosen {@link Attributes#TARGET_PLAYER}
     * totaling {@code 3}
     * pool.
     *
     * @return an allocation validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> parityShiftAllocationValidator() {
        return (actionView, raw) -> {
            if (actionView == null || raw == null || raw.isBlank()) {
                return false;
            }
            Optional<UUID> targetIdOpt = actionView.optionalId(Attributes.TARGET_PLAYER);
            if (targetIdOpt.isEmpty()) {
                return false;
            }
            UUID excludedTargetId = targetIdOpt.get();
            Game game = actionView.game();
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(raw);
            } catch (IllegalArgumentException e) {
                return false;
            }
            int sum = 0;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                if (entry.getKey().equals(excludedTargetId)) {
                    return false;
                }
                PlayerView recipient = resolvePlayerView(game, entry.getKey());
                if (recipient == null || recipient.isOusted()) {
                    return false;
                }
                sum += entry.getValue();
            }
            return sum == 3;
        };
    }

    /**
     * Returns an argument validator requiring the selected target minion to be a
     * ready vampire who
     * has cast votes or ballots in the current referendum.
     *
     * @return a target-minion validator for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> referendumVotedVampireTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetMinionId;
            try {
                targetMinionId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            Game game = actionView.game();
            Optional<ReferendumView> referendum = game.view().currentReferendum();
            if (referendum.isEmpty() || !referendum.get().hasMinionCastVotesOrBallots(targetMinionId)) {
                return false;
            }
            return game.views()
                    .filter(v -> targetMinionId.equals(v.id()))
                    .anyMatch(v -> isVampire().test(game, v) && isReady().test(game, v));
        };
    }

    /**
     * Returns an argument validator for {@code Awe} requiring a non-negative
     * integer {@code X}
     * within the acting vampire's available blood counters.
     *
     * @return an amount validator for {@link Attributes#AMOUNT}
     */
    public static BiPredicate<GameActionView, String> aweBloodAmountValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            Optional<Integer> amount = Conversions.optionalInteger(valueStr);
            if (amount.isEmpty() || amount.get() < 0) {
                return false;
            }
            Game game = actionView.game();
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            return actorOpt
                    .map(actor -> amount.get() <= actor.optionalInteger(Attributes.BLOOD, 0))
                    .orElse(false);
        };
    }

    /**
     * Returns an argument validator for superior {@code Voter Captivation}
     * {@code [PRE]} requiring a
     * non-negative integer count of pool counters to move (at most
     * {@code min(2, passedBy)}).
     *
     * @return an amount validator for {@link Attributes#AMOUNT}
     */
    public static BiPredicate<GameActionView, String> voterCaptivationPoolAmountValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            Optional<Integer> amount = Conversions.optionalInteger(valueStr);
            if (amount.isEmpty() || amount.get() < 0) {
                return false;
            }
            ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
            if (referendum == null || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                return false;
            }
            int maxToPool = Math.min(2, referendum.passedBy());
            return amount.get() <= maxToPool;
        };
    }

    /**
     * Returns an argument validator for {@code Amici Noctis} allocations among
     * ready Lasombra
     * controlled by the acting player (at most 1 blood each) and the acting
     * player's pool (at most
     * 1 pool, or 2 pool if the acting Lasombra is titled).
     *
     * @return an argument validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> amiciNoctisAllocationValidator() {
        return (actionView, raw) -> {
            if (actionView == null || raw == null || raw.isBlank()) {
                return false;
            }
            Game game = actionView.game();
            ReferendumView referendum = game.view().currentReferendum().orElse(null);
            if (referendum == null
                    || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED
                    || referendum.passedBy() <= 0) {
                return false;
            }
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(raw);
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actorPlayerId = actionView.controllerId();
            View actingMinion = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject)
                    .orElse(null);
            if (actingMinion == null
                    || !Optional.of(actorPlayerId).equals(actingMinion.optionalId(Attributes.CONTROLLER))) {
                return false;
            }
            int maxPoolGain = isTitled().test(game, actingMinion) ? 2 : 1;

            java.util.Set<UUID> readyLasombraIds = game.views()
                    .filter(v -> isVampire().test(game, v)
                            && isReady().test(game, v)
                            && hasClan("Lasombra").test(game, v)
                            && Optional.of(actorPlayerId).equals(v.optionalId(Attributes.CONTROLLER)))
                    .map(View::id)
                    .collect(java.util.stream.Collectors.toSet());

            int maxTotalCapacity = readyLasombraIds.size() + maxPoolGain;
            int expectedTotal = Math.min(referendum.passedBy(), maxTotalCapacity);
            int sum = 0;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                UUID targetId = entry.getKey();
                int amount = entry.getValue();
                if (targetId.equals(actorPlayerId)) {
                    if (amount > maxPoolGain) {
                        return false;
                    }
                } else if (readyLasombraIds.contains(targetId)) {
                    if (amount > 1) {
                        return false;
                    }
                } else {
                    return false;
                }
                sum += amount;
            }
            return sum == expectedTotal;
        };
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting any active, non-ousted
     * opponent player (distinct from the acting Methuselah), for cards such as
     * Kindred Spirits that allow cross-table bleeds.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument anyOpponentPlayerTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID controllerId = actionView.controllerId();
                    return activePlayers(game).stream()
                            .filter(p -> !p.id().equals(controllerId))
                            .map(PlayerView::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting a vampire currently in
     * {@link Region#TORPOR}.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument torporVampireArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.MINION)
                .regions(Region.TORPOR)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> isVampire().test(game, v) && inRegion(Region.TORPOR).test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a typed {@link AllocationArgument} distributing an exact fixed pool
     * total across at
     * least {@code minTargets} non-ousted Methuselahs (such as Kine Resources
     * Contested).
     *
     * @param argumentName  target attribute name, must not be null
     * @param minTargets    minimum number of distinct active players required
     * @param expectedTotal exact sum of points required across chosen players
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument playerPoolAllocationArgument(
            String argumentName, int minTargets, int expectedTotal) {
        return playerPoolAllocationArgument(argumentName, minTargets, game -> expectedTotal);
    }

    /**
     * Creates a typed {@link AllocationArgument} distributing a game-derived pool
     * total across at
     * least {@code minTargets} non-ousted Methuselahs.
     *
     * @param argumentName  target attribute name, must not be null
     * @param minTargets    minimum number of distinct active players required
     * @param totalSupplier function computing required total points from the active
     *                      game
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument playerPoolAllocationArgument(
            String argumentName, int minTargets, ToIntFunction<Game> totalSupplier) {
        Objects.requireNonNull(totalSupplier, "Total supplier is null");
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER)
                .candidates(actionView -> activePlayers(actionView.game()).stream()
                        .map(PlayerView::id)
                        .toList())
                .exactTotal(actionView -> totalSupplier.applyAsInt(actionView.game()))
                .minTargets(minTargets)
                .minPerTarget(1)
                .unit("pool")
                .build();
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting another active
     * Methuselah who
     * strictly has more pool than the acting player (such as Parity Shift).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument playerWithMorePoolTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    PlayerView actorPlayer = resolvePlayerView(game, actionView.controllerId());
                    if (actorPlayer == null || actorPlayer.isOusted()) {
                        return List.of();
                    }
                    return activePlayers(game).stream()
                            .filter(p -> !p.id().equals(actorPlayer.id())
                                    && p.pool() > actorPlayer.pool())
                            .map(PlayerView::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a typed {@link AllocationArgument} for Parity Shift distributing
     * {@code 3} pool across
     * active Methuselahs distinct from the already-selected
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument parityShiftAllocationArgument(String argumentName) {
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Optional<UUID> excluded = actionView.optionalId(Attributes.TARGET_PLAYER);
                    if (excluded.isEmpty()) {
                        return List.of();
                    }
                    return activePlayers(actionView.game()).stream()
                            .filter(p -> !p.id().equals(excluded.get()))
                            .map(PlayerView::id)
                            .toList();
                })
                .exactTotal(actionView -> actionView.optionalId(Attributes.TARGET_PLAYER).isPresent() ? 3 : -1)
                .minTargets(1)
                .minPerTarget(1)
                .unit("pool")
                .build();
    }

    private static List<PlayerView> activePlayers(Game game) {
        List<PlayerView> cached = game.view().players();
        if (cached != null) {
            return cached.stream().filter(p -> !p.isOusted()).toList();
        }
        return game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .toList();
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing {@code 0..blood} for
     * Awe.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument aweBloodAmountArgument(String argumentName) {
        return NumberRangeArgument.builder(argumentName)
                .min(0)
                .max(actionView -> {
                    Game game = actionView.game();
                    return actionView.optionalId(Attributes.ACTING_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .or(actionView::subject)
                            .map(actor -> actor.optionalInteger(Attributes.BLOOD, 0))
                            .orElse(-1);
                })
                .unit("blood")
                .build();
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing
     * {@code 0..min(2, passedBy)} pool for
     * superior Voter Captivation.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument voterCaptivationPoolAmountArgument(String argumentName) {
        return NumberRangeArgument.builder(argumentName)
                .min(0)
                .max(actionView -> {
                    ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
                    if (referendum == null || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                        return -1;
                    }
                    return Math.min(2, referendum.passedBy());
                })
                .unit("pool")
                .build();
    }

    /**
     * Creates a typed {@link AllocationArgument} for Amici Noctis distributing
     * blood among ready
     * Lasombra controlled by the acting player (max 1 each) and pool to the acting
     * player (max 1,
     * or 2 if the acting Lasombra is titled).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument amiciNoctisAllocationArgument(String argumentName) {
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER, EntityType.MINION)
                .candidates(actionView -> {
                    Map<UUID, Integer> caps = computeAmiciNoctisCaps(actionView);
                    return caps != null ? List.copyOf(caps.keySet()) : List.of();
                })
                .perTargetMax(StandardGameActions::computeAmiciNoctisCaps)
                .exactTotal(actionView -> {
                    Map<UUID, Integer> caps = computeAmiciNoctisCaps(actionView);
                    if (caps == null) {
                        return -1;
                    }
                    ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
                    if (referendum == null || referendum.passedBy() <= 0) {
                        return -1;
                    }
                    int capacity = caps.values().stream().mapToInt(Integer::intValue).sum();
                    return Math.min(referendum.passedBy(), capacity);
                })
                .minTargets(1)
                .minPerTarget(1)
                .unit("pool/blood")
                .build();
    }

    private static Map<UUID, Integer> computeAmiciNoctisCaps(GameActionView actionView) {
        Game game = actionView.game();
        ReferendumView referendum = game.view().currentReferendum().orElse(null);
        if (referendum == null
                || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED
                || referendum.passedBy() <= 0) {
            return null;
        }
        UUID actorPlayerId = actionView.controllerId();
        View actingMinion = actionView.optionalId(Attributes.ACTING_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .or(actionView::subject)
                .orElse(null);
        if (actingMinion == null
                || !Optional.of(actorPlayerId).equals(actingMinion.optionalId(Attributes.CONTROLLER))) {
            return null;
        }
        int maxPoolGain = isTitled().test(game, actingMinion) ? 2 : 1;
        Map<UUID, Integer> caps = new LinkedHashMap<>();
        caps.put(actorPlayerId, maxPoolGain);
        game.views()
                .filter(v -> isVampire().test(game, v)
                        && isReady().test(game, v)
                        && hasClan("Lasombra").test(game, v)
                        && Optional.of(actorPlayerId).equals(v.optionalId(Attributes.CONTROLLER)))
                .map(View::id)
                .forEach(id -> caps.put(id, 1));
        return caps;
    }

    /**
     * Creates a reusable {@link OptionChoiceArgument} prompting the player to
     * select a VTES clan.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link OptionChoiceArgument}
     */
    public static GameActionArgument clanArgument(String argumentName) {
        return OptionChoiceArgument.clan(argumentName);
    }

    /**
     * Resolves a passing political referendum that burns allocated pool from chosen
     * Methuselahs.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolvePoolBurnAllocations(Game game, ReferendumView referendum) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        String raw = referendum.allocationsRaw()
                .orElseThrow(() -> new IllegalStateException("Referendum missing ALLOCATIONS attribute"));
        Map<UUID, Integer> allocations = parseAllocations(raw);
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            PlayerView player = resolvePlayerView(game, entry.getKey());
            if (player != null && !player.isOusted()) {
                payPool(game, player, entry.getValue());
            }
        }
    }

    /**
     * Resolves {@code Banishment}, moving the chosen younger ready vampire to the
     * uncontrolled
     * region while keeping blood counters and attached cards with it (locked status
     * cleared).
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolveBanishment(Game game, ReferendumView referendum) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        View targetMinion = referendum.targetMinion().orElse(null);
        if (targetMinion == null
                || targetMinion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !isVampire().test(game, targetMinion)) {
            return;
        }
        UUID ownerId = targetMinion.ownerId();
        UUID previousControllerId = targetMinion.optionalId(Attributes.CONTROLLER).orElse(ownerId);
        PlayerView ownerPlayer = resolvePlayerView(game, ownerId);
        PlayerView previousController = resolvePlayerView(game, previousControllerId);

        targetMinion.set(Attributes.LOCKED, false);
        targetMinion.set(Attributes.CONTROLLER, ownerId);
        if (targetMinion.type() == EntityType.CARD && ownerPlayer != null) {
            targetMinion.set(Attributes.INDEX, ownerPlayer.uncontrolled().size());
        }
        targetMinion.moveTo(Region.UNCONTROLLED);

        if (ownerPlayer != null) {
            ownerPlayer.reconcile();
        }
        if (previousController != null && !previousController.id().equals(ownerId)) {
            previousController.reconcile();
        }
    }

    /**
     * Resolves {@code Ancilla Empowerment}, forcing each active Methuselah to burn
     * 1 pool for each
     * minion he or she controls in ready or torpor regions.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolveAncillaEmpowerment(Game game, ReferendumView referendum) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        List<PlayerView> activePlayers = game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .toList();
        for (PlayerView player : activePlayers) {
            long minionCount = game.views()
                    .filter(v -> isMinion().test(game, v)
                            && Optional.of(player.id()).equals(v.optionalId(Attributes.CONTROLLER)))
                    .filter(v -> {
                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                        return r == Region.READY || r == Region.TORPOR;
                    })
                    .count();
            if (minionCount > 0) {
                payPool(game, player, (int) minionCount);
            }
        }
    }

    /**
     * Resolves {@code Parity Shift}, burning 3 pool from the chosen Methuselah and
     * distributing up
     * to that pool according to {@link Attributes#ALLOCATIONS} (or to the calling
     * Methuselah if no
     * explicit allocations were supplied).
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolveParityShift(Game game, ReferendumView referendum) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Optional<PlayerView> optTarget = referendum.targetPlayer();
        if (optTarget.isEmpty() || optTarget.get().isOusted()) {
            return;
        }
        PlayerView target = optTarget.get();
        int availableBefore = Math.max(0, target.pool());
        if (availableBefore > 0) {
            payPool(game, target, 3);
        }
        int gainedTotal = Math.min(3, availableBefore);
        if (gainedTotal <= 0) {
            return;
        }
        Optional<String> rawAllocations = referendum.allocationsRaw();
        if (rawAllocations.isPresent() && !rawAllocations.get().isBlank()) {
            Map<UUID, Integer> allocations = parseAllocations(rawAllocations.get());
            int remaining = gainedTotal;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                if (remaining <= 0) {
                    break;
                }
                int share = Math.min(entry.getValue(), remaining);
                PlayerView recipient = resolvePlayerView(game, entry.getKey());
                if (recipient != null && !recipient.isOusted() && share > 0) {
                    recipient.set(Attributes.POOL, recipient.pool() + share);
                    remaining -= share;
                }
            }
        } else {
            referendum.callingPlayer()
                    .filter(caller -> !caller.isOusted())
                    .ifPresent(caller -> caller.set(Attributes.POOL, caller.pool() + gainedTotal));
        }
    }

    /**
     * Resolves {@code Bribes}'s tally payout: each other active Methuselah who cast
     * at least one
     * vote or ballot in favor of and none against the referendum gains 1 pool.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     * @param effect     the attached {@code Bribes} effect, must not be null
     */
    public static void resolveBribesTally(
            Game game, ReferendumView referendum, ActionEffectView effect) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Objects.requireNonNull(effect, "Effect is null");
        UUID callerId = effect.effectPlayerId().orElse(referendum.callingPlayerId());
        for (UUID voterId : referendum.playersWhoVotedForOnly()) {
            if (!voterId.equals(callerId)) {
                PlayerView voter = resolvePlayerView(game, voterId);
                if (voter != null && !voter.isOusted()) {
                    voter.set(Attributes.POOL, voter.pool() + 1);
                }
            }
        }
    }

    /**
     * Resolves {@code Scalpel Tongue}: locks the chosen minion, cancels its cast
     * votes and ballots
     * (forcing it to abstain), and optionally burns 1 blood at superior level.
     *
     * @param game      the game state, must not be null
     * @param action    the active political action view, must not be null
     * @param effect    the attached {@code Scalpel Tongue} effect, must not be null
     * @param burnBlood {@code true} at superior {@code [CEL][PRE]} to burn 1 blood
     *                  from target
     */
    public static void resolveScalpelTongue(
            Game game, ActionView action, ActionEffectView effect, boolean burnBlood) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(action, "Action is null");
        Objects.requireNonNull(effect, "Effect is null");
        UUID targetId = effect.mandatoryId(Attributes.TARGET_MINION);
        View target = game.getView(targetId);
        target.set(Attributes.LOCKED, true);
        game.view().currentReferendum().ifPresent(ref -> ref.cancelMinionVotesAndAbstain(target.id()));
        if (burnBlood) {
            payBlood(target, 1);
        }
    }

    /**
     * Resolves {@code Voter Captivation} for the calling vampire: at inferior
     * {@code [pre]}, gains
     * {@code passedBy} blood (capped at capacity); at superior {@code [PRE]}, moves
     * up to 2 of
     * those counters to the controlling Methuselah's pool and gains the remainder
     * as capped blood.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolved post-referendum view, must not be null
     * @param effect     the attached {@code Voter Captivation} effect, must not be
     *                   null
     * @param superior   {@code true} when played at superior {@code [PRE]}
     */
    public static void resolveVoterCaptivation(
            Game game,
            ReferendumView referendum,
            ActionEffectView effect,
            boolean superior) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Objects.requireNonNull(effect, "Effect is null");
        if (referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
            return;
        }
        int passedBy = referendum.passedBy();
        if (passedBy <= 0) {
            return;
        }
        int toPool = 0;
        if (superior) {
            int maxPool = Math.min(2, passedBy);
            int requested = effect.optionalInteger(Attributes.AMOUNT, maxPool);
            toPool = Math.max(0, Math.min(maxPool, requested));
            if (toPool > 0) {
                int gain = toPool;
                referendum.callingPlayer()
                        .filter(p -> !p.isOusted())
                        .ifPresent(p -> p.set(Attributes.POOL, p.pool() + gain));
            }
        }
        int toBlood = passedBy - toPool;
        if (toBlood > 0) {
            referendum.callingMinion().ifPresent(actor -> gainBloodCapped(actor, toBlood));
        }
    }

    /**
     * Resolves {@code Amici Noctis}, distributing {@code passedBy} counters from
     * the blood bank
     * among ready Lasombra controlled by the actor (up to 1 blood each, capped at
     * capacity) and
     * the acting player's pool (up to 1, or 2 if the acting Lasombra is titled).
     *
     * @param game       the game state, must not be null
     * @param referendum the resolved post-referendum view, must not be null
     * @param effect     the attached {@code Amici Noctis} effect, must not be null
     */
    public static void resolveAmiciNoctis(
            Game game, ReferendumView referendum, ActionEffectView effect) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Objects.requireNonNull(effect, "Effect is null");
        if (referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
            return;
        }
        String raw = effect.optionalString(Attributes.ALLOCATIONS)
                .orElseThrow(() -> new IllegalStateException("Amici Noctis missing ALLOCATIONS"));
        Map<UUID, Integer> allocations = parseAllocations(raw);
        UUID actorPlayerId = referendum.callingPlayerId();
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            UUID targetId = entry.getKey();
            int amount = entry.getValue();
            if (targetId.equals(actorPlayerId)) {
                PlayerView actorPlayer = resolvePlayerView(game, actorPlayerId);
                if (actorPlayer != null && !actorPlayer.isOusted()) {
                    actorPlayer.set(Attributes.POOL, actorPlayer.pool() + amount);
                }
            } else {
                game.views()
                        .filter(v -> targetId.equals(v.id())
                                && isVampire().test(game, v)
                                && isReady().test(game, v)
                                && Optional.of(actorPlayerId).equals(v.optionalId(Attributes.CONTROLLER)))
                        .findFirst()
                        .ifPresent(vampire -> gainBloodCapped(vampire, amount));
            }
        }
    }

    /**
     * Creates an {@link ActionDefinitions} registry populated with standard minion
     * action definitions
     * and all ongoing action definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard ongoing action definitions repository
     */
    public static ActionDefinitions actionDefinitions() {
        return actionDefinitions(StandardCards.create());
    }

    /**
     * Creates an {@link ActionDefinitions} registry populated with standard minion
     * action definitions
     * and all ongoing action definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are
     *              included, must not be null
     * @return the initialized ongoing action definitions repository
     */
    public static ActionDefinitions actionDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<ActionDefinition> definitions = new ArrayList<>(List.of(
                bleedActionDefinition(),
                huntActionDefinition(),
                rescueActionDefinition(),
                diablerieActionDefinition()));
        definitions.addAll(cards.actionDefinitions());
        return new ActionDefinitionsRepository(definitions);
    }

    /**
     * Creates an {@link ActionEffectDefinitions} registry populated with all
     * attached effect
     * definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard action effect definitions repository
     */
    public static ActionEffectDefinitions actionEffectDefinitions() {
        return actionEffectDefinitions(StandardCards.create());
    }

    /**
     * Creates an {@link ActionEffectDefinitions} registry populated with all
     * attached effect
     * definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level effect definitions are
     *              included, must not be null
     * @return the initialized action effect definitions repository
     */
    public static ActionEffectDefinitions actionEffectDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        return new ActionEffectDefinitionsRepository(cards.actionEffectDefinitions());
    }

    /**
     * Resolves a minion action that places its played action card into the acting
     * player's
     * {@link Region#IN_PLAY} region as an unlocked permanent (such as Army of
     * Rats).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing minion action view, may be {@code null}
     */
    public static void putPlayedActionCardInPlay(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.sourceCard().ifPresent(card -> action.actingPlayer().ifPresent(player -> {
            card.set(Attributes.LOCKED, false);
            card.moveTo(Region.IN_PLAY);
            player.attachView(card);
            game.checkContest(card);
            player.reconcile();
        }));
    }

    /**
     * Transfers control of an in-play permanent (such as a stolen location) to
     * {@code newController},
     * updating its {@link Attributes#CONTROLLER}, re-attaching it to
     * {@code newController}, and
     * reconciling both affected players so triggers and provided actions re-bind
     * cleanly.
     *
     * @param game          the current game instance, may be {@code null}
     * @param permanent     the in-play permanent view, may be {@code null}
     * @param newController the player gaining control, may be {@code null}
     */
    public static void transferPermanentControl(Game game, View permanent, PlayerView newController) {
        if (game == null || permanent == null || newController == null) {
            return;
        }
        UUID previousControllerId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView previousController = previousControllerId != null
                ? resolvePlayerView(game, previousControllerId)
                : null;
        if (previousController != null) {
            previousController.detachView(permanent);
        }
        permanent.set(Attributes.CONTROLLER, newController.id());
        permanent.moveTo(Region.IN_PLAY);
        newController.attachView(permanent);
        game.checkContest(permanent);
        if (previousController != null) {
            previousController.reconcile();
        }
        newController.reconcile();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} provided by an in-play
     * permanent (such as
     * Army of Rats) that allows any ready, unlocked minion to take a {@code (D)}
     * action directed at
     * the permanent's controller to burn that permanent.
     *
     * @param cardId card identifier of the permanent providing this burn action,
     *               must not be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnInPlayCardAction(String cardId) {
        Objects.requireNonNull(cardId, "CardId is null");
        return GameActionDefinitionBuilder.create("burn_in_play:" + cardId)
                .name("Burn In-Play Card")
                .action(ActionDefinition.builder()
                        .directed((game, action) -> true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .ifPresent(target -> {
                                    UUID ownerId = target.optionalId(Attributes.OWNER).orElse(null);
                                    UUID ctrlId = target.optionalId(Attributes.CONTROLLER).orElse(null);
                                    target.moveTo(Region.ASH_HEAP);
                                    if (ownerId != null) {
                                        PlayerView owner = resolvePlayerView(game, ownerId);
                                        if (owner != null) {
                                            owner.reconcile();
                                        }
                                    }
                                    if (ctrlId != null && !ctrlId.equals(ownerId)) {
                                        PlayerView ctrl = resolvePlayerView(game, ctrlId);
                                        if (ctrl != null) {
                                            ctrl.reconcile();
                                        }
                                    }
                                })))
                .argumentValidator(Attributes.TARGET_CARD, burnPermanentTargetValidator(cardId))
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && Optional.of(cardId).equals(provider.optionalString(Attributes.CARD_ID)));
    }

    /**
     * Validates that {@code targetCardIdStr} refers to an uncontested
     * {@link Region#IN_PLAY} permanent
     * matching {@code cardId}.
     *
     * @param cardId expected card identifier, must not be null
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> burnPermanentTargetValidator(String cardId) {
        Objects.requireNonNull(cardId, "CardId is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && Optional.of(cardId).equals(v.optionalString(Attributes.CARD_ID)));
        };
    }

    /**
     * Validates that {@code TARGET_CARD} refers to an {@link Region#IN_PLAY}
     * {@code location}
     * permanent controlled by a Methuselah other than the acting player (used by
     * Dominate Kine).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> stealLocationTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actingControllerId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> CardRequirements.isLocationPermanent().test(actionView.game(), v)
                            && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
        };
    }

    /**
     * Resolves {@code Vast Wealth}: scans the acting player's library top-down for
     * the first
     * {@code Equipment} card, pays its blood/pool cost if affordable, equips it
     * onto the acting
     * minion, and shuffles the remaining library.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing Vast Wealth equip action, may be {@code null}
     */
    public static void resolveVastWealthEquip(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        Optional<PlayerView> playerOpt = action.actingPlayer();
        Optional<View> actorOpt = action.actingMinion();
        if (playerOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        PlayerView player = playerOpt.get();
        View actor = actorOpt.get();
        List<CardView> library = player.library();
        CardView foundEquipment = null;
        for (CardView cardView : library) {
            Card card = cardView.card();
            if ("Equipment".equalsIgnoreCase(card.get(Card.TYPE))) {
                foundEquipment = cardView;
                break;
            }
        }
        if (foundEquipment != null) {
            Card card = foundEquipment.card();
            int bloodCost = parseCardStat(card, Card.BLOOD_COST, 0);
            int poolCost = parseCardStat(card, Card.POOL_COST, 0);
            boolean canPayBlood = bloodCost <= 0 || actor.optionalInteger(Attributes.BLOOD, 0) >= bloodCost;
            boolean canPayPool = poolCost <= 0 || player.pool() >= poolCost;
            if (canPayBlood && canPayPool) {
                if (bloodCost > 0) {
                    payBlood(actor, bloodCost);
                }
                if (poolCost > 0) {
                    payPool(game, player, poolCost);
                }
                foundEquipment.moveTo(Region.IN_PLAY);
                actor.attachView(foundEquipment);
                game.checkContest(foundEquipment);
            }
        }
        List<CardView> remaining = new ArrayList<>(player.library());
        java.util.Collections.shuffle(remaining);
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
    }

    /**
     * Applies {@code amount} points of non-combat aggravated damage to
     * {@code vampire} (e.g.
     * Daring the Dawn): burns 1 blood per point while blood remains (or burns the
     * vampire if a point
     * cannot be paid from blood), and sends a surviving vampire to
     * {@link Region#TORPOR}.
     *
     * @param game    the current game instance, may be {@code null}
     * @param vampire the vampire taking aggravated damage, may be {@code null}
     * @param amount  positive points of aggravated damage
     */
    public static void applyNonCombatAggravatedDamage(Game game, View vampire, int amount) {
        if (game == null || vampire == null || amount <= 0) {
            return;
        }
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (amount > blood) {
            vampire.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    vampire.id(), Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
            return;
        }
        payBlood(vampire, amount);
        game.queue().push(Events.changeMinionRegion(
                vampire.id(), Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
    }

    private static GameActionDefinition gameOfMalkavChoose() {
        return GameActionDefinitionBuilder.create(GAME_OF_MALKAV_CHOOSE)
                .name("Game of Malkav: Choose Number")
                .use()
                .assignable(CardRequirements.isPlayer())
                .argumentValidator(Attributes.AMOUNT, "DONE"::equals)
                .build();
    }

    /**
     * Initiates a concurrent secret-number prompt for {@code Game of Malkav}
     * ({@code "100800"})
     * across all non-ousted Methuselahs.
     *
     * @param game       the current game instance
     * @param actionView the played Master {@code Game of Malkav} action view
     */
    public static void resolveGameOfMalkav(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        UUID casterId = actionView.controllerId();
        List<PlayerView> participants = game.view().players().stream()
                .filter(p -> !p.isOusted())
                .toList();
        if (participants.isEmpty()) {
            return;
        }
        GameView gameView = game.view();
        gameView.set(Attributes.SECRET_CHOICE_ID, UUID.randomUUID());
        gameView.set(Attributes.SECRET_CHOICE_CARD_ID, "100800");
        gameView.set(Attributes.SECRET_CHOICE_CASTER, casterId);
        gameView.set(Attributes.SECRET_CHOICE_PLAYERS, String.join(",",
                participants.stream().map(p -> p.id().toString()).toList()));
        gameView.set(Attributes.SECRET_CHOICE_SUBMISSIONS, "");
        gameView.set(Attributes.SECRET_CHOICE_REVEALED, false);
        gameView.set(Attributes.SECRET_CHOICE_RESULTS, "");
    }

    /**
     * Records a Methuselah's secret number submission for {@code Game of Malkav}
     * and reveals/resolves
     * all choices simultaneously once every active participant has submitted.
     *
     * @param game       the current game instance, must not be null
     * @param actionView the active {@code "100800:choose"} game action view, must
     *                   not be null
     * @param playerId   the submitting Methuselah UUID, must not be null
     * @param value      the submitted number string, must not be null
     */
    public static void handleGameOfMalkavSubmission(
            Game game, GameActionView actionView, UUID playerId, String value) {
        TraceContext context = TraceContext.of(actionView, "handleGameOfMalkavSubmission")
                .argument("playerId", playerId)
                .argument("value", value)
                .requireNonNull(game, "Game is null")
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(value, "Value is null")
                .enter();

        GameView gameView = game.view();
        context.require(() -> !gameView.optionalBoolean(Attributes.SECRET_CHOICE_REVEALED, false),
                "Game of Malkav has already been revealed");

        List<UUID> participants = new ArrayList<>();
        for (String token : gameView.optionalString(Attributes.SECRET_CHOICE_PLAYERS).orElse("").split(",")) {
            if (!token.isBlank()) {
                participants.add(UUID.fromString(token.trim()));
            }
        }
        context.require(() -> participants.contains(playerId), "Player is not a participant");

        Map<UUID, Integer> submissions = parseSecretChoiceSubmissions(
                gameView.optionalString(Attributes.SECRET_CHOICE_SUBMISSIONS).orElse(""));
        context.require(() -> !submissions.containsKey(playerId), "Player already submitted a choice");

        int choice;
        try {
            choice = Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw context.invalidArgument("Choice must be an integer").build();
        }
        UUID casterId = gameView.optionalId(Attributes.SECRET_CHOICE_CASTER).orElse(null);
        int max = playerId.equals(casterId) ? 6 : 5;
        context.require(() -> choice >= 1 && choice <= max,
                "Choice must be between 1 and " + max);

        submissions.put(playerId, choice);
        List<String> encodedSubmissions = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : submissions.entrySet()) {
            encodedSubmissions.add(entry.getKey() + "=" + entry.getValue());
        }
        gameView.set(Attributes.SECRET_CHOICE_SUBMISSIONS, String.join(",", encodedSubmissions));

        if (submissions.size() == participants.size()) {
            List<String> encodedResults = new ArrayList<>();
            for (UUID pid : participants) {
                int chosen = submissions.get(pid);
                boolean burned = false;
                for (UUID otherId : participants) {
                    if (!otherId.equals(pid) && submissions.get(otherId) == chosen - 1) {
                        burned = true;
                        break;
                    }
                }
                int delta = burned ? -chosen : chosen;
                PlayerView pv = resolvePlayerView(game, pid);
                if (pv != null && !pv.isOusted()) {
                    if (delta < 0) {
                        payPool(game, pv, -delta);
                    } else {
                        pv.set(Attributes.POOL, pv.pool() + delta);
                    }
                }
                encodedResults.add(pid + "=" + chosen + ":" + delta);
            }
            gameView.set(Attributes.SECRET_CHOICE_RESULTS, String.join(",", encodedResults));
            gameView.set(Attributes.SECRET_CHOICE_REVEALED, true);
            game.queue().push(Events.gameActionArgument(actionView.id(), Attributes.AMOUNT, "DONE", null));
        }
        context.leave();
    }

    /**
     * Decodes {@link Attributes#SECRET_CHOICE_SUBMISSIONS} into an ordered
     * player-to-choice map.
     *
     * @param raw comma-separated {@code playerId=choice} string
     * @return decoded submissions map
     */
    public static Map<UUID, Integer> parseSecretChoiceSubmissions(String raw) {
        Map<UUID, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split("=");
            if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank()) {
                result.put(UUID.fromString(parts[0].trim()), Integer.parseInt(parts[1].trim()));
            }
        }
        return result;
    }

    /**
     * Decodes {@link Attributes#SECRET_CHOICE_RESULTS} into a map of player UUID to
     * {@code [chosenNumber, poolDelta]}.
     *
     * @param raw comma-separated {@code playerId=choice:delta} string
     * @return decoded results map
     */
    public static Map<UUID, int[]> parseSecretChoiceResults(String raw) {
        Map<UUID, int[]> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split("=");
            if (parts.length == 2) {
                String[] vals = parts[1].trim().split(":");
                if (vals.length == 2) {
                    result.put(
                            UUID.fromString(parts[0].trim()),
                            new int[] { Integer.parseInt(vals[0].trim()), Integer.parseInt(vals[1].trim()) });
                }
            }
        }
        return result;
    }
}
