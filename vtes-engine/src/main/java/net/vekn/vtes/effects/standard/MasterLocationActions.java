package net.vekn.vtes.effects.standard;

import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.currentActionByOtherPlayer;
import static net.vekn.vtes.cards.CardRequirements.currentActionType;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.effects.standard.StandardGameActions.BLEED;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_BLOOD_DOLL;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_CENTRALIZED_BACKGROUND_CHECK;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_CHARISMA;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_FORWARD_MOMENTUM;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_RAVNOS_CACHE;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_RAVNOS_CARNIVAL;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_THERBOLD_REALTY;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_THE_LINE;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_THE_SHARD_LONDON;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_VENTRUE_HEADQUARTERS;
import static net.vekn.vtes.effects.standard.StandardGameActions.CARD_VILLEIN;
import static net.vekn.vtes.effects.standard.StandardGameActions.CHANNEL_10_INTERCEPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.CLUB_ZOMBIE_GAIN_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.CLUB_ZOMBIE_INTERCEPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.CREEPSHOW_CASINO_STEALTH;
import static net.vekn.vtes.effects.standard.StandardGameActions.CREMATORIUM_BURN_VAMPIRE;
import static net.vekn.vtes.effects.standard.StandardGameActions.CURSED_ABATTOIR_BLEED;
import static net.vekn.vtes.effects.standard.StandardGameActions.DUMMY_CORPORATION_REDUCE_BLEED;
import static net.vekn.vtes.effects.standard.StandardGameActions.ECOTERRORISTS_ADD_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.FAILSAFE_BURN_FOR_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.FLESHFORGE_STORE;
import static net.vekn.vtes.effects.standard.StandardGameActions.FORWARD_MOMENTUM_UNLOCK;
import static net.vekn.vtes.effects.standard.StandardGameActions.FRAGMENT_DISCARD;
import static net.vekn.vtes.effects.standard.StandardGameActions.FRAGMENT_DRAW;
import static net.vekn.vtes.effects.standard.StandardGameActions.GOLCONDA_CANCEL_PROMPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.KRCG_INTERCEPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.KRCG_INTERCEPT_OTHER;
import static net.vekn.vtes.effects.standard.StandardGameActions.MAUSOLEUM_VENICE_VOTES;
import static net.vekn.vtes.effects.standard.StandardGameActions.OXFORD_UNIVERSITY_VOTES;
import static net.vekn.vtes.effects.standard.StandardGameActions.PARTHENON_EXTRA_MASTER;
import static net.vekn.vtes.effects.standard.StandardGameActions.PAY_COST;
import static net.vekn.vtes.effects.standard.StandardGameActions.POWERBASE_MUNICH_BURN;
import static net.vekn.vtes.effects.standard.StandardGameActions.POWERBASE_MUNICH_TO_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.POWERBASE_MUNICH_TO_VAMPIRE;
import static net.vekn.vtes.effects.standard.StandardGameActions.RACK_GAIN_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.RACK_STEAL;
import static net.vekn.vtes.effects.standard.StandardGameActions.RAVNOS_CACHE_ADD_COUNTERS;
import static net.vekn.vtes.effects.standard.StandardGameActions.RAVNOS_CACHE_PAY_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.RAVNOS_CACHE_PAY_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.RAVNOS_CARNIVAL_PAY_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.RUMOR_MILL_CHOOSE;
import static net.vekn.vtes.effects.standard.StandardGameActions.RUMOR_MILL_INTERCEPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.SLAUGHTERHOUSE_BURN_LIBRARY;
import static net.vekn.vtes.effects.standard.StandardGameActions.STORAGE_ANNEX_EXCHANGE;
import static net.vekn.vtes.effects.standard.StandardGameActions.TENSION_IN_THE_RANKS_BURN;
import static net.vekn.vtes.effects.standard.StandardGameActions.THE_COVEN_ADD_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.THE_LINE_PAY_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.THE_SHARD_PAY_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.THE_SHARD_PAY_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.THREESTAR_ADD_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.THREESTAR_TO_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.THREESTAR_TO_VAMPIRE;
import static net.vekn.vtes.effects.standard.StandardGameActions.VESSEL_BLOOD_TO_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.VESSEL_POOL_TO_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.WASSERSCHLOSS_ADD_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.WASSERSCHLOSS_BURN;
import static net.vekn.vtes.effects.standard.StandardGameActions.WASSERSCHLOSS_TO_UNCONTROLLED;
import static net.vekn.vtes.effects.standard.StandardGameActions.WASTE_MANAGEMENT_RETURN;
import static net.vekn.vtes.effects.standard.StandardGameActions.WEEPING_STONE_BURN;
import static net.vekn.vtes.effects.standard.StandardGameActions.WEEPING_STONE_GAIN_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.WIDER_VIEW_BURN_FOR_POOL;
import static net.vekn.vtes.effects.standard.StandardGameActions.WIDER_VIEW_CYCLE_CRYPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.WMRH_INTERCEPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.discardPlayedMasterCard;
import static net.vekn.vtes.effects.standard.StandardGameActions.gainBloodCapped;
import static net.vekn.vtes.effects.standard.StandardGameActions.hasTransfers;
import static net.vekn.vtes.effects.standard.StandardGameActions.payBlood;
import static net.vekn.vtes.effects.standard.StandardGameActions.payPool;
import static net.vekn.vtes.effects.standard.StandardGameActions.putPlayedMasterInPlay;
import static net.vekn.vtes.effects.standard.StandardGameActions.transferPermanentControl;

/**
 * Domain helpers and action builders for Master cards, Hunting Grounds, Locations, and resource-transfer permanents.
 */
