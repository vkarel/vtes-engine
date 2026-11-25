package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.currentActionByOtherPlayer;
import static net.vekn.vtes.cards.CardRequirements.currentActionType;
import static net.vekn.vtes.cards.CardRequirements.hasCardsInLibrary;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isCrypt;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;

/**
 * Factory and registry of standard game actions defined by the VTES rules engine.
 */
public final class StandardGameActions {
    /**
     * Standard game action identifier for drawing a card from the library.
     */
    public static final String DRAW_CARD = "standard_draw_card";

    /**
     * Standard game action identifier for discarding a card from hand to the ash heap.
     */
    public static final String DISCARD_CARD = "standard_discard_card";

    /**
     * Standard game action identifier for transferring pool to a vampire in the uncontrolled region.
     */
    public static final String INFLUENCE_TO = "standard_influence_to";

    /**
     * Standard game action identifier for transferring blood from a vampire in the uncontrolled region to pool.
     */
    public static final String INFLUENCE_FROM = "standard_influence_from";

    /**
     * Standard game action identifier for moving an uncontrolled vampire to the ready region
     * once its blood counters meet or exceed its capacity.
     */
    public static final String INFLUENCE_OUT = "standard_influence_out";

    /**
     * Standard game action identifier for bleeding a Methuselah with a ready crypt minion.
     */
    public static final String BLEED = "standard_bleed";

    /**
     * Standard game action identifier for hunting to gain 1 blood with a ready vampire.
     */
    public static final String HUNT = "standard_hunt";

    /**
     * Standard game action identifier for rescuing a vampire from torpor.
     */
    public static final String RESCUE = "standard_rescue";

    /**
     * Standard game action identifier for committing diablerie on a vampire in torpor.
     */
    public static final String DIABLERIE = "standard_diablerie";

    private static final BiPredicate<Game, View> READY_MINION_ACTION = allOf(
            inPhase(Phase.MINION),
            isReadyAndUnlocked());

    private StandardGameActions() {
    }

    private static BiPredicate<Game, View> hasTransfers(int minTransfers) {
        return (game, subject) -> subject != null
                && subject.optionalId(Attributes.CONTROLLER).isPresent()
                && subject.controller().as(PlayerView.class).transfers() >= minTransfers;
    }

