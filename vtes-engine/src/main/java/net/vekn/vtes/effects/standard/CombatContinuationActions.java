package net.vekn.vtes.effects.standard;

import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.effects.standard.StandardGameActions.ANARCH_FREE_PRESS_HUNT;
import static net.vekn.vtes.effects.standard.StandardGameActions.BLEED;
import static net.vekn.vtes.effects.standard.StandardGameActions.ENCHANTING_GAZE_FAIL_BLOCK;
import static net.vekn.vtes.effects.standard.StandardGameActions.GNAEUS_UNLOCK_DAMAGE;
import static net.vekn.vtes.effects.standard.StandardGameActions.POCKET_OUT_OF_TIME_QUEUE_COMBAT;
import static net.vekn.vtes.effects.standard.StandardGameActions.REVELATION_OF_THE_SERPENT_UNLOCK;
import static net.vekn.vtes.effects.standard.StandardGameActions.RUTORS_HAND_DECISION;
import static net.vekn.vtes.effects.standard.StandardGameActions.SHOW_OF_FORCE_STRENGTH_INF;
import static net.vekn.vtes.effects.standard.StandardGameActions.SHOW_OF_FORCE_STRENGTH_SUP;
import static net.vekn.vtes.effects.standard.StandardGameActions.applyNonCombatAggravatedDamage;
import static net.vekn.vtes.effects.standard.StandardGameActions.burnCorruptionCounters;
import static net.vekn.vtes.effects.standard.StandardGameActions.corruptionCounters;
import static net.vekn.vtes.effects.standard.StandardGameActions.eligibleHuntingGroundTargets;
import static net.vekn.vtes.effects.standard.StandardGameActions.finishParentFollowUp;
import static net.vekn.vtes.effects.standard.StandardGameActions.gainBloodCapped;
import static net.vekn.vtes.effects.standard.StandardGameActions.isControlledBy;
import static net.vekn.vtes.effects.standard.StandardGameActions.openFollowUpPrompt;
import static net.vekn.vtes.effects.standard.StandardGameActions.payBlood;
import static net.vekn.vtes.effects.standard.StandardGameActions.payPool;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolvePlayerView;

/**
 * Domain helpers for combat-card effects, multi-combat continuation, and combat/post-combat resolution.
 */
public final class CombatContinuationActions {
    private CombatContinuationActions() {
    }

    /**
     * Returns {@code true} if {@code playerId} controls at least one uncontested in-play
     * vampire matching {@code cardId}.
     *
     * @param game     the current game instance
     * @param playerId controller player UUID
     * @param cardId   crypt card ID
     * @return {@code true} when such a vampire is in play and uncontested
     */
    public static boolean hasInPlayVampire(Game game, UUID playerId, String cardId) {
        if (game == null || playerId == null || cardId == null) {
            return false;
        }
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && playerId.equals(v.controllerId())
                && CardRequirements.isVampire().test(game, v)
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Fires {@code Gnaeus Aemilius Augustinus}'s unlock-phase prompt when {@code active}
     * controls a ready uncontested Gnaeus and has a non-ousted prey with a ready minion.
     *
     * @param game   the current game instance
     * @param active the active player entering unlock phase
     */
    public static void maybeTriggerGnaeusUnlock(Game game, PlayerView active) {
        if (game == null || active == null || active.isOusted()) {
            return;
        }
        boolean hasReadyGnaeus = game.views().anyMatch(v -> !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && active.id().equals(v.controllerId())
                && "201712".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasReadyGnaeus) {
            return;
        }
        PlayerView prey = active.optionalId(Attributes.PREY)
                .map(id -> game.view().player(id))
                .filter(p -> !p.isOusted())
                .orElse(null);
        if (prey == null) {
            return;
        }
        boolean preyHasReadyMinion = game.views().anyMatch(v -> !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && prey.id().equals(v.controllerId())
                && CardRequirements.isMinion().test(game, v));
        if (!preyHasReadyMinion) {
            return;
        }
        openFollowUpPrompt(game, GNAEUS_UNLOCK_DAMAGE, prey.id(), prey.id(), null, Map.of());
    }

    /**
     * Creates the {@code Gnaeus Aemilius Augustinus} unlock-phase prompt allowing the prey
     * to choose one ready minion they control to take 1 unpreventable damage.
     *
     * @return the {@link GameActionDefinition} for Gnaeus unlock damage
     */
    public static GameActionDefinition gnaeusUnlockDamageDecision() {
        return GameActionDefinitionBuilder.create(GNAEUS_UNLOCK_DAMAGE)
                .name("Gnaeus Aemilius Augustinus: Choose Ready Minion for 1 Unpreventable Damage")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready minion you control to take 1 unpreventable damage")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            UUID ctrlId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> !v.isContested()
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && ctrlId.equals(v.controllerId())
                                            && CardRequirements.isMinion().test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.optionalId(Attributes.TARGET_MINION)
                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(minion -> {
                            if (CardRequirements.isVampire().test(game, minion)) {
                                int blood = minion.optionalInteger(Attributes.BLOOD, 0);
                                if (blood > 0) {
                                    minion.set(Attributes.BLOOD, blood - 1);
                                } else {
                                    minion.moveTo(Region.TORPOR);
                                }
                            } else {
                                int life = minion.optionalInteger(Attributes.LIFE, 0) - 1;
                                if (life <= 0) {
                                    minion.burn(Region.ASH_HEAP);
                                } else {
                                    minion.set(Attributes.LIFE, life);
                                }
                            }
                            game.reconcile();
                        }))
                .build();
    }

