package net.vekn.vtes.effects.combat;

import java.util.Objects;

/**
 * Specification on an action or action effect definition instructing the combat handoff to
 * promote a persistent combat effect (such as Spirit's Touch carryover maneuver or Bum's Rush
 * carryover press) when combat begins.
 *
 * @param timing                   when this carryover triggers relative to how combat started, must not be null
 * @param target                   which combatant minion receives the promoted combat effect, must not be null
 * @param combatEffectDefinitionId identifier of the target combat effect definition to materialize, must not be blank
 */
public record CombatCarryoverSpec(
        Timing timing,
        Target target,
        String combatEffectDefinitionId) {

    /**
     * Trigger condition determining which combat origins promote this carryover.
     */
    public enum Timing {
        /**
         * Promoted only when the host action ends in a successful block ({@code ActionOutcome.BLOCKED}).
         */
        ON_BLOCKED,

        /**
         * Promoted only on the first combat resulting from a block during this action (does not
         * re-promote on subsequent queued or re-blocked combats).
         */
        ON_FIRST_BLOCKED,

        /**
         * Promoted only when the host enter-combat action succeeds ({@code ActionOutcome.SUCCESSFUL}).
         */
        ON_ENTER_COMBAT,

        /**
         * Promoted whenever the host action initiates combat by block or enter-combat resolution.
         */
        ANY_COMBAT;

        /**
         * Returns {@code true} if this timing matches combat initiated from a block vs. an enter-combat action.
         *
         * @param fromBlock {@code true} when combat resulted from a block, {@code false} from an enter-combat action
         * @return {@code true} if the carryover should be promoted
         */
        public boolean matches(boolean fromBlock) {
            return switch (this) {
                case ON_BLOCKED, ON_FIRST_BLOCKED -> fromBlock;
                case ON_ENTER_COMBAT -> !fromBlock;
                case ANY_COMBAT -> true;
            };
        }
    }

    /**
     * Combatant binding specifying which minion benefits from the promoted combat effect.
     */
    public enum Target {
        /**
         * Bind the promoted combat effect to the combat's acting minion.
         */
        ACTING_MINION,

        /**
         * Bind the promoted combat effect to the combat's defending minion.
         */
        DEFENDING_MINION,

        /**
         * Bind the promoted combat effect to the originating action effect's {@code SUBJECT} minion.
         */
        EFFECT_SUBJECT
    }

    /**
     * Compact constructor validating non-null timing/target and non-blank definition ID.
     */
    public CombatCarryoverSpec {
        Objects.requireNonNull(timing, "Timing is null");
        Objects.requireNonNull(target, "Target is null");
        if (combatEffectDefinitionId == null || combatEffectDefinitionId.isBlank()) {
            throw new IllegalArgumentException("combatEffectDefinitionId must not be blank");
        }
        combatEffectDefinitionId = combatEffectDefinitionId.trim();
    }

    /**
     * Creates a block-only carryover specification.
     *
     * @param target                   beneficiary minion binding, must not be null
     * @param combatEffectDefinitionId static combat effect definition ID, must not be blank
     * @return configured {@link CombatCarryoverSpec}
     */
    public static CombatCarryoverSpec onBlocked(Target target, String combatEffectDefinitionId) {
        return new CombatCarryoverSpec(Timing.ON_BLOCKED, target, combatEffectDefinitionId);
    }

    /**
     * Creates a first-block-only carryover specification that promotes only on the first combat
     * resulting from a block during the action and does not re-promote on subsequent queued or
     * re-blocked combats.
     *
     * @param target                   beneficiary minion binding, must not be null
     * @param combatEffectDefinitionId static combat effect definition ID, must not be blank
     * @return configured {@link CombatCarryoverSpec}
     */
    public static CombatCarryoverSpec onFirstBlocked(Target target, String combatEffectDefinitionId) {
        return new CombatCarryoverSpec(Timing.ON_FIRST_BLOCKED, target, combatEffectDefinitionId);
    }

    /**
     * Creates an enter-combat-only carryover specification.
     *
     * @param target                   beneficiary minion binding, must not be null
     * @param combatEffectDefinitionId static combat effect definition ID, must not be blank
     * @return configured {@link CombatCarryoverSpec}
     */
    public static CombatCarryoverSpec onEnterCombat(Target target, String combatEffectDefinitionId) {
        return new CombatCarryoverSpec(Timing.ON_ENTER_COMBAT, target, combatEffectDefinitionId);
    }

    /**
     * Creates a carryover specification active regardless of whether combat started from a block or enter-combat action.
     *
     * @param target                   beneficiary minion binding, must not be null
     * @param combatEffectDefinitionId static combat effect definition ID, must not be blank
     * @return configured {@link CombatCarryoverSpec}
     */
    public static CombatCarryoverSpec anyCombat(Target target, String combatEffectDefinitionId) {
        return new CombatCarryoverSpec(Timing.ANY_COMBAT, target, combatEffectDefinitionId);
    }
}
