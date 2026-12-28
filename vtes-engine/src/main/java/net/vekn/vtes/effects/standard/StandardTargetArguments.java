package net.vekn.vtes.effects.standard;

import net.vekn.vtes.effects.EngineConstants;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Shared target-argument builders and validators extracted from {@link StandardGameActions} to keep
 * the primary facade class concise and maintainable.
 */
public final class StandardTargetArguments {


    private StandardTargetArguments() {
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting the currently declared blocking
     * minion matching {@code requirement}.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be controlled by the reacting player
     * @param requirement    additional requirement predicate tested against the blocking minion
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument blockingMinionTargetArgument(
            boolean ownControlOnly,
            BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, EngineConstants.ERR_REQUIREMENT_NULL);
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose the blocking minion")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.view().currentAction()
                            .flatMap(ActionView::blockingMinionId)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(target -> !ownControlOnly
                                    || target.optionalId(Attributes.CONTROLLER)
                                    .map(actionView.controllerId()::equals)
                                    .orElse(false))
                            .filter(target -> requirement.test(game, target))
                            .map(target -> List.of(target.id()))
                            .orElse(List.of());
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a locked ready minion controlled
     * by the reacting player that can unlock and attempt to block right now.
     *
     * @param minionRequirement additional requirement tested against candidate minions
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument unlockAndBlockTargetArgument(BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, EngineConstants.ERR_MINION_REQUIREMENT_NULL);
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a locked minion to unlock and attempt to block")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID ctrlId = actionView.controllerId();
                    return game.views()
                            .filter(v -> v.optionalId(Attributes.CONTROLLER).map(ctrlId::equals).orElse(false)
                                    && ActionModifierReactionHelpers.canMinionAttemptUnlockBlock(game, v)
                                    && minionRequirement.test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Returns an argument validator matching the currently declared blocking minion.
     *
     * @param ownControlOnly {@code true} to require controller match
     * @param requirement    additional requirement predicate
     * @return validation predicate
     */
    public static BiPredicate<GameActionView, String> blockingMinionTargetValidator(
            boolean ownControlOnly,
            BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, EngineConstants.ERR_REQUIREMENT_NULL);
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
     * Returns an argument validator matching a locked minion eligible to unlock and attempt to block.
     *
     * @param minionRequirement additional requirement predicate
     * @return validation predicate
     */
    public static BiPredicate<GameActionView, String> unlockAndBlockTargetValidator(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, EngineConstants.ERR_MINION_REQUIREMENT_NULL);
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
                        && ActionModifierReactionHelpers.canMinionAttemptUnlockBlock(game, target)
                        && minionRequirement.test(game, target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a minion matching
     * {@code minionRequirement} in the specified {@code regions} (defaulting to {@link Region#READY}).
     *
     * @param minionRequirement requirement predicate
     * @param regions           candidate regions
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument minionTargetArgument(
            BiPredicate<Game, View> minionRequirement,
            Region... regions) {
        Objects.requireNonNull(minionRequirement, EngineConstants.ERR_MINION_REQUIREMENT_NULL);
        Region[] effectiveRegions = (regions == null || regions.length == 0)
                ? new Region[]{Region.READY}
                : regions;
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a minion")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(effectiveRegions)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> !v.isAnyContested()
                                    && isMinion().test(game, v)
                                    && minionRequirement.test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a ready minion controlled by
     * another Methuselah.
     *
     * @param minionRequirement requirement predicate
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument otherControllerMinionTargetArgument(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, EngineConstants.ERR_MINION_REQUIREMENT_NULL);
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready minion controlled by another Methuselah")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID ctrlId = actionView.controllerId();
                    return game.views()
                            .filter(v -> isMinion().test(game, v)
                                    && !v.isAnyContested()
                                    && minionRequirement.test(game, v)
                                    && !ctrlId.equals(v.controllerId()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a vampire controlled by the
     * action controller in {@code regions} (defaulting to {@link Region#READY} and {@link Region#TORPOR}).
     *
     * @param vampireRequirement requirement predicate
     * @param regions            candidate regions
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument controlledVampireTargetArgument(
            BiPredicate<Game, View> vampireRequirement,
            Region... regions) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        Region[] effectiveRegions = (regions == null || regions.length == 0)
                ? new Region[]{Region.READY, Region.TORPOR}
                : regions;
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a vampire you control")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(effectiveRegions)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID ctrlId = actionView.controllerId();
                    return game.views()
                            .filter(v -> v.optionalId(Attributes.CONTROLLER).map(ctrlId::equals).orElse(false)
                                    && !v.isAnyContested()
                                    && isVampire().test(game, v)
                                    && vampireRequirement.test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Returns an argument validator matching a minion satisfying {@code minionRequirement}.
     *
     * @param minionRequirement requirement predicate
     * @return validation predicate
     */
    public static BiPredicate<GameActionView, String> minionTargetValidator(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, EngineConstants.ERR_MINION_REQUIREMENT_NULL);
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
     * Returns an argument validator matching a controlled vampire satisfying {@code vampireRequirement}.
     *
     * @param vampireRequirement requirement predicate
     * @return validation predicate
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
     * Returns an argument validator requiring a positive integer amount no greater than the blood
     * on {@link Attributes#TARGET_MINION}.
     *
     * @return validation predicate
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
}
