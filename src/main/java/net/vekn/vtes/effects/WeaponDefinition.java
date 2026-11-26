package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable definition describing a weapon card's combat capabilities, including its dynamic
 * {@link StrikeDefinition}, optional/mandatory maneuver and press grants, per-round additional
 * strikes, and once-per-round usage restriction.
 */
public final class WeaponDefinition {

    /**
     * Broad weapon classification used for card requirements and weapon-type restrictions.
     */
    public enum WeaponType {
        /**
         * Close-range hand-to-hand weapon (e.g. Ivory Bow, Weighted Walking Stick).
         */
        MELEE,

        /**
         * Firearm or ranged weapon (e.g. .44 Magnum, AK-47, Assault Rifle).
         */
        RANGED,

        /**
         * Any other weapon classification.
         */
        OTHER
    }

    private final WeaponType weaponType;
    private final StrikeDefinition strike;
    private final List<ManeuverGrant> maneuverGrants;
    private final List<PressGrant> pressGrants;
    private final int additionalStrikes;
    private final boolean oncePerRound;

    private WeaponDefinition(
            WeaponType weaponType,
            StrikeDefinition strike,
            List<ManeuverGrant> maneuverGrants,
            List<PressGrant> pressGrants,
            int additionalStrikes,
            boolean oncePerRound) {
        this.weaponType = weaponType;
        this.strike = strike;
        this.maneuverGrants = maneuverGrants;
        this.pressGrants = pressGrants;
        this.additionalStrikes = additionalStrikes;
        this.oncePerRound = oncePerRound;
    }

    /**
     * Returns the classification of this weapon.
     *
     * @return weapon type
     */
    public WeaponType weaponType() {
        return weaponType;
    }

    /**
     * Returns the strike definition executed when striking with this weapon.
     *
     * @return weapon strike definition
     */
    public StrikeDefinition strike() {
        return strike;
    }

    /**
     * Returns maneuver grants provided while this weapon is equipped and in play.
     *
     * @return unmodifiable list of maneuver grants
     */
    public List<ManeuverGrant> maneuverGrants() {
        return maneuverGrants;
    }

    /**
     * Returns press grants provided while this weapon is equipped and in play.
     *
     * @return unmodifiable list of press grants
     */
    public List<PressGrant> pressGrants() {
        return pressGrants;
    }

    /**
     * Returns the number of extra additional strikes granted when using this weapon.
     *
     * @return non-negative additional strikes count
     */
    public int additionalStrikes() {
        return additionalStrikes;
    }

    /**
     * Returns {@code true} if standard VTES "one strike per round per weapon" applies to this weapon.
     *
     * @return {@code true} when limited to once per round
     */
    public boolean oncePerRound() {
        return oncePerRound;
    }

    /**
     * Creates a new fluent builder initialized with the weapon's primary {@link StrikeDefinition}.
     *
     * @param strike primary strike definition, must not be null
     * @return a new builder
     */
    public static Builder builder(StrikeDefinition strike) {
        return new Builder(strike);
    }

    /**
     * Fluent builder for {@link WeaponDefinition}.
     */
    public static final class Builder {
        private WeaponType weaponType = WeaponType.OTHER;
        private final StrikeDefinition strike;
        private final List<ManeuverGrant> maneuverGrants = new ArrayList<>();
        private final List<PressGrant> pressGrants = new ArrayList<>();
        private int additionalStrikes;
        private boolean oncePerRound = true;

        private Builder(StrikeDefinition strike) {
            this.strike = Objects.requireNonNull(strike, "StrikeDefinition is null");
        }

        /**
         * Sets the weapon classification.
         *
         * @param weaponType weapon classification, must not be null
         * @return this builder
         */
        public Builder weaponType(WeaponType weaponType) {
            this.weaponType = Objects.requireNonNull(weaponType, "WeaponType is null");
            return this;
        }

        /**
         * Appends a maneuver grant provided by this weapon.
         *
         * @param grant maneuver grant, must not be null
         * @return this builder
         */
        public Builder maneuverGrant(ManeuverGrant grant) {
            this.maneuverGrants.add(Objects.requireNonNull(grant, "ManeuverGrant is null"));
            return this;
        }

        /**
         * Appends a press grant provided by this weapon.
         *
         * @param grant press grant, must not be null
         * @return this builder
         */
        public Builder pressGrant(PressGrant grant) {
            this.pressGrants.add(Objects.requireNonNull(grant, "PressGrant is null"));
            return this;
        }

        /**
         * Sets the non-negative number of extra additional strikes granted by this weapon.
         *
         * @param additionalStrikes non-negative additional strike count
         * @return this builder
         * @throws IllegalArgumentException if {@code additionalStrikes < 0}
         */
        public Builder additionalStrikes(int additionalStrikes) {
            if (additionalStrikes < 0) {
                throw new IllegalArgumentException(
                        "additionalStrikes must be >= 0, got: " + additionalStrikes);
            }
            this.additionalStrikes = additionalStrikes;
            return this;
        }

        /**
         * Configures whether this weapon enforces once-per-round usage restriction.
         *
         * @param oncePerRound {@code true} if restricted to one strike per round
         * @return this builder
         */
        public Builder oncePerRound(boolean oncePerRound) {
            this.oncePerRound = oncePerRound;
            return this;
        }

        /**
         * Builds the immutable {@link WeaponDefinition}.
         *
         * @return constructed {@link WeaponDefinition}
         */
        public WeaponDefinition build() {
            return new WeaponDefinition(
                    weaponType,
                    strike,
                    List.copyOf(maneuverGrants),
                    List.copyOf(pressGrants),
                    additionalStrikes,
                    oncePerRound);
        }
    }
}
