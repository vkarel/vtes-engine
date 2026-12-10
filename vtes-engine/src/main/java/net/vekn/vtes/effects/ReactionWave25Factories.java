package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Card factories for Wave 25 — final remaining {@code Combat / Reaction} and {@code Reaction}
 * cards:
 * <ul>
 *   <li>{@code 100005} — Abandoning the Flesh</li>
 *   <li>{@code 100447} — Crimson Fury</li>
 *   <li>{@code 101307} — The Oath</li>
 *   <li>{@code 101581} — Reform Body</li>
 * </ul>
 */
public final class ReactionWave25Factories {

    private ReactionWave25Factories() {
    }

    /**
     * Builds {@code Abandoning the Flesh} ({@code 100005}): {@code [dem]} Combat / Reaction —
     * only usable if this vampire would be burned (usable in torpor, not Blood Hunt); instead
     * remove this vampire from the game (diablerie, if any, is canceled) and put this card in
     * play (max 1 per Methuselah). Lock during a bleed action to give an acting vampire with
     * {@code [dem]} +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder abandoningTheFlesh(String id) {
        return CardBuilder.create(id)
                .name("Abandoning the Flesh")
                .type("Combat / Reaction")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Abandoning the Flesh (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                                    combat.removePendingRegionChange(vamp.id());
                                    vamp.moveTo(Region.REMOVED);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> putAbandoningTheFleshInPlay(game, vamp.controllerId(), card));
                                    game.reconcile();
                                })))
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable((game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reaction")
                        .name("Abandoning the Flesh (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.DIABLERIE_CANCELED, true);
                                    eff.subject().ifPresent(vamp -> {
                                        vamp.moveTo(Region.REMOVED);
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(card -> putAbandoningTheFleshInPlay(game, vamp.controllerId(), card));
                                        game.reconcile();
                                    });
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(ReactionWave25Factories::isBeingDiablerizedInAction))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Abandoning the Flesh: Lock for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Abandoning the Flesh"))
                        .assignable(vampireWith("dem"))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId())
                                && isBleedAction().test(game, subject)
                                && isActingMinion().test(game, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Crimson Fury} ({@code 100447}): {@code [ani]} Combat / Reaction (1 blood) —
     * only usable when this vampire is being diablerized (usable locked or in torpor).
     * {@code [ani]} cancel the diablerie and the diablerist burns 1 blood;
     * {@code [ANI]} burn both the diablerist and this vampire (diablerie still succeeds).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crimsonFury(String id) {
        return CardBuilder.create(id)
                .name("Crimson Fury")
                .type("Combat / Reaction")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_reaction")
                        .name("Crimson Fury [ani]: Cancel Diablerie")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.DIABLERIE_CANCELED, true);
                                    action.actingMinion().ifPresent(diablerist -> StandardGameActions.payBlood(diablerist, 1));
                                    game.view().appendCurrentActionLogDetail(
                                            "Crimson Fury [ani]: diablerie canceled, diablerist burns 1 blood");
                                }))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(canPayBlood(1), ReactionWave25Factories::isBeingDiablerizedInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_reaction")
                        .name("Crimson Fury [ANI]: Burn Both Vampires")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.BURN_DIABLERIST_ON_SUCCESS, true);
                                    game.view().appendCurrentActionLogDetail(
                                            "Crimson Fury [ANI]: both diablerist and victim will burn");
                                }))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(canPayBlood(1), ReactionWave25Factories::isBeingDiablerizedInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_combat")
                        .name("Crimson Fury [ani] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":inf_combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                                    combat.removePendingRegionChange(vamp.id());
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            vamp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                    UUID oppId = combat.opposingMinionId(vamp.id());
                                    if (oppId != null && game.hasView(oppId)) {
                                        StandardGameActions.payBlood(game.getView(oppId), 1);
                                    }
                                })))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(canPayBlood(1), (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_combat")
                        .name("Crimson Fury [ANI] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":sup_combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                                    UUID oppId = combat.opposingMinionId(vamp.id());
                                    if (oppId != null) {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    }
                                })))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(canPayBlood(1), (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Reform Body} ({@code 101581}): {@code [vic]} Combat / Reaction — only
     * usable if this vampire would be burned (usable locked or in torpor, not Blood Hunt).
     * {@code [vic]} go to torpor instead (diablerie unsuccessful); {@code [VIC]} go to torpor
     * and gain 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reformBody(String id) {
        return CardBuilder.create(id)
                .name("Reform Body")
                .type("Combat / Reaction")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_combat")
                        .name("Reform Body [vic] (Combat)")
                        .combat(reformBodyCombatEffect(id + ":inf_combat", 0))
                        .assignable(vampireWith("vic"))
                        .usable((game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_combat")
                        .name("Reform Body [VIC] (Combat)")
                        .combat(reformBodyCombatEffect(id + ":sup_combat", 2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable((game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_reaction")
                        .name("Reform Body [vic] (Reaction)")
                        .reaction(reformBodyReactionEffect(0))
                        .assignable(vampireWith("vic"))
                        .usable(ReactionWave25Factories::isBeingDiablerizedInAction))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_reaction")
                        .name("Reform Body [VIC] (Reaction)")
                        .reaction(reformBodyReactionEffect(2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(ReactionWave25Factories::isBeingDiablerizedInAction));
    }

    /**
     * Builds {@code The Oath} ({@code 101307}): Combat / Reaction — play once per round when a
     * vampire gains blood from {@code Taste of Vitae} or steals blood from this vampire; put an
     * oath counter on that vampire. While in play on this vampire, it may perform a directed
     * action to put another oath counter on that vampire; a vampire with 2 oath counters from
     * this vampire cannot block or enter combat with this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theOath(String id) {
        return CardBuilder.create(id)
                .name("The Oath")
                .type("Combat / Reaction")
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("The Oath (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInRound(id);
                                    UUID oppId = combat.opposingMinionId(subject.id());
                                    if (oppId != null && game.hasView(oppId)) {
                                        addOathCounter(game.getView(oppId), subject.id(), 1);
                                    }
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                subject.attachView(card);
                                                game.reconcile();
                                            });
                                })))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable((game, subject) -> subject != null
                                && !subject.isUsedInRound(id)
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .map(c -> c.opposingMinionId(subject.id()))
                                        .filter(oppId -> oppId != null && game.hasView(oppId))
                                        .map(game::getView)
                                        .map(opp -> isVampire().test(game, opp))
                                        .orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reaction")
                        .name("The Oath (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInRound(id);
                                    action.actingMinion().ifPresent(actor -> addOathCounter(actor, subject.id(), 1));
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                subject.attachView(card);
                                                game.reconcile();
                                            });
                                })))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyToReact(),
                                (game, subject) -> subject != null
                                        && !subject.isUsedInRound(id)
                                        && game.view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(actor -> isVampire().test(game, actor))
                                                .orElse(false))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("The Oath: Put Second Oath Counter")
                        .action(ActionDefinition.builder(id + ":add_counter")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.targetMinion().orElse(null);
                                    if (actor != null && target != null) {
                                        addOathCounter(target, actor.id(), 1);
                                        game.view().appendCurrentActionLogDetail(
                                                "Added oath counter on "
                                                        + target.optionalCard().map(Card::name).orElse("vampire")
                                                        + " (total " + oathCountersFrom(target, actor.id()) + ")");
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(subject -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isContested()
                                                        && oathCountersFrom(v, subject.id()) >= 1)
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && isReadyAndUnlocked().test(game, subject)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && oathCountersFrom(v, subject.id()) >= 1)));
    }

    /**
     * Builds {@code Coterie Tactics} ({@code 100432}): Reaction — choose another ready unlocked
     * vampire you control of the same sect; both attempt to block using the sum of their
     * intercept. If the block succeeds, both lock and the reacting vampire becomes the blocker.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder coterieTactics(String id) {
        AttributeEffect partnerInterceptEffect = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View source, View host, Value<String> current) {
                if (source == null || source.game() == null) {
                    return current;
                }
                UUID blockerId = host instanceof ActionView av ? av.blockingMinionId().orElse(null) : null;
                UUID subjectId = source.optionalId(Attributes.SUBJECT).orElse(null);
                UUID targetId = source.optionalId(Attributes.TARGET_MINION).orElse(null);
                UUID otherId = Objects.equals(blockerId, targetId) ? subjectId : targetId;
                int extraIntercept = otherId != null && source.game().hasView(otherId)
                        ? Optional.of(source.game().getView(otherId))
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .map(v -> Math.max(0, v.integerValue(Attributes.INTERCEPT, 0).value()))
                                .orElse(0)
                        : 0;
                if (extraIntercept <= 0) {
                    return current;
                }
                int base = 0;
                if (current != null && current.value() != null && !current.value().isBlank()) {
                    try {
                        base = Integer.parseInt(current.value().trim());
                    } catch (NumberFormatException ignored) {
                        base = 0;
                    }
                }
                String next = Integer.toString(base + extraIntercept);
                String desc = "+" + extraIntercept + " combined intercept (Coterie Tactics)";
                return current != null ? current.alter(next, desc) : Value.of(next, desc);
            }
        };
        return CardBuilder.create(id)
                .name("Coterie Tactics")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Coterie Tactics")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .attributeEffect(partnerInterceptEffect)
                                .resolutionEffect(new ActionResolutionEffect(
                                        ActionResolutionTiming.ON_BLOCKED,
                                        (game, action, eff) -> {
                                            eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                            eff.optionalId(Attributes.TARGET_MINION)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(partner -> partner.set(Attributes.LOCKED, true));
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(subject -> sameSectUnlockedPartnerVampires(av.game(), subject)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyToReact(),
                                (game, subject) -> subject != null
                                        && !sameSectUnlockedPartnerVampires(game, subject).isEmpty())));
    }

    /**
     * Builds {@code Determine} ({@code 100534}): {@code [viz]} Reaction (1 conviction) — either
     * lock this reacting Imbued when a monster controlled by your predator bleeds you after
     * blocks are declined to bounce the bleed to your predator's predator, OR lock this Imbued
     * during {@link GameWindow#CANCEL_WINDOW} to cancel an action card played by a monster
     * controlled by your predator or prey (preventing that monster from playing the same action
     * card again this turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder determine(String id) {
        return CardBuilder.create(id)
                .name("Determine")
                .type("Reaction")
                .disciplines("viz")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id + ":bounce")
                        .name("Determine: Bounce Bleed to Predator's Predator")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedToPredatorsPredatorOnAttach()))
                        .assignable(imbuedWith("viz"))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayConviction(1),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                isPredatorActing(),
                                actingMinionMatches(not(isImbued())),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.view().player(subject.controllerId());
                                    PlayerView pred = ctrl.predator();
                                    PlayerView grandPred = pred != null ? pred.predator() : null;
                                    return grandPred != null
                                            && !grandPred.id().equals(ctrl.id())
                                            && !grandPred.id().equals(pred.id());
                                })))
                .gameAction(GameActionDefinitionBuilder.create(id + ":cancel")
                        .name("Determine: Cancel Monster Action Card")
                        .use()
                        .assignable(imbuedWith("viz"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayConviction(1),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                ReactionWave25Factories::isDetermineCancelTarget))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> {
                                StandardGameActions.payConviction(s, 1);
                                s.set(Attributes.LOCKED, true);
                            });
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                String cardId = parent.provider()
                                        .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                                        .or(() -> parent.definition().cardId())
                                        .orElse(null);
                                parent.subject().ifPresent(actor -> {
                                    if (cardId != null) {
                                        actor.markUsedThisTurn("determine_banned:" + cardId);
                                    }
                                });
                            }
                            av.cancelParent();
                        }));
    }

    /**
     * Builds {@code Elder Michaelis's Hold} ({@code 100621}): Reaction (1 blood) — lock reacting
     * vampire, give this card to the acting Methuselah (max 1 per Methuselah), and move an
     * Action Modifier from their ash heap onto this card. Copies of that action modifier cost
     * their vampires +1 blood. During their discard phase they may discard a copy of that card
     * from hand to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elderMichaelissHold(String id) {
        return CardBuilder.create(id)
                .name("Elder Michaelis's Hold")
                .type("Reaction")
                .bloodCost(1)
                .costModifier(ctx -> {
                    if (ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null
                            || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    UUID controllerId = ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    String playedName = ctx.card().name();
                    if (playedName == null || playedName.isBlank()) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean matches = ctx.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested())
                            .filter(v -> id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .anyMatch(hold -> hold.attachedViews().stream()
                                    .anyMatch(att -> att.optionalCard()
                                            .map(Card::name)
                                            .map(playedName::equalsIgnoreCase)
                                            .orElse(false)));
                    return matches ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Elder Michaelis's Hold")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    View holdCard = eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    View chosenMod = eff.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (holdCard != null && chosenMod != null) {
                                        UUID actingPlayerId = action.actingPlayerId();
                                        holdCard.set(Attributes.CONTROLLER, actingPlayerId);
                                        holdCard.moveTo(Region.IN_PLAY);
                                        chosenMod.moveTo(Region.IN_PLAY);
                                        holdCard.attachView(chosenMod);
                                        game.reconcile();
                                        game.view().appendCurrentActionLogDetail(
                                                "Elder Michaelis's Hold placed with "
                                                        + chosenMod.optionalCard().map(Card::name).orElse("modifier")
                                                        + " (+1 blood cost)");
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().view().currentAction()
                                        .map(a -> ashHeapActionModifiers(av.game(), a.actingPlayerId())
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> !playerHasInPlayCard(game, a.actingPlayerId(), id)
                                                && !ashHeapActionModifiers(game, a.actingPlayerId()).isEmpty())
                                        .orElse(false))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_burn")
                        .name("Elder Michaelis's Hold: Discard Copy to Burn")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.provider()
                                        .map(hold -> matchingHandCopiesForHold(av.game(), hold)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.DISCARD).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && !matchingHandCopiesForHold(game, provider).isEmpty())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = av.controller().as(PlayerView.class);
                            av.optionalId(Attributes.TARGET_CARD).ifPresent(ctrl::discardCard);
                            av.provider().ifPresent(hold -> {
                                for (View att : List.copyOf(hold.attachedViews())) {
                                    StandardGameActions.burnPermanentToAshHeap(game, att);
                                }
                                StandardGameActions.burnPermanentToAshHeap(game, hold);
                            });
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Gestalt} ({@code 100815}): {@code [san]} Reaction — choose X ready Blood
     * Brothers you control in the same circle (including this vampire); each burns 1 blood.
     * {@code [san]} +X intercept; {@code [SAN]} +X intercept and this vampire may play cards
     * using all chosen Blood Brothers' disciplines for the remainder of the action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gestalt(String id) {
        AttributeEffect dynamicIntercept = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View source, View host, Value<String> current) {
                int x = source != null ? source.optionalInteger(Attributes.AMOUNT, 0) : 0;
                if (x <= 0) {
                    return current;
                }
                int base = 0;
                if (current != null && current.value() != null && !current.value().isBlank()) {
                    try {
                        base = Integer.parseInt(current.value().trim());
                    } catch (NumberFormatException ignored) {
                        base = 0;
                    }
                }
                String next = Integer.toString(base + x);
                String desc = "+" + x + " intercept (Gestalt)";
                return current != null ? current.alter(next, desc) : Value.of(next, desc);
            }
        };
        return CardBuilder.create(id)
                .name("Gestalt")
                .type("Reaction")
                .disciplines("san")
                .gameAction(gestaltAction(id + ":inf", "Gestalt [san]", false, dynamicIntercept))
                .gameAction(gestaltAction(id + ":sup", "Gestalt [SAN]", true, dynamicIntercept));
    }

    /**
     * Builds {@code Kindred Coercion} ({@code 101049}): {@code [dom]} Reaction (X blood) —
     * only usable during a referendum. {@code [dom]} force X vampires not older than this
     * vampire to abstain (canceling their votes/ballots); {@code [DOM]} take control of X
     * vampires' votes and ballots (flipping already-cast votes if needed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kindredCoercion(String id) {
        return CardBuilder.create(id)
                .name("Kindred Coercion")
                .type("Reaction")
                .disciplines("dom")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Kindred Coercion [dom]: Force Abstain")
                        .reaction(ActionEffectDefinition.reaction())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 20)
                                .maxSelections(av -> av.subject()
                                        .map(s -> Math.min(
                                                s.optionalInteger(Attributes.BLOOD, 0),
                                                kindredCoercionTargets(av.game(), s).size()))
                                        .orElse(0))
                                .candidates(av -> av.subject()
                                        .map(s -> kindredCoercionTargets(av.game(), s)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .variableBloodCost((game, av) -> parseUuidList(
                                av.optionalString(Attributes.TARGET_MINIONS).orElse("")).size())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                inReferendumState(ReferendumState.POLLING),
                                (game, subject) -> subject != null
                                        && !kindredCoercionTargets(game, subject).isEmpty()))
                        .evaluate((game, av) -> game.view().currentReferendum().ifPresent(ref -> {
                            List<UUID> targets = parseUuidList(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            for (UUID tid : targets) {
                                ref.cancelMinionVotesAndAbstain(tid, "Kindred Coercion");
                                ref.forceAbstain(tid, "Kindred Coercion");
                            }
                        })))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Kindred Coercion [DOM]: Redirect Votes")
                        .reaction(ActionEffectDefinition.reaction())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 20)
                                .maxSelections(av -> av.subject()
                                        .map(s -> Math.min(
                                                s.optionalInteger(Attributes.BLOOD, 0),
                                                kindredCoercionTargets(av.game(), s).size()))
                                        .orElse(0))
                                .candidates(av -> av.subject()
                                        .map(s -> kindredCoercionTargets(av.game(), s)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("FOR", "Direct cast votes FOR"),
                                        new ArgumentPromptSpec.OptionItem("AGAINST", "Direct cast votes AGAINST")))
                                .build())
                        .variableBloodCost((game, av) -> parseUuidList(
                                av.optionalString(Attributes.TARGET_MINIONS).orElse("")).size())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                inReferendumState(ReferendumState.POLLING),
                                (game, subject) -> subject != null
                                        && !kindredCoercionTargets(game, subject).isEmpty()))
                        .evaluate((game, av) -> game.view().currentReferendum().ifPresent(ref -> {
                            UUID controllerId = av.controllerId();
                            VoteSide chosenSide = "AGAINST".equals(av.optionalString(Attributes.OPTION).orElse("FOR"))
                                    ? VoteSide.AGAINST
                                    : VoteSide.FOR;
                            List<UUID> targets = parseUuidList(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            for (UUID tid : targets) {
                                int alreadyCast = ref.votesCastByMinion(tid);
                                if (alreadyCast > 0) {
                                    ref.cancelMinionVotesAndAbstain(tid, "Kindred Coercion");
                                    ref.castDirectVotes(controllerId, tid, chosenSide, alreadyCast);
                                }
                                ref.setForcedVoteController(tid, controllerId, "Kindred Coercion");
                            }
                        })));
    }

    /**
     * Builds {@code King's Favor} ({@code 101058}): Guruhi Reaction (Boon) — only usable
     * during a referendum. Grants +3 votes. If this Guruhi casts votes in favor and the
     * referendum passes by at most the votes cast by this Guruhi, put this card in play:
     * the acting vampire cannot block this Guruhi, and you may burn this card during any
     * Methuselah's unlock phase to move up to 3 blood from that vampire to this Guruhi.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kingsFavor(String id) {
        return CardBuilder.create(id)
                .name("King's Favor")
                .type("Reaction")
                .boon()
                .clan("Guruhi")
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return actor != null
                                && Optional.of(candidateBlocker.id())
                                        .equals(source.optionalId(Attributes.KINGS_FAVOR_ACTING_VAMPIRE))
                                && Optional.of(actor.id())
                                        .equals(source.optionalId(Attributes.KINGS_FAVOR_BENEFICIARY));
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("King's Favor")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 3, "+3 votes from King's Favor")
                                .onReferendumResolved((game, referendum, effect) -> {
                                    if (referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                                        return;
                                    }
                                    View guruhi = effect.subject().orElse(null);
                                    View card = effect.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (guruhi == null || card == null) {
                                        return;
                                    }
                                    int guruhiForVotes = referendum.castVotes().stream()
                                            .filter(cv -> guruhi.id().equals(cv.sourceId()) && cv.side() == VoteSide.FOR)
                                            .mapToInt(ReferendumView.CastVote::amount)
                                            .sum();
                                    int margin = referendum.effectiveVotesFor() - referendum.effectiveVotesAgainst();
                                    if (guruhiForVotes > 0 && margin <= guruhiForVotes) {
                                        card.set(Attributes.CONTROLLER, guruhi.controllerId());
                                        referendum.action()
                                                .map(ActionView::actingMinionId)
                                                .ifPresent(idVal -> card.set(Attributes.KINGS_FAVOR_ACTING_VAMPIRE, idVal));
                                        card.set(Attributes.KINGS_FAVOR_BENEFICIARY, guruhi.id());
                                        card.moveTo(Region.IN_PLAY);
                                        game.reconcile();
                                    }
                                }))
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_steal")
                        .name("King's Favor: Burn to Move Up to 3 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && provider.optionalId(Attributes.KINGS_FAVOR_ACTING_VAMPIRE)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .isPresent()
                                && provider.optionalId(Attributes.KINGS_FAVOR_BENEFICIARY)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            View actingVamp = provider.optionalId(Attributes.KINGS_FAVOR_ACTING_VAMPIRE)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View guruhi = provider.optionalId(Attributes.KINGS_FAVOR_BENEFICIARY)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (actingVamp != null && guruhi != null) {
                                int moved = Math.min(3, Math.max(0, actingVamp.optionalInteger(Attributes.BLOOD, 0)));
                                if (moved > 0) {
                                    StandardGameActions.payBlood(actingVamp, moved);
                                    StandardGameActions.gainBloodCapped(guruhi, moved);
                                }
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Winged Second} ({@code 102186}): {@code [fli]} Reaction — usable when
     * another minion you control enters combat with a minion without Flight. Lock this minion;
     * during normal strike resolution in that combat, this minion makes a hand or melee weapon
     * strike (as if at close range) on the opposing minion unless dodged.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wingedSecond(String id) {
        CombatEffectDefinition secondEffect = CombatEffectDefinition.builder(id + ":second")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(-1)
                .onStrikeResolve((game, combat, eff) -> {
                    if (eff.isUsedInCombatRound("winged_second")) {
                        return;
                    }
                    View second = eff.subject().orElse(null);
                    UUID oppId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (second == null || oppId == null || !combat.isCombatant(oppId)) {
                        return;
                    }
                    DeclaredStrike oppStrike = combat.declaredStrike(oppId).orElse(null);
                    if (oppStrike != null && oppStrike.kind() == StrikeKind.DODGE) {
                        eff.markUsedInCombatRound("winged_second");
                        return;
                    }
                    int dmg = Math.max(1, second.integerValue(Attributes.STRENGTH, 1).value());
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(oppId)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(second.id())
                            .sourceCardId(id)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(dmg)
                            .build());
                    eff.markUsedInCombatRound("winged_second");
                    combat.recordCombatLog("EFFECT", second.id(),
                            "Winged Second deals " + dmg + " normal damage");
                })
                .build();
        return CardBuilder.create(id)
                .name("Winged Second")
                .type("Reaction")
                .disciplines("fli")
                .combatEffect(secondEffect)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Winged Second")
                        .use()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && resolveWingedSecondOpponentId(game, subject).isPresent()))
                        .evaluate((game, av) -> {
                            View second = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (second == null || combat == null) {
                                return;
                            }
                            UUID oppId = resolveWingedSecondOpponentId(game, second).orElse(null);
                            if (oppId == null) {
                                return;
                            }
                            second.set(Attributes.LOCKED, true);
                            CombatEffectView eff = CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(id + ":second")
                                    .duration(CombatEffectDuration.COMBAT)
                                    .usesRemaining(-1)
                                    .index(combat.nextEffectSequence())
                                    .subjectId(second.id())
                                    .cardId(id)
                                    .build();
                            eff.set(Attributes.TARGET_MINION, oppId);
                            combat.reconcile();
                        }));
    }

    /**
     * Returns the number of oath counters placed on {@code target} by {@code sourceVampireId}.
     *
     * @param target          vampire view carrying oath counters, may be {@code null}
     * @param sourceVampireId UUID of the vampire that placed the oath counters, may be {@code null}
     * @return non-negative oath counter count
     */
    public static int oathCountersFrom(View target, UUID sourceVampireId) {
        if (target == null || sourceVampireId == null) {
            return 0;
        }
        return parseOathCounters(target.optionalString(Attributes.OATH_COUNTERS).orElse(""))
                .getOrDefault(sourceVampireId, 0);
    }

