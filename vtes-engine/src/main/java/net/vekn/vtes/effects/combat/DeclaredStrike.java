package net.vekn.vtes.effects.combat;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.enums.StrikeKind;

/**
 * Immutable serializable representation of a strike declared by a combatant during a strike pass.
 *
 * @param kind                      strike classification, must not be null
 * @param weaponCardId              optional equipped weapon card entity UUID for {@link StrikeKind#WEAPON_STRIKE}
 * @param sourceCardId              optional physical combat card entity UUID backing the strike
 * @param strikeDefinitionId        optional static strike or combat effect definition identifier
 * @param firstStrike               {@code true} if this strike resolves in the First Strike sub-phase
 * @param continueActionAfterCombat {@code true} if resolving Combat Ends should allow the suspended action to continue unblocked
 */
public record DeclaredStrike(
        StrikeKind kind,
        UUID weaponCardId,
        UUID sourceCardId,
        String strikeDefinitionId,
        boolean firstStrike,
        boolean continueActionAfterCombat) {

    /**
     * Compact constructor validating {@code kind} and normalizing blank {@code strikeDefinitionId} to {@code null}.
     */
    public DeclaredStrike {
        Objects.requireNonNull(kind, "StrikeKind is null");
        strikeDefinitionId = (strikeDefinitionId == null || strikeDefinitionId.isBlank())
                ? null
                : strikeDefinitionId.trim();
    }

    /**
     * Returns the optional equipped weapon entity UUID.
     *
     * @return optional weapon card UUID
     */
    public Optional<UUID> optionalWeaponCardId() {
        return Optional.ofNullable(weaponCardId);
    }

    /**
     * Returns the optional source combat card entity UUID.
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
     * Returns {@code true} if this strike is {@link StrikeKind#NONE}.
     *
     * @return {@code true} when no strike is declared
     */
    public boolean isNone() {
        return kind == StrikeKind.NONE;
    }

    /**
     * Encodes this declared strike as a pipe-delimited string for entity attribute serialization.
     *
     * @return encoded strike string
     */
    public String encode() {
        return kind.name()
                + "|" + (weaponCardId != null ? weaponCardId : "")
                + "|" + (sourceCardId != null ? sourceCardId : "")
                + "|" + (strikeDefinitionId != null ? strikeDefinitionId : "")
                + "|" + firstStrike
                + "|" + continueActionAfterCombat;
    }

    /**
     * Decodes a pipe-delimited string produced by {@link #encode()}.
     *
     * @param encoded encoded strike string, must not be null
     * @return decoded {@link DeclaredStrike}
     * @throws NullPointerException     if {@code encoded} is null
     * @throws IllegalArgumentException if the string format or field values are invalid
     */
    public static DeclaredStrike decode(String encoded) {
        Objects.requireNonNull(encoded, "encoded strike is null");
        String[] parts = encoded.split("\\|", -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Malformed DeclaredStrike encoding: '" + encoded + "'");
        }
        StrikeKind kind = StrikeKind.valueOf(parts[0]);
        UUID weapon = parts[1].isBlank() ? null : UUID.fromString(parts[1]);
        UUID source = parts[2].isBlank() ? null : UUID.fromString(parts[2]);
        String defId = parts[3].isBlank() ? null : parts[3];
        boolean firstStrike = Boolean.parseBoolean(parts[4]);
        boolean continueAction = Boolean.parseBoolean(parts[5]);
        return new DeclaredStrike(kind, weapon, source, defId, firstStrike, continueAction);
    }

    /**
     * Returns a standard unarmed close-range hand strike.
     *
     * @return standard {@link StrikeKind#HAND_STRIKE} declaration
     */
    public static DeclaredStrike handStrike() {
        return builder(StrikeKind.HAND_STRIKE).build();
    }

    /**
     * Returns a standard defensive dodge strike.
     *
     * @return standard {@link StrikeKind#DODGE} declaration
     */
    public static DeclaredStrike dodge() {
        return builder(StrikeKind.DODGE).build();
    }

    /**
     * Returns a standard Strike: Combat Ends declaration without continuing the suspended action.
     *
     * @return standard {@link StrikeKind#COMBAT_ENDS} declaration
     */
    public static DeclaredStrike combatEnds() {
        return builder(StrikeKind.COMBAT_ENDS).build();
    }

    /**
     * Returns an automatic no-op strike declaration.
     *
     * @return {@link StrikeKind#NONE} declaration
     */
    public static DeclaredStrike none() {
        return builder(StrikeKind.NONE).build();
    }

    /**
     * Creates a new fluent builder initialized with {@code kind}.
     *
     * @param kind strike classification, must not be null
     * @return a new builder
     */
    public static Builder builder(StrikeKind kind) {
        return new Builder(kind);
    }

    /**
     * Fluent builder for {@link DeclaredStrike}.
     */
    public static final class Builder {
        private final StrikeKind kind;
        private UUID weaponCardId;
        private UUID sourceCardId;
        private String strikeDefinitionId;
        private boolean firstStrike;
        private boolean continueActionAfterCombat;

        private Builder(StrikeKind kind) {
            this.kind = Objects.requireNonNull(kind, "StrikeKind is null");
        }

        /**
         * Sets the equipped weapon card UUID.
         *
         * @param weaponCardId weapon entity UUID, may be null
         * @return this builder
         */
        public Builder weaponCardId(UUID weaponCardId) {
            this.weaponCardId = weaponCardId;
            return this;
        }

        /**
         * Sets the physical source combat card UUID.
         *
         * @param sourceCardId source card entity UUID, may be null
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the static strike or combat effect definition ID.
         *
         * @param strikeDefinitionId static definition ID, may be null
         * @return this builder
         */
        public Builder strikeDefinitionId(String strikeDefinitionId) {
            this.strikeDefinitionId = strikeDefinitionId;
            return this;
        }

        /**
         * Sets whether this strike has First Strike timing priority.
         *
         * @param firstStrike {@code true} if resolved during First Strike
         * @return this builder
         */
        public Builder firstStrike(boolean firstStrike) {
            this.firstStrike = firstStrike;
            return this;
        }

        /**
         * Sets whether resolving Combat Ends resumes the suspended parent action unblocked.
         *
         * @param continueActionAfterCombat {@code true} to resume parent action unblocked
         * @return this builder
         */
        public Builder continueActionAfterCombat(boolean continueActionAfterCombat) {
            this.continueActionAfterCombat = continueActionAfterCombat;
            return this;
        }

        /**
         * Builds the immutable {@link DeclaredStrike}.
         *
         * @return constructed {@link DeclaredStrike}
         */
        public DeclaredStrike build() {
            return new DeclaredStrike(
                    kind,
                    weaponCardId,
                    sourceCardId,
                    strikeDefinitionId,
                    firstStrike,
                    continueActionAfterCombat);
        }
    }
}
