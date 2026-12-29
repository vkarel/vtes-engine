package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.BlockRestrictionPredicate;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.ResolveActionEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.utils.Conversions;

import java.util.*;

/**
 * View projection representing an active minion action declared during the
 * minion phase.
 * <p>
 * Holds all serialized action context (originating definition, card ID, source
 * card, acting minion,
 * gathered arguments, current blocker state, blocking order, and impulse
 * tracking), evaluates dynamic
 * stealth/intercept/bleed/hunt modifiers from attached
 * {@link ActionEffectView}s, and drives the
 * strict VTES impulse ping-pong state machine across
 * {@link ActionState#SELECT_BLOCKERS}, {@link ActionState#BLOCK_ATTEMPT}, and
 * {@link ActionState#BLOCKS_DECLINED}.
 */
public class ActionView extends View {
    private static final List<String> STANDARD_TARGET_ARGUMENTS = List.of(
            Attributes.TARGET,
            Attributes.TARGET_PLAYER,
            Attributes.TARGET_MINION,
            Attributes.TARGET_CARD);

    private ActionDefinition definition;

    /**
     * Constructs a new action view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the action entity
     */
    public ActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new fluent builder for constructing an {@link ActionView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new fluent builder for constructing an {@link ActionView} bound to
     * {@code game}.
     *
     * @param game the game instance, must not be null
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Instantiates, registers, and initializes an {@link ActionView} from a
     * committed {@link GameActionType#ACTION} {@link GameActionView} and its
     * ongoing
     * {@link ActionDefinition}, locking the acting minion if required, copying
     * gathered
     * arguments, computing directedness and blocking order, setting
     * {@link Attributes#CURRENT_ACTION} on {@link GameView}, and entering
     * {@link ActionState#SELECT_BLOCKERS} (or {@link ActionState#RESOLVING}
     * immediately
     * if no eligible blocking players exist).
     *
     * @param game        the game instance, must not be null
     * @param readyAction the committed game action view, must not be null
     * @param actionDef   the ongoing minion action definition, must not be null
     * @return the initialized ongoing action view
     * @throws EngineInvalidArgumentException if {@code readyAction} is missing an
     *                                        acting minion or
     *                                        controller
     */
    public static ActionView createFrom(Game game, GameActionView readyAction, ActionDefinition actionDef) {
        Objects.requireNonNull(game, "Game is null");
        TraceContext context = TraceContext.of(game, "ActionView.createFrom")
                .argument("readyAction", readyAction)
                .argument("actionDef", actionDef)
                .requireNonNull(readyAction, "GameActionView is null")
                .requireNonNull(actionDef, "ActionDefinition is null")
                .enter();

        UUID actingMinionId = readyAction.optionalId(Attributes.ACTING_MINION)
                .or(readyAction::subjectId)
                .orElseThrow(() -> context.invalidArgument("Acting minion is missing for action").build());
        View actingMinion = game.getView(actingMinionId);
        UUID actingPlayerId = actingMinion.optionalId(Attributes.CONTROLLER)
                .or(() -> readyAction.optionalId(Attributes.CONTROLLER))
                .orElseThrow(() -> context.invalidArgument("Acting player controller is missing").build());

        View providerView = readyAction.optionalId(Attributes.PROVIDER)
                .filter(id -> !id.equals(actingMinionId))
                .flatMap(id -> findView(game, id))
                .orElse(null);
        View subjectView = readyAction.subjectId()
                .filter(id -> !id.equals(actingMinionId))
                .flatMap(id -> findView(game, id))
                .orElse(null);
        View explicitSourceCard = readyAction.optionalId(Attributes.SOURCE_CARD)
                .filter(id -> !id.equals(actingMinionId))
                .flatMap(id -> findView(game, id))
                .orElse(null);
        View sourceCard = explicitSourceCard != null ? explicitSourceCard
                : (providerView != null ? providerView : subjectView);
        String resolvedCardId = readyAction.definition().cardId()
                .or(() -> sourceCard != null ? sourceCard.optionalString(Attributes.CARD_ID) : Optional.empty())
                .orElse(null);

        Builder builder = builder(game)
                .actionDefinitionId(actionDef.id())
                .actingMinionId(actingMinionId)
                .actingPlayerId(actingPlayerId)
                .actionKind(actionDef.actionKind())
                .baseStealth(actionDef.baseStealth())
                .baseBleed(actionDef.baseBleed());
        if (resolvedCardId != null) {
            builder.cardId(resolvedCardId);
        }
        if (sourceCard != null) {
            builder.sourceCardId(sourceCard.id());
        }
        readyAction.effectLevel().ifPresent(builder::effectLevel);
        List<String> chosenDisciplines = readyAction.effectDisciplines();
        if (chosenDisciplines.isEmpty()) {
            chosenDisciplines = readyAction.definition().requiredDisciplines();
        }

        Set<String> copiedArgs = new LinkedHashSet<>();
        for (GameActionArgument arg : readyAction.definition().arguments()) {
            String argName = arg.name();
            readyAction.optionalString(argName).ifPresent(val -> {
                copiedArgs.add(argName);
                builder.argument(argName, val);
            });
        }
        for (String extraTargetArg : STANDARD_TARGET_ARGUMENTS) {
            if (!copiedArgs.contains(extraTargetArg)) {
                readyAction.optionalString(extraTargetArg).ifPresent(val -> {
                    copiedArgs.add(extraTargetArg);
                    builder.argument(extraTargetArg, val);
                });
            }
        }
        if (actionDef.actionKind() == ActionKind.ENTER_COMBAT
                && !copiedArgs.contains(Attributes.TARGET_MINION)
                && providerView != null
                && CardRequirements.isMinion().test(game, providerView)) {
            copiedArgs.add(Attributes.TARGET_MINION);
            builder.argument(Attributes.TARGET_MINION, providerView.id().toString());
        }
        if (actionDef.actionKind() == ActionKind.BLEED && !copiedArgs.contains(Attributes.TARGET_PLAYER)) {
            findPlayerView(game, actingPlayerId)
                    .flatMap(actor -> actor.optionalId(Attributes.PREY))
                    .flatMap(preyId -> findPlayerView(game, preyId))
                    .filter(prey -> !prey.isOusted() && !prey.id().equals(actingPlayerId))
                    .ifPresent(prey -> {
                        copiedArgs.add(Attributes.TARGET_PLAYER);
                        builder.argument(Attributes.TARGET_PLAYER, prey.id().toString());
                    });
        }

        ActionView actionView = builder.build();
        if (!chosenDisciplines.isEmpty()) {
            actionView.setEffectDisciplines(chosenDisciplines);
        }
        if (sourceCard != null) {
            net.vekn.vtes.effects.standard.StandardGameActions.recordActionDisciplines(actionView, sourceCard);
        }
        boolean hasPutrefactionSuperior = actingMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "101525".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                && att.optionalBoolean(Attributes.PUTREFACTION_SUPERIOR_ACTIVE, false));
        if (hasPutrefactionSuperior) {
            boolean isMortalAllyTrick = actingMinion.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
            boolean isImbued = actingMinion.optionalCard().map(Card::isImbued).orElse(false);
            boolean isAlly = actingMinion.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                    || actingMinion.optionalCard().map(c -> "Ally".equals(c.get(Card.TYPE))).orElse(false);
            if (isMortalAllyTrick) {
                int nextBlood = Math.max(0, actingMinion.optionalInteger(Attributes.BLOOD, 0) - 1);
                actingMinion.set(Attributes.BLOOD, nextBlood);
                if (nextBlood <= 0) {
                    game.queue().push(Events.changeMinionRegion(
                            actingMinionId, Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                }
            } else if (isImbued || isAlly) {
                int nextLife = Math.max(0, actingMinion.optionalInteger(Attributes.LIFE, 0) - 1);
                actingMinion.set(Attributes.LIFE, nextLife);
                if (nextLife <= 0) {
                    game.queue().push(Events.changeMinionRegion(
                            actingMinionId,
                            isImbued ? Region.INCAPACITATED : Region.ASH_HEAP,
                            RegionChangeCause.ZERO_LIFE));
                }
            } else {
                int currentBlood = actingMinion.optionalInteger(Attributes.BLOOD, 0);
                if (currentBlood > 0) {
                    actingMinion.set(Attributes.BLOOD, currentBlood - 1);
                } else {
                    game.queue().push(Events.changeMinionRegion(
                            actingMinionId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                }
            }
        }
        // Enrage [PRE] (100647) [ANK 20180327] [LSJ 20090208]: when attempting any action other than
        // hunt or enter combat, burn 2 blood after CANCEL_WINDOW closes.
        if (actionDef.actionKind() != ActionKind.HUNT
                && actionDef.actionKind() != ActionKind.ENTER_COMBAT) {
            boolean hasEnrageSuperior = actingMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                    && !att.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                    && "100647".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                    && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                    att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)));
            if (hasEnrageSuperior) {
                int currentBlood = actingMinion.optionalInteger(Attributes.BLOOD, 0);
                actingMinion.set(Attributes.BLOOD, Math.max(0, currentBlood - 2));
            }
        }
        boolean directed = actionDef.isDirected(game, actionView);
        actionView.set(Attributes.DIRECTED, directed);
        if (directed) {
            actionView.targetMinion().ifPresent(target -> {
                boolean hasShadowCloak = target.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && ("102281".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                || ("101804".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                && !Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                att.optionalString(Attributes.EFFECT_LEVEL).orElse("")))));
                if (hasShadowCloak && !CardRequirements.hasActualDiscipline("aus").test(game, actingMinion)) {
                    game.removeEntity(actionView.id());
                    if (game.hasView(readyAction.id())) {
                        game.removeGameAction(readyAction.id());
                    }
                    throw context.invalidArgument(
                            "Minions without Auspex cannot perform actions directed at this vampire").build();
                }
                boolean hasSupSleepUnseen = target.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "101804".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                att.optionalString(Attributes.EFFECT_LEVEL).orElse("")));
                if (hasSupSleepUnseen && !CardRequirements.hasSuperiorDiscipline("aus").test(game, actingMinion)) {
                    game.removeEntity(actionView.id());
                    if (game.hasView(readyAction.id())) {
                        game.removeGameAction(readyAction.id());
                    }
                    throw context.invalidArgument(
                            "Minions without superior Auspex cannot perform actions directed at this vampire").build();
                }
            });
        }
        Optional<String> vampireAnnounceRejection = ActionModifier
                .validateActionAnnouncement(game, actionView, actingMinion, actingPlayerId);
        if (vampireAnnounceRejection.isPresent()) {
            game.removeEntity(actionView.id());
            if (game.hasView(readyAction.id())) {
                game.removeGameAction(readyAction.id());
            }
            throw context.invalidArgument(vampireAnnounceRejection.get()).build();
        }
        int extraAnnounceBlood = ActionModifier
                .announcementBloodCost(game, actionView, actingMinion, actingPlayerId);
        if (extraAnnounceBlood > 0) {
            if (actingMinion.optionalInteger(Attributes.BLOOD, 0) < extraAnnounceBlood) {
                game.removeEntity(actionView.id());
                if (game.hasView(readyAction.id())) {
                    game.removeGameAction(readyAction.id());
                }
                throw context.invalidArgument(
                        "Acting minion must burn " + extraAnnounceBlood + " blood to announce this action").build();
            }
            StandardGameActions.payBlood(actingMinion, extraAnnounceBlood);
        }