    private static View requireUncontrolledSubject(GameActionView actionView, String actionName) {
        TraceContext actionContext = TraceContext.of(actionView, actionName);
        View card = actionView.subject()
                .orElseThrow(() -> actionContext.noSuchElement("Subject is missing for " + actionName + " action").build());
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
     * a {@link EntityType#CARD} controlled by the acting player in {@link Region#HAND}.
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
     * Creates the definition for the requirement-free standard discard card game action,
     * moving a chosen card from hand to the ash heap and immediately enqueueing
     * {@link net.vekn.vtes.events.DrawToHandSizeEvent}.
     *
     * @return the {@link GameActionDefinition} for discarding a card from hand
     */
    public static GameActionDefinition discardCard() {
        return GameActionDefinitionBuilder.create(DISCARD_CARD)
                .name("Discard Card")
                .use()
                .assignable(isPlayer())
                .argumentValidator(Attributes.TARGET_CARD, handCardArgumentValidator())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    player.discardCard(cardId);
                    GameEventHandler.enqueueDrawToHandSize(game, player.id());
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
                .argumentValidator(Attributes.AMOUNT, (actionView, valueStr) -> {
                    Optional<Integer> optAmount = Conversions.optionalInteger(valueStr);
                    if (optAmount.isEmpty() || optAmount.get() <= 0) {
                        return false;
                    }
                    int amount = optAmount.get();
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int transfersCost = amount;
                    return player.transfers() >= transfersCost && player.pool() >= amount;
                })
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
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
     * Creates the definition for the standard influence from action, moving blood from
     * an uncontrolled vampire to player pool at the cost of 2 transfers per blood.
     *
     * @return the {@link GameActionDefinition} for influence from
     */
    public static GameActionDefinition influenceFrom() {
        return GameActionDefinitionBuilder.create(INFLUENCE_FROM)
                .name("Influence From")
                .use()
                .argumentValidator(Attributes.AMOUNT, (actionView, valueStr) -> {
                    Optional<Integer> optAmount = Conversions.optionalInteger(valueStr);
                    if (optAmount.isEmpty() || optAmount.get() <= 0) {
                        return false;
                    }
                    int amount = optAmount.get();
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int transfersCost = amount * 2;
                    if (player.transfers() < transfersCost) {
                        return false;
                    }
                    View card = actionView.subject().orElse(null);
                    if (card == null) {
                        return false;
                    }
                    int currentBlood = card.optionalInteger(Attributes.BLOOD, 0);
                    return currentBlood >= amount;
                })
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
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
     * Creates the definition for the standard influence out game action, moving an uncontrolled vampire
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
     * Returns an argument validator requiring a non-blank UUID referencing an active,
     * non-ousted opponent player (prioritizing the acting Methuselah's prey when assigned).
     *
     * @return action-aware target player validation predicate for bleeding
     */
    public static BiPredicate<GameActionView, String> bleedTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                PlayerView target = actionView.game().getView(targetId, PlayerView.class);
                if (target.isOusted()) {
                    return false;
                }
                UUID controllerId = actionView.controllerId();
                if (target.id().equals(controllerId)) {
                    return false;
                }
                if (actionView.controller() instanceof PlayerView controller
                        && controller.optionalId(Attributes.PREY).isPresent()) {
                    return target.id().equals(controller.preyId());
                }
                return true;
            } catch (IllegalArgumentException | EngineNoSuchElementException | EngineInvalidArgumentException e) {
                return false;
            }
        };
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
     * Creates the ongoing {@link ActionDefinition} for the standard hunt action (+1 stealth, undirected).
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
     * Creates the ongoing {@link ActionDefinition} for the standard rescue action from torpor.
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
     * Creates the ongoing {@link ActionDefinition} for the standard diablerie action in torpor.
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
     * Resolves a bleed action against the target Methuselah, deducting {@link ActionView#bleedAmount()}
     * pool (floored at {@code 0} bleed); any resulting oust is processed asynchronously by
     * {@link net.vekn.vtes.events.CheckGameStateEvent}.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing bleed action view, may be {@code null}
     * @return the positive bleed amount resolved against the target, or {@code 0} if none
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
        return amount;
    }

    /**
     * Creates the definition for the standard bleed action performed by a crypt minion.
     *
     * @return the {@link GameActionDefinition} for bleeding
     */
    public static GameActionDefinition bleed() {
        return GameActionDefinitionBuilder.create(BLEED)
                .name("Bleed")
                .action(bleedActionDefinition())
                .argumentValidator(Attributes.TARGET_PLAYER, bleedTargetValidator())
                .assignable(isCrypt())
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
                .argumentValidator(Attributes.TARGET_MINION, torporVampireArgumentValidator())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard diablerie action performed by a vampire
     * against a vampire in {@link Region#TORPOR}.
     *
     * @return the {@link GameActionDefinition} for committing diablerie
     */
    public static GameActionDefinition diablerie() {
        return GameActionDefinitionBuilder.create(DIABLERIE)
                .name("Diablerie")
                .action(diablerieActionDefinition())
                .argumentValidator(Attributes.TARGET_MINION, torporVampireArgumentValidator())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates an {@link AttributeEffect} that increases a vampire's proficiency in {@code discipline} by one level.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @param sourceName optional card or effect source name included in descriptions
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
     * Creates the ongoing in-play {@link AttributeEffect}s for a Discipline Master card:
     * one effect adding 1 level of {@code discipline}, and (for all disciplines other than
     * Maleficia and Striga) a second effect adding 1 capacity.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return unmodifiable list of attribute effects provided by the card in play
     */
    public static List<AttributeEffect> disciplineMasterEffects(String discipline) {
        return disciplineMasterEffects(discipline, null);
    }

    /**
     * Creates the ongoing in-play {@link AttributeEffect}s for a Discipline Master card:
     * one effect adding 1 level of {@code discipline}, and (for all disciplines other than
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
     * Creates a {@link GameActionDefinitionBuilder} for a standard Discipline Master card
     * targeting a single vampire that does not yet have the superior level of {@code discipline}.
     * On evaluation, the card is moved into play and attached to {@code targetMinion}.
     *
     * @param discipline the discipline name or 3-letter code granted by this card, must not be null
     * @return a configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder disciplineMaster(String discipline) {
        Objects.requireNonNull(discipline, "Discipline is null");
        BiPredicate<Game, View> validTarget = allOf(isVampire(), not(hasSuperiorDiscipline(discipline)));
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(inPhase(Phase.MASTER))
                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                    if (valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    try {
                        UUID targetId = UUID.fromString(valueStr.trim());
                        View target = actionView.game().getView(targetId);
                        return validTarget.test(actionView.game(), target);
                    } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                        return false;
                    }
                })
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
     * Creates a {@link GameActionDefinitionBuilder} for the Sudden Reversal Master card
     * (out-of-turn cancellation of another player's Master card).
     * Usable only during a {@link GameWindow#CANCEL_WINDOW} for a non-cancelled
     * {@link GameActionType#MASTER} action played by another player while the reacting
     * player holds priority and has a remaining master phase action.
     * On evaluation, cancels the parent game action and moves the Sudden Reversal card to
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
     * Deducts {@code amount} blood counters from {@code minion} (floored at {@code 0}).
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
     * Deducts {@code amount} blood counters from the {@code actionView}'s subject minion.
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
     * Deducts {@code amount} pool counters from {@code player}. Any resulting oust when pool drops to
     * {@code 0} or less is handled asynchronously by {@link net.vekn.vtes.events.CheckGameStateEvent}.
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
     * @param view   the minion or uncontrolled vampire gaining blood, may be {@code null}
     * @param amount the positive amount of blood to add
     */
    public static void gainBlood(View view, int amount) {
        if (view == null || amount <= 0) {
            return;
        }
        view.set(Attributes.BLOOD, view.optionalInteger(Attributes.BLOOD, 0) + amount);
    }

    /**
     * Deducts {@code amount} blood counters from the {@code action}'s acting minion.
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
     * Returns an argument validator requiring a non-blank UUID matching the currently
     * declared blocking minion on the active {@link ActionView}, optionally restricted
     * to minions controlled by the reacting player.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be controlled by
     *                       the reacting player
     * @return action-aware blocking minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> blockingMinionTargetValidator(boolean ownControlOnly) {
        return blockingMinionTargetValidator(ownControlOnly, (game, target) -> true);
    }

    /**
     * Returns an argument validator requiring a non-blank UUID matching the currently
     * declared blocking minion on the active {@link ActionView}, optionally restricted
     * to minions controlled by the reacting player and satisfying {@code requirement}.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be controlled by
     *                       the reacting player
     * @param requirement    additional requirement predicate tested against the blocking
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
     * Tests whether {@code candidate} is a locked, ready minion eligible to unlock and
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
     * Returns an argument validator requiring a non-blank UUID referencing a locked minion
     * controlled by the reacting player that can unlock and attempt to block right now and
     * satisfies {@code minionRequirement}.
     *
     * @param minionRequirement additional requirement tested against the target minion,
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
     * ({@link net.vekn.vtes.cards.CardRequirements#isMinion()}) satisfying {@code minionRequirement}.
     *
     * @param minionRequirement additional requirement tested against the minion target, must not be null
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
     * Returns an argument validator requiring a non-blank UUID referencing a vampire controlled by
     * the acting player that also satisfies {@code vampireRequirement}.
     *
     * @param vampireRequirement additional requirement tested against the vampire target, must not be null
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
     * Returns an argument validator requiring a strictly positive integer amount no greater than
     * the current blood counters on the {@link Attributes#TARGET_MINION} gathered earlier in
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
     * Moves the played library card backing a non-permanent Master {@link GameActionView} from
     * {@link Region#AS_IS_PLAYED} to the owner's {@link Region#ASH_HEAP} and reconciles owner/controller.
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
     * Moves the played library card backing a permanent Master {@link GameActionView} into
     * {@link Region#IN_PLAY}, attaches it to {@code host}, checks unique card contest status, and
     * reconciles the controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, may be {@code null}
     * @param host       the host minion or player view receiving this permanent, may be {@code null}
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
     * Resolves a successful Equip Equipment or Employ Retainer minion action by deducting the
     * blood/pool cost on success, setting optional {@code effectLevel} and {@link Attributes#LIFE},
     * moving the card to {@link Region#IN_PLAY}, attaching it to the acting minion, checking
     * unique card contest status, and reconciling affected players.
     *
     * @param game        the game instance, may be {@code null}
     * @param action      the ongoing minion action view, may be {@code null}
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param life        retainer starting life counters ({@code 0} if none/equipment)
     * @param effectLevel play-mode effect level marker to persist on the card, or {@code null}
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
        if (bloodCost > 0) {
            payActingMinionBlood(action, bloodCost);
        }
        if (poolCost > 0) {
            action.actingPlayer().ifPresent(player -> payPool(game, player, poolCost));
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
     * Grants {@code amount} pool counters from the blood bank to the {@code action}'s acting player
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
     * {@link Attributes#TARGET_CARD} if it remains in {@link Region#UNCONTROLLED} controlled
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
     * Returns an argument validator requiring a non-blank UUID referencing any active,
     * non-ousted opponent {@link PlayerView} (distinct from the acting player).
     *
     * @return action-aware opponent target player validation predicate
     */
    public static BiPredicate<GameActionView, String> anyOpponentPlayerTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                PlayerView target = actionView.game().getView(targetId, PlayerView.class);
                return !target.isOusted() && !target.id().equals(actionView.controllerId());
            } catch (IllegalArgumentException | EngineNoSuchElementException | EngineInvalidArgumentException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player that also satisfies
     * {@code vampireRequirement}.
     *
     * @param vampireRequirement additional predicate tested against the uncontrolled vampire target,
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
     * Returns an argument validator requiring a non-blank UUID referencing a vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player whose evaluated capacity is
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
     * Returns an argument validator requiring a non-blank UUID referencing a ready vampire.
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
     * Returns an argument validator requiring a non-blank UUID referencing a ready vampire whose
     * evaluated capacity is strictly less than the acting minion's evaluated capacity.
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
     * {@link Attributes#TARGET_MINION} on the attached effect from blocking the host action.
     *
     * @return block restriction predicate matching {@link Attributes#TARGET_MINION}
     */
    public static BlockRestrictionPredicate forbidTargetMinionBlock() {
        return (game, action, effectView, candidateMinion) -> effectView.optionalId(Attributes.TARGET_MINION)
                .map(candidateMinion.id()::equals)
                .orElse(false);
    }

    /**
     * Returns an attach callback recording the currently declared blocking minion onto
     * {@link Attributes#TARGET_MINION} of the attached effect so block restriction enforcement
     * immediately fails the current block attempt and prevents re-blocking.
     *
     * @return attach callback causing the active block attempt to fail
     */
    public static ActionEffectConsumer failCurrentBlockOnAttach() {
        return (game, action, effectView) -> action.blockingMinionId()
                .ifPresent(blockerId -> effectView.set(Attributes.TARGET_MINION, blockerId));
    }

    /**
     * Returns an action-context condition matching only while the current block attempt equals the
     * attached effect's {@link net.vekn.vtes.views.ActionEffectView#blockAttempt()} and a blocker is active.
     *
     * @return active block-attempt condition predicate
     */
    public static ActionContextCondition currentBlockAttemptActive() {
        return (game, action, effectView) -> action.blockAttempt() == effectView.blockAttempt()
                && action.blockingMinionId().isPresent();
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing an active, non-ousted
     * {@link PlayerView} distinct from the reacting controller, the current acting player, and the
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
     * Returns an attach callback for bleed-redirection reactions that optionally locks the reacting
     * minion and changes the bleed action's target player to {@link Attributes#TARGET_PLAYER}.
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
     * Returns an attach callback that locks the reacting minion and redirects the active bleed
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
     * Creates a {@link GameActionDefinitions} registry populated with standard game actions
     * and all game actions defined on standard cards.
     *
     * @return the initialized standard game actions repository
     */
    public static GameActionDefinitions create() {
        return create(StandardCards.create());
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game actions
     * and all game actions defined by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are included, must not be null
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
                bleed(),
                hunt(),
                rescue(),
                diablerie()));
        definitions.addAll(cards.gameActionDefinitions());
        return new GameActionDefinitionsRepository(definitions);
    }

    /**
     * Creates an {@link ActionDefinitions} registry populated with standard minion action definitions
     * and all ongoing action definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard ongoing action definitions repository
     */
    public static ActionDefinitions actionDefinitions() {
        return actionDefinitions(StandardCards.create());
    }

    /**
     * Creates an {@link ActionDefinitions} registry populated with standard minion action definitions
     * and all ongoing action definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are included, must not be null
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
     * Creates an {@link ActionEffectDefinitions} registry populated with all attached effect
     * definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard action effect definitions repository
     */
    public static ActionEffectDefinitions actionEffectDefinitions() {
        return actionEffectDefinitions(StandardCards.create());
    }

    /**
     * Creates an {@link ActionEffectDefinitions} registry populated with all attached effect
     * definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level effect definitions are included, must not be null
     * @return the initialized action effect definitions repository
     */
    public static ActionEffectDefinitions actionEffectDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        return new ActionEffectDefinitionsRepository(cards.actionEffectDefinitions());
    }
}
