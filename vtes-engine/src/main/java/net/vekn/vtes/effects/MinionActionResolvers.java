package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import net.vekn.vtes.Game;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.effects.StandardGameActions.BREAK_THE_BONDS_BLOOD;
import static net.vekn.vtes.effects.StandardGameActions.BREAK_THE_BONDS_LOCK;
import static net.vekn.vtes.effects.StandardGameActions.CARD_ABUSE_OF_POWER;
import static net.vekn.vtes.effects.StandardGameActions.CARD_AUGURY_OF_DOOM;
import static net.vekn.vtes.effects.StandardGameActions.CARD_HUNTING_THE_BEAST;
import static net.vekn.vtes.effects.StandardGameActions.CARD_PHANTASMAGORIA;
import static net.vekn.vtes.effects.StandardGameActions.CARD_PILLARS_FALL;
import static net.vekn.vtes.effects.StandardGameActions.CARD_TIER_OF_SOULS;
import static net.vekn.vtes.effects.StandardGameActions.ENTHRALL_DRAW_CRYPT;
import static net.vekn.vtes.effects.StandardGameActions.FIENDISH_TONGUE_UNLOCK;
import static net.vekn.vtes.effects.StandardGameActions.GAME_OF_MALKAV_CHOOSE;
import static net.vekn.vtes.effects.StandardGameActions.HUNTING_THE_BEAST_ADD_BLOOD;
import static net.vekn.vtes.effects.StandardGameActions.PLATINUM_PROTOCOL_CORRUPT;
import static net.vekn.vtes.effects.StandardGameActions.PROPAGANDA_LOCK_MINION;
import static net.vekn.vtes.effects.StandardGameActions.SHROUD_OF_DECAY_DISCARD;
import static net.vekn.vtes.effects.StandardGameActions.finishParentFollowUp;
import static net.vekn.vtes.effects.StandardGameActions.gainBloodCapped;
import static net.vekn.vtes.effects.StandardGameActions.hasAttachedCard;
import static net.vekn.vtes.effects.StandardGameActions.minionTargetValidator;
import static net.vekn.vtes.effects.ActionModifierReactionHelpers.parentActionTargetPlayerId;
import static net.vekn.vtes.effects.ActionModifierReactionHelpers.resolveParentAction;
import static net.vekn.vtes.effects.StandardGameActions.parseCardStat;
import static net.vekn.vtes.effects.StandardGameActions.payBlood;
import static net.vekn.vtes.effects.StandardGameActions.payPool;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.resolvePlayerView;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;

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
        if (newController.id().equals(previousControllerId)) {
            return;
        }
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
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an uncontested card in play to burn")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> v.isInPlay()
                                        && !v.isContested()
                                        && Optional.of(cardId).equals(v.optionalString(Attributes.CARD_ID)))
                                .map(View::id)
                                .toList())
                        .build())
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
     * Creates a structured {@link EntityChoiceArgument} selecting an in-play location permanent
     * controlled by a Methuselah other than the acting player (used by {@code Dominate Kine}).
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_CARD}
     */
    public static EntityChoiceArgument stealLocationTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an in-play location to steal")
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
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    UUID actingControllerId = actionView.controllerId();
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && isAlly().test(game, v)
                                    && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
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
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(actionView -> {
                    UUID actingSubjectId = actionView.subjectId().orElse(null);
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> isRetainerOnOtherVampire(game, v, actingSubjectId))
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
                    PlayerView actorPlayer = resolvePlayerView(game, actionView.controllerId());
                    if (actorPlayer == null || actorPlayer.prey() == null) {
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
                .description("Choose a minion in play")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.TORPOR)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> v.isInPlay() && !v.isContested() && isMinion().test(game, v))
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
                                            && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isAlly().test(game, v)
                                            && v.optionalCard()
                                                    .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                                    .orElse(false)))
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
        if (game == null || ally == null || newController == null) {
            return;
        }
        UUID previousControllerId = ally.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView previousController = previousControllerId != null
                ? resolvePlayerView(game, previousControllerId)
                : null;
        ally.set(Attributes.CONTROLLER, newController.id());
        game.checkContest(ally);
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
                            && isAlly().test(actionView.game(), v)
                            && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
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
                        && isAlly().test(game, v)
                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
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
        if (game == null || retainer == null || newHostMinion == null || newController == null) {
            return;
        }
        UUID previousControllerId = retainer.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView previousController = previousControllerId != null
                ? resolvePlayerView(game, previousControllerId)
                : null;
        retainer.attachedToId()
                .flatMap(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst())
                .ifPresent(prevHost -> prevHost.detachView(retainer));
        retainer.set(Attributes.CONTROLLER, newController.id());
        newHostMinion.attachView(retainer);
        game.checkContest(retainer);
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
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> isRetainerOnOtherVampire(actionView.game(), v, actingSubjectId));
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
                .anyMatch(v -> isRetainerOnOtherVampire(game, v, subject.id()));
    }

    private static boolean isRetainerOnOtherVampire(Game game, View view, UUID actingSubjectId) {
        if (game == null || view == null || !view.isInPlay()) {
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
                .filter(host -> !host.id().equals(actingSubjectId) && isVampire().test(game, host))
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
            PlayerView target = resolvePlayerView(actionView.game(), targetId);
            return target != null && !target.isOusted();
        };
    }

    /**
     * Resolves {@code Rewilding}: burns the targeted location permanent to its
     * owner's ash heap and burns 2 pool from its controller.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveRewildingAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .ifPresent(loc -> {
                    UUID ownerId = loc.optionalId(Attributes.OWNER).orElse(null);
                    UUID ctrlId = loc.optionalId(Attributes.CONTROLLER).orElse(null);
                    loc.moveTo(Region.ASH_HEAP);
                    if (ownerId != null) {
                        PlayerView owner = resolvePlayerView(game, ownerId);
                        if (owner != null) {
                            owner.reconcile();
                        }
                    }
                    if (ctrlId != null) {
                        PlayerView ctrl = resolvePlayerView(game, ctrlId);
                        if (ctrl != null) {
                            if (!ctrlId.equals(ownerId)) {
                                ctrl.reconcile();
                            }
                            if (!ctrl.isOusted()) {
                                payPool(game, ctrl, 2);
                            }
                        }
                    }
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
        if (game == null || action == null || amount <= 0) {
            return;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        Optional<PlayerView> actorOpt = action.actingPlayer().filter(p -> !p.isOusted());
        if (targetOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        PlayerView target = targetOpt.get();
        PlayerView actor = actorOpt.get();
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
                .orElseThrow(() -> context.invalidArgument("Deep Song [ANI] requires target vampire").build());
        View targetVampire = game.getView(targetMinionId);
        context.require(() -> isVampire().test(game, targetVampire)
                && targetVampire.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !targetVampire.isContested(),
                "Target for Deep Song [ANI] must be an uncontested ready vampire");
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
                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                .usable((game, subject) -> game != null && subject != null
                        && game.view().phase() == Phase.DISCARD
                        && subject.controllerId().equals(game.view().activePlayerId())
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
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
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolvePropagandaSuperiorAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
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
        if (game == null || action == null) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion();
        Optional<View> targetOpt = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        if (actorOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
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
                    UUID ownerId = target.optionalId(Attributes.OWNER).orElse(null);
                    target.moveTo(Region.ASH_HEAP);
                    if (ownerId != null) {
                        PlayerView owner = resolvePlayerView(game, ownerId);
                        if (owner != null) {
                            owner.reconcile();
                        }
                    }
                }
            }
        }
        if (stole) {
            gainBloodCapped(actor, 1);
        }
        if (superior && !hasAttachedCard(actor, CARD_TIER_OF_SOULS)) {
            action.sourceCard().ifPresent(card -> {
                card.moveTo(Region.IN_PLAY);
                actor.attachView(card);
                game.checkContest(card);
                action.actingPlayer().ifPresent(PlayerView::reconcile);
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
            PlayerView actorPlayer = resolvePlayerView(actionView.game(), actionView.controllerId());
            if (actorPlayer == null || actorPlayer.prey() == null) {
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
            PlayerView actorPlayer = resolvePlayerView(game, subject.controllerId());
            if (actorPlayer == null || actorPlayer.prey() == null) {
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
        Objects.requireNonNull(cardId, "CardId is null");
        if (game == null || controllerId == null) {
            return 0;
        }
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
        if (game == null) {
            return;
        }
        List<View> auguries = game.views()
                .filter(v -> v.isInPlay()
                        && CARD_AUGURY_OF_DOOM.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View augury : auguries) {
            UUID ctrlId = augury.optionalId(Attributes.CONTROLLER).orElse(null);
            PlayerView ctrl = ctrlId != null ? resolvePlayerView(game, ctrlId) : null;
            PlayerView prey = ctrl != null ? ctrl.prey() : null;
            boolean preyHasTorpor = prey != null && !prey.isOusted()
                    && game.views().anyMatch(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                            && isVampire().test(game, v));
            if (!preyHasTorpor) {
                UUID ownerId = augury.optionalId(Attributes.OWNER).orElse(null);
                augury.moveTo(Region.ASH_HEAP);
                if (ownerId != null) {
                    PlayerView owner = resolvePlayerView(game, ownerId);
                    if (owner != null) {
                        owner.reconcile();
                    }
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
                                            && hasClan("Salubri").test(actionView.game(), v))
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
     * Applies post-combat effects for Batch B action cards ({@code Abuse of Power},
     * {@code Pillars Fall}, and {@code Hunting the Beast [AUS]}) when combat
     * created by {@code parentAction} ends.
     *
     * @param game         the current game instance, may be {@code null}
     * @param combat       the finishing combat view, may be {@code null}
     * @param parentAction the parent action view, may be {@code null}
     */
    public static void applyPostCombatActionEffects(Game game, CombatView combat, ActionView parentAction) {
        if (game == null || combat == null || parentAction == null) {
            return;
        }
        String cardId = parentAction.optionalString(Attributes.CARD_ID).orElse(null);
        if (cardId == null) {
            return;
        }
        View actingVamp = parentAction.actingMinion().orElse(null);
        View opposingVamp = parentAction.targetMinion().orElse(null);
        if (actingVamp == null || opposingVamp == null) {
            return;
        }
        boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
        boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;

        if (CARD_ABUSE_OF_POWER.equals(cardId)) {
            if (actingReady != opposingReady) {
                opposingVamp.optionalId(Attributes.CONTROLLER)
                        .map(id -> resolvePlayerView(game, id))
                        .filter(p -> !p.isOusted())
                        .ifPresent(oppCtrl -> payPool(game, oppCtrl, 1));
            }
        } else if (CARD_PILLARS_FALL.equals(cardId)) {
            if (!opposingReady && !hasAttachedCard(actingVamp, CARD_PILLARS_FALL)) {
                parentAction.sourceCard().ifPresent(card -> {
                    card.moveTo(Region.IN_PLAY);
                    actingVamp.attachView(card);
                    game.checkContest(card);
                    parentAction.actingPlayer().ifPresent(PlayerView::reconcile);
                });
            }
        } else if (CARD_HUNTING_THE_BEAST.equals(cardId)
                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        parentAction.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
            if (actingReady && !opposingReady) {
                UUID actorPlayerId = parentAction.actingPlayerId();
                boolean hasUncontrolledSalubri = game.views()
                        .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                && hasClan("Salubri").test(game, v));
                if (hasUncontrolledSalubri) {
                    openFollowUpPrompt(game, HUNTING_THE_BEAST_ADD_BLOOD, actorPlayerId, actorPlayerId,
                            parentAction.id());
                }
            }
        }
    }

    /**
     * Applies superior {@code Phantasmagoria [PRE]}: when the attached minion is
     * blocked, it burns 1 blood or life before block resolution.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the blocked action view, may be {@code null}
     */
    public static void applyPhantasmagoriaOnBlocked(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion();
        if (actorOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        if (!actor.isContested()
                && "201677".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
            int blood = actor.optionalInteger(Attributes.BLOOD, 0);
            if (blood > 0) {
                actor.set(Attributes.BLOOD, blood - 1);
                game.view().appendCurrentActionLogDetail("Marialena burns 1 blood before block resolution");
            }
        }
        long count = actor.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && CARD_PHANTASMAGORIA.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                v.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                .count();
        for (int i = 0; i < count; i++) {
            if (isVampire().test(game, actor)) {
                int blood = actor.optionalInteger(Attributes.BLOOD, 0);
                if (blood > 0) {
                    actor.set(Attributes.BLOOD, blood - 1);
                }
            } else if (isAlly().test(game, actor)) {
                int life = actor.optionalInteger(Attributes.LIFE, 0);
                if (life > 0) {
                    int remaining = life - 1;
                    actor.set(Attributes.LIFE, remaining);
                    if (remaining <= 0) {
                        UUID ownerId = actor.optionalId(Attributes.OWNER).orElse(null);
                        actor.moveTo(Region.ASH_HEAP);
                        if (ownerId != null) {
                            PlayerView owner = resolvePlayerView(game, ownerId);
                            if (owner != null) {
                                owner.reconcile();
                            }
                        }
                        break;
                    }
                }
            }
        }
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
                        && !v.isContested()
                        && isMinion().test(game, v));
    }

    /**
     * Resolves {@code Phantasmagoria}: moves the card to {@link Region#IN_PLAY},
     * records its {@link Attributes#EFFECT_LEVEL}, attaches it to the targeted
     * minion while keeping control with the acting player, and reconciles.
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} for {@code [PRE]}, {@code false} for
     *                 {@code [pre]}
     */
    public static void resolvePhantasmagoriaAction(Game game, ActionView action, boolean superior) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> cardOpt = action.sourceCard();
        Optional<View> targetOpt = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        if (cardOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        View card = cardOpt.get();
        View target = targetOpt.get();
        card.setEffectLevel(superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR);
        card.moveTo(Region.IN_PLAY);
        target.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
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
        UUID parentLogId = null;
        if (parentActionId != null) {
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
        if (parentActionId != null) {
            builder.attribute(Attributes.ACTION, parentActionId.toString());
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
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveAttachFeeStakeAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> cardOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (cardOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = cardOpt.get();
        View actor = actorOpt.get();
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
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
                .political(ReferendumDefinition.builder()
                        .id("fee_stake_burn:" + cardId)
                        .resolvePassed((game, referendum) -> referendum.action()
                                .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD))
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay()
                                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .or(() -> game.views()
                                        .filter(v -> v.isInPlay()
                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst())
                                .ifPresent(target -> {
                                    target.moveTo(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && cardId.equals(provider.optionalString(Attributes.CARD_ID).orElse(null)));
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
                                            && isMinion().test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    addCorruptionCounter(target, actionView.controllerId(), 1);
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
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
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
                    Optional<ActionView> parentOpt = resolveParentAction(game, actionView);
                    if (parentOpt.isPresent()
                            && parentOpt.get().optionalBoolean(Attributes.PENDING_BREAK_BONDS_BLOOD, false)) {
                        parentOpt.get().set(Attributes.PENDING_BREAK_BONDS_BLOOD, (String) null);
                        UUID actorPlayerId = actionView.controllerId();
                        boolean hasUncontrolled = game.views()
                                .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && isVampire().test(game, v));
                        if (hasUncontrolled) {
                            openFollowUpPrompt(game, BREAK_THE_BONDS_BLOOD,
                                    actorPlayerId, actorPlayerId, parentOpt.get().id());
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
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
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
                                            && isAlly().test(game, v)
                                            && allyTotalCost(v) <= maxCost)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(ally -> StandardGameActions.burnPermanentToAshHeap(game, ally));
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
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (withCel) {
            action.actingMinion().ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 1));
        }
        if (!withObf || dealt <= 0) {
            return;
        }
        PlayerView actorPlayer = action.actingPlayer().orElse(null);
        PlayerView prey = actorPlayer != null ? actorPlayer.prey() : null;
        if (prey == null || prey.isOusted()) {
            return;
        }
        boolean hasEligibleAlly = game.views()
                .anyMatch(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isAlly().test(game, v)
                        && allyTotalCost(v) <= dealt);
        if (hasEligibleAlly) {
            action.set(Attributes.AMOUNT, dealt);
            openFollowUpPrompt(game, StandardGameActions.KEYSTONE_KINE_BURN_ALLY,
                    action.actingPlayerId(), action.actingPlayerId(), action.id());
        }
    }

    private static int allyTotalCost(View ally) {
        return ally.optionalCard()
                .map(card -> parsePositiveInt(card.get(Card.POOL_COST)) + parsePositiveInt(card.get(Card.BLOOD_COST)))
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
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveTouchOfValerenAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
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
                    View card = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    card.moveTo(Region.ASH_HEAP);
                    PlayerView player = resolvePlayerView(game, actionView.controllerId());
                    if (player != null) {
                        player.reconcile();
                    }
                    int remaining = actionView.optionalInteger(Attributes.SHROUD_DISCARD_REMAINING, 1) - 1;
                    Optional<ActionView> parentOpt = resolveParentAction(game, actionView);
                    if (remaining > 0 && player != null && !player.hand().isEmpty() && parentOpt.isPresent()) {
                        openFollowUpPrompt(game, SHROUD_OF_DECAY_DISCARD, player.id(), player.id(),
                                parentOpt.get().id(),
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
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveShroudOfDecayInferior(Game game, ActionView action) {
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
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
            PlayerView actorPlayer = resolvePlayerView(game, subject.controllerId());
            if (actorPlayer == null || actorPlayer.prey() == null || actorPlayer.prey().isOusted()) {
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
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveShroudOfDecaySuperior(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        Optional<PlayerView> preyOpt = action.actingPlayer()
                .map(PlayerView::prey)
                .filter(p -> !p.isOusted());
        if (preyOpt.isEmpty()) {
            return;
        }
        PlayerView prey = preyOpt.get();
        List<CardView> ashCards = List.copyOf(prey.ashHeap());
        if (ashCards.size() < 7) {
            return;
        }
        for (int i = 0; i < 7; i++) {
            ashCards.get(i).moveTo(Region.REMOVED);
        }
        prey.reconcile();
        payPool(game, prey, 3);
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
                .argument(
                        OptionChoiceArgument.builder(Attributes.ENTHRALL_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood to draw a crypt card")
                                .options(actionView -> List.of(
                                        new ArgumentPromptSpec.OptionItem("YES", "Burn 1 blood to draw 1 crypt card"),
                                        new ArgumentPromptSpec.OptionItem("NO", "Decline")))
                                .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.ENTHRALL_CHOICE);
                    if ("YES".equalsIgnoreCase(choice)) {
                        resolveParentAction(game, actionView)
                                .flatMap(ActionView::actingMinion)
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(v -> {
                                    PlayerView player = resolvePlayerView(game, actionView.controllerId());
                                    if (player != null && !player.crypt().isEmpty()) {
                                        payBlood(v, 1);
                                        CardView topCrypt = player.crypt().getFirst();
                                        topCrypt.moveTo(Region.UNCONTROLLED);
                                        player.reconcile();
                                    }
                                });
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
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveEnthrallSuperior(Game game, ActionView action) {
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (dealt <= 0) {
            return;
        }
        boolean canBurn = action.actingMinion()
                .map(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .orElse(false);
        boolean hasCrypt = action.actingPlayer()
                .map(p -> !p.crypt().isEmpty())
                .orElse(false);
        if (canBurn && hasCrypt) {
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
                            && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isAlly().test(actionView.game(), v)
                            && v.optionalCard()
                                    .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                    .orElse(false));
        };
    }

    /**
     * Resolves {@code Putrescent Sustenance}: removes the targeted ash-heap ally
     * from the game
     * and gives {@code amount} blood (or life, if a Zombie ally) to the
     * beneficiary.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     * @param amount blood or life to grant
     */
    public static void resolvePutrescentSustenanceAction(Game game, ActionView action, int amount) {
        if (game == null || action == null || amount <= 0) {
            return;
        }
        Optional<View> ashAllyOpt = action.optionalId(Attributes.TARGET_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        Optional<View> beneficiaryOpt = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .or(action::actingMinion);
        if (ashAllyOpt.isEmpty() || beneficiaryOpt.isEmpty()) {
            return;
        }
        View ashAlly = ashAllyOpt.get();
        UUID ownerId = ashAlly.optionalId(Attributes.OWNER).orElse(null);
        ashAlly.moveTo(Region.REMOVED);
        if (ownerId != null) {
            PlayerView owner = resolvePlayerView(game, ownerId);
            if (owner != null) {
                owner.reconcile();
            }
        }
        View beneficiary = beneficiaryOpt.get();
        if (isVampire().test(game, beneficiary)) {
            gainBloodCapped(beneficiary, amount);
        } else if (isAlly().test(game, beneficiary)) {
            beneficiary.set(Attributes.LIFE, beneficiary.optionalInteger(Attributes.LIFE, 0) + amount);
        }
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
        return true;
    }

    /** Internal follow-up prompt ID for {@code Eulogio Sánchez de los Reyes} library reordering. */
    public static final String EULOGIO_REORDER_LIBRARY = "201750:reorder_prompt";
    /** Internal follow-up prompt ID for {@code Ilonka} post-bleed hand reveal & random discard. */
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
        if (game == null || subject == null || subject.isContested()) {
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
                            PlayerView ctrl = resolvePlayerView(actionView.game(), actionView.controllerId());
                            if (ctrl == null) {
                                return List.of();
                            }
                            List<CardView> lib = ctrl.library();
                            int count = Math.min(5, lib.size());
                            return lib.subList(0, count).stream().map(View::id).toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView ctrl = resolvePlayerView(game, actionView.controllerId());
                    if (ctrl != null) {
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
                    }
                    ActionModifierReactionHelpers.resolveParentAction(game, actionView).ifPresent(parent -> {
                        parent.set(Attributes.POST_ACTION_DONE, true);
                        game.queue().push(Events.resolveAction(parent.id()));
                    });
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
                        .description("Choose whether to look at hand and discard a random card")
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem(
                                        "DISCARD", "Look at hand and discard 1 card at random"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Decline")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.optionalString(Attributes.OPTION).orElse("PASS");
                    if (!"DISCARD".equalsIgnoreCase(choice)) {
                        return;
                    }
                    View ilonka = actionView.subject().orElse(null);
                    UUID targetPlayerId = actionView.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (ilonka == null || targetPlayerId == null || ilonka.isUsedThisTurn("201673:discard")) {
                        return;
                    }
                    PlayerView targetPlayer = resolvePlayerView(game, targetPlayerId);
                    if (targetPlayer == null || targetPlayer.hand().isEmpty()) {
                        return;
                    }
                    ilonka.markUsedThisTurn("201673:discard");
                    List<CardView> hand = targetPlayer.hand();
                    String seenNames = hand.stream()
                            .map(c -> c.optionalCard().map(card -> card.get(Card.NAME)).orElse("card"))
                            .collect(Collectors.joining(", "));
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
        if (game == null || victimId == null || actingPlayerId == null || victimId.equals(actingPlayerId)) {
            return false;
        }
        PlayerView victim = resolvePlayerView(game, victimId);
        PlayerView actorPlayer = resolvePlayerView(game, actingPlayerId);
        if (victim == null || victim.isOusted() || actorPlayer == null || actorPlayer.isOusted()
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
