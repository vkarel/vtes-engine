package net.vekn.vtes.cards.library.modifier;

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
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.TimedMinionRestrictions;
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
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.actingMinionMatches;
import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.asActionIsAnnounced;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNoBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isPoliticalAction;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notPlayedLimitedBleedModifier;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.referendumPassed;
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
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES, 3, "+3 votes from Absolute Tyranny"))
                                .assignable(allOf(vampireWithAll("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addNonPathVotePenalty("Power and the Inner Voice", 1))))
                                .assignable(allOf(vampireWithAllSuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addNonPathVotePenalty("Power and the Inner Voice", 1))))
                                .assignable(allOf(vampireWithAllSuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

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
                                .assignable(vampireOfClan("Harbinger of Skulls"))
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
                                                (g, act, eff) -> hasClan("Toreador").test(g, act.actingMinion())))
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
                                                (g, act, eff) -> hasClan("Toreador").test(g, act.actingMinion())))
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
                                .assignable(vampireOfClan("Lasombra"))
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
                                .modifier()
                                .assignable(allOf(vampireWith("pre"), hasMinCapacity(7)))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWithSuperior("pre"), hasMinCapacity(7)))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100097")
                        .name("The Art of Memory")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isVampire(), isBlackHand()))
                                .usable(isReady())));

        add(cards, asTheCrow("100102"));

        add(cards, auraAbsorption("100111"));

        add(cards, CardBuilder.create("100112")
                        .name("Aura of Invincibility")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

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
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))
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
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))
                                .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))));

        add(cards, backroomDeal("102370"));

        add(cards, CardBuilder.create("100144")
                        .name("Bear-Baiting")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(allOf(isReady(), canPayBlood(1)))));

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
                                .usable(allOf(isReady(), canPayBlood(2), not(isBleedAction())))));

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
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 4, "+4 votes from Bewitching Oration"))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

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
                                .modifier()
                                .assignable(vampireOfClan("Brujah antitribu"))
                                .usable(allOf(isReady(), canPayBlood(2)))));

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
                                        .onReferendumResolved(StandardGameActions::resolveBribesTally))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING)))));

        add(cards, burningTouch("100270"));

        add(cards, CardBuilder.create("100274")
                        .name("Business Pressure")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pre"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("pre"))
                                .usable(isReady())));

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
                                        .onAttach((game, action, effect) -> action.cancelByChangeOfTarget()))
                                .assignable(isMinion())
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion()))));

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
                                .modifier()
                                .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                .usable(isReady())));

        add(cards, circumspectRevelation("100350"));

        add(cards, claimingTheBody("100352"));

        add(cards, CardBuilder.create("100354")
                        .name("Clan Loyalty")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));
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
                                        actingMinionMatches(isVampire()),
                                        hasBlockingMinion(),
                                        (g, s) -> g != null && g.view().currentAction()
                                                .map(a -> a.intercept() >= a.stealth())
                                                .orElse(false)))));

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
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game != null && game.view().currentReferendum()
                                                .map(ref -> ref.castVotesFor() == 0
                                                        && ref.castVotesAgainst() == 0
                                                        && ref.ballotsFor() == 0
                                                        && ref.ballotsAgainst() == 0
                                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                                .orElse(false)))));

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
                                .modifier()
                                .assignable(vampireWith("vis"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("vis"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102288")
                        .name("Consign to Oblivion")
                        .type("Action Modifier")
                        .disciplines("obl")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .costModifier(ctx -> ctx.actionType() == GameActionType.REACTION
                                                ? CostModifier.CostDelta.blood(1)
                                                : CostModifier.CostDelta.ZERO))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.SELECT_BLOCKERS),
                                        hasNoBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .costModifier(ctx -> ctx.actionType() == GameActionType.REACTION
                                                ? CostModifier.CostDelta.blood(1)
                                                : CostModifier.CostDelta.ZERO)
                                        .onAttach((game, action, effect) -> action.set(
                                                Attributes.DELAY_REACTION_REPLACEMENT, true)))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.SELECT_BLOCKERS),
                                        hasNoBlockingMinion()))));

        add(cards, councilOfSeraphim("100433"));

        add(cards, crimethInc("100446"));

        add(cards, CardBuilder.create("100450")
                        .name("Crocodile's Tongue")
                        .type("Action Modifier")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> action.blockingMinion().ifPresent(blocker -> {
                                            boolean isAlly = blocker.optionalCard().map(Card::isAlly).orElse(false);
                                            int available = isAlly
                                                    ? blocker.optionalInteger(Attributes.LIFE, 0)
                                                    : blocker.optionalInteger(Attributes.BLOOD, 0);
                                            if (available >= 1) {
                                                if (isAlly) {
                                                    blocker.set(Attributes.LIFE, available - 1);
                                                } else {
                                                    StandardGameActions.payBlood(blocker, 1);
                                                }
                                            } else {
                                                effect.set(Attributes.TARGET_PLAYER, blocker.controller().id());
                                                effect.set(Attributes.TARGET_MINION, blocker.id());
                                            }
                                        }))
                                        .forbidsBlock((g, act, eff, cand) -> eff.optionalId(Attributes.TARGET_PLAYER)
                                                .map(pid -> pid.equals(cand.controller().id())
                                                        && !eff.optionalId(Attributes.TARGET_MINION)
                                                                .map(cand.id()::equals)
                                                                .orElse(false))
                                                .orElse(false)))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(
                                        isReady(),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (g, s) -> g.view().currentAction().flatMap(ActionView::blockingMinion)
                                                .map(blocker -> blocker.optionalCard().map(Card::isAlly).orElse(false)
                                                        || (blocker.optionalCard().map(Card::isVampire).orElse(false)
                                                                && blocker.optionalInteger(Attributes.CAPACITY, 0) < g.view()
                                                                        .currentAction().map(ActionView::actingMinion)
                                                                        .map(a -> a.optionalInteger(Attributes.CAPACITY, 0))
                                                                        .orElse(0)))
                                                .orElse(false))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> action.blockingMinion().ifPresent(blocker -> {
                                            boolean isAlly = blocker.optionalCard().map(Card::isAlly).orElse(false);
                                            int available = isAlly
                                                    ? blocker.optionalInteger(Attributes.LIFE, 0)
                                                    : blocker.optionalInteger(Attributes.BLOOD, 0);
                                            if (available >= 2) {
                                                if (isAlly) {
                                                    blocker.set(Attributes.LIFE, available - 2);
                                                } else {
                                                    StandardGameActions.payBlood(blocker, 2);
                                                }
                                            } else {
                                                action.failBlockAndLockOutController();
                                            }
                                        })))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        isReady(),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (g, s) -> g.view().currentAction().flatMap(ActionView::blockingMinion)
                                                .map(blocker -> blocker.optionalCard().map(Card::isAlly).orElse(false)
                                                        || (blocker.optionalCard().map(Card::isVampire).orElse(false)
                                                                && blocker.optionalInteger(Attributes.CAPACITY, 0) < g.view()
                                                                        .currentAction().map(ActionView::actingMinion)
                                                                        .map(a -> a.optionalInteger(Attributes.CAPACITY, 0))
                                                                        .orElse(0)))
                                                .orElse(false)))));

        add(cards, CardBuilder.create("100478")
                        .name("Cryptic Rider")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100492")
                        .name("Daring the Dawn")
                        .type("Action Modifier")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((g, act, eff, cand) -> cand.optionalCard().map(Card::isVampire).orElse(false))
                                        .onResolution((g, act, eff) -> {
                                            View v = act.actingMinion();
                                            StandardGameActions.applyNonCombatAggravatedDamage(g, v, 2);
                                        }))
                                .assignable(vampireWith("for"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((g, act, eff, cand) -> cand.optionalCard().map(Card::isVampire).orElse(false))
                                        .onResolution((g, act, eff) -> {
                                            View v = act.actingMinion();
                                            StandardGameActions.applyNonCombatAggravatedDamage(g, v, 1);
                                        }))
                                .assignable(vampireWithSuperior("for"))
                                .usable(isReady())));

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
                                .modifier()
                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                .usable(isReady())));

        add(cards, dirtyLittleSecrets("100547"));

        add(cards, CardBuilder.create("100550")
                        .name("Disarming Presence")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pre"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("pre"))
                                .usable(isReady())));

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
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(isReady())));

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
                                .modifier()
                                .assignable(vampireWith("pre"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("mel"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("mel"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100613")
                        .name("Edge of the World")
                        .type("Action Modifier")
                        .clan("Guruhi")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Guruhi"))
                                .usable(isReady())));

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
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(isReady())));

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
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isVampire(), hasMinCapacity(10)))
                                .usable(isReady())));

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
                                        .onAttach((game, action, effect) -> effect.set(
                                                Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(isReady())));

        add(cards, faeContortion("100689"));

        add(cards, CardBuilder.create("100697")
                        .name("False Resonance")
                        .type("Action Modifier")
                        .disciplines("chi")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("chi"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("chi"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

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
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Fever Pitch")
                                        .onAttach((game, action, effect) -> effect.set(
                                                Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)))
                                .assignable(allOf(vampireWithAnySuperior("for", "pre"), hasPath("Cathari")))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.FEVER_PITCH_FAIL_BLOCK)
                                .name("Fever Pitch: Burn to Fail Block")
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> {
                                            effect.optionalId(Attributes.SOURCE_CARD)
                                                    .map(game::getView)
                                                    .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                            action.failCurrentBlock();
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(isReady(), isBleedAction(), inActionState(ActionState.BLOCK_ATTEMPT)))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && Optional.of(subject.id()).equals(provider.attachedToId()))));

        add(cards, CardBuilder.create("100756")
                        .name("Follow the Alpha")
                        .type("Action Modifier")
                        .clan("Gangrel antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Gangrel antitribu"))
                                .usable(isReadyAndUnlocked())));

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
                                .assignable(allOf(vampireWith("dom"), hasClan("Salubri")))
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(allOf(vampireWithSuperior("dom"), hasClan("Salubri")))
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
                                            if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && actor.optionalBoolean(Attributes.LOCKED, false)
                                                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(actor, 1);
                                                actor.set(Attributes.LOCKED, false);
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
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pot"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("pot"))
                                .usable(isReady())));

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
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Form of the Bat")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.DEFENDING_MINION, "102223:combat")))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102224")
                        .name("Form of the Cobra")
                        .type("Action Modifier / Combat")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102224:strike")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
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
                                .modifier()
                                .assignable(vampireOfClan("Nosferatu antitribu"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100820")
                        .name("Ghouled")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100825")
                        .name("Gift of Bellona")
                        .type("Action Modifier")
                        .disciplines("val aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("aus"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("val"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("val"))
                                .usable(isReady())));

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
                                                                && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                        .ifPresent(vamp -> {
                                                            View ally = action.actingMinion();
                                                            if (ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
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
                                .assignable(allOf(vampireWith("obf"), hasClan("Ravnos")))
                                .usable(allOf(isReady(), not(isBleedAction()))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usableAfterBlocking()
                                        .onAttach(StandardGameActions::applyGoGetterContinue))
                                .assignable(allOf(vampireWithSuperior("obf"), hasClan("Ravnos")))
                                .usable(allOf(isReady(), not(isBleedAction()), canPayBlood(1)))));

        add(cards, CardBuilder.create("100849")
                        .name("The Grandest Trick")
                        .type("Action Modifier")
                        .clan("Kiasyd")
                        .bloodCost(2)
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Kiasyd"))
                                .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, theGuruhiAreTheLand("100873"));

        add(cards, ModifierCardHelpers.kholo("100874", "Guruhi Kholo", "Guruhi"));
    }

private static final String AM_COMBAT_TYPE = "Action Modifier / Combat";

private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);

