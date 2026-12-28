package net.vekn.vtes.cards.library.modifier;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.ActionModifierReactionHelpers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Modifier library card registrations (101 cards, alphabetical).
 */
public final class ModifierCardsAtoG {

    private ModifierCardsAtoG() {
    }

    /**
     * Registers part 1 of ModifierCardsAtoG (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102308")
                .name("Absolute Tyranny")
                .type("Action Modifier / Reaction")
                .path("Power and the Inner Voice")
                .disciplines("pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Absolute Tyranny"))
                        .assignable(allOf(vampireWithAll("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 3, "+3 votes from Absolute Tyranny"))
                        .assignable(allOf(vampireWithAll("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addNonPathVotePenalty("Power and the Inner Voice", 1))))
                        .assignable(allOf(vampireWithAllSuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addNonPathVotePenalty("Power and the Inner Voice", 1))))
                        .assignable(allOf(vampireWithAllSuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum()))));

        add(cards, CardBuilder.create("100016")
                .name("Acheron Vortex")
                .type("Action Modifier")
                .clan("Harbinger of Skulls")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Acheron Vortex",
                                        (g, act, eff) -> act.blockingMinion()
                                                .map(b -> !hasAnyDiscipline("nec", "obt").test(g, b))
                                                .orElse(false)))
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(isReady())));

        add(cards, adhocracy("100022"));

        add(cards, CardBuilder.create("100031")
                .name("Aire of Elation")
                .type("Action Modifier")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Aire of Elation")
                                .conditionalDelta(
                                        Attributes.BLEED_AMOUNT,
                                        1,
                                        "+1 bleed (Toreador) from Aire of Elation",
                                        (g, act, eff) -> hasClan(Clan.TOREADOR).test(g, act.actingMinion())))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Aire of Elation")
                                .conditionalDelta(
                                        Attributes.BLEED_AMOUNT,
                                        1,
                                        "+1 bleed (Toreador) from Aire of Elation",
                                        (g, act, eff) -> hasClan(Clan.TOREADOR).test(g, act.actingMinion())))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))));

        add(cards, ModifierCardHelpers.kholo("100034", "Akunanse Kholo", "Akunanse"));

        add(cards, CardBuilder.create("100036")
                .name("Alacrity")
                .type("Action Modifier")
                .disciplines("cel")
                .bloodCost(2)
                .combatEffect(CombatEffectDefinition.builder("100036:maneuver")
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Alacrity"))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), canPayBlood(2), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Alacrity")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "100036:maneuver")))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102274")
                .name("Amici Noctis")
                .type("Action Modifier")
                .clan("Lasombra")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> StandardGameActions.resolveAmiciNoctis(game, ref, effect))))
                        .argument(StandardGameActions.amiciNoctisAllocationArgument(Attributes.ALLOCATIONS))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POST_REFERENDUM),
                                referendumPassed()))));

        add(cards, ancestorsInsight("100062"));

        add(cards, animalMagnetism("100069"));

        add(cards, CardBuilder.create("100078")
                .name("Approximation of Loyalty")
                .type("Action Modifier")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(allOf(vampireWith("pre"), hasMinCapacity(7)))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire with capacity 6 or less or an ally")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && (isAlly().test(av.game(), v)
                                                || (isVampire().test(av.game(), v)
                                                && v.integerValue(Attributes.CAPACITY, 0).value() <= 6)))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .cancelWindow()
                        .modifier()
                        .assignable(allOf(vampireWithSuperior("pre"), hasMinCapacity(7)))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActiveAction(),
                                isActingMinion(),
                                (game, subject) -> ModifierCardHelpers.isReactionPlayedByCap6OrAlly(game)))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            game.view().currentAction().ifPresent(ActionView::forbidFurtherActionModifiers);
                        })));

        add(cards, CardBuilder.create("100097")
                .name("The Art of Memory")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> {
                                            card.moveTo(Region.REMOVED);
                                            action.actingPlayer().reconcile();
                                        }))
                                .onResolution((game, action, effect) -> {
                                    if (action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL) {
                                        ActionModifierReactionHelpers.openArtOfMemoryRetrieveIfApplicable(game, action);
                                    }
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReady(), asActionIsAnnounced()))));

        add(cards, asTheCrow("100102"));

        add(cards, auraAbsorption("100111"));

        add(cards, CardBuilder.create("100112")
                .name("Aura of Invincibility")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                                        return;
                                    }
                                    UUID sourceId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
                                    View actor = ref.callingMinionId()
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (sourceId == null || actor == null || !game.hasView(sourceId)) {
                                        return;
                                    }
                                    View card = game.getView(sourceId);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                        return;
                                    }
                                    boolean alreadyHas = actor.attachedViews().stream()
                                            .anyMatch(att -> att.isInPlay()
                                                    && "100112".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                                    if (alreadyHas) {
                                        return;
                                    }
                                    card.set(Attributes.CONTROLLER, actor.controllerId());
                                    card.set(Attributes.COUNTERS, 1);
                                    card.moveTo(Region.IN_PLAY);
                                    actor.attachView(card);
                                    game.view().player(actor.controllerId()).reconcile();
                                    game.reconcile();
                                }))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null && subject != null
                                        && subject.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                        && "100112".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                        && game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                                                || (ref.state() == ReferendumState.POLLING
                                                && ref.castVotes().isEmpty()
                                                && ref.castBallots().isEmpty()))
                                        .isPresent()))));

        add(cards, CardBuilder.create("100119")
                .name("Awe")
                .type("Action Modifier")
                .disciplines("pre")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.set(
                                        Attributes.VOTES,
                                        effect.optionalInteger(Attributes.AMOUNT, 0) + 1)))
                        .argument(StandardGameActions.aweBloodAmountArgument(Attributes.AMOUNT))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum()))
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.set(
                                        Attributes.VOTES,
                                        2 * effect.optionalInteger(Attributes.AMOUNT, 0) + 1)))
                        .argument(StandardGameActions.aweBloodAmountArgument(Attributes.AMOUNT))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum()))
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))));

        add(cards, backroomDeal("102370"));

        add(cards, CardBuilder.create("100144")
                .name("Bear-Baiting")
                .type("Action Modifier")
                .sect(Sect.ANARCH)
                .bloodCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (action == null || source == null || actingMinion == null || targetPlayer == null
                                || !source.isInPlay() || source.isContested()) {
                            return 0;
                        }
                        if (!source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return source.optionalId(Attributes.BEAR_BAITING_TARGET_PLAYER)
                                .filter(targetPlayer.id()::equals)
                                .map(ignored -> 2)
                                .orElse(0);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    View blocker = action.blockingMinion().orElse(null);
                                    if (actor == null || blocker == null) {
                                        return;
                                    }
                                    PlayerView actorCtrl = action.actingPlayer();
                                    PlayerView blockerCtrl = game.view().player(blocker.controllerId());
                                    if (actorCtrl == null || blockerCtrl == null
                                            || actorCtrl.crypt().isEmpty() || blockerCtrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    CardView myTop = actorCtrl.crypt().getFirst();
                                    CardView oppTop = blockerCtrl.crypt().getFirst();
                                    int myCap = myTop.integerValue(Attributes.CAPACITY, 0).value();
                                    int oppCap = oppTop.integerValue(Attributes.CAPACITY, 0).value();
                                    actorCtrl.shuffle(actorCtrl.crypt());
                                    blockerCtrl.shuffle(blockerCtrl.crypt());
                                    if (myCap < oppCap) {
                                        int curBlood = actor.optionalInteger(Attributes.BLOOD, 0);
                                        if (curBlood >= 1) {
                                            StandardGameActions.payBlood(actor, 1);
                                        } else {
                                            actor.set(Attributes.REGION, Region.TORPOR);
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                    } else {
                                        action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                        effect.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(card -> {
                                                    card.set(Attributes.CONTROLLER, actor.controllerId());
                                                    card.set(Attributes.BEAR_BAITING_TARGET_PLAYER, blocker.controllerId());
                                                    card.moveTo(Region.IN_PLAY);
                                                    actor.attachView(card);
                                                    actorCtrl.reconcile();
                                                    game.reconcile();
                                                });
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasBlockingMinion(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentAction()
                                        .flatMap(a -> a.blockingMinion().map(blocker -> {
                                            PlayerView actorCtrl = a.actingPlayer();
                                            PlayerView blockerCtrl = game.view().player(blocker.controllerId());
                                            return isVampire().test(game, blocker)
                                                    && !hasSect(Sect.ANARCH).test(game, blocker)
                                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                                    > subject.integerValue(Attributes.CAPACITY, 0).value()
                                                    && actorCtrl != null && !actorCtrl.crypt().isEmpty()
                                                    && blockerCtrl != null && !blockerCtrl.crypt().isEmpty();
                                        }))
                                        .orElse(false)))));

        add(cards, CardBuilder.create("100146")
                .name("Beast Meld")
                .type("Action Modifier")
                .disciplines("ani pro")
                .bloodCost(2)
                .combatEffect(CombatEffectDefinition.builder(StandardGameActions.BEAST_MELD_PREVENT_CARRYOVER)
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION,
                                        DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Beast Meld")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        StandardGameActions.BEAST_MELD_PREVENT_CARRYOVER)))
                        .assignable(vampireWithAll("ani", "pro"))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> isVampire().test(game, blocker)))
                        .assignable(vampireWithAllSuperior("ani", "pro"))
                        .usable(allOf(isReady(), canPayBlood(2), asActionIsAnnounced(), not(isBleedAction())))));

        add(cards, CardBuilder.create("100157")
                .name("Bewitching Oration")
                .type("Action Modifier")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Bewitching Oration"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 4, "+4 votes from Bewitching Oration"))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum()))));

        add(cards, bladeClot("100174"));

        add(cards, CardBuilder.create("100177")
                .name("Blanket of Night")
                .type("Action Modifier")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Blanket of Night"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, effect) -> {
                                    effect.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
                                    StandardGameActions.failCurrentBlockOnAttach().accept(game, action, effect);
                                })
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))));

        add(cards, bloodAwakening("100193"));

        add(cards, CardBuilder.create("100195")
                .name("Blood Brother Ambush")
                .type("Action Modifier")
                .clan("Brujah antitribu")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> {
                                    UUID sourceId = effect.optionalId(Attributes.SOURCE_CARD).orElse(null);
                                    ModifierCardHelpers.redirectBlockedCombatToTempAlly(
                                            game, action, sourceId, 3, 2, "pot", 3);
                                    action.set(Attributes.BLOOD_BROTHER_AMBUSH_ACTIVE, true);
                                    action.set(Attributes.ACTION_STEP, ActionState.RESOLVING);
                                    action.set(Attributes.IMPULSE_PLAYER, (UUID) null);
                                    game.queue().push(Events.resolveAction(action.id()));
                                }))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(anyOf(isReady(), isInTorpor()), canPayBlood(2), hasBlockingMinion()))));

        add(cards, CardBuilder.create("100236")
                .name("Bonding")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Bonding"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Bonding")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Bonding"))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, breathOfThanatos("100249"));

        add(cards, CardBuilder.create("100251")
                .name("Bribes")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.gainActingPlayerPool(action, 1))
                                .onReferendumTally(StandardGameActions::resolveBribesTally))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                (game, subject) -> game != null && game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                                                || (ref.state() == ReferendumState.POLLING
                                                && ref.castVotes().isEmpty()
                                                && ref.castBallots().isEmpty()))
                                        .isPresent()))));

        add(cards, burningTouch("100270"));

        add(cards, CardBuilder.create("100274")
                .name("Business Pressure")
                .type("Action Modifier")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> ActionModifierReactionHelpers
                                        .startBusinessPressureBidding(game, action, action.actingPlayerId(), false)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> ActionModifierReactionHelpers
                                        .startBusinessPressureBidding(game, action, action.actingPlayerId(), true)))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game)))));

        add(cards, CardBuilder.create("100279")
                .name("Call of the Hungry Dead")
                .type("Action Modifier")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Call of the Hungry Dead",
                                        StandardGameActions.currentBlockAttemptActive()))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    StandardGameActions.payBlood(action.actingMinion(), 1);
                                    StandardGameActions.failCurrentBlockOnAttach().accept(game, action, effect);
                                })
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(
                                isReady(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                (game, subject) -> subject != null
                                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1))));

        add(cards, CardBuilder.create("100323")
                .name("Change of Target")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> action.cancelByChangeOfTarget()))
                        .assignable(isMinion())
                        .usable(allOf(anyOf(isReady(), isInTorpor()), hasBlockingMinion()))));

        add(cards, CardBuilder.create("100324")
                .name("Changeling")
                .type("Action Modifier")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Changeling"))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Changeling"))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canGainStealth()))));

        add(cards, CardBuilder.create("100337")
                .name("Cheval de Bataille")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onReferendumTally((game, ref, eff) -> {
                                    Set<UUID> againstVampires = new LinkedHashSet<>();
                                    for (var entry : ref.castVotes()) {
                                        if ("MINION".equals(entry.kind()) && entry.side() == VoteSide.AGAINST) {
                                            againstVampires.add(entry.sourceId());
                                        }
                                    }
                                    for (var ballot : ref.castBallots()) {
                                        if (ballot.side() == VoteSide.AGAINST) {
                                            againstVampires.add(ballot.minionId());
                                        }
                                    }
                                    for (UUID vId : againstVampires) {
                                        if (game.hasView(vId)) {
                                            View v = game.getView(vId);
                                            if (isVampire().test(game, v)
                                                    && v.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(v, 1);
                                            }
                                        }
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inActiveNonAutoPassReferendum(game)))));

        add(cards, circumspectRevelation("100350"));

        add(cards, claimingTheBody("100352"));

        add(cards, CardBuilder.create("100354")
                .name("Clan Loyalty")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> {
                                    String clan = action.actingMinion().value(Attributes.CLAN).value();
                                    if (clan != null && !clan.isBlank()) {
                                        action.cancelBlockForClanLoyalty(clan);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasBlockingMinion(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentAction()
                                        .flatMap(a -> a.blockingMinion().map(blocker -> {
                                            Clan clan = evaluatedClan(subject).orElse(null);
                                            return clan != null
                                                    && isVampire().test(game, blocker)
                                                    && hasClan(clan).test(game, blocker);
                                        }))
                                        .orElse(false)))));
    }

    /**
     * Registers part 2 of ModifierCardsAtoG (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100362")
                .name("Cloak the Gathering")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Cloak the Gathering"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.STEALTH, 1,
                                        "+1 stealth from Cloak the Gathering (superior)"))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReady(),
                                canGrantStealth()))));

        add(cards, CardBuilder.create("100364")
                .name("Closed Session")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> {
                                            ref.restrictVoterSects(Sect.CAMARILLA);
                                            effect.subject().ifPresent(subj -> {
                                                if (!hasSect(Sect.CAMARILLA).test(game, subj)) {
                                                    ref.set(Attributes.CAMARILLA_ALIAS_VOTER, subj.id());
                                                }
                                            });
                                        })))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR, Title.PRINCE))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingBeforeVotes(game)))));

        add(cards, command("100380"));

        add(cards, CardBuilder.create("100381")
                .name("Command of the Beast")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Command of the Beast"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Command of the Beast"))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("100401")
                .name("Conditioning")
                .type("Action Modifier")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Conditioning"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 3, "+3 bleed from Conditioning"))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))));

        add(cards, CardBuilder.create("100405")
                .name("Confusion")
                .type("Action Modifier")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Confusion"))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Confusion")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Confusion"))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("100412")
                .name("Conscripted Statue")
                .type("Action Modifier")
                .disciplines("vis")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> action.blockingMinionId()
                                        .ifPresent(bId -> action.set(Attributes.CONSCRIPTED_STATUE_DAMAGE_TARGET, bId))))
                        .assignable(vampireWith("vis"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> ModifierCardHelpers.redirectBlockedCombatToTempAlly(
                                        game, action, effect.optionalId(Attributes.SOURCE_CARD).orElse(null),
                                        2, 2, null, 0)))
                        .assignable(vampireWithSuperior("vis"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), hasBlockingMinion()))));

        add(cards, CardBuilder.create("102288")
                .name("Consign to Oblivion")
                .type("Action Modifier")
                .disciplines("obl")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .costModifier(ctx -> ctx.actionType() == GameActionType.REACTION
                                        && (ctx.sourceCardView() == null || !ctx.sourceCardView().isInPlay())
                                        ? CostModifier.CostDelta.blood(1)
                                        : CostModifier.CostDelta.ZERO))
                        .assignable(vampireWith("obl"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .costModifier(ctx -> ctx.actionType() == GameActionType.REACTION
                                        && (ctx.sourceCardView() == null || !ctx.sourceCardView().isInPlay())
                                        ? CostModifier.CostDelta.blood(1)
                                        : CostModifier.CostDelta.ZERO)
                                .onAttach((game, action, effect) -> action.set(
                                        Attributes.DELAY_REACTION_REPLACEMENT, true)))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                asActionIsAnnounced()))));

        add(cards, councilOfSeraphim("100433"));

        add(cards, crimethInc("100446"));

        add(cards, CardBuilder.create("100450")
                .name("Crocodile's Tongue")
                .type("Action Modifier")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> action.failBlockAndLockOutController()))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(
                                isReady(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                (g, s) -> g != null && g.view().currentAction()
                                        .flatMap(a -> a.blockingMinion().map(b -> isAlly().test(g, b)
                                                || LibraryCardSupport.isYoungerVampire(g, b, a.actingMinion())))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> action.failBlockAndLockOutController()))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(
                                isReady(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                (g, s) -> g != null && g.view().currentAction()
                                        .flatMap(a -> a.blockingMinion().map(b -> isAlly().test(g, b)
                                                || LibraryCardSupport.isYoungerVampire(g, b, a.actingMinion())))
                                        .orElse(false)))));

        add(cards, CardBuilder.create("100478")
                .name("Cryptic Rider")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl != null) {
                                        ctrl.set(Attributes.AUTO_PASS_NEXT_REFERENDUM_THIS_TURN,
                                                ctrl.optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM_THIS_TURN, 0) + 1);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POST_REFERENDUM),
                                referendumPassed()))));

        add(cards, CardBuilder.create("100492")
                .name("Daring the Dawn")
                .type("Action Modifier")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((g, act, eff, cand) -> isVampire().test(g, cand))
                                .onResolution((g, act, eff) -> {
                                    View v = act.actingMinion();
                                    if (!act.optionalBoolean("canceledBeforeResolution", false) && v.isInPlay()) {
                                        StandardGameActions.applyNonCombatAggravatedDamage(g, v, 2);
                                    }
                                }))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                isReady(),
                                inActionState(
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((g, act, eff, cand) -> isVampire().test(g, cand))
                                .onResolution((g, act, eff) -> {
                                    View v = act.actingMinion();
                                    if (!act.optionalBoolean("canceledBeforeResolution", false) && v.isInPlay()) {
                                        StandardGameActions.applyNonCombatAggravatedDamage(g, v, 1);
                                    }
                                }))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                isReady(),
                                inActionState(
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT)))));

        add(cards, CardBuilder.create("100501")
                .name("Dawn Operation")
                .type("Action Modifier")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.applyDawnOperation(
                                        game, action, true)))
                        .assignable(vampireWith("for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.applyDawnOperation(
                                        game, action, false)))
                        .assignable(vampireWithSuperior("for"))
                        .usable(isReady())));

        add(cards, dayOperation("100502"));

        add(cards, deadlySecrets("102376"));

        add(cards, deedTheHeartsDesire("100513"));

        add(cards, CardBuilder.create("100524")
                .name("Deny")
                .type("Action Modifier / Combat")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100524:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("dem")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Deny"))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), canGainStealth()))));

        add(cards, devilChannelThroat("100540"));

        add(cards, CardBuilder.create("100544")
                .name("Din of the Damned")
                .type("Action Modifier")
                .clan("Harbinger of Skulls")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> action.set(Attributes.DIN_OF_THE_DAMNED_ACTIVE, true))
                                .costModifier(ctx -> {
                                    if (ctx.actionType() != GameActionType.REACTION || ctx.card() == null) {
                                        return CostModifier.CostDelta.ZERO;
                                    }
                                    boolean grantsIntercept = ctx.card().gameActionIds().stream()
                                            .anyMatch(gaId -> ctx.game().actionEffectDefinitions().findById(gaId)
                                                    .map(ActionEffectDefinition::modifiesStealthOrIntercept)
                                                    .orElse(false));
                                    return grantsIntercept
                                            ? CostModifier.CostDelta.blood(1)
                                            : CostModifier.CostDelta.ZERO;
                                }))
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(allOf(isReady(), asActionIsAnnounced(), not(isDirectedAction())))));

        add(cards, dirtyLittleSecrets("100547"));

        add(cards, CardBuilder.create("100550")
                .name("Disarming Presence")
                .type("Action Modifier")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.DISARMING_PRESENCE_MODE, "ALL"))))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null && game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                                                || (ref.state() == ReferendumState.POLLING
                                                && ref.castVotes().isEmpty()
                                                && ref.castBallots().isEmpty()))
                                        .isPresent())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> {
                                            ref.set(Attributes.DISARMING_PRESENCE_MODE, "OTHERS");
                                            ref.set(Attributes.DISARMING_PRESENCE_CONTROLLER, action.actingPlayerId());
                                        })))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null && game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                                                || (ref.state() == ReferendumState.POLLING
                                                && ref.castVotes().isEmpty()
                                                && ref.castBallots().isEmpty()))
                                        .isPresent()))));

        add(cards, divineImage("100565"));

        add(cards, domainOfEvernight("100571"));

        add(cards, CardBuilder.create("102316")
                .name("Dominant Personality")
                .type("Action Modifier")
                .path("Power and the Inner Voice")
                .disciplines("pot pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Dominant Personality",
                                        StandardGameActions.currentBlockAttemptActive()))
                        .assignable(allOf(vampireWithAny("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(allOf(vampireWithAnySuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(isReady(), asActionIsAnnounced()))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))));

        add(cards, draughtOfTheSoul("100584"));

        add(cards, CardBuilder.create("100595")
                .name("Dusk Work")
                .type("Action Modifier")
                .sect(Sect.LAIBON)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    List<View> unlockedAyes = ModifierCardHelpers.unlockedAyeOn(actor);
                                    if (unlockedAyes.size() >= 3) {
                                        for (int i = 0; i < 3; i++) {
                                            unlockedAyes.get(i).set(Attributes.LOCKED, true);
                                        }
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(
                                anyOf(isReady(), isInTorpor()),
                                (game, subject) -> ModifierCardHelpers.unlockedAyeOn(subject).size() >= 3))));

        add(cards, CardBuilder.create("100600")
                .name("Earth Control")
                .type("Action Modifier")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Earth Control"))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Earth Control"))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("100608")
                .name("Echo of Harmonies")
                .type("Action Modifier")
                .disciplines("mel pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> effect.subject()
                                                .ifPresent(s -> ref.addMinionBonusVotes(s.id(), 2)))))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> effect.subject()
                                                .ifPresent(s -> ref.addMinionBonusVotes(s.id(), 2)))))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> effect.subject()
                                                .ifPresent(s -> ref.addMinionBonusVotes(s.id(), 2)))))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View host = effect.subject().orElse(null);
                                    View polCard = action.sourceCard().orElse(null);
                                    Region polReg = polCard != null
                                            ? polCard.optionalEnum(Attributes.REGION, Region.class, null)
                                            : null;
                                    if (host == null || polCard == null
                                            || (polReg != Region.ASH_HEAP && polReg != Region.AS_IS_PLAYED)
                                            || !action.actingPlayerId().equals(polCard.optionalId(Attributes.OWNER).orElse(null))) {
                                        return;
                                    }
                                    polCard.moveTo(Region.REMOVED);
                                    polCard.set(Attributes.ECHO_OF_HARMONIES_HELD, true);
                                    polCard.set(Attributes.CONTROLLER, host.controllerId());
                                    host.attachView(polCard);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> a.actionKind() == ActionKind.POLITICAL)
                                        .flatMap(ActionView::sourceCard)
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Political Action".equals(card.get(Card.TYPE)))
                                                .orElse(false))
                                        .filter(c -> {
                                            Region r = c.optionalEnum(Attributes.REGION, Region.class, null);
                                            return r == Region.ASH_HEAP || r == Region.AS_IS_PLAYED;
                                        })
                                        .isPresent()))));

        add(cards, CardBuilder.create("100613")
                .name("Edge of the World")
                .type("Action Modifier")
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create("100613:acting")
                        .name("Edge of the World (Acting)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    action.set(Attributes.EDGE_OF_THE_WORLD_PLAYED, true);
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl != null) {
                                        ctrl.set(Attributes.POOL, ctrl.pool() + 4);
                                    }
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    int cur = actor.optionalInteger(Attributes.BLOOD, 0);
                                    if (cap > cur) {
                                        actor.set(Attributes.BLOOD, cap);
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> !a.optionalBoolean(Attributes.EDGE_OF_THE_WORLD_PLAYED, false))
                                        .filter(a -> a.hasPlayerGainedVp(a.actingPlayerId()))
                                        .isPresent())))
                .gameAction(GameActionDefinitionBuilder.create("100613:nonacting")
                        .name("Edge of the World (Non-Acting)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, effect) -> {
                                    action.set(Attributes.EDGE_OF_THE_WORLD_PLAYED, true);
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl != null) {
                                        ctrl.set(Attributes.POOL, ctrl.pool() + 4);
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> !a.optionalBoolean(Attributes.EDGE_OF_THE_WORLD_PLAYED, false))
                                        .filter(a -> a.hasPlayerGainedVp(a.actingPlayerId()))
                                        .isPresent()))));

        add(cards, CardBuilder.create("100617")
                .name("Elder Impersonation")
                .type("Action Modifier")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Elder Impersonation"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))));

        add(cards, theEldestAreKholo("100622"));

        add(cards, CardBuilder.create("100638")
                .name("Emissary")
                .type("Action Modifier")
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(anarch -> {
                                            anarch.set(Attributes.LOCKED, true);
                                            game.view().currentReferendum().ifPresent(ref -> {
                                                ref.addMinionBonusVotes(anarch.id(), 3);
                                                ref.set(Attributes.EMISSARY_ANARCH, anarch.id());
                                                ref.set(Attributes.EMISSARY_CANCELLED, false);
                                            });
                                        })))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentReferendum()
                                        .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                                                || (ref.state() == ReferendumState.POLLING
                                                && ref.castVotes().isEmpty()
                                                && ref.castBallots().isEmpty()))
                                        .isPresent()
                                        && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && !v.optionalBoolean(Attributes.LOCKED, false)
                                        && subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && hasSect(Sect.ANARCH).test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked Anarch you control to lock for +3 votes")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                                && av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && hasSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())));

        add(cards, empoweringThePuppetKing("100639"));

        add(cards, CardBuilder.create("102221")
                .name("Enchanting Gaze")
                .type("Action Modifier")
                .disciplines("pre pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Enchanting Gaze"))
                        .assignable(vampireWithAll("pre", "pro"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Enchanting Gaze")
                                .onAttach((game, action, effect) -> action.set(Attributes.ENCHANTING_GAZE_FAIL_USES,
                                        action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0) + 1)))
                        .assignable(vampireWithAllSuperior("pre", "pro"))
                        .usable(isReady())));
    }

    /**
     * Registers part 3 of ModifierCardsAtoG (31 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100645")
                .name("Enkil Cog")
                .type("Action Modifier")
                .unique()
                .attributeEffect(ModifierCardHelpers.deltaEffect(
                        Attributes.BLEED_AMOUNT, 1, "+1 bleed from Enkil Cog"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> {
                                            View actor = action.actingMinion();
                                            card.set(Attributes.CONTROLLER, actor.controllerId());
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(card);
                                            game.checkContest(card);
                                            if (card instanceof CardView cv) {
                                                cv.syncProvidedGameActions();
                                            }
                                            action.actingPlayer().reconcile();
                                            game.reconcile();
                                        })))
                        .assignable(allOf(isVampire(), hasMinCapacity(10)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                isBleedAction(),
                                ModifierCardHelpers.afterSuccessfulAction(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(a -> a.targetPlayerId()
                                                .map(tp -> ModifierCardHelpers.isPreyPlayer(game, a.actingPlayerId(), tp)))
                                        .orElse(false))))
                .providedGameAction(GameActionDefinitionBuilder.create("100645:act")
                        .name("Enkil Cog: Lock to Take an Action")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable(providerAttachedToSubject())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                not(hasActiveAction()),
                                not(hasActiveCombat()),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(cog -> cog.set(Attributes.LOCKED, true));
                            av.subject().ifPresent(host -> game.view().set(Attributes.ENKIL_COG_ACTION_MINION, host.id()));
                        })));

        add(cards, ensemble("100649"));

        add(cards, esteem("100664"));

        add(cards, excellentThirst("100670"));

        add(cards, CardBuilder.create("100682")
                .name("Eyes of Chaos")
                .type("Action Modifier")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Eyes of Chaos"))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Eyes of Chaos"))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, eyesOfTheSerpent("100686"));

        add(cards, CardBuilder.create("100687")
                .name("Faceless Night")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Faceless Night"))
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Faceless Night")
                                .onAttach((game, action, effect) -> {
                                    effect.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    effect.set("facelessNightBlockerStart", action.attemptedBlockerIds().size());
                                }))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReady())));

        add(cards, faeContortion("100689"));

        add(cards, CardBuilder.create("100697")
                .name("False Resonance")
                .type("Action Modifier")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .cancelWindow()
                        .modifier()
                        .assignable(vampireWith("chi"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActiveAction(),
                                isActingMinion(),
                                (game, subject) -> ModifierCardHelpers.isReactionRequiringAusOrDem(game)))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from False Resonance")
                                .onAttach((game, action, effect) -> action.set(
                                        Attributes.FALSE_RESONANCE_CANCEL_AVAILABLE, true)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("100707")
                .name("Fata Morgana")
                .type("Action Modifier")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Fata Morgana"))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Fata Morgana"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Fata Morgana")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Fata Morgana"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction(), canGainStealth()))));

        add(cards, CardBuilder.create("102321")
                .name("Fever Pitch")
                .type("Action Modifier")
                .path("Cathari")
                .disciplines("for pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Fever Pitch"))
                        .assignable(allOf(vampireWithAny("for", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Fever Pitch")
                                .onAttach((game, action, effect) -> effect.set(
                                        Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(allOf(vampireWithAnySuperior("for", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(StandardGameActions.FEVER_PITCH_FAIL_BLOCK)
                        .name("Fever Pitch: Burn to Fail Block")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                hasActiveAction(),
                                isActingMinion(),
                                hasImpulse(),
                                isBleedAction(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            game.view().currentAction().ifPresent(ActionView::failCurrentBlock);
                        })));

        add(cards, CardBuilder.create("100756")
                .name("Follow the Alpha")
                .type("Action Modifier")
                .clan("Gangrel antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireOfClan(Clan.GANGREL_ANTITRIBU))
                        .usable((game, subject) -> false)));

        add(cards, forceOfPersonality("100758"));

        add(cards, CardBuilder.create("102250")
                .name("Forced Confessional")
                .type("Action Modifier")
                .clan("Salubri")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Forced Confessional",
                                        StandardGameActions.currentBlockAttemptActive()))
                        .assignable(allOf(vampireWith("dom"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(allOf(vampireWithSuperior("dom"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion()))));

        add(cards, CardBuilder.create("100761")
                .name("Forced March")
                .type("Action Modifier")
                .disciplines("cel for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.markUsedThisTurn("100761");
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithAll("cel", "for"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && !subject.isUsedThisTurn("100761"),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Forced March")
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.markUsedThisTurn("100761");
                                })
                                .onSuccess((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null
                                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !actor.isContested()
                                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1
                                            && actor.optionalBoolean(Attributes.LOCKED, false)) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                StandardGameActions.FORCED_MARCH_UNLOCK_DECISION,
                                                action.actingPlayerId(),
                                                actor.id(),
                                                action.id());
                                    }
                                }))
                        .assignable(vampireWithAllSuperior("cel", "for"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && !subject.isUsedThisTurn("100761")))));

        add(cards, CardBuilder.create("100765")
                .name("Foreshadowing Destruction")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Foreshadowing Destruction"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .conditionalDelta(
                                        Attributes.BLEED_AMOUNT,
                                        3,
                                        "+3 bleed (target pool <= 9) from Foreshadowing Destruction",
                                        (g, act, eff) -> act.targetPlayer()
                                                .map(tp -> tp.pool() <= 9)
                                                .orElse(false)))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("100767")
                .name("Forger's Hammer")
                .type("Action Modifier")
                .disciplines("pot")
                .combatModifier(new CombatModifier() {
                    @Override
                    public int weaponStrikeDamageDelta(
                            Game game, CombatView combat, View source, View striker, View weaponView, WeaponDefinition weapon) {
                        if (source == null || weaponView == null || !source.isInPlay() || source.isContested()) {
                            return 0;
                        }
                        return source.attachedToId().map(weaponView.id()::equals).orElse(false) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View weapon = action.sourceCard().orElse(null);
                                    View hammer = effect.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (weapon != null && hammer != null && weapon.isInPlay()) {
                                        hammer.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        hammer.moveTo(Region.IN_PLAY);
                                        weapon.attachView(hammer);
                                        action.actingPlayer().reconcile();
                                        game.reconcile();
                                    }
                                }))
                        .assignable(vampireWith("pot"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                ModifierCardHelpers.afterSuccessfulAction(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> ModifierCardHelpers.isWeaponEquipAction(a, true, true))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View weapon = action.sourceCard().orElse(null);
                                    View hammer = effect.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (weapon != null && hammer != null && weapon.isInPlay()) {
                                        hammer.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        hammer.moveTo(Region.IN_PLAY);
                                        weapon.attachView(hammer);
                                        Card wCard = weapon.optionalCard().orElse(null);
                                        if (wCard != null) {
                                            if (ModifierCardHelpers.cardBloodCost(wCard) > 0) {
                                                View actor = action.actingMinion();
                                                actor.set(Attributes.BLOOD, actor.optionalInteger(Attributes.BLOOD, 0) + 1);
                                            } else if (ModifierCardHelpers.cardPoolCost(wCard) > 0) {
                                                PlayerView ctrl = action.actingPlayer();
                                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                            }
                                        }
                                        action.actingPlayer().reconcile();
                                        game.reconcile();
                                    }
                                }))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                ModifierCardHelpers.afterSuccessfulAction(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> ModifierCardHelpers.isWeaponEquipAction(a, true, true))
                                        .orElse(false)))));

        add(cards, CardBuilder.create("100769")
                .name("Forgotten Labyrinth")
                .type("Action Modifier")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Forgotten Labyrinth"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), not(isBleedAction()), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 3, "+3 stealth from Forgotten Labyrinth"))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), not(isBleedAction()), canGainStealth()))));

        add(cards, CardBuilder.create("102223")
                .name("Form of the Bat")
                .type("Action Modifier / Reaction")
                .disciplines("pro")
                .combatEffect(CombatEffectDefinition.builder("102223:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .equipmentForbidden(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Form of the Bat",
                                        StandardGameActions.currentBlockAttemptActive())
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "102223:combat")))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Form of the Bat")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102223:combat")))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion()))));

        add(cards, CardBuilder.create("102224")
                .name("Form of the Cobra")
                .type("Action Modifier / Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102224:strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102224:strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                            int available = isAlly().test(game, opponent)
                                                    ? opponent.optionalInteger(Attributes.LIFE, 0)
                                                    : opponent.optionalInteger(Attributes.BLOOD, 0);
                                            int stolen = Math.min(1, available);
                                            if (stolen > 0) {
                                                if (isAlly().test(game, opponent)) {
                                                    opponent.set(Attributes.LIFE, available - stolen);
                                                } else {
                                                    StandardGameActions.payBlood(opponent, stolen);
                                                }
                                                StandardGameActions.gainBloodCapped(striker, stolen);
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWith("pro")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Form of the Cobra"))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReady(), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))));

        add(cards, CardBuilder.create("100773")
                .name("Form of the Serpent")
                .type("Action Modifier / Combat")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Form of the Serpent"))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100773:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("100788")
                .name("Freak Drive")
                .type("Action Modifier")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                                        .orElse(false)))));

        add(cards, CardBuilder.create("100802")
                .name("Gang Tactics")
                .type("Action Modifier")
                .clan("Nosferatu antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> action.set(Attributes.GANG_TACTICS_CLOSE_RANGE, true)))
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(allOf(isReady(), asActionIsAnnounced()))));

        add(cards, CardBuilder.create("100820")
                .name("Ghouled")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onResolution((game, action, effect) -> {
                                    if (action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                        return;
                                    }
                                    View ally = action.sourceCard().orElse(null);
                                    View ghouledCard = effect.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    Region allyRegion = ally != null
                                            ? ally.optionalEnum(Attributes.REGION, Region.class, null)
                                            : null;
                                    if (ally == null || ghouledCard == null
                                            || (allyRegion != Region.READY && allyRegion != Region.UNCONTROLLED)
                                            || ghouledCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                        return;
                                    }
                                    ghouledCard.set(Attributes.CONTROLLER, ally.controllerId());
                                    ghouledCard.moveTo(Region.IN_PLAY);
                                    ally.attachView(ghouledCard);
                                    ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                    ally.set(Card.SUBTYPE, "Ghoul");
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                asActionIsAnnounced(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(ActionView::sourceCard)
                                        .flatMap(View::optionalCard)
                                        .map(ModifierCardHelpers::isMortalAllyCard)
                                        .orElse(false)))));

        add(cards, CardBuilder.create("100825")
                .name("Gift of Bellona")
                .type("Action Modifier")
                .disciplines("val aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> action.set(
                                        Attributes.GIFT_OF_BELLONA_HAND_BONUS,
                                        action.optionalInteger(Attributes.GIFT_OF_BELLONA_HAND_BONUS, 0) + 1)))
                        .assignable(vampireWith("aus"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion().set(Attributes.LOCKED, false)))
                        .assignable(vampireWith("val"))
                        .usable(allOf(
                                isReady(),
                                ModifierCardHelpers.afterSuccessfulAction(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> ModifierCardHelpers.isWeaponEquipAction(a, false, false))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, effect) -> {
                                    View weapon = action.sourceCard().orElse(null);
                                    if (weapon == null) {
                                        return;
                                    }
                                    Card wCard = weapon.optionalCard().orElse(null);
                                    View actor = action.actingMinion();
                                    PlayerView ctrl = action.actingPlayer();
                                    if (wCard != null) {
                                        int bCost = ModifierCardHelpers.cardBloodCost(wCard);
                                        int pCost = ModifierCardHelpers.cardPoolCost(wCard);
                                        if (bCost > 0 && actor.optionalInteger(Attributes.BLOOD, 0) >= bCost) {
                                            StandardGameActions.payBlood(actor, bCost);
                                        }
                                        if (pCost > 0 && ctrl.pool() >= pCost) {
                                            StandardGameActions.payPool(game, ctrl, pCost);
                                        }
                                    }
                                    weapon.set(Attributes.CONTROLLER, actor.controllerId());
                                    weapon.moveTo(Region.IN_PLAY);
                                    actor.attachView(weapon);
                                    game.checkContest(weapon);
                                    action.set(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON, weapon.id());
                                    ctrl.reconcile();
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(
                                isReady(),
                                hasBlockingMinion(),
                                (game, subject) -> game != null && subject != null && game.view().currentAction()
                                        .filter(a -> ModifierCardHelpers.isWeaponEquipAction(a, true, false))
                                        .flatMap(ActionView::sourceCard)
                                        .flatMap(View::optionalCard)
                                        .map(wCard -> {
                                            int bCost = ModifierCardHelpers.cardBloodCost(wCard);
                                            int pCost = ModifierCardHelpers.cardPoolCost(wCard);
                                            return (bCost <= 0 || subject.optionalInteger(Attributes.BLOOD, 0) >= bCost)
                                                    && (pCost <= 0 || game.view().player(subject.controllerId()).pool() >= pCost);
                                        })
                                        .orElse(false)))));

        add(cards, giftOfSleep("100828"));

        add(cards, CardBuilder.create("102325")
                .name("Gifts From Hereafter")
                .type("Action Modifier")
                .path("Death and the Soul")
                .disciplines("dom obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Gifts From Hereafter"))
                        .assignable(allOf(vampireWithAny("dom", "obl"), hasPath("Death and the Soul")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                isBleedAction(),
                                not(isActingMinion()),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentAction()
                                        .map(net.vekn.vtes.views.ActionView::actingMinion)
                                        .filter(ally -> subject.controllerId().equals(ally.controllerId()))
                                        .flatMap(View::optionalCard)
                                        .map(c -> c.isAlly() && StandardGameActions.isWraithOrZombieCard(c))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Gifts From Hereafter")
                                .resolutionEffect(new net.vekn.vtes.effects.definitions.ActionResolutionEffect(
                                        net.vekn.vtes.enums.ActionResolutionTiming.ALWAYS,
                                        (game, action, effect) -> effect.subject()
                                                .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && !vamp.isContested()
                                                        && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                .ifPresent(vamp -> {
                                                    View ally = action.actingMinion();
                                                    if (ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && !ally.isContested()
                                                            && ally.optionalBoolean(Attributes.LOCKED, false)) {
                                                        StandardGameActions.openFollowUpPrompt(
                                                                game,
                                                                StandardGameActions.GIFTS_FROM_HEREAFTER_UNLOCK,
                                                                vamp.controllerId(),
                                                                vamp.id(),
                                                                action.id(),
                                                                java.util.Map.of(Attributes.TARGET_MINION, ally.id().toString()));
                                                    }
                                                }))))
                        .assignable(allOf(vampireWithAnySuperior("dom", "obl"), hasPath("Death and the Soul")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                isBleedAction(),
                                not(isActingMinion()),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentAction()
                                        .map(net.vekn.vtes.views.ActionView::actingMinion)
                                        .filter(ally -> subject.controllerId().equals(ally.controllerId()))
                                        .flatMap(View::optionalCard)
                                        .map(c -> c.isAlly() && StandardGameActions.isWraithOrZombieCard(c))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102355")
                .name("Go-getter")
                .type("Action Modifier")
                .clan("Ravnos")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Go-getter"))
                        .assignable(allOf(vampireWith("obf"), hasClan(Clan.RAVNOS)))
                        .usable(allOf(isReady(), not(isBleedAction()))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableAfterBlocking()
                                .onAttach(StandardGameActions::applyGoGetterContinue))
                        .assignable(allOf(vampireWithSuperior("obf"), hasClan(Clan.RAVNOS)))
                        .usable(allOf(isReady(), not(isBleedAction()), hasBlood(1)))));

        add(cards, CardBuilder.create("100849")
                .name("The Grandest Trick")
                .type("Action Modifier")
                .clan("Kiasyd")
                .bloodCost(2)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .set(Attributes.TREATED_AS_MORTAL_ALLY, true)))
                        .assignable(vampireOfClan(Clan.KIASYD))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(2),
                                asActionIsAnnounced(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> ModifierCardHelpers.actionAllowsGrandestTrick(game, a))
                                        .orElse(false)))));

        add(cards, theGuruhiAreTheLand("100873"));

        add(cards, ModifierCardHelpers.kholo("100874", "Guruhi Kholo", "Guruhi"));
    }


    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);

    /**
     * Builds {@code Adhocracy} ({@code 100022}): requires Anarch; {@code [ani]} +1 bleed (limited);
     * {@code [chi]} polling step +3 votes; {@code [pot]} if blocked, +1 strength in resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder adhocracy(String id) {
        return ModifierCardHelpers.modifierCard(id, "Adhocracy", "ani chi pot", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 1, "Adhocracy: +1 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Adhocracy")
                                .limitedBleed())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("ani")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Adhocracy"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("chi")))
                        .usable(allOf(isReady(), hasActivePoliticalReferendum(), isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str")))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pot")))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Ancestor's Insight} ({@code 100062}): Laibon; {@code [aus]} Reaction reduce
     * bleed against you by 1; {@code [AUS]} AM +1 bleed (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ancestorsInsight(String id) {
        return CardBuilder.create(id)
                .name("Ancestor's Insight")
                .type("Action Modifier / Reaction")
                .sect(Sect.LAIBON)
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
     * Builds {@code Animal Magnetism} ({@code 100069}): during referendum,
     * {@code [ani][obf]} +1 vote; {@code [ANI][OBF]} +3 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder animalMagnetism(String id) {
        return ModifierCardHelpers.modifierCard(id, "Animal Magnetism", "ani obf", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 1, "+1 vote from Animal Magnetism"))
                        .assignable(allOf(vampireWith("ani"), vampireWith("obf")))
                        .usable(allOf(isReady(), LibraryCardSupport.referendumVotingWindow())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Animal Magnetism"))
                        .assignable(allOf(vampireWithSuperior("ani"), vampireWithSuperior("obf")))
                        .usable(allOf(isReady(), LibraryCardSupport.referendumVotingWindow())));
    }

    private static void applyDraught(
            Game game, View subject, View card, UUID burnedControllerId, boolean attach, boolean superior) {
        if (game == null || subject == null) {
            return;
        }
        StandardGameActions.gainBloodCapped(subject, 1);
        if (attach && card != null) {
            card.set(Attributes.CONTROLLER, subject.controllerId());
            if (superior && burnedControllerId != null) {
                card.set(Attributes.DRAUGHT_TARGET_PLAYER, burnedControllerId);
            }
            card.moveTo(Region.IN_PLAY);
            subject.attachView(card);
            game.reconcile();
        }
    }

    /**
     * Builds {@code As the Crow} ({@code 100102}): post-action after successful action, max 1/turn,
     * {@code [FLIGHT]}: unlock this minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder asTheCrow(String id) {
        return ModifierCardHelpers.modifierCard(id, "As the Crow", "fli", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    ModifierCardHelpers.markUsedThisTurn(game, actor, id);
                                }))
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(allOf(isReady(), ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL), ModifierCardHelpers.notUsedThisTurn(id))));
    }

    /**
     * Builds {@code Aura Absorption} ({@code 100111}): {@code [aus]} Reaction burn 1 blood for +1
     * intercept; {@code [myt]} Reaction +1 intercept; {@code [MYT]} AM +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder auraAbsorption(String id) {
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
                        .usable(allOf(
                                isReadyToReact(),
                                (g, s) -> s != null && (paysBloodWithLife(s)
                                        ? s.optionalInteger(Attributes.LIFE, 0)
                                        : s.optionalInteger(Attributes.BLOOD, 0)) >= 1,
                                canGainIntercept())))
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
     * Builds {@code Backroom Deal} ({@code 102370}): requires ready Primogen, max 1 per action;
     * +1 stealth for acting Primogen, or non-acting ready Primogen gives acting Camarilla vampire +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder backroomDeal(String id) {
        BiPredicate<Game, View> notYetPlayedThisAction = (game, subject) -> game != null
                && game.view().currentAction()
                .map(a -> a.attachedEffects().stream()
                        .noneMatch(e -> id.equals(e.optionalCardId().orElse(null)))
                        && Arrays.stream(a.optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("").split(","))
                        .noneMatch(tok -> tok.endsWith(":" + id)))
                .orElse(false);
        return ModifierCardHelpers.modifierCard(id, "Backroom Deal", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Backroom Deal"))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReady(), canGainStealth(), notYetPlayedThisAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Backroom Deal"))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(
                                isReady(),
                                canGrantStealth(),
                                notActingMinion(),
                                notYetPlayedThisAction,
                                actingMinionMatches(vampireOfSect(Sect.CAMARILLA)))));
    }

    /**
     * Builds {@code Blade Clot} ({@code 100174}): Anarch Action Modifier / Combat — only usable
     * when this Anarch diablerizes a vampire with capacity 7 or more. Put this card in play with
     * 3 clot counters. When an Anarch you control inflicts hand or melee weapon damage, you may
     * move a clot counter from this card to the opposing minion. A minion with a clot counter
     * goes to torpor (or burns if an ally) during its unlock phase; rescuing the vampire with an
     * older vampire burns all clot counters on it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bladeClot(String id) {
        BiPredicate<Game, View> diablerizedCap7InAction = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                .filter(a -> a.optionalInteger(Attributes.DIABLERIZED_CAPACITY, 0) >= 7)
                .isPresent();
        BiPredicate<Game, View> diablerizedCap7InCombat = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                .filter(c -> c.optionalInteger(Attributes.DIABLERIZED_CAPACITY, 0) >= 7)
                .isPresent();

        return CardBuilder.create(id)
                .name("Blade Clot")
                .type("Action Modifier / Combat")
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Blade Clot (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> putBladeClotInPlay(game, card, action.actingPlayerId()))))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), diablerizedCap7InAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Blade Clot (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.sourceCardId()
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> eff.subject()
                                                .ifPresent(s -> putBladeClotInPlay(game, card, s.controllerId()))))
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(diablerizedCap7InCombat))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_clot")
                        .name("Blade Clot: Move Clot Counter to Opposing Minion")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                notInWindow(GameWindow.CANCEL_WINDOW),
                                noActiveGameAction(),
                                hasCombatImpulse()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0
                                && findAnarchHandMeleeCombatant(game, provider.controllerId()).isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            UUID anarchId = findAnarchHandMeleeCombatant(game, provider.controllerId()).orElse(null);
                            if (combat == null || anarchId == null) {
                                return;
                            }
                            int remaining = provider.optionalInteger(Attributes.CLOT_COUNTERS, 0);
                            if (remaining <= 0) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(anarchId);
                            if (oppId != null && game.hasView(oppId)) {
                                View opp = game.getView(oppId);
                                opp.set(Attributes.CLOT_COUNTERS, opp.optionalInteger(Attributes.CLOT_COUNTERS, 0) + 1);
                            }
                            provider.set(Attributes.CLOT_COUNTERS, remaining - 1);
                            combat.set(combat.isActingMinion(anarchId)
                                    ? Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING
                                    : Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, false);
                            game.reconcile();
                        })));
    }

    private static BiPredicate<Game, View> blockingMinionIsAlly() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> isAlly().test(game, b))
                .orElse(false);
    }

    private static BiPredicate<Game, View> blockingMinionIsYoungerVampire() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> LibraryCardSupport.isYoungerVampire(game, b, subject))
                .orElse(false);
    }

    /**
     * Builds {@code Blood Awakening} ({@code 100193}): 1 blood; {@code [qui]} Reaction +1
     * intercept; {@code [QUI]} AM if younger vampire attempts to block, attempt fails and that
     * vampire cannot block this action again.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodAwakening(String id) {
        return CardBuilder.create(id)
                .name("Blood Awakening")
                .type(CardTypes.ACTION_MODIFIER_REACTION)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Blood Awakening"))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                blockingMinionIsYoungerVampire())));
    }

    /**
     * Builds {@code Breath of Thanatos} ({@code 100249}): cost 1; {@code [nec]} AM +2 stealth
     * during an action to recruit or employ a wraith; {@code [NEC]} Combat Strike: 1 aggravated.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder breathOfThanatos(String id) {
        BiPredicate<Game, View> recruitingOrEmployingWraith = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    return type != null && (type.contains("Ally") || type.contains("Retainer"))
                            && c.hasSubtype("Wraith");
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
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.AGGRAVATED)
                                                    .initialAmount(1)
                                                    .build());
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Burning Touch} ({@code 100270}): {@code [tha]} Combat strike: 1 damage
     * unpreventable by Fortitude; {@code [val]} AM if blocked blocker burns 1 blood/life before
     * combat; {@code [VAL]} AM bleed +1 (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder burningTouch(String id) {
        return CardBuilder.create(id)
                .name("Burning Touch")
                .type(CardTypes.ACTION_MODIFIER_COMBAT)
                .disciplines("val tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":tha_strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":tha_s", StrikeKind.SPECIAL)
                                        .allowedRanges(Set.of(CombatRange.CLOSE))
                                        .fixedDamage(1)
                                        .damageType(DamageType.NORMAL)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID oppId = combat.opposingMinionId(striker.id());
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(oppId)
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId(id)
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(1)
                                                        .fortitudeUnpreventable(true)
                                                        .build());
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("tha"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    if (action.state() == ActionState.BLOCK_ATTEMPT) {
                                        action.blockingMinion().ifPresent(blocker -> StandardGameActions.openFollowUpPrompt(
                                                game,
                                                StandardGameActions.DAWN_OPERATION_DECISION,
                                                blocker.controllerId(),
                                                blocker.id(),
                                                action.id()));
                                    }
                                })
                                .onBlockedBeforeCombat((game, action, eff) -> action.blockingMinion()
                                        .ifPresent(b -> LibraryCardSupport.burnBloodOrLife(game, b, 1))))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Burning Touch")
                                .limitedBleed())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Circumspect Revelation} ({@code 100350}): Black Hand; usable when a Sabbat
     * vampire attempts to block -> block fails and that vampire cannot attempt to block again.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder circumspectRevelation(String id) {
        BiPredicate<Game, View> sabbatAttemptingBlock = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> vampireOfSect(Sect.SABBAT).test(game, b))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Circumspect Revelation")
                .type(CardTypes.ACTION_MODIFIER)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(), sabbatAttemptingBlock)));
    }

    /**
     * Builds {@code Claiming the Body} ({@code 100352}): 1 blood; ready unlocked Blood Brother
     * of same circle when blocked (before block resolution): {@code [san]} lock blocker and end
     * action; {@code [SAN]} also unlock acting Blood Brother.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder claimingTheBody(String id) {
        BiPredicate<Game, View> sameCircleBB = (game, subject) -> {
            ActionView action = game.view().currentAction().orElse(null);
            View actor = action != null ? action.actingMinion() : null;
            return actor != null && subject != null && !actor.id().equals(subject.id())
                    && hasClan(Clan.BLOOD_BROTHER).test(game, actor)
                    && hasClan(Clan.BLOOD_BROTHER).test(game, subject)
                    && net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(actor, subject);
        };
        return CardBuilder.create(id)
                .name("Claiming the Body")
                .type(CardTypes.ACTION_MODIFIER)
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.set("canceledBeforeResolution", true);
                                    action.set(Attributes.POST_ACTION_DONE, true);
                                    action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWith("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                hasBlockingMinion(), sameCircleBB)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    action.set("canceledBeforeResolution", true);
                                    action.set(Attributes.POST_ACTION_DONE, true);
                                    action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                hasBlockingMinion(), sameCircleBB)));
    }

    /**
     * Builds {@code Command} ({@code 100380}): {@code [dom]} when an ally attempts to block, the
     * attempt fails, lock the ally, and it cannot block this action again; {@code [DOM]} also
     * attach so the ally does not unlock on its next unlock phase (burns on next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder command(String id) {
        return CardBuilder.create(id)
                .name("Command")
                .type(CardTypes.ACTION_MODIFIER)
                .disciplines("dom")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.DOES_NOT_UNLOCK;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        return provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && host != null
                                && Optional.of(host.id()).equals(provider.attachedToId());
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = (current != null && current.value() != null && !current.value().isBlank())
                                ? Integer.parseInt(current.value())
                                : 0;
                        return current != null
                                ? current.alter(String.valueOf(base + 1), "Command")
                                : Value.of("1", "Command");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWith("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), blockingMinionIsAlly())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(blocker -> {
                                        blocker.set(Attributes.LOCKED, true);
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(card -> {
                                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                    card.moveTo(Region.IN_PLAY);
                                                    blocker.attachView(card);
                                                    game.reconcile();
                                                });
                                    });
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), blockingMinionIsAlly())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Command: Burn During Unlock Phase")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedTo()
                                .filter(host -> isAlly().test(game, host)
                                        && subject.id().equals(host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Council of Seraphim} ({@code 100433}): Seraph (burn option); when a minion
     * attempts to block, if Sabbat vampire block fails & cannot block again; otherwise -1
     * intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder councilOfSeraphim(String id) {
        return CardBuilder.create(id)
                .name("Council of Seraphim")
                .type(CardTypes.ACTION_MODIFIER)
                .seraph()
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Council of Seraphim",
                                        (g, act, eff) -> act.state() == ActionState.BLOCK_ATTEMPT
                                                && act.blockingMinion()
                                                .filter(b -> !hasSect(Sect.SABBAT).test(g, b))
                                                .isPresent())
                                .onAttach((game, action, eff) -> action.blockingMinion()
                                        .filter(b -> vampireOfSect(Sect.SABBAT).test(game, b))
                                        .ifPresent(b -> action.failCurrentBlock())))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion())));
    }

    /**
     * Builds {@code CrimethInc.} ({@code 100446}): Anarch, post-action after successful action:
     * {@code [pro]} unlock this Anarch; {@code [qui]} unlock another ready Anarch; {@code [tha]}
     * put in play (minion phase burn 1 pool to unlock a ready Anarch you control).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder crimethInc(String id) {
        BiPredicate<Game, View> anarchAction = (game, subject) -> game != null
                && game.view().currentAction()
                .map(a -> StandardGameActions.GO_ANARCH.equals(a.definition().id())
                        || a.sourceCard().map(StandardGameActions::isAnarchCard).orElse(false))
                .orElse(false);
        return CardBuilder.create(id)
                .name("CrimethInc.")
                .type(CardTypes.ACTION_MODIFIER)
                .sect(Sect.ANARCH)
                .disciplines("pro qui tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View a = action.actingMinion();
                                    a.set(Attributes.LOCKED, false);
                                }))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction(),
                                anarchAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction(),
                                anarchAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.id().equals(av.subjectId().orElse(null))
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                        .ifPresent(card -> {
                                            PlayerView ctrl = game.view().player(action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            card.set(Attributes.CONTROLLER, ctrl.id());
                                            card.set(Attributes.ATTACHED_TO, ctrl.id());
                                            game.reconcile();
                                        })))
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction(),
                                anarchAction)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("CrimethInc.: Burn 1 Pool to Unlock Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer(),
                                notInInterruptWindow(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                && isReady().test(game, v)
                                && v.optionalBoolean(Attributes.LOCKED, false)
                                && vampireOfSect(Sect.ANARCH).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                .ifPresent(vamp -> {
                                    StandardGameActions.payPool(game, game.view().player(av.controllerId()), 1);
                                    vamp.set(Attributes.LOCKED, false);
                                })));
    }

    /**
     * Builds {@code Day Operation} ({@code 100502}): cost 1; {@code [for]} as action announced,
     * vampires cannot block this action and acting vampire goes to torpor after resolving;
     * {@code [FOR]} as above, usable even if a minion is attempting to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dayOperation(String id) {
        ActionEffectDefinition.Builder inf = ActionEffectDefinition.modifier()
                .asActionIsAnnounced()
                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker))
                .onResolution((game, action, eff) -> {
                    if (action.optionalBoolean("canceledBeforeResolution", false)) {
                        return;
                    }
                    View m = action.actingMinion();
                    if (m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        game.queue().push(Events.changeMinionRegion(
                                m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    }
                });
        ActionEffectDefinition.Builder sup = ActionEffectDefinition.modifier()
                .asActionIsAnnouncedOrBlockAttempt()
                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker))
                .onAttach((game, action, eff) -> action.blockingMinion()
                        .filter(b -> isVampire().test(game, b))
                        .ifPresent(b -> action.failCurrentBlock()))
                .onResolution((game, action, eff) -> {
                    if (action.optionalBoolean("canceledBeforeResolution", false)) {
                        return;
                    }
                    View m = action.actingMinion();
                    if (m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        game.queue().push(Events.changeMinionRegion(
                                m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    }
                });
        return CardBuilder.create(id)
                .name("Day Operation")
                .type(CardTypes.ACTION_MODIFIER)
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(inf)
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(sup)
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())));
    }

    /**
     * Builds {@code Deadly Secrets} ({@code 102376}): Nosferatu; {@code [obf]} bleed +1 (limited);
     * {@code [OBF]} polling step force another vampire to abstain and draw 1 card if referendum
     * passes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deadlySecrets(String id) {
        return CardBuilder.create(id)
                .name("Deadly Secrets")
                .type(CardTypes.ACTION_MODIFIER)
                .clan("Nosferatu")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Deadly Secrets")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("obf"), hasClan(Clan.NOSFERATU)))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Deadly Secrets"))))
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        eff.set("deadlySecretsPassed", true);
                                    }
                                })
                                .onSuccess((game, action, eff) -> {
                                    if (eff.optionalBoolean("deadlySecretsPassed", false)) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                StandardGameActions.DEADLY_SECRETS_DRAW_DECISION,
                                                action.actingPlayerId(),
                                                action.actingPlayerId(),
                                                action.id());
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("obf"), hasClan(Clan.NOSFERATU)))
                        .usable(allOf(isReady(), isActingMinion(), isPoliticalAction(),
                                hasActivePoliticalReferendum(), isPollingReferendum()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.id().equals(av.subjectId().orElse(null))
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

    /**
     * Builds {@code Deed the Heart's Desire} ({@code 100513}): 1 blood, as action is announced;
     * {@code [qui]} chosen younger vampire cannot block this action; {@code [QUI]} also cannot
     * play reaction cards this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deedTheHeartsDesire(String id) {
        return CardBuilder.create(id)
                .name("Deed the Heart's Desire")
                .type(CardTypes.ACTION_MODIFIER)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false)))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction(),
                                asActionIsAnnounced()))
                        .argument(LibraryCardSupport.youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                        .ifPresent(v -> TimedMinionRestrictions.apply(
                                                v, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION, action.actingPlayerId(), id))))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction(),
                                asActionIsAnnounced()))
                        .argument(LibraryCardSupport.youngerVampireChoice()));
    }

    /**
     * Builds {@code Devil-Channel: Throat} ({@code 100540}): 1 blood, Reflex/Frenzy; {@code [abo]}
     * Reflex cancel frenzy card; {@code [abo]} AM when non-werewolf ally or younger vampire
     * attempts to block, fail block & forbid; {@code [ABO]} also lock blocking minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder devilChannelThroat(String id) {
        BiPredicate<Game, View> eligibleBlocker = (game, subject) -> {
            ActionView action = game.view().currentAction().orElse(null);
            View blocker = action != null ? action.blockingMinion().orElse(null) : null;
            if (blocker == null) {
                return false;
            }
            if (isAlly().test(game, blocker)) {
                return !isWerewolf(blocker);
            }
            return LibraryCardSupport.isYoungerVampire(game, blocker, subject);
        };
        return CardBuilder.create(id)
                .name("Devil-Channel: Throat")
                .type(CardTypes.ACTION_MODIFIER)
                .reflex()
                .frenzy()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(LibraryCardSupport.reflexCancelFrenzyAction("abo", 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), eligibleBlocker)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), eligibleBlocker)));
    }

    /**
     * Builds {@code Dirty Little Secrets} ({@code 100547}): Nosferatu antitribu; on successful
     * bleed, burn 1 top library card of target Methuselah for each pool bled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dirtyLittleSecrets(String id) {
        return CardBuilder.create(id)
                .name("Dirty Little Secrets")
                .type(CardTypes.ACTION_MODIFIER)
                .clan("Nosferatu antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    int amount = action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0);
                                    if (amount <= 0) {
                                        return;
                                    }
                                    action.effectiveTargetPlayerId().ifPresent(targetId -> {
                                        PlayerView target = game.view().player(targetId);
                                        if (target == null || target.isOusted()) {
                                            return;
                                        }
                                        List<CardView> lib = new ArrayList<>(target.library());
                                        int toBurn = Math.min(amount, lib.size());
                                        int nextAshIdx = target.ashHeap().size();
                                        for (int i = 0; i < toBurn; i++) {
                                            CardView top = lib.get(i);
                                            top.set(Attributes.INDEX, nextAshIdx++);
                                            top.moveTo(Region.ASH_HEAP);
                                        }
                                        target.reconcile();
                                        List<CardView> remaining = target.library();
                                        for (int i = 0; i < remaining.size(); i++) {
                                            remaining.get(i).set(Attributes.INDEX, i);
                                        }
                                        target.reconcile();
                                    });
                                }))
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), LibraryCardSupport.isActionSucceeded())));
    }

    /**
     * Builds {@code Divine Image} ({@code 100565}): cost 1, as action announced; {@code [ser]}
     * -1 stealth, +1 strength & prevent 1 damage/combat carryover; {@code [SER]} as above with +1
     * unlimited bleed during a bleed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder divineImage(String id) {
        String combatBuffId = id + ":combat_buff";
        return CardBuilder.create(id)
                .name("Divine Image")
                .type(CardTypes.ACTION_MODIFIER)
                .disciplines("ser")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(combatBuffId)
                        .duration(CombatEffectDuration.COMBAT)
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
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, combatBuffId)))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Divine Image")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Divine Image")
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, combatBuffId)))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(),
                                asActionIsAnnounced())));
    }

    /**
     * Builds {@code Domain of Evernight} ({@code 100571}): {@code [obf]} +1 stealth; {@code [tem]}
     * all combat damage inflicted on vampires is aggravated; {@code [TEM]} post-action after
     * successful action unlock acting vampire (once per turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder domainOfEvernight(String id) {
        return CardBuilder.create(id)
                .name("Domain of Evernight")
                .type(CardTypes.ACTION_MODIFIER)
                .disciplines("tem obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Domain of Evernight"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true)))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View a = action.actingMinion();
                                    a.markUsedThisTurn("domain_evernight:" + id);
                                    a.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction(),
                                (game, subject) -> !subject.isUsedThisTurn("domain_evernight:" + id))));
    }

    private static GameActionDefinitionBuilder draughtCombat(
            String defId, String name, BiPredicate<Game, View> assignable, boolean attach, boolean superior) {
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                CombatStep.PRESS, CombatStep.END_OF_COMBAT)
                        .onAttach((game, combat, eff) -> {
                            View subject = eff.subject().orElse(null);
                            View card = eff.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            UUID burnedCtrl = combat.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null);
                            applyDraught(game, subject, card, burnedCtrl, attach, superior);
                        })
                        .build())
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable((game, subject) -> game != null
                        && subject != null
                        && game.view().currentCombat()
                        .filter(c -> c.isActingMinion(subject.id()))
                        .filter(c -> c.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                        .filter(c -> Optional.of(subject.id())
                                .equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                        .isPresent());
    }

    private static GameActionDefinitionBuilder draughtModifier(
            String defId, String name, BiPredicate<Game, View> assignable, boolean attach, boolean superior) {
        return GameActionDefinitionBuilder.create(defId)
                .name(name)
                .modifier(ActionEffectDefinition.modifier()
                        .usablePostAction()
                        .onAttach((game, action, eff) -> {
                            View subject = eff.subject().orElse(null);
                            View card = eff.optionalId(Attributes.SOURCE_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            UUID burnedCtrl = action.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null);
                            applyDraught(game, subject, card, burnedCtrl, attach, superior);
                        }))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> game != null
                                && subject != null
                                && game.view().currentAction()
                                .filter(a -> a.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                                .filter(a -> Optional.of(subject.id())
                                        .equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                                .isPresent()));
    }

    /**
     * Builds {@code Draught of the Soul} ({@code 100584}): {@code [aus][qui]} Action Modifier /
     * Combat — only usable after this acting vampire burns another vampire.
     * {@code [qui]} gain 1 blood; {@code [aus][qui]} also attach for +1 intercept;
     * {@code [AUS][QUI]} also +1 bleed against the burned vampire's controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder draughtOfTheSoul(String id) {
        AttributeEffect conditionalBleed = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (provider == null || host == null || !provider.isInPlay() || provider.isContested()) {
                    return value;
                }
                UUID targetPlayer = provider.optionalId(Attributes.DRAUGHT_TARGET_PLAYER).orElse(null);
                if (targetPlayer == null) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null
                        || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())
                        || !targetPlayer.equals(action.targetPlayerId().orElse(null))) {
                    return value;
                }
                int current = Integer.parseInt(value.value());
                return value.alter(String.valueOf(current + 1), "+1 bleed from Draught of the Soul");
            }
        };

        return CardBuilder.create(id)
                .name("Draught of the Soul")
                .type("Action Modifier / Combat")
                .disciplines("aus qui")
                .attributeEffect(ModifierCardHelpers.deltaEffect(Attributes.INTERCEPT, 1, "+1 intercept from Draught of the Soul"))
                .attributeEffect(conditionalBleed)
                .gameAction(draughtModifier(id + ":qui_mod", "Draught of the Soul [qui] (Action Modifier)",
                        vampireWith("qui"), false, false))
                .gameAction(draughtCombat(id + ":qui_combat", "Draught of the Soul [qui] (Combat)",
                        vampireWith("qui"), false, false))
                .gameAction(draughtModifier(id + ":aus_qui_mod", "Draught of the Soul [aus][qui] (Action Modifier)",
                        vampireWithAll("aus", "qui"), true, false))
                .gameAction(draughtCombat(id + ":aus_qui_combat", "Draught of the Soul [aus][qui] (Combat)",
                        vampireWithAll("aus", "qui"), true, false))
                .gameAction(draughtModifier(id + ":sup_mod", "Draught of the Soul [AUS][QUI] (Action Modifier)",
                        vampireWithAllSuperior("aus", "qui"), true, true))
                .gameAction(draughtCombat(id + ":sup_combat", "Draught of the Soul [AUS][QUI] (Combat)",
                        vampireWithAllSuperior("aus", "qui"), true, true));
    }

    /**
     * Builds {@code Empowering the Puppet King} ({@code 100639}): cost 1; during a bleed action by
     * another minion, {@code [dom]} ready unlocked vampire gives +1 bleed (limited);
     * {@code [DOM]} usable by ready locked vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder empoweringThePuppetKing(String id) {
        return ModifierCardHelpers.modifierCard(id, "Empowering the Puppet King", "dom", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Empowering the Puppet King")
                                .limitedBleed())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), isBleedAction(), notActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Empowering the Puppet King")
                                .limitedBleed())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction(), notActingMinion())));
    }

    /**
     * Builds {@code Ensemble} ({@code 100649}): cost 1, Daughter of Cacophony; during bleed action,
     * +X bleed (limited) where X is ready unlocked Daughters of Cacophony you control, and lock all
     * ready Daughters of Cacophony you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ensemble(String id) {
        return ModifierCardHelpers.modifierCard(id, "Ensemble", null, 1)
                .clan("Daughter of Cacophony")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    UUID ctrlId = actor.controllerId();
                                    List<View> readyDaughters = game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v)
                                                    && hasClan(Clan.DAUGHTER_OF_CACOPHONY).test(game, v))
                                            .toList();
                                    int unlockedCount = (int) readyDaughters.stream()
                                            .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                            .count();
                                    if (unlockedCount > 0) {
                                        effect.set(Attributes.BLEED_AMOUNT, unlockedCount);
                                    }
                                    readyDaughters.forEach(v -> v.set(Attributes.LOCKED, true));
                                }))
                        .assignable(vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction())));
    }

    /**
     * Builds {@code Esteem} ({@code 100664}): at end of a successful action directed at the
     * Methuselah with the Edge -> you gain the Edge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder esteem(String id) {
        BiPredicate<Game, View> directedAtEdgeHolder = (game, s) -> game.view().currentAction()
                .filter(ActionView::isDirected)
                .flatMap(ActionView::effectiveTargetPlayerId)
                .map(targetId -> game.view().hasEdge(targetId))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Esteem")
                .type(CardTypes.ACTION_MODIFIER)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> game.view().setEdgeHolder(action.actingPlayerId())))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), isActingMinion(), LibraryCardSupport.isActionSucceeded(), directedAtEdgeHolder)));
    }

    /**
     * Builds {@code Excellent Thirst} ({@code 100670}): Laibon with 0 blood; when hunting
     * successfully -> +2 hunt blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder excellentThirst(String id) {
        return CardBuilder.create(id)
                .name("Excellent Thirst")
                .type(CardTypes.ACTION_MODIFIER)
                .sect(Sect.LAIBON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.HUNT_AMOUNT, 2, "+2 hunt from Excellent Thirst"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.isHuntAction(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                (game, s) -> s.optionalInteger(Attributes.BLOOD, 0) == 0)));
    }

    /**
     * Builds {@code Eyes of the Serpent} ({@code 100686}): {@code [ser]} AM acting minion cannot
     * be blocked by allies this action; {@code [SER]} Combat S:CE vs ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eyesOfTheSerpent(String id) {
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
                                        .allowedRanges(ModifierCardHelpers.BOTH_RANGES)
                                        .build()))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(opposingIsAlly));
    }

    /**
     * Builds {@code Fae Contortion} ({@code 100689}): Reflex; {@code [myt]} cancel grapple card as
     * played; {@code [obt]} Combat maneuver; {@code [myt]} Combat maneuver; {@code [MYT]} AM +1
     * stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder faeContortion(String id) {
        BiPredicate<Game, View> opposingPlayingGrapple = (game, subject) -> {
            if (game == null || subject == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id())) {
                return false;
            }
            UUID oppId = combat.opposingMinionId(subject.id());
            return game.view().currentGameAction()
                    .filter(ga -> ga.subjectId().map(oppId::equals).orElse(false))
                    .flatMap(GameActionView::provider)
                    .flatMap(View::optionalCard)
                    .map(Card::isGrapple)
                    .orElse(false);
        };
        return CardBuilder.create(id)
                .name("Fae Contortion")
                .type(CardTypes.ACTION_MODIFIER_COMBAT)
                .reflex()
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .reflex()
                        .assignable(vampireWith("myt"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), opposingPlayingGrapple))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obt_man")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("obt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":myt_man")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("myt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Fae Contortion"))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())));
    }

    private static Optional<UUID> findAnarchHandMeleeCombatant(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return Optional.empty();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return Optional.empty();
        }
        if (combat.optionalBoolean(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_ACTING, false)
                && isControlledAnarch(game, combat.actingMinionId(), controllerId)) {
            return Optional.of(combat.actingMinionId());
        }
        if (combat.optionalBoolean(Attributes.HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING, false)
                && isControlledAnarch(game, combat.defendingMinionId(), controllerId)) {
            return Optional.of(combat.defendingMinionId());
        }
        return Optional.empty();
    }

    /**
     * Builds {@code Force of Personality} ({@code 100758}): 1 blood; {@code [pre]} Combat strike:
     * combat ends; {@code [PRE]} AM as action is announced: non-zombie allies cannot block and
     * blocking vampires burn 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder forceOfPersonality(String id) {
        return CardBuilder.create(id)
                .name("Force of Personality")
                .type(CardTypes.ACTION_MODIFIER_COMBAT)
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) ->
                                        isAlly().test(game, blocker) && !isZombie(blocker))
                                .onAttach((game, action, eff) -> action.addBlockAttemptCost("VAMPIRE_BLOOD:1")))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction(),
                                asActionIsAnnounced())));
    }

    /**
     * Builds {@code Gift of Sleep} ({@code 100828}): {@code [obe]/[obf]} Action Modifier /
     * Reaction — {@code [obf]} or {@code [OBE]} modifier: +1 stealth; {@code [obe]} modifier or
     * reaction when about to enter combat with an ally: lock that ally and end the action
     * immediately (do not lock this vampire if blocking).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder giftOfSleep(String id) {
        BiPredicate<Game, View> aboutToEnterCombatWithAlly = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> a.state() == ActionState.ACTION_BLOCKED)
                .map(a -> {
                    View opp = ModifierCardHelpers.opposingCombatCandidate(a, subject);
                    return opp != null && isAlly().test(game, opp);
                })
                .orElse(false);
        BiPredicate<Game, View> reactionAboutToEnterCombatWithAlly = anyOf(
                allOf(inActionState(ActionState.ACTION_BLOCKED), isBlockingMinion(), aboutToEnterCombatWithAlly),
                allOf(inActionState(ActionState.BLOCKS_DECLINED), (game, subject) -> game != null
                        && subject != null
                        && game.view().currentAction()
                        .filter(a -> a.actionKind() == ActionKind.ENTER_COMBAT)
                        .filter(a -> Optional.of(subject.id()).equals(a.targetMinionId()))
                        .map(a -> isAlly().test(game, a.actingMinion()))
                        .orElse(false)));

        return CardBuilder.create(id)
                .name("Gift of Sleep")
                .type("Action Modifier / Reaction")
                .disciplines("obe obf")
                .gameAction(GameActionDefinitionBuilder.create(id + ":obf")
                        .name("Gift of Sleep [obf] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Gift of Sleep"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obe_mod")
                        .name("Gift of Sleep [obe] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> resolveGiftOfSleep(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReady(), aboutToEnterCombatWithAlly)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obe_react")
                        .name("Gift of Sleep [obe] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> resolveGiftOfSleep(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyToReact(), reactionAboutToEnterCombatWithAlly)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obe_sup")
                        .name("Gift of Sleep [OBE] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Gift of Sleep"))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), canGainStealth())));
    }

    private static boolean isControlledAnarch(Game game, UUID minionId, UUID controllerId) {
        if (minionId == null || !game.hasView(minionId)) {
            return false;
        }
        View minion = game.getView(minionId);
        return controllerId.equals(minion.controllerId())
                && vampireOfSect(Sect.ANARCH).test(game, minion);
    }

    private static boolean isWerewolf(View v) {
        return v.optionalCard()
                .map(c -> c.hasSubtype("Werewolf"))
                .orElse(false);
    }

    private static boolean isZombie(View v) {
        return v.optionalCard()
                .map(c -> c.hasSubtype("Zombie"))
                .orElse(false);
    }

    private static BiPredicate<Game, View> notActingMinion() {
        return (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .map(a -> !subject.id().equals(a.actingMinionId()))
                .orElse(false);
    }

    private static void putBladeClotInPlay(Game game, View card, UUID controllerId) {
        if (game == null || card == null || controllerId == null) {
            return;
        }
        card.set(Attributes.CONTROLLER, controllerId);
        card.set(Attributes.CLOT_COUNTERS, 3);
        card.moveTo(Region.IN_PLAY);
        game.reconcile();
    }

    private static void resolveGiftOfSleep(Game game, ActionView action, View subject) {
        java.util.Objects.requireNonNull(game, "game is null");
        java.util.Objects.requireNonNull(action, "action is null");
        if (subject == null) {
            return;
        }
        View opp = ModifierCardHelpers.opposingCombatCandidate(action, subject);
        if (opp == null
                && action.actionKind() == ActionKind.ENTER_COMBAT
                && Optional.of(subject.id()).equals(action.targetMinionId())) {
            opp = action.actingMinion();
        }
        if (opp != null) {
            opp.set(Attributes.LOCKED, true);
        }
        ModifierCardHelpers.endActionImmediately(game, action, subject);
    }

    /**
     * Builds {@code The Eldest Are Kholo} ({@code 100622}): Ravnos, polling step;
     * {@code [AM]} each Laibon Ravnos gets +2 votes; {@code [RXN]} each Ravnos gets +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theEldestAreKholo(String id) {
        return CardBuilder.create(id)
                .name("The Eldest Are Kholo")
                .type("Action Modifier / Reaction")
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> game.view().currentReferendum().ifPresent(ref ->
                                        game.views()
                                                .filter(v -> isReady().test(game, v)
                                                        && vampireOfClan(Clan.RAVNOS).test(game, v)
                                                        && hasSect(Sect.LAIBON).test(game, v))
                                                .forEach(v -> ref.addMinionBonusVotes(v.id(), 2)))))
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(isReady(), isActingMinion(), hasActivePoliticalReferendum(),
                                isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum().ifPresent(ref ->
                                        game.views()
                                                .filter(v -> isReady().test(game, v)
                                                        && vampireOfClan(Clan.RAVNOS).test(game, v))
                                                .forEach(v -> ref.addMinionBonusVotes(v.id(), 1)))))
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(isReadyToReact(), hasActivePoliticalReferendum(),
                                isPollingReferendum())));
    }

    /**
     * Builds {@code The Guruhi Are the Land} ({@code 100873}): Guruhi; bleed -> +1 bleed (limited);
     * hunt -> +1 blood on success; equip -> unlock on success.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theGuruhiAreTheLand(String id) {
        BiPredicate<Game, View> isEquip = (game, s) -> game.view().currentAction()
                .map(a -> a.actionKind() == ActionKind.EQUIP
                        || a.sourceCard()
                        .flatMap(View::optionalCard)
                        .map(c -> {
                            String type = c.get(Card.TYPE);
                            return type != null && type.contains("Equipment");
                        })
                        .orElse(false))
                .orElse(false);
        return CardBuilder.create(id)
                .name("The Guruhi Are the Land")
                .type(CardTypes.ACTION_MODIFIER)
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from The Guruhi Are the Land")
                                .limitedBleed())
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.HUNT_AMOUNT, 1, "+1 hunt from The Guruhi Are the Land"))
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.isHuntAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(allOf(isReady(), isActingMinion(), isEquip)));
    }
}
