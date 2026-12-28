package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.ActionModifierReactionHelpers.parentActionTargetPlayerId;
import static net.vekn.vtes.effects.standard.ActionModifierReactionHelpers.resolveParentAction;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Domain helpers, target validators, corruption counters, and resolvers for standard minion actions.
 */
public final class MinionActionResolvers {
    private MinionActionResolvers() {
    }

    /**
     * Resolves a minion action that places its played action card into the acting
     * player's
     * {@link Region#IN_PLAY} region as an unlocked permanent (such as Army of
     * Rats).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing minion action view, must not be {@code null}
     */
    public static void putPlayedActionCardInPlay(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        action.sourceCard().ifPresent(card -> {
            PlayerView player = action.actingPlayer();
            card.set(Attributes.LOCKED, false);
            card.moveTo(Region.IN_PLAY);
            player.attachView(card);
            game.checkContest(card);
            player.reconcile();
        });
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(permanent, "permanent is null");
        Objects.requireNonNull(newController, "newController is null");
        UUID previousControllerId = permanent.controllerId();
        if (newController.id().equals(previousControllerId)) {
            return;
        }
        if (permanent.optionalBoolean(Attributes.DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE, false)) {
            permanent.set(Attributes.DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE, (String) null);
            return;
        }
        boolean isHighMuseumTransfer = permanent.isInPlay()
                && !permanent.isAnyContested()
                && "100926".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, permanent);
        PlayerView previousController = previousControllerId != null
                ? game.view().player(previousControllerId)
                : null;
        boolean wasAttachedToMinion = permanent.attachedTo()
                .filter(oldHost -> !oldHost.id().equals(previousControllerId)
                        && isMinion().test(game, oldHost))
                .isPresent();
        boolean isLocationPerm = isLocationPermanent().test(game, permanent);
        permanent.attachedTo().ifPresent(oldHost -> {
            oldHost.detachView(permanent);
            if (!oldHost.id().equals(previousControllerId)) {
                oldHost.reconcile();
            }
        });
        if (previousController != null) {
            previousController.detachView(permanent);
        }
        permanent.set(Attributes.CONTROLLER, newController.id());
        // Transfer attachments controlled by the previous controller (equipment/retainers/etc.)
        // while preserving third-party curses/trophies controlled by other Methuselahs.
        if (previousControllerId != null) {
            for (View att : List.copyOf(permanent.attachedViews())) {
                if (previousControllerId.equals(att.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    att.set(Attributes.CONTROLLER, newController.id());
                    game.checkContest(att);
                    att.syncProvidedGameActions();
                }
            }
        }
        // Storage Annex (101877) [LSJ 20001031] [PIB 20121220]: transfer controller of REMOVED stored cards.
        if ("101877".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))) {
            game.views()
                    .filter(v -> permanent.id().equals(v.optionalId(Attributes.ATTACHED_TO).orElse(null))
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED)
                    .forEach(stored -> stored.set(Attributes.CONTROLLER, newController.id()));
        }
        Region currentRegion = permanent.optionalEnum(Attributes.REGION, Region.class, null);
        boolean isMinionCard = isMinion().test(game, permanent);
        if (!isMinionCard || (currentRegion != Region.READY && currentRegion != Region.TORPOR)) {
            permanent.moveTo(isMinionCard ? Region.READY : Region.IN_PLAY);
        }
        if (wasAttachedToMinion && isLocationPerm) {
            // [RTR 19980623]: A location attached to a minion (e.g., Secure Haven) must be relocated
            // onto a ready minion controlled by the new controller, or burned if none exist.
            Optional<View> newHost = game.views()
                    .filter(v -> newController.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isMinion().test(game, v)
                            && isReady().test(game, v)
                            && !v.isAnyContested())
                    .findFirst();
            if (newHost.isPresent()) {
                newHost.get().attachView(permanent);
            } else {
                StandardGameActions.burnPermanentToAshHeap(game, permanent);
                if (previousController != null) {
                    previousController.reconcile();
                }
                newController.reconcile();
                return;
            }
        } else {
            newController.attachView(permanent);
        }
        game.checkContest(permanent);
        if (isMinionCard) {
            game.checkTitleContest(permanent);
        }
        permanent.syncProvidedGameActions();
        if (isHighMuseumTransfer) {
            // High Museum of Art, Atlanta (100926): previous controller burns 4 pool, new controller gains 4 pool.
            if (previousController != null && !previousController.isOusted()) {
                StandardGameActions.payPool(game, previousController, 4);
                net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
            }
            if (!newController.isOusted() && permanent.isInPlay() && !permanent.isAnyContested()) {
                newController.set(Attributes.POOL, newController.pool() + 4);
            }
        }
        if (previousController != null) {
            previousController.reconcile();
        }
        newController.reconcile();
        // The Rack (101536): when its controller changes, the new controller chooses a ready vampire they control.
        if ("101536".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))
                && permanent.isInPlay()
                && !permanent.isAnyContested()
                && !newController.isOusted()) {
            permanent.set(Attributes.TARGET_MINION, (UUID) null);
            permanent.clearUsedThisTurn();
            List<UUID> readyVamps = game.views()
                    .filter(v -> newController.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> isReady().and(isVampire()).test(game, v))
                    .map(View::id)
                    .toList();
            if (!readyVamps.isEmpty()) {
                if (game.gameActionDefinitions().findById("101536:choose_target").isPresent()) {
                    StandardGameActions.openFollowUpPrompt(
                            game, "101536:choose_target", newController.id(), permanent.id(), null);
                } else {
                    permanent.set(Attributes.TARGET_MINION, readyVamps.getFirst());
                }
            }
        }
        // Tomb of Rameses III (101987): when its controller changes, new controller chooses an uncontrolled vampire.
        if ("101987".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null))
                && permanent.isInPlay()
                && !permanent.isAnyContested()
                && !newController.isOusted()) {
            permanent.set(Attributes.TOMB_RAMESES_TARGET, (UUID) null);
            if (game.gameActionDefinitions().findById("101987:choose_target").isPresent()
                    && game.views().anyMatch(v -> newController.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                    && isVampire().test(game, v))) {
                StandardGameActions.openFollowUpPrompt(
                        game, "101987:choose_target", newController.id(), permanent.id(), null);
            }
        }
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
                .inPlayProvidedAbility()
                .action(ActionDefinition.builder()
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_CARD))
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .or(() -> action.sourceCardId())
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> target.isInPlay() && !target.isAnyContested())
                                .ifPresent(target -> StandardGameActions.burnPermanentToAshHeap(game, target))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an uncontested card in play to burn")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(
                                        actionView.game(), v)
                                        && Optional.of(cardId).equals(v.optionalString(Attributes.CARD_ID)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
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
     * Creates a structured {@link EntityChoiceArgument} selecting an in-play location permanent
     * controlled by a Methuselah other than the acting player (used by {@code Dominate Kine}).
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_CARD}
     */
    public static EntityChoiceArgument stealLocationTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an in-play location to steal")
                .targetActionLabel(net.vekn.vtes.client.ClientLocalizedText.of("targetAction.steal", "Steal"))
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(actionView -> {
                    UUID actingControllerId = actionView.controllerId();
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> CardRequirements.isLocationPermanent().test(game, v)
                                    && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a ready ally controlled by a
     * Methuselah other than the acting player.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument stealAllyTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready ally to steal")
                .targetActionLabel(net.vekn.vtes.client.ClientLocalizedText.of("targetAction.steal", "Steal"))
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    UUID actingControllerId = actionView.controllerId();
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isAnyContested()
                                    && isAlly().test(game, v)
                                    && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && !game.wouldSelfContest(actingControllerId, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting an in-play retainer attached to
     * a vampire other than the acting vampire.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_CARD}
     */
    public static EntityChoiceArgument stealRetainerTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an in-play retainer to steal")
                .targetActionLabel(net.vekn.vtes.client.ClientLocalizedText.of("targetAction.steal", "Steal"))
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(actionView -> {
                    UUID actingSubjectId = actionView.subjectId().orElse(null);
                    UUID actingControllerId = actionView.controllerId();
                    View actor = actingSubjectId != null && actionView.game().hasView(actingSubjectId)
                            ? actionView.game().getView(actingSubjectId)
                            : null;
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> isRetainerOnOtherVampire(game, v, actingSubjectId)
                                    && !game.wouldSelfContest(actingControllerId, v)
                                    && (actor == null
                                    || net.vekn.vtes.cards.library.LibraryCardSupport.canReceiveEquipmentOrRetainer(
                                    game, v, actor)))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a vampire in
     * {@link Region#READY} or {@link Region#TORPOR} other than the acting vampire.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument otherVampireInPlayTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose another vampire in play")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.TORPOR)
                .candidates(actionView -> {
                    UUID actingSubjectId = actionView.subjectId().orElse(null);
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> {
                                Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                                return !v.id().equals(actingSubjectId)
                                        && (reg == Region.READY || reg == Region.TORPOR)
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v);
                            })
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a non-ousted Methuselah other
     * than the acting player.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_PLAYER}
     */
    public static EntityChoiceArgument otherMethuselahTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .description("Choose another Methuselah")
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    UUID ctrlId = actionView.controllerId();
                    return actionView.game().view().players().stream()
                            .filter(p -> !p.isOusted() && !ctrlId.equals(p.id()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a ready minion controlled by
     * the acting player's prey with at least 1 blood or life.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument preyMinionWithBloodOrLifeTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready minion controlled by your prey")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    PlayerView actorPlayer = game.view().player(actionView.controllerId());
                    if (actorPlayer.prey() == null) {
                        return List.of();
                    }
                    UUID preyId = actorPlayer.prey().id();
                    return game.views()
                            .filter(v -> isPreyMinionWithBloodOrLife(game, v, preyId))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting any uncontested in-play minion
     * (ready or in torpor).
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument attachToAnyMinionTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready minion in play")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isAnyContested()
                                    && isMinion().test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting an Ally card in any player's
     * {@link Region#ASH_HEAP}.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_CARD}
     */
    public static EntityChoiceArgument allyInAnyAshHeapTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an ally card in any ash heap")
                .entityTypes(EntityType.CARD)
                .regions(Region.ASH_HEAP)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> isAllyInAshHeap(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting either the acting vampire or a
     * ready Zombie ally controlled by the acting player (used by {@code Putrescent Sustenance}).
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument putrescentBeneficiaryTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose the acting vampire or a ready Zombie ally you control")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID subjectId = actionView.subjectId().orElse(null);
                    UUID controllerId = actionView.controllerId();
                    return game.views()
                            .filter(v -> v.id().equals(subjectId)
                                    || (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isAnyContested()
                                    && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && isAlly().test(game, v)
                                    && isZombieSubtype(v)))
                            .map(View::id)
                            .toList();
                })
                .build();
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
     * Transfers control of an in-play ally to {@code newController}, preserving its
     * current region, life, and locked state, checking contest status, and
     * reconciling both the previous and new controllers.
     *
     * @param game          the game instance, may be {@code null}
     * @param ally          the ally view being stolen, may be {@code null}
     * @param newController the player gaining control, may be {@code null}
     */
    public static void transferAllyControl(Game game, View ally, PlayerView newController) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(ally, "ally is null");
        Objects.requireNonNull(newController, "newController is null");
        UUID previousControllerId = ally.controllerId();
        PlayerView previousController = game.view().player(previousControllerId);
        ally.set(Attributes.CONTROLLER, newController.id());
        if (previousControllerId != null) {
            for (View att : List.copyOf(ally.attachedViews())) {
                if (previousControllerId.equals(att.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    att.set(Attributes.CONTROLLER, newController.id());
                    game.checkContest(att);
                    att.syncProvidedGameActions();
                }
            }
        }
        game.checkContest(ally);
        ally.syncProvidedGameActions();
        if (previousController != null && !previousController.id().equals(newController.id())) {
            previousController.reconcile();
        }
        newController.reconcile();
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a {@link Region#READY} ally
     * controlled by a Methuselah other than the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> stealAllyTargetValidator() {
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
                    .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isAnyContested()
                            && isAlly().test(actionView.game(), v)
                            && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !actionView.game().wouldSelfContest(actingControllerId, v));
        };
    }

    /**
     * Usability predicate checking whether any {@link Region#READY} ally
     * controlled by another Methuselah exists in play.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherPlayerAlly() {
        return (game, subject) -> game != null && subject != null && game.views()
                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isAlly().test(game, v)
                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && !game.wouldSelfContest(subject.controllerId(), v));
    }

    /**
     * Transfers control of an in-play retainer to {@code newController} and
     * attaches it to {@code newHostMinion}, preserving its region and life,
     * checking contest status, and reconciling affected players.
     *
     * @param game          the game instance, may be {@code null}
     * @param retainer      the retainer view being stolen, may be {@code null}
     * @param newHostMinion the minion gaining the retainer, may be {@code null}
     * @param newController the player gaining control, may be {@code null}
     */
    public static void transferRetainerControl(
            Game game,
            View retainer,
            View newHostMinion,
            PlayerView newController) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(retainer, "retainer is null");
        Objects.requireNonNull(newHostMinion, "newHostMinion is null");
        Objects.requireNonNull(newController, "newController is null");
        if (!net.vekn.vtes.cards.library.LibraryCardSupport.canReceiveEquipmentOrRetainer(
                game, retainer, newHostMinion)) {
            return;
        }
        UUID previousControllerId = retainer.controllerId();
        PlayerView previousController = game.view().player(previousControllerId);
        retainer.attachedToId()
                .map(game::getView)
                .ifPresent(prevHost -> prevHost.detachView(retainer));
        retainer.set(Attributes.CONTROLLER, newController.id());
        newHostMinion.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        if (previousController != null && !previousController.id().equals(newController.id())) {
            previousController.reconcile();
        }
        newController.reconcile();
    }

    /**
     * Validates that {@code TARGET_CARD} refers to a {@link Region#IN_PLAY}
     * retainer attached to a vampire other than the acting vampire.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> stealRetainerTargetValidator() {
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
            UUID actingSubjectId = actionView.subjectId().orElse(null);
            UUID actingControllerId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> isRetainerOnOtherVampire(actionView.game(), v, actingSubjectId)
                            && !actionView.game().wouldSelfContest(actingControllerId, v));
        };
    }

    /**
     * Usability predicate checking whether any {@link Region#IN_PLAY} retainer is
     * attached to a vampire other than {@code subject}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasRetainerOnAnotherVampire() {
        return (game, subject) -> game != null && subject != null && game.views()
                .anyMatch(v -> isRetainerOnOtherVampire(game, v, subject.id())
                        && !game.wouldSelfContest(subject.controllerId(), v)
                        && net.vekn.vtes.cards.library.LibraryCardSupport.canReceiveEquipmentOrRetainer(
                        game, v, subject));
    }

    private static boolean isRetainerOnOtherVampire(Game game, View view, UUID actingSubjectId) {
        if (game == null || view == null || !view.isInPlay() || view.isAnyContested()) {
            return false;
        }
        boolean isRetainerCard = view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Retainer".equals(card.get(Card.TYPE)))
                .orElse(false);
        if (!isRetainerCard) {
            return false;
        }
        return view.attachedToId()
                .flatMap(hostId -> game.views().filter(h -> hostId.equals(h.id())).findFirst())
                .filter(host -> !host.id().equals(actingSubjectId)
                        && !host.isAnyContested()
                        && isVampire().test(game, host))
                .isPresent();
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a vampire in
     * {@link Region#READY} or {@link Region#TORPOR} other than the acting vampire.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> otherVampireInPlayTargetValidator() {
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
            UUID actingSubjectId = actionView.subjectId().orElse(null);
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> {
                        Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                        return !v.id().equals(actingSubjectId)
                                && (reg == Region.READY || reg == Region.TORPOR)
                                && isVampire().test(actionView.game(), v);
                    });
        };
    }

    /**
     * Usability predicate checking whether any vampire other than {@code subject}
     * is in {@link Region#READY} or {@link Region#TORPOR}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherVampireInPlay() {
        return (game, subject) -> game != null && subject != null && game.views()
                .anyMatch(v -> {
                    Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return !v.id().equals(subject.id())
                            && (reg == Region.READY || reg == Region.TORPOR)
                            && !v.isAnyContested()
                            && isVampire().test(game, v);
                });
    }

    /**
     * Validates that {@code TARGET_PLAYER} refers to a non-ousted Methuselah
     * other than the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_PLAYER}
     */
    public static BiPredicate<GameActionView, String> otherMethuselahTargetValidator() {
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
            if (targetId.equals(actionView.controllerId())) {
                return false;
            }
            PlayerView target = actionView.game().view().players().stream()
                    .filter(p -> targetId.equals(p.id()))
                    .findFirst()
                    .orElse(null);
            return target != null && !target.isOusted();
        };
    }

    /**
     * Resolves {@code Rewilding}: burns the targeted location permanent to its
     * owner's ash heap and burns 2 pool from its controller.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    /**
     * Returns an argument selecting any in-play uncontested location permanent to burn
     * (including locations controlled by the acting player per {@code [LSJ 20090324]}).
     *
     * @return location-burn {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument burnAnyLocationTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an in-play location to burn")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY, Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> CardRequirements.isLocationPermanent().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Resolves {@code Rewilding}: revalidates the targeted location permanent, burns it via
     * {@link StandardGameActions#burnPermanentToAshHeap}, and burns 2 pool from its controller.
     *
     * @param game   the game instance, must not be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveRewildingAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(loc -> CardRequirements.isLocationPermanent().test(game, loc))
                .ifPresent(loc -> {
                    UUID ctrlId = loc.optionalId(Attributes.CONTROLLER).orElse(null);
                    String locName = loc.optionalCard().map(Card::name).orElse("location");
                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                    if (ctrlId != null) {
                        PlayerView ctrl = game.view().player(ctrlId);
                        if (ctrl != null && !ctrl.isOusted()) {
                            payPool(game, ctrl, 2);
                        }
                    }
                    game.view().appendCurrentActionLogDetail("Burned " + locName + " and 2 pool from controller");
                    game.reconcile();
                });
    }

    /**
     * Resolves a pool-steal action (such as {@code Line Brawl [cel]}), burning
     * {@code amount} pool from the targeted Methuselah and adding {@code amount}
     * pool to the acting player.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     * @param amount number of pool to steal
     */
    public static void resolveStealPoolAction(Game game, ActionView action, int amount) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (amount <= 0) {
            return;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        PlayerView actor = action.actingPlayer();
        if (targetOpt.isEmpty() || actor.isOusted()) {
            return;
        }
        PlayerView target = targetOpt.get();
        payPool(game, target, amount);
        actor.set(Attributes.POOL, actor.optionalInteger(Attributes.POOL, 0) + amount);
    }

    /**
     * Resolves {@code Vast Wealth}: scans the acting player's library top-down for
     * the first
     * {@code Equipment} card, pays its blood/pool cost if affordable, equips it
     * onto the acting
     * minion, and shuffles the remaining library.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing Vast Wealth equip action, must not be {@code null}
     */
    private static final java.util.Set<String> VAST_WEALTH_SINGLE_PER_MINION_IDS = java.util.Set.of(
            "100024", "100060", "100741", "100743", "101049", "101073", "101081");

    public static void resolveVastWealthEquip(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        PlayerView player = action.actingPlayer();
        View actor = action.actingMinion();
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
            boolean isLocationEquip = card.isLocation();
            boolean isVehicleCard = Boolean.parseBoolean(card.get(Card.VEHICLE));
            boolean alreadyHasVehicle = isVehicleCard && actor.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && att.optionalCard()
                            .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                            .orElse(false));
            boolean forbiddenByAnachronism = actor.booleanValue(
                    Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                    && StandardCardFollowUpActions.isRangedWeaponOtherThanIvoryBow(card);
            boolean minionForbidsEquip = actor.booleanValue(
                    Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                    || (!isLocationEquip && (actor.booleanValue(
                    Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                    || "102326".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))));
            boolean duplicateSinglePerMinion = VAST_WEALTH_SINGLE_PER_MINION_IDS.contains(card.id())
                    && !CardRequirements.notHasAttachedCard(card.id()).test(game, actor);
            List<GameActionDefinition> equipDefs = card.gameActions(game)
                    .filter(def -> def.type() == GameActionType.ACTION
                            && game.actionDefinitions().findById(def.id())
                            .map(ad -> ad.actionKind() == ActionKind.EQUIP)
                            .orElse(false))
                    .toList();
            boolean meetsRequirements = equipDefs.isEmpty()
                    || equipDefs.stream().anyMatch(def -> def.isAssignable(game, actor));
            boolean legallyEquippable = !alreadyHasVehicle
                    && !forbiddenByAnachronism
                    && !minionForbidsEquip
                    && !duplicateSinglePerMinion
                    && meetsRequirements;
            if (!legallyEquippable) {
                // [TOM 19950407]: Equipment that cannot legally be placed on the minion is burned without cost.
                foundEquipment.moveTo(Region.ASH_HEAP);
            } else {
                int printedBlood = parseCardStat(card, Card.BLOOD_COST, 0);
                int printedPool = parseCardStat(card, Card.POOL_COST, 0);
                int printedConviction = parseCardStat(card, Card.CONVICTION_COST, 0);
                net.vekn.vtes.effects.CardCostCalculator.EffectiveCost effective =
                        net.vekn.vtes.effects.CardCostCalculator.effectiveCost(
                                new net.vekn.vtes.effects.CostModifier.CostContext(
                                        game,
                                        card,
                                        foundEquipment,
                                        GameActionType.ACTION,
                                        actor,
                                        player,
                                        null,
                                        printedBlood,
                                        printedPool,
                                        0,
                                        0,
                                        printedConviction,
                                        0,
                                        equipDefs.isEmpty() ? null : equipDefs.getFirst()));
                boolean canPayBlood = effective.bloodCost() <= 0
                        || actor.optionalInteger(Attributes.BLOOD, 0) >= effective.bloodCost();
                boolean canPayPool = effective.poolCost() <= 0 || player.pool() >= effective.poolCost();
                boolean canPayConviction = effective.convictionCost() <= 0
                        || actor.optionalInteger(Attributes.CONVICTION, 0) >= effective.convictionCost();
                if (canPayBlood && canPayPool && canPayConviction) {
                    // [RTR 19941109] [RTR 20010711]: Paying for the equipment found is mandatory;
                    // if paying pool ousts the Methuselah, they are ousted.
                    if (effective.bloodCost() > 0) {
                        payBlood(actor, effective.bloodCost());
                    }
                    if (effective.poolCost() > 0) {
                        payPool(game, player, effective.poolCost());
                        net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
                    }
                    if (effective.convictionCost() > 0) {
                        payConviction(actor, effective.convictionCost());
                    }
                    foundEquipment.moveTo(Region.IN_PLAY);
                    actor.attachView(foundEquipment);
                    StandardCardFollowUpActions.applyPreContestEquipEffects(game, player, foundEquipment);
                    game.checkContest(foundEquipment);
                } else {
                    // Unaffordable equipment is burned without paying any cost.
                    foundEquipment.moveTo(Region.ASH_HEAP);
                }
            }
        }
        player.reconcile();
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
        applyNonCombatAggravatedDamage(game, null, vampire, amount);
    }

    /**
     * Applies non-combat aggravated damage from an optional {@code damageSource} to {@code vampire},
     * honoring {@link net.vekn.vtes.effects.CombatModifier#isImmuneToSourceDamage(Game, View, View)}
     * (e.g., {@code Carolina Vález} {@code [ANK 20210228]} / {@code [LSJ 20010627]}).
     *
     * @param game         current game instance, must not be null
     * @param damageSource entity inflicting the damage, may be null
     * @param vampire      target vampire view, must not be null
     * @param amount       positive damage amount
     */
    public static void applyNonCombatAggravatedDamage(Game game, View damageSource, View vampire, int amount) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(vampire, "vampire is null");
        if (amount <= 0) {
            return;
        }
        if (damageSource != null
                && net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(game, vampire, damageSource)) {
            return;
        }
        Region region = vampire.optionalEnum(Attributes.REGION, Region.class, null);
        if (region != Region.READY && region != Region.TORPOR) {
            return;
        }
        // Heart of Darkness (100902) converts non-combat aggravated damage into normal damage.
        boolean treatsAggAsNormal = !vampire.isAnyContested()
                && vampire.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "100902".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (treatsAggAsNormal) {
            inflictNonCombatDamage(game, damageSource, vampire, amount, false);
            return;
        }
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        boolean wounded = (region == Region.TORPOR);
        for (int i = 0; i < amount; i++) {
            if (!wounded) {
                wounded = true;
                if (blood > 0) {
                    blood--;
                    vampire.set(Attributes.BLOOD, blood);
                }
                game.queue().push(Events.changeMinionRegion(
                        vampire.id(), Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
            } else if (blood > 0) {
                blood--;
                vampire.set(Attributes.BLOOD, blood);
            } else {
                vampire.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        vampire.id(), Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
                return;
            }
        }
        CombatView.addMasochismRushCounters(game, vampire, amount);
    }

    /**
     * Inflicts non-combat damage from {@code damageSource} onto {@code target} (vampire, ally, or
     * imbued), honoring {@link net.vekn.vtes.effects.CombatModifier#isImmuneToSourceDamage(Game, View, View)}
     * before applying normal or aggravated damage.
     *
     * @param game         current game instance, must not be null
     * @param damageSource entity inflicting the damage, may be null
     * @param target       target minion view, must not be null
     * @param amount       positive damage amount
     * @param aggravated   {@code true} for aggravated damage
     */
    public static void inflictNonCombatDamage(
            Game game, View damageSource, View target, int amount, boolean aggravated) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(target, "target is null");
        if (amount <= 0) {
            return;
        }
        if (damageSource != null
                && net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(game, target, damageSource)) {
            return;
        }
        // Charnas the Imp (100335) [LSJ 20010627]: immune to non-combat damage from its employer.
        if (damageSource != null
                && target.isInPlay()
                && !target.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, target)
                && "100335".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && target.attachedToId().map(damageSource.id()::equals).orElse(false)) {
            return;
        }
        // Ilomba (100956) [ANK 20180525]: non-combat damage redirects to ready uncontested host.
        if (target.isInPlay()
                && !target.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, target)
                && target.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.HOST_TAKES_RETAINER_LOSS)))
                .orElse(false)
                && target.attachedTo().isPresent()) {
            View host = target.attachedTo().get();
            if (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !host.isAnyContested()) {
                boolean isVamp = CardRequirements.isVampire().test(game, host);
                if (isVamp) {
                    int cur = host.optionalInteger(Attributes.BLOOD, 0);
                    if (cur >= amount) {
                        host.set(Attributes.BLOOD, cur - amount);
                    } else {
                        host.set(Attributes.BLOOD, 0);
                        StandardGameActions.burnPermanentToAshHeap(game, host);
                    }
                } else {
                    int cur = host.optionalInteger(Attributes.LIFE, 0);
                    int next = Math.max(0, cur - amount);
                    host.set(Attributes.LIFE, next);
                    if (next <= 0) {
                        boolean isImbued = host.optionalCard().map(Card::isImbued).orElse(false);
                        if (isImbued) {
                            game.queue().push(Events.changeMinionRegion(
                                    host.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
                        } else {
                            StandardGameActions.burnPermanentToAshHeap(game, host);
                        }
                    }
                }
                return;
            }
        }
        if (!aggravated
                && !target.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, target)
                && (target.booleanValue(Attributes.IMMUNE_TO_NON_AGGRAVATED, false).value()
                || target.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                .orElse(false))) {
            return;
        }
        // Remnant of the Endless Storm (101600): cap each damaging effect to at most 2 damage.
        if (!target.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, target)
                && "101600".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && amount > 2) {
            amount = 2;
        }
        if (aggravated && CardRequirements.isVampire().test(game, target)) {
            applyNonCombatAggravatedDamage(game, damageSource, target, amount);
            return;
        }
        if (CardRequirements.isVampire().test(game, target)) {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (amount > blood) {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            } else {
                payBlood(target, amount);
            }
            CombatView.addMasochismRushCounters(game, target, amount);
        } else {
            int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, life);
            if (life <= 0) {
                if (!CardRequirements.isMinion().test(game, target)) {
                    StandardGameActions.burnPermanentToAshHeap(game, target);
                } else {
                    boolean isImbued = target.optionalCard().map(Card::isImbued).orElse(false);
                    game.queue().push(Events.changeMinionRegion(
                            target.id(), isImbued ? Region.INCAPACITATED : Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                }
            }
        }
    }

    static GameActionDefinition gameOfMalkavChoose() {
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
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
                PlayerView pv = game.view().player(pid);
                if (!pv.isOusted()) {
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
                            new int[]{Integer.parseInt(vals[0].trim()), Integer.parseInt(vals[1].trim())});
                }
            }
        }
        return result;
    }

    /**
     * Resolves {@code Deep Song [ANI]}: locks the targeted ready vampire and
     * opens combat with the target vampire treated as the acting minion and the
     * {@code Deep Song} vampire as the defending minion.
     *
     * @param game   the current game instance, must not be null
     * @param action the resolved action view, must not be null
     */
    public static void resolveDeepSongSuperiorAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(action, "ActionView is null");
        TraceContext context = TraceContext.of(game, "StandardGameActions.resolveDeepSongSuperiorAction")
                .argument("action", action)
                .enter();
        UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION)
                .or(() -> action.optionalId(Attributes.TARGET))
                .orElse(null);
        if (targetMinionId == null || !game.hasView(targetMinionId)) {
            context.leave();
            return;
        }
        View targetVampire = game.getView(targetMinionId);
        // [ANK 20200702] [ANK 20210124]: If the target left READY or gained frenzy immunity before
        // resolution, both lock and enter-combat fizzle simultaneously with no effect.
        if (!isVampire().test(game, targetVampire)
                || targetVampire.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || targetVampire.isAnyContested()
                || !canBeAffectedByFrenzy().test(game, targetVampire)) {
            context.leave();
            return;
        }
        targetVampire.set(Attributes.LOCKED, true);
        CombatView.createFromAction(game, action, targetMinionId, action.actingMinionId(), false);
        context.leave();
    }

    /**
     * Creates the {@link GameActionDefinition} allowing a Tzimisce vampire that
     * landed a successful {@code Fiendish Tongue} bleed this turn to burn 1 blood
     * during {@link Phase#DISCARD} to unlock.
     *
     * @return the {@code Fiendish Tongue} discard-phase unlock definition
     */
    public static GameActionDefinition fiendishTongueUnlock() {
        return GameActionDefinitionBuilder.create(FIENDISH_TONGUE_UNLOCK)
                .name("Fiendish Tongue: Unlock")
                .use()
                .assignable(allOf(isVampire(), hasClan(Clan.TZIMISCE)))
                .usable((game, subject) -> game != null && subject != null
                        && game.view().phase() == Phase.DISCARD
                        && subject.controllerId().equals(game.view().activePlayerId())
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !subject.isAnyContested()
                        && subject.optionalBoolean(Attributes.LOCKED, false)
                        && subject.optionalBoolean(Attributes.FIENDISH_TONGUE_UNLOCK_READY, false)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(vamp -> {
                    payBlood(vamp, 1);
                    vamp.set(Attributes.LOCKED, false);
                    vamp.set(Attributes.FIENDISH_TONGUE_UNLOCK_READY, (String) null);
                }))
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Propaganda [PRE]} prompting the target Methuselah to lock one of
     * their ready, unlocked minions.
     *
     * @return the {@code Propaganda [PRE]} lock-minion definition
     */
    public static GameActionDefinition propagandaLockMinion() {
        return GameActionDefinitionBuilder.create(PROPAGANDA_LOCK_MINION)
                .name("Propaganda: Lock a Ready Unlocked Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready unlocked minion you control to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            UUID choosingPlayerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> choosingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isAnyContested()
                                            && !v.optionalBoolean(Attributes.LOCKED, false)
                                            && isMinion().test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View minion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    minion.set(Attributes.LOCKED, true);
                    actionView.optionalId(Attributes.ACTION).ifPresent(parentId -> {
                        game.views()
                                .filter(v -> parentId.equals(v.id()))
                                .filter(ActionView.class::isInstance)
                                .map(ActionView.class::cast)
                                .findFirst()
                                .ifPresent(parent -> parent.set(Attributes.PROPAGANDA_LOCK_DONE, true));
                        game.queue().push(Events.resolveAction(parentId));
                    });
                })
                .build();
    }

    /**
     * Resolves {@code Propaganda [PRE]}: resolves the bleed, then if the target
     * Methuselah controls any ready, unlocked minion, opens a prompt for the
     * target Methuselah to choose which one to lock.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolvePropagandaSuperiorAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.PROPAGANDA_LOCK_DONE, false)) {
            return;
        }
        resolveBleedAction(game, action);
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        if (targetOpt.isEmpty()) {
            return;
        }
        PlayerView target = targetOpt.get();
        boolean hasReadyUnlocked = game.views()
                .anyMatch(v -> target.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && isMinion().test(game, v));
        if (hasReadyUnlocked) {
            openFollowUpPrompt(game, PROPAGANDA_LOCK_MINION, target.id(), target.id(), action.id());
        }
    }

    /**
     * Resolves {@code Tier of Souls}: steals 1 blood or life from the targeted
     * minion controlled by the acting player's prey, and at superior attaches
     * {@code Tier of Souls} to the acting vampire if they do not already have one.
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} for {@code [ANI]}, {@code false} for
     *                 {@code [ani]}
     */
    public static void resolveTierOfSoulsAction(Game game, ActionView action, boolean superior) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion();
        PlayerView prey = action.actingPlayer().prey();
        Optional<View> targetOpt = action.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !t.isAnyContested()
                        && prey != null && !prey.isOusted()
                        && prey.id().equals(t.optionalId(Attributes.CONTROLLER).orElse(null)));
        if (targetOpt.isEmpty()) {
            return;
        }
        View target = targetOpt.get();
        boolean stole = false;
        if (isVampire().test(game, target)) {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood > 0) {
                target.set(Attributes.BLOOD, blood - 1);
                stole = true;
            }
        } else if (isAlly().test(game, target)) {
            int life = target.optionalInteger(Attributes.LIFE, 0);
            if (life > 0) {
                int remaining = life - 1;
                target.set(Attributes.LIFE, remaining);
                stole = true;
                if (remaining <= 0) {
                    game.queue().push(Events.changeMinionRegion(
                            target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                }
            }
        }
        if (stole && actor.isInPlay() && !actor.isAnyContested()) {
            gainBloodCapped(actor, 1);
        }
        if (superior && actor.isInPlay() && !actor.isAnyContested()
                && !hasAttachedCard(actor, CARD_TIER_OF_SOULS)) {
            action.sourceCard().ifPresent(card -> {
                card.set(Attributes.CONTROLLER, actor.controllerId());
                card.moveTo(Region.IN_PLAY);
                actor.attachView(card);
                game.checkContest(card);
                card.syncProvidedGameActions();
                game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.of(
                        net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
                action.actingPlayer().reconcile();
                game.reconcile();
            });
        }
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a {@link Region#READY}
     * minion controlled by the acting player's prey with at least 1 blood or life.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> preyMinionWithBloodOrLifeTargetValidator() {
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
            PlayerView actorPlayer = actionView.game().view().player(actionView.controllerId());
            if (actorPlayer.prey() == null) {
                return false;
            }
            UUID preyId = actorPlayer.prey().id();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> isPreyMinionWithBloodOrLife(actionView.game(), v, preyId));
        };
    }

    /**
     * Usability predicate checking whether the acting player's prey controls any
     * {@link Region#READY} minion with at least 1 blood or life.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasPreyMinionWithBloodOrLife() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            PlayerView actorPlayer = game.view().player(subject.controllerId());
            if (actorPlayer.prey() == null) {
                return false;
            }
            UUID preyId = actorPlayer.prey().id();
            return game.views().anyMatch(v -> isPreyMinionWithBloodOrLife(game, v, preyId));
        };
    }

    private static boolean isPreyMinionWithBloodOrLife(Game game, View v, UUID preyId) {
        if (v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        if (isVampire().test(game, v)) {
            return v.optionalInteger(Attributes.BLOOD, 0) > 0;
        }
        if (isAlly().test(game, v)) {
            return v.optionalInteger(Attributes.LIFE, 0) > 0;
        }
        return false;
    }

    /**
     * Counts the number of {@link Region#IN_PLAY} copies of {@code cardId}
     * currently controlled by {@code controllerId}.
     *
     * @param game         the current game instance, may be {@code null}
     * @param controllerId controller player UUID, may be {@code null}
     * @param cardId       card identifier to count, must not be null
     * @return count of controlled in-play copies
     */
    public static int countControlledInPlayCopies(Game game, UUID controllerId, String cardId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(controllerId, "controllerId is null");
        Objects.requireNonNull(cardId, "CardId is null");
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Checks all {@link Region#IN_PLAY} {@code Augury of Doom} cards and burns any
     * whose controller's prey is ousted or controls zero vampires in torpor.
     *
     * @param game the current game instance, may be {@code null}
     */
    public static void checkAuguryOfDoom(Game game) {
        Objects.requireNonNull(game, "game is null");
        List<View> auguries = game.views()
                .filter(v -> v.isInPlay()
                        && CARD_AUGURY_OF_DOOM.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View augury : auguries) {
            PlayerView ctrl = game.view().player(augury.controllerId());
            PlayerView prey = ctrl.prey();
            boolean preyHasTorpor = prey != null && !prey.isOusted()
                    && game.views().anyMatch(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                    && isVampire().test(game, v));
            if (!preyHasTorpor) {
                UUID ownerId = augury.optionalId(Attributes.OWNER).orElse(null);
                augury.moveTo(Region.ASH_HEAP);
                if (ownerId != null) {
                    game.view().player(ownerId).reconcile();
                }
                if (ctrl != null && !ctrl.id().equals(ownerId)) {
                    ctrl.reconcile();
                }
            }
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Hunting the Beast [AUS]} allowing the acting player to add 2 blood
     * to a Salubri in their uncontrolled region.
     *
     * @return the {@code Hunting the Beast [AUS]} add-blood definition
     */
    public static GameActionDefinition huntingTheBeastAddBlood() {
        return GameActionDefinitionBuilder.create(HUNTING_THE_BEAST_ADD_BLOOD)
                .name("Hunting the Beast: Add 2 Blood to Uncontrolled Salubri")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an uncontrolled Salubri vampire to add 2 blood")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(actionView -> {
                            UUID playerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                            && hasClan(Clan.SALUBRI).test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                })
                .build();
    }

    /**
     * Validates that {@code TARGET_MINION} refers to any uncontested
     * {@link Region#READY} minion (used by {@code Phantasmagoria}).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> attachToAnyMinionTargetValidator() {
        return minionTargetValidator(isReady());
    }

    /**
     * Usability predicate checking whether any uncontested {@link Region#READY}
     * minion exists in play.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasAnyReadyMinion() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v));
    }

    /**
     * Resolves {@code Phantasmagoria}: revalidates target, moves the card to {@link Region#IN_PLAY},
     * records its {@link Attributes#EFFECT_LEVEL}, attaches it to the targeted minion while keeping
     * control with the acting player, syncs provided actions, fires {@code CARD_ENTER_PLAY}, and
     * reconciles.
     *
     * @param game     the current game instance, must not be {@code null}
     * @param action   the ongoing action view, must not be {@code null}
     * @param superior {@code true} for {@code [PRE]}, {@code false} for {@code [pre]}
     */
    public static void resolvePhantasmagoriaAction(Game game, ActionView action, boolean superior) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Optional<View> cardOpt = action.sourceCard();
        Optional<View> targetOpt = action.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !t.isAnyContested()
                        && isMinion().test(game, t));
        if (cardOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        View card = cardOpt.get();
        View target = targetOpt.get();
        card.set(Attributes.CONTROLLER, action.actingPlayerId());
        card.setEffectLevel(superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR);
        card.moveTo(Region.IN_PLAY);
        target.attachView(card);
        game.checkContest(card);
        card.syncProvidedGameActions();
        game.reconcile();
        game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.of(
                net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
    }

    static void openFollowUpPrompt(
            Game game,
            String gameActionId,
            UUID controllerId,
            UUID subjectId,
            UUID parentActionId) {
        openFollowUpPrompt(game, gameActionId, controllerId, subjectId, parentActionId, Map.of());
    }

    static void openFollowUpPrompt(
            Game game,
            String gameActionId,
            UUID controllerId,
            UUID subjectId,
            UUID parentActionId,
            Map<String, String> extraAttributes) {
        UUID effectiveParentActionId = parentActionId != null
                ? parentActionId
                : game.view().currentAction()
                .filter(a -> a.state() == net.vekn.vtes.enums.ActionState.RESOLVING
                        && !a.optionalBoolean("actionBodyResolved", false))
                .map(View::id)
                .orElse(null);
        UUID parentLogId = null;
        if (effectiveParentActionId != null) {
            parentLogId = game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID).orElse(null);
        }
        if (parentLogId == null) {
            parentLogId = game.view().optionalId(Attributes.CURRENT_MASTER_LOG_ID)
                    .or(() -> game.view().currentGameAction()
                            .flatMap(ga -> ga.optionalId(Attributes.ACTION_LOG_ID)))
                    .or(() -> game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID))
                    .orElse(null);
        }
        UUID actionEntityId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(actionEntityId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, controllerId)
                .attribute(Attributes.CONTROLLER, controllerId)
                .attribute(Attributes.GAME_ACTION_ID, gameActionId)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0")
                .attribute(Attributes.SUBJECT, subjectId.toString());
        if (effectiveParentActionId != null) {
            builder.attribute(Attributes.ACTION, effectiveParentActionId.toString());
        }
        if (parentLogId != null) {
            builder.attribute(Attributes.PARENT_LOG_ID, parentLogId.toString());
        }
        if (extraAttributes != null) {
            extraAttributes.forEach(builder::attribute);
        }
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, actionEntityId);
        GameActionView promptView = game.getView(actionEntityId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
        game.reconcile();
    }

    /**
     * Resolves playing a {@code Fee Stake} card: moves it to
     * {@link Region#IN_PLAY}, attaches it to the acting Anarch vampire (granting
     * {@link Title#BARON} and the associated city), reconciles, and checks for
     * per-city title contesting.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveAttachFeeStakeAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Optional<View> cardOpt = action.sourceCard();
        if (cardOpt.isEmpty()) {
            return;
        }
        View card = cardOpt.get();
        View actor = action.actingMinion();
        card.set(Attributes.CONTROLLER, actor.controllerId());
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        card.syncProvidedGameActions();
        game.reconcile();
        game.checkTitleContest(actor);
    }

    /**
     * Creates the {@code +1} stealth political action provided by an in-play
     * {@code Fee Stake} card allowing vampires to call a referendum to burn it.
     *
     * @param cardId card identifier of the Fee Stake card, must not be null
     * @param city   city name of the Baron title, must not be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder feeStakeBurnPoliticalAction(String cardId, String city) {
        Objects.requireNonNull(cardId, "CardId is null");
        Objects.requireNonNull(city, "City is null");
        return GameActionDefinitionBuilder.create("fee_stake_burn:" + cardId)
                .name("Burn Fee Stake: " + city)
                .action(ActionDefinition.builder("fee_stake_burn:" + cardId)
                        .political()
                        .baseStealth(1))
                .political(ReferendumDefinition.builder()
                        .id("fee_stake_burn:" + cardId)
                        .resolvePassed((game, referendum) -> referendum.action()
                                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> a.optionalId(Attributes.PROVIDER)))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .or(() -> game.views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst())
                                .ifPresent(target -> StandardGameActions.burnPermanentToAshHeap(game, target))))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && cardId.equals(provider.optionalString(Attributes.CARD_ID).orElse(null))
                        && provider.attachedTo()
                        .filter(host -> host.isInPlay()
                                && !host.isAnyContested()
                                && !host.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .isPresent());
    }

    /**
     * Adds {@code amount} corruption counters belonging to {@code placingPlayerId}
     * onto {@code minion}.
     *
     * @param minion          the target minion view, may be {@code null}
     * @param placingPlayerId player UUID placing the counters, may be {@code null}
     * @param amount          number of counters to add (positive)
     */
    public static void addCorruptionCounter(View minion, UUID placingPlayerId, int amount) {
        if (minion == null || placingPlayerId == null || amount <= 0) {
            return;
        }
        Map<UUID, Integer> map = parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""));
        map.merge(placingPlayerId, amount, Integer::sum);
        String serialized = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        minion.set(Attributes.CORRUPTION_COUNTERS, serialized.isEmpty() ? null : serialized);
        // Per [PIB 20141026-2], if a minion gains a corruption counter during polling after casting
        // votes/ballots AGAINST a referendum forbidding corrupted minions from voting against (e.g.,
        // Khay'tall, Snake of Eden), cancel their cast votes/ballots and force them to abstain.
        Game game = minion.game();
        if (game != null) {
            game.view().currentReferendum().ifPresent(ref -> {
                if (net.vekn.vtes.effects.ReferendumModifier.isMinionForbiddenFromVotingAgainst(game, ref, minion)
                        && ref.primaryVoteSideOfMinion(minion.id()) == net.vekn.vtes.enums.VoteSide.AGAINST) {
                    ref.cancelMinionVotesAndAbstain(minion.id(), "Corruption counter");
                }
            });
        }
    }

    /**
     * Returns the number of corruption counters placed on {@code minion} by
     * {@code placingPlayerId}.
     *
     * @param minion          the minion view, may be {@code null}
     * @param placingPlayerId player UUID, may be {@code null}
     * @return corruption counter count
     */
    public static int corruptionCounters(View minion, UUID placingPlayerId) {
        if (minion == null || placingPlayerId == null) {
            return 0;
        }
        return parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""))
                .getOrDefault(placingPlayerId, 0);
    }

    /**
     * Burns {@code amount} corruption counters placed by {@code placingPlayerId}
     * from {@code minion} if at least that many are present.
     *
     * @param minion          the target minion view, may be {@code null}
     * @param placingPlayerId player UUID who placed the counters, may be {@code null}
     * @param amount          positive number of counters to burn
     * @return {@code true} if {@code amount} counters were burned; {@code false} otherwise
     */
    public static boolean burnCorruptionCounters(View minion, UUID placingPlayerId, int amount) {
        if (minion == null || placingPlayerId == null || amount <= 0) {
            return false;
        }
        Map<UUID, Integer> map = parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""));
        int current = map.getOrDefault(placingPlayerId, 0);
        if (current < amount) {
            return false;
        }
        int remaining = current - amount;
        if (remaining <= 0) {
            map.remove(placingPlayerId);
        } else {
            map.put(placingPlayerId, remaining);
        }
        String serialized = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        minion.set(Attributes.CORRUPTION_COUNTERS, serialized.isEmpty() ? null : serialized);
        // Rise of the Fallen (101638): record Methuselah burning corruption counters during current action.
        Game g = minion.game();
        if (g != null && g.hasView(g.id())) {
            g.view().currentAction().ifPresent(act -> {
                String existing = act.optionalString(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS).orElse("");
                String tok = placingPlayerId.toString();
                if (existing.isBlank()) {
                    act.set(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS, tok);
                } else if (!Arrays.asList(existing.split(",")).contains(tok)) {
                    act.set(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS, existing + "," + tok);
                }
            });
        }
        return true;
    }

    private static Map<UUID, Integer> parsePlayerCountMap(String raw) {
        Map<UUID, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            int sep = trimmed.indexOf(':');
            if (sep <= 0 || sep >= trimmed.length() - 1) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed.substring(0, sep));
                int val = Integer.parseInt(trimmed.substring(sep + 1));
                if (val > 0) {
                    result.put(id, val);
                }
            } catch (IllegalArgumentException ignored) {
                // ignore malformed entry
            }
        }
        return result;
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code The Platinum Protocol [pro]} prompting the acting player to put 1
     * corruption counter on a minion controlled by the target Methuselah.
     *
     * @return the {@code The Platinum Protocol [pro]} corruption definition
     */
    public static GameActionDefinition platinumProtocolCorrupt() {
        return GameActionDefinitionBuilder.create(PLATINUM_PROTOCOL_CORRUPT)
                .name("The Platinum Protocol: Place Corruption Counter")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready minion to receive a corruption counter")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            UUID targetPlayerId = parentActionTargetPlayerId(actionView);
                            if (targetPlayerId == null) {
                                return List.of();
                            }
                            return actionView.game().views()
                                    .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isAnyContested()
                                            && isMinion().test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !t.isAnyContested()
                                    && isMinion().test(game, t))
                            .ifPresent(target -> addCorruptionCounter(target, actionView.controllerId(), 1));
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Resolves {@code The Platinum Protocol}: resolves the bleed and, if
     * {@code [pro]}
     * was used and the bleed succeeded ({@code > 0}), prompts the acting player to
     * put 1 corruption counter on a minion controlled by the target Methuselah.
     *
     * @param game    the current game instance, may be {@code null}
     * @param action  the ongoing action view, may be {@code null}
     * @param withPro {@code true} if {@code [pro]} was used
     */
    public static void resolvePlatinumProtocolAction(Game game, ActionView action, boolean withPro) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (!withPro || dealt <= 0) {
            return;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        if (targetOpt.isEmpty()) {
            return;
        }
        UUID targetPlayerId = targetOpt.get().id();
        boolean hasReadyMinion = game.views()
                .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v));
        if (hasReadyMinion) {
            openFollowUpPrompt(game, PLATINUM_PROTOCOL_CORRUPT,
                    action.actingPlayerId(), action.actingPlayerId(), action.id());
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Break the Bonds [obf]} prompting the acting player to lock a ready
     * unlocked minion controlled by the target Methuselah.
     *
     * @return the {@code Break the Bonds [obf]} lock-minion definition
     */
    public static GameActionDefinition breakTheBondsLock() {
        return GameActionDefinitionBuilder.create(BREAK_THE_BONDS_LOCK)
                .name("Break the Bonds: Lock Target Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready unlocked minion to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            UUID targetPlayerId = parentActionTargetPlayerId(actionView);
                            if (targetPlayerId == null) {
                                return List.of();
                            }
                            return actionView.game().views()
                                    .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.optionalBoolean(Attributes.LOCKED, false)
                                            && isMinion().test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View minion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    minion.set(Attributes.LOCKED, true);
                    ActionView parent = resolveParentAction(game, actionView);
                    if (parent.optionalBoolean(Attributes.PENDING_BREAK_BONDS_BLOOD, false)) {
                        parent.set(Attributes.PENDING_BREAK_BONDS_BLOOD, (String) null);
                        UUID actorPlayerId = actionView.controllerId();
                        boolean hasUncontrolled = game.views()
                                .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && isVampire().test(game, v));
                        if (hasUncontrolled) {
                            openFollowUpPrompt(game, BREAK_THE_BONDS_BLOOD,
                                    actorPlayerId, actorPlayerId, parent.id());
                            return;
                        }
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Break the Bonds [pre]} prompting the acting player to add 1 blood to
     * a vampire in their uncontrolled region.
     *
     * @return the {@code Break the Bonds [pre]} add-blood definition
     */
    public static GameActionDefinition breakTheBondsBlood() {
        return GameActionDefinitionBuilder.create(BREAK_THE_BONDS_BLOOD)
                .name("Break the Bonds: Add 1 Blood to Uncontrolled Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                        Attributes.TARGET_CARD, (g, v) -> true))
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Resolves {@code Break the Bonds}: resolves the bleed and, on success
     * ({@code > 0}), triggers any {@code [obf]} lock and/or {@code [pre]}
     * uncontrolled blood gain prompts.
     *
     * @param game    the current game instance, may be {@code null}
     * @param action  the ongoing action view, may be {@code null}
     * @param withObf {@code true} if {@code [obf]} was used
     * @param withPre {@code true} if {@code [pre]} was used
     */
    public static void resolveBreakTheBondsAction(
            Game game,
            ActionView action,
            boolean withObf,
            boolean withPre) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (dealt <= 0) {
            return;
        }
        UUID actorPlayerId = action.actingPlayerId();
        boolean canLock = withObf && action.targetPlayer().filter(p -> !p.isOusted())
                .map(tp -> game.views().anyMatch(v -> tp.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && isMinion().test(game, v)))
                .orElse(false);
        boolean canAddBlood = withPre && game.views()
                .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, v));
        if (canLock) {
            if (canAddBlood) {
                action.set(Attributes.PENDING_BREAK_BONDS_BLOOD, true);
            }
            openFollowUpPrompt(game, BREAK_THE_BONDS_LOCK, actorPlayerId, actorPlayerId, action.id());
        } else if (canAddBlood) {
            openFollowUpPrompt(game, BREAK_THE_BONDS_BLOOD, actorPlayerId, actorPlayerId, action.id());
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Keystone Kine [obf]}
     * ({@code 101041}) allowing the acting player to optionally burn an ally controlled by their
     * prey whose cost is not greater than the bleed amount.
     *
     * @return the {@code Keystone Kine [obf]} optional burn-ally follow-up definition
     */
    public static GameActionDefinition keystoneKineBurnAlly() {
        return GameActionDefinitionBuilder.create(StandardGameActions.KEYSTONE_KINE_BURN_ALLY)
                .name("Keystone Kine: Burn Prey's Ally (Optional)")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an eligible ally controlled by your prey to burn (optional)")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> {
                            Game game = av.game();
                            PlayerView actorPlayer = game.view().player(av.controllerId());
                            PlayerView prey = actorPlayer != null ? actorPlayer.prey() : null;
                            if (prey == null || prey.isOusted()) {
                                return List.of();
                            }
                            int maxCost = av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(id -> game.getView(id, ActionView.class))
                                    .map(a -> a.optionalInteger(Attributes.AMOUNT, 0))
                                    .orElse(0);
                            return game.views()
                                    .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isAnyContested()
                                            && (isAlly().test(game, v) || isImbued().test(game, v))
                                            && allyTotalCost(v) <= maxCost)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(ally -> ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !ally.isAnyContested())
                            .ifPresent(ally -> {
                                actionView.optionalId(Attributes.ACTION)
                                        .filter(game::hasView)
                                        .map(id -> game.getView(id, ActionView.class))
                                        .ifPresent(parent -> {
                                            parent.set(Attributes.BURNED_MINION_ID, ally.id());
                                            ally.optionalId(Attributes.CONTROLLER)
                                                    .ifPresent(c -> parent.set(Attributes.BURNED_MINION_CONTROLLER, c));
                                            parent.set(Attributes.BURNED_MINION_IS_VAMPIRE, false);
                                            parent.set(Attributes.BURNED_BY_MINION, parent.actingMinionId());
                                        });
                                StandardGameActions.burnPermanentToAshHeap(game, ally);
                            });
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Resolves {@code Keystone Kine} ({@code 101041}): resolves the bleed; if {@code [cel]} was
     * chosen, acting vampire gains 1 blood; if {@code [obf]} was chosen and the bleed succeeded,
     * prompts the acting player to optionally burn a prey-controlled ally whose cost is at most
     * the bleed amount.
     *
     * @param game    the current game instance, may be {@code null}
     * @param action  the ongoing action view, may be {@code null}
     * @param withCel {@code true} if {@code [cel]} was used
     * @param withObf {@code true} if {@code [obf]} was used
     */
    public static void resolveKeystoneKineAction(
            Game game,
            ActionView action,
            boolean withCel,
            boolean withObf) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        resolveBleedAction(game, action);
        View actor = action.actingMinion();
        if (withCel && actor != null && actor.isInPlay() && !actor.isAnyContested()) {
            StandardGameActions.gainBloodCapped(actor, 1);
        }
        if (!withObf || action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
            return;
        }
        int bleedAmount = Math.max(0, action.bleedAmount());
        PlayerView actorPlayer = action.actingPlayer();
        PlayerView prey = actorPlayer.prey();
        if (prey == null || prey.isOusted()) {
            return;
        }
        boolean hasEligibleAlly = game.views()
                .anyMatch(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && (isAlly().test(game, v) || isImbued().test(game, v))
                        && allyTotalCost(v) <= bleedAmount);
        if (hasEligibleAlly) {
            action.set(Attributes.AMOUNT, bleedAmount);
            openFollowUpPrompt(game, StandardGameActions.KEYSTONE_KINE_BURN_ALLY,
                    action.actingPlayerId(), action.actingPlayerId(), action.id());
        }
    }

    private static int allyTotalCost(View ally) {
        return ally.optionalCard()
                .map(card -> card.isImbued()
                        ? parsePositiveInt(card.get(Card.LIFE))
                        : parsePositiveInt(card.get(Card.POOL_COST)) + parsePositiveInt(card.get(Card.BLOOD_COST)))
                .orElse(0);
    }

    private static int parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Resolves {@code Touch of Valeren}: restores up to 3 blood/life to
     * {@code TARGET_MINION}, capped at capacity (vampire) or starting life (ally).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveTouchOfValerenAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        action.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !t.isAnyContested())
                .ifPresent(target -> {
                    if (isVampire().test(game, target)) {
                        gainBloodCapped(target, 3);
                    } else if (isAlly().test(game, target)) {
                        int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                        int startingLife = target.optionalString(Attributes.CARD_ID)
                                .map(game.cards()::byId)
                                .map(card -> CardCostCalculator.parsePrintedCost(card, Card.LIFE))
                                .filter(life -> life > 0)
                                .orElse(currentLife);
                        int newLife = Math.min(startingLife, currentLife + 3);
                        if (newLife > currentLife) {
                            target.set(Attributes.LIFE, newLife);
                        }
                    }
                });
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Shroud of Decay [obl]} prompting the target Methuselah to discard
     * up to 2 cards of their choice from hand.
     *
     * @return the {@code Shroud of Decay [obl]} discard definition
     */
    public static GameActionDefinition shroudOfDecayDiscard() {
        return GameActionDefinitionBuilder.create(SHROUD_OF_DECAY_DISCARD)
                .name("Shroud of Decay: Discard Card from Hand")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(actionView -> {
                            UUID playerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    StandardGameActions.discardCardFromHandWithoutDraw(game, actionView.controllerId(), cardId);
                    PlayerView player = game.view().player(actionView.controllerId());
                    player.reconcile();
                    int remaining = actionView.optionalInteger(Attributes.SHROUD_DISCARD_REMAINING, 1) - 1;
                    ActionView parent = resolveParentAction(game, actionView);
                    if (remaining > 0 && !player.hand().isEmpty()) {
                        openFollowUpPrompt(game, SHROUD_OF_DECAY_DISCARD, player.id(), player.id(),
                                parent.id(),
                                Map.of(Attributes.SHROUD_DISCARD_REMAINING, Integer.toString(remaining)));
                    } else {
                        finishParentFollowUp(game, actionView);
                    }
                })
                .build();
    }

    /**
     * ({@code > 0}), prompts the target Methuselah to discard up to 2 cards from
     * hand.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveShroudOfDecayInferior(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (dealt <= 0) {
            return;
        }
        action.targetPlayer()
                .filter(p -> !p.isOusted() && !p.hand().isEmpty())
                .ifPresent(target -> {
                    int toDiscard = Math.min(2, target.hand().size());
                    openFollowUpPrompt(game, SHROUD_OF_DECAY_DISCARD, target.id(), target.id(),
                            action.id(), Map.of(Attributes.SHROUD_DISCARD_REMAINING, Integer.toString(toDiscard)));
                });
    }

    /**
     * Usability predicate checking whether the acting player's prey has at least
     * 7 cards in their {@link Region#ASH_HEAP}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasPreySevenAshHeapCards() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            PlayerView actorPlayer = game.view().player(subject.controllerId());
            if (actorPlayer.prey() == null || actorPlayer.prey().isOusted()) {
                return false;
            }
            return actorPlayer.prey().ashHeap().size() >= 7;
        };
    }

    /**
     * Resolves {@code Shroud of Decay [OBL]}: removes 7 cards from the acting
     * player's prey's ash heap from the game and burns 3 of the prey's pool.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveShroudOfDecaySuperior(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        PlayerView prey = action.targetPlayer().orElseGet(() -> action.actingPlayer().prey());
        if (prey == null || prey.isOusted()) {
            return;
        }
        if (prey.ashHeap().size() < 7) {
            return;
        }
        // [LSJ 20090710]: Acting player chooses which 7 cards in prey's ash heap to remove.
        openFollowUpPrompt(game, "102295:remove", action.actingPlayerId(), action.actingPlayerId(),
                action.id(), Map.of(Attributes.TARGET_PLAYER, prey.id().toString()));
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Enthrall [OBF]/[PRE]} allowing the acting player to optionally burn
     * 1 blood from the acting vampire to draw 1 card from their crypt.
     *
     * @return the {@code Enthrall} crypt-draw choice definition
     */
    public static GameActionDefinition enthrallDrawCrypt() {
        return GameActionDefinitionBuilder.create(ENTHRALL_DRAW_CRYPT)
                .name("Enthrall: Burn 1 Blood to Draw from Crypt")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.yesNo(
                        Attributes.ENTHRALL_CHOICE,
                        "Choose whether to burn 1 blood to draw a crypt card",
                        "Burn 1 blood to draw 1 crypt card",
                        "Decline"))
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.ENTHRALL_CHOICE);
                    if (OptionChoiceArgument.isYes(choice)) {
                        ActionView parent = resolveParentAction(game, actionView);
                        View actor = game.getView(parent.actingMinionId());
                        if (actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            // [LSJ 20060620]: may pay 1 blood and attempt to draw even from an empty crypt.
                            payBlood(actor, 1);
                            PlayerView player = game.view().player(actionView.controllerId());
                            if (!player.crypt().isEmpty()) {
                                CardView topCrypt = player.crypt().getFirst();
                                topCrypt.moveTo(Region.UNCONTROLLED);
                                player.reconcile();
                            }
                        }
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Resolves {@code Enthrall [OBF]/[PRE]}: resolves the bleed and, on success
     * ({@code > 0}), prompts the acting player to optionally burn 1 blood to draw
     * 1 card from their crypt.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveEnthrallSuperior(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        boolean successful = dealt > 0
                || action.optionalBoolean(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false);
        if (!successful) {
            return;
        }
        boolean canBurn = action.actingMinion().optionalInteger(Attributes.BLOOD, 0) >= 1;
        if (canBurn) {
            openFollowUpPrompt(game, ENTHRALL_DRAW_CRYPT,
                    action.actingPlayerId(), action.actingPlayerId(), action.id());
        }
    }

    /**
     * Validates that {@code TARGET_CARD} refers to an Ally card in any player's
     * {@link Region#ASH_HEAP} (used by {@code Putrescent Sustenance}).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> allyInAnyAshHeapTargetValidator() {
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
                    .anyMatch(v -> isAllyInAshHeap(actionView.game(), v));
        };
    }

    /**
     * Usability predicate checking whether any Ally card exists in any player's
     * {@link Region#ASH_HEAP}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasAllyInAnyAshHeap() {
        return (game, subject) -> game != null && game.views().anyMatch(v -> isAllyInAshHeap(game, v));
    }

    private static boolean isAllyInAshHeap(Game game, View view) {
        if (view.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return false;
        }
        return view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Ally".equals(card.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Validates that {@code TARGET_MINION} for {@code Putrescent Sustenance}
     * refers to either the acting vampire or a {@link Region#READY} Zombie ally
     * controlled by the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> putrescentBeneficiaryTargetValidator() {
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
            if (Optional.of(targetId).equals(actionView.subjectId())) {
                return true;
            }
            UUID controllerId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> v.region() == Region.READY
                            && !v.isAnyContested()
                            && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isAlly().test(actionView.game(), v)
                            && isZombieSubtype(v));
        };
    }

    private static boolean isZombieSubtype(View v) {
        if (v == null) {
            return false;
        }
        String dynamicSubtype = v.optionalString(Card.SUBTYPE).orElse(null);
        if (dynamicSubtype != null && !dynamicSubtype.isBlank()) {
            for (String tok : dynamicSubtype.split(",")) {
                if ("Zombie".equalsIgnoreCase(tok.trim())) {
                    return true;
                }
            }
        }
        return v.optionalCard()
                .map(c -> c.hasSubtype("Zombie") || "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    /**
     * Resolves {@code Putrescent Sustenance}: revalidates the targeted ash-heap ally and
     * beneficiary, removes the ash-heap ally from the game, and gives {@code amount} blood
     * (or life, if a ready uncontested Zombie ally) to the beneficiary.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     * @param amount blood or life to grant
     */
    public static void resolvePutrescentSustenanceAction(Game game, ActionView action, int amount) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (amount <= 0) {
            return;
        }
        Optional<View> ashAllyOpt = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> isAllyInAshHeap(game, v));
        if (ashAllyOpt.isEmpty()) {
            return;
        }
        UUID beneficiaryId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
        View beneficiary;
        if (beneficiaryId != null) {
            if (!game.hasView(beneficiaryId)) {
                return;
            }
            beneficiary = game.getView(beneficiaryId);
            if (!beneficiary.id().equals(action.actingMinionId())) {
                if (beneficiary.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || beneficiary.isAnyContested()
                        || !action.actingPlayerId().equals(beneficiary.controllerId())
                        || !isAlly().test(game, beneficiary)
                        || !isZombieSubtype(beneficiary)) {
                    return;
                }
            }
        } else {
            beneficiary = action.actingMinion();
        }
        View ashAlly = ashAllyOpt.get();
        UUID ownerId = ashAlly.optionalId(Attributes.OWNER).orElse(null);
        ashAlly.moveTo(Region.REMOVED);
        if (ownerId != null) {
            game.view().player(ownerId).reconcile();
        }
        if (isVampire().test(game, beneficiary)) {
            gainBloodCapped(beneficiary, amount);
        } else if (isAlly().test(game, beneficiary)) {
            beneficiary.set(Attributes.LIFE, beneficiary.optionalInteger(Attributes.LIFE, 0) + amount);
        }
        game.reconcile();
    }

    /**
     * Returns the total number of corruption counters on {@code minion} across all players.
     *
     * @param minion the minion view, may be {@code null}
     * @return total corruption counter count
     */
    public static int totalCorruptionCounters(View minion) {
        if (minion == null) {
            return 0;
        }
        return parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""))
                .values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Removes one corruption counter from {@code minion} if any are present.
     *
     * @param minion the target minion view, may be {@code null}
     * @return {@code true} if a corruption counter was removed
     */
    public static boolean removeOneCorruptionCounter(View minion) {
        if (minion == null) {
            return false;
        }
        Map<UUID, Integer> map = parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""));
        if (map.isEmpty()) {
            return false;
        }
        UUID firstKey = map.keySet().iterator().next();
        int remaining = map.get(firstKey) - 1;
        if (remaining > 0) {
            map.put(firstKey, remaining);
        } else {
            map.remove(firstKey);
        }
        String serialized = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        minion.set(Attributes.CORRUPTION_COUNTERS, serialized.isEmpty() ? null : serialized);
        // Rise of the Fallen (101638): record Methuselah burning corruption counters during current action.
        Game g = minion.game();
        if (g != null && g.hasView(g.id())) {
            g.view().currentAction().ifPresent(act -> {
                String existing = act.optionalString(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS).orElse("");
                String tok = firstKey.toString();
                if (existing.isBlank()) {
                    act.set(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS, tok);
                } else if (!Arrays.asList(existing.split(",")).contains(tok)) {
                    act.set(Attributes.CORRUPTION_BURNED_THIS_ACTION_PLAYERS, existing + "," + tok);
                }
            });
        }
        return true;
    }

    /**
     * Internal follow-up prompt ID for {@code Eulogio Sánchez de los Reyes} library reordering.
     */
    public static final String EULOGIO_REORDER_LIBRARY = "201750:reorder_prompt";
    /**
     * Internal follow-up prompt ID for {@code Ilonka} post-bleed hand reveal & random discard.
     */
    public static final String ILONKA_BLEED_RESPONSE = "201673:bleed_response";

    /**
     * Returns {@code true} when {@code Elen Kamjian} ({@code 201585}) is subject to her mandatory
     * {@code +1 bleed} action condition (ready, unlocked, not contested, in controller's minion phase,
     * has blood so she does not have to hunt, has not yet performed her mandatory bleed this turn,
     * and controller controls at least one locked ready minion).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject candidate minion view, may be {@code null}
     * @return {@code true} when Elen Kamjian's mandatory bleed condition applies
     */
    public static boolean isElenMandatoryBleedCondition(Game game, View subject) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(subject, "subject is null");
        if (subject.isContested()) {
            return false;
        }
        if (!"201585".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        if (game.view().phase() != Phase.MINION
                || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || subject.optionalBoolean(Attributes.LOCKED, false)
                || subject.optionalInteger(Attributes.BLOOD, 0) <= 0
                || subject.isUsedThisTurn("201585:mandatory_bleed")) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !ctrlId.equals(game.view().activePlayerId())) {
            return false;
        }
        return game.views().anyMatch(v -> !v.id().equals(subject.id())
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isMinion().test(game, v));
    }

    /**
     * Creates the internal follow-up prompt allowing {@code Eulogio Sánchez de los Reyes} ({@code 201750})
     * to reorder up to the top 5 cards of his controller's library.
     *
     * @return the {@code 201750:reorder_prompt} {@link GameActionDefinition}
     */
    public static GameActionDefinition eulogioReorderLibraryPrompt() {
        return GameActionDefinitionBuilder.create(EULOGIO_REORDER_LIBRARY)
                .name("Eulogio: Reorder Top 5 Library Cards")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose top library cards in desired order (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 5)
                        .candidates(actionView -> {
                            PlayerView ctrl = actionView.game().view().player(actionView.controllerId());
                            List<CardView> lib = ctrl.library();
                            int count = Math.min(5, lib.size());
                            return lib.subList(0, count).stream().map(View::id).toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView ctrl = game.view().player(actionView.controllerId());
                    List<CardView> lib = new ArrayList<>(ctrl.library());
                    int count = Math.min(5, lib.size());
                    if (count >= 2) {
                        List<CardView> top = new ArrayList<>(lib.subList(0, count));
                        String raw = actionView.optionalString(Attributes.TARGET_CARD).orElse("");
                        if (!raw.isBlank()) {
                            List<CardView> reordered = new ArrayList<>(count);
                            for (String token : raw.split(",")) {
                                String trimmed = token.trim();
                                if (trimmed.isEmpty()) {
                                    continue;
                                }
                                UUID id = UUID.fromString(trimmed);
                                top.stream()
                                        .filter(c -> id.equals(c.id()) && !reordered.contains(c))
                                        .findFirst()
                                        .ifPresent(reordered::add);
                            }
                            for (CardView remaining : top) {
                                if (!reordered.contains(remaining)) {
                                    reordered.add(remaining);
                                }
                            }
                            for (int i = 0; i < count; i++) {
                                reordered.get(i).set(Attributes.INDEX, i);
                            }
                            for (int i = count; i < lib.size(); i++) {
                                lib.get(i).set(Attributes.INDEX, i);
                            }
                            ctrl.reconcile();
                        }
                    }
                    ActionView parent = ActionModifierReactionHelpers.resolveParentAction(game, actionView);
                    parent.set("eulogioReorderDone", true);
                    game.queue().push(Events.resolveAction(parent.id()));
                })
                .build();
    }

    /**
     * Creates the internal follow-up prompt for {@code Ilonka} ({@code 201673}): after a successful
     * bleed against her controller, lets her controller look at the acting player's hand and
     * optionally discard 1 card at random from it (once per turn).
     *
     * @return the {@code 201673:bleed_response} {@link GameActionDefinition}
     */
    public static GameActionDefinition ilonkaBleedResponsePrompt() {
        return GameActionDefinitionBuilder.create(ILONKA_BLEED_RESPONSE)
                .name("Ilonka: Look at Hand and Discard 1 Random Card")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                                Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to look at hand and optionally discard a random card")
                        .options(av -> av.optionalBoolean(Attributes.ILONKA_HAND_PEEKED, false)
                                ? List.of(
                                new ArgumentPromptSpec.OptionItem(
                                        "DISCARD", "Discard 1 card at random from peeked hand"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Keep hand unchanged"))
                                : List.of(
                                new ArgumentPromptSpec.OptionItem(
                                        "LOOK", "Look at hand first"),
                                new ArgumentPromptSpec.OptionItem(
                                        "DISCARD", "Look at hand and discard 1 card at random"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Decline")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.optionalString(Attributes.OPTION).orElse("PASS");
                    boolean alreadyPeeked = actionView.optionalBoolean(Attributes.ILONKA_HAND_PEEKED, false);
                    View ilonka = actionView.subject().orElse(null);
                    UUID targetPlayerId = actionView.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (ilonka == null || targetPlayerId == null
                            || ilonka.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || ilonka.isContested()) {
                        return;
                    }
                    if (!alreadyPeeked && ilonka.isUsedThisTurn("201673:discard")) {
                        return;
                    }
                    if ("PASS".equalsIgnoreCase(choice)) {
                        if (alreadyPeeked) {
                            ilonka.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                            ilonka.set(Attributes.PRIVATE_PEEK_HAND_TARGET, (UUID) null);
                        }
                        return;
                    }
                    PlayerView targetPlayer = game.view().player(targetPlayerId);
                    if (targetPlayer == null || targetPlayer.isOusted() || targetPlayer.hand().isEmpty()) {
                        return;
                    }
                    List<CardView> hand = targetPlayer.hand();
                    String seenNames = hand.stream()
                            .map(c -> c.optionalCard().map(card -> card.get(Card.NAME)).orElse("card"))
                            .collect(Collectors.joining(", "));
                    if ("LOOK".equalsIgnoreCase(choice) && !alreadyPeeked) {
                        ilonka.markUsedThisTurn("201673:discard");
                        ilonka.set(Attributes.PRIVATE_PEEK_VIEWER, ilonka.controllerId());
                        ilonka.set(Attributes.PRIVATE_PEEK_HAND_TARGET, targetPlayerId);
                        actionView.optionalId(Attributes.ACTION_LOG_ID).ifPresent(logId ->
                                game.view().appendActionLogDetail(logId, "Ilonka looked at opponent's hand"));
                        openFollowUpPrompt(game, ILONKA_BLEED_RESPONSE, ilonka.controllerId(), ilonka.id(), null,
                                Map.of(
                                        Attributes.TARGET_PLAYER, targetPlayerId.toString(),
                                        Attributes.ILONKA_HAND_PEEKED, "true"));
                        return;
                    }
                    if (!"DISCARD".equalsIgnoreCase(choice)) {
                        return;
                    }
                    ilonka.markUsedThisTurn("201673:discard");
                    ilonka.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                    ilonka.set(Attributes.PRIVATE_PEEK_HAND_TARGET, (UUID) null);
                    CardView discarded = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                    String discardedName = discarded.optionalCard()
                            .map(card -> card.get(Card.NAME))
                            .orElse("card");
                    CombatContinuationActions.discardCardFromHandWithoutDraw(game, targetPlayerId, discarded.id());
                    actionView.optionalId(Attributes.ACTION_LOG_ID).ifPresent(logId ->
                            game.view().appendActionLogDetail(logId,
                                    "Ilonka saw [" + seenNames + "] and discarded " + discardedName));
                })
                .build();
    }

    /**
     * Opens {@link #ILONKA_BLEED_RESPONSE} if {@code victimId} controls a ready, non-contested
     * {@code Ilonka} ({@code 201673}) who has not yet used her once-per-turn post-bleed ability
     * and {@code actingPlayerId} has at least one card in hand.
     *
     * @param game           the current game instance, may be {@code null}
     * @param victimId       the bled Methuselah UUID, may be {@code null}
     * @param actingPlayerId the acting Methuselah UUID, may be {@code null}
     * @return {@code true} if the follow-up prompt was opened
     */
    public static boolean maybePromptIlonkaBleedResponse(Game game, UUID victimId, UUID actingPlayerId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(victimId, "victimId is null");
        Objects.requireNonNull(actingPlayerId, "actingPlayerId is null");
        if (victimId.equals(actingPlayerId)) {
            return false;
        }
        PlayerView victim = game.view().player(victimId);
        PlayerView actorPlayer = game.view().player(actingPlayerId);
        if (victim.isOusted() || actorPlayer.isOusted()
                || actorPlayer.hand().isEmpty()) {
            return false;
        }
        View ilonka = game.views()
                .filter(v -> victimId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "201673".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.isUsedThisTurn("201673:discard"))
                .findFirst()
                .orElse(null);
        if (ilonka == null) {
            return false;
        }
        openFollowUpPrompt(game, ILONKA_BLEED_RESPONSE, victimId, ilonka.id(), null,
                Map.of(Attributes.TARGET_PLAYER, actingPlayerId.toString()));
        return true;
    }
}
