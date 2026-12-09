package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasAttachedVehicle;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for families of Equipment cards (melee weapons, ranged firearms,
 * grenades, armor, vehicles, and simple utility gear).
 */
public final class EquipmentCardFactories {

    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);
    private static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);

    private EquipmentCardFactories() {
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
                .oncePerCombat(oncePerCombat)
                .minRound(minRound);
        if (maneuverEachCombat) {
            weaponBuilder.maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return baseEquipBuilder(id, name, poolCost, false, isMinion(), false, null)
                .weapon(weaponBuilder);
    }

    /**
     * Builds {@code Blade of Bellona} ({@code 100175}): Salubri antitribu melee weapon dealing
     * {@code strength+1} damage with 1 optional maneuver each combat usable only to go to close range.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bladeOfBellona(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Blade of Bellona", 0, false, vampireOfClan("Salubri antitribu"), false, null)
                .clan("Salubri antitribu")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.CLOSE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Kpist m/45} ({@code 101065}): 1R gun with an optional maneuver each combat and
     * a self-restricted limited additional strike when striking with this gun.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kpistM45(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Kpist m/45", 3, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        id + ":strike", StrikeKind.WEAPON_STRIKE, 1, DamageType.NORMAL, BOTH_RANGES, false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .limitedAdditionalStrikeWithSelf(true)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Sword of Judgment} ({@code 101919}): unique Brujah antitribu melee weapon
     * dealing {@code strength+1} damage and granting 1 optional limited additional strike each round.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swordOfJudgment(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Sword of Judgment", 2, true, vampireOfClan("Brujah antitribu"), false, null)
                .clan("Brujah antitribu")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .limitedAdditionalStrikes(1));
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
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED));
    }

    /**
     * Builds {@code Smoke Grenade} ({@code 101814}): long-range {@code Strike: combat ends} weapon
     * that burns after use.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder smokeGrenade(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.COMBAT_ENDS)
                .allowedRanges(LONG_ONLY)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();
        return baseEquipBuilder(id, "Smoke Grenade", 0, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.OTHER));
    }

    /**
     * Builds {@code Black Gloves} ({@code 100166}): unique melee weapon dealing
     * {@code strength+1} aggravated damage each strike; the bearer takes 1 normal damage during
     * strike resolution when this weapon is used, at most once per combat.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackGloves(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CLOSE_ONLY)
                .bonusDamage(1)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                        if (amount > 0) {
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(id)
                                    .damageType(DamageType.AGGRAVATED)
                                    .initialAmount(amount)
                                    .build());
                        }
                    }
                    String selfToken = (source != null ? source.id() : striker.id()) + ":blackGlovesSelf";
                    if (!combat.hasCombatUsedAction(selfToken)) {
                        combat.markCombatUsedAction(selfToken);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(striker.id())
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(source != null ? source.id() : striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(1)
                                .build());
                    }
                })
                .build();
        return baseEquipBuilder(id, "Black Gloves", 3, true, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE));
    }

    /**
     * Builds {@code Bomb} ({@code 100233}): {@code 5R} strike that also inflicts 5 damage on the
     * bearer and burns after use, plus a directed action to burn a location and burn the Bomb.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bomb(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(BOTH_RANGES)
                .fixedDamage(5)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(5)
                                .build());
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(striker.id())
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(source != null ? source.id() : striker.id())
                            .sourceCardId(id)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(5)
                            .build());
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();
        BiPredicate<Game, View> isInPlayLocation = (game, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalCard().map(Card::isLocation).orElse(false);
        return baseEquipBuilder(id, "Bomb", 1, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Bomb: Burn Location")
                        .action(ActionDefinition.builder()
                                .baseStealth(0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
                                            .filter(v -> isInPlayLocation.test(game, v))
                                            .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                                    action.sourceCard()
                                            .or(() -> action.actingMinion()
                                                    .flatMap(actor -> actor.attachedViews().stream()
                                                            .filter(v -> v.isInPlay()
                                                                    && !v.isContested()
                                                                    && id.equals(v.optionalString(Attributes.CARD_ID)
                                                                            .orElse(null)))
                                                            .findFirst()))
                                            .ifPresent(bombView -> StandardGameActions.burnPermanentToAshHeap(game, bombView));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.PERMANENT, EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isInPlayLocation.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && isReadyAndUnlocked().test(game, subject)
                                && game.views().anyMatch(v -> isInPlayLocation.test(game, v))));
    }

    /**
     * Builds {@code Baseball Bat} ({@code 100137}): melee weapon dealing {@code strength+1} damage;
     * do not replace until after the equip action, and if the equip action succeeds, unlock the
     * acting minion at the end of the turn.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder baseballBat(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(
                id,
                "Baseball Bat",
                1,
                false,
                isMinion(),
                true,
                (game, actor) -> actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true))
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE));
    }

    /**
     * Builds {@code Rowan Ring} ({@code 101655}): unique melee weapon whose strike sends the
     * opposing vampire to torpor, transfers the card to that vampire, and prevents them from
     * unlocking normally while in torpor.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rowanRing(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CLOSE_ONLY)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = game.getView(oppId);
                    if (opp == null || !isVampire().test(game, opp)) {
                        return;
                    }
                    combat.recordPendingRegionChange(
                            new PendingRegionChange(opp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    if (source != null) {
                        striker.detachView(source);
                        source.set(Attributes.CONTROLLER, opp.controllerId());
                        opp.attachView(source);
                        game.reconcile();
                    }
                })
                .build();
        return baseEquipBuilder(id, "Rowan Ring", 1, true, isMinion(), false, null)
                .attributeEffect(Attributes.NO_UNLOCK_IN_TORPOR, 1)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE));
    }

    /**
     * Builds {@code Flak Jacket} ({@code 100739}): prevents 1 preventable damage each combat.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flakJacket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Flak Jacket", 1, false, isMinion(), false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_damage")
                        .name("Flak Jacket: Prevent 1 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isPreventActionUsable(game, provider, subject, true, false))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (bearerId == null || combat == null) {
                                return;
                            }
                            DamagePacket pkt = firstPreventablePacket(combat, bearerId, false);
                            if (pkt != null) {
                                combat.markCombatUsedAction(provider.id() + ":prevent");
                                combat.applyExternalPrevention(pkt.packetId(), 1);
                            }
                        })));
    }

    /**
     * Builds {@code Leather Jacket} ({@code 101081}): max 1 per minion; unlocks bearer at end of
     * turn if equipped successfully; bearer may burn it to prevent all damage from opposing strike.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leatherJacket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Leather Jacket")
                .type(EQUIPMENT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveEquipOrEmployAction(game, action, 0, 0, 0, null);
                                    action.actingMinion()
                                            .ifPresent(actor -> actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true));
                                }))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_strike")
                        .name("Leather Jacket: Burn to Prevent All Strike Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isPreventActionUsable(game, provider, subject, false, true))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (bearerId == null || combat == null) {
                                return;
                            }
                            DamagePacket pkt = firstPreventablePacket(combat, bearerId, true);
                            if (pkt != null) {
                                combat.applyExternalPrevention(pkt.packetId(), pkt.remaining());
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                            }
                        })));
    }

    /**
     * Builds {@code Blood Tears of Kephran} ({@code 100212}): unique equipment; bearer may burn it
     * to prevent 2 damage in combat or gain 2 blood (capped at capacity).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodTearsOfKephran(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Blood Tears of Kephran", 0, true, isMinion(), false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent")
                        .name("Blood Tears of Kephran: Burn to Prevent 2 Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isPreventActionUsable(game, provider, subject, false, false)) {
                                return false;
                            }
                            return provider.attachedToId()
                                    .map(game::getView)
                                    .map(bearer -> isVampire().test(game, bearer))
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (bearerId == null || combat == null) {
                                return;
                            }
                            int remainingToPrevent = 2;
                            for (DamagePacket pkt : combat.pendingDamagePackets()) {
                                if (remainingToPrevent <= 0) {
                                    break;
                                }
                                if (pkt.remaining() > 0 && !pkt.unpreventable()
                                        && bearerId.equals(pkt.targetMinionId())) {
                                    int prevent = Math.min(remainingToPrevent, pkt.remaining());
                                    combat.applyExternalPrevention(pkt.packetId(), prevent);
                                    remainingToPrevent -= prevent;
                                }
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Blood Tears of Kephran: Burn to Gain 2 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 2));
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

    /**
     * Builds {@code Hawg} ({@code 100898}): vehicle granting an optional press each combat.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hawg(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Hawg", 0, null)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .pressGrant(PressGrant.builder(id + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Helicopter} ({@code 100909}): vehicle that locks when equipped; after resolving
     * a successful action, bearer may lock Helicopter to unlock.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder helicopter(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Helicopter", 3, (game, action) -> action.sourceCard()
                .ifPresent(card -> card.set(Attributes.LOCKED, true)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Helicopter: Lock to Unlock After Successful Action")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .filter(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Lambreta} ({@code 102384}): vehicle; while bearer is acting, lock Lambreta to
     * give a blocking minion {@code -1} intercept for the current action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lambreta(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Lambreta", 0, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":minus_intercept")
                        .name("Lambreta: Lock for -1 Intercept")
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, -1, "Lambreta: -1 intercept")))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Learjet} ({@code 101080}): vehicle costing 1 pool (max 1 vehicle per minion);
     * each time you draw to replace a card this minion played as an acting minion, you may draw an
     * additional card (and discard down to hand size afterward).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder learjet(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Learjet", 1, null)
                .trigger(TriggerDefinitionBuilder.create(id + ":acting_replace_extra_draw")
                        .name("Learjet: Unlock Extra Draw After Acting Minion Replaces Card")
                        .onCardPutInHand()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .ifPresent(learjet -> {
                                    UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                                    UUID playingMinionId = context.playingMinionId().orElse(null);
                                    if (drawingPlayerId == null || playingMinionId == null
                                            || context.drawCause().orElse(null) != DrawCause.CARD_PLAY_REPLACEMENT
                                            || !drawingPlayerId.equals(learjet.controllerId())
                                            || !learjet.attachedToId().filter(playingMinionId::equals).isPresent()) {
                                        return;
                                    }
                                    boolean isActingMinion = game.view().currentAction()
                                            .map(a -> playingMinionId.equals(a.actingMinionId()))
                                            .orElse(false);
                                    if (isActingMinion) {
                                        learjet.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                                    }
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":extra_draw")
                        .name("Learjet: Draw 1 Additional Card (Discard Down)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && provider.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)
                                && subject instanceof net.vekn.vtes.views.PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !player.library().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(learjet -> {
                            learjet.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, (String) null);
                            net.vekn.vtes.views.PlayerView player = av.controller()
                                    .as(net.vekn.vtes.views.PlayerView.class);
                            player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                        })));
    }

    /**
     * Builds {@code Agate Talisman} ({@code 100024}): max 1 per vampire; requires capacity 4+;
     * bearer may lock during polling before votes are cast to gain {@code +1} vote.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder agateTalisman(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Agate Talisman")
                .type(EQUIPMENT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 0, null)))
                        .assignable(allOf(isVampire(), hasMinCapacity(4)))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Agate Talisman: Lock for +1 Vote")
                        .use()
                        .assignable(allOf(isVampire(), hasMinCapacity(4)))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || subject == null || !isReady().test(game, subject)
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && ref.castVotesFor() == 0
                                    && ref.castVotesAgainst() == 0;
                        })
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref != null) {
                                av.subject().ifPresent(bearer -> ref.addMinionBonusVotes(bearer.id(), 1));
                            }
                        }));
    }

    /**
     * Builds {@code Changeling Skin Mask} ({@code 100325}): unique equipment granting superior
     * Obfuscate ({@code OBF}); bearer may burn it for {@code +2} intercept on the current action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder changelingSkinMask(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Changeling Skin Mask", 1, true, isMinion(), false, null)
                .attributeEffect(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Changeling Skin Mask: Burn for +2 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, 2, "Changeling Skin Mask: +2 intercept")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReady().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction().isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Enchanted Marionette} ({@code 100641}): unique Malkavian antitribu equipment
     * granting {@code +1} bleed and {@code +1} stealth during bleed actions.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder enchantedMarionette(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Enchanted Marionette", 3, true, vampireOfClan("Malkavian antitribu"), false, null)
                .clan("Malkavian antitribu")
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .attributeEffect(
                        Attributes.STEALTH,
                        1,
                        host -> host != null && host.game().view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> host.id().equals(a.actingMinionId()))
                                .isPresent());
    }

    /**
     * Builds {@code Chalice of Kinship} ({@code 100319}): unique equipment requiring a ready
     * Priscus, Cardinal, or Regent; provides a {@code +1} stealth action to give each other ready
     * Sabbat vampire you control 1 blood from the blood bank.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chaliceOfKinship(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> titledReq = vampireWithTitle(Title.CARDINAL, Title.PRISCUS, Title.REGENT);
        return baseEquipBuilder(id, "Chalice of Kinship", 1, true, titledReq, false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Chalice of Kinship: +1 Blood to Other Ready Sabbat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    UUID ctrlId = actor.controllerId();
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> !v.id().equals(actor.id()))
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v) && hasSect(Sect.SABBAT).test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                })))
                        .assignable(titledReq)
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    /**
     * Builds {@code Camera Phone} ({@code 100287}): electronic equipment providing a directed
     * bleed action at {@code +1} bleed where no other equipment may increase the bleed amount.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cameraPhone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseEquipBuilder(id, "Camera Phone", 0, false, isMinion(), false, null)
                .electronic()
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Camera Phone: Bleed (+1 Bleed)")
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseBleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int otherEquipBleed = action.actingMinion()
                                            .map(actor -> actor.attachedViews().stream()
                                                    .filter(att -> att.isInPlay() && !att.isContested())
                                                    .filter(att -> !id.equals(att.optionalString(Attributes.CARD_ID)
                                                            .orElse(null)))
                                                    .filter(att -> att.optionalCard()
                                                            .map(c -> EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                                                            .orElse(false))
                                                    .mapToInt(att -> equipmentBleedBonus(actor, att))
                                                    .sum())
                                            .orElse(0);
                                    if (otherEquipBleed > 0) {
                                        int current = action.optionalInteger(Attributes.BLEED_AMOUNT, 0);
                                        action.set(Attributes.BLEED_AMOUNT, current - otherEquipBleed);
                                    }
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    private static int equipmentBleedBonus(View host, View equipment) {
        return equipment.optionalCard()
                .map(card -> card.attributeEffects().stream()
                        .filter(e -> Attributes.BLEED_AMOUNT.equals(e.attribute()))
                        .mapToInt(e -> {
                            try {
                                int after = Integer.parseInt(e.alter(host, Value.of("0")).value());
                                return Math.max(0, after);
                            } catch (NumberFormatException ignored) {
                                return 0;
                            }
                        })
                        .sum())
                .orElse(0);
    }

    private static boolean isPreventActionUsable(
            Game game, View provider, View subject, boolean oncePerCombat, boolean strikeDamageOnly) {
        if (game == null || provider == null || !provider.isInPlay() || provider.isContested()
                || subject == null || !subject.id().equals(provider.controllerId())) {
            return false;
        }
        UUID bearerId = provider.attachedToId().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (bearerId == null || combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return false;
        }
        if (oncePerCombat && combat.hasCombatUsedAction(provider.id() + ":prevent")) {
            return false;
        }
        return firstPreventablePacket(combat, bearerId, strikeDamageOnly) != null;
    }

    private static DamagePacket firstPreventablePacket(CombatView combat, UUID bearerId, boolean strikeDamageOnly) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && bearerId.equals(p.targetMinionId())
                        && (!strikeDamageOnly || p.sourceKind() == DamageSourceKind.MINION))
                .findFirst()
                .orElse(null);
    }

    private static CardBuilder baseVehicleBuilder(
            String id,
            String name,
            int poolCost,
            java.util.function.BiConsumer<Game, net.vekn.vtes.views.ActionView> onEquipAction) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(EQUIPMENT_TYPE)
                .vehicle();
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        return builder.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveEquipOrEmployAction(game, action, 0, poolCost, 0, null);
                            if (onEquipAction != null) {
                                onEquipAction.accept(game, action);
                            }
                        }))
                .assignable(isMinion())
                .usable(allOf(
                        poolCost > 0 ? readyWithPool(poolCost) : isReadyAndUnlocked(),
                        not(hasAttachedVehicle()))));
    }

    private static CardBuilder baseEquipBuilder(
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
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveEquipOrEmployAction(game, action, 0, poolCost, 0, null);
                            if (onEquipSuccess != null) {
                                action.actingMinion().ifPresent(actor -> onEquipSuccess.accept(game, actor));
                            }
                        }))
                .assignable(assignable)
                .usable(poolCost > 0 ? readyWithPool(poolCost) : isReadyAndUnlocked());
        if (delayReplacementAfterAction) {
            actionBuilder.delayReplacementAfterAction();
        }
        return builder.gameAction(actionBuilder);
    }
}
