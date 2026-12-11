package net.vekn.vtes.effects.standard;

import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.effects.standard.StandardGameActions.BLOCK_COST_DECISION;
import static net.vekn.vtes.effects.standard.StandardGameActions.DAWN_OPERATION_DECISION;
import static net.vekn.vtes.effects.standard.StandardGameActions.EYES_OF_THE_WILD_INTERCEPT;
import static net.vekn.vtes.effects.standard.StandardGameActions.FEVER_PITCH_ATTACH_DECISION;
import static net.vekn.vtes.effects.standard.StandardGameActions.TRUE_LOVES_FACE_CANCEL;
import static net.vekn.vtes.effects.standard.StandardGameActions.TRUTH_IN_DARKNESS_UNLOCK;
import static net.vekn.vtes.effects.standard.StandardGameActions.bleed;
import static net.vekn.vtes.effects.standard.StandardGameActions.openFollowUpPrompt;
import static net.vekn.vtes.effects.standard.StandardGameActions.payBlood;
import static net.vekn.vtes.effects.standard.StandardGameActions.payPool;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolvePlayerView;

/**
 * Domain helpers and follow-up decision prompts for action modifiers, reactions, and pre-resolution hooks.
 */
public final class ActionModifierReactionHelpers {
    private ActionModifierReactionHelpers() {
    }

    static Optional<ActionView> resolveParentAction(Game game, GameActionView followUp) {
        return followUp.optionalId(Attributes.ACTION)
                .flatMap(parentId -> game.views()
                        .filter(v -> parentId.equals(v.id()))
                        .filter(ActionView.class::isInstance)
                        .map(ActionView.class::cast)
                        .findFirst());
    }

    static UUID parentActionTargetPlayerId(GameActionView followUp) {
        return resolveParentAction(followUp.game(), followUp)
                .flatMap(ActionView::targetPlayer)
                .map(View::id)
                .orElse(null);
    }

    static void finishParentFollowUp(Game game, GameActionView followUp) {
        followUp.optionalId(Attributes.ACTION).ifPresent(parentId -> {
            resolveParentAction(game, followUp)
                    .ifPresent(parent -> parent.set(Attributes.FOLLOWUP_DONE, true));
            game.queue().push(Events.resolveAction(parentId));
        });
    }

    /**
     * Internal choice game action opened when a newly attached modifier introduces
     * a
     * block-attempt cost while a minion is already attempting to block, letting the
     * defending player pay the cost or withdraw the block attempt.
     *
     * @return the {@code block_cost_decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition blockCostDecision() {
        return GameActionDefinitionBuilder.create(BLOCK_COST_DECISION)
                .name("Pay Block Attempt Cost or Withdraw")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument
                        .builder(Attributes.BLOCK_COST_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> {
                            ActionView parent = resolveParentAction(actionView.game(), actionView).orElse(null);
                            View blocker = actionView.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                                    .orElse(null);
                            String costSpec = actionView.optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
                            List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                            if (parent != null && blocker != null
                                    && parent.canMinionPayBlockAttemptCost(blocker, costSpec)) {
                                items.add(new ArgumentPromptSpec.OptionItem("PAY", "Pay block attempt cost"));
                            }
                            items.add(new ArgumentPromptSpec.OptionItem("WITHDRAW", "Withdraw block attempt"));
                            return items;
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.BLOCK_COST_CHOICE);
                    ActionView parent = resolveParentAction(game, actionView).orElse(null);
                    View blocker = actionView.optionalId(Attributes.TARGET_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .orElse(null);
                    String costSpec = actionView.optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
                    if (parent == null) {
                        return;
                    }
                    if ("PAY".equalsIgnoreCase(choice) && blocker != null
                            && parent.canMinionPayBlockAttemptCost(blocker, costSpec)) {
                        parent.payBlockAttemptCost(blocker, costSpec);
                    } else {
                        parent.withdrawBlockForUnpaidCost();
                    }
                })
                .build();
    }

    /**
     * Adds a block-attempt cost specification to {@code action}. If {@code action}
     * is
     * currently in {@link net.vekn.vtes.enums.ActionState#BLOCK_ATTEMPT} with a
     * declared
     * blocker to whom {@code costSpec} applies, opens {@link #BLOCK_COST_DECISION}
     * for the
     * blocking minion's controller to pay the cost or withdraw the block attempt.
     *
     * @param game     the current game instance
     * @param action   the ongoing action view
     * @param costSpec the block-attempt cost specification (e.g.
     *                 {@code BLOOD_NO_OBL:1})
     */
    public static void applyBlockAttemptCost(Game game, ActionView action, String costSpec) {
        if (game == null || action == null || costSpec == null || costSpec.isBlank()) {
            return;
        }
        action.addBlockAttemptCost(costSpec);
        if (action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
            action.blockingMinion().ifPresent(blocker -> {
                if (action.doesCostSpecApplyTo(blocker, costSpec)) {
                    UUID controllerId = action.currentBlockingPlayerId()
                            .or(() -> blocker.optionalId(Attributes.CONTROLLER))
                            .orElse(action.actingPlayerId());
                    openFollowUpPrompt(game, BLOCK_COST_DECISION, controllerId, controllerId, action.id(),
                            Map.of(Attributes.TARGET_MINION, blocker.id().toString(),
                                    Attributes.BLOCK_ATTEMPT_COSTS, costSpec));
                }
            });
        }
    }