public final class MasterLocationActions {
    private MasterLocationActions() {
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
     * Counts in-play, uncontested cards with {@code cardId} currently attached to
     * {@code host}.
     *
     * @param host   the host view, may be {@code null}
     * @param cardId card ID to match, may be {@code null}
     * @return count of matching attached cards
     */
    public static int countAttachedCards(View host, String cardId) {
        if (host == null || cardId == null || !host.isInPlay()) {
            return 0;
        }
        return (int) host.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Counts all in-play, uncontested cards with {@code cardId} controlled by
     * {@code playerId}.
     *
     * @param game     the current game instance, may be {@code null}
     * @param playerId controller player UUID, may be {@code null}
     * @param cardId   card ID to match, may be {@code null}
     * @return count of matching controlled cards in play
     */
    public static int countControlledCardsInPlay(Game game, UUID playerId, String cardId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(playerId, "playerId is null");
        Objects.requireNonNull(cardId, "cardId is null");
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Life in the City}
     * (Trifle Master adding 1 blood to any ready vampire).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lifeInTheCityMaster() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        CardRequirements.existsViewMatching(allOf(isVampire(), isReady()))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        gainBloodCapped(target, 1);
                    }
                    discardPlayedMasterCard(game, actionView);
                });
    }

    /**
     * Creates the provided game action definition for {@code Failsafe}
     * (if controller has fewer than 3 pool, use a master phase action to burn this
     * card and gain 4 pool).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder failsafeBurnForPool() {
        return GameActionDefinitionBuilder.create(FAILSAFE_BURN_FOR_POOL)
                .name("Failsafe: Burn for 4 Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && player.masterActions() >= 1
                        && player.pool() < 3)
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.MASTER_ACTIONS, Math.max(0, player.masterActions() - 1));
                    player.set(Attributes.POOL, player.pool() + 4);
                    actionView.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        player.reconcile();
                    });
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Galaric's Legacy}
     * (Trifle Master placed on a ready non-titled, non-Anarch vampire you control
     * to make them Anarch).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder galaricsLegacyMaster() {
        BiPredicate<Game, View> validTarget = allOf(
                isVampire(),
                isReady(),
                not(isTitled()),
                not(hasSect(Sect.ANARCH)));
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(validTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> validTarget.test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    putPlayedMasterInPlay(game, actionView, target);
                });
    }

    /**
     * Creates the provided game action definition for {@code The Coven}
     * (lock to add 2 blood to a ready vampire you control).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theCovenAddBlood() {
        return GameActionDefinitionBuilder.create(THE_COVEN_ADD_BLOOD)
                .name("The Coven: Add 2 Blood")
                .use()
                .assignable(isPlayer())
                .usable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && controlsMinionMatching(allOf(isVampire(), isReady())).test(game, player))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v) && isReady().test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(coven -> coven.set(Attributes.LOCKED, true));
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 2);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Vessel}
     * (1 pool Trifle Master placed on a vampire, optionally burning a
     * {@code Blood Doll}).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselMaster() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        canPayPool(1),
                        CardRequirements.existsViewMatching(
                                allOf(isVampire(), CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR))))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                        .regions(Region.IN_PLAY)
                        .selections(0, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> CARD_BLOOD_DOLL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    putPlayedMasterInPlay(game, actionView, target);
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .map(game::getView)
                            .filter(v -> CARD_BLOOD_DOLL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .ifPresent(doll -> {
                                doll.moveTo(Region.ASH_HEAP);
                                if (doll.optionalId(Attributes.CONTROLLER).isPresent()) {
                                    doll.controller().reconcile();
                                }
                            });
                });
    }

    /**
     * Creates the provided game action definition for {@code Vessel} moving 1 blood
     * from the
     * attached vampire to its controller's pool during that controller's unlock
     * phase.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselBloodToPool() {
        return GameActionDefinitionBuilder.create(VESSEL_BLOOD_TO_POOL)
                .name("Vessel: Move 1 Blood to Pool")
                .use()
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && subject.isInPlay()
                        && provider.controllerId().equals(subject.controllerId())
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.markUsedThisTurn();
                    actionView.subject().ifPresent(host -> {
                        payBlood(host, 1);
                        if (host.controller() instanceof PlayerView ctrl) {
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                        }
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "+1 pool, -1 blood");
                    });
                }));
    }

    /**
     * Creates the provided game action definition for {@code Vessel} moving 1 pool
     * from the
     * attached vampire's controller to the vampire during that controller's unlock
     * phase.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselPoolToBlood() {
        return GameActionDefinitionBuilder.create(VESSEL_POOL_TO_BLOOD)
                .name("Vessel: Move 1 Pool to Blood")
                .use()
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && subject.isInPlay()
                        && provider.controllerId().equals(subject.controllerId())
                        && subject.controller() instanceof PlayerView ctrl
                        && ctrl.pool() >= 1
                        && subject.optionalInteger(Attributes.BLOOD, 0) < subject
                                .optionalInteger(Attributes.CAPACITY, 0))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.markUsedThisTurn();
                    actionView.subject().ifPresent(host -> {
                        if (host.controller() instanceof PlayerView ctrl && ctrl.pool() >= 1) {
                            payPool(game, ctrl, 1);
                            gainBloodCapped(host, 1);
                            game.view().appendActionLogDetail(
                                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "-1 pool, +1 blood");
                        }
                    });
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Villein}
     * (Trifle Master placed on a controlled vampire to move 2 to 5 blood to pool,
     * costing +1 pool per existing {@code Villein} on that vampire and surcharging
     * future {@code Minion Tap}s).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder villeinMaster() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(
                                        v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game,
                                                        v)
                                                && canPayBlood(1).test(game, v)
                                                && player.pool() >= countAttachedCards(v, CARD_VILLEIN))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            UUID controllerId = player.id();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game,
                                            v))
                                    .filter(v -> canPayBlood(1).test(game, v))
                                    .filter(v -> player.pool() >= countAttachedCards(v, CARD_VILLEIN))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> {
                            int blood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(2, blood);
                        })
                        .max(actionView -> {
                            int blood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(5, blood);
                        })
                        .unit("blood")
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    int surcharge = countAttachedCards(target, CARD_VILLEIN);
                    if (surcharge > 0) {
                        payPool(game, player, surcharge);
                    }
                    int requested = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    int moved = Math.min(Math.min(5, Math.max(0, requested)),
                            target.optionalInteger(Attributes.BLOOD, 0));
                    if (moved > 0) {
                        payBlood(target, moved);
                        player.set(Attributes.POOL, player.pool() + moved);
                        String surchargeSuffix = surcharge > 0 ? " (-" + surcharge + " pool surcharge)" : "";
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "moved " + moved + " blood to pool" + surchargeSuffix);
                    }
                    putPlayedMasterInPlay(game, actionView, target);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Wash}
     * (out-of-turn Trifle cancelling a predator or prey's Master card and refunding
     * their master phase action immediately or at their next master phase).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wash() {
        return GameActionDefinitionBuilder.create()
                .masterOutOfTurn()
                .delayedReplacementUntil(Phase.UNLOCK)
                .assignable(isPlayer())
                .usable(allOf(
                        inWindow(GameWindow.CANCEL_WINDOW),
                        currentActionType(GameActionType.MASTER),
                        (game, subject) -> {
                            if (game == null || !(subject instanceof PlayerView self)) {
                                return false;
                            }
                            UUID parentControllerId = game.view().currentGameAction()
                                    .map(GameActionView::controllerId)
                                    .orElse(null);
                            if (parentControllerId == null) {
                                return false;
                            }
                            UUID predId = self.optionalId(Attributes.PREDATOR).orElse(null);
                            UUID preyId = self.optionalId(Attributes.PREY).orElse(null);
                            return parentControllerId.equals(predId) || parentControllerId.equals(preyId);
                        }))
                .evaluate((game, actionView) -> {
                    Optional<GameActionView> parentOpt = actionView.parent() != null
                            ? Optional.of(actionView.parent())
                            : game.view().currentGameAction().filter(ga -> !ga.id().equals(actionView.id()));
                    actionView.cancelParent();
                    parentOpt.ifPresent(parent -> {
                        if (parent.controller() instanceof PlayerView targetPlayer) {
                            boolean inTheirMasterPhase = game.view().phase() == Phase.MASTER
                                    && targetPlayer.id().equals(game.view().activePlayerId());
                            if (inTheirMasterPhase) {
                                targetPlayer.set(Attributes.MASTER_ACTIONS, targetPlayer.masterActions() + 1);
                            } else {
                                int existing = targetPlayer.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN,
                                        0);
                                targetPlayer.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, existing + 1);
                            }
                        }
                    });
                    actionView.subject().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                            card.controller().reconcile();
                        }
                    });
                });
    }

    /**
     * Creates the provided game action definition for {@code Wider View}
     * (spend 1 transfer during Influence phase to draw 1 crypt card and remove an
     * uncontrolled
     * crypt card from the game).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewCycleCrypt() {
        return GameActionDefinitionBuilder.create(WIDER_VIEW_CYCLE_CRYPT)
                .name("Wider View: Cycle Crypt (1 Transfer)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.INFLUENCE), isActivePlayer(), hasTransfers(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !player.crypt().isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.UNCONTROLLED)
                        .selections(0, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class,
                                            null) == Region.UNCONTROLLED)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 1));
                    player.drawCryptCards(1);
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .map(game::getView)
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                            .ifPresent(card -> card.moveTo(Region.REMOVED));
                    player.reconcile();
                });
    }

    /**
     * Creates the provided game action definition for {@code Wider View}
     * (spend 4 transfers during Influence phase to burn this card and gain 2 pool).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewBurnForPool() {
        return GameActionDefinitionBuilder.create(WIDER_VIEW_BURN_FOR_POOL)
                .name("Wider View: Burn for 2 Pool (4 Transfers)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.INFLUENCE), isActivePlayer(), hasTransfers(4)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 4));
                    player.set(Attributes.POOL, player.pool() + 2);
                    actionView.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        player.reconcile();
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

    static boolean isControlledBy(View view, UUID playerId) {
        return view != null
                && playerId != null
                && view.optionalId(Attributes.CONTROLLER).map(playerId::equals).orElse(false);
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
        return huntingGroundGainBlood(targetVampireRequirement, 1);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Hunting Ground
     * unlock-phase action granting {@code bloodAmount} blood (capped at capacity)
     * to an eligible ready controlled vampire satisfying {@code targetVampireRequirement}
     * that has not yet gained blood from a hunting ground this turn.
     *
     * @param targetVampireRequirement additional requirement tested against the
     *                                 recipient vampire, or {@code null} to allow
     *                                 any ready controlled vampire
     * @param bloodAmount              amount of blood to gain (must be &gt;= 1)
     * @return configured in-play Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder huntingGroundGainBlood(
            BiPredicate<Game, View> targetVampireRequirement,
            int bloodAmount) {
        return GameActionDefinitionBuilder.create()
                .use()
                .description("Ready vampire gains " + bloodAmount + " blood")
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
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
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
                            || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                            || !isControlledBy(provider, actionView.controllerId())
                            || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.HUNTING_GROUND_USED, 1);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    int beforeBlood = target.optionalInteger(Attributes.BLOOD, 0);
                    gainBloodCapped(target, bloodAmount);
                    int gained = target.optionalInteger(Attributes.BLOOD, 0) - beforeBlood;
                    if (gained > 0) {
                        String targetName = target.optionalCard().map(Card::name).orElse("Vampire");
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                targetName + " gained " + gained + " blood");
                    }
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
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) < 3)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int current = provider.optionalInteger(Attributes.BLOOD, 0);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, actionView.controllerId())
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
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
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
                            || !isControlledBy(provider, actionView.controllerId())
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
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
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
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, actionView.controllerId())
                            || used >= limit) {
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

    static List<UUID> eligibleHuntingGroundTargets(
            Game game,
            PlayerView player,
            BiPredicate<Game, View> extraFilter) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(player, "player is null");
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(playerId, "playerId is null");
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalId(Attributes.CONTROLLER).map(id -> !playerId.equals(id)).orElse(false))
                .filter(v -> v.optionalCard()
                        .map(card -> card.isHuntingGround() && !"101404".equals(card.id()))
                        .orElse(false))
                .count();
    }

    /**
     * Creates a standard Master play {@link GameActionDefinitionBuilder} for a
     * location card
     * that puts the played card into play under the acting player's control,
     * checking card-aware
     * pool cost (e.g. {@code Therbold Realty}) and optional extra playability
     * requirements.
     *
     * @param poolCost    printed pool cost of the location (0 if free)
     * @param extraUsable optional additional playability predicate, may be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder locationPlay(int poolCost, BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(inPhase(Phase.MASTER));
        if (poolCost > 0) {
            builder.usable(canPayCardPool(poolCost));
        }
        if (extraUsable != null) {
            builder.usable(extraUsable);
        }
        return builder.evaluate((game, actionView) -> Optional.ofNullable(actionView.controller())
                .ifPresent(player -> putPlayedMasterInPlay(game, actionView, player)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a location that locks
     * during an
     * action to grant {@code +1} stealth to a matching acting vampire.
     *
     * @param actionId              unique provided game action ID
     * @param name                  human-readable action name
     * @param minionFilter          predicate matching eligible vampires
     * @param requireSameController {@code true} if the vampire must be controlled
     *                              by the location's controller
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder locationStealthUse(
            String actionId,
            String name,
            BiPredicate<Game, View> minionFilter,
            boolean requireSameController) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name + ": +1 Stealth")
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.STEALTH, 1, "+1 stealth from " + name))
                .assignable(allOf(isVampire(), minionFilter))
                .usable(allOf(isActingMinion(), canGainStealth()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && (!requireSameController || provider.controllerId().equals(subject.controllerId())))
                .evaluate(av -> av.provider().ifPresent(provider -> provider.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Parthenon}:
     * lock during your master phase to get {@code +1} master phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder parthenonExtraMaster() {
        return GameActionDefinitionBuilder.create(PARTHENON_EXTRA_MASTER)
                .name("The Parthenon: +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                    if (actionView.controller() instanceof PlayerView player) {
                        player.set(Attributes.MASTER_ACTIONS, player.masterActions() + 1);
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Slaughterhouse}:
     * lock to burn two cards from the top of your prey's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder slaughterhouseBurnLibrary() {
        return GameActionDefinitionBuilder.create(SLAUGHTERHOUSE_BURN_LIBRARY)
                .name("The Slaughterhouse: Burn 2 Cards from Prey's Library")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && player.prey() != null
                        && !player.prey().library().isEmpty())
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                    if (actionView.controller() instanceof PlayerView player) {
                        PlayerView prey = player.prey();
                        if (prey != null) {
                            List<CardView> lib = new ArrayList<>(prey.library());
                            int burnCount = Math.min(2, lib.size());
                            int nextAshIdx = prey.ashHeap().size();
                            for (int i = 0; i < burnCount; i++) {
                                CardView top = lib.get(i);
                                top.set(Attributes.INDEX, nextAshIdx++);
                                top.moveTo(Region.ASH_HEAP);
                            }
                            List<CardView> remaining = prey.library();
                            for (int i = 0; i < remaining.size(); i++) {
                                remaining.get(i).set(Attributes.INDEX, i);
                            }
                            prey.reconcile();
                        }
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Waste Management Operation}:
     * during your discard phase, lock to move a card from your ash heap to the
     * bottom of your library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasteManagementReturn() {
        return GameActionDefinitionBuilder.create(WASTE_MANAGEMENT_RETURN)
                .name("Waste Management Operation: Return Card to Bottom of Library")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.DISCARD),
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        (g, s) -> s instanceof PlayerView pv && !pv.ashHeap().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.ashHeap().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                        CardView card = game.getView(cardId, CardView.class);
                        int bottomIndex = player.library().size();
                        card.moveTo(Region.LIBRARY);
                        card.set(Attributes.INDEX, bottomIndex);
                        player.reconcile();
                        List<CardView> remainingAsh = player.ashHeap();
                        for (int i = 0; i < remainingAsh.size(); i++) {
                            remainingAsh.get(i).set(Attributes.INDEX, i);
                        }
                        player.reconcile();
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Dummy Corporation}:
     * burn this card if a minion is bleeding you to reduce the bleed amount by 2.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dummyCorporationReduceBleed() {
        return GameActionDefinitionBuilder.create(DUMMY_CORPORATION_REDUCE_BLEED)
                .name("Dummy Corporation: Burn to Reduce Bleed by 2")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Dummy Corporation"))
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(card -> {
                    card.moveTo(Region.ASH_HEAP);
                    game.reconcile();
                }));
    }

    /**
     * Creates the {@link CostModifier} for {@code Therbold Realty}:
     * locations cost the controller 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier therboldRealtyCostModifier() {
        return ctx -> {
            if (ctx == null
                    || ctx.game() == null
                    || ctx.card() == null
                    || !ctx.card().isLocation()
                    || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID playerId = ctx.payingPlayer().id();
            boolean controlsActiveTherbold = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && playerId.equals(v.controllerId())
                            && CARD_THERBOLD_REALTY.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!controlsActiveTherbold) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing {@code The Rack}:
     * chooses a ready vampire you control when played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(allOf(isReady(), isVampire()))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                        putPlayedMasterInPlay(game, actionView, player);
                        actionView.subject().ifPresent(p -> p.set(Attributes.TARGET_MINION, targetId));
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Rack}:
     * during its controller's unlock phase, the chosen vampire can gain 2 blood
     * once per turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackGainBlood() {
        return GameActionDefinitionBuilder.create(RACK_GAIN_BLOOD)
                .name("The Rack: Gain 2 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.isUsedThisTurn()
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return provider.optionalId(Attributes.TARGET_MINION)
                            .map(game::getView)
                            .filter(v -> isReady().test(game, v) && subject.id().equals(v.controllerId()))
                            .isPresent();
                })
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.markUsedThisTurn();
                    provider.optionalId(Attributes.TARGET_MINION)
                            .map(game::getView)
                            .ifPresent(v -> gainBloodCapped(v, 2));
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for stealing {@code The Rack}
     * as a
     * directed action, transferring control and binding the acting vampire as the
     * new target.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackSteal() {
        return GameActionDefinitionBuilder.create(RACK_STEAL)
                .name("Steal The Rack")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .map(game::getView)
                                .ifPresent(loc -> {
                                    PlayerView player = action.actingPlayer();
                                    transferPermanentControl(game, loc, player);
                                    loc.set(Attributes.TARGET_MINION, action.actingMinionId());
                                    loc.clearUsedThisTurn();
                                })))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId()));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Channel 10}:
     * lock to give a minion you control {@code +2} intercept (not usable during the
     * first action in a minion phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder channel10Intercept() {
        return GameActionDefinitionBuilder.create(CHANNEL_10_INTERCEPT)
                .name("Channel 10: +2 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Channel 10"))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId())
                        && game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) >= 2)
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Club Zombie}:
     * lock to give a vampire you control {@code +1} intercept for the current
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder clubZombieIntercept() {
        return GameActionDefinitionBuilder.create(CLUB_ZOMBIE_INTERCEPT)
                .name("Club Zombie: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Club Zombie"))
                .assignable(isVampire())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Club Zombie}:
     * if unlocked at the start of your turn, a ready vampire you control gains 1
     * blood during your unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder clubZombieGainBlood() {
        return GameActionDefinitionBuilder.create(CLUB_ZOMBIE_GAIN_BLOOD)
                .name("Club Zombie: Gain 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        controlsMinionMatching(allOf(isReady(), isVampire()))))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, (String) null);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Creepshow Casino}:
     * lock as a vampire you control announces an undirected action to give
     * {@code +1} stealth,
     * even if stealth is not yet needed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder creepshowCasinoStealth() {
        return GameActionDefinitionBuilder.create(CREEPSHOW_CASINO_STEALTH)
                .name("Creepshow Casino: +1 Stealth")
                .modifier(ActionEffectDefinition.modifier()
                        .evenIfNotNeeded()
                        .delta(Attributes.STEALTH, 1, "+1 stealth from Creepshow Casino"))
                .assignable(isVampire())
                .usable(allOf(isActingMinion(), not(isDirectedAction())))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Crematorium}:
     * lock during your unlock phase to burn a vampire in torpor with no blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder crematoriumBurnVampire() {
        return GameActionDefinitionBuilder.create(CREMATORIUM_BURN_VAMPIRE)
                .name("Crematorium: Burn Vampire in Torpor")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                                && inRegion(Region.TORPOR).test(game, v)
                                && v.optionalInteger(Attributes.BLOOD, 0) == 0))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().test(actionView.game(), v)
                                        && inRegion(Region.TORPOR).test(actionView.game(), v)
                                        && v.optionalInteger(Attributes.BLOOD, 0) == 0)
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    UUID victimId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View victim = game.getView(victimId);
                    game.views()
                            .filter(v -> victimId.equals(v.attachedToId().orElse(null)))
                            .toList()
                            .forEach(att -> att.moveTo(Region.ASH_HEAP));
                    victim.moveTo(Region.ASH_HEAP);
                    game.reconcile();
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ecoterrorists}:
     * lock during your influence phase to add 1 blood to a Gangrel in your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ecoterroristsAddBlood() {
        return GameActionDefinitionBuilder.create(ECOTERRORISTS_ADD_BLOOD)
                .name("Ecoterrorists: Put Blood on Uncontrolled Gangrel")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                                && hasClan("Gangrel").test(game, v)
                                && inRegion(Region.UNCONTROLLED).test(game, v)
                                && player.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isVampire().test(actionView.game(), v)
                                            && hasClan("Gangrel").test(actionView.game(), v)
                                            && inRegion(Region.UNCONTROLLED).test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock to give a minion you control {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgIntercept() {
        return GameActionDefinitionBuilder.create(KRCG_INTERCEPT)
                .name("KRCG News Radio: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from KRCG News Radio"))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock and burn 1 pool from KRCG's controller to give a minion controlled by
     * another Methuselah {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgInterceptOther() {
        return GameActionDefinitionBuilder.create(KRCG_INTERCEPT_OTHER)
                .name("KRCG News Radio: +1 Intercept (Burn 1 Pool)")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from KRCG News Radio"))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId())
                        && provider.controller() instanceof PlayerView owner
                        && owner.pool() >= 1)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    if (provider.controller() instanceof PlayerView owner) {
                        owner.set(Attributes.POOL, Math.max(0, owner.pool() - 1));
                    }
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Mausoleum, Venice}:
     * lock during the polling step of a political action to get {@code +1} vote,
     * with an additional {@code +1} vote if {@code Ventrue Headquarters} is not in
     * play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder mausoleumVeniceVotes() {
        return GameActionDefinitionBuilder.create(MAUSOLEUM_VENICE_VOTES)
                .name("The Mausoleum, Venice: Cast Votes")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        hasActiveReferendum(),
                        inReferendumState(ReferendumState.POLLING)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    boolean ventrueHqInPlay = game.views()
                            .anyMatch(v -> v.isInPlay()
                                    && !v.isContested()
                                    && CARD_VENTRUE_HEADQUARTERS
                                            .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    int votes = ventrueHqInPlay ? 1 : 2;
                    VoteSide side = VoteSide.valueOf(
                            actionView.mandatoryString(Attributes.VOTE_SIDE).toUpperCase());
                    game.view().currentReferendum().ifPresent(ref -> ref.castDirectVotes(
                            actionView.controller().id(), provider.id(), side, votes));
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code WMRH Talk Radio}:
     * lock to give a minion {@code +1} intercept; if that minion does not block the
     * action,
     * burn 1 pool from WMRH's controller after action resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wmrhIntercept() {
        return GameActionDefinitionBuilder.create(WMRH_INTERCEPT)
                .name("WMRH Talk Radio: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from WMRH Talk Radio")
                        .onResolution((game, action, effectView) -> {
                            boolean blockedByTarget = action.outcome().orElse(null) == ActionOutcome.BLOCKED
                                    && effectView.subjectId().equals(action.blockingMinionId());
                            if (!blockedByTarget) {
                                effectView.optionalId(Attributes.SOURCE_CARD)
                                        .map(game::getView)
                                        .ifPresent(wmrh -> {
                                            if (wmrh.controller() instanceof PlayerView owner) {
                                                owner.set(Attributes.POOL, Math.max(0, owner.pool() - 1));
                                            }
                                        });
                            }
                        }))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null)
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates the {@link CostModifier} for {@code Centralized Background Check}:
     * weapons cost an additional {@code 1} pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier centralizedBackgroundCheckCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.card().weaponDefinition().isEmpty()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean active = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && CARD_CENTRALIZED_BACKGROUND_CHECK
                                    .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return active ? CostModifier.CostDelta.pool(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Creates a reusable directed steal-location
     * {@link GameActionDefinitionBuilder}.
     *
     * @param actionId       unique provided game action ID
     * @param name           human-readable action name
     * @param actingFilter   predicate matching eligible acting minions
     * @param dynamicStealth optional dynamic stealth function, may be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder stealLocationAction(
            String actionId,
            String name,
            BiPredicate<Game, View> actingFilter,
            java.util.function.ToIntBiFunction<Game, ActionView> dynamicStealth) {
        ActionDefinition.Builder actionBuilder = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                        .or(() -> action.optionalId(Attributes.PROVIDER))
                        .map(game::getView)
                        .ifPresent(loc -> transferPermanentControl(game, loc, action.actingPlayer())));
        if (dynamicStealth != null) {
            actionBuilder.baseStealth(dynamicStealth);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(actionBuilder)
                .assignable(actingFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId()));
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for {@code The Line}:
     * lock to reduce the cost of an action card a vampire you control plays by
     * {@code 1} blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource theLineAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (!isEligibleForLine(context)) {
                    return 0;
                }
                return hasActiveUnlockedLocation(context.game(), context.payingPlayer().id(), CARD_THE_LINE) ? 1 : 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }
        };
    }

    private static boolean isCardBeingPlayed(View sourceCard) {
        return sourceCard != null && !sourceCard.isInPlay();
    }

    private static boolean isActionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        return type != null && List.of(type.split("/")).contains("Action");
    }

    private static boolean isEligibleForLine(CostModifier.CostContext context) {
        return context != null
                && context.game() != null
                && context.payingPlayer() != null
                && context.payingMinion() != null
                && isVampire().test(context.game(), context.payingMinion())
                && isCardBeingPlayed(context.sourceCardView())
                && isActionCard(context.card())
                && context.actionType() == GameActionType.ACTION;
    }

    private static boolean hasActiveUnlockedLocation(Game game, UUID playerId, String cardId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && !v.optionalBoolean(Attributes.LOCKED, false)
                && playerId.equals(v.controllerId())
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Line}'s
     * {@code PAY_COST} action:
     * lock to reduce the blood cost of an action card by {@code 1}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theLinePayBlood() {
        return GameActionDefinitionBuilder.create(THE_LINE_PAY_BLOOD)
                .name("The Line: Reduce Blood Cost by 1")
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id()
                                    .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                            .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                            .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                    .map(game::getView)
                                    .filter(minion -> isVampire().test(game, minion))
                                    .isPresent())
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .map(game::getView)
                            .filter(MasterLocationActions::isCardBeingPlayed)
                            .flatMap(View::optionalCard)
                            .filter(MasterLocationActions::isActionCard)
                            .isPresent();
                })
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    // TODO: Revisit when card cancellation integrates with PAY_COST — "this
                    // location is not locked if that card is canceled as it is played".
                    provider.set(Attributes.LOCKED, true);
                    CardCostCalculator.reduceRemainingCost(game, 1, 0);
                }));
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code The Shard, London}:
     * if you have the Edge, lock to reduce the cost of a card you play by {@code 2}
     * pool or blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource theShardAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return canUseShard(context) ? 2 : 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return canUseShard(context) ? 2 : 0;
            }

            private boolean canUseShard(CostModifier.CostContext context) {
                return context != null
                        && context.game() != null
                        && context.payingPlayer() != null
                        && isCardBeingPlayed(context.sourceCardView())
                        && controlsEdge().test(context.game(), context.payingPlayer())
                        && hasActiveUnlockedLocation(context.game(), context.payingPlayer().id(),
                                CARD_THE_SHARD_LONDON);
            }
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Shard, London}'s
     * {@code PAY_COST} pool reduction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theShardPayPool() {
        return theShardPayAction(THE_SHARD_PAY_POOL, "The Shard, London: Reduce Pool Cost by 2", false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Shard, London}'s
     * {@code PAY_COST} blood reduction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theShardPayBlood() {
        return theShardPayAction(THE_SHARD_PAY_BLOOD, "The Shard, London: Reduce Blood Cost by 2", true);
    }

    private static GameActionDefinitionBuilder theShardPayAction(String actionId, String name, boolean blood) {
        String remAttr = blood ? Attributes.BLOOD_COST_REMAINING : Attributes.POOL_COST_REMAINING;
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST), controlsEdge()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                                .filter(pay -> subject.id()
                                        .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                .filter(pay -> pay.optionalInteger(remAttr, 0) > 0)
                                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                .map(game::getView)
                                .filter(MasterLocationActions::isCardBeingPlayed)
                                .isPresent())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    CardCostCalculator.reduceRemainingCost(game, blood ? 2 : 0, blood ? 0 : 2);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing
     * {@code Storage Annex}:
     * puts a card from hand face down (in {@link Region#REMOVED}) attached to this
     * location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder storageAnnexPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> subject instanceof PlayerView pv && pv.hand().size() >= 2))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID selfId = actionView.subjectId().orElse(null);
                            return actionView.controller() instanceof PlayerView player
                                    ? player.hand().stream()
                                            .map(View::id)
                                            .filter(id -> !id.equals(selfId))
                                            .toList()
                                    : List.of();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                        putPlayedMasterInPlay(game, actionView, player);
                        actionView.subject().ifPresent(annex -> {
                            CardView stored = game.getView(targetId, CardView.class);
                            stored.moveTo(Region.REMOVED);
                            stored.set(Attributes.ATTACHED_TO, annex.id());
                            List<CardView> remaining = player.hand().stream()
                                    .filter(c -> !c.id().equals(targetId))
                                    .toList();
                            for (int i = 0; i < remaining.size(); i++) {
                                remaining.get(i).set(Attributes.INDEX, i);
                            }
                            player.reconcile();
                        });
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Storage Annex}:
     * during your master phase, exchange a card in your hand for the card on this
     * Storage Annex.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder storageAnnexExchange() {
        return GameActionDefinitionBuilder.create(STORAGE_ANNEX_EXCHANGE)
                .name("Storage Annex: Exchange Card with Hand")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> subject instanceof PlayerView pv && !pv.hand().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views()
                                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && provider.id().equals(v.attachedToId().orElse(null))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(annex -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID handCardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                        CardView fromHand = game.getView(handCardId, CardView.class);
                        int handIdx = fromHand.index();
                        game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && annex.id().equals(v.attachedToId().orElse(null)))
                                .findFirst()
                                .ifPresent(stored -> {
                                    stored.set(Attributes.ATTACHED_TO, (UUID) null);
                                    stored.moveTo(Region.HAND);
                                    stored.set(Attributes.INDEX, handIdx);
                                });
                        fromHand.moveTo(Region.REMOVED);
                        fromHand.set(Attributes.ATTACHED_TO, annex.id());
                        annex.markUsedThisTurn();
                        player.reconcile();
                    }
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your master phase to move 1 blood from the blood bank to this
     * card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarAddBlood() {
        return GameActionDefinitionBuilder.create(THREESTAR_ADD_BLOOD)
                .name("Threestar Cab Company: Add 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, provider.optionalInteger(Attributes.BLOOD, 0) + 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your unlock phase to move 1 blood from this card to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarToPool() {
        return GameActionDefinitionBuilder.create(THREESTAR_TO_POOL)
                .name("Threestar Cab Company: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, Math.max(0, provider.optionalInteger(Attributes.BLOOD, 0) - 1));
                    if (actionView.controller() instanceof PlayerView player) {
                        player.set(Attributes.POOL, player.pool() + 1);
                    }
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your unlock phase to move 1 blood from this card to a ready
     * vampire you control
     * (respecting the once-per-turn hunting ground limit).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarToVampire() {
        return GameActionDefinitionBuilder.create(THREESTAR_TO_VAMPIRE)
                .name("Threestar Cab Company: Move 1 Blood to Vampire")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && !eligibleHuntingGroundTargets(game, player, null).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                null))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.HUNTING_GROUND_USED, 1);
                    provider.set(Attributes.BLOOD, Math.max(0, provider.optionalInteger(Attributes.BLOOD, 0) - 1));
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                }));
    }

    private static boolean isBlackHandVampire(View view) {
        return view != null
                && CardRequirements.isBlackHand().test(view.game(), view);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Weeping Stone}:
     * during your unlock phase, a ready Black Hand vampire you control can gain 1
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder weepingStoneGainBlood() {
        return GameActionDefinitionBuilder.create(WEEPING_STONE_GAIN_BLOOD)
                .name("Weeping Stone: Gain 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views().anyMatch(v -> isReady().test(game, v)
                                && isVampire().test(game, v)
                                && isBlackHandVampire(v)
                                && subject.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && isBlackHandVampire(v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.markUsedThisTurn();
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Weeping Stone}:
     * any Banu Haqim can burn this card as a directed action that costs 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder weepingStoneBurn() {
        return GameActionDefinitionBuilder.create(WEEPING_STONE_BURN)
                .name("Burn Weeping Stone")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            PlayerView player = action.actingPlayer();
                            if (player.pool() >= 1) {
                                player.set(Attributes.POOL, player.pool() - 1);
                            }
                            action.optionalId(Attributes.SOURCE_CARD)
                                    .or(() -> action.optionalId(Attributes.PROVIDER))
                                    .map(game::getView)
                                    .ifPresent(stone -> {
                                        stone.moveTo(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        }))
                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Charisma}:
     * attach to a ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder charismaPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> game.views().anyMatch(v -> isVampire().and(isReady()).test(game, v))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().and(isReady()).test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> putPlayedMasterInPlay(
                        game,
                        actionView,
                        game.getView(actionView.mandatoryId(Attributes.TARGET_MINION))));
    }

    /**
     * Creates the passive {@link CostModifier} for {@code Charisma}:
     * recruit ally actions cost the attached vampire {@code -1} blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier charismaCostModifier() {
        return ctx -> {
            if (ctx == null
                    || ctx.game() == null
                    || ctx.actionType() != GameActionType.ACTION
                    || ctx.card() == null
                    || !"Ally".equals(ctx.card().get(Card.TYPE))
                    || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID minionId = ctx.payingMinion().id();
            boolean hasCharisma = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && minionId.equals(v.attachedToId().orElse(null))
                            && CARD_CHARISMA.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!hasCharisma) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Fragment of the Book of Nod}:
     * lock whenever (except during {@link GameWindow#CANCEL_WINDOW}) to draw 2
     * cards
     * and discard down to hand size afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fragmentDraw() {
        return GameActionDefinitionBuilder.create(FRAGMENT_DRAW)
                .name("Fragment of the Book of Nod: Draw 2 Cards")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> game != null && game.view().currentWindow() != GameWindow.CANCEL_WINDOW))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && !player.library().isEmpty())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    int toDraw = Math.min(2, player.library().size());
                    if (toDraw > 0) {
                        player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                        GameEventHandler.enqueueLibraryDraw(game, player.id(), toDraw);
                    }
                }));
    }

    static GameActionDefinition fragmentDiscardDown() {
        return GameActionDefinitionBuilder.create(FRAGMENT_DISCARD)
                .name("Discard Down to Hand Size")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> subject instanceof PlayerView player
                        && (player.optionalInteger(Attributes.HAND_SIZE).isPresent()
                                || player.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false))
                        && player.hand().size() > player.effectiveHandSize())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    CardView card = game.getView(cardId, CardView.class);
                    card.moveTo(Region.ASH_HEAP);
                    card.set(Attributes.INDEX, player.ashHeap().size());
                    List<CardView> remaining = player.hand().stream()
                            .filter(c -> !c.id().equals(cardId))
                            .toList();
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                    if (player.hand().size() <= player.effectiveHandSize()) {
                        player.set(Attributes.FRAGMENT_DISCARD_PENDING, (String) null);
                    }
                })
                .build();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Golconda: Inner Peace}:
     * choose a ready or torpor vampire with capacity {@code >= 8}; after the
     * standard
     * cancel window, their controller may burn 2 pool to cancel it, otherwise the
     * vampire
     * is removed from the game and their controller gains pool equal to its
     * capacity.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder golcondaPlay() {
        BiPredicate<Game, View> eligibleVampire = allOf(
                isVampire(),
                (g, v) -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return (r == Region.READY || r == Region.TORPOR)
                            && v.integerValue(Attributes.CAPACITY, 0).value() >= 8;
                });
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> game.views().anyMatch(v -> eligibleVampire.test(game, v))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> eligibleVampire.test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (!(target.controller() instanceof PlayerView targetCtrl)) {
                        return;
                    }
                    if (targetCtrl.pool() >= 2) {
                        game.view().set(Attributes.PENDING_GOLCONDA_TARGET, target.id());
                        game.view().set(Attributes.PENDING_GOLCONDA_CONTROLLER, targetCtrl.id());
                        actionView.provider().ifPresent(card ->
                                game.view().set(Attributes.PENDING_GOLCONDA_CARD_ID, card.id()));
                        game.view().set(Attributes.PENDING_GOLCONDA_PLAYER, actionView.controllerId());
                    } else {
                        resolveGolcondaRemoval(game, target, targetCtrl);
                    }
                });
    }

    static GameActionDefinition golcondaCancelPrompt() {
        return GameActionDefinitionBuilder.create(GOLCONDA_CANCEL_PROMPT)
                .name("Golconda: Inner Peace — Burn 2 Pool to Cancel")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> game != null
                        && game.view().optionalId(Attributes.PENDING_GOLCONDA_TARGET)
                                .map(id -> subject != null && id.equals(subject.id()))
                                .orElse(false))
                .argument(OptionChoiceArgument
                        .builder(Attributes.GOLCONDA_CANCEL_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("CANCEL", "Burn 2 pool to cancel"),
                                new ArgumentPromptSpec.OptionItem("ALLOW", "Allow")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.GOLCONDA_CANCEL_CHOICE);
                    if (!(actionView.controller() instanceof PlayerView targetCtrl)) {
                        return;
                    }
                    UUID golcondaCardId = game.view().optionalId(Attributes.PENDING_GOLCONDA_CARD_ID).orElse(null);
                    UUID golcondaPlayerId = game.view().optionalId(Attributes.PENDING_GOLCONDA_PLAYER).orElse(null);
                    game.view().set(Attributes.PENDING_GOLCONDA_CARD_ID, (UUID) null);
                    game.view().set(Attributes.PENDING_GOLCONDA_PLAYER, (UUID) null);
                    if ("CANCEL".equals(choice) && targetCtrl.pool() >= 2) {
                        payPool(game, targetCtrl, 2);
                        if (golcondaCardId != null && game.hasView(golcondaCardId)) {
                            View golcondaCard = game.getView(golcondaCardId);
                            String cardName = golcondaCard.optionalCard().map(Card::name).orElse(null);
                            UUID ownerId = golcondaCard.ownerId();
                            if (cardName != null && ownerId != null
                                    && (golcondaPlayerId == null || golcondaPlayerId.equals(ownerId))) {
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isAnyContested()
                                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v))
                                        .filter(v -> ownerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> v.optionalString(Attributes.RECYCLE_CANCELLED_CARD_NAME)
                                                .map(n -> n.equalsIgnoreCase(cardName))
                                                .orElse(false))
                                        .forEach(v -> v.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, golcondaCardId));
                            }
                        }
                        return;
                    }
                    actionView.subject().ifPresent(target -> resolveGolcondaRemoval(game, target, targetCtrl));
                })
                .build();
    }

    private static void resolveGolcondaRemoval(Game game, View target, PlayerView targetCtrl) {
        int capacity = target.integerValue(Attributes.CAPACITY, 0).value();
        game.queue().pushFirst(Events.changeMinionRegion(target.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
        targetCtrl.set(Attributes.POOL, targetCtrl.pool() + capacity);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Grooming the Protégé}:
     * move {@code 0} to {@code 3} blood from a ready vampire you control to a
     * younger
     * vampire of the same clan in your uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder groomingTheProtegePlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> subject instanceof PlayerView player
                                && !eligibleGroomingDonors(game, player).isEmpty()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> eligibleGroomingDonors(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class)))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            Optional<UUID> donorId = actionView.optionalId(Attributes.TARGET_MINION);
                            if (donorId.isEmpty() || !(actionView.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            View donor = actionView.game().getView(donorId.get());
                            return eligibleGroomingTargets(actionView.game(), player, donor);
                        })
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 0)
                        .max(actionView -> actionView.optionalId(Attributes.TARGET_MINION)
                                .map(id -> actionView.game().getView(id))
                                .map(donor -> Math.min(3, donor.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(0))
                        .unit("blood")
                        .build())
                .evaluate((game, actionView) -> {
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0) {
                        return;
                    }
                    View donor = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    int available = donor.optionalInteger(Attributes.BLOOD, 0);
                    int moved = Math.min(amount, available);
                    if (moved > 0) {
                        donor.set(Attributes.BLOOD, available - moved);
                        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                    }
                });
    }

    private static List<UUID> eligibleGroomingDonors(Game game, PlayerView player) {
        return game.views()
                .filter(v -> player.id().equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isVampire().test(game, v))
                .filter(donor -> !eligibleGroomingTargets(game, player, donor).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleGroomingTargets(Game game, PlayerView player, View donor) {
        String donorClan = donor.optionalCard().map(c -> c.get(Card.CLAN)).orElse(null);
        int donorCap = donor.integerValue(Attributes.CAPACITY, 0).value();
        if (donorClan == null) {
            return List.of();
        }
        return player.uncontrolled().stream()
                .filter(v -> isVampire().test(game, v))
                .filter(v -> donorClan.equals(v.optionalCard().map(c -> c.get(Card.CLAN)).orElse(null)))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < donorCap)
                .map(View::id)
                .toList();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Tension in the Ranks}:
     * any Methuselah can use a master phase action and discard two master cards to
     * burn this card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tensionInTheRanksBurn() {
        return GameActionDefinitionBuilder.create(TENSION_IN_THE_RANKS_BURN)
                .name("Burn Tension in the Ranks")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> subject instanceof PlayerView player
                                && player.masterActions() >= 1
                                && player.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Master".equals(card.get(Card.TYPE)))
                                                .orElse(false))
                                        .count() >= 2))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(2, 2)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Master".equals(card.get(Card.TYPE)))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    String raw = actionView.mandatoryString(Attributes.TARGET_CARD);
                    List<UUID> chosenIds = java.util.Arrays.stream(raw.split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(UUID::fromString)
                            .toList();
                    if (chosenIds.size() != 2 || player.masterActions() < 1) {
                        return;
                    }
                    player.set(Attributes.MASTER_ACTIONS, player.masterActions() - 1);
                    int ashIdx = player.ashHeap().size();
                    for (UUID cardId : chosenIds) {
                        CardView card = game.getView(cardId, CardView.class);
                        card.moveTo(Region.ASH_HEAP);
                        card.set(Attributes.INDEX, ashIdx++);
                    }
                    List<CardView> remaining = player.hand().stream()
                            .filter(c -> !chosenIds.contains(c.id()))
                            .toList();
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                    actionView.provider().ifPresent(
                            tension -> game.queue().pushFirst(Events.burnPermanent(tension.id(), Region.ASH_HEAP)));
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Family Gathering}:
     * reveal the top card of your crypt; if it is a Hecata, draw it to your
     * uncontrolled
     * region and add 1 blood to it, otherwise move it to the bottom of your crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder familyGatheringPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        controlsMinionMatching(allOf(isReady(), hasClan("Hecata"))),
                        (game, subject) -> subject instanceof PlayerView player && !player.crypt().isEmpty()))
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.crypt().isEmpty()) {
                        return;
                    }
                    List<CardView> crypt = List.copyOf(player.crypt());
                    CardView top = crypt.getFirst();
                    if (hasClan("Hecata").test(game, top)) {
                        top.moveTo(Region.UNCONTROLLED);
                        top.set(Attributes.BLOOD, 1);
                        for (int i = 1; i < crypt.size(); i++) {
                            crypt.get(i).set(Attributes.INDEX, i - 1);
                        }
                    } else {
                        for (int i = 1; i < crypt.size(); i++) {
                            crypt.get(i).set(Attributes.INDEX, i - 1);
                        }
                        top.set(Attributes.INDEX, crypt.size() - 1);
                    }
                    player.reconcile();
                });
    }

    /**
     * Applies {@code Forward Momentum} after an action resolves:
     * updates counters on successful vs. unsuccessful bleeds by Path of Cathari
     * vampires,
     * and records the acting Path of Cathari vampire as eligible to unlock for 2
     * counters.
     *
     * @param game    current game instance
     * @param action  resolved action view
     * @param outcome final outcome of the action
     */
    public static void applyPostActionForwardMomentum(Game game, ActionView action, ActionOutcome outcome) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        game.views()
                .filter(v -> v.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET).isPresent())
                .toList()
                .forEach(v -> v.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, (UUID) null));

        View actor = action.actingMinion();
        if (actor == null || !isVampire().test(game, actor) || !CardRequirements.hasPath("Cathari").test(game, actor)) {
            return;
        }
        UUID controllerId = actor.controllerId();
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && CARD_FORWARD_MOMENTUM.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(fm -> {
                    if (action.definition().actionKind() == ActionKind.BLEED) {
                        boolean successfulBleed = outcome == ActionOutcome.SUCCESSFUL
                                && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0;
                        int counters = fm.optionalInteger(Attributes.COUNTERS, 0);
                        int updated = successfulBleed ? counters + 1 : Math.max(0, counters - 1);
                        fm.set(Attributes.COUNTERS, updated > 0 ? String.valueOf(updated) : null);
                    }
                    if (actor.isInPlay() && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        fm.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, actor.id());
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Forward Momentum}:
     * burn 2 counters from this card to unlock the Path of Cathari vampire who just
     * performed an action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder forwardMomentumUnlock() {
        return GameActionDefinitionBuilder.create(FORWARD_MOMENTUM_UNLOCK)
                .name("Forward Momentum: Burn 2 Counters to Unlock")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), inWindow(GameWindow.MINION_PHASE_ACTION),
                        isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 2
                        && provider.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET)
                                .map(game::getView)
                                .filter(v -> v.isInPlay()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && subject.id().equals(v.controllerId()))
                                .isPresent())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters < 2) {
                        return;
                    }
                    provider.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET)
                            .map(game::getView)
                            .ifPresent(v -> {
                                int remaining = counters - 2;
                                provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                                v.set(Attributes.LOCKED, false);
                                provider.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, (UUID) null);
                            });
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Oxford University, England}:
     * lock and burn {@code X} pool during the polling step of a political action to
     * get {@code +2X} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder oxfordUniversityVotes() {
        return GameActionDefinitionBuilder.create(OXFORD_UNIVERSITY_VOTES)
                .name("Oxford University, England: Burn X Pool for +2X Votes")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.REFERENDUM_POLLING),
                        (game, subject) -> game != null
                                && game.view().currentReferendum().isPresent()
                                && subject instanceof PlayerView player
                                && player.pool() >= 1))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 1)
                        .max(actionView -> actionView.controller() instanceof PlayerView player
                                ? Math.max(1, player.pool())
                                : 1)
                        .unit("pool")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || player.pool() < amount) {
                        return;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, player, amount);
                    refOpt.get().addPlayerBonusVotes(player.id(), 2 * amount);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}:
     * during your master phase, move 1 counter from your pool and add 1 counter
     * from the blood bank.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCacheAddCounters() {
        return GameActionDefinitionBuilder.create(RAVNOS_CACHE_ADD_COUNTERS)
                .name("Ravnos Cache: Add 2 Counters (1 Pool)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.pool() < 1) {
                        return;
                    }
                    payPool(game, player, 1);
                    provider.set(Attributes.COUNTERS, provider.optionalInteger(Attributes.COUNTERS, 0) + 2);
                    provider.markUsedThisTurn();
                }));
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code Ravnos Cache}:
     * minions you control can lock this location to use its counters to pay some or
     * all
     * of the blood or pool cost of equipment they equip.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource ravnosCacheAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return availableCounters(context);
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return availableCounters(context);
            }

            private int availableCounters(CostModifier.CostContext context) {
                if (!isEligibleForRavnosCache(context)) {
                    return 0;
                }
                return context.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isContested()
                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                && context.payingPlayer().id().equals(v.controllerId())
                                && CARD_RAVNOS_CACHE.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                        .sum();
            }
        };
    }

    private static boolean isEligibleForRavnosCache(CostModifier.CostContext context) {
        return context != null
                && context.game() != null
                && context.payingPlayer() != null
                && isCardBeingPlayed(context.sourceCardView())
                && context.card() != null
                && "Equipment".equals(context.card().get(Card.TYPE))
                && context.actionType() == GameActionType.ACTION;
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}'s
     * {@code PAY_COST} pool payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCachePayPool() {
        return ravnosCachePayAction(RAVNOS_CACHE_PAY_POOL, "Ravnos Cache: Pay Equipment Pool Cost", false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}'s
     * {@code PAY_COST} blood payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCachePayBlood() {
        return ravnosCachePayAction(RAVNOS_CACHE_PAY_BLOOD, "Ravnos Cache: Pay Equipment Blood Cost", true);
    }

    private static GameActionDefinitionBuilder ravnosCachePayAction(String actionId, String name, boolean blood) {
        String remAttr = blood ? Attributes.BLOOD_COST_REMAINING : Attributes.POOL_COST_REMAINING;
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                                .filter(pay -> subject.id()
                                        .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                .filter(pay -> pay.optionalInteger(remAttr, 0) > 0)
                                .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                .map(game::getView)
                                .filter(MasterLocationActions::isCardBeingPlayed)
                                .flatMap(View::optionalCard)
                                .filter(c -> "Equipment".equals(c.get(Card.TYPE)))
                                .isPresent())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 1)
                        .max(actionView -> {
                            int counters = actionView.provider()
                                    .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                    .orElse(0);
                            int rem = CardCostCalculator.findActivePayCostView(actionView.game())
                                    .map(pay -> pay.optionalInteger(remAttr, 0))
                                    .orElse(0);
                            return Math.max(1, Math.min(counters, rem));
                        })
                        .unit("counters")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    int remaining = counters - amount;
                    provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                    CardCostCalculator.reduceRemainingCost(game, blood ? amount : 0, blood ? 0 : amount);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing
     * {@code Ravnos Carnival}:
     * comes into play with 1 counter for each Ravnos you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCarnivalPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        canPayPool(1),
                        controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, player);
                    int ravnosCount = (int) game.views()
                            .filter(v -> v.isInPlay()
                                    && player.id().equals(v.controllerId())
                                    && isVampire().and(hasClan("Ravnos")).test(game, v))
                            .count();
                    if (ravnosCount > 0) {
                        actionView.subject().ifPresent(card -> card.set(Attributes.COUNTERS, ravnosCount));
                    }
                });
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code Ravnos Carnival}:
     * Ravnos you control can use its counters to pay some or all of the blood cost
     * of action cards they play.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource ravnosCarnivalAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (context == null
                        || context.game() == null
                        || context.payingPlayer() == null
                        || context.payingMinion() == null
                        || !hasClan("Ravnos").test(context.game(), context.payingMinion())
                        || !isCardBeingPlayed(context.sourceCardView())
                        || !isActionCard(context.card())
                        || context.actionType() != GameActionType.ACTION) {
                    return 0;
                }
                return context.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isContested()
                                && context.payingPlayer().id().equals(v.controllerId())
                                && CARD_RAVNOS_CARNIVAL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                        .sum();
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Carnival}'s
     * {@code PAY_COST} blood payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCarnivalPayBlood() {
        return GameActionDefinitionBuilder.create(RAVNOS_CARNIVAL_PAY_BLOOD)
                .name("Ravnos Carnival: Pay Action Blood Cost")
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                                .filter(pay -> subject.id()
                                        .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                                .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                                .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                        .map(game::getView)
                                        .filter(minion -> hasClan("Ravnos").test(game, minion))
                                        .isPresent())
                                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                .map(game::getView)
                                .filter(MasterLocationActions::isCardBeingPlayed)
                                .flatMap(View::optionalCard)
                                .filter(MasterLocationActions::isActionCard)
                                .isPresent())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 1)
                        .max(actionView -> {
                            int counters = actionView.provider()
                                    .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                    .orElse(0);
                            int rem = CardCostCalculator.findActivePayCostView(actionView.game())
                                    .map(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0))
                                    .orElse(0);
                            return Math.max(1, Math.min(counters, rem));
                        })
                        .unit("counters")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters) {
                        return;
                    }
                    // Keep "0" on Ravnos Carnival so GameEventHandler.handleCheckGameState
                    // auto-burns it
                    provider.set(Attributes.COUNTERS, counters - amount);
                    CardCostCalculator.reduceRemainingCost(game, amount, 0);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Rumor Mill, Tabloid Newspaper}:
     * lock during an action to choose a vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rumorMillChoose() {
        return GameActionDefinitionBuilder.create(RUMOR_MILL_CHOOSE)
                .name("The Rumor Mill: Choose Vampire")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> game != null
                                && game.view().currentAction().isPresent()
                                && game.views().anyMatch(v -> isVampire().and(isReady()).test(game, v))))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().and(isReady()).test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    provider.set(Attributes.LOCKED, true);
                    game.view().mandatoryCurrentAction().set(Attributes.RUMOR_MILL_VAMPIRE, targetId);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Rumor Mill, Tabloid Newspaper}:
     * the chosen vampire can burn 1 blood to get {@code +1} intercept during that
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rumorMillIntercept() {
        return GameActionDefinitionBuilder.create(RUMOR_MILL_INTERCEPT)
                .name("The Rumor Mill: Burn 1 Blood for +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from The Rumor Mill, Tabloid Newspaper"))
                .assignable(isVampire())
                .usable(allOf(
                        isBlockingMinion(),
                        canGainIntercept(),
                        (game, subject) -> subject != null
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentAction()
                                        .flatMap(a -> a.optionalId(Attributes.RUMOR_MILL_VAMPIRE))
                                        .map(id -> id.equals(subject.id()))
                                        .orElse(false)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null)
                .evaluate((game, actionView) -> {
                    actionView.subject().ifPresent(
                            v -> v.set(Attributes.BLOOD, Math.max(0, v.optionalInteger(Attributes.BLOOD, 0) - 1)));
                    game.view().mandatoryCurrentAction().set(Attributes.RUMOR_MILL_VAMPIRE, (UUID) null);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Wasserschloss Anif, Austria}:
     * during your master phase, a Tremere you control can move 1 blood to this
     * card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasserschlossAddBlood() {
        return GameActionDefinitionBuilder.create(WASSERSCHLOSS_ADD_BLOOD)
                .name("Wasserschloss Anif: Move 1 Blood from Tremere")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.isUsedThisTurn()
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> isReady().and(isVampire()).and(hasClan("Tremere")).test(game, v)
                                && player.id().equals(v.controllerId())
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> pid.equals(v.controllerId())
                                            && isReady().and(isVampire()).and(hasClan("Tremere"))
                                                    .test(actionView.game(), v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    View tremere = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    int blood = tremere.optionalInteger(Attributes.BLOOD, 0);
                    if (blood < 1) {
                        return;
                    }
                    tremere.set(Attributes.BLOOD, blood - 1);
                    provider.set(Attributes.COUNTERS, provider.optionalInteger(Attributes.COUNTERS, 0) + 1);
                    provider.markUsedThisTurn();
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Wasserschloss Anif, Austria}:
     * lock during your influence phase to move all counters to a Tremere in your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasserschlossToUncontrolled() {
        return GameActionDefinitionBuilder.create(WASSERSCHLOSS_TO_UNCONTROLLED)
                .name("Wasserschloss Anif: Move Counters to Uncontrolled Tremere")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && player.uncontrolled().stream()
                                .anyMatch(v -> isVampire().and(hasClan("Tremere")).test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.uncontrolled().stream()
                                        .filter(v -> isVampire().and(hasClan("Tremere")).test(actionView.game(), v))
                                        .map(View::id)
                                        .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters <= 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.COUNTERS, (String) null);
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + counters);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Wasserschloss Anif, Austria}:
     * any minion can burn this card as a directed action; Malkavians get {@code +1}
     * stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasserschlossBurn() {
        return GameActionDefinitionBuilder.create(WASSERSCHLOSS_BURN)
                .name("Burn Wasserschloss Anif, Austria")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth((g, a) -> hasClan("Malkavian").test(g, a.actingMinion()) ? 1 : 0)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .map(game::getView)
                                .ifPresent(loc -> {
                                    loc.moveTo(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * during your master phase, lock to move 1 blood from a vampire with Oblivion
     * you control to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichToPool() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_TO_POOL)
                .name("Powerbase: Munich: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> v.isInPlay()
                                && player.id().equals(v.controllerId())
                                && isVampire().and(CardRequirements.hasDiscipline("obl")).test(game, v)
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> v.isInPlay()
                                            && pid.equals(v.controllerId())
                                            && isVampire().and(CardRequirements.hasDiscipline("obl"))
                                                    .test(actionView.game(), v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    View vampire = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
                    if (blood < 1) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    vampire.set(Attributes.BLOOD, blood - 1);
                    player.set(Attributes.POOL, player.pool() + 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * during your master phase, lock to move 1 blood from your pool to a ready
     * vampire with Oblivion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichToVampire() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_TO_VAMPIRE)
                .name("Powerbase: Munich: Move 1 Pool to Vampire")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(
                                v -> isReady().and(isVampire()).and(CardRequirements.hasDiscipline("obl")).test(game, v)
                                        && player.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> pid.equals(v.controllerId())
                                            && isReady().and(isVampire()).and(CardRequirements.hasDiscipline("obl"))
                                                    .test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.pool() < 1) {
                        return;
                    }
                    View vampire = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, player, 1);
                    gainBloodCapped(vampire, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * Independent vampires can burn this location as a directed action that costs 1
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichBurn() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_BURN)
                .name("Burn Powerbase: Munich")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .burnsLocation()
                        .variableBloodCost((g, a) -> 1)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .map(game::getView)
                                .ifPresent(loc -> {
                                    loc.moveTo(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(allOf(isVampire(), hasSect(Sect.INDEPENDENT)))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Cursed Abattoir}:
     * during a bleed action, burn 1 counter to give a zombie ally you control
     * {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder cursedAbattoirBleed() {
        return GameActionDefinitionBuilder.create(CURSED_ABATTOIR_BLEED)
                .name("Cursed Abattoir: +1 Bleed")
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Cursed Abattoir"))
                .assignable(allOf(
                        isAlly(),
                        (game, subject) -> subject != null && subject.optionalCard()
                                .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                .orElse(false)))
                .usable(allOf(
                        isActingMinion(),
                        (game, subject) -> game != null && game.view().currentAction()
                                .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                .orElse(false)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters < 1) {
                        return;
                    }
                    int remaining = counters - 1;
                    provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Fleshforge Chamber}:
     * during your master phase, put a ghoul (ally or retainer) from your hand on
     * this location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fleshforgeStore() {
        return GameActionDefinitionBuilder.create(FLESHFORGE_STORE)
                .name("Fleshforge Chamber: Store Ghoul from Hand")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> subject instanceof PlayerView player
                                && !eligibleFleshforgeCards(player).isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? eligibleFleshforgeCards(player)
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(chamber -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    CardView stored = game.getView(targetId, CardView.class);
                    stored.moveTo(Region.REMOVED);
                    stored.set(Attributes.ATTACHED_TO, chamber.id());
                    List<CardView> remaining = player.hand().stream()
                            .filter(c -> !c.id().equals(targetId))
                            .toList();
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                }));
    }

    private static List<UUID> eligibleFleshforgeCards(PlayerView player) {
        return player.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Ghoul".equalsIgnoreCase(card.get(Card.SUBTYPE))
                                && ("Ally".equals(card.get(Card.TYPE)) || "Retainer".equals(card.get(Card.TYPE))))
                        .orElse(false))
                .map(View::id)
                .toList();
    }
}
