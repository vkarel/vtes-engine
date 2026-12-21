package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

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
    private final boolean oncePerCombat;
    private final int minRound;
    private final boolean limitedAdditionalStrikeWithSelf;
    private final int limitedAdditionalStrikes;
    private final boolean pressRequiresStrike;
    private final BiPredicate<Game, View> usableBy;

    private WeaponDefinition(
            WeaponType weaponType,
            StrikeDefinition strike,
            List<ManeuverGrant> maneuverGrants,
            List<PressGrant> pressGrants,
            int additionalStrikes,
            boolean oncePerRound,
            boolean oncePerCombat,
            int minRound,
            boolean limitedAdditionalStrikeWithSelf,
            int limitedAdditionalStrikes,
            boolean pressRequiresStrike,
            BiPredicate<Game, View> usableBy) {
        this.weaponType = weaponType;
        this.strike = strike;
        this.maneuverGrants = maneuverGrants;
        this.pressGrants = pressGrants;
        this.additionalStrikes = additionalStrikes;
        this.oncePerRound = oncePerRound;
        this.oncePerCombat = oncePerCombat;
        this.minRound = minRound;
        this.limitedAdditionalStrikeWithSelf = limitedAdditionalStrikeWithSelf;
        this.limitedAdditionalStrikes = limitedAdditionalStrikes;
        this.pressRequiresStrike = pressRequiresStrike;
        this.usableBy = usableBy;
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
     * Returns {@code true} if this weapon can be used to strike only once per combat
     * (e.g. {@code Brass Knuckles}, {@code Chainsaw}, {@code Sawed-Off Shotgun}).
     *
     * @return {@code true} when limited to once per combat
     */
    public boolean oncePerCombat() {
        return oncePerCombat;
    }

    /**
     * Returns the minimum combat round number in which this weapon may be used to strike
     * (defaults to {@code 1}; e.g. {@code 2} for {@code RPG Launcher}).
     *
     * @return minimum combat round (1-based)
     */
    public int minRound() {
        return minRound;
    }

    /**
     * Returns {@code true} if striking with this weapon grants a limited additional strike
     * restricted to striking with this same weapon (e.g. {@code AK-47}, {@code Kpist m/45}).
     *
     * @return {@code true} when granting a self-restricted limited additional strike
     */
    public boolean limitedAdditionalStrikeWithSelf() {
        return limitedAdditionalStrikeWithSelf;
    }

    /**
     * Returns the number of limited additional strikes granted when using this weapon
     * (e.g. {@code 1} for {@code Sword of Judgment}).
     *
     * @return non-negative limited additional strikes count
     */
    public int limitedAdditionalStrikes() {
        return limitedAdditionalStrikes;
    }

    /**
     * Returns {@code true} if {@link #pressGrants()} on this weapon are only available after the
     * bearer has actually used this weapon to strike in the current round (e.g., {@code Righteous Blade}).
     *
     * @return {@code true} when press grants require striking with this weapon
     */
    public boolean pressRequiresStrike() {
        return pressRequiresStrike;
    }

    /**
     * Returns {@code true} if {@code bearer} satisfies any printed bearer-usage restriction on
     * this weapon (e.g. {@code "Only usable by a Brujah antitribu."} on {@code Sword of Judgment}
     * per {@code [ANK 20180719-3]}).
     *
     * @param game   active game
     * @param bearer candidate weapon bearer, may be null
     * @return {@code true} when {@code bearer} may use this weapon
     */
    public boolean isUsableBy(Game game, View bearer) {
        return usableBy == null || (bearer != null && usableBy.test(game, bearer));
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
        private boolean oncePerRound;
        private boolean oncePerCombat;
        private int minRound = 1;
        private boolean limitedAdditionalStrikeWithSelf;
        private int limitedAdditionalStrikes;
        private boolean pressRequiresStrike;
        private BiPredicate<Game, View> usableBy;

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
         * Configures whether this weapon is restricted to a single strike per combat.
         *
         * @param oncePerCombat {@code true} if restricted to once per combat
         * @return this builder
         */
        public Builder oncePerCombat(boolean oncePerCombat) {
            this.oncePerCombat = oncePerCombat;
            return this;
        }

        /**
         * Sets the minimum 1-based combat round in which this weapon may strike.
         *
         * @param minRound minimum combat round (must be {@code >= 1})
         * @return this builder
         * @throws IllegalArgumentException if {@code minRound < 1}
         */
        public Builder minRound(int minRound) {
            if (minRound < 1) {
                throw new IllegalArgumentException("minRound must be >= 1, got: " + minRound);
            }
            this.minRound = minRound;
            return this;
        }

        /**
         * Configures whether striking with this weapon grants a limited additional strike
         * usable only to strike with this weapon again.
         *
         * @param limitedAdditionalStrikeWithSelf {@code true} to enable
         * @return this builder
         */
        public Builder limitedAdditionalStrikeWithSelf(boolean limitedAdditionalStrikeWithSelf) {
            this.limitedAdditionalStrikeWithSelf = limitedAdditionalStrikeWithSelf;
            return this;
        }

        /**
         * Sets the number of limited additional strikes granted by this weapon.
         *
         * @param limitedAdditionalStrikes non-negative count
         * @return this builder
         * @throws IllegalArgumentException if {@code limitedAdditionalStrikes < 0}
         */
        public Builder limitedAdditionalStrikes(int limitedAdditionalStrikes) {
            if (limitedAdditionalStrikes < 0) {
                throw new IllegalArgumentException(
                        "limitedAdditionalStrikes must be >= 0, got: " + limitedAdditionalStrikes);
            }
            this.limitedAdditionalStrikes = limitedAdditionalStrikes;
            return this;
        }

        /**
         * Configures whether {@link #pressGrants()} on this weapon require the bearer to have
         * struck with this weapon in the current round before using the press.
         *
         * @param pressRequiresStrike {@code true} to gate press grants on striking with this weapon
         * @return this builder
         */
        public Builder pressRequiresStrike(boolean pressRequiresStrike) {
            this.pressRequiresStrike = pressRequiresStrike;
            return this;
        }

        /**
         * Restricts weapon usage (strikes, maneuvers, presses) to bearers satisfying {@code usableBy}
         * (e.g., {@code "Only usable by a Brujah antitribu."}).
         *
         * @param usableBy bearer-usability predicate, or {@code null} for unrestricted
         * @return this builder
         */
        public Builder usableBy(BiPredicate<Game, View> usableBy) {
            this.usableBy = usableBy;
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
                    oncePerRound,
                    oncePerCombat,
                    minRound,
                    limitedAdditionalStrikeWithSelf,
                    limitedAdditionalStrikes,
                    pressRequiresStrike,
                    usableBy);
        }
    }
}
