package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Ally library cards.
 */
public final class AllyCardHelpers {

    private AllyCardHelpers() {
    }

    static final String ALLY_TYPE = "Ally";

    static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    static CardBuilder allyBase(
            String id,
            String name,
            String subtype,
            int life,
            int strength,
            int bleed,
            boolean unique,
            String clan,
            int bloodCost,
            int poolCost,
            BiPredicate<Game, View> recruitAssignable,
            BiPredicate<Game, View> recruitUsable) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(ALLY_TYPE)
                .life(life)
                .strength(strength)
                .bleed(bleed);
        if (subtype != null) {
            b.subtype(subtype);
        }
        if (unique) {
            b.unique();
        }
        if (clan != null) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        return b.gameAction(GameActionDefinitionBuilder.create()
                .action(StandardGameActions.recruitAllyActionDefinition(bloodCost, poolCost, false))
                .assignable(recruitAssignable)
                .usable(recruitUsable)
                .usable(StandardGameActions.handProviderUsable()));
    }

    static CombatEffectDefinition.Builder allyCombatKit(
            String id,
            int rangedDamage,
            DamageType damageType,
            boolean withManeuver,
            PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id + ":combat")
                .duration(CombatEffectDuration.COMBAT);
        if (rangedDamage > 0) {
            b.strikeDefinition(StrikeDefinition.builder(id + ":strike", StrikeKind.SPECIAL)
                    .allowedRanges(BOTH_RANGES)
                    .fixedDamage(rangedDamage)
                    .damageType(damageType)
                    .resolver((game, combat, striker, source, declared, opposing) -> {
                        if (opposing.kind() == StrikeKind.DODGE) {
                            return;
                        }
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .damageType(damageType)
                                .initialAmount(rangedDamage)
                                .build());
                    })
                    .build());
        }
        if (withManeuver) {
            b.maneuverGrant(ManeuverGrant.builder("maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        if (pressDir != null) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(pressDir)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return b;
    }

    static GameActionDefinitionBuilder.ProviderPredicate providerSameControllerAsSubject() {
        return (game, provider, subject) -> provider != null && subject != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                && provider.controllerId().equals(subject.controllerId());
    }

    static GameActionDefinitionBuilder stealBloodOrLifeAction(
            String actionId, String name, boolean otherPlayerOnly) {
        return stealBloodOrLifeAction(actionId, name, otherPlayerOnly, false);
    }

    static GameActionDefinitionBuilder stealBloodOrLifeAction(
            String actionId, String name, boolean otherPlayerOnly, boolean includeTorpor) {
        Region[] regions = includeTorpor
                ? new Region[]{Region.READY, Region.TORPOR}
                : new Region[]{Region.READY};
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ally = action.actingMinion();
                            if (ally == null || !ally.isInPlay() || ally.isAnyContested()) {
                                return;
                            }
                            action.targetMinion().ifPresent(target -> {
                                Region reg = target.optionalEnum(Attributes.REGION, Region.class, null);
                                boolean validRegion = reg == Region.READY || (includeTorpor && reg == Region.TORPOR);
                                if (!validRegion
                                        || target.isAnyContested()
                                        || !isMinion().test(game, target)
                                        || target.id().equals(ally.id())
                                        || (otherPlayerOnly && ally.controllerId().equals(target.controllerId()))) {
                                    return;
                                }
                                if (isVampire().test(game, target)) {
                                    int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                    if (cur > 0) {
                                        target.set(Attributes.BLOOD, cur - 1);
                                        ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                    }
                                } else if (isAlly().test(game, target) || isImbued().test(game, target)) {
                                    int cur = target.optionalInteger(Attributes.LIFE, 0);
                                    if (cur > 0) {
                                        int rem = cur - 1;
                                        target.set(Attributes.LIFE, rem);
                                        ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                        if (rem <= 0) {
                                            if (isImbued().test(game, target)) {
                                                game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                                                        target.id(), Region.INCAPACITATED,
                                                        net.vekn.vtes.enums.RegionChangeCause.ZERO_LIFE));
                                            } else {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                            }
                                        }
                                    }
                                }
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a minion to steal 1 blood or life from")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(regions)
                        .candidates(av -> av.subject().map(s -> av.game().views()
                                .filter(v -> isMinion().test(av.game(), v)
                                        && !v.isAnyContested()
                                        && (isReady().test(av.game(), v)
                                                || (includeTorpor && inRegion(Region.TORPOR).test(av.game(), v)))
                                        && !s.id().equals(v.id())
                                        && (!otherPlayerOnly || !s.controllerId().equals(v.controllerId())))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isMinion().test(game, v)
                                && !v.isAnyContested()
                                && (isReady().test(game, v)
                                        || (includeTorpor && inRegion(Region.TORPOR).test(game, v)))
                                && !s.id().equals(v.id())
                                && (!otherPlayerOnly || !s.controllerId().equals(v.controllerId())))))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }
}
