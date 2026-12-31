package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatGrantObligation;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.views.View;

import java.util.Objects;

/**
 * Declarative specification of a combat press granted by an attached combat effect, equipment,
 * retainer, or minion card, distinguishing optional vs. mandatory presses and target direction.
 *
 * @param grantId    identifier distinguishing this press grant on its source, must not be blank
 * @param obligation {@link CombatGrantObligation#OPTIONAL} or {@link CombatGrantObligation#MANDATORY}, must not be null
 * @param direction  target press direction ({@code CONTINUE}, {@code END}, or {@code EITHER}), must not be null
 * @param usage      usage budget governing reuse across rounds/combats, must not be null
 * @param usableWhen contextual predicate evaluated dynamically against combat/minion/source
 * @param bloodCost  optional blood cost required to activate this press grant (default {@code 0})
 */
public record PressGrant(
        String grantId,
        CombatGrantObligation obligation,
        PressDirection direction,
        CombatGrantUsage usage,
        CombatCondition usableWhen,
        int bloodCost) {

    /**
     * Backward-compatible 5-argument constructor defaulting {@code bloodCost} to {@code 0}.
     *
     * @param grantId    press grant identifier
     * @param obligation optional vs. mandatory obligation
     * @param direction  press direction
     * @param usage      usage budget
     * @param usableWhen contextual usability predicate
     */
    public PressGrant(
            String grantId,
            CombatGrantObligation obligation,
            PressDirection direction,
            CombatGrantUsage usage,
            CombatCondition usableWhen) {
        this(grantId, obligation, direction, usage, usableWhen, 0);
    }

    /**
     * Compact constructor validating grant fields and defaulting null {@code usableWhen} to {@link CombatCondition#always()}.
     */
    public PressGrant {
        if (grantId == null || grantId.isBlank()) {
            throw new IllegalArgumentException("grantId must not be blank");
        }
        grantId = grantId.trim();
        Objects.requireNonNull(obligation, "obligation is null");
        Objects.requireNonNull(direction, "direction is null");
        Objects.requireNonNull(usage, "usage is null");
        usableWhen = usableWhen != null ? usableWhen : CombatCondition.always();
        if (bloodCost < 0) {
            throw new IllegalArgumentException("bloodCost must be >= 0, got: " + bloodCost);
        }
    }

    /**
     * Returns {@code true} if this press grant is mandatory and blocks passing impulse when applicable.
     *
     * @return {@code true} when {@code obligation == CombatGrantObligation.MANDATORY}
     */
    public boolean isMandatory() {
        return obligation == CombatGrantObligation.MANDATORY;
    }

    /**
     * Returns {@code true} if this press can legally alter {@code currentlyContinuing}.
     *
     * @param currentlyContinuing current net press continuation flag
     * @return {@code true} if applicable
     */
    public boolean appliesTo(boolean currentlyContinuing) {
        return direction.appliesTo(currentlyContinuing);
    }

    /**
     * Evaluates the contextual usability condition for this press grant.
     *
     * @param game   the current game instance
     * @param combat the ongoing combat view
     * @param minion the combatant minion
     * @param source the backing source view (card, weapon, or combat effect)
     * @return {@code true} if usable in the current context
     */
    public boolean isUsable(Game game, View combat, View minion, View source) {
        if (bloodCost > 0 && (minion == null
                || minion.optionalInteger(net.vekn.vtes.views.Attributes.BLOOD, 0) < bloodCost)) {
            return false;
        }
        return usableWhen.test(game, combat, minion, source);
    }

    /**
     * Creates a new fluent builder initialized with {@code grantId}.
     *
     * @param grantId press grant identifier, must not be blank
     * @return a new builder
     */
    public static Builder builder(String grantId) {
        return new Builder(grantId);
    }

    /**
     * Creates an optional {@link PressGrant} with the given direction and usage limit.
     *
     * @param grantId   press grant identifier, must not be blank
     * @param direction allowed press direction, must not be null
     * @param usage     usage limit, must not be null
     * @return constructed press grant
     */
    public static PressGrant of(
            String grantId, PressDirection direction, CombatGrantUsage usage) {
        return builder(grantId).direction(direction).usage(usage).build();
    }

    /**
     * Creates an optional single-use press in either direction.
     *
     * @param grantId press grant identifier, must not be blank
     * @return constructed press grant
     */
    public static PressGrant singleUse(String grantId) {
        return of(grantId, PressDirection.EITHER, CombatGrantUsage.SINGLE_USE);
    }

    /**
     * Creates an optional once-per-combat press in either direction.
     *
     * @param grantId press grant identifier, must not be blank
     * @return constructed press grant
     */
    public static PressGrant oncePerCombat(String grantId) {
        return of(grantId, PressDirection.EITHER, CombatGrantUsage.ONCE_PER_COMBAT);
    }

    /**
     * Fluent builder for {@link PressGrant}.
     */
    public static final class Builder {
        private final String grantId;
        private CombatGrantObligation obligation = CombatGrantObligation.OPTIONAL;
        private PressDirection direction = PressDirection.EITHER;
        private CombatGrantUsage usage = CombatGrantUsage.ONCE_PER_COMBAT;
        private CombatCondition usableWhen = CombatCondition.always();
        private int bloodCost;

        private Builder(String grantId) {
            if (grantId == null || grantId.isBlank()) {
                throw new IllegalArgumentException("grantId must not be blank");
            }
            this.grantId = grantId.trim();
        }

        /**
         * Sets optional vs. mandatory obligation.
         *
         * @param obligation obligation mode, must not be null
         * @return this builder
         */
        public Builder obligation(CombatGrantObligation obligation) {
            this.obligation = obligation;
            return this;
        }

        /**
         * Marks this grant as {@link CombatGrantObligation#MANDATORY}.
         *
         * @return this builder
         */
        public Builder mandatory() {
            this.obligation = CombatGrantObligation.MANDATORY;
            return this;
        }

        /**
         * Sets the press direction.
         *
         * @param direction press direction, must not be null
         * @return this builder
         */
        public Builder direction(PressDirection direction) {
            this.direction = direction;
            return this;
        }

        /**
         * Sets the usage frequency limit.
         *
         * @param usage usage budget, must not be null
         * @return this builder
         */
        public Builder usage(CombatGrantUsage usage) {
            this.usage = usage;
            return this;
        }

        /**
         * Sets the contextual usability predicate.
         *
         * @param usableWhen condition predicate, null resets to {@link CombatCondition#always()}
         * @return this builder
         */
        public Builder usableWhen(CombatCondition usableWhen) {
            this.usableWhen = usableWhen;
            return this;
        }

        /**
         * Sets the blood cost required to activate this press grant.
         *
         * @param bloodCost non-negative blood cost
         * @return this builder
         */
        public Builder bloodCost(int bloodCost) {
            if (bloodCost < 0) {
                throw new IllegalArgumentException("bloodCost must be >= 0, got: " + bloodCost);
            }
            this.bloodCost = bloodCost;
            return this;
        }

        /**
         * Builds the immutable {@link PressGrant}.
         *
         * @return constructed {@link PressGrant}
         */
        public PressGrant build() {
            return new PressGrant(grantId, obligation, direction, usage, usableWhen, bloodCost);
        }
    }
}
