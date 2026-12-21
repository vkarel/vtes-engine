package net.vekn.vtes.triggers;

import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.enums.*;

import java.util.*;

/**
 * Immutable context payload passed when a trigger point fires and when matched triggers execute.
 *
 * @param type      trigger firing type, must not be null
 * @param phase     turn phase associated with the trigger point, if applicable
 * @param subjectId entity UUID associated with the firing event (e.g. active Methuselah), nullable
 * @param metadata  immutable contextual string metadata
 */
public record TriggerContext(
        TriggerType type,
        Phase phase,
        UUID subjectId,
        Map<String, String> metadata) {

    /**
     * Metadata key storing the source {@link Region} name before a region transition.
     */
    public static final String META_FROM_REGION = "fromRegion";
    /**
     * Metadata key storing the destination {@link Region} name of a region transition.
     */
    public static final String META_TO_REGION = "toRegion";
    /**
     * Metadata key storing the previous controller player UUID before a minion or card moved.
     */
    public static final String META_PREVIOUS_CONTROLLER = "previousControllerId";
    /**
     * Metadata key recording whether the burned card was a vampire before leaving play.
     */
    public static final String META_WAS_VAMPIRE = "wasVampire";
    /**
     * Metadata key recording whether the burned card was a minion before leaving play.
     */
    public static final String META_WAS_MINION = "wasMinion";
    /**
     * Metadata key recording whether the burned card was contested before leaving play.
     */
    public static final String META_WAS_CONTESTED = "wasContested";
    /**
     * Metadata key storing the opposing combatant UUID when burned during combat.
     */
    public static final String META_COMBAT_OPPONENT_ID = "combatOpponentId";
    /**
     * Metadata key storing the responsible minion UUID (combat opponent or acting minion).
     */
    public static final String META_BURNER_ID = "burnerId";
    /**
     * Metadata key recording whether the burned minion had a {@code Contract} card attached.
     */
    public static final String META_HAD_CONTRACT = "hadContract";
    /**
     * Metadata key storing the uncontested title vote count of a burned titled vampire.
     */
    public static final String META_TITLE_VOTES = "titleVotes";
    /**
     * Metadata key storing the Methuselah UUID whose hand received a drawn card.
     */
    public static final String META_DRAWING_PLAYER = "drawingPlayerId";
    /**
     * Metadata key storing the {@link DrawCause} name of a draw or replacement.
     */
    public static final String META_DRAW_CAUSE = "drawCause";
    /**
     * Metadata key recording whether a drawn card came from the drawing player's own library.
     */
    public static final String META_FROM_OWN_LIBRARY = "fromOwnLibrary";
    /**
     * Metadata key storing the minion UUID that played the card being replaced, if any.
     */
    public static final String META_PLAYING_MINION_ID = "playingMinionId";
    /**
     * Metadata key storing the KRCG card definition ID of the card being replaced, if any.
     */
    public static final String META_SOURCE_CARD_DEF_ID = "sourceCardDefId";
    /**
     * Metadata key storing the acting/controlling Methuselah UUID for a played or discarded card.
     */
    public static final String META_ACTING_PLAYER = "actingPlayerId";
    /**
     * Metadata key storing the optional {@code TARGET_MINION} UUID targeted by a played card.
     */
    public static final String META_TARGET_MINION_ID = "targetMinionId";
    /**
     * Metadata key storing the {@code GameActionDefinition} identifier of a played card action.
     */
    public static final String META_ACTION_ID = "actionId";
    /**
     * Metadata key storing the {@link GameActionType} name of a played card action.
     */
    public static final String META_GAME_ACTION_TYPE = "gameActionType";
    /**
     * Metadata key storing the diablerist minion UUID for diablerie / Blood Hunt triggers.
     */
    public static final String META_DIABLERIST_ID = "diableristId";
    /**
     * Metadata key storing the diablerized victim vampire UUID for diablerie / Blood Hunt triggers.
     */
    public static final String META_VICTIM_ID = "victimId";
    /**
     * Metadata key storing the evaluated capacity of a diablerized victim vampire.
     */
    public static final String META_VICTIM_CAPACITY = "victimCapacity";
    /**
     * Metadata key storing the acting combatant UUID for a {@link TriggerType#COMBAT_END} trigger.
     */
    public static final String META_ACTING_MINION_ID = "actingMinionId";
    /**
     * Metadata key storing the defending combatant UUID for a {@link TriggerType#COMBAT_END} trigger.
     */
    public static final String META_DEFENDING_MINION_ID = "defendingMinionId";
    /**
     * Metadata key recording whether {@code Mariel, Lady Thunder} ended the combat.
     */
    public static final String META_MARIEL_POST_COMBAT_DAMAGE = "marielPostCombatDamage";
    /**
     * Metadata key recording whether {@code Amaranth} resolved during the combat.
     */
    public static final String META_AMARANTH_RESOLVED = "amaranthResolved";
    /**
     * Metadata key storing {@code Arianne, The Conqueror}'s post-combat damage target UUID, if any.
     */
    public static final String META_ARIANNE_POST_COMBAT_TARGET = "ariannePostCombatTarget";
    /**
     * Metadata key storing the active {@code CombatView} UUID for combat-damage triggers.
     */
    public static final String META_COMBAT_ID = "combatId";
    /**
     * Metadata key storing the inflicting combatant UUID for combat-damage triggers.
     */
    public static final String META_INFLICTOR_ID = "inflictorId";
    /**
     * Metadata key storing the unprevented damage points recorded against the target combatant.
     */
    public static final String META_DAMAGE_AMOUNT = "damageAmount";
    /**
     * Metadata key recording whether the inflicted combat damage included hand-strike damage.
     */
    public static final String META_HAND_DAMAGE = "handDamage";
    /**
     * Metadata key storing the {@link ReferendumOutcome} name for referendum triggers.
     */
    public static final String META_REFERENDUM_OUTCOME = "referendumOutcome";
    /**
     * Metadata key recording whether a referendum's votes were actually tallied (not auto-passed or forced-failed).
     */
    public static final String META_WAS_TALLIED = "wasTallied";
    /**
     * Metadata key storing the Methuselah UUID who burned The Edge for a vote.
     */
    public static final String META_BURNING_PLAYER_ID = "burningPlayerId";
    /**
     * Metadata key storing the {@code ActionView} entity UUID for action and block triggers.
     */
    public static final String META_ACTION_VIEW_ID = "actionViewId";
    /**
     * Metadata key storing the blood gained during a {@link TriggerType#HUNT_BLOOD_GAINED} trigger.
     */
    public static final String META_HUNT_BLOOD_GAINED = "huntBloodGained";
    /**
     * Metadata key storing the {@code GameActionView} entity UUID for {@link TriggerType#GAME_ACTION_AS_PLAYED}.
     */
    public static final String META_GAME_ACTION_ID = "gameActionId";
    /**
     * Metadata key recording whether a combat began as the result of a successful block.
     */
    public static final String META_COMBAT_FROM_BLOCK = "combatFromBlock";
    /**
     * Metadata key storing the {@link ActionOutcome} name for {@link TriggerType#ACTION_RESOLVED}.
     */
    public static final String META_ACTION_OUTCOME = "actionOutcome";
    /**
     * Metadata key storing the blocking minion UUID for block triggers.
     */
    public static final String META_BLOCKER_ID = "blockerId";
    /**
     * Metadata key for positive pool lost during a {@link TriggerType#BLEED_RESOLVED} trigger.
     */
    public static final String META_BLEED_POOL_LOST = "bleedPoolLost";
    /**
     * Metadata key recording comma-separated discipline codes actually required by the played mode being replaced.
     */
    public static final String META_USED_DISCIPLINES = "usedDisciplines";

    /**
     * Validates mandatory trigger context fields and copies metadata immutably.
     */
    public TriggerContext {
        Objects.requireNonNull(type, "TriggerType is null");
        metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
    }

    /**
     * Creates a phase-begin trigger context for {@code phase} and {@code activePlayerId}.
     *
     * @param phase          turn phase beginning, must not be null
     * @param activePlayerId UUID of the active Methuselah, may be null if unassigned
     * @return immutable phase-begin {@link TriggerContext}
     */
    public static TriggerContext phaseBegin(Phase phase, UUID activePlayerId) {
        Objects.requireNonNull(phase, "Phase is null");
        return new TriggerContext(TriggerType.PHASE_BEGIN, phase, activePlayerId, Map.of());
    }

    /**
     * Creates a phase-end trigger context for {@code phase} and {@code activePlayerId}.
     *
     * @param phase          turn phase ending, must not be null
     * @param activePlayerId UUID of the active Methuselah whose phase is ending, may be null
     * @return immutable phase-end {@link TriggerContext}
     */
    public static TriggerContext phaseEnd(Phase phase, UUID activePlayerId) {
        Objects.requireNonNull(phase, "Phase is null");
        return new TriggerContext(TriggerType.PHASE_END, phase, activePlayerId, Map.of());
    }

    /**
     * Creates a general trigger context for {@code type} and {@code subjectId} with empty metadata.
     *
     * @param type      trigger firing type, must not be null
     * @param subjectId subject entity UUID, may be null
     * @return immutable {@link TriggerContext}
     */
    public static TriggerContext of(TriggerType type, UUID subjectId) {
        return new TriggerContext(type, null, subjectId, Map.of());
    }

    /**
     * Creates a {@link TriggerType#MINION_LEAVE_READY} context for {@code minionId} leaving
     * {@link Region#READY} toward {@code toRegion}.
     *
     * @param minionId             UUID of the ready minion leaving the ready region, must not be null
     * @param toRegion             destination region, may be null
     * @param previousControllerId UUID of the minion's controller before leaving ready, may be null
     * @return immutable leave-ready {@link TriggerContext}
     */
    public static TriggerContext minionLeaveReady(UUID minionId, Region toRegion, UUID previousControllerId) {
        Objects.requireNonNull(minionId, "Minion ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_FROM_REGION, Region.READY.name());
        if (toRegion != null) {
            meta.put(META_TO_REGION, toRegion.name());
        }
        if (previousControllerId != null) {
            meta.put(META_PREVIOUS_CONTROLLER, previousControllerId.toString());
        }
        return new TriggerContext(TriggerType.MINION_LEAVE_READY, null, minionId, meta);
    }

    /**
     * Creates a {@link TriggerType#CARD_BURNED} context for {@code cardId} burned to {@link Region#ASH_HEAP}.
     *
     * @param cardId               UUID of the burned card, permanent, or minion, must not be null
     * @param previousControllerId UUID of the controller at the time of burning, may be null
     * @return immutable card-burned {@link TriggerContext}
     */
    public static TriggerContext cardBurned(UUID cardId, UUID previousControllerId) {
        return cardBurned(cardId, previousControllerId, Region.ASH_HEAP, Map.of());
    }

    /**
     * Creates a {@link TriggerType#CARD_BURNED} context for {@code cardId} burned to
     * {@code toRegion} with optional pre-burn snapshot metadata.
     *
     * @param cardId               UUID of the burned card, permanent, or minion, must not be null
     * @param previousControllerId UUID of the controller at the time of burning, may be null
     * @param toRegion             destination region ({@link Region#ASH_HEAP} or {@link Region#REMOVED})
     * @param extraMetadata        additional pre-burn snapshot attributes, may be null or empty
     * @return immutable card-burned {@link TriggerContext}
     */
    public static TriggerContext cardBurned(
            UUID cardId,
            UUID previousControllerId,
            Region toRegion,
            Map<String, String> extraMetadata) {
        Objects.requireNonNull(cardId, "Card ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        if (extraMetadata != null) {
            meta.putAll(extraMetadata);
        }
        if (toRegion != null) {
            meta.put(META_TO_REGION, toRegion.name());
        }
        if (previousControllerId != null) {
            meta.put(META_PREVIOUS_CONTROLLER, previousControllerId.toString());
        }
        return new TriggerContext(TriggerType.CARD_BURNED, null, cardId, meta);
    }

    /**
     * Creates a {@link TriggerType#CARD_PUT_IN_HAND} context for {@code cardId} entering
     * {@code drawingPlayerId}'s hand as a result of a draw or card replacement.
     *
     * @param cardId          UUID of the card placed into hand, must not be null
     * @param drawingPlayerId UUID of the Methuselah receiving the card, must not be null
     * @param drawContext     completed draw context describing cause and replaced card, may be null
     * @param fromOwnLibrary  {@code true} if the card moved from {@code drawingPlayerId}'s own library
     * @return immutable card-put-in-hand {@link TriggerContext}
     */
    public static TriggerContext cardPutInHand(
            UUID cardId,
            UUID drawingPlayerId,
            DrawContext drawContext,
            boolean fromOwnLibrary) {
        Objects.requireNonNull(cardId, "Card ID is null");
        Objects.requireNonNull(drawingPlayerId, "Drawing player ID is null");
        DrawContext ctx = drawContext != null ? drawContext : DrawContext.handSizeRefill();
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_DRAWING_PLAYER, drawingPlayerId.toString());
        meta.put(META_DRAW_CAUSE, ctx.cause().name());
        if (fromOwnLibrary) {
            meta.put(META_FROM_OWN_LIBRARY, Boolean.TRUE.toString());
        }
        if (ctx.playingMinionId() != null) {
            meta.put(META_PLAYING_MINION_ID, ctx.playingMinionId().toString());
        }
        if (ctx.sourceCardDefId() != null && !ctx.sourceCardDefId().isBlank()) {
            meta.put(META_SOURCE_CARD_DEF_ID, ctx.sourceCardDefId());
        }
        if (ctx.usedDisciplines() != null && !ctx.usedDisciplines().isBlank()) {
            meta.put(META_USED_DISCIPLINES, ctx.usedDisciplines());
        }
        if (ctx.playedByActingMinion()) {
            meta.put("playedByActingMinion", Boolean.TRUE.toString());
        }
        return new TriggerContext(TriggerType.CARD_PUT_IN_HAND, null, cardId, meta);
    }

    /**
     * Creates a {@link TriggerType#CARD_PLAYED} context after a card-backed game action evaluates.
     *
     * @param playedCardEntityId entity UUID of the played card, must not be null
     * @param playedCardDefId    KRCG card definition ID of the played card, may be null
     * @param actingPlayerId     UUID of the controlling Methuselah, may be null
     * @param playingMinionId    optional UUID of the subject minion playing the card
     * @param targetMinionId     optional UUID of the minion targeted by the card
     * @param actionId           evaluated game action definition ID, may be null
     * @param actionType         evaluated {@link GameActionType}, may be null
     * @return immutable card-played {@link TriggerContext}
     */
    public static TriggerContext cardPlayed(
            UUID playedCardEntityId,
            String playedCardDefId,
            UUID actingPlayerId,
            UUID playingMinionId,
            UUID targetMinionId,
            String actionId,
            GameActionType actionType) {
        Objects.requireNonNull(playedCardEntityId, "Played card entity ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        if (playedCardDefId != null && !playedCardDefId.isBlank()) {
            meta.put(META_SOURCE_CARD_DEF_ID, playedCardDefId);
        }
        if (actingPlayerId != null) {
            meta.put(META_ACTING_PLAYER, actingPlayerId.toString());
        }
        if (playingMinionId != null) {
            meta.put(META_PLAYING_MINION_ID, playingMinionId.toString());
        }
        if (targetMinionId != null) {
            meta.put(META_TARGET_MINION_ID, targetMinionId.toString());
        }
        if (actionId != null && !actionId.isBlank()) {
            meta.put(META_ACTION_ID, actionId);
        }
        if (actionType != null) {
            meta.put(META_GAME_ACTION_TYPE, actionType.name());
        }
        return new TriggerContext(TriggerType.CARD_PLAYED, null, playedCardEntityId, meta);
    }

    /**
     * Creates a {@link TriggerType#CARD_DISCARDED} context after {@code DISCARD_CARD} evaluates.
     *
     * @param discardedCardId entity UUID of the discarded card, must not be null
     * @param actingPlayerId  UUID of the Methuselah who discarded the card, may be null
     * @return immutable card-discarded {@link TriggerContext}
     */
    public static TriggerContext cardDiscarded(UUID discardedCardId, UUID actingPlayerId) {
        Objects.requireNonNull(discardedCardId, "Discarded card ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        if (actingPlayerId != null) {
            meta.put(META_ACTING_PLAYER, actingPlayerId.toString());
        }
        return new TriggerContext(TriggerType.CARD_DISCARDED, null, discardedCardId, meta);
    }

    /**
     * Creates a {@link TriggerType#BLOOD_HUNT_START} context when a Blood Hunt referendum is about
     * to start on {@code diableristId}.
     *
     * @param referendumId entity UUID of the candidate Blood Hunt {@code ReferendumView}, must not be null
     * @param diableristId entity UUID of the vampire targeted by the Blood Hunt, must not be null
     * @param victimId     optional entity UUID of the diablerized victim vampire, may be null
     * @return immutable blood-hunt-start {@link TriggerContext}
     */
    public static TriggerContext bloodHuntStart(UUID referendumId, UUID diableristId, UUID victimId) {
        Objects.requireNonNull(referendumId, "Referendum ID is null");
        Objects.requireNonNull(diableristId, "Diablerist ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_DIABLERIST_ID, diableristId.toString());
        if (victimId != null) {
            meta.put(META_VICTIM_ID, victimId.toString());
        }
        return new TriggerContext(TriggerType.BLOOD_HUNT_START, null, referendumId, meta);
    }

    /**
     * Creates a {@link TriggerType#DIABLERIE_COMPLETED} context when {@code diableristId} finishes
     * diablerizing {@code victimId} (before the victim burns and before any Blood Hunt starts).
     *
     * @param diableristId   entity UUID of the diablerist vampire (also the trigger subject), must not be null
     * @param victimId       optional entity UUID of the diablerized victim vampire, may be null
     * @param victimCapacity evaluated capacity of the victim at the moment of diablerie
     * @return immutable diablerie-completed {@link TriggerContext}
     */
    public static TriggerContext diablerieCompleted(UUID diableristId, UUID victimId, int victimCapacity) {
        Objects.requireNonNull(diableristId, "Diablerist ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_DIABLERIST_ID, diableristId.toString());
        if (victimId != null) {
            meta.put(META_VICTIM_ID, victimId.toString());
        }
        meta.put(META_VICTIM_CAPACITY, Integer.toString(victimCapacity));
        return new TriggerContext(TriggerType.DIABLERIE_COMPLETED, null, diableristId, meta);
    }

    /**
     * Creates a {@link TriggerType#COMBAT_END} context after a combat closes.
     *
     * @param actingMinionId          acting combatant UUID, may be null
     * @param defendingMinionId       defending combatant UUID, may be null
     * @param marielPostCombatDamage  whether {@code Mariel, Lady Thunder} ended this combat
     * @param amaranthResolved        whether {@code Amaranth} resolved during this combat
     * @param ariannePostCombatTarget optional opposing target UUID for {@code Arianne}'s post-combat damage
     * @return immutable combat-end {@link TriggerContext}
     */
    public static TriggerContext combatEnd(
            UUID actingMinionId,
            UUID defendingMinionId,
            boolean marielPostCombatDamage,
            boolean amaranthResolved,
            UUID ariannePostCombatTarget) {
        Map<String, String> meta = new LinkedHashMap<>();
        if (actingMinionId != null) {
            meta.put(META_ACTING_MINION_ID, actingMinionId.toString());
        }
        if (defendingMinionId != null) {
            meta.put(META_DEFENDING_MINION_ID, defendingMinionId.toString());
        }
        if (marielPostCombatDamage) {
            meta.put(META_MARIEL_POST_COMBAT_DAMAGE, Boolean.TRUE.toString());
        }
        if (amaranthResolved) {
            meta.put(META_AMARANTH_RESOLVED, Boolean.TRUE.toString());
        }
        if (ariannePostCombatTarget != null) {
            meta.put(META_ARIANNE_POST_COMBAT_TARGET, ariannePostCombatTarget.toString());
        }
        return new TriggerContext(TriggerType.COMBAT_END, null, actingMinionId, meta);
    }

    /**
     * Creates a {@link TriggerType#COMBAT_DAMAGE_INFLICTED} context when unprevented damage is
     * recorded against {@code targetId} in {@code combatId}.
     *
     * @param combatId    entity UUID of the active {@code CombatView}, must not be null
     * @param inflictorId optional entity UUID of the opposing combatant inflicting the damage
     * @param targetId    entity UUID of the damaged combatant (also the trigger subject), must not be null
     * @param amount      positive unprevented damage points recorded
     * @param handDamage  whether the damage batch included hand-strike damage
     * @return immutable combat-damage-inflicted {@link TriggerContext}
     */
    public static TriggerContext combatDamageInflicted(
            UUID combatId,
            UUID inflictorId,
            UUID targetId,
            int amount,
            boolean handDamage) {
        Objects.requireNonNull(combatId, "Combat ID is null");
        Objects.requireNonNull(targetId, "Target ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_COMBAT_ID, combatId.toString());
        if (inflictorId != null) {
            meta.put(META_INFLICTOR_ID, inflictorId.toString());
        }
        meta.put(META_DAMAGE_AMOUNT, Integer.toString(amount));
        if (handDamage) {
            meta.put(META_HAND_DAMAGE, Boolean.TRUE.toString());
        }
        return new TriggerContext(TriggerType.COMBAT_DAMAGE_INFLICTED, null, targetId, meta);
    }

    /**
     * Creates a {@link TriggerType#EDGE_BURNED_FOR_VOTE} context when {@code burningPlayerId}
     * burns The Edge for a vote in {@code referendumId}.
     *
     * @param referendumId    entity UUID of the active referendum, must not be null
     * @param burningPlayerId Methuselah UUID who burned The Edge, may be null
     * @return immutable edge-burned-for-vote {@link TriggerContext}
     */
    public static TriggerContext edgeBurnedForVote(UUID referendumId, UUID burningPlayerId) {
        Objects.requireNonNull(referendumId, "Referendum ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        if (burningPlayerId != null) {
            meta.put(META_BURNING_PLAYER_ID, burningPlayerId.toString());
        }
        return new TriggerContext(TriggerType.EDGE_BURNED_FOR_VOTE, null, referendumId, meta);
    }

    /**
     * Creates a {@link TriggerType#REFERENDUM_PRE_RESOLVE} context immediately before a
     * referendum's pass/fail effects execute.
     *
     * @param referendumId entity UUID of the resolving referendum, must not be null
     * @param outcome      determined outcome, must not be null
     * @return immutable referendum-pre-resolve {@link TriggerContext}
     */
    public static TriggerContext referendumPreResolve(UUID referendumId, ReferendumOutcome outcome) {
        return referendumPreResolve(referendumId, outcome, true);
    }

    /**
     * Creates a {@link TriggerType#REFERENDUM_PRE_RESOLVE} context immediately after votes are
     * tallied and before a referendum's pass/fail effects execute.
     *
     * @param referendumId entity UUID of the resolving referendum, must not be null
     * @param outcome      determined outcome, must not be null
     * @param wasTallied   {@code true} when votes were tallied (not forced-failed or auto-passed)
     * @return immutable referendum-pre-resolve {@link TriggerContext}
     */
    public static TriggerContext referendumPreResolve(
            UUID referendumId, ReferendumOutcome outcome, boolean wasTallied) {
        Objects.requireNonNull(referendumId, "Referendum ID is null");
        Objects.requireNonNull(outcome, "ReferendumOutcome is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_REFERENDUM_OUTCOME, outcome.name());
        if (wasTallied) {
            meta.put(META_WAS_TALLIED, Boolean.TRUE.toString());
        }
        return new TriggerContext(TriggerType.REFERENDUM_PRE_RESOLVE, null, referendumId, meta);
    }

    /**
     * Creates a {@link TriggerType#REFERENDUM_RESOLVED} context after a referendum completes
     * ({@code PASSED}, {@code FAILED}, or {@code CANCELLED}).
     *
     * @param referendumId entity UUID of the resolved referendum, must not be null
     * @param outcome      final outcome, must not be null
     * @param wasTallied   {@code true} when votes were tallied (not cancelled, forced-failed, or auto-passed)
     * @return immutable referendum-resolved {@link TriggerContext}
     */
    public static TriggerContext referendumResolved(
            UUID referendumId, ReferendumOutcome outcome, boolean wasTallied) {
        Objects.requireNonNull(referendumId, "Referendum ID is null");
        Objects.requireNonNull(outcome, "ReferendumOutcome is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_REFERENDUM_OUTCOME, outcome.name());
        if (wasTallied) {
            meta.put(META_WAS_TALLIED, Boolean.TRUE.toString());
        }
        return new TriggerContext(TriggerType.REFERENDUM_RESOLVED, null, referendumId, meta);
    }

    /**
     * Creates a {@link TriggerType#ACTION_DECLARED} context after {@code actingMinionId}
     * successfully announces {@code actionViewId}.
     *
     * @param actingMinionId UUID of the acting minion (used as {@code subjectId}), must not be null
     * @param actionViewId   UUID of the announced {@code ActionView}, must not be null
     * @return immutable action-declared {@link TriggerContext}
     */
    public static TriggerContext actionDeclared(UUID actingMinionId, UUID actionViewId) {
        Objects.requireNonNull(actingMinionId, "Acting minion ID is null");
        Objects.requireNonNull(actionViewId, "ActionView ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        return new TriggerContext(TriggerType.ACTION_DECLARED, null, actingMinionId, meta);
    }

    /**
     * Creates a {@link TriggerType#HUNT_BLOOD_GAINED} context after {@code hunterId} gains
     * {@code amount} blood from a hunt.
     *
     * @param hunterId     UUID of the hunting minion (used as {@code subjectId}), must not be null
     * @param actionViewId optional UUID of the hunt {@code ActionView}, may be null
     * @param amount       blood gained from the hunt
     * @return immutable hunt-blood-gained {@link TriggerContext}
     */
    public static TriggerContext huntBloodGained(UUID hunterId, UUID actionViewId, int amount) {
        Objects.requireNonNull(hunterId, "Hunter ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        if (actionViewId != null) {
            meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        }
        meta.put(META_HUNT_BLOOD_GAINED, Integer.toString(amount));
        return new TriggerContext(TriggerType.HUNT_BLOOD_GAINED, null, hunterId, meta);
    }

    /**
     * Creates a {@link TriggerType#GAME_ACTION_AS_PLAYED} context immediately before
     * {@code gameActionId} enters the cancel window.
     *
     * @param gameActionId UUID of the {@code GameActionView}, must not be null
     * @param subjectId    optional subject entity UUID (e.g. acting minion), may be null
     * @return immutable game-action-as-played {@link TriggerContext}
     */
    public static TriggerContext gameActionAsPlayed(UUID gameActionId, UUID subjectId) {
        Objects.requireNonNull(gameActionId, "GameActionView ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_GAME_ACTION_ID, gameActionId.toString());
        return new TriggerContext(TriggerType.GAME_ACTION_AS_PLAYED, null, subjectId, meta);
    }

    /**
     * Creates a {@link TriggerType#COMBAT_START} context when a new combat begins.
     *
     * @param combatId          UUID of the new {@code CombatView}, must not be null
     * @param actingMinionId    UUID of the acting combatant, must not be null
     * @param defendingMinionId UUID of the defending combatant, must not be null
     * @param fromBlock         {@code true} when combat started from a successful block
     * @return immutable combat-start {@link TriggerContext}
     */
    public static TriggerContext combatStart(
            UUID combatId, UUID actingMinionId, UUID defendingMinionId, boolean fromBlock) {
        Objects.requireNonNull(combatId, "Combat ID is null");
        Objects.requireNonNull(actingMinionId, "Acting minion ID is null");
        Objects.requireNonNull(defendingMinionId, "Defending minion ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_COMBAT_ID, combatId.toString());
        meta.put(META_ACTING_MINION_ID, actingMinionId.toString());
        meta.put(META_DEFENDING_MINION_ID, defendingMinionId.toString());
        if (fromBlock) {
            meta.put(META_COMBAT_FROM_BLOCK, Boolean.TRUE.toString());
        }
        return new TriggerContext(TriggerType.COMBAT_START, null, combatId, meta);
    }

    /**
     * Creates a {@link TriggerType#ACTION_RESOLVED} context when {@code actionViewId} finishes with
     * {@code outcome}.
     *
     * @param actionViewId UUID of the resolved {@code ActionView}, must not be null
     * @param outcome      action resolution outcome, must not be null
     * @return immutable action-resolved {@link TriggerContext}
     */
    public static TriggerContext actionResolved(UUID actionViewId, ActionOutcome outcome) {
        Objects.requireNonNull(actionViewId, "ActionView ID is null");
        Objects.requireNonNull(outcome, "ActionOutcome is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        meta.put(META_ACTION_OUTCOME, outcome.name());
        return new TriggerContext(TriggerType.ACTION_RESOLVED, null, actionViewId, meta);
    }

    /**
     * Creates a {@link TriggerType#BLOCK_ATTEMPTED} context when {@code blockerId} declares a
     * block attempt on {@code actionViewId}.
     *
     * @param actionViewId UUID of the ongoing {@code ActionView}, must not be null
     * @param blockerId    UUID of the attempting blocker, must not be null
     * @return immutable block-attempted {@link TriggerContext}
     */
    public static TriggerContext blockAttempted(UUID actionViewId, UUID blockerId) {
        Objects.requireNonNull(actionViewId, "ActionView ID is null");
        Objects.requireNonNull(blockerId, "Blocker ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        meta.put(META_BLOCKER_ID, blockerId.toString());
        return new TriggerContext(TriggerType.BLOCK_ATTEMPTED, null, actionViewId, meta);
    }

    /**
     * Creates a {@link TriggerType#BLOCK_FAILED} context when {@code blockerId}'s block attempt on
     * {@code actionViewId} fails.
     *
     * @param actionViewId UUID of the ongoing {@code ActionView}, must not be null
     * @param blockerId    UUID of the minion whose block attempt failed, must not be null
     * @return immutable block-failed {@link TriggerContext}
     */
    public static TriggerContext blockFailed(UUID actionViewId, UUID blockerId) {
        Objects.requireNonNull(actionViewId, "ActionView ID is null");
        Objects.requireNonNull(blockerId, "Blocker ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        meta.put(META_BLOCKER_ID, blockerId.toString());
        return new TriggerContext(TriggerType.BLOCK_FAILED, null, actionViewId, meta);
    }

    /**
     * Creates a {@link TriggerType#BLOCK_SUCCEEDED} context when {@code blockerId} successfully
     * blocks {@code actionViewId}.
     *
     * @param actionViewId UUID of the blocked {@code ActionView}, must not be null
     * @param blockerId    UUID of the blocking minion, must not be null
     * @return immutable block-succeeded {@link TriggerContext}
     */
    public static TriggerContext blockSucceeded(UUID actionViewId, UUID blockerId) {
        Objects.requireNonNull(actionViewId, "ActionView ID is null");
        Objects.requireNonNull(blockerId, "Blocker ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        meta.put(META_BLOCKER_ID, blockerId.toString());
        return new TriggerContext(TriggerType.BLOCK_SUCCEEDED, null, actionViewId, meta);
    }

    /**
     * Creates a {@link TriggerType#HUNT_RESOLVED} context when {@code actorId} finishes resolving
     * hunt action {@code actionViewId}.
     *
     * @param actorId      UUID of the hunting minion, must not be null
     * @param actionViewId UUID of the hunt {@code ActionView}, may be null
     * @param bloodGained  blood gained from the hunt
     * @return immutable hunt-resolved {@link TriggerContext}
     */
    public static TriggerContext huntResolved(UUID actorId, UUID actionViewId, int bloodGained) {
        Objects.requireNonNull(actorId, "Actor ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        if (actionViewId != null) {
            meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        }
        meta.put(META_HUNT_BLOOD_GAINED, Integer.toString(Math.max(0, bloodGained)));
        return new TriggerContext(TriggerType.HUNT_RESOLVED, null, actorId, meta);
    }

    /**
     * Creates a {@link TriggerType#BLEED_RESOLVED} context when {@code actorId} resolves a bleed
     * causing {@code poolLost} pool loss.
     *
     * @param actionViewId UUID of the bleed {@code ActionView}, must not be null
     * @param actorId      UUID of the bleeding minion, may be null
     * @param poolLost     positive pool deducted from the target Methuselah
     * @return immutable bleed-resolved {@link TriggerContext}
     */
    public static TriggerContext bleedResolved(UUID actionViewId, UUID actorId, int poolLost) {
        Objects.requireNonNull(actionViewId, "ActionView ID is null");
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put(META_ACTION_VIEW_ID, actionViewId.toString());
        meta.put(META_BLEED_POOL_LOST, Integer.toString(Math.max(0, poolLost)));
        return new TriggerContext(TriggerType.BLEED_RESOLVED, null, actorId, meta);
    }

    /**
     * Returns the optional source {@link Region} recorded in {@link #metadata()}.
     *
     * @return optional source region
     */
    public Optional<Region> fromRegion() {
        return parseRegion(metadata.get(META_FROM_REGION));
    }

    /**
     * Returns the optional destination {@link Region} recorded in {@link #metadata()}.
     *
     * @return optional destination region
     */
    public Optional<Region> toRegion() {
        return parseRegion(metadata.get(META_TO_REGION));
    }

    /**
     * Returns the optional previous controller UUID recorded in {@link #metadata()}.
     *
     * @return optional previous controller UUID
     */
    public Optional<UUID> previousControllerId() {
        return parseUuid(metadata.get(META_PREVIOUS_CONTROLLER));
    }

    /**
     * Returns {@code true} if the burned entity was a vampire immediately prior to burning.
     *
     * @return {@code true} when {@link #META_WAS_VAMPIRE} is {@code "true"}
     */
    public boolean wasVampire() {
        return Boolean.parseBoolean(metadata.get(META_WAS_VAMPIRE));
    }

    /**
     * Returns {@code true} if the burned entity was a minion immediately prior to burning.
     *
     * @return {@code true} when {@link #META_WAS_MINION} is {@code "true"}
     */
    public boolean wasMinion() {
        return Boolean.parseBoolean(metadata.get(META_WAS_MINION));
    }

    /**
     * Returns {@code true} if the burned entity was contested immediately prior to burning.
     *
     * @return {@code true} when {@link #META_WAS_CONTESTED} is {@code "true"}
     */
    public boolean wasContested() {
        return Boolean.parseBoolean(metadata.get(META_WAS_CONTESTED));
    }

    /**
     * Returns the optional opposing combatant UUID recorded when burned in combat.
     *
     * @return optional opposing combatant UUID
     */
    public Optional<UUID> combatOpponentId() {
        return parseUuid(metadata.get(META_COMBAT_OPPONENT_ID));
    }

    /**
     * Returns the optional responsible minion UUID (combat opponent or acting minion).
     *
     * @return optional burner minion UUID
     */
    public Optional<UUID> burnerId() {
        return parseUuid(metadata.get(META_BURNER_ID));
    }

    /**
     * Returns {@code true} if the burned minion had an attached {@code Contract} card in play.
     *
     * @return {@code true} when {@link #META_HAD_CONTRACT} is {@code "true"}
     */
    public boolean hadContract() {
        return Boolean.parseBoolean(metadata.get(META_HAD_CONTRACT));
    }

    /**
     * Returns the optional vote count of an uncontested title held by the burned vampire.
     *
     * @return optional title vote count
     */
    public Optional<Integer> titleVotes() {
        String raw = metadata.get(META_TITLE_VOTES);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(Integer.valueOf(raw));
    }

    /**
     * Returns the optional drawing Methuselah UUID recorded for a {@link TriggerType#CARD_PUT_IN_HAND} event.
     *
     * @return optional drawing player UUID
     */
    public Optional<UUID> drawingPlayerId() {
        return parseUuid(metadata.get(META_DRAWING_PLAYER));
    }

    /**
     * Returns the optional {@link DrawCause} recorded for a {@link TriggerType#CARD_PUT_IN_HAND} event.
     *
     * @return optional draw cause
     */
    public Optional<DrawCause> drawCause() {
        String raw = metadata.get(META_DRAW_CAUSE);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(DrawCause.valueOf(raw));
    }

    /**
     * Returns {@code true} if this {@link TriggerType#CARD_PUT_IN_HAND} event represents a card
     * replacement (any {@link DrawCause} other than {@link DrawCause#DIRECT_LIBRARY_DRAW}).
     *
     * @return {@code true} when this draw is a card replacement
     */
    public boolean isReplacementDraw() {
        return drawCause().map(c -> c != DrawCause.DIRECT_LIBRARY_DRAW).orElse(false);
    }

    /**
     * Returns {@code true} if the drawn card came from the drawing player's own library.
     *
     * @return {@code true} when {@link #META_FROM_OWN_LIBRARY} is {@code "true"}
     */
    public boolean fromOwnLibrary() {
        return Boolean.parseBoolean(metadata.get(META_FROM_OWN_LIBRARY));
    }

    /**
     * Returns the optional minion UUID that played the replaced card, if any.
     *
     * @return optional playing minion UUID
     */
    public Optional<UUID> playingMinionId() {
        return parseUuid(metadata.get(META_PLAYING_MINION_ID));
    }

    /**
     * Returns the optional KRCG card definition ID of the replaced or played card, if any.
     *
     * @return optional card definition ID
     */
    public Optional<String> sourceCardDefId() {
        String raw = metadata.get(META_SOURCE_CARD_DEF_ID);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(raw);
    }

    /**
     * Returns the optional acting/controlling Methuselah UUID for a played or discarded card.
     *
     * @return optional acting player UUID
     */
    public Optional<UUID> actingPlayerId() {
        return parseUuid(metadata.get(META_ACTING_PLAYER));
    }

    /**
     * Returns the optional {@code TARGET_MINION} UUID recorded for a played card action.
     *
     * @return optional target minion UUID
     */
    public Optional<UUID> targetMinionId() {
        return parseUuid(metadata.get(META_TARGET_MINION_ID));
    }

    /**
     * Returns the optional {@code GameActionDefinition} ID recorded for a played card action.
     *
     * @return optional action definition ID
     */
    public Optional<String> actionId() {
        String raw = metadata.get(META_ACTION_ID);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(raw);
    }

    /**
     * Returns the optional {@link GameActionType} recorded for a played card action.
     *
     * @return optional game action type
     */
    public Optional<GameActionType> gameActionType() {
        String raw = metadata.get(META_GAME_ACTION_TYPE);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(GameActionType.valueOf(raw));
    }

    /**
     * Returns the optional diablerist minion UUID recorded for a diablerie or Blood Hunt event.
     *
     * @return optional diablerist UUID
     */
    public Optional<UUID> diableristId() {
        return parseUuid(metadata.get(META_DIABLERIST_ID));
    }

    /**
     * Returns the optional diablerized victim UUID recorded for a diablerie or Blood Hunt event.
     *
     * @return optional victim UUID
     */
    public Optional<UUID> victimId() {
        return parseUuid(metadata.get(META_VICTIM_ID));
    }

    /**
     * Returns the evaluated capacity of the diablerized victim recorded for a
     * {@link TriggerType#DIABLERIE_COMPLETED} event, or {@code 0} when absent.
     *
     * @return victim capacity
     */
    public int victimCapacity() {
        String raw = metadata.get(META_VICTIM_CAPACITY);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw);
    }

    /**
     * Returns the optional acting combatant UUID for a {@link TriggerType#COMBAT_END} event.
     *
     * @return optional acting minion UUID
     */
    public Optional<UUID> actingMinionId() {
        return parseUuid(metadata.get(META_ACTING_MINION_ID));
    }

    /**
     * Returns the optional defending combatant UUID for a {@link TriggerType#COMBAT_END} event.
     *
     * @return optional defending minion UUID
     */
    public Optional<UUID> defendingMinionId() {
        return parseUuid(metadata.get(META_DEFENDING_MINION_ID));
    }

    /**
     * Returns {@code true} when {@code Mariel, Lady Thunder} ended the combat.
     *
     * @return {@code true} if Mariel's post-combat damage flag is set
     */
    public boolean marielPostCombatDamage() {
        return Boolean.parseBoolean(metadata.get(META_MARIEL_POST_COMBAT_DAMAGE));
    }

    /**
     * Returns {@code true} when {@code Amaranth} resolved during the combat.
     *
     * @return {@code true} if Amaranth resolved
     */
    public boolean amaranthResolved() {
        return Boolean.parseBoolean(metadata.get(META_AMARANTH_RESOLVED));
    }

    /**
     * Returns the optional post-combat damage target UUID recorded for {@code Arianne, The Conqueror}.
     *
     * @return optional opposing target UUID
     */
    public Optional<UUID> ariannePostCombatTarget() {
        return parseUuid(metadata.get(META_ARIANNE_POST_COMBAT_TARGET));
    }

    /**
     * Returns the optional active {@code CombatView} UUID for a
     * {@link TriggerType#COMBAT_DAMAGE_INFLICTED} event.
     *
     * @return optional combat UUID
     */
    public Optional<UUID> combatId() {
        return parseUuid(metadata.get(META_COMBAT_ID));
    }

    /**
     * Returns the optional inflicting combatant UUID for a
     * {@link TriggerType#COMBAT_DAMAGE_INFLICTED} event.
     *
     * @return optional inflictor minion UUID
     */
    public Optional<UUID> inflictorId() {
        return parseUuid(metadata.get(META_INFLICTOR_ID));
    }

    /**
     * Returns the unprevented damage points recorded for a
     * {@link TriggerType#COMBAT_DAMAGE_INFLICTED} event, or {@code 0} when absent.
     *
     * @return damage amount
     */
    public int damageAmount() {
        String raw = metadata.get(META_DAMAGE_AMOUNT);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw);
    }

    /**
     * Returns {@code true} when a {@link TriggerType#COMBAT_DAMAGE_INFLICTED} batch included
     * hand-strike damage.
     *
     * @return {@code true} if hand-strike damage was dealt
     */
    public boolean isHandDamage() {
        return Boolean.parseBoolean(metadata.get(META_HAND_DAMAGE));
    }

    /**
     * Returns the optional {@link ReferendumOutcome} recorded for a referendum trigger.
     *
     * @return optional referendum outcome
     */
    public Optional<ReferendumOutcome> referendumOutcome() {
        String raw = metadata.get(META_REFERENDUM_OUTCOME);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(ReferendumOutcome.valueOf(raw));
    }

    /**
     * Returns {@code true} when a {@link TriggerType#REFERENDUM_RESOLVED} event tallied votes.
     *
     * @return {@code true} when votes were tallied
     */
    public boolean wasTallied() {
        return Boolean.parseBoolean(metadata.get(META_WAS_TALLIED));
    }

    /**
     * Returns the optional Methuselah UUID who burned The Edge for a vote.
     *
     * @return optional burning player UUID
     */
    public Optional<UUID> burningPlayerId() {
        return parseUuid(metadata.get(META_BURNING_PLAYER_ID));
    }

    /**
     * Returns the optional {@code ActionView} entity UUID recorded for action or block triggers.
     *
     * @return optional action view UUID
     */
    public Optional<UUID> actionViewId() {
        return parseUuid(metadata.get(META_ACTION_VIEW_ID));
    }

    /**
     * Returns the optional {@link ActionOutcome} recorded for {@link TriggerType#ACTION_RESOLVED}.
     *
     * @return optional action outcome
     */
    public Optional<ActionOutcome> actionOutcome() {
        String raw = metadata.get(META_ACTION_OUTCOME);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(ActionOutcome.valueOf(raw));
    }

    /**
     * Returns the optional blocking minion UUID recorded for block triggers.
     *
     * @return optional blocker minion UUID
     */
    public Optional<UUID> blockerId() {
        return parseUuid(metadata.get(META_BLOCKER_ID));
    }

    /**
     * Returns the blood amount gained during a {@link TriggerType#HUNT_BLOOD_GAINED} trigger.
     *
     * @return blood gained, or {@code 0} if absent
     */
    public int huntBloodGained() {
        String raw = metadata.get(META_HUNT_BLOOD_GAINED);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw);
    }

    /**
     * Returns the optional {@code GameActionView} entity UUID recorded for
     * {@link TriggerType#GAME_ACTION_AS_PLAYED}.
     *
     * @return optional game action view UUID
     */
    public Optional<UUID> gameActionId() {
        return parseUuid(metadata.get(META_GAME_ACTION_ID));
    }

    /**
     * Returns whether the combat in a {@link TriggerType#COMBAT_START} trigger began from a block.
     *
     * @return {@code true} when combat started from a successful block
     */
    public boolean combatFromBlock() {
        return Boolean.parseBoolean(metadata.get(META_COMBAT_FROM_BLOCK));
    }

    /**
     * Returns the positive pool lost by the bleed target during a {@link TriggerType#BLEED_RESOLVED}
     * trigger.
     *
     * @return pool lost, or {@code 0} if absent
     */
    public int bleedPoolLost() {
        String raw = metadata.get(META_BLEED_POOL_LOST);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw);
    }

    /**
     * Returns the optional comma-separated discipline codes actually used by the card play being
     * replaced during a {@link TriggerType#CARD_PUT_IN_HAND} trigger.
     *
     * @return optional used-discipline string
     */
    public Optional<String> usedDisciplines() {
        String raw = metadata.get(META_USED_DISCIPLINES);
        return raw == null || raw.isBlank() ? Optional.empty() : Optional.of(raw);
    }

    private static Optional<UUID> parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(UUID.fromString(raw));
    }

    private static Optional<Region> parseRegion(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(Region.valueOf(raw));
    }
}