    /**
     * Adds {@code delta} oath counters from {@code sourceVampireId} onto {@code target}.
     *
     * @param target          vampire view receiving oath counters
     * @param sourceVampireId UUID of the vampire placing the oath counters
     * @param delta           positive number of oath counters to add
     */
    public static void addOathCounter(View target, UUID sourceVampireId, int delta) {
        if (target == null || sourceVampireId == null || delta <= 0) {
            return;
        }
        Map<UUID, Integer> map = parseOathCounters(target.optionalString(Attributes.OATH_COUNTERS).orElse(""));
        map.merge(sourceVampireId, delta, Integer::sum);
        String encoded = map.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> e.getKey() + ":" + e.getValue())
                .reduce((a, b) -> a + "," + b)
                .orElse(null);
        target.set(Attributes.OATH_COUNTERS, encoded);
    }

    private static Map<UUID, Integer> parseOathCounters(String raw) {
        Map<UUID, Integer> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":", 2);
            if (parts.length == 2) {
                try {
                    UUID id = UUID.fromString(parts[0].trim());
                    int count = Integer.parseInt(parts[1].trim());
                    if (count > 0) {
                        map.merge(id, count, Integer::sum);
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return map;
    }

    private static CombatEffectDefinition.Builder reformBodyCombatEffect(String defId, int bonusBlood) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                    combat.removePendingRegionChange(vamp.id());
                    combat.recordPendingRegionChange(new PendingRegionChange(
                            vamp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    if (bonusBlood > 0) {
                        StandardGameActions.gainBloodCapped(vamp, bonusBlood);
                    }
                }));
    }

    private static ActionEffectDefinition.Builder reformBodyReactionEffect(int bonusBlood) {
        return ActionEffectDefinition.reaction()
                .onAttach((game, action, eff) -> {
                    action.set(Attributes.DIABLERIE_CANCELED, true);
                    eff.subject().ifPresent(vamp -> {
                        if (vamp.region() != Region.TORPOR) {
                            vamp.moveTo(Region.TORPOR);
                        }
                        if (bonusBlood > 0) {
                            StandardGameActions.gainBloodCapped(vamp, bonusBlood);
                        }
                    });
                });
    }

    private static void putAbandoningTheFleshInPlay(Game game, UUID controllerId, View card) {
        boolean alreadyControlsOne = game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.id().equals(card.id()))
                .filter(v -> "100005".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .anyMatch(v -> Optional.ofNullable(controllerId).equals(v.optionalId(Attributes.CONTROLLER)));
        if (!alreadyControlsOne) {
            card.set(Attributes.CONTROLLER, controllerId);
            card.moveTo(Region.IN_PLAY);
        }
    }

    private static List<View> sameSectUnlockedPartnerVampires(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        Sect sect = subject.enumValue(Attributes.SECT, Sect.class, null).value();
        if (sect == null) {
            return List.of();
        }
        UUID ctrlId = subject.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> sect == v.enumValue(Attributes.SECT, Sect.class, null).value())
                .toList();
    }

    private static boolean isDetermineCancelTarget(Game game, View imbued) {
        if (game == null || imbued == null) {
            return false;
        }
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || parent.actionType() != GameActionType.ACTION) {
            return false;
        }
        View actor = parent.subject().orElse(null);
        if (actor == null || isImbued().test(game, actor)) {
            return false;
        }
        PlayerView ctrl = game.view().player(imbued.controllerId());
        UUID actorCtrl = actor.optionalId(Attributes.CONTROLLER).orElse(null);
        if (actorCtrl == null) {
            return false;
        }
        boolean fromPredator = ctrl.predator() != null && actorCtrl.equals(ctrl.predator().id());
        boolean fromPrey = ctrl.prey() != null && actorCtrl.equals(ctrl.prey().id());
        return fromPredator || fromPrey;
    }

    private static boolean playerHasInPlayCard(Game game, UUID playerId, String cardId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .anyMatch(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static List<View> ashHeapActionModifiers(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .filter(v -> playerId.equals(v.optionalId(Attributes.OWNER)
                        .or(() -> v.optionalId(Attributes.CONTROLLER)).orElse(null)))
                .filter(v -> v.optionalCard()
                        .map(c -> c.get(Card.TYPE))
                        .map(t -> t != null && t.contains("Action Modifier"))
                        .orElse(false))
                .toList();
    }

    private static List<View> matchingHandCopiesForHold(Game game, View hold) {
        String targetName = hold.attachedViews().stream()
                .map(View::optionalCard)
                .flatMap(Optional::stream)
                .map(Card::name)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
        if (targetName == null) {
            return List.of();
        }
        UUID ctrlId = hold.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard()
                        .map(Card::name)
                        .map(targetName::equalsIgnoreCase)
                        .orElse(false))
                .toList();
    }

    private static GameActionDefinitionBuilder gestaltAction(
            String defId, String name, boolean superior, AttributeEffect dynamicIntercept) {
        ActionEffectDefinition.Builder effBuilder = ActionEffectDefinition.reaction()
                .attributeEffect(dynamicIntercept)
                .onAttach((game, action, eff) -> {
                    View subject = eff.subject().orElse(null);
                    int x = eff.optionalInteger(Attributes.AMOUNT, 0);
                    if (subject == null || x <= 0) {
                        return;
                    }
                    List<View> circle = eligibleCircleBloodBrothers(game, subject);
                    int count = Math.min(x, circle.size());
                    eff.set(Attributes.AMOUNT, count);
                    List<View> chosen = circle.subList(0, count);
                    for (View bb : chosen) {
                        StandardGameActions.payBlood(bb, 1);
                    }
                    if (superior) {
                        List<String> granted = new ArrayList<>();
                        for (View bb : chosen) {
                            if (bb.id().equals(subject.id())) {
                                continue;
                            }
                            for (String disc : Disciplines.ALL) {
                                DisciplineLevel bbLvl = bb.enumValue(disc, DisciplineLevel.class, DisciplineLevel.NONE).value();
                                DisciplineLevel subLvl = subject.enumValue(disc, DisciplineLevel.class, DisciplineLevel.NONE).value();
                                if (bbLvl != null && bbLvl != DisciplineLevel.NONE
                                        && (subLvl == null || bbLvl.ordinal() > subLvl.ordinal())) {
                                    subject.set(disc, bbLvl);
                                    granted.add(disc + "=" + (subLvl != null ? subLvl.name() : "NONE"));
                                }
                            }
                        }
                        if (!granted.isEmpty()) {
                            eff.set(Attributes.OPTION, String.join(",", granted));
                        }
                    }
                });
        if (superior) {
            effBuilder.resolutionEffect(new ActionResolutionEffect(
                    ActionResolutionTiming.ALWAYS,
                    (game, action, eff) -> {
                        View subject = eff.subject().orElse(null);
                        String saved = eff.optionalString(Attributes.OPTION).orElse("");
                        if (subject == null || saved.isBlank()) {
                            return;
                        }
                        for (String token : saved.split(",")) {
                            String[] parts = token.split("=", 2);
                            if (parts.length == 2) {
                                subject.set(parts[0], "NONE".equals(parts[1]) ? null : parts[1]);
                            }
                        }
                    }));
        }
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .reaction(effBuilder)
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.subject()
                                .map(s -> Math.max(1, eligibleCircleBloodBrothers(av.game(), s).size()))
                                .orElse(1))
                        .unit("vampires")
                        .build())
                .assignable(superior ? vampireWithSuperior("san") : vampireWith("san"))
                .usable(allOf(
                        isReadyToReact(),
                        canGainIntercept(),
                        (game, subject) -> subject != null
                                && !eligibleCircleBloodBrothers(game, subject).isEmpty()));
    }

    private static List<View> eligibleCircleBloodBrothers(Game game, View reacting) {
        if (game == null || reacting == null || !hasClan("Blood Brothers").test(game, reacting)) {
            return List.of();
        }
        UUID ctrlId = reacting.controllerId();
        List<View> result = new ArrayList<>();
        if (reacting.optionalInteger(Attributes.BLOOD, 0) >= 1) {
            result.add(reacting);
        }
        game.views()
                .filter(v -> !v.id().equals(reacting.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> hasClan("Blood Brothers").test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .forEach(result::add);
        return result;
    }

    private static List<View> kindredCoercionTargets(Game game, View reacting) {
        if (game == null || reacting == null) {
            return List.of();
        }
        int myCap = reacting.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() <= myCap)
                .toList();
    }

    private static List<UUID> parseUuidList(String csv) {
        List<UUID> out = new ArrayList<>();
        if (csv == null || csv.isBlank()) {
            return out;
        }
        for (String token : csv.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    out.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // ignore invalid token
                }
            }
        }
        return out;
    }

    private static Optional<UUID> resolveWingedSecondOpponentId(Game game, View second) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.step() != CombatStep.BEFORE_RANGE
                || combat.round() != 1
                || combat.isCombatant(second.id())) {
            return Optional.empty();
        }
        UUID myCtrl = second.controllerId();
        View acting = game.hasView(combat.actingMinionId()) ? game.getView(combat.actingMinionId()) : null;
        View defending = game.hasView(combat.defendingMinionId()) ? game.getView(combat.defendingMinionId()) : null;
        if (acting != null && defending != null) {
            if (myCtrl.equals(acting.optionalId(Attributes.CONTROLLER).orElse(null))
                    && !hasDiscipline("fli").test(game, defending)) {
                return Optional.of(defending.id());
            }
            if (myCtrl.equals(defending.optionalId(Attributes.CONTROLLER).orElse(null))
                    && !hasDiscipline("fli").test(game, acting)) {
                return Optional.of(acting.id());
            }
        }
        return Optional.empty();
    }

    private static boolean isBeingDiablerizedInAction(Game game, View subject) {
        if (game == null || subject == null || !subject.isInPlay() || subject.isContested()) {
            return false;
        }
        if (game.view().currentReferendum().isPresent()) {
            return false;
        }
        return game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.DIABLERIE
                        || StandardGameActions.DIABLERIE.equals(a.actionDefinitionId()))
                .filter(a -> a.targetMinionId().map(subject.id()::equals).orElse(false))
                .isPresent();
    }
}
