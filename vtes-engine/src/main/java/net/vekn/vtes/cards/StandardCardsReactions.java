package net.vekn.vtes.cards;

import java.util.Map;
import java.util.Optional;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionResolutionEffect;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Reaction library cards.
 */
final class StandardCardsReactions {

    private StandardCardsReactions() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
        registerPart5(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100005")
                .name("Abandoning the Flesh")
                .type("Combat / Reaction")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dem"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))));

        add(cards, CardBuilder.create("100092")
                .name("Army of Apparitions")
                .type("Reaction")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100118")
                .name("Aversion")
                .type("Reaction")
                .disciplines("val cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100122")
                .name("Babble")
                .type("Reaction")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102218")
                .name("Bait and Switch")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                        .usable(allOf(
                                isReadyToReact(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argumentValidator(Attributes.TARGET_PLAYER,
                                StandardGameActions.bleedRedirectTargetValidator())));

        add(cards, CardBuilder.create("100132")
                .name("Banner of Neutrality")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Banner of Neutrality"))
                        .assignable(allOf(isVampire(), hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                        .usable(allOf(
                                isReadyToReact(),
                                isBleedAction(),
                                isDirectedAtController(),
                                actingMinionMatches(allOf(isVampire(), hasAnySect(Sect.CAMARILLA, Sect.SABBAT)))))));

        add(cards, CardBuilder.create("100161")
                .name("Bind the Night-Walker")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100171")
                .name("Black Sunrise")
                .type("Reaction")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), isLocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), isLocked()))));

        add(cards, CardBuilder.create("100189")
                .name("Bliss")
                .type("Combat / Reaction")
                .disciplines("dom pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("dom", "pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("dom", "pre")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("dom", "pre")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100224")
                .name("Bloodstorm of Chorazin")
                .type("Reaction")
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Baali")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100272")
                .name("Burnt Offerings")
                .type("Reaction")
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100283")
                .name("Camaraderie")
                .type("Reaction")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("san")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100293")
                .name("Car Bomb")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100295")
                .name("Cardinal Sin: Failure of Mission")
                .type("Reaction")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT)))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100296")
                .name("Cardinal Sin: Insubordination")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100308")
                .name("Cats' Guidance")
                .type("Reaction")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usableAfterBlocking()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), isLocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Cats' Guidance"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("100404")
                .name("Conflict of Interests")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100406")
                .name("Confusion of the Eye")
                .type("Reaction")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100417")
                .name("Consume the Dead")
                .type("Action / Reaction")
                .clan("Nagaraja")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Nagaraja")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Nagaraja")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100432")
                .name("Coterie Tactics")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100437")
                .name("Covincraft")
                .type("Reaction")
                .clan("Kiasyd")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Kiasyd")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100447")
                .name("Crimson Fury")
                .type("Combat / Reaction")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("100498")
                .name("Darksight")
                .type("Reaction")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102219")
                .name("Deep Ecology")
                .type("Reaction")
                .disciplines("ani for pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Deep Ecology"))
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Deep Ecology"))
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(isVampire(), hasDiscipline("pro"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))
                        .variableBloodCost((game, av) -> 1)));

        add(cards, CardBuilder.create("100518")
                .name("Deflection")
                .type("Reaction")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argumentValidator(Attributes.TARGET_PLAYER, StandardGameActions.bleedRedirectTargetValidator()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(false)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argumentValidator(Attributes.TARGET_PLAYER, StandardGameActions.bleedRedirectTargetValidator())));

        add(cards, CardBuilder.create("100519")
                .name("Delaying Tactics")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ReferendumView::cancel)))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("100523")
                .name("Denial of Aphrodite's Favor")
                .type("Combat / Reaction")
                .disciplines("dom for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("dom", "for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("dom", "for")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("dom", "for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("dom", "for")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100532")
                .name("Detect Authority")
                .type("Reaction")
                .disciplines("ani ser tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ser"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("tha"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100534")
                .name("Determine")
                .type("Reaction")
                .disciplines("viz")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isImbued(), hasDiscipline("viz")))
                        .usable(allOf(isReadyToReact(), canPayConviction(1)))));

        add(cards, CardBuilder.create("100542")
                .name("Diabolic Lure")
                .type("Reaction")
                .disciplines("dai aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"), isInfernal()))
                        .usable(isReadyToReact())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasClan("Ravnos")))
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
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("ani"),
                                hasClan("Ravnos")))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock)
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.DOGGED_PURSUIT_INTERCEPT)
                        .name("Dogged Pursuit: Burn for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Dogged Pursuit")
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && Optional.of(subject.id()).equals(provider.attachedToId()))));

        add(cards, CardBuilder.create("100578")
                .name("Draba")
                .type("Action / Reaction")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100586")
                .name("Dread Gaze")
                .type("Reaction")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100598")
                .name("Eagle's Sight")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eagle's Sight"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .ignoresBlockingRestrictions())
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(canDeclareCrossTableBlock())));

        add(cards, CardBuilder.create("100599")
                .name("Ears of the Hare")
                .type("Reaction")
                .disciplines("spi pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100610")
                .name("Ecstasy")
                .type("Reaction")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100618")
                .name("Elder Intervention")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Elder Intervention")
                                .onAttach((game, action, effect) -> effect.effectPlayerId()
                                        .ifPresent(pid -> game.view().player(pid).addDelayedActionReplacement())))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                canGainIntercept(),
                                isBleedAction(),
                                isDirectedAtController(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.attachedEffects().stream().noneMatch(e ->
                                                java.util.Optional.of(subject.id()).equals(e.subjectId())
                                                        && "101343".equals(e.optionalCardId().orElse(null))))
                                        .orElse(false)))));

        add(cards, CardBuilder.create("100619")
                .name("Elder Kindred Network")
                .type("Reaction")
                .clan("Ventrue")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Ventrue")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100621")
                .name("Elder Michaelis's Hold")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100628")
                .name("Eluding the Arms of Morpheus")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100644")
                .name("Enhanced Senses")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Enhanced Senses"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Enhanced Senses"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("100648")
                .name("Ensconced")
                .type("Action / Reaction")
                .disciplines("vis")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102319")
                .name("Ensnare a Beast")
                .type("Reaction")
                .disciplines("ani cel")
                .combatEffect(CombatEffectDefinition.builder("102319:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .costModifier(context -> {
                            if (context == null || context.game() == null || context.payingMinion() == null
                                    || context.card() == null) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean isStrikeCard = context.card().definedCombatEffectDefinitions().stream()
                                    .anyMatch(d -> d.strikeDefinition().isPresent());
                            if (!isStrikeCard) {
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("ani", "cel"),
                                hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "102319:combat")))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("ani", "cel"),
                                hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("100668")
                .name("Evil Eye")
                .type("Combat / Reaction")
                .disciplines("mal")
                .bloodCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("mal")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("mal")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100675")
                .name("Extortion")
                .type("Reaction")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100680")
                .name("Eyes of Argus")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Eyes of Argus"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject())
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(
                                isReady(),
                                isLocked(),
                                not(isAwakeForCurrentAction()),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("100683")
                .name("Eyes of the Beast")
                .type("Reaction")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100684")
                .name("Eyes of the Dead")
                .type("Reaction")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100685")
                .name("Eyes of the Night")
                .type("Reaction")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(isReadyToReact())));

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
                                            boolean blockedByThis = action.outcome().orElse(ActionOutcome.FAILED)
                                                    == ActionOutcome.BLOCKED
                                                    && effect.subjectId().equals(action.blockingMinionId());
                                            if (!blockedByThis) {
                                                effect.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                            }
                                        })))
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock)));

        add(cards, CardBuilder.create("100690")
                .name("Faerie Wards")
                .type("Reaction")
                .disciplines("myt aus")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100694")
                .name("Falcon's Eye")
                .type("Reaction")
                .disciplines("spi ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Falcon's Eye"))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1), canGainIntercept()))
                        .variableBloodCost((game, av) -> 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Falcon's Eye"))
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .ignoresBlockingRestrictions())
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(canDeclareCrossTableBlock())));

        add(cards, CardBuilder.create("100699")
                .name("Familial Bond")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100705")
                .name("Fast Reaction")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100706")
                .name("Fata Amria")
                .type("Combat / Reaction")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100729")
                .name("Fillip")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100730")
                .name("Final Loosening")
                .type("Reaction")
                .disciplines("aus dem for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100755")
                .name("Folderol")
                .type("Reaction")
                .disciplines("myt aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100757")
                .name("Follow the Blood")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100760")
                .name("Forced Awakening")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject()
                                .onResolution((game, action, effect) -> {
                                    boolean blockedBySubject = action.outcome()
                                            .map(outcome -> outcome == ActionOutcome.BLOCKED)
                                            .orElse(false)
                                            && effect.subjectId().equals(action.blockingMinionId());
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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1), isDirectedAtController()))));

        add(cards, CardBuilder.create("100778")
                .name("Foul Blood")
                .type("Reaction")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100792")
                .name("Friend of Mine")
                .type("Reaction")
                .disciplines("for nec obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("nec"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100797")
                .name("Funeral Wake")
                .type("Reaction")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100815")
                .name("Gestalt")
                .type("Reaction")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("san")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100835")
                .name("Glare of Lies")
                .type("Reaction")
                .disciplines("aus obe")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "obe")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "obe")))
                        .usable(isReadyToReact())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "100863:maneuver")))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("100868")
                .name("Guardian Vigil")
                .type("Reaction")
                .disciplines("aus cel for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAllDisciplines("aus", "cel"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAllDisciplines("aus", "for"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAllDisciplines("cel", "for"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAllDisciplines("aus", "cel", "for"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100887")
                .name("Hard Case")
                .type("Reaction")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100920")
                .name("Hide the Heart")
                .type("Reaction")
                .disciplines("val aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100948")
                .name("Ignis Fatuus")
                .type("Reaction")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100957")
                .name("Immaculate Vitae")
                .type("Reaction")
                .disciplines("qui")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReadyToReact(), isPredatorActing(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Instinctive Reaction")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "100995:maneuver")))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReadyToReact(), isPredatorActing(), canGainIntercept()))));

        add(cards, CardBuilder.create("100998")
                .name("Internal Recursion")
                .type("Reaction")
                .disciplines("tem pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("tem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101009")
                .name("Iron Heart")
                .type("Reaction")
                .disciplines("pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("pot", "pre")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pot", "pre")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101010")
                .name("Irregular Protocol")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101038")
                .name("Keep it Simple")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101049")
                .name("Kindred Coercion")
                .type("Reaction")
                .disciplines("dom")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101058")
                .name("King's Favor")
                .type("Reaction")
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Guruhi")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101088")
                .name("Legacy of Power")
                .type("Reaction")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(isReadyToReact(), canPayBlood(3)))));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101093")
                .name("Legwork")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101126")
                .name("Lost in Translation")
                .type("Reaction")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101130")
                .name("Loyalist")
                .type("Reaction")
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Ventrue antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101156")
                .name("Malkavian Rider Clause")
                .type("Reaction")
                .clan("Malkavian")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .assignable(allOf(isVampire(), hasClan("Malkavian")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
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
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Melange")
                                .resolutionEffect(new ActionResolutionEffect(
                                        ActionResolutionTiming.ON_BLOCKED, StandardGameActions::attachMelangeOnBlock)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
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

        add(cards, CardBuilder.create("101201")
                .name("Mental Maze")
                .type("Reaction")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101218")
                .name("Ministry")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101221")
                .name("Minor Irritation")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101227")
                .name("Mistaken Identity")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101259")
                .name("My Enemy's Enemy")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from My Enemy's Enemy"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedToPredatorsPredatorOnAttach()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(
                                isReadyToReact(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                canRedirectToPredatorsPredator()))));

        add(cards, CardBuilder.create("101274")
                .name("Nest of Eagles")
                .type("Reaction")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101275")
                .name("Netwar")
                .type("Reaction")
                .disciplines("aus chi dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("chi"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact())));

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
                        .strikeDefinition(net.vekn.vtes.effects.StrikeDefinition.builder(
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
                        .assignable(allOf(
                                isVampire(),
                                hasAllDisciplines("obf", "pre"),
                                hasClan("Ravnos")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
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
                        .assignable(allOf(
                                isVampire(),
                                hasAllSuperiorDisciplines("obf", "pre"),
                                hasClan("Ravnos")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101309")
                .name("Obedience")
                .type("Reaction")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction().onlyWhenBlocked())
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction().onlyWhenBlocked())
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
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
                        .assignable(allOf(isVampire(), hasDiscipline("pro"), hasClan("Tzimisce")))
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
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("pro"),
                                hasClan("Tzimisce")))
                        .usable(allOf(isDirectedAtController(), StandardGameActions::canMinionAttemptUnlockBlock))));

        add(cards, CardBuilder.create("101322")
                .name("Open Dossier")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101325")
                .name("Ophidian Gaze")
                .type("Reaction")
                .disciplines("pre ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("pre", "ser")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pre", "ser")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102230")
                .name("Organized Resistance")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Organized Resistance"))
                        .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                        .usable(allOf(
                                isReady(),
                                canGrantIntercept(),
                                blockingMinionControlledByController(),
                                (game, subject) -> game.view().currentAction()
                                        .flatMap(ActionView::blockingMinion)
                                        .map(blocker -> hasSect(Sect.ANARCH).test(game, blocker))
                                        .orElse(false)))
                        .argumentValidator(Attributes.TARGET_MINION,
                                StandardGameActions.blockingMinionTargetValidator(true, hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Organized Resistance")
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .map(game::getView)
                                        .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                        .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                        .map(ctrlId -> controlsMinionMatching(allOf(
                                                hasSect(Sect.ANARCH),
                                                StandardGameActions::canMinionAttemptUnlockBlock))
                                                .test(game, game.getView(ctrlId)))
                                        .orElse(false)))
                        .argumentValidator(Attributes.TARGET_MINION,
                                StandardGameActions.unlockAndBlockTargetValidator(hasSect(Sect.ANARCH)))));

        add(cards, CardBuilder.create("101343")
                .name("Pack Tactics")
                .type("Reaction")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102231")
                .name("Party Out Of Bounds")
                .type("Reaction")
                .disciplines("obf pre pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Party Out Of Bounds"))
                        .assignable(allOf(isVampire(), hasDiscipline("obf"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Party Out Of Bounds"))
                        .assignable(allOf(isVampire(), hasDiscipline("pre"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Party Out Of Bounds"))
                        .assignable(allOf(isVampire(), hasDiscipline("pro"), hasSect(Sect.ANARCH)))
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

        add(cards, CardBuilder.create("101381")
                .name("Peacemaker")
                .type("Reaction")
                .disciplines("obe pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("obe")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101406")
                .name("Poison Pill")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101413")
                .name("Political Backlash")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101428")
                .name("Power of All")
                .type("Reaction")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Precognition")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101475:prevent")))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("101477")
                .name("Predator's Communion")
                .type("Reaction")
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(allOf(isReady(), isLocked()))));

        add(cards, CardBuilder.create("102214")
                .name("Protected District")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Protected District"))
                        .assignable(allOf(isVampire(), hasTitle(Title.PRIMOGEN)))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES_AGAINST, 3, "+3 votes against from Protected District"))
                        .assignable(allOf(isVampire(), hasTitle(Title.PRIMOGEN)))
                        .usable(allOf(isReadyToReact(), inReferendumState(ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("101501")
                .name("Protection Racket")
                .type("Reaction")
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
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("101506")
                .name("Pseudo-Blindness")
                .type("Reaction")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101516")
                .name("Pulling Strings")
                .type("Reaction")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101521")
                .name("Purification")
                .type("Action / Reaction")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101531")
                .name("Quicken Sight")
                .type("Reaction")
                .disciplines("aus cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "cel")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "cel")))
                        .usable(isReadyToReact())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101547:press")))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReady(), isLocked(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101559")
                .name("Read the Winds")
                .type("Reaction")
                .disciplines("ani aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllDisciplines("ani", "aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("ani", "aus")))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101578")
                .name("Redirection")
                .type("Reaction")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(allOf(
                                isReadyToReact(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                actingMinionIsYoungerVampire(),
                                hasBleedRedirectTarget()))
                        .argumentValidator(Attributes.TARGET_PLAYER, StandardGameActions.bleedRedirectTargetValidator()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(allOf(
                                isReadyToReact(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                actingMinionMatches(isVampire()),
                                hasBleedRedirectTarget()))
                        .argumentValidator(Attributes.TARGET_PLAYER, StandardGameActions.bleedRedirectTargetValidator())));

        add(cards, CardBuilder.create("101581")
                .name("Reform Body")
                .type("Combat / Reaction")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("vic"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))));

        add(cards, CardBuilder.create("101623")
                .name("Revelation of Despair")
                .type("Reaction")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101633")
                .name("Rewind Time")
                .type("Reaction")
                .disciplines("tem pre")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("tem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101651")
                .name("Rooftop Shadow")
                .type("Reaction")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Rooftop Shadow"))
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                canGainIntercept(),
                                not(actingMinionMatches(hasDiscipline("cel"))))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Rooftop Shadow"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                canGainIntercept(),
                                not(actingMinionMatches(hasSuperiorDiscipline("cel")))))));

        add(cards, CardBuilder.create("101674")
                .name("Salt of Thoth")
                .type("Reaction")
                .clan("Tremere")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Tremere")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101683")
                .name("Savannah Runner")
                .type("Reaction")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.LAIBON)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("cel"),
                                hasSect(Sect.LAIBON)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101691")
                .name("Scobax")
                .type("Reaction")
                .disciplines("str pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("str")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("str")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101701")
                .name("Scry the Hearthstone")
                .type("Reaction")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101706")
                .name("Second Tradition: Domain")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition: Domain"))
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition: Domain")
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(subject -> subject.set(Attributes.LOCKED, false))))
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                        .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock))
                        .variableBloodCost((game, av) -> 1)));

        add(cards, CardBuilder.create("101717")
                .name("Sense the Savage Way")
                .type("Reaction")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sense the Savage Way"))
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasMinCapacity(7)))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("ani"),
                                hasMinCapacity(7)))
                        .usable(StandardGameActions::canMinionAttemptUnlockBlock)));

        add(cards, CardBuilder.create("102339")
                .name("Sentry Signal")
                .type("Reaction")
                .disciplines("ani tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("ani", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(canPayBlood(1), StandardGameActions::canMinionAttemptUnlockBlock)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -3, "-3 bleed from Sentry Signal"))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("ani", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101730")
                .name("Set's Call")
                .type("Reaction")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102294")
                .name("Shadow Sentinel")
                .type("Reaction")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject()
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> s.set(Attributes.SHADOW_SENTINEL_PLAYED, true))))
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                        .usable(allOf(
                                isReady(),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM)),
                                (game, subject) -> subject != null
                                        && !subject.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false)
                                        && game != null
                                        && game.views().anyMatch(v -> StandardGameActions.isEligibleShadowSentinelAlly(
                                                game, v, subject.controllerId()))))));

        add(cards, CardBuilder.create("101754")
                .name("Shape Mastery")
                .type("Combat / Reaction")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101758")
                .name("Shattered Mirror")
                .type("Reaction")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101766")
                .name("Shilmulo Deception")
                .type("Reaction")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101783")
                .name("Sins of the Cauchemar")
                .type("Reaction")
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101824")
                .name("Sonar")
                .type("Reaction")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101837")
                .name("Sound of a Breaking Oath")
                .type("Action / Reaction")
                .disciplines("aus dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "dom")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "dom")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101840")
                .name("Speak with Spirits")
                .type("Reaction")
                .disciplines("spi ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(allOf(isReady(), isLocked()))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spirit's Touch")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101850:maneuver")))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("101864")
                .name("Steadfastness")
                .type("Reaction")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Steadfastness"))
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Steadfastness"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101887")
                .name("Strix")
                .type("Reaction")
                .disciplines("str")
                .bloodCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("str")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("str")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101899")
                .name("Summon Spirit Beast")
                .type("Combat / Reaction")
                .disciplines("spi ani")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101906")
                .name("Supernatural Resistance")
                .type("Combat / Reaction")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101909")
                .name("Surprise Influence")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101926")
                .name("Tainted Vitae")
                .type("Reaction")
                .clan("Ministry")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101929")
                .name("Taking the Skin: Vulture")
                .type("Reaction")
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101948")
                .name("Telepathic Counter")
                .type("Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Telepathic Counter"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Telepathic Counter"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101949")
                .name("Telepathic Misdirection")
                .type("Reaction")
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Telepathic Misdirection"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                hasBleedRedirectTarget()))
                        .argumentValidator(Attributes.TARGET_PLAYER, StandardGameActions.bleedRedirectTargetValidator())));

        add(cards, CardBuilder.create("101959")
                .name("Terra Incognita")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100505")
                .name("The Deadliest Sin")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isVampire())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101233")
                .name("The Mole")
                .type("Reaction")
                .disciplines("ani cel dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isLocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dom"), hasSect(Sect.ANARCH)))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101307")
                .name("The Oath")
                .type("Combat / Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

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
                        .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1), isDirectedAtController(), canGainIntercept()))));

        add(cards, CardBuilder.create("101967")
                .name("Their Master's Voice")
                .type("Reaction")
                .clan("Tremere / Tremere antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasAnyClan("Tremere", "Tremere antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101999")
                .name("Touch of Pain")
                .type("Reaction")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102000")
                .name("Tourette's Voice")
                .type("Reaction")
                .disciplines("mel aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                        .assignable(allOf(isVampire(), hasDiscipline("mel")))
                        .usable(allOf(isReadyToReact(), canGrantIntercept(), blockingMinionControlledByController()))
                        .argumentValidator(Attributes.TARGET_MINION,
                                StandardGameActions.blockingMinionTargetValidator(true)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                        .usable(allOf(isReadyToReact(), canGrantIntercept()))
                        .argumentValidator(Attributes.TARGET_MINION,
                                StandardGameActions.blockingMinionTargetValidator(false))));

        add(cards, CardBuilder.create("102014")
                .name("Treachery")
                .type("Reaction")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102016")
                .name("Treat the Sick Mind")
                .type("Action / Reaction")
                .disciplines("obe dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("obe")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102284")
                .name("Truth in Darkness")
                .type("Reaction")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Truth in Darkness"))
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Truth in Darkness")
                                .onAttach((game, action, effect) -> effect.set(
                                        Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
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

        add(cards, CardBuilder.create("102069")
                .name("Undying Thirst")
                .type("Reaction")
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Baali")))
                        .usable(isReadyToReact())));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102081")
                .name("Unseen Hibernation")
                .type("Reaction")
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102096")
                .name("Veil of Silence")
                .type("Reaction")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102098")
                .name("Veiled Sight")
                .type("Reaction")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReadyToReact(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102101")
                .name("Vendetta")
                .type("Reaction")
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasClan("Brujah antitribu")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102105")
                .name("Venetian Conference")
                .type("Reaction")
                .clan("Giovanni")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Venetian Conference"))
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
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
                        .assignable(allOf(isVampire(), hasAllDisciplines("obf", "pre")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions::reduceBleedToZeroOnAttach))
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("obf", "pre")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("102129")
                .name("Voice of Madness")
                .type("Reaction")
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102130")
                .name("Voices of the Castle")
                .type("Reaction")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102137")
                .name("Wake with Evening's Freshness")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                isLocked(),
                                not(isAwakeForCurrentAction()),
                                not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("102154")
                .name("Watch Commander")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Watch Commander"))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyToReact(), isDirectedAction(), canGainIntercept()))));

        add(cards, CardBuilder.create("102186")
                .name("Winged Second")
                .type("Reaction")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102197")
                .name("Wrong and Crosswise")
                .type("Reaction")
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                        .usable(allOf(isReadyToReact(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102379")
                .name("Emboldened Councilor")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasTitle(Title.PRIMOGEN)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasTitle(Title.PRIMOGEN)))
                        .usable(allOf(isReady(), isLocked()))));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