    /**
     * Internal choice game action opened when {@code Dawn Operation [for]} is
     * played
     * while a vampire is attempting to block, letting the blocking player cancel
     * their
     * block attempt or continue blocking.
     *
     * @return the {@code 100501:decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition dawnOperationDecision() {
        return GameActionDefinitionBuilder.create(DAWN_OPERATION_DECISION)
                .name("Dawn Operation: Cancel Block Attempt or Continue")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.DAWN_OPERATION_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to cancel the block attempt or continue")
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("CANCEL_BLOCK", "Cancel block attempt"),
                                new ArgumentPromptSpec.OptionItem("CONTINUE", "Continue blocking")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.DAWN_OPERATION_CHOICE);
                    if ("CANCEL_BLOCK".equalsIgnoreCase(choice)) {
                        resolveParentAction(game, actionView)
                                .ifPresent(ActionView::withdrawBlockForUnpaidCost);
                    }
                })
                .build();
    }

    /**
     * Cancel-window game action allowing the blocking minion's controller to burn 1
     * pool
     * during {@link GameWindow#CANCEL_WINDOW} to cancel
     * {@code True Love's Face [OBF][PRE]}
     * as it is played.
     *
     * @return the {@code 102041:cancel} {@link GameActionDefinition}
     */
    public static GameActionDefinition trueLovesFaceCancel() {
        return GameActionDefinitionBuilder.create(TRUE_LOVES_FACE_CANCEL)
                .name("True Love's Face: Burn 1 Pool to Cancel")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        canPayPool(1),
                        (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            boolean isTrueLovesFaceSup = game.view().currentGameAction()
                                    .map(ga -> "102041_2".equals(ga.definition().id()))
                                    .orElse(false);
                            boolean isBlockingController = game.view().currentAction()
                                    .flatMap(ActionView::currentBlockingPlayerId)
                                    .map(subject.id()::equals)
                                    .orElse(false);
                            return isTrueLovesFaceSup && isBlockingController;
                        }))
                .evaluate((game, actionView) -> {
                    PlayerView player = resolvePlayerView(game, actionView.controllerId());
                    if (player != null) {
                        payPool(game, player, 1);
                    }
                    actionView.cancelParent();
                })
                .build();
    }

    /**
     * Applies {@code Dawn Operation}: upgrades all combat damage inflicted on
     * vampires
     * during the resulting combat to aggravated, and if {@code allowCancel} is
     * {@code true}
     * while a vampire is attempting to block, opens
     * {@link #DAWN_OPERATION_DECISION}.
     *
     * @param game        the current game instance
     * @param action      the ongoing action view
     * @param allowCancel {@code true} for inferior {@code [for]}, {@code false} for
     *                    superior {@code [FOR]}
     */
    public static void applyDawnOperation(Game game, ActionView action, boolean allowCancel) {
        if (game == null || action == null) {
            return;
        }
        action.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true);
        if (allowCancel && action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
            action.blockingMinion()
                    .filter(blocker -> isVampire().test(game, blocker))
                    .ifPresent(blocker -> {
                        UUID controllerId = action.currentBlockingPlayerId()
                                .or(() -> blocker.optionalId(Attributes.CONTROLLER))
                                .orElse(action.actingPlayerId());
                        openFollowUpPrompt(game, DAWN_OPERATION_DECISION, controllerId, controllerId, action.id());
                    });
        }
    }

    /**
     * Internal choice game action opened after a successful bleed with
     * {@code Fever Pitch [FOR]/[PRE]}
     * when the acting vampire does not already have a {@code Fever Pitch} attached,
     * letting the
     * acting player attach it or let it go to the ash heap.
     *
     * @return the {@code 102321:attach_decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition feverPitchAttachDecision() {
        return GameActionDefinitionBuilder.create(FEVER_PITCH_ATTACH_DECISION)
                .name("Fever Pitch: Attach to Acting Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.FEVER_PITCH_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to attach Fever Pitch or decline")
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("YES", "Put Fever Pitch on this vampire"),
                                new ArgumentPromptSpec.OptionItem("NO", "Decline (burn to ash heap)")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.FEVER_PITCH_CHOICE);
                    ActionView parent = resolveParentAction(game, actionView).orElse(null);
                    if ("YES".equalsIgnoreCase(choice) && parent != null) {
                        View card = actionView.optionalId(Attributes.SOURCE_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .orElse(null);
                        View actor = parent.actingMinion().orElse(null);
                        if (card != null && actor != null && actor.isInPlay() && !actor.isContested()) {
                            card.moveTo(Region.IN_PLAY);
                            actor.attachView(card);
                            parent.actingPlayer().ifPresent(PlayerView::reconcile);
                        }
                    }
                    if (parent != null) {
                        parent.set(Attributes.FOLLOWUP_DONE, true);
                        game.queue().push(Events.resolveAction(parent.id()));
                    }
                })
                .build();
    }

    /**
     * Checks whether {@code Fever Pitch [FOR]/[PRE]} should prompt the acting
     * player to attach
     * after a successful bleed ({@code RESOLVED_BLEED_AMOUNT >= 1}).
     *
     * @param game    the current game instance
     * @param action  the resolving action view
     * @param effects the attached action effects
     * @return {@code true} if {@link #FEVER_PITCH_ATTACH_DECISION} was opened
     */
    public static boolean maybePromptFeverPitchAttach(Game game, ActionView action, List<ActionEffectView> effects) {
        if (game == null || action == null || effects == null
                || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)
                || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) < 1) {
            return false;
        }
        View actor = action.actingMinion().orElse(null);
        if (actor == null || !actor.isInPlay() || actor.isContested()) {
            return false;
        }
        boolean alreadyHasFeverPitch = actor.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "102321".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (alreadyHasFeverPitch) {
            return false;
        }
        ActionEffectView fpEffect = effects.stream()
                .filter(e -> "102321".equals(e.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(e -> Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        || "102321_2".equals(e.actionEffectDefinitionId()))
                .findFirst()
                .orElse(null);
        if (fpEffect == null) {
            return false;
        }
        UUID sourceCardId = fpEffect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (sourceCardId == null) {
            return false;
        }
        openFollowUpPrompt(game, FEVER_PITCH_ATTACH_DECISION, action.actingPlayerId(), action.actingPlayerId(),
                action.id(), Map.of(Attributes.SOURCE_CARD, sourceCardId.toString()));
        return true;
    }

    /**
     * Diverts a bleed via {@code Spying Mission [OBF]}: marks the bleed as diverted
     * (0 pool burned,
     * unsuccessful) and attaches {@code Spying Mission} to the acting vampire
     * targeting the
     * bleed's target Methuselah.
     *
     * @param game   the current game instance
     * @param action the ongoing bleed action view
     * @param effect the attached {@code Spying Mission} effect view
     */
    public static void applySpyingMissionDivert(Game game, ActionView action, ActionEffectView effect) {
        if (game == null || action == null || effect == null) {
            return;
        }
        action.set(Attributes.SPYING_MISSION_DIVERTED, true);
        UUID targetPlayerId = action.targetPlayerId().orElse(null);
        View actor = action.actingMinion().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        if (actor != null && card != null && targetPlayerId != null) {
            card.set(Attributes.TARGET_PLAYER, targetPlayerId);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().ifPresent(PlayerView::reconcile);
        }
    }

    /**
     * Puts {@code Loup} into play attached to the acting player and marks
     * {@link Attributes#LOUP_PLAYED_THIS_TURN} on {@link GameView}.
     *
     * @param game   the current game instance
     * @param action the ongoing action view
     * @param effect the attached {@code Loup} effect view
     */
    public static void applyLoup(Game game, ActionView action, ActionEffectView effect) {
        if (game == null || action == null || effect == null) {
            return;
        }
        game.view().set(Attributes.LOUP_PLAYED_THIS_TURN, true);
        PlayerView controller = action.actingPlayer().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        if (controller != null && card != null) {
            card.moveTo(Region.IN_PLAY);
            controller.attachView(card);
            game.checkContest(card);
            controller.reconcile();
        }
    }

    /**
     * Burns all in-play {@code Loup} cards to their owners' ash heaps (at end of
     * turn
     * or after a Toreador performs a successful action).
     *
     * @param game the current game instance
     */
    public static void burnAllInPlayLoups(Game game) {
        if (game == null) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay() && "102273".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(loup -> burnPermanentToAshHeap(game, loup));
    }

    /**
     * Burns all in-play {@code Loup} cards if {@code action}'s acting minion is a
     * Toreador.
     *
     * @param game   the current game instance
     * @param action the successful action view
     */
    public static void burnLoupOnSuccessfulToreadorAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        boolean isToreador = action.actingMinion()
                .map(actor -> CardRequirements.hasClan("Toreador").test(game, actor))
                .orElse(false);
        if (isToreador) {
            burnAllInPlayLoups(game);
        }
    }

    /**
     * Attaches {@code Shadow Cast [OBL]} in {@link Region#IN_PLAY} to the acting
     * vampire,
     * recording the target Methuselah of the directed action.
     *
     * @param game   the current game instance
     * @param action the successful directed action view
     * @param effect the attached {@code Shadow Cast} effect view
     */
    public static void attachShadowCast(Game game, ActionView action, ActionEffectView effect) {
        if (game == null || action == null || effect == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        UUID targetPlayerId = action.targetPlayerId().orElse(null);
        if (actor != null && card != null && targetPlayerId != null) {
            card.set(Attributes.TARGET_PLAYER, targetPlayerId);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().ifPresent(PlayerView::reconcile);
        }
    }

    /**
     * Attaches {@code Shadow Cloak [OBL]} in {@link Region#IN_PLAY} to the acting
     * vampire.
     *
     * @param game   the current game instance
     * @param action the successful action view
     * @param effect the attached {@code Shadow Cloak} effect view
     */
    public static void attachShadowCloak(Game game, ActionView action, ActionEffectView effect) {
        if (game == null || action == null || effect == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        if (actor != null && card != null) {
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().ifPresent(PlayerView::reconcile);
        }
    }

    /**
     * Burns any in-play {@code Shadow Cloak} controlled by {@code playerId} during
     * their Unlock phase.
     *
     * @param game     the current game instance
     * @param playerId the unlocking player UUID
     */
    public static void burnShadowCloaksForPlayer(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "102281".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(cloak -> burnPermanentToAshHeap(game, cloak));
    }

    /**
     * Applies {@code Hedonism}: fails the current block attempt and prevents that
     * minion from
     * attempting to block again, locks both the {@code Hedonism} vampire and the
     * blocking minion,
     * and if {@code queueCombat} is {@code true}, queues a standalone combat
     * between them after
     * the current action resolves.
     *
     * @param game        the current game instance
     * @param action      the ongoing action view
     * @param effect      the attached {@code Hedonism} effect view
     * @param queueCombat {@code true} for inferior {@code [for]/[pre]},
     *                    {@code false} for superior
     */
    public static void applyHedonism(Game game, ActionView action, ActionEffectView effect, boolean queueCombat) {
        if (game == null || action == null || effect == null) {
            return;
        }
        View hedonismVamp = effect.subject().orElse(null);
        View blocker = action.blockingMinion().orElse(null);
        if (hedonismVamp != null) {
            hedonismVamp.set(Attributes.LOCKED, true);
        }
        if (blocker != null) {
            blocker.set(Attributes.LOCKED, true);
        }
        if (queueCombat && hedonismVamp != null && blocker != null) {
            game.view().set(Attributes.QUEUED_COMBAT_ACTING, hedonismVamp.id());
            game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, blocker.id());
        }
        action.failCurrentBlock();
    }

    /**
     * Starts a standalone combat queued by {@code Hedonism [for]/[pre]} if present
     * and both
     * combatants are still ready and uncontested.
     *
     * @param game the current game instance
     */
    public static void launchQueuedCombatIfPresent(Game game) {
        if (game == null || game.view().currentCombatId().isPresent()) {
            return;
        }
        UUID actingId = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).orElse(null);
        UUID defendingId = game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).orElse(null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
        if (actingId == null || defendingId == null) {
            return;
        }
        boolean actingReady = game.views().anyMatch(v -> actingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        boolean defendingReady = game.views().anyMatch(v -> defendingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        if (actingReady && defendingReady) {
            CombatView.createStandalone(game, actingId, defendingId);
        }
    }

    /**
     * Applies {@code Go-getter [OBF]}: burns 1 blood from the acting Ravnos
     * (already paid via card
     * cost or here) and continues the blocked action as if unblocked.
     *
     * @param game   the current game instance
     * @param action the blocked action view in
     *               {@link net.vekn.vtes.enums.ActionState#POST_BLOCK}
     * @param effect the attached {@code Go-getter} effect view
     */
    public static void applyGoGetterContinue(Game game, ActionView action, ActionEffectView effect) {
        if (game == null || action == null) {
            return;
        }
        action.actingMinion().ifPresent(actor -> payBlood(actor, 1));
        action.continueAfterBlock();
    }

    /**
     * Creates a {@link GameActionArgument} selecting any ready, uncontested, locked
     * vampire
     * (used by {@code The Sleeping Mind [dom]}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument lockedReadyVampireTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a locked ready vampire")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && v.optionalBoolean(Attributes.LOCKED, false)
                                && isVampire().test(actionView.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Creates a {@link GameActionArgument} selecting any ready, uncontested vampire
     * (used by {@code Telepathic Vote Counting [AUS]} and
     * {@code Seeds of Terror [OBF]/[PRE]}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument readyVampireTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a ready vampire")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && isVampire().test(actionView.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Applies pre-resolution effects from attached modifiers/reactions before
     * action
     * resolution runs (e.g., locking failed blockers for
     * {@code Faceless Night [OBF]}).
     *
     * @param game    the current game instance
     * @param action  the resolving action view
     * @param effects the attached action effects
     */
    public static void applyPreResolutionEffects(Game game, ActionView action, List<ActionEffectView> effects) {
        if (game == null || action == null || effects == null) {
            return;
        }
        boolean lockFailedBlockers = effects.stream().anyMatch(e -> "100687"
                .equals(e.optionalString(Attributes.CARD_ID).orElse(null))
                && (Attributes.EFFECT_LEVEL_SUPERIOR.equals(e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        || "100687_2".equals(e.actionEffectDefinitionId())));
        if (lockFailedBlockers) {
            UUID currentBlockerId = action.blockingMinionId().orElse(null);
            for (UUID failedId : action.attemptedBlockerIds()) {
                if (failedId.equals(currentBlockerId)) {
                    continue;
                }
                game.views()
                        .filter(v -> failedId.equals(v.id()) && v.isInPlay() && !v.isContested())
                        .findFirst()
                        .ifPresent(v -> v.set(Attributes.LOCKED, true));
            }
        }
    }

    static boolean isInPlayEquipment(Game game, View view) {
        if (game == null || view == null || !view.isInPlay() || view.isContested()) {
            return false;
        }
        return view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Equipment".equals(card.get(Card.TYPE)) && !card.isLocation())
                .orElse(false);
    }

    /**
     * Detaches {@code permanent} from any parent view and moves it to its owner's
     * ash heap.
     *
     * @param game      the current game instance
     * @param permanent the in-play permanent card view to burn
     */
    public static void burnPermanentToAshHeap(Game game, View permanent) {
        UUID ownerId = permanent.optionalId(Attributes.OWNER).orElse(null);
        UUID ctrlId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID attachedToId = permanent.optionalId(Attributes.ATTACHED_TO).orElse(null);
        if (attachedToId != null) {
            game.views()
                    .filter(v -> attachedToId.equals(v.id()))
                    .findFirst()
                    .ifPresent(parent -> {
                        parent.detachView(permanent);
                        parent.reconcile();
                    });
        }
        permanent.moveTo(Region.ASH_HEAP);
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
    }

    /**
     * Locks the reacting vampire and records a dynamic bleed reduction equal to the
     * action's
     * current {@link ActionView#bleedAmount()} so the bleed becomes {@code 0} while
     * still allowing
     * subsequent bleed increases (e.g. {@code Visions of Zapathasura [OBF][PRE]}).
     *
     * @param game   the current game instance
     * @param action the ongoing bleed action
     * @param effect the attached reaction effect view
     */
    public static void reduceBleedToZeroOnAttach(Game game, ActionView action, ActionEffectView effect) {
        if (action == null || effect == null) {
            return;
        }
        effect.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
        int current = Math.max(0, action.bleedAmount());
        if (current > 0) {
            effect.set(Attributes.BLEED_AMOUNT, -current);
        }
    }

    static ActionEffectDefinition eyesOfTheWildInterceptEffect() {
        return ActionEffectDefinition.reaction()
                .id(EYES_OF_THE_WILD_INTERCEPT)
                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Wild")
                .build();
    }

    static GameActionDefinition eyesOfTheWildIntercept() {
        return GameActionDefinitionBuilder.create(EYES_OF_THE_WILD_INTERCEPT)
                .name("Eyes of the Wild: +1 Intercept")
                .reaction(eyesOfTheWildInterceptEffect())
                .assignable(isVampire())
                .usable(allOf(
                        CardRequirements.isReadyToReact(),
                        canPayBlood(1),
                        canGainIntercept(),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "102222".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                .orElse(false)))
                .variableBloodCost((game, av) -> 1)
                .build();
    }

    static ActionEffectDefinition truthInDarknessUnlockEffect() {
        return ActionEffectDefinition.reaction()
                .id(TRUTH_IN_DARKNESS_UNLOCK)
                .usableAfterBlocking()
                .onAttach((game, action, effect) -> effect.subject()
                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                .build();
    }

    static GameActionDefinition truthInDarknessUnlock() {
        return GameActionDefinitionBuilder.create(TRUTH_IN_DARKNESS_UNLOCK)
                .name("Truth in Darkness: Unlock")
                .reaction(truthInDarknessUnlockEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.isLocked(),
                        canPayBlood(1),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "102284".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())
                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                        e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))))
                                .orElse(false)))
                .variableBloodCost((game, av) -> 1)
                .build();
    }

    /**
     * Attaches {@code Melange [AUS]} to the acting minion when the reacting vampire
     * blocks,
     * preserving the reacting player as controller and recording the reacting
     * vampire in
     * {@link Attributes#SUBJECT}.
     *
     * @param game   the current game instance
     * @param action the blocked action view
     * @param effect the attached {@code Melange} effect view
     */
    public static void attachMelangeOnBlock(Game game, ActionView action, ActionEffectView effect) {
        if (game == null || action == null || effect == null) {
            return;
        }
        UUID subjectId = effect.subjectId().orElse(null);
        if (subjectId == null || !Optional.of(subjectId).equals(action.blockingMinionId())) {
            return;
        }
        View actingMinion = action.actingMinion().orElse(null);
        UUID sourceId = effect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (actingMinion == null || sourceId == null) {
            return;
        }
        View card = game.views().filter(v -> sourceId.equals(v.id())).findFirst().orElse(null);
        if (card == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        effect.effectPlayerId().ifPresent(pid -> card.set(Attributes.CONTROLLER, pid));
        card.set(Attributes.SUBJECT, subjectId);
        actingMinion.attachView(card);
        actingMinion.reconcile();
        effect.effectPlayerId().ifPresent(pid -> game.view().player(pid).reconcile());
    }

    /**
     * Resolves {@code Dogged Pursuit}: locks the reacting vampire if it did not
     * block this action,
     * and at superior {@code [ANI]} attaches the card to the vampire when not
     * blocked (max 1).
     *
     * @param game     the current game instance
     * @param action   the resolving action view
     * @param effect   the attached {@code Dogged Pursuit} effect view
     * @param superior {@code true} for superior {@code [ANI]}
     */
    public static void applyDoggedPursuitResolution(
            Game game, ActionView action, ActionEffectView effect, boolean superior) {
        if (game == null || action == null || effect == null) {
            return;
        }
        View subject = effect.subject().orElse(null);
        if (subject == null) {
            return;
        }
        boolean thisMinionBlocked = action.outcome().orElse(ActionOutcome.FAILED) == ActionOutcome.BLOCKED
                && Optional.of(subject.id()).equals(action.blockingMinionId());
        if (thisMinionBlocked) {
            return;
        }
        subject.set(Attributes.LOCKED, true);
        if (!superior) {
            return;
        }
        boolean alreadyAttached = subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && "102353".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (alreadyAttached) {
            return;
        }
        UUID sourceId = effect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (sourceId == null) {
            return;
        }
        View card = game.views().filter(v -> sourceId.equals(v.id())).findFirst().orElse(null);
        if (card == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        subject.reconcile();
        effect.effectPlayerId().ifPresent(pid -> game.view().player(pid).reconcile());
    }

    /**
     * Clears {@link Attributes#SHADOW_SENTINEL_PLAYED} on all minions controlled by
     * {@code playerId}
     * at the start of their unlock phase.
     *
     * @param game     the current game instance
     * @param playerId controller player UUID
     */
    public static void clearShadowSentinelForPlayer(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return;
        }
        game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false))
                .forEach(v -> v.set(Attributes.SHADOW_SENTINEL_PLAYED, (String) null));
    }

    /**
     * Returns {@code true} if {@code view} is a ready, locked, uncontested Wraith
     * or Zombie ally
     * controlled by {@code controllerId} that is not already awake for the current
     * action.
     *
     * @param game         the current game instance
     * @param view         the candidate ally view
     * @param controllerId controller player UUID
     * @return {@code true} if eligible to wake via {@code Shadow Sentinel [OBL]}
     */
    public static boolean isEligibleShadowSentinelAlly(Game game, View view, UUID controllerId) {
        if (game == null || view == null || controllerId == null) {
            return false;
        }
        if (view.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || view.isContested()
                || !view.optionalBoolean(Attributes.LOCKED, false)
                || !controllerId.equals(view.optionalId(Attributes.CONTROLLER).orElse(null))
                || !isAlly().test(game, view)) {
            return false;
        }
        boolean isWraithOrZombie = view.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return "Wraith".equalsIgnoreCase(sub) || "Zombie".equalsIgnoreCase(sub);
                })
                .orElse(false);
        if (!isWraithOrZombie) {
            return false;
        }
        return game.view().currentAction()
                .map(a -> !a.isAwakeForAction(view.id()))
                .orElse(false);
    }

    /**
     * Creates a {@link GameActionArgument} selecting a locked ready Wraith or
     * Zombie ally
     * controlled by the reacting player (used by {@code Shadow Sentinel [OBL]}).
     *
     * @param argumentName target argument name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument lockedReadyWraithOrZombieAllyTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .description("Choose a locked ready Wraith or Zombie ally you control")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> isEligibleShadowSentinelAlly(
                                actionView.game(), v, actionView.controllerId()))
                        .map(View::id)
                        .toList())
                .build();
    }
}
