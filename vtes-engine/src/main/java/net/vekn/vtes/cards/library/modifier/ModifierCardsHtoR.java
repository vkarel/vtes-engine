package net.vekn.vtes.cards.library.modifier;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.*;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Modifier library card registrations (93 cards, alphabetical).
 */
public final class ModifierCardsHtoR {

    private ModifierCardsHtoR() {
    }

    /**
     * Registers part 1 of ModifierCardsHtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, hagsWrinkles("100877"));

        add(cards, hallOfHadesCourt("100878"));

        add(cards, ModifierShard2StubHelpers.hayRide("100899"));

        add(cards, heartsDesire("100905"));

        add(cards, CardBuilder.create("102328")
                .name("Hedonism")
                .type("Action Modifier")
                .path("Cathari")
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

        add(cards, ModifierShard2StubHelpers.hiddenLurker("100916"));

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
                                    return CardRequirements.gameActionUsesAnyDiscipline(
                                            currentGa, java.util.Set.of("aus"));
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
                                    return CardRequirements.gameActionUsesAnyDiscipline(
                                            currentGa, java.util.Set.of("aus"));
                                }))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.cancelParent())));

        add(cards, ModifierShard2StubHelpers.highAye("100924"));

        add(cards, highOrun("100927"));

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

        add(cards, ModifierShard2StubHelpers.iAmLegion("100947"));

        add(cards, ModifierShard2StubHelpers.igolisLoyalty("100950"));

        add(cards, inevitabilityOfTheVoid("100974"));

        add(cards, innocentBystander("100987"));

        add(cards, inspireGreatness("100992"));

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
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.markUsedThisTurn("100994:sup");
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithAllSuperior("cel", "pro"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && !subject.isUsedThisTurn("100994:sup"),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .orElse(false)))));

        add(cards, intoThinAir("101001"));

        add(cards, CardBuilder.create("102251")
                .name("Invigorate")
                .type("Action Modifier")
                .sect(Sect.ANARCH)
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
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Iron Glare"))
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, ModifierCardHelpers.kholo("101011", "Ishtarri Kholo", "Ishtarri"));

        add(cards, ModifierShard2StubHelpers.kindredManipulation("101051"));

        add(cards, CardBuilder.create("101062")
                .name("The Kiss of Ra")
                .type("Action Modifier")
                .disciplines("for")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> {
                                    action.blockingMinion().ifPresent(blocker -> StandardGameActions.payBlood(blocker, 2));
                                    action.set(Attributes.BLOCKING_MINION, (UUID) null);
                                    game.view().appendCurrentActionLogDetail(
                                            "The Kiss of Ra cancels block (-2 blood) and ends action without combat");
                                    action.endImmediatelyUnsuccessfully();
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
                                    action.set(Attributes.BLOCKING_MINION, (UUID) null);
                                    game.view().appendCurrentActionLogDetail(
                                            "The Kiss of Ra [FOR] cancels block (-2 blood, torpor) and ends action");
                                    action.endImmediatelyUnsuccessfully();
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

        add(cards, knottedCord("101064"));

        add(cards, layLow("101075"));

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

        add(cards, ModifierShard2StubHelpers.lobotomy("101116"));

        add(cards, ModifierShard2StubHelpers.looseCannon("101122"));

        add(cards, CardBuilder.create("101125")
                .name("Lost in Crowds")
                .type("Action Modifier")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Lost in Crowds"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(
                                isReady(),
                                canGainStealth(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> !a.hasPlayedCardInAction("101001"))
                                        .orElse(true))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Lost in Crowds"))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReady(),
                                canGainStealth(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> !a.hasPlayedCardInAction("101001"))
                                        .orElse(true)))));

        add(cards, CardBuilder.create("102273")
                .name("Loup")
                .type("Action Modifier")
                .clan("Toreador")
                .actionModifier(LibraryActionModifiers.globalClanStealth("Toreador", 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions::applyLoup))
                        .assignable(vampireOfClan(Clan.TOREADOR))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null
                                        && !game.view().optionalBoolean(Attributes.LOUP_PLAYED_THIS_TURN, false)))));

        add(cards, madrigal("101141"));

        add(cards, CardBuilder.create("102331")
                .name("Magnetic Authority")
                .type("Action Modifier")
                .path("Power and the Inner Voice")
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

        add(cards, makeAnExample("101146"));

        add(cards, ModifierShard2StubHelpers.malleableVisage("101159"));

        add(cards, CardBuilder.create("101162")
                .name("Mantle of the Moon")
                .type("Action Modifier")
                .clan("Ravnos")
                .bloodCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((g, act, eff, cand) -> true))
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(isReady(), canPayBlood(4), asActionIsAnnounced()))));

        add(cards, ModifierShard2StubHelpers.markedPath("101169"));
    }

    /**
     * Registers part 2 of ModifierCardsHtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, masca("101177"));

        add(cards, ModifierShard2StubHelpers.maskOfAThousandFaces("101179"));

        add(cards, ModifierShard2StubHelpers.massassisHonor("101186"));

        add(cards, memoryRift("101199"));

        add(cards, mindOfTheWilds("101214"));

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
                                .build())
                        .pressGrant(PressGrant.builder("101216:press")
                                .direction(PressDirection.EITHER)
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

        add(cards, mirrorImage("101222"));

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
                                .onBlockedBeforeCombat((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.endImmediatelyUnsuccessfully();
                                }))
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(vampireWithSuperior("tha"))
                        .usable(isReady())));

        add(cards, mirrorsVisage("101224"));

        add(cards, ModifierShard2StubHelpers.theMissingVoice("101226"));

        add(cards, mobRule("101230"));

        add(cards, molesTunneling("101234"));

        add(cards, ModifierShard2StubHelpers.momentaryDelay("101236"));

        add(cards, CardBuilder.create("101239")
                .name("Monkey Wrench")
                .type("Action Modifier")
                .sect(Sect.ANARCH)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(1)
                                .max(av -> maxAffordableMonkeyWrenchX(av))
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

        add(cards, ModifierShard2StubHelpers.mouthpiece("101245"));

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
                        .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, ModifierShard2StubHelpers.neutralGuard("101276"));

        add(cards, CardBuilder.create("101282")
                .name("Ni Dieu ni Ma\u00eetre")
                .type("Action Modifier")
                .sect(Sect.ANARCH)
                .disciplines("ani for vic")
                .combatEffect(CombatEffectDefinition.builder("101282:no_maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverToLongForbidden(true)
                        .maneuverToCloseForbidden(true)
                        .build())
                .combatEffect(CombatEffectDefinition.builder("101282:strength")
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, 1, "+1 strength from Ni Dieu ni Ma\u00eetre")
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) -> {
                                    if (eff.effectDisciplines().contains("for")) {
                                        action.addBlockAttemptCost("VAMPIRE_BLOOD:1");
                                    }
                                })
                                .combatCarryovers((game, eff) -> {
                                    java.util.List<CombatCarryoverSpec> specs = new java.util.ArrayList<>();
                                    if (eff.effectDisciplines().contains("ani")) {
                                        specs.add(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.DEFENDING_MINION, "101282:no_maneuver"));
                                    }
                                    if (eff.effectDisciplines().contains("vic")) {
                                        specs.add(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "101282:strength"));
                                    }
                                    return specs;
                                }))
                        .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.multiDiscipline("ani", "for", "vic"))
                        .assignable(allOf(vampireWithAny("ani", "for", "vic"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))));

        add(cards, nightshades("101286"));

        add(cards, ModifierShard2StubHelpers.noConfidence("101290"));

        add(cards, notoriousBrutality("101304"));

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

        add(cards, occlusion("101313"));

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
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game)))));

        add(cards, CardBuilder.create("102278")
                .name("Ominous Chorus")
                .type("Action Modifier / Reaction")
                .clan("Lasombra")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 3, "+3 votes from Ominous Chorus"))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 3, "+3 votes from Ominous Chorus"))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isReadyToReact(),
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game)))));

        add(cards, ModifierCardHelpers.kholo("101332", "Osebo Kholo", "Osebo"));

        add(cards, CardBuilder.create("102300")
                .name("Paths in Two Worlds")
                .type("Action Modifier")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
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
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Paths in Two Worlds")
                                .resolutionEffect(new net.vekn.vtes.effects.definitions.ActionResolutionEffect(
                                        net.vekn.vtes.enums.ActionResolutionTiming.ON_SUCCESS,
                                        (game, action, effect) -> {
                                            View actor = action.actingMinion();
                                            if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game,
                                                        StandardGameActions.PATHS_IN_TWO_WORLDS_UNLOCK,
                                                        action.actingPlayerId(),
                                                        actor.id(),
                                                        action.id());
                                            }
                                        })))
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

        add(cards, patternsInTheChaos("101378"));

        add(cards, penitentResilience("101382"));

        add(cards, ModifierShard2StubHelpers.perfectClarity("101386"));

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
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Perfect Paragon",
                                        (game, action, effect) -> {
                                            View blocker = action.blockingMinion().orElse(null);
                                            View actor = action.actingMinion();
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

        add(cards, ModifierShard2StubHelpers.permanency("101389"));

        add(cards, ModifierShard2StubHelpers.phantomSpeaker("101397"));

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
                        .combat(LibraryCombatHelpers.dodgeStrikeEffect("101402:sup"))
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
                        .usable(allOf(isReady(), hasRawBlood(1))))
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
                                    combat.parentAction().ifPresent(a -> {
                                        a.set(Attributes.POCKET_OUT_OF_TIME_ACTIVE, true);
                                        effectView.subjectId().ifPresent(sid ->
                                                a.recordPlayedEffect(GameActionType.MODIFIER, sid, "101405"));
                                    });
                                    effectView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    StandardGameActions.queueNextCombatFromEndOfCombat(game, combat);
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(
                                hasRawBlood(1),
                                StandardGameActions::canQueueCombatAtEndOfCombat,
                                (g, s) -> g != null && s != null && g.view().currentCombat()
                                        .flatMap(CombatView::parentAction)
                                        .filter(a -> s.id().equals(a.actingMinionId()))
                                        .filter(a -> !a.hasPlayedModifier(s.id(), "101405"))
                                        .isPresent()))));
    }

    /**
     * Registers part 3 of ModifierCardsHtoR (23 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, powerOfOne("101429"));

        add(cards, predatorsMastery("101478"));

        add(cards, predatorsTransformation("101479"));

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
                                (game, subject) -> game != null
                                        && ModifierCardHelpers.inPoliticalPollingBeforeVotes(game)))));

        add(cards, promiseOf1528("101494"));

        add(cards, propagandaOfTheDeed("101496"));

        add(cards, provisionOfTheSilsila("101503"));

        add(cards, psalmOfTheDamned("101505"));

        add(cards, psychomachia("101511"));

        add(cards, quicksilverContemplation("101533"));

        add(cards, randomPatterns("101540"));

        add(cards, ModifierShard2StubHelpers.rant("101541"));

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
                        .combat(net.vekn.vtes.effects.combat.CombatEffectDefinition.builder("101542:sup")
                                .duration(net.vekn.vtes.enums.CombatEffectDuration.STRIKE)
                                .usableSteps(net.vekn.vtes.enums.CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(net.vekn.vtes.effects.combat.StrikeDefinition.builder(
                                                "101542:sup", net.vekn.vtes.enums.StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(
                                                net.vekn.vtes.enums.CombatRange.CLOSE,
                                                net.vekn.vtes.enums.CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierShard2StubHelpers.rebirth("101565"));

        add(cards, recurringContemplation("101572"));

        add(cards, ModifierShard2StubHelpers.redHerring("101573"));

        add(cards, ModifierShard2StubHelpers.theRedQuestion("101575"));

        add(cards, CardBuilder.create("102337")
                .name("Relentlessness")
                .type("Action Modifier")
                .path("Power and the Inner Voice")
                .disciplines("cel for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create("102337")
                        .name("Relentlessness [for] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Relentlessness"))
                        .assignable(allOf(vampireWith("for"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create("102337_2")
                        .name("Relentlessness [FOR] (Fail Block)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(allOf(vampireWithSuperior("for"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create("102337:cel")
                        .name("Relentlessness [cel] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Relentlessness"))
                        .assignable(allOf(vampireWith("cel"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create("102337:cel_sup")
                        .name("Relentlessness [CEL] (Fail Block)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(allOf(vampireWithSuperior("cel"), hasPath("Power and the Inner Voice")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))));

        add(cards, repulsion("101606"));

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

        add(cards, ModifierShard2StubHelpers.revelationOfDesire("101622"));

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

        add(cards, ritualOfTheBitterRose("101642"));
    }

    private static EntityChoiceArgument allyOrYoungerVampireChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && isReady().test(av.game(), v)
                                    && (isAlly().test(av.game(), v)
                                    || (subj != null && LibraryCardSupport.isYoungerVampire(av.game(), v, subj))))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument anyReadyMinionChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static void applyHallMultiplier(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        action.set(Attributes.MULTIPLIER_PLAYED, true);
        game.view().currentReferendum().ifPresent(ref -> ref.set(Attributes.DOUBLE_ACTING_VOTES, true));
    }

    private static BiPredicate<Game, View> blockingMinionIsAllyOrYounger() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> isAlly().test(game, b) || LibraryCardSupport.isYoungerVampire(game, b, subject))
                .orElse(false);
    }

    private static void burnMinionBloodOrLife(Game game, View minion, int amount) {
        if (isVampire().test(game, minion)) {
            LibraryCardSupport.burnUpToBlood(minion, amount);
        } else if (isImbued().test(game, minion)) {
            int rem = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - amount);
            minion.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
            }
        } else if (isAlly().test(game, minion)) {
            int rem = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - amount);
            minion.set(Attributes.LIFE, rem);
            if (rem <= 0) {
                game.queue().push(Events.changeMinionRegion(minion.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        }
    }

    private static int maxAffordableMonkeyWrenchX(GameActionView av) {
        if (av == null || av.game() == null) {
            return 1;
        }
        View subject = av.subject().orElse(null);
        if (subject == null) {
            return 1;
        }
        Game game = av.game();
        View provider = av.provider().orElse(null);
        Card card = provider != null
                ? provider.optionalCard().orElse(null)
                : game.cards().byId("101239");
        PlayerView payingPlayer = subject.optionalId(Attributes.CONTROLLER)
                .map(id -> game.getView(id, PlayerView.class))
                .orElse(null);
        for (int x = 3; x >= 1; x--) {
            CostModifier.CostContext ctx = new CostModifier.CostContext(
                    game, card, provider, GameActionType.MODIFIER, subject, payingPlayer, null,
                    0, 0, x, 0);
            if (CardCostCalculator.canPayEffectiveCost(ctx)) {
                return x;
            }
        }
        return 1;
    }

    private static BiPredicate<Game, View> hasReadyYoungerVampire() {
        return (game, subject) -> game != null && subject != null
                && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && LibraryCardSupport.isYoungerVampire(game, v, subject));
    }

    private static BiPredicate<Game, View> hasReadyAllyOrYoungerVampire() {
        return (game, subject) -> game != null && subject != null
                && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && (isAlly().test(game, v)
                || LibraryCardSupport.isYoungerVampire(game, v, subject)));
    }

    private static void failIfAllyOrYoungerBlocking(Game game, ActionView action) {
        if (action.state() != ActionState.BLOCK_ATTEMPT) {
            return;
        }
        View actor = action.actingMinion();
        View blocker = action.blockingMinion().orElse(null);
        if (actor != null && blocker != null
                && (isAlly().test(game, blocker) || LibraryCardSupport.isYoungerVampire(game, blocker, actor))) {
            action.failCurrentBlock();
        }
    }

    /**
     * Builds {@code Hag's Wrinkles} ({@code 100877}): equip actions only; {@code [obf]} +2 stealth;
     * {@code [thn]} unlock on successful equip; {@code [THN]} +1 stealth and unlock on successful equip.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hagsWrinkles(String id) {
        BiPredicate<Game, View> isEquipAction = (game, subject) -> game != null
                && game.view().currentAction()
                .map(action -> ActionModifier.isEquipAction(game, action))
                .orElse(false);
        return ModifierCardHelpers.modifierCard(id, "Hag's Wrinkles", "thn obf", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Hag's Wrinkles"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), isEquipAction, canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), isEquipAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Hag's Wrinkles")
                                .onSuccess((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), isEquipAction)));
    }

    /**
     * Builds {@code Hall of Hades' Court} ({@code 100878}): {@code [tem]/[dom]} Action Modifier /
     * Reaction, cost 1 blood — polling step of a political action.
     * {@code [dom]} (ID {@code "100878"}): cap 5+, +2 votes; {@code [tem]}: cancel reaction played
     * by a younger vampire without {@code [tem]}; {@code [TEM]}: Multiplier (ready unlocked vampire
     * other than acting vampire) doubling acting vampire's votes when tallying results.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hallOfHadesCourt(String id) {
        BiPredicate<Game, View> pollingPolitical = (game, subject) -> game != null
                && subject != null
                && ModifierCardHelpers.inPoliticalPollingReferendum(game);
        BiPredicate<Game, View> cancelableReaction = (game, subject) -> {
            if (!pollingPolitical.test(game, subject)) {
                return false;
            }
            GameActionView ga = game.view().currentGameAction().orElse(null);
            if (ga == null || ga.definition().type() != GameActionType.REACTION) {
                return false;
            }
            View reacting = ga.subject().orElse(null);
            if (reacting == null || !isVampire().test(game, reacting)) {
                return false;
            }
            return LibraryCardSupport.isYoungerVampire(game, reacting, subject)
                    && !vampireWith("tem").test(game, reacting);
        };
        BiPredicate<Game, View> multiplierCommon = (game, subject) -> pollingPolitical.test(game, subject)
                && canPayBlood(1).test(game, subject)
                && game.view().currentAction()
                .filter(a -> !subject.id().equals(a.actingMinionId()))
                .filter(a -> !a.optionalBoolean(Attributes.MULTIPLIER_PLAYED, false))
                .isPresent()
                && game.view().currentReferendum()
                .filter(ref -> !ReferendumModifier.forbidsOtherVoteMultipliers(game, ref, subject))
                .isPresent();

        return CardBuilder.create(id)
                .name("Hall of Hades' Court")
                .type("Action Modifier / Reaction")
                .disciplines("tem dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Hall of Hades' Court [dom] (+2 Votes)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Hall of Hades' Court"))
                        .assignable(allOf(vampireWith("dom"), hasMinCapacity(5)))
                        .usable(allOf(isReady(), canPayBlood(1), pollingPolitical)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":cancel_mod")
                        .name("Hall of Hades' Court [tem] (Cancel Reaction — Action Modifier)")
                        .modifier()
                        .cancelWindow()
                        .assignable(vampireWith("tem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), cancelableReaction))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":cancel_react")
                        .name("Hall of Hades' Court [tem] (Cancel Reaction — Reaction)")
                        .reaction()
                        .cancelWindow()
                        .assignable(vampireWith("tem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyToReact(), canPayBlood(1), not(isActingPlayer()), cancelableReaction))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":multiplier_mod")
                        .name("Hall of Hades' Court [TEM] (Multiplier — Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> applyHallMultiplier(game, action)))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReadyAndUnlocked(), multiplierCommon)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":multiplier_react")
                        .name("Hall of Hades' Court [TEM] (Multiplier — Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> applyHallMultiplier(game, action)))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReadyToReact(), multiplierCommon)));
    }

    /**
     * Builds {@code Heart's Desire} ({@code 100905}): 1 blood, bleed action; {@code [aus][chi]}
     * +1 bleed (limited) and fail current block by ally or younger vampire; {@code [AUS][CHI]}
     * +2 bleed (limited) and same.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder heartsDesire(String id) {
        return CardBuilder.create(id)
                .name("Heart's Desire")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("aus chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Heart's Desire")
                                .limitedBleed()
                                .onAttach((game, action, eff) -> failIfAllyOrYoungerBlocking(game, action)))
                        .assignable(vampireWithAll("aus", "chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Heart's Desire")
                                .limitedBleed()
                                .onAttach((game, action, eff) -> failIfAllyOrYoungerBlocking(game, action)))
                        .assignable(vampireWithAllSuperior("aus", "chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code High Orun} ({@code 100927}): Burn Option, requires a Laibon with 3+ Orun.
     * For the remainder of this action, cards requiring any Disciplines cost this Laibon 1 less
     * blood, and controller's hand size is +1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder highOrun(String id) {
        BiPredicate<Game, View> hasThreeOrun = (game, subject) -> ModifierCardHelpers.countOrunOn(subject) >= 3;
        CostModifier disciplineDiscount = ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean requiresDisc = Disciplines.VAMPIRE_DISCIPLINES.stream()
                    .anyMatch(d -> ctx.card().get(d) != null);
            if (!requiresDisc) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID minionId = ctx.payingMinion().id();
            boolean activeOnMinion = ctx.game().view().currentAction()
                    .map(a -> a.attachedEffects().stream().anyMatch(e -> id.equals(e.optionalCardId().orElse(null))
                            && Optional.of(minionId).equals(e.subjectId())))
                    .orElse(false);
            return activeOnMinion ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
        };

        return CardBuilder.create(id)
                .name("High Orun")
                .type("Action Modifier / Reaction")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("High Orun (Action Modifier)")
                        .modifier(highOrunEffect(ActionEffectDefinition.modifier(), disciplineDiscount))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasThreeOrun))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("High Orun (Reaction)")
                        .reaction(highOrunEffect(ActionEffectDefinition.reaction(), disciplineDiscount))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasThreeOrun))
                        .usable(isReadyToReact()));
    }

    private static ActionEffectDefinition.Builder highOrunEffect(
            ActionEffectDefinition.Builder builder, CostModifier discount) {
        return builder
                .costModifier(discount)
                .onAttach((game, action, eff) -> eff.subject().ifPresent(s -> {
                    PlayerView ctrl = game.view().player(s.controllerId());
                    if (ctrl != null) {
                        int baseHand = ctrl.optionalInteger(Attributes.HAND_SIZE, 7);
                        ctrl.set(Attributes.HAND_SIZE, baseHand + 1);
                        eff.set(Attributes.AMOUNT, 1);
                        eff.set("highOrunController", ctrl.id());
                    }
                }))
                .onResolution((game, action, eff) -> {
                    if (eff.optionalInteger(Attributes.AMOUNT, 0) > 0) {
                        eff.set(Attributes.AMOUNT, 0);
                        UUID ctrlId = eff.optionalId("highOrunController")
                                .or(() -> eff.subject().map(View::controllerId))
                                .orElse(null);
                        PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
                        if (ctrl != null) {
                            int curHand = ctrl.optionalInteger(Attributes.HAND_SIZE, 7);
                            ctrl.set(Attributes.HAND_SIZE, Math.max(1, curHand - 1));
                        }
                    }
                });
    }

    /**
     * Builds {@code Inevitability of the Void} ({@code 100974}): during bleed action,
     * {@code [aus][nec]} +1 bleed (limited); {@code [AUS][NEC]} +1 bleed per 10 cards in target's ash heap (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder inevitabilityOfTheVoid(String id) {
        return ModifierCardHelpers.modifierCard(id, "Inevitability of the Void", "aus nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Inevitability of the Void")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("aus"), vampireWith("nec")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .id("100974:sup")
                                .limitedBleed())
                        .assignable(allOf(vampireWithSuperior("aus"), vampireWithSuperior("nec")))
                        .usable(allOf(isReady(), isBleedAction())));
    }

    /**
     * Builds {@code Innocent Bystander} ({@code 100987}): Ventrue antitribu; on successful bleed,
     * remove the top card of the target Methuselah's crypt from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder innocentBystander(String id) {
        return ModifierCardHelpers.modifierCard(id, "Innocent Bystander", null, 0)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.targetPlayer().ifPresent(target -> {
                                    List<CardView> crypt = target.crypt();
                                    if (!crypt.isEmpty()) {
                                        crypt.getFirst().moveTo(Region.REMOVED);
                                        target.reconcile();
                                    }
                                })))
                        .assignable(vampireOfClan(Clan.VENTRUE_ANTITRIBU))
                        .usable(allOf(
                                isReady(),
                                isActingMinion(),
                                isBleedAction(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .filter(a -> a.actionKind() == ActionKind.BLEED)
                                        .filter(a -> a.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1)
                                        .filter(a -> a.targetPlayer().map(p -> !p.crypt().isEmpty()).orElse(false))
                                        .isPresent())));
    }

    /**
     * Builds {@code Inspire Greatness} ({@code 100992}): cost 1, non-acting ready vampire;
     * {@code [pot][pre]} acting ally or younger vampire gets +1 strength this action;
     * {@code [POT][PRE]} +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder inspireGreatness(String id) {
        String str1Id = id + ":str1";
        String str2Id = id + ":str2";
        BiPredicate<Game, View> actingIsAllyOrYounger = (game, s) -> game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(actor -> isAlly().test(game, actor)
                        || (isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                        < s.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Inspire Greatness")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, str1Id)))
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), not(isActingMinion()), actingIsAllyOrYounger)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, str2Id)))
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), not(isActingMinion()), actingIsAllyOrYounger)));
    }

    /**
     * Builds {@code Into Thin Air} ({@code 101001}): do not replace until unlock phase;
     * {@code [obf]} +1 stealth; {@code [OBF]} +2 stealth; once this action may burn 1 blood to
     * give an ally or younger vampire -1 intercept; cannot be played on the same action as
     * Lost in Crowds ({@code 101125}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder intoThinAir(String id) {
        BiPredicate<Game, View> noLostInCrowds = (game, subject) -> game != null
                && game.view().currentAction()
                .map(a -> !a.hasPlayedCardInAction("101125"))
                .orElse(true);
        ActionEffectDefinition burnInterceptEff = ActionEffectDefinition.modifier()
                .id(id + ":burn_intercept_eff")
                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Into Thin Air",
                        (game, action, eff) -> action.blockingMinionId()
                                .equals(eff.optionalId(Attributes.TARGET_MINION)))
                .onAttach((game, action, eff) -> {
                    action.set("intoThinAirInterceptAvailable", false);
                    eff.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                })
                .build();
        GameActionDefinition burnIntercept = GameActionDefinitionBuilder.create(id + ":burn_intercept")
                .name("Into Thin Air: Burn 1 Blood for -1 Intercept")
                .modifier(burnInterceptEff)
                .argument(allyOrYoungerVampireChoice())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isActingMinion(),
                        hasRawBlood(1),
                        hasReadyAllyOrYoungerVampire(),
                        (game, subject) -> game != null && game.view().currentAction()
                                .filter(a -> a.optionalBoolean("intoThinAirInterceptAvailable", false))
                                .isPresent()))
                .build();
        return CardBuilder.create(id)
                .name("Into Thin Air")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("obf")
                .actionEffectDefinition(burnInterceptEff)
                .providedGameAction(burnIntercept)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Into Thin Air")
                                .onAttach((game, action, eff) -> action.set("intoThinAirInterceptAvailable", true)))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth(), noLostInCrowds)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Into Thin Air")
                                .onAttach((game, action, eff) -> action.set("intoThinAirInterceptAvailable", true)))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth(), noLostInCrowds)));
    }

    private static boolean isMortal(View v) {
        return v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                || v.optionalCard()
                .map(ModifierCardHelpers::isMortalAllyCard)
                .orElse(false);
    }

    /**
     * Builds {@code Knotted Cord} ({@code 101064}): requires infernal vampire; polling step of a
     * political action: force a younger vampire to abstain.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder knottedCord(String id) {
        BiPredicate<Game, View> pollingPolitical = (game, subject) -> game != null
                && ModifierCardHelpers.inPoliticalPollingReferendum(game);
        return CardBuilder.create(id)
                .name("Knotted Cord")
                .type(ModifierCardHelpers.AM_REACT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Knotted Cord")))))
                        .assignable(allOf(isVampire(), isInfernal()))
                        .usable(allOf(isReady(), isActingMinion(), pollingPolitical, hasReadyYoungerVampire()))
                        .argument(LibraryCardSupport.youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Knotted Cord")))))
                        .assignable(allOf(isVampire(), isInfernal()))
                        .usable(allOf(isReadyToReact(), pollingPolitical, hasReadyYoungerVampire()))
                        .argument(LibraryCardSupport.youngerVampireChoice()));
    }

    /**
     * Builds {@code Lay Low} ({@code 101075}): Anarch Action Modifier / Combat, cost 1 blood —
     * only usable when a Blood Hunt referendum passes and would burn this Anarch. Moves this
     * Anarch to its permanent controller's uncontrolled region (breaking any temporary control
     * effects), preserving all attached cards and counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder layLow(String id) {
        return CardBuilder.create(id)
                .name("Lay Low")
                .type("Action Modifier / Combat")
                .sect(Sect.ANARCH)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Lay Low")
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                canPayBlood(1),
                                (game, subject) -> game != null
                                        && subject != null
                                        && subject.isInPlay()
                                        && game.view().currentReferendum()
                                        .filter(ref -> StandardGameActions.BLOOD_HUNT_REFERENDUM
                                                .equals(ref.definition().id()))
                                        .filter(ref -> ref.state() == ReferendumState.POST_REFERENDUM)
                                        .filter(ref -> ref.outcome().orElse(null) == ReferendumOutcome.PASSED)
                                        .filter(ref -> ref.optionalBoolean(
                                                Attributes.BLOOD_HUNT_BURN_PENDING, false))
                                        .filter(ref -> Optional.of(subject.id()).equals(ref.targetMinionId()))
                                        .isPresent()))
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            ReferendumView ref = game.view().mandatoryCurrentReferendum();
                            if (subject == null || ref == null) {
                                return;
                            }
                            Card layLowCard = av.provider().flatMap(View::optionalCard).orElse(null);
                            PlayerView ctrlPlayer = game.view().player(subject.controllerId());
                            int effBlood = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                                    game, layLowCard, av.provider().orElse(null), GameActionType.MODIFIER,
                                    subject, ctrlPlayer, null, 1, 0, 0, 0)).bloodCost();
                            if (effBlood > 0) {
                                StandardGameActions.payBlood(subject, effBlood);
                            }
                            ref.set(Attributes.BLOOD_HUNT_BURN_PENDING, false);
                            UUID permanentCtrl = subject.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO)
                                    .orElse(subject.controllerId());
                            if (permanentCtrl != null) {
                                subject.set(Attributes.CONTROLLER, permanentCtrl);
                            }
                            subject.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, (String) null);
                            subject.set(Attributes.LOCKED, false);
                            subject.moveTo(Region.UNCONTROLLED);
                            av.provider().ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                card.optionalId(Attributes.OWNER)
                                        .map(game.view()::player)
                                        .ifPresent(PlayerView::reconcile);
                            });
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Madrigal} ({@code 101141}): {@code [mel]/[pre]} Action Modifier / Reaction —
     * polling step of a political action before votes and ballots are cast. {@code [pre]} reaction
     * or {@code [mel]} modifier/reaction: +2 votes; {@code [MEL]} modifier/reaction: +2 votes and
     * once results are tallied, vampires casting votes/ballots in agreement with this vampire gain
     * 1 blood while vampires casting votes/ballots in opposition burn 1 blood (no effect if this
     * vampire abstains).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder madrigal(String id) {
        BiPredicate<Game, View> pollingBeforeVotes = (game, subject) -> game != null
                && ModifierCardHelpers.inPoliticalPollingBeforeVotes(game);

        return CardBuilder.create(id)
                .name("Madrigal")
                .type("Action Modifier / Reaction")
                .disciplines("mel pre")
                .gameAction(GameActionDefinitionBuilder.create(id + ":pre")
                        .name("Madrigal [pre] (+2 Votes)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mel_mod")
                        .name("Madrigal [mel] (+2 Votes — Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal"))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mel_react")
                        .name("Madrigal [mel] (+2 Votes — Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal"))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyToReact(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Madrigal [MEL] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal")
                                .onReferendumTally(ModifierCardsHtoR::resolveMadrigalSuperior))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), pollingBeforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_react")
                        .name("Madrigal [MEL] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 2, "+2 votes from Madrigal")
                                .onReferendumTally(ModifierCardsHtoR::resolveMadrigalSuperior))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyToReact(), pollingBeforeVotes)));
    }

    /**
     * Builds {@code Make an Example} ({@code 101146}): Guruhi; non-acting Guruhi when an acting
     * Laibon you control is blocked (before combat): inflict 2 unpreventable damage on both acting
     * Laibon and blocking minion and end the action without combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder makeAnExample(String id) {
        return CardBuilder.create(id)
                .name("Make an Example")
                .type(ModifierCardHelpers.AM_TYPE)
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    LibraryCardSupport.applyUnpreventableDamage(game, action.actingMinion(), 2);
                                    action.blockingMinion().ifPresent(b -> LibraryCardSupport.applyUnpreventableDamage(game, b, 2));
                                    action.endImmediatelyUnsuccessfully();
                                }))
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(allOf(isReady(), hasBlockingMinion(), (game, subject) -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            View actor = action != null ? action.actingMinion() : null;
                            return actor != null
                                    && !actor.id().equals(subject.id())
                                    && Objects.equals(actor.controllerId(), subject.controllerId())
                                    && vampireOfSect(Sect.LAIBON).test(game, actor);
                        })));
    }

    /**
     * Builds {@code Masca} ({@code 101177}): 1 blood; {@code [obf]} +1 stealth; {@code [str]}
     * optional limited additional strike each round of combat this action; {@code [STR]} as
     * {@code [str]} plus +2 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masca(String id) {
        String addStrikeId = id + ":add_strike";
        String strikeActionId = id + ":masca_strike";
        CombatEffectDefinition addStrikeDef = CombatEffectDefinition.builder(addStrikeId)
                .duration(CombatEffectDuration.COMBAT)
                .build();
        CombatEffectDefinition mascaStrikeEff = CombatEffectDefinition.builder(id + ":masca_strike_eff")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                .additionalStrikes(1)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s)) {
                        combat.addLimitedAdditionalStrike(s);
                    }
                }))
                .build();
        GameActionDefinition mascaStrike = GameActionDefinitionBuilder.create(strikeActionId)
                .name("Masca: Optional Additional Strike (Limited)")
                .combat(mascaStrikeEff)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        notInInterruptWindow(),
                        inCombatStep(CombatStep.GAIN_ADDITIONAL_STRIKE),
                        canGainLimitedAdditionalStrike(),
                        (game, subject) -> game != null && subject != null
                                && !subject.isUsedInCombatRound(strikeActionId)
                                && game.view().currentCombat()
                                .map(c -> c.attachedEffects().stream()
                                        .anyMatch(e -> addStrikeId.equals(e.definitionId())
                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                .orElse(false)))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombatRound(strikeActionId)))
                .build();
        return CardBuilder.create(id)
                .name("Masca")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("str obf")
                .bloodCost(1)
                .combatEffect(addStrikeDef)
                .combatEffect(mascaStrikeEff)
                .providedGameAction(mascaStrike)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Masca"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, addStrikeId)))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Masca")
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, addStrikeId)))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction())));
    }

    /**
     * Builds {@code Memory Rift} ({@code 101199}): Anarch, as action is announced: {@code [dem]}
     * chosen titled or younger vampire cannot block; {@code [obf]} +1 stealth; {@code [pre]}
     * strike: combat ends in round 1 if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder memoryRift(String id) {
        String sceId = id + ":r1_sce";
        CombatEffectDefinition sceDef = CombatEffectDefinition.builder(sceId)
                .duration(CombatEffectDuration.ROUND)
                .strikeDefinition(StrikeDefinition.builder(sceId + ":s", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                        .build())
                .build();
        java.util.function.BiFunction<Game, View, List<UUID>> demTargets = (game, actor) -> game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && (isTitled().test(game, v)
                        || (actor != null && LibraryCardSupport.isYoungerVampire(game, v, actor))))
                .map(View::id)
                .toList();
        Function<GameActionView, List<String>> validCodes = av -> {
            View subject = av.subject().orElse(null);
            List<String> owned = new ArrayList<>();
            if (subject != null) {
                if (hasDiscipline("dem").test(av.game(), subject)
                        && !demTargets.apply(av.game(), subject).isEmpty()) {
                    owned.add("dem");
                }
                if (hasDiscipline("obf").test(av.game(), subject)) {
                    owned.add("obf");
                }
                if (hasDiscipline("pre").test(av.game(), subject)) {
                    owned.add("pre");
                }
            }
            return owned;
        };
        return CardBuilder.create(id)
                .name("Memory Rift")
                .type(ModifierCardHelpers.AM_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("dem obf pre")
                .combatEffect(sceDef)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .conditionalDelta(Attributes.STEALTH, 1, "+1 stealth from Memory Rift",
                                        (game, action, eff) -> eff.effectDisciplines().contains("obf"))
                                .forbidsBlock((game, action, eff, blocker) -> eff.effectDisciplines().contains("dem")
                                        && eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .combatCarryovers((game, eff) -> eff.effectDisciplines().contains("pre")
                                        ? List.of(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, sceId))
                                        : List.of()))
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.EFFECT_DISCIPLINES, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .selections(1, 3)
                                .options(av -> validCodes.apply(av).stream()
                                        .map(code -> {
                                            String fullName = DisciplineHelper.toDiscipline(code);
                                            String label = fullName != null && !fullName.isBlank() ? fullName : code;
                                            return new ArgumentPromptSpec.OptionItem(code, label);
                                        })
                                        .toList())
                                .preselected(validCodes)
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> demTargets.apply(av.game(), av.subject().orElse(null)))
                                .build()
                                .when(av -> av.effectDisciplines().contains("dem")
                                        && !demTargets.apply(av.game(), av.subject().orElse(null)).isEmpty()))
                        .assignable(allOf(
                                net.vekn.vtes.cards.CardRequirements.vampireWithAny("dem", "obf", "pre"),
                                hasSect(Sect.ANARCH)))
                        .usable(allOf(
                                isReady(),
                                isActingMinion(),
                                hasActiveAction(),
                                (game, subject) -> game != null && subject != null
                                        && (hasDiscipline("obf").test(game, subject)
                                        || hasDiscipline("pre").test(game, subject)
                                        || (hasDiscipline("dem").test(game, subject)
                                        && !demTargets.apply(game, subject).isEmpty())))));
    }

    /**
     * Builds {@code Mind of the Wilds} ({@code 101214}): {@code [ani][aus]} if blocked, 1 optional
     * maneuver in round 1 and blocking minion cannot strike: combat ends; {@code [ANI][AUS]} also
     * +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mindOfTheWilds(String id) {
        String manId = id + ":man";
        String noSceId = id + ":no_sce";
        return CardBuilder.create(id)
                .name("Mind of the Wilds")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("ani aus")
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(noSceId)
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                candidate.kind() == StrikeKind.COMBAT_ENDS
                                        ? Optional.of("Cannot strike: combat ends (Mind of the Wilds)")
                                        : Optional.empty())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, manId))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, noSceId)))
                        .assignable(vampireWithAll("ani", "aus"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mind of the Wilds")
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, manId))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, noSceId)))
                        .assignable(vampireWithAllSuperior("ani", "aus"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())));
    }

    /**
     * Builds {@code Mirror Image} ({@code 101222}): cost 1; {@code [chi]} AM +1 stealth;
     * {@code [CHI]} Combat S:CE continuing non-bleed action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mirrorImage(String id) {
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
                                        .allowedRanges(ModifierCardHelpers.BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (combat.isActingMinion(striker.id())) {
                                                game.view().currentAction()
                                                        .filter(a -> combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                                                || a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                                                        .filter(a -> a.actionKind() != ActionKind.BLEED)
                                                        .ifPresent(a -> combat.setContinueActionAfterCombat(true));
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Mirror's Visage} ({@code 101224}): 1 blood; {@code [chi]} if blocked before
     * block resolution, unlock acting vampire, lock blocker, end action, acting vampire cannot act
     * again this turn; {@code [CHI]} +2 stealth if undirected else +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mirrorsVisage(String id) {
        return CardBuilder.create(id)
                .name("Mirror's Visage")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    View a = action.actingMinion();
                                    a.set(Attributes.LOCKED, false);
                                    a.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.endImmediatelyUnsuccessfully();
                                }))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    int bonus = action.isDirected() ? 1 : 2;
                                    action.set(Attributes.STEALTH,
                                            action.optionalInteger(Attributes.STEALTH, 0) + bonus);
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Mob Rule} ({@code 101230}): Action Modifier / Reaction — only usable during a
     * referendum. Enables {@link StandardGameActions#MOB_RULE_BURN_BLOOD} for the referendum so
     * each vampire with capacity above 4 can burn blood to gain +1 vote per blood (+2 per blood if
     * capacity above 7).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mobRule(String id) {
        BiPredicate<Game, View> duringReferendum = (game, subject) -> game != null
                && ModifierCardHelpers.inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name("Mob Rule")
                .type("Action Modifier / Reaction")
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Mob Rule (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> {
                                            ref.set("mobRuleBurnedMinions", "");
                                            ref.set(Attributes.MOB_RULE_ACTIVE, true);
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), duringReferendum))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                game.view().currentReferendum().ifPresent(ref -> {
                                    ref.set("mobRuleBurnedMinions", "");
                                    ref.set(Attributes.MOB_RULE_ACTIVE, true);
                                });
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Mob Rule (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> {
                                            ref.set("mobRuleBurnedMinions", "");
                                            ref.set(Attributes.MOB_RULE_ACTIVE, true);
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(isReadyToReact(), duringReferendum))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                game.view().currentReferendum().ifPresent(ref -> {
                                    ref.set("mobRuleBurnedMinions", "");
                                    ref.set(Attributes.MOB_RULE_ACTIVE, true);
                                });
                            }
                        }));
    }

    /**
     * Builds {@code Mole's Tunneling} ({@code 101234}): cost 1; {@code [ani]} -1 intercept if ally or
     * younger vampire blocks; {@code [spi]} +1 stealth; {@code [SPI]} burn 1 extra blood for +2 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder molesTunneling(String id) {
        BiPredicate<Game, View> blockerIsAllyOrYounger = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .filter(b -> isAlly().test(game, b)
                        || LibraryCardSupport.isYoungerVampire(game, b, subject))
                .isPresent();
        return ModifierCardHelpers.modifierCard(id, "Mole's Tunneling", "spi ani", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Mole's Tunneling",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(b -> isAlly().test(game, b)
                                                        || eff.subject()
                                                        .map(s -> LibraryCardSupport.isYoungerVampire(game, b, s))
                                                        .orElse(false))
                                                .orElse(false)))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1), blockerIsAllyOrYounger)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mole's Tunneling"))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Mole's Tunneling")
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    StandardGameActions.payBlood(actor, 1);
                                }))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReady(), canPayCardBloodAndBurnRawBlood(1, 1), canGainStealth())));
    }

    /**
     * Builds {@code Nightshades} ({@code 101286}): {@code [obt]} as action is announced, chosen
     * ally or younger vampire gets -1 intercept; {@code [OBT]} usable when a minion attempts to
     * block, chosen ally or younger vampire gets -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nightshades(String id) {
        return CardBuilder.create(id)
                .name("Nightshades")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Nightshades",
                                        (game, action, eff) -> action.blockingMinionId()
                                                .equals(eff.optionalId(Attributes.TARGET_MINION))))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), hasReadyAllyOrYoungerVampire()))
                        .argument(allyOrYoungerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Nightshades",
                                        (game, action, eff) -> action.blockingMinionId()
                                                .equals(eff.optionalId(Attributes.TARGET_MINION))))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(), hasReadyAllyOrYoungerVampire()))
                        .argument(allyOrYoungerVampireChoice()));
    }

    /**
     * Builds {@code Notorious Brutality} ({@code 101304}): Sabbat cap > 7, cost 1, as action
     * announced; non-infernal vampires with capacity less than 6 cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder notoriousBrutality(String id) {
        return CardBuilder.create(id)
                .name("Notorious Brutality")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
                .sect(Sect.SABBAT)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker)
                                        && blocker.integerValue(Attributes.CAPACITY, 0).value() < 6
                                        && !isInfernal().test(game, blocker)))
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
    private static CardBuilder occlusion(String id) {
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
                                        .allowedRanges(ModifierCardHelpers.BOTH_RANGES)
                                        .build()))
                        .assignable(vampireWith("chi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Occlusion"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Patterns in the Chaos} ({@code 101378}): post-action after successful bleed;
     * {@code [dem]} look at top card of target Methuselah's library; {@code [DEM]} look at target
     * Methuselah's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder patternsInTheChaos(String id) {
        BiPredicate<Game, View> targetNotOusted = (game, subject) -> game != null
                && game.view().currentAction()
                .flatMap(ActionView::targetPlayer)
                .filter(target -> !target.isOusted())
                .isPresent();
        return CardBuilder.create(id)
                .name("Patterns in the Chaos")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.targetPlayerId()
                                        .map(pid -> game.view().player(pid))
                                        .filter(target -> !target.isOusted())
                                        .ifPresent(target -> {
                                            String topId = "";
                                            if (!target.library().isEmpty()) {
                                                CardView topCard = target.library().getFirst();
                                                topId = topCard.id().toString();
                                                topCard.set(Attributes.PRIVATE_PEEK_VIEWER, action.actingPlayerId());
                                            }
                                            action.set(Attributes.OPTION, "lib:" + topId);
                                        })))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(),
                                ModifierCardHelpers.afterSuccessfulAction(), targetNotOusted)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.targetPlayerId()
                                        .map(pid -> game.view().player(pid))
                                        .filter(target -> !target.isOusted())
                                        .ifPresent(target -> {
                                            UUID viewerId = action.actingPlayerId();
                                            target.hand().forEach(c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId));
                                            eff.subject().ifPresent(s -> {
                                                s.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                                                s.set(Attributes.PRIVATE_PEEK_HAND_TARGET, target.id());
                                            });
                                            String handIds = target.hand().stream()
                                                    .map(c -> c.id().toString())
                                                    .reduce((a, b) -> a + "," + b)
                                                    .orElse("");
                                            action.set(Attributes.OPTION, "hand:" + handIds);
                                        })))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(),
                                ModifierCardHelpers.afterSuccessfulAction(), targetNotOusted)));
    }

    /**
     * Builds {@code Penitent Resilience} ({@code 101382}): {@code [for][obe]} Action Modifier /
     * Combat — {@code [for]} combat round: treat aggravated damage as normal and immune to Flash
     * Grenade; {@code [for][obe]} same for entire combat; {@code [FOR][OBE]} modifier as action
     * is announced: choose a vampire who cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder penitentResilience(String id) {
        return CardBuilder.create(id)
                .name("Penitent Resilience")
                .type("Action Modifier / Combat")
                .disciplines("for obe")
                .gameAction(GameActionDefinitionBuilder.create(id + ":for")
                        .name("Penitent Resilience [for]")
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS)
                                .treatAggravatedAsNormal(true)
                                .onAttach((game, combat, eff) -> eff.set("flashGrenadeImmune", true))
                                .build())
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":for_obe")
                        .name("Penitent Resilience [for][obe]")
                        .combat(CombatEffectDefinition.builder(id + ":for_obe")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS)
                                .treatAggravatedAsNormal(true)
                                .onAttach((game, combat, eff) -> eff.set("flashGrenadeImmune", true))
                                .build())
                        .assignable(vampireWithAll("for", "obe")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Penitent Resilience [FOR][OBE]")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, candidate) -> candidate != null
                                        && Optional.of(candidate.id())
                                        .equals(eff.optionalId(Attributes.TARGET_MINION))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithAllSuperior("for", "obe"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Power of One} ({@code 101429}): Anarch, cost 1; {@code [obt]} when blocked
     * before combat, blocking minion burns 2 blood/life; {@code [pot]} +1 unlimited bleed;
     * {@code [pre]} +1 bleed (limited) or +1 stealth & +1 bleed (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder powerOfOne(String id) {
        return CardBuilder.create(id)
                .name("Power of One")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
     * Builds {@code Predator's Mastery} ({@code 101478}): Reflex; {@code [abo]} cancel frenzy;
     * {@code [abo]} bleed +1 (limited); {@code [ABO]} bleed +1 (limited) and non-mortal allies
     * and vampires with capacity < 5 cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder predatorsMastery(String id) {
        return CardBuilder.create(id)
                .name("Predator's Mastery")
                .type(ModifierCardHelpers.AM_TYPE)
                .reflex()
                .disciplines("abo")
                .gameAction(LibraryCardSupport.reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Predator's Mastery")
                                .limitedBleed())
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Predator's Mastery")
                                .limitedBleed()
                                .forbidsBlock((game, action, eff, blocker) -> {
                                    if (isAlly().test(game, blocker)) {
                                        return !isMortal(blocker);
                                    }
                                    return isVampire().test(game, blocker)
                                            && blocker.integerValue(Attributes.CAPACITY, 0).value() < 5;
                                }))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Predator's Transformation} ({@code 101479}): {@code [abo]} Reflex / Action
     * Modifier / Combat — {@code [abo]} Reflex: cancel a frenzy card played on this vampire;
     * {@code [abo]} Action Modifier as action is announced: +1 stealth even if not yet needed;
     * {@code [ABO]} Action Modifier / Combat when this vampire burns a minion controlled by your
     * prey (in combat or directed action, max 1/action): prey burns 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder predatorsTransformation(String id) {
        BiPredicate<Game, View> burnedPreyMinionInAction = (game, subject) -> game != null
                && subject != null
                && !subject.isUsedInAction(id + ":sup")
                && game.view().currentAction()
                .filter(a -> a.isDirected())
                .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                .filter(a -> ModifierCardHelpers.isPreyPlayer(game, subject.controllerId(),
                        a.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                .isPresent();
        BiPredicate<Game, View> burnedPreyMinionInCombat = (game, subject) -> game != null
                && subject != null
                && !subject.isUsedInAction(id + ":sup")
                && game.view().currentCombat()
                .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                .filter(c -> ModifierCardHelpers.isPreyPlayer(game, subject.controllerId(),
                        c.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                .isPresent();

        return CardBuilder.create(id)
                .name("Predator's Transformation")
                .type("Action Modifier / Combat")
                .reflex()
                .disciplines("abo")
                .gameAction(ModifierCardHelpers.cancelFrenzyOnSelfAction(id + ":reflex", "Predator's Transformation [abo] (Cancel Frenzy)"))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_mod")
                        .name("Predator's Transformation [abo] (+1 Stealth)")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Predator's Transformation"))
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Predator's Transformation [ABO] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInAction(id + ":sup");
                                    action.optionalId(Attributes.BURNED_MINION_CONTROLLER)
                                            .map(game.view()::player)
                                            .ifPresent(prey -> StandardGameActions.payPool(game, prey, 2));
                                })))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), burnedPreyMinionInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_combat")
                        .name("Predator's Transformation [ABO] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":sup_combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInAction(id + ":sup");
                                    combat.optionalId(Attributes.BURNED_MINION_CONTROLLER)
                                            .map(game.view()::player)
                                            .ifPresent(prey -> StandardGameActions.payPool(game, prey, 2));
                                }))
                                .build())
                        .assignable(vampireWithSuperior("abo"))
                        .usable(burnedPreyMinionInCombat));
    }

    /**
     * Builds {@code Promise of 1528} ({@code 101494}): Giovanni Action Modifier / Reaction —
     * usable by a locked Giovanni when about to enter combat with a Camarilla vampire, when the
     * target of a Camarilla vampire's directed action, or during polling of a political action
     * called by a Camarilla vampire choosing this Giovanni in its terms. Immediately ends the
     * action (do not lock this Giovanni if blocking).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder promiseOf1528(String id) {
        BiPredicate<Game, View> blockedCombatWithCamarilla = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> a.state() == ActionState.ACTION_BLOCKED)
                .map(a -> {
                    View opp = ModifierCardHelpers.opposingCombatCandidate(a, subject);
                    return opp != null && vampireOfSect(Sect.CAMARILLA).test(game, opp);
                })
                .orElse(false);
        BiPredicate<Game, View> unblockedRushWithCamarilla = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> a.state() == ActionState.BLOCKS_DECLINED)
                .filter(a -> a.actionKind() == ActionKind.ENTER_COMBAT)
                .map(a -> {
                    if (subject.id().equals(a.actingMinionId())) {
                        return a.targetMinion()
                                .map(t -> vampireOfSect(Sect.CAMARILLA).test(game, t))
                                .orElse(false);
                    }
                    if (Optional.of(subject.id()).equals(a.targetMinionId())) {
                        return vampireOfSect(Sect.CAMARILLA).test(game, a.actingMinion());
                    }
                    return false;
                })
                .orElse(false);
        BiPredicate<Game, View> targetedOrPolledByCamarilla = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null) {
                return false;
            }
            View actor = action.actingMinion();
            if (actor == null || !vampireOfSect(Sect.CAMARILLA).test(game, actor)) {
                return false;
            }
            if (action.isDirected() && Optional.of(subject.id()).equals(action.targetMinionId())) {
                return true;
            }
            return game.view().currentReferendum()
                    .filter(ref -> ref.state() == ReferendumState.POLLING)
                    .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                    .filter(ref -> Optional.of(subject.id()).equals(ref.targetMinionId())
                            || Optional.of(subject.id()).equals(ref.optionalId(Attributes.TARGET_MINION_2))
                            || subject.id().toString().equals(ref.optionalString(Attributes.TARGET).orElse("")))
                    .isPresent();
        };

        return CardBuilder.create(id)
                .name("Promise of 1528")
                .type("Action Modifier / Reaction")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Promise of 1528 (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> ModifierCardHelpers.endActionImmediately(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReady(), anyOf(blockedCombatWithCamarilla, unblockedRushWithCamarilla))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react_blocked")
                        .name("Promise of 1528 (Reaction — Combat)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> ModifierCardHelpers.endActionImmediately(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReady(), blockedCombatWithCamarilla)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Promise of 1528 (Reaction — Directed / Referendum)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> ModifierCardHelpers.endActionImmediately(
                                        game, action, eff.subject().orElse(null))))
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReady(), targetedOrPolledByCamarilla)));
    }

    /**
     * Builds {@code Propaganda of the Deed} ({@code 101496}): Anarch, after successful directed
     * action; put in play; burn during polling step of a political action for +2 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder propagandaOfTheDeed(String id) {
        return CardBuilder.create(id)
                .name("Propaganda of the Deed")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                        .usable(allOf(isReady(), isActingMinion(), isDirectedAction(), LibraryCardSupport.isActionSucceeded())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Propaganda of the Deed: Burn for +2 Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasImpulse(),
                                (game, subject) -> game != null
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && game.view().currentGameAction().isEmpty()
                                        && ModifierCardHelpers.inPoliticalPollingReferendum(game)))
                        .usable(providerControlledBySubject())
                        .evaluate((game, av) -> {
                            av.subjectId()
                                    .ifPresent(pid -> game.view().mandatoryCurrentReferendum().addPlayerBonusVotes(pid, 2));
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

    /**
     * Builds {@code Provision of the Silsila} ({@code 101503}): Banu Haqim Action Modifier /
     * Reaction — only usable after a combat involving this ready Banu Haqim (even locked) and a
     * non-ready minion with a Contract choosing this Banu Haqim. Gains enough blood to reach full
     * capacity and burns the contract if still in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder provisionOfTheSilsila(String id) {
        return CardBuilder.create(id)
                .name("Provision of the Silsila")
                .type("Action Modifier / Reaction")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Provision of the Silsila")
                        .use()
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null
                                        && subject != null
                                        && game.view().currentCombat().isEmpty()
                                        && game.view().currentReferendum().isEmpty()
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && game.view().currentGameAction().isEmpty()
                                        && subject.optionalId(Attributes.PROVISION_SILSILA_CONTRACT_CARD).isPresent()))
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            if (subject == null) {
                                return;
                            }
                            UUID contractId = subject.optionalId(Attributes.PROVISION_SILSILA_CONTRACT_CARD)
                                    .orElse(null);
                            subject.set(Attributes.PROVISION_SILSILA_CONTRACT_CARD, (String) null);
                            int capacity = subject.integerValue(Attributes.CAPACITY, 0).value();
                            int current = subject.optionalInteger(Attributes.BLOOD, 0);
                            if (capacity > current) {
                                StandardGameActions.gainBloodCapped(subject, capacity - current);
                            }
                            if (contractId != null && game.hasView(contractId)) {
                                View contract = game.getView(contractId);
                                if (contract.isInPlay()) {
                                    StandardGameActions.burnPermanentToAshHeap(game, contract);
                                }
                            }
                            av.provider().ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                card.optionalId(Attributes.OWNER)
                                        .map(game.view()::player)
                                        .ifPresent(PlayerView::reconcile);
                            });
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Psalm of the Damned} ({@code 101505}): {@code [pre]} bleed: burn 1 pool for
     * +1 bleed (limited); {@code [mal]} chosen minion cannot play reaction cards this action;
     * {@code [MAL]} also cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psalmOfTheDamned(String id) {
        return CardBuilder.create(id)
                .name("Psalm of the Damned")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("mal pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Psalm of the Damned")
                                .limitedBleed()
                                .onAttach((game, action, eff) ->
                                        LibraryCardSupport.burnPool(game, game.view().player(action.actingPlayerId()), 1)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(),
                                notPlayedLimitedBleedModifier(),
                                (game, subject) -> game.view().player(subject.controllerId()).pool() >= 1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                        .ifPresent(m -> TimedMinionRestrictions.apply(
                                                m, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION, action.actingPlayerId(), id))))
                        .assignable(vampireWith("mal"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))
                        .argument(anyReadyMinionChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                        .ifPresent(m -> TimedMinionRestrictions.apply(
                                                m, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION, action.actingPlayerId(), id))))
                        .assignable(vampireWithSuperior("mal"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))
                        .argument(anyReadyMinionChoice()));
    }

    /**
     * Builds {@code Psychomachia} ({@code 101511}): 1 blood, when ally or younger vampire blocks
     * (before block resolution): {@code [pre]} unlock acting vampire & end action; {@code [dai]}
     * fail block & forbid blocking again; {@code [DAI]} also deal 1 unpreventable environmental
     * damage to blocking minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psychomachia(String id) {
        return CardBuilder.create(id)
                .name("Psychomachia")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("dai pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion(),
                                blockingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion(),
                                blockingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> LibraryCardSupport.applyUnpreventableDamage(game, b, 1));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion(),
                                blockingMinionIsAllyOrYounger())));
    }

    /**
     * Builds {@code Quicksilver Contemplation} ({@code 101533}): 1 blood; {@code [aus]} Reaction
     * +1 intercept; {@code [tem]} Reaction reduce bleed against you by 2; {@code [aus][tem]}
     * polling step force younger vampire to abstain (Action Modifier or Reaction);
     * {@code [AUS][TEM]} AM bleed +2 (unlimited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder quicksilverContemplation(String id) {
        BiPredicate<Game, View> pollingPolitical = (game, subject) -> game != null
                && ModifierCardHelpers.inPoliticalPollingReferendum(game);
        return CardBuilder.create(id)
                .name("Quicksilver Contemplation")
                .type(ModifierCardHelpers.AM_REACT_TYPE)
                .disciplines("aus tem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Quicksilver Contemplation"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Quicksilver Contemplation"))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Quicksilver Contemplation")))))
                        .assignable(vampireWithAll("aus", "tem"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                pollingPolitical, hasReadyYoungerVampire()))
                        .argument(LibraryCardSupport.youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Quicksilver Contemplation"))
                        .assignable(vampireWithAllSuperior("aus", "tem"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":aus_tem_react")
                        .name("Quicksilver Contemplation [aus][tem] (Reaction — Abstain)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Quicksilver Contemplation")))))
                        .assignable(vampireWithAll("aus", "tem"))
                        .usable(allOf(readyToReactWithBlood(1), pollingPolitical, hasReadyYoungerVampire()))
                        .argument(LibraryCardSupport.youngerVampireChoice()));
    }

    /**
     * Builds {@code Random Patterns} ({@code 101540}): {@code [aus][dem]} Reaction +1 intercept;
     * {@code [AUS][DEM]} AM when a minion attempts to block, blocking minion gets -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder randomPatterns(String id) {
        return CardBuilder.create(id)
                .name("Random Patterns")
                .type(ModifierCardHelpers.AM_REACT_TYPE)
                .disciplines("aus dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Random Patterns"))
                        .assignable(vampireWithAll("aus", "dem"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.blockingMinionId()
                                        .ifPresent(bid -> eff.set(Attributes.TARGET_MINION, bid)))
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Random Patterns",
                                        (game, action, eff) -> action.blockingMinionId()
                                                .equals(eff.optionalId(Attributes.TARGET_MINION))))
                        .assignable(vampireWithAllSuperior("aus", "dem"))
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())));
    }

    /**
     * Builds {@code Recurring Contemplation} ({@code 101572}): as action is announced, once per
     * turn: {@code [pre]} chosen ally cannot block; {@code [tem]} chosen ally or younger vampire
     * cannot block; {@code [TEM]} also burn 1 blood to lock chosen minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder recurringContemplation(String id) {
        BiPredicate<Game, View> oncePerTurn = (game, subject) -> !game.view().isUsedThisTurn("rc:" + id);
        return CardBuilder.create(id)
                .name("Recurring Contemplation")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("tem pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> game.view().markUsedThisTurn("rc:" + id)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), oncePerTurn))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && isAlly().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> game.view().markUsedThisTurn("rc:" + id)))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), oncePerTurn))
                        .argument(allyOrYoungerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> {
                                    game.view().markUsedThisTurn("rc:" + id);
                                    StandardGameActions.payBlood(action.actingMinion(), 1);
                                    eff.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                            .ifPresent(m -> m.set(Attributes.LOCKED, true));
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), hasRawBlood(1), isActingMinion(), hasActiveAction(), oncePerTurn))
                        .argument(allyOrYoungerVampireChoice()));
    }

    /**
     * Builds {@code Repulsion} ({@code 101606}): {@code [pre]} as action is announced, 1 optional
     * maneuver to long if blocked; {@code [obe]} +1 stealth; {@code [OBE]} attach for permanent
     * +1 stealth (burns in torpor, max 1 per vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder repulsion(String id) {
        String longManId = id + ":long_man";
        BiPredicate<Game, View> noAttachedRepulsion = (game, subject) ->
                MasterLocationActions.countAttachedCards(subject, id) == 0;
        return CardBuilder.create(id)
                .name("Repulsion")
                .type(ModifierCardHelpers.AM_TYPE)
                .disciplines("obe pre")
                .attributeEffect(Attributes.STEALTH, 1)
                .combatEffect(CombatEffectDefinition.builder(longManId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.LONG)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_burn")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, longManId)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), noAttachedRepulsion)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Repulsion"))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth(), noAttachedRepulsion)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ReactionWave18(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, actor.controllerId());
                                                card.set(Attributes.ATTACHED_TO, actor.id());
                                                game.reconcile();
                                            });
                                }))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), noAttachedRepulsion)));
    }

    private static void resolveMadrigalSuperior(Game game, ReferendumView ref, View effectView) {
        if (game == null || ref == null || effectView == null) {
            return;
        }
        UUID subjectId = effectView.optionalId(Attributes.SUBJECT).orElse(null);
        VoteSide mySide = ref.primaryVoteSideOfMinion(subjectId);
        if (mySide == null) {
            return;
        }
        Set<UUID> voters = new LinkedHashSet<>();
        for (ReferendumView.CastVote cv : ref.castVotes()) {
            if ("MINION".equals(cv.kind()) && cv.sourceId() != null) {
                voters.add(cv.sourceId());
            }
        }
        for (ReferendumView.CastBallotEntry cb : ref.castBallots()) {
            if (cb.minionId() != null) {
                voters.add(cb.minionId());
            }
        }
        for (UUID vid : voters) {
            if (!game.hasView(vid)) {
                continue;
            }
            View voter = game.getView(vid);
            if (!isVampire().test(game, voter) || !voter.isInPlay()) {
                continue;
            }
            VoteSide theirSide = ref.primaryVoteSideOfMinion(vid);
            if (theirSide == null) {
                continue;
            }
            if (theirSide == mySide) {
                StandardGameActions.gainBloodCapped(voter, 1);
            } else {
                StandardGameActions.payBlood(voter, 1);
            }
        }
    }

    private static void distributeRitualOfTheBitterRoseBlood(Game game, UUID ctrlId, int bloodAmount) {
        if (game == null || ctrlId == null || bloodAmount <= 0) {
            return;
        }
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isVampire().test(game, v))
                .forEach(v -> StandardGameActions.gainBloodCapped(v, bloodAmount));
    }

    /**
     * Builds {@code Ritual of the Bitter Rose} ({@code 101642}): Action Modifier / Combat — each
     * ready vampire you control gains blood from the blood bank equal to the blood on a vampire
     * being burned either by diablerie or while in combat with this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ritualOfTheBitterRose(String id) {
        return CardBuilder.create(id)
                .name("Ritual of the Bitter Rose")
                .type("Action Modifier / Combat")
                .distributesDiablerieBloodToReadyVampires()
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create(id + ":modifier")
                        .name("Ritual of the Bitter Rose (Diablerie)")
                        .modifier(ActionEffectDefinition.modifier())
                        .assignable(isVampire())
                        .usable(allOf(isReady(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.actionKind() == ActionKind.DIABLERIE)
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Ritual of the Bitter Rose (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    int bloodOnBurned = 0;
                                    UUID oppId = combat.opposingMinionId(sid);
                                    if (oppId != null && combat.isBeingBurned(oppId) && game.hasView(oppId)) {
                                        View opp = game.getView(oppId);
                                        if (isVampire().test(game, opp)) {
                                            bloodOnBurned = opp.optionalInteger(Attributes.BLOOD, 0);
                                        }
                                    }
                                    if (bloodOnBurned <= 0
                                            && Optional.of(sid).equals(combat.optionalId(Attributes.BURNED_BY_MINION))) {
                                        bloodOnBurned = combat.optionalInteger("diablerieVictimBlood", 0);
                                    }
                                    if (bloodOnBurned <= 0) {
                                        return;
                                    }
                                    UUID ctrlId = combat.controllerOf(sid);
                                    distributeRitualOfTheBitterRoseBlood(game, ctrlId, bloodOnBurned);
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .map(c -> {
                                    UUID oppId = c.opposingMinionId(subject.id());
                                    if (oppId != null && game.hasView(oppId)) {
                                        View opp = game.getView(oppId);
                                        if (isVampire().test(game, opp) && c.isBeingBurned(oppId)) {
                                            return true;
                                        }
                                    }
                                    return c.optionalInteger("diablerieVictimBlood", 0) > 0
                                            && Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION));
                                })
                                .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":post_diablerie")
                        .name("Ritual of the Bitter Rose (Post-Diablerie / Before Blood Hunt)")
                        .use()
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReady(),
                                hasImpulse(),
                                (game, subject) -> {
                                    if (game == null || subject == null
                                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    ActionView act = game.view().currentAction().orElse(null);
                                    if (act != null && act.hasPlayedModifier(subject.id(), id)) {
                                        return false;
                                    }
                                    if (subject.isUsedInAction(id + ":post_diablerie")) {
                                        return false;
                                    }
                                    Optional<ReferendumView> bhRef = game.view().currentReferendum()
                                            .filter(r -> StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(r.definition().id()))
                                            .filter(r -> r.state() == ReferendumState.PRE_POLLING)
                                            .filter(r -> Optional.of(subject.id()).equals(r.targetMinionId()));
                                    if (bhRef.isPresent()) {
                                        int victimBlood = act != null
                                                ? act.optionalInteger("diablerieVictimBlood",
                                                subject.optionalInteger("lastDiablerieVictimBlood", 0))
                                                : subject.optionalInteger("lastDiablerieVictimBlood", 0);
                                        return victimBlood > 0;
                                    }
                                    return act != null
                                            && act.state() == ActionState.POST_ACTION
                                            && act.actionKind() == ActionKind.DIABLERIE
                                            && subject.id().equals(act.actingMinionId())
                                            && act.optionalInteger("diablerieVictimBlood", 0) > 0;
                                }))
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            if (subject == null) {
                                return;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            int victimBlood = act != null
                                    ? act.optionalInteger("diablerieVictimBlood",
                                    subject.optionalInteger("lastDiablerieVictimBlood", 0))
                                    : subject.optionalInteger("lastDiablerieVictimBlood", 0);
                            if (victimBlood > 0) {
                                distributeRitualOfTheBitterRoseBlood(game, subject.controllerId(), victimBlood);
                            }
                            subject.set("lastDiablerieVictimBlood", 0);
                            subject.markUsedInAction(id + ":post_diablerie");
                            if (act != null) {
                                act.recordPlayedEffect(GameActionType.MODIFIER, subject.id(), id);
                            }
                            av.provider().ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                card.optionalId(Attributes.OWNER)
                                        .map(game.view()::player)
                                        .ifPresent(PlayerView::reconcile);
                            });
                            game.reconcile();
                        }));
    }
}