private static BiPredicate<Game, View> actingCanGainStealth() {
        BiPredicate<Game, View> base = allOf(hasActiveAction(), hasImpulse(), hasBlockingMinion());
        return (game, subject) -> base.test(game, subject)
                && game.view().currentAction()
                        .map(a -> a.intercept() >= a.stealth())
                        .orElse(false);
    }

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
                        .usable(allOf(isReady(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING))))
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
        BiPredicate<Game, View> hasFlight = (game, subject) -> subject != null
                && subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() != null;
        return ModifierCardHelpers.modifierCard(id, "As the Crow", "fli", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    ModifierCardHelpers.markUsedThisTurn(game, actor, id);
                                }))
                        .assignable(allOf(isMinion(), hasFlight))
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
                                .noneMatch(e -> id.equals(e.optionalCardId().orElse(null))))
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
                                actingCanGainStealth(),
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
                                        CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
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
                        .assignable(isPlayer())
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
                .type(ModifierCardHelpers.AM_REACT_TYPE)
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
                .type(AM_COMBAT_TYPE)
                .disciplines("val tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":tha_strike")
                                .strikeDefinition(StrikeDefinition.builder(id + ":tha_s", StrikeKind.SPECIAL)
                                        .allowedRanges(Set.of(CombatRange.CLOSE))
                                        .damageType(DamageType.NORMAL)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID oppId = combat.opposingMinionId(striker.id());
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(oppId)
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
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
                                .onBlocked((game, action, eff) -> action.blockingMinion()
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
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReady(), isActingMinion(), hasBlockingMinion(), sabbatAttemptingBlock)));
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
            return actor != null && !actor.id().equals(subject.id())
                    && hasClan("Blood Brother").test(game, actor)
                    && hasClan("Blood Brother").test(game, subject);
        };
        return CardBuilder.create(id)
                .name("Claiming the Body")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWith("san"), hasClan("Blood Brother")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                hasBlockingMinion(), sameCircleBB)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan("Blood Brother")))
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
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), blockingMinionIsAlly())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> {
                                        b.set(Attributes.LOCKED, true);
                                        b.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), blockingMinionIsAlly())));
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
                .type(ModifierCardHelpers.AM_TYPE)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.blockingMinion().ifPresent(b -> {
                                    if (vampireOfSect(Sect.SABBAT).test(game, b)) {
                                        action.failCurrentBlock();
                                    } else {
                                        action.set(Attributes.INTERCEPT,
                                                action.optionalInteger(Attributes.INTERCEPT, 0) - 1);
                                    }
                                })))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT))));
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
        return CardBuilder.create(id)
                .name("CrimethInc.")
                .type(ModifierCardHelpers.AM_TYPE)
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
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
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
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.afterSuccessfulAction())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("CrimethInc.: Burn 1 Pool to Unlock Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer(), canPayPool(1)))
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
                                    LibraryCardSupport.burnPool(game, game.view().player(av.controllerId()), 1);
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
                    View m = action.actingMinion();
                    if (m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        game.queue().push(Events.changeMinionRegion(
                                m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    }
                });
        ActionEffectDefinition.Builder sup = ActionEffectDefinition.modifier()
                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker))
                .onAttach((game, action, eff) -> action.blockingMinion()
                        .filter(b -> isVampire().test(game, b))
                        .ifPresent(b -> action.failCurrentBlock()))
                .onResolution((game, action, eff) -> {
                    View m = action.actingMinion();
                    if (m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        game.queue().push(Events.changeMinionRegion(
                                m.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    }
                });
        return CardBuilder.create(id)
                .name("Day Operation")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                .type(ModifierCardHelpers.AM_TYPE)
                .clan("Nosferatu")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Deadly Secrets")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("obf"), hasClan("Nosferatu")))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Deadly Secrets"))))
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().filter(o -> o == ReferendumOutcome.PASSED).isPresent()) {
                                        ref.action().map(ActionView::actingPlayerId)
                                                .map(pid -> game.view().player(pid))
                                                .ifPresent(PlayerView::drawCard);
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("obf"), hasClan("Nosferatu")))
                        .usable(allOf(isReady(), isActingMinion(), isPoliticalAction(),
                                hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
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
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false)))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction()))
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
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction()))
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
                .type(ModifierCardHelpers.AM_TYPE)
                .reflex()
                .frenzy()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(LibraryCardSupport.reflexCancelFrenzyAction("abo"))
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
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                .type(ModifierCardHelpers.AM_TYPE)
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
                                CombatStep.RESOLVE_STRIKES, CombatStep.PRESS)
                        .onAttach((game, combat, eff) -> {
                            View subject = eff.subject().orElse(null);
                            View card = eff.sourceCardId()
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            UUID burnedCtrl = combat.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null);
                            applyDraught(game, subject, card, burnedCtrl, attach, superior);
                        })
                        .build())
                .assignable(assignable)
                .usable((game, subject) -> game != null
                        && subject != null
                        && game.view().currentCombat()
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
                if (provider == null || host == null) {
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
                                                    && hasClan("Daughter of Cacophony").test(game, v))
                                            .toList();
                                    int unlockedCount = (int) readyDaughters.stream()
                                            .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                            .count();
                                    if (unlockedCount > 0) {
                                        effect.set(Attributes.BLEED_AMOUNT, unlockedCount);
                                    }
                                    readyDaughters.forEach(v -> v.set(Attributes.LOCKED, true));
                                }))
                        .assignable(vampireOfClan("Daughter of Cacophony"))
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
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(actor, 2);
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.isHuntAction(),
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
        return CardBuilder.create(id)
                .name("Fae Contortion")
                .type(AM_COMBAT_TYPE)
                .reflex()
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> game.view().currentGameAction()
                                        .flatMap(ga -> ga.provider().flatMap(View::optionalCard))
                                        .map(Card::isGrapple)
                                        .orElse(false)))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obt_man")
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("obt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":myt_man")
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
                .type(AM_COMBAT_TYPE)
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> {
                                    if (isAlly().test(game, blocker)) {
                                        return !isZombie(blocker);
                                    }
                                    return isVampire().test(game, blocker)
                                            && blocker.optionalInteger(Attributes.BLOOD, 0) < 1;
                                })
                                .onBlocked((game, action, eff) -> action.blockingMinion()
                                        .filter(b -> isVampire().test(game, b))
                                        .ifPresent(b -> StandardGameActions.payBlood(b, 1))))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction())));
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
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> resolveGiftOfSleep(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyToReact(), aboutToEnterCombatWithAlly)))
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
                .map(c -> "Werewolf".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

private static boolean isZombie(View v) {
        return v.optionalCard()
                .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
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
     * Builds {@code The Guruhi Are the Land} ({@code 100873}): Guruhi; bleed -> +1 bleed (limited);
     * hunt -> +1 blood on success; equip -> unlock on success.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theGuruhiAreTheLand(String id) {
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
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from The Guruhi Are the Land")
                                .limitedBleed())
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(actor, 1);
                                }))
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), isActingMinion(), ModifierCardHelpers.isHuntAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), isActingMinion(), isEquip)));
    }
}
