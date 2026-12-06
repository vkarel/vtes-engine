package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability-builder factories for Wave 7 crypt vampires: burn-blood action/vote boosts,
 * innate enter-combat (rush) actions, discipline cost reductions, innate aggravated hand damage,
 * combat maneuver/press abilities, and discard-phase unlocks.
 */
public final class VampireAbilityFactories {

    /**
     * Usage limit cadence for vampire activated abilities.
     */
    public enum UsageLimit {
        /** No usage cap beyond blood/window availability. */
        UNLIMITED,
        /** At most once per action. */
        ONCE_PER_ACTION,
        /** At most once per turn. */
        ONCE_PER_TURN
    }

    private VampireAbilityFactories() {
    }

    // -------------------------------------------------------------------------
    // Burn-Blood Stat / Vote Abilities
    // -------------------------------------------------------------------------

    /**
     * Builds an innate vampire action-modifier ability that burns {@code bloodCost} blood to gain
     * {@code +bleedBonus} bleed during the current bleed action.
     *
     * @param cardId     vampire KRCG card ID
     * @param vampName   vampire display name
     * @param bloodCost  blood burned per activation
     * @param bleedBonus bleed bonus granted
     * @param limit      usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForBleed(
            String cardId, String vampName, int bloodCost, int bleedBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + bleedBonus + " Bleed")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isActingMinion(),
                        isBleedAction(),
                        canPayBlood(bloodCost),
                        withinUsageLimit(actionId, limit)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    game.view().currentAction().ifPresent(a -> a.set(
                            Attributes.BLEED_AMOUNT,
                            a.optionalInteger(Attributes.BLEED_AMOUNT, 0) + bleedBonus));
                    recordUsage(game, vamp, actionId, limit);
                }));
    }

    /**
     * Builds an innate vampire reaction ability that burns {@code bloodCost} blood to gain
     * {@code +interceptBonus} intercept for the current action.
     *
     * @param cardId         vampire KRCG card ID
     * @param vampName       vampire display name
     * @param bloodCost      blood burned per activation
     * @param interceptBonus intercept bonus granted
     * @param limit          usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForIntercept(
            String cardId, String vampName, int bloodCost, int interceptBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_intercept";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + interceptBonus + " Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, interceptBonus, "+" + interceptBonus + " intercept from " + vampName)
                        .onAttach((game, action, effect) -> effect.subject().ifPresent(vamp -> {
                            StandardGameActions.payBlood(vamp, bloodCost);
                            recordUsage(game, vamp, actionId, limit);
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyToReact(),
                        canPayBlood(bloodCost),
                        canGainIntercept(),
                        withinUsageLimit(actionId, limit)));
    }

    /**
     * Builds an innate vampire ability that burns {@code bloodCost} blood to gain
     * {@code +stealthBonus} stealth for the current action.
     *
     * @param cardId       vampire KRCG card ID
     * @param vampName     vampire display name
     * @param bloodCost    blood burned per activation
     * @param stealthBonus stealth bonus granted
     * @param limit        usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForStealth(
            String cardId, String vampName, int bloodCost, int stealthBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + stealthBonus + " Stealth")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(bloodCost),
                        canGainStealth(),
                        withinUsageLimit(actionId, limit)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    game.view().currentAction().ifPresent(a -> a.set(
                            Attributes.STEALTH,
                            a.optionalInteger(Attributes.STEALTH, 0) + stealthBonus));
                    recordUsage(game, vamp, actionId, limit);
                }));
    }

    /**
     * Builds an innate vampire polling-step ability that burns {@code bloodCost} blood to gain
     * {@code +voteBonus} votes during the current referendum.
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned per activation
     * @param voteBonus votes granted
     * @param limit     usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForVote(
            String cardId, String vampName, int bloodCost, int voteBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_vote";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + voteBonus + " Vote")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(bloodCost),
                        hasActiveReferendum(),
                        inReferendumState(ReferendumState.POLLING),
                        withinUsageLimit(actionId, limit)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    game.view().currentReferendum()
                            .ifPresent(ref -> ref.addMinionBonusVotes(vamp.id(), voteBonus));
                    recordUsage(game, vamp, actionId, limit);
                }));
    }

    // -------------------------------------------------------------------------
    // Enter Combat (Rush) Abilities
    // -------------------------------------------------------------------------

    /**
     * Builds an innate directed enter-combat action on a vampire targeting any ready minion
     * matching {@code targetPredicate}.
     *
     * @param cardId          vampire KRCG card ID
     * @param actionName      human-readable action name
     * @param bonusStealth    innate stealth bonus on the action (0 or 1)
     * @param bloodCost       blood cost paid by the acting vampire (0 or 1)
     * @param targetPredicate predicate evaluated as {@code (actor, candidateTarget)}
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder enterCombatAction(
            String cardId,
            String actionName,
            int bonusStealth,
            int bloodCost,
            BiPredicate<View, View> targetPredicate) {
        Objects.requireNonNull(cardId, "cardId is null");
        Objects.requireNonNull(targetPredicate, "targetPredicate is null");
        String actionId = cardId + ":enter_combat";
        ActionDefinition.Builder actionDef = ActionDefinition.builder(actionId)
                .directed(true)
                .enterCombat()
                .resolveAction((game, action) -> {
                    if (bloodCost > 0) {
                        action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, bloodCost));
                    }
                    StandardGameActions.resolveEnterCombatAction(game, action);
                });
        if (bonusStealth > 0) {
            actionDef.baseStealth(bonusStealth);
        }
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(actionDef)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return java.util.List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.id().equals(actor.id()))
                                    .filter(v -> targetPredicate.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire());
        BiPredicate<Game, View> usable = allOf(
                inPhase(Phase.MINION),
                isReadyAndUnlocked(),
                (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.id().equals(subject.id())
                        && targetPredicate.test(subject, v)));
        if (bloodCost > 0) {
            usable = allOf(usable, canPayBlood(bloodCost));
        }
        return builder.usable(usable);
    }

    /**
     * Builds a provided directed enter-combat action allowing any vampire of {@code attackerClan}
     * to enter combat with this vampire (e.g. {@code Huang, Blood Cultist}, {@code Margarite}).
     *
     * @param cardId       target vampire's KRCG card ID
     * @param vampName     target vampire's name
     * @param attackerClan clan allowed to rush this vampire
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder othersCanEnterCombatAction(
            String cardId, String vampName, String attackerClan) {
        String actionId = cardId + ":rushed_by_" + attackerClan.toLowerCase().replace(' ', '_');
        return GameActionDefinitionBuilder.create(actionId)
                .name("Enter Combat with " + vampName)
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction((game, action) -> {
                            UUID targetId = action.optionalId(Attributes.PROVIDER)
                                    .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                    .orElse(null);
                            if (targetId != null) {
                                action.set(Attributes.TARGET_MINION, targetId);
                            }
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        }))
                .assignable(allOf(isVampire(), hasClan(attackerClan)))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && subject != null
                        && !subject.id().equals(provider.id()));
    }

    /**
     * Helper predicate checking whether {@code candidate}'s controller is the predator or prey of
     * {@code actor}'s controller.
     *
     * @param actor     acting vampire view
     * @param candidate candidate target minion view
     * @return {@code true} if candidate is controlled by actor's predator or prey
     */
    public static boolean isControlledByPredatorOrPrey(View actor, View candidate) {
        if (actor == null || candidate == null || actor.game() == null) {
            return false;
        }
        UUID actorCtrlId = actor.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID candCtrlId = candidate.optionalId(Attributes.CONTROLLER).orElse(null);
        if (actorCtrlId == null || candCtrlId == null || actorCtrlId.equals(candCtrlId)) {
            return false;
        }
        PlayerView actorCtrl = actor.game().view().player(actorCtrlId);
        UUID preyId = actorCtrl.prey() != null ? actorCtrl.prey().id() : null;
        UUID predId = actorCtrl.predator() != null ? actorCtrl.predator().id() : null;
        return candCtrlId.equals(preyId) || candCtrlId.equals(predId);
    }

