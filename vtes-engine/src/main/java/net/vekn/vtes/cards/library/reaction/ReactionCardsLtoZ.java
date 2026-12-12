package net.vekn.vtes.cards.library.reaction;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionResolutionEffect;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.actingMinionMatches;
import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.blockingMinionControlledByController;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGrantIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canRedirectToPredatorsPredator;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasBleedRedirectTarget;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isAwakeForCurrentAction;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isHuntAction;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isPoliticalAction;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAnySuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Reaction library card registrations (84 cards, alphabetical).
 */
public final class ReactionCardsLtoZ {

    private ReactionCardsLtoZ() {
    }

    /**
     * Registers part 1 of ReactionCardsLtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, legacyOfPower("101088"));

        add(cards, legwork("101093"));

        add(cards, lostInTranslation("101126"));

        add(cards, loyalist("101130"));

        add(cards, CardBuilder.create("101156")
                        .name("Malkavian Rider Clause")
                        .type("Reaction")
                        .clan("Malkavian")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction())
                                .assignable(vampireOfClan("Malkavian"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game != null && game.view().currentReferendum()
                                                .map(r -> r.castVotes().isEmpty()
                                                        && r.castVotesFor() == 0
                                                        && r.castVotesAgainst() == 0)
                                                .orElse(false)))));

        add(cards, CardBuilder.create("101195")
                        .name("Melange")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Melange"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Melange")
                                        .resolutionEffect(new ActionResolutionEffect(
                                                ActionResolutionTiming.ON_BLOCKED, StandardGameActions::attachMelangeOnBlock)))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.MELANGE_BLEED)
                                .name("Melange: Burn for +1 Bleed")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Melange")
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(allOf(isReady(), isBleedAction()))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && Optional.of(subject.id()).equals(provider.optionalId(Attributes.SUBJECT))
                                        && game.view().currentAction()
                                                .flatMap(ActionView::targetPlayerId)
                                                .flatMap(tp -> provider.attachedTo()
                                                        .flatMap(att -> att.optionalId(Attributes.CONTROLLER))
                                                        .map(tp::equals))
                                                .orElse(false))));

        add(cards, mentalMaze("101201"));

        add(cards, ministry("101218"));

        add(cards, minorIrritation("101221"));

        add(cards, mistakenIdentity("101227"));

        add(cards, theMole("101233"));

        add(cards, CardBuilder.create("101259")
                        .name("My Enemy's Enemy")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from My Enemy's Enemy"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedToPredatorsPredatorOnAttach()))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        canRedirectToPredatorsPredator()))));

        add(cards, nestOfEagles("101274"));

        add(cards, netwar("101275"));

        add(cards, CardBuilder.create("102254")
                        .name("Night Terrors")
                        .type("Reaction")
                        .clan("Ravnos")
                        .disciplines("obf pre")
                        .bloodCost(1)
                        .combatEffect(CombatEffectDefinition.builder("102254:sce")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(net.vekn.vtes.enums.CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(net.vekn.vtes.effects.combat.StrikeDefinition.builder(
                                                "102254:sce_strike", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(
                                                net.vekn.vtes.enums.CombatRange.CLOSE,
                                                net.vekn.vtes.enums.CombatRange.LONG)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> {
                                            int currentStealth = action.stealth();
                                            if (currentStealth > 0) {
                                                action.set(Attributes.STEALTH,
                                                        action.optionalInteger(Attributes.STEALTH, 0) - currentStealth);
                                            }
                                        }))
                                .assignable(allOf(vampireWithAll("obf", "pre"), hasClan("Ravnos")))
                                .usable(readyToReactWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> {
                                            int currentStealth = action.stealth();
                                            if (currentStealth > 0) {
                                                action.set(Attributes.STEALTH,
                                                        action.optionalInteger(Attributes.STEALTH, 0) - currentStealth);
                                            }
                                        })
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102254:sce")))
                                .assignable(allOf(vampireWithAllSuperior("obf", "pre"), hasClan("Ravnos")))
                                .usable(readyToReactWithBlood(1))));

        add(cards, CardBuilder.create("101309")
                        .name("Obedience")
                        .type("Reaction")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction().onlyWhenBlocked())
                                .assignable(vampireWith("dom"))
                                .usable(isReadyToReact()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction().onlyWhenBlocked())
                                .assignable(vampireWithSuperior("dom"))
                                .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101321")
                        .name("On the Qui Vive")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject())
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("102256")
                        .name("One With the Land")
                        .type("Reaction")
                        .clan("Tzimisce")
                        .disciplines("pro")
                        .combatEffect(CombatEffectDefinition.builder("102256:combat")
                                .duration(CombatEffectDuration.ROUND)
                                .forbidsStrike((game, combat, effectView, striker, candidate) ->
                                        (combat.round() == 1 && candidate.kind() != StrikeKind.NONE)
                                                ? Optional.of("Cannot strike during first round (One With the Land)")
                                                : Optional.empty()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from One With the Land"))
                                .assignable(allOf(vampireWith("pro"), hasClan("Tzimisce")))
                                .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "102256:combat"))
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.DEFENDING_MINION, "102256:combat")))
                                .assignable(allOf(vampireWithSuperior("pro"), hasClan("Tzimisce")))
                                .usable(allOf(isDirectedAtController(), StandardGameActions::canMinionAttemptUnlockBlock))));

        add(cards, openDossier("101322"));

        add(cards, ophidianGaze("101325"));

        add(cards, CardBuilder.create("102230")
                        .name("Organized Resistance")
                        .type("Reaction")
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Organized Resistance"))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(allOf(
                                        isReady(),
                                        canGrantIntercept(),
                                        blockingMinionControlledByController(),
                                        (game, subject) -> game.view().currentAction()
                                                .flatMap(ActionView::blockingMinion)
                                                .map(blocker -> hasSect(Sect.ANARCH).test(game, blocker))
                                                .orElse(false)))
                                .argument(StandardGameActions.blockingMinionTargetArgument(true, hasSect(Sect.ANARCH))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Organized Resistance")
                                        .evenIfNotNeeded()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                                .map(game::getView)
                                                .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                                .map(ctrlId -> controlsMinionMatching(allOf(
                                                        hasSect(Sect.ANARCH),
                                                        StandardGameActions::canMinionAttemptUnlockBlock))
                                                        .test(game, game.getView(ctrlId)))
                                                .orElse(false)))
                                .argument(StandardGameActions.unlockAndBlockTargetArgument(hasSect(Sect.ANARCH)))));

        add(cards, CardBuilder.create("101343")
                        .name("Pack Tactics")
                        .type("Reaction")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Pack Tactics"))
                                .delayReplacementAfterAction()
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        canGainIntercept(),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .map(a -> a.attachedEffects().stream().noneMatch(e ->
                                                        java.util.Optional.of(subject.id()).equals(e.subjectId())
                                                                && "100618".equals(e.optionalCardId().orElse(null))))
                                                .orElse(false)))));

        add(cards, CardBuilder.create("102231")
                        .name("Party Out Of Bounds")
                        .type("Reaction")
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Party Out Of Bounds"))
                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES, 2, "+2 votes from Party Out Of Bounds"))
                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Party Out Of Bounds"))
                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("101374")
                        .name("Patrol")
                        .type("Reaction")
                        .disciplines("fli")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Patrol"))
                                .assignable(allOf(isMinion(), hasDiscipline("fli")))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, peacemaker("101381"));

        add(cards, poisonPill("101406"));

        add(cards, politicalBacklash("101413"));

        add(cards, powerOfAll("101428"));

        add(cards, CardBuilder.create("101475")
                        .name("Precognition")
                        .type("Reaction")
                        .disciplines("aus")
                        .combatEffect(CombatEffectDefinition.builder("101475:prevent")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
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
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Precognition"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Precognition")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101475:prevent")))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, predatorsCommunion("101477"));

        add(cards, CardBuilder.create("102214")
                        .name("Protected District")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Protected District"))
                                .assignable(vampireWithTitle(Title.PRIMOGEN))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES_AGAINST, 3, "+3 votes against from Protected District"))
                                .assignable(vampireWithTitle(Title.PRIMOGEN))
                                .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("101501")
                        .name("Protection Racket")
                        .type("Reaction")
                        .sect(Sect.ANARCH)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Protection Racket")
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                1,
                                                "+1 intercept (acting minion titled) from Protection Racket",
                                                (g, act, eff) -> act.actingMinion()
                                                        .map(m -> isTitled().test(g, m))
                                                        .orElse(false)))
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, pseudoBlindness("101506"));

        add(cards, pullingStrings("101516"));

        add(cards, quickenSight("101531"));
    }

    /**
     * Registers part 2 of ReactionCardsLtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101547")
                        .name("Rat's Warning")
                        .type("Reaction")
                        .disciplines("ani")
                        .combatEffect(CombatEffectDefinition.builder("101547:press")
                                .duration(CombatEffectDuration.UNTIL_USED)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101547:press")))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController()))));

        add(cards, readTheWinds("101559"));

        add(cards, CardBuilder.create("101578")
                        .name("Redirection")
                        .type("Reaction")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        actingMinionIsYoungerVampire(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        actingMinionMatches(isVampire()),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, revelationOfDespair("101623"));

        add(cards, rewindTime("101633"));

        add(cards, CardBuilder.create("101651")
                        .name("Rooftop Shadow")
                        .type("Reaction")
                        .disciplines("cel")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Rooftop Shadow"))
                                .assignable(vampireWith("cel"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        canGainIntercept(),
                                        not(actingMinionMatches(hasDiscipline("cel"))))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Rooftop Shadow"))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        canGainIntercept(),
                                        not(actingMinionMatches(hasSuperiorDiscipline("cel")))))));

        add(cards, saltOfThoth("101674"));

        add(cards, savannahRunner("101683"));

        add(cards, scobax("101691"));

        add(cards, scryTheHearthstone("101701"));

        add(cards, CardBuilder.create("101706")
                        .name("Second Tradition: Domain")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition: Domain"))
                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition: Domain")
                                        .evenIfNotNeeded()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(subject -> subject.set(Attributes.LOCKED, false))))
                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock))
                                .variableBloodCost((game, av) -> 1)));

        add(cards, CardBuilder.create("101717")
                        .name("Sense the Savage Way")
                        .type("Reaction")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sense the Savage Way"))
                                .assignable(allOf(vampireWith("ani"), hasMinCapacity(7)))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(allOf(vampireWithSuperior("ani"), hasMinCapacity(7)))
                                .usable(StandardGameActions::canMinionAttemptUnlockBlock)));

        add(cards, CardBuilder.create("102339")
                        .name("Sentry Signal")
                        .type("Reaction")
                        .path("Caine")
                        .disciplines("ani tha")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(allOf(vampireWithAny("ani", "tha"), hasPath("Caine")))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Sentry Signal"))
                                .assignable(allOf(vampireWithAnySuperior("ani", "tha"), hasPath("Caine")))
                                .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController()))));

        add(cards, setsCall("101730"));

        add(cards, CardBuilder.create("102294")
                        .name("Shadow Sentinel")
                        .type("Reaction")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.SHADOW_SENTINEL_PLAYED, true))))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM)),
                                        (game, subject) -> subject != null
                                                && !subject.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.SHADOW_SENTINEL_PLAYED, true))))
                                .argument(StandardGameActions.lockedReadyWraithOrZombieAllyTargetArgument(
                                        Attributes.TARGET_MINION))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM)),
                                        (game, subject) -> subject != null
                                                && !subject.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false)
                                                && game != null
                                                && game.views().anyMatch(v -> StandardGameActions.isEligibleShadowSentinelAlly(
                                                        game, v, subject.controllerId()))))));

        add(cards, shatteredMirror("101758"));

        add(cards, shilmuloDeception("101766"));

        add(cards, sinsOfTheCauchemar("101783"));

        add(cards, sonar("101824"));

        add(cards, speakWithSpirits("101840"));

        add(cards, CardBuilder.create("101850")
                        .name("Spirit's Touch")
                        .type("Reaction")
                        .disciplines("aus")
                        .combatEffect(CombatEffectDefinition.builder("101850:maneuver")
                                .duration(CombatEffectDuration.UNTIL_USED)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spirit's Touch"))
                                .description("+1 intercept")
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spirit's Touch")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101850:maneuver")))
                                .description("+1 intercept; optional maneuver in resulting combat if blocked")
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("101864")
                        .name("Steadfastness")
                        .type("Reaction")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Steadfastness"))
                                .assignable(vampireWith("for"))
                                .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Steadfastness"))
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController()))));

        add(cards, strix("101887"));

        add(cards, surpriseInfluence("101909"));

        add(cards, taintedVitae("101926"));

        add(cards, takingTheSkinVulture("101929"));

        add(cards, CardBuilder.create("101948")
                        .name("Telepathic Counter")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Telepathic Counter"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Telepathic Counter"))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101949")
                        .name("Telepathic Misdirection")
                        .type("Reaction")
                        .disciplines("aus")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Telepathic Misdirection"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, terraIncognita("101959"));

        add(cards, theirMastersVoice("101967"));

        add(cards, touchOfPain("101999"));

        add(cards, CardBuilder.create("102000")
                        .name("Tourette's Voice")
                        .type("Reaction")
                        .disciplines("mel aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                                .assignable(vampireWith("mel"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        canGrantIntercept(),
                                        blockingMinionControlledByController()))
                                .argument(StandardGameActions.blockingMinionTargetArgument(true)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                                .assignable(vampireWithSuperior("mel"))
                                .usable(allOf(isReadyToReact(), canGrantIntercept()))
                                .argument(StandardGameActions.blockingMinionTargetArgument(false))));

        add(cards, treachery("102014"));

        add(cards, CardBuilder.create("102284")
                        .name("Truth in Darkness")
                        .type("Reaction")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Truth in Darkness"))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Truth in Darkness")
                                        .onAttach((game, action, effect) -> effect.set(
                                                Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("102043")
                        .name("Truth in Ink")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Truth in Ink"))
                                .assignable(allOf(isVampire(), isBlackHand()))
                                .usable(allOf(
                                        isReadyToReact(),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        actingMinionMatches(allOf(isVampire(), not(isBlackHand())))))));
    }

    /**
     * Registers part 3 of ReactionCardsLtoZ (14 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, undyingThirst("102069"));

        add(cards, unseenHibernation("102081"));

        add(cards, veilOfSilence("102096"));

        add(cards, veiledSight("102098"));

        add(cards, vendetta("102101"));

        add(cards, CardBuilder.create("102105")
                        .name("Venetian Conference")
                        .type("Reaction")
                        .clan("Giovanni")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Venetian Conference"))
                                .assignable(vampireOfClan("Giovanni"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        actingMinionMatches(allOf(isVampire(), hasSect(Sect.CAMARILLA))),
                                        canGainIntercept()))));

        add(cards, CardBuilder.create("102265")
                        .name("Visions of Zapathasura")
                        .type("Reaction")
                        .disciplines("obf pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Visions of Zapathasura"))
                                .assignable(vampireWithAll("obf", "pre"))
                                .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions::reduceBleedToZeroOnAttach))
                                .assignable(vampireWithAllSuperior("obf", "pre"))
                                .usable(allOf(readyWithBlood(1), isBleedAction(), isDirectedAtController()))));

        add(cards, voiceOfMadness("102129"));

        add(cards, voicesOfTheCastle("102130"));

        add(cards, CardBuilder.create("102137")
                        .name("Wake with Evening's Freshness")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject())
                                .delayedReplacementUntil(Phase.UNLOCK)
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("102216")
                        .name("The Warrens")
                        .type("Reaction")
                        .clan("Nosferatu")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from The Warrens")
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                1,
                                                "+1 intercept (titled Nosferatu) from The Warrens",
                                                (g, act, eff) -> eff.subject()
                                                        .map(s -> isTitled().test(g, s))
                                                        .orElse(false)))
                                .assignable(vampireOfClan("Nosferatu"))
                                .usable(allOf(readyToReactWithBlood(1), isDirectedAtController(), canGainIntercept()))));

        add(cards, CardBuilder.create("102154")
                        .name("Watch Commander")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Watch Commander"))
                                .assignable(allOf(isVampire(), isBlackHand()))
                                .usable(allOf(isReadyToReact(), isDirectedAction(), canGainIntercept()))));

        add(cards, wingedSecond("102186"));

        add(cards, wrongAndCrosswise("102197"));
    }

private static final String AYE_CARD_ID = "100121";

private static BiPredicate<Game, View> actingMinionIsYoungerVampire() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> LibraryCardSupport.isYoungerVampire(game, a, subject))
                .orElse(false);
    }

private static boolean cancelWindowParentIsLibraryCard(Game game) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        return LibraryCardSupport.cancelWindowCard(parent)
                .map(c -> !LibraryCardSupport.hasCardType(c, "Vampire") && !LibraryCardSupport.hasCardType(c, "Imbued"))
                .orElse(false);
    }

private static void clearCorruptionCountersFor(View minion, UUID playerId) {
        if (minion == null || playerId == null) {
            return;
        }
        String raw = minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        String prefix = playerId + ":";
        List<String> kept = new java.util.ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith(prefix)) {
                kept.add(trimmed);
            }
        }
        minion.set(Attributes.CORRUPTION_COUNTERS, kept.isEmpty() ? null : String.join(",", kept));
    }

private static int corruptionCountersFor(View minion, UUID playerId) {
        if (minion == null || playerId == null) {
            return 0;
        }
        String raw = minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        String prefix = playerId + ":";
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.startsWith(prefix)) {
                return Conversions.toInteger(trimmed.substring(prefix.length()));
            }
        }
        return 0;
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

private static BiPredicate<Game, View> hasOtherControlledReadyMinion(boolean requireLocked) {
        return (game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && !v.id().equals(subject.id())
                && subject.controllerId().equals(v.controllerId())
                && isReady().test(game, v)
                && isMinion().test(game, v)
                && (!requireLocked || isLocked().test(game, v)));
    }

private static boolean hasOtherReadyLockedLaibon(Game game, View subject) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && !v.id().equals(subject.id())
                && subject.controllerId().equals(v.controllerId())
                && isReady().test(game, v)
                && isLocked().test(game, v)
                && vampireOfSect(Sect.LAIBON).test(game, v));
    }

private static boolean hasOtherUnlockedReadyAnarch(Game game, View subject) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && !v.id().equals(subject.id())
                && subject.controllerId().equals(v.controllerId())
                && isReadyAndUnlocked().test(game, v)
                && vampireOfSect(Sect.ANARCH).test(game, v));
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

private static boolean isActionDirectedAtControlledLocation(Game game, View subject) {
        return game.view().currentAction()
                .flatMap(ActionView::targetCard)
                .map(c -> subject.controllerId().equals(c.controllerId()) && isLocationPermanent().test(game, c))
                .orElse(false);
    }

private static boolean isCancelWindowBleedRetargetByNonLaibon(Game game) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        View actor = parent.subject().orElse(null);
        if (actor != null && hasSect(Sect.LAIBON).test(game, actor)) {
            return false;
        }
        return LibraryCardSupport.cancelWindowCard(parent)
                .map(c -> LibraryCardSupport.hasCardType(c, "Reaction"))
                .orElse(false);
    }

private static boolean isCancelWindowNonOotMasterByOther(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || subject.controllerId().equals(parent.controllerId())) {
            return false;
        }
        return LibraryCardSupport.cancelWindowCard(parent)
                .map(c -> LibraryCardSupport.hasCardType(c, "Master") && !isOutOfTurnMaster(c))
                .orElse(false);
    }

private static boolean isChosenForContractOnActingMinion(Game game, View subject) {
        View actor = game.view().currentAction().flatMap(ActionView::actingMinion).orElse(null);
        if (actor == null) {
            return false;
        }
        String sid = subject.id().toString();
        return actor.attachedViews().stream()
                .anyMatch(att -> sid.equals(att.optionalString(Attributes.OPTION).orElse(null)));
    }

private static boolean isCurrentActionSourceType(Game game, String expectedType) {
        return game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> LibraryCardSupport.hasCardType(c, expectedType))
                .orElse(false);
    }

private static boolean isOtherControlledVampireInCombat(Game game, CombatView combat, View subject) {
        View acting = combat.actingMinion();
        View defending = combat.defendingMinion();
        boolean actingMatch = acting != null && !acting.id().equals(subject.id())
                && subject.controllerId().equals(acting.controllerId()) && isVampire().test(game, acting);
        boolean defMatch = defending != null && !defending.id().equals(subject.id())
                && subject.controllerId().equals(defending.controllerId()) && isVampire().test(game, defending);
        return actingMatch || defMatch;
    }

private static boolean isOutOfTurnMaster(Card c) {
        String sub = c.get(Card.SUBTYPE);
        return sub != null && sub.toLowerCase().contains("out-of-turn");
    }

/**
     * Builds {@code Legacy of Power} ({@code 101088}): 3 blood, ready Prince/Justicar/Inner
     * Circle; when another vampire you control enters combat, lock this reacting vampire, end
     * combat, and send each vampire involved in that combat to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder legacyOfPower(String id) {
        return CardBuilder.create(id)
                .name("Legacy of Power")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(3),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE
                                                && !c.isCombatant(subject.id()))
                                        .map(c -> isOtherControlledVampireInCombat(game, c, subject))
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                            game.view().currentCombat().ifPresent(combat -> {
                                View acting = combat.actingMinion();
                                if (acting != null && isVampire().test(game, acting)) {
                                    ReactionCardHelpers.sendToTorpor(game, acting);
                                }
                                View defending = combat.defendingMinion();
                                if (defending != null && isVampire().test(game, defending)) {
                                    ReactionCardHelpers.sendToTorpor(game, defending);
                                }
                                combat.enterEndOfCombat();
                            });
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Legwork} ({@code 101093}): cost 1, do not replace until next unlock phase;
     * +1 intercept, not usable if vampire has more than 0 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder legwork(String id) {
        BiPredicate<Game, View> zeroIntercept = (game, subject) -> subject != null
                && subject.integerValue(Attributes.INTERCEPT, 0).value() <= 0
                && game != null
                && game.view().currentAction().map(a -> a.intercept() <= 0).orElse(true);
        return ReactionCardHelpers.reactionCard(id, "Legwork", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Legwork"))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(isVampire())
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(), zeroIntercept)));
    }

/**
     * Builds {@code Lost in Translation} ({@code 101126}): cost 2, max 1/action; when ally or
     * younger vampire is bleeding you after blocks declined: lock reacting vampire and bounce bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lostInTranslation(String id) {
        BiPredicate<Game, View> actingAllyOrYounger = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                                && actor.integerValue(Attributes.CAPACITY, 0).value()
                                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Lost in Translation")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
     * Builds {@code Loyalist} ({@code 101130}): Ventrue antitribu; during a referendum (usable by
     * locked vampire), +3 votes against referendum; if acting vampire is Sabbat and referendum
     * fails, move up to 2 blood from acting vampire to this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder loyalist(String id) {
        return CardBuilder.create(id)
                .name("Loyalist")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES_AGAINST, 3, "+3 votes against from Loyalist")
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().filter(o -> o == ReferendumOutcome.FAILED).isEmpty()) {
                                        return;
                                    }
                                    View actor = ref.action().flatMap(ActionView::actingMinion).orElse(null);
                                    View reactor = eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid)).orElse(null);
                                    if (actor != null && reactor != null && vampireOfSect(Sect.SABBAT).test(game, actor)) {
                                        int move = Math.min(2, actor.optionalInteger(Attributes.BLOOD, 0));
                                        if (move > 0) {
                                            StandardGameActions.payBlood(actor, move);
                                            StandardGameActions.gainBloodCapped(reactor, move);
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(allOf(isReady(), isPoliticalAction(), hasActiveReferendum())));
    }

/**
     * Builds {@code Mental Maze} ({@code 101201}): 1 blood (0 for Ministry); when blocking an ally
     * or younger vampire before block resolution: {@code [obf]} lock reacting vampire & end
     * action; {@code [OBF]} end action without locking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mentalMaze(String id) {
        return CardBuilder.create(id)
                .name("Mental Maze")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid)).ifPresent(s -> {
                                        if (!hasClan("Ministry").test(game, s)) {
                                            StandardGameActions.payBlood(s, 1);
                                        }
                                        s.set(Attributes.LOCKED, true);
                                    });
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger(),
                                (game, subject) -> hasClan("Ministry").test(game, subject)
                                        || canPayBlood(1).test(game, subject))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid)).ifPresent(s -> {
                                        if (!hasClan("Ministry").test(game, s)) {
                                            StandardGameActions.payBlood(s, 1);
                                        }
                                    });
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger(),
                                (game, subject) -> hasClan("Ministry").test(game, subject)
                                        || canPayBlood(1).test(game, subject))));
    }

/**
     * Builds {@code Ministry} ({@code 101218}): 1 blood, Black Hand; +2 intercept (+3 if acting
     * vampire is Sabbat); if this vampire does not block, locks after action resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ministry(String id) {
        return CardBuilder.create(id)
                .name("Ministry")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    boolean sabbatActor = action.actingMinion()
                                            .map(a -> vampireOfSect(Sect.SABBAT).test(game, a))
                                            .orElse(false);
                                    int bonus = sabbatActor ? 3 : 2;
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + bonus);
                                })
                                .onResolution((game, action, eff) -> {
                                    boolean didBlock = action.outcome().filter(o -> o == ActionOutcome.BLOCKED).isPresent()
                                            && eff.subjectId().equals(action.blockingMinionId());
                                    if (!didBlock) {
                                        eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                                .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .delayReplacementAfterAction()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())));
    }

/**
     * Builds {@code Minor Irritation} ({@code 101221}): usable when successfully blocking an ally
     * or younger vampire -> does not lock for successfully blocking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder minorIrritation(String id) {
        BiPredicate<Game, View> actingAllyOrYounger = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                                && actor.integerValue(Attributes.CAPACITY, 0).value()
                                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Minor Irritation")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), actingAllyOrYounger)));
    }

/**
     * Builds {@code Mistaken Identity} ({@code 101227}): 1 blood; if a Ventrue antitribu is
     * hunting, the action fails and the acting vampire goes to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mistakenIdentity(String id) {
        return CardBuilder.create(id)
                .name("Mistaken Identity")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    UUID aid = action.actingMinionId();
                                    if (aid != null) {
                                        game.queue().push(
                                                Events.changeMinionRegion(aid, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                    }
                                    action.failFromEffect();
                                }))
                        .assignable(isVampire())
                        .usable(allOf(readyToReactWithBlood(1), isHuntAction(),
                                (game, subject) -> game.view().currentAction()
                                        .flatMap(ActionView::actingMinion)
                                        .map(a -> vampireOfClan("Ventrue antitribu").test(game, a))
                                        .orElse(false))));
    }

/**
     * Builds {@code Nest of Eagles} ({@code 101274}): Banu Haqim; not usable vs Banu Haqim or Flight;
     * reduce bleed against you by 1, or by 3 if acting minion is an ally or vampire with capacity 5 or less.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nestOfEagles(String id) {
        BiPredicate<Game, View> legalActor = (game, subject) -> game != null
                && game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .filter(actor -> !hasClan("Banu Haqim").test(game, actor)
                                && actor.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() == null)
                        .isPresent();
        return ReactionCardHelpers.reactionCard(id, "Nest of Eagles", null, 0)
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> action.actingMinion().ifPresent(actor -> {
                                    boolean smallOrAlly = isAlly().test(game, actor)
                                            || (isVampire().test(game, actor)
                                                    && actor.integerValue(Attributes.CAPACITY, 0).value() <= 5);
                                    effect.set(Attributes.BLEED_AMOUNT, smallOrAlly ? -3 : -1);
                                })))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(), legalActor)));
    }

/**
     * Builds {@code Netwar} ({@code 101275}): Anarch; {@code [aus]} look at acting Methuselah's
     * hand; {@code [chi]} unlock another ready minion you control to attempt to block;
     * {@code [dem]} give another minion you control +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder netwar(String id) {
        return CardBuilder.create(id)
                .name("Netwar")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("aus chi dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView acting = game.view().player(action.actingPlayerId());
                                    game.view().appendCurrentActionLogDetail(
                                            "Netwar revealed " + acting.hand().size() + " hand card(s)");
                                }))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("aus")))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                        .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                        .argument(otherControlledReadyMinionChoice(false))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("chi")))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                hasOtherControlledReadyMinion(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Netwar"))
                        .argument(otherControlledReadyMinionChoice(false))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("dem")))
                        .usable(allOf(isReadyToReact(), hasActiveAction(), canGainIntercept(),
                                hasOtherControlledReadyMinion(false))));
    }

private static BiPredicate<Game, View> notPlayedThisAction(String cardId) {
        return (game, s) -> game.view().currentAction()
                .map(a -> a.attachedEffects().stream()
                        .noneMatch(e -> cardId.equals(e.optionalCardId().orElse(null))))
                .orElse(false);
    }

/**
     * Builds {@code Open Dossier} ({@code 101322}): 1 blood; usable by a locked or unlocked
     * vampire chosen for a contract on the acting minion; attempts to block with +2 intercept and
     * gets an optional maneuver in the resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder openDossier(String id) {
        return CardBuilder.create(id)
                .name("Open Dossier")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Open Dossier")
                                .evenIfNotNeeded()
                                .wakesSubject()
                                .requiresBlock()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":maneuver")))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1), hasActiveAction(),
                                (game, subject) -> isChosenForContractOnActingMinion(game, subject))));
    }

/**
     * Builds {@code Ophidian Gaze} ({@code 101325}): {@code [pre][ser]} reduce bleed against you
     * by 2; {@code [PRE][SER]} during a political action after blocks are declined, cancel an
     * action modifier card as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ophidianGaze(String id) {
        return CardBuilder.create(id)
                .name("Ophidian Gaze")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("pre ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Ophidian Gaze"))
                        .assignable(vampireWithAll("pre", "ser"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAllSuperior("pre", "ser"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                isPoliticalAction(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of())))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

private static EntityChoiceArgument otherControlledReadyMinionChoice(boolean requireLocked) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && subj != null && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.controllerId())
                                    && isReady().test(av.game(), v)
                                    && isMinion().test(av.game(), v)
                                    && (!requireLocked || isLocked().test(av.game(), v)))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

private static EntityChoiceArgument otherReadyLockedLaibonChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && subj != null && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.controllerId())
                                    && isReady().test(av.game(), v)
                                    && isLocked().test(av.game(), v)
                                    && vampireOfSect(Sect.LAIBON).test(av.game(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

private static EntityChoiceArgument otherUnlockedReadyAnarchChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && subj != null && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.controllerId())
                                    && isReadyAndUnlocked().test(av.game(), v)
                                    && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

/**
     * Builds {@code Peacemaker} ({@code 101381}): when blocking an action directed at you or a
     * card you control, before block resolution: {@code [pre]} lock, action continues unblocked,
     * all minions get -1 bleed and -1 strength; {@code [obe]} same + unlock after resolution;
     * {@code [OBE]} same + -2 bleed, -2 strength, and cannot use weapons.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder peacemaker(String id) {
        return CardBuilder.create(id)
                .name("Peacemaker")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("obe pre")
                .combatEffect(CombatEffectDefinition.builder(id + ":str1")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.STRENGTH, -1, "-1 strength from Peacemaker")
                        .build())
                .combatEffect(CombatEffectDefinition.builder(id + ":str2")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.STRENGTH, -2, "-2 strength from Peacemaker")
                        .equipmentForbidden(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Peacemaker")
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str1"))
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Peacemaker")
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str1"))
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                })
                                .onResolution((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Peacemaker")
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str2"))
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                })
                                .onResolution((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), isDirectedAtController())));
    }

/**
     * Builds {@code Poison Pill} ({@code 101406}): during a referendum before votes and ballots
     * are cast; if it passes and causes you to lose pool, the acting vampire's controller loses
     * the same amount of pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder poisonPill(String id) {
        return CardBuilder.create(id)
                .name("Poison Pill")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView ctrl = game.view().player(eff.effectPlayerId().orElse(eff.controllerId()));
                                    eff.set(Attributes.AMOUNT, ctrl.pool());
                                })
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        PlayerView ctrl = game.view().player(
                                                eff.effectPlayerId().orElse(eff.controllerId()));
                                        int before = eff.optionalInteger(Attributes.AMOUNT, ctrl.pool());
                                        int lost = Math.max(0, before - ctrl.pool());
                                        if (lost > 0) {
                                            ref.callingPlayer().ifPresent(caller -> ReactionCardHelpers.burnPool(game, caller, lost));
                                        }
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), ReactionCardHelpers.beforeAnyVotesOrBallotsCast())));
    }

/**
     * Builds {@code Political Backlash} ({@code 101413}): usable when a referendum fails ->
     * controller of the acting vampire burns 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder politicalBacklash(String id) {
        BiPredicate<Game, View> referendumFailed = (game, s) -> game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POST_REFERENDUM)
                .flatMap(ReferendumView::outcome)
                .map(o -> o == ReferendumOutcome.FAILED)
                .orElse(false);
        return CardBuilder.create(id)
                .name("Political Backlash")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> StandardGameActions.payPool(
                                        game, game.view().player(action.actingPlayerId()), 2)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyToReact(), referendumFailed)));
    }

/**
     * Builds {@code Power of All} ({@code 101428}): 2 blood, ready Anarch, not during your own
     * turn; lock this Anarch and another unlocked ready Anarch you control to cancel any library
     * card as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder powerOfAll(String id) {
        return CardBuilder.create(id)
                .name("Power of All")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                not(isActivePlayer()),
                                (game, subject) -> hasOtherUnlockedReadyAnarch(game, subject)
                                        && cancelWindowParentIsLibraryCard(game)))
                        .argument(otherUnlockedReadyAnarchChoice())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                    .ifPresent(other -> other.set(Attributes.LOCKED, true));
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Predator's Communion} ({@code 101477}): Reflex; {@code [abo]} cancel frenzy;
     * {@code [abo]} +1 intercept when a vampire is acting; {@code [ABO]} usable by locked vampire
     * when a vampire is acting to unlock this reacting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder predatorsCommunion(String id) {
        BiPredicate<Game, View> vampActing = (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> isVampire().test(game, a))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Predator's Communion")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .reflex()
                .disciplines("abo")
                .gameAction(LibraryCardSupport.reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Predator's Communion"))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), vampActing)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), isLocked(), hasActiveAction(), vampActing)));
    }

/**
     * Builds {@code Pseudo-Blindness} ({@code 101506}): 1 blood, blocking vampire; {@code [chi]}
     * cancel action modifier requiring {@code [chi]} or {@code [obf]}; {@code [CHI]} as above, and
     * acting minion cannot use {@code [chi]}/{@code [obf]} cards in resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pseudoBlindness(String id) {
        return CardBuilder.create(id)
                .name("Pseudo-Blindness")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion(),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("chi", "obf"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion(),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("chi", "obf"))))
                        .evaluate((game, av) -> {
                            game.view().currentAction().flatMap(ActionView::actingMinion)
                                    .ifPresent(actor -> actor.markUsedInAction(id + ":no_chi_obf"));
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Pulling Strings} ({@code 101516}): during a referendum: {@code [dom]} force a
     * younger vampire to abstain; {@code [DOM]} force any vampire to abstain.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pullingStrings(String id) {
        return CardBuilder.create(id)
                .name("Pulling Strings")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Pulling Strings")))))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), hasActiveReferendum()))
                        .argument(LibraryCardSupport.youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Pulling Strings")))))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), hasActiveReferendum()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

/**
     * Builds {@code Quicken Sight} ({@code 101531}): {@code [aus][cel]} +1 intercept + optional maneuver
     * in resulting combat; {@code [AUS][CEL]} +2 intercept + optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder quickenSight(String id) {
        return ReactionCardHelpers.reactionCard(id, "Quicken Sight", "aus cel", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Quicken Sight")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver")))
                        .assignable(allOf(vampireWith("aus"), vampireWith("cel")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Quicken Sight")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver")))
                        .assignable(allOf(vampireWithSuperior("aus"), vampireWithSuperior("cel")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

/**
     * Builds {@code Read the Winds} ({@code 101559}): cost 1; {@code [ani][aus]} +1 intercept and
     * does not lock for block; {@code [ANI][AUS]} locked vampire unlocks and attempts to block
     * with +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder readTheWinds(String id) {
        return CardBuilder.create(id)
                .name("Read the Winds")
                .type(ReactionCardHelpers.REACTION_TYPE)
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

private static void reduceActionStealthToZero(ActionView action) {
        int currentStealth = action.stealth();
        if (currentStealth > 0) {
            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) - currentStealth);
        }
    }

private static GameActionDefinitionBuilder reflexCancelFrenzyAction(String discipline, int bloodCost) {
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(vampireWith(discipline))
                .usable(allOf(isReady(), canPayBlood(bloodCost), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                        (game, subject) -> game.view().currentGameAction()
                                .flatMap(ga -> ga.provider().flatMap(View::optionalCard))
                                .map(Card::isFrenzy)
                                .orElse(false)))
                .evaluate((game, av) -> {
                    av.cancelParent();
                    LibraryCardSupport.discardPlayedHandCard(game, av);
                });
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

/**
     * Builds {@code Revelation of Despair} ({@code 101623}): before block resolution:
     * {@code [ser]} acting minion burns 1 blood or life; {@code [SER]} put 1 corruption counter on
     * acting minion (if {@code >=} capacity/cost, burn counters to steal).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder revelationOfDespair(String id) {
        return CardBuilder.create(id)
                .name("Revelation of Despair")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> LibraryCardSupport.burnBloodOrLife(game, actor, 1))))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor -> {
                                    UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                    StandardGameActions.addCorruptionCounter(actor, ctrlId, 1);
                                    int total = corruptionCountersFor(actor, ctrlId);
                                    int threshold = ReactionCardHelpers.capacityOrCostOf(game, actor);
                                    if (threshold > 0 && total >= threshold) {
                                        clearCorruptionCountersFor(actor, ctrlId);
                                        StandardGameActions.transferPermanentControl(
                                                game, actor, game.view().player(ctrlId));
                                    }
                                })))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())));
    }

/**
     * Builds {@code Rewind Time} ({@code 101633}): 2 blood; {@code [pre]} reduce bleed against you
     * by 1; {@code [tem]} cancel an action card as played (acting minion does not lock);
     * {@code [TEM]} cancel a non-out-of-turn master card played by another Methuselah and grant
     * them +1 master phase action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rewindTime(String id) {
        return CardBuilder.create(id)
                .name("Rewind Time")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("pre tem")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Rewind Time"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(readyToReactWithBlood(2), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), canPayBlood(2), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action"), Set.of())))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), canPayBlood(2), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> isCancelWindowNonOotMasterByOther(game, subject)))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                PlayerView owner = game.view().player(parent.controllerId());
                                owner.set(Attributes.MASTER_ACTIONS, owner.masterActions() + 1);
                            }
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Salt of Thoth} ({@code 101674}): 2 blood, Tremere (usable locked); cause an
     * action directed at a location you control to fail and attach to that location; burn this
     * attached card to cause another action directed at this location to fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder saltOfThoth(String id) {
        return CardBuilder.create(id)
                .name("Salt of Thoth")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Tremere")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.targetCard().ifPresent(loc -> LibraryCardSupport.attachEffectCardTo(
                                            game, eff, loc, eff.effectPlayerId().orElse(eff.controllerId())));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireOfClan("Tremere"))
                        .usable(allOf(isReady(), canPayBlood(2), hasActiveAction(),
                                (game, subject) -> isActionDirectedAtControlledLocation(game, subject))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_fail")
                        .name("Salt of Thoth: Burn to Fail Action on Location")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .map(locId -> game.view().currentAction()
                                                .map(a -> locId.equals(a.targetCardId().orElse(null)))
                                                .orElse(false))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.view().currentAction().ifPresent(ActionView::failFromEffect);
                        }));
    }

/**
     * Builds {@code Savannah Runner} ({@code 101683}): Laibon; {@code [cel]} burn 1 blood for +1
     * intercept; {@code [CEL]} not usable by a blocking Laibon: lock this Laibon (or an Aye on
     * them) to unlock another ready Laibon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder savannahRunner(String id) {
        return CardBuilder.create(id)
                .name("Savannah Runner")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Savannah Runner")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), vampireWith("cel")))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(subj -> {
                                        Optional<View> aye = LibraryCardSupport.findUnlockedAttachedByCardId(subj, AYE_CARD_ID);
                                        if (aye.isPresent()) {
                                            aye.get().set(Attributes.LOCKED, true);
                                        } else {
                                            subj.set(Attributes.LOCKED, true);
                                        }
                                    });
                                    eff.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                            .ifPresent(target -> target.set(Attributes.LOCKED, false));
                                }))
                        .argument(otherReadyLockedLaibonChoice())
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), vampireWithSuperior("cel")))
                        .usable(allOf(isReady(), not(isBlockingMinion()), hasActiveAction(),
                                (game, subj) -> (!isLocked().test(game, subj)
                                        || LibraryCardSupport.findUnlockedAttachedByCardId(subj, AYE_CARD_ID).isPresent())
                                        && hasOtherReadyLockedLaibon(game, subj))));
    }

/**
     * Builds {@code Scobax} ({@code 101691}): {@code [pre]} reduce bleed against you by 1;
     * {@code [str]} acting minion gets -1 stealth; {@code [STR]} -1 stealth and acting minion
     * burns 1 blood or life or the action fails.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scobax(String id) {
        return CardBuilder.create(id)
                .name("Scobax")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("pre str")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Scobax"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Scobax"))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Scobax")
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor -> {
                                    int pool = isVampire().test(game, actor)
                                            ? actor.optionalInteger(Attributes.BLOOD, 0)
                                            : actor.optionalInteger(Attributes.LIFE, 0);
                                    if (pool >= 1) {
                                        LibraryCardSupport.burnBloodOrLife(game, actor, 1);
                                    } else {
                                        action.failFromEffect();
                                    }
                                })))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReadyToReact(), hasActiveAction())));
    }

/**
     * Builds {@code Scry the Hearthstone} ({@code 101701}): action directed at you or a card you
     * control: {@code [tha]} +1 intercept; {@code [vis]} +1 intercept + 1 optional maneuver if
     * blocking; {@code [VIS]} cancel an action or action modifier card requiring {@code [chi]} or
     * {@code [obf]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scryTheHearthstone(String id) {
        return CardBuilder.create(id)
                .name("Scry the Hearthstone")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("tha vis")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Scry the Hearthstone"))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Scry the Hearthstone")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":maneuver")))
                        .assignable(vampireWith("vis"))
                        .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action", "Action Modifier"), Set.of("chi", "obf"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Set's Call} ({@code 101730}): before block resolution: {@code [ser]} on an
     * employ retainer action, action succeeds (no combat) and this vampire steals the retainer;
     * {@code [SER]} on a recruit ally action, action succeeds (no combat) and you steal the ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder setsCall(String id) {
        return CardBuilder.create(id)
                .name("Set's Call")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.failCurrentBlock())
                                .onSuccess((game, action, eff) -> action.sourceCard().ifPresent(retainer -> {
                                    View reactor = eff.subject().orElse(null);
                                    if (reactor != null && retainer.isInPlay()) {
                                        retainer.set(Attributes.CONTROLLER, reactor.controllerId());
                                        retainer.set(Attributes.ATTACHED_TO, reactor.id());
                                        game.reconcile();
                                    }
                                })))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(),
                                (game, s) -> isCurrentActionSourceType(game, "Retainer"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.failCurrentBlock())
                                .onSuccess((game, action, eff) -> action.sourceCard().ifPresent(ally -> {
                                    UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                    if (ally.isInPlay()) {
                                        StandardGameActions.transferPermanentControl(
                                                game, ally, game.view().player(ctrlId));
                                    }
                                })))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(),
                                (game, s) -> isCurrentActionSourceType(game, "Ally"))));
    }

/**
     * Builds {@code Shattered Mirror} ({@code 101758}): when blocking an ally or younger vampire
     * bleeding you before block resolution: {@code [dem]} attach to acting minion (max 1, -1 bleed,
     * burn as 1-blood action), lock reacting vampire, and end action; {@code [DEM]} same without
     * locking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shatteredMirror(String id) {
        BiPredicate<Game, View> canAttachMirror = allOf(isReadyToReact(), isBlockingMinion(),
                isBleedAction(), isDirectedAtController(), ReactionCardHelpers.actingMinionIsAllyOrYounger(),
                ReactionCardHelpers.actingMinionMatches((game, actor) -> !ReactionCardHelpers.hasAttachedCardId(actor, id)));
        return CardBuilder.create(id)
                .name("Shattered Mirror")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("dem")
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
                        return attachedHost != null && attachedHost.equals(action.actingMinionId());
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 bleed from Shattered Mirror");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(actor ->
                                            LibraryCardSupport.attachEffectCardTo(game, eff, actor, actor.controllerId()));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(canAttachMirror))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(actor ->
                                            LibraryCardSupport.attachEffectCardTo(game, eff, actor, actor.controllerId()));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(canAttachMirror))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Shattered Mirror")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 1));
                                    action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null))));
    }

/**
     * Builds {@code Shilmulo Deception} ({@code 101766}): when another minion you control blocks,
     * before block resolution: {@code [chi]} swap this vampire in as the blocking minion;
     * {@code [CHI]} as above, with 1 optional maneuver on round 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shilmuloDeception(String id) {
        BiPredicate<Game, View> anotherControlledBlocks = allOf(
                isReadyToReact(), blockingMinionControlledByController(), not(isBlockingMinion()));
        return CardBuilder.create(id)
                .name("Shilmulo Deception")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("chi")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .ifPresent(sid -> action.set(Attributes.BLOCKING_MINION, sid))))
                        .assignable(vampireWith("chi"))
                        .usable(anotherControlledBlocks))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .ifPresent(sid -> action.set(Attributes.BLOCKING_MINION, sid)))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":maneuver")))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(anotherControlledBlocks));
    }

/**
     * Builds {@code Sins of the Cauchemar} ({@code 101783}): 1 blood; {@code [aus]} +1 intercept;
     * {@code [AUS]} attach to acting vampire (you keep control; this reacting vampire gets +1
     * intercept when attached vampire bleeds you; attached vampire can burn as a directed action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sinsOfTheCauchemar(String id) {
        return CardBuilder.create(id)
                .name("Sins of the Cauchemar")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sins of the Cauchemar"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .filter(a -> isVampire().test(game, a))
                                        .ifPresent(actor -> {
                                            LibraryCardSupport.attachEffectCardTo(game, eff, actor,
                                                    eff.effectPlayerId().orElse(eff.controllerId()));
                                            eff.optionalId(Attributes.SOURCE_CARD)
                                                    .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                                    .ifPresent(c -> eff.subjectId()
                                                            .ifPresent(sid -> c.set(Attributes.OPTION, sid.toString())));
                                        })))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveAction(),
                                ReactionCardHelpers.actingMinionMatches(isVampire()))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Sins of the Cauchemar: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sins of the Cauchemar"))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().toString().equals(provider.optionalString(Attributes.OPTION).orElse(null))
                                && game.view().currentAction()
                                        .map(a -> a.actingMinionId()
                                                .equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                        .orElse(false)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Sins of the Cauchemar")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.PROVIDER)
                                        .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                        .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null))));
    }

/**
     * Builds {@code Sonar} ({@code 101824}): do not replace until discard phase;
     * {@code [pro]} +1 intercept during directed action; {@code [PRO]} +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sonar(String id) {
        return ReactionCardHelpers.reactionCard(id, "Sonar", "pro", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sonar"))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sonar"))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())));
    }

/**
     * Builds {@code Speak with Spirits} ({@code 101840}): {@code [ani]} +1 intercept during bleed;
     * {@code [spi]} +1 intercept; {@code [SPI]} locked vampire unlocks and attempts to block (and
     * optional 1-blood mode for +1 intercept).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder speakWithSpirits(String id) {
        return CardBuilder.create(id)
                .name("Speak with Spirits")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
                        .reaction(ReactionCardHelpers.unlockAndAttemptBlockEffect())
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

private static void stealOneBloodOrLife(Game game, View striker, View target) {
        if (isVampire().test(game, target)) {
            int cur = target.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= 1) {
                StandardGameActions.payBlood(target, 1);
                StandardGameActions.gainBloodCapped(striker, 1);
            }
        } else {
            int cur = target.optionalInteger(Attributes.LIFE, 0);
            if (cur >= 1) {
                LibraryCardSupport.burnBloodOrLife(game, target, 1);
                StandardGameActions.gainBloodCapped(striker, 1);
            }
        }
    }

/**
     * Builds {@code Strix} ({@code 101887}): 1 blood, burn option; {@code [str]} +1 intercept (even
     * if not needed) and unlock at end of action if block succeeds; {@code [STR]} when a bleed
     * against you is about to succeed, bleed burns 0 pool (still successful), lock reacting
     * vampire and enter combat with acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder strix(String id) {
        return CardBuilder.create(id)
                .name("Strix")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("str")
                .bloodCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Strix")
                                .evenIfNotNeeded()
                                .onBlocked((game, action, eff) -> {
                                    if (eff.subjectId().equals(action.blockingMinionId())) {
                                        eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                    }
                                }))
                        .assignable(vampireWith("str"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    StandardGameActions.reduceBleedToZeroOnAttach(game, action, eff);
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (reactor != null) {
                                        reactor.set(Attributes.LOCKED, true);
                                    }
                                    if (reactor != null && actor != null) {
                                        LibraryCardSupport.queueStandaloneCombat(game, reactor.id(), actor.id());
                                    }
                                }))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                isBleedAction(), isDirectedAtController())));
    }

/**
     * Builds {@code Surprise Influence} ({@code 101909}): requires ready vampire; during referendum, +2 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder surpriseInfluence(String id) {
        return ReactionCardHelpers.reactionCard(id, "Surprise Influence", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Surprise Influence"))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), LibraryCardSupport.referendumVotingWindow())));
    }

/**
     * Builds {@code Tainted Vitae} ({@code 101926}): 2 blood, Ministry; when a vampire controlled
     * by your predator hunts: +2 hunt and attach to them (you keep control; attached vampire must
     * burn +1 blood to bleed you).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder taintedVitae(String id) {
        return CardBuilder.create(id)
                .name("Tainted Vitae")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Ministry")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.HUNT_AMOUNT, 2, "+2 hunt from Tainted Vitae")
                                .onSuccess((game, action, eff) -> action.actingMinion().ifPresent(actor ->
                                        LibraryCardSupport.attachEffectCardTo(game, eff, actor,
                                                eff.effectPlayerId().orElse(eff.controllerId())))))
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(readyToReactWithBlood(2), isHuntAction(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.actingPlayerId()
                                                .equals(game.view().player(subject.controllerId()).predatorId()))
                                        .orElse(false))))
                .trigger(TriggerDefinitionBuilder.create(id + ":bleed_tax")
                        .name("Tainted Vitae: Bleed Blood Tax")
                        .type(TriggerType.ACTION_DECLARED)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> {
                            View provider = trigger.source(game).orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || !provider.isInPlay() || action == null
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            if (provider.controllerId().equals(action.targetPlayerId().orElse(null))) {
                                action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                            }
                        }));
    }

/**
     * Builds {@code Taking the Skin: Vulture} ({@code 101929}): 1 blood, Skin; {@code [abo]}
     * Reflex cancel frenzy card; {@code [abo]} +1 intercept, attach for Flight (max 1 skin, burn
     * during next unlock phase); {@code [ABO]} same plus 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder takingTheSkinVulture(String id) {
        BiPredicate<Game, View> noSkinAttached = (game, subject) -> subject.attachedViews().stream()
                .noneMatch(v -> v.optionalCard()
                        .map(c -> "Skin".equalsIgnoreCase(c.get(Card.SUBTYPE))
                                || c.name().startsWith("Taking the Skin:"))
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Taking the Skin: Vulture")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .subtype("Skin")
                .disciplines("abo")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat_maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .gameAction(reflexCancelFrenzyAction("abo", 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Taking the Skin: Vulture")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subj -> {
                                    LibraryCardSupport.attachEffectCardTo(game, eff, subj, subj.controllerId());
                                    subj.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                })))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(), noSkinAttached)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Taking the Skin: Vulture")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subj -> {
                                    LibraryCardSupport.attachEffectCardTo(game, eff, subj, subj.controllerId());
                                    subj.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                })))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(), noSkinAttached)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Taking the Skin: Vulture: Burn During Unlock Phase")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                                (game, s) -> game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p))));
    }

/**
     * Builds {@code Terra Incognita} ({@code 101959}): ready Laibon (no ready non-Laibon vampires
     * you control); reduce a bleed against you by a non-Laibon predator minion by 1, OR burn 1
     * blood to cancel a bleed-retarget card played by a non-Laibon as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder terraIncognita(String id) {
        BiPredicate<Game, View> onlyLaibonControlled = (game, subject) -> game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && subject.controllerId().equals(v.controllerId()))
                .allMatch(v -> hasSect(Sect.LAIBON).test(game, v));
        return CardBuilder.create(id)
                .name("Terra Incognita")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Terra Incognita"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyToReact(), onlyLaibonControlled,
                                isBleedAction(), isDirectedAtController(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.actingPlayerId()
                                                .equals(game.view().player(subject.controllerId()).predatorId())
                                                && a.actingMinion()
                                                        .map(m -> !hasSect(Sect.LAIBON).test(game, m))
                                                        .orElse(false))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), canPayBlood(1), onlyLaibonControlled,
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> isCancelWindowBleedRetargetByNonLaibon(game)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code The Mole} ({@code 101233}): ready Anarch, non-Anarch minion acting;
     * {@code [ani]} locked vampire unlocks and attempts to block; {@code [cel]} +1 intercept if
     * acting minion lacks {@code [cel]}; {@code [dom]} when bled by a younger vampire, lock to
     * fail the action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theMole(String id) {
        BiPredicate<Game, View> nonAnarchActing = ReactionCardHelpers.actingMinionMatches(not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("The Mole")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("ani cel dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("ani")))
                        .usable(allOf(StandardGameActions::canMinionAttemptUnlockBlock, nonAnarchActing)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from The Mole"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("cel")))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), nonAnarchActing,
                                ReactionCardHelpers.actingMinionMatches((g, a) -> !LibraryCardSupport.hasDisciplineLevel(a, "cel", false)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("dom")))
                        .usable(allOf(isReadyAndUnlocked(), isBleedAction(), isDirectedAtController(),
                                nonAnarchActing, actingMinionIsYoungerVampire())));
    }

/**
     * Builds {@code Their Master's Voice} ({@code 101967}): Tremere / Tremere antitribu, usable
     * locked; unlock a gargoyle creature ally or ready slave Gargoyle you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theirMastersVoice(String id) {
        return CardBuilder.create(id)
                .name("Their Master's Voice")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
    private static CardBuilder touchOfPain(String id) {
        BiPredicate<Game, View> bleedSucceededOrRefPassed = (game, s) ->
                (LibraryCardSupport.isActionSucceeded().test(game, s) && isBleedAction().test(game, s)
                        && isDirectedAtController().test(game, s))
                        || game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POST_REFERENDUM)
                                .flatMap(ReferendumView::outcome)
                                .map(o -> o == ReferendumOutcome.PASSED)
                                .orElse(false);
        return CardBuilder.create(id)
                .name("Touch of Pain")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
     * Builds {@code Treachery} ({@code 102014}): during a referendum before votes and ballots are
     * cast: {@code [pre]} if it passes, the caller burns 1 pool; {@code [PRE]} same plus every
     * other Methuselah who cast votes or ballots FOR burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder treachery(String id) {
        return CardBuilder.create(id)
                .name("Treachery")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        ref.callingPlayer().ifPresent(caller -> ReactionCardHelpers.burnPool(game, caller, 1));
                                    }
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), ReactionCardHelpers.beforeAnyVotesOrBallotsCast())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        Set<UUID> victims = new LinkedHashSet<>();
                                        victims.add(ref.callingPlayerId());
                                        for (ReferendumView.CastVote v : ref.castVotes()) {
                                            if (v.side() == VoteSide.FOR) {
                                                victims.add(v.playerId());
                                            }
                                        }
                                        for (ReferendumView.CastBallotEntry b : ref.castBallots()) {
                                            if (b.side() == VoteSide.FOR) {
                                                victims.add(b.playerId());
                                            }
                                        }
                                        for (UUID pid : victims) {
                                            ReactionCardHelpers.burnPool(game, game.view().player(pid), 1);
                                        }
                                    }
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReadyToReact(), ReactionCardHelpers.beforeAnyVotesOrBallotsCast())));
    }

/**
     * Builds {@code Undying Thirst} ({@code 102069}): Baali, burn option; when this Baali blocks,
     * before block resolution, attach to acting vampire (restricting them to diablerie while any
     * diablerizable vampire is in torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder undyingThirst(String id) {
        return CardBuilder.create(id)
                .name("Undying Thirst")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .filter(a -> isVampire().test(game, a))
                                        .ifPresent(actor -> {
                                            LibraryCardSupport.attachEffectCardTo(game, eff, actor, actor.controllerId());
                                            actor.set(Attributes.OPTION, "undying_thirst");
                                        })))
                        .assignable(vampireOfClan("Baali"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), ReactionCardHelpers.actingMinionMatches(isVampire()))));
    }

/**
     * Builds {@code Unseen Hibernation} ({@code 102081}): 1 blood, Reflex; {@code [abo]} cancel
     * frenzy; {@code [abo]} during action directed at this vampire by non-older minion, action
     * fails; {@code [ABO]} same, usable by locked vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder unseenHibernation(String id) {
        BiPredicate<Game, View> directedAtSelfByNonOlder = (game, subject) -> {
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || !action.isDirected()) {
                return false;
            }
            boolean targetsSelf = action.optionalId(Attributes.TARGET_MINION)
                    .map(subject.id()::equals)
                    .orElse(false);
            if (!targetsSelf) {
                return false;
            }
            View actor = action.actingMinion().orElse(null);
            if (actor == null) {
                return false;
            }
            return !isVampire().test(game, actor)
                    || actor.integerValue(Attributes.CAPACITY, 0).value()
                            <= subject.integerValue(Attributes.CAPACITY, 0).value();
        };
        return CardBuilder.create(id)
                .name("Unseen Hibernation")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .reflex()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(LibraryCardSupport.reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(readyToReactWithBlood(1), directedAtSelfByNonOlder)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), directedAtSelfByNonOlder)));
    }

/**
     * Builds {@code Veil of Silence} ({@code 102096}): cost 1, usable when successfully blocking;
     * {@code [qui]} first strike with hand and melee weapon strikes round 1; {@code [QUI]} as above
     * and acting minion cannot dodge round 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder veilOfSilence(String id) {
        String infCombatId = id + ":inf_combat";
        String supCombatId = id + ":sup_combat";
        return CardBuilder.create(id)
                .name("Veil of Silence")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
     * Builds {@code Veiled Sight} ({@code 102098}): 2 blood, blocking vampire; {@code [chi]}
     * reduce acting minion's stealth to 0; {@code [CHI]} as above, plus strike: steal 1 blood or
     * life (becoming blood) in resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder veiledSight(String id) {
        return CardBuilder.create(id)
                .name("Veiled Sight")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("chi")
                .bloodCost(2)
                .combatEffect(CombatEffectDefinition.builder(id + ":steal")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":steal_s", StrikeKind.SPECIAL)
                                .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    View target = striker != null
                                            ? LibraryCardSupport.findView_ReactionWave18(game, combat.opposingMinionId(striker.id())).orElse(null)
                                            : null;
                                    if (target != null && striker != null) {
                                        stealOneBloodOrLife(game, striker, target);
                                    }
                                })
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action)))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyToReactWithBlood(2), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":steal")))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(2), isBlockingMinion())));
    }

/**
     * Builds {@code Vendetta} ({@code 102101}): Brujah antitribu; when a minion bleeds you for 3
     * or more, attach to acting minion: Brujah antitribu get +1 strength in combat with attached
     * minion and may enter combat with them as a directed action; burn if attached minion enters
     * torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vendetta(String id) {
        return CardBuilder.create(id)
                .name("Vendetta")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .clan("Brujah antitribu")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STRENGTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null) {
                            return false;
                        }
                        Game game = provider.game();
                        if (!vampireOfClan("Brujah antitribu").test(game, host)) {
                            return false;
                        }
                        UUID markedId = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                        return markedId != null && game.view().currentCombat()
                                .filter(c -> c.isCombatant(host.id()) && c.isCombatant(markedId))
                                .isPresent();
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 strength from Vendetta");
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .name("Vendetta: Burn on Torpor")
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
                                .onSuccess((game, action, eff) -> action.actingMinion().ifPresent(actor ->
                                        LibraryCardSupport.attachEffectCardTo(game, eff, actor,
                                                eff.effectPlayerId().orElse(eff.controllerId())))))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(),
                                (game, s) -> game.view().currentAction()
                                        .map(a -> a.bleedAmount() >= 3)
                                        .orElse(false))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Vendetta: Enter Combat")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View card = action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .orElse(null);
                                    UUID hostId = card != null ? card.optionalId(Attributes.ATTACHED_TO).orElse(null) : null;
                                    if (hostId != null) {
                                        action.set(Attributes.TARGET_MINION, hostId);
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                                        .map(host -> isReady().test(game, host)
                                                && !host.controllerId().equals(subject.controllerId()))
                                        .orElse(false)));
    }

/**
     * Builds {@code Voice of Madness} ({@code 102129}): 1 blood; when blocking an ally or younger
     * vampire before block resolution: {@code [dem]} lock reacting vampire & end action;
     * {@code [DEM]} also acting minion burns 1 blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder voiceOfMadness(String id) {
        return CardBuilder.create(id)
                .name("Voice of Madness")
                .type(ReactionCardHelpers.REACTION_TYPE)
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> LibraryCardSupport.findView_ReactionWave18(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> LibraryCardSupport.burnBloodOrLife(game, a, 1));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), ReactionCardHelpers.actingMinionIsAllyOrYounger())));
    }

/**
     * Builds {@code Voices of the Castle} ({@code 102130}): {@code [tha]} burn 1 blood for +1
     * intercept; {@code [vis]} +1 intercept; {@code [VIS]} reduce bleed against you by 2.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder voicesOfTheCastle(String id) {
        return CardBuilder.create(id)
                .name("Voices of the Castle")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
     * Builds {@code Winged Second} ({@code 102186}): {@code [fli]} Reaction — usable when
     * another minion you control enters combat with a minion without Flight. Lock this minion;
     * during normal strike resolution in that combat, this minion makes a hand or melee weapon
     * strike (as if at close range) on the opposing minion unless dodged.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wingedSecond(String id) {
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
     * Builds {@code Wrong and Crosswise} ({@code 102197}): cost 1; {@code [dem]} reduce bleed
     * against you by 2; {@code [DEM]} polling step: +4 votes against the referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wrongAndCrosswise(String id) {
        return CardBuilder.create(id)
                .name("Wrong and Crosswise")
                .type(ReactionCardHelpers.REACTION_TYPE)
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
}
