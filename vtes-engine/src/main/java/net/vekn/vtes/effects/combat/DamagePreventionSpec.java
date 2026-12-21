package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.views.CombatView;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Specification describing a damage-prevention capability from a combat card, armor/equipment,
 * or combat effect, including which {@link DamageType}s and {@link DamageSourceKind}s it may prevent.
 *
 * @param grantId           identifier distinguishing this prevention capability, must not be blank
 * @param amount            strictly positive maximum damage points preventable per activation
 * @param allowedTypes      non-empty set of preventable damage types, must not be null
 * @param allowedSources    non-empty set of preventable damage source kinds, must not be null
 * @param duration          lifetime of the underlying prevention effect, must not be null
 * @param usage             activation budget per round or combat, must not be null
 * @param bloodCost         non-negative blood burned by the preventing minion when activating this grant
 * @param initialStrikeOnly {@code true} if this prevention grant applies only during the initial strike pass
 * @param packetMatcher     optional contextual packet filter (e.g., gun strikes only, melee weapon strikes only,
 *                          or opposing minion strike packets only), or {@code null} for no additional filter
 */
public record DamagePreventionSpec(
        String grantId,
        int amount,
        Set<DamageType> allowedTypes,
        Set<DamageSourceKind> allowedSources,
        CombatEffectDuration duration,
        CombatGrantUsage usage,
        int bloodCost,
        boolean initialStrikeOnly,
        PacketMatcher packetMatcher) {

    /**
     * Functional predicate for contextual damage-packet filtering beyond {@link DamageType} and
     * {@link DamageSourceKind} (e.g., gun strikes for {@code Kevlar Vest}, opposing minion's strike
     * for {@code Leather Jacket}, or melee weapon strikes for {@code Bundi}).
     */
    @FunctionalInterface
    public interface PacketMatcher {

        /**
         * Returns {@code true} if {@code packet} is eligible for prevention in {@code combat}.
         *
         * @param game   active game
         * @param combat active combat view
         * @param packet candidate damage packet
         * @return {@code true} when {@code packet} matches
         */
        boolean matches(Game game, CombatView combat, DamagePacket packet);
    }

    /**
     * Backward-compatible 8-argument constructor defaulting {@code packetMatcher} to {@code null}.
     *
     * @param grantId           identifier distinguishing this prevention capability, must not be blank
     * @param amount            strictly positive maximum damage points preventable per activation
     * @param allowedTypes      non-empty set of preventable damage types, must not be null
     * @param allowedSources    non-empty set of preventable damage source kinds, must not be null
     * @param duration          lifetime of the underlying prevention effect, must not be null
     * @param usage             activation budget per round or combat, must not be null
     * @param bloodCost         non-negative blood burned by the preventing minion when activating this grant
     * @param initialStrikeOnly {@code true} if this prevention grant applies only during the initial strike pass
     */
    public DamagePreventionSpec(
            String grantId,
            int amount,
            Set<DamageType> allowedTypes,
            Set<DamageSourceKind> allowedSources,
            CombatEffectDuration duration,
            CombatGrantUsage usage,
            int bloodCost,
            boolean initialStrikeOnly) {
        this(grantId, amount, allowedTypes, allowedSources, duration, usage, bloodCost, initialStrikeOnly, null);
    }

    /**
     * Backward-compatible 6-argument constructor defaulting {@code bloodCost} to {@code 0}
     * and {@code initialStrikeOnly} to {@code false}.
     *
     * @param grantId        identifier distinguishing this prevention capability, must not be blank
     * @param amount         strictly positive maximum damage points preventable per activation
     * @param allowedTypes   non-empty set of preventable damage types, must not be null
     * @param allowedSources non-empty set of preventable damage source kinds, must not be null
     * @param duration       lifetime of the underlying prevention effect, must not be null
     * @param usage          activation budget per round or combat, must not be null
     */
    public DamagePreventionSpec(
            String grantId,
            int amount,
            Set<DamageType> allowedTypes,
            Set<DamageSourceKind> allowedSources,
            CombatEffectDuration duration,
            CombatGrantUsage usage) {
        this(grantId, amount, allowedTypes, allowedSources, duration, usage, 0, false);
    }

    /**
     * Compact constructor validating grant fields and copying sets defensively.
     */
    public DamagePreventionSpec {
        if (grantId == null || grantId.isBlank()) {
            throw new IllegalArgumentException("grantId must not be blank");
        }
        grantId = grantId.trim();
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0, got: " + amount);
        }
        if (bloodCost < 0) {
            throw new IllegalArgumentException("bloodCost must be >= 0, got: " + bloodCost);
        }
        Objects.requireNonNull(allowedTypes, "allowedTypes is null");
        Objects.requireNonNull(allowedSources, "allowedSources is null");
        if (allowedTypes.isEmpty()) {
            throw new IllegalArgumentException("allowedTypes must not be empty");
        }
        if (allowedSources.isEmpty()) {
            throw new IllegalArgumentException("allowedSources must not be empty");
        }
        allowedTypes = Set.copyOf(allowedTypes);
        allowedSources = Set.copyOf(allowedSources);
        Objects.requireNonNull(duration, "duration is null");
        Objects.requireNonNull(usage, "usage is null");
    }

    /**
     * Returns {@code true} if this prevention spec can legally prevent at least 1 remaining point
     * from {@code packet}.
     *
     * @param packet candidate damage packet, may be null
     * @return {@code true} if {@code packet} has remaining damage matching type and source constraints
     */
    public boolean matches(DamagePacket packet) {
        return packet != null
                && packet.remaining() > 0
                && allowedTypes.contains(packet.damageType())
                && allowedSources.contains(packet.sourceKind());
    }

    /**
     * Returns {@code true} if this prevention spec can legally prevent at least 1 remaining point
     * from {@code packet} in the context of {@code combat}, including any contextual
     * {@link #packetMatcher()}.
     *
     * @param game   active game
     * @param combat active combat view
     * @param packet candidate damage packet, may be null
     * @return {@code true} if {@code packet} matches type, source, and contextual constraints
     */
    public boolean matches(Game game, CombatView combat, DamagePacket packet) {
        return matches(packet) && (packetMatcher == null || packetMatcher.matches(game, combat, packet));
    }

    /**
     * Creates a new fluent builder initialized with {@code grantId}.
     *
     * @param grantId prevention grant identifier, must not be blank
     * @return a new builder
     */
    public static Builder builder(String grantId) {
        return new Builder(grantId);
    }

    /**
     * Fluent builder for {@link DamagePreventionSpec}.
     */
    public static final class Builder {
        private final String grantId;
        private int amount = 1;
        private Set<DamageType> allowedTypes = EnumSet.allOf(DamageType.class);
        private Set<DamageSourceKind> allowedSources = EnumSet.allOf(DamageSourceKind.class);
        private CombatEffectDuration duration = CombatEffectDuration.ROUND;
        private CombatGrantUsage usage = CombatGrantUsage.SINGLE_USE;
        private int bloodCost;
        private boolean initialStrikeOnly;
        private PacketMatcher packetMatcher;

        private Builder(String grantId) {
            if (grantId == null || grantId.isBlank()) {
                throw new IllegalArgumentException("grantId must not be blank");
            }
            this.grantId = grantId.trim();
        }

        /**
         * Sets the maximum damage points preventable per activation.
         *
         * @param amount strictly positive prevention amount
         * @return this builder
         */
        public Builder amount(int amount) {
            this.amount = amount;
            return this;
        }

        /**
         * Restricts preventable damage to the given damage types.
         *
         * @param types damage types allowed, must not be null or empty
         * @return this builder
         */
        public Builder allowedTypes(Set<DamageType> types) {
            this.allowedTypes = Objects.requireNonNull(types, "allowedTypes is null");
            return this;
        }

        /**
         * Restricts preventable damage to the given damage types.
         *
         * @param types one or more damage types allowed
         * @return this builder
         */
        public Builder allowedTypes(DamageType... types) {
            Objects.requireNonNull(types, "types is null");
            if (types.length == 0) {
                throw new IllegalArgumentException("At least one DamageType is required");
            }
            EnumSet<DamageType> set = EnumSet.noneOf(DamageType.class);
            for (DamageType type : types) {
                set.add(Objects.requireNonNull(type, "DamageType element is null"));
            }
            this.allowedTypes = set;
            return this;
        }

        /**
         * Restricts preventable damage to the given source kinds.
         *
         * @param sources source kinds allowed, must not be null or empty
         * @return this builder
         */
        public Builder allowedSources(Set<DamageSourceKind> sources) {
            this.allowedSources = Objects.requireNonNull(sources, "allowedSources is null");
            return this;
        }

        /**
         * Restricts preventable damage to the given source kinds.
         *
         * @param sources one or more source kinds allowed
         * @return this builder
         */
        public Builder allowedSources(DamageSourceKind... sources) {
            Objects.requireNonNull(sources, "sources is null");
            if (sources.length == 0) {
                throw new IllegalArgumentException("At least one DamageSourceKind is required");
            }
            EnumSet<DamageSourceKind> set = EnumSet.noneOf(DamageSourceKind.class);
            for (DamageSourceKind source : sources) {
                set.add(Objects.requireNonNull(source, "DamageSourceKind element is null"));
            }
            this.allowedSources = set;
            return this;
        }

        /**
         * Sets the duration of the prevention grant.
         *
         * @param duration duration enum value, must not be null
         * @return this builder
         */
        public Builder duration(CombatEffectDuration duration) {
            this.duration = duration;
            return this;
        }

        /**
         * Sets the activation frequency limit of the prevention grant.
         *
         * @param usage usage enum value, must not be null
         * @return this builder
         */
        public Builder usage(CombatGrantUsage usage) {
            this.usage = usage;
            return this;
        }

        /**
         * Sets the blood burned directly by the preventing minion when activating this grant
         * (not reduced by card play cost modifiers).
         *
         * @param bloodCost non-negative blood cost
         * @return this builder
         */
        public Builder bloodCost(int bloodCost) {
            this.bloodCost = bloodCost;
            return this;
        }

        /**
         * Restricts this prevention grant to damage from the initial strike pass of a round
         * ({@code strikePass == 0}), excluding additional strikes.
         *
         * @param initialStrikeOnly {@code true} to restrict to initial strikes only
         * @return this builder
         */
        public Builder initialStrikeOnly(boolean initialStrikeOnly) {
            this.initialStrikeOnly = initialStrikeOnly;
            return this;
        }

        /**
         * Configures an optional contextual packet matcher predicate.
         *
         * @param packetMatcher contextual predicate, or {@code null} for none
         * @return this builder
         */
        public Builder packetMatcher(PacketMatcher packetMatcher) {
            this.packetMatcher = packetMatcher;
            return this;
        }

        /**
         * Builds the immutable {@link DamagePreventionSpec}.
         *
         * @return constructed {@link DamagePreventionSpec}
         */
        public DamagePreventionSpec build() {
            return new DamagePreventionSpec(
                    grantId, amount, allowedTypes, allowedSources, duration, usage,
                    bloodCost, initialStrikeOnly, packetMatcher);
        }
    }
}