    /**
     * Returns {@code true} if {@code subject} has already played {@code Form of Mist}
     * at superior during the current action (or current standalone combat).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the vampire being checked, may be {@code null}
     * @return {@code true} if superior {@code Form of Mist} was already used by {@code subject}
     */
    public static boolean isFormOfMistSuperiorUsed(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        Optional<CombatView> combatOpt = game.view().currentCombat();
        if (combatOpt.isEmpty()) {
            return false;
        }
        CombatView combat = combatOpt.get();
        View scope = combat.parentAction().map(View.class::cast).orElse(combat);
        String raw = scope.optionalString(Attributes.FORM_OF_MIST_SUPERIOR_USED).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String subjectId = subject.id().toString();
        for (String token : raw.split(",")) {
            if (subjectId.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code subject} is the acting vampire in a blocked
     * action's combat and can burn 1 blood to continue the action with superior
     * {@code Form of Mist}.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the vampire being checked, may be {@code null}
     * @return {@code true} if continuing the action is legal
     */
    public static boolean canContinueWithFormOfMistSuperior(Game game, View subject) {
        if (game == null || subject == null || isFormOfMistSuperiorUsed(game, subject)) {
            return false;
        }
        return game.view().currentCombat()
                .flatMap(CombatView::parentAction)
                .filter(a -> subject.id().equals(a.actingMinionId())
                        && a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                .isPresent();
    }

    /**
     * Records that {@code subjectId} has played {@code Form of Mist} at superior
     * during the current action (or current standalone combat).
     *
     * @param combat    the active combat view, may be {@code null}
     * @param subjectId the vampire UUID, may be {@code null}
     */
    public static void recordFormOfMistSuperiorUsed(CombatView combat, UUID subjectId) {
        if (combat == null || subjectId == null) {
            return;
        }
        View scope = combat.parentAction().map(View.class::cast).orElse(combat);
        String idStr = subjectId.toString();
        String existing = scope.optionalString(Attributes.FORM_OF_MIST_SUPERIOR_USED).orElse("");
        if (existing.isBlank()) {
            scope.set(Attributes.FORM_OF_MIST_SUPERIOR_USED, idStr);
            return;
        }
        for (String token : existing.split(",")) {
            if (idStr.equals(token.trim())) {
                return;
            }
        }
        scope.set(Attributes.FORM_OF_MIST_SUPERIOR_USED, existing + "," + idStr);
    }

    /**
     * Resolves superior {@code Form of Mist [PRO]}: when the acting vampire chose to
     * continue the action after combat ends ({@code continueActionAfterCombat}) and
     * was blocked, burns 1 blood and grants {@code +1 stealth} to the parent action;
     * otherwise clears {@code continueActionAfterCombat} so combat ends normally.
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param striker  the striking vampire view
     * @param source   the strike source view
     * @param declared the declared strike
     * @param opposing the opposing declared strike
     */
    public static void resolveFormOfMistSuperiorStrike(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        if (combat == null || declared == null || !declared.continueActionAfterCombat()) {
            return;
        }
        ActionView parentAction = combat.parentAction().orElse(null);
        boolean canContinue = parentAction != null
                && striker != null
                && striker.id().equals(parentAction.actingMinionId())
                && parentAction.outcome().orElse(null) == ActionOutcome.BLOCKED
                && striker.optionalInteger(Attributes.BLOOD, 0) >= 1;
        if (canContinue) {
            combat.set(Attributes.FORM_OF_MIST_CONTINUE_PENDING, true);
        } else {
            combat.setContinueActionAfterCombat(false);
        }
    }

    static ActionEffectDefinition enchantingGazeFailBlockEffect() {
        return ActionEffectDefinition.modifier()
                .id(ENCHANTING_GAZE_FAIL_BLOCK)
                .onAttach((game, action, effect) -> {
                    int uses = action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0);
                    if (uses > 0) {
                        action.set(Attributes.ENCHANTING_GAZE_FAIL_USES, uses - 1);
                        action.blockingMinion().ifPresent(blocker -> {
                            if (burnCorruptionCounters(blocker, action.actingPlayerId(), 1)) {
                                action.failCurrentBlock();
                            }
                        });
                    }
                })
                .build();
    }

    static GameActionDefinition enchantingGazeFailBlock() {
        return GameActionDefinitionBuilder.create(ENCHANTING_GAZE_FAIL_BLOCK)
                .name("Enchanting Gaze: Fail Block Attempt")
                .modifier(enchantingGazeFailBlockEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT),
                        CardRequirements.hasBlockingMinion(),
                        (game, subject) -> game != null && subject != null
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId())
                                                && a.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0) > 0
                                                && a.blockingMinion()
                                                        .map(b -> corruptionCounters(b, a.actingPlayerId()) >= 1)
                                                        .orElse(false))
                                        .isPresent()))
                .build();
    }

    /**
     * Triggers the optional superior {@code Revelation of the Serpent [PRE][PRO]}
     * follow-up prompt after a successful bleed if the target Methuselah controls
     * at least one ready minion with at least 2 of the acting player's corruption
     * counters.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the resolved bleed action view, may be {@code null}
     * @param effect the attached action effect view, may be {@code null}
     */
    public static void triggerRevelationOfTheSerpentUnlock(Game game, ActionView action, ActionEffectView effect) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (action.actionKind() != ActionKind.BLEED) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY);
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        if (actorOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        UUID targetPlayerId = targetOpt.get().id();
        boolean hasEligibleTarget = game.views()
                .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isMinion().test(game, v)
                        && corruptionCounters(v, actingPlayerId) >= 2);
        if (hasEligibleTarget) {
            openFollowUpPrompt(game, REVELATION_OF_THE_SERPENT_UNLOCK, actingPlayerId,
                    actorOpt.get().id(), null,
                    Map.of(Attributes.TARGET_PLAYER, targetPlayerId.toString()));
        }
    }

    static GameActionDefinition revelationOfTheSerpentUnlock() {
        return GameActionDefinitionBuilder.create(REVELATION_OF_THE_SERPENT_UNLOCK)
                .name("Revelation of the Serpent: Burn 2 Corruption Counters to Unlock")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(actionView -> {
                            UUID targetPlayerId = actionView.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (targetPlayerId == null) {
                                return List.of();
                            }
                            UUID actingPlayerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && isMinion().test(actionView.game(), v)
                                            && corruptionCounters(v, actingPlayerId) >= 2)
                                    .map(View::id)
                                    .toList();
                        })
                        .build()
                        .withDescription("Choose a minion with 2+ corruption counters to unlock (or leave empty to decline)"))
                .evaluate((game, actionView) -> {
                    String raw = actionView.optionalString(Attributes.TARGET_MINION).orElse("").trim();
                    if (!raw.isEmpty() && !"none".equalsIgnoreCase(raw) && !"skip".equalsIgnoreCase(raw)) {
                        UUID targetId = UUID.fromString(raw);
                        View target = game.getView(targetId);
                        if (burnCorruptionCounters(target, actionView.controllerId(), 2)) {
                            actionView.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                        }
                    }
                })
                .build();
    }

    /**
     * Returns {@code true} if a combat is currently queued on the {@link net.vekn.vtes.views.GameView}.
     *
     * @param game the current game instance, may be {@code null}
     * @return {@code true} when a queued combat is present
     */
    public static boolean hasQueuedCombat(Game game) {
        return game != null && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent();
    }

    /**
     * Returns {@code true} if {@code subject} is in an active combat at
     * {@link CombatStep#END_OF_COMBAT} and both combatants remain ready and
     * staying in the ready region (eligible to start a new round).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the combatant view, may be {@code null}
     * @return {@code true} when a new round can be started from {@code END_OF_COMBAT}
     */
    public static boolean canStartNewRoundAtEndOfCombat(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.END_OF_COMBAT
                        && c.isCombatant(subject.id())
                        && c.areBothCombatantsReadyAndStaying())
                .isPresent();
    }

    /**
     * Returns {@code true} if {@code subject} can queue a new combat from
     * {@link CombatStep#END_OF_COMBAT} (both combatants ready/staying and no
     * combat is already queued).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the combatant view, may be {@code null}
     * @return {@code true} when a new combat can be queued
     */
    public static boolean canQueueCombatAtEndOfCombat(Game game, View subject) {
        return canStartNewRoundAtEndOfCombat(game, subject) && !hasQueuedCombat(game);
    }

    /**
     * Queues a new combat between the current combat's acting and defending
     * minions when {@code combat} ends, canceling any pending after-combat
     * action-continuation effects (such as superior {@code Form of Mist}).
     *
     * @param game   the current game instance, may be {@code null}
     * @param combat the active combat view, may be {@code null}
     */
    public static void queueNextCombatFromEndOfCombat(Game game, CombatView combat) {
        if (game == null || combat == null) {
            return;
        }
        combat.cancelAfterCombatEffects();
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, combat.actingMinionId());
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, combat.defendingMinionId());
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, combat.parentActionId().orElse(null));
    }

    /**
     * Launches a queued combat belonging to {@code action} if present and both
     * combatants are still ready and uncontested, leaving {@code action} in
     * {@link ActionState#IN_COMBAT}.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the suspended parent action view, may be {@code null}
     * @return {@code true} if a new combat was launched for {@code action}
     */
    public static boolean launchQueuedCombatForActionIfPresent(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (game.view().currentCombatId().isPresent()) {
            return false;
        }
        UUID parentId = game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).orElse(null);
        if (!action.id().equals(parentId)) {
            return false;
        }
        UUID actingId = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).orElse(null);
        UUID defendingId = game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).orElse(null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
        if (actingId == null || defendingId == null) {
            return false;
        }
        boolean actingReady = game.views().anyMatch(v -> actingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        boolean defendingReady = game.views().anyMatch(v -> defendingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        if (actingReady && defendingReady) {
            CombatView.createFromAction(game, action, defendingId, true);
            return true;
        }
        return false;
    }

    static CombatEffectDefinition pocketOutOfTimeQueueCombatEffect() {
        return CombatEffectDefinition.builder(POCKET_OUT_OF_TIME_QUEUE_COMBAT)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.END_OF_COMBAT)
                .initialUses(1)
                .onAttach((game, combat, effectView) -> {
                    effectView.subject().ifPresent(s -> payBlood(s, 1));
                    queueNextCombatFromEndOfCombat(game, combat);
                })
                .build();
    }

    static GameActionDefinition pocketOutOfTimeQueueCombat() {
        return GameActionDefinitionBuilder.create(POCKET_OUT_OF_TIME_QUEUE_COMBAT)
                .name("Pocket Out of Time: Burn 1 Blood to Queue Combat")
                .combat(pocketOutOfTimeQueueCombatEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        StandardGameActions::canQueueCombatAtEndOfCombat,
                        (game, subject) -> game != null && subject != null && game.view().currentCombat()
                                .flatMap(CombatView::parentAction)
                                .filter(a -> subject.id().equals(a.actingMinionId())
                                        && a.optionalBoolean(Attributes.POCKET_OUT_OF_TIME_ACTIVE, false))
                                .isPresent()))
                .build();
    }

    /**
     * Returns {@code true} if {@code subject} has already played {@code Quickness}
     * in the current round of the active combat.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the vampire being checked, may be {@code null}
     * @return {@code true} if {@code Quickness} was already played this round
     */
    public static boolean isQuicknessUsedThisRound(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return subject.isUsedInCombatRound("101538");
    }

    /**
     * Records that {@code subject} played {@code Quickness} in the current round
     * of {@code combat}.
     *
     * @param combat  the active combat view, may be {@code null}
     * @param subject the vampire view, may be {@code null}
     */
    public static void recordQuicknessUsedThisRound(CombatView combat, View subject) {
        if (combat == null || subject == null) {
            return;
        }
        subject.markUsedInCombatRound("101538");
    }

    static CombatEffectDefinition showOfForceStrengthInfEffect() {
        return showOfForceStrengthEffect(SHOW_OF_FORCE_STRENGTH_INF, 1);
    }

    static CombatEffectDefinition showOfForceStrengthSupEffect() {
        return showOfForceStrengthEffect(SHOW_OF_FORCE_STRENGTH_SUP, 2);
    }

    private static CombatEffectDefinition showOfForceStrengthEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .initialUses(1)
                .delta(Attributes.STRENGTH, amount, "+" + amount + " strength from Show of Force")
                .onAttach((game, combat, effectView) -> combat.markUsedInCombat("101772"))
                .build();
    }

    static GameActionDefinition showOfForceStrengthInf() {
        return showOfForceStrengthAction(SHOW_OF_FORCE_STRENGTH_INF, showOfForceStrengthInfEffect(), false, 1);
    }

    static GameActionDefinition showOfForceStrengthSup() {
        return showOfForceStrengthAction(SHOW_OF_FORCE_STRENGTH_SUP, showOfForceStrengthSupEffect(), true, 2);
    }

    private static GameActionDefinition showOfForceStrengthAction(
            String id,
            CombatEffectDefinition effectDef,
            boolean superior,
            int amount) {
        return GameActionDefinitionBuilder.create(id)
                .name("Show of Force: +" + amount + " Strength")
                .combat(effectDef)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> game != null && subject != null && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                        && c.round() == 1
                                        && !c.isUsedInCombat("101772"))
                                .flatMap(CombatView::parentAction)
                                .filter(a -> "101772".equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        && subject.id().equals(a.actingMinionId())
                                        && (superior ? "101772_2" : "101772").equals(a.definition().id()))
                                .isPresent()))
                .build();
    }

    static GameActionDefinition anarchFreePressHunt() {
        return GameActionDefinitionBuilder.create(ANARCH_FREE_PRESS_HUNT)
                .name("The Anarch Free Press: Lock to Add 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.ANARCH_FREE_PRESS_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock The Anarch Free Press for +1 blood")
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("YES", "Lock The Anarch Free Press (+1 blood)"),
                                new ArgumentPromptSpec.OptionItem("NO", "Decline")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.optionalString(Attributes.ANARCH_FREE_PRESS_CHOICE).orElse("NO").trim();
                    if ("YES".equalsIgnoreCase(choice)) {
                        actionView.optionalId(Attributes.TARGET_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(press -> press.isInPlay()
                                        && !press.isContested()
                                        && !press.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(press -> {
                                    press.set(Attributes.LOCKED, true);
                                    actionView.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .ifPresent(actor -> actor.set(Attributes.BLOOD,
                                                    actor.optionalInteger(Attributes.BLOOD, 0) + 1));
                                });
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Creates the unlock-phase action for {@code Carfax Abbey}: feeds 1 ready
     * Anarch you control, or up to 2 different ready Anarchs if you control a
     * ready Baron.
     *
     * @return configured in-play {@code Carfax Abbey} unlock action builder
     */
    public static GameActionDefinitionBuilder carfaxAbbeyGainBlood() {
        return GameActionDefinitionBuilder.create()
                .use()
                .description((game, subject) -> {
                    boolean hasBaron = subject != null
                            && controlsMinionMatching(
                                    allOf(isReady(), isVampire(), CardRequirements.hasTitle(Title.BARON)))
                                    .test(game, subject);
                    return hasBaron
                            ? "(Baron) Two Anarchs gain 1 blood each"
                            : "Anarch gains 1 blood";
                })
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || !(subject instanceof PlayerView player)
                            || !isControlledBy(provider, player.id())) {
                        return false;
                    }
                    return provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                            && !eligibleHuntingGroundTargets(game, player, hasSect(Sect.ANARCH)).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose ready Anarch vampire(s) you control to gain 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 2)
                        .maxSelections(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            boolean hasBaron = controlsMinionMatching(
                                    allOf(isReady(), isVampire(), CardRequirements.hasTitle(Title.BARON)))
                                    .test(actionView.game(), player);
                            int eligibleCount = eligibleHuntingGroundTargets(
                                    actionView.game(), player, hasSect(Sect.ANARCH)).size();
                            return Math.max(1, Math.min(eligibleCount, hasBaron ? 2 : 1));
                        })
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                hasSect(Sect.ANARCH)))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, player.id())
                            || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    boolean hasBaron = controlsMinionMatching(
                            allOf(isReady(), isVampire(), CardRequirements.hasTitle(Title.BARON)))
                            .test(game, player);
                    int maxTargets = hasBaron ? 2 : 1;
                    String raw = actionView.optionalString(Attributes.TARGET_MINION).orElse("");
                    Set<UUID> fed = new java.util.LinkedHashSet<>();
                    for (String part : raw.split(",")) {
                        if (part.isBlank() || fed.size() >= maxTargets) {
                            continue;
                        }
                        UUID targetId = UUID.fromString(part.trim());
                        if (!fed.add(targetId)) {
                            continue;
                        }
                        View target = game.getView(targetId);
                        if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                            continue;
                        }
                        target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                        gainBloodCapped(target, 1);
                    }
                    if (!fed.isEmpty()) {
                        provider.set(Attributes.HUNTING_GROUND_USED, 1);
                    }
                });
    }

    /**
     * Resolves {@code Heroic Might}: puts the card in play attached to the acting
     * vampire and records its discipline level ({@code inferior} or
     * {@code superior}).
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} if played at superior Potence
     */
    public static void resolveAttachHeroicMight(Game game, ActionView action, boolean superior) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion().orElse(null);
        View card = action.sourceCard().orElse(null);
        if (actor == null || card == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        card.set(Attributes.EFFECT_LEVEL,
                superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR);
        actor.attachView(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
    }

    /**
     * Returns {@code true} if {@code minion} has one or more hostage counters
     * placed by {@code Carver's Meat Packing and Storage}.
     *
     * @param minion the minion view, may be {@code null}
     * @return {@code true} if hostage counters are present
     */
    public static boolean hasHostageCounters(View minion) {
        return minion != null && minion.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0;
    }

    private static boolean isAnimalRetainer(Card card) {
        return card != null
                && "Retainer".equals(card.get(Card.TYPE))
                && card.hasSubtype("Animal");
    }

    private static int startingAnimalRetainerLife(Game game, View subject, Card card) {
        if (hasSuperiorDiscipline("ani").test(game, subject)) {
            int superiorLife = CardCostCalculator.parsePrintedCost(card, Attributes.SUPERIOR_LIFE);
            if (superiorLife > 0) {
                return superiorLife;
            }
        }
        int printedLife = CardCostCalculator.parsePrintedCost(card, Card.LIFE);
        return printedLife > 0 ? printedLife : 1;
    }

    /**
     * Returns entity UUIDs of animal retainer cards in {@code actingMinion}'s
     * controller's hand that can be employed via
     * {@code Biothaumaturgic Experiment [tha]} (ignoring clan/sect/discipline
     * requirements, paying normal blood/pool cost plus {@code extraPoolRequired}).
     *
     * @param game              the current game instance, may be {@code null}
     * @param actingMinion      the acting minion view, may be {@code null}
     * @param extraPoolRequired additional pool cost required for the action card
     *                          itself
     * @return list of eligible hand card entity UUIDs
     */
    public static List<UUID> eligibleAnimalRetainersInHand(
            Game game, View actingMinion, int extraPoolRequired) {
        if (game == null || actingMinion == null
                || Boolean.parseBoolean(actingMinion.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return List.of();
        }
        PlayerView controller = resolvePlayerView(game, actingMinion.controllerId());
        if (controller == null) {
            return List.of();
        }
        int availablePool = controller.pool();
        int availableBlood = actingMinion.optionalInteger(Attributes.BLOOD, 0);
        List<UUID> result = new ArrayList<>();
        for (View cardView : controller.hand()) {
            Card card = cardView.optionalCard().orElse(null);
            if (!isAnimalRetainer(card)) {
                continue;
            }
            if (card.isUnique() && game.views().anyMatch(v -> v.isInPlay()
                    && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
                continue;
            }
            int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
            int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
            if (availablePool >= extraPoolRequired + poolCost && availableBlood >= bloodCost) {
                result.add(cardView.id());
            }
        }
        return List.copyOf(result);
    }

    /**
     * Resolves {@code Biothaumaturgic Experiment [tha]}: employs the chosen animal
     * retainer from the acting player's hand onto the acting vampire, ignoring
     * requirements and paying its printed blood/pool cost as normal.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveBiothaumaturgicExperimentInferior(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion().orElse(null);
        UUID targetCardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (actor == null || targetCardId == null
                || Boolean.parseBoolean(actor.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return;
        }
        View retainer = game.views().filter(v -> targetCardId.equals(v.id())).findFirst().orElse(null);
        if (retainer == null
                || retainer.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return;
        }
        Card card = retainer.optionalCard().orElse(null);
        if (!isAnimalRetainer(card)) {
            return;
        }
        PlayerView controller = resolvePlayerView(game, actor.controllerId());
        if (controller == null) {
            return;
        }
        int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        if (poolCost > 0) {
            payPool(game, controller, poolCost);
        }
        if (bloodCost > 0) {
            payBlood(actor, bloodCost);
        }
        retainer.set(Attributes.LIFE, startingAnimalRetainerLife(game, actor, card));
        retainer.moveTo(Region.IN_PLAY);
        actor.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        actor.reconcile();
        controller.reconcile();
        game.reconcile();
    }

    /**
     * Resolves {@code Biothaumaturgic Experiment [THA]}: puts the card in play
     * attached to the chosen minion controlled by the acting player (+1 strength
     * and 1 optional maneuver each combat).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, must not be {@code null}
     */
    public static void resolveBiothaumaturgicExperimentSuperior(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View card = action.sourceCard().orElse(null);
        UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (card == null || targetMinionId == null) {
            return;
        }
        View target = game.views().filter(v -> targetMinionId.equals(v.id())).findFirst().orElse(null);
        if (target == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        target.attachView(card);
        target.reconcile();
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        game.reconcile();
    }

    /**
     * Resolves {@code Rutor's Hand}: attaches the card to the acting vampire
     * locked, then applies 1 unpreventable environmental aggravated damage — or, at
     * superior {@code [THA]} when the vampire has at least 3 blood, opens
     * {@link #RUTORS_HAND_DECISION} allowing the controller to burn 3 blood to be
     * immune to that aggravated damage.
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} if played at superior Blood Sorcery/Thaumaturgy
     */
    public static void resolveRutorsHand(Game game, ActionView action, boolean superior) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion().orElse(null);
        View card = action.sourceCard().orElse(null);
        if (actor == null || card == null) {
            return;
        }
        card.set(Attributes.LOCKED, true);
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        card.syncProvidedGameActions();
        actor.reconcile();
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        game.reconcile();

        if (superior && actor.optionalInteger(Attributes.BLOOD, 0) >= 3) {
            openFollowUpPrompt(
                    game,
                    RUTORS_HAND_DECISION,
                    action.actingPlayerId(),
                    action.actingPlayerId(),
                    action.id(),
                    Map.of(Attributes.TARGET_MINION, actor.id().toString()));
        } else {
            applyNonCombatAggravatedDamage(game, actor, 1);
        }
    }

    /**
     * Builds the {@link #RUTORS_HAND_DECISION} follow-up prompt allowing the
     * controller of a vampire who resolved {@code Rutor's Hand [THA]} to burn 3
     * blood to be immune to its 1 aggravated damage, or take the aggravated damage.
     *
     * @return the {@code 101664:decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition rutorsHandDecision() {
        return GameActionDefinitionBuilder.create(RUTORS_HAND_DECISION)
                .name("Rutor's Hand [THA]: Burn 3 Blood or Take 1 Aggravated Damage")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.RUTORS_HAND_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 3 blood or take 1 aggravated damage")
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("BURN_3_BLOOD", "Burn 3 blood (immune to damage)"),
                                new ArgumentPromptSpec.OptionItem("TAKE_DAMAGE", "Take 1 aggravated damage")))
                        .build())
                .evaluate((game, actionView) -> {
                    UUID actorId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View actor = game.views().filter(v -> actorId.equals(v.id())).findFirst().orElse(null);
                    if (actor == null) {
                        return;
                    }
                    String choice = actionView.mandatoryString(Attributes.RUTORS_HAND_CHOICE);
                    if ("BURN_3_BLOOD".equalsIgnoreCase(choice)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 3) {
                        payBlood(actor, 3);
                    } else {
                        applyNonCombatAggravatedDamage(game, actor, 1);
                    }
                    game.reconcile();
                })
                .build();
    }

    /**
     * Returns entity UUIDs of combat cards (including hybrid cards whose type
     * includes {@code Combat}) currently in {@code playerId}'s hand.
     *
     * @param game     the current game instance, may be {@code null}
     * @param playerId Methuselah entity UUID, may be {@code null}
     * @return list of matching hand card entity UUIDs
     */
    public static List<UUID> eligibleCombatCardsInHand(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        PlayerView player = resolvePlayerView(game, playerId);
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(v -> v.optionalCard()
                        .map(c -> c.get(Card.TYPE))
                        .map(t -> t.contains("Combat"))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Discards {@code cardId} from {@code playerId}'s hand directly to their ash
     * heap without drawing a replacement card (used when discarding as a cost, e.g.
     * {@code Haqim's Law: Retribution}).
     *
     * @param game     the current game instance, may be {@code null}
     * @param playerId Methuselah entity UUID, may be {@code null}
     * @param cardId   hand card entity UUID to discard, may be {@code null}
     */
    public static void discardCardFromHandWithoutDraw(Game game, UUID playerId, UUID cardId) {
        if (game == null || playerId == null || cardId == null) {
            return;
        }
        PlayerView player = resolvePlayerView(game, playerId);
        if (player == null) {
            return;
        }
        View card = game.views().filter(v -> cardId.equals(v.id())).findFirst().orElse(null);
        if (card == null
                || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return;
        }
        card.set(Attributes.INDEX, player.ashHeap().size());
        card.moveTo(Region.ASH_HEAP);
        List<View> remaining = new ArrayList<>(player.hand());
        remaining.removeIf(v -> cardId.equals(v.id()));
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
    }

    /**
     * Returns {@code true} if the current {@link GameWindow#CANCEL_WINDOW} contains
     * a {@link Card#isFrenzy() frenzy} card being played on a Salubri controlled by
     * {@code controllerId} (for {@code Meditative Grove}).
     *
     * @param game         the current game instance, may be {@code null}
     * @param controllerId Methuselah entity UUID controlling {@code Meditative Grove}
     * @return {@code true} if a frenzy card is being played on a controlled Salubri
     */
    public static boolean isFrenzyPlayedOnControlledSalubri(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null) {
            return false;
        }
        boolean isFrenzy = currentGa.provider()
                .flatMap(View::optionalCard)
                .map(Card::isFrenzy)
                .orElse(false);
        if (!isFrenzy) {
            return false;
        }
        java.util.function.Predicate<View> isControlledSalubri = v -> v != null
                && controllerId.equals(v.controllerId())
                && isVampire().test(game, v)
                && hasClan("Salubri").test(game, v);
        // 1. Explicit minion target argument
        UUID targetId = currentGa.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (targetId != null) {
            View target = game.views().filter(v -> targetId.equals(v.id())).findFirst().orElse(null);
            if (isControlledSalubri.test(target)) {
                return true;
            }
        }
        // 2. Subject minion itself is a controlled Salubri
        if (currentGa.subject().filter(isControlledSalubri).isPresent()) {
            return true;
        }
        // 3. Frenzy card played in combat against a controlled Salubri
        CombatView combat = game.view().currentCombat().orElse(null);
        UUID subjectId = currentGa.subjectId().orElse(null);
        if (combat != null && subjectId != null && combat.isCombatant(subjectId)) {
            UUID oppId = combat.opposingMinionId(subjectId);
            View opp = game.views().filter(v -> oppId.equals(v.id())).findFirst().orElse(null);
            return isControlledSalubri.test(opp);
        }
        return false;
    }
}
