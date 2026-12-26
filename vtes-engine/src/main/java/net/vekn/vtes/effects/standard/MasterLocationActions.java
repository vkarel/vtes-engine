package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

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
                        currentActionByOtherPlayer(),
                        // [RTR 20001020]: Can only cancel master cards played from hand in the normal fashion.
                        (game, subject) -> game.view().currentGameAction()
                                .map(ga -> ga.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()
                                        || ga.provider().map(p -> !p.isInPlay()).orElse(false))
                                .orElse(false)))
                .evaluate((game, actionView) -> {
                    actionView.cancelParent();
                    StandardGameActions.discardPlayedMasterCard(game, actionView);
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
                .filter(v -> v.isInPlay() && !v.isAnyContested())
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
                .filter(v -> v.isInPlay() && !v.isAnyContested())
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
                        CardRequirements.existsViewMatching(allOf(isVampire(), isReady(),
                                (g, v) -> !v.isAnyContested()))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire to gain 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v) && !v.isAnyContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (game.hasView(targetId)) {
                        View target = game.getView(targetId);
                        if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !target.isAnyContested()
                                && isVampire().test(game, target)) {
                            gainBloodCapped(target, 1);
                        }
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
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(), (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && player.masterActions() >= 1
                        && player.pool() < 3)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(card -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!card.isInPlay() || card.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, card)
                            || !isControlledBy(card, player.id())
                            || player.masterActions() < 1 || player.pool() >= 3) {
                        return;
                    }
                    player.set(Attributes.MASTER_ACTIONS, Math.max(0, player.masterActions() - 1));
                    player.set(Attributes.POOL, player.pool() + 4);
                    StandardGameActions.burnPermanentToAshHeap(game, card);
                }));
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
                (g, v) -> !v.isAnyContested(),
                not(isTitled()),
                not(hasSect(Sect.ANARCH)));
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(validTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready non-titled, non-Anarch vampire you control")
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
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View target = game.hasView(targetId) ? game.getView(targetId) : null;
                    if (target == null
                            || !actionView.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !validTarget.test(game, target)) {
                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, target);
                    target.set(Attributes.SECT, Sect.ANARCH);
                    actionView.provider().or(actionView::subject)
                            .ifPresent(card -> card.set(Attributes.OPTION, Sect.ANARCH.name()));
                    game.reconcile();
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
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && hasOpportunityForPlayerUse(game, subject)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && controlsMinionMatching(allOf(isVampire(), isReady(),
                        (g, v) -> !v.isAnyContested())).test(game, player))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to gain 2 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                            && !v.isAnyContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(coven -> {
                    if (!coven.isInPlay() || coven.isAnyContested()
                            || coven.optionalBoolean(Attributes.LOCKED, false)
                            || !isControlledBy(coven, actionView.controllerId())) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!isVampire().test(game, target) || !isReady().test(game, target)
                            || target.isAnyContested()
                            || !actionView.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
                        return;
                    }
                    coven.set(Attributes.LOCKED, true);
                    gainBloodCapped(target, 2);
                }));
    }

    private static boolean hasOpportunityForPlayerUse(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        GameView gv = game.view();
        if (gv.currentCombat().isPresent()) {
            CombatView combat = gv.currentCombat().get();
            return combat.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentReferendum().isPresent()) {
            ReferendumView ref = gv.currentReferendum().get();
            return ref.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentAction().isPresent()) {
            ActionView act = gv.currentAction().get();
            return act.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        return gv.optionalId(Attributes.ACTIVE_PLAYER).map(player.id()::equals).orElse(true);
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
                .usable(canPayCardPool(1))
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        CardRequirements.existsViewMatching(
                                allOf(isVampire(),
                                        CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)),
                                        (g, v) -> !v.isAnyContested()))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire to receive Vessel")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Blood Doll to burn (optional)")
                        .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                        .regions(Region.IN_PLAY)
                        .selections(0, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> CARD_BLOOD_DOLL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!target.isInPlay() || target.isAnyContested() || !isVampire().test(game, target)) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, target);
                    // [ANK 20210309-3]: The attached vampire's controller controls Vessel's unlock-phase ability.
                    UUID hostCtrlId = target.controllerId();
                    actionView.provider().ifPresent(vessel -> {
                        if (!hostCtrlId.equals(vessel.controllerId())) {
                            vessel.set(Attributes.CONTROLLER, hostCtrlId);
                            game.view().player(hostCtrlId).reconcile();
                            actionView.controller().reconcile();
                        }
                    });
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                            .filter(v -> CARD_BLOOD_DOLL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .ifPresent(doll -> burnPermanentToAshHeap(game, doll));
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
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && subject.isInPlay()
                        && !subject.isAnyContested()
                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()) {
                        return;
                    }
                    actionView.subject().ifPresent(host -> {
                        if (!host.isInPlay()
                                || host.isAnyContested()
                                || !provider.attachedToId().map(host.id()::equals).orElse(false)
                                || host.optionalInteger(Attributes.BLOOD, 0) < 1) {
                            return;
                        }
                        provider.markUsedThisTurn();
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
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && subject.isInPlay()
                        && !subject.isAnyContested()
                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                        && subject.controller() instanceof PlayerView ctrl
                        && ctrl.pool() >= 1
                        && subject.optionalInteger(Attributes.BLOOD, 0) < subject
                        .integerValue(Attributes.CAPACITY, 0).value())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()) {
                        return;
                    }
                    actionView.subject().ifPresent(host -> {
                        if (!host.isInPlay()
                                || host.isAnyContested()
                                || !provider.attachedToId().map(host.id()::equals).orElse(false)
                                || !(host.controller() instanceof PlayerView ctrl)
                                || ctrl.pool() < 1
                                || host.optionalInteger(Attributes.BLOOD, 0) >= host
                                .integerValue(Attributes.CAPACITY, 0).value()) {
                            return;
                        }
                        provider.markUsedThisTurn();
                        payPool(game, ctrl, 1);
                        gainBloodCapped(host, 1);
                        GameEventHandler.enqueueCheckGameState(game);
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "-1 pool, +1 blood");
                    });
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Villein}
     * (Trifle Master placed on a controlled vampire to move 2 to 5 blood to pool,
     * costing +1 pool per existing {@code Villein} on that vampire via
     * {@link net.vekn.vtes.effects.CardCostCalculator} and surcharging future
     * {@code Minion Tap}s player-wide).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder villeinMaster() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> game != null
                        && game.view().phase() == Phase.MASTER
                        && subject instanceof PlayerView player
                        && game.views().anyMatch(
                        v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && !v.isAnyContested()
                                && CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game, v)
                                && canPayBlood(1).test(game, v)
                                && canAffordVilleinTarget(game, player, provider, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire you control to receive Villein")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            UUID controllerId = player.id();
                            View provider = actionView.provider().orElse(null);
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game,
                                            v))
                                    .filter(v -> canPayBlood(1).test(game, v))
                                    .filter(v -> canAffordVilleinTarget(game, player, provider, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much blood to move from the vampire to your pool")
                        .min(actionView -> {
                            int blood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .filter(actionView.game()::hasView)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(2, blood);
                        })
                        .max(actionView -> {
                            int blood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .filter(actionView.game()::hasView)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(5, blood);
                        })
                        .unit("blood")
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!target.isInPlay()
                            || target.isAnyContested()
                            || !isVampire().test(game, target)
                            || !player.id().equals(target.controllerId())) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    // Per [LSJ 20100216] [ANK 20180512-2]: take up to the announced amount (capped by current blood).
                    // Pool surcharge (+1 per attached Villein + Secure Haven) is paid via CardCostCalculator
                    // immediately before evaluate() with no oust check in between ([LSJ 20020620]).
                    int requested = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    int moved = Math.min(Math.min(5, Math.max(0, requested)),
                            target.optionalInteger(Attributes.BLOOD, 0));
                    if (moved > 0) {
                        payBlood(target, moved);
                        player.set(Attributes.POOL, player.pool() + moved);
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "moved " + moved + " blood to pool");
                    }
                    putPlayedMasterInPlay(game, actionView, target);
                });
    }

    private static boolean canAffordVilleinTarget(Game game, PlayerView player, View provider, View target) {
        Card card = provider != null
                ? provider.optionalCard().orElse(null)
                : (game.cards() != null ? game.cards().byId(CARD_VILLEIN) : null);
        boolean hasSecureHaven = target.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101711".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        int attachedVilleins = (int) target.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && CARD_VILLEIN.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        int surcharge = (hasSecureHaven ? 1 : 0) + attachedVilleins;
        net.vekn.vtes.effects.CostModifier.CostContext ctx = new net.vekn.vtes.effects.CostModifier.CostContext(
                game, card, provider, GameActionType.MASTER, null, player, null,
                0, 0, 0, surcharge, 0, 0);
        return net.vekn.vtes.effects.CardCostCalculator.canPayEffectiveCost(ctx);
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
                .masterOutOfTurnPlayableOnOwnTurn()
                .delayedReplacementUntil(Phase.UNLOCK)
                .assignable(isPlayer())
                .usable(allOf(
                        inWindow(GameWindow.CANCEL_WINDOW),
                        currentActionType(GameActionType.MASTER),
                        (game, subject) -> {
                            if (game == null || !(subject instanceof PlayerView self)) {
                                return false;
                            }
                            GameActionView parent = game.view().currentGameAction().orElse(null);
                            if (parent == null) {
                                return false;
                            }
                            // Must cancel a Master card being played (not a non-card master ability).
                            boolean isMasterCard = parent.provider()
                                    .or(() -> parent.subject())
                                    .flatMap(View::optionalCard)
                                    .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(true);
                            if (!isMasterCard) {
                                return false;
                            }
                            UUID parentControllerId = parent.controllerId();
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
                    discardPlayedMasterCard(game, actionView);
                });
    }

    /**
     * Follow-up action ID for {@code Wider View} ({@code 102180}) mandatory removal of an
     * uncontrolled crypt card after drawing a crypt card.
     */
    public static final String WIDER_VIEW_REMOVE_UNCONTROLLED = "102180:remove_uncontrolled";

    /**
     * Creates the provided game action definition for {@code Wider View}
     * (spend 1 transfer during Influence phase to draw 1 crypt card and then remove an
     * uncontrolled crypt card from the game).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewCycleCrypt() {
        return GameActionDefinitionBuilder.create(WIDER_VIEW_CYCLE_CRYPT)
                .name("Wider View: Cycle Crypt (1 Transfer)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer(), hasTransfers(1)))
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !player.crypt().isEmpty())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View provider = actionView.provider().orElse(null);
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || player.transfers() < 1 || player.crypt().isEmpty()) {
                        return;
                    }
                    player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 1));
                    player.drawCryptCards(1);
                    player.reconcile();
                    if (!player.uncontrolled().isEmpty()) {
                        StandardGameActions.openFollowUpPrompt(
                                game, WIDER_VIEW_REMOVE_UNCONTROLLED, player.id(), provider.id(), null);
                    }
                });
    }

    /**
     * Creates the mandatory follow-up game action definition for {@code Wider View} ({@code 102180})
     * removing one crypt card in the controller's uncontrolled region from the game after drawing.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewRemoveUncontrolled() {
        return GameActionDefinitionBuilder.create(WIDER_VIEW_REMOVE_UNCONTROLLED)
                .name("Wider View: Remove Uncontrolled Crypt Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a crypt card in your uncontrolled region to remove from the game")
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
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
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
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
                .usable(allOf(inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer(), hasTransfers(4)))
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View card = actionView.provider().orElse(null);
                    if (card == null || !card.isInPlay() || card.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, card)
                            || player.transfers() < 4) {
                        return;
                    }
                    player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 4));
                    player.set(Attributes.POOL, player.pool() + 2);
                    burnPermanentToAshHeap(game, card);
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
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(inPhase(Phase.MASTER));
        if (poolCost > 0) {
            builder.usable(canPayCardPool(poolCost));
        }
        if (extraPlayRequirement != null) {
            builder.usable(extraPlayRequirement);
        }
        return builder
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
    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing a clan Hunting Ground
     * requiring control of a ready vampire of {@code clan}.
     *
     * @param clan     required clan, must not be null
     * @param poolCost pool cost paid when playing the card
     * @return configured Master play action builder
     */
    public static GameActionDefinitionBuilder clanHuntingGroundPlay(Clan clan, int poolCost) {
        Objects.requireNonNull(clan, "Clan is null");
        return huntingGroundPlay(
                poolCost,
                CardRequirements.controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(clan))));
    }

    public static GameActionDefinitionBuilder clanHuntingGroundPlay(String clan, int poolCost) {
        Objects.requireNonNull(clan, "Clan is null");
        Clan parsedClan = Clan.fromName(clan)
                .orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + clan));
        return clanHuntingGroundPlay(parsedClan, poolCost);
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !eligibleHuntingGroundTargets(game, player, targetVampireRequirement).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to gain blood")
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
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                            || !isControlledBy(provider, actionView.controllerId())
                            || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!isReady().test(game, target)
                            || target.isAnyContested()
                            || !actionView.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                            || (targetVampireRequirement != null && !targetVampireRequirement.test(game, target))
                            || target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) < 3)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int current = provider.optionalInteger(Attributes.BLOOD, 0);
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !eligibleHuntingGroundTargets(game, player, laibonFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Laibon vampire you control to receive blood")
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
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                            || !isControlledBy(provider, actionView.controllerId())
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || stored <= 0) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!isReady().test(game, target)
                            || target.isAnyContested()
                            || !actionView.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !isVampire().test(game, target)
                            || !laibonFilter.test(game, target)
                            || target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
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
                .name("Poacher's Hunting Ground: Gain 1 Blood")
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED,
                        0) < countOtherPlayersNonDerivativeHuntingGrounds(game, player.id())
                        && !eligibleHuntingGroundTargets(game, player, anarchFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Anarch vampire you control to gain 1 blood")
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
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                            || !isControlledBy(provider, actionView.controllerId())
                            || used >= limit) {
                        return;
                    }
                    UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!isReady().test(game, target)
                            || target.isAnyContested()
                            || !isVampire().test(game, target)
                            || !anarchFilter.test(game, target)
                            || !isControlledBy(target, actionView.controllerId())
                            || target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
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
                .filter(v -> !v.isAnyContested())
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
                .filter(v -> v.isInPlay() && !v.isAnyContested())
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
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
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(p -> {
                    if (!p.isInPlay()
                            || p.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, p)
                            || p.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    p.set(Attributes.LOCKED, true);
                    if (actionView.controller() instanceof PlayerView player) {
                        player.set(Attributes.MASTER_ACTIONS, player.masterActions() + 1);
                    }
                }));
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
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && player.prey() != null
                        && !player.prey().isOusted()
                        && !player.prey().library().isEmpty())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !(actionView.controller() instanceof PlayerView player)
                            || !provider.controllerId().equals(player.id())) {
                        return;
                    }
                    PlayerView prey = player.prey();
                    if (prey == null || prey.isOusted()) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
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
                }));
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
                        (g, s) -> g != null && g.view().currentGameAction().isEmpty()
                                && s instanceof PlayerView pv
                                && pv.ashHeap().stream().anyMatch(c -> c.optionalCard()
                                .map(card -> !card.isVampire() && !card.isImbued())
                                .orElse(false))))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a library card in your ash heap to put on the bottom of your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.ashHeap().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> !card.isVampire() && !card.isImbued())
                                        .orElse(false))
                                .map(View::id)
                                .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider().orElse(null);
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !(actionView.controller() instanceof PlayerView player)
                            || !provider.controllerId().equals(player.id())) {
                        return;
                    }
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    if (!game.hasView(cardId)) {
                        return;
                    }
                    CardView card = game.getView(cardId, CardView.class);
                    boolean isLibraryCard = card.optionalCard()
                            .map(c -> !c.isVampire() && !c.isImbued())
                            .orElse(false);
                    if (card.region() != Region.ASH_HEAP
                            || !player.id().equals(card.ownerId())
                            || !isLibraryCard) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    int bottomIndex = player.library().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                            .max()
                            .orElse(-1) + 1;
                    card.moveTo(Region.LIBRARY);
                    card.set(Attributes.INDEX, bottomIndex);
                    player.reconcile();
                    List<CardView> remainingAsh = player.ashHeap();
                    for (int i = 0; i < remainingAsh.size(); i++) {
                        remainingAsh.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                    // [ANK 20211201]: If library was empty and hand is below hand size, draw immediately.
                    if (player.hand().size() < player.effectiveHandSize()) {
                        game.queue().push(Events.drawToHandsize(player.id()));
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
                        && !provider.isAnyContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(card -> {
                    card.burn(Region.ASH_HEAP);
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
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null || ctx.card() == null
                        || !ctx.card().isLocation()) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                UUID playerId = ctx.payingPlayer() != null
                        ? ctx.payingPlayer().id()
                        : (ctx.payingMinion() != null ? ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null) : null);
                if (playerId == null || !playerId.equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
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
                        .description("Choose a ready vampire you control for The Rack")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && !v.isAnyContested()
                                            && isVampire().test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                        putPlayedMasterInPlay(game, actionView, player);
                        if (targetId != null && game.hasView(targetId)) {
                            View target = game.getView(targetId);
                            if (isReady().and(isVampire()).test(game, target)
                                    && player.id().equals(target.controllerId())) {
                                actionView.provider()
                                        .filter(v -> v.type() == EntityType.CARD)
                                        .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD))
                                        .ifPresent(card -> card.set(Attributes.TARGET_MINION, targetId));
                            }
                        }
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Rack}:
     * during its controller's unlock phase, the chosen vampire (ready or in torpor per
     * {@code [PIB 20150522]} / {@code [LSJ 20010623]}) can gain 2 blood once per turn, chosen by
     * that vampire's controller ({@code [ANK 20200130-2]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackGainBlood() {
        return GameActionDefinitionBuilder.create(RACK_GAIN_BLOOD)
                .name("The Rack: Gain 2 Blood")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()
                            || subject == null
                            || !provider.controllerId().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    return provider.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && isVampire().test(game, v)
                                    && subject.id().equals(v.controllerId()))
                            .isPresent();
                })
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()) {
                        return;
                    }
                    View target = provider.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && anyOf(isReady(), isInTorpor()).test(game, v)
                                    && isVampire().test(game, v)
                                    && actionView.controllerId().equals(v.controllerId()))
                            .orElse(null);
                    if (target == null) {
                        return;
                    }
                    provider.markUsedThisTurn();
                    gainBloodCapped(target, 2);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for stealing {@code The Rack} as a directed
     * action, transferring control and prompting the new controller to choose a ready vampire they
     * control (handled centrally in {@link MinionActionResolvers#transferPermanentControl}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackSteal() {
        return stealLocationAction(RACK_STEAL, "Steal The Rack", isVampire(), null);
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
                        && !provider.isAnyContested()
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
                        && !provider.isAnyContested()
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
                .mandatory()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty(),
                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                (g, v) -> !v.isAnyContested()))))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to gain 1 blood from Club Zombie")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && !v.isAnyContested()
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()) {
                        return;
                    }
                    provider.set(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, (String) null);
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (isReady().test(game, target) && isVampire().test(game, target)
                            && !target.isAnyContested()
                            && actionView.controllerId().equals(target.controllerId())) {
                        gainBloodCapped(target, 1);
                    }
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
                        .asActionIsAnnounced()
                        .evenIfNotNeeded()
                        .delta(Attributes.STEALTH, 1, "+1 stealth from Creepshow Casino"))
                .assignable(isVampire())
                .usable(allOf(isActingMinion(), not(isDirectedAction())))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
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
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                        && inRegion(Region.TORPOR).test(game, v)
                        && !v.isAnyContested()
                        && v.optionalInteger(Attributes.BLOOD, 0) == 0))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire in torpor with no blood to burn")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().test(actionView.game(), v)
                                        && inRegion(Region.TORPOR).test(actionView.game(), v)
                                        && !v.isAnyContested()
                                        && v.optionalInteger(Attributes.BLOOD, 0) == 0)
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    UUID victimId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(victimId)) {
                        return;
                    }
                    View victim = game.getView(victimId);
                    if (!isVampire().test(game, victim)
                            || victim.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                            || victim.isAnyContested()
                            || victim.optionalInteger(Attributes.BLOOD, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    victim.burn(Region.ASH_HEAP);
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
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer(), (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                        && hasClan(Clan.GANGREL).test(game, v)
                        && inRegion(Region.UNCONTROLLED).test(game, v)
                        && player.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Gangrel in your uncontrolled region")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isVampire().test(actionView.game(), v)
                                            && hasClan(Clan.GANGREL).test(actionView.game(), v)
                                            && inRegion(Region.UNCONTROLLED).test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !actionView.controllerId().equals(provider.controllerId())) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View target = game.hasView(targetId) ? game.getView(targetId) : null;
                    if (target == null || !inRegion(Region.UNCONTROLLED).test(game, target)
                            || !actionView.controllerId().equals(target.controllerId())
                            || !isVampire().test(game, target)
                            || !hasClan(Clan.GANGREL).test(game, target)) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    gainBlood(target, 1);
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
                .inPlayProvidedAbility()
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate((game, av) -> av.provider()
                        .filter(p -> p.isInPlay() && !p.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, p)
                                && !p.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock and burn 1 pool from KRCG's controller on their own impulse to give a
     * blocking minion controlled by another Methuselah {@code +1} intercept
     * ({@code [ANK 20200607]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgInterceptOther() {
        return GameActionDefinitionBuilder.create(KRCG_INTERCEPT_OTHER)
                .name("KRCG News Radio: +1 Intercept (Burn 1 Pool)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        hasActiveAction(),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT
                                        && a.stealth() > a.intercept()
                                        && a.impulsePlayerId().map(subject.id()::equals).orElse(false)
                                        && a.blockingMinion()
                                        .filter(b -> !subject.id().equals(b.controllerId()))
                                        .isPresent())
                                .isPresent()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView owner
                        && provider.controllerId().equals(owner.id())
                        && owner.pool() >= 1)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView owner)
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !provider.controllerId().equals(owner.id())
                            || owner.pool() < 1) {
                        return;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.state() != ActionState.BLOCK_ATTEMPT
                            || action.blockingMinion().filter(b -> !owner.id().equals(b.controllerId())).isEmpty()) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, owner, 1);
                    GameEventHandler.enqueueCheckGameState(game);
                    action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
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
                        inReferendumState(ReferendumState.POLLING),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentReferendum()
                                .filter(ref -> !ref.isBloodHunt()
                                        && ref.impulsePlayerId().map(subject.id()::equals).orElse(false))
                                .isPresent()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to cast The Mausoleum, Venice votes For or Against")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !provider.controllerId().equals(actionView.controller().id())) {
                        return;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || ref.isBloodHunt()
                            || ref.state() != ReferendumState.POLLING) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    boolean ventrueHqInPlay = game.views()
                            .anyMatch(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && CARD_VENTRUE_HEADQUARTERS
                                    .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    int votes = ventrueHqInPlay ? 1 : 2;
                    VoteSide side = VoteSide.valueOf(
                            actionView.mandatoryString(Attributes.VOTE_SIDE).toUpperCase());
                    ref.castDirectVotes(actionView.controller().id(), provider.id(), side, votes);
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
    /**
     * Provided game action ID for {@code WMRH Talk Radio} ({@code 102189}) cross-player
     * impulse activation ({@code [ANK 20200607]}).
     */
    public static final String WMRH_INTERCEPT_OTHER = "102189:use_other";

    public static GameActionDefinitionBuilder wmrhIntercept() {
        return GameActionDefinitionBuilder.create(WMRH_INTERCEPT)
                .name("WMRH Talk Radio: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from WMRH Talk Radio")
                        .onResolution((game, action, effectView) -> {
                            // [ANK 20230319]: Only blocks succeeding AFTER WMRH was used satisfy the condition.
                            boolean blockedAfter = effectView.optionalBoolean("blockedAfterAttach", false);
                            if (!blockedAfter) {
                                UUID ownerId = effectView.optionalId(Attributes.EFFECT_PLAYER)
                                        .or(() -> effectView.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(id -> game.getView(id).controllerId()))
                                        .orElse(null);
                                if (ownerId != null && game.hasView(ownerId)
                                        && game.getView(ownerId) instanceof PlayerView owner) {
                                    payPool(game, owner, 1);
                                    GameEventHandler.enqueueCheckGameState(game);
                                }
                            }
                        }))
                .inPlayProvidedAbility()
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate((game, av) -> av.provider()
                        .filter(p -> p.isInPlay() && !p.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, p)
                                && !p.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code WMRH Talk Radio} ({@code 102189}):
     * lock on WMRH's controller's own impulse to give a blocking minion controlled by another
     * Methuselah {@code +1} intercept ({@code [ANK 20200607]}), burning 1 pool after action
     * resolution if that minion does not block the action after this effect is used
     * ({@code [ANK 20230319]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wmrhInterceptOther() {
        return GameActionDefinitionBuilder.create(WMRH_INTERCEPT_OTHER)
                .name("WMRH Talk Radio: +1 Intercept (Other Blocker)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        hasActiveAction(),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT
                                        && a.stealth() > a.intercept()
                                        && a.impulsePlayerId().map(subject.id()::equals).orElse(false)
                                        && a.blockingMinion()
                                        .filter(b -> !subject.id().equals(b.controllerId()))
                                        .isPresent())
                                .isPresent()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView owner
                        && provider.controllerId().equals(owner.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView owner)
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !provider.controllerId().equals(owner.id())) {
                        return;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    View blocker = action != null && action.state() == ActionState.BLOCK_ATTEMPT
                            ? action.blockingMinion().filter(b -> !owner.id().equals(b.controllerId())).orElse(null)
                            : null;
                    if (blocker == null) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    ActionEffectView eff = ActionEffectView.builder(game)
                            .actionId(action.id())
                            .actionEffectDefinitionId(WMRH_INTERCEPT)
                            .cardId("102189")
                            .effectKind(GameActionType.REACTION)
                            .subjectId(blocker.id())
                            .effectPlayerId(owner.id())
                            .blockAttempt(action.blockAttempt())
                            .index(action.attachedEffects().size())
                            .build();
                    eff.set(Attributes.SOURCE_CARD, provider.id());
                    action.reconcile();
                    action.onEffectAttached(eff);
                }));
    }

    /**
     * Creates the {@link CostModifier} for {@code Centralized Background Check}:
     * weapons cost an additional {@code 1} pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier centralizedBackgroundCheckCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null
                    || ctx.actionType() != GameActionType.ACTION
                    || ctx.card().weaponDefinition().isEmpty()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean active = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(ctx.game(), v)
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
        return stealLocationAction(actionId, name, actingFilter, dynamicStealth, null, null);
    }

    /**
     * Creates a directed steal-location {@link GameActionDefinitionBuilder} with optional required
     * clans and/or sects declared on {@link ActionDefinition} ({@code [LSJ 20080604]}).
     *
     * @param actionId       unique provided game action ID
     * @param name           human-readable action name
     * @param actingFilter   predicate matching eligible acting minions
     * @param dynamicStealth optional dynamic stealth function, may be null
     * @param requiredClans  optional required clans on {@link ActionDefinition}, may be null/empty
     * @param requiredSects  optional required sects on {@link ActionDefinition}, may be null/empty
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder stealLocationAction(
            String actionId,
            String name,
            BiPredicate<Game, View> actingFilter,
            java.util.function.ToIntBiFunction<Game, ActionView> dynamicStealth,
            String[] requiredClans,
            Sect[] requiredSects) {
        ActionDefinition.Builder actionBuilder = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                        .or(() -> action.optionalId(Attributes.PROVIDER))
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(View::isInPlay)
                        .ifPresent(loc -> transferPermanentControl(game, loc, action.actingPlayer())));
        if (dynamicStealth != null) {
            actionBuilder.baseStealth(dynamicStealth);
        }
        if (requiredClans != null && requiredClans.length > 0) {
            actionBuilder.requiredClans(requiredClans);
        }
        if (requiredSects != null && requiredSects.length > 0) {
            actionBuilder.requiredSects(requiredSects);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(actionBuilder)
                .assignable(actingFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId())
                        && !game.wouldSelfContest(subject.controllerId(), provider));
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
        if (type == null || type.isBlank()) {
            return false;
        }
        // [ANK 20181007]: All action card types (Action, Political Action, Ally, Retainer, Equipment).
        for (String part : type.split("/")) {
            String trimmed = part.trim();
            if ("Action".equalsIgnoreCase(trimmed)
                    || "Political Action".equalsIgnoreCase(trimmed)
                    || "Ally".equalsIgnoreCase(trimmed)
                    || "Retainer".equalsIgnoreCase(trimmed)
                    || "Equipment".equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isActualVampireNotPlayAsAlly(View minion) {
        if (minion == null) {
            return false;
        }
        // [ANK 20200605]: Exclude allies acting "as a vampire".
        return minion.optionalCard().map(Card::isVampire).orElse(false);
    }

    private static boolean isEligibleForLine(CostModifier.CostContext context) {
        return context != null
                && context.game() != null
                && context.payingPlayer() != null
                && context.payingMinion() != null
                && isActualVampireNotPlayAsAlly(context.payingMinion())
                && (context.sourceCardView() == null || isCardBeingPlayed(context.sourceCardView()))
                && isActionCard(context.card());
    }

    private static boolean hasActiveUnlockedLocation(Game game, UUID playerId, String cardId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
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
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id()
                                    .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                            .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(MasterLocationActions::isActualVampireNotPlayAsAlly)
                                    .isPresent())
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(MasterLocationActions::isCardBeingPlayed)
                            .flatMap(View::optionalCard)
                            .filter(MasterLocationActions::isActionCard)
                            .isPresent();
                })
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    // [ANK 20230620]: Record on target GameActionView so cancel-as-played unlocks The Line.
                    CardCostCalculator.findActivePayCostView(game)
                            .flatMap(pay -> pay.optionalId(Attributes.COST_TARGET_GAME_ACTION))
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(targetGa -> targetGa.set(Attributes.THE_LINE_LOCKED_ID, provider.id()));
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
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }

            @Override
            public int sharedBloodAndPoolContribution(CostModifier.CostContext context) {
                return canUseShard(context) ? 2 : 0;
            }

            private boolean canUseShard(CostModifier.CostContext context) {
                return context != null
                        && context.game() != null
                        && context.payingPlayer() != null
                        && (context.sourceCardView() == null || isCardBeingPlayed(context.sourceCardView()))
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                        .filter(pay -> subject.id()
                                .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                        .filter(pay -> pay.optionalInteger(remAttr, 0) > 0)
                        .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(MasterLocationActions::isCardBeingPlayed)
                        .isPresent())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !controlsEdge().test(game, actionView.controller())) {
                        return;
                    }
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
                        .description("Choose a card from your hand to store on Storage Annex")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID selfId = actionView.providerId()
                                    .or(() -> actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD))
                                    .orElse(null);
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
                        UUID targetId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
                        View annex = actionView.provider()
                                .or(() -> actionView.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                                        .filter(game::hasView).map(game::getView))
                                .orElse(null);
                        if (annex == null || targetId == null || !game.hasView(targetId)) {
                            StandardGameActions.discardPlayedMasterCard(game, actionView);
                            return;
                        }
                        CardView stored = game.getView(targetId, CardView.class);
                        if (stored.region() != Region.HAND || !player.id().equals(stored.controllerId())) {
                            StandardGameActions.discardPlayedMasterCard(game, actionView);
                            return;
                        }
                        putPlayedMasterInPlay(game, actionView, player);
                        stored.moveTo(Region.REMOVED);
                        stored.set(Attributes.ATTACHED_TO, annex.id());
                        List<CardView> remaining = player.hand().stream()
                                .filter(c -> !c.id().equals(targetId))
                                .toList();
                        for (int i = 0; i < remaining.size(); i++) {
                            remaining.get(i).set(Attributes.INDEX, i);
                        }
                        player.reconcile();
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
                        (game, subject) -> game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView pv && !pv.hand().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views()
                        .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                && provider.id().equals(v.attachedToId().orElse(null))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to exchange with Storage Annex")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(annex -> {
                    if (!annex.isInPlay() || annex.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, annex)
                            || !(actionView.controller() instanceof PlayerView player)
                            || !annex.controllerId().equals(player.id())) {
                        return;
                    }
                    UUID handCardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (handCardId == null || !game.hasView(handCardId)) {
                        return;
                    }
                    CardView fromHand = game.getView(handCardId, CardView.class);
                    if (fromHand.region() != Region.HAND || !player.id().equals(fromHand.controllerId())) {
                        return;
                    }
                    View stored = game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                    && annex.id().equals(v.attachedToId().orElse(null)))
                            .findFirst()
                            .orElse(null);
                    if (stored == null) {
                        return;
                    }
                    int handIdx = fromHand.index();
                    stored.set(Attributes.ATTACHED_TO, (UUID) null);
                    stored.set(Attributes.CONTROLLER, player.id());
                    stored.moveTo(Region.HAND);
                    stored.set(Attributes.INDEX, handIdx);
                    fromHand.moveTo(Region.REMOVED);
                    fromHand.set(Attributes.ATTACHED_TO, annex.id());
                    player.reconcile();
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
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer(),
                        (g, s) -> g.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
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
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                        (g, s) -> g.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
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
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                        (g, s) -> g.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && !eligibleHuntingGroundTargets(game, player, null).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire you control to gain 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                null))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || target.isAnyContested()
                            || target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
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
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views().anyMatch(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && isBlackHandVampire(v)
                        && subject.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Black Hand vampire you control to gain 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && !v.isAnyContested()
                                            && isVampire().test(actionView.game(), v)
                                            && isBlackHandVampire(v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!isReady().test(game, target)
                            || target.isAnyContested()
                            || !isVampire().test(game, target)
                            || !isBlackHandVampire(target)
                            || !provider.controllerId().equals(target.controllerId())) {
                        return;
                    }
                    provider.markUsedThisTurn();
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
                        .burnsLocation(true)
                        .requiredClans("Banu Haqim")
                        .variablePoolCost((g, a) -> 1)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(stone -> burnPermanentToAshHeap(game, stone))))
                .assignable(allOf(isVampire(), hasClan(Clan.BANU_HAQIM)))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !subject.isAnyContested());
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
                        (game, subject) -> game.views().anyMatch(
                                v -> isVampire().and(isReady()).test(game, v) && !v.isAnyContested())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire to receive Charisma")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().and(isReady()).test(actionView.game(), v)
                                        && !v.isAnyContested())
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    View target = game.getView(targetId);
                    if (!isVampire().and(isReady()).test(game, target) || target.isAnyContested()) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, target);
                });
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
                    || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isRecruit = (ctx.card() != null && "Ally".equals(ctx.card().get(Card.TYPE)))
                    || (ctx.gameActionDefinition() != null
                    && ctx.game().actionDefinitions().findById(ctx.gameActionDefinition().id())
                    .map(ad -> ad.actionKind() == ActionKind.RECRUIT)
                    .orElse(false));
            if (!isRecruit) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID minionId = ctx.payingMinion().id();
            boolean hasCharisma = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(ctx.game(), v)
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
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && hasOpportunityForPlayerUse(game, subject)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)
                            || !provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !provider.controllerId().equals(player.id())) {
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
                            && !v.isAnyContested()
                            && v.integerValue(Attributes.CAPACITY, 0).value() >= 8;
                });
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> game.views().anyMatch(v -> eligibleVampire.test(game, v))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire with capacity 8 or more")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> eligibleVampire.test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View target = game.hasView(targetId) ? game.getView(targetId) : null;
                    if (target == null || !eligibleVampire.test(game, target)
                            || !(target.controller() instanceof PlayerView targetCtrl)) {
                        StandardGameActions.discardPlayedMasterCard(game, actionView);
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
                        .description("Choose whether to burn 2 pool to cancel Golconda: Inner Peace")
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
                    game.view().set(Attributes.PENDING_GOLCONDA_TARGET, (UUID) null);
                    game.view().set(Attributes.PENDING_GOLCONDA_CONTROLLER, (UUID) null);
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
                        .description("Choose a ready vampire you control to move blood from")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> eligibleGroomingDonors(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class)))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a younger vampire of the same clan in your uncontrolled region")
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
                        .description("Choose amount of blood to move (0 to 3)")
                        .min(actionView -> 0)
                        .max(actionView -> actionView.optionalId(Attributes.TARGET_MINION)
                                .map(id -> actionView.game().getView(id))
                                .map(donor -> Math.min(3, donor.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(0))
                        .unit("blood")
                        .build())
                .evaluate((game, actionView) -> {
                    int amount = Math.min(3, Math.max(0, actionView.optionalInteger(Attributes.AMOUNT, 0)));
                    if (amount <= 0) {
                        return;
                    }
                    UUID donorId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    if (!game.hasView(donorId) || !game.hasView(targetId)) {
                        return;
                    }
                    View donor = game.getView(donorId);
                    View target = game.getView(targetId);
                    if (!(actionView.controller() instanceof PlayerView player)
                            || !player.id().equals(donor.controllerId())
                            || donor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || donor.isAnyContested()
                            || !eligibleGroomingTargets(game, player, donor).contains(target.id())) {
                        return;
                    }
                    int available = donor.optionalInteger(Attributes.BLOOD, 0);
                    int moved = Math.min(amount, available);
                    if (moved > 0) {
                        donor.set(Attributes.BLOOD, available - moved);
                        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                        game.reconcile();
                    }
                });
    }

    private static List<UUID> eligibleGroomingDonors(Game game, PlayerView player) {
        return game.views()
                .filter(v -> player.id().equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isVampire().test(game, v))
                .filter(donor -> !eligibleGroomingTargets(game, player, donor).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleGroomingTargets(Game game, PlayerView player, View donor) {
        Clan donorClan = CardRequirements.evaluatedClan(donor).orElse(null);
        int donorCap = donor.integerValue(Attributes.CAPACITY, 0).value();
        if (donorClan == null) {
            return List.of();
        }
        return player.uncontrolled().stream()
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan(donorClan).test(game, v))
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
                        (game, subject) -> game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && player.masterActions() >= 1
                                && player.hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> net.vekn.vtes.cards.library.master.MasterCardHelpers.hasCardType(card, "Master"))
                                        .orElse(false))
                                .count() >= 2))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose 2 master cards from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(2, 2)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> net.vekn.vtes.cards.library.master.MasterCardHelpers.hasCardType(card, "Master"))
                                        .orElse(false))
                                .map(View::id)
                                .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    View tension = actionView.provider().orElse(null);
                    if (tension == null || !tension.isInPlay() || tension.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, tension)
                            || !(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    String raw = actionView.optionalString(Attributes.TARGET_CARD).orElse("");
                    List<UUID> chosenIds = java.util.Arrays.stream(raw.split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(UUID::fromString)
                            .distinct()
                            .toList();
                    if (chosenIds.size() != 2 || player.masterActions() < 1) {
                        return;
                    }
                    List<CardView> chosenCards = new ArrayList<>();
                    for (UUID cardId : chosenIds) {
                        if (!game.hasView(cardId)) {
                            return;
                        }
                        CardView card = game.getView(cardId, CardView.class);
                        boolean isMaster = card.optionalCard()
                                .map(c -> net.vekn.vtes.cards.library.master.MasterCardHelpers.hasCardType(c, "Master"))
                                .orElse(false);
                        if (card.region() != Region.HAND || !player.id().equals(card.controllerId()) || !isMaster) {
                            return;
                        }
                        chosenCards.add(card);
                    }
                    player.set(Attributes.MASTER_ACTIONS, player.masterActions() - 1);
                    for (CardView card : chosenCards) {
                        player.discardCard(card);
                    }
                    player.reconcile();
                    StandardGameActions.burnPermanentToAshHeap(game, tension);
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
                        controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(Clan.HECATA),
                                (g, v) -> !v.isAnyContested())),
                        (game, subject) -> subject instanceof PlayerView player && !player.crypt().isEmpty()))
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.crypt().isEmpty()) {
                        return;
                    }
                    List<CardView> crypt = List.copyOf(player.crypt());
                    CardView top = crypt.getFirst();
                    String cardName = top.optionalCard().map(Card::name).orElse("Crypt card");
                    if (hasClan(Clan.HECATA).test(game, top)) {
                        int uncIdx = player.uncontrolled().size();
                        top.moveTo(Region.UNCONTROLLED);
                        top.set(Attributes.INDEX, uncIdx);
                        top.set(Attributes.BLOOD, 1);
                        for (int i = 1; i < crypt.size(); i++) {
                            crypt.get(i).set(Attributes.INDEX, i - 1);
                        }
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "Revealed " + cardName + " (Hecata): moved to uncontrolled with 1 blood");
                    } else {
                        for (int i = 1; i < crypt.size(); i++) {
                            crypt.get(i).set(Attributes.INDEX, i - 1);
                        }
                        top.set(Attributes.INDEX, crypt.size() - 1);
                        game.view().appendActionLogDetail(
                                actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "Revealed " + cardName + " (not Hecata): moved to bottom of crypt");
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
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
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
                    if (actor.isInPlay() && !actor.isAnyContested()
                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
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
                        isActivePlayer(), (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 2
                        && provider.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && v.optionalBoolean(Attributes.LOCKED, false)
                                && subject.id().equals(v.controllerId()))
                        .isPresent())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || !actionView.controllerId().equals(provider.controllerId())) {
                        return;
                    }
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters < 2) {
                        return;
                    }
                    provider.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && v.optionalBoolean(Attributes.LOCKED, false)
                                    && actionView.controllerId().equals(v.controllerId()))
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
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentReferendum()
                                .filter(ref -> !ref.isBloodHunt()
                                        && (ref.state() == ReferendumState.POLLING
                                        || game.view().currentWindow() == GameWindow.REFERENDUM_POLLING)
                                        && (ref.impulsePlayerId().isEmpty()
                                        || ref.impulsePlayerId().map(subject.id()::equals).orElse(false)))
                                .isPresent()
                                && subject instanceof PlayerView player
                                && player.pool() >= 1))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose amount of pool to burn for +2X votes")
                        .min(actionView -> 1)
                        .max(actionView -> actionView.controller() instanceof PlayerView player
                                ? Math.max(1, player.pool())
                                : 1)
                        .unit("pool")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)
                            || !provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || !provider.controllerId().equals(player.id())) {
                        return;
                    }
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || player.pool() < amount) {
                        return;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum()
                            .filter(ref -> !ref.isBloodHunt()
                                    && (ref.state() == ReferendumState.POLLING
                                    || game.view().currentWindow() == GameWindow.REFERENDUM_POLLING));
                    if (refOpt.isEmpty()) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, player, amount);
                    GameEventHandler.enqueueCheckGameState(game);
                    ReferendumView ref = refOpt.get();
                    ref.addPlayerBonusVotes(player.id(), 2 * amount);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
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
                        canPayPool(1),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)
                            || player.pool() < 1
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()) {
                        return;
                    }
                    payPool(game, player, 1);
                    provider.set(Attributes.COUNTERS, provider.optionalInteger(Attributes.COUNTERS, 0) + 2);
                    provider.markUsedThisTurn();
                    GameEventHandler.enqueueCheckGameState(game);
                }));
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code Ravnos Cache}:
     * minions you control can lock this location to use its counters to pay some or
     * all
     * of the blood or pool cost of equipment they equip ({@code [RTR 19960112]}).
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource ravnosCacheAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int sharedBloodAndPoolContribution(CostModifier.CostContext context) {
                return availableCounters(context);
            }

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
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(context.game(), v)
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
                && net.vekn.vtes.cards.library.master.MasterCardHelpers.hasCardType(context.card(), "Equipment")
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
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.COUNTERS, 0) < 1
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    View pay = CardCostCalculator.findActivePayCostView(game).orElse(null);
                    if (pay == null
                            || !subject.id().equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null))
                            || pay.optionalInteger(remAttr, 0) <= 0
                            || pay.optionalId(Attributes.COST_TARGET_ACTION).isEmpty()) {
                        return false;
                    }
                    // [RTR 19960112]: Allow splitting counters across both blood and pool of the
                    // SAME equipment play once locked for that play.
                    boolean unlockedOrSamePlay = !provider.optionalBoolean(Attributes.LOCKED, false)
                            || pay.optionalId(Attributes.COST_TARGET_ACTION)
                            .equals(provider.optionalId(Attributes.RAVNOS_CACHE_LOCKED_FOR_GA));
                    if (!unlockedOrSamePlay) {
                        return false;
                    }
                    return pay.optionalId(Attributes.COST_SOURCE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(MasterLocationActions::isCardBeingPlayed)
                            .flatMap(View::optionalCard)
                            .filter(c -> net.vekn.vtes.cards.library.master.MasterCardHelpers.hasCardType(c, "Equipment"))
                            .isPresent();
                })
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how many Ravnos Cache counters to spend")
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
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)) {
                        return;
                    }
                    View pay = CardCostCalculator.findActivePayCostView(game).orElse(null);
                    if (pay == null) {
                        return;
                    }
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int rem = pay.optionalInteger(remAttr, 0);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters || amount > rem) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    pay.optionalId(Attributes.COST_TARGET_ACTION)
                            .ifPresent(gaId -> provider.set(Attributes.RAVNOS_CACHE_LOCKED_FOR_GA, gaId));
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
                        controlsMinionMatching(allOf(isReady(), hasClan(Clan.RAVNOS)))))
                .usable(canPayCardPool(1))
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, player);
                    int ravnosCount = (int) game.views()
                            .filter(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && player.id().equals(v.controllerId())
                                    && isVampire().and(hasClan(Clan.RAVNOS)).test(game, v))
                            .count();
                    actionView.provider()
                            .filter(v -> v.type() == EntityType.CARD)
                            .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD))
                            .ifPresent(card -> {
                                card.set(Attributes.COUNTERS, ravnosCount);
                                if (ravnosCount <= 0) {
                                    burnPermanentToAshHeap(game, card);
                                }
                            });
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
                        || !hasClan(Clan.RAVNOS).test(context.game(), context.payingMinion())
                        || !isCardBeingPlayed(context.sourceCardView())
                        || !isActionCard(context.card())
                        || context.actionType() != GameActionType.ACTION) {
                    return 0;
                }
                return context.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(context.game(), v)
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                        .filter(pay -> subject.id()
                                .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                        .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                        .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                        .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(minion -> hasClan(Clan.RAVNOS).test(game, minion))
                                .isPresent())
                        .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(MasterLocationActions::isCardBeingPlayed)
                        .flatMap(View::optionalCard)
                        .filter(MasterLocationActions::isActionCard)
                        .isPresent())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how many Ravnos Carnival counters to spend")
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
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)) {
                        return;
                    }
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters) {
                        return;
                    }
                    // Keep "0" on Ravnos Carnival so GameEventHandler.handleCheckGameState auto-burns it
                    provider.set(Attributes.COUNTERS, counters - amount);
                    CardCostCalculator.reduceRemainingCost(game, amount, 0);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Rumor Mill, Tabloid Newspaper}:
     * lock during an action (requiring action impulse per {@code [ANK 20200607]}) to choose a vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rumorMillChoose() {
        return GameActionDefinitionBuilder.create(RUMOR_MILL_CHOOSE)
                .name("The Rumor Mill: Choose Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> {
                            if (game == null || subject == null
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return false;
                            }
                            ActionState st = action.state();
                            boolean validState = st == ActionState.MODIFY_ACTION
                                    || st == ActionState.SELECT_BLOCKERS
                                    || st == ActionState.BLOCK_ATTEMPT;
                            if (!validState || !action.impulsePlayerId().map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            return game.views().anyMatch(
                                    v -> !v.isAnyContested() && isVampire().and(isReady()).test(game, v));
                        }))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire for The Rumor Mill, Tabloid Newspaper")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> !v.isAnyContested() && isVampire().and(isReady()).test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (action == null || targetId == null || !game.hasView(targetId)) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    action.set(Attributes.RUMOR_MILL_VAMPIRE, targetId);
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
                .inPlayProvidedAbility()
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
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null)
                .evaluate((game, actionView) -> {
                    actionView.subject().ifPresent(v -> {
                        if (v.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            payBlood(v, 1);
                        }
                    });
                    game.view().currentAction()
                            .ifPresent(a -> a.set(Attributes.RUMOR_MILL_VAMPIRE, (UUID) null));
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
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn()
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> isReady().and(isVampire()).and(hasClan(Clan.TREMERE)).test(game, v)
                        && !v.isAnyContested()
                        && player.id().equals(v.controllerId())
                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Tremere you control to move 1 blood to Wasserschloss Anif")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> pid.equals(v.controllerId())
                                            && !v.isAnyContested()
                                            && isReady().and(isVampire()).and(hasClan(Clan.TREMERE))
                                            .test(actionView.game(), v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn()) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View tremere = game.getView(targetId);
                    if (!isReady().and(isVampire()).and(hasClan(Clan.TREMERE)).test(game, tremere)
                            || tremere.isAnyContested()
                            || !provider.controllerId().equals(tremere.controllerId())) {
                        return;
                    }
                    int blood = tremere.optionalInteger(Attributes.BLOOD, 0);
                    if (blood < 1) {
                        return;
                    }
                    payBlood(tremere, 1);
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
                .usable((game, provider, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && player.uncontrolled().stream()
                        .anyMatch(v -> isVampire().and(hasClan(Clan.TREMERE)).test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Tremere in your uncontrolled region to receive all counters")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.uncontrolled().stream()
                                .filter(v -> isVampire().and(hasClan(Clan.TREMERE)).test(actionView.game(), v))
                                .map(View::id)
                                .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters <= 0) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    if (!game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                            || !provider.controllerId().equals(target.controllerId())
                            || !isVampire().and(hasClan(Clan.TREMERE)).test(game, target)) {
                        return;
                    }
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
                        .burnsLocation(true)
                        .baseStealth((g, a) -> hasClan(Clan.MALKAVIAN).test(g, a.actingMinion()) ? 1 : 0)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(loc -> burnPermanentToAshHeap(game, loc))))
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !subject.isAnyContested());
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
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && player.id().equals(v.controllerId())
                        && isVampire().and(CardRequirements.hasDiscipline("obl")).test(game, v)
                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire with Oblivion you control to move 1 blood to your pool")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && pid.equals(v.controllerId())
                                            && isVampire().and(CardRequirements.hasDiscipline("obl"))
                                            .test(actionView.game(), v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    UUID vid = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (vid == null || !game.hasView(vid)) {
                        return;
                    }
                    View vampire = game.getView(vid);
                    int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
                    if (!vampire.isInPlay() || vampire.isAnyContested()
                            || !player.id().equals(vampire.controllerId()) || blood < 1) {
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
                        canPayPool(1),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(
                        v -> !v.isAnyContested()
                                && isReady().and(isVampire()).and(CardRequirements.hasDiscipline("obl")).test(game, v)
                                && player.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire with Oblivion you control to receive 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> !v.isAnyContested()
                                            && pid.equals(v.controllerId())
                                            && isReady().and(isVampire()).and(CardRequirements.hasDiscipline("obl"))
                                            .test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)
                            || player.pool() < 1
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    UUID vid = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (vid == null || !game.hasView(vid)) {
                        return;
                    }
                    View vampire = game.getView(vid);
                    if (!isReady().test(game, vampire) || vampire.isAnyContested()
                            || !player.id().equals(vampire.controllerId())) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, player, 1);
                    gainBloodCapped(vampire, 1);
                    GameEventHandler.enqueueCheckGameState(game);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * Independent vampires can burn this location as a directed action that costs 1
     * blood ({@code [LSJ 20080604]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichBurn() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_BURN)
                .name("Burn Powerbase: Munich")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .burnsLocation()
                        .requiredSects(Sect.INDEPENDENT)
                        .variableBloodCost((g, a) -> 1)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(loc -> loc.isInPlay() && !loc.isAnyContested())
                                .ifPresent(loc -> burnPermanentToAshHeap(game, loc))))
                .assignable(allOf(isVampire(), hasSect(Sect.INDEPENDENT)))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId()));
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
                        inActionState(
                                ActionState.DECLARED,
                                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                ActionState.MODIFY_ACTION,
                                ActionState.SELECT_BLOCKERS,
                                ActionState.BLOCK_ATTEMPT,
                                ActionState.BLOCKS_DECLINED),
                        (game, subject) -> game != null && game.view().currentAction()
                                .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                .orElse(false)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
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
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && !eligibleFleshforgeCards(player).isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Ghoul ally or retainer in your hand to store on Fleshforge Chamber")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? eligibleFleshforgeCards(player)
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(chamber -> {
                    if (!(actionView.controller() instanceof PlayerView player)
                            || !chamber.isInPlay() || chamber.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, chamber)
                            || !chamber.controllerId().equals(player.id())) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    if (!game.hasView(targetId) || !eligibleFleshforgeCards(player).contains(targetId)) {
                        return;
                    }
                    CardView stored = game.getView(targetId, CardView.class);
                    stored.moveTo(Region.REMOVED);
                    stored.set(Attributes.FLESHFORGE_STORED_CARD, true);
                    chamber.attachView(stored);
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
