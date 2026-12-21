package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.View;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Equipment library cards.
 */
public final class EquipmentCardHelpers {

    private EquipmentCardHelpers() {
    }

    static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);

    static final String EQUIPMENT_TYPE = "Equipment";

    static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);

    static CardBuilder baseEquipBuilder(
            String id,
            String name,
            int poolCost,
            int bloodCost,
            boolean unique,
            boolean location,
            boolean burnOption,
            String clan,
            BiPredicate<Game, View> assignable,
            BiConsumer<Game, ActionView> afterEquip) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(LibraryCardSupport.EQUIPMENT_TYPE);
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        if (bloodCost > 0) {
            builder.bloodCost(bloodCost);
        }
        if (unique) {
            builder.unique();
        }
        if (location) {
            builder.location();
        }
        if (burnOption) {
            builder.burnOption();
        }
        if (clan != null && !clan.isBlank()) {
            builder.clan(clan);
        }
        BiPredicate<Game, View> usable;
        if (poolCost > 0 && bloodCost > 0) {
            usable = allOf(readyWithPool(poolCost), readyWithBlood(bloodCost));
        } else if (poolCost > 0) {
            usable = readyWithPool(poolCost);
        } else if (bloodCost > 0) {
            usable = readyWithBlood(bloodCost);
        } else {
            usable = isReadyAndUnlocked();
        }
        return builder.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(net.vekn.vtes.enums.ActionKind.EQUIP)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveAttachCard(game, action, bloodCost, poolCost, 0, null);
                            if (afterEquip != null) {
                                afterEquip.accept(game, action);
                            }
                        }))
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable()));
    }

    static CardBuilder baseEquipBuilder(
            String id,
            String name,
            int poolCost,
            boolean unique,
            BiPredicate<Game, View> assignable,
            boolean delayReplacementAfterAction,
            java.util.function.BiConsumer<Game, View> onEquipSuccess) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(EQUIPMENT_TYPE);
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        if (unique) {
            builder.unique();
        }
        GameActionDefinitionBuilder actionBuilder = GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(net.vekn.vtes.enums.ActionKind.EQUIP)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveAttachCard(game, action, 0, poolCost, 0, null);
                            if (onEquipSuccess != null) {
                                onEquipSuccess.accept(game, action.actingMinion());
                            }
                        }))
                .assignable(assignable)
                .usable(poolCost > 0 ? readyWithPool(poolCost) : isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
        if (delayReplacementAfterAction) {
            actionBuilder.delayReplacementAfterAction();
        }
        return builder.gameAction(actionBuilder);
    }

    /**
     * Builds a close-range fixed-damage weapon (melee or non-melee, e.g. {@code Blow Torch},
     * {@code Chainsaw}, {@code Gas-Powered Chainsaw}).
     *
     * @param id            KRCG card identifier, must not be null
     * @param name          printed card name, must not be null
     * @param poolCost      pool cost to equip
     * @param damage        fixed damage per strike
     * @param damageType    damage type
     * @param melee         {@code true} if classified as a melee weapon, {@code false} for {@link WeaponDefinition.WeaponType#OTHER}
     * @param oncePerCombat {@code true} if usable only once per combat
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fixedCloseWeapon(
            String id,
            String name,
            int poolCost,
            int damage,
            DamageType damageType,
            boolean melee,
            boolean oncePerCombat) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        Objects.requireNonNull(damageType, "DamageType is null");
        CardBuilder builder = baseEquipBuilder(id, name, poolCost, false, isMinion(), false, null);
        return builder.weapon(WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                id + ":strike", StrikeKind.WEAPON_STRIKE, damage, damageType, CLOSE_ONLY, false))
                .weaponType(melee ? WeaponDefinition.WeaponType.MELEE : WeaponDefinition.WeaponType.OTHER)
                .oncePerCombat(oncePerCombat));
    }

    /**
     * Builds a single-use ranged explosive weapon ({@code Grenade}, {@code White Phosphorus Grenade})
     * that deals {@code damage} ranged damage, also deals {@code closeSelfDamage} to the bearer if
     * used at close range, and burns after use.
     *
     * @param id                  KRCG card identifier, must not be null
     * @param name                printed card name, must not be null
     * @param poolCost            pool cost to equip
     * @param damage              ranged damage inflicted on opponent
     * @param damageType          damage type inflicted on opponent
     * @param closeSelfDamage     self-damage inflicted on bearer at close range
     * @param closeSelfDamageType damage type inflicted on bearer at close range
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder grenadeWeapon(
            String id,
            String name,
            int poolCost,
            int damage,
            DamageType damageType,
            int closeSelfDamage,
            DamageType closeSelfDamageType) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        Objects.requireNonNull(damageType, "DamageType is null");
        Objects.requireNonNull(closeSelfDamageType, "CloseSelfDamageType is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(BOTH_RANGES)
                .fixedDamage(damage)
                .damageType(damageType)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE && damage > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(damageType)
                                .initialAmount(damage)
                                .build());
                    }
                    if (combat.range() == CombatRange.CLOSE && closeSelfDamage > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(striker.id())
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(source != null ? source.id() : striker.id())
                                .sourceCardId(id)
                                .damageType(closeSelfDamageType)
                                .initialAmount(closeSelfDamage)
                                .build());
                    }
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();
        return baseEquipBuilder(id, name, poolCost, false, isMinion(), false, null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED));
    }

    static boolean isAttachedReadyUnlockedBearer(Game game, View provider, View subject) {
        return LibraryCardSupport.isAttachedReadyBearer(game, provider, subject) && isUnlocked().test(game, subject);
    }

    /**
     * Builds a standard strength-based melee weapon dealing {@code strength + bonusDamage}
     * damage at close range.
     *
     * @param id            KRCG card identifier, must not be null
     * @param name          printed card name, must not be null
     * @param poolCost      pool cost to equip (0 or greater)
     * @param bonusDamage   additive damage bonus above minion strength
     * @param damageType    damage type ({@link DamageType#NORMAL} or {@link DamageType#AGGRAVATED})
     * @param unique        whether the weapon is unique
     * @param oncePerCombat whether the weapon may only be used once per combat
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder meleeWeapon(
            String id,
            String name,
            int poolCost,
            int bonusDamage,
            DamageType damageType,
            boolean unique,
            boolean oncePerCombat) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        Objects.requireNonNull(damageType, "DamageType is null");
        CardBuilder builder = baseEquipBuilder(id, name, poolCost, unique, isMinion(), false, null);
        return builder.weapon(WeaponDefinition.builder(
                        StrikeDefinition.meleeBonus(id + ":strike", bonusDamage, damageType, false))
                .weaponType(WeaponDefinition.WeaponType.MELEE)
                .oncePerCombat(oncePerCombat));
    }

    /**
     * Builds a ranged firearm / launcher weapon with configurable damage, range restriction,
     * optional once-per-combat maneuver, once-per-combat strike cap, and minimum round restriction.
     *
     * @param id                 KRCG card identifier, must not be null
     * @param name               printed card name, must not be null
     * @param poolCost           pool cost to equip
     * @param damage             fixed ranged damage per strike
     * @param damageType         damage type
     * @param maneuverEachCombat {@code true} to grant 1 optional maneuver (either direction) each combat
     * @param oncePerCombat      {@code true} if usable only once per combat
     * @param longRangeOnly      {@code true} if usable only at {@link CombatRange#LONG}
     * @param minRound           minimum 1-based combat round (1 for normal, 2 for {@code RPG Launcher})
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rangedWeapon(
            String id,
            String name,
            int poolCost,
            int damage,
            DamageType damageType,
            boolean maneuverEachCombat,
            boolean oncePerCombat,
            boolean longRangeOnly,
            int minRound) {
        return rangedWeapon(id, name, poolCost, damage, damageType,
                maneuverEachCombat, false, oncePerCombat, longRangeOnly, minRound, false);
    }

    /**
     * Builds a ranged firearm / launcher weapon with explicit once-per-round and non-gun flags.
     *
     * @param id                 KRCG card identifier, must not be null
     * @param name               printed card name, must not be null
     * @param poolCost           pool cost to equip
     * @param damage             fixed ranged damage per strike
     * @param damageType         damage type
     * @param maneuverEachCombat {@code true} to grant 1 optional maneuver (either direction) each combat
     * @param oncePerRound       {@code true} if usable only once per round
     * @param oncePerCombat      {@code true} if usable only once per combat
     * @param longRangeOnly      {@code true} if usable only at {@link CombatRange#LONG}
     * @param minRound           minimum 1-based combat round (1 for normal, 2 for {@code RPG Launcher})
     * @param notGun             {@code true} if this ranged weapon is not classified as a gun
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rangedWeapon(
            String id,
            String name,
            int poolCost,
            int damage,
            DamageType damageType,
            boolean maneuverEachCombat,
            boolean oncePerRound,
            boolean oncePerCombat,
            boolean longRangeOnly,
            int minRound,
            boolean notGun) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        Objects.requireNonNull(damageType, "DamageType is null");
        WeaponDefinition.Builder weaponBuilder = WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                id + ":strike",
                                StrikeKind.WEAPON_STRIKE,
                                damage,
                                damageType,
                                longRangeOnly ? LONG_ONLY : BOTH_RANGES,
                                false))
                .weaponType(WeaponDefinition.WeaponType.RANGED)
                .oncePerRound(oncePerRound)
                .oncePerCombat(oncePerCombat)
                .minRound(minRound);
        if (maneuverEachCombat) {
            weaponBuilder.maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        CardBuilder builder = baseEquipBuilder(id, name, poolCost, false, isMinion(), false, null)
                .weapon(weaponBuilder);
        if (notGun) {
            builder.notGun();
        }
        return builder;
    }

    /**
     * Registers an optional {@code GAIN_ADDITIONAL_STRIKE} {@code USE} ability granting 1 limited
     * additional strike restricted to striking with the providing weapon after the bearer has
     * struck with it this round (e.g., {@code AK-47}, {@code Kpist m/45}, {@code Foldable Machine Gun}).
     *
     * @param cardId card identifier used to form the action ID ({@code cardId + ":additional_strike"})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder optionalSelfWeaponAdditionalStrikeAction(String cardId) {
        return GameActionDefinitionBuilder.create()
                .id(cardId + ":additional_strike")
                .use()
                .allowOutOfTurn()
                .assignable(isMinion())
                .usable((game, provider, subject) -> {
                    if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    return game.view().currentCombat()
                            .filter(combat -> combat.step() == CombatStep.GAIN_ADDITIONAL_STRIKE
                                    && combat.isCombatant(subject.id())
                                    && Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    && !combat.isWeaponForbidden(subject.id())
                                    && combat.hasUsedWeaponThisRound(provider.id())
                                    && combat.canGainLimitedAdditionalStrike(subject.id()))
                            .isPresent();
                })
                .evaluate((game, gameAction) -> {
                    View provider = gameAction.provider().orElse(null);
                    View subject = gameAction.subject().orElse(null);
                    if (provider == null || subject == null) {
                        return;
                    }
                    game.view().currentCombat().ifPresent(combat -> {
                        if (combat.step() == CombatStep.GAIN_ADDITIONAL_STRIKE
                                && combat.isCombatant(subject.id())
                                && !combat.isWeaponForbidden(subject.id())
                                && combat.hasUsedWeaponThisRound(provider.id())
                                && combat.canGainLimitedAdditionalStrike(subject.id())) {
                            combat.addLimitedAdditionalStrike(subject.id());
                            combat.set(combat.isActingMinion(subject.id())
                                            ? net.vekn.vtes.views.Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                            : net.vekn.vtes.views.Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON,
                                    provider.id());
                            combat.recordImpulsePlay(subject.controllerId());
                        }
                    });
                });
    }
}
