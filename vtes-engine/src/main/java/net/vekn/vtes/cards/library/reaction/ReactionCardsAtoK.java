package net.vekn.vtes.cards.library.reaction;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionResolutionEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Reaction library card registrations (72 cards, alphabetical).
 */
public final class ReactionCardsAtoK {

    private ReactionCardsAtoK() {
    }

    /**
     * Registers part 1 of ReactionCardsAtoK (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, armyOfApparitions("100092"));

        add(cards, aversion("100118"));

        add(cards, babble("100122"));

        add(cards, CardBuilder.create("102218")
                .name("Bait and Switch")
                .type("Reaction")
                .title(Title.BARON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(allOf(
                                isReadyToReact(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, CardBuilder.create("100132")
                .name("Banner of Neutrality")
                .type("Reaction")
                .sect(Sect.INDEPENDENT, Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Banner of Neutrality"))
                        .assignable(allOf(isVampire(), hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                        .usable(allOf(
                                isReadyToReact(),
                                isBleedAction(),
                                isDirectedAtController(),
                                actingMinionMatches(allOf(isVampire(), hasAnySect(Sect.CAMARILLA, Sect.SABBAT)))))));

        add(cards, bindTheNightWalker("100161"));

        add(cards, blackSunrise("100171"));

        add(cards, bloodstormOfChorazin("100224"));

        add(cards, burntOfferings("100272"));

        add(cards, camaraderie("100283"));

        add(cards, carBomb("100293"));

        add(cards, cardinalSinFailureOfMission("100295"));

        add(cards, cardinalSinInsubordination("100296"));

        add(cards, CardBuilder.create("100308")
                .name("Cats' Guidance")
                .type("Reaction")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), isLocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Cats' Guidance"))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, conflictOfInterests("100404"));

        add(cards, confusionOfTheEye("100406"));

        add(cards, coterieTactics("100432"));

        add(cards, covincraft("100437"));

        add(cards, darksight("100498"));

        add(cards, theDeadliestSin("100505"));

        add(cards, CardBuilder.create("102219")
                .name("Deep Ecology")
                .type("Reaction")
                .sect(Sect.ANARCH)
                .disciplines("ani for pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Deep Ecology"))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Deep Ecology"))
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    s.set(Attributes.LOCKED, false);
                                })))
                        .usableByLockedMinion()
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isLocked(), hasRawBlood(1)))));

        add(cards, CardBuilder.create("100518")
                .name("Deflection")
                .type("Reaction")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argument(StandardGameActions.bleedRedirectTargetArgument()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(false)))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, CardBuilder.create("100519")
                .name("Delaying Tactics")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> {
                                            ref.set("delayingTacticsCancel", true);
                                            ref.cancel(effect.subject()
                                                    .flatMap(s -> s.optionalId(Attributes.CONTROLLER))
                                                    .orElse(null));
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                hasActivePoliticalReferendum(),
                                isPollingReferendum()))));

        add(cards, detectAuthority("100532"));

        add(cards, determine("100534"));

        add(cards, diabolicLure("100542"));

        add(cards, CardBuilder.create("102353")
                .name("Dogged Pursuit")
                .type("Reaction")
                .clan("Ravnos")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                .resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS,
                                        (game, action, effect) -> StandardGameActions.applyDoggedPursuitResolution(
                                                game, action, effect, false))))
                        .usableByLockedMinion()
                        .assignable(allOf(vampireWith("ani"), hasClan("Ravnos")))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock)
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                .resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS,
                                        (game, action, effect) -> StandardGameActions.applyDoggedPursuitResolution(
                                                game, action, effect, true))))
                        .usableByLockedMinion()
                        .assignable(allOf(vampireWithSuperior("ani"), hasClan("Ravnos")))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock)
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.DOGGED_PURSUIT_INTERCEPT)
                        .name("Dogged Pursuit: Burn for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Dogged Pursuit")
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .map(game::getView)
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && Optional.of(subject.id()).equals(provider.attachedToId()))));

        add(cards, dreadGaze("100586"));

        add(cards, CardBuilder.create("100598")
                .name("Eagle's Sight")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eagle's Sight"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .ignoresBlockingRestrictions())
                        .assignable(vampireWithSuperior("aus"))
                        .usable(canDeclareCrossTableBlock())));

        add(cards, earsOfTheHare("100599"));

        add(cards, ecstasy("100610"));

        add(cards, CardBuilder.create("100618")
                .name("Elder Intervention")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Elder Intervention"))
                        .delayReplacementAfterAction()
                        .assignable(isVampire())
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                canGainIntercept(),
                                isBleedAction(),
                                isDirectedAtController(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> !a.hasPlayedReaction(subject.id(), "101343"))
                                        .orElse(false)))));

        add(cards, elderKindredNetwork("100619"));

        add(cards, elderMichaelissHold("100621"));

        add(cards, eludingTheArmsOfMorpheus("100628"));
    }

    /**
     * Registers part 2 of ReactionCardsAtoK (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, emboldenedCouncilor("102379"));

        add(cards, CardBuilder.create("100644")
                .name("Enhanced Senses")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Enhanced Senses"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Enhanced Senses"))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("102319")
                .name("Ensnare a Beast")
                .type("Reaction")
                .path("Caine")
                .disciplines("ani cel")
                .combatEffect(CombatEffectDefinition.builder("102319:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .costModifier(context -> {
                            if (context == null || context.game() == null || context.payingMinion() == null
                                    || context.card() == null || context.actionType() != GameActionType.COMBAT) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            Optional<GameActionView> currentGa = context.game().view().currentGameAction()
                                    .filter(ga -> ga.definition().type() == GameActionType.COMBAT);
                            boolean isStrikeMode = currentGa.isPresent()
                                    ? currentGa.get().definition().combatEffectDefinition()
                                            .flatMap(CombatEffectDefinition::strikeDefinition)
                                            .isPresent()
                                    : context.card().definedCombatEffectDefinitions().stream()
                                            .anyMatch(d -> d.strikeDefinition().isPresent());
                            if (!isStrikeMode) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean affected = context.game().view().currentCombat()
                                    .map(c -> c.attachedEffects().stream().anyMatch(e ->
                                            "102319:combat".equals(e.definition().id())
                                                    && Optional.of(context.payingMinion().id()).equals(e.subjectId())))
                                    .orElse(false);
                            return affected ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast"))
                        .assignable(allOf(vampireWith("ani"), hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast"))
                        .assignable(allOf(vampireWith("cel"), hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast")
                                .carryoversRequireSubjectBlock()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "102319:combat")))
                        .assignable(allOf(vampireWithSuperior("ani"), hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast")
                                .carryoversRequireSubjectBlock()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "102319:combat")))
                        .assignable(allOf(vampireWithSuperior("cel"), hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, extortion("100675"));

        add(cards, CardBuilder.create("100680")
                .name("Eyes of Argus")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Eyes of Argus"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject())
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(
                                isReady(),
                                isLocked(),
                                not(isAwakeForCurrentAction()),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, eyesOfTheBeast("100683"));

        add(cards, eyesOfTheDead("100684"));

        add(cards, eyesOfTheNight("100685"));

        add(cards, CardBuilder.create("102222")
                .name("Eyes of the Wild")
                .type("Reaction")
                .clan("Gangrel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                .resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS,
                                        (game, action, effect) -> {
                                            boolean blockedByThis = effect.subjectId()
                                                    .map(action::hasMinionBlocked)
                                                    .orElse(false);
                                            if (!blockedByThis) {
                                                effect.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                            }
                                        })))
                        .usableByLockedMinion()
                        .assignable(vampireOfClan("Gangrel"))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock)));

        add(cards, faerieWards("100690"));

        add(cards, CardBuilder.create("100694")
                .name("Falcon's Eye")
                .type("Reaction")
                .disciplines("spi ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Falcon's Eye")
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyToReact(), hasRawBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Falcon's Eye"))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .ignoresBlockingRestrictions())
                        .assignable(vampireWithSuperior("spi"))
                        .usable(canDeclareCrossTableBlock())));

        add(cards, familialBond("100699"));

        add(cards, fastReaction("100705"));

        add(cards, fillip("100729"));

        add(cards, finalLoosening("100730"));

        add(cards, folderol("100755"));

        add(cards, followTheBlood("100757"));

        add(cards, CardBuilder.create("100760")
                .name("Forced Awakening")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject()
                                .onPreResolution((game, action, effect) -> {
                                    boolean blockedBySubject = effect.optionalBoolean("blockedAfterAttach", false)
                                            || (action.outcome().orElse(null) == ActionOutcome.BLOCKED
                                            && effect.subjectId().equals(action.blockingMinionId()));
                                    if (!blockedBySubject) {
                                        effect.subject().ifPresent(subject -> StandardGameActions.payBlood(subject, 1));
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                isLocked(),
                                not(isAwakeForCurrentAction()),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("100762")
                .name("Forced Vigilance")
                .type("Reaction")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .usableByLockedMinion()
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .usableByLockedMinion()
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1), isDirectedAtController()))));

        add(cards, foulBlood("100778"));

        add(cards, friendOfMine("100792"));

        add(cards, funeralWake("100797"));

        add(cards, gestalt("100815"));

        add(cards, glareOfLies("100835"));

        add(cards, CardBuilder.create("100863")
                .name("Guard Dogs")
                .type("Reaction")
                .disciplines("ani")
                .combatEffect(CombatEffectDefinition.builder("100863:maneuver")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .usableByLockedMinion()
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "100863:maneuver")))
                        .usableByLockedMinion()
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController()))));

        add(cards, guardianVigil("100868"));

        add(cards, hardCase("100887"));

        add(cards, hideTheHeart("100920"));

        add(cards, ignisFatuus("100948"));

        add(cards, immaculateVitae("100957"));

        add(cards, CardBuilder.create("100995")
                .name("Instinctive Reaction")
                .type("Reaction")
                .disciplines("ani")
                .combatEffect(CombatEffectDefinition.builder("100995:maneuver")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Instinctive Reaction"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyToReact(), isPredatorActing(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Instinctive Reaction")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "100995:maneuver")))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReadyToReact(), isPredatorActing(), canGainIntercept()))));

        add(cards, internalRecursion("100998"));

        add(cards, ironHeart("101009"));

        add(cards, irregularProtocol("101010"));

        add(cards, keepItSimple("101038"));
    }

    /**
     * Registers part 3 of ReactionCardsAtoK (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, kindredCoercion("101049"));

        add(cards, kingsFavor("101058"));
    }

    private static final String KERRIE_CARD_ID = "101040";

    private static void applyDiabolicLurePact(Game game, ActionView action, boolean burnControllerPool) {
        View actor = action.actingMinion();
        int counters = actor.optionalInteger(Attributes.PACT_COUNTERS, 0) + 4;
        int threshold = ReactionCardHelpers.capacityOrCostOf(game, actor);
        if (counters >= threshold) {
            actor.set(Attributes.PACT_COUNTERS, 0);
            actor.set(Card.INFERNAL, "true");
        } else {
            actor.set(Attributes.PACT_COUNTERS, counters);
        }
        if (burnControllerPool) {
            ReactionCardHelpers.burnPool(game, game.view().player(actor.controllerId()), 1);
        }
    }

    /**
     * Builds {@code Army of Apparitions} ({@code 100092}): usable locked; {@code [chi]} polling
     * step +3 votes; {@code [CHI]} when ally or younger vampire performs action directed at a
     * minion you control, burn 2 blood to make action fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder armyOfApparitions(String id) {
        BiPredicate<Game, View> directedAtControlledMinionByAllyOrYounger = (game, s) -> game.view().currentAction()
                .filter(ActionView::isDirected)
                .filter(a -> {
                    View actor = a.actingMinion();
                    return isAlly().test(game, actor)
                            || (isVampire().test(game, actor)
                            && actor.integerValue(Attributes.CAPACITY, 0).value()
                            < s.integerValue(Attributes.CAPACITY, 0).value());
                })
                .flatMap(ActionView::targetMinion)
                .map(t -> s.controllerId().equals(t.controllerId()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Army of Apparitions")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 3, "+3 votes from Army of Apparitions"))
                        .usableByLockedMinion()
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2));
                                    action.failFromEffect();
                                }))
                        .usableByLockedMinion()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), hasRawBlood(2),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                directedAtControlledMinionByAllyOrYounger)));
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

    /**
     * Builds {@code Aversion} ({@code 100118}): 1 blood; {@code [cel]} reduce bleed against you by
     * 1; {@code [val]} burn X pool to reduce bleed against you by 2X+1; {@code [VAL]} attach to
     * acting minion (-1 bleed when bleeding controller; any minion may burn as +1 stealth Ⓓ).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder aversion(String id) {
        return CardBuilder.create(id)
                .name("Aversion")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("val cel")
                .bloodCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        UUID attachedHost = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                        UUID actorId = action.actingMinionId();
                        return attachedHost != null && attachedHost.equals(actorId)
                                && Objects.equals(provider.controllerId(), action.effectiveTargetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 bleed from Aversion");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Aversion"))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                    PlayerView ctrl = game.view().player(ctrlId);
                                    int x = Math.min(ctrl.pool(), Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 0)));
                                    if (x > 0) {
                                        StandardGameActions.payPool(game, ctrl, x);
                                        net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
                                    }
                                    int reduction = 2 * x + 1;
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - reduction);
                                }))
                        .assignable(vampireWith("val"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController()))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> av.game().view().player(av.controllerId()).pool())
                                .unit("pool")
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, eff.effectPlayerId().orElse(eff.controllerId()));
                                                card.set(Attributes.ATTACHED_TO, actor.id());
                                                game.reconcile();
                                            });
                                }))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.bleedAmount() >= 1)
                                        .orElse(false))))
                .providedGameAction(burnPermanentDirectedAction(id + ":burn", "Burn Aversion", isMinion(), 1));
    }

    /**
     * Builds {@code Babble} ({@code 100122}): {@code [dem]} give another ready minion +1 intercept;
     * {@code [DEM]} not usable by blocking minion: lock this vampire to unlock another ready minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder babble(String id) {
        return CardBuilder.create(id)
                .name("Babble")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Babble")
                                .onAttach((game, action, eff) -> action.blockingMinionId()
                                        .ifPresent(bid -> eff.set(Attributes.TARGET_MINION, bid))))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReadyToReact(), canGrantIntercept(), not(isBlockingMinion()))))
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
                                .entityTypes(EntityType.MINION, EntityType.CARD)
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
                        .usable(allOf(isReadyAndUnlocked(), not(isBlockingMinion()), hasActiveAction(),
                                (game, s) -> game.views().anyMatch(v -> !s.id().equals(v.id())
                                        && isMinion().test(game, v)
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)))));
    }

    /**
     * Builds {@code Bind the Night-Walker} ({@code 100161}): requires a minion with a Kerrie
     * (usable locked); during an action directed at this minion or a card on them by a vampire
     * without Auspex, the action ends unsuccessfully (once per turn per minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bindTheNightWalker(String id) {
        return CardBuilder.create(id)
                .name("Bind the Night-Walker")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.markUsedThisTurn(id));
                                    action.endImmediatelyWithNra();
                                }))
                        .usableByLockedMinion()
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasActiveAction(),
                                (game, subject) -> subject != null
                                        && !subject.isUsedThisTurn(id)
                                        && ReactionCardHelpers.hasAttachedCardId(subject, KERRIE_CARD_ID)
                                        && isDirectedAtMinionOrAttached(game, subject)
                                        && game.view().currentAction()
                                        .map(ActionView::actingMinion)
                                        .map(actor -> isVampire().test(game, actor)
                                                && !hasActualDiscipline("aus").test(game, actor))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Black Sunrise} ({@code 100171}): locked vampire only; {@code [qui]} directed
     * at you/your card: unlock and attempt to block; {@code [QUI]} unlock and attempt to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackSunrise(String id) {
        return CardBuilder.create(id)
                .name("Black Sunrise")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ReactionCardHelpers.unlockAndAttemptBlockEffect())
                        .usableByLockedMinion()
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isDirectedAtController(), StandardGameActions::canMinionAttemptUnlockBlock)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ReactionCardHelpers.unlockAndAttemptBlockEffect())
                        .usableByLockedMinion()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock));
    }

    /**
     * Builds {@code Bloodstorm of Chorazin} ({@code 100224}): Baali (burn option); when this
     * Baali blocks an ally or younger vampire (before block resolution), lock this Baali, inflict
     * 1 unpreventable damage on acting minion and each retainer on acting minion, and end action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodstormOfChorazin(String id) {
        return CardBuilder.create(id)
                .name("Bloodstorm of Chorazin")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    View actor = action.actingMinion();
                                    LibraryCardSupport.applyUnpreventableDamage(game, actor, 1);
                                    for (View att : List.copyOf(actor.attachedViews())) {
                                        if (att.isInPlay() && !att.isContested()
                                                && att.optionalCard().map(c -> hasCardType(c, "Retainer")).orElse(false)) {
                                            int life = att.optionalInteger(Attributes.LIFE, 0);
                                            if (life <= 1) {
                                                StandardGameActions.burnPermanentToAshHeap(game, att);
                                            } else {
                                                att.set(Attributes.LIFE, life - 1);
                                            }
                                        }
                                    }
                                    action.endImmediatelyUnsuccessfully();
                                }))
                        .assignable(vampireOfClan("Baali"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger())));
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId, String actionName, BiPredicate<Game, View> actorFilter, int baseStealth) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .baseStealth(baseStealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested() && subject != null);
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedAction_Wave24(
            String actionId, String actionName, BiPredicate<Game, View> actorFilter, int baseStealth) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .baseStealth(baseStealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.PROVIDER)
                                .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested() && subject != null);
    }

    /**
     * Builds {@code Burnt Offerings} ({@code 100272}): cost 1; {@code [aus]} +1 intercept;
     * {@code [AUS]} if predator's minion successfully bleeds you, predator burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder burntOfferings(String id) {
        BiPredicate<Game, View> predatorSuccessfullyBledController = allOf(
                isBleedAction(),
                isDirectedAtController(),
                isPredatorActing(),
                LibraryCardSupport.isActionSucceeded(),
                (game, s) -> game.view().currentAction()
                        .map(a -> a.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1)
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Burnt Offerings")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
                        .usable(allOf(readyToReactWithBlood(1), predatorSuccessfullyBledController)));
    }

    /**
     * Builds {@code Camaraderie} ({@code 100283}): {@code [san]} reduce bleed against you by 1;
     * {@code [SAN]} if you control another ready unlocked Blood Brother of same circle, reduce
     * bleed against you by 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder camaraderie(String id) {
        BiPredicate<Game, View> hasOtherUnlockedSameCircleBB = (game, s) -> hasClan("Blood Brother").test(game, s)
                && game.views().anyMatch(v ->
                !s.id().equals(v.id())
                        && s.controllerId().equals(v.controllerId())
                        && isReady().test(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && hasClan("Blood Brother").test(game, v)
                        && ActionModifier.sameBloodBrotherCircleForSanguinus(s, v));
        return CardBuilder.create(id)
                .name("Camaraderie")
                .type(ReactionCardHelpers.REACTION_TYPE)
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

    private static BiPredicate<Game, View> canPlayFastReaction() {
        return (game, subject) -> game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isEmpty()
                && game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.END_OF_COMBAT
                        && c.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                        && !c.isCombatant(subject.id())
                        && c.defendingPlayerId().equals(subject.controllerId())
                        && c.isCombatantReadyAndStaying(c.actingMinionId()))
                .isPresent();
    }

    /**
     * Builds {@code Car Bomb} ({@code 100293}): Anarch, as action is announced: lock reacting
     * Anarch; if acting minion has a vehicle, burn vehicle, inflict 2 unpreventable damage, and
     * action fails; otherwise -1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder carBomb(String id) {
        return CardBuilder.create(id)
                .name("Car Bomb")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    View actor = action.actingMinion();
                                    List<View> vehicles = actor == null ? List.of() : actor.attachedViews().stream()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalCard()
                                                    .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                                                    .orElse(false))
                                            .toList();
                                    if (vehicles.size() == 1) {
                                        StandardGameActions.burnPermanentToAshHeap(game, vehicles.get(0));
                                        LibraryCardSupport.applyUnpreventableDamage(game, actor, 2);
                                        action.failFromEffect();
                                    } else if (vehicles.size() > 1) {
                                        UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                        StandardGameActions.openFollowUpPrompt(
                                                game, id + ":choose_vehicle", ctrlId, actor.id(), null, Map.of());
                                    } else {
                                        action.set(Attributes.STEALTH,
                                                action.optionalInteger(Attributes.STEALTH, 0) - 1);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":choose_vehicle")
                        .name("Car Bomb: Choose Vehicle to Burn")
                        .use()
                        .assignable(isMinion())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vehicle on the acting minion to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(actor -> actor.attachedViews().stream()
                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                .filter(v -> v.optionalCard()
                                                        .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                                                        .orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(v -> StandardGameActions.burnPermanentToAshHeap(game, v));
                            av.subject().ifPresent(actor -> LibraryCardSupport.applyUnpreventableDamage(game, actor, 2));
                            game.view().currentAction().ifPresent(ActionView::failFromEffect);
                        }));
    }

    /**
     * Builds {@code Cardinal Sin: Failure of Mission} ({@code 100295}): 2 blood, ready
     * Archbishop/Cardinal/Regent; when blocking a non-titled Sabbat vampire before block
     * resolution, attach to them (you keep control); other Methuselahs' Sabbat may enter combat
     * with them as a directed action, and any Sabbat may burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cardinalSinFailureOfMission(String id) {
        return CardBuilder.create(id)
                .name("Cardinal Sin: Failure of Mission")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    LibraryCardSupport.attachEffectCardTo(game, eff, actor,
                                            eff.effectPlayerId().orElse(eff.controllerId()));
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(readyToReactWithBlood(2), isBlockingMinion(),
                                ReactionCardHelpers.actingMinionMatches(allOf(vampireOfSect(Sect.SABBAT), isNonTitled())))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Cardinal Sin: Enter Combat")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    if (action.targetMinionId().isEmpty()) {
                                        View card = action.optionalId(Attributes.PROVIDER)
                                                .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                                .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                                .orElse(null);
                                        UUID hostId = card != null ? card.optionalId(Attributes.ATTACHED_TO).orElse(null) : null;
                                        if (hostId != null) {
                                            action.set(Attributes.TARGET_MINION, hostId);
                                        }
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedToId)
                                .ifPresent(hostId -> av.set(Attributes.TARGET_MINION, hostId)))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                                .map(host -> isReady().test(game, host)
                                        && !host.controllerId().equals(subject.controllerId()))
                                .orElse(false)))
                .providedGameAction(burnPermanentDirectedAction_Wave24(
                        id + ":burn", "Burn Cardinal Sin: Failure of Mission", vampireOfSect(Sect.SABBAT), 0));
    }

    /**
     * Builds {@code Cardinal Sin: Insubordination} ({@code 100296}): ready
     * Archbishop/Priscus/Cardinal/Regent (usable locked); after combat with a ready non-titled
     * Sabbat vampire, send that opposing vampire to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cardinalSinInsubordination(String id) {
        return CardBuilder.create(id)
                .name("Cardinal Sin: Insubordination")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .endOfCombat()
                        .usableByLockedMinion()
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.PRISCUS, Title.CARDINAL, Title.REGENT))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.END_OF_COMBAT
                                                && c.isCombatant(subject.id())
                                                && c.isCombatantReadyAndStaying(subject.id()))
                                        .flatMap(c -> LibraryCardSupport.findView_ReactionWave18(game, c.opposingMinionId(subject.id()))
                                                .filter(opp -> c.isCombatantReadyAndStaying(opp.id())))
                                        .map(opp -> isReady().test(game, opp)
                                                && vampireOfSect(Sect.SABBAT).test(game, opp)
                                                && isNonTitled().test(game, opp))
                                        .orElse(false)))
                        .evaluate((game, av) -> av.subject().ifPresent(subj ->
                                game.view().currentCombat()
                                        .flatMap(c -> LibraryCardSupport.findView_ReactionWave18(game, c.opposingMinionId(subj.id())))
                                        .ifPresent(opp -> ReactionCardHelpers.sendToTorpor(game, opp)))));
    }

    /**
     * Builds {@code Conflict of Interests} ({@code 100404}): during a referendum, cancel votes and
     * ballots of a vampire belonging to the same clan as this reacting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder conflictOfInterests(String id) {
        return CardBuilder.create(id)
                .name("Conflict of Interests")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum())
                        .assignable(isMinion())
                        .usable(allOf(isReadyToReact(), LibraryCardSupport.referendumVotingWindow(),
                                (game, subject) -> !sameClanReadyVampires(game, subject).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> sameClanReadyVampires(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .ifPresent(tid -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                tid, "Conflict of Interests")))));
    }

    private static List<UUID> sameClanReadyVampires(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        String clan = subject.value(Attributes.CLAN, "").value();
        if (clan == null || clan.isBlank()) {
            clan = subject.optionalCard().map(c -> c.get(Card.CLAN)).orElse("");
        }
        if (clan == null || clan.isBlank()) {
            return List.of();
        }
        String resolvedClan = clan;
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && vampireOfClan(resolvedClan).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds {@code Confusion of the Eye} ({@code 100406}): {@code [obf]} reduce younger vampire's
     * or ally's bleed against you by 1; {@code [OBF]} during referendum before votes cast, acting
     * vampire cannot cast votes (and if referendum requires a titled vampire, referendum fails).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder confusionOfTheEye(String id) {
        return CardBuilder.create(id)
                .name("Confusion of the Eye")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Confusion of the Eye"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(),
                                ReactionCardHelpers.actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum().ifPresent(ref -> {
                                    UUID aid = action.actingMinionId();
                                    if (aid != null) {
                                        ref.cancelMinionVotesAndAbstain(aid, "Confusion of the Eye");
                                    }
                                    if (ReactionShard1StubHelpers.referendumRequiresTitledVampire(game, action)) {
                                        ref.failFromEffect();
                                    }
                                })))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(),
                                ReactionCardHelpers.beforeAnyVotesOrBallotsCast())));
    }

    /**
     * Builds {@code Coterie Tactics} ({@code 100432}): Reaction — choose another ready unlocked
     * vampire you control of the same sect; both attempt to block using the sum of their
     * intercept. If the block succeeds, both lock and you choose one to be the blocking vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder coterieTactics(String id) {
        return CardBuilder.create(id)
                .name("Coterie Tactics")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Coterie Tactics")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(partnerId -> {
                                            eff.set(Attributes.COTERIE_PARTNER_MINION, partnerId);
                                            action.set(Attributes.COTERIE_PARTNER_MINION, partnerId);
                                        }))
                                .onBlockedBeforeCombat(ReactionShard1StubHelpers::handleCoterieTacticsBlockedBeforeCombat))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready unlocked vampire of the same sect to co-block")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(subject -> ReactionShard1StubHelpers.eligibleCoteriePartners(av.game(), subject)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(ReactionShard1StubHelpers::canPlayCoterieTactics))
                .gameAction(ReactionShard1StubHelpers.coterieTacticsChooseBlockerAction());
    }

    /**
     * Builds {@code Covincraft} ({@code 100437}): Kiasyd; reduce bleed against you by 1, or during a
     * referendum gain 4 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder covincraft(String id) {
        return ReactionCardHelpers.reactionCard(id, "Covincraft", null, 0)
                .clan("Kiasyd")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Covincraft"))
                        .assignable(vampireOfClan("Kiasyd"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 4, "+4 votes from Covincraft"))
                        .assignable(vampireOfClan("Kiasyd"))
                        .usable(allOf(isReadyToReact(), LibraryCardSupport.referendumVotingWindow())));
    }

    /**
     * Builds {@code Darksight} ({@code 100498}): 1 blood; {@code [obt]} +1 intercept; {@code [OBT]}
     * +1 intercept and if this vampire blocks, attach to acting minion (-1 stealth when bleeding
     * controller; any minion can burn as +1 stealth action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder darksight(String id) {
        return CardBuilder.create(id)
                .name("Darksight")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("obt")
                .bloodCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        UUID attachedHost = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                        return attachedHost != null
                                && attachedHost.equals(action.actingMinionId())
                                && Objects.equals(provider.controllerId(), action.effectiveTargetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 stealth from Darksight");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Darksight"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Darksight")
                                .onBlockedBeforeCombat((game, action, eff) -> {
                                    if (eff.subjectId().equals(action.blockingMinionId())) {
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                                .filter(card -> card.region() == Region.ASH_HEAP)
                                                .ifPresent(card -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    card.set(Attributes.CONTROLLER, eff.effectPlayerId().orElse(eff.controllerId()));
                                                    card.set(Attributes.ATTACHED_TO, action.actingMinion().id());
                                                    game.reconcile();
                                                });
                                    }
                                }))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .providedGameAction(burnPermanentDirectedAction(id + ":burn", "Burn Darksight", isMinion(), 1));
    }

    /**
     * Builds {@code Detect Authority} ({@code 100532}): Anarch; {@code [ani]} directed at your
     * minion or location: action fails unless acting minion burns 2 blood; {@code [ser]} +1
     * intercept; {@code [tha]} reduce bleed against you by 2.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder detectAuthority(String id) {
        BiPredicate<Game, View> directedAtOwnMinionOrLoc = (game, s) -> game.view().currentAction()
                .filter(ActionView::isDirected)
                .map(a -> a.targetMinion().map(m -> s.controllerId().equals(m.controllerId())).orElse(false)
                        || a.optionalId(Attributes.TARGET_CARD)
                        .or(a::sourceCardId)
                        .filter(game::hasView)
                        .map(game::getView)
                        .map(c -> c.isInPlay()
                                && s.controllerId().equals(c.controllerId())
                                && c.optionalCard().map(card -> Boolean.parseBoolean(card.get(Card.LOCATION)))
                                .orElse(false))
                        .orElse(false))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Detect Authority")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("ani ser tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> ReactionShard1StubHelpers.triggerBurnOrFailChoice(
                                        game, action, ReactionShard1StubHelpers.DETECT_AUTHORITY_BURN_OR_FAIL, 2)))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                directedAtOwnMinionOrLoc)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Detect Authority"))
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Detect Authority"))
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(ReactionShard1StubHelpers.burnOrFailPromptAction(
                        ReactionShard1StubHelpers.DETECT_AUTHORITY_BURN_OR_FAIL,
                        "Detect Authority [ani]: Burn 2 Blood or Fail", 2));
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
    private static CardBuilder determine(String id) {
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
                                actingMinionMatches(isMonster()),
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
                        .reaction(ActionEffectDefinition.reaction())
                        .cancelWindow()
                        .assignable(imbuedWith("viz"))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayConviction(1),
                                ReactionCardsAtoK::isDetermineCancelTarget))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                String cardId = parent.provider()
                                        .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                                        .or(() -> parent.definition().cardId())
                                        .orElse(null);
                                parent.subject().ifPresent(actor -> {
                                    if (cardId != null) {
                                        String existing = actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
                                        if (existing.isBlank()) {
                                            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, cardId);
                                        } else if (!Arrays.asList(existing.split(",")).contains(cardId)) {
                                            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, existing + "," + cardId);
                                        }
                                    }
                                });
                            }
                            av.cancelParent();
                        }));
    }

    /**
     * Builds {@code Diabolic Lure} ({@code 100542}): {@code [aus]} reduce bleed against you by 1;
     * {@code [dai]} infernal vampire blocks before block resolution: put 4 pact counters on acting
     * minion (if {@code >=} capacity/cost, burn counters and make infernal); {@code [DAI]} same
     * plus acting minion's controller burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder diabolicLure(String id) {
        return CardBuilder.create(id)
                .name("Diabolic Lure")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("aus dai")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Diabolic Lure"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> applyDiabolicLurePact(game, action, false)))
                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> applyDiabolicLurePact(game, action, true)))
                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())));
    }

    /**
     * Builds {@code Dread Gaze} ({@code 100586}): during referendum,
     * {@code [pre]} +2 votes; {@code [PRE]} +4 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dreadGaze(String id) {
        return ReactionCardHelpers.reactionCard(id, "Dread Gaze", "pre", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 2, "+2 votes from Dread Gaze"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), LibraryCardSupport.referendumVotingWindow())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 4, "+4 votes from Dread Gaze"))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReadyToReact(), LibraryCardSupport.referendumVotingWindow())));
    }

    /**
     * Builds {@code Ears of the Hare} ({@code 100599}): {@code [pro]} burn 1 blood for +1 intercept;
     * {@code [spi]} +1 intercept; {@code [SPI]} +2 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder earsOfTheHare(String id) {
        return ReactionCardHelpers.reactionCard(id, "Ears of the Hare", "spi pro", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ears of the Hare")
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReadyToReact(), hasRawBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ears of the Hare"))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Ears of the Hare"))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Ecstasy} ({@code 100610}): {@code [ser]} reduce bleed against you by 1;
     * {@code [SER]} reduce bleed by 1, and if bleed resolves for 0 or less, acting minion burns 1 blood/life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ecstasy(String id) {
        BiPredicate<Game, View> notTargetingJohann = (game, subject) -> game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(actor -> actor.isContested()
                        || !"200712".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(true);
        return ReactionCardHelpers.reactionCard(id, "Ecstasy", "ser", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ecstasy"))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(), notTargetingJohann)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ecstasy")
                                .onSuccess((game, action, effect) -> {
                                    if (action.bleedAmount() <= 0) {
                                        StandardGameActions.payBlood(action.actingMinion(), 1);
                                    }
                                }))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(), notTargetingJohann)));
    }

    /**
     * Builds {@code Elder Kindred Network} ({@code 100619}): Ventrue, during a referendum before
     * any votes or ballots are cast; if the referendum fails, the calling Methuselah burns 1 pool
     * plus 1 additional pool per vote difference.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder elderKindredNetwork(String id) {
        return CardBuilder.create(id)
                .name("Elder Kindred Network")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Ventrue")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.FAILED) {
                                        int diff = Math.max(0, ref.effectiveVotesAgainst() - ref.effectiveVotesFor());
                                        int burn = 1 + diff;
                                        ReactionCardHelpers.burnPool(game, ref.callingPlayer(), burn);
                                    }
                                }))
                        .assignable(vampireOfClan("Ventrue"))
                        .usable(allOf(isReadyToReact(), ReactionCardHelpers.beforeAnyVotesOrBallotsCast())));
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
    private static CardBuilder elderMichaelissHold(String id) {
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
                                        chosenMod.moveTo(Region.REMOVED);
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

    private static List<View> eligibleCircleBloodBrothers(Game game, View reacting) {
        if (game == null || reacting == null || !hasClan("Blood Brother").test(game, reacting)) {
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
                .filter(v -> hasClan("Blood Brother").test(game, v))
                .filter(v -> net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(reacting, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .forEach(result::add);
        return result;
    }

    /**
     * Builds {@code Eluding the Arms of Morpheus} ({@code 100628}): cost 1, locked vampire only;
     * unlock and attempt to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eludingTheArmsOfMorpheus(String id) {
        return CardBuilder.create(id)
                .name("Eluding the Arms of Morpheus")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ReactionCardHelpers.unlockAndAttemptBlockEffect())
                        .usableByLockedMinion()
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock)));
    }

    /**
     * Builds {@code Emboldened Councilor} ({@code 102379}): requires Primogen; +1 intercept, or
     * locked Primogen unlocks and attempts to block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder emboldenedCouncilor(String id) {
        return ReactionCardHelpers.reactionCard(id, "Emboldened Councilor", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Emboldened Councilor"))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .usableByLockedMinion()
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock));
    }

    /**
     * Builds {@code Extortion} ({@code 100675}): 1 blood, usable locked by a vampire who blocked;
     * {@code [ser]} attach to acting minion (must burn +1 blood to unlock; burn Edge to burn all
     * Extortion); {@code [SER]} put in play under acting minion's controller (mandatory unlock
     * burn 1 pool; burn Edge to burn all Extortion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder extortion(String id) {
        return CardBuilder.create(id)
                .name("Extortion")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    LibraryCardSupport.attachEffectCardTo(game, eff, actor, actor.controllerId());
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .ifPresent(c -> c.set(Attributes.OPTION, "INF"));
                                }))
                        .usableByLockedMinion()
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, eff) -> {
                                    UUID targetCtrl = action.actingPlayerId();
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, targetCtrl);
                                                card.set(Attributes.ATTACHED_TO, targetCtrl);
                                                card.set(Attributes.OPTION, "SUP");
                                                game.reconcile();
                                            });
                                }))
                        .usableByLockedMinion()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_tax")
                        .name("Extortion: Unlock Phase Penalty")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                                (game, s) -> game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.isUsedThisTurn() || subject == null) {
                                return false;
                            }
                            String mode = provider.optionalString(Attributes.OPTION).orElse("INF");
                            if ("SUP".equals(mode)) {
                                return subject.id().equals(provider.controllerId());
                            }
                            return provider.optionalId(Attributes.ATTACHED_TO)
                                    .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                                    .map(host -> host.isInPlay()
                                            && subject.id().equals(host.controllerId())
                                            && host.optionalBoolean("unlockedNormallyThisTurn", false))
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            provider.markUsedThisTurn();
                            String mode = provider.optionalString(Attributes.OPTION).orElse("INF");
                            if ("SUP".equals(mode)) {
                                ReactionCardHelpers.burnPool(game, game.view().player(provider.controllerId()), 1);
                            } else {
                                provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                                        .ifPresent(host -> {
                                            if (isVampire().test(game, host)
                                                    && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(host, 1);
                                            } else {
                                                host.set(Attributes.LOCKED, true);
                                            }
                                        });
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Extortion: Burn The Edge to Burn All Extortion")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(effectiveExtortionController(game, provider))
                                && subject.id().equals(game.view().edgeHolderId().orElse(null)))
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            List<View> toBurn = game.views()
                                    .filter(v -> v.isInPlay()
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                            && ctrlId.equals(effectiveExtortionController(game, v)))
                                    .toList();
                            for (View ext : toBurn) {
                                StandardGameActions.burnPermanentToAshHeap(game, ext);
                            }
                        }));
    }

    private static UUID effectiveExtortionController(Game game, View provider) {
        if ("SUP".equals(provider.optionalString(Attributes.OPTION).orElse("INF"))) {
            return provider.controllerId();
        }
        return provider.optionalId(Attributes.ATTACHED_TO)
                .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                .map(View::controllerId)
                .orElse(provider.controllerId());
    }

    /**
     * Builds {@code Eyes of the Beast} ({@code 100683}): {@code [pro]} +1 intercept and attach to
     * self (-1 stealth, burn during discard phase); {@code [PRO]} as above with 1 optional maneuver
     * round 1 if this vampire blocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eyesOfTheBeast(String id) {
        String manId = id + ":maneuver";
        return CardBuilder.create(id)
                .name("Eyes of the Beast")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, manId)))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Eyes of the Dead} ({@code 100684}): when blocking a diablerie against one of your
     * vampires, {@code [nec]} +1 intercept; {@code [NEC]} +2 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eyesOfTheDead(String id) {
        BiPredicate<Game, View> diablerieAgainstController = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.DIABLERIE)
                .flatMap(ActionView::targetMinion)
                .filter(victim -> subject.controllerId().equals(victim.controllerId()))
                .isPresent();
        return ReactionCardHelpers.reactionCard(id, "Eyes of the Dead", "nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Dead"))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), diablerieAgainstController)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Eyes of the Dead"))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), diablerieAgainstController)));
    }

    /**
     * Builds {@code Eyes of the Night} ({@code 100685}): {@code [obt]} +1 intercept;
     * {@code [OBT]} +1 intercept + optional maneuver or press in resulting combat if blocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eyesOfTheNight(String id) {
        return ReactionCardHelpers.reactionCard(id, "Eyes of the Night", "obt", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver_or_press")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Night"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Night")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver_or_press")))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

    /**
     * Builds {@code Faerie Wards} ({@code 100690}): 2 blood, ally or younger vampire taking action
     * directed at you or your card: {@code [aus]} +2 intercept; {@code [myt]} action fails & lock
     * reacting vampire; {@code [MYT]} also acting minion skips next unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder faerieWards(String id) {
        return CardBuilder.create(id)
                .name("Faerie Wards")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("myt aus")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Faerie Wards"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(2), canGainIntercept(),
                                isDirectedAtController(), ReactionCardHelpers.actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyToReact(), canPayBlood(2),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                isDirectedAtController(), ReactionCardHelpers.actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReadyToReact(), canPayBlood(2),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                isDirectedAtController(), ReactionCardHelpers.actingMinionIsAllyOrYounger())));
    }

    /**
     * Builds {@code Familial Bond} ({@code 100699}): 1 blood, Laibon; on action directed at
     * another Laibon you control or bleed against you: +1 intercept; if block fails actor may make
     * action fail; if the action succeeds, this Laibon may lock after resolution to enter combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder familialBond(String id) {
        return CardBuilder.create(id)
                .name("Familial Bond")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Familial Bond")
                                .onSuccess(ReactionShard1StubHelpers::maybePromptFamilialBondOptInCombat))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(),
                                (game, subject) -> isBleedAction().and(isDirectedAtController()).test(game, subject)
                                        || isDirectedAtOtherControlledLaibon(game, subject))))
                .gameAction(ReactionShard1StubHelpers.familialBondFailChoiceAction())
                .gameAction(ReactionShard1StubHelpers.familialBondOptInCombatAction());
    }

    /**
     * Builds {@code Fast Reaction} ({@code 100705}): after a combat between another blocking
     * minion you control and the acting minion: {@code [aus]} lock this vampire and enter combat
     * with the acting minion (acting minion cannot strike round 1); {@code [AUS]} as above with an
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fastReaction(String id) {
        return CardBuilder.create(id)
                .name("Fast Reaction")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("aus")
                .combatEffect(CombatEffectDefinition.builder(id + ":no_strike_r1")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                candidate.kind() != StrikeKind.NONE
                                        && combat.round() == 1
                                        && eff.subjectId().map(striker.id()::equals).orElse(false)
                                        ? Optional.of("Fast Reaction forbids striking in round 1")
                                        : Optional.empty())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .endOfCombat()
                        .assignable(vampireWith("aus"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyToReact(), canPlayFastReaction()))
                        .evaluate((game, av) -> ReactionShard1StubHelpers.queueFastReactionCombat(game, av, id, false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .endOfCombat()
                        .assignable(vampireWithSuperior("aus"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyToReact(), canPlayFastReaction()))
                        .evaluate((game, av) -> ReactionShard1StubHelpers.queueFastReactionCombat(game, av, id, true)));
    }

    /**
     * Builds {@code Fillip} ({@code 100729}): vampire (usable by locked vampire), once per turn:
     * chosen younger locked vampire you control can play reactions and block as though unlocked
     * this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fillip(String id) {
        return CardBuilder.create(id)
                .name("Fillip")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                        .ifPresent(s -> s.markUsedThisTurn("fillip:" + id))))
                        .assignable(isVampire())
                        .usable(allOf(isReady(),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM)),
                                (game, subject) -> !subject.isUsedThisTurn("fillip:" + id)
                                        && game.view().currentAction()
                                                .map(a -> !a.hasPlayedReaction(subject.id(), id))
                                                .orElse(true)
                                        && game.views().anyMatch(v -> Objects.equals(subject.controllerId(), v.controllerId())
                                        && isReady().test(game, v)
                                        && isLocked().test(game, v)
                                        && LibraryCardSupport.isYoungerVampire(game, v, subject))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View subj = av.subject().orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && isLocked().test(av.game(), v)
                                                    && subj != null && LibraryCardSupport.isYoungerVampire(av.game(), v, subj))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()));
    }

    /**
     * Builds {@code Final Loosening} ({@code 100730}): Anarch: {@code [dem]} polling step +4
     * votes; {@code [for]} if ally is acting, action fails, ally takes 1 preventable environmental
     * damage, and lock this Anarch; {@code [aus]} if acting vampire would gain 1+ blood, instead
     * acting vampire and this reacting Anarch each gain 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder finalLoosening(String id) {
        BiPredicate<Game, View> actingVampireWouldGainBlood = allOf(
                inActionState(ActionState.BLOCKS_DECLINED),
                ReactionCardHelpers.actingMinionMatches(isVampire()),
                (game, subject) -> game.view().currentAction()
                        .map(a -> a.actionKind() == ActionKind.HUNT && a.huntAmount() >= 1)
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Final Loosening")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("aus dem for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 4, "+4 votes from Final Loosening"))
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), isPollingReferendum())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    View sourceCard = eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .orElse(null);
                                    ReactionShard1StubHelpers.applyPreventableEnvironmentalDamage(
                                            game, sourceCard, action.actingMinion(), 1);
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                ReactionCardHelpers.actingMinionMatches(isAlly()))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(ReactionShard1StubHelpers::applyFinalLooseningAus)
                                .onSuccess(ReactionShard1StubHelpers::resolveFinalLooseningAusOnSuccess))
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), actingVampireWouldGainBlood)));
    }

    /**
     * Builds {@code Folderol} ({@code 100755}): {@code [aus]} burn 1 blood to reduce bleed against you by 1;
     * {@code [myt]} reduce bleed against you by 1; {@code [MYT]} reduce bleed against any Methuselah by 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder folderol(String id) {
        return ReactionCardHelpers.reactionCard(id, "Folderol", "myt aus", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Folderol")
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), hasRawBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Folderol"))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Folderol"))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReadyToReact(), isBleedAction())));
    }

    /**
     * Builds {@code Follow the Blood} ({@code 100757}): Black Hand; when a hunt action succeeds,
     * lock this Black Hand vampire to enter combat with the acting vampire (with an optional
     * maneuver or press).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder followTheBlood(String id) {
        return CardBuilder.create(id)
                .name("Follow the Blood")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .combatEffect(CombatEffectDefinition.builder(id + ":man_or_press")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion();
                                    if (reactor != null && actor != null && isReady().test(game, actor)) {
                                        reactor.set(Attributes.LOCKED, true);
                                        LibraryCardSupport.queueStandaloneCombat(game, reactor.id(), actor.id());
                                        LibraryCardSupport.enqueueCombatEffectForNextCombat(
                                                game, reactor.id(), id + ":man_or_press");
                                    }
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyToReact(), isHuntAction(), LibraryCardSupport.isActionSucceeded(),
                                ReactionCardHelpers.actingMinionMatches(allOf(isVampire(), isReady())))));
    }

    /**
     * Builds {@code Foul Blood} ({@code 100778}): 1 blood; when a vampire would successfully hunt:
     * {@code [qui]} lock reacting vampire, -1 hunt, and 1 unpreventable environmental damage after
     * resolution; {@code [QUI]} same without locking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder foulBlood(String id) {
        BiPredicate<Game, View> vampireWouldSuccessfullyHunt = allOf(
                isHuntAction(),
                inActionState(ActionState.BLOCKS_DECLINED),
                ReactionCardHelpers.actingMinionMatches(isVampire()),
                (game, s) -> game.view().currentAction()
                        .map(a -> a.huntAmount() >= 1)
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Foul Blood")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.HUNT_AMOUNT, -1, "-1 hunt from Foul Blood")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, true)))
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    LibraryCardSupport.applyUnpreventableDamage(game, actor, 1);
                                }))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyToReactWithBlood(1), vampireWouldSuccessfullyHunt)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.HUNT_AMOUNT, -1, "-1 hunt from Foul Blood")
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    LibraryCardSupport.applyUnpreventableDamage(game, actor, 1);
                                }))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(readyToReactWithBlood(1), vampireWouldSuccessfullyHunt)));
    }

    /**
     * Builds {@code Friend of Mine} ({@code 100792}): Anarch, cost 1; {@code [for]} reduce bleed
     * against you by 2; {@code [nec]} +1 intercept; {@code [obt]} after a vampire successfully
     * bleeds you, acting vampire burns 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder friendOfMine(String id) {
        BiPredicate<Game, View> vampBledYou = (game, s) -> isBleedAction().test(game, s)
                && isDirectedAtController().test(game, s)
                && game.view().currentAction()
                .filter(a -> a.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1)
                .map(ActionView::actingMinion)
                .map(actor -> isVampire().test(game, actor))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Friend of Mine")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    LibraryCardSupport.burnUpToBlood(actor, 2);
                                }))
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyToReactWithBlood(1), LibraryCardSupport.isActionSucceeded(), vampBledYou)));
    }

    /**
     * Builds {@code Funeral Wake} ({@code 100797}): cost 1, usable locked; {@code [nec]} unlock a
     * mummy, wraith, or zombie ally you control; {@code [NEC]} unlock up to 2.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder funeralWake(String id) {
        return CardBuilder.create(id)
                .name("Funeral Wake")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(a -> a.set(Attributes.LOCKED, false))))
                        .usableByLockedMinion()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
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
                        .usableByLockedMinion()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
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
     * Builds {@code Gestalt} ({@code 100815}): {@code [san]} Reaction — choose X ready Blood
     * Brothers you control in the same circle (including this vampire); each burns 1 blood.
     * {@code [san]} +X intercept; {@code [SAN]} +X intercept and this vampire may play cards
     * using all chosen Blood Brothers' disciplines for the remainder of the action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gestalt(String id) {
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

    private static GameActionDefinitionBuilder gestaltAction(
            String defId, String name, boolean superior, AttributeEffect dynamicIntercept) {
        ActionEffectDefinition.Builder effBuilder = ActionEffectDefinition.reaction()
                .attributeEffect(dynamicIntercept)
                .onAttach((game, action, eff) -> ReactionShard1StubHelpers.applyGestaltOnAttach(game, eff, superior));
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
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .description("Choose ready Blood Brothers in the same circle to burn 1 blood each")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 20)
                        .maxSelections(av -> av.subject()
                                .map(s -> Math.max(1, eligibleCircleBloodBrothers(av.game(), s).size()))
                                .orElse(1))
                        .candidates(av -> av.subject()
                                .map(s -> eligibleCircleBloodBrothers(av.game(), s).stream().map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .assignable(superior ? vampireWithSuperior("san") : vampireWith("san"))
                .usable(allOf(
                        isReadyToReact(),
                        canGainIntercept(),
                        (game, subject) -> subject != null
                                && !eligibleCircleBloodBrothers(game, subject).isEmpty()));
    }

    /**
     * Builds {@code Glare of Lies} ({@code 100835}): when a minion is bleeding you:
     * {@code [aus][obe]} look at acting controller's hand; {@code [AUS][OBE]} also reduce bleed by
     * 1 for each Action Modifier card in their hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder glareOfLies(String id) {
        return CardBuilder.create(id)
                .name("Glare of Lies")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("aus obe")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    UUID viewerId = eff.effectPlayerId().orElse(eff.controllerId());
                                    action.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                                    action.set(Attributes.PRIVATE_PEEK_HAND_TARGET, action.actingPlayerId());
                                }))
                        .assignable(vampireWithAll("aus", "obe"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    UUID viewerId = eff.effectPlayerId().orElse(eff.controllerId());
                                    action.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                                    action.set(Attributes.PRIVATE_PEEK_HAND_TARGET, action.actingPlayerId());
                                    PlayerView actorCtrl = game.view().player(action.actingPlayerId());
                                    int modsInHand = (int) actorCtrl.hand().stream()
                                            .filter(c -> c.optionalCard()
                                                    .map(card -> hasCardType(card, "Action Modifier"))
                                                    .orElse(false))
                                            .count();
                                    if (modsInHand > 0) {
                                        action.set(Attributes.BLEED_AMOUNT,
                                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - modsInHand);
                                    }
                                }))
                        .assignable(vampireWithAllSuperior("aus", "obe"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Guardian Vigil} ({@code 100868}): Anarch: {@code [aus]} +1 intercept;
     * {@code [cel]} 1 optional maneuver during resulting combat if blocked; {@code [for]} does not
     * lock for blocking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder guardianVigil(String id) {
        String manId = id + ":man";
        return CardBuilder.create(id)
                .name("Guardian Vigil")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("aus cel for")
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .evenIfNotNeeded()
                                .onAttach((game, action, eff) -> {
                                    if (eff.effectDisciplines().contains("aus")) {
                                        eff.set(Attributes.PERSISTENT_ACTION_INTERCEPT, true);
                                    }
                                })
                                .conditionalDelta(Attributes.INTERCEPT, 1, "+1 intercept from Guardian Vigil",
                                        (game, action, eff) -> eff.effectDisciplines().contains("aus"))
                                .combatCarryovers((game, eff) -> eff.effectDisciplines().contains("cel")
                                        ? List.of(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, manId))
                                        : List.of())
                                .skipsBlockerLock((game, action, eff) -> eff.effectDisciplines().contains("for")
                                        && eff.subjectId().equals(action.blockingMinionId())))
                        .argument(OptionChoiceArgument.multiDiscipline("aus", "cel", "for"))
                        .assignable(allOf(
                                net.vekn.vtes.cards.CardRequirements.vampireWithAny("aus", "cel", "for"),
                                hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(),
                                anyOf(canDeclareBlock(),
                                        allOf(inActionState(ActionState.BLOCK_ATTEMPT), isBlockingMinion())))));
    }

    /**
     * Builds {@code Hard Case} ({@code 100887}): 1 blood; when blocking an ally or younger
     * vampire: {@code [for]} cancel the resulting combat; {@code [FOR]} as above and destroy a
     * weapon or vehicle on the acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hardCase(String id) {
        return CardBuilder.create(id)
                .name("Hard Case")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true)))
                        .assignable(vampireWith("for"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    Optional<UUID> chosenId = eff.optionalId(Attributes.TARGET_CARD);
                                    if (chosenId.isPresent() && game.hasView(chosenId.get())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, game.getView(chosenId.get()));
                                    } else {
                                        action.actingMinion().attachedViews().stream()
                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                .filter(ReactionCardsAtoK::isWeaponOrVehicle)
                                                .findFirst()
                                                .ifPresent(eq -> StandardGameActions.burnPermanentToAshHeap(game, eq));
                                    }
                                    action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a weapon or vehicle on the acting minion to destroy")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(0, 1)
                                .maxSelections(av -> av.game().view().currentAction()
                                        .map(ActionView::actingMinion)
                                        .map(actor -> actor.attachedViews().stream()
                                                .anyMatch(v -> v.isInPlay() && !v.isContested()
                                                        && isWeaponOrVehicle(v)) ? 1 : 0)
                                        .orElse(0))
                                .candidates(av -> av.game().view().currentAction()
                                        .map(ActionView::actingMinion)
                                        .map(actor -> actor.attachedViews().stream()
                                                .filter(v -> v.isInPlay() && !v.isContested())
                                                .filter(ReactionCardsAtoK::isWeaponOrVehicle)
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger())));
    }

    private static boolean hasCardType(Card c, String expectedType) {
        String type = c.get(Card.TYPE);
        return type != null && type.toLowerCase().contains(expectedType.toLowerCase());
    }

    /**
     * Builds {@code Hide the Heart} ({@code 100920}): {@code [aus]} reduce bleed against you by 1;
     * {@code [val]} once per action, action fails unless acting minion burns 1 blood; {@code [VAL]}
     * reduce bleed against you by 2 (or lock to reduce bleed against any Methuselah by 2).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hideTheHeart(String id) {
        return CardBuilder.create(id)
                .name("Hide the Heart")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("val aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Hide the Heart"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.markUsedThisTurn("hth:" + id);
                                    ReactionShard1StubHelpers.triggerBurnOrFailChoice(
                                            game, action, ReactionShard1StubHelpers.HIDE_THE_HEART_BURN_OR_FAIL, 1);
                                }))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReadyToReact(),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCKS_DECLINED),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> !a.isUsedThisTurn("hth:" + id))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Hide the Heart")
                                .onAttach((game, action, eff) -> {
                                    boolean targetedAtUs = Objects.equals(
                                            eff.effectPlayerId().orElse(eff.controllerId()),
                                            action.effectiveTargetPlayerId().orElse(null));
                                    if (!targetedAtUs) {
                                        eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                                .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyToReact(), isBleedAction(),
                                anyOf(isDirectedAtController(), isUnlocked()))))
                .gameAction(ReactionShard1StubHelpers.burnOrFailPromptAction(
                        ReactionShard1StubHelpers.HIDE_THE_HEART_BURN_OR_FAIL,
                        "Hide the Heart [val]: Burn 1 Blood or Fail", 1));
    }

    /**
     * Builds {@code Ignis Fatuus} ({@code 100948}): cost 1; {@code [chi]} acting minion gets -1
     * stealth until end of turn; {@code [CHI]} reduce a bleed against any Methuselah by 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ignisFatuus(String id) {
        return CardBuilder.create(id)
                .name("Ignis Fatuus")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null) {
                                        actor.set(Attributes.TURN_STEALTH_MODIFIER,
                                                actor.optionalInteger(Attributes.TURN_STEALTH_MODIFIER, 0) - 1);
                                    }
                                }))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyToReactWithBlood(1),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Ignis Fatuus"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction())));
    }

    /**
     * Builds {@code Immaculate Vitae} ({@code 100957}): 2 blood; when another Methuselah's vampire
     * successfully hunts: {@code [qui]} attach to them (cannot block this reacting vampire; burn if
     * enters torpor); {@code [QUI]} as above, and acting vampire gains 0 blood from the hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder immaculateVitae(String id) {
        BiPredicate<Game, View> opponentVampireSuccessfullyHunting = allOf(
                isHuntAction(),
                inActionState(ActionState.BLOCKS_DECLINED),
                ReactionCardHelpers.actingMinionMatches(isVampire()),
                (game, subject) -> game.view().currentAction()
                        .map(a -> !subject.controllerId().equals(a.actingPlayerId())
                                && a.huntAmount() >= 1)
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Immaculate Vitae")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("qui")
                .bloodCost(2)
                .actionModifier(ReactionShard1StubHelpers.immaculateVitaeActionModifier())
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .name("Immaculate Vitae: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> {
                            View provider = trigger.source(game).orElse(null);
                            if (provider != null && provider.isInPlay()) {
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(ReactionShard1StubHelpers::attachImmaculateVitaeOnAttach))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyToReactWithBlood(2), opponentVampireSuccessfullyHunting)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.PREVENT_HUNT_BLOOD_GAIN, true);
                                    ReactionShard1StubHelpers.attachImmaculateVitaeOnAttach(game, action, eff);
                                }))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(readyToReactWithBlood(2), opponentVampireSuccessfullyHunting)));
    }

    /**
     * Builds {@code Internal Recursion} ({@code 100998}): 1 blood; before block resolution:
     * {@code [pre]} carryover strike: combat ends (and unlock if acting minion is ally or younger);
     * {@code [tem]} set range on round 1; {@code [TEM]} acting minion does not unlock next unlock
     * phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder internalRecursion(String id) {
        return CardBuilder.create(id)
                .name("Internal Recursion")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("pre tem")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":sce")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    View opponent = LibraryCardSupport.findView_ReactionWave18(
                                            game, combat.opposingMinionId(striker.id())).orElse(null);
                                    if (opponent != null && (isAlly().test(game, opponent)
                                            || LibraryCardSupport.isYoungerVampire(game, opponent, striker))) {
                                        striker.set(Attributes.LOCKED, false);
                                    }
                                })
                                .build())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(id + ":range")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .initialUses(1)
                        .onAttach((game, combat, eff) -> {
                            if (combat.round() != 1 || combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)) {
                                return;
                            }
                            eff.subject().ifPresent(blocker -> StandardGameActions.openFollowUpPrompt(
                                    game,
                                    ReactionShard1StubHelpers.INTERNAL_RECURSION_CHOOSE_RANGE,
                                    blocker.controllerId(),
                                    blocker.id(),
                                    null,
                                    Map.of()));
                        })
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":sce")))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":range")))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())))
                .gameAction(ReactionShard1StubHelpers.internalRecursionChooseRangeAction());
    }

    /**
     * Builds {@code Iron Heart} ({@code 101009}): 1 blood; {@code [pot][pre]} cancel an action
     * modifier requiring {@code [pre]} as played; {@code [POT][PRE]} cancel an action modifier
     * requiring {@code [dom]} as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ironHeart(String id) {
        return CardBuilder.create(id)
                .name("Iron Heart")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .cancelWindow()
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(allOf(readyToReactWithBlood(1),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("pre"))))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .cancelWindow()
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(readyToReactWithBlood(1),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("dom"))))
                        .evaluate((game, av) -> av.cancelParent()));
    }

    /**
     * Builds {@code Irregular Protocol} ({@code 101010}): 1 blood; during a referendum, lock
     * reacting vampire to force acting vampire to abstain.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder irregularProtocol(String id) {
        return CardBuilder.create(id)
                .name("Irregular Protocol")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    UUID aid = action.actingMinionId();
                                    if (aid != null) {
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        aid, "Irregular Protocol"));
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                isPoliticalAction(),
                                ReactionCardHelpers.actingMinionMatches(isVampire()),
                                LibraryCardSupport.referendumVotingWindow())));
    }

    private static boolean isDetermineCancelTarget(Game game, View imbued) {
        if (game == null || imbued == null) {
            return false;
        }
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || parent.actionType() != GameActionType.ACTION) {
            return false;
        }
        // Must be an Action card played from hand (in Region.AS_IS_PLAYED), not cardless/in-play actions.
        boolean isActionCardFromHand = parent.provider()
                .filter(p -> p.type() == EntityType.CARD
                        && p.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED)
                .flatMap(View::optionalCard)
                .map(c -> {
                    String type = c.get(Card.TYPE);
                    if (type == null || type.isBlank()) {
                        return false;
                    }
                    for (String part : type.split("/")) {
                        if ("Action".equalsIgnoreCase(part.trim())) {
                            return true;
                        }
                    }
                    return false;
                })
                .orElse(false);
        if (!isActionCardFromHand) {
            return false;
        }
        View actor = parent.subject().orElse(null);
        if (actor == null || !isMonster().test(game, actor)) {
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

    private static boolean isDirectedAtMinionOrAttached(Game game, View subject) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || !action.isDirected()) {
            return false;
        }
        if (subject.id().equals(action.targetMinionId().orElse(null))) {
            return true;
        }
        UUID targetCardId = action.targetCardId().orElse(null);
        return targetCardId != null && subject.attachedViews().stream().anyMatch(v -> targetCardId.equals(v.id()));
    }

    private static boolean isDirectedAtOtherControlledLaibon(Game game, View subject) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        return action.targetMinion()
                .map(t -> !t.id().equals(subject.id())
                        && subject.controllerId().equals(t.controllerId())
                        && hasSect(Sect.LAIBON).test(game, t))
                .orElse(false);
    }

    private static boolean isWeaponOrVehicle(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE))
                        || c.weaponDefinition().isPresent()
                        || "Weapon".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    /**
     * Builds {@code Keep it Simple} ({@code 101038}): cost 1; reduce bleed against you by 1 for each
     * point of stealth the acting minion currently has.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder keepItSimple(String id) {
        return ReactionCardHelpers.reactionCard(id, "Keep it Simple", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> {
                                    int stealth = Math.max(0, action.stealth());
                                    if (stealth > 0) {
                                        effect.set(Attributes.BLEED_AMOUNT, -stealth);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())));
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
    private static int maxKindredCoercionSelections(Game game, View subject, String cardId) {
        if (game == null || subject == null) {
            return 0;
        }
        int targetCount = kindredCoercionTargets(game, subject).size();
        if (targetCount <= 0) {
            return 0;
        }
        int blood = subject.optionalInteger(Attributes.BLOOD, 0);
        Card card = game.cards() != null ? game.cards().byId(cardId) : null;
        if (card == null) {
            return Math.min(blood, targetCount);
        }
        PlayerView ctrl = game.view().player(subject.controllerId());
        for (int k = targetCount; k >= 1; k--) {
            net.vekn.vtes.effects.CostModifier.CostContext ctx = new net.vekn.vtes.effects.CostModifier.CostContext(
                    game, card, null, net.vekn.vtes.enums.GameActionType.REACTION,
                    subject, ctrl, null, 0, 0, k, 0, 0, 0);
            int effBlood = net.vekn.vtes.effects.CardCostCalculator.effectiveCost(ctx).bloodCost();
            if (effBlood <= blood) {
                return k;
            }
        }
        return 0;
    }

    private static CardBuilder kindredCoercion(String id) {
        return CardBuilder.create(id)
                .name("Kindred Coercion")
                .type("Reaction")
                .disciplines("dom")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Kindred Coercion [dom]: Force Abstain")
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 20)
                                .maxSelections(av -> av.subject()
                                        .map(s -> maxKindredCoercionSelections(av.game(), s, id))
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
                                isReadyToReact(),
                                LibraryCardSupport.referendumVotingWindow(),
                                (game, subject) -> maxKindredCoercionSelections(game, subject, id) >= 1))
                        .evaluate((game, av) -> {
                            ReferendumView ref = game.view().mandatoryCurrentReferendum();
                            List<UUID> targets = parseUuidList(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            for (UUID tid : targets) {
                                ref.cancelMinionVotesAndAbstain(tid, "Kindred Coercion");
                                ref.forceAbstain(tid, "Kindred Coercion");
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Kindred Coercion [DOM]: Redirect Votes")
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 20)
                                .maxSelections(av -> av.subject()
                                        .map(s -> maxKindredCoercionSelections(av.game(), s, id))
                                        .orElse(0))
                                .candidates(av -> av.subject()
                                        .map(s -> kindredCoercionTargets(av.game(), s)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to direct or cancel the affected vampires' votes and ballots")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("FOR", "Direct cast votes/ballots FOR"),
                                        new ArgumentPromptSpec.OptionItem("AGAINST", "Direct cast votes/ballots AGAINST"),
                                        new ArgumentPromptSpec.OptionItem("ABSTAIN", "Force affected vampires to abstain")))
                                .build())
                        .variableBloodCost((game, av) -> parseUuidList(
                                av.optionalString(Attributes.TARGET_MINIONS).orElse("")).size())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                isReadyToReact(),
                                LibraryCardSupport.referendumVotingWindow(),
                                (game, subject) -> maxKindredCoercionSelections(game, subject, id) >= 1))
                        .evaluate((game, av) -> {
                            ReferendumView ref = game.view().mandatoryCurrentReferendum();
                            String opt = av.optionalString(Attributes.OPTION).orElse("FOR");
                            List<UUID> targets = parseUuidList(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            if ("ABSTAIN".equals(opt)) {
                                for (UUID tid : targets) {
                                    ref.cancelMinionVotesAndAbstain(tid, "Kindred Coercion");
                                    ref.forceAbstain(tid, "Kindred Coercion");
                                }
                                return;
                            }
                            VoteSide chosenSide = "AGAINST".equals(opt) ? VoteSide.AGAINST : VoteSide.FOR;
                            for (UUID tid : targets) {
                                ref.setForcedVoteSideAndRewriteExisting(tid, chosenSide);
                            }
                        }));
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
    private static CardBuilder kingsFavor(String id) {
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
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 3, "+3 votes from King's Favor")
                                .onReferendumResolved((game, referendum, effect) -> {
                                    if (referendum.outcome().orElse(null) != ReferendumOutcome.PASSED
                                            || effect == null
                                            || referendum.action().isEmpty()) {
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
                        .usable(allOf(isReadyToReact(), LibraryCardSupport.referendumVotingWindow())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_steal")
                        .name("King's Favor: Burn to Move Up to 3 Blood")
                        .use()
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood (0 to 3) to move from the acting vampire")
                                .min(0)
                                .max(av -> av.provider()
                                        .flatMap(p -> p.optionalId(Attributes.KINGS_FAVOR_ACTING_VAMPIRE))
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(v -> Math.min(3, Math.max(0, v.optionalInteger(Attributes.BLOOD, 0))))
                                        .orElse(0))
                                .unit("blood")
                                .build())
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
                                int maxMovable = Math.min(3, Math.max(0, actingVamp.optionalInteger(Attributes.BLOOD, 0)));
                                int requested = av.optionalInteger(Attributes.AMOUNT, maxMovable);
                                int moved = Math.min(maxMovable, Math.max(0, requested));
                                if (moved > 0) {
                                    StandardGameActions.payBlood(actingVamp, moved);
                                    StandardGameActions.gainBloodCapped(guruhi, moved);
                                }
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            game.reconcile();
                        })));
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

    private static boolean playerHasInPlayCard(Game game, UUID playerId, String cardId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .anyMatch(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Builds {@code The Deadliest Sin} ({@code 100505}): requires ready vampire during diablerie;
     * +2 intercept and +2 strength in resulting combat if blocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theDeadliestSin(String id) {
        BiPredicate<Game, View> isDiablerie = (game, subject) -> game != null
                && game.view().currentAction()
                .map(a -> a.actionKind() == ActionKind.DIABLERIE)
                .orElse(false);
        return ReactionCardHelpers.reactionCard(id, "The Deadliest Sin", null, 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":str")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 2, "The Deadliest Sin: +2 strength"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from The Deadliest Sin")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":str")))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDiablerie)));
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
}
