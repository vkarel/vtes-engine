package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.client.ClientCombatLogEntry;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * View projection representing an active VTES combat encounter between an
 * acting minion and a
 * defending minion. All combat state (round, step, range, impulse, declared
 * strikes, pending
 * damage packets, pending minion region changes, and usage trackers) is stored
 * strictly inside
 * entity attributes so JSON serialization and {@link #reconcile()} remain
 * completely lossless.
 */
public class CombatView extends View {
    private List<CombatEffectView> attachedEffects = List.of();

    /**
     * Constructs a new combat view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the combat entity
     */
    public CombatView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new fluent builder for constructing a {@link CombatView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new fluent builder for constructing a {@link CombatView} bound to
     * {@code game}.
     *
     * @param game the game instance, must not be null
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Initiates, registers, and reconciles a {@link CombatView} from a parent
     * minion {@link ActionView}
     * (either blocked or an enter-combat action), marks
     * {@code GameView#currentCombat()}, transitions
     * {@code action} into {@link ActionState#IN_COMBAT}, opens
     * {@link GameWindow#COMBAT_BEFORE_RANGE},
     * and promotes all matching action and effect {@link CombatCarryoverSpec}
     * grants into attached
     * {@link CombatEffectView} instances.
     *
     * @param game              the current game instance, must not be null
     * @param action            the parent ongoing minion action view, must not be
     *                          null
     * @param defendingMinionId UUID of the defending minion, must not be null
     * @param fromBlock         {@code true} when combat results from a successful
     *                          block, {@code false} from an enter-combat action
     * @return the initialized combat view
     */
    public static CombatView createFromAction(
            Game game,
            ActionView action,
            UUID defendingMinionId,
            boolean fromBlock) {
        return createFromAction(game, action, Objects.requireNonNull(action, "ActionView is null").actingMinionId(),
                defendingMinionId, fromBlock);
    }

    /**
     * Creates a {@link CombatView} with explicit acting and defending minion IDs
     * (used by cards such as {@code Deep Song [ANI]} that designate the target as
     * the acting minion during combat).
     *
     * @param game              the current game, must not be null
     * @param action            the parent ongoing minion action view, must not be
     *                          null
     * @param actingMinionId    UUID of the acting minion in combat, must not be
     *                          null
     * @param defendingMinionId UUID of the defending minion, must not be null
     * @param fromBlock         {@code true} when combat results from a successful
     *                          block, {@code false} from an enter-combat action
     * @return the initialized combat view
     */
    public static CombatView createFromAction(
            Game game,
            ActionView action,
            UUID actingMinionId,
            UUID defendingMinionId,
            boolean fromBlock) {
        TraceContext context = TraceContext.of(game, "CombatView.createFromAction")
                .requireNonNull(game, "Game is null")
                .requireNonNull(action, "ActionView is null")
                .requireNonNull(actingMinionId, "actingMinionId is null")
                .requireNonNull(defendingMinionId, "defendingMinionId is null")
                .enter();

        UUID ohoyoId = action.optionalId(Attributes.OHOYO_INTERCEPTOR).orElse(null);
        if (ohoyoId != null && game.hasView(ohoyoId)) {
            View ohoyo = game.getView(ohoyoId);
            if (ohoyo.isInReadyRegion()
                    && !ohoyo.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, ohoyo)) {
                defendingMinionId = ohoyoId;
            }
            action.set(Attributes.OHOYO_INTERCEPTOR, (UUID) null);
        }

        UUID actingPlayerId = game.getView(actingMinionId).controllerId();
        UUID defendingPlayerId = game.getView(defendingMinionId).controllerId();

        CombatView combat = builder(game)
                .parentActionId(action.id())
                .actingMinionId(actingMinionId)
                .defendingMinionId(defendingMinionId)
                .actingPlayerId(actingPlayerId)
                .defendingPlayerId(defendingPlayerId)
                .step(CombatStep.BEFORE_RANGE)
                .range(CombatRange.CLOSE)
                .build();

        game.view().setCurrentCombat(combat.id());
        game.view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);
        action.set(Attributes.ACTION_STEP, ActionState.IN_COMBAT);
        game.getView(actingMinionId).set(Attributes.ENTERED_COMBAT_THIS_TURN, true);
        game.getView(defendingMinionId).set(Attributes.ENTERED_COMBAT_THIS_TURN, true);
        if (fromBlock && action.optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false)) {
            combat.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true);
        }
        if (fromBlock
                && !game.view().optionalBoolean(Attributes.NSA_TRIO_FIRST_COMBAT_USED, false)
                && net.vekn.vtes.cards.CardRequirements.isVampire().test(game, game.getView(actingMinionId))
                && net.vekn.vtes.cards.CardRequirements.isVampire().test(game, game.getView(defendingMinionId))) {
            game.view().set(Attributes.NSA_TRIO_FIRST_COMBAT_USED, true);
            combat.set(Attributes.FIRST_BLOCK_VAMPIRE_COMBAT_THIS_TURN, true);
        }
        if (fromBlock && action.optionalBoolean(Attributes.GANG_TACTICS_CLOSE_RANGE, false)) {
            combat.set(Attributes.GANG_TACTICS_CLOSE_RANGE, true);
        }
        if (action.optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false)) {
            combat.set(Attributes.NEUTRAL_GUARD_LONG_RANGE, true);
            combat.setRange(CombatRange.LONG);
            combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
        }
        if (action.optionalBoolean(Attributes.STORM_SEWERS_CLOSE, false)) {
            combat.set(Attributes.STORM_SEWERS_CLOSE, true);
            combat.setRange(CombatRange.CLOSE);
            combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
        }
        if (fromBlock && action.optionalBoolean(Attributes.SQUIRREL_BALANCE_LONG_RANGE, false)
                && !combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)) {
            combat.setRange(CombatRange.LONG);
            combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
        }
        if (!fromBlock && action.optionalBoolean(Attributes.CHARGE_BUFFALO_CLOSE_RANGE, false)) {
            if (!combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)) {
                combat.setRange(CombatRange.CLOSE);
                combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
            }
            int buffaloBonus = action.optionalInteger(Attributes.CHARGE_BUFFALO_HAND_BONUS, 0);
            if (buffaloBonus > 0) {
                combat.set(Attributes.CHARGE_BUFFALO_HAND_BONUS, buffaloBonus);
            }
        }
        if (action.optionalBoolean(Attributes.PERFECT_CLARITY_NO_COMBAT_DOM_PRE, false)) {
            combat.set(Attributes.PERFECT_CLARITY_NO_COMBAT_DOM_PRE, true);
        }
        if (action.optionalInteger(Attributes.ACTION_ACTOR_INITIAL_BLOOD).isEmpty()) {
            action.set(Attributes.ACTION_ACTOR_INITIAL_BLOOD,
                    action.actingMinion().optionalInteger(Attributes.BLOOD, 0));
        }
        if (fromBlock) {
            int bellonaBonus = action.optionalInteger(Attributes.GIFT_OF_BELLONA_HAND_BONUS, 0);
            if (bellonaBonus > 0) {
                combat.set(Attributes.GIFT_OF_BELLONA_HAND_BONUS, bellonaBonus);
            }
            action.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON)
                    .ifPresent(wId -> combat.set(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON, wId));
            action.optionalId(Attributes.CONSCRIPTED_STATUE_DAMAGE_TARGET)
                    .ifPresent(tId -> combat.set(Attributes.CONSCRIPTED_STATUE_DAMAGE_TARGET, tId));
        }
        View combatActorView = game.getView(actingMinionId);
        if (combatActorView.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)) {
            String tempCardId = combatActorView.optionalCardId().orElse(null);
            if ("100195".equals(tempCardId)) {
                promoteCarryover(game, combat,
                        net.vekn.vtes.effects.standard.StandardGameActions.BLOOD_BROTHER_AMBUSH_STRIKE,
                        actingMinionId, actingMinionId, tempCardId, null);
            } else if ("100412".equals(tempCardId)) {
                promoteCarryover(game, combat,
                        net.vekn.vtes.effects.standard.StandardGameActions.CONSCRIPTED_STATUE_PRESS,
                        actingMinionId, actingMinionId, tempCardId, null);
            }
        }
        if (fromBlock) {
            combat.set(Attributes.COMBAT_FROM_BLOCK, true);
            action.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION)
                    .filter(defendingMinionId::equals)
                    .ifPresent(id -> combat.set(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION, id));
            // [ANK 20200115]: Sniper Rifle cannot set range when a slave minion intercepts combat.
            if (action.optionalId(Attributes.SLAVE_INTERCEPTOR).isEmpty()) {
                View defendingMinion = game.getView(defendingMinionId);
                String eligibleRifles = defendingMinion.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && att.hasCardId("101816"))
                        .map(att -> att.id().toString())
                        .collect(java.util.stream.Collectors.joining(","));
                if (!eligibleRifles.isEmpty()) {
                    combat.set(Attributes.SNIPER_RIFLE_ELIGIBLE, eligibleRifles);
                }
            }
        }

        for (CombatCarryoverSpec spec : action.definition().combatCarryovers(game, action)) {
            if (spec.timing().matches(fromBlock)) {
                UUID beneficiary = switch (spec.target()) {
                    case ACTING_MINION, EFFECT_SUBJECT -> actingMinionId;
                    case DEFENDING_MINION -> defendingMinionId;
                };
                promoteCarryover(game, combat, spec.combatEffectDefinitionId(), beneficiary,
                        action.sourceCardId().orElse(null), action.optionalCardId().orElse(null),
                        null);
            }
        }

        for (ActionEffectView effectView : List.copyOf(action.attachedEffects())) {
            for (CombatCarryoverSpec spec : effectView.definition().combatCarryovers(game, effectView)) {
                if (spec.timing().matches(fromBlock)) {
                    String promoKey = "carryoverPromoted:" + spec.combatEffectDefinitionId();
                    if (spec.timing() == CombatCarryoverSpec.Timing.ON_FIRST_BLOCKED
                            && effectView.optionalBoolean(promoKey, false)) {
                        continue;
                    }
                    if (fromBlock && effectView.definition().carryoversRequireSubjectBlock()
                            && !effectView.subjectId().map(defendingMinionId::equals).orElse(false)) {
                        continue;
                    }
                    UUID beneficiary = switch (spec.target()) {
                        case ACTING_MINION -> actingMinionId;
                        case DEFENDING_MINION -> defendingMinionId;
                        case EFFECT_SUBJECT -> effectView.subjectId()
                                .orElse(fromBlock ? defendingMinionId : actingMinionId);
                    };
                    if (spec.target() == CombatCarryoverSpec.Target.EFFECT_SUBJECT
                            && !beneficiary.equals(actingMinionId)
                            && !beneficiary.equals(defendingMinionId)) {
                        continue;
                    }
                    if (spec.timing() == CombatCarryoverSpec.Timing.ON_FIRST_BLOCKED) {
                        effectView.set(promoKey, true);
                    }
                    promoteCarryover(game, combat, spec.combatEffectDefinitionId(), beneficiary,
                            effectView.optionalId(Attributes.SOURCE_CARD).orElse(null),
                            effectView.optionalCardId().orElse(null),
                            effectView.effectLevel().orElse(null));
                }
            }
        }

        attachPermanentCombatEffects(game, combat, actingMinionId);
        attachPermanentCombatEffects(game, combat, defendingMinionId);
        combat.reapplyCombatDurationRoundGrants();
        applyCombatEntryEffects(game, combat, fromBlock);

        combat.reconcile();
        if (combat.hasCombatHandSizeEffect()) {
            combat.set("combatHadHandSizeEffect", true);
            net.vekn.vtes.events.GameEventHandler.syncCombatHandSizes(game);
        }
        context.leave();
        return combat;
    }

    /**
     * Instantiates, registers, and initializes a standalone {@link CombatView} with
     * no
     * parent {@link ActionView} (such as a queued combat from
     * {@code Hedonism [for]/[pre]}),
     * setting {@link Attributes#CURRENT_COMBAT} and entering
     * {@link GameWindow#COMBAT_BEFORE_RANGE}.
     *
     * @param game              the current game, must not be null
     * @param actingMinionId    UUID of the acting minion in combat, must not be
     *                          null
     * @param defendingMinionId UUID of the defending minion, must not be null
     * @return the initialized standalone combat view
     */
    public static CombatView createStandalone(
            Game game,
            UUID actingMinionId,
            UUID defendingMinionId) {
        TraceContext context = TraceContext.of(game, "CombatView.createStandalone")
                .requireNonNull(game, "Game is null")
                .requireNonNull(actingMinionId, "actingMinionId is null")
                .requireNonNull(defendingMinionId, "defendingMinionId is null")
                .enter();

        UUID actingPlayerId = game.getView(actingMinionId).controllerId();
        UUID defendingPlayerId = game.getView(defendingMinionId).controllerId();

        CombatView combat = builder(game)
                .actingMinionId(actingMinionId)
                .defendingMinionId(defendingMinionId)
                .actingPlayerId(actingPlayerId)
                .defendingPlayerId(defendingPlayerId)
                .step(CombatStep.BEFORE_RANGE)
                .range(CombatRange.CLOSE)
                .build();

        game.view().setCurrentCombat(combat.id());
        game.view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);
        attachPermanentCombatEffects(game, combat, actingMinionId);
        attachPermanentCombatEffects(game, combat, defendingMinionId);
        applyCombatEntryEffects(game, combat, false);

        combat.reconcile();
        if (combat.hasCombatHandSizeEffect()) {
            combat.set("combatHadHandSizeEffect", true);
            net.vekn.vtes.events.GameEventHandler.syncCombatHandSizes(game);
        }
        context.leave();
        return combat;
    }

    private static void applyCombatEntryEffects(Game game, CombatView combat, boolean fromBlock) {
        CombatStateSupport.applyDeferredUndeadPersistenceOnStart(combat);
        CombatStateSupport.applyShard2CombatEntryEffects(game, combat, fromBlock);
        game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.combatStart(
                combat.id(), combat.actingMinionId(), combat.defendingMinionId(), fromBlock));
    }

    private static void attachPermanentCombatEffects(Game game, CombatView combat, UUID combatantId) {
        View minion = game.getView(combatantId);
        if (!minion.isAnyContested() && !CombatModifier.isPermanentSuppressed(game, minion)) {
            minion.optionalCard().ifPresent(card -> {
                for (CombatEffectDefinition def : card.definedCombatEffectDefinitions()) {
                    if (def.usableSteps().isEmpty()) {
                        promoteCarryover(game, combat, def.id(), combatantId,
                                minion.id(), card.id(), minion.effectLevel().orElse(null));
                    }
                }
            });
            minion.optionalMergedCard().ifPresent(mergedCard -> {
                for (CombatEffectDefinition def : mergedCard.definedCombatEffectDefinitions()) {
                    if (def.usableSteps().isEmpty()) {
                        promoteCarryover(game, combat, def.id(), combatantId,
                                minion.id(), mergedCard.id(), minion.effectLevel().orElse(null));
                    }
                }
            });
        }
        boolean retainersForbidden = minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value();
        for (View attached : minion.attachedViews()) {
            if (attached.isActiveInPlay()) {
                attached.optionalCard().ifPresent(card -> {
                    if (retainersForbidden && "Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                        return;
                    }
                    String attachedLevel = attached.effectLevel().orElse(null);
                    for (CombatEffectDefinition def : card.definedCombatEffectDefinitions()) {
                        if (def.usableSteps().isEmpty() && def.autoAttachInCombat()
                                && (def.requiredEffectLevel().isEmpty()
                                || def.requiredEffectLevel().get().equalsIgnoreCase(attachedLevel))) {
                            promoteCarryover(game, combat, def.id(), combatantId,
                                    attached.id(), card.id(), attachedLevel);
                        }
                    }
                });
            }
        }
    }

    private static void promoteCarryover(
            Game game,
            CombatView combat,
            String combatEffectDefinitionId,
            UUID beneficiaryMinionId,
            UUID sourceCardId,
            String cardId,
            String effectLevel) {
        CombatEffectDefinition def = game.combatEffectDefinitions().byId(combatEffectDefinitionId);
        CombatEffectView promoted = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(def.id())
                .duration(def.duration())
                .usesRemaining(def.initialUses())
                .index(combat.nextEffectSequence())
                .subjectId(beneficiaryMinionId)
                .sourceCardId(sourceCardId)
                .cardId(cardId)
                .effectLevel(effectLevel)
                .build();
        combat.reconcile();
        def.onAttach(game, combat, promoted);
    }

    /**
     * Attaches a registered {@link CombatEffectDefinition} to this combat for {@code subjectId}.
     *
     * @param combatEffectDefinitionId registered combat effect definition ID, must not be null
     * @param subjectId                beneficiary combatant UUID, may be null
     * @param sourceCardId             originating entity UUID, may be null
     * @param cardId                   originating KRCG card ID, may be null
     */
    public void attachEffect(
            String combatEffectDefinitionId,
            UUID subjectId,
            UUID sourceCardId,
            String cardId) {
        promoteCarryover(game(), this, combatEffectDefinitionId, subjectId, sourceCardId, cardId, null);
    }

    @Override
    public PlayerView owner() {
        return game().getView(ownerId(), PlayerView.class);
    }

    @Override
    public PlayerView controller() {
        return game().getView(controllerId(), PlayerView.class);
    }

    /**
     * Returns the mandatory UUID of the acting minion initiating combat.
     *
     * @return acting minion UUID
     */
    public UUID actingMinionId() {
        return mandatoryId(Attributes.ACTING_MINION);
    }

    /**
     * Resolves and returns the mandatory acting {@link View}.
     *
     * @return acting minion view
     */
    public View actingMinion() {
        return game().getView(actingMinionId());
    }

    /**
     * Returns the mandatory UUID of the defending minion in combat.
     *
     * @return defending minion UUID
     */
    public UUID defendingMinionId() {
        return mandatoryId(Attributes.DEFENDING_MINION);
    }

    /**
     * Resolves and returns the mandatory defending {@link View}.
     *
     * @return defending minion view
     */
    public View defendingMinion() {
        return game().getView(defendingMinionId());
    }

    /**
     * Returns the mandatory UUID of the Methuselah controlling the acting minion.
     *
     * @return acting player UUID
     */
    public UUID actingPlayerId() {
        return mandatoryId(Attributes.ACTING_PLAYER);
    }

    /**
     * Resolves and returns the mandatory acting {@link PlayerView}.
     *
     * @return acting player view
     */
    public PlayerView actingPlayer() {
        return game().getView(actingPlayerId(), PlayerView.class);
    }

    /**
     * Returns the mandatory UUID of the Methuselah controlling the defending
     * minion.
     *
     * @return defending player UUID
     */
    public UUID defendingPlayerId() {
        return mandatoryId(Attributes.DEFENDING_PLAYER);
    }

    /**
     * Resolves and returns the mandatory defending {@link PlayerView}.
     *
     * @return defending player view
     */
    public PlayerView defendingPlayer() {
        return game().getView(defendingPlayerId(), PlayerView.class);
    }

    /**
     * Returns {@code true} if {@code minionId} is either the acting or defending
     * combatant.
     *
     * @param minionId candidate minion UUID, may be null
     * @return {@code true} if participating in this combat
     */
    public boolean isCombatant(UUID minionId) {
        return minionId != null && (actingMinionId().equals(minionId) || defendingMinionId().equals(minionId));
    }

    /**
     * Returns {@code true} if {@code minionId} is the acting minion.
     *
     * @param minionId candidate minion UUID, may be null
     * @return {@code true} if {@code minionId} equals {@link #actingMinionId()}
     */
    public boolean isActingMinion(UUID minionId) {
        return actingMinionId().equals(minionId);
    }

    /**
     * Returns {@code true} if {@code minionId} is the defending minion.
     *
     * @param minionId candidate minion UUID, may be null
     * @return {@code true} if {@code minionId} equals {@link #defendingMinionId()}
     */
    public boolean isDefendingMinion(UUID minionId) {
        return defendingMinionId().equals(minionId);
    }

    /**
     * Returns the UUID of the combatant opposing {@code minionId}.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return opposing minion UUID
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not in
     *                                        this combat
     */
    public UUID opposingMinionId(UUID minionId) {
        TraceContext context = TraceContext.of(this, "opposingMinionId")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        if (actingMinionId().equals(minionId)) {
            return defendingMinionId();
        }
        if (defendingMinionId().equals(minionId)) {
            return actingMinionId();
        }
        throw context.invalidArgument("Minion '${minionId}' is not a participant in combat").build();
    }

    /**
     * Returns the controller player UUID for the specified combatant minion.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return controller player UUID
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not in
     *                                        this combat
     */
    public UUID controllerOf(UUID minionId) {
        TraceContext context = TraceContext.of(this, "controllerOf")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        if (actingMinionId().equals(minionId)) {
            return actingPlayerId();
        }
        if (defendingMinionId().equals(minionId)) {
            return defendingPlayerId();
        }
        throw context.invalidArgument("Minion '${minionId}' is not a participant in combat").build();
    }

    /**
     * Returns the current 1-based combat round counter (default {@code 1}).
     *
     * @return round number
     */
    public int round() {
        return optionalInteger(Attributes.COMBAT_ROUND, 1);
    }

    /**
     * Returns the current {@link CombatStep} (default
     * {@link CombatStep#BEFORE_RANGE}).
     *
     * @return current combat step
     */
    public CombatStep step() {
        return optionalEnum(Attributes.COMBAT_STEP, CombatStep.class, CombatStep.BEFORE_RANGE);
    }

    /**
     * Updates {@link Attributes#COMBAT_STEP} and synchronizes
     * {@link GameView#currentWindow()}
     * to {@link CombatStep#window()}.
     *
     * @param step target combat step, must not be null
     * @throws EngineInvalidArgumentException if {@code step} is null
     */
    public void setStep(CombatStep step) {
        TraceContext.of(this, "setStep")
                .argument("step", step)
                .requireNonNull(step, "CombatStep is null");
        set(Attributes.COMBAT_STEP, step);
        game().view().setWindow(step.window());
        if (step == CombatStep.BEFORE_STRIKES || step == CombatStep.CHOOSE_STRIKES) {
            CombatStateSupport.spreadVampiricDiseaseIfClose(this);
        }
    }

    /**
     * Returns the current {@link CombatRange} (default {@link CombatRange#CLOSE}).
     *
     * @return current round engagement range
     */
    public CombatRange range() {
        return optionalEnum(Attributes.COMBAT_RANGE, CombatRange.class, CombatRange.CLOSE);
    }

    /**
     * Updates the current round engagement range.
     *
     * @param range target range, must not be null
     * @throws EngineInvalidArgumentException if {@code range} is null
     */
    public void setRange(CombatRange range) {
        TraceContext.of(this, "setRange")
                .argument("range", range)
                .requireNonNull(range, "CombatRange is null");
        set(Attributes.COMBAT_RANGE, range);
    }

    /**
     * Returns the number of consecutive impulse passes in the current step (default
     * {@code 0}).
     *
     * @return consecutive pass count
     */
    public int consecutivePasses() {
        return optionalInteger(Attributes.CONSECUTIVE_PASSES, 0);
    }

    /**
     * Returns the 0-based strike pass counter within the current round ({@code 0}
     * standard,
     * {@code 1+} additional strike pass).
     *
     * @return strike pass index
     */
    public int strikePass() {
        return optionalInteger(Attributes.STRIKE_PASS, 0);
    }

    /**
     * Increments and returns the next deterministic sequence index for attaching
     * {@link CombatEffectView}s.
     *
     * @return the prior sequence value reserved for the new effect
     */
    public int nextEffectSequence() {
        int current = optionalInteger(Attributes.EFFECT_SEQUENCE, 0);
        set(Attributes.EFFECT_SEQUENCE, current + 1);
        return current;
    }

    /**
     * Increments and returns the next monotonic damage packet ID within this
     * combat.
     *
     * @return unique non-negative packet identifier
     */
    public int nextDamageSequence() {
        int current = optionalInteger(Attributes.DAMAGE_SEQUENCE, 0);
        set(Attributes.DAMAGE_SEQUENCE, current + 1);
        return current;
    }

    /**
     * Returns {@code true} if the net press state indicates combat will continue
     * into another round.
     *
     * @return {@code true} when continuing
     */
    public boolean pressContinues() {
        return optionalBoolean(Attributes.PRESS_CONTINUES, false);
    }

    /**
     * Sets whether the net press outcome causes combat to continue to another
     * round.
     *
     * @param continues {@code true} to continue
     */
    public void setPressContinues(boolean continues) {
        set(Attributes.PRESS_CONTINUES, continues);
    }

    /**
     * Returns {@code true} if Strike: Combat Ends terminated combat.
     *
     * @return {@code true} if ended by Combat Ends
     */
    public boolean combatEndedByStrike() {
        return optionalBoolean(Attributes.COMBAT_ENDED_BY_STRIKE, false);
    }

    /**
     * Returns remaining additional strikes granted to {@code minionId} in the
     * current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return remaining additional strikes count ({@code >= 0})
     */
    public int additionalStrikes(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalInteger(Attributes.ACTING_ADDITIONAL_STRIKES, 0)
                : optionalInteger(Attributes.DEFENDING_ADDITIONAL_STRIKES, 0);
    }

    /**
     * Returns {@code true} if {@code minionId}'s current resolving strike is a
     * dodge.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} if dodging in the current strike resolution pass
     */
    public boolean hasDodged(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalBoolean(Attributes.ACTING_DODGED, false)
                : optionalBoolean(Attributes.DEFENDING_DODGED, false);
    }

    /**
     * Returns {@code true} if resolving Combat Ends should resume the suspended
     * parent action
     * in {@link net.vekn.vtes.enums.ActionState#BLOCKS_DECLINED}.
     *
     * @return {@code true} to continue parent action unblocked
     */
    public boolean continueActionAfterCombat() {
        return optionalBoolean(Attributes.CONTINUE_ACTION_AFTER_COMBAT, false);
    }

    /**
     * Sets whether the suspended parent action resumes unblocked when combat ends.
     *
     * @param continueAction {@code true} to resume unblocked
     */
    public void setContinueActionAfterCombat(boolean continueAction) {
        set(Attributes.CONTINUE_ACTION_AFTER_COMBAT, continueAction);
    }

    /**
     * Returns the optional UUID of the suspended parent {@link ActionView}.
     *
     * @return optional parent action UUID
     */
    public Optional<UUID> parentActionId() {
        return optionalId(Attributes.ACTION);
    }

    /**
     * Resolves and returns the optional suspended parent {@link ActionView} if
     * still present.
     *
     * @return optional parent action view
     */
    public Optional<ActionView> parentAction() {
        return parentActionId().flatMap(id -> game().views()
                .filter(v -> id.equals(v.id()))
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .findFirst());
    }

    /**
     * Returns the optional UUID of the Methuselah holding combat impulse.
     *
     * @return optional impulse player UUID
     */
    public Optional<UUID> impulsePlayerId() {
        return optionalId(Attributes.IMPULSE_PLAYER);
    }

    /**
     * Sets the Methuselah currently holding combat impulse.
     *
     * @param playerId player UUID holding impulse, must not be null
     */
    public void setImpulsePlayer(UUID playerId) {
        TraceContext.of(this, "setImpulsePlayer")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "playerId is null");
        set(Attributes.IMPULSE_PLAYER, playerId);
    }

    /**
     * Clears {@link Attributes#IMPULSE_PLAYER}.
     */
    public void clearImpulsePlayer() {
        optionalId(Attributes.IMPULSE_PLAYER).ifPresent(ignored -> {
            getEntity().set(Attributes.IMPULSE_PLAYER, null);
            markDirty();
        });
    }

    /**
     * Returns the optional UUID of the last minion to use a maneuver in the current
     * round.
     *
     * @return optional last maneuvering minion UUID
     */
    public Optional<UUID> lastManeuverMinionId() {
        return optionalId(Attributes.LAST_MANEUVER_MINION);
    }

    /**
     * Returns the optional UUID of the last minion to use a press in the current
     * round.
     *
     * @return optional last pressing minion UUID
     */
    public Optional<UUID> lastPressMinionId() {
        return optionalId(Attributes.LAST_PRESS_MINION);
    }

    /**
     * Returns the optional {@link CombatStep} to resume once damage resolution
     * completes.
     *
     * @return optional return combat step
     */
    public Optional<CombatStep> returnCombatStep() {
        return optionalEnum(Attributes.RETURN_COMBAT_STEP, CombatStep.class);
    }

    /**
     * Returns the acting minion's declared strike for the current strike pass, if
     * recorded.
     *
     * @return optional declared strike
     */
    public Optional<DeclaredStrike> actingDeclaredStrike() {
        return optionalString(Attributes.ACTING_DECLARED_STRIKE).map(DeclaredStrike::decode);
    }

    /**
     * Returns the defending minion's declared strike for the current strike pass,
     * if recorded.
     *
     * @return optional declared strike
     */
    public Optional<DeclaredStrike> defendingDeclaredStrike() {
        return optionalString(Attributes.DEFENDING_DECLARED_STRIKE).map(DeclaredStrike::decode);
    }

    /**
     * Records a declared strike for the specified combatant minion.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @param strike   declared strike, must not be null
     * @throws EngineInvalidArgumentException if {@code minionId} or {@code strike}
     *                                        is null, or minion is not in combat
     */
    public void setDeclaredStrike(UUID minionId, DeclaredStrike strike) {
        TraceContext context = TraceContext.of(this, "setDeclaredStrike")
                .argument("minionId", minionId)
                .argument("strike", strike)
                .requireNonNull(minionId, "minionId is null")
                .requireNonNull(strike, "DeclaredStrike is null");
        if (actingMinionId().equals(minionId)) {
            set(Attributes.ACTING_DECLARED_STRIKE, strike.encode());
        } else if (defendingMinionId().equals(minionId)) {
            set(Attributes.DEFENDING_DECLARED_STRIKE, strike.encode());
        } else {
            throw context.invalidArgument("Minion '${minionId}' is not a combatant").build();
        }
    }

    /**
     * Clears both declared strikes after completing a strike resolution pass.
     */
    public void clearDeclaredStrikes() {
        getEntity().set(Attributes.ACTING_DECLARED_STRIKE, null);
        getEntity().set(Attributes.DEFENDING_DECLARED_STRIKE, null);
        markDirty();
    }

    /**
     * Returns the optional card UUID queued to start a chained combat at end of
     * combat.
     *
     * @return optional chained combat card UUID
     */
    public Optional<UUID> chainedCombatCardId() {
        return optionalId(Attributes.CHAINED_COMBAT_CARD);
    }

    /**
     * Returns all pending {@link DamagePacket}s awaiting prevention and mending.
     *
     * @return unmodifiable list of pending damage packets
     */
    public List<DamagePacket> pendingDamagePackets() {
        return DamagePacket.decodeList(optionalString(Attributes.PENDING_DAMAGE_PACKETS).orElse(""));
    }

    /**
     * Appends a new {@link DamagePacket} to
     * {@link Attributes#PENDING_DAMAGE_PACKETS}.
     *
     * @param packet damage packet to add, must not be null
     */
    public void addPendingDamagePacket(DamagePacket packet) {
        TraceContext.of(this, "addPendingDamagePacket")
                .argument("packet", packet)
                .requireNonNull(packet, "DamagePacket is null");
        DamagePacket effectivePacket = CombatStateSupport.normalizeAndFilterPendingDamagePacket(this, packet);
        if (effectivePacket == null) {
            return;
        }
        List<DamagePacket> updated = new ArrayList<>(pendingDamagePackets());
        updated.add(effectivePacket);
        set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
        String logKind = effectivePacket.sourceKind().isEnvironmental()
                ? "ENVIRONMENTAL_DAMAGE"
                : "DAMAGE";
        String targetLabel = combatantDisplayName(effectivePacket.targetMinionId());
        recordCombatLog(
                logKind,
                effectivePacket.sourceEntityId(),
                targetLabel + " takes " + effectivePacket.initialAmount() + " "
                        + effectivePacket.damageType().name().toLowerCase() + " damage ("
                        + effectivePacket.sourceKind().name().toLowerCase() + ")");
    }

    boolean isDeclaredRangedStrike(UUID minionId) {
        DeclaredStrike declared = declaredStrike(minionId).orElse(null);
        if (declared == null) {
            return false;
        }
        if (declared.kind() == StrikeKind.WEAPON_STRIKE && declared.weaponCardId() != null) {
            return findViewById(declared.weaponCardId())
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.strike().allowedRanges().contains(CombatRange.LONG))
                    .orElse(false);
        }
        return resolveStrikeDefinition(minionId, declared.sourceCardId(), declared.strikeDefinitionId())
                .map(def -> def.allowedRanges().contains(CombatRange.LONG))
                .orElse(false);
    }

    /**
     * Replaces an existing {@link DamagePacket} matching
     * {@code updatedPacket.packetId()}.
     *
     * @param updatedPacket updated damage packet, must not be null
     * @throws EngineInvalidArgumentException if no packet with
     *                                        {@code updatedPacket.packetId()}
     *                                        exists
     */
    public void updateDamagePacket(DamagePacket updatedPacket) {
        TraceContext context = TraceContext.of(this, "updateDamagePacket")
                .argument("updatedPacket", updatedPacket)
                .requireNonNull(updatedPacket, "DamagePacket is null");
        List<DamagePacket> packets = new ArrayList<>(pendingDamagePackets());
        boolean replaced = false;
        for (int i = 0; i < packets.size(); i++) {
            if (packets.get(i).packetId() == updatedPacket.packetId()) {
                packets.set(i, updatedPacket);
                replaced = true;
                break;
            }
        }
        boolean found = replaced;
        context.require(() -> found, "Unknown damage packet ID");
        set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(packets));
    }

    /**
     * Clears all pending damage packets after mending completes.
     */
    public void clearPendingDamagePackets() {
        set(Attributes.PENDING_DAMAGE_PACKETS, "");
    }

    /**
     * Returns {@code true} if at least one pending damage packet still has
     * {@code remaining() > 0}.
     *
     * @return {@code true} if unprevented damage remains
     */
    public boolean hasUnpreventedDamage() {
        return pendingDamagePackets().stream().anyMatch(packet -> packet.remaining() > 0);
    }

    /**
     * Returns the insertion-ordered map of minions scheduled to transition out of
     * {@link Region#READY}
     * at end of combat.
     *
     * @return unmodifiable map keyed by minion UUID
     */
    public Map<UUID, PendingRegionChange> pendingRegionChanges() {
        return PendingRegionChange.decodeMap(optionalString(Attributes.PENDING_REGION_CHANGES).orElse(""));
    }

    /**
     * Records or updates a pending end-of-combat region transition for a minion.
     * Recording
     * {@link Region#ASH_HEAP} supersedes any prior non-burn transition for that
     * minion.
     *
     * @param change pending region change to record, must not be null
     */
    public void recordPendingRegionChange(PendingRegionChange change) {
        TraceContext.of(this, "recordPendingRegionChange")
                .argument("change", change)
                .requireNonNull(change, "PendingRegionChange is null");
        Map<UUID, PendingRegionChange> map = new LinkedHashMap<>(pendingRegionChanges());
        map.put(change.minionId(), change);
        set(Attributes.PENDING_REGION_CHANGES, PendingRegionChange.encodeMap(map));
        if (change.targetRegion() == Region.ASH_HEAP && isCombatant(change.minionId())) {
            findViewById(change.minionId()).ifPresent(burned -> {
                UUID burnerId = opposingMinionId(change.minionId());
                UUID prevCtrl = burned.optionalControllerId().orElse(null);
                int cap = burned.integerValue(Attributes.CAPACITY, 0).value();
                boolean isVamp = net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), burned);
                recordBurnedMinionInfo(this, burned.id(), prevCtrl, cap, isVamp, burnerId);
                parentAction().ifPresent(action -> {
                    recordBurnedMinionInfo(action, burned.id(), prevCtrl, cap, isVamp, burnerId);
                    action.set("burnedInCombat", true);
                });
            });
        }
    }

    private static void recordBurnedMinionInfo(
            View targetView, UUID burnedId, UUID prevControllerId, int capacity, boolean isVampire, UUID burnerId) {
        if (targetView == null || burnedId == null) {
            return;
        }
        targetView.set(Attributes.BURNED_MINION_ID, burnedId);
        if (prevControllerId != null) {
            targetView.set(Attributes.BURNED_MINION_CONTROLLER, prevControllerId);
        }
        targetView.set(Attributes.BURNED_MINION_CAPACITY, capacity);
        targetView.set(Attributes.BURNED_MINION_IS_VAMPIRE, isVampire);
        if (burnerId != null) {
            targetView.set(Attributes.BURNED_BY_MINION, burnerId);
        }
    }

    /**
     * Removes any queued pending end-of-combat region transition for {@code minionId}.
     *
     * @param minionId minion UUID, may be null
     */
    public void removePendingRegionChange(UUID minionId) {
        if (minionId == null) {
            return;
        }
        Map<UUID, PendingRegionChange> map = new LinkedHashMap<>(pendingRegionChanges());
        if (map.remove(minionId) != null) {
            set(Attributes.PENDING_REGION_CHANGES, PendingRegionChange.encodeMap(map));
        }
    }

    /**
     * Defers {@code minionId}'s pending torpor transition until the end of this
     * combat ({@code Undead Persistence [for]}), clearing its active torpor
     * transition while keeping it wounded for aggravated damage burn checks.
     *
     * @param minionId combatant vampire UUID, must not be null
     */
    public void applyUndeadPersistence(UUID minionId) {
        applyUndeadPersistence(minionId, true);
    }

    /**
     * Marks {@code minionId} as having torpor deferred until the end of this combat
     * ({@code Undead Persistence [for]} with 3-round stalemate rule, or {@code Undying Tenacity [for]}
     * without stalemate), clearing its active torpor transition while keeping it wounded for
     * aggravated damage burn checks.
     *
     * @param minionId            combatant vampire UUID, must not be null
     * @param withStalemateClause {@code true} to enable the 3-round no-card-played stalemate rule
     */
    public void applyUndeadPersistence(UUID minionId, boolean withStalemateClause) {
        Objects.requireNonNull(minionId, "minionId is null");
        removePendingRegionChange(minionId);
        String key = isActingMinion(minionId)
                ? Attributes.ACTING_UNDEAD_PERSISTENCE
                : Attributes.DEFENDING_UNDEAD_PERSISTENCE;
        set(key, true);
        if (withStalemateClause) {
            set(Attributes.UNDEAD_PERSISTENCE_STALEMATE, true);
        }
    }

    /**
     * Returns {@code true} if {@code minionId} has {@code Undead Persistence [for]}
     * deferring its torpor transition until the end of this combat.
     *
     * @param minionId minion UUID, may be null
     * @return {@code true} when Undead Persistence is active on {@code minionId}
     */
    public boolean hasUndeadPersistence(UUID minionId) {
        if (minionId == null || !isCombatant(minionId)) {
            return false;
        }
        String key = isActingMinion(minionId)
                ? Attributes.ACTING_UNDEAD_PERSISTENCE
                : Attributes.DEFENDING_UNDEAD_PERSISTENCE;
        return optionalBoolean(key, false);
    }

    /**
     * Returns {@code true} if either combatant has {@code Undead Persistence [for]}
     * active during this combat.
     *
     * @return {@code true} when either combatant has deferred torpor
     */
    public boolean hasAnyUndeadPersistence() {
        return optionalBoolean(Attributes.ACTING_UNDEAD_PERSISTENCE, false)
                || optionalBoolean(Attributes.DEFENDING_UNDEAD_PERSISTENCE, false);
    }

    /**
     * Records that a card was played during this combat, resetting the
     * no-card-played stalemate counter and resetting any in-play {@code Trap}
     * counters back to {@code 3}.
     *
     * @param playedCardId entity UUID of the card played, may be null
     */
    public void recordCardPlayedInCombat(UUID playedCardId) {
        set(Attributes.CARD_PLAYED_THIS_ROUND, true);
        set(Attributes.ROUNDS_WITHOUT_CARD_PLAYED, 0);
        for (CombatEffectView effect : attachedEffects()) {
            String defId = effect.definition().id();
            if ("102012:trap".equals(defId) || "100408:ani".equals(defId) || "100408:ANI".equals(defId)) {
                effect.sourceCardId()
                        .filter(id -> !id.equals(playedCardId))
                        .flatMap(this::findViewById)
                        .filter(View::isInPlay)
                        .ifPresent(counterCard -> counterCard.set(Attributes.COUNTERS, 3));
            }
        }
    }

    /**
     * Returns the queued {@link PendingRegionChange} for {@code minionId}, if any.
     *
     * @param minionId minion UUID, may be null
     * @return optional pending region change
     */
    public Optional<PendingRegionChange> pendingRegionChange(UUID minionId) {
        if (minionId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(pendingRegionChanges().get(minionId));
    }

    /**
     * Returns {@code true} if {@code minionId} is queued to enter
     * {@link Region#TORPOR} at end of combat.
     *
     * @param minionId minion UUID, may be null
     * @return {@code true} when marked for torpor
     */
    public boolean isGoingToTorpor(UUID minionId) {
        return pendingRegionChange(minionId)
                .map(c -> c.targetRegion() == Region.TORPOR)
                .orElse(false);
    }

    /**
     * Returns {@code true} if {@code minionId} is queued to enter
     * {@link Region#INCAPACITATED} at end of combat.
     *
     * @param minionId minion UUID, may be null
     * @return {@code true} when an Imbued minion is marked incapacitated
     */
    public boolean isBeingIncapacitated(UUID minionId) {
        return pendingRegionChange(minionId)
                .map(c -> c.targetRegion() == Region.INCAPACITATED)
                .orElse(false);
    }

    /**
     * Returns {@code true} if {@code minionId} is queued to be burned to
     * {@link Region#ASH_HEAP} at end of combat.
     *
     * @param minionId minion UUID, may be null
     * @return {@code true} when marked for burning
     */
    public boolean isBeingBurned(UUID minionId) {
        return pendingRegionChange(minionId)
                .map(c -> c.targetRegion() == Region.ASH_HEAP)
                .orElse(false);
    }

    /**
     * Returns {@code true} if {@code minionId} is pending any exit from
     * {@link Region#READY}
     * ({@code TORPOR}, {@code INCAPACITATED}, or {@code ASH_HEAP}).
     *
     * @param minionId minion UUID, may be null
     * @return {@code true} when pending region change exists
     */
    public boolean isLeavingReadyRegion(UUID minionId) {
        return pendingRegionChange(minionId).isPresent();
    }

    /**
     * Records a once-per-combat usage token for this encounter.
     *
     * @param token usage token, must not be blank
     */
    public void markCombatUsedAction(String token) {
        addToken(Attributes.COMBAT_USED_ACTIONS, token);
    }

    /**
     * Returns {@code true} if {@code token} was already used in this combat.
     *
     * @param token usage token, may be null
     * @return {@code true} if present in combat-scoped usage tracking
     */
    public boolean hasCombatUsedAction(String token) {
        return token != null && readTokens(Attributes.COMBAT_USED_ACTIONS).contains(token);
    }

    /**
     * Records a once-per-round usage token cleared at
     * {@link CombatStep#END_OF_ROUND}.
     *
     * @param token usage token, must not be blank
     */
    public void markRoundUsedAction(String token) {
        addToken(Attributes.COMBAT_ROUND_USED_ACTIONS, token);
    }

    /**
     * Returns {@code true} if {@code token} was already used in the current round.
     *
     * @param token usage token, may be null
     * @return {@code true} if present in round-scoped usage tracking
     */
    public boolean hasRoundUsedAction(String token) {
        return token != null && readTokens(Attributes.COMBAT_ROUND_USED_ACTIONS).contains(token);
    }

    /**
     * Records an equipped weapon UUID as already used to strike in the current
     * round.
     *
     * @param weaponId weapon entity UUID, must not be null
     */
    public void markWeaponUsedThisRound(UUID weaponId) {
        Objects.requireNonNull(weaponId, "weaponId is null");
        addToken(Attributes.USED_WEAPONS_ROUND, weaponId.toString());
    }

    /**
     * Returns {@code true} if {@code weaponId} has already been used to strike this
     * round.
     *
     * @param weaponId weapon entity UUID, may be null
     * @return {@code true} if already struck with this round
     */
    public boolean hasUsedWeaponThisRound(UUID weaponId) {
        return weaponId != null && readTokens(Attributes.USED_WEAPONS_ROUND).contains(weaponId.toString());
    }

    /**
     * Records an equipped weapon UUID as already used to strike during this combat.
     *
     * @param weaponId weapon entity UUID, must not be null
     */
    public void markWeaponUsedThisCombat(UUID weaponId) {
        Objects.requireNonNull(weaponId, "weaponId is null");
        addToken(Attributes.USED_WEAPONS_COMBAT, weaponId.toString());
    }

    /**
     * Returns {@code true} if {@code weaponId} has already been used to strike during
     * this combat.
     *
     * @param weaponId weapon entity UUID, may be null
     * @return {@code true} if already struck with during this combat
     */
    public boolean hasUsedWeaponThisCombat(UUID weaponId) {
        return weaponId != null && readTokens(Attributes.USED_WEAPONS_COMBAT).contains(weaponId.toString());
    }

    /**
     * Increments the round-scoped blood-lost-to-damage counter for
     * {@code minionId}.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @param amount   non-negative blood points burned directly to damage
     */
    public void recordBloodLostToDamage(UUID minionId, int amount) {
        if (amount <= 0) {
            return;
        }
        String key = isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_ROUND
                : Attributes.DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND;
        set(key, optionalInteger(key, 0) + amount);
        CombatStateSupport.recordCombatBloodLostToDamage(this, minionId, amount);
    }

    /**
     * Returns cumulative blood or life lost to damage by {@code minionId} across the entire combat.
     *
     * @param minionId acting or defending minion UUID, may be null
     * @return cumulative blood/life lost to damage this combat
     */
    public int bloodLostToDamageThisCombat(UUID minionId) {
        return CombatStateSupport.bloodLostToDamageThisCombat(this, minionId);
    }

    /**
     * Returns {@code true} if an opposing combat effect forbids {@code minionId} from playing grapple
     * cards (e.g., {@code Immense Size} {@code 100958}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when grapple card plays are forbidden
     */
    public boolean isGrappleCardForbidden(UUID minionId) {
        return CombatStateSupport.isGrappleCardForbidden(this, minionId);
    }

    /**
     * Returns the number of strikes declared with {@code gunId} so far in this combat
     * (used by {@code Glaser Rounds} {@code 100836} per {@code [RTR 19941109]}).
     *
     * @param gunId gun equipment entity UUID, may be null
     * @return number of strikes declared with {@code gunId} this combat
     */
    public int gunStrikeCountThisCombat(UUID gunId) {
        return CombatStateSupport.gunStrikeCountThisCombat(this, gunId);
    }

    /**
     * Returns the weapon entity UUID last declared by {@code minionId} in the current strike pass,
     * preserved into {@link CombatStep#DAMAGE_RESOLUTION} for effects such as
     * {@code King of the Mountain [for]} ({@code 101057}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return optional weapon entity UUID
     */
    public Optional<UUID> lastDeclaredWeaponId(UUID minionId) {
        if (minionId == null || !isCombatant(minionId)) {
            return Optional.empty();
        }
        return optionalId(isActingMinion(minionId)
                ? Attributes.LAST_DECLARED_ACTING_WEAPON
                : Attributes.LAST_DECLARED_DEFENDING_WEAPON);
    }

    /**
     * Schedules a next-round range lock ({@link CombatRange#CLOSE} or {@link CombatRange#LONG})
     * applied at the start of the next combat round after round trackers clear.
     *
     * @param range              target range for the next round, must not be null
     * @param skipDetermineRange {@code true} to also set {@link Attributes#RANGE_SET_THIS_ROUND}
     *                           and skip {@link CombatStep#DETERMINE_RANGE}
     */
    public void setNextRoundRangeLock(CombatRange range, boolean skipDetermineRange) {
        set(Attributes.NEXT_ROUND_RANGE_LOCK, Objects.requireNonNull(range, "range is null").name());
        if (skipDetermineRange) {
            set(Attributes.NEXT_ROUND_SKIP_DETERMINE_RANGE, true);
        }
    }

    /**
     * Returns blood lost specifically to damage by {@code minionId} during the
     * current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return blood points lost to damage this round
     */
    public int bloodLostToDamageThisRound(UUID minionId) {
        String key = isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_ROUND
                : Attributes.DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND;
        return optionalInteger(key, 0);
    }

    /**
     * Increments total unprevented damage inflicted on {@code minionId} during the
     * current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @param amount   non-negative damage points inflicted
     */
    public void recordDamageInflicted(UUID minionId, int amount) {
        recordDamageInflicted(minionId, amount, false);
    }

    void recordDamageInflicted(UUID minionId, int amount, boolean handDamage) {
        if (amount <= 0) {
            return;
        }
        String key = isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? Attributes.ACTING_DAMAGE_INFLICTED_ROUND
                : Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND;
        set(key, optionalInteger(key, 0) + amount);
        UUID inflictorId = isActingMinion(minionId) ? defendingMinionId() : actingMinionId();
        View target = findViewById(minionId).orElse(null);
        if (target != null) {
            addMasochismRushCounters(game(), target, amount);
            TriggerContext dmgCtx = TriggerContext.combatDamageInflicted(
                    id(), inflictorId, target.id(), amount, handDamage);
            game().view().fireTriggersNow(dmgCtx);
        }
    }

    /**
     * Returns total unprevented damage inflicted on {@code minionId} during the
     * current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return unprevented damage points inflicted this round
     */
    public int damageInflictedThisRound(UUID minionId) {
        String key = isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? Attributes.ACTING_DAMAGE_INFLICTED_ROUND
                : Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND;
        return optionalInteger(key, 0);
    }

    /**
     * Returns total unprevented damage inflicted on {@code minionId} during the
     * previous round of this combat ({@code 0} on round 1).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return unprevented damage points inflicted in the previous round
     */
    public int damageInflictedPrevRound(UUID minionId) {
        String key = isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? Attributes.ACTING_DAMAGE_INFLICTED_PREV_ROUND
                : Attributes.DEFENDING_DAMAGE_INFLICTED_PREV_ROUND;
        return optionalInteger(key, 0);
    }

    /**
     * Returns the final {@link CombatRange} of the previous round of this combat, or
     * {@link Optional#empty()} during round 1.
     *
     * @return previous round's final combat range
     */
    public Optional<CombatRange> prevRoundRange() {
        return Optional.ofNullable(optionalEnum(Attributes.PREV_ROUND_RANGE, CombatRange.class, null));
    }

    /**
     * Evaluates the effective combat strength of {@code minionId}, combining its
     * minion strength
     * (base card/entity strength plus equipment/card attribute effects) with
     * combat-attached
     * strength deltas targeting {@code minionId}, clamped at {@code >= 0}.
     *
     * @param minionId combatant minion UUID, must not be null
     * @return non-negative evaluated strength
     */
    public int effectiveStrength(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        if (optionalBoolean(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, false)) {
            String snapKey = isActingMinion(minionId) ? "snapshotStrengthActing" : "snapshotStrengthDefending";
            Optional<Integer> snapped = optionalInteger(snapKey);
            if (snapped.isPresent()) {
                return snapped.get();
            }
        }
        View minion = game().getView(minionId);
        int cardBase = minion.optionalCard()
                .map(card -> card.get(Card.STRENGTH))
                .filter(raw -> !raw.isBlank())
                .map(Integer::parseInt)
                .orElse(1);
        int baseStrength = Math.max(0, minion.integerValue(Attributes.STRENGTH, cardBase).value());
        int attrStrengthDelta = baseStrength - cardBase;
        Optional<Integer> modBaseReset = CombatModifier.baseStrengthReset(game(), this, minion);
        if (modBaseReset.isPresent()) {
            baseStrength = modBaseReset.get() + attrStrengthDelta;
        }
        Integer baseOverride = null;
        int delta = 0;
        for (CombatEffectView effectView : attachedEffects()) {
            UUID subjectId = effectView.subjectId().orElse(null);
            if (subjectId == null || minionId.equals(subjectId)) {
                Optional<Integer> overrideOpt = effectView.definition().baseStrengthOverride();
                if (overrideOpt.isPresent()) {
                    baseOverride = baseOverride == null
                            ? overrideOpt.get()
                            : Math.max(baseOverride, overrideOpt.get());
                }
                for (AttributeEffect effect : effectView.definition().attributeEffects()) {
                    if (Attributes.STRENGTH.equals(effect.attribute())
                            && effect.test(effectView, minion)) {
                        String applied = effect.alter(effectView, Value.of(String.valueOf(delta))).value();
                        delta = Integer.parseInt(applied);
                    }
                }
                delta += effectView.optionalInteger(Attributes.STRIKE_STRENGTH_BONUS, 0);
            }
        }
        if (baseOverride != null) {
            baseStrength = baseOverride;
        }
        UUID opponentId = isActingMinion(minionId) ? defendingMinionId() : actingMinionId();
        View opponent = opponentId != null ? findViewById(opponentId).orElse(null) : null;
        delta += CombatModifier.strengthDelta(game(), this, minion, opponent);
        delta += minion.optionalInteger(Attributes.DONATE_STRENGTH_BONUS, 0);
        delta += game().view().currentAction().map(a -> a.actionStrengthBonus(minionId)).orElse(0);
        delta -= CombatStateSupport.actionStrengthPenalty(this, minionId);
        return Math.max(0, baseStrength + delta);
    }

    /**
     * Clears round-scoped trackers, strikes, and counters when transitioning to a
     * new round.
     */
    public void clearRoundTrackers() {
        set(Attributes.COMBAT_ROUND_USED_ACTIONS, "");
        set(Attributes.ROUND_PLAYED_CARDS, "");
        set(Attributes.ROUND_PLAYED_MODES, "");
        set(Attributes.STRIKE_PASS_PLAYED_CARDS, "");
        set(Attributes.HAND_DAMAGE_INFLICTED_PASS_ACTING, false);
        set(Attributes.HAND_DAMAGE_INFLICTED_PASS_DEFENDING, false);
        getEntity().set(Attributes.SCORPIONS_TOUCH_PENDING_ATTACH, null);
        getEntity().set(Attributes.WITHERING_PENDING_ATTACH, null);
        set(Attributes.WEATHER_CONTROL_ENQUEUED_ROUND, false);
        getEntity().set(Attributes.PAID_PREVENTION_GRANTS_STEP, null);
        getEntity().set(Attributes.STEP_ACTIVE_PREVENTION_GRANTS, null);
        set(Attributes.USED_WEAPONS_ROUND, "");
        set(Attributes.STRIKE_PASS, 0);
        set(Attributes.PRESS_CONTINUES, false);
        set(Attributes.END_COMBAT_AFTER_STRIKE_RESOLVED, false);
        set(Attributes.ACTING_OPPOSING_STRIKE_DAMAGE_ROUND, 0);
        set(Attributes.DEFENDING_OPPOSING_STRIKE_DAMAGE_ROUND, 0);
        set(Attributes.SUPPRESSED_WEAPON_IDS_ROUND, "");
        clearRoundPreventionBudgets();
        getEntity().set(Attributes.PENDING_BONECRAFT_ATTACH, null);
        getEntity().set(Attributes.BROTHERS_BLOOD_MEND_BUDGET, null);
        set(Attributes.ACTING_ADDITIONAL_STRIKES, 0);
        set(Attributes.DEFENDING_ADDITIONAL_STRIKES, 0);
        set(Attributes.ACTING_ADDITIONAL_STRIKES_GAINED_ROUND, 0);
        set(Attributes.DEFENDING_ADDITIONAL_STRIKES_GAINED_ROUND, 0);
        set(Attributes.ACTING_LIMITED_ADDITIONAL_STRIKE_USED, false);
        set(Attributes.DEFENDING_LIMITED_ADDITIONAL_STRIKE_USED, false);
        set(Attributes.ACTING_DODGED, false);
        set(Attributes.DEFENDING_DODGED, false);
        set(Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_ROUND, 0);
        set(Attributes.DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND, 0);
        set(Attributes.ACTING_DAMAGE_INFLICTED_PREV_ROUND, optionalInteger(Attributes.ACTING_DAMAGE_INFLICTED_ROUND, 0));
        set(Attributes.DEFENDING_DAMAGE_INFLICTED_PREV_ROUND, optionalInteger(Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND, 0));
        set(Attributes.ACTING_DAMAGE_INFLICTED_ROUND, 0);
        set(Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND, 0);
        set(Attributes.ACTING_RAW_STRIKE_NORMAL_ROUND, 0);
        set(Attributes.DEFENDING_RAW_STRIKE_NORMAL_ROUND, 0);
        set(Attributes.ACTING_RAW_STRIKE_AGG_ROUND, 0);
        set(Attributes.DEFENDING_RAW_STRIKE_AGG_ROUND, 0);
        set(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING, false);
        set(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, false);
        set(Attributes.ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false);
        set(Attributes.DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false);
        set(Attributes.MARIEL_DAMAGE_AFTER_COMBAT, false);
        getEntity().set(Attributes.LAST_MANEUVER_MINION, null);
        getEntity().set(Attributes.LAST_MANEUVER_SOURCE, null);
        getEntity().set(Attributes.POUNCE_FIRST_STRIKE_CANCELED_MINION, null);
        getEntity().set(Attributes.LAST_PRESS_MINION, null);
        getEntity().set(Attributes.ACTING_COMMITTED_STRIKE_SOURCE, null);
        getEntity().set(Attributes.DEFENDING_COMMITTED_STRIKE_SOURCE, null);
        getEntity().set(Attributes.RANGE_SET_THIS_ROUND, null);
        getEntity().set(Attributes.RETURN_COMBAT_STEP, null);
        getEntity().set(Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, null);
        getEntity().set(Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, null);
        getEntity().set(Attributes.ANTICIPATION_WEAPON, null);
        getEntity().set(Attributes.KISS_OF_CATHARI_STUN_TARGET, null);
        set(Attributes.VALERIUS_THA_STRUCK, false);
        getEntity().set(Attributes.VALERIUS_THA_ONLY_STRIKE, null);
        set(Attributes.ACTING_CANNOT_PRESS_ROUND, false);
        set(Attributes.DEFENDING_CANNOT_PRESS_ROUND, false);
        clearDeclaredStrikes();
    }

    /**
     * Removes all attached {@link CombatEffectView} entities whose
     * {@link CombatEffectView#duration()}
     * matches {@code duration}.
     *
     * @param duration target lifetime duration to remove, must not be null
     */
    public void removeEffectsByDuration(CombatEffectDuration duration) {
        Objects.requireNonNull(duration, "CombatEffectDuration is null");
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if (effect.duration() == duration) {
                game().removeEntity(effect.id());
            }
        }
    }

    /**
     * Handles a Methuselah being ousted while this combat is active: if either
     * combatant is
     * controlled by {@code oustedPlayerId}, clears impulse, disables round
     * continuation, and moves
     * combat immediately to {@link CombatStep#END_OF_COMBAT}.
     *
     * @param oustedPlayerId UUID of the newly ousted player, must not be null
     */
    public void handlePlayerOusted(UUID oustedPlayerId) {
        Objects.requireNonNull(oustedPlayerId, "oustedPlayerId is null");
        if (actingPlayerId().equals(oustedPlayerId) || defendingPlayerId().equals(oustedPlayerId)) {
            clearImpulsePlayer();
            setPressContinues(false);
            setStep(CombatStep.END_OF_COMBAT);
        }
    }

    /**
     * Returns {@code true} if {@code step} uses alternating Methuselah impulses
     * driven by
     * {@link net.vekn.vtes.messages.PassCombatImpulse}.
     *
     * @param step combat step to test, may be null
     * @return {@code true} for interactive impulse steps; {@code false} for
     * {@link CombatStep#CHOOSE_STRIKES},
     * {@link CombatStep#RESOLVE_STRIKES}, or {@code null}
     */
    public boolean isInteractiveImpulseStep(CombatStep step) {
        if (step == null) {
            return false;
        }
        return switch (step) {
            case BEFORE_RANGE, DETERMINE_RANGE, BEFORE_STRIKES, DAMAGE_RESOLUTION,
                 GAIN_ADDITIONAL_STRIKE, PRESS, END_OF_ROUND, END_OF_COMBAT -> true;
            case CHOOSE_STRIKES, RESOLVE_STRIKES -> false;
        };
    }

    /**
     * Returns the combatant minion UUID controlled by {@code playerId}.
     *
     * @param playerId acting or defending Methuselah player UUID, must not be null
     * @return the combatant minion UUID
     * @throws EngineInvalidArgumentException if {@code playerId} is null or not a
     *                                        participant player
     */
    public UUID combatantForPlayer(UUID playerId) {
        TraceContext context = TraceContext.of(this, "combatantForPlayer")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null");
        if (actingPlayerId().equals(playerId)) {
            return actingMinionId();
        }
        if (defendingPlayerId().equals(playerId)) {
            return defendingMinionId();
        }
        throw context.invalidArgument("Player '${playerId}' is not a participant in combat").build();
    }

    /**
     * Returns the Methuselah player UUID opposing {@code playerId} in this combat.
     *
     * @param playerId acting or defending Methuselah player UUID, must not be null
     * @return the opposing Methuselah player UUID
     * @throws EngineInvalidArgumentException if {@code playerId} is null or not a
     *                                        participant player
     */
    public UUID opposingPlayerId(UUID playerId) {
        TraceContext context = TraceContext.of(this, "opposingPlayerId")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null");
        if (actingPlayerId().equals(playerId)) {
            return defendingPlayerId();
        }
        if (defendingPlayerId().equals(playerId)) {
            return actingPlayerId();
        }
        throw context.invalidArgument("Player '${playerId}' is not a participant in combat").build();
    }

    /**
     * Increments remaining additional strikes for {@code minionId} during the
     * current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @param count    non-negative number of additional strikes to add
     * @throws EngineInvalidArgumentException if {@code minionId} is null, not in
     *                                        combat, or {@code count < 0}
     */
    public void addAdditionalStrikes(UUID minionId, int count) {
        TraceContext context = TraceContext.of(this, "addAdditionalStrikes")
                .argument("minionId", minionId)
                .argument("count", count)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> count >= 0, "Additional strike count must be non-negative");
        context.require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        if (count == 0) {
            return;
        }
        String key = isActingMinion(minionId)
                ? Attributes.ACTING_ADDITIONAL_STRIKES
                : Attributes.DEFENDING_ADDITIONAL_STRIKES;
        set(key, optionalInteger(key, 0) + count);
        String gainedKey = isActingMinion(minionId)
                ? Attributes.ACTING_ADDITIONAL_STRIKES_GAINED_ROUND
                : Attributes.DEFENDING_ADDITIONAL_STRIKES_GAINED_ROUND;
        set(gainedKey, optionalInteger(gainedKey, 0) + count);
    }

    /**
     * Returns the total number of additional strikes gained by {@code minionId} in
     * the current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return additional strikes gained this round ({@code >= 0})
     */
    public int additionalStrikesGainedRound(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalInteger(Attributes.ACTING_ADDITIONAL_STRIKES_GAINED_ROUND, 0)
                : optionalInteger(Attributes.DEFENDING_ADDITIONAL_STRIKES_GAINED_ROUND, 0);
    }

    /**
     * Returns {@code true} if {@code minionId} has already gained a limited
     * additional strike this round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} when a limited additional strike has already been used
     * this round
     */
    public boolean limitedAdditionalStrikeUsed(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalBoolean(Attributes.ACTING_LIMITED_ADDITIONAL_STRIKE_USED, false)
                : optionalBoolean(Attributes.DEFENDING_LIMITED_ADDITIONAL_STRIKE_USED, false);
    }

    /**
     * Returns {@code true} if {@code minionId} can gain a limited additional strike
     * this round (additional strikes are not forbidden and no limited additional
     * strike has been used yet this round; unrestricted additional strikes that do
     * not count against the limit do not prevent gaining a limited one).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} when a limited additional strike is allowed
     */
    public boolean canGainLimitedAdditionalStrike(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        return !isAdditionalStrikesForbidden(minionId)
                && !limitedAdditionalStrikeUsed(minionId);
    }

    /**
     * Returns {@code true} if {@code minionId} can gain an unrestricted additional
     * strike this round (one explicitly marked as not counting against the
     * additional-strike limit — blocked only when additional strikes are forbidden).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} when an unrestricted additional strike is allowed
     */
    public boolean canGainAdditionalStrike(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        return !isAdditionalStrikesForbidden(minionId);
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from gaining or
     * using additional strikes.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when additional strikes are forbidden
     */
    public boolean isAdditionalStrikesForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().additionalStrikesForbidden());
    }

    /**
     * Grants 1 limited additional strike to {@code minionId} and marks that no
     * further additional
     * strikes may be gained by {@code minionId} in the current round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not in
     *                                        combat
     */
    public void addLimitedAdditionalStrike(UUID minionId) {
        addLimitedAdditionalStrikes(minionId, 1);
    }

    /**
     * Grants {@code count} limited additional strikes to {@code minionId} and marks
     * that no further additional strikes may be gained by {@code minionId} in the
     * current round (e.g., {@code Lightning Reflexes [CEL]}).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @param count    positive number of additional strikes to grant
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not in
     *                                        combat, or {@code count <= 0}
     */
    public void addLimitedAdditionalStrikes(UUID minionId, int count) {
        addAdditionalStrikes(minionId, count);
        String limitedKey = isActingMinion(minionId)
                ? Attributes.ACTING_LIMITED_ADDITIONAL_STRIKE_USED
                : Attributes.DEFENDING_LIMITED_ADDITIONAL_STRIKE_USED;
        set(limitedKey, true);
    }

    /**
     * Marks that {@code minionId}'s strikes with weapons inflict no damage for the
     * remainder
     * of the current combat round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not in
     *                                        combat
     */
    public void suppressWeaponDamageThisRound(UUID minionId) {
        TraceContext.of(this, "suppressWeaponDamageThisRound")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null")
                .require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        String key = isActingMinion(minionId)
                ? Attributes.ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND
                : Attributes.DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND;
        set(key, true);
    }

    /**
     * Returns {@code true} if {@code minionId}'s strikes with weapons inflict no
     * damage this round.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} when weapon damage is suppressed for {@code minionId}
     * this round
     */
    /**
     * Returns raw normal strike damage inflicted by {@code minionId} this round (before prevention).
     *
     * @param minionId combatant UUID
     * @return raw normal strike damage dealt this round
     */
    public int rawStrikeNormalDamageDealtThisRound(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalInteger(Attributes.ACTING_RAW_STRIKE_NORMAL_ROUND, 0)
                : optionalInteger(Attributes.DEFENDING_RAW_STRIKE_NORMAL_ROUND, 0);
    }

    /**
     * Returns raw aggravated strike damage inflicted by {@code minionId} this round (before prevention).
     *
     * @param minionId combatant UUID
     * @return raw aggravated strike damage dealt this round
     */
    public int rawStrikeAggDamageDealtThisRound(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalInteger(Attributes.ACTING_RAW_STRIKE_AGG_ROUND, 0)
                : optionalInteger(Attributes.DEFENDING_RAW_STRIKE_AGG_ROUND, 0);
    }

    /**
     * Records that {@code gainerId} gained blood via {@code Taste of Vitae} or stole blood from
     * {@code loserId} during this combat (trigger condition for {@code The Oath}).
     *
     * @param gainerId vampire gaining/stealing blood
     * @param loserId  vampire losing blood
     */
    public void recordOathEligiblePair(UUID gainerId, UUID loserId) {
        if (gainerId == null || loserId == null) {
            return;
        }
        String token = gainerId + ":" + loserId;
        String existing = optionalString(Attributes.OATH_ELIGIBLE_PAIRS).orElse("");
        if (!Arrays.asList(existing.split(",")).contains(token)) {
            set(Attributes.OATH_ELIGIBLE_PAIRS, existing.isBlank() ? token : existing + "," + token);
        }
    }

    /**
     * Returns {@code true} if {@code gainerId} has stolen blood from or gained blood via
     * {@code Taste of Vitae} against {@code loserId} during this combat.
     *
     * @param gainerId vampire that gained/stole blood
     * @param loserId  vampire playing {@code The Oath}
     * @return {@code true} when eligible
     */
    public boolean hasOathEligiblePair(UUID gainerId, UUID loserId) {
        if (gainerId == null || loserId == null) {
            return false;
        }
        String existing = optionalString(Attributes.OATH_ELIGIBLE_PAIRS).orElse("");
        return Arrays.asList(existing.split(",")).contains(gainerId + ":" + loserId);
    }

    /**
     * Cancels {@code minionId}'s currently declared strike, clearing its dodge flag and removing
     * any attached strike/round {@link CombatEffectView} that provided that strike
     * ({@code Primal Instincts [AUS]} per {@code [RTR 20040501]}).
     *
     * @param minionId combatant UUID whose declared strike should be canceled
     */
    public void cancelDeclaredStrikeAndEffect(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        DeclaredStrike prev = declaredStrike(minionId).orElse(null);
        getEntity().set(isActingMinion(minionId)
                ? Attributes.ACTING_DECLARED_STRIKE
                : Attributes.DEFENDING_DECLARED_STRIKE, null);
        markDirty();
        set(isActingMinion(minionId) ? Attributes.ACTING_DODGED : Attributes.DEFENDING_DODGED, false);
        if (prev != null && prev.sourceCardId() != null && game().hasView(prev.sourceCardId())) {
            View src = game().getView(prev.sourceCardId());
            if (src instanceof CombatEffectView ce
                    && (ce.duration() == CombatEffectDuration.STRIKE || ce.duration() == CombatEffectDuration.ROUND)) {
                game().removeEntity(ce.id());
                reconcile();
            }
        }
    }

    public boolean isWeaponDamageSuppressedThisRound(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        boolean roundSuppressed = isActingMinion(minionId)
                ? optionalBoolean(Attributes.ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false)
                : optionalBoolean(Attributes.DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false);
        if (roundSuppressed) {
            return true;
        }
        UUID oppId = isCombatant(minionId) ? opposingMinionId(minionId) : null;
        return oppId != null && attachedEffects().stream()
                .filter(e -> oppId.equals(e.subjectId().orElse(null)) && e.hasRemainingUses())
                .anyMatch(e -> e.definition().opposingWeaponsNoDamage());
    }

    /**
     * Marks that frenzy cards cannot be used on {@code minionId} for the remainder
     * of this combat.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not in
     *                                        combat
     */
    public void blockFrenzyForMinion(UUID minionId) {
        TraceContext.of(this, "blockFrenzyForMinion")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null")
                .require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        String key = isActingMinion(minionId)
                ? Attributes.ACTING_FRENZY_BLOCKED
                : Attributes.DEFENDING_FRENZY_BLOCKED;
        set(key, true);
    }

    /**
     * Returns {@code true} if frenzy cards cannot be used on {@code minionId} this
     * combat (either due to a combat-scoped block such as {@code Tranquility Shield}
     * or evaluated {@link Attributes#FRENZY_IMMUNE} from innate vampire text, equipment,
     * or attached permanents).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} when frenzy cards are blocked or ignored on {@code minionId}
     */
    public boolean isFrenzyBlocked(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        boolean combatBlocked = isActingMinion(minionId)
                ? optionalBoolean(Attributes.ACTING_FRENZY_BLOCKED, false)
                : optionalBoolean(Attributes.DEFENDING_FRENZY_BLOCKED, false);
        if (combatBlocked) {
            return true;
        }
        return game().hasView(minionId)
                && net.vekn.vtes.cards.CardRequirements.isFrenzyImmune().test(game(), game().getView(minionId));
    }

    /**
     * Cancels all attached frenzy combat effects targeting {@code minionId},
     * invoking their
     * {@link CombatEffectDefinition#onCombatEnd(Game, CombatView, CombatEffectView)}
     * hook and
     * removing them from combat.
     *
     * @param minionId acting or defending minion UUID, must not be null
     */
    public void cancelFrenzyEffectsOn(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        List<CombatEffectView> toRemove = attachedEffects().stream()
                .filter(eff -> Optional.of(minionId).equals(eff.subjectId()))
                .filter(eff -> eff.optionalCardId()
                        .map(id -> game().cards().byId(id).isFrenzy())
                        .orElse(false))
                .toList();
        for (CombatEffectView eff : toRemove) {
            eff.definition().onCombatEnd(game(), this, eff);
            game().removeEntity(eff.id());
        }
        if (!toRemove.isEmpty()) {
            reconcile();
        }
    }

    /**
     * Returns the total additive hand-strike damage bonus granted to
     * {@code minionId} by
     * attached combat effects (via {@link Attributes#HAND_STRIKE_DAMAGE_BONUS}).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return additive hand-strike damage bonus
     */
    public int handStrikeDamageBonus(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        int bonus = 0;
        for (CombatEffectView eff : attachedEffects()) {
            if (!Optional.of(minionId).equals(eff.subjectId())) {
                continue;
            }
            for (var attrEff : eff.definition().attributeEffects()) {
                if (Attributes.HAND_STRIKE_DAMAGE_BONUS.equals(attrEff.attribute())) {
                    bonus += Integer.parseInt(attrEff.alter(net.vekn.vtes.views.Value.of("0")).value());
                }
            }
        }
        bonus += CombatModifier.handStrikeDamageBonus(game(), this, minionId);
        if (net.vekn.vtes.cards.library.combat.CombatShard4StubHelpers
                .hasActiveMeiaLuaAdditionalStrike(this, minionId)) {
            bonus += 2;
        }
        return bonus;
    }

    /**
     * Returns the {@link DamageType} dealt by {@code minionId}'s hand strikes during this round,
     * returning {@link DamageType#AGGRAVATED} when any attached {@link CombatEffectView} sets
     * {@link CombatEffectDefinition#aggravatedHandDamage()}.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return hand-strike damage type ({@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED})
     */
    public DamageType handStrikeDamageType(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        for (CombatEffectView eff : attachedEffects()) {
            if (Optional.of(minionId).equals(eff.subjectId())
                    && eff.definition().aggravatedHandDamage()) {
                return DamageType.AGGRAVATED;
            }
        }
        if (CombatModifier.isHandStrikeAggravated(game(), this, minionId)) {
            return DamageType.AGGRAVATED;
        }
        View minion = game().views().filter(v -> minionId.equals(v.id())).findFirst().orElse(null);
        if (minion != null && !minion.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game(), minion)
                && (minion.booleanValue(Attributes.AGGRAVATED_HAND_DAMAGE, false).value()
                || minion.optionalBoolean(Attributes.MANTLE_BESTIAL_AGG_UNTIL_UNLOCK, false))) {
            return DamageType.AGGRAVATED;
        }
        return DamageType.NORMAL;
    }

    /**
     * Upgrades any already-created pending normal hand-strike {@link DamagePacket}s dealt by
     * {@code minionId} during this round to {@link DamageType#AGGRAVATED} (used when cards such as
     * {@code Claws of the Dead} are played during {@link CombatStep#DAMAGE_RESOLUTION}).
     *
     * @param minionId striking minion UUID, ignored if null
     */
    public void upgradePendingHandDamageToAggravated(UUID minionId) {
        if (minionId == null) {
            return;
        }
        List<DamagePacket> current = pendingDamagePackets();
        if (current.isEmpty()) {
            return;
        }
        List<DamagePacket> updated = new ArrayList<>(current.size());
        boolean changed = false;
        for (DamagePacket p : current) {
            boolean isHandStrikeSource = p.sourceCardId() == null
                    || Optional.ofNullable(game().cards().byId(p.sourceCardId()))
                    .map(card -> card.gameActions(game())
                            .flatMap(ga -> ga.combatEffectDefinition().stream())
                            .flatMap(ced -> ced.strikeDefinition().stream())
                            .anyMatch(sd -> sd.kind() == StrikeKind.HAND_STRIKE))
                    .orElse(false);
            if (p.sourceKind() == DamageSourceKind.MINION
                    && minionId.equals(p.sourceEntityId())
                    && isHandStrikeSource
                    && p.damageType() == DamageType.NORMAL) {
                updated.add(p.withDamageType(DamageType.AGGRAVATED));
                changed = true;
            } else {
                updated.add(p);
            }
        }
        if (changed) {
            set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
        }
    }

    /**
     * Records an active combat play by {@code playerId}, resetting consecutive
     * passes to {@code 0}
     * and transferring combat impulse to the opposing Methuselah.
     *
     * @param playerId Methuselah player UUID performing the play, must not be null
     * @throws EngineInvalidArgumentException if {@code playerId} is null or does
     *                                        not hold combat impulse
     */
    public void recordImpulsePlay(UUID playerId) {
        TraceContext context = TraceContext.of(this, "recordImpulsePlay")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold combat impulse");
        set(Attributes.CONSECUTIVE_PASSES, 0);
        if (step() == CombatStep.RESOLVE_STRIKES) {
            actingDeclaredStrike().ifPresent(d -> {
                DeclaredStrike refreshed = refreshDeclaredFirstStrike(actingMinionId(), d);
                if (refreshed != d) {
                    setDeclaredStrike(actingMinionId(), refreshed);
                }
            });
            defendingDeclaredStrike().ifPresent(d -> {
                DeclaredStrike refreshed = refreshDeclaredFirstStrike(defendingMinionId(), d);
                if (refreshed != d) {
                    setDeclaredStrike(defendingMinionId(), refreshed);
                }
            });
        }
        setImpulsePlayer(opposingPlayerId(playerId));
    }

    /**
     * Returns {@code true} if {@code minionId} currently has at least one
     * applicable, unused,
     * usable mandatory {@link ManeuverGrant} that is not blocked by
     * consecutive-maneuver restrictions.
     *
     * @param minionId combatant minion UUID, must not be null
     * @return {@code true} if passing combat impulse must be blocked until a
     * mandatory maneuver is used
     */
    public boolean hasUnfulfilledMandatoryManeuver(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        if (step() != CombatStep.DETERMINE_RANGE || minionId.equals(lastManeuverMinionId().orElse(null))) {
            return false;
        }
        View minion = game().getView(minionId);
        CombatRange currentRange = range();
        for (GrantSource<ManeuverGrant> entry : activeManeuverGrants(minionId)) {
            ManeuverGrant grant = entry.grant();
            String token = usageToken(minionId, entry.sourceView(), grant.grantId());
            if (grant.isMandatory()
                    && grant.appliesTo(currentRange)
                    && isGrantUsageAvailable(grant.usage(), token)
                    && grant.isUsable(game(), this, minion, entry.sourceView())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if the combatant controlled by {@code playerId}
     * currently has an
     * unfulfilled mandatory maneuver in {@link CombatStep#DETERMINE_RANGE}.
     *
     * @param playerId acting or defending Methuselah player UUID, must not be null
     * @return {@code true} when an unfulfilled mandatory maneuver applies
     */
    public boolean hasUnfulfilledMandatoryManeuverForPlayer(UUID playerId) {
        return hasUnfulfilledMandatoryManeuver(combatantForPlayer(playerId));
    }

    /**
     * Returns {@code true} if {@code minionId} currently has at least one
     * applicable, unused,
     * usable mandatory {@link PressGrant} that is not blocked by consecutive-press
     * restrictions.
     *
     * @param minionId combatant minion UUID, must not be null
     * @return {@code true} if passing combat impulse must be blocked until a
     * mandatory press is used
     */
    public boolean hasUnfulfilledMandatoryPress(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        if (step() != CombatStep.PRESS
                || minionId.equals(lastPressMinionId().orElse(null))
                || isCannotPressThisRound(minionId)) {
            return false;
        }
        View minion = game().getView(minionId);
        boolean continuing = pressContinues();
        boolean continueForbidden = isPressToContinueForbidden(minionId);
        boolean endForbidden = isPressToEndForbidden(minionId);
        for (GrantSource<PressGrant> entry : activePressGrants(minionId)) {
            PressGrant grant = entry.grant();
            String token = usageToken(minionId, entry.sourceView(), grant.grantId());
            PressDirection concreteDir = continuing ? PressDirection.END : PressDirection.CONTINUE;
            if ((concreteDir == PressDirection.CONTINUE && continueForbidden)
                    || (concreteDir == PressDirection.END && endForbidden)) {
                continue;
            }
            if (grant.isMandatory()
                    && grant.appliesTo(continuing)
                    && isGrantUsageAvailable(grant.usage(), token)
                    && grant.isUsable(game(), this, minion, entry.sourceView())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if the combatant controlled by {@code playerId}
     * currently has an
     * unfulfilled mandatory press in {@link CombatStep#PRESS}.
     *
     * @param playerId acting or defending Methuselah player UUID, must not be null
     * @return {@code true} when an unfulfilled mandatory press applies
     */
    public boolean hasUnfulfilledMandatoryPressForPlayer(UUID playerId) {
        return hasUnfulfilledMandatoryPress(combatantForPlayer(playerId));
    }

    /**
     * Activates a {@link ManeuverGrant} owned by {@code playerId}'s combatant
     * during
     * {@link CombatStep#DETERMINE_RANGE}, updating combat range, recording usage
     * and consecutive
     * maneuver state, and transferring impulse to the opposing Methuselah.
     *
     * @param playerId    Methuselah declaring the maneuver, must not be null
     * @param sourceId    UUID of the {@link CombatEffectView} or equipped source
     *                    providing the grant, must not be null
     * @param grantId     identifier of the {@link ManeuverGrant} on
     *                    {@code sourceId}, must not be blank
     * @param targetRange desired resulting {@link CombatRange}, must not be null
     *                    and must differ from current range
     * @throws EngineInvalidArgumentException if step, impulse,
     *                                        consecutive-maneuver, range, usage,
     *                                        or grant matching validation fails
     */
    public void declareManeuver(UUID playerId, UUID sourceId, String grantId, CombatRange targetRange) {
        TraceContext context = TraceContext.of(this, "declareManeuver")
                .argument("playerId", playerId)
                .argument("sourceId", sourceId)
                .argument("grantId", grantId)
                .argument("targetRange", targetRange)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(sourceId, "SourceId is null")
                .requireNonNull(grantId, "GrantId is null")
                .requireNonNull(targetRange, "TargetRange is null")
                .enter();
        String trimmedGrantId = grantId.trim();
        context.require(() -> !trimmedGrantId.isEmpty(), "GrantId must not be blank");
        context.require(() -> step() == CombatStep.DETERMINE_RANGE,
                "Cannot declare maneuver outside DETERMINE_RANGE");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold combat impulse");

        UUID minionId = combatantForPlayer(playerId);
        View minion = game().getView(minionId);
        context.require(() -> !minionId.equals(lastManeuverMinionId().orElse(null)),
                "Minion cannot use two maneuvers in a row");
        CombatRange currentRange = range();
        context.require(() -> targetRange != currentRange,
                "Maneuver target range must differ from current range");
        context.require(() -> targetRange != CombatRange.CLOSE || !isManeuverToCloseForbidden(minionId),
                "Minion cannot maneuver to close range during this combat");
        context.require(() -> targetRange != CombatRange.LONG || !isManeuverToLongForbidden(minionId),
                "Minion cannot maneuver to long range during this combat");

        GrantSource<ManeuverGrant> match = findMatchingGrant(
                activeManeuverGrants(minionId),
                sourceId,
                entry -> entry.grant().grantId().equals(trimmedGrantId),
                context,
                "Matching maneuver grant not found");
        ManeuverGrant grant = match.grant();
        View sourceView = match.sourceView();
        String token = usageToken(minionId, sourceView, grant.grantId());

        context.require(() -> isGrantUsageAvailable(grant.usage(), token),
                "Maneuver grant usage exhausted");
        context.require(() -> grant.appliesTo(currentRange),
                "Maneuver grant direction does not apply to current range");
        context.require(() -> grant.direction().targetRange(currentRange) == targetRange,
                "Maneuver grant does not permit target range " + targetRange);
        context.require(() -> grant.isUsable(game(), this, minion, sourceView),
                "Maneuver grant is not currently usable");
        context.require(() -> !isStrikeManeuverForbidden(minionId, sourceView),
                "Minion cannot use a maneuver from a strike when strikes are forbidden");
        if (grant.bloodCost() > 0) {
            context.require(() -> minion.optionalInteger(Attributes.BLOOD, 0) >= grant.bloodCost(),
                    "Minion lacks blood required to activate maneuver grant");
        }

        boolean providesStrike = sourceView.optionalCard().flatMap(Card::weaponDefinition).isPresent()
                || (sourceView instanceof CombatEffectView ce && ce.definition().strikeDefinition().isPresent());
        UUID committedSourceId = sourceView.id();

        consumeGrant(grant.usage(), token, sourceView);
        if (grant.bloodCost() > 0) {
            net.vekn.vtes.effects.standard.StandardGameActions.payBlood(minion, grant.bloodCost());
        }
        setRange(targetRange);
        set(Attributes.LAST_MANEUVER_MINION, minionId);
        set(Attributes.LAST_MANEUVER_SOURCE, sourceView.id());
        if (providesStrike) {
            set(isActingMinion(minionId)
                            ? Attributes.ACTING_COMMITTED_STRIKE_SOURCE
                            : Attributes.DEFENDING_COMMITTED_STRIKE_SOURCE,
                    committedSourceId);
        }
        recordCombatLog("RANGE_CHANGE", minionId,
                combatantDisplayName(minionId) + " maneuvers to " + targetRange.name());
        recordImpulsePlay(playerId);
        context.leave();
    }

    /**
     * Activates a {@link PressGrant} owned by {@code playerId}'s combatant during
     * {@link CombatStep#PRESS}, updating {@link #pressContinues()}, recording usage
     * and consecutive
     * press state, and transferring impulse to the opposing Methuselah.
     *
     * @param playerId  Methuselah declaring the press, must not be null
     * @param sourceId  UUID of the {@link CombatEffectView} or equipped source
     *                  providing the grant, must not be null
     * @param grantId   identifier of the {@link PressGrant} on {@code sourceId},
     *                  must not be blank
     * @param direction concrete press direction ({@link PressDirection#CONTINUE} or
     *                  {@link PressDirection#END}), must not be null
     * @throws EngineInvalidArgumentException if step, impulse, consecutive-press,
     *                                        direction, usage,
     *                                        or grant matching validation fails
     */
    public void declarePress(UUID playerId, UUID sourceId, String grantId, PressDirection direction) {
        TraceContext context = TraceContext.of(this, "declarePress")
                .argument("playerId", playerId)
                .argument("sourceId", sourceId)
                .argument("grantId", grantId)
                .argument("direction", direction)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(sourceId, "SourceId is null")
                .requireNonNull(grantId, "GrantId is null")
                .requireNonNull(direction, "PressDirection is null")
                .enter();
        String trimmedGrantId = grantId.trim();
        context.require(() -> !trimmedGrantId.isEmpty(), "GrantId must not be blank");
        context.require(() -> direction != PressDirection.EITHER,
                "Press declaration must specify CONTINUE or END");
        context.require(() -> step() == CombatStep.PRESS,
                "Cannot declare press outside PRESS");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold combat impulse");

        UUID minionId = combatantForPlayer(playerId);
        View minion = game().getView(minionId);
        context.require(() -> !minionId.equals(lastPressMinionId().orElse(null)),
                "Minion cannot use two presses in a row");
        boolean continuing = pressContinues();
        context.require(() -> direction.appliesTo(continuing),
                "Press direction does not alter current press state");
        context.require(() -> !isCannotPressThisRound(minionId)
                        && !CombatStateSupport.isPressForbiddenByAttachment(this, minion),
                "Minion cannot press this round");
        context.require(() -> direction != PressDirection.CONTINUE || !isPressToContinueForbidden(minionId),
                "Minion cannot press to continue combat");
        context.require(() -> direction != PressDirection.END || !isPressToEndForbidden(minionId),
                "Minion cannot press to end combat");

        GrantSource<PressGrant> match = findMatchingGrant(
                activePressGrants(minionId),
                sourceId,
                entry -> entry.grant().grantId().equals(trimmedGrantId),
                context,
                "Matching press grant not found");
        PressGrant grant = match.grant();
        View sourceView = match.sourceView();
        String token = usageToken(minionId, sourceView, grant.grantId());

        context.require(() -> isGrantUsageAvailable(grant.usage(), token),
                "Press grant usage exhausted");
        context.require(() -> grant.appliesTo(continuing),
                "Press grant direction does not apply to current press state");
        boolean targetContinues = direction.resultingContinues(continuing);
        context.require(() -> grant.direction().resultingContinues(continuing) == targetContinues,
                "Press grant does not permit direction " + direction);
        context.require(() -> grant.isUsable(game(), this, minion, sourceView),
                "Press grant is not currently usable");
        int pressExtraCost = CombatStateSupport.attachmentPressExtraCost(this, minion);
        if (grant.bloodCost() > 0 || pressExtraCost > 0) {
            context.require(() -> CombatStateSupport.canAffordAttachmentPressExtraCost(
                            game(), minion, grant.bloodCost(), pressExtraCost),
                    "Minion lacks blood or life required to activate press grant");
        }

        consumeGrant(grant.usage(), token, sourceView);
        if (grant.bloodCost() > 0) {
            net.vekn.vtes.effects.standard.StandardGameActions.payBlood(minion, grant.bloodCost());
        }
        if (pressExtraCost > 0) {
            CombatStateSupport.payAttachmentPressExtraCost(game(), minion, pressExtraCost);
        }
        setPressContinues(targetContinues);
        if (direction == PressDirection.CONTINUE
                && net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), minion)) {
            View opponent = game().getView(opposingMinionId(minionId));
            int burnOnContinue = (!opponent.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game(), opponent))
                    ? opponent.optionalInteger(Attributes.BURN_BLOOD_ON_OPPONENT_CONTINUE_PRESS, 0)
                    : 0;
            if (burnOnContinue > 0) {
                net.vekn.vtes.effects.standard.StandardGameActions.payBlood(minion, burnOnContinue);
            }
        }
        set(Attributes.LAST_PRESS_MINION, minionId);
        recordCombatLog("PRESS", minionId,
                combatantDisplayName(minionId) + " presses to " + direction.name());
        recordImpulsePlay(playerId);
        context.leave();
    }

    /**
     * Passes combat impulse for {@code playerId} during an interactive combat step,
     * advancing
     * the combat state machine automatically once two consecutive passes occur.
     *
     * @param playerId Methuselah passing combat impulse, must not be null
     * @throws EngineInvalidArgumentException if {@code playerId} is null, step is
     *                                        not interactive,
     *                                        player does not hold impulse, or an
     *                                        unfulfilled mandatory
     *                                        maneuver or press applies
     */
    public void passImpulse(UUID playerId) {
        TraceContext context = TraceContext.of(this, "passImpulse")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        CombatStep current = step();
        boolean awaitingPreStrikeResolution = current == CombatStep.RESOLVE_STRIKES
                && (actingDeclaredStrike().isPresent() || defendingDeclaredStrike().isPresent());
        context.require(() -> isInteractiveImpulseStep(current) || awaitingPreStrikeResolution,
                "Cannot pass combat impulse in step " + current);
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold combat impulse");

        if (awaitingPreStrikeResolution) {
            Optional<UUID> nextHolder = (consecutivePasses() == 0
                    ? findPlayablePreStrikeUseHolder(playerId)
                    : Optional.<UUID>empty())
                    .or(() -> findNextPlayableRotschreckHolder(playerId));
            if (nextHolder.isPresent()) {
                set(Attributes.CONSECUTIVE_PASSES, consecutivePasses() + 1);
                setImpulsePlayer(nextHolder.get());
                context.leave();
                return;
            }
            resolveStrikes();
            context.leave();
            return;
        }

        UUID minionId = combatantForPlayer(playerId);
        if (current == CombatStep.DETERMINE_RANGE) {
            context.require(() -> !hasUnfulfilledMandatoryManeuver(minionId),
                    "Cannot pass combat impulse while an unfulfilled mandatory maneuver exists");
            Optional<UUID> lastManeuver = lastManeuverMinionId();
            if (lastManeuver.isPresent() && !minionId.equals(lastManeuver.get())) {
                advanceAfterConsecutivePasses();
                context.leave();
                return;
            }
        } else if (current == CombatStep.PRESS) {
            context.require(() -> !hasUnfulfilledMandatoryPress(minionId),
                    "Cannot pass combat impulse while an unfulfilled mandatory press exists");
            Optional<UUID> lastPress = lastPressMinionId();
            if (lastPress.isPresent() && !minionId.equals(lastPress.get())) {
                advanceAfterConsecutivePasses();
                context.leave();
                return;
            }
        }

        int passes = consecutivePasses() + 1;
        if (passes < 2) {
            set(Attributes.CONSECUTIVE_PASSES, passes);
            setImpulsePlayer(opposingPlayerId(playerId));
        } else {
            advanceAfterConsecutivePasses();
        }
        context.leave();
    }

    /**
     * Transitions combat into {@link CombatStep#END_OF_ROUND}, resets consecutive
     * passes and impulse
     * to the acting Methuselah, and invokes
     * {@link CombatEffectDefinition#onRoundEnd(Game, CombatView, CombatEffectView)}
     * on all active attached effects.
     */
    public void enterEndOfRound() {
        // Ossian (101333) [RTR 20030519] [ANK 20171109]: gains 1 life at the end of each round
        // for each blood the opposing vampire used to heal damage or prevent destruction that round.
        int ossianBlood = optionalInteger(Attributes.OSSIAN_BLOOD_SPENT_ROUND, 0);
        if (ossianBlood > 0) {
            set(Attributes.OSSIAN_BLOOD_SPENT_ROUND, 0);
            for (UUID cid : List.of(actingMinionId(), defendingMinionId())) {
                if (cid != null && game().hasView(cid)) {
                    View c = game().getView(cid);
                    if (c.isActiveInPlay()
                            && c.hasCardId("101333")) {
                        c.set(Attributes.LIFE, c.optionalInteger(Attributes.LIFE, 0) + ossianBlood);
                    }
                }
            }
        }
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setImpulsePlayer(actingPlayerId());
        setStep(CombatStep.END_OF_ROUND);
        recordCombatLog("ROUND", null, "End of round " + round());
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if (game().views().anyMatch(v -> effect.id().equals(v.id()))) {
                effect.definition().onRoundEnd(game(), this, effect);
            }
        }
    }

    /**
     * Transitions combat into {@link CombatStep#END_OF_COMBAT}, resetting
     * consecutive passes and
     * assigning initial impulse to the acting Methuselah.
     */
    public void enterEndOfCombat() {
        CombatStep prevStep = step();
        if (prevStep == CombatStep.BEFORE_RANGE) {
            CombatStateSupport.enqueueWeatherControlDamage(this);
            if (hasUnpreventedDamage()) {
                applyPendingDamageAndMending();
            }
        }
        if (prevStep != CombatStep.END_OF_ROUND && prevStep != CombatStep.PRESS && prevStep != CombatStep.END_OF_COMBAT) {
            parentAction().ifPresent(a -> a.set(Attributes.ACTION_COMBAT_ENDED_BEFORE_PRESS, true));
        }
        // Yawp Court (102199) [RTR 19970630]: 2 preventable environmental damage to the Sabbat
        // vampire at the end of combat if the acting vampire is still ready.
        if (CombatStateSupport.enqueueYawpCourtDamageIfApplicable(this) && hasUnpreventedDamage()) {
            set(Attributes.RETURN_COMBAT_STEP, CombatStep.END_OF_COMBAT);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.DAMAGE_RESOLUTION);
            return;
        }
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setImpulsePlayer(actingPlayerId());
        setStep(CombatStep.END_OF_COMBAT);
        recordCombatLog("COMBAT_END", null, "Combat ended");
    }

    /**
     * Enqueues preventable normal environmental damage onto {@code targetMinionId} (e.g.,
     * {@code Shame} {@code 101752} per {@code [RTR 19970630]}) and enters
     * {@link CombatStep#DAMAGE_RESOLUTION} returning directly to {@link CombatStep#END_OF_COMBAT}
     * (or enters {@link CombatStep#END_OF_COMBAT} directly when {@code amount <= 0}).
     *
     * @param targetMinionId combatant receiving environmental damage
     * @param sourceEntityId source entity UUID
     * @param sourceCardId   KRCG card ID of the damage source
     * @param amount         damage amount (non-negative)
     */
    public void dealEnvironmentalDamageAndEndCombat(
            UUID targetMinionId, UUID sourceEntityId, String sourceCardId, int amount) {
        if (amount > 0 && targetMinionId != null) {
            addPendingDamagePacket(DamagePacket.builder()
                    .packetId(nextDamageSequence())
                    .targetMinionId(targetMinionId)
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(sourceEntityId != null ? sourceEntityId : id())
                    .sourceCardId(sourceCardId)
                    .damageType(DamageType.NORMAL)
                    .initialAmount(amount)
                    .unpreventable(false)
                    .build());
            if (hasUnpreventedDamage()) {
                set(Attributes.RETURN_COMBAT_STEP, CombatStep.END_OF_COMBAT);
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(actingPlayerId());
                setStep(CombatStep.DAMAGE_RESOLUTION);
                return;
            }
        }
        enterEndOfCombat();
    }

    /**
     * Cancels this combat (e.g., {@code Foresee} {@code 100764}) and, when a parent block-induced
     * action is present, continues that action as if unblocked ({@code [ANK 20190116]} /
     * {@code [LSJ 20070808-1]}: returns any ash-heap action card to limbo, keeps declined blockers
     * declined, and preserves active modifiers/reactions).
     */
    public void cancelCombatAndContinueActionAsIfUnblocked() {
        Optional<ActionView> actionOpt = parentAction();
        recordCombatLog("COMBAT_END", null, "Combat canceled (Foresee)");
        List<CombatEffectView> effects = List.copyOf(attachedEffects());
        for (CombatEffectView effect : effects) {
            if (game().hasView(effect.id())) {
                game().removeEntity(effect.id());
            }
        }
        if (game().hasView(id())) {
            game().removeEntity(id());
        }
        game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        if (actionOpt.isPresent()) {
            ActionView action = actionOpt.get();
            // [LSJ 20070808-1]: Return played action card from ash heap to AS_IS_PLAYED (limbo)
            action.sourceCard()
                    .filter(c -> c.isInRegion(Region.ASH_HEAP))
                    .ifPresent(c -> c.moveTo(Region.AS_IS_PLAYED));
            action.continueAsIfUnblocked();
        }
        game().reconcile();
    }

    /**
     * Marks combat as ending after the current round (preventing any press continuation) and
     * enters {@link CombatStep#END_OF_ROUND} so end-of-round cards (such as {@code Taste of Vitae},
     * {@code Disarm}, {@code Amaranth}, or {@code Undead Persistence}) remain playable before
     * {@link CombatStep#END_OF_COMBAT} ({@code [RTR 20001020]}).
     */
    public void endCombatViaEndOfRound() {
        CombatStep prevStep = step();
        if (prevStep == CombatStep.BEFORE_RANGE) {
            CombatStateSupport.enqueueWeatherControlDamage(this);
            if (hasUnpreventedDamage()) {
                applyPendingDamageAndMending();
            }
        }
        if (prevStep != CombatStep.END_OF_ROUND && prevStep != CombatStep.PRESS && prevStep != CombatStep.END_OF_COMBAT) {
            parentAction().ifPresent(a -> a.set(Attributes.ACTION_COMBAT_ENDED_BEFORE_PRESS, true));
        }
        set(Attributes.COMBAT_ENDED_BY_STRIKE, true);
        setPressContinues(false);
        enterEndOfRound();
    }

    /**
     * Returns the declared strike for {@code minionId} during the current strike
     * pass, if present.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return optional declared strike
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not a
     *                                        participant
     */
    public Optional<DeclaredStrike> declaredStrike(UUID minionId) {
        TraceContext context = TraceContext.of(this, "declaredStrike")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        return isActingMinion(minionId) ? actingDeclaredStrike() : defendingDeclaredStrike();
    }

    boolean isBloodSorceryStrikeCandidate(StrikeCandidate candidate) {
        if (candidate == null || candidate.kind() == StrikeKind.NONE) {
            return false;
        }
        String thaAttr = net.vekn.vtes.cards.DisciplineHelper.toDiscipline("tha");
        if (candidate.sourceCardId() != null && game().hasView(candidate.sourceCardId())) {
            Card srcCard = game().getView(candidate.sourceCardId()).optionalCard().orElse(null);
            if (srcCard != null && (srcCard.get(thaAttr) != null || srcCard.get("tha") != null)) {
                return true;
            }
        }
        String defId = candidate.strikeDefinitionId();
        if (defId != null && !defId.isBlank()) {
            String prefix = defId.contains(":") ? defId.substring(0, defId.indexOf(':')) : defId;
            if (game().cards() != null) {
                Card defCard = game().cards().byId(prefix);
                if (defCard != null && (defCard.get(thaAttr) != null || defCard.get("tha") != null)) {
                    return true;
                }
            }
            String lower = defId.toLowerCase(Locale.ROOT);
            if (lower.contains(":tha") || lower.contains("_tha") || lower.contains("blood_sorcery")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Evaluates all attached {@link StrikeRestrictionPredicate}s for
     * {@code strikerId} declaring
     * {@code candidate}, returning the first diagnostic restriction reason if
     * forbidden.
     *
     * @param strikerId acting or defending minion UUID, must not be null
     * @param candidate candidate strike being evaluated, must not be null
     * @return non-empty diagnostic reason if forbidden, or {@link Optional#empty()}
     * if permitted
     */
    public Optional<String> strikeRestrictionReason(UUID strikerId, StrikeCandidate candidate) {
        Objects.requireNonNull(strikerId, "strikerId is null");
        Objects.requireNonNull(candidate, "StrikeCandidate is null");
        if (strikePass() > 0 && candidate.kind() != StrikeKind.NONE) {
            if (optionalId(Attributes.VALERIUS_THA_ONLY_STRIKE).filter(strikerId::equals).isPresent()
                    && !isBloodSorceryStrikeCandidate(candidate)) {
                return Optional.of("Additional strike from Valerius Maior is restricted to strikes requiring Blood Sorcery");
            }
            String restrictedKey = isActingMinion(strikerId)
                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON;
            Optional<UUID> restrictedWeapon = optionalId(restrictedKey);
            if (restrictedWeapon.isPresent()
                    && (candidate.kind() != StrikeKind.WEAPON_STRIKE
                    || !restrictedWeapon.get().equals(candidate.weaponCardId()))) {
                return Optional.of("Additional strike is restricted to the weapon that granted it");
            }
        }
        View striker = game().getView(strikerId);
        if (candidate.kind() != StrikeKind.NONE
                && striker.booleanValue(Attributes.CANNOT_USE_RANGED_STRIKES, false).value()
                && candidate.allowedRanges().contains(CombatRange.LONG)) {
            return Optional.of("Minion cannot use ranged strikes");
        }
        if (candidate.kind() != StrikeKind.NONE
                && net.vekn.vtes.cards.CardRequirements.isInfernal().test(game(), striker)) {
            UUID oppId = isCombatant(strikerId) ? opposingMinionId(strikerId) : null;
            if (oppId != null && hasAttachedInPlayCard(oppId, "102040")) {
                return Optional.of("Infernal minions cannot strike a minion with True Faith");
            }
        }
        if (candidate.kind() == StrikeKind.COMBAT_ENDS
                && round() == 1
                && optionalBoolean(Attributes.FIRST_BLOCK_VAMPIRE_COMBAT_THIS_TURN, false)
                && net.vekn.vtes.cards.library.event.EventCardHelpers.isNsaTrioInPlay(game())) {
            return Optional.of("NSA Trio forbids Strike: Combat Ends during round 1 of the first blocked vampire combat this turn");
        }
        if (candidate.kind() != StrikeKind.NONE
                && isOssianRoundOneAuspexLocked(strikerId)) {
            return Optional.of("Ossian forbids strikes in round 1 from a vampire who played an Auspex card this action");
        }
        if (striker.hasCardId("100808")
                && candidate.weaponCardId() != null
                && game().hasView(candidate.weaponCardId())) {
            View weaponView = game().getView(candidate.weaponCardId());
            boolean isRanged = weaponView.optionalCard()
                    .map(c -> c.weaponDefinition()
                            .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED
                                    || w.strike().allowedRanges().contains(CombatRange.LONG))
                            .orElse(false))
                    .orElse(false);
            if (isRanged) {
                return Optional.of("Gargoyle Slave cannot use ranged weapons");
            }
        }
        if (candidate.kind() == StrikeKind.COMBAT_ENDS) {
            UUID oppId = isCombatant(strikerId) ? opposingMinionId(strikerId) : null;
            if (oppId != null && hasAttachedInPlayCard(oppId, "100568")) {
                return Optional.of("Dog Pack forbids Strike: combat ends");
            }
        }
        Optional<String> modReason = CombatModifier.strikeDeclarationProhibitionReason(
                game(), this, striker, candidate);
        if (modReason.isPresent()) {
            return modReason;
        }
        for (CombatEffectView effectView : attachedEffects()) {
            if (!effectView.hasRemainingUses()) {
                continue;
            }
            for (StrikeRestrictionPredicate predicate : effectView.definition().strikeRestrictions()) {
                Optional<String> reason = predicate.forbid(game(), this, effectView, striker, candidate);
                if (reason != null && reason.isPresent()) {
                    return reason;
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Read-only summary of a currently usable combat maneuver grant for a combatant
     * minion.
     *
     * @param sourceId    backing combat effect or equipped source entity UUID
     * @param grant       underlying {@link ManeuverGrant} definition
     * @param targetRange concrete resulting {@link CombatRange} when declared
     */
    public record AvailableManeuver(UUID sourceId, ManeuverGrant grant, CombatRange targetRange) {
    }

    /**
     * Read-only summary of a currently usable combat press grant for a combatant
     * minion.
     *
     * @param sourceId  backing combat effect or equipped source entity UUID
     * @param grant     underlying {@link PressGrant} definition
     * @param direction concrete press direction ({@link PressDirection#CONTINUE} or
     *                  {@link PressDirection#END})
     */
    public record AvailablePress(UUID sourceId, PressGrant grant, PressDirection direction) {
    }

    /**
     * Read-only summary of a currently usable damage prevention grant and matching
     * pending packets.
     *
     * @param sourceId        backing combat effect entity UUID
     * @param spec            underlying {@link DamagePreventionSpec} definition
     * @param targetPacketIds matching pending damage packet IDs eligible for
     *                        prevention
     * @param remainingAmount live remaining prevention points available on this grant
     *                        for the current step/budget ({@code >= 1})
     */
    public record AvailablePrevention(
            UUID sourceId,
            DamagePreventionSpec spec,
            List<Integer> targetPacketIds,
            int remainingAmount) {
        /**
         * Backward-compatible constructor defaulting {@code remainingAmount} to
         * {@code spec.amount()}.
         *
         * @param sourceId        backing combat effect entity UUID
         * @param spec            underlying {@link DamagePreventionSpec} definition
         * @param targetPacketIds matching pending damage packet IDs eligible for
         *                        prevention
         */
        public AvailablePrevention(UUID sourceId, DamagePreventionSpec spec, List<Integer> targetPacketIds) {
            this(sourceId, spec, targetPacketIds, spec != null ? spec.amount() : 1);
        }

        /**
         * Constructs an {@link AvailablePrevention}, defensively copying packet
         * identifiers.
         */
        public AvailablePrevention {
            targetPacketIds = targetPacketIds != null ? List.copyOf(targetPacketIds) : List.of();
        }
    }

    /**
     * Returns all currently usable maneuver grants for {@code minionId} during
     * {@link CombatStep#DETERMINE_RANGE}, respecting consecutive-maneuver
     * restrictions, usage
     * budgets, range applicability, and contextual predicates.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return unmodifiable list of currently available maneuvers
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not a
     *                                        participant
     */
    public List<AvailableManeuver> availableManeuverGrants(UUID minionId) {
        TraceContext context = TraceContext.of(this, "availableManeuverGrants")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        if (step() != CombatStep.DETERMINE_RANGE
                || minionId.equals(lastManeuverMinionId().orElse(null))
                || isOssianRoundOneAuspexLocked(minionId)) {
            return List.of();
        }
        View minion = game().getView(minionId);
        CombatRange currentRange = range();
        List<AvailableManeuver> result = new ArrayList<>();
        for (GrantSource<ManeuverGrant> entry : activeManeuverGrants(minionId)) {
            ManeuverGrant grant = entry.grant();
            View sourceView = entry.sourceView();
            String token = usageToken(minionId, sourceView, grant.grantId());
            if (grant.appliesTo(currentRange)
                    && isGrantUsageAvailable(grant.usage(), token)
                    && (grant.bloodCost() <= 0 || minion.optionalInteger(Attributes.BLOOD, 0) >= grant.bloodCost())
                    && grant.isUsable(game(), this, minion, sourceView)
                    && !isStrikeManeuverForbidden(minionId, sourceView)) {
                CombatRange targetRange = grant.direction().targetRange(currentRange);
                if ((targetRange != CombatRange.CLOSE || !isManeuverToCloseForbidden(minionId))
                        && (targetRange != CombatRange.LONG || !isManeuverToLongForbidden(minionId))) {
                    result.add(new AvailableManeuver(sourceView.id(), grant, targetRange));
                }
            }
        }
        return List.copyOf(result);
    }

    private boolean isStrikeManeuverForbidden(UUID minionId, View sourceView) {
        if (sourceView == null) {
            return false;
        }
        Optional<WeaponDefinition> weaponOpt = sourceView.optionalCard().flatMap(Card::weaponDefinition);
        if (weaponOpt.isPresent()) {
            WeaponDefinition weapon = weaponOpt.get();
            if (CombatModifier.isPermanentSuppressed(game(), sourceView)
                    || isEquipmentLockedUntilNextRound(sourceView)
                    || sourceView.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                    || (weapon.oncePerCombat() && hasUsedWeaponThisCombat(sourceView.id()))
                    || (weapon.oncePerRound() && hasUsedWeaponThisRound(sourceView.id()))
                    || round() < weapon.minRound()
                    || (round() == 1 && Optional.of(sourceView.id())
                    .equals(optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON)))) {
                return true;
            }
            StrikeDefinition strikeDef = weapon.strike();
            StrikeKind kind = strikeDef.kind() == StrikeKind.COMBAT_ENDS
                    ? StrikeKind.COMBAT_ENDS
                    : StrikeKind.WEAPON_STRIKE;
            StrikeCandidate candidate = StrikeCandidate.builder(kind)
                    .weaponCardId(sourceView.id())
                    .strikeDefinitionId(strikeDef.id())
                    .allowedRanges(strikeDef.allowedRanges())
                    .build();
            return strikeRestrictionReason(minionId, candidate).isPresent();
        }
        if (sourceView instanceof CombatEffectView ce && ce.definition().strikeDefinition().isPresent()) {
            StrikeDefinition strikeDef = ce.definition().strikeDefinition().get();
            StrikeCandidate candidate = StrikeCandidate.builder(strikeDef.kind())
                    .sourceCardId(ce.id())
                    .strikeDefinitionId(ce.definitionId())
                    .allowedRanges(strikeDef.allowedRanges())
                    .build();
            return strikeRestrictionReason(minionId, candidate).isPresent();
        }
        return false;
    }

    /**
     * Returns all currently usable press grants for {@code minionId} during
     * {@link CombatStep#PRESS},
     * respecting consecutive-press restrictions, usage budgets, net-press
     * applicability, and
     * contextual predicates.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return unmodifiable list of currently available presses
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not a
     *                                        participant
     */
    public List<AvailablePress> availablePressGrants(UUID minionId) {
        TraceContext context = TraceContext.of(this, "availablePressGrants")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        if (step() != CombatStep.PRESS
                || minionId.equals(lastPressMinionId().orElse(null))
                || isCannotPressThisRound(minionId)) {
            return List.of();
        }
        View minion = game().getView(minionId);
        if (CombatStateSupport.isPressForbiddenByAttachment(this, minion)) {
            return List.of();
        }
        int pressExtraCost = CombatStateSupport.attachmentPressExtraCost(this, minion);
        boolean continuing = pressContinues();
        List<AvailablePress> result = new ArrayList<>();
        boolean cannotUseRangedWeapons = minion.booleanValue(
                Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value();
        for (GrantSource<PressGrant> entry : activePressGrants(minionId)) {
            PressGrant grant = entry.grant();
            View sourceView = entry.sourceView();
            if (cannotUseRangedWeapons && sourceView != null
                    && sourceView.optionalCard()
                    .map(net.vekn.vtes.effects.standard.StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow)
                    .orElse(false)) {
                continue;
            }
            String token = usageToken(minionId, sourceView, grant.grantId());
            if (grant.appliesTo(continuing)
                    && isGrantUsageAvailable(grant.usage(), token)
                    && CombatStateSupport.canAffordAttachmentPressExtraCost(
                    game(), minion, grant.bloodCost(), pressExtraCost)
                    && grant.isUsable(game(), this, minion, sourceView)) {
                PressDirection targetDir = grant.direction().resultingContinues(continuing)
                        ? PressDirection.CONTINUE
                        : PressDirection.END;
                if ((targetDir != PressDirection.CONTINUE || !isPressToContinueForbidden(minionId))
                        && (targetDir != PressDirection.END || !isPressToEndForbidden(minionId))) {
                    result.add(new AvailablePress(sourceView.id(), grant, targetDir));
                }
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns all currently usable damage prevention grants and matching pending
     * packet IDs for
     * {@code minionId} during {@link CombatStep#DAMAGE_RESOLUTION}.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return unmodifiable list of currently available prevention options
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not a
     *                                        participant
     */
    public List<AvailablePrevention> availablePreventionGrants(UUID minionId) {
        TraceContext context = TraceContext.of(this, "availablePreventionGrants")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");
        return CombatStateSupport.availablePreventionGrants(this, minionId);
    }

    /**
     * Computes all currently legal {@link StrikeCandidate} options for
     * {@code minionId} at the
     * current {@link #range()} after filtering by once-per-round weapon rules and
     * active
     * {@link StrikeRestrictionPredicate}s. Falls back to {@link StrikeKind#NONE}
     * only when no other
     * legal strike option exists.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return unmodifiable list of legal strike candidates
     * @throws EngineInvalidArgumentException if {@code minionId} is null or not a
     *                                        participant
     */
    /**
     * Returns the UUID of the weapon or combat-effect source whose maneuver
     * committed
     * {@code minionId}'s initial strike during the current round, if any.
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return optional committed strike source UUID
     */
    public Optional<UUID> committedStrikeSource(UUID minionId) {
        return optionalId(isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? Attributes.ACTING_COMMITTED_STRIKE_SOURCE
                : Attributes.DEFENDING_COMMITTED_STRIKE_SOURCE);
    }

    /**
     * Returns {@code true} if {@code minionId}'s strike on the current pass is already committed
     * to a specific source or fixed strike (e.g., a maneuver-committed weapon/effect on pass 0,
     * a restricted additional-strike weapon, or {@code Meia Lua [CEL][POT]}'s fixed additional
     * hand strike).
     *
     * @param minionId acting or defending minion UUID, must not be null
     * @return {@code true} if the strike choice is already committed
     */
    public boolean isStrikeCommitted(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        if (strikePass() == 0 && committedStrikeSource(minionId).isPresent()) {
            return true;
        }
        if (strikePass() > 0) {
            boolean hasRestrictedWeapon = optionalId(isActingMinion(minionId)
                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON).isPresent();
            if (hasRestrictedWeapon) {
                return true;
            }
            if (net.vekn.vtes.cards.library.combat.CombatShard4StubHelpers
                    .hasActiveMeiaLuaAdditionalStrike(this, minionId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Computes the preview damage value for a legal {@link StrikeCandidate} when applicable
     * (currently plain {@link StrikeKind#HAND_STRIKE}, including {@link #effectiveStrength(UUID)},
     * {@link #handStrikeDamageBonus(UUID)}, and active {@code Meia Lua [CEL][POT]} +2 bonus),
     * or {@code null} for strikes whose damage is defined elsewhere.
     *
     * @param minionId  combatant minion UUID, must not be null
     * @param candidate legal strike candidate, must not be null
     * @return preview damage amount, or {@code null} when not applicable
     */
    public Integer previewStrikeDamage(UUID minionId, StrikeCandidate candidate) {
        Objects.requireNonNull(minionId, "minionId is null");
        Objects.requireNonNull(candidate, "candidate is null");
        if (candidate.kind() == StrikeKind.HAND_STRIKE
                && candidate.strikeDefinitionId() == null
                && candidate.sourceCardId() == null) {
            return Math.max(0, effectiveStrength(minionId) + handStrikeDamageBonus(minionId));
        }
        return null;
    }

    /**
     * Returns {@code true} if {@code equip} is temporarily locked until the next combat round.
     *
     * @param equip candidate equipment view, may be null
     * @return {@code true} when locked until next round
     */
    public boolean isEquipmentLockedUntilNextRound(View equip) {
        if (equip == null) {
            return false;
        }
        String stamp = id() + ":" + round();
        return stamp.equals(equip.optionalString(Attributes.STOLEN_EQUIPMENT_ROUND).orElse(null));
    }

    boolean canAffordStrikeDeclarationSurcharge(View striker, View opponent, StrikeCandidate candidate) {
        int extra = CombatModifier.strikeDeclarationExtraCost(game(), this, striker, opponent, candidate)
                + CombatStateSupport.effectStrikeDeclarationExtraCost(this, striker.id());
        if (extra <= 0) {
            return true;
        }
        if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), striker)) {
            return striker.optionalInteger(Attributes.BLOOD, 0) >= extra;
        }
        return striker.optionalInteger(Attributes.LIFE, 0) >= extra;
    }

    public List<StrikeCandidate> legalStrikeCandidates(UUID minionId) {
        return CombatStateSupport.legalStrikeCandidates(this, minionId);
    }

    /**
     * Validates and records a strike declared by {@code playerId}'s combatant
     * during
     * {@link CombatStep#CHOOSE_STRIKES}. Once both combatants have declared strikes
     * on the current
     * pass, immediately executes {@link CombatStep#RESOLVE_STRIKES} in priority
     * order
     * ({@code COMBAT_ENDS} &rarr; {@code FIRST_STRIKE} &rarr;
     * {@code NORMAL_STRIKE}).
     *
     * @param playerId                  Methuselah holding combat impulse, must not
     *                                  be null
     * @param kind                      strike classification, must not be null
     * @param weaponCardId              equipped weapon entity UUID (required for
     *                                  {@link StrikeKind#WEAPON_STRIKE})
     * @param sourceCardId              optional backing combat card or effect
     *                                  entity UUID
     * @param strikeDefinitionId        optional static strike or combat effect
     *                                  definition identifier
     * @param firstStrike               {@code true} if the strike carries First
     *                                  Strike timing
     * @param continueActionAfterCombat {@code true} if resolving Combat Ends should
     *                                  resume parent action unblocked
     * @throws EngineInvalidArgumentException if step, impulse, range, weapon,
     *                                        restriction, or duplicate declaration
     *                                        fails
     */
    public void chooseStrike(
            UUID playerId,
            StrikeKind kind,
            UUID weaponCardId,
            UUID sourceCardId,
            String strikeDefinitionId,
            boolean firstStrike,
            boolean continueActionAfterCombat) {
        CombatStateSupport.chooseStrike(
                this, playerId, kind, weaponCardId, sourceCardId,
                strikeDefinitionId, firstStrike, continueActionAfterCombat);
    }

    Optional<StrikeDefinition> resolveStrikeDefinition(
            UUID minionId,
            UUID sourceCardId,
            String strikeDefinitionId) {
        if (sourceCardId != null) {
            Optional<CombatEffectView> attachedEffect = findAttachedStrikeEffect(minionId, sourceCardId);
            if (attachedEffect.isPresent()) {
                Optional<StrikeDefinition> onEffect = attachedEffect.get().definition().strikeDefinition();
                if (onEffect.isPresent()) {
                    return onEffect;
                }
            }
        }
        if (strikeDefinitionId != null) {
            return game().combatEffectDefinitions()
                    .findById(strikeDefinitionId)
                    .flatMap(CombatEffectDefinition::strikeDefinition);
        }
        return Optional.empty();
    }

    private Optional<CombatEffectView> findAttachedStrikeEffect(UUID minionId, UUID sourceId) {
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            boolean matchesSubject = subject == null || minionId.equals(subject);
            boolean matchesId = sourceId.equals(effect.id())
                    || effect.sourceCardId().map(sourceId::equals).orElse(false);
            if (matchesSubject && matchesId && effect.hasRemainingUses()) {
                return Optional.of(effect);
            }
        }
        return Optional.empty();
    }

    void resolveStrikes() {
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setStep(CombatStep.RESOLVE_STRIKES);

        if (!isCombatantReadyAndStaying(actingMinionId()) || !isCombatantReadyAndStaying(defendingMinionId())) {
            cleanupStrikePassState();
            setPressContinues(false);
            enterEndOfRound();
            return;
        }

        DeclaredStrike acting = refreshDeclaredFirstStrike(
                actingMinionId(), actingDeclaredStrike().orElse(DeclaredStrike.none()));
        DeclaredStrike defending = refreshDeclaredFirstStrike(
                defendingMinionId(), defendingDeclaredStrike().orElse(DeclaredStrike.none()));
        if (acting.kind() == StrikeKind.COMBAT_ENDS && hasAttachedInPlayCard(defendingMinionId(), "100568")) {
            acting = DeclaredStrike.none();
        }
        if (defending.kind() == StrikeKind.COMBAT_ENDS && hasAttachedInPlayCard(actingMinionId(), "100568")) {
            defending = DeclaredStrike.none();
        }

        // Priority 1: Strike: Combat Ends resolves BEFORE First Strike and cancels all
        // opposing strikes.
        if (acting.kind() == StrikeKind.COMBAT_ENDS || defending.kind() == StrikeKind.COMBAT_ENDS) {
            set(Attributes.COMBAT_ENDED_BY_STRIKE, true);
            if ((acting.kind() == StrikeKind.COMBAT_ENDS && acting.continueActionAfterCombat())
                    || (defending.kind() == StrikeKind.COMBAT_ENDS && defending.continueActionAfterCombat())) {
                setContinueActionAfterCombat(true);
            }
            if (acting.kind() == StrikeKind.COMBAT_ENDS) {
                resolveSingleStrike(actingMinionId(), acting, defending, null);
                net.vekn.vtes.effects.standard.StandardGameActions.applyStrikeArchetypes(
                        game(), defendingMinion(), actingMinion(), StrikeKind.COMBAT_ENDS);
            }
            if (defending.kind() == StrikeKind.COMBAT_ENDS) {
                resolveSingleStrike(defendingMinionId(), defending, acting, null);
                net.vekn.vtes.effects.standard.StandardGameActions.applyStrikeArchetypes(
                        game(), actingMinion(), defendingMinion(), StrikeKind.COMBAT_ENDS);
            }
            cleanupStrikePassState();
            enterEndOfCombat();
            return;
        }

        if (acting.kind() == StrikeKind.DODGE) {
            net.vekn.vtes.effects.standard.StandardGameActions.applyStrikeArchetypes(
                    game(), defendingMinion(), actingMinion(), StrikeKind.DODGE);
        }
        if (defending.kind() == StrikeKind.DODGE) {
            net.vekn.vtes.effects.standard.StandardGameActions.applyStrikeArchetypes(
                    game(), actingMinion(), defendingMinion(), StrikeKind.DODGE);
        }

        // Priority 2: First Strike sub-phase
        boolean actingFirst = shouldResolveInPhase(acting, true);
        boolean defendingFirst = shouldResolveInPhase(defending, true);
        if (actingFirst || defendingFirst) {
            UUID actingFirstWeapon = snapshotValidDeclaredWeapon(actingMinionId(), acting);
            UUID defendingFirstWeapon = snapshotValidDeclaredWeapon(defendingMinionId(), defending);
            set(Attributes.LAST_DECLARED_ACTING_WEAPON, actingFirst ? actingFirstWeapon : null);
            set(Attributes.LAST_DECLARED_DEFENDING_WEAPON, defendingFirst ? defendingFirstWeapon : null);
            set(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, true);
            try {
                if (actingFirst) {
                    resolveSingleStrike(actingMinionId(), acting, defending, actingFirstWeapon);
                }
                if (defendingFirst) {
                    resolveSingleStrike(defendingMinionId(), defending, acting, defendingFirstWeapon);
                }
            } finally {
                set(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, false);
            }
            CombatStateSupport.flushPendingStealBlood(this);
            CombatStateSupport.applyPendingScorpionsTouchAttach(this);
            CombatStateSupport.applyPendingWitheringAttach(this);
            CombatStateSupport.applyOnDamageQueuedHooks(this);
            if (hasUnpreventedDamage()) {
                set(Attributes.RETURN_COMBAT_STEP, CombatStep.RESOLVE_STRIKES);
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(actingPlayerId());
                setStep(CombatStep.DAMAGE_RESOLUTION);
                return;
            }
            applyPendingBonecraftAttach();
            if (hasResolvedEndCombatAfterStrike()) {
                cleanupStrikePassState();
                endCombatViaEndOfRound();
                return;
            }
            if (!isCombatantReadyAndStaying(actingMinionId()) || !isCombatantReadyAndStaying(defendingMinionId())) {
                cleanupStrikePassState();
                setPressContinues(false);
                enterEndOfRound();
                return;
            }
        }

        // Priority 3: Normal Strike sub-phase
        resolveNormalStrikeSubPhase();
    }

    private void resumeNormalStrikesAfterFirstStrike() {
        setStep(CombatStep.RESOLVE_STRIKES);
        if (hasResolvedEndCombatAfterStrike()) {
            cleanupStrikePassState();
            endCombatViaEndOfRound();
            return;
        }
        if (!isCombatantReadyAndStaying(actingMinionId()) || !isCombatantReadyAndStaying(defendingMinionId())) {
            set(Attributes.TORPOR_INTERRUPTED_STEP, CombatStep.RESOLVE_STRIKES);
            setPressContinues(false);
            enterEndOfRound();
            return;
        }
        resolveNormalStrikeSubPhase();
    }

    private List<View> snapshotCombatRetainers(UUID ownerMinionId) {
        if (!game().hasView(ownerMinionId)) {
            return List.of();
        }
        View owner = game().getView(ownerMinionId);
        if (owner.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return List.of();
        }
        List<View> result = new ArrayList<>();
        for (View attached : owner.attachedViews()) {
            if (!attached.isActiveInPlay()
                    || attached.optionalInteger(Attributes.LIFE, 0) <= 0) {
                continue;
            }
            result.add(attached);
        }
        return result;
    }

    private void applyAttachedRetainerCombatDamage(
            UUID ownerMinionId, List<View> retainersAtStart, UUID opposingMinionId) {
        if (retainersAtStart.isEmpty() || !game().hasView(opposingMinionId)) {
            return;
        }
        View ownerMinion = game().optionalView(ownerMinionId).orElse(null);
        for (View attached : retainersAtStart) {
            Card card = attached.optionalCard().orElse(null);
            if (card == null) {
                continue;
            }
            if ("100593".equals(card.id())) {
                resolveDumaRafikiStrike(attached, opposingMinionId);
                continue;
            }
            if ("100819".equals(card.id())) {
                resolveGhoulRetainerStrike(ownerMinion, attached, opposingMinionId);
                continue;
            }
            String dmgRaw = card.get(Attributes.RETAINER_COMBAT_DAMAGE);
            if (dmgRaw == null || dmgRaw.isBlank()) {
                continue;
            }
            String reqClan = card.get(Attributes.RETAINER_COMBAT_HOST_CLAN);
            if (reqClan != null && !reqClan.isBlank()) {
                net.vekn.vtes.enums.Clan parsedClan = net.vekn.vtes.enums.Clan.fromName(reqClan).orElse(null);
                if (parsedClan == null
                        || ownerMinion == null
                        || !net.vekn.vtes.cards.CardRequirements.hasClan(parsedClan).test(game(), ownerMinion)) {
                    continue;
                }
            }
            if (Boolean.parseBoolean(card.get(Attributes.RETAINER_COMBAT_VS_ACTING_ONLY))
                    && !opposingMinionId.equals(actingMinionId())) {
                continue;
            }
            int dmg = Integer.parseInt(dmgRaw);
            String supRaw = card.get(Attributes.RETAINER_COMBAT_SUPERIOR_DAMAGE);
            if (supRaw != null && !supRaw.isBlank()
                    && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                    attached.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                dmg = Integer.parseInt(supRaw);
            }
            boolean closeOnly = Boolean.parseBoolean(card.get(Attributes.RETAINER_COMBAT_DAMAGE_CLOSE_ONLY));
            if (dmg > 0 && (!closeOnly || range() == CombatRange.CLOSE)) {
                addPendingDamagePacket(DamagePacket.builder()
                        .packetId(nextDamageSequence())
                        .targetMinionId(opposingMinionId)
                        .sourceKind(DamageSourceKind.RETAINER)
                        .sourceEntityId(attached.id())
                        .sourceCardId(card.id())
                        .damageType(DamageType.NORMAL)
                        .initialAmount(dmg)
                        .build());
            }
        }
    }

    private void resolveDumaRafikiStrike(View duma, UUID opposingMinionId) {
        if (range() != CombatRange.CLOSE || !game().hasView(opposingMinionId)) {
            return;
        }
        String choice = duma.optionalString(Attributes.DUMA_RAFIKI_CHOICE).orElse(null);
        duma.set(Attributes.DUMA_RAFIKI_CHOICE, (String) null);
        View opp = game().getView(opposingMinionId);
        List<View> oppWeapons = opp.attachedViews().stream()
                .filter(att -> att.isActiveInPlay()
                        && att.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
        if (!"DAMAGE".equalsIgnoreCase(choice)) {
            View targetWeapon = null;
            if (choice != null && !choice.isBlank()) {
                targetWeapon = oppWeapons.stream()
                        .filter(w -> choice.equals(w.id().toString()))
                        .findFirst()
                        .orElse(null);
            }
            if (targetWeapon == null && choice == null && !oppWeapons.isEmpty()) {
                targetWeapon = oppWeapons.getFirst();
            }
            if (targetWeapon != null) {
                net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), targetWeapon);
                return;
            }
        }
        addPendingDamagePacket(DamagePacket.builder()
                .packetId(nextDamageSequence())
                .targetMinionId(opposingMinionId)
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(duma.id())
                .sourceCardId("100593")
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
    }

    private void resolveGhoulRetainerStrike(View employer, View retainer, UUID opposingMinionId) {
        String choice = retainer.optionalString(Attributes.GHOUL_RETAINER_CHOICE).orElse(null);
        retainer.set(Attributes.GHOUL_RETAINER_CHOICE, (String) null);
        if (employer != null && !"DAMAGE".equalsIgnoreCase(choice)
                && !isGhoulRetainerWeaponForbidden(employer)) {
            String roundMarker = id() + ":" + round();
            List<View> eligibleWeapons = employer.attachedViews().stream()
                    .filter(att -> att.isActiveInPlay()
                            && !att.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                            && !hasUsedWeaponThisRound(att.id())
                            && !roundMarker.equals(
                            att.optionalString(Attributes.RETAINER_USED_WEAPON_ROUND).orElse(null))
                            && !isWeaponIdSuppressedThisRound(att.id())
                            && att.optionalCard().flatMap(Card::weaponDefinition)
                            .filter(w -> !w.oncePerCombat() || !hasUsedWeaponThisCombat(att.id()))
                            .filter(w -> round() >= w.minRound())
                            .filter(w -> w.strike().usableAt(range()))
                            .isPresent())
                    .toList();
            View chosenWeapon = null;
            if (choice != null && !choice.isBlank()) {
                chosenWeapon = eligibleWeapons.stream()
                        .filter(w -> choice.equals(w.id().toString()))
                        .findFirst()
                        .orElse(null);
            } else if (choice == null && !eligibleWeapons.isEmpty()) {
                chosenWeapon = eligibleWeapons.getFirst();
            }
            if (chosenWeapon != null) {
                WeaponDefinition weaponDef = chosenWeapon.optionalCard().flatMap(Card::weaponDefinition).orElseThrow();
                chosenWeapon.set(Attributes.RETAINER_USED_WEAPON_ROUND, roundMarker);
                markWeaponUsedThisRound(chosenWeapon.id());
                if (weaponDef.oncePerCombat()) {
                    markWeaponUsedThisCombat(chosenWeapon.id());
                }
                int beforeCount = pendingDamagePackets().size();
                DeclaredStrike retainerWeaponDeclared = DeclaredStrike.builder(StrikeKind.WEAPON_STRIKE)
                        .weaponCardId(chosenWeapon.id())
                        .sourceCardId(retainer.id())
                        .strikeDefinitionId(weaponDef.strike().id())
                        .build();
                // [LSJ 20080210]: Resolve full weapon strike (non-damage effects, self-damage side
                // effects, etc.) while tagging opposing damage packets as RETAINER damage from Ghoul Retainer.
                weaponDef.strike().resolve(
                        game(), this, employer, chosenWeapon, retainerWeaponDeclared, DeclaredStrike.none());
                List<DamagePacket> after = pendingDamagePackets();
                if (after.size() > beforeCount) {
                    List<DamagePacket> retagged = new ArrayList<>(after);
                    boolean changed = false;
                    for (int i = beforeCount; i < retagged.size(); i++) {
                        DamagePacket pkt = retagged.get(i);
                        if (!employer.id().equals(pkt.targetMinionId())) {
                            DamagePacket updated = DamagePacket.builder()
                                    .packetId(pkt.packetId())
                                    .targetMinionId(pkt.targetMinionId())
                                    .sourceKind(DamageSourceKind.RETAINER)
                                    .sourceEntityId(retainer.id())
                                    .sourceCardId("100819")
                                    .weaponEntityId(chosenWeapon.id())
                                    .damageType(pkt.damageType())
                                    .initialAmount(pkt.initialAmount())
                                    .preventedAmount(pkt.preventedAmount())
                                    .unpreventable(pkt.unpreventable())
                                    .fortitudeUnpreventable(pkt.fortitudeUnpreventable())
                                    .equipmentUnpreventable(pkt.equipmentUnpreventable())
                                    .onlyEquipmentOrStrikePreventable(pkt.onlyEquipmentOrStrikePreventable())
                                    .ignoresNonAggravatedImmunity(pkt.ignoresNonAggravatedImmunity())
                                    .cannotBeAggravated(pkt.cannotBeAggravated())
                                    .onlyPreventableByDisciplines(pkt.onlyPreventableByDisciplines())
                                    .usedDisciplines(pkt.usedDisciplines())
                                    .build();
                            retagged.set(i, updated);
                            changed = true;
                        }
                    }
                    if (changed) {
                        set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(retagged));
                    }
                }
                return;
            }
        }
        if (range() == CombatRange.CLOSE) {
            addPendingDamagePacket(DamagePacket.builder()
                    .packetId(nextDamageSequence())
                    .targetMinionId(opposingMinionId)
                    .sourceKind(DamageSourceKind.RETAINER)
                    .sourceEntityId(retainer.id())
                    .sourceCardId("100819")
                    .damageType(DamageType.NORMAL)
                    .initialAmount(1)
                    .build());
        }
    }

    private boolean isGhoulRetainerWeaponForbidden(View employer) {
        // [RTR 19960112]: Spiritual Protector forbids opposing minion's equipment, not retainers' equipment use.
        if (employer.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || employer.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return true;
        }
        if (attachedEffects().stream()
                .filter(e -> employer.id().equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().selfWeaponsForbidden())) {
            return true;
        }
        UUID oppId = isCombatant(employer.id()) ? opposingMinionId(employer.id()) : null;
        return oppId != null && attachedEffects().stream()
                .filter(e -> oppId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().opponentWeaponsForbidden());
    }

    private void resolveNormalStrikeSubPhase() {
        DeclaredStrike acting = actingDeclaredStrike().orElse(DeclaredStrike.none());
        DeclaredStrike defending = defendingDeclaredStrike().orElse(DeclaredStrike.none());
        View actingView = game().hasView(actingMinionId()) ? game().getView(actingMinionId()) : null;
        View defendingView = game().hasView(defendingMinionId()) ? game().getView(defendingMinionId()) : null;
        if (acting.kind() == StrikeKind.COMBAT_ENDS
                && CombatModifier.negatesOpposingCombatEnds(game(), this, actingView, defendingView)) {
            acting = DeclaredStrike.none();
        }
        if (defending.kind() == StrikeKind.COMBAT_ENDS
                && CombatModifier.negatesOpposingCombatEnds(game(), this, defendingView, actingView)) {
            defending = DeclaredStrike.none();
        }

        // Snapshot simultaneous pre-strike retainers & equipped weapons before normal-speed strikes
        // mutate attachments ([LSJ 20090616] Bestial Vengeance; Blessing of Durga Syn simultaneous steal).
        List<View> actingRetainersAtStart = strikePass() == 0 ? snapshotCombatRetainers(actingMinionId()) : List.of();
        List<View> defendingRetainersAtStart = strikePass() == 0
                ? snapshotCombatRetainers(defendingMinionId())
                : List.of();
        UUID actingNormalWeapon = snapshotValidDeclaredWeapon(actingMinionId(), acting);
        UUID defendingNormalWeapon = snapshotValidDeclaredWeapon(defendingMinionId(), defending);

        if (strikePass() == 0) {
            for (CombatEffectView effect : List.copyOf(attachedEffects())) {
                if (game().views().anyMatch(v -> effect.id().equals(v.id()))) {
                    boolean suppressedSource = effect.sourceCardId()
                            .filter(id -> game().hasView(id))
                            .map(game()::getView)
                            .map(v -> CombatModifier.isPermanentSuppressed(game(), v))
                            .orElse(false);
                    if (!suppressedSource) {
                        effect.definition().onBeforeStrikeResolve(game(), this, effect);
                    }
                }
            }
        }

        UUID pounceCanceled = optionalId(Attributes.POUNCE_FIRST_STRIKE_CANCELED_MINION).orElse(null);
        // [LSJ 20030307] [LSJ 20100119]: Snapshot effective strength before simultaneous normal-speed
        // strikes resolve so synchronous life-burn effects don't reduce dynamic-strength minions
        // (e.g., Shambling Hordes) during the same strike resolution pass.
        int actingStrengthSnap = effectiveStrength(actingMinionId());
        int defendingStrengthSnap = effectiveStrength(defendingMinionId());
        set("snapshotStrengthActing", actingStrengthSnap);
        set("snapshotStrengthDefending", defendingStrengthSnap);
        set(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, true);
        try {
            if (shouldResolveInPhase(acting, false) && !actingMinionId().equals(pounceCanceled)) {
                resolveSingleStrike(actingMinionId(), acting, defending, actingNormalWeapon);
            }
            if (shouldResolveInPhase(defending, false) && !defendingMinionId().equals(pounceCanceled)) {
                resolveSingleStrike(defendingMinionId(), defending, acting, defendingNormalWeapon);
            }
        } finally {
            set(Attributes.IN_SIMULTANEOUS_STRIKE_SUBPHASE, false);
            set("snapshotStrengthActing", (String) null);
            set("snapshotStrengthDefending", (String) null);
        }
        CombatStateSupport.flushPendingStealBlood(this);
        CombatStateSupport.applyPendingScorpionsTouchAttach(this);
        CombatStateSupport.applyPendingWitheringAttach(this);

        if (strikePass() == 0) {
            for (CombatEffectView effect : List.copyOf(attachedEffects())) {
                if (game().views().anyMatch(v -> effect.id().equals(v.id()))) {
                    boolean suppressedSource = effect.sourceCardId()
                            .filter(id -> game().hasView(id))
                            .map(game()::getView)
                            .map(v -> CombatModifier.isPermanentSuppressed(game(), v))
                            .orElse(false);
                    if (!suppressedSource) {
                        effect.definition().onStrikeResolve(game(), this, effect);
                    }
                }
            }
            applyAttachedRetainerCombatDamage(actingMinionId(), actingRetainersAtStart, defendingMinionId());
            applyAttachedRetainerCombatDamage(defendingMinionId(), defendingRetainersAtStart, actingMinionId());
            if (!hasResolvedEndCombatAfterStrike()) {
                if (defendingView != null) {
                    CombatModifier.applyNormalStrikeEnvironmentalDamage(game(), this, defendingView);
                }
                if (actingView != null) {
                    CombatModifier.applyNormalStrikeEnvironmentalDamage(game(), this, actingView);
                }
                if (range() == CombatRange.CLOSE) {
                    optionalId(Attributes.CONSCRIPTED_STATUE_DAMAGE_TARGET)
                            .filter(id -> isCombatant(id) && isCombatantReadyAndStaying(id))
                            .ifPresent(targetId -> addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(nextDamageSequence())
                                    .targetMinionId(targetId)
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(actingMinionId())
                                    .sourceCardId("100412")
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .build()));
                }
            }
        }

        set(Attributes.LAST_DECLARED_ACTING_WEAPON, shouldResolveInPhase(acting, false) ? actingNormalWeapon : null);
        set(Attributes.LAST_DECLARED_DEFENDING_WEAPON, shouldResolveInPhase(defending, false) ? defendingNormalWeapon : null);
        CombatStateSupport.applyOnDamageQueuedHooks(this);
        cleanupStrikePassState();

        if (hasUnpreventedDamage()) {
            set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.DAMAGE_RESOLUTION);
            return;
        }
        applyPendingBonecraftAttach();
        if (hasResolvedEndCombatAfterStrike()) {
            endCombatViaEndOfRound();
            return;
        }
        if (!isCombatantReadyAndStaying(actingMinionId()) || !isCombatantReadyAndStaying(defendingMinionId())) {
            set(Attributes.TORPOR_INTERRUPTED_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
            setPressContinues(false);
            enterEndOfRound();
            return;
        }
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setImpulsePlayer(actingPlayerId());
        setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }

    private static boolean shouldResolveInPhase(DeclaredStrike strike, boolean firstStrikePhase) {
        return strike.firstStrike() == firstStrikePhase
                && strike.kind() != StrikeKind.NONE
                && strike.kind() != StrikeKind.DODGE;
    }

    private boolean hasUndodgeableStrikes(UUID strikerId) {
        for (CombatEffectView eff : attachedEffects()) {
            if (Optional.of(strikerId).equals(eff.subjectId())
                    && eff.definition().undodgeableStrikes()) {
                return true;
            }
        }
        return false;
    }

    private void resolveSingleStrike(
            UUID strikerId, DeclaredStrike declared, DeclaredStrike opposing, UUID preValidatedWeaponId) {
        View striker = game().getView(strikerId);
        UUID oppTargetId = opposingMinionId(strikerId);
        if (declared.kind() != StrikeKind.COMBAT_ENDS
                && CombatStateSupport.hasStrikesAndRetainersNoEffect(this, oppTargetId)) {
            return;
        }
        boolean oppDodged = opposing.kind() == StrikeKind.DODGE
                || (isCombatant(oppTargetId) && hasDodged(oppTargetId));
        DeclaredStrike effectiveOpposing = (oppDodged && !hasUndodgeableStrikes(strikerId))
                ? DeclaredStrike.builder(StrikeKind.DODGE).build()
                : (opposing.kind() == StrikeKind.DODGE && hasUndodgeableStrikes(strikerId)
                ? DeclaredStrike.none()
                : opposing);
        int strikeStartIdx = pendingDamagePackets().size();
        switch (declared.kind()) {
            case NONE, DODGE -> {
                // No direct resolution effect
            }
            case HAND_STRIKE -> {
                List<DamagePacket> handSnapshot = pendingDamagePackets();
                if (declared.optionalSourceCardId().isPresent() || declared.optionalStrikeDefinitionId().isPresent()) {
                    resolveEffectStrike(strikerId, striker, declared, effectiveOpposing);
                } else {
                    StrikeDefinition.handStrike().resolve(game(), this, striker, null, declared, effectiveOpposing);
                }
                UUID meleeChosen = declared.optionalWeaponCardId().orElse(null);
                if (meleeChosen == null && declared.optionalSourceCardId().isPresent()) {
                    meleeChosen = findViewById(declared.optionalSourceCardId().get())
                            .flatMap(v -> v.optionalId(Attributes.TARGET_CARD))
                            .filter(id -> findViewById(id)
                                    .flatMap(View::optionalCard)
                                    .flatMap(Card::weaponDefinition)
                                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                    .orElse(false))
                            .orElse(null);
                }
                if (meleeChosen != null) {
                    consumeFiniteAggravatedStrikeEffects(strikerId, false, meleeChosen);
                } else {
                    tagNewHandStrikePackets(strikerId, handSnapshot.size());
                    consumeFiniteAggravatedStrikeEffects(strikerId, true, null);
                }
            }
            case WEAPON_STRIKE -> {
                UUID weaponId = declared.optionalWeaponCardId().orElse(null);
                if (weaponId != null) {
                    View weaponView = findViewById(weaponId).orElse(null);
                    boolean attachedValid = weaponView != null
                            && (weaponId.equals(preValidatedWeaponId)
                            || (weaponView.isInPlay()
                            && !weaponView.isContested()
                            && strikerId.equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))));
                    if (attachedValid) {
                        boolean suppressed = isWeaponDamageSuppressedThisRound(strikerId)
                                || isWeaponIdSuppressedThisRound(weaponId);
                        boolean cleaveEnhanced = weaponView.optionalBoolean(Attributes.CLEAVE_ENHANCED_WEAPON, false);
                        List<DamagePacket> snapshot = pendingDamagePackets();
                        Optional<WeaponDefinition> weaponOpt = weaponView.optionalCard().flatMap(Card::weaponDefinition);
                        weaponOpt.ifPresent(weapon -> {
                            DeclaredStrike weaponOpposing = (effectiveOpposing.kind() == StrikeKind.DODGE
                                    && CombatModifier.isWeaponStrikeUndodgeable(game(), this, striker, weapon))
                                    ? DeclaredStrike.none()
                                    : effectiveOpposing;
                            weapon.strike().resolve(
                                    game(), this, striker, weaponView, declared, weaponOpposing);
                        });
                        boolean isMelee = weaponOpt
                                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                .orElse(false);
                        if (suppressed) {
                            // [LSJ 19980216]: Weapon damage suppression does not protect the wielder
                            // from self-inflicted weapon damage.
                            List<DamagePacket> after = pendingDamagePackets();
                            List<DamagePacket> kept = new ArrayList<>(snapshot);
                            for (int i = snapshot.size(); i < after.size(); i++) {
                                DamagePacket pkt = after.get(i);
                                if (strikerId.equals(pkt.targetMinionId())) {
                                    kept.add(pkt.weaponEntityId() == null ? pkt.withWeaponEntityId(weaponId) : pkt);
                                }
                            }
                            set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
                        } else {
                            boolean meleeAgg = isMelee && hasAggravatedMeleeWeapon(strikerId, weaponId);
                            int weaponBonus = weaponOpt
                                    .map(w -> CombatModifier.weaponStrikeDamageBonus(game(), this, striker, weaponView, w))
                                    .orElse(0)
                                    + (isMelee ? aggravatedMeleeWeaponBonus(strikerId, weaponId) : 0)
                                    + (cleaveEnhanced ? 1 : 0);
                            List<DamagePacket> after = new ArrayList<>(pendingDamagePackets());
                            boolean changed = false;
                            for (int i = snapshot.size(); i < after.size(); i++) {
                                DamagePacket pkt = after.get(i);
                                DamagePacket updated = pkt.weaponEntityId() == null
                                        ? pkt.withWeaponEntityId(weaponId)
                                        : pkt;
                                if (cleaveEnhanced && !strikerId.equals(updated.targetMinionId())
                                        && updated.sourceKind() == DamageSourceKind.MINION) {
                                    updated = updated.withIgnoresNonAggravatedImmunity(true);
                                }
                                if (meleeAgg && !strikerId.equals(updated.targetMinionId())
                                        && updated.sourceKind() == DamageSourceKind.MINION
                                        && updated.damageType() != DamageType.AGGRAVATED) {
                                    updated = updated.withDamageType(DamageType.AGGRAVATED);
                                }
                                if (updated != pkt) {
                                    after.set(i, updated);
                                    changed = true;
                                }
                            }
                            if (weaponBonus != 0 && after.size() > snapshot.size()) {
                                for (int i = after.size() - 1; i >= snapshot.size(); i--) {
                                    DamagePacket pkt = after.get(i);
                                    if (pkt.initialAmount() > 0 && !strikerId.equals(pkt.targetMinionId())
                                            && pkt.sourceKind() == DamageSourceKind.MINION) {
                                        int adjusted = Math.max(0, pkt.initialAmount() + weaponBonus);
                                        if (adjusted == 0) {
                                            after.remove(i);
                                        } else {
                                            after.set(i, pkt.withInitialAmount(adjusted));
                                        }
                                        changed = true;
                                        break;
                                    }
                                }
                            }
                            if (changed) {
                                set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                            }
                        }
                        CombatStateSupport.applyAmmoEffectsAfterWeaponStrike(
                                this, strikerId, weaponId, effectiveOpposing, suppressed);
                        if (isMelee) {
                            consumeFiniteAggravatedStrikeEffects(strikerId, false, weaponId);
                        }
                    }
                }
            }
            case SPECIAL, COMBAT_ENDS -> {
                UUID weaponId = declared.optionalWeaponCardId().orElse(null);
                if (declared.kind() == StrikeKind.COMBAT_ENDS && weaponId != null) {
                    View weaponView = findViewById(weaponId).orElse(null);
                    if (weaponView != null
                            && weaponView.isInPlay()
                            && !weaponView.isContested()
                            && (weaponId.equals(preValidatedWeaponId)
                            || strikerId.equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null)))) {
                        weaponView.optionalCard()
                                .flatMap(Card::weaponDefinition)
                                .ifPresent(weapon -> weapon.strike().resolve(
                                        game(), this, striker, weaponView, declared, effectiveOpposing));
                    }
                } else {
                    resolveEffectStrike(strikerId, striker, declared, effectiveOpposing);
                }
            }
        }
        if (declared.kind() == StrikeKind.HAND_STRIKE
                || declared.kind() == StrikeKind.WEAPON_STRIKE
                || declared.kind() == StrikeKind.SPECIAL) {
            CombatStateSupport.applyTargetHeadPrePreventionBonus(this, strikerId, strikeStartIdx);
            CombatStateSupport.redirectTargetRetainerPackets(this, strikerId, strikeStartIdx);
        }
    }

    private void resolveEffectStrike(
            UUID strikerId,
            View striker,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        CombatEffectView effectView = declared.optionalSourceCardId()
                .flatMap(sourceId -> findAttachedStrikeEffect(strikerId, sourceId))
                .orElse(null);
        View sourceView = effectView != null
                ? effectView
                : declared.optionalSourceCardId().flatMap(this::findViewById).orElse(null);
        Optional<StrikeDefinition> strikeDef = effectView != null
                ? effectView.definition().strikeDefinition()
                : declared.optionalStrikeDefinitionId()
                .flatMap(defId -> game().combatEffectDefinitions().findById(defId))
                .flatMap(CombatEffectDefinition::strikeDefinition);
        List<DamagePacket> snapshot = pendingDamagePackets();
        strikeDef.ifPresent(def -> {
            def.resolve(game(), this, striker, sourceView, declared, opposing);
            if (effectView != null) {
                CombatStateSupport.stampUsedDisciplinesOnNewPackets(
                        this, snapshot.size(), effectView.optionalString(Attributes.EFFECT_USED_DISCIPLINES).orElse(null));
            }
            int effectBonus = CombatModifier.effectStrikeDamageBonus(game(), this, striker, def);
            UUID opposingMinionId = opposingMinionId(striker.id());
            if (effectBonus != 0 && opposingMinionId != null) {
                List<DamagePacket> after = new ArrayList<>(pendingDamagePackets());
                boolean modified = false;
                for (int i = snapshot.size(); i < after.size(); i++) {
                    DamagePacket pkt = after.get(i);
                    if (opposingMinionId.equals(pkt.targetMinionId()) && pkt.initialAmount() > 0) {
                        int adjusted = Math.max(0, pkt.initialAmount() + effectBonus);
                        if (adjusted == 0) {
                            after.remove(i);
                            i--;
                        } else {
                            after.set(i, pkt.withInitialAmount(adjusted));
                        }
                        modified = true;
                    }
                }
                if (modified) {
                    set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                }
            }
        });
        boolean endsCombatAfterStrike = (effectView != null && effectView.definition().endCombatAfterStrike())
                || declared.optionalStrikeDefinitionId()
                .flatMap(defId -> game().combatEffectDefinitions().findById(defId))
                .map(CombatEffectDefinition::endCombatAfterStrike)
                .orElse(false);
        if (endsCombatAfterStrike) {
            markEndCombatAfterStrikeResolved();
        }
        if (effectView != null && game().views().anyMatch(v -> effectView.id().equals(v.id()))
                && effectView.consumeUse()) {
            reconcile();
        }
    }

    Optional<View> findViewById(UUID entityId) {
        return game().views().filter(v -> entityId.equals(v.id())).findFirst();
    }

    private void cleanupStrikePassState() {
        boolean enteringDamageResolution = hasUnpreventedDamage();
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if (effect.duration() == CombatEffectDuration.STRIKE
                    && (!enteringDamageResolution
                    || (effect.definition().preventionSpecs().isEmpty()
                    && effect.definition().mendingBloodCostPerPoint() <= 1
                    && !CombatStateSupport.isAimEffectId(effect.definition().id())))) {
                game().removeEntity(effect.id());
            }
        }
        reconcile();
        set(Attributes.ACTING_DODGED, false);
        set(Attributes.DEFENDING_DODGED, false);
        getEntity().set(Attributes.POUNCE_FIRST_STRIKE_CANCELED_MINION, null);
        clearDeclaredStrikes();
    }

    private void advanceAfterConsecutivePasses() {
        switch (step()) {
            case BEFORE_RANGE -> {
                CombatStateSupport.enqueueWeatherControlDamage(this);
                CombatStep nextStep = (optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)
                        || optionalBoolean(Attributes.GANG_TACTICS_CLOSE_RANGE, false)
                        || optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false))
                        ? CombatStep.BEFORE_STRIKES
                        : CombatStep.DETERMINE_RANGE;
                if (hasUnpreventedDamage()) {
                    set(Attributes.RETURN_COMBAT_STEP, nextStep);
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    setImpulsePlayer(actingPlayerId());
                    setStep(CombatStep.DAMAGE_RESOLUTION);
                } else {
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    setImpulsePlayer(actingPlayerId());
                    setStep(nextStep);
                }
            }
            case DETERMINE_RANGE -> {
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(actingPlayerId());
                setStep(CombatStep.BEFORE_STRIKES);
            }
            case BEFORE_STRIKES -> {
                clearDeclaredStrikes();
                set(Attributes.STRIKE_PASS, 0);
                set(Attributes.STRIKE_PASS_PLAYED_CARDS, "");
                set(Attributes.HAND_DAMAGE_INFLICTED_PASS_ACTING, false);
                set(Attributes.HAND_DAMAGE_INFLICTED_PASS_DEFENDING, false);
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(actingPlayerId());
                setStep(CombatStep.CHOOSE_STRIKES);
            }
            case DAMAGE_RESOLUTION -> completeDamageResolution();
            case GAIN_ADDITIONAL_STRIKE -> advanceFromGainAdditionalStrike();
            case PRESS -> enterEndOfRound();
            case END_OF_ROUND -> completeEndOfRound();
            case END_OF_COMBAT -> finishCombat();
            default -> throw TraceContext.of(this, "advanceAfterConsecutivePasses")
                    .invalidArgument("Step " + step() + " does not advance via consecutive passes")
                    .build();
        }
    }

    /**
     * Sets combat range during {@link CombatStep#BEFORE_RANGE} (skipping
     * {@link CombatStep#DETERMINE_RANGE} for the current round) and optionally commits
     * {@code minionId}'s initial strike this round to {@code committedStrikeSourceId}
     * (e.g., {@code Sniper Rifle}).
     *
     * @param minionId                the combatant setting the range, must not be null
     * @param newRange                the target combat range, must not be null
     * @param committedStrikeSourceId optional weapon/effect UUID committed as initial strike
     */
    public void setRangeBeforeDetermine(UUID minionId, CombatRange newRange, UUID committedStrikeSourceId) {
        Objects.requireNonNull(minionId, "minionId is null");
        Objects.requireNonNull(newRange, "newRange is null");
        if (isRangeSetThisRound()) {
            return;
        }
        setRange(newRange);
        set(Attributes.RANGE_SET_THIS_ROUND, true);
        if (committedStrikeSourceId != null) {
            set(minionId.equals(actingMinionId())
                            ? Attributes.ACTING_COMMITTED_STRIKE_SOURCE
                            : Attributes.DEFENDING_COMMITTED_STRIKE_SOURCE,
                    committedStrikeSourceId);
        }
        set(Attributes.CONSECUTIVE_PASSES, 0);
        recordCombatLog("RANGE_CHANGE", minionId,
                "Set range to " + newRange.name() + " (skipping Determine Range)");
    }

    /**
     * Returns {@code true} if combat range has already been set for the current round (skipping
     * {@link CombatStep#DETERMINE_RANGE} and preventing subsequent range-setting effects per
     * {@code [RTR 19970630]}).
     *
     * @return {@code true} when range is already set this round
     */
    public boolean isRangeSetThisRound() {
        return optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)
                || optionalBoolean(Attributes.GANG_TACTICS_CLOSE_RANGE, false)
                || optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false);
    }

    /**
     * Applies a {@link DamagePreventionSpec} owned by {@code playerId}'s combatant
     * to reduce
     * remaining damage on a specific {@link DamagePacket} during
     * {@link CombatStep#DAMAGE_RESOLUTION}.
     * If all pending packets reach zero remaining damage, automatically resolves
     * damage and exits
     * {@link CombatStep#DAMAGE_RESOLUTION}; otherwise transfers impulse to the
     * opposing Methuselah.
     *
     * @param playerId Methuselah holding combat impulse, must not be null
     * @param sourceId UUID of the {@link CombatEffectView} or backing card
     *                 providing prevention, must not be null
     * @param grantId  identifier of the {@link DamagePreventionSpec} on
     *                 {@code sourceId}, must not be blank
     * @param packetId monotonic ID of the target {@link DamagePacket}, must be
     *                 non-negative
     * @param amount   strictly positive damage points to prevent (clamped by packet
     *                 remaining and grant budget)
     * @throws EngineInvalidArgumentException if step, impulse, packet, target,
     *                                        filter, budget, or usage validation
     *                                        fails
     */
    public void preventDamage(UUID playerId, UUID sourceId, String grantId, int packetId, int amount) {
        TraceContext context = TraceContext.of(this, "preventDamage")
                .argument("playerId", playerId)
                .argument("sourceId", sourceId)
                .argument("grantId", grantId)
                .argument("packetId", packetId)
                .argument("amount", amount)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(sourceId, "SourceId is null")
                .requireNonNull(grantId, "GrantId is null")
                .enter();
        String trimmedGrantId = grantId.trim();
        context.require(() -> !trimmedGrantId.isEmpty(), "GrantId must not be blank");
        context.require(() -> packetId >= 0, "PacketId must be non-negative");
        context.require(() -> amount > 0, "Prevention amount must be positive");
        context.require(() -> step() == CombatStep.DAMAGE_RESOLUTION,
                "Cannot prevent damage outside DAMAGE_RESOLUTION");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold combat impulse");

        UUID minionId = combatantForPlayer(playerId);
        DamagePacket packet = pendingDamagePackets().stream()
                .filter(p -> p.packetId() == packetId)
                .findFirst()
                .orElseThrow(() -> context.invalidArgument("Unknown damage packet ID " + packetId).build());
        context.require(() -> packet.remaining() > 0, "Damage packet already has zero remaining damage");
        context.require(() -> !packet.unpreventable(), "Damage packet is unpreventable");
        boolean targetsControlled = minionId.equals(packet.targetMinionId())
                || isAttachedToMinion(minionId, packet.targetMinionId());
        context.require(() -> targetsControlled, "Player cannot prevent damage targeting opposing side");

        GrantSource<DamagePreventionSpec> match = findMatchingPreventionSpec(minionId, sourceId, trimmedGrantId,
                context);
        DamagePreventionSpec spec = match.grant();
        View sourceView = match.sourceView();
        String token = usageToken(minionId, sourceView.id(), spec.grantId());

        if (isEquipmentForbidden(minionId)) {
            context.require(() -> !isEquipmentPreventionSource(sourceView),
                    "Equipment cannot be used during this combat");
        }
        if (spec.initialStrikeOnly()) {
            context.require(() -> strikePass() == 0,
                    "Damage prevention grant is only usable against the initial strike");
        }
        View preventingMinion = game().getView(minionId);
        boolean alreadyPaidInStep = isPaidPreventionGrantInStep(sourceView.id(), spec.grantId());
        if (spec.bloodCost() > 0 && !alreadyPaidInStep) {
            context.require(() -> preventingMinion.optionalInteger(Attributes.BLOOD, 0) >= spec.bloodCost(),
                    "Minion lacks blood required to activate damage prevention grant");
        }
        int remainingBudget = remainingPreventionBudget(spec, token, sourceView);
        context.require(() -> remainingBudget > 0,
                "Damage prevention grant usage exhausted");
        context.require(() -> spec.matches(game(), this, packet),
                "Damage prevention spec does not match packet type or source");
        if (packet.fortitudeUnpreventable()) {
            boolean requiresFortitude = isFortitudePreventionSource(sourceView);
            context.require(() -> !requiresFortitude,
                    "Damage cannot be prevented by cards requiring Fortitude");
        }
        if (packet.equipmentUnpreventable()) {
            boolean isEquip = isEquipmentPreventionSource(sourceView);
            context.require(() -> !isEquip,
                    "Damage cannot be prevented by equipment");
        }
        if (packet.onlyEquipmentOrStrikePreventable()) {
            boolean isEquip = isEquipmentPreventionSource(sourceView);
            boolean isStrike = sourceView instanceof CombatEffectView cev
                    && cev.definition().strikeDefinition().isPresent();
            context.require(() -> isEquip || isStrike,
                    "Damage can only be prevented by equipment or other strikes");
        }
        Set<String> sourceDiscs = CombatStateSupport.preventionSourceDisciplines(game(), sourceView);
        context.require(() -> packet.allowsPreventionByDisciplines(sourceDiscs),
                "Damage can only be prevented by cards requiring permitted Disciplines");
        context.require(() -> amount <= remainingBudget,
                "Prevention amount exceeds grant capacity of " + remainingBudget);

        int applied = Math.min(amount, packet.remaining());
        if (spec.bloodCost() > 0 && !alreadyPaidInStep) {
            net.vekn.vtes.effects.standard.StandardGameActions.payBlood(preventingMinion, spec.bloodCost());
            if (spec.usage() != CombatGrantUsage.UNLIMITED
                    && (remainingBudget == Integer.MAX_VALUE || remainingBudget > applied)) {
                addToken(Attributes.PAID_PREVENTION_GRANTS_STEP, token);
            }
        }
        updateDamagePacket(packet.withAdditionalPrevention(applied));
        recordCombatLog("PREVENTION", minionId,
                combatantDisplayName(minionId) + " prevents " + applied + " damage (packet #" + packetId + ")");
        if (sourceView instanceof CombatEffectView effView) {
            effView.definition().onPreventedPacket(game(), this, effView, packet, applied);
        }
        net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR.recordPokerPrevention(
                game(), this, isFortitudePreventionSource(sourceView), packet, applied);
        consumePreventionBudget(spec, token, sourceView, remainingBudget, applied);

        if (!hasUnpreventedDamage()) {
            completeDamageResolution();
        } else {
            recordImpulsePlay(playerId);
        }
        context.leave();
    }

    /**
     * Applies {@code amount} damage prevention directly to {@code packetId} from an
     * external
     * non-combatant effect (such as Martyr's Resilience) during
     * {@link CombatStep#DAMAGE_RESOLUTION},
     * completing damage resolution if no unprevented damage remains.
     *
     * @param packetId target damage packet ID
     * @param amount   positive prevention amount
     */
    public void applyExternalPrevention(int packetId, int amount) {
        if (step() != CombatStep.DAMAGE_RESOLUTION || amount <= 0) {
            return;
        }
        applyPreventionToPacket(packetId, amount, true);
    }

    /**
     * Applies {@code amount} prevention directly to queued {@code packetId} during strike resolution
     * (e.g., {@code Forearm Block}, {@code Gemini's Mirror [OBF]}) without completing damage
     * resolution prematurely.
     *
     * @param packetId target damage packet ID
     * @param amount   positive prevention amount
     */
    public void applyPreDamagePrevention(int packetId, int amount) {
        if (amount <= 0) {
            return;
        }
        applyPreventionToPacket(packetId, amount, false);
    }

    private void applyPreventionToPacket(int packetId, int amount, boolean completeIfCleared) {
        pendingDamagePackets().stream()
                .filter(p -> p.packetId() == packetId && p.remaining() > 0 && !p.unpreventable())
                .findFirst()
                .ifPresent(packet -> {
                    int applied = Math.min(amount, packet.remaining());
                    updateDamagePacket(packet.withAdditionalPrevention(applied));
                    recordCombatLog("PREVENTION", packet.targetMinionId(),
                            combatantDisplayName(packet.targetMinionId()) + " prevents " + applied
                                    + " damage (packet #" + packetId + ")");
                    if (completeIfCleared) {
                        if (!hasUnpreventedDamage()) {
                            completeDamageResolution();
                        } else if (applied > 0) {
                            set(Attributes.CONSECUTIVE_PASSES, 0);
                        }
                    }
                });
    }

    boolean isEquipmentPreventionSource(View sourceView) {
        return resolvePreventionSourceCard(sourceView)
                .map(card -> "Equipment".equals(card.get(Card.TYPE)) && !card.isLocation())
                .orElse(false);
    }

    boolean isContinuousAttachedSourceUnavailable(UUID minionId, CombatEffectView effect) {
        if (!effect.definition().usableSteps().isEmpty() || !effect.definition().autoAttachInCombat()) {
            return false;
        }
        UUID srcId = effect.sourceCardId().orElse(null);
        if (srcId == null || minionId.equals(srcId) || !game().hasView(srcId)) {
            return false;
        }
        View src = game().getView(srcId);
        if (!(src instanceof CardView)) {
            return false;
        }
        boolean isPermanentAttachment = src.optionalCard()
                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))
                        || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
        if (!isPermanentAttachment) {
            return false;
        }
        return !src.isActiveInPlay()
                || !Optional.of(minionId).equals(src.attachedToId());
    }

    private Optional<Card> resolvePreventionSourceCard(View sourceView) {
        if (sourceView instanceof CombatEffectView effectView) {
            return effectView.optionalCardId()
                    .map(cardId -> game().cards().byId(cardId));
        }
        return sourceView != null ? sourceView.optionalCard() : Optional.empty();
    }

    private GrantSource<DamagePreventionSpec> findMatchingPreventionSpec(
            UUID minionId,
            UUID sourceId,
            String grantId,
            TraceContext context) {
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            boolean matchesSubject = subject == null || minionId.equals(subject);
            boolean matchesSource = sourceId.equals(effect.id())
                    || effect.sourceCardId().map(sourceId::equals).orElse(false);
            if (matchesSubject && matchesSource && effect.hasRemainingUses()) {
                for (DamagePreventionSpec spec : effect.definition().preventionSpecs()) {
                    if (spec.grantId().equals(grantId)) {
                        String token = usageToken(minionId, effect.id(), spec.grantId());
                        int effectiveAmount = effectivePreventionSpecAmount(spec, effect);
                        boolean midBudget = remainingPreventionBudget(spec, token, effect) < effectiveAmount
                                || isStepActivePreventionGrant(token);
                        if (!midBudget && isContinuousAttachedSourceUnavailable(minionId, effect)) {
                            continue;
                        }
                        return new GrantSource<>(effect, spec);
                    }
                }
            }
        }
        throw context.invalidArgument("Matching damage prevention grant not found").build();
    }

    boolean isAttachedToMinion(UUID minionId, UUID candidateEntityId) {
        View minion = game().getView(minionId);
        return minion.attachedViews().stream().anyMatch(v -> candidateEntityId.equals(v.id()));
    }

    private void completeDamageResolution() {
        applyPendingDamageAndMending();
        CombatStateSupport.checkEyeOfHeavenBurnWatch(this);
        // Reactive strike-resolution damage effects (e.g., Blood of Acid [ANK 20170427]) may enqueue
        // environmental damage packets during applyPendingDamageAndMending(); give the target a
        // fresh prevention pass before leaving DAMAGE_RESOLUTION.
        if (hasUnpreventedDamage()) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.DAMAGE_RESOLUTION);
            return;
        }
        applyPendingBonecraftAttach();
        // Abyssal Hunter (100014) [PIB 20110818]: burn if ranged aggravated damage was inflicted (even if prevented).
        optionalId("abyssalHunterBurnPending").ifPresent(hunterId -> {
            set("abyssalHunterBurnPending", (UUID) null);
            if (game().hasView(hunterId)) {
                View hunter = game().getView(hunterId);
                if (hunter.isInPlay()) {
                    net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), hunter);
                }
            }
        });
        net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR
                .checkPokerBurnAfterDamageResolution(game(), this);
        CombatStateSupport.expireDamageResolutionPreventionState(this);
        CombatStep returnStep = returnCombatStep().orElse(CombatStep.GAIN_ADDITIONAL_STRIKE);
        getEntity().set(Attributes.RETURN_COMBAT_STEP, null);
        markDirty();
        if (returnStep == CombatStep.RESOLVE_STRIKES) {
            resumeNormalStrikesAfterFirstStrike();
        } else if (returnStep == CombatStep.END_OF_COMBAT) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.END_OF_COMBAT);
            recordCombatLog("COMBAT_END", null, "Combat ended");
        } else if (returnStep == CombatStep.GAIN_ADDITIONAL_STRIKE && hasResolvedEndCombatAfterStrike()) {
            endCombatViaEndOfRound();
        } else if (!isCombatantReadyAndStaying(actingMinionId())
                || !isCombatantReadyAndStaying(defendingMinionId())) {
            set(Attributes.TORPOR_INTERRUPTED_STEP, returnStep);
            setPressContinues(false);
            enterEndOfRound();
        } else {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(returnStep);
        }
    }

    /**
     * Resolves all remaining unprevented {@link DamagePacket}s in
     * {@link Attributes#PENDING_DAMAGE_PACKETS}
     * according to VEKN rules (normal damage mended before aggravated damage on
     * vampires, life deduction
     * on allies/Imbued/retainers with {@link Region#INCAPACITATED} for zero-life
     * Imbued), records
     * blood lost to damage and inflicted damage counters, clears pending packets,
     * and enqueues a
     * game-state check.
     */
    private void applyPendingDamageAndMending() {
        Map<UUID, List<DamagePacket>> byTarget = new LinkedHashMap<>();
        for (DamagePacket packet : pendingDamagePackets()) {
            if (packet.remaining() > 0) {
                byTarget.computeIfAbsent(packet.targetMinionId(), ignored -> new ArrayList<>()).add(packet);
            }
        }
        // Clear current packets BEFORE applying target damage so reactive onDamageInflicted
        // callbacks (e.g., Blood of Acid) can enqueue fresh environmental packets for a
        // subsequent DAMAGE_RESOLUTION prevention pass without being wiped out.
        clearPendingDamagePackets();
        // [LSJ 20090617-2]: If simultaneous damage targets both Ilomba (100956) and its host,
        // apply them in the order chosen by the controller via ILOMBA_DAMAGE_ORDER.
        List<Map.Entry<UUID, List<DamagePacket>>> orderedTargets = new ArrayList<>(byTarget.entrySet());
        String ilombaOrder = optionalString(Attributes.ILOMBA_DAMAGE_ORDER).orElse("ILOMBA_FIRST");
        set(Attributes.ILOMBA_DAMAGE_ORDER, (String) null);
        if ("HOST_FIRST".equalsIgnoreCase(ilombaOrder)) {
            orderedTargets.sort((a, b) -> Boolean.compare(isIlombaView(a.getKey()), isIlombaView(b.getKey())));
        } else {
            orderedTargets.sort((a, b) -> Boolean.compare(isIlombaView(b.getKey()), isIlombaView(a.getKey())));
        }
        for (Map.Entry<UUID, List<DamagePacket>> entry : orderedTargets) {
            CombatStateSupport.applyTargetDamage(this, entry.getKey(), entry.getValue());
        }
        syncNarShepthaSwap();
        if (optionalBoolean("combatHadHandSizeEffect", false) || hasCombatHandSizeEffect()) {
            net.vekn.vtes.events.GameEventHandler.syncCombatHandSizes(game());
        }
        CombatStateSupport.cleanupResolvedAimEffects(this);
        game().queue().push(Events.checkGameState());
    }

    private boolean isIlombaView(UUID targetId) {
        return targetId != null && game().hasView(targetId)
                && "100956".equals(game().getView(targetId).optionalCardId().orElse(null));
    }

    /**
     * Returns {@code true} if either combatant currently has a combat-scoped hand-size modifier
     * ({@code Raptor [ANI]} {@code 101545}, {@code Nar-Sheptha} {@code 101264}, or
     * {@link Attributes#COMBAT_HAND_SIZE_BONUS}).
     *
     * @return {@code true} if a combat-scoped hand-size effect is active
     */
    public boolean hasCombatHandSizeEffect() {
        for (UUID cid : List.of(actingMinionId(), defendingMinionId())) {
            if (cid == null || !game().hasView(cid)) {
                continue;
            }
            View m = game().getView(cid);
            if (!m.isAnyContested() && m.integerValue(Attributes.COMBAT_HAND_SIZE_BONUS, 0).value() != 0) {
                return true;
            }
            boolean hasRetainerHandMod = m.attachedViews().stream().anyMatch(att -> att.isActiveInPlay()
                    && (att.hasCardId("101264")
                    || (att.hasCardId("101545")
                    && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                    att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))));
            if (hasRetainerHandMod) {
                return true;
            }
        }
        return false;
    }

    /**
     * Reverts a {@code Nar-Sheptha} ({@code 101264}) acting/defending role swap immediately if
     * Nar-Sheptha leaves play, is stolen, becomes contested, or is suppressed mid-combat
     * ({@code [ANK 20211022]}).
     */
    public void syncNarShepthaSwap() {
        UUID swapperId = optionalId(Attributes.NAR_SHEPTHA_SWAPPED_BY).orElse(null);
        if (swapperId == null) {
            return;
        }
        UUID origActing = optionalId(Attributes.NAR_SHEPTHA_ORIGINAL_ACTING).orElse(null);
        UUID origDefending = optionalId(Attributes.NAR_SHEPTHA_ORIGINAL_DEFENDING).orElse(null);
        boolean stillActive = game().hasView(swapperId) && origActing != null;
        if (stillActive) {
            View swapper = game().getView(swapperId);
            stillActive = swapper.isActiveInPlay()
                    && swapper.attachedToId().map(origActing::equals).orElse(false);
        }
        if (!stillActive && origActing != null && origDefending != null) {
            set(Attributes.NAR_SHEPTHA_SWAPPED_BY, (UUID) null);
            set(Attributes.NAR_SHEPTHA_ORIGINAL_ACTING, (UUID) null);
            set(Attributes.NAR_SHEPTHA_ORIGINAL_DEFENDING, (UUID) null);
            set(Attributes.ACTING_MINION, origActing);
            set(Attributes.DEFENDING_MINION, origDefending);
            if (game().hasView(origActing)) {
                set(Attributes.ACTING_PLAYER, game().getView(origActing).controllerId());
            }
            if (game().hasView(origDefending)) {
                set(Attributes.DEFENDING_PLAYER, game().getView(origDefending).controllerId());
            }
        }
    }

    /**
     * Inflicts unpreventable normal damage on {@code targetId} after combat ends (for cards such
     * as {@code Loving Agony} or {@code Riposte}), routing vampires through normal mending and
     * allies through life deduction.
     *
     * @param targetId target minion UUID, may be null
     * @param amount   positive damage amount to inflict
     */
    public void applyPostCombatUnpreventableDamage(UUID targetId, int amount) {
        CombatStateSupport.applyPostCombatUnpreventableDamage(this, targetId, amount);
    }

    boolean hasEffectFirstStrike(
            UUID minionId, StrikeKind kind, WeaponDefinition weaponDef, StrikeDefinition strikeDef) {
        View striker = findViewById(minionId).orElse(null);
        UUID oppId = opposingMinionId(minionId);
        View opp = oppId != null ? findViewById(oppId).orElse(null) : null;
        if (CombatModifier.hasInnateFirstStrike(game(), this, striker, opp)) {
            return true;
        }
        for (CombatEffectView effect : attachedEffects()) {
            if (!Optional.of(minionId).equals(effect.subjectId())) {
                continue;
            }
            CombatEffectDefinition.FirstStrikeScope scope = effect.definition().firstStrikeScope();
            if (scope == CombatEffectDefinition.FirstStrikeScope.ALL) {
                return true;
            }
            if (scope == CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY && strikePass() == 0) {
                int targetRound = effect.optionalInteger(Attributes.FOREARM_BLOCK_FIRST_STRIKE_ROUND, 0);
                if (targetRound <= 0 || round() == targetRound) {
                    return true;
                }
            }
            if (scope == CombatEffectDefinition.FirstStrikeScope.HAND_AND_MELEE) {
                if (kind == StrikeKind.HAND_STRIKE) {
                    return true;
                }
                if (kind == StrikeKind.WEAPON_STRIKE
                        && weaponDef != null
                        && weaponDef.weaponType() == WeaponDefinition.WeaponType.MELEE) {
                    return true;
                }
                if (kind == StrikeKind.SPECIAL
                        && strikeDef != null
                        && strikeDef.bonusDamage().isPresent()
                        && strikeDef.allowedRanges().equals(Set.of(CombatRange.CLOSE))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasResolvedEndCombatAfterStrike() {
        return optionalBoolean(Attributes.END_COMBAT_AFTER_STRIKE_RESOLVED, false);
    }

    /**
     * Marks that a combat-ending-after-strike resolution (e.g., {@code Anesthetic Touch},
     * {@code Autonomic Mastery [DOM]}) has actually resolved on the current strike pass.
     */
    public void markEndCombatAfterStrikeResolved() {
        set(Attributes.END_COMBAT_AFTER_STRIKE_RESOLVED, true);
    }

    void applyVampireDamageAndMending(View vampireView, int normalTotal, int aggTotal) {
        CombatStateSupport.applyVampireDamageAndMending(this, vampireView, normalTotal, aggTotal, false, false);
    }

    void recordPendingRegionChangeIfNotBurned(UUID minionId, Region targetRegion, RegionChangeCause cause) {
        PendingRegionChange existing = pendingRegionChange(minionId).orElse(null);
        if (existing != null && existing.targetRegion() == Region.ASH_HEAP) {
            return;
        }
        recordPendingRegionChange(new PendingRegionChange(minionId, targetRegion, cause));
    }

    private boolean isOssianRoundOneAuspexLocked(UUID minionId) {
        if (minionId == null || round() != 1 || !isCombatant(minionId)) {
            return false;
        }
        UUID oppId = opposingMinionId(minionId);
        if (oppId == null || !game().hasView(oppId)) {
            return false;
        }
        View opp = game().getView(oppId);
        if (!opp.isActiveInPlay()
                || !opp.hasCardId("101333")) {
            return false;
        }
        View minion = game().optionalView(minionId).orElse(null);
        if (minion == null || !net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), minion)) {
            return false;
        }
        String ausPlayed = parentAction()
                .flatMap(a -> a.optionalString("ausPlayedByMinions"))
                .orElse("");
        if (ausPlayed.isBlank()) {
            return false;
        }
        String needle = minionId.toString();
        for (String token : ausPlayed.split(",")) {
            if (needle.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inflicts {@code amount} unpreventable normal damage on {@code targetId} during
     * {@link CombatStep#PRESS} (e.g., {@code Ron Zertnert, S.A.D. Agent} {@code 102389}),
     * ending combat immediately if the target is now scheduled to leave {@link Region#READY}.
     *
     * @param targetId opposing combatant UUID
     * @param amount   positive unpreventable damage amount
     */
    public void applyPressStepUnpreventableDamage(UUID targetId, int amount) {
        if (targetId == null || amount <= 0) {
            return;
        }
        CombatStateSupport.applyPostCombatUnpreventableDamage(this, targetId, amount);
        if (pendingRegionChanges().containsKey(targetId)) {
            enterEndOfCombat();
        }
    }

    private void advanceFromGainAdditionalStrike() {
        // [PIB 20121028]: Black Spiral Buddy (100170), High Top (100929), and Renegade Garou (101602)
        // have a mandatory limited additional strike each round.
        if (strikePass() == 0) {
            for (UUID cid : List.of(actingMinionId(), defendingMinionId())) {
                if (cid == null || !game().hasView(cid) || isAdditionalStrikesForbidden(cid)
                        || additionalStrikes(cid) > 0
                        || hasRoundUsedAction("mandatoryAddStrike:" + cid)) {
                    continue;
                }
                View v = game().getView(cid);
                String cardId = v.optionalCardId().orElse(null);
                if (v.isActiveInPlay()
                        && ("100170".equals(cardId) || "100929".equals(cardId) || "101602".equals(cardId))) {
                    markRoundUsedAction("mandatoryAddStrike:" + cid);
                    addAdditionalStrikes(cid, 1);
                }
            }
        }
        int actingAdd = isAdditionalStrikesForbidden(actingMinionId()) ? 0 : additionalStrikes(actingMinionId());
        int defendingAdd = isAdditionalStrikesForbidden(defendingMinionId())
                ? 0
                : additionalStrikes(defendingMinionId());
        if (actingAdd > 0 || defendingAdd > 0) {
            for (CombatEffectView effect : List.copyOf(attachedEffects())) {
                if ("101942:aim".equals(effect.definition().id())) {
                    game().removeEntity(effect.id());
                }
            }
            clearDeclaredStrikes();
            set(Attributes.STRIKE_PASS, strikePass() + 1);
            set(Attributes.STRIKE_PASS_PLAYED_CARDS, "");
            set(Attributes.HAND_DAMAGE_INFLICTED_PASS_ACTING, false);
            set(Attributes.HAND_DAMAGE_INFLICTED_PASS_DEFENDING, false);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            if (actingAdd > 0) {
                set(Attributes.ACTING_ADDITIONAL_STRIKES, actingAdd - 1);
            } else {
                setDeclaredStrike(actingMinionId(), DeclaredStrike.none());
            }
            if (defendingAdd > 0) {
                set(Attributes.DEFENDING_ADDITIONAL_STRIKES, defendingAdd - 1);
            } else {
                setDeclaredStrike(defendingMinionId(), DeclaredStrike.none());
            }
            setImpulsePlayer(actingAdd > 0 ? actingPlayerId() : defendingPlayerId());
            setStep(CombatStep.CHOOSE_STRIKES);
            return;
        }
        enterPressStep();
    }

    private void enterPressStep() {
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setImpulsePlayer(actingPlayerId());
        setStep(CombatStep.PRESS);
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if (game().views().anyMatch(v -> effect.id().equals(v.id()))) {
                effect.definition().onPressStep(game(), this, effect);
            }
        }
        if (hasUnpreventedDamage()) {
            boolean hasPreventable = pendingDamagePackets().stream()
                    .anyMatch(p -> p.remaining() > 0 && !p.unpreventable());
            if (hasPreventable) {
                set(Attributes.RETURN_COMBAT_STEP, CombatStep.PRESS);
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(actingPlayerId());
                setStep(CombatStep.DAMAGE_RESOLUTION);
            } else {
                applyPendingDamageAndMending();
                if (!isCombatantReadyAndStaying(actingMinionId())
                        || !isCombatantReadyAndStaying(defendingMinionId())) {
                    set(Attributes.TORPOR_INTERRUPTED_STEP, CombatStep.PRESS);
                    setPressContinues(false);
                    enterEndOfRound();
                }
            }
        }
    }

    private void completeEndOfRound() {
        CombatStep interrupted = optionalEnum(Attributes.TORPOR_INTERRUPTED_STEP, CombatStep.class, null);
        if (interrupted != null) {
            getEntity().set(Attributes.TORPOR_INTERRUPTED_STEP, null);
            if (areBothCombatantsReadyAndStaying() && !combatEndedByStrike()) {
                if (interrupted == CombatStep.RESOLVE_STRIKES) {
                    resumeNormalStrikesAfterFirstStrike();
                } else if (interrupted == CombatStep.PRESS) {
                    enterPressStep();
                } else {
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    setImpulsePlayer(actingPlayerId());
                    setStep(interrupted);
                }
                return;
            }
            if (interrupted == CombatStep.RESOLVE_STRIKES) {
                cleanupStrikePassState();
            }
        }
        awardMasochismSuperiorEndOfRoundCounters();
        boolean cardPlayed = optionalBoolean(Attributes.CARD_PLAYED_THIS_ROUND, false);
        int dryRounds = cardPlayed ? 0 : optionalInteger(Attributes.ROUNDS_WITHOUT_CARD_PLAYED, 0) + 1;
        set(Attributes.ROUNDS_WITHOUT_CARD_PLAYED, dryRounds);
        set(Attributes.CARD_PLAYED_THIS_ROUND, false);
        boolean stalemate = optionalBoolean(Attributes.UNDEAD_PERSISTENCE_STALEMATE, false) && dryRounds >= 3;
        removeEffectsByDuration(CombatEffectDuration.ROUND);
        reconcile();
        boolean canContinue = pressContinues()
                && !combatEndedByStrike()
                && !stalemate
                && isCombatantReadyAndStaying(actingMinionId())
                && isCombatantReadyAndStaying(defendingMinionId());
        if (canContinue) {
            set(Attributes.PREV_ROUND_RANGE, range());
            set(Attributes.COMBAT_ROUND, round() + 1);
            CombatStateSupport.applyNextRoundRangeLock(this);
            reapplyCombatDurationRoundGrants();
            fireOnNewRoundStart();
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.BEFORE_RANGE);
        } else {
            enterEndOfCombat();
        }
    }

    /**
     * Adds {@code amount} rush counters (capped at the attached vampire's capacity) to every
     * active attached {@code Masochism} ({@code 101180}) on {@code victim}.
     *
     * @param game   current game instance
     * @param victim damaged vampire view
     * @param amount positive damage inflicted
     */
    public static void addMasochismRushCounters(Game game, View victim, int amount) {
        if (game == null || victim == null || amount <= 0 || !victim.isInPlay()) {
            return;
        }
        int cap = victim.integerValue(Attributes.CAPACITY, 0).value();
        for (View att : victim.attachedViews()) {
            if (att.isActiveInPlay()
                    && att.hasCardId("101180")) {
                int next = Math.min(Math.max(0, cap), att.optionalInteger(Attributes.COUNTERS, 0) + amount);
                att.set(Attributes.COUNTERS, next);
            }
        }
    }

    /**
     * Awards the {@code Masochism [FOR]} ({@code 101180}, {@code [RTR 20030519]}) extra rush
     * counter at the end of a combat round (after presses or on premature round end) if the
     * attached vampire took damage during this round.
     */
    void awardMasochismSuperiorEndOfRoundCounters() {
        for (UUID cid : List.of(actingMinionId(), defendingMinionId())) {
            if (cid == null || !game().hasView(cid) || damageInflictedThisRound(cid) <= 0) {
                continue;
            }
            View vamp = game().getView(cid);
            int cap = vamp.integerValue(Attributes.CAPACITY, 0).value();
            for (View att : vamp.attachedViews()) {
                if (att.isActiveInPlay()
                        && att.hasCardId("101180")
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        att.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        && !att.isUsedInCombatRound("101180:for_round")) {
                    att.markUsedInCombatRound("101180:for_round");
                    int next = Math.min(Math.max(0, cap), att.optionalInteger(Attributes.COUNTERS, 0) + 1);
                    att.set(Attributes.COUNTERS, next);
                }
            }
        }
    }

    private void fireOnNewRoundStart() {
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if (game().hasView(effect.id())) {
                effect.definition().onNewRoundStart(game(), this, effect);
            }
        }
    }

    private void finishCombat() {
        awardMasochismSuperiorEndOfRoundCounters();
        parentAction().ifPresent(a -> a.set(
                Attributes.ACTION_COMBAT_ROUNDS,
                a.optionalInteger(Attributes.ACTION_COMBAT_ROUNDS, 0) + round()));
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            effect.definition().onCombatEnd(game(), this, effect);
        }
        CombatStateSupport.finishCombatPostEffects(this);
        game().queue().push(Events.checkGameState());
        game().queue().push(Events.resumeActionAfterCombat(id(), parentActionId().orElse(null)));
    }

    private boolean hasAttachedInPlayCard(UUID minionId, String cardId) {
        if (minionId == null || cardId == null || !game().hasView(minionId)) {
            return false;
        }
        return game().getView(minionId).attachedViews().stream()
                .anyMatch(v -> v.isActiveInPlay()
                        && cardId.equals(v.optionalCardId().orElse(null)));
    }

    boolean hasInnateGunFirstStrike(View striker, View weaponView, WeaponDefinition weaponDef) {
        if (striker == null || weaponView == null || weaponDef == null
                || striker.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game(), striker)) {
            return false;
        }
        if (striker.integerValue(Attributes.GUN_FIRST_STRIKE, 0).value() <= 0) {
            return false;
        }
        if (weaponDef.weaponType() != WeaponDefinition.WeaponType.RANGED) {
            return false;
        }
        return !weaponView.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                .orElse(false);
    }

    /**
     * Returns {@code true} if {@code minionId} is currently in {@link Region#READY} and has no
     * pending region change away from ready at the end of this combat step.
     *
     * @param minionId combatant UUID
     * @return {@code true} when ready and staying in {@link Region#READY}
     */
    public boolean isCombatantReadyAndStaying(UUID minionId) {
        View minion = game().getView(minionId);
        return minion.isInReadyRegion()
                && !isLeavingReadyRegion(minionId);
    }

    /**
     * Returns {@code true} if both the acting and defending combatants are currently
     * in {@link Region#READY} and neither has a pending region change away from ready.
     *
     * @return {@code true} when both combatants are ready and staying
     */
    public boolean areBothCombatantsReadyAndStaying() {
        return isCombatantReadyAndStaying(actingMinionId())
                && isCombatantReadyAndStaying(defendingMinionId());
    }

    /**
     * Cancels pending after-combat action-continuation effects (such as superior
     * {@code Form of Mist}) when combat continues into a new round or a new combat
     * is queued.
     */
    public void cancelAfterCombatEffects() {
        setContinueActionAfterCombat(false);
        set(Attributes.FORM_OF_MIST_CONTINUE_PENDING, false);
        set(Attributes.ROTSCHRECK_PENDING_TARGET, (UUID) null);
        set(Attributes.OUBLIETTE_PENDING_TARGET, (UUID) null);
        CombatStateSupport.cancelAfterCombatEffectMarkers(this);
        if (optionalBoolean(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, false)) {
            set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, (String) null);
            game().view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
            game().view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
            game().view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
            game().view().set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, (String) null);
        }
    }

    /**
     * Interrupts {@link CombatStep#END_OF_COMBAT} to immediately start a new combat
     * round (used by {@code Telepathic Tracking [AUS]} and {@code Relentless Reaper [THN]}),
     * canceling any pending after-combat effects and resetting round state.
     */
    public void startNewRoundFromEndOfCombat() {
        cancelAfterCombatEffects();
        set(Attributes.COMBAT_ENDED_BY_STRIKE, false);
        removeEffectsByDuration(CombatEffectDuration.STRIKE);
        removeEffectsByDuration(CombatEffectDuration.ROUND);
        reconcile();
        set(Attributes.PREV_ROUND_RANGE, range());
        set(Attributes.COMBAT_ROUND, round() + 1);
        CombatStateSupport.applyNextRoundRangeLock(this);
        reapplyCombatDurationRoundGrants();
        fireOnNewRoundStart();
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setImpulsePlayer(actingPlayerId());
        setStep(CombatStep.BEFORE_RANGE);
    }

    private void reapplyCombatDurationRoundGrants() {
        for (CombatEffectView effect : attachedEffects()) {
            CombatEffectDefinition def = effect.definition();
            if (def.duration() != CombatEffectDuration.COMBAT) {
                continue;
            }
            effect.subjectId().ifPresent(subjectId -> {
                if ("201112:round2_env_damage".equals(def.id()) && round() >= 2 && isCombatant(subjectId)) {
                    View petaniqua = game().optionalView(subjectId).orElse(null);
                    UUID oppId = opposingMinionId(subjectId);
                    if (petaniqua != null && !petaniqua.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game(), petaniqua)
                            && oppId != null && game().hasView(oppId)) {
                        addPendingDamagePacket(DamagePacket.builder()
                                .packetId(nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(subjectId)
                                .sourceCardId("201112")
                                .damageType(DamageType.NORMAL)
                                .initialAmount(2)
                                .build());
                    }
                }
                if (!def.additionalStrikeCurrentRoundOnly()) {
                    if (def.limitedAdditionalStrike()) {
                        if (canGainLimitedAdditionalStrike(subjectId)) {
                            addLimitedAdditionalStrikes(subjectId, Math.max(1, def.additionalStrikes()));
                        }
                    } else if (def.additionalStrikes() > 0 && canGainAdditionalStrike(subjectId)) {
                        addAdditionalStrikes(subjectId, def.additionalStrikes());
                    }
                }
            });
        }
    }

    private record GrantSource<G>(View sourceView, G grant) {
    }

    private static final ManeuverGrant BRUJAH_DEBATE_MANEUVER = ManeuverGrant.builder("100260:maneuver")
            .direction(CombatRangeDirection.EITHER)
            .usage(CombatGrantUsage.ONCE_PER_COMBAT)
            .build();

    private List<GrantSource<ManeuverGrant>> activeManeuverGrants(UUID minionId) {
        if (round() == 1 && Optional.of(minionId).equals(optionalId(Attributes.FOLLOW_THE_ALPHA_NO_MANEUVERS))) {
            return List.of();
        }
        List<GrantSource<ManeuverGrant>> grants = new ArrayList<>(collectActiveGrants(
                minionId,
                CombatEffectDefinition::maneuverGrants,
                WeaponDefinition::maneuverGrants));
        View minion = game().getView(minionId);
        if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), minion)
                && net.vekn.vtes.cards.CardRequirements.hasClan(Clan.BRUJAH).test(game(), minion)) {
            game().views()
                    .filter(v -> v.isActiveInPlay()
                            && v.hasCardId("100260"))
                    .forEach(debate -> grants.add(new GrantSource<>(debate, BRUJAH_DEBATE_MANEUVER)));
        }
        return grants;
    }

    private List<GrantSource<PressGrant>> activePressGrants(UUID minionId) {
        List<GrantSource<PressGrant>> grants = collectActiveGrants(
                minionId,
                CombatEffectDefinition::pressGrants,
                WeaponDefinition::pressGrants);
        // Mark of Damnation (101166): opposing minions get 1 optional press to continue combat.
        UUID oppId = opposingMinionId(minionId);
        if (oppId != null && game().hasView(oppId)) {
            View opp = game().getView(oppId);
            for (View att : opp.attachedViews()) {
                if (att.isActiveInPlay()
                        && att.hasCardId("101166")
                        && !att.isUsedInCombat("101166:press:" + minionId)) {
                    PressGrant press = PressGrant.builder("101166:press")
                            .direction(PressDirection.CONTINUE)
                            .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                            .build();
                    grants.add(new GrantSource<>(att, press));
                }
            }
        }
        return grants;
    }

    private <G> List<GrantSource<G>> collectActiveGrants(
            UUID minionId,
            Function<CombatEffectDefinition, List<G>> effectExtractor,
            Function<WeaponDefinition, List<G>> weaponExtractor) {
        List<GrantSource<G>> grants = new ArrayList<>();
        boolean targetLegRestricted = CombatStateSupport.isTargetLegRestricted(this, minionId);
        boolean equipmentForbidden = isEquipmentForbidden(minionId);
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || minionId.equals(subject)) && effect.hasRemainingUses()) {
                if (equipmentForbidden && isEquipmentPreventionSource(effect)) {
                    continue;
                }
                if (isContinuousAttachedSourceUnavailable(minionId, effect)) {
                    continue;
                }
                if (targetLegRestricted && !CombatStateSupport.isTargetLegAllowedSource(game(), effect)) {
                    continue;
                }
                for (G grant : effectExtractor.apply(effect.definition())) {
                    if (grant instanceof PressGrant
                            && effect.definition().pressCurrentRoundOnly()
                            && effect.optionalInteger(Attributes.PLAYED_ROUND, 1) != round()) {
                        continue;
                    }
                    grants.add(new GrantSource<>(effect, grant));
                }
            }
        }
        if (!isWeaponForbidden(minionId) && !targetLegRestricted) {
            View minion = game().getView(minionId);
            for (View attached : minion.attachedViews()) {
                if (attached.isActiveInPlay()) {
                    attached.optionalCard()
                            .flatMap(Card::weaponDefinition)
                            .filter(weapon -> weapon.isUsableBy(game(), minion))
                            .ifPresent(weapon -> {
                                for (G grant : weaponExtractor.apply(weapon)) {
                                    if (grant instanceof PressGrant
                                            && weapon.pressRequiresStrike()
                                            && !hasUsedWeaponThisRound(attached.id())) {
                                        continue;
                                    }
                                    grants.add(new GrantSource<>(attached, grant));
                                }
                            });
                }
            }
        }
        // Mark of Damnation (101166): opposing minions get 1 optional press to continue combat.
        UUID oppId = opposingMinionId(minionId);
        if (oppId != null && game().hasView(oppId)) {
            View opp = game().getView(oppId);
            for (View att : opp.attachedViews()) {
                if (att.isActiveInPlay()
                        && att.hasCardId("101166")
                        && !att.isUsedInCombat("101166:press:" + minionId)) {
                    PressGrant press = PressGrant.builder("101166:press")
                            .direction(PressDirection.CONTINUE)
                            .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                            .build();
                    @SuppressWarnings("unchecked")
                    G typed = (G) press;
                    if (effectExtractor.apply(CombatEffectDefinition.builder("probe")
                            .pressGrant(press).build()).size() == 1) {
                        grants.add(new GrantSource<>(att, typed));
                    }
                }
            }
        }
        return grants;
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from
     * using
     * equipment during this combat.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when equipment usage is forbidden
     */
    public boolean isEquipmentForbidden(UUID minionId) {
        return CombatStateSupport.isEquipmentForbidden(this, minionId);
    }

    /**
     * Returns {@code true} if {@code minionId} is forbidden from using weapons (strikes,
     * maneuvers, presses, or combat abilities) during this combat.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when weapon usage is forbidden
     */
    public boolean isWeaponForbidden(UUID minionId) {
        return CombatStateSupport.isWeaponForbidden(this, minionId);
    }

    /**
     * Returns {@code true} if {@code minionId} is forbidden from pressing during this round
     * (e.g. after taking damage from a strike modified by {@code Target Vitals}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when pressing is forbidden this round
     */
    public boolean isCannotPressThisRound(UUID minionId) {
        if (minionId == null || !isCombatant(minionId)) {
            return false;
        }
        return optionalBoolean(isActingMinion(minionId)
                ? Attributes.ACTING_CANNOT_PRESS_ROUND
                : Attributes.DEFENDING_CANNOT_PRESS_ROUND, false);
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from maneuvering to
     * {@link CombatRange#CLOSE}.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when maneuvering to close range is forbidden
     */
    public boolean isManeuverToCloseForbidden(UUID minionId) {
        return CombatStateSupport.isManeuverToCloseForbidden(this, minionId);
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from maneuvering to
     * {@link CombatRange#LONG}.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when maneuvering to long range is forbidden
     */
    public boolean isManeuverToLongForbidden(UUID minionId) {
        return CombatStateSupport.isManeuverToLongForbidden(this, minionId);
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from pressing to end
     * combat.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when pressing to end combat is forbidden
     */
    public boolean isPressToEndForbidden(UUID minionId) {
        return CombatStateSupport.isPressToEndForbidden(this, minionId);
    }

    /**
     * Returns {@code true} if {@code strikerId} has declared a strike during the current strike
     * pass that attempts to inflict aggravated damage effective at the current range (used by
     * {@code Rötschreck}).
     *
     * @param strikerId striking combatant UUID, may be null
     * @return {@code true} when the declared strike attempts aggravated damage effective at current range
     */
    public boolean isStrikeAttemptingAggravatedDamage(UUID strikerId) {
        return CombatStateSupport.isStrikeAttemptingAggravatedDamage(this, strikerId);
    }

    Optional<StrikeDefinition> resolveStrikeDefinitionPublic(
            UUID minionId, UUID sourceCardId, String strikeDefinitionId) {
        return resolveStrikeDefinition(minionId, sourceCardId, strikeDefinitionId);
    }

    /**
     * Returns {@code true} if {@code targetMinionId} is a ready, non-frenzy-blocked vampire in this
     * combat whose opposing combatant has declared an effective aggravated strike at current range
     * (eligible target for {@code Rötschreck}).
     *
     * @param targetMinionId candidate target vampire UUID, may be null
     * @return {@code true} when {@code targetMinionId} is a legal {@code Rötschreck} target
     */
    public boolean isRotschreckTargetEligible(UUID targetMinionId) {
        return CombatStateSupport.isRotschreckTargetEligible(this, targetMinionId);
    }

    Optional<UUID> findPlayablePreStrikeUseHolder(UUID excludedPlayerId) {
        CombatStep previousStep = step();
        UUID previousImpulse = impulsePlayerId().orElse(null);
        List<UUID> candidates = List.of(actingPlayerId(), defendingPlayerId());
        try {
            setStep(CombatStep.RESOLVE_STRIKES);
            for (UUID playerId : candidates) {
                if (playerId == null || playerId.equals(excludedPlayerId)) {
                    continue;
                }
                PlayerView player = game().view().player(playerId);
                if (player == null || player.isOusted()) {
                    continue;
                }
                setImpulsePlayer(playerId);
                boolean usable = player.gameActionEntries().stream()
                        .filter(e -> e.definition().isPreStrikeResolutionUse())
                        .anyMatch(e -> e.definition().isUsable(
                                game(),
                                e.providerId() != null && game().hasView(e.providerId())
                                        ? game().getView(e.providerId())
                                        : null,
                                player));
                if (!usable) {
                    UUID combatantId = combatantForPlayer(playerId);
                    View combatant = game().optionalView(combatantId).orElse(null);
                    if (combatant != null) {
                        for (CardView handCard : player.hand()) {
                            Card card = handCard.optionalCard().orElse(null);
                            if (card == null) {
                                continue;
                            }
                            if (card.gameActions(game()).anyMatch(actionDef -> actionDef.type() == GameActionType.COMBAT
                                    && actionDef.combatEffectDefinition()
                                    .map(d -> d.usableSteps().contains(CombatStep.RESOLVE_STRIKES))
                                    .orElse(false)
                                    && actionDef.isUsable(game(), handCard, combatant))) {
                                usable = true;
                                break;
                            }
                        }
                        if (!usable) {
                            usable = combatant.gameActionEntries().stream()
                                    .filter(e -> e.definition().type() == GameActionType.COMBAT
                                            && e.definition().combatEffectDefinition()
                                            .map(d -> d.usableSteps().contains(CombatStep.RESOLVE_STRIKES))
                                            .orElse(false))
                                    .anyMatch(e -> e.definition().isUsable(
                                            game(),
                                            e.providerId() != null && game().hasView(e.providerId())
                                                    ? game().getView(e.providerId())
                                                    : null,
                                            combatant));
                        }
                    }
                }
                if (usable) {
                    return Optional.of(playerId);
                }
            }
            return Optional.empty();
        } finally {
            setStep(previousStep);
            if (previousImpulse != null) {
                setImpulsePlayer(previousImpulse);
            }
        }
    }

    Optional<UUID> findPlayableRotschreckHolder() {
        return findNextPlayableRotschreckHolder(null);
    }

    Optional<UUID> findNextPlayableRotschreckHolder(UUID afterPlayerId) {
        boolean actingEligible = isRotschreckTargetEligible(actingMinionId());
        boolean defendingEligible = isRotschreckTargetEligible(defendingMinionId());
        if (!actingEligible && !defendingEligible) {
            return Optional.empty();
        }
        UUID activePlayerId = game().view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        List<PlayerView> ring = new java.util.ArrayList<>();
        if (activePlayerId != null && game().hasView(activePlayerId)) {
            PlayerView cur = game().view().player(activePlayerId);
            java.util.Set<UUID> visited = new java.util.HashSet<>();
            while (cur != null && visited.add(cur.id())) {
                if (!cur.isOusted() && !cur.id().equals(activePlayerId)) {
                    ring.add(cur);
                }
                cur = cur.prey();
            }
        } else {
            for (PlayerView player : game().view().players()) {
                if (!player.isOusted() && !player.id().equals(activePlayerId)) {
                    ring.add(player);
                }
            }
        }
        int startIdx = 0;
        if (afterPlayerId != null) {
            for (int i = 0; i < ring.size(); i++) {
                if (ring.get(i).id().equals(afterPlayerId)) {
                    startIdx = i + 1;
                    break;
                }
            }
        }
        for (int i = startIdx; i < ring.size(); i++) {
            PlayerView player = ring.get(i);
            if (player.masterActions() <= 0
                    || player.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)) {
                continue;
            }
            boolean hasRotschreck = player.hand().stream()
                    .anyMatch(card -> card.hasCardId("101654"));
            if (hasRotschreck) {
                return Optional.of(player.id());
            }
        }
        return Optional.empty();
    }

    /**
     * Returns {@code true} if an active combat effect (e.g. {@code Terror Frenzy [ani]})
     * forbids {@code minionId} from pressing to continue combat.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when pressing to continue combat is forbidden
     */
    public boolean isPressToContinueForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (game().hasView(minionId)) {
            View minion = game().getView(minionId);
            if (!minion.isAnyContested()
                    && (minion.booleanValue(Attributes.CANNOT_PRESS_TO_CONTINUE, false).value()
                    || minion.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_PRESS_TO_CONTINUE)))
                    .orElse(false))) {
                return true;
            }
            if (CombatModifier.forbidsOpposingPressToContinue(game(), this, minion)) {
                return true;
            }
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> "101960:inf".equals(e.definition().id())
                        || e.definition().pressToContinueForbidden());
    }

    private <G> GrantSource<G> findMatchingGrant(
            List<GrantSource<G>> candidates,
            UUID sourceId,
            Predicate<GrantSource<G>> grantPredicate,
            TraceContext context,
            String missingMessage) {
        return candidates.stream()
                .filter(entry -> sourceId.equals(entry.sourceView().id()))
                .filter(grantPredicate)
                .findFirst()
                .orElseThrow(() -> context.invalidArgument(missingMessage).build());
    }

    static String usageToken(UUID minionId, UUID sourceId, String grantId) {
        return minionId + ":" + sourceId + ":" + grantId;
    }

    static String usageToken(UUID minionId, View sourceView, String grantId) {
        if (sourceView instanceof CardView) {
            return "card:" + sourceView.id() + ":" + grantId;
        }
        return usageToken(minionId, sourceView.id(), grantId);
    }

    boolean isGrantUsageAvailable(CombatGrantUsage usage, String token) {
        return switch (usage) {
            case SINGLE_USE, ONCE_PER_COMBAT -> !hasCombatUsedAction(token);
            case ONCE_PER_ROUND -> !hasRoundUsedAction(token);
            case UNLIMITED -> true;
        };
    }

    void consumeGrant(CombatGrantUsage usage, String token, View sourceView) {
        switch (usage) {
            case SINGLE_USE, ONCE_PER_COMBAT -> markCombatUsedAction(token);
            case ONCE_PER_ROUND -> markRoundUsedAction(token);
            case UNLIMITED -> {
                // No usage token recorded for unlimited grants
            }
        }
        if (sourceView instanceof CombatEffectView effectView && effectView.consumeUse()) {
            reconcile();
        }
    }

    /**
     * Returns all {@link CombatEffectView} instances currently attached to this
     * combat, sorted
     * deterministically by attachment index and UUID.
     *
     * @return unmodifiable list of attached combat effect views
     */
    public List<CombatEffectView> attachedEffects() {
        return attachedEffects;
    }

    @Override
    public void reconcile() {
        super.reconcile();
        if (game() == null) {
            this.attachedEffects = List.of();
            return;
        }
        List<CombatEffectView> collected = game().views()
                .filter(CombatEffectView.class::isInstance)
                .map(CombatEffectView.class::cast)
                .filter(effect -> id().equals(effect.combatId()))
                .sorted(Comparator.comparingInt(CombatEffectView::index).thenComparing(View::id))
                .toList();
        this.attachedEffects = Collections.unmodifiableList(collected);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.COMBAT);
    }

    private Set<String> readTokens(String attribute) {
        String raw = optionalString(attribute).orElse("");
        if (raw.isBlank()) {
            return Set.of();
        }
        Set<String> tokens = new LinkedHashSet<>();
        for (String part : raw.split(",", -1)) {
            if (!part.isBlank()) {
                tokens.add(part.trim());
            }
        }
        return tokens;
    }

    private void addToken(String attribute, String token) {
        if (token == null || token.isBlank()) {
            throw TraceContext.of(this, "addToken")
                    .invalidArgument("Usage token must not be blank")
                    .build();
        }
        Set<String> tokens = new LinkedHashSet<>(readTokens(attribute));
        if (tokens.add(token.trim())) {
            set(attribute, String.join(",", tokens));
        }
    }

    /**
     * Records that {@code subjectId} played (or attempted and had canceled per {@code [ANK 20190104]})
     * a combat card with static card definition {@code cardId} during this combat and round.
     *
     * @param subjectId playing minion or player UUID, may be null
     * @param cardId    static card definition identifier, may be null
     */
    public void recordPlayedCombatCard(UUID subjectId, String cardId) {
        if (subjectId == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String trimmed = cardId.trim();
        String entry = subjectId + ":" + trimmed;
        addToken(Attributes.COMBAT_PLAYED_CARDS, entry);
        addToken(Attributes.ROUND_PLAYED_CARDS, entry);
        addToken(Attributes.STRIKE_PASS_PLAYED_CARDS, entry);
        findViewById(subjectId).ifPresent(subj -> {
            String cur = subj.optionalString(Attributes.TURN_PLAYED_COMBAT_CARDS).orElse("");
            if (!Arrays.asList(cur.split(",")).contains(trimmed)) {
                subj.set(Attributes.TURN_PLAYED_COMBAT_CARDS, cur.isBlank() ? trimmed : cur + "," + trimmed);
            }
        });
    }

    /**
     * Returns {@code true} if any minion has played (or had canceled) {@code cardId} during this combat.
     *
     * @param cardId static card definition identifier
     * @return {@code true} when played by any minion this combat
     */
    public boolean hasAnyMinionPlayedCombatCardInCombat(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        String suffix = ":" + cardId.trim();
        return readTokens(Attributes.COMBAT_PLAYED_CARDS).stream().anyMatch(t -> t.endsWith(suffix));
    }

    /**
     * Returns {@code true} if {@code subjectId} played (or had canceled) {@code cardId} in the current strike pass.
     *
     * @param subjectId minion UUID
     * @param cardId    static card definition identifier
     * @return {@code true} when played in this strike pass
     */
    public boolean hasPlayedCombatCardInStrikePass(UUID subjectId, String cardId) {
        if (subjectId == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        return readTokens(Attributes.STRIKE_PASS_PLAYED_CARDS).contains(subjectId + ":" + cardId.trim());
    }

    /**
     * Returns {@code true} if {@code minionId} inflicted unprevented damage with a hand strike during the current pass.
     *
     * @param minionId combatant UUID
     * @return {@code true} when hand-strike damage was inflicted this pass
     */
    public boolean hasInflictedHandDamageThisPass(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalBoolean(Attributes.HAND_DAMAGE_INFLICTED_PASS_ACTING, false)
                : optionalBoolean(Attributes.HAND_DAMAGE_INFLICTED_PASS_DEFENDING, false);
    }

    /**
     * Prohibits {@code minionId} from playing {@code cardId} again during this action (e.g., {@code Shape Mastery [pro]}).
     *
     * @param minionId minion UUID
     * @param cardId   static card identifier
     */
    public void prohibitCombatCardForAction(UUID minionId, String cardId) {
        if (minionId == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String token = minionId + ":" + cardId.trim();
        addToken(Attributes.ACTION_PROHIBITED_COMBAT_CARDS, token);
        parentAction().ifPresent(act -> {
            String cur = act.optionalString(Attributes.ACTION_PROHIBITED_COMBAT_CARDS).orElse("");
            if (!Arrays.asList(cur.split(",")).contains(token)) {
                act.set(Attributes.ACTION_PROHIBITED_COMBAT_CARDS, cur.isBlank() ? token : cur + "," + token);
            }
        });
    }

    /**
     * Returns {@code true} if {@code minionId} is prohibited from playing {@code cardId} for the rest of this action.
     *
     * @param minionId minion UUID
     * @param cardId   static card identifier
     * @return {@code true} when prohibited
     */
    public boolean isCombatCardProhibitedForAction(UUID minionId, String cardId) {
        if (minionId == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        String token = minionId + ":" + cardId.trim();
        if (readTokens(Attributes.ACTION_PROHIBITED_COMBAT_CARDS).contains(token)) {
            return true;
        }
        return parentAction()
                .map(act -> Arrays.asList(
                                act.optionalString(Attributes.ACTION_PROHIBITED_COMBAT_CARDS).orElse("").split(","))
                        .contains(token))
                .orElse(false);
    }

    boolean isPaidPreventionGrantInStep(UUID sourceId, String grantId) {
        if (sourceId == null || grantId == null) {
            return false;
        }
        String suffix = ":" + sourceId + ":" + grantId;
        return readTokens(Attributes.PAID_PREVENTION_GRANTS_STEP).stream().anyMatch(t -> t.endsWith(suffix));
    }

    boolean isStepActivePreventionGrant(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        String needle = "|" + token + "|";
        return readTokens(Attributes.STEP_ACTIVE_PREVENTION_GRANTS).stream().anyMatch(e -> e.contains(needle));
    }

    void removePreventionBudget(CombatGrantUsage usage, String token) {
        Map<String, Integer> map = readIntMap(Attributes.EFFECT_PREVENTION_REMAINING);
        if (map.remove(preventionBudgetKey(usage, token)) != null) {
            writeIntMap(Attributes.EFFECT_PREVENTION_REMAINING, map);
        }
    }

    void removePreventionBudgetsForEffect(UUID effectId) {
        if (effectId == null) {
            return;
        }
        Map<String, Integer> map = readIntMap(Attributes.EFFECT_PREVENTION_REMAINING);
        String needle = ":" + effectId + ":";
        if (map.keySet().removeIf(k -> k.contains(needle))) {
            writeIntMap(Attributes.EFFECT_PREVENTION_REMAINING, map);
        }
    }

    /**
     * Returns {@code true} if {@code subjectId} has already played (or had canceled) a combat card
     * with definition {@code cardId} during this combat.
     *
     * @param subjectId minion or player UUID, may be null
     * @param cardId    static card definition identifier, may be null
     * @return {@code true} when already played in this combat
     */
    public boolean hasPlayedCombatCardInCombat(UUID subjectId, String cardId) {
        if (subjectId == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        return readTokens(Attributes.COMBAT_PLAYED_CARDS).contains(subjectId + ":" + cardId.trim());
    }

    /**
     * Returns {@code true} if {@code subjectId} has already played (or had canceled) a combat card
     * with definition {@code cardId} during the current combat round.
     *
     * @param subjectId minion or player UUID, may be null
     * @param cardId    static card definition identifier, may be null
     * @return {@code true} when already played in the current round
     */
    public boolean hasPlayedCombatCardInRound(UUID subjectId, String cardId) {
        if (subjectId == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        return readTokens(Attributes.ROUND_PLAYED_CARDS).contains(subjectId + ":" + cardId.trim());
    }

    /**
     * Marks {@code playerId}'s hand as revealed open for the duration of this combat
     * (e.g., {@code Aura Reading [aus]}).
     *
     * @param playerId Methuselah UUID whose hand is revealed, may be null
     */
    public void markHandOpenForPlayer(UUID playerId) {
        if (playerId == null) {
            return;
        }
        addToken(Attributes.COMBAT_OPEN_HAND_PLAYERS, playerId.toString());
    }

    /**
     * Returns {@code true} if {@code playerId}'s hand is explicitly revealed open for this combat.
     *
     * @param playerId Methuselah UUID to test, may be null
     * @return {@code true} when revealed open in this combat
     */
    public boolean isHandOpenForPlayer(UUID playerId) {
        if (playerId == null) {
            return false;
        }
        return readTokens(Attributes.COMBAT_OPEN_HAND_PLAYERS).contains(playerId.toString());
    }

    /**
     * Adds a combat-scoped temporary hand-size bonus for {@code playerId} (automatically ending
     * when this combat concludes; e.g., {@code Aura Reading [AUS]}).
     *
     * @param playerId Methuselah UUID receiving the bonus, may be null
     * @param delta    hand-size bonus to add
     */
    public void addCombatHandSizeBonus(UUID playerId, int delta) {
        if (playerId == null || delta == 0) {
            return;
        }
        Map<String, Integer> map = readIntMap(Attributes.COMBAT_PLAYER_HAND_SIZE_BONUS);
        String key = playerId.toString();
        map.put(key, map.getOrDefault(key, 0) + delta);
        writeIntMap(Attributes.COMBAT_PLAYER_HAND_SIZE_BONUS, map);
    }

    /**
     * Returns the combat-scoped temporary hand-size bonus currently active for {@code playerId}.
     *
     * @param playerId Methuselah UUID, may be null
     * @return active combat hand-size bonus (default {@code 0})
     */
    public int combatHandSizeBonus(UUID playerId) {
        if (playerId == null) {
            return 0;
        }
        return readIntMap(Attributes.COMBAT_PLAYER_HAND_SIZE_BONUS).getOrDefault(playerId.toString(), 0);
    }

    /**
     * Returns the total unprevented non-environmental damage inflicted on {@code minionId} by the
     * opposing minion's strike(s) during the current round (e.g., {@code Backstep}).
     *
     * @param minionId combatant minion UUID, must not be null
     * @return opposing-strike damage inflicted this round ({@code >= 0})
     */
    public int opposingStrikeDamageThisRound(UUID minionId) {
        Objects.requireNonNull(minionId, "minionId is null");
        return isActingMinion(minionId)
                ? optionalInteger(Attributes.ACTING_OPPOSING_STRIKE_DAMAGE_ROUND, 0)
                : optionalInteger(Attributes.DEFENDING_OPPOSING_STRIKE_DAMAGE_ROUND, 0);
    }

    /**
     * Adds {@code amount} blood contributed by a circle-mate via {@code Brother's Blood}
     * ({@code 100257}) to heal normal damage or prevent aggravated destruction for {@code minionId}
     * during the current damage resolution ({@code [LSJ 20100527]}).
     *
     * @param minionId combatant vampire UUID, may be null
     * @param amount   positive blood amount contributed
     */
    public void addBrothersBloodMendBudget(UUID minionId, int amount) {
        if (minionId == null || amount <= 0) {
            return;
        }
        Map<String, Integer> map = readIntMap(Attributes.BROTHERS_BLOOD_MEND_BUDGET);
        String key = minionId.toString();
        map.put(key, map.getOrDefault(key, 0) + amount);
        writeIntMap(Attributes.BROTHERS_BLOOD_MEND_BUDGET, map);
    }

    /**
     * Returns the remaining blood currently pledged via {@code Brother's Blood} for {@code minionId}.
     *
     * @param minionId combatant vampire UUID, may be null
     * @return pledged blood amount ({@code >= 0})
     */
    public int brothersBloodMendBudget(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        return readIntMap(Attributes.BROTHERS_BLOOD_MEND_BUDGET).getOrDefault(minionId.toString(), 0);
    }

    int consumeBrothersBloodMendBudget(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        Map<String, Integer> map = readIntMap(Attributes.BROTHERS_BLOOD_MEND_BUDGET);
        Integer val = map.remove(minionId.toString());
        if (val != null) {
            writeIntMap(Attributes.BROTHERS_BLOOD_MEND_BUDGET, map);
            return Math.max(0, val);
        }
        return 0;
    }

    /**
     * Records a mode-scoped combat card play (including canceled plays per {@code [ANK 20190104]})
     * for cards where only a specific Discipline level is once-per-combat (e.g., {@code Crawling Chamber [VIS]}).
     *
     * @param subjectId playing minion UUID, may be null
     * @param modeKey   mode key (e.g., {@code "100439:VIS"}), may be null
     */
    public void recordPlayedCombatMode(UUID subjectId, String modeKey) {
        if (subjectId == null || modeKey == null || modeKey.isBlank()) {
            return;
        }
        String entry = subjectId + ":" + modeKey.trim();
        addToken(Attributes.COMBAT_PLAYED_MODES, entry);
        addToken(Attributes.ROUND_PLAYED_MODES, entry);
    }

    /**
     * Returns {@code true} if {@code subjectId} has already played (or had canceled) {@code modeKey}
     * during the current combat round.
     *
     * @param subjectId minion UUID
     * @param modeKey   mode key
     * @return {@code true} when already played this round
     */
    public boolean hasPlayedCombatModeInRound(UUID subjectId, String modeKey) {
        if (subjectId == null || modeKey == null || modeKey.isBlank()) {
            return false;
        }
        return readTokens(Attributes.ROUND_PLAYED_MODES).contains(subjectId + ":" + modeKey.trim());
    }

    /**
     * Returns {@code true} if {@code subjectId} has already played (or had canceled) {@code modeKey}
     * during this combat.
     *
     * @param subjectId minion UUID, may be null
     * @param modeKey   mode key, may be null
     * @return {@code true} when already played in this combat
     */
    public boolean hasPlayedCombatModeInCombat(UUID subjectId, String modeKey) {
        if (subjectId == null || modeKey == null || modeKey.isBlank()) {
            return false;
        }
        return readTokens(Attributes.COMBAT_PLAYED_MODES).contains(subjectId + ":" + modeKey.trim());
    }

    /**
     * Suppresses damage from a specific equipped weapon entity {@code weaponId} for the remainder
     * of the current round (e.g., {@code Darkling Trickery [MYT]} {@code 100496}).
     *
     * @param weaponId equipped weapon entity UUID, may be null
     */
    public void suppressWeaponIdThisRound(UUID weaponId) {
        if (weaponId != null) {
            addToken(Attributes.SUPPRESSED_WEAPON_IDS_ROUND, weaponId.toString());
        }
    }

    /**
     * Returns {@code true} if damage from {@code weaponId} is suppressed this round.
     *
     * @param weaponId equipped weapon entity UUID, may be null
     * @return {@code true} when suppressed this round
     */
    public boolean isWeaponIdSuppressedThisRound(UUID weaponId) {
        return weaponId != null
                && readTokens(Attributes.SUPPRESSED_WEAPON_IDS_ROUND).contains(weaponId.toString());
    }

    /**
     * Registers a watch for {@code Eye of Unforgiving Heaven} ({@code 100679}) so that if
     * {@code strikerId} is burned during the current strike's damage resolution, {@code controllerId}
     * gains 2 pool.
     *
     * @param strikerId    striking vampire UUID
     * @param controllerId controller player UUID
     */
    public void addEyeOfHeavenBurnWatch(UUID strikerId, UUID controllerId) {
        if (strikerId != null && controllerId != null) {
            addToken(Attributes.EYE_OF_HEAVEN_BURN_WATCH, strikerId + ":" + controllerId);
        }
    }

    /**
     * Returns {@code true} if {@code minionId} is currently forbidden from playing combat strike
     * cards from hand (e.g., round 1 of a {@code Coordinate Attacks} follow-up combat).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when strike cards from hand are forbidden
     */
    public boolean isStrikeCardForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (round() == 1
                && optionalId(Attributes.COORDINATE_ATTACKS_RESTRICTED_MINION)
                .map(minionId::equals)
                .orElse(false)) {
            return true;
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)) && e.hasRemainingUses())
                .anyMatch(e -> e.definition().strikeCardsForbidden());
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from canceling
     * frenzy cards during this combat (e.g., {@code Taming the Beast} {@code 101934}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when frenzy cancellation is forbidden
     */
    public boolean isFrenzyCancelForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)) && e.hasRemainingUses())
                .anyMatch(e -> e.definition().frenzyCancelForbidden());
    }

    /**
     * Returns {@code true} if {@code subjectId} has already played (or had canceled, per
     * {@code [ANK 20190104]}) any Aim combat card during the current strike pass.
     *
     * @param subjectId combatant minion UUID, may be null
     * @return {@code true} when an Aim card was already played in this strike pass
     */
    public boolean hasPlayedAimInStrikePass(UUID subjectId) {
        if (subjectId == null) {
            return false;
        }
        String prefix = subjectId + ":";
        for (String token : readTokens(Attributes.STRIKE_PASS_PLAYED_CARDS)) {
            if (token.startsWith(prefix)) {
                String cid = token.substring(prefix.length());
                try {
                    Card c = game().cards().byId(cid);
                    if (c != null && c.isAim()) {
                        return true;
                    }
                } catch (RuntimeException ignored) {
                    // Ignore unknown card ID
                }
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code minionId} is restricted by {@code Target Leg} ({@code 101940})
     * to maneuvers and presses requiring {@code [obf]}, {@code [tha]}, or {@code [FLIGHT]} for the
     * remainder of the current action.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when Target Leg restriction is active
     */
    public boolean isTargetLegRestricted(UUID minionId) {
        return CombatStateSupport.isTargetLegRestricted(this, minionId);
    }

    /**
     * Returns {@code true} if a combat card or ability requiring {@code requiredDisciplines}
     * satisfies {@code Target Leg}'s {@code [obf]}/{@code [tha]}/{@code [FLIGHT]} whitelist.
     *
     * @param requiredDisciplines discipline codes required by the card/mode
     * @return {@code true} when permitted under Target Leg
     */
    public static boolean isTargetLegAllowedDisciplines(Collection<String> requiredDisciplines) {
        return CombatStateSupport.isTargetLegAllowedDisciplines(requiredDisciplines);
    }

    /**
     * Queues a simultaneous steal-blood strike transfer to be flushed atomically after both
     * strikes in the current sub-phase finish ({@code [ANK 20200123] [LSJ 20041027]}).
     *
     * @param strikerId  stealing vampire UUID
     * @param targetId   opposing minion UUID
     * @param stolen     snapshotted positive amount stolen
     * @param targetKind {@code "VAMPIRE"}, {@code "MORTAL_ALLY"}, {@code "IMBUED"}, or {@code "ALLY"}
     */
    public void queueSimultaneousStealBlood(UUID strikerId, UUID targetId, int stolen, String targetKind) {
        if (strikerId == null || targetId == null || stolen <= 0 || targetKind == null) {
            return;
        }
        String entry = strikerId + "|" + targetId + "|" + stolen + "|" + targetKind;
        String existing = optionalString(Attributes.PENDING_STEAL_BLOOD_QUEUE).orElse("");
        set(Attributes.PENDING_STEAL_BLOOD_QUEUE, existing.isBlank() ? entry : existing + ";" + entry);
    }

    private Map<String, Integer> readIntMap(String attribute) {
        return CombatStateSupport.readIntMap(this, attribute);
    }

    private void writeIntMap(String attribute, Map<String, Integer> map) {
        CombatStateSupport.writeIntMap(this, attribute, map);
    }

    boolean isFortitudePreventionSource(View sourceView) {
        if (sourceView instanceof CombatEffectView effView) {
            String used = effView.optionalString(Attributes.EFFECT_USED_DISCIPLINES).orElse("");
            if (!used.isBlank()) {
                for (String token : used.split(",")) {
                    String trimmed = token.trim();
                    if ("for".equalsIgnoreCase(trimmed) || "fortitude".equalsIgnoreCase(trimmed)) {
                        return true;
                    }
                }
                return false;
            }
        }
        return resolvePreventionSourceCard(sourceView)
                .map(card -> card.get(net.vekn.vtes.cards.Disciplines.FORTITUDE) != null)
                .orElse(false);
    }

    String preventionBudgetKey(CombatGrantUsage usage, String token) {
        return (usage == CombatGrantUsage.ONCE_PER_ROUND ? "R:" : "C:") + token;
    }

    int effectivePreventionSpecAmount(DamagePreventionSpec spec, View sourceView) {
        int base = spec.amount();
        if (base == Integer.MAX_VALUE || sourceView == null || game() == null) {
            return base;
        }
        View backingCard = sourceView;
        if (sourceView instanceof CombatEffectView cev) {
            UUID srcId = cev.sourceCardId().orElse(null);
            if (srcId != null && game().hasView(srcId)) {
                backingCard = game().getView(srcId);
            }
        }
        // Ablative Skin (100008): prevention budget equals remaining ablative counters on the card.
        if (backingCard.hasCardId("100008")) {
            return Math.max(0, backingCard.optionalInteger(Attributes.COUNTERS, 0));
        }
        // Blood Tempering (100213): equipment that prevents damage in combat can prevent +1 point.
        if (isEquipmentPreventionSource(sourceView)) {
            int temperingBonus = (int) backingCard.attachedViews().stream()
                    .filter(att -> att.isActiveInPlay()
                            && att.hasCardId("100213"))
                    .count();
            return base + temperingBonus;
        }
        return base;
    }

    int remainingPreventionBudget(DamagePreventionSpec spec, String token) {
        return remainingPreventionBudget(spec, token, null);
    }

    int remainingPreventionBudget(DamagePreventionSpec spec, String token, View sourceView) {
        int effectiveAmount = effectivePreventionSpecAmount(spec, sourceView);
        if (effectiveAmount <= 0) {
            return 0;
        }
        if (spec.usage() == CombatGrantUsage.UNLIMITED) {
            return effectiveAmount;
        }
        if (!isGrantUsageAvailable(spec.usage(), token)) {
            return 0;
        }
        Map<String, Integer> map = readIntMap(Attributes.EFFECT_PREVENTION_REMAINING);
        String key = preventionBudgetKey(spec.usage(), token);
        return map.getOrDefault(key, effectiveAmount);
    }

    private void consumePreventionBudget(
            DamagePreventionSpec spec,
            String token,
            View sourceView,
            int remainingBefore,
            int applied) {
        if (spec.usage() == CombatGrantUsage.UNLIMITED) {
            return;
        }
        String effectIdStr = sourceView instanceof CombatEffectView ? sourceView.id().toString() : "";
        String stepEntry = spec.usage().name() + "|" + token + "|" + effectIdStr;
        if (remainingBefore == Integer.MAX_VALUE) {
            // "Prevent all" grant stays active across all matching packets in this DAMAGE_RESOLUTION
            // step, then expires and is consumed when DAMAGE_RESOLUTION completes.
            addToken(Attributes.STEP_ACTIVE_PREVENTION_GRANTS, stepEntry);
            return;
        }
        int nextRemaining = remainingBefore - applied;
        Map<String, Integer> map = readIntMap(Attributes.EFFECT_PREVENTION_REMAINING);
        String key = preventionBudgetKey(spec.usage(), token);
        if (nextRemaining <= 0) {
            if (map.remove(key) != null) {
                writeIntMap(Attributes.EFFECT_PREVENTION_REMAINING, map);
            }
            consumeGrant(spec.usage(), token, sourceView);
            return;
        }
        // Carry over unused prevention budget across multiple damage sources in this prevention step.
        map.put(key, nextRemaining);
        writeIntMap(Attributes.EFFECT_PREVENTION_REMAINING, map);
        // Single-use, strike-duration, and blood-paid grants must be completely spent within this
        // same DAMAGE_RESOLUTION step; any unused remainder expires when the step completes.
        if (spec.usage() == CombatGrantUsage.SINGLE_USE
                || spec.duration() == CombatEffectDuration.STRIKE
                || spec.bloodCost() > 0) {
            addToken(Attributes.STEP_ACTIVE_PREVENTION_GRANTS, stepEntry);
        }
    }

    private void clearRoundPreventionBudgets() {
        Map<String, Integer> map = readIntMap(Attributes.EFFECT_PREVENTION_REMAINING);
        if (map.isEmpty()) {
            return;
        }
        map.keySet().removeIf(k -> k.startsWith("R:"));
        writeIntMap(Attributes.EFFECT_PREVENTION_REMAINING, map);
    }

    CombatEffectView findMatchingStrikeEffect(
            UUID minionId, UUID sourceCardId, String normalizedDefId, StrikeKind kind) {
        CombatEffectView matched = null;
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            boolean matchesSubject = subject == null || minionId.equals(subject);
            boolean matchesSource = sourceCardId != null
                    && (sourceCardId.equals(effect.id())
                    || effect.sourceCardId().map(sourceCardId::equals).orElse(false));
            boolean matchesDef = normalizedDefId != null && normalizedDefId.equals(effect.definitionId());
            if (matchesSubject && (matchesSource || matchesDef)
                    && effect.definition().strikeDefinition().map(sd -> sd.kind() == kind).orElse(false)) {
                matched = effect;
                if (effect.hasRemainingUses()
                        && (strikePass() == 0
                        || effect.duration() != CombatEffectDuration.ROUND
                        || effect.usesRemaining() >= 0
                        || !hasRoundUsedAction("effectStrike:" + effect.id()))) {
                    return effect;
                }
            }
        }
        return matched;
    }

    private DeclaredStrike refreshDeclaredFirstStrike(UUID minionId, DeclaredStrike declared) {
        if (declared == null || declared.firstStrike()
                || declared.kind() == StrikeKind.NONE
                || declared.kind() == StrikeKind.DODGE
                || declared.kind() == StrikeKind.COMBAT_ENDS) {
            return declared;
        }
        WeaponDefinition weaponDef = null;
        StrikeDefinition strikeDef = null;
        if (declared.kind() == StrikeKind.WEAPON_STRIKE && declared.optionalWeaponCardId().isPresent()) {
            UUID wid = declared.optionalWeaponCardId().get();
            weaponDef = findViewById(wid)
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .orElse(null);
            if (weaponDef != null) {
                strikeDef = weaponDef.strike();
            }
        } else {
            strikeDef = resolveStrikeDefinition(
                    minionId,
                    declared.optionalSourceCardId().orElse(null),
                    declared.optionalStrikeDefinitionId().orElse(null))
                    .orElse(null);
        }
        if (hasEffectFirstStrike(minionId, declared.kind(), weaponDef, strikeDef)) {
            DeclaredStrike updated = DeclaredStrike.builder(declared.kind())
                    .weaponCardId(declared.optionalWeaponCardId().orElse(null))
                    .sourceCardId(declared.optionalSourceCardId().orElse(null))
                    .strikeDefinitionId(declared.optionalStrikeDefinitionId().orElse(null))
                    .firstStrike(true)
                    .continueActionAfterCombat(declared.continueActionAfterCombat())
                    .build();
            setDeclaredStrike(minionId, updated);
            return updated;
        }
        return declared;
    }

    private UUID snapshotValidDeclaredWeapon(UUID strikerId, DeclaredStrike declared) {
        if (declared == null || declared.optionalWeaponCardId().isEmpty()) {
            return null;
        }
        UUID weaponId = declared.optionalWeaponCardId().get();
        View weaponView = findViewById(weaponId).orElse(null);
        if (weaponView != null
                && weaponView.isInPlay()
                && !weaponView.isContested()
                && strikerId.equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
            return weaponId;
        }
        return null;
    }

    private void tagNewHandStrikePackets(UUID strikerId, int startIdx) {
        List<DamagePacket> after = new ArrayList<>(pendingDamagePackets());
        boolean changed = false;
        int buffaloBonus = (round() == 1 && strikePass() == 0 && isActingMinion(strikerId))
                ? optionalInteger(Attributes.CHARGE_BUFFALO_HAND_BONUS, 0)
                : 0;
        for (int i = startIdx; i < after.size(); i++) {
            DamagePacket pkt = after.get(i);
            if (!pkt.fromHandStrike()
                    && pkt.weaponEntityId() == null
                    && pkt.sourceKind() == DamageSourceKind.MINION
                    && strikerId.equals(pkt.sourceEntityId())
                    && !strikerId.equals(pkt.targetMinionId())) {
                DamagePacket tagged = pkt.withFromHandStrike(true);
                if (buffaloBonus > 0) {
                    tagged = tagged.withInitialAmount(tagged.initialAmount() + buffaloBonus);
                }
                after.set(i, tagged);
                changed = true;
            }
        }
        if (changed) {
            set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
        }
    }

    /**
     * Returns {@code true} if {@code strikerId} currently has an active combat effect making
     * melee weapon strikes (optionally scoped to {@code weaponId}) deal aggravated damage.
     *
     * @param strikerId striking combatant UUID
     * @param weaponId  equipped melee weapon entity UUID
     * @return {@code true} when melee weapon damage should be aggravated
     */
    public boolean hasAggravatedMeleeWeapon(UUID strikerId, UUID weaponId) {
        return CombatStateSupport.hasAggravatedMeleeWeapon(this, strikerId, weaponId);
    }

    /**
     * Returns any damage bonus attached to active melee weapon aggravation effects for
     * {@code strikerId} and {@code weaponId}.
     *
     * @param strikerId striking combatant UUID
     * @param weaponId  equipped melee weapon entity UUID
     * @return bonus damage
     */
    public int aggravatedMeleeWeaponBonus(UUID strikerId, UUID weaponId) {
        return CombatStateSupport.aggravatedMeleeWeaponBonus(this, strikerId, weaponId);
    }

    /**
     * Consumes one use from any finite-use aggravated hand/melee strike effects for {@code strikerId}.
     *
     * @param strikerId    striking combatant UUID
     * @param isHandStrike {@code true} for hand strike, {@code false} for melee weapon strike
     * @param weaponId     equipped melee weapon UUID, or {@code null}
     */
    public void consumeFiniteAggravatedStrikeEffects(UUID strikerId, boolean isHandStrike, UUID weaponId) {
        CombatStateSupport.consumeFiniteAggravatedStrikeEffects(this, strikerId, isHandStrike, weaponId);
    }

    boolean isImmuneToNonAggravatedDamage(UUID targetId) {
        return CombatStateSupport.isImmuneToNonAggravatedDamage(this, targetId);
    }

    boolean hasTreatStrikeAggravatedAsNormal(UUID targetId) {
        return CombatStateSupport.hasTreatStrikeAggravatedAsNormal(this, targetId);
    }

    void fireOnDamageInflicted(
            UUID victimId, int totalDamage, int opposingStrikeDamage, boolean fromHandStrike) {
        if (totalDamage <= 0 || !isCombatant(victimId)) {
            return;
        }
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if (game().hasView(effect.id())) {
                effect.definition().onDamageInflicted(
                        game(), this, effect, victimId, totalDamage, opposingStrikeDamage, fromHandStrike);
            }
        }
    }

    private void applyPendingBonecraftAttach() {
        CombatStateSupport.applyPendingBonecraftAttach(this);
    }

    /**
     * Appends a chronological combat log entry to {@link Attributes#COMBAT_LOG}.
     *
     * @param kind          entry kind (e.g. {@code STRIKE}, {@code DAMAGE},
     *                      {@code RANGE_CHANGE})
     * @param actorMinionId optional minion UUID associated with the event
     * @param message       human-readable summary
     */
    public void recordCombatLog(String kind, UUID actorMinionId, String message) {
        CombatStateSupport.recordCombatLog(this, kind, actorMinionId, message);
    }

    /**
     * Resolves (or lazily creates for standalone combats outside an action/master)
     * the parent {@link ActionLogView} UUID under which combat events and combat cards nest.
     *
     * @return parent {@link ActionLogView} UUID, or {@code null} if no player context exists
     */
    public UUID resolveCombatParentLogId() {
        return CombatStateSupport.resolveCombatParentLogId(this);
    }

    /**
     * Returns the chronological list of combat log entries recorded during this combat.
     *
     * @return unmodifiable list of {@link ClientCombatLogEntry} records
     */
    public List<ClientCombatLogEntry> combatLog() {
        return CombatStateSupport.combatLog(this);
    }

    String combatantDisplayName(UUID minionId) {
        return CombatStateSupport.combatantDisplayName(this, minionId);
    }

    String formatStrikeSummary(DeclaredStrike declared) {
        return CombatStateSupport.formatStrikeSummary(this, declared);
    }

    /**
     * Fluent builder for constructing, registering, and binding a
     * {@link CombatView}.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private UUID actingMinionId;
        private UUID defendingMinionId;
        private UUID actingPlayerId;
        private UUID defendingPlayerId;
        private UUID parentActionId;
        private CombatStep step = CombatStep.BEFORE_RANGE;
        private CombatRange range = CombatRange.CLOSE;

        private Builder() {
        }

        /**
         * Sets the owning {@link Game} instance.
         *
         * @param game the game instance, must not be null
         * @return this builder
         */
        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        /**
         * Sets an explicit UUID for the combat entity (random if omitted).
         *
         * @param id entity UUID, may be null
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the mandatory acting minion UUID.
         *
         * @param actingMinionId acting minion UUID, must not be null
         * @return this builder
         */
        public Builder actingMinionId(UUID actingMinionId) {
            this.actingMinionId = actingMinionId;
            return this;
        }

        /**
         * Sets the mandatory defending minion UUID.
         *
         * @param defendingMinionId defending minion UUID, must not be null
         * @return this builder
         */
        public Builder defendingMinionId(UUID defendingMinionId) {
            this.defendingMinionId = defendingMinionId;
            return this;
        }

        /**
         * Sets the mandatory acting player controller UUID (defaults from acting minion
         * if omitted).
         *
         * @param actingPlayerId acting player UUID
         * @return this builder
         */
        public Builder actingPlayerId(UUID actingPlayerId) {
            this.actingPlayerId = actingPlayerId;
            return this;
        }

        /**
         * Sets the mandatory defending player controller UUID (defaults from defending
         * minion if omitted).
         *
         * @param defendingPlayerId defending player UUID
         * @return this builder
         */
        public Builder defendingPlayerId(UUID defendingPlayerId) {
            this.defendingPlayerId = defendingPlayerId;
            return this;
        }

        /**
         * Links the optional suspended parent {@link ActionView} UUID.
         *
         * @param parentActionId parent action UUID, may be null
         * @return this builder
         */
        public Builder parentActionId(UUID parentActionId) {
            this.parentActionId = parentActionId;
            return this;
        }

        /**
         * Sets the initial {@link CombatStep} (default
         * {@link CombatStep#BEFORE_RANGE}).
         *
         * @param step initial step, must not be null
         * @return this builder
         */
        public Builder step(CombatStep step) {
            this.step = Objects.requireNonNull(step, "CombatStep is null");
            return this;
        }

        /**
         * Sets the initial {@link CombatRange} (default {@link CombatRange#CLOSE}).
         *
         * @param range initial range, must not be null
         * @return this builder
         */
        public Builder range(CombatRange range) {
            this.range = Objects.requireNonNull(range, "CombatRange is null");
            return this;
        }

        /**
         * Builds, registers, and initializes the {@link CombatView} in {@code game}.
         *
         * @return constructed and registered {@link CombatView}
         * @throws EngineInvalidArgumentException if mandatory invariants are missing
         */
        public CombatView build() {
            TraceContext context = TraceContext.of(game, "CombatView.Builder.build")
                    .requireNonNull(game, "Game is null")
                    .requireNonNull(actingMinionId, "actingMinionId is null")
                    .requireNonNull(defendingMinionId, "defendingMinionId is null")
                    .enter();

            UUID resolvedActingMinion = actingMinionId;
            UUID resolvedDefendingMinion = defendingMinionId;
            // Nar-Sheptha (101264): while this vampire is in combat, opposing minion is considered the acting minion
            View actingNarSheptha = findActiveNarSheptha(game, resolvedActingMinion);
            View defendingNarSheptha = findActiveNarSheptha(game, resolvedDefendingMinion);
            UUID narOrigActing = null;
            UUID narOrigDefending = null;
            UUID narSwapperId = null;
            if (actingNarSheptha != null && defendingNarSheptha == null) {
                narOrigActing = resolvedActingMinion;
                narOrigDefending = resolvedDefendingMinion;
                narSwapperId = actingNarSheptha.id();
                UUID tmp = resolvedActingMinion;
                resolvedActingMinion = resolvedDefendingMinion;
                resolvedDefendingMinion = tmp;
                UUID tmpP = actingPlayerId;
                actingPlayerId = defendingPlayerId;
                defendingPlayerId = tmpP;
            }
            UUID resolvedActingPlayer = actingPlayerId != null
                    ? actingPlayerId
                    : game.getView(resolvedActingMinion).controllerId();
            UUID resolvedDefendingPlayer = defendingPlayerId != null
                    ? defendingPlayerId
                    : game.getView(resolvedDefendingMinion).controllerId();

            UUID combatId = id != null ? id : UUID.randomUUID();
            Entity.Builder entityBuilder = Entity.builder()
                    .id(combatId)
                    .type(EntityType.COMBAT)
                    .attribute(Attributes.OWNER, resolvedActingPlayer)
                    .attribute(Attributes.CONTROLLER, resolvedActingPlayer)
                    .attribute(Attributes.ACTING_MINION, resolvedActingMinion)
                    .attribute(Attributes.DEFENDING_MINION, resolvedDefendingMinion)
                    .attribute(Attributes.ACTING_PLAYER, resolvedActingPlayer)
                    .attribute(Attributes.DEFENDING_PLAYER, resolvedDefendingPlayer)
                    .attribute(Attributes.IMPULSE_PLAYER, resolvedActingPlayer)
                    .attribute(Attributes.COMBAT_ROUND, 1)
                    .attribute(Attributes.COMBAT_STEP, step.name())
                    .attribute(Attributes.COMBAT_RANGE, range.name())
                    .attribute(Attributes.CONSECUTIVE_PASSES, 0)
                    .attribute(Attributes.STRIKE_PASS, 0)
                    .attribute(Attributes.EFFECT_SEQUENCE, 0)
                    .attribute(Attributes.DAMAGE_SEQUENCE, 0)
                    .attribute(Attributes.PRESS_CONTINUES, false)
                    .attribute(Attributes.COMBAT_ENDED_BY_STRIKE, false)
                    .attribute(Attributes.ACTING_ADDITIONAL_STRIKES, 0)
                    .attribute(Attributes.DEFENDING_ADDITIONAL_STRIKES, 0)
                    .attribute(Attributes.ACTING_ADDITIONAL_STRIKES_GAINED_ROUND, 0)
                    .attribute(Attributes.DEFENDING_ADDITIONAL_STRIKES_GAINED_ROUND, 0)
                    .attribute(Attributes.ACTING_LIMITED_ADDITIONAL_STRIKE_USED, false)
                    .attribute(Attributes.DEFENDING_LIMITED_ADDITIONAL_STRIKE_USED, false)
                    .attribute(Attributes.ACTING_DODGED, false)
                    .attribute(Attributes.DEFENDING_DODGED, false)
                    .attribute(Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_ROUND, 0)
                    .attribute(Attributes.DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND, 0)
                    .attribute(Attributes.ACTING_DAMAGE_INFLICTED_ROUND, 0)
                    .attribute(Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND, 0)
                    .attribute(Attributes.ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false)
                    .attribute(Attributes.DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false)
                    .attribute(Attributes.ACTING_FRENZY_BLOCKED, false)
                    .attribute(Attributes.DEFENDING_FRENZY_BLOCKED, false)
                    .attribute(Attributes.CONTINUE_ACTION_AFTER_COMBAT, false);
            if (parentActionId != null) {
                entityBuilder.attribute(Attributes.ACTION, parentActionId);
            }
            if (narSwapperId != null) {
                entityBuilder.attribute(Attributes.NAR_SHEPTHA_SWAPPED_BY, narSwapperId);
                entityBuilder.attribute(Attributes.NAR_SHEPTHA_ORIGINAL_ACTING, narOrigActing);
                entityBuilder.attribute(Attributes.NAR_SHEPTHA_ORIGINAL_DEFENDING, narOrigDefending);
            }
            // Capture any active Contract card between the combatants (e.g. Priority Contract 101487)
            // so Provision of the Silsila (101503) still resolves even if the contract burns mid-combat.
            captureContractMetadata(game, actingMinionId, defendingMinionId, entityBuilder);
            captureContractMetadata(game, defendingMinionId, actingMinionId, entityBuilder);

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);
            CombatView view = game.getView(combatId, CombatView.class);
            for (UUID cid : List.of(actingMinionId, defendingMinionId)) {
                View m = game.getView(cid);
                if (!m.isAnyContested()) {
                    int handBonus = m.integerValue(Attributes.COMBAT_HAND_SIZE_BONUS, 0).value();
                    if (handBonus > 0) {
                        grantCombatHandSizeBonus(game, m.controllerId(), handBonus);
                    }
                }
            }
            context.leave();
            return view;
        }

        private static View findActiveNarSheptha(Game game, UUID minionId) {
            if (minionId == null || !game.hasView(minionId)) {
                return null;
            }
            View minion = game.getView(minionId);
            if (!net.vekn.vtes.cards.CardRequirements.isVampire().test(game, minion)
                    || minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                return null;
            }
            return minion.attachedViews().stream()
                    .filter(att -> att.isActiveInPlay()
                            && att.hasCardId("101264"))
                    .findFirst()
                    .orElse(null);
        }

        private static void grantCombatHandSizeBonus(Game game, UUID playerId, int amount) {
            if (playerId == null || amount <= 0) {
                return;
            }
            PlayerView p = game.view().player(playerId);
            if (p != null) {
                p.set(Attributes.HAND_SIZE, p.optionalInteger(Attributes.HAND_SIZE, 7) + amount);
                p.set(Attributes.NAR_SHEPTHA_HAND_BONUS,
                        p.optionalInteger(Attributes.NAR_SHEPTHA_HAND_BONUS, 0) + amount);
                if (!p.isOusted() && p.hand().size() < p.effectiveHandSize() && !p.library().isEmpty()) {
                    game.queue().push(Events.drawToHandsize(p.id()));
                }
            }
        }

        private static void captureContractMetadata(
                Game game, UUID contractedMinionId, UUID hunterCandidateId, Entity.Builder entityBuilder) {
            if (contractedMinionId == null || hunterCandidateId == null || !game.hasView(contractedMinionId)) {
                return;
            }
            View contracted = game.getView(contractedMinionId);
            for (View att : contracted.attachedViews()) {
                if (!att.isActiveInPlay()) {
                    continue;
                }
                UUID hunterId = att.optionalId(Attributes.PRIORITY_CONTRACT_HUNTER)
                        .or(() -> {
                            String cid = att.optionalCardId().orElse(null);
                            if ("100420".equals(cid) || "100546".equals(cid) || "100880".equals(cid)) {
                                return att.optionalId(Attributes.OPTION);
                            }
                            if ("100884".equals(cid) && game.hasView(hunterCandidateId)) {
                                View hunter = game.getView(hunterCandidateId);
                                boolean eligible = net.vekn.vtes.cards.CardRequirements.isVampire().test(game, hunter)
                                        && net.vekn.vtes.cards.CardRequirements.hasClan(Clan.BANU_HAQIM).test(game, hunter)
                                        && (net.vekn.vtes.cards.CardRequirements.hasSect(Sect.INDEPENDENT).test(game, hunter)
                                        || net.vekn.vtes.cards.CardRequirements.hasSect(Sect.ANARCH).test(game, hunter));
                                if (eligible) {
                                    return Optional.of(hunterCandidateId);
                                }
                            }
                            return Optional.empty();
                        })
                        .orElse(null);
                if (hunterCandidateId.equals(hunterId)) {
                    entityBuilder.attribute(Attributes.CONTRACT_CARD_ID, att.id());
                    entityBuilder.attribute(Attributes.CONTRACT_HUNTER_ID, hunterCandidateId);
                    return;
                }
            }
        }
    }
}
