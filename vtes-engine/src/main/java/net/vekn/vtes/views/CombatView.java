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
import net.vekn.vtes.utils.Conversions;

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
        if (fromBlock && action.optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false)) {
            combat.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true);
        }
        if (fromBlock && action.optionalBoolean(Attributes.GANG_TACTICS_CLOSE_RANGE, false)) {
            combat.set(Attributes.GANG_TACTICS_CLOSE_RANGE, true);
        }
        if (action.optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false)) {
            combat.set(Attributes.NEUTRAL_GUARD_LONG_RANGE, true);
            combat.setRange(CombatRange.LONG);
            combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
        }
        if (fromBlock && action.optionalBoolean(Attributes.SQUIRREL_BALANCE_LONG_RANGE, false)
                && !combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)) {
            combat.setRange(CombatRange.LONG);
            combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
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
            String tempCardId = combatActorView.optionalString(Attributes.CARD_ID).orElse(null);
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
            View defendingMinion = game.getView(defendingMinionId);
            String eligibleRifles = defendingMinion.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isContested()
                            && "101816".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .map(att -> att.id().toString())
                    .collect(java.util.stream.Collectors.joining(","));
            if (!eligibleRifles.isEmpty()) {
                combat.set(Attributes.SNIPER_RIFLE_ELIGIBLE, eligibleRifles);
            }
        }

        for (CombatCarryoverSpec spec : action.definition().combatCarryovers(game, action)) {
            if (spec.timing().matches(fromBlock)) {
                UUID beneficiary = switch (spec.target()) {
                    case ACTING_MINION, EFFECT_SUBJECT -> actingMinionId;
                    case DEFENDING_MINION -> defendingMinionId;
                };
                promoteCarryover(game, combat, spec.combatEffectDefinitionId(), beneficiary,
                        action.sourceCardId().orElse(null), action.optionalString(Attributes.CARD_ID).orElse(null),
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
                            effectView.optionalString(Attributes.CARD_ID).orElse(null),
                            effectView.effectLevel().orElse(null));
                }
            }
        }

        attachPermanentCombatEffects(game, combat, actingMinionId);
        attachPermanentCombatEffects(game, combat, defendingMinionId);
        combat.reapplyCombatDurationRoundGrants();
        applyCombatEntryEffects(game, combat, fromBlock);

        combat.reconcile();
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
        context.leave();
        return combat;
    }

    private static void applyCombatEntryEffects(Game game, CombatView combat, boolean fromBlock) {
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
        for (View attached : minion.attachedViews()) {
            if (attached.isInPlay() && !attached.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, attached)) {
                attached.optionalCard().ifPresent(card -> {
                    for (CombatEffectDefinition def : card.definedCombatEffectDefinitions()) {
                        if (def.usableSteps().isEmpty()) {
                            promoteCarryover(game, combat, def.id(), combatantId,
                                    attached.id(), card.id(), attached.effectLevel().orElse(null));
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
        View target = findViewById(packet.targetMinionId()).orElse(null);
        if (target != null && CombatModifier.isImmuneToDamage(game(), this, packet, target)) {
            return;
        }
        if (target != null
                && target.isInPlay()
                && "100335".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && target.attachedToId().map(packet.sourceEntityId()::equals).orElse(false)) {
            return;
        }
        DamagePacket effectivePacket = packet;
        if (effectivePacket.sourceKind() == DamageSourceKind.RETAINER
                && effectivePacket.sourceEntityId() != null) {
            int retainerBonus = findViewById(effectivePacket.sourceEntityId())
                    .map(v -> v.optionalInteger("retainerDamageBonus", 0))
                    .orElse(0);
            if (retainerBonus > 0) {
                effectivePacket = new DamagePacket(
                        effectivePacket.packetId(),
                        effectivePacket.targetMinionId(),
                        effectivePacket.sourceKind(),
                        effectivePacket.sourceEntityId(),
                        effectivePacket.sourceCardId(),
                        effectivePacket.damageType(),
                        effectivePacket.initialAmount() + retainerBonus,
                        effectivePacket.preventedAmount(),
                        effectivePacket.fortitudeUnpreventable(),
                        effectivePacket.unpreventable());
            }
        }
        if (packet.damageType() == DamageType.NORMAL && target != null) {
            boolean upgradeToAggravated = optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false)
                    && net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), target);
            if (!upgradeToAggravated && !packet.sourceKind().isEnvironmental()) {
                View sourceMinion = findViewById(packet.sourceEntityId()).orElse(null);
                if (sourceMinion != null
                        && !sourceMinion.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game(), sourceMinion)) {
                    String aggClans = sourceMinion.get(Attributes.AGGRAVATED_DAMAGE_AGAINST_CLAN);
                    if (aggClans != null && !aggClans.isBlank()) {
                        for (String token : aggClans.split(",")) {
                            String trimmed = token.trim();
                            if (!trimmed.isEmpty()
                                    && net.vekn.vtes.cards.CardRequirements.hasClan(trimmed).test(game(), target)) {
                                upgradeToAggravated = true;
                                break;
                            }
                        }
                    }
                }
            }
            if (!upgradeToAggravated
                    && CombatModifier.shouldUpgradeDamageToAggravated(game(), this, packet, target)) {
                upgradeToAggravated = true;
            }
            if (upgradeToAggravated) {
                effectivePacket = new DamagePacket(
                        packet.packetId(),
                        packet.targetMinionId(),
                        packet.sourceKind(),
                        packet.sourceEntityId(),
                        packet.sourceCardId(),
                        DamageType.AGGRAVATED,
                        packet.initialAmount(),
                        packet.preventedAmount(),
                        packet.fortitudeUnpreventable(),
                        packet.unpreventable());
            }
        }
        View striker = findViewById(packet.sourceEntityId()).orElse(null);
        if (striker != null
                && !striker.isAnyContested()
                && "201785".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))
                && effectivePacket.initialAmount() > 0
                && !striker.id().equals(effectivePacket.targetMinionId())
                && !effectivePacket.sourceKind().isEnvironmental()
                && isDeclaredRangedStrike(striker.id())) {
            effectivePacket = new DamagePacket(
                    effectivePacket.packetId(),
                    effectivePacket.targetMinionId(),
                    effectivePacket.sourceKind(),
                    effectivePacket.sourceEntityId(),
                    effectivePacket.sourceCardId(),
                    effectivePacket.damageType(),
                    effectivePacket.initialAmount() + 1,
                    effectivePacket.preventedAmount(),
                    effectivePacket.fortitudeUnpreventable(),
                    effectivePacket.unpreventable());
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

    private boolean isDeclaredRangedStrike(UUID minionId) {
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
                UUID prevCtrl = burned.optionalId(Attributes.CONTROLLER).orElse(null);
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
        Objects.requireNonNull(minionId, "minionId is null");
        removePendingRegionChange(minionId);
        String key = isActingMinion(minionId)
                ? Attributes.ACTING_UNDEAD_PERSISTENCE
                : Attributes.DEFENDING_UNDEAD_PERSISTENCE;
        set(key, true);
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
            if ("102012:trap".equals(effect.definition().id())) {
                effect.sourceCardId()
                        .filter(id -> !id.equals(playedCardId))
                        .flatMap(this::findViewById)
                        .filter(View::isInPlay)
                        .ifPresent(trapCard -> trapCard.set(Attributes.COUNTERS, 3));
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

    private void recordDamageInflicted(UUID minionId, int amount, boolean handDamage) {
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
            TriggerContext dmgCtx = TriggerContext.combatDamageInflicted(
                    id(), inflictorId, target.id(), amount, handDamage);
            for (Trigger trigger : game().view().matchingTriggers(dmgCtx)) {
                game().view().trigger(trigger.id())
                        .filter(t -> t.definition().condition().test(game(), t))
                        .ifPresent(t -> t.definition().effect().execute(game(), t, dmgCtx));
            }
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
        View minion = game().getView(minionId);
        int cardBase = minion.optionalCard()
                .map(card -> card.get(Card.STRENGTH))
                .filter(raw -> !raw.isBlank())
                .map(Integer::parseInt)
                .orElse(1);
        int baseStrength = Math.max(0, minion.integerValue(Attributes.STRENGTH, cardBase).value());
        int delta = 0;
        for (CombatEffectView effectView : attachedEffects()) {
            UUID subjectId = effectView.subjectId().orElse(null);
            if (subjectId == null || minionId.equals(subjectId)) {
                for (AttributeEffect effect : effectView.definition().attributeEffects()) {
                    if (Attributes.STRENGTH.equals(effect.attribute())
                            && effect.test(effectView, minion)) {
                        String applied = effect.alter(effectView, Value.of(String.valueOf(delta))).value();
                        delta = Integer.parseInt(applied);
                    }
                }
            }
        }
        UUID opponentId = isActingMinion(minionId) ? defendingMinionId() : actingMinionId();
        View opponent = opponentId != null ? findViewById(opponentId).orElse(null) : null;
        delta += CombatModifier.strengthDelta(game(), this, minion, opponent);
        return Math.max(0, baseStrength + delta);
    }

    /**
     * Clears round-scoped trackers, strikes, and counters when transitioning to a
     * new round.
     */
    public void clearRoundTrackers() {
        set(Attributes.COMBAT_ROUND_USED_ACTIONS, "");
        set(Attributes.USED_WEAPONS_ROUND, "");
        set(Attributes.STRIKE_PASS, 0);
        set(Attributes.PRESS_CONTINUES, false);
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
        set(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING, false);
        set(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, false);
        set(Attributes.ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false);
        set(Attributes.DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false);
        set(Attributes.MARIEL_DAMAGE_AFTER_COMBAT, false);
        getEntity().set(Attributes.LAST_MANEUVER_MINION, null);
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
    public boolean isWeaponDamageSuppressedThisRound(UUID minionId) {
        return isActingMinion(Objects.requireNonNull(minionId, "minionId is null"))
                ? optionalBoolean(Attributes.ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false)
                : optionalBoolean(Attributes.DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND, false);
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
                && minion.booleanValue(Attributes.AGGRAVATED_HAND_DAMAGE, false).value()) {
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
                updated.add(new DamagePacket(
                        p.packetId(),
                        p.targetMinionId(),
                        p.sourceKind(),
                        p.sourceEntityId(),
                        p.sourceCardId(),
                        DamageType.AGGRAVATED,
                        p.initialAmount(),
                        p.preventedAmount(),
                        p.fortitudeUnpreventable(),
                        p.unpreventable()));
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
            String token = usageToken(minionId, entry.sourceView().id(), grant.grantId());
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
        if (step() != CombatStep.PRESS || minionId.equals(lastPressMinionId().orElse(null))) {
            return false;
        }
        View minion = game().getView(minionId);
        boolean continuing = pressContinues();
        for (GrantSource<PressGrant> entry : activePressGrants(minionId)) {
            PressGrant grant = entry.grant();
            String token = usageToken(minionId, entry.sourceView().id(), grant.grantId());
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
        String token = usageToken(minionId, sourceView.id(), grant.grantId());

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
        context.require(() -> !isCannotPressThisRound(minionId),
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
        String token = usageToken(minionId, sourceView.id(), grant.grantId());

        context.require(() -> isGrantUsageAvailable(grant.usage(), token),
                "Press grant usage exhausted");
        context.require(() -> grant.appliesTo(continuing),
                "Press grant direction does not apply to current press state");
        boolean targetContinues = direction.resultingContinues(continuing);
        context.require(() -> grant.direction().resultingContinues(continuing) == targetContinues,
                "Press grant does not permit direction " + direction);
        context.require(() -> grant.isUsable(game(), this, minion, sourceView),
                "Press grant is not currently usable");
        if (grant.bloodCost() > 0) {
            context.require(() -> minion.optionalInteger(Attributes.BLOOD, 0) >= grant.bloodCost(),
                    "Minion lacks blood required to activate press grant");
        }

        consumeGrant(grant.usage(), token, sourceView);
        if (grant.bloodCost() > 0) {
            net.vekn.vtes.effects.standard.StandardGameActions.payBlood(minion, grant.bloodCost());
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
            if (consecutivePasses() == 0) {
                Optional<UUID> nextHolder = findPlayablePreStrikeUseHolder(playerId)
                        .or(() -> findPlayableRotschreckHolder().filter(id -> !id.equals(playerId)));
                if (nextHolder.isPresent()) {
                    set(Attributes.CONSECUTIVE_PASSES, 1);
                    setImpulsePlayer(nextHolder.get());
                    context.leave();
                    return;
                }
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
        if (prevStep != CombatStep.END_OF_ROUND && prevStep != CombatStep.PRESS && prevStep != CombatStep.END_OF_COMBAT) {
            parentAction().ifPresent(a -> a.set(Attributes.ACTION_COMBAT_ENDED_BEFORE_PRESS, true));
        }
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setImpulsePlayer(actingPlayerId());
        setStep(CombatStep.END_OF_COMBAT);
        recordCombatLog("COMBAT_END", null, "Combat ended");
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

    private boolean isBloodSorceryStrikeCandidate(StrikeCandidate candidate) {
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
     */
    public record AvailablePrevention(UUID sourceId, DamagePreventionSpec spec, List<Integer> targetPacketIds) {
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
        if (step() != CombatStep.DETERMINE_RANGE || minionId.equals(lastManeuverMinionId().orElse(null))) {
            return List.of();
        }
        View minion = game().getView(minionId);
        CombatRange currentRange = range();
        List<AvailableManeuver> result = new ArrayList<>();
        for (GrantSource<ManeuverGrant> entry : activeManeuverGrants(minionId)) {
            ManeuverGrant grant = entry.grant();
            View sourceView = entry.sourceView();
            String token = usageToken(minionId, sourceView.id(), grant.grantId());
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
            StrikeDefinition strikeDef = weaponOpt.get().strike();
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
        boolean continuing = pressContinues();
        List<AvailablePress> result = new ArrayList<>();
        for (GrantSource<PressGrant> entry : activePressGrants(minionId)) {
            PressGrant grant = entry.grant();
            View sourceView = entry.sourceView();
            String token = usageToken(minionId, sourceView.id(), grant.grantId());
            if (grant.appliesTo(continuing)
                    && isGrantUsageAvailable(grant.usage(), token)
                    && (grant.bloodCost() <= 0 || minion.optionalInteger(Attributes.BLOOD, 0) >= grant.bloodCost())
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
        if (step() != CombatStep.DAMAGE_RESOLUTION) {
            return List.of();
        }
        List<DamagePacket> targetPackets = new ArrayList<>();
        for (DamagePacket packet : pendingDamagePackets()) {
            if (packet.remaining() > 0
                    && !packet.unpreventable()
                    && (minionId.equals(packet.targetMinionId())
                    || isAttachedToMinion(minionId, packet.targetMinionId()))) {
                targetPackets.add(packet);
            }
        }
        if (targetPackets.isEmpty()) {
            return List.of();
        }
        View minionView = game().getView(minionId);
        int minionBlood = minionView.optionalInteger(Attributes.BLOOD, 0);
        boolean equipmentForbidden = isEquipmentForbidden(minionId);
        List<AvailablePrevention> result = new ArrayList<>();
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || minionId.equals(subject)) && effect.hasRemainingUses()) {
                if (equipmentForbidden && isEquipmentPreventionSource(effect)) {
                    continue;
                }
                for (DamagePreventionSpec spec : effect.definition().preventionSpecs()) {
                    if (spec.initialStrikeOnly() && strikePass() != 0) {
                        continue;
                    }
                    if (spec.bloodCost() > 0 && minionBlood < spec.bloodCost()) {
                        continue;
                    }
                    String token = usageToken(minionId, effect.id(), spec.grantId());
                    if (isGrantUsageAvailable(spec.usage(), token)) {
                        List<Integer> matchingPacketIds = new ArrayList<>();
                        for (DamagePacket packet : targetPackets) {
                            // [LSJ 20040812-2] [PIB 20130327]: Effects that treat aggravated damage as
                            // normal for mending do NOT make aggravated damage preventable by
                            // non-aggravated-only prevention effects.
                            if (spec.matches(packet)) {
                                matchingPacketIds.add(packet.packetId());
                            }
                        }
                        if (!matchingPacketIds.isEmpty()) {
                            result.add(new AvailablePrevention(effect.id(), spec, matchingPacketIds));
                        }
                    }
                }
            }
        }
        return List.copyOf(result);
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

    private boolean isEquipmentLockedUntilNextRound(View equip) {
        if (equip == null) {
            return false;
        }
        String stamp = id() + ":" + round();
        return stamp.equals(equip.optionalString(Attributes.STOLEN_EQUIPMENT_ROUND).orElse(null));
    }

    private boolean canAffordStrikeDeclarationSurcharge(View striker, View opponent, StrikeCandidate candidate) {
        int extra = CombatModifier.strikeDeclarationExtraCost(game(), this, striker, opponent, candidate);
        if (extra <= 0) {
            return true;
        }
        if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), striker)) {
            return striker.optionalInteger(Attributes.BLOOD, 0) >= extra;
        }
        return striker.optionalInteger(Attributes.LIFE, 0) >= extra;
    }

    public List<StrikeCandidate> legalStrikeCandidates(UUID minionId) {
        TraceContext context = TraceContext.of(this, "legalStrikeCandidates")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");

        CombatRange currentRange = range();
        List<StrikeCandidate> candidates = new ArrayList<>();

        StrikeCandidate hand = StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                .firstStrike(hasEffectFirstStrike(minionId, StrikeKind.HAND_STRIKE, null, null))
                .allowedRanges(CombatRange.CLOSE)
                .build();
        if (hand.usableAt(currentRange) && strikeRestrictionReason(minionId, hand).isEmpty()) {
            candidates.add(hand);
        }

        View striker = game().getView(minionId);
        if (!isWeaponForbidden(minionId)) {
            for (View attached : striker.attachedViews()) {
                if (attached.isInPlay() && !attached.isContested()
                        && !attached.optionalBoolean(Attributes.COAGULANT_PENALTY, false)) {
                    attached.optionalCard().flatMap(Card::weaponDefinition).ifPresent(weapon -> {
                        if (isEquipmentLockedUntilNextRound(attached)) {
                            return;
                        }
                        if ("101235".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))
                                && attached.optionalInteger(Attributes.MOLOTOV_EQUIPPED_ROUND, 0) == round()) {
                            return;
                        }
                        if (round() == 1
                                && Optional.of(attached.id()).equals(optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON))) {
                            return;
                        }
                        boolean allowedForRestrictedPass = strikePass() > 0 && optionalId(isActingMinion(minionId)
                                ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON)
                                .map(attached.id()::equals)
                                .orElse(false);
                        if (weapon.oncePerRound() && hasUsedWeaponThisRound(attached.id()) && !allowedForRestrictedPass) {
                            return;
                        }
                        if (weapon.oncePerCombat() && hasUsedWeaponThisCombat(attached.id())) {
                            return;
                        }
                        if (round() < weapon.minRound()) {
                            return;
                        }
                        StrikeDefinition strikeDef = weapon.strike();
                        boolean effectiveWeaponFirstStrike = strikeDef.firstStrike()
                                || hasInnateGunFirstStrike(striker, attached, weapon)
                                || hasEffectFirstStrike(minionId, StrikeKind.WEAPON_STRIKE, weapon, strikeDef);
                        StrikeKind candidateKind = strikeDef.kind() == StrikeKind.COMBAT_ENDS
                                ? StrikeKind.COMBAT_ENDS
                                : StrikeKind.WEAPON_STRIKE;
                        StrikeCandidate candidate = StrikeCandidate.builder(candidateKind)
                                .weaponCardId(attached.id())
                                .strikeDefinitionId(strikeDef.id())
                                .firstStrike(effectiveWeaponFirstStrike)
                                .allowedRanges(strikeDef.allowedRanges())
                                .build();
                        if (candidate.usableAt(currentRange)
                                && strikeRestrictionReason(minionId, candidate).isEmpty()) {
                            candidates.add(candidate);
                        }
                    });
                }
            }
        }

        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || minionId.equals(subject)) && effect.hasRemainingUses()) {
                effect.definition().strikeDefinition().ifPresent(strikeDef -> {
                    StrikeCandidate candidate = StrikeCandidate.builder(strikeDef.kind())
                            .strikeDefinitionId(effect.definitionId())
                            .sourceCardId(effect.id())
                            .firstStrike(strikeDef.firstStrike()
                                    || hasEffectFirstStrike(minionId, strikeDef.kind(), null, strikeDef))
                            .allowedRanges(strikeDef.allowedRanges())
                            .build();
                    if (candidate.usableAt(currentRange) && strikeRestrictionReason(minionId, candidate).isEmpty()) {
                        candidates.add(candidate);
                    }
                });
            }
        }

        UUID committedSourceId = strikePass() == 0 ? committedStrikeSource(minionId).orElse(null) : null;
        if (committedSourceId != null) {
            candidates.removeIf(c -> !committedSourceId.equals(c.weaponCardId())
                    && !committedSourceId.equals(c.sourceCardId()));
        }
        UUID oppIdForCost = opposingMinionId(minionId);
        View oppViewForCost = oppIdForCost != null && game().hasView(oppIdForCost)
                ? game().getView(oppIdForCost)
                : null;
        if (oppViewForCost != null) {
            candidates.removeIf(c -> !canAffordStrikeDeclarationSurcharge(striker, oppViewForCost, c));
        }

        boolean optionalNoStrike = committedSourceId == null
                && oppViewForCost != null
                && CombatModifier.allowsOptionalNoStrike(game(), this, striker, oppViewForCost);
        if (candidates.isEmpty() || optionalNoStrike) {
            StrikeCandidate none = StrikeCandidate.builder(StrikeKind.NONE).build();
            if (committedSourceId != null || optionalNoStrike || strikeRestrictionReason(minionId, none).isEmpty()) {
                candidates.add(none);
            }
        }
        return Collections.unmodifiableList(candidates);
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
        TraceContext context = TraceContext.of(this, "chooseStrike")
                .argument("playerId", playerId)
                .argument("kind", kind)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(kind, "StrikeKind is null")
                .enter();
        context.require(() -> step() == CombatStep.CHOOSE_STRIKES,
                "Cannot choose strike outside CHOOSE_STRIKES");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold combat impulse");

        UUID minionId = combatantForPlayer(playerId);
        View striker = game().getView(minionId);
        context.require(() -> declaredStrike(minionId).isEmpty(),
                "Minion has already declared a strike in this pass");
        context.require(() -> !continueActionAfterCombat || kind == StrikeKind.COMBAT_ENDS,
                "continueActionAfterCombat is only valid for COMBAT_ENDS");
        if (strikePass() == 0 && kind != StrikeKind.NONE) {
            UUID committedSourceId = committedStrikeSource(minionId).orElse(null);
            if (committedSourceId != null) {
                boolean matchesCommitted = committedSourceId.equals(weaponCardId)
                        || committedSourceId.equals(sourceCardId)
                        || (sourceCardId != null && findViewById(committedSourceId)
                        .filter(CombatEffectView.class::isInstance)
                        .map(CombatEffectView.class::cast)
                        .flatMap(CombatEffectView::sourceCardId)
                        .map(sourceCardId::equals)
                        .orElse(false));
                context.require(() -> matchesCommitted,
                        "Minion is committed to strike with the maneuver source");
            }
        }

        CombatRange currentRange = range();
        String normalizedDefId = (strikeDefinitionId == null || strikeDefinitionId.isBlank())
                ? null
                : strikeDefinitionId.trim();
        WeaponDefinition usedWeapon = null;
        CombatEffectView usedStrikeEffect = null;
        boolean effectiveFirstStrike = firstStrike;
        StrikeCandidate candidate;

        switch (kind) {
            case HAND_STRIKE -> {
                context.require(() -> currentRange == CombatRange.CLOSE,
                        "Hand strike is only allowed at CLOSE range");
                effectiveFirstStrike = firstStrike
                        || hasEffectFirstStrike(minionId, StrikeKind.HAND_STRIKE, null, null);
                candidate = StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                        .weaponCardId(weaponCardId)
                        .sourceCardId(sourceCardId)
                        .strikeDefinitionId(normalizedDefId)
                        .firstStrike(effectiveFirstStrike)
                        .allowedRanges(CombatRange.CLOSE)
                        .build();
            }
            case WEAPON_STRIKE -> {
                context.require(() -> !isWeaponForbidden(striker.id()),
                        "Weapons cannot be used during this combat");
                context.require(() -> weaponCardId != null,
                        "WeaponCardId is required for WEAPON_STRIKE");
                View weaponView = striker.attachedViews().stream()
                        .filter(v -> weaponCardId.equals(v.id()))
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && !v.optionalBoolean(Attributes.COAGULANT_PENALTY, false))
                        .findFirst()
                        .orElseThrow(() -> context.invalidArgument("Equipped weapon not found on striker").build());
                WeaponDefinition weaponDef = weaponView.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .orElseThrow(() -> context.invalidArgument("Attached card has no WeaponDefinition").build());
                if ("101235".equals(weaponView.optionalString(Attributes.CARD_ID).orElse(null))) {
                    context.require(
                            () -> weaponView.optionalInteger(Attributes.MOLOTOV_EQUIPPED_ROUND, 0) != round(),
                            "Molotov Cocktail cannot be used the round it is put in play");
                }
                boolean allowedForRestrictedPass = strikePass() > 0 && optionalId(isActingMinion(minionId)
                        ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                        : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON)
                        .map(weaponCardId::equals)
                        .orElse(false);
                if (weaponDef.oncePerRound() && !allowedForRestrictedPass) {
                    context.require(() -> !hasUsedWeaponThisRound(weaponCardId),
                            "Weapon has already been used to strike this round");
                }
                if (weaponDef.oncePerCombat()) {
                    context.require(() -> !hasUsedWeaponThisCombat(weaponCardId),
                            "Weapon has already been used to strike this combat");
                }
                context.require(() -> round() >= weaponDef.minRound(),
                        "Weapon cannot be used before round " + weaponDef.minRound());
                StrikeDefinition strikeDef = weaponDef.strike();
                context.require(() -> strikeDef.usableAt(currentRange),
                        "Weapon strike is not usable at " + currentRange + " range");
                usedWeapon = weaponDef;
                effectiveFirstStrike = strikeDef.firstStrike()
                        || hasInnateGunFirstStrike(striker, weaponView, weaponDef)
                        || firstStrike
                        || hasEffectFirstStrike(minionId, StrikeKind.WEAPON_STRIKE, weaponDef, strikeDef);
                normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                candidate = StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                        .weaponCardId(weaponCardId)
                        .sourceCardId(sourceCardId)
                        .strikeDefinitionId(normalizedDefId)
                        .firstStrike(effectiveFirstStrike)
                        .allowedRanges(strikeDef.allowedRanges())
                        .build();
            }
            case SPECIAL -> {
                StrikeDefinition strikeDef = resolveStrikeDefinition(minionId, sourceCardId, normalizedDefId)
                        .orElseThrow(() -> context.invalidArgument("StrikeDefinition is required for SPECIAL strike")
                                .build());
                context.require(() -> strikeDef.kind() == StrikeKind.SPECIAL,
                        "StrikeDefinition kind mismatch for SPECIAL strike");
                context.require(() -> strikeDef.usableAt(currentRange),
                        "Special strike is not usable at " + currentRange + " range");
                effectiveFirstStrike = strikeDef.firstStrike()
                        || firstStrike
                        || hasEffectFirstStrike(minionId, StrikeKind.SPECIAL, null, strikeDef);
                normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                candidate = StrikeCandidate.builder(StrikeKind.SPECIAL)
                        .sourceCardId(sourceCardId)
                        .strikeDefinitionId(normalizedDefId)
                        .firstStrike(effectiveFirstStrike)
                        .allowedRanges(strikeDef.allowedRanges())
                        .build();
            }
            case DODGE, COMBAT_ENDS -> {
                if (kind == StrikeKind.COMBAT_ENDS && weaponCardId != null) {
                    context.require(() -> !isWeaponForbidden(minionId),
                            "Weapons cannot be used in this combat");
                    View weaponView = striker.attachedViews().stream()
                            .filter(v -> weaponCardId.equals(v.id()))
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && !v.optionalBoolean(Attributes.COAGULANT_PENALTY, false))
                            .findFirst()
                            .orElseThrow(() -> context.invalidArgument("Equipped weapon not found on striker").build());
                    WeaponDefinition weaponDef = weaponView.optionalCard()
                            .flatMap(Card::weaponDefinition)
                            .orElseThrow(() -> context.invalidArgument("Attached card has no WeaponDefinition").build());
                    StrikeDefinition strikeDef = weaponDef.strike();
                    context.require(() -> strikeDef.kind() == StrikeKind.COMBAT_ENDS,
                            "Weapon strike is not COMBAT_ENDS");
                    if (weaponDef.oncePerRound()) {
                        context.require(() -> !hasUsedWeaponThisRound(weaponCardId),
                                "Weapon has already been used to strike this round");
                    }
                    if (weaponDef.oncePerCombat()) {
                        context.require(() -> !hasUsedWeaponThisCombat(weaponCardId),
                                "Weapon has already been used to strike this combat");
                    }
                    context.require(() -> round() >= weaponDef.minRound(),
                            "Weapon cannot be used before round " + weaponDef.minRound());
                    context.require(() -> strikeDef.usableAt(currentRange),
                            "Weapon strike is not usable at " + currentRange + " range");
                    usedWeapon = weaponDef;
                    effectiveFirstStrike = strikeDef.firstStrike()
                            || firstStrike
                            || hasEffectFirstStrike(minionId, kind, weaponDef, strikeDef);
                    normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                    candidate = StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                            .weaponCardId(weaponCardId)
                            .sourceCardId(sourceCardId)
                            .strikeDefinitionId(normalizedDefId)
                            .firstStrike(effectiveFirstStrike)
                            .allowedRanges(strikeDef.allowedRanges())
                            .build();
                } else {
                    CombatEffectView matchingAttached = null;
                    for (CombatEffectView effect : attachedEffects()) {
                        UUID subject = effect.subjectId().orElse(null);
                        boolean matchesSubject = subject == null || minionId.equals(subject);
                        boolean matchesSource = sourceCardId != null
                                && (sourceCardId.equals(effect.id())
                                || effect.sourceCardId().map(sourceCardId::equals).orElse(false));
                        boolean matchesDef = normalizedDefId != null && normalizedDefId.equals(effect.definitionId());
                        if (matchesSubject && (matchesSource || matchesDef)
                                && effect.definition().strikeDefinition().map(sd -> sd.kind() == kind).orElse(false)) {
                            matchingAttached = effect;
                            if (effect.hasRemainingUses()) {
                                break;
                            }
                        }
                    }
                    if (matchingAttached != null) {
                        CombatEffectView finalAttached = matchingAttached;
                        context.require(finalAttached::hasRemainingUses,
                                kind + " strike effect has no remaining uses");
                        usedStrikeEffect = finalAttached;
                    }
                    Optional<StrikeDefinition> optDef = resolveStrikeDefinition(minionId, sourceCardId, normalizedDefId);
                    if (optDef.isPresent()) {
                        StrikeDefinition strikeDef = optDef.get();
                        context.require(() -> strikeDef.kind() == kind,
                                "StrikeDefinition kind mismatch for " + kind);
                        context.require(() -> strikeDef.usableAt(currentRange),
                                kind + " strike is not usable at " + currentRange + " range");
                        effectiveFirstStrike = strikeDef.firstStrike()
                                || firstStrike
                                || hasEffectFirstStrike(minionId, kind, null, strikeDef);
                        normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                        candidate = StrikeCandidate.builder(kind)
                                .sourceCardId(sourceCardId)
                                .strikeDefinitionId(normalizedDefId)
                                .firstStrike(effectiveFirstStrike)
                                .allowedRanges(strikeDef.allowedRanges())
                                .build();
                    } else {
                        candidate = StrikeCandidate.builder(kind)
                                .sourceCardId(sourceCardId)
                                .strikeDefinitionId(normalizedDefId)
                                .firstStrike(effectiveFirstStrike)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .build();
                    }
                }
            }
            case NONE -> {
                View strikerView = game().getView(minionId);
                UUID oppIdForNone = opposingMinionId(minionId);
                View oppViewForNone = oppIdForNone != null && game().hasView(oppIdForNone)
                        ? game().getView(oppIdForNone)
                        : null;
                boolean optionalNoStrike = committedStrikeSource(minionId).isEmpty()
                        && oppViewForNone != null
                        && CombatModifier.allowsOptionalNoStrike(game(), this, strikerView, oppViewForNone);
                boolean allowNone = strikePass() > 0
                        || optionalNoStrike
                        || legalStrikeCandidates(minionId).stream().allMatch(c -> c.kind() == StrikeKind.NONE);
                context.require(() -> allowNone,
                        "Cannot declare NONE when a legal strike option is available");
                candidate = StrikeCandidate.builder(StrikeKind.NONE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build();
            }
            default -> throw context.invalidArgument("Unsupported StrikeKind: " + kind).build();
        }

        if (kind != StrikeKind.NONE) {
            View strikerView = game().getView(minionId);
            Optional<String> forbiddenReason = strikeRestrictionReason(minionId, candidate);
            if (forbiddenReason.isPresent()) {
                throw context.invalidArgument(forbiddenReason.get()).build();
            }
            if (strikePass() == 0
                    && ("201421".equals(strikerView.optionalString(Attributes.CARD_ID).orElse(null))
                    || "201421".equals(strikerView.optionalString(Attributes.MERGED_CARD_ID).orElse(null)))
                    && !strikerView.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game(), strikerView)
                    && isBloodSorceryStrikeCandidate(candidate)) {
                set(Attributes.VALERIUS_THA_STRUCK, true);
            }
            UUID oppIdForSurcharge = opposingMinionId(minionId);
            View oppViewForSurcharge = oppIdForSurcharge != null && game().hasView(oppIdForSurcharge)
                    ? game().getView(oppIdForSurcharge)
                    : null;
            if (oppViewForSurcharge != null) {
                int extraCost = CombatModifier.strikeDeclarationExtraCost(
                        game(), this, strikerView, oppViewForSurcharge, candidate);
                if (extraCost > 0) {
                    if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), strikerView)) {
                        context.require(() -> strikerView.optionalInteger(Attributes.BLOOD, 0) >= extraCost,
                                "Insufficient blood to pay strike declaration surcharge");
                        net.vekn.vtes.effects.standard.StandardGameActions.payBlood(strikerView, extraCost);
                    } else {
                        int life = strikerView.optionalInteger(Attributes.LIFE, 0);
                        context.require(() -> life >= extraCost,
                                "Insufficient life to pay strike declaration surcharge");
                        int remaining = life - extraCost;
                        strikerView.set(Attributes.LIFE, remaining);
                        if (remaining <= 0) {
                            Region dest = net.vekn.vtes.cards.CardRequirements.isImbued().test(game(), strikerView)
                                    ? Region.INCAPACITATED
                                    : Region.ASH_HEAP;
                            recordPendingRegionChange(
                                    new PendingRegionChange(minionId, dest, RegionChangeCause.ZERO_LIFE));
                        }
                    }
                }
            }
        }

        if (usedWeapon != null) {
            if (usedWeapon.oncePerRound()) {
                markWeaponUsedThisRound(weaponCardId);
            }
            if (usedWeapon.oncePerCombat()) {
                markWeaponUsedThisCombat(weaponCardId);
            }
            if (strikePass() == 0 && usedWeapon.additionalStrikes() > 0
                    && canGainAdditionalStrike(minionId)) {
                addAdditionalStrikes(minionId, usedWeapon.additionalStrikes());
            }
            if (strikePass() == 0 && usedWeapon.limitedAdditionalStrikes() > 0
                    && canGainLimitedAdditionalStrike(minionId)) {
                addLimitedAdditionalStrikes(minionId, usedWeapon.limitedAdditionalStrikes());
            }
            if (strikePass() == 0 && weaponCardId != null && game().hasView(weaponCardId)) {
                String weaponCardDefId = game().getView(weaponCardId)
                        .optionalString(Attributes.CARD_ID).orElse(null);
                if (("100032".equals(weaponCardDefId) || usedWeapon.limitedAdditionalStrikeWithSelf())
                        && canGainLimitedAdditionalStrike(minionId)) {
                    addLimitedAdditionalStrike(minionId);
                    set(isActingMinion(minionId)
                            ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                            : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, weaponCardId);
                }
            }
        }

        DeclaredStrike declared = DeclaredStrike.builder(kind)
                .weaponCardId(weaponCardId)
                .sourceCardId(sourceCardId)
                .strikeDefinitionId(normalizedDefId)
                .firstStrike(effectiveFirstStrike)
                .continueActionAfterCombat(continueActionAfterCombat)
                .build();
        setDeclaredStrike(minionId, declared);
        recordCombatLog("STRIKE", minionId,
                combatantDisplayName(minionId) + " strikes: " + formatStrikeSummary(declared));

        if (kind == StrikeKind.DODGE) {
            set(isActingMinion(minionId) ? Attributes.ACTING_DODGED : Attributes.DEFENDING_DODGED, true);
        }
        if (usedStrikeEffect != null && game().hasView(usedStrikeEffect.id()) && usedStrikeEffect.consumeUse()) {
            reconcile();
        }

        if (actingDeclaredStrike().isPresent() && defendingDeclaredStrike().isPresent()) {
            Optional<UUID> preStrikeHolder = findPlayablePreStrikeUseHolder(null)
                    .or(this::findPlayableRotschreckHolder);
            if (preStrikeHolder.isPresent()) {
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(preStrikeHolder.get());
                setStep(CombatStep.RESOLVE_STRIKES);
            } else {
                resolveStrikes();
            }
        } else {
            setImpulsePlayer(opposingPlayerId(playerId));
        }
        context.leave();
    }

    private Optional<StrikeDefinition> resolveStrikeDefinition(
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

    private void resolveStrikes() {
        set(Attributes.CONSECUTIVE_PASSES, 0);
        setStep(CombatStep.RESOLVE_STRIKES);

        DeclaredStrike acting = actingDeclaredStrike().orElse(DeclaredStrike.none());
        DeclaredStrike defending = defendingDeclaredStrike().orElse(DeclaredStrike.none());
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
                resolveSingleStrike(actingMinionId(), acting, defending);
                net.vekn.vtes.effects.standard.StandardGameActions.applyStrikeArchetypes(
                        game(), defendingMinion(), actingMinion(), StrikeKind.COMBAT_ENDS);
            }
            if (defending.kind() == StrikeKind.COMBAT_ENDS) {
                resolveSingleStrike(defendingMinionId(), defending, acting);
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
            if (actingFirst) {
                resolveSingleStrike(actingMinionId(), acting, defending);
            }
            if (defendingFirst) {
                resolveSingleStrike(defendingMinionId(), defending, acting);
            }
            if (hasUnpreventedDamage()) {
                set(Attributes.RETURN_COMBAT_STEP, CombatStep.RESOLVE_STRIKES);
                set(Attributes.CONSECUTIVE_PASSES, 0);
                setImpulsePlayer(actingPlayerId());
                setStep(CombatStep.DAMAGE_RESOLUTION);
                return;
            }
            if (hasResolvedEndCombatAfterStrike()) {
                cleanupStrikePassState();
                enterEndOfCombat();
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
            enterEndOfCombat();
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

    private void applyAttachedRetainerCombatDamage(UUID ownerMinionId, UUID opposingMinionId) {
        if (!game().hasView(ownerMinionId) || !game().hasView(opposingMinionId)) {
            return;
        }
        View owner = game().getView(ownerMinionId);
        for (View attached : List.copyOf(owner.attachedViews())) {
            if (!attached.isInPlay() || attached.isContested()
                    || CombatModifier.isPermanentSuppressed(game(), attached)
                    || attached.optionalInteger(Attributes.LIFE, 0) <= 0) {
                continue;
            }
            Card card = attached.optionalCard().orElse(null);
            if (card == null) {
                continue;
            }
            String dmgRaw = card.get(Attributes.RETAINER_COMBAT_DAMAGE);
            if (dmgRaw == null || dmgRaw.isBlank()) {
                continue;
            }
            int dmg = Integer.parseInt(dmgRaw);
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

        if (shouldResolveInPhase(acting, false)) {
            resolveSingleStrike(actingMinionId(), acting, defending);
        }
        if (shouldResolveInPhase(defending, false)) {
            resolveSingleStrike(defendingMinionId(), defending, acting);
        }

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
            applyAttachedRetainerCombatDamage(actingMinionId(), defendingMinionId());
            applyAttachedRetainerCombatDamage(defendingMinionId(), actingMinionId());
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

        cleanupStrikePassState();

        if (hasUnpreventedDamage()) {
            set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.DAMAGE_RESOLUTION);
            return;
        }
        if (hasResolvedEndCombatAfterStrike()) {
            enterEndOfCombat();
            return;
        }
        if (!isCombatantReadyAndStaying(actingMinionId()) || !isCombatantReadyAndStaying(defendingMinionId())) {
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

    private void resolveSingleStrike(UUID strikerId, DeclaredStrike declared, DeclaredStrike opposing) {
        View striker = game().getView(strikerId);
        DeclaredStrike effectiveOpposing = (opposing.kind() == StrikeKind.DODGE && hasUndodgeableStrikes(strikerId))
                ? DeclaredStrike.none()
                : opposing;
        switch (declared.kind()) {
            case NONE, DODGE -> {
                // No direct resolution effect
            }
            case HAND_STRIKE -> {
                if (declared.optionalSourceCardId().isPresent() || declared.optionalStrikeDefinitionId().isPresent()) {
                    resolveEffectStrike(strikerId, striker, declared, effectiveOpposing);
                } else {
                    StrikeDefinition.handStrike().resolve(game(), this, striker, null, declared, effectiveOpposing);
                }
            }
            case WEAPON_STRIKE -> {
                UUID weaponId = declared.optionalWeaponCardId().orElse(null);
                if (weaponId != null) {
                    View weaponView = findViewById(weaponId).orElse(null);
                    if (weaponView != null
                            && weaponView.isInPlay()
                            && !weaponView.isContested()
                            && strikerId.equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                        boolean suppressed = isWeaponDamageSuppressedThisRound(strikerId);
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
                        if (suppressed) {
                            set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(snapshot));
                        } else {
                            int weaponBonus = weaponOpt
                                    .map(w -> CombatModifier.weaponStrikeDamageBonus(game(), this, striker, weaponView, w))
                                    .orElse(0);
                            if (weaponBonus != 0) {
                                List<DamagePacket> after = new ArrayList<>(pendingDamagePackets());
                                if (after.size() > snapshot.size()) {
                                    int idx = after.size() - 1;
                                    DamagePacket last = after.get(idx);
                                    if (last.initialAmount() > 0) {
                                        int adjusted = Math.max(0, last.initialAmount() + weaponBonus);
                                        if (adjusted == 0) {
                                            after.remove(idx);
                                        } else {
                                            after.set(idx, new DamagePacket(
                                                    last.packetId(),
                                                    last.targetMinionId(),
                                                    last.sourceKind(),
                                                    last.sourceEntityId(),
                                                    last.sourceCardId(),
                                                    last.damageType(),
                                                    adjusted,
                                                    last.preventedAmount(),
                                                    last.fortitudeUnpreventable(),
                                                    last.unpreventable()));
                                        }
                                        set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                                    }
                                }
                            }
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
                            && strikerId.equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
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
                            after.set(i, new DamagePacket(
                                    pkt.packetId(),
                                    pkt.targetMinionId(),
                                    pkt.sourceKind(),
                                    pkt.sourceEntityId(),
                                    pkt.sourceCardId(),
                                    pkt.damageType(),
                                    adjusted,
                                    pkt.preventedAmount(),
                                    pkt.fortitudeUnpreventable(),
                                    pkt.unpreventable()));
                        }
                        modified = true;
                    }
                }
                if (modified) {
                    set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
                }
            }
        });
        if (effectView != null && game().views().anyMatch(v -> effectView.id().equals(v.id()))
                && effectView.consumeUse()) {
            reconcile();
        }
    }

    private Optional<View> findViewById(UUID entityId) {
        return game().views().filter(v -> entityId.equals(v.id())).findFirst();
    }

    private void cleanupStrikePassState() {
        removeEffectsByDuration(CombatEffectDuration.STRIKE);
        reconcile();
        set(Attributes.ACTING_DODGED, false);
        set(Attributes.DEFENDING_DODGED, false);
        clearDeclaredStrikes();
    }

    private void advanceAfterConsecutivePasses() {
        switch (step()) {
            case BEFORE_RANGE -> {
                enqueueWeatherControlDamage();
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

    private void enqueueWeatherControlDamage() {
        for (CombatEffectView effect : attachedEffects()) {
            String defId = effect.definition().id();
            boolean inf = "102164:inf".equals(defId);
            boolean sup = "102164:sup".equals(defId);
            if (!inf && !sup) {
                continue;
            }
            int amount = sup ? Math.max(1, round()) : 1;
            for (UUID combatantId : List.of(actingMinionId(), defendingMinionId())) {
                if (combatantId == null) {
                    continue;
                }
                addPendingDamagePacket(DamagePacket.builder()
                        .packetId(nextDamageSequence())
                        .targetMinionId(combatantId)
                        .sourceKind(DamageSourceKind.CARD)
                        .sourceEntityId(effect.id())
                        .sourceCardId("102164")
                        .damageType(DamageType.NORMAL)
                        .initialAmount(amount)
                        .unpreventable(true)
                        .build());
                findViewById(combatantId).ifPresent(combatant -> combatant.attachedViews().stream()
                        .filter(att -> att.isInPlay() && !att.isContested()
                                && "Retainer".equals(att.get(Card.TYPE)))
                        .forEach(retainer -> addPendingDamagePacket(DamagePacket.builder()
                                .packetId(nextDamageSequence())
                                .targetMinionId(retainer.id())
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(effect.id())
                                .sourceCardId("102164")
                                .damageType(DamageType.NORMAL)
                                .initialAmount(amount)
                                .unpreventable(true)
                                .build())));
            }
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
        if (optionalBoolean(Attributes.GANG_TACTICS_CLOSE_RANGE, false)
                || optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false)) {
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
        if (spec.bloodCost() > 0) {
            context.require(() -> preventingMinion.optionalInteger(Attributes.BLOOD, 0) >= spec.bloodCost(),
                    "Minion lacks blood required to activate damage prevention grant");
        }
        context.require(() -> isGrantUsageAvailable(spec.usage(), token),
                "Damage prevention grant usage exhausted");
        context.require(() -> spec.matches(packet),
                "Damage prevention spec does not match packet type or source");
        if (packet.fortitudeUnpreventable()) {
            boolean requiresFortitude = resolvePreventionSourceCard(sourceView)
                    .map(card -> card.get(net.vekn.vtes.cards.Disciplines.FORTITUDE) != null)
                    .orElse(false);
            context.require(() -> !requiresFortitude,
                    "Damage cannot be prevented by cards requiring Fortitude");
        }
        context.require(() -> amount <= spec.amount(),
                "Prevention amount exceeds grant capacity of " + spec.amount());

        if (spec.bloodCost() > 0) {
            net.vekn.vtes.effects.standard.StandardGameActions.payBlood(preventingMinion, spec.bloodCost());
        }
        int applied = Math.min(amount, packet.remaining());
        updateDamagePacket(packet.withAdditionalPrevention(applied));
        recordCombatLog("PREVENTION", minionId,
                combatantDisplayName(minionId) + " prevents " + applied + " damage (packet #" + packetId + ")");
        consumeGrant(spec.usage(), token, sourceView);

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
        pendingDamagePackets().stream()
                .filter(p -> p.packetId() == packetId && p.remaining() > 0 && !p.unpreventable())
                .findFirst()
                .ifPresent(packet -> {
                    int applied = Math.min(amount, packet.remaining());
                    updateDamagePacket(packet.withAdditionalPrevention(applied));
                    recordCombatLog("PREVENTION", packet.targetMinionId(),
                            combatantDisplayName(packet.targetMinionId()) + " prevents " + applied
                                    + " damage (packet #" + packetId + ")");
                    if (!hasUnpreventedDamage()) {
                        completeDamageResolution();
                    } else if (applied > 0) {
                        set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                });
    }

    private boolean isEquipmentPreventionSource(View sourceView) {
        return resolvePreventionSourceCard(sourceView)
                .map(card -> "Equipment".equals(card.get(Card.TYPE)))
                .orElse(false);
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
                        return new GrantSource<>(effect, spec);
                    }
                }
            }
        }
        throw context.invalidArgument("Matching damage prevention grant not found").build();
    }

    private boolean isAttachedToMinion(UUID minionId, UUID candidateEntityId) {
        View minion = game().getView(minionId);
        return minion.attachedViews().stream().anyMatch(v -> candidateEntityId.equals(v.id()));
    }

    private void completeDamageResolution() {
        applyPendingDamageAndMending();
        CombatStep returnStep = returnCombatStep().orElse(CombatStep.GAIN_ADDITIONAL_STRIKE);
        getEntity().set(Attributes.RETURN_COMBAT_STEP, null);
        markDirty();
        if (returnStep == CombatStep.RESOLVE_STRIKES) {
            resumeNormalStrikesAfterFirstStrike();
        } else if (returnStep == CombatStep.GAIN_ADDITIONAL_STRIKE && hasResolvedEndCombatAfterStrike()) {
            enterEndOfCombat();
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
        for (Map.Entry<UUID, List<DamagePacket>> entry : byTarget.entrySet()) {
            applyTargetDamage(entry.getKey(), entry.getValue());
        }
        clearPendingDamagePackets();
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            if ("101942:aim".equals(effect.definition().id())) {
                game().removeEntity(effect.id());
            }
        }
        game().queue().push(Events.checkGameState());
    }

    private void applyTargetDamage(UUID targetId, List<DamagePacket> packets) {
        View targetView = findViewById(targetId).orElse(null);
        if (targetView == null) {
            return;
        }
        int normalTotal = 0;
        int aggTotal = 0;
        DamageType targetVitalsBonusType = null;
        UUID strikerId = isCombatant(targetId) ? opposingMinionId(targetId) : null;
        boolean strikerHasTargetVitals = strikerId != null && attachedEffects().stream()
                .anyMatch(e -> "101942:aim".equals(e.definition().id())
                        && strikerId.equals(e.subjectId().orElse(null)));
        boolean dealtHandOrMelee = false;
        boolean dealtHandDamage = false;
        boolean dealtNonEnvironmental = false;
        for (DamagePacket packet : packets) {
            if (packet.damageType() == DamageType.NORMAL) {
                normalTotal += packet.remaining();
            } else {
                aggTotal += packet.remaining();
            }
            if (packet.remaining() > 0 && !packet.sourceKind().isEnvironmental()) {
                dealtNonEnvironmental = true;
            }
            if (packet.remaining() > 0 && strikerId != null && packet.sourceKind() == DamageSourceKind.MINION) {
                if (strikerId.equals(packet.sourceEntityId())) {
                    dealtHandOrMelee = true;
                    if (packet.sourceCardId() == null) {
                        dealtHandDamage = true;
                    }
                } else if (packet.sourceEntityId() != null
                        && findViewById(packet.sourceEntityId())
                        .flatMap(View::optionalCard)
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false)) {
                    dealtHandOrMelee = true;
                }
            }
            if (strikerHasTargetVitals && packet.remaining() > 0
                    && packet.sourceKind() == DamageSourceKind.MINION
                    && strikerId.equals(packet.sourceEntityId())) {
                if (targetVitalsBonusType == null || packet.damageType() == DamageType.AGGRAVATED) {
                    targetVitalsBonusType = packet.damageType();
                }
            }
        }
        if (targetVitalsBonusType != null) {
            if (targetVitalsBonusType == DamageType.AGGRAVATED) {
                aggTotal += 2;
            } else {
                normalTotal += 2;
            }
            set(isActingMinion(targetId)
                    ? Attributes.ACTING_CANNOT_PRESS_ROUND
                    : Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
        }
        int aggConverted = CombatModifier.aggravatedConvertedToNormal(game(), this, targetView, aggTotal);
        if (aggConverted > 0) {
            aggTotal -= aggConverted;
            normalTotal += aggConverted;
        }
        if (isCombatant(targetId)) {
            boolean hasFleshSup = attachedEffects().stream()
                    .anyMatch(e -> "100749:sup".equals(e.definition().id())
                            && (e.subjectId().isEmpty() || targetId.equals(e.subjectId().orElse(null))));
            boolean hasFleshInf = !hasFleshSup && attachedEffects().stream()
                    .anyMatch(e -> "100749:inf".equals(e.definition().id())
                            && (e.subjectId().isEmpty() || targetId.equals(e.subjectId().orElse(null))));
            if (hasFleshSup || hasFleshInf) {
                boolean alreadyDamaged = damageInflictedThisRound(targetId) > 0;
                if (hasFleshSup) {
                    if (alreadyDamaged) {
                        normalTotal = 0;
                        aggTotal = 0;
                    } else if (normalTotal + aggTotal > 1) {
                        if (normalTotal > 0) {
                            normalTotal = 1;
                            aggTotal = 0;
                        } else {
                            aggTotal = 1;
                        }
                    }
                } else {
                    if (alreadyDamaged || aggTotal > 0) {
                        normalTotal = 0;
                    } else if (normalTotal > 1) {
                        normalTotal = 1;
                    }
                }
            }
        }
        int totalDamage = normalTotal + aggTotal;
        if (totalDamage <= 0) {
            return;
        }
        if (dealtHandOrMelee && strikerId != null && isCombatant(targetId)) {
            set(isActingMinion(strikerId)
                    ? Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING
                    : Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, true);
        }
        if (dealtNonEnvironmental && strikerId != null && isCombatant(targetId)) {
            set(Attributes.TRANSFUSION_DAMAGED_OPPONENT, targetId);
            parentAction().ifPresent(act -> {
                if (strikerId.equals(act.actingMinionId())) {
                    act.set(Attributes.TRANSFUSION_DAMAGED_OPPONENT, targetId);
                }
            });
        }

        if (targetView.type() != EntityType.MINION && !isCombatant(targetId)) {
            boolean immuneNonAgg = targetView.optionalBoolean(Attributes.IMMUNE_TO_NON_AGGRAVATED, false)
                    || targetView.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                    .orElse(false);
            int effectiveRetainerDamage = immuneNonAgg ? aggTotal : totalDamage;
            if (effectiveRetainerDamage <= 0) {
                return;
            }
            boolean hostTakesLoss = targetView.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.HOST_TAKES_RETAINER_LOSS)))
                    .orElse(false);
            if (hostTakesLoss && targetView.attachedTo().isPresent()) {
                View host = targetView.attachedTo().get();
                if (host.isInPlay()) {
                    applyIlombaRedirectedLoss(game(), host, effectiveRetainerDamage);
                    return;
                }
            }
            int currentLife = targetView.optionalInteger(Attributes.LIFE, 0);
            int nextLife = Math.max(0, currentLife - effectiveRetainerDamage);
            targetView.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                targetView.burn(Region.ASH_HEAP);
            }
            return;
        }

        Optional<Card> optCard = targetView.optionalCard();
        boolean isImbued = optCard.map(Card::isImbued).orElse(false);
        boolean isMortalAllyTrick = targetView.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
        boolean isAlly = targetView.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                || optCard.map(card -> "Ally".equals(card.get(Card.TYPE))).orElse(false);
        if (isMortalAllyTrick) {
            int currentBlood = targetView.optionalInteger(Attributes.BLOOD, 0);
            int nextBlood = Math.max(0, currentBlood - totalDamage);
            targetView.set(Attributes.BLOOD, nextBlood);
            if (isCombatant(targetId)) {
                recordDamageInflicted(targetId, totalDamage, dealtHandDamage);
            }
            if (nextBlood <= 0) {
                recordPendingRegionChangeIfNotBurned(targetId, Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE);
            }
            return;
        }
        if (isImbued || isAlly) {
            int currentLife = targetView.optionalInteger(Attributes.LIFE, 0);
            int nextLife = Math.max(0, currentLife - totalDamage);
            targetView.set(Attributes.LIFE, nextLife);
            if (isCombatant(targetId)) {
                recordDamageInflicted(targetId, totalDamage, dealtHandDamage);
            }
            if (nextLife <= 0) {
                Region targetRegion = isImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                recordPendingRegionChangeIfNotBurned(targetId, targetRegion, RegionChangeCause.ZERO_LIFE);
            }
            return;
        }

        applyVampireDamageAndMending(targetView, normalTotal, aggTotal, dealtHandDamage);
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
        if (targetId == null || amount <= 0 || !game().hasView(targetId)) {
            return;
        }
        View targetView = game().getView(targetId);
        if (targetView.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            return;
        }
        Optional<Card> optCard = targetView.optionalCard();
        boolean isImbued = optCard.map(Card::isImbued).orElse(false);
        boolean isMortalAllyTrick = targetView.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
        boolean isAlly = targetView.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                || optCard.map(card -> "Ally".equals(card.get(Card.TYPE))).orElse(false);
        if (isMortalAllyTrick) {
            int currentBlood = targetView.optionalInteger(Attributes.BLOOD, 0);
            int nextBlood = Math.max(0, currentBlood - amount);
            targetView.set(Attributes.BLOOD, nextBlood);
            if (nextBlood <= 0) {
                recordPendingRegionChangeIfNotBurned(targetId, Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE);
            }
            return;
        }
        if (isImbued || isAlly) {
            int currentLife = targetView.optionalInteger(Attributes.LIFE, 0);
            int nextLife = Math.max(0, currentLife - amount);
            targetView.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                Region targetRegion = isImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                recordPendingRegionChangeIfNotBurned(targetId, targetRegion, RegionChangeCause.ZERO_LIFE);
            }
            return;
        }
        applyVampireDamageAndMending(targetView, amount, 0);
    }

    private boolean hasEffectFirstStrike(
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
                return true;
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
        return attachedEffects().stream()
                .anyMatch(e -> e.definition().endCombatAfterStrike() && e.usesRemaining() == 0);
    }

    private void applyVampireDamageAndMending(View vampireView, int normalTotal, int aggTotal) {
        applyVampireDamageAndMending(vampireView, normalTotal, aggTotal, false);
    }

    private void applyVampireDamageAndMending(
            View vampireView, int normalTotal, int aggTotal, boolean handDamage) {
        UUID vampireId = vampireView.id();
        boolean treatAggAsNormal = false;
        boolean mendingForbidden = false;
        int costPerPoint = 1;
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || vampireId.equals(subject)) && effect.hasRemainingUses()) {
                CombatEffectDefinition def = effect.definition();
                if (def.treatAggravatedAsNormal()) {
                    treatAggAsNormal = true;
                }
                if (def.isMendingForbidden()) {
                    mendingForbidden = true;
                }
                costPerPoint = Math.max(costPerPoint, def.mendingBloodCostPerPoint());
            }
        }

        int effectiveNormal = treatAggAsNormal ? normalTotal + aggTotal : normalTotal;
        int effectiveAgg = treatAggAsNormal ? 0 : aggTotal;
        int blood = vampireView.optionalInteger(Attributes.BLOOD, 0);
        int bloodBurned = 0;

        // Step A: Mend normal damage first (mandatory when permitted)
        if (effectiveNormal > 0) {
            if (mendingForbidden) {
                if (!hasUndeadPersistence(vampireId)) {
                    recordPendingRegionChangeIfNotBurned(vampireId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
                }
            } else {
                int mendable = Math.min(blood / costPerPoint, effectiveNormal);
                int spent = mendable * costPerPoint;
                blood -= spent;
                bloodBurned += spent;
                if (effectiveNormal > mendable && !hasUndeadPersistence(vampireId)) {
                    recordPendingRegionChangeIfNotBurned(
                            vampireId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
                }
            }
        }

        // Step B: Resolve aggravated damage second (1st point marks torpor with 0
        // blood; additional points burn 1 or destroy at 0 blood)
        for (int i = 0; i < effectiveAgg; i++) {
            PendingRegionChange existing = pendingRegionChange(vampireId).orElse(null);
            if (existing != null && existing.targetRegion() == Region.ASH_HEAP) {
                break;
            }
            boolean alreadyWounded = existing != null || hasUndeadPersistence(vampireId);
            if (!alreadyWounded) {
                recordPendingRegionChange(
                        new PendingRegionChange(vampireId, Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
            } else if (blood > 0) {
                blood--;
                bloodBurned++;
            } else {
                recordPendingRegionChange(
                        new PendingRegionChange(vampireId, Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
                break;
            }
        }

        // Step C: Persist blood and round damage accounting
        vampireView.set(Attributes.BLOOD, blood);
        if (isCombatant(vampireId)) {
            recordBloodLostToDamage(vampireId, bloodBurned);
            recordDamageInflicted(vampireId, effectiveNormal + effectiveAgg, handDamage);
        }
    }

    private static void applyIlombaRedirectedLoss(Game game, View host, int amount) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(host, "host is null");
        if (amount <= 0) {
            return;
        }
        boolean isVamp = net.vekn.vtes.cards.CardRequirements.isVampire().test(game, host);
        String attr = isVamp ? Attributes.BLOOD : Attributes.LIFE;
        int cur = host.optionalInteger(attr, 0);
        if (cur >= amount) {
            host.set(attr, cur - amount);
        } else {
            host.set(attr, 0);
            host.burn(Region.ASH_HEAP);
        }
    }

    private void recordPendingRegionChangeIfNotBurned(UUID minionId, Region targetRegion, RegionChangeCause cause) {
        PendingRegionChange existing = pendingRegionChange(minionId).orElse(null);
        if (existing != null && existing.targetRegion() == Region.ASH_HEAP) {
            return;
        }
        recordPendingRegionChange(new PendingRegionChange(minionId, targetRegion, cause));
    }

    private void advanceFromGainAdditionalStrike() {
        int actingAdd = additionalStrikes(actingMinionId());
        int defendingAdd = additionalStrikes(defendingMinionId());
        if (actingAdd > 0 || defendingAdd > 0) {
            for (CombatEffectView effect : List.copyOf(attachedEffects())) {
                if ("101942:aim".equals(effect.definition().id())) {
                    game().removeEntity(effect.id());
                }
            }
            clearDeclaredStrikes();
            set(Attributes.STRIKE_PASS, strikePass() + 1);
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
        boolean cardPlayed = optionalBoolean(Attributes.CARD_PLAYED_THIS_ROUND, false);
        int dryRounds = cardPlayed ? 0 : optionalInteger(Attributes.ROUNDS_WITHOUT_CARD_PLAYED, 0) + 1;
        set(Attributes.ROUNDS_WITHOUT_CARD_PLAYED, dryRounds);
        set(Attributes.CARD_PLAYED_THIS_ROUND, false);
        boolean stalemate = hasAnyUndeadPersistence() && dryRounds >= 3;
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
            boolean forceLong = optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false);
            setRange(forceLong ? CombatRange.LONG : CombatRange.CLOSE);
            clearRoundTrackers();
            if (forceLong) {
                set(Attributes.RANGE_SET_THIS_ROUND, true);
            }
            reapplyCombatDurationRoundGrants();
            set(Attributes.CONSECUTIVE_PASSES, 0);
            setImpulsePlayer(actingPlayerId());
            setStep(CombatStep.BEFORE_RANGE);
        } else {
            enterEndOfCombat();
        }
    }

    private void finishCombat() {
        parentAction().ifPresent(a -> a.set(
                Attributes.ACTION_COMBAT_ROUNDS,
                a.optionalInteger(Attributes.ACTION_COMBAT_ROUNDS, 0) + round()));
        for (CombatEffectView effect : List.copyOf(attachedEffects())) {
            effect.definition().onCombatEnd(game(), this, effect);
        }
        optionalId(Attributes.SWORD_ARCHANGEL_STRUCK_BY).ifPresent(bearerId -> {
            if (!isCombatantReadyAndStaying(bearerId)) {
                return;
            }
            UUID oppId = opposingMinionId(bearerId);
            View opp = game().getView(oppId);
            boolean oppBurnedVampire = net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), opp)
                    && (pendingRegionChange(oppId).map(c -> c.targetRegion() == Region.ASH_HEAP).orElse(false)
                    || opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP);
            if (!oppBurnedVampire) {
                return;
            }
            View bearer = game().getView(bearerId);
            bearer.attachedViews().stream()
                    .filter(v -> v.isInPlay()
                            && "102261".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && !v.isUsedInRound("unlock"))
                    .findFirst()
                    .ifPresent(sword -> {
                        bearer.set(Attributes.LOCKED, false);
                        sword.markUsedInRound("unlock");
                    });
        });
        optionalId(Attributes.YAWP_COURT_DEFENDER).ifPresent(defenderId -> {
            if (isCombatantReadyAndStaying(actingMinionId()) && game().hasView(defenderId)) {
                View defender = game().getView(defenderId);
                if (defender.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                    applyVampireDamageAndMending(defender, 2, 0);
                }
            }
        });
        set(Attributes.CONSECUTIVE_PASSES, 0);
        clearImpulsePlayer();
        optionalId(Attributes.ROTSCHRECK_PENDING_TARGET).ifPresent(targetId -> {
            set(Attributes.ROTSCHRECK_PENDING_TARGET, (UUID) null);
            if (game().hasView(targetId)) {
                View target = game().getView(targetId);
                target.set(Attributes.LOCKED, true);
                game().queue().push(Events.changeMinionRegion(
                        targetId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
            }
        });
        optionalId(Attributes.OUBLIETTE_PENDING_TARGET).ifPresent(targetId -> {
            set(Attributes.OUBLIETTE_PENDING_TARGET, (UUID) null);
            if (game().hasView(targetId)) {
                View target = game().getView(targetId);
                if (target.isInPlay()) {
                    if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), target)) {
                        int blood = target.optionalInteger(Attributes.BLOOD, 0);
                        if (blood > 0) {
                            target.set(Attributes.BLOOD, blood - 1);
                        }
                    } else if (net.vekn.vtes.cards.CardRequirements.isAlly().test(game(), target)) {
                        int life = target.optionalInteger(Attributes.LIFE, 0);
                        if (life > 0) {
                            int remaining = life - 1;
                            target.set(Attributes.LIFE, remaining);
                            if (remaining <= 0) {
                                net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), target);
                            }
                        }
                    }
                }
            }
        });
        for (UUID combatantId : List.of(actingMinionId(), defendingMinionId())) {
            if (game().hasView(combatantId)) {
                View combatant = game().getView(combatantId);
                for (View attached : List.copyOf(combatant.attachedViews())) {
                    if (attached.isInPlay()
                            && "101235".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                        net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), attached);
                    }
                }
            }
        }
        for (PendingRegionChange change : pendingRegionChanges().values()) {
            game().queue().push(Events.changeMinionRegion(
                    change.minionId(), change.targetRegion(), change.cause()));
        }
        for (UUID combatantId : List.of(actingMinionId(), defendingMinionId())) {
            if (hasUndeadPersistence(combatantId)
                    && pendingRegionChange(combatantId).isEmpty()
                    && game().hasView(combatantId)
                    && game().getView(combatantId).optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                game().queue().push(Events.changeMinionRegion(
                        combatantId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
        for (PlayerView player : game().view().players()) {
            if (!player.isOusted()
                    && player.releaseDelayedCombatReplacements() > 0
                    && player.hand().size() < player.effectiveHandSize()) {
                game().queue().push(Events.drawToHandsize(player.id()));
            }
        }
        game().queue().push(Events.checkGameState());
        game().queue().push(Events.resumeActionAfterCombat(id(), parentActionId().orElse(null)));
    }

    private boolean hasAttachedInPlayCard(UUID minionId, String cardId) {
        if (minionId == null || cardId == null || !game().hasView(minionId)) {
            return false;
        }
        return game().getView(minionId).attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game(), v)
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private boolean hasInnateGunFirstStrike(View striker, View weaponView, WeaponDefinition weaponDef) {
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
        return minion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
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
        boolean forceLong = optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false);
        setRange(forceLong ? CombatRange.LONG : CombatRange.CLOSE);
        clearRoundTrackers();
        if (forceLong) {
            set(Attributes.RANGE_SET_THIS_ROUND, true);
        }
        reapplyCombatDurationRoundGrants();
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
                    View petaniqua = game().hasView(subjectId) ? game().getView(subjectId) : null;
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
                if (def.limitedAdditionalStrike()) {
                    if (canGainLimitedAdditionalStrike(subjectId)) {
                        addLimitedAdditionalStrikes(subjectId, Math.max(1, def.additionalStrikes()));
                    }
                } else if (def.additionalStrikes() > 0 && canGainAdditionalStrike(subjectId)) {
                    addAdditionalStrikes(subjectId, def.additionalStrikes());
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
                && net.vekn.vtes.cards.CardRequirements.hasClan("Brujah").test(game(), minion)) {
            game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isContested()
                            && "100260".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .forEach(debate -> grants.add(new GrantSource<>(debate, BRUJAH_DEBATE_MANEUVER)));
        }
        return grants;
    }

    private List<GrantSource<PressGrant>> activePressGrants(UUID minionId) {
        return collectActiveGrants(
                minionId,
                CombatEffectDefinition::pressGrants,
                WeaponDefinition::pressGrants);
    }

    private <G> List<GrantSource<G>> collectActiveGrants(
            UUID minionId,
            Function<CombatEffectDefinition, List<G>> effectExtractor,
            Function<WeaponDefinition, List<G>> weaponExtractor) {
        List<GrantSource<G>> grants = new ArrayList<>();
        for (CombatEffectView effect : attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || minionId.equals(subject)) && effect.hasRemainingUses()) {
                for (G grant : effectExtractor.apply(effect.definition())) {
                    grants.add(new GrantSource<>(effect, grant));
                }
            }
        }
        if (!isWeaponForbidden(minionId)) {
            View minion = game().getView(minionId);
            for (View attached : minion.attachedViews()) {
                if (attached.isInPlay() && !attached.isContested()) {
                    attached.optionalCard()
                            .flatMap(Card::weaponDefinition)
                            .ifPresent(weapon -> {
                                for (G grant : weaponExtractor.apply(weapon)) {
                                    grants.add(new GrantSource<>(attached, grant));
                                }
                            });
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
        if (minionId == null) {
            return false;
        }
        if (game().hasView(minionId)) {
            View minion = game().getView(minionId);
            if ("102326".equals(minion.optionalString(Attributes.CARD_ID).orElse(null))
                    || minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                return true;
            }
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().equipmentForbidden());
    }

    /**
     * Returns {@code true} if {@code minionId} is forbidden from using weapons (strikes,
     * maneuvers, presses, or combat abilities) during this combat — either because all
     * equipment is forbidden or because the opposing combatant has an active
     * {@link CombatEffectDefinition#opponentWeaponsForbidden()} effect (e.g., {@code Count Germaine}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when weapon usage is forbidden
     */
    public boolean isWeaponForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (isEquipmentForbidden(minionId)) {
            return true;
        }
        boolean selfForbidden = attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().selfWeaponsForbidden());
        if (selfForbidden) {
            return true;
        }
        UUID oppId = isCombatant(minionId) ? opposingMinionId(minionId) : null;
        if (oppId == null) {
            return false;
        }
        return attachedEffects().stream()
                .filter(e -> oppId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().opponentWeaponsForbidden());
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
     * Returns {@code true} if an active combat effect (e.g. {@code Terror Frenzy [ani]})
     * forbids {@code minionId} from maneuvering to {@link CombatRange#CLOSE}.
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when maneuvering to close range is forbidden
     */
    public boolean isManeuverToCloseForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (game().hasView(minionId) && isCombatant(minionId)) {
            View minion = game().getView(minionId);
            UUID oppId = opposingMinionId(minionId);
            View opp = oppId != null && game().hasView(oppId) ? game().getView(oppId) : null;
            if (CombatModifier.isManeuverToCloseForbidden(game(), this, minion, opp)) {
                return true;
            }
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> "101960:inf".equals(e.definition().id())
                        || e.definition().maneuverToCloseForbidden());
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from maneuvering to
     * {@link CombatRange#LONG} (e.g. {@code Drawing Out the Beast}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when maneuvering to long range is forbidden
     */
    public boolean isManeuverToLongForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (game().hasView(minionId)) {
            View minion = game().getView(minionId);
            if (minion.booleanValue(Attributes.CANNOT_MANEUVER_TO_LONG, false).value()
                    || (!minion.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game(), minion)
                    && minion.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_MANEUVER_TO_LONG)))
                    .orElse(false))) {
                return true;
            }
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().maneuverToLongForbidden());
    }

    /**
     * Returns {@code true} if an active combat effect forbids {@code minionId} from pressing to end
     * combat (e.g. {@code Frenzy} or {@code Drawing Out the Beast}).
     *
     * @param minionId combatant minion UUID, may be null
     * @return {@code true} when pressing to end combat is forbidden
     */
    public boolean isPressToEndForbidden(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (game().hasView(minionId)) {
            View minion = game().getView(minionId);
            if (minion.booleanValue(Attributes.CANNOT_PRESS_TO_END, false).value()
                    || (!minion.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game(), minion)
                    && minion.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_PRESS_TO_END)))
                    .orElse(false))) {
                return true;
            }
        }
        return attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().pressToEndForbidden());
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
        if (strikerId == null || !isCombatant(strikerId)) {
            return false;
        }
        DeclaredStrike strike = declaredStrike(strikerId).orElse(null);
        if (strike == null) {
            return false;
        }
        CombatRange currentRange = range();
        boolean allVampAgg = optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false);
        UUID opponentId = opposingMinionId(strikerId);
        View strikerView = game().hasView(strikerId) ? game().getView(strikerId) : null;
        View opponentView = opponentId != null && game().hasView(opponentId) ? game().getView(opponentId) : null;
        boolean clanAgg = false;
        if (strikerView != null && opponentView != null
                && !strikerView.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game(), strikerView)) {
            String aggClans = strikerView.get(Attributes.AGGRAVATED_DAMAGE_AGAINST_CLAN);
            if (aggClans != null && !aggClans.isBlank()) {
                for (String token : aggClans.split(",")) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()
                            && net.vekn.vtes.cards.CardRequirements.hasClan(trimmed).test(game(), opponentView)) {
                        clanAgg = true;
                        break;
                    }
                }
            }
        }
        return switch (strike.kind()) {
            case HAND_STRIKE -> currentRange == CombatRange.CLOSE
                    && (handStrikeDamageType(strikerId) == DamageType.AGGRAVATED || allVampAgg || clanAgg);
            case WEAPON_STRIKE -> {
                UUID weaponId = strike.weaponCardId();
                if (weaponId == null || !game().hasView(weaponId)) {
                    yield false;
                }
                Optional<StrikeDefinition> strikeDef = game().getView(weaponId)
                        .optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(WeaponDefinition::strike);
                yield strikeDef.isPresent()
                        && strikeDef.get().usableAt(currentRange)
                        && (strikeDef.get().damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                        || ((allVampAgg || clanAgg)
                        && (strikeDef.get().fixedDamage().orElse(0) > 0
                        || strikeDef.get().bonusDamage().isPresent())));
            }
            case SPECIAL -> {
                Optional<StrikeDefinition> strikeDef = resolveStrikeDefinition(
                        strikerId,
                        strike.sourceCardId(),
                        strike.strikeDefinitionId());
                yield strikeDef.isPresent()
                        && strikeDef.get().usableAt(currentRange)
                        && (strikeDef.get().damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                        || ((allVampAgg || clanAgg)
                        && (strikeDef.get().fixedDamage().orElse(0) > 0
                        || strikeDef.get().bonusDamage().isPresent())));
            }
            default -> false;
        };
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
        if (targetMinionId == null || !isCombatant(targetMinionId) || isFrenzyBlocked(targetMinionId)) {
            return false;
        }
        if (step() != CombatStep.CHOOSE_STRIKES && step() != CombatStep.RESOLVE_STRIKES) {
            return false;
        }
        if (!game().hasView(targetMinionId)) {
            return false;
        }
        View target = game().getView(targetMinionId);
        if (!net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), target)) {
            return false;
        }
        UUID opponentId = opposingMinionId(targetMinionId);
        return opponentId != null && isStrikeAttemptingAggravatedDamage(opponentId);
    }

    private Optional<UUID> findPlayablePreStrikeUseHolder(UUID excludedPlayerId) {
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

    private Optional<UUID> findPlayableRotschreckHolder() {
        boolean actingEligible = isRotschreckTargetEligible(actingMinionId());
        boolean defendingEligible = isRotschreckTargetEligible(defendingMinionId());
        if (!actingEligible && !defendingEligible) {
            return Optional.empty();
        }
        UUID activePlayerId = game().view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        for (PlayerView player : game().view().players()) {
            if (player.isOusted()
                    || player.id().equals(activePlayerId)
                    || player.masterActions() <= 0) {
                continue;
            }
            boolean hasRotschreck = player.hand().stream()
                    .anyMatch(card -> "101654".equals(card.optionalString(Attributes.CARD_ID).orElse(null)));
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

    private static String usageToken(UUID minionId, UUID sourceId, String grantId) {
        return minionId + ":" + sourceId + ":" + grantId;
    }

    private boolean isGrantUsageAvailable(CombatGrantUsage usage, String token) {
        return switch (usage) {
            case SINGLE_USE, ONCE_PER_COMBAT -> !hasCombatUsedAction(token);
            case ONCE_PER_ROUND -> !hasRoundUsedAction(token);
            case UNLIMITED -> true;
        };
    }

    private void consumeGrant(CombatGrantUsage usage, String token, View sourceView) {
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
     * Appends a chronological combat log entry to {@link Attributes#COMBAT_LOG}.
     *
     * @param kind          entry kind (e.g. {@code STRIKE}, {@code DAMAGE},
     *                      {@code RANGE_CHANGE})
     * @param actorMinionId optional minion UUID associated with the event
     * @param message       human-readable summary
     */
    public void recordCombatLog(String kind, UUID actorMinionId, String message) {
        if (kind == null || kind.isBlank() || message == null || message.isBlank()) {
            return;
        }
        String sanitizedKind = kind.trim().replace("|", "/").replace("\n", " ");
        String sanitizedMsg = message.trim().replace("|", "/").replace("\n", " ");
        String actorStr = actorMinionId != null ? actorMinionId.toString() : "";
        String row = round() + "|" + step().name() + "|" + sanitizedKind + "|" + actorStr + "|" + sanitizedMsg;
        String existing = optionalString(Attributes.COMBAT_LOG).orElse("");
        set(Attributes.COMBAT_LOG, existing.isBlank() ? row : existing + "\n" + row);
        recordCombatActionLogChild(sanitizedKind, actorMinionId, sanitizedMsg);
    }

    private void recordCombatActionLogChild(String kind, UUID actorMinionId, String message) {
        if (game().views().noneMatch(GameView.class::isInstance)) {
            return;
        }
        UUID parentLogId = resolveCombatParentLogId();
        if (parentLogId == null) {
            return;
        }
        UUID playerId = actorMinionId != null
                ? game().views()
                .filter(v -> actorMinionId.equals(v.id()))
                .findFirst()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .filter(ctrlId -> game().views().anyMatch(v -> ctrlId.equals(v.id()) && v instanceof PlayerView))
                .orElse(actingPlayerId())
                : actingPlayerId();
        if (playerId == null) {
            return;
        }
        String label = switch (kind.toUpperCase(Locale.ROOT)) {
            case "STRIKE" -> "Strike";
            case "DAMAGE" -> "Combat damage";
            case "RANGE_CHANGE" -> "Range";
            case "PREVENTION" -> "Damage prevented";
            case "PRESS" -> "Press";
            case "ROUND" -> "Combat round";
            case "COMBAT_END" -> "Combat ended";
            default -> "Combat: " + kind.toLowerCase(Locale.ROOT).replace('_', ' ');
        };
        game().view().recordChildActionLog(
                parentLogId,
                playerId,
                actorMinionId,
                GameActionType.COMBAT,
                "combat_" + kind.toLowerCase(Locale.ROOT),
                label,
                null,
                message);
    }

    /**
     * Resolves (or lazily creates for standalone combats outside an action/master)
     * the parent {@link ActionLogView} UUID under which combat events and combat cards nest.
     *
     * @return parent {@link ActionLogView} UUID, or {@code null} if no player context exists
     */
    public UUID resolveCombatParentLogId() {
        Optional<UUID> existing = optionalId(Attributes.ACTION_LOG_ID);
        if (existing.isPresent()) {
            return existing.get();
        }
        GameView gv = game().view();
        Optional<UUID> activeParent = gv.optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .or(() -> gv.optionalId(Attributes.CURRENT_MASTER_LOG_ID));
        if (activeParent.isPresent()) {
            set(Attributes.ACTION_LOG_ID, activeParent.get());
            return activeParent.get();
        }
        UUID actorPlayer = actingPlayerId();
        if (actorPlayer == null) {
            return null;
        }
        String actingName = actingMinion().optionalCard().map(Card::name).orElse("Acting minion");
        String defendingName = defendingMinion().optionalCard().map(Card::name).orElse("Defending minion");
        UUID rootId = gv.recordChildActionLog(
                null,
                actorPlayer,
                actingMinionId(),
                GameActionType.COMBAT,
                "combat",
                "Combat",
                null,
                actingName + " vs " + defendingName);
        if (rootId != null) {
            set(Attributes.ACTION_LOG_ID, rootId);
        }
        return rootId;
    }

    /**
     * Returns the chronological list of combat log entries recorded during this
     * combat.
     *
     * @return unmodifiable list of {@link ClientCombatLogEntry} records
     */
    public List<ClientCombatLogEntry> combatLog() {
        String raw = optionalString(Attributes.COMBAT_LOG).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<ClientCombatLogEntry> entries = new ArrayList<>();
        for (String line : raw.split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", 5);
            if (parts.length < 5) {
                continue;
            }
            int parsedRound;
            try {
                parsedRound = Math.max(1, Integer.parseInt(parts[0].trim()));
            } catch (NumberFormatException e) {
                parsedRound = 1;
            }
            CombatStep parsedStep;
            try {
                parsedStep = CombatStep.valueOf(parts[1].trim());
            } catch (IllegalArgumentException e) {
                parsedStep = step();
            }
            String kind = parts[2].trim();
            UUID actorId = parts[3].trim().isEmpty() ? null : Conversions.toId(parts[3].trim());
            String msg = parts[4];
            if (!kind.isEmpty() && !msg.isEmpty()) {
                entries.add(new ClientCombatLogEntry(parsedRound, parsedStep, kind, actorId, msg));
            }
        }
        return Collections.unmodifiableList(entries);
    }

    private String combatantDisplayName(UUID minionId) {
        if (minionId == null) {
            return "Minion";
        }
        return findViewById(minionId)
                .flatMap(View::optionalCard)
                .map(Card::name)
                .orElseGet(() -> minionId.toString().substring(0, 8));
    }

    private String formatStrikeSummary(DeclaredStrike declared) {
        if (declared == null) {
            return "";
        }
        String label = null;
        if (declared.weaponCardId() != null) {
            label = combatantDisplayName(declared.weaponCardId());
        } else if (declared.sourceCardId() != null) {
            label = combatantDisplayName(declared.sourceCardId());
        }
        String base = label != null ? label + " (" + declared.kind().name() + ")" : declared.kind().name();
        return declared.firstStrike() ? base + " [First Strike]" : base;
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
            boolean actingHasNarSheptha = hasInPlayAttachedCard(game, resolvedActingMinion, "101264");
            boolean defendingHasNarSheptha = hasInPlayAttachedCard(game, resolvedDefendingMinion, "101264");
            if (actingHasNarSheptha && !defendingHasNarSheptha) {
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
            // Capture any active Contract card between the combatants (e.g. Priority Contract 101487)
            // so Provision of the Silsila (101503) still resolves even if the contract burns mid-combat.
            captureContractMetadata(game, actingMinionId, defendingMinionId, entityBuilder);
            captureContractMetadata(game, defendingMinionId, actingMinionId, entityBuilder);

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);
            CombatView view = game.getView(combatId, CombatView.class);
            if (actingHasNarSheptha) {
                grantCombatHandSizeBonus(game, game.getView(actingMinionId).controllerId(), 2);
            }
            if (defendingHasNarSheptha) {
                grantCombatHandSizeBonus(game, game.getView(defendingMinionId).controllerId(), 2);
            }
            for (UUID cid : List.of(actingMinionId, defendingMinionId)) {
                View m = game.getView(cid);
                if (!m.isContested()) {
                    int handBonus = m.integerValue(Attributes.COMBAT_HAND_SIZE_BONUS, 0).value();
                    if (handBonus > 0) {
                        grantCombatHandSizeBonus(game, m.controllerId(), handBonus);
                    }
                }
            }
            context.leave();
            return view;
        }

        private static boolean hasInPlayAttachedCard(Game game, UUID minionId, String cardId) {
            if (minionId == null || !game.hasView(minionId)) {
                return false;
            }
            return game.getView(minionId).attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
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
                if (!att.isInPlay() || att.isContested()) {
                    continue;
                }
                UUID hunterId = att.optionalId(Attributes.PRIORITY_CONTRACT_HUNTER)
                        .or(() -> {
                            String cid = att.optionalString(Attributes.CARD_ID).orElse(null);
                            if ("100420".equals(cid) || "100546".equals(cid) || "100880".equals(cid)) {
                                return att.optionalId(Attributes.OPTION);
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
