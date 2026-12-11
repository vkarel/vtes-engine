package net.vekn.vtes.effects.combat;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.StrikeKind;

/**
 * Candidate strike option presented for validation against active {@code StrikeRestrictionPredicate}s
 * and range rules when a combatant declares a strike in {@code CHOOSE_STRIKES}.
 *
 * @param kind               strike classification, must not be null
 * @param strikeDefinitionId optional static strike or effect definition ID
 * @param weaponCardId       optional equipped weapon card entity UUID
 * @param sourceCardId       optional physical card entity UUID backing a card strike
 * @param firstStrike        {@code true} if the candidate carries First Strike timing
 * @param allowedRanges      non-empty set of {@link CombatRange}s at which this strike may be declared
 */
public record StrikeCandidate(
        StrikeKind kind,
        String strikeDefinitionId,
        UUID weaponCardId,
        UUID sourceCardId,
        boolean firstStrike,
        Set<CombatRange> allowedRanges) {

    /**
     * Compact constructor validating kind and non-empty {@code allowedRanges}.
     */
    public StrikeCandidate {
        Objects.requireNonNull(kind, "StrikeKind is null");
        Objects.requireNonNull(allowedRanges, "allowedRanges is null");
        if (allowedRanges.isEmpty()) {
            throw new IllegalArgumentException("allowedRanges must not be empty");
        }
        allowedRanges = Set.copyOf(allowedRanges);
        strikeDefinitionId = (strikeDefinitionId == null || strikeDefinitionId.isBlank())
                ? null
                : strikeDefinitionId.trim();
    }

    /**
     * Returns {@code true} if this strike candidate may legally be declared at {@code range}.
     *
     * @param range current round engagement range, may be null
     * @return {@code true} if {@code range} is permitted
     */
    public boolean usableAt(CombatRange range) {
        return range != null && allowedRanges.contains(range);
    }

    /**
     * Returns {@code true} if this candidate represents an equipped weapon strike.
     *
     * @return {@code true} when {@code kind == StrikeKind.WEAPON_STRIKE}
     */
    public boolean isWeapon() {
        return kind == StrikeKind.WEAPON_STRIKE;
    }

    /**
     * Returns {@code true} if this candidate originates from a playable combat card in hand.
     *
     * @return {@code true} when {@code sourceCardId != null}
     */
    public boolean isCardStrike() {
        return sourceCardId != null;
    }

    /**
     * Returns the optional equipped weapon card UUID.
     *
     * @return optional weapon UUID
     */
    public Optional<UUID> optionalWeaponCardId() {
        return Optional.ofNullable(weaponCardId);
    }

    /**
     * Returns the optional source combat card UUID.
     *
     * @return optional source card UUID
     */
    public Optional<UUID> optionalSourceCardId() {
        return Optional.ofNullable(sourceCardId);
    }

    /**
     * Returns the optional static strike definition identifier.
     *
     * @return optional strike definition ID
     */
    public Optional<String> optionalStrikeDefinitionId() {
        return Optional.ofNullable(strikeDefinitionId);
    }

    /**
     * Creates a new fluent builder initialized for {@code kind} with standard default range rules.
     *
     * @param kind strike classification, must not be null
     * @return a new builder
     */
    public static Builder builder(StrikeKind kind) {
        return new Builder(kind);
    }

    /**
     * Fluent builder for {@link StrikeCandidate}.
     */
    public static final class Builder {
        private final StrikeKind kind;
        private String strikeDefinitionId;
        private UUID weaponCardId;
        private UUID sourceCardId;
        private boolean firstStrike;
        private Set<CombatRange> allowedRanges;

        private Builder(StrikeKind kind) {
            this.kind = Objects.requireNonNull(kind, "StrikeKind is null");
            this.allowedRanges = switch (kind) {
                case HAND_STRIKE -> EnumSet.of(CombatRange.CLOSE);
                case DODGE, COMBAT_ENDS, NONE -> EnumSet.allOf(CombatRange.class);
                case WEAPON_STRIKE, SPECIAL -> EnumSet.of(CombatRange.CLOSE);
            };
        }

        /**
         * Sets the optional static strike definition identifier.
         *
         * @param strikeDefinitionId static definition ID, may be null
         * @return this builder
         */
        public Builder strikeDefinitionId(String strikeDefinitionId) {
            this.strikeDefinitionId = strikeDefinitionId;
            return this;
        }

        /**
         * Sets the equipped weapon entity UUID.
         *
         * @param weaponCardId weapon card UUID, may be null
         * @return this builder
         */
        public Builder weaponCardId(UUID weaponCardId) {
            this.weaponCardId = weaponCardId;
            return this;
        }

        /**
         * Sets the source combat card entity UUID.
         *
         * @param sourceCardId source card UUID, may be null
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets whether this strike candidate has First Strike timing priority.
         *
         * @param firstStrike {@code true} if resolved during First Strike
         * @return this builder
         */
        public Builder firstStrike(boolean firstStrike) {
            this.firstStrike = firstStrike;
            return this;
        }

        /**
         * Sets the permitted combat ranges for this candidate.
         *
         * @param allowedRanges non-empty set of allowed ranges, must not be null
         * @return this builder
         */
        public Builder allowedRanges(Set<CombatRange> allowedRanges) {
            this.allowedRanges = Objects.requireNonNull(allowedRanges, "allowedRanges is null");
            return this;
        }

        /**
         * Sets the permitted combat ranges for this candidate.
         *
         * @param ranges one or more allowed ranges
         * @return this builder
         */
        public Builder allowedRanges(CombatRange... ranges) {
            Objects.requireNonNull(ranges, "ranges is null");
            if (ranges.length == 0) {
                throw new IllegalArgumentException("At least one CombatRange is required");
            }
            EnumSet<CombatRange> set = EnumSet.noneOf(CombatRange.class);
            for (CombatRange range : ranges) {
                set.add(Objects.requireNonNull(range, "CombatRange element is null"));
            }
            this.allowedRanges = set;
            return this;
        }

        /**
         * Builds the immutable {@link StrikeCandidate}.
         *
         * @return constructed {@link StrikeCandidate}
         */
        public StrikeCandidate build() {
            return new StrikeCandidate(
                    kind,
                    strikeDefinitionId,
                    weaponCardId,
                    sourceCardId,
                    firstStrike,
                    allowedRanges);
        }
    }
}
