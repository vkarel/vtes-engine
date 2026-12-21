package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

import java.util.*;

/**
 * Static definition describing a combat strike's classification, legal ranges, First Strike
 * timing, and dynamic resolution behavior with runtime access to both the striking minion and
 * the backing source view (weapon, combat card, or combat effect).
 */
public final class StrikeDefinition {
    private static final StrikeDefinition HAND_STRIKE = builder("hand-strike", StrikeKind.HAND_STRIKE)
            .allowedRanges(CombatRange.CLOSE)
            .bonusDamage(0)
            .damageType(DamageType.NORMAL)
            .resolver((game, combat, striker, source, declared, opposing) -> {
                if (opposing.kind() == StrikeKind.DODGE) {
                    return;
                }
                int amount = Math.max(0, combat.effectiveStrength(striker.id())
                        + combat.handStrikeDamageBonus(striker.id()));
                if (amount <= 0) {
                    return;
                }
                UUID target = combat.opposingMinionId(striker.id());
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .targetMinionId(target)
                        .sourceKind(DamageSourceKind.MINION)
                        .sourceEntityId(striker.id())
                        .damageType(combat.handStrikeDamageType(striker.id()))
                        .initialAmount(amount)
                        .build());
            })
            .build();

    /**
     * Functional strategy resolving a declared strike into damage packets and/or combat effects.
     */
    @FunctionalInterface
    public interface StrikeResolver {

        /**
         * Resolves {@code declared} struck by {@code striker} using backing {@code source} against
         * {@code opposing} within {@code combat}.
         *
         * @param game     the current game instance
         * @param combat   the active combat view
         * @param striker  the striking combatant view (vampire, ally, or Imbued)
         * @param source   the backing weapon, combat card, or effect view (may be {@code null} for hand strike)
         * @param declared the strike declared by {@code striker}
         * @param opposing the opposing combatant's declared strike
         */
        void resolve(
                Game game,
                CombatView combat,
                View striker,
                View source,
                DeclaredStrike declared,
                DeclaredStrike opposing);
    }

    private final String id;
    private final StrikeKind kind;
    private final Set<CombatRange> allowedRanges;
    private final boolean firstStrike;
    private final Integer bonusDamage;
    private final Integer fixedDamage;
    private final DamageType damageType;
    private final boolean undodgeable;
    private final boolean fortitudeUnpreventable;
    private final boolean continueActionAfterCombat;
    private final StrikeResolver resolver;

    private StrikeDefinition(
            String id,
            StrikeKind kind,
            Set<CombatRange> allowedRanges,
            boolean firstStrike,
            Integer bonusDamage,
            Integer fixedDamage,
            DamageType damageType,
            boolean undodgeable,
            boolean fortitudeUnpreventable,
            boolean continueActionAfterCombat,
            StrikeResolver resolver) {
        this.id = id;
        this.kind = kind;
        this.allowedRanges = allowedRanges;
        this.firstStrike = firstStrike;
        this.bonusDamage = bonusDamage;
        this.fixedDamage = fixedDamage;
        this.damageType = damageType;
        this.undodgeable = undodgeable;
        this.fortitudeUnpreventable = fortitudeUnpreventable;
        this.continueActionAfterCombat = continueActionAfterCombat;
        this.resolver = resolver;
    }

    /**
     * Returns the unique identifier of this strike definition.
     *
     * @return strike definition identifier
     */
    public String id() {
        return id;
    }

    /**
     * Returns the {@link StrikeKind} classification of this strike.
     *
     * @return strike kind
     */
    public StrikeKind kind() {
        return kind;
    }

    /**
     * Returns the unmodifiable set of {@link CombatRange}s at which this strike may be declared.
     *
     * @return allowed combat ranges
     */
    public Set<CombatRange> allowedRanges() {
        return allowedRanges;
    }

    /**
     * Returns {@code true} if this strike resolves during the First Strike sub-phase.
     *
     * @return {@code true} when first strike
     */
    public boolean firstStrike() {
        return firstStrike;
    }

    /**
     * Returns the optional additive damage bonus above the striking minion's effective strength,
     * when this strike deals strength-based damage.
     *
     * @return optional strength damage bonus
     */
    public OptionalInt bonusDamage() {
        return bonusDamage != null ? OptionalInt.of(bonusDamage) : OptionalInt.empty();
    }

    /**
     * Returns the optional fixed damage amount dealt by this strike, when defined.
     *
     * @return optional fixed damage amount
     */
    public OptionalInt fixedDamage() {
        return fixedDamage != null ? OptionalInt.of(fixedDamage) : OptionalInt.empty();
    }

    /**
     * Returns the optional {@link DamageType} inflicted by this strike.
     *
     * @return optional damage type
     */
    public Optional<DamageType> damageType() {
        return Optional.ofNullable(damageType);
    }

    /**
     * Returns {@code true} if this strike cannot be dodged.
     *
     * @return {@code true} when undodgeable
     */
    public boolean undodgeable() {
        return undodgeable;
    }

    /**
     * Returns {@code true} if damage dealt by this strike cannot be prevented by cards requiring Fortitude.
     *
     * @return {@code true} when Fortitude-unpreventable
     */
    public boolean fortitudeUnpreventable() {
        return fortitudeUnpreventable;
    }

    /**
     * Returns {@code true} if resolving this {@code Combat Ends} strike resumes
     * the suspended parent action as if unblocked.
     *
     * @return {@code true} when the suspended action continues after combat
     */
    public boolean continueActionAfterCombat() {
        return continueActionAfterCombat;
    }

    /**
     * Returns the strike resolution strategy.
     *
     * @return strike resolver callback
     */
    public StrikeResolver resolver() {
        return resolver;
    }

    /**
     * Returns {@code true} if this strike may be used at {@code range}.
     *
     * @param range engagement range to test, may be null
     * @return {@code true} if allowed at {@code range}
     */
    public boolean usableAt(CombatRange range) {
        return range != null && allowedRanges.contains(range);
    }

    /**
     * Executes this strike definition's resolution logic.
     *
     * @param game     the current game instance, must not be null
     * @param combat   the active combat view, must not be null
     * @param striker  the striking combatant view (vampire, ally, or Imbued), must not be null
     * @param source   the backing source view (weapon or card), may be null
     * @param declared this combatant's declared strike, must not be null
     * @param opposing the opposing combatant's declared strike, must not be null
     */
    public void resolve(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(combat, "CombatView is null");
        Objects.requireNonNull(striker, "striker is null");
        Objects.requireNonNull(declared, "declared is null");
        Objects.requireNonNull(opposing, "opposing is null");
        resolver.resolve(game, combat, striker, source, declared, opposing);
    }

    /**
     * Returns the standard unarmed close-range {@link StrikeKind#HAND_STRIKE} definition using
     * {@link CombatView#effectiveStrength(UUID)} as base normal damage.
     *
     * @return standard hand strike definition
     */
    public static StrikeDefinition handStrike() {
        return HAND_STRIKE;
    }

    /**
     * Creates a strike definition dealing a fixed {@code amount} of {@code damageType} damage
     * unless the opposing minion declared {@link StrikeKind#DODGE}.
     *
     * @param id          strike definition identifier, must not be blank
     * @param kind        strike kind, must not be null
     * @param amount      damage amount (must be {@code >= 0})
     * @param damageType  damage type ({@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED}), must not be null
     * @param ranges      allowed combat ranges, must not be null or empty
     * @param firstStrike {@code true} if resolved during First Strike
     * @return immutable fixed-damage {@link StrikeDefinition}
     */
    public static StrikeDefinition fixedDamage(
            String id,
            StrikeKind kind,
            int amount,
            DamageType damageType,
            Set<CombatRange> ranges,
            boolean firstStrike) {
        return fixedDamage(id, kind, amount, damageType, ranges, firstStrike, false);
    }

    /**
     * Creates a strike definition dealing a fixed {@code amount} of {@code damageType} damage
     * unless the opposing minion declared {@link StrikeKind#DODGE}.
     *
     * @param id                     strike definition identifier, must not be blank
     * @param kind                   strike kind, must not be null
     * @param amount                 damage amount (must be {@code >= 0})
     * @param damageType             damage type ({@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED}), must not be null
     * @param ranges                 allowed combat ranges, must not be null or empty
     * @param firstStrike            {@code true} if resolved during First Strike
     * @param fortitudeUnpreventable {@code true} if damage cannot be prevented by cards requiring Fortitude
     * @return immutable fixed-damage {@link StrikeDefinition}
     */
    public static StrikeDefinition fixedDamage(
            String id,
            StrikeKind kind,
            int amount,
            DamageType damageType,
            Set<CombatRange> ranges,
            boolean firstStrike,
            boolean fortitudeUnpreventable) {
        if (amount < 0) {
            throw new IllegalArgumentException("damage amount must be >= 0, got: " + amount);
        }
        Objects.requireNonNull(damageType, "DamageType is null");
        return builder(id, kind)
                .allowedRanges(ranges)
                .firstStrike(firstStrike)
                .fixedDamage(amount)
                .damageType(damageType)
                .fortitudeUnpreventable(fortitudeUnpreventable)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE || amount <= 0) {
                        return;
                    }
                    UUID target = combat.opposingMinionId(striker.id());
                    String cardId = source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null;
                    DamageType effectiveType = (kind == StrikeKind.HAND_STRIKE && damageType == DamageType.NORMAL)
                            ? combat.handStrikeDamageType(striker.id())
                            : damageType;
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(target)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(cardId)
                            .damageType(effectiveType)
                            .initialAmount(amount)
                            .fortitudeUnpreventable(fortitudeUnpreventable)
                            .fromHandStrike(kind == StrikeKind.HAND_STRIKE)
                            .build());
                })
                .build();
    }

    /**
     * Creates a close-range {@link StrikeKind#WEAPON_STRIKE} definition dynamically dealing
     * {@code combat.effectiveStrength(striker.id()) + bonusDamage} damage (clamped {@code >= 0}).
     *
     * @param id          strike definition identifier, must not be blank
     * @param bonusDamage additive melee damage bonus above minion strength
     * @param damageType  damage type, must not be null
     * @param firstStrike {@code true} if resolved during First Strike
     * @return immutable strength-based melee {@link StrikeDefinition}
     */
    public static StrikeDefinition meleeBonus(
            String id,
            int bonusDamage,
            DamageType damageType,
            boolean firstStrike) {
        return strengthBonus(id, StrikeKind.WEAPON_STRIKE, bonusDamage, damageType, firstStrike, false, false);
    }

    /**
     * Creates a close-range {@link StrikeKind#HAND_STRIKE} definition dynamically dealing
     * {@code combat.effectiveStrength(striker.id()) + bonusDamage} damage (clamped {@code >= 0}).
     *
     * @param id          strike definition identifier, must not be blank
     * @param bonusDamage additive hand-strike damage bonus above minion strength
     * @param damageType  damage type, must not be null
     * @param firstStrike {@code true} if resolved during First Strike
     * @return immutable strength-based hand {@link StrikeDefinition}
     */
    public static StrikeDefinition handStrikeBonus(
            String id,
            int bonusDamage,
            DamageType damageType,
            boolean firstStrike) {
        return handStrikeBonus(id, bonusDamage, damageType, firstStrike, false, false);
    }

    /**
     * Creates a close-range {@link StrikeKind#HAND_STRIKE} definition dynamically dealing
     * {@code combat.effectiveStrength(striker.id()) + bonusDamage} damage (clamped {@code >= 0}),
     * with configurable undodgeable and Fortitude-unpreventable flags.
     *
     * @param id                     strike definition identifier, must not be blank
     * @param bonusDamage            additive hand-strike damage bonus above minion strength
     * @param damageType             damage type, must not be null
     * @param firstStrike            {@code true} if resolved during First Strike
     * @param undodgeable            {@code true} if this strike cannot be dodged
     * @param fortitudeUnpreventable {@code true} if damage cannot be prevented by cards requiring Fortitude
     * @return immutable strength-based hand {@link StrikeDefinition}
     */
    public static StrikeDefinition handStrikeBonus(
            String id,
            int bonusDamage,
            DamageType damageType,
            boolean firstStrike,
            boolean undodgeable,
            boolean fortitudeUnpreventable) {
        return strengthBonus(
                id,
                StrikeKind.HAND_STRIKE,
                bonusDamage,
                damageType,
                firstStrike,
                undodgeable,
                fortitudeUnpreventable);
    }

    private static StrikeDefinition strengthBonus(
            String id,
            StrikeKind kind,
            int bonusDamage,
            DamageType damageType,
            boolean firstStrike,
            boolean undodgeable,
            boolean fortitudeUnpreventable) {
        Objects.requireNonNull(damageType, "DamageType is null");
        return builder(id, kind)
                .allowedRanges(CombatRange.CLOSE)
                .firstStrike(firstStrike)
                .bonusDamage(bonusDamage)
                .damageType(damageType)
                .undodgeable(undodgeable)
                .fortitudeUnpreventable(fortitudeUnpreventable)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int handBonus = kind == StrikeKind.HAND_STRIKE ? combat.handStrikeDamageBonus(striker.id()) : 0;
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + bonusDamage + handBonus);
                    if (amount <= 0) {
                        return;
                    }
                    UUID target = combat.opposingMinionId(striker.id());
                    String cardId = source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null;
                    DamageType effectiveType = (kind == StrikeKind.HAND_STRIKE && damageType == DamageType.NORMAL)
                            ? combat.handStrikeDamageType(striker.id())
                            : damageType;
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(target)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(cardId)
                            .damageType(effectiveType)
                            .initialAmount(amount)
                            .fortitudeUnpreventable(fortitudeUnpreventable)
                            .fromHandStrike(kind == StrikeKind.HAND_STRIKE)
                            .build());
                })
                .build();
    }

    /**
     * Creates a new fluent builder for constructing a {@link StrikeDefinition}.
     *
     * @param id   strike definition identifier, must not be blank
     * @param kind strike classification, must not be null
     * @return a new builder
     */
    public static Builder builder(String id, StrikeKind kind) {
        return new Builder(id, kind);
    }

    /**
     * Fluent builder for {@link StrikeDefinition}.
     */
    public static final class Builder {
        private final String id;
        private final StrikeKind kind;
        private Set<CombatRange> allowedRanges = EnumSet.of(CombatRange.CLOSE);
        private boolean firstStrike;
        private Integer bonusDamage;
        private Integer fixedDamage;
        private DamageType damageType;
        private boolean undodgeable;
        private boolean fortitudeUnpreventable;
        private boolean continueActionAfterCombat;
        private StrikeResolver resolver = (game, combat, striker, source, declared, opposing) -> {
        };

        private Builder(String id, StrikeKind kind) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("StrikeDefinition ID must not be blank");
            }
            this.id = id.trim();
            this.kind = Objects.requireNonNull(kind, "StrikeKind is null");
        }

        /**
         * Sets the allowed combat ranges from an existing set.
         *
         * @param allowedRanges non-empty set of ranges, must not be null
         * @return this builder
         */
        public Builder allowedRanges(Set<CombatRange> allowedRanges) {
            Objects.requireNonNull(allowedRanges, "allowedRanges is null");
            if (allowedRanges.isEmpty()) {
                throw new IllegalArgumentException("allowedRanges must not be empty");
            }
            this.allowedRanges = Set.copyOf(allowedRanges);
            return this;
        }

        /**
         * Sets the allowed combat ranges.
         *
         * @param ranges one or more permitted ranges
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
            this.allowedRanges = Set.copyOf(set);
            return this;
        }

        /**
         * Sets whether this strike resolves in the First Strike sub-phase.
         *
         * @param firstStrike {@code true} for First Strike timing
         * @return this builder
         */
        public Builder firstStrike(boolean firstStrike) {
            this.firstStrike = firstStrike;
            return this;
        }

        /**
         * Sets the additive damage bonus above effective strength for strength-based strikes.
         *
         * @param bonusDamage strength damage bonus
         * @return this builder
         */
        public Builder bonusDamage(int bonusDamage) {
            this.bonusDamage = bonusDamage;
            return this;
        }

        /**
         * Sets the fixed damage amount dealt by this strike.
         *
         * @param fixedDamage fixed damage amount
         * @return this builder
         */
        public Builder fixedDamage(int fixedDamage) {
            this.fixedDamage = fixedDamage;
            return this;
        }

        /**
         * Sets the {@link DamageType} inflicted by this strike.
         *
         * @param damageType damage type, may be null
         * @return this builder
         */
        public Builder damageType(DamageType damageType) {
            this.damageType = damageType;
            return this;
        }

        /**
         * Sets whether this strike cannot be dodged.
         *
         * @param undodgeable {@code true} when undodgeable
         * @return this builder
         */
        public Builder undodgeable(boolean undodgeable) {
            this.undodgeable = undodgeable;
            return this;
        }

        /**
         * Sets whether damage from this strike cannot be prevented by cards requiring Fortitude.
         *
         * @param fortitudeUnpreventable {@code true} when Fortitude-unpreventable
         * @return this builder
         */
        public Builder fortitudeUnpreventable(boolean fortitudeUnpreventable) {
            this.fortitudeUnpreventable = fortitudeUnpreventable;
            return this;
        }

        /**
         * Sets whether resolving this {@code Combat Ends} strike resumes the
         * suspended parent action as if unblocked.
         *
         * @param continueActionAfterCombat {@code true} to resume the parent action unblocked
         * @return this builder
         */
        public Builder continueActionAfterCombat(boolean continueActionAfterCombat) {
            this.continueActionAfterCombat = continueActionAfterCombat;
            return this;
        }

        /**
         * Sets the custom strike resolution strategy.
         *
         * @param resolver resolution callback, must not be null
         * @return this builder
         */
        public Builder resolver(StrikeResolver resolver) {
            this.resolver = Objects.requireNonNull(resolver, "StrikeResolver is null");
            return this;
        }

        /**
         * Builds the immutable {@link StrikeDefinition}.
         *
         * @return constructed {@link StrikeDefinition}
         */
        public StrikeDefinition build() {
            return new StrikeDefinition(
                    id,
                    kind,
                    Set.copyOf(allowedRanges),
                    firstStrike,
                    bonusDamage,
                    fixedDamage,
                    damageType,
                    undodgeable,
                    fortitudeUnpreventable,
                    continueActionAfterCombat,
                    resolver);
        }
    }
}
