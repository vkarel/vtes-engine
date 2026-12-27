package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Composable passive combat modifier interface attached directly to {@link Card} definitions
 * (vampires, retainers, equipment, masters, locations, etc.) via {@link net.vekn.vtes.cards.CardBuilder#combatModifier}.
 * <p>
 * Active modifiers on uncontested in-play entities are aggregated dynamically by the static
 * evaluation helpers on this interface, eliminating centralized card-ID switches.
 */
public interface CombatModifier {

    /**
     * Tests whether {@code striker} gains innate First Strike against {@code opposing}.
     *
     * @param game     current game instance
     * @param combat   active combat view, may be null
     * @param source   uncontested in-play entity providing this modifier
     * @param striker  striking minion view
     * @param opposing opposing minion view
     * @return {@code true} if First Strike applies
     */
    default boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
        return false;
    }

    /**
     * Returns signed additional damage applied to {@code striker}'s hand strikes.
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param source  uncontested in-play entity providing this modifier
     * @param striker striking minion view
     * @return signed hand-strike damage delta
     */
    default int handStrikeDamageDelta(Game game, CombatView combat, View source, View striker) {
        return 0;
    }

    /**
     * Returns signed additional damage applied to {@code striker}'s weapon strikes using {@code weapon}.
     *
     * @param game    current game instance
     * @param combat  active combat view, may be null
     * @param source  uncontested in-play entity providing this modifier
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return signed weapon-strike damage delta
     */
    default int weaponStrikeDamageDelta(
            Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
        return 0;
    }

    /**
     * Weapon-view-aware variant of {@link #weaponStrikeDamageDelta(Game, CombatView, View, View, WeaponDefinition)}
     * allowing modifiers to inspect card-level weapon traits (such as {@link Attributes#NOT_GUN}).
     *
     * @param game       current game instance
     * @param combat     active combat view, may be null
     * @param source     uncontested in-play entity providing this modifier
     * @param striker    striking minion view
     * @param weaponView equipped weapon card view, may be null
     * @param weapon     resolved weapon definition
     * @return signed weapon-strike damage delta
     */
    default int weaponStrikeDamageDelta(
            Game game, CombatView combat, View source, View striker, View weaponView, WeaponDefinition weapon) {
        return weaponStrikeDamageDelta(game, combat, source, striker, weapon);
    }

    /**
     * Tests whether {@code striker}'s weapon strike with {@code weapon} cannot be dodged.
     *
     * @param game    current game instance
     * @param combat  active combat view, may be null
     * @param source  uncontested in-play entity providing this modifier
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return {@code true} if the weapon strike is undodgeable
     */
    default boolean isWeaponStrikeUndodgeable(
            Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
        return false;
    }

    /**
     * Returns signed additional damage applied to {@code striker}'s non-weapon effect strike
     * {@code strikeDef} when it inflicts positive damage.
     *
     * @param game      current game instance
     * @param combat    active combat view, may be null
     * @param source    uncontested in-play entity providing this modifier
     * @param striker   striking minion view
     * @param strikeDef resolved strike definition
     * @return signed effect-strike damage delta
     */
    default int effectStrikeDamageDelta(
            Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
        return 0;
    }

    /**
     * Returns additional blood/life stolen when {@code striker} resolves a blood-stealing strike.
     *
     * @param game         current game instance
     * @param source       uncontested in-play entity providing this modifier
     * @param striker      striking minion view
     * @param strikeSource backing strike source view, may be null
     * @param strikeId     strike definition identifier, may be null
     * @return non-negative extra blood stolen
     */
    default int stealBloodStrikeBonus(
            Game game, View source, View striker, View strikeSource, String strikeId) {
        return 0;
    }

    /**
     * Tests whether {@code striker}'s hand strikes deal aggravated damage in {@code combat}.
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param source  uncontested in-play entity providing this modifier
     * @param striker striking minion view
     * @return {@code true} if hand strikes are aggravated
     */
    default boolean isHandStrikeAggravated(Game game, CombatView combat, View source, View striker) {
        return false;
    }

    /**
     * Returns how many points of incoming aggravated damage ({@code 0..remainingAgg}) inflicted on
     * {@code target} in {@code combat} are converted to normal damage (may record per-combat usage
     * state on {@code combat}).
     *
     * @param game         current game instance
     * @param combat       active combat view
     * @param source       uncontested in-play entity providing this modifier
     * @param target       damaged minion view
     * @param remainingAgg remaining aggravated damage points
     * @return points converted from aggravated to normal
     */
    default int aggravatedConvertedToNormal(
            Game game, CombatView combat, View source, View target, int remainingAgg) {
        return 0;
    }

    /**
     * Optionally resets {@code minion}'s base strength (before inherent and attached modifiers are
     * added, per {@code [LSJ 19971211-2]} — e.g., {@code Erosion} {@code 100658} resets base
     * strength to {@code 0}).
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param source uncontested in-play entity providing this modifier
     * @param minion minion view whose base strength is evaluated
     * @return optional base strength reset value
     */
    default Optional<Integer> baseStrengthReset(
            Game game, CombatView combat, View source, View minion) {
        return Optional.empty();
    }

    /**
     * Tests whether {@code minion} is forbidden from using melee weapons (e.g., {@code Erosion}
     * {@code 100658}).
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param source uncontested in-play entity providing this modifier
     * @param minion minion view attempting to use a melee weapon
     * @return {@code true} if melee weapons are forbidden
     */
    default boolean isMeleeWeaponForbidden(
            Game game, CombatView combat, View source, View minion) {
        return false;
    }

    /**
     * Tests whether {@code target} is completely immune to {@code packet}.
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param source uncontested in-play entity providing this modifier
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage is ignored completely
     */
    default boolean isImmuneToDamage(
            Game game, CombatView combat, View source, DamagePacket packet, View target) {
        return false;
    }

    /**
     * Returns signed damage delta applied to an incoming combat {@code packet} targeting
     * {@code target} (e.g., {@code Walks-With-Might} {@code 102141} reducing every strike or
     * damaging effect against him by {@code 1}).
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param source uncontested in-play entity providing this modifier
     * @param packet incoming damage packet
     * @param target damaged minion view
     * @return signed damage delta
     */
    default int incomingDamageDelta(
            Game game, CombatView combat, View source, DamagePacket packet, View target) {
        return 0;
    }

    /**
     * Returns signed damage delta applied to post-combat / additional unpreventable damage
     * inflicted by {@code attacker} onto {@code target}.
     *
     * @param game     current game instance
     * @param combat   active combat view, may be null
     * @param source   uncontested in-play entity providing this modifier
     * @param attacker damaging source minion view, may be null
     * @param target   damaged minion view
     * @return signed damage delta
     */
    default int incomingPostCombatDamageDelta(
            Game game, CombatView combat, View source, View attacker, View target) {
        return 0;
    }

    /**
     * Returns additional blood (for vampires) or life (for allies/Imbued) required to declare
     * {@code candidate} strike against {@code opponent} (e.g., {@code Lucian, the Perfect}
     * {@code 200871} per {@code [LSJ 20090703]}).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param source    uncontested in-play entity providing this modifier
     * @param striker   striking minion view
     * @param opponent  opposing combatant view
     * @param candidate strike candidate being declared
     * @return non-negative extra blood/life surcharge
     */
    default int strikeDeclarationExtraCost(
            Game game,
            CombatView combat,
            View source,
            View striker,
            View opponent,
            net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
        return 0;
    }

    /**
     * Returns {@code true} if {@code striker} is allowed to choose not to strike
     * ({@link net.vekn.vtes.enums.StrikeKind#NONE}) when opposing {@code opponent}
     * (e.g., {@code Lucian, the Perfect} {@code 200871}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param source   uncontested in-play entity providing this modifier
     * @param striker  striking minion view
     * @param opponent opposing combatant view
     * @return {@code true} when choosing no strike is permitted
     */
    default boolean allowsOptionalNoStrike(
            Game game, CombatView combat, View source, View striker, View opponent) {
        return false;
    }

    /**
     * Tests whether {@code target} is immune to damage from {@code damageSource} (combat or non-combat).
     *
     * @param game         current game instance
     * @param source       uncontested in-play entity providing this modifier
     * @param target       damaged minion view
     * @param damageSource damage source view (ally, retainer, weapon, etc.)
     * @return {@code true} if immune to damage from {@code damageSource}
     */
    default boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
        return false;
    }

    /**
     * Tests whether {@code pressingMinion} is forbidden from pressing to continue combat
     * by {@code source} (e.g., {@code Sayshila} {@code 201250}).
     *
     * @param game           current game instance
     * @param combat         active combat view
     * @param source         uncontested in-play entity providing this modifier
     * @param pressingMinion minion attempting to press to continue combat
     * @return {@code true} if pressing to continue combat is forbidden
     */
    default boolean forbidsOpposingPressToContinue(
            Game game, CombatView combat, View source, View pressingMinion) {
        return false;
    }

    /**
     * Tests whether a normal damage {@code packet} inflicted on {@code target} should be upgraded
     * to aggravated damage.
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param source uncontested in-play entity providing this modifier
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if normal damage is upgraded to aggravated
     */
    default boolean shouldUpgradeDamageToAggravated(
            Game game, CombatView combat, View source, DamagePacket packet, View target) {
        return false;
    }

    /**
     * Returns normal environmental combat damage inflicted on {@code victim} by {@code source}
     * during normal strike resolution (e.g., {@code Mambo Jeanne} {@code 200908} inflicting 2
     * environmental damage at close range, bypassing dodge per {@code [RTR 19941109]} and
     * {@code [ANK 20200422]}).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param source uncontested in-play entity providing this modifier
     * @param victim target combatant minion view
     * @return non-negative normal environmental damage amount
     */
    default int normalStrikeEnvironmentalDamage(
            Game game, CombatView combat, View source, View victim) {
        return 0;
    }

    /**
     * Tests whether {@code permanent}'s abilities (e.g., an animal retainer or an opposing minion's
     * retainer in combat) are currently suppressed by {@code source}.
     *
     * @param game      current game instance
     * @param source    uncontested in-play entity providing this modifier
     * @param permanent candidate permanent view
     * @return {@code true} if {@code permanent}'s abilities are suppressed
     */
    default boolean suppressesPermanent(Game game, View source, View permanent) {
        return false;
    }

    // =========================================================================
    // Static Aggregation Helpers
    // =========================================================================

    private static boolean isActiveModifierSource(Game game, View source) {
        return source.isInPlay()
                && !source.isAnyContested()
                && !isPermanentSuppressed(game, source);
    }

    private static List<CombatModifier> modifiersOf(View source) {
        List<CombatModifier> base = source.optionalCard().map(Card::combatModifiers).orElse(List.of());
        List<CombatModifier> merged = source.optionalMergedCard().map(Card::combatModifiers).orElse(List.of());
        if (merged.isEmpty()) {
            return base;
        }
        if (base.isEmpty()) {
            return merged;
        }
        List<CombatModifier> combined = new java.util.ArrayList<>(base.size() + merged.size());
        combined.addAll(base);
        combined.addAll(merged);
        return combined;
    }

    /**
     * Evaluates whether any active in-play {@link CombatModifier} grants First Strike to
     * {@code striker} against {@code opposing}.
     *
     * @param game     current game instance
     * @param combat   active combat view, may be null
     * @param striker  striking minion view, may be null
     * @param opposing opposing minion view, may be null
     * @return {@code true} if innate First Strike applies
     */
    static boolean hasInnateFirstStrike(Game game, CombatView combat, View striker, View opposing) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(striker, "striker is null");
        Objects.requireNonNull(opposing, "opposing is null");
        if (striker.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.hasFirstStrike(game, combat, source, striker, opposing)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Sums hand-strike damage deltas from all active in-play {@link CombatModifier}s.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @return signed hand-strike damage delta
     */
    static int handStrikeDamageBonus(Game game, CombatView combat, UUID strikerId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(strikerId, "strikerId is null");
        View striker = game.getView(strikerId);
        if (striker.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.handStrikeDamageDelta(game, combat, source, striker);
            }
        }
        return total;
    }

    /**
     * Sums weapon-strike damage deltas from all active in-play {@link CombatModifier}s.
     *
     * @param game    current game instance
     * @param combat  active combat view, may be null
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return signed weapon-strike damage delta
     */
    static int weaponStrikeDamageBonus(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        return weaponStrikeDamageBonus(game, combat, striker, null, weapon);
    }

    /**
     * Sums weapon-strike damage deltas from all active in-play {@link CombatModifier}s,
     * passing {@code weaponView} for card-trait checks such as {@link Attributes#NOT_GUN}.
     *
     * @param game       current game instance
     * @param combat     active combat view, may be null
     * @param striker    striking minion view
     * @param weaponView equipped weapon card view, may be null
     * @param weapon     resolved weapon definition
     * @return signed weapon-strike damage delta
     */
    static int weaponStrikeDamageBonus(
            Game game, CombatView combat, View striker, View weaponView, WeaponDefinition weapon) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(striker, "striker is null");
        Objects.requireNonNull(weapon, "weapon is null");
        if (striker.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.weaponStrikeDamageDelta(game, combat, source, striker, weaponView, weapon);
            }
        }
        return total;
    }

    /**
     * Evaluates whether any active in-play {@link CombatModifier} makes {@code striker}'s strike
     * with {@code weapon} undodgeable.
     *
     * @param game    current game instance
     * @param combat  active combat view, may be null
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return {@code true} if the weapon strike cannot be dodged
     */
    static boolean isWeaponStrikeUndodgeable(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(striker, "striker is null");
        Objects.requireNonNull(weapon, "weapon is null");
        if (striker.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isWeaponStrikeUndodgeable(game, combat, source, striker, weapon)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Sums non-weapon effect-strike damage deltas from all active in-play {@link CombatModifier}s.
     *
     * @param game      current game instance
     * @param combat    active combat view, may be null
     * @param striker   striking minion view
     * @param strikeDef resolved strike definition
     * @return signed effect-strike damage delta
     */
    static int effectStrikeDamageBonus(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(striker, "striker is null");
        Objects.requireNonNull(strikeDef, "strikeDef is null");
        if (striker.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.effectStrikeDamageDelta(game, combat, source, striker, strikeDef);
            }
        }
        return total;
    }

    /**
     * Sums additional blood/life stolen by {@code striker} from all active in-play
     * {@link CombatModifier}s.
     *
     * @param game         current game instance
     * @param striker      striking minion view
     * @param strikeSource backing strike source view, may be null
     * @param strikeId     strike definition identifier, may be null
     * @return non-negative extra blood stolen
     */
    static int stealBloodStrikeBonus(Game game, View striker, View strikeSource, String strikeId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(striker, "striker is null");
        if (striker.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.stealBloodStrikeBonus(game, source, striker, strikeSource, strikeId);
            }
        }
        return total;
    }

    /**
     * Evaluates whether any active in-play {@link CombatModifier} makes {@code minionId}'s hand
     * strikes aggravated in {@code combat}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param minionId striking minion UUID
     * @return {@code true} if hand strikes are aggravated
     */
    static boolean isHandStrikeAggravated(Game game, CombatView combat, UUID minionId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(minionId, "minionId is null");
        View striker = game.getView(minionId);
        if (striker.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isHandStrikeAggravated(game, combat, source, striker)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Aggregates aggravated-to-normal damage conversions from all active in-play
     * {@link CombatModifier}s, capped at {@code aggTotal}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param target   damaged minion view
     * @param aggTotal incoming aggravated damage total
     * @return points converted from aggravated to normal ({@code 0..aggTotal})
     */
    static int aggravatedConvertedToNormal(Game game, CombatView combat, View target, int aggTotal) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(target, "target is null");
        if (aggTotal <= 0 || target.isContested()) {
            return 0;
        }
        int converted = 0;
        for (View source : game.views().toList()) {
            if (converted >= aggTotal) {
                break;
            }
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                int remaining = aggTotal - converted;
                if (remaining <= 0) {
                    break;
                }
                int delta = mod.aggravatedConvertedToNormal(game, combat, source, target, remaining);
                if (delta > 0) {
                    converted += Math.min(delta, remaining);
                }
            }
        }
        return converted;
    }

    /**
     * Tests whether {@code target} is immune to {@code packet} via any active in-play
     * {@link CombatModifier}.
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage is ignored completely
     */
    static boolean isImmuneToDamage(Game game, CombatView combat, DamagePacket packet, View target) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(packet, "packet is null");
        Objects.requireNonNull(target, "target is null");
        if (target.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isImmuneToDamage(game, combat, source, packet, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether {@code target} is immune to damage from {@code damageSource} (combat or
     * non-combat) via any active in-play {@link CombatModifier}.
     *
     * @param game         current game instance
     * @param target       damaged minion view
     * @param damageSource damage source view
     * @return {@code true} if immune to damage from {@code damageSource}
     */
    static boolean isImmuneToSourceDamage(Game game, View target, View damageSource) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(target, "target is null");
        Objects.requireNonNull(damageSource, "damageSource is null");
        if (target.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isImmuneToSourceDamage(game, source, target, damageSource)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether a normal damage {@code packet} inflicted on {@code target} should be upgraded
     * to aggravated via any active in-play {@link CombatModifier}.
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if normal damage should be upgraded to aggravated
     */
    static boolean shouldUpgradeDamageToAggravated(
            Game game, CombatView combat, DamagePacket packet, View target) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(packet, "packet is null");
        Objects.requireNonNull(target, "target is null");
        if (target.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.shouldUpgradeDamageToAggravated(game, combat, source, packet, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether {@code subject} is forbidden from using cards requiring {@code disciplineKey}
     * during {@code combat}.
     *
     * @param game          current game instance
     * @param combat        active combat view
     * @param source        uncontested in-play entity providing this modifier
     * @param subject       candidate minion view
     * @param disciplineKey full discipline key from {@link net.vekn.vtes.cards.Disciplines}
     * @return {@code true} if {@code subject} cannot use {@code disciplineKey} in {@code combat}
     */
    default boolean isDisciplineUsageForbidden(
            Game game, CombatView combat, View source, View subject, String disciplineKey) {
        return false;
    }

    /**
     * Returns signed combat strength delta applied to {@code minion} fighting {@code opponent} in
     * {@code combat}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param source   uncontested in-play entity providing this modifier
     * @param minion   combatant whose strength is being computed
     * @param opponent opposing combatant view, may be null
     * @return signed strength delta
     */
    default int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
        return 0;
    }

    /**
     * Tests whether {@code minion} is forbidden from using maneuvers to maneuver to close range
     * against {@code opponent} during {@code combat} due to {@code source} (e.g.,
     * {@code Ysador the Foul} {@code 201491}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param source   uncontested in-play entity providing this modifier
     * @param minion   combatant attempting to maneuver to close range
     * @param opponent opposing combatant view, may be null
     * @return {@code true} if maneuvering to close range is forbidden
     */
    default boolean isManeuverToCloseForbidden(
            Game game, CombatView combat, View source, View minion, View opponent) {
        return false;
    }

    /**
     * Tests whether {@code strikingMinion}'s {@code COMBAT_ENDS} strike is negated against
     * {@code opposingMinion} during {@code combat}.
     *
     * @param game           current game instance
     * @param combat         active combat view
     * @param source         uncontested in-play entity providing this modifier
     * @param strikingMinion minion declaring {@code COMBAT_ENDS}
     * @param opposingMinion opposing combatant view
     * @return {@code true} if the {@code COMBAT_ENDS} strike is negated
     */
    default boolean negatesOpposingCombatEnds(
            Game game, CombatView combat, View source, View strikingMinion, View opposingMinion) {
        return false;
    }

    /**
     * Returns a diagnostic prohibition reason if {@code striker} is forbidden from declaring
     * {@code candidate} during {@code combat} due to {@code source}, or {@link Optional#empty()}
     * if permitted.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param source    uncontested in-play entity providing this modifier
     * @param striker   combatant attempting to declare {@code candidate}
     * @param candidate strike candidate being evaluated
     * @return non-empty diagnostic reason if forbidden, or {@link Optional#empty()} if permitted
     */
    default Optional<String> strikeDeclarationProhibitionReason(
            Game game,
            CombatView combat,
            View source,
            View striker,
            net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
        return Optional.empty();
    }

    /**
     * Returns the first prohibition reason from any active uncontested in-play {@link CombatModifier}
     * forbidding {@code striker} from declaring {@code candidate} during {@code combat}.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param striker   combatant attempting to declare {@code candidate}
     * @param candidate strike candidate being evaluated
     * @return non-empty diagnostic reason if forbidden, or {@link Optional#empty()} if permitted
     */
    static Optional<String> strikeDeclarationProhibitionReason(
            Game game,
            CombatView combat,
            View striker,
            net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(striker, "striker is null");
        Objects.requireNonNull(candidate, "candidate is null");
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                Optional<String> reason = mod.strikeDeclarationProhibitionReason(
                        game, combat, source, striker, candidate);
                if (reason != null && reason.isPresent()) {
                    return reason;
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Tests whether {@code permanent}'s abilities are currently suppressed by any active in-play
     * {@link CombatModifier}.
     *
     * @param game      current game instance
     * @param permanent candidate permanent view
     * @return {@code true} if {@code permanent}'s abilities are suppressed
     */
    static boolean isPermanentSuppressed(Game game, View permanent) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(permanent, "permanent is null");
        net.vekn.vtes.enums.EntityType entityType = permanent.type();
        if (entityType != net.vekn.vtes.enums.EntityType.PERMANENT
                && entityType != net.vekn.vtes.enums.EntityType.CARD) {
            return false;
        }
        if (permanent.isAnyContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.suppressesPermanent(game, source, permanent)) {
                    return true;
                }
            }
        }
        CombatView activeCombat = game.hasView(game.id())
                ? game.view().currentCombat().orElse(null)
                : null;
        if (activeCombat != null
                && permanent.isInPlay()
                && permanent.optionalCard()
                .map(c -> "Retainer".equals(c.get(net.vekn.vtes.cards.Card.TYPE)))
                .orElse(false)) {
            UUID hostId = permanent.attachedToId().orElse(null);
            if (hostId != null && activeCombat.isCombatant(hostId)) {
                UUID oppId = activeCombat.opposingMinionId(hostId);
                if (oppId != null && activeCombat.attachedEffects().stream()
                        .filter(e -> oppId.equals(e.subjectId().orElse(null)) && e.hasRemainingUses())
                        .anyMatch(e -> e.definition().opposingRetainersSuppressed())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether {@code subject} is forbidden from using cards requiring {@code disciplineKey}
     * in {@code combat} by any active in-play {@link CombatModifier}.
     *
     * @param game          current game instance
     * @param combat        active combat view, may be null
     * @param subject       candidate minion view, may be null
     * @param disciplineKey full discipline key from {@link net.vekn.vtes.cards.Disciplines}
     * @return {@code true} if any active combat modifier forbids {@code disciplineKey}
     */
    static boolean isDisciplineUsageForbidden(
            Game game, CombatView combat, View subject, String disciplineKey) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(subject, "subject is null");
        Objects.requireNonNull(disciplineKey, "disciplineKey is null");
        if (combat == null || subject.isContested()) {
            return false;
        }
        if (net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR
                .forbidsPowderOfRigidityDiscipline(game, combat, subject, disciplineKey)) {
            return true;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isDisciplineUsageForbidden(game, combat, source, subject, disciplineKey)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Sums combat strength deltas for {@code minion} fighting {@code opponent} from all active
     * uncontested in-play {@link CombatModifier}s.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param minion   combatant whose strength is being computed
     * @param opponent opposing combatant view, may be null
     * @return signed cumulative strength delta
     */
    static int strengthDelta(Game game, CombatView combat, View minion, View opponent) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(minion, "minion is null");
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.strengthDelta(game, combat, source, minion, opponent);
            }
        }
        return total;
    }

    /**
     * Tests whether {@code minion} is forbidden from using maneuvers to maneuver to close range
     * against {@code opponent} by any active uncontested in-play {@link CombatModifier}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param minion   combatant attempting to maneuver to close range
     * @param opponent opposing combatant view, may be null
     * @return {@code true} if any active combat modifier forbids maneuvering to close range
     */
    static boolean isManeuverToCloseForbidden(
            Game game, CombatView combat, View minion, View opponent) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(minion, "minion is null");
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isManeuverToCloseForbidden(game, combat, source, minion, opponent)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether {@code strikingMinion}'s {@code COMBAT_ENDS} strike is negated against
     * {@code opposingMinion} by any active uncontested in-play {@link CombatModifier}.
     *
     * @param game           current game instance
     * @param combat         active combat view
     * @param strikingMinion minion declaring {@code COMBAT_ENDS}, may be null
     * @param opposingMinion opposing combatant view, may be null
     * @return {@code true} if {@code COMBAT_ENDS} is negated
     */
    static boolean negatesOpposingCombatEnds(
            Game game, CombatView combat, View strikingMinion, View opposingMinion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(strikingMinion, "strikingMinion is null");
        Objects.requireNonNull(opposingMinion, "opposingMinion is null");
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.negatesOpposingCombatEnds(game, combat, source, strikingMinion, opposingMinion)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Sums additional blood/life surcharges required when {@code striker} declares
     * {@code candidate} strike against {@code opponent}.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param striker   striking minion view
     * @param opponent  opposing combatant view
     * @param candidate strike candidate being evaluated
     * @return non-negative cumulative extra blood/life surcharge
     */
    static int strikeDeclarationExtraCost(
            Game game,
            CombatView combat,
            View striker,
            View opponent,
            net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(striker, "striker is null");
        if (opponent == null || candidate == null
                || candidate.kind() == net.vekn.vtes.enums.StrikeKind.NONE) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += Math.max(0, mod.strikeDeclarationExtraCost(game, combat, source, striker, opponent, candidate));
            }
        }
        return total;
    }

    /**
     * Collects and adds normal-strike-resolution environmental damage packets from active in-play
     * {@link CombatModifier}s against {@code victim} (e.g., {@code Mambo Jeanne} {@code 200908}).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param victim target combatant minion view
     */
    static void applyNormalStrikeEnvironmentalDamage(Game game, CombatView combat, View victim) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        if (victim == null) {
            return;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                int dmg = Math.max(0, mod.normalStrikeEnvironmentalDamage(game, combat, source, victim));
                if (dmg > 0) {
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(victim.id())
                            .sourceKind(net.vekn.vtes.enums.DamageSourceKind.CARD)
                            .sourceEntityId(source.id())
                            .sourceCardId(source.optionalString(net.vekn.vtes.views.Attributes.CARD_ID).orElse(null))
                            .damageType(net.vekn.vtes.enums.DamageType.NORMAL)
                            .initialAmount(dmg)
                            .build());
                }
            }
        }
    }

    /**
     * Tests whether {@code striker} may optionally declare {@link net.vekn.vtes.enums.StrikeKind#NONE}
     * against {@code opponent}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking minion view
     * @param opponent opposing combatant view
     * @return {@code true} if no-strike is permitted
     */
    static boolean allowsOptionalNoStrike(
            Game game, CombatView combat, View striker, View opponent) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        Objects.requireNonNull(striker, "striker is null");
        if (opponent == null) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.allowsOptionalNoStrike(game, combat, source, striker, opponent)) {
                    return true;
                }
            }
        }
        if (combat.committedStrikeSource(striker.id()).isEmpty()
                && striker.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !isPermanentSuppressed(game, att)
                && "101525".equals(att.optionalString(net.vekn.vtes.views.Attributes.CARD_ID).orElse(null))
                && att.optionalBoolean(net.vekn.vtes.views.Attributes.PUTREFACTION_SUPERIOR_ACTIVE, false))) {
            return true;
        }
        return false;
    }

    /**
     * Tests whether any active in-play {@link CombatModifier} forbids {@code pressingMinion}
     * from pressing to continue combat.
     *
     * @param game           current game instance
     * @param combat         active combat view
     * @param pressingMinion minion attempting to press to continue combat
     * @return {@code true} if pressing to continue combat is forbidden
     */
    static boolean forbidsOpposingPressToContinue(
            Game game, CombatView combat, View pressingMinion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(combat, "combat is null");
        if (pressingMinion == null) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.forbidsOpposingPressToContinue(game, combat, source, pressingMinion)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Aggregates signed incoming combat damage deltas across all active in-play
     * {@link CombatModifier}s for {@code packet} targeting {@code target}.
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param packet incoming damage packet
     * @param target damaged minion view
     * @return summed signed damage delta
     */
    static int totalIncomingDamageDelta(
            Game game, CombatView combat, DamagePacket packet, View target) {
        Objects.requireNonNull(game, "game is null");
        if (packet == null || target == null) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.incomingDamageDelta(game, combat, source, packet, target);
            }
        }
        return total;
    }

    /**
     * Aggregates signed post-combat damage deltas across all active in-play
     * {@link CombatModifier}s for damage inflicted by {@code attacker} on {@code target}.
     *
     * @param game     current game instance
     * @param combat   active combat view, may be null
     * @param attacker damaging source minion view, may be null
     * @param target   damaged minion view
     * @return summed signed damage delta
     */
    static int totalIncomingPostCombatDamageDelta(
            Game game, CombatView combat, View attacker, View target) {
        Objects.requireNonNull(game, "game is null");
        if (target == null) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                total += mod.incomingPostCombatDamageDelta(game, combat, source, attacker, target);
            }
        }
        return total;
    }

    /**
     * Evaluates any active persistent base-strength reset for {@code minion} (e.g., {@code Erosion}
     * {@code 100658} resetting base strength to {@code 0} while preserving inherent and attached
     * modifiers per {@code [LSJ 19971211-2]}).
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param minion minion view whose base strength is evaluated
     * @return optional base strength reset value
     */
    static Optional<Integer> baseStrengthReset(Game game, CombatView combat, View minion) {
        Objects.requireNonNull(game, "game is null");
        if (minion == null) {
            return Optional.empty();
        }
        Optional<Integer> reset = Optional.empty();
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                Optional<Integer> val = mod.baseStrengthReset(game, combat, source, minion);
                if (val.isPresent()) {
                    reset = val;
                }
            }
        }
        return reset;
    }

    /**
     * Tests whether any active in-play {@link CombatModifier} forbids {@code minion} from using
     * melee weapons (e.g., {@code Erosion} {@code 100658}).
     *
     * @param game   current game instance
     * @param combat active combat view, may be null
     * @param minion minion view attempting to use a melee weapon
     * @return {@code true} if melee weapons are forbidden
     */
    static boolean isMeleeWeaponForbidden(Game game, CombatView combat, View minion) {
        Objects.requireNonNull(game, "game is null");
        if (minion == null) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (CombatModifier mod : modifiersOf(source)) {
                if (mod.isMeleeWeaponForbidden(game, combat, source, minion)) {
                    return true;
                }
            }
        }
        return false;
    }
}