    // -------------------------------------------------------------------------
    // Discipline Card Cost Reductions
    // -------------------------------------------------------------------------

    /**
     * Builds a {@link CostModifier} reducing the blood cost of cards requiring {@code disciplineCode}
     * by 1 for the vampire identified by {@code cardId} (optionally restricted to combat cards).
     *
     * @param cardId         vampire KRCG card ID
     * @param disciplineCode 3-letter discipline code (e.g. {@code "pro"})
     * @param combatOnly     {@code true} to apply only to combat cards
     * @return configured {@link CostModifier}
     */
    public static CostModifier selfDisciplineCostMinusOne(
            String cardId, String disciplineCode, boolean combatOnly) {
        String discName = DisciplineHelper.toDiscipline(disciplineCode);
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !cardId.equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (combatOnly && ctx.actionType() != GameActionType.COMBAT
                    && !"Combat".equalsIgnoreCase(ctx.card().get(net.vekn.vtes.cards.Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            return ctx.card().get(discName) != null
                    ? CostModifier.CostDelta.blood(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds a {@link CostModifier} reducing the blood cost of cards requiring {@code disciplineCode}
     * by 1 for vampires of {@code targetClan} controlled by the same Methuselah while {@code cardId}
     * is ready (e.g. {@code Angelique}).
     *
     * @param cardId         aura vampire KRCG card ID
     * @param targetClan     discounted clan controlled by the same Methuselah
     * @param disciplineCode 3-letter discipline code
     * @return configured {@link CostModifier}
     */
    public static CostModifier clanAuraDisciplineCostMinusOne(
            String cardId, String targetClan, String disciplineCode) {
        String discName = DisciplineHelper.toDiscipline(disciplineCode);
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.card().get(discName) == null || !hasClan(targetClan).test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID ctrlId = ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean auraReady = ctx.game().views().anyMatch(v -> v.isInPlay()
                    && !v.isContested()
                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return auraReady ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
        };
    }

    // -------------------------------------------------------------------------
    // Innate Aggravated Hand Damage, Maneuver/Press & Discard Unlock
    // -------------------------------------------------------------------------

    /**
     * Returns an {@link AttributeEffect} marking a vampire's innate hand strikes as aggravated
     * (evaluated by {@link net.vekn.vtes.views.CombatView#handStrikeDamageType(UUID)}).
     *
     * @return aggravated hand damage attribute effect
     */
    public static AttributeEffect aggravatedHandDamage() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.AGGRAVATED_HAND_DAMAGE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null
                        ? current.alter("true", "Aggravated hand strikes")
                        : Value.of("true", "Aggravated hand strikes");
            }
        };
    }

    /**
     * Builds an innate {@link CombatEffectDefinition.Builder} granting 1 optional maneuver once per
     * combat for {@code bloodCost} blood (e.g. {@code Don Cruez, The Idealist}).
     *
     * @param cardId    vampire KRCG card ID
     * @param bloodCost blood cost per maneuver
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder oncePerCombatBloodManeuver(String cardId, int bloodCost) {
        return CombatEffectDefinition.builder(cardId + ":combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder(cardId + ":maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(bloodCost)
                        .build());
    }

    /**
     * Builds an innate combat ability burning {@code bloodCost} blood once per combat to gain
     * 1 optional press (e.g. {@code Marty Lechtansi}).
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned to gain the press
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder oncePerCombatBloodPress(
            String cardId, String vampName, int bloodCost) {
        String actionId = cardId + ":press_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for 1 Press")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder(cardId + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .variableBloodCost((game, av) -> bloodCost)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.PRESS),
                        canPayBlood(bloodCost),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> !c.id().toString().equals(
                                                subject.optionalString("usedCombat:" + actionId).orElse(null)))
                                        .orElse(false)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(c -> vamp.set("usedCombat:" + actionId, c.id().toString()))));
    }

    /**
     * Builds an innate discard-phase ability burning {@code bloodCost} blood to unlock this vampire
     * (e.g. {@code Gunther, Beast Lord}).
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned to unlock
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder discardPhaseBurnBloodToUnlock(
            String cardId, String vampName, int bloodCost) {
        String actionId = cardId + ":discard_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood to Unlock in Discard Phase")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.DISCARD),
                        isActivePlayer(),
                        isReady(),
                        isLocked(),
                        canPayBlood(bloodCost)))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    vamp.set(Attributes.LOCKED, false);
                }));
    }

    // -------------------------------------------------------------------------
    // Usage Tracking Helpers
    // -------------------------------------------------------------------------

    private static BiPredicate<Game, View> withinUsageLimit(String key, UsageLimit limit) {
        return switch (limit) {
            case UNLIMITED -> (game, subject) -> true;
            case ONCE_PER_TURN -> (game, subject) -> subject != null && !subject.isUsedThisTurn(key);
            case ONCE_PER_ACTION -> (game, subject) -> {
                if (game == null || subject == null) {
                    return false;
                }
                String lastUsed = subject.optionalString("usedAction:" + key).orElse(null);
                return game.view().currentReferendum()
                        .map(r -> !r.id().toString().equals(lastUsed))
                        .orElseGet(() -> game.view().currentAction()
                                .map(ActionView::id)
                                .map(id -> !id.toString().equals(lastUsed))
                                .orElse(false));
            };
        };
    }

    private static void recordUsage(Game game, View subject, String key, UsageLimit limit) {
        switch (limit) {
            case UNLIMITED -> { }
            case ONCE_PER_TURN -> subject.markUsedThisTurn(key);
            case ONCE_PER_ACTION -> {
                if (game.view().currentReferendum().isPresent()) {
                    subject.set("usedAction:" + key, game.view().currentReferendum().orElseThrow().id().toString());
                } else {
                    game.view().currentAction()
                            .ifPresent(a -> subject.set("usedAction:" + key, a.id().toString()));
                }
            }
        }
    }
}
