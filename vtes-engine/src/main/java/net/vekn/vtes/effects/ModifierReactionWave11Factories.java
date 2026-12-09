package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasBleedRedirectTarget;
import static net.vekn.vtes.cards.CardRequirements.hasBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notPlayedLimitedBleedModifier;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.providerControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for Wave 11 Action Modifiers (24 cards) and Reactions (22 cards).
 */
public final class ModifierReactionWave11Factories {

    private static final String ACTION_MODIFIER_TYPE = "Action Modifier";
    private static final String REACTION_TYPE = "Reaction";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);

    private ModifierReactionWave11Factories() {
    }

    // =========================================================================
    // Group 1: 24 Action Modifiers (StandardCardsActionModifiers.java)
    // =========================================================================

    /**
     * Builds {@code Ancestor's Insight} ({@code 100062}): Laibon; {@code [aus]} Reaction reduce
     * bleed against you by 1; {@code [AUS]} AM +1 bleed (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ancestorsInsight(String id) {
        return CardBuilder.create(id)
                .name("Ancestor's Insight")
                .type("Action Modifier / Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ancestor's Insight"))
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Ancestor's Insight")
                                .limitedBleed())
                        .assignable(allOf(vampireWithSuperior("aus"), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Aura Absorption} ({@code 100111}): {@code [aus]} Reaction burn 1 blood for +1
     * intercept; {@code [myt]} Reaction +1 intercept; {@code [MYT]} AM +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder auraAbsorption(String id) {
        return CardBuilder.create(id)
                .name("Aura Absorption")
                .type("Action Modifier / Reaction")
                .disciplines("myt aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Aura Absorption")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Aura Absorption"))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Aura Absorption"))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Breath of Thanatos} ({@code 100249}): cost 1; {@code [nec]} AM +2 stealth
     * during an action to recruit or employ a wraith; {@code [NEC]} Combat Strike: 1 aggravated.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder breathOfThanatos(String id) {
        BiPredicate<Game, View> recruitingOrEmployingWraith = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    String sub = c.get(Card.SUBTYPE);
                    return type != null && (type.contains("Ally") || type.contains("Retainer"))
                            && sub != null && sub.toLowerCase().contains("wraith");
                })
                .orElse(false);
        return CardBuilder.create(id)
                .name("Breath of Thanatos")
                .type("Action Modifier / Combat")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Breath of Thanatos"))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth(),
                                recruitingOrEmployingWraith)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .fixedDamage(1)
                                        .damageType(DamageType.AGGRAVATED)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                                    .sourceKind(DamageSourceKind.MINION)
                                                    .sourceEntityId(striker.id())
                                                    .damageType(DamageType.AGGRAVATED)
                                                    .initialAmount(1)
                                                    .build());
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Circumspect Revelation} ({@code 100350}): Black Hand; usable when a Sabbat
     * vampire attempts to block -> block fails and that vampire cannot attempt to block again.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder circumspectRevelation(String id) {
        BiPredicate<Game, View> sabbatAttemptingBlock = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> vampireOfSect(Sect.SABBAT).test(game, b))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Circumspect Revelation")
                .type(ACTION_MODIFIER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReady(), isActingMinion(), hasBlockingMinion(), sabbatAttemptingBlock)));
    }

    /**
     * Builds {@code Day Operation} ({@code 100502}): cost 1; {@code [for]} as action announced,
     * vampires cannot block this action and acting vampire goes to torpor after resolving;
     * {@code [FOR]} as above, usable even if a minion is attempting to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dayOperation(String id) {
        ActionEffectDefinition.Builder inf = ActionEffectDefinition.modifier()
                .asActionIsAnnounced()
                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker))
                .onResolution((game, action, eff) -> action.actingMinion()
                        .filter(m -> m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(m -> game.queue().push(Events.changeMinionRegion(
                                m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT))));
        ActionEffectDefinition.Builder sup = ActionEffectDefinition.modifier()
                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker))
                .onAttach((game, action, eff) -> action.blockingMinion()
                        .filter(b -> isVampire().test(game, b))
                        .ifPresent(b -> action.failCurrentBlock()))
                .onResolution((game, action, eff) -> action.actingMinion()
                        .filter(m -> m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(m -> game.queue().push(Events.changeMinionRegion(
                                m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT))));
        return CardBuilder.create(id)
                .name("Day Operation")
                .type(ACTION_MODIFIER_TYPE)
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(inf)
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(sup)
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())));
    }

    /**
     * Builds {@code Dirty Little Secrets} ({@code 100547}): Nosferatu antitribu; on successful
     * bleed, burn 1 top library card of target Methuselah for each pool bled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dirtyLittleSecrets(String id) {
        return CardBuilder.create(id)
                .name("Dirty Little Secrets")
                .type(ACTION_MODIFIER_TYPE)
                .clan("Nosferatu antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    int bled = Math.max(0, action.bleedAmount());
                                    if (bled <= 0) {
                                        return;
                                    }
                                    action.effectiveTargetPlayerId().ifPresent(targetId -> {
                                        PlayerView target = game.view().player(targetId);
                                        List<CardView> lib = target.library();
                                        int toBurn = Math.min(bled, lib.size());
                                        for (int i = 0; i < toBurn; i++) {
                                            lib.get(i).moveTo(Region.ASH_HEAP);
                                        }
                                        target.reconcile();
                                    });
                                }))
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), isActionSucceeded())));
    }

    /**
     * Builds {@code Divine Image} ({@code 100565}): cost 1, as action announced; {@code [ser]}
     * -1 stealth, +1 strength & prevent 1 damage/combat carryover; {@code [SER]} as above with +1
     * unlimited bleed during a bleed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder divineImage(String id) {
        String combatBuffId = id + ":combat_buff";
        return CardBuilder.create(id)
                .name("Divine Image")
                .type(ACTION_MODIFIER_TYPE)
                .disciplines("ser")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(combatBuffId)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .delta(Attributes.STRENGTH, 1, "+1 strength from Divine Image")
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Divine Image")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, combatBuffId)))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Divine Image")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Divine Image")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, combatBuffId)))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction())));
    }

    /**
     * Builds {@code The Eldest Are Kholo} ({@code 100622}): Ravnos, polling step;
     * {@code [AM]} each Laibon Ravnos gets +2 votes; {@code [RXN]} each Ravnos gets +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theEldestAreKholo(String id) {
        return CardBuilder.create(id)
                .name("The Eldest Are Kholo")
                .type("Action Modifier / Reaction")
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> game.view().currentReferendum().ifPresent(ref ->
                                        game.views()
                                                .filter(v -> isReady().test(game, v)
                                                        && vampireOfClan("Ravnos").test(game, v)
                                                        && hasSect(Sect.LAIBON).test(game, v))
                                                .forEach(v -> ref.addMinionBonusVotes(v.id(), 2)))))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum().ifPresent(ref ->
                                        game.views()
                                                .filter(v -> isReady().test(game, v)
                                                        && vampireOfClan("Ravnos").test(game, v))
                                                .forEach(v -> ref.addMinionBonusVotes(v.id(), 1)))))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(isReadyToReact(), hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING))));
    }

    /**
     * Builds {@code Esteem} ({@code 100664}): at end of a successful action directed at the
     * Methuselah with the Edge -> you gain the Edge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder esteem(String id) {
        BiPredicate<Game, View> directedAtEdgeHolder = (game, s) -> game.view().currentAction()
                .filter(ActionView::isDirected)
                .flatMap(ActionView::effectiveTargetPlayerId)
                .map(targetId -> game.view().hasEdge(targetId))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Esteem")
                .type(ACTION_MODIFIER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> game.view().setEdgeHolder(action.actingPlayerId())))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), isActingMinion(), isActionSucceeded(), directedAtEdgeHolder)));
    }

    /**
     * Builds {@code Excellent Thirst} ({@code 100670}): Laibon with 0 blood; when hunting
     * successfully -> +2 hunt blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder excellentThirst(String id) {
        return CardBuilder.create(id)
                .name("Excellent Thirst")
                .type(ACTION_MODIFIER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 2))))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), isActingMinion(), isHuntAction(),
                                (game, s) -> s.optionalInteger(Attributes.BLOOD, 0) == 0)));
    }

    /**
     * Builds {@code Eyes of the Serpent} ({@code 100686}): {@code [ser]} AM acting minion cannot
     * be blocked by allies this action; {@code [SER]} Combat S:CE vs ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyesOfTheSerpent(String id) {
        BiPredicate<Game, View> opposingIsAlly = (game, s) -> game != null && s != null
                && game.view().currentCombat()
                        .filter(c -> c.isCombatant(s.id()))
                        .map(c -> game.getView(c.opposingMinionId(s.id())))
                        .map(opp -> isAlly().test(game, opp))
                        .orElse(false);
        return CardBuilder.create(id)
                .name("Eyes of the Serpent")
                .type("Action Modifier / Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, eff, blocker) -> isAlly().test(game, blocker)))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .build()))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(opposingIsAlly));
    }

    /**
     * Builds {@code The Guruhi Are the Land} ({@code 100873}): Guruhi; bleed -> +1 bleed (limited);
     * hunt -> +1 blood on success; equip -> unlock on success.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theGuruhiAreTheLand(String id) {
        BiPredicate<Game, View> isEquip = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return type != null && type.contains("Equipment");
                })
                .orElse(false);
        return CardBuilder.create(id)
                .name("The Guruhi Are the Land")
                .type(ACTION_MODIFIER_TYPE)
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from The Guruhi Are the Land")
                                .limitedBleed())
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 1))))
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), isActingMinion(), isHuntAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), isActingMinion(), isEquip)));
    }

    /**
     * Builds {@code Inspire Greatness} ({@code 100992}): cost 1, non-acting ready vampire;
     * {@code [pot][pre]} acting ally or younger vampire gets +1 strength this action;
     * {@code [POT][PRE]} +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inspireGreatness(String id) {
        String str1Id = id + ":str1";
        String str2Id = id + ":str2";
        BiPredicate<Game, View> actingIsAllyOrYounger = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                                && actor.integerValue(Attributes.CAPACITY, 0).value()
                                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Inspire Greatness")
                .type(ACTION_MODIFIER_TYPE)
                .disciplines("pot pre")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(str1Id)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .delta(Attributes.STRENGTH, 1, "+1 strength from Inspire Greatness"))
                .combatEffect(CombatEffectDefinition.builder(str2Id)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .delta(Attributes.STRENGTH, 2, "+2 strength from Inspire Greatness"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, str1Id)))
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), not(isActingMinion()), actingIsAllyOrYounger)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, str2Id)))
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), not(isActingMinion()), actingIsAllyOrYounger)));
    }

    /**
     * Builds {@code Mirror Image} ({@code 101222}): cost 1; {@code [chi]} AM +1 stealth;
     * {@code [CHI]} Combat S:CE continuing non-bleed action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mirrorImage(String id) {
        return CardBuilder.create(id)
                .name("Mirror Image")
                .type("Action Modifier / Combat")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mirror Image"))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (combat.isActingMinion(striker.id())) {
                                                game.view().currentAction()
                                                        .filter(a -> a.definition().actionKind() != ActionKind.BLEED)
                                                        .ifPresent(a -> combat.setContinueActionAfterCombat(true));
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Notorious Brutality} ({@code 101304}): Sabbat cap > 7, cost 1, as action
     * announced; non-infernal vampires with capacity less than 6 cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder notoriousBrutality(String id) {
        return CardBuilder.create(id)
                .name("Notorious Brutality")
                .type(ACTION_MODIFIER_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker)
                                        && blocker.integerValue(Attributes.CAPACITY, 0).value() < 6
                                        && !blocker.optionalCard()
                                                .map(c -> Boolean.parseBoolean(c.get(Card.INFERNAL)))
                                                .orElse(false)))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(8)))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())));
    }

    /**
     * Builds {@code Occlusion} ({@code 101313}): {@code [chi]} Combat Strike: dodge;
     * {@code [CHI]} AM +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder occlusion(String id) {
        return CardBuilder.create(id)
                .name("Occlusion")
                .type("Action Modifier / Combat")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":dodge")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
                                        .build()))
                        .assignable(vampireWith("chi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Occlusion"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Power of One} ({@code 101429}): Anarch, cost 1; {@code [obt]} when blocked
     * before combat, blocking minion burns 2 blood/life; {@code [pot]} +1 unlimited bleed;
     * {@code [pre]} +1 bleed (limited) or +1 stealth & +1 bleed (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerOfOne(String id) {
        return CardBuilder.create(id)
                .name("Power of One")
                .type(ACTION_MODIFIER_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("obt pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.blockingMinion()
                                        .ifPresent(b -> burnMinionBloodOrLife(game, b, 2))))
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Power of One"))
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Power of One")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(),
                                notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Power of One")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Power of One")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(),
                                canGainStealth(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Propaganda of the Deed} ({@code 101496}): Anarch, after successful directed
     * action; put in play; burn during polling step of a political action for +2 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder propagandaOfTheDeed(String id) {
        return CardBuilder.create(id)
                .name("Propaganda of the Deed")
                .type(ACTION_MODIFIER_TYPE)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        })))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), isActingMinion(), isDirectedAction(), isActionSucceeded())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Propaganda of the Deed: Burn for +2 Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .usable(providerControlledBySubject())
                        .evaluate((game, av) -> {
                            game.view().currentReferendum()
                                    .ifPresent(ref -> av.subjectId()
                                            .ifPresent(pid -> ref.addPlayerBonusVotes(pid, 2)));
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

    /**
     * Builds {@code Serenading the Kami} ({@code 101725}): cost 1, as action announced;
     * {@code [tha]} acting vampire gets +1 strength this action; {@code [THA]} +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder serenadingTheKami(String id) {
        String str1Id = id + ":str1";
        String str2Id = id + ":str2";
        return CardBuilder.create(id)
                .name("Serenading the Kami")
                .type(ACTION_MODIFIER_TYPE)
                .disciplines("tha")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(str1Id)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .delta(Attributes.STRENGTH, 1, "+1 strength from Serenading the Kami"))
                .combatEffect(CombatEffectDefinition.builder(str2Id)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .delta(Attributes.STRENGTH, 2, "+2 strength from Serenading the Kami"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, str1Id)))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, str2Id)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())));
    }

    /**
     * Builds {@code Spoils of War} ({@code 101854}): Brujah antitribu, after successful directed
     * action -> acting vampire gains 1 blood and you gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spoilsOfWar(String id) {
        return CardBuilder.create(id)
                .name("Spoils of War")
                .type(ACTION_MODIFIER_TYPE)
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 1));
                                    StandardGameActions.gainActingPlayerPool(action, 1);
                                }))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(isReady(), isActingMinion(), isDirectedAction(), isActionSucceeded())));
    }

    /**
     * Builds {@code Stealth Ritus} ({@code 101867}): Sabbat, cost 1, as action announced; choose
     * another ready Sabbat vampire you control who burns 1 blood -> +1 stealth (even if not needed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stealthRitus(String id) {
        return CardBuilder.create(id)
                .name("Stealth Ritus")
                .type(ACTION_MODIFIER_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Stealth Ritus")
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(helper -> StandardGameActions.payBlood(helper, 1))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> !s.id().equals(v.id())
                                                && s.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                (game, s) -> game.views().anyMatch(v -> !s.id().equals(v.id())
                                        && s.controllerId().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfSect(Sect.SABBAT).test(game, v)
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1))));
    }

    /**
     * Builds {@code Swiftness of the Stag} ({@code 101916}): {@code [cel]} Combat press;
     * {@code [spi]} Combat maneuver or press; {@code [SPI]} AM +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swiftnessOfTheStag(String id) {
        return CardBuilder.create(id)
                .name("Swiftness of the Stag")
                .type("Action Modifier / Combat")
                .disciplines("spi cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":spi_man")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("spi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":spi_press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("spi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Swiftness of the Stag"))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Under My Skin} ({@code 102062}): cost 1; {@code [obf]} +1 stealth;
     * {@code [thn]} +1 stealth and attach (burn on a later action for +1 stealth);
     * {@code [THN]} +2 stealth and attach.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder underMySkin(String id) {
        return CardBuilder.create(id)
                .name("Under My Skin")
                .type(ACTION_MODIFIER_TYPE)
                .disciplines("thn obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Under My Skin"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(underMySkinAttach(1))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(underMySkinAttach(2))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_stealth")
                        .name("Under My Skin: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Under My Skin"))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && providerAttachedToSubject().test(game, provider, subject)
                                && game.view().currentAction()
                                        .map(a -> !a.id().equals(provider.optionalId(Attributes.COST_TARGET_ACTION).orElse(null)))
                                        .orElse(false))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Wanderer's Counsel} ({@code 102143}): Akunanse; referendum (usable locked):
     * +1 vote; or when hunting successfully: +1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wanderersCounsel(String id) {
        return CardBuilder.create(id)
                .name("Wanderer's Counsel")
                .type("Action Modifier / Reaction")
                .clan("Akunanse")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 1))))
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(allOf(isReady(), isActingMinion(), isHuntAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subjectId().ifPresent(subId ->
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)))))
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(allOf(isReady(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING))));
    }

    // =========================================================================
    // Group 2: 22 Reactions (StandardCardsReactions.java)
    // =========================================================================

    /**
     * Builds {@code Army of Apparitions} ({@code 100092}): usable locked; {@code [chi]} polling
     * step +3 votes; {@code [CHI]} when ally or younger vampire performs action directed at a
     * minion you control, burn 2 blood to make action fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder armyOfApparitions(String id) {
        BiPredicate<Game, View> directedAtControlledMinionByAllyOrYounger = (game, s) -> game.view().currentAction()
                .filter(ActionView::isDirected)
                .filter(a -> a.actingMinion().map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                                && actor.integerValue(Attributes.CAPACITY, 0).value()
                                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                        .orElse(false))
                .flatMap(ActionView::targetMinion)
                .map(t -> s.controllerId().equals(t.controllerId()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Army of Apparitions")
                .type(REACTION_TYPE)
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subjectId().ifPresent(subId ->
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addMinionBonusVotes(subId, 3)))))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2));
                                    action.failAction();
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), directedAtControlledMinionByAllyOrYounger)));
    }

    /**
     * Builds {@code Babble} ({@code 100122}): {@code [dem]} give another ready minion +1 intercept;
     * {@code [DEM]} not usable by blocking minion: lock this vampire to unlock another ready minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder babble(String id) {
        return CardBuilder.create(id)
                .name("Babble")
                .type(REACTION_TYPE)
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Babble"))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReadyToReact(), hasBlockingMinion(), not(isBlockingMinion()))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    eff.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(target -> target.set(Attributes.LOCKED, false));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> !s.id().equals(v.id())
                                                && isMinion().test(av.game(), v)
                                                && isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReadyToReact(), not(isBlockingMinion()), hasActiveAction(),
                                (game, s) -> game.views().anyMatch(v -> !s.id().equals(v.id())
                                        && isMinion().test(game, v)
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)))));
    }

    /**
     * Builds {@code Black Sunrise} ({@code 100171}): locked vampire only; {@code [qui]} directed
     * at you/your card: unlock and attempt to block; {@code [QUI]} unlock and attempt to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackSunrise(String id) {
        return CardBuilder.create(id)
                .name("Black Sunrise")
                .type(REACTION_TYPE)
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(unlockAndAttemptBlockEffect())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isDirectedAtController(), StandardGameActions::canMinionAttemptUnlockBlock)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(unlockAndAttemptBlockEffect())
                        .assignable(vampireWithSuperior("qui"))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock));
    }

    /**
     * Builds {@code Burnt Offerings} ({@code 100272}): cost 1; {@code [aus]} +1 intercept;
     * {@code [AUS]} if predator's minion successfully bleeds you, predator burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder burntOfferings(String id) {
        BiPredicate<Game, View> predatorBledController = (game, s) -> game.view().currentAction()
                .filter(a -> isBleedAction().test(game, s) && isDirectedAtController().test(game, s))
                .map(a -> game.view().player(s.controllerId()).predator().id().equals(a.actingPlayerId()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Burnt Offerings")
                .type(REACTION_TYPE)
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Burnt Offerings"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> StandardGameActions.payPool(
                                        game, game.view().player(action.actingPlayerId()), 1)))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyToReactWithBlood(1), isActionSucceeded(), predatorBledController)));
    }

    /**
     * Builds {@code Camaraderie} ({@code 100283}): {@code [san]} reduce bleed against you by 1;
     * {@code [SAN]} if you control another ready unlocked Blood Brother of same circle, reduce
     * bleed against you by 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder camaraderie(String id) {
        BiPredicate<Game, View> hasOtherUnlockedSameCircleBB = (game, s) -> game.views().anyMatch(v ->
                !s.id().equals(v.id())
                        && s.controllerId().equals(v.controllerId())
                        && isReady().test(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && hasClan("Blood Brother").test(game, v)
                        && s.optionalCard().map(c -> c.get(Card.GROUP)).equals(
                                v.optionalCard().map(c -> c.get(Card.GROUP))));
        return CardBuilder.create(id)
                .name("Camaraderie")
                .type(REACTION_TYPE)
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Camaraderie"))
                        .assignable(vampireWith("san"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Camaraderie"))
                        .assignable(vampireWithSuperior("san"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(),
                                hasOtherUnlockedSameCircleBB)));
    }

    /**
     * Builds {@code Detect Authority} ({@code 100532}): Anarch; {@code [ani]} directed at your
     * minion or location: action fails unless acting minion burns 2 blood; {@code [ser]} +1
     * intercept; {@code [tha]} reduce bleed against you by 2.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder detectAuthority(String id) {
        BiPredicate<Game, View> directedAtOwnMinionOrLoc = (game, s) -> game.view().currentAction()
                .filter(ActionView::isDirected)
                .map(a -> a.targetMinion().map(m -> s.controllerId().equals(m.controllerId())).orElse(false)
                        || a.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .map(c -> s.controllerId().equals(c.controllerId())
                                        && c.optionalCard().map(card -> Boolean.parseBoolean(card.get(Card.LOCATION)))
                                                .orElse(false))
                                .orElse(false))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Detect Authority")
                .type(REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("ani ser tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor -> {
                                    if (isVampire().test(game, actor)
                                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                        StandardGameActions.payBlood(actor, 2);
                                    } else {
                                        action.failAction();
                                    }
                                })))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), directedAtOwnMinionOrLoc)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Detect Authority"))
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Detect Authority"))
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Draba} ({@code 100578}): cost 1; {@code [chi]} +1 stealth D action attaching
     * to a ready minion (controller may burn to reduce attached minion's stealth to 0);
     * {@code [CHI]} Reaction reduce acting minion's stealth to 0.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder draba(String id) {
        return CardBuilder.create(id)
                .name("Draba")
                .type("Action / Reaction")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                        action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            target.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isMinion().test(av.game(), v) && isReady().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":zero_stealth")
                        .name("Draba: Burn to Reduce Attached Minion Stealth to 0")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action)))
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && providerControlledBySubject().test(game, provider, subject)
                                && game.view().currentAction()
                                        .map(a -> Optional.of(a.actingMinionId())
                                                .equals(provider.optionalId(Attributes.ATTACHED_TO)))
                                        .orElse(false))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveAction())));
    }

    /**
     * Builds {@code Eluding the Arms of Morpheus} ({@code 100628}): cost 1, locked vampire only;
     * unlock and attempt to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eludingTheArmsOfMorpheus(String id) {
        return CardBuilder.create(id)
                .name("Eluding the Arms of Morpheus")
                .type(REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(unlockAndAttemptBlockEffect())
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock)));
    }

    /**
     * Builds {@code Eyes of the Beast} ({@code 100683}): {@code [pro]} +1 intercept and attach to
     * self (-1 stealth, burn during discard phase); {@code [PRO]} as above with 1 optional maneuver
     * round 1 if this vampire blocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyesOfTheBeast(String id) {
        String manId = id + ":maneuver";
        return CardBuilder.create(id)
                .name("Eyes of the Beast")
                .type(REACTION_TYPE)
                .disciplines("pro")
                .attributeEffect(Attributes.STEALTH, -1)
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":discard_burn")
                        .name("Eyes of the Beast: Burn in Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Beast")
                                .onAttach((game, action, eff) -> attachReactionCardToSubject(game, eff)))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Beast")
                                .onAttach((game, action, eff) -> attachReactionCardToSubject(game, eff))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, manId)))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Friend of Mine} ({@code 100792}): Anarch, cost 1; {@code [for]} reduce bleed
     * against you by 2; {@code [nec]} +1 intercept; {@code [obt]} after a vampire successfully
     * bleeds you, acting vampire burns 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder friendOfMine(String id) {
        BiPredicate<Game, View> vampBledYou = (game, s) -> isBleedAction().test(game, s)
                && isDirectedAtController().test(game, s)
                && game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .map(actor -> isVampire().test(game, actor))
                        .orElse(false);
        return CardBuilder.create(id)
                .name("Friend of Mine")
                .type(REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("for nec obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Friend of Mine"))
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Friend of Mine"))
                        .assignable(allOf(vampireWith("nec"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> burnUpToBlood(actor, 2))))
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyToReactWithBlood(1), isActionSucceeded(), vampBledYou)));
    }

    /**
     * Builds {@code Funeral Wake} ({@code 100797}): cost 1, usable locked; {@code [nec]} unlock a
     * mummy, wraith, or zombie ally you control; {@code [NEC]} unlock up to 2.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder funeralWake(String id) {
        return CardBuilder.create(id)
                .name("Funeral Wake")
                .type(REACTION_TYPE)
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(a -> a.set(Attributes.LOCKED, false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> undeadAllies(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), canPayBlood(1), hasActiveAction(),
                                (game, s) -> !undeadAllies(game, s.controllerId()).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    String raw = eff.optionalString(Attributes.TARGET_MINION).orElse("");
                                    for (String part : raw.split(",")) {
                                        if (part.isBlank()) {
                                            continue;
                                        }
                                        UUID targetId = UUID.fromString(part.trim());
                                        if (game.hasView(targetId)) {
                                            game.getView(targetId).set(Attributes.LOCKED, false);
                                        }
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .selections(1, 2)
                                .candidates(av -> av.subject().map(s -> undeadAllies(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReady(), canPayBlood(1), hasActiveAction(),
                                (game, s) -> !undeadAllies(game, s.controllerId()).isEmpty())));
    }

    /**
     * Builds {@code Ignis Fatuus} ({@code 100948}): cost 1; {@code [chi]} acting minion gets -1
     * stealth this action; {@code [CHI]} reduce a bleed against any Methuselah by 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ignisFatuus(String id) {
        return CardBuilder.create(id)
                .name("Ignis Fatuus")
                .type(REACTION_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Ignis Fatuus"))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ignis Fatuus"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction())));
    }

    /**
     * Builds {@code Lost in Translation} ({@code 101126}): cost 2, max 1/action; when ally or
     * younger vampire is bleeding you after blocks declined: lock reacting vampire and bounce bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lostInTranslation(String id) {
        BiPredicate<Game, View> actingAllyOrYounger = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                                && actor.integerValue(Attributes.CAPACITY, 0).value()
                                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Lost in Translation")
                .type(REACTION_TYPE)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(isVampire())
                        .usable(allOf(
                                readyToReactWithBlood(2),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget(),
                                actingAllyOrYounger,
                                notPlayedThisAction(id)))
                        .argument(StandardGameActions.bleedRedirectTargetArgument()));
    }

    /**
     * Builds {@code Minor Irritation} ({@code 101221}): usable when successfully blocking an ally
     * or younger vampire -> does not lock for successfully blocking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder minorIrritation(String id) {
        BiPredicate<Game, View> actingAllyOrYounger = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                                && actor.integerValue(Attributes.CAPACITY, 0).value()
                                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Minor Irritation")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), actingAllyOrYounger)));
    }

    /**
     * Builds {@code Political Backlash} ({@code 101413}): usable when a referendum fails ->
     * controller of the acting vampire burns 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalBacklash(String id) {
        BiPredicate<Game, View> referendumFailed = (game, s) -> game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POST_REFERENDUM)
                .flatMap(ReferendumView::outcome)
                .map(o -> o == ReferendumOutcome.FAILED)
                .orElse(false);
        return CardBuilder.create(id)
                .name("Political Backlash")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> StandardGameActions.payPool(
                                        game, game.view().player(action.actingPlayerId()), 2)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyToReact(), referendumFailed)));
    }

    /**
     * Builds {@code Read the Winds} ({@code 101559}): cost 1; {@code [ani][aus]} +1 intercept and
     * does not lock for block; {@code [ANI][AUS]} locked vampire unlocks and attempts to block
     * with +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder readTheWinds(String id) {
        return CardBuilder.create(id)
                .name("Read the Winds")
                .type(REACTION_TYPE)
                .disciplines("ani aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Read the Winds")
                                .onBlocked((game, action, eff) -> {
                                    if (eff.subjectId().equals(action.blockingMinionId())) {
                                        eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                    }
                                }))
                        .delayReplacementAfterAction()
                        .assignable(vampireWithAll("ani", "aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Read the Winds")
                                .evenIfNotNeeded()
                                .requiresBlock()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .delayReplacementAfterAction()
                        .assignable(vampireWithAllSuperior("ani", "aus"))
                        .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock)));
    }

    /**
     * Builds {@code Speak with Spirits} ({@code 101840}): {@code [ani]} +1 intercept during bleed;
     * {@code [spi]} +1 intercept; {@code [SPI]} locked vampire unlocks and attempts to block (and
     * optional 1-blood mode for +1 intercept).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder speakWithSpirits(String id) {
        return CardBuilder.create(id)
                .name("Speak with Spirits")
                .type(REACTION_TYPE)
                .disciplines("spi ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Speak with Spirits"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Speak with Spirits"))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(unlockAndAttemptBlockEffect())
                        .assignable(vampireWithSuperior("spi"))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Speak with Spirits")
                                .evenIfNotNeeded()
                                .requiresBlock()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    s.set(Attributes.LOCKED, false);
                                })))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(
                                canPayBlood(1),
                                StandardGameActions::canMinionAttemptUnlockBlock,
                                (game, subject) -> subject != null && game.view().currentAction()
                                        .map(a -> a.stealth() > subject.integerValue(Attributes.INTERCEPT, 0).value())
                                        .orElse(false))));
    }

    /**
     * Builds {@code Their Master's Voice} ({@code 101967}): Tremere / Tremere antitribu, usable
     * locked; unlock a gargoyle creature ally or ready slave Gargoyle you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theirMastersVoice(String id) {
        return CardBuilder.create(id)
                .name("Their Master's Voice")
                .type(REACTION_TYPE)
                .clan("Tremere / Tremere antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(g -> g.set(Attributes.LOCKED, false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> gargoyleUnlockTargets(av.game(), s.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), hasAnyClan("Tremere", "Tremere antitribu")))
                        .usable(allOf(isReady(), hasActiveAction(),
                                (game, s) -> !gargoyleUnlockTargets(game, s.controllerId()).isEmpty())));
    }

    /**
     * Builds {@code Touch of Pain} ({@code 101999}): cost 1, max 1/action; after bleed against you
     * succeeds or referendum passes: {@code [pot]} inflict 1 damage on acting minion; {@code [POT]}
     * inflict 2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder touchOfPain(String id) {
        BiPredicate<Game, View> bleedSucceededOrRefPassed = (game, s) ->
                (isActionSucceeded().test(game, s) && isBleedAction().test(game, s)
                        && isDirectedAtController().test(game, s))
                        || game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POST_REFERENDUM)
                                .flatMap(ReferendumView::outcome)
                                .map(o -> o == ReferendumOutcome.PASSED)
                                .orElse(false);
        return CardBuilder.create(id)
                .name("Touch of Pain")
                .type(REACTION_TYPE)
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> inflictOutsideCombatDamage(game, actor, 1))))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(readyToReactWithBlood(1), bleedSucceededOrRefPassed, notPlayedThisAction(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> inflictOutsideCombatDamage(game, actor, 2))))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(readyToReactWithBlood(1), bleedSucceededOrRefPassed, notPlayedThisAction(id))));
    }

    /**
     * Builds {@code Veil of Silence} ({@code 102096}): cost 1, usable when successfully blocking;
     * {@code [qui]} first strike with hand and melee weapon strikes round 1; {@code [QUI]} as above
     * and acting minion cannot dodge round 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder veilOfSilence(String id) {
        String infCombatId = id + ":inf_combat";
        String supCombatId = id + ":sup_combat";
        return CardBuilder.create(id)
                .name("Veil of Silence")
                .type(REACTION_TYPE)
                .disciplines("qui")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(infCombatId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.HAND_AND_MELEE))
                .combatEffect(CombatEffectDefinition.builder(supCombatId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.HAND_AND_MELEE)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (eff.subjectId().map(striker.id()::equals).orElse(true)) {
                                return Optional.empty();
                            }
                            return candidate.kind() == StrikeKind.DODGE
                                    ? Optional.of("Veil of Silence forbids Strike: dodge in round 1")
                                    : Optional.empty();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, infCombatId)))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, supCombatId)))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())));
    }

    /**
     * Builds {@code Voices of the Castle} ({@code 102130}): {@code [tha]} burn 1 blood for +1
     * intercept; {@code [vis]} +1 intercept; {@code [VIS]} reduce bleed against you by 2.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder voicesOfTheCastle(String id) {
        return CardBuilder.create(id)
                .name("Voices of the Castle")
                .type(REACTION_TYPE)
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Voices of the Castle")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Voices of the Castle"))
                        .assignable(vampireWith("vis"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Voices of the Castle"))
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Wrong and Crosswise} ({@code 102197}): cost 1; {@code [dem]} reduce bleed
     * against you by 2; {@code [DEM]} polling step: +4 votes against the referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wrongAndCrosswise(String id) {
        return CardBuilder.create(id)
                .name("Wrong and Crosswise")
                .type(REACTION_TYPE)
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Wrong and Crosswise"))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES_AGAINST, 4, "+4 votes against from Wrong and Crosswise"))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING))));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static ActionEffectDefinition.Builder unlockAndAttemptBlockEffect() {
        return ActionEffectDefinition.reaction()
                .requiresBlock()
                .onAttach((game, action, eff) -> eff.subject()
                        .ifPresent(s -> s.set(Attributes.LOCKED, false)));
    }

    private static ActionEffectDefinition.Builder underMySkinAttach(int stealthBonus) {
        return ActionEffectDefinition.modifier()
                .delta(Attributes.STEALTH, stealthBonus, "+" + stealthBonus + " stealth from Under My Skin")
                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> action.actingMinion().ifPresent(actor -> {
                            card.set(Attributes.COST_TARGET_ACTION, action.id());
                            card.moveTo(Region.IN_PLAY);
                            actor.attachView(card);
                            card.syncProvidedGameActions();
                            game.reconcile();
                        })));
    }

    private static void attachReactionCardToSubject(Game game, View eff) {
        eff.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(card -> eff.optionalId(Attributes.SUBJECT)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(subject -> {
                            card.moveTo(Region.IN_PLAY);
                            subject.attachView(card);
                            game.reconcile();
                        }));
    }

    private static void reduceActionStealthToZero(ActionView action) {
        int current = action.stealth();
        if (current > 0) {
            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) - current);
        }
    }

    private static void burnUpToBlood(View vampire, int amount) {
        int cur = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (cur > 0) {
            vampire.set(Attributes.BLOOD, Math.max(0, cur - amount));
        }
    }

    private static void burnMinionBloodOrLife(Game game, View minion, int amount) {
        if (isVampire().test(game, minion)) {
            burnUpToBlood(minion, amount);
        } else if (isAlly().test(game, minion)) {
            int rem = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - amount);
            minion.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                game.queue().push(Events.changeMinionRegion(minion.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        }
    }

    private static void inflictOutsideCombatDamage(Game game, View target, int amount) {
        if (isVampire().test(game, target)) {
            int cur = target.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= amount) {
                target.set(Attributes.BLOOD, cur - amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        } else if (isAlly().test(game, target)) {
            int rem = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                game.queue().push(Events.changeMinionRegion(target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        }
    }

    private static List<UUID> undeadAllies(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> controllerId.equals(v.controllerId())
                        && isAlly().test(game, v)
                        && isReady().test(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> v.optionalCard()
                        .map(c -> c.get(Card.SUBTYPE))
                        .map(sub -> sub != null && (sub.toLowerCase().contains("mummy")
                                || sub.toLowerCase().contains("wraith")
                                || sub.toLowerCase().contains("zombie")))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> gargoyleUnlockTargets(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> controllerId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> (isAlly().test(game, v) && v.optionalCard()
                        .map(c -> c.get(Card.SUBTYPE))
                        .map(s -> s != null && s.toLowerCase().contains("gargoyle"))
                        .orElse(false))
                        || (isVampire().test(game, v) && hasClan("Gargoyle").test(game, v)
                                && v.optionalCard().map(c -> c.get(Card.SLAVE_CLAN) != null).orElse(false)))
                .map(View::id)
                .toList();
    }

    private static BiPredicate<Game, View> isHuntAction() {
        return (game, s) -> game.view().currentAction()
                .map(a -> a.definition().actionKind() == ActionKind.HUNT)
                .orElse(false);
    }

    private static BiPredicate<Game, View> isActionSucceeded() {
        return (game, s) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .map(o -> o == ActionOutcome.SUCCESSFUL)
                .orElse(false);
    }

    private static BiPredicate<Game, View> notPlayedThisAction(String cardId) {
        return (game, s) -> game.view().currentAction()
                .map(a -> a.attachedEffects().stream()
                        .noneMatch(e -> cardId.equals(e.optionalCardId().orElse(null))))
                .orElse(false);
    }
}
