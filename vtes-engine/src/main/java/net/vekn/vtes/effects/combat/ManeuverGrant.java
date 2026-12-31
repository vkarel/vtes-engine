package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatGrantObligation;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.views.View;

import java.util.Objects;

/**
 * Declarative specification of a combat maneuver granted by an attached combat effect,
 * equipped weapon, retainer, or minion card, distinguishing optional vs. mandatory usage.
 *
 * @param grantId    identifier distinguishing this maneuver grant on its source, must not be blank
 * @param obligation {@link CombatGrantObligation#OPTIONAL} or {@link CombatGrantObligation#MANDATORY}, must not be null
 * @param direction  target range direction ({@code CLOSE}, {@code LONG}, or {@code EITHER}), must not be null
 * @param usage      usage budget governing reuse across rounds/combats, must not be null
 * @param usableWhen contextual predicate evaluated dynamically against combat/minion/source
 * @param bloodCost  non-negative blood cost paid by the maneuvering vampire when used
 */
public record ManeuverGrant(
        String grantId,
        CombatGrantObligation obligation,
        CombatRangeDirection direction,
        CombatGrantUsage usage,
        CombatCondition usableWhen,
        int bloodCost) {

    /**
     * Backward-compatible 5-argument constructor defaulting {@code bloodCost} to {@code 0}.
     */
    public ManeuverGrant(
            String grantId,
            CombatGrantObligation obligation,
            CombatRangeDirection direction,
            CombatGrantUsage usage,
            CombatCondition usableWhen) {
        this(grantId, obligation, direction, usage, usableWhen, 0);
    }

    /**
     * Compact constructor validating grant fields and defaulting null {@code usableWhen} to {@link CombatCondition#always()}.
     */
    public ManeuverGrant {
        if (grantId == null || grantId.isBlank()) {
            throw new IllegalArgumentException("grantId must not be blank");
        }
        if (bloodCost < 0) {
            throw new IllegalArgumentException("bloodCost must be >= 0, got: " + bloodCost);
        }
        grantId = grantId.trim();
        Objects.requireNonNull(obligation, "obligation is null");
        Objects.requireNonNull(direction, "direction is null");
        Objects.requireNonNull(usage, "usage is null");
        usableWhen = usableWhen != null ? usableWhen : CombatCondition.always();
    }

    /**
     * Returns {@code true} if this maneuver grant is mandatory and blocks passing impulse when applicable.
     *
     * @return {@code true} when {@code obligation == CombatGrantObligation.MANDATORY}
     */
    public boolean isMandatory() {
        return obligation == CombatGrantObligation.MANDATORY;
    }

    /**
     * Returns {@code true} if this maneuver can change combat range from {@code currentRange}.
     *
     * @param currentRange current round range, must not be null
     * @return {@code true} if applicable
     */
    public boolean appliesTo(CombatRange currentRange) {
        return direction.appliesTo(currentRange);
    }

    /**
     * Evaluates the contextual usability condition for this maneuver grant.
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
     * @param grantId maneuver grant identifier, must not be blank
     * @return a new builder
     */
    public static Builder builder(String grantId) {
        return new Builder(grantId);
    }

    /**
     * Creates an optional {@link ManeuverGrant} with the given direction and usage limit.
     *
     * @param grantId   maneuver grant identifier, must not be blank
     * @param direction allowed maneuver direction, must not be null
     * @param usage     usage limit, must not be null
     * @return constructed maneuver grant
     */
    public static ManeuverGrant of(
            String grantId, CombatRangeDirection direction, CombatGrantUsage usage) {
        return builder(grantId).direction(direction).usage(usage).build();
    }

    /**
     * Creates an optional single-use maneuver in either direction.
     *
     * @param grantId maneuver grant identifier, must not be blank
     * @return constructed maneuver grant
     */
    public static ManeuverGrant singleUse(String grantId) {
        return of(grantId, CombatRangeDirection.EITHER, CombatGrantUsage.SINGLE_USE);
    }

    /**
     * Creates an optional once-per-combat maneuver in either direction.
     *
     * @param grantId maneuver grant identifier, must not be blank
     * @return constructed maneuver grant
     */
    public static ManeuverGrant oncePerCombat(String grantId) {
        return of(grantId, CombatRangeDirection.EITHER, CombatGrantUsage.ONCE_PER_COMBAT);
    }

    /**
     * Fluent builder for {@link ManeuverGrant}.
     */
    public static final class Builder {
        private final String grantId;
        private CombatGrantObligation obligation = CombatGrantObligation.OPTIONAL;
        private CombatRangeDirection direction = CombatRangeDirection.EITHER;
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
         * Sets the maneuver range direction.
         *
         * @param direction range direction, must not be null
         * @return this builder
         */
        public Builder direction(CombatRangeDirection direction) {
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
         * Sets the optional blood cost required to activate this maneuver grant.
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
         * Builds the immutable {@link ManeuverGrant}.
         *
         * @return constructed {@link ManeuverGrant}
         */
        public ManeuverGrant build() {
            return new ManeuverGrant(grantId, obligation, direction, usage, usableWhen, bloodCost);
        }
    }
}
