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
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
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
                    player.set(Attributes.POOL, player.pool() - amount);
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
    private static BiPredicate<GameActionView, String> bleedTargetValidator() {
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

    private static boolean isTargetControlledByOtherPlayer(Game game, GameActionView actionView, String attributeName) {
        if (game == null || actionView == null || attributeName == null) {
            return false;
        }
        Optional<UUID> actorController = actionView.optionalId(Attributes.CONTROLLER);
        Optional<UUID> targetId = actionView.optionalId(attributeName);
        if (actorController.isEmpty() || targetId.isEmpty()) {
            return false;
        }
        return game.views()
                .filter(v -> targetId.get().equals(v.id()))
                .findFirst()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .map(targetController -> !targetController.equals(actorController.get()))
                .orElse(false);
    }

    /**
     * Creates the definition for the standard bleed action performed by a crypt minion.
     *
     * @return the {@link GameActionDefinition} for bleeding
     */
    public static GameActionDefinition bleed() {
        return GameActionDefinitionBuilder.create(BLEED)
                .name("Bleed")
                .bleed()
                .directed(true)
                .argumentValidator(Attributes.TARGET_PLAYER, bleedTargetValidator())
                .assignable(isCrypt())
                .usable(READY_MINION_ACTION)
                .resolveAction((game, action) -> action.targetPlayer().ifPresent(target -> {
                    if (target.isOusted()) {
                        return;
                    }
                    int amount = action.bleedAmount();
                    if (amount > 0) {
                        target.set(Attributes.POOL, target.pool() - amount);
                    }
                    if (target.pool() <= 0) {
                        game.view().oustPlayer(target);
                    }
                }))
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
                .hunt()
                .baseStealth(1)
                .directed(false)
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                    int amount = action.huntAmount();
                    if (amount > 0) {
                        actor.set(Attributes.BLOOD, actor.optionalInteger(Attributes.BLOOD, 0) + amount);
                    }
                }))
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
                .rescue()
                .directed((game, actionView) -> isTargetControlledByOtherPlayer(game, actionView, Attributes.TARGET_MINION))
                .argumentValidator(Attributes.TARGET_MINION, torporVampireArgumentValidator())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                        target.moveTo(Region.READY);
                        target.optionalId(Attributes.CONTROLLER).ifPresent(ctrlId -> game.views()
                                .filter(v -> ctrlId.equals(v.id()))
                                .filter(PlayerView.class::isInstance)
                                .findFirst()
                                .ifPresent(View::reconcile));
                    }
                }))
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
                .diablerie()
                .directed((game, actionView) -> isTargetControlledByOtherPlayer(game, actionView, Attributes.TARGET_MINION))
                .argumentValidator(Attributes.TARGET_MINION, torporVampireArgumentValidator())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION)
                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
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
                }))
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
}