        game.views()
                .filter(v -> v.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).isPresent()
                        || v.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).isPresent()
                        || v.optionalBoolean(net.vekn.vtes.cards.crypt.CryptCardsG.GOLD_PAN_DAN_UNLOCK_READY, false)
                        || v.optionalBoolean(Attributes.IAN_CARFAX_UNLOCK_READY, false)
                        || v.optionalId(Attributes.HECATE_BLEED_TARGET).isPresent()
                        || v.optionalString(Attributes.HENRY_COMBAT_CARDS).isPresent()
                        || v.optionalBoolean(Attributes.HERBERT_EQUIP_DRAW_READY, false)
                        || v.optionalId(Attributes.ICARUS_BLEED_PEEK_TARGET).isPresent()
                        || v.optionalString(Attributes.MARTHE_RECOVERABLE_CARDS).isPresent()
                        || v.optionalBoolean(Attributes.MATASUNTHA_POOL_READY, false)
                        || v.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).isPresent()
                        || v.optionalBoolean(Attributes.MARTA_DIABLERIE_READY, false)
                        || v.optionalBoolean(Attributes.MAUREEN_POOL_READY, false)
                        || v.optionalInteger(Attributes.MONTY_PENDING_TITLE_VOTES).isPresent())
                .toList()
                .forEach(v -> {
                    if (v.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).isPresent()) {
                        v.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, (UUID) null);
                    }
                    if (v.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).isPresent()) {
                        v.set(Attributes.GUARDIAN_RETALIATE_TARGET, (UUID) null);
                    }
                    if (v.optionalBoolean(net.vekn.vtes.cards.crypt.CryptCardsG.GOLD_PAN_DAN_UNLOCK_READY, false)) {
                        v.set(net.vekn.vtes.cards.crypt.CryptCardsG.GOLD_PAN_DAN_UNLOCK_READY, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.IAN_CARFAX_UNLOCK_READY, false)) {
                        v.set(Attributes.IAN_CARFAX_UNLOCK_READY, (String) null);
                    }
                    if (v.optionalId(Attributes.HECATE_BLEED_TARGET).isPresent()) {
                        v.set(Attributes.HECATE_BLEED_TARGET, (UUID) null);
                    }
                    if (v.optionalString(Attributes.HENRY_COMBAT_CARDS).isPresent()) {
                        v.set(Attributes.HENRY_COMBAT_CARDS, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.HERBERT_EQUIP_DRAW_READY, false)) {
                        v.set(Attributes.HERBERT_EQUIP_DRAW_READY, (String) null);
                    }
                    if (v.optionalId(Attributes.ICARUS_BLEED_PEEK_TARGET).isPresent()) {
                        v.set(Attributes.ICARUS_BLEED_PEEK_TARGET, (UUID) null);
                    }
                    if (v.optionalString(Attributes.MARTHE_RECOVERABLE_CARDS).isPresent()) {
                        v.set(Attributes.MARTHE_RECOVERABLE_CARDS, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.MATASUNTHA_POOL_READY, false)) {
                        v.set(Attributes.MATASUNTHA_POOL_READY, (String) null);
                    }
                    if (v.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).isPresent()) {
                        v.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (UUID) null);
                    }
                    if (v.optionalBoolean(Attributes.MARTA_DIABLERIE_READY, false)) {
                        v.set(Attributes.MARTA_DIABLERIE_READY, (String) null);
                    }
                    if (v.optionalBoolean(Attributes.MAUREEN_POOL_READY, false)) {
                        v.set(Attributes.MAUREEN_POOL_READY, (String) null);
                    }
                    if (v.optionalInteger(Attributes.MONTY_PENDING_TITLE_VOTES).isPresent()) {
                        v.set(Attributes.MONTY_PENDING_TITLE_VOTES, (String) null);
                    }
                    if (v.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).isPresent()) {
                        v.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (String) null);
                    }
                    if (v.optionalId(net.vekn.vtes.cards.crypt.CryptCardsR.REG_DRISCOLL_EQUIPPED_CARD).isPresent()) {
                        v.set(net.vekn.vtes.cards.crypt.CryptCardsR.REG_DRISCOLL_EQUIPPED_CARD, (String) null);
                    }
                });
        if (actionDef.locksActingMinion()
                && !ActionModifier.shouldSkipActorLock(game, actionView, actingMinion)) {
            actingMinion.set(Attributes.LOCKED, true);
        }
        actingMinion.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, true);
        actionView.set("hadPriorNonMandatoryAction",
                game.view().optionalBoolean(Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN, false));
        if (!readyAction.definition().isMandatory(game, sourceCard, actingMinion)) {
            game.view().set(Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN, true);
        }
        if (actionDef.actionKind() == ActionKind.DIABLERIE) {
            actionView.targetMinionId()
                    .ifPresent(targetId -> net.vekn.vtes.effects.standard.StandardGameActions
                            .recordDiablerieTargetThisTurn(actingMinion, targetId));
        }
        findPlayerView(game, actingPlayerId).ifPresent(player -> {
            int charges = player.optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0);
            if (charges > 0) {
                int remaining = charges - 1;
                player.set(Attributes.FUTURE_ACTION_STEALTH_CHARGES,
                        remaining > 0 ? String.valueOf(remaining) : null);
                actionView.set(Attributes.STEALTH, actionView.optionalInteger(Attributes.STEALTH, 0) + 1);
            }
        });
        int nextStealthBonus = actingMinion.optionalInteger(Attributes.NEXT_ACTION_STEALTH_BONUS, 0);
        if (nextStealthBonus > 0) {
            actingMinion.set(Attributes.NEXT_ACTION_STEALTH_BONUS, (String) null);
            actionView.set(Attributes.STEALTH, actionView.optionalInteger(Attributes.STEALTH, 0) + nextStealthBonus);
        }
        int dynamicStealthDelta = actionDef.baseStealth(game, actionView) - actionDef.baseStealth();
        if (dynamicStealthDelta != 0) {
            actionView.set(Attributes.STEALTH, actionView.optionalInteger(Attributes.STEALTH, 0) + dynamicStealthDelta);
        }
        int dynamicBleedDelta = actionDef.baseBleed(game, actionView) - actionDef.baseBleed();
        if (dynamicBleedDelta != 0) {
            actionView.set(Attributes.BLEED_AMOUNT,
                    actionView.optionalInteger(Attributes.BLEED_AMOUNT, 0) + dynamicBleedDelta);
        }

        List<UUID> multiTargetIds = actionView.targetPlayerIds();
        UUID targetPlayerId = actionView.effectiveTargetPlayerId().orElse(null);
        List<UUID> order;
        if (actionDef.vampiresIgnoreBlockingRestrictions()) {
            order = computeBlockingOrder(game, actingPlayerId, true, null);
        } else if (actionDef.additiveMultiTargetBlockers()) {
            List<UUID> normal = computeBlockingOrder(game, actingPlayerId, false, null);
            List<UUID> union = new ArrayList<>(normal);
            for (UUID tid : multiTargetIds) {
                if (tid != null && !tid.equals(actingPlayerId) && !union.contains(tid)) {
                    union.add(tid);
                }
            }
            order = computeMultiTargetBlockingOrder(game, actingPlayerId, true, union);
        } else {
            order = !multiTargetIds.isEmpty()
                    ? computeMultiTargetBlockingOrder(game, actingPlayerId, directed, multiTargetIds)
                    : computeBlockingOrder(game, actingPlayerId, directed, targetPlayerId);
        }
        actionView.setUuidCsv(Attributes.BLOCKING_ORDER, order);
        game.view().set(Attributes.CURRENT_ACTION, actionView.id());
        // Lock (101118): monster host burns 1 blood or life when attempting an action.
        applyLockMonsterAttemptBurn(game, actingMinion);
        // Seeds of Corruption (101713): attached vampire burns 1/2/3 blood when attempting an action.
        applySeedsOfCorruptionAttemptBurn(game, actingMinion);
        if (game.view().phase() == net.vekn.vtes.enums.Phase.MINION) {
            int count = game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) + 1;
            game.view().set(Attributes.ACTIONS_THIS_MINION_PHASE, count);
        }
        if (actionView.actionKind() == ActionKind.BLEED) {
            int extraBleeds = actingMinion.optionalInteger(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, 0);
            if (extraBleeds > 0) {
                actingMinion.set(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, extraBleeds - 1);
                actionView.set("usedExtraBleedAction", true);
            } else {
                actingMinion.markUsedThisTurn("bleed_action");
            }
        }
        for (View att : List.copyOf(actingMinion.attachedViews())) {
            if (att.isInPlay()
                    && !att.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                    && "101801".equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                att.optionalId(Attributes.ACTING_MINION)
                        .flatMap(casterId -> findView(game, casterId))
                        .filter(caster -> caster.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !caster.isAnyContested())
                        .ifPresent(caster -> {
                            int actorBlood = actingMinion.optionalInteger(Attributes.BLOOD, 0);
                            if (actorBlood >= 1) {
                                StandardGameActions.payBlood(actingMinion, 1);
                                StandardGameActions.gainBloodCapped(caster, 1);
                                String actorName = actingMinion.optionalCard().map(Card::name).orElse("Vampire");
                                String casterName = caster.optionalCard().map(Card::name).orElse("Vampire");
                                game.view().recordActionStatusLog(
                                        actingPlayerId,
                                        actingMinion.id(),
                                        "101801:blood_drain",
                                        "Slaughtering the Herd",
                                        actorName + " moved 1 blood to " + casterName);
                            }
                        });
            }
        }

        actionView.sourceCard()
                .filter(src -> src.isInPlay()
                        && src.attachedToId().map(actingMinion.id()::equals).orElse(false)
                        && src.optionalCard()
                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))
                                || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .ifPresent(src -> actionView.set("requireProviderAttachedToActor", true));

        dispatchImmediateTriggers(game, TriggerContext.actionDeclared(actingMinion.id(), actionView.id()));
        if (ActionModifier.failsOnAnnouncement(game, actionView, actingMinion, actingPlayerId)) {
            actionView.enterResolving(ActionOutcome.FAILED);
            return context.leave(actionView);
        }
        if (!order.isEmpty()) {
            actionView.set(Attributes.CURRENT_BLOCKING_PLAYER, order.getFirst());
            actionView.set(Attributes.ACTION_STEP, ActionState.AS_THE_ACTION_IS_ANNOUNCED);
            actionView.set(Attributes.IMPULSE_PLAYER, actingPlayerId);
            actionView.set(Attributes.CONSECUTIVE_PASSES, 0);
            actionView.syncGameWindow();
        } else if (actionView.hasRemainingCrossTableBlockers()) {
            actionView.set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            actionView.set(Attributes.ACTION_STEP, ActionState.AS_THE_ACTION_IS_ANNOUNCED);
            actionView.set(Attributes.IMPULSE_PLAYER, actingPlayerId);
            actionView.set(Attributes.CONSECUTIVE_PASSES, 0);
            actionView.syncGameWindow();
        } else {
            actionView.enterResolving(ActionOutcome.SUCCESSFUL);
        }
        return context.leave(actionView);
    }

    private static void dispatchImmediateTriggers(Game game, TriggerContext context) {
        if (game == null || context == null || !game.hasView(game.id())) {
            return;
        }
        for (Trigger trigger : game.view().matchingTriggers(context)) {
            trigger.definition().effect().execute(game, trigger, context);
        }
    }

    private static Optional<View> findView(Game game, UUID id) {
        if (game == null || id == null) {
            return Optional.empty();
        }
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<PlayerView> findPlayerView(Game game, UUID id) {
        return findView(game, id)
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast);
    }

    private static Optional<UUID> resolveTargetEntityControllerId(Game game, ActionView action) {
        for (String key : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            List<UUID> ids = parseUuidCsv(action.optionalString(key).orElse(null));
            if (ids.size() == 1) {
                Optional<UUID> controllerId = findView(game, ids.getFirst())
                        .flatMap(v -> {
                            if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                return v.optionalId(Attributes.OWNER).or(() -> v.optionalId(Attributes.CONTROLLER));
                            }
                            return v.optionalId(Attributes.CONTROLLER);
                        });
                if (controllerId.isPresent()) {
                    return controllerId;
                }
            } else if (ids.size() > 1) {
                Set<UUID> controllers = new LinkedHashSet<>();
                for (UUID cid : ids) {
                    findView(game, cid)
                            .flatMap(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    ? v.optionalId(Attributes.OWNER).or(() -> v.optionalId(Attributes.CONTROLLER))
                                    : v.optionalId(Attributes.CONTROLLER))
                            .ifPresent(controllers::add);
                }
                if (controllers.size() == 1) {
                    return Optional.of(controllers.iterator().next());
                }
            }
        }
        List<UUID> multiMinionIds = parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(null));
        if (!multiMinionIds.isEmpty()) {
            Set<UUID> controllers = new LinkedHashSet<>();
            for (UUID mid : multiMinionIds) {
                findView(game, mid)
                        .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                        .ifPresent(controllers::add);
            }
            if (controllers.size() == 1) {
                return Optional.of(controllers.iterator().next());
            }
        }
        return action.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> findView(game, id))
                .filter(View::isInPlay)
                .flatMap(v -> {
                    boolean isMasterCard = v.optionalCard()
                            .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                            .orElse(false);
                    if (isMasterCard) {
                        return v.optionalId(Attributes.CONTROLLER);
                    }
                    return v.attachedToId()
                            .flatMap(hid -> findView(game, hid))
                            .filter(h -> h instanceof CardView || h instanceof MinionView)
                            .flatMap(h -> h.optionalId(Attributes.CONTROLLER))
                            .or(() -> v.optionalId(Attributes.CONTROLLER));
                });
    }

    private static List<UUID> computeBlockingOrder(
            Game game,
            UUID actingPlayerId,
            boolean directed,
            UUID targetPlayerId) {
        List<UUID> order = new ArrayList<>();
        if (directed) {
            if (targetPlayerId != null && !targetPlayerId.equals(actingPlayerId)) {
                findPlayerView(game, targetPlayerId)
                        .filter(p -> !p.isOusted())
                        .ifPresent(p -> order.add(p.id()));
                return order;
            }
            if (targetPlayerId == null) {
                PlayerView cursor = findPlayerView(game, actingPlayerId).orElse(null);
                while (cursor != null) {
                    UUID nextId = cursor.optionalId(Attributes.PREY).orElse(null);
                    if (nextId == null || nextId.equals(actingPlayerId) || order.contains(nextId)) {
                        break;
                    }
                    PlayerView next = findPlayerView(game, nextId).orElse(null);
                    if (next != null && !next.isOusted()) {
                        order.add(next.id());
                    }
                    cursor = next;
                }
                return order;
            }
            // Self-targeted directed action (targetPlayerId.equals(actingPlayerId)):
            // per VTES rules, treated as undirected (prey, then predator may block).
        }
        findPlayerView(game, actingPlayerId).ifPresent(actor -> {
            actor.optionalId(Attributes.PREY)
                    .flatMap(id -> findPlayerView(game, id))
                    .filter(p -> !p.isOusted() && !p.id().equals(actingPlayerId))
                    .ifPresent(p -> order.add(p.id()));
            actor.optionalId(Attributes.PREDATOR)
                    .flatMap(id -> findPlayerView(game, id))
                    .filter(p -> !p.isOusted() && !p.id().equals(actingPlayerId) && !order.contains(p.id()))
                    .ifPresent(p -> order.add(p.id()));
        });
        return order;
    }

    private static List<UUID> computeMultiTargetBlockingOrder(
            Game game,
            UUID actingPlayerId,
            boolean directed,
            List<UUID> multiTargetIds) {
        if (directed && multiTargetIds != null && !multiTargetIds.isEmpty()) {
            List<UUID> order = new ArrayList<>();
            PlayerView cursor = findPlayerView(game, actingPlayerId).orElse(null);
            while (cursor != null) {
                UUID nextId = cursor.optionalId(Attributes.PREY).orElse(null);
                if (nextId == null || nextId.equals(actingPlayerId) || order.contains(nextId)) {
                    break;
                }
                PlayerView next = findPlayerView(game, nextId).orElse(null);
                if (next != null && !next.isOusted() && multiTargetIds.contains(next.id())) {
                    order.add(next.id());
                }
                cursor = next;
            }
            if (!order.isEmpty()) {
                return order;
            }
        }
        return computeBlockingOrder(game, actingPlayerId, false, null);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Returns the mandatory {@link ActionDefinition} backing this ongoing action,
     * resolving lazily if needed without mutating serialized attributes.
     *
     * @return the resolved action definition
     * @throws EngineNoSuchElementException if
     *                                      {@link Attributes#ACTION_DEFINITION_ID}
     *                                      is
     *                                      absent, blank, or not found in the
     *                                      repository
     */
    public ActionDefinition definition() {
        if (this.definition == null) {
            this.definition = resolveDefinition();
        }
        return this.definition;
    }

    /**
     * Returns the mandatory {@link ActionDefinition} identifier backing this
     * action.
     *
     * @return the action definition ID
     * @throws EngineNoSuchElementException if absent
     */
    public String actionDefinitionId() {
        return mandatoryString(Attributes.ACTION_DEFINITION_ID);
    }

    /**
     * Returns the optional static card identifier backing this action.
     *
     * @return optional static card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    /**
     * Returns the optional UUID of the physical source card backing this action.
     *
     * @return optional source card UUID
     */
    public Optional<UUID> sourceCardId() {
        return optionalId(Attributes.SOURCE_CARD);
    }

    /**
     * Resolves and returns the physical source card view backing this action, if
     * any.
     *
     * @return optional source card view
     */
    public Optional<View> sourceCard() {
        return sourceCardId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the mandatory UUID of the minion performing this action.
     *
     * @return the acting minion UUID
     * @throws EngineNoSuchElementException if {@link Attributes#ACTING_MINION} is
     *                                      absent
     */
    public UUID actingMinionId() {
        return mandatoryId(Attributes.ACTING_MINION);
    }

    /**
     * Resolves and returns the acting minion view.
     *
     * @return the acting minion view
     * @throws EngineNoSuchElementException if {@link Attributes#ACTING_MINION} is
     *                                      absent or no matching view exists
     */
    public View actingMinion() {
        return game().getView(actingMinionId());
    }

    /**
     * Returns the mandatory UUID of the Methuselah controlling this action.
     *
     * @return the acting player UUID
     * @throws EngineNoSuchElementException if {@link Attributes#ACTING_PLAYER} is
     *                                      absent
     */
    public UUID actingPlayerId() {
        return mandatoryId(Attributes.ACTING_PLAYER);
    }

    /**
     * Resolves and returns the acting {@link PlayerView}.
     *
     * @return the acting player view
     * @throws EngineNoSuchElementException if {@link Attributes#ACTING_PLAYER} is
     *                                      absent or no matching player exists
     */
    public PlayerView actingPlayer() {
        return game().view().player(actingPlayerId());
    }

    /**
     * Returns the optional target Methuselah UUID stored in
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @return optional target player UUID
     */
    public Optional<UUID> targetPlayerId() {
        return optionalId(Attributes.TARGET_PLAYER);
    }

    /**
     * Resolves and returns the target {@link PlayerView}, if any.
     *
     * @return optional target player view
     */
    public Optional<PlayerView> targetPlayer() {
        return targetPlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the effective Methuselah target UUID for this action, falling back
     * to the controller of the targeted minion, card, or permanent when
     * {@link Attributes#TARGET_PLAYER} is absent.
     *
     * @return optional effective target player UUID
     */
    public Optional<UUID> effectiveTargetPlayerId() {
        return targetPlayerId().or(() -> resolveTargetEntityControllerId(game(), this));
    }

    /**
     * Returns the optional target minion UUID stored in
     * {@link Attributes#TARGET_MINION}.
     *
     * @return optional target minion UUID
     */
    public Optional<UUID> targetMinionId() {
        return optionalId(Attributes.TARGET_MINION);
    }

    /**
     * Resolves and returns the target minion view, if any.
     *
     * @return optional target minion view
     */
    public Optional<View> targetMinion() {
        return targetMinionId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the optional target card UUID stored in
     * {@link Attributes#TARGET_CARD}.
     *
     * @return optional target card UUID
     */
    public Optional<UUID> targetCardId() {
        return optionalId(Attributes.TARGET_CARD);
    }

    /**
     * Resolves and returns the target card view, if any.
     *
     * @return optional target card view
     */
    public Optional<View> targetCard() {
        return targetCardId().flatMap(id -> findView(game(), id));
    }

    private static void applyLockMonsterAttemptBurn(Game game, View minion) {
        if (game == null || minion == null || !CardRequirements.isMonster().test(game, minion)) {
            return;
        }
        long lockCount = minion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101118".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        for (int i = 0; i < lockCount; i++) {
            if (CardRequirements.isVampire().test(game, minion)) {
                if (minion.optionalInteger(Attributes.BLOOD, 0) > 0) {
                    StandardGameActions.payBlood(minion, 1);
                }
            } else {
                int life = minion.optionalInteger(Attributes.LIFE, 0);
                if (life > 0) {
                    int next = life - 1;
                    minion.set(Attributes.LIFE, next);
                    if (next <= 0) {
                        game.queue().push(Events.changeMinionRegion(
                                minion.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                        return;
                    }
                }
            }
        }
    }

    /**
     * Applies {@code Seeds of Corruption} ({@code 101713}) blood burn when an attached vampire
     * attempts an action: 1 blood ({@code [tha]}), 2 blood ({@code [tha]} Ministry or
     * {@code [THA]} non-Ministry), or 3 blood ({@code [THA]} Ministry).
     */
    private static void applySeedsOfCorruptionAttemptBurn(Game game, View minion) {
        if (game == null || minion == null || !CardRequirements.isVampire().test(game, minion)) {
            return;
        }
        boolean isMinistry = CardRequirements.hasClan(net.vekn.vtes.enums.Clan.MINISTRY).test(game, minion);
        for (View att : List.copyOf(minion.attachedViews())) {
            if (!att.isInPlay()
                    || att.isAnyContested()
                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                    || !"101713".equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                    att.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
            int amount = (sup ? 2 : 1) + (isMinistry ? 1 : 0);
            int available = minion.optionalInteger(Attributes.BLOOD, 0);
            int toBurn = Math.min(amount, available);
            if (toBurn > 0) {
                StandardGameActions.payBlood(minion, toBurn);
            }
        }
    }

    /**
     * Applies {@code Truth of Blood} ({@code 102045}) before block resolution ({@code [ANK 20220116]}
     * / {@code [LSJ 20091125]}): the blocking minion's controller discards 2 cards at random before
     * {@code ACTION_BLOCKED} opens, and those cards are not replaced until after this action.
     */
    private static void applyTruthOfBloodBeforeBlock(Game game, ActionView action, UUID blockingPlayerId) {
        if (game == null || action == null || blockingPlayerId == null) {
            return;
        }
        String cid = action.optionalCardId()
                .or(() -> action.sourceCard().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                .orElse(null);
        if (!"102045".equals(cid)) {
            return;
        }
        int attempt = action.blockAttempt();
        if (action.optionalInteger(Attributes.TRUTH_OF_BLOOD_DISCARDED_ATTEMPT, -1) == attempt) {
            return;
        }
        action.set(Attributes.TRUTH_OF_BLOOD_DISCARDED_ATTEMPT, attempt);
        if (!game.hasView(blockingPlayerId)) {
            return;
        }
        PlayerView blockerPlayer = game.view().player(blockingPlayerId);
        List<CardView> hand = new ArrayList<>(blockerPlayer.hand());
        int toDiscard = Math.min(2, hand.size());
        if (toDiscard <= 0) {
            return;
        }
        Collections.shuffle(hand);
        List<String> discardedNames = new ArrayList<>(toDiscard);
        for (int i = 0; i < toDiscard; i++) {
            CardView c = hand.get(i);
            discardedNames.add(c.optionalCard().map(Card::name).orElse("card"));
            StandardGameActions.discardCardFromHandWithoutDraw(game, blockingPlayerId, c.id());
            blockerPlayer.addDelayedActionReplacement();
        }
        blockerPlayer.reconcile();
        game.view().appendCurrentActionLogDetail(
                "Truth of Blood: " + blockerPlayer.optionalString(Attributes.PLAYER_NAME).orElse("blocker")
                        + " discarded " + String.join(", ", discardedNames)
                        + " (delayed until after action)");
    }

    /**
     * Returns {@code true} if {@code minion} is a fledgling created by {@code Legion}
     * ({@code 101092}) whose creator vampire is not ready or is contested.
     *
     * @param game   current game instance
     * @param minion minion view to check
     * @return {@code true} if the fledgling is restricted from acting, blocking, and playing cards
     */
    public static boolean isLegionFledglingRestricted(Game game, View minion) {
        if (game == null || minion == null) {
            return false;
        }
        UUID creatorId = minion.optionalId(Attributes.LEGION_CREATOR_ID).orElse(null);
        if (creatorId == null) {
            return false;
        }
        if (!game.hasView(creatorId)) {
            return true;
        }
        View creator = game.getView(creatorId);
        return creator.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || creator.isAnyContested();
    }

    /**
     * Returns the ordered list of argument names captured on this action.
     *
     * @return unmodifiable list of argument names
     */
    public List<String> argumentNames() {
        return parseCsv(optionalString(Attributes.ARGUMENTS).orElse(null));
    }

    /**
     * Returns the optional serialized value of the named action argument.
     *
     * @param name the argument attribute name, must not be null
     * @return optional serialized argument value
     * @throws EngineInvalidArgumentException if {@code name} is null
     */
    public Optional<String> argument(String name) {
        TraceContext.of(this, "argument")
                .argument("name", name)
                .requireNonNull(name, "Argument name is null");
        return optionalString(name);
    }

    /**
     * Returns the semantic {@link ActionKind} of this action.
     *
     * @return the action kind, defaulting to {@link ActionKind#OTHER}
     */
    public ActionKind actionKind() {
        ActionKind explicit = optionalEnum(Attributes.ACTION_KIND, ActionKind.class, null);
        if (explicit != null && explicit != ActionKind.OTHER) {
            return explicit;
        }
        String defId = optionalString(Attributes.ACTION_DEFINITION_ID).orElse("");
        boolean isPrimaryEquipmentEquip = sourceCard()
                .flatMap(View::optionalCard)
                .filter(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                .map(Card::id)
                .map(cid -> cid.equals(defId) || defId.startsWith(cid + "_"))
                .orElse(false);
        if (isPrimaryEquipmentEquip) {
            return ActionKind.EQUIP;
        }
        boolean isPrimaryAllyRecruit = sourceCard()
                .filter(v -> !v.isInPlay())
                .flatMap(View::optionalCard)
                .filter(Card::isAlly)
                .map(Card::id)
                .map(cid -> cid.equals(defId) || defId.startsWith(cid + "_") || defId.startsWith(cid + ":"))
                .orElse(false);
        if (isPrimaryAllyRecruit) {
            return ActionKind.RECRUIT;
        }
        return explicit != null ? explicit : ActionKind.OTHER;
    }

    /**
     * Returns the list of targeted Methuselah UUIDs stored in {@link Attributes#TARGET_PLAYERS}, if any.
     *
     * @return unmodifiable list of targeted Methuselah UUIDs
     */
    public List<UUID> targetPlayerIds() {
        return parseUuidCsv(optionalString(Attributes.TARGET_PLAYERS).orElse(null));
    }

    /**
     * Returns {@code true} if this action is directed at another Methuselah.
     * Per VTES rules ({@code [ANK 20180917]}), an action targeting your own card, minion, or
     * yourself is undirected even if declared from a {@code Ⓓ} action definition.
     *
     * @return {@code true} if directed; {@code false} if undirected
     */
    public boolean isDirected() {
        if (!optionalBoolean(Attributes.DIRECTED, false)) {
            return false;
        }
        List<UUID> multiTargets = targetPlayerIds();
        if (!multiTargets.isEmpty()) {
            return multiTargets.stream().anyMatch(id -> !id.equals(actingPlayerId()));
        }
        Optional<UUID> targetPlayer = effectiveTargetPlayerId();
        return targetPlayer.isEmpty() || !targetPlayer.get().equals(actingPlayerId());
    }

    /**
     * Returns the current {@link ActionState} step of this action.
     *
     * @return current action state, defaulting to {@link ActionState#DECLARED}
     */
    public ActionState state() {
        return optionalEnum(Attributes.ACTION_STEP, ActionState.class, ActionState.DECLARED);
    }

    /**
     * Returns the resolved {@link ActionOutcome}, if the action has entered
     * resolution.
     *
     * @return optional action outcome
     */
    public Optional<ActionOutcome> outcome() {
        return optionalEnum(Attributes.ACTION_OUTCOME, ActionOutcome.class);
    }

    /**
     * Returns the optional UUID of the minion currently attempting to block this
     * action.
     *
     * @return optional blocking minion UUID
     */
    public Optional<UUID> blockingMinionId() {
        return optionalId(Attributes.BLOCKING_MINION);
    }

    /**
     * Resolves and returns the currently blocking minion view, if any.
     *
     * @return optional blocking minion view
     */
    public Optional<View> blockingMinion() {
        return blockingMinionId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the monotonic block attempt counter for this action ({@code 0} before
     * the first
     * block declaration).
     *
     * @return block attempt number
     */
    public int blockAttempt() {
        return optionalInteger(Attributes.BLOCK_ATTEMPT, 0);
    }

    /**
     * Returns the list of minion UUIDs whose block attempts failed (or were ended
     * involuntarily / completed combat) during this action. Minions that
     * voluntarily ceased blocking via {@link #ceaseBlock(UUID)} are not recorded
     * here and may declare another block attempt.
     *
     * @return unmodifiable list of attempted blocker UUIDs
     */
    public List<UUID> attemptedBlockerIds() {
        return parseUuidCsv(optionalString(Attributes.ATTEMPTED_BLOCKERS).orElse(null));
    }

    /**
     * Returns {@code true} if the specified minion has already failed a block
     * attempt (or had a block attempt ended involuntarily) during this action.
     *
     * @param minionId the candidate minion UUID
     * @return {@code true} if disqualified from further block attempts on this action
     */
    public boolean hasAttemptedBlock(UUID minionId) {
        return minionId != null && attemptedBlockerIds().contains(minionId);
    }

    /**
     * Returns the ordered list of eligible normal blocking Methuselah UUIDs.
     *
     * @return unmodifiable blocking player order
     */
    public List<UUID> blockingOrder() {
        return parseUuidCsv(optionalString(Attributes.BLOCKING_ORDER).orElse(null));
    }

    /**
     * Returns the ordered list of Methuselah UUIDs who have already declined to
     * block this action since declaration or the most recent bleed redirection.
     *
     * @return unmodifiable list of declined blocking player UUIDs
     */
    public List<UUID> declinedBlockPlayerIds() {
        return parseUuidCsv(optionalString(Attributes.DECLINED_BLOCK_PLAYERS).orElse(null));
    }

    /**
     * Tests whether {@code playerId} has already finalized declining to block this
     * action.
     *
     * @param playerId the Methuselah UUID to check
     * @return {@code true} if {@code playerId} has already declined blocks
     */
    public boolean hasDeclinedBlocks(UUID playerId) {
        return playerId != null && declinedBlockPlayerIds().contains(playerId);
    }

    /**
     * Tests whether {@code playerId} belongs to the normal (Tier-1) blocking order
     * for this action.
     *
     * @param playerId the Methuselah UUID to check
     * @return {@code true} if {@code playerId} is in {@link #blockingOrder()}
     */
    public boolean isNormalBlockingPlayer(UUID playerId) {
        return playerId != null && blockingOrder().contains(playerId);
    }

    /**
     * Tests whether all normal blockers have declined and the action is currently
     * in
     * Tier-2 cross-table block selection.
     *
     * @return {@code true} if in {@link ActionState#SELECT_BLOCKERS} with no active
     * blocker and no Tier-1 current blocking player
     */
    public boolean isCrossTableBlockWindowOpen() {
        return state() == ActionState.SELECT_BLOCKERS
                && blockingMinionId().isEmpty()
                && currentBlockingPlayerId().isEmpty();
    }

    /**
     * Tests whether {@code minionId} has been woken for this action by an attached
     * wake effect.
     *
     * @param minionId the minion UUID to check
     * @return {@code true} if an attached effect with
     * {@link ActionEffectDefinition#wakesSubject()} targets
     * {@code minionId}
     */
    public boolean isAwakeForAction(UUID minionId) {
        return minionId != null && attachedEffects().stream()
                .anyMatch(effect -> effect.definition().wakesSubject()
                        && Optional.of(minionId).equals(
                        effect.optionalId(Attributes.TARGET_MINION).or(effect::subjectId)));
    }

    /**
     * Tests whether {@code minionId} has been woken for this action by an attached wake effect
     * permitting reaction cards requiring {@code requiredDisciplines}. Unrestricted wake effects
     * permit all reaction cards; discipline-restricted wake effects (e.g., {@code Helena}'s
     * {@code [aus]}-only wake) permit only reaction cards requiring one of the allowed disciplines.
     *
     * @param minionId            the minion UUID to check
     * @param requiredDisciplines discipline keys required by the reaction card/mode being played
     * @return {@code true} if {@code minionId} is woken for playing this reaction
     */
    public boolean isAwakeForReaction(UUID minionId, java.util.Collection<String> requiredDisciplines) {
        if (minionId == null) {
            return false;
        }
        for (ActionEffectView effect : attachedEffects()) {
            if (!effect.definition().wakesSubject()) {
                continue;
            }
            if (!Optional.of(minionId).equals(effect.optionalId(Attributes.TARGET_MINION).or(effect::subjectId))) {
                continue;
            }
            java.util.Set<String> allowed = effect.definition().wakeReactionDisciplines();
            if (allowed.isEmpty()) {
                return true;
            }
            if (requiredDisciplines != null) {
                for (String req : requiredDisciplines) {
                    if (req != null && !req.isBlank()) {
                        String rawLower = req.trim().toLowerCase(java.util.Locale.ROOT);
                        String resolved = rawLower.length() == 3
                                ? net.vekn.vtes.cards.DisciplineHelper.toDiscipline(rawLower)
                                : rawLower;
                        String resolvedLower = resolved != null
                                ? resolved.toLowerCase(java.util.Locale.ROOT)
                                : rawLower;
                        if (allowed.contains(rawLower) || allowed.contains(resolvedLower)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Tests whether {@code candidateMinion} has an innate passive card ability
     * allowing it to declare a cross-table block against this action.
     *
     * @param candidateMinion the candidate blocking minion view
     * @return {@code true} if a passive card predicate permits cross-table blocking
     */
    public boolean allowsPassiveCrossTableBlock(View candidateMinion) {
        if (candidateMinion == null || candidateMinion.isContested()) {
            return false;
        }
        boolean baseAllows = candidateMinion.optionalCard()
                .map(card -> card.allowsCrossTableBlock(game(), this, candidateMinion))
                .orElse(false);
        boolean mergedAllows = candidateMinion.optionalMergedCard()
                .map(card -> card.allowsCrossTableBlock(game(), this, candidateMinion))
                .orElse(false);
        return baseAllows || mergedAllows;
    }

    /**
     * Tests whether {@code playerId} currently has the procedural opportunity to
     * declare a block during {@link ActionState#SELECT_BLOCKERS} (ignoring
     * minion-level eligibility checks).
     *
     * @param playerId the candidate blocking player UUID
     * @return {@code true} if {@code playerId} is eligible to declare a block
     */
    public boolean canPlayerDeclareBlock(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId()) || hasDeclinedBlocks(playerId)) {
            return false;
        }
        if (state() != ActionState.SELECT_BLOCKERS || blockingMinionId().isPresent()) {
            return false;
        }
        return currentBlockingPlayerId()
                .map(playerId::equals)
                .orElse(true);
    }

    /**
     * Tests whether {@code playerId} is eligible to issue a {@code DeclineBlocks}
     * command in the current state.
     *
     * @param playerId the player UUID declining blocks
     * @return {@code true} if {@code playerId} may decline blocks now
     */
    public boolean canPlayerDeclineBlocks(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId()) || hasDeclinedBlocks(playerId)) {
            return false;
        }
        ActionState current = state();
        if (current == ActionState.BLOCK_ATTEMPT) {
            return Optional.of(playerId).equals(currentBlockingPlayerId())
                    && stealth() > intercept();
        }
        if (current == ActionState.SELECT_BLOCKERS) {
            return currentBlockingPlayerId().isEmpty()
                    || Optional.of(playerId).equals(currentBlockingPlayerId());
        }
        return false;
    }

    /**
     * Tests whether {@code playerId} is eligible to issue a {@code CeaseBlock} command in the
     * current state. A blocking minion may only cease blocking when {@code stealth() > intercept()}.
     *
     * @param playerId the defending player UUID
     * @return {@code true} if {@code playerId} may cease the current block attempt now
     */
    public boolean canPlayerCeaseBlock(UUID playerId) {
        return playerId != null
                && state() == ActionState.BLOCK_ATTEMPT
                && blockingMinionId().isPresent()
                && Optional.of(playerId).equals(currentBlockingPlayerId())
                && stealth() > intercept();
    }

    /**
     * Tests whether {@code playerId} may legally submit {@code PassActionImpulse} in the current
     * action state.
     * <ul>
     *   <li>During {@link ActionState#SELECT_BLOCKERS}, a player eligible to decline blocks
     *       ({@link #canPlayerDeclineBlocks(UUID)}) cannot pass impulse without deciding — they
     *       must declare a block, play a reaction, or decline blocks.</li>
     *   <li>During {@link ActionState#BLOCK_ATTEMPT} with a declared blocker:
     *     <ul>
     *       <li>The blocking player cannot pass impulse when {@code stealth() > intercept()}
     *           (must add intercept / play a reaction, or cease/decline the block).</li>
     *       <li>The acting player cannot pass impulse when {@code intercept() >= stealth()}
     *           (must add stealth / play a modifier, or declare the action blocked).</li>
     *     </ul>
     *   </li>
     * </ul>
     *
     * @param playerId the player UUID holding impulse
     * @return {@code true} if {@code playerId} may legally pass action impulse right now
     */
    public boolean canPlayerPassImpulse(UUID playerId) {
        if (playerId == null || !Optional.of(playerId).equals(impulsePlayerId())) {
            return false;
        }
        ActionState current = state();
        if (current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED
                && current != ActionState.POST_BLOCK
                && current != ActionState.POST_ACTION) {
            return false;
        }
        if (current == ActionState.SELECT_BLOCKERS && canPlayerDeclineBlocks(playerId)) {
            return false;
        }
        if (current == ActionState.BLOCK_ATTEMPT && blockingMinionId().isPresent()) {
            if (Optional.of(playerId).equals(currentBlockingPlayerId())
                    && stealth() > intercept()
                    && !hasOtherPlayerBlockAttemptAction(playerId)) {
                return false;
            }
            if (playerId.equals(actingPlayerId())
                    && intercept() >= stealth()
                    && !hasOtherPlayerBlockAttemptAction(playerId)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the ordered active-player impulse ring for the current action state.
     *
     * @return unmodifiable list of active Methuselah UUIDs in impulse pass order
     */
    public List<UUID> impulseOrder() {
        List<UUID> order = new ArrayList<>();
        UUID actorId = actingPlayerId();
        if (state() == ActionState.BLOCK_ATTEMPT || state() == ActionState.ACTION_BLOCKED) {
            currentBlockingPlayerId().ifPresent(id -> addIfActive(order, id));
            addIfActive(order, actorId);
        } else {
            addIfActive(order, actorId);
            if (isDirected()) {
                List<UUID> multiTargets = targetPlayerIds();
                if (!multiTargets.isEmpty()) {
                    for (UUID activeId : activePlayersClockwiseFrom(actorId)) {
                        if (!activeId.equals(actorId) && multiTargets.contains(activeId)) {
                            addIfActive(order, activeId);
                        }
                    }
                } else {
                    effectiveTargetPlayerId().ifPresent(id -> addIfActive(order, id));
                }
            } else {
                findPlayerView(game(), actorId).ifPresent(actor -> {
                    actor.optionalId(Attributes.PREY).ifPresent(id -> addIfActive(order, id));
                    actor.optionalId(Attributes.PREDATOR).ifPresent(id -> addIfActive(order, id));
                });
            }
        }
        for (UUID activeId : activePlayersClockwiseFrom(actorId)) {
            if (!order.contains(activeId)) {
                order.add(activeId);
            }
        }
        return Collections.unmodifiableList(order);
    }

    /**
     * Returns the optional UUID of the Methuselah currently invited to block or
     * respond.
     *
     * @return optional current blocking player UUID
     */
    public Optional<UUID> currentBlockingPlayerId() {
        return optionalId(Attributes.CURRENT_BLOCKING_PLAYER);
    }

    /**
     * Resolves and returns the current blocking {@link PlayerView}, if any.
     *
     * @return optional current blocking player view
     */
    public Optional<PlayerView> currentBlockingPlayer() {
        return currentBlockingPlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the optional UUID of the Methuselah currently holding action impulse.
     *
     * @return optional impulse player UUID
     */
    public Optional<UUID> impulsePlayerId() {
        return optionalId(Attributes.IMPULSE_PLAYER);
    }

    /**
     * Resolves and returns the {@link PlayerView} currently holding action impulse,
     * if any.
     *
     * @return optional impulse player view
     */
    public Optional<PlayerView> impulsePlayer() {
        return impulsePlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the consecutive impulse pass count in the current step ({@code 0} or
     * {@code 1}).
     *
     * @return consecutive pass count
     */
    public int consecutivePasses() {
        return optionalInteger(Attributes.CONSECUTIVE_PASSES, 0);
    }

    /**
     * Returns all attached {@link ActionEffectView} children ordered
     * deterministically by
     * {@link ActionEffectView#index()}.
     *
     * @return unmodifiable list of attached action effects in play order
     */
    public List<ActionEffectView> attachedEffects() {
        return attachedViews().stream()
                .filter(ActionEffectView.class::isInstance)
                .map(ActionEffectView.class::cast)
                .sorted(Comparator.comparingInt(ActionEffectView::index))
                .toList();
    }

    /**
     * Allocates, persists, and returns the next deterministic sequence index for
     * attaching a new
     * {@link ActionEffectView}.
     *
     * @return the next effect index starting at {@code 0}
     */
    public int nextEffectSequence() {
        int next = optionalInteger(Attributes.EFFECT_SEQUENCE, 0);
        set(Attributes.EFFECT_SEQUENCE, next + 1);
        return next;
    }

    /**
     * Records that {@code subjectId} played a {@code kind} card with static {@code cardId}
     * during this action even when no {@link ActionEffectView} was attached (such as
     * cancel-window action modifiers or dual-type combat/modifier modes).
     *
     * @param kind      effect kind ({@link GameActionType#MODIFIER} or {@link GameActionType#REACTION})
     * @param subjectId minion UUID that played the card
     * @param cardId    static card identifier
     */
    public void recordPlayedEffect(GameActionType kind, UUID subjectId, String cardId) {
        if (kind == null || subjectId == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String token = kind.name() + ":" + subjectId + ":" + cardId;
        String raw = optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("");
        if (!raw.isBlank() && java.util.Arrays.asList(raw.split(",")).contains(token)) {
            return;
        }
        set(Attributes.CANCELLED_PLAYED_CARDS, raw.isBlank() ? token : raw + "," + token);
    }

    /**
     * Tests whether any minion has played (attached or canceled) a card with static {@code cardId}
     * during this action (e.g., mutual exclusion between {@code Into Thin Air} and
     * {@code Lost in Crowds}).
     *
     * @param cardId static card identifier
     * @return {@code true} if {@code cardId} was already played during this action
     */
    public boolean hasPlayedCardInAction(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        if (attachedEffects().stream().anyMatch(eff -> cardId.equals(eff.optionalCardId().orElse(null)))) {
            return true;
        }
        String cancelledRaw = optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("");
        if (!cancelledRaw.isBlank()) {
            for (String token : cancelledRaw.split(",")) {
                if (token.endsWith(":" + cardId)) {
                    return true;
                }
            }
        }
        return cardsPlayedByActor().contains(cardId);
    }

    /**
     * Tests whether {@code subjectId} has already committed an action modifier card
     * with static
     * {@code cardId} during this action.
     *
     * @param subjectId the acting minion UUID
     * @param cardId    the static card identifier
     * @return {@code true} if already played by {@code subjectId} in this action
     */
    public boolean hasPlayedModifier(UUID subjectId, String cardId) {
        return hasPlayedEffect(GameActionType.MODIFIER, subjectId, cardId);
    }

    /**
     * Tests whether {@code subjectId} has already committed a reaction card with
     * static
     * {@code cardId} during this action.
     *
     * @param subjectId the reacting minion UUID
     * @param cardId    the static card identifier
     * @return {@code true} if already played by {@code subjectId} in this action
     */
    public boolean hasPlayedReaction(UUID subjectId, String cardId) {
        return hasPlayedEffect(GameActionType.REACTION, subjectId, cardId);
    }

    /**
     * Returns {@code true} if a {@code (limited)} bleed-increasing modifier has
     * already been
     * attached during this action.
     *
     * @return {@code true} if a limited bleed modifier was already played
     */
    public boolean hasPlayedLimitedBleedModifier() {
        return attachedEffects().stream().anyMatch(eff -> {
            if (!eff.isLimitedBleed()) {
                return false;
            }
            // Foreshadowing Destruction [DOM] (100765) only counts against the bleed-modifier
            // limit while its +3 bleed bonus is active (target Methuselah has <= 9 pool,
            // per [RTR 20191031] [ANK 20211019-2]).
            if ("100765".equals(eff.optionalString(Attributes.CARD_ID).orElse(null))
                    && ("100765_2".equals(eff.actionEffectDefinitionId())
                    || Attributes.EFFECT_LEVEL_SUPERIOR.equals(eff.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))) {
                return effectiveTargetPlayerId()
                        .filter(game()::hasView)
                        .map(id -> game().getView(id, PlayerView.class).pool() <= 9)
                        .orElse(false);
            }
            return true;
        });
    }

    /**
     * Records a cancelled reaction or action-modifier card play on this action so the same
     * minion cannot play another copy during this action ({@code [ANK 20190104]}).
     *
     * @param kind      the cancelled action type ({@code REACTION} or {@code MODIFIER})
     * @param subjectId the reacting or acting minion UUID
     * @param cardId    the static card identifier
     */
    public void recordCancelledPlayedCard(GameActionType kind, UUID subjectId, String cardId) {
        if (kind == null || subjectId == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String token = kind.name() + ":" + subjectId + ":" + cardId;
        String existing = optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("");
        if (existing.isBlank()) {
            set(Attributes.CANCELLED_PLAYED_CARDS, token);
        } else if (!java.util.Arrays.asList(existing.split(",")).contains(token)) {
            set(Attributes.CANCELLED_PLAYED_CARDS, existing + "," + token);
        }
    }

    /**
     * Returns {@code true} if ANY minion has played (attached or canceled as played)
     * a {@link GameActionType#REACTION} card with the given static {@code cardId}
     * during this action (for table-wide once-per-action limits such as
     * {@code Lost in Translation} and {@code Touch of Pain}, honoring {@code [RBK cancel-a-card]}).
     *
     * @param cardId the static card identifier
     * @return {@code true} if any minion played that reaction card in this action
     */
    public boolean hasAnyPlayedReaction(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        String suffix = ":" + cardId;
        String cancelledRaw = optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("");
        if (!cancelledRaw.isBlank()) {
            for (String token : cancelledRaw.split(",")) {
                String trimmed = token.trim();
                if (trimmed.startsWith(GameActionType.REACTION.name() + ":") && trimmed.endsWith(suffix)) {
                    return true;
                }
            }
        }
        return attachedEffects().stream()
                .anyMatch(effect -> effect.effectKind() == GameActionType.REACTION
                        && Optional.of(cardId).equals(effect.optionalCardId()));
    }

    private boolean hasPlayedEffect(GameActionType kind, UUID subjectId, String cardId) {
        if (subjectId == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        String cancelledToken = kind.name() + ":" + subjectId + ":" + cardId;
        String cancelledRaw = optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("");
        if (!cancelledRaw.isBlank()
                && java.util.Arrays.asList(cancelledRaw.split(",")).contains(cancelledToken)) {
            return true;
        }
        return attachedEffects().stream()
                .anyMatch(effect -> effect.effectKind() == kind
                        && Optional.of(subjectId).equals(effect.subjectId())
                        && Optional.of(cardId).equals(effect.optionalCardId()));
    }

    /**
     * Computes the live total stealth of this action (combining inherent {@code +1}
     * stealth for
     * political action cards, action stealth modifiers, and ongoing stealth on the
     * acting minion).
     *
     * @return effective action stealth
     */
    public int stealth() {
        boolean isLibraryPoliticalCard = actionKind() == ActionKind.POLITICAL
                && optionalCardId().map(id -> {
            Card card = game().cards().byId(id);
            return card != null && net.vekn.vtes.cards.library.LibraryCardSupport.hasCardType(
                    card, "Political Action");
        }).orElse(false);
        int inherentStealth = isLibraryPoliticalCard ? 1 : 0;
        int actionStealth = integerValue(Attributes.STEALTH, 0).value();
        View actor = actingMinion();
        int minionStealth = actor.integerValue(Attributes.STEALTH, 0).value();
        int turnStealth = actor.optionalInteger(Attributes.TURN_STEALTH_MODIFIER, 0)
                + actor.optionalInteger(Attributes.FOREST_OF_SHADOWS_TURN_STEALTH, 0);
        // Psychic Veil (101510): turn-scoped player stealth bonuses (+1 for vampires at [obf], +1 for minions at [OBF]).
        PlayerView actorCtrl = game().view().player(actor.controllerId());
        if (actorCtrl != null) {
            turnStealth += actorCtrl.optionalInteger(Attributes.PLAYER_MINIONS_STEALTH_THIS_TURN, 0);
            if (CardRequirements.isVampire().test(game(), actor)) {
                turnStealth += actorCtrl.optionalInteger(Attributes.PLAYER_VAMPIRES_STEALTH_THIS_TURN, 0);
            }
        }
        int putVampStealth = definition().putsVampireInPlay()
                ? actor.optionalInteger(Attributes.STEALTH_ON_PUT_VAMPIRE_IN_PLAY, 0)
                : 0;
        int modifierStealth = ActionModifier.stealthDelta(game(), this, actor);
        // Rastacourere (101546): attached vampire gets -1 stealth when attempting political actions.
        if (actionKind() == ActionKind.POLITICAL) {
            int rastaPenalty = (int) actor.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                            && "101546".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
            modifierStealth -= rastaPenalty;
        }
        // Strained Vitae Supply (101879) [PIB 20120204]: vampires do not get the normal +1 stealth
        // on the default hunt action provided by the rulebook.
        int strainedPenalty = 0;
        if (StandardGameActions.HUNT.equals(definition().id())
                && CardRequirements.isVampire().test(game(), actor)
                && game().views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                && "101879".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            strainedPenalty = -1;
        }
        int bcanPenalty = 0;
        if (definition().affectsUncontrolledVampire()
                && game().views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                && "100198".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            bcanPenalty = -1;
        }
        int hexapedBonus = hexapedLinkBonus(actor);
        int aaronEquipStealth = actionKind() == ActionKind.EQUIP
                && sourceCard().map(c -> c.optionalBoolean(Attributes.AARON_STORED_EQUIPMENT, false)).orElse(false)
                ? 1
                : 0;
        return inherentStealth + actionStealth + minionStealth + turnStealth + putVampStealth
                + modifierStealth + strainedPenalty + bcanPenalty + hexapedBonus + aaronEquipStealth;
    }

    private int hexapedLinkBonus(View actor) {
        if (actionKind() != ActionKind.BLEED || actor == null
                || !CardRequirements.hasClan(Clan.TREMERE_ANTITRIBU).test(game(), actor)) {
            return 0;
        }
        PlayerView target = targetPlayer()
                .or(() -> effectiveTargetPlayerId().flatMap(id -> findPlayerView(game(), id)))
                .orElse(null);
        if (target == null) {
            return 0;
        }
        String raw = target.optionalString(Attributes.HEXAPED_LINK_RECRUITER).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        String actorIdStr = actor.id().toString();
        int count = 0;
        for (String token : raw.split(",")) {
            if (actorIdStr.equals(token.trim())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Computes the live total intercept against this action ({@code 0} when
     * unblocked; otherwise
     * combining blocking minion intercept and attempt-scoped reaction intercept).
     * Negative intercept values are preserved so {@code -1 intercept} penalties
     * prevent blocking {@code 0}-stealth actions unless intercept is gained.
     *
     * @return effective blocking intercept
     */
    public int intercept() {
        Optional<View> blocker = blockingMinion();
        if (blocker.isEmpty()) {
            return 0;
        }
        View blockerView = blocker.get();
        View actorView = actingMinion();
        int blockerIntercept = blockerView.integerValue(Attributes.INTERCEPT, 0).value()
                + (blockerView.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false) ? 2 : 0);
        int actionIntercept = integerValue(Attributes.INTERCEPT, 0).value();
        int actorModifierIntercept = ActionModifier.actorInterceptDelta(game(), this, actorView, blockerView);
        int blockerModifierIntercept = ActionModifier.blockerInterceptDelta(game(), this, actorView, blockerView)
                + trackersMarkInterceptBonus(actorView, blockerView)
                + warningSirensInterceptBonus(blockerView);
        int dinPenalty = optionalBoolean(Attributes.DIN_OF_THE_DAMNED_ACTIVE, false)
                ? dinOfTheDamnedSuppressedIntercept(blockerView)
                : 0;
        int partnerIntercept = 0;
        Optional<View> partnerOpt = optionalId(Attributes.COTERIE_PARTNER_MINION)
                .filter(id -> !id.equals(blockerView.id()))
                .flatMap(id -> findView(game(), id))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested());
        if (partnerOpt.isPresent()) {
            View partnerView = partnerOpt.get();
            int pBase = partnerView.integerValue(Attributes.INTERCEPT, 0).value();
            int pMod = ActionModifier.blockerInterceptDelta(game(), this, actorView, partnerView)
                    + trackersMarkInterceptBonus(actorView, partnerView)
                    + warningSirensInterceptBonus(partnerView);
            int pDin = optionalBoolean(Attributes.DIN_OF_THE_DAMNED_ACTIVE, false)
                    ? dinOfTheDamnedSuppressedIntercept(partnerView)
                    : 0;
            partnerIntercept = pBase + pMod - pDin;
        }
        int total = blockerIntercept + actionIntercept + actorModifierIntercept + blockerModifierIntercept
                - dinPenalty + partnerIntercept;
        return ActionModifier.clampBlockerIntercept(game(), this, blockerView, total);
    }

    private int warningSirensInterceptBonus(View blockerView) {
        if (blockerView == null) {
            return 0;
        }
        String raw = optionalString(Attributes.WARNING_SIRENS_INTERCEPT).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        String needle = blockerView.id().toString();
        int count = 0;
        for (String token : raw.split(",")) {
            if (needle.equals(token.trim())) {
                count++;
            }
        }
        return count;
    }

    private int trackersMarkInterceptBonus(View actorView, View blockerView) {
        if (actorView == null || blockerView == null) {
            return 0;
        }
        return (int) actorView.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                        && "102003".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && Optional.of(blockerView.id()).equals(att.optionalId(Attributes.TRACKERS_MARK_MARKER)))
                .count();
    }

    private int unholyPenanceBleedBonus(View actorView, PlayerView targetPlayer) {
        if (actorView == null || targetPlayer == null) {
            return 0;
        }
        UUID actorId = actorView.id();
        UUID targetPlayerId = targetPlayer.id();
        return (int) game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "102072".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && Optional.of(actorId).equals(v.optionalId(Attributes.UNHOLY_PENANCE_OWNER))
                        && v.attachedTo()
                        .filter(host -> host.isInPlay()
                                && targetPlayerId.equals(host.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .isPresent())
                .count();
    }

    private int dinOfTheDamnedSuppressedIntercept(View blockerView) {
        int suppressed = 0;
        for (View att : blockerView.attachedViews()) {
            if (!att.isInPlay() || att.isContested()) {
                continue;
            }
            if (!isEquipmentOrConvictionView(att)) {
                continue;
            }
            for (var eff : att.optionalCard().map(Card::attributeEffects).orElse(List.of())) {
                if (Attributes.INTERCEPT.equals(eff.attribute())) {
                    int delta = Integer.parseInt(eff.alter(blockerView, Value.of("0")).value());
                    if (delta > 0) {
                        suppressed += delta;
                    }
                }
            }
        }
        for (ActionEffectView effView : attachedEffects()) {
            boolean fromEquipOrConv = effView.optionalId(Attributes.SOURCE_CARD)
                    .filter(game()::hasView)
                    .map(game()::getView)
                    .map(ActionView::isEquipmentOrConvictionView)
                    .orElse(false);
            if (!fromEquipOrConv) {
                continue;
            }
            for (var attrEff : effView.attributeEffects()) {
                if (Attributes.INTERCEPT.equals(attrEff.attribute())) {
                    int delta = Integer.parseInt(attrEff.alter(this, Value.of("0")).value());
                    if (delta > 0) {
                        suppressed += delta;
                    }
                }
            }
        }
        return suppressed;
    }

    private static boolean isEquipmentOrConvictionView(View v) {
        if (v == null) {
            return false;
        }
        String type = v.get(Card.TYPE);
        if ("Equipment".equals(type) || "Conviction".equals(type)) {
            return true;
        }
        return v.optionalCard()
                .map(c -> {
                    String ct = c.get(Card.TYPE);
                    return ct != null && (ct.contains("Equipment") || ct.contains("Conviction"));
                })
                .orElse(false);
    }

    /**
     * Computes the live bleed amount for this action by combining the acting
     * minion's evaluated
     * bleed amount (default {@code 1}), the action's innate bleed bonus, and all
     * active action-level bleed modifiers, floored at {@code 0}.
     *
     * @return effective bleed amount
     */
    public int bleedAmount() {
        View actor = actingMinion();
        int baseBleed = actor.integerValue(Attributes.BLEED_AMOUNT, 1).value();
        int deltaBleed = integerValue(Attributes.BLEED_AMOUNT, 0).value();
        PlayerView target = targetPlayer()
                .or(() -> effectiveTargetPlayerId()
                        .flatMap(id -> findPlayerView(game(), id)))
                .orElse(null);
        int unholyBonus = unholyPenanceBleedBonus(actor, target);
        int dynamicEffectBleed = attachedEffects().stream()
                .mapToInt(eff -> {
                    // Inevitability of the Void [AUS][NEC] (100974): +1 bleed per 10 cards in target's ash heap,
                    // evaluated dynamically so bleed redirection / ash heap changes update the bonus live.
                    if ("100974:sup".equals(eff.actionEffectDefinitionId())) {
                        return target != null ? target.ashHeap().size() / 10 : 0;
                    }
                    String raw = eff.getEntity().get(Attributes.BLEED_AMOUNT);
                    if (raw == null || raw.isBlank()) {
                        return 0;
                    }
                    try {
                        return Integer.parseInt(raw.trim());
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .sum() + unholyBonus;
        int modifierBleed = ActionModifier.bleedDelta(game(), this, actor, target);
        int cameraPhoneDeduction = net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .isCameraPhoneBleedAction(this)
                ? net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .excludedOtherEquipmentBleedBonus(game(), this, actor)
                : 0;
        int hexapedBleedBonus = hexapedLinkBonus(actor);
        int rawBleed = Math.max(0,
                baseBleed + deltaBleed + dynamicEffectBleed + modifierBleed + hexapedBleedBonus
                        - cameraPhoneDeduction);
        if (optionalBoolean(Attributes.CONTINGENCY_PLANNING_BLEED_CAP, false)) {
            return Math.min(1, rawBleed);
        }
        return rawBleed;
    }

    /**
     * Collects read-only explanation lines detailing how {@link #bleedAmount()} was calculated,
     * starting from the acting minion's base bleed and listing every active permanent, action
     * card, modifier, reaction, and special cap contributing to the total.
     *
     * @return immutable list of bleed calculation explanation lines
     */
    public List<String> bleedAmountExplanations() {
        View actor = actingMinion();
        List<String> explanations = new ArrayList<>();

        String rawActorBase = actor.getEntity().get(Attributes.BLEED_AMOUNT);
        int printedBase = 1;
        if (rawActorBase != null && !rawActorBase.isBlank()) {
            try {
                printedBase = Integer.parseInt(rawActorBase.trim());
            } catch (NumberFormatException ignored) {
                printedBase = 1;
            }
        }
        explanations.add("Base bleed: " + printedBase);

        Value<Integer> actorBleedVal = actor.integerValue(Attributes.BLEED_AMOUNT, 1);
        for (String desc : actorBleedVal.descriptions()) {
            if (desc != null && !desc.isBlank()
                    && !"Default value".equalsIgnoreCase(desc.trim())
                    && !"Entity attribute".equalsIgnoreCase(desc.trim())) {
                explanations.add(desc.trim());
            }
        }

        String rawActionBonus = getEntity().get(Attributes.BLEED_AMOUNT);
        if (rawActionBonus != null && !rawActionBonus.isBlank()) {
            try {
                int actionBonus = Integer.parseInt(rawActionBonus.trim());
                if (actionBonus != 0) {
                    String actionSourceName = sourceCard()
                            .flatMap(View::optionalCard)
                            .map(Card::name)
                            .or(() -> optionalCard().map(Card::name))
                            .orElse("action");
                    explanations.add((actionBonus > 0 ? "+" : "") + actionBonus
                            + " bleed from " + actionSourceName);
                }
            } catch (NumberFormatException ignored) {
                // ignore non-numeric attribute
            }
        }

        Value<Integer> actionDeltaVal = integerValue(Attributes.BLEED_AMOUNT, 0);
        for (String desc : actionDeltaVal.descriptions()) {
            if (desc != null && !desc.isBlank()
                    && !"Default value".equalsIgnoreCase(desc.trim())
                    && !"Entity attribute".equalsIgnoreCase(desc.trim())) {
                explanations.add(desc.trim());
            }
        }

        PlayerView target = targetPlayer()
                .or(() -> effectiveTargetPlayerId()
                        .flatMap(id -> findPlayerView(game(), id)))
                .orElse(null);

        for (ActionEffectView eff : attachedEffects()) {
            if ("100974:sup".equals(eff.actionEffectDefinitionId())) {
                int invBonus = target != null ? target.ashHeap().size() / 10 : 0;
                if (invBonus != 0) {
                    explanations.add((invBonus > 0 ? "+" : "") + invBonus + " bleed from Inevitability of the Void");
                }
                continue;
            }
            String raw = eff.getEntity().get(Attributes.BLEED_AMOUNT);
            if (raw != null && !raw.isBlank()) {
                try {
                    int val = Integer.parseInt(raw.trim());
                    if (val != 0) {
                        String sourceName = eff.optionalId(Attributes.SOURCE_CARD)
                                .map(id -> game().getView(id))
                                .flatMap(View::optionalCard)
                                .map(Card::name)
                                .or(() -> eff.optionalCard().map(Card::name))
                                .orElse("action effect");
                        explanations.add((val > 0 ? "+" : "") + val + " bleed from " + sourceName);
                    }
                } catch (NumberFormatException ignored) {
                    // ignore non-numeric attribute
                }
            }
        }

        int unholyBonus = unholyPenanceBleedBonus(actor, target);
        if (unholyBonus != 0) {
            explanations.add((unholyBonus > 0 ? "+" : "") + unholyBonus + " bleed from Unholy Penance");
        }

        explanations.addAll(ActionModifier.bleedDeltaExplanations(game(), this, actor, target));

        int hexapedBonus = hexapedLinkBonus(actor);
        if (hexapedBonus != 0) {
            explanations.add((hexapedBonus > 0 ? "+" : "") + hexapedBonus + " bleed from Hexaped");
        }

        int cameraPhoneDeduction = net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .isCameraPhoneBleedAction(this)
                ? net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .excludedOtherEquipmentBleedBonus(game(), this, actor)
                : 0;
        if (cameraPhoneDeduction > 0) {
            explanations.add("-" + cameraPhoneDeduction
                    + " bleed (Camera Phone excludes other equipment bleed bonuses)");
        }

        if (optionalBoolean(Attributes.CONTINGENCY_PLANNING_BLEED_CAP, false)) {
            explanations.add("Capped at 1 bleed (Contingency Planning)");
        }

        return List.copyOf(explanations);
    }

    /**
     * Computes the live hunt blood gain amount by combining the acting minion's
     * evaluated hunt
     * amount (default {@code 1}) with active action-level hunt modifiers, floored
     * at {@code 0}.
     *
     * @return effective hunt blood gain
     */
    public int huntAmount() {
        if (optionalBoolean(Attributes.PREVENT_HUNT_BLOOD_GAIN, false)) {
            return 0;
        }
        View actor = actingMinion();
        int baseHunt = actor.integerValue(Attributes.HUNT_AMOUNT, 1).value();
        int modifierHunt = ActionModifier.huntDelta(game(), this, actor);
        int deltaHunt = integerValue(Attributes.HUNT_AMOUNT, 0).value();
        return Math.max(0, baseHunt + modifierHunt + deltaHunt);
    }

    /**
     * Records {@code minionId} in {@link Attributes#BLOCKED_BY_MINIONS} so post-resolution and
     * pre-resolution effects accurately know this minion blocked the action even if a subsequent
     * continuation effect (e.g., {@code Form of Mist}, {@code Go-getter}) clears
     * {@link Attributes#BLOCKING_MINION} ({@code [LSJ 20070417] [ANK 20230319]}).
     *
     * @param minionId the blocking minion UUID
     */
    public void recordBlockedMinion(UUID minionId) {
        if (minionId == null) {
            return;
        }
        String token = minionId.toString();
        String existing = optionalString(Attributes.BLOCKED_BY_MINIONS).orElse("");
        if (existing.isBlank()) {
            set(Attributes.BLOCKED_BY_MINIONS, token);
        } else if (!java.util.Arrays.asList(existing.split(",")).contains(token)) {
            set(Attributes.BLOCKED_BY_MINIONS, existing + "," + token);
        }
        for (ActionEffectView eff : attachedEffects()) {
            if (Optional.of(minionId).equals(eff.subjectId())) {
                eff.set("blockedAfterAttach", true);
            }
        }
    }

    /**
     * Returns {@code true} if {@code minionId} has successfully blocked this action at any point
     * (including prior to {@link #continueAfterBlock()}).
     *
     * @param minionId candidate minion UUID
     * @return {@code true} if {@code minionId} blocked this action
     */
    public boolean hasMinionBlocked(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (outcome().orElse(null) == ActionOutcome.BLOCKED
                && Optional.of(minionId).equals(blockingMinionId())) {
            return true;
        }
        String raw = optionalString(Attributes.BLOCKED_BY_MINIONS).orElse("");
        return !raw.isBlank() && java.util.Arrays.asList(raw.split(",")).contains(minionId.toString());
    }

    /**
     * Records {@code minionId} as participating in a successful {@code Coterie Tactics} block so
     * both vampires count as having blocked for {@code POST_BLOCK} reactions ({@code [LSJ 20090309]}).
     *
     * @param minionId participating blocker UUID
     */
    public void recordCoterieBlocker(UUID minionId) {
        if (minionId == null) {
            return;
        }
        String token = minionId.toString();
        String existing = optionalString(Attributes.COTERIE_BLOCKERS).orElse("");
        if (existing.isBlank()) {
            set(Attributes.COTERIE_BLOCKERS, token);
        } else if (!java.util.Arrays.asList(existing.split(",")).contains(token)) {
            set(Attributes.COTERIE_BLOCKERS, existing + "," + token);
        }
    }

    /**
     * Returns {@code true} if {@code minionId} is recorded in {@link Attributes#COTERIE_BLOCKERS}.
     *
     * @param minionId candidate minion UUID
     * @return {@code true} if {@code minionId} was a co-blocker via {@code Coterie Tactics}
     */
    public boolean isCoterieBlocker(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        String raw = optionalString(Attributes.COTERIE_BLOCKERS).orElse("");
        return !raw.isBlank() && java.util.Arrays.asList(raw.split(",")).contains(minionId.toString());
    }

    /**
     * Tests whether any attached effect forbids {@code candidateMinion} from
     * blocking this action.
     *
     * @param candidateMinion the candidate blocking minion view
     * @return {@code true} if blocking is forbidden for {@code candidateMinion}
     */
    public boolean isBlockingForbidden(View candidateMinion) {
        if (candidateMinion == null) {
            return false;
        }
        if (!isBlockingForbiddenDirect(candidateMinion)) {
            return false;
        }
        // Sonja Blue (201306): "May block as an ally" ([LSJ 20050224-1] / [LSJ 20060503]).
        // Re-evaluate block restrictions treating Sonja Blue as an ally; does not grant
        // ally-only intercept or alter her vampire status in combat.
        if ("201306".equals(candidateMinion.optionalString(Attributes.CARD_ID).orElse(null))
                && !candidateMinion.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), candidateMinion)) {
            return CardRequirements.withBlockAsAllyCandidate(
                    candidateMinion.id(), () -> isBlockingForbiddenDirect(candidateMinion));
        }
        return true;
    }

    private boolean isBlockingForbiddenDirect(View candidateMinion) {
        if (optionalBoolean(Attributes.ACTION_UNBLOCKABLE, false)) {
            return true;
        }
        if (TimedMinionRestrictions.hasRestriction(candidateMinion, MinionRestriction.CANNOT_BLOCK)
                || candidateMinion.isUsedThisTurn("100907:restricted")
                || candidateMinion.optionalCard().map(Card::cannotBlock).orElse(false)
                || candidateMinion.booleanValue(Attributes.CANNOT_BLOCK, false).value()) {
            return true;
        }
        // Legion (101092): fledgling cannot block while its creator vampire is not ready or is contested.
        if (isLegionFledglingRestricted(game(), candidateMinion)) {
            return true;
        }
        // Lord of Serenity [for] (101123): only vampires ignore normal blocking restrictions.
        if (definition().vampiresIgnoreBlockingRestrictions()
                && !CardRequirements.isVampire().test(game(), candidateMinion)) {
            UUID blockerCtrl = candidateMinion.optionalId(Attributes.CONTROLLER).orElse(null);
            List<UUID> normalOrder = computeBlockingOrder(game(), actingPlayerId(), false, null);
            if (blockerCtrl == null || !normalOrder.contains(blockerCtrl)) {
                return true;
            }
        }
        if ("200502:take_control".equals(optionalString(Attributes.ACTION_DEFINITION_ID).orElse(null))
                && Optional.of(candidateMinion.id()).equals(optionalId(Attributes.SOURCE_CARD))) {
            return true;
        }
        if ("100057".equals(optionalCardId().orElse(null))
                && !CardRequirements.isTitled().test(game(), candidateMinion)) {
            return true;
        }
        // Propaganda (101495): titled vampires cannot block this action.
        if (StandardGameActions.CARD_PROPAGANDA.equals(optionalCardId().orElse(null))
                && CardRequirements.isVampire().test(game(), candidateMinion)
                && CardRequirements.isTitled().test(game(), candidateMinion)) {
            return true;
        }
        // Red List (101574): the chosen target minion may not attempt to block this action.
        if ("101574".equals(optionalCardId().orElse(null))
                && Optional.of(candidateMinion.id()).equals(optionalId(Attributes.TARGET_MINION))) {
            return true;
        }
        // Reality [chi] (101560): attached vampire cannot block.
        if (candidateMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                && "101560".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return true;
        }
        if (optionalBoolean(Attributes.CHEAT_THE_FATES_TEM_MODE, false)
                && !CardRequirements.hasDiscipline("tem").test(game(), candidateMinion)) {
            return true;
        }
        View actor = actingMinion();
        if (candidateMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isContested()
                && "100977".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                && Optional.of(actor.id()).equals(att.optionalId(Attributes.INFECTION_CANNOT_BLOCK_ACTOR)))) {
            return true;
        }
        if (candidateMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                && "101244".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return true;
        }
        if (ActionModifier.isBlockingForbidden(game(), this, actor, candidateMinion)) {
            return true;
        }
        if (Boolean.parseBoolean(candidateMinion.get(Attributes.CANNOT_BLOCK_TITLED_WHILE_UNTITLED))) {
            Title blockerTitle = candidateMinion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                    ? null
                    : candidateMinion.enumValue(Attributes.TITLE, Title.class, null).value();
            boolean blockerUntitled = blockerTitle == null;
            boolean actorTitled = !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                    && actor.enumValue(Attributes.TITLE, Title.class, null).value() != null;
            if (blockerUntitled && actorTitled) {
                return true;
            }
        }
        String excludedClans = candidateMinion.get(Attributes.CANNOT_BLOCK_CLAN);
        if (excludedClans != null && !excludedClans.isBlank()
                && !candidateMinion.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), candidateMinion)) {
            for (String token : excludedClans.split(",")) {
                if (Clan.fromName(token)
                        .map(c -> CardRequirements.hasClan(c).test(game(), actor))
                        .orElse(false)) {
                    return true;
                }
            }
        }
        String eotExcludedClans = candidateMinion.optionalString(Attributes.CANNOT_BLOCK_CLAN_EOT).orElse("");
        if (!eotExcludedClans.isBlank()) {
            for (String token : eotExcludedClans.split(",")) {
                if (Clan.fromName(token)
                        .map(c -> CardRequirements.hasClan(c).test(game(), actor))
                        .orElse(false)) {
                    return true;
                }
            }
        }
        if (Boolean.parseBoolean(candidateMinion.get(Attributes.CANNOT_BLOCK_VAMPIRES))
                && !candidateMinion.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), candidateMinion)
                && CardRequirements.isVampire().test(game(), actor)) {
            return true;
        }
        if (isBlindSpotForbiddenAgainst(candidateMinion, actor.id())) {
            return true;
        }
        if (net.vekn.vtes.cards.library.LibraryCardSupport.oathCountersFrom(candidateMinion, actor.id()) >= 2) {
            return true;
        }
        if (actor.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                && CardRequirements.isVampire().test(game(), candidateMinion)) {
            return true;
        }
        String clanLoyaltyForbidden = actor.optionalString(Attributes.CLAN_LOYALTY_FORBIDDEN_CLANS).orElse("");
        if (!clanLoyaltyForbidden.isBlank() && CardRequirements.isVampire().test(game(), candidateMinion)) {
            for (String token : clanLoyaltyForbidden.split(",")) {
                if (Clan.fromName(token)
                        .map(c -> CardRequirements.hasClan(c).test(game(), candidateMinion))
                        .orElse(false)) {
                    return true;
                }
            }
        }
        for (ActionEffectView effectView : attachedEffects()) {
            for (BlockRestrictionPredicate predicate : effectView.definition().blockRestrictions()) {
                if (predicate.forbidsBlock(game(), this, effectView, candidateMinion)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Enforces active block restrictions during {@link ActionState#BLOCK_ATTEMPT}.
     * If the declared
     * blocking minion is forbidden from blocking or is no longer ready/uncontested,
     * immediately ceases
     * the block and returns the action to {@link ActionState#SELECT_BLOCKERS}.
     *
     * @return {@code true} if an active blocker was forced to cease blocking
     */
    public boolean enforceBlockRestrictions() {
        if (state() != ActionState.BLOCK_ATTEMPT) {
            return false;
        }
        Optional<View> blockerOpt = blockingMinion();
        if (blockerOpt.isEmpty()) {
            return false;
        }
        View blocker = blockerOpt.get();
        Region blockerRegion = blocker.optionalEnum(Attributes.REGION, Region.class, null);
        boolean unleashVirtual = blocker.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false)
                && isUnleashHellsFuryVirtualBlocker(game(), blocker);
        boolean validReady = unleashVirtual
                || (blockerRegion == Region.READY
                && !blocker.isAnyContested()
                && (net.vekn.vtes.cards.CardRequirements.isReadyToReact().test(game(), blocker)
                || canBlockLockedWithoutWake(game(), this, blocker)));
        if (!isBlockingForbidden(blocker) && validReady) {
            return false;
        }
        returnFromFailedBlock(blocker.id());
        return true;
    }

    /**
     * Checks whether {@code blocker} is permitted to attempt to block {@code action} while locked
     * without being woken (e.g., {@code No Secrets From the Magaji} {@code 101291} when blocking a
     * vampire per {@code [LSJ 20070208]} — reaction cards remain unplayable while locked).
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param blocker candidate blocking minion view
     * @return {@code true} if locked non-wake blocking is permitted against {@code action}
     */
    public static boolean canBlockLockedWithoutWake(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null || blocker.isAnyContested()) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null || !net.vekn.vtes.cards.CardRequirements.isVampire().test(game, actor)) {
            return false;
        }
        return blocker.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101291".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Mutates a named argument on this action, ensures it is tracked in
     * {@link Attributes#ARGUMENTS},
     * and re-evaluates block restrictions.
     *
     * @param name  the argument attribute name, must not be null
     * @param value the new serialized argument value, or {@code null} to clear
     * @throws EngineInvalidArgumentException if {@code name} is null or blank
     */
    public void setArgument(String name, String value) {
        TraceContext context = TraceContext.of(this, "setArgument")
                .argument("name", name)
                .argument("value", value)
                .requireNonNull(name, "Argument name is null");
        context.require(() -> !name.isBlank(), "Argument name must not be blank");
        set(name, value);
        List<String> names = new ArrayList<>(argumentNames());
        if (!names.contains(name)) {
            names.add(name);
            set(Attributes.ARGUMENTS, String.join(",", names));
        }
        enforceBlockRestrictions();
    }

    /**
     * Redirects this directed action to {@code newTargetPlayerId} (e.g. via
     * Deflection), clearing any active blocker and all previous block declines
     * while preserving attempted blocker history, resetting
     * {@link Attributes#BLOCKING_ORDER} to the new target player, returning to
     * {@link ActionState#SELECT_BLOCKERS}, and resetting impulse to the acting
     * player.
     *
     * @param newTargetPlayerId the new active Methuselah UUID, must not be null or
     *                          ousted
     * @throws EngineInvalidArgumentException if {@code newTargetPlayerId} is null,
     *                                        ousted, already the
     *                                        target player, or equals the acting
     *                                        player on a bleed
     * @throws EngineNoSuchElementException   if no player exists for
     *                                        {@code newTargetPlayerId}
     */
    public void changeTargetPlayer(UUID newTargetPlayerId) {
        TraceContext context = TraceContext.of(this, "changeTargetPlayer")
                .argument("newTargetPlayerId", newTargetPlayerId)
                .requireNonNull(newTargetPlayerId, "New target player ID is null")
                .enter();
        PlayerView newTarget = game().getView(newTargetPlayerId, PlayerView.class);
        context.require(() -> !newTarget.isOusted(), "Cannot redirect action to an ousted player");
        context.require(() -> !Optional.of(newTargetPlayerId).equals(targetPlayerId()),
                "Action already targets player ${newTargetPlayerId}");
        context.require(() -> actionKind() != ActionKind.BLEED
                        || !newTargetPlayerId.equals(actingPlayerId()),
                "Cannot redirect bleed to acting player");

        Optional<UUID> oldTarget = targetPlayerId();
        set(Attributes.TARGET_PLAYER, newTargetPlayerId);
        List<String> names = new ArrayList<>(argumentNames());
        if (!names.contains(Attributes.TARGET_PLAYER)) {
            names.add(Attributes.TARGET_PLAYER);
            set(Attributes.ARGUMENTS, String.join(",", names));
        }
        if (oldTarget.isPresent() && optionalId(Attributes.TARGET).equals(oldTarget)) {
            set(Attributes.TARGET, newTargetPlayerId);
        }

        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.DIRECTED, true);
        setUuidCsv(Attributes.DECLINED_BLOCK_PLAYERS, List.of());
        setUuidCsv(Attributes.BLOCKING_ORDER, List.of(newTargetPlayerId));
        set(Attributes.CURRENT_BLOCKING_PLAYER, newTargetPlayerId);
        set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        enforceBlockRestrictions();
        syncGameWindow();
        context.leave();
    }

    /**
     * Declares {@code minionId} as the blocking minion on behalf of
     * {@code playerId} during
     * {@link ActionState#SELECT_BLOCKERS}, advancing the action to
     * {@link ActionState#BLOCK_ATTEMPT}.
     *
     * @param playerId the defending player declaring the block, must not be null
     * @param minionId the blocking minion UUID, must not be null
     * @throws EngineInvalidArgumentException if window, impulse, state, or minion
     *                                        block eligibility fails
     */
    public void declareBlock(UUID playerId, UUID minionId) {
        TraceContext context = TraceContext.of(this, "declareBlock")
                .argument("playerId", playerId)
                .argument("minionId", minionId)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(minionId, "MinionId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.SELECT_BLOCKERS,
                "Cannot declare block outside SELECT_BLOCKERS");
        context.require(() -> blockingMinionId().isEmpty(),
                "Another minion is already declared as blocking");
        context.require(() -> canPlayerDeclareBlock(playerId),
                "Player does not have the opportunity to block");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");
        View minion = game().getView(minionId);
        context.require(() -> CardRequirements.canDeclareBlock().test(game(), minion),
                "Minion cannot declare block");
        context.require(() -> !(StandardGameActions.CARD_PROPAGANDA.equals(optionalCardId().orElse(null))
                        && CardRequirements.isTitled().test(game(), minion)),
                "Titled vampires cannot block Propaganda");
        context.require(() -> canMinionPayBlockAttemptCosts(minion),
                "Minion cannot pay block attempt cost");
        activateBlock(minion, null);
        context.leave();
    }

    /**
     * Declares {@code minion} as the blocking minion as required by an attached
     * reaction card during
     * {@link ActionState#SELECT_BLOCKERS}.
     *
     * @param minion the blocking minion view, must not be null
     * @throws EngineInvalidArgumentException if the action is not in
     *                                        {@link ActionState#SELECT_BLOCKERS},
     *                                        a blocker already exists, or the
     *                                        minion is ineligible/forbidden
     */
    public void declareBlockFromReaction(View minion) {
        declareBlockFromReaction(minion, null);
    }

    private void declareBlockFromReaction(View minion, ActionEffectView triggeringEffect) {
        TraceContext context = TraceContext.of(this, "declareBlockFromReaction")
                .argument("minion", minion)
                .requireNonNull(minion, "Minion is null")
                .enter();
        context.require(() -> state() == ActionState.SELECT_BLOCKERS,
                "Cannot declare block from reaction outside SELECT_BLOCKERS");
        context.require(() -> blockingMinionId().isEmpty(),
                "Another minion is already declared as blocking");
        boolean unleashVirtualBlocker = isUnleashHellsFuryVirtualBlocker(game(), minion);
        context.require(() -> unleashVirtualBlocker
                        || (CardRequirements.isMinion().test(game(), minion)
                        && CardRequirements.isReady().test(game(), minion)),
                "Blocking minion must be ready");
        UUID controllerId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
        context.require(() -> controllerId != null && !controllerId.equals(actingPlayerId()),
                "Acting player cannot block own action");
        context.require(() -> !hasDeclinedBlocks(controllerId),
                "Player already declined to block this action");
        if (unleashVirtualBlocker) {
            minion.set(Attributes.UNLEASH_HELLS_FURY_BLOCKER, true);
        }
        try {
            if (triggeringEffect != null && triggeringEffect.definition().ignoresBlockingRestrictions()) {
                context.require(() -> isCrossTableBlockWindowOpen() && !isNormalBlockingPlayer(controllerId),
                        "Cross-table block reaction is only allowed outside normal blocks");
            } else {
                context.require(() -> Optional.of(controllerId).equals(currentBlockingPlayerId())
                                || (isCrossTableBlockWindowOpen() && allowsPassiveCrossTableBlock(minion)),
                        "Player does not have the opportunity to block");
            }
            context.require(() -> !hasAttemptedBlock(minion.id()),
                    "Minion already attempted to block this action");
            context.require(() -> !isBlockingForbidden(minion),
                    "Minion is forbidden from blocking this action");
            context.require(() -> !(StandardGameActions.CARD_PROPAGANDA.equals(optionalCardId().orElse(null))
                            && CardRequirements.isTitled().test(game(), minion)),
                    "Titled vampires cannot block Propaganda");
            context.require(() -> canMinionPayBlockAttemptCosts(minion),
                    "Minion cannot pay block attempt cost");
            activateBlock(minion, triggeringEffect);
        } catch (RuntimeException ex) {
            if (unleashVirtualBlocker) {
                minion.set(Attributes.UNLEASH_HELLS_FURY_BLOCKER, (String) null);
            }
            throw ex;
        }
        context.leave();
    }

    private static boolean isUnleashHellsFuryVirtualBlocker(Game game, View view) {
        return view != null && view.isInPlay()
                && !view.isAnyContested()
                && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, view))
                && "102076".equals(view.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private void activateBlock(View minion, ActionEffectView triggeringEffect) {
        payBlockAttemptCosts(minion);
        boolean unleashActive = minion.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false);
        if (unleashActive ? !minion.isInPlay()
                : minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            returnFromFailedBlock(minion.id());
            return;
        }
        int nextAttempt = blockAttempt() + 1;
        UUID blockerController = minion.optionalId(Attributes.CONTROLLER)
                .orElseGet(this::actingPlayerId);
        set(Attributes.CURRENT_BLOCKING_PLAYER, blockerController);
        set(Attributes.BLOCKING_MINION, minion.id());
        set(Attributes.BLOCK_ATTEMPT, nextAttempt);
        if (triggeringEffect != null) {
            triggeringEffect.set(Attributes.BLOCK_ATTEMPT, nextAttempt);
        }
        set(Attributes.ACTION_STEP, ActionState.BLOCK_ATTEMPT);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, blockerController);
        dispatchImmediateTriggers(game(), TriggerContext.blockAttempted(id(), minion.id()));
        syncGameWindow();
    }

    /**
     * Fails the current block attempt without locking the blocking minion and locks
     * out the
     * blocking minion's controller from further block attempts on this action (used
     * by
     * Crocodile's Tongue).
     */
    public void failBlockAndLockOutController() {
        UUID blockerId = blockingMinionId().orElse(null);
        UUID blockerControllerId = currentBlockingPlayerId().orElse(null);
        returnFromFailedBlock(blockerId);
        if (blockerControllerId != null) {
            addDeclinedBlockPlayer(blockerControllerId);
            if (Optional.of(blockerControllerId).equals(currentBlockingPlayerId())) {
                advanceAfterBlockDecline();
            }
        }
    }

    /**
     * Fails the current block attempt, prevents the blocking minion from attempting
     * to block
     * this action again, and returns to {@link ActionState#SELECT_BLOCKERS}.
     */
    public void failCurrentBlock() {
        blockingMinionId().ifPresent(this::returnFromFailedBlock);
    }

    /**
     * Cancels a successful block during {@link ActionState#ACTION_BLOCKED} (e.g., {@code Crypt's
     * Sons} {@code 100476}), preventing the blocker from attempting to block again and returning
     * cleanly to {@link ActionState#SELECT_BLOCKERS} without dispatching {@code BLOCK_FAILED}
     * triggers ({@code [ANK 20190116]}) and clearing blocked-window state for any subsequent block.
     */
    public void cancelBlockAndContinueWithoutBlockFailed() {
        set(Attributes.ACTION_OUTCOME, (String) null);
        set("actionBlockedWindowDone", (String) null);
        set("blockerActionBlockedDone", (String) null);
        set("actionDefOnBlockedDone", (String) null);
        blockingMinionId().ifPresent(blockerId -> returnFromFailedBlock(blockerId, false));
    }

    /**
     * Resumes a suspended action in {@link ActionState#SELECT_BLOCKERS} after
     * combat ended with {@code continueActionAfterCombat} (e.g., superior
     * {@code Form of Mist}), recording {@code previousBlockerId} in
     * {@code ATTEMPTED_BLOCKERS} so that minion cannot attempt to block this
     * action again.
     *
     * @param previousBlockerId UUID of the minion that blocked before combat, may be {@code null}
     */
    public void resumeSelectBlockersAfterCombat(UUID previousBlockerId) {
        set(Attributes.ACTION_OUTCOME, (String) null);
        // [LSJ 20070808-1]: Continuing a blocked action card restores it from the ash heap to limbo.
        optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> findView(game(), id))
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .ifPresent(c -> {
                    c.moveTo(Region.AS_IS_PLAYED);
                    c.optionalId(Attributes.OWNER)
                            .flatMap(oid -> findPlayerView(game(), oid))
                            .ifPresent(PlayerView::reconcile);
                });
        returnFromFailedBlock(previousBlockerId, false);
    }

    /**
     * Withdraws the currently declared blocking minion from a losing block attempt
     * ({@code stealth() > intercept()}), recording that minion in {@code ATTEMPTED_BLOCKERS},
     * firing {@link TriggerType#BLOCK_FAILED}, and returning the action to
     * {@link ActionState#SELECT_BLOCKERS} for the same defending player so another minion may
     * attempt to block or blocks may be declined, with impulse returning to the acting player.
     *
     * @param playerId the defending player controlling the block attempt, must not
     *                 be null
     * @throws EngineInvalidArgumentException if not in
     *                                        {@link ActionState#BLOCK_ATTEMPT}, no
     *                                        blocker exists, caller does not hold
     *                                        blocking impulse, or
     *                                        {@code intercept() >= stealth()}
     */
    public void ceaseBlock(UUID playerId) {
        TraceContext context = TraceContext.of(this, "ceaseBlock")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.BLOCK_ATTEMPT,
                "Cannot cease block outside BLOCK_ATTEMPT");
        context.require(() -> blockingMinionId().isPresent(),
                "No blocking minion is currently declared");
        context.require(() -> Optional.of(playerId).equals(currentBlockingPlayerId()),
                "Player is not the current blocking player");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");
        context.require(() -> stealth() > intercept(),
                "Cannot cease block when intercept meets or exceeds stealth");

        UUID blockerId = blockingMinionId().orElse(null);
        returnFromFailedBlock(blockerId);
        context.leave();
    }

    /**
     * Records a block-attempt cost specification (such as {@code BLOOD_NO_OBL:1} or
     * {@code BLOOD_OR_LIFE:1}) on this action so future block declarations must pay
     * it
     * and the UI can display it during {@link ActionState#SELECT_BLOCKERS}.
     *
     * @param costSpec the cost specification, must not be null or blank
     */
    public void addBlockAttemptCost(String costSpec) {
        if (costSpec == null || costSpec.isBlank()) {
            return;
        }
        List<String> existing = new ArrayList<>(blockAttemptCosts());
        existing.add(costSpec.trim());
        set(Attributes.BLOCK_ATTEMPT_COSTS, String.join(",", existing));
    }

    /**
     * Returns all block-attempt cost specifications active on this action.
     *
     * @return immutable list of cost specifications
     */
    public List<String> blockAttemptCosts() {
        String raw = optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns {@code true} if {@code costSpec} applies to {@code minion}.
     *
     * @param minion   the candidate blocking minion
     * @param costSpec the cost specification
     * @return {@code true} if {@code minion} is subject to this cost
     */
    public boolean doesCostSpecApplyTo(View minion, String costSpec) {
        if (minion == null || game() == null || costSpec == null || costSpec.isBlank()) {
            return false;
        }
        String kind = costSpec.split(":", 2)[0].trim();
        boolean isVampOrVirtual = CardRequirements.isVampire().test(game(), minion)
                || isUnleashHellsFuryVirtualBlocker(game(), minion);
        if ("BLOOD_NO_OBL".equals(kind)) {
            return !CardRequirements.hasDiscipline("obl").test(game(), minion);
        }
        if ("BLOOD_NO_OBT".equals(kind)) {
            return !CardRequirements.hasDiscipline("obt").test(game(), minion);
        }
        if ("VAMPIRE_BLOOD".equals(kind)) {
            return isVampOrVirtual;
        }
        return "BLOOD_OR_LIFE".equals(kind) || "BLOOD".equals(kind);
    }

    /**
     * Returns {@code true} if {@code minion} can pay {@code costSpec} (or if it
     * does not apply).
     *
     * @param minion   the candidate blocking minion
     * @param costSpec the cost specification
     * @return {@code true} if payable or not applicable
     */
    public boolean canMinionPayBlockAttemptCost(View minion, String costSpec) {
        if (!doesCostSpecApplyTo(minion, costSpec)) {
            return true;
        }
        String[] parts = costSpec.split(":", 2);
        String kind = parts[0].trim();
        int amount = parts.length == 2 ? Integer.parseInt(parts[1].trim()) : 1;
        boolean isVampOrVirtual = CardRequirements.isVampire().test(game(), minion)
                || isUnleashHellsFuryVirtualBlocker(game(), minion);
        if ("BLOOD_NO_OBL".equals(kind) || "BLOOD_NO_OBT".equals(kind)
                || "BLOOD".equals(kind) || "VAMPIRE_BLOOD".equals(kind)) {
            return isVampOrVirtual
                    && minion.optionalInteger(Attributes.BLOOD, 0) >= amount;
        }
        if ("BLOOD_OR_LIFE".equals(kind)) {
            if (isVampOrVirtual) {
                return minion.optionalInteger(Attributes.BLOOD, 0) >= amount;
            }
            return minion.optionalInteger(Attributes.LIFE, 0) >= amount;
        }
        return true;
    }

    /**
     * Returns {@code true} if {@code minion} can pay all active block-attempt costs
     * on this action.
     *
     * @param minion the candidate blocking minion
     * @return {@code true} if all active costs can be paid
     */
    public boolean canMinionPayBlockAttemptCosts(View minion) {
        for (String spec : blockAttemptCosts()) {
            if (!canMinionPayBlockAttemptCost(minion, spec)) {
                return false;
            }
        }
        View actor = actingMinion();
        int bloodOrLifeCost = ActionModifier.blockAttemptBloodOrLifeCost(game(), this, actor, minion);
        if (bloodOrLifeCost > 0
                && !canMinionPayBlockAttemptCost(minion, "BLOOD_OR_LIFE:" + bloodOrLifeCost)) {
            return false;
        }
        int libraryBurnCost = ActionModifier.blockAttemptLibraryBurnCost(game(), this, actor, minion);
        if (libraryBurnCost > 0 && minion != null) {
            PlayerView ctrl = game().getView(minion.controllerId(), PlayerView.class);
            if (ctrl.library().size() < libraryBurnCost) {
                return false;
            }
        }
        int modifierBloodCost = ActionModifier.blockAttemptBloodCost(game(), this, actor, minion);
        if (modifierBloodCost > 0
                && !canMinionPayBlockAttemptCost(minion, "BLOOD:" + modifierBloodCost)) {
            return false;
        }
        return true;
    }

    /**
     * Deducts {@code costSpec} from {@code minion} if it applies to {@code minion}.
     *
     * @param minion   the blocking minion
     * @param costSpec the cost specification
     */
    public void payBlockAttemptCost(View minion, String costSpec) {
        if (!doesCostSpecApplyTo(minion, costSpec)) {
            return;
        }
        String[] parts = costSpec.split(":", 2);
        String kind = parts[0].trim();
        int amount = parts.length == 2 ? Integer.parseInt(parts[1].trim()) : 1;
        if (("BLOOD_NO_OBL".equals(kind) || "BLOOD_NO_OBT".equals(kind)
                || "BLOOD".equals(kind) || "VAMPIRE_BLOOD".equals(kind))
                && CardRequirements.isVampire().test(game(), minion)) {
            StandardGameActions.payBlood(minion, amount);
        } else if ("BLOOD_OR_LIFE".equals(kind)) {
            if (CardRequirements.isVampire().test(game(), minion)) {
                StandardGameActions.payBlood(minion, amount);
            } else {
                int remaining = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - amount);
                minion.set(Attributes.LIFE, remaining);
                if (remaining <= 0) {
                    if (CardRequirements.isImbued().test(game(), minion)) {
                        minion.set(Attributes.LOCKED, false);
                        minion.moveTo(Region.INCAPACITATED);
                    } else {
                        minion.burn(Region.ASH_HEAP);
                    }
                    minion.optionalId(Attributes.CONTROLLER)
                            .map(game().view()::player)
                            .ifPresent(PlayerView::reconcile);
                }
            }
        }
    }

    /**
     * Deducts all active block-attempt costs from {@code minion}.
     *
     * @param minion the blocking minion
     */
    public void payBlockAttemptCosts(View minion) {
        for (String spec : blockAttemptCosts()) {
            payBlockAttemptCost(minion, spec);
        }
        View actor = actingMinion();
        int bloodOrLifeCost = ActionModifier.blockAttemptBloodOrLifeCost(game(), this, actor, minion);
        if (bloodOrLifeCost > 0) {
            payBlockAttemptCost(minion, "BLOOD_OR_LIFE:" + bloodOrLifeCost);
        }
        int modifierBloodCost = ActionModifier.blockAttemptBloodCost(game(), this, actor, minion);
        if (modifierBloodCost > 0) {
            payBlockAttemptCost(minion, "BLOOD:" + modifierBloodCost);
        }
        // Lock (101118): monster host burns 1 blood or life when attempting a block.
        applyLockMonsterAttemptBurn(game(), minion);
        // Sabbat Priest (101667) & Camarilla Exemplary (100284) [LSJ 19970707] [LSJ 19980225]:
        // Cumulative unconditional blood burn when any vampire attempts to block (even at 0 blood).
        int unconditionalBurnBlood = actor != null
                ? actor.optionalInteger(Attributes.BLOCK_ATTEMPT_BURN_BLOOD, 0)
                : 0;
        if (unconditionalBurnBlood > 0 && minion != null
                && CardRequirements.isVampire().test(game(), minion)) {
            int burnNow = Math.min(minion.optionalInteger(Attributes.BLOOD, 0), unconditionalBurnBlood);
            if (burnNow > 0) {
                StandardGameActions.payBlood(minion, burnNow);
            }
        }
        int libraryBurnCost = ActionModifier.blockAttemptLibraryBurnCost(game(), this, actor, minion);
        if (libraryBurnCost > 0 && minion != null) {
            PlayerView ctrl = game().getView(minion.controllerId(), PlayerView.class);
            List<CardView> lib = ctrl.library();
            int toBurn = Math.min(libraryBurnCost, lib.size());
            for (int i = 0; i < toBurn; i++) {
                lib.get(i).moveTo(Region.ASH_HEAP);
            }
            if (toBurn > 0) {
                ctrl.reconcile();
            }
        }
    }

    /**
     * Withdraws the currently declared blocking minion when the defending player
     * declines
     * to pay a newly introduced block-attempt cost, returning to
     * {@link ActionState#SELECT_BLOCKERS} with impulse on the defending player so
     * another
     * blocker can be chosen.
     */
    public void withdrawBlockForUnpaidCost() {
        UUID blockerControllerId = currentBlockingPlayerId().orElseGet(this::actingPlayerId);
        blockingMinion().ifPresent(b -> b.set(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false));
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, blockerControllerId);
        syncGameWindow();
    }

    /**
     * Declines blocking for the specified player, clearing any active block
     * attempt, finalizing that player's block decline, and advancing to the next
     * normal blocker, opening Tier-2 cross-table blocking, or entering
     * {@link ActionState#BLOCKS_DECLINED} (or {@link ActionState#RESOLVING}
     * if no active defending player remains).
     *
     * @param playerId the defending player declining blocks, must not be
     *                 null
     * @throws EngineInvalidArgumentException if not in an active step or caller
     *                                        cannot decline blocks or lacks impulse
     */
    public void declineBlocks(UUID playerId) {
        TraceContext context = TraceContext.of(this, "declineBlocks")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.SELECT_BLOCKERS || state() == ActionState.BLOCK_ATTEMPT,
                "Cannot decline blocks in state ${this.actionStep}");
        context.require(() -> canPlayerDeclineBlocks(playerId),
                "Player is not the current blocking player");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");

        blockingMinion().ifPresent(b -> b.set(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false));
        blockingMinionId().ifPresent(this::addAttemptedBlocker);
        set(Attributes.BLOCKING_MINION, (UUID) null);
        addDeclinedBlockPlayer(playerId);
        advanceAfterBlockDecline();
        context.leave();
    }

    /**
     * Declares the action blocked by the currently declared blocking minion,
     * allowed only when a blocking minion is declared and
     * {@code intercept() >= stealth()}.
     * Hands impulse to the blocking player one last time (with
     * {@code consecutivePasses = order.size() - 1})
     * so they may play final reactions before resolving as
     * {@link ActionOutcome#BLOCKED}, or
     * resolves immediately when only one player is in the impulse ring or the
     * blocking player is
     * the acting player.
     *
     * @param playerId the acting player UUID, must not be null
     * @throws EngineInvalidArgumentException if not in
     *                                        {@link ActionState#BLOCK_ATTEMPT},
     *                                        unblocked,
     *                                        not holding impulse, or
     *                                        {@code intercept() < stealth()}
     */
    public void declareBlocked(UUID playerId) {
        TraceContext context = TraceContext.of(this, "declareBlocked")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ActionState.BLOCK_ATTEMPT,
                "Cannot declare blocked outside BLOCK_ATTEMPT");
        context.require(() -> blockingMinionId().isPresent(),
                "Cannot declare blocked without a blocking minion");
        context.require(() -> playerId.equals(actingPlayerId()),
                "Only the acting player can declare the action blocked");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Acting player does not hold action impulse");
        context.require(() -> intercept() >= stealth(),
                "Cannot declare blocked when stealth exceeds intercept");

        UUID blockingPlayerId = blockingMinion()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .orElse(actingPlayerId());
        View actor = actingMinion();
        applyTerrifyingVisageIfBlocked(blockingPlayerId);
        applyHierophantIfBlocked();
        // Condemnation: Doomed [DAI] (100398) [ANK 20220116]: if attached minion is blocked,
        // its controller burns 1 pool before block resolution.
        if (!optionalBoolean("condemnationDoomedPaid", false)) {
            long doomedCount = actor.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                            && "100398".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                            && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                            att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                    .count();
            if (doomedCount > 0) {
                set("condemnationDoomedPaid", true);
                PlayerView actorCtrl = actingPlayer();
                if (!actorCtrl.isOusted()) {
                    StandardGameActions.payPool(game(), actorCtrl, (int) doomedCount);
                }
            }
        }
        // Dream World [PRE] (100587): +1 bleed lasts for remainder of turn or until a bleed action is blocked.
        if (actionKind() == ActionKind.BLEED) {
            game().views()
                    .filter(v -> v.isInPlay()
                            && "100587".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList()
                    .forEach(dw -> StandardGameActions.burnPermanentToAshHeap(game(), dw));
        }
        // Dónal O'Connor (200364): [RTR 19960530] burn 1 blood from blocking vampire immediately
        // when the block succeeds, before ACTION_BLOCKED reactions can spend that blood.
        if (!actor.isContested()
                && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200364".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                && !optionalBoolean("donalBlockBloodBurned", false)) {
            blockingMinion()
                    .filter(b -> b.isInPlay() && CardRequirements.isVampire().test(game(), b))
                    .ifPresent(b -> {
                        set("donalBlockBloodBurned", true);
                        if (b.optionalInteger(Attributes.BLOOD, 0) > 0) {
                            net.vekn.vtes.effects.standard.StandardGameActions.payBlood(b, 1);
                        }
                    });
        }
        // Millicent Smith, Puritan Vampire Hunter (101210): if the acting vampire is blocked,
        // burn both Millicent Smith and the acting vampire immediately before any reaction cards
        // or action modifiers (ACTION_BLOCKED) can be played.
        if (applyMillicentSmithIfBlocked(game(), this)) {
            set("millicentBurned", true);
            enterResolving(ActionOutcome.BLOCKED);
            context.leave();
            return;
        }
        // Powerbase: Zürich (101445): if blocked, burn the Edge immediately before ACTION_BLOCKED
        // reactions (e.g. Change of Target / Crypt's Sons).
        if (optionalBoolean(Attributes.POWERBASE_ZURICH_ACTION, false)
                && game().view().edgeHolderId().map(actingPlayerId()::equals).orElse(false)) {
            game().view().set(Attributes.EDGE_HOLDER, (UUID) null);
        }
        // Member of the Entourage (101197): burn Member of the Entourage if it blocks a vampire (before block resolution).
        View blockerBeforeBlock = blockingMinion().orElse(null);
        if (blockerBeforeBlock != null
                && blockerBeforeBlock.isInPlay()
                && !blockerBeforeBlock.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), blockerBeforeBlock)
                && "101197".equals(blockerBeforeBlock.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game(), actor)) {
            net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), blockerBeforeBlock);
            set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
            enterResolving(ActionOutcome.BLOCKED);
            context.leave();
            return;
        }
        // Rebel (101564): gain 1 blood before block resolution (before ACTION_BLOCKED window opens).
        blockingMinion().ifPresent(blockerView ->
                net.vekn.vtes.effects.standard.ArchetypeMasterActions.applyRebelBeforeBlock(
                        game(), this, blockerView));
        // Truth of Blood (102045) [ANK 20220116] [LSJ 20091125]: discard 2 random cards from
        // blocking minion's controller before block resolution (before ACTION_BLOCKED window opens),
        // delaying their replacement until after this action.
        applyTruthOfBloodBeforeBlock(game(), this, blockingPlayerId);
        // Unleash Hell's Fury (102076) [ANK 20210627] [LSJ 20100301] [ANK 20220116]:
        // immediately before ACTION_BLOCKED opens, inflict 1 unpreventable environmental
        // aggravated damage to acting minion, burn Unleash Hell's Fury, and skip combat —
        // while still opening ACTION_BLOCKED so Change of Target etc. can be played after.
        if (blockerBeforeBlock != null
                && blockerBeforeBlock.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false)) {
            blockerBeforeBlock.set(Attributes.UNLEASH_HELLS_FURY_BLOCKER, (String) null);
            net.vekn.vtes.effects.standard.MinionActionResolvers.inflictNonCombatDamage(
                    game(), blockerBeforeBlock, actor, 1, true);
            if (blockerBeforeBlock.isInPlay()) {
                StandardGameActions.burnPermanentToAshHeap(game(), blockerBeforeBlock);
            }
            set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
            game().view().appendCurrentActionLogDetail(
                    "Unleash Hell's Fury inflicted 1 unpreventable environmental aggravated damage and burned");
        }
        List<UUID> order = impulseOrder();
        if (order.size() <= 1 || blockingPlayerId.equals(actingPlayerId())) {
            enterResolving(ActionOutcome.BLOCKED);
        } else {
            set("blockerActionBlockedDone", true);
            set(Attributes.ACTION_STEP, ActionState.ACTION_BLOCKED);
            set(Attributes.CONSECUTIVE_PASSES, order.size() - 1);
            set(Attributes.IMPULSE_PLAYER, blockingPlayerId);
            syncGameWindow();
        }
        context.leave();
    }

    /**
     * Passes action impulse around all active players in {@link #impulseOrder()}.
     * Passing during Tier-2 cross-table block selection finalizes that player's
     * decline to block; once every active player in the impulse ring passes
     * consecutively, advances to the next blocker / Tier 2 /
     * {@link ActionState#BLOCKS_DECLINED}
     * from {@link ActionState#SELECT_BLOCKERS}, resolves as
     * {@link ActionOutcome#BLOCKED} vs. failed block attempt from
     * {@link ActionState#BLOCK_ATTEMPT}, or resolves as
     * {@link ActionOutcome#SUCCESSFUL} from {@link ActionState#BLOCKS_DECLINED}.
     *
     * @param playerId the player passing impulse, must not be null
     * @throws EngineInvalidArgumentException if not in an active step or caller
     *                                        does not hold impulse
     */
    public void passImpulse(UUID playerId) {
        TraceContext context = TraceContext.of(this, "passImpulse")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        ActionState current = state();
        context.require(() -> current == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                        || current == ActionState.MODIFY_ACTION
                        || current == ActionState.SELECT_BLOCKERS
                        || current == ActionState.BLOCK_ATTEMPT
                        || current == ActionState.ACTION_BLOCKED
                        || current == ActionState.BLOCKS_DECLINED
                        || current == ActionState.POST_BLOCK
                        || current == ActionState.POST_ACTION,
                "Cannot pass action impulse in state ${this.actionStep}");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold action impulse");
        if (current == ActionState.SELECT_BLOCKERS) {
            context.require(() -> !canPlayerDeclineBlocks(playerId),
                    "Blocking player cannot pass impulse in SELECT_BLOCKERS; must declare a block or decline blocks");
        }
        if (current == ActionState.BLOCK_ATTEMPT && blockingMinionId().isPresent()) {
            context.require(() -> !(Optional.of(playerId).equals(currentBlockingPlayerId())
                            && stealth() > intercept()
                            && !hasOtherPlayerBlockAttemptAction(playerId)),
                    "Blocking player cannot pass impulse when stealth exceeds intercept; must add intercept or cease/decline block");
            context.require(() -> !(playerId.equals(actingPlayerId())
                            && intercept() >= stealth()
                            && !hasOtherPlayerBlockAttemptAction(playerId)),
                    "Acting player cannot pass impulse when intercept meets or exceeds stealth; must add stealth or declare action blocked");
        }

        if (current == ActionState.POST_BLOCK) {
            if (!playerId.equals(actingPlayerId())) {
                View actor = actingMinion();
                PlayerView actPlayer = actingPlayer();
                if (actor != null
                        && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !actor.isContested()
                        && !actPlayer.isOusted()) {
                    enterPostBlockForActingPlayer();
                    boolean hasPlayableActorPostBlock = actPlayer.hand().stream()
                            .map(CardView::card)
                            .flatMap(card -> card.gameActionIds().stream()
                                    .map(id -> game().gameActionDefinitions().findById(id).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(def -> def.type() == GameActionType.MODIFIER)
                                    .filter(def -> game().actionEffectDefinitions().findById(def.id())
                                            .map(ActionEffectDefinition::isUsableAfterBlocking)
                                            .orElse(false))
                                    .filter(def -> def.isAssignable(game(), actor) && def.isUsable(game(), actor)))
                            .findFirst()
                            .isPresent();
                    if (hasPlayableActorPostBlock) {
                        context.leave();
                        return;
                    }
                }
            }
            set(Attributes.POST_BLOCK_DONE, true);
            enterResolving(ActionOutcome.BLOCKED);
            context.leave();
            return;
        }
        if (current == ActionState.POST_ACTION) {
            List<UUID> order = impulseOrder();
            int idx = order.indexOf(playerId);
            if (idx >= 0) {
                for (int i = idx + 1; i < order.size(); i++) {
                    UUID next = order.get(i);
                    if (hasPlayablePostActionReaction(next)) {
                        set(Attributes.IMPULSE_PLAYER, next);
                        syncGameWindow();
                        context.leave();
                        return;
                    }
                }
            }
            set(Attributes.POST_ACTION_DONE, true);
            enterResolving(outcome().orElse(ActionOutcome.SUCCESSFUL));
            context.leave();
            return;
        }

        List<UUID> order = impulseOrder();
        if (current == ActionState.AS_THE_ACTION_IS_ANNOUNCED) {
            int actingIdx = order.indexOf(actingPlayerId());
            int curIdx = order.indexOf(playerId);
            if (order.size() > 1 && actingIdx >= 0 && curIdx >= 0) {
                for (int offset = 1; offset < order.size(); offset++) {
                    int candidateIdx = (curIdx + offset) % order.size();
                    if (candidateIdx == actingIdx) {
                        break;
                    }
                    UUID candidate = order.get(candidateIdx);
                    if (hasPlayableAnnouncementReaction(candidate)) {
                        set(Attributes.IMPULSE_PLAYER, candidate);
                        syncGameWindow();
                        context.leave();
                        return;
                    }
                }
            }
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            if (order.size() <= 1) {
                currentBlockingPlayerId().ifPresent(this::addDeclinedBlockPlayer);
                advanceAfterBlockDecline();
            } else {
                int idx = order.indexOf(actingPlayerId());
                UUID next = order.get(idx < 0 ? 0 : (idx + 1) % order.size());
                set(Attributes.CONSECUTIVE_PASSES, 1);
                set(Attributes.IMPULSE_PLAYER, next);
                syncGameWindow();
            }
            context.leave();
            return;
        }
        if (current == ActionState.MODIFY_ACTION) {
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            if (order.size() <= 1) {
                currentBlockingPlayerId().ifPresent(this::addDeclinedBlockPlayer);
                advanceAfterBlockDecline();
            } else {
                int idx = order.indexOf(playerId);
                UUID next = order.get(idx < 0 ? 0 : (idx + 1) % order.size());
                set(Attributes.CONSECUTIVE_PASSES, 1);
                set(Attributes.IMPULSE_PLAYER, next);
                syncGameWindow();
            }
            context.leave();
            return;
        }
        int passes = consecutivePasses() + 1;
        set(Attributes.CONSECUTIVE_PASSES, passes);
        if (passes < order.size()) {
            int idx = order.indexOf(playerId);
            UUID next = order.isEmpty() ? actingPlayerId() : order.get(idx < 0 ? 0 : (idx + 1) % order.size());
            set(Attributes.IMPULSE_PLAYER, next);
            syncGameWindow();
            context.leave();
            return;
        }

        if (current == ActionState.SELECT_BLOCKERS) {
            currentBlockingPlayerId().ifPresent(this::addDeclinedBlockPlayer);
            advanceAfterBlockDecline();
            context.leave();
            return;
        }

        if (current == ActionState.BLOCKS_DECLINED) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            if (optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
                enterResolving(ActionOutcome.FAILED);
            } else {
                enterResolving(ActionOutcome.SUCCESSFUL);
            }
            context.leave();
            return;
        }

        if (current == ActionState.ACTION_BLOCKED) {
            UUID blockerId = blockingMinionId().orElse(null);
            UUID blockerPlayerId = currentBlockingPlayerId().orElse(actingPlayerId());
            game().view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_succeeded",
                    "Block succeeded",
                    "intercept " + intercept() + " vs stealth " + stealth());
            enterResolving(ActionOutcome.BLOCKED);
            context.leave();
            return;
        }

        // BLOCK_ATTEMPT with full-table passes
        if (intercept() >= stealth()) {
            UUID blockerId = blockingMinionId().orElse(null);
            UUID blockerPlayerId = currentBlockingPlayerId().orElse(actingPlayerId());
            applyTerrifyingVisageIfBlocked(blockerPlayerId);
            applyHierophantIfBlocked();
            game().view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_succeeded",
                    "Block succeeded",
                    "intercept " + intercept() + " vs stealth " + stealth());
            enterResolving(ActionOutcome.BLOCKED);
        } else {
            UUID blockerId = blockingMinionId().orElse(null);
            UUID blockerPlayerId = currentBlockingPlayerId().orElse(actingPlayerId());
            game().view().recordActionStatusLog(
                    blockerPlayerId,
                    blockerId,
                    "block_failed",
                    "Block failed",
                    "intercept " + intercept() + " vs stealth " + stealth());
            returnFromFailedBlock(blockerId);
        }
        context.leave();
    }

    /**
     * Hook invoked immediately after an {@link ActionEffectView} attaches to this
     * action: resets consecutive passes, invokes
     * {@link ActionEffectDefinition#onAttach}, triggers
     * required block declarations if applicable (updating
     * {@link Attributes#BLOCK_ATTEMPT} before
     * entering {@link ActionState#BLOCK_ATTEMPT}), and enforces block restrictions.
     *
     * @param effectView the newly attached effect view, must not be null
     */
    public void onEffectAttached(ActionEffectView effectView) {
        TraceContext context = TraceContext.of(this, "onEffectAttached")
                .argument("effectView", effectView)
                .requireNonNull(effectView, "ActionEffectView is null")
                .enter();
        set(Attributes.CONSECUTIVE_PASSES, 0);
        ActionEffectDefinition def = effectView.definition();
        def.onAttach(game(), this, effectView);
        if (effectView.effectKind() == GameActionType.MODIFIER) {
            effectView.optionalId(Attributes.SOURCE_CARD)
                    .flatMap(id -> findView(game(), id))
                    .ifPresent(card -> net.vekn.vtes.effects.standard.StandardGameActions
                            .recordActionDisciplines(this, card));
        } else if (effectView.effectKind() == GameActionType.REACTION
                && effectView.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> findView(game(), id))
                .map(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return r != Region.IN_PLAY && r != Region.READY && r != Region.TORPOR;
                })
                .orElse(false)) {
            attachedEffects().stream()
                    .filter(eff -> "102263_2".equals(eff.definition().id())
                            && !eff.optionalBoolean(Attributes.NEXT_REACTION_COST_CONSUMED, false))
                    .findFirst()
                    .ifPresent(eff -> eff.set(Attributes.NEXT_REACTION_COST_CONSUMED, true));
        }
        if (def.requiresBlockDeclaration() && blockingMinionId().isEmpty()) {
            View declared = effectView.optionalId(Attributes.COTERIE_PARTNER_MINION).isPresent()
                    ? effectView.subject().orElse(null)
                    : effectView.optionalId(Attributes.TARGET_MINION)
                    .flatMap(id -> findView(game(), id))
                    .or(effectView::subject)
                    .orElse(null);
            if (declared != null) {
                declareBlockFromReaction(declared, effectView);
            }
        }
        if (state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && effectView.effectKind() == GameActionType.MODIFIER
                && !def.isAsActionIsAnnounced()) {
            set(Attributes.ACTION_STEP, ActionState.MODIFY_ACTION);
        } else if (state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && effectView.effectKind() == GameActionType.REACTION
                && def.isAsActionIsAnnounced()) {
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        }
        if (state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state() == ActionState.MODIFY_ACTION
                || state() == ActionState.SELECT_BLOCKERS
                || state() == ActionState.BLOCK_ATTEMPT
                || state() == ActionState.BLOCKS_DECLINED) {
            enforceBlockRestrictions();
            syncGameWindow();
        } else if (state() == ActionState.ACTION_BLOCKED) {
            syncGameWindow();
        } else if (state() == ActionState.REFERENDUM) {
            game().view().currentReferendum().ifPresent(ref -> ref.onEffectAttached(effectView));
        }
        context.leave();
    }

    /**
     * Appends automatic gameplay delta summaries (stealth, intercept, bleed, hunt, votes,
     * block declarations, redirections, and action cancellations) to {@code actionView}'s
     * {@link ActionLogView} entry after attaching {@code effectView}.
     *
     * @param actionView         the committed modifier or reaction game action view
     * @param effectView         the newly attached action effect view
     * @param stealthBefore      effective action stealth prior to attachment
     * @param interceptBefore    effective action intercept prior to attachment
     * @param bleedBefore        effective bleed amount prior to attachment
     * @param huntBefore         effective hunt amount prior to attachment
     * @param votesBefore        action-level bonus votes prior to attachment
     * @param hadBlockerBefore   whether a blocking minion was already declared prior to attachment
     * @param targetPlayerBefore target player UUID prior to attachment, or {@code null}
     * @param subjectVotesBefore subject minion bonus votes prior to attachment
     */
    public void recordEffectLogDeltas(
            GameActionView actionView,
            ActionEffectView effectView,
            int stealthBefore,
            int interceptBefore,
            int bleedBefore,
            int huntBefore,
            int votesBefore,
            boolean hadBlockerBefore,
            UUID targetPlayerBefore,
            int subjectVotesBefore) {
        Objects.requireNonNull(actionView, "actionView is null");
        Objects.requireNonNull(effectView, "effectView is null");
        UUID logId = actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null);
        if (logId == null) {
            return;
        }
        List<String> deltas = new ArrayList<>();

        int stealthDelta = stealth() - stealthBefore;
        if (stealthDelta != 0) {
            deltas.add(formatSigned(stealthDelta) + " stealth");
        }

        int interceptDelta;
        boolean startedBlock = !hadBlockerBefore && blockingMinionId().isPresent();
        if (hadBlockerBefore) {
            interceptDelta = intercept() - interceptBefore;
        } else {
            interceptDelta = computeEffectAttributeDelta(effectView, Attributes.INTERCEPT);
        }
        if (interceptDelta != 0) {
            deltas.add(formatSigned(interceptDelta) + " intercept");
        }
        if (startedBlock) {
            deltas.add("declares block (intercept " + intercept() + " vs stealth " + stealth() + ")");
        }

        int bleedDelta = bleedAmount() - bleedBefore;
        if (bleedDelta != 0) {
            deltas.add(formatSigned(bleedDelta) + " bleed");
        }

        int huntDelta = huntAmount() - huntBefore;
        if (huntDelta != 0) {
            deltas.add(formatSigned(huntDelta) + " hunt");
        }

        int subjectVotesAfter = actionView.subject()
                .map(s -> s.integerValue(Attributes.VOTES, 0).value())
                .orElse(subjectVotesBefore);
        int votesDelta = (integerValue(Attributes.VOTES, 0).value() - votesBefore)
                + (subjectVotesAfter - subjectVotesBefore);
        if (votesDelta != 0) {
            deltas.add(formatSigned(votesDelta) + " votes");
        }

        UUID targetPlayerAfter = targetPlayerId().orElse(null);
        if (targetPlayerAfter != null && !targetPlayerAfter.equals(targetPlayerBefore)) {
            String targetName = findView(game(), targetPlayerAfter)
                    .flatMap(v -> v.optionalString(Attributes.PLAYER_NAME))
                    .orElse("Player");
            deltas.add("redirected to " + targetName);
        }

        if (outcome().filter(o -> o == ActionOutcome.FAILED).isPresent()) {
            deltas.add("action ended");
        }

        if (!deltas.isEmpty()) {
            game().view().appendActionLogDetail(logId, String.join(" · ", deltas));
        }
    }

    private int computeEffectAttributeDelta(ActionEffectView effectView, String attribute) {
        Value<String> val = Value.of("0");
        for (AttributeEffect ae : effectView.definition().attributeEffects()) {
            if (attribute.equals(ae.attribute()) && ae.test(effectView, this)) {
                val = ae.alter(this, val);
            }
        }
        return Conversions.optionalInteger(val.value()).orElse(0);
    }

    private static String formatSigned(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    /**
     * Marks an active action as failed without being blocked
     * ({@link ActionOutcome#FAILED}) if it
     * has not yet entered resolution.
     */
    public void fail() {
        ActionState current = state();
        if (current == ActionState.DECLARED
                || current == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || current == ActionState.MODIFY_ACTION
                || current == ActionState.SELECT_BLOCKERS
                || current == ActionState.BLOCK_ATTEMPT
                || current == ActionState.ACTION_BLOCKED
                || current == ActionState.BLOCKS_DECLINED) {
            enterResolving(ActionOutcome.FAILED);
        }
    }

    /**
     * Cancels this action due to Change of Target when a minion attempts to block:
     * clears the
     * blocking minion so it does not lock, unlocks the acting minion, prohibits the
     * acting minion
     * from repeating this action this turn, and ends the action unsuccessfully.
     */
    public void cancelByChangeOfTarget() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        View actor = actingMinion();
        actor.set(Attributes.LOCKED, false);
        String actionKey = optionalString(Attributes.CARD_ID).orElseGet(() -> definition().id());
        String existing = actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        String updated = existing.isBlank() ? actionKey : existing + "," + actionKey;
        actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, updated);
        fail();
    }

    /**
     * Cancels the current block and resulting combat due to {@code Clan Loyalty} ({@code 100354}):
     * does not lock the blocking vampire, forbids vampires of {@code clan} from blocking the acting
     * vampire for the remainder of the turn, and resumes the action in
     * {@link ActionState#SELECT_BLOCKERS}.
     *
     * @param clan the shared clan name, must not be null or blank
     */
    public void cancelBlockForClanLoyalty(String clan) {
        Objects.requireNonNull(clan, "clan is null");
        UUID prevBlockerId = blockingMinionId().orElse(null);
        View actor = actingMinion();
        String existing = actor.optionalString(Attributes.CLAN_LOYALTY_FORBIDDEN_CLANS).orElse("");
        boolean already = false;
        for (String token : existing.split(",")) {
            if (clan.equalsIgnoreCase(token.trim())) {
                already = true;
                break;
            }
        }
        if (!already) {
            actor.set(Attributes.CLAN_LOYALTY_FORBIDDEN_CLANS,
                    existing.isBlank() ? clan : existing + "," + clan);
        }
        set(Attributes.ACTION_OUTCOME, (String) null);
        set("actionBlockedWindowDone", (String) null);
        returnFromFailedBlock(prevBlockerId, false);
    }

    /**
     * Records a card entity UUID played by the acting minion during this action
     * (for {@code The Art of Memory} {@code 100097}).
     *
     * @param cardEntityId card entity UUID, ignored if {@code null}
     */
    public void recordCardPlayedByActor(UUID cardEntityId) {
        if (cardEntityId == null) {
            return;
        }
        List<UUID> current = new ArrayList<>(cardsPlayedByActor());
        if (!current.contains(cardEntityId)) {
            current.add(cardEntityId);
            setUuidCsv(Attributes.PLAYED_BY_ACTOR_CARDS, current);
        }
    }

    /**
     * Returns all card entity UUIDs played by the acting minion during this action.
     *
     * @return unmodifiable list of card entity UUIDs
     */
    public List<UUID> cardsPlayedByActor() {
        return parseUuidCsv(optionalString(Attributes.PLAYED_BY_ACTOR_CARDS).orElse(null));
    }

    /**
     * Forbids any further action modifier cards from being played on this action
     * ({@code Approximation of Loyalty [PRE]} {@code 100078}).
     */
    public void forbidFurtherActionModifiers() {
        set(Attributes.NO_MORE_ACTION_MODIFIERS, true);
    }

    /**
     * Returns {@code true} if further action modifiers are forbidden on this action.
     *
     * @return {@code true} when {@link Attributes#NO_MORE_ACTION_MODIFIERS} is set
     */
    public boolean areActionModifiersForbidden() {
        return optionalBoolean(Attributes.NO_MORE_ACTION_MODIFIERS, false);
    }

    /**
     * Records that {@code playerId} gained at least one victory point during this action
     * ({@code Edge of the World} {@code 100613}).
     *
     * @param playerId Methuselah UUID, ignored if {@code null}
     */
    public void recordVpGained(UUID playerId) {
        if (playerId == null) {
            return;
        }
        List<UUID> current = new ArrayList<>(parseUuidCsv(
                optionalString(Attributes.VP_GAINED_PLAYERS_THIS_ACTION).orElse(null)));
        if (!current.contains(playerId)) {
            current.add(playerId);
            setUuidCsv(Attributes.VP_GAINED_PLAYERS_THIS_ACTION, current);
        }
    }

    /**
     * Tests whether {@code playerId} gained a victory point during this action.
     *
     * @param playerId Methuselah UUID
     * @return {@code true} if recorded
     */
    public boolean hasPlayerGainedVp(UUID playerId) {
        return playerId != null
                && parseUuidCsv(optionalString(Attributes.VP_GAINED_PLAYERS_THIS_ACTION).orElse(null))
                .contains(playerId);
    }

    /**
     * Updates this action cleanly when {@code oustedPlayerId} is ousted mid-action:
     * fails the action if the acting player or directed target player was ousted;
     * otherwise advances past an ousted blocking/cross-table/impulse player or
     * resolves {@link ActionOutcome#SUCCESSFUL} when no active opponent remains.
     *
     * @param oustedPlayerId the UUID of the player who was just ousted, must not be
     *                       null
     */
    public void handlePlayerOusted(UUID oustedPlayerId) {
        Objects.requireNonNull(oustedPlayerId, "OustedPlayerId is null");
        ActionState current = state();
        if (current != ActionState.DECLARED
                && current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED) {
            return;
        }
        if (oustedPlayerId.equals(actingPlayerId())
                || (isDirected() && targetPlayerIds().isEmpty()
                && Optional.of(oustedPlayerId).equals(effectiveTargetPlayerId()))) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        if (Optional.of(oustedPlayerId).equals(currentBlockingPlayerId())) {
            set(Attributes.BLOCKING_MINION, (UUID) null);
            if (current == ActionState.BLOCKS_DECLINED) {
                set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
                if (!hasAnyActiveOpponent()) {
                    enterResolving(ActionOutcome.SUCCESSFUL);
                } else if (Optional.of(oustedPlayerId).equals(impulsePlayerId())) {
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    set(Attributes.IMPULSE_PLAYER, actingPlayerId());
                    syncGameWindow();
                }
            } else {
                advanceAfterBlockDecline();
            }
            return;
        }
        if (!hasAnyActiveOpponent()) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            set(Attributes.BLOCKING_MINION, (UUID) null);
            enterResolving(ActionOutcome.SUCCESSFUL);
            return;
        }
        if (isCrossTableBlockWindowOpen() && !hasRemainingCrossTableBlockers()) {
            advanceAfterBlockDecline();
            return;
        }
        if (Optional.of(oustedPlayerId).equals(impulsePlayerId())) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
        }
    }

    /**
     * Validates active participants of this ongoing action during asynchronous
     * state
     * checks: transitions to {@link ActionOutcome#FAILED} if the acting minion left
     * {@link Region#READY}, a directed target player was ousted, or a targeted
     * minion
     * or card moved to {@link Region#ASH_HEAP} or {@link Region#REMOVED} (leaving
     * {@link Region#TORPOR} and {@link Region#UNCONTROLLED} valid), and enforces
     * block
     * restrictions so any invalid or burned blocking minion ceases blocking back to
     * {@link ActionState#SELECT_BLOCKERS}.
     */
    public void validateActiveParticipants() {
        ActionState current = state();
        if (current != ActionState.DECLARED
                && current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED) {
            return;
        }
        View actor = actingMinion();
        Region requiredRegion = definition().requiredActorRegion();
        if (actor.optionalEnum(Attributes.REGION, Region.class, null) != requiredRegion) {
            // [ANK 20220218]: If a torpor-only action's acting vampire leaves torpor before
            // resolution (e.g. Warsaw Station), the action fizzles (successful with no effect).
            if (requiredRegion == Region.TORPOR) {
                enterResolving(ActionOutcome.SUCCESSFUL);
            } else {
                enterResolving(ActionOutcome.FAILED);
            }
            return;
        }
        if (isDirected() && targetPlayerIds().isEmpty() && effectiveTargetPlayerId()
                .map(id -> findPlayerView(game(), id).map(PlayerView::isOusted).orElse(true))
                .orElse(false)) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        if (isInvalidTargetEntity(targetMinionId(), targetMinion(), false)
                || isInvalidTargetEntity(targetCardId(), targetCard(), definition().allowsAshHeapTarget())) {
            enterResolving(ActionOutcome.FAILED);
            return;
        }
        enforceBlockRestrictions();
    }

    private static boolean isInvalidTargetEntity(
            Optional<UUID> idOpt, Optional<View> viewOpt, boolean allowAshHeap) {
        if (idOpt.isEmpty()) {
            return false;
        }
        Region targetRegion = viewOpt
                .map(v -> v.optionalEnum(Attributes.REGION, Region.class, null))
                .orElse(null);
        return viewOpt.isEmpty()
                || targetRegion == null
                || (!allowAshHeap && targetRegion == Region.ASH_HEAP)
                || targetRegion == Region.REMOVED;
    }

    /**
     * Transitions this action into {@link ActionState#RESOLVING} with the specified
     * outcome, or starts the referendum pipeline first when an unblocked
     * {@link ActionKind#POLITICAL} action succeeds.
     *
     * @param outcome the final action outcome, must not be null
     */
    /**
     * Fails the ongoing action immediately (e.g., via an external retainer/card
     * effect),
     * transitioning to {@link ActionOutcome#FAILED}.
     */
    public void failAction() {
        enterResolving(ActionOutcome.FAILED);
    }

    /**
     * Resumes a political action suspended for a {@code Yawp Court} ({@code 102199}) combat:
     * conducts the referendum if the acting vampire is still ready, otherwise ends the action
     * without conducting a referendum.
     *
     * @param actingStillReady {@code true} if the acting vampire is still ready and uncontested
     */
    public void resumeAfterYawpCourt(boolean actingStillReady) {
        set(Attributes.YAWP_COURT_IN_COMBAT, (String) null);
        if (actingStillReady) {
            enterResolving(ActionOutcome.SUCCESSFUL);
        } else {
            finishReferendum(ActionOutcome.FAILED);
        }
    }

    /**
     * Fails this ongoing action immediately via a card effect (e.g., {@code Yoruba Shrine}),
     * entering resolution with {@link ActionOutcome#FAILED}.
     */
    public void failFromEffect() {
        set("failedByEffect", true);
        enterResolving(ActionOutcome.FAILED);
    }

    /**
     * Fails this ongoing action via an intercept-combat effect (e.g., {@code Ensconced} {@code 100648})
     * and immediately starts non-block combat between the acting minion and {@code opponentMinionId},
     * keeping this {@link ActionView} alive through combat ({@code [LSJ 20070217]},
     * {@code [LSJ 20070219]}), preventing continuation from un-failing the action
     * ({@code [LSJ 20070214-2]}), and opening {@code POST_ACTION} after combat ({@code [ANK 20221205]}).
     *
     * @param opponentMinionId UUID of the minion entering combat with the acting minion
     */
    public void failAndEnterCombat(UUID opponentMinionId) {
        set("failedByEffect", true);
        set(Attributes.ENSCONCED_FAILED_COMBAT, true);
        set(Attributes.ACTION_OUTCOME, ActionOutcome.FAILED);
        UUID actorId = actingMinionId();
        if (opponentMinionId != null
                && game().hasView(opponentMinionId)
                && game().hasView(actorId)
                && game().getView(opponentMinionId).optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && game().getView(actorId).optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
            CombatView.createFromAction(game(), this, actorId, opponentMinionId, false);
        } else {
            enterResolving(ActionOutcome.FAILED);
        }
    }

    /**
     * Ends this ongoing action unsuccessfully immediately with no further action modifiers,
     * reactions, combat, or post-action window ({@code [RTR 20180719]}), while still applying
     * Non-Repeatable Action (NRA) rules ({@code [ANK 20211015]} — e.g., {@code Bind the Night-Walker}).
     */
    public void endImmediatelyWithNra() {
        set("failedByEffect", true);
        set(Attributes.POST_ACTION_DONE, true);
        set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
        enterResolving(ActionOutcome.FAILED);
    }

    /**
     * Ends this ongoing action unsuccessfully immediately with no further action modifiers,
     * reactions, combat, or post-action window ({@code [RTR 20180719] [ANK 20200207]} — e.g.,
     * {@code Make an Example}, {@code Mirror Walk [THA]}, {@code Mirror's Visage [chi]},
     * {@code Promise of 1528}, {@code Red Herring}).
     */
    public void endImmediatelyUnsuccessfully() {
        set("failedByEffect", true);
        set("canceledBeforeResolution", true);
        ActionState current = state();
        if (current == ActionState.ACTION_BLOCKED || current == ActionState.RESOLVING) {
            set(Attributes.ENDED_BEFORE_COMBAT, true);
        }
        set(Attributes.POST_ACTION_DONE, true);
        set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
        enterResolving(ActionOutcome.FAILED);
    }

    /**
     * Continues a blocked action as if it were unblocked (e.g., {@code Peacemaker} {@code 101381}),
     * returning to {@link ActionState#SELECT_BLOCKERS} without firing {@code blockFailed} triggers
     * and recording the previous blocker in {@code ATTEMPTED_BLOCKERS} so it cannot re-block.
     */
    public void continueAsIfUnblocked() {
        UUID blockerId = blockingMinionId().orElse(null);
        set("actionBlockedWindowDone", (String) null);
        set("blockerActionBlockedDone", (String) null);
        resumeSelectBlockersAfterCombat(blockerId);
    }

    /**
     * Resolves a blocked action immediately as {@link ActionOutcome#SUCCESSFUL} with no combat
     * and without locking the blocking minion (e.g., {@code Set's Call} {@code 101730}).
     */
    public void succeedWithoutCombat() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        set(Attributes.ACTION_OUTCOME, (String) null);
        set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
        enterResolving(ActionOutcome.SUCCESSFUL);
    }

    /**
     * Resumes a successful political action after its pre-referendum cost payment window
     * completes ({@code [LSJ 20080201]}).
     */
    public void resumeAfterPoliticalActionCostPayment() {
        set("resumeEnterResolvingAfterPayCost", (String) null);
        if (optionalBoolean(Attributes.COST_FIZZLED, false)) {
            finishReferendum(ActionOutcome.SUCCESSFUL);
        } else {
            enterResolving(ActionOutcome.SUCCESSFUL);
        }
    }

    void enterResolving(ActionOutcome outcome) {
        Objects.requireNonNull(outcome, "ActionOutcome is null");
        if (outcome == ActionOutcome.BLOCKED) {
            blockingMinionId().ifPresent(this::recordBlockedMinion);
            optionalId(Attributes.COTERIE_PARTNER_MINION).ifPresent(this::recordBlockedMinion);
        }
        if (outcome == ActionOutcome.BLOCKED || outcome == ActionOutcome.FAILED) {
            dispatchImmediateTriggers(game(), TriggerContext.actionResolved(id(), outcome));
        }
        if (outcome == ActionOutcome.SUCCESSFUL
                && actionKind() == ActionKind.POLITICAL
                && state() != ActionState.REFERENDUM
                && !optionalBoolean(Attributes.POST_ACTION_DONE, false)) {
            // [LSJ 20080201]: Pay political action costs when the action succeeds, BEFORE
            // Yawp Court locks and before the referendum begins.
            if (!optionalBoolean(Attributes.COST_PAID, false)
                    && !optionalBoolean(Attributes.COST_FIZZLED, false)) {
                net.vekn.vtes.effects.CardCostCalculator.PaymentStatus status =
                        net.vekn.vtes.effects.CardCostCalculator.openOrAutoPayForAction(game(), this);
                if (status == net.vekn.vtes.effects.CardCostCalculator.PaymentStatus.AWAITING_PAYMENT) {
                    set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
                    set("resumeEnterResolvingAfterPayCost", true);
                    return;
                }
                if (status == net.vekn.vtes.effects.CardCostCalculator.PaymentStatus.FIZZLED) {
                    finishReferendum(ActionOutcome.SUCCESSFUL);
                    return;
                }
            }
            if (optionalBoolean(Attributes.COST_FIZZLED, false)) {
                finishReferendum(ActionOutcome.SUCCESSFUL);
                return;
            }
            if (!optionalBoolean(Attributes.YAWP_COURT_CHECKED, false)
                    && net.vekn.vtes.effects.standard.StandardGameActions.openYawpCourtIfApplicable(game(), this)) {
                return;
            }
            startReferendum();
            return;
        }
        finishReferendum(outcome);
    }

    /**
     * Returns whether {@code minion} is prohibited by {@code Blind Spot} ({@code 100188}) from
     * blocking or playing reaction cards against {@code actingVampireId} this turn.
     *
     * @param minion          the affected prey minion view
     * @param actingVampireId the currently acting vampire entity UUID
     * @return {@code true} if Blind Spot forbids blocking / reactions against that actor
     */
    public static boolean isBlindSpotForbiddenAgainst(View minion, UUID actingVampireId) {
        if (minion == null || actingVampireId == null) {
            return false;
        }
        String raw = minion.optionalString(Attributes.BLIND_SPOT_VAMPIRES).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String needle = actingVampireId.toString();
        for (String token : raw.split(",")) {
            if (needle.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns whether {@code minion} is currently prohibited by {@code Blind Spot} ({@code 100188})
     * from playing reaction cards against the active action's acting vampire.
     *
     * @param game   the active game
     * @param minion the candidate reacting minion
     * @return {@code true} if Blind Spot forbids reaction cards right now
     */
    public static boolean isBlindSpotForbiddenAgainstCurrentActor(Game game, View minion) {
        if (game == null || minion == null) {
            return false;
        }
        return game.view().currentAction()
                .map(ActionView::actingMinionId)
                .map(actorId -> isBlindSpotForbiddenAgainst(minion, actorId))
                .orElse(false);
    }

    /**
     * Fails the active block attempt if {@code minionId} is the current blocking minion and has
     * become locked without being woken during this action (e.g., {@code The Louvre, Paris}
     * {@code 101127} per {@code [LSJ 20010702]} / {@code [RTR 19941006]}).
     *
     * @param minionId locked minion UUID
     */
    public void failCurrentBlockIfLocked(UUID minionId) {
        if (minionId == null || state() != ActionState.BLOCK_ATTEMPT) {
            return;
        }
        if (blockingMinionId().filter(minionId::equals).isEmpty()) {
            return;
        }
        boolean wokenForAction = attachedEffects().stream().anyMatch(e -> e.definition().wakesSubject()
                && e.subjectId().map(minionId::equals).orElse(false));
        if (!wokenForAction) {
            returnFromFailedBlock(minionId);
        }
    }

    /**
     * Fails the active block attempt if {@code minionId} is the current blocking minion and has
     * left play (e.g., {@code Harzomatuili} {@code 100890} burning its last life for +1 intercept).
     *
     * @param minionId minion UUID that just left play
     */
    public void failBlockIfBlockerLeftPlay(UUID minionId) {
        if (minionId == null || state() != ActionState.BLOCK_ATTEMPT) {
            return;
        }
        if (blockingMinionId().filter(minionId::equals).isPresent()) {
            returnFromFailedBlock(minionId);
        }
    }

    /**
     * Adds an action-scoped strength delta for {@code minionId} persisted on this {@link ActionView}
     * so it survives even if the granting permanent burns on its last counter
     * (e.g., {@code In Memory of the Two Lands} {@code 100967}).
     *
     * @param minionId beneficiary minion UUID
     * @param delta    strength delta to add
     */
    public void addActionStrengthBonus(UUID minionId, int delta) {
        if (minionId == null || delta == 0) {
            return;
        }
        Map<String, Integer> map = parseUuidIntMap(optionalString(Attributes.ACTION_STRENGTH_BONUSES).orElse(""));
        String key = minionId.toString();
        map.put(key, map.getOrDefault(key, 0) + delta);
        String encoded = map.entrySet().stream()
                .filter(e -> e.getValue() != 0)
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.ACTION_STRENGTH_BONUSES, encoded.isEmpty() ? null : encoded);
    }

    /**
     * Returns the accumulated action-scoped strength bonus on this {@link ActionView} for
     * {@code minionId}.
     *
     * @param minionId minion UUID
     * @return action-scoped strength bonus (0 if none)
     */
    public int actionStrengthBonus(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        return parseUuidIntMap(optionalString(Attributes.ACTION_STRENGTH_BONUSES).orElse(""))
                .getOrDefault(minionId.toString(), 0);
    }

    /**
     * Applies {@code Terrifying Visage} ({@code 102343}) immediately when the acting vampire is
     * blocked ({@code [ANK 20220116]}), firing idempotently across both {@code declareBlocked}
     * and full-pass {@code BLOCK_ATTEMPT -> BLOCKED} resolution.
     *
     * @param blockingPlayerId UUID of the blocking minion's controller
     */
    private void applyTerrifyingVisageIfBlocked(UUID blockingPlayerId) {
        if (optionalBoolean("terrifyingVisageApplied", false) || blockingPlayerId == null) {
            return;
        }
        View actor = actingMinion();
        boolean hasTerrifyingVisage = actor.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "102343".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (hasTerrifyingVisage) {
            set("terrifyingVisageApplied", true);
            findPlayerView(game(), blockingPlayerId)
                    .filter(bp -> !bp.isOusted())
                    .ifPresent(bp -> {
                        net.vekn.vtes.effects.standard.StandardGameActions.payPool(game(), bp, 1);
                        game().view().recordActionStatusLog(
                                blockingPlayerId,
                                actor.id(),
                                "102343:blocked",
                                "Terrifying Visage",
                                "blocking Methuselah burned 1 pool");
                    });
        }
    }

    private void applyHierophantIfBlocked() {
        if (optionalBoolean("hierophantBlockedApplied", false)) {
            return;
        }
        View actor = actingMinion();
        View blocker = blockingMinion().orElse(null);
        if (actor == null || blocker == null || !CardRequirements.isVampire().test(game(), blocker)) {
            return;
        }
        long hierophantCount = actor.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "100923".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        if (hierophantCount > 0) {
            set("hierophantBlockedApplied", true);
            int burn = (int) Math.min(blocker.optionalInteger(Attributes.BLOOD, 0), hierophantCount);
            if (burn > 0) {
                StandardGameActions.payBlood(blocker, burn);
                game().view().recordActionStatusLog(
                        blocker.controllerId(),
                        blocker.id(),
                        "100923:blocked",
                        "Hierophant",
                        "blocking vampire burned " + burn + " blood");
            }
        }
    }

    /**
     * Resets {@link Attributes#CONSECUTIVE_PASSES} to {@code 0} when this action is currently in
     * {@link ActionState#BLOCK_ATTEMPT} so a player-level {@code .use()} stealth or intercept
     * change reopens impulse around the table.
     */
    public void resetBlockAttemptPasses() {
        if (state() == ActionState.BLOCK_ATTEMPT) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
        }
    }

    private static Map<String, Integer> parseUuidIntMap(String raw) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            int eq = entry.indexOf('=');
            if (eq > 0 && eq < entry.length() - 1) {
                try {
                    result.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                } catch (NumberFormatException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return result;
    }

    /**
     * Applies {@code Millicent Smith, Puritan Vampire Hunter} ({@code 101210}) immediately when a
     * vampire controlled by Millicent's controller is blocked: burns Millicent and the acting
     * vampire before any {@code ACTION_BLOCKED} card/effect can be used, ending without combat.
     *
     * @param game   active game
     * @param action blocked action view
     * @return {@code true} if Millicent Smith burned the acting vampire
     */
    public static boolean applyMillicentSmithIfBlocked(Game game, ActionView action) {
        if (game == null || action == null) {
            return false;
        }
        View acting = findView(game, action.actingMinionId()).orElse(null);
        if (acting == null || !acting.isInPlay() || acting.isAnyContested()
                || !CardRequirements.isVampire().test(game, acting)) {
            return false;
        }
        UUID actorCtrlId = acting.controllerId();
        View millicent = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "101210".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
        if (millicent == null) {
            return false;
        }
        StandardGameActions.burnPermanentToAshHeap(game, millicent);
        game.queue().pushFirst(net.vekn.vtes.events.Events.changeMinionRegion(
                acting.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        return true;
    }

    /**
     * Applies {@code Aching Beauty} ({@code 100018}) pool burn immediately when a Toreador with
     * {@code Aching Beauty} is blocked, before block resolution and before {@code ACTION_BLOCKED}
     * effects ({@code [ANK 20220116]}, {@code [LSJ 19980225]}).
     *
     * @param game    active game
     * @param action  blocked action view
     * @param blocker blocking minion view
     */
    public static void applyAchingBeautyIfBlocked(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null) {
            return;
        }
        View acting = findView(game, action.actingMinionId()).orElse(null);
        if (acting == null || !CardRequirements.vampireOfClan(Clan.TOREADOR).test(game, acting)) {
            return;
        }
        long copies = acting.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "100018".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        if (copies > 0) {
            PlayerView blockerCtrl = game.view().player(blocker.controllerId());
            if (blockerCtrl != null && !blockerCtrl.isOusted()) {
                net.vekn.vtes.effects.standard.StandardGameActions.payPool(game, blockerCtrl, (int) copies);
            }
        }
    }

    /**
     * Burns {@code Unlicensed Taxicab} ({@code 102078}) immediately when the acting minion is blocked
     * by a Prince or Archbishop ({@code [ANK 20220116]} / {@code [RTR 19991206]}), before
     * {@code ACTION_BLOCKED} cards/effects such as {@code Change of Target}.
     *
     * @param game    active game
     * @param action  blocked action view
     * @param blocker blocking minion view
     */
    public static void burnUnlicensedTaxicabIfBlockedByPrinceOrArchbishop(
            Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null) {
            return;
        }
        if (!CardRequirements.hasAnyTitle(Title.PRINCE, Title.ARCHBISHOP).test(game, blocker)) {
            return;
        }
        View acting = findView(game, action.actingMinionId()).orElse(null);
        if (acting == null || acting.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return;
        }
        for (View attached : List.copyOf(acting.attachedViews())) {
            if (attached.isInPlay()
                    && !attached.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, attached)
                    && "102078".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                StandardGameActions.burnPermanentToAshHeap(game, attached);
            }
        }
    }

    /**
     * Completes a referendum-backed political action by transitioning directly to
     * {@link ActionState#RESOLVING} with {@code finalOutcome} and enqueueing
     * {@link ResolveActionEvent}.
     *
     * @param finalOutcome the final action outcome, must not be null
     */
    void finishReferendum(ActionOutcome finalOutcome) {
        Objects.requireNonNull(finalOutcome, "ActionOutcome is null");
        set(Attributes.ACTION_OUTCOME, finalOutcome);
        set(Attributes.ACTION_STEP, ActionState.RESOLVING);
        set(Attributes.IMPULSE_PLAYER, (UUID) null);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        ResolveActionEvent resolveEvent = Events.resolveAction(id());
        if (game().queue().stream().noneMatch(resolveEvent::equals)) {
            game().queue().pushFirst(resolveEvent);
        }
    }

    private void startReferendum() {
        if ("100265".equals(optionalCardId().orElse(null))) {
            net.vekn.vtes.cards.library.action.ActionShard1StubHelpers.startBujoReferendum(game(), this);
            return;
        }
        if ("100334".equals(optionalCardId().orElse(null))) {
            net.vekn.vtes.cards.library.action.ActionShard2StubHelpersC.startCharmingLobbyReferendum(game(), this);
            return;
        }
        String refDefId = definition().referendumDefinitionId().orElse(actionDefinitionId());
        ReferendumDefinition refDef = game().referendumDefinitions().byId(refDefId);
        set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        set(Attributes.ACTION_STEP, ActionState.REFERENDUM);
        set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.IMPULSE_PLAYER, (UUID) null);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        game().view().startReferendumTerms(
                refDef.termsGameActionId(),
                actingPlayerId(),
                actingMinionId(),
                id(),
                sourceCardId().orElse(null));
    }

    private void returnFromFailedBlock(UUID blockerId) {
        returnFromFailedBlock(blockerId, true);
    }

    private void returnFromFailedBlock(UUID blockerId, boolean failedAttempt) {
        if (blockerId != null && game().hasView(blockerId)) {
            View blocker = game().getView(blockerId);
            if (blocker.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false)) {
                blocker.set(Attributes.UNLEASH_HELLS_FURY_BLOCKER, (String) null);
            }
        }
        if (failedAttempt && blockerId != null) {
            dispatchImmediateTriggers(game(), TriggerContext.blockFailed(id(), blockerId));
        }
        addAttemptedBlocker(blockerId);
        optionalId(Attributes.COTERIE_PARTNER_MINION).ifPresent(partnerId -> {
            addAttemptedBlocker(partnerId);
            set(Attributes.COTERIE_PARTNER_MINION, (UUID) null);
        });
        returnToSelectBlockers();
        if (failedAttempt && blockerId != null) {
            net.vekn.vtes.cards.library.reaction.ReactionShard1StubHelpers
                    .maybePromptFamilialBondOnBlockFailed(game(), this, blockerId);
        }
    }

    private void returnToSelectBlockers() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.INTERCEPT, (String) null);
        set("marialenaBlockedBurned", (String) null);
        Optional<UUID> currentBlocker = currentBlockingPlayerId();
        if (currentBlocker.isPresent()) {
            UUID blockerOwnerId = currentBlocker.get();
            boolean keepNormalBlocker = isNormalBlockingPlayer(blockerOwnerId)
                    && !hasDeclinedBlocks(blockerOwnerId)
                    && isActivePlayerView(blockerOwnerId);
            if (!keepNormalBlocker) {
                set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            }
        }
        set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        syncGameWindow();
    }

    private void advanceAfterBlockDecline() {
        List<UUID> order = blockingOrder();
        UUID nextNormal = null;
        for (UUID candidateId : order) {
            if (isActivePlayerView(candidateId) && !hasDeclinedBlocks(candidateId)) {
                nextNormal = candidateId;
                break;
            }
        }
        if (nextNormal != null) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, nextNormal);
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
            return;
        }
        if (hasRemainingCrossTableBlockers()) {
            set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
            set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
            return;
        }
        set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        if (hasAnyActiveOpponent()) {
            set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, actingPlayerId());
            syncGameWindow();
            return;
        }
        enterResolving(ActionOutcome.SUCCESSFUL);
    }

    /**
     * Returns whether the given non-acting Methuselah currently has at least one playable
     * {@link ActionEffectDefinition#isAsActionIsAnnounced()} reaction card in hand during
     * {@link ActionState#AS_THE_ACTION_IS_ANNOUNCED} (e.g., {@code Car Bomb}).
     *
     * @param playerId Methuselah entity UUID to check
     * @return {@code true} if that player can play an announcement-window reaction right now
     */
    public boolean hasPlayableAnnouncementReaction(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId())
                || state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED) {
            return false;
        }
        Optional<PlayerView> playerOpt = findPlayerView(game(), playerId);
        if (playerOpt.isEmpty() || playerOpt.get().isOusted()) {
            return false;
        }
        PlayerView player = playerOpt.get();
        UUID previousImpulse = impulsePlayerId().orElse(null);
        set(Attributes.IMPULSE_PLAYER, playerId);
        try {
            if (net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersTtoZ
                    .hasPlayableZaireRiverFerryAnnouncement(game(), this, playerId)) {
                return true;
            }
            // Yoruba Shrine (102201) [ANK 20190425]: in-play location usable "as the directed action is announced".
            net.vekn.vtes.effects.definitions.GameActionDefinition yorubaFail = game().gameActionDefinitions()
                    .findById("102201:fail_action").orElse(null);
            if (yorubaFail != null && game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && !v.optionalBoolean(Attributes.LOCKED, false)
                            && "102201".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .anyMatch(shrine -> yorubaFail.isUsable(game(), shrine, player))) {
                return true;
            }
            // Warsaw Station (102149): in-play location usable "as a Nosferatu announces an undirected action".
            net.vekn.vtes.effects.definitions.GameActionDefinition warsawUnlock = game().gameActionDefinitions()
                    .findById("102149:unlock_nosferatu").orElse(null);
            if (warsawUnlock != null && game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && !v.optionalBoolean(Attributes.LOCKED, false)
                            && "102149".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .anyMatch(station -> warsawUnlock.isUsable(game(), station, player))) {
                return true;
            }
            // Screamer (102292) [ANK 20190425] [LSJ 20081105]: burn as an action targeting another ally you control is announced.
            net.vekn.vtes.effects.definitions.GameActionDefinition screamerFail = game().gameActionDefinitions()
                    .findById("102292:fail_action").orElse(null);
            if (screamerFail != null && game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && "102292".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .anyMatch(screamer -> screamerFail.isUsable(game(), screamer, player))) {
                return true;
            }
            return player.hand().stream()
                    .map(CardView::card)
                    .flatMap(card -> card.gameActionIds().stream()
                            .map(id -> game().gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(def -> def.type() == GameActionType.REACTION)
                            .filter(def -> game().actionEffectDefinitions().findById(def.id())
                                    .map(ActionEffectDefinition::isAsActionIsAnnounced)
                                    .orElse(false))
                            .filter(def -> game().views()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .anyMatch(v -> def.isAssignable(game(), v) && def.isUsable(game(), v))))
                    .findFirst()
                    .isPresent();
        } finally {
            set(Attributes.IMPULSE_PLAYER, previousImpulse);
        }
    }

    /**
     * Returns whether the given non-acting Methuselah currently has at least one
     * playable {@link ActionEffectDefinition#isUsablePostAction()} reaction card in
     * hand for an in-play minion they control during {@link ActionState#POST_ACTION}.
     *
     * @param playerId Methuselah entity UUID to check
     * @return {@code true} if that player can play a post-action reaction right now
     */
    public boolean hasPlayablePostActionReaction(UUID playerId) {
        if (playerId == null || playerId.equals(actingPlayerId()) || state() != ActionState.POST_ACTION) {
            return false;
        }
        Optional<PlayerView> playerOpt = findPlayerView(game(), playerId);
        if (playerOpt.isEmpty() || playerOpt.get().isOusted()) {
            return false;
        }
        PlayerView player = playerOpt.get();
        UUID previousImpulse = impulsePlayerId().orElse(null);
        set(Attributes.IMPULSE_PLAYER, playerId);
        try {
            List<View> controlledInPlay = game().views()
                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .toList();
            boolean hasReaction = player.hand().stream()
                    .map(CardView::card)
                    .flatMap(card -> card.gameActionIds().stream()
                            .map(id -> game().gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(def -> def.type() == GameActionType.REACTION)
                            .filter(def -> game().actionEffectDefinitions().findById(def.id())
                                    .map(ActionEffectDefinition::isUsablePostAction)
                                    .orElse(false))
                            .filter(def -> controlledInPlay.stream()
                                    .anyMatch(v -> def.isAssignable(game(), v) && def.isUsable(game(), v))))
                    .findFirst()
                    .isPresent();
            if (hasReaction) {
                return true;
            }
            // In-play post-action USE abilities on controlled views (e.g. Neighborhood Watch Commander 101270,
            // Mulher de Branco 102386).
            boolean hasInPlayPostActionUse = controlledInPlay.stream()
                    .anyMatch(v -> v.gameActionEntries().stream()
                            .filter(e -> e.definition().isPostActionUse())
                            .anyMatch(e -> e.definition().isUsable(
                                    game(),
                                    e.providerId() != null ? game().getView(e.providerId()) : null,
                                    v)))
                    || player.gameActionEntries().stream()
                    .filter(e -> e.definition().isPostActionUse())
                    .anyMatch(e -> e.definition().isUsable(
                            game(),
                            e.providerId() != null ? game().getView(e.providerId()) : null,
                            player));
            if (hasInPlayPostActionUse) {
                return true;
            }
            // Only open POST_ACTION for a wake card if the player also holds a post-action reaction
            // assignable to a ready locked minion they could wake.
            boolean hasPostActionReactionInHand = player.hand().stream()
                    .map(CardView::card)
                    .flatMap(card -> card.gameActionIds().stream()
                            .map(id -> game().gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(def -> def.type() == GameActionType.REACTION)
                            .filter(def -> game().actionEffectDefinitions().findById(def.id())
                                    .map(ActionEffectDefinition::isUsablePostAction)
                                    .orElse(false)))
                    .anyMatch(def -> controlledInPlay.stream()
                            .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                            .anyMatch(v -> def.isAssignable(game(), v)));
            if (hasPostActionReactionInHand) {
                boolean hasPlayableWake = player.hand().stream()
                        .map(CardView::card)
                        .flatMap(card -> card.gameActionIds().stream()
                                .map(id -> game().gameActionDefinitions().findById(id).orElse(null))
                                .filter(Objects::nonNull)
                                .filter(def -> def.type() == GameActionType.REACTION)
                                .filter(def -> game().actionEffectDefinitions().findById(def.id())
                                        .map(ActionEffectDefinition::wakesSubject)
                                        .orElse(false))
                                .filter(def -> controlledInPlay.stream()
                                        .anyMatch(v -> def.isAssignable(game(), v) && def.isUsable(game(), v))))
                        .findFirst()
                        .isPresent();
                if (hasPlayableWake) {
                    return true;
                }
            }
            return player.gameActionEntries().stream()
                    .filter(e -> e.definition().isPostActionUse())
                    .anyMatch(e -> e.definition().isUsable(
                            game(),
                            e.providerId() != null ? game().getView(e.providerId()) : null,
                            player));
        } finally {
            set(Attributes.IMPULSE_PLAYER, previousImpulse);
        }
    }

    /**
     * Checks whether any active Methuselah other than {@code blockingPlayerId} currently has a
     * playable out-of-turn provided {@link GameActionType#USE} ability during
     * {@link ActionState#BLOCK_ATTEMPT} (e.g., {@code Political Antagonist} or {@code Ponticulus}
     * granting {@code +1 intercept} to another player's blocking minion).
     *
     * @param currentPlayerId the currently acting or blocking Methuselah's UUID
     * @return {@code true} if another player can act during this block attempt
     */
    public boolean hasOtherPlayerBlockAttemptAction(UUID currentPlayerId) {
        if (state() != ActionState.BLOCK_ATTEMPT || blockingMinionId().isEmpty()) {
            return false;
        }
        UUID previousImpulse = impulsePlayerId().orElse(null);
        try {
            for (UUID otherId : impulseOrder()) {
                if (otherId.equals(currentPlayerId)) {
                    continue;
                }
                Optional<PlayerView> otherOpt = findPlayerView(game(), otherId);
                if (otherOpt.isEmpty() || otherOpt.get().isOusted()) {
                    continue;
                }
                PlayerView other = otherOpt.get();
                set(Attributes.IMPULSE_PLAYER, otherId);
                boolean usable = other.gameActionEntries().stream()
                        .filter(e -> e.providerId() != null
                                && e.definition().type() == GameActionType.USE
                                && e.definition().isOutOfTurn())
                        .anyMatch(e -> e.definition().isUsable(
                                game(), game().getView(e.providerId()), other));
                if (usable) {
                    return true;
                }
                boolean minionUsable = other.controlledPermanents().stream()
                        .filter(m -> m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .anyMatch(minion -> minion.gameActionEntries().stream()
                                .filter(e -> e.providerId() != null
                                        && e.definition().type() == GameActionType.USE
                                        && e.definition().isOutOfTurn())
                                .anyMatch(e -> e.definition().isUsable(
                                        game(), game().getView(e.providerId()), minion)));
                if (minionUsable) {
                    return true;
                }
            }
            return false;
        } finally {
            set(Attributes.IMPULSE_PLAYER, previousImpulse);
        }
    }

    /**
     * Transitions this action into {@link ActionState#POST_ACTION} with impulse on
     * the
     * acting player so post-action modifiers (e.g. {@code Shadow Cast [OBL]},
     * {@code Shadow Cloak [OBL]}) may be played.
     */
    public void enterPostAction() {
        set(Attributes.POST_ACTION_DONE, true);
        set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        syncGameWindow();
    }

    /**
     * Transitions a blocked action into {@link ActionState#POST_BLOCK} with impulse
     * on
     * the acting player so post-block modifiers (e.g. {@code Go-getter [OBF]}) may
     * be played.
     */
    public void enterPostBlockForActingPlayer() {
        set(Attributes.ACTION_STEP, ActionState.POST_BLOCK);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        game().view().setWindow(GameWindow.ACTION_DECLARATION);
    }

    /**
     * Continues a blocked action as if unblocked (used by {@code Go-getter [OBF]}),
     * clearing blocking state and entering {@link ActionState#BLOCKS_DECLINED}.
     */
    public void continueAfterBlock() {
        set(Attributes.BLOCKING_MINION, (UUID) null);
        set(Attributes.ACTION_OUTCOME, (String) null);
        set(Attributes.POST_BLOCK_DONE, true);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
        set(Attributes.IMPULSE_PLAYER, actingPlayerId());
        syncGameWindow();
    }

    private void syncGameWindow() {
        if (game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            return;
        }
        ActionState current = state();
        if (current == ActionState.POST_ACTION) {
            game().view().setWindow(GameWindow.POST_ACTION);
            return;
        }
        if (current == ActionState.POST_BLOCK) {
            game().view().setWindow(GameWindow.REACTION_WINDOW);
            return;
        }
        if (current != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && current != ActionState.MODIFY_ACTION
                && current != ActionState.SELECT_BLOCKERS
                && current != ActionState.BLOCK_ATTEMPT
                && current != ActionState.ACTION_BLOCKED
                && current != ActionState.BLOCKS_DECLINED) {
            return;
        }
        Optional<UUID> impulse = impulsePlayerId();
        if (impulse.isPresent() && impulse.get().equals(actingPlayerId())) {
            game().view().setWindow(GameWindow.ACTION_DECLARATION);
        } else if (impulse.isPresent()) {
            game().view().setWindow(GameWindow.REACTION_WINDOW);
        }
    }

    private boolean isActivePlayerView(UUID playerId) {
        return findPlayerView(game(), playerId)
                .map(p -> !p.isOusted())
                .orElse(false);
    }

    private void addIfActive(List<UUID> target, UUID playerId) {
        if (playerId != null && !target.contains(playerId) && isActivePlayerView(playerId)) {
            target.add(playerId);
        }
    }

    private List<UUID> activePlayersClockwiseFrom(UUID startPlayerId) {
        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new LinkedHashSet<>();
        UUID cursor = startPlayerId;
        while (cursor != null && visited.add(cursor)) {
            Optional<PlayerView> playerOpt = findPlayerView(game(), cursor);
            if (playerOpt.isEmpty()) {
                break;
            }
            PlayerView player = playerOpt.get();
            if (!player.isOusted()) {
                result.add(cursor);
            }
            cursor = player.optionalId(Attributes.PREY).orElse(null);
        }
        game().views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted() && !result.contains(p.id()))
                .map(View::id)
                .forEach(result::add);
        return result;
    }

    private void addDeclinedBlockPlayer(UUID playerId) {
        if (playerId == null) {
            return;
        }
        List<UUID> current = new ArrayList<>(declinedBlockPlayerIds());
        if (!current.contains(playerId)) {
            current.add(playerId);
            setUuidCsv(Attributes.DECLINED_BLOCK_PLAYERS, current);
        }
    }

    private boolean hasRemainingCrossTableBlockers() {
        UUID actorId = actingPlayerId();
        return activePlayersClockwiseFrom(actorId).stream()
                .anyMatch(id -> !id.equals(actorId) && !hasDeclinedBlocks(id));
    }

    private boolean hasAnyActiveOpponent() {
        UUID actorId = actingPlayerId();
        return activePlayersClockwiseFrom(actorId).stream()
                .anyMatch(id -> !id.equals(actorId));
    }

    private void requireNoOpenGameActionOrCancelWindow(TraceContext context) {
        context.require(() -> game().view().currentWindow() != GameWindow.CANCEL_WINDOW,
                "Cannot advance action while cancel window is open");
        context.require(() -> game().view().currentGameAction().isEmpty(),
                "Cannot advance action while a game action is on the stack");
    }

    private ActionDefinition resolveDefinition() {
        String actionDefId = mandatoryString(Attributes.ACTION_DEFINITION_ID);
        TraceContext context = TraceContext.of(this, "resolveDefinition")
                .argument("actionDefinitionId", actionDefId);
        if (actionDefId.isBlank()) {
            throw context.noSuchElement("ActionDefinitionId attribute is blank").build();
        }
        try {
            return game().actionDefinitions().byId(actionDefId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("ActionDefinition '${actionDefinitionId}' not found")
                    .cause(e)
                    .build();
        }
    }

    private static List<String> parseCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return Collections.unmodifiableList(values);
    }

    private static List<UUID> parseUuidCsv(String raw) {
        List<String> tokens = parseCsv(raw);
        if (tokens.isEmpty()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>(tokens.size());
        for (String token : tokens) {
            ids.add(Conversions.toId(token));
        }
        return Collections.unmodifiableList(ids);
    }

    private void setUuidCsv(String attribute, List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            set(attribute, (String) null);
        } else {
            set(attribute, String.join(",", ids.stream().map(UUID::toString).toList()));
        }
    }

    private void addAttemptedBlocker(UUID minionId) {
        if (minionId == null) {
            return;
        }
        List<UUID> current = new ArrayList<>(attemptedBlockerIds());
        if (!current.contains(minionId)) {
            current.add(minionId);
            setUuidCsv(Attributes.ATTEMPTED_BLOCKERS, current);
        }
    }

    @Override
    public void reconcile() {
        super.reconcile();
        this.definition = resolveDefinition();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.ACTION);
    }

    /**
     * Fluent builder for constructing and registering {@link ActionView} entities.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private String actionDefinitionId;
        private String cardId;
        private UUID sourceCardId;
        private UUID actingMinionId;
        private UUID actingPlayerId;
        private String effectLevel;
        private ActionKind actionKind = ActionKind.OTHER;
        private boolean directed;
        private int baseStealth;
        private int baseBleed;
        private List<UUID> blockingOrder = List.of();
        private final List<String> argumentOrder = new ArrayList<>();
        private final Map<String, String> attributes = new HashMap<>();

        /**
         * Constructs a new builder for {@link ActionView}.
         */
        public Builder() {
        }

        /**
         * Sets the target game instance.
         *
         * @param game the game, must not be null
         * @return this builder
         * @throws NullPointerException if {@code game} is null
         */
        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        /**
         * Sets an explicit UUID for the action entity.
         *
         * @param id the entity UUID
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the mandatory ongoing {@link ActionDefinition} identifier.
         *
         * @param actionDefinitionId the action definition ID
         * @return this builder
         */
        public Builder actionDefinitionId(String actionDefinitionId) {
            this.actionDefinitionId = actionDefinitionId;
            return this;
        }

        /**
         * Sets the optional static card identifier backing this action.
         *
         * @param cardId the static card ID
         * @return this builder
         */
        public Builder cardId(String cardId) {
            this.cardId = cardId;
            return this;
        }

        /**
         * Sets the optional physical source card entity UUID.
         *
         * @param sourceCardId the source card UUID
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the acting minion UUID.
         *
         * @param actingMinionId the acting minion UUID
         * @return this builder
         */
        public Builder actingMinionId(UUID actingMinionId) {
            this.actingMinionId = actingMinionId;
            return this;
        }

        /**
         * Sets the acting Methuselah player UUID.
         *
         * @param actingPlayerId the acting player UUID
         * @return this builder
         */
        public Builder actingPlayerId(UUID actingPlayerId) {
            this.actingPlayerId = actingPlayerId;
            return this;
        }

        /**
         * Sets the optional play-mode effect level marker.
         *
         * @param effectLevel the effect level marker
         * @return this builder
         */
        public Builder effectLevel(String effectLevel) {
            this.effectLevel = effectLevel;
            return this;
        }

        /**
         * Sets the semantic {@link ActionKind}.
         *
         * @param actionKind the action kind, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionKind} is null
         */
        public Builder actionKind(ActionKind actionKind) {
            this.actionKind = Objects.requireNonNull(actionKind, "ActionKind is null");
            return this;
        }

        /**
         * Sets whether this action is directed at another Methuselah.
         *
         * @param directed {@code true} if directed; {@code false} if undirected
         * @return this builder
         */
        public Builder directed(boolean directed) {
            this.directed = directed;
            return this;
        }

        /**
         * Sets the initial base stealth value of this action.
         *
         * @param baseStealth base stealth value
         * @return this builder
         */
        public Builder baseStealth(int baseStealth) {
            this.baseStealth = baseStealth;
            return this;
        }

        /**
         * Sets the initial innate bleed bonus of this action.
         *
         * @param baseBleed base bleed bonus value
         * @return this builder
         */
        public Builder baseBleed(int baseBleed) {
            this.baseBleed = baseBleed;
            return this;
        }

        /**
         * Sets the ordered list of eligible blocking player UUIDs.
         *
         * @param blockingOrder list of blocking player UUIDs, must not be null
         * @return this builder
         * @throws NullPointerException if {@code blockingOrder} is null
         */
        public Builder blockingOrder(List<UUID> blockingOrder) {
            this.blockingOrder = List.copyOf(Objects.requireNonNull(blockingOrder, "BlockingOrder is null"));
            return this;
        }

        /**
         * Records a gathered argument name and serialized value on the constructed
         * action entity.
         *
         * @param name  the argument name, must not be null
         * @param value the argument value, must not be null
         * @return this builder
         * @throws NullPointerException if {@code name} or {@code value} is null
         */
        public Builder argument(String name, Object value) {
            Objects.requireNonNull(name, "Argument name is null");
            Objects.requireNonNull(value, "Argument value is null");
            if (!argumentOrder.contains(name)) {
                argumentOrder.add(name);
            }
            attributes.put(name, value.toString());
            return this;
        }

        /**
         * Builds and registers the {@link ActionView} entity in the game.
         *
         * @return the registered action view
         * @throws IllegalStateException        if {@code game} is null
         * @throws EngineNoSuchElementException if {@code actionDefinitionId} is
         *                                      missing, blank,
         *                                      or cannot be found, or if
         *                                      {@code actingMinionId}
         *                                      or {@code actingPlayerId} is missing
         */
        public ActionView build() {
            if (game == null) {
                throw new IllegalStateException("Game is null");
            }
            TraceContext context = TraceContext.of(game, "ActionView.Builder.build")
                    .argument("actionDefinitionId", actionDefinitionId)
                    .argument("actingMinionId", actingMinionId)
                    .argument("actingPlayerId", actingPlayerId);
            if (actionDefinitionId == null || actionDefinitionId.isBlank()) {
                throw context.noSuchElement("ActionDefinition is missing").build();
            }
            try {
                game.actionDefinitions().byId(actionDefinitionId);
            } catch (NoSuchElementException e) {
                throw context.noSuchElement("ActionDefinition '${actionDefinitionId}' not found")
                        .cause(e)
                        .build();
            }
            if (actingMinionId == null) {
                throw context.noSuchElement("Acting minion ID is missing for ActionView").build();
            }
            if (actingPlayerId == null) {
                throw context.noSuchElement("Acting player ID is missing for ActionView").build();
            }

            UUID entityId = id != null ? id : UUID.randomUUID();
            Entity.Builder entityBuilder = Entity.builder()
                    .id(entityId)
                    .type(EntityType.ACTION)
                    .attributes(attributes)
                    .attribute(Attributes.OWNER, game.id())
                    .attribute(Attributes.CONTROLLER, game.id())
                    .attribute(Attributes.ACTION_DEFINITION_ID, actionDefinitionId)
                    .attribute(Attributes.SUBJECT, actingMinionId)
                    .attribute(Attributes.ACTING_MINION, actingMinionId)
                    .attribute(Attributes.ACTING_PLAYER, actingPlayerId)
                    .attribute(Attributes.ACTION_KIND, actionKind)
                    .attribute(Attributes.DIRECTED, directed)
                    .attribute(Attributes.ACTION_STEP, ActionState.DECLARED)
                    .attribute(Attributes.BLOCK_ATTEMPT, 0)
                    .attribute(Attributes.CONSECUTIVE_PASSES, 0)
                    .attribute(Attributes.EFFECT_SEQUENCE, 0)
                    .attribute(Attributes.STEALTH, baseStealth)
                    .attribute(Attributes.BLEED_AMOUNT, baseBleed);

            if (cardId != null) {
                entityBuilder.attribute(Attributes.CARD_ID, cardId);
            }
            if (sourceCardId != null) {
                entityBuilder.attribute(Attributes.SOURCE_CARD, sourceCardId);
            }
            if (effectLevel != null) {
                entityBuilder.attribute(Attributes.EFFECT_LEVEL, effectLevel);
            }
            if (!argumentOrder.isEmpty()) {
                entityBuilder.attribute(Attributes.ARGUMENTS, String.join(",", argumentOrder));
            }
            if (!blockingOrder.isEmpty()) {
                entityBuilder.attribute(Attributes.BLOCKING_ORDER,
                        String.join(",", blockingOrder.stream().map(UUID::toString).toList()));
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);

            ActionView view = game.getView(entityId, ActionView.class);
            view.reconcile();
            return view;
        }
    }
}
