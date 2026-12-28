package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ClientCombatLogEntry;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.utils.Conversions;

import java.util.*;

/**
 * Package-private companion helper extracting combat log formatting, restriction queries,
 * damage-packet/ammo helpers, and effect bookkeeping out of {@link CombatView} to keep
 * {@code CombatView} well below the 300 KB source-file limit.
 */
public final class CombatStateSupport {

    private CombatStateSupport() {
    }

    static boolean isEquipmentForbidden(CombatView combat, UUID minionId) {
        if (minionId == null) {
            return false;
        }
        Game game = combat.game();
        if (game.hasView(minionId)) {
            View minion = game.getView(minionId);
            if ("102326".equals(minion.optionalString(Attributes.CARD_ID).orElse(null))
                    || minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                    || minion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                    || minion.booleanValue(Attributes.CANNOT_USE_EQUIPMENT, false).value()) {
                return true;
            }
        }
        if (combat.attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().equipmentForbidden())) {
            return true;
        }
        // Spiritual Protector (101853) [TOM 19951208-2]: opposing minion cannot use equipment when
        // combat resulted from a block, for as long as Spiritual Protector remains active on opponent.
        if (combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false) && combat.isCombatant(minionId)) {
            UUID oppId = combat.opposingMinionId(minionId);
            if (oppId != null && game.hasView(oppId)) {
                View opp = game.getView(oppId);
                if (!opp.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                        && opp.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "101853".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isWeaponForbidden(CombatView combat, UUID minionId) {
        if (minionId == null) {
            return false;
        }
        if (isEquipmentForbidden(combat, minionId)) {
            return true;
        }
        boolean selfForbidden = combat.attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().selfWeaponsForbidden());
        if (selfForbidden) {
            return true;
        }
        UUID oppId = combat.isCombatant(minionId) ? combat.opposingMinionId(minionId) : null;
        if (oppId == null) {
            return false;
        }
        return combat.attachedEffects().stream()
                .filter(e -> oppId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().opponentWeaponsForbidden());
    }

    static boolean isManeuverToCloseForbidden(CombatView combat, UUID minionId) {
        if (minionId == null) {
            return false;
        }
        Game game = combat.game();
        if (game.hasView(minionId) && combat.isCombatant(minionId)) {
            View minion = game.getView(minionId);
            UUID oppId = combat.opposingMinionId(minionId);
            View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
            if (CombatModifier.isManeuverToCloseForbidden(game, combat, minion, opp)) {
                return true;
            }
        }
        return combat.attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> "101960:inf".equals(e.definition().id())
                        || e.definition().maneuverToCloseForbidden());
    }

    static boolean isManeuverToLongForbidden(CombatView combat, UUID minionId) {
        if (minionId == null) {
            return false;
        }
        Game game = combat.game();
        if (game.hasView(minionId)) {
            View minion = game.getView(minionId);
            if (minion.booleanValue(Attributes.CANNOT_MANEUVER_TO_LONG, false).value()
                    || (!minion.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, minion)
                    && minion.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_MANEUVER_TO_LONG)))
                    .orElse(false))) {
                return true;
            }
        }
        return combat.attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().maneuverToLongForbidden());
    }

    static boolean isPressToEndForbidden(CombatView combat, UUID minionId) {
        if (minionId == null) {
            return false;
        }
        Game game = combat.game();
        if (game.hasView(minionId)) {
            View minion = game.getView(minionId);
            if (minion.booleanValue(Attributes.CANNOT_PRESS_TO_END, false).value()
                    || (!minion.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, minion)
                    && minion.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_PRESS_TO_END)))
                    .orElse(false))) {
                return true;
            }
        }
        return combat.attachedEffects().stream()
                .filter(e -> minionId.equals(e.subjectId().orElse(null)))
                .anyMatch(e -> e.definition().pressToEndForbidden());
    }

    static boolean isStrikeAttemptingAggravatedDamage(CombatView combat, UUID strikerId) {
        if (strikerId == null || !combat.isCombatant(strikerId)) {
            return false;
        }
        DeclaredStrike strike = combat.declaredStrike(strikerId).orElse(null);
        if (strike == null) {
            return false;
        }
        Game game = combat.game();
        CombatRange currentRange = combat.range();
        boolean allVampAgg = combat.optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false);
        UUID opponentId = combat.opposingMinionId(strikerId);
        View strikerView = game.hasView(strikerId) ? game.getView(strikerId) : null;
        View opponentView = opponentId != null && game.hasView(opponentId) ? game.getView(opponentId) : null;
        boolean clanAgg = hasAggravatedAgainstClan(game, strikerView, opponentView);
        return switch (strike.kind()) {
            case HAND_STRIKE -> {
                UUID meleeWeaponId = strike.weaponCardId();
                if (meleeWeaponId == null && strike.sourceCardId() != null && game.hasView(strike.sourceCardId())) {
                    View srcEff = game.getView(strike.sourceCardId());
                    meleeWeaponId = srcEff.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .filter(id -> game.getView(id).optionalCard()
                                    .flatMap(Card::weaponDefinition)
                                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                    .orElse(false))
                            .orElse(null);
                }
                if (meleeWeaponId != null && game.hasView(meleeWeaponId)) {
                    Optional<WeaponDefinition> weaponDef = game.getView(meleeWeaponId)
                            .optionalCard()
                            .flatMap(Card::weaponDefinition);
                    Optional<StrikeDefinition> strikeDef = weaponDef.map(WeaponDefinition::strike);
                    boolean meleeAgg = hasAggravatedMeleeWeapon(combat, strikerId, meleeWeaponId);
                    yield currentRange == CombatRange.CLOSE
                            && strikeDef.isPresent()
                            && strikeDef.get().usableAt(currentRange)
                            && (strikeDef.get().damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                            || meleeAgg
                            || ((allVampAgg || clanAgg)
                            && (strikeDef.get().fixedDamage().orElse(0) > 0
                            || strikeDef.get().bonusDamage().isPresent())));
                }
                yield currentRange == CombatRange.CLOSE
                        && (combat.handStrikeDamageType(strikerId) == DamageType.AGGRAVATED
                        || combat.resolveStrikeDefinitionPublic(
                                strikerId, strike.sourceCardId(), strike.strikeDefinitionId())
                        .flatMap(StrikeDefinition::damageType)
                        .map(dt -> dt == DamageType.AGGRAVATED)
                        .orElse(false)
                        || allVampAgg || clanAgg);
            }
            case WEAPON_STRIKE -> {
                UUID weaponId = strike.weaponCardId();
                if (weaponId == null || !game.hasView(weaponId)) {
                    yield false;
                }
                Optional<WeaponDefinition> weaponDef = game.getView(weaponId)
                        .optionalCard()
                        .flatMap(Card::weaponDefinition);
                Optional<StrikeDefinition> strikeDef = weaponDef.map(WeaponDefinition::strike);
                boolean meleeAgg = weaponDef
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false)
                        && hasAggravatedMeleeWeapon(combat, strikerId, weaponId);
                boolean ammoAgg = ammoAggravatedBonusForWeapon(combat, strikerId, weaponId) > 0;
                yield strikeDef.isPresent()
                        && strikeDef.get().usableAt(currentRange)
                        && (strikeDef.get().damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                        || meleeAgg
                        || ammoAgg
                        || ((allVampAgg || clanAgg)
                        && (strikeDef.get().fixedDamage().orElse(0) > 0
                        || strikeDef.get().bonusDamage().isPresent())));
            }
            case SPECIAL -> {
                if (strike.strikeDefinitionId() != null
                        && ("101508".equals(strike.strikeDefinitionId())
                        || strike.strikeDefinitionId().startsWith("101508:"))) {
                    yield false;
                }
                Optional<StrikeDefinition> strikeDef = combat.resolveStrikeDefinitionPublic(
                        strikerId, strike.sourceCardId(), strike.strikeDefinitionId());
                yield strikeDef.isPresent()
                        && strikeDef.get().usableAt(currentRange)
                        && (strikeDef.get().damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)
                        || ((allVampAgg || clanAgg)
                        && (strikeDef.get().fixedDamage().orElse(0) > 0
                        || strikeDef.get().bonusDamage().isPresent())));
            }
            default -> false;
        };
    }

    private static boolean hasAggravatedAgainstClan(Game game, View strikerView, View opponentView) {
        if (strikerView == null || opponentView == null
                || strikerView.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, strikerView)) {
            return false;
        }
        String aggClans = strikerView.get(Attributes.AGGRAVATED_DAMAGE_AGAINST_CLAN);
        if (aggClans == null || aggClans.isBlank()) {
            return false;
        }
        for (String token : aggClans.split(",")) {
            if (Clan.fromName(token)
                    .map(c -> CardRequirements.hasClan(c).test(game, opponentView))
                    .orElse(false)) {
                return true;
            }
        }
        return false;
    }

    static boolean isRotschreckTargetEligible(CombatView combat, UUID targetMinionId) {
        if (targetMinionId == null || !combat.isCombatant(targetMinionId) || combat.isFrenzyBlocked(targetMinionId)) {
            return false;
        }
        if (combat.step() != CombatStep.CHOOSE_STRIKES && combat.step() != CombatStep.RESOLVE_STRIKES) {
            return false;
        }
        Game game = combat.game();
        if (!game.hasView(targetMinionId)) {
            return false;
        }
        View target = game.getView(targetMinionId);
        if (!CardRequirements.isVampire().test(game, target)) {
            return false;
        }
        UUID opponentId = combat.opposingMinionId(targetMinionId);
        return opponentId != null && isStrikeAttemptingAggravatedDamage(combat, opponentId);
    }

    static boolean hasAggravatedMeleeWeapon(CombatView combat, UUID strikerId, UUID weaponId) {
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().aggravatedMeleeWeapon()) {
                Optional<UUID> scopedWeapon = effect.optionalId(Attributes.TARGET_CARD);
                if (scopedWeapon.isEmpty() || scopedWeapon.get().equals(weaponId)) {
                    return true;
                }
            }
        }
        return false;
    }

    static int aggravatedMeleeWeaponBonus(CombatView combat, UUID strikerId, UUID weaponId) {
        int bonus = 0;
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().aggravatedMeleeWeapon()) {
                Optional<UUID> scopedWeapon = effect.optionalId(Attributes.TARGET_CARD);
                if (scopedWeapon.isEmpty() || scopedWeapon.get().equals(weaponId)) {
                    bonus += effect.optionalInteger(Attributes.COUNTERS, 0);
                }
            }
        }
        return bonus;
    }

    static int ammoAggravatedBonusForWeapon(CombatView combat, UUID strikerId, UUID weaponId) {
        if (strikerId == null || weaponId == null) {
            return 0;
        }
        int total = 0;
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().ammoAggravatedBonus() > 0) {
                Optional<UUID> scopedWeapon = effect.optionalId(Attributes.TARGET_CARD);
                if (scopedWeapon.isEmpty() || scopedWeapon.get().equals(weaponId)) {
                    total += effect.definition().ammoAggravatedBonus();
                }
            }
        }
        return total;
    }

    static void applyAmmoEffectsAfterWeaponStrike(
            CombatView combat, UUID strikerId, UUID weaponId, DeclaredStrike opposing, boolean weaponSuppressed) {
        if (strikerId == null || weaponId == null) {
            return;
        }
        Game game = combat.game();
        UUID oppId = combat.opposingMinionId(strikerId);
        boolean burnWeapon = false;
        boolean consumedAny = false;
        for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
            if (!game.hasView(effect.id())) {
                continue;
            }
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().ammoAggravatedBonus() > 0) {
                Optional<UUID> scopedWeapon = effect.optionalId(Attributes.TARGET_CARD);
                if (scopedWeapon.isEmpty() || scopedWeapon.get().equals(weaponId)) {
                    int aggBonus = effect.definition().ammoAggravatedBonus();
                    if (!weaponSuppressed && opposing.kind() != StrikeKind.DODGE
                            && !hasStrikesAndRetainersNoEffect(combat, oppId)) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(strikerId)
                                .sourceCardId(effect.optionalCardId().orElse(null))
                                .weaponEntityId(weaponId)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(aggBonus)
                                .build());
                    }
                    if ("100580:dbr".equals(effect.definition().id())) {
                        burnWeapon = true;
                    }
                    if (effect.usesRemaining() > 0 && effect.consumeUse()) {
                        consumedAny = true;
                    }
                }
            }
        }
        if (burnWeapon && game.hasView(weaponId)) {
            View weapon = game.getView(weaponId);
            if (weapon.isInPlay()) {
                StandardGameActions.burnPermanentToAshHeap(game, weapon);
            }
        }
        if (consumedAny) {
            combat.reconcile();
        }
    }

    static void consumeFiniteAggravatedStrikeEffects(
            CombatView combat, UUID strikerId, boolean isHandStrike, UUID weaponId) {
        boolean consumedAny = false;
        for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject)) && effect.usesRemaining() > 0) {
                boolean matches = isHandStrike
                        ? effect.definition().aggravatedHandDamage()
                        : effect.definition().aggravatedMeleeWeapon()
                        && (effect.optionalId(Attributes.TARGET_CARD).isEmpty()
                        || effect.optionalId(Attributes.TARGET_CARD).get().equals(weaponId));
                if (matches && effect.consumeUse()) {
                    consumedAny = true;
                }
            }
        }
        if (consumedAny) {
            combat.reconcile();
        }
    }

    static boolean isImmuneToNonAggravatedDamage(CombatView combat, UUID targetId) {
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || targetId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().immuneToNonAggravatedDamage()) {
                return true;
            }
        }
        return false;
    }

    static boolean isImmuneToAggravatedDamage(CombatView combat, UUID targetId) {
        if (targetId == null) {
            return false;
        }
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || targetId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().immuneToAggravatedDamage()) {
                return true;
            }
        }
        return combat.parentAction()
                .map(a -> a.optionalString(Attributes.JUA_VEMA_ACTION_IMMUNE_AGG).orElse(""))
                .map(raw -> !raw.isBlank() && Arrays.stream(raw.split(","))
                        .map(String::trim)
                        .anyMatch(targetId.toString()::equals))
                .orElse(false);
    }

    static boolean isGrappleCardForbidden(CombatView combat, UUID minionId) {
        if (minionId == null || !combat.isCombatant(minionId)) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(minionId);
        if (oppId == null) {
            return false;
        }
        for (CombatEffectView effect : combat.attachedEffects()) {
            if (oppId.equals(effect.subjectId().orElse(null))
                    && effect.hasRemainingUses()
                    && effect.definition().forbidsGrappleCards()) {
                return true;
            }
        }
        return false;
    }

    static void applyOnDamageQueuedHooks(CombatView combat) {
        Game game = combat.game();
        for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
            if (!game.hasView(effect.id())) {
                continue;
            }
            boolean suppressedSource = effect.sourceCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .map(v -> CombatModifier.isPermanentSuppressed(game, v))
                    .orElse(false);
            if (!suppressedSource) {
                effect.definition().onDamageQueued(game, combat, effect);
            }
        }
    }

    static int gunStrikeCountThisCombat(CombatView combat, UUID gunId) {
        if (gunId == null) {
            return 0;
        }
        return readIntMap(combat, Attributes.GUN_STRIKE_COUNTS_COMBAT)
                .getOrDefault(gunId.toString(), 0);
    }

    static void incrementGunStrikeCountThisCombat(CombatView combat, UUID gunId) {
        if (gunId == null) {
            return;
        }
        Map<String, Integer> map = readIntMap(combat, Attributes.GUN_STRIKE_COUNTS_COMBAT);
        map.merge(gunId.toString(), 1, Integer::sum);
        writeIntMap(combat, Attributes.GUN_STRIKE_COUNTS_COMBAT, map);
    }

    static void applyNextRoundRangeLock(CombatView combat) {
        boolean neutralGuardLong = combat.optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false);
        boolean stormSewersClose = combat.optionalBoolean(Attributes.STORM_SEWERS_CLOSE, false);
        String lockRange = combat.optionalString(Attributes.NEXT_ROUND_RANGE_LOCK).orElse("");
        boolean skipDetermine = combat.optionalBoolean(Attributes.NEXT_ROUND_SKIP_DETERMINE_RANGE, false);
        combat.set(Attributes.NEXT_ROUND_RANGE_LOCK, (String) null);
        combat.set(Attributes.NEXT_ROUND_SKIP_DETERMINE_RANGE, (String) null);

        CombatRange nextRange;
        boolean setRangeThisRound = false;
        if ("CLOSE".equalsIgnoreCase(lockRange)) {
            nextRange = CombatRange.CLOSE;
            setRangeThisRound = skipDetermine;
        } else if ("LONG".equalsIgnoreCase(lockRange)) {
            nextRange = CombatRange.LONG;
            setRangeThisRound = skipDetermine;
        } else if (stormSewersClose) {
            nextRange = CombatRange.CLOSE;
            setRangeThisRound = true;
        } else if (neutralGuardLong) {
            nextRange = CombatRange.LONG;
            setRangeThisRound = true;
        } else {
            nextRange = CombatRange.CLOSE;
        }
        combat.setRange(nextRange);
        combat.clearRoundTrackers();
        if (setRangeThisRound) {
            combat.set(Attributes.RANGE_SET_THIS_ROUND, true);
        }
    }

    static void recordCombatBloodLostToDamage(CombatView combat, UUID targetId, int amount) {
        if (targetId == null || amount <= 0 || !combat.isCombatant(targetId)) {
            return;
        }
        String key = combat.isActingMinion(targetId)
                ? Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_COMBAT
                : Attributes.DEFENDING_BLOOD_LOST_TO_DAMAGE_COMBAT;
        combat.set(key, combat.optionalInteger(key, 0) + amount);
    }

    static int bloodLostToDamageThisCombat(CombatView combat, UUID targetId) {
        if (targetId == null || !combat.isCombatant(targetId)) {
            return 0;
        }
        String key = combat.isActingMinion(targetId)
                ? Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_COMBAT
                : Attributes.DEFENDING_BLOOD_LOST_TO_DAMAGE_COMBAT;
        return combat.optionalInteger(key, 0);
    }

    static void stampUsedDisciplinesOnNewPackets(CombatView combat, int startIdx, String usedDisciplines) {
        if (usedDisciplines == null || usedDisciplines.isBlank()) {
            return;
        }
        List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
        if (startIdx >= after.size()) {
            return;
        }
        boolean modified = false;
        for (int i = startIdx; i < after.size(); i++) {
            DamagePacket pkt = after.get(i);
            if (pkt.usedDisciplines() == null) {
                after.set(i, pkt.withUsedDisciplines(usedDisciplines));
                modified = true;
            }
        }
        if (modified) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
        }
    }

    static int[] applyFleshOfMarble(
            CombatView combat,
            UUID targetId,
            List<DamagePacket> packets,
            int normalTotal,
            int strikeAggTotal,
            int envAggTotal,
            boolean beforeConversion) {
        if (!combat.isCombatant(targetId)) {
            return new int[]{normalTotal, strikeAggTotal, envAggTotal};
        }
        CombatEffectView supEff = combat.attachedEffects().stream()
                .filter(e -> "100749:sup".equals(e.definition().id())
                        && (e.subjectId().isEmpty() || targetId.equals(e.subjectId().orElse(null))))
                .findFirst()
                .orElse(null);
        CombatEffectView infEff = supEff == null ? combat.attachedEffects().stream()
                .filter(e -> "100749:inf".equals(e.definition().id())
                        && (e.subjectId().isEmpty() || targetId.equals(e.subjectId().orElse(null))))
                .findFirst()
                .orElse(null) : null;
        if (supEff == null && infEff == null) {
            return new int[]{normalTotal, strikeAggTotal, envAggTotal};
        }
        // Compute unpreventable / non-Protean-preventable floors so Flesh of Marble never prevents
        // unpreventable damage or damage restricted to non-Protean disciplines.
        Set<String> proDisc = Set.of("pro");
        int unprevNormal = 0;
        int unprevStrikeAgg = 0;
        int unprevEnvAgg = 0;
        for (DamagePacket p : packets) {
            if (p.remaining() <= 0) {
                continue;
            }
            if (p.unpreventable() || !p.allowsPreventionByDisciplines(proDisc)) {
                if (p.damageType() == DamageType.NORMAL) {
                    unprevNormal += p.remaining();
                } else if (p.sourceKind() == DamageSourceKind.MINION) {
                    unprevStrikeAgg += p.remaining();
                } else {
                    unprevEnvAgg += p.remaining();
                }
            }
        }
        boolean alreadyDamaged = combat.damageInflictedThisRound(targetId) > 0;
        if (beforeConversion) {
            // [LSJ 20040812-2] [PIB 20130327]: Inferior [pro] runs BEFORE agg->normal conversion
            // so aggravated damage treated as normal cannot be prevented by [pro].
            if (infEff != null) {
                int prevNormal = Math.max(0, normalTotal - unprevNormal);
                int totalAgg = strikeAggTotal + envAggTotal;
                int keptPrevNormal;
                if (alreadyDamaged || totalAgg > 0 || unprevNormal > 0) {
                    keptPrevNormal = 0;
                } else {
                    keptPrevNormal = Math.min(1, prevNormal);
                }
                normalTotal = unprevNormal + keptPrevNormal;
            }
            return new int[]{normalTotal, strikeAggTotal, envAggTotal};
        }
        if (supEff != null) {
            // [PRO]: Prevent all damage in excess of 1 (preventable portion only).
            int totalAgg = strikeAggTotal + envAggTotal;
            int prevNormal = Math.max(0, normalTotal - unprevNormal);
            int prevAgg = Math.max(0, totalAgg - (unprevStrikeAgg + unprevEnvAgg));
            int unprevTotal = unprevNormal + unprevStrikeAgg + unprevEnvAgg;
            if (alreadyDamaged || unprevTotal >= 1) {
                normalTotal = unprevNormal;
                strikeAggTotal = unprevStrikeAgg;
                envAggTotal = unprevEnvAgg;
            } else if (prevNormal + prevAgg > 1) {
                // [LSJ 20021001]: Preventing vampire may choose which 1 point of damage to take.
                boolean keepAgg = supEff.optionalBoolean(Attributes.FLESH_OF_MARBLE_KEEP_AGG, false);
                if (keepAgg && prevAgg > 0) {
                    normalTotal = unprevNormal;
                    if (strikeAggTotal > unprevStrikeAgg) {
                        strikeAggTotal = unprevStrikeAgg + 1;
                        envAggTotal = unprevEnvAgg;
                    } else {
                        strikeAggTotal = unprevStrikeAgg;
                        envAggTotal = unprevEnvAgg + 1;
                    }
                } else if (prevNormal > 0) {
                    normalTotal = unprevNormal + 1;
                    strikeAggTotal = unprevStrikeAgg;
                    envAggTotal = unprevEnvAgg;
                } else {
                    normalTotal = unprevNormal;
                    if (strikeAggTotal > unprevStrikeAgg) {
                        strikeAggTotal = unprevStrikeAgg + 1;
                        envAggTotal = unprevEnvAgg;
                    } else {
                        strikeAggTotal = unprevStrikeAgg;
                        envAggTotal = unprevEnvAgg + 1;
                    }
                }
            }
        }
        return new int[]{normalTotal, strikeAggTotal, envAggTotal};
    }

    static void cancelAfterCombatEffectMarkers(CombatView combat) {
        combat.set(Attributes.ILLUSIONS_OF_THE_KINDRED_PENDING, (String) null);
        combat.set(Attributes.FORM_OF_MIST_SUP_STRIKER, (UUID) null);
        combat.set(Attributes.OUBLIETTE_PENDING_TARGETS, (String) null);
        combat.set(Attributes.MERCY_FOR_THE_WEAK_PENDING_TARGET, (String) null);
        combat.set(Attributes.MORPHEAN_BLOW_PENDING, (String) null);
        combat.set(Attributes.MUMMIFY_PENDING_ATTACH, (String) null);
        combat.set(Attributes.SERPENTS_NUMBING_KISS_PENDING, (String) null);
        combat.set(Attributes.SAVE_FACE_PENDING, (String) null);
        combat.set(Attributes.UNHOLY_PENANCE_PENDING, (String) null);
        for (CombatEffectView effect : combat.attachedEffects()) {
            String defId = effect.definition().id();
            if (defId.startsWith("101128:") || defId.startsWith("101637:")) {
                effect.set(Attributes.COUNTERS, 0);
            } else if (defId.startsWith("102279:")) {
                effect.set(Attributes.STRIKE_RESOLVED, false);
            }
        }
    }

    static void cleanupIllusionMinionsAfterCombat(Game game) {
        if (game == null) {
            return;
        }
        boolean removedAny = false;
        for (View v : game.views().toList()) {
            if (v.optionalBoolean(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, false)
                    && v.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
                v.set(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, (String) null);
                v.set(Attributes.NON_CONTESTING, (String) null);
                v.moveTo(Region.REMOVED);
                removedAny = true;
            }
        }
        if (removedAny) {
            game.reconcile();
        }
    }

    static boolean hasTreatStrikeAggravatedAsNormal(CombatView combat, UUID targetId) {
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || targetId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().treatStrikeAggravatedAsNormal()) {
                return true;
            }
        }
        return false;
    }

    static boolean hasStrikesAndRetainersNoEffect(CombatView combat, UUID targetId) {
        if (targetId == null) {
            return false;
        }
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || targetId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().strikesAndRetainersHaveNoEffect()) {
                return true;
            }
        }
        return false;
    }

    static int incomingDamageBonus(CombatView combat, UUID targetId) {
        if (targetId == null) {
            return 0;
        }
        int bonus = 0;
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || targetId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().incomingDamageBonus() > 0) {
                bonus += effect.definition().incomingDamageBonus();
            }
        }
        return bonus;
    }

    static int effectStrikeDeclarationExtraCost(CombatView combat, UUID strikerId) {
        if (strikerId == null) {
            return 0;
        }
        int extra = 0;
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().strikeDeclarationExtraCost() > 0) {
                extra += effect.definition().strikeDeclarationExtraCost();
            }
        }
        return extra;
    }

    static boolean effectAllowsOptionalNoStrike(CombatView combat, UUID strikerId) {
        if (strikerId == null) {
            return false;
        }
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || strikerId.equals(subject))
                    && effect.hasRemainingUses()
                    && effect.definition().allowsOptionalNoStrike()) {
                return true;
            }
        }
        return false;
    }

    static Set<String> preventionSourceDisciplines(Game game, View sourceView) {
        if (sourceView == null) {
            return Set.of();
        }
        if (sourceView instanceof CombatEffectView effView) {
            String usedDiscs = effView.optionalString(Attributes.EFFECT_USED_DISCIPLINES).orElse("");
            if (!usedDiscs.isBlank()) {
                Set<String> parsed = new LinkedHashSet<>();
                for (String token : usedDiscs.split(",")) {
                    String trimmed = token.trim().toLowerCase(Locale.ROOT);
                    if (!trimmed.isEmpty()) {
                        parsed.add(trimmed);
                    }
                }
                if (!parsed.isEmpty()) {
                    return parsed;
                }
            }
        }
        Card card = null;
        if (sourceView instanceof CombatEffectView effView) {
            String cardId = effView.optionalCardId().orElse(null);
            if (cardId != null) {
                card = game.cards().byId(cardId);
            }
            if (card == null) {
                card = effView.sourceCardId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .flatMap(View::optionalCard)
                        .orElse(null);
            }
        } else {
            card = sourceView.optionalCard().orElse(null);
        }
        if (card == null) {
            return Set.of();
        }
        Set<String> discs = new LinkedHashSet<>();
        card.gameActions(game).forEach(ga -> {
            for (String d : ga.requiredDisciplines()) {
                if (d != null && !d.isBlank()) {
                    discs.add(d.trim().toLowerCase(Locale.ROOT));
                }
            }
        });
        for (String d : net.vekn.vtes.cards.Disciplines.ALL) {
            if (card.get(d) != null) {
                discs.add(d.toLowerCase(Locale.ROOT));
            }
        }
        return discs;
    }

    static void checkEyeOfHeavenBurnWatch(CombatView combat) {
        String raw = combat.optionalString(Attributes.EYE_OF_HEAVEN_BURN_WATCH).orElse("");
        if (raw.isBlank()) {
            return;
        }
        combat.set(Attributes.EYE_OF_HEAVEN_BURN_WATCH, (String) null);
        Game game = combat.game();
        for (String entry : raw.split(",")) {
            String[] parts = entry.split(":", -1);
            if (parts.length < 2) {
                continue;
            }
            try {
                UUID strikerId = UUID.fromString(parts[0].trim());
                UUID controllerId = UUID.fromString(parts[1].trim());
                boolean burned = combat.pendingRegionChange(strikerId)
                        .map(c -> c.targetRegion() == Region.ASH_HEAP)
                        .orElse(false)
                        || (game.hasView(strikerId)
                        && game.getView(strikerId).optionalEnum(Attributes.REGION, Region.class, null)
                        == Region.ASH_HEAP);
                if (burned && game.hasView(controllerId)) {
                    PlayerView ctrl = game.view().player(controllerId);
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 2);
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed entries
            }
        }
    }

    static void applyPendingBonecraftAttach(CombatView combat) {
        String raw = combat.optionalString(Attributes.PENDING_BONECRAFT_ATTACH).orElse("");
        if (raw.isBlank()) {
            return;
        }
        combat.set(Attributes.PENDING_BONECRAFT_ATTACH, (String) null);
        String[] parts = raw.split(":", -1);
        if (parts.length < 3) {
            return;
        }
        UUID cardId = UUID.fromString(parts[0]);
        UUID targetId = UUID.fromString(parts[1]);
        int penalty = Integer.parseInt(parts[2]);
        Game game = combat.game();
        View card = game.hasView(cardId) ? game.getView(cardId) : null;
        View target = game.hasView(targetId) ? game.getView(targetId) : null;
        if (card == null || target == null) {
            return;
        }
        Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
        boolean burned = targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED
                || combat.pendingRegionChange(targetId).map(c -> c.targetRegion() == Region.ASH_HEAP
                || c.targetRegion() == Region.REMOVED).orElse(false);
        if (burned) {
            return;
        }
        card.set(Attributes.REGION, Region.IN_PLAY);
        card.set(Attributes.ATTACHED_TO, targetId);
        card.set(Attributes.CONTROLLER, target.controllerId());
        card.set(Attributes.EFFECT_LEVEL,
                penalty >= 2 ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR);
        card.syncProvidedGameActions();
        game.reconcile();
    }

    static Map<String, Integer> readIntMap(CombatView combat, String attribute) {
        String raw = combat.optionalString(attribute).orElse("");
        Map<String, Integer> result = new LinkedHashMap<>();
        if (raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",", -1)) {
            int eq = entry.lastIndexOf('=');
            if (eq > 0 && eq < entry.length() - 1) {
                try {
                    result.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed map entries
                }
            }
        }
        return result;
    }

    static void writeIntMap(CombatView combat, String attribute, Map<String, Integer> map) {
        if (map == null || map.isEmpty()) {
            combat.set(attribute, (String) null);
            return;
        }
        List<String> parts = new ArrayList<>(map.size());
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            parts.add(e.getKey() + "=" + e.getValue());
        }
        combat.set(attribute, String.join(",", parts));
    }

    static void recordCombatLog(CombatView combat, String kind, UUID actorMinionId, String message) {
        if (kind == null || kind.isBlank() || message == null || message.isBlank()) {
            return;
        }
        String sanitizedKind = kind.trim().replace("|", "/").replace("\n", " ");
        String sanitizedMsg = message.trim().replace("|", "/").replace("\n", " ");
        String actorStr = actorMinionId != null ? actorMinionId.toString() : "";
        String row = combat.round() + "|" + combat.step().name() + "|" + sanitizedKind + "|" + actorStr + "|" + sanitizedMsg;
        String existing = combat.optionalString(Attributes.COMBAT_LOG).orElse("");
        combat.set(Attributes.COMBAT_LOG, existing.isBlank() ? row : existing + "\n" + row);
        recordCombatActionLogChild(combat, sanitizedKind, actorMinionId, sanitizedMsg);
    }

    private static void recordCombatActionLogChild(
            CombatView combat, String kind, UUID actorMinionId, String message) {
        Game game = combat.game();
        if (game.views().noneMatch(GameView.class::isInstance)) {
            return;
        }
        UUID parentLogId = resolveCombatParentLogId(combat);
        if (parentLogId == null) {
            return;
        }
        UUID playerId = actorMinionId != null
                ? game.views()
                .filter(v -> actorMinionId.equals(v.id()))
                .findFirst()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .filter(ctrlId -> game.views().anyMatch(v -> ctrlId.equals(v.id()) && v instanceof PlayerView))
                .orElse(combat.actingPlayerId())
                : combat.actingPlayerId();
        if (playerId == null) {
            return;
        }
        String label = switch (kind.toUpperCase(Locale.ROOT)) {
            case "STRIKE" -> "Strike";
            case "DAMAGE" -> "Combat damage";
            case "RANGE_CHANGE" -> "Range";
            case "PREVENTION" -> "Damage prevented";
            case "PRESS" -> "Press";
            case "ROUND" -> "Combat round";
            case "COMBAT_END" -> "Combat ended";
            default -> "Combat: " + kind.toLowerCase(Locale.ROOT).replace('_', ' ');
        };
        game.view().recordChildActionLog(
                parentLogId,
                playerId,
                actorMinionId,
                GameActionType.COMBAT,
                "combat_" + kind.toLowerCase(Locale.ROOT),
                label,
                null,
                message);
    }

    static UUID resolveCombatParentLogId(CombatView combat) {
        Optional<UUID> existing = combat.optionalId(Attributes.ACTION_LOG_ID);
        if (existing.isPresent()) {
            return existing.get();
        }
        GameView gv = combat.game().view();
        Optional<UUID> activeParent = gv.optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .or(() -> gv.optionalId(Attributes.CURRENT_MASTER_LOG_ID));
        if (activeParent.isPresent()) {
            combat.set(Attributes.ACTION_LOG_ID, activeParent.get());
            return activeParent.get();
        }
        UUID actorPlayer = combat.actingPlayerId();
        if (actorPlayer == null) {
            return null;
        }
        String actingName = combat.actingMinion().optionalCard().map(Card::name).orElse("Acting minion");
        String defendingName = combat.defendingMinion().optionalCard().map(Card::name).orElse("Defending minion");
        UUID rootId = gv.recordChildActionLog(
                null,
                actorPlayer,
                combat.actingMinionId(),
                GameActionType.COMBAT,
                "combat",
                "Combat",
                null,
                actingName + " vs " + defendingName);
        if (rootId != null) {
            combat.set(Attributes.ACTION_LOG_ID, rootId);
        }
        return rootId;
    }

    static List<ClientCombatLogEntry> combatLog(CombatView combat) {
        String raw = combat.optionalString(Attributes.COMBAT_LOG).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<ClientCombatLogEntry> entries = new ArrayList<>();
        for (String line : raw.split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", 5);
            if (parts.length < 5) {
                continue;
            }
            int parsedRound;
            try {
                parsedRound = Math.max(1, Integer.parseInt(parts[0].trim()));
            } catch (NumberFormatException e) {
                parsedRound = 1;
            }
            CombatStep parsedStep;
            try {
                parsedStep = CombatStep.valueOf(parts[1].trim());
            } catch (IllegalArgumentException e) {
                parsedStep = combat.step();
            }
            String kind = parts[2].trim();
            UUID actorId = parts[3].trim().isEmpty() ? null : Conversions.toId(parts[3].trim());
            String msg = parts[4];
            if (!kind.isEmpty() && !msg.isEmpty()) {
                entries.add(new ClientCombatLogEntry(parsedRound, parsedStep, kind, actorId, msg));
            }
        }
        return Collections.unmodifiableList(entries);
    }

    static String combatantDisplayName(CombatView combat, UUID minionId) {
        if (minionId == null) {
            return "Minion";
        }
        return combat.game().hasView(minionId)
                ? combat.game().getView(minionId).optionalCard()
                .map(Card::name)
                .orElseGet(() -> minionId.toString().substring(0, 8))
                : minionId.toString().substring(0, 8);
    }

    static String formatStrikeSummary(CombatView combat, DeclaredStrike declared) {
        if (declared == null) {
            return "";
        }
        String label = null;
        if (declared.weaponCardId() != null) {
            label = combatantDisplayName(combat, declared.weaponCardId());
        } else if (declared.sourceCardId() != null) {
            label = combatantDisplayName(combat, declared.sourceCardId());
        }
        String base = label != null ? label + " (" + declared.kind().name() + ")" : declared.kind().name();
        return declared.firstStrike() ? base + " [First Strike]" : base;
    }

    static DamagePacket normalizeAndFilterPendingDamagePacket(CombatView combat, DamagePacket packet) {
        Game game = combat.game();
        View target = combat.findViewById(packet.targetMinionId()).orElse(null);
        // Drink the Blood of Ahriman (100589) [ANK 20210324-2]: burn if ranged aggravated damage is
        // inflicted on bearer, even if prevented or bearer is immune to it.
        if (target != null
                && packet.damageType() == DamageType.AGGRAVATED
                && packet.initialAmount() > 0
                && isRangedDamagePacket(combat, packet)) {
            target.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && "100589".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList()
                    .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
        }
        if (target != null && CombatModifier.isImmuneToDamage(game, combat, packet, target)) {
            return null;
        }
        if (hasStrikesAndRetainersNoEffect(combat, packet.targetMinionId())
                && (packet.sourceKind() == DamageSourceKind.RETAINER
                || (packet.sourceKind() == DamageSourceKind.MINION
                && !packet.targetMinionId().equals(packet.sourceEntityId())))) {
            return null;
        }
        if (target != null
                && target.isInPlay()
                && !target.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, target)
                && "100335".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && target.attachedToId().map(packet.sourceEntityId()::equals).orElse(false)) {
            return null;
        }
        // [LSJ 20010627]: Minions and retainers immune to non-aggravated damage (e.g., Masquer,
        // Spiritual Protector, Ex Nihilo) take no non-aggravated damage (no spurious DAMAGE_RESOLUTION).
        if (target != null
                && packet.damageType() != DamageType.AGGRAVATED
                && !packet.ignoresNonAggravatedImmunity()
                && !target.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, target)
                && (target.booleanValue(Attributes.IMMUNE_TO_NON_AGGRAVATED, false).value()
                || target.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                .orElse(false))) {
            return null;
        }
        DamagePacket effectivePacket = packet;
        if (effectivePacket.sourceKind() == DamageSourceKind.RETAINER
                && effectivePacket.sourceEntityId() != null) {
            int retainerBonus = combat.findViewById(effectivePacket.sourceEntityId())
                    .map(v -> v.optionalInteger("retainerDamageBonus", 0))
                    .orElse(0);
            if (retainerBonus > 0) {
                effectivePacket = effectivePacket.withInitialAmount(effectivePacket.initialAmount() + retainerBonus);
            }
        }
        int incomingBonus = incomingDamageBonus(combat, effectivePacket.targetMinionId());
        if (incomingBonus > 0) {
            effectivePacket = effectivePacket.withInitialAmount(effectivePacket.initialAmount() + incomingBonus);
        }
        // Nephandus (101272) [PIB 20111017] [LSJ 20100519] [LSJ 20091123-2]: each strike or
        // damaging effect made by the opposing minion inflicts 1 less damage (non-environmental).
        if (target != null
                && !target.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, target)
                && "101272".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && effectivePacket.sourceKind() == DamageSourceKind.MINION
                && effectivePacket.initialAmount() > 0) {
            int reduced = effectivePacket.initialAmount() - 1;
            if (reduced <= 0) {
                return null;
            }
            effectivePacket = effectivePacket.withInitialAmount(reduced);
        }
        // Composable incoming damage deltas (e.g., Walks-With-Might 102141: -1 per strike or damaging effect).
        if (target != null && effectivePacket.initialAmount() > 0) {
            int incomingModDelta = CombatModifier.totalIncomingDamageDelta(game, combat, effectivePacket, target);
            if (incomingModDelta != 0) {
                int adjusted = effectivePacket.initialAmount() + incomingModDelta;
                if (adjusted <= 0) {
                    return null;
                }
                effectivePacket = effectivePacket.withInitialAmount(adjusted);
            }
        }
        // Remnant of the Endless Storm (101600): "If any effect does more than 2 damage to the Remnant,
        // ignore the excess."
        if (target != null
                && !target.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, target)
                && "101600".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && effectivePacket.initialAmount() > 2) {
            effectivePacket = effectivePacket.withInitialAmount(2);
        }
        if (effectivePacket.damageType() == DamageType.NORMAL
                && !effectivePacket.cannotBeAggravated()
                && target != null) {
            boolean upgradeToAggravated = combat.optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false)
                    && CardRequirements.isVampire().test(game, target);
            if (!upgradeToAggravated && !effectivePacket.sourceKind().isEnvironmental()) {
                View sourceMinion = combat.findViewById(effectivePacket.sourceEntityId()).orElse(null);
                if (sourceMinion != null
                        && !sourceMinion.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, sourceMinion)) {
                    String aggClans = sourceMinion.get(Attributes.AGGRAVATED_DAMAGE_AGAINST_CLAN);
                    if (aggClans != null && !aggClans.isBlank()) {
                        for (String token : aggClans.split(",")) {
                            if (Clan.fromName(token)
                                    .map(c -> CardRequirements.hasClan(c).test(game, target))
                                    .orElse(false)) {
                                upgradeToAggravated = true;
                                break;
                            }
                        }
                    }
                    if (!upgradeToAggravated
                            && CardRequirements.isInfernal().test(game, target)
                            && sourceMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, att)
                            && "102040".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
                        // True Faith (102040): damage inflicted by host on infernal minions is aggravated.
                        upgradeToAggravated = true;
                    }
                }
            }
            if (!upgradeToAggravated
                    && CombatModifier.shouldUpgradeDamageToAggravated(game, combat, effectivePacket, target)) {
                upgradeToAggravated = true;
            }
            if (upgradeToAggravated) {
                effectivePacket = new DamagePacket(
                        effectivePacket.packetId(),
                        effectivePacket.targetMinionId(),
                        effectivePacket.sourceKind(),
                        effectivePacket.sourceEntityId(),
                        effectivePacket.sourceCardId(),
                        DamageType.AGGRAVATED,
                        effectivePacket.initialAmount(),
                        effectivePacket.preventedAmount(),
                        effectivePacket.fortitudeUnpreventable(),
                        effectivePacket.unpreventable(),
                        effectivePacket.burnsIfSentToTorpor(),
                        effectivePacket.fromHandStrike(),
                        effectivePacket.weaponEntityId(),
                        effectivePacket.ignoresNonAggravatedImmunity(),
                        effectivePacket.onlyPreventableByDisciplines(),
                        effectivePacket.usedDisciplines(),
                        effectivePacket.equipmentUnpreventable(),
                        effectivePacket.cannotBeAggravated(),
                        effectivePacket.onlyEquipmentOrStrikePreventable());
            }
        }
        if (effectivePacket.damageType() == DamageType.AGGRAVATED
                && target != null
                && target.isInPlay()
                && !target.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, target)
                && "100014".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && effectivePacket.initialAmount() > 0) {
            boolean rangedSource = combat.range() == CombatRange.LONG
                    || (effectivePacket.sourceEntityId() != null
                    && combat.isCombatant(effectivePacket.sourceEntityId())
                    && combat.isDeclaredRangedStrike(effectivePacket.sourceEntityId()))
                    || (effectivePacket.weaponEntityId() != null
                    && combat.findViewById(effectivePacket.weaponEntityId())
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED
                            || w.strike().allowedRanges().contains(CombatRange.LONG))
                    .orElse(false))
                    || (effectivePacket.sourceKind() == DamageSourceKind.MINION
                    && !effectivePacket.fromHandStrike()
                    && effectivePacket.sourceCardId() != null
                    && combat.game().combatEffectDefinitions() != null
                    && combat.game().combatEffectDefinitions().findById(effectivePacket.sourceCardId())
                    .flatMap(CombatEffectDefinition::strikeDefinition)
                    .map(sd -> sd.allowedRanges().contains(CombatRange.LONG))
                    .orElse(false));
            if (rangedSource) {
                combat.set("abyssalHunterBurnPending", target.id());
            }
        }
        View striker = combat.findViewById(effectivePacket.sourceEntityId()).orElse(null);
        if (striker != null
                && !striker.isAnyContested()
                && "201785".equals(striker.optionalString(Attributes.CARD_ID).orElse(null))
                && effectivePacket.initialAmount() > 0
                && !striker.id().equals(effectivePacket.targetMinionId())
                && !effectivePacket.sourceKind().isEnvironmental()
                && combat.isDeclaredRangedStrike(striker.id())) {
            effectivePacket = effectivePacket.withInitialAmount(effectivePacket.initialAmount() + 1);
        }
        if (effectivePacket.sourceKind() == DamageSourceKind.MINION
                && effectivePacket.sourceEntityId() != null
                && combat.isCombatant(effectivePacket.sourceEntityId())
                && !effectivePacket.sourceEntityId().equals(effectivePacket.targetMinionId())
                && effectivePacket.initialAmount() > 0) {
            boolean actingAttacker = combat.isActingMinion(effectivePacket.sourceEntityId());
            if (effectivePacket.damageType() == DamageType.AGGRAVATED) {
                String key = actingAttacker
                        ? Attributes.ACTING_RAW_STRIKE_AGG_ROUND
                        : Attributes.DEFENDING_RAW_STRIKE_AGG_ROUND;
                combat.set(key, combat.optionalInteger(key, 0) + effectivePacket.initialAmount());
            } else {
                String key = actingAttacker
                        ? Attributes.ACTING_RAW_STRIKE_NORMAL_ROUND
                        : Attributes.DEFENDING_RAW_STRIKE_NORMAL_ROUND;
                combat.set(key, combat.optionalInteger(key, 0) + effectivePacket.initialAmount());
            }
        }
        return effectivePacket;
    }

    static List<CombatView.AvailablePrevention> availablePreventionGrants(CombatView combat, UUID minionId) {
        if (combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return List.of();
        }
        List<DamagePacket> targetPackets = new ArrayList<>();
        for (DamagePacket packet : combat.pendingDamagePackets()) {
            if (packet.remaining() > 0
                    && !packet.unpreventable()
                    && (minionId.equals(packet.targetMinionId())
                    || combat.isAttachedToMinion(minionId, packet.targetMinionId()))) {
                targetPackets.add(packet);
            }
        }
        if (targetPackets.isEmpty()) {
            return List.of();
        }
        Game game = combat.game();
        View minionView = game.getView(minionId);
        int minionBlood = minionView.optionalInteger(Attributes.BLOOD, 0);
        boolean equipmentForbidden = combat.isEquipmentForbidden(minionId);
        List<CombatView.AvailablePrevention> result = new ArrayList<>();
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || minionId.equals(subject)) && effect.hasRemainingUses()) {
                boolean isEquipSource = combat.isEquipmentPreventionSource(effect);
                boolean isStrikeSource = effect.definition().strikeDefinition().isPresent();
                if (equipmentForbidden && isEquipSource) {
                    continue;
                }
                int playedRound = effect.optionalInteger(Attributes.PLAYED_ROUND, combat.round());
                for (DamagePreventionSpec spec : effect.definition().preventionSpecs()) {
                    if ((spec.duration() == CombatEffectDuration.ROUND
                            || spec.duration() == CombatEffectDuration.STRIKE)
                            && playedRound != combat.round()) {
                        continue;
                    }
                    if (spec.initialStrikeOnly() && combat.strikePass() != 0) {
                        continue;
                    }
                    boolean alreadyPaidInStep = combat.isPaidPreventionGrantInStep(effect.id(), spec.grantId());
                    if (spec.bloodCost() > 0 && !alreadyPaidInStep && minionBlood < spec.bloodCost()) {
                        continue;
                    }
                    String token = CombatView.usageToken(minionId, effect.id(), spec.grantId());
                    int remainingBudget = combat.remainingPreventionBudget(spec, token, effect);
                    boolean midBudget = remainingBudget < combat.effectivePreventionSpecAmount(spec, effect)
                            || combat.isStepActivePreventionGrant(token);
                    if (!midBudget && combat.isContinuousAttachedSourceUnavailable(minionId, effect)) {
                        continue;
                    }
                    if (remainingBudget > 0) {
                        boolean isFortSource = combat.isFortitudePreventionSource(effect);
                        Set<String> sourceDiscs = preventionSourceDisciplines(game, effect);
                        List<Integer> matchingPacketIds = new ArrayList<>();
                        for (DamagePacket packet : targetPackets) {
                            if (packet.fortitudeUnpreventable() && isFortSource) {
                                continue;
                            }
                            if (packet.equipmentUnpreventable() && isEquipSource) {
                                continue;
                            }
                            if (packet.onlyEquipmentOrStrikePreventable() && !isEquipSource && !isStrikeSource) {
                                continue;
                            }
                            if (!packet.allowsPreventionByDisciplines(sourceDiscs)) {
                                continue;
                            }
                            if (spec.matches(game, combat, packet)) {
                                matchingPacketIds.add(packet.packetId());
                            }
                        }
                        if (!matchingPacketIds.isEmpty()) {
                            result.add(new CombatView.AvailablePrevention(
                                    effect.id(), spec, matchingPacketIds, remainingBudget));
                        }
                    }
                }
            }
        }
        return List.copyOf(result);
    }

    static void spreadVampiricDiseaseIfClose(CombatView combat) {
        if (combat == null || combat.range() != CombatRange.CLOSE) {
            return;
        }
        Game game = combat.game();
        UUID actId = combat.actingMinionId();
        UUID defId = combat.defendingMinionId();
        if (actId == null || defId == null || !game.hasView(actId) || !game.hasView(defId)) {
            return;
        }
        View acting = game.getView(actId);
        View defending = game.getView(defId);
        if (!acting.isInPlay() || !defending.isInPlay()
                || !CardRequirements.isVampire().test(game, acting)
                || !CardRequirements.isVampire().test(game, defending)) {
            return;
        }
        boolean actingDiseased = acting.optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0;
        boolean defendingDiseased = defending.optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0;
        if (actingDiseased && !defendingDiseased) {
            defending.set(Attributes.DISEASE_COUNTERS, 1);
        } else if (defendingDiseased && !actingDiseased) {
            acting.set(Attributes.DISEASE_COUNTERS, 1);
        }
    }

    static boolean enqueueYawpCourtDamageIfApplicable(CombatView combat) {
        if (combat == null || combat.optionalBoolean("yawpCourtDamageEnqueued", false)) {
            return false;
        }
        UUID defenderId = combat.optionalId(Attributes.YAWP_COURT_DEFENDER).orElse(null);
        if (defenderId == null) {
            return false;
        }
        combat.set("yawpCourtDamageEnqueued", true);
        Game game = combat.game();
        if (!combat.isCombatantReadyAndStaying(combat.actingMinionId()) || !game.hasView(defenderId)) {
            return false;
        }
        View defender = game.getView(defenderId);
        if (defender.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            return false;
        }
        UUID yawpSourceId = game.views()
                .filter(v -> v.isInPlay() && "102199".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .findFirst()
                .orElse(combat.id());
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(defenderId)
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(yawpSourceId)
                .sourceCardId("102199")
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .unpreventable(false)
                .build());
        return true;
    }

    static void finishCombatPostEffects(CombatView combat) {
        Game game = combat.game();
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (combatantId != null && game.hasView(combatantId)) {
                View c = game.getView(combatantId);
                c.set(Attributes.WARNING_SIRENS_DODGE_ROUND, (String) null);
            }
        }
        // Mind of a Killer (101213): burn after combat involving attached minion ends;
        // at [DEM] lock the attached minion afterward.
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (combatantId == null || !game.hasView(combatantId)) {
                continue;
            }
            View host = game.getView(combatantId);
            List<View> killers = host.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, att)
                            && "101213".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .toList();
            for (View killer : killers) {
                boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        killer.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                StandardGameActions.burnPermanentToAshHeap(game, killer);
                if (superior && host.isInPlay()) {
                    host.set(Attributes.LOCKED, true);
                }
            }
        }
        // Vicissitude Poisoning (102117): burn any in-play vampire with poison counters > capacity at end of combat.
        net.vekn.vtes.events.GameEventHandler.checkVicissitudePoisoningBurn(game);
        // Brigitte Gebauer (100254): if bleed was blocked and combat occurred, burn 1 life from Brigitte.
        combat.parentAction().flatMap(a -> a.optionalId(Attributes.BRIGITTE_BLEED_ALLY)).ifPresent(brigId -> {
            combat.parentAction().ifPresent(a -> a.set(Attributes.BRIGITTE_BLEED_ALLY, (UUID) null));
            if (game.hasView(brigId)) {
                View brig = game.getView(brigId);
                if (brig.isInPlay()) {
                    int rem = Math.max(0, brig.optionalInteger(Attributes.LIFE, 0) - 1);
                    brig.set(Attributes.LIFE, rem);
                    if (rem <= 0) {
                        StandardGameActions.burnPermanentToAshHeap(game, brig);
                    }
                }
            }
        });
        // Caiaphas Smith (100276): if blocked by a vampire, burn the blocking vampire after combat.
        combat.parentAction().ifPresent(act -> {
            if (act.outcome().orElse(null) == ActionOutcome.BLOCKED
                    && act.actingMinionId().equals(combat.actingMinionId())
                    && game.hasView(combat.actingMinionId())
                    && "100276".equals(game.getView(combat.actingMinionId())
                    .optionalString(Attributes.CARD_ID).orElse(null))
                    && game.hasView(combat.defendingMinionId())) {
                View blocker = game.getView(combat.defendingMinionId());
                if (blocker.isInPlay() && CardRequirements.isVampire().test(game, blocker)) {
                    game.queue().push(Events.changeMinionRegion(
                            blocker.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                }
            }
        });
        // Valerie Diaz, Antigen Commander (102245): once each turn after combat involving Valerie
        // ends, she can unlock if the opposing vampire is not ready (optional player-chosen prompt).
        for (UUID valerieId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (valerieId == null || !game.hasView(valerieId)) {
                continue;
            }
            View valerie = game.getView(valerieId);
            if (!"102245".equals(valerie.optionalString(Attributes.CARD_ID).orElse(null))
                    || valerie.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                    || valerie.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, valerie)
                    || !valerie.optionalBoolean(Attributes.LOCKED, false)
                    || valerie.isUsedThisTurn("102245:post_combat_unlock")
                    || combat.pendingRegionChanges().containsKey(valerieId)) {
                continue;
            }
            UUID oppId = combat.opposingMinionId(valerieId);
            if (oppId == null || !game.hasView(oppId)) {
                continue;
            }
            View opp = game.getView(oppId);
            boolean oppWasVampire = CardRequirements.isVampire().test(game, opp);
            boolean oppNotReady = opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                    || combat.pendingRegionChanges().containsKey(oppId);
            if (oppWasVampire && oppNotReady && game.view().currentGameAction().isEmpty()
                    && game.gameActionDefinitions().findById("102245:post_combat_unlock").isPresent()) {
                PlayerView ctrl = game.view().player(valerie.controllerId());
                if (ctrl != null && !ctrl.isOusted()) {
                    StandardGameActions.openFollowUpPrompt(
                            game, "102245:post_combat_unlock", ctrl.id(), valerie.id(), null);
                }
            }
        }
        combat.set(Attributes.CONSECUTIVE_PASSES, 0);
        combat.clearImpulsePlayer();
        boolean queuedCombat = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent();
        combat.optionalId(Attributes.ROTSCHRECK_PENDING_TARGET).ifPresent(targetId -> {
            combat.set(Attributes.ROTSCHRECK_PENDING_TARGET, (UUID) null);
            if (!queuedCombat && game.hasView(targetId)) {
                View target = game.getView(targetId);
                target.set(Attributes.LOCKED, true);
                game.queue().push(Events.changeMinionRegion(
                        targetId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
            }
        });
        List<UUID> oublietteTargets = new ArrayList<>();
        combat.optionalId(Attributes.OUBLIETTE_PENDING_TARGET).ifPresent(targetId -> {
            combat.set(Attributes.OUBLIETTE_PENDING_TARGET, (UUID) null);
            oublietteTargets.add(targetId);
        });
        String oublietteCsv = combat.optionalString(Attributes.OUBLIETTE_PENDING_TARGETS).orElse("");
        if (!oublietteCsv.isBlank()) {
            combat.set(Attributes.OUBLIETTE_PENDING_TARGETS, (String) null);
            for (String token : oublietteCsv.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty()) {
                    try {
                        oublietteTargets.add(UUID.fromString(trimmed));
                    } catch (IllegalArgumentException ignored) {
                        // Ignore malformed UUID token
                    }
                }
            }
        }
        if (!queuedCombat) {
            for (UUID targetId : oublietteTargets) {
                applyOubliettePostCombatBurn(game, targetId);
            }
        }
        String mercyRaw = combat.optionalString(Attributes.MERCY_FOR_THE_WEAK_PENDING_TARGET).orElse("");
        if (!mercyRaw.isBlank()) {
            combat.set(Attributes.MERCY_FOR_THE_WEAK_PENDING_TARGET, (String) null);
            if (!queuedCombat) {
                for (String entry : mercyRaw.split(",")) {
                    String[] parts = entry.trim().split(":", -1);
                    if (parts.length < 1 || parts[0].isBlank()) {
                        continue;
                    }
                    try {
                        UUID targetId = UUID.fromString(parts[0].trim());
                        int amount = parts.length >= 2 ? Integer.parseInt(parts[1].trim()) : 1;
                        if (amount > 0 && game.hasView(targetId)) {
                            View target = game.getView(targetId);
                            if (target.isInPlay() && CardRequirements.isVampire().test(game, target)) {
                                StandardGameActions.gainBloodCapped(target, amount);
                            }
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore malformed entry
                    }
                }
            }
        }
        String morpheanRaw = combat.optionalString(Attributes.MORPHEAN_BLOW_PENDING).orElse("");
        if (!morpheanRaw.isBlank()) {
            combat.set(Attributes.MORPHEAN_BLOW_PENDING, (String) null);
            if (!queuedCombat) {
                for (String entry : morpheanRaw.split(",")) {
                    String[] parts = entry.trim().split(":", -1);
                    if (parts.length < 2) {
                        continue;
                    }
                    try {
                        UUID cardId = UUID.fromString(parts[0].trim());
                        UUID targetId = UUID.fromString(parts[1].trim());
                        if (game.hasView(cardId) && game.hasView(targetId)) {
                            View card = game.getView(cardId);
                            View target = game.getView(targetId);
                            Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                            boolean burned = targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED
                                    || combat.pendingRegionChange(targetId).map(c -> c.targetRegion() == Region.ASH_HEAP
                                    || c.targetRegion() == Region.REMOVED).orElse(false);
                            if (!burned) {
                                card.set(Attributes.REGION, Region.IN_PLAY);
                                card.set(Attributes.ATTACHED_TO, targetId);
                                card.set(Attributes.CONTROLLER, target.controllerId());
                                target.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                card.syncProvidedGameActions();
                                game.reconcile();
                            }
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore malformed entry
                    }
                }
            }
        }
        String mummifyRaw = combat.optionalString(Attributes.MUMMIFY_PENDING_ATTACH).orElse("");
        if (!mummifyRaw.isBlank()) {
            combat.set(Attributes.MUMMIFY_PENDING_ATTACH, (String) null);
            if (!queuedCombat) {
                for (String entry : mummifyRaw.split(",")) {
                    String[] parts = entry.trim().split(":", -1);
                    if (parts.length < 3) {
                        continue;
                    }
                    try {
                        UUID cardId = UUID.fromString(parts[0].trim());
                        UUID subjectId = UUID.fromString(parts[1].trim());
                        String level = parts[2].trim();
                        if (game.hasView(cardId) && game.hasView(subjectId)) {
                            View card = game.getView(cardId);
                            View subject = game.getView(subjectId);
                            Region subjRegion = subject.optionalEnum(Attributes.REGION, Region.class, null);
                            boolean burned = subjRegion == Region.ASH_HEAP || subjRegion == Region.REMOVED
                                    || combat.pendingRegionChange(subjectId).map(c -> c.targetRegion() == Region.ASH_HEAP
                                    || c.targetRegion() == Region.REMOVED).orElse(false);
                            if (!burned) {
                                game.queue().push(Events.changeMinionRegion(
                                        subjectId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                card.set(Attributes.REGION, Region.IN_PLAY);
                                card.set(Attributes.ATTACHED_TO, subjectId);
                                card.set(Attributes.CONTROLLER, subject.controllerId());
                                card.set(Attributes.EFFECT_LEVEL, level);
                                card.syncProvidedGameActions();
                                game.reconcile();
                            }
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore malformed entry
                    }
                }
            }
        }
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (game.hasView(combatantId)) {
                View combatant = game.getView(combatantId);
                for (View attached : List.copyOf(combatant.attachedViews())) {
                    if (attached.isInPlay()
                            && "101235".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                        StandardGameActions.burnPermanentToAshHeap(game, attached);
                    }
                }
            }
        }
        String snkRaw = combat.optionalString(Attributes.SERPENTS_NUMBING_KISS_PENDING).orElse("");
        if (!snkRaw.isBlank()) {
            combat.set(Attributes.SERPENTS_NUMBING_KISS_PENDING, (String) null);
            if (!queuedCombat) {
                for (String entry : snkRaw.split(",")) {
                    String[] parts = entry.trim().split(":", -1);
                    if (parts.length < 3) {
                        continue;
                    }
                    try {
                        UUID cardId = UUID.fromString(parts[0].trim());
                        UUID strikerId = UUID.fromString(parts[1].trim());
                        UUID targetId = UUID.fromString(parts[2].trim());
                        if (game.hasView(cardId) && game.hasView(strikerId) && game.hasView(targetId)) {
                            View card = game.getView(cardId);
                            View striker = game.getView(strikerId);
                            View target = game.getView(targetId);
                            Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                            boolean burned = targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED
                                    || combat.pendingRegionChange(targetId).map(c -> c.targetRegion() == Region.ASH_HEAP
                                    || c.targetRegion() == Region.REMOVED).orElse(false);
                            if (!burned && striker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(striker, 1);
                                target.set(Attributes.LOCKED, true);
                                target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                card.set(Attributes.REGION, Region.IN_PLAY);
                                card.set(Attributes.ATTACHED_TO, targetId);
                                card.set(Attributes.CONTROLLER, target.controllerId());
                                card.syncProvidedGameActions();
                                game.reconcile();
                            }
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore malformed entry
                    }
                }
            }
        }
        String saveFaceRaw = combat.optionalString(Attributes.SAVE_FACE_PENDING).orElse("");
        if (!saveFaceRaw.isBlank()) {
            combat.set(Attributes.SAVE_FACE_PENDING, (String) null);
            if (!queuedCombat) {
                for (String token : saveFaceRaw.split(",")) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()) {
                        try {
                            UUID targetId = UUID.fromString(trimmed);
                            if (game.hasView(targetId)) {
                                View target = game.getView(targetId);
                                if (target.isInPlay() && CardRequirements.isVampire().test(game, target)) {
                                    StandardGameActions.gainBloodCapped(target, 1);
                                }
                            }
                        } catch (IllegalArgumentException ignored) {
                            // Ignore malformed UUID token
                        }
                    }
                }
            }
        }
        String unholyPending = combat.optionalString(Attributes.UNHOLY_PENANCE_PENDING).orElse("");
        if (!unholyPending.isBlank()) {
            combat.set(Attributes.UNHOLY_PENANCE_PENDING, (String) null);
            for (String entry : unholyPending.split(",")) {
                String[] parts = entry.trim().split(":", -1);
                if (parts.length < 3) {
                    continue;
                }
                try {
                    UUID cardId = UUID.fromString(parts[0].trim());
                    UUID strikerId = UUID.fromString(parts[1].trim());
                    UUID targetId = UUID.fromString(parts[2].trim());
                    if (game.hasView(cardId) && game.hasView(targetId)) {
                        View card = game.getView(cardId);
                        View target = game.getView(targetId);
                        Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                        boolean targetStaying = targetRegion == Region.READY
                                && combat.pendingRegionChange(targetId)
                                .map(c -> c.targetRegion() != Region.ASH_HEAP && c.targetRegion() != Region.REMOVED)
                                .orElse(true);
                        boolean alreadyHas = target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "102072".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                        if (targetStaying && !alreadyHas) {
                            card.set(Attributes.UNHOLY_PENANCE_OWNER, strikerId);
                            card.set(Attributes.REGION, Region.IN_PLAY);
                            card.set(Attributes.ATTACHED_TO, targetId);
                            card.set(Attributes.CONTROLLER, target.controllerId());
                            card.syncProvidedGameActions();
                            target.reconcile();
                            game.reconcile();
                        }
                    }
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed entry
                }
            }
        }
        for (PendingRegionChange change : combat.pendingRegionChanges().values()) {
            game.queue().push(Events.changeMinionRegion(
                    change.minionId(), change.targetRegion(), change.cause()));
        }
        boolean hasImmediateQueuedCombat = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()
                && !game.view().optionalBoolean("queuedCombatAfterAction", false);
        UUID queuedActing = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).orElse(null);
        UUID queuedDefending = game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).orElse(null);
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (combat.hasUndeadPersistence(combatantId)
                    && combat.pendingRegionChange(combatantId).isEmpty()
                    && game.hasView(combatantId)
                    && game.getView(combatantId).optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                if (hasImmediateQueuedCombat
                        && (combatantId.equals(queuedActing) || combatantId.equals(queuedDefending))) {
                    // [LSJ 20030214] [ANK 20190624]: Queued combat (Psyche!) defers torpor into the new combat
                    // so the vampire can participate or play another Undead Persistence there.
                    String existing = game.view().optionalString(Attributes.DEFERRED_UNDEAD_PERSISTENCE_TORPOR).orElse("");
                    String token = combatantId.toString();
                    game.view().set(Attributes.DEFERRED_UNDEAD_PERSISTENCE_TORPOR,
                            existing.isBlank() ? token : existing + "," + token);
                } else {
                    game.queue().push(Events.changeMinionRegion(
                            combatantId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                }
            }
        }
        for (PlayerView player : game.view().players()) {
            if (!player.isOusted()
                    && player.releaseDelayedCombatReplacements() > 0
                    && player.hand().size() < player.effectiveHandSize()) {
                game.queue().push(Events.drawToHandsize(player.id()));
            }
        }
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (game.hasView(combatantId)) {
                View c = game.getView(combatantId);
                if (c.optionalBoolean(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, false)) {
                    c.set(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, (String) null);
                    c.set(Attributes.NON_CONTESTING, (String) null);
                    c.moveTo(Region.REMOVED);
                }
            }
        }
    }

    private static void applyOubliettePostCombatBurn(Game game, UUID targetId) {
        if (!game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        if (!target.isInPlay()) {
            return;
        }
        if (CardRequirements.isVampire().test(game, target)) {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood > 0) {
                target.set(Attributes.BLOOD, blood - 1);
            }
        } else if (CardRequirements.isImbued().test(game, target)) {
            int life = target.optionalInteger(Attributes.LIFE, 0);
            if (life > 0) {
                int remaining = life - 1;
                target.set(Attributes.LIFE, remaining);
                if (remaining <= 0) {
                    game.queue().push(Events.changeMinionRegion(
                            targetId, Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
                }
            }
        } else if (CardRequirements.isAlly().test(game, target)) {
            int life = target.optionalInteger(Attributes.LIFE, 0);
            if (life > 0) {
                int remaining = life - 1;
                target.set(Attributes.LIFE, remaining);
                if (remaining <= 0) {
                    StandardGameActions.burnPermanentToAshHeap(game, target);
                }
            }
        }
    }

    static void applyPendingScorpionsTouchAttach(CombatView combat) {
        String raw = combat.optionalString(Attributes.SCORPIONS_TOUCH_PENDING_ATTACH).orElse("");
        if (raw.isBlank()) {
            return;
        }
        combat.set(Attributes.SCORPIONS_TOUCH_PENDING_ATTACH, (String) null);
        Game game = combat.game();
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":", -1);
            if (parts.length < 3) {
                continue;
            }
            try {
                UUID cardId = UUID.fromString(parts[0].trim());
                UUID targetId = UUID.fromString(parts[1].trim());
                String level = parts[2].trim();
                if (game.hasView(cardId) && game.hasView(targetId)) {
                    View card = game.getView(cardId);
                    View target = game.getView(targetId);
                    Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                    boolean burned = targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED
                            || combat.pendingRegionChange(targetId).map(c -> c.targetRegion() == Region.ASH_HEAP
                            || c.targetRegion() == Region.REMOVED).orElse(false);
                    if (!burned) {
                        card.set(Attributes.EFFECT_LEVEL, level);
                        card.set(Attributes.REGION, Region.IN_PLAY);
                        card.set(Attributes.ATTACHED_TO, targetId);
                        card.set(Attributes.CONTROLLER, target.controllerId());
                        card.syncProvidedGameActions();
                        target.reconcile();
                        game.reconcile();
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed entry
            }
        }
    }

    static void expireDamageResolutionPreventionState(CombatView combat) {
        Set<String> handledTokens = new HashSet<>();
        String stepActiveRaw = combat.optionalString(Attributes.STEP_ACTIVE_PREVENTION_GRANTS).orElse("");
        if (!stepActiveRaw.isBlank()) {
            combat.set(Attributes.STEP_ACTIVE_PREVENTION_GRANTS, (String) null);
            for (String entry : stepActiveRaw.split(",")) {
                String trimmed = entry.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                if (parts.length < 2) {
                    continue;
                }
                try {
                    CombatGrantUsage usage = CombatGrantUsage.valueOf(parts[0].trim());
                    String token = parts[1].trim();
                    String effectIdStr = parts.length >= 3 ? parts[2].trim() : "";
                    handledTokens.add(token);
                    combat.removePreventionBudget(usage, token);
                    if (combat.isGrantUsageAvailable(usage, token)) {
                        View sourceView = null;
                        if (!effectIdStr.isEmpty()) {
                            UUID effId = UUID.fromString(effectIdStr);
                            if (combat.game().hasView(effId)) {
                                sourceView = combat.game().getView(effId);
                            }
                        }
                        combat.consumeGrant(usage, token, sourceView);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed token entry
                }
            }
        }
        String paidRaw = combat.optionalString(Attributes.PAID_PREVENTION_GRANTS_STEP).orElse("");
        if (!paidRaw.isBlank()) {
            combat.set(Attributes.PAID_PREVENTION_GRANTS_STEP, (String) null);
            for (String token : paidRaw.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty() && !handledTokens.contains(trimmed)) {
                    combat.markRoundUsedAction(trimmed);
                }
            }
        }
        for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
            if (effect.duration() == CombatEffectDuration.STRIKE) {
                continue;
            }
            UUID subjectId = effect.subjectId().orElse(null);
            if (subjectId == null) {
                continue;
            }
            for (DamagePreventionSpec spec : effect.definition().preventionSpecs()) {
                if (spec.duration() == CombatEffectDuration.STRIKE) {
                    String token = CombatView.usageToken(subjectId, effect.id(), spec.grantId());
                    combat.removePreventionBudget(spec.usage(), token);
                    combat.markRoundUsedAction(token);
                }
            }
        }
        boolean firstStrikeOnly = combat.optionalEnum(Attributes.RETURN_COMBAT_STEP, CombatStep.class, null)
                == CombatStep.RESOLVE_STRIKES;
        for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
            if (effect.duration() == CombatEffectDuration.STRIKE
                    && !(firstStrikeOnly && isAimEffectId(effect.definition().id()))) {
                combat.removePreventionBudgetsForEffect(effect.id());
                combat.game().removeEntity(effect.id());
            }
        }
        combat.reconcile();
    }

    static void applyPendingWitheringAttach(CombatView combat) {
        String raw = combat.optionalString(Attributes.WITHERING_PENDING_ATTACH).orElse("");
        if (raw.isBlank()) {
            return;
        }
        combat.set(Attributes.WITHERING_PENDING_ATTACH, (String) null);
        Game game = combat.game();
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":", -1);
            if (parts.length < 3) {
                continue;
            }
            try {
                UUID cardId = UUID.fromString(parts[0].trim());
                UUID targetId = UUID.fromString(parts[1].trim());
                boolean superior = Boolean.parseBoolean(parts[2].trim());
                if (game.hasView(cardId) && game.hasView(targetId)) {
                    View card = game.getView(cardId);
                    View target = game.getView(targetId);
                    Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                    boolean burned = targetRegion == Region.ASH_HEAP || targetRegion == Region.REMOVED
                            || combat.pendingRegionChange(targetId).map(c -> c.targetRegion() == Region.ASH_HEAP
                            || c.targetRegion() == Region.REMOVED).orElse(false);
                    if (!burned) {
                        card.set(Attributes.EFFECT_LEVEL, superior ? "superior" : "inferior");
                        card.set(Attributes.WITHERING_NO_DISCIPLINES, superior);
                        card.set(Attributes.REGION, Region.IN_PLAY);
                        card.set(Attributes.ATTACHED_TO, targetId);
                        card.set(Attributes.CONTROLLER, target.controllerId());
                        card.syncProvidedGameActions();
                        target.reconcile();
                        game.reconcile();
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed entry
            }
        }
    }

    static void applyDeferredUndeadPersistenceOnStart(CombatView combat) {
        Game game = combat.game();
        String raw = game.view().optionalString(Attributes.DEFERRED_UNDEAD_PERSISTENCE_TORPOR).orElse("");
        if (raw.isBlank()) {
            return;
        }
        List<String> kept = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID minionId = UUID.fromString(trimmed);
                if (combat.isCombatant(minionId)) {
                    combat.recordPendingRegionChangeIfNotBurned(
                            minionId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
                } else {
                    kept.add(trimmed);
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUID
            }
        }
        game.view().set(Attributes.DEFERRED_UNDEAD_PERSISTENCE_TORPOR,
                kept.isEmpty() ? null : String.join(",", kept));
    }

    static void flushPendingStealBlood(CombatView combat) {
        String raw = combat.optionalString(Attributes.PENDING_STEAL_BLOOD_QUEUE).orElse("");
        if (raw.isBlank()) {
            return;
        }
        combat.set(Attributes.PENDING_STEAL_BLOOD_QUEUE, (String) null);
        Game game = combat.game();
        Map<UUID, Integer> vampDelta = new LinkedHashMap<>();
        Map<UUID, Integer> vampLost = new LinkedHashMap<>();
        Map<UUID, Integer> lifeLost = new LinkedHashMap<>();
        Map<UUID, Boolean> mortalAllyFlags = new LinkedHashMap<>();
        Map<UUID, Boolean> imbuedFlags = new LinkedHashMap<>();
        List<UUID[]> oathPairs = new ArrayList<>();
        List<Object[]> tunnelRunnerRetaliations = new ArrayList<>();

        for (String entry : raw.split(";")) {
            String[] parts = entry.trim().split("\\|", -1);
            if (parts.length < 4) {
                continue;
            }
            try {
                UUID strikerId = UUID.fromString(parts[0].trim());
                UUID targetId = UUID.fromString(parts[1].trim());
                int stolen = Integer.parseInt(parts[2].trim());
                String targetKind = parts[3].trim();
                if (stolen <= 0 || !game.hasView(strikerId) || !game.hasView(targetId)) {
                    continue;
                }
                if ("VAMPIRE".equals(targetKind)) {
                    vampDelta.merge(targetId, -stolen, Integer::sum);
                    vampLost.merge(targetId, stolen, Integer::sum);
                } else if ("MORTAL_ALLY".equals(targetKind)) {
                    vampDelta.merge(targetId, -stolen, Integer::sum);
                    mortalAllyFlags.put(targetId, true);
                } else if ("IMBUED".equals(targetKind)) {
                    lifeLost.merge(targetId, stolen, Integer::sum);
                    imbuedFlags.put(targetId, true);
                } else {
                    lifeLost.merge(targetId, stolen, Integer::sum);
                    View victimView = game.getView(targetId);
                    View stealerView = game.getView(strikerId);
                    if ("102047".equals(victimView.optionalString(Attributes.CARD_ID).orElse(null))
                            && !victimView.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, victimView)
                            && CardRequirements.isVampire().test(game, stealerView)) {
                        tunnelRunnerRetaliations.add(new Object[]{targetId, strikerId, stolen});
                    }
                }
                vampDelta.merge(strikerId, stolen, Integer::sum);
                oathPairs.add(new UUID[]{targetId, strikerId});
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed queue entry
            }
        }
        // Apply vampire blood transfers simultaneously before capacity capping ([ANK 20200123] [LSJ 20041027])
        for (Map.Entry<UUID, Integer> entry : vampDelta.entrySet()) {
            UUID id = entry.getKey();
            int delta = entry.getValue();
            if (!game.hasView(id)) {
                continue;
            }
            View view = game.getView(id);
            int cur = view.optionalInteger(Attributes.BLOOD, 0);
            int next = Math.max(0, cur + delta);
            if (Boolean.TRUE.equals(mortalAllyFlags.get(id))) {
                view.set(Attributes.BLOOD, next);
                if (next <= 0) {
                    combat.recordPendingRegionChangeIfNotBurned(id, Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE);
                }
            } else {
                int cap = view.integerValue(Attributes.CAPACITY, 0).value();
                if (cap > 0 && next > cap) {
                    next = cap;
                }
                view.set(Attributes.BLOOD, next);
            }
        }
        for (Map.Entry<UUID, Integer> entry : lifeLost.entrySet()) {
            UUID id = entry.getKey();
            int lost = entry.getValue();
            if (!game.hasView(id) || lost <= 0) {
                continue;
            }
            View view = game.getView(id);
            int cur = view.optionalInteger(Attributes.LIFE, 0);
            int next = Math.max(0, cur - lost);
            view.set(Attributes.LIFE, next);
            if (next <= 0) {
                Region dest = Boolean.TRUE.equals(imbuedFlags.get(id)) ? Region.INCAPACITATED : Region.ASH_HEAP;
                combat.recordPendingRegionChangeIfNotBurned(id, dest, RegionChangeCause.ZERO_LIFE);
            }
        }
        for (UUID[] pair : oathPairs) {
            combat.recordOathEligiblePair(pair[0], pair[1]);
        }
        // Tunnel Runner (102047) [RTR 19970630] [ANK 20200517-2]: vampire stealing life from
        // Tunnel Runner takes 1 environmental normal damage per life stolen in the same strike pass.
        for (Object[] ret : tunnelRunnerRetaliations) {
            UUID runnerId = (UUID) ret[0];
            UUID stealerId = (UUID) ret[1];
            int stolen = (Integer) ret[2];
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .targetMinionId(stealerId)
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(runnerId)
                    .sourceCardId("102047")
                    .damageType(DamageType.NORMAL)
                    .initialAmount(stolen)
                    .build());
        }
    }

    static void applyTargetHeadPrePreventionBonus(CombatView combat, UUID strikerId, int startIdx) {
        if (strikerId == null) {
            return;
        }
        boolean hasTargetHead = combat.attachedEffects().stream()
                .anyMatch(e -> "101939:aim".equals(e.definition().id())
                        && strikerId.equals(e.subjectId().orElse(null)));
        if (!hasTargetHead) {
            return;
        }
        List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
        boolean changed = false;
        for (int i = startIdx; i < after.size(); i++) {
            DamagePacket pkt = after.get(i);
            if (pkt.sourceKind() == DamageSourceKind.MINION
                    && strikerId.equals(pkt.sourceEntityId())
                    && !strikerId.equals(pkt.targetMinionId())
                    && pkt.initialAmount() > 0) {
                after.set(i, pkt.withInitialAmount(pkt.initialAmount() + 2));
                changed = true;
                break;
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
        }
    }

    static void redirectTargetRetainerPackets(CombatView combat, UUID strikerId, int startIdx) {
        if (strikerId == null) {
            return;
        }
        UUID retainerId = combat.attachedEffects().stream()
                .filter(e -> "101941:aim".equals(e.definition().id())
                        && strikerId.equals(e.subjectId().orElse(null)))
                .map(e -> e.optionalId(Attributes.TARGET_RETAINER_ID).orElse(null))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
        if (retainerId == null || !combat.game().hasView(retainerId)) {
            return;
        }
        UUID oppId = combat.opposingMinionId(strikerId);
        List<DamagePacket> after = new ArrayList<>(combat.pendingDamagePackets());
        boolean changed = false;
        for (int i = startIdx; i < after.size(); i++) {
            DamagePacket pkt = after.get(i);
            if (pkt.sourceKind() == DamageSourceKind.MINION
                    && strikerId.equals(pkt.sourceEntityId())
                    && oppId.equals(pkt.targetMinionId())) {
                after.set(i, DamagePacket.builder()
                        .packetId(pkt.packetId())
                        .targetMinionId(retainerId)
                        .sourceKind(pkt.sourceKind())
                        .sourceEntityId(pkt.sourceEntityId())
                        .sourceCardId(pkt.sourceCardId())
                        .damageType(pkt.damageType())
                        .initialAmount(pkt.initialAmount())
                        .preventedAmount(pkt.preventedAmount())
                        .unpreventable(pkt.unpreventable())
                        .fortitudeUnpreventable(pkt.fortitudeUnpreventable())
                        .burnsIfSentToTorpor(pkt.burnsIfSentToTorpor())
                        .fromHandStrike(pkt.fromHandStrike())
                        .weaponEntityId(pkt.weaponEntityId())
                        .ignoresNonAggravatedImmunity(pkt.ignoresNonAggravatedImmunity())
                        .onlyPreventableByDisciplines(pkt.onlyPreventableByDisciplines())
                        .usedDisciplines(pkt.usedDisciplines())
                        .equipmentUnpreventable(pkt.equipmentUnpreventable())
                        .cannotBeAggravated(pkt.cannotBeAggravated())
                        .onlyEquipmentOrStrikePreventable(pkt.onlyEquipmentOrStrikePreventable())
                        .build());
                changed = true;
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(after));
        }
    }

    static boolean isTargetLegRestricted(CombatView combat, UUID minionId) {
        if (combat == null || minionId == null) {
            return false;
        }
        String token = minionId.toString();
        String combatList = combat.optionalString(Attributes.ACTION_TARGET_LEG_MINIONS).orElse("");
        if (!combatList.isBlank() && Arrays.stream(combatList.split(",")).map(String::trim).anyMatch(token::equals)) {
            return true;
        }
        return combat.parentAction()
                .map(a -> a.optionalString(Attributes.ACTION_TARGET_LEG_MINIONS).orElse(""))
                .filter(s -> !s.isBlank())
                .map(s -> Arrays.stream(s.split(",")).map(String::trim).anyMatch(token::equals))
                .orElse(false);
    }

    static boolean isTargetLegAllowedDisciplines(Collection<String> requiredDisciplines) {
        if (requiredDisciplines == null || requiredDisciplines.isEmpty()) {
            return false;
        }
        for (String disc : requiredDisciplines) {
            if (disc == null) {
                continue;
            }
            String lower = disc.trim().toLowerCase(Locale.ROOT);
            if ("obf".equals(lower) || "obfuscate".equals(lower)
                    || "tha".equals(lower) || "thaumaturgy".equals(lower) || "blood sorcery".equals(lower)
                    || "fli".equals(lower) || "flight".equals(lower)) {
                return true;
            }
        }
        return false;
    }

    static boolean isTargetLegAllowedSource(Game game, View sourceView) {
        if (game == null || sourceView == null) {
            return false;
        }
        if (sourceView instanceof CombatEffectView eff) {
            String used = eff.optionalString(Attributes.EFFECT_USED_DISCIPLINES).orElse("");
            if (!used.isBlank() && isTargetLegAllowedDisciplines(Arrays.asList(used.split(",")))) {
                return true;
            }
            return eff.optionalCardId()
                    .map(id -> game.cards().byId(id))
                    .map(c -> isTargetLegAllowedCard(game, c))
                    .orElse(false);
        }
        return sourceView.optionalCard()
                .map(c -> isTargetLegAllowedCard(game, c))
                .orElse(false);
    }

    private static boolean isTargetLegAllowedCard(Game game, Card card) {
        if (card == null) {
            return false;
        }
        if (card.get(net.vekn.vtes.cards.Disciplines.OBFUSCATE) != null
                || card.get(net.vekn.vtes.cards.Disciplines.THAUMATURGY) != null
                || card.get(net.vekn.vtes.cards.Disciplines.FLIGHT) != null) {
            return true;
        }
        return card.gameActions(game)
                .anyMatch(d -> isTargetLegAllowedDisciplines(d.requiredDisciplines()));
    }

    static int actionStrengthPenalty(CombatView combat, UUID minionId) {
        if (combat == null || minionId == null) {
            return 0;
        }
        int total = 0;
        String token = minionId.toString();
        String raw = combat.parentAction()
                .map(a -> a.optionalString(Attributes.ACTION_STRENGTH_PENALTY_MINIONS).orElse(""))
                .orElse(combat.optionalString(Attributes.ACTION_STRENGTH_PENALTY_MINIONS).orElse(""));
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                String[] parts = entry.trim().split(":", -1);
                if (parts.length == 2 && token.equals(parts[0].trim())) {
                    try {
                        total += Integer.parseInt(parts[1].trim());
                    } catch (NumberFormatException ignored) {
                        // Ignore malformed penalty
                    }
                }
            }
        }
        return total;
    }

    static void recordActionStrengthPenalty(CombatView combat, UUID minionId, int penalty) {
        if (combat == null || minionId == null || penalty <= 0) {
            return;
        }
        View holder = combat.parentAction().map(View.class::cast).orElse(combat);
        String existing = holder.optionalString(Attributes.ACTION_STRENGTH_PENALTY_MINIONS).orElse("");
        String entry = minionId + ":" + penalty;
        holder.set(Attributes.ACTION_STRENGTH_PENALTY_MINIONS,
                existing.isBlank() ? entry : existing + "," + entry);
    }

    static void recordActionTargetLeg(CombatView combat, UUID minionId) {
        if (combat == null || minionId == null) {
            return;
        }
        View holder = combat.parentAction().map(View.class::cast).orElse(combat);
        String existing = holder.optionalString(Attributes.ACTION_TARGET_LEG_MINIONS).orElse("");
        String token = minionId.toString();
        if (Arrays.stream(existing.split(",")).map(String::trim).noneMatch(token::equals)) {
            holder.set(Attributes.ACTION_TARGET_LEG_MINIONS,
                    existing.isBlank() ? token : existing + "," + token);
        }
    }

    static void cleanupResolvedAimEffects(CombatView combat) {
        boolean firstStrikeOnly = combat.optionalEnum(Attributes.RETURN_COMBAT_STEP, CombatStep.class, null)
                == CombatStep.RESOLVE_STRIKES;
        for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
            String defId = effect.definition().id();
            if (!isAimEffectId(defId)) {
                continue;
            }
            if (firstStrikeOnly) {
                UUID subj = effect.subjectId().orElse(null);
                boolean struckFirst = subj != null && combat.declaredStrike(subj)
                        .map(DeclaredStrike::firstStrike)
                        .orElse(false);
                if (!struckFirst) {
                    continue;
                }
            }
            combat.game().removeEntity(effect.id());
        }
    }

    static boolean isAimEffectId(String defId) {
        return "101938:aim".equals(defId)
                || "101939:aim".equals(defId)
                || "101940:aim".equals(defId)
                || "101941:aim".equals(defId)
                || "101942:aim".equals(defId);
    }

    static void enqueueWeatherControlDamage(CombatView combat) {
        if (combat.optionalBoolean(Attributes.WEATHER_CONTROL_ENQUEUED_ROUND, false)) {
            return;
        }
        boolean enqueued = false;
        for (CombatEffectView effect : combat.attachedEffects()) {
            String defId = effect.definition().id();
            boolean inf = "102164:inf".equals(defId);
            boolean sup = "102164:sup".equals(defId);
            if (!inf && !sup) {
                continue;
            }
            enqueued = true;
            int amount = sup ? Math.max(1, combat.round()) : 1;
            for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
                if (combatantId == null) {
                    continue;
                }
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .targetMinionId(combatantId)
                        .sourceKind(DamageSourceKind.CARD)
                        .sourceEntityId(effect.id())
                        .sourceCardId("102164")
                        .damageType(DamageType.NORMAL)
                        .initialAmount(amount)
                        .unpreventable(true)
                        .build());
                combat.findViewById(combatantId).ifPresent(combatant -> combatant.attachedViews().stream()
                        .filter(att -> att.isInPlay() && !att.isContested()
                                && "Retainer".equals(att.get(Card.TYPE)))
                        .forEach(retainer -> combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(retainer.id())
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(effect.id())
                                .sourceCardId("102164")
                                .damageType(DamageType.NORMAL)
                                .initialAmount(amount)
                                .unpreventable(true)
                                .build())));
            }
        }
        if (enqueued) {
            combat.set(Attributes.WEATHER_CONTROL_ENQUEUED_ROUND, true);
        }
    }

    static List<StrikeCandidate> legalStrikeCandidates(CombatView combat, UUID minionId) {
        TraceContext context = TraceContext.of(combat, "legalStrikeCandidates")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "minionId is null");
        context.require(() -> combat.isCombatant(minionId), "Minion '${minionId}' is not a participant in combat");

        Game game = combat.game();
        CombatRange currentRange = combat.range();
        List<StrikeCandidate> candidates = new ArrayList<>();

        StrikeCandidate hand = StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                .firstStrike(combat.hasEffectFirstStrike(minionId, StrikeKind.HAND_STRIKE, null, null))
                .allowedRanges(CombatRange.CLOSE)
                .build();
        if (hand.usableAt(currentRange) && combat.strikeRestrictionReason(minionId, hand).isEmpty()) {
            candidates.add(hand);
        }

        View striker = game.getView(minionId);
        if (!combat.isWeaponForbidden(minionId)) {
            for (View attached : striker.attachedViews()) {
                if (attached.isInPlay() && !attached.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, attached)
                        && !attached.optionalBoolean(Attributes.COAGULANT_PENALTY, false)) {
                    attached.optionalCard().flatMap(Card::weaponDefinition).ifPresent(weapon -> {
                        if (!weapon.isUsableBy(game, striker)) {
                            return;
                        }
                        if (weapon.weaponType() == WeaponDefinition.WeaponType.MELEE
                                && CombatModifier.isMeleeWeaponForbidden(game, combat, striker)) {
                            return;
                        }
                        if (striker.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                                && attached.optionalCard()
                                .map(net.vekn.vtes.effects.standard.StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow)
                                .orElse(false)) {
                            return;
                        }
                        if (combat.isEquipmentLockedUntilNextRound(attached)) {
                            return;
                        }
                        if ("101235".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))
                                && attached.optionalInteger(Attributes.MOLOTOV_EQUIPPED_ROUND, 0) == combat.round()) {
                            return;
                        }
                        if (combat.round() == 1
                                && Optional.of(attached.id()).equals(
                                combat.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON))) {
                            return;
                        }
                        boolean allowedForRestrictedPass = combat.strikePass() > 0 && combat.optionalId(
                                        combat.isActingMinion(minionId)
                                                ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                                : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON)
                                .map(attached.id()::equals)
                                .orElse(false);
                        if (weapon.oncePerRound() && combat.hasUsedWeaponThisRound(attached.id())
                                && !allowedForRestrictedPass) {
                            return;
                        }
                        String retainerWeaponRound = combat.id() + ":" + combat.round();
                        if (retainerWeaponRound.equals(
                                attached.optionalString(Attributes.RETAINER_USED_WEAPON_ROUND).orElse(null))) {
                            return;
                        }
                        if (weapon.oncePerCombat() && combat.hasUsedWeaponThisCombat(attached.id())) {
                            return;
                        }
                        if (combat.round() < weapon.minRound()) {
                            return;
                        }
                        StrikeDefinition strikeDef = weapon.strike();
                        boolean effectiveWeaponFirstStrike = strikeDef.firstStrike()
                                || combat.hasInnateGunFirstStrike(striker, attached, weapon)
                                || combat.hasEffectFirstStrike(minionId, StrikeKind.WEAPON_STRIKE, weapon, strikeDef);
                        StrikeKind candidateKind = strikeDef.kind() == StrikeKind.COMBAT_ENDS
                                ? StrikeKind.COMBAT_ENDS
                                : StrikeKind.WEAPON_STRIKE;
                        StrikeCandidate candidate = StrikeCandidate.builder(candidateKind)
                                .weaponCardId(attached.id())
                                .strikeDefinitionId(strikeDef.id())
                                .firstStrike(effectiveWeaponFirstStrike)
                                .allowedRanges(strikeDef.allowedRanges())
                                .build();
                        if (candidate.usableAt(currentRange)
                                && combat.strikeRestrictionReason(minionId, candidate).isEmpty()) {
                            candidates.add(candidate);
                        }
                    });
                }
            }
        }

        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || minionId.equals(subject))
                    && effect.hasRemainingUses()
                    && (combat.strikePass() == 0
                    || effect.duration() != CombatEffectDuration.ROUND
                    || effect.usesRemaining() >= 0
                    || effect.definition().reusableInRound()
                    || !combat.hasRoundUsedAction("effectStrike:" + effect.id()))) {
                effect.definition().strikeDefinition().ifPresent(strikeDef -> {
                    StrikeCandidate candidate = StrikeCandidate.builder(strikeDef.kind())
                            .strikeDefinitionId(effect.definitionId())
                            .sourceCardId(effect.id())
                            .firstStrike(strikeDef.firstStrike()
                                    || combat.hasEffectFirstStrike(minionId, strikeDef.kind(), null, strikeDef))
                            .allowedRanges(strikeDef.allowedRanges())
                            .build();
                    if (candidate.usableAt(currentRange)
                            && combat.strikeRestrictionReason(minionId, candidate).isEmpty()) {
                        candidates.add(candidate);
                    }
                });
            }
        }

        if (striker.optionalInteger(Attributes.WARNING_SIRENS_DODGE_ROUND, -1) == combat.round()) {
            StrikeCandidate warningDodge = StrikeCandidate.builder(StrikeKind.DODGE)
                    .strikeDefinitionId("102147:dodge")
                    .firstStrike(combat.hasEffectFirstStrike(minionId, StrikeKind.DODGE, null, null))
                    .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                    .build();
            if (warningDodge.usableAt(currentRange)
                    && combat.strikeRestrictionReason(minionId, warningDodge).isEmpty()) {
                candidates.add(warningDodge);
            }
        }
        // Watchtower: The Wolves Feed (102158): Black Hand vampires may strike for 2R damage.
        if (CardRequirements.isVampire().and(CardRequirements.isBlackHand()).test(game, striker)) {
            View wolvesWt = game.views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, v)
                            && "102158".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .findFirst()
                    .orElse(null);
            if (wolvesWt != null) {
                String strikeId = net.vekn.vtes.cards.library.master.MasterShard7StubHelpersWtoZ.WATCHTOWER_WOLVES_STRIKE_2R;
                StrikeDefinition wolvesStrike = game.combatEffectDefinitions() != null
                        ? game.combatEffectDefinitions().findById(strikeId)
                        .flatMap(CombatEffectDefinition::strikeDefinition)
                        .orElse(null)
                        : null;
                StrikeCandidate wolvesCandidate = StrikeCandidate.builder(StrikeKind.SPECIAL)
                        .sourceCardId(wolvesWt.id())
                        .strikeDefinitionId(strikeId)
                        .firstStrike(combat.hasEffectFirstStrike(minionId, StrikeKind.SPECIAL, null, wolvesStrike))
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build();
                if (wolvesCandidate.usableAt(currentRange)
                        && combat.strikeRestrictionReason(minionId, wolvesCandidate).isEmpty()) {
                    candidates.add(wolvesCandidate);
                }
            }
        }

        UUID committedSourceId = combat.strikePass() == 0
                ? combat.committedStrikeSource(minionId).orElse(null)
                : null;
        if (committedSourceId != null) {
            candidates.removeIf(c -> !committedSourceId.equals(c.weaponCardId())
                    && !committedSourceId.equals(c.sourceCardId()));
        }
        UUID oppIdForCost = combat.opposingMinionId(minionId);
        View oppViewForCost = oppIdForCost != null && game.hasView(oppIdForCost)
                ? game.getView(oppIdForCost)
                : null;
        if (oppViewForCost != null) {
            candidates.removeIf(c -> !combat.canAffordStrikeDeclarationSurcharge(striker, oppViewForCost, c));
        }

        boolean optionalNoStrike = (oppViewForCost != null
                && CombatModifier.allowsOptionalNoStrike(game, combat, striker, oppViewForCost))
                || effectAllowsOptionalNoStrike(combat, minionId);
        if (candidates.isEmpty() || optionalNoStrike) {
            StrikeCandidate none = StrikeCandidate.builder(StrikeKind.NONE).build();
            if (committedSourceId != null || optionalNoStrike
                    || combat.strikeRestrictionReason(minionId, none).isEmpty()) {
                candidates.add(none);
            }
        }
        return Collections.unmodifiableList(candidates);
    }

    static void chooseStrike(
            CombatView combat,
            UUID playerId,
            StrikeKind kind,
            UUID weaponCardId,
            UUID sourceCardId,
            String strikeDefinitionId,
            boolean firstStrike,
            boolean continueActionAfterCombat) {
        Game game = combat.game();
        TraceContext context = TraceContext.of(combat, "chooseStrike")
                .argument("playerId", playerId)
                .argument("kind", kind)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(kind, "StrikeKind is null")
                .enter();
        context.require(() -> combat.step() == CombatStep.CHOOSE_STRIKES,
                "Cannot choose strike outside CHOOSE_STRIKES");
        context.require(() -> Optional.of(playerId).equals(combat.impulsePlayerId()),
                "Player does not hold combat impulse");

        UUID minionId = combat.combatantForPlayer(playerId);
        View striker = game.getView(minionId);
        context.require(() -> combat.declaredStrike(minionId).isEmpty(),
                "Minion has already declared a strike in this pass");
        context.require(() -> !continueActionAfterCombat || kind == StrikeKind.COMBAT_ENDS,
                "continueActionAfterCombat is only valid for COMBAT_ENDS");
        if (kind != StrikeKind.NONE && CardRequirements.isInfernal().test(game, striker)) {
            UUID oppId = minionId.equals(combat.actingMinionId())
                    ? combat.defendingMinionId()
                    : combat.actingMinionId();
            View opp = game.hasView(oppId) ? game.getView(oppId) : null;
            boolean oppHasTrueFaith = opp != null && opp.attachedViews().stream().anyMatch(att -> att.isInPlay()
                    && !att.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, att)
                    && "102040".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
            context.require(() -> !oppHasTrueFaith,
                    "Infernal minions cannot strike a minion with True Faith");
        }
        if (combat.round() == 1
                && combat.strikePass() == 0
                && combat.isActingMinion(minionId)
                && combat.optionalInteger(Attributes.CHARGE_BUFFALO_HAND_BONUS, 0) > 0
                && kind != StrikeKind.NONE) {
            context.require(() -> kind == StrikeKind.HAND_STRIKE,
                    "Charge of the Buffalo requires acting vampire's round-1 initial strike to be hand strike");
        }
        if (combat.strikePass() == 0 && kind != StrikeKind.NONE) {
            UUID committedSourceId = combat.committedStrikeSource(minionId).orElse(null);
            if (committedSourceId != null) {
                boolean matchesCommitted = committedSourceId.equals(weaponCardId)
                        || committedSourceId.equals(sourceCardId)
                        || (sourceCardId != null && combat.findViewById(committedSourceId)
                        .filter(CombatEffectView.class::isInstance)
                        .map(CombatEffectView.class::cast)
                        .flatMap(CombatEffectView::sourceCardId)
                        .map(sourceCardId::equals)
                        .orElse(false))
                        || (sourceCardId != null && combat.findViewById(sourceCardId)
                        .filter(CombatEffectView.class::isInstance)
                        .map(CombatEffectView.class::cast)
                        .flatMap(e -> e.optionalId(Attributes.TARGET_CARD))
                        .map(committedSourceId::equals)
                        .orElse(false));
                context.require(() -> matchesCommitted,
                        "Minion is committed to strike with the maneuver source");
            }
        }

        CombatRange currentRange = combat.range();
        String normalizedDefId = (strikeDefinitionId == null || strikeDefinitionId.isBlank())
                ? null
                : strikeDefinitionId.trim();
        WeaponDefinition usedWeapon = null;
        CombatEffectView usedStrikeEffect = null;
        boolean effectiveFirstStrike = firstStrike;
        StrikeCandidate candidate;

        switch (kind) {
            case HAND_STRIKE -> {
                context.require(() -> currentRange == CombatRange.CLOSE,
                        "Hand strike is only allowed at CLOSE range");
                if (sourceCardId != null || normalizedDefId != null) {
                    CombatEffectView matchingHand = combat.findMatchingStrikeEffect(
                            minionId, sourceCardId, normalizedDefId, StrikeKind.HAND_STRIKE);
                    if (matchingHand != null) {
                        context.require(() -> matchingHand.hasRemainingUses()
                                        && (matchingHand.duration() == CombatEffectDuration.COMBAT
                                        || !combat.hasRoundUsedAction("effectStrike:" + matchingHand.id())),
                                "HAND_STRIKE strike effect has already been used");
                        usedStrikeEffect = matchingHand;
                    }
                }
                effectiveFirstStrike = firstStrike
                        || combat.hasEffectFirstStrike(minionId, StrikeKind.HAND_STRIKE, null, null);
                candidate = StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                        .weaponCardId(weaponCardId)
                        .sourceCardId(sourceCardId)
                        .strikeDefinitionId(normalizedDefId)
                        .firstStrike(effectiveFirstStrike)
                        .allowedRanges(CombatRange.CLOSE)
                        .build();
            }
            case WEAPON_STRIKE -> {
                context.require(() -> !combat.isWeaponForbidden(striker.id()),
                        "Weapons cannot be used during this combat");
                context.require(() -> weaponCardId != null,
                        "WeaponCardId is required for WEAPON_STRIKE");
                View weaponView = striker.attachedViews().stream()
                        .filter(v -> weaponCardId.equals(v.id()))
                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v)
                                && !v.optionalBoolean(Attributes.COAGULANT_PENALTY, false))
                        .findFirst()
                        .orElseThrow(() -> context.invalidArgument("Equipped weapon not found on striker").build());
                WeaponDefinition weaponDef = weaponView.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .orElseThrow(() -> context.invalidArgument("Attached card has no WeaponDefinition").build());
                context.require(() -> weaponDef.isUsableBy(game, striker),
                        "Minion cannot use this weapon");
                if (weaponDef.weaponType() == WeaponDefinition.WeaponType.MELEE) {
                    context.require(() -> !CombatModifier.isMeleeWeaponForbidden(game, combat, striker),
                            "Minion cannot use melee weapons");
                }
                if ("101235".equals(weaponView.optionalString(Attributes.CARD_ID).orElse(null))) {
                    context.require(
                            () -> weaponView.optionalInteger(Attributes.MOLOTOV_EQUIPPED_ROUND, 0) != combat.round(),
                            "Molotov Cocktail cannot be used the round it is put in play");
                }
                boolean allowedForRestrictedPass = combat.strikePass() > 0 && combat.optionalId(
                                combat.isActingMinion(minionId)
                                        ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                        : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON)
                        .map(weaponCardId::equals)
                        .orElse(false);
                if (weaponDef.oncePerRound() && !allowedForRestrictedPass) {
                    context.require(() -> !combat.hasUsedWeaponThisRound(weaponCardId),
                            "Weapon has already been used to strike this round");
                }
                String retainerWeaponRound = combat.id() + ":" + combat.round();
                context.require(() -> !retainerWeaponRound.equals(
                                weaponView.optionalString(Attributes.RETAINER_USED_WEAPON_ROUND).orElse(null)),
                        "Weapon has already been used by a retainer this round");
                if (weaponDef.oncePerCombat()) {
                    context.require(() -> !combat.hasUsedWeaponThisCombat(weaponCardId),
                            "Weapon has already been used to strike this combat");
                }
                context.require(() -> combat.round() >= weaponDef.minRound(),
                        "Weapon cannot be used before round " + weaponDef.minRound());
                StrikeDefinition strikeDef = weaponDef.strike();
                context.require(() -> strikeDef.usableAt(currentRange),
                        "Weapon strike is not usable at " + currentRange + " range");
                usedWeapon = weaponDef;
                effectiveFirstStrike = strikeDef.firstStrike()
                        || combat.hasInnateGunFirstStrike(striker, weaponView, weaponDef)
                        || firstStrike
                        || combat.hasEffectFirstStrike(minionId, StrikeKind.WEAPON_STRIKE, weaponDef, strikeDef);
                normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                candidate = StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                        .weaponCardId(weaponCardId)
                        .sourceCardId(sourceCardId)
                        .strikeDefinitionId(normalizedDefId)
                        .firstStrike(effectiveFirstStrike)
                        .allowedRanges(strikeDef.allowedRanges())
                        .build();
            }
            case SPECIAL -> {
                if (net.vekn.vtes.cards.library.master.MasterShard7StubHelpersWtoZ.WATCHTOWER_WOLVES_STRIKE_2R
                        .equals(normalizedDefId)) {
                    boolean blackHandVamp = CardRequirements.isVampire()
                            .and(CardRequirements.isBlackHand())
                            .test(game, striker);
                    boolean wolvesActive = game.views().anyMatch(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, v)
                            && "102158".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    context.require(() -> blackHandVamp && wolvesActive,
                            "Watchtower: The Wolves Feed 2R strike requires a Black Hand vampire and active Watchtower");
                }
                CombatEffectView matchingSpecial = combat.findMatchingStrikeEffect(
                        minionId, sourceCardId, normalizedDefId, StrikeKind.SPECIAL);
                if (matchingSpecial != null) {
                    context.require(() -> matchingSpecial.hasRemainingUses()
                                    && (matchingSpecial.duration() == CombatEffectDuration.COMBAT
                                    || matchingSpecial.definition().reusableInRound()
                                    || !combat.hasRoundUsedAction("effectStrike:" + matchingSpecial.id())),
                            "SPECIAL strike effect has already been used");
                    usedStrikeEffect = matchingSpecial;
                }
                StrikeDefinition strikeDef = combat.resolveStrikeDefinition(minionId, sourceCardId, normalizedDefId)
                        .orElseThrow(() -> context.invalidArgument("StrikeDefinition is required for SPECIAL strike")
                                .build());
                context.require(() -> strikeDef.kind() == StrikeKind.SPECIAL,
                        "StrikeDefinition kind mismatch for SPECIAL strike");
                context.require(() -> strikeDef.usableAt(currentRange),
                        "Special strike is not usable at " + currentRange + " range");
                effectiveFirstStrike = strikeDef.firstStrike()
                        || firstStrike
                        || combat.hasEffectFirstStrike(minionId, StrikeKind.SPECIAL, null, strikeDef);
                normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                candidate = StrikeCandidate.builder(StrikeKind.SPECIAL)
                        .sourceCardId(sourceCardId)
                        .strikeDefinitionId(normalizedDefId)
                        .firstStrike(effectiveFirstStrike)
                        .allowedRanges(strikeDef.allowedRanges())
                        .build();
            }
            case DODGE, COMBAT_ENDS -> {
                if (kind == StrikeKind.COMBAT_ENDS && weaponCardId != null) {
                    context.require(() -> !combat.isWeaponForbidden(minionId),
                            "Weapons cannot be used in this combat");
                    View weaponView = striker.attachedViews().stream()
                            .filter(v -> weaponCardId.equals(v.id()))
                            .filter(v -> v.isInPlay() && !v.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, v)
                                    && !v.optionalBoolean(Attributes.COAGULANT_PENALTY, false))
                            .findFirst()
                            .orElseThrow(() -> context.invalidArgument("Equipped weapon not found on striker").build());
                    WeaponDefinition weaponDef = weaponView.optionalCard()
                            .flatMap(Card::weaponDefinition)
                            .orElseThrow(() -> context.invalidArgument("Attached card has no WeaponDefinition").build());
                    context.require(() -> weaponDef.isUsableBy(game, striker),
                            "Minion cannot use this weapon");
                    StrikeDefinition strikeDef = weaponDef.strike();
                    context.require(() -> strikeDef.kind() == StrikeKind.COMBAT_ENDS,
                            "Weapon strike is not COMBAT_ENDS");
                    if (weaponDef.oncePerRound()) {
                        context.require(() -> !combat.hasUsedWeaponThisRound(weaponCardId),
                                "Weapon has already been used to strike this round");
                    }
                    String retainerCeRound = combat.id() + ":" + combat.round();
                    context.require(() -> !retainerCeRound.equals(
                                    weaponView.optionalString(Attributes.RETAINER_USED_WEAPON_ROUND).orElse(null)),
                            "Weapon has already been used by a retainer this round");
                    if (weaponDef.oncePerCombat()) {
                        context.require(() -> !combat.hasUsedWeaponThisCombat(weaponCardId),
                                "Weapon has already been used to strike this combat");
                    }
                    context.require(() -> combat.round() >= weaponDef.minRound(),
                            "Weapon cannot be used before round " + weaponDef.minRound());
                    context.require(() -> strikeDef.usableAt(currentRange),
                            "Weapon strike is not usable at " + currentRange + " range");
                    usedWeapon = weaponDef;
                    effectiveFirstStrike = strikeDef.firstStrike()
                            || firstStrike
                            || combat.hasEffectFirstStrike(minionId, kind, weaponDef, strikeDef);
                    normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                    candidate = StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                            .weaponCardId(weaponCardId)
                            .sourceCardId(sourceCardId)
                            .strikeDefinitionId(normalizedDefId)
                            .firstStrike(effectiveFirstStrike)
                            .allowedRanges(strikeDef.allowedRanges())
                            .build();
                } else {
                    CombatEffectView matchingAttached = null;
                    for (CombatEffectView effect : combat.attachedEffects()) {
                        UUID subject = effect.subjectId().orElse(null);
                        boolean matchesSubject = subject == null || minionId.equals(subject);
                        boolean matchesSource = sourceCardId != null
                                && (sourceCardId.equals(effect.id())
                                || effect.sourceCardId().map(sourceCardId::equals).orElse(false));
                        boolean matchesDef = normalizedDefId != null && normalizedDefId.equals(effect.definitionId());
                        if (matchesSubject && (matchesSource || matchesDef)
                                && effect.definition().strikeDefinition().map(sd -> sd.kind() == kind).orElse(false)) {
                            matchingAttached = effect;
                            if (effect.hasRemainingUses()) {
                                break;
                            }
                        }
                    }
                    if (matchingAttached != null) {
                        CombatEffectView finalAttached = matchingAttached;
                        context.require(() -> finalAttached.hasRemainingUses()
                                        && (finalAttached.duration() == CombatEffectDuration.COMBAT
                                        || !combat.hasRoundUsedAction("effectStrike:" + finalAttached.id())),
                                kind + " strike effect has no remaining uses");
                        usedStrikeEffect = finalAttached;
                    }
                    Optional<StrikeDefinition> optDef = combat.resolveStrikeDefinition(
                            minionId, sourceCardId, normalizedDefId);
                    if (optDef.isPresent()) {
                        StrikeDefinition strikeDef = optDef.get();
                        context.require(() -> strikeDef.kind() == kind,
                                "StrikeDefinition kind mismatch for " + kind);
                        context.require(() -> strikeDef.usableAt(currentRange),
                                kind + " strike is not usable at " + currentRange + " range");
                        effectiveFirstStrike = strikeDef.firstStrike()
                                || firstStrike
                                || combat.hasEffectFirstStrike(minionId, kind, null, strikeDef);
                        normalizedDefId = normalizedDefId != null ? normalizedDefId : strikeDef.id();
                        candidate = StrikeCandidate.builder(kind)
                                .sourceCardId(sourceCardId)
                                .strikeDefinitionId(normalizedDefId)
                                .firstStrike(effectiveFirstStrike)
                                .allowedRanges(strikeDef.allowedRanges())
                                .build();
                    } else {
                        candidate = StrikeCandidate.builder(kind)
                                .sourceCardId(sourceCardId)
                                .strikeDefinitionId(normalizedDefId)
                                .firstStrike(effectiveFirstStrike)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .build();
                    }
                }
            }
            case NONE -> {
                View strikerView = game.getView(minionId);
                UUID oppIdForNone = combat.opposingMinionId(minionId);
                View oppViewForNone = oppIdForNone != null && game.hasView(oppIdForNone)
                        ? game.getView(oppIdForNone)
                        : null;
                boolean optionalNoStrike = (oppViewForNone != null
                        && CombatModifier.allowsOptionalNoStrike(game, combat, strikerView, oppViewForNone))
                        || effectAllowsOptionalNoStrike(combat, minionId);
                boolean allowNone = combat.strikePass() > 0
                        || optionalNoStrike
                        || combat.legalStrikeCandidates(minionId).stream().allMatch(c -> c.kind() == StrikeKind.NONE);
                context.require(() -> allowNone,
                        "Cannot declare NONE when a legal strike option is available");
                candidate = StrikeCandidate.builder(StrikeKind.NONE)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build();
            }
            default -> throw context.invalidArgument("Unsupported StrikeKind: " + kind).build();
        }

        if (kind != StrikeKind.NONE) {
            View strikerView = game.getView(minionId);
            Optional<String> forbiddenReason = combat.strikeRestrictionReason(minionId, candidate);
            if (forbiddenReason.isPresent()) {
                throw context.invalidArgument(forbiddenReason.get()).build();
            }
            if (combat.strikePass() == 0
                    && ("201421".equals(strikerView.optionalString(Attributes.CARD_ID).orElse(null))
                    || "201421".equals(strikerView.optionalString(Attributes.MERGED_CARD_ID).orElse(null)))
                    && !strikerView.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, strikerView)
                    && combat.isBloodSorceryStrikeCandidate(candidate)) {
                combat.set(Attributes.VALERIUS_THA_STRUCK, true);
            }
            UUID oppIdForSurcharge = combat.opposingMinionId(minionId);
            View oppViewForSurcharge = oppIdForSurcharge != null && game.hasView(oppIdForSurcharge)
                    ? game.getView(oppIdForSurcharge)
                    : null;
            if (oppViewForSurcharge != null) {
                int extraCost = CombatModifier.strikeDeclarationExtraCost(
                        game, combat, strikerView, oppViewForSurcharge, candidate)
                        + effectStrikeDeclarationExtraCost(combat, minionId);
                if (extraCost > 0) {
                    if (CardRequirements.isVampire().test(game, strikerView)) {
                        context.require(() -> strikerView.optionalInteger(Attributes.BLOOD, 0) >= extraCost,
                                "Insufficient blood to pay strike declaration surcharge");
                        StandardGameActions.payBlood(strikerView, extraCost);
                    } else {
                        int life = strikerView.optionalInteger(Attributes.LIFE, 0);
                        context.require(() -> life >= extraCost,
                                "Insufficient life to pay strike declaration surcharge");
                        int remaining = life - extraCost;
                        strikerView.set(Attributes.LIFE, remaining);
                        if (remaining <= 0) {
                            Region dest = CardRequirements.isImbued().test(game, strikerView)
                                    ? Region.INCAPACITATED
                                    : Region.ASH_HEAP;
                            combat.recordPendingRegionChange(
                                    new PendingRegionChange(minionId, dest, RegionChangeCause.ZERO_LIFE));
                        }
                    }
                }
            }
            boolean hasPutrefactionSup = strikerView.attachedViews().stream().anyMatch(att -> att.isInPlay()
                    && !att.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, att)
                    && "101525".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                    && att.optionalBoolean(Attributes.PUTREFACTION_SUPERIOR_ACTIVE, false));
            if (hasPutrefactionSup) {
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .targetMinionId(minionId)
                        .sourceKind(DamageSourceKind.CARD)
                        .sourceEntityId(minionId)
                        .sourceCardId("101525")
                        .damageType(DamageType.NORMAL)
                        .initialAmount(1)
                        .unpreventable(true)
                        .build());
            }
        }

        if (usedWeapon != null) {
            if (weaponCardId != null) {
                combat.markWeaponUsedThisRound(weaponCardId);
            }
            if (usedWeapon.oncePerCombat() && weaponCardId != null) {
                combat.markWeaponUsedThisCombat(weaponCardId);
            }
            if (weaponCardId != null
                    && usedWeapon.weaponType() == WeaponDefinition.WeaponType.RANGED
                    && game.hasView(weaponCardId)
                    && !game.getView(weaponCardId).optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                    .orElse(false)) {
                incrementGunStrikeCountThisCombat(combat, weaponCardId);
            }
            if (combat.strikePass() == 0 && usedWeapon.additionalStrikes() > 0
                    && combat.canGainAdditionalStrike(minionId)) {
                combat.addAdditionalStrikes(minionId, usedWeapon.additionalStrikes());
            }
        }

        DeclaredStrike declared = DeclaredStrike.builder(kind)
                .weaponCardId(weaponCardId)
                .sourceCardId(sourceCardId)
                .strikeDefinitionId(normalizedDefId)
                .firstStrike(effectiveFirstStrike)
                .continueActionAfterCombat(continueActionAfterCombat)
                .build();
        combat.setDeclaredStrike(minionId, declared);
        combat.recordCombatLog("STRIKE", minionId,
                combat.combatantDisplayName(minionId) + " strikes: " + combat.formatStrikeSummary(declared));

        if (kind == StrikeKind.DODGE) {
            combat.set(combat.isActingMinion(minionId) ? Attributes.ACTING_DODGED : Attributes.DEFENDING_DODGED, true);
        }
        if (usedStrikeEffect != null) {
            if (usedStrikeEffect.duration() == CombatEffectDuration.ROUND
                    && usedStrikeEffect.usesRemaining() < 0
                    && !usedStrikeEffect.definition().reusableInRound()) {
                combat.markRoundUsedAction("effectStrike:" + usedStrikeEffect.id());
            }
            if ((kind == StrikeKind.DODGE || kind == StrikeKind.COMBAT_ENDS)
                    && game.hasView(usedStrikeEffect.id())
                    && usedStrikeEffect.consumeUse()) {
                combat.reconcile();
            }
        }

        if (combat.actingDeclaredStrike().isPresent() && combat.defendingDeclaredStrike().isPresent()) {
            Optional<UUID> preStrikeHolder = combat.findPlayablePreStrikeUseHolder(null)
                    .or(combat::findPlayableRotschreckHolder);
            if (preStrikeHolder.isPresent()) {
                combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                combat.setImpulsePlayer(preStrikeHolder.get());
                combat.setStep(CombatStep.RESOLVE_STRIKES);
            } else {
                combat.resolveStrikes();
            }
        } else {
            combat.setImpulsePlayer(combat.opposingPlayerId(playerId));
        }
        context.leave();
    }

    static void applyTargetDamage(CombatView combat, UUID targetId, List<DamagePacket> packets) {
        Game game = combat.game();
        View targetView = combat.findViewById(targetId).orElse(null);
        if (targetView == null) {
            return;
        }
        int normalTotal = 0;
        int strikeAggTotal = 0;
        int envAggTotal = 0;
        int opposingStrikeDamage = 0;
        DamageType strikeBonusType = null;
        UUID strikerId = combat.isCombatant(targetId) ? combat.opposingMinionId(targetId) : null;
        CombatEffectView targetHandAim = null;
        CombatEffectView targetHeadAim = null;
        CombatEffectView targetLegAim = null;
        CombatEffectView targetRetainerDirectAim = null;
        CombatEffectView targetVitalsAim = null;
        if (strikerId != null) {
            for (CombatEffectView e : combat.attachedEffects()) {
                if (!strikerId.equals(e.subjectId().orElse(null))) {
                    continue;
                }
                String defId = e.definition().id();
                if ("101938:aim".equals(defId)) {
                    targetHandAim = e;
                } else if ("101939:aim".equals(defId)) {
                    targetHeadAim = e;
                } else if ("101940:aim".equals(defId)) {
                    targetLegAim = e;
                } else if ("101941:aim".equals(defId) && e.optionalId(Attributes.TARGET_RETAINER_ID).isEmpty()) {
                    targetRetainerDirectAim = e;
                } else if ("101942:aim".equals(defId)) {
                    targetVitalsAim = e;
                }
            }
        }
        boolean combatantImmuneNonAgg = combat.isCombatant(targetId) && combat.isImmuneToNonAggravatedDamage(targetId);
        boolean dealtHandOrMelee = false;
        boolean dealtHandDamage = false;
        boolean dealtNonEnvironmental = false;
        boolean burnIfSentToTorpor = false;
        boolean combatantImmuneAgg = combat.isCombatant(targetId) && isImmuneToAggravatedDamage(combat, targetId);
        for (DamagePacket packet : packets) {
            if (packet.remaining() <= 0) {
                continue;
            }
            if (combatantImmuneNonAgg
                    && packet.damageType() == DamageType.NORMAL
                    && !packet.ignoresNonAggravatedImmunity()) {
                continue;
            }
            if (combatantImmuneAgg && packet.damageType() == DamageType.AGGRAVATED) {
                continue;
            }
            if (packet.burnsIfSentToTorpor()) {
                burnIfSentToTorpor = true;
            }
            if (packet.damageType() == DamageType.NORMAL) {
                normalTotal += packet.remaining();
            } else if (packet.sourceKind() == DamageSourceKind.MINION) {
                strikeAggTotal += packet.remaining();
            } else {
                envAggTotal += packet.remaining();
            }
            if (!packet.sourceKind().isEnvironmental()) {
                dealtNonEnvironmental = true;
            }
            if (strikerId != null && packet.sourceKind() == DamageSourceKind.MINION) {
                if (strikerId.equals(packet.sourceEntityId())) {
                    opposingStrikeDamage += packet.remaining();
                    dealtHandOrMelee = true;
                    if (packet.fromHandStrike()) {
                        dealtHandDamage = true;
                    }
                    if (strikeBonusType == null || packet.damageType() == DamageType.AGGRAVATED) {
                        strikeBonusType = packet.damageType();
                    }
                } else if (packet.sourceEntityId() != null
                        && combat.findViewById(packet.sourceEntityId())
                        .flatMap(View::optionalCard)
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false)) {
                    opposingStrikeDamage += packet.remaining();
                    dealtHandOrMelee = true;
                    if (strikeBonusType == null || packet.damageType() == DamageType.AGGRAVATED) {
                        strikeBonusType = packet.damageType();
                    }
                }
            }
        }
        if (strikeBonusType != null) {
            if (targetVitalsAim != null) {
                if (strikeBonusType == DamageType.AGGRAVATED) {
                    strikeAggTotal += 2;
                } else {
                    normalTotal += 2;
                }
                opposingStrikeDamage += 2;
                combat.set(combat.isActingMinion(targetId)
                        ? Attributes.ACTING_CANNOT_PRESS_ROUND
                        : Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
            }
            if (targetRetainerDirectAim != null) {
                if (strikeBonusType == DamageType.AGGRAVATED) {
                    strikeAggTotal += 1;
                } else {
                    normalTotal += 1;
                }
                opposingStrikeDamage += 1;
            }
            if (targetHandAim != null) {
                recordActionStrengthPenalty(combat, targetId, 1);
                UUID chosenWeaponId = targetHandAim.optionalId(Attributes.TARGET_HAND_WEAPON_CHOICE).orElse(null);
                if (chosenWeaponId != null && game.hasView(chosenWeaponId)) {
                    View w = game.getView(chosenWeaponId);
                    if (w.isInPlay() && Optional.of(targetId).equals(w.attachedToId())) {
                        StandardGameActions.burnPermanentToAshHeap(game, w);
                    }
                }
            }
            if (targetHeadAim != null) {
                combat.set(combat.isActingMinion(targetId)
                        ? Attributes.ACTING_CANNOT_PRESS_ROUND
                        : Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
                if (game.combatEffectDefinitions().findById("101939:lock").isPresent()) {
                    combat.attachEffect("101939:lock", targetId, null, "101939");
                }
                String rangeChoice = targetHeadAim.optionalString(Attributes.TARGET_HEAD_RANGE_CHOICE).orElse("");
                if (("CLOSE".equals(rangeChoice) || "LONG".equals(rangeChoice))
                        && combat.optionalString(Attributes.NEXT_ROUND_RANGE_LOCK).isEmpty()) {
                    combat.set(Attributes.NEXT_ROUND_RANGE_LOCK, rangeChoice);
                }
            }
            if (targetLegAim != null) {
                recordActionTargetLeg(combat, targetId);
            }
        }
        int[] beforeFom = applyFleshOfMarble(
                combat, targetId, packets, normalTotal, strikeAggTotal, envAggTotal, true);
        normalTotal = beforeFom[0];
        strikeAggTotal = beforeFom[1];
        envAggTotal = beforeFom[2];
        if (strikeAggTotal > 0 && combat.isCombatant(targetId) && combat.hasTreatStrikeAggravatedAsNormal(targetId)) {
            normalTotal += strikeAggTotal;
            strikeAggTotal = 0;
        }
        int aggTotal = strikeAggTotal + envAggTotal;
        int aggConverted = CombatModifier.aggravatedConvertedToNormal(game, combat, targetView, aggTotal);
        if (aggConverted > 0) {
            int fromStrike = Math.min(strikeAggTotal, aggConverted);
            strikeAggTotal -= fromStrike;
            envAggTotal -= (aggConverted - fromStrike);
            normalTotal += aggConverted;
        }
        int[] afterFom = applyFleshOfMarble(
                combat, targetId, packets, normalTotal, strikeAggTotal, envAggTotal, false);
        normalTotal = afterFom[0];
        aggTotal = afterFom[1] + afterFom[2];
        int totalDamage = normalTotal + aggTotal;
        if (totalDamage <= 0) {
            return;
        }
        int effectiveOpposingStrikeDamage = Math.min(totalDamage, opposingStrikeDamage);
        if (effectiveOpposingStrikeDamage > 0 && combat.isCombatant(targetId)) {
            String oppDmgKey = combat.isActingMinion(targetId)
                    ? Attributes.ACTING_OPPOSING_STRIKE_DAMAGE_ROUND
                    : Attributes.DEFENDING_OPPOSING_STRIKE_DAMAGE_ROUND;
            combat.set(oppDmgKey, combat.optionalInteger(oppDmgKey, 0) + effectiveOpposingStrikeDamage);
        }
        if (dealtHandOrMelee && strikerId != null && combat.isCombatant(targetId)) {
            combat.set(combat.isActingMinion(strikerId)
                    ? Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING
                    : Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, true);
        }
        if (dealtHandDamage && strikerId != null && combat.isCombatant(targetId)) {
            combat.set(combat.isActingMinion(strikerId)
                    ? Attributes.HAND_DAMAGE_INFLICTED_PASS_ACTING
                    : Attributes.HAND_DAMAGE_INFLICTED_PASS_DEFENDING, true);
        }
        if (dealtNonEnvironmental && strikerId != null && combat.isCombatant(targetId)) {
            combat.set(Attributes.TRANSFUSION_DAMAGED_OPPONENT, targetId);
            combat.parentAction().ifPresent(act -> {
                if (strikerId.equals(act.actingMinionId())) {
                    act.set(Attributes.TRANSFUSION_DAMAGED_OPPONENT, targetId);
                }
            });
        }

        if (targetView.type() != EntityType.MINION && !combat.isCombatant(targetId)) {
            boolean retainerActive = !targetView.isAnyContested()
                    && !CombatModifier.isPermanentSuppressed(game, targetView);
            boolean immuneNonAgg = retainerActive
                    && (targetView.booleanValue(Attributes.IMMUNE_TO_NON_AGGRAVATED, false).value()
                    || targetView.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                    .orElse(false));
            int effectiveRetainerDamage = immuneNonAgg ? aggTotal : totalDamage;
            if (effectiveRetainerDamage <= 0) {
                return;
            }
            boolean hostTakesLoss = retainerActive
                    && targetView.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Attributes.HOST_TAKES_RETAINER_LOSS)))
                    .orElse(false);
            if (hostTakesLoss && targetView.attachedTo().isPresent()) {
                View host = targetView.attachedTo().get();
                if (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !host.isAnyContested()
                        && combat.pendingRegionChange(host.id()).isEmpty()) {
                    applyIlombaRedirectedLoss(game, host, effectiveRetainerDamage);
                    return;
                }
            }
            int currentLife = targetView.optionalInteger(Attributes.LIFE, 0);
            int nextLife = Math.max(0, currentLife - effectiveRetainerDamage);
            targetView.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                targetView.burn(Region.ASH_HEAP);
            }
            return;
        }

        Optional<Card> optCard = targetView.optionalCard();
        boolean isImbued = optCard.map(Card::isImbued).orElse(false)
                && !targetView.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false);
        boolean isMortalAllyTrick = targetView.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
        boolean isAlly = targetView.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                || targetView.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false)
                || optCard.map(card -> "Ally".equals(card.get(Card.TYPE))).orElse(false);
        if (isMortalAllyTrick) {
            int currentBlood = targetView.optionalInteger(Attributes.BLOOD, 0);
            int nextBlood = Math.max(0, currentBlood - totalDamage);
            targetView.set(Attributes.BLOOD, nextBlood);
            if (combat.isCombatant(targetId)) {
                combat.recordDamageInflicted(targetId, totalDamage, dealtHandDamage);
                recordCombatBloodLostToDamage(combat, targetId, currentBlood - nextBlood);
            }
            if (nextBlood <= 0) {
                combat.recordPendingRegionChangeIfNotBurned(targetId, Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE);
            }
            combat.fireOnDamageInflicted(targetId, totalDamage, effectiveOpposingStrikeDamage, dealtHandDamage);
            return;
        }
        if (isImbued || isAlly) {
            int currentLife = targetView.optionalInteger(Attributes.LIFE, 0);
            int nextLife = Math.max(0, currentLife - totalDamage);
            targetView.set(Attributes.LIFE, nextLife);
            if (combat.isCombatant(targetId)) {
                combat.recordDamageInflicted(targetId, totalDamage, dealtHandDamage);
                recordCombatBloodLostToDamage(combat, targetId, currentLife - nextLife);
            }
            if (nextLife <= 0) {
                Region targetRegion = isImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                combat.recordPendingRegionChangeIfNotBurned(targetId, targetRegion, RegionChangeCause.ZERO_LIFE);
            }
            combat.fireOnDamageInflicted(targetId, totalDamage, effectiveOpposingStrikeDamage, dealtHandDamage);
            return;
        }

        applyVampireDamageAndMending(combat, targetView, normalTotal, aggTotal, dealtHandDamage, burnIfSentToTorpor);
        combat.fireOnDamageInflicted(targetId, totalDamage, effectiveOpposingStrikeDamage, dealtHandDamage);
    }

    static void applyPostCombatUnpreventableDamage(CombatView combat, UUID targetId, int amount) {
        Game game = combat.game();
        if (targetId == null || amount <= 0 || !game.hasView(targetId)) {
            return;
        }
        View targetView = game.getView(targetId);
        if (targetView.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            return;
        }
        if (!targetView.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, targetView)
                && (targetView.booleanValue(Attributes.IMMUNE_TO_NON_AGGRAVATED, false).value()
                || targetView.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                .orElse(false))) {
            return;
        }
        int effectiveAmount = amount + incomingDamageBonus(combat, targetId);
        UUID oppStrikerId = combat.isCombatant(targetId) ? combat.opposingMinionId(targetId) : null;
        if (oppStrikerId != null) {
            for (CombatEffectView effect : List.copyOf(combat.attachedEffects())) {
                if ("101942:aim".equals(effect.definition().id())
                        && oppStrikerId.equals(effect.subjectId().orElse(null))) {
                    effectiveAmount += 2;
                    game.removeEntity(effect.id());
                }
            }
            // Nephandus (101272) [LSJ 20080630] [ANK 20170111]: strike damage from opposing minion
            // inflicted after combat (e.g. Catatonic Fear) is also reduced by 1.
            if (!targetView.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, targetView)
                    && "101272".equals(targetView.optionalString(Attributes.CARD_ID).orElse(null))) {
                effectiveAmount = Math.max(0, effectiveAmount - 1);
            }
        }
        View oppStrikerView = oppStrikerId != null && game.hasView(oppStrikerId)
                ? game.getView(oppStrikerId)
                : null;
        int postCombatDelta = CombatModifier.totalIncomingPostCombatDamageDelta(
                game, combat, oppStrikerView, targetView);
        if (postCombatDelta != 0) {
            effectiveAmount = Math.max(0, effectiveAmount + postCombatDelta);
        }
        // Remnant of the Endless Storm (101600): cap each damaging effect at 2.
        if (!targetView.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, targetView)
                && "101600".equals(targetView.optionalString(Attributes.CARD_ID).orElse(null))
                && effectiveAmount > 2) {
            effectiveAmount = 2;
        }
        if (effectiveAmount <= 0) {
            return;
        }
        Optional<Card> optCard = targetView.optionalCard();
        boolean isImbued = optCard.map(Card::isImbued).orElse(false)
                && !targetView.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false);
        boolean isMortalAllyTrick = targetView.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
        boolean isAlly = targetView.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                || targetView.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false)
                || optCard.map(card -> "Ally".equals(card.get(Card.TYPE))).orElse(false);
        if (isMortalAllyTrick) {
            int currentBlood = targetView.optionalInteger(Attributes.BLOOD, 0);
            int nextBlood = Math.max(0, currentBlood - effectiveAmount);
            targetView.set(Attributes.BLOOD, nextBlood);
            if (nextBlood <= 0) {
                combat.recordPendingRegionChangeIfNotBurned(targetId, Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE);
            }
            return;
        }
        if (isImbued || isAlly) {
            int currentLife = targetView.optionalInteger(Attributes.LIFE, 0);
            int nextLife = Math.max(0, currentLife - effectiveAmount);
            targetView.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                Region targetRegion = isImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                combat.recordPendingRegionChangeIfNotBurned(targetId, targetRegion, RegionChangeCause.ZERO_LIFE);
            }
            return;
        }
        applyVampireDamageAndMending(combat, targetView, effectiveAmount, 0, false, false);
    }

    static void applyVampireDamageAndMending(
            CombatView combat,
            View vampireView,
            int normalTotal,
            int aggTotal,
            boolean handDamage,
            boolean burnIfSentToTorpor) {
        UUID vampireId = vampireView.id();
        if (hasActivePotioMartyrium(combat.game(), vampireView)) {
            burnIfSentToTorpor = true;
        }
        boolean treatAggAsNormal = false;
        boolean mendingForbidden = false;
        int costPerPoint = 1;
        for (CombatEffectView effect : combat.attachedEffects()) {
            UUID subject = effect.subjectId().orElse(null);
            if ((subject == null || vampireId.equals(subject)) && effect.hasRemainingUses()) {
                CombatEffectDefinition def = effect.definition();
                if (def.treatAggravatedAsNormal()) {
                    treatAggAsNormal = true;
                }
                if (def.isMendingForbidden()) {
                    mendingForbidden = true;
                }
                costPerPoint = Math.max(costPerPoint, def.mendingBloodCostPerPoint());
            }
        }

        int effectiveNormal = treatAggAsNormal ? normalTotal + aggTotal : normalTotal;
        int effectiveAgg = treatAggAsNormal ? 0 : aggTotal;
        if (effectiveAgg > 0) {
            int converted = consumeDeathPactConversion(combat, vampireId, effectiveAgg);
            if (converted > 0) {
                effectiveAgg -= converted;
                effectiveNormal += converted;
            }
        }
        // [LSJ 20040120]: If a minion immune to non-aggravated damage (e.g., Ex Nihilo) treats
        // aggravated damage as normal, it is also immune to the converted damage.
        if (effectiveNormal > 0
                && !vampireView.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(combat.game(), vampireView)
                && (vampireView.booleanValue(Attributes.IMMUNE_TO_NON_AGGRAVATED, false).value()
                || vampireView.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.IMMUNE_TO_NON_AGGRAVATED)))
                .orElse(false))) {
            effectiveNormal = 0;
        }
        int blood = vampireView.optionalInteger(Attributes.BLOOD, 0);
        int brothersBlood = combat.consumeBrothersBloodMendBudget(vampireId);
        int bloodBurned = 0;

        if (effectiveNormal > 0) {
            if (mendingForbidden) {
                if (burnIfSentToTorpor) {
                    combat.recordPendingRegionChange(
                            new PendingRegionChange(vampireId, Region.ASH_HEAP, RegionChangeCause.UNMENDED_DAMAGE));
                } else if (!combat.hasUndeadPersistence(vampireId)) {
                    combat.recordPendingRegionChangeIfNotBurned(
                            vampireId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
                }
            } else {
                // Regenerative Blood (101586): Samedi host burns 1 blood to mend 2 non-aggravated damage.
                boolean hasRegenerativeBlood = costPerPoint == 1
                        && vampireView.attachedViews().stream()
                        .anyMatch(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(combat.game(), att)
                                && "101586".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                int mendable;
                int spent;
                if (hasRegenerativeBlood) {
                    int bloodNeeded = (effectiveNormal + 1) / 2;
                    spent = Math.min(blood + brothersBlood, bloodNeeded);
                    mendable = Math.min(effectiveNormal, spent * 2);
                } else {
                    mendable = Math.min((blood + brothersBlood) / costPerPoint, effectiveNormal);
                    spent = mendable * costPerPoint;
                }
                int fromBrothers = Math.min(brothersBlood, spent);
                brothersBlood -= fromBrothers;
                int fromSelf = spent - fromBrothers;
                blood -= fromSelf;
                bloodBurned += fromSelf;
                if (effectiveNormal > mendable) {
                    int partial = net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT
                            .consumeSwordOfNulnPartialMendBlood(vampireView, effectiveNormal, mendable, costPerPoint, blood);
                    if (partial > 0) {
                        blood -= partial;
                        bloodBurned += partial;
                    }
                    if (burnIfSentToTorpor) {
                        combat.recordPendingRegionChange(
                                new PendingRegionChange(vampireId, Region.ASH_HEAP, RegionChangeCause.UNMENDED_DAMAGE));
                    } else if (!combat.hasUndeadPersistence(vampireId)) {
                        combat.recordPendingRegionChangeIfNotBurned(
                                vampireId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
                    }
                }
            }
        }

        for (int i = 0; i < effectiveAgg; i++) {
            PendingRegionChange existing = combat.pendingRegionChange(vampireId).orElse(null);
            if (existing != null && existing.targetRegion() == Region.ASH_HEAP) {
                break;
            }
            boolean alreadyWounded = existing != null || combat.hasUndeadPersistence(vampireId);
            if (!alreadyWounded) {
                if (burnIfSentToTorpor) {
                    combat.recordPendingRegionChange(
                            new PendingRegionChange(vampireId, Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
                    break;
                }
                combat.recordPendingRegionChange(
                        new PendingRegionChange(vampireId, Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
            } else if (brothersBlood > 0) {
                brothersBlood--;
            } else if (blood > 0) {
                blood--;
                bloodBurned++;
            } else {
                combat.recordPendingRegionChange(
                        new PendingRegionChange(vampireId, Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
                break;
            }
        }

        vampireView.set(Attributes.BLOOD, blood);
        if (combat.isCombatant(vampireId)) {
            PendingRegionChange pending = combat.pendingRegionChange(vampireId).orElse(null);
            if (pending != null
                    && (pending.targetRegion() == Region.TORPOR || pending.targetRegion() == Region.ASH_HEAP)) {
                triggerPotioMartyriumIfApplicable(combat, vampireView);
            }
            combat.recordBloodLostToDamage(vampireId, bloodBurned);
            combat.recordDamageInflicted(vampireId, effectiveNormal + effectiveAgg, handDamage);
            if (bloodBurned > 0) {
                UUID oppId = combat.opposingMinionId(vampireId);
                if (oppId != null && combat.game().hasView(oppId)) {
                    View opp = combat.game().getView(oppId);
                    if (opp.isInPlay()
                            && !opp.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(combat.game(), opp)
                            && "101333".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                        combat.set(Attributes.OSSIAN_BLOOD_SPENT_ROUND,
                                combat.optionalInteger(Attributes.OSSIAN_BLOOD_SPENT_ROUND, 0) + bloodBurned);
                    }
                }
            }
        }
    }

    /**
     * Tests whether {@code minion} currently has an active, uncontested, unsuppressed
     * {@code Potio Martyrium} ({@code 101425}) attached.
     *
     * @param game   current game instance
     * @param minion minion view to inspect
     * @return {@code true} if {@code Potio Martyrium} is active on {@code minion}
     */
    public static boolean hasActivePotioMartyrium(Game game, View minion) {
        if (game == null || minion == null || !minion.isInPlay() || minion.isAnyContested()) {
            return false;
        }
        return minion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, att)
                && "101425".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Triggers {@code Potio Martyrium} ({@code 101425}) when the attached Gargoyle is burned or
     * would be sent to torpor during combat ({@code [LSJ 20100205]}, {@code [ANK 20181024]}):
     * upgrades any pending torpor transition to burn and enqueues 3 aggravated environmental
     * {@link DamagePacket}s onto the opposing minion and each of its in-play retainers regardless
     * of range, allowing reactive combat prevention.
     *
     * @param combat   active combat view
     * @param gargoyle Gargoyle combatant being burned or sent to torpor
     */
    public static void triggerPotioMartyriumIfApplicable(CombatView combat, View gargoyle) {
        if (combat == null || gargoyle == null || !hasActivePotioMartyrium(combat.game(), gargoyle)) {
            return;
        }
        UUID gargoyleId = gargoyle.id();
        String firedKey = Attributes.POTIO_MARTYRIUM_TRIGGERED + ":" + gargoyleId;
        if (combat.optionalBoolean(firedKey, false)) {
            return;
        }
        combat.set(firedKey, true);
        PendingRegionChange existing = combat.pendingRegionChange(gargoyleId).orElse(null);
        if (existing != null && existing.targetRegion() == Region.TORPOR) {
            combat.recordPendingRegionChange(
                    new PendingRegionChange(gargoyleId, Region.ASH_HEAP, existing.cause()));
        }
        UUID oppId = combat.opposingMinionId(gargoyleId);
        if (oppId == null || !combat.game().hasView(oppId)) {
            return;
        }
        View opp = combat.game().getView(oppId);
        View potio = gargoyle.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(combat.game(), att)
                        && "101425".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(gargoyle);
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(potio.id())
                .sourceCardId("101425")
                .targetMinionId(oppId)
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(3)
                .build());
        for (View att : opp.attachedViews()) {
            if (att.isInPlay()
                    && !att.isAnyContested()
                    && att.optionalCard()
                            .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Retainer"))
                            .orElse(false)) {
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .sourceKind(DamageSourceKind.CARD)
                        .sourceEntityId(potio.id())
                        .sourceCardId("101425")
                        .targetMinionId(att.id())
                        .damageType(DamageType.AGGRAVATED)
                        .initialAmount(3)
                        .build());
            }
        }
    }

    static void applyIlombaRedirectedLoss(Game game, View host, int amount) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(host, "host is null");
        if (amount <= 0) {
            return;
        }
        boolean isVamp = CardRequirements.isVampire().test(game, host);
        if (isVamp) {
            int cur = host.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= amount) {
                host.set(Attributes.BLOOD, cur - amount);
            } else {
                host.set(Attributes.BLOOD, 0);
                StandardGameActions.burnPermanentToAshHeap(game, host);
            }
        } else {
            int cur = host.optionalInteger(Attributes.LIFE, 0);
            int next = Math.max(0, cur - amount);
            host.set(Attributes.LIFE, next);
            if (next <= 0) {
                boolean isImbued = host.optionalCard().map(Card::isImbued).orElse(false);
                if (isImbued) {
                    game.queue().push(Events.changeMinionRegion(
                            host.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
                } else {
                    StandardGameActions.burnPermanentToAshHeap(game, host);
                }
            }
        }
    }

    static boolean isRangedDamagePacket(CombatView combat, DamagePacket packet) {
        return combat.range() == CombatRange.LONG
                || (packet.sourceEntityId() != null
                && combat.isCombatant(packet.sourceEntityId())
                && combat.isDeclaredRangedStrike(packet.sourceEntityId()))
                || (packet.weaponEntityId() != null
                && combat.findViewById(packet.weaponEntityId())
                .flatMap(View::optionalCard)
                .flatMap(Card::weaponDefinition)
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED
                        || w.strike().allowedRanges().contains(CombatRange.LONG))
                .orElse(false))
                || (packet.sourceKind() == DamageSourceKind.MINION
                && !packet.fromHandStrike()
                && packet.sourceCardId() != null
                && combat.game().combatEffectDefinitions() != null
                && combat.game().combatEffectDefinitions().findById(packet.sourceCardId())
                .flatMap(CombatEffectDefinition::strikeDefinition)
                .map(sd -> sd.allowedRanges().contains(CombatRange.LONG))
                .orElse(false));
    }

    static int consumeDeathPactConversion(CombatView combat, UUID vampireId, int maxToConvert) {
        if (combat == null || vampireId == null || maxToConvert <= 0) {
            return 0;
        }
        String raw = combat.optionalString(Attributes.DEATH_PACT_AGG_TO_NORMAL).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        String prefix = vampireId + ":";
        List<String> updated = new ArrayList<>();
        int converted = 0;
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith(prefix) && converted < maxToConvert) {
                int avail = 0;
                try {
                    avail = Integer.parseInt(trimmed.substring(prefix.length()).trim());
                } catch (NumberFormatException ignored) {
                    // ignore malformed token
                }
                int use = Math.min(avail, maxToConvert - converted);
                converted += use;
                int rem = avail - use;
                if (rem > 0) {
                    updated.add(prefix + rem);
                }
            } else {
                updated.add(trimmed);
            }
        }
        combat.set(Attributes.DEATH_PACT_AGG_TO_NORMAL, updated.isEmpty() ? null : String.join(",", updated));
        return converted;
    }

    static boolean isPressForbiddenByAttachment(CombatView combat, View minion) {
        if (combat == null || minion == null) {
            return false;
        }
        Game game = combat.game();
        return minion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "100399".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)));
    }

    static int attachmentPressExtraCost(CombatView combat, View minion) {
        if (combat == null || minion == null) {
            return 0;
        }
        Game game = combat.game();
        return (int) minion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "100512".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        att.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                .count();
    }

    static boolean canAffordAttachmentPressExtraCost(
            Game game, View minion, int grantBloodCost, int attachmentExtraCost) {
        if (minion == null) {
            return false;
        }
        if (CardRequirements.isVampire().test(game, minion)) {
            return minion.optionalInteger(Attributes.BLOOD, 0) >= grantBloodCost + attachmentExtraCost;
        }
        if (grantBloodCost > 0) {
            return false;
        }
        return attachmentExtraCost <= 0 || minion.optionalInteger(Attributes.LIFE, 0) >= attachmentExtraCost;
    }

    static void payAttachmentPressExtraCost(Game game, View minion, int attachmentExtraCost) {
        if (minion == null || attachmentExtraCost <= 0) {
            return;
        }
        if (CardRequirements.isVampire().test(game, minion)) {
            StandardGameActions.payBlood(minion, attachmentExtraCost);
        } else {
            int rem = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - attachmentExtraCost);
            minion.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, minion);
            }
        }
    }

    static void applyShard2CombatEntryEffects(Game game, CombatView combat, boolean fromBlock) {
        // Consignment to Duat [SER] (100415): burn after its acting minion enters combat.
        UUID cAct = combat.actingMinionId();
        UUID cDef = combat.defendingMinionId();
        game.views()
                .filter(v -> v.isInPlay()
                        && "100415".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalId(Attributes.ACTING_MINION)
                        .map(id -> id.equals(cAct) || id.equals(cDef))
                        .orElse(false))
                .toList()
                .forEach(duat -> StandardGameActions.burnPermanentToAshHeap(game, duat));
        // Divine Sign [NEC] (100566): if bearer blocks the chosen minion, chosen minion's
        // controller plays with an open hand during the resulting combat.
        if (fromBlock && cDef != null && cAct != null && game.hasView(cDef)) {
            View blocker = game.getView(cDef);
            boolean hasSupDivineSign = blocker.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, att)
                            && "100566".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                            && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                            att.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                            && Optional.of(cAct).equals(att.optionalId(Attributes.TARGET_MINION)));
            if (hasSupDivineSign) {
                combat.markHandOpenForPlayer(combat.actingPlayerId());
            }
        }
    }
}
