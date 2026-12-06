package net.vekn.vtes.cards;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Action Modifier library cards.
 */
final class StandardCardsActionModifiers {

    private StandardCardsActionModifiers() {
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
        registerPart6(cards);
        registerPart7(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102308")
                .name("Absolute Tyranny")
                .type("Action Modifier / Reaction")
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

        add(cards, CardBuilder.create("100022")
                .name("Adhocracy")
                .type("Action Modifier")
                .disciplines("ani chi pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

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
                                        (g, act, eff) -> act.actingMinion()
                                                .map(m -> hasClan("Toreador").test(g, m))
                                                .orElse(false)))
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
                                        (g, act, eff) -> act.actingMinion()
                                                .map(m -> hasClan("Toreador").test(g, m))
                                                .orElse(false)))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))));

        add(cards, CardBuilder.create("100034")
                .name("Akunanse Kholo")
                .type("Action Modifier / Reaction")
                .clan("Akunanse")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(isReady())));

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

        add(cards, CardBuilder.create("100062")
                .name("Ancestor's Insight")
                .type("Action Modifier / Reaction")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.LAIBON)))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithSuperior("aus"), hasSect(Sect.LAIBON)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100069")
                .name("Animal Magnetism")
                .type("Action Modifier")
                .disciplines("ani obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("ani", "obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("ani", "obf"))
                        .usable(isReady())));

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

        add(cards, CardBuilder.create("100102")
                .name("As the Crow")
                .type("Action Modifier")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100111")
                .name("Aura Absorption")
                .type("Action Modifier / Reaction")
                .disciplines("myt aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("aus"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("myt"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReady())));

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

        add(cards, CardBuilder.create("100144")
                .name("Bear-Baiting")
                .type("Action Modifier")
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

        add(cards, CardBuilder.create("100174")
                .name("Blade Clot")
                .type("Action Modifier / Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfSect(Sect.ANARCH))));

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

        add(cards, CardBuilder.create("100193")
                .name("Blood Awakening")
                .type("Action Modifier / Reaction")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("qui"))
                        .usable(readyToReactWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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

        add(cards, CardBuilder.create("100249")
                .name("Breath of Thanatos")
                .type("Action Modifier / Combat")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))
                        .usable(canPayBlood(1))));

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

        add(cards, CardBuilder.create("100270")
                .name("Burning Touch")
                .type("Action Modifier / Combat")
                .disciplines("val tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("val"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("val"))
                        .usable(isReady())));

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
                                    action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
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

        add(cards, CardBuilder.create("100350")
                .name("Circumspect Revelation")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100352")
                .name("Claiming the Body")
                .type("Action Modifier")
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("san"), hasClan("Blood Brother")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithSuperior("san"), hasClan("Blood Brother")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100354")
                .name("Clan Loyalty")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
                                        .ifPresent(ref -> ref.restrictVoterSects(Sect.CAMARILLA))))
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

        add(cards, CardBuilder.create("100380")
                .name("Command")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dom"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dom"))
                        .usable(isReady())));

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
    }

    private static void registerPart2(Map<String, Card> cards) {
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

        add(cards, CardBuilder.create("100433")
                .name("Council of Seraphim")
                .type("Action Modifier")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100446")
                .name("CrimethInc.")
                .type("Action Modifier")
                .disciplines("pro qui tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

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
                                                                .currentAction().flatMap(ActionView::actingMinion)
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
                                                                .currentAction().flatMap(ActionView::actingMinion)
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
                                .onResolution((g, act, eff) -> act.actingMinion()
                                        .ifPresent(v -> StandardGameActions.applyNonCombatAggravatedDamage(g, v, 2))))
                        .assignable(vampireWith("for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((g, act, eff, cand) -> cand.optionalCard().map(Card::isVampire).orElse(false))
                                .onResolution((g, act, eff) -> act.actingMinion()
                                        .ifPresent(v -> StandardGameActions.applyNonCombatAggravatedDamage(g, v, 1))))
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

        add(cards, CardBuilder.create("100502")
                .name("Day Operation")
                .type("Action Modifier")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100513")
                .name("Deed the Heart's Desire")
                .type("Action Modifier")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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

        add(cards, CardBuilder.create("100540")
                .name("Devil-Channel: Throat")
                .type("Action Modifier")
                .reflex()
                .frenzy()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100544")
                .name("Din of the Damned")
                .type("Action Modifier")
                .clan("Harbinger of Skulls")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Harbinger of Skulls"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100547")
                .name("Dirty Little Secrets")
                .type("Action Modifier")
                .clan("Nosferatu antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(isReady())));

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

        add(cards, CardBuilder.create("100565")
                .name("Divine Image")
                .type("Action Modifier")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100571")
                .name("Domain of Evernight")
                .type("Action Modifier")
                .disciplines("tem obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tem"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102316")
                .name("Dominant Personality")
                .type("Action Modifier")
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
                        .argumentValidator(Attributes.TARGET_MINION, StandardGameActions.readyVampireTargetValidator())));

        add(cards, CardBuilder.create("100584")
                .name("Draught of the Soul")
                .type("Action Modifier / Combat")
                .disciplines("aus qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("aus", "qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("aus", "qui"))));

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

        add(cards, CardBuilder.create("100638")
                .name("Emissary")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithTitle(Title.BARON))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100639")
                .name("Empowering the Puppet King")
                .type("Action Modifier")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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

        add(cards, CardBuilder.create("100645")
                .name("Enkil Cog")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), hasMinCapacity(10)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100649")
                .name("Ensemble")
                .type("Action Modifier")
                .clan("Daughter of Cacophony")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Daughter of Cacophony"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100664")
                .name("Esteem")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100670")
                .name("Excellent Thirst")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReady())));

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

        add(cards, CardBuilder.create("100686")
                .name("Eyes of the Serpent")
                .type("Action Modifier / Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ser"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ser"))));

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

        add(cards, CardBuilder.create("100689")
                .name("Fae Contortion")
                .type("Action Modifier / Combat")
                .reflex()
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("myt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("myt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReady())));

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
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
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

        add(cards, CardBuilder.create("100758")
                .name("Force of Personality")
                .type("Action Modifier / Combat")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100761")
                .name("Forced March")
                .type("Action Modifier")
                .disciplines("cel for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> {
                                            actor.markUsedThisTurn("100761");
                                            actor.set(Attributes.LOCKED, false);
                                        })))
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
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.markUsedThisTurn("100761")))
                                .onSuccess((game, action, effect) -> action.actingMinion()
                                        .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.READY
                                                && actor.optionalBoolean(Attributes.LOCKED, false)
                                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .ifPresent(actor -> {
                                            StandardGameActions.payBlood(actor, 1);
                                            actor.set(Attributes.LOCKED, false);
                                        })))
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
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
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
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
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
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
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

        add(cards, CardBuilder.create("100828")
                .name("Gift of Sleep")
                .type("Action Modifier / Reaction")
                .disciplines("obe obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obe"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("obe"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102325")
                .name("Gifts From Hereafter")
                .type("Action Modifier")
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
                                                .flatMap(net.vekn.vtes.views.ActionView::actingMinion)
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
                                .resolutionEffect(new net.vekn.vtes.effects.ActionResolutionEffect(
                                        net.vekn.vtes.enums.ActionResolutionTiming.ALWAYS,
                                        (game, action, effect) -> effect.subject()
                                                .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                .ifPresent(vamp -> action.actingMinion()
                                                        .filter(ally -> ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                                        .ifPresent(ally -> StandardGameActions.openFollowUpPrompt(
                                                                game,
                                                                StandardGameActions.GIFTS_FROM_HEREAFTER_UNLOCK,
                                                                vamp.controllerId(),
                                                                vamp.id(),
                                                                action.id(),
                                                                java.util.Map.of(Attributes.TARGET_MINION, ally.id().toString())))))))
                        .assignable(allOf(vampireWithAnySuperior("dom", "obl"), hasPath("Death and the Soul")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                isBleedAction(),
                                not(isActingMinion()),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentAction()
                                                .flatMap(net.vekn.vtes.views.ActionView::actingMinion)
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

        add(cards, CardBuilder.create("100874")
                .name("Guruhi Kholo")
                .type("Action Modifier / Reaction")
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100877")
                .name("Hag's Wrinkles")
                .type("Action Modifier")
                .disciplines("thn obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("thn"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100878")
                .name("Hall of Hades' Court")
                .type("Action Modifier / Reaction")
                .disciplines("tem dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("dom"), hasMinCapacity(5)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("tem"))
                        .usable(readyToReactWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(readyToReactWithBlood(1))));

        add(cards, CardBuilder.create("100899")
                .name("Hay Ride")
                .type("Action Modifier")
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("san"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("san"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100905")
                .name("Heart's Desire")
                .type("Action Modifier")
                .disciplines("aus chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "chi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "chi"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102328")
                .name("Hedonism")
                .type("Action Modifier")
                .disciplines("for pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, effect) -> StandardGameActions.applyHedonism(
                                        game, action, effect, true)))
                        .assignable(allOf(vampireWithAny("for", "pre"), hasPath("Cathari")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                (game, subject) -> game != null
                                        && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, effect) -> StandardGameActions.applyHedonism(
                                        game, action, effect, false)))
                        .assignable(allOf(vampireWithAnySuperior("for", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReadyAndUnlocked(), inActionState(ActionState.BLOCK_ATTEMPT)))));

        add(cards, CardBuilder.create("100916")
                .name("Hidden Lurker")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100921")
                .name("Hide the Mind")
                .type("Action Modifier / Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWith("obf"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    var currentGa = game.view().currentGameAction().orElse(null);
                                    if (currentGa == null
                                            || currentGa.definition().type() != net.vekn.vtes.enums.GameActionType.COMBAT) {
                                        return false;
                                    }
                                    return currentGa.definition().requiredDisciplines().stream()
                                            .anyMatch(d -> "aus".equalsIgnoreCase(d)
                                                    || Disciplines.AUSPEX.equalsIgnoreCase(d));
                                }))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReady(),
                                isActingMinion(),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    var currentGa = game.view().currentGameAction().orElse(null);
                                    if (currentGa == null
                                            || currentGa.definition().type() != net.vekn.vtes.enums.GameActionType.REACTION) {
                                        return false;
                                    }
                                    return currentGa.definition().requiredDisciplines().stream()
                                            .anyMatch(d -> "aus".equalsIgnoreCase(d)
                                                    || Disciplines.AUSPEX.equalsIgnoreCase(d));
                                }))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.cancelParent())));

        add(cards, CardBuilder.create("100924")
                .name("High Aye")
                .type("Action Modifier")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100927")
                .name("High Orun")
                .type("Action Modifier / Reaction")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("100936")
                .name("Horrific Countenance")
                .type("Action Modifier")
                .disciplines("pro")
                .bloodCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .forbidsBlock((game, action, effect, blocker) -> true)
                                .onAttach((game, action, effect) -> {
                                    action.blockingMinion().ifPresent(blocker -> blocker.set(Attributes.LOCKED, false));
                                    action.continueAfterBlock();
                                    game.view().appendCurrentActionLogDetail(
                                            "Horrific Countenance unlocks blocker; action is now unblockable");
                                }))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), canPayBlood(4), hasBlockingMinion()))));

        add(cards, CardBuilder.create("100947")
                .name("I am Legion")
                .type("Action Modifier")
                .disciplines("dai obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("dai", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("dai", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100950")
                .name("Igoli's Loyalty")
                .type("Action Modifier")
                .clan("Ishtarri")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ishtarri"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100974")
                .name("Inevitability of the Void")
                .type("Action Modifier")
                .disciplines("aus nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "nec"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "nec"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100987")
                .name("Innocent Bystander")
                .type("Action Modifier")
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100992")
                .name("Inspire Greatness")
                .type("Action Modifier")
                .disciplines("pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100994")
                .name("Instantaneous Transformation")
                .type("Action Modifier")
                .disciplines("cel pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Instantaneous Transformation"))
                        .assignable(vampireWithAll("cel", "pro"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion()
                                        .ifPresent(actor -> {
                                            actor.markUsedThisTurn("100994:sup");
                                            actor.set(Attributes.LOCKED, false);
                                        })))
                        .assignable(vampireWithAllSuperior("cel", "pro"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && !subject.isUsedThisTurn("100994:sup"),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .orElse(false)))));

        add(cards, CardBuilder.create("101001")
                .name("Into Thin Air")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102251")
                .name("Invigorate")
                .type("Action Modifier")
                .disciplines("ani dom pro")
                .combatEffect(CombatEffectDefinition.builder("102251:strength")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.STRENGTH, 1, "+1 strength from Invigorate"))
                .combatEffect(CombatEffectDefinition.builder("102251:aggravated")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .aggravatedHandDamage(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102251:strength")))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, effect, blocker) -> isAlly().test(game, blocker)))
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102251:aggravated")))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101008")
                .name("Iron Glare")
                .type("Action Modifier")
                .disciplines("pot pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Iron Glare"))
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Iron Glare"))
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("101011")
                .name("Ishtarri Kholo")
                .type("Action Modifier / Reaction")
                .clan("Ishtarri")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ishtarri"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Ishtarri"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101051")
                .name("Kindred Manipulation")
                .type("Action Modifier")
                .clan("Ventrue antitribu")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101064")
                .name("Knotted Cord")
                .type("Action Modifier / Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), isInfernal()))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), isInfernal()))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101075")
                .name("Lay Low")
                .type("Action Modifier / Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("101098")
                .name("Leverage")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Leverage")
                                .onAttach((game, action, effect) -> {
                                    game.view().clearEdge();
                                    action.set(Attributes.BURN_EDGE_ON_GAIN_THIS_ACTION, true);
                                }))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReady(),
                                isBleedAction(),
                                (game, subject) -> game != null && subject != null
                                        && controlsEdge().test(game, game.view().player(subject.controllerId()))))));

        add(cards, CardBuilder.create("101116")
                .name("Lobotomy")
                .type("Action Modifier")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("vic"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(isReady())));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101122")
                .name("Loose Cannon")
                .type("Action Modifier")
                .disciplines("dem tha vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101125")
                .name("Lost in Crowds")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Lost in Crowds"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Lost in Crowds"))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), canGainStealth()))));

        add(cards, CardBuilder.create("102273")
                .name("Loup")
                .type("Action Modifier")
                .clan("Toreador")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions::applyLoup))
                        .assignable(vampireOfClan("Toreador"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null
                                        && !game.view().optionalBoolean(Attributes.LOUP_PLAYED_THIS_TURN, false)))));

        add(cards, CardBuilder.create("101141")
                .name("Madrigal")
                .type("Action Modifier / Reaction")
                .disciplines("mel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("pre"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("mel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("mel"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102331")
                .name("Magnetic Authority")
                .type("Action Modifier")
                .disciplines("dom pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.resolveMagneticAuthority(
                                        game, action, effect, false)))
                        .argument(StandardGameActions.magneticAuthorityTargetArgument())
                        .assignable(allOf(vampireWithAny("dom", "pot"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POST_REFERENDUM),
                                referendumPassed(),
                                (game, subject) -> game != null && subject != null && game.views().anyMatch(v ->
                                        subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && v.optionalEnum(Attributes.REGION, Region.class, null)
                                                        == Region.UNCONTROLLED
                                                && isVampire().test(game, v)
                                                && hasSect(Sect.SABBAT).test(game, v)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.resolveMagneticAuthority(
                                        game, action, effect, true)))
                        .assignable(allOf(vampireWithAnySuperior("dom", "pot"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POST_REFERENDUM),
                                referendumPassed()))));

        add(cards, CardBuilder.create("101146")
                .name("Make an Example")
                .type("Action Modifier")
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireOfClan("Guruhi"), hasSect(Sect.LAIBON)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101159")
                .name("Malleable Visage")
                .type("Action Modifier")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("vic"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101162")
                .name("Mantle of the Moon")
                .type("Action Modifier")
                .clan("Ravnos")
                .bloodCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((g, act, eff, cand) -> true))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(isReady(), canPayBlood(4), asActionIsAnnounced()))));

        add(cards, CardBuilder.create("101169")
                .name("Marked Path")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101177")
                .name("Masca")
                .type("Action Modifier")
                .disciplines("str obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101179")
                .name("Mask of a Thousand Faces")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101186")
                .name("Massassi's Honor")
                .type("Action Modifier")
                .clan("Osebo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Osebo"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101199")
                .name("Memory Rift")
                .type("Action Modifier")
                .disciplines("dem obf pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("dem", "obf"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("dem", "pre"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("obf", "pre"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("dem", "obf", "pre"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101216")
                .name("Mind Tricks")
                .type("Action Modifier")
                .disciplines("dem")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder("101216:maneuver")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mind Tricks"))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mind Tricks")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "101216:maneuver")))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("101214")
                .name("Mind of the Wilds")
                .type("Action Modifier")
                .disciplines("ani aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("ani", "aus"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("ani", "aus"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101222")
                .name("Mirror Image")
                .type("Action Modifier / Combat")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("101223")
                .name("Mirror Walk")
                .type("Action Modifier")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mirror Walk"))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWith("tha"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mirror Walk")
                                .onAttach((game, action, effect) -> action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true)))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWithSuperior("tha"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101224")
                .name("Mirror's Visage")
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

        add(cards, CardBuilder.create("101230")
                .name("Mob Rule")
                .type("Action Modifier / Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(isMinion())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(isMinion())
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("101234")
                .name("Mole's Tunneling")
                .type("Action Modifier")
                .disciplines("spi ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101236")
                .name("Momentary Delay")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), hasMinCapacity(7)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101239")
                .name("Monkey Wrench")
                .type("Action Modifier")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(1)
                                .max(av -> Math.min(3, av.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0)))
                                .unit("blood")
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 1))
                        .evaluate(av -> {
                            int x = av.optionalInteger(Attributes.AMOUNT, 1);
                            av.game().view().currentAction().ifPresent(a -> a.set(
                                    Attributes.BLEED_AMOUNT,
                                    a.optionalInteger(Attributes.BLEED_AMOUNT, 0) + x));
                        })));

        add(cards, CardBuilder.create("101245")
                .name("Mouthpiece")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dom"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dom"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101256")
                .name("Murmur of the False Will")
                .type("Action Modifier / Reaction")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Murmur of the False Will"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                isReadyToReact(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                isBleedAction(),
                                isDirectedAtController(),
                                actingMinionIsYoungerVampire(),
                                hasBleedRedirectTarget()))
                        .argumentValidator(
                                Attributes.TARGET_PLAYER,
                                StandardGameActions.bleedRedirectTargetValidator())));

        add(cards, CardBuilder.create("101276")
                .name("Neutral Guard")
                .type("Action Modifier")
                .disciplines("obe for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101282")
                .name("Ni Dieu ni Ma\u00eetre")
                .type("Action Modifier")
                .disciplines("ani for vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("ani", "for"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("ani", "vic"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("for", "vic"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithAll("ani", "for", "vic"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101286")
                .name("Nightshades")
                .type("Action Modifier")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obt"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101290")
                .name("No Confidence")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101304")
                .name("Notorious Brutality")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), hasMinCapacity(8)))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102255")
                .name("Obedient Flesh")
                .type("Action Modifier / Combat")
                .disciplines("dom pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Obedient Flesh")
                                .conditionalDelta(Attributes.INTERCEPT, -1, "Allies get -1 intercept from Obedient Flesh",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(b -> isAlly().test(game, b))
                                                .orElse(false)))
                        .assignable(vampireWithAll("dom", "pro"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102255:combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Obedient Flesh")
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithAllSuperior("dom", "pro"))
                        .usable(allOf(canPayBlood(1), notPlayedCombatCardInCombat("102255")))));

        add(cards, CardBuilder.create("101313")
                .name("Occlusion")
                .type("Action Modifier / Combat")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101318")
                .name("Old Friends")
                .type("Action Modifier")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Old Friends"))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Old Friends"))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("102278")
                .name("Ominous Chorus")
                .type("Action Modifier / Reaction")
                .clan("Lasombra")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Ominous Chorus"))
                        .assignable(vampireOfClan("Lasombra"))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 3, "+3 votes from Ominous Chorus"))
                        .assignable(vampireOfClan("Lasombra"))
                        .usable(allOf(
                                isReadyToReact(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("101332")
                .name("Osebo Kholo")
                .type("Action Modifier / Reaction")
                .clan("Osebo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Osebo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Osebo"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102300")
                .name("Paths in Two Worlds")
                .type("Action Modifier")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Paths in Two Worlds"))
                        .assignable(vampireWith("obl"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(net.vekn.vtes.views.ActionView::sourceCard)
                                        .flatMap(View::optionalCard)
                                        .map(c -> (c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                                && StandardGameActions.isWraithOrZombieCard(c))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Paths in Two Worlds")
                                .resolutionEffect(new net.vekn.vtes.effects.ActionResolutionEffect(
                                        net.vekn.vtes.enums.ActionResolutionTiming.ON_SUCCESS,
                                        (game, action, effect) -> action.actingMinion()
                                                .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                        && actor.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                .ifPresent(actor -> StandardGameActions.openFollowUpPrompt(
                                                        game,
                                                        StandardGameActions.PATHS_IN_TWO_WORLDS_UNLOCK,
                                                        action.actingPlayerId(),
                                                        actor.id(),
                                                        action.id())))))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(net.vekn.vtes.views.ActionView::sourceCard)
                                        .flatMap(View::optionalCard)
                                        .map(c -> (c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                                && StandardGameActions.isWraithOrZombieCard(c))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101378")
                .name("Patterns in the Chaos")
                .type("Action Modifier")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dem"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dem"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101382")
                .name("Penitent Resilience")
                .type("Action Modifier / Combat")
                .disciplines("for obe")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("for", "obe")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("for", "obe"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101386")
                .name("Perfect Clarity")
                .type("Action Modifier")
                .disciplines("tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101387")
                .name("Perfect Paragon")
                .type("Action Modifier")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Perfect Paragon"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Perfect Paragon",
                                        (game, action, effect) -> {
                                            View blocker = action.blockingMinion().orElse(null);
                                            View actor = action.actingMinion().orElse(null);
                                            if (blocker == null || actor == null) {
                                                return false;
                                            }
                                            if (isAlly().test(game, blocker)) {
                                                return true;
                                            }
                                            return isVampire().test(game, blocker)
                                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                                            < actor.integerValue(Attributes.CAPACITY, 0).value();
                                        }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101389")
                .name("Permanency")
                .type("Action Modifier")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("chi"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReady())));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101397")
                .name("Phantom Speaker")
                .type("Action Modifier")
                .disciplines("mel chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("chi"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("mel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101402")
                .name("Plasmic Form")
                .type("Action Modifier / Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Plasmic Form"))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.dodgeStrikeEffect("101402:sup"))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("101405")
                .name("Pocket Out of Time")
                .type("Action Modifier")
                .disciplines("tem obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Pocket Out of Time")
                                .onAttach((game, action, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Pocket Out of Time"))
                        .assignable(vampireWith("tem"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) ->
                                        action.set(Attributes.POCKET_OUT_OF_TIME_ACTIVE, true)))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> {
                                    combat.parentAction()
                                            .ifPresent(a -> a.set(Attributes.POCKET_OUT_OF_TIME_ACTIVE, true));
                                    effectView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    StandardGameActions.queueNextCombatFromEndOfCombat(game, combat);
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(
                                canPayBlood(1),
                                StandardGameActions::canQueueCombatAtEndOfCombat,
                                (g, s) -> g != null && s != null && g.view().currentCombat()
                                        .flatMap(c -> c.parentAction())
                                        .filter(a -> s.id().equals(a.actingMinionId()))
                                        .isPresent()))));

        add(cards, CardBuilder.create("101429")
                .name("Power of One")
                .type("Action Modifier")
                .disciplines("obt pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101478")
                .name("Predator's Mastery")
                .type("Action Modifier")
                .reflex()
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("abo"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101479")
                .name("Predator's Transformation")
                .type("Action Modifier / Combat")
                .reflex()
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("abo"))));

        add(cards, CardBuilder.create("101490")
                .name("Private Audience")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.restrictVoterSects(Sect.SABBAT))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                (game, subject) -> game.view().currentReferendum()
                                        .map(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                                && ref.castVotes().isEmpty()
                                                && ref.ballotsFor() == 0
                                                && ref.ballotsAgainst() == 0)
                                        .orElse(false)))));

        add(cards, CardBuilder.create("101494")
                .name("Promise of 1528")
                .type("Action Modifier / Reaction")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101496")
                .name("Propaganda of the Deed")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101503")
                .name("Provision of the Silsila")
                .type("Action Modifier / Reaction")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101505")
                .name("Psalm of the Damned")
                .type("Action Modifier")
                .disciplines("mal pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("pre"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("mal"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("mal"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101511")
                .name("Psychomachia")
                .type("Action Modifier")
                .disciplines("dai pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101533")
                .name("Quicksilver Contemplation")
                .type("Action Modifier / Reaction")
                .disciplines("aus tem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("aus"))
                        .usable(readyToReactWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("tem"))
                        .usable(readyToReactWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "tem"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithAll("aus", "tem"))
                        .usable(readyToReactWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "tem"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101540")
                .name("Random Patterns")
                .type("Action Modifier / Reaction")
                .disciplines("aus dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithAll("aus", "dem"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "dem"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101541")
                .name("Rant!")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101542")
                .name("Rapid Change")
                .type("Action Modifier / Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Rapid Change"))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(net.vekn.vtes.effects.CombatEffectDefinition.builder("101542:sup")
                                .duration(net.vekn.vtes.enums.CombatEffectDuration.STRIKE)
                                .usableSteps(net.vekn.vtes.enums.CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(net.vekn.vtes.effects.StrikeDefinition.builder(
                                                "101542:sup", net.vekn.vtes.enums.StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(
                                                net.vekn.vtes.enums.CombatRange.CLOSE,
                                                net.vekn.vtes.enums.CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101565")
                .name("Rebirth")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isMinion(), isRedList()))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101572")
                .name("Recurring Contemplation")
                .type("Action Modifier")
                .disciplines("tem pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("pre"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tem"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101573")
                .name("Red Herring")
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

        add(cards, CardBuilder.create("102337")
                .name("Relentlessness")
                .type("Action Modifier")
                .disciplines("cel for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Relentlessness"))
                        .assignable(allOf(vampireWithAny("cel", "for"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(allOf(vampireWithAnySuperior("cel", "for"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))));

        add(cards, CardBuilder.create("101606")
                .name("Repulsion")
                .type("Action Modifier")
                .disciplines("obe pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("pre"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obe"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101610")
                .name("Resist Earth's Grasp")
                .type("Action Modifier / Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.PRESS)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("cel"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Resist Earth's Grasp"))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101622")
                .name("Revelation of Desire")
                .type("Action Modifier")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ser"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102233")
                .name("Revelation of the Serpent")
                .type("Action Modifier")
                .disciplines("pre pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Revelation of the Serpent"))
                        .assignable(vampireWithAll("pre", "pro"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Revelation of the Serpent")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Revelation of the Serpent"))
                        .assignable(vampireWithAll("pre", "pro"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Revelation of the Serpent")
                                .onSuccess(StandardGameActions::triggerRevelationOfTheSerpentUnlock))
                        .assignable(vampireWithAllSuperior("pre", "pro"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Revelation of the Serpent")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Revelation of the Serpent")
                                .onSuccess(StandardGameActions::triggerRevelationOfTheSerpentUnlock))
                        .assignable(vampireWithAllSuperior("pre", "pro"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("101642")
                .name("Ritual of the Bitter Rose")
                .type("Action Modifier / Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(isMinion())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        add(cards, CardBuilder.create("101673")
                .name("Safe Passage")
                .type("Action Modifier")
                .disciplines("obe for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obe"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101686")
                .name("Scalpel Tongue")
                .type("Action Modifier / Reaction")
                .disciplines("cel pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, false)))
                        .argumentValidator(
                                Attributes.TARGET_MINION,
                                StandardGameActions.referendumVotedVampireTargetValidator())
                        .assignable(vampireWithAll("cel", "pre"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasReferendumVotedVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, false)))
                        .argumentValidator(
                                Attributes.TARGET_MINION,
                                StandardGameActions.referendumVotedVampireTargetValidator())
                        .assignable(vampireWithAll("cel", "pre"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasReferendumVotedVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, true)))
                        .argumentValidator(
                                Attributes.TARGET_MINION,
                                StandardGameActions.referendumVotedVampireTargetValidator())
                        .assignable(vampireWithAllSuperior("cel", "pre"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasReferendumVotedVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, true)))
                        .argumentValidator(
                                Attributes.TARGET_MINION,
                                StandardGameActions.referendumVotedVampireTargetValidator())
                        .assignable(vampireWithAllSuperior("cel", "pre"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasReferendumVotedVampire()))));

        add(cards, CardBuilder.create("101692")
                .name("Scorn of Adonis")
                .type("Action Modifier")
                .clan("Toreador")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onReferendumResolved((game, referendum, effect) -> {
                                    for (UUID pid : referendum.playersCastingVotes(VoteSide.AGAINST)) {
                                        game.view().players().stream()
                                                .filter(p -> pid.equals(p.id()))
                                                .findFirst()
                                                .ifPresent(p -> StandardGameActions.payPool(game, p, 1));
                                    }
                                }))
                        .assignable(vampireOfClan("Toreador"))
                        .usable(allOf(isReady(), isPoliticalAction()))));

        add(cards, CardBuilder.create("101702")
                .name("Scrying of Secrets")
                .type("Action Modifier")
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101712")
                .name("Seduction")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), asActionIsAnnounced()))
                        .argumentValidator(Attributes.TARGET_MINION, StandardGameActions.youngerReadyVampireTargetValidator()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), asActionIsAnnounced()))
                        .argumentValidator(Attributes.TARGET_MINION, StandardGameActions.readyVampireTargetValidator())));

        add(cards, CardBuilder.create("102338")
                .name("Seeds of Terror")
                .type("Action Modifier")
                .disciplines("obf pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD:1")))
                        .assignable(allOf(vampireWithAny("obf", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD:1"))
                                .forbidsBlock((game, action, effect, blocker) -> effect
                                        .optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false)))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(allOf(vampireWithAnySuperior("obf", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), canPayBlood(1), existsViewMatching(allOf(isVampire(), isReady()))))));

        add(cards, CardBuilder.create("101718")
                .name("Sense the Sin")
                .type("Action Modifier / Reaction")
                .disciplines("dai aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("aus"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("dai"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dai"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101724")
                .name("Seraph's Second")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101725")
                .name("Serenading the Kami")
                .type("Action Modifier")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101736")
                .name("Shadow Boxing")
                .type("Action Modifier / Combat")
                .disciplines("obf pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("obf", "pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("obf", "pot"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102280")
                .name("Shadow Cast")
                .type("Action Modifier")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cast"))
                        .assignable(vampireWith("obl"))
                        .usable(isReady())
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach(StandardGameActions::attachShadowCast))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(ActionView::isDirected)
                                        .orElse(false)))
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.SHADOW_CAST_STEALTH)
                        .name("Shadow Cast: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cast")
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(isReady())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && Optional.of(subject.id()).equals(provider.attachedToId())
                                && game.view().currentAction()
                                        .filter(ActionView::isDirected)
                                        .flatMap(ActionView::targetPlayerId)
                                        .map(tp -> tp.equals(provider.optionalId(Attributes.TARGET_PLAYER).orElse(null)))
                                        .orElse(false))));

        add(cards, CardBuilder.create("102281")
                .name("Shadow Cloak")
                .type("Action Modifier")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cloak"))
                        .assignable(vampireWith("obl"))
                        .usable(isReady())
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach(StandardGameActions::attachShadowCloak))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(isReady())
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND)));

        add(cards, CardBuilder.create("101743")
                .name("Shadow Play")
                .type("Action Modifier")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Play"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Shadow Play"))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("101764")
                .name("Shell Game")
                .type("Action Modifier")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("san"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101773")
                .name("Shroud Mastery")
                .type("Action Modifier")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("nec"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("nec"))
                        .usable(isReady())));
    }

    private static void registerPart6(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101774")
                .name("Shroud of Absence")
                .type("Action Modifier")
                .disciplines("dom obt")
                .combatEffect(CombatEffectDefinition.builder("101774:sce")
                        .duration(CombatEffectDuration.ROUND)
                        .strikeDefinition(StrikeDefinition.builder("101774:sce", StrikeKind.COMBAT_ENDS)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Absence"))
                        .assignable(vampireWithAll("dom", "obt"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Absence")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "101774:sce")))
                        .assignable(vampireWithAllSuperior("dom", "obt"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101775")
                .name("Shroud of Night")
                .type("Action Modifier")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Night"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), not(isBleedAction()), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Night"))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), canGainStealth()))));

        add(cards, CardBuilder.create("101776")
                .name("Shroudsight")
                .type("Action Modifier")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("nec"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("nec"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101786")
                .name("Siren's Lure")
                .type("Action Modifier")
                .disciplines("mel cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("mel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101794")
                .name("Skin of the Chameleon")
                .type("Action Modifier")
                .disciplines("vis tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("vis"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101797")
                .name("Slake the Thirst")
                .type("Action Modifier / Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("san")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101804")
                .name("Sleep Unseen")
                .type("Action Modifier")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101813")
                .name("Smoke and Mirrors")
                .type("Action Modifier")
                .disciplines("chi obf obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101818")
                .name("Soar")
                .type("Action Modifier")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Soar"))
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(allOf(isReady(), isUndirectedAction(), canGainStealth()))));

        add(cards, CardBuilder.create("101836")
                .name("Soul Stealing")
                .type("Action Modifier / Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("nec"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))));

        add(cards, CardBuilder.create("101843")
                .name("Spectral Divination")
                .type("Action Modifier / Reaction")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Spectral Divination"))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Spectral Divination"))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept()))));

        add(cards, CardBuilder.create("101854")
                .name("Spoils of War")
                .type("Action Modifier")
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101857")
                .name("Spying Mission")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Spying Mission"))
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions::applySpyingMissionDivert))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReady(),
                                isBleedAction(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.bleedAmount() > 0)
                                        .orElse(false)))));

        add(cards, CardBuilder.create("101858")
                .name("Squirrel Balance")
                .type("Action Modifier")
                .disciplines("spi cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101867")
                .name("Stealth Ritus")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101870")
                .name("Stiff Contempt")
                .type("Action Modifier")
                .clan("Samedi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Samedi"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101875")
                .name("Stone Travel")
                .type("Action Modifier")
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("myt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101880")
                .name("Strange Day")
                .type("Action Modifier")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102282")
                .name("Stygian Shroud")
                .type("Action Modifier")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Stygian Shroud",
                                        StandardGameActions.currentBlockAttemptActive()))
                        .assignable(vampireWith("obl"))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    effect.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    action.blockingMinion().ifPresent(blocker -> {
                                        effect.set(Attributes.TARGET_MINION, blocker.id());
                                        action.failCurrentBlock();
                                    });
                                })
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))));

        add(cards, CardBuilder.create("102341")
                .name("Subversion")
                .type("Action Modifier")
                .disciplines("cel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("+1 stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion"))
                        .assignable(allOf(vampireWithAny("cel", "pre"), hasPath("Cathari")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("+1 bleed (limited)")
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                        .assignable(allOf(vampireWithAnySuperior("cel", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("+1 stealth and +1 bleed (limited)")
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                        .assignable(allOf(vampireWithAnySuperior("cel", "pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("101894")
                .name("Succulent Vitae")
                .type("Action Modifier")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101907")
                .name("Suppressing Fire")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101913")
                .name("Swallowed by the Night")
                .type("Action Modifier / Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Swallowed by the Night"))
                        .assignable(vampireWith("obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101913:maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("obf"))));

        add(cards, CardBuilder.create("102342")
                .name("Swift Cover")
                .type("Action Modifier / Combat")
                .disciplines("cel obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102342:dodge")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102342:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(allOf(vampireWithAny("cel", "obf"), hasPath("Cathari"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Swift Cover"))
                        .assignable(allOf(vampireWithAnySuperior("cel", "obf"), hasPath("Cathari")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101916")
                .name("Swiftness of the Stag")
                .type("Action Modifier / Combat")
                .disciplines("spi cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("spi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("spi"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101925")
                .name("Tainted Spring")
                .type("Action Modifier")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101928")
                .name("Taking the Skin: Minion")
                .type("Action Modifier / Combat")
                .reflex()
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("abo"))));

        add(cards, CardBuilder.create("101935")
                .name("Tangle Atropos' Hand")
                .type("Action Modifier")
                .disciplines("tem pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101951")
                .name("Telepathic Vote Counting")
                .type("Action Modifier")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ReferendumView::cancel)))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(vid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(vid, "Telepathic Vote Counting")))))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING),
                                existsViewMatching(allOf(isVampire(), isReady()))))));

        add(cards, CardBuilder.create("101957")
                .name("Tenebrous Form")
                .type("Action Modifier")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Tenebrous Form"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Tenebrous Form")
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_NO_OBT:1")))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100097")
                .name("The Art of Memory")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100622")
                .name("The Eldest Are Kholo")
                .type("Action Modifier / Reaction")
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(isReadyToReact())));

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

        add(cards, CardBuilder.create("100873")
                .name("The Guruhi Are the Land")
                .type("Action Modifier")
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101062")
                .name("The Kiss of Ra")
                .type("Action Modifier")
                .disciplines("for")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    action.blockingMinion().ifPresent(blocker -> StandardGameActions.payBlood(blocker, 2));
                                    action.set("canceledBeforeResolution", true);
                                    action.set(Attributes.BLOCKING_MINION, (UUID) null);
                                    game.view().appendCurrentActionLogDetail(
                                            "The Kiss of Ra cancels block (-2 blood) and ends action without combat");
                                    action.fail();
                                }))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                anyOf(isReady(), isInTorpor()),
                                canPayBlood(3),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(net.vekn.vtes.views.ActionView::blockingMinion)
                                        .filter(b -> isVampire().test(game, b)
                                                && !vampireWith("for").test(game, b))
                                        .isPresent())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    action.blockingMinion().ifPresent(blocker -> {
                                        StandardGameActions.payBlood(blocker, 2);
                                        game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                                                blocker.id(),
                                                Region.TORPOR,
                                                net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                    });
                                    action.set("canceledBeforeResolution", true);
                                    action.set(Attributes.BLOCKING_MINION, (UUID) null);
                                    game.view().appendCurrentActionLogDetail(
                                            "The Kiss of Ra [FOR] cancels block (-2 blood, torpor) and ends action");
                                    action.fail();
                                }))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                anyOf(isReady(), isInTorpor()),
                                canPayBlood(3),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(net.vekn.vtes.views.ActionView::blockingMinion)
                                        .filter(b -> isVampire().test(game, b)
                                                && !vampireWith("for").test(game, b))
                                        .isPresent()))));

        add(cards, CardBuilder.create("101226")
                .name("The Missing Voice")
                .type("Action Modifier")
                .disciplines("mel cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("cel"), hasMinCapacity(5)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("mel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101575")
                .name("The Red Question")
                .type("Action Modifier")
                .bloodCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101805")
                .name("The Sleeping Mind")
                .type("Action Modifier")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> effect
                                        .optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false)))
                        .argument(StandardGameActions.lockedReadyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                existsViewMatching(allOf(isVampire(), isReady(), isLocked())))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> action.set(Attributes.MINIONS_CANNOT_UNLOCK, true)))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101975")
                .name("Those Who Endure Judge")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasMinCapacity(5)))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101978")
                .name("Threats")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Threats"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Threats"))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), isBleedAction()))));
    }

    private static void registerPart7(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101998")
                .name("Touch of Clarity")
                .type("Action Modifier / Reaction")
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("dem"))
                        .usable(readyToReactWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithSuperior("dem"))
                        .usable(readyToReactWithBlood(1))));

        add(cards, CardBuilder.create("102011")
                .name("Transfusion")
                .type("Action Modifier")
                .disciplines("thn nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102026")
                .name("Trochomancy")
                .type("Action Modifier")
                .disciplines("aus nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("nec"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "nec"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "nec"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102041")
                .name("True Love's Face")
                .type("Action Modifier")
                .disciplines("obf pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from True Love's Face"))
                        .assignable(vampireWithAll("obf", "pre"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach()))
                        .assignable(vampireWithAllSuperior("obf", "pre"))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT)))));

        add(cards, CardBuilder.create("102044")
                .name("Truth of a Thousand Lies")
                .type("Action Modifier")
                .disciplines("ser")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102058")
                .name("Uncontrollable Rage")
                .type("Action Modifier")
                .disciplines("pro")
                .bloodCost(2)
                .combatEffect(CombatEffectDefinition.builder("102058:inf")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, 1, "+1 hand strike damage from Uncontrollable Rage")
                        .aggravatedHandDamage(true))
                .combatEffect(CombatEffectDefinition.builder("102058:sup")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, 2, "+2 hand strike damage from Uncontrollable Rage")
                        .aggravatedHandDamage(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102058:inf")))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), canPayBlood(2), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102058:sup")))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReady(), canPayBlood(2), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))));

        add(cards, CardBuilder.create("102059")
                .name("Uncontrolled Impulse")
                .type("Action Modifier")
                .clan("Ishtarri")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ishtarri"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102062")
                .name("Under My Skin")
                .type("Action Modifier")
                .disciplines("thn obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102064")
                .name("Under the Skin")
                .type("Action Modifier")
                .disciplines("aus pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "pre"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "pre"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102070")
                .name("Unexpected Coalition")
                .type("Action Modifier / Reaction")
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102073")
                .name("Unholy Radiance")
                .type("Action Modifier / Reaction")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102077")
                .name("Unleash the Hounds")
                .type("Action Modifier")
                .disciplines("vis dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("dom"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("vis"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithSuperior("vis"), hasTrait("slave"), hasClan("Gargoyle")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102263")
                .name("Unleashing the Bestial Soul")
                .type("Action Modifier")
                .clan("Salubri")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(target -> TimedMinionRestrictions.apply(
                                                target,
                                                MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION,
                                                action.actingPlayerId(),
                                                "102263"))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .selections(1, 1)
                                .build())
                        .assignable(allOf(vampireWith("dom"), hasClan("Salubri")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.SELECT_BLOCKERS),
                                hasNoBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(target -> TimedMinionRestrictions.apply(
                                                target,
                                                MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION,
                                                action.actingPlayerId(),
                                                "102263")))
                                .costModifier(ctx -> {
                                    if (ctx.actionType() != GameActionType.REACTION) {
                                        return CostModifier.CostDelta.ZERO;
                                    }
                                    ActionView act = ctx.game().view().currentAction().orElse(null);
                                    if (act == null) {
                                        return CostModifier.CostDelta.ZERO;
                                    }
                                    boolean unconsumed = act.attachedEffects().stream()
                                            .anyMatch(e -> "102263_2".equals(e.definition().id())
                                                    && !e.optionalBoolean(
                                                            Attributes.NEXT_REACTION_COST_CONSUMED, false));
                                    return unconsumed ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .selections(1, 1)
                                .build())
                        .assignable(allOf(vampireWithSuperior("dom"), hasClan("Salubri")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.SELECT_BLOCKERS),
                                hasNoBlockingMinion()))));

        add(cards, CardBuilder.create("102346")
                .name("Unthinkable Humiliation")
                .type("Action Modifier")
                .disciplines("pot pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_OR_LIFE:1")))
                        .assignable(allOf(vampireWithAny("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Unthinkable Humiliation")
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_OR_LIFE:1")))
                        .assignable(allOf(vampireWithAnySuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102097")
                .name("Veil the Legions")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Veil the Legions"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                hasBlockingMinion(),
                                (g, s) -> g.view().currentAction().map(a -> a.intercept() >= a.stealth()).orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Veil the Legions"))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(-1))
                                .unit("blood")
                                .build())
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                hasBlockingMinion(),
                                (g, s) -> g.view().currentAction().map(a -> a.intercept() >= a.stealth()).orElse(false)))
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .evaluate(av -> {
                            int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                            if (amount > 0) {
                                av.subject().map(View::controller).ifPresent(ctrl -> ctrl.set(
                                        Attributes.FUTURE_ACTION_STEALTH_CHARGES,
                                        ctrl.optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0) + amount));
                            }
                        })));

        add(cards, CardBuilder.create("102100")
                .name("Velvet Tongue")
                .type("Action Modifier / Reaction")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ser"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("ser"))
                        .usable(isReadyToReact()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102104")
                .name("Venenation")
                .type("Action Modifier")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102124")
                .name("Virtuosa")
                .type("Action Modifier")
                .disciplines("mel pre")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), canPayBlood(3)))));

        add(cards, CardBuilder.create("102264")
                .name("Visions of Gehenna")
                .type("Action Modifier")
                .clan("Ravnos")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, effect, blocker) ->
                                        blocker.optionalCard().map(Card::isAlly).orElse(false)))
                        .assignable(allOf(vampireWith("pre"), hasClan("Ravnos")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, effect, blocker) ->
                                        blocker.optionalCard().map(Card::isAlly).orElse(false))
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Visions of Gehenna")
                                .limitedBleed())
                        .assignable(allOf(vampireWithSuperior("pre"), hasClan("Ravnos")))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CardBuilder.create("102131")
                .name("Voter Captivation")
                .type("Action Modifier")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> StandardGameActions.resolveVoterCaptivation(
                                                game, ref, effect, false))))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POST_REFERENDUM),
                                referendumPassed())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> StandardGameActions.resolveVoterCaptivation(
                                                game, ref, effect, true))))
                        .argument(StandardGameActions.voterCaptivationPoolAmountArgument(Attributes.AMOUNT))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReady(),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POST_REFERENDUM),
                                referendumPassed()))));

        add(cards, CardBuilder.create("102138")
                .name("Walk of Caine")
                .type("Action Modifier")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("san"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102140")
                .name("Walk through Arcadia")
                .type("Action Modifier")
                .clan("Malkavian antitribu")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Malkavian antitribu"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102143")
                .name("Wanderer's Counsel")
                .type("Action Modifier / Reaction")
                .clan("Akunanse")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102168")
                .name("Weigh the Heart")
                .type("Action Modifier")
                .disciplines("aus ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAll("aus", "ser"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithAllSuperior("aus", "ser"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102285")
                .name("Where the Veil Thins")
                .type("Action Modifier")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Where the Veil Thins"))
                        .assignable(vampireWith("obl"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Where the Veil Thins")
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_NO_OBL:1")))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102183")
                .name("Will-o'-the-Wisp")
                .type("Action Modifier")
                .disciplines("chi")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("chi"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102204")
                .name("Zapaderin")
                .type("Action Modifier")
                .clan("Ravnos")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102205")
                .name("Zephyr")
                .type("Action Modifier")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWith("cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102370")
                .name("Backroom Deal")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithTitle(Title.PRIMOGEN), hasSect(Sect.CAMARILLA)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102376")
                .name("Deadly Secrets")
                .type("Action Modifier")
                .clan("Nosferatu")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWith("obf"), hasClan("Nosferatu")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(allOf(vampireWithSuperior("obf"), hasClan("Nosferatu")))
                        .usable(isReady())));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
