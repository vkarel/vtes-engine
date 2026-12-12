package net.vekn.vtes.cards.library.ally;

import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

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
                && provider.isInPlay() && !provider.isContested()
                && provider.controllerId().equals(subject.controllerId());
    }

static GameActionDefinitionBuilder stealBloodOrLifeAction(
            String actionId, String name, boolean otherPlayerOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ally = action.actingMinion();
                            action.targetMinion().ifPresent(target -> {
                                    if (isVampire().test(game, target)) {
                                        int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                        if (cur > 0) {
                                            target.set(Attributes.BLOOD, cur - 1);
                                            ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                        }
                                    } else if (isAlly().test(game, target)) {
                                        int cur = target.optionalInteger(Attributes.LIFE, 0);
                                        if (cur > 0) {
                                            int rem = cur - 1;
                                            target.set(Attributes.LIFE, rem);
                                            ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                            if (rem <= 0) {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                            }
                                        }
                                    }
                                });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(s -> av.game().views()
                                .filter(v -> isMinion().test(av.game(), v) && isReady().test(av.game(), v)
                                        && !s.id().equals(v.id())
                                        && (!otherPlayerOnly || !s.controllerId().equals(v.controllerId())))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked(),
                        (game, s) -> game.views().anyMatch(v -> isMinion().test(game, v) && isReady().test(game, v)
                                && !s.id().equals(v.id())
                                && (!otherPlayerOnly || !s.controllerId().equals(v.controllerId())))))
                .usable(StandardGameActions.inPlaySelfProviderUsable());
    }
}
